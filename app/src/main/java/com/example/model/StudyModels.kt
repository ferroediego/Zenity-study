package com.example.model

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class AppSection(val label: String) {
    DASHBOARD("Painel"),
    PLANEJAMENTO("Plano"),
    CRONOMETRO("Foco"),
    REVISOES("Revisões"),
    EDITAL("Edital"),
    SIMULADOS("Provas"),
    ESTATISTICAS("Métricas"),
    HISTORICO("Histórico")
}

enum class StudyType(val displayName: String) {
    TEORIA("Teoria"),
    VIDEO("Vídeo"),
    PDF("PDF"),
    LEI_SECA("Lei Seca"),
    EXERCICIOS("Exercícios"),
    REVISAO("Revisão"),
    SIMULADO("Simulado")
}

enum class ErrorReason(val displayName: String) {
    FALTA_ATENCAO("Falta de atenção"),
    LACUNA_TEORICA("Lacuna teórica"),
    INTERPRETACAO("Interpretação"),
    TEMPO_INSUFICIENTE("Tempo insuficiente")
}

enum class TimerMode(val displayName: String) {
    LIVRE("Cronômetro Livre"),
    TEMPORIZADOR("Temporizador"),
    POMODORO("Pomodoro")
}

enum class RegistrationMode(val displayName: String) {
    CRONOMETRO("Cronômetro"),
    MANUAL("Manual")
}

enum class FocusSoundType(val displayName: String, val subtitle: String) {
    NONE("Desligado", "Silêncio"),
    WHITE_NOISE("Ruído Branco", "Foco profundo"),
    RAIN("Chuva Suave", "Isolamento"),
    LOFI("Lo-Fi Zen", "Ondas harmônicas"),
    CAFE("Cafeteria", "Ambiente acústico")
}

enum class StatsPeriodFilter(val displayName: String) {
    DIA("Dia"),
    SEMANA("Semana"),
    MES("Mês"),
    ANO("Ano"),
    PERSONALIZADO("90 Dias")
}

enum class StatsBottomTab(val displayName: String) {
    TEMPO("Tempo"),
    EXERCICIOS("Exercícios"),
    PAGINAS("Páginas"),
    EFICIENCIA("Eficiência")
}

data class TopicItem(
    val id: String,
    val subjectId: String,
    val name: String,
    val theoryDone: Boolean = false,
    val reviewDone: Boolean = false,
    val exercisesDone: Boolean = false
)

data class Subject(
    val id: String,
    val name: String,
    val colorHex: String,
    val knowledgeLevel: Int = 3, // 1 (Iniciante/Difícil) to 5 (Avançado/Fácil)
    val examWeight: Int = 4,     // 1 (Baixo) to 5 (Altíssimo)
    val allocatedWeeklyMinutes: Int = 240
)

data class StudySession(
    val id: String,
    val subjectId: String,
    val topicId: String,
    val topicName: String,
    val dateIso: String, // YYYY-MM-DD
    val startTime: String, // HH:mm
    val netMinutes: Int,
    val pauseMinutes: Int,
    val totalMinutes: Int,
    val studyType: StudyType,
    val questionsTotal: Int = 0,
    val questionsCorrect: Int = 0,
    val pagesRead: Int = 0,
    val stopPoint: String = "",
    val notes: String = "",
    val scheduleReviews: Boolean = false,
    val reviewIntervals: List<Int> = emptyList()
) {
    val accuracyPercent: Int
        get() = if (questionsTotal > 0) ((questionsCorrect * 100f) / questionsTotal).toInt().coerceIn(0, 100) else 0
}

data class CycleItem(
    val id: String,
    val subjectId: String,
    val targetMinutes: Int,
    val completedMinutes: Int = 0,
    val orderIndex: Int = 0
) {
    val progressFraction: Float
        get() = if (targetMinutes > 0) (completedMinutes.toFloat() / targetMinutes).coerceIn(0f, 1f) else 0f
    val progressPercent: Int
        get() = (progressFraction * 100).toInt()
}

data class ScheduleSlot(
    val id: String,
    val dayOfWeek: Int, // 1 = Segunda .. 7 = Domingo
    val subjectId: String,
    val startTime: String,
    val durationMinutes: Int,
    val topicHint: String = ""
)

