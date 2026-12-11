package com.studyforge.app.data

/**
 * Single source of truth for question-type routing and processing ownership.
 * Adding a new format requires registering its canonical type, processor and destination here;
 * importers and queues consume this registry instead of guessing from generic card fields.
 */
object QuestionFormatRegistry {
    enum class Destination { STANDARD_REVIEW, NUMERICAL_PRACTICE }

    data class Definition(
        val type: String,
        val processor: String,
        val destination: Destination,
        val questionPackV1: Boolean = true,
        val examSupported: Boolean = false
    )

    private val definitions = listOf(
        Definition("Flashcard", "flashcard", Destination.STANDARD_REVIEW, examSupported = false),
        Definition("MCQ", "multiple_choice", Destination.STANDARD_REVIEW, examSupported = true),
        Definition("True/False", "true_false", Destination.STANDARD_REVIEW, examSupported = true),
        Definition("Multi-select", "multi_select", Destination.STANDARD_REVIEW, examSupported = true),
        Definition("Cloze", "cloze", Destination.STANDARD_REVIEW),
        Definition("Matching", "matching", Destination.STANDARD_REVIEW, examSupported = true),
        Definition("Ordering", "ordering", Destination.STANDARD_REVIEW, examSupported = true),
        Definition("Multipart", "multipart_parts", Destination.STANDARD_REVIEW, examSupported = true),
        Definition("Derivation", "derivation_steps", Destination.STANDARD_REVIEW),
        Definition("Numerical", "numerical_template_engine", Destination.NUMERICAL_PRACTICE, examSupported = true),
        Definition("Image Occlusion", "image_occlusion_regions", Destination.STANDARD_REVIEW, questionPackV1 = false, examSupported = true)
    )

    private val byType = definitions.associateBy { normalize(it.type) }

    fun resolve(type: String): Definition? = byType[normalize(type)]

    fun canonicalType(type: String): String? = resolve(type)?.type

    /** Compare registered formats canonically while retaining case-insensitive fallback for unknown legacy types. */
    fun matches(type: String, expected: String): Boolean {
        val actualCanonical = canonicalType(type)
        val expectedCanonical = canonicalType(expected)
        return if (actualCanonical != null && expectedCanonical != null) {
            actualCanonical == expectedCanonical
        } else {
            type.trim().equals(expected.trim(), ignoreCase = true)
        }
    }

    /** Canonical dispatch key for registered types; unknown values are trimmed but not rewritten. */
    fun dispatchType(type: String): String = canonicalType(type) ?: type.trim()

    fun isRegistered(type: String): Boolean = resolve(type) != null

    fun questionPackV1Types(): Set<String> = definitions.filter { it.questionPackV1 }.mapTo(linkedSetOf()) { it.type }

    /** Lowercase allow-list passed to SQL so unregistered types cannot fill normal Review queues. */
    fun standardReviewTypes(): List<String> = definitions
        .filter { it.destination == Destination.STANDARD_REVIEW }
        .map { normalize(it.type) }

    fun examSupportedTypes(): List<String> = definitions
        .filter { it.examSupported }
        .map { normalize(it.type) }

    fun allDefinitions(): List<Definition> = definitions.toList()

    private fun normalize(type: String): String = type.trim().lowercase()
}
