package com.studyforge.app.ui

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.studyforge.app.data.StudyDatabase
import com.studyforge.app.data.StudyFailureLogEntity
import com.studyforge.app.data.StudyLogRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudyLogPagedScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: StudyDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, StudyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun productionScreenLoadsFiftyRowsThenContinuesTheKeysetPage() = runBlocking {
        val dao = database.dao()
        val base = 1_700_000_000_000L
        (0 until 51).forEach { index ->
            dao.insertStudyFailureLog(
                StudyFailureLogEntity(
                    id = "paged-ui-${index.toString().padStart(3, '0')}",
                    questionId = "question-$index",
                    questionPrompt = "Study Log prompt $index",
                    questionType = "MCQ",
                    subject = "Physics",
                    chapter = "Chapter 1",
                    failureCategory = "LOAD_ERROR",
                    message = "Synthetic loading failure $index",
                    durationMillis = 3_000L,
                    occurredAt = base + index
                )
            )
        }
        val repository = StudyLogRepository(dao, database)

        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    repository = repository,
                    dao = dao,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onMarkUnread = {},
                    onReopenResolved = {},
                    onRetryQuestion = {},
                    onClearResolved = {}
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithText("Showing 50 of 51 matching entries").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("study-log-load-more").assertExists().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithText("Showing 51 of 51 matching entries").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
