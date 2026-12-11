package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.json.JSONObject

class QuestionVersionRulesTest {
    @Test fun comparesScalarAndNestedFieldsAndReportsAddedOrRemovedValues() {
        val before = JSONObject().put("prompt", "old").put("sourceTitle", "Book")
            .put("parts", org.json.JSONArray().put(JSONObject().put("id", "p1").put("answer", "2")))
        val after = JSONObject().put("prompt", "new").put("parts", org.json.JSONArray()
            .put(JSONObject().put("id", "p1").put("answer", "3"))
            .put(JSONObject().put("id", "p2").put("answer", "4")))
        val changes = QuestionVersionRules.compare(before.toString(), after.toString()).associateBy { it.path }
        assertEquals("old", changes["prompt"]?.previous)
        assertEquals("new", changes["prompt"]?.current)
        assertEquals("Book", changes["sourceTitle"]?.previous)
        assertEquals("<not present>", changes["sourceTitle"]?.current)
        assertEquals("2", changes["parts[id=p1].answer"]?.previous)
        assertEquals("3", changes["parts[id=p1].answer"]?.current)
        assertEquals("<not present>", changes["parts[id=p2].answer"]?.previous)
    }

    @Test fun clozeQuestionSnapshotRestoresMarkersAndCollectionMembership() {
        val source = QuestionEntity(
            id = "cloze-1",
            prompt = "The powerhouse is {{c1::mitochondrion::organelle}}.",
            answer = "mitochondrion",
            type = "Cloze"
        )
        val snapshot = QuestionVersionRules.createSnapshot(source, emptyList(), emptyList(), listOf("biology"))
        val edited = source.copy(prompt = "Edited prompt", answer = "changed", type = "Flashcard")
        val restored = QuestionVersionRules.restore(snapshot, edited)

        assertEquals("Cloze", restored.question.type)
        assertEquals(source.prompt, restored.question.prompt)
        assertEquals("mitochondrion", restored.question.answer)
        assertEquals(listOf("biology"), restored.collectionIds)
    }

    @Test fun ignoresObjectKeyOrderAndSummarizesEmbeddedMediaWithoutExposingPayload() {
        val before = """{"contentBlocks":[{"id":"b1","mediaBase64":"YWJj","kind":"IMAGE"}]}"""
        val same = """{"contentBlocks":[{"kind":"IMAGE","mediaBase64":"YWJj","id":"b1"}]}"""
        val changed = """{"contentBlocks":[{"id":"b1","mediaBase64":"YWJjZA==","kind":"IMAGE"}]}"""
        assertTrue(QuestionVersionRules.compare(before, same).isEmpty())
        val change = QuestionVersionRules.compare(before, changed).single()
        assertTrue(change.path.endsWith("mediaBase64"))
        assertTrue(change.previous.contains("embedded media"))
        assertTrue(!change.previous.contains("YWJj"))
    }

    @Test fun derivationVersionSnapshotRestoresEveryFieldAndOriginalStepOrder() {
        val question = QuestionEntity(id = "derivation-q", prompt = "Derive acceleration", answer = "")
        val encoded = DerivationRules.serialize(listOf(
            DerivationRules.Step("Start", "F=ma", "State the law", listOf("ma=F"), "Recall Newton's second law"),
            DerivationRules.Step("Rearrange", "a=F/m", "Divide by mass", hint = "Keep both sides balanced")
        ))
        val block = QuestionContentBlockEntity("derivation-block", question.id, 0, "DERIVATION", encoded)
        val snapshot = QuestionVersionRules.createSnapshot(question, listOf(block), emptyList(), emptyList())
        val edited = block.copy(text = DerivationRules.serialize(listOf(DerivationRules.Step("Changed", "a=2", "Changed"))))
        val restored = QuestionVersionRules.restore(snapshot, question.copy(prompt = "Changed"))
        assertEquals("Derive acceleration", restored.question.prompt)
        assertEquals(encoded, restored.contentBlocks.single().text)
        assertEquals(listOf("Start", "Rearrange"), DerivationRules.parse(restored.contentBlocks.single().text).map { it.title })
        assertEquals(listOf("ma=F"), DerivationRules.parse(restored.contentBlocks.single().text).first().acceptedAnswers)
        assertEquals("Keep both sides balanced", DerivationRules.parse(restored.contentBlocks.single().text).last().hint)
        assertTrue(edited.text != restored.contentBlocks.single().text)
    }

