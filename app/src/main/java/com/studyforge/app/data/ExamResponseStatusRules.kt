package com.studyforge.app.data

/** Backward-compatible entry point for saved exam-history status interpretation. */
object ExamResponseStatusRules {
    enum class Status { UNANSWERED, CORRECT, INCORRECT }

    fun status(type: String, correctEncoded: String, optionsJson: String, responseEncoded: String): Status =
        when (AdvancedQuestionResponseRules.status(type, correctEncoded, optionsJson, responseEncoded)) {
            AdvancedQuestionResponseRules.Status.UNANSWERED -> Status.UNANSWERED
            AdvancedQuestionResponseRules.Status.CORRECT -> Status.CORRECT
            AdvancedQuestionResponseRules.Status.INCORRECT -> Status.INCORRECT
        }
}
