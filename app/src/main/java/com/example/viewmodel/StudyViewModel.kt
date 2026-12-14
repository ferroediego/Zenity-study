package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DemoDataFactory
import com.example.data.LocalStudyStorage
import com.example.model.AppSection
import com.example.model.AppStateSnapshot
import com.example.model.BadgeItem
import com.example.model.CycleItem
import com.example.model.ErrorNote
import com.example.model.ErrorReason
import com.example.model.EssayResult
import com.example.model.Flashcard
import com.example.model.FocusSoundType
import com.example.model.RegistrationMode
import com.example.model.ReviewItem
import com.example.model.ScheduleSlot
import com.example.model.SimuladoResult
import com.example.model.StatsBottomTab
import com.example.model.StatsPeriodFilter
import com.example.model.StudySession
import com.example.model.StudyType
import com.example.model.Subject
import com.example.model.TimerMode
import com.example.model.TopicItem
import com.example.util.AmbientSoundEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

data class ActiveTimerUiState(
    val registrationMode: RegistrationMode = RegistrationMode.CRONOMETRO,
    val timerMode: TimerMode = TimerMode.POMODORO,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val netStudySeconds: Long = 0L,
    val pauseSeconds: Long = 0L,
    val countdownTargetMinutes: Int = 50,
    val pomodoroFocusMinutes: Int = 25,
    val pomodoroBreakMinutes: Int = 5,
    val isPomodoroBreakPhase: Boolean = false,
    val pomodoroCompletedCycles: Int = 0,
    val currentPhaseRemainingSeconds: Long = 25 * 60L,
    // Pre-selected form context
    val selectedSubjectId: String = "",
    val selectedTopicId: String = "",
    val selectedTopicName: String = "",
    val selectedStudyType: StudyType = StudyType.TEORIA,
    val linkedReviewId: String? = null,
    val linkedCycleItemId: String? = null,
    // Ambient Sound
    val activeSound: FocusSoundType = FocusSoundType.NONE,
    val soundVolume: Float = 0.55f
) {
    val totalElapsedSeconds: Long
        get() = netStudySeconds + pauseSeconds
}

