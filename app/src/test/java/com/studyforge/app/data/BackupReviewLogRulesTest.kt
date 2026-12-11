package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupReviewLogRulesTest {
    private val questions = setOf("incoming-question", "existing-question")
    private fun log(id: String = "log-1", questionId: String = "incoming-question") =
        ReviewLogEntity(id, questionId, 100L, "Good")

    @Test fun acceptsIncomingAndExistingQuestionReferences() {
        assertNull(BackupReviewLogRules.validate(
            listOf(log(), log("log-2", "existing-question")), questions, emptyMap()
        ))
    }

    @Test fun availableQuestionProjectionIncludesOnlyIncomingAndExistingIdentities() {
        assertEquals(
            setOf("incoming-question", "existing-question"),
            BackupReviewLogRules.availableQuestionIds(
                setOf("incoming-question"),
                setOf("existing-question")
            )
        )
        assertEquals(
            emptySet<String>(),
            BackupReviewLogRules.availableQuestionIds(emptySet(), emptySet())
        )
    }

    @Test fun acceptsIncomingQuestionWithoutCollectionMembership() {
        // Restore preflight builds this set from review-log question references plus Room;
        // collection membership is deliberately irrelevant to review history ownership.
        val availableReviewQuestions = setOf("incoming-question-without-collection")
        assertNull(BackupReviewLogRules.validate(
            listOf(log(questionId = "incoming-question-without-collection")),
            availableReviewQuestions,
            emptyMap()
        ))
    }

    @Test fun rejectsBlankLogAndQuestionIds() {
        assertEquals("Backup contains a review log with a blank ID", BackupReviewLogRules.validate(
            listOf(log(id = " ")), questions, emptyMap()
        ))
        assertEquals("Review log log-1 has a blank question ID", BackupReviewLogRules.validate(
            listOf(log(questionId = " ")), questions, emptyMap()
        ))
    }

    @Test fun rejectsDuplicateIncomingLogIds() {
        assertEquals("Backup contains duplicate review log ID: log-1", BackupReviewLogRules.validate(
            listOf(log(), log(questionId = "existing-question")), questions, emptyMap()
        ))
    }

    @Test fun rejectsReferencesToMissingQuestions() {
        assertEquals("Review log log-1 references missing question: missing", BackupReviewLogRules.validate(
            listOf(log(questionId = "missing")), questions, emptyMap()
        ))
    }

    @Test fun allowsIdempotentReplacementForSameQuestionButRejectsIdentityHijack() {
        assertNull(BackupReviewLogRules.validate(listOf(log()), questions, mapOf("log-1" to "incoming-question")))
        assertEquals("Review log ID log-1 already belongs to question existing-question",
            BackupReviewLogRules.validate(listOf(log()), questions, mapOf("log-1" to "existing-question")))
    }
}
