package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupPresetIdentityRulesTest {
    @Test fun acceptsDistinctSavedFilterAndSessionPresetIdentities() {
        assertNull(BackupPresetIdentityRules.validateSavedFilters(listOf(
            SavedFilterPresetEntity(id = "filter-a", name = "Physics"),
            SavedFilterPresetEntity(id = "filter-b", name = "Chemistry")
        )))
        assertNull(BackupPresetIdentityRules.validateStudySessions(listOf(
            StudySessionPresetEntity(id = "session-a", name = "Due"),
            StudySessionPresetEntity(id = "session-b", name = "Weak")
        )))
    }

    @Test fun rejectsBlankSavedFilterIdentity() {
        assertEquals("Backup contains a saved-filter preset with a blank ID",
            BackupPresetIdentityRules.validateSavedFilters(listOf(SavedFilterPresetEntity(id = " ", name = "Bad"))))
    }

    @Test fun rejectsDuplicateSavedFilterIdentityEvenWhenContentDiffers() {
        assertEquals("Backup contains duplicate saved-filter preset ID: same",
            BackupPresetIdentityRules.validateSavedFilters(listOf(
                SavedFilterPresetEntity(id = "same", name = "First"),
                SavedFilterPresetEntity(id = "same", name = "Second")
            )))
    }

    @Test fun rejectsDuplicateStudySessionIdentity() {
        assertEquals("Backup contains duplicate study-session preset ID: same",
            BackupPresetIdentityRules.validateStudySessions(listOf(
                StudySessionPresetEntity(id = "same", name = "First"),
                StudySessionPresetEntity(id = "same", name = "Second")
            )))
    }
}
