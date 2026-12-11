package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupExamAttemptRulesTest {
    private fun attempt(id: String = "attempt-1", startedAt: Long = 100L) = ExamAttemptEntity(
        id = id, startedAt = startedAt, completedAt = 200L, durationSeconds = 60,
        questionCount = 2, answeredCount = 2, markedCount = 0, earnedPoints = 1.0,
        possiblePoints = 2.0, scorePercent = 50.0, itemsJson = "[]"
    )

    @Test fun acceptsNewAndIdempotentlyReimportedAttempts() {
        assertNull(BackupExamAttemptRules.validate(listOf(attempt()), emptyMap()))
        assertNull(BackupExamAttemptRules.validate(listOf(attempt()), mapOf("attempt-1" to 100L)))
    }

    @Test fun rejectsBlankAttemptIds() {
        assertEquals("Backup contains an exam attempt with a blank ID",
            BackupExamAttemptRules.validate(listOf(attempt(id = " ")), emptyMap()))
    }

    @Test fun rejectsDuplicateIncomingAttemptIds() {
        assertEquals("Backup contains duplicate exam attempt ID: attempt-1",
            BackupExamAttemptRules.validate(listOf(attempt(), attempt(startedAt = 101L)), emptyMap()))
    }

    @Test fun rejectsExistingAttemptIdentityHijack() {
        assertEquals("Exam attempt ID attempt-1 conflicts with an existing attempt identity",
            BackupExamAttemptRules.validate(listOf(attempt(startedAt = 101L)), mapOf("attempt-1" to 100L)))
    }

    @Test fun historicalSnapshotsDoNotRequireQuestionsToRemainInLibrary() {
        // Referentially self-contained exam history remains valid after a source question is deleted.
        assertNull(BackupExamAttemptRules.validate(listOf(attempt()), emptyMap()))
    }
}
