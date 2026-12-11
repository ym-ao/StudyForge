package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ExamResponseStatusRulesTest {
    @Test fun multiSelectHistoryUsesExactSetGrading() {
        val correct = MultiSelectRules.encode(listOf("A", "C"))
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED,
            ExamResponseStatusRules.status("Multi-select", correct, "[\"A\",\"B\",\"C\"]", ""))
        assertEquals(ExamResponseStatusRules.Status.CORRECT,
            ExamResponseStatusRules.status("Multi-select", correct, "[\"A\",\"B\",\"C\"]", correct))
        assertEquals(ExamResponseStatusRules.Status.INCORRECT,
            ExamResponseStatusRules.status("Multi-select", correct, "[]", MultiSelectRules.encode(listOf("A"))))
    }

    @Test fun partialMatchingIsAnsweredButNotCorrect() {
        val correct = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("A", "One"), MatchingOrderingRules.Pair("B", "Two")
        ))
        val partial = MatchingOrderingRules.encodePairs(listOf(MatchingOrderingRules.Pair("A", "One")))
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED,
            ExamResponseStatusRules.status("Matching", correct, "[]", ""))
        assertEquals(ExamResponseStatusRules.Status.INCORRECT,
            ExamResponseStatusRules.status("Matching", correct, "[]", partial))
        assertEquals(ExamResponseStatusRules.Status.CORRECT,
            ExamResponseStatusRules.status("Matching", correct, "[]", correct))
    }

    @Test fun orderingHistoryDistinguishesUntouchedInvalidAndCorrect() {
        val options = "[\"First\",\"Second\",\"Third\"]"
        val correct = MatchingOrderingRules.encodeOrder(listOf("First", "Second", "Third"))
        val wrong = MatchingOrderingRules.encodeOrder(listOf("Third", "Second", "First"))
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED,
            ExamResponseStatusRules.status("Ordering", correct, options, ""))
        assertEquals(ExamResponseStatusRules.Status.CORRECT,
            ExamResponseStatusRules.status("Ordering", correct, options, correct))
        assertEquals(ExamResponseStatusRules.Status.INCORRECT,
            ExamResponseStatusRules.status("Ordering", correct, options, wrong))
    }

    @Test fun imageOcclusionHistoryUsesWhitespaceTolerantCaseSensitiveGrading() {
        val regions = ImageOcclusionRules.encodeRegions(listOf(
            ImageOcclusionRules.Region("r1", 0.0, 0.0, 20.0, 20.0, "Nucleus"),
            ImageOcclusionRules.Region("r2", 30.0, 0.0, 20.0, 20.0, "DNA")
        ))
        val correct = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Nucleus", "r2" to "DNA"))
        val whitespaceOnlyDifference = ImageOcclusionRules.encodeResponse(mapOf("r1" to " Nucleus ", "r2" to "DNA"))
        val wrongCase = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Nucleus", "r2" to "Dna"))
        val extraRegion = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Nucleus", "r2" to "DNA", "r3" to "Extra"))
        assertEquals(ExamResponseStatusRules.Status.CORRECT,
            ExamResponseStatusRules.status("Image Occlusion", correct, regions, whitespaceOnlyDifference))
        assertEquals(ExamResponseStatusRules.Status.INCORRECT,
            ExamResponseStatusRules.status("Image Occlusion", correct, regions, wrongCase))
        assertEquals(ExamResponseStatusRules.Status.INCORRECT,
            ExamResponseStatusRules.status("Image Occlusion", correct, regions, extraRegion))
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED,
            ExamResponseStatusRules.status("Image Occlusion", correct, regions, ""))
    }


    @Test fun incompleteImageOcclusionHistoryMatchesLiveExamEvaluation() {
        val regions = ImageOcclusionRules.encodeRegions(listOf(
            ImageOcclusionRules.Region("r1", 0.0, 0.0, 20.0, 20.0, "Nucleus"),
            ImageOcclusionRules.Region("r2", 30.0, 0.0, 20.0, 20.0, "DNA")
        ))
        val correct = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Nucleus", "r2" to "DNA"))
        val partial = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Nucleus"))
        val live = ExamQuestionEvaluationRules.evaluate("Image Occlusion", correct, regions, partial)
        val reopenedHistory = ExamResponseStatusRules.status("Image Occlusion", correct, regions, partial)
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED, live.status)
        assertEquals(live.status, reopenedHistory)
    }

    @Test fun malformedAdvancedPayloadUsesLiveExamCompletenessSemantics() {
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED,
            ExamResponseStatusRules.status("Multi-select", "[\"A\"]", "[]", "not-json"))
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED,
            ExamResponseStatusRules.status("Matching", "{}", "[]", "not-json"))
    }
}
