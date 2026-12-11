package com.studyforge.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupQuestionIdentityRulesTest {
    private fun question(id: String) = QuestionEntity(id = id, prompt = "Prompt", answer = "Answer")

    @Test fun blankQuestionIdsAreRejected() {
        assertEquals(
            "Backup contains a question with a blank ID",
            BackupQuestionIdentityRules.validate(listOf(question(" ")))
        )
    }

    @Test fun duplicateQuestionIdsAreRejectedEvenWhenContentDiffers() {
        assertEquals(
            "Backup contains duplicate question ID: stable-question",
            BackupQuestionIdentityRules.validate(listOf(question("stable-question"), question("stable-question")))
        )
    }

    @Test fun distinctQuestionIdsRemainValid() {
        assertNull(BackupQuestionIdentityRules.validate(listOf(question("one"), question("two"))))
    }
}
