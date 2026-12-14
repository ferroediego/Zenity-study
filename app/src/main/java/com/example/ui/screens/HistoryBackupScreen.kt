package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppStateSnapshot
import com.example.model.FormatUtils
import com.example.model.StudySession
import com.example.model.StudyType
import com.example.ui.components.BentoCard
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VibrantIndigo
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryBackupScreen(
    state: AppStateSnapshot,
    onEditSession: (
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
        existingSessionId: String
    ) -> Unit,
    onDeleteSession: (String) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onExportCsv: () -> String,
    onGeneratePdf: () -> File?,
    onResetAllData: () -> Unit,
    onRestoreDemoData: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var editingSession by remember { mutableStateOf<StudySession?>(null) }
    var showExportJsonModal by remember { mutableStateOf<String?>(null) }
    var showImportJsonModal by remember { mutableStateOf(false) }
    var showCsvModal by remember { mutableStateOf<String?>(null) }
    var showResetConfirmModal by remember { mutableStateOf(false) }

    val subjectMap = remember(state.subjects) { state.subjects.associateBy { it.id } }
    val groupedByDate = remember(state.sessions) {
        state.sessions
            .sortedWith(compareByDescending<StudySession> { it.dateIso }.thenByDescending { it.startTime })
            .groupBy { it.dateIso }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("history_backup_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Backup, Export & Data Management Card
        item {
            BentoCard(accentColorHex = "#6366F1") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Gestão de Dados, Backup & Relatórios",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Persistência 100% local e gratuita no dispositivo. Exporte seus dados ou gere relatórios em PDF.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showExportJsonModal = onExportJson() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_export_json"),
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantIndigo, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Backup JSON", style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { showImportJsonModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_import_json"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Importar JSON", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showCsvModal = onExportCsv() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_export_csv"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Exportar CSV", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = {
                                val pdfFile = onGeneratePdf()
                                if (pdfFile != null) {
                                    onShowToast("Relatório PDF gerado (${pdfFile.name})!")
                                    try {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(
                                                Intent.EXTRA_SUBJECT,
                                                "Relatório de Desempenho FocusPro - ${state.userName}"
                                            )
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Relatório de Desempenho salvo em: ${pdfFile.absolutePath}\nTotal de sessões: ${state.sessions.size}"
                                            )
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Compartilhar Relatório PDF"))
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_export_pdf"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Relatório PDF", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    // Reset Data to Zero & Restore Demo Data Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showResetConfirmModal = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reset_data_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoseError.copy(alpha = 0.16f),
                                contentColor = RoseError
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Zerar Dados e Começar do Zero",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = onRestoreDemoData,
                            modifier = Modifier.testTag("restore_demo_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Demo", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // 2. Detailed Chronological History Grouped by Date
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Histórico Detalhado de Sessões (${state.sessions.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (groupedByDate.isEmpty()) {
            item {
                BentoCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Nenhuma sessão registrada ainda.",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Use a aba 'Foco' ou o botão 'Iniciar Atividade' para registrar seu primeiro estudo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            groupedByDate.forEach { (dateIso, daySessions) ->
                val dayNetTotal = daySessions.sumOf { it.netMinutes }
                item(key = "header_$dateIso") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = FormatUtils.formatIsoDateBr(dateIso),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = VibrantIndigo,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Total do dia: ${FormatUtils.formatMinutesToHm(dayNetTotal)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldAccent
                        )
                    }
                }

                items(daySessions, key = { it.id }) { session ->
                    val sub = subjectMap[session.subjectId]
                    val sName = sub?.name ?: "Matéria"
                    val sHex = sub?.colorHex ?: "#6366F1"

                    BentoCard(accentColorHex = sHex) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SubjectBadge(name = sName, colorHex = sHex)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${session.studyType.displayName} • ${session.startTime}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { editingSession = session },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editar sessão",
                                            tint = VibrantIndigo,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteSession(session.id) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Excluir sessão",
                                            tint = RoseError,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = session.topicName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            // Detailed Badges: Estudo Líquido, Tempo Pausa, Tempo Total, Exercícios, Acertos, Páginas
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HistoryMetricTag("Líquido: ${FormatUtils.formatMinutesToHm(session.netMinutes)}", EmeraldAccent)
                                HistoryMetricTag("Pausa: ${session.pauseMinutes}m", AmberAccent)
                                HistoryMetricTag("Total: ${FormatUtils.formatMinutesToHm(session.totalMinutes)}", VibrantIndigo)
                                if (session.questionsTotal > 0) {
                                    HistoryMetricTag(
                                        "Questões: ${session.questionsCorrect}/${session.questionsTotal} (${session.accuracyPercent}%)",
                                        EmeraldAccent
                                    )
                                }
                                if (session.pagesRead > 0) {
                                    HistoryMetricTag("Páginas: ${session.pagesRead}", VibrantIndigo)
                                }
                            }

                            if (session.stopPoint.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Ponto de Parada: ${session.stopPoint}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AmberAccent
                                )
                            }
                            if (session.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = session.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Session Modal
    editingSession?.let { target ->
        var netMinStr by remember { mutableStateOf(target.netMinutes.toString()) }
        var pauseMinStr by remember { mutableStateOf(target.pauseMinutes.toString()) }
        var qTotalStr by remember { mutableStateOf(target.questionsTotal.toString()) }
        var qCorrStr by remember { mutableStateOf(target.questionsCorrect.toString()) }
        var pagesStr by remember { mutableStateOf(target.pagesRead.toString()) }
        var stopPointStr by remember { mutableStateOf(target.stopPoint) }
        var notesStr by remember { mutableStateOf(target.notes) }

        AlertDialog(
            onDismissRequest = { editingSession = null },
            title = { Text("Editar Registro de Sessão") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = netMinStr,
                            onValueChange = { netMinStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Líquido (min)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pauseMinStr,
                            onValueChange = { pauseMinStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Pausa (min)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = qTotalStr,
                            onValueChange = { qTotalStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Questões") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = qCorrStr,
                            onValueChange = { qCorrStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Acertos") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pagesStr,
                            onValueChange = { pagesStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Páginas") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = stopPointStr,
                        onValueChange = { stopPointStr = it },
                        label = { Text("Ponto de Parada") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notesStr,
                        onValueChange = { notesStr = it },
                        label = { Text("Anotações") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditSession(
                            target.subjectId,
                            target.topicId,
                            target.topicName,
                            target.dateIso,
                            target.startTime,
                            netMinStr.toIntOrNull() ?: target.netMinutes,
                            pauseMinStr.toIntOrNull() ?: target.pauseMinutes,
                            target.studyType,
                            qTotalStr.toIntOrNull() ?: target.questionsTotal,
                            qCorrStr.toIntOrNull() ?: target.questionsCorrect,
                            pagesStr.toIntOrNull() ?: target.pagesRead,
                            stopPointStr,
                            notesStr,
                            target.scheduleReviews,
                            target.reviewIntervals,
                            target.id
                        )
                        editingSession = null
                    }
                ) {
                    Text("Salvar Alterações")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSession = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Export JSON Modal
    showExportJsonModal?.let { jsonContent ->
        AlertDialog(
            onDismissRequest = { showExportJsonModal = null },
            title = { Text("Backup Completo (JSON)") },
            text = {
                OutlinedTextField(
                    value = jsonContent,
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(jsonContent))
                        onShowToast("Backup JSON copiado para a área de transferência!")
                        showExportJsonModal = null
                    }
                ) {
                    Text("Copiar JSON")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportJsonModal = null }) {
                    Text("Fechar")
                }
            }
        )
    }

    // Import JSON Modal
    if (showImportJsonModal) {
        var inputJson by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportJsonModal = false },
            title = { Text("Importar Backup (JSON)") },
            text = {
                OutlinedTextField(
                    value = inputJson,
                    onValueChange = { inputJson = it },
                    label = { Text("Cole aqui o conteúdo do seu Backup JSON") },
                    minLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onImportJson(inputJson)) {
                            showImportJsonModal = false
                        }
                    }
                ) {
                    Text("Restaurar Backup")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportJsonModal = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Export CSV Modal
    showCsvModal?.let { csvContent ->
        AlertDialog(
            onDismissRequest = { showCsvModal = null },
            title = { Text("Exportar Histórico (CSV)") },
            text = {
                OutlinedTextField(
                    value = csvContent,
                    onValueChange = {},
                    readOnly = true,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(csvContent))
                        onShowToast("Planilha CSV copiada!")
                        showCsvModal = null
                    }
                ) {
                    Text("Copiar CSV")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCsvModal = null }) {
                    Text("Fechar")
                }
            }
        )
    }

    // Confirm Reset All Data Dialog
    if (showResetConfirmModal) {
        AlertDialog(
            onDismissRequest = { showResetConfirmModal = false },
            title = { Text("Zerar Dados e Começar do Zero?") },
            text = {
                Text("Esta ação limpará todas as sessões, revisões, flashcards, simulados e histórico de exemplo para que você inicie sua jornada do zero.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetAllData()
                        showResetConfirmModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseError, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Sim, Zerar Tudo")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmModal = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun HistoryMetricTag(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
        color = color,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.13f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}
