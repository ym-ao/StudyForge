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
            title = decodeField(parts[0]).trim(),
            equation = decodeField(parts[1]).trim(),
            explanation = decodeField(parts.getOrNull(2).orEmpty()).trim(),
            acceptedAnswers = parts.getOrNull(3).orEmpty().split(';').map(::decodeField).map(String::trim).filter(String::isNotBlank),
            hint = decodeField(parts.getOrNull(4).orEmpty()).trim()
        )
    }.toList()

    /** Reject partially malformed blocks instead of silently dropping individual lines. */
    fun validateSource(source: String): String? {
        val lines = source.lineSequence().toList()
        val malformed = lines.indexOfFirst { it.isNotBlank() && it.split('|', limit = 5).size < 2 }
        return if (malformed >= 0) "Derivation line ${malformed + 1} must contain a title and equation separated by |." else {
            validate(parse(source))
        }
    }

    /** Serialize structured editor steps into the stable legacy-compatible line format. */
    fun serialize(steps: List<Step>): String = steps.joinToString("\n") { step ->
        listOf(
            step.title,
            step.equation,
            step.explanation,
            step.acceptedAnswers.joinToString(";"),
            step.hint
        ).joinToString(" | ", transform = ::encodeField)
    }

    /** The broken-bar escape keeps the legacy five-column delimiter format readable. */
    private fun encodeField(value: String): String = value
        .replace("\n", " ")
        .replace("¦", "¦¦")
        .replace("|", "¦")

    private fun decodeField(value: String): String = buildString(value.length) {
        var index = 0
        while (index < value.length) {
            val char = value[index]
            if (char == '¦') {
                if (index + 1 < value.length && value[index + 1] == '¦') {
                    append('¦')
                    index += 2
                } else {
                    append('|')
                    index++
                }
            } else {
                append(char)
                index++
            }
        }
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
