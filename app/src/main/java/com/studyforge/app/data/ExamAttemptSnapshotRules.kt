package com.studyforge.app.data

import org.json.JSONArray

/** Structural preflight for saved Exam history snapshots imported from JSON backups. */
object ExamAttemptSnapshotRules {
    fun validate(items: JSONArray): String? {
        val positions = mutableSetOf<Int>()
        val questionIds = mutableSetOf<String>()
        for (index in 0 until items.length()) {
            val item = items.optJSONObject(index)
                ?: return "Exam history item ${index + 1} is not an object"
            if (item.has("position")) {
                val position = item.optInt("position", -1)
                if (position < 1) return "Exam history item ${index + 1} has an invalid position"
                if (!positions.add(position)) return "Duplicate exam history position: $position"
            }
            val questionId = item.optString("questionId").trim()
            if (questionId.isNotEmpty() && !questionIds.add(questionId)) {
                return "Duplicate exam history question ID: $questionId"
            }
            for (field in listOf("earnedPoints", "possiblePoints")) {
                if (item.has(field) && !item.isNull(field)) {
                    val value = item.optDouble(field, Double.NaN)
                    if (!value.isFinite() || value < 0.0) return "Exam history item ${index + 1} has invalid $field"
                }
            }
            val parts = item.optJSONArray("parts") ?: continue
            val partIds = mutableSetOf<String>()
            for (partIndex in 0 until parts.length()) {
                val part = parts.optJSONObject(partIndex)
                    ?: return "Exam history item ${index + 1} has an invalid multipart record"
                val partId = part.optString("partId").trim()
                if (partId.isNotEmpty() && !partIds.add(partId)) {
                    return "Exam history item ${index + 1} has duplicate multipart ID: $partId"
                }
                for (field in listOf("automaticPoints", "awardedPoints", "possiblePoints")) {
                    if (part.has(field) && !part.isNull(field)) {
                        val value = part.optDouble(field, Double.NaN)
                        if (!value.isFinite() || value < 0.0) return "Exam history item ${index + 1} has invalid multipart $field"
                    }
                }
            }
        }
        return null
    }
}
