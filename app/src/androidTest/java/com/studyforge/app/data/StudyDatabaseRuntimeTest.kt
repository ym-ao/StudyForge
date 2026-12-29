package com.studyforge.app.data

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Debug
import android.os.SystemClock
import android.util.Log
import androidx.room.Room
import androidx.room.withTransaction
import androidx.paging.PagingSource
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.studyforge.app.ui.exportBackup
import com.studyforge.app.ui.importBackup
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONObject

/** Exercises the generated Room schema against a real Android SQLite runtime. */
@RunWith(AndroidJUnit4::class)
class StudyDatabaseRuntimeTest {
    private lateinit var context: Context
    private lateinit var reportContext: Context
    private var database: StudyDatabase? = null
    private val databaseName = "studyforge-runtime-smoke.db"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // The connected-test task may remove the target app after execution.
        // Keep CI benchmark evidence in the instrumentation APK's sandbox,
        // whose package identity is explicitly configured in Gradle.
        reportContext = InstrumentationRegistry.getInstrumentation().context
        check(reportContext.filesDir.exists() || reportContext.filesDir.mkdirs()) {
            "Unable to create instrumentation report directory: ${reportContext.filesDir}"
        }
        reportContext.deleteFile("v39-android-room-performance.json")
        context.deleteDatabase(databaseName)
    }

    @After
    fun tearDown() {
        database?.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun currentSchemaHasQueryPlanDrivenLibraryAndDueIndexes() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestion(QuestionEntity(id = "index-future", prompt = "Future", answer = "A", dueAt = 9_000L, updatedAt = 30L))
        dao.upsertQuestion(QuestionEntity(id = "index-overdue", prompt = "Overdue", answer = "B", dueAt = 1_000L, updatedAt = 20L))
        dao.upsertQuestion(QuestionEntity(id = "index-new", prompt = "New", answer = "C", dueAt = null, updatedAt = 10L))

        val db = database!!.openHelper.readableDatabase
        val indexNames = mutableSetOf<String>()
        db.query("PRAGMA index_list('questions')").use { cursor ->
            val nameColumn = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) indexNames += cursor.getString(nameColumn)
        }
        assertTrue(indexNames.contains("index_questions_updatedAt_id"))
        assertTrue(indexNames.contains("index_questions_dueAt_id"))

        assertEquals(
            listOf("index-new", "index-overdue"),
            dao.snapshotStudyQueueIds("Due", 5_000L, 10)
        )
    }


    @Test
    fun databaseTypeFiltersAndStudyQueuesMatchLegacyCasingAndWhitespace() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "legacy-matching", prompt = "Match", answer = "{}", type = "\t mAtChInG \n"),
            QuestionEntity(id = "canonical-ordering", prompt = "Order", answer = "[]", type = "Ordering")
        ))

        val matchingCount = dao.countLibraryRows(
            "", "Matching", "All", "All", "", "", "", "", "", "", "",
            "", "", "", "", "", "All"
        )
        assertEquals(1, matchingCount)

        val filteredSnapshot = QuestionRepository(dao).createStudyQueueSnapshot(
            StudyQueueQuery(mode = "All", questionType = "Matching", limit = 20), 0L
        )
        assertEquals(listOf("legacy-matching"), filteredSnapshot)

        val examSnapshot = QuestionRepository(dao).createStudyQueueSnapshot(
            StudyQueueQuery(mode = "Exam", questionType = "Matching", limit = 20), 0L
        )
        assertEquals(listOf("legacy-matching"), examSnapshot)

        val unfilteredSnapshot = dao.snapshotUnfilteredAllStudyQueueIds(
            QuestionFormatRegistry.standardReviewTypes(), 20
        )
        assertTrue(unfilteredSnapshot.contains("legacy-matching"))
    }

    @Test
    fun studyFailureLogsUseStableIdTieBreakForEqualTimestamps() = runBlocking {
        val dao = openDatabase().dao()
        val timestamp = 42_000L
        dao.insertStudyFailureLog(StudyFailureLogEntity(
            id = "log-b", questionId = "q", questionPrompt = "Prompt", questionType = "MCQ",
            subject = "Physics", chapter = "1", failureCategory = "TIMEOUT", message = "B",
            durationMillis = 3_000L, occurredAt = timestamp
        ))
        dao.insertStudyFailureLog(StudyFailureLogEntity(
            id = "log-a", questionId = "q", questionPrompt = "Prompt", questionType = "MCQ",
            subject = "Physics", chapter = "1", failureCategory = "TIMEOUT", message = "A",
            durationMillis = 3_000L, occurredAt = timestamp
        ))

        assertEquals(listOf("log-b", "log-a"), dao.observeStudyFailureLogs().first().map { it.id })
    }

    @Test
    fun studyLogDatabasePagesKeepGlobalInsightsAndIncidentHistoryIndependent() = runBlocking {
        val db = openDatabase()
        val dao = db.dao()
        val base = 1_700_000_000_000L
        dao.insertStudyFailureLog(StudyFailureLogEntity(
            id = "paged-log-03", questionId = "paged-q1", questionPrompt = "Question one", questionType = "MCQ",
            subject = "Physics", chapter = "1", failureCategory = "TIMEOUT", message = "third", durationMillis = 30L,
            occurredAt = base + 3L
        ))
        dao.insertStudyFailureLog(StudyFailureLogEntity(
            id = "paged-log-02", questionId = "paged-q1", questionPrompt = "Question one", questionType = "MCQ",
            subject = "Physics", chapter = "1", failureCategory = "TIMEOUT", message = "second", durationMillis = 20L,
            occurredAt = base + 2L, isRead = true
        ))
        dao.insertStudyFailureLog(StudyFailureLogEntity(
            id = "paged-log-01", questionId = "paged-q1", questionPrompt = "Question one", questionType = "MCQ",
            subject = "Physics", chapter = "1", failureCategory = "TIMEOUT", message = "first", durationMillis = 10L,
            occurredAt = base + 1L, isResolved = true
        ))
        dao.insertStudyFailureLog(StudyFailureLogEntity(
            id = "paged-log-other", questionId = "paged-q2", questionPrompt = "Question two", questionType = "Cloze",
            subject = "Math", chapter = "2", failureCategory = "INVALID_PAYLOAD", message = "other", durationMillis = 10L,
            occurredAt = base
        ))

        val query = StudyLogQuery(resolution = "open", category = "TIMEOUT")
        val repository = StudyLogRepository(dao, db)
        val snapshot = repository.loadInitialSnapshot(query, 2)
        val first = snapshot.rows
        assertEquals(listOf("paged-log-03", "paged-log-02"), first.map { it.id })
        assertEquals(2, snapshot.totalCount)
        dao.insertStudyFailureLog(StudyFailureLogEntity(
            id = "paged-log-concurrent-newer", questionId = "paged-q1", questionPrompt = "Question one", questionType = "MCQ",
            subject = "Physics", chapter = "1", failureCategory = "TIMEOUT", message = "late insert", durationMillis = 5L,
            occurredAt = base + 4L
        ))
        val second = repository.loadPage(
            query, StudyLogCursor(first.last().occurredAt, first.last().id), 2, snapshot.upperBound
        )
        assertTrue("A later insert must not shift the captured page sequence", second.isEmpty())

        val aggregate = dao.observeStudyFailureLogAggregate().first()
        assertEquals(5, aggregate.total)
        assertEquals(4, aggregate.unread)
        assertEquals(1, aggregate.resolved)
        assertEquals(4, aggregate.unresolved)
        val incident = dao.observeStudyFailureIncidentSummaries().first().single()
        assertEquals("paged-q1", incident.questionId)
        assertEquals("TIMEOUT", incident.failureCategory)
        assertEquals(4, incident.failureCount)
        assertEquals(3, incident.unresolvedCount)
        assertEquals(1, incident.resolvedCount)
        assertEquals(4, dao.getStudyFailureIncidentHistory("paged-q1", "TIMEOUT").size)

        val exportedIds = mutableListOf<String>()
        repository.forEachExportPage(StudyLogQuery(), pageSize = 2) { chunk -> exportedIds += chunk.map { it.id } }
        assertEquals(listOf("paged-log-concurrent-newer", "paged-log-03", "paged-log-02", "paged-log-01", "paged-log-other"), exportedIds)
        // Matching bulk actions are global, not limited to the first-page snapshot.
        // The newer concurrent insert is therefore included in the three open TIMEOUT rows.
        assertEquals(3, repository.markMatchingResolved(StudyLogQuery(resolution = "open", category = "TIMEOUT"), true))
        assertEquals(0, repository.count(StudyLogQuery(resolution = "open", category = "TIMEOUT")))
        // The originally resolved row remains unread; bulk resolve must not rewrite read state.
        assertEquals(1, repository.count(StudyLogQuery(resolution = "resolved", unreadOnly = true, category = "TIMEOUT")))
    }

    @Test
    fun questionVersionIdentityProjectionsReturnOnlyRelevantHistoryRows() = runBlocking {
        val dao = openDatabase().dao()
        dao.insertQuestionVersions(listOf(
            QuestionVersionEntity("projection-v1", "projection-q1", 1, 100L, "snapshot-one"),
            QuestionVersionEntity("projection-v2", "projection-q1", 2, 200L, "snapshot-two"),
            QuestionVersionEntity("projection-v3", "projection-q2", 1, 300L, "snapshot-three")
        ))

        val forQuestion = dao.getQuestionVersionIdentityRowsForQuestions(listOf("projection-q1"))
        assertEquals(setOf("projection-v1", "projection-v2"), forQuestion.map { it.id }.toSet())
        assertEquals(setOf("snapshot-one", "snapshot-two"), forQuestion.map { it.snapshotJson }.toSet())

        // Stable-ID lookup must still find a collision whose row belongs to another question.
        val byIncomingId = dao.getQuestionVersionIdentityRowsByIds(listOf("projection-v3"))
        assertEquals(listOf(QuestionVersionIdentityRow(
            "projection-v3", "projection-q2", 1, "snapshot-three"
        )), byIncomingId)
    }


    @Test
    fun tagMaintenanceKeysetPagesDoNotSkipRowsWhenEachPageRemovesTheTag() = runBlocking {
        val dao = openDatabase().dao()
        val total = 650
        dao.upsertQuestions((0 until total).map { index ->
            QuestionEntity(
                id = "tag-page-${index.toString().padStart(4, '0')}",
                prompt = "Question $index", answer = "Answer", tagsCsv = "energy, physics"
            )
        })

        var afterId = ""
        var processed = 0
        while (true) {
            val page = dao.getQuestionsUsingTagAfter("energy", afterId, 300)
            if (page.isEmpty()) break
            processed += page.size
            dao.upsertQuestions(page.map { it.copy(tagsCsv = "physics") })
            afterId = page.last().id
        }

        assertEquals(total, processed)
        assertEquals(0, dao.countQuestionsUsingTag("energy"))
        assertEquals(total, dao.countQuestionsUsingTag("physics"))
    }

    @Test
    fun currentSchemaPersistsAndReadsEveryCoreStudyRecord() = runBlocking {
        val firstOpen = openDatabase()
        val dao = firstOpen.dao()
        val question = QuestionEntity(
            id = "runtime-q1", prompt = "What is 2 + 2?", answer = "4",
            subject = "Mathematics", sourceTitle = "Runtime test", sourceDetail = "page 1"
        )
        dao.upsertQuestion(question)
        dao.upsertCollection(CollectionEntity("runtime-c1", "Runtime collection"))
        dao.insertLinks(listOf(QuestionCollectionCrossRef(question.id, "runtime-c1")))
        dao.upsertSettings(StudySettingsEntity(desiredRetention = 0.92))
        dao.upsertTag(TagEntity("runtime-t1", "runtime"))
        dao.upsertContentBlocks(listOf(QuestionContentBlockEntity(
            id = "runtime-b1", questionId = question.id, position = 0,
            kind = "TEXT", text = "A persisted block"
        )))
        dao.upsertQuestionParts(listOf(QuestionPartEntity(
            id = "runtime-p1", questionId = question.id, position = 0,
            prompt = "Part A", answer = "4", points = 2.0,
            absoluteTolerance = 0.01, acceptedAnswers = "four"
        )))
        dao.insertReviewLog(ReviewLogEntity(
            id = "runtime-r1", questionId = question.id, reviewedAt = 100L,
            rating = "Good", wasCorrect = true
        ))
        dao.upsertStudySessionPreset(StudySessionPresetEntity(
            id = "runtime-s1", name = "Runtime session", collectionId = "runtime-c1"
        ))
        dao.upsertExamAttempt(ExamAttemptEntity(
            id = "runtime-e1", startedAt = 100L, completedAt = 200L,
            durationSeconds = 100, questionCount = 1, answeredCount = 1,
            markedCount = 0, earnedPoints = 2.0, possiblePoints = 2.0,
            scorePercent = 100.0, itemsJson = "[]"
        ))
        dao.insertQuestionVersion(QuestionVersionEntity(
            id = "runtime-v1", questionId = question.id, versionNumber = 1,
            savedAt = 200L, snapshotJson = "{}"
        ))
        dao.upsertSavedFilterPreset(SavedFilterPresetEntity(
            id = "runtime-f1", name = "Runtime filter", sourceTitle = "Runtime test",
            createdAfter = "2026-01-01"
        ))
        dao.insertStudyFailureLog(StudyFailureLogEntity(
            id = "runtime-log1", questionId = question.id, questionPrompt = question.prompt,
            questionType = "Derivation", subject = question.subject, chapter = "Chapter 1",
            failureCategory = "TIMEOUT", message = "Exceeded 3 seconds", durationMillis = 3_000L,
            occurredAt = 300L
        ))

        assertNotNull(dao.getQuestion(question.id))
        assertEquals(listOf("runtime-c1"), dao.getCollectionIds(question.id))
        assertEquals(1, dao.getContentBlocks(question.id).size)
        assertEquals("A persisted block", dao.getContentBlocks(question.id).single().text)
        assertEquals(0.01, dao.getQuestionParts(question.id).single().absoluteTolerance, 0.0)
        assertEquals(1, dao.getAllReviewLogs().size)
        assertEquals(1, dao.getAllExamAttempts().size)
        assertEquals(1, dao.getAllQuestionVersions().size)
        assertEquals(1, dao.getAllTags().size)
        assertEquals(1, dao.getAllSavedFilterPresets().size)
        assertEquals(1, dao.observeStudyFailureLogs().first().size)
        assertEquals(1, dao.observeUnreadStudyFailureCount().first())
        dao.markStudyFailureLogRead("runtime-log1")
        assertEquals(0, dao.observeUnreadStudyFailureCount().first())
        assertEquals(0.92, dao.getSettings()?.desiredRetention ?: 0.0, 0.0)

        firstOpen.close()
        database = null

        val reopened = openDatabase()
        val reopenedDao = reopened.dao()
        assertEquals("What is 2 + 2?", reopenedDao.getQuestion(question.id)?.prompt)
        assertEquals("Runtime collection", reopenedDao.getAllCollections().single().name)
        assertEquals("runtime", reopenedDao.getAllTags().single().name)
        assertTrue(reopenedDao.getAllExamAttempts().single().scorePercent == 100.0)
    }

    @Test
    fun dashboardAndProgressAggregatesAreComputedByRoom() = runBlocking {
        val dao = openDatabase().dao()
        val now = System.currentTimeMillis()
        dao.upsertCollection(CollectionEntity("aggregate-c1", "Aggregate collection"))
        dao.upsertQuestion(QuestionEntity(
            id = "aggregate-new", prompt = "New card", answer = "A",
            learningState = "New", dueAt = null, reviewCount = 2
        ))
        dao.upsertQuestion(QuestionEntity(
            id = "aggregate-mastered", prompt = "Mastered card", answer = "B",
            learningState = "Review", dueAt = now + 86_400_000L, fsrsStability = 30.0, reviewCount = 3
        ))
        dao.upsertQuestion(QuestionEntity(
            id = "aggregate-learning", prompt = "Learning card", answer = "C",
            learningState = "Learning", dueAt = now + 86_400_000L
        ))
        dao.insertReviewLog(ReviewLogEntity(
            id = "aggregate-log-1", questionId = "aggregate-new", reviewedAt = now,
            rating = "Good", wasCorrect = true
        ))
        dao.insertReviewLog(ReviewLogEntity(
            id = "aggregate-log-2", questionId = "aggregate-new", reviewedAt = now - 2L * 86_400_000L,
            rating = "Again", wasCorrect = false
        ))

        val home = dao.observeHomeDashboardStats(now).first()
        assertEquals(3, home.questionCount)
        assertEquals(1, home.collectionCount)
        assertEquals(5, home.reviewCount)
        assertEquals(1, home.dueCount)

        val progress = dao.observeProgressCoreStats(
            now, now - 30L * 86_400_000L, now - 7L * 86_400_000L
        ).first()
        assertEquals(3, progress.questionCount)
        assertEquals(1, progress.newCount)
        assertEquals(1, progress.learningCount)
        assertEquals(1, progress.masteredCount)
        assertEquals(2, progress.totalReviews)
        assertEquals(2, progress.scoredReviews)
        assertEquals(1, progress.correctReviews)
        assertEquals(2, progress.recentScoredReviews)
        assertEquals(1, progress.recentCorrectReviews)
        assertEquals(2, progress.lastSevenDays)
        assertEquals(2, progress.activeReviewDays)
    }

    @Test
    fun structuredBlockKindsAndOfflineImagePayloadPersistAcrossReopen() = runBlocking {
        val firstOpen = openDatabase()
        val dao = firstOpen.dao()
        val questionId = "rich-runtime-q"
        dao.upsertQuestion(QuestionEntity(id = questionId, prompt = "Rich content", answer = "Saved"))
        val blocks = listOf(
            QuestionContentBlockEntity(
                id = "rich-text", questionId = questionId, position = 0,
                kind = "TEXT", text = "A paragraph"
            ),
            QuestionContentBlockEntity(
                id = "rich-hint", questionId = questionId, position = 1,
                kind = "HINT", text = "A learner-revealed hint"
            ),
            QuestionContentBlockEntity(
                id = "rich-image", questionId = questionId, position = 2,
                kind = "IMAGE", mediaBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/pXcAAAAASUVORK5CYII=", mediaMimeType = "image/png",
                altText = "Offline diagram"
            ),
            QuestionContentBlockEntity(
                id = "rich-table", questionId = questionId, position = 3,
                kind = "TABLE", text = "x | y\n1 | 2"
            ),
            QuestionContentBlockEntity(
                id = "rich-graph", questionId = questionId, position = 4,
                kind = "GRAPH", text = "0,1\n1,2"
            )
        )
        dao.upsertContentBlocks(blocks)

        assertEquals(5, dao.getContentBlocks(questionId).size)
        firstOpen.close()
        database = null

        val reopened = openDatabase()
        val restored = reopened.dao().getContentBlocks(questionId).sortedBy { it.position }
        assertEquals(listOf("TEXT", "HINT", "IMAGE", "TABLE", "GRAPH"), restored.map { it.kind })
        assertEquals("A learner-revealed hint", restored[1].text)
        assertEquals("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/pXcAAAAASUVORK5CYII=", restored[2].mediaBase64)
        assertEquals("image/png", restored[2].mediaMimeType)
        assertEquals("Offline diagram", restored[2].altText)
        assertEquals("x | y\n1 | 2", restored[3].text)
        assertEquals("0,1\n1,2", restored[4].text)
    }


    @Test
    fun richContentHydrationIsScopedToActiveQuestionAndExamSnapshot() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestion(QuestionEntity(id = "lazy-a", prompt = "A", answer = "A"))
        dao.upsertQuestion(QuestionEntity(id = "lazy-b", prompt = "B", answer = "B"))
        dao.upsertContentBlocks(listOf(
            QuestionContentBlockEntity(id = "lazy-block-a", questionId = "lazy-a", position = 0, kind = "TEXT", text = "A only"),
            QuestionContentBlockEntity(id = "lazy-block-b", questionId = "lazy-b", position = 0, kind = "TEXT", text = "B only")
        ))
        dao.upsertQuestionParts(listOf(
            QuestionPartEntity(id = "lazy-part-a", questionId = "lazy-a", position = 0, prompt = "Part A", answer = "A"),
            QuestionPartEntity(id = "lazy-part-b", questionId = "lazy-b", position = 0, prompt = "Part B", answer = "B")
        ))

        assertEquals(listOf("lazy-block-a"), dao.getContentBlocks("lazy-a").map { it.id })
        assertEquals(listOf("lazy-part-a", "lazy-part-b"), dao.getQuestionPartsForQuestions(listOf("lazy-a", "lazy-b")).map { it.id })
        assertEquals(listOf("lazy-part-b"), dao.getQuestionPartsForQuestions(listOf("lazy-b")).map { it.id })
    }

    @Test
    fun clozeQuestionCanBeVersionedAndAddedToCollection() = runBlocking {
        val dao = openDatabase().dao()
        val question = QuestionEntity(
            id = "cloze-collection-q",
            prompt = "The powerhouse is {{c1::mitochondrion::organelle}} and it makes {{c2::ATP}}.",
            answer = "mitochondrion; ATP",
            type = "Cloze",
            latex = "E = mc^2"
        )
        dao.upsertQuestion(question)
        dao.upsertCollection(CollectionEntity("cloze-collection", "Cloze collection"))

        val oldIds = dao.getCollectionIds(question.id)
        val snapshot = QuestionVersionRules.createSnapshot(question, emptyList(), emptyList(), oldIds)
        dao.insertQuestionVersion(QuestionVersionEntity(
            id = "cloze-collection-version", questionId = question.id, versionNumber = 1,
            savedAt = System.currentTimeMillis(), snapshotJson = snapshot
        ))
        val newIds = CollectionMembershipRules.update(oldIds, "cloze-collection", add = true)
        dao.clearQuestionCollections(question.id)
        dao.insertLinks(newIds.map { QuestionCollectionCrossRef(question.id, it) })
        dao.upsertQuestion(question.copy(updatedAt = System.currentTimeMillis()))

        assertEquals(listOf("cloze-collection"), dao.getCollectionIds(question.id))
        val persisted = dao.getQuestion(question.id) ?: error("Cloze question was not persisted")
        assertEquals("Cloze", persisted.type)
        assertEquals(question.prompt, persisted.prompt)
        assertEquals(listOf("cloze-collection-version"), dao.getAllQuestionVersions().map { it.id })
        val restored = QuestionVersionRules.restore(snapshot, persisted)
        assertEquals(question.prompt, restored.question.prompt)
        assertEquals(listOf("cloze-collection"), newIds)
    }

    @Test
    fun deletingQuestionCascadesDependentContentAndReviewRows() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestion(QuestionEntity(id = "cascade-q", prompt = "p", answer = "a"))
        dao.upsertContentBlocks(listOf(QuestionContentBlockEntity(
            id = "cascade-b", questionId = "cascade-q", position = 0, kind = "TEXT"
        )))
        dao.upsertQuestionParts(listOf(QuestionPartEntity(
            id = "cascade-p", questionId = "cascade-q", position = 0, prompt = "p", answer = "a"
        )))
        dao.insertReviewLog(ReviewLogEntity(
            id = "cascade-r", questionId = "cascade-q", reviewedAt = 1L, rating = "Good"
        ))

        dao.deleteQuestion("cascade-q")

        assertTrue(dao.getContentBlocks("cascade-q").isEmpty())
        assertTrue(dao.getQuestionParts("cascade-q").isEmpty())
        assertTrue(dao.getAllReviewLogs().isEmpty())
    }

    @Test
    fun deletingCollectionClearsLinksAndBothKindsOfSavedPresetReferences() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestion(QuestionEntity(id = "collection-q", prompt = "p", answer = "a"))
        dao.upsertCollection(CollectionEntity("collection-c", "Collection to delete"))
        dao.insertLinks(listOf(QuestionCollectionCrossRef("collection-q", "collection-c")))
        dao.upsertSavedFilterPreset(SavedFilterPresetEntity(
            id = "collection-filter", name = "Filter", collectionId = "collection-c"
        ))
        dao.upsertStudySessionPreset(StudySessionPresetEntity(
            id = "collection-session", name = "Session", collectionId = "collection-c"
        ))

        // Mirrors the transaction used by the collection-delete UI. Saved-filter
        // references use Room's SET_NULL foreign key; session presets store a
        // string criterion and therefore require explicit cleanup first.
        dao.clearStudySessionCollection("collection-c")
        dao.deleteCollection("collection-c")

        assertTrue(dao.getCollectionIds("collection-q").isEmpty())
        assertTrue(dao.getAllSavedFilterPresets().single().collectionId == null)
        assertEquals("", dao.getAllStudySessionPresets().single().collectionId)
        assertTrue(dao.getAllCollections().isEmpty())
    }


    @Test
    fun savedStudySessionsObserveCreateRenameAndDeleteWithStableIds() = runBlocking {
        val dao = openDatabase().dao()
        val morning = StudySessionPresetEntity(
            id = "session-morning", name = "Morning", mode = "Forgotten",
            subject = "Biology", questionLimit = 25, createdAt = 100L, updatedAt = 100L
        )
        val evening = StudySessionPresetEntity(
            id = "session-evening", name = "Evening", mode = "Practice",
            subject = "Physics", questionLimit = 40, createdAt = 200L, updatedAt = 200L
        )

        dao.upsertStudySessionPreset(evening)
        dao.upsertStudySessionPreset(morning)
        val created = dao.observeStudySessionPresets().first()
        assertEquals(listOf("session-evening", "session-morning"), created.map { it.id })
        assertEquals("Forgotten", created.last().mode)

        val renamed = morning.copy(name = "  Biology recovery  ".trim(), updatedAt = 300L)
        dao.upsertStudySessionPreset(renamed)
        val afterRename = dao.observeStudySessionPresets().first()
        assertEquals(listOf("session-morning", "session-evening"), afterRename.map { it.id })
        assertEquals("Biology recovery", afterRename.first().name)
        assertEquals(100L, afterRename.first().createdAt)
        assertEquals(300L, afterRename.first().updatedAt)
        assertEquals("Forgotten", afterRename.first().mode)

        dao.deleteStudySessionPreset("session-evening")
        val afterDelete = dao.observeStudySessionPresets().first()
        assertEquals(listOf("session-morning"), afterDelete.map { it.id })
    }

    @Test
    fun pagedLibraryUsesLightweightRowsStableOrderingAndDatabaseFilters() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "page-b", prompt = "Alpha prompt", answer = "hidden answer", subject = "Biology", type = "Flashcard", updatedAt = 200L, tagsCsv = "cell,energy"),
            QuestionEntity(id = "page-a", prompt = "Alpha prompt", answer = "another hidden answer", subject = "Biology", type = "MCQ", updatedAt = 200L, tagsCsv = "cell"),
            QuestionEntity(id = "page-c", prompt = "Beta prompt", answer = "Gamma", subject = "Physics", type = "Flashcard", updatedAt = 100L)
        ))
        val source = dao.pageLibraryRows(
            query = "", type = "All", status = "All", difficulty = "All",
            subject = "", chapter = "", topic = "", tag = "", exam = "",
            sourceTitle = "", sourceDetail = "", createdAfter = "", createdBefore = "",
            updatedAfter = "", updatedBefore = "", collectionId = "", performance = "All"
        )
        val result = source.load(PagingSource.LoadParams.Refresh(null, 2, false))
        assertTrue(result is PagingSource.LoadResult.Page)
        val rows = (result as PagingSource.LoadResult.Page).data
        assertEquals(listOf("page-a", "page-b"), rows.map { it.id })
        assertEquals("Alpha prompt", rows.first().prompt)
        assertEquals(3, dao.countLibraryRows(
            "", "All", "All", "All", "", "", "", "", "", "", "",
            "", "", "", "", "", "All"
        ))
        assertEquals(2, dao.countLibraryRows(
            "", "flashcard", "All", "All", "", "", "", "", "", "", "",
            "", "", "", "", "", "All"
        ))
        assertEquals(2, dao.countLibraryRows(
            "", "All", "All", "All", "Biology", "", "", "", "", "", "",
            "", "", "", "", "", "All"
        ))
        assertEquals(1, dao.countLibraryRows(
            "another hidden answer", "All", "All", "All", "", "", "", "", "", "", "",
            "", "", "", "", "", "All"
        ))
        assertEquals(1, dao.countLibraryRows(
            "", "All", "All", "All", "", "", "", "energy", "", "", "",
            "", "", "", "", "", "All"
        ))
        // Preserve the previous Library's case-insensitive substring tag match.
        assertEquals(1, dao.countLibraryRows(
            "", "All", "All", "All", "", "", "", "NER", "", "", "",
            "", "", "", "", "", "All"
        ))
        assertEquals(2, dao.countQuestionsUsingTag("cell"))
        assertEquals("page-b", dao.getQuestionsUsingTagAfter("energy", "", 10).single().id)
        dao.upsertQuestion(QuestionEntity(id = "page-new", prompt = "Newest", answer = "answer", updatedAt = 300L))

        // Room delivers invalidation notifications asynchronously through its
        // InvalidationTracker. The write can finish before PagingSource.invalid
        // is flipped, so wait for the notification instead of asserting in the
        // same coroutine turn (which made this instrumentation test flaky).
        withTimeout(5_000L) {
            while (!source.invalid) delay(10L)
        }
        assertTrue("Room must invalidate a page when its observed table changes", source.invalid)
    }

    @Test
    fun studyQueueSnapshotHasStableIdsAndLoadsCardsInSnapshotOrder() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "queue-c", prompt = "C", answer = "C", dueAt = 300L),
            QuestionEntity(id = "queue-a", prompt = "A", answer = "A", dueAt = 100L),
            QuestionEntity(id = "queue-b", prompt = "B", answer = "B", dueAt = 200L)
        ))
        val repository = QuestionRepository(dao)
        val snapshot = repository.createStudyQueueSnapshot("Due", now = 250L, limit = 10)
        assertEquals(listOf("queue-a", "queue-b"), snapshot)
        // A review changes due/sort values after session creation; the snapshot order remains authoritative.
        dao.upsertQuestion(dao.getQuestion("queue-a")!!.copy(dueAt = 900L, updatedAt = 999L))
        val cards = repository.loadStudyQueueCards(snapshot)
        assertEquals(snapshot, cards.map { it.id })
        assertEquals(2, cards.size)
    }

    @Test
    fun emptyStudyQueueSnapshotStaysEmptyUntilExplicitRefresh() = runBlocking {
        val dao = openDatabase().dao()
        val repository = QuestionRepository(dao)
        val query = StudyQueueQuery(mode = "Due", limit = 20)

        val initialSnapshot = repository.createStudyQueueSnapshot(query, now = 100L)
        assertTrue(initialSnapshot.isEmpty())

        // A session is a point-in-time ID snapshot: a question added later must not
        // silently appear in the already-started empty session.
        dao.upsertQuestion(QuestionEntity(
            id = "empty-snapshot-later-question", prompt = "Added later", answer = "A",
            type = "Flashcard", learningState = "New", dueAt = null
        ))
        assertTrue(repository.loadStudyQueueCards(initialSnapshot).isEmpty())

        // An explicit new session takes a fresh snapshot and sees the new question.
        val refreshedSnapshot = repository.createStudyQueueSnapshot(query, now = 100L)
        assertEquals(listOf("empty-snapshot-later-question"), refreshedSnapshot)
    }

    @Test
    fun unfilteredStudyQueueFastPathsPreserveDueAndAllModeSemantics() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "fast-due-null", prompt = "Null due", answer = "A", type = "Flashcard", learningState = "New", dueAt = null, updatedAt = 10L),
            QuestionEntity(id = "fast-due-first-b", prompt = "First due B", answer = "B", type = "MCQ", learningState = "Review", dueAt = 50L, updatedAt = 20L),
            QuestionEntity(id = "fast-due-first-a", prompt = "First due A", answer = "A", type = "Flashcard", learningState = "Review", dueAt = 50L, updatedAt = 19L),
            QuestionEntity(id = "fast-due-last", prompt = "Last due", answer = "C", type = "Flashcard", learningState = "Review", dueAt = 100L, updatedAt = 30L),
            QuestionEntity(id = "fast-future", prompt = "Future", answer = "D", type = "Flashcard", learningState = "Review", dueAt = 101L, updatedAt = 40L),
            QuestionEntity(id = "fast-numerical", prompt = "Numerical", answer = "E", type = "Numerical", learningState = "Review", dueAt = 1L, updatedAt = 50L),
            QuestionEntity(id = "fast-space-subject", prompt = "Whitespace filter", answer = "F", subject = " ", type = "Flashcard", learningState = "Review", dueAt = 25L, updatedAt = 60L)
        ))
        val repository = QuestionRepository(dao)

        assertEquals(
            listOf("fast-due-null", "fast-space-subject", "fast-due-first-a", "fast-due-first-b", "fast-due-last"),
            repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "Due", limit = 20), now = 100L)
        )
        assertEquals(
            listOf("fast-due-null"),
            repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "DueNew", limit = 20), now = 100L)
        )
        assertEquals(
            listOf("fast-space-subject", "fast-due-first-a", "fast-due-first-b", "fast-due-last"),
            repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "DueReview", limit = 20), now = 100L)
        )
        assertEquals(
            listOf("fast-space-subject", "fast-future", "fast-due-last", "fast-due-first-b", "fast-due-first-a", "fast-due-null"),
            repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "All", limit = 20), now = 100L)
        )
        // Whitespace is a non-empty value to the Room query contract, so it must bypass the fast path.
        assertEquals(
            listOf("fast-space-subject"),
            repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "Due", subject = " ", limit = 20), now = 100L)
        )
    }

    @Test
    fun studyQueueSnapshotAppliesPresetFiltersAndModeOrderingInDatabase() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertCollection(CollectionEntity("queue-collection", "Queue collection"))
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "sq-weak", prompt = "Weak", answer = "A", subject = "Math", chapter = "Algebra", topic = "Linear", tagsCsv = "exam,core", difficulty = "Hard", exam = "Board", type = "MCQ", status = "Verified", reviewCount = 3, correctCount = 0, incorrectCount = 3, createdAt = 100L, dueAt = 100L, updatedAt = 100L),
            QuestionEntity(id = "sq-strong", prompt = "Strong", answer = "B", subject = "Math", chapter = "Algebra", topic = "Linear", tagsCsv = "core", difficulty = "Hard", exam = "Board", type = "MCQ", status = "Verified", reviewCount = 3, correctCount = 3, incorrectCount = 0, createdAt = 100L, dueAt = 200L, updatedAt = 200L),
            QuestionEntity(id = "sq-other", prompt = "Other", answer = "C", subject = "Physics", chapter = "Waves", topic = "Sound", tagsCsv = "exam", difficulty = "Easy", exam = "School", type = "Flashcard", status = "Draft", dueAt = 50L, updatedAt = 300L),
            QuestionEntity(id = "sq-numerical", prompt = "Numerical template", answer = "template", type = "Numerical", status = "Verified", dueAt = 25L, updatedAt = 50L)
        ))
        dao.insertLinks(listOf(QuestionCollectionCrossRef("sq-weak", "queue-collection"), QuestionCollectionCrossRef("sq-strong", "queue-collection")))
        // Read the two ordering keys back from Room before exercising the repository.
        // This catches persistence/default/column-mapping drift separately from SQL ordering.
        val persistedOrderingRows = dao.getQuestionsByIds(listOf("sq-weak", "sq-strong")).associateBy { it.id }
        assertEquals(100L, persistedOrderingRows.getValue("sq-weak").createdAt)
        assertEquals(100L, persistedOrderingRows.getValue("sq-strong").createdAt)
        assertEquals("Math", persistedOrderingRows.getValue("sq-weak").subject)
        assertEquals("Math", persistedOrderingRows.getValue("sq-strong").subject)

        val repository = QuestionRepository(dao)
        val weak = repository.createStudyQueueSnapshot(
            StudyQueueQuery(
                mode = "Weakest", subject = "Math", chapter = "Algebra", presetTopic = "Linear",
                tag = "core", difficulty = "Hard", exam = "Board", questionType = "MCQ",
                status = "Verified", collectionId = "queue-collection", performance = "Weak", limit = 20
            ), now = 250L
        )
        assertEquals(listOf("sq-weak"), weak)
        val due = repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "Due", limit = 20), now = 150L)
        assertEquals(listOf("sq-other", "sq-weak"), due)
        assertFalse(due.contains("sq-numerical"))
        val allReview = repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "All", limit = 20), now = 250L)
        assertFalse(allReview.contains("sq-numerical"))
        val ordered = repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "Ordered", limit = 20), now = 250L)
        assertEquals(listOf("sq-strong", "sq-weak", "sq-other"), ordered)
    }


    @Test
    fun forgottenRecoveryQueueIncludesOnlyLapsedCardsAndPrioritizesRepeatedLapses() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "forgotten-one-lapse", prompt = "One lapse", answer = "A", type = "Flashcard", lapseCount = 1, incorrectCount = 2, dueAt = 10L, updatedAt = 10L),
            QuestionEntity(id = "forgotten-many-lapses", prompt = "Many lapses", answer = "B", type = "MCQ", lapseCount = 4, incorrectCount = 6, dueAt = 50L, updatedAt = 20L),
            QuestionEntity(id = "forgotten-two-lapses", prompt = "Two lapses", answer = "C", type = "Flashcard", lapseCount = 2, incorrectCount = 8, dueAt = 5L, updatedAt = 30L),
            QuestionEntity(id = "never-lapsed", prompt = "Never lapsed", answer = "D", type = "Flashcard", lapseCount = 0, incorrectCount = 9, dueAt = 1L, updatedAt = 40L),
            QuestionEntity(id = "forgotten-numerical", prompt = "Numerical", answer = "2", type = "Numerical", lapseCount = 8, dueAt = 1L, updatedAt = 50L)
        ))
        val ids = QuestionRepository(dao).createStudyQueueSnapshot(
            StudyQueueQuery(mode = "Forgotten", limit = 20), now = 100L
        )
        assertEquals(listOf("forgotten-many-lapses", "forgotten-two-lapses", "forgotten-one-lapse"), ids)
    }

    @Test
    fun forgottenRecoveryPreservesSavedSessionFiltersAndSessionLimit() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "fr-match", prompt = "Matching lapsed", answer = "A", subject = "Math", chapter = "Algebra", tagsCsv = "core,exam", difficulty = "Hard", status = "Verified", type = "Flashcard", lapseCount = 5, incorrectCount = 7, dueAt = 20L),
            QuestionEntity(id = "fr-wrong-subject", prompt = "Physics lapsed", answer = "B", subject = "Physics", chapter = "Algebra", tagsCsv = "core", difficulty = "Hard", status = "Verified", type = "Flashcard", lapseCount = 9, incorrectCount = 9, dueAt = 10L),
            QuestionEntity(id = "fr-wrong-tag", prompt = "Missing tag", answer = "C", subject = "Math", chapter = "Algebra", tagsCsv = "extra", difficulty = "Hard", status = "Verified", type = "Flashcard", lapseCount = 8, incorrectCount = 8, dueAt = 10L),
            QuestionEntity(id = "fr-strong", prompt = "Strong performance", answer = "D", subject = "Math", chapter = "Algebra", tagsCsv = "core", difficulty = "Hard", status = "Verified", type = "Flashcard", lapseCount = 7, incorrectCount = 1, correctCount = 4, reviewCount = 5, dueAt = 10L),
            QuestionEntity(id = "fr-unlapsed", prompt = "Never lapsed", answer = "E", subject = "Math", chapter = "Algebra", tagsCsv = "core", difficulty = "Hard", status = "Verified", type = "Flashcard", lapseCount = 0, incorrectCount = 9, dueAt = 1L)
        ))

        val repository = QuestionRepository(dao)
        val query = StudyQueueQuery(
            mode = "Forgotten", subject = "Math", chapter = "Algebra", tag = "core",
            difficulty = "Hard", status = "Verified", performance = "Weak", limit = 1
        )
        val firstSnapshot = repository.createStudyQueueSnapshot(query, now = 100L)
        val secondSnapshot = repository.createStudyQueueSnapshot(query, now = 100L)

        assertEquals(listOf("fr-match"), firstSnapshot)
        assertEquals(firstSnapshot, secondSnapshot)
    }

    @Test
    fun forgottenRecoverySavedSessionPersistsAcrossRoomReopenAndRestoresFilters() = runBlocking {
        val firstDao = openDatabase().dao()
        firstDao.upsertQuestions(listOf(
            QuestionEntity(
                id = "fr-persist-match", prompt = "Algebra recovery", answer = "A",
                subject = "Math", chapter = "Algebra", tagsCsv = "core,exam",
                difficulty = "Hard", status = "Verified", type = "Flashcard", exam = "Final",
                lapseCount = 4, incorrectCount = 6, dueAt = 20L
            ),
            QuestionEntity(
                id = "fr-persist-other", prompt = "Physics recovery", answer = "B",
                subject = "Physics", chapter = "Mechanics", tagsCsv = "core",
                difficulty = "Hard", status = "Verified", type = "Flashcard",
                lapseCount = 9, incorrectCount = 9, dueAt = 10L
            ),
            QuestionEntity(
                id = "fr-persist-unlapsed", prompt = "Not forgotten", answer = "C",
                subject = "Math", chapter = "Algebra", tagsCsv = "core",
                difficulty = "Hard", status = "Verified", type = "Flashcard",
                lapseCount = 0, incorrectCount = 8, dueAt = 1L
            )
        ))
        firstDao.upsertCollection(CollectionEntity("fr-persist-collection", "Recovery set"))
        firstDao.insertLinks(listOf(QuestionCollectionCrossRef("fr-persist-match", "fr-persist-collection")))
        val preset = StudySessionPresetEntity(
            id = "fr-persist-session", name = "Algebra recovery", mode = "Forgotten",
            subject = "Math", chapter = "Algebra", tag = "core", difficulty = "Hard",
            exam = "Final", questionType = "Flashcard", status = "Verified",
            performance = "Weak", collectionId = "fr-persist-collection", questionLimit = 1,
            createdAt = 100L, updatedAt = 200L
        )
        firstDao.upsertStudySessionPreset(preset)

        // A real close/reopen verifies the saved Forgotten mode and its filters are durable.
        database!!.close()
        database = null
        val reopenedDao = openDatabase().dao()
        val restored = reopenedDao.getAllStudySessionPresets().single()
        assertEquals(preset, restored)

        val restoredQuery = StudyQueueQuery(
            mode = restored.mode, subject = restored.subject, chapter = restored.chapter,
            tag = restored.tag, difficulty = restored.difficulty, exam = restored.exam,
            questionType = restored.questionType, status = restored.status,
            collectionId = restored.collectionId, performance = restored.performance,
            limit = restored.questionLimit
        )
        assertEquals(
            listOf("fr-persist-match"),
            QuestionRepository(reopenedDao).createStudyQueueSnapshot(restoredQuery, now = 300L)
        )
    }

    @Test
    fun deletingCollectionClearsOnlyMatchingSavedSessionReferencesAcrossModesAfterRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val firstDao = firstDb.dao()
        firstDao.upsertCollection(CollectionEntity("fr-delete-shared", "Shared collection"))
        firstDao.upsertCollection(CollectionEntity("fr-delete-retained", "Retained collection"))
        firstDao.upsertQuestions(listOf(
            QuestionEntity(id = "fr-delete-linked-shared", prompt = "Shared", answer = "A"),
            QuestionEntity(id = "fr-delete-linked-retained", prompt = "Retained", answer = "B")
        ))
        firstDao.insertLinks(listOf(
            QuestionCollectionCrossRef("fr-delete-linked-shared", "fr-delete-shared"),
            QuestionCollectionCrossRef("fr-delete-linked-retained", "fr-delete-retained")
        ))
        val deletedModes = listOf("Practice", "Review", "Forgotten", "Exam")
        val matchingPresets = deletedModes.mapIndexed { index, mode ->
            StudySessionPresetEntity(
                id = "fr-delete-mode-$mode", name = "Delete $mode",
                mode = mode, subject = "Physics", chapter = "Motion", topic = "Kinematics",
                tag = "core", difficulty = "Hard", exam = "MDCAT", questionType = "Numerical",
                status = "Verified", performance = "Weak",
                collectionId = "fr-delete-shared", questionLimit = 15 + index,
                createdAt = 1_000L + index, updatedAt = 2_000L + index
            )
        }
        val retained = StudySessionPresetEntity(
            id = "fr-delete-retained-session", name = "Keep retained collection",
            mode = "Forgotten", subject = "Chemistry", chapter = "Atomic structure",
            collectionId = "fr-delete-retained", questionLimit = 7,
            createdAt = 3_000L, updatedAt = 4_000L
        )
        val unrestricted = StudySessionPresetEntity(
            id = "fr-delete-unrestricted-session", name = "Keep unrestricted",
            mode = "Practice", subject = "Biology", chapter = "Cell",
            questionLimit = 9, createdAt = 5_000L, updatedAt = 6_000L
        )
        firstDao.upsertStudySessionPresets(matchingPresets + retained + unrestricted)

        // Exercise the single DAO transaction used by every collection-delete caller.
        firstDao.deleteCollectionAndDetachSavedSessions("fr-delete-shared")
        firstDb.close()
        database = null

        val reopenedDao = openDatabase().dao()
        val restored = reopenedDao.getAllStudySessionPresets().associateBy { it.id }
        matchingPresets.forEach { preset ->
            assertEquals(preset.copy(collectionId = ""), restored[preset.id])
        }
        assertEquals(retained, restored[retained.id])
        assertEquals(unrestricted, restored[unrestricted.id])
        assertEquals(listOf("fr-delete-retained"), reopenedDao.getAllCollections().map { it.id })
        assertEquals(
            listOf(QuestionCollectionCrossRef("fr-delete-linked-retained", "fr-delete-retained")),
            reopenedDao.getAllLinks()
        )
    }

    @Test
    fun collectionDeletionOperationIsIdempotentAndPreservesUnrelatedSessionsAfterRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val firstDao = firstDb.dao()
        firstDao.upsertCollection(CollectionEntity("fr-idempotent-delete", "Delete once"))
        firstDao.upsertCollection(CollectionEntity("fr-idempotent-retain", "Keep me"))
        firstDao.upsertQuestions(listOf(
            QuestionEntity(id = "fr-idempotent-delete-q", prompt = "Delete link", answer = "A"),
            QuestionEntity(id = "fr-idempotent-retain-q", prompt = "Retain link", answer = "B")
        ))
        firstDao.insertLinks(listOf(
            QuestionCollectionCrossRef("fr-idempotent-delete-q", "fr-idempotent-delete"),
            QuestionCollectionCrossRef("fr-idempotent-retain-q", "fr-idempotent-retain")
        ))
        val affected = StudySessionPresetEntity(
            id = "fr-idempotent-affected", name = "Affected Forgotten", mode = "Forgotten",
            subject = "Physics", chapter = "Waves", tag = "core", difficulty = "Hard",
            collectionId = "fr-idempotent-delete", questionLimit = 17,
            createdAt = 9_000L, updatedAt = 10_000L
        )
        val retained = StudySessionPresetEntity(
            id = "fr-idempotent-retained", name = "Retained Exam", mode = "Exam",
            subject = "Chemistry", chapter = "Atoms", exam = "MDCAT",
            collectionId = "fr-idempotent-retain", questionLimit = 21,
            createdAt = 11_000L, updatedAt = 12_000L
        )
        val unrestricted = StudySessionPresetEntity(
            id = "fr-idempotent-unrestricted", name = "Unrestricted Practice", mode = "Practice",
            subject = "Biology", chapter = "Cells", questionLimit = 8,
            createdAt = 13_000L, updatedAt = 14_000L
        )
        firstDao.upsertStudySessionPresets(listOf(affected, retained, unrestricted))

        firstDao.deleteCollectionAndDetachSavedSessions("fr-idempotent-delete")
        // A duplicate callback/retry and an unknown ID must remain harmless.
        firstDao.deleteCollectionAndDetachSavedSessions("fr-idempotent-delete")
        firstDao.deleteCollectionAndDetachSavedSessions("fr-idempotent-never-existed")
        firstDb.close()
        database = null

        val reopenedDao = openDatabase().dao()
        val restored = reopenedDao.getAllStudySessionPresets().associateBy { it.id }
        assertEquals(affected.copy(collectionId = ""), restored[affected.id])
        assertEquals(retained, restored[retained.id])
        assertEquals(unrestricted, restored[unrestricted.id])
        assertEquals(listOf("fr-idempotent-retain"), reopenedDao.getAllCollections().map { it.id })
        assertEquals(
            listOf(QuestionCollectionCrossRef("fr-idempotent-retain-q", "fr-idempotent-retain")),
            reopenedDao.getAllLinks()
        )
    }

    @Test
    fun backupQuestionVersionExactRepeatDoesNotDuplicateHistoryAcrossRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val firstDao = firstDb.dao()
        val question = QuestionEntity(
            id = "backup-version-repeat-question", prompt = "Stable prompt", answer = "Stable answer"
        )
        firstDao.upsertQuestion(question)
        val storedVersion = QuestionVersionEntity(
            id = "backup-version-local-id", questionId = question.id,
            versionNumber = 1, savedAt = 2_000L, snapshotJson = "same-historical-snapshot"
        )
        firstDao.insertQuestionVersion(storedVersion)
        // A backup made on another device can carry a different row ID for the same historical slot.
        val importedRepeat = storedVersion.copy(id = "backup-version-foreign-id")

        firstDb.withTransaction {
            val existingHistory = firstDao.getAllQuestionVersions()
            BackupQuestionVersionRules.validate(listOf(importedRepeat), existingHistory)?.let { issue ->
                error("Backup question-version integrity check failed: $issue")
            }
            if (!BackupQuestionVersionRules.isAlreadyPresent(importedRepeat, existingHistory)) {
                val sameNumber = firstDao.getQuestionVersionByNumber(
                    importedRepeat.questionId, importedRepeat.versionNumber
                )
                val safeVersion = if (sameNumber == null) importedRepeat else importedRepeat.copy(
                    id = java.util.UUID.randomUUID().toString(),
                    versionNumber = firstDao.nextQuestionVersion(importedRepeat.questionId)
                )
                firstDao.upsertQuestionVersion(safeVersion)
            }
        }

        firstDb.close()
        database = null
        val reopenedDao = openDatabase().dao()
        assertEquals(question, reopenedDao.getQuestion(question.id))
        assertEquals(listOf(storedVersion), reopenedDao.getAllQuestionVersions())
    }


    @Test
    fun backupQuestionVersionsRestoreInHistoricalOrderRegardlessOfPayloadOrderAcrossRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val firstDao = firstDb.dao()
        val question = QuestionEntity(
            id = "backup-version-order-question", prompt = "Version order", answer = "Current"
        )
        firstDao.upsertQuestion(question)
        val local = QuestionVersionEntity(
            id = "backup-version-order-local", questionId = question.id,
            versionNumber = 1, savedAt = 1_000L, snapshotJson = "local-version-one"
        )
        firstDao.insertQuestionVersion(local)
        val imported = listOf(
            QuestionVersionEntity("backup-order-v3", question.id, 3, 3_000L, "backup-version-three"),
            QuestionVersionEntity("backup-order-v1", question.id, 1, 1_500L, "backup-version-one"),
            QuestionVersionEntity("backup-order-v2", question.id, 2, 2_000L, "backup-version-two")
        )

        firstDb.withTransaction {
            val existing = firstDao.getAllQuestionVersions()
            BackupQuestionVersionRules.validate(imported, existing)?.let { issue ->
                error("Backup question-version integrity check failed: $issue")
            }
            BackupQuestionVersionRules.orderedForRestore(imported).forEach { incoming ->
                if (!BackupQuestionVersionRules.isAlreadyPresent(incoming, firstDao.getAllQuestionVersions())) {
                    val sameNumber = firstDao.getQuestionVersionByNumber(incoming.questionId, incoming.versionNumber)
                    val safeVersion = if (sameNumber == null) incoming else incoming.copy(
                        id = "restored-" + incoming.id,
                        versionNumber = firstDao.nextQuestionVersion(incoming.questionId)
                    )
                    firstDao.upsertQuestionVersion(safeVersion)
                }
            }
        }

        firstDb.close()
        database = null
        val reopenedDao = openDatabase().dao()
        val restored = reopenedDao.getAllQuestionVersions()
            .filter { it.questionId == question.id }
            .sortedBy { it.versionNumber }
        assertEquals(listOf(1, 2, 3, 4), restored.map { it.versionNumber })
        assertEquals(
            listOf("local-version-one", "backup-version-one", "backup-version-two", "backup-version-three"),
            restored.map { it.snapshotJson }
        )
    }

    @Test
    fun backupQuestionVersionConflictRollsBackEarlierQuestionUpsertsAcrossRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val firstDao = firstDb.dao()
        val existingQuestion = QuestionEntity(
            id = "backup-version-existing-question", prompt = "Original prompt", answer = "Original answer"
        )
        firstDao.upsertQuestion(existingQuestion)
        val existingVersion = QuestionVersionEntity(
            id = "backup-version-stable-id", questionId = existingQuestion.id,
            versionNumber = 1, savedAt = 1_000L, snapshotJson = "original-snapshot"
        )
        firstDao.insertQuestionVersion(existingVersion)

        val importedQuestion = QuestionEntity(
            id = "backup-version-imported-question", prompt = "Must roll back", answer = "B"
        )
        val conflictingVersion = existingVersion.copy(snapshotJson = "tampered-snapshot")
        var transactionFailed = false
        try {
            firstDb.withTransaction {
                firstDao.upsertQuestion(importedQuestion)
                BackupQuestionVersionRules.validate(
                    listOf(conflictingVersion), firstDao.getAllQuestionVersions()
                )?.let { issue -> error("Backup question-version integrity check failed: $issue") }
                firstDao.upsertQuestionVersion(conflictingVersion)
            }
        } catch (_: IllegalStateException) {
            transactionFailed = true
        }

        assertTrue("the conflicting historical version must abort backup restore", transactionFailed)
        firstDb.close()
        database = null

        val reopenedDao = openDatabase().dao()
        assertEquals(null, reopenedDao.getQuestion(importedQuestion.id))
        assertEquals(existingQuestion, reopenedDao.getQuestion(existingQuestion.id))
        assertEquals(listOf(existingVersion), reopenedDao.getAllQuestionVersions())
    }

    @Test
    fun interruptedLateBackupRestoreRollsBackEveryImportedRecordAcrossRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val firstDao = firstDb.dao()
        val originalSettings = StudySettingsEntity(desiredRetention = 0.93, newCardsPerDay = 17)
        firstDao.upsertSettings(originalSettings)
        val originalQuestion = QuestionEntity(
            id = "backup-interrupt-original-question", prompt = "Keep existing data", answer = "Preserved"
        )
        firstDao.upsertQuestion(originalQuestion)
        val originalReview = ReviewLogEntity(
            id = "backup-interrupt-original-review", questionId = originalQuestion.id,
            reviewedAt = 10L, rating = "Good", wasCorrect = true
        )
        firstDao.insertReviewLog(originalReview)

        val importedQuestion = QuestionEntity(
            id = "backup-interrupt-imported-question", prompt = "Must not partially import", answer = "A"
        )
        val importedCollection = CollectionEntity("backup-interrupt-imported-collection", "Imported collection")
        val importedReview = ReviewLogEntity(
            id = "backup-interrupt-imported-review", questionId = importedQuestion.id,
            reviewedAt = 20L, rating = "Again", wasCorrect = false
        )
        val importedAttempt = ExamAttemptEntity(
            id = "backup-interrupt-imported-exam", startedAt = 20L, completedAt = 30L,
            durationSeconds = 10, questionCount = 1, answeredCount = 1, markedCount = 0,
            earnedPoints = 0.0, possiblePoints = 1.0, scorePercent = 0.0, itemsJson = "[]"
        )
        val importedVersion = QuestionVersionEntity(
            id = "backup-interrupt-imported-version", questionId = importedQuestion.id,
            versionNumber = 1, savedAt = 40L, snapshotJson = "imported-snapshot"
        )
        val importedSession = StudySessionPresetEntity(
            id = "backup-interrupt-imported-session", name = "Imported session"
        )
        var transactionFailed = false
        try {
            firstDb.withTransaction {
                // Mirror the breadth and late write stages of backup restore, then
                // inject an interruption after all records have been written.
                firstDao.upsertQuestion(importedQuestion)
                firstDao.upsertCollection(importedCollection)
                firstDao.insertLinks(listOf(QuestionCollectionCrossRef(importedQuestion.id, importedCollection.id)))
                firstDao.insertReviewLogs(listOf(importedReview))
                firstDao.upsertExamAttempts(listOf(importedAttempt))
                firstDao.upsertQuestionVersion(importedVersion)
                firstDao.upsertStudySessionPresets(listOf(importedSession))
                firstDao.upsertSettings(StudySettingsEntity(desiredRetention = 0.80, newCardsPerDay = 99))
                throw IllegalStateException("simulated process interruption after final backup write")
            }
        } catch (_: IllegalStateException) {
            transactionFailed = true
        }

        assertTrue("the simulated interruption must abort the restore transaction", transactionFailed)
        firstDb.close()
        database = null

        val reopenedDao = openDatabase().dao()
        assertEquals(originalQuestion, reopenedDao.getQuestion(originalQuestion.id))
        assertEquals(null, reopenedDao.getQuestion(importedQuestion.id))
        assertEquals(emptyList<CollectionEntity>(), reopenedDao.getAllCollections())
        assertEquals(emptyList<QuestionCollectionCrossRef>(), reopenedDao.getAllLinks())
        assertEquals(listOf(originalReview), reopenedDao.getAllReviewLogs())
        assertEquals(emptyList<ExamAttemptEntity>(), reopenedDao.getAllExamAttempts())
        assertEquals(emptyList<QuestionVersionEntity>(), reopenedDao.getAllQuestionVersions())
        assertEquals(emptyList<StudySessionPresetEntity>(), reopenedDao.getAllStudySessionPresets())
        assertEquals(originalSettings, reopenedDao.getSettings())
    }

    @Test
    fun repeatedBackupRestoreKeepsMergedHistoryAndRelationshipsIdempotentAcrossRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val dao = firstDb.dao()
        val question = QuestionEntity(
            id = "backup-repeat-merge-question", prompt = "Repeated restore", answer = "Stable"
        )
        val collection = CollectionEntity("backup-repeat-merge-collection", "Repeated restore collection")
        val link = QuestionCollectionCrossRef(question.id, collection.id)
        val review = ReviewLogEntity(
            id = "backup-repeat-merge-review", questionId = question.id,
            reviewedAt = 50L, rating = "Good", wasCorrect = true
        )
        val attempt = ExamAttemptEntity(
            id = "backup-repeat-merge-exam", startedAt = 40L, completedAt = 60L,
            durationSeconds = 20, questionCount = 1, answeredCount = 1, markedCount = 0,
            earnedPoints = 1.0, possiblePoints = 1.0, scorePercent = 100.0, itemsJson = "[]"
        )
        val version = QuestionVersionEntity(
            id = "backup-repeat-merge-version", questionId = question.id,
            versionNumber = 1, savedAt = 70L, snapshotJson = "same-snapshot"
        )
        val session = StudySessionPresetEntity(
            id = "backup-repeat-merge-session", name = "Repeated restore session"
        )
        val importedSettings = StudySettingsEntity(desiredRetention = 0.91, newCardsPerDay = 21)

        repeat(2) {
            firstDb.withTransaction {
                dao.upsertQuestion(question)
                dao.upsertCollection(collection)
                dao.insertLinks(listOf(link))
                dao.insertReviewLogs(listOf(review))
                dao.upsertExamAttempts(listOf(attempt))
                val existingHistory = dao.getAllQuestionVersions()
                BackupQuestionVersionRules.validate(listOf(version), existingHistory)?.let { issue ->
                    error("Backup question-version integrity check failed: $issue")
                }
                val growingHistory = existingHistory.toMutableList()
                if (!BackupQuestionVersionRules.isAlreadyPresent(version, growingHistory)) {
                    dao.upsertQuestionVersion(version)
                    growingHistory += version
                }
                dao.upsertStudySessionPresets(listOf(session))
                dao.upsertSettings(importedSettings)
            }
        }

        firstDb.close()
        database = null
        val reopenedDao = openDatabase().dao()
        assertEquals(listOf(question), reopenedDao.getAllQuestions())
        assertEquals(listOf(collection), reopenedDao.getAllCollections())
        assertEquals(listOf(link), reopenedDao.getAllLinks())
        assertEquals(listOf(review), reopenedDao.getAllReviewLogs())
        assertEquals(listOf(attempt), reopenedDao.getAllExamAttempts())
        assertEquals(listOf(version), reopenedDao.getAllQuestionVersions())
        assertEquals(listOf(session), reopenedDao.getAllStudySessionPresets())
        assertEquals(importedSettings, reopenedDao.getSettings())
    }

    @Test
    fun failedCollectionDeletionTransactionRollsBackSavedSessionCleanupAfterRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val firstDao = firstDb.dao()
        val collection = CollectionEntity("fr-rollback-collection", "Rollback collection")
        firstDao.upsertCollection(collection)
        firstDao.upsertQuestion(QuestionEntity(id = "fr-rollback-linked-question", prompt = "Rollback link", answer = "A"))
        firstDao.insertLinks(listOf(QuestionCollectionCrossRef("fr-rollback-linked-question", "fr-rollback-collection")))
        val preset = StudySessionPresetEntity(
            id = "fr-rollback-session", name = "Preserve on rollback", mode = "Forgotten",
            subject = "Physics", chapter = "Waves", tag = "revision", difficulty = "Hard",
            exam = "Final", questionType = "Flashcard", status = "Verified",
            performance = "Weak", collectionId = "fr-rollback-collection", questionLimit = 23,
            createdAt = 7_000L, updatedAt = 8_000L
        )
        firstDao.upsertStudySessionPreset(preset)

        // Simulate a failure after reference cleanup but before collection deletion.
        // Room must roll back the first write as part of the same transaction.
        var transactionFailed = false
        try {
            firstDb.withTransaction {
                firstDao.clearStudySessionCollection("fr-rollback-collection")
                firstDao.deleteCollection("fr-rollback-collection")
                throw IllegalStateException("simulated post-delete transaction failure")
            }
        } catch (_: IllegalStateException) {
            transactionFailed = true
        }
        assertTrue("the injected transaction failure must be observed", transactionFailed)
        firstDb.close()
        database = null

        val reopenedDao = openDatabase().dao()
        assertEquals(preset, reopenedDao.getAllStudySessionPresets().single())
        assertEquals(
            listOf(collection),
            reopenedDao.getAllCollections()
        )
        assertEquals(
            listOf(QuestionCollectionCrossRef("fr-rollback-linked-question", "fr-rollback-collection")),
            reopenedDao.getAllLinks()
        )
    }

    @Test
    fun deletedCollectionClearsForgottenSessionFilterAcrossRoomReopen() = runBlocking {
        val firstDb = openDatabase()
        val firstDao = firstDb.dao()
        firstDao.upsertQuestions(listOf(
            QuestionEntity(
                id = "fr-delete-collection-a", prompt = "Previously in collection", answer = "A",
                subject = "Math", chapter = "Algebra", tagsCsv = "core", difficulty = "Hard",
                status = "Verified", type = "Flashcard", reviewCount = 8, correctCount = 1, lapseCount = 5, incorrectCount = 6, dueAt = 10L
            ),
            QuestionEntity(
                id = "fr-delete-collection-b", prompt = "Outside collection", answer = "B",
                subject = "Math", chapter = "Algebra", tagsCsv = "core", difficulty = "Hard",
                status = "Verified", type = "Flashcard", reviewCount = 6, correctCount = 1, lapseCount = 3, incorrectCount = 4, dueAt = 20L
            ),
            QuestionEntity(
                id = "fr-delete-collection-c", prompt = "Wrong chapter", answer = "C",
                subject = "Math", chapter = "Geometry", tagsCsv = "core", difficulty = "Hard",
                status = "Verified", type = "Flashcard", lapseCount = 9, incorrectCount = 9, dueAt = 1L
            )
        ))
        firstDao.upsertCollection(CollectionEntity("fr-delete-collection", "Temporary recovery set"))
        firstDao.insertLinks(listOf(QuestionCollectionCrossRef("fr-delete-collection-a", "fr-delete-collection")))
        val preset = StudySessionPresetEntity(
            id = "fr-delete-collection-session", name = "Algebra forgotten",
            mode = "Forgotten", subject = "Math", chapter = "Algebra", tag = "core",
            difficulty = "Hard", status = "Verified", performance = "Weak",
            collectionId = "fr-delete-collection", questionLimit = 10,
            createdAt = 400L, updatedAt = 500L
        )
        firstDao.upsertStudySessionPreset(preset)

        // Match the collection-delete UI transaction: clear the saved string
        // reference before deleting the collection and its membership links.
        firstDao.deleteCollectionAndDetachSavedSessions("fr-delete-collection")
        firstDb.close()
        database = null

        val reopenedDao = openDatabase().dao()
        val restored = reopenedDao.getAllStudySessionPresets().single()
        assertEquals("", restored.collectionId)
        assertEquals(preset.copy(collectionId = ""), restored)
        assertTrue(reopenedDao.getAllCollections().isEmpty())

        val restoredQuery = StudyQueueQuery(
            mode = restored.mode, subject = restored.subject, chapter = restored.chapter,
            tag = restored.tag, difficulty = restored.difficulty, status = restored.status,
            performance = restored.performance, collectionId = restored.collectionId,
            limit = restored.questionLimit
        )
        assertEquals(
            listOf("fr-delete-collection-a", "fr-delete-collection-b"),
            QuestionRepository(reopenedDao).createStudyQueueSnapshot(restoredQuery, now = 600L)
        )
    }

    @Test
    fun openingForgottenQueueDoesNotChangeReviewOrSchedulingMetadata() = runBlocking {
        val dao = openDatabase().dao()
        val original = QuestionEntity(
            id = "fr-read-only", prompt = "Recover me", answer = "A", type = "Flashcard",
            reviewCount = 8, correctCount = 2, incorrectCount = 6, lapseCount = 3,
            dueAt = 123456L, intervalDays = 2.5, easeFactor = 1.8, repetitions = 4,
            learningState = "Review", fsrsStability = 3.25, fsrsDifficulty = 6.5,
            lastReviewedAt = 120000L
        )
        dao.upsertQuestions(listOf(original))

        val ids = QuestionRepository(dao).createStudyQueueSnapshot(
            StudyQueueQuery(mode = "Forgotten", limit = 20), now = 200000L
        )
        val after = dao.getQuestionsByIds(ids).single()

        assertEquals(listOf(original.id), ids)
        assertEquals(original.reviewCount, after.reviewCount)
        assertEquals(original.correctCount, after.correctCount)
        assertEquals(original.incorrectCount, after.incorrectCount)
        assertEquals(original.lapseCount, after.lapseCount)
        assertEquals(original.dueAt, after.dueAt)
        assertEquals(original.intervalDays, after.intervalDays, 0.0)
        assertEquals(original.easeFactor, after.easeFactor, 0.0)
        assertEquals(original.repetitions, after.repetitions)
        assertEquals(original.learningState, after.learningState)
        assertEquals(original.fsrsStability, after.fsrsStability, 0.0)
        assertEquals(original.fsrsDifficulty, after.fsrsDifficulty, 0.0)
        assertEquals(original.lastReviewedAt, after.lastReviewedAt)
    }

    @Test
    fun forgottenRecoveryExplicitRatingsPersistThroughExistingFsrsAndReviewLogPath() = runBlocking {
        val db = openDatabase()
        val dao = db.dao()
        val ratings = listOf(ReviewScheduler.AGAIN, ReviewScheduler.HARD, ReviewScheduler.GOOD, ReviewScheduler.EASY)
        val questions = ratings.mapIndexed { index, rating ->
            QuestionEntity(
                id = "fr-rating-$index", prompt = "Forgotten rating $rating", answer = "A",
                type = "Flashcard", reviewCount = 4, incorrectCount = 2, lapseCount = 2,
                dueAt = 10_000L, intervalDays = 3.0, repetitions = 3,
                learningState = "Review", fsrsStability = 4.0, fsrsDifficulty = 5.0,
                lastReviewedAt = 5_000L
            )
        }
        dao.upsertQuestions(questions)

        questions.forEachIndexed { index, question ->
            db.recordGradedReview(
                questionId = question.id,
                rating = ratings[index],
                wasCorrect = index != 0,
                reviewMode = "Review",
                reviewedAt = 20_000L + index * 1_000L,
                settings = StudySettingsEntity.DEFAULT
            )
        }

        val updated = dao.getQuestionsByIds(questions.map { it.id }).associateBy { it.id }
        ratings.forEachIndexed { index, rating ->
            val after = updated.getValue(questions[index].id)
            assertEquals(questions[index].reviewCount + 1, after.reviewCount)
            assertEquals(questions[index].lapseCount + if (rating == ReviewScheduler.AGAIN) 1 else 0, after.lapseCount)
            assertTrue(after.dueAt!! > questions[index].dueAt!!)
            assertTrue(after.fsrsStability > 0.0)
            assertTrue(after.fsrsDifficulty > 0.0)
        }
        val logs = dao.getAllReviewLogs().associateBy { it.questionId }
        ratings.forEachIndexed { index, rating ->
            val log = logs.getValue(questions[index].id)
            assertEquals(rating, log.rating)
            assertEquals("Review", log.reviewMode)
            assertEquals(20_000L + index * 1_000L, log.reviewedAt)
        }
    }

    @Test
    fun forgottenRecoveryFreshQueueReprioritizesAfterNewAgainRating() = runBlocking {
        val db = openDatabase()
        val dao = db.dao()
        val repeatedlyLapsed = QuestionEntity(
            id = "fr-live-a", prompt = "Previously lapsed", answer = "A", type = "Flashcard",
            reviewCount = 3, incorrectCount = 2, lapseCount = 2, dueAt = 50L,
            learningState = "Review", fsrsStability = 3.0, fsrsDifficulty = 5.0
        )
        val lessLapsed = QuestionEntity(
            id = "fr-live-b", prompt = "Less lapsed", answer = "B", type = "Flashcard",
            reviewCount = 2, incorrectCount = 1, lapseCount = 1, dueAt = 10L,
            learningState = "Review", fsrsStability = 2.0, fsrsDifficulty = 5.0
        )
        dao.upsertQuestions(listOf(repeatedlyLapsed, lessLapsed))
        val repository = QuestionRepository(dao)
        val query = StudyQueueQuery(mode = "Forgotten", limit = 10)

        val beforeReview = repository.createStudyQueueSnapshot(query, now = 100L)
        assertEquals(listOf("fr-live-a", "fr-live-b"), beforeReview)

        db.recordGradedReview(
            questionId = lessLapsed.id,
            rating = ReviewScheduler.AGAIN,
            wasCorrect = false,
            reviewMode = "Review",
            reviewedAt = 200L,
            settings = StudySettingsEntity.DEFAULT
        )

        // Existing session snapshots stay fixed; a newly opened recovery session uses the new lapse history.
        val afterReview = repository.createStudyQueueSnapshot(query, now = 201L)
        assertEquals(listOf("fr-live-b", "fr-live-a"), afterReview)
        assertEquals(listOf("fr-live-a", "fr-live-b"), beforeReview)
        assertEquals(2, dao.getQuestion(lessLapsed.id)!!.lapseCount)
    }

    @Test
    fun forgottenRecoveryUsesStableQuestionIdForCompletePriorityTies() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "fr-tie-c", prompt = "C", answer = "C", lapseCount = 2, incorrectCount = 4, dueAt = 10L),
            QuestionEntity(id = "fr-tie-a", prompt = "A", answer = "A", lapseCount = 2, incorrectCount = 4, dueAt = 10L),
            QuestionEntity(id = "fr-tie-b", prompt = "B", answer = "B", lapseCount = 2, incorrectCount = 4, dueAt = 10L)
        ))

        val ids = QuestionRepository(dao).createStudyQueueSnapshot(
            StudyQueueQuery(mode = "Forgotten", limit = 2), now = 100L
        )
        assertEquals(listOf("fr-tie-a", "fr-tie-b"), ids)
    }

    @Test
    fun numericalDraftsBelongToNumericalCatalogueAndNeverEnterStandardReview() = runBlocking {
        val dao = openDatabase().dao()
        val template = NumericalTemplateEngine.Template(
            id = "route-speed-v1", prompt = "Travel {distance} in {time}.",
            variables = listOf(
                NumericalTemplateEngine.Variable("distance", 10.0, 100.0, 0, "km"),
                NumericalTemplateEngine.Variable("time", 1.0, 5.0, 0, "h")
            ),
            answerExpression = "distance / time", answerUnit = "km/h", authoringStatus = "DRAFT"
        )
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "route-numerical-draft", prompt = template.prompt, answer = "template", type = " \tNuMeRiCaL\n ", subject = "Physics", chapter = "Motion", topic = "Speed", status = "Draft", dueAt = 1L),
            QuestionEntity(id = "route-flashcard", prompt = "Normal card", answer = "Answer", type = "Flashcard", dueAt = 1L)
        ))
        // Existing installations may already contain the uppercase kind written by the earlier editor.
        dao.upsertContentBlocks(listOf(
            NumericalTemplateCodec.toContentBlock("route-numerical-draft", template).copy(kind = " \tNuMeRiCaL_TeMpLaTe\n ")
        ))

        dao.upsertContentBlocks(listOf(
            QuestionContentBlockEntity("route-numerical-extra", "route-numerical-draft", 1, "explanation", text = "Not part of the numerical template")
        ))
        val numericalCatalogue = dao.getNumericalQuestionRows(20)
        assertEquals(listOf("route-numerical-draft"), numericalCatalogue.map { it.id })
        assertEquals("Physics", numericalCatalogue.single().subject)
        val templateBlocks = dao.getNumericalTemplateBlocksForQuestions(listOf("route-numerical-draft"))
        assertEquals(1, templateBlocks.size)
        assertEquals(" \tNuMeRiCaL_TeMpLaTe\n ", templateBlocks.single().kind)
        val loadedTemplate = NumericalTemplateCodec.fromContentBlocks(
            "route-numerical-draft", dao.getContentBlocks("route-numerical-draft")
        ).getOrThrow()
        assertEquals("DRAFT", loadedTemplate.authoringStatus)
        val standardQueue = QuestionRepository(dao).createStudyQueueSnapshot(
            StudyQueueQuery(mode = "Due", limit = 20), now = 10L
        )
        assertEquals(listOf("route-flashcard"), standardQueue)
    }

    @Test
    fun dueStudyQueueSeparatesNewAndReviewCapsAndPreservesReviewOrder() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "due-new-a", prompt = "New A", answer = "A", learningState = "New", dueAt = 10L),
            QuestionEntity(id = "due-new-b", prompt = "New B", answer = "B", learningState = "New", dueAt = 20L),
            QuestionEntity(id = "due-review-weak", prompt = "Weak", answer = "W", learningState = "Review", incorrectCount = 5, dueAt = 30L),
            QuestionEntity(id = "due-review-strong", prompt = "Strong", answer = "S", learningState = "Review", incorrectCount = 1, dueAt = 5L),
            QuestionEntity(id = "not-due", prompt = "Future", answer = "F", learningState = "Review", dueAt = 900L)
        ))
        val repository = QuestionRepository(dao)
        val newIds = repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "DueNew", limit = 1), now = 100L)
        val reviewIds = repository.createStudyQueueSnapshot(StudyQueueQuery(mode = "DueReview", reviewOrder = "Weakest", limit = 1), now = 100L)
        assertEquals(1, newIds.size)
        assertEquals(listOf("due-review-weak"), reviewIds)
        assertTrue(newIds.none { it in reviewIds })
    }


    @Test
    fun examQueueSelectsOnlyEligibleQuestionTypesAndMultipartQuestions() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "exam-flashcard", prompt = "Flashcard", answer = "A", type = "Flashcard", createdAt = 1L),
            QuestionEntity(id = "exam-mcq", prompt = "MCQ", answer = "B", type = "MCQ", optionsJson = "[\"B\",\"C\"]", createdAt = 2L),
            QuestionEntity(id = "exam-numerical", prompt = "Numerical", answer = "2", type = "Numerical", createdAt = 3L),
            QuestionEntity(id = "exam-multipart", prompt = "Multipart", answer = "", type = "Flashcard", createdAt = 4L)
        ))
        dao.upsertQuestionParts(listOf(QuestionPartEntity(id = "exam-part", questionId = "exam-multipart", position = 0, prompt = "Part A", answer = "A")))
        val ids = QuestionRepository(dao).createStudyQueueSnapshot(StudyQueueQuery(mode = "Exam", limit = 20), now = 100L)
        assertEquals(listOf("exam-mcq", "exam-numerical", "exam-multipart"), ids)
    }

    @Test
    fun rootTagDiscoverySplitsLegacyCsvInDatabaseWithoutQuestionList() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "tag-q1", prompt = "One", answer = "A", tagsCsv = "Physics, mechanics,  Exam"),
            QuestionEntity(id = "tag-q2", prompt = "Two", answer = "B", tagsCsv = "physics, Algebra")
        ))
        assertEquals(listOf("Algebra", "Exam", "mechanics", "Physics"), dao.observeQuestionTagNames().first())
    }

    @Test
    fun progressAnalyticsUseBoundedDatabaseProjections() = runBlocking {
        val dao = openDatabase().dao()
        dao.upsertQuestions(listOf(
            QuestionEntity(id = "pa-q1", prompt = "Algebra prompt", answer = "x", subject = "Math", chapter = "Algebra", topic = "Linear", type = "Numerical", incorrectCount = 2),
            QuestionEntity(id = "pa-q2", prompt = "History prompt", answer = "y", subject = "History", chapter = "Modern", topic = "Reform", type = "MCQ", incorrectCount = 1)
        ))
        dao.insertReviewLogs(listOf(
            ReviewLogEntity("pa-r1", "pa-q1", 1_700_000_000_000L, "Again", false, "Concept gap", "Review"),
            ReviewLogEntity("pa-r2", "pa-q1", 1_700_000_100_000L, "Good", true, "", "Exam"),
            ReviewLogEntity("pa-r3", "pa-q2", 1_700_000_200_000L, "Again", false, "Misread question", "Review")
        ))
        for (score in 10..100 step 10) {
            dao.upsertExamAttempt(ExamAttemptEntity(
                id = "pa-exam-$score", startedAt = score.toLong(), completedAt = score.toLong(),
                durationSeconds = 60, questionCount = 1, answeredCount = 1, markedCount = 0,
                earnedPoints = score.toDouble(), possiblePoints = 100.0, scorePercent = score.toDouble(),
                itemsJson = if (score == 100) "[{\"prompt\":\"saved payload\"}]" else "[]"
            ))
        }

        val types = dao.observeProgressTypeAccuracy().first().associateBy { it.label }
        assertEquals(2, types.getValue("Numerical").scored)
        assertEquals(1, types.getValue("Numerical").correct)
        assertEquals(1, types.getValue("MCQ").scored)
        assertEquals("Linear", dao.observeProgressWeakTopics().first().first().label)
        assertEquals("Math", dao.observeProgressWeakSubjects().first().first().label)
        assertEquals("Algebra · Math", dao.observeProgressWeakChapters().first().first().label)
        assertEquals(1, dao.observeProgressMistakeCategories().first().first { it.label == "Concept gap" }.count)
        assertEquals(3, dao.observeProgressRecentReviews().first().size)
        assertEquals("History prompt", dao.observeProgressRecentReviews().first().first().prompt)

        val exams = dao.observeProgressExamStats().first()
        assertEquals(10, exams.attemptCount)
        assertEquals(55.0, exams.averageScore, 0.001)
        assertEquals(100.0, exams.bestScore, 0.001)
        assertEquals(55.0, exams.medianScore, 0.001)
        assertEquals(50.0, exams.recentTrend ?: Double.NaN, 0.001)
        assertEquals(3, exams.band0To39)
        assertEquals(2, exams.band40To59)
        assertEquals(2, exams.band60To79)
        assertEquals(3, exams.band80To100)
        val recentAttempts = dao.observeRecentExamAttempts().first()
        assertEquals(10, recentAttempts.size)
        assertEquals("pa-exam-100", recentAttempts.first().id)
        assertEquals(100.0, recentAttempts.first().scorePercent, 0.001)
        assertEquals("[{\"prompt\":\"saved payload\"}]", dao.getExamAttemptItemsJson("pa-exam-100"))
        assertEquals(null, dao.getExamAttemptItemsJson("missing-exam"))
        val quota = dao.observeStudyDailyQuotaStats(0L).first()
        assertEquals(0, quota.newReviewed)
        assertEquals(3, quota.reviewCount)
    }


    @Test
    fun advancedQuestionPayloadsAndVersionSnapshotsPersistAcrossRoomReopen() = runBlocking {
        val firstOpen = openDatabase()
        val dao = firstOpen.dao()
        val questions = listOf(
            QuestionEntity(id = "roundtrip-numerical", prompt = "Calculate speed", answer = "template", type = "Numerical"),
            QuestionEntity(id = "roundtrip-derivation", prompt = "Derive the equation", answer = "", type = "Derivation"),
            QuestionEntity(id = "roundtrip-multipart", prompt = "Answer each part", answer = "", type = "Multipart"),
            QuestionEntity(id = "roundtrip-occlusion", prompt = "Label the diagram", answer = "", type = "Image Occlusion")
        )
        val blocks = listOf(
            QuestionContentBlockEntity(
                id = "roundtrip-numerical-template", questionId = "roundtrip-numerical", position = 0,
                kind = "NUMERICAL_TEMPLATE", text = "{distance} / {time}", altText = "distance and time variables"
            ),
            QuestionContentBlockEntity(
                id = "roundtrip-derivation-steps", questionId = "roundtrip-derivation", position = 0,
                kind = "DERIVATION", text = "[{\"equation\":\"v = u + at\",\"explanation\":\"constant acceleration\"}]"
            ),
            QuestionContentBlockEntity(
                id = "roundtrip-occlusion-regions", questionId = "roundtrip-occlusion", position = 0,
                kind = "IMAGE_OCCLUSION", text = "[{\"id\":\"region-a\",\"label\":\"heart\"}]",
                mediaBase64 = "aGVsbG8=", mediaMimeType = "image/png", altText = "Labeled diagram"
            )
        )
        val parts = listOf(
            QuestionPartEntity(
                id = "roundtrip-part-a", questionId = "roundtrip-multipart", position = 0,
                prompt = "Part A", answer = "v = d/t", explanation = "Divide distance by time", points = 2.0,
                optionsJson = "[\"v=d/t\",\"v=dt\"]", acceptedAnswers = "v=d/t"
            ),
            QuestionPartEntity(
                id = "roundtrip-part-b", questionId = "roundtrip-multipart", position = 1,
                prompt = "Part B", answer = "m/s", explanation = "SI unit", points = 1.0
            )
        )
        val versions = questions.mapIndexed { index, question ->
            QuestionVersionEntity(
                id = "roundtrip-version-${index + 1}", questionId = question.id,
                versionNumber = 1, savedAt = 100L + index,
                snapshotJson = "{\"questionId\":\"${question.id}\",\"type\":\"${question.type}\"}"
            )
        }
        dao.upsertQuestions(questions)
        dao.upsertContentBlocks(blocks)
        dao.upsertQuestionParts(parts)
        dao.insertQuestionVersions(versions)

        firstOpen.close()
        database = null

        val reopened = openDatabase().dao()
        questions.forEach { expected -> assertEquals(expected, reopened.getQuestion(expected.id)) }
        blocks.groupBy { it.questionId }.forEach { (questionId, expected) ->
            assertEquals(expected, reopened.getContentBlocks(questionId).sortedBy { it.position })
        }
        assertEquals(parts, reopened.getQuestionParts("roundtrip-multipart").sortedBy { it.position })
        versions.forEach { expected -> assertEquals(expected, reopened.getQuestionVersionById(expected.id)) }
    }

    @Test
    fun editorUpdatePersistsNewPayloadAndPreviousVersionAcrossRoomReopen() = runBlocking {
        val db = openDatabase()
        val dao = db.dao()
        val original = QuestionEntity(
            id = "editor-roundtrip-question", prompt = "Original prompt", answer = "Original answer",
            explanation = "Original explanation", type = "Multipart", updatedAt = 10L
        )
        val originalBlocks = listOf(QuestionContentBlockEntity(
            id = "editor-roundtrip-old-block", questionId = original.id, position = 0,
            kind = "TEXT", text = "Original structured content"
        ))
        val originalParts = listOf(QuestionPartEntity(
            id = "editor-roundtrip-old-part", questionId = original.id, position = 0,
            prompt = "Original part", answer = "Original part answer", explanation = "Original part explanation", points = 2.0
        ))
        val collection = CollectionEntity("editor-roundtrip-collection", "Editor collection")
        dao.upsertQuestion(original)
        dao.upsertCollection(collection)
        dao.upsertContentBlocks(originalBlocks)
        dao.upsertQuestionParts(originalParts)
        dao.insertLinks(listOf(QuestionCollectionCrossRef(original.id, collection.id)))

        val updated = original.copy(
            prompt = "Edited prompt", answer = "Edited answer", explanation = "Edited explanation", updatedAt = 20L
        )
        val updatedBlocks = listOf(QuestionContentBlockEntity(
            id = "editor-roundtrip-new-block", questionId = updated.id, position = 0,
            kind = "LATEX", text = "v = u + at"
        ))
        val updatedParts = listOf(QuestionPartEntity(
            id = "editor-roundtrip-new-part", questionId = updated.id, position = 0,
            prompt = "Edited part", answer = "Edited part answer", explanation = "Edited part explanation", points = 3.0
        ))
        val updatedCollection = CollectionEntity("editor-roundtrip-next-collection", "Updated collection")
        dao.upsertCollection(updatedCollection)

        // Mirrors the production editor's single transaction: snapshot the old state,
        // then replace the question, dependent payload and collection membership atomically.
        db.withTransaction {
            val old = dao.getQuestion(updated.id) ?: error("Original editor row disappeared")
            val oldBlocks = dao.getContentBlocks(updated.id)
            val oldParts = dao.getQuestionParts(updated.id)
            val oldCollectionIds = dao.getCollectionIds(updated.id)
            dao.insertQuestionVersion(QuestionVersionEntity(
                id = "editor-roundtrip-version-1", questionId = updated.id,
                versionNumber = dao.nextQuestionVersion(updated.id), savedAt = 30L,
                snapshotJson = QuestionVersionRules.createSnapshot(old, oldBlocks, oldParts, oldCollectionIds)
            ))
            dao.upsertQuestion(updated)
            dao.deleteContentBlocks(updated.id)
            dao.deleteQuestionParts(updated.id)
            dao.upsertContentBlocks(QuestionAuthoringRules.normalizeBlocks(updated.id, updatedBlocks))
            dao.upsertQuestionParts(QuestionAuthoringRules.normalizeParts(updated.id, updatedParts))
            dao.clearQuestionCollections(updated.id)
            dao.insertLinks(listOf(QuestionCollectionCrossRef(updated.id, updatedCollection.id)))
        }

        val examItems = """[{"position":1,"questionId":"${updated.id}","questionType":"Multipart","prompt":"${updated.prompt}","parts":[{"partId":"${updatedParts.single().id}","prompt":"Edited part","response":"Edited part answer","correctAnswer":"Edited part answer","automaticPoints":3.0,"awardedPoints":3.0,"possiblePoints":3.0,"manualMarked":false,"status":"CORRECT"}]}]"""
        dao.upsertExamAttempt(ExamAttemptEntity(
            id = "editor-roundtrip-exam", startedAt = 40L, completedAt = 50L,
            durationSeconds = 10, questionCount = 1, answeredCount = 1, markedCount = 0,
            earnedPoints = 3.0, possiblePoints = 3.0, scorePercent = 100.0, itemsJson = examItems
        ))

        db.close()
        database = null
        val reopened = openDatabase().dao()
        assertEquals(updated, reopened.getQuestion(updated.id))
        assertEquals(updatedBlocks, reopened.getContentBlocks(updated.id).map { it.copy(questionId = updated.id) })
        assertEquals(updatedParts, reopened.getQuestionParts(updated.id))
        assertEquals(listOf(updatedCollection.id), reopened.getCollectionIds(updated.id))
        val savedVersion = reopened.getQuestionVersionById("editor-roundtrip-version-1")
        assertNotNull(savedVersion)
        val restoredOriginal = QuestionVersionRules.restore(savedVersion!!.snapshotJson, updated)
        assertEquals(original.prompt, restoredOriginal.question.prompt)
        assertEquals(originalBlocks, restoredOriginal.contentBlocks.map { it.copy(questionId = original.id) })
        assertEquals(originalParts, restoredOriginal.parts.map { it.copy(questionId = original.id) })
        assertEquals(listOf(collection.id), restoredOriginal.collectionIds)
        assertEquals(examItems, reopened.getExamAttemptItemsJson("editor-roundtrip-exam"))
    }

    @Test
    fun examHistoryItemsJsonRoundTripsAdvancedResponseSnapshots() = runBlocking {
        val payload = """[
          {"position":1,"questionId":"history-multi","questionType":"Multi-select","prompt":"Choose every correct property","optionsJson":"[\"A\",\"B\",\"C\"]","response":"A","correctAnswer":"A; B","responseEncoded":"[\"A\"]","correctAnswerEncoded":"[\"A\",\"B\"]","answerStatus":"INCORRECT"},
          {"position":2,"questionId":"history-match","questionType":"Matching","prompt":"Match each term","optionsJson":"[\"A\",\"B\"]","response":"A → x","correctAnswer":"A → x; B → y","responseEncoded":"{\"A\":\"x\"}","correctAnswerEncoded":"{\"A\":\"x\",\"B\":\"y\"}","answerStatus":"INCORRECT"},
          {"position":3,"questionId":"history-order","questionType":"Ordering","prompt":"Arrange the stages","optionsJson":"[\"A\",\"B\",\"C\"]","response":"C → B → A","correctAnswer":"A → B → C","responseEncoded":"[\"C\",\"B\",\"A\"]","correctAnswerEncoded":"[\"A\",\"B\",\"C\"]","answerStatus":"INCORRECT"},
          {"position":4,"questionId":"history-multipart","questionType":"Multipart","prompt":"Explain and calculate","parts":[{"partId":"part-a","prompt":"Part A","response":"work","correctAnswer":"work","automaticPoints":1.0,"awardedPoints":1.5,"possiblePoints":2.0,"manualMarked":true,"status":"PARTIAL"}]}
        ]""".trimIndent()
        val attempt = ExamAttemptEntity(
            id = "history-roundtrip-attempt", startedAt = 100L, completedAt = 200L,
            durationSeconds = 100, questionCount = 4, answeredCount = 4, markedCount = 0,
            earnedPoints = 2.5, possiblePoints = 4.0, scorePercent = 62.5, itemsJson = payload
        )
        openDatabase().dao().upsertExamAttempt(attempt)
        assertEquals(payload, database!!.dao().getExamAttemptItemsJson(attempt.id))

        database!!.close()
        database = null
        val reopened = openDatabase().dao()
        assertEquals(payload, reopened.getExamAttemptItemsJson(attempt.id))
    }

    @Test
    fun realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase() = runBlocking {
        val source = openDatabase()
        val dao = source.dao()
        val question = QuestionEntity(
            id = "backup-file-roundtrip-q", prompt = "Calculate and explain", answer = "v=d/t",
            explanation = "Speed is distance divided by time", type = "Multipart", subject = "Physics"
        )
        val collection = CollectionEntity("backup-file-roundtrip-c", "Round-trip collection", "Portable collection")
        val block = QuestionContentBlockEntity(
            id = "backup-file-roundtrip-block", questionId = question.id, position = 0,
            kind = "latex", text = "v = \\(\\frac{d}{t}\\)", altText = "Speed equation"
        )
        val part = QuestionPartEntity(
            id = "backup-file-roundtrip-part", questionId = question.id, position = 0,
            prompt = "State the SI unit", answer = "m/s", explanation = "Metres per second",
            points = 2.5, absoluteTolerance = 0.01, acceptedAnswers = "m/s|metre per second"
        )
        val version = QuestionVersionEntity(
            id = "backup-file-roundtrip-version", questionId = question.id, versionNumber = 1,
            savedAt = 100L, snapshotJson = QuestionVersionRules.createSnapshot(
                question, listOf(block), listOf(part), listOf(collection.id)
            )
        )
        val review = ReviewLogEntity(
            id = "backup-file-roundtrip-review", questionId = question.id, reviewedAt = 200L,
            rating = "Good", wasCorrect = true, reviewMode = "Review", scheduledDueAt = 300L
        )
        val exam = ExamAttemptEntity(
            id = "backup-file-roundtrip-exam", startedAt = 400L, completedAt = 500L,
            durationSeconds = 100, questionCount = 1, answeredCount = 1, markedCount = 0,
            earnedPoints = 2.5, possiblePoints = 2.5, scorePercent = 100.0,
            itemsJson = """[{"position":1,"questionId":"${question.id}","questionType":"Multipart","prompt":"Calculate and explain","response":"m/s","correctAnswer":"m/s","answerStatus":"CORRECT","responseEncoded":"","correctAnswerEncoded":"","optionsJson":"[]","answered":true,"marked":false,"earnedPoints":2.5,"possiblePoints":2.5,"parts":[{"partId":"${part.id}","prompt":"State the SI unit","response":"m/s","correctAnswer":"m/s","status":"CORRECT","manualMarked":false,"automaticPoints":2.5,"awardedPoints":2.5,"possiblePoints":2.5}]}]""",
            label = "Backup round-trip exam"
        )
        val session = StudySessionPresetEntity(
            id = "backup-file-roundtrip-session", name = "Physics Multipart",
            mode = "Practice", subject = "Physics", questionType = "Multipart",
            collectionId = collection.id, questionLimit = 12, createdAt = 600L, updatedAt = 700L
        )
        dao.upsertQuestion(question)
        dao.upsertCollection(collection)
        dao.insertLinks(listOf(QuestionCollectionCrossRef(question.id, collection.id)))
        dao.upsertContentBlocks(listOf(block))
        dao.upsertQuestionParts(listOf(part))
        dao.insertQuestionVersion(version)
        dao.insertReviewLog(review)
        dao.upsertExamAttempt(exam)
        dao.upsertStudySessionPreset(session)

        val backupUri = Uri.parse("content://com.studyforge.app.backup-roundtrip-test/roundtrip.json")
        exportBackup(context, source, backupUri)
        val rawBackup = context.contentResolver.openInputStream(backupUri)?.bufferedReader()?.use { it.readText() }
            ?: error("Exported backup file could not be reopened")
        assertTrue("Export must create a non-empty JSON file", rawBackup.isNotBlank())
        assertTrue(rawBackup.contains("\"schemaVersion\": 15"))
        assertTrue(rawBackup.contains(question.id))
        val exportedVersions = JSONObject(rawBackup).getJSONArray("questionVersions")
        assertEquals(version.snapshotJson, exportedVersions.getJSONObject(0).getString("snapshotJson"))
        source.close()
        database = null

        // Import into a genuinely clean Room database, not back into the source database.
        context.deleteDatabase(databaseName)
        val restoredDatabase = openDatabase()
        importBackup(context, restoredDatabase, backupUri)
        val restored = restoredDatabase.dao()
        assertEquals(listOf(question), restored.getAllQuestions())
        assertEquals(listOf(collection), restored.getAllCollections())
        assertEquals(listOf(QuestionCollectionCrossRef(question.id, collection.id)), restored.getAllLinks())
        assertEquals(listOf(block), restored.getAllContentBlocks())
        assertEquals(listOf(part), restored.getAllQuestionParts())
        assertEquals(listOf(version), restored.getAllQuestionVersions())
        assertEquals(listOf(review), restored.getAllReviewLogs())
        assertEquals(listOf(exam), restored.getAllExamAttempts())
        assertEquals(listOf(session), restored.getAllStudySessionPresets())
    }

    @Test
    fun v39AndroidRoomPerformanceRunsDeterministicTenAndFiftyThousandRowWorkloads() = runBlocking {
        reportContext.deleteFile("v39-android-room-performance.json")
        val report = JSONObject()
            .put("benchmark", "StudyForge V3.9 Android Room synthetic workload")
            .put("device_model", Build.MODEL)
            .put("manufacturer", Build.MANUFACTURER)
            .put("android_api", Build.VERSION.SDK_INT)
            .put("dataset_seed", 39)
            .put("timing_unit", "milliseconds")
            .put("sample_policy", "2 warmups followed by 7 measured samples; median and p95")
            .put("scope", "Android emulator Room/SQLite instrumentation; not physical-device or UI frame certification")
        val datasets = org.json.JSONArray()
        for (size in listOf(10_000, 50_000)) {
            database?.close()
            database = null
            context.deleteDatabase(databaseName)
            val dao = openDatabase().dao()
            val now = 1_800_000_000_000L
            val categories = listOf("wrong-answer", "timeout", "hint-used", "skipped")

            val seedStarted = SystemClock.elapsedRealtimeNanos()
            var questionStart = 0
            while (questionStart < size) {
                val end = minOf(questionStart + 500, size)
                val questions = (questionStart until end).map { index ->
                    QuestionEntity(
                        id = "v39-question-$index",
                        prompt = "Synthetic question prompt $index",
                        answer = "Synthetic answer $index",
                        subject = "Subject ${index % 12}",
                        chapter = "Chapter ${index % 80}",
                        type = "Flashcard",
                        updatedAt = now - index,
                        dueAt = if (index % 3 == 0) null else now - 1_000L,
                        learningState = if (index % 3 == 0) "New" else "Review"
                    )
                }
                dao.upsertQuestions(questions)
                questionStart = end
            }

            val writable = database!!.openHelper.writableDatabase
            writable.beginTransaction()
            try {
                val statement = writable.compileStatement(
                    "INSERT INTO study_failure_logs (id, questionId, questionPrompt, questionType, subject, chapter, failureCategory, message, durationMillis, occurredAt, isRead, isResolved) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
                )
                try {
                    for (index in 0 until size) {
                        statement.clearBindings()
                        statement.bindString(1, "v39-log-${index.toString().padStart(8, '0')}")
                        statement.bindString(2, "v39-question-${index % maxOf(1, size / 250)}")
                        statement.bindString(3, "Synthetic question prompt ${index % 1000}")
                        statement.bindString(4, if (index % 2 == 0) "MCQ" else "Numerical")
                        statement.bindString(5, "Subject ${index % 12}")
                        statement.bindString(6, "Chapter ${index % 80}")
                        statement.bindString(7, categories[index % categories.size])
                        statement.bindString(8, "Synthetic diagnostic message $index")
                        statement.bindLong(9, (index % 120_000).toLong())
                        statement.bindLong(10, now - (index / 3) * 1_000L)
                        statement.bindLong(11, if (index % 5 == 0) 1L else 0L)
                        statement.bindLong(12, if (index % 7 == 0) 1L else 0L)
                        statement.executeInsert()
                    }
                } finally {
                    statement.close()
                }
                writable.setTransactionSuccessful()
            } finally {
                writable.endTransaction()
            }
            val seedDurationMs = (SystemClock.elapsedRealtimeNanos() - seedStarted) / 1_000_000.0

            assertEquals(size, dao.countLibraryRows(
                "", "All", "All", "All", "", "", "", "", "", "", "",
                "", "", "", "", "", "All"
            ))
            assertEquals(size, dao.countStudyFailureLogs(StudyLogQuerySql.count(StudyLogQuery())))

            val highWater = dao.getStudyFailureLogHighWaterMark()
            assertNotNull(highWater)
            val upperBound = highWater!!
            val firstPage = dao.loadStudyFailureLogPage(StudyLogQuerySql.page(StudyLogQuery(), null, 50, upperBound))
            assertEquals(50, firstPage.size)
            val nextCursor = StudyLogCursor(firstPage.last().occurredAt, firstPage.last().id)
            assertEquals(50, firstPage.map { it.id }.toSet().size)
            val nextPage = dao.loadStudyFailureLogPage(StudyLogQuerySql.page(StudyLogQuery(), nextCursor, 50, upperBound))
            assertEquals(50, nextPage.size)
            assertTrue(firstPage.map { it.id }.toSet().intersect(nextPage.map { it.id }.toSet()).isEmpty())
            val pssBefore = Debug.getPss()

            val measurements = JSONObject()
            measurements.put("study_log_first_page", measureV39AndroidQuery {
                assertEquals(50, dao.loadStudyFailureLogPage(StudyLogQuerySql.page(StudyLogQuery(), null, 50, upperBound)).size)
            })
            measurements.put("study_log_next_page", measureV39AndroidQuery {
                assertEquals(50, dao.loadStudyFailureLogPage(StudyLogQuerySql.page(StudyLogQuery(), nextCursor, 50, upperBound)).size)
            })
            measurements.put("study_log_filtered_search", measureV39AndroidQuery {
                val rows = dao.loadStudyFailureLogPage(StudyLogQuerySql.page(StudyLogQuery(search = "Synthetic diagnostic message 1"), null, 50, upperBound))
                assertTrue(rows.isNotEmpty())
                assertTrue(rows.all { it.message.contains("Synthetic diagnostic message 1", ignoreCase = true) })
            })
            measurements.put("study_log_count", measureV39AndroidQuery {
                assertEquals(size, dao.countStudyFailureLogs(StudyLogQuerySql.count(StudyLogQuery())))
            })
            measurements.put("study_log_aggregate", measureV39AndroidQuery {
                assertEquals(size, dao.observeStudyFailureLogAggregate().first().total)
            })
            measurements.put("study_log_category_aggregate", measureV39AndroidQuery {
                assertEquals(4, dao.observeStudyFailureLogCategoryCounts().first().size)
            })
            measurements.put("study_log_incident_history", measureV39AndroidQuery {
                val rows = dao.getStudyFailureIncidentHistory("v39-question-17", "timeout")
                assertTrue(rows.isNotEmpty())
                assertTrue(rows.zipWithNext().all { (first, second) ->
                    first.occurredAt < second.occurredAt || (first.occurredAt == second.occurredAt && first.id <= second.id)
                })
            })
            measurements.put("library_count", measureV39AndroidQuery {
                assertEquals(size, dao.countLibraryRows(
                    "", "All", "All", "All", "", "", "", "", "", "", "",
                    "", "", "", "", "", "All"
                ))
            })
            measurements.put("study_queue_snapshot_500", measureV39AndroidQuery {
                val ids = dao.snapshotStudyQueueIds("All", now, 500)
                assertEquals(500, ids.size)
                assertEquals(500, ids.toSet().size)
            })
            measurements.put("study_queue_hydration_50", measureV39AndroidQuery {
                val ids = dao.snapshotStudyQueueIds("All", now, 50)
                assertEquals(50, dao.getQuestionsByIds(ids).size)
            })

            val exportStarted = SystemClock.elapsedRealtimeNanos()
            val exportedIds = HashSet<String>(size)
            var cursor: StudyLogCursor? = null
            var exportRows = 0
            while (true) {
                val page = dao.loadStudyFailureLogPage(StudyLogQuerySql.page(StudyLogQuery(), cursor, 500, upperBound))
                if (page.isEmpty()) break
                for (row in page) exportedIds.add(row.id)
                exportRows += page.size
                val last = page.last()
                cursor = StudyLogCursor(last.occurredAt, last.id)
                if (page.size < 500) break
            }
            val exportDurationMs = (SystemClock.elapsedRealtimeNanos() - exportStarted) / 1_000_000.0
            assertEquals(size, exportRows)
            assertEquals(size, exportedIds.size)

            var pageCount = -1
            var pageSize = -1
            writable.query("PRAGMA page_count").use { cursorResult ->
                if (cursorResult.moveToFirst()) pageCount = cursorResult.getInt(0)
            }
            writable.query("PRAGMA page_size").use { cursorResult ->
                if (cursorResult.moveToFirst()) pageSize = cursorResult.getInt(0)
            }
            val pssAfter = Debug.getPss()
            val queryPlans = JSONObject()
                .put("study_log_first_page", collectV39QueryPlan("SELECT * FROM study_failure_logs ORDER BY occurredAt DESC, id DESC LIMIT 50"))
                .put("study_queue_snapshot", collectV39QueryPlan("SELECT id FROM questions WHERE (dueAt IS NULL OR dueAt <= $now) ORDER BY dueAt ASC, id ASC LIMIT 500"))
            assertTrue(queryPlans.getJSONArray("study_log_first_page").length() > 0)
            assertTrue(queryPlans.getJSONArray("study_queue_snapshot").length() > 0)
            datasets.put(JSONObject()
                .put("rows", size)
                .put("question_rows", dao.countLibraryRows(
                    "", "All", "All", "All", "", "", "", "", "", "", "",
                    "", "", "", "", "", "All"
                ))
                .put("study_log_rows", dao.countStudyFailureLogs(StudyLogQuerySql.count(StudyLogQuery())))
                .put("seed_duration_ms", seedDurationMs)
                .put("page_size", 50)
                .put("measurements", measurements)
                .put("query_plans", queryPlans)
                .put("export", JSONObject()
                    .put("rows_exported", exportRows)
                    .put("unique_ids", exportedIds.size)
                    .put("page_size", 500)
                    .put("elapsed_ms", exportDurationMs))
                .put("database", JSONObject().put("page_count", pageCount).put("page_size_bytes", pageSize))
                .put("process_memory", JSONObject()
                    .put("pss_before_kb", pssBefore)
                    .put("pss_after_kb", pssAfter)
                    .put("pss_delta_kb", pssAfter - pssBefore)))
            report.put("datasets", datasets)
            reportContext.openFileOutput("v39-android-room-performance.json", Context.MODE_PRIVATE).use {
                it.write(report.toString(2).toByteArray(Charsets.UTF_8))
            }

            database?.close()
            database = null
            context.deleteDatabase(databaseName)
        }
        report.put("datasets", datasets)
        val reportText = report.toString(2)
        reportContext.openFileOutput("v39-android-room-performance.json", Context.MODE_PRIVATE).use {
            it.write(reportText.toByteArray(Charsets.UTF_8))
        }
        val reportMarker = "V39_ANDROID_ROOM_PERFORMANCE_JSON=${report.toString()}"
        Log.i("StudyForgeV39", reportMarker)
        println(reportMarker)
    }

    private fun collectV39QueryPlan(sql: String): org.json.JSONArray {
        val details = org.json.JSONArray()
        database!!.openHelper.readableDatabase.query("EXPLAIN QUERY PLAN $sql").use { cursorResult ->
            val detailColumn = cursorResult.getColumnIndexOrThrow("detail")
            while (cursorResult.moveToNext()) details.put(cursorResult.getString(detailColumn))
        }
        return details
    }

    private suspend fun measureV39AndroidQuery(
        block: suspend () -> Unit
    ): JSONObject {
        repeat(2) { block() }
        val samples = mutableListOf<Long>()
        repeat(7) {
            val started = SystemClock.elapsedRealtimeNanos()
            block()
            samples += SystemClock.elapsedRealtimeNanos() - started
        }
        val sortedSamples = samples.sorted()
        val medianMs = sortedSamples[sortedSamples.size / 2] / 1_000_000.0
        val p95Ms = sortedSamples[((sortedSamples.size * 95 + 99) / 100 - 1).coerceIn(sortedSamples.indices)] / 1_000_000.0
        return JSONObject()
            .put("samples", sortedSamples.size)
            .put("warmups", 2)
            .put("median_ms", medianMs)
            .put("p95_ms", p95Ms)
    }

    private fun openDatabase(): StudyDatabase {
        return Room.databaseBuilder(context, StudyDatabase::class.java, databaseName)
            .allowMainThreadQueries()
            .build()
            .also { database = it }
    }
}
