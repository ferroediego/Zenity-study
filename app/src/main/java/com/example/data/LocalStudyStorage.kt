package com.example.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.model.AppStateSnapshot
import com.example.model.CycleItem
import com.example.model.ErrorNote
import com.example.model.ErrorReason
import com.example.model.EssayResult
import com.example.model.Flashcard
import com.example.model.FormatUtils
import com.example.model.ReviewItem
import com.example.model.ScheduleSlot
import com.example.model.SimuladoResult
import com.example.model.StudySession
import com.example.model.StudyType
import com.example.model.Subject
import com.example.model.TopicItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * 100% Free Local Persistence Engine + JSON Backup Serializer + CSV Exporter + PDF Report Generator.
 * Persists all application data directly on the user's device without paid external databases.
 */
class LocalStudyStorage(private val context: Context) {

    private val storageFile = File(context.filesDir, "focuspro_local_state_v1.json")

    fun loadOrInitializeState(): AppStateSnapshot {
        if (!storageFile.exists()) {
            val initial = DemoDataFactory.createRichDemoSnapshot()
            saveState(initial)
            return initial
        }
        return try {
            val raw = storageFile.readText(Charsets.UTF_8)
            deserializeFromJson(raw)
        } catch (_: Exception) {
            val fallback = DemoDataFactory.createRichDemoSnapshot()
            saveState(fallback)
            fallback
        }
    }

    fun saveState(snapshot: AppStateSnapshot) {
        try {
            val json = serializeToJson(snapshot)
            storageFile.writeText(json, Charsets.UTF_8)
        } catch (_: Exception) {
        }
    }

