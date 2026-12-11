package com.studyforge.app.data

/** Keeps restored saved-session collection filters valid without changing any other preset field. */
object StudySessionCollectionRules {
    /**
     * Collection identity is the stable collection ID, not its display name. A renamed collection
     * therefore remains linked, while a missing collection reference is safely broadened to All.
     */
    fun reconcile(
        presets: List<StudySessionPresetEntity>,
        availableCollectionIds: Set<String>
    ): List<StudySessionPresetEntity> = presets.map { preset ->
        val collectionId = preset.collectionId
        if (collectionId.isBlank() || collectionId in availableCollectionIds) preset
        else preset.copy(collectionId = "")
    }
}
