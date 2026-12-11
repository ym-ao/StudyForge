package com.studyforge.app.data

import org.json.JSONArray

/** Pure validation and ordering rules shared by the structured question editor. */
object QuestionAuthoringRules {
    /** Validate persisted multi-select fields before a backup can replace existing question content. */
    fun validateImportedMultiSelect(question: QuestionEntity): String? {
        if (QuestionFormatRegistry.canonicalType(question.type) != "Multi-select") return null
        val options = runCatching {
            val array = JSONArray(question.optionsJson)
            (0 until array.length()).map { array.optString(it) }
        }.getOrElse { return "Multi-select options are malformed JSON." }
        return MultiSelectRules.validate(options, MultiSelectRules.decode(question.answer)).error
    }

    /** Validate matching/ordering payloads before a backup can replace existing question content. */
    fun validateImportedMatchingOrdering(question: QuestionEntity): String? {
        val canonicalType = QuestionFormatRegistry.canonicalType(question.type)
        if (canonicalType !in setOf("Matching", "Ordering")) return null
        val items = runCatching {
            val array = JSONArray(question.optionsJson)
            (0 until array.length()).map { array.optString(it) }
        }.getOrElse { return "Advanced question options are malformed JSON." }
        return when (canonicalType) {
            "Matching" -> MatchingOrderingRules.validateMatching(items, question.answer)
            "Ordering" -> MatchingOrderingRules.validateOrdering(items, question.answer)
            else -> null
        }
    }

    /** Validate option-backed single-answer formats before imported content replaces a question. */
    fun validateImportedSingleChoice(question: QuestionEntity): String? {
        val type = QuestionFormatRegistry.canonicalType(question.type)
        if (type !in setOf("MCQ", "True/False")) return null
        val options = runCatching {
            val array = JSONArray(question.optionsJson)
            (0 until array.length()).map { array.optString(it) }
        }.getOrElse { return "$type options are malformed JSON." }
        return if (options.size >= 2 && options.distinct().size == options.size && options.contains(question.answer)) null
        else "$type needs at least two unique options and an answer matching one option."
    }

    /** Validate the deletion syntax for imported Cloze questions. */
    fun validateImportedCloze(question: QuestionEntity): String? {
        if (QuestionFormatRegistry.canonicalType(question.type) != "Cloze") return null
        return if (ClozeRules.hasCloze(question.prompt)) null else "Cloze question has no valid deletion."
    }

    /** Validate imported derivation payloads before they can replace existing question content. */
    fun validateImportedImageOcclusion(question: QuestionEntity, blocks: List<QuestionContentBlockEntity>): String? {
        if (QuestionFormatRegistry.canonicalType(question.type) != "Image Occlusion") return null
        val issue = ImageOcclusionRules.validate(question.optionsJson, question.answer)
        if (issue != null) return issue
        val image = blocks.firstOrNull { it.kind.equals("IMAGE", ignoreCase = true) && it.mediaBase64.isNotBlank() }
            ?: return "Image Occlusion question ${question.id} has no embedded diagram image."
        if (MediaImportRules.sanitizeBase64Image(image.mediaBase64) == null) return "Image Occlusion question ${question.id} has an invalid or oversized diagram image."
        if (image.altText.isBlank()) return "Image Occlusion question ${question.id} needs an accessible diagram description."
        return null
    }

    /** Validate the complete Numerical payload before backup/pack content can replace a question. */
    fun validateImportedNumerical(question: QuestionEntity, blocks: List<QuestionContentBlockEntity>): String? {
        val templateBlocks = blocks.filter { NumericalTemplateCodec.isTemplateBlockKind(it.kind) }
        if (QuestionFormatRegistry.canonicalType(question.type) != "Numerical") {
            return if (templateBlocks.isEmpty()) null else "Numerical template blocks can only be attached to Numerical questions."
        }
        val template = NumericalTemplateCodec.fromContentBlocks(question.id, blocks).getOrElse {
            return it.message ?: "Invalid numerical template."
        }
        val sourceText = template.prompt + "\n" + template.explanation
        val placeholderPattern = Regex("\\{([A-Za-z][A-Za-z0-9_]*)\\}")
        val placeholders = placeholderPattern.findAll(sourceText).map { it.groupValues[1] }.toSet()
        val residue = placeholderPattern.replace(sourceText, "")
        val known = template.variables.map { it.name }.toSet()
        if ('{' in residue || '}' in residue) return "Numerical prompt or explanation contains a malformed placeholder."
        if (!placeholders.all { it in known }) return "Numerical prompt or explanation contains an undefined variable."
        return null
    }

    /** A Derivation type must retain at least one structured derivation block in a complete payload. */
    fun validateImportedDerivationQuestion(question: QuestionEntity, blocks: List<QuestionContentBlockEntity>): String? {
        if (QuestionFormatRegistry.canonicalType(question.type) != "Derivation") return null
        return if (blocks.any { it.kind.trim().equals("DERIVATION", ignoreCase = true) }) null
        else "Derivation questions need a DERIVATION content block."
    }

    /** Multipart questions need at least one valid part when their parts snapshot is complete. */
    fun validateImportedMultipart(question: QuestionEntity, parts: List<QuestionPartEntity>): String? {
        if (QuestionFormatRegistry.canonicalType(question.type) != "Multipart") return null
        return if (parts.isNotEmpty()) null else "Multipart questions need at least one part."
    }

    /**
     * Final shared gate for editor-created questions. The editor may provide helpful inline
     * feedback, but persistence must enforce the same complete format/payload relationships
     * used by Question Pack, backup restore and saved-version recovery.
     */
    fun validateForAuthoring(
        question: QuestionEntity,
        blocks: List<QuestionContentBlockEntity>,
        parts: List<QuestionPartEntity>
    ): String? {
        validateImportedSingleChoice(question)?.let { return it }
        validateImportedMultiSelect(question)?.let { return it }
        validateImportedMatchingOrdering(question)?.let { return it }
        validateImportedCloze(question)?.let { return it }
        validateImportedNumerical(question, blocks)?.let { return it }
        validateImportedDerivationQuestion(question, blocks)?.let { return it }
        validateImportedMultipart(question, parts)?.let { return it }
        validateImportedImageOcclusion(question, blocks)?.let { return it }
        validateImportedDerivations(blocks)?.let { return it }
        validateBlocks(blocks)?.let { return it }
        validateParts(parts)?.let { return it }
        return null
    }

    fun validateImportedDerivations(blocks: List<QuestionContentBlockEntity>): String? {
        blocks.forEachIndexed { index, block ->
            if (block.kind.trim().equals("DERIVATION", ignoreCase = true)) {
                if (block.text.length > 20000) return "Derivation block ${index + 1} exceeds the 20,000-character limit."
                val issue = DerivationRules.validateSource(block.text)
                if (issue != null) return "Derivation block ${index + 1}: $issue"
            }
        }
        return null
    }
    fun validateBlocks(blocks: List<QuestionContentBlockEntity>): String? {
        blocks.forEachIndexed { index, block ->
            when (block.kind.trim().uppercase()) {
                "DERIVATION" -> {
                    val issue = DerivationRules.validateSource(block.text)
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
                        NumericalTemplateCodec.isTemplateBlockKind(rawKind) -> NumericalTemplateCodec.CONTENT_BLOCK_KIND
                        else -> rawKind.uppercase().take(24)
                    }
                },
                text = block.text.take(
                    if (NumericalTemplateCodec.isTemplateBlockKind(block.kind))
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
