package com.studyforge.app.data

/** Reconciles preset-to-collection references against the post-merge collection identity set. */
object BackupPresetCollectionRules {
    /**
     * A missing collection must not leave a preset pointing at a dangling foreign identity.
     * Preserve every other field so a stale reference only broadens the filter to All.
     */
    fun reconcileSavedFilters(
        presets: List<SavedFilterPresetEntity>,
        availableCollectionIds: Set<String>
    ): List<SavedFilterPresetEntity> = presets.map { preset ->
        val collectionId = preset.collectionId
        if (collectionId == null || collectionId in availableCollectionIds) preset
        else preset.copy(collectionId = null)
    }

    fun reconcileStudySessions(
        presets: List<StudySessionPresetEntity>,
        availableCollectionIds: Set<String>
    ): List<StudySessionPresetEntity> = StudySessionCollectionRules.reconcile(
        presets, availableCollectionIds
    )
}
