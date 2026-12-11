package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyQueueQueryTest {
    @Test fun acceptsEveryExistingStudyMode() {
        StudySessionRules.supportedModes.forEach { mode -> StudyQueueQuery(mode = mode).validate() }
        StudyQueueQuery(mode = "New").validate()
        StudyQueueQuery(mode = "DueNew").validate()
        StudyQueueQuery(mode = "DueReview", reviewOrder = "Weakest").validate()
        StudyQueueQuery(mode = "Forgotten").validate()
        StudyQueueQuery(mode = "Exam", randomize = true).validate()
    }

    @Test fun rejectsUnknownModesAndUnboundedLimits() {
        assertThrows(IllegalArgumentException::class.java) { StudyQueueQuery(mode = "Unknown").validate() }
        assertThrows(IllegalArgumentException::class.java) { StudyQueueQuery(limit = 0).validate() }
        assertThrows(IllegalArgumentException::class.java) { StudyQueueQuery(limit = 501).validate() }
        assertThrows(IllegalArgumentException::class.java) { StudyQueueQuery(reviewOrder = "Unsupported").validate() }
    }

    @Test fun questionFormatsHaveExplicitProcessorsAndDestinations() {
        val definitions = QuestionFormatRegistry.allDefinitions()
        assertTrue(definitions.isNotEmpty())
        assertTrue(definitions.all { it.processor.isNotBlank() })
        assertEquals(
            QuestionFormatRegistry.Destination.NUMERICAL_PRACTICE,
            QuestionFormatRegistry.resolve("numerical")?.destination
        )
        assertEquals("numerical_template_engine", QuestionFormatRegistry.resolve("NUMERICAL")?.processor)
        assertEquals("multi_select", QuestionFormatRegistry.resolve("MULTI-SELECT")?.processor)
        assertTrue(QuestionFormatRegistry.standardReviewTypes().contains("multi-select"))
        assertTrue(QuestionFormatRegistry.standardReviewTypes().contains("flashcard"))
        assertFalse(QuestionFormatRegistry.standardReviewTypes().contains("numerical"))
        assertTrue(QuestionFormatRegistry.examSupportedTypes().contains("numerical"))
        assertFalse(QuestionFormatRegistry.examSupportedTypes().contains("derivation"))
        assertFalse(QuestionFormatRegistry.questionPackV1Types().contains("Image Occlusion"))
        assertTrue(QuestionFormatRegistry.questionPackV1Types().contains("Multipart"))
        assertTrue(QuestionFormatRegistry.questionPackV1Types().contains("Derivation"))
        assertNull(QuestionFormatRegistry.resolve("FutureUnregisteredFormat"))
    }

    @Test fun defaultQueueIsBounded() {
        val query = StudyQueueQuery()
        query.validate()
        assertEquals("Due", query.mode)
        assertEquals(20, query.limit)
    }
}
