package com.studyforge.app.data

import org.json.JSONArray

/** Pure validation and ordering rules shared by the structured question editor. */
object QuestionAuthoringRules {
    /** Validate persisted multi-select fields before a backup can replace existing question content. */
    fun validateImportedMultiSelect(question: QuestionEntity): String? {
        if (!question.type.equals("Multi-select", ignoreCase = true)) return null
        val options = runCatching {
            val array = JSONArray(question.optionsJson)
            (0 until array.length()).map { array.optString(it) }
        }.getOrElse { return "Multi-select options are malformed JSON." }
        return MultiSelectRules.validate(options, MultiSelectRules.decode(question.answer)).error
    }

    /** Validate matching/ordering payloads before a backup can replace existing question content. */
    fun validateImportedMatchingOrdering(question: QuestionEntity): String? {
        val items = runCatching {
            val array = JSONArray(question.optionsJson)
            (0 until array.length()).map { array.optString(it) }
        }.getOrElse { return if (question.type in setOf("Matching", "Ordering")) "Advanced question options are malformed JSON." else null }
        return when (question.type) {
            "Matching" -> MatchingOrderingRules.validateMatching(items, question.answer)
            "Ordering" -> MatchingOrderingRules.validateOrdering(items, question.answer)
            else -> null
        }
    }

    /** Validate imported derivation payloads before they can replace existing question content. */
    fun validateImportedImageOcclusion(question: QuestionEntity, blocks: List<QuestionContentBlockEntity>): String? {
        if (question.type != "Image Occlusion") return null
        val issue = ImageOcclusionRules.validate(question.optionsJson, question.answer)
        if (issue != null) return issue
        val image = blocks.firstOrNull { it.kind.equals("IMAGE", ignoreCase = true) && it.mediaBase64.isNotBlank() }
            ?: return "Image Occlusion question ${question.id} has no embedded diagram image."
        if (MediaImportRules.sanitizeBase64Image(image.mediaBase64) == null) return "Image Occlusion question ${question.id} has an invalid or oversized diagram image."
        if (image.altText.isBlank()) return "Image Occlusion question ${question.id} needs an accessible diagram description."
        return null
    }

    fun validateImportedDerivations(blocks: List<QuestionContentBlockEntity>): String? {
        blocks.forEachIndexed { index, block ->
            if (block.kind.equals("DERIVATION", ignoreCase = true)) {
                if (block.text.length > 20000) return "Derivation block ${index + 1} exceeds the 20,000-character limit."
                val issue = DerivationRules.validate(DerivationRules.parse(block.text))
                if (issue != null) return "Derivation block ${index + 1}: $issue"
            }
        }
        return null
    }
    fun validateBlocks(blocks: List<QuestionContentBlockEntity>): String? {
        blocks.forEachIndexed { index, block ->
            when (block.kind.uppercase()) {
                "DERIVATION" -> {
                    val issue = DerivationRules.validate(DerivationRules.parse(block.text))
                    if (issue != null) return "Derivation block ${index + 1}: $issue"
                }
                "TABLE" -> ContentBlockParsing.validateTable(block.text)?.let {
                    return "Table block ${index + 1}: $it"
                }
                "GRAPH" -> ContentBlockParsing.validateGraph(block.text)?.let {
                    return "Graph block ${index + 1}: $it"
                }
                "IMAGE" -> if (block.mediaBase64.isNotBlank() && MediaImportRules.sanitizeBase64Image(block.mediaBase64) == null) return "Image block ${index + 1} is invalid or exceeds the image-size limit."

            }
        }
        return null
    }

    fun validateParts(parts: List<QuestionPartEntity>): String? {
        parts.forEachIndexed { index, part ->
            if (part.prompt.isBlank()) return "Part ${index + 1} needs a prompt."
            if (part.answer.isBlank()) return "Part ${index + 1} needs an answer."
            if (!part.points.isFinite() || part.points <= 0.0 || part.points > 10000.0) {
                return "Part ${index + 1} must have points greater than 0 and no more than 10000."
            }
            if (!part.absoluteTolerance.isFinite() || part.absoluteTolerance < 0.0 ||
                !part.relativeTolerance.isFinite() || part.relativeTolerance !in 0.0..1.0) {
                return "Part ${index + 1} has an invalid numeric tolerance."
            }
        }
        return null
    }

    fun normalizeBlocks(questionId: String, blocks: List<QuestionContentBlockEntity>): List<QuestionContentBlockEntity> =
        blocks.mapIndexed { index, block ->
            block.copy(
                questionId = questionId,
                position = index,
                kind = block.kind.trim().let { rawKind ->
                    when {
                        rawKind.isBlank() -> "TEXT"
                        rawKind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true) -> NumericalTemplateCodec.CONTENT_BLOCK_KIND
                        else -> rawKind.uppercase().take(24)
                    }
                },
                text = block.text.take(
                    if (block.kind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true))
                        NumericalTemplateCodec.MAX_PAYLOAD_CHARS else 20000
                ),
                altText = block.altText.take(500),
                mediaBase64 = block.mediaBase64.take(2_800_000)
            )
        }

    fun normalizeParts(questionId: String, parts: List<QuestionPartEntity>): List<QuestionPartEntity> =
        parts.mapIndexed { index, part ->
            part.copy(
                questionId = questionId,
                position = index,
                prompt = part.prompt.trim().take(10000),
                answer = part.answer.trim().take(10000),
                explanation = part.explanation.take(10000),
                points = part.points.coerceIn(0.01, 10000.0)
            )
        }
}
