package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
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
import com.example.ui.components.BentoCard
import com.example.ui.components.LineChartPoint
import com.example.ui.components.SmoothLinePerformanceChart
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VibrantIndigo
import java.time.LocalDate

@Composable
fun ExamsEssaysScreen(
    state: AppStateSnapshot,
    onAddSimulado: (String, String, String, Int, Int, Int, Int, Boolean) -> Unit,
    onAddEssay: (String, String, Int, Int, Int, Int, Int, Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Simulados, 1 = Redações
    var showAddSimuladoDialog by remember { mutableStateOf(false) }
    var showAddEssayDialog by remember { mutableStateOf(false) }

    val sortedSimulados = remember(state.simulados) { state.simulados.sortedByDescending { it.dateIso } }
    val sortedEssays = remember(state.essays) { state.essays.sortedBy { it.dateIso } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("exams_essays_screen"),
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
                                text = "Simulados & Redações",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Nota líquida, bancas e evolução por competência",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (activeTab == 0) showAddSimuladoDialog = true else showAddEssayDialog = true
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (activeTab == 0) "Novo Simulado" else "Nova Redação")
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
                                .testTag("tab_simulados"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeTab == 0) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (activeTab == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simulados (${state.simulados.size})")
                        }
                        Button(
                            onClick = { activeTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_redacoes"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeTab == 1) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (activeTab == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Redações (${state.essays.size})")
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            // 2A. Simulados Evolution Line Chart + Cards
            item {
                val simChartPoints = state.simulados.sortedBy { it.dateIso }.map {
                    LineChartPoint(
                        label = FormatUtils.formatIsoShortBr(it.dateIso),
                        value = it.netScore
                    )
                }
                BentoCard(accentColorHex = "#6366F1") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Evolução da Nota Líquida nos Simulados",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SmoothLinePerformanceChart(
                            points = simChartPoints,
                            maxValue = 120f,
                            lineColor = VibrantIndigo,
                            unitSuffix = " pts"
                        )
                    }
                }
            }

            items(sortedSimulados, key = { it.id }) { sim ->
                BentoCard(accentColorHex = "#10B981") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sim.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Banca: ${sim.banca}  •  Data: ${FormatUtils.formatIsoDateBr(sim.dateIso)}  •  Tempo: ${FormatUtils.formatMinutesToHm(sim.durationMinutes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldAccent.copy(alpha = 0.15f))
                                    .border(1.dp, EmeraldAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${sim.netScore.toInt()} pts",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = EmeraldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Nota Líquida", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total: ${sim.totalQuestions}q",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = "Acertos: ${sim.correct} (${sim.accuracyPercent}%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldAccent
                            )
                            Text(
                                text = "Erros: ${sim.wrong}",
                                style = MaterialTheme.typography.labelMedium,
                                color = RoseError
                            )
                            Text(
                                text = "Branco: ${sim.blank}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberAccent
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (sim.accuracyPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50)),
                            color = EmeraldAccent,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        } else {
            // 2B. Essays Score Evolution Line Chart + Competency Breakdown Cards
            item {
                val essayPoints = sortedEssays.map {
                    LineChartPoint(
                        label = FormatUtils.formatIsoShortBr(it.dateIso),
                        value = it.totalScore.toFloat()
                    )
                }
                BentoCard(accentColorHex = "#F59E0B") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Evolução das Notas de Redação (0 a 1000)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SmoothLinePerformanceChart(
                            points = essayPoints,
                            maxValue = 1000f,
                            lineColor = AmberAccent,
                            unitSuffix = ""
                        )
                    }
                }
            }

            items(sortedEssays.reversed(), key = { it.id }) { essay ->
                BentoCard(accentColorHex = "#F59E0B") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = essay.theme,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Data: ${FormatUtils.formatIsoDateBr(essay.dateIso)}  •  Tempo de Escrita: ${essay.durationMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AmberAccent.copy(alpha = 0.16f))
                                    .border(1.dp, AmberAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${essay.totalScore}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = AmberAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("/ 1000", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf(
                                "C1" to essay.c1,
                                "C2" to essay.c2,
                                "C3" to essay.c3,
                                "C4" to essay.c4,
                                "C5" to essay.c5
                            ).forEach { (compLabel, score) ->
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(compLabel, style = MaterialTheme.typography.labelSmall, color = VibrantIndigo)
                                    Text(
                                        text = score.toString(),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        if (essay.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Observações: ${essay.notes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddSimuladoDialog) {
        var name by remember { mutableStateOf("") }
        var banca by remember { mutableStateOf("Cebraspe") }
        var dateIso by remember { mutableStateOf(LocalDate.now().toString()) }
        var durationStr by remember { mutableStateOf("240") }
        var totalQStr by remember { mutableStateOf("120") }
        var corrStr by remember { mutableStateOf("92") }
        var wrongStr by remember { mutableStateOf("12") }
        var cebraspePenalty by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddSimuladoDialog = false },
            title = { Text("Registrar Novo Simulado") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome do Simulado") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = banca,
                            onValueChange = { banca = it },
                            label = { Text("Banca") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = durationStr,
                            onValueChange = { durationStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Tempo (min)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = totalQStr,
                            onValueChange = { totalQStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Total Questões") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = corrStr,
                            onValueChange = { corrStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Acertos") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = wrongStr,
                            onValueChange = { wrongStr = it.filter { c -> c.isDigit() } },
                            label = { Text("Erros") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = cebraspePenalty, onCheckedChange = { cebraspePenalty = it })
                        Text("Fator de correção (1 errada anula 1 certa)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddSimulado(
                            name,
                            banca,
                            dateIso,
                            durationStr.toIntOrNull() ?: 240,
                            totalQStr.toIntOrNull() ?: 100,
                            corrStr.toIntOrNull() ?: 80,
                            wrongStr.toIntOrNull() ?: 10,
                            cebraspePenalty
                        )
                        showAddSimuladoDialog = false
                    }
                ) {
                    Text("Salvar Simulado")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddSimuladoDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showAddEssayDialog) {
        var theme by remember { mutableStateOf("") }
        var durationStr by remember { mutableStateOf("55") }
        var c1 by remember { mutableFloatStateOf(180f) }
        var c2 by remember { mutableFloatStateOf(180f) }
        var c3 by remember { mutableFloatStateOf(180f) }
        var c4 by remember { mutableFloatStateOf(180f) }
        var c5 by remember { mutableFloatStateOf(180f) }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddEssayDialog = false },
            title = { Text("Registrar Nova Redação") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = theme,
                        onValueChange = { theme = it },
                        label = { Text("Tema da Redação") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = durationStr,
                        onValueChange = { durationStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Tempo de Escrita (min)") },
                        singleLine = true
                    )
                    Text("Competências (C1 a C5): Total = ${(c1 + c2 + c3 + c4 + c5).toInt()}/1000", style = MaterialTheme.typography.labelMedium)
                    Slider(value = c1, onValueChange = { c1 = it }, valueRange = 0f..200f, steps = 9)
                    Slider(value = c2, onValueChange = { c2 = it }, valueRange = 0f..200f, steps = 9)
                    Slider(value = c3, onValueChange = { c3 = it }, valueRange = 0f..200f, steps = 9)
                    Slider(value = c4, onValueChange = { c4 = it }, valueRange = 0f..200f, steps = 9)
                    Slider(value = c5, onValueChange = { c5 = it }, valueRange = 0f..200f, steps = 9)
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Observações de Correção") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddEssay(
                            theme,
                            LocalDate.now().toString(),
                            durationStr.toIntOrNull() ?: 55,
                            c1.toInt(),
                            c2.toInt(),
                            c3.toInt(),
                            c4.toInt(),
                            c5.toInt(),
                            notes
                        )
                        showAddEssayDialog = false
                    }
                ) {
                    Text("Salvar Redação")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEssayDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
