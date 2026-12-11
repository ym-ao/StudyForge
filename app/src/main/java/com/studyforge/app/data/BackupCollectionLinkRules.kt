package com.studyforge.app.data

/** Validates and normalizes collection membership links before backup restore inserts them. */
object BackupCollectionLinkRules {
    /**
     * Links may target records already on this device or records included in the incoming backup.
     * Validation therefore runs inside the import transaction after question/collection upserts.
     */
    fun validate(
        links: List<QuestionCollectionCrossRef>,
        availableQuestionIds: Set<String>,
        availableCollectionIds: Set<String>
    ): String? {
        links.firstOrNull { it.questionId.isBlank() }?.let {
            return "Backup contains a collection link with a blank question ID"
        }
        links.firstOrNull { it.collectionId.isBlank() }?.let {
            return "Backup contains a collection link with a blank collection ID"
        }
        links.firstOrNull { it.questionId !in availableQuestionIds }?.let {
            return "Backup collection link references a missing question: ${it.questionId}"
        }
        links.firstOrNull { it.collectionId !in availableCollectionIds }?.let {
            return "Backup collection link references a missing collection: ${it.collectionId}"
        }
        return null
    }

    /** Remove repeated composite keys while preserving the archive's first-seen order. */
    fun deduplicate(links: List<QuestionCollectionCrossRef>): List<QuestionCollectionCrossRef> =
        links.distinctBy { it.questionId to it.collectionId }
}
