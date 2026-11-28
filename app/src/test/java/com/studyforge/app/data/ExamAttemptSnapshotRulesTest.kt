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
    @Test fun acceptsLegacySnapshotsWithoutOptionalIdentityFields() {
        assertNull(ExamAttemptSnapshotRules.validate(JSONArray().put(JSONObject().put("prompt", "Old question"))))
    }
}
