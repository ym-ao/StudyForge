package com.studyforge.app.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class QuestionPackCodecTest {
    private fun numericalItem(): QuestionPackCodec.Item {
        val template = NumericalTemplateEngine.Template(
            id = "speed-distance-time-v1",
            version = 1,
            prompt = "A vehicle travels {distance} in {time}. Calculate its average speed.",
            explanation = "Use speed = distance / time: {distance} / {time}.",
            variables = listOf(
                NumericalTemplateEngine.Variable("distance", 40.0, 180.0, 0, "km"),
                NumericalTemplateEngine.Variable("time", 1.0, 6.0, 1, "h")
            ),
            constraints = listOf("time > 0"),
            answerExpression = "distance / time",
            answerUnit = "km/h",
            absoluteTolerance = 0.05,
            relativeTolerance = 0.01,
            decimalPlaces = 2,
            acceptedEquivalentExpressions = listOf("distance * (1 / time)"),
            authoringStatus = "DRAFT"
        )
        val q = QuestionEntity(
            id = "speed-001", prompt = template.prompt, answer = "Generated from numerical template",
            explanation = template.explanation, type = "Numerical"
        )
        return QuestionPackCodec.Item(q, listOf(NumericalTemplateCodec.toContentBlock(q.id, template)), emptyList())
    }

    @Test fun candidateQuestionIdsExtractsOnlyDistinctBoundedIncomingIds() {
        val item = numericalItem()
        val encoded = QuestionPackCodec.encode(listOf(item, item.copy(question = item.question.copy(prompt = "duplicate id"))))
        assertEquals(listOf("speed-001"), QuestionPackCodec.candidateQuestionIds(encoded))
    }

    @Test fun candidateQuestionIdsRejectsInvalidEnvelope() {
        val root = JSONObject(QuestionPackCodec.encode(listOf(numericalItem())))
        root.put("format", "not-a-pack")
        assertThrows(IllegalArgumentException::class.java) { QuestionPackCodec.candidateQuestionIds(root.toString()) }
    }

    @Test fun candidateQuestionIdsExcludesBlankAndOversizedIds() {
        val root = JSONObject(QuestionPackCodec.encode(listOf(numericalItem())))
        val questions = root.getJSONArray("questions")
        questions.getJSONObject(0).put("id", " ")
        questions.put(JSONObject().put("id", "x".repeat(129)))
        assertTrue(QuestionPackCodec.candidateQuestionIds(root.toString()).isEmpty())
    }

    @Test fun questionPackRoundTripsRichBlocksAndMultipartParts() {
        val q = QuestionEntity("multipart-1", "Solve both parts", "See parts", type = "Multipart")
        val item = QuestionPackCodec.Item(
            q,
            listOf(QuestionContentBlockEntity("block-1", q.id, 0, "TEXT", "A **rich** block")),
            listOf(QuestionPartEntity("part-1", q.id, 0, "Part A", "42", "Because.", 2.0))
        )
        val preview = QuestionPackCodec.preview(QuestionPackCodec.encode(listOf(item)), emptySet())
        assertEquals(1, preview.valid.size)
        assertEquals("A **rich** block", preview.valid.single().blocks.single().text)
        assertEquals("Part A", preview.valid.single().parts.single().prompt)
        assertEquals("Draft", preview.valid.single().question.status)
    }

    @Test fun numericalTemplateRoundTripsAndSupportsChangingVariables() {
        val item = numericalItem()
        val encoded = QuestionPackCodec.encode(listOf(item))
        val decoded = QuestionPackCodec.preview(encoded, emptySet()).valid.single()
        val template = NumericalTemplateCodec.fromContentBlocks(decoded.question.id, decoded.blocks).getOrThrow()
        assertEquals("distance / time", template.answerExpression)
        assertEquals("km/h", template.answerUnit)
        assertEquals("DRAFT", template.authoringStatus)
        val first = NumericalTemplateEngine.generate(template, 1).getOrThrow()
        val second = NumericalTemplateEngine.generate(template, 2).getOrThrow()
        assertNotEquals(first.values, second.values)
    }

    @Test fun rejectsUnknownNumericalPlaceholders() {
        val encoded = QuestionPackCodec.encode(listOf(numericalItem()))
        val root = JSONObject(encoded)
        val q = root.getJSONArray("questions").getJSONObject(0)
        val block = q.getJSONArray("contentBlocks").getJSONObject(0)
        val template = JSONObject(block.getString("text")).put("prompt", "Find {unknown} from {distance}.")
        block.put("text", template.toString())
        val preview = QuestionPackCodec.preview(root.toString(), emptySet())
        assertTrue(preview.valid.isEmpty())
        assertTrue(preview.issues.single().message.contains("undefined variable"))
    }

    @Test fun verifiedNumericalTemplatesBecomeDraftUntilLocallyReverified() {
        val item = numericalItem()
        val original = NumericalTemplateCodec.fromContentBlocks(item.question.id, item.blocks).getOrThrow()
        val verified = item.copy(blocks = listOf(
            NumericalTemplateCodec.toContentBlock(item.question.id, original.copy(authoringStatus = "VERIFIED"))
                .copy(kind = "NUMERICAL_TEMPLATE")
        ))
        val draft = QuestionPackCodec.asDraft(verified)
        val persisted = NumericalTemplateCodec.fromContentBlocks(draft.question.id, draft.blocks).getOrThrow()
        assertEquals("Draft", draft.question.status)
        assertEquals("DRAFT", persisted.authoringStatus)
    }

    @Test fun uppercaseNumericalBlockIsRecognizedAndDowngradedToDraftOnPackImport() {
        val item = numericalItem()
        val verified = NumericalTemplateCodec.decode(item.blocks.single().text).getOrThrow()
            .copy(authoringStatus = "VERIFIED")
        val source = item.copy(blocks = listOf(
            NumericalTemplateCodec.toContentBlock(item.question.id, verified).copy(kind = "NUMERICAL_TEMPLATE")
        ))
        val preview = QuestionPackCodec.preview(QuestionPackCodec.encode(listOf(source)), emptySet())
        assertEquals(1, preview.valid.size)
        val imported = QuestionPackCodec.asDraft(preview.valid.single())
        assertEquals("DRAFT", NumericalTemplateCodec.fromContentBlocks(imported.question.id, imported.blocks).getOrThrow().authoringStatus)
        assertEquals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, QuestionAuthoringRules.normalizeBlocks(imported.question.id, imported.blocks).single().kind)
    }

    @Test fun rejectsMalformedNumericalPlaceholderBraces() {
        val root = JSONObject(QuestionPackCodec.encode(listOf(numericalItem())))
        val q = root.getJSONArray("questions").getJSONObject(0)
        val block = q.getJSONArray("contentBlocks").getJSONObject(0)
        block.put("text", JSONObject(block.getString("text")).put("prompt", "Calculate from {distance and {time}.").toString())
        val preview = QuestionPackCodec.preview(root.toString(), emptySet())
        assertTrue(preview.valid.isEmpty())
        assertTrue(preview.issues.single().message.contains("malformed placeholder"))
    }

    @Test fun rejectsMalformedNumericalEquation() {
        val encoded = QuestionPackCodec.encode(listOf(numericalItem()))
        val root = JSONObject(encoded)
        val q = root.getJSONArray("questions").getJSONObject(0)
        val block = q.getJSONArray("contentBlocks").getJSONObject(0)
        block.put("text", JSONObject(block.getString("text")).put("answerExpression", "distance /").toString())
        val preview = QuestionPackCodec.preview(root.toString(), emptySet())
        assertTrue(preview.valid.isEmpty())
    }

    @Test fun skipsExistingAndRepeatedQuestionIds() {
        val item = numericalItem()
        val preview = QuestionPackCodec.preview(QuestionPackCodec.encode(listOf(item, item)), setOf("speed-001"))
        assertTrue(preview.valid.isEmpty())
        assertEquals(2, preview.duplicates.size)
    }

    @Test fun reportsUnknownRichContentAsUnsupportedInsteadOfDroppingIt() {
        val root = JSONObject(QuestionPackCodec.encode(listOf(numericalItem())))
        val q = root.getJSONArray("questions").getJSONObject(0)
        q.getJSONArray("contentBlocks").put(JSONObject().put("kind", "FUTURE_WIDGET").put("text", "payload"))
        val preview = QuestionPackCodec.preview(root.toString(), emptySet())
        assertTrue(preview.valid.isEmpty())
        assertEquals(listOf("speed-001: FUTURE_WIDGET"), preview.unsupportedContent)
    }

    @Test fun rejectsInvalidTypesAndSeparatesImageOcclusion() {
        val root = JSONObject(QuestionPackCodec.encode(listOf(numericalItem())))
        val questions = root.getJSONArray("questions")
        questions.getJSONObject(0).put("type", "Unsupported")
        val ioRoot = JSONObject(QuestionPackCodec.encode(listOf(numericalItem())))
        ioRoot.getJSONArray("questions").getJSONObject(0).put("id", "io").put("type", "Image Occlusion")
        questions.put(ioRoot.getJSONArray("questions").getJSONObject(0))
        val preview = QuestionPackCodec.preview(root.toString(), emptySet())
        assertEquals(1, preview.issues.size)
        assertEquals(listOf("io"), preview.unsupported)
    }

    @Test fun rejectsFullBackupJsonAndQuestionPackHasItsOwnIdentifier() {
        val backup = """{"app":"StudyForge","schemaVersion":15,"questions":[]}"""
        assertTrue(runCatching { QuestionPackCodec.preview(backup, emptySet()) }.isFailure)
        val pack = JSONObject(QuestionPackCodec.encode(listOf(numericalItem())))
        assertEquals("studyforge-question-pack", pack.getString("format"))
        assertEquals(1, pack.getInt("formatVersion"))
    }

    @Test fun rejectsQuestionPackAsBackupShape() {
        val pack = JSONObject(QuestionPackCodec.encode(listOf(numericalItem())))
        assertNotEquals("StudyForge", pack.optString("app"))
    }
}
