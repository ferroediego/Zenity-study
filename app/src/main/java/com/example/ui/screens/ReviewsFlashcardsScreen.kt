package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppStateSnapshot
import com.example.model.FormatUtils
import com.example.model.ReviewItem
import com.example.ui.components.BentoCard
import com.example.ui.components.SubjectBadge
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseError
import com.example.ui.theme.VibrantIndigo
import java.time.LocalDate

@Composable
fun ReviewsFlashcardsScreen(
    state: AppStateSnapshot,
    onStartReviewTimer: (ReviewItem) -> Unit,
    onToggleReviewCompleted: (String) -> Unit,
    onAddFlashcard: (String, String, String, String) -> Unit,
    onRateFlashcard: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var topMode by remember { mutableIntStateOf(0) } // 0 = Painel de Revisões, 1 = Flashcards (Anki)
    var reviewTabIndex by remember { mutableIntStateOf(0) } // 0=Hoje, 1=Programadas, 2=Vencidas, 3=Concluídas
    var showAddFlashcardDialog by remember { mutableStateOf(false) }

    val todayStr = remember { LocalDate.now().toString() }
    val subjectMap = remember(state.subjects) { state.subjects.associateBy { it.id } }

    // Categorize reviews into the 4 tabs
    val todayReviews = state.reviews.filter { !it.completed && it.scheduledDateIso == todayStr }
    val scheduledReviews = state.reviews.filter { !it.completed && it.scheduledDateIso > todayStr }
        .sortedBy { it.scheduledDateIso }
    val overdueReviews = state.reviews.filter { !it.completed && it.scheduledDateIso < todayStr }
        .sortedBy { it.scheduledDateIso }
    val completedReviews = state.reviews.filter { it.completed }
        .sortedByDescending { it.completedDateIso ?: it.scheduledDateIso }

    val activeReviewList = when (reviewTabIndex) {
        0 -> todayReviews
        1 -> scheduledReviews
        2 -> overdueReviews
        else -> completedReviews
    }

    // Flashcard deck state
    var selectedFlashcardSubjectId by remember { mutableStateOf<String?>(null) }
    val filteredFlashcards = remember(state.flashcards, selectedFlashcardSubjectId) {
        if (selectedFlashcardSubjectId == null) state.flashcards
        else state.flashcards.filter { it.subjectId == selectedFlashcardSubjectId }
    }
    var currentCardIndex by remember(filteredFlashcards.size, selectedFlashcardSubjectId) { mutableIntStateOf(0) }
    var isCardFlipped by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("reviews_flashcards_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Sub-Module Switcher: Revisões Espaçadas vs Flashcards Anki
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
                                text = "Memória de Longo Prazo",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Curva de Ebbinghaus + Repetição Espaçada Anki",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (topMode == 1) {
                            OutlinedButton(onClick = { showAddFlashcardDialog = true }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Nova Carta")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { topMode = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_spaced_reviews"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (topMode == 0) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (topMode == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Revisões (${todayReviews.size + overdueReviews.size})")
                        }
                        Button(
                            onClick = { topMode = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_anki_flashcards"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (topMode == 1) VibrantIndigo else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (topMode == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Flashcards (${state.flashcards.size})")
                        }
                    }
                }
            }
        }

        if (topMode == 0) {
            // 2A. 4 Review Tabs: Hoje, Programadas, Vencidas, Concluídas
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        "Hoje (${todayReviews.size})",
                        "Programadas (${scheduledReviews.size})",
                        "Vencidas (${overdueReviews.size})",
                        "Concluídas (${completedReviews.size})"
                    )
                    tabs.forEachIndexed { idx, title ->
                        FilterChip(
                            selected = reviewTabIndex == idx,
                            onClick = { reviewTabIndex = idx },
                            label = { Text(title) }
                        )
                    }
                }
            }

            if (activeReviewList.isEmpty()) {
                item {
                    BentoCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Nenhuma revisão nesta aba no momento!",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Ao registrar sessões de estudo, ative 'Agendar Revisões' para programar novos ciclos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(activeReviewList, key = { it.id }) { rev ->
                    val sub = subjectMap[rev.subjectId]
                    val sName = sub?.name ?: "Matéria"
                    val sHex = sub?.colorHex ?: "#6366F1"
                    val isOverdue = !rev.completed && rev.scheduledDateIso < todayStr

                    BentoCard(accentColorHex = sHex) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SubjectBadge(name = sName, colorHex = sHex)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Revisão ${rev.cycleNumber} de ${rev.totalCycles} (+${rev.intervalDays}d)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isOverdue) RoseError else VibrantIndigo
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = { onToggleReviewCompleted(rev.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Marcar revisão concluída",
                                            tint = if (rev.completed) EmeraldAccent else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = rev.topicName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (rev.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = rev.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Data programada: ${FormatUtils.formatIsoDateBr(rev.scheduledDateIso)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = if (isOverdue) RoseError else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!rev.completed) {
                                    Button(
                                        onClick = { onStartReviewTimer(rev) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldAccent,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Revisar", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // 2B. Anki-Style Flashcards with Animated 3D Flip & Spaced Repetition Rating
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFlashcardSubjectId == null,
                        onClick = {
                            selectedFlashcardSubjectId = null
                            isCardFlipped = false
                        },
                        label = { Text("Todos os Baralhos") }
                    )
                    state.subjects.forEach { s ->
                        FilterChip(
                            selected = selectedFlashcardSubjectId == s.id,
                            onClick = {
                                selectedFlashcardSubjectId = s.id
                                isCardFlipped = false
                            },
                            label = { Text(s.name) }
                        )
                    }
                }
            }

            if (filteredFlashcards.isEmpty()) {
                item {
                    BentoCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Nenhum flashcard neste baralho.", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { showAddFlashcardDialog = true }) {
                                Text("Criar Primeiro Flashcard")
                            }
                        }
                    }
                }
            } else {
                val safeIdx = currentCardIndex.coerceIn(0, filteredFlashcards.lastIndex)
                val activeCard = filteredFlashcards[safeIdx]
                val sub = subjectMap[activeCard.subjectId]
                val sHex = sub?.colorHex ?: "#6366F1"

                item {
                    val rotationY by animateFloatAsState(
                        targetValue = if (isCardFlipped) 180f else 0f,
                        animationSpec = tween(420),
                        label = "flashcard_flip"
                    )

                    BentoCard(accentColorHex = sHex) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isCardFlipped = !isCardFlipped }
                                .testTag("flashcard_interactive_card"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SubjectBadge(name = sub?.name ?: "Baralho", colorHex = sHex)
                                Text(
                                    text = "Carta ${safeIdx + 1} de ${filteredFlashcards.size} • Próx: ${FormatUtils.formatIsoShortBr(activeCard.nextReviewDateIso)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = activeCard.topicName,
                                style = MaterialTheme.typography.labelLarge,
                                color = VibrantIndigo
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .graphicsLayer {
                                        this.rotationY = rotationY
                                        cameraDistance = 12f * density
                                    }
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isCardFlipped) EmeraldAccent.copy(alpha = 0.12f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isCardFlipped) EmeraldAccent.copy(alpha = 0.5f)
                                        else VibrantIndigo.copy(alpha = 0.4f),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .padding(18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (rotationY <= 90f) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "FRENTE (PERGUNTA)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VibrantIndigo
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = activeCard.front,
                                            style = MaterialTheme.typography.titleMedium,
                                            textAlign = TextAlign.Center,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.graphicsLayer { this.rotationY = 180f },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "VERSO (RESPOSTA & MNEMÔNICO)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldAccent
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = activeCard.back,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flip,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isCardFlipped) "Avalie sua lembrança para reagendar:" else "Toque na carta para virar e ver a resposta",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // 4 Anki Evaluation Buttons: Errei, Difícil, Bom, Fácil
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val ratings = listOf(
                                    Triple("Errei", "1d", RoseError),
                                    Triple("Difícil", "${(activeCard.intervalDays * 1.3f).toInt().coerceAtLeast(2)}d", AmberAccent),
                                    Triple("Bom", "${(activeCard.intervalDays * activeCard.easeFactor).toInt().coerceAtLeast(3)}d", VibrantIndigo),
                                    Triple("Fácil", "${(activeCard.intervalDays * activeCard.easeFactor * 1.4f).toInt().coerceAtLeast(5)}d", EmeraldAccent)
                                )
                                ratings.forEachIndexed { rIdx, (label, nextDays, btnColor) ->
                                    Button(
                                        onClick = {
                                            onRateFlashcard(activeCard.id, rIdx)
                                            isCardFlipped = false
                                            currentCardIndex = (safeIdx + 1) % filteredFlashcards.size
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = btnColor.copy(alpha = 0.2f),
                                            contentColor = btnColor
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                            Text(nextDays, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddFlashcardDialog) {
        var subId by remember { mutableStateOf(state.subjects.firstOrNull()?.id.orEmpty()) }
        var topicName by remember { mutableStateOf("") }
        var front by remember { mutableStateOf("") }
        var back by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddFlashcardDialog = false },
            title = { Text("Novo Flashcard (Estilo Anki)") },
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
                        label = { Text("Tópico / Assunto") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = front,
                        onValueChange = { front = it },
                        label = { Text("Frente (Pergunta ou Conceito)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = back,
                        onValueChange = { back = it },
                        label = { Text("Verso (Resposta, Artigo ou Mnemônico)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (front.isNotBlank() && back.isNotBlank()) {
                            onAddFlashcard(subId, topicName, front, back)
                            showAddFlashcardDialog = false
                        }
                    }
                ) {
                    Text("Salvar Carta")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddFlashcardDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
