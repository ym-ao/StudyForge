package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupCollectionIdentityRulesTest {
    @Test
    fun duplicateCollectionIdsAreRejectedEvenWhenNamesDiffer() {
        val collections = listOf(
            CollectionEntity(id = "stable-id", name = "Physics"),
            CollectionEntity(id = "stable-id", name = "Chemistry")
        )

        assertEquals(
            "Backup contains duplicate collection ID: stable-id",
            BackupCollectionIdentityRules.validate(collections)
        )
    }

    @Test
    fun blankIdsAreRejectedButDuplicateNamesRemainValid() {
        assertEquals(
            "Backup contains a collection with a blank ID",
            BackupCollectionIdentityRules.validate(listOf(CollectionEntity(id = " ", name = "Physics")))
        )
        assertNull(
            BackupCollectionIdentityRules.validate(
                listOf(
                    CollectionEntity(id = "physics-a", name = "Revision"),
                    CollectionEntity(id = "physics-b", name = "Revision")
                )
            )
        )
    }
}