    @Test fun savedVersionValidationRejectsMalformedAdvancedPayloadsBeforeRestore() {
        val valid = QuestionEntity(
            id = "multi-q", prompt = "Choose both", answer = MultiSelectRules.encode(listOf("A", "B")),
            type = "Multi-select", optionsJson = "[\"A\",\"B\"]"
        )
        val validSnapshot = QuestionVersionRules.createSnapshot(valid, emptyList(), emptyList(), emptyList())
        assertEquals(null, QuestionVersionRules.validateSnapshot(validSnapshot, valid.id))

        val invalid = valid.copy(answer = "[1,\"A\"]")
        val invalidSnapshot = QuestionVersionRules.createSnapshot(invalid, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(invalidSnapshot, invalid.id) != null)

        val matching = QuestionEntity(
            id = "matching-q", prompt = "Pair", answer = "{}", type = "Matching", optionsJson = "[\"A\",\"B\"]"
        )
        val matchingSnapshot = QuestionVersionRules.createSnapshot(matching, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(matchingSnapshot, matching.id) != null)
    }

    @Test fun savedVersionValidationRejectsMalformedDerivationAndImageOcclusionContent() {
        val question = QuestionEntity(id = "content-q", prompt = "Explain", answer = "")
        val malformedDerivation = QuestionContentBlockEntity("d", question.id, 0, "DERIVATION", "malformed-without-an-equation")
        val derivationSnapshot = QuestionVersionRules.createSnapshot(question, listOf(malformedDerivation), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(derivationSnapshot, question.id) != null)

        val occlusion = question.copy(type = "Image Occlusion", optionsJson = "[]", answer = "{}")
        val occlusionSnapshot = QuestionVersionRules.createSnapshot(occlusion, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(occlusionSnapshot, question.id) != null)
    }

    @Test fun savedVersionIdentityMustMatchRequestedQuestion() {
        val question = QuestionEntity(id = "version-owner", prompt = "Prompt", answer = "")
        val snapshot = QuestionVersionRules.createSnapshot(question, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(snapshot, "different-question") != null)
    }

    @Test fun savedVersionValidationRequiresCompleteNumericalAndClozePayloads() {
        val numerical = QuestionEntity(
            id = "version-numerical", prompt = "Find speed", answer = "50", type = "Numerical"
        )
        val template = NumericalTemplateEngine.Template(
            id = "speed-v1", prompt = "Find speed for {distance} in {time}",
            explanation = "Divide {distance} by {time}",
            variables = listOf(
                NumericalTemplateEngine.Variable("distance", 100.0, 100.0),
                NumericalTemplateEngine.Variable("time", 2.0, 2.0)
            ), constraints = emptyList(), answerExpression = "distance / time",
            answerUnit = "", absoluteTolerance = 0.01
        )
        val validBlock = QuestionContentBlockEntity(
            "numerical-template", numerical.id, 0, NumericalTemplateCodec.CONTENT_BLOCK_KIND,
            NumericalTemplateCodec.encode(template)
        )
        val valid = QuestionVersionRules.createSnapshot(numerical, listOf(validBlock), emptyList(), emptyList())
        assertEquals(null, QuestionVersionRules.validateSnapshot(valid, numerical.id))
        val missing = QuestionVersionRules.createSnapshot(numerical, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(missing, numerical.id) != null)
        val undefined = validBlock.copy(text = NumericalTemplateCodec.encode(template.copy(prompt = "Find {unknown}")))
        val invalid = QuestionVersionRules.createSnapshot(numerical, listOf(undefined), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(invalid, numerical.id) != null)

        val cloze = QuestionEntity(id = "version-cloze", prompt = "No deletion here", answer = "x", type = "Cloze")
        val clozeSnapshot = QuestionVersionRules.createSnapshot(cloze, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(clozeSnapshot, cloze.id) != null)
    }

