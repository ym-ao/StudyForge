package com.studyforge.app.data

/** Canonical response completeness and all-or-nothing grading for advanced question formats. */
object AdvancedQuestionResponseRules {
    enum class Status { UNANSWERED, CORRECT, INCORRECT }
    fun hasResponse(type: String, answerEncoded: String, optionsJson: String, responseEncoded: String): Boolean = when (type) {
        "Multi-select" -> MultiSelectRules.hasSelection(responseEncoded)
        "Matching" -> MatchingOrderingRules.hasMatchingResponse(responseEncoded, answerEncoded)
        "Ordering" -> {
            val items = decodeStringArray(optionsJson)
            MatchingOrderingRules.hasOrderingResponse(responseEncoded, items)
        }
        "Image Occlusion" -> ImageOcclusionRules.hasCompleteResponse(optionsJson, responseEncoded)
        else -> responseEncoded.isNotBlank()
    }

    fun isCorrect(type: String, answerEncoded: String, optionsJson: String, responseEncoded: String): Boolean = when (type) {
        "Multi-select" -> MultiSelectRules.isCorrect(answerEncoded, responseEncoded)
        "Matching" -> MatchingOrderingRules.isMatchingCorrect(answerEncoded, responseEncoded)
        "Ordering" -> MatchingOrderingRules.isOrderingCorrect(answerEncoded, responseEncoded)
        "Image Occlusion" -> ImageOcclusionRules.isCorrect(answerEncoded, responseEncoded)
        else -> responseEncoded == answerEncoded
    }

    /** Empty means untouched; every non-empty invalid or partial response is incorrect. */
    fun status(type: String, answerEncoded: String, optionsJson: String, responseEncoded: String): Status = when {
        responseEncoded.isBlank() -> Status.UNANSWERED
        isCorrect(type, answerEncoded, optionsJson, responseEncoded) -> Status.CORRECT
        else -> Status.INCORRECT
    }

    private fun decodeStringArray(raw: String): List<String> = runCatching {
        val array = org.json.JSONArray(raw)
        (0 until array.length()).map { array.opt(it) as? String ?: "" }
    }.getOrDefault(emptyList())
}
