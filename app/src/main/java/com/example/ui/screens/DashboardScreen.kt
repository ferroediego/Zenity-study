package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppSection
import com.example.model.AppStateSnapshot
import com.example.model.BadgeItem
import com.example.model.FormatUtils
import com.example.ui.components.BarChartEntry
import com.example.ui.components.BentoCard
import com.example.ui.components.DayProgressRing
import com.example.ui.components.RoundedVerticalBarChart
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.parseHexColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
fun DashboardScreen(
    state: AppStateSnapshot,
    streakDays: Int,
    badges: List<BadgeItem>,
    onStartActivity: () -> Unit,
    onNavigate: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    var topSubjectsPeriodIndex by remember { mutableIntStateOf(1) } // 0 = Hoje, 1 = Semana, 2 = Mês

    // Calculate XP and Level from total net study minutes + questions resolved
    val totalMinutesAllTime = state.sessions.sumOf { it.netMinutes }
    val totalQuestionsAllTime = state.sessions.sumOf { it.questionsTotal }
    val totalXp = (totalMinutesAllTime * 10) + (totalQuestionsAllTime * 5)
    val userLevel = (totalXp / 2500) + 1
    val xpInCurrentLevel = totalXp % 2500
    val xpProgress = (xpInCurrentLevel / 2500f).coerceIn(0f, 1f)

    // Current Week (Monday .. Sunday) calculations
    val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekDates = (0..6).map { startOfWeek.plusDays(it.toLong()) }
    val dailyMinutesMap = remember(state.sessions) {
        state.sessions.groupBy { it.dateIso }
            .mapValues { (_, list) -> list.sumOf { it.netMinutes } }
    }
    val weeklyStudiedMinutes = (0..6).sumOf { offset ->
        val dIso = today.minusDays(offset.toLong()).toString()
        dailyMinutesMap[dIso] ?: 0
    }
    val weeklyGoalPct = ((weeklyStudiedMinutes * 100f) / state.weeklyGoalMinutes.coerceAtLeast(1))
        .toInt().coerceIn(0, 100)

    // Last 7 days bar chart entries
    val last7DaysEntries = remember(state.sessions, today) {
        (6 downTo 0).map { daysBack ->
            val date = today.minusDays(daysBack.toLong())
            val mins = dailyMinutesMap[date.toString()] ?: 0
            BarChartEntry(
                label = FormatUtils.dayOfWeekShortPt(date.dayOfWeek.value),
                minutes = mins,
                isHighlighted = daysBack == 0
            )
        }
    }

    // Most studied subjects for selected period (Hoje, Semana, Mês)
    val filteredPeriodSessions = remember(state.sessions, topSubjectsPeriodIndex, today) {
        val cutoff = when (topSubjectsPeriodIndex) {
            0 -> today
            1 -> today.minusDays(6)
            else -> today.minusDays(29)
        }
        state.sessions.filter {
            try {
                !LocalDate.parse(it.dateIso).isBefore(cutoff)
            } catch (_: Exception) {
                false
            }
        }
    }

    val dueReviewsCount = remember(state.reviews, today) {
        state.reviews.count { !it.completed && it.scheduledDateIso <= today.toString() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Banner + Motivational Header + Quick CTA
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_study_hero_1794090211381),
                    contentDescription = "Banner de Alta Performance nos Estudos",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(228.dp)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(228.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xCC0F172A),
                                    Color(0xEB0F172A),
                                    Color(0xFA0F172A)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Olá, ${state.userName}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "“A constância disciplinada vence o talento eventual.”",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 2
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            // Streak Pill
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(AmberAccent.copy(alpha = 0.2f))
                                    .border(1.dp, AmberAccent.copy(alpha = 0.6f), RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Ofensiva de estudos",
                                    tint = AmberAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$streakDays dias",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    color = AmberAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Level & XP Progress Bar
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = EmeraldAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Nível $userLevel • Mestre Concurseiro",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = "$xpInCurrentLevel / 2500 XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { xpProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = EmeraldAccent,
                                trackColor = Color.White.copy(alpha = 0.16f)
                            )
                        }

                        // Prominent CTA Button
                        Button(
                            onClick = onStartActivity,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("cta_start_activity"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VibrantIndigo,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Iniciar Atividade Agora",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 2. Earned Badges / Medals Horizontal Strip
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
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Medalhas & Conquistas",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "${badges.count { it.unlocked }}/${badges.size} desbloqueadas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        badges.forEach { badge ->
                            val tint = if (badge.unlocked) AmberAccent else MaterialTheme.colorScheme.onSurfaceVariant
                            Column(
                                modifier = Modifier
                                    .width(136.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (badge.unlocked) AmberAccent.copy(alpha = 0.12f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    )
                                    .border(
                                        1.dp,
                                        if (badge.unlocked) AmberAccent.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = tint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = badge.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = badge.progressLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (badge.unlocked) EmeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Weekly Summary: Meta Semanal + 7 Progress Rings (Seg a Dom)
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
                                text = "Resumo da Semana",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Meta diária: ${FormatUtils.formatMinutesToHm(state.dailyGoalMinutes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${FormatUtils.formatMinutesToHm(weeklyStudiedMinutes)} / ${FormatUtils.formatMinutesToHm(state.weeklyGoalMinutes)} ($weeklyGoalPct%)",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                            color = if (weeklyGoalPct >= 90) EmeraldAccent else VibrantIndigo
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (weeklyGoalPct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (weeklyGoalPct >= 90) EmeraldAccent else VibrantIndigo,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Row of 7 days (Seg a Dom) with circular progress rings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDates.forEachIndexed { index, date ->
                            val mins = dailyMinutesMap[date.toString()] ?: 0
                            val pct = ((mins * 100f) / state.dailyGoalMinutes.coerceAtLeast(1)).toInt()
                            DayProgressRing(
                                dayLabel = FormatUtils.dayOfWeekShortPt(index + 1),
                                percent = pct,
                                isToday = date == today
                            )
                        }
                    }
                }
            }
        }

        // 4. Quick Chart of Last 7 Days + Most Studied Subjects Carousel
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
                                text = "Evolução nos Últimos 7 Dias",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Horas líquidas estudadas por dia",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = FormatUtils.formatMinutesToHm(last7DaysEntries.sumOf { it.minutes }),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = EmeraldAccent
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    RoundedVerticalBarChart(
                        entries = last7DaysEntries,
                        dailyGoalMinutes = state.dailyGoalMinutes
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Most Studied Subjects Carousel Header with Period Filter (Hoje, Semana, Mês)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Matérias Mais Estudadas",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Hoje", "Semana", "Mês").forEachIndexed { idx, label ->
                                FilterChip(
                                    selected = topSubjectsPeriodIndex == idx,
                                    onClick = { topSubjectsPeriodIndex = idx },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    val subjectTotals = state.subjects.map { sub ->
                        val mins = filteredPeriodSessions.filter { it.subjectId == sub.id }.sumOf { it.netMinutes }
                        val qTotal = filteredPeriodSessions.filter { it.subjectId == sub.id }.sumOf { it.questionsTotal }
                        val qCorr = filteredPeriodSessions.filter { it.subjectId == sub.id }.sumOf { it.questionsCorrect }
                        val acc = if (qTotal > 0) (qCorr * 100) / qTotal else 0
                        Triple(sub, mins, acc)
                    }.sortedByDescending { it.second }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(subjectTotals, key = { it.first.id }) { (subject, mins, acc) ->
                            val sColor = parseHexColor(subject.colorHex)
                            Column(
                                modifier = Modifier
                                    .width(168.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                    .border(1.dp, sColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(sColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = subject.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = FormatUtils.formatMinutesToHm(mins),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = sColor
                                )
                                Text(
                                    text = if (acc > 0) "Aproveitamento: $acc%" else "Sem questões no período",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Bento Quick Access Grid to Specialized Modules
        item {
            Text(
                text = "Acesso Rápido aos Módulos",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_card_reviews"),
                        accentColorHex = "#10B981",
                        onClick = { onNavigate(AppSection.REVISOES) }
                    ) {
                        Column {
                            Icon(
                                imageVector = Icons.Default.Style,
                                contentDescription = null,
                                tint = EmeraldAccent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Revisões & Anki",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$dueReviewsCount pendentes hoje",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent
                            )
                        }
                    }
                    BentoCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_card_edital"),
                        accentColorHex = "#6366F1",
                        onClick = { onNavigate(AppSection.EDITAL) }
                    ) {
                        val doneCount = state.topics.count { it.theoryDone && it.reviewDone && it.exercisesDone }
                        Column {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = null,
                                tint = VibrantIndigo
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Edital & Erros",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$doneCount/${state.topics.size} tópicos 100%",
                                style = MaterialTheme.typography.labelSmall,
                                color = VibrantIndigo
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_card_simulados"),
                        accentColorHex = "#F59E0B",
                        onClick = { onNavigate(AppSection.SIMULADOS) }
                    ) {
                        Column {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = AmberAccent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Simulados & Redação",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.simulados.size} provas • ${state.essays.size} redações",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberAccent
                            )
                        }
                    }
                    BentoCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_card_history"),
                        accentColorHex = "#EC4899",
                        onClick = { onNavigate(AppSection.HISTORICO) }
                    ) {
                        Column {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Color(0xFFEC4899)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Histórico & Backup",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.sessions.size} sessões • JSON/PDF",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFEC4899)
                            )
                        }
                    }
                }
            }
        }
    }
}
