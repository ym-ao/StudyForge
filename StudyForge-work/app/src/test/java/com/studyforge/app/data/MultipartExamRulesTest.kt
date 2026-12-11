package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MultipartExamRulesTest {
    private fun part(id: String, answer: String, points: Double) = QuestionPartEntity(
        id = id, questionId = "q", position = 0, prompt = "Prompt", answer = answer, points = points
    )

    @Test fun weightedScoreAwardsOnlyCorrectPartPoints() {
        val parts = listOf(part("a", "mitochondria", 2.0), part("b", "ATP", 3.0))
        val score = MultipartExamRules.score(parts, mapOf("a" to "Mitochondria", "b" to "ADP"))
        assertEquals(2.0, score.earned, 0.0001)
        assertEquals(5.0, score.possible, 0.0001)
        assertEquals(40.0, score.percentage, 0.0001)
        assertEquals(2, score.answeredParts)
        assertEquals(1, score.correctParts)
    }

    @Test fun whitespaceAndCaseAreNormalized() {
        assertTrue(MultipartExamRules.isCorrect(part("a", "ATP is produced", 1.0), "  ATP   IS produced "))
    }

    @Test fun blankAnswersDoNotEarnPoints() {
        val score = MultipartExamRules.score(listOf(part("a", "42", 4.0)), emptyMap())
        assertEquals(0.0, score.earned, 0.0001)
        assertEquals(0, score.answeredParts)
    }

    @Test fun wrongAnswerIsNotCorrect() {
        assertFalse(MultipartExamRules.isCorrect(part("a", "42", 1.0), "41"))
    }

    @Test fun numericAbsoluteToleranceAcceptsNearbyValue() {
        val numeric = part("n", "9.8", 2.0).copy(absoluteTolerance = 0.05)
        assertTrue(MultipartExamRules.isCorrect(numeric, "9.84"))
        assertFalse(MultipartExamRules.isCorrect(numeric, "9.9"))
    }

    @Test fun numericRelativeToleranceScalesWithExpectedValue() {
        val numeric = part("n", "100", 1.0).copy(relativeTolerance = 0.02)
        assertTrue(MultipartExamRules.isCorrect(numeric, "101.5"))
        assertFalse(MultipartExamRules.isCorrect(numeric, "103"))
    }

    @Test fun acceptedAlternativeAnswersAreRecognized() {
        val p = part("a", "mitochondrion", 1.0).copy(acceptedAnswers = "powerhouse of the cell\nmitochondria")
        assertTrue(MultipartExamRules.isCorrect(p, "Powerhouse of the cell"))
    }

    @Test fun manualPartialCreditOverridesAutomaticScore() {
        val parts = listOf(part("a", "mitochondria", 4.0), part("b", "ATP", 2.0))
        val score = MultipartExamRules.score(parts, mapOf("a" to "wrong", "b" to "ATP"), mapOf("a" to 2.5))
        assertEquals(4.5, score.earned, 0.0001)
        assertEquals(6.0, score.possible, 0.0001)
    }

    @Test fun manualAwardIsClampedToPartMaximumAndZeroMinimum() {
        val p = part("a", "x", 3.0)
        assertEquals(3.0, MultipartExamRules.earnedPoints(p, "wrong", 9.0), 0.0001)
        assertEquals(0.0, MultipartExamRules.earnedPoints(p, "x", -2.0), 0.0001)
    }

    @Test fun invalidManualAwardFallsBackToAutomaticMarking() {
        val p = part("a", "x", 2.0)
        assertEquals(2.0, MultipartExamRules.earnedPoints(p, "x", Double.NaN), 0.0001)
        assertEquals(0.0, MultipartExamRules.earnedPoints(p, "wrong", Double.POSITIVE_INFINITY), 0.0001)
    }

    @Test fun partResultDistinguishesUnansweredIncorrectAndCorrect() {
        val p = part("a", "42", 2.0)
        assertEquals(MultipartExamRules.PartStatus.UNANSWERED, MultipartExamRules.result(p, "").status)
        assertEquals(MultipartExamRules.PartStatus.INCORRECT, MultipartExamRules.result(p, "41").status)
        assertEquals(MultipartExamRules.PartStatus.CORRECT, MultipartExamRules.result(p, "42").status)
    }

    @Test fun manualAwardHasExplicitStatusAndIsBounded() {
        val p = part("a", "42", 3.0)
        val partial = MultipartExamRules.result(p, "method shown", 1.5)
        assertEquals(MultipartExamRules.PartStatus.MANUALLY_AWARDED, partial.status)
        assertEquals(1.5, partial.awardedPoints, 0.0001)
        assertEquals(3.0, MultipartExamRules.result(p, "", 8.0).awardedPoints, 0.0001)
    }

    @Test fun scoreSeparatesManualAndUnansweredPartCounts() {
        val parts = listOf(part("a", "x", 2.0), part("b", "y", 2.0), part("c", "z", 2.0), part("d", "w", 2.0))
        val score = MultipartExamRules.score(parts, mapOf("a" to "x", "b" to "wrong"), mapOf("b" to 1.0))
        assertEquals(2, score.answeredParts)
        assertEquals(1, score.correctParts)
        assertEquals(1, score.manualMarkedParts)
        assertEquals(2, score.unansweredParts)
        assertEquals(0, score.incorrectParts)
        assertEquals(3.0, score.earned, 0.0001)
    }

    @Test fun invalidPointPartsAreExcludedFromTotal() {
        val score = MultipartExamRules.score(listOf(part("a", "x", 2.0), part("b", "y", -1.0)), mapOf("a" to "x", "b" to "y"))
        assertEquals(2.0, score.possible, 0.0001)
        assertEquals(2.0, score.earned, 0.0001)
    }
}
