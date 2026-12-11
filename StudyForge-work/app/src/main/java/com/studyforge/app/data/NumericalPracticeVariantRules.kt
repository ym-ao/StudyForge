package com.studyforge.app.data

/** Deterministic, attempt-local generation rules for the standalone Numerical Practice queue. */
object NumericalPracticeVariantRules {
    private const val MAX_DISTINCT_ATTEMPTS = 64

    /** Stable across recomposition/process recreation; a new generation counter produces a new seed. */
    fun seedFor(queueSeed: Long, templateId: String, generation: Int): Long {
        require(templateId.isNotBlank())
        require(generation >= 0)
        var hash = -0x340d631b7bdddcdbL
        ("studyforge-numerical-practice|$queueSeed|$templateId|$generation").forEach { char ->
            hash = hash xor char.code.toLong()
            hash *= 0x100000001b3L
        }
        return hash
    }

    /**
     * Produces a reproducible new variant. When a previous variant for this template is supplied,
     * retries deterministic candidate seeds until at least one generated value/answer changes.
     * Fixed-value or over-constrained templates fail with an actionable message instead of silently
     * presenting the same question after the learner taps New values.
     */
    fun generate(
        template: NumericalTemplateEngine.Template,
        queueSeed: Long,
        generation: Int,
        previous: NumericalTemplateEngine.Variant? = null
    ): Result<NumericalTemplateEngine.Variant> = runCatching {
        require(generation >= 0) { "Generation counter cannot be negative." }
        val comparablePrevious = previous?.takeIf {
            it.templateId == template.id && it.templateVersion == template.version
        }
        var lastError: Throwable? = null
        repeat(MAX_DISTINCT_ATTEMPTS) { retry ->
            val candidateSeed = seedFor(queueSeed, template.id, generation + retry)
            val candidate = NumericalTemplateEngine.generate(template, candidateSeed).getOrElse {
                lastError = it
                return@repeat
            }
            if (comparablePrevious == null || candidate.values != comparablePrevious.values || candidate.answer != comparablePrevious.answer) {
                return@runCatching candidate
            }
        }
        if (comparablePrevious == null && lastError != null) throw lastError!!
        throw IllegalStateException(
            "This template could not produce different values. Increase its variable ranges or review its constraints."
        )
    }
}
