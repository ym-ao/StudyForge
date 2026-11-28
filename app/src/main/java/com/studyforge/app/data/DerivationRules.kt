package com.studyforge.app.data

/** A derivation uses one step per line: title|equation|explanation|accepted alternative;another alternative|hint. */
object DerivationRules {
    data class Step(
        val title: String,
        val equation: String,
        val explanation: String,
        val acceptedAnswers: List<String> = emptyList(),
        val hint: String = ""
    )

    fun parse(source: String): List<Step> = source.lineSequence().mapNotNull { line ->
        if (line.isBlank()) return@mapNotNull null
        val parts = line.split('|', limit = 5)
        if (parts.size < 2) return@mapNotNull null
        Step(
            title = parts[0].trim(),
            equation = parts[1].trim(),
            explanation = parts.getOrNull(2).orEmpty().trim(),
            acceptedAnswers = parts.getOrNull(3).orEmpty().split(';').map(String::trim).filter(String::isNotBlank),
            hint = parts.getOrNull(4).orEmpty().trim()
        )
    }.toList()

    /** Serialize structured editor steps into the stable legacy-compatible line format. */
    fun serialize(steps: List<Step>): String = steps.joinToString("\n") { step ->
        listOf(
            step.title,
            step.equation,
            step.explanation,
            step.acceptedAnswers.joinToString(";"),
            step.hint
        ).joinToString(" | ") { it.replace("\n", " ").replace("|", "¦") }
    }

    fun validate(steps: List<Step>): String? = when {
        steps.isEmpty() -> "Add at least one derivation step."
        steps.size > 40 -> "A derivation can contain at most 40 steps."
        steps.any { it.equation.isBlank() } -> "Every derivation step needs an equation."
        steps.any { it.title.length > 120 || it.equation.length > 2000 || it.explanation.length > 2000 || it.hint.length > 1000 || it.acceptedAnswers.any { answer -> answer.length > 2000 } } -> "A derivation step is too long."
        steps.any { it.acceptedAnswers.size > 12 } -> "A derivation step can have at most 12 accepted alternatives."
        else -> null
    }

    /** Conservative textual equivalence only; this is not symbolic algebra. */
    fun normalizeAnswer(value: String): String = value.trim()
        .replace("\\left", "").replace("\\right", "")
        .replace("\\displaystyle", "").replace("\\,", "")
        .replace("\\;", "").replace("\\!", "")
        .replace("×", "\\times").replace("÷", "\\div")
        .filterNot(Char::isWhitespace)

    fun isAccepted(step: Step, response: String): Boolean {
        val normalized = normalizeAnswer(response)
        if (normalized.isBlank()) return false
        return (listOf(step.equation) + step.acceptedAnswers).any { normalizeAnswer(it) == normalized }
    }
}
