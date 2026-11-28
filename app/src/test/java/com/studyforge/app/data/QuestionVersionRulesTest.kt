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

}
