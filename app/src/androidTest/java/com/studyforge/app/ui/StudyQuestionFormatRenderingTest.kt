package com.studyforge.app.ui

import kotlinx.coroutines.CompletableDeferred

import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.printToLog
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.runtime.SideEffect
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.studyforge.app.data.ClozeRules
import com.studyforge.app.data.DerivationRules
import com.studyforge.app.data.ImageOcclusionRules
import com.studyforge.app.data.MatchingOrderingRules
import com.studyforge.app.data.MultiSelectRules
import com.studyforge.app.data.NumericalTemplateEngine
import com.studyforge.app.data.NumericalQuestionRow
import com.studyforge.app.data.QuestionContentBlockEntity
import com.studyforge.app.data.QuestionEntity
import com.studyforge.app.data.QuestionFormatRegistry
import com.studyforge.app.data.QuestionPartEntity
import com.studyforge.app.data.ProgressCoreStats
import com.studyforge.app.data.ProgressExamResponseStats
import com.studyforge.app.data.ProgressExamStats
import com.studyforge.app.data.RecentExamAttemptRow
import com.studyforge.app.data.StudyQueueQuery
import com.studyforge.app.data.StudyFailureLogEntity
import com.studyforge.app.data.StudySettingsEntity
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicBoolean
import java.time.LocalDate
import java.time.ZoneId

