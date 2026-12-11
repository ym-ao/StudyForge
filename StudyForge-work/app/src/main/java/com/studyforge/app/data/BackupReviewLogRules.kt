package com.studyforge.app.data

/** Protects review-history identity and question references during backup restoration. */
object BackupReviewLogRules {
    /**
     * Review logs may belong to incoming questions without collection membership or to
     * questions already on the device. Keep the two trusted identity sources explicit;
     * never treat every referenced ID as available before checking Room.
     */
    fun availableQuestionIds(
        incomingQuestionIds: Set<String>,
        existingQuestionIds: Set<String>
    ): Set<String> = incomingQuestionIds + existingQuestionIds

    /**
     * Review logs reference questions through a Room foreign key. Restore is a merge, so a log
     * may reference either an incoming question or one already on this device. A reused log ID
     * may replace the same logical question's history entry, but must never hijack another
     * question's existing history record.
     */
    fun validate(
        incoming: List<ReviewLogEntity>,
        availableQuestionIds: Set<String>,
        existingQuestionIdByLogId: Map<String, String>
    ): String? {
        incoming.firstOrNull { it.id.isBlank() }?.let {
            return "Backup contains a review log with a blank ID"
        }
        incoming.firstOrNull { it.questionId.isBlank() }?.let {
            return "Review log ${it.id} has a blank question ID"
        }
        val duplicateId = incoming.groupingBy { it.id }.eachCount().entries.firstOrNull { it.value > 1 }?.key
        if (duplicateId != null) return "Backup contains duplicate review log ID: $duplicateId"
        incoming.firstOrNull { it.questionId !in availableQuestionIds }?.let {
            return "Review log ${it.id} references missing question: ${it.questionId}"
        }
        incoming.firstOrNull { existingQuestionIdByLogId[it.id]?.let { existing -> existing != it.questionId } == true }?.let {
            return "Review log ID ${it.id} already belongs to question ${existingQuestionIdByLogId[it.id]}"
        }
        return null
    }
}
