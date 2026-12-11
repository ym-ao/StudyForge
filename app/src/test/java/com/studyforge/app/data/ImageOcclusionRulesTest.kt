package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class ImageOcclusionRulesTest {
    private val rows = listOf("A|10|15|20|25|Nucleus", "B|55|20|18|30|Membrane")

    @Test fun parsesAndRoundTripsRegionGeometryAndLabels() {
        val parsed = ImageOcclusionRules.parseRows(rows)
        assertNull(parsed.error)
        val encoded = ImageOcclusionRules.encodeRegions(parsed.regions)
        assertEquals(parsed.regions, ImageOcclusionRules.decodeRegions(encoded))
    }

    @Test fun rejectsInvalidOrOutOfBoundsGeometry() {
        assertNotNull(ImageOcclusionRules.parseRows(listOf("A|90|10|20|10|Label")).error)
        assertNotNull(ImageOcclusionRules.parseRows(listOf("A|x|10|20|10|Label")).error)
        assertNotNull(ImageOcclusionRules.parseRows(listOf("A|0|0|0|10|Label")).error)
    }

    @Test fun requiresEveryRegionAndExactLabels() {
        val parsed = ImageOcclusionRules.parseRows(rows)
        val correct = ImageOcclusionRules.encodeResponse(parsed.regions.associate { it.id to it.label })
        assertNull(ImageOcclusionRules.validate(ImageOcclusionRules.encodeRegions(parsed.regions), correct))
        assertFalse(ImageOcclusionRules.hasCompleteResponse(ImageOcclusionRules.encodeRegions(parsed.regions), ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus"))))
        assertTrue(ImageOcclusionRules.isCorrect(correct, correct))
        assertFalse(ImageOcclusionRules.isCorrect(correct, ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus", "B" to "Cell wall"))))
    }
    @Test fun attemptCompletenessRequiresEveryAuthoredRegionButFlagsUnknownIdsForGrading() {
        val regionsJson = ImageOcclusionRules.encodeRegions(ImageOcclusionRules.parseRows(rows).regions)
        val responseWithExtraId = ImageOcclusionRules.encodeResponse(
            mapOf("A" to "Nucleus", "B" to "Membrane", "C" to "Extra")
        )
        assertTrue(ImageOcclusionRules.hasAllRegionsAnswered(regionsJson, responseWithExtraId))
        assertFalse(ImageOcclusionRules.hasCompleteResponse(regionsJson, responseWithExtraId))
    }

    @Test fun rejectsBlankAndUnknownRegionResponses() {
        val parsed = ImageOcclusionRules.parseRows(rows)
        val regionsJson = ImageOcclusionRules.encodeRegions(parsed.regions)
        assertFalse(ImageOcclusionRules.hasCompleteResponse(regionsJson, ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus", "B" to " "))))
        assertFalse(ImageOcclusionRules.hasCompleteResponse(regionsJson, ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus", "B" to "Membrane", "C" to "Extra"))))
        assertFalse(ImageOcclusionRules.isCorrect(
            ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus", "B" to "Membrane")),
            ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus", "B" to "Membrane", "C" to "Extra"))
        ))
    }

    @Test fun rejectsDuplicateIdsAndTooManyRegions() {
        assertNotNull(ImageOcclusionRules.parseRows(listOf("A|0|0|10|10|One", "A|20|20|10|10|Two")).error)
        val tooMany = (1..101).map { "R$it|0|0|1|1|Label $it" }
        assertNotNull(ImageOcclusionRules.parseRows(tooMany).error)
    }

    @Test fun malformedResponseIsNotGradedAsCorrect() {
        val parsed = ImageOcclusionRules.parseRows(rows)
        val correct = ImageOcclusionRules.encodeResponse(parsed.regions.associate { it.id to it.label })
        assertFalse(ImageOcclusionRules.isCorrect(correct, "{malformed"))
        assertTrue(ImageOcclusionRules.decodeResponse("{malformed").isEmpty())
    }

    @Test fun gradesEachRegionWithoutLosingUnansweredStatus() {
        val parsed = ImageOcclusionRules.parseRows(rows)
        val regionsJson = ImageOcclusionRules.encodeRegions(parsed.regions)
        val response = ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus", "B" to "Cell wall"))
        val results = ImageOcclusionRules.gradeRegions(regionsJson, response)
        assertEquals(2, results.size)
        assertEquals(ImageOcclusionRules.RegionStatus.CORRECT, results[0].status)
        assertEquals("Nucleus", results[0].submittedLabel)
        assertEquals(ImageOcclusionRules.RegionStatus.INCORRECT, results[1].status)
        assertEquals("Cell wall", results[1].submittedLabel)
        val partial = ImageOcclusionRules.gradeRegions(regionsJson, ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus")))
        assertEquals(ImageOcclusionRules.RegionStatus.UNANSWERED, partial[1].status)
    }

    @Test fun labelGradingIgnoresAccidentalWhitespaceButPreservesCase() {
        val parsed = ImageOcclusionRules.parseRows(rows)
        val regionsJson = ImageOcclusionRules.encodeRegions(parsed.regions)
        val correct = ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus", "B" to "Membrane"))
        val whitespaceVariant = ImageOcclusionRules.encodeResponse(mapOf("A" to "  Nucleus  ", "B" to "Membrane\t"))
        assertTrue(ImageOcclusionRules.isCorrect(correct, whitespaceVariant))
        val feedback = ImageOcclusionRules.gradeRegions(regionsJson, whitespaceVariant)
        assertTrue(feedback.all { it.status == ImageOcclusionRules.RegionStatus.CORRECT })
        val wrongCase = ImageOcclusionRules.encodeResponse(mapOf("A" to "nucleus", "B" to "Membrane"))
        assertFalse(ImageOcclusionRules.isCorrect(correct, wrongCase))
        assertEquals(ImageOcclusionRules.RegionStatus.INCORRECT,
            ImageOcclusionRules.gradeRegions(regionsJson, wrongCase).first().status)
    }

    @Test fun whitespaceOnlyLabelsRemainUnanswered() {
        val parsed = ImageOcclusionRules.parseRows(rows)
        val regionsJson = ImageOcclusionRules.encodeRegions(parsed.regions)
        val response = ImageOcclusionRules.encodeResponse(mapOf("A" to " \t ", "B" to "Membrane"))
        assertEquals(ImageOcclusionRules.RegionStatus.UNANSWERED,
            ImageOcclusionRules.gradeRegions(regionsJson, response).first().status)
        assertFalse(ImageOcclusionRules.isCorrect(
            ImageOcclusionRules.encodeResponse(parsed.regions.associate { it.id to it.label }), response))
    }

    @Test fun reportsOverlapsWithoutRejectingIntentionalLayeredRegions() {
        val parsed = ImageOcclusionRules.parseRows(listOf(
            "A|10|10|30|30|Front",
            "B|20|20|30|30|Back",
            "C|50|10|10|10|Touching edge"
        ))
        assertNull(parsed.error)
        val overlaps = ImageOcclusionRules.findOverlaps(parsed.regions)
        assertEquals(1, overlaps.size)
        assertEquals("A", overlaps.single().firstId)
        assertEquals("B", overlaps.single().secondId)
        assertEquals(4.0, overlaps.single().areaPercent, 0.0001)
        assertNull(ImageOcclusionRules.validate(
            ImageOcclusionRules.encodeRegions(parsed.regions),
            ImageOcclusionRules.encodeResponse(parsed.regions.associate { it.id to it.label })
        ))
    }

    @Test fun doesNotReportTouchingOrDisjointRegionsAsOverlapping() {
        val parsed = ImageOcclusionRules.parseRows(listOf(
            "A|0|0|10|10|One",
            "B|10|0|10|10|Two",
            "C|30|30|10|10|Three"
        ))
        assertNull(parsed.error)
        assertTrue(ImageOcclusionRules.findOverlaps(parsed.regions).isEmpty())
    }

    @Test fun malformedRegionPayloadProducesNoFeedbackRows() {
        assertTrue(ImageOcclusionRules.gradeRegions("{bad", "{}").isEmpty())
    }

}