/** Real Compose rendering smoke tests for every registered study format and Numerical Practice. */
@RunWith(AndroidJUnit4::class)
class StudyQuestionFormatRenderingTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun renderReviewQuestion(
        question: QuestionEntity,
        expectedText: String?,
        blocks: List<QuestionContentBlockEntity> = emptyList(),
        parts: List<QuestionPartEntity> = emptyList(),
        contentLoader: suspend (List<String>) -> List<QuestionContentBlockEntity> = { ids -> blocks.filter { it.questionId in ids } },
        partsLoader: suspend (List<String>) -> List<QuestionPartEntity> = { ids -> parts.filter { it.questionId in ids } },
        expectedTextTimeoutMillis: Long = 10_000L,
        onStudyFailure: suspend (StudyFailureLogEntity) -> Unit = {},
        retryQuestionId: String? = null,
        includeInInitialQueue: Boolean = true,
        loadStudyQueueCardsOverride: (suspend (List<String>) -> List<QuestionEntity>)? = null,
        onRetryQuestionConsumed: () -> Unit = {},
        questionTypeFilter: String = "All",
        onQueueQuery: (StudyQueueQuery) -> Unit = {}
    ) {
        composeRule.setContent {
            MaterialTheme {
                // Match the production host in StudyForgeApp: StudyScreen emits a top
                // options row followed by its content, both arranged by this parent Column.
                // Rendering it directly at the Compose root makes those sibling roots
                // overlap, so the full-size review content can intercept pointer taps.
                Column(Modifier.fillMaxSize()) {
                    StudyScreen(
                        topics = emptyList(),
                        studySection = "Review",
                        onStudySectionChange = {},
                        createStudyQueueIds = { query: StudyQueueQuery, _ ->
                            onQueueQuery(query)
                            if (query.mode in setOf("DueNew", "All") && includeInInitialQueue) listOf(question.id) else emptyList()
                        },
                        loadStudyQueueCards = loadStudyQueueCardsOverride ?: { ids -> listOf(question).filter { it.id in ids } },
                        newReviewedToday = 0,
                        reviewsToday = 0,
                        loadContentBlocks = contentLoader,
                        loadQuestionParts = partsLoader,
                        loadNumericalPracticeItems = { emptyList() },
                        onOpenNumericalQuestion = {},
                        sessionPresets = emptyList(),
                        collections = emptyList(),
                        settings = StudySettingsEntity(newCardsPerDay = 1, reviewCardsPerDay = 0),
                        onSaveSessionPreset = {},
                        onDeleteSessionPreset = {},
                        onSaveExamAttempt = {},
                        onReview = { _, _, _, _, _ -> },
                        onStudyFailure = onStudyFailure,
                        retryQuestionId = retryQuestionId,
                        onRetryQuestionConsumed = onRetryQuestionConsumed,
                        questionTypeFilter = questionTypeFilter
                    )
                }
            }
        }
        if (expectedText != null) {
            composeRule.waitUntil(timeoutMillis = 10_000L) {
                composeRule.onAllNodesWithTag("study-question-ready").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("study-question-ready").assertExists()
            composeRule.onNodeWithTag("study-question-type").assertTextEquals((QuestionFormatRegistry.canonicalType(question.type) ?: question.type.trim()).uppercase())
            composeRule.onNodeWithTag("study-question-loading").assertDoesNotExist()
            composeRule.waitUntil(timeoutMillis = expectedTextTimeoutMillis) {
                composeRule.onAllNodesWithText(expectedText, substring = true).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText(expectedText, substring = true).assertExists()
        }
    }

    @Test fun flashcardRendersAnswerRevealInsteadOfLoadingForever() {
        renderReviewQuestion(QuestionEntity("ui-flashcard", "Define speed.", "Distance divided by time.", type = "Flashcard"), "Show answer")
    }

    @Test fun flashcardPracticeRevealsTheAnswer() {
        renderReviewQuestion(
            QuestionEntity("ui-flashcard-interaction", "Define speed.", "Distance divided by time.", type = "Flashcard"),
            "Show answer"
        )

        composeRule.onNodeWithText("Show answer").performClick()
        composeRule.onNodeWithText("Answer").assertExists()
        composeRule.onNodeWithText("Distance divided by time.").assertExists()
    }

    @Test fun slowOptionalContentDoesNotBlockBaseQuestionRenderer() {
        renderReviewQuestion(
            QuestionEntity("ui-slow-content", "Define acceleration.", "Rate of change of velocity.", type = "Flashcard"),
            "Show answer",
            contentLoader = { awaitCancellation() }
        )
        composeRule.onNodeWithTag("study-question-ready").assertExists()
        composeRule.onNodeWithText("Show answer").assertExists()
    }

    @Test fun failedMultipartPartsAreLoggedAndSkippedWithoutShowingPartialQuestion() {
        val question = QuestionEntity(
            "ui-retry-multipart",
            "A vehicle travels 100 m. Calculate speed and state its SI unit.",
            "",
            type = "Multipart"
        )
        val failure = AtomicReference<StudyFailureLogEntity?>(null)
        renderReviewQuestion(
            question,
            expectedText = null,
            partsLoader = { error("temporary multipart parts read failure") },
            onStudyFailure = { failure.set(it) }
        )
        composeRule.waitUntil(timeoutMillis = 10_000L) { failure.get() != null }
        val logged = requireNotNull(failure.get())
        assertEquals("LOAD_ERROR", logged.failureCategory)
        assertEquals(question.id, logged.questionId)
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-preparing").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("You're caught up").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(question.prompt).assertDoesNotExist()
    }

    @Test fun failedRequiredDerivationIsLoggedAndSkippedWithoutShowingPartialQuestion() {
        val question = QuestionEntity(
            "ui-retry-derivation",
            "Derive acceleration from Newton's second law.",
            "a = F/m",
            type = "Derivation"
        )
        val failure = AtomicReference<StudyFailureLogEntity?>(null)
        renderReviewQuestion(
            question,
            expectedText = null,
            contentLoader = { error("temporary derivation content read failure") },
            onStudyFailure = { failure.set(it) }
        )
        composeRule.waitUntil(timeoutMillis = 10_000L) { failure.get() != null }
        val logged = requireNotNull(failure.get())
        assertEquals("LOAD_ERROR", logged.failureCategory)
        assertEquals(question.id, logged.questionId)
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-preparing").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("You're caught up").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(question.prompt).assertDoesNotExist()
    }

    @Test fun emptyMultipartPartsAreLoggedAsInvalidAndSkipped() {
        val question = QuestionEntity(
            "ui-empty-multipart", "A vehicle travels 100 m. Calculate speed.", "", type = "Multipart"
        )
        val failure = AtomicReference<StudyFailureLogEntity?>(null)
        renderReviewQuestion(
            question,
            expectedText = null,
            partsLoader = { emptyList() },
            onStudyFailure = { failure.set(it) }
        )
        composeRule.waitUntil(timeoutMillis = 10_000L) { failure.get() != null }
        assertEquals("RENDER_ERROR", requireNotNull(failure.get()).failureCategory)
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-preparing").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("You're caught up").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(question.prompt).assertDoesNotExist()
    }

    @Test fun requiredDerivationTimeoutIsLoggedAsTimeout() {
        val question = QuestionEntity(
            "ui-timeout-derivation", "Derive acceleration.", "a = F/m", type = "Derivation"
        )
        val failure = AtomicReference<StudyFailureLogEntity?>(null)
        renderReviewQuestion(
            question,
            expectedText = null,
            contentLoader = { delay(5_000L); emptyList() },
            onStudyFailure = { failure.set(it) }
        )
        composeRule.waitUntil(timeoutMillis = 10_000L) { failure.get() != null }
        assertEquals("TIMEOUT", requireNotNull(failure.get()).failureCategory)
        assertTrue(requireNotNull(failure.get()).durationMillis >= 2_500L)
    }

    @Test fun retryFromStudyLogLoadsOnlyTheRequestedQuestion() {
        val question = QuestionEntity(
            "ui-log-retry-question", "Derive velocity.", "v = d/t", type = "Derivation"
        )
        val block = QuestionContentBlockEntity(
            "ui-log-retry-block", question.id, 0, "DERIVATION",
            DerivationRules.serialize(listOf(DerivationRules.Step("Rearrange the equation", "v = d/t", "Divide distance by time.")))
        )
        val loadedIds = mutableListOf<String>()
        renderReviewQuestion(
            question,
            expectedText = "Rearrange the equation",
            contentLoader = { ids -> loadedIds += ids; listOf(block).filter { it.questionId in ids } },
            retryQuestionId = question.id
        )
        assertTrue(loadedIds.all { it == question.id })
        composeRule.onNodeWithTag("study-question-ready").assertExists()
        composeRule.onNodeWithText(question.prompt).assertExists()
    }

    @Test fun failedStudyLogRetryShowsErrorAndCanRetrySameQuestionAgain() {
        val question = QuestionEntity(
            "ui-log-retry-recovery", "Derive acceleration.", "a = F/m", type = "Derivation"
        )
        val attempts = AtomicInteger(0)
        val consumed = AtomicBoolean(false)
        val block = QuestionContentBlockEntity(
            "ui-log-retry-recovery-block", question.id, 0, "DERIVATION",
            DerivationRules.serialize(listOf(DerivationRules.Step("Rearrange the equation", "a = F/m", "Divide force by mass.")))
        )
        renderReviewQuestion(
            question,
            expectedText = null,
            contentLoader = { ids -> listOf(block).filter { it.questionId in ids } },
            retryQuestionId = question.id,
            loadStudyQueueCardsOverride = { ids ->
                check(ids == listOf(question.id)) { "A Study Log retry must load only its requested question." }
                if (attempts.incrementAndGet() == 1) emptyList() else listOf(question)
            },
            onRetryQuestionConsumed = { consumed.set(true) }
        )
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("This question could not be found in the Library", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue("A failed retry must remain available for another attempt.", !consumed.get())
        composeRule.onNodeWithText("Retry this question").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-ready").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(consumed.get())
        assertEquals(2, attempts.get())
        composeRule.onNodeWithText(question.prompt).assertExists()
    }

    @Test fun failedStudyLogRetryShowsReadErrorAndCanRecoverOnSecondAttempt() {
        val question = QuestionEntity(
            "ui-log-retry-read-error", "Derive kinetic energy.", "E = 1/2 mv²", type = "Derivation"
        )
        val attempts = AtomicInteger(0)
        val consumed = AtomicBoolean(false)
        val block = QuestionContentBlockEntity(
            "ui-log-retry-read-error-block", question.id, 0, "DERIVATION",
            DerivationRules.serialize(listOf(DerivationRules.Step("Substitute the values", "E = 1/2 mv²", "Use mass and velocity.")))
        )
        renderReviewQuestion(
            question,
            expectedText = null,
            contentLoader = { ids -> listOf(block).filter { it.questionId in ids } },
            retryQuestionId = question.id,
            loadStudyQueueCardsOverride = { ids ->
                check(ids == listOf(question.id)) { "A Study Log retry must load only its requested question." }
                if (attempts.incrementAndGet() == 1) throw IllegalStateException("Temporary database read failure")
                listOf(question)
            },
            onRetryQuestionConsumed = { consumed.set(true) }
        )
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Temporary database read failure", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue("A read failure must not consume the retry request.", !consumed.get())
        composeRule.onNodeWithText("Retry this question").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-ready").fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(consumed.get())
        assertEquals(2, attempts.get())
        composeRule.onNodeWithText(question.prompt).assertExists()
    }

    @Test fun missingRequiredDerivationPayloadIsLoggedAsInvalidAndSkipped() {
        val question = QuestionEntity(
            "ui-missing-derivation", "Derive the equation for momentum.", "p = mv", type = "Derivation"
        )
        val failure = AtomicReference<StudyFailureLogEntity?>(null)
        renderReviewQuestion(question, expectedText = null, contentLoader = { emptyList() }, onStudyFailure = { failure.set(it) })
        composeRule.waitUntil(timeoutMillis = 10_000L) { failure.get() != null }
        assertEquals("RENDER_ERROR", requireNotNull(failure.get()).failureCategory)
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-preparing").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("You're caught up").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(question.prompt).assertDoesNotExist()
    }

    @Test fun multipartQuestionWaitsForRequiredPartsBeforeRendering() {
        val question = QuestionEntity(
            "ui-slow-parts", "A vehicle travels 100 m. Calculate speed.", "", type = "Multipart"
        )
        val failure = AtomicReference<StudyFailureLogEntity?>(null)
        renderReviewQuestion(
            question,
            expectedText = null,
            partsLoader = { delay(5_000L); emptyList() },
            onStudyFailure = { failure.set(it) }
        )
        composeRule.waitUntil(timeoutMillis = 2_000L) {
            composeRule.onAllNodesWithText("Loading question parts…").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(question.prompt).assertDoesNotExist()
        composeRule.waitUntil(timeoutMillis = 10_000L) { failure.get() != null }
        assertEquals("TIMEOUT", requireNotNull(failure.get()).failureCategory)
    }

    @Test fun failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry() {
        val question = QuestionEntity(
            "ui-optional-content-retry", "Define momentum.", "Mass multiplied by velocity.", type = "Flashcard"
        )
        val attempts = AtomicInteger(0)
        val firstAttemptStarted = CompletableDeferred<Unit>()
        val releaseFirstAttemptFailure = CompletableDeferred<Unit>()
        val failure = AtomicReference<StudyFailureLogEntity?>(null)
        val extra = QuestionContentBlockEntity(
            "ui-optional-content-retry-block", question.id, 0, "LIST", "Additional definition details loaded after retry."
        )
        renderReviewQuestion(
            question,
            "Show answer",
            onStudyFailure = { failure.set(it) },
            contentLoader = { ids ->
                check(ids == listOf(question.id)) { "Optional-content loader received unexpected IDs: $ids" }
                if (attempts.incrementAndGet() == 1) {
                    firstAttemptStarted.complete(Unit)
                    releaseFirstAttemptFailure.await()
                    error("temporary optional content read failure")
                }
                listOf(extra)
            }
        )

        // Prove the base card remains usable while its supplemental content is pending.
        composeRule.onNodeWithText("Show answer").assertExists()
        composeRule.onNodeWithText("Show answer").performClick()
        composeRule.onNodeWithText("Answer").assertExists()
        composeRule.onNodeWithText("Mass multiplied by velocity.").assertExists()

        fun collectRetrySemantics(node: SemanticsNode): List<String> = buildList {
            runCatching { node.config[SemanticsProperties.Text].map { it.text } }
                .getOrDefault(emptyList()).forEach { add("Text=$it") }
            runCatching { node.config[SemanticsProperties.TestTag] }.getOrNull()?.let { add("TestTag=$it") }
            runCatching { node.config[SemanticsProperties.StateDescription] }.getOrNull()?.let { add("State=$it") }
            addAll(node.children.flatMap(::collectRetrySemantics))
        }
        fun waitForRetryStage(stage: String, condition: () -> Boolean) {
            val result = runCatching { composeRule.waitUntil(timeoutMillis = 10_000L, condition = condition) }
            if (result.isFailure) {
                val snapshot = runCatching {
                    composeRule.onAllNodes(isRoot(), useUnmergedTree = true)
                        .fetchSemanticsNodes().flatMap(::collectRetrySemantics).distinct().joinToString(" | ")
                }.getOrDefault("<semantics snapshot unavailable>")
                throw AssertionError(
                    "Optional-content retry timed out at '$stage'; attempts=${attempts.get()}, " +
                        "loaderStarted=${firstAttemptStarted.isCompleted}, failure=${failure.get()?.failureCategory}, " +
                        "retryRelease=${releaseFirstAttemptFailure.isCompleted}; semantics=$snapshot",
                    result.exceptionOrNull()
                )
            }
        }

        // Coordinate the first asynchronous read and its controlled failure explicitly.
        waitForRetryStage("first loader attempt started") { firstAttemptStarted.isCompleted }
        releaseFirstAttemptFailure.complete(Unit)
        waitForRetryStage("first loader failure was recorded") { failure.get() != null }
        assertEquals("LOAD_ERROR", requireNotNull(failure.get()).failureCategory)
        waitForRetryStage("retry affordance became visible") {
            composeRule.onAllNodesWithTag("study-question-content-retry").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Retry additional content").assertHasClickAction().performClick()
        waitForRetryStage("second loader attempt started") { attempts.get() == 2 }
        waitForRetryStage("retried content became visible") {
            composeRule.onAllNodesWithText("Additional definition details loaded after retry.", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Answer").assertExists()
        composeRule.onNodeWithText("Mass multiplied by velocity.").assertExists()
        composeRule.onNodeWithTag("study-question-content-retry").assertDoesNotExist()
        assertEquals("Exactly one retry should follow the initial failed attempt.", 2, attempts.get())
    }

    @Test fun multipartPartsRenderBeforeSlowOptionalContentFinishes() {
        val question = QuestionEntity("ui-multipart-fast-parts", "A cyclist travels 150 m in 10 s. Answer both parts.", "", type = "Multipart")
        val parts = listOf(
            QuestionPartEntity("ui-fast-part-a", question.id, 0, "Part A: Calculate average speed.", "15 m/s"),
            QuestionPartEntity("ui-fast-part-b", question.id, 1, "Part B: State the SI unit of speed.", "m/s")
        )
        renderReviewQuestion(
            question,
            "Part A: Calculate average speed",
            parts = parts,
            contentLoader = { awaitCancellation() },
            expectedTextTimeoutMillis = 2_000L
        )
    }

    @Test fun mcqRendersSingleChoiceControls() {
        renderReviewQuestion(QuestionEntity("ui-mcq", "What is 2 + 2?", "4", type = "MCQ", optionsJson = JSONArray(listOf("3", "4", "5", "6")).toString()), "Check answer")
    }

    @Test fun trueFalseRendersSingleChoiceControls() {
        renderReviewQuestion(QuestionEntity("ui-true-false", "The SI unit of force is the newton.", "True", type = "True/False", optionsJson = JSONArray(listOf("True", "False")).toString()), "Check answer")
    }

    @Test fun trueFalsePracticeSubmitsAnIncorrectChoiceAndRevealsTheCorrectAnswer() {
        val question = QuestionEntity(
            "ui-true-false-interaction",
            "The SI unit of force is the newton.",
            "True",
            type = "True/False",
            optionsJson = JSONArray(listOf("True", "False")).toString()
        )
        renderReviewQuestion(question, "Check answer")

        composeRule.onNodeWithContentDescription("Option B, False").performClick()
        composeRule.onNodeWithText("Check answer").assertIsEnabled().performClick()
        composeRule.onNodeWithText("Not quite — review the correct answer.").assertExists()
        composeRule.onNodeWithText("Answer: True").assertExists()
    }

    @Test fun multiSelectRendersMultiAnswerControls() {
        renderReviewQuestion(QuestionEntity("ui-multi", "Select prime numbers.", MultiSelectRules.encode(listOf("2", "3")), type = "Multi-select", optionsJson = JSONArray(listOf("2", "3", "4", "6")).toString()), "Select all correct answers")
    }

    @Test fun mcqPracticeChecksAnIncorrectChoiceAndRevealsTheCorrectAnswer() {
        val question = QuestionEntity("ui-mcq-interaction", "What is 2 + 2?", "4", type = "MCQ", optionsJson = JSONArray(listOf("3", "4", "5", "6")).toString())
        renderReviewQuestion(question, "Check answer")

        composeRule.onNodeWithContentDescription("Option A, 3").performClick()
        composeRule.onNodeWithText("Check answer").assertIsEnabled().performClick()
        composeRule.onNodeWithText("Not quite — review the correct answer.").assertExists()
        composeRule.onNodeWithText("Answer: 4").assertExists()
    }

    @Test fun multiSelectPracticeChecksTheCompleteSelectedSet() {
        val question = QuestionEntity(
            "ui-multi-interaction", "Select prime numbers.", MultiSelectRules.encode(listOf("2", "3")),
            type = "Multi-select", optionsJson = JSONArray(listOf("2", "3", "4", "6")).toString()
        )
        renderReviewQuestion(question, "Select all correct answers")

        composeRule.onNodeWithContentDescription("Option A, 2").performClick()
        composeRule.onNodeWithContentDescription("Option B, 3").performClick()
        composeRule.onNodeWithText("Check answers").assertIsEnabled().performClick()
        composeRule.onNodeWithText("All correct options selected").assertExists()
        composeRule.onNodeWithText("Correct answers: 2; 3").assertExists()
    }

    @Test fun clozeRendersMaskedDeletion() {
        val prompt = "The SI unit of force is {{c1::newton}}."
        renderReviewQuestion(QuestionEntity("ui-cloze", prompt, "newton", type = "Cloze"), ClozeRules.mask(prompt))
    }

    @Test fun clozePracticeRevealsTheDeletedAnswer() {
        val prompt = "The SI unit of force is {{c1::newton}}."
        renderReviewQuestion(QuestionEntity("ui-cloze-interaction", prompt, "newton", type = "Cloze"), ClozeRules.mask(prompt))

        composeRule.onNodeWithText("Show answer").performClick()
        composeRule.onNodeWithText("Answer").assertExists()
        composeRule.onNodeWithText("newton").assertExists()
    }

    @Test fun matchingRendersPairSelectors() {
        val pairs = MatchingOrderingRules.encodePairs(linkedMapOf("Mass" to "kilogram (kg)", "Time" to "second (s)"))
        renderReviewQuestion(QuestionEntity("ui-matching", "Match each quantity to its SI unit.", pairs, type = "Matching", optionsJson = JSONArray(listOf("Mass", "Time")).toString()), "Match each item with its corresponding pair")
    }

    @Test fun matchingPracticeSubmitsSelectedPairsAndReportsIncorrectMapping() {
        val pairs = MatchingOrderingRules.encodePairs(linkedMapOf("Mass" to "kilogram (kg)", "Time" to "second (s)"))
        val question = QuestionEntity("ui-matching-interaction", "Match each quantity to its SI unit.", pairs, type = "Matching", optionsJson = JSONArray(listOf("Mass", "Time")).toString())
        renderReviewQuestion(question, "Match each item with its corresponding pair")

        composeRule.onNodeWithContentDescription("Match Mass with second (s)").performClick()
        composeRule.onNodeWithContentDescription("Match Time with kilogram (kg)").performClick()
        composeRule.onNodeWithText("Check matches").assertIsEnabled().performClick()
        composeRule.onNodeWithText("Some matches are incorrect.").assertExists()
    }

    @Test fun studyLogRetryCanonicalizesLegacyMatchingTypeCasingAndWhitespace() {
        val pairs = MatchingOrderingRules.encodePairs(linkedMapOf("Mass" to "kilogram (kg)", "Time" to "second (s)"))
        val question = QuestionEntity(
            "ui-matching-legacy-type", "Match each quantity to its SI unit.", pairs,
            type = "  mAtChInG  ", optionsJson = JSONArray(listOf("Mass", "Time")).toString()
        )
        renderReviewQuestion(
            question,
            "Match each item with its corresponding pair",
            retryQuestionId = question.id,
            includeInInitialQueue = false,
            loadStudyQueueCardsOverride = { ids -> listOf(question).filter { it.id in ids } }
        )
        composeRule.onNodeWithTag("study-question-type").assertTextEquals("MATCHING")
        composeRule.onNodeWithText("Mass").assertExists()
        composeRule.onNodeWithText("Time").assertExists()
    }

    @Test fun orderingRendersMoveControls() {
        val answer = MatchingOrderingRules.encodeOrder(listOf("First", "Second", "Third"))
        renderReviewQuestion(QuestionEntity("ui-ordering", "Arrange the stages in order.", answer, type = "Ordering", optionsJson = JSONArray(listOf("First", "Second", "Third")).toString()), "Arrange the items in the correct order")
    }

    @Test fun orderingPracticeMovesItemsAndSubmitsTheCorrectSequence() {
        val answer = MatchingOrderingRules.encodeOrder(listOf("First", "Second", "Third"))
        val question = QuestionEntity("ui-ordering-interaction", "Arrange the stages in order.", answer, type = "Ordering", optionsJson = JSONArray(listOf("First", "Second", "Third")).toString())
        renderReviewQuestion(question, "Arrange the items in the correct order")

        composeRule.onNodeWithContentDescription("Move First up from position 3").performClick()
        composeRule.onNodeWithContentDescription("Move First up from position 2").performClick()
        composeRule.onNodeWithContentDescription("Move Third down from position 2").performClick()
        composeRule.onNodeWithText("Check order").performClick()
        composeRule.onNodeWithText("Correct order").assertExists()
    }

    @Test fun multipartLoadsAndRendersSubquestions() {
        val question = QuestionEntity("ui-multipart", "A cyclist travels 150 m in 10 s. Answer both parts.", "", type = "Multipart")
        val parts = listOf(
            QuestionPartEntity("ui-part-a", question.id, 0, "Part A: Calculate average speed.", "15 m/s", points = 2.0),
            QuestionPartEntity("ui-part-b", question.id, 1, "Part B: State the SI unit of speed.", "m/s", points = 1.0)
        )
        renderReviewQuestion(question, "Part A: Calculate average speed", parts = parts)
    }

    @Test fun multipartPracticeRevealsEveryPartAnswerAndExplanation() {
        val question = QuestionEntity("ui-multipart-reveal", "A cyclist travels 150 m in 10 s. Answer both parts.", "", type = "Multipart")
        val parts = listOf(
            QuestionPartEntity("ui-part-reveal-a", question.id, 0, "Part A: Calculate average speed.", "15 m/s", explanation = "Divide distance by time.", points = 2.0),
            QuestionPartEntity("ui-part-reveal-b", question.id, 1, "Part B: State the SI unit of speed.", "m/s", explanation = "The SI unit is metre per second.", points = 1.0)
        )
        renderReviewQuestion(question, "Part A: Calculate average speed", parts = parts)
        composeRule.onNodeWithText("Reveal all part answers").performClick()
        composeRule.onNodeWithText("15 m/s").assertExists()
        composeRule.onNodeWithText("m/s").assertExists()
        composeRule.onNodeWithText("Divide distance by time.").assertExists()
        composeRule.onNodeWithText("The SI unit is metre per second.").assertExists()
    }

    @Test fun derivationRendersInteractiveSteps() {
        val question = QuestionEntity("ui-derivation", "Derive acceleration from Newton's second law.", "a = F/m", type = "Derivation")
        val source = DerivationRules.serialize(listOf(DerivationRules.Step("Rearrange Newton's second law", "a = F/m", "Divide both sides by mass.")))
        val block = QuestionContentBlockEntity("ui-derivation-block", question.id, 0, "DERIVATION", source)
        renderReviewQuestion(question, "Derivation practice", blocks = listOf(block))
    }

    @Test fun derivationPracticeChecksAnswersRevealsHintsAndCompletesEveryStep() {
        val source = DerivationRules.serialize(listOf(
            DerivationRules.Step("Rearrange", "a = F/m", "Divide both sides by mass.", hint = "Make a the subject."),
            DerivationRules.Step("Substitute", "a = 12/3", "Insert the known values.", hint = "Replace force and mass with their values.")
        ))
        composeRule.setContent {
            MaterialTheme { DerivationBlock(source) }
        }

        composeRule.onNodeWithText("Derivation practice · 1 / 2").assertExists()
        composeRule.onNodeWithText("Next step").assertIsNotEnabled()
        composeRule.onNodeWithText("Show hint").performClick()
        composeRule.onNodeWithText("Make a the subject.").assertExists()
        composeRule.onNodeWithText("Hide hint").performClick()
        composeRule.onNodeWithText("Make a the subject.").assertDoesNotExist()

        composeRule.onNodeWithText("Your equation for this step").performTextInput("a = F/m")
        composeRule.onNodeWithText("Check step").performClick()
        composeRule.onNodeWithText("Correct — this matches an accepted form.").assertExists()
        composeRule.onNodeWithText("Next step").assertIsEnabled().performClick()
        composeRule.onNodeWithText("Derivation practice · 2 / 2").assertExists()

        composeRule.onNodeWithText("Your equation for this step").performTextInput("a = 0")
        composeRule.onNodeWithText("Check step").performClick()
        composeRule.onNodeWithText("Not an accepted form yet. Try again or reveal the step.").assertExists()
        composeRule.onNodeWithText("Reveal step").performClick()
        composeRule.onNodeWithText("Expected equation").assertExists()
        composeRule.onNodeWithText("Derivation complete — all 2 steps completed.").assertExists()
    }

    @Test fun imageOcclusionRendersDiagramAndRegionAnswerFields() {
        val regions = ImageOcclusionRules.encodeRegions(listOf(ImageOcclusionRules.Region("R1", 10.0, 10.0, 20.0, 20.0, "Nucleus")))
        val answer = ImageOcclusionRules.encodeResponse(mapOf("R1" to "Nucleus"))
        val question = QuestionEntity("ui-occlusion", "Label the diagram region.", answer, type = "Image Occlusion", optionsJson = regions)
        val image = QuestionContentBlockEntity(
            "ui-occlusion-image", question.id, 0, "IMAGE",
            mediaBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAIAAAACCAYAAABytg0kAAAAFElEQVR4nGP8z8Dwn4GBgYGJAQoAHxcCAk+Uzr4AAAAASUVORK5CYII=",
            altText = "Sample labelled diagram"
        )
        renderReviewQuestion(question, "Label each numbered region", blocks = listOf(image))
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithContentDescription("Sample labelled diagram").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun imageOcclusionWorkspacePracticeUsesFilteredPracticeQueue() {
        val query = AtomicReference<StudyQueueQuery?>(null)
        val regions = ImageOcclusionRules.encodeRegions(listOf(
            ImageOcclusionRules.Region("R1", 10.0, 10.0, 20.0, 20.0, "Nucleus")
        ))
        val question = QuestionEntity(
            "ui-occlusion-filtered-practice", "Label the cell diagram.",
            ImageOcclusionRules.encodeResponse(mapOf("R1" to "Nucleus")),
            type = "Image Occlusion", optionsJson = regions
        )
        val image = QuestionContentBlockEntity(
            "ui-occlusion-filtered-practice-image", question.id, 0, "IMAGE",
            mediaBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAIAAAACCAYAAABytg0kAAAAFElEQVR4nGP8z8Dwn4GBgYGJAQoAHxcCAk+Uzr4AAAAASUVORK5CYII=",
            altText = "Cell diagram"
        )
        renderReviewQuestion(
            question, "Label each numbered region", blocks = listOf(image),
            questionTypeFilter = "Image Occlusion", onQueueQuery = { query.set(it) }
        )
        assertEquals("Image Occlusion", query.get()?.questionType)
        composeRule.onNodeWithText("Image Occlusion only • Practice mode does not change FSRS").assertExists()
    }

    @Test fun imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback() {
        val regions = ImageOcclusionRules.encodeRegions(listOf(
            ImageOcclusionRules.Region("R1", 10.0, 10.0, 20.0, 20.0, "Nucleus"),
            ImageOcclusionRules.Region("R2", 40.0, 10.0, 20.0, 20.0, "Cell membrane")
        ))
        val answer = ImageOcclusionRules.encodeResponse(mapOf("R1" to "Nucleus", "R2" to "Cell membrane"))
        val question = QuestionEntity("ui-occlusion-interaction", "Label both cell diagram regions.", answer, type = "Image Occlusion", optionsJson = regions)
        val image = QuestionContentBlockEntity(
            "ui-occlusion-interaction-image", question.id, 0, "IMAGE",
            mediaBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAIAAAACCAYAAABytg0kAAAAFElEQVR4nGP8z8Dwn4GBgYGJAQoAHxcCAk+Uzr4AAAAASUVORK5CYII=",
            altText = "Sample cell diagram"
        )
        renderReviewQuestion(question, "Label each numbered region", blocks = listOf(image))
        // Give every asynchronous UI boundary a named failure and a semantic snapshot. A bare
        // ComposeTimeoutException does not identify which of several waits failed in CI output.
        fun collectStageSemantics(node: SemanticsNode): List<String> {
            val values = buildList {
                runCatching { node.config[SemanticsProperties.Text].map { it.text } }
                    .getOrDefault(emptyList()).forEach { add("Text=$it") }
                runCatching { node.config[SemanticsProperties.EditableText].text }
                    .getOrNull()?.let { add("EditableText=$it") }
                runCatching { node.config[SemanticsProperties.ContentDescription].joinToString() }
                    .getOrNull()?.takeIf { it.isNotBlank() }?.let { add("ContentDescription=$it") }
                runCatching { node.config[SemanticsProperties.StateDescription] }
                    .getOrNull()?.let { add("StateDescription=$it") }
                runCatching { node.config[SemanticsProperties.TestTag] }
                    .getOrNull()?.let { add("TestTag=$it") }
            }
            return values + node.children.flatMap(::collectStageSemantics)
        }
        fun waitForImageOcclusionStage(stage: String, condition: () -> Boolean) {
            val wait = runCatching { composeRule.waitUntil(timeoutMillis = 5_000L, condition = condition) }
            if (wait.isFailure) {
                // DropdownMenu is hosted in a separate popup semantics root. Capture every
                // root so a timeout can distinguish a missing popup from a selector mismatch.
                val snapshot = runCatching {
                    composeRule.onAllNodes(isRoot(), useUnmergedTree = true)
                        .fetchSemanticsNodes()
                        .flatMap(::collectStageSemantics)
                        .distinct().joinToString(" | ")
                }.getOrDefault("<all-root semantics snapshot unavailable>")
                throw AssertionError("Timed out waiting for Image Occlusion stage '$stage'; semantics: $snapshot")
            }
        }
        // This is explicitly a Practice-mode interaction test. The shared renderer starts in
        // Due mode by default, so select Practice through the same overflow menu used in-app.
        // Target the IconButton itself, not its nested icon's content description. Requiring
        // click semantics makes a bad selector fail immediately instead of silently waiting.
        val studyOptionsTrigger = composeRule.onNodeWithTag("study-options-overflow-trigger", useUnmergedTree = true)
        studyOptionsTrigger.assertHasClickAction()
        // Use an actual pointer tap rather than invoking the semantics click action. The latter
        // reported a successful action but did not move the trigger out of Collapsed in CI.
        studyOptionsTrigger.performTouchInput { click() }
        composeRule.waitForIdle()
        // Verify the state mutation independently of Popup semantics. This distinguishes a
        // trigger callback/recomposition problem from a DropdownMenu window/rendering problem.
        waitForImageOcclusionStage("study-options trigger expanded state") {
            composeRule.onAllNodesWithTag("study-options-overflow-trigger", useUnmergedTree = true)
                .fetchSemanticsNodes().any { node ->
                    runCatching { node.config[SemanticsProperties.StateDescription] == "Expanded" }
                        .getOrDefault(false)
                }
        }
        // Separate popup visibility from menu-item lookup. If the state checkpoint passes but
        // this fails, the trigger changed state and the remaining issue is Popup presentation.
        waitForImageOcclusionStage("study-options popup container") {
            composeRule.onAllNodesWithTag("study-options-overflow-menu", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        waitForImageOcclusionStage("tagged Practice menu item in study-options popup") {
            composeRule.onAllNodesWithTag("study-mode-option-Practice", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("study-mode-option-Practice", useUnmergedTree = true).performClick()
        waitForImageOcclusionStage("Practice-mode explanatory notice") {
            composeRule.onAllNodesWithText(
                "Practice mode never changes your FSRS schedule or review history.",
                substring = true
            ).fetchSemanticsNodes().isNotEmpty()
        }
        val firstAnswerField = composeRule.onNodeWithContentDescription("Answer for diagram region 1, R1")
        val secondAnswerField = composeRule.onNodeWithContentDescription("Answer for diagram region 2, R2")
        firstAnswerField.performTextInput("Wrong label")
        composeRule.waitForIdle()
        firstAnswerField.assertTextContains("Wrong label", substring = true)
        secondAnswerField.performTextInput("Cell membrane")
        composeRule.waitForIdle()
        firstAnswerField.assertTextContains("Wrong label", substring = true)
        secondAnswerField.assertTextContains("Cell membrane", substring = true)
        // Bring the actual submit Button into the visible scroll viewport (the answer fields
        // may have opened the IME), then dispatch a real pointer tap. A semantics performClick
        // can report an action without proving that the learner-visible control was reachable.
        val checkLabelsButton = composeRule.onNodeWithTag("image-occlusion-check-labels")
        checkLabelsButton.assertHasClickAction()
        checkLabelsButton.assertIsEnabled()
        checkLabelsButton.performScrollTo()
        composeRule.waitForIdle()
        checkLabelsButton.performTouchInput { click() }
        composeRule.waitForIdle()
        composeRule.onRoot().printToLog("IMAGE_OCCLUSION_IMMEDIATELY_AFTER_SUBMIT")
        // A merged ancestor can hide descendant test tags. Query the feedback node in the
        // unmerged tree and retain a semantic snapshot if the state transition still times out.
        fun collectRenderedSemantics(node: SemanticsNode): List<String> {
            val values = buildList {
                runCatching { node.config[SemanticsProperties.Text].map { it.text } }.getOrDefault(emptyList()).forEach { add("Text=$it") }
                runCatching { node.config[SemanticsProperties.EditableText].text }.getOrNull()?.let { add("EditableText=$it") }
                runCatching { node.config[SemanticsProperties.ContentDescription].joinToString() }.getOrNull()?.takeIf { it.isNotBlank() }?.let { add("ContentDescription=$it") }
                runCatching { node.config[SemanticsProperties.StateDescription] }.getOrNull()?.let { add("StateDescription=$it") }
            }
            return values + node.children.flatMap(::collectRenderedSemantics)
        }
        val feedbackWait = runCatching {
            composeRule.waitUntil(timeoutMillis = 5_000L) {
                composeRule.onAllNodesWithTag("image-occlusion-feedback-count", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
        }
        val semanticsRoot = composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
        val renderedSemantics = collectRenderedSemantics(semanticsRoot).distinct()
        composeRule.onRoot().printToLog("IMAGE_OCCLUSION_AFTER_SUBMIT")
        assertTrue(
            "Feedback node did not appear after submit; rendered semantics: ${renderedSemantics.joinToString(" | ")}",
            feedbackWait.isSuccess
        )
        assertTrue(
            "Expected feedback count after submission; rendered semantics: ${renderedSemantics.joinToString(" | ")}",
            renderedSemantics.any { it == "Text=1 of 2 diagram labels correct" }
        )
        composeRule.onNodeWithTag("image-occlusion-feedback-count").assertExists()
        assertTrue(composeRule.onAllNodesWithTag("image-occlusion-check-labels").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithText("1 of 2 diagram labels correct").assertExists()
        composeRule.onNodeWithText("Your label: Wrong label").assertExists()
        composeRule.onNodeWithText("Correct label: Nucleus").assertExists()
        composeRule.onNodeWithContentDescription("Answer for diagram region 1, R1").assertExists()
    }

    private fun sampleStudyFailureLog(id: String, questionId: String, resolved: Boolean) = StudyFailureLogEntity(
        id = id,
        questionId = questionId,
        questionPrompt = "Prompt for $questionId",
        questionType = "Derivation",
        subject = "Physics",
        chapter = "Motion",
        failureCategory = "LOAD_ERROR",
        message = "Temporary content load failure",
        durationMillis = 3_000L,
        occurredAt = 1_700_000_000_000L,
        isRead = true,
        isResolved = resolved
    )

    @Test fun retryingStudyLogEntryPreservesUnreadStateUntilExplicitlyMarkedRead() {
        val log = sampleStudyFailureLog("retry-unread-log", "deleted-source-question", resolved = false)
            .copy(isRead = false, questionPrompt = "Original prompt retained after source deletion")
        val retryIds = mutableListOf<String>()
        val readChanges = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = listOf(log),
                    onMarkRead = { readChanges += it },
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = { retryIds += it }
                )
            }
        }

        composeRule.onNodeWithContentDescription("Retry loading question deleted-sour").performScrollTo().performClick()

        assertEquals(listOf("deleted-source-question"), retryIds)
        assertTrue("Retry must not silently mark the failure as read", readChanges.isEmpty())
        composeRule.onNodeWithText("Unread (1)").assertExists()
        composeRule.onNodeWithText("Original prompt retained after source deletion").assertExists()
    }

    @Test fun studyLogFiltersShowOnlyTheSelectedResolutionState() {
        val logs = listOf(
            sampleStudyFailureLog("resolved-log-a", "resolved-question-a", resolved = true),
            sampleStudyFailureLog("resolved-log-b", "resolved-question-b", resolved = true),
            sampleStudyFailureLog("open-log", "open-question", resolved = false)
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("All (3)").assertExists()
        composeRule.onNodeWithText("Open (1)").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
        composeRule.onNodeWithTag("study-log-resolved-question-a").assertDoesNotExist()
        composeRule.onNodeWithText("Resolved (2)").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-resolved-question-a").assertExists()
        composeRule.onNodeWithTag("study-log-resolved-question-b").assertExists()
        composeRule.onNodeWithTag("study-log-open-question").assertDoesNotExist()
        composeRule.onNodeWithText("All (3)").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
    }

    @Test fun studyLogUnreadFilterComposesWithResolutionFilterAndSearch() {
        val logs = listOf(
            sampleStudyFailureLog("open-unread", "open-unread-question", resolved = false).copy(isRead = false),
            sampleStudyFailureLog("open-read", "open-read-question", resolved = false),
            sampleStudyFailureLog("resolved-unread", "resolved-unread-question", resolved = true).copy(isRead = false)
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Unread (2)").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-open-unread-question").assertExists()
        composeRule.onNodeWithTag("study-log-resolved-unread-question").assertExists()
        composeRule.onNodeWithTag("study-log-open-read-question").assertDoesNotExist()
        composeRule.onNodeWithText("Open (2)").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-open-unread-question").assertExists()
        composeRule.onNodeWithTag("study-log-resolved-unread-question").assertDoesNotExist()
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("resolved-unread")
        composeRule.onNodeWithText("No matching study logs").assertExists()
        composeRule.onNodeWithContentDescription("Clear search").performScrollTo().performClick()
        composeRule.onNodeWithText("Unread (2)").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-open-read-question").assertExists()
    }

    @Test fun studyLogCanExpandAndCollapseFullFailureDetails() {
        val log = sampleStudyFailureLog("details-log", "details-question", resolved = false).copy(
            questionPrompt = "A long prompt with the complete context needed to diagnose a required payload loading failure.",
            message = "The required derivation payload could not be loaded because the content block was temporarily unavailable."
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = listOf(log),
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Full question prompt").assertDoesNotExist()
        composeRule.onNodeWithText("Show details").performScrollTo().performClick()
        composeRule.onNodeWithText("Full question prompt").assertExists()
        assertEquals(2, composeRule.onAllNodesWithText(log.questionPrompt).fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Full failure message").assertExists()
        assertEquals(2, composeRule.onAllNodesWithText(log.message).fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Question ID: ${log.questionId}").assertExists()
        composeRule.onNodeWithText("Failure category: ${log.failureCategory}").assertExists()
        composeRule.onNodeWithText("Hide details").performScrollTo().performClick()
        composeRule.onNodeWithText("Full question prompt").assertDoesNotExist()
    }

    @Test fun studyLogCopiesOnlyCurrentlyVisibleFilteredDiagnostics() {
        val matching = sampleStudyFailureLog("visible-log", "visible-question", resolved = false).copy(
            questionPrompt = "Find the visible projectile question",
            message = "Visible failure detail"
        )
        val hidden = sampleStudyFailureLog("hidden-log", "hidden-question", resolved = true).copy(
            questionPrompt = "A different thermodynamics question",
            message = "Must not be included in this export"
        )
        val clipboard = AtomicReference<ClipboardManager>()
        composeRule.setContent {
            val manager = LocalClipboardManager.current
            SideEffect { clipboard.set(manager) }
            MaterialTheme {
                StudyLogScreen(
                    logs = listOf(matching, hidden),
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("projectile")
        composeRule.onNodeWithText("Copy visible (1)").assertExists().performScrollTo().performClick()
        val copied = clipboard.get()?.getText()?.text.orEmpty()
        assertTrue(copied.contains("Entries: 1"))
        assertTrue(copied.contains("Question ID: ${matching.questionId}"))
        assertTrue(copied.contains("Visible failure detail"))
        assertFalse(copied.contains(hidden.questionId))
        assertFalse(copied.contains("Must not be included in this export"))
    }

    @Test fun studyLogCopiesCompleteDiagnosticsToClipboard() {
        val log = sampleStudyFailureLog("copy-log", "copy-question", resolved = true).copy(
            questionPrompt = "Complete prompt for clipboard diagnostics",
            message = "Full failure explanation for clipboard diagnostics",
            questionType = "DERIVATION",
            subject = "Physics",
            chapter = "Kinematics",
            durationMillis = 3000L,
            isRead = false
        )
        val clipboard = AtomicReference<ClipboardManager>()
        composeRule.setContent {
            val manager = LocalClipboardManager.current
            SideEffect { clipboard.set(manager) }
            MaterialTheme {
                StudyLogScreen(
                    logs = listOf(log),
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Show details").performScrollTo().performClick()
        composeRule.onNodeWithText("Copy details").performScrollTo().performClick()
        val copied = clipboard.get()?.getText()?.text.orEmpty()
        assertTrue(copied.contains("Question ID: ${log.questionId}"))
        assertTrue(copied.contains("Question type: DERIVATION"))
        assertTrue(copied.contains("Subject: Physics"))
        assertTrue(copied.contains("Chapter: Kinematics"))
        assertTrue(copied.contains("Failure category: ${log.failureCategory}"))
        assertTrue(copied.contains("Duration: 3000 ms"))
        assertTrue(copied.contains(log.questionPrompt))
        assertTrue(copied.contains(log.message))
    }

    @Test fun studyLogCanMarkReadEntriesUnreadAndUnreadEntriesRead() {
        val logs = listOf(
            sampleStudyFailureLog("read-entry", "read-question", resolved = false),
            sampleStudyFailureLog("unread-entry", "unread-question", resolved = true).copy(isRead = false)
        )
        val markedRead = mutableListOf<String>()
        val markedUnread = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = { markedRead += it },
                    onMarkUnread = { markedUnread += it },
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Mark unread").assertExists().performScrollTo().performClick()
        composeRule.onNodeWithText("Mark read").assertExists().performScrollTo().performClick()
        assertEquals(listOf("read-entry"), markedUnread)
        assertEquals(listOf("unread-entry"), markedRead)
    }

    @Test fun studyLogMarkAllReadOnlyMarksUnreadEntries() {
        val logs = listOf(
            sampleStudyFailureLog("already-read", "read-question", resolved = false),
            sampleStudyFailureLog("unread-one", "unread-question-one", resolved = false).copy(isRead = false),
            sampleStudyFailureLog("unread-two", "unread-question-two", resolved = true).copy(isRead = false)
        )
        val markedRead = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = { markedRead += it },
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Mark all read").assertExists().performScrollTo().performClick()
        assertEquals(listOf("unread-one", "unread-two"), markedRead)
        assertTrue(!markedRead.contains("already-read"))
    }

    @Test fun studyLogMarkVisibleReadRespectsSearchAndResolutionFilters() {
        val logs = listOf(
            sampleStudyFailureLog("matching-unread", "matching-question", resolved = true).copy(
                isRead = false,
                questionPrompt = "Matching target prompt"
            ),
            sampleStudyFailureLog("matching-read", "matching-read-question", resolved = true).copy(
                isRead = true,
                questionPrompt = "Matching target already read"
            ),
            sampleStudyFailureLog("hidden-unread", "hidden-question", resolved = false).copy(
                isRead = false,
                questionPrompt = "Different open prompt"
            )
        )
        val markedRead = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = { markedRead += it },
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Resolved (2)").performScrollTo().performClick()
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("Matching target")
        composeRule.onNodeWithText("Mark visible read (1)").assertExists().performScrollTo().performClick()
        assertEquals(listOf("matching-unread"), markedRead)
        assertTrue(!markedRead.contains("matching-read"))
        assertTrue(!markedRead.contains("hidden-unread"))
    }

    @Test fun studyLogMarkVisibleUnreadRespectsSearchAndResolutionFilters() {
        val logs = listOf(
            sampleStudyFailureLog("matching-read", "matching-read-question", resolved = true).copy(
                isRead = true,
                questionPrompt = "Matching target already read"
            ),
            sampleStudyFailureLog("matching-unread", "matching-unread-question", resolved = true).copy(
                isRead = false,
                questionPrompt = "Matching target already unread"
            ),
            sampleStudyFailureLog("hidden-read", "hidden-question", resolved = false).copy(
                isRead = true,
                questionPrompt = "Different open prompt"
            )
        )
        val markedUnread = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkUnread = { markedUnread += it },
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Resolved (2)").performScrollTo().performClick()
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("Matching target")
        composeRule.onNodeWithText("Mark visible unread (1)").assertExists().performScrollTo().performClick()
        assertEquals(listOf("matching-read"), markedUnread)
        assertTrue(!markedUnread.contains("matching-unread"))
        assertTrue(!markedUnread.contains("hidden-read"))
    }

    @Test fun studyLogMarkVisibleResolvedRespectsSearchAndPreservesHiddenEntries() {
        val logs = listOf(
            sampleStudyFailureLog("matching-open", "matching-open-question", resolved = false).copy(
                questionPrompt = "Target failure requiring resolution"
            ),
            sampleStudyFailureLog("matching-resolved", "matching-resolved-question", resolved = true).copy(
                questionPrompt = "Target failure already resolved"
            ),
            sampleStudyFailureLog("hidden-open", "hidden-open-question", resolved = false).copy(
                questionPrompt = "Different failure outside search"
            )
        )
        val markedResolved = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = { markedResolved += it },
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("Target failure")
        composeRule.onNodeWithText("Mark visible resolved (1)").assertExists().performScrollTo().performClick()
        assertEquals(listOf("matching-open"), markedResolved)
        assertTrue(!markedResolved.contains("matching-resolved"))
        assertTrue(!markedResolved.contains("hidden-open"))
    }

    @Test fun studyLogCanReopenResolvedEntriesWithoutChangingReadStateOrOtherEntries() {
        val logs = listOf(
            sampleStudyFailureLog("resolved-visible", "target-question", resolved = true).copy(isRead = true),
            sampleStudyFailureLog("resolved-hidden", "other-question", resolved = true).copy(isRead = false),
            sampleStudyFailureLog("open-entry", "open-question", resolved = false).copy(isRead = true)
        )
        val reopened = mutableListOf<String>()
        val markedRead = mutableListOf<String>()
        val markedUnread = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = { markedRead += it },
                    onMarkUnread = { markedUnread += it },
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {},
                    onReopenResolved = { reopened += it }
                )
            }
        }

        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("target-question")
        composeRule.onNodeWithText("Reopen visible (1)").assertExists().performScrollTo().performClick()
        composeRule.onNodeWithText("Reopen").assertExists().performScrollTo().performClick()

        assertEquals(listOf("resolved-visible", "resolved-visible"), reopened)
        assertTrue(!reopened.contains("resolved-hidden"))
        assertTrue(!reopened.contains("open-entry"))
        assertTrue(markedRead.isEmpty())
        assertTrue(markedUnread.isEmpty())
    }

    @Test fun studyLogResetViewClearsSearchFiltersAndSortWithoutMutatingEntries() {
        val logs = listOf(
            sampleStudyFailureLog("reset-new", "reset-new-question", resolved = false).copy(
                questionPrompt = "Needle target newest", occurredAt = 3_000L, isRead = false
            ),
            sampleStudyFailureLog("reset-old", "reset-old-question", resolved = true).copy(
                questionPrompt = "Other resolved entry", occurredAt = 1_000L, isRead = true
            ),
            sampleStudyFailureLog("reset-middle", "reset-middle-question", resolved = false).copy(
                questionPrompt = "Other unresolved entry", occurredAt = 2_000L, isRead = true
            )
        )
        val readChanges = mutableListOf<String>()
        val resolvedChanges = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = { readChanges += it },
                    onMarkResolved = { resolvedChanges += it },
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 3 of 3 entries")
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("Needle target")
        composeRule.onNodeWithText("Newest first").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 1 of 3 entries")
        composeRule.onNodeWithTag("study-log-reset-filters").assertExists().performScrollTo().performClick()

        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 3 of 3 entries")
        composeRule.onNodeWithText("Newest first").assertExists()
        composeRule.onNodeWithTag("study-log-reset-filters").assertDoesNotExist()
        composeRule.onNodeWithTag("study-log-reset-new-question").assertExists()
        composeRule.onNodeWithTag("study-log-reset-old-question").assertExists()
        composeRule.onNodeWithTag("study-log-reset-middle-question").assertExists()
        assertTrue(readChanges.isEmpty())
        assertTrue(resolvedChanges.isEmpty())
        assertEquals(listOf(false, true, false), logs.map { it.isResolved })
        assertEquals(listOf(false, true, true), logs.map { it.isRead })
    }

    @Test fun studyLogCanExpandAndCollapseOnlyCurrentlyVisibleDetails() {
        val logs = listOf(
            sampleStudyFailureLog("expand-one", "expand-question-one", resolved = false),
            sampleStudyFailureLog("expand-two", "expand-question-two", resolved = true)
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithTag("study-log-toggle-visible-details")
            .assertExists()
            .assertContentDescriptionEquals("Expand details for all 2 visible study log entries")
            .performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-details-expand-one").assertExists()
        composeRule.onNodeWithTag("study-log-details-expand-two").assertExists()

        composeRule.onNodeWithTag("study-log-toggle-visible-details").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-details-expand-one").assertDoesNotExist()
        composeRule.onNodeWithTag("study-log-details-expand-two").assertDoesNotExist()

        composeRule.onAllNodesWithText("Show details")[0].performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-details-expand-one").assertExists()
        composeRule.onNodeWithTag("study-log-details-expand-two").assertDoesNotExist()
    }

    @Test fun studyLogFailureCategoryFilterComposesWithSearchAndCanBeReset() {
        val logs = listOf(
            sampleStudyFailureLog("category-timeout", "timeout-question", resolved = false).copy(failureCategory = "TIMEOUT"),
            sampleStudyFailureLog("category-load", "load-question", resolved = true).copy(failureCategory = "LOAD_ERROR"),
            sampleStudyFailureLog("category-timeout-two", "timeout-second-question", resolved = true).copy(failureCategory = "TIMEOUT")
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithTag("study-log-category-timeout").assertExists().performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 2 of 3 entries")
        composeRule.onNodeWithTag("study-log-category-load-error").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-load-question").assertExists()
        composeRule.onNodeWithTag("study-log-timeout-question").assertDoesNotExist()

        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("timeout")
        composeRule.onNodeWithText("No matching study logs").assertExists()
        composeRule.onNodeWithTag("study-log-reset-filters").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 3 of 3 entries")
        composeRule.onNodeWithTag("study-log-timeout-question").assertExists()
        composeRule.onNodeWithTag("study-log-load-question").assertExists()
    }

    @Test fun studyLogTimeRangeFilterComposesWithCategoryAndSearchAndCanBeReset() {
        val now = System.currentTimeMillis()
        val logs = listOf(
            sampleStudyFailureLog("recent-timeout", "recent-timeout-question", resolved = false).copy(
                occurredAt = now - 2L * 24 * 60 * 60 * 1000, failureCategory = "TIMEOUT"
            ),
            sampleStudyFailureLog("recent-load", "recent-load-question", resolved = true).copy(
                occurredAt = now - 5L * 24 * 60 * 60 * 1000, failureCategory = "LOAD_ERROR"
            ),
            sampleStudyFailureLog("month-timeout", "month-timeout-question", resolved = false).copy(
                occurredAt = now - 20L * 24 * 60 * 60 * 1000, failureCategory = "TIMEOUT"
            ),
            sampleStudyFailureLog("older-load", "older-load-question", resolved = true).copy(
                occurredAt = now - 45L * 24 * 60 * 60 * 1000, failureCategory = "LOAD_ERROR"
            )
        )
        val readChanges = mutableListOf<String>()
        val resolvedChanges = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = { readChanges += it },
                    onMarkResolved = { resolvedChanges += it },
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithTag("study-log-time-7d").assertExists().performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 2 of 4 entries")
        composeRule.onNodeWithTag("study-log-category-timeout").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Showing 1 of 4 entries").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 1 of 4 entries")
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("recent-timeout")
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 1 of 4 entries")
        composeRule.onNodeWithTag("study-log-reset-filters").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 4 of 4 entries")
        composeRule.onNodeWithTag("study-log-older-load-question").assertExists()
        assertTrue(readChanges.isEmpty())
        assertTrue(resolvedChanges.isEmpty())
        assertEquals(listOf(false, true, false, true), logs.map { it.isResolved })
    }

    @Test fun studyLogCustomDateRangeIsInclusiveComposesWithFiltersAndResets() {
        val zone = ZoneId.systemDefault()
        fun atStart(date: String) = LocalDate.parse(date).atStartOfDay(zone).toInstant().toEpochMilli()
        val logs = listOf(
            sampleStudyFailureLog("custom-before", "before-question", false).copy(
                occurredAt = atStart("2026-12-01"), failureCategory = "TIMEOUT"
            ),
            sampleStudyFailureLog("custom-start", "start-question", false).copy(
                occurredAt = atStart("2026-12-02"), failureCategory = "TIMEOUT"
            ),
            sampleStudyFailureLog("custom-end", "end-question", true).copy(
                occurredAt = atStart("2026-12-04"), failureCategory = "LOAD_ERROR"
            ),
            sampleStudyFailureLog("custom-after", "after-question", true).copy(
                occurredAt = atStart("2026-12-05"), failureCategory = "TIMEOUT"
            )
        )
        val readChanges = mutableListOf<String>()
        val resolvedChanges = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = { readChanges += it },
                    onMarkResolved = { resolvedChanges += it },
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithTag("study-log-custom-start-date").performScrollTo().performTextInput("2026-12-02")
        composeRule.onNodeWithTag("study-log-custom-end-date").performScrollTo().performTextInput("2026-12-04")
        composeRule.onNodeWithTag("study-log-custom-date-active").assertExists()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 2 of 4 entries")
        composeRule.onNodeWithTag("study-log-end-question").assertExists()
        composeRule.onNodeWithTag("study-log-before-question").assertDoesNotExist()

        composeRule.onNodeWithTag("study-log-category-timeout").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Showing 1 of 4 entries").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 1 of 4 entries")
        composeRule.onNodeWithTag("study-log-clear-custom-date").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 3 of 4 entries")
        composeRule.onNodeWithTag("study-log-reset-filters").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 4 of 4 entries")
        assertTrue(readChanges.isEmpty())
        assertTrue(resolvedChanges.isEmpty())
    }

    @Test fun studyLogInvalidCustomDateRangeDoesNotSilentlyShowUnfilteredEntries() {
        val logs = listOf(sampleStudyFailureLog("custom-invalid", "invalid-question", false))
        composeRule.setContent { MaterialTheme { StudyLogScreen(logs, {}, {}, {}, {}) } }
        composeRule.onNodeWithTag("study-log-custom-start-date").performScrollTo().performTextInput("2026-12-09")
        composeRule.onNodeWithTag("study-log-custom-end-date").performScrollTo().performTextInput("2026-12-01")
        composeRule.onNodeWithTag("study-log-custom-date-error").assertExists()
        composeRule.onNodeWithText("Enter a valid custom date range").assertExists()
        composeRule.onNodeWithTag("study-log-visible-count").assertTextEquals("Showing 0 of 1 entries")
    }

    @Test fun studyLogFailureInsightsShowCategoryFrequencyAndRecurringQuestionsWithoutMutatingLogs() {
        val logs = listOf(
            sampleStudyFailureLog("repeat-a", "question-repeat", resolved = false).copy(failureCategory = "TIMEOUT"),
            sampleStudyFailureLog("repeat-b", "question-repeat", resolved = true).copy(failureCategory = "LOAD_ERROR"),
            sampleStudyFailureLog("repeat-c", "question-repeat", resolved = false).copy(failureCategory = "TIMEOUT"),
            sampleStudyFailureLog("single", "question-single", resolved = false).copy(failureCategory = "TIMEOUT")
        )
        val originalReadStates = logs.map { it.isRead }
        val originalResolvedStates = logs.map { it.isResolved }
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithTag("study-log-failure-insights").assertExists()
        composeRule.onNodeWithTag("study-log-toggle-failure-insights").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-insight-category-timeout").assertExists()
        composeRule.onNodeWithTag("study-log-insight-category-load-error").assertExists()
        composeRule.onNodeWithTag("study-log-recurring-question-repeat").assertExists()
        composeRule.onNodeWithText("3 failures • Question question-rep").assertExists()
        assertEquals(originalReadStates, logs.map { it.isRead })
        assertEquals(originalResolvedStates, logs.map { it.isResolved })
    }

    @Test fun studyLogRecurringFailurePatternsGroupByQuestionAndCategory() {
        val first = sampleStudyFailureLog("pattern-a", "question-retry", false).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_000_000L
        )
        val second = sampleStudyFailureLog("pattern-b", "question-retry", true).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_100_000L
        )
        val differentCategory = sampleStudyFailureLog("pattern-c", "question-retry", false).copy(
            failureCategory = "LOAD_ERROR", occurredAt = 1_700_000_200_000L
        )
        val otherQuestion = sampleStudyFailureLog("pattern-d", "question-other", false).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_300_000L
        )
        val logs = listOf(first, second, differentCategory, otherQuestion)
        val readStates = logs.map { it.isRead }
        val resolvedStates = logs.map { it.isResolved }

        val patterns = buildRecurringStudyFailurePatterns(logs)
        assertEquals(1, patterns.size)
        assertEquals("question-retry", patterns.single().questionId)
        assertEquals("TIMEOUT", patterns.single().failureCategory)
        assertEquals(2, patterns.single().failureCount)
        assertEquals(second.occurredAt, patterns.single().lastOccurredAt)

        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(logs, {}, {}, {}, {})
            }
        }
        composeRule.onNodeWithTag("study-log-toggle-failure-insights").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-recurring-pattern-question-retry-TIMEOUT").assertExists()
        assertEquals(readStates, logs.map { it.isRead })
        assertEquals(resolvedStates, logs.map { it.isResolved })
    }

    @Test fun studyLogInvestigationTimelinePreservesChronologyAndResolutionCounts() {
        val first = sampleStudyFailureLog("incident-a", "question-retry", false).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_000_000L, isResolved = false
        )
        val latest = sampleStudyFailureLog("incident-b", "question-retry", true).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_300_000L, isResolved = true
        )
        val middle = sampleStudyFailureLog("incident-c", "question-retry", false).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_100_000L, isResolved = false
        )
        val isolated = sampleStudyFailureLog("incident-isolated", "question-single", false).copy(
            failureCategory = "LOAD_ERROR", occurredAt = 1_700_000_400_000L
        )
        val logs = listOf(latest, isolated, first, middle)
        val readStates = logs.map { it.isRead }
        val resolvedStates = logs.map { it.isResolved }

        val timeline = buildStudyFailureInvestigationTimeline(logs)
        assertEquals(1, timeline.size)
        val incident = timeline.single()
        assertEquals("question-retry", incident.questionId)
        assertEquals("TIMEOUT", incident.failureCategory)
        assertEquals(3, incident.failureCount)
        assertEquals(first.occurredAt, incident.firstOccurredAt)
        assertEquals(latest.occurredAt, incident.lastOccurredAt)
        assertEquals(listOf(first.occurredAt, middle.occurredAt, latest.occurredAt), incident.recentOccurrences)
        assertEquals(listOf(first.id, middle.id, latest.id), incident.occurrenceIds)
        assertEquals(1, incident.resolvedCount)
        assertEquals(2, incident.unresolvedCount)

        composeRule.setContent {
            MaterialTheme { StudyLogScreen(logs, {}, {}, {}, {}) }
        }
        composeRule.onNodeWithTag("study-log-toggle-failure-insights").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-investigation-incident-question-retry-TIMEOUT").assertExists()
        composeRule.onNodeWithText("Status: 2 unresolved · 1 resolved").assertExists()
        assertEquals(readStates, logs.map { it.isRead })
        assertEquals(resolvedStates, logs.map { it.isResolved })
    }

    @Test fun studyLogRecurringIncidentsCanBeComparedWithoutChangingRecords() {
        val logs = listOf(
            sampleStudyFailureLog("compare-a1", "question-a", false).copy(failureCategory = "TIMEOUT", occurredAt = 1_700_000_000_000L, isResolved = false),
            sampleStudyFailureLog("compare-a2", "question-a", true).copy(failureCategory = "TIMEOUT", occurredAt = 1_700_000_100_000L, isResolved = true),
            sampleStudyFailureLog("compare-a3", "question-a", false).copy(failureCategory = "TIMEOUT", occurredAt = 1_700_000_200_000L, isResolved = false),
            sampleStudyFailureLog("compare-b1", "question-b", false).copy(failureCategory = "LOAD_ERROR", occurredAt = 1_700_000_000_000L, isResolved = false),
            sampleStudyFailureLog("compare-b2", "question-b", true).copy(failureCategory = "LOAD_ERROR", occurredAt = 1_700_000_050_000L, isResolved = true)
        )
        val readStates = logs.map { it.isRead }
        val resolvedStates = logs.map { it.isResolved }
        composeRule.setContent { MaterialTheme { StudyLogScreen(logs, {}, {}, {}, {}) } }
        composeRule.onNodeWithTag("study-log-toggle-failure-insights").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-compare-toggle-question-a-TIMEOUT").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-incident-comparison").assertExists()
        composeRule.onNodeWithText("Select one more recurring incident to compare frequency, duration and resolution status.").assertExists()
        composeRule.onNodeWithTag("study-log-compare-toggle-question-b-LOAD_ERROR").performScrollTo().performClick()
        composeRule.onNodeWithText("Incident A · TIMEOUT · 3 failures").assertExists()
        composeRule.onNodeWithText("Incident B · LOAD ERROR · 2 failures").assertExists()
        composeRule.onNodeWithText("Incident A is more frequent (3 vs 2 occurrences).").assertExists()
        composeRule.onNodeWithTag("study-log-incident-comparison-clear").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-incident-comparison").assertDoesNotExist()
        assertEquals(readStates, logs.map { it.isRead })
        assertEquals(resolvedStates, logs.map { it.isResolved })
    }

    @Test fun studyLogInvestigationNavigationOpensLatestAndMovesAcrossRelatedRecords() {
        val first = sampleStudyFailureLog("investigation-first", "question-navigation", false).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_000_000L
        )
        val middle = sampleStudyFailureLog("investigation-middle", "question-navigation", true).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_100_000L
        )
        val latest = sampleStudyFailureLog("investigation-latest", "question-navigation", false).copy(
            failureCategory = "TIMEOUT", occurredAt = 1_700_000_200_000L
        )
        val logs = listOf(first, latest, middle)
        val readStates = logs.map { it.isRead }
        val resolvedStates = logs.map { it.isResolved }

        composeRule.setContent {
            MaterialTheme { StudyLogScreen(logs, {}, {}, {}, {}) }
        }
        composeRule.onNodeWithTag("study-log-toggle-failure-insights").performScrollTo().performClick()
        composeRule.onNodeWithText("Resolved (1)").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-investigation-open-question-navigation-TIMEOUT").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("study-log-investigation-highlight-investigation-latest").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Occurrence 3 of 3 · latest").assertExists()
        composeRule.onNodeWithTag("study-log-investigation-highlight-investigation-latest").assertExists()

        composeRule.onNodeWithTag("study-log-investigation-previous").performScrollTo().performClick()
        composeRule.onNodeWithText("Occurrence 2 of 3").assertExists()
        composeRule.onNodeWithTag("study-log-investigation-highlight-investigation-middle").assertExists()

        composeRule.onNodeWithTag("study-log-investigation-previous").performScrollTo().performClick()
        composeRule.onNodeWithText("Occurrence 1 of 3").assertExists()
        composeRule.onNodeWithTag("study-log-investigation-highlight-investigation-first").assertExists()

        composeRule.onNodeWithTag("study-log-investigation-next").performScrollTo().performClick()
        composeRule.onNodeWithText("Occurrence 2 of 3").assertExists()
        composeRule.onNodeWithTag("study-log-investigation-next").performScrollTo().performClick()
        composeRule.onNodeWithText("Occurrence 3 of 3 · latest").assertExists()
        composeRule.onNodeWithTag("study-log-investigation-highlight-investigation-latest").assertExists()
        composeRule.onNodeWithTag("study-log-investigation-close").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-investigation-navigation").assertDoesNotExist()
        assertEquals(readStates, logs.map { it.isRead })
        assertEquals(resolvedStates, logs.map { it.isResolved })
    }

    @Test fun studyLogFailureTrendsCompareSevenDayPeriodsAndShowCategoryCounts() {
        val now = System.currentTimeMillis()
        val day = 24L * 60L * 60L * 1000L
        val logs = listOf(
            sampleStudyFailureLog("trend-a", "q-a", false).copy(occurredAt = now - 1_000L, failureCategory = "TIMEOUT"),
            sampleStudyFailureLog("trend-b", "q-b", false).copy(occurredAt = now - day, failureCategory = "TIMEOUT"),
            sampleStudyFailureLog("trend-c", "q-c", true).copy(occurredAt = now - 2L * day, failureCategory = "LOAD_ERROR"),
            sampleStudyFailureLog("trend-old", "q-old", false).copy(occurredAt = now - 8L * day, failureCategory = "TIMEOUT"),
            sampleStudyFailureLog("trend-older", "q-older", false).copy(occurredAt = now - 9L * day, failureCategory = "LOAD_ERROR"),
            sampleStudyFailureLog("trend-prior-only", "q-prior-only", false).copy(occurredAt = now - 10L * day, failureCategory = "DERIVATION"),
            sampleStudyFailureLog("trend-future", "q-future", false).copy(occurredAt = now + day, failureCategory = "FUTURE")
        )
        val snapshot = buildStudyFailureTrend(logs, now)
        assertEquals(3, snapshot.currentPeriodCount)
        assertEquals(3, snapshot.previousPeriodCount)
        assertEquals(listOf(0, 0, 0, 0, 1, 1, 1), snapshot.dailyCounts)
        assertFalse(snapshot.isIncreasing)
        assertTrue(snapshot.changeDescription.contains("Unchanged"))
        assertEquals(listOf("TIMEOUT" to 2, "LOAD_ERROR" to 1), snapshot.categoryCounts)
        assertEquals(
            listOf("TIMEOUT" to (2 to 1), "LOAD_ERROR" to (1 to 1), "DERIVATION" to (0 to 1)),
            snapshot.categoryComparisons.map { it.category to (it.currentCount to it.previousCount) }
        )
        assertEquals(1, snapshot.categoryComparisons.first { it.category == "TIMEOUT" }.change)

        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(logs, {}, {}, {}, {})
            }
        }
        composeRule.onNodeWithTag("study-log-toggle-failure-insights").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-trend-period-summary").assertExists()
        composeRule.onNodeWithTag("study-log-trend-direction").assertExists()
        composeRule.onNodeWithTag("study-log-trend-category-timeout").assertExists()
        composeRule.onNodeWithTag("study-log-trend-category-load-error").assertExists()
        composeRule.onNodeWithTag("study-log-trend-category-comparison-timeout").assertExists()
        composeRule.onNodeWithTag("study-log-trend-recurring-category-timeout").assertExists()
        composeRule.onNodeWithText("Trends use all log entries, independent of the filters below.").assertExists()
    }

    @Test fun studyLogCopiesAggregateSummaryWithoutQuestionContentOrIdentifiers() {
        val first = sampleStudyFailureLog("summary-a", "private-question-identifier", resolved = false).copy(
            occurredAt = 1_700_000_000_000L,
            failureCategory = "TIMEOUT",
            questionPrompt = "Private prompt must not leave the device",
            message = "Private stack detail must not be exported"
        )
        val second = sampleStudyFailureLog("summary-b", "private-question-identifier", resolved = true).copy(
            occurredAt = 1_700_000_100_000L,
            failureCategory = "TIMEOUT",
            questionPrompt = "Another private prompt",
            message = "Another private error"
        )
        val third = sampleStudyFailureLog("summary-c", "different-private-id", resolved = false).copy(
            occurredAt = 1_700_000_200_000L,
            failureCategory = "LOAD_ERROR"
        )
        val clipboard = AtomicReference<ClipboardManager>()
        composeRule.setContent {
            val manager = LocalClipboardManager.current
            SideEffect { clipboard.set(manager) }
            MaterialTheme {
                StudyLogScreen(
                    logs = listOf(first, second, third),
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithTag("study-log-copy-summary").assertExists().performScrollTo().performClick()
        val copied = clipboard.get()?.getText()?.text.orEmpty()
        assertTrue(copied.contains("StudyForge Study Log summary"))
        assertTrue(copied.contains("Entries: 3"))
        assertTrue(copied.contains("Date range:"))
        assertTrue(copied.contains("TIMEOUT: 2"))
        assertTrue(copied.contains("LOAD_ERROR: 1"))
        assertTrue(copied.contains("Recurring question groups (2+ failures): 1"))
        assertTrue(copied.contains("Recurring question/category patterns (2+ failures): 1"))
        assertTrue(copied.contains("Recurring failure categories (2+ entries): 1"))
        assertTrue(copied.contains("- TIMEOUT: 2 repeated entries"))
        assertFalse(copied.contains("private-question-identifier"))
        assertFalse(copied.contains("different-private-id"))
        assertFalse(copied.contains("Private prompt"))
        assertFalse(copied.contains("Private stack detail"))
    }

    @Test fun studyLogSortsNewestFirstByDefaultAndCanShowOldestFirst() {
        val logs = listOf(
            sampleStudyFailureLog("middle-log", "middle-question", resolved = false).copy(occurredAt = 2_000L),
            sampleStudyFailureLog("old-log", "old-question", resolved = false).copy(occurredAt = 1_000L),
            sampleStudyFailureLog("new-log", "new-question", resolved = false).copy(occurredAt = 3_000L)
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Newest first").assertExists()
        val newestIndex = composeRule.onNodeWithTag("study-log-new-question").fetchSemanticsNode().config[SemanticsProperties.TraversalIndex]
        val oldestIndexBeforeToggle = composeRule.onNodeWithTag("study-log-old-question").fetchSemanticsNode().config[SemanticsProperties.TraversalIndex]
        assertTrue(newestIndex < oldestIndexBeforeToggle)
        composeRule.onNodeWithText("Newest first").performScrollTo().performClick()
        composeRule.onNodeWithText("Oldest first").assertExists()
        val oldestIndex = composeRule.onNodeWithTag("study-log-old-question").fetchSemanticsNode().config[SemanticsProperties.TraversalIndex]
        val newestIndexAfterToggle = composeRule.onNodeWithTag("study-log-new-question").fetchSemanticsNode().config[SemanticsProperties.TraversalIndex]
        assertTrue(oldestIndex < newestIndexAfterToggle)
    }

    @Test fun studyLogSearchMatchesQuestionAndMetadataAndCombinesWithResolutionFilter() {
        val logs = listOf(
            sampleStudyFailureLog("resolved-log", "resolved-question", resolved = true),
            sampleStudyFailureLog("open-log", "open-question", resolved = false).copy(
                questionPrompt = "Calculate acceleration from velocity",
                subject = "Mathematics",
                chapter = "Kinematics",
                message = "Missing required payload"
            )
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("kinematics")
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
        composeRule.onNodeWithTag("study-log-resolved-question").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Clear search").performScrollTo().performClick()
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("acceleration")
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
        composeRule.onNodeWithTag("study-log-resolved-question").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Clear search").performScrollTo().performClick()
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("payload")
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
        composeRule.onNodeWithTag("study-log-resolved-question").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Clear search").performScrollTo().performClick()
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("open-question")
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
        composeRule.onNodeWithTag("study-log-resolved-question").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Clear search").performScrollTo().performClick()
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("derivation")
        composeRule.onNodeWithTag("study-log-resolved-question").assertExists()
        composeRule.onNodeWithContentDescription("Clear search").performScrollTo().performClick()
        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("kinematics")
        composeRule.onNodeWithText("Resolved (1)").performScrollTo().performClick()
        composeRule.onNodeWithText("No matching study logs").assertExists()
        composeRule.onNodeWithText("Try a different search or clear it to see more study log entries.").assertExists()
    }

    @Test fun studyLogSearchCanBeClearedToRestoreFilteredEntries() {
        val logs = listOf(sampleStudyFailureLog("open-log", "open-question", resolved = false))
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Search study logs").performScrollTo().performTextInput("not-present")
        composeRule.onNodeWithText("No matching study logs").assertExists()
        composeRule.onNodeWithContentDescription("Clear search").performScrollTo().performClick()
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
    }

    @Test fun studyLogShowsHelpfulEmptyStateForSelectedFilter() {
        val logs = listOf(sampleStudyFailureLog("resolved-log", "resolved-question", resolved = true))
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Open (0)").performScrollTo().performClick()
        composeRule.onNodeWithText("No unresolved failures").assertExists()
        composeRule.onNodeWithText("Choose another filter to view the other study log entries.").assertExists()
    }

    @Test fun studyLogClearResolvedCancelKeepsCleanupCallbackUntouched() {
        val cleanupCalls = AtomicInteger(0)
        val logs = listOf(
            sampleStudyFailureLog("resolved-log", "resolved-question", resolved = true),
            sampleStudyFailureLog("open-log", "open-question", resolved = false)
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = { cleanupCalls.incrementAndGet() },
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Clear resolved").performScrollTo().performClick()
        composeRule.onNodeWithText("Clear resolved study logs?", substring = true).assertExists()
        composeRule.onNodeWithText(
            "This permanently deletes 1 resolved failure entry. Unresolved entries will be kept."
        ).assertExists()
        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.onNodeWithText("Clear resolved study logs?", substring = true).assertDoesNotExist()
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
        assertEquals(0, cleanupCalls.get())
    }

    @Test fun studyLogClearResolvedConfirmationInvokesCleanupOnceAndRetainsUnresolvedEntry() {
        val cleanupCalls = AtomicInteger(0)
        val logs = listOf(
            sampleStudyFailureLog("resolved-log-a", "resolved-question-a", resolved = true),
            sampleStudyFailureLog("resolved-log-b", "resolved-question-b", resolved = true),
            sampleStudyFailureLog("open-log", "open-question", resolved = false)
        )
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = logs,
                    onMarkRead = {},
                    onMarkResolved = {},
                    onClearResolved = { cleanupCalls.incrementAndGet() },
                    onRetryQuestion = {}
                )
            }
        }

        composeRule.onNodeWithText("Clear resolved").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText("Clear resolved study logs?", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Clear resolved study logs?", substring = true).assertExists()
        val confirmationText = "This permanently deletes 2 resolved failure entries. Unresolved entries will be kept."
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithText(confirmationText, substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        // AlertDialog semantics can merge adjacent title/body text; substring matching
        // preserves the complete expected sentence while tolerating that merged node.
        composeRule.onNodeWithText(confirmationText, substring = true).assertExists()
        composeRule.onNodeWithText("Delete resolved").performClick()

        composeRule.onNodeWithText("Clear resolved study logs?").assertDoesNotExist()
        composeRule.onNodeWithTag("study-log-open-question").assertExists()
        assertEquals(1, cleanupCalls.get())
    }

    @Test fun numericalPracticeFiltersByChapterAndRegeneratesValuesAfterAnswer() {
        val motion = NumericalQuestionRow(
            "ui-numerical-motion", "Physics", "Motion", "Speed",
            "A vehicle travels {distance} m in {time} s. Calculate its average speed."
        )
        val force = NumericalQuestionRow(
            "ui-numerical-force", "Physics", "Forces", "Newton's second law",
            "A body of mass {mass} kg accelerates at {acceleration} m/s². Calculate its force."
        )
        fun verifiedTemplate(id: String, prompt: String, expression: String, variable: NumericalTemplateEngine.Variable) =
            NumericalTemplateEngine.Template(
                id = id,
                prompt = prompt,
                variables = listOf(variable),
                answerExpression = expression,
                answerUnit = if (id.contains("force")) "N" else "m/s",
                absoluteTolerance = 0.01,
                authoringStatus = "VERIFIED"
            )
        val items = listOf(
            NumericalPracticeItem(
                motion,
                verifiedTemplate(
                    "ui-motion-template", motion.prompt, "distance / time",
                    NumericalTemplateEngine.Variable("distance", 100.0, 900.0, 0, "m")
                ).copy(variables = listOf(
                    NumericalTemplateEngine.Variable("distance", 100.0, 900.0, 0, "m"),
                    NumericalTemplateEngine.Variable("time", 2.0, 30.0, 0, "s")
                ))
            ),
            NumericalPracticeItem(
                force,
                verifiedTemplate(
                    "ui-force-template", force.prompt, "mass * acceleration",
                    NumericalTemplateEngine.Variable("mass", 2.0, 90.0, 0, "kg")
                ).copy(variables = listOf(
                    NumericalTemplateEngine.Variable("mass", 2.0, 90.0, 0, "kg"),
                    NumericalTemplateEngine.Variable("acceleration", 2.0, 40.0, 0, "m/s²")
                ))
            )
        )
        composeRule.setContent {
            MaterialTheme {
                NumericalPracticeScreen(
                    loadItems = { items },
                    onOpenQuestion = {}
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithText("Equation 1 of 2").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Forces").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithText("Equation 1 of 1").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithText("A body of mass", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        val initialPrompt = composeRule.onNodeWithText("A body of mass", substring = true)
            .fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }
        composeRule.onNodeWithText("Your answer").performTextInput("0")
        composeRule.onNodeWithText("Check answer").performClick()
        composeRule.onNodeWithText("New values").assertExists().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            val prompts = composeRule.onAllNodesWithText("A body of mass", substring = true).fetchSemanticsNodes()
            prompts.isNotEmpty() &&
                prompts.first().config[SemanticsProperties.Text].joinToString("") { it.text } != initialPrompt &&
                composeRule.onAllNodesWithText("Your answer").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithText("Check answer").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Your answer").performTextInput("0")
        composeRule.onNodeWithText("Check answer").performClick()
        composeRule.onNodeWithText("Not quite. Review the correct answer and working below.").assertExists()
        composeRule.onNodeWithText("Correct answer:", substring = true).assertExists()
    }

    @Test fun numericalPracticeRendersVerifiedTemplateAndGeneratedValues() {
        val question = NumericalQuestionRow("ui-numerical", "Physics", "Motion", "Speed", "A vehicle travels {distance} in {time}. Calculate its average speed.")
        val template = NumericalTemplateEngine.Template(
            id = "ui-speed-template",
            prompt = question.prompt,
            explanation = "Speed is distance divided by time.",
            variables = listOf(
                NumericalTemplateEngine.Variable("distance", 100.0, 200.0, 0, "m"),
                NumericalTemplateEngine.Variable("time", 5.0, 20.0, 0, "s")
            ),
            answerExpression = "distance / time",
            answerUnit = "m/s",
            absoluteTolerance = 0.01,
            relativeTolerance = 0.0,
            decimalPlaces = 2,
            authoringStatus = "VERIFIED"
        )
        val item = NumericalPracticeItem(question, template)
        composeRule.setContent {
            MaterialTheme {
                Column(Modifier.fillMaxSize()) {
                    StudyScreen(
                        topics = emptyList(),
                        studySection = "Numerical Practice",
                        onStudySectionChange = {},
                        createStudyQueueIds = { _, _ -> emptyList() },
                        loadStudyQueueCards = { emptyList() },
                        newReviewedToday = 0,
                        reviewsToday = 0,
                        loadContentBlocks = { emptyList() },
                        loadQuestionParts = { emptyList() },
                        loadNumericalPracticeItems = { listOf(item) },
                        onOpenNumericalQuestion = {},
                        sessionPresets = emptyList(),
                        collections = emptyList(),
                        settings = StudySettingsEntity.DEFAULT,
                        onSaveSessionPreset = {},
                        onDeleteSessionPreset = {},
                        onSaveExamAttempt = {},
                        onReview = { _, _, _, _, _ -> }
                    )
                }
            }
        }
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithText("Equation 1 of 1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Numerical Practice").assertExists()
        composeRule.onNodeWithText("Target equation: distance / time", substring = true).assertExists()
        composeRule.onNodeWithText("Loading numerical templates…").assertDoesNotExist()
    }
    @Test fun examHistoryRendersSavedMultiSelectMatchingAndOrderingResponses() {
        val items = JSONArray()
            .put(JSONObject()
                .put("position", 1).put("questionId", "history-multi").put("questionType", "Multi-select")
                .put("prompt", "Choose every correct property").put("response", "A")
                .put("correctAnswer", "A; B").put("optionsJson", JSONArray(listOf("A", "B", "C")).toString())
                .put("responseEncoded", MultiSelectRules.encode(listOf("A")))
                .put("correctAnswerEncoded", MultiSelectRules.encode(listOf("A", "B")))
                .put("answerStatus", "INCORRECT"))
            .put(JSONObject()
                .put("position", 2).put("questionId", "history-match").put("questionType", "Matching")
                .put("prompt", "Match each term").put("response", "A → x")
                .put("correctAnswer", "A → x; B → y").put("optionsJson", "[]")
                .put("responseEncoded", MatchingOrderingRules.encodePairs(mapOf("A" to "x")))
                .put("correctAnswerEncoded", MatchingOrderingRules.encodePairs(mapOf("A" to "x", "B" to "y")))
                .put("answerStatus", "INCORRECT"))
            .put(JSONObject()
                .put("position", 3).put("questionId", "history-order").put("questionType", "Ordering")
                .put("prompt", "Arrange the stages").put("response", "C → B → A")
                .put("correctAnswer", "A → B → C").put("optionsJson", "[]")
                .put("responseEncoded", MatchingOrderingRules.encodeOrder(listOf("C", "B", "A")))
                .put("correctAnswerEncoded", MatchingOrderingRules.encodeOrder(listOf("A", "B", "C")))
                .put("answerStatus", "INCORRECT"))
        val attempt = RecentExamAttemptRow(
            id = "history-advanced-attempt", completedAt = 1_700_000_000_000L,
            durationSeconds = 90, questionCount = 3, answeredCount = 3, markedCount = 0,
            earnedPoints = 1.0, possiblePoints = 3.0, scorePercent = 33.3, label = "Timed exam"
        )
        val loadedId = AtomicReference<String?>(null)
        composeRule.setContent {
            MaterialTheme {
                ProgressScreen(
                    coreStats = ProgressCoreStats(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                    typeAccuracy = emptyList(), weakTopics = emptyList(), weakSubjects = emptyList(),
                    weakChapters = emptyList(), mistakes = emptyList(), recentReviews = emptyList(),
                    dailyReviews = emptyList(), examStats = ProgressExamStats(1, 33.3, 33.3, 33.3, null, 1, 0, 0, 0),
                    examResponseStats = ProgressExamResponseStats(3, 0), recentExamAttempts = listOf(attempt),
                    onLoadExamAttemptItems = { id -> loadedId.set(id); items.toString() }
                )
            }
        }
        composeRule.onNodeWithContentDescription("Exam attempt 1, 33 percent").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) { loadedId.get() == attempt.id }
        assertEquals(attempt.id, loadedId.get())
        // Exam history is well below the preceding Progress cards in a scroll container.
        // Bring the saved Ordering response into the viewport before asserting it.
        composeRule.onNodeWithText("Expected sequence: A → B → C").performScrollTo().assertExists()
        composeRule.onNodeWithText("Expected: A; B").assertExists()
        composeRule.onNodeWithText("B → Not matched (expected: y)").assertExists()
        composeRule.onNodeWithText("Your sequence: C → B → A").assertExists()
        composeRule.onNodeWithText("Expected sequence: A → B → C").assertExists()
    }

    @Test fun examHistoryRendersSavedImageOcclusionAndMultipartPartOutcomes() {
        val regions = ImageOcclusionRules.encodeRegions(listOf(
            ImageOcclusionRules.Region("R1", 10.0, 10.0, 20.0, 20.0, "Nucleus")
        ))
        val items = JSONArray()
            .put(JSONObject()
                .put("position", 1).put("questionId", "history-occlusion").put("questionType", "Image Occlusion")
                .put("prompt", "Label the cell diagram").put("response", "R1: Wrong label")
                .put("correctAnswer", "R1: Nucleus").put("optionsJson", regions)
                .put("responseEncoded", ImageOcclusionRules.encodeResponse(mapOf("R1" to "Wrong label")))
                .put("correctAnswerEncoded", ImageOcclusionRules.encodeResponse(mapOf("R1" to "Nucleus")))
                .put("answerStatus", "INCORRECT"))
            .put(JSONObject()
                .put("position", 2).put("questionId", "history-multipart").put("questionType", "Multipart")
                .put("prompt", "Solve both parts").put("response", "15 m/s; km/h")
                .put("correctAnswer", "15 m/s; m/s").put("answerStatus", "INCORRECT")
                .put("parts", JSONArray().put(JSONObject()
                    .put("prompt", "Part A: Calculate speed")
                    .put("response", "15 m/s").put("correctAnswer", "15 m/s")
                    .put("status", "CORRECT").put("awardedPoints", 2.0).put("possiblePoints", 2.0))
                    .put(JSONObject()
                        .put("prompt", "Part B: Give the SI unit")
                        .put("response", "km/h").put("correctAnswer", "m/s")
                        .put("status", "INCORRECT").put("awardedPoints", 0.0).put("possiblePoints", 1.0))))
        val attempt = RecentExamAttemptRow(
            id = "history-occlusion-multipart-attempt", completedAt = 1_700_000_000_000L,
            durationSeconds = 120, questionCount = 2, answeredCount = 2, markedCount = 0,
            earnedPoints = 2.0, possiblePoints = 5.0, scorePercent = 40.0, label = "Mixed-format exam"
        )
        val loadedId = AtomicReference<String?>(null)
        composeRule.setContent {
            MaterialTheme {
                ProgressScreen(
                    coreStats = ProgressCoreStats(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
                    typeAccuracy = emptyList(), weakTopics = emptyList(), weakSubjects = emptyList(),
                    weakChapters = emptyList(), mistakes = emptyList(), recentReviews = emptyList(),
                    dailyReviews = emptyList(), examStats = ProgressExamStats(1, 40.0, 40.0, 40.0, null, 1, 0, 0, 0),
                    examResponseStats = ProgressExamResponseStats(2, 0), recentExamAttempts = listOf(attempt),
                    onLoadExamAttemptItems = { id -> loadedId.set(id); items.toString() }
                )
            }
        }
        composeRule.onNodeWithContentDescription("Exam attempt 1, 40 percent").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) { loadedId.get() == attempt.id }
        composeRule.onNodeWithText("Correct label: Nucleus").performScrollTo().assertExists()
        composeRule.onNodeWithText("Your label: Wrong label").assertExists()
        composeRule.onNodeWithText("Part A: Calculate speed: CORRECT — 2.00/2.00 pts", substring = true).assertExists()
        composeRule.onNodeWithText("Your answer: km/h • Expected: m/s").assertExists()
    }

    @Test fun imageOcclusionWorkspaceListsCardsAndRoutesCreateAndEditActions() {
        val opened = AtomicReference<String?>(null)
        var createRequested = false
        var practiceRequested = false
        val question = QuestionEntity(
            id = "workspace-io-1", prompt = "Label the cell diagram",
            answer = ImageOcclusionRules.encodeResponse(mapOf(
                "R1" to "Nucleus", "R2" to "Mitochondrion"
            )),
            subject = "Biology", chapter = "Cell structure", topic = "Organelles",
            type = "Image Occlusion",
            optionsJson = ImageOcclusionRules.encodeRegions(listOf(
                ImageOcclusionRules.Region("R1", 10.0, 10.0, 20.0, 20.0, "Nucleus"),
                ImageOcclusionRules.Region("R2", 40.0, 10.0, 20.0, 20.0, "Mitochondrion")
            )), status = "Active"
        )
        composeRule.setContent {
            MaterialTheme {
                ImageOcclusionWorkspaceScreen(
                    loadQuestions = { listOf(question) },
                    loadImageBlocks = { emptyList() },
                    onOpenQuestion = { opened.set(it) },
                    onCreateQuestion = { createRequested = true },
                    onStartPractice = { practiceRequested = true }
                )
            }
        }
        composeRule.onNodeWithText("Image Occlusion").assertExists()
        composeRule.onNodeWithText("2 occlusion region(s) • Active").assertExists()
        composeRule.onNodeWithText("Label the cell diagram").performScrollTo().performClick()
        assertEquals(question.id, opened.get())
        composeRule.onNodeWithText("Create Image Occlusion card").performScrollTo().performClick()
        assertTrue(createRequested)
        composeRule.onNodeWithText("Start Image Occlusion practice").performScrollTo().performClick()
        assertTrue(practiceRequested)
    }

    @Test fun studyLogRetryUsesSavedQuestionIdentityAndPreservesFailureContext() {
        val log = sampleStudyFailureLog("retry-context-log", "retry-context-question", resolved = false).copy(
            questionPrompt = "Original prompt retained in the incident",
            message = "Original required-content failure message"
        )
        val retriedQuestionIds = mutableListOf<String>()
        val markedReadIds = mutableListOf<String>()
        composeRule.setContent {
            MaterialTheme {
                StudyLogScreen(
                    logs = listOf(log),
                    onMarkRead = { markedReadIds += it },
                    onMarkResolved = {},
                    onClearResolved = {},
                    onRetryQuestion = { retriedQuestionIds += it }
                )
            }
        }
        composeRule.onNodeWithText("Original prompt retained in the incident").assertExists()
        composeRule.onNodeWithText("Original required-content failure message").assertExists()
        composeRule.onNodeWithText("Retry").performScrollTo().performClick()
        assertEquals(listOf(log.questionId), retriedQuestionIds)
        assertTrue("Retry must preserve the current read state", markedReadIds.isEmpty())
    }

}
