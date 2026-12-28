package com.studyforge.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.material3.RadioButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.role
import com.studyforge.app.data.QuestionEntity
import com.studyforge.app.data.NumericalQuestionRow
import com.studyforge.app.data.QuestionFormatRegistry
import com.studyforge.app.data.ProgressCoreStats
import com.studyforge.app.data.RecentExamAttemptRow
import com.studyforge.app.data.CollectionEntity
import com.studyforge.app.data.QuestionPartEntity
import com.studyforge.app.data.MultipartExamRules
import com.studyforge.app.data.QuestionContentBlockEntity
import com.studyforge.app.data.StudySessionPresetEntity
import com.studyforge.app.data.StudySessionRules
import com.studyforge.app.data.StudySessionPresetRules
import com.studyforge.app.data.StudyQueueQuery
import com.studyforge.app.data.DerivationRules
import com.studyforge.app.data.ProgressAccuracyRow
import com.studyforge.app.data.ProgressCountRow
import com.studyforge.app.data.ProgressRecentReviewRow
import com.studyforge.app.data.ProgressDailyReviewRow
import com.studyforge.app.data.ProgressExamStats
import com.studyforge.app.data.ProgressExamResponseStats
import com.studyforge.app.data.ReviewScheduler
import com.studyforge.app.data.StudySettingsEntity
import com.studyforge.app.data.ExamAttemptEntity
import com.studyforge.app.data.ExamAttemptRules
import com.studyforge.app.data.ExamQuestionEvaluationRules
import com.studyforge.app.data.ExamAttemptHistoryRules
import com.studyforge.app.data.ClozeRules
import com.studyforge.app.data.AdvancedQuestionResponseRules
import com.studyforge.app.data.MultiSelectRules
import com.studyforge.app.data.MatchingOrderingRules
import com.studyforge.app.data.ImageOcclusionRules
import com.studyforge.app.data.ExamResponseStatusRules
import com.studyforge.app.data.QuestionAuthoringRules
import com.studyforge.app.data.NumericalTemplateCodec
import com.studyforge.app.data.NumericalTemplateEngine
import com.studyforge.app.data.NumericalTemplateAttemptRules
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import org.json.JSONArray

import org.json.JSONObject
import java.text.DateFormat
import java.util.Date
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Resolve legacy casing/whitespace variants for UI routing without rewriting stored question types. */
private fun canonicalQuestionType(question: QuestionEntity): String =
    QuestionFormatRegistry.canonicalType(question.type) ?: question.type.trim()

private val mistakeCategories = listOf(
    "Concept gap", "Wrong formula", "Calculation / algebra", "Unit conversion",
    "Sign / direction", "Misread question", "Forgot fact", "Guess / uncertainty"
)

data class NumericalPracticeItem(
    val question: NumericalQuestionRow,
    val template: NumericalTemplateEngine.Template
)

