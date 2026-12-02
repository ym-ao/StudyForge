package com.studyforge.app.data

/** Reconstructs the same generated variant for a question within a stable study/exam attempt. */
object NumericalTemplateAttemptRules {
    private const val MAX_VALID_VARIANT_ATTEMPTS = 64
    private const val RETRY_SEED_STRIDE = 104729L

    data class ExamAttempt(
        val variant: NumericalTemplateEngine.Variant,
        val multipleChoice: NumericalTemplateEngine.MultipleChoiceVariant?
    )

    fun seedFor(attemptKey: String, questionId: String): Long {
        require(attemptKey.isNotBlank() && questionId.isNotBlank())
        // FNV-1a 64-bit over a namespaced key; deterministic across process/device restarts.
        var hash = -0x340d631b7bdddcdbL
        ("studyforge-numerical-attempt|$attemptKey|$questionId").forEach { char ->
            hash = hash xor char.code.toLong()
            hash *= 0x100000001b3L
        }
        return hash
    }

    fun verifiedTemplate(questionId: String, blocks: List<QuestionContentBlockEntity>): NumericalTemplateEngine.Template? =
        NumericalTemplateCodec.fromContentBlocks(questionId, blocks).getOrNull()
            ?.takeIf { it.authoringStatus == "VERIFIED" }

    /** Drafts, missing templates, malformed payloads and invalid equations are never exam-eligible. */
    fun isExamEligible(questionId: String, blocks: List<QuestionContentBlockEntity>): Boolean {
        val template = verifiedTemplate(questionId, blocks) ?: return false
        return generateExamAttempt(template, "exam-eligibility", questionId).isSuccess
    }

    /**
     * Produces one attempt whose prompt, answer and optional choices share the same seed.
     * Constraint-rejected seeds and MCQ label collisions are retried deterministically. If a
     * numeric variant is valid but no MCQ set can be formed, the attempt remains usable with a
     * numeric-entry response instead of becoming an unusable Exam question.
     */
    fun generateExamAttempt(
        template: NumericalTemplateEngine.Template,
        attemptKey: String,
        questionId: String,
        optionCount: Int = 4
    ): Result<ExamAttempt> {
        val firstSeed = seedFor(attemptKey, questionId)
        var firstValidVariant: NumericalTemplateEngine.Variant? = null
        var lastError: Throwable? = null
        repeat(MAX_VALID_VARIANT_ATTEMPTS) { attempt ->
            val candidateSeed = firstSeed + attempt * RETRY_SEED_STRIDE
            val choices = NumericalTemplateEngine.generateMultipleChoice(template, candidateSeed, optionCount)
            if (choices.isSuccess) {
                val generatedChoices = choices.getOrThrow()
                return Result.success(ExamAttempt(generatedChoices.question, generatedChoices))
            }
            lastError = choices.exceptionOrNull()
            val variant = NumericalTemplateEngine.generate(template, candidateSeed)
            if (variant.isSuccess && firstValidVariant == null) firstValidVariant = variant.getOrThrow()
            else if (variant.isFailure) lastError = variant.exceptionOrNull()
        }
        firstValidVariant?.let { return Result.success(ExamAttempt(it, null)) }
        return Result.failure(lastError ?: IllegalStateException("Could not generate a valid numerical variant."))
    }

    fun generate(template: NumericalTemplateEngine.Template, attemptKey: String, questionId: String): Result<NumericalTemplateEngine.Variant> {
        val firstSeed = seedFor(attemptKey, questionId)
        var lastError: Throwable? = null
        repeat(MAX_VALID_VARIANT_ATTEMPTS) { attempt ->
            val candidate = NumericalTemplateEngine.generate(template, firstSeed + attempt * RETRY_SEED_STRIDE)
            if (candidate.isSuccess) return candidate
            lastError = candidate.exceptionOrNull()
        }
        return Result.failure(lastError ?: IllegalStateException("Could not generate a valid numerical variant."))
    }

    fun isCorrect(
        template: NumericalTemplateEngine.Template,
        attemptKey: String,
        questionId: String,
        response: String,
        responseUnit: String = ""
    ): Boolean = generate(template, attemptKey, questionId).getOrNull()?.let {
        NumericalTemplateEngine.isCorrect(template, it, response, responseUnit)
    } ?: false
}
