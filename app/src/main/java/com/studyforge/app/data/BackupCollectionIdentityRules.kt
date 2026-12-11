package com.studyforge.app.data

/** Validates collection identity before a backup is allowed to mutate the database. */
object BackupCollectionIdentityRules {
    /**
     * Collection IDs are stable identities. Names may be duplicated or changed, but an archive
     * must not define the same ID more than once because that makes links and saved-session
     * references ambiguous. Blank IDs cannot be referenced safely either.
     */
    fun validate(collections: List<CollectionEntity>): String? {
        collections.firstOrNull { it.id.isBlank() }?.let {
            return "Backup contains a collection with a blank ID"
        }
        val duplicateId = collections.groupingBy { it.id }.eachCount()
            .entries.firstOrNull { it.value > 1 }?.key
        if (duplicateId != null) return "Backup contains duplicate collection ID: $duplicateId"
        return null
    }
}
