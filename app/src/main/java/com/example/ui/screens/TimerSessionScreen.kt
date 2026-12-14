package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppStateSnapshot
import com.example.model.FocusSoundType
import com.example.model.FormatUtils
import com.example.model.RegistrationMode
import com.example.model.StudyType
import com.example.model.TimerMode
import com.example.ui.components.BentoCard
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VibrantIndigo
import com.example.viewmodel.ActiveTimerUiState
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimerSessionScreen(
    state: AppStateSnapshot,
    timerState: ActiveTimerUiState,
    onSetRegistrationMode: (RegistrationMode) -> Unit,
    onSetTimerMode: (TimerMode) -> Unit,
    onUpdateTimerPresets: (Int, Int, Int) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onReset: () -> Unit,
    onSelectSound: (FocusSoundType) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onUpdateFormSelection: (String, String, String, StudyType) -> Unit,
    onSaveSession: (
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
        reviewIntervals: List<Int>
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val todayStr = remember { LocalDate.now().toString() }
    val defaultStartStr = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }

    var dateIso by remember { mutableStateOf(todayStr) }
    var startTime by remember { mutableStateOf(defaultStartStr) }
    var manualNetMinutes by remember { mutableStateOf("60") }
    var manualPauseMinutes by remember { mutableStateOf("10") }
    var questionsTotalStr by remember { mutableStateOf("20") }
    var questionsCorrectStr by remember { mutableStateOf("17") }
    var pagesReadStr by remember { mutableStateOf("15") }
    var stopPoint by remember { mutableStateOf("") }
    var sessionNotes by remember { mutableStateOf("") }
    var scheduleReviews by remember { mutableStateOf(true) }
    var reviewByDayOfWeekMode by remember { mutableIntStateOf(0) } // 0 = Periódica, 1 = Dia da Semana
    val selectedIntervals = remember { mutableStateListOf(1, 7, 14, 30) }
    var showTimerConfigDialog by remember { mutableStateOf(false) }

    val activeSubId = timerState.selectedSubjectId.ifBlank { state.subjects.firstOrNull()?.id.orEmpty() }
    val subjectTopics = remember(state.topics, activeSubId) {
        state.topics.filter { it.subjectId == activeSubId }
    }
    val activeTopicId = timerState.selectedTopicId.ifBlank { subjectTopics.firstOrNull()?.id.orEmpty() }
    val activeTopicName = timerState.selectedTopicName.ifBlank { subjectTopics.firstOrNull()?.name ?: "Estudo Geral" }

    // Keep topic aligned when subject changes
    LaunchedEffect(activeSubId) {
        if (subjectTopics.none { it.id == activeTopicId }) {
            val firstTop = subjectTopics.firstOrNull()
            onUpdateFormSelection(
                activeSubId,
                firstTop?.id.orEmpty(),
                firstTop?.name ?: "Estudo Geral",
                timerState.selectedStudyType
            )
        }
    }

    val qTotalInt = questionsTotalStr.toIntOrNull() ?: 0
    val qCorrInt = (questionsCorrectStr.toIntOrNull() ?: 0).coerceAtMost(qTotalInt)
    val autoAccuracyPct = if (qTotalInt > 0) ((qCorrInt * 100f) / qTotalInt).toInt() else 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("timer_session_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header & Registration Mode Switcher (Cronômetro vs Manual)
        item {
            BentoCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Central de Foco & Registro",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cronômetro de tempo líquido + Sons de foco + Revisões",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showTimerConfigDialog = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Configurar tempos do Timer")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onSetRegistrationMode(RegistrationMode.CRONOMETRO) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_cronometro_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerState.registrationMode == RegistrationMode.CRONOMETRO) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (timerState.registrationMode == RegistrationMode.CRONOMETRO) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Modo Cronômetro")
                        }
                        Button(
                            onClick = { onSetRegistrationMode(RegistrationMode.MANUAL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mode_manual_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerState.registrationMode == RegistrationMode.MANUAL) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (timerState.registrationMode == RegistrationMode.MANUAL) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.EditCalendar, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Modo Manual")
                        }
                    }
                }
            }
        }

        // 2. Real-time Timer Display & Controls (when in Cronômetro mode)
        if (timerState.registrationMode == RegistrationMode.CRONOMETRO) {
            item {
                BentoCard(accentColorHex = if (timerState.isPomodoroBreakPhase) "#F59E0B" else "#6366F1") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Timer Mode Selector Chips: Livre, Temporizador, Pomodoro
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TimerMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = timerState.timerMode == mode,
                                    onClick = { onSetTimerMode(mode) },
                                    label = { Text(mode.displayName) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val mainClockDisplay = when (timerState.timerMode) {
                            TimerMode.LIVRE -> FormatUtils.formatSecondsToHms(timerState.netStudySeconds)
                            TimerMode.TEMPORIZADOR, TimerMode.POMODORO -> FormatUtils.formatSecondsToHms(timerState.currentPhaseRemainingSeconds)
                        }

                        if (timerState.timerMode == TimerMode.POMODORO) {
                            Text(
                                text = if (timerState.isPomodoroBreakPhase) {
                                    "PAUSA POMODORO (${timerState.pomodoroBreakMinutes} min) • Ciclos: ${timerState.pomodoroCompletedCycles}"
                                } else {
                                    "FOCO POMODORO (${timerState.pomodoroFocusMinutes} min) • Ciclos: ${timerState.pomodoroCompletedCycles}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (timerState.isPomodoroBreakPhase) AmberAccent else EmeraldAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        Text(
                            text = mainClockDisplay,
                            style = MaterialTheme.typography.displayLarge,
                            color = if (timerState.isRunning && !timerState.isPaused) EmeraldAccent else MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // 3 Separate Real-Time Counters: Tempo Líquido, Tempo de Pausa, Tempo Total
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TimerMetricPill(
                                label = "Tempo Líquido",
                                value = FormatUtils.formatSecondsToHms(timerState.netStudySeconds),
                                accent = EmeraldAccent,
                                modifier = Modifier.weight(1f)
                            )
                            TimerMetricPill(
                                label = "Tempo Pausa",
                                value = FormatUtils.formatSecondsToHms(timerState.pauseSeconds),
                                accent = AmberAccent,
                                modifier = Modifier.weight(1f)
                            )
                            TimerMetricPill(
                                label = "Tempo Total",
                                value = FormatUtils.formatSecondsToHms(timerState.totalElapsedSeconds),
                                accent = VibrantIndigo,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Play / Pause / Reset Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!timerState.isRunning || timerState.isPaused) {
                                Button(
                                    onClick = onStartOrResume,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("timer_start_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (timerState.isPaused) "Retomar Foco" else "Iniciar Cronômetro", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = onPause,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("timer_pause_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = AmberAccent, contentColor = Color.Black),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Pause, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pausar (Conta Pausa)", fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedButton(
                                onClick = onReset,
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Default.Replay, contentDescription = "Zerar cronômetro")
                            }
                        }
                    }
                }
            }

            // 3. Built-in Ambient Focus Sound Player (Web Audio API style via AudioTrack)
            item {
                BentoCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = null,
                                    tint = VibrantIndigo
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Player de Sons de Foco Embutido",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Sintetizador acústico em tempo real para imersão",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${(timerState.soundVolume * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = VibrantIndigo
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FocusSoundType.entries.forEach { sound ->
                                FilterChip(
                                    selected = timerState.activeSound == sound,
                                    onClick = { onSelectSound(sound) },
                                    label = { Text(sound.displayName) }
                                )
                            }
                        }

                        if (timerState.activeSound != FocusSoundType.NONE) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Volume",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = timerState.soundVolume,
                                    onValueChange = onVolumeChange,
                                    valueRange = 0.05f..1f,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Post-Session & Manual Registration Form
        item {
            BentoCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Formulário de Registro da Sessão",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Subject Selection
                    Text("1. Matéria:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.subjects.forEach { sub ->
                            val isSelected = sub.id == activeSubId
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val firstTop = state.topics.firstOrNull { it.subjectId == sub.id }
                                    onUpdateFormSelection(
                                        sub.id,
                                        firstTop?.id.orEmpty(),
                                        firstTop?.name ?: "Estudo Geral",
                                        timerState.selectedStudyType
                                    )
                                },
                                label = { Text(sub.name) }
                            )
                        }
                    }

                    // Topic Selection
                    Text("2. Conteúdo / Tópico do Edital:", style = MaterialTheme.typography.labelLarge)
                    if (subjectTopics.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            subjectTopics.forEach { top ->
                                FilterChip(
                                    selected = top.id == activeTopicId,
                                    onClick = {
                                        onUpdateFormSelection(
                                            activeSubId,
                                            top.id,
                                            top.name,
                                            timerState.selectedStudyType
                                        )
                                    },
                                    label = { Text(top.name) }
                                )
                            }
                        }
                    }

                    // Study Type Selection
                    Text("3. Tipo de Estudo:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudyType.entries.forEach { sType ->
                            FilterChip(
                                selected = timerState.selectedStudyType == sType,
                                onClick = {
                                    onUpdateFormSelection(
                                        activeSubId,
                                        activeTopicId,
                                        activeTopicName,
                                        sType
                                    )
                                },
                                label = { Text(sType.displayName) }
                            )
                        }
                    }

                    // Manual Date / Time / Duration fields (always editable so user can adjust or log manually)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = dateIso,
                            onValueChange = { dateIso = it },
                            label = { Text("Data (AAAA-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("Início (HH:mm)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (timerState.registrationMode == RegistrationMode.MANUAL) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = manualNetMinutes,
                                onValueChange = { manualNetMinutes = it.filter { c -> c.isDigit() } },
                                label = { Text("Estudo Líquido (min)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = manualPauseMinutes,
                                onValueChange = { manualPauseMinutes = it.filter { c -> c.isDigit() } },
                                label = { Text("Tempo Pausa (min)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Exercise Tracking + Automatic Accuracy Calculation
                    Text("4. Registro de Exercícios e Desempenho:", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = questionsTotalStr,
                            onValueChange = { questionsTotalStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Total Questões") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = questionsCorrectStr,
                            onValueChange = { questionsCorrectStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Nº Acertos") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldAccent.copy(alpha = 0.15f))
                                .border(1.dp, EmeraldAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$autoAccuracyPct%",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Acerto", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // Pages Read & Stop Point (Ponto de Parada)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = pagesReadStr,
                            onValueChange = { pagesReadStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Páginas Lidas") },
                            singleLine = true,
                            modifier = Modifier.weight(0.38f)
                        )
                        OutlinedTextField(
                            value = stopPoint,
                            onValueChange = { stopPoint = it },
                            label = { Text("Ponto de Parada (ex: Pág. 45 / Aula 03)") },
                            singleLine = true,
                            modifier = Modifier.weight(0.62f)
                        )
                    }

                    // Session Notes
                    OutlinedTextField(
                        value = sessionNotes,
                        onValueChange = { sessionNotes = it },
                        label = { Text("Anotações e Resumo da Sessão") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    // Schedule Spaced Reviews Switch + Multi-interval Selector (1, 3, 5, 7, 10, 14, 30, 60 dias)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Agendar Revisões Espaçadas",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Gera automaticamente cards no Painel de Revisões",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = scheduleReviews,
                            onCheckedChange = { scheduleReviews = it }
                        )
                    }

                    if (scheduleReviews) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = reviewByDayOfWeekMode == 0,
                                onClick = { reviewByDayOfWeekMode = 0 },
                                label = { Text("Periódica (Dias)") }
                            )
                            FilterChip(
                                selected = reviewByDayOfWeekMode == 1,
                                onClick = { reviewByDayOfWeekMode = 1 },
                                label = { Text("Ciclo Semanal Fixo") }
                            )
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(1, 3, 5, 7, 10, 14, 30, 60).forEach { interval ->
                                val isChosen = selectedIntervals.contains(interval)
                                FilterChip(
                                    selected = isChosen,
                                    onClick = {
                                        if (isChosen && selectedIntervals.size > 1) {
                                            selectedIntervals.remove(interval)
                                        } else if (!isChosen) {
                                            selectedIntervals.add(interval)
                                        }
                                    },
                                    label = { Text("+${interval}d") }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            val computedNetMin = if (timerState.registrationMode == RegistrationMode.CRONOMETRO) {
                                ((timerState.netStudySeconds / 60L).toInt()).coerceAtLeast(
                                    manualNetMinutes.toIntOrNull() ?: 45
                                )
                            } else {
                                manualNetMinutes.toIntOrNull() ?: 60
                            }
                            val computedPauseMin = if (timerState.registrationMode == RegistrationMode.CRONOMETRO) {
                                (timerState.pauseSeconds / 60L).toInt()
                            } else {
                                manualPauseMinutes.toIntOrNull() ?: 0
                            }

                            onSaveSession(
                                activeSubId,
                                activeTopicId,
                                activeTopicName,
                                dateIso,
                                startTime,
                                computedNetMin,
                                computedPauseMin,
                                timerState.selectedStudyType,
                                qTotalInt,
                                qCorrInt,
                                pagesReadStr.toIntOrNull() ?: 0,
                                stopPoint,
                                sessionNotes,
                                scheduleReviews,
                                selectedIntervals.toList()
                            )
                            stopPoint = ""
                            sessionNotes = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_session_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VibrantIndigo,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Finalizar e Salvar Sessão de Estudo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showTimerConfigDialog) {
        var countdownStr by remember { mutableStateOf(timerState.countdownTargetMinutes.toString()) }
        var pomFocusStr by remember { mutableStateOf(timerState.pomodoroFocusMinutes.toString()) }
        var pomBreakStr by remember { mutableStateOf(timerState.pomodoroBreakMinutes.toString()) }

        AlertDialog(
            onDismissRequest = { showTimerConfigDialog = false },
            title = { Text("Configurar Tempos do Cronômetro") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = countdownStr,
                        onValueChange = { countdownStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Temporizador Regressivo (min)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pomFocusStr,
                        onValueChange = { pomFocusStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Pomodoro — Tempo de Foco (min)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = pomBreakStr,
                        onValueChange = { pomBreakStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Pomodoro — Tempo de Pausa (min)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateTimerPresets(
                            countdownStr.toIntOrNull() ?: 50,
                            pomFocusStr.toIntOrNull() ?: 25,
                            pomBreakStr.toIntOrNull() ?: 5
                        )
                        showTimerConfigDialog = false
                    }
                ) {
                    Text("Aplicar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimerConfigDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TimerMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
