package com.studyforge.app.data

/** Protects stable identity and makes question-version backup imports idempotent. */
object BackupQuestionVersionRules {
    fun validate(
        incoming: List<QuestionVersionEntity>,
        existing: List<QuestionVersionEntity>
    ): String? {
        fun <T> duplicate(values: List<T>): T? = values.groupingBy { it }.eachCount()
            .entries.firstOrNull { it.value > 1 }?.key

        incoming.firstOrNull { it.id.isBlank() }?.let {
            return "Backup contains a question version with a blank ID"
        }
        incoming.firstOrNull { it.questionId.isBlank() }?.let {
            return "Question version ${it.id} has a blank question ID"
        }
        incoming.firstOrNull { it.versionNumber < 1 }?.let {
            return "Question version ${it.id} has an invalid version number"
        }
        duplicate(incoming.map { it.id })?.let {
            return "Backup contains duplicate question-version ID: $it"
        }
        duplicate(incoming.map { it.questionId to it.versionNumber })?.let {
            return "Backup contains duplicate question-version number ${it.second} for question ${it.first}"
        }

        val existingById = existing.associateBy { it.id }
        incoming.forEach { version ->
            val current = existingById[version.id] ?: return@forEach
            if (current.questionId != version.questionId || current.versionNumber != version.versionNumber) {
                return "Question-version ID ${version.id} conflicts with an existing version identity"
            }
            if (current.snapshotJson != version.snapshotJson) {
                return "Question-version ID ${version.id} has conflicting historical content"
            }
        }
        return null
    }

    /** Validate incoming history against a bounded identity/content projection from Room. */
    fun validateAgainstIdentityRows(
        incoming: List<QuestionVersionEntity>,
        existing: List<QuestionVersionIdentityRow>
    ): String? {
        fun <T> duplicate(values: List<T>): T? = values.groupingBy { it }.eachCount()
            .entries.firstOrNull { it.value > 1 }?.key

        incoming.firstOrNull { it.id.isBlank() }?.let {
            return "Backup contains a question version with a blank ID"
        }
        incoming.firstOrNull { it.questionId.isBlank() }?.let {
            return "Question version ${it.id} has a blank question ID"
        }
        incoming.firstOrNull { it.versionNumber < 1 }?.let {
            return "Question version ${it.id} has an invalid version number"
        }
        duplicate(incoming.map { it.id })?.let {
            return "Backup contains duplicate question-version ID: $it"
        }
        duplicate(incoming.map { it.questionId to it.versionNumber })?.let {
            return "Backup contains duplicate question-version number ${it.second} for question ${it.first}"
        }

        val existingById = existing.associateBy { it.id }
        incoming.forEach { version ->
            val current = existingById[version.id] ?: return@forEach
            if (current.questionId != version.questionId || current.versionNumber != version.versionNumber) {
                return "Question-version ID ${version.id} conflicts with an existing version identity"
            }
            if (current.snapshotJson != version.snapshotJson) {
                return "Question-version ID ${version.id} has conflicting historical content"
            }
        }
        return null
    }

    /**
     * Sort backup history before applying it so payload serialization order cannot
     * change how conflicting version slots are remapped during restore.
     */
    fun orderedForRestore(incoming: List<QuestionVersionEntity>): List<QuestionVersionEntity> =
        incoming.sortedWith(
            compareBy<QuestionVersionEntity> { it.questionId }
                .thenBy { it.versionNumber }
                .thenBy { it.savedAt }
                .thenBy { it.id }
        )

    /** Returns the next append-only version number for a question from the current history. */
    fun nextAvailableVersionNumber(questionId: String, history: List<QuestionVersionEntity>): Int =
        (history.asSequence().filter { it.questionId == questionId }.maxOfOrNull { it.versionNumber } ?: 0) + 1

    /** Exact stable-ID or same-slot/same-snapshot matches are already restored. */
    fun isAlreadyPresent(incoming: QuestionVersionEntity, existing: List<QuestionVersionEntity>): Boolean =
        existing.any { current ->
            (current.id == incoming.id && current.questionId == incoming.questionId &&
                current.versionNumber == incoming.versionNumber && current.snapshotJson == incoming.snapshotJson) ||
                (current.questionId == incoming.questionId && current.versionNumber == incoming.versionNumber &&
                    current.snapshotJson == incoming.snapshotJson)
        }
}
