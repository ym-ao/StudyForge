package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class MatchingOrderingRulesTest {
    @Test fun matchingAuthoringParsesPairsAndRejectsMalformedOrDuplicateSides() {
        val valid = MatchingOrderingRules.parsePairs(listOf("Mass => kg", "Time => s"))
        assertNull(valid.error)
        assertEquals(listOf("Mass", "Time"), valid.items)
        assertNotNull(MatchingOrderingRules.parsePairs(listOf("Mass kg", "Time => s")).error)
        assertNotNull(MatchingOrderingRules.parsePairs(listOf("Mass => kg", "Mass => g")).error)
        assertNotNull(MatchingOrderingRules.parsePairs(listOf("Mass => kg", "Time => kg")).error)
        assertNotNull(MatchingOrderingRules.parsePairs(listOf("Mass|weight => kg", "Time => s")).error)
    }

    @Test fun matchingPayloadRoundTripsAndRequiresExactUniqueMapping() {
        val encoded = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("Mass", "kg"), MatchingOrderingRules.Pair("Time", "s")
        ))
        assertEquals(mapOf("Mass" to "kg", "Time" to "s"), MatchingOrderingRules.decodePairs(encoded))
        assertNull(MatchingOrderingRules.validateMatching(listOf("Mass", "Time"), encoded))
        assertNotNull(MatchingOrderingRules.validateMatching(listOf("Mass", "Time"), "{}"))
        assertNotNull(MatchingOrderingRules.validateMatching(listOf("Mass", "Time"), "{\"Mass\":\"kg\",\"Time\":\"kg\"}"))
        assertNotNull(MatchingOrderingRules.validateMatching(listOf("Mass", "Time"), "{\"Mass\":1,\"Time\":\"s\"}"))
    }

    @Test fun matchingGradingRequiresEveryExactPair() {
        val expected = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("Mass", "kg"), MatchingOrderingRules.Pair("Time", "s")
        ))
        assertTrue(MatchingOrderingRules.isMatchingCorrect(expected, expected))
        assertFalse(MatchingOrderingRules.isMatchingCorrect(expected, MatchingOrderingRules.encodePairs(listOf(MatchingOrderingRules.Pair("Mass", "s")))))
        assertFalse(MatchingOrderingRules.isMatchingCorrect(expected, ""))
    }

    @Test fun orderingValidationRequiresEveryUniqueItemExactlyOnce() {
        val items = listOf("Observe", "Hypothesis", "Experiment")
        assertNull(MatchingOrderingRules.validateOrdering(items, MatchingOrderingRules.encodeOrder(listOf("Hypothesis", "Experiment", "Observe"))))
        assertNotNull(MatchingOrderingRules.validateOrdering(listOf("A", "A"), MatchingOrderingRules.encodeOrder(listOf("A", "A"))))
        assertNotNull(MatchingOrderingRules.validateOrdering(items, MatchingOrderingRules.encodeOrder(listOf("Observe", "Experiment"))))
        assertNotNull(MatchingOrderingRules.validateOrdering(items, MatchingOrderingRules.encodeOrder(listOf("Observe", "Experiment", "Else"))))
        assertNotNull(MatchingOrderingRules.validateOrdering(listOf("A|B", "C"), MatchingOrderingRules.encodeOrder(listOf("A|B", "C"))))
    }

    @Test fun orderingGradingIsSequenceSensitiveAndRoundTrips() {
        val expected = MatchingOrderingRules.encodeOrder(listOf("First", "Second", "Third"))
        assertEquals(listOf("First", "Second", "Third"), MatchingOrderingRules.decodeOrder(expected))
        assertTrue(MatchingOrderingRules.isOrderingCorrect(expected, expected))
        assertFalse(MatchingOrderingRules.isOrderingCorrect(expected, MatchingOrderingRules.encodeOrder(listOf("Second", "First", "Third"))))
        assertFalse(MatchingOrderingRules.isOrderingCorrect(expected, "[]"))
        assertTrue(MatchingOrderingRules.decodeOrder("[1,\"Second\"]").isEmpty())
    }

    @Test fun malformedTypedBlankAndDuplicatePayloadsFailClosed() {
        assertTrue(MatchingOrderingRules.decodePairs("{\"A\":1}").isEmpty())
        assertTrue(MatchingOrderingRules.decodePairs("{\"A\":\"\"}").isEmpty())
        assertTrue(MatchingOrderingRules.decodeOrder("[\"A\",1]").isEmpty())
        assertTrue(MatchingOrderingRules.decodeOrder("[\"A\",\"A\"]").isEmpty())
        assertFalse(MatchingOrderingRules.isMatchingCorrect("{\"A\":1}", "{\"A\":\"1\"}"))
        assertFalse(MatchingOrderingRules.isOrderingCorrect("[\"A\",1]", "[\"A\",\"1\"]"))
    }

    @Test fun partialMatchingCountsAsAnsweredOnlyForValidAuthoredSelections() {
        val authored = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("Mass", "kg"), MatchingOrderingRules.Pair("Time", "s")
        ))
        assertFalse(MatchingOrderingRules.hasMatchingResponse("", authored))
        assertTrue(MatchingOrderingRules.hasMatchingResponse(
            MatchingOrderingRules.encodePairs(listOf(MatchingOrderingRules.Pair("Mass", "kg"))), authored
        ))
        assertFalse(MatchingOrderingRules.hasMatchingResponse("{\"Unknown\":\"kg\"}", authored))
        assertFalse(MatchingOrderingRules.hasMatchingResponse("{\"Mass\":\"unknown\"}", authored))
        assertFalse(MatchingOrderingRules.hasMatchingResponse("{\"Mass\":\"kg\",\"Time\":\"kg\"}", authored))
    }

    @Test fun orderingDefaultDisplayIsNotCountedUntilASequenceIsSaved() {
        val items = listOf("A", "B", "C")
        assertFalse(MatchingOrderingRules.hasOrderingResponse("", items))
        assertTrue(MatchingOrderingRules.hasOrderingResponse(MatchingOrderingRules.encodeOrder(items), items))
        assertTrue(MatchingOrderingRules.hasOrderingResponse(MatchingOrderingRules.encodeOrder(listOf("C", "B", "A")), items))
        assertFalse(MatchingOrderingRules.hasOrderingResponse(MatchingOrderingRules.encodeOrder(listOf("A", "Unknown")), items))
        assertFalse(MatchingOrderingRules.hasOrderingResponse("[1,2]", items))
    }

    @Test fun importedAdvancedTypesAreValidatedBeforeRestore() {
        val matching = QuestionEntity("m", "Match", MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("A", "1"), MatchingOrderingRules.Pair("B", "2")
        )), type = "Matching", optionsJson = "[\"A\",\"B\"]")
        val ordering = QuestionEntity("o", "Order", MatchingOrderingRules.encodeOrder(listOf("1", "2")), type = "Ordering", optionsJson = "[\"2\",\"1\"]")
        assertNull(QuestionAuthoringRules.validateImportedMatchingOrdering(matching))
        assertNull(QuestionAuthoringRules.validateImportedMatchingOrdering(ordering))
        assertNotNull(QuestionAuthoringRules.validateImportedMatchingOrdering(matching.copy(answer = "{}")))
        assertNotNull(QuestionAuthoringRules.validateImportedMatchingOrdering(ordering.copy(answer = "[]")))
        assertNull(QuestionAuthoringRules.validateImportedMatchingOrdering(ordering.copy(type = "MCQ")))
    }
}
