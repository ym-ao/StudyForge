package com.studyforge.app.data

import org.json.JSONArray
import org.json.JSONObject

/** Canonical, migration-free payload rules for Matching and Ordering questions. */
object MatchingOrderingRules {
    data class Pair(val left: String, val right: String)
    data class Validation(val items: List<String>, val pairs: List<Pair>, val error: String?)

    /** Authoring lines use `left => right`; both sides must be unique and non-empty. */
    fun parsePairs(lines: Collection<String>): Validation {
        val pairs = lines.mapNotNull { line ->
            val split = line.split("=>", limit = 2)
            if (split.size != 2) null else Pair(split[0].trim(), split[1].trim())
        }
        val error = when {
            pairs.size < 2 -> "Matching needs at least two left/right pairs written as Left => Right."
            pairs.any { it.left.isBlank() || it.right.isBlank() } -> "Every matching pair needs both a left and right value."
            pairs.any { it.left.contains('|') || it.right.contains('|') } -> "Matching values cannot contain the | interchange separator."
            pairs.map { it.left }.distinct().size != pairs.size -> "Matching left values must be unique."
            pairs.map { it.right }.distinct().size != pairs.size -> "Matching right values must be unique."
            else -> null
        }
        return Validation(pairs.map { it.left }, pairs, error)
    }

    fun encodePairs(pairs: Collection<Pair>): String = JSONObject().apply {
        pairs.forEach { put(it.left, it.right) }
    }.toString()

    /** Encode an already-selected left-to-right map using the same canonical JSON representation. */
    fun encodePairs(pairs: Map<String, String>): String = encodePairs(
        pairs.map { (left, right) -> Pair(left, right) }
    )

    /** Decode only string-to-string objects; malformed values fail closed instead of being coerced. */
    fun decodePairs(encoded: String): Map<String, String> = runCatching {
        val json = JSONObject(encoded)
        val decoded = linkedMapOf<String, String>()
        json.keys().forEach { key ->
            val value = json.opt(key) as? String ?: error("Matching values must be strings")
            require(key.isNotBlank() && value.isNotBlank()) { "Matching keys and values cannot be blank" }
            decoded[key] = value
        }
        decoded
    }.getOrDefault(emptyMap())

    fun validateMatching(leftItems: Collection<String>, encodedPairs: String): String? {
        val left = leftItems.map(String::trim).filter(String::isNotBlank)
        val mapping = decodePairs(encodedPairs)
        return when {
            left.size < 2 -> "Matching needs at least two pairs."
            left.size != left.distinct().size -> "Matching left values must be unique."
            mapping.keys != left.toSet() -> "Every left value must have exactly one saved match."
            mapping.values.any(String::isBlank) -> "Matching values cannot be blank."
            mapping.values.size != mapping.values.distinct().size -> "Each right value can be used only once."
            else -> null
        }
    }

    fun encodeOrder(items: Collection<String>): String = JSONArray(items.map(String::trim).filter(String::isNotBlank)).toString()
    fun decodeOrder(encoded: String): List<String> = runCatching {
        val array = JSONArray(encoded)
        val decoded = (0 until array.length()).map { index ->
            val value = array.opt(index) as? String ?: error("Ordering entries must be strings")
            require(value.isNotBlank()) { "Ordering entries cannot be blank" }
            value
        }
        if (decoded.distinct().size != decoded.size) emptyList() else decoded
    }.getOrDefault(emptyList())

    fun validateOrdering(items: Collection<String>, encodedCorrectOrder: String): String? {
        val values = items.map(String::trim).filter(String::isNotBlank)
        val expected = decodeOrder(encodedCorrectOrder)
        return when {
            values.size < 2 -> "Ordering needs at least two items."
            values.any { it.contains('|') } -> "Ordering items cannot contain the | interchange separator."
            values.size != values.distinct().size -> "Ordering items must be unique."
            expected.size != values.size || expected.toSet() != values.toSet() -> "The correct order must contain every item exactly once."
            else -> null
        }
    }

    fun isMatchingCorrect(encodedCorrect: String, encodedResponse: String): Boolean {
        val expected = decodePairs(encodedCorrect)
        val actual = decodePairs(encodedResponse)
        return expected.isNotEmpty() && actual.keys == expected.keys && actual == expected
    }

    fun isOrderingCorrect(encodedCorrect: String, encodedResponse: String): Boolean {
        val expected = decodeOrder(encodedCorrect)
        val actual = decodeOrder(encodedResponse)
        return expected.isNotEmpty() && actual == expected
    }

    /** A partial matching is answered once at least one valid authored pair is selected. */
    fun hasMatchingResponse(encoded: String, authoredPairs: String): Boolean {
        val authored = decodePairs(authoredPairs)
        val response = decodePairs(encoded)
        if (authored.isEmpty() || response.isEmpty()) return false
        return response.keys.all { it in authored.keys } &&
            response.values.all { it in authored.values } &&
            response.values.size == response.values.distinct().size
    }

    /** Ordering starts visually populated, but is unanswered until a user action saves a sequence. */
    fun hasOrderingResponse(encoded: String, authoredItems: Collection<String>): Boolean {
        val authored = authoredItems.filter(String::isNotBlank)
        val response = decodeOrder(encoded)
        if (authored.size < 2 || response.isEmpty()) return false
        return response.all { it in authored } && response.size == response.distinct().size
    }
}
