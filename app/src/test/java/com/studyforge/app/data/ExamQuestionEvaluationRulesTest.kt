package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamQuestionEvaluationRulesTest {
    @Test fun advancedFormatsShareResponseCompletenessAndScoring() {
        val answer = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("A", "One"), MatchingOrderingRules.Pair("B", "Two")
        ))
        val partial = MatchingOrderingRules.encodePairs(listOf(MatchingOrderingRules.Pair("A", "One")))
        val unanswered = ExamQuestionEvaluationRules.evaluate("Matching", answer, "[]", "")
        val incomplete = ExamQuestionEvaluationRules.evaluate("Matching", answer, "[]", partial)
        val correct = ExamQuestionEvaluationRules.evaluate("matching", answer, "[]", answer)
        assertFalse(unanswered.answered)
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED, unanswered.status)
        assertTrue(incomplete.answered)
        assertEquals(ExamResponseStatusRules.Status.INCORRECT, incomplete.status)
        assertEquals(0.0, incomplete.earnedPoints, 0.0)
        assertEquals(ExamResponseStatusRules.Status.CORRECT, correct.status)
        assertEquals(100.0, correct.percentage, 0.0)
    }

    @Test fun multipartEvaluationUsesPartIdentityAndManualPartialCredit() {
        val parts = listOf(
            QuestionPartEntity("p1", "q1", 0, "First", "4", points = 2.0),
            QuestionPartEntity("p2", "q1", 1, "Second", "8", points = 3.0)
        )
        val result = ExamQuestionEvaluationRules.evaluate(
            type = "Multipart", correctAnswer = "", optionsJson = "[]", response = "",
            parts = parts,
            partResponses = mapOf("p1" to "4", "p2" to "wrong"),
            manualPartAwards = mapOf("p2" to 1.5)
        )
        assertTrue(result.answered)
        assertEquals(3.5, result.earnedPoints, 0.0)
        assertEquals(5.0, result.possiblePoints, 0.0)
        assertEquals(70.0, result.percentage, 0.0)
        assertEquals(ExamResponseStatusRules.Status.INCORRECT, result.status)
    }

    @Test fun numericalResultCanUseGeneratedAttemptGrader() {
        val correct = ExamQuestionEvaluationRules.evaluate("Numerical", "10", "[]", "11", numericalCorrect = true)
        val wrong = ExamQuestionEvaluationRules.evaluate("Numerical", "10", "[]", "11", numericalCorrect = false)
        assertEquals(ExamResponseStatusRules.Status.CORRECT, correct.status)
        assertEquals(1.0, correct.earnedPoints, 0.0)
        assertEquals(ExamResponseStatusRules.Status.INCORRECT, wrong.status)
    }


    @Test fun savedHistoryFallbackStatusMatchesLiveEvaluatorForIncompleteImageOcclusion() {
        val regions = ImageOcclusionRules.encodeRegions(listOf(
            ImageOcclusionRules.Region("r1", 0.0, 0.0, 20.0, 20.0, "Nucleus"),
            ImageOcclusionRules.Region("r2", 30.0, 0.0, 20.0, 20.0, "DNA")
        ))
        val expected = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Nucleus", "r2" to "DNA"))
        val partial = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Nucleus"))
        val live = ExamQuestionEvaluationRules.evaluate("Image Occlusion", expected, regions, partial)
        val historyFallback = ExamResponseStatusRules.status("Image Occlusion", expected, regions, partial)
        assertEquals(live.status, historyFallback)
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED, historyFallback)
    }

    @Test fun nonFiniteManualAwardsDoNotEarnCredit() {
        val part = QuestionPartEntity("p1", "q1", 0, "Part", "answer", points = 2.0)
        val result = ExamQuestionEvaluationRules.evaluate(
            "Multipart", "", "[]", "", parts = listOf(part),
            manualPartAwards = mapOf("p1" to Double.NaN)
        )
        assertEquals(0.0, result.earnedPoints, 0.0)
        assertEquals(ExamResponseStatusRules.Status.UNANSWERED, result.status)
    }
}
