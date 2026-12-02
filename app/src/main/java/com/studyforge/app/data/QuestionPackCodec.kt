package com.studyforge.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Question-only interchange. Deliberately unrelated to BackupCodec and its schema.
 * Import planning is pure; callers persist the resulting entities inside one Room transaction.
 */
object QuestionPackCodec {
    const val FORMAT = "studyforge-question-pack"
    const val FORMAT_VERSION = 1
    const val MAX_PACK_CHARS = 8_000_000
    const val MAX_QUESTIONS = 2_000
    private const val MAX_BLOCKS = 64
    private const val MAX_PARTS = 64
    private const val MAX_TEXT = 20_000
    private val supportedBlockKinds = setOf(
        "TEXT", "HEADING", "LIST", "HINT", "LATEX", "IMAGE", "TABLE", "GRAPH",
        "DERIVATION", "NUMERICAL_TEMPLATE", "IMAGE_OCCLUSION"
    )

    /** Question Pack accepts only formats with a registered importer contract. */
    val supportedTypes = QuestionFormatRegistry.questionPackV1Types()

    data class Item(
        val question: QuestionEntity,
        val blocks: List<QuestionContentBlockEntity>,
        val parts: List<QuestionPartEntity>
    )

    data class Issue(val index: Int, val questionId: String?, val message: String)
    data class Preview(
        val total: Int,
        val valid: List<Item>,
        val duplicates: List<String>,
        val issues: List<Issue>,
        val unsupported: List<String>,
        val unsupportedContent: List<String> = emptyList()
    ) {
        val invalidCount get() = issues.size
        val canImport get() = valid.isNotEmpty()
    }

    fun encode(items: List<Item>): String {
        require(items.size <= MAX_QUESTIONS) { "A Question Pack may contain at most $MAX_QUESTIONS questions." }
        items.forEach { item ->
            require(QuestionFormatRegistry.canonicalType(item.question.type)?.let { it in supportedTypes } == true) {
                "Question Pack v1 does not support question type '${item.question.type}'."
            }
        }
        val root = JSONObject()
            .put("format", FORMAT)
            .put("formatVersion", FORMAT_VERSION)
            .put("generator", "StudyForge")
            .put("questions", JSONArray().apply {
                items.forEach { item ->
                    val q = item.question
                    put(JSONObject()
                        .put("id", q.id).put("prompt", q.prompt).put("answer", q.answer)
                        .put("explanation", q.explanation).put("subject", q.subject)
                        .put("chapter", q.chapter).put("topic", q.topic).put("type", q.type)
                        .put("optionsJson", q.optionsJson).put("latex", q.latex)
                        .put("tagsCsv", q.tagsCsv).put("difficulty", q.difficulty).put("exam", q.exam)
                        .put("sourceTitle", q.sourceTitle).put("sourceDetail", q.sourceDetail)
                        .put("contentBlocks", JSONArray().apply {
                            item.blocks.forEach { b ->
                                put(JSONObject().put("id", b.id).put("position", b.position).put("kind", b.kind)
                                    .put("text", b.text).put("mediaBase64", b.mediaBase64)
                                    .put("mediaMimeType", b.mediaMimeType).put("altText", b.altText))
                            }
                        })
                        .put("parts", JSONArray().apply {
                            item.parts.forEach { p ->
                                put(JSONObject().put("id", p.id).put("position", p.position)
                                    .put("prompt", p.prompt).put("answer", p.answer)
                                    .put("explanation", p.explanation).put("points", p.points)
                                    .put("optionsJson", p.optionsJson)
                                    .put("absoluteTolerance", p.absoluteTolerance)
                                    .put("relativeTolerance", p.relativeTolerance)
                                    .put("acceptedAnswers", p.acceptedAnswers))
                            }
                        })
                    )
                }
            })
        return root.toString().also { require(it.length <= MAX_PACK_CHARS) { "Question Pack is too large." } }
    }

