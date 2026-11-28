package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class QuestionAuthoringRulesTest {
    @Test fun importedMultiSelectRequiresValidOptionsAndCorrectSet() {
        val valid = QuestionEntity(
            id = "multi-valid", prompt = "Select all", answer = MultiSelectRules.encode(listOf("A", "C")),
            type = "Multi-select", optionsJson = "[\"A\",\"B\",\"C\"]"
        )
        assertNull(QuestionAuthoringRules.validateImportedMultiSelect(valid))
        assertNotNull(QuestionAuthoringRules.validateImportedMultiSelect(valid.copy(optionsJson = "not-json")))
        assertNotNull(QuestionAuthoringRules.validateImportedMultiSelect(valid.copy(answer = "[]")))
        assertNull(QuestionAuthoringRules.validateImportedMultiSelect(valid.copy(type = "MCQ")))
    }

    @Test fun rejectsBlankPartPromptAndAnswer() {
        val part = QuestionPartEntity("p", "q", 0, " ", "answer")
        assertTrue(QuestionAuthoringRules.validateParts(listOf(part))!!.contains("prompt"))
        val second = part.copy(prompt = "prompt", answer = "")
        assertTrue(QuestionAuthoringRules.validateParts(listOf(second))!!.contains("answer"))
    }

    @Test fun rejectsNonPositiveAndNonFinitePoints() {
        assertNotNull(QuestionAuthoringRules.validateParts(listOf(QuestionPartEntity("p", "q", 0, "p", "a", points = 0.0))))
        assertNotNull(QuestionAuthoringRules.validateParts(listOf(QuestionPartEntity("p", "q", 0, "p", "a", points = Double.NaN))))
    }

    @Test fun validatesStructuredTableAndGraphBlocksBeforeSave() {
        val badTable = QuestionContentBlockEntity("table", "q", 0, "TABLE", "")
        assertTrue(QuestionAuthoringRules.validateBlocks(listOf(badTable))!!.contains("Table block"))
        val badGraph = QuestionContentBlockEntity("graph", "q", 0, "GRAPH", "1,2\n3,no")
        assertTrue(QuestionAuthoringRules.validateBlocks(listOf(badGraph))!!.contains("Graph block"))
        val valid = listOf(
            badTable.copy(text = "x|y\n1|2"),
            badGraph.copy(text = "0,1\n1,2")
        )
        assertEquals(null, QuestionAuthoringRules.validateBlocks(valid))
    }

    @Test fun normalizesBlockOrderAndPreservesUnknownKinds() {
        val blocks = listOf(
            QuestionContentBlockEntity("b1", "old", 9, "future-kind", "one", mediaBase64 = "YWJj", mediaMimeType = "image/png", altText = "sample"),
            QuestionContentBlockEntity("b2", "old", 3, "latex", "x")
        )
        val normalized = QuestionAuthoringRules.normalizeBlocks("q", blocks)
        assertEquals(listOf(0, 1), normalized.map { it.position })
        assertEquals(listOf("FUTURE-KIND", "LATEX"), normalized.map { it.kind })
        assertTrue(normalized.all { it.questionId == "q" })
        assertEquals("YWJj", normalized.first().mediaBase64)
        assertEquals("image/png", normalized.first().mediaMimeType)
    }

    @Test fun normalizesMultipartOwnershipAndOrder() {
        val parts = listOf(
            QuestionPartEntity("p1", "old", 4, " first ", " answer ", points = 2.0),
            QuestionPartEntity("p2", "old", 8, "second", "answer", points = 1.0)
        )
        val normalized = QuestionAuthoringRules.normalizeParts("q", parts)
        assertEquals(listOf(0, 1), normalized.map { it.position })
        assertTrue(normalized.all { it.questionId == "q" })
        assertEquals("first", normalized.first().prompt)
    }

    @Test fun importedDerivationsAcceptLegacyAndCurrentFormatsWithoutRewritingPayload() {
        val legacy = QuestionContentBlockEntity("b1", "q1", 0, "DERIVATION", "Start|F=ma|Use Newton's law")
        val currentText = "Start|F=ma|Use Newton's law|F = ma|Identify force, mass and acceleration\nSolve|a=F/m|Rearrange|F/m|Divide by mass"
        val current = QuestionContentBlockEntity("b2", "q1", 1, "derivation", currentText)
        assertNull(QuestionAuthoringRules.validateImportedDerivations(listOf(legacy, current)))
        assertEquals(currentText, current.text)
    }

    @Test fun importedDerivationsRejectMissingEquationsAndOversizedPayloads() {
        val missingEquation = QuestionContentBlockEntity("b1", "q1", 0, "DERIVATION", "Start||No equation")
        assertTrue(QuestionAuthoringRules.validateImportedDerivations(listOf(missingEquation))!!.contains("equation"))
        val oversized = QuestionContentBlockEntity("b2", "q1", 0, "DERIVATION", "x".repeat(20001))
        assertTrue(QuestionAuthoringRules.validateImportedDerivations(listOf(oversized))!!.contains("20,000"))
    }
}