@Composable
fun StudyScreen(
    topics: List<String>,
    studySection: String,
    onStudySectionChange: (String) -> Unit,
    createStudyQueueIds: suspend (StudyQueueQuery, Long) -> List<String>,
    loadStudyQueueCards: suspend (List<String>) -> List<QuestionEntity>,
    newReviewedToday: Int,
    reviewsToday: Int,
    loadContentBlocks: suspend (List<String>) -> List<QuestionContentBlockEntity>,
    loadQuestionParts: suspend (List<String>) -> List<QuestionPartEntity>,
    loadNumericalPracticeItems: suspend () -> List<NumericalPracticeItem>,
    onOpenNumericalQuestion: (String) -> Unit,
    sessionPresets: List<StudySessionPresetEntity>,
    collections: List<CollectionEntity>,
    settings: StudySettingsEntity,
    onSaveSessionPreset: (StudySessionPresetEntity) -> Unit,
    onDeleteSessionPreset: (StudySessionPresetEntity) -> Unit,
    onSaveExamAttempt: (ExamAttemptEntity) -> Unit,
    onReview: (QuestionEntity, String, Boolean?, String?, String) -> Unit,
    onStudyFailure: suspend (com.studyforge.app.data.StudyFailureLogEntity) -> Unit = {},
    retryQuestionId: String? = null,
    onRetryQuestionConsumed: () -> Unit = {},
    questionTypeFilter: String = "All",
    onExitQuestionTypeFilter: () -> Unit = {}
) {
    var mode by rememberSaveable(questionTypeFilter) { mutableStateOf(if (questionTypeFilter == "All") "Due" else "Practice") }
    val reviewScrollState = rememberScrollState()
    var studyOverflowExpanded by remember { mutableStateOf(false) }
    var sessionsMenuExpanded by remember { mutableStateOf(false) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var dueCompletedCount by rememberSaveable { mutableIntStateOf(0) }
    var revealed by rememberSaveable { mutableStateOf(false) }
    var selectedAnswer by rememberSaveable { mutableStateOf<String?>(null) }
    var checked by rememberSaveable { mutableStateOf(false) }
    var mistakeCategory by rememberSaveable { mutableStateOf("") }
    var stepByStepStage by rememberSaveable { mutableIntStateOf(0) }
    var selectedTopic by rememberSaveable(questionTypeFilter) { mutableStateOf("") }
    var activeSessionPresetId by rememberSaveable(questionTypeFilter) { mutableStateOf<String?>(null) }
    var editingSessionPresetId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSaveSessionDialog by remember { mutableStateOf(false) }
    var newSessionName by remember { mutableStateOf("") }
    var newSessionLimit by remember { mutableStateOf("20") }
    var newSessionSubject by remember { mutableStateOf("") }
    var newSessionChapter by remember { mutableStateOf("") }
    var newSessionTag by remember { mutableStateOf("") }
    var newSessionDifficulty by remember { mutableStateOf("All") }
    var newSessionExam by remember { mutableStateOf("") }
    var newSessionType by remember { mutableStateOf("All") }
    var newSessionStatus by remember { mutableStateOf("All") }
    var newSessionPerformance by remember { mutableStateOf("All") }
    var newSessionCollectionId by remember { mutableStateOf("") }
    var collectionMenuExpanded by remember { mutableStateOf(false) }
    var sessionPresetPendingDelete by remember { mutableStateOf<StudySessionPresetEntity?>(null) }
    val sessionPresetNameConflict = StudySessionPresetRules.hasNameConflict(sessionPresets, newSessionName, editingSessionPresetId)

    val activeSessionPreset = sessionPresets.firstOrNull { it.id == activeSessionPresetId }
    val now = System.currentTimeMillis()
    val remainingNew = (settings.newCardsPerDay - newReviewedToday).coerceAtLeast(0)
    val remainingReviews = (settings.reviewCardsPerDay - reviewsToday).coerceAtLeast(0)
    var activeQuestions by remember { mutableStateOf<List<QuestionEntity>>(emptyList()) }
    // Keep the visible and next question's heavy rich-content rows hydrated. This avoids
    // an empty-card flash and database round-trip on every Next tap.
    val questionContentCache = remember { mutableStateMapOf<String, List<QuestionContentBlockEntity>>() }
    val questionPartsCache = remember { mutableStateMapOf<String, List<QuestionPartEntity>>() }
    val questionPartsErrors = remember { mutableStateMapOf<String, String>() }
    val questionContentErrors = remember { mutableStateMapOf<String, String>() }
    var contentRetryToken by remember { mutableIntStateOf(0) }
    var activeQueueIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var activeQueueFingerprint by rememberSaveable { mutableStateOf("") }
    // Empty is a valid session snapshot. Persist readiness separately so an empty queue
    // survives saved-state recreation instead of being mistaken for "not loaded yet".
    var activeQueueSnapshotReady by rememberSaveable { mutableStateOf(false) }
    var queueLoading by remember { mutableStateOf(true) }
    var queueError by remember { mutableStateOf<String?>(null) }
    var queueRefreshToken by remember { mutableIntStateOf(0) }
    var retryLoadToken by remember { mutableIntStateOf(0) }
    var isLogRetrySession by rememberSaveable { mutableStateOf(false) }
    val activeQueueLimit = activeSessionPreset?.questionLimit?.coerceIn(1, 500) ?: 500
    val activeNewQuota = if (mode == "Due") remainingNew else -1
    val activeReviewQuota = if (mode == "Due") remainingReviews else -1
    val activeReviewOrder = if (mode == "Due") settings.reviewOrder else "Oldest"
    val activeExamRandomize = mode == "Exam" && settings.examRandomize
    val queueFingerprint = listOf(
        mode, selectedTopic, questionTypeFilter, activeSessionPreset?.toString().orEmpty(), activeQueueLimit,
        activeNewQuota, activeReviewQuota, activeReviewOrder, activeExamRandomize
    ).joinToString("|")

    LaunchedEffect(studySection, mode, selectedTopic, activeSessionPreset, activeNewQuota, activeReviewQuota, activeReviewOrder, activeExamRandomize, queueRefreshToken, retryQuestionId, isLogRetrySession) {
        if (retryQuestionId != null || isLogRetrySession) return@LaunchedEffect
        if (studySection == "Numerical Practice") {
            queueLoading = false
            queueError = null
            activeQuestions = emptyList()
            return@LaunchedEffect
        }
        queueLoading = true
        queueError = null
        try {
            val queueResult = com.studyforge.app.data.BoundedLoad.run(
                timeoutMillis = 15_000L,
                timeoutMessage = "Loading the study queue took too long. Check storage and try again."
            ) {
                fun queryFor(queueMode: String, limit: Int) = StudyQueueQuery(
                    mode = queueMode,
                    topic = if (queueMode == "Topic") selectedTopic else "",
                    subject = activeSessionPreset?.subject.orEmpty(),
                    chapter = activeSessionPreset?.chapter.orEmpty(),
                    presetTopic = activeSessionPreset?.topic.orEmpty(),
                    tag = activeSessionPreset?.tag.orEmpty(),
                    difficulty = activeSessionPreset?.difficulty ?: "All",
                    exam = activeSessionPreset?.exam.orEmpty(),
                    questionType = if (questionTypeFilter != "All") questionTypeFilter else activeSessionPreset?.questionType ?: "All",
                    status = activeSessionPreset?.status ?: "All",
                    collectionId = activeSessionPreset?.collectionId.orEmpty(),
                    performance = activeSessionPreset?.performance ?: "All",
                    reviewOrder = activeReviewOrder,
                    randomize = activeExamRandomize,
                    limit = limit.coerceIn(1, 500)
                )
                val ids = if (activeQueueSnapshotReady && activeQueueFingerprint == queueFingerprint) {
                    activeQueueIds
                } else if (mode == "Due") {
                    val newIds = if (remainingNew > 0) createStudyQueueIds(queryFor("DueNew", remainingNew.coerceAtMost(activeQueueLimit)), now) else emptyList()
                    val reviewIds = if (remainingReviews > 0) createStudyQueueIds(queryFor("DueReview", remainingReviews.coerceAtMost(activeQueueLimit)), now) else emptyList()
                    (newIds + reviewIds).take(activeQueueLimit)
                } else {
                    val queryMode = when (mode) {
                        "Practice", "Step-by-step" -> "All"
                        else -> mode
                    }
                    createStudyQueueIds(queryFor(queryMode, activeQueueLimit), now)
                }
                activeQueueIds = ids
                activeQueueFingerprint = queueFingerprint
                activeQueueSnapshotReady = true
                val loadedCards = loadStudyQueueCards(ids)
                // Normalize legacy casing once, at the queue boundary, so every renderer,
                // grader and payload loader sees the same canonical format name.
                loadedCards.mapNotNull { question ->
                    val format = QuestionFormatRegistry.resolve(canonicalQuestionType(question)) ?: return@mapNotNull null
                    val allowed = if (mode == "Exam") format.examSupported
                    else format.destination == QuestionFormatRegistry.Destination.STANDARD_REVIEW
                    if (allowed) question.copy(type = format.type) else null
                }
            }
            when (queueResult) {
                is com.studyforge.app.data.BoundedLoad.Result.Success -> {
                    val hydratedCards = queueResult.value
                    activeQuestions = hydratedCards
                    if (hydratedCards.size != activeQueueIds.size) activeQueueIds = hydratedCards.map { it.id }
                }
                is com.studyforge.app.data.BoundedLoad.Result.Failure -> {
                    queueError = queueResult.message
                    activeQuestions = emptyList()
                }
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            queueError = error.message ?: "Unable to load the study queue"
            activeQuestions = emptyList()
        } finally {
            queueLoading = false
        }
    }

    LaunchedEffect(retryQuestionId, retryLoadToken) {
        val requestedId = retryQuestionId ?: return@LaunchedEffect
        queueLoading = true
        queueError = null
        val retryResult = com.studyforge.app.data.BoundedLoad.run(
            timeoutMillis = 3_000L,
            timeoutMessage = "Retry question exceeded the 3-second loading limit."
        ) { loadStudyQueueCards(listOf(requestedId)) }
        when (retryResult) {
            is com.studyforge.app.data.BoundedLoad.Result.Success -> {
                val question = retryResult.value.firstOrNull()
                if (question != null) {
                    isLogRetrySession = true
                    // Match the normal queue boundary: legacy type casing/whitespace is
                    // normalized for runtime routing only, never written back to Room.
                    val routedQuestion = question.copy(type = canonicalQuestionType(question))
                    activeQuestions = listOf(routedQuestion)
                    activeQueueIds = listOf(routedQuestion.id)
                    activeQueueFingerprint = queueFingerprint
                    activeQueueSnapshotReady = true
                    questionContentCache.remove(question.id); questionContentErrors.remove(question.id)
                    questionPartsCache.remove(question.id); questionPartsErrors.remove(question.id)
                    contentRetryToken++
                    index = 0
                    revealed = false; checked = false; selectedAnswer = null; mistakeCategory = ""; stepByStepStage = 0
                    queueError = null
                    onRetryQuestionConsumed()
                } else {
                    queueError = "This question could not be found in the Library. Retry after checking that it still exists."
                }
            }
            is com.studyforge.app.data.BoundedLoad.Result.Failure -> {
                // Keep the requested ID so the user can retry this exact question again.
                queueError = retryResult.message
            }
        }
        queueLoading = false
    }

    var hydratedPayloadGeneration by remember { mutableStateOf<Triple<String, Int, List<Pair<String, Long>>>?>(null) }
    val payloadGeneration = Triple(queueFingerprint, queueRefreshToken, activeQuestions.map { it.id to it.updatedAt })

    LaunchedEffect(activeQuestions, index, studySection, mode, queueFingerprint, queueRefreshToken, contentRetryToken) {
        if (studySection != "Review" || mode == "Exam" || activeQuestions.isEmpty()) return@LaunchedEffect
        // Cache invalidation and hydration live in this same effect. Previously a sibling
        // effect could clear the cache after this effect had decided there was nothing to load,
        // leaving the visible card in a permanent loading state when a refreshed queue reused IDs.
        if (hydratedPayloadGeneration != payloadGeneration) {
            questionContentCache.clear()
            questionPartsCache.clear()
            questionPartsErrors.clear()
            questionContentErrors.clear()
            hydratedPayloadGeneration = payloadGeneration
        }

        val start = index.coerceIn(0, activeQuestions.lastIndex)
        val preload = activeQuestions.drop(start).take(2)
        val keepIds = preload.mapTo(mutableSetOf()) { it.id }
        questionContentCache.keys.toList().filterNot { it in keepIds }.forEach { questionContentCache.remove(it) }
        questionPartsCache.keys.toList().filterNot { it in keepIds }.forEach { questionPartsCache.remove(it) }
        questionPartsErrors.keys.toList().filterNot { it in keepIds }.forEach { questionPartsErrors.remove(it) }
        questionContentErrors.keys.toList().filterNot { it in keepIds }.forEach { questionContentErrors.remove(it) }

        val missingContentIds = preload.filterNot { questionContentCache.containsKey(it.id) }.map { it.id }
        val multipartIds = preload.filter { canonicalQuestionType(it) == "Multipart" }.map { it.id }
        val missingPartIds = multipartIds.filterNot { questionPartsCache.containsKey(it) }

        // Fetch both payload tables in at most two bounded Room queries. Each query runs
        // concurrently; this avoids serial per-card round trips and the prior queue/cache race.
        supervisorScope {
            val contentLoadStartedAt = android.os.SystemClock.elapsedRealtime()
            val blocksTask = if (missingContentIds.isNotEmpty()) async {
                com.studyforge.app.data.BoundedLoad.run(
                    timeoutMillis = 3_000L,
                    timeoutMessage = "Question content exceeded the 3-second loading limit."
                ) {
                    loadContentBlocks(missingContentIds)
                        .filter { it.questionId in missingContentIds }
                        .sortedWith(compareBy<QuestionContentBlockEntity>({ it.questionId }, { it.position }))
                }
            } else null
            val partsLoadStartedAt = android.os.SystemClock.elapsedRealtime()
            val partsTask = if (missingPartIds.isNotEmpty()) async {
                com.studyforge.app.data.BoundedLoad.run(
                    timeoutMillis = 3_000L,
                    timeoutMessage = "Multipart parts exceeded the 3-second loading limit."
                ) {
                    loadQuestionParts(missingPartIds)
                        .filter { it.questionId in missingPartIds }
                        .sortedWith(compareBy<QuestionPartEntity>({ it.questionId }, { it.position }))
                }
            } else null

            // Multipart parts are the format's essential payload. Commit them first so a
            // slow optional rich-content query can never hold the visible subquestions back.
            partsTask?.await()?.let { result ->
                when (result) {
                    is com.studyforge.app.data.BoundedLoad.Result.Success -> {
                        val grouped = result.value.groupBy { it.questionId }
                        missingPartIds.forEach { id ->
                            val parts = grouped[id].orEmpty()
                            if (parts.isEmpty()) {
                                val issue = "Required Multipart parts are missing. Edit this question in Library, then retry it."
                                questionPartsErrors[id] = issue
                                questionPartsCache[id] = emptyList()
                                preload.firstOrNull { it.id == id }?.let { question ->
                                    onStudyFailure(com.studyforge.app.data.StudyFailureLogEntity(
                                        id = java.util.UUID.randomUUID().toString(), questionId = id,
                                        questionPrompt = question.prompt.take(500), questionType = canonicalQuestionType(question),
                                        subject = question.subject, chapter = question.chapter,
                                        failureCategory = "RENDER_ERROR", message = issue,
                                        durationMillis = (android.os.SystemClock.elapsedRealtime() - partsLoadStartedAt).coerceAtLeast(0L),
                                        occurredAt = System.currentTimeMillis()
                                    ))
                                }
                            } else {
                                questionPartsCache[id] = parts
                                questionPartsErrors.remove(id)
                            }
                        }
                    }
                    is com.studyforge.app.data.BoundedLoad.Result.Failure -> missingPartIds.forEach { id ->
                        questionPartsErrors[id] = result.message
                        questionPartsCache[id] = emptyList()
                        preload.firstOrNull { it.id == id }?.let { question ->
                            onStudyFailure(com.studyforge.app.data.StudyFailureLogEntity(
                                id = java.util.UUID.randomUUID().toString(), questionId = id,
                                questionPrompt = question.prompt.take(500), questionType = canonicalQuestionType(question),
                                subject = question.subject, chapter = question.chapter,
                                failureCategory = if (result.message.contains("3-second")) "TIMEOUT" else "LOAD_ERROR",
                                message = result.message.take(1000), durationMillis = (android.os.SystemClock.elapsedRealtime() - partsLoadStartedAt).coerceAtLeast(0L), occurredAt = System.currentTimeMillis()
                            ))
                        }
                    }
                }
            }
            // Rich-content blocks are supplemental. Their completion updates the card in
            // place; it is deliberately not a prerequisite for rendering the base question.
            blocksTask?.await()?.let { result ->
                when (result) {
                    is com.studyforge.app.data.BoundedLoad.Result.Success -> {
                        val grouped = result.value.groupBy { it.questionId }
                        val questionsById = preload.associateBy { it.id }
                        // Payload validation can parse large text blocks or decode image
                        // metadata. Keep that work off the Compose UI thread.
                        val requiredPayloadIssues = withContext(Dispatchers.Default) {
                            missingContentIds.associateWith { id ->
                                val blocks = grouped[id].orEmpty()
                                val question = questionsById[id]
                                // A successful Room query can still return an unusable empty
                                // or malformed required payload. Surface it as recoverable
                                // content failure instead of silently marking it ready.
                                when (question?.let(::canonicalQuestionType)) {
                                    "Derivation" -> {
                                        val derivationBlocks = blocks.filter { it.kind.equals("DERIVATION", ignoreCase = true) }
                                        when {
                                            derivationBlocks.isEmpty() -> "Required derivation steps are missing. Edit this question in Library, then retry its details."
                                            derivationBlocks.any { DerivationRules.validate(DerivationRules.parse(it.text)) != null } ->
                                                "The saved derivation steps are invalid. Edit this question in Library, then retry its details."
                                            else -> null
                                        }
                                    }
                                    "Image Occlusion" -> question?.let {
                                        QuestionAuthoringRules.validateImportedImageOcclusion(it, blocks)
                                    }
                                    "Numerical" -> if (NumericalTemplateCodec.fromContentBlocks(id, blocks).getOrNull() == null)
                                        "The required numerical template is missing or invalid. Edit this question in Library, then retry it." else null
                                    else -> null
                                }
                            }
                        }
                        missingContentIds.forEach { id ->
                            val blocks = grouped[id].orEmpty()
                            val requiredPayloadIssue = requiredPayloadIssues[id]
                            if (requiredPayloadIssue != null) {
                                questionContentErrors[id] = requiredPayloadIssue
                                questionContentCache[id] = emptyList()
                                questionsById[id]?.let { question -> onStudyFailure(com.studyforge.app.data.StudyFailureLogEntity(
                                    id = java.util.UUID.randomUUID().toString(), questionId = id,
                                    questionPrompt = question.prompt.take(500), questionType = canonicalQuestionType(question),
                                    subject = question.subject, chapter = question.chapter,
                                    failureCategory = "RENDER_ERROR", message = requiredPayloadIssue,
                                    durationMillis = (android.os.SystemClock.elapsedRealtime() - contentLoadStartedAt).coerceAtLeast(0L), occurredAt = System.currentTimeMillis()
                                )) }
                            } else {
                                questionContentCache[id] = blocks
                                questionContentErrors.remove(id)
                            }
                        }
                    }
                    is com.studyforge.app.data.BoundedLoad.Result.Failure -> missingContentIds.forEach { id ->
                        questionContentErrors[id] = result.message
                        questionContentCache[id] = emptyList()
                        preload.firstOrNull { it.id == id }?.let { question ->
                            onStudyFailure(com.studyforge.app.data.StudyFailureLogEntity(
                                id = java.util.UUID.randomUUID().toString(), questionId = id,
                                questionPrompt = question.prompt.take(500), questionType = canonicalQuestionType(question),
                                subject = question.subject, chapter = question.chapter,
                                failureCategory = if (result.message.contains("3-second")) "TIMEOUT" else "LOAD_ERROR",
                                message = result.message.take(1000), durationMillis = (android.os.SystemClock.elapsedRealtime() - contentLoadStartedAt).coerceAtLeast(0L), occurredAt = System.currentTimeMillis()
                            ))
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(mode, selectedTopic, activeSessionPresetId) {
        dueCompletedCount = 0
        isLogRetrySession = false
    }

    LaunchedEffect(mode, selectedTopic, activeSessionPresetId, queueFingerprint) {
        index = 0
        revealed = false
        checked = false
        selectedAnswer = null
        mistakeCategory = ""
        stepByStepStage = 0
    }

    if (showSaveSessionDialog) {
        AlertDialog(
            onDismissRequest = { showSaveSessionDialog = false; editingSessionPresetId = null },
            title = { Text(if (editingSessionPresetId != null) "Edit study session" else "Save study session") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(newSessionName, { newSessionName = it.take(50) }, label = { Text("Session name") }, singleLine = true, isError = sessionPresetNameConflict)
                    if (sessionPresetNameConflict) Text("Another saved session already uses this name. Choose a different name.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(newSessionLimit, { newSessionLimit = it.filter(Char::isDigit).take(3) }, label = { Text("Question limit (1–500)") }, singleLine = true)
                    Text("Study mode", style = MaterialTheme.typography.labelMedium)
                    listOf("Due", "All", "Practice", "Random", "Ordered", "Topic", "Weakest", "Forgotten", "Step-by-step", "Exam").chunked(3).forEach { rowModes ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowModes.forEach { option ->
                                FilterChip(selected = mode == option, onClick = { mode = option }, label = { Text(option) })
                            }
                        }
                    }
                    Box {
                        OutlinedButton(onClick = { collectionMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(collections.firstOrNull { it.id == newSessionCollectionId }?.name ?: "All collections")
                        }
                        DropdownMenu(expanded = collectionMenuExpanded, onDismissRequest = { collectionMenuExpanded = false }) {
                            DropdownMenuItem(text = { Text("All collections") }, onClick = { newSessionCollectionId = ""; collectionMenuExpanded = false })
                            collections.forEach { collection -> DropdownMenuItem(text = { Text(collection.name) }, onClick = { newSessionCollectionId = collection.id; collectionMenuExpanded = false }) }
                        }
                    }
                    OutlinedTextField(newSessionSubject, { newSessionSubject = it.take(120) }, label = { Text("Subject (optional)") }, singleLine = true)
                    OutlinedTextField(newSessionChapter, { newSessionChapter = it.take(120) }, label = { Text("Chapter (optional)") }, singleLine = true)
                    OutlinedTextField(newSessionTag, { newSessionTag = it.take(80) }, label = { Text("Tag (optional)") }, singleLine = true)
                    OutlinedTextField(newSessionExam, { newSessionExam = it.take(120) }, label = { Text("Exam / syllabus (optional)") }, singleLine = true)
                    Text("Difficulty", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All", "Easy", "Medium", "Hard", "Unrated").forEach { d -> FilterChip(selected = newSessionDifficulty == d, onClick = { newSessionDifficulty = d }, label = { Text(d) }) }
                    }
                    Text("Question type", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All", "Flashcard", "MCQ", "Multi-select", "Matching", "Ordering", "Image Occlusion", "True/False", "Numerical", "Cloze").forEach { v -> FilterChip(selected = newSessionType == v, onClick = { newSessionType = v }, label = { Text(v) }) }
                    }
                    Text("Status", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All", "Draft", "Verified").forEach { v -> FilterChip(selected = newSessionStatus == v, onClick = { newSessionStatus = v }, label = { Text(v) }) }
                    }
                    Text("Performance", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All", "Unattempted", "Weak", "Strong").forEach { v -> FilterChip(selected = newSessionPerformance == v, onClick = { newSessionPerformance = v }, label = { Text(v) }) }
                    }
                    Text("Topic is taken from the current Topic mode selection.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val limit = newSessionLimit.toIntOrNull()?.coerceIn(1, 500) ?: 20
                    if (newSessionName.isNotBlank()) {
                        val existing = StudySessionPresetRules.existingForSave(sessionPresets, editingSessionPresetId, newSessionName)
                        onSaveSessionPreset(
                            StudySessionPresetEntity(
                                id = existing?.id ?: java.util.UUID.randomUUID().toString(),
                                name = newSessionName.trim(),
                                mode = mode,
                                subject = newSessionSubject.trim(),
                                chapter = newSessionChapter.trim(),
                                topic = selectedTopic,
                                tag = newSessionTag.trim(),
                                difficulty = newSessionDifficulty,
                                exam = newSessionExam.trim(),
                                questionType = newSessionType,
                                status = newSessionStatus,
                                performance = newSessionPerformance,
                                collectionId = newSessionCollectionId,
                                questionLimit = limit,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                        editingSessionPresetId = null
                        showSaveSessionDialog = false
                    }
                }, enabled = newSessionName.isNotBlank() && !sessionPresetNameConflict) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showSaveSessionDialog = false; editingSessionPresetId = null }) { Text("Cancel") } }
        )
    }

    sessionPresetPendingDelete?.let { preset ->
        AlertDialog(
            onDismissRequest = { sessionPresetPendingDelete = null },
            title = { Text("Delete saved session?") },
            text = { Text("\"${preset.name}\" will be removed. Your questions and review history will not be affected.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteSessionPreset(preset)
                    if (activeSessionPresetId == preset.id) activeSessionPresetId = null
                    if (editingSessionPresetId == preset.id) { editingSessionPresetId = null; showSaveSessionDialog = false }
                    sessionPresetPendingDelete = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { sessionPresetPendingDelete = null }) { Text("Cancel") } }
        )
    }

    // Study sub-destinations and queue/session actions are available from a
    // three-dot overlay. The menu does not reserve a tab row or chip strip.
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            IconButton(
                modifier = Modifier.testTag("study-options-overflow-trigger").semantics {
                    stateDescription = if (studyOverflowExpanded) "Expanded" else "Collapsed"
                },
                onClick = { studyOverflowExpanded = true }
            ) {
                Icon(Icons.Default.MoreVert, contentDescription = "Open study options")
            }
            DropdownMenu(
                modifier = Modifier.testTag("study-options-overflow-menu"),
                expanded = studyOverflowExpanded,
                onDismissRequest = { studyOverflowExpanded = false }
            ) {
                DropdownMenuItem(text = { Text("Study section", fontWeight = FontWeight.SemiBold) }, enabled = false, onClick = {})
                DropdownMenuItem(text = { Text("Review") }, onClick = {
                    onStudySectionChange("Review")
                    studyOverflowExpanded = false
                })
                DropdownMenuItem(text = { Text("Numerical Practice") }, onClick = {
                    onStudySectionChange("Numerical Practice")
                    studyOverflowExpanded = false
                })
                if (studySection != "Numerical Practice") {
                    HorizontalDivider()
                    DropdownMenuItem(text = { Text("Study mode", fontWeight = FontWeight.SemiBold) }, enabled = false, onClick = {})
                    listOf("Due", "All", "Practice", "Random", "Ordered", "Topic", "Weakest", "Forgotten", "Step-by-step", "Exam").forEach { item ->
                        DropdownMenuItem(modifier = Modifier.testTag("study-mode-option-$item"), text = { Text(if (mode == item) "✓  $item" else item) }, onClick = {
                            activeSessionPresetId = null
                            mode = item
                            if (item == "Topic" && selectedTopic.isBlank()) selectedTopic = topics.firstOrNull().orEmpty()
                            studyOverflowExpanded = false
                        })
                    }
                    HorizontalDivider()
                    DropdownMenuItem(text = { Text("Saved sessions (${sessionPresets.size})") }, onClick = {
                        studyOverflowExpanded = false
                        sessionsMenuExpanded = true
                    })
                    DropdownMenuItem(text = { Text("Save current session") }, onClick = {
                        editingSessionPresetId = null
                        newSessionName = ""
                        newSessionLimit = "20"
                        newSessionSubject = ""
                        newSessionChapter = ""
                        newSessionTag = ""
                        newSessionDifficulty = "All"
                        newSessionExam = ""
                        newSessionType = "All"
                        newSessionStatus = "All"
                        newSessionPerformance = "All"
                        newSessionCollectionId = ""
                        showSaveSessionDialog = true
                        studyOverflowExpanded = false
                    })
                }
            }
            DropdownMenu(expanded = sessionsMenuExpanded, onDismissRequest = { sessionsMenuExpanded = false }) {
                if (sessionPresets.isEmpty()) {
                    DropdownMenuItem(text = { Text("No saved sessions yet") }, onClick = { sessionsMenuExpanded = false })
                } else sessionPresets.forEach { preset ->
                    DropdownMenuItem(
                        text = { Text("${preset.name} • ${preset.questionLimit}") },
                        onClick = {
                            activeSessionPresetId = preset.id
                            mode = preset.mode.takeIf { it in StudySessionRules.supportedModes } ?: "Practice"
                            selectedTopic = preset.topic
                            index = 0
                            sessionsMenuExpanded = false
                        }
                    )
                    DropdownMenuItem(text = { Text("Edit ${preset.name}") }, onClick = {
                        activeSessionPresetId = preset.id
                        editingSessionPresetId = preset.id
                        mode = preset.mode.takeIf { it in StudySessionRules.supportedModes } ?: "Practice"
                        selectedTopic = preset.topic
                        newSessionName = preset.name
                        newSessionLimit = preset.questionLimit.coerceIn(1, 500).toString()
                        newSessionSubject = preset.subject
                        newSessionChapter = preset.chapter
                        newSessionTag = preset.tag
                        newSessionDifficulty = preset.difficulty
                        newSessionExam = preset.exam
                        newSessionType = preset.questionType
                        newSessionStatus = preset.status
                        newSessionPerformance = preset.performance
                        newSessionCollectionId = preset.collectionId
                        showSaveSessionDialog = true
                        sessionsMenuExpanded = false
                    })
                    DropdownMenuItem(text = { Text("Delete ${preset.name}", color = MaterialTheme.colorScheme.error) }, onClick = {
                        sessionPresetPendingDelete = preset
                        sessionsMenuExpanded = false
                    })
                }
            }
        }
    }

    if (studySection == "Numerical Practice") {
        Column(Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            NumericalPracticeScreen(loadItems = loadNumericalPracticeItems, onOpenQuestion = onOpenNumericalQuestion, modifier = Modifier.weight(1f))
        }
        return
    }

    if (mode == "Exam") {
        if (queueLoading) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("Loading exam questions…")
            }
        } else if (queueError != null) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(queueError.orEmpty(), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = { activeQueueFingerprint = ""; queueRefreshToken++ }) { Text("Retry") }
            }
        } else {
            ExamModeScreen(questions = activeQuestions, loadContentBlocks = loadContentBlocks, loadQuestionParts = loadQuestionParts, settings = settings, onSaveExamAttempt = onSaveExamAttempt, onReview = onReview, onExit = { mode = "Due" })
        }
        return
    }

    // Review content starts immediately; modes and saved sessions stay inside the overflow overlay.
    Column(Modifier.fillMaxSize().verticalScroll(reviewScrollState).padding(horizontal = 12.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (activeSessionPreset != null) {
            Text("Session: ${activeSessionPreset.name} • filters active", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
        if (questionTypeFilter != "All") {
            val filterModeDescription = when (mode) {
                "Practice" -> "Practice mode does not change FSRS"
                "Exam" -> "Exam mode uses existing attempt history"
                else -> "Study ratings use existing FSRS scheduling"
            }
            Text("Image Occlusion only • $filterModeDescription", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            OutlinedButton(onClick = onExitQuestionTypeFilter, modifier = Modifier.fillMaxWidth()) { Text("Back to Image Occlusion workspace") }
        }
        when (mode) {
            "Due" -> Text("Due: ${activeQuestions.size} in this session • New remaining today: $remainingNew • Reviews remaining today: $remainingReviews", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            "Practice" -> Text("Practice mode never changes your FSRS schedule or review history.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            "Weakest" -> Text("Questions with the most recorded incorrect answers appear first.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            "Forgotten" -> Text("Recover previously lapsed questions, prioritizing the highest lapse count. Ratings update FSRS only when you choose Again, Hard, Good, or Easy.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            "Ordered" -> Text("Questions are grouped by subject, chapter, and topic.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            "Topic" -> Text("Focused topic: ${selectedTopic.ifBlank { "choose a topic" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            "Step-by-step" -> Text("Reveal the answer first, then reveal the explanation as a separate step.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else -> Text("Study selection: $mode • ${activeQuestions.size} questions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (queueLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            Text("Loading study queue…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            return@Column
        }
        if (queueError != null) {
            Text(queueError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            OutlinedButton(onClick = {
                if (retryQuestionId != null) retryLoadToken++
                else { activeQueueFingerprint = ""; queueRefreshToken++ }
            }) { Text(if (retryQuestionId != null) "Retry this question" else "Retry") }
            return@Column
        }
        if (activeQuestions.isEmpty()) {
            StudyEmptyState(
                title = when (mode) {
                    "Due" -> "You're caught up"
                    "Forgotten" -> "No forgotten questions"
                    else -> "Nothing to study yet"
                },
                message = when (mode) {
                    "Due" -> "No cards are due within today's configured limits. Try Practice or return tomorrow."
                    "Forgotten" -> "There are no questions with a recorded lapse in this session. Questions enter Forgotten mode after an Again rating; this view does not change your schedule."
                    else -> "Add flashcards or MCQs in your library, then return here."
                }
            )
            return@Column
        }

        val safeIndex = index.coerceIn(0, activeQuestions.lastIndex)
        val q = activeQuestions[safeIndex]
        LaunchedEffect(q.id) { reviewScrollState.scrollTo(0) }
        val activeQuestionBlocks = questionContentCache[q.id].orEmpty()
        val contentBlocksLoaded = questionContentCache.containsKey(q.id)
        val activeQuestionParts = questionPartsCache[q.id].orEmpty()
        val questionPartsLoaded = canonicalQuestionType(q) != "Multipart" || questionPartsCache.containsKey(q.id)
        val questionPartsLoadError = questionPartsErrors[q.id]
        val numericalTemplateData = remember(activeQuestionBlocks, q.id) {
            if (canonicalQuestionType(q) == "Numerical") NumericalTemplateCodec.fromContentBlocks(q.id, activeQuestionBlocks).getOrNull() else null
        }
        val numericalTemplate = numericalTemplateData?.takeIf { it.authoringStatus == "VERIFIED" }
        val studyAttemptKey = queueFingerprint
        val numericalVariant = remember(numericalTemplate, studyAttemptKey, q.id) {
            numericalTemplate?.let { NumericalTemplateAttemptRules.generate(it, studyAttemptKey, q.id).getOrNull() }
        }
        val numericalMcq = remember(numericalTemplate, studyAttemptKey, q.id) {
            numericalTemplate?.let { NumericalTemplateEngine.generateMultipleChoice(it, NumericalTemplateAttemptRules.seedFor(studyAttemptKey, q.id)).getOrNull() }
        }
        val displayPrompt = numericalVariant?.prompt ?: numericalTemplateData?.prompt ?: q.prompt
        val displayExplanation = numericalVariant?.explanation?.ifBlank { q.explanation } ?: q.explanation
        val displayNumericalAnswer = numericalVariant?.let {
            NumericalTemplateEngine.format(it.answer, numericalTemplate?.decimalPlaces ?: 2, numericalTemplate?.significantFigures ?: 0) + it.answerUnit.let { unit -> if (unit.isBlank()) "" else " $unit" }
        } ?: q.answer
        fun numericalCorrect(response: String): Boolean = if (numericalTemplate != null && numericalVariant != null) {
            NumericalTemplateEngine.isCorrect(numericalTemplate, numericalVariant, response)
        } else response.trim().replace(",", "") == q.answer.trim().replace(",", "")
        val progressTotal = (dueCompletedCount + activeQuestions.size).coerceAtLeast(1)
        val progressPosition = if (mode == "Due") dueCompletedCount + safeIndex + 1 else safeIndex + 1
        var revealedHintIds by remember(q.id) { mutableStateOf(emptySet<String>()) }
        val options = remember(q.id, q.optionsJson) {
            runCatching { JSONArray(q.optionsJson).let { array -> (0 until array.length()).map { array.optString(it) } } }.getOrDefault(emptyList())
        }
        val clozeAnswers = remember(q.id, q.prompt) { ClozeRules.answers(q.prompt) }
        val selectedMultiOptions = remember(selectedAnswer) { MultiSelectRules.decode(selectedAnswer.orEmpty()) }
        val correctMultiOptions = remember(q.id, q.answer) { MultiSelectRules.decode(q.answer) }
        val maskedClozePrompt = remember(q.id, q.prompt) { ClozeRules.mask(q.prompt) }
        val contentLoadError = questionContentErrors[q.id]
        val questionPartsLoading = canonicalQuestionType(q) == "Multipart" && !questionPartsLoaded && questionPartsLoadError == null
        val requiredContentLoading = !contentBlocksLoaded && contentLoadError == null &&
            canonicalQuestionType(q) in setOf("Derivation", "Image Occlusion", "Numerical")
        LaunchedEffect(q.id, contentLoadError, questionPartsLoadError) {
            val failedRequiredPayload = contentLoadError != null && canonicalQuestionType(q) in setOf("Derivation", "Image Occlusion", "Numerical")
            val failedMultipartParts = canonicalQuestionType(q) == "Multipart" && questionPartsLoadError != null
            if (failedRequiredPayload || failedMultipartParts) {
                // Remove only from this in-memory session queue. The question remains in
                // Room, receives no review/FSRS update, and can be retried from Study Log.
                val remaining = activeQuestions.filterNot { it.id == q.id }
                activeQuestions = remaining
                activeQueueIds = activeQueueIds.filterNot { it == q.id }
                index = safeIndex.coerceAtMost((remaining.size - 1).coerceAtLeast(0))
                revealed = false; checked = false; selectedAnswer = null; mistakeCategory = ""; stepByStepStage = 0
            }
        }
        val requiredPayloadPending = requiredContentLoading || questionPartsLoading ||
            (contentLoadError != null && canonicalQuestionType(q) in setOf("Derivation", "Image Occlusion", "Numerical")) ||
            (questionPartsLoadError != null && canonicalQuestionType(q) == "Multipart")
        if (requiredPayloadPending) {
            // Do not expose a partially hydrated advanced question as the active card.
            // The current/next prefetch has a 3-second deadline; success reveals the card,
            // while timeout/error is logged and the failed question is skipped.
            Card(modifier = Modifier.fillMaxWidth().testTag("study-question-preparing"), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Text("Preparing question $progressPosition of $progressTotal", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (canonicalQuestionType(q) == "Multipart") "Loading question parts…" else "Loading required question content…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        } else {
        Text("Card $progressPosition of $progressTotal", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LinearProgressIndicator(
            progress = progressPosition.toFloat() / progressTotal.toFloat(),
            modifier = Modifier.fillMaxWidth()
        )
        Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().testTag("study-question-ready")) {
            Column(Modifier.padding(if (revealed || checked) 14.dp else 16.dp), verticalArrangement = Arrangement.spacedBy(if (revealed || checked) 9.dp else 11.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(canonicalQuestionType(q).uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("study-question-type"))
                    Spacer(Modifier.weight(1f))
                }
                if (contentLoadError != null && canonicalQuestionType(q) !in setOf("Derivation", "Image Occlusion", "Numerical")) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth().testTag("study-question-content-retry")
                    ) {
                        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Some additional question content could not be loaded. You can still study the main question.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            OutlinedButton(onClick = {
                                questionContentCache.remove(q.id)
                                questionContentErrors.remove(q.id)
                                contentRetryToken++
                            }) { Text("Retry additional content") }
                        }
                    }
                }
                if (mode == "Forgotten") {
                    Text(
                        "Forgotten • ${q.lapseCount} ${if (q.lapseCount == 1) "lapse" else "lapses"} • ${q.incorrectCount} incorrect ${if (q.incorrectCount == 1) "answer" else "answers"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("forgotten-question-history")
                    )
                }
                RichContentText(
                    if (canonicalQuestionType(q) == "Cloze" && !revealed) maskedClozePrompt else displayPrompt,
                    style = if (revealed || checked) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
                )
                if (canonicalQuestionType(q) == "Multipart") {
                    when {
                        !questionPartsLoaded && questionPartsLoadError == null -> Unit // The outer preparing state keeps incomplete Multipart cards hidden.
                        questionPartsLoadError != null -> Unit // Failed Multipart questions are skipped and retained in Study Log.
                        activeQuestionParts.isEmpty() -> Text("This multipart question has no saved parts. Edit it in Library to add its subquestions.", color = MaterialTheme.colorScheme.error)
                        else -> activeQuestionParts.forEachIndexed { partIndex, part ->
                            HorizontalDivider()
                            Text(
                                "Part ${partIndex + 1} • ${part.points} points",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.semantics { heading() }
                            )
                            RichContentText(part.prompt, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                activeQuestionBlocks.forEach { block ->
                    when (block.kind.uppercase()) {
                        "LATEX" -> if (block.text.isNotBlank()) LatexFormulaView(block.text)
                        "HEADING" -> Text(block.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        "HINT" -> if (block.text.isNotBlank()) {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                                Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Hint", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    if (block.id in revealedHintIds) RichContentText(block.text)
                                    else OutlinedButton(onClick = { revealedHintIds = revealedHintIds + block.id }) { Text("Reveal hint") }
                                }
                            }
                        }
                        "LIST" -> block.text.lineSequence().filter { it.isNotBlank() }.forEach { line -> RichContentText(if (line.trimStart().startsWith("-")) line else "- $line") }
                        "IMAGE" -> if (canonicalQuestionType(q) != "Image Occlusion" && block.mediaBase64.isNotBlank()) OfflineImageBlock(block.mediaBase64, block.altText)
                        "TABLE" -> if (block.text.isNotBlank()) ContentTable(block.text)
                        "GRAPH" -> if (block.text.isNotBlank()) ContentGraph(block.text)
                        "DERIVATION" -> DerivationBlock(block.text)
                        // Numerical template JSON belongs exclusively to Numerical Practice; never
                        // leak its serialized payload into the generic rich-text renderer.
                        "NUMERICAL_TEMPLATE" -> Unit
                        else -> RichContentText(block.text)
                    }
                }
                val metadata = listOf(q.subject, q.chapter, q.topic).filter { it.isNotBlank() }.joinToString(" • ")
                val sourceMetadata = listOf(q.sourceTitle, q.sourceDetail).filter { it.isNotBlank() }.joinToString(" · ")
                if (metadata.isNotBlank()) Text(metadata, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (sourceMetadata.isNotBlank()) Text("Source: $sourceMetadata", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (q.learningState == "Learning" || q.learningState == "Relearning") {
                    val configuredSteps = ReviewScheduler.parseSteps(
                        if (q.learningState == "Relearning") settings.relearningStepsMinutesCsv else settings.learningStepsMinutesCsv
                    ).ifEmpty { listOf(10) }
                    val currentStep = q.learningStepIndex.coerceIn(0, configuredSteps.lastIndex)
                    Text(
                        "${q.learningState} • Step ${currentStep + 1} of ${configuredSteps.size} (${configuredSteps[currentStep]} min)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (q.latex.isNotBlank()) { HorizontalDivider(); LatexFormulaView(q.latex, Modifier.fillMaxWidth()) }

                if (canonicalQuestionType(q) == "Image Occlusion") {
                    val regions = ImageOcclusionRules.decodeRegions(q.optionsJson)
                    val response = ImageOcclusionRules.decodeResponse(selectedAnswer.orEmpty())
                    val diagram = activeQuestionBlocks.firstOrNull { it.kind.equals("IMAGE", true) && it.mediaBase64.isNotBlank() }
                    if (diagram != null) ImageOcclusionDiagram(diagram.mediaBase64, diagram.altText, regions, revealAnswers = checked)
                    Text(
                        "Label each numbered region. The diagram masks are numbered in the same order as the fields below.",
                        style = MaterialTheme.typography.labelMedium
                    )
                    regions.forEachIndexed { regionIndex, region ->
                        OutlinedTextField(
                            value = response[region.id].orEmpty(),
                            onValueChange = { value -> selectedAnswer = ImageOcclusionRules.encodeResponse(ImageOcclusionRules.decodeResponse(selectedAnswer.orEmpty()) + (region.id to value.take(200))) },
                            enabled = !checked,
                            label = { Text("${regionIndex + 1}. Region ${region.id}") },
                            modifier = Modifier.fillMaxWidth().semantics {
                                contentDescription = "Answer for diagram region ${regionIndex + 1}, ${region.id}"
                                stateDescription = if (checked) "Answer locked after checking" else "Answer editable"
                            },
                            singleLine = true,
                            supportingText = { Text("Enter the name or term for diagram region ${regionIndex + 1}.") }
                        )
                    }
                    if (!checked) Button(onClick = { checked = true }, enabled = ImageOcclusionRules.hasCompleteResponse(q.optionsJson, selectedAnswer.orEmpty()), modifier = Modifier.fillMaxWidth().testTag("image-occlusion-check-labels")) { Text("Check labels") }
                    else {
                        val regionResults = ImageOcclusionRules.gradeRegions(q.optionsJson, selectedAnswer.orEmpty())
                        val correctCount = regionResults.count { it.status == ImageOcclusionRules.RegionStatus.CORRECT }
                        val correct = AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson, selectedAnswer.orEmpty())
                        Text(
                            if (correct) "All diagram labels are correct" else "$correctCount of ${regionResults.size} diagram labels correct",
                            fontWeight = FontWeight.Bold,
                            color = if (correct) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("image-occlusion-feedback-count").semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        regionResults.forEachIndexed { resultIndex, result ->
                            val statusText = when (result.status) {
                                ImageOcclusionRules.RegionStatus.CORRECT -> "Correct"
                                ImageOcclusionRules.RegionStatus.INCORRECT -> "Incorrect"
                                ImageOcclusionRules.RegionStatus.UNANSWERED -> "Unanswered"
                            }
                            val statusColor = if (result.status == ImageOcclusionRules.RegionStatus.CORRECT) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                            Text(
                                "${resultIndex + 1}. ${result.region.id} — $statusText",
                                fontWeight = FontWeight.SemiBold,
                                color = statusColor,
                                modifier = Modifier.semantics {
                                    contentDescription = "Diagram region ${resultIndex + 1}, ${result.region.id}: $statusText"
                                    liveRegion = LiveRegionMode.Polite
                                }
                            )
                            Text("Your label: ${result.submittedLabel.ifBlank { "Not answered" }}", style = MaterialTheme.typography.bodySmall)
                            Text("Correct label: ${result.region.label}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                } else if (canonicalQuestionType(q) == "Matching" && options.isNotEmpty()) {
                    val correctPairs = MatchingOrderingRules.decodePairs(q.answer)
                    val chosenPairs = MatchingOrderingRules.decodePairs(selectedAnswer.orEmpty())
                    val rightValues = correctPairs.values.toList()
                    Text("Match each item with its corresponding pair", style = MaterialTheme.typography.labelMedium)
                    options.forEachIndexed { pairIndex, left ->
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(left, fontWeight = FontWeight.Bold, modifier = Modifier.semantics {
                                    heading()
                                    stateDescription = "Pair ${pairIndex + 1} of ${options.size}. " + (chosenPairs[left]?.let { "Matched with $it" } ?: "No match selected")
                                })
                                Column(Modifier.selectableGroup()) {
                                rightValues.forEach { right ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = chosenPairs[left] == right,
                                            enabled = !checked,
                                            onClick = {
                                                selectedAnswer = MatchingOrderingRules.encodePairs(chosenPairs.filterValues { it != right } + (left to right))
                                            },
                                            modifier = Modifier.semantics {
                                                contentDescription = "Match $left with $right"
                                                stateDescription = if (chosenPairs[left] == right) "Selected" else "Not selected"
                                            }
                                        )
                                        Text(right)
                                    }
                                }
                                }
                            }
                        }
                    }
                    if (!checked) Button(onClick = { checked = true }, enabled = chosenPairs.keys.containsAll(options), modifier = Modifier.fillMaxWidth()) { Text("Check matches") }
                    else Text(
                        if (AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson, selectedAnswer.orEmpty())) "All pairs matched correctly" else "Some matches are incorrect.",
                        fontWeight = FontWeight.Bold,
                        color = if (AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson, selectedAnswer.orEmpty())) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                } else if (canonicalQuestionType(q) == "Ordering" && options.isNotEmpty()) {
                    val currentOrder = MatchingOrderingRules.decodeOrder(selectedAnswer.orEmpty()).ifEmpty { options.reversed() }
                    Text("Arrange the items in the correct order. Use the arrows to move items.", style = MaterialTheme.typography.labelMedium)
                    currentOrder.forEachIndexed { itemIndex, item ->
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${itemIndex + 1}.", fontWeight = FontWeight.Bold)
                                Text(
                                    item,
                                    Modifier.weight(1f).semantics {
                                        stateDescription = "Position ${itemIndex + 1} of ${currentOrder.size}"
                                    }
                                )
                                TextButton(
                                    onClick = { if (!checked && itemIndex > 0) selectedAnswer = MatchingOrderingRules.encodeOrder(currentOrder.toMutableList().apply { add(itemIndex - 1, removeAt(itemIndex)) }) },
                                    enabled = !checked && itemIndex > 0,
                                    modifier = Modifier.semantics { contentDescription = "Move $item up from position ${itemIndex + 1}" }
                                ) { Text("Move up") }
                                TextButton(
                                    onClick = { if (!checked && itemIndex < currentOrder.lastIndex) selectedAnswer = MatchingOrderingRules.encodeOrder(currentOrder.toMutableList().apply { add(itemIndex + 1, removeAt(itemIndex)) }) },
                                    enabled = !checked && itemIndex < currentOrder.lastIndex,
                                    modifier = Modifier.semantics { contentDescription = "Move $item down from position ${itemIndex + 1}" }
                                ) { Text("Move down") }
                            }
                        }
                    }
                    if (!checked) Button(onClick = { selectedAnswer = MatchingOrderingRules.encodeOrder(currentOrder); checked = true }, modifier = Modifier.fillMaxWidth()) { Text("Check order") }
                    else Text(
                        if (AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson, selectedAnswer.orEmpty())) "Correct order" else "That order is not correct.",
                        fontWeight = FontWeight.Bold,
                        color = if (AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson, selectedAnswer.orEmpty())) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                } else if (canonicalQuestionType(q) == "Multi-select" && options.isNotEmpty()) {
                    Text("Select all correct answers", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    options.forEachIndexed { optionIndex, option ->
                        val selected = option in selectedMultiOptions
                        val correct = checked && option in correctMultiOptions
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (correct) MaterialTheme.colorScheme.tertiaryContainer else if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = selected, enabled = !checked, onCheckedChange = { isChecked ->
                                    val next = if (isChecked) selectedMultiOptions + option else selectedMultiOptions - option
                                    selectedAnswer = MultiSelectRules.encode(next)
                                }, modifier = Modifier.semantics {
                                    contentDescription = "Option ${('A'.code + optionIndex).toChar()}, $option"
                                    stateDescription = if (selected) "Selected" else "Not selected"
                                })
                                Text("${('A'.code + optionIndex).toChar()}.  $option", modifier = Modifier.weight(1f))
                                if (correct) Text("Correct", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (!checked) Button(onClick = { checked = true }, enabled = selectedMultiOptions.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Check answers") }
                    else {
                        val right = AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson, selectedAnswer.orEmpty())
                        Text(
                            if (right) "All correct options selected" else "Not quite — compare your selection with the correct set.",
                            fontWeight = FontWeight.Bold,
                            color = if (right) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        RichContentText("Correct answers: ${correctMultiOptions.joinToString("; ")}", style = MaterialTheme.typography.titleMedium)
                    }
                }
                else if ((canonicalQuestionType(q) == "MCQ" || canonicalQuestionType(q) == "True/False") && options.isNotEmpty()) {
                    options.forEachIndexed { optionIndex, option ->
                        val prefix = ('A'.code + optionIndex).toChar()
                        val isCorrectOption = checked && option == q.answer
                        val background = when {
                            isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer
                            selectedAnswer == option -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        Card(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(enabled = !checked) { selectedAnswer = option }.semantics {
                            contentDescription = "Option ${prefix}, $option"
                            stateDescription = when { isCorrectOption -> "Correct answer"; selectedAnswer == option -> "Selected"; else -> "Not selected" }
                            role = Role.RadioButton
                        }, colors = CardDefaults.cardColors(containerColor = background)) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("$prefix.", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(10.dp))
                                Text(option, modifier = Modifier.weight(1f))
                                if (isCorrectOption) Text("Correct", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (!checked) {
                        Button(onClick = { checked = true }, enabled = selectedAnswer != null, modifier = Modifier.fillMaxWidth()) { Text("Check answer") }
                    } else {
                        val right = selectedAnswer == q.answer
                        Text(
                            if (right) "Correct answer" else "Not quite — review the correct answer.",
                            fontWeight = FontWeight.Bold,
                            color = if (right) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        RichContentText("Answer: ${q.answer}", style = MaterialTheme.typography.titleMedium)
                        if (!right && mode != "Practice") {
                            Text("What caused the mistake?", fontWeight = FontWeight.SemiBold)
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                mistakeCategories.chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        pair.forEach { category -> FilterChip(selected = mistakeCategory == category, onClick = { mistakeCategory = if (mistakeCategory == category) "" else category }, label = { Text(category) }) }
                                    }
                                }
                            }
                        }
                    }
                } else if (canonicalQuestionType(q) == "Numerical") {
                    when {
                        numericalTemplateData == null -> Text(
                            "This numerical question has no valid numerical template. Edit it in Library and add or repair its template before studying it.",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        numericalTemplate == null -> Text(
                            "This imported numerical template is still a Draft. Review its variables, equation and units in Library, then mark the template Verified before using Numerical Practice.",
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        numericalVariant == null -> Text(
                            "This verified numerical template could not generate a valid question. Check its variables and constraints in the editor.",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        !checked -> {
                            if (numericalMcq != null) {
                                numericalMcq.options.forEachIndexed { optionIndex, option ->
                                    Card(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { selectedAnswer = option.label }.semantics {
                                        contentDescription = "Option ${('A'.code + optionIndex).toChar()}, ${option.label}"
                                        stateDescription = if (selectedAnswer == option.label) "Selected" else "Not selected"
                                        role = Role.RadioButton
                                    }, colors = CardDefaults.cardColors(containerColor = if (selectedAnswer == option.label) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text("${('A'.code + optionIndex).toChar()}.  ", fontWeight = FontWeight.Bold); Text(option.label)
                                        }
                                    }
                                }
                            } else {
                                OutlinedTextField(value = selectedAnswer.orEmpty(), onValueChange = { selectedAnswer = it }, label = { Text("Your numerical answer") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            }
                            Button(onClick = { checked = true }, enabled = !selectedAnswer.isNullOrBlank(), modifier = Modifier.fillMaxWidth()) { Text("Check answer") }
                        }
                        else -> {
                            val correct = numericalCorrect(selectedAnswer.orEmpty())
                            Text(
                                if (correct) "Correct answer" else "Check the expected value below",
                                fontWeight = FontWeight.Bold,
                                color = if (correct) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                            RichContentText(
                                "Answer: $displayNumericalAnswer",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                    }
                } else if (canonicalQuestionType(q) == "Multipart") {
                    if (!questionPartsLoaded) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else if (activeQuestionParts.isNotEmpty() && !revealed) {
                        Button(onClick = { revealed = true; stepByStepStage = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Reveal all part answers") }
                    } else if (activeQuestionParts.isNotEmpty()) {
                        activeQuestionParts.forEachIndexed { partIndex, part ->
                            HorizontalDivider()
                            Text("Part ${partIndex + 1} • ${part.points} points", fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
                            RichContentText(part.prompt)
                            Text("Answer", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.semantics { heading() })
                            RichContentText(part.answer, style = MaterialTheme.typography.titleMedium)
                            if (part.explanation.isNotBlank()) {
                                Text("Explanation", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                RichContentText(part.explanation)
                            }
                        }
                    }
                } else {
                    if (!revealed) Button(onClick = { revealed = true; stepByStepStage = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Show answer") }
                    else {
                        HorizontalDivider()
                        Text("Answer", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.semantics { heading() })
                        val revealedAnswer = when (canonicalQuestionType(q)) { "Cloze" -> clozeAnswers.joinToString("; ").ifBlank { q.answer }; "Multi-select" -> correctMultiOptions.joinToString("; "); "Matching" -> MatchingOrderingRules.decodePairs(q.answer).entries.joinToString("; ") { "${it.key} → ${it.value}" }; "Ordering" -> MatchingOrderingRules.decodeOrder(q.answer).joinToString(" → "); "Image Occlusion" -> ImageOcclusionRules.decodeResponse(q.answer).entries.joinToString("; ") { "${it.key}: ${it.value}" }; else -> q.answer }
                        RichContentText(revealedAnswer, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                        if (mode == "Step-by-step" && stepByStepStage < 2) {
                            Button(onClick = { stepByStepStage = 2 }, modifier = Modifier.fillMaxWidth()) { Text("Next: reveal explanation") }
                        }
                    }
                }
                if ((revealed || checked) && displayExplanation.isNotBlank() && (mode != "Step-by-step" || stepByStepStage >= 2 || canonicalQuestionType(q) in setOf("MCQ", "Multi-select", "Matching", "Ordering", "Image Occlusion", "Multipart"))) {
                    HorizontalDivider()
                    Text("Explanation", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.semantics { heading() })
                    RichContentText(displayExplanation, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
        }

        if ((revealed || checked) && (mode != "Step-by-step" || stepByStepStage >= 2 || canonicalQuestionType(q) in setOf("MCQ", "Multi-select", "Matching", "Ordering", "Image Occlusion", "Multipart"))) {
            if (mode == "Practice") {
                Button(onClick = { index = (safeIndex + 1) % activeQuestions.size; revealed = false; checked = false; selectedAnswer = null; mistakeCategory = ""; stepByStepStage = 0 }, modifier = Modifier.fillMaxWidth()) { Text("Next question — no scheduling") }
            } else {
                Text("How well did you know this?", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(ReviewScheduler.AGAIN, ReviewScheduler.HARD, ReviewScheduler.GOOD, ReviewScheduler.EASY).forEach { rating ->
                        OutlinedButton(onClick = {
                            val wasCorrect = when (canonicalQuestionType(q)) {
                                "MCQ", "True/False" -> selectedAnswer == q.answer
                                "Multi-select", "Matching", "Ordering", "Image Occlusion" -> AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson, selectedAnswer.orEmpty())
                                "Numerical" -> numericalCorrect(selectedAnswer.orEmpty())
                                else -> null
                            }
                            val reviewMode = when (q.learningState) {
                                "New" -> "New"
                                "Learning" -> "Learning"
                                "Relearning" -> "Relearning"
                                else -> if (mode == "Exam") "Exam" else "Review"
                            }
                            onReview(q, rating, wasCorrect, if (wasCorrect == false) mistakeCategory else null, reviewMode)
                            if (mode == "Due") {
                                activeQuestions = activeQuestions.filterNot { it.id == q.id }
                                activeQueueIds = activeQueueIds.filterNot { it == q.id }
                                dueCompletedCount++
                                index = 0
                            } else index = (safeIndex + 1) % activeQuestions.size
                            revealed = false; checked = false; selectedAnswer = null; mistakeCategory = ""; stepByStepStage = 0
                        }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) {
                            Text(rating, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
        if (mode != "Due") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { index = if (safeIndex == 0) activeQuestions.lastIndex else safeIndex - 1; revealed = false; checked = false; selectedAnswer = null; mistakeCategory = ""; stepByStepStage = 0 }, modifier = Modifier.weight(1f)) { Text("Previous") }
                OutlinedButton(onClick = { index = (safeIndex + 1) % activeQuestions.size; revealed = false; checked = false; selectedAnswer = null; mistakeCategory = ""; stepByStepStage = 0 }, modifier = Modifier.weight(1f)) { Text("Next") }
            }
        }
        Text("Ratings: Again, Hard, Good, and Easy update FSRS memory state. Practice mode does not record reviews.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ExamModeScreen(
    questions: List<QuestionEntity>,
    loadContentBlocks: suspend (List<String>) -> List<QuestionContentBlockEntity>,
    loadQuestionParts: suspend (List<String>) -> List<QuestionPartEntity>,
    settings: StudySettingsEntity,
    onSaveExamAttempt: (ExamAttemptEntity) -> Unit,
    onReview: (QuestionEntity, String, Boolean?, String?, String) -> Unit,
    onExit: () -> Unit
) {
    var questionParts by remember { mutableStateOf<List<QuestionPartEntity>>(emptyList()) }
    var examContentBlocks by remember { mutableStateOf<Map<String, List<QuestionContentBlockEntity>>>(emptyMap()) }
    var partsLoading by remember { mutableStateOf(true) }
    var partsLoadError by remember { mutableStateOf<String?>(null) }
    val examQuestionIdsKey = remember(questions) { questions.joinToString("|") { it.id } }
    LaunchedEffect(examQuestionIdsKey) {
        partsLoading = true
        partsLoadError = null
        val questionIds = questions.map { it.id }
        val contentIds = questions.filter { canonicalQuestionType(it) in setOf("Numerical", "Image Occlusion") }.map { it.id }
        val result = com.studyforge.app.data.BoundedLoad.run(
            timeoutMillis = 10_000L,
            timeoutMessage = "Exam question data took too long to load. Retry by leaving and reopening Exam mode."
        ) {
            coroutineScope {
                val partsTask = async { if (questionIds.isEmpty()) emptyList() else loadQuestionParts(questionIds) }
                val contentTask = async { if (contentIds.isEmpty()) emptyList() else loadContentBlocks(contentIds) }
                partsTask.await() to contentTask.await().filter { it.questionId in contentIds }.groupBy { it.questionId }
            }
        }
        when (result) {
            is com.studyforge.app.data.BoundedLoad.Result.Success -> {
                questionParts = result.value.first
                examContentBlocks = result.value.second
            }
            is com.studyforge.app.data.BoundedLoad.Result.Failure -> {
                questionParts = emptyList()
                examContentBlocks = emptyMap()
                partsLoadError = result.message
            }
        }
        partsLoading = false
    }
    val partsByQuestion = remember(questionParts) { questionParts.groupBy { it.questionId }.mapValues { it.value.sortedBy { part -> part.position } } }
    val eligible = remember(questions, partsByQuestion, examContentBlocks) {
        questions.filter { q ->
            val hasParts = partsByQuestion[q.id].orEmpty().isNotEmpty()
            val hasMultiSelect = canonicalQuestionType(q) == "Multi-select" && runCatching {
                val optionArray = JSONArray(q.optionsJson)
                val optionValues = (0 until optionArray.length()).map { optionArray.optString(it) }
                MultiSelectRules.validate(optionValues, MultiSelectRules.decode(q.answer)).error == null
            }.getOrDefault(false)
            val hasMcq = canonicalQuestionType(q) in setOf("MCQ", "True/False") && runCatching { JSONArray(q.optionsJson).length() >= 2 }.getOrDefault(false)
            val hasMatchingOrdering = canonicalQuestionType(q) in setOf("Matching", "Ordering") && QuestionAuthoringRules.validateImportedMatchingOrdering(q) == null
            val hasNumerical = canonicalQuestionType(q) == "Numerical" &&
                NumericalTemplateAttemptRules.isExamEligible(q.id, examContentBlocks[q.id].orEmpty())
            val hasImageOcclusion = canonicalQuestionType(q) == "Image Occlusion" && ImageOcclusionRules.validate(q.optionsJson, q.answer) == null &&
                examContentBlocks[q.id].orEmpty().any { it.kind.equals("IMAGE", true) && it.mediaBase64.isNotBlank() && it.altText.isNotBlank() }
            hasParts || hasMcq || hasMultiSelect || hasMatchingOrdering || hasNumerical || hasImageOcclusion
        }
    }
    var examQuestions by remember { mutableStateOf(emptyList<QuestionEntity>()) }
    val answers = remember { mutableStateMapOf<String, String>() }
    val marked = remember { mutableStateMapOf<String, Boolean>() }
    val manualPartScores = remember { mutableStateMapOf<String, String>() }
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var remainingSeconds by rememberSaveable { mutableIntStateOf(settings.examDurationMinutes * 60) }
    var started by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var confirmSubmit by remember { mutableStateOf(false) }
    var startedAt by rememberSaveable { mutableStateOf(0L) }
    var attemptSaved by remember { mutableStateOf(false) }

    fun partsFor(q: QuestionEntity) = partsByQuestion[q.id].orEmpty()
    fun numericalTemplateFor(q: QuestionEntity) = NumericalTemplateAttemptRules.verifiedTemplate(q.id, examContentBlocks[q.id].orEmpty())
    fun numericalAttemptFor(q: QuestionEntity): NumericalTemplateAttemptRules.ExamAttempt? {
        val template = numericalTemplateFor(q) ?: return null
        return NumericalTemplateAttemptRules.generateExamAttempt(template, "exam-$startedAt", q.id).getOrNull()
    }
    fun numericalVariantFor(q: QuestionEntity): NumericalTemplateEngine.Variant? = numericalAttemptFor(q)?.variant
    fun numericalMcqFor(q: QuestionEntity): NumericalTemplateEngine.MultipleChoiceVariant? = numericalAttemptFor(q)?.multipleChoice
    fun numericalIsCorrect(q: QuestionEntity, response: String): Boolean {
        val template = numericalTemplateFor(q) ?: return response.trim().replace(",", "") == q.answer.trim().replace(",", "")
        val mcq = numericalMcqFor(q)
        if (mcq != null) return mcq.options.any { it.isCorrect && it.label == response }
        val variant = numericalVariantFor(q) ?: return false
        return NumericalTemplateEngine.isCorrect(template, variant, response)
    }
    fun optionsForQuestion(q: QuestionEntity): List<String> = runCatching { JSONArray(q.optionsJson).let { a -> (0 until a.length()).map { a.optString(it) } } }.getOrDefault(emptyList())
    fun evaluation(q: QuestionEntity): ExamQuestionEvaluationRules.Evaluation {
        val qParts = partsFor(q)
        val partIds = qParts.mapTo(hashSetOf()) { it.id }
        val partAnswers = answers.filterKeys { it in partIds }
        val manualAwards = qParts.mapNotNull { part ->
            manualPartScores[part.id]?.toDoubleOrNull()?.let { part.id to it }
        }.toMap()
        val response = answers[q.id].orEmpty()
        return ExamQuestionEvaluationRules.evaluate(
            type = canonicalQuestionType(q),
            correctAnswer = q.answer,
            optionsJson = q.optionsJson,
            response = response,
            parts = qParts,
            partResponses = partAnswers,
            manualPartAwards = manualAwards,
            numericalCorrect = if (canonicalQuestionType(q) == "Numerical") numericalIsCorrect(q, response) else null
        )
    }
    fun hasAnswer(q: QuestionEntity): Boolean = evaluation(q).answered
    fun earned(q: QuestionEntity): Double = evaluation(q).earnedPoints
    fun possible(q: QuestionEntity): Double = evaluation(q).possiblePoints
    fun finishExam() {
        if (submitted) return
        submitted = true
    }

    LaunchedEffect(started, submitted) {
        if (started && !submitted) {
            while (remainingSeconds > 0) { delay(1000); remainingSeconds -= 1 }
            if (!submitted && remainingSeconds == 0) finishExam()
        }
    }

    if (!started) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Exam mode", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            Text("Timed exams support MCQ, True/False, Multi-select, Matching, Ordering, Numerical, Image Occlusion and Multipart questions. Structured responses use their canonical graders; multipart scores use per-part points and support examiner-awarded partial credit.")
            if (partsLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("Loading multipart eligibility…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else if (partsLoadError != null) {
                Text(partsLoadError.orEmpty(), color = MaterialTheme.colorScheme.error)
            } else {
                Text("Eligible questions loaded: ${eligible.size} (exam pool capped at 500)")
            }
            Text("Configured exam: ${settings.examQuestionCount} questions • ${settings.examDurationMinutes} minutes • ${if (settings.examRandomize) "random order" else "library order"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = {
                val ordered = if (settings.examRandomize) eligible.shuffled() else eligible.sortedBy { it.createdAt }
                examQuestions = ordered.take(settings.examQuestionCount)
                answers.clear(); marked.clear(); manualPartScores.clear(); currentIndex = 0; remainingSeconds = settings.examDurationMinutes * 60; submitted = false; attemptSaved = false; startedAt = System.currentTimeMillis(); started = true
            }, enabled = !partsLoading && partsLoadError == null && eligible.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Start exam") }
            OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) { Text("Back to study") }
            if (!partsLoading && partsLoadError == null && eligible.isEmpty()) Text("Add a valid MCQ, True/False, Multi-select, Matching, Ordering, Numerical, Image Occlusion or Multipart question to start an exam.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    if (submitted) {
        val totalEarned = examQuestions.sumOf { earned(it) }
        val totalPossible = examQuestions.sumOf { possible(it) }
        val percent = if (totalPossible <= 0.0) 0 else (100.0 * totalEarned / totalPossible).toInt()
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Exam results", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            Card(
                modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("${"%.2f".format(totalEarned)} / ${"%.2f".format(totalPossible)} points", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("$percent% weighted score")
                    Text("Marked: ${marked.values.count { it }} • Unanswered: ${examQuestions.count { !hasAnswer(it) }}", style = MaterialTheme.typography.bodySmall)
                }
            }
            val multipartParts = examQuestions.flatMap { partsFor(it) }.filter { it.points.isFinite() && it.points > 0.0 }
            if (multipartParts.isNotEmpty()) {
                val allAnswers = answers.toMap()
                val allManual = multipartParts.mapNotNull { part -> manualPartScores[part.id]?.toDoubleOrNull()?.let { part.id to it } }.toMap()
                val partSummary = MultipartExamRules.score(multipartParts, allAnswers, allManual)
                Text(
                    "Multipart breakdown: ${partSummary.correctParts} automatically correct • ${partSummary.incorrectParts} incorrect • ${partSummary.manualMarkedParts} manually marked • ${partSummary.unansweredParts} unanswered",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            examQuestions.forEachIndexed { i, q ->
                val qParts = partsFor(q)
                val score = earned(q)
                val max = possible(q)
                Card(shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Question ${i + 1} • ${"%.2f".format(score)} / ${"%.2f".format(max)}${if (marked[q.id] == true) " • Marked" else ""}",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics { heading() }
                        )
                        RichContentText(numericalVariantFor(q)?.prompt ?: q.prompt)
                        if (qParts.isNotEmpty()) qParts.forEach { part ->
                            val response = answers[part.id].orEmpty()
                            val manualOverride = manualPartScores[part.id]?.toDoubleOrNull()
                            val partResult = MultipartExamRules.result(part, response, manualOverride)
                            val automaticPoints = partResult.automaticPoints
                            val awardedText = manualPartScores[part.id] ?: "${"%.2f".format(automaticPoints)}"
                            val statusLabel = when (partResult.status) {
                                MultipartExamRules.PartStatus.UNANSWERED -> "Unanswered"
                                MultipartExamRules.PartStatus.CORRECT -> "Automatically correct"
                                MultipartExamRules.PartStatus.INCORRECT -> "Automatically incorrect"
                                MultipartExamRules.PartStatus.MANUALLY_AWARDED -> "Manually marked"
                            }
                            Text(part.prompt, fontWeight = FontWeight.Medium, modifier = Modifier.semantics { heading() })
                            Text("Status: $statusLabel • Automatic: ${"%.2f".format(automaticPoints)} / ${part.points} pts • Awarded: ${"%.2f".format(partResult.awardedPoints)} pts")
                            OutlinedTextField(
                                value = awardedText,
                                onValueChange = { value ->
                                    if (value.length <= 16 && value.matches(Regex("[0-9]*([.]?[0-9]*)?"))) manualPartScores[part.id] = value
                                },
                                label = { Text("Examiner-awarded points (0–${part.points})") },
                                supportingText = { Text("Adjust for method marks or other partial credit. Values are capped at the part maximum.") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Your answer: ${response.ifBlank { "Not answered" }}")
                            Text("Expected answer: ${part.answer}", fontWeight = FontWeight.Medium)
                            if (part.explanation.isNotBlank()) RichContentText(part.explanation)
                        } else {
                            val readableResponse = when (canonicalQuestionType(q)) {
                                "Multi-select" -> MultiSelectRules.decode(answers[q.id].orEmpty()).joinToString("; ")
                                "Matching" -> MatchingOrderingRules.decodePairs(answers[q.id].orEmpty()).entries.joinToString("; ") { "${it.key} → ${it.value}" }
                                "Ordering" -> MatchingOrderingRules.decodeOrder(answers[q.id].orEmpty()).joinToString(" → ")
                                "Image Occlusion" -> ImageOcclusionRules.decodeResponse(answers[q.id].orEmpty()).entries.joinToString("; ") { "${it.key}: ${it.value}" }
                                else -> answers[q.id].orEmpty()
                            }
                            Text("Your answer: ${readableResponse.ifBlank { "Not answered" }}")
                            val generatedMcq = if (canonicalQuestionType(q) == "Numerical") numericalMcqFor(q) else null
                            val exactAnswer = generatedMcq?.options?.firstOrNull { it.isCorrect }?.label
                                ?: if (canonicalQuestionType(q) == "Numerical") numericalVariantFor(q)?.let { variant ->
                                    val template = numericalTemplateFor(q)
                                    NumericalTemplateEngine.format(variant.answer, template?.decimalPlaces ?: 2, template?.significantFigures ?: 0) + variant.answerUnit.let { if (it.isBlank()) "" else " $it" }
                                } ?: q.answer else q.answer
                            val readableExpected = when (canonicalQuestionType(q)) {
                                "Multi-select" -> MultiSelectRules.decode(q.answer).joinToString("; ")
                                "Matching" -> MatchingOrderingRules.decodePairs(q.answer).entries.joinToString("; ") { "${it.key} → ${it.value}" }
                                "Ordering" -> MatchingOrderingRules.decodeOrder(q.answer).joinToString(" → ")
                                "Image Occlusion" -> ImageOcclusionRules.decodeResponse(q.answer).entries.joinToString("; ") { "${it.key}: ${it.value}" }
                                else -> exactAnswer
                            }
                            Text("Correct answer: $readableExpected", fontWeight = FontWeight.SemiBold)
                            if (q.explanation.isNotBlank()) RichContentText(q.explanation)
                        }
                    }
                }
            }
            Button(onClick = {
                if (!attemptSaved) {
                    val itemSnapshots = JSONArray().apply {
                        examQuestions.forEachIndexed { index, question ->
                            val qParts = partsFor(question)
                            put(JSONObject()
                                .put("position", index + 1).put("questionId", question.id)
                                .put("prompt", numericalVariantFor(question)?.prompt ?: question.prompt).put("subject", question.subject)
                                .put("chapter", question.chapter).put("topic", question.topic)
                                .put("questionType", canonicalQuestionType(question)).put("optionsJson", question.optionsJson)
                                .put("response", if (qParts.isEmpty()) {
                                    when (canonicalQuestionType(question)) {
                                        "Multi-select" -> MultiSelectRules.decode(answers[question.id].orEmpty()).joinToString("; ")
                                        "Matching" -> MatchingOrderingRules.decodePairs(answers[question.id].orEmpty()).entries.joinToString("; ") { "${it.key} → ${it.value}" }
                                        "Ordering" -> MatchingOrderingRules.decodeOrder(answers[question.id].orEmpty()).joinToString(" → ")
                                        else -> answers[question.id].orEmpty()
                                    }
                                } else "")
                                .put("responseEncoded", if (qParts.isEmpty() && canonicalQuestionType(question) in setOf("Multi-select", "Matching", "Ordering", "Image Occlusion")) answers[question.id].orEmpty() else JSONObject.NULL)
                                .put("correctAnswerEncoded", if (qParts.isEmpty() && canonicalQuestionType(question) in setOf("Multi-select", "Matching", "Ordering", "Image Occlusion")) question.answer else JSONObject.NULL)
                                .put("correctAnswer", if (qParts.isEmpty()) {
                                    val template = numericalTemplateFor(question)
                                    val variant = numericalVariantFor(question)
                                    if (canonicalQuestionType(question) == "Multi-select") MultiSelectRules.decode(question.answer).joinToString("; ")
                                    else if (canonicalQuestionType(question) == "Matching") MatchingOrderingRules.decodePairs(question.answer).entries.joinToString("; ") { "${it.key} → ${it.value}" }
                                    else if (canonicalQuestionType(question) == "Ordering") MatchingOrderingRules.decodeOrder(question.answer).joinToString(" → ")
                                    else if (canonicalQuestionType(question) == "Image Occlusion") ImageOcclusionRules.decodeResponse(question.answer).entries.joinToString("; ") { "${it.key}: ${it.value}" }
                                    else if (template != null && variant != null) NumericalTemplateEngine.format(variant.answer, template.decimalPlaces, template.significantFigures) + template.answerUnit.let { if (it.isBlank()) "" else " $it" } else question.answer
                                } else "")
                                .put("numericalAttemptSeed", numericalVariantFor(question)?.seed ?: JSONObject.NULL)
                                .put("numericalTemplateVersion", numericalTemplateFor(question)?.version ?: JSONObject.NULL)
                                .put("numericalAttempt", numericalVariantFor(question)?.let { variant ->
                                    numericalTemplateFor(question)?.let { template ->
                                        ExamAttemptHistoryRules.numericalAttemptSnapshot(template, variant, numericalMcqFor(question))
                                    }
                                } ?: JSONObject.NULL)
                                .put("earnedPoints", earned(question)).put("possiblePoints", possible(question))
                                .put("answered", hasAnswer(question)).put("marked", marked[question.id] == true)
                                .put("answerStatus", evaluation(question).status.name)
                                .put("parts", JSONArray().apply {
                                    qParts.forEach { part ->
                                        val response = answers[part.id].orEmpty()
                                        val autoCorrect = MultipartExamRules.isCorrect(part, response)
                                        val autoPoints = if (autoCorrect) part.points else 0.0
                                        val awarded = manualPartScores[part.id]?.toDoubleOrNull()?.coerceIn(0.0, part.points) ?: autoPoints
                                        put(JSONObject().put("partId", part.id).put("prompt", part.prompt)
                                            .put("response", response).put("correctAnswer", part.answer)
                                            .put("automaticPoints", autoPoints).put("awardedPoints", awarded)
                                            .put("manualMarked", manualPartScores[part.id]?.toDoubleOrNull()?.isFinite() == true)
                                            .put("status", MultipartExamRules.result(part, response, manualPartScores[part.id]?.toDoubleOrNull()).status.name)
                                            .put("possiblePoints", part.points))
                                    }
                                }))
                        }
                    }
                    val earnedTotal = examQuestions.sumOf { earned(it) }
                    val possibleTotal = examQuestions.sumOf { possible(it) }
                    val now = System.currentTimeMillis()
                    onSaveExamAttempt(ExamAttemptEntity(
                        id = java.util.UUID.randomUUID().toString(), startedAt = startedAt,
                        completedAt = now, durationSeconds = ((settings.examDurationMinutes * 60) - remainingSeconds).coerceAtLeast(0),
                        questionCount = examQuestions.size, answeredCount = examQuestions.count { hasAnswer(it) },
                        markedCount = marked.values.count { it }, earnedPoints = earnedTotal,
                        possiblePoints = possibleTotal,
                        scorePercent = ExamAttemptRules.percentage(earnedTotal, possibleTotal),
                        itemsJson = itemSnapshots.toString()
                    ))
                    attemptSaved = true
                    examQuestions.forEach { question ->
                        if (hasAnswer(question)) {
                            val full = earned(question) >= possible(question) && possible(question) > 0.0
                            onReview(question, if (full) ReviewScheduler.GOOD else ReviewScheduler.AGAIN, full,
                                if (full) null else "Exam answer incorrect or incomplete", if (question.learningState == "New") "New" else "Exam")
                        }
                    }
                }
                started = false; submitted = false; examQuestions = emptyList(); onExit()
            }, enabled = !attemptSaved, modifier = Modifier.fillMaxWidth()) { Text(if (attemptSaved) "Saved" else "Save grading and finish") }
        }
        return
    }

    val safeIndex = currentIndex.coerceIn(0, examQuestions.lastIndex)
    val q = examQuestions[safeIndex]
    val qParts = partsFor(q)
    val options = remember(q.id, q.optionsJson) { runCatching { JSONArray(q.optionsJson).let { a -> (0 until a.length()).map { a.optString(it) } } }.getOrDefault(emptyList()) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Exam", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("${remainingSeconds / 60}:${(remainingSeconds % 60).toString().padStart(2, '0')}", color = if (remainingSeconds < 60) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Text("Question ${safeIndex + 1} of ${examQuestions.size}${if (marked[q.id] == true) " • Marked for review" else ""}", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            examQuestions.forEachIndexed { ix, candidate ->
                val status = if (hasAnswer(candidate)) "✓" else "·"
                FilterChip(selected = ix == safeIndex, onClick = { currentIndex = ix }, modifier = Modifier.semantics {
                    contentDescription = "Go to question ${ix + 1}, ${if (hasAnswer(candidate)) "answered" else "unanswered"}${if (marked[candidate.id] == true) ", marked for review" else ""}"
                    stateDescription = if (ix == safeIndex) "Current question" else "Not current"
                }, label = { Text("${ix + 1} $status${if (marked[candidate.id] == true) "!" else ""}") })
            }
        }
        Card(shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                RichContentText(numericalVariantFor(q)?.prompt ?: q.prompt, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                if (q.latex.isNotBlank()) LatexFormulaView(q.latex, Modifier.fillMaxWidth())
                if (qParts.isNotEmpty()) {
                    qParts.forEachIndexed { partIndex, part ->
                        HorizontalDivider()
                        Text(
                            "Part ${partIndex + 1} • ${part.points} points",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.semantics {
                                heading()
                                contentDescription = "Part ${partIndex + 1} of ${qParts.size}, worth ${part.points} points"
                            }
                        )
                        RichContentText(part.prompt)
                        val partOptions = runCatching { JSONArray(part.optionsJson).let { a -> (0 until a.length()).map { a.optString(it) } } }.getOrDefault(emptyList())
                        if (partOptions.size >= 2) {
                            Column(Modifier.selectableGroup()) {
                            partOptions.forEach { option ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { answers[part.id] = option }.semantics {
                                        contentDescription = "Part ${partIndex + 1}, option $option"
                                        stateDescription = if (answers[part.id] == option) "Selected" else "Not selected"
                                        role = Role.RadioButton
                                    },
                                    colors = CardDefaults.cardColors(containerColor = if (answers[part.id] == option) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Text(option, Modifier.padding(12.dp))
                                }
                            }
                            }
                        } else {
                            OutlinedTextField(
                                value = answers[part.id].orEmpty(),
                                onValueChange = { answers[part.id] = it.take(2000) },
                                label = { Text("Your answer for part ${partIndex + 1}") },
                                modifier = Modifier.fillMaxWidth().semantics {
                                    contentDescription = "Answer for multipart part ${partIndex + 1}: ${part.prompt}"
                                    stateDescription = if (answers[part.id].isNullOrBlank()) "Not answered" else "Answer entered"
                                }
                            )
                        }
                    }
                    Text(
                        "Multipart parts answered: ${qParts.count { !answers[it.id].isNullOrBlank() }} of ${qParts.size}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                } else if (canonicalQuestionType(q) == "Image Occlusion") {
                    val regions = ImageOcclusionRules.decodeRegions(q.optionsJson)
                    val response = ImageOcclusionRules.decodeResponse(answers[q.id].orEmpty())
                    val diagram = examContentBlocks[q.id].orEmpty().firstOrNull { it.kind.equals("IMAGE", true) && it.mediaBase64.isNotBlank() }
                    if (diagram != null) ImageOcclusionDiagram(diagram.mediaBase64, diagram.altText, regions, revealAnswers = false)
                    Text(
                        "Label each numbered diagram region. Masks are numbered in the same order as the fields below.",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        "Diagram labels entered: ${regions.count { !response[it.id].isNullOrBlank() }} of ${regions.size}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                    regions.forEachIndexed { regionIndex, region ->
                        OutlinedTextField(
                            value = response[region.id].orEmpty(),
                            onValueChange = { value -> answers[q.id] = ImageOcclusionRules.encodeResponse(response + (region.id to value.take(200))) },
                            label = { Text("${regionIndex + 1}. Region ${region.id}") },
                            modifier = Modifier.fillMaxWidth().semantics {
                                contentDescription = "Exam answer for diagram region ${regionIndex + 1}, ${region.id}"
                                stateDescription = if (response[region.id].isNullOrBlank()) "Not answered" else "Answer entered"
                            },
                            singleLine = true,
                            supportingText = { Text("Enter the name or term for diagram region ${regionIndex + 1}.") }
                        )
                    }
                } else if (canonicalQuestionType(q) == "Numerical") {
                    val generatedMcq = numericalMcqFor(q)
                    if (numericalVariantFor(q) == null) {
                        Text("This numerical template could not generate a valid question. Review its variable ranges and constraints.", color = MaterialTheme.colorScheme.error)
                    } else if (generatedMcq != null) {
                        generatedMcq.options.forEachIndexed { optionIndex, option ->
                            Card(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { answers[q.id] = option.label }.semantics {
                                contentDescription = "Numerical choice ${('A'.code + optionIndex).toChar()}, ${option.label}"
                                stateDescription = if (answers[q.id] == option.label) "Selected" else "Not selected"
                                role = Role.RadioButton
                            }, colors = CardDefaults.cardColors(containerColor = if (answers[q.id] == option.label) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${('A'.code + optionIndex).toChar()}.  ", fontWeight = FontWeight.Bold); Text(option.label)
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(value = answers[q.id].orEmpty(), onValueChange = { answers[q.id] = it.take(100) }, label = { Text("Your numerical answer") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                } else if (canonicalQuestionType(q) == "Matching") {
                    val correctPairs = MatchingOrderingRules.decodePairs(q.answer)
                    val chosenPairs = MatchingOrderingRules.decodePairs(answers[q.id].orEmpty())
                    val rightValues = correctPairs.values.toList()
                    Text("Match each item with its corresponding pair", modifier = Modifier.semantics { heading() })
                    options.forEachIndexed { pairIndex, left ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(left, fontWeight = FontWeight.Bold, modifier = Modifier.semantics {
                                heading()
                                stateDescription = "Pair ${pairIndex + 1} of ${options.size}. " + (chosenPairs[left]?.let { "Matched with $it" } ?: "No match selected")
                            })
                            Column(Modifier.selectableGroup()) {
                            rightValues.forEach { right ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = chosenPairs[left] == right,
                                        onClick = { answers[q.id] = MatchingOrderingRules.encodePairs(chosenPairs.filterValues { it != right } + (left to right)) },
                                        modifier = Modifier.semantics {
                                            contentDescription = "Match $left with $right"
                                            stateDescription = if (chosenPairs[left] == right) "Selected" else "Not selected"
                                        }
                                    )
                                    Text(right)
                                }
                            }
                            }
                        }
                    }
                } else if (canonicalQuestionType(q) == "Ordering") {
                    val currentOrder = MatchingOrderingRules.decodeOrder(answers[q.id].orEmpty()).ifEmpty { options.reversed() }
                    Text("Arrange the items using the arrows", modifier = Modifier.semantics { heading() })
                    currentOrder.forEachIndexed { itemIndex, item ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${itemIndex + 1}. $item",
                                Modifier.weight(1f).semantics {
                                    stateDescription = "Position ${itemIndex + 1} of ${currentOrder.size}"
                                }
                            )
                            TextButton(
                                onClick = { if (itemIndex > 0) answers[q.id] = MatchingOrderingRules.encodeOrder(currentOrder.toMutableList().apply { add(itemIndex - 1, removeAt(itemIndex)) }) },
                                enabled = itemIndex > 0,
                                modifier = Modifier.semantics { contentDescription = "Move $item up from position ${itemIndex + 1}" }
                            ) { Text("Move up") }
                            TextButton(
                                onClick = { if (itemIndex < currentOrder.lastIndex) answers[q.id] = MatchingOrderingRules.encodeOrder(currentOrder.toMutableList().apply { add(itemIndex + 1, removeAt(itemIndex)) }) },
                                enabled = itemIndex < currentOrder.lastIndex,
                                modifier = Modifier.semantics { contentDescription = "Move $item down from position ${itemIndex + 1}" }
                            ) { Text("Move down") }
                        }
                    }
                    if (answers[q.id].orEmpty().isBlank()) TextButton(onClick = { answers[q.id] = MatchingOrderingRules.encodeOrder(currentOrder) }) { Text("Use this order") }
                } else if (canonicalQuestionType(q) == "Multi-select") {
                    val chosen = MultiSelectRules.decode(answers[q.id].orEmpty())
                    Text("Select all correct answers", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    options.forEachIndexed { optionIndex, option ->
                        val selected = option in chosen
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = selected, onCheckedChange = { isChecked ->
                                    val next = if (isChecked) chosen + option else chosen - option
                                    answers[q.id] = MultiSelectRules.encode(next)
                                }, modifier = Modifier.semantics {
                                    contentDescription = "Option ${('A'.code + optionIndex).toChar()}, $option"
                                    stateDescription = if (selected) "Selected" else "Not selected"
                                })
                                Text("${('A'.code + optionIndex).toChar()}.  $option")
                            }
                        }
                    }
                } else {
                    options.forEachIndexed { optionIndex, option ->
                        Card(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { answers[q.id] = option }.semantics {
                                contentDescription = "Option ${('A'.code + optionIndex).toChar()}, $option"
                                stateDescription = if (answers[q.id] == option) "Selected" else "Not selected"
                                role = Role.RadioButton
                            }, colors = CardDefaults.cardColors(containerColor = if (answers[q.id] == option) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${('A'.code + optionIndex).toChar()}.  ", fontWeight = FontWeight.Bold); Text(option)
                            }
                        }
                    }
                }
            }
        }
        OutlinedButton(onClick = { marked[q.id] = marked[q.id] != true }, modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = if (marked[q.id] == true) "Remove review mark from question ${safeIndex + 1}" else "Mark question ${safeIndex + 1} for review"
            stateDescription = if (marked[q.id] == true) "Marked for review" else "Not marked for review"
        }) { Text(if (marked[q.id] == true) "Remove review mark" else "Mark for review") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = { currentIndex = (safeIndex - 1).coerceAtLeast(0) }, enabled = safeIndex > 0, modifier = Modifier.weight(1f).semantics { contentDescription = "Go to previous question, ${safeIndex}" }) { Text("Previous") }
            OutlinedButton(onClick = { currentIndex = (safeIndex + 1).coerceAtMost(examQuestions.lastIndex) }, enabled = safeIndex < examQuestions.lastIndex, modifier = Modifier.weight(1f).semantics { contentDescription = "Go to next question, ${safeIndex + 2}" }) { Text("Next") }
        }
        Text("Answered: ${examQuestions.count { hasAnswer(it) }} / ${examQuestions.size} • Marked: ${marked.values.count { it }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        Button(onClick = { confirmSubmit = true }, modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Review and submit exam" }) { Text("Submit exam") }
    }
    if (confirmSubmit) AlertDialog(
        onDismissRequest = { confirmSubmit = false },
        title = { Text("Submit exam?") },
        text = { Text("You answered ${examQuestions.count { hasAnswer(it) }} of ${examQuestions.size} questions. Unanswered questions will not be added to review history.") },
        confirmButton = { TextButton(onClick = { confirmSubmit = false; finishExam() }) { Text("Submit") } },
        dismissButton = { TextButton(onClick = { confirmSubmit = false }) { Text("Continue exam") } }
    )
}

@Composable
fun ProgressScreen(
    coreStats: ProgressCoreStats,
    typeAccuracy: List<ProgressAccuracyRow>,
    weakTopics: List<ProgressCountRow>,
    weakSubjects: List<ProgressCountRow>,
    weakChapters: List<ProgressCountRow>,
    mistakes: List<ProgressCountRow>,
    recentReviews: List<ProgressRecentReviewRow>,
    dailyReviews: List<ProgressDailyReviewRow>,
    examStats: ProgressExamStats,
    examResponseStats: ProgressExamResponseStats,
    recentExamAttempts: List<RecentExamAttemptRow>,
    onLoadExamAttemptItems: suspend (String) -> String?
) {
    var expandedAttemptId by remember { mutableStateOf<String?>(null) }
    var expandedAttemptItems by remember { mutableStateOf<Pair<String, String>?>(null) }
    var loadedAttemptItemsId by remember { mutableStateOf<String?>(null) }
    val progressScope = rememberCoroutineScope()
    val due = coreStats.dueCount
    val newCount = coreStats.newCount
    val learning = coreStats.learningCount
    val mastered = coreStats.masteredCount
    val accuracy = if (coreStats.scoredReviews == 0) 0 else coreStats.correctReviews * 100 / coreStats.scoredReviews
    val recentAccuracy = if (coreStats.recentScoredReviews == 0) 0 else coreStats.recentCorrectReviews * 100 / coreStats.recentScoredReviews
    val lastSevenDays = coreStats.lastSevenDays
    val averageExamScore = examStats.averageScore.toInt()
    val bestExamScore = examStats.bestScore.toInt()
    val medianExamScore = examStats.medianScore.toInt()
    val examTrendLabel = examStats.recentTrend?.let { delta ->
        val sign = if (delta > 0.0) "+" else ""
        "$sign${"%.1f".format(delta)} percentage points across the latest five vs previous five"
    } ?: "Complete at least 10 exams to see a five-attempt trend."
    val trendDateFormat = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()) }
    val today = java.time.LocalDate.now(ZoneId.systemDefault())
    val dailyByDate = dailyReviews.associateBy { it.dayKey }
    val trendDays = (13 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        date to dailyByDate[date.toString()]
    }
    val activeDays = trendDays.count { ( _, row) -> (row?.totalReviews ?: 0) > 0 }
    var streak = 0
    var streakCursor = if ((dailyByDate[today.toString()]?.totalReviews ?: 0) > 0) today else today.minusDays(1)
    while (streakCursor >= today.minusDays(13) && (dailyByDate[streakCursor.toString()]?.totalReviews ?: 0) > 0) {
        streak++; streakCursor = streakCursor.minusDays(1)
    }
    val examBandRows = listOf(
        "0–39%" to "${examStats.band0To39} attempt(s)",
        "40–59%" to "${examStats.band40To59} attempt(s)",
        "60–79%" to "${examStats.band60To79} attempt(s)",
        "80–100%" to "${examStats.band80To100} attempt(s)"
    )

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Progress", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Analytics are calculated from recorded reviews, not sample data.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { ProgressStat("Due now", due.toString(), Modifier.weight(1f)); ProgressStat("Total reviews", coreStats.totalReviews.toString(), Modifier.weight(1f)) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { ProgressStat("Accuracy", "$accuracy%", Modifier.weight(1f)); ProgressStat("30-day accuracy", "$recentAccuracy%", Modifier.weight(1f)) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { ProgressStat("Reviews · 7 days", lastSevenDays.toString(), Modifier.weight(1f)); ProgressStat("Active review days", coreStats.activeReviewDays.toString(), Modifier.weight(1f)) }
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Daily review activity · 14 days", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$activeDays/14 active days • $streak-day current streak", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                trendDays.forEachIndexed { dayIndex, (date, row) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(date.format(trendDateFormat), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                        val total = row?.totalReviews ?: 0
                        val scored = row?.scoredReviews ?: 0
                        val correct = row?.correctReviews ?: 0
                        val accuracyLabel = if (scored == 0) "" else " • ${correct * 100 / scored}% accuracy"
                        Text("$total review(s)$accuracyLabel", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (dayIndex != trendDays.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { ProgressStat("Saved exams", examStats.attemptCount.toString(), Modifier.weight(1f)); ProgressStat("Average exam score", "$averageExamScore%", Modifier.weight(1f)) }
        val examAccuracy = if (examResponseStats.scored == 0) 0 else examResponseStats.correct * 100 / examResponseStats.scored
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { ProgressStat("Exam response accuracy", "$examAccuracy%", Modifier.weight(1f)); ProgressStat("Scored exam responses", examResponseStats.scored.toString(), Modifier.weight(1f)) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { ProgressStat("Best exam", "$bestExamScore%", Modifier.weight(1f)); ProgressStat("Median exam", "$medianExamScore%", Modifier.weight(1f)) }
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Exam performance trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(examTrendLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
        ProgressListCard("Exam score distribution", examBandRows, "Complete an exam to build your score distribution.")
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Learning status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("New: $newCount"); Text("Learning / relearning: $learning"); Text("FSRS stability 21+ days: $mastered")
                Text("Questions in library: ${coreStats.questionCount}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
        ProgressListCard("Accuracy by question type", typeAccuracy.map { it.label to "${if (it.scored == 0) 0 else it.correct * 100 / it.scored}% (${it.correct}/${it.scored} correct)" }, "No scored reviews available by question type yet.")
        ProgressListCard("Topics with most incorrect answers", weakTopics.map { it.label to "${it.count} incorrect" }, "No incorrect answers recorded yet.")
        ProgressListCard("Subjects with most recorded mistakes", weakSubjects.map { it.label to "${it.count} incorrect" }, "No subject-level mistakes recorded yet.")
        ProgressListCard("Chapters with most recorded mistakes", weakChapters.map { it.label to "${it.count} incorrect" }, "No chapter-level mistakes recorded yet.")
        ProgressListCard("Mistake categories", mistakes.map { it.label to "${it.count} times" }, "Mistake categories appear here when you classify an incorrect answer.")
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Exam history", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (recentExamAttempts.isEmpty()) Text("Completed exams will appear here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                else {
                    Text("Best score: $bestExamScore% • ${examStats.attemptCount} saved attempt(s)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    recentExamAttempts.forEachIndexed { index, attempt ->
                        Column(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable {
                            if (expandedAttemptId == attempt.id) {
                                expandedAttemptId = null
                            } else {
                                expandedAttemptId = attempt.id
                                if (expandedAttemptItems?.first != attempt.id && loadedAttemptItemsId != attempt.id) {
                                    expandedAttemptItems = null
                                    loadedAttemptItemsId = null
                                    progressScope.launch {
                                        val payload = runCatching { onLoadExamAttemptItems(attempt.id) }.getOrNull()
                                        if (expandedAttemptId == attempt.id) {
                                            loadedAttemptItemsId = attempt.id
                                            if (payload != null) expandedAttemptItems = attempt.id to payload
                                        }
                                    }
                                }
                            }
                        }.semantics {
                            role = Role.Button
                            contentDescription = "Exam attempt ${index + 1}, ${attempt.scorePercent.toInt()} percent"
                            stateDescription = if (expandedAttemptId == attempt.id) "Details expanded" else "Details collapsed"
                        }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${attempt.scorePercent.toInt()}% • ${"%.2f".format(attempt.earnedPoints)} / ${"%.2f".format(attempt.possiblePoints)} points", fontWeight = FontWeight.SemiBold)
                            Text("${attempt.answeredCount}/${attempt.questionCount} answered • ${attempt.durationSeconds / 60}m ${attempt.durationSeconds % 60}s • ${formatReviewDate(attempt.completedAt)} • ${if (expandedAttemptId == attempt.id) "Hide details" else "View details"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (expandedAttemptId == attempt.id) {
                                val detailJson = expandedAttemptItems?.takeIf { it.first == attempt.id }?.second
                                if (detailJson == null && loadedAttemptItemsId != attempt.id) {
                                    Text("Loading exam details…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                } else if (detailJson == null) {
                                    Text("Saved exam details are unavailable.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                val savedItems = runCatching { JSONArray(detailJson ?: "[]") }.getOrDefault(JSONArray())
                                for (itemIndex in 0 until savedItems.length()) {
                                    val item = savedItems.optJSONObject(itemIndex) ?: continue
                                    Column(Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("${item.optInt("position", itemIndex + 1)}. ${item.optString("prompt", "Question")}", fontWeight = FontWeight.Medium)
                                        Text("${"%.2f".format(item.optDouble("earnedPoints", 0.0))} / ${"%.2f".format(item.optDouble("possiblePoints", 0.0))} pts${if (item.optBoolean("marked")) " • Marked" else ""}", style = MaterialTheme.typography.bodySmall)
                                        val response = item.optString("response")
                                        if (response.isNotBlank()) Text("Your answer: $response", style = MaterialTheme.typography.bodySmall)
                                        val expected = item.optString("correctAnswer")
                                        if (expected.isNotBlank()) Text("Expected: $expected", style = MaterialTheme.typography.bodySmall)
                                        val historyType = item.optString("questionType")
                                        val persistedStatus = item.optString("answerStatus").takeIf { it in ExamResponseStatusRules.Status.values().map { status -> status.name } }
                                        val savedStatus = persistedStatus ?: ExamResponseStatusRules.status(
                                            historyType, item.optString("correctAnswerEncoded"), item.optString("optionsJson", "[]"),
                                            item.optString("responseEncoded")
                                        ).name
                                        val statusLabel = when (savedStatus) {
                                            ExamResponseStatusRules.Status.CORRECT.name -> "Correct"
                                            ExamResponseStatusRules.Status.INCORRECT.name -> "Incorrect"
                                            else -> "Unanswered"
                                        }
                                        if (persistedStatus != null || historyType in setOf("Multi-select", "Matching", "Ordering", "Image Occlusion")) {
                                            Text("Answer status: $statusLabel", style = MaterialTheme.typography.labelMedium,
                                                color = if (savedStatus == ExamResponseStatusRules.Status.CORRECT.name) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (historyType == "Numerical") {
                                            val numericalSnapshot = item.optJSONObject("numericalAttempt")
                                            if (numericalSnapshot != null && ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(numericalSnapshot)) {
                                                val values = numericalSnapshot.optJSONObject("values") ?: JSONObject()
                                                Text("Generated attempt values", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                values.keys().asSequence().sorted().forEach { variable ->
                                                    Text("$variable = ${values.optDouble(variable)}", style = MaterialTheme.typography.bodySmall)
                                                }
                                                Text("Generated expected result: ${numericalSnapshot.optString("answerDisplay")}", style = MaterialTheme.typography.bodySmall)
                                                val savedExplanation = numericalSnapshot.optString("explanation")
                                                if (savedExplanation.isNotBlank()) Text("Generated explanation: $savedExplanation", style = MaterialTheme.typography.bodySmall)
                                            } else if (item.opt("numericalAttemptSeed") != null && item.opt("numericalAttemptSeed") != JSONObject.NULL) {
                                                Text("Legacy Numerical attempt: seed ${item.optLong("numericalAttemptSeed")}; full generated values were not saved.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        if (historyType == "Image Occlusion") {
                                            val savedRegions = runCatching { JSONArray(item.optString("optionsJson", "[]")) }.getOrDefault(JSONArray())
                                            val savedResponse = ImageOcclusionRules.decodeResponse(item.optString("responseEncoded"))
                                            val savedCorrect = ImageOcclusionRules.decodeResponse(item.optString("correctAnswerEncoded"))
                                            val regionResults = ImageOcclusionRules.gradeRegions(item.optString("optionsJson", "[]"), item.optString("responseEncoded"))
                                            Text("Diagram labels", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            for (regionIndex in 0 until savedRegions.length()) {
                                                val region = savedRegions.optJSONObject(regionIndex) ?: continue
                                                val regionId = region.optString("id")
                                                val userLabel = savedResponse[regionId].orEmpty()
                                                val correctLabel = savedCorrect[regionId].orEmpty()
                                                val regionStatus = regionResults.getOrNull(regionIndex)?.status
                                                val isCorrect = regionStatus == ImageOcclusionRules.RegionStatus.CORRECT
                                                val status = when (regionStatus) {
                                                    ImageOcclusionRules.RegionStatus.UNANSWERED -> "Unanswered"
                                                    ImageOcclusionRules.RegionStatus.CORRECT -> "Correct"
                                                    ImageOcclusionRules.RegionStatus.INCORRECT -> "Incorrect"
                                                    null -> "Unavailable"
                                                }
                                                Text(
                                                    "${regionIndex + 1}. ${region.optString("label")} ($regionId) — $status",
                                                    fontWeight = FontWeight.Medium,
                                                    color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text("Your label: ${userLabel.ifBlank { "Not answered" }}", style = MaterialTheme.typography.bodySmall)
                                                Text("Correct label: ${correctLabel.ifBlank { "Unavailable in saved attempt" }}", style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                        val savedNumericalChoices = item.optJSONObject("numericalAttempt")?.optJSONArray("choices")
                                        val generatedOptions = savedNumericalChoices?.takeIf { it.length() > 0 }
                                            ?: item.optJSONArray("generatedNumericalOptions")
                                        if (historyType != "Image Occlusion" && generatedOptions != null && generatedOptions.length() > 0) {
                                            Text("Generated numerical choices", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            for (optionIndex in 0 until generatedOptions.length()) {
                                                val option = generatedOptions.optJSONObject(optionIndex) ?: continue
                                                val label = option.optString("label")
                                                val isCorrect = option.optBoolean("correct")
                                                val isSelected = response == label
                                                val marker = when {
                                                    isCorrect && isSelected -> "✓ Correct • Your choice"
                                                    isCorrect -> "✓ Correct answer"
                                                    isSelected -> "✗ Your choice"
                                                    else -> "•"
                                                }
                                                Text("$marker  $label", style = MaterialTheme.typography.bodySmall,
                                                    color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        } else if (historyType != "Image Occlusion") {
                                            val savedOptions = runCatching { JSONArray(item.optString("optionsJson", "[]")) }.getOrDefault(JSONArray())
                                        val questionType = item.optString("questionType")
                                        val isMultiSelect = questionType == "Multi-select"
                                        val isMatching = questionType == "Matching"
                                        val isOrdering = questionType == "Ordering"
                                        // Saved Matching/Ordering responses are self-contained. Render them even
                                        // when a legacy attempt did not persist its optional choices array.
                                        if (isMatching) {
                                            val expectedPairs = MatchingOrderingRules.decodePairs(item.optString("correctAnswerEncoded"))
                                            val responsePairs = MatchingOrderingRules.decodePairs(item.optString("responseEncoded"))
                                            expectedPairs.forEach { (left, right) -> Text("$left → ${responsePairs[left] ?: "Not matched"} (expected: $right)", style = MaterialTheme.typography.bodySmall) }
                                        } else if (isOrdering) {
                                            Text("Your sequence: ${MatchingOrderingRules.decodeOrder(item.optString("responseEncoded")).joinToString(" → ").ifBlank { "Not answered" }}", style = MaterialTheme.typography.bodySmall)
                                            Text("Expected sequence: ${MatchingOrderingRules.decodeOrder(item.optString("correctAnswerEncoded")).joinToString(" → ")}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (savedOptions.length() > 0) {
                                            Text("Choices", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            val correctSet = if (isMultiSelect) MultiSelectRules.decode(item.optString("correctAnswerEncoded")).ifEmpty { expected.split("; ").filter { it.isNotBlank() }.toSet() } else emptySet()
                                            val selectedSet = if (isMultiSelect) MultiSelectRules.decode(item.optString("responseEncoded")).ifEmpty { response.split("; ").filter { it.isNotBlank() }.toSet() } else emptySet()
                                            if (!isMatching && !isOrdering) for (optionIndex in 0 until savedOptions.length()) {
                                                    val label = savedOptions.optString(optionIndex)
                                                    val isCorrect = if (isMultiSelect) label in correctSet else label == expected
                                                    val isSelected = if (isMultiSelect) label in selectedSet else response == label
                                                    val marker = when {
                                                        isCorrect && isSelected -> "✓ Correct • Your choice"
                                                        isCorrect -> "✓ Correct answer"
                                                        isSelected -> "✗ Your choice"
                                                        else -> "•"
                                                    }
                                                    Text("$marker  $label", style = MaterialTheme.typography.bodySmall,
                                                        color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                        val savedParts = item.optJSONArray("parts") ?: JSONArray()
                                        for (partIndex in 0 until savedParts.length()) {
                                            val part = savedParts.optJSONObject(partIndex) ?: continue
                                            val manualMarked = part.optBoolean("manualMarked")
                                            val partStatus = part.optString("status").takeIf { it.isNotBlank() } ?: "Unavailable"
                                            val automatic = part.optDouble("automaticPoints", 0.0)
                                            val awarded = part.optDouble("awardedPoints", 0.0)
                                            val possible = part.optDouble("possiblePoints", 0.0)
                                            Text("• ${part.optString("prompt")}: $partStatus — ${"%.2f".format(awarded)}/${"%.2f".format(possible)} pts${if (manualMarked) " (manual award; automatic ${"%.2f".format(automatic)})" else ""}", style = MaterialTheme.typography.bodySmall)
                                            Text("Your answer: ${part.optString("response").ifBlank { "(blank)" }} • Expected: ${part.optString("correctAnswer")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                        if (index != recentExamAttempts.lastIndex) HorizontalDivider()
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Recent reviews", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (recentReviews.isEmpty()) Text("No review history yet. Complete a study session to start tracking progress.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                else recentReviews.forEachIndexed { index, log ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(log.prompt ?: "Question no longer in library", maxLines = 2, fontWeight = FontWeight.Medium)
                        Text("${log.rating} • ${log.reviewMode} • ${formatReviewDate(log.reviewedAt)}${if (log.mistakeCategory.isNotBlank()) " • ${log.mistakeCategory}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (index != recentReviews.lastIndex) HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun ProgressStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProgressListCard(title: String, rows: List<Pair<String, String>>, emptyText: String) {
    Card(shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (rows.isEmpty()) Text(emptyText, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else rows.forEach { (label, value) -> Row(verticalAlignment = Alignment.CenterVertically) { Text(label, modifier = Modifier.weight(1f)); Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) } }
        }
    }
}

@Composable
private fun StudyEmptyState(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun formatReviewDate(timestamp: Long): String = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(timestamp))
