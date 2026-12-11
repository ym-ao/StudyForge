package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class QuestionTypeSwitchRulesTest {
    @Test fun orderingSequenceIsNotMistakenForMultiSelectCorrectSet() {
        val encodedOrder = MatchingOrderingRules.encodeOrder(listOf("B", "A", "C"))
        assertTrue(QuestionTypeSwitchRules.multiSelectCorrectOptions("Ordering", encodedOrder, listOf("A", "B", "C")).isEmpty())
        assertEquals("B\nA\nC", QuestionTypeSwitchRules.readableAnswer("Ordering", encodedOrder))
    }

    @Test fun mcqCorrectOptionCanCarryIntoMultiSelectWhenItMatchesExactly() {
        assertEquals(
            setOf("B"),
            QuestionTypeSwitchRules.multiSelectCorrectOptions("MCQ", "B", listOf("A", "B", "C"))
        )
        assertTrue(QuestionTypeSwitchRules.multiSelectCorrectOptions("MCQ", "b", listOf("A", "B", "C")).isEmpty())
    }

    @Test fun existingMultiSelectCorrectSetIsFilteredToCurrentOptions() {
        val encoded = MultiSelectRules.encode(setOf("A", "B", "removed"))
        assertEquals(setOf("A", "B"), QuestionTypeSwitchRules.multiSelectCorrectOptions("Multi-select", encoded, listOf("A", "B", "C")))
        assertEquals("A; B; removed", QuestionTypeSwitchRules.readableAnswer("Multi-select", encoded))
    }

    @Test fun matchingAndImageOcclusionBecomeReadableWhenLeavingTheirTypes() {
        val matching = MatchingOrderingRules.encodePairs(listOf(MatchingOrderingRules.Pair("Term", "Meaning"), MatchingOrderingRules.Pair("Atom", "Particle")))
        assertEquals(setOf("Term => Meaning", "Atom => Particle"), QuestionTypeSwitchRules.readableAnswer("Matching", matching).lines().toSet())
        val occlusion = ImageOcclusionRules.encodeResponse(linkedMapOf("r1" to "Nucleus", "r2" to "Membrane"))
        assertEquals(setOf("r1: Nucleus", "r2: Membrane"), QuestionTypeSwitchRules.readableAnswer("Image Occlusion", occlusion).lines().toSet())
    }

    @Test fun orderingInitialAnswerUsesTheCurrentOptionsInDisplayOrder() {
        assertEquals("One\nTwo\nThree", QuestionTypeSwitchRules.answerForTypeChange("Flashcard", "Ordering", "Back", listOf("One", "Two", "Three")))
    }
}