    @Test fun savedVersionValidationRequiresMultipartPartsAndDoesNotRepairInvalidPoints() {
        val multipart = QuestionEntity(id = "version-multipart", prompt = "Solve", answer = "", type = "Multipart")
        val missing = QuestionVersionRules.createSnapshot(multipart, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(missing, multipart.id) != null)

        val validPart = QuestionPartEntity(
            id = "part-1", questionId = multipart.id, position = 0,
            prompt = "Calculate 2+2", answer = "4", points = 2.0
        )
        val valid = QuestionVersionRules.createSnapshot(multipart, emptyList(), listOf(validPart), emptyList())
        assertEquals(null, QuestionVersionRules.validateSnapshot(valid, multipart.id))
        val malformedPoints = org.json.JSONObject(valid).apply {
            getJSONArray("parts").getJSONObject(0).put("points", -5.0)
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(malformedPoints, multipart.id) != null)
        val malformedTolerance = org.json.JSONObject(valid).apply {
            getJSONArray("parts").getJSONObject(0).put("relativeTolerance", 2.0)
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(malformedTolerance, multipart.id) != null)
        // Missing fields from older snapshots retain the historical defaults.
        val legacyPart = org.json.JSONObject(valid).apply {
            getJSONArray("parts").getJSONObject(0).remove("points")
            getJSONArray("parts").getJSONObject(0).remove("absoluteTolerance")
            getJSONArray("parts").getJSONObject(0).remove("relativeTolerance")
        }.toString()
        assertEquals(null, QuestionVersionRules.validateSnapshot(legacyPart, multipart.id))
    }

    @Test fun savedVersionValidationChecksSingleChoiceAnswerMembership() {
        val mcq = QuestionEntity(
            id = "version-mcq", prompt = "Choose", answer = "C", type = "MCQ",
            optionsJson = "[\"A\",\"B\"]"
        )
        val snapshot = QuestionVersionRules.createSnapshot(mcq, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(snapshot, mcq.id) != null)
    }

    @Test fun savedVersionValidationRejectsIncompleteSnapshotEnvelopeInsteadOfUsingRestoreFallbacks() {
        val question = QuestionEntity(id = "envelope-q", prompt = "Prompt", answer = "Answer")
        val complete = QuestionVersionRules.createSnapshot(
            question,
            listOf(QuestionContentBlockEntity("block-1", question.id, 0, "TEXT", "Body")),
            emptyList(),
            listOf("biology")
        )
        val root = org.json.JSONObject(complete)

        val missingPrompt = org.json.JSONObject(root.toString()).remove("prompt").toString()
        assertTrue(QuestionVersionRules.validateSnapshot(missingPrompt, question.id) != null)
        val missingBlocks = org.json.JSONObject(root.toString()).remove("contentBlocks").toString()
        assertTrue(QuestionVersionRules.validateSnapshot(missingBlocks, question.id) != null)
        val missingParts = org.json.JSONObject(root.toString()).remove("parts").toString()
        assertTrue(QuestionVersionRules.validateSnapshot(missingParts, question.id) != null)
        val missingCollections = org.json.JSONObject(root.toString()).remove("collectionIds").toString()
        assertTrue(QuestionVersionRules.validateSnapshot(missingCollections, question.id) != null)
        val wrongFieldType = org.json.JSONObject(root.toString()).put("answer", 42).toString()
        assertTrue(QuestionVersionRules.validateSnapshot(wrongFieldType, question.id) != null)
    }

