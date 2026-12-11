package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class NumericalTemplateEngineTest {
    private fun template() = NumericalTemplateEngine.Template(
        id = "speed-distance-v1",
        prompt = "A vehicle travels {distance} in {time}. Find its speed.",
        explanation = "Use speed = {distance} / {time}.",
        variables = listOf(
            NumericalTemplateEngine.Variable("distance", 100.0, 100.0, unit = "km"),
            NumericalTemplateEngine.Variable("time", 2.0, 2.0, unit = "h")
        ),
        constraints = listOf("time > 0", "distance >= 0"),
        answerExpression = "distance / time",
        answerUnit = "km/h",
        absoluteTolerance = 0.01
    )

    @Test fun sameSeedAndTemplateVersionReproduceExactVariant() {
        val t = template()
        val first = NumericalTemplateEngine.generate(t, 1234L).getOrThrow()
        val second = NumericalTemplateEngine.generate(t, 1234L).getOrThrow()
        assertEquals(first, second)
        assertEquals(50.0, first.answer, 0.0)
        assertTrue(first.prompt.contains("100 km"))
    }

    @Test fun renderedVariablePlaceholdersUseEachVariablesConfiguredDecimalPlaces() {
        val t = template().copy(
            prompt = "Distance {distance}; time {time}.",
            variables = listOf(
                NumericalTemplateEngine.Variable("distance", 12.0, 12.0, decimals = 2, unit = "km"),
                NumericalTemplateEngine.Variable("time", 3.0, 3.0, decimals = 1, unit = "h")
            )
        )
        val generated = NumericalTemplateEngine.generate(t, 1234L).getOrThrow()
        assertEquals("Distance 12.00 km; time 3.0 h.", generated.prompt)
    }

    @Test fun generatedPromptAndExplanationReplaceEveryDeclaredPlaceholder() {
        val generated = NumericalTemplateEngine.generate(template(), 1234L).getOrThrow()
        assertFalse(generated.prompt.contains("{distance}"))
        assertFalse(generated.prompt.contains("{time}"))
        assertFalse(generated.explanation.contains("{distance}"))
        assertFalse(generated.explanation.contains("{time}"))
        assertEquals("A vehicle travels 100 km in 2 h. Find its speed.", generated.prompt)
        assertTrue(generated.explanation.contains("100 km"))
        assertTrue(generated.explanation.contains("2 h"))
        assertTrue(generated.explanation.contains("100"))
        assertTrue(generated.explanation.contains("2"))
    }

    @Test fun constraintsRejectInvalidGeneratedVariant() {
        val t = template().copy(variables = listOf(
            NumericalTemplateEngine.Variable("distance", 1.0, 1.0),
            NumericalTemplateEngine.Variable("time", 0.0, 0.0)
        ))
        assertTrue(NumericalTemplateEngine.generate(t, 7L).isFailure)
    }

    @Test fun evaluatorSupportsArithmeticPrecedenceAndComparisons() {
        val t = template()
        val result = NumericalTemplateEngine.generate(t, 1L).getOrThrow()
        assertEquals(50.0, result.answer, 0.0)
        assertTrue(NumericalTemplateEngine.validate(t).valid)
    }


    @Test fun exponentiationUsesStandardPrecedenceAndRightAssociativity() {
        val base = template().copy(variables = emptyList(), constraints = emptyList(), answerUnit = "")
        fun answer(expression: String) = NumericalTemplateEngine.generate(
            base.copy(answerExpression = expression), 41L
        ).getOrThrow().answer

        assertEquals(-4.0, answer("-2^2"), 0.0)
        assertEquals(4.0, answer("(-2)^2"), 0.0)
        assertEquals(0.25, answer("2^-2"), 0.0)
        assertEquals(512.0, answer("2^3^2"), 0.0)
        assertEquals(-512.0, answer("-2^3^2"), 0.0)
    }


    @Test fun scientificNotationSupportsSignedExponentsAndRejectsMalformedLiterals() {
        val base = template().copy(variables = emptyList(), constraints = emptyList(), answerUnit = "")
        fun answer(expression: String) = NumericalTemplateEngine.generate(
            base.copy(answerExpression = expression), 42L
        ).getOrThrow().answer

        assertEquals(0.0015, answer("1.5e-3"), 0.0)
        assertEquals(20000.0, answer("2E+4"), 0.0)
        assertEquals(20000.0, answer("2e4"), 0.0)
        assertEquals(0.00025, answer("2.5e-4"), 0.0)
        assertEquals(1500.0, answer("1.5e3"), 0.0)
        assertTrue(NumericalTemplateEngine.generate(base.copy(answerExpression = "1e"), 42L).isFailure)
        assertTrue(NumericalTemplateEngine.generate(base.copy(answerExpression = "1e+"), 42L).isFailure)
    }

    @Test fun divisionByZeroAndUnknownVariablesFailSafely() {
        val t = template()
        assertTrue(NumericalTemplateEngine.generate(t.copy(answerExpression = "distance / (time - 2)"), 1L).isFailure)
        assertFalse(NumericalTemplateEngine.validate(t.copy(answerExpression = "secret + 1")).valid)
    }

    @Test fun unitConversionAndToleranceAreApplied() {
        val t = template()
        val variant = NumericalTemplateEngine.generate(t, 1L).getOrThrow()
        assertTrue(NumericalTemplateEngine.isCorrect(t, variant, "50000", "m/h"))
        assertFalse(NumericalTemplateEngine.isCorrect(t, variant, "51000", "m/h"))
        assertFalse(NumericalTemplateEngine.isCorrect(t, variant, "50", "kg"))
    }

    @Test fun distractorsAreStableDistinctAndAvoidAnswerTolerance() {
        val first = NumericalTemplateEngine.deterministicDistractors(42.0, 99L, 4, 0.01)
        val second = NumericalTemplateEngine.deterministicDistractors(42.0, 99L, 4, 0.01)
        assertEquals(first, second)
        assertEquals(4, first.toSet().size)
        assertTrue(first.all { kotlin.math.abs(it - 42.0) > 0.01 })
    }

    @Test fun numericalTemplateCodecRoundTripsAndAttachesToDedicatedContentBlock() {
        val original = template()
        val payload = NumericalTemplateCodec.encode(original)
        val decoded = NumericalTemplateCodec.decode(payload).getOrThrow()
        assertEquals(original, decoded)
        val block = NumericalTemplateCodec.toContentBlock("question-1", original)
        assertEquals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, block.kind)
        assertEquals(original, NumericalTemplateCodec.fromContentBlocks("question-1", listOf(block)).getOrThrow())
    }

    @Test fun numericalTemplateCodecAcceptsLegacyUppercaseKindAndAuthoringNormalizationPreservesCanonicalKind() {
        val original = template()
        val lower = NumericalTemplateCodec.toContentBlock("question-1", original)
        val legacyUppercase = lower.copy(kind = "NUMERICAL_TEMPLATE")

        assertEquals(original, NumericalTemplateCodec.fromContentBlocks("question-1", listOf(legacyUppercase)).getOrThrow())

        val normalized = QuestionAuthoringRules.normalizeBlocks("question-1", listOf(legacyUppercase)).single()
        assertEquals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, normalized.kind)
        assertEquals(original, NumericalTemplateCodec.fromContentBlocks("question-1", listOf(normalized)).getOrThrow())
    }

    @Test fun numericalTemplateKindMatchingTrimsLegacyWhitespaceAcrossCodecAndNormalization() {
        val original = template()
        val block = NumericalTemplateCodec.toContentBlock("question-1", original)
            .copy(kind = " \tNuMeRiCaL_TeMpLaTe\n ")

        assertTrue(NumericalTemplateCodec.isTemplateBlockKind(block.kind))
        assertEquals(original, NumericalTemplateCodec.fromContentBlocks("question-1", listOf(block)).getOrThrow())
        val normalized = QuestionAuthoringRules.normalizeBlocks("question-1", listOf(block)).single()
        assertEquals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, normalized.kind)
        assertEquals(original, NumericalTemplateCodec.fromContentBlocks("question-1", listOf(normalized)).getOrThrow())
    }

    @Test fun paddedNumericalKindKeepsLargePayloadDuringAuthoringNormalization() {
        val longPayload = "x".repeat(30_000)
        val normalized = QuestionAuthoringRules.normalizeBlocks(
            "question-1",
            listOf(QuestionContentBlockEntity("numerical", "question-1", 0, " \tNUMERICAL_TEMPLATE \n", longPayload))
        ).single()
        assertEquals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, normalized.kind)
        assertEquals(30_000, normalized.text.length)
    }

    @Test fun numericalTemplateCodecRejectsDuplicatePaddedTemplateBlocks() {
        val block = NumericalTemplateCodec.toContentBlock("question-1", template())
        val duplicate = block.copy(id = "duplicate", position = 1, kind = " NUMERICAL_TEMPLATE ")
        assertTrue(NumericalTemplateCodec.fromContentBlocks("question-1", listOf(block, duplicate)).isFailure)
    }

    @Test fun numericalTemplateNormalizationPreservesPayloadsAboveGenericBlockLimit() {
        val longPayload = "x".repeat(30_000)
        val normalized = QuestionAuthoringRules.normalizeBlocks(
            "question-1",
            listOf(QuestionContentBlockEntity("numerical", "question-1", 0, "NUMERICAL_TEMPLATE", longPayload))
        ).single()
        assertEquals(30_000, normalized.text.length)
    }

    @Test fun numericalTemplateCodecRejectsUnknownVersionsAndOversizedPayloads() {
        assertTrue(NumericalTemplateCodec.decode("{}").isFailure)
        assertTrue(NumericalTemplateCodec.decode("x".repeat(NumericalTemplateCodec.MAX_PAYLOAD_CHARS + 1)).isFailure)
    }

    @Test fun numericalTemplateCodecRejectsInvalidFormulaAndMissingTemplateBlock() {
        val invalid = template().copy(answerExpression = "system.exit(0)")
        assertTrue(runCatching { NumericalTemplateCodec.encode(invalid) }.isFailure)
        assertTrue(NumericalTemplateCodec.fromContentBlocks("question-1", emptyList()).isFailure)
    }

    @Test fun templateAuthoringStatusRoundTripsAndRejectsUnknownStatus() {
        val verified = template().copy(authoringStatus = "VERIFIED")
        assertEquals("VERIFIED", NumericalTemplateCodec.decode(NumericalTemplateCodec.encode(verified)).getOrThrow().authoringStatus)
        val legacyPayload = org.json.JSONObject(NumericalTemplateCodec.encode(template())).apply { remove("authoringStatus") }.toString()
        assertEquals("DRAFT", NumericalTemplateCodec.decode(legacyPayload).getOrThrow().authoringStatus)
        assertFalse(NumericalTemplateEngine.validate(template().copy(authoringStatus = "PUBLISHED")).valid)
    }

    @Test fun numericalExamEligibilityRequiresVerifiedDecodableTemplate() {
        val draft = template()
        val draftBlock = NumericalTemplateCodec.toContentBlock("exam-numerical", draft).copy(kind = "NUMERICAL_TEMPLATE")
        assertFalse(NumericalTemplateAttemptRules.isExamEligible("exam-numerical", listOf(draftBlock)))

        val verified = draft.copy(authoringStatus = "VERIFIED")
        val verifiedBlock = NumericalTemplateCodec.toContentBlock("exam-numerical", verified).copy(kind = "NUMERICAL_TEMPLATE")
        assertTrue(NumericalTemplateAttemptRules.isExamEligible("exam-numerical", listOf(verifiedBlock)))
    }

    @Test fun numericalAttemptGenerationRetriesConstraintRejectedSeedsDeterministically() {
        val constrained = NumericalTemplateEngine.Template(
            id = "high-value", prompt = "Calculate {x}.",
            variables = listOf(NumericalTemplateEngine.Variable("x", 0.0, 100.0)),
            constraints = listOf("x > 90"), answerExpression = "x"
        )
        val firstSeed = NumericalTemplateAttemptRules.seedFor("exam-eligibility", "retry-question")
        assertTrue(NumericalTemplateEngine.generate(constrained, firstSeed).isFailure)

        val first = NumericalTemplateAttemptRules.generate(constrained, "exam-eligibility", "retry-question").getOrThrow()
        val second = NumericalTemplateAttemptRules.generate(constrained, "exam-eligibility", "retry-question").getOrThrow()
        assertEquals(first, second)
        assertTrue(first.values.getValue("x") > 90.0)
        assertEquals(first.values.getValue("x"), first.answer, 0.0)
    }

    @Test fun numericalExamAttemptKeepsPromptAnswerAndChoicesOnOneRetriedSeed() {
        val constrained = NumericalTemplateEngine.Template(
            id = "exam-high-value", prompt = "Calculate {x}.",
            variables = listOf(NumericalTemplateEngine.Variable("x", 0.0, 100.0)),
            constraints = listOf("x > 90"), answerExpression = "x", answerUnit = "m/s",
            authoringStatus = "VERIFIED"
        )
        val firstSeed = NumericalTemplateAttemptRules.seedFor("exam-eligibility", "exam-mcq-retry")
        assertTrue(NumericalTemplateEngine.generateMultipleChoice(constrained, firstSeed).isFailure)

        val attempt = NumericalTemplateAttemptRules.generateExamAttempt(
            constrained, "exam-eligibility", "exam-mcq-retry"
        ).getOrThrow()
        val choices = requireNotNull(attempt.multipleChoice)
        assertEquals(choices.question, attempt.variant)
        assertTrue(attempt.variant.values.getValue("x") > 90.0)
        assertFalse(attempt.variant.prompt.contains("{x}"))
        assertEquals(1, choices.options.count { it.isCorrect })
        assertTrue(choices.options.single { it.isCorrect }.label.startsWith("${NumericalTemplateEngine.format(attempt.variant.answer, constrained.decimalPlaces, constrained.significantFigures)}"))
    }

    @Test fun numericalAttemptGenerationProducesSubstitutedPromptAndMatchingAnswer() {
        val verified = template().copy(
            variables = listOf(
                NumericalTemplateEngine.Variable("distance", 150.0, 150.0, 0, "m"),
                NumericalTemplateEngine.Variable("time", 10.0, 10.0, 0, "s")
            ), answerExpression = "distance / time", answerUnit = "m/s", authoringStatus = "VERIFIED"
        )
        val variant = NumericalTemplateAttemptRules.generate(verified, "exam-123", "exam-numerical").getOrThrow()
        assertFalse(variant.prompt.contains("{distance}"))
        assertFalse(variant.prompt.contains("{time}"))
        assertEquals(15.0, variant.answer, 0.0)
        assertEquals("m/s", variant.answerUnit)
        assertTrue(NumericalTemplateEngine.isCorrect(verified, variant, "15 m/s"))
        assertFalse(NumericalTemplateEngine.isCorrect(verified, variant, "10 m/s"))
    }

    @Test fun formattingSupportsFixedDecimalPlacesAndSignificantFigures() {
        assertEquals("12.35", NumericalTemplateEngine.format(12.345, 2, 0))
        assertEquals("12.00", NumericalTemplateEngine.format(12.0, 2, 0))
        assertEquals("1200", NumericalTemplateEngine.format(1234.0, 2, 2))
    }

    @Test fun generatedMcqIsStableUnitConsistentAndHasOneCorrectChoice() {
        val verified = template().copy(authoringStatus = "VERIFIED")
        val first = NumericalTemplateEngine.generateMultipleChoice(verified, 777L).getOrThrow()
        val second = NumericalTemplateEngine.generateMultipleChoice(verified, 777L).getOrThrow()
        assertEquals(first, second)
        assertEquals(4, first.options.size)
        assertEquals(1, first.options.count { it.isCorrect })
        assertEquals(first.correctIndex, first.options.indexOfFirst { it.isCorrect })
        assertTrue(first.options.all { it.label.endsWith("km/h") })
        assertEquals(4, first.options.map { it.label }.toSet().size)
        assertTrue(first.options.filterNot { it.isCorrect }.all { kotlin.math.abs(it.value - first.question.answer) > .01 })
    }

    @Test fun mcqFindsDistinctChoicesOutsideLargeToleranceBands() {
        val tiny = template().copy(
            decimalPlaces = 0, answerExpression = "0.01", absoluteTolerance = 1000.0
        )
        val generated = NumericalTemplateEngine.generateMultipleChoice(tiny, 9L).getOrThrow()
        assertEquals(4, generated.options.size)
        assertEquals(4, generated.options.map { it.label }.toSet().size)
        assertEquals(1, generated.options.count { it.isCorrect })
        assertTrue(generated.options.filterNot { it.isCorrect }.all {
            kotlin.math.abs(it.value - generated.question.answer) > tiny.absoluteTolerance
        })
    }

    @Test fun mcqFailsSafelyWhenFiniteFormattedChoicesCannotBeSeparated() {
        val impossible = template().copy(
            decimalPlaces = 0, answerExpression = "0.01", absoluteTolerance = Double.MAX_VALUE
        )
        assertTrue(NumericalTemplateEngine.generateMultipleChoice(impossible, 9L).isFailure)
    }

    @Test fun toleranceBoundaryAndEquivalentExpressionsAreHonored() {
        val t = template().copy(absoluteTolerance = 0.5, acceptedEquivalentExpressions = listOf("(distance * 5) / (time * 5)"))
        val variant = NumericalTemplateEngine.generate(t, 4L).getOrThrow()
        assertTrue(NumericalTemplateEngine.isCorrect(t, variant, "50.5"))
        assertFalse(NumericalTemplateEngine.isCorrect(t, variant, "50.5001"))
        assertTrue(NumericalTemplateEngine.isCorrect(t, variant, "50"))
    }


    @Test fun distractorsRemainDistinctForSmallAnswersAndLargeToleranceBands() {
        listOf(0.0, 0.01, 0.5, 0.9916, 1.0, 1.5, 10.0).forEachIndexed { index, answer ->
            val tolerance = if (index == 0) 2.0 else 0.001
            val values = NumericalTemplateEngine.deterministicDistractors(answer, 91L + index, 3, tolerance)
            assertEquals(3, values.toSet().size)
            assertTrue(values.all { kotlin.math.abs(it - answer) > tolerance })
        }
    }

    @Test fun physicsDerivedUnitsAndCommonAliasesConvertWithinTheirDimensions() {
        fun fixed(answer: Double, unit: String) = NumericalTemplateEngine.Template(
            id = "unit-${unit.hashCode()}", prompt = "Convert the quantity.",
            variables = emptyList(), answerExpression = answer.toString(), answerUnit = unit,
            absoluteTolerance = 1e-9
        )
        fun correct(answer: Double, target: String, response: String) =
            NumericalTemplateEngine.isCorrect(fixed(answer, target), NumericalTemplateEngine.generate(fixed(answer, target), 1L).getOrThrow(), response)

        assertTrue(correct(10.0, "N", "0.01 kN"))
        assertTrue(correct(1.0, "J", "1000 mJ"))
        assertTrue(correct(1e6, "J", "1 MJ"))
        assertTrue(correct(1000.0, "W", "1 kW"))
        assertTrue(correct(1.0, "W", "1000 mW"))
        assertTrue(correct(1e6, "W", "1 MW"))
        assertTrue(correct(2.0, "m²", "20000 cm²"))
        assertTrue(correct(1000.0, "kg/m³", "1 g/cm³"))
        assertTrue(correct(1.0, "V", "1000 mV"))
        assertTrue(correct(1000.0, "Pa", "1 kpa"))
        assertTrue(correct(1000.0, "J", "1 kj"))
        assertTrue(correct(300.0, "K", "300 k"))
        assertTrue(correct(1.0, "C", "1000000 µC"))
        assertTrue(correct(Math.PI, "rad", "180 degree"))
        assertTrue(correct(1.0, "T", "1000 mT"))
        assertFalse(correct(1.0, "N", "1 J"))
        assertFalse(correct(1.0, "m", "1 M"))
        assertFalse(correct(1.0, "K", "1 °C"))
    }

    @Test fun numericalTemplateGenerationAndMcqRemainValidAcrossLargeSeedSweep() {
        val physics = NumericalTemplateEngine.Template(
            id = "force-sweep", prompt = "A body of mass {mass} kg accelerates at {acceleration} m/s². Find force.",
            explanation = "Use F = ma = {mass} × {acceleration}.",
            variables = listOf(
                NumericalTemplateEngine.Variable("mass", 0.5, 25.0, decimals = 2, unit = "kg"),
                NumericalTemplateEngine.Variable("acceleration", 0.1, 15.0, decimals = 2, unit = "m/s²")
            ),
            constraints = listOf("mass > 0", "acceleration > 0"),
            answerExpression = "mass * acceleration", answerUnit = "N",
            absoluteTolerance = 0.001, decimalPlaces = 2, significantFigures = 0,
            authoringStatus = "VERIFIED"
        )
        repeat(1_000) { index ->
            val seed = index.toLong() * 104729L - 500L
            val variant = NumericalTemplateEngine.generate(physics, seed).getOrThrow()
            assertTrue(variant.values.getValue("mass") in 0.5..25.0)
            assertTrue(variant.values.getValue("acceleration") in 0.1..15.0)
            assertTrue(variant.answer.isFinite() && variant.answer > 0.0)
            assertFalse(variant.prompt.contains("{mass}"))
            val choices = NumericalTemplateEngine.generateMultipleChoice(physics, seed).getOrThrow()
            assertEquals(4, choices.options.map { it.label }.toSet().size)
            assertEquals(1, choices.options.count { it.isCorrect })
            assertEquals(choices.correctIndex, choices.options.indexOfFirst { it.isCorrect })
        }
    }

    @Test fun constraintFailuresRemainExplicitAndFormattingIsDeterministic() {
        val invalid = template().copy(constraints = listOf("time < 0"))
        assertTrue(NumericalTemplateEngine.generate(invalid, 123L).isFailure)
        assertEquals("0.00123", NumericalTemplateEngine.format(0.001234, 5, 0))
        assertEquals("1200", NumericalTemplateEngine.format(1234.0, 2, 2))
    }

}
