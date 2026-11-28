package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdvancedQuestionResponseRulesTest {
    @Test fun multiSelectCompletenessAndExactSetGradingAgree() {
        val answer = MultiSelectRules.encode(listOf("A", "C"))
        val partial = MultiSelectRules.encode(listOf("A"))
        assertFalse(AdvancedQuestionResponseRules.hasResponse("Multi-select", answer, "[\"A\",\"B\",\"C\"]", ""))
        assertTrue(AdvancedQuestionResponseRules.hasResponse("Multi-select", answer, "[]", partial))
        assertFalse(AdvancedQuestionResponseRules.isCorrect("Multi-select", answer, "[]", partial))
        assertTrue(AdvancedQuestionResponseRules.isCorrect("Multi-select", answer, "[]", answer))
    }

    @Test fun partialMatchingIsAnsweredAndIncorrectAcrossStudyAndExam() {
        val answer = MatchingOrderingRules.encodePairs(listOf(MatchingOrderingRules.Pair("A", "One"), MatchingOrderingRules.Pair("B", "Two")))
        val partial = MatchingOrderingRules.encodePairs(listOf(MatchingOrderingRules.Pair("A", "One")))
        assertTrue(AdvancedQuestionResponseRules.hasResponse("Matching", answer, "[]", partial))
        assertFalse(AdvancedQuestionResponseRules.isCorrect("Matching", answer, "[]", partial))
        assertEquals(ExamResponseStatusRules.Status.INCORRECT, ExamResponseStatusRules.status("Matching", answer, "[]", partial))
        assertEquals(ExamResponseStatusRules.Status.CORRECT, ExamResponseStatusRules.status("Matching", answer, "[]", answer))
    }

    @Test fun orderingRequiresAValidFullSequence() {
        val options = "[\"A\",\"B\",\"C\"]"
        val answer = MatchingOrderingRules.encodeOrder(listOf("A", "B", "C"))
        val wrong = MatchingOrderingRules.encodeOrder(listOf("C", "B", "A"))
        assertFalse(AdvancedQuestionResponseRules.hasResponse("Ordering", answer, options, ""))
        assertTrue(AdvancedQuestionResponseRules.hasResponse("Ordering", answer, options, wrong))
        assertFalse(AdvancedQuestionResponseRules.isCorrect("Ordering", answer, options, wrong))
        assertTrue(AdvancedQuestionResponseRules.isCorrect("Ordering", answer, options, answer))
    }

    @Test fun imageOcclusionUsesTheSameWhitespaceTolerantExactGrader() {
        val regions = ImageOcclusionRules.encodeRegions(listOf(ImageOcclusionRules.Region("r1", 0.0, 0.0, 20.0, 20.0, "Cell wall")))
        val answer = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Cell wall"))
        val response = ImageOcclusionRules.encodeResponse(mapOf("r1" to " Cell   wall "))
        assertTrue(AdvancedQuestionResponseRules.hasResponse("Image Occlusion", answer, regions, response))
        assertTrue(AdvancedQuestionResponseRules.isCorrect("Image Occlusion", answer, regions, response))
    }

    @Test fun malformedNonEmptyResponsesNeverBecomeUnanswered() {
        assertEquals(ExamResponseStatusRules.Status.INCORRECT, ExamResponseStatusRules.status("Multi-select", "[\"A\"]", "[]", "not-json"))
        assertEquals(ExamResponseStatusRules.Status.INCORRECT, ExamResponseStatusRules.status("Matching", "{}", "[]", "not-json"))
    }
}
