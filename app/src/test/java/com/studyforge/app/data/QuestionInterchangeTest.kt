package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class QuestionInterchangeTest {
    @Test fun csvRoundTripsCommasQuotesAndMultilineText() {
        val question = QuestionEntity("id-1", "What, exactly?\nSay \"yes\"", "A, B", explanation = "line 1\nline 2", subject = "Physics", tagsCsv = "vectors, motion", sourceTitle = "Physics Textbook", sourceDetail = "Chapter 2, page 17")
        val encoded = QuestionInterchange.exportCsv(listOf(question))
        val decoded = QuestionInterchange.importCsv(encoded).single()
        assertEquals(question.id, decoded.id)
        assertEquals(question.prompt, decoded.prompt)
        assertEquals(question.answer, decoded.answer)
        assertEquals(question.explanation, decoded.explanation)
        assertEquals(question.tagsCsv, decoded.tags)
        assertEquals(question.sourceTitle, decoded.sourceTitle)
        assertEquals(question.sourceDetail, decoded.sourceDetail)
    }

    @Test fun projectedCsvAndAnkiExportsMatchEntityExportByteForByte() {
        val questions = listOf(
            QuestionEntity(
                id = "projection-1", prompt = "Prompt, with comma", answer = "Answer\nline",
                explanation = "Explain\tthis", type = "MCQ", optionsJson = "[\"A\",\"B\"]",
                subject = "Physics", chapter = "Waves", topic = "Sound", tagsCsv = "one,two",
                difficulty = "Hard", exam = "Board", status = "Verified", latex = "x^2",
                sourceTitle = "Text", sourceDetail = "Page 4"
            ),
            QuestionEntity("projection-io", "diagram", "answer", type = "Image Occlusion")
        )
        val projected = questions.map { q ->
            QuestionTableExportRow(
                q.id, q.type, q.prompt, q.answer, q.explanation, q.optionsJson, q.subject,
                q.chapter, q.topic, q.tagsCsv, q.difficulty, q.exam, q.status, q.latex,
                q.sourceTitle, q.sourceDetail
            )
        }
        assertEquals(QuestionInterchange.exportCsv(questions), QuestionInterchange.exportCsvRows(projected))
        assertEquals(QuestionInterchange.exportAnkiTsv(questions), QuestionInterchange.exportAnkiTsvRows(projected))
    }

    @Test fun csvImportsHeaderlessTwoColumnRows() {
        val row = QuestionInterchange.importCsv("front,back\nQuestion,Answer").single()
        assertEquals("Question", row.prompt)
        assertEquals("Answer", row.answer)
    }

    @Test fun ankiTsvSupportsQuotedTabsAndHeaderlessCards() {
        val rows = QuestionInterchange.importAnkiTsv("\"Front\tfield\"\t\"Back\nfield\"\ttag1 tag2")
        assertEquals(1, rows.size)
        assertEquals("Front\tfield", rows.single().prompt)
        assertEquals("Back\nfield", rows.single().answer)
        assertEquals("tag1,tag2", rows.single().tags)
    }


    @Test fun previewReportsInvalidRowsAndKeepsValidRows() {
        val preview = QuestionInterchange.previewCsv("front,back\nGood question,Good answer\nMissing answer,", emptyList())
        assertEquals(2, preview.totalRows)
        assertEquals(1, preview.rows.size)
        assertEquals(1, preview.issues.size)
        assertEquals(3, preview.issues.single().rowNumber)
        assertTrue(preview.canImport)
    }

    @Test fun previewSkipsExistingAndWithinFileDuplicates() {
        val existing = listOf(QuestionEntity("existing", "Same prompt", "Same answer"))
        val preview = QuestionInterchange.previewCsv(
            "front,back\nSame prompt,Same answer\nNew prompt,New answer\nNew prompt,New answer",
            existing
        )
        assertEquals(1, preview.rows.size)
        assertEquals("New prompt", preview.rows.single().prompt)
        assertEquals(2, preview.duplicateCount)
        assertEquals(1, preview.newCount)
    }

    @Test fun lightweightContentProjectionPreservesDuplicateAndStableIdPreviewRules() {
        val existing = listOf(
            QuestionContentIdentity("same-content", "  Same   prompt ", "Same answer"),
            QuestionContentIdentity("stable-id", "Old prompt", "Old answer")
        )
        val preview = QuestionInterchange.previewCsvWithExistingContent(
            "id,prompt,answer\nstable-id,Changed prompt,Changed answer\ndup-id,same prompt,Same answer\nfresh-id,Another,Answer",
            existing
        )
        assertEquals(1, preview.updateCount)
        assertEquals(1, preview.duplicateCount)
        assertEquals(1, preview.newCount)
        assertEquals(listOf("stable-id", "fresh-id"), preview.rows.map { it.id })
    }

    @Test fun matchingStableIdIsClassifiedAsUpdate() {
        val existing = listOf(QuestionEntity("stable-id", "Old prompt", "Old answer"))
        val preview = QuestionInterchange.previewCsv(
            "id,prompt,answer\nstable-id,Changed prompt,Changed answer", existing
        )
        assertEquals(1, preview.updateCount)
        assertEquals(0, preview.newCount)
        assertEquals("stable-id", preview.rows.single().id)
    }

    @Test fun ankiPreviewDetectsDuplicateCards() {
        val preview = QuestionInterchange.previewAnkiTsv(
            "Front\tBack\tTags\nQuestion\tAnswer\ttag\nQuestion\tAnswer\tother", emptyList()
        )
        assertEquals(1, preview.rows.size)
        assertEquals(1, preview.duplicateCount)
    }


    @Test fun csvInterchangeDispatchesLegacyTypeCasingWithoutRewritingImportedType() {
        val matching = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("Mass", "kg"), MatchingOrderingRules.Pair("Time", "s")
        ))
        val ordering = MatchingOrderingRules.encodeOrder(listOf("First", "Second"))
        val multi = MultiSelectRules.encode(listOf("A", "B"))
        fun csvCell(value: String): String = "\"${value.replace("\"", "\"\"")}\""
        val source = buildString {
            append("type,prompt,answer,options\n")
            listOf(
                listOf(" mCq ", "Pick", "A", "A | B"),
                listOf(" cLoZe ", "The {{c1::nucleus}}", "ignored", ""),
                listOf(" MULTI-SELECT ", "Select", multi, "A | B | C"),
                listOf(" matching ", "Pair", matching, "Mass | Time"),
                listOf(" ORDERING ", "Order", ordering, "Second | First")
            ).forEach { row -> append(row.joinToString(",", transform = ::csvCell)).append('\n') }
        }
        val preview = QuestionInterchange.previewCsv(source, emptyList())
        assertEquals(5, preview.rows.size)
        assertEquals(listOf("mCq", "cLoZe", "MULTI-SELECT", "matching", "ORDERING"), preview.rows.map { it.type.trim() })
        assertEquals("nucleus", preview.rows[1].answer)
        assertTrue(preview.issues.isEmpty())
    }

    @Test fun csvAndAnkiExportsOmitLegacyCasedImageOcclusionRows() {
        val image = QuestionEntity("io-legacy", "Diagram", "labels", type = " image occlusion ")
        assertFalse(QuestionInterchange.exportCsv(listOf(image)).contains("io-legacy"))
        assertEquals("", QuestionInterchange.exportAnkiTsv(listOf(image)))
    }

    @Test fun rejectsUnclosedQuotedField() {
        assertThrows(IllegalArgumentException::class.java) { QuestionInterchange.importCsv("front,back\n\"oops,answer") }
    }
    @Test fun previewRejectsUnsupportedTypesAndInvalidMcqOptions() {
        val invalidType = QuestionInterchange.previewCsv("type,prompt,answer\nEssay,Question,Answer", emptyList())
        assertEquals(0, invalidType.rows.size)
        assertTrue(invalidType.issues.single().message.contains("Unsupported question type"))
        val invalidMcq = QuestionInterchange.previewCsv("type,prompt,answer,options\nMCQ,Question,A,B | C", emptyList())
        assertEquals(0, invalidMcq.rows.size)
        assertTrue(invalidMcq.issues.single().message.contains("MCQ/True-False"))
        val validMcq = QuestionInterchange.previewCsv("type,prompt,answer,options\nMCQ,Question,A,A | B", emptyList())
        assertEquals(1, validMcq.rows.size)
    }

    @Test fun multiSelectCsvRoundTripsCorrectSetAndRejectsInvalidSets() {
        val answer = MultiSelectRules.encode(listOf("Option B", "Option A"))
        val source = QuestionEntity(
            id = "multi-1", prompt = "Select all prime numbers", answer = answer,
            type = "Multi-select", optionsJson = "[\"Option A\",\"Option B\",\"Option C\"]"
        )
        val csv = QuestionInterchange.exportCsv(listOf(source))
        val preview = QuestionInterchange.previewCsv(csv, emptyList())
        assertEquals(1, preview.rows.size)
        assertEquals(setOf("Option A", "Option B"), MultiSelectRules.decode(preview.rows.single().answer))
        val invalid = QuestionInterchange.previewCsv(
            "type,prompt,answer,options\nMulti-select,Select,[],A | B", emptyList()
        )
        assertTrue(invalid.rows.isEmpty())
        assertTrue(invalid.issues.single().message.contains("Invalid multi-select"))
    }

    @Test fun matchingAndOrderingCsvRoundTripCanonicalPayloads() {
        val matchingAnswer = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("Mass", "kg"), MatchingOrderingRules.Pair("Time", "s")
        ))
        val orderingAnswer = MatchingOrderingRules.encodeOrder(listOf("Hypothesis", "Experiment", "Observation"))
        val questions = listOf(
            QuestionEntity("matching", "Match units", matchingAnswer, type = "Matching", optionsJson = "[\"Mass\",\"Time\"]"),
            QuestionEntity("ordering", "Order the method", orderingAnswer, type = "Ordering", optionsJson = "[\"Observation\",\"Hypothesis\",\"Experiment\"]")
        )
        val rows = QuestionInterchange.importCsv(QuestionInterchange.exportCsv(questions))
        assertEquals(listOf("Matching", "Ordering"), rows.map { it.type })
        assertEquals(matchingAnswer, rows[0].answer)
        assertEquals(orderingAnswer, rows[1].answer)
        assertNull(MatchingOrderingRules.validateMatching(rows[0].options.split('|'), rows[0].answer))
        assertNull(MatchingOrderingRules.validateOrdering(rows[1].options.split('|'), rows[1].answer))
    }

    @Test fun clozeCsvRoundTripsWithTheDeletionTextAsTheCanonicalAnswer() {
        val source = QuestionEntity(
            id = "cloze-csv-1",
            prompt = "The {{c1::mitochondrion}} makes {{c2::ATP}}.",
            answer = "old answer",
            type = "Cloze"
        )
        val csv = QuestionInterchange.exportCsv(listOf(source))
        val preview = QuestionInterchange.previewCsv(csv, emptyList())
        assertEquals(1, preview.rows.size)
        assertEquals("mitochondrion; ATP", preview.rows.single().answer)
        assertEquals(source.prompt, preview.rows.single().prompt)
    }

    @Test fun clozeCsvImportValidatesMarkupAndDerivesAnswerFromPrompt() {
        val valid = QuestionInterchange.previewCsv(
            "type,prompt,answer\nCloze,The {{c1::mitochondrion}} makes {{c2::ATP}},incorrect spreadsheet answer",
            emptyList()
        )
        assertEquals(1, valid.rows.size)
        assertEquals("mitochondrion; ATP", valid.rows.single().answer)

        val blankBack = QuestionInterchange.previewCsv(
            "type,prompt,answer\nCloze,The {{c1::nucleus}} stores DNA,",
            emptyList()
        )
        assertEquals(1, blankBack.rows.size)
        assertEquals("nucleus", blankBack.rows.single().answer)

        val malformed = QuestionInterchange.previewCsv(
            "type,prompt,answer\nCloze,No deletion here,answer",
            emptyList()
        )
        assertTrue(malformed.rows.isEmpty())
        assertTrue(malformed.issues.single().message.contains("Cloze rows need"))
    }

    @Test fun rejectsQuoteInsideUnquotedField() {
        assertThrows(IllegalArgumentException::class.java) {
            QuestionInterchange.importCsv("front,back\nQuestion with \"quote,Answer")
        }
    }

    @Test fun rejectsCharactersAfterClosingQuotedField() {
        assertThrows(IllegalArgumentException::class.java) {
            QuestionInterchange.importCsv("front,back\n\"Question\"suffix,Answer")
        }
    }

    @Test fun acceptsQuotedFieldFollowedByDelimiterAndCrLf() {
        val rows = QuestionInterchange.parseDelimited("\"Front, part\",Back\r\nNext,Answer\r\n", ',')
        assertEquals(listOf(listOf("Front, part", "Back"), listOf("Next", "Answer")), rows)
    }


    @Test fun csvPreviewRejectsNumericalBecauseItCannotCarryTemplateBlocks() {
        val preview = QuestionInterchange.previewCsv(
            "id,type,prompt,answer\\nnum-1,Numerical,Calculate speed,Generated answer",
            emptyList()
        )
        assertTrue(preview.rows.isEmpty())
        assertEquals(1, preview.issues.size)
        assertTrue(preview.issues.single().message.contains("numerical_template"))
        assertTrue(preview.issues.single().message.contains(".sfq.json"))
    }

    @Test fun csvAndAnkiExportsOmitNumericalQuestionsToPreventTemplateLoss() {
        val questions = listOf(
            QuestionEntity("num-export", "Calculate speed", "Generated", type = "Numerical"),
            QuestionEntity("flash-export", "Front", "Back", type = "Flashcard")
        )
        val csv = QuestionInterchange.exportCsv(questions)
        val anki = QuestionInterchange.exportAnkiTsv(questions)
        assertFalse(csv.contains("num-export"))
        assertFalse(csv.contains("Calculate speed"))
        assertTrue(csv.contains("flash-export"))
        assertFalse(anki.contains("Calculate speed"))
        assertTrue(anki.contains("Front"))
    }
}