    fun serializeToJson(snapshot: AppStateSnapshot): String {
        val root = JSONObject()
        root.put("userName", snapshot.userName)
        root.put("targetExamName", snapshot.targetExamName)
        root.put("weeklyGoalMinutes", snapshot.weeklyGoalMinutes)
        root.put("dailyGoalMinutes", snapshot.dailyGoalMinutes)
        root.put("annualGoalHours", snapshot.annualGoalHours)
        root.put("isDarkMode", snapshot.isDarkMode)
        root.put("planningModeIsCycle", snapshot.planningModeIsCycle)

        // Subjects
        val subjectsArr = JSONArray()
        snapshot.subjects.forEach { s ->
            subjectsArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("name", s.name)
                    put("colorHex", s.colorHex)
                    put("knowledgeLevel", s.knowledgeLevel)
                    put("examWeight", s.examWeight)
                    put("allocatedWeeklyMinutes", s.allocatedWeeklyMinutes)
                }
            )
        }
        root.put("subjects", subjectsArr)

        // Topics
        val topicsArr = JSONArray()
        snapshot.topics.forEach { t ->
            topicsArr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("subjectId", t.subjectId)
                    put("name", t.name)
                    put("theoryDone", t.theoryDone)
                    put("reviewDone", t.reviewDone)
                    put("exercisesDone", t.exercisesDone)
                }
            )
        }
        root.put("topics", topicsArr)

        // Sessions
        val sessionsArr = JSONArray()
        snapshot.sessions.forEach { s ->
            sessionsArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("subjectId", s.subjectId)
                    put("topicId", s.topicId)
                    put("topicName", s.topicName)
                    put("dateIso", s.dateIso)
                    put("startTime", s.startTime)
                    put("netMinutes", s.netMinutes)
                    put("pauseMinutes", s.pauseMinutes)
                    put("totalMinutes", s.totalMinutes)
                    put("studyType", s.studyType.name)
                    put("questionsTotal", s.questionsTotal)
                    put("questionsCorrect", s.questionsCorrect)
                    put("pagesRead", s.pagesRead)
                    put("stopPoint", s.stopPoint)
                    put("notes", s.notes)
                    put("scheduleReviews", s.scheduleReviews)
                    val intArr = JSONArray()
                    s.reviewIntervals.forEach { intArr.put(it) }
                    put("reviewIntervals", intArr)
                }
            )
        }
        root.put("sessions", sessionsArr)

        // CycleItems
        val cycleArr = JSONArray()
        snapshot.cycleItems.forEach { c ->
            cycleArr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("subjectId", c.subjectId)
                    put("targetMinutes", c.targetMinutes)
                    put("completedMinutes", c.completedMinutes)
                    put("orderIndex", c.orderIndex)
                }
            )
        }
        root.put("cycleItems", cycleArr)

        // ScheduleSlots
        val schedArr = JSONArray()
        snapshot.scheduleSlots.forEach { sl ->
            schedArr.put(
                JSONObject().apply {
                    put("id", sl.id)
                    put("dayOfWeek", sl.dayOfWeek)
                    put("subjectId", sl.subjectId)
                    put("startTime", sl.startTime)
                    put("durationMinutes", sl.durationMinutes)
                    put("topicHint", sl.topicHint)
                }
            )
        }
        root.put("scheduleSlots", schedArr)

        // Reviews
        val revArr = JSONArray()
        snapshot.reviews.forEach { r ->
            revArr.put(
                JSONObject().apply {
                    put("id", r.id)
                    put("sessionId", r.sessionId)
                    put("subjectId", r.subjectId)
                    put("topicName", r.topicName)
                    put("scheduledDateIso", r.scheduledDateIso)
                    put("cycleNumber", r.cycleNumber)
                    put("totalCycles", r.totalCycles)
                    put("intervalDays", r.intervalDays)
                    put("completed", r.completed)
                    put("completedDateIso", r.completedDateIso ?: "")
                    put("notes", r.notes)
                }
            )
        }
        root.put("reviews", revArr)

        // Flashcards
        val fcArr = JSONArray()
        snapshot.flashcards.forEach { f ->
            fcArr.put(
                JSONObject().apply {
                    put("id", f.id)
                    put("subjectId", f.subjectId)
                    put("topicName", f.topicName)
                    put("front", f.front)
                    put("back", f.back)
                    put("nextReviewDateIso", f.nextReviewDateIso)
                    put("intervalDays", f.intervalDays)
                    put("easeFactor", f.easeFactor.toDouble())
                    put("repetitions", f.repetitions)
                }
            )
        }
        root.put("flashcards", fcArr)

        // ErrorNotes
        val errArr = JSONArray()
        snapshot.errorNotes.forEach { e ->
            errArr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("subjectId", e.subjectId)
                    put("topicName", e.topicName)
                    put("statement", e.statement)
                    put("reason", e.reason.name)
                    put("correctExplanation", e.correctExplanation)
                    put("createdAtIso", e.createdAtIso)
                    put("resolved", e.resolved)
                }
            )
        }
        root.put("errorNotes", errArr)

        // Simulados
        val simArr = JSONArray()
        snapshot.simulados.forEach { sm ->
            simArr.put(
                JSONObject().apply {
                    put("id", sm.id)
                    put("name", sm.name)
                    put("banca", sm.banca)
                    put("dateIso", sm.dateIso)
                    put("durationMinutes", sm.durationMinutes)
                    put("totalQuestions", sm.totalQuestions)
                    put("correct", sm.correct)
                    put("wrong", sm.wrong)
                    put("blank", sm.blank)
                    put("netScore", sm.netScore.toDouble())
                }
            )
        }
        root.put("simulados", simArr)

        // Essays
        val essArr = JSONArray()
        snapshot.essays.forEach { es ->
            essArr.put(
                JSONObject().apply {
                    put("id", es.id)
                    put("theme", es.theme)
                    put("dateIso", es.dateIso)
                    put("durationMinutes", es.durationMinutes)
                    put("c1", es.c1)
                    put("c2", es.c2)
                    put("c3", es.c3)
                    put("c4", es.c4)
                    put("c5", es.c5)
                    put("notes", es.notes)
                }
            )
        }
        root.put("essays", essArr)

        return root.toString(2)
    }

    fun deserializeFromJson(rawJson: String): AppStateSnapshot {
        val root = JSONObject(rawJson)

        val subjects = mutableListOf<Subject>()
        root.optJSONArray("subjects")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                subjects.add(
                    Subject(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        colorHex = o.optString("colorHex", "#6366F1"),
                        knowledgeLevel = o.optInt("knowledgeLevel", 3),
                        examWeight = o.optInt("examWeight", 4),
                        allocatedWeeklyMinutes = o.optInt("allocatedWeeklyMinutes", 240)
                    )
                )
            }
        }

        val topics = mutableListOf<TopicItem>()
        root.optJSONArray("topics")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                topics.add(
                    TopicItem(
                        id = o.optString("id"),
                        subjectId = o.optString("subjectId"),
                        name = o.optString("name"),
                        theoryDone = o.optBoolean("theoryDone", false),
                        reviewDone = o.optBoolean("reviewDone", false),
                        exercisesDone = o.optBoolean("exercisesDone", false)
                    )
                )
            }
        }

        val sessions = mutableListOf<StudySession>()
        root.optJSONArray("sessions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val intervals = mutableListOf<Int>()
                o.optJSONArray("reviewIntervals")?.let { ia ->
                    for (j in 0 until ia.length()) intervals.add(ia.optInt(j))
                }
                val sType = try {
                    StudyType.valueOf(o.optString("studyType", StudyType.TEORIA.name))
                } catch (_: Exception) {
                    StudyType.TEORIA
                }
                sessions.add(
                    StudySession(
                        id = o.optString("id"),
                        subjectId = o.optString("subjectId"),
                        topicId = o.optString("topicId"),
                        topicName = o.optString("topicName"),
                        dateIso = o.optString("dateIso"),
                        startTime = o.optString("startTime", "08:00"),
                        netMinutes = o.optInt("netMinutes", 60),
                        pauseMinutes = o.optInt("pauseMinutes", 0),
                        totalMinutes = o.optInt("totalMinutes", 60),
                        studyType = sType,
                        questionsTotal = o.optInt("questionsTotal", 0),
                        questionsCorrect = o.optInt("questionsCorrect", 0),
                        pagesRead = o.optInt("pagesRead", 0),
                        stopPoint = o.optString("stopPoint", ""),
                        notes = o.optString("notes", ""),
                        scheduleReviews = o.optBoolean("scheduleReviews", false),
                        reviewIntervals = intervals
                    )
                )
            }
        }

        val cycleItems = mutableListOf<CycleItem>()
        root.optJSONArray("cycleItems")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                cycleItems.add(
                    CycleItem(
                        id = o.optString("id"),
                        subjectId = o.optString("subjectId"),
                        targetMinutes = o.optInt("targetMinutes", 90),
                        completedMinutes = o.optInt("completedMinutes", 0),
                        orderIndex = o.optInt("orderIndex", i)
                    )
                )
            }
        }

        val scheduleSlots = mutableListOf<ScheduleSlot>()
        root.optJSONArray("scheduleSlots")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                scheduleSlots.add(
                    ScheduleSlot(
                        id = o.optString("id"),
                        dayOfWeek = o.optInt("dayOfWeek", 1),
                        subjectId = o.optString("subjectId"),
                        startTime = o.optString("startTime", "08:00"),
                        durationMinutes = o.optInt("durationMinutes", 90),
                        topicHint = o.optString("topicHint", "")
                    )
                )
            }
        }

        val reviews = mutableListOf<ReviewItem>()
        root.optJSONArray("reviews")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val compIso = o.optString("completedDateIso", "").ifBlank { null }
                reviews.add(
                    ReviewItem(
                        id = o.optString("id"),
                        sessionId = o.optString("sessionId"),
                        subjectId = o.optString("subjectId"),
                        topicName = o.optString("topicName"),
                        scheduledDateIso = o.optString("scheduledDateIso"),
                        cycleNumber = o.optInt("cycleNumber", 1),
                        totalCycles = o.optInt("totalCycles", 4),
                        intervalDays = o.optInt("intervalDays", 1),
                        completed = o.optBoolean("completed", false),
                        completedDateIso = compIso,
                        notes = o.optString("notes", "")
                    )
                )
            }
        }

        val flashcards = mutableListOf<Flashcard>()
        root.optJSONArray("flashcards")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                flashcards.add(
                    Flashcard(
                        id = o.optString("id"),
                        subjectId = o.optString("subjectId"),
                        topicName = o.optString("topicName"),
                        front = o.optString("front"),
                        back = o.optString("back"),
                        nextReviewDateIso = o.optString("nextReviewDateIso"),
                        intervalDays = o.optInt("intervalDays", 1),
                        easeFactor = o.optDouble("easeFactor", 2.5).toFloat(),
                        repetitions = o.optInt("repetitions", 0)
                    )
                )
            }
        }

        val errorNotes = mutableListOf<ErrorNote>()
        root.optJSONArray("errorNotes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val reason = try {
                    ErrorReason.valueOf(o.optString("reason", ErrorReason.LACUNA_TEORICA.name))
                } catch (_: Exception) {
                    ErrorReason.LACUNA_TEORICA
                }
                errorNotes.add(
                    ErrorNote(
                        id = o.optString("id"),
                        subjectId = o.optString("subjectId"),
                        topicName = o.optString("topicName"),
                        statement = o.optString("statement"),
                        reason = reason,
                        correctExplanation = o.optString("correctExplanation"),
                        createdAtIso = o.optString("createdAtIso"),
                        resolved = o.optBoolean("resolved", false)
                    )
                )
            }
        }

        val simulados = mutableListOf<SimuladoResult>()
        root.optJSONArray("simulados")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                simulados.add(
                    SimuladoResult(
                        id = o.optString("id"),
                        name = o.optString("name"),
                        banca = o.optString("banca"),
                        dateIso = o.optString("dateIso"),
                        durationMinutes = o.optInt("durationMinutes", 240),
                        totalQuestions = o.optInt("totalQuestions", 100),
                        correct = o.optInt("correct", 0),
                        wrong = o.optInt("wrong", 0),
                        blank = o.optInt("blank", 0),
                        netScore = o.optDouble("netScore", 0.0).toFloat()
                    )
                )
            }
        }

        val essays = mutableListOf<EssayResult>()
        root.optJSONArray("essays")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                essays.add(
                    EssayResult(
                        id = o.optString("id"),
                        theme = o.optString("theme"),
                        dateIso = o.optString("dateIso"),
                        durationMinutes = o.optInt("durationMinutes", 60),
                        c1 = o.optInt("c1", 160),
                        c2 = o.optInt("c2", 160),
                        c3 = o.optInt("c3", 160),
                        c4 = o.optInt("c4", 160),
                        c5 = o.optInt("c5", 160),
                        notes = o.optString("notes", "")
                    )
                )
            }
        }

        return AppStateSnapshot(
            userName = root.optString("userName", "Alex Silva"),
            targetExamName = root.optString("targetExamName", "Auditor Fiscal & Tribunais"),
            weeklyGoalMinutes = root.optInt("weeklyGoalMinutes", 1560),
            dailyGoalMinutes = root.optInt("dailyGoalMinutes", 220),
            annualGoalHours = root.optInt("annualGoalHours", 1200),
            isDarkMode = root.optBoolean("isDarkMode", true),
            planningModeIsCycle = root.optBoolean("planningModeIsCycle", true),
            subjects = subjects,
            topics = topics,
            sessions = sessions,
            cycleItems = cycleItems,
            scheduleSlots = scheduleSlots,
            reviews = reviews,
            flashcards = flashcards,
            errorNotes = errorNotes,
            simulados = simulados,
            essays = essays
        )
    }

    fun generateSessionsCsv(snapshot: AppStateSnapshot): String {
        val sb = StringBuilder()
        sb.appendLine("Data,Hora Inicio,Materia,Topico,Tipo de Estudo,Tempo Liquido (min),Tempo Pausa (min),Tempo Total (min),Questoes,Acertos,Aproveitamento (%),Paginas,Ponto de Parada")
        val subjectMap = snapshot.subjects.associateBy { it.id }
        snapshot.sessions.sortedByDescending { it.dateIso }.forEach { s ->
            val subName = (subjectMap[s.subjectId]?.name ?: "Geral").replace(",", " ")
            val topName = s.topicName.replace(",", " ")
            val stop = s.stopPoint.replace(",", " ")
            sb.appendLine(
                "${s.dateIso},${s.startTime},$subName,$topName,${s.studyType.displayName},${s.netMinutes},${s.pauseMinutes},${s.totalMinutes},${s.questionsTotal},${s.questionsCorrect},${s.accuracyPercent}%,${s.pagesRead},$stop"
            )
        }
        return sb.toString()
    }

    fun generatePerformancePdfReport(snapshot: AppStateSnapshot): File? {
        return try {
            val pdfDoc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                textSize = 20f
                isFakeBoldText = true
            }
            val subTitlePaint = Paint().apply {
                color = Color.rgb(99, 102, 241)
                textSize = 13f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(51, 65, 85)
                textSize = 11f
            }
            val linePaint = Paint().apply {
                color = Color.rgb(226, 232, 240)
                strokeWidth = 1.5f
            }

            var y = 48f
            canvas.drawText("FocusPro — Relatório Executivo de Alta Performance", 36f, y, titlePaint)
            y += 22f
            canvas.drawText("Estudante: ${snapshot.userName}  |  Objetivo: ${snapshot.targetExamName}", 36f, y, subTitlePaint)
            y += 16f
            canvas.drawLine(36f, y, 559f, y, linePaint)
            y += 26f

            val totalNetMin = snapshot.sessions.sumOf { it.netMinutes }
            val totalQ = snapshot.sessions.sumOf { it.questionsTotal }
            val totalCorr = snapshot.sessions.sumOf { it.questionsCorrect }
            val globalAcc = if (totalQ > 0) (totalCorr * 100) / totalQ else 0
            val totalPages = snapshot.sessions.sumOf { it.pagesRead }

            canvas.drawText("1. Resumo Geral de Métricas Acumuladas", 36f, y, subTitlePaint)
            y += 20f
            canvas.drawText("• Tempo Líquido Total Estudado: ${FormatUtils.formatMinutesToHm(totalNetMin)} (${snapshot.sessions.size} sessões)", 44f, y, bodyPaint)
            y += 16f
            canvas.drawText("• Questões Resolvidas: $totalQ questões  |  Acertos: $totalCorr ($globalAcc% de aproveitamento)", 44f, y, bodyPaint)
            y += 16f
            canvas.drawText("• Páginas Lidas: $totalPages páginas  |  Simulados Realizados: ${snapshot.simulados.size}  |  Redações: ${snapshot.essays.size}", 44f, y, bodyPaint)
            y += 26f

            canvas.drawText("2. Desempenho por Matéria", 36f, y, subTitlePaint)
            y += 20f
            snapshot.subjects.forEach { sub ->
                val subSessions = snapshot.sessions.filter { it.subjectId == sub.id }
                val subMin = subSessions.sumOf { it.netMinutes }
                val subQ = subSessions.sumOf { it.questionsTotal }
                val subC = subSessions.sumOf { it.questionsCorrect }
                val subAcc = if (subQ > 0) (subC * 100) / subQ else 0
                canvas.drawText(
                    "• ${sub.name}: ${FormatUtils.formatMinutesToHm(subMin)} líquidas | $subQ questões ($subAcc% acerto)",
                    44f,
                    y,
                    bodyPaint
                )
                y += 16f
            }

            y += 14f
            canvas.drawText("3. Últimas Sessões Registradas", 36f, y, subTitlePaint)
            y += 20f
            val subMap = snapshot.subjects.associateBy { it.id }
            snapshot.sessions.sortedByDescending { it.dateIso }.take(12).forEach { sess ->
                if (y < 790f) {
                    val sName = subMap[sess.subjectId]?.name ?: "Matéria"
                    canvas.drawText(
                        "${FormatUtils.formatIsoDateBr(sess.dateIso)} - $sName (${sess.studyType.displayName}): ${sess.netMinutes}min | ${sess.questionsCorrect}/${sess.questionsTotal} acertos",
                        44f,
                        y,
                        bodyPaint
                    )
                    y += 15f
                }
            }

            pdfDoc.finishPage(page)
            val outFile = File(context.cacheDir, "Relatorio_Desempenho_FocusPro.pdf")
            FileOutputStream(outFile).use { out ->
                pdfDoc.writeTo(out)
            }
            pdfDoc.close()
            outFile
        } catch (_: Exception) {
            null
        }
    }
}
