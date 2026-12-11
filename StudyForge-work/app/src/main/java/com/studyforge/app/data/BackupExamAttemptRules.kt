package com.studyforge.app.data

/** Protects stable identity when historical exam attempts are merged from a backup. */
object BackupExamAttemptRules {
    /**
     * Exam snapshots are intentionally self-contained historical records: their question IDs
     * may refer to questions subsequently deleted from the library. Therefore this rule checks
     * attempt identity, not live question membership. Re-importing the same attempt ID is valid
     * only when its original start timestamp agrees with the existing record.
     */
    fun validate(
        incoming: List<ExamAttemptEntity>,
        existingStartedAtById: Map<String, Long>
    ): String? {
        incoming.firstOrNull { it.id.isBlank() }?.let {
            return "Backup contains an exam attempt with a blank ID"
        }
        val duplicateId = incoming.groupingBy { it.id }.eachCount().entries.firstOrNull { it.value > 1 }?.key
        if (duplicateId != null) return "Backup contains duplicate exam attempt ID: $duplicateId"
        incoming.firstOrNull { existingStartedAtById[it.id]?.let { startedAt -> startedAt != it.startedAt } == true }?.let {
            return "Exam attempt ID ${it.id} conflicts with an existing attempt identity"
        }
        return null
    }
}
