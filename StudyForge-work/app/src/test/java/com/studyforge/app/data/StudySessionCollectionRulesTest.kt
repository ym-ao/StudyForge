package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class StudySessionCollectionRulesTest {
    @Test
    fun backupRestoreKeepsStableCollectionIdsAcrossRenameAndClearsOnlyMissingReferences() {
        val renamedCollectionSession = StudySessionPresetEntity(
            id = "session-renamed", name = "Renamed collection session", mode = "Forgotten",
            subject = "Physics", chapter = "Waves", topic = "Interference", tag = "revision",
            difficulty = "Hard", exam = "MDCAT", questionType = "Numerical", status = "Verified",
            performance = "Weak", collectionId = "collection-stable-id", questionLimit = 37,
            createdAt = 100L, updatedAt = 200L
        )
        val missingCollectionSession = renamedCollectionSession.copy(
            id = "session-missing", name = "Missing collection session", collectionId = "deleted-id"
        )
        val unrestrictedSession = renamedCollectionSession.copy(
            id = "session-all", name = "All collections", collectionId = ""
        )

        val restored = StudySessionCollectionRules.reconcile(
            listOf(renamedCollectionSession, missingCollectionSession, unrestrictedSession),
            availableCollectionIds = setOf("collection-stable-id")
        )

        assertEquals(renamedCollectionSession, restored[0])
        assertEquals(missingCollectionSession.copy(collectionId = ""), restored[1])
        assertEquals(unrestrictedSession, restored[2])
        // Recovery must not silently rewrite the user's other saved-session criteria.
        assertEquals(missingCollectionSession.copy(collectionId = ""), restored[1])
        assertEquals(37, restored[0].questionLimit)
        assertEquals("Forgotten", restored[0].mode)
        assertEquals("Weak", restored[0].performance)
    }

    @Test
    fun reconciliationIsIdempotentAndDoesNotMatchCollectionNames() {
        val preset = StudySessionPresetEntity(
            id = "session-id", name = "Physics", collectionId = "Physics"
        )
        val once = StudySessionCollectionRules.reconcile(listOf(preset), setOf("physics-id"))
        val twice = StudySessionCollectionRules.reconcile(once, setOf("physics-id"))

        assertEquals(preset.copy(collectionId = ""), once.single())
        assertEquals(once, twice)
    }
}
