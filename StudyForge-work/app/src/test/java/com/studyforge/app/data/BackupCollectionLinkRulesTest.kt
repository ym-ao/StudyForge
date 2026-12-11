package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupCollectionLinkRulesTest {
    private val validQuestions = setOf("question-a", "question-existing")
    private val validCollections = setOf("collection-a", "collection-existing")

    @Test
    fun rejectsBlankQuestionAndCollectionIds() {
        assertEquals(
            "Backup contains a collection link with a blank question ID",
            BackupCollectionLinkRules.validate(
                listOf(QuestionCollectionCrossRef(" ", "collection-a")), validQuestions, validCollections
            )
        )
        assertEquals(
            "Backup contains a collection link with a blank collection ID",
            BackupCollectionLinkRules.validate(
                listOf(QuestionCollectionCrossRef("question-a", "")), validQuestions, validCollections
            )
        )
    }

    @Test
    fun rejectsLinksToQuestionsOrCollectionsThatDoNotExistAfterMerge() {
        assertEquals(
            "Backup collection link references a missing question: missing-question",
            BackupCollectionLinkRules.validate(
                listOf(QuestionCollectionCrossRef("missing-question", "collection-a")), validQuestions, validCollections
            )
        )
        assertEquals(
            "Backup collection link references a missing collection: missing-collection",
            BackupCollectionLinkRules.validate(
                listOf(QuestionCollectionCrossRef("question-a", "missing-collection")), validQuestions, validCollections
            )
        )
    }

    @Test
    fun acceptsLinksToIncomingAndExistingRecords() {
        assertNull(
            BackupCollectionLinkRules.validate(
                listOf(
                    QuestionCollectionCrossRef("question-a", "collection-a"),
                    QuestionCollectionCrossRef("question-existing", "collection-existing")
                ), validQuestions, validCollections
            )
        )
    }

    @Test
    fun deduplicatesCompositeKeysWithoutReorderingDistinctMemberships() {
        val first = QuestionCollectionCrossRef("question-a", "collection-a")
        val second = QuestionCollectionCrossRef("question-a", "collection-b")
        val third = QuestionCollectionCrossRef("question-b", "collection-a")
        assertEquals(listOf(first, second, third), BackupCollectionLinkRules.deduplicate(listOf(first, second, first, third, second)))
    }
}