data class ReviewItem(
    val id: String,
    val sessionId: String,
    val subjectId: String,
    val topicName: String,
    val scheduledDateIso: String,
    val cycleNumber: Int,
    val totalCycles: Int,
    val intervalDays: Int,
    val completed: Boolean = false,
    val completedDateIso: String? = null,
    val notes: String = ""
)

data class Flashcard(
    val id: String,
    val subjectId: String,
    val topicName: String,
    val front: String,
    val back: String,
    val nextReviewDateIso: String,
    val intervalDays: Int = 1,
    val easeFactor: Float = 2.5f,
    val repetitions: Int = 0
)

data class ErrorNote(
    val id: String,
    val subjectId: String,
    val topicName: String,
    val statement: String,
    val reason: ErrorReason,
    val correctExplanation: String,
    val createdAtIso: String,
    val resolved: Boolean = false
)

data class SimuladoResult(
    val id: String,
    val name: String,
    val banca: String,
    val dateIso: String,
    val durationMinutes: Int,
    val totalQuestions: Int,
    val correct: Int,
    val wrong: Int,
    val blank: Int,
    val netScore: Float
) {
    val accuracyPercent: Int
        get() = if (totalQuestions > 0) ((correct * 100f) / totalQuestions).toInt() else 0
}

data class EssayResult(
    val id: String,
    val theme: String,
    val dateIso: String,
    val durationMinutes: Int,
    val c1: Int, // 0..200
    val c2: Int,
    val c3: Int,
    val c4: Int,
    val c5: Int,
    val notes: String = ""
) {
    val totalScore: Int
        get() = c1 + c2 + c3 + c4 + c5
}

data class BadgeItem(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class AppStateSnapshot(
    val userName: String = "Alex Silva",
    val targetExamName: String = "Auditor Fiscal & Tribunais",
    val weeklyGoalMinutes: Int = 1560, // 26h 00m
    val dailyGoalMinutes: Int = 240,   // 4h 00m
    val annualGoalHours: Int = 1200,
    val isDarkMode: Boolean = true,
    val planningModeIsCycle: Boolean = true,
    val subjects: List<Subject> = emptyList(),
    val topics: List<TopicItem> = emptyList(),
    val sessions: List<StudySession> = emptyList(),
    val cycleItems: List<CycleItem> = emptyList(),
    val scheduleSlots: List<ScheduleSlot> = emptyList(),
    val reviews: List<ReviewItem> = emptyList(),
    val flashcards: List<Flashcard> = emptyList(),
    val errorNotes: List<ErrorNote> = emptyList(),
    val simulados: List<SimuladoResult> = emptyList(),
    val essays: List<EssayResult> = emptyList()
)

object FormatUtils {
    private val ptBrFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale("pt", "BR"))
    private val shortFormatter = DateTimeFormatter.ofPattern("dd/MM", Locale("pt", "BR"))

    fun formatMinutesToHm(minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return String.format(Locale.US, "%02d:%02dh", h, m)
    }

    fun formatMinutesToClock(minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun formatSecondsToHms(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return if (h > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.US, "%02d:%02d", m, s)
        }
    }

    fun formatIsoDateBr(iso: String): String {
        return try {
            LocalDate.parse(iso).format(ptBrFormatter)
        } catch (_: Exception) {
            iso
        }
    }

    fun formatIsoShortBr(iso: String): String {
        return try {
            LocalDate.parse(iso).format(shortFormatter)
        } catch (_: Exception) {
            iso
        }
    }

    fun dayOfWeekShortPt(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Seg"
        2 -> "Ter"
        3 -> "Qua"
        4 -> "Qui"
        5 -> "Sex"
        6 -> "Sáb"
        7 -> "Dom"
        else -> "Dia"
    }

    fun dayOfWeekFullPt(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Segunda-feira"
        2 -> "Terça-feira"
        3 -> "Quarta-feira"
        4 -> "Quinta-feira"
        5 -> "Sexta-feira"
        6 -> "Sábado"
        7 -> "Domingo"
        else -> "Dia"
    }
}
