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

}

