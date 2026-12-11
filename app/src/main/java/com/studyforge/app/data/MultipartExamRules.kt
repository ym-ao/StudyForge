package com.studyforge.app.data

/** Deterministic multipart grading with text alternatives, numeric tolerances and explicit examiner overrides. */
object MultipartExamRules {
    enum class PartStatus { UNANSWERED, CORRECT, INCORRECT, MANUALLY_AWARDED }

    data class PartResult(
        val partId: String,
        val status: PartStatus,
        val answered: Boolean,
        val automaticallyCorrect: Boolean,
        val automaticPoints: Double,
        val awardedPoints: Double,
        val possiblePoints: Double
    )

    data class Score(
        val earned: Double,
        val possible: Double,
        val answeredParts: Int,
        val correctParts: Int,
        val manualMarkedParts: Int = 0,
        val unansweredParts: Int = 0,
        val incorrectParts: Int = 0
    ) {
        val percentage: Double get() = if (possible <= 0.0) 0.0 else earned * 100.0 / possible
    }

    fun normalizeAnswer(value: String): String = value.trim().replace(Regex("\\s+"), " ").lowercase()

    fun isCorrect(part: QuestionPartEntity, response: String): Boolean {
        if (response.isBlank()) return false
        val accepted = (listOf(part.answer) + part.acceptedAnswers.split("\n", "||").map(String::trim))
            .filter(String::isNotBlank)
        if (accepted.any { normalizeAnswer(it) == normalizeAnswer(response) }) return true
        val expected = part.answer.trim().toDoubleOrNull() ?: return false
        val actual = response.trim().replace(",", "").toDoubleOrNull() ?: return false
        if (!expected.isFinite() || !actual.isFinite()) return false
        val absTol = part.absoluteTolerance.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        val relTol = part.relativeTolerance.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        val allowed = maxOf(absTol, kotlin.math.abs(expected) * relTol)
        return kotlin.math.abs(actual - expected) <= allowed
    }

    /** Returns an examiner-awarded score bounded to the part's configured positive points. */
    fun earnedPoints(part: QuestionPartEntity, response: String, manualAward: Double? = null): Double {
        val maximum = part.points.takeIf { it.isFinite() && it > 0.0 } ?: return 0.0
        if (manualAward != null && manualAward.isFinite()) return manualAward.coerceIn(0.0, maximum)
        return if (isCorrect(part, response)) maximum else 0.0
    }

    fun result(part: QuestionPartEntity, response: String, manualAward: Double? = null): PartResult {
        val maximum = part.points.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
        val autoCorrect = isCorrect(part, response)
        val autoPoints = if (autoCorrect) maximum else 0.0
        val validManual = manualAward?.takeIf { it.isFinite() }
        val answered = response.isNotBlank() || validManual != null
        val status = when {
            validManual != null -> PartStatus.MANUALLY_AWARDED
            !answered -> PartStatus.UNANSWERED
            autoCorrect -> PartStatus.CORRECT
            else -> PartStatus.INCORRECT
        }
        return PartResult(
            partId = part.id,
            status = status,
            answered = answered,
            automaticallyCorrect = autoCorrect,
            automaticPoints = autoPoints,
            awardedPoints = if (maximum <= 0.0) 0.0 else (validManual ?: autoPoints).coerceIn(0.0, maximum),
            possiblePoints = maximum
        )
    }

    fun score(parts: List<QuestionPartEntity>, answers: Map<String, String>, manualAwards: Map<String, Double> = emptyMap()): Score {
        val results = parts.filter { it.points.isFinite() && it.points > 0.0 }.map { part ->
            result(part, answers[part.id].orEmpty(), manualAwards[part.id])
        }
        return Score(
            earned = results.sumOf { it.awardedPoints },
            possible = results.sumOf { it.possiblePoints },
            answeredParts = results.count { it.answered },
            correctParts = results.count { it.automaticallyCorrect },
            manualMarkedParts = results.count { it.status == PartStatus.MANUALLY_AWARDED },
            unansweredParts = results.count { it.status == PartStatus.UNANSWERED },
            incorrectParts = results.count { it.status == PartStatus.INCORRECT }
        )
    }
}
