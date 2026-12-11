package com.studyforge.app.data

import org.json.JSONArray
import org.json.JSONObject

/** Migration-free diagram-label payload rules. Coordinates are normalized percentages (0..100). */
object ImageOcclusionRules {
    data class Region(val id: String, val x: Double, val y: Double, val width: Double, val height: Double, val label: String)
    data class Validation(val regions: List<Region>, val error: String?)
    enum class RegionStatus { UNANSWERED, CORRECT, INCORRECT }
    data class RegionResult(val region: Region, val submittedLabel: String, val status: RegionStatus)
    data class Overlap(val firstId: String, val secondId: String, val areaPercent: Double)

    /** Authoring rows: id|x|y|width|height|correct label. */
    fun parseRows(lines: Collection<String>): Validation {
        val rows = lines.map { it.trim() }.filter { it.isNotBlank() }
        val regions = rows.mapNotNull { row ->
            val p = row.split('|', limit = 6)
            if (p.size != 6) null else {
                val x = p[1].trim().toDoubleOrNull()
                val y = p[2].trim().toDoubleOrNull()
                val w = p[3].trim().toDoubleOrNull()
                val h = p[4].trim().toDoubleOrNull()
                if (x == null || y == null || w == null || h == null) null
                else Region(p[0].trim(), x, y, w, h, p[5].trim())
            }
        }
        val error = when {
            rows.isEmpty() -> "Add at least one diagram region."
            rows.size > 100 -> "A diagram can contain at most 100 regions."
            regions.size != rows.size -> "Each region must use id|x|y|width|height|label with numeric coordinates."
            regions.any { it.id.isBlank() || it.id.length > 30 || it.label.isBlank() || it.label.length > 200 } -> "Every region needs an ID (up to 30 characters) and a label (up to 200 characters)."
            regions.any { !it.x.isFinite() || !it.y.isFinite() || !it.width.isFinite() || !it.height.isFinite() } -> "Region coordinates must be finite numbers."
            regions.map { it.id }.distinct().size != regions.size -> "Region IDs must be unique."
            regions.any { it.x !in 0.0..100.0 || it.y !in 0.0..100.0 || it.width <= 0.0 || it.height <= 0.0 || it.width > 100.0 || it.height > 100.0 || it.x + it.width > 100.0 || it.y + it.height > 100.0 } -> "Region rectangles must fit inside the image using coordinates from 0 to 100."
            else -> null
        }
        return Validation(regions, error)
    }

    /**
     * Reports positive-area rectangle intersections in authored order. Touching edges are
     * not overlaps. Overlap is diagnostic only: intentionally layered masks remain valid.
     */
    fun findOverlaps(regions: List<Region>): List<Overlap> {
        if (regions.size < 2) return emptyList()
        val result = mutableListOf<Overlap>()
        for (i in 0 until regions.lastIndex) {
            val first = regions[i]
            val firstRight = first.x + first.width
            val firstBottom = first.y + first.height
            for (j in i + 1 until regions.size) {
                val second = regions[j]
                val overlapWidth = minOf(firstRight, second.x + second.width) - maxOf(first.x, second.x)
                val overlapHeight = minOf(firstBottom, second.y + second.height) - maxOf(first.y, second.y)
                if (overlapWidth > 0.0 && overlapHeight > 0.0) {
                    result += Overlap(first.id, second.id, overlapWidth * overlapHeight / 100.0)
                }
            }
        }
        return result
    }

    fun encodeRegions(regions: Collection<Region>): String = JSONArray().apply {
        regions.forEach { r -> put(JSONObject().put("id", r.id).put("x", r.x).put("y", r.y).put("width", r.width).put("height", r.height).put("label", r.label)) }
    }.toString()

    fun decodeRegions(encoded: String): List<Region> = runCatching {
        val a = JSONArray(encoded)
        (0 until a.length()).map { i -> a.getJSONObject(i).let { o -> Region(o.optString("id"), o.optDouble("x", -1.0), o.optDouble("y", -1.0), o.optDouble("width", -1.0), o.optDouble("height", -1.0), o.optString("label")) } }
    }.getOrDefault(emptyList())

    fun encodeResponse(values: Map<String, String>): String = JSONObject(values.toSortedMap()).toString()
    fun decodeResponse(encoded: String): Map<String, String> = runCatching {
        val o = JSONObject(encoded); buildMap { o.keys().forEach { put(it, o.optString(it)) } }
    }.getOrDefault(emptyMap())

    fun validate(regionsJson: String, correctJson: String): String? {
        val regions = decodeRegions(regionsJson)
        val validation = parseRows(regions.map { "${it.id}|${it.x}|${it.y}|${it.width}|${it.height}|${it.label}" })
        val correct = decodeResponse(correctJson)
        return when {
            validation.error != null -> validation.error
            correct.keys != regions.map { it.id }.toSet() -> "Every region must have exactly one saved correct label."
            correct.values.any(String::isBlank) -> "Region labels cannot be blank."
            regions.any { correct[it.id] != it.label } -> "The answer labels must match the region definitions."
            else -> null
        }
    }

    fun hasCompleteResponse(regionsJson: String, responseJson: String): Boolean {
        val ids = decodeRegions(regionsJson).map { it.id }.toSet()
        val response = decodeResponse(responseJson)
        return ids.isNotEmpty() && response.keys == ids && response.values.all(String::isNotBlank)
    }

    /** A response is attempted once every authored region has a nonblank answer.
     * Extra/unknown IDs remain an incorrect response rather than making it unanswered;
     * isCorrect still requires an exact region-ID set.
     */
    fun hasAllRegionsAnswered(regionsJson: String, responseJson: String): Boolean {
        val ids = decodeRegions(regionsJson).map { it.id }.toSet()
        val response = decodeResponse(responseJson)
        return ids.isNotEmpty() && response.keys.containsAll(ids) &&
            ids.all { !response[it].isNullOrBlank() }
    }

    /** Normalize accidental leading, trailing, and repeated whitespace without changing case. */
    private fun normalizeLabel(value: String): String = value.trim().replace(Regex("\\s+"), " ")

    /** Per-region feedback is derived from canonical region definitions and saved response. */
    fun gradeRegions(regionsJson: String, responseJson: String): List<RegionResult> {
        val response = decodeResponse(responseJson)
        return decodeRegions(regionsJson).map { region ->
            val submitted = response[region.id].orEmpty()
            val status = when {
                normalizeLabel(submitted).isEmpty() -> RegionStatus.UNANSWERED
                normalizeLabel(submitted) == normalizeLabel(region.label) -> RegionStatus.CORRECT
                else -> RegionStatus.INCORRECT
            }
            RegionResult(region, submitted, status)
        }
    }

    /** Labels ignore whitespace-only differences, but remain case-sensitive (e.g. DNA vs Dna). */
    fun isCorrect(correctJson: String, responseJson: String): Boolean {
        val correct = decodeResponse(correctJson)
        val response = decodeResponse(responseJson)
        return correct.isNotEmpty() && correct.keys == response.keys &&
            correct.all { (id, label) -> normalizeLabel(label).isNotEmpty() && normalizeLabel(label) == normalizeLabel(response[id].orEmpty()) }
    }
}
