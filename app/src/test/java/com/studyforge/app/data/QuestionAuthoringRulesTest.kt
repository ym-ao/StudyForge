package com.studyforge.app.data

import org.junit.Assert.*
import org.junit.Test

class QuestionAuthoringRulesTest {
    @Test fun finalAuthoringGateRequiresCompletePayloadAcrossAdvancedFormats() {
        val numerical = QuestionEntity(
            id = "author-numerical", prompt = "Find speed", answer = "50", type = " numerical "
        )
        val template = NumericalTemplateEngine.Template(
            id = "speed-v1", prompt = "Find speed for {distance} in {time}",
            explanation = "Divide {distance} by {time}",
            variables = listOf(
                NumericalTemplateEngine.Variable("distance", 100.0, 100.0),
                NumericalTemplateEngine.Variable("time", 2.0, 2.0)
            ), constraints = emptyList(), answerExpression = "distance / time", answerUnit = ""
        )
        val numericalBlock = QuestionContentBlockEntity(
            "numerical-block", numerical.id, 0, NumericalTemplateCodec.CONTENT_BLOCK_KIND,
            NumericalTemplateCodec.encode(template)
        )
        assertNull(QuestionAuthoringRules.validateForAuthoring(numerical, listOf(numericalBlock), emptyList()))
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(numerical, emptyList(), emptyList()))
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(
            numerical, listOf(numericalBlock.copy(text = NumericalTemplateCodec.encode(template.copy(prompt = "Find {missing}")))), emptyList()
        ))

        val derivation = QuestionEntity("author-derivation", "Derive", "", type = "Derivation")
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(derivation, emptyList(), emptyList()))
        val derivationBlock = QuestionContentBlockEntity(
            "derivation-block", derivation.id, 0, "DERIVATION", "Start|F=ma|State Newton's second law"
        )
        assertNull(QuestionAuthoringRules.validateForAuthoring(derivation, listOf(derivationBlock), emptyList()))

        val multipart = QuestionEntity("author-multipart", "Solve both", "", type = "Multipart")
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(multipart, emptyList(), emptyList()))
        val part = QuestionPartEntity("part-a", multipart.id, 0, "Calculate 2+2", "4")
        assertNull(QuestionAuthoringRules.validateForAuthoring(multipart, emptyList(), listOf(part)))

        val cloze = QuestionEntity("author-cloze", "Water is {{c1::wet}}", "wet", type = "Cloze")
        assertNull(QuestionAuthoringRules.validateForAuthoring(cloze, emptyList(), emptyList()))
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(cloze.copy(prompt = "No deletion"), emptyList(), emptyList()))

        val mcq = QuestionEntity("author-mcq", "Pick one", "A", type = "MCQ", optionsJson = "[\"A\",\"B\"]")
        assertNull(QuestionAuthoringRules.validateForAuthoring(mcq, emptyList(), emptyList()))
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(mcq.copy(answer = "C"), emptyList(), emptyList()))

        val matchingAnswer = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("A", "One"), MatchingOrderingRules.Pair("B", "Two")
        ))
        val matching = QuestionEntity("author-matching", "Match", matchingAnswer, type = "Matching", optionsJson = "[\"A\",\"B\"]")
        assertNull(QuestionAuthoringRules.validateForAuthoring(matching, emptyList(), emptyList()))
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(matching.copy(answer = "{}"), emptyList(), emptyList()))

        val ordering = QuestionEntity(
            "author-ordering", "Put in order", MatchingOrderingRules.encodeOrder(listOf("First", "Second")),
            type = "Ordering", optionsJson = "[\"Second\",\"First\"]"
        )
        assertNull(QuestionAuthoringRules.validateForAuthoring(ordering, emptyList(), emptyList()))
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(ordering.copy(answer = "[]"), emptyList(), emptyList()))

        val multi = QuestionEntity(
            "author-multi", "Select all", MultiSelectRules.encode(listOf("A", "B")),
            type = "Multi-select", optionsJson = "[\"A\",\"B\",\"C\"]"
        )
        assertNull(QuestionAuthoringRules.validateForAuthoring(multi, emptyList(), emptyList()))
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(multi.copy(answer = "[]"), emptyList(), emptyList()))

        val trueFalse = QuestionEntity("author-tf", "Is this true?", "True", type = "True/False", optionsJson = "[\"True\",\"False\"]")
        assertNull(QuestionAuthoringRules.validateForAuthoring(trueFalse, emptyList(), emptyList()))

        val regions = ImageOcclusionRules.parseRows(listOf("A|10|10|20|20|Nucleus" )).regions
        val occlusion = QuestionEntity(
            "author-occlusion", "Label the diagram", ImageOcclusionRules.encodeResponse(mapOf("A" to "Nucleus")),
            type = "Image Occlusion", optionsJson = ImageOcclusionRules.encodeRegions(regions)
        )
        val image = QuestionContentBlockEntity("image-block", occlusion.id, 0, "IMAGE", mediaBase64 = "aGVsbG8=", altText = "Diagram")
        assertNull(QuestionAuthoringRules.validateForAuthoring(occlusion, listOf(image), emptyList()))
        assertNotNull(QuestionAuthoringRules.validateForAuthoring(occlusion, listOf(image.copy(mediaBase64 = "not-base64")), emptyList()))
    }

    @Test fun importedMultiSelectRequiresValidOptionsAndCorrectSet() {
        val valid = QuestionEntity(
            id = "multi-valid", prompt = "Select all", answer = MultiSelectRules.encode(listOf("A", "C")),
            type = "Multi-select", optionsJson = "[\"A\",\"B\",\"C\"]"
        )
        assertNull(QuestionAuthoringRules.validateImportedMultiSelect(valid))
        assertNotNull(QuestionAuthoringRules.validateImportedMultiSelect(valid.copy(optionsJson = "not-json")))
        assertNotNull(QuestionAuthoringRules.validateImportedMultiSelect(valid.copy(answer = "[]")))
        assertNull(QuestionAuthoringRules.validateImportedMultiSelect(valid.copy(type = "MCQ")))
    }

    @Test fun importedAdvancedFormatValidationUsesCanonicalRegisteredTypes() {
        val matchingAnswer = MatchingOrderingRules.encodePairs(listOf(
            MatchingOrderingRules.Pair("A", "One"), MatchingOrderingRules.Pair("B", "Two")
        ))
        val matching = QuestionEntity(
            id = "matching-legacy", prompt = "Match", answer = matchingAnswer,
            type = " MATCHING ", optionsJson = "[\"A\",\"B\"]"
        )
        assertNull(QuestionAuthoringRules.validateImportedMatchingOrdering(matching))
        assertNotNull(QuestionAuthoringRules.validateImportedMatchingOrdering(matching.copy(optionsJson = "not-json")))

        val orderAnswer = MatchingOrderingRules.encodeOrder(listOf("A", "B"))
        val ordering = matching.copy(type = "ordering", answer = orderAnswer)
        assertNull(QuestionAuthoringRules.validateImportedMatchingOrdering(ordering))
        assertNull(QuestionAuthoringRules.validateImportedMatchingOrdering(matching.copy(type = "future-format")))

        val multi = QuestionEntity(
            id = "multi-legacy", prompt = "Choose", answer = MultiSelectRules.encode(listOf("A")),
            type = " MULTI-SELECT ", optionsJson = "[\"A\",\"B\"]"
        )
        assertNull(QuestionAuthoringRules.validateImportedMultiSelect(multi))

        val regions = ImageOcclusionRules.encodeRegions(listOf(
            ImageOcclusionRules.Region("r1", 0.0, 0.0, 20.0, 20.0, "Cell")
        ))
        val labels = ImageOcclusionRules.encodeResponse(mapOf("r1" to "Cell"))
        val occlusion = QuestionEntity(
            id = "occlusion-legacy", prompt = "Label", answer = labels,
            type = " IMAGE OCCLUSION ", optionsJson = regions
        )
        assertTrue(QuestionAuthoringRules.validateImportedImageOcclusion(occlusion, emptyList())!!.contains("no embedded diagram"))
    }

    @Test fun rejectsBlankPartPromptAndAnswer() {
        val part = QuestionPartEntity("p", "q", 0, " ", "answer")
        assertTrue(QuestionAuthoringRules.validateParts(listOf(part))!!.contains("prompt"))
        val second = part.copy(prompt = "prompt", answer = "")
        assertTrue(QuestionAuthoringRules.validateParts(listOf(second))!!.contains("answer"))
    }

    @Test fun rejectsNonPositiveAndNonFinitePoints() {
        assertNotNull(QuestionAuthoringRules.validateParts(listOf(QuestionPartEntity("p", "q", 0, "p", "a", points = 0.0))))
        assertNotNull(QuestionAuthoringRules.validateParts(listOf(QuestionPartEntity("p", "q", 0, "p", "a", points = Double.NaN))))
    }

    @Test fun validatesStructuredTableAndGraphBlocksBeforeSave() {
        val badTable = QuestionContentBlockEntity("table", "q", 0, "TABLE", "")
        assertTrue(QuestionAuthoringRules.validateBlocks(listOf(badTable))!!.contains("Table block"))
        val badGraph = QuestionContentBlockEntity("graph", "q", 0, "GRAPH", "1,2\n3,no")
        assertTrue(QuestionAuthoringRules.validateBlocks(listOf(badGraph))!!.contains("Graph block"))
        val valid = listOf(
            badTable.copy(text = "x|y\n1|2"),
            badGraph.copy(text = "0,1\n1,2")
        )
        assertEquals(null, QuestionAuthoringRules.validateBlocks(valid))
    }

    @Test fun normalizesBlockOrderAndPreservesUnknownKinds() {
        val blocks = listOf(
            QuestionContentBlockEntity("b1", "old", 9, "future-kind", "one", mediaBase64 = "YWJj", mediaMimeType = "image/png", altText = "sample"),
            QuestionContentBlockEntity("b2", "old", 3, "latex", "x")
        )
        val normalized = QuestionAuthoringRules.normalizeBlocks("q", blocks)
        assertEquals(listOf(0, 1), normalized.map { it.position })
        assertEquals(listOf("FUTURE-KIND", "LATEX"), normalized.map { it.kind })
        assertTrue(normalized.all { it.questionId == "q" })
        assertEquals("YWJj", normalized.first().mediaBase64)
        assertEquals("image/png", normalized.first().mediaMimeType)
    }

    @Test fun normalizesMultipartOwnershipAndOrder() {
        val parts = listOf(
            QuestionPartEntity("p1", "old", 4, " first ", " answer ", points = 2.0),
            QuestionPartEntity("p2", "old", 8, "second", "answer", points = 1.0)
        )
        val normalized = QuestionAuthoringRules.normalizeParts("q", parts)
        assertEquals(listOf(0, 1), normalized.map { it.position })
        assertTrue(normalized.all { it.questionId == "q" })
        assertEquals("first", normalized.first().prompt)
    }

    @Test fun importedDerivationsAcceptLegacyAndCurrentFormatsWithoutRewritingPayload() {
        val legacy = QuestionContentBlockEntity("b1", "q1", 0, "DERIVATION", "Start|F=ma|Use Newton's law")
        val currentText = "Start|F=ma|Use Newton's law|F = ma|Identify force, mass and acceleration\nSolve|a=F/m|Rearrange|F/m|Divide by mass"
        val current = QuestionContentBlockEntity("b2", "q1", 1, "derivation", currentText)
        assertNull(QuestionAuthoringRules.validateImportedDerivations(listOf(legacy, current)))
        assertEquals(currentText, current.text)
    }

    @Test fun importedDerivationsRejectPartiallyMalformedBlocksInsteadOfDroppingLines() {
        val mixed = QuestionContentBlockEntity(
            "b1", "q1", 0, "DERIVATION", "Start|F=ma|State the law\nmalformed step without a delimiter"
        )
        assertTrue(QuestionAuthoringRules.validateImportedDerivations(listOf(mixed))!!.contains("line 2"))
        assertTrue(QuestionAuthoringRules.validateBlocks(listOf(mixed))!!.contains("line 2"))
    }

    @Test fun importedDerivationsRejectMissingEquationsAndOversizedPayloads() {
        val missingEquation = QuestionContentBlockEntity("b1", "q1", 0, "DERIVATION", "Start||No equation")
        assertTrue(QuestionAuthoringRules.validateImportedDerivations(listOf(missingEquation))!!.contains("equation"))
        val oversized = QuestionContentBlockEntity("b2", "q1", 0, "DERIVATION", "x".repeat(20001))
        assertTrue(QuestionAuthoringRules.validateImportedDerivations(listOf(oversized))!!.contains("20,000"))
    }
}
