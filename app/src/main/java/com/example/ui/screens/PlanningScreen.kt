package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.model.FormatUtils
import com.example.model.StudyType
import com.example.ui.components.BentoCard
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SubjectColorPresets
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.parseHexColor

@Composable
fun PlanningScreen(
    state: AppStateSnapshot,
    onSetPlanningMode: (Boolean) -> Unit,
    onUpdateSubjectParameters: (String, Int, Int) -> Unit,
    onGenerateIntelligentCycle: (Int) -> Unit,
    onResetCycleProgress: () -> Unit,
    onAddSubject: (String, String, Int, Int) -> Unit,
    onAddScheduleSlot: (Int, String, String, Int, String) -> Unit,
    onDeleteScheduleSlot: (String) -> Unit,
    onStartStudyFromCycle: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAlgorithmModal by remember { mutableStateOf(false) }
    var showAddSubjectModal by remember { mutableStateOf(false) }
    var showAddScheduleModal by remember { mutableStateOf(false) }
    var selectedDayOfWeek by remember { mutableIntStateOf(1) }

    val subjectMap = remember(state.subjects) { state.subjects.associateBy { it.id } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("planning_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Mode Switcher Header: Ciclo de Estudos vs Agenda Semanal
        item {
            BentoCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Planejamento Inteligente",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (state.planningModeIsCycle) {
                                    "Sequência flexível de blocos sem travar em dias fixos"
                                } else {
                                    "Grade horária fixa organizada de Segunda a Domingo"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { showAddSubjectModal = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Nova Matéria", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onSetPlanningMode(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_mode_cycle"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (state.planningModeIsCycle) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (state.planningModeIsCycle) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Loop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ciclo de Estudos")
                        }

                        Button(
                            onClick = { onSetPlanningMode(false) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_mode_schedule"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!state.planningModeIsCycle) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!state.planningModeIsCycle) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Agenda Semanal")
                        }
                    }
                }
            }
        }

        if (state.planningModeIsCycle) {
            // 2A. Cycle Overview & Intelligent Algorithm CTA
            item {
                val totalTarget = state.cycleItems.sumOf { it.targetMinutes }.coerceAtLeast(1)
                val totalDone = state.cycleItems.sumOf { it.completedMinutes }
                val cyclePct = ((totalDone * 100f) / totalTarget).toInt().coerceIn(0, 100)

                BentoCard(accentColorHex = "#6366F1") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Progresso da Rodada do Ciclo",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${FormatUtils.formatMinutesToHm(totalDone)} / ${FormatUtils.formatMinutesToHm(totalTarget)} ($cyclePct%)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    color = EmeraldAccent
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(onClick = onResetCycleProgress) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reiniciar rodada do ciclo"
                                    )
                                }
                                Button(
                                    onClick = { showAlgorithmModal = true },
                                    modifier = Modifier.testTag("btn_open_cycle_algorithm"),
                                    colors = ButtonDefaults.buttonColors(containerColor = VibrantIndigo)
                                ) {
                                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Algoritmo do Ciclo")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { cyclePct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .clip(RoundedCornerShape(50)),
                            color = EmeraldAccent,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // Cycle Cards List
            items(state.cycleItems, key = { it.id }) { item ->
                val sub = subjectMap[item.subjectId]
                val sName = sub?.name ?: "Matéria"
                val sHex = sub?.colorHex ?: "#6366F1"
                val sColor = parseHexColor(sHex)
                val isComplete = item.completedMinutes >= item.targetMinutes

                BentoCard(accentColorHex = sHex) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                SubjectBadge(name = sName, colorHex = sHex)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Conhecimento: ${sub?.knowledgeLevel ?: 3}/5  •  Peso na Prova: ${sub?.examWeight ?: 4}/5",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onStartStudyFromCycle(item.subjectId, item.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isComplete) EmeraldAccent else sColor,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isComplete) "Revisar" else "Estudar")
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Carga do bloco: ${FormatUtils.formatMinutesToClock(item.completedMinutes)} / ${FormatUtils.formatMinutesToClock(item.targetMinutes)} - ${item.progressPercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isComplete) EmeraldAccent else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Semanal ideal: ${FormatUtils.formatMinutesToHm(sub?.allocatedWeeklyMinutes ?: 180)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { item.progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (isComplete) EmeraldAccent else sColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        } else {
            // 2B. Weekly Schedule (Agenda Semanal Segunda a Domingo)
            item {
                BentoCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = FormatUtils.dayOfWeekFullPt(selectedDayOfWeek),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = { showAddScheduleModal = true },
                                colors = ButtonDefaults.buttonColors(containerColor = VibrantIndigo)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Adicionar Horário")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            (1..7).forEach { day ->
                                FilterChip(
                                    selected = selectedDayOfWeek == day,
                                    onClick = { selectedDayOfWeek = day },
                                    label = { Text(FormatUtils.dayOfWeekShortPt(day)) }
                                )
                            }
                        }
                    }
                }
            }

            val daySlots = state.scheduleSlots
                .filter { it.dayOfWeek == selectedDayOfWeek }
                .sortedBy { it.startTime }

            if (daySlots.isEmpty()) {
                item {
                    BentoCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Nenhuma matéria agendada para ${FormatUtils.dayOfWeekFullPt(selectedDayOfWeek)}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(daySlots, key = { it.id }) { slot ->
                    val sub = subjectMap[slot.subjectId]
                    val sName = sub?.name ?: "Matéria"
                    val sHex = sub?.colorHex ?: "#6366F1"

                    BentoCard(accentColorHex = sHex) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = slot.startTime,
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                        color = VibrantIndigo,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    SubjectBadge(name = sName, colorHex = sHex)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Duração: ${FormatUtils.formatMinutesToHm(slot.durationMinutes)}" +
                                        if (slot.topicHint.isNotBlank()) " • ${slot.topicHint}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onStartStudyFromCycle(slot.subjectId, "") }) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Iniciar estudo da agenda",
                                        tint = EmeraldAccent
                                    )
                                }
                                IconButton(onClick = { onDeleteScheduleSlot(slot.id) }) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Remover horário",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal: Intelligent Cycle Generator Algorithm
    if (showAlgorithmModal) {
        var weeklyHours by remember { mutableFloatStateOf((state.weeklyGoalMinutes / 60f).coerceIn(6f, 60f)) }

        AlertDialog(
            onDismissRequest = { showAlgorithmModal = false },
            title = {
                Text("Algoritmo Inteligente de Ciclo", style = MaterialTheme.typography.titleLarge)
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "Disponibilidade Semanal: ${weeklyHours.toInt()} horas/semana",
                            style = MaterialTheme.typography.labelLarge,
                            color = VibrantIndigo
                        )
                        Slider(
                            value = weeklyHours,
                            onValueChange = { weeklyHours = it },
                            valueRange = 6f..60f,
                            steps = 53
                        )
                        Text(
                            text = "Ajuste seu Nível de Conhecimento (1=Iniciante a 5=Avançado) e o Peso na Prova (1 a 5). O sistema prioriza matérias com maior peso e menor domínio:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(state.subjects, key = { it.id }) { sub ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(10.dp)
                        ) {
                            SubjectBadge(name = sub.name, colorHex = sub.colorHex)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Domínio Atual: ${sub.knowledgeLevel}/5",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Slider(
                                value = sub.knowledgeLevel.toFloat(),
                                onValueChange = {
                                    onUpdateSubjectParameters(sub.id, it.toInt(), sub.examWeight)
                                },
                                valueRange = 1f..5f,
                                steps = 3
                            )
                            Text(
                                text = "Peso na Prova: ${sub.examWeight}/5",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Slider(
                                value = sub.examWeight.toFloat(),
                                onValueChange = {
                                    onUpdateSubjectParameters(sub.id, sub.knowledgeLevel, it.toInt())
                                },
                                valueRange = 1f..5f,
                                steps = 3
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onGenerateIntelligentCycle(weeklyHours.toInt())
                        showAlgorithmModal = false
                    }
                ) {
                    Text("Recalcular Ciclo Ideal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAlgorithmModal = false }) {
                    Text("Fechar")
                }
            }
        )
    }

    // Modal: Add New Subject with Color Picker
    if (showAddSubjectModal) {
        var name by remember { mutableStateOf("") }
        var selectedColor by remember { mutableStateOf(SubjectColorPresets.first()) }
        var knowledge by remember { mutableFloatStateOf(3f) }
        var weight by remember { mutableFloatStateOf(4f) }

        AlertDialog(
            onDismissRequest = { showAddSubjectModal = false },
            title = { Text("Nova Matéria", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome da Matéria") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Cor de Identidade Visual:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubjectColorPresets.take(7).forEach { hex ->
                            val c = parseHexColor(hex)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (selectedColor == hex) 3.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = hex }
                            )
                        }
                    }
                    Text("Nível de Conhecimento (${knowledge.toInt()}/5)", style = MaterialTheme.typography.labelSmall)
                    Slider(value = knowledge, onValueChange = { knowledge = it }, valueRange = 1f..5f, steps = 3)
                    Text("Peso na Prova (${weight.toInt()}/5)", style = MaterialTheme.typography.labelSmall)
                    Slider(value = weight, onValueChange = { weight = it }, valueRange = 1f..5f, steps = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddSubject(name, selectedColor, knowledge.toInt(), weight.toInt())
                            showAddSubjectModal = false
                        }
                    }
                ) {
                    Text("Salvar Matéria")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubjectModal = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Modal: Add Weekly Schedule Slot
    if (showAddScheduleModal) {
        var selectedSubId by remember { mutableStateOf(state.subjects.firstOrNull()?.id.orEmpty()) }
        var startTime by remember { mutableStateOf("19:00") }
        var durationStr by remember { mutableStateOf("90") }
        var topicHint by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddScheduleModal = false },
            title = { Text("Novo Horário — ${FormatUtils.dayOfWeekFullPt(selectedDayOfWeek)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Selecione a Matéria:", style = MaterialTheme.typography.labelMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        state.subjects.take(5).forEach { s ->
                            FilterChip(
                                selected = selectedSubId == s.id,
                                onClick = { selectedSubId = s.id },
                                label = { Text(s.name) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Horário de Início (HH:mm)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = durationStr,
                        onValueChange = { durationStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Duração (minutos)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = topicHint,
                        onValueChange = { topicHint = it },
                        label = { Text("Meta/Assunto (opcional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val dur = durationStr.toIntOrNull() ?: 90
                        onAddScheduleSlot(selectedDayOfWeek, selectedSubId, startTime, dur, topicHint)
                        showAddScheduleModal = false
                    }
                ) {
                    Text("Adicionar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddScheduleModal = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
