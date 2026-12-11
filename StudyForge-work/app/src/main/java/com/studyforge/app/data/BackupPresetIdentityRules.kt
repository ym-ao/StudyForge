package com.studyforge.app.data

/** Rejects ambiguous preset identities before a backup merge can overwrite user presets. */
object BackupPresetIdentityRules {
    fun validateSavedFilters(presets: List<SavedFilterPresetEntity>): String? = validateIds(
        presets.map { it.id }, "saved-filter preset"
    )

    fun validateStudySessions(presets: List<StudySessionPresetEntity>): String? = validateIds(
        presets.map { it.id }, "study-session preset"
    )

    private fun validateIds(ids: List<String>, label: String): String? {
        ids.firstOrNull { it.isBlank() }?.let {
            return "Backup contains a $label with a blank ID"
        }
        ids.groupingBy { it }.eachCount().entries.firstOrNull { it.value > 1 }?.key?.let { duplicate ->
            return "Backup contains duplicate $label ID: $duplicate"
        }
        return null
    }
}
