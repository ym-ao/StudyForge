package com.studyforge.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.math.BigDecimal

/** Structural preflight for saved Exam history snapshots imported from JSON backups. */
object ExamAttemptSnapshotRules {
    private fun exactLong(value: Any?): Long? {
        if (value !is Number) return null
        return runCatching { BigDecimal(value.toString()).longValueExact() }.getOrNull()
    }

    private fun optionalString(item: JSONObject, field: String): Boolean =
        !item.has(field) || item.isNull(field) || item.opt(field) is String

    private fun optionalBoolean(item: JSONObject, field: String): Boolean =
        !item.has(field) || item.isNull(field) || item.opt(field) is Boolean

    private fun optionalNonNegativeNumber(item: JSONObject, field: String): Boolean {
        if (!item.has(field) || item.isNull(field)) return true
        val value = item.opt(field) as? Number ?: return false
        return value.toDouble().isFinite() && value.toDouble() >= 0.0
    }

    fun validate(items: JSONArray): String? {
        val positions = mutableSetOf<Long>()
        val questionIds = mutableSetOf<String>()
        for (index in 0 until items.length()) {
            val item = items.optJSONObject(index)
                ?: return "Exam history item ${index + 1} is not an object"

            if (!optionalString(item, "questionId") || !optionalString(item, "questionType") ||
                !optionalString(item, "prompt") || !optionalString(item, "response") ||
                !optionalString(item, "correctAnswer") || !optionalString(item, "answerStatus") ||
                !optionalString(item, "responseEncoded") || !optionalString(item, "correctAnswerEncoded") ||
                !optionalString(item, "optionsJson")) {
                return "Exam history item ${index + 1} has an invalid text field"
            }
            if (!optionalBoolean(item, "answered") || !optionalBoolean(item, "marked")) {
                return "Exam history item ${index + 1} has an invalid Boolean field"
            }
            if (item.has("position") && !item.isNull("position")) {
                val position = exactLong(item.opt("position"))
                    ?: return "Exam history item ${index + 1} has an invalid position"
                if (position < 1L || position > Int.MAX_VALUE) return "Exam history item ${index + 1} has an invalid position"
                if (!positions.add(position)) return "Duplicate exam history position: $position"
            }
            val questionId = item.optString("questionId").trim()
            if (questionId.isNotEmpty() && !questionIds.add(questionId)) {
                return "Duplicate exam history question ID: $questionId"
            }
            for (field in listOf("earnedPoints", "possiblePoints")) {
                if (!optionalNonNegativeNumber(item, field)) return "Exam history item ${index + 1} has invalid $field"
            }
            if (item.has("answerStatus") && !item.isNull("answerStatus") &&
                item.optString("answerStatus") !in ExamResponseStatusRules.Status.values().map { it.name }) {
                return "Exam history item ${index + 1} has an invalid answer status"
            }
            if (item.has("numericalAttempt") && !item.isNull("numericalAttempt")) {
                val numericalAttempt = item.optJSONObject("numericalAttempt")
                    ?: return "Exam history item ${index + 1} has an invalid Numerical attempt snapshot"
                if (!ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(numericalAttempt)) {
                    return "Exam history item ${index + 1} has an incomplete Numerical attempt snapshot"
                }
            }
            if (item.has("parts") && !item.isNull("parts") && item.optJSONArray("parts") == null) {
                return "Exam history item ${index + 1} has an invalid multipart record"
            }
            val parts = item.optJSONArray("parts") ?: continue
            val partIds = mutableSetOf<String>()
            for (partIndex in 0 until parts.length()) {
                val part = parts.optJSONObject(partIndex)
                    ?: return "Exam history item ${index + 1} has an invalid multipart record"
                if (!optionalString(part, "partId") || !optionalString(part, "prompt") ||
                    !optionalString(part, "response") || !optionalString(part, "correctAnswer") ||
                    !optionalString(part, "status") || !optionalBoolean(part, "manualMarked")) {
                    return "Exam history item ${index + 1} has an invalid multipart field"
                }
                val partId = part.optString("partId").trim()
                if (partId.isNotEmpty() && !partIds.add(partId)) {
                    return "Exam history item ${index + 1} has duplicate multipart ID: $partId"
                }
                for (field in listOf("automaticPoints", "awardedPoints", "possiblePoints")) {
                    if (!optionalNonNegativeNumber(part, field)) {
                        return "Exam history item ${index + 1} has invalid multipart $field"
                    }
                }
                if (part.has("status") && !part.isNull("status") &&
                    part.optString("status") !in MultipartExamRules.PartStatus.values().map { it.name }) {
                    return "Exam history item ${index + 1} has an invalid multipart status"
                }
                val awarded = part.opt("awardedPoints") as? Number
                val possible = part.opt("possiblePoints") as? Number
                if (awarded != null && possible != null && awarded.toDouble() > possible.toDouble()) {
                    return "Exam history item ${index + 1} has multipart awarded points above possible points"
                }
            }
        }
        return null
    }
}
