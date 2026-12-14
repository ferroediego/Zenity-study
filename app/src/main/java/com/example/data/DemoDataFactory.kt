package com.example.data

import com.example.model.AppStateSnapshot
import com.example.model.CycleItem
import com.example.model.ErrorNote
import com.example.model.ErrorReason
import com.example.model.EssayResult
import com.example.model.Flashcard
import com.example.model.ReviewItem
import com.example.model.ScheduleSlot
import com.example.model.SimuladoResult
import com.example.model.StudySession
import com.example.model.StudyType
import com.example.model.Subject
import com.example.model.TopicItem
import java.time.LocalDate

object DemoDataFactory {

    fun createRichDemoSnapshot(today: LocalDate = LocalDate.now()): AppStateSnapshot {
        val subjects = listOf(
            Subject(
                id = "sub_const",
                name = "Direito Constitucional",
                colorHex = "#6366F1", // Indigo
                knowledgeLevel = 3,
                examWeight = 5,
                allocatedWeeklyMinutes = 360
            ),
            Subject(
                id = "sub_adm",
                name = "Direito Administrativo",
                colorHex = "#10B981", // Emerald
                knowledgeLevel = 2,
                examWeight = 5,
                allocatedWeeklyMinutes = 420
            ),
            Subject(
                id = "sub_port",
                name = "Português & Redação",
                colorHex = "#F59E0B", // Amber
                knowledgeLevel = 4,
                examWeight = 4,
                allocatedWeeklyMinutes = 210
            ),
            Subject(
                id = "sub_rlm",
                name = "Raciocínio Lógico & Estatística",
                colorHex = "#EC4899", // Pink
                knowledgeLevel = 2,
                examWeight = 4,
                allocatedWeeklyMinutes = 300
            ),
            Subject(
                id = "sub_ti",
                name = "Tecnologia da Informação",
                colorHex = "#06B6D4", // Cyan
                knowledgeLevel = 3,
                examWeight = 5,
                allocatedWeeklyMinutes = 330
            ),
            Subject(
                id = "sub_cont",
                name = "Contabilidade & Auditoria",
                colorHex = "#8B5CF6", // Violet
                knowledgeLevel = 2,
                examWeight = 4,
                allocatedWeeklyMinutes = 240
            )
        )

        val topics = listOf(
            // Constitucional
            TopicItem("top_c1", "sub_const", "1. Direitos e Garantias Fundamentais (Art. 5º)", true, true, true),
            TopicItem("top_c2", "sub_const", "2. Organização do Estado e Administração Pública", true, true, false),
            TopicItem("top_c3", "sub_const", "3. Controle de Constitucionalidade (ADI, ADC, ADPF)", true, false, false),
            TopicItem("top_c4", "sub_const", "4. Poder Legislativo e Processo Legislativo", false, false, false),
            // Administrativo
            TopicItem("top_a1", "sub_adm", "1. Atos Administrativos: Requisitos, Atributos e Extinção", true, true, true),
            TopicItem("top_a2", "sub_adm", "2. Nova Lei de Licitações e Contratos (Lei 14.133/2021)", true, true, true),
            TopicItem("top_a3", "sub_adm", "3. Poderes da Administração e Abuso de Poder", true, false, true),
            TopicItem("top_a4", "sub_adm", "4. Responsabilidade Civil do Estado (Art. 37, §6º)", false, false, false),
            // Português
            TopicItem("top_p1", "sub_port", "1. Interpretação de Textos e Tipologia Textual", true, true, true),
            TopicItem("top_p2", "sub_port", "2. Concordância Verbal, Nominal e Regência / Crase", true, true, true),
            TopicItem("top_p3", "sub_port", "3. Reescritura de Frases e Pontuação Sintática", true, false, false),
            // RLM
            TopicItem("top_r1", "sub_rlm", "1. Lógica Proposicional, Equivalências e Leis de De Morgan", true, true, true),
            TopicItem("top_r2", "sub_rlm", "2. Análise Combinatória, Probabilidade e Bayes", true, false, true),
            TopicItem("top_r3", "sub_rlm", "3. Inferência Estatística, Correlação e Regressão", false, false, false),
            // TI
            TopicItem("top_t1", "sub_ti", "1. Banco de Dados Relacional (SQL, Normalização e ACID)", true, true, true),
            TopicItem("top_t2", "sub_ti", "2. Engenharia de Dados, Data Warehouse e BI", true, true, false),
            TopicItem("top_t3", "sub_ti", "3. Segurança da Informação, Criptografia e LGPD", true, false, false),
            TopicItem("top_t4", "sub_ti", "4. Governança de TI (COBIT 2019 e ITIL v4)", false, false, false),
            // Contabilidade
            TopicItem("top_au1", "sub_cont", "1. Estrutura Conceitual Contábil (CPC 00) e Balanço", true, true, false),
            TopicItem("top_au2", "sub_cont", "2. Demonstração do Resultado (DRE) e Fluxos de Caixa", true, false, false),
            TopicItem("top_au3", "sub_cont", "3. Normas de Auditoria Independente (NBC TA)", false, false, false)
        )

        val cycleItems = listOf(
            CycleItem("cyc_1", "sub_adm", targetMinutes = 120, completedMinutes = 120, orderIndex = 0),
            CycleItem("cyc_2", "sub_const", targetMinutes = 90, completedMinutes = 90, orderIndex = 1),
            CycleItem("cyc_3", "sub_ti", targetMinutes = 120, completedMinutes = 75, orderIndex = 2),
            CycleItem("cyc_4", "sub_rlm", targetMinutes = 90, completedMinutes = 45, orderIndex = 3),
            CycleItem("cyc_5", "sub_port", targetMinutes = 60, completedMinutes = 0, orderIndex = 4),
            CycleItem("cyc_6", "sub_cont", targetMinutes = 90, completedMinutes = 0, orderIndex = 5)
        )

        val scheduleSlots = listOf(
            ScheduleSlot("sch_1", 1, "sub_const", "08:00", 90, "Controle de Constitucionalidade"),
            ScheduleSlot("sch_2", 1, "sub_adm", "10:00", 120, "Lei 14.133/2021 - Licitações"),
            ScheduleSlot("sch_3", 2, "sub_ti", "08:00", 120, "SQL & Modelagem de Dados"),
            ScheduleSlot("sch_4", 2, "sub_rlm", "10:30", 90, "Probabilidade e Combinatória"),
            ScheduleSlot("sch_5", 3, "sub_cont", "08:30", 120, "CPC 00 e Demonstrações"),
            ScheduleSlot("sch_6", 3, "sub_port", "14:00", 90, "Crase e Reescritura"),
            ScheduleSlot("sch_7", 4, "sub_adm", "08:00", 120, "Atos e Poderes Administrativos"),
            ScheduleSlot("sch_8", 4, "sub_ti", "10:30", 90, "Segurança da Informação & LGPD"),
            ScheduleSlot("sch_9", 5, "sub_const", "08:00", 90, "Direitos Fundamentais - Questões"),
            ScheduleSlot("sch_10", 5, "sub_rlm", "10:00", 90, "Equivalências Lógicas"),
            ScheduleSlot("sch_11", 6, "sub_port", "09:00", 120, "Simulado + Redação Discursiva"),
            ScheduleSlot("sch_12", 7, "sub_cont", "09:30", 90, "Revisão Geral da Semana")
        )

        // Generate realistic sessions over the last 60 days so charts, 7-day bars, monthly calendar, and annual heatmap shine
        val sessions = mutableListOf<StudySession>()
        val recentSpec = listOf(
            // (daysAgo, subjectId, topicId, topicName, netMin, pauseMin, type, qTotal, qCorrect, pages, stopPoint, notes)
            SessionSeed(0, "sub_adm", "top_a2", "2. Nova Lei de Licitações e Contratos (Lei 14.133/2021)", 110, 15, StudyType.LEI_SECA, 35, 31, 28, "Art. 75 - Dispensa de Licitação", "Foco nos limites atualizados de dispensa e inexigibilidade."),
            SessionSeed(0, "sub_const", "top_c1", "1. Direitos e Garantias Fundamentais (Art. 5º)", 85, 10, StudyType.EXERCICIOS, 40, 36, 18, "Caderno TEC #402 - Questão 40", "Excelente desempenho em remédios constitucionais."),
            SessionSeed(1, "sub_ti", "top_t1", "1. Banco de Dados Relacional (SQL, Normalização e ACID)", 125, 20, StudyType.PDF, 30, 26, 42, "Pág. 42 - Formas Normais (3FN e BCNF)", "Revisar dependências transitivas."),
            SessionSeed(1, "sub_rlm", "top_r1", "1. Lógica Proposicional, Equivalências e Leis de De Morgan", 95, 10, StudyType.EXERCICIOS, 45, 39, 15, "Lista Cebraspe Pág. 15", "Cuidado com a negação da condicional (MANÉ)."),
            SessionSeed(2, "sub_port", "top_p2", "2. Concordância Verbal, Nominal e Regência / Crase", 90, 12, StudyType.VIDEO, 25, 23, 20, "Aula 04 - min 28:40", "Casos proibitivos de crase antes de pronomes."),
            SessionSeed(2, "sub_cont", "top_au1", "1. Estrutura Conceitual Contábil (CPC 00) e Balanço", 115, 15, StudyType.TEORIA, 20, 16, 34, "Pág. 34 - Ativo Contingente vs Passivo", "Ativo contingente não é reconhecido no balanço."),
            SessionSeed(3, "sub_adm", "top_a1", "1. Atos Administrativos: Requisitos, Atributos e Extinção", 130, 18, StudyType.REVISAO, 50, 44, 25, "Mapa Mental Completo", "Diferença entre cassação, caducidade e contraposição."),
            SessionSeed(3, "sub_ti", "top_t2", "2. Engenharia de Dados, Data Warehouse e BI", 85, 10, StudyType.PDF, 25, 21, 31, "Pág. 31 - Esquema Estrela vs Floco de Neve", "Kimball (Bottom-up) vs Inmon (Top-down)."),
            SessionSeed(4, "sub_const", "top_c3", "3. Controle de Constitucionalidade (ADI, ADC, ADPF)", 140, 20, StudyType.TEORIA, 30, 25, 38, "Pág. 38 - Modulação de Efeitos no STF", "Quórum de 2/3 para modulação de efeitos."),
            SessionSeed(5, "sub_rlm", "top_r2", "2. Análise Combinatória, Probabilidade e Bayes", 110, 15, StudyType.EXERCICIOS, 35, 28, 19, "Questão 35 - Teorema de Bayes", "Montar árvore de probabilidades sempre que houver condicional."),
            SessionSeed(5, "sub_port", "top_p1", "1. Interpretação de Textos e Tipologia Textual", 75, 8, StudyType.EXERCICIOS, 30, 27, 22, "Provas FGV 2025", "Atenção à distinção entre pressuposto e subentendido."),
            SessionSeed(6, "sub_adm", "top_a3", "3. Poderes da Administração e Abuso de Poder", 135, 15, StudyType.LEI_SECA, 40, 35, 30, "Poder de Polícia - Ciclo de Polícia", "Delegação de atos materiais e consentimento/fiscalização."),
            SessionSeed(6, "sub_cont", "top_au2", "2. Demonstração do Resultado (DRE) e Fluxos de Caixa", 90, 10, StudyType.TEORIA, 20, 15, 26, "Pág. 26 - Método Direto vs Indireto na DFC", "Juros pagos e dividendos na DFC segundo CPC 03."),
            SessionSeed(7, "sub_ti", "top_t3", "3. Segurança da Informação, Criptografia e LGPD", 120, 15, StudyType.PDF, 35, 31, 36, "Pág. 36 - Assinatura Digital e ICP-Brasil", "Chave privada assina; chave pública verifica."),
            SessionSeed(8, "sub_const", "top_c2", "2. Organização do Estado e Administração Pública", 105, 12, StudyType.EXERCICIOS, 40, 34, 24, "Art. 21 a 24 da CF/88", "Competências privativas vs concorrentes."),
            SessionSeed(9, "sub_adm", "top_a2", "2. Nova Lei de Licitações e Contratos (Lei 14.133/2021)", 145, 20, StudyType.TEORIA, 30, 25, 45, "Pág. 45 - Modalidades de Licitação (Diálogo Competitivo)", "Vedação à criação de novas modalidades."),
            SessionSeed(10, "sub_rlm", "top_r1", "1. Lógica Proposicional, Equivalências e Leis de De Morgan", 95, 10, StudyType.REVISAO, 30, 26, 18, "Resumo de Tabelas-Verdade", "Tautologia, contradição e contingência."),
            SessionSeed(11, "sub_port", "top_p3", "3. Reescritura de Frases e Pontuação Sintática", 110, 12, StudyType.EXERCICIOS, 35, 31, 22, "Banca Cebraspe - Vírgula e Oração Adjetiva", "Deslocamento de adjunto adverbial longo."),
            SessionSeed(12, "sub_ti", "top_t1", "1. Banco de Dados Relacional (SQL, Normalização e ACID)", 130, 15, StudyType.EXERCICIOS, 40, 34, 28, "Joins, Group By e Having", "Having filtra grupos após agregação."),
            SessionSeed(13, "sub_cont", "top_au1", "1. Estrutura Conceitual Contábil (CPC 00) e Balanço", 100, 10, StudyType.TEORIA, 25, 19, 30, "Características Qualitativas Fundamentais", "Relevância e Representação Fidedigna.")
        )

        recentSpec.forEachIndexed { idx, seed ->
            val dateStr = today.minusDays(seed.daysAgo.toLong()).toString()
            sessions.add(
                StudySession(
                    id = "sess_${idx + 1}",
                    subjectId = seed.subjectId,
                    topicId = seed.topicId,
                    topicName = seed.topicName,
                    dateIso = dateStr,
                    startTime = if (idx % 2 == 0) "08:30" else "14:00",
                    netMinutes = seed.netMin,
                    pauseMinutes = seed.pauseMin,
                    totalMinutes = seed.netMin + seed.pauseMin,
                    studyType = seed.type,
                    questionsTotal = seed.qTotal,
                    questionsCorrect = seed.qCorrect,
                    pagesRead = seed.pages,
                    stopPoint = seed.stopPoint,
                    notes = seed.notes,
                    scheduleReviews = true,
                    reviewIntervals = listOf(1, 7, 14, 30)
                )
            )
        }

        // Add additional historical sessions across the last 90 days for the Monthly Calendar & GitHub Annual Heatmap
        for (daysBack in 14..75) {
            if (daysBack % 5 == 0) continue // Occasional rest day
            val sub = subjects[daysBack % subjects.size]
            val subTopic = topics.first { it.subjectId == sub.id }
            val net = when (daysBack % 4) {
                0 -> 250 // Goal met (Green)
                1 -> 185 // Partial (Yellow)
                2 -> 260 // Goal met (Green)
                else -> 110 // Below (Red/Low)
            }
            val qTot = 20 + (daysBack % 25)
            val ratio = (0.72f + ((75 - daysBack) * 0.002f)).coerceAtMost(0.92f)
            val qCorr = (qTot * ratio).toInt()
            sessions.add(
                StudySession(
                    id = "sess_hist_$daysBack",
                    subjectId = sub.id,
                    topicId = subTopic.id,
                    topicName = subTopic.name,
                    dateIso = today.minusDays(daysBack.toLong()).toString(),
                    startTime = "09:00",
                    netMinutes = net,
                    pauseMinutes = 20,
                    totalMinutes = net + 20,
                    studyType = StudyType.entries[daysBack % StudyType.entries.size],
                    questionsTotal = qTot,
                    questionsCorrect = qCorr,
                    pagesRead = 15 + (daysBack % 20),
                    stopPoint = "Pág. ${20 + (daysBack % 40)}",
                    notes = "Sessão consolidada do ciclo de alta performance."
                )
            )
        }

        val reviews = listOf(
            // Hoje
            ReviewItem(
                id = "rev_1",
                sessionId = "sess_2",
                subjectId = "sub_const",
                topicName = "1. Direitos e Garantias Fundamentais (Art. 5º)",
                scheduledDateIso = today.toString(),
                cycleNumber = 2,
                totalCycles = 5,
                intervalDays = 7,
                completed = false,
                notes = "Revisar incisos sobre inviolabilidade domiciliar e sigilo de dados."
            ),
            ReviewItem(
                id = "rev_2",
                sessionId = "sess_3",
                subjectId = "sub_ti",
                topicName = "1. Banco de Dados Relacional (SQL, Normalização e ACID)",
                scheduledDateIso = today.toString(),
                cycleNumber = 1,
                totalCycles = 4,
                intervalDays = 1,
                completed = false,
                notes = "Refazer 15 questões de Formas Normais (1FN, 2FN, 3FN e BCNF)."
            ),
            // Vencidas (Atrasadas)
            ReviewItem(
                id = "rev_3",
                sessionId = "sess_6",
                subjectId = "sub_cont",
                topicName = "1. Estrutura Conceitual Contábil (CPC 00) e Balanço",
                scheduledDateIso = today.minusDays(2).toString(),
                cycleNumber = 3,
                totalCycles = 6,
                intervalDays = 14,
                completed = false,
                notes = "Diferenciar Provisão Passiva de Passivo Contingente."
            ),
            ReviewItem(
                id = "rev_4",
                sessionId = "sess_4",
                subjectId = "sub_rlm",
                topicName = "1. Lógica Proposicional, Equivalências e Leis de De Morgan",
                scheduledDateIso = today.minusDays(1).toString(),
                cycleNumber = 2,
                totalCycles = 4,
                intervalDays = 7,
                completed = false,
                notes = "Tabela de equivalências da condicional (Contrapositiva e Disjunção)."
            ),
            // Programadas
            ReviewItem(
                id = "rev_5",
                sessionId = "sess_1",
                subjectId = "sub_adm",
                topicName = "2. Nova Lei de Licitações e Contratos (Lei 14.133/2021)",
                scheduledDateIso = today.plusDays(3).toString(),
                cycleNumber = 3,
                totalCycles = 6,
                intervalDays = 7,
                completed = false,
                notes = "Revisar Art. 74 e Art. 75 (Inexigibilidade vs Dispensa)."
            ),
            ReviewItem(
                id = "rev_6",
                sessionId = "sess_5",
                subjectId = "sub_port",
                topicName = "2. Concordância Verbal, Nominal e Regência / Crase",
                scheduledDateIso = today.plusDays(7).toString(),
                cycleNumber = 4,
                totalCycles = 6,
                intervalDays = 14,
                completed = false,
                notes = "Casos facultativos de crase (Até a / Pronomes possessivos femininos)."
            ),
            ReviewItem(
                id = "rev_7",
                sessionId = "sess_8",
                subjectId = "sub_ti",
                topicName = "2. Engenharia de Dados, Data Warehouse e BI",
                scheduledDateIso = today.plusDays(14).toString(),
                cycleNumber = 4,
                totalCycles = 5,
                intervalDays = 30,
                completed = false,
                notes = "Revisar arquitetura Medalhão (Bronze, Silver, Gold) e OLAP."
            ),
            // Concluídas
            ReviewItem(
                id = "rev_8",
                sessionId = "sess_7",
                subjectId = "sub_adm",
                topicName = "1. Atos Administrativos: Requisitos, Atributos e Extinção",
                scheduledDateIso = today.minusDays(3).toString(),
                cycleNumber = 1,
                totalCycles = 5,
                intervalDays = 1,
                completed = true,
                completedDateIso = today.minusDays(3).toString(),
                notes = "Concluída com 88% de acertos em bateria de 50 questões."
            ),
            ReviewItem(
                id = "rev_9",
                sessionId = "sess_9",
                subjectId = "sub_const",
                topicName = "3. Controle de Constitucionalidade (ADI, ADC, ADPF)",
                scheduledDateIso = today.minusDays(5).toString(),
                cycleNumber = 2,
                totalCycles = 5,
                intervalDays = 7,
                completed = true,
                completedDateIso = today.minusDays(4).toString(),
                notes = "Legitimados universais vs especiais (pertinência temática)."
            )
        )

        val flashcards = listOf(
            Flashcard(
                id = "fc_1",
                subjectId = "sub_adm",
                topicName = "Atos Administrativos",
                front = "Quais são os 5 elementos/requisitos de validade do Ato Administrativo (mnemônico CO-FI-FO-MO-OB)?",
                back = "1. Competência (Sujeito)\n2. Finalidade\n3. Forma\n4. Motivo\n5. Objeto\n\n(Nota: Motivo e Objeto podem ser discricionários; os demais são vinculados).",
                nextReviewDateIso = today.toString(),
                intervalDays = 3,
                easeFactor = 2.5f,
                repetitions = 2
            ),
            Flashcard(
                id = "fc_2",
                subjectId = "sub_const",
                topicName = "Controle de Constitucionalidade",
                front = "Quais são os legitimados que exigem Pertinência Temática (Legitimados Especiais) para propor ADI/ADC/ADPF?",
                back = "• Governador de Estado/DF\n• Mesa de Assembleia Legislativa / Câmara Legislativa do DF\n• Confederação Sindical ou Entidade de Classe de âmbito nacional.\n\n(Dica: Mesas do Congresso, Presidente, PGR, OAB e Partidos Políticos são universais).",
                nextReviewDateIso = today.toString(),
                intervalDays = 5,
                easeFactor = 2.6f,
                repetitions = 3
            ),
            Flashcard(
                id = "fc_3",
                subjectId = "sub_rlm",
                topicName = "Lógica Proposicional",
                front = "Qual é a negação lógica da condicional 'Se estudo (P), então passo (Q)' (P → Q)?",
                back = "Regra do MANÉ (Mantém a primeira E Nega a segunda):\n\n¬(P → Q)  ⇔  P ∧ ¬Q\n\n'Estudo E não passo' (Note que a negação de uma condicional NÃO é outra condicional!).",
                nextReviewDateIso = today.toString(),
                intervalDays = 2,
                easeFactor = 2.4f,
                repetitions = 1
            ),
            Flashcard(
                id = "fc_4",
                subjectId = "sub_ti",
                topicName = "Banco de Dados & ACID",
                front = "O que significam as propriedades ACID de uma transação em Banco de Dados Relacional?",
                back = "• Atomicidade (Tudo ou nada)\n• Consistência (Respeito às regras e integridade)\n• Isolamento (Transações concorrentes não interferem)\n• Durabilidade (Efeitos persistem após commit mesmo em falha elétrica).",
                nextReviewDateIso = today.plusDays(1).toString(),
                intervalDays = 4,
                easeFactor = 2.5f,
                repetitions = 2
            ),
            Flashcard(
                id = "fc_5",
                subjectId = "sub_port",
                topicName = "Crase e Regência",
                front = "Quais são os 3 casos em que a Crase é FACULTATIVA na língua portuguesa?",
                back = "1. Antes de nomes próprios femininos ('Entreguei o livro a/à Mariana')\n2. Antes de pronomes possessivos femininos adjetivos no singular ('Refiro-me a/à minha meta')\n3. Depois da preposição 'até' ('Fui até a/à biblioteca').",
                nextReviewDateIso = today.toString(),
                intervalDays = 7,
                easeFactor = 2.7f,
                repetitions = 4
            )
        )

        val errorNotes = listOf(
            ErrorNote(
                id = "err_1",
                subjectId = "sub_adm",
                topicName = "Lei 14.133/2021 - Modalidades de Licitação",
                statement = "(FGV 2025) Na modalidade Diálogo Competitivo, a Administração não pode revelar a outros licitantes as soluções propostas por um participante sem o seu consentimento.",
                reason = ErrorReason.LACUNA_TEORICA,
                correctExplanation = "CORRETO (Art. 32, § 1º, IV da Lei 14.133/2021). É expressamente vedado à Administração revelar a outros licitantes as soluções propostas ou informações sigilosas comunicadas por um licitante sem o seu consentimento prévio.",
                createdAtIso = today.minusDays(2).toString(),
                resolved = false
            ),
            ErrorNote(
                id = "err_2",
                subjectId = "sub_const",
                topicName = "Direitos Fundamentais - Art. 5º",
                statement = "(Cebraspe) As associações podem representar seus filiados judicial ou extrajudicialmente mediante simples previsão estatutária, dispensada autorização expressa.",
                reason = ErrorReason.FALTA_ATENCAO,
                correctExplanation = "ERRADO! Cuidado para não confundir Representação Associativa (Art. 5º, XXI - exige autorização EXPRESSA) com Mandado de Segurança Coletivo / Substituição Processual Sindical (Art. 5º, LXX e Art. 8º, III - independem de autorização específica).",
                createdAtIso = today.minusDays(4).toString(),
                resolved = false
            ),
            ErrorNote(
                id = "err_3",
                subjectId = "sub_ti",
                topicName = "Segurança da Informação - Criptografia",
                statement = "(FCC) Para garantir simultaneamente confidencialidade e autenticidade em uma mensagem enviada de Alice para Bob, Alice deve cifrar a mensagem com sua chave privada.",
                reason = ErrorReason.INTERPRETACAO,
                correctExplanation = "ERRADO. Cifrar com a chave privada de Alice garante apenas AUTENTICIDADE (assinatura digital), pois qualquer pessoa tem a chave pública de Alice. Para CONFIDENCIALIDADE, deve-se cifrar com a chave PÚBLICA do destinatário (Bob).",
                createdAtIso = today.minusDays(6).toString(),
                resolved = true
            ),
            ErrorNote(
                id = "err_4",
                subjectId = "sub_cont",
                topicName = "CPC 00 & CPC 25 - Provisões",
                statement = "(Cebraspe) Um passivo contingente com saída de recursos provável deve ser divulgado apenas em notas explicativas.",
                reason = ErrorReason.LACUNA_TEORICA,
                correctExplanation = "ERRADO! Se a saída de recursos é PROVÁVEL e mensurável com segurança, deixa de ser mero passivo contingente e passa a ser reconhecido no Balanço Patrimonial como PROVISÃO.",
                createdAtIso = today.minusDays(9).toString(),
                resolved = false
            )
        )

        val simulados = listOf(
            SimuladoResult(
                id = "sim_1",
                name = "1º Simulado Nacional Pós-Edital",
                banca = "Cebraspe",
                dateIso = today.minusDays(35).toString(),
                durationMinutes = 240,
                totalQuestions = 120,
                correct = 84,
                wrong = 18,
                blank = 18,
                netScore = 66.0f
            ),
            SimuladoResult(
                id = "sim_2",
                name = "2º Simulado Intensivo FGV",
                banca = "FGV",
                dateIso = today.minusDays(21).toString(),
                durationMinutes = 250,
                totalQuestions = 100,
                correct = 78,
                wrong = 22,
                blank = 0,
                netScore = 78.0f
            ),
            SimuladoResult(
                id = "sim_3",
                name = "3º Simulado Estratégico Cebraspe",
                banca = "Cebraspe",
                dateIso = today.minusDays(10).toString(),
                durationMinutes = 235,
                totalQuestions = 120,
                correct = 94,
                wrong = 11,
                blank = 15,
                netScore = 83.0f
            ),
            SimuladoResult(
                id = "sim_4",
                name = "4º Simulado Geral Alta Performance",
                banca = "FGV",
                dateIso = today.minusDays(2).toString(),
                durationMinutes = 230,
                totalQuestions = 100,
                correct = 87,
                wrong = 13,
                blank = 0,
                netScore = 87.0f
            )
        )

        val essays = listOf(
            EssayResult(
                id = "ess_1",
                theme = "Desafios da Governança Digital e Proteção de Dados no Setor Público",
                dateIso = today.minusDays(30).toString(),
                durationMinutes = 65,
                c1 = 160,
                c2 = 160,
                c3 = 140,
                c4 = 160,
                c5 = 160,
                notes = "Melhorar conectivos interparágrafos e citar a Lei 14.129/2021 (Governo Digital)."
            ),
            EssayResult(
                id = "ess_2",
                theme = "Responsabilidade Fiscal, Transparência e Controle Social no Brasil",
                dateIso = today.minusDays(18).toString(),
                durationMinutes = 58,
                c1 = 160,
                c2 = 180,
                c3 = 160,
                c4 = 180,
                c5 = 160,
                notes = "Ótima fundamentação na LRF (LC 101/2000) e jurisprudência do TCU."
            ),
            EssayResult(
                id = "ess_3",
                theme = "Inteligência Artificial no Judiciário e Administração: Eficiência vs Devido Processo",
                dateIso = today.minusDays(9).toString(),
                durationMinutes = 52,
                c1 = 180,
                c2 = 180,
                c3 = 180,
                c4 = 180,
                c5 = 180,
                notes = "Excelente estrutura dissertativa e domínio sintático."
            ),
            EssayResult(
                id = "ess_4",
                theme = "Reforma Tributária, Federalismo Fiscal e Redução de Desigualdades Regionais",
                dateIso = today.minusDays(1).toString(),
                durationMinutes = 50,
                c1 = 200,
                c2 = 180,
                c3 = 200,
                c4 = 180,
                c5 = 200,
                notes = "Nota 960/1000! Argumentação sólida com menção à EC 132/2023."
            )
        )

        return AppStateSnapshot(
            userName = "Alex Silva",
            targetExamName = "Auditor Fiscal & Tribunais",
            weeklyGoalMinutes = 1560, // 26h 00m
            dailyGoalMinutes = 220,   // 3h 40m
            annualGoalHours = 1200,
            isDarkMode = true,
            planningModeIsCycle = true,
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

    private data class SessionSeed(
        val daysAgo: Int,
        val subjectId: String,
        val topicId: String,
        val topicName: String,
        val netMin: Int,
        val pauseMin: Int,
        val type: StudyType,
        val qTotal: Int,
        val qCorrect: Int,
        val pages: Int,
        val stopPoint: String,
        val notes: String
    )
}
