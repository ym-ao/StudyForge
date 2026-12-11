package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

class BackupPresetCollectionRulesTest {
    @Test fun savedFilterKeepsReferenceToIncomingCollection() {
        val preset = SavedFilterPresetEntity(id = "f1", name = "Physics", collectionId = "incoming")
        val result = BackupPresetCollectionRules.reconcileSavedFilters(listOf(preset), setOf("incoming"))
        assertSame(preset, result.single())
        assertEquals("incoming", result.single().collectionId)
    }

    @Test fun savedFilterKeepsReferenceToExistingCollectionDuringMerge() {
        val preset = SavedFilterPresetEntity(id = "f1", name = "Physics", collectionId = "existing")
        val result = BackupPresetCollectionRules.reconcileSavedFilters(listOf(preset), setOf("existing"))
        assertSame(preset, result.single())
        assertEquals("existing", result.single().collectionId)
    }

    @Test fun savedFilterClearsDanglingCollectionWithoutChangingOtherFields() {
        val preset = SavedFilterPresetEntity(
            id = "f1", name = "Physics", query = "wave", collectionId = "deleted",
            subject = "Physics", chapter = "Waves", updatedAt = 42L
        )
        val result = BackupPresetCollectionRules.reconcileSavedFilters(listOf(preset), emptySet()).single()
        assertNotSame(preset, result)
        assertEquals(null, result.collectionId)
        assertEquals(preset.copy(collectionId = null), result)
    }

    @Test fun unscopedSavedFilterRemainsUnscoped() {
        val preset = SavedFilterPresetEntity(id = "f1", name = "All", collectionId = null)
        assertSame(preset, BackupPresetCollectionRules.reconcileSavedFilters(listOf(preset), emptySet()).single())
    }

    @Test fun studySessionKeepsIncomingAndExistingCollectionReferences() {
        val incoming = StudySessionPresetEntity(id = "s1", name = "Incoming", collectionId = "new")
        val existing = StudySessionPresetEntity(id = "s2", name = "Existing", collectionId = "old")
        val result = BackupPresetCollectionRules.reconcileStudySessions(listOf(incoming, existing), setOf("new", "old"))
        assertEquals(listOf("new", "old"), result.map { it.collectionId })
    }

    @Test fun studySessionClearsOnlyDanglingCollectionReference() {
        val preset = StudySessionPresetEntity(
            id = "s1", name = "Due", mode = "Due", subject = "Physics",
            collectionId = "missing", questionLimit = 75, updatedAt = 99L
        )
        val result = BackupPresetCollectionRules.reconcileStudySessions(listOf(preset), emptySet()).single()
        assertEquals(preset.copy(collectionId = ""), result)
    }
}
