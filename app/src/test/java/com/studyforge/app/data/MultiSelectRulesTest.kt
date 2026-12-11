package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class MultiSelectRulesTest {
    @Test fun encodeDecodeRoundTripsDistinctAnswers() {
        val encoded = MultiSelectRules.encode(listOf("B", "A", "B"))
        assertEquals(setOf("A", "B"), MultiSelectRules.decode(encoded))
    }

    @Test fun validationRequiresOptionsAndAtLeastOneCorrectAnswer() {
        assertNotNull(MultiSelectRules.validate(listOf("A"), listOf("A")).error)
        assertNotNull(MultiSelectRules.validate(listOf("A", "B"), emptyList()).error)
        assertNull(MultiSelectRules.validate(listOf("A", "B"), listOf("A", "B")).error)
        assertNull(MultiSelectRules.validate(listOf("A", "B", "C"), listOf("A", "C")).error)
    }

    @Test fun validationRejectsDuplicateAndUnknownOptions() {
        assertNotNull(MultiSelectRules.validate(listOf("A", "A"), listOf("A")).error)
        assertNotNull(MultiSelectRules.validate(listOf("A", "B"), listOf("C")).error)
    }

    @Test fun gradingRequiresExactSetAndRejectsPartialOrExtraSelections() {
        val expected = MultiSelectRules.encode(listOf("A", "C"))
        assertTrue(MultiSelectRules.isCorrect(expected, MultiSelectRules.encode(listOf("C", "A"))))
        assertFalse(MultiSelectRules.isCorrect(expected, MultiSelectRules.encode(listOf("A"))))
        assertFalse(MultiSelectRules.isCorrect(expected, MultiSelectRules.encode(listOf("A", "B", "C"))))
        assertFalse(MultiSelectRules.isCorrect(expected, ""))
    }

    @Test fun malformedTypedBlankAndDuplicateJsonEntriesFailClosed() {
        assertTrue(MultiSelectRules.decode("[1,\"A\"]").isEmpty())
        assertTrue(MultiSelectRules.decode("[\"A\",\"\"]").isEmpty())
        assertTrue(MultiSelectRules.decode("[\"A\",\"A\"]").isEmpty())
        assertFalse(MultiSelectRules.isCorrect("[1,\"A\"]", MultiSelectRules.encode(listOf("1", "A"))))
    }

    @Test fun hasSelectionDistinguishesEmptyAndNonEmptyResponses() {
        assertFalse(MultiSelectRules.hasSelection("[]"))
        assertTrue(MultiSelectRules.hasSelection(MultiSelectRules.encode(listOf("B"))))
    }
}
