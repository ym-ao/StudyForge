package com.studyforge.app.data

/** Shared, deterministic exam response and weighted-score evaluation. */
object ExamQuestionEvaluationRules {
    data class Evaluation(
        val answered: Boolean,
        val earnedPoints: Double,
        val possiblePoints: Double,
        val status: ExamResponseStatusRules.Status
    ) {
        val percentage: Double
            get() = if (possiblePoints <= 0.0) 0.0 else (earnedPoints / possiblePoints * 100.0).coerceIn(0.0, 100.0)
    }

    /** Multipart questions are evaluated from their persisted part IDs; all other formats share the registry grader. */
    fun evaluate(
        type: String,
        correctAnswer: String,
        optionsJson: String,
        response: String,
        parts: List<QuestionPartEntity> = emptyList(),
        partResponses: Map<String, String> = emptyMap(),
        manualPartAwards: Map<String, Double> = emptyMap(),
        numericalCorrect: Boolean? = null
    ): Evaluation {
        if (parts.isNotEmpty()) {
            val score = MultipartExamRules.score(parts, partResponses, manualPartAwards)
            val answered = score.answeredParts > 0
            val status = when {
                !answered -> ExamResponseStatusRules.Status.UNANSWERED
                score.earned >= score.possible && score.possible > 0.0 -> ExamResponseStatusRules.Status.CORRECT
                else -> ExamResponseStatusRules.Status.INCORRECT
            }
            return Evaluation(answered, score.earned, score.possible, status)
        }

        val answered = AdvancedQuestionResponseRules.hasResponse(type, correctAnswer, optionsJson, response)
        val correct = if (QuestionFormatRegistry.matches(type, "Numerical") && numericalCorrect != null) {
            numericalCorrect
        } else {
            AdvancedQuestionResponseRules.isCorrect(type, correctAnswer, optionsJson, response)
        }
        val status = when {
            !answered -> ExamResponseStatusRules.Status.UNANSWERED
            correct -> ExamResponseStatusRules.Status.CORRECT
            else -> ExamResponseStatusRules.Status.INCORRECT
        }
        return Evaluation(answered, if (correct) 1.0 else 0.0, 1.0, status)
    }
}
