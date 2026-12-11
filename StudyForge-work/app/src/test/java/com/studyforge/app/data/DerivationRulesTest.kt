package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class DerivationRulesTest {
    @Test fun parsesLegacyThreeColumnStepsWithoutChangingTheirMeaning() {
        val steps = DerivationRules.parse("Start|x + 1 = 3|Subtract one")
        assertEquals(1, steps.size)
        assertEquals("Start", steps[0].title)
        assertEquals("x + 1 = 3", steps[0].equation)
        assertEquals("Subtract one", steps[0].explanation)
        assertTrue(steps[0].acceptedAnswers.isEmpty())
    }

    @Test fun parsesOptionalAcceptedAlternatives() {
        val step = DerivationRules.parse("Simplify|x=2|Divide by two|x = 2;2 = x").single()
        assertEquals(listOf("x = 2", "2 = x"), step.acceptedAnswers)
        assertTrue(DerivationRules.isAccepted(step, "2 = x"))
    }

    @Test fun parsesOptionalHintWithoutBreakingLegacyAlternatives() {
        val step = DerivationRules.parse("Rearrange|2x=8|Divide both sides|x=4;4=x|Divide both sides by the coefficient of x").single()
        assertEquals(listOf("x=4", "4=x"), step.acceptedAnswers)
        assertEquals("Divide both sides by the coefficient of x", step.hint)
        assertNull(DerivationRules.validate(listOf(step)))
    }

    @Test fun validatesHintLength() {
        val step = DerivationRules.Step("t", "x=1", "", hint = "h".repeat(1001))
        assertTrue(DerivationRules.validate(listOf(step))!!.contains("too long"))
    }

    @Test fun answerComparisonNormalizesWhitespaceAndCommonLatexWrappersOnly() {
        val step = DerivationRules.parse("Result|\\left(x+1\\right)=3| |x + 1 = 3").single()
        assertTrue(DerivationRules.isAccepted(step, "(x+1)=3"))
        assertFalse(DerivationRules.isAccepted(step, "x = 2"))
        assertFalse(DerivationRules.isAccepted(step, "   "))
    }

    @Test fun structuredEditorSerializationRoundTripsAllFiveFieldsAndOrder() {
        val original = listOf(
            DerivationRules.Step("Start", "x+1=3", "Set up the equation", listOf("3=x+1", "x = 2"), "Identify the unknown"),
            DerivationRules.Step("Solve", "x=2", "Subtract one", hint = "Keep both sides balanced")
        )
        val restored = DerivationRules.parse(DerivationRules.serialize(original))
        assertEquals(original, restored)
    }

    @Test fun structuredEditorSerializationKeepsLegacyThreeFieldReadersCompatible() {
        val encoded = DerivationRules.serialize(listOf(DerivationRules.Step("Start", "F=ma", "Use Newton's second law")))
        val restored = DerivationRules.parse(encoded).single()
        assertEquals("Start", restored.title)
        assertEquals("F=ma", restored.equation)
        assertEquals("Use Newton's second law", restored.explanation)
    }

    @Test fun structuredEditorRoundTripsPipeAndBrokenBarCharacters() {
        val original = listOf(
            DerivationRules.Step("Read | interpret", "x¦y = 4", "Keep | both sides balanced", listOf("x¦y=4"), "Use the | symbol carefully")
        )
        assertEquals(original, DerivationRules.parse(DerivationRules.serialize(original)))
    }

    @Test fun strictSourceValidationRejectsMalformedLineEvenWhenOtherStepsAreValid() {
        val mixed = "Start|F=ma|State the law\nthis line has no delimiter\nSolve|a=F/m|Rearrange"
        assertTrue(DerivationRules.validateSource(mixed)!!.contains("line 2"))
        assertNull(DerivationRules.validateSource("Start|F=ma|State the law\nSolve|a=F/m|Rearrange"))
    }

    @Test fun validatesAlternativeCountAndLength() {
        val tooMany = DerivationRules.parse("t|x=1||" + (1..13).joinToString(";") { "x=$it" })
        assertEquals(13, tooMany.single().acceptedAnswers.size)
        assertTrue(DerivationRules.validate(tooMany)!!.contains("12"))
        val tooLong = DerivationRules.Step("t", "x=1", "", listOf("x".repeat(2001)))
        assertTrue(DerivationRules.validate(listOf(tooLong))!!.contains("too long"))
    }
}
