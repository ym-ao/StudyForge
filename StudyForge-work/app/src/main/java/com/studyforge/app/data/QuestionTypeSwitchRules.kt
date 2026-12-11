package com.studyforge.app.data

/** Keeps authored answer content readable and avoids carrying encoded grading state across types. */
object QuestionTypeSwitchRules {
    fun multiSelectCorrectOptions(previousType: String, answer: String, optionLines: List<String>): Set<String> {
        val options = optionLines.map(String::trim).filter(String::isNotBlank).toSet()
        if (previousType == "Multi-select") return MultiSelectRules.decode(answer).intersect(options)
        // Only a single-choice/free-text answer that exactly matches an option can be safely
        // carried into Multi-select. Ordering's JSON array is a sequence, not a correct-set.
        return answer.trim().takeIf { it.isNotBlank() && it in options }?.let(::setOf) ?: emptySet()
    }

    fun readableAnswer(previousType: String, answer: String): String = when (previousType) {
        "Multi-select" -> MultiSelectRules.decode(answer).joinToString("; ")
        "Matching" -> MatchingOrderingRules.decodePairs(answer).entries.joinToString("\n") { "${it.key} => ${it.value}" }
        "Ordering" -> MatchingOrderingRules.decodeOrder(answer).joinToString("\n")
        "Image Occlusion" -> ImageOcclusionRules.decodeResponse(answer).entries.joinToString("\n") { "${it.key}: ${it.value}" }
        else -> answer
    }

    fun answerForTypeChange(previousType: String, nextType: String, answer: String, optionLines: List<String>): String {
        if (previousType == nextType) return answer
        if (nextType == "Ordering") return optionLines.map(String::trim).filter(String::isNotBlank).joinToString("\n")
        return readableAnswer(previousType, answer)
    }
}
