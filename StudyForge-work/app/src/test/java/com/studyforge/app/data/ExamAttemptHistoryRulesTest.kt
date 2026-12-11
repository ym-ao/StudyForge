package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.json.JSONArray

class ExamAttemptHistoryRulesTest {
    private fun template() = NumericalTemplateEngine.Template(
        id = "physics-work", version = 3, prompt = "Calculate work when F={force} and d={distance}.",
        explanation = "Multiply force by displacement.",
        variables = listOf(
            NumericalTemplateEngine.Variable("force", 2.0, 8.0, unit = "N"),
            NumericalTemplateEngine.Variable("distance", 1.0, 5.0, unit = "m")
        ),
        answerExpression = "force*distance", answerUnit = "J", absoluteTolerance = 0.01,
        relativeTolerance = 0.001, decimalPlaces = 2, authoringStatus = "VERIFIED"
    )

    private fun variant() = NumericalTemplateEngine.Variant(
        templateId = "physics-work", templateVersion = 3, seed = 81234L,
        values = mapOf("force" to 4.0, "distance" to 3.0), answer = 12.0,
        prompt = "Calculate work when F=4 N and d=3 m.",
        explanation = "Multiply force by displacement.", answerUnit = "J"
    )

    @Test fun snapshotRetainsExactGeneratedValuesAndGradingContext() {
        val snapshot = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
        assertTrue(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(snapshot))
        assertEquals(1, snapshot.getInt("snapshotVersion"))
        assertEquals("physics-work", snapshot.getString("templateId"))
        assertEquals(3, snapshot.getInt("templateVersion"))
        assertEquals(81234L, snapshot.getLong("seed"))
        assertEquals(4.0, snapshot.getJSONObject("values").getDouble("force"), 0.0)
        assertEquals(3.0, snapshot.getJSONObject("values").getDouble("distance"), 0.0)
        assertEquals(12.0, snapshot.getDouble("answerValue"), 0.0)
        assertEquals("12.00 J", snapshot.getString("answerDisplay"))
        assertEquals(0.01, snapshot.getDouble("absoluteTolerance"), 0.0)
        assertEquals(0.001, snapshot.getDouble("relativeTolerance"), 0.0)
    }

    @Test fun snapshotRetainsGeneratedChoiceLabelsAndSingleCorrectChoice() {
        val variant = variant()
        val choices = NumericalTemplateEngine.MultipleChoiceVariant(
            question = variant,
            options = listOf(
                NumericalTemplateEngine.MultipleChoiceOption(10.0, "10 J", false),
                NumericalTemplateEngine.MultipleChoiceOption(12.0, "12 J", true),
                NumericalTemplateEngine.MultipleChoiceOption(14.0, "14 J", false)
            ), correctIndex = 1
        )
        val snapshot = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant, choices)
        assertTrue(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(snapshot))
        assertEquals(3, snapshot.getJSONArray("choices").length())
        assertEquals("12 J", snapshot.getJSONArray("choices").getJSONObject(1).getString("label"))
        assertTrue(snapshot.getJSONArray("choices").getJSONObject(1).getBoolean("correct"))
    }

    @Test fun malformedOrMismatchedAttemptCannotBePersistedAsValidHistory() {
        val malformed = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
        malformed.put("answerValue", "not-a-number")
        assertFalse(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(malformed))
        val mismatched = variant().copy(templateVersion = 2)
        assertThrows(IllegalArgumentException::class.java) {
            ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), mismatched, null)
        }
        val wrongChoiceIndex = NumericalTemplateEngine.MultipleChoiceVariant(
            question = variant(),
            options = listOf(
                NumericalTemplateEngine.MultipleChoiceOption(10.0, "10 J", false),
                NumericalTemplateEngine.MultipleChoiceOption(12.0, "12 J", true)
            ), correctIndex = 0
        )
        assertThrows(IllegalArgumentException::class.java) {
            ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), wrongChoiceIndex)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ExamAttemptHistoryRules.numericalAttemptSnapshot(template().copy(relativeTolerance = 2.0), variant(), null)
        }
    }
    @Test fun structuralValidatorRejectsMalformedChoiceSetsAndCoercedFieldTypes() {
        val oneChoice = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
            .put("choices", JSONArray().put(org.json.JSONObject()
                .put("label", "12 J").put("value", 12.0).put("correct", true)))
        assertFalse(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(oneChoice))

        val duplicateLabels = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
            .put("choices", JSONArray()
                .put(org.json.JSONObject().put("label", "12 J").put("value", 10.0).put("correct", false))
                .put(org.json.JSONObject().put("label", " 12 j ").put("value", 12.0).put("correct", true)))
        assertFalse(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(duplicateLabels))

        val stringBoolean = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
            .put("choices", JSONArray()
                .put(org.json.JSONObject().put("label", "10 J").put("value", 10.0).put("correct", "false"))
                .put(org.json.JSONObject().put("label", "12 J").put("value", 12.0).put("correct", true)))
        assertFalse(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(stringBoolean))

        val missingUnit = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
            .put("answerUnit", org.json.JSONObject.NULL)
        assertFalse(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(missingUnit))
    }

    @Test fun numericEntrySnapshotAndEmptyVariableMapRemainValid() {
        val numericEntry = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
        assertTrue(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(numericEntry))

        val noVariableTemplate = template().copy(
            prompt = "Calculate pi.", variables = emptyList(), answerExpression = "pi"
        )
        val noVariableVariant = NumericalTemplateEngine.generate(noVariableTemplate, 9L).getOrThrow()
        val noVariableSnapshot = ExamAttemptHistoryRules.numericalAttemptSnapshot(
            noVariableTemplate, noVariableVariant, null
        )
        assertTrue(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(noVariableSnapshot))
    }

    @Test fun structuralValidatorRejectsFractionalSeedAndOversizedVariableMap() {
        val fractionalSeed = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
            .put("seed", 12.5)
        assertFalse(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(fractionalSeed))

        val tooManyValues = org.json.JSONObject()
        repeat(33) { tooManyValues.put("v$it", it.toDouble()) }
        val oversized = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
            .put("values", tooManyValues)
        assertFalse(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(oversized))

        val overflowingPrecision = ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant(), null)
            .put("decimalPlaces", 4_294_967_298L)
        assertFalse(ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(overflowingPrecision))
    }

    @Test fun snapshotRejectsMissingOrUnexpectedGeneratedVariables() {
        assertThrows(IllegalArgumentException::class.java) {
            ExamAttemptHistoryRules.numericalAttemptSnapshot(
                template(), variant().copy(values = mapOf("force" to 4.0)), null
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            ExamAttemptHistoryRules.numericalAttemptSnapshot(
                template(), variant().copy(values = mapOf("force" to 4.0, "distance" to 3.0, "extra" to 1.0)), null
            )
        }
    }

    @Test fun snapshotRejectsInvalidTemplateMetadataAndMismatchedAnswerUnit() {
        assertThrows(IllegalArgumentException::class.java) {
            ExamAttemptHistoryRules.numericalAttemptSnapshot(template().copy(version = 0), variant().copy(templateVersion = 0), null)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant().copy(answerUnit = "kJ"), null)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ExamAttemptHistoryRules.numericalAttemptSnapshot(template(), variant().copy(prompt = " "), null)
        }
    }

}
