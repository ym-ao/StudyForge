package com.studyforge.app.data

/** Rejects question identities that cannot be safely merged with existing device records. */
object BackupQuestionIdentityRules {
    fun validate(questions: List<QuestionEntity>): String? {
        questions.firstOrNull { it.id.isBlank() }?.let {
            return "Backup contains a question with a blank ID"
        }
        val duplicateId = questions.groupingBy { it.id }.eachCount()
            .entries.firstOrNull { it.value > 1 }?.key
        if (duplicateId != null) return "Backup contains duplicate question ID: $duplicateId"
        return null
    }
}
