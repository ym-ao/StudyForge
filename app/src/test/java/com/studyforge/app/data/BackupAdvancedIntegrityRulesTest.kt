package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupAdvancedIntegrityRulesTest {
    private val question = QuestionEntity(id = "q1", prompt = "Prompt", answer = "Answer")

    @Test fun validAdvancedRecordsPassPreflight() {
        val issue = BackupAdvancedIntegrityRules.validate(
            listOf(question),
            listOf(QuestionContentBlockEntity("b1", "q1", 0, "derivation")),
            listOf(QuestionPartEntity("p1", "q1", 0, "Part", "Answer")),
            listOf(QuestionVersionEntity("v1", "q1", 1, 10L, "{}"))
        )
        assertNull(issue)
    }

    @Test fun duplicateQuestionIdsAreRejected() {
        assertEquals("Duplicate question ID: q1", BackupAdvancedIntegrityRules.validate(
            listOf(question, question), emptyList(), emptyList(), emptyList()
        ))
    }

    @Test fun orphanedAdvancedRecordsAreRejected() {
        assertEquals("Content block b1 references missing question missing", BackupAdvancedIntegrityRules.validate(
            listOf(question), listOf(QuestionContentBlockEntity("b1", "missing", 0, "text")), emptyList(), emptyList()
        ))
        assertEquals("Question part p1 references missing question missing", BackupAdvancedIntegrityRules.validate(
            listOf(question), emptyList(), listOf(QuestionPartEntity("p1", "missing", 0, "Part", "Answer")), emptyList()
        ))
        assertEquals("Question version v1 references missing question missing", BackupAdvancedIntegrityRules.validate(
            listOf(question), emptyList(), emptyList(), listOf(QuestionVersionEntity("v1", "missing", 1, 10L, "{}"))
        ))
    }

    @Test fun duplicateAdvancedIdsAndPositionsAreRejected() {
        val duplicateBlock = QuestionContentBlockEntity("b1", "q1", 0, "text")
        assertEquals("Duplicate content-block ID: b1", BackupAdvancedIntegrityRules.validate(
            listOf(question), listOf(duplicateBlock, duplicateBlock.copy(questionId = "q1", position = 1)), emptyList(), emptyList()
        ))
        assertEquals("Duplicate content-block position 0 for question q1", BackupAdvancedIntegrityRules.validate(
            listOf(question), listOf(duplicateBlock, duplicateBlock.copy(id = "b2")), emptyList(), emptyList()
        ))
        val duplicatePart = QuestionPartEntity("p1", "q1", 0, "Part", "Answer")
        assertEquals("Duplicate question-part position 0 for question q1", BackupAdvancedIntegrityRules.validate(
            listOf(question), emptyList(), listOf(duplicatePart, duplicatePart.copy(id = "p2")), emptyList()
        ))
    }

    @Test fun duplicateQuestionVersionIdsAreRejected() {
        val version = QuestionVersionEntity("v1", "q1", 1, 10L, "{}")
        assertEquals("Duplicate question-version ID: v1", BackupAdvancedIntegrityRules.validate(
            listOf(question), emptyList(), emptyList(), listOf(version, version.copy(versionNumber = 2))
        ))
    }
    @Test fun duplicateQuestionVersionNumbersAndInvalidNumbersAreRejected() {
        val first = QuestionVersionEntity("v1", "q1", 2, 10L, "{}")
        val duplicateNumber = first.copy(id = "v2")
        assertEquals("Duplicate question-version number 2 for question q1", BackupAdvancedIntegrityRules.validate(
            listOf(question), emptyList(), emptyList(), listOf(first, duplicateNumber)
        ))
        assertEquals("Question version v0 has an invalid version number", BackupAdvancedIntegrityRules.validate(
            listOf(question), emptyList(), emptyList(), listOf(first.copy(id = "v0", versionNumber = 0))
        ))
    }

    private fun numericalQuestionAndBlock(): Pair<QuestionEntity, QuestionContentBlockEntity> {
        val template = NumericalTemplateEngine.Template(
            id = "template-1", prompt = "Calculate {distance} / {time}.",
            explanation = "Use {distance} and {time}.",
            variables = listOf(
                NumericalTemplateEngine.Variable("distance", 10.0, 20.0, 0, "m"),
                NumericalTemplateEngine.Variable("time", 1.0, 5.0, 0, "s")
            ), answerExpression = "distance / time", answerUnit = "m/s"
        )
        val question = QuestionEntity("q-num", template.prompt, "Generated", type = " Numerical ")
        return question to NumericalTemplateCodec.toContentBlock(question.id, template)
    }

    @Test fun completeNumericalBackupRequiresOneValidTemplateAndKnownPlaceholders() {
        val (question, block) = numericalQuestionAndBlock()
        assertNull(BackupAdvancedIntegrityRules.validateQuestionPayloads(
            listOf(question), listOf(block.copy(kind = " NUMERICAL_TEMPLATE ")), emptyList(), true, true
        ))
        assertEquals("Question q-num: Expected exactly one numerical template block.",
            BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(question), emptyList(), emptyList(), true, true))
        val malformed = block.copy(text = block.text.replace("{distance}", "{missing}"))
        assertEquals("Question q-num: Numerical prompt or explanation contains an undefined variable.",
            BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(question), listOf(malformed), emptyList(), true, true))
    }

    @Test fun numericalTemplateCannotBeAttachedToAnotherQuestionType() {
        val (_, block) = numericalQuestionAndBlock()
        assertEquals("Question q1: Numerical template blocks can only be attached to Numerical questions.",
            BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(question), listOf(block.copy(questionId = "q1")), emptyList(), true, true))
    }

    @Test fun completeDerivationAndMultipartBackupsRequireTheirPayloads() {
        val derivation = question.copy(type = "Derivation")
        assertEquals("Question q1: Derivation questions need a DERIVATION content block.",
            BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(derivation), emptyList(), emptyList(), true, true))
        assertNull(BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(derivation), emptyList(), emptyList(), false, true))
        val paddedDerivation = QuestionContentBlockEntity("d1", derivation.id, 0, "  derivation  ", "Step | x = 1")
        assertNull(BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(derivation), listOf(paddedDerivation), emptyList(), true, true))

        val multipart = question.copy(type = "Multipart")
        assertEquals("Question q1: Multipart questions need at least one part.",
            BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(multipart), emptyList(), emptyList(), true, true))
        assertNull(BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(multipart), emptyList(), emptyList(), true, false))
    }

    @Test fun invalidMultipartPartValuesAreRejectedDuringBackupPreflight() {
        val part = QuestionPartEntity("p1", "q1", 0, "", "Answer")
        assertEquals("Part 1 needs a prompt.", BackupAdvancedIntegrityRules.validateQuestionPayloads(
            listOf(question), emptyList(), listOf(part), true, true
        ))
    }

    @Test fun backupPreflightValidatesSingleChoiceAndClozeSemantics() {
        val mcq = question.copy(type = "mCq", optionsJson = "[\"A\",\"B\"]", answer = "C")
        assertEquals("Question q1: MCQ needs at least two unique options and an answer matching one option.",
            BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(mcq), emptyList(), emptyList(), true, true))
        val cloze = question.copy(type = "Cloze", prompt = "No deletion here")
        assertEquals("Question q1: Cloze question has no valid deletion.",
            BackupAdvancedIntegrityRules.validateQuestionPayloads(listOf(cloze), emptyList(), emptyList(), true, true))
        assertNull(BackupAdvancedIntegrityRules.validateQuestionPayloads(
            listOf(cloze.copy(prompt = "Water is {{c1::H2O}}")), emptyList(), emptyList(), true, true
        ))
    }

}

