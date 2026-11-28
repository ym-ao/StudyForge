package com.studyforge.app.data

import org.json.JSONArray

/** Canonical exact-set storage and grading for multi-select questions. */
object MultiSelectRules {
    data class Validation(val options: List<String>, val correctAnswers: Set<String>, val error: String?)

    /** Decode only canonical string arrays. Malformed types, blanks, or duplicate entries fail closed. */
    fun decode(encoded: String): Set<String> = runCatching {
        val array = JSONArray(encoded)
        val values = (0 until array.length()).map { index ->
            val value = array.opt(index) as? String ?: error("Multi-select entries must be strings")
            require(value.isNotBlank()) { "Multi-select entries cannot be blank" }
            value
        }
        if (values.distinct().size != values.size) emptySet() else values.toSet()
    }.getOrDefault(emptySet())

    fun encode(values: Collection<String>): String = JSONArray(values.filter { it.isNotBlank() }.distinct().sorted()).toString()

    fun validate(options: Collection<String>, correctAnswers: Collection<String>): Validation {
        val normalized = options.map { it.trim() }.filter { it.isNotBlank() }
        val correct = correctAnswers.map { it.trim() }.filter { it.isNotBlank() }.toSet()
        val error = when {
            normalized.size < 2 -> "A multi-select question needs at least two options."
            normalized.size != normalized.distinct().size -> "Options must be unique."
            correct.isEmpty() -> "Select at least one correct answer."
            !normalized.containsAll(correct) -> "Every correct answer must match an option exactly."
            else -> null
        }
        return Validation(normalized, correct, error)
    }

    fun isCorrect(encodedCorrect: String, encodedResponse: String): Boolean {
        val expected = decode(encodedCorrect)
        val actual = decode(encodedResponse)
        return expected.isNotEmpty() && actual.isNotEmpty() && actual == expected
    }

    fun hasSelection(encodedResponse: String): Boolean = decode(encodedResponse).isNotEmpty()
}
