package com.studyforge.app.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExamAttemptSnapshotRulesTest {
    @Test fun acceptsCurrentAdvancedExamSnapshotShape() {
        val items = JSONArray().put(JSONObject()
            .put("position", 1).put("questionId", "q1").put("earnedPoints", 2.0).put("possiblePoints", 3.0)
            .put("parts", JSONArray().put(JSONObject().put("partId", "p1")
                .put("automaticPoints", 1.0).put("awardedPoints", 1.5).put("possiblePoints", 2.0))))
        assertNull(ExamAttemptSnapshotRules.validate(items))
    }
    @Test fun rejectsNonObjectHistoryItems() {
        assertEquals("Exam history item 1 is not an object", ExamAttemptSnapshotRules.validate(JSONArray().put("bad")))
    }
    @Test fun rejectsDuplicatePositionsAndQuestionIds() {
        val duplicatePositions = JSONArray().put(JSONObject().put("position", 1)).put(JSONObject().put("position", 1))
        assertEquals("Duplicate exam history position: 1", ExamAttemptSnapshotRules.validate(duplicatePositions))
        val duplicateQuestions = JSONArray().put(JSONObject().put("questionId", "q1")).put(JSONObject().put("questionId", "q1"))
        assertEquals("Duplicate exam history question ID: q1", ExamAttemptSnapshotRules.validate(duplicateQuestions))
    }
    @Test fun rejectsInvalidPointValuesAndDuplicateMultipartIds() {
        val invalid = JSONArray().put(JSONObject().put("earnedPoints", -1.0))
        assertEquals("Exam history item 1 has invalid earnedPoints", ExamAttemptSnapshotRules.validate(invalid))
        val duplicateParts = JSONArray().put(JSONObject().put("parts", JSONArray()
            .put(JSONObject().put("partId", "p1")).put(JSONObject().put("partId", "p1"))))
        assertEquals("Exam history item 1 has duplicate multipart ID: p1", ExamAttemptSnapshotRules.validate(duplicateParts))
    }

    @Test fun rejectsCoercedOrFractionalPositionAndPointFields() {
        val stringPosition = JSONArray().put(JSONObject().put("position", "1"))
        assertEquals("Exam history item 1 has an invalid position", ExamAttemptSnapshotRules.validate(stringPosition))
        val fractionalPosition = JSONArray().put(JSONObject().put("position", 1.5))
        assertEquals("Exam history item 1 has an invalid position", ExamAttemptSnapshotRules.validate(fractionalPosition))
        val stringPoints = JSONArray().put(JSONObject().put("earnedPoints", "2"))
        assertEquals("Exam history item 1 has invalid earnedPoints", ExamAttemptSnapshotRules.validate(stringPoints))
    }

    @Test fun rejectsInvalidStatusAndWrongTypedHistoryFields() {
        val invalidStatus = JSONArray().put(JSONObject().put("answerStatus", "PARTIAL"))
        assertEquals("Exam history item 1 has an invalid answer status", ExamAttemptSnapshotRules.validate(invalidStatus))
        val wrongBoolean = JSONArray().put(JSONObject().put("marked", "true"))
        assertEquals("Exam history item 1 has an invalid Boolean field", ExamAttemptSnapshotRules.validate(wrongBoolean))
        val wrongText = JSONArray().put(JSONObject().put("prompt", 42))
        assertEquals("Exam history item 1 has an invalid text field", ExamAttemptSnapshotRules.validate(wrongText))
    }

    @Test fun rejectsMalformedMultipartFieldsAndImpossibleAwards() {
        val wrongPartsType = JSONArray().put(JSONObject().put("parts", "[]"))
        assertEquals("Exam history item 1 has an invalid multipart record", ExamAttemptSnapshotRules.validate(wrongPartsType))
        val wrongStatus = JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("status", "PARTIAL"))))
        assertEquals("Exam history item 1 has an invalid multipart status", ExamAttemptSnapshotRules.validate(wrongStatus))
        val overAward = JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject()
            .put("awardedPoints", 3.0).put("possiblePoints", 2.0))))
        assertEquals("Exam history item 1 has multipart awarded points above possible points", ExamAttemptSnapshotRules.validate(overAward))
    }

    @Test fun acceptsLegacyHistoryWithAbsentOptionalFieldsAndCurrentMultipartStatuses() {
        val legacy = JSONArray().put(JSONObject().put("prompt", "Old question"))
        assertNull(ExamAttemptSnapshotRules.validate(legacy))
        val current = JSONArray().put(JSONObject().put("answerStatus", "CORRECT").put("parts", JSONArray().put(JSONObject()
            .put("partId", "p1").put("status", "MANUALLY_AWARDED").put("manualMarked", true)
            .put("automaticPoints", 1.0).put("awardedPoints", 1.5).put("possiblePoints", 2.0))))
        assertNull(ExamAttemptSnapshotRules.validate(current))
    }

    private fun numericalAttemptSnapshot() = ExamAttemptHistoryRules.numericalAttemptSnapshot(
        NumericalTemplateEngine.Template(
            id = "template-1", version = 2, prompt = "Find {x}.",
            variables = listOf(NumericalTemplateEngine.Variable("x", 1.0, 5.0)),
            answerExpression = "x*2", absoluteTolerance = 0.01, relativeTolerance = 0.001,
            authoringStatus = "VERIFIED"
        ),
        NumericalTemplateEngine.Variant(
            templateId = "template-1", templateVersion = 2, seed = 44L,
            values = mapOf("x" to 3.0), answer = 6.0, prompt = "Find 3.",
            explanation = "Double x.", answerUnit = ""
        ),
        null
    )

    @Test fun acceptsSelfContainedNumericalAttemptHistory() {
        val items = JSONArray().put(JSONObject().put("position", 1).put("questionId", "q1")
            .put("numericalAttempt", numericalAttemptSnapshot()))
        assertNull(ExamAttemptSnapshotRules.validate(items))
    }

    @Test fun acceptsExplicitNullNumericalSnapshotForNonNumericalQuestion() {
        val items = JSONArray().put(JSONObject().put("questionType", "MCQ").put("numericalAttempt", JSONObject.NULL))
        assertNull(ExamAttemptSnapshotRules.validate(items))
    }

    @Test fun rejectsMalformedPresentNumericalAttemptHistory() {
        val incomplete = JSONObject().put("snapshotVersion", 1).put("templateId", "template-1")
        val items = JSONArray().put(JSONObject().put("numericalAttempt", incomplete))
        assertEquals("Exam history item 1 has an incomplete Numerical attempt snapshot", ExamAttemptSnapshotRules.validate(items))
        val wrongType = JSONArray().put(JSONObject().put("numericalAttempt", "not-an-object"))
        assertEquals("Exam history item 1 has an invalid Numerical attempt snapshot", ExamAttemptSnapshotRules.validate(wrongType))
    }

    @Test fun acceptsLegacySnapshotsWithoutOptionalIdentityFields() {
        assertNull(ExamAttemptSnapshotRules.validate(JSONArray().put(JSONObject().put("prompt", "Old question"))))
    }
}