    /** Validates and creates a non-mutating preview. Existing IDs and repeated pack IDs are skipped. */
    fun preview(payload: String, existingIds: Set<String>): Preview {
        require(payload.length in 2..MAX_PACK_CHARS) { "Question Pack size is invalid." }
        val root = JSONObject(payload)
        require(root.optString("format") == FORMAT) {
            "This is not a StudyForge Question Pack. Full backup JSON cannot be imported here."
        }
        require(root.optInt("formatVersion", -1) == FORMAT_VERSION) { "Unsupported Question Pack version." }
        val array = root.optJSONArray("questions") ?: error("Question Pack has no questions array.")
        require(array.length() in 0..MAX_QUESTIONS) { "Question count is outside the supported limit." }
        val valid = mutableListOf<Item>()
        val duplicates = mutableListOf<String>()
        val issues = mutableListOf<Issue>()
        val unsupported = mutableListOf<String>()
        val unsupportedContent = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        for (index in 0 until array.length()) {
            val obj = array.optJSONObject(index)
            if (obj == null) {
                issues += Issue(index + 1, null, "Question entry must be an object.")
                continue
            }
            val id = obj.optString("id").trim()
            if (id.isBlank()) {
                issues += Issue(index + 1, null, "Question ID is required.")
                continue
            }
            if (id.length > 128) {
                issues += Issue(index + 1, id.take(128), "Question ID exceeds the 128-character limit.")
                continue
            }
            if (id in existingIds || !seen.add(id)) {
                duplicates += id
                continue
            }
            try {
                val rawType = obj.getString("type").trim()
                if (rawType.equals("Image Occlusion", true)) {
                    unsupported += id
                    continue
                }
                val canonicalType = QuestionFormatRegistry.canonicalType(rawType)
                require(canonicalType != null && canonicalType in supportedTypes) { "Unsupported or unregistered question type '$rawType'." }
                val type = canonicalType
                val prompt = bounded(obj.getString("prompt"), "prompt", MAX_TEXT)
                val answer = bounded(obj.getString("answer"), "answer", MAX_TEXT)
                require(prompt.isNotBlank() && answer.isNotBlank()) { "Prompt and answer are required." }
                val question = QuestionEntity(
                    id = id, prompt = prompt, answer = answer,
                    explanation = bounded(obj.optString("explanation"), "explanation", MAX_TEXT),
                    subject = bounded(obj.optString("subject"), "subject", 256),
                    chapter = bounded(obj.optString("chapter"), "chapter", 256),
                    topic = bounded(obj.optString("topic"), "topic", 256),
                    type = type, optionsJson = bounded(obj.optString("optionsJson", "[]"), "optionsJson", MAX_TEXT),
                    latex = bounded(obj.optString("latex"), "latex", MAX_TEXT),
                    tagsCsv = bounded(obj.optString("tagsCsv"), "tagsCsv", 2_000),
                    status = "Draft", difficulty = bounded(obj.optString("difficulty", "Unrated"), "difficulty", 64),
                    exam = bounded(obj.optString("exam"), "exam", 256),
                    sourceTitle = bounded(obj.optString("sourceTitle"), "sourceTitle", 256),
                    sourceDetail = bounded(obj.optString("sourceDetail"), "sourceDetail", 1_000)
                )
                when (type) {
                    "Multi-select" -> QuestionAuthoringRules.validateImportedMultiSelect(question)?.let { error(it) }
                    "Matching", "Ordering" -> QuestionAuthoringRules.validateImportedMatchingOrdering(question)?.let { error(it) }
                    "Cloze" -> require(ClozeRules.hasCloze(question.prompt)) { "Cloze question has no valid deletion." }
                    "MCQ", "True/False" -> {
                        val options = runCatching {
                            val values = JSONArray(question.optionsJson)
                            (0 until values.length()).map { values.optString(it) }
                        }.getOrElse { error("MCQ options are malformed JSON.") }
                        require(options.size >= 2 && options.distinct().size == options.size && options.contains(question.answer)) {
                            "MCQ needs at least two unique options and an answer matching one option."
                        }
                    }
                }
                val blocksArray = obj.optJSONArray("contentBlocks") ?: JSONArray()
                require(blocksArray.length() <= MAX_BLOCKS) { "Too many rich-content blocks." }
                val unsupportedBlock = (0 until blocksArray.length()).mapNotNull { bi ->
                    val rawBlock = blocksArray.optJSONObject(bi) ?: return@mapNotNull null
                    val rawKind = rawBlock.optString("kind", "TEXT").trim()
                    rawKind.takeIf { it.uppercase() !in supportedBlockKinds }
                }.firstOrNull()
                if (unsupportedBlock != null) {
                    unsupportedContent += "$id: $unsupportedBlock"
                    continue
                }
                val blocks = (0 until blocksArray.length()).map { bi ->
                    val b = blocksArray.getJSONObject(bi)
                    val kind = b.optString("kind", "TEXT").trim()
                    require(kind.isNotBlank() && kind.length <= 24) { "Invalid content block kind." }
                    QuestionContentBlockEntity(
                        id = UUID.randomUUID().toString(),
                        questionId = id, position = bi, kind = kind,
                        text = bounded(
                            b.optString("text"), "block text",
                            if (kind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true))
                                NumericalTemplateCodec.MAX_PAYLOAD_CHARS else MAX_TEXT
                        ),
                        mediaBase64 = bounded(b.optString("mediaBase64"), "embedded media", 2_800_000),
                        mediaMimeType = bounded(b.optString("mediaMimeType"), "media MIME type", 128),
                        altText = bounded(b.optString("altText"), "media alt text", 500)
                    )
                }
                if (blocks.any { it.kind.equals("IMAGE_OCCLUSION", true) }) {
                    unsupportedContent += "$id: IMAGE_OCCLUSION block"
                    continue
                }
                if (type == "Derivation") require(blocks.any { it.kind.equals("DERIVATION", true) }) {
                    "Derivation questions need a DERIVATION content block."
                }
                QuestionAuthoringRules.validateBlocks(blocks)?.let { error(it) }
                QuestionAuthoringRules.validateImportedDerivations(blocks)?.let { error(it) }
                val numericalBlocks = blocks.filter { it.kind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, true) }
                if (type == "Numerical") {
                    val numerical = NumericalTemplateCodec.fromContentBlocks(id, blocks).getOrElse { error(it.message ?: "Invalid numerical template.") }
                    val sourceText = numerical.prompt + "\\n" + numerical.explanation
                    val placeholderPattern = Regex("\\{([A-Za-z][A-Za-z0-9_]*)\\}")
                    val placeholders = placeholderPattern.findAll(sourceText).map { it.groupValues[1] }.toSet()
                    val residue = placeholderPattern.replace(sourceText, "")
                    val known = numerical.variables.map { it.name }.toSet()
                    require('{' !in residue && '}' !in residue) { "Numerical prompt or explanation contains a malformed placeholder." }
                    require(placeholders.all { it in known }) { "Numerical prompt or explanation contains an undefined variable." }
                } else {
                    require(numericalBlocks.isEmpty()) { "Numerical template blocks can only be attached to Numerical questions." }
                }
                val partsArray = obj.optJSONArray("parts") ?: JSONArray()
                require(partsArray.length() <= MAX_PARTS) { "Too many multipart parts." }
                val parts = (0 until partsArray.length()).map { pi ->
                    val p = partsArray.getJSONObject(pi)
                    QuestionPartEntity(
                        id = UUID.randomUUID().toString(),
                        questionId = id, position = pi,
                        prompt = bounded(p.optString("prompt"), "part prompt", 10_000),
                        answer = bounded(p.optString("answer"), "part answer", 10_000),
                        explanation = bounded(p.optString("explanation"), "part explanation", 10_000),
                        points = p.optDouble("points", 1.0),
                        optionsJson = bounded(p.optString("optionsJson", "[]"), "part options", 10_000),
                        absoluteTolerance = p.optDouble("absoluteTolerance", 0.0),
                        relativeTolerance = p.optDouble("relativeTolerance", 0.0),
                        acceptedAnswers = bounded(p.optString("acceptedAnswers"), "accepted answers", 10_000)
                    )
                }
                if (type == "Multipart") require(parts.isNotEmpty()) { "Multipart questions need at least one part." }
                QuestionAuthoringRules.validateParts(parts)?.let { error(it) }
                valid += Item(question, blocks, parts)
            } catch (e: Exception) {
                issues += Issue(index + 1, id, e.message ?: "Invalid question.")
            }
        }
        return Preview(array.length(), valid, duplicates, issues, unsupported, unsupportedContent)
    }

    /**
     * Applies the import safety boundary. Even a source-verified numerical template must be
     * re-verified in this installation because imported questions are always Drafts.
     */
    fun asDraft(item: Item): Item {
        val safeQuestion = item.question.copy(
            status = "Draft", reviewCount = 0, lastReviewedAt = null, dueAt = null,
            intervalDays = 0.0, easeFactor = 2.5, repetitions = 0, lapseCount = 0,
            learningState = "New", learningStepIndex = -1, correctCount = 0,
            incorrectCount = 0, fsrsStability = 0.0, fsrsDifficulty = 0.0
        )
        val safeBlocks = item.blocks.map { block ->
            if (block.kind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true)) {
                val template = NumericalTemplateCodec.decode(block.text).getOrThrow()
                block.copy(text = NumericalTemplateCodec.encode(template.copy(authoringStatus = "DRAFT")))
            } else block
        }
        return item.copy(question = safeQuestion, blocks = safeBlocks)
    }

    private fun bounded(value: String, field: String, max: Int): String {
        require(value.length <= max) { "Field '$field' exceeds its $max-character limit." }
        return value
    }
}
