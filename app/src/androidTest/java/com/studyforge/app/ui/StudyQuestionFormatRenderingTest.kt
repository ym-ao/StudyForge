package com.studyforge.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.studyforge.app.data.ClozeRules
import com.studyforge.app.data.DerivationRules
import com.studyforge.app.data.ImageOcclusionRules
import com.studyforge.app.data.MatchingOrderingRules
import com.studyforge.app.data.MultiSelectRules
import com.studyforge.app.data.NumericalTemplateEngine
import com.studyforge.app.data.QuestionContentBlockEntity
import com.studyforge.app.data.QuestionEntity
import com.studyforge.app.data.QuestionPartEntity
import com.studyforge.app.data.StudyQueueQuery
import com.studyforge.app.data.StudySettingsEntity
import org.json.JSONArray
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/** Real Compose rendering smoke tests for every registered study format and Numerical Practice. */
@RunWith(AndroidJUnit4::class)
class StudyQuestionFormatRenderingTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun renderReviewQuestion(
        question: QuestionEntity,
        expectedText: String,
        blocks: List<QuestionContentBlockEntity> = emptyList(),
        parts: List<QuestionPartEntity> = emptyList(),
        contentLoader: suspend (List<String>) -> List<QuestionContentBlockEntity> = { ids -> blocks.filter { it.questionId in ids } },
        partsLoader: suspend (List<String>) -> List<QuestionPartEntity> = { ids -> parts.filter { it.questionId in ids } },
        expectedTextTimeoutMillis: Long = 10_000L
    ) {
        composeRule.setContent {
            MaterialTheme {
                StudyScreen(
                    topics = emptyList(),
                    studySection = "Review",
                    onStudySectionChange = {},
                    createStudyQueueIds = { query: StudyQueueQuery, _ ->
                        if (query.mode == "DueNew") listOf(question.id) else emptyList()
                    },
                    loadStudyQueueCards = { ids -> listOf(question).filter { it.id in ids } },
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
                    onReview = { _, _, _, _, _ -> }
                )
            }
        }
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-ready").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("study-question-ready").assertExists()
        composeRule.onNodeWithTag("study-question-type").assertTextEquals(question.type.uppercase())
        composeRule.onNodeWithTag("study-question-loading").assertDoesNotExist()
        composeRule.waitUntil(timeoutMillis = expectedTextTimeoutMillis) {
            composeRule.onAllNodesWithText(expectedText, substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(expectedText, substring = true).assertExists()
    }

    @Test fun flashcardRendersAnswerRevealInsteadOfLoadingForever() {
        renderReviewQuestion(QuestionEntity("ui-flashcard", "Define speed.", "Distance divided by time.", type = "Flashcard"), "Show answer")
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

    @Test fun failedMultipartPartsCanBeRetriedWithoutHidingParentPrompt() {
        val question = QuestionEntity(
            "ui-retry-multipart",
            "A vehicle travels 100 m. Calculate speed and state its SI unit.",
            "",
            type = "Multipart"
        )
        val attempts = AtomicInteger(0)
        val retryStarted = AtomicBoolean(false)
        val allowSuccessfulRetry = AtomicBoolean(false)
        val retryGate = CompletableDeferred<Unit>()
        val parts = listOf(
            QuestionPartEntity(
                "ui-retry-multipart-part-a",
                question.id,
                0,
                "Part A: Calculate the average speed.",
                "10 m/s"
            ),
            QuestionPartEntity(
                "ui-retry-multipart-part-b",
                question.id,
                1,
                "Part B: State the SI unit of speed.",
                "m/s"
            )
        )

        renderReviewQuestion(
            question,
            question.prompt,
            partsLoader = { ids ->
                attempts.incrementAndGet()
                if (!allowSuccessfulRetry.get()) error("temporary multipart parts read failure")
                retryStarted.set(true)
                retryGate.await()
                parts.filter { it.questionId in ids }
            }
        )

        composeRule.waitUntil(timeoutMillis = 12_000L) { attempts.get() >= 1 }
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-content-retry").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("study-question-ready").assertExists()
        composeRule.onNodeWithText(question.prompt).assertExists()
        composeRule.onNodeWithTag("study-question-content-error").assertExists()
        check(composeRule.onAllNodesWithText("Part A: Calculate the average speed.").fetchSemanticsNodes().isEmpty()) {
            "Multipart child prompts must not appear before the failed parts query is retried."
        }

        allowSuccessfulRetry.set(true)
        composeRule.onNodeWithTag("study-question-content-retry").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            attempts.get() >= 2 && retryStarted.get() &&
                composeRule.onAllNodesWithTag("study-multipart-parts-loading").fetchSemanticsNodes().isNotEmpty()
        }
        // Retrying child rows must not replace or hide the already-rendered parent question.
        composeRule.onNodeWithTag("study-question-ready").assertExists()
        composeRule.onNodeWithText(question.prompt).assertExists()
        retryGate.complete(Unit)
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-content-retry").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("Part A: Calculate the average speed.").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Part B: State the SI unit of speed.").assertExists()
    }

    @Test fun failedRequiredDerivationContentCanBeRetried() {
        val question = QuestionEntity(
            "ui-retry-derivation",
            "Derive acceleration from Newton's second law.",
            "a = F/m",
            type = "Derivation"
        )
        val attempts = AtomicInteger(0)
        val retryStarted = AtomicBoolean(false)
        val retryGate = CompletableDeferred<Unit>()
        // Keep every automatic/restarted load failing until the test explicitly taps Retry.
        // A fail-once loader is nondeterministic because Compose may legitimately restart
        // the hydration effect; a second automatic read would otherwise hide the error UI.
        val allowSuccessfulRetry = AtomicBoolean(false)
        val derivation = QuestionContentBlockEntity(
            "ui-retry-derivation-block",
            question.id,
            0,
            "DERIVATION",
            DerivationRules.serialize(
                listOf(DerivationRules.Step("Rearrange Newton's second law", "a = F/m", "Divide both sides by mass."))
            )
        )
        renderReviewQuestion(
            question,
            question.prompt,
            contentLoader = { ids ->
                attempts.incrementAndGet()
                if (!allowSuccessfulRetry.get()) error("temporary derivation content read failure")
                retryStarted.set(true)
                retryGate.await()
                listOf(derivation).filter { it.questionId in ids }
            }
        )
        // The base prompt must remain usable while the required payload has failed.
        // Keep the loader failing until the explicit Retry interaction so a restarted
        // hydration effect cannot accidentally turn this into an automatic recovery test.
        composeRule.waitUntil(timeoutMillis = 12_000L) { attempts.get() >= 1 }
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-content-retry").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("study-question-content-error").assertExists()
        composeRule.onNodeWithTag("study-question-ready").assertExists()
        composeRule.onNodeWithText(question.prompt).assertExists()
        check(composeRule.onAllNodesWithText("Rearrange Newton's second law").fetchSemanticsNodes().isEmpty()) {
            "Derivation steps must not appear before the user retries the failed required payload."
        }
        allowSuccessfulRetry.set(true)
        composeRule.onNodeWithTag("study-question-content-retry").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            attempts.get() >= 2 && retryStarted.get() &&
                composeRule.onAllNodesWithTag("study-rich-content-loading").fetchSemanticsNodes().isNotEmpty()
        }
        // The same question card remains visible while only its Derivation details retry.
        composeRule.onNodeWithTag("study-question-ready").assertExists()
        composeRule.onNodeWithText(question.prompt).assertExists()
        retryGate.complete(Unit)
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-content-retry").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithText("Derivation practice", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Rearrange Newton's second law").assertExists()
        composeRule.onNodeWithText("Derive acceleration from Newton's second law.").assertExists()
    }


    @Test fun missingRequiredDerivationPayloadShowsRecoveryInsteadOfBlankContent() {
        val question = QuestionEntity(
            "ui-missing-derivation",
            "Derive the equation for momentum.",
            "p = mv",
            type = "Derivation"
        )
        renderReviewQuestion(question, question.prompt, contentLoader = { emptyList() })
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("study-question-content-retry").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("study-question-ready").assertExists()
        composeRule.onNodeWithText(question.prompt).assertExists()
        composeRule.onNodeWithTag("study-question-content-error").assertExists()
        composeRule.onNodeWithTag("study-question-content-retry").assertExists()
    }

    @Test fun slowMultipartPartsDoNotBlockParentQuestionPrompt() {
        renderReviewQuestion(
            QuestionEntity("ui-slow-parts", "A vehicle travels 100 m. Calculate speed.", "", type = "Multipart"),
            "Loading multipart parts…",
            partsLoader = { awaitCancellation() }
        )
        composeRule.onNodeWithText("A vehicle travels 100 m. Calculate speed.").assertExists()
        composeRule.onNodeWithTag("study-question-ready").assertExists()
    }

    @Test fun failedOptionalContentLoadDoesNotBlockBaseQuestion() {
        renderReviewQuestion(
            QuestionEntity("ui-optional-content-failure", "Define momentum.", "Mass multiplied by velocity.", type = "Flashcard"),
            "Show answer",
            contentLoader = { error("temporary optional content read failure") }
        )
        // A Flashcard does not depend on rich-content blocks. Optional I/O failure
        // must not expose a blocking retry state or prevent answering the card.
        check(composeRule.onAllNodesWithTag("study-question-content-retry").fetchSemanticsNodes().isEmpty()) {
            "Optional rich-content failures must not expose a blocking retry action."
        }
        composeRule.onNodeWithText("Show answer").assertExists()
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

    @Test fun multiSelectRendersMultiAnswerControls() {
        renderReviewQuestion(QuestionEntity("ui-multi", "Select prime numbers.", MultiSelectRules.encode(listOf("2", "3")), type = "Multi-select", optionsJson = JSONArray(listOf("2", "3", "4", "6")).toString()), "Select all correct answers")
    }

    @Test fun clozeRendersMaskedDeletion() {
        val prompt = "The SI unit of force is {{c1::newton}}."
        renderReviewQuestion(QuestionEntity("ui-cloze", prompt, "newton", type = "Cloze"), ClozeRules.mask(prompt))
    }

    @Test fun matchingRendersPairSelectors() {
        val pairs = MatchingOrderingRules.encodePairs(linkedMapOf("Mass" to "kilogram (kg)", "Time" to "second (s)"))
        renderReviewQuestion(QuestionEntity("ui-matching", "Match each quantity to its SI unit.", pairs, type = "Matching", optionsJson = JSONArray(listOf("Mass", "Time")).toString()), "Match each item with its corresponding pair")
    }

    @Test fun orderingRendersMoveControls() {
        val answer = MatchingOrderingRules.encodeOrder(listOf("First", "Second", "Third"))
        renderReviewQuestion(QuestionEntity("ui-ordering", "Arrange the stages in order.", answer, type = "Ordering", optionsJson = JSONArray(listOf("First", "Second", "Third")).toString()), "Arrange the items in the correct order")
    }

    @Test fun multipartLoadsAndRendersSubquestions() {
        val question = QuestionEntity("ui-multipart", "A cyclist travels 150 m in 10 s. Answer both parts.", "", type = "Multipart")
        val parts = listOf(
            QuestionPartEntity("ui-part-a", question.id, 0, "Part A: Calculate average speed.", "15 m/s", points = 2.0),
            QuestionPartEntity("ui-part-b", question.id, 1, "Part B: State the SI unit of speed.", "m/s", points = 1.0)
        )
        renderReviewQuestion(question, "Part A: Calculate average speed", parts = parts)
    }

    @Test fun derivationRendersInteractiveSteps() {
        val question = QuestionEntity("ui-derivation", "Derive acceleration from Newton's second law.", "a = F/m", type = "Derivation")
        val source = DerivationRules.serialize(listOf(DerivationRules.Step("Rearrange Newton's second law", "a = F/m", "Divide both sides by mass.")))
        val block = QuestionContentBlockEntity("ui-derivation-block", question.id, 0, "DERIVATION", source)
        renderReviewQuestion(question, "Derivation practice", blocks = listOf(block))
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

    @Test fun numericalPracticeRendersVerifiedTemplateAndGeneratedValues() {
        val question = QuestionEntity("ui-numerical", "A vehicle travels {distance} in {time}. Calculate its average speed.", "15 m/s", type = "Numerical", subject = "Physics", chapter = "Motion")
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
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithText("Equation 1 of 1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Numerical Practice").assertExists()
        composeRule.onNodeWithText("Target equation: distance / time", substring = true).assertExists()
        composeRule.onNodeWithText("Loading numerical templates…").assertDoesNotExist()
    }
}
