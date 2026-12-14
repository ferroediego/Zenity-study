package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.model.ErrorReason
import com.example.model.FormatUtils
import com.example.ui.components.BentoCard
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VibrantIndigo
import com.example.ui.theme.parseHexColor

@Composable
fun EditalErrorsScreen(
    state: AppStateSnapshot,
    onToggleTopicCheck: (String, Int) -> Unit,
    onAddTopic: (String, String) -> Unit,
    onAddErrorNote: (String, String, String, ErrorReason, String) -> Unit,
    onToggleErrorResolved: (String) -> Unit,
    onDeleteErrorNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Edital Verticalizado, 1 = Caderno de Erros
    var showAddTopicModalForSubId by remember { mutableStateOf<String?>(null) }
    var showAddErrorModal by remember { mutableStateOf(false) }

    // Error notebook filters
    var errorSearchQuery by remember { mutableStateOf("") }
    var selectedErrorSubjectId by remember { mutableStateOf<String?>(null) }
    var selectedErrorReason by remember { mutableStateOf<ErrorReason?>(null) }

    val subjectMap = remember(state.subjects) { state.subjects.associateBy { it.id } }

    // Calculate global Edital progress
    val totalCheckboxes = (state.topics.size * 3).coerceAtLeast(1)
    val checkedBoxes = state.topics.sumOf {
        (if (it.theoryDone) 1 else 0) + (if (it.reviewDone) 1 else 0) + (if (it.exercisesDone) 1 else 0)
    }
    val globalEditalPct = ((checkedBoxes * 100f) / totalCheckboxes).toInt().coerceIn(0, 100)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("edital_errors_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header & Sub-Module Switcher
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
                                text = "Domínio do Conteúdo",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Edital Verticalizado ($globalEditalPct% fechado) & Caderno de Erros",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (activeTab == 1) {
                            OutlinedButton(onClick = { showAddErrorModal = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Novo Erro")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { activeTab = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_edital_verticalizado"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeTab == 0) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (activeTab == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edital Verticalizado")
                        }
                        Button(
                            onClick = { activeTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_caderno_erros"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeTab == 1) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (activeTab == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Caderno de Erros (${state.errorNotes.size})")
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            // 2A. Hierarchical Edital Verticalizado by Subject
            items(state.subjects, key = { it.id }) { subject ->
                val subTopics = state.topics.filter { it.subjectId == subject.id }
                val subChecksTotal = (subTopics.size * 3).coerceAtLeast(1)
                val subChecked = subTopics.sumOf {
                    (if (it.theoryDone) 1 else 0) + (if (it.reviewDone) 1 else 0) + (if (it.exercisesDone) 1 else 0)
                }
                val subPct = ((subChecked * 100f) / subChecksTotal).toInt()
                val sColor = parseHexColor(subject.colorHex)

                BentoCard(accentColorHex = subject.colorHex) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SubjectBadge(name = subject.name, colorHex = subject.colorHex)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$subPct% concluído",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    color = sColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = { showAddTopicModalForSubId = subject.id },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Adicionar Tópico", tint = sColor)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { subPct / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = sColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            subTopics.forEach { topic ->
                                val topicSessions = state.sessions.filter {
                                    it.topicId == topic.id || it.topicName == topic.name
                                }
                                val tQTotal = topicSessions.sumOf { it.questionsTotal }
                                val tQCorr = topicSessions.sumOf { it.questionsCorrect }
                                val topicAcc = if (tQTotal > 0) (tQCorr * 100) / tQTotal else null

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = topic.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (topicAcc != null) "$topicAcc% acerto ($tQCorr/$tQTotal)" else "Sem questões",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                            color = when {
                                                topicAcc == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                                topicAcc >= 80 -> EmeraldAccent
                                                topicAcc >= 65 -> AmberAccent
                                                else -> RoseError
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    // 3 Progress Checkboxes: [ ] Teoria, [ ] Resumo/Revisão, [ ] Exercícios
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TopicCheckPill(
                                            label = "Teoria",
                                            checked = topic.theoryDone,
                                            onToggle = { onToggleTopicCheck(topic.id, 0) }
                                        )
                                        TopicCheckPill(
                                            label = "Resumo/Rev",
                                            checked = topic.reviewDone,
                                            onToggle = { onToggleTopicCheck(topic.id, 1) }
                                        )
                                        TopicCheckPill(
                                            label = "Exercícios",
                                            checked = topic.exercisesDone,
                                            onToggle = { onToggleTopicCheck(topic.id, 2) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // 2B. Caderno de Erros with Search & Filters
            item {
                BentoCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = errorSearchQuery,
                            onValueChange = { errorSearchQuery = it },
                            label = { Text("Buscar por assunto, enunciado ou explicação...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedErrorSubjectId == null,
                                onClick = { selectedErrorSubjectId = null },
                                label = { Text("Todas Matérias") }
                            )
                            state.subjects.forEach { s ->
                                FilterChip(
                                    selected = selectedErrorSubjectId == s.id,
                                    onClick = { selectedErrorSubjectId = s.id },
                                    label = { Text(s.name) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedErrorReason == null,
                                onClick = { selectedErrorReason = null },
                                label = { Text("Todos os Motivos") }
                            )
                            ErrorReason.entries.forEach { reason ->
                                FilterChip(
                                    selected = selectedErrorReason == reason,
                                    onClick = { selectedErrorReason = reason },
                                    label = { Text(reason.displayName) }
                                )
                            }
                        }
                    }
                }
            }

            val filteredErrors = state.errorNotes.filter { note ->
                val matchSub = selectedErrorSubjectId == null || note.subjectId == selectedErrorSubjectId
                val matchReason = selectedErrorReason == null || note.reason == selectedErrorReason
                val matchQuery = errorSearchQuery.isBlank() ||
                    note.topicName.contains(errorSearchQuery, ignoreCase = true) ||
                    note.statement.contains(errorSearchQuery, ignoreCase = true) ||
                    note.correctExplanation.contains(errorSearchQuery, ignoreCase = true)
                matchSub && matchReason && matchQuery
            }

            items(filteredErrors, key = { it.id }) { err ->
                val sub = subjectMap[err.subjectId]
                val sHex = sub?.colorHex ?: "#EF4444"
                val reasonColor = when (err.reason) {
                    ErrorReason.LACUNA_TEORICA -> RoseError
                    ErrorReason.FALTA_ATENCAO -> AmberAccent
                    ErrorReason.INTERPRETACAO -> VibrantIndigo
                    ErrorReason.TEMPO_INSUFICIENTE -> EmeraldAccent
                }

                BentoCard(accentColorHex = sHex) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SubjectBadge(name = sub?.name ?: "Matéria", colorHex = sHex)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = err.reason.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = reasonColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(reasonColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                                IconButton(
                                    onClick = { onToggleErrorResolved(err.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Marcar erro como superado",
                                        tint = if (err.resolved) EmeraldAccent else MaterialTheme.colorScheme.outline
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteErrorNote(err.id) },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Excluir erro",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = err.topicName,
                            style = MaterialTheme.typography.titleSmall,
                            color = VibrantIndigo,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = err.statement,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldAccent.copy(alpha = 0.1f))
                                .border(1.dp, EmeraldAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "Gabarito & Explicação Correta:",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = err.correctExplanation,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Registrado em ${FormatUtils.formatIsoDateBr(err.createdAtIso)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Add Topic Dialog
    showAddTopicModalForSubId?.let { targetSubId ->
        var topicName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTopicModalForSubId = null },
            title = { Text("Novo Tópico no Edital") },
            text = {
                OutlinedTextField(
                    value = topicName,
                    onValueChange = { topicName = it },
                    label = { Text("Nome do Tópico / Item do Edital") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (topicName.isNotBlank()) {
                            onAddTopic(targetSubId, topicName)
                            showAddTopicModalForSubId = null
                        }
                    }
                ) {
                    Text("Adicionar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTopicModalForSubId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Add Error Note Dialog
    if (showAddErrorModal) {
        var subId by remember { mutableStateOf(state.subjects.firstOrNull()?.id.orEmpty()) }
        var topicName by remember { mutableStateOf("") }
        var statement by remember { mutableStateOf("") }
        var selectedReason by remember { mutableStateOf(ErrorReason.LACUNA_TEORICA) }
        var explanation by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddErrorModal = false },
            title = { Text("Registrar Questão no Caderno de Erros") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.subjects.forEach { s ->
                            FilterChip(
                                selected = subId == s.id,
                                onClick = { subId = s.id },
                                label = { Text(s.name) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = topicName,
                        onValueChange = { topicName = it },
                        label = { Text("Assunto / Tópico") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = statement,
                        onValueChange = { statement = it },
                        label = { Text("Enunciado ou Resumo da Pegadinha") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Motivo do Erro:", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ErrorReason.entries.forEach { r ->
                            FilterChip(
                                selected = selectedReason == r,
                                onClick = { selectedReason = r },
                                label = { Text(r.displayName) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = explanation,
                        onValueChange = { explanation = it },
                        label = { Text("Explicação da Resposta Correta / Fundamentação") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (statement.isNotBlank()) {
                            onAddErrorNote(subId, topicName, statement, selectedReason, explanation)
                            showAddErrorModal = false
                        }
                    }
                ) {
                    Text("Salvar no Caderno")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddErrorModal = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TopicCheckPill(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggle() }
            .padding(end = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (checked) EmeraldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal
        )
    }
}
