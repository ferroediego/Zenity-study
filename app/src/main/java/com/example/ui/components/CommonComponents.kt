package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FormatUtils
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.parseHexColor
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    accentColorHex: String? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val surfaceModifier = if (onClick != null) {
        modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = surfaceModifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        tonalElevation = 2.dp
    ) {
        if (accentColorHex != null) {
            val barColor = parseHexColor(accentColorHex)
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .fillMaxHeight()
                        .background(barColor)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp)
                ) {
                    content()
                }
            }
        } else {
            Box(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SubjectBadge(
    name: String,
    colorHex: String,
    modifier: Modifier = Modifier
) {
    val color = parseHexColor(colorHex)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun DayProgressRing(
    dayLabel: String,
    percent: Int,
    isToday: Boolean,
    modifier: Modifier = Modifier
) {
    val clamped = percent.coerceIn(0, 100)
    val animatedSweep by animateFloatAsState(
        targetValue = (clamped / 100f) * 360f,
        animationSpec = tween(600),
        label = "ring_sweep"
    )
    val ringColor = when {
        clamped >= 100 -> EmeraldAccent
        clamped >= 50 -> VibrantIndigo
        clamped > 0 -> AmberAccent
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(38.dp)) {
                val strokeWidth = 4.dp.toPx()
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                if (animatedSweep > 0f) {
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = if (clamped >= 100) EmeraldAccent else MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = dayLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
            color = if (isToday) VibrantIndigo else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

data class BarChartEntry(
    val label: String,
    val minutes: Int,
    val isHighlighted: Boolean = false
)

@Composable
fun RoundedVerticalBarChart(
    entries: List<BarChartEntry>,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 150.dp
) {
    val maxVal = (entries.maxOfOrNull { it.minutes } ?: 60)
        .coerceAtLeast(dailyGoalMinutes)
        .coerceAtLeast(60)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            entries.forEach { item ->
                val ratio = (item.minutes.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f)
                val animFraction by animateFloatAsState(
                    targetValue = ratio,
                    animationSpec = tween(500),
                    label = "bar_anim"
                )
                val barColor = when {
                    item.minutes >= dailyGoalMinutes -> EmeraldAccent
                    item.isHighlighted -> VibrantIndigo
                    item.minutes > 0 -> VibrantIndigo.copy(alpha = 0.75f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                }
                val hoursFormatted = String.format(Locale.US, "%.1fh", item.minutes / 60f)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = if (item.minutes > 0) hoursFormatted else "-",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 9.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .fillMaxHeight(animFraction * 0.78f)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(barColor, barColor.copy(alpha = 0.55f))
                                )
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (item.isHighlighted) FontWeight.Bold else FontWeight.Normal,
                        color = if (item.isHighlighted) VibrantIndigo else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

data class DonutSliceData(
    val label: String,
    val minutes: Int,
    val colorHex: String
)

@Composable
fun SubjectDonutChart(
    slices: List<DonutSliceData>,
    modifier: Modifier = Modifier
) {
    val totalMin = slices.sumOf { it.minutes }.coerceAtLeast(1)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center
        ) {
            val emptyOutline = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            Canvas(modifier = Modifier.size(124.dp)) {
                val stroke = 20.dp.toPx()
                if (slices.all { it.minutes == 0 }) {
                    drawArc(
                        color = emptyOutline,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke)
                    )
                } else {
                    var startAngle = -90f
                    slices.filter { it.minutes > 0 }.forEach { slice ->
                        val sweep = (slice.minutes.toFloat() / totalMin.toFloat()) * 360f
                        drawArc(
                            color = parseHexColor(slice.colorHex),
                            startAngle = startAngle,
                            sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = FormatUtils.formatMinutesToHm(slices.sumOf { it.minutes }),
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            slices.sortedByDescending { it.minutes }.forEach { slice ->
                val pct = ((slice.minutes * 100f) / totalMin).toInt()
                val sColor = parseHexColor(slice.colorHex)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(sColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = slice.label,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${FormatUtils.formatMinutesToHm(slice.minutes)} ($pct%)",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

data class LineChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun SmoothLinePerformanceChart(
    points: List<LineChartPoint>,
    maxValue: Float = 100f,
    lineColor: Color = VibrantIndigo,
    unitSuffix: String = "%",
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Sem dados suficientes para o período selecionado.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val safeMax = maxValue.coerceAtLeast(1f)

            // Horizontal reference lines
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                val y = h - (h * frac)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val stepX = if (points.size > 1) w / (points.size - 1) else w / 2f
            val coords = points.mapIndexed { idx, pt ->
                val x = if (points.size > 1) idx * stepX else w / 2f
                val y = h - ((pt.value.coerceIn(0f, safeMax) / safeMax) * h)
                Offset(x, y)
            }

            if (coords.size > 1) {
                val fillPath = Path().apply {
                    moveTo(coords.first().x, h)
                    coords.forEach { lineTo(it.x, it.y) }
                    lineTo(coords.last().x, h)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(lineColor.copy(alpha = 0.32f), Color.Transparent)
                    )
                )

                val strokePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            coords.forEach { pt ->
                drawCircle(
                    color = lineColor,
                    radius = 5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.5.dp.toPx(),
                    center = pt
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${pt.value.toInt()}$unitSuffix",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = lineColor
                    )
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlyConsistencyCalendar(
    yearMonth: YearMonth,
    dailyMinutesMap: Map<String, Int>,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier
) {
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstDayOfWeek = yearMonth.atDay(1).dayOfWeek.value // 1=Mon .. 7=Sun
    val leadingEmpty = firstDayOfWeek - 1
    val totalCells = leadingEmpty + daysInMonth
    val rows = (totalCells + 6) / 7

    Column(modifier = modifier.fillMaxWidth()) {
        // Day of week header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom").forEach { d ->
                Text(
                    text = d,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        for (r in 0 until rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (c in 0 until 7) {
                    val cellIdx = r * 7 + c
                    val dayNum = cellIdx - leadingEmpty + 1
                    if (dayNum in 1..daysInMonth) {
                        val dateIso = yearMonth.atDay(dayNum).toString()
                        val mins = dailyMinutesMap[dateIso] ?: 0
                        val statusColor = when {
                            mins >= dailyGoalMinutes -> EmeraldAccent // Verde: Meta batida
                            mins >= (dailyGoalMinutes * 0.5f) -> AmberAccent // Amarelo: Parcial
                            mins > 0 -> RoseError // Vermelho: Abaixo
                            else -> MaterialTheme.colorScheme.surfaceVariant // Cinza: Sem estudo
                        }
                        val statusIcon = when {
                            mins >= dailyGoalMinutes -> Icons.Default.Check
                            mins >= (dailyGoalMinutes * 0.5f) -> Icons.Default.Remove
                            mins > 0 -> Icons.Default.Close
                            else -> null
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(statusColor.copy(alpha = if (mins > 0) 0.2f else 0.45f))
                                .border(
                                    1.dp,
                                    if (mins > 0) statusColor.copy(alpha = 0.65f) else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = dayNum.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                fontWeight = FontWeight.Bold,
                                color = if (mins > 0) statusColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (statusIcon != null) {
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun AnnualGitHubHeatmap(
    dailyMinutesMap: Map<String, Int>,
    dailyGoalMinutes: Int,
    today: LocalDate = LocalDate.now(),
    modifier: Modifier = Modifier
) {
    val weeksToShow = 28 // Last 28 weeks (~7 months visible cleanly + horizontal scroll)
    val scrollState = rememberScrollState()
    val emptyCellColor = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (w in (weeksToShow - 1) downTo 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (d in 0 until 7) {
                        val daysBack = w * 7 + (6 - d)
                        val dateStr = today.minusDays(daysBack.toLong()).toString()
                        val mins = dailyMinutesMap[dateStr] ?: 0
                        val cellColor = when {
                            mins == 0 -> emptyCellColor
                            mins < dailyGoalMinutes * 0.4f -> VibrantIndigo.copy(alpha = 0.32f)
                            mins < dailyGoalMinutes * 0.8f -> VibrantIndigo.copy(alpha = 0.6f)
                            mins < dailyGoalMinutes * 1.1f -> VibrantIndigo
                            else -> EmeraldAccent
                        }
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(cellColor)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Menos",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            listOf(
                emptyCellColor,
                VibrantIndigo.copy(alpha = 0.32f),
                VibrantIndigo.copy(alpha = 0.6f),
                VibrantIndigo,
                EmeraldAccent
            ).forEach { c ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(11.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(c)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Mais",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
