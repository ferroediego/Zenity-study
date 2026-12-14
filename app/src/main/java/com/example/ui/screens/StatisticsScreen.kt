package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.FormatUtils
import com.example.model.StatsBottomTab
import com.example.model.StatsPeriodFilter
import com.example.model.StudyType
import com.example.ui.components.AnnualGitHubHeatmap
import com.example.ui.components.BentoCard
import com.example.ui.components.DonutSliceData
import com.example.ui.components.LineChartPoint
import com.example.ui.components.MonthlyConsistencyCalendar
import com.example.ui.components.SmoothLinePerformanceChart
import com.example.ui.components.SubjectDonutChart
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.parseHexColor
import com.example.viewmodel.StatsFilterState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun StatisticsScreen(
    state: AppStateSnapshot,
    filterState: StatsFilterState,
    recordStreakDays: Int,
    onSetPeriod: (StatsPeriodFilter) -> Unit,
    onSetSubjectFilter: (String?) -> Unit,
    onSetStudyTypeFilter: (StudyType?) -> Unit,
    onSetBottomTab: (StatsBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    var monthOffset by remember { mutableIntStateOf(0) } // 0 = current month, -1 = previous month
    val displayedYearMonth = remember(today, monthOffset) {
        YearMonth.from(today).plusMonths(monthOffset.toLong())
    }

    // Filter sessions globally by Period, Subject, and StudyType
    val filteredSessions = remember(state.sessions, filterState, today) {
        val startDate = when (filterState.period) {
            StatsPeriodFilter.DIA -> today
            StatsPeriodFilter.SEMANA -> today.minusDays(6)
            StatsPeriodFilter.MES -> today.minusDays(29)
            StatsPeriodFilter.PERSONALIZADO -> today.minusDays(89)
            StatsPeriodFilter.ANO -> today.minusDays(364)
        }
        state.sessions.filter { s ->
            val dateOk = try {
                !LocalDate.parse(s.dateIso).isBefore(startDate)
            } catch (_: Exception) {
                false
            }
            val subOk = filterState.selectedSubjectId == null || s.subjectId == filterState.selectedSubjectId
            val typeOk = filterState.selectedStudyType == null || s.studyType == filterState.selectedStudyType
            dateOk && subOk && typeOk
        }
    }

    val dailyMinutesAll = remember(state.sessions) {
        state.sessions.groupBy { it.dateIso }
            .mapValues { (_, list) -> list.sumOf { it.netMinutes } }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("statistics_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Global Filters Card (Period, Subject, StudyType)
        item {
            BentoCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Estatísticas & Mapas de Consistência",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    // Period Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatsPeriodFilter.entries.forEach { period ->
                            FilterChip(
                                selected = filterState.period == period,
                                onClick = { onSetPeriod(period) },
                                label = { Text(period.displayName) }
                            )
                        }
                    }

                    // Subject Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = filterState.selectedSubjectId == null,
                            onClick = { onSetSubjectFilter(null) },
                            label = { Text("Todas Matérias") }
                        )
                        state.subjects.forEach { sub ->
                            FilterChip(
                                selected = filterState.selectedSubjectId == sub.id,
                                onClick = { onSetSubjectFilter(sub.id) },
                                label = { Text(sub.name) }
                            )
                        }
                    }

                    // Study Type Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = filterState.selectedStudyType == null,
                            onClick = { onSetStudyTypeFilter(null) },
                            label = { Text("Todos Tipos") }
                        )
                        StudyType.entries.forEach { st ->
                            FilterChip(
                                selected = filterState.selectedStudyType == st,
                                onClick = { onSetStudyTypeFilter(st) },
                                label = { Text(st.displayName) }
                            )
                        }
                    }
                }
            }
        }

        // 2. Monthly Consistency Calendar (Verde, Amarelo, Vermelho, Cinza)
        item {
            val monthDays = (1..displayedYearMonth.lengthOfMonth()).map {
                displayedYearMonth.atDay(it).toString()
            }
            val monthMinutes = monthDays.sumOf { dailyMinutesAll[it] ?: 0 }
            val monthStudiedDays = monthDays.count { (dailyMinutesAll[it] ?: 0) > 0 }
            val monthTargetTotal = (displayedYearMonth.lengthOfMonth() * state.dailyGoalMinutes).coerceAtLeast(1)
            val monthGoalPct = ((monthMinutes * 100f) / monthTargetTotal).toInt().coerceIn(0, 100)
            val monthTitle = displayedYearMonth.month
                .getDisplayName(TextStyle.FULL, Locale("pt", "BR"))
                .replaceFirstChar { it.uppercase() } + " ${displayedYearMonth.year}"

            BentoCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Calendário Mensal de Constância",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = monthTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = VibrantIndigo
                            )
                        }
                        Row {
                            IconButton(onClick = { monthOffset -= 1 }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Mês anterior")
                            }
                            IconButton(onClick = { if (monthOffset < 0) monthOffset += 1 }) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Próximo mês")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    MonthlyConsistencyCalendar(
                        yearMonth = displayedYearMonth,
                        dailyMinutesMap = dailyMinutesAll,
                        dailyGoalMinutes = state.dailyGoalMinutes
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    // Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot("Meta batida", EmeraldAccent)
                        LegendDot("Parcial", AmberAccent)
                        LegendDot("Abaixo", RoseError)
                        LegendDot("Sem estudo", MaterialTheme.colorScheme.outline)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    // Summary metrics below calendar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatMiniCard(
                            title = "% Meta no Mês",
                            value = "$monthGoalPct%",
                            accent = EmeraldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniCard(
                            title = "Dias Estudados",
                            value = "$monthStudiedDays dias",
                            accent = VibrantIndigo,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniCard(
                            title = "Horas no Mês",
                            value = FormatUtils.formatMinutesToHm(monthMinutes),
                            accent = AmberAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Annual GitHub-Style Heatmap + 3 Annual Summary Cards
        item {
            val yearSessions = state.sessions.filter { it.dateIso.startsWith(today.year.toString()) }
            val annualStudiedHours = yearSessions.sumOf { it.netMinutes } / 60
            val annualDaysCount = yearSessions.filter { it.netMinutes > 0 }.map { it.dateIso }.distinct().size

            BentoCard(accentColorHex = "#6366F1") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Mapa de Calor Anual (Intensidade de Foco)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Histórico visual de constância ao longo das semanas do ano",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AnnualGitHubHeatmap(
                        dailyMinutesMap = dailyMinutesAll,
                        dailyGoalMinutes = state.dailyGoalMinutes,
                        today = today
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatMiniCard(
                            title = "Horas Ano vs Meta",
                            value = "${annualStudiedHours}h / ${state.annualGoalHours}h",
                            accent = VibrantIndigo,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniCard(
                            title = "Sequência Recorde",
                            value = "$recordStreakDays dias",
                            accent = AmberAccent,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniCard(
                            title = "Dias no Ano",
                            value = "$annualDaysCount dias",
                            accent = EmeraldAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 4. Analytical Donut Chart: Time Distribution per Subject
        item {
            val slices = state.subjects.map { sub ->
                val mins = filteredSessions.filter { it.subjectId == sub.id }.sumOf { it.netMinutes }
                DonutSliceData(
                    label = sub.name,
                    minutes = mins,
                    colorHex = sub.colorHex
                )
            }

            BentoCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Distribuição de Tempo por Matéria",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Horas líquidas e percentual exato no período filtrado",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SubjectDonutChart(slices = slices)
                }
            }
        }

        // 5. Exercise Accuracy Evolution Chart over Time
        item {
            val accuracyPoints = filteredSessions
                .filter { it.questionsTotal > 0 }
                .sortedBy { it.dateIso }
                .takeLast(8)
                .map { s ->
                    LineChartPoint(
                        label = FormatUtils.formatIsoShortBr(s.dateIso),
                        value = s.accuracyPercent.toFloat()
                    )
                }

            BentoCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Evolução de Desempenho em Exercícios (%)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Taxa de acerto nas baterias de questões do período",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SmoothLinePerformanceChart(
                        points = accuracyPoints,
                        maxValue = 100f,
                        lineColor = EmeraldAccent,
                        unitSuffix = "%"
                    )
                }
            }
        }

        // 6. Bottom Switcher Tabs: Tempo, Exercícios, Páginas, Eficiência
        item {
            BentoCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Raio-X Analítico por Dimensão",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatsBottomTab.entries.forEach { tab ->
                            Button(
                                onClick = { onSetBottomTab(tab) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (filterState.bottomTab == tab) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (filterState.bottomTab == tab) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                Text(tab.displayName, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.subjects.forEach { sub ->
                            val subSessions = filteredSessions.filter { it.subjectId == sub.id }
                            val netMin = subSessions.sumOf { it.netMinutes }
                            val pauseMin = subSessions.sumOf { it.pauseMinutes }
                            val totMin = (netMin + pauseMin).coerceAtLeast(1)
                            val qTot = subSessions.sumOf { it.questionsTotal }
                            val qCorr = subSessions.sumOf { it.questionsCorrect }
                            val pages = subSessions.sumOf { it.pagesRead }
                            val sColor = parseHexColor(sub.colorHex)

                            val (metricLabel, progressVal) = when (filterState.bottomTab) {
                                StatsBottomTab.TEMPO -> {
                                    "${FormatUtils.formatMinutesToHm(netMin)} líquidas (${subSessions.size} sessões)" to
                                        (netMin / 600f).coerceIn(0f, 1f)
                                }
                                StatsBottomTab.EXERCICIOS -> {
                                    val acc = if (qTot > 0) (qCorr * 100) / qTot else 0
                                    "$qCorr/$qTot acertos ($acc%)" to (acc / 100f).coerceIn(0f, 1f)
                                }
                                StatsBottomTab.PAGINAS -> {
                                    val pagesPerHour = if (netMin > 0) String.format(Locale.US, "%.1f pág/h", (pages * 60f) / netMin) else "0 pág/h"
                                    "$pages páginas ($pagesPerHour)" to (pages / 150f).coerceIn(0f, 1f)
                                }
                                StatsBottomTab.EFICIENCIA -> {
                                    val liqRatio = if (netMin > 0) ((netMin * 100f) / totMin).toInt() else 0
                                    "Foco Líquido: $liqRatio% (Pausa: ${pauseMin}m)" to (liqRatio / 100f).coerceIn(0f, 1f)
                                }
                            }

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = sub.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = metricLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = sColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { progressVal },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = sColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatMiniCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
