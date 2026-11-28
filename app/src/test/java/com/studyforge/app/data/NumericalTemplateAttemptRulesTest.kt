package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class NumericalTemplateAttemptRulesTest {
    private val template = NumericalTemplateEngine.Template(
        id = "linear-v1", prompt = "Calculate {x} + 2", explanation = "Add 2 to {x}",
        variables = listOf(NumericalTemplateEngine.Variable("x", 3.0, 3.0)),
        answerExpression = "x + 2", answerUnit = "m", absoluteTolerance = 0.01,
        authoringStatus = "VERIFIED"
    )

    @Test fun sameAttemptAndQuestionReconstructSameVariant() {
        val first = NumericalTemplateAttemptRules.generate(template, "attempt-123", "question-a").getOrThrow()
        val resumed = NumericalTemplateAttemptRules.generate(template, "attempt-123", "question-a").getOrThrow()
        assertEquals(first.seed, resumed.seed)
        assertEquals(first.values, resumed.values)
        assertEquals(first.answer, resumed.answer, 0.0)
        assertEquals(first.prompt, resumed.prompt)
    }

    @Test fun differentQuestionGetsIndependentSeed() {
        assertNotEquals(
            NumericalTemplateAttemptRules.seedFor("attempt-123", "question-a"),
            NumericalTemplateAttemptRules.seedFor("attempt-123", "question-b")
        )
    }

    @Test fun gradingUsesAttemptVariantAndUnits() {
        assertTrue(NumericalTemplateAttemptRules.isCorrect(template, "attempt-123", "question-a", "5.0 m"))
        assertFalse(NumericalTemplateAttemptRules.isCorrect(template, "attempt-123", "question-a", "5.0 s"))
        assertTrue(NumericalTemplateAttemptRules.isCorrect(template, "attempt-123", "question-a", "500 cm"))
        assertFalse(NumericalTemplateAttemptRules.isCorrect(template, "attempt-123", "question-a", "500 cm", "s"))
    }

    @Test fun generatedVariantIsStableForSameAttemptAndQuestion() {
        val template = NumericalTemplateEngine.Template(
            id = "stable", prompt = "Find {x}", variables = listOf(NumericalTemplateEngine.Variable("x", 1.0, 9.0)),
            answerExpression = "x * 2", answerUnit = "m"
        )
        val first = NumericalTemplateAttemptRules.generate(template, "study-queue-17", "q-42").getOrThrow()
        val second = NumericalTemplateAttemptRules.generate(template, "study-queue-17", "q-42").getOrThrow()
        val changedQuestion = NumericalTemplateAttemptRules.generate(template, "study-queue-17", "q-43").getOrThrow()
        assertEquals(first.seed, second.seed)
        assertEquals(first.values, second.values)
        assertEquals(first.answer, second.answer, 0.0)
        assertNotEquals(first.seed, changedQuestion.seed)
    }

    @Test fun numericalPracticeNewValuesAreStableAndActuallyDifferent() {
        val variableTemplate = NumericalTemplateEngine.Template(
            id = "practice-fresh", prompt = "Calculate {x}",
            variables = listOf(NumericalTemplateEngine.Variable("x", 1.0, 100.0)),
            answerExpression = "x * 3", authoringStatus = "VERIFIED"
        )
        val first = NumericalPracticeVariantRules.generate(variableTemplate, 1234L, 0).getOrThrow()
        val regenerated = NumericalPracticeVariantRules.generate(variableTemplate, 1234L, 1, first).getOrThrow()
        val resumed = NumericalPracticeVariantRules.generate(variableTemplate, 1234L, 1, first).getOrThrow()
        assertNotEquals(first.values, regenerated.values)
        assertNotEquals(first.answer, regenerated.answer, 0.0)
        assertEquals(regenerated.seed, resumed.seed)
        assertEquals(regenerated.values, resumed.values)
    }

    @Test fun numericalPracticeRejectsFreshValuesForFixedTemplate() {
        val fixedTemplate = NumericalTemplateEngine.Template(
            id = "practice-fixed", prompt = "Calculate {x}",
            variables = listOf(NumericalTemplateEngine.Variable("x", 4.0, 4.0)),
            answerExpression = "x + 1", authoringStatus = "VERIFIED"
        )
        val first = NumericalPracticeVariantRules.generate(fixedTemplate, 77L, 0).getOrThrow()
        val result = NumericalPracticeVariantRules.generate(fixedTemplate, 77L, 1, first)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message.orEmpty().contains("Increase its variable ranges"))
    }

    @Test fun numericalPracticeSeedIsStableAndGenerationSpecific() {
        val first = NumericalPracticeVariantRules.seedFor(99L, "template-a", 0)
        assertEquals(first, NumericalPracticeVariantRules.seedFor(99L, "template-a", 0))
        assertNotEquals(first, NumericalPracticeVariantRules.seedFor(99L, "template-a", 1))
        assertNotEquals(first, NumericalPracticeVariantRules.seedFor(99L, "template-b", 0))
    }

    @Test fun generatedAnswerGradingHonorsUnitsAndRejectsDimensionMismatch() {
        val template = NumericalTemplateEngine.Template(
            id = "units", prompt = "Convert {x}", variables = listOf(NumericalTemplateEngine.Variable("x", 5.0, 5.0, unit = "m")),
            answerExpression = "x", answerUnit = "m", absoluteTolerance = 0.0001
        )
        assertTrue(NumericalTemplateAttemptRules.isCorrect(template, "attempt", "q", "500 cm"))
        assertFalse(NumericalTemplateAttemptRules.isCorrect(template, "attempt", "q", "5 s"))
    }
}