    @Test fun savedVersionValidationRejectsDuplicateOrUnstableChildAndCollectionIdentity() {
        val question = QuestionEntity(id = "identity-q", prompt = "Prompt", answer = "Answer")
        val block = QuestionContentBlockEntity("block-1", question.id, 0, "TEXT", "Body")
        val secondBlock = QuestionContentBlockEntity("block-2", question.id, 1, "TEXT", "More")
        val valid = QuestionVersionRules.createSnapshot(question, listOf(block, secondBlock), emptyList(), listOf("biology", "physics"))

        val duplicateBlockId = org.json.JSONObject(valid).apply {
            getJSONArray("contentBlocks").getJSONObject(1).put("id", "block-1")
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(duplicateBlockId, question.id) != null)
        val duplicatePosition = org.json.JSONObject(valid).apply {
            getJSONArray("contentBlocks").getJSONObject(1).put("position", 0)
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(duplicatePosition, question.id) != null)
        val blankChildId = org.json.JSONObject(valid).apply {
            getJSONArray("contentBlocks").getJSONObject(0).put("id", " ")
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(blankChildId, question.id) != null)
        val duplicateCollection = org.json.JSONObject(valid).put("collectionIds", org.json.JSONArray(listOf("biology", "biology"))).toString()
        assertTrue(QuestionVersionRules.validateSnapshot(duplicateCollection, question.id) != null)
        val invalidCollection = org.json.JSONObject(valid).put("collectionIds", org.json.JSONArray().put(7)).toString()
        assertTrue(QuestionVersionRules.validateSnapshot(invalidCollection, question.id) != null)
        val fractionalPosition = org.json.JSONObject(valid).apply {
            getJSONArray("contentBlocks").getJSONObject(0).put("position", 0.5)
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(fractionalPosition, question.id) != null)
        val outOfRangePosition = org.json.JSONObject(valid).apply {
            getJSONArray("contentBlocks").getJSONObject(0).put("position", Long.MAX_VALUE)
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(outOfRangePosition, question.id) != null)
        val nonObjectBlock = org.json.JSONObject(valid).put("contentBlocks", org.json.JSONArray().put("not-a-block")).toString()
        assertTrue(QuestionVersionRules.validateSnapshot(nonObjectBlock, question.id) != null)

        val multipartQuestion = question.copy(id = "identity-multipart", type = "Multipart")
        val parts = listOf(
            QuestionPartEntity("part-1", multipartQuestion.id, 0, "First", "1"),
            QuestionPartEntity("part-2", multipartQuestion.id, 1, "Second", "2")
        )
        val multipartSnapshot = QuestionVersionRules.createSnapshot(multipartQuestion, emptyList(), parts, emptyList())
        val duplicatePartId = org.json.JSONObject(multipartSnapshot).apply {
            getJSONArray("parts").getJSONObject(1).put("id", "part-1")
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(duplicatePartId, multipartQuestion.id) != null)
        val duplicatePartPosition = org.json.JSONObject(multipartSnapshot).apply {
            getJSONArray("parts").getJSONObject(1).put("position", 0)
        }.toString()
        assertTrue(QuestionVersionRules.validateSnapshot(duplicatePartPosition, multipartQuestion.id) != null)
    }

    @Test fun savedVersionValidationRejectsOversizedAndWrongOwnerSnapshots() {
        val question = QuestionEntity(id = "bounded-q", prompt = "Prompt", answer = "Answer")
        val valid = QuestionVersionRules.createSnapshot(question, emptyList(), emptyList(), emptyList())
        assertTrue(QuestionVersionRules.validateSnapshot(valid, "another-owner") != null)
        val nonStringOwner = org.json.JSONObject(valid).put("id", 123).toString()
        assertTrue(QuestionVersionRules.validateSnapshot(nonStringOwner, question.id) != null)
        assertTrue(QuestionVersionRules.validateSnapshot(" ".repeat(20_000_001), question.id) != null)
    }

}
