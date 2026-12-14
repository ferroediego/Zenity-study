package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarViewWeek
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppSection
import com.example.model.FormatUtils
import com.example.model.StudyType
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EditalErrorsScreen
import com.example.ui.screens.ExamsEssaysScreen
import com.example.ui.screens.HistoryBackupScreen
import com.example.ui.screens.PlanningScreen
import com.example.ui.screens.ReviewsFlashcardsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.TimerSessionScreen
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.FocusProTheme
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VibrantIndigo
import com.example.viewmodel.StudyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val studyViewModel: StudyViewModel = viewModel()
            val appState by studyViewModel.appState.collectAsStateWithLifecycle()

            FocusProTheme(darkTheme = appState.isDarkMode) {
                FocusProAppRoot(viewModel = studyViewModel)
            }
        }
    }
}

@Composable
fun FocusProAppRoot(viewModel: StudyViewModel) {
    val appState by viewModel.appState.collectAsStateWithLifecycle()
    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val statsFilter by viewModel.statsFilter.collectAsStateWithLifecycle()
    val toastMsg by viewModel.statusToast.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showGoalsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(toastMsg) {
        toastMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // BackHandler on all secondary sections to return to Dashboard
    if (currentSection != AppSection.DASHBOARD) {
        BackHandler {
            viewModel.navigateTo(AppSection.DASHBOARD)
        }
    }

    val currentStreak = remember(appState.sessions) {
        viewModel.calculateCurrentStreak(appState.sessions)
    }
    val recordStreak = remember(appState.sessions) {
        viewModel.calculateRecordStreak(appState.sessions)
    }
    val userBadges = remember(appState) {
        viewModel.calculateUserBadges(appState)
    }

    // Primary 5 bottom bar items for phones + full 8 module pills in top bar / sidebar
    val primaryNavItems = listOf(
        AppSection.DASHBOARD,
        AppSection.PLANEJAMENTO,
        AppSection.CRONOMETRO,
        AppSection.REVISOES,
        AppSection.ESTATISTICAS
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                GlassTopHeader(
                    appName = "FocusPro",
                    targetExam = appState.targetExamName,
                    isDarkMode = appState.isDarkMode,
                    currentSection = currentSection,
                    isTimerRunning = timerState.isRunning && !timerState.isPaused,
                    timerSeconds = timerState.netStudySeconds,
                    onSelectSection = { viewModel.navigateTo(it) },
                    onStartActivity = { viewModel.launchActivitySession() },
                    onToggleTheme = { viewModel.toggleDarkMode() },
                    onOpenGoals = { showGoalsDialog = true }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tonalElevation = 6.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        primaryNavItems.forEach { sec ->
                            val selected = currentSection == sec
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(sec) },
                                icon = {
                                    Icon(
                                        imageVector = iconForSection(sec),
                                        contentDescription = sec.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = sec.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.White,
                                    selectedTextColor = VibrantIndigo,
                                    indicatorColor = VibrantIndigo,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag("bottom_nav_${sec.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Sidebar / NavigationRail on Desktop / Tablet screens
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppSection.entries.forEach { sec ->
                            NavigationRailItem(
                                selected = currentSection == sec,
                                onClick = { viewModel.navigateTo(sec) },
                                icon = {
                                    Icon(
                                        imageVector = iconForSection(sec),
                                        contentDescription = sec.label
                                    )
                                },
                                label = { Text(sec.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("rail_nav_${sec.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = currentSection,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "section_transition"
                    ) { section ->
                        when (section) {
                            AppSection.DASHBOARD -> DashboardScreen(
                                state = appState,
                                streakDays = currentStreak,
                                badges = userBadges,
                                onStartActivity = { viewModel.launchActivitySession() },
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                            AppSection.PLANEJAMENTO -> PlanningScreen(
                                state = appState,
                                onSetPlanningMode = { viewModel.setPlanningMode(it) },
                                onUpdateSubjectParameters = { subId, know, weight ->
                                    viewModel.updateSubjectWeightAndDifficulty(subId, know, weight)
                                },
                                onGenerateIntelligentCycle = { hours ->
                                    viewModel.generateIntelligentCycle(hours)
                                },
                                onResetCycleProgress = { viewModel.resetCycleProgress() },
                                onAddSubject = { name, hex, know, weight ->
                                    viewModel.addSubject(name, hex, know, weight)
                                },
                                onAddScheduleSlot = { day, subId, start, dur, hint ->
                                    viewModel.addScheduleSlot(day, subId, start, dur, hint)
                                },
                                onDeleteScheduleSlot = { viewModel.deleteScheduleSlot(it) },
                                onStartStudyFromCycle = { subId, cycId ->
                                    viewModel.launchActivitySession(
                                        subjectId = subId,
                                        studyType = StudyType.TEORIA,
                                        cycleItemId = cycId.ifBlank { null }
                                    )
                                }
                            )
                            AppSection.CRONOMETRO -> TimerSessionScreen(
                                state = appState,
                                timerState = timerState,
                                onSetRegistrationMode = { viewModel.setRegistrationMode(it) },
                                onSetTimerMode = { viewModel.setTimerMode(it) },
                                onUpdateTimerPresets = { c, pf, pb ->
                                    viewModel.updateTimerPresetConfig(c, pf, pb)
                                },
                                onStartOrResume = { viewModel.startOrResumeTimer() },
                                onPause = { viewModel.pauseTimer() },
                                onReset = { viewModel.resetTimerCounters() },
                                onSelectSound = { viewModel.selectFocusSound(it) },
                                onVolumeChange = { viewModel.setFocusSoundVolume(it) },
                                onUpdateFormSelection = { subId, topId, topName, sType ->
                                    viewModel.updateTimerFormSelection(subId, topId, topName, sType)
                                },
                                onSaveSession = { subId, topId, topName, dIso, sTime, netM, pauseM, sType, qTot, qCorr, pages, stop, notes, schedRev, revInt ->
                                    viewModel.saveStudySession(
                                        subjectId = subId,
                                        topicId = topId,
                                        topicName = topName,
                                        dateIso = dIso,
                                        startTime = sTime,
                                        netMinutes = netM,
                                        pauseMinutes = pauseM,
                                        studyType = sType,
                                        questionsTotal = qTot,
                                        questionsCorrect = qCorr,
                                        pagesRead = pages,
                                        stopPoint = stop,
                                        notes = notes,
                                        scheduleReviews = schedRev,
                                        reviewIntervals = revInt
                                    )
                                }
                            )
                            AppSection.REVISOES -> ReviewsFlashcardsScreen(
                                state = appState,
                                onStartReviewTimer = { rev ->
                                    viewModel.launchActivitySession(
                                        subjectId = rev.subjectId,
                                        topicName = rev.topicName,
                                        studyType = StudyType.REVISAO,
                                        reviewId = rev.id
                                    )
                                },
                                onToggleReviewCompleted = { viewModel.toggleReviewCompleted(it) },
                                onAddFlashcard = { subId, top, front, back ->
                                    viewModel.addFlashcard(subId, top, front, back)
                                },
                                onRateFlashcard = { cardId, qIdx ->
                                    viewModel.rateFlashcard(cardId, qIdx)
                                }
                            )
                            AppSection.EDITAL -> EditalErrorsScreen(
                                state = appState,
                                onToggleTopicCheck = { topId, cType ->
                                    viewModel.toggleTopicCheck(topId, cType)
                                },
                                onAddTopic = { subId, name -> viewModel.addTopic(subId, name) },
                                onAddErrorNote = { subId, top, stmt, reason, exp ->
                                    viewModel.addErrorNote(subId, top, stmt, reason, exp)
                                },
                                onToggleErrorResolved = { viewModel.toggleErrorResolved(it) },
                                onDeleteErrorNote = { viewModel.deleteErrorNote(it) }
                            )
                            AppSection.SIMULADOS -> ExamsEssaysScreen(
                                state = appState,
                                onAddSimulado = { name, banca, date, dur, tot, corr, wrong, pen ->
                                    viewModel.addSimulado(name, banca, date, dur, tot, corr, wrong, pen)
                                },
                                onAddEssay = { theme, date, dur, c1, c2, c3, c4, c5, notes ->
                                    viewModel.addEssayResult(theme, date, dur, c1, c2, c3, c4, c5, notes)
                                }
                            )
                            AppSection.ESTATISTICAS -> StatisticsScreen(
                                state = appState,
                                filterState = statsFilter,
                                recordStreakDays = recordStreak,
                                onSetPeriod = { viewModel.setStatsPeriodFilter(it) },
                                onSetSubjectFilter = { viewModel.setStatsSubjectFilter(it) },
                                onSetStudyTypeFilter = { viewModel.setStatsStudyTypeFilter(it) },
                                onSetBottomTab = { viewModel.setStatsBottomTab(it) }
                            )
                            AppSection.HISTORICO -> HistoryBackupScreen(
                                state = appState,
                                onEditSession = { subId, topId, topName, dIso, sTime, netM, pauseM, sType, qTot, qCorr, pages, stop, notes, schedRev, revInt, existingId ->
                                    viewModel.saveStudySession(
                                        subjectId = subId,
                                        topicId = topId,
                                        topicName = topName,
                                        dateIso = dIso,
                                        startTime = sTime,
                                        netMinutes = netM,
                                        pauseMinutes = pauseM,
                                        studyType = sType,
                                        questionsTotal = qTot,
                                        questionsCorrect = qCorr,
                                        pagesRead = pages,
                                        stopPoint = stop,
                                        notes = notes,
                                        scheduleReviews = schedRev,
                                        reviewIntervals = revInt,
                                        existingSessionId = existingId
                                    )
                                },
                                onDeleteSession = { viewModel.deleteSession(it) },
                                onExportJson = { viewModel.exportBackupJson() },
                                onImportJson = { viewModel.importBackupJson(it) },
                                onExportCsv = { viewModel.exportSessionsCsv() },
                                onGeneratePdf = { viewModel.generatePdfReportFile() },
                                onResetAllData = { viewModel.resetAllDataToZero() },
                                onRestoreDemoData = { viewModel.restoreDemoData() },
                                onShowToast = { viewModel.showToast(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGoalsDialog) {
        var userName by remember { mutableStateOf(appState.userName) }
        var targetExam by remember { mutableStateOf(appState.targetExamName) }
        var weeklyHrsStr by remember { mutableStateOf((appState.weeklyGoalMinutes / 60).toString()) }
        var dailyMinStr by remember { mutableStateOf(appState.dailyGoalMinutes.toString()) }
        var annualHrsStr by remember { mutableStateOf(appState.annualGoalHours.toString()) }

        AlertDialog(
            onDismissRequest = { showGoalsDialog = false },
            title = { Text("Configurar Perfil & Metas") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = userName,
                        onValueChange = { userName = it },
                        label = { Text("Seu Nome") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetExam,
                        onValueChange = { targetExam = it },
                        label = { Text("Concurso / Prova Alvo") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weeklyHrsStr,
                            onValueChange = { weeklyHrsStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Meta Semanal (h)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dailyMinStr,
                            onValueChange = { dailyMinStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Meta Diária (min)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = annualHrsStr,
                        onValueChange = { annualHrsStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Meta Anual (horas)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateUserGoals(
                            userName = userName,
                            targetExam = targetExam,
                            weeklyGoalMin = (weeklyHrsStr.toIntOrNull() ?: 26) * 60,
                            dailyGoalMin = dailyMinStr.toIntOrNull() ?: 220,
                            annualGoalHrs = annualHrsStr.toIntOrNull() ?: 1200
                        )
                        showGoalsDialog = false
                    }
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalsDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun GlassTopHeader(
    appName: String,
    targetExam: String,
    isDarkMode: Boolean,
    currentSection: AppSection,
    isTimerRunning: Boolean,
    timerSeconds: Long,
    onSelectSection: (AppSection) -> Unit,
    onStartActivity: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenGoals: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(VibrantIndigo),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = appName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = targetExam,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isTimerRunning) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(EmeraldAccent.copy(alpha = 0.18f))
                                .border(1.dp, EmeraldAccent, RoundedCornerShape(50))
                                .clickable { onSelectSection(AppSection.CRONOMETRO) }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldAccent)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = FormatUtils.formatSecondsToHms(timerSeconds),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = EmeraldAccent
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(VibrantIndigo)
                                .clickable { onStartActivity() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("header_start_activity_btn"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Iniciar Atividade",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Estudar",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenGoals,
                        modifier = Modifier.testTag("btn_open_goals")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Configurar Metas"
                        )
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("btn_toggle_theme")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Alternar Modo Escuro / Claro",
                            tint = if (isDarkMode) Color(0xFFFBBF24) else VibrantIndigo
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Horizontal Module Pills so all 8 modules are 1-tap accessible on any screen size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppSection.entries.forEach { section ->
                    val isSelected = currentSection == section
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) VibrantIndigo
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            )
                            .clickable { onSelectSection(section) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("top_pill_${section.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = iconForSection(section),
                            contentDescription = null,
                            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = section.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

private fun iconForSection(section: AppSection): ImageVector = when (section) {
    AppSection.DASHBOARD -> Icons.Default.Dashboard
    AppSection.PLANEJAMENTO -> Icons.Default.CalendarViewWeek
    AppSection.CRONOMETRO -> Icons.Default.Timer
    AppSection.REVISOES -> Icons.Default.Style
    AppSection.EDITAL -> Icons.AutoMirrored.Filled.Assignment
    AppSection.SIMULADOS -> Icons.AutoMirrored.Filled.FactCheck
    AppSection.ESTATISTICAS -> Icons.Default.BarChart
    AppSection.HISTORICO -> Icons.Default.History
}