data class StatsFilterState(
    val period: StatsPeriodFilter = StatsPeriodFilter.MES,
    val selectedSubjectId: String? = null,
    val selectedTopicQuery: String = "",
    val selectedStudyType: StudyType? = null,
    val bottomTab: StatsBottomTab = StatsBottomTab.TEMPO
)

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LocalStudyStorage(application.applicationContext)
    private val soundEngine = AmbientSoundEngine()

    private val _appState = MutableStateFlow(storage.loadOrInitializeState())
    val appState: StateFlow<AppStateSnapshot> = _appState.asStateFlow()

    private val _currentSection = MutableStateFlow(AppSection.DASHBOARD)
    val currentSection: StateFlow<AppSection> = _currentSection.asStateFlow()

    private val _timerState = MutableStateFlow(
        ActiveTimerUiState(
            selectedSubjectId = _appState.value.subjects.firstOrNull()?.id ?: "",
            selectedTopicId = _appState.value.topics.firstOrNull()?.id ?: "",
            selectedTopicName = _appState.value.topics.firstOrNull()?.name ?: ""
        )
    )
    val timerState: StateFlow<ActiveTimerUiState> = _timerState.asStateFlow()

    private val _statsFilter = MutableStateFlow(StatsFilterState())
    val statsFilter: StateFlow<StatsFilterState> = _statsFilter.asStateFlow()

    private val _statusToast = MutableStateFlow<String?>(null)
    val statusToast: StateFlow<String?> = _statusToast.asStateFlow()

    private var timerTickerJob: Job? = null

    fun clearToast() {
        _statusToast.value = null
    }

    fun showToast(msg: String) {
        _statusToast.value = msg
    }

    fun navigateTo(section: AppSection) {
        _currentSection.value = section
    }

    fun toggleDarkMode() {
        updateAndPersist { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun setPlanningMode(isCycle: Boolean) {
        updateAndPersist { it.copy(planningModeIsCycle = isCycle) }
    }

    fun updateUserGoals(
        userName: String,
        targetExam: String,
        weeklyGoalMin: Int,
        dailyGoalMin: Int,
        annualGoalHrs: Int
    ) {
        updateAndPersist {
            it.copy(
                userName = userName.ifBlank { it.userName },
                targetExamName = targetExam.ifBlank { it.targetExamName },
                weeklyGoalMinutes = weeklyGoalMin.coerceAtLeast(60),
                dailyGoalMinutes = dailyGoalMin.coerceAtLeast(30),
                annualGoalHours = annualGoalHrs.coerceAtLeast(50)
            )
        }
        showToast("Metas e perfil atualizados com sucesso!")
    }

    // --- Quick Launch into Timer ---
    fun launchActivitySession(
        subjectId: String? = null,
        topicName: String? = null,
        studyType: StudyType = StudyType.TEORIA,
        reviewId: String? = null,
        cycleItemId: String? = null
    ) {
        val state = _appState.value
        val resolvedSubId = subjectId ?: state.subjects.firstOrNull()?.id.orEmpty()
        val matchingTopic = state.topics.firstOrNull {
            it.subjectId == resolvedSubId && (topicName == null || it.name == topicName)
        }
        _timerState.update {
            it.copy(
                registrationMode = RegistrationMode.CRONOMETRO,
                selectedSubjectId = resolvedSubId,
                selectedTopicId = matchingTopic?.id.orEmpty(),
                selectedTopicName = topicName ?: matchingTopic?.name.orEmpty(),
                selectedStudyType = studyType,
                linkedReviewId = reviewId,
                linkedCycleItemId = cycleItemId
            )
        }
        _currentSection.value = AppSection.CRONOMETRO
    }

    // --- Timer Engine Controls ---
    fun setRegistrationMode(mode: RegistrationMode) {
        _timerState.update { it.copy(registrationMode = mode) }
    }

    fun setTimerMode(mode: TimerMode) {
        pauseTimer()
        _timerState.update { current ->
            val initialRem = when (mode) {
                TimerMode.LIVRE -> 0L
                TimerMode.TEMPORIZADOR -> current.countdownTargetMinutes * 60L
                TimerMode.POMODORO -> current.pomodoroFocusMinutes * 60L
            }
            current.copy(
                timerMode = mode,
                isRunning = false,
                isPaused = false,
                isPomodoroBreakPhase = false,
                currentPhaseRemainingSeconds = initialRem
            )
        }
    }

    fun updateTimerPresetConfig(
        countdownMinutes: Int,
        pomodoroFocusMin: Int,
        pomodoroBreakMin: Int
    ) {
        _timerState.update { current ->
            val cMin = countdownMinutes.coerceIn(5, 240)
            val pFoc = pomodoroFocusMin.coerceIn(5, 120)
            val pBrk = pomodoroBreakMin.coerceIn(1, 60)
            val rem = when (current.timerMode) {
                TimerMode.LIVRE -> 0L
                TimerMode.TEMPORIZADOR -> cMin * 60L
                TimerMode.POMODORO -> if (current.isPomodoroBreakPhase) pBrk * 60L else pFoc * 60L
            }
            current.copy(
                countdownTargetMinutes = cMin,
                pomodoroFocusMinutes = pFoc,
                pomodoroBreakMinutes = pBrk,
                currentPhaseRemainingSeconds = if (!current.isRunning && !current.isPaused) rem else current.currentPhaseRemainingSeconds
            )
        }
    }

    fun updateTimerFormSelection(
        subjectId: String,
        topicId: String,
        topicName: String,
        studyType: StudyType
    ) {
        _timerState.update {
            it.copy(
                selectedSubjectId = subjectId,
                selectedTopicId = topicId,
                selectedTopicName = topicName,
                selectedStudyType = studyType
            )
        }
    }

    fun startOrResumeTimer() {
        val current = _timerState.value
        if (current.isRunning && !current.isPaused) return
        _timerState.update { it.copy(isRunning = true, isPaused = false) }
        ensureTickerRunning()
    }

    fun pauseTimer() {
        val current = _timerState.value
        if (!current.isRunning) return
        _timerState.update { it.copy(isPaused = true) }
    }

    fun resetTimerCounters() {
        timerTickerJob?.cancel()
        timerTickerJob = null
        _timerState.update { current ->
            val rem = when (current.timerMode) {
                TimerMode.LIVRE -> 0L
                TimerMode.TEMPORIZADOR -> current.countdownTargetMinutes * 60L
                TimerMode.POMODORO -> current.pomodoroFocusMinutes * 60L
            }
            current.copy(
                isRunning = false,
                isPaused = false,
                netStudySeconds = 0L,
                pauseSeconds = 0L,
                isPomodoroBreakPhase = false,
                pomodoroCompletedCycles = 0,
                currentPhaseRemainingSeconds = rem
            )
        }
    }

    private fun ensureTickerRunning() {
        if (timerTickerJob?.isActive == true) return
        timerTickerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val s = _timerState.value
                if (!s.isRunning) break
                if (s.isPaused) {
                    // Accumulate Pause Seconds while paused
                    _timerState.update { it.copy(pauseSeconds = it.pauseSeconds + 1L) }
                } else {
                    when (s.timerMode) {
                        TimerMode.LIVRE -> {
                            _timerState.update { it.copy(netStudySeconds = it.netStudySeconds + 1L) }
                        }
                        TimerMode.TEMPORIZADOR -> {
                            val nextRem = (s.currentPhaseRemainingSeconds - 1L).coerceAtLeast(0L)
                            _timerState.update {
                                it.copy(
                                    netStudySeconds = it.netStudySeconds + 1L,
                                    currentPhaseRemainingSeconds = nextRem,
                                    isRunning = nextRem > 0L
                                )
                            }
                            if (nextRem == 0L) {
                                showToast("Temporizador concluído! Registre sua sessão.")
                            }
                        }
                        TimerMode.POMODORO -> {
                            val nextRem = (s.currentPhaseRemainingSeconds - 1L).coerceAtLeast(0L)
                            if (s.isPomodoroBreakPhase) {
                                _timerState.update {
                                    if (nextRem == 0L) {
                                        it.copy(
                                            pauseSeconds = it.pauseSeconds + 1L,
                                            isPomodoroBreakPhase = false,
                                            currentPhaseRemainingSeconds = it.pomodoroFocusMinutes * 60L
                                        )
                                    } else {
                                        it.copy(
                                            pauseSeconds = it.pauseSeconds + 1L,
                                            currentPhaseRemainingSeconds = nextRem
                                        )
                                    }
                                }
                            } else {
                                _timerState.update {
                                    if (nextRem == 0L) {
                                        it.copy(
                                            netStudySeconds = it.netStudySeconds + 1L,
                                            isPomodoroBreakPhase = true,
                                            pomodoroCompletedCycles = it.pomodoroCompletedCycles + 1,
                                            currentPhaseRemainingSeconds = it.pomodoroBreakMinutes * 60L
                                        )
                                    } else {
                                        it.copy(
                                            netStudySeconds = it.netStudySeconds + 1L,
                                            currentPhaseRemainingSeconds = nextRem
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Ambient Sound Controls ---
    fun selectFocusSound(soundType: FocusSoundType) {
        _timerState.update { it.copy(activeSound = soundType) }
        soundEngine.setSound(soundType)
    }

    fun setFocusSoundVolume(volume: Float) {
        _timerState.update { it.copy(soundVolume = volume) }
        soundEngine.setVolumeLevel(volume)
    }

    // --- Session Logging + Automatic Spaced Reviews & Cycle Update ---
    fun saveStudySession(
        subjectId: String,
        topicId: String,
        topicName: String,
        dateIso: String,
        startTime: String,
        netMinutes: Int,
        pauseMinutes: Int,
        studyType: StudyType,
        questionsTotal: Int,
        questionsCorrect: Int,
        pagesRead: Int,
        stopPoint: String,
        notes: String,
        scheduleReviews: Boolean,
        reviewIntervals: List<Int>,
        existingSessionId: String? = null
    ) {
        val safeNet = netMinutes.coerceAtLeast(1)
        val safePause = pauseMinutes.coerceAtLeast(0)
        val safeTotal = safeNet + safePause
        val safeQTotal = questionsTotal.coerceAtLeast(0)
        val safeQCorrect = questionsCorrect.coerceIn(0, safeQTotal)
        val sessionId = existingSessionId ?: "sess_${UUID.randomUUID().toString().take(8)}"

        val newSession = StudySession(
            id = sessionId,
            subjectId = subjectId,
            topicId = topicId,
            topicName = topicName.ifBlank { "Estudo Geral" },
            dateIso = dateIso,
            startTime = startTime.ifBlank { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) },
            netMinutes = safeNet,
            pauseMinutes = safePause,
            totalMinutes = safeTotal,
            studyType = studyType,
            questionsTotal = safeQTotal,
            questionsCorrect = safeQCorrect,
            pagesRead = pagesRead.coerceAtLeast(0),
            stopPoint = stopPoint,
            notes = notes,
            scheduleReviews = scheduleReviews,
            reviewIntervals = reviewIntervals.sorted()
        )

        val linkedReviewId = _timerState.value.linkedReviewId
        val linkedCycleId = _timerState.value.linkedCycleItemId

        updateAndPersist { state ->
            val updatedSessions = if (existingSessionId != null) {
                state.sessions.map { if (it.id == existingSessionId) newSession else it }
            } else {
                listOf(newSession) + state.sessions
            }

            // Generate future review items if scheduleReviews is enabled on a new session
            val generatedReviews = if (existingSessionId == null && scheduleReviews && reviewIntervals.isNotEmpty()) {
                val baseDate = try {
                    LocalDate.parse(dateIso)
                } catch (_: Exception) {
                    LocalDate.now()
                }
                val sortedIntervals = reviewIntervals.sorted()
                sortedIntervals.mapIndexed { idx, days ->
                    ReviewItem(
                        id = "rev_${UUID.randomUUID().toString().take(8)}",
                        sessionId = sessionId,
                        subjectId = subjectId,
                        topicName = newSession.topicName,
                        scheduledDateIso = baseDate.plusDays(days.toLong()).toString(),
                        cycleNumber = idx + 1,
                        totalCycles = sortedIntervals.size,
                        intervalDays = days,
                        completed = false,
                        notes = stopPoint.ifBlank { notes }
                    )
                }
            } else {
                emptyList()
            }

            // Mark linked review as completed if this session was launched from a Review card
            val updatedReviews = (generatedReviews + state.reviews).map { rev ->
                if (linkedReviewId != null && rev.id == linkedReviewId) {
                    rev.copy(completed = true, completedDateIso = LocalDate.now().toString())
                } else {
                    rev
                }
            }

            // Advance Study Cycle progress for this subject
            val targetCycleId = linkedCycleId ?: state.cycleItems.firstOrNull {
                it.subjectId == subjectId && it.completedMinutes < it.targetMinutes
            }?.id ?: state.cycleItems.firstOrNull { it.subjectId == subjectId }?.id

            val updatedCycle = if (existingSessionId == null && targetCycleId != null) {
                state.cycleItems.map { item ->
                    if (item.id == targetCycleId) {
                        item.copy(completedMinutes = item.completedMinutes + safeNet)
                    } else {
                        item
                    }
                }
            } else {
                state.cycleItems
            }

            state.copy(
                sessions = updatedSessions,
                reviews = updatedReviews,
                cycleItems = updatedCycle
            )
        }

        resetTimerCounters()
        _timerState.update { it.copy(linkedReviewId = null, linkedCycleItemId = null) }
        showToast("Sessão salva (+${safeNet}min)! Ciclo, gráficos e revisões atualizados.")
    }

    fun deleteSession(sessionId: String) {
        updateAndPersist { state ->
            state.copy(sessions = state.sessions.filterNot { it.id == sessionId })
        }
        showToast("Sessão removida do histórico.")
    }

    // --- Intelligent Study Cycle Generator Algorithm ---
    fun updateSubjectWeightAndDifficulty(
        subjectId: String,
        knowledgeLevel: Int,
        examWeight: Int
    ) {
        updateAndPersist { state ->
            state.copy(
                subjects = state.subjects.map { sub ->
                    if (sub.id == subjectId) {
                        sub.copy(
                            knowledgeLevel = knowledgeLevel.coerceIn(1, 5),
                            examWeight = examWeight.coerceIn(1, 5)
                        )
                    } else {
                        sub
                    }
                }
            )
        }
    }

    fun generateIntelligentCycle(weeklyAvailableHours: Int) {
        val totalWeeklyMinutes = (weeklyAvailableHours.coerceIn(4, 80)) * 60
        updateAndPersist { state ->
            if (state.subjects.isEmpty()) return@updateAndPersist state

            // Score formula: (6 - knowledgeLevel) * examWeight
            // Lower knowledge (higher difficulty) + higher exam weight => larger share of weekly study time
            val scores = state.subjects.associate { sub ->
                val difficultyFactor = (6 - sub.knowledgeLevel.coerceIn(1, 5))
                val weightFactor = sub.examWeight.coerceIn(1, 5)
                sub.id to (difficultyFactor * weightFactor).toFloat()
            }
            val totalScore = scores.values.sum().coerceAtLeast(1f)

            val updatedSubjects = state.subjects.map { sub ->
                val share = (scores[sub.id] ?: 1f) / totalScore
                val allocatedMin = ((totalWeeklyMinutes * share) / 15f).toInt().coerceAtLeast(4) * 15
                sub.copy(allocatedWeeklyMinutes = allocatedMin)
            }

            // Build balanced cycle blocks (60 to 120 min blocks per card)
            val newCycleItems = updatedSubjects.mapIndexed { idx, sub ->
                val blockTarget = (sub.allocatedWeeklyMinutes / 2).coerceIn(60, 150)
                CycleItem(
                    id = "cyc_${UUID.randomUUID().toString().take(6)}",
                    subjectId = sub.id,
                    targetMinutes = blockTarget,
                    completedMinutes = 0,
                    orderIndex = idx
                )
            }

            state.copy(
                weeklyGoalMinutes = totalWeeklyMinutes,
                dailyGoalMinutes = (totalWeeklyMinutes / 7).coerceAtLeast(60),
                subjects = updatedSubjects,
                cycleItems = newCycleItems
            )
        }
        showToast("Ciclo Inteligente recalculado para ${weeklyAvailableHours}h/semana!")
    }

    fun resetCycleProgress() {
        updateAndPersist { state ->
            state.copy(
                cycleItems = state.cycleItems.map { it.copy(completedMinutes = 0) }
            )
        }
        showToast("Progresso do ciclo reiniciado para nova rodada!")
    }

    fun addScheduleSlot(dayOfWeek: Int, subjectId: String, startTime: String, durationMinutes: Int, topicHint: String) {
        val slot = ScheduleSlot(
            id = "sch_${UUID.randomUUID().toString().take(8)}",
            dayOfWeek = dayOfWeek.coerceIn(1, 7),
            subjectId = subjectId,
            startTime = startTime.ifBlank { "08:00" },
            durationMinutes = durationMinutes.coerceIn(30, 300),
            topicHint = topicHint
        )
        updateAndPersist { state ->
            state.copy(scheduleSlots = state.scheduleSlots + slot)
        }
        showToast("Horário adicionado à Agenda Semanal!")
    }

    fun deleteScheduleSlot(slotId: String) {
        updateAndPersist { state ->
            state.copy(scheduleSlots = state.scheduleSlots.filterNot { it.id == slotId })
        }
    }

    // --- Subjects & Edital Verticalizado ---
    fun addSubject(name: String, colorHex: String, knowledgeLevel: Int, examWeight: Int) {
        if (name.isBlank()) return
        val newSub = Subject(
            id = "sub_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            colorHex = colorHex,
            knowledgeLevel = knowledgeLevel.coerceIn(1, 5),
            examWeight = examWeight.coerceIn(1, 5),
            allocatedWeeklyMinutes = 180
        )
        val defaultTopic = TopicItem(
            id = "top_${UUID.randomUUID().toString().take(8)}",
            subjectId = newSub.id,
            name = "1. Conceitos Fundamentais de ${newSub.name}"
        )
        val newCycle = CycleItem(
            id = "cyc_${UUID.randomUUID().toString().take(8)}",
            subjectId = newSub.id,
            targetMinutes = 90,
            completedMinutes = 0,
            orderIndex = _appState.value.cycleItems.size
        )
        updateAndPersist { state ->
            state.copy(
                subjects = state.subjects + newSub,
                topics = state.topics + defaultTopic,
                cycleItems = state.cycleItems + newCycle
            )
        }
        showToast("Matéria '${newSub.name}' adicionada!")
    }

    fun addTopic(subjectId: String, topicName: String) {
        if (topicName.isBlank()) return
        val newTopic = TopicItem(
            id = "top_${UUID.randomUUID().toString().take(8)}",
            subjectId = subjectId,
            name = topicName.trim()
        )
        updateAndPersist { state ->
            state.copy(topics = state.topics + newTopic)
        }
        showToast("Tópico adicionado ao Edital Verticalizado!")
    }

    fun toggleTopicCheck(topicId: String, checkType: Int) {
        // checkType: 0 = Teoria, 1 = Resumo/Revisão, 2 = Exercícios
        updateAndPersist { state ->
            state.copy(
                topics = state.topics.map { top ->
                    if (top.id == topicId) {
                        when (checkType) {
                            0 -> top.copy(theoryDone = !top.theoryDone)
                            1 -> top.copy(reviewDone = !top.reviewDone)
                            else -> top.copy(exercisesDone = !top.exercisesDone)
                        }
                    } else {
                        top
                    }
                }
            )
        }
    }

    // --- Spaced Reviews & Flashcards (Anki) ---
    fun toggleReviewCompleted(reviewId: String) {
        val todayStr = LocalDate.now().toString()
        updateAndPersist { state ->
            state.copy(
                reviews = state.reviews.map { rev ->
                    if (rev.id == reviewId) {
                        val nextComp = !rev.completed
                        rev.copy(
                            completed = nextComp,
                            completedDateIso = if (nextComp) todayStr else null
                        )
                    } else {
                        rev
                    }
                }
            )
        }
    }

    fun addFlashcard(subjectId: String, topicName: String, front: String, back: String) {
        if (front.isBlank() || back.isBlank()) return
        val card = Flashcard(
            id = "fc_${UUID.randomUUID().toString().take(8)}",
            subjectId = subjectId,
            topicName = topicName.ifBlank { "Geral" },
            front = front.trim(),
            back = back.trim(),
            nextReviewDateIso = LocalDate.now().toString(),
            intervalDays = 1,
            easeFactor = 2.5f,
            repetitions = 0
        )
        updateAndPersist { state ->
            state.copy(flashcards = listOf(card) + state.flashcards)
        }
        showToast("Flashcard criado com sucesso!")
    }

    /**
     * Anki SM-2 Rating:
     * 0 = Errei (1 dia), 1 = Difícil, 2 = Bom, 3 = Fácil
     */
    fun rateFlashcard(cardId: String, qualityIndex: Int) {
        val today = LocalDate.now()
        updateAndPersist { state ->
            state.copy(
                flashcards = state.flashcards.map { fc ->
                    if (fc.id == cardId) {
                        val (nextInterval, nextEase, nextRep) = when (qualityIndex) {
                            0 -> Triple(1, (fc.easeFactor - 0.2f).coerceAtLeast(1.3f), 0)
                            1 -> Triple((fc.intervalDays * 1.3f).toInt().coerceAtLeast(2), (fc.easeFactor - 0.1f).coerceAtLeast(1.3f), fc.repetitions + 1)
                            2 -> Triple((fc.intervalDays * fc.easeFactor).toInt().coerceAtLeast(3), fc.easeFactor, fc.repetitions + 1)
                            else -> Triple((fc.intervalDays * fc.easeFactor * 1.4f).toInt().coerceAtLeast(5), (fc.easeFactor + 0.15f).coerceAtMost(3.2f), fc.repetitions + 1)
                        }
                        fc.copy(
                            intervalDays = nextInterval,
                            easeFactor = nextEase,
                            repetitions = nextRep,
                            nextReviewDateIso = today.plusDays(nextInterval.toLong()).toString()
                        )
                    } else {
                        fc
                    }
                }
            )
        }
    }

    // --- Error Notebook (Caderno de Erros) ---
    fun addErrorNote(
        subjectId: String,
        topicName: String,
        statement: String,
        reason: ErrorReason,
        correctExplanation: String
    ) {
        if (statement.isBlank()) return
        val note = ErrorNote(
            id = "err_${UUID.randomUUID().toString().take(8)}",
            subjectId = subjectId,
            topicName = topicName.ifBlank { "Geral" },
            statement = statement.trim(),
            reason = reason,
            correctExplanation = correctExplanation.trim(),
            createdAtIso = LocalDate.now().toString(),
            resolved = false
        )
        updateAndPersist { state ->
            state.copy(errorNotes = listOf(note) + state.errorNotes)
        }
        showToast("Questão salva no Caderno de Erros!")
    }

    fun toggleErrorResolved(errorId: String) {
        updateAndPersist { state ->
            state.copy(
                errorNotes = state.errorNotes.map { e ->
                    if (e.id == errorId) e.copy(resolved = !e.resolved) else e
                }
            )
        }
    }

    fun deleteErrorNote(errorId: String) {
        updateAndPersist { state ->
            state.copy(errorNotes = state.errorNotes.filterNot { it.id == errorId })
        }
    }

    // --- Simulados & Redações ---
    fun addSimulado(
        name: String,
        banca: String,
        dateIso: String,
        durationMinutes: Int,
        totalQuestions: Int,
        correct: Int,
        wrong: Int,
        cebraspePenalty: Boolean
    ) {
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val safeCorr = correct.coerceIn(0, safeTotal)
        val safeWrong = wrong.coerceIn(0, safeTotal - safeCorr)
        val blank = (safeTotal - safeCorr - safeWrong).coerceAtLeast(0)
        val netScore = if (cebraspePenalty) {
            (safeCorr - safeWrong).toFloat().coerceAtLeast(0f)
        } else {
            safeCorr.toFloat()
        }
        val sim = SimuladoResult(
            id = "sim_${UUID.randomUUID().toString().take(8)}",
            name = name.ifBlank { "Simulado Geral" },
            banca = banca.ifBlank { "Cebraspe" },
            dateIso = dateIso,
            durationMinutes = durationMinutes.coerceAtLeast(30),
            totalQuestions = safeTotal,
            correct = safeCorr,
            wrong = safeWrong,
            blank = blank,
            netScore = netScore
        )
        updateAndPersist { state ->
            state.copy(simulados = state.simulados + sim)
        }
        showToast("Simulado registrado com sucesso!")
    }

    fun addEssayResult(
        theme: String,
        dateIso: String,
        durationMinutes: Int,
        c1: Int,
        c2: Int,
        c3: Int,
        c4: Int,
        c5: Int,
        notes: String
    ) {
        val essay = EssayResult(
            id = "ess_${UUID.randomUUID().toString().take(8)}",
            theme = theme.ifBlank { "Tema Discursivo" },
            dateIso = dateIso,
            durationMinutes = durationMinutes.coerceAtLeast(15),
            c1 = c1.coerceIn(0, 200),
            c2 = c2.coerceIn(0, 200),
            c3 = c3.coerceIn(0, 200),
            c4 = c4.coerceIn(0, 200),
            c5 = c5.coerceIn(0, 200),
            notes = notes
        )
        updateAndPersist { state ->
            state.copy(essays = state.essays + essay)
        }
        showToast("Redação registrada (Nota: ${essay.totalScore}/1000)!")
    }

    // --- Statistics Filter Updates ---
    fun setStatsPeriodFilter(period: StatsPeriodFilter) {
        _statsFilter.update { it.copy(period = period) }
    }

    fun setStatsSubjectFilter(subjectId: String?) {
        _statsFilter.update { it.copy(selectedSubjectId = subjectId) }
    }

    fun setStatsStudyTypeFilter(studyType: StudyType?) {
        _statsFilter.update { it.copy(selectedStudyType = studyType) }
    }

    fun setStatsBottomTab(tab: StatsBottomTab) {
        _statsFilter.update { it.copy(bottomTab = tab) }
    }

    // --- Backup, Export, Reset & Demo Restore ---
    fun exportBackupJson(): String = storage.serializeToJson(_appState.value)

    fun importBackupJson(rawJson: String): Boolean {
        return try {
            val imported = storage.deserializeFromJson(rawJson)
            _appState.value = imported
            storage.saveState(imported)
            showToast("Backup JSON importado com sucesso!")
            true
        } catch (_: Exception) {
            showToast("Erro ao importar JSON: formato inválido.")
            false
        }
    }

    fun exportSessionsCsv(): String = storage.generateSessionsCsv(_appState.value)

    fun generatePdfReportFile(): File? = storage.generatePerformancePdfReport(_appState.value)

    fun resetAllDataToZero() {
        val defaultSubject = Subject(
            id = "sub_geral",
            name = "Matéria Principal",
            colorHex = "#6366F1",
            knowledgeLevel = 3,
            examWeight = 5,
            allocatedWeeklyMinutes = 240
        )
        val defaultTopic = TopicItem(
            id = "top_geral_1",
            subjectId = defaultSubject.id,
            name = "1. Introdução e Conceitos Base"
        )
        val defaultCycle = CycleItem(
            id = "cyc_init_1",
            subjectId = defaultSubject.id,
            targetMinutes = 120,
            completedMinutes = 0,
            orderIndex = 0
        )
        val cleanState = AppStateSnapshot(
            userName = _appState.value.userName,
            targetExamName = _appState.value.targetExamName,
            weeklyGoalMinutes = 1200,
            dailyGoalMinutes = 180,
            annualGoalHours = 1000,
            isDarkMode = _appState.value.isDarkMode,
            planningModeIsCycle = true,
            subjects = listOf(defaultSubject),
            topics = listOf(defaultTopic),
            sessions = emptyList(),
            cycleItems = listOf(defaultCycle),
            scheduleSlots = emptyList(),
            reviews = emptyList(),
            flashcards = emptyList(),
            errorNotes = emptyList(),
            simulados = emptyList(),
            essays = emptyList()
        )
        _appState.value = cleanState
        storage.saveState(cleanState)
        _timerState.update {
            it.copy(
                selectedSubjectId = defaultSubject.id,
                selectedTopicId = defaultTopic.id,
                selectedTopicName = defaultTopic.name
            )
        }
        showToast("Dados zerados! Pronto para começar do zero.")
    }

    fun restoreDemoData() {
        val demo = DemoDataFactory.createRichDemoSnapshot()
        _appState.value = demo
        storage.saveState(demo)
        showToast("Dados de exemplo de alta performance restaurados!")
    }

    // --- Gamification & Streak Helpers ---
    fun calculateCurrentStreak(sessions: List<StudySession>, today: LocalDate = LocalDate.now()): Int {
        val studiedDates = sessions.filter { it.netMinutes > 0 }.map { it.dateIso }.toSet()
        var streak = 0
        var cursor = if (studiedDates.contains(today.toString())) today else today.minusDays(1)
        while (studiedDates.contains(cursor.toString())) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun calculateRecordStreak(sessions: List<StudySession>): Int {
        val dates = sessions.filter { it.netMinutes > 0 }
            .mapNotNull {
                try {
                    LocalDate.parse(it.dateIso)
                } catch (_: Exception) {
                    null
                }
            }
            .distinct()
            .sorted()
        if (dates.isEmpty()) return 0
        var maxStreak = 1
        var current = 1
        for (i in 1 until dates.size) {
            if (dates[i - 1].plusDays(1) == dates[i]) {
                current++
                if (current > maxStreak) maxStreak = current
            } else {
                current = 1
            }
        }
        return maxStreak
    }

    fun calculateUserBadges(state: AppStateSnapshot): List<BadgeItem> {
        val totalHours = state.sessions.sumOf { it.netMinutes } / 60
        val totalQuestions = state.sessions.sumOf { it.questionsTotal }
        val streak = calculateCurrentStreak(state.sessions)
        val completedReviews = state.reviews.count { it.completed }
        return listOf(
            BadgeItem(
                id = "b_streak7",
                title = "Imparável 7D",
                description = "7 dias seguidos batendo ponto nos estudos",
                unlocked = streak >= 7,
                progressLabel = "${streak.coerceAtMost(7)}/7 dias"
            ),
            BadgeItem(
                id = "b_streak14",
                title = "Lenda da Constância",
                description = "14 dias de ofensiva ininterrupta",
                unlocked = streak >= 14,
                progressLabel = "${streak.coerceAtMost(14)}/14 dias"
            ),
            BadgeItem(
                id = "b_hours50",
                title = "Centurião do Foco",
                description = "50 horas líquidas acumuladas",
                unlocked = totalHours >= 50,
                progressLabel = "${totalHours.coerceAtMost(50)}/50h"
            ),
            BadgeItem(
                id = "b_questions500",
                title = "Mestre das Bancas",
                description = "500 questões resolvidas com registro",
                unlocked = totalQuestions >= 500,
                progressLabel = "${totalQuestions.coerceAtMost(500)}/500 q"
            ),
            BadgeItem(
                id = "b_reviews",
                title = "Memória Blindada",
                description = "Concluir revisões espaçadas programadas",
                unlocked = completedReviews >= 2,
                progressLabel = "${completedReviews.coerceAtMost(2)}/2 rev"
            )
        )
    }

    private fun updateAndPersist(transform: (AppStateSnapshot) -> AppStateSnapshot) {
        _appState.update { current ->
            val updated = transform(current)
            storage.saveState(updated)
            updated
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.stopPlayback()
        timerTickerJob?.cancel()
    }
}
