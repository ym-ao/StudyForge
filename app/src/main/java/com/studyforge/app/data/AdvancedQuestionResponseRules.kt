package com.studyforge.app.data

/** Canonical response completeness and all-or-nothing grading for advanced question formats. */
object AdvancedQuestionResponseRules {
    enum class Status { UNANSWERED, CORRECT, INCORRECT }
    /**
     * Resolve through the shared registry before dispatch. Imported/legacy rows can contain
     * harmless casing or surrounding-whitespace differences; grading must not silently fall
     * back to plain string equality for a registered advanced format.
     */
    fun hasResponse(type: String, answerEncoded: String, optionsJson: String, responseEncoded: String): Boolean = when (canonicalType(type)) {
        "Multi-select" -> MultiSelectRules.hasSelection(responseEncoded)
        "Matching" -> MatchingOrderingRules.hasMatchingResponse(responseEncoded, answerEncoded)
        "Ordering" -> {
            val items = decodeStringArray(optionsJson)
            MatchingOrderingRules.hasOrderingResponse(responseEncoded, items)
        }
        "Image Occlusion" -> ImageOcclusionRules.hasAllRegionsAnswered(optionsJson, responseEncoded)
        else -> responseEncoded.isNotBlank()
    }

    fun isCorrect(type: String, answerEncoded: String, optionsJson: String, responseEncoded: String): Boolean = when (canonicalType(type)) {
        "Multi-select" -> MultiSelectRules.isCorrect(answerEncoded, responseEncoded)
        "Matching" -> MatchingOrderingRules.isMatchingCorrect(answerEncoded, responseEncoded)
        "Ordering" -> MatchingOrderingRules.isOrderingCorrect(answerEncoded, responseEncoded)
        "Image Occlusion" -> ImageOcclusionRules.isCorrect(answerEncoded, responseEncoded)
        else -> responseEncoded == answerEncoded
    }

    private fun canonicalType(type: String): String = QuestionFormatRegistry.canonicalType(type) ?: type.trim()

    /**
     * Keep persisted/legacy history status aligned with the live Exam evaluator:
     * a response counts as attempted only when the canonical format completeness
     * rule accepts it. Partial-but-valid responses (for example one Matching pair)
     * remain answered and are graded incorrect; malformed or incomplete payloads
     * that the evaluator does not count as answered remain UNANSWERED.
     */
    fun status(type: String, answerEncoded: String, optionsJson: String, responseEncoded: String): Status = when {
        !hasResponse(type, answerEncoded, optionsJson, responseEncoded) -> Status.UNANSWERED
        isCorrect(type, answerEncoded, optionsJson, responseEncoded) -> Status.CORRECT
        else -> Status.INCORRECT
    }

    private fun decodeStringArray(raw: String): List<String> = runCatching {
        val array = org.json.JSONArray(raw)
        (0 until array.length()).map { array.opt(it) as? String ?: "" }
    }.getOrDefault(emptyList())
}
