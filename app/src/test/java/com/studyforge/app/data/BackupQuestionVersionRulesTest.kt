package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupQuestionVersionRulesTest {
    private fun version(
        id: String = "version-1", questionId: String = "question-1",
        number: Int = 1, snapshot: String = "snapshot-a"
    ) = QuestionVersionEntity(id, questionId, number, 100L, snapshot)

    @Test fun acceptsNewAndExactRepeatedVersions() {
        assertNull(BackupQuestionVersionRules.validate(listOf(version()), emptyList()))
        assertNull(BackupQuestionVersionRules.validate(listOf(version()), listOf(version())))
        assertTrue(BackupQuestionVersionRules.isAlreadyPresent(version(), listOf(version())))
    }

    @Test fun rejectsBlankAndDuplicateIncomingIdentities() {
        assertEquals("Backup contains a question version with a blank ID",
            BackupQuestionVersionRules.validate(listOf(version(id = " ")), emptyList()))
        assertEquals("Backup contains duplicate question-version ID: version-1",
            BackupQuestionVersionRules.validate(listOf(version(), version(number = 2)), emptyList()))
    }

    @Test fun rejectsStableIdReassignmentAndHistoricalContentMutation() {
        assertEquals("Question-version ID version-1 conflicts with an existing version identity",
            BackupQuestionVersionRules.validate(listOf(version(questionId = "question-2")), listOf(version())))
        assertEquals("Question-version ID version-1 has conflicting historical content",
            BackupQuestionVersionRules.validate(listOf(version(snapshot = "changed")), listOf(version())))
    }

    @Test fun sameSlotAndSameSnapshotWithDifferentBackupIdIsIdempotent() {
        val imported = version(id = "backup-copy")
        val stored = version(id = "local-copy")
        assertNull(BackupQuestionVersionRules.validate(listOf(imported), listOf(stored)))
        assertTrue(BackupQuestionVersionRules.isAlreadyPresent(imported, listOf(stored)))
    }

    @Test fun sameSlotWithDifferentSnapshotAndDifferentIdsIsPreservedAsNewHistory() {
        // A backup may carry a different stable ID for the same historical slot.
        // The restore path remaps that occupied slot to the next append-only version.
        val imported = version(id = "backup-copy", snapshot = "new-snapshot")
        val stored = version(id = "local-copy", snapshot = "old-snapshot")
        assertNull(BackupQuestionVersionRules.validate(listOf(imported), listOf(stored)))
        assertFalse(BackupQuestionVersionRules.isAlreadyPresent(imported, listOf(stored)))
    }

    @Test fun rejectsBlankQuestionIdsAndNonPositiveVersionNumbers() {
        assertEquals("Question version version-1 has a blank question ID",
            BackupQuestionVersionRules.validate(listOf(version(questionId = " ")), emptyList()))
        assertEquals("Question version version-1 has an invalid version number",
            BackupQuestionVersionRules.validate(listOf(version(number = 0)), emptyList()))
        assertEquals("Question version version-1 has an invalid version number",
            BackupQuestionVersionRules.validate(listOf(version(number = -1)), emptyList()))
    }

    @Test fun rejectsDuplicateQuestionVersionSlotsEvenWhenIdsDiffer() {
        val first = version(id = "version-a", number = 3)
        val second = version(id = "version-b", number = 3, snapshot = "snapshot-b")
        assertEquals(
            "Backup contains duplicate question-version number 3 for question question-1",
            BackupQuestionVersionRules.validate(listOf(first, second), emptyList())
        )
    }

    @Test fun rejectsStableIdReassignmentToAnotherVersionNumber() {
        assertEquals(
            "Question-version ID version-1 conflicts with an existing version identity",
            BackupQuestionVersionRules.validate(
                listOf(version(number = 2)), listOf(version(number = 1))
            )
        )
    }

    @Test fun sameSlotDifferentSnapshotIsNotMistakenForAnExactRepeat() {
        val incoming = version(id = "backup-copy", snapshot = "new-snapshot")
        val existing = version(id = "local-copy", snapshot = "old-snapshot")
        assertFalse(BackupQuestionVersionRules.isAlreadyPresent(incoming, listOf(existing)))
    }

    @Test fun exactRepeatAmongSeveralHistoricalRowsIsStillDetected() {
        val exact = version(id = "local-exact", number = 2, snapshot = "snapshot-exact")
        val history = listOf(
            version(id = "local-old", number = 1, snapshot = "snapshot-old"),
            exact,
            version(id = "local-later", number = 3, snapshot = "snapshot-later")
        )
        val incoming = version(id = "backup-exact", number = 2, snapshot = "snapshot-exact")
        assertTrue(BackupQuestionVersionRules.isAlreadyPresent(incoming, history))
    }

    @Test fun projectedHistoryValidationPreservesStableIdAndSnapshotChecks() {
        val incoming = version()
        val projected = QuestionVersionIdentityRow(
            id = incoming.id, questionId = incoming.questionId,
            versionNumber = incoming.versionNumber, snapshotJson = incoming.snapshotJson
        )
        assertNull(BackupQuestionVersionRules.validateAgainstIdentityRows(listOf(incoming), listOf(projected)))
        assertEquals(
            "Question-version ID version-1 conflicts with an existing version identity",
            BackupQuestionVersionRules.validateAgainstIdentityRows(
                listOf(incoming.copy(questionId = "other-question")), listOf(projected)
            )
        )
        assertEquals(
            "Question-version ID version-1 has conflicting historical content",
            BackupQuestionVersionRules.validateAgainstIdentityRows(
                listOf(incoming.copy(snapshotJson = "changed")), listOf(projected)
            )
        )
    }

    @Test fun projectedHistoryValidationKeepsDuplicateSlotRules() {
        val first = version(id = "incoming-a", number = 2)
        val second = version(id = "incoming-b", number = 2, snapshot = "other")
        assertEquals(
            "Backup contains duplicate question-version number 2 for question question-1",
            BackupQuestionVersionRules.validateAgainstIdentityRows(listOf(first, second), emptyList())
        )
    }

    @Test fun ordersBackupVersionsByQuestionAndHistoricalVersionNotPayloadOrder() {
        val q2Later = version(id = "q2-v2", questionId = "question-2", number = 2)
        val q1Later = version(id = "q1-v3", questionId = "question-1", number = 3)
        val q1Earlier = version(id = "q1-v1", questionId = "question-1", number = 1)
        val q1Middle = version(id = "q1-v2", questionId = "question-1", number = 2)
        val q2Earlier = version(id = "q2-v1", questionId = "question-2", number = 1)

        assertEquals(
            listOf(q1Earlier, q1Middle, q1Later, q2Earlier, q2Later),
            BackupQuestionVersionRules.orderedForRestore(
                listOf(q2Later, q1Later, q1Earlier, q1Middle, q2Earlier)
            )
        )
    }

    @Test fun nextAvailableVersionNumberAppendsAfterHighestExistingVersionIncludingGaps() {
        val history = listOf(
            version(id = "v1", number = 1),
            version(id = "v4", number = 4),
            version(id = "other-v9", questionId = "question-2", number = 9)
        )
        assertEquals(5, BackupQuestionVersionRules.nextAvailableVersionNumber("question-1", history))
        assertEquals(10, BackupQuestionVersionRules.nextAvailableVersionNumber("question-2", history))
        assertEquals(1, BackupQuestionVersionRules.nextAvailableVersionNumber("question-3", history))
    }

    @Test fun successiveRemappedVersionsUseTheGrowingRestoreHistory() {
        val first = version(id = "local-v1", number = 1, snapshot = "local")
        val importedV1 = version(id = "backup-v1", number = 1, snapshot = "backup-one")
        val importedV2 = version(id = "backup-v2", number = 2, snapshot = "backup-two")
        val workingHistory = mutableListOf(first)
        val firstRemap = importedV1.copy(
            id = "remapped-v1",
            versionNumber = BackupQuestionVersionRules.nextAvailableVersionNumber("question-1", workingHistory)
        )
        workingHistory += firstRemap
        val secondRemap = importedV2.copy(
            id = "remapped-v2",
            versionNumber = BackupQuestionVersionRules.nextAvailableVersionNumber("question-1", workingHistory)
        )
        assertEquals(2, firstRemap.versionNumber)
        assertEquals(3, secondRemap.versionNumber)
    }

    @Test fun orderingUsesSavedAtThenStableIdAsDeterministicTieBreakers() {
        val laterSaved = version(id = "z-id", number = 1).copy(savedAt = 200L)
        val earlierSaved = version(id = "b-id", number = 1).copy(savedAt = 100L)
        val sameTimeEarlierId = version(id = "a-id", number = 1).copy(savedAt = 100L)
        assertEquals(
            listOf(sameTimeEarlierId, earlierSaved, laterSaved),
            BackupQuestionVersionRules.orderedForRestore(listOf(laterSaved, earlierSaved, sameTimeEarlierId))
        )
    }

}
