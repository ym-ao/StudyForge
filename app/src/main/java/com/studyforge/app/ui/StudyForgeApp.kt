package com.studyforge.app.ui

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.ImportExport
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.flowOf
import androidx.lifecycle.viewmodel.compose.viewModel
import com.studyforge.app.viewmodel.LibraryViewModel
import com.studyforge.app.viewmodel.LibraryViewModelFactory
import com.studyforge.app.data.QuestionRepository
import com.studyforge.app.data.QuestionFormatRegistry
import com.studyforge.app.data.BackupQuestionIdentityRules
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.room.withTransaction
import com.studyforge.app.data.CollectionEntity
import com.studyforge.app.data.CollectionMembershipRules
import com.studyforge.app.data.QuestionCollectionCrossRef
import com.studyforge.app.data.QuestionEntity
import com.studyforge.app.data.QuestionContentIdentity
import com.studyforge.app.data.QuestionTableExportRow
import com.studyforge.app.data.LibraryFilterCriteria
import com.studyforge.app.data.SavedFilterPresetEntity
import com.studyforge.app.data.TagEntity
import com.studyforge.app.data.QuestionContentBlockEntity
import com.studyforge.app.data.QuestionPartEntity
import com.studyforge.app.data.NumericalTemplateCodec
import com.studyforge.app.data.QuestionAuthoringRules
import com.studyforge.app.data.QuestionTypeSwitchRules
import com.studyforge.app.data.MediaImportRules
import com.studyforge.app.data.StudySessionPresetEntity
import com.studyforge.app.data.StudySessionCollectionRules
import com.studyforge.app.data.BackupCollectionIdentityRules
import com.studyforge.app.data.BackupCollectionLinkRules
import com.studyforge.app.data.BackupReviewLogRules
import com.studyforge.app.data.BackupExamAttemptRules
import com.studyforge.app.data.BackupQuestionVersionRules
import com.studyforge.app.data.BackupPresetIdentityRules
import com.studyforge.app.data.BackupPresetCollectionRules
import com.studyforge.app.data.DerivationRules
import com.studyforge.app.data.TagText
import com.studyforge.app.data.TextFormattingRules
import com.studyforge.app.data.QuestionInterchange
import com.studyforge.app.data.QuestionPackCodec
import com.studyforge.app.data.ClozeRules
import com.studyforge.app.data.MultiSelectRules
import com.studyforge.app.data.MatchingOrderingRules
import com.studyforge.app.data.ImageOcclusionRules
import com.studyforge.app.data.ManualScheduleRules
import com.studyforge.app.data.QuestionVersionEntity
import com.studyforge.app.data.QuestionVersionRules
import com.studyforge.app.data.ReviewLogEntity
import com.studyforge.app.data.StudySettingsEntity
import com.studyforge.app.data.ExamAttemptEntity
import com.studyforge.app.data.ExamAttemptSnapshotRules
import com.studyforge.app.data.BackupAdvancedIntegrityRules
import com.studyforge.app.data.recordGradedReview
import com.studyforge.app.data.StudyDatabase
import com.studyforge.app.data.StudyDao
import com.studyforge.app.data.HomeDashboardStats
import com.studyforge.app.data.ProgressCoreStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private data class PendingTableImport(val uri: Uri, val anki: Boolean, val preview: QuestionInterchange.ImportPreview)
private data class TableImportResult(val imported: Int, val updated: Int, val skipped: Int, val issues: List<QuestionInterchange.ImportIssue>)
private data class PendingQuestionPack(val preview: QuestionPackCodec.Preview)

/** Builds content-version snapshots for a bulk selection without per-question DAO reads/writes. */
/** Applies a tag transformation in bounded keyset pages while the caller owns the transaction. */
private suspend fun updateQuestionsUsingTagInBatches(
    dao: StudyDao,
    tag: String,
    updatedAt: Long,
    transform: (String, String) -> String
): Int {
    var afterId = ""
    var changedCount = 0
    while (true) {
        val page = dao.getQuestionsUsingTagAfter(tag, afterId, 300)
        if (page.isEmpty()) break
        val changed = page.mapNotNull { question ->
            val updatedTags = transform(question.tagsCsv, tag)
            if (updatedTags != question.tagsCsv) question.copy(tagsCsv = updatedTags, updatedAt = updatedAt) else null
        }
        if (changed.isNotEmpty()) {
            dao.upsertQuestions(changed)
            changedCount += changed.size
        }
        afterId = page.last().id
    }
    return changedCount
}

private suspend fun createBulkQuestionVersions(
    dao: StudyDao,
    questions: List<QuestionEntity>,
    savedAt: Long
): List<QuestionVersionEntity> {
    if (questions.isEmpty()) return emptyList()
    val blocksByQuestion = mutableMapOf<String, MutableList<QuestionContentBlockEntity>>()
    val partsByQuestion = mutableMapOf<String, MutableList<QuestionPartEntity>>()
    val linksByQuestion = mutableMapOf<String, MutableList<String>>()
    val nextVersions = mutableMapOf<String, Int>()
    questions.map { it.id }.distinct().chunked(900).forEach { ids ->
        dao.getContentBlocksForQuestions(ids).forEach { blocksByQuestion.getOrPut(it.questionId) { mutableListOf() }.add(it) }
        dao.getQuestionPartsForQuestions(ids).forEach { partsByQuestion.getOrPut(it.questionId) { mutableListOf() }.add(it) }
        dao.getLinksForQuestions(ids).forEach { linksByQuestion.getOrPut(it.questionId) { mutableListOf() }.add(it.collectionId) }
        dao.getNextQuestionVersionNumbers(ids).forEach { nextVersions[it.questionId] = it.nextVersion }
    }
    return questions.map { question ->
        QuestionVersionEntity(
            id = UUID.randomUUID().toString(), questionId = question.id,
            versionNumber = nextVersions[question.id] ?: 1, savedAt = savedAt,
            snapshotJson = QuestionVersionRules.createSnapshot(
                question,
                blocksByQuestion[question.id].orEmpty().sortedBy { it.position },
                partsByQuestion[question.id].orEmpty().sortedBy { it.position },
                linksByQuestion[question.id].orEmpty().distinct()
            )
        ).also { nextVersions[question.id] = it.versionNumber + 1 }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyForgeApp(
    database: StudyDatabase,
    themeMode: String = "System",
    onThemeModeChange: (String) -> Unit = {}
) {
    val dao = database.dao()
    val questionRepository = remember(dao) { QuestionRepository(dao) }
    val studyLogRepository = remember(dao) { com.studyforge.app.data.StudyLogRepository(dao, database) }
    val libraryViewModel: LibraryViewModel = viewModel(factory = LibraryViewModelFactory(questionRepository))
    val appContext = LocalContext.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var editorOpen by rememberSaveable { mutableStateOf(false) }
    var editorInitialType by rememberSaveable { mutableStateOf("Flashcard") }
    val aggregateClock = System.currentTimeMillis()
    val homeStatsFlow = remember(selectedTab, dao, aggregateClock / 60_000L) {
        if (selectedTab == 0) dao.observeHomeDashboardStats(aggregateClock)
        else flowOf(HomeDashboardStats(0, 0, 0, 0))
    }
    val homeStats by homeStatsFlow.collectAsState(initial = HomeDashboardStats(0, 0, 0, 0))
    val progressStatsFlow = remember(selectedTab, dao, aggregateClock / 60_000L) {
        if (selectedTab == 5) dao.observeProgressCoreStats(
            now = aggregateClock,
            thirtyDayCutoff = aggregateClock - 30L * 24L * 60L * 60L * 1000L,
            sevenDayCutoff = aggregateClock - 7L * 24L * 60L * 60L * 1000L
        ) else flowOf(ProgressCoreStats(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
    }
    val progressStats by progressStatsFlow.collectAsState(initial = ProgressCoreStats(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
    val collectionsFlow = remember(selectedTab, editorOpen, dao) {
        if (selectedTab in 1..3 || selectedTab == 8 || editorOpen) dao.observeCollections() else flowOf(emptyList())
    }
    val collections by collectionsFlow.collectAsState(initial = emptyList())
    val localCalendar = remember(aggregateClock / 60_000L) { java.util.Calendar.getInstance().apply {
        timeInMillis = aggregateClock; set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis }
    val dailyQuotaStatsFlow = remember(selectedTab, dao, localCalendar) {
        if (selectedTab == 3) dao.observeStudyDailyQuotaStats(localCalendar)
        else flowOf(com.studyforge.app.data.StudyDailyQuotaStats(0, 0))
    }
    val dailyQuotaStats by dailyQuotaStatsFlow.collectAsState(initial = com.studyforge.app.data.StudyDailyQuotaStats(0, 0))
    val progressTypeAccuracyFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeProgressTypeAccuracy() else flowOf(emptyList()) }
    val progressTypeAccuracy by progressTypeAccuracyFlow.collectAsState(initial = emptyList())
    val progressWeakTopicsFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeProgressWeakTopics() else flowOf(emptyList()) }
    val progressWeakTopics by progressWeakTopicsFlow.collectAsState(initial = emptyList())
    val progressWeakSubjectsFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeProgressWeakSubjects() else flowOf(emptyList()) }
    val progressWeakSubjects by progressWeakSubjectsFlow.collectAsState(initial = emptyList())
    val progressWeakChaptersFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeProgressWeakChapters() else flowOf(emptyList()) }
    val progressWeakChapters by progressWeakChaptersFlow.collectAsState(initial = emptyList())
    val progressMistakesFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeProgressMistakeCategories() else flowOf(emptyList()) }
    val progressMistakes by progressMistakesFlow.collectAsState(initial = emptyList())
    val progressRecentReviewsFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeProgressRecentReviews() else flowOf(emptyList()) }
    val progressRecentReviews by progressRecentReviewsFlow.collectAsState(initial = emptyList())
    val progressDailyStart = remember(aggregateClock / 60_000L) { java.time.LocalDate.now().minusDays(13).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() }
    val progressDailyReviewsFlow = remember(selectedTab, dao, progressDailyStart) { if (selectedTab == 5) dao.observeProgressDailyReviews(progressDailyStart) else flowOf(emptyList()) }
    val progressDailyReviews by progressDailyReviewsFlow.collectAsState(initial = emptyList())
    val progressExamStatsFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeProgressExamStats() else flowOf(com.studyforge.app.data.ProgressExamStats(0, 0.0, 0.0, 0.0, null, 0, 0, 0, 0)) }
    val progressExamStats by progressExamStatsFlow.collectAsState(initial = com.studyforge.app.data.ProgressExamStats(0, 0.0, 0.0, 0.0, null, 0, 0, 0, 0))
    val progressExamResponseStatsFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeProgressExamResponseStats() else flowOf(com.studyforge.app.data.ProgressExamResponseStats(0, 0)) }
    val progressExamResponseStats by progressExamResponseStatsFlow.collectAsState(initial = com.studyforge.app.data.ProgressExamResponseStats(0, 0))
    val recentExamAttemptsFlow = remember(selectedTab, dao) { if (selectedTab == 5) dao.observeRecentExamAttempts() else flowOf(emptyList()) }
    val recentExamAttempts by recentExamAttemptsFlow.collectAsState(initial = emptyList())
    val unreadStudyFailureCount by dao.observeUnreadStudyFailureCount().collectAsState(initial = 0)
    val savedFilterPresetsFlow = remember(selectedTab, dao) {
        if (selectedTab == 1) dao.observeSavedFilterPresets() else flowOf(emptyList())
    }
    val savedFilterPresets by savedFilterPresetsFlow.collectAsState(initial = emptyList())
    val tagsFlow = remember(selectedTab, dao) {
        if (selectedTab == 1) dao.observeTags() else flowOf(emptyList())
    }
    val tags by tagsFlow.collectAsState(initial = emptyList())
    val studySessionPresetsFlow = remember(selectedTab, dao) {
        if (selectedTab == 3) dao.observeStudySessionPresets() else flowOf(emptyList())
    }
    val studySessionPresets by studySessionPresetsFlow.collectAsState(initial = emptyList())
    val studyTopicsFlow = remember(selectedTab, dao) {
        if (selectedTab == 3) dao.observeStudyTopics() else flowOf(emptyList())
    }
    val studyTopics by studyTopicsFlow.collectAsState(initial = emptyList())
    val questionTagNamesFlow = remember(selectedTab, dao) {
        if (selectedTab == 1) dao.observeQuestionTagNames() else flowOf(emptyList())
    }
    val questionTagNames by questionTagNamesFlow.collectAsState(initial = emptyList())
    LaunchedEffect(questionTagNames) {
        val discovered = questionTagNames.map { name -> TagEntity(id = name.lowercase(), name = name) }
        if (discovered.isNotEmpty()) dao.upsertTags(discovered)
    }
    val storedSettings by dao.observeSettings().collectAsState(initial = null)
    val studySettings = storedSettings ?: StudySettingsEntity.DEFAULT
    LaunchedEffect(Unit) {
        if (dao.getSettings() == null) dao.upsertSettings(StudySettingsEntity.DEFAULT)
    }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var pendingTableImport by remember { mutableStateOf<PendingTableImport?>(null) }
    var pendingQuestionPack by remember { mutableStateOf<PendingQuestionPack?>(null) }
    var retryQuestionId by rememberSaveable { mutableStateOf<String?>(null) }
    var studySection by rememberSaveable { mutableStateOf("Review") }
    var studyQuestionTypeFilter by rememberSaveable { mutableStateOf("All") }
    var appNavigationExpanded by remember { mutableStateOf(false) }
    var editorId by rememberSaveable { mutableStateOf<String?>(null) }
    var editorQuestion by remember { mutableStateOf<QuestionEntity?>(null) }
    val questionVersionsFlow = remember(editorOpen, editorId, dao) {
        editorId?.takeIf { editorOpen }?.let(dao::observeQuestionVersions) ?: flowOf(emptyList())
    }
    val questionVersions by questionVersionsFlow.collectAsState(initial = emptyList())
    LaunchedEffect(editorOpen, editorId) {
        editorQuestion = null
        if (editorOpen && editorId != null) editorQuestion = dao.getQuestion(editorId!!)
    }
    var editorSessionKey by rememberSaveable { mutableIntStateOf(0) }
    var editorCollectionIds by remember { mutableStateOf(emptyList<String>()) }
    var editorContentBlocks by remember { mutableStateOf(emptyList<QuestionContentBlockEntity>()) }
    var editorQuestionParts by remember { mutableStateOf(emptyList<QuestionPartEntity>()) }

    if (editorOpen) {
        val current = editorQuestion
        if (editorId != null && current == null) {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Loading question…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else key(editorSessionKey) {
        QuestionEditor(
            initial = current,
            initialType = editorInitialType,
            initialCollectionIds = editorCollectionIds,
            initialContentBlocks = editorContentBlocks,
            initialQuestionParts = editorQuestionParts,
            versions = questionVersions,
            collections = collections,
            onBack = { editorOpen = false; editorId = null },
            onRestoreVersion = { version -> scope.launch {
                try {
                val currentQuestion = dao.getQuestion(version.questionId)
                if (currentQuestion != null) {
                    val validationIssue = QuestionVersionRules.validateSnapshot(version.snapshotJson, currentQuestion.id)
                    require(validationIssue == null) { validationIssue ?: "This saved version is invalid" }
                    val snapshot = QuestionVersionRules.restore(version.snapshotJson, currentQuestion)
                    database.withTransaction {
                        val currentBlocks = dao.getContentBlocks(currentQuestion.id)
                        val currentParts = dao.getQuestionParts(currentQuestion.id)
                        val currentCollections = dao.getCollectionIds(currentQuestion.id)
                        dao.insertQuestionVersion(QuestionVersionEntity(
                            id = UUID.randomUUID().toString(), questionId = currentQuestion.id,
                            versionNumber = dao.nextQuestionVersion(currentQuestion.id), savedAt = System.currentTimeMillis(),
                            snapshotJson = QuestionVersionRules.createSnapshot(currentQuestion, currentBlocks, currentParts, currentCollections)
                        ))
                        dao.upsertQuestion(snapshot.question)
                        dao.deleteContentBlocks(snapshot.question.id); dao.deleteQuestionParts(snapshot.question.id)
                        if (snapshot.contentBlocks.isNotEmpty()) dao.upsertContentBlocks(snapshot.contentBlocks)
                        if (snapshot.parts.isNotEmpty()) dao.upsertQuestionParts(snapshot.parts)
                        dao.clearQuestionCollections(snapshot.question.id)
                        val requestedCollectionIds = snapshot.collectionIds.distinct()
                        val validIds = requestedCollectionIds.chunked(900).flatMap { dao.getExistingCollectionIds(it) }.toSet()
                        val safeIds = requestedCollectionIds.filter { it in validIds }
                        if (safeIds.isNotEmpty()) dao.insertLinks(safeIds.map { QuestionCollectionCrossRef(snapshot.question.id, it) })
                    }
                    // The transaction deliberately drops links to collections that no
                    // longer exist. Keep editor state aligned with the committed rows.
                    val restoredCollectionIds = snapshot.collectionIds.distinct().chunked(900)
                        .flatMap { dao.getExistingCollectionIds(it) }.toSet()
                    editorCollectionIds = snapshot.collectionIds.distinct().filter { it in restoredCollectionIds }
                    editorContentBlocks = snapshot.contentBlocks
                    editorQuestionParts = snapshot.parts
                    editorSessionKey += 1
                    snackbar.showSnackbar("Version ${version.versionNumber} restored; review history and scheduling preserved")
                }
                } catch (e: Exception) {
                    snackbar.showSnackbar("Version restore failed: ${e.message ?: "invalid saved version"}")
                }
            } },
            onSave = { question, selectedCollections, contentBlocks, questionParts ->
                scope.launch {
                    try {
                        database.withTransaction {
                            val requestedCollectionIds = selectedCollections.distinct()
                            val validCollectionIds = requestedCollectionIds.chunked(900).flatMap { dao.getExistingCollectionIds(it) }.toSet()
                            val safeSelectedCollections = requestedCollectionIds.filter { it in validCollectionIds }
                            val old = dao.getQuestion(question.id)
                            if (old != null) {
                                val oldBlocks = dao.getContentBlocks(question.id)
                                val oldParts = dao.getQuestionParts(question.id)
                                val oldCollectionIds = dao.getCollectionIds(question.id)
                                val changed = old.copy(updatedAt = question.updatedAt) != question || oldBlocks != contentBlocks || oldParts != questionParts || oldCollectionIds.toSet() != safeSelectedCollections.toSet()
                                if (changed) {
                                    dao.insertQuestionVersion(QuestionVersionEntity(
                                        id = UUID.randomUUID().toString(), questionId = question.id,
                                        versionNumber = dao.nextQuestionVersion(question.id), savedAt = System.currentTimeMillis(),
                                        snapshotJson = QuestionVersionRules.createSnapshot(old, oldBlocks, oldParts, oldCollectionIds)
                                    ))
                                }
                            }
                            dao.upsertQuestion(question)
                            dao.deleteContentBlocks(question.id)
                            dao.deleteQuestionParts(question.id)
                            val normalizedBlocks = QuestionAuthoringRules.normalizeBlocks(question.id, contentBlocks)
                            val normalizedParts = QuestionAuthoringRules.normalizeParts(question.id, questionParts)
                            if (normalizedBlocks.isNotEmpty()) dao.upsertContentBlocks(normalizedBlocks)
                            if (normalizedParts.isNotEmpty()) dao.upsertQuestionParts(normalizedParts)
                            dao.clearQuestionCollections(question.id)
                            if (safeSelectedCollections.isNotEmpty()) {
                                dao.insertLinks(safeSelectedCollections.map { QuestionCollectionCrossRef(question.id, it) })
                            }
                        }
                        editorOpen = false
                        editorId = null
                        snackbar.showSnackbar("Question saved to your library")
                    } catch (error: Exception) {
                        snackbar.showSnackbar("Could not save question: ${error.message ?: "database error"}")
                    }
                }
            }
        )
        }
        return
    }

    // All app destinations live in a three-dot overflow menu. The menu overlays
    // the page instead of reserving a permanent rail or bottom-navigation strip.
    val appDestinations = listOf(
        "Home" to 0,
        "Library" to 1,
        "Folders" to 2,
        "Review" to 3,
        "Numerical Practice" to 3,
        "Image Occlusion" to 8,
        "Backup" to 4,
        "Stats" to 5,
        "Settings" to 6,
        "Log" to 7
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (selectedTab != 3) {
                TopAppBar(
                    title = {
                        Text(
                            when (selectedTab) {
                                0 -> "StudyForge"
                                1 -> "Library"
                                2 -> "Folders"
                                4 -> "Backup"
                                5 -> "Stats"
                                6 -> "Settings"
                                7 -> "Log"
                                8 -> "Image Occlusion"
                                else -> "StudyForge"
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { appNavigationExpanded = true }) {
                                Box {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Open app navigation")
                                    if (unreadStudyFailureCount > 0) Box(
                                        Modifier.align(Alignment.TopEnd).size(7.dp)
                                            .background(androidx.compose.ui.graphics.Color(0xFFD32F2F), androidx.compose.foundation.shape.CircleShape)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = appNavigationExpanded,
                                onDismissRequest = { appNavigationExpanded = false }
                            ) {
                                appDestinations.forEach { (label, destination) ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(label)
                                                if (label == "Log" && unreadStudyFailureCount > 0) Box(
                                                    Modifier.size(7.dp).background(androidx.compose.ui.graphics.Color(0xFFD32F2F), androidx.compose.foundation.shape.CircleShape)
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedTab = destination
                                            if (label != "Image Occlusion") studyQuestionTypeFilter = "All"
                                            if (label == "Review") studySection = "Review"
                                            if (label == "Numerical Practice") studySection = "Numerical Practice"
                                            if (label == "Image Occlusion") studySection = "Review"
                                            appNavigationExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(onClick = { editorInitialType = "Flashcard"; editorCollectionIds = emptyList(); editorContentBlocks = emptyList(); editorQuestionParts = emptyList(); editorId = null; editorSessionKey += 1; editorOpen = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add question")
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                when (selectedTab) {
                0 -> HomeScreen(
                    questionCount = homeStats.questionCount,
                    collectionCount = homeStats.collectionCount,
                    reviewCount = homeStats.reviewCount,
                    dueCount = homeStats.dueCount,
                    onAdd = { editorInitialType = "Flashcard"; editorCollectionIds = emptyList(); editorContentBlocks = emptyList(); editorQuestionParts = emptyList(); editorId = null; editorSessionKey += 1; editorOpen = true },
                    onLibrary = { selectedTab = 1 },
                    onStudy = { selectedTab = 3 }
                )
                1 -> PagedLibraryScreen(
                    viewModel = libraryViewModel,
                    savedFilterPresets = savedFilterPresets,
                    collections = collections,
                    tags = tags,
                    onSavePreset = { name, criteria ->
                        scope.launch {
                            val existing = dao.getSavedFilterPresetByName(name.trim())
                            dao.upsertSavedFilterPreset(SavedFilterPresetEntity.fromCriteria(
                                id = existing?.id ?: UUID.randomUUID().toString(), name = name.trim(), criteria = criteria,
                                createdAt = existing?.createdAt ?: System.currentTimeMillis(), updatedAt = System.currentTimeMillis()
                            ))
                            snackbar.showSnackbar(if (existing == null) "Filter preset saved" else "Filter preset updated")
                        }
                    },
                    onDeletePreset = { preset -> scope.launch { dao.deleteSavedFilterPreset(preset.id) } },
                    onAddTag = { name -> scope.launch { dao.upsertTag(TagEntity(name.lowercase(), name)); snackbar.showSnackbar("Tag added") } },
                    onRenameTag = { old, new -> scope.launch {
                        database.withTransaction {
                            val updatedAt = System.currentTimeMillis()
                            updateQuestionsUsingTagInBatches(dao, old, updatedAt) { tags, tag ->
                                TagText.rename(tags, tag, new)
                            }
                            dao.deleteTag(old.lowercase()); dao.upsertTag(TagEntity(new.lowercase(), new))
                        }
                        snackbar.showSnackbar("Tag renamed")
                    } },
                    onDeleteTag = { tag -> scope.launch {
                        database.withTransaction {
                            val updatedAt = System.currentTimeMillis()
                            updateQuestionsUsingTagInBatches(dao, tag.name, updatedAt) { tags, selectedTag ->
                                TagText.remove(tags, selectedTag)
                            }
                            dao.deleteTag(tag.id)
                        }
                        snackbar.showSnackbar("Tag deleted and removed from questions")
                    } },
                    onOpenQuestion = { id -> scope.launch {
                        val question = dao.getQuestion(id)
                        if (question != null) {
                            editorCollectionIds = dao.getCollectionIds(id)
                            editorContentBlocks = dao.getContentBlocks(id)
                            editorQuestionParts = dao.getQuestionParts(id)
                            editorId = id; editorSessionKey += 1; editorOpen = true
                        } else snackbar.showSnackbar("Question no longer exists")
                    } },
                    onDeleteQuestion = { id -> scope.launch { dao.deleteQuestion(id); snackbar.showSnackbar("Question deleted") } },
                    onScheduleQuestion = { id, action -> scope.launch {
                        val question = dao.getQuestion(id) ?: return@launch
                        val updated = when (action) {
                            "now" -> ManualScheduleRules.setDue(question, System.currentTimeMillis())
                            "week" -> ManualScheduleRules.setDue(question, System.currentTimeMillis() + 7L * 86_400_000L)
                            else -> ManualScheduleRules.reset(question)
                        }
                        dao.upsertQuestion(updated)
                        snackbar.showSnackbar(if (action == "reset") "Scheduling reset; review history retained" else "Question rescheduled")
                    } },
                    onBulkUpdate = { ids, status, difficulty -> scope.launch {
                        var updatedCount = 0
                        database.withTransaction {
                            val now = System.currentTimeMillis()
                            val currentQuestions = ids.distinct().chunked(900).flatMap { dao.getQuestionsByIds(it) }
                            val changedQuestions = currentQuestions.mapNotNull { current ->
                                val updated = current.copy(status = status ?: current.status, difficulty = difficulty ?: current.difficulty, updatedAt = now)
                                updated.takeIf { it.status != current.status || it.difficulty != current.difficulty }
                            }
                            if (changedQuestions.isNotEmpty()) {
                                dao.insertQuestionVersions(createBulkQuestionVersions(dao, changedQuestions, now))
                                dao.upsertQuestions(changedQuestions)
                                updatedCount = changedQuestions.size
                            }
                        }
                        snackbar.showSnackbar("Updated $updatedCount question(s)")
                    } },
                    onBulkTag = { ids, tagName, add -> scope.launch {
                        val normalized = tagName.trim()
                        if (normalized.isNotEmpty() && !normalized.contains(',')) {
                            var changedCount = 0
                            database.withTransaction {
                                val now = System.currentTimeMillis()
                                if (add) dao.upsertTag(TagEntity(normalized.lowercase(), normalized))
                                val currentQuestions = ids.distinct().chunked(900).flatMap { dao.getQuestionsByIds(it) }
                                val changedQuestions = currentQuestions.mapNotNull { current ->
                                    val updatedTags = if (add) TagText.add(current.tagsCsv, normalized) else TagText.remove(current.tagsCsv, normalized)
                                    if (updatedTags != current.tagsCsv) current.copy(tagsCsv = updatedTags, updatedAt = now) else null
                                }
                                if (changedQuestions.isNotEmpty()) {
                                    dao.insertQuestionVersions(createBulkQuestionVersions(dao, changedQuestions, now))
                                    dao.upsertQuestions(changedQuestions)
                                    changedCount = changedQuestions.size
                                }
                            }
                            snackbar.showSnackbar(if (add) "Tag added to $changedCount question(s)" else "Tag removed from $changedCount question(s)")
                        }
                    } },
                    onBulkCollection = { ids, collectionId, add -> scope.launch {
                        var changedCount = 0
                        try {
                            database.withTransaction {
                                if (dao.collectionExists(collectionId)) {
                                    val now = System.currentTimeMillis()
                                    val currentQuestions = ids.distinct().chunked(900).flatMap { dao.getQuestionsByIds(it) }
                                    val selectedIds = currentQuestions.map { it.id }
                                    val existingLinks = selectedIds.chunked(900).flatMap { dao.getLinksForQuestions(it) }
                                    val linksByQuestion = existingLinks.groupBy { it.questionId }
                                    // Validate only collection IDs referenced by these selected questions
                                    // plus the target. This avoids a full collections-table read while
                                    // ensuring stale links are not propagated by a bulk edit.
                                    val referencedCollectionIds = (existingLinks.map { it.collectionId } + collectionId).distinct()
                                    val validCollectionIds = referencedCollectionIds.chunked(900)
                                        .flatMap { dao.getExistingCollectionIds(it) }.toSet()
                                    val changes = currentQuestions.mapNotNull { current ->
                                        val oldIds = linksByQuestion[current.id].orEmpty().map { it.collectionId }
                                        val safeOldIds = CollectionMembershipRules.retainExisting(oldIds, validCollectionIds)
                                        val newIds = CollectionMembershipRules.update(safeOldIds, collectionId, add)
                                        if (newIds.toSet() != oldIds.toSet()) current to newIds else null
                                    }
                                    if (changes.isNotEmpty()) {
                                        val changedQuestions = changes.map { (question, _) -> question.copy(updatedAt = now) }
                                        dao.insertQuestionVersions(createBulkQuestionVersions(dao, changes.map { it.first }, now))
                                        val changedQuestionIds = changes.map { it.first.id }
                                        dao.clearQuestionCollectionsForQuestions(changedQuestionIds)
                                        dao.insertLinks(changes.flatMap { (question, memberships) ->
                                            memberships.map { QuestionCollectionCrossRef(question.id, it) }
                                        })
                                        dao.upsertQuestions(changedQuestions)
                                        changedCount = changes.size
                                    }
                                }
                            }
                        } catch (error: Exception) {
                            snackbar.showSnackbar("Collection update failed: ${error.message ?: "database error"}")
                            return@launch
                        }
                        snackbar.showSnackbar(if (add) "Added $changedCount question(s) to collection" else "Removed $changedCount question(s) from collection")
                    } },
                    onAddQuestion = { editorInitialType = "Flashcard"; editorCollectionIds = emptyList(); editorContentBlocks = emptyList(); editorQuestionParts = emptyList(); editorId = null; editorSessionKey += 1; editorOpen = true }
                )
                2 -> CollectionsScreen(
                    collections = collections,
                    onCreate = { name, description ->
                        scope.launch {
                            dao.upsertCollection(CollectionEntity(UUID.randomUUID().toString(), name.trim(), description.trim()))
                            snackbar.showSnackbar("Collection created")
                        }
                    },
                    onDelete = { collection -> scope.launch { dao.deleteCollectionAndDetachSavedSessions(collection.id) } }
                )
                3 -> StudyScreen(
                    topics = studyTopics,
                    studySection = studySection,
                    onStudySectionChange = { studySection = it },
                    createStudyQueueIds = { query, now -> questionRepository.createStudyQueueSnapshot(query, now) },
                    loadStudyQueueCards = { ids -> questionRepository.loadStudyQueueCards(ids) },
                    newReviewedToday = dailyQuotaStats.newReviewed,
                    reviewsToday = dailyQuotaStats.reviewCount,
                    loadContentBlocks = { questionIds -> dao.getContentBlocksForQuestions(questionIds) },
                    loadQuestionParts = { questionIds -> dao.getQuestionPartsForQuestions(questionIds) },
                    loadNumericalPracticeItems = {
                        val questions = dao.getNumericalQuestionRows(1000)
                        val blocks = questions.chunked(900).flatMap { chunk -> dao.getNumericalTemplateBlocksForQuestions(chunk.map { it.id }) }
                        val byQuestion = blocks.groupBy { it.questionId }
                        questions.mapNotNull { question ->
                            NumericalTemplateCodec.fromContentBlocks(question.id, byQuestion[question.id].orEmpty()).getOrNull()
                                ?.let { NumericalPracticeItem(question, it) }
                        }
                    },
                    onOpenNumericalQuestion = { id -> scope.launch {
                        val question = dao.getQuestion(id)
                        if (question != null && question.type.equals("Numerical", ignoreCase = true)) {
                            editorCollectionIds = dao.getCollectionIds(id)
                            editorContentBlocks = dao.getContentBlocks(id)
                            editorQuestionParts = dao.getQuestionParts(id)
                            editorId = id; editorSessionKey += 1; editorOpen = true
                        } else snackbar.showSnackbar("Numerical question no longer exists")
                    } },
                    sessionPresets = studySessionPresets,
                    collections = collections,
                    settings = studySettings,
                    onSaveSessionPreset = { preset -> scope.launch { dao.upsertStudySessionPreset(preset); snackbar.showSnackbar("Study session saved") } },
                    onDeleteSessionPreset = { preset -> scope.launch { dao.deleteStudySessionPreset(preset.id); snackbar.showSnackbar("Study session deleted") } },
                    onSaveExamAttempt = { attempt -> scope.launch { dao.upsertExamAttempt(attempt); snackbar.showSnackbar("Exam attempt saved") } },
                    onReview = { question, rating, wasCorrect, mistakeCategory, reviewMode ->
                        scope.launch { database.recordGradedReview(question.id, rating, wasCorrect, mistakeCategory.orEmpty(), reviewMode, settings = studySettings) }
                    },
                    onStudyFailure = { log -> dao.insertStudyFailureLog(log) },
                    retryQuestionId = retryQuestionId,
                    onRetryQuestionConsumed = { retryQuestionId = null },
                    questionTypeFilter = studyQuestionTypeFilter,
                    onExitQuestionTypeFilter = { studyQuestionTypeFilter = "All"; selectedTab = 8 }
                )
                4 -> BackupScreen(
                    onExport = { uri -> scope.launch { exportBackup(appContext, database, uri); snackbar.showSnackbar("Backup exported") } },
                    onImport = { uri -> scope.launch {
                        try { importBackup(appContext, database, uri); snackbar.showSnackbar("Backup imported") }
                        catch (e: Exception) { snackbar.showSnackbar("Import failed: ${e.message ?: "invalid backup"}") }
                    } },
                    onExportCsv = { uri -> scope.launch { val questions = dao.getQuestionTableExportRows(); exportQuestionTable(appContext, questions, uri, anki = false); val omitted = questions.count { QuestionFormatRegistry.matches(it.type, "Image Occlusion") }; snackbar.showSnackbar(if (omitted > 0) "CSV exported; $omitted image-occlusion question(s) omitted (use JSON backup for diagrams)" else "CSV exported") } },
                    onExportAnki = { uri -> scope.launch { val questions = dao.getQuestionTableExportRows(); exportQuestionTable(appContext, questions, uri, anki = true); val omitted = questions.count { QuestionFormatRegistry.matches(it.type, "Image Occlusion") }; snackbar.showSnackbar(if (omitted > 0) "Anki TSV exported; $omitted image-occlusion question(s) omitted (use JSON backup for diagrams)" else "Anki TSV exported") } },
                    onImportCsv = { uri -> scope.launch {
                        try {
                            val preview = readQuestionTablePreview(appContext, dao.getQuestionContentIdentities(), uri, anki = false)
                            pendingTableImport = PendingTableImport(uri, false, preview)
                        } catch (e: Exception) { snackbar.showSnackbar("CSV preview failed: ${e.message ?: "invalid file"}") }
                    } },
                    onImportAnki = { uri -> scope.launch {
                        try {
                            val preview = readQuestionTablePreview(appContext, dao.getQuestionContentIdentities(), uri, anki = true)
                            pendingTableImport = PendingTableImport(uri, true, preview)
                        } catch (e: Exception) { snackbar.showSnackbar("Anki preview failed: ${e.message ?: "invalid file"}") }
                    } },
                    onImportQuestionPack = { uri -> scope.launch {
                        try {
                            val raw = appContext.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                                ?: error("Could not read the selected Question Pack")
                            val candidateIds = QuestionPackCodec.candidateQuestionIds(raw)
                            val existingIds = candidateIds.chunked(900).flatMap { dao.getExistingQuestionIds(it) }.toSet()
                            val preview = QuestionPackCodec.preview(raw, existingIds)
                            pendingQuestionPack = PendingQuestionPack(preview)
                        } catch (e: Exception) { snackbar.showSnackbar("Question Pack preview failed: ${e.message ?: "invalid file"}") }
                    } }
                )
                5 -> ProgressScreen(
                    coreStats = progressStats, typeAccuracy = progressTypeAccuracy,
                    weakTopics = progressWeakTopics, weakSubjects = progressWeakSubjects,
                    weakChapters = progressWeakChapters, mistakes = progressMistakes,
                    recentReviews = progressRecentReviews, dailyReviews = progressDailyReviews,
                    examStats = progressExamStats, examResponseStats = progressExamResponseStats,
                    recentExamAttempts = recentExamAttempts,
                    onLoadExamAttemptItems = { id -> dao.getExamAttemptItemsJson(id) }
                )
                6 -> SettingsScreen(
                    settings = studySettings,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onSave = { updated ->
                    scope.launch { dao.upsertSettings(updated); snackbar.showSnackbar("Study settings saved") }
                })
                8 -> ImageOcclusionWorkspaceScreen(
                    loadQuestions = { dao.getImageOcclusionQuestions(1000) },
                    loadImageBlocks = { ids -> ids.chunked(900).flatMap { dao.getImageBlocksForQuestions(it) } },
                    onOpenQuestion = { id -> scope.launch {
                        val question = dao.getQuestion(id)
                        if (question != null && QuestionFormatRegistry.matches(question.type, "Image Occlusion")) {
                            editorCollectionIds = dao.getCollectionIds(id)
                            editorContentBlocks = dao.getContentBlocks(id)
                            editorQuestionParts = dao.getQuestionParts(id)
                            editorInitialType = "Image Occlusion"
                            editorId = id; editorSessionKey += 1; editorOpen = true
                        } else snackbar.showSnackbar("Image Occlusion question no longer exists")
                    } },
                    onCreateQuestion = {
                        editorCollectionIds = emptyList(); editorContentBlocks = emptyList(); editorQuestionParts = emptyList()
                        editorInitialType = "Image Occlusion"; editorId = null; editorSessionKey += 1; editorOpen = true
                    },
                    onStartPractice = {
                        studyQuestionTypeFilter = "Image Occlusion"
                        studySection = "Review"
                        selectedTab = 3
                    }
                )
                7 -> StudyLogScreen(
                    repository = studyLogRepository,
                    dao = dao,
                    onMarkRead = { id -> dao.markStudyFailureLogRead(id) },
                    onMarkResolved = { id -> dao.markStudyFailureLogResolved(id); dao.markStudyFailureLogRead(id) },
                    onClearResolved = { dao.deleteResolvedStudyFailureLogs() },
                    onRetryQuestion = { id ->
                        retryQuestionId = id
                        selectedTab = 3
                        studySection = "Review"
                    },
                    onMarkUnread = { id -> dao.markStudyFailureLogUnread(id) },
                    onReopenResolved = { id -> dao.reopenStudyFailureLog(id) }
                )
                }
            }
            // Study stays truly full-screen: the global destination menu floats
            // over the workspace rather than reserving a toolbar row.
            if (selectedTab == 3) {
                Box(Modifier.align(Alignment.TopEnd).padding(end = 4.dp, top = 2.dp)) {
                    IconButton(onClick = { appNavigationExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Open app navigation")
                    }
                    DropdownMenu(
                        expanded = appNavigationExpanded,
                        onDismissRequest = { appNavigationExpanded = false }
                    ) {
                        appDestinations.forEach { (label, destination) ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(label)
                                        if (label == "Log" && unreadStudyFailureCount > 0) Box(
                                            Modifier.size(7.dp).background(androidx.compose.ui.graphics.Color(0xFFD32F2F), androidx.compose.foundation.shape.CircleShape)
                                        )
                                    }
                                },
                                onClick = {
                                    selectedTab = destination
                                    if (label != "Image Occlusion") studyQuestionTypeFilter = "All"
                                    if (label == "Review") studySection = "Review"
                                    if (label == "Numerical Practice") studySection = "Numerical Practice"
                                    if (label == "Image Occlusion") studySection = "Review"
                                    appNavigationExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
    pendingQuestionPack?.let { pending ->
        val preview = pending.preview
        AlertDialog(
            onDismissRequest = { pendingQuestionPack = null },
            title = { Text("Preview StudyForge Question Pack") },
            text = {
                Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Questions in pack: ${preview.total}")
                    Text("Valid and ready: ${preview.valid.size}")
                    Text("Duplicate IDs skipped: ${preview.duplicates.size}")
                    Text("Invalid questions: ${preview.invalidCount}")
                    Text("Unsupported Image Occlusion questions: ${preview.unsupported.size}")
                    Text("Unsupported content blocks: ${preview.unsupportedContent.size}")
                    Text("Confirmed questions are added as Drafts. Existing questions, review history, scheduling, collections and settings are not changed.", style = MaterialTheme.typography.bodySmall)
                    if (preview.valid.any { QuestionFormatRegistry.matches(it.question.type, "Numerical") }) {
                        Text("Numerical templates are also reset to Draft. Review their variables, equations and units in Library, then mark each template Verified before it appears in Numerical Practice.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    if (preview.valid.any { QuestionFormatRegistry.matches(it.question.type, "Multipart") }) {
                        Text("Multipart questions keep their separate parts. Study shows each part and its answer separately; Exams grade parts individually.", style = MaterialTheme.typography.bodySmall)
                    }
                    preview.valid.take(5).forEachIndexed { index, item ->
                        HorizontalDivider()
                        Text("${index + 1}. ${item.question.prompt.take(160)}", fontWeight = FontWeight.SemiBold)
                        Text("${item.question.type} • ${item.question.chapter.ifBlank { "No chapter" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (preview.valid.size > 5) Text("And ${preview.valid.size - 5} more valid question(s).", style = MaterialTheme.typography.bodySmall)
                    preview.duplicates.distinct().take(8).forEach { Text("Duplicate skipped: $it", style = MaterialTheme.typography.bodySmall) }
                    preview.unsupported.take(8).forEach { Text("Unsupported Image Occlusion: $it", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    preview.unsupportedContent.take(8).forEach { Text("Unsupported content: $it", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    preview.issues.take(12).forEach { Text("Question ${it.index}${it.questionId?.let { id -> " ($id)" }.orEmpty()}: ${it.message}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                    if (preview.issues.size > 12) Text("And ${preview.issues.size - 12} more issue(s).", style = MaterialTheme.typography.bodySmall)
                    if (!preview.canImport) Text("There are no valid questions to import.", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                Button(enabled = preview.canImport, onClick = {
                    pendingQuestionPack = null
                    scope.launch {
                        try {
                            var imported = 0
                            var skipped = preview.duplicates.size
                            database.withTransaction {
                                // One identity-only query per safe SQLite bind chunk replaces
                                // the previous per-question existence query.
                                val existingIds = preview.valid.map { it.question.id }
                                    .distinct().chunked(900).flatMap { dao.getExistingQuestionIds(it) }.toSet()
                                val uniqueIncoming = preview.valid.distinctBy { it.question.id }
                                val drafts = uniqueIncoming
                                    .filterNot { it.question.id in existingIds }
                                    .map(QuestionPackCodec::asDraft)
                                skipped += preview.valid.size - drafts.size
                                val draftQuestions = drafts.map { it.question }
                                val draftBlocks = drafts.flatMap { it.blocks }
                                val draftParts = drafts.flatMap { it.parts }
                                if (draftQuestions.isNotEmpty()) dao.upsertQuestions(draftQuestions)
                                if (draftBlocks.isNotEmpty()) dao.upsertContentBlocks(draftBlocks)
                                if (draftParts.isNotEmpty()) dao.upsertQuestionParts(draftParts)
                                imported = draftQuestions.size
                            }
                            snackbar.showSnackbar("Question Pack imported: $imported Draft(s) added; $skipped duplicate(s) skipped; ${preview.invalidCount} invalid; ${preview.unsupported.size} Image Occlusion; ${preview.unsupportedContent.size} unsupported content.")
                        } catch (e: Exception) {
                            snackbar.showSnackbar("Question Pack import rolled back: ${e.message ?: "database error"}")
                        }
                    }
                }) { Text("Import as Drafts") }
            },
            dismissButton = { TextButton(onClick = { pendingQuestionPack = null }) { Text("Cancel") } }
        )
    }
    pendingTableImport?.let { pending ->
        val preview = pending.preview
        AlertDialog(
            onDismissRequest = { pendingTableImport = null },
            title = { Text(if (pending.anki) "Preview Anki import" else "Preview CSV import") },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Rows in file: ${preview.totalRows}")
                    Text("New questions: ${preview.newCount}")
                    Text("Updates by matching ID: ${preview.updateCount}")
                    Text("Duplicates skipped: ${preview.duplicateCount}")
                    Text("Invalid rows: ${preview.issues.size}")
                    Text("Only the valid, non-duplicate rows below will be imported. Existing review schedules and history are preserved for ID-matched updates.", style = MaterialTheme.typography.bodySmall)
                    preview.issues.take(12).forEach { issue ->
                        Text("${if (issue.rowNumber == 0) "File" else "Row ${issue.rowNumber}"}: ${issue.message}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    if (preview.issues.size > 12) Text("And ${preview.issues.size - 12} more row issue(s).", style = MaterialTheme.typography.bodySmall)
                    preview.rows.take(5).forEachIndexed { index, row ->
                        HorizontalDivider()
                        Text("${index + 1}. ${row.prompt.take(180)}", fontWeight = FontWeight.SemiBold)
                        Text(row.answer.take(180), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (preview.rows.size > 5) Text("And ${preview.rows.size - 5} more valid question(s).", style = MaterialTheme.typography.bodySmall)
                    if (!preview.canImport) Text("There are no valid rows to import.", color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                Button(enabled = preview.canImport, onClick = {
                    pendingTableImport = null
                    scope.launch {
                        try {
                            val result = importQuestionTable(database, preview)
                            val firstIssue = result.issues.firstOrNull()?.let { " First issue: ${if (it.rowNumber == 0) "File" else "row ${it.rowNumber}"} — ${it.message}" }.orEmpty()
                            snackbar.showSnackbar("Imported ${result.imported}; updated ${result.updated}; skipped ${result.skipped}.$firstIssue")
                        } catch (e: Exception) { snackbar.showSnackbar("Import failed: ${e.message ?: "invalid data"}") }
                    }
                }) { Text("Import valid rows") }
            },
            dismissButton = { TextButton(onClick = { pendingTableImport = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun HomeScreen(
    questionCount: Int,
    collectionCount: Int,
    reviewCount: Int,
    dueCount: Int,
    onAdd: () -> Unit,
    onLibrary: () -> Unit,
    onStudy: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(24.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your knowledge, your rules.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Create questions, organize them into collections, and study at your own pace.", color = MaterialTheme.colorScheme.onPrimaryContainer)
                Button(onClick = onAdd) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Create your first question") }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Questions", questionCount.toString(), Modifier.weight(1f))
            StatCard("Due", dueCount.toString(), Modifier.weight(1f))
            StatCard("Reviews", reviewCount.toString(), Modifier.weight(1f))
        }
        Text("${collectionCount} collections • Offline-first", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Quick actions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        ActionCard("Question library", "Search, edit, and organize your questions.", Icons.Default.Book, onLibrary)
        ActionCard("Start studying", "Review flashcards and answer MCQs.", Icons.Default.School, onStudy)
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Version 2.1.24 • StudyForge learning system", fontWeight = FontWeight.SemiBold)
                Text("StudyForge now schedules reviews, tracks mistakes, and summarizes weak topics. Your library stays on this device. Export a JSON backup regularly so you can move your work to another device.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ActionCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SelectionFormattingField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    minLines: Int = 2,
    supportingText: String? = null
) {
    var fieldValue by remember { mutableStateOf(TextFieldValue(value)) }
    LaunchedEffect(value) {
        if (value != fieldValue.text) fieldValue = TextFieldValue(value)
    }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf("Bold" to "BOLD", "Italic" to "ITALIC", "Underline" to "UNDERLINE", "Highlight" to "HIGHLIGHT", "Heading" to "HEADING", "Bullet" to "BULLET", "Code" to "CODE").forEach { (title, operation) ->
                FilterChip(selected = false, onClick = {
                    val result = TextFormattingRules.apply(fieldValue.text, fieldValue.selection.start, fieldValue.selection.end, operation)
                    fieldValue = TextFieldValue(result.text, selection = TextRange(result.selectionStart, result.selectionEnd))
                    onValueChange(result.text)
                }, label = { Text(title) })
            }
        }
        OutlinedTextField(
            value = fieldValue,
            onValueChange = { fieldValue = it; onValueChange(it.text) },
            label = { Text(label) }, modifier = Modifier.fillMaxWidth(), minLines = minLines,
            supportingText = supportingText?.let { message -> { Text(message) } }
        )
    }
}

@Composable
private fun CollectionsScreen(
    collections: List<CollectionEntity>,
    onCreate: (String, String) -> Unit,
    onDelete: (CollectionEntity) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Collections", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Group questions by exam, subject, or any system you choose.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = { showDialog = true }) { Icon(Icons.Default.Add, null); Text("New") }
        }
        if (collections.isEmpty()) EmptyState("No collections yet", "Create a collection such as MDCAT Physics or Biology Chapter 1.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(collections, key = { it.id }) { collection ->
                Card(shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Folder, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(collection.name, fontWeight = FontWeight.SemiBold)
                            if (collection.description.isNotBlank()) Text(collection.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDelete(collection) }) { Icon(Icons.Default.Delete, "Delete collection") }
                    }
                }
            }
        }
    }
    if (showDialog) AlertDialog(
        onDismissRequest = { showDialog = false },
        title = { Text("Create collection") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description (optional)") })
            }
        },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank()) { onCreate(name, description); name = ""; description = ""; showDialog = false } }) { Text("Create") } },
        dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionEditor(
    initial: QuestionEntity?,
    initialType: String = "Flashcard",
    initialCollectionIds: List<String>,
    initialContentBlocks: List<QuestionContentBlockEntity>,
    initialQuestionParts: List<QuestionPartEntity>,
    versions: List<QuestionVersionEntity>,
    collections: List<CollectionEntity>,
    onBack: () -> Unit,
    onRestoreVersion: (QuestionVersionEntity) -> Unit,
    onSave: (QuestionEntity, List<String>, List<QuestionContentBlockEntity>, List<QuestionPartEntity>) -> Unit
) {
    var prompt by remember(initial?.id) { mutableStateOf(initial?.prompt ?: "") }
    var answer by remember(initial?.id) { mutableStateOf(if (initial != null && QuestionFormatRegistry.matches(initial.type, "Ordering")) MatchingOrderingRules.decodeOrder(initial.answer).joinToString("\n") else initial?.answer ?: "") }
    var explanation by remember(initial?.id) { mutableStateOf(initial?.explanation ?: "") }
    var subject by remember(initial?.id) { mutableStateOf(initial?.subject ?: "") }
    var chapter by remember(initial?.id) { mutableStateOf(initial?.chapter ?: "") }
    var topic by remember(initial?.id) { mutableStateOf(initial?.topic ?: "") }
    var type by remember(initial?.id, initialType) { mutableStateOf(initial?.let { QuestionFormatRegistry.canonicalType(it.type) ?: it.type } ?: initialType) }
    var options by remember(initial?.id) { mutableStateOf(
        when (initial?.let { QuestionFormatRegistry.dispatchType(it.type) }) {
            "Matching" -> {
                val mapping = MatchingOrderingRules.decodePairs(initial.answer)
                parseOptions(initial.optionsJson).joinToString("\n") { left -> "$left => ${mapping[left].orEmpty()}" }
            }
            "Image Occlusion" -> ImageOcclusionRules.decodeRegions(initial.optionsJson).joinToString("\n") { "${it.id}|${it.x}|${it.y}|${it.width}|${it.height}|${it.label}" }
            else -> parseOptions(initial?.optionsJson ?: "[]").joinToString("\n")
        }
    ) }
    var multiCorrectOptions by remember(initial?.id) { mutableStateOf(MultiSelectRules.decode(initial?.answer.orEmpty())) }
    var latex by remember(initial?.id) { mutableStateOf(initial?.latex ?: "") }
    var tags by remember(initial?.id) { mutableStateOf(initial?.tagsCsv ?: "") }
    var exam by remember(initial?.id) { mutableStateOf(initial?.exam ?: "") }
    var sourceTitle by remember(initial?.id) { mutableStateOf(initial?.sourceTitle ?: "") }
    var sourceDetail by remember(initial?.id) { mutableStateOf(initial?.sourceDetail ?: "") }
    var difficulty by remember(initial?.id) { mutableStateOf(initial?.difficulty ?: "Unrated") }
    var status by remember(initial?.id) { mutableStateOf(initial?.status ?: "Draft") }
    var selectedCollections by remember(initial?.id) { mutableStateOf(initialCollectionIds.toSet()) }
    val contentBlocks = remember(initial?.id) { mutableStateListOf<QuestionContentBlockEntity>().apply { addAll(initialContentBlocks) } }
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    var numericalTemplateError by remember(initial?.id) { mutableStateOf<String?>(null) }
    var showVersionHistory by remember { mutableStateOf(false) }
    var imageTargetIndex by remember { mutableIntStateOf(-1) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val target = imageTargetIndex
        if (uri != null && target in contentBlocks.indices) {
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { input -> input.readBytes() }
                    ?: error("Unable to read selected image")
                if (bytes.isEmpty()) throw IllegalStateException("Selected image is empty")
                if (bytes.size > 1_500_000) throw IllegalStateException("Image is larger than 1.5 MB. Choose a smaller image.")
                val mime = context.contentResolver.getType(uri)?.takeIf { it.startsWith("image/") }
                    ?: throw IllegalStateException("Please choose an image file")
                contentBlocks[target] = contentBlocks[target].copy(
                    mediaBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP),
                    mediaMimeType = mime,
                    altText = contentBlocks[target].altText.ifBlank { "Question image" }
                )
            }.onFailure { error = it.message ?: "Could not load image" }
        }
    }
    val questionParts = remember(initial?.id) { mutableStateListOf<QuestionPartEntity>().apply { addAll(initialQuestionParts) } }
    var newBlockKind by remember(initial?.id) { mutableStateOf("TEXT") }
    var blockKindExpanded by remember(initial?.id) { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }
    var difficultyExpanded by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (initial == null) "New question" else "Edit question") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                actions = {
                    if (initial != null) TextButton(onClick = { showVersionHistory = true }) { Text("History (${versions.size})") }
                    TextButton(onClick = {
                    if (prompt.isBlank() || (answer.isBlank() && type !in setOf("Cloze", "Multi-select", "Matching", "Image Occlusion"))) error = "Add both a question and an answer before saving."
                    else if (type == "Numerical" && numericalTemplateError != null) error = numericalTemplateError
                    else if (type == "Numerical" && contentBlocks.count { NumericalTemplateCodec.isTemplateBlockKind(it.kind) } != 1) error = "A Numerical question must contain exactly one valid numerical template. Complete the template editor before saving."
                    else if (type == "Numerical" && NumericalTemplateCodec.decode(contentBlocks.single { NumericalTemplateCodec.isTemplateBlockKind(it.kind) }.text).isFailure) error = NumericalTemplateCodec.decode(contentBlocks.single { NumericalTemplateCodec.isTemplateBlockKind(it.kind) }.text).exceptionOrNull()?.message ?: "The numerical template is invalid."
                    else if (type == "Cloze" && !ClozeRules.hasCloze(prompt)) error = "Add at least one cloze deletion using {{c1::hidden text}}."
                    else if ((type == "MCQ" || type == "True/False") && options.lines().map { it.trim() }.filter { it.isNotBlank() }.size < 2) error = "An MCQ needs at least two options."
                    else if ((type == "MCQ" || type == "True/False") && options.lines().map { it.trim() }.filter { it.isNotBlank() }.none { it == answer.trim() }) error = "The correct answer must exactly match one of the options."
                    else if (type == "Multi-select" && MultiSelectRules.validate(options.lines(), multiCorrectOptions).error != null) error = MultiSelectRules.validate(options.lines(), multiCorrectOptions).error
                    else if (type == "Matching" && MatchingOrderingRules.parsePairs(options.lines()).error != null) error = MatchingOrderingRules.parsePairs(options.lines()).error
                    else if (type == "Ordering" && MatchingOrderingRules.validateOrdering(options.lines(), MatchingOrderingRules.encodeOrder(answer.lines())) != null) error = MatchingOrderingRules.validateOrdering(options.lines(), MatchingOrderingRules.encodeOrder(answer.lines()))
                    else if (type == "Image Occlusion" && ImageOcclusionRules.parseRows(options.lines()).error != null) error = ImageOcclusionRules.parseRows(options.lines()).error
                    else if (type == "Image Occlusion" && contentBlocks.none { it.kind.equals("IMAGE", true) && it.mediaBase64.isNotBlank() }) error = "Add an embedded diagram image in Structured content blocks."
                    else if (type == "Image Occlusion" && contentBlocks.none { it.kind.equals("IMAGE", true) && it.altText.isNotBlank() }) error = "Add an accessible description to the diagram image."
                    else if (QuestionAuthoringRules.validateParts(questionParts) != null) error = QuestionAuthoringRules.validateParts(questionParts)
                    else if (QuestionAuthoringRules.validateBlocks(contentBlocks) != null) error = QuestionAuthoringRules.validateBlocks(contentBlocks)
                    else {
                        val now = System.currentTimeMillis()
                        val parsed = when (type) {
                            "Matching" -> MatchingOrderingRules.parsePairs(options.lines()).pairs.map { it.left }
                            else -> options.lines().map { it.trim() }.filter { it.isNotBlank() }
                        }
                        val entity = QuestionEntity(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            prompt = prompt.trim(), answer = when (type) { "Cloze" -> ClozeRules.answers(prompt).joinToString("; "); "Multi-select" -> MultiSelectRules.encode(MultiSelectRules.validate(options.lines(), multiCorrectOptions).correctAnswers); "Matching" -> MatchingOrderingRules.encodePairs(MatchingOrderingRules.parsePairs(options.lines()).pairs); "Ordering" -> MatchingOrderingRules.encodeOrder(answer.lines()); "Image Occlusion" -> ImageOcclusionRules.encodeResponse(ImageOcclusionRules.parseRows(options.lines()).regions.associate { it.id to it.label }); else -> answer.trim() }, explanation = explanation.trim(),
                            subject = subject.trim(), chapter = chapter.trim(), topic = topic.trim(),
                            // Keep the original persisted spelling when editing the same registered format.
                            type = initial?.type?.takeIf { QuestionFormatRegistry.matches(it, type) } ?: type,
                            optionsJson = if (type == "Image Occlusion") ImageOcclusionRules.encodeRegions(ImageOcclusionRules.parseRows(options.lines()).regions) else JSONArray(parsed).toString(), latex = latex.trim(), tagsCsv = tags.trim(), status = status,
                            createdAt = initial?.createdAt ?: now, updatedAt = now,
                            reviewCount = initial?.reviewCount ?: 0, lastReviewedAt = initial?.lastReviewedAt,
                            dueAt = initial?.dueAt, intervalDays = initial?.intervalDays ?: 0.0,
                            easeFactor = initial?.easeFactor ?: 2.5, repetitions = initial?.repetitions ?: 0,
                            lapseCount = initial?.lapseCount ?: 0, learningState = initial?.learningState ?: "New",
                            correctCount = initial?.correctCount ?: 0, incorrectCount = initial?.incorrectCount ?: 0,
                            fsrsStability = initial?.fsrsStability ?: 0.0, fsrsDifficulty = initial?.fsrsDifficulty ?: 0.0,
                            difficulty = difficulty, exam = exam.trim(),
                            sourceTitle = sourceTitle.trim().take(300), sourceDetail = sourceDetail.trim().take(1000)
                        )
                        val authoringIssue = QuestionAuthoringRules.validateForAuthoring(
                            entity, contentBlocks.toList(), questionParts.toList()
                        )
                        if (authoringIssue != null) {
                            error = authoringIssue
                        } else {
                            onSave(entity, selectedCollections.toList(), contentBlocks.toList(), questionParts.toList())
                        }
                    }
                }) { Text("Save", fontWeight = FontWeight.Bold) }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
            Text("Select text, then choose a formatting action. With no selection, a placeholder is inserted.", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SelectionFormattingField(prompt, { prompt = it; error = null }, "Question / Front", minLines = 3)
            if (prompt.isNotBlank()) Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Column(Modifier.padding(10.dp)) { Text("Question preview", style = MaterialTheme.typography.labelSmall); RichContentText(if (type == "Cloze") ClozeRules.mask(prompt) else prompt) } }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Question type", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(12.dp))
                androidx.compose.material3.AssistChip(onClick = { typeExpanded = true }, label = { Text(type) })
                DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                    listOf("Flashcard", "MCQ", "Multi-select", "Matching", "Ordering", "Image Occlusion", "True/False", "Numerical", "Cloze").forEach { t -> DropdownMenuItem(text = { Text(t) }, onClick = {
                        val previousType = type
                        if (t == "Multi-select" && previousType != "Multi-select") {
                            multiCorrectOptions = QuestionTypeSwitchRules.multiSelectCorrectOptions(previousType, answer, options.lines())
                        }
                        if (previousType != t) {
                            answer = QuestionTypeSwitchRules.answerForTypeChange(previousType, t, answer, options.lines())
                        }
                        type = t
                        if (t == "True/False") { options = "True\nFalse"; answer = "True" }
                        typeExpanded = false
                    }) }
                }
            }
            if (type in setOf("MCQ", "True/False", "Multi-select", "Matching", "Ordering", "Image Occlusion")) OutlinedTextField(options, { options = it; error = null }, modifier = Modifier.fillMaxWidth(), label = { Text(when (type) { "Matching" -> "Pairs (one Left => Right per line)"; "Ordering" -> "Items (one per line)"; "Image Occlusion" -> "Regions: id|x|y|width|height|correct label"; else -> "Options (one per line)" }) }, minLines = 2, supportingText = { Text(when (type) { "Multi-select" -> "Select every correct option below. Learners must select all correct options and no incorrect options."; "Matching" -> "Enter at least two unique pairs using Left => Right."; "Ordering" -> "Enter the items in any display order; define the correct sequence below."; "Image Occlusion" -> "Coordinates are percentages (0–100) relative to the image. Add one IMAGE block with an embedded image and descriptive alt text."; else -> "The answer field below must match one option exactly." }) })
            if (type == "Multi-select") {
                Text("Correct options", fontWeight = FontWeight.SemiBold)
                options.lines().map { it.trim() }.filter { it.isNotBlank() }.distinct().forEach { option ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = option in multiCorrectOptions, onCheckedChange = { checked -> multiCorrectOptions = if (checked) multiCorrectOptions + option else multiCorrectOptions - option })
                        Text(option)
                    }
                }
                Text("${multiCorrectOptions.size} correct option(s) selected", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Learner preview", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        RichContentText(prompt.ifBlank { "Your question will appear here." })
                        Text("Select all correct answers", style = MaterialTheme.typography.labelMedium)
                        options.lines().map { it.trim() }.filter { it.isNotBlank() }.distinct().forEach { option -> Text("□  $option") }
                    }
                }
            }
            if (type == "Ordering") SelectionFormattingField(answer, { answer = it; error = null }, "Correct order (one item per line)", minLines = 3)
            if (type == "Image Occlusion") {
                val regionValidation = ImageOcclusionRules.parseRows(options.lines())
                Text("Diagram regions", fontWeight = FontWeight.SemiBold)
                Text("Format: region-id|x|y|width|height|correct label. Coordinates are normalized percentages. Each region is saved with its correct label and used as a separate learner response.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (regionValidation.error != null) Text(regionValidation.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                else regionValidation.regions.forEach { region -> Text("${region.id}: ${region.label} • ${region.x}, ${region.y}, ${region.width}×${region.height}", style = MaterialTheme.typography.bodySmall) }
                if (regionValidation.error == null) {
                    val overlaps = ImageOcclusionRules.findOverlaps(regionValidation.regions)
                    if (overlaps.isNotEmpty()) {
                        Text("Overlapping regions detected. This is allowed for layered diagrams, but check that each label remains visible and unambiguous.", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                        overlaps.forEach { overlap ->
                            Text("${overlap.firstId} overlaps ${overlap.secondId} (${"%.1f".format(overlap.areaPercent)}% of image area)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                val diagram = contentBlocks.firstOrNull { it.kind.equals("IMAGE", true) && it.mediaBase64.isNotBlank() }
                if (diagram != null) {
                    Text("Diagram preview", fontWeight = FontWeight.SemiBold)
                    ImageOcclusionDiagram(diagram.mediaBase64, diagram.altText, regionValidation.regions, revealAnswers = true)
                } else Text("Add an IMAGE content block below and choose the diagram file.", color = MaterialTheme.colorScheme.error)
            }
            if (type == "Matching") {
                val parsedPairs = MatchingOrderingRules.parsePairs(options.lines()).pairs
                if (parsedPairs.isNotEmpty()) Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Learner preview", fontWeight = FontWeight.Bold)
                        parsedPairs.forEach { Text("${it.left}  →  Choose its match") }
                    }
                }
            }
            if (type == "Ordering") Text("Learners will arrange these items into the correct sequence.", style = MaterialTheme.typography.bodySmall)
            if (type == "Cloze") Text("Use {{c1::hidden text}} in the question. Each cloze is hidden during study and shown when you reveal the answer.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (type != "Cloze" && type != "Multi-select" && type != "Matching" && type != "Ordering" && type != "Image Occlusion") SelectionFormattingField(answer, { answer = it; error = null }, if (type == "MCQ" || type == "True/False") "Correct option (exact text)" else if (type == "Numerical") "Expected numerical answer" else "Answer / Back", minLines = 2)
            if (answer.isNotBlank() && type != "MCQ" && type != "True/False" && type != "Cloze" && type != "Multi-select" && type != "Matching" && type != "Ordering") Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Column(Modifier.padding(10.dp)) { Text("Answer preview", style = MaterialTheme.typography.labelSmall); RichContentText(answer) } }
            if (type == "Numerical") {
                val existingTemplatePayload = contentBlocks.firstOrNull { NumericalTemplateCodec.isTemplateBlockKind(it.kind) }?.text.orEmpty()
                NumericalTemplateEditor(existingTemplatePayload) { payload, validationError ->
                    numericalTemplateError = validationError
                    if (payload != null) {
                        val old = contentBlocks.indexOfFirst { NumericalTemplateCodec.isTemplateBlockKind(it.kind) }
                        val block = QuestionContentBlockEntity(
                            id = if (old >= 0) contentBlocks[old].id else UUID.randomUUID().toString(),
                            questionId = initial?.id ?: "pending",
                            position = if (old >= 0) contentBlocks[old].position else contentBlocks.size,
                            kind = NumericalTemplateCodec.CONTENT_BLOCK_KIND,
                            text = payload
                        )
                        if (old >= 0) contentBlocks[old] = block else contentBlocks.add(block)
                    }
                }
                if (numericalTemplateError != null) Text(numericalTemplateError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            SelectionFormattingField(explanation, { explanation = it }, "Explanation (optional)", minLines = 3)
            HorizontalDivider()
            Text("Source / provenance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(sourceTitle, { sourceTitle = it }, label = { Text("Source title (textbook, notes, document, website)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(sourceDetail, { sourceDetail = it }, label = { Text("Chapter, page, section or URL (optional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            if (explanation.isNotBlank()) Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Column(Modifier.padding(10.dp)) { Text("Explanation preview", style = MaterialTheme.typography.labelSmall); RichContentText(explanation) } }
            HorizontalDivider()
            Text("Structured content blocks", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Add ordered text, heading, list, or LaTeX blocks. They are saved with this question and shown during study.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(onClick = { blockKindExpanded = true }) { Text("Add: $newBlockKind") }
                    DropdownMenu(expanded = blockKindExpanded, onDismissRequest = { blockKindExpanded = false }) {
                        listOf("TEXT", "HEADING", "LIST", "HINT", "LATEX", "IMAGE", "TABLE", "GRAPH", "DERIVATION").forEach { kind ->
                            DropdownMenuItem(text = { Text(kind) }, onClick = { newBlockKind = kind; blockKindExpanded = false })
                        }
                    }
                }
                Button(onClick = {
                    contentBlocks.add(QuestionContentBlockEntity(
                        id = UUID.randomUUID().toString(),
                        questionId = initial?.id ?: "pending",
                        position = contentBlocks.size,
                        kind = newBlockKind,
                        text = ""
                    ))
                }) { Text("Add block") }
            }
            contentBlocks.forEachIndexed { blockIndex, block ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${blockIndex + 1}. ${block.kind}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                if (blockIndex > 0) {
                                    val previous = contentBlocks[blockIndex - 1]
                                    contentBlocks[blockIndex - 1] = block.copy(position = blockIndex - 1)
                                    contentBlocks[blockIndex] = previous.copy(position = blockIndex)
                                }
                            }, enabled = blockIndex > 0) { Text("Move up") }
                            TextButton(onClick = {
                                if (blockIndex < contentBlocks.lastIndex) {
                                    val next = contentBlocks[blockIndex + 1]
                                    contentBlocks[blockIndex + 1] = block.copy(position = blockIndex + 1)
                                    contentBlocks[blockIndex] = next.copy(position = blockIndex)
                                }
                            }, enabled = blockIndex < contentBlocks.lastIndex) { Text("Move down") }
                            TextButton(onClick = { contentBlocks.removeAt(blockIndex) }) { Text("Delete") }
                        }
                        when (block.kind.uppercase()) {
                            "IMAGE" -> {
                                OutlinedButton(onClick = { imageTargetIndex = blockIndex; imagePicker.launch(arrayOf("image/*")) }) { Text(if (block.mediaBase64.isBlank()) "Choose image" else "Replace image") }
                                OutlinedTextField(block.altText, { value -> contentBlocks[blockIndex] = block.copy(altText = value.take(300)) }, label = { Text("Image description (alt text)") }, modifier = Modifier.fillMaxWidth())
                                if (block.mediaBase64.isNotBlank()) OfflineImageBlock(block.mediaBase64, block.altText)
                                Text("Image is stored inside the question and works offline. Maximum image size: 1.5 MB.", style = MaterialTheme.typography.bodySmall)
                            }
                            else -> {
                                val hint = when (block.kind.uppercase()) {
                                    "LATEX" -> "LaTeX source"
                                    "HINT" -> "Hint text (shown only when the learner reveals it)"
                                    "TABLE" -> "Table: separate columns with | and rows with new lines"
                                    "GRAPH" -> "Graph data: one x,y pair per line (example: 0,2)"
                                    "DERIVATION" -> "One step per line: title | LaTeX equation | explanation | accepted alternatives (optional) | hint (optional)"
                                    else -> "Block content"
                                }
                                if (block.kind.uppercase() == "DERIVATION") {
                                    DerivationEditor(block.text) { value -> contentBlocks[blockIndex] = block.copy(text = value.take(20000)) }
                                } else if (block.kind.uppercase() in setOf("TEXT", "HEADING", "LIST", "HINT")) {
                                    SelectionFormattingField(
                                        block.text,
                                        { value -> contentBlocks[blockIndex] = block.copy(text = value.take(20000)) },
                                        hint,
                                        minLines = 3
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = block.text,
                                        onValueChange = { value -> contentBlocks[blockIndex] = block.copy(text = value.take(20000)) },
                                        label = { Text(hint) },
                                        modifier = Modifier.fillMaxWidth(),
                                        minLines = if (block.kind == "LATEX") 2 else 3
                                    )
                                }
                                when (block.kind.uppercase()) {
                                    "LATEX" -> if (block.text.isNotBlank()) LatexFormulaView(block.text)
                                    "HEADING" -> if (block.text.isNotBlank()) Text(block.text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    "HINT" -> if (block.text.isNotBlank()) Text("Hint preview: ${block.text}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                    "LIST" -> block.text.lineSequence().filter { it.isNotBlank() }.forEach { line -> RichContentText(if (line.trimStart().startsWith("-")) line else "- $line") }
                                    "TABLE" -> if (block.text.isNotBlank()) ContentTable(block.text)
                                    "GRAPH" -> if (block.text.isNotBlank()) ContentGraph(block.text)
                                    "DERIVATION" -> if (block.text.isNotBlank()) {
                                        Text("Learner preview", style = MaterialTheme.typography.labelMedium)
                                        DerivationBlock(block.text)
                                    }
                                    else -> if (block.text.isNotBlank()) RichContentText(block.text)
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider()
            Text("Multipart question parts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Create separately scored parts with individual point values. Exams automatically mark supported answers, then allow awarded points to be adjusted for method marks or other partial credit.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = {
                questionParts.add(QuestionPartEntity(
                    id = UUID.randomUUID().toString(),
                    questionId = initial?.id ?: "pending",
                    position = questionParts.size,
                    prompt = "",
                    answer = "",
                    points = 1.0
                ))
            }) { Text("Add question part") }
            questionParts.forEachIndexed { partIndex, part ->
                key(part.id) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Part ${partIndex + 1}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                if (partIndex > 0) {
                                    val previous = questionParts[partIndex - 1]
                                    questionParts[partIndex - 1] = part.copy(position = partIndex - 1)
                                    questionParts[partIndex] = previous.copy(position = partIndex)
                                }
                            }, enabled = partIndex > 0) { Text("↑") }
                            TextButton(onClick = {
                                if (partIndex < questionParts.lastIndex) {
                                    val next = questionParts[partIndex + 1]
                                    questionParts[partIndex + 1] = part.copy(position = partIndex + 1)
                                    questionParts[partIndex] = next.copy(position = partIndex)
                                }
                            }, enabled = partIndex < questionParts.lastIndex) { Text("↓") }
                            TextButton(onClick = { questionParts.removeAt(partIndex) }) { Text("Delete") }
                        }
                        SelectionFormattingField(part.prompt, { questionParts[partIndex] = part.copy(prompt = it.take(10000)) }, "Part prompt", minLines = 2)
                        SelectionFormattingField(part.answer, { questionParts[partIndex] = part.copy(answer = it.take(10000)) }, "Part answer", minLines = 2)
                        SelectionFormattingField(part.explanation, { questionParts[partIndex] = part.copy(explanation = it.take(10000)) }, "Part explanation", minLines = 2)
                        OutlinedTextField(part.acceptedAnswers, { questionParts[partIndex] = part.copy(acceptedAnswers = it.take(20000)) }, label = { Text("Accepted alternatives (one per line or separated by ||)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        OutlinedTextField(part.absoluteTolerance.toString(), { value -> value.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }?.let { questionParts[partIndex] = part.copy(absoluteTolerance = it.coerceAtMost(1_000_000.0)) } }, label = { Text("Numeric absolute tolerance (optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(part.relativeTolerance.toString(), { value -> value.toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..1.0 }?.let { questionParts[partIndex] = part.copy(relativeTolerance = it) } }, label = { Text("Numeric relative tolerance (0–1, optional)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(
                            value = part.points.toString(),
                            onValueChange = { value -> value.toDoubleOrNull()?.takeIf { it in 0.01..10000.0 }?.let { questionParts[partIndex] = part.copy(points = it) } },
                            label = { Text("Points (0.01–10000)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
                }
            }
            HorizontalDivider()
            Text("Organization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(chapter, { chapter = it }, label = { Text("Chapter") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(topic, { topic = it }, label = { Text("Topic / Subtopic") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(tags, { tags = it }, label = { Text("Tags (comma-separated)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(exam, { exam = it }, label = { Text("Exam / syllabus (e.g. MDCAT, Board)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Difficulty", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(12.dp))
                Box {
                    androidx.compose.material3.AssistChip(onClick = { difficultyExpanded = true }, label = { Text(difficulty) })
                    DropdownMenu(expanded = difficultyExpanded, onDismissRequest = { difficultyExpanded = false }) {
                        listOf("Unrated", "Easy", "Medium", "Hard").forEach { value ->
                            DropdownMenuItem(text = { Text(value) }, onClick = { difficulty = value; difficultyExpanded = false })
                        }
                    }
                }
            }
            HorizontalDivider()
            Text("Equation (LaTeX)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(latex, { latex = it }, label = { Text("Example: v = \\frac{\\Delta x}{\\Delta t}") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            if (latex.isNotBlank()) Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(12.dp)) {
                    Text("Rendered offline LaTeX preview", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    LatexFormulaView(latex, Modifier.fillMaxWidth())
                }
            }
            HorizontalDivider()
            Text("Add to collections", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (collections.isEmpty()) Text("Create collections from the Collections tab first.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else collections.forEach { collection ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable {
                    selectedCollections = if (collection.id in selectedCollections) selectedCollections - collection.id else selectedCollections + collection.id
                }) {
                    Checkbox(checked = collection.id in selectedCollections, onCheckedChange = { checked -> selectedCollections = if (checked) selectedCollections + collection.id else selectedCollections - collection.id })
                    Text(collection.name)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Text("Status: ", fontWeight = FontWeight.SemiBold)
                listOf("Draft", "Unverified", "Verified", "Incorrect", "Archived").forEach { s -> FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s) }, modifier = Modifier.padding(end = 6.dp)) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (showVersionHistory) {
        AlertDialog(
            onDismissRequest = { showVersionHistory = false },
            title = { Text("Question version history") },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Each saved edit stores the previous content. Restoring a version changes question content and collections, but preserves review history and FSRS scheduling.", style = MaterialTheme.typography.bodySmall)
                    if (versions.isEmpty()) Text("No previous versions yet. Edit and save this question to create the first snapshot.")
                    versions.forEach { version ->
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Version ${version.versionNumber}", fontWeight = FontWeight.SemiBold)
                                    Text(java.text.DateFormat.getDateTimeInstance().format(java.util.Date(version.savedAt)), style = MaterialTheme.typography.bodySmall)
                                    val previousPrompt = runCatching { JSONObject(version.snapshotJson).optString("prompt") }.getOrDefault("")
                                    if (previousPrompt.isNotBlank()) Text(previousPrompt.take(100), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                    val currentQuestion = initial
                                    if (currentQuestion != null) {
                                        val currentSnapshot = QuestionVersionRules.createSnapshot(
                                            currentQuestion, initialContentBlocks, initialQuestionParts, initialCollectionIds
                                        )
                                        val changes = runCatching {
                                            QuestionVersionRules.compare(version.snapshotJson, currentSnapshot)
                                        }.getOrDefault(emptyList())
                                        Text(
                                            if (changes.isEmpty()) "No content differences" else "${changes.size} changed field(s)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        changes.take(24).forEach { change ->
                                            Column(Modifier.padding(start = 8.dp, top = 3.dp)) {
                                                Text(change.path, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                                Text("Before: ${change.previous.take(180)}", style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                                Text("Current: ${change.current.take(180)}", style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                            }
                                        }
                                        if (changes.size > 24) Text("${changes.size - 24} more changes not shown", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                TextButton(onClick = { showVersionHistory = false; onRestoreVersion(version) }) { Text("Restore") }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showVersionHistory = false }) { Text("Done") } }
        )
    }
}

@Composable
private fun BackupScreen(
    onExport: (Uri) -> Unit,
    onImport: (Uri) -> Unit,
    onExportCsv: (Uri) -> Unit,
    onExportAnki: (Uri) -> Unit,
    onImportCsv: (Uri) -> Unit,
    onImportAnki: (Uri) -> Unit,
    onImportQuestionPack: (Uri) -> Unit
) {
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json"), onResult = { it?.let(onExport) })
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), onResult = { it?.let(onImport) })
    val csvExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv"), onResult = { it?.let(onExportCsv) })
    val ankiExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/tab-separated-values"), onResult = { it?.let(onExportAnki) })
    val csvImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), onResult = { it?.let(onImportCsv) })
    val ankiImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), onResult = { it?.let(onImportAnki) })
    val questionPackImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), onResult = { it?.let(onImportQuestionPack) })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Backup & import/export", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("JSON is the complete backup format. CSV and Anki TSV are lightweight interchange formats for basic question fields; they do not carry review history, collections, images, rich blocks or multipart grading.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.ImportExport, null, tint = MaterialTheme.colorScheme.primary)
                Text("Complete JSON backup", fontWeight = FontWeight.SemiBold)
                Text("Includes questions, collections, review history, scheduling, settings, rich content, saved sessions, exam attempts and question version history.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { exportLauncher.launch("studyforge-backup.json") }, modifier = Modifier.fillMaxWidth()) { Text("Export full backup") }
                OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) }, modifier = Modifier.fillMaxWidth()) { Text("Import full backup") }
            }
        }
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CSV question interchange", fontWeight = FontWeight.SemiBold)
                Text("Use a spreadsheet or another question app. CSV imports merge rows with matching IDs and create new IDs when blank.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { csvExportLauncher.launch("studyforge-questions.csv") }, modifier = Modifier.fillMaxWidth()) { Text("Export questions as CSV") }
                OutlinedButton(onClick = { csvImportLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "application/octet-stream")) }, modifier = Modifier.fillMaxWidth()) { Text("Import questions from CSV") }
            }
        }
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Anki TSV interchange", fontWeight = FontWeight.SemiBold)
                Text("Exports Front, Back and Tags, and imports standard three-field Anki text files. Rich media and scheduling are not transferred.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = { ankiExportLauncher.launch("studyforge-anki.txt") }, modifier = Modifier.fillMaxWidth()) { Text("Export Anki TSV") }
                OutlinedButton(onClick = { ankiImportLauncher.launch(arrayOf("text/tab-separated-values", "text/plain", "application/octet-stream")) }, modifier = Modifier.fillMaxWidth()) { Text("Import Anki TSV") }
            }
        }
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Advanced StudyForge Question Pack (.sfq.json)", fontWeight = FontWeight.SemiBold)
                Text("Imports question content only, including supported rich blocks, multipart questions and numerical templates. Questions are previewed and added as Drafts; no backup, review, scheduling, collection or settings data is restored.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = { questionPackImportLauncher.launch(arrayOf("application/json", "text/json", "application/octet-stream", "text/plain")) }, modifier = Modifier.fillMaxWidth()) { Text("Import .sfq.json Question Pack") }
            }
        }
        Text("Keep a backup somewhere outside your phone as well. JSON is the only complete restore format. Uninstalling the app may remove its local database.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.School, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun parseOptions(json: String): List<String> = runCatching {
    val array = JSONArray(json)
    (0 until array.length()).map { array.optString(it) }
}.getOrDefault(emptyList())

private suspend fun exportQuestionTable(context: Context, questions: List<QuestionTableExportRow>, uri: Uri, anki: Boolean) {
    val content = if (anki) QuestionInterchange.exportAnkiTsvRows(questions) else QuestionInterchange.exportCsvRows(questions)
    context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(content) }
        ?: error("Unable to open the selected export location")
}

private suspend fun readQuestionTablePreview(
    context: Context,
    existing: List<QuestionContentIdentity>,
    uri: Uri,
    anki: Boolean
): QuestionInterchange.ImportPreview {
    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        ?: error("Unable to read the selected file")
    require(raw.length <= 20_000_000) { "The import file is too large (20 MB maximum)" }
    val preview = if (anki) QuestionInterchange.previewAnkiTsvWithExistingContent(raw, existing) else QuestionInterchange.previewCsvWithExistingContent(raw, existing)
    require(preview.totalRows <= 50_000) { "The file contains too many questions" }
    return preview
}

private suspend fun importQuestionTable(
    database: StudyDatabase,
    preview: QuestionInterchange.ImportPreview
): TableImportResult {
    require(preview.canImport) { "No valid, non-duplicate rows to import" }
    val dao = database.dao()
    var updatedCount = 0
    database.withTransaction {
        // Import files can contain tens of thousands of rows. Fetch only matching
        // existing records, in SQLite-safe chunks, rather than materializing the library.
        val incomingIds = preview.rows.mapNotNull { it.id.takeIf(String::isNotBlank) }.distinct()
        val existing = incomingIds.chunked(900).flatMap { dao.getQuestionsByIds(it) }.associateBy { it.id }
        val imported = preview.rows.map { row ->
            val id = row.id.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
            val old = existing[id]
            val options = row.options.split('|').map { it.trim() }.filter { it.isNotBlank() }
            val type = row.type.takeIf {
                QuestionFormatRegistry.canonicalType(it) in setOf("Flashcard", "MCQ", "Multi-select", "Matching", "Ordering", "True/False", "Numerical", "Cloze")
            } ?: "Flashcard"
            val cleanStatus = row.status.takeIf { it in setOf("Draft", "Verified", "Unverified", "Incorrect", "Archived") } ?: "Draft"
            QuestionEntity(
                id = id, prompt = row.prompt.take(100_000), answer = row.answer.take(100_000),
                explanation = row.explanation.take(100_000), subject = row.subject.take(120), chapter = row.chapter.take(120),
                topic = row.topic.take(120), type = type, optionsJson = JSONArray(options).toString(), latex = row.latex.take(20_000),
                tagsCsv = row.tags.take(1000), status = cleanStatus, createdAt = old?.createdAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(), reviewCount = old?.reviewCount ?: 0, lastReviewedAt = old?.lastReviewedAt,
                dueAt = old?.dueAt, intervalDays = old?.intervalDays ?: 0.0, easeFactor = old?.easeFactor ?: 2.5,
                repetitions = old?.repetitions ?: 0, lapseCount = old?.lapseCount ?: 0, learningState = old?.learningState ?: "New",
                learningStepIndex = old?.learningStepIndex ?: -1, correctCount = old?.correctCount ?: 0, incorrectCount = old?.incorrectCount ?: 0,
                fsrsStability = old?.fsrsStability ?: 0.0, fsrsDifficulty = old?.fsrsDifficulty ?: 0.0,
                difficulty = row.difficulty.takeIf { it in setOf("Unrated", "Easy", "Medium", "Hard") } ?: "Unrated", exam = row.exam.take(120),
                sourceTitle = row.sourceTitle.take(300).ifBlank { old?.sourceTitle.orEmpty() },
                sourceDetail = row.sourceDetail.take(1000).ifBlank { old?.sourceDetail.orEmpty() }
            )
        }
        val changedExisting = imported.mapNotNull { updated ->
            val old = existing[updated.id] ?: return@mapNotNull null
            updatedCount++
            old.takeIf { old.copy(updatedAt = updated.updatedAt) != updated }
        }
        // History snapshots for large CSV/TSV updates are hydrated in batches rather
        // than issuing three dependency queries and one version query per row.
        val changedIds = changedExisting.map { it.id }
        val oldBlocks = changedIds.chunked(900).flatMap { dao.getContentBlocksForQuestions(it) }.groupBy { it.questionId }
        val oldParts = changedIds.chunked(900).flatMap { dao.getQuestionPartsForQuestions(it) }.groupBy { it.questionId }
        val oldLinks = changedIds.chunked(900).flatMap { dao.getLinksForQuestions(it) }.groupBy { it.questionId }
        val nextVersions = changedIds.chunked(900).flatMap { dao.getNextQuestionVersionNumbers(it) }
            .associate { it.questionId to it.nextVersion }
        val savedAt = System.currentTimeMillis()
        val snapshots = changedExisting.map { old ->
            QuestionVersionEntity(
                id = UUID.randomUUID().toString(), questionId = old.id,
                versionNumber = nextVersions[old.id] ?: 1, savedAt = savedAt,
                snapshotJson = QuestionVersionRules.createSnapshot(
                    old, oldBlocks[old.id].orEmpty(), oldParts[old.id].orEmpty(),
                    oldLinks[old.id].orEmpty().map { it.collectionId }
                )
            )
        }
        if (snapshots.isNotEmpty()) dao.insertQuestionVersions(snapshots)
        dao.upsertQuestions(imported)
    }
    return TableImportResult(imported = preview.rows.size, updated = updatedCount, skipped = preview.skippedCount, issues = preview.issues)
}

internal suspend fun exportBackup(context: Context, database: StudyDatabase, uri: Uri) {
    // Read every table from one Room transaction. Without this snapshot, edits made
    // during export could produce a backup whose questions, links and dependent
    // records represent different moments in time.
    data class BackupSnapshot(
        val questions: List<QuestionEntity>,
        val collections: List<CollectionEntity>,
        val links: List<QuestionCollectionCrossRef>,
        val reviewLogs: List<ReviewLogEntity>,
        val settings: StudySettingsEntity,
        val savedPresets: List<SavedFilterPresetEntity>,
        val tags: List<TagEntity>,
        val contentBlocks: List<QuestionContentBlockEntity>,
        val questionParts: List<QuestionPartEntity>,
        val sessionPresets: List<StudySessionPresetEntity>,
        val examAttempts: List<ExamAttemptEntity>,
        val questionVersions: List<QuestionVersionEntity>
    )
    val snapshot = database.withTransaction {
        val dao = database.dao()
        BackupSnapshot(
            questions = dao.getAllQuestions(),
            collections = dao.getAllCollections(),
            links = dao.getAllLinks(),
            reviewLogs = dao.getAllReviewLogs(),
            settings = dao.getSettings() ?: StudySettingsEntity.DEFAULT,
            savedPresets = dao.getAllSavedFilterPresets(),
            tags = dao.getAllTags(),
            contentBlocks = dao.getAllContentBlocks(),
            questionParts = dao.getAllQuestionParts(),
            sessionPresets = dao.getAllStudySessionPresets(),
            examAttempts = dao.getAllExamAttempts(),
            questionVersions = dao.getAllQuestionVersions()
        )
    }
    val questions = snapshot.questions
    val collections = snapshot.collections
    val links = snapshot.links
    val reviewLogs = snapshot.reviewLogs
    val settings = snapshot.settings
    val savedPresets = snapshot.savedPresets
    val tags = snapshot.tags
    val contentBlocks = snapshot.contentBlocks
    val questionParts = snapshot.questionParts
    val sessionPresets = snapshot.sessionPresets
    val examAttempts = snapshot.examAttempts
    val questionVersions = snapshot.questionVersions
    val root = JSONObject().put("app", "StudyForge").put("schemaVersion", 15).put("exportedAt", System.currentTimeMillis())
    root.put("questions", JSONArray().apply {
        questions.forEach { q -> put(JSONObject()
            .put("id", q.id).put("prompt", q.prompt).put("answer", q.answer).put("explanation", q.explanation)
            .put("subject", q.subject).put("chapter", q.chapter).put("topic", q.topic).put("type", q.type)
            .put("optionsJson", q.optionsJson).put("latex", q.latex).put("tagsCsv", q.tagsCsv).put("status", q.status)
            .put("createdAt", q.createdAt).put("updatedAt", q.updatedAt).put("reviewCount", q.reviewCount)
            .put("lastReviewedAt", q.lastReviewedAt ?: JSONObject.NULL)
            .put("dueAt", q.dueAt ?: JSONObject.NULL).put("intervalDays", q.intervalDays).put("easeFactor", q.easeFactor)
            .put("repetitions", q.repetitions).put("lapseCount", q.lapseCount).put("learningState", q.learningState)
            .put("correctCount", q.correctCount).put("incorrectCount", q.incorrectCount)
            .put("fsrsStability", q.fsrsStability).put("fsrsDifficulty", q.fsrsDifficulty)
            .put("difficulty", q.difficulty).put("exam", q.exam).put("learningStepIndex", q.learningStepIndex)
            .put("sourceTitle", q.sourceTitle).put("sourceDetail", q.sourceDetail)) }
    })
    root.put("collections", JSONArray().apply {
        collections.forEach { c -> put(JSONObject().put("id", c.id).put("name", c.name).put("description", c.description).put("createdAt", c.createdAt)) }
    })
    root.put("links", JSONArray().apply { links.forEach { put(JSONObject().put("questionId", it.questionId).put("collectionId", it.collectionId)) } })
    root.put("reviewLogs", JSONArray().apply {
        reviewLogs.forEach { log -> put(JSONObject()
            .put("id", log.id).put("questionId", log.questionId).put("reviewedAt", log.reviewedAt)
            .put("rating", log.rating).put("wasCorrect", log.wasCorrect ?: JSONObject.NULL)
            .put("mistakeCategory", log.mistakeCategory).put("reviewMode", log.reviewMode)
            .put("scheduledDueAt", log.scheduledDueAt ?: JSONObject.NULL)) }
    })
    root.put("settings", JSONObject()
        .put("desiredRetention", settings.desiredRetention).put("maxIntervalDays", settings.maxIntervalDays)
        .put("newCardsPerDay", settings.newCardsPerDay).put("reviewCardsPerDay", settings.reviewCardsPerDay)
        .put("reviewOrder", settings.reviewOrder).put("learningStepsMinutesCsv", settings.learningStepsMinutesCsv)
        .put("relearningStepsMinutesCsv", settings.relearningStepsMinutesCsv).put("examQuestionCount", settings.examQuestionCount)
        .put("examDurationMinutes", settings.examDurationMinutes).put("examRandomize", settings.examRandomize))
    root.put("tags", JSONArray().apply { tags.forEach { put(JSONObject().put("id", it.id).put("name", it.name).put("createdAt", it.createdAt)) } })
    root.put("savedFilterPresets", JSONArray().apply {
        savedPresets.forEach { preset ->
            put(JSONObject()
                .put("id", preset.id)
                .put("name", preset.name)
                .put("query", preset.query)
                .put("type", preset.type)
                .put("status", preset.status)
                .put("subject", preset.subject)
                .put("chapter", preset.chapter)
                .put("topic", preset.topic)
                .put("tag", preset.tag)
                .put("collectionId", preset.collectionId ?: JSONObject.NULL)
                .put("difficulty", preset.difficulty)
                .put("exam", preset.exam)
                .put("performance", preset.performance)
                .put("sourceTitle", preset.sourceTitle)
                .put("sourceDetail", preset.sourceDetail)
                .put("createdAfter", preset.createdAfter).put("createdBefore", preset.createdBefore)
                .put("updatedAfter", preset.updatedAfter).put("updatedBefore", preset.updatedBefore)
                .put("createdAt", preset.createdAt)
                .put("updatedAt", preset.updatedAt))
        }
    })
    root.put("contentBlocks", JSONArray().apply {
        contentBlocks.forEach { block -> put(JSONObject()
            .put("id", block.id).put("questionId", block.questionId).put("position", block.position)
            .put("kind", block.kind).put("text", block.text).put("mediaBase64", block.mediaBase64)
            .put("mediaMimeType", block.mediaMimeType).put("altText", block.altText)) }
    })
    root.put("questionParts", JSONArray().apply {
        questionParts.forEach { part -> put(JSONObject()
            .put("id", part.id).put("questionId", part.questionId).put("position", part.position)
            .put("prompt", part.prompt).put("answer", part.answer).put("explanation", part.explanation)
            .put("points", part.points).put("optionsJson", part.optionsJson)
            .put("absoluteTolerance", part.absoluteTolerance).put("relativeTolerance", part.relativeTolerance).put("acceptedAnswers", part.acceptedAnswers)) }
    })
    root.put("studySessionPresets", JSONArray().apply {
        sessionPresets.forEach { preset -> put(JSONObject()
            .put("id", preset.id).put("name", preset.name).put("mode", preset.mode)
            .put("subject", preset.subject).put("chapter", preset.chapter).put("topic", preset.topic)
            .put("tag", preset.tag).put("difficulty", preset.difficulty).put("exam", preset.exam)
            .put("questionType", preset.questionType).put("status", preset.status).put("performance", preset.performance)
            .put("collectionId", preset.collectionId).put("questionLimit", preset.questionLimit).put("createdAt", preset.createdAt).put("updatedAt", preset.updatedAt)) }
    })
    root.put("questionVersions", JSONArray().apply {
        questionVersions.forEach { version -> put(JSONObject()
            .put("id", version.id).put("questionId", version.questionId).put("versionNumber", version.versionNumber)
            .put("savedAt", version.savedAt).put("snapshotJson", version.snapshotJson)) }
    })
    root.put("examAttempts", JSONArray().apply {
        examAttempts.forEach { attempt -> put(JSONObject()
            .put("id", attempt.id).put("startedAt", attempt.startedAt).put("completedAt", attempt.completedAt)
            .put("durationSeconds", attempt.durationSeconds).put("questionCount", attempt.questionCount)
            .put("answeredCount", attempt.answeredCount).put("markedCount", attempt.markedCount)
            .put("earnedPoints", attempt.earnedPoints).put("possiblePoints", attempt.possiblePoints)
            .put("scorePercent", attempt.scorePercent).put("itemsJson", attempt.itemsJson).put("label", attempt.label)) }
    })
    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(root.toString(2)) }
        ?: error("Could not open the selected file for writing")
}

internal suspend fun importBackup(context: Context, database: StudyDatabase, uri: Uri) {
    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        ?: error("Could not read the selected file")
    val root = JSONObject(raw)
    require(root.optString("app") == "StudyForge") { "This file is not a StudyForge backup" }
    val schemaVersion = root.optInt("schemaVersion", -1)
    require(schemaVersion in 1..15) { "Unsupported backup version" }
    val questions = mutableListOf<QuestionEntity>()
    // The question array is the required core of every backup schema. Do not accept a
    // missing or wrongly typed field as an empty backup and partially merge its side data.
    val qArray = root.optJSONArray("questions")
        ?: error("Backup question list is missing or invalid")
    for (i in 0 until qArray.length()) {
        val o = qArray.getJSONObject(i)
        questions += QuestionEntity(
            id = o.getString("id"), prompt = o.optString("prompt"), answer = o.optString("answer"),
            explanation = o.optString("explanation"), subject = o.optString("subject"), chapter = o.optString("chapter"),
            topic = o.optString("topic"), type = o.optString("type", "Flashcard"), optionsJson = o.optString("optionsJson", "[]"),
            latex = o.optString("latex"), tagsCsv = o.optString("tagsCsv"), status = o.optString("status", "Draft"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()), updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
            reviewCount = o.optInt("reviewCount", 0), lastReviewedAt = if (o.isNull("lastReviewedAt")) null else o.optLong("lastReviewedAt"),
            dueAt = if (o.isNull("dueAt")) null else o.optLong("dueAt"),
            intervalDays = o.optDouble("intervalDays", 0.0), easeFactor = o.optDouble("easeFactor", 2.5),
            repetitions = o.optInt("repetitions", 0), lapseCount = o.optInt("lapseCount", 0),
            learningState = o.optString("learningState", "New"), correctCount = o.optInt("correctCount", 0),
            incorrectCount = o.optInt("incorrectCount", 0),
            fsrsStability = o.optDouble("fsrsStability", 0.0), fsrsDifficulty = o.optDouble("fsrsDifficulty", 0.0),
            difficulty = o.optString("difficulty", "Unrated").takeIf { it in setOf("Unrated", "Easy", "Medium", "Hard") } ?: "Unrated",
            exam = o.optString("exam").take(120),
            sourceTitle = if (schemaVersion >= 13) o.optString("sourceTitle").take(300) else "",
            sourceDetail = if (schemaVersion >= 13) o.optString("sourceDetail").take(1000) else "",
            learningStepIndex = o.optInt("learningStepIndex", -1).coerceAtLeast(-1)
        )
    }
    // Question IDs are the merge key for every dependent backup record. Reject blank or
    // duplicate identities before the transaction so no row can overwrite another question.
    BackupQuestionIdentityRules.validate(questions)?.let { issue ->
        error("Backup question identity validation failed: $issue")
    }
    // Validate the new structured question type before any import transaction can replace user data.
    questions.forEach { question ->
        QuestionAuthoringRules.validateImportedMultiSelect(question)?.let { issue -> error("Question ${question.id}: $issue") }
        QuestionAuthoringRules.validateImportedMatchingOrdering(question)?.let { issue -> error("Question ${question.id}: $issue") }
    }
    val collections = mutableListOf<CollectionEntity>()
    val cArray = root.optJSONArray("collections") ?: JSONArray()
    for (i in 0 until cArray.length()) {
        // Optional historical rows can be partially corrupted; ignore non-object entries.
        val o = cArray.optJSONObject(i) ?: continue
        collections += CollectionEntity(o.getString("id"), o.optString("name"), o.optString("description"), o.optLong("createdAt", System.currentTimeMillis()))
    }
    BackupCollectionIdentityRules.validate(collections)?.let { issue ->
        error("Backup collection identity validation failed: $issue")
    }
    val links = mutableListOf<QuestionCollectionCrossRef>()
    val lArray = root.optJSONArray("links") ?: JSONArray()
    for (i in 0 until lArray.length()) {
        // Optional historical rows can be partially corrupted; ignore non-object entries.
        val o = lArray.optJSONObject(i) ?: continue
        links += QuestionCollectionCrossRef(o.getString("questionId"), o.getString("collectionId"))
    }
    val reviewLogs = mutableListOf<ReviewLogEntity>()
    val reviewArray = root.optJSONArray("reviewLogs") ?: JSONArray()
    for (i in 0 until reviewArray.length()) {
        // Optional historical rows can be partially corrupted; ignore non-object entries.
        val o = reviewArray.optJSONObject(i) ?: continue
        reviewLogs += ReviewLogEntity(
            id = o.getString("id"), questionId = o.getString("questionId"),
            reviewedAt = o.optLong("reviewedAt", System.currentTimeMillis()), rating = o.optString("rating", "Good"),
            wasCorrect = if (o.isNull("wasCorrect")) null else o.optBoolean("wasCorrect"),
            mistakeCategory = o.optString("mistakeCategory"), reviewMode = o.optString("reviewMode", "Review"),
            scheduledDueAt = if (o.isNull("scheduledDueAt")) null else o.optLong("scheduledDueAt")
        )
    }
    val settingsObject = root.optJSONObject("settings")
    val importedSettings = settingsObject?.let { o -> StudySettingsEntity(
        desiredRetention = o.optDouble("desiredRetention", 0.90).coerceIn(0.80, 0.97),
        maxIntervalDays = o.optInt("maxIntervalDays", 36500).coerceIn(1, 36500),
        newCardsPerDay = o.optInt("newCardsPerDay", 20).coerceIn(0, 500),
        reviewCardsPerDay = o.optInt("reviewCardsPerDay", 200).coerceIn(0, 2000),
        reviewOrder = o.optString("reviewOrder", "Due first"),
        learningStepsMinutesCsv = o.optString("learningStepsMinutesCsv", "10"),
        relearningStepsMinutesCsv = o.optString("relearningStepsMinutesCsv", "10"),
        examQuestionCount = o.optInt("examQuestionCount", 20).coerceIn(1, 200),
        examDurationMinutes = o.optInt("examDurationMinutes", 30).coerceIn(1, 240),
        examRandomize = o.optBoolean("examRandomize", true)
    ) }
    val importedTags = mutableListOf<TagEntity>()
    val tagArray = root.optJSONArray("tags") ?: JSONArray()
    for (i in 0 until tagArray.length()) {
        // Optional historical rows can be partially corrupted; ignore non-object entries.
        val o = tagArray.optJSONObject(i) ?: continue
        val name = o.optString("name").trim().take(40)
        if (name.isNotBlank() && importedTags.none { it.name.equals(name, ignoreCase = true) }) importedTags += TagEntity(name.lowercase(), name, o.optLong("createdAt", System.currentTimeMillis()))
    }
    val savedPresets = mutableListOf<SavedFilterPresetEntity>()
    val presetArray = root.optJSONArray("savedFilterPresets") ?: JSONArray()
    for (i in 0 until presetArray.length()) {
        // Optional historical rows can be partially corrupted; ignore non-object entries.
        val o = presetArray.optJSONObject(i) ?: continue
        val safeName = o.optString("name").trim().take(50)
        if (safeName.isNotBlank()) {
            savedPresets += SavedFilterPresetEntity(
                id = o.optString("id").takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
                name = safeName, query = o.optString("query").take(300),
                type = o.optString("type", "All").take(30), status = o.optString("status", "All").take(30),
                subject = o.optString("subject").take(120), chapter = o.optString("chapter").take(120),
                topic = o.optString("topic").take(120), tag = o.optString("tag").take(80),
                collectionId = if (o.isNull("collectionId")) null else o.optString("collectionId"),
                difficulty = o.optString("difficulty", "All").take(20), exam = o.optString("exam").take(120),
                performance = o.optString("performance", "All").take(30),
                sourceTitle = o.optString("sourceTitle").take(300), sourceDetail = o.optString("sourceDetail").take(1000),
                createdAfter = o.optString("createdAfter").take(10), createdBefore = o.optString("createdBefore").take(10),
                updatedAfter = o.optString("updatedAfter").take(10), updatedBefore = o.optString("updatedBefore").take(10),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }
    }
    BackupPresetIdentityRules.validateSavedFilters(savedPresets)?.let { issue ->
        error("Backup saved-filter preset integrity check failed: $issue")
    }
    val importedContentBlocks = mutableListOf<QuestionContentBlockEntity>()
    val contentArrayPayload = root.optJSONArray("contentBlocks")
    // A missing, wrongly typed, or partially malformed optional array is not a complete
    // snapshot. Preserve existing device rows instead of interpreting it as an intentional clear.
    var contentBlocksPayloadComplete = contentArrayPayload != null
    val contentArray = contentArrayPayload ?: JSONArray()
    for (i in 0 until contentArray.length()) {
        val o = contentArray.optJSONObject(i)
        if (o == null) {
            contentBlocksPayloadComplete = false
            continue
        }
        val allowedKinds = setOf("text", "heading", "latex", "image", "table", "graph", "list", "divider", "derivation", "numerical_template")
        val kind = o.optString("kind", "text").trim().take(30).lowercase().let { if (it in allowedKinds) it else "text" }
        // Match the editor's 1.5 MB image limit and reject malformed Base64 before Room writes it.
        // A non-empty but invalid image is not an intentional empty image: mark the whole
        // advanced-content snapshot incomplete so existing device blocks are preserved.
        val rawMediaBase64 = o.optString("mediaBase64")
        val sanitizedMediaBase64 = MediaImportRules.sanitizeBase64Image(rawMediaBase64)
        if (rawMediaBase64.isNotBlank() && sanitizedMediaBase64 == null) {
            contentBlocksPayloadComplete = false
        }
        val encoded = sanitizedMediaBase64.orEmpty()
        importedContentBlocks += QuestionContentBlockEntity(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            questionId = o.getString("questionId"), position = o.optInt("position", i).coerceAtLeast(0),
            kind = kind, text = o.optString("text").take(if (kind == "numerical_template") NumericalTemplateCodec.MAX_PAYLOAD_CHARS else 100_000), mediaBase64 = encoded,
            mediaMimeType = o.optString("mediaMimeType").take(100).takeIf { it.startsWith("image/") }.orEmpty(), altText = o.optString("altText").take(500)
        )
    }
    // Validate each parsed block even when an optional snapshot is incomplete. Required
    // format-to-payload relationships are enforced only for complete snapshots below.
    val importedQuestionParts = mutableListOf<QuestionPartEntity>()
    val partsArrayPayload = root.optJSONArray("questionParts")
    var questionPartsPayloadComplete = partsArrayPayload != null
    val partsArray = partsArrayPayload ?: JSONArray()
    for (i in 0 until partsArray.length()) {
        val o = partsArray.optJSONObject(i)
        if (o == null) {
            questionPartsPayloadComplete = false
            continue
        }
        val points = o.optDouble("points", 1.0)
        require(points.isFinite() && points in 0.0000001..10000.0) { "Question part ${i + 1} has invalid points." }
        val absoluteTolerance = o.optDouble("absoluteTolerance", 0.0)
        require(absoluteTolerance.isFinite() && absoluteTolerance >= 0.0) { "Question part ${i + 1} has invalid absolute tolerance." }
        val relativeTolerance = o.optDouble("relativeTolerance", 0.0)
        require(relativeTolerance.isFinite() && relativeTolerance in 0.0..1.0) { "Question part ${i + 1} has invalid relative tolerance." }
        importedQuestionParts += QuestionPartEntity(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
            questionId = o.getString("questionId"), position = o.optInt("position", i).coerceAtLeast(0),
            prompt = o.optString("prompt").take(100_000), answer = o.optString("answer").take(100_000),
            explanation = o.optString("explanation").take(100_000), points = points.coerceAtMost(10000.0),
            optionsJson = o.optString("optionsJson", "[]").take(100_000),
            absoluteTolerance = absoluteTolerance,
            relativeTolerance = relativeTolerance,
            acceptedAnswers = o.optString("acceptedAnswers").take(20_000)
        )
    }
    val importedSessionPresets = mutableListOf<StudySessionPresetEntity>()
    val sessionsArray = root.optJSONArray("studySessionPresets") ?: JSONArray()
    for (i in 0 until sessionsArray.length()) {
        // Optional historical rows can be partially corrupted; ignore non-object entries.
        val o = sessionsArray.optJSONObject(i) ?: continue
        val name = o.optString("name").trim().take(50)
        if (name.isNotBlank()) importedSessionPresets += StudySessionPresetEntity(
            id = o.optString("id").ifBlank { UUID.randomUUID().toString() }, name = name,
            mode = o.optString("mode", "Practice").take(30).takeIf { it in setOf("Due", "All", "Practice", "Random", "Ordered", "Topic", "Weakest", "Forgotten", "Step-by-step", "Exam") } ?: "Practice", subject = o.optString("subject").take(120),
            chapter = o.optString("chapter").take(120), topic = o.optString("topic").take(120),
            tag = o.optString("tag").take(80), difficulty = o.optString("difficulty", "All").take(20),
            exam = o.optString("exam").take(120), questionType = o.optString("questionType", "All").take(30),
            status = o.optString("status", "All").take(30), performance = o.optString("performance", "All").take(30),
            collectionId = o.optString("collectionId").take(100), questionLimit = o.optInt("questionLimit", 20).coerceIn(1, 500),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()), updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
        )
    }

    BackupPresetIdentityRules.validateStudySessions(importedSessionPresets)?.let { issue ->
        error("Backup study-session preset integrity check failed: $issue")
    }

    val importedExamAttempts = mutableListOf<ExamAttemptEntity>()
    if (schemaVersion >= 10) {
        val attemptsArray = root.optJSONArray("examAttempts") ?: JSONArray()
        for (i in 0 until attemptsArray.length()) {
            // Optional historical rows can be partially corrupted; ignore non-object entries.
            val o = attemptsArray.optJSONObject(i) ?: continue
            val possible = o.optDouble("possiblePoints", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
            val earned = o.optDouble("earnedPoints", 0.0).takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
            val score = o.optDouble("scorePercent", if (possible > 0.0) earned / possible * 100.0 else 0.0)
                .takeIf { it.isFinite() }?.coerceIn(0.0, 100.0) ?: 0.0
            val items = o.optString("itemsJson", "[]")
            // Reject malformed item snapshots rather than importing opaque invalid JSON.
            val itemSnapshots = JSONArray(items)
            ExamAttemptSnapshotRules.validate(itemSnapshots)?.let { issue ->
                error("Exam attempt ${o.optString("id")}: $issue")
            }
            importedExamAttempts += ExamAttemptEntity(
                id = o.optString("id").takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
                startedAt = o.optLong("startedAt", System.currentTimeMillis()),
                completedAt = o.optLong("completedAt", System.currentTimeMillis()),
                durationSeconds = o.optInt("durationSeconds", 0).coerceIn(0, 86_400),
                questionCount = o.optInt("questionCount", 0).coerceIn(0, 500),
                answeredCount = o.optInt("answeredCount", 0).coerceIn(0, o.optInt("questionCount", 0).coerceIn(0, 500)),
                markedCount = o.optInt("markedCount", 0).coerceIn(0, o.optInt("questionCount", 0).coerceIn(0, 500)),
                earnedPoints = earned.coerceAtMost(1_000_000.0), possiblePoints = possible.coerceAtMost(1_000_000.0),
                scorePercent = score, itemsJson = items, label = o.optString("label", "Timed exam").take(100)
            )
        }
    }

    val importedQuestionVersions = mutableListOf<QuestionVersionEntity>()
    if (schemaVersion >= 12) {
        val versionsArray = root.optJSONArray("questionVersions") ?: JSONArray()
        require(versionsArray.length() <= 100_000) { "Too many question versions in backup" }
        for (i in 0 until versionsArray.length()) {
            // Optional historical rows can be partially corrupted; ignore non-object entries.
            val o = versionsArray.optJSONObject(i) ?: continue
            val snapshot = o.optString("snapshotJson")
            require(snapshot.length <= 20_000_000) { "A question version snapshot is too large" }
            val snapshotObject = JSONObject(snapshot)
            val versionId = o.optString("id").take(100)
            val questionId = o.optString("questionId").take(100)
            require(versionId.isNotBlank()) { "Question version ID is missing" }
            require(questionId.isNotBlank() && snapshotObject.optString("id") == questionId) { "Question version identity is invalid" }
            val snapshotIssue = QuestionVersionRules.validateSnapshot(snapshot, questionId)
            require(snapshotIssue == null) { "Question version $questionId is invalid: ${snapshotIssue ?: "unknown validation error"}" }
            importedQuestionVersions += QuestionVersionEntity(
                id = versionId,
                questionId = questionId,
                versionNumber = o.optInt("versionNumber", 1).coerceAtLeast(1),
                savedAt = o.optLong("savedAt", System.currentTimeMillis()), snapshotJson = snapshot
            )
        }
    }

    BackupAdvancedIntegrityRules.validate(questions, importedContentBlocks, importedQuestionParts, importedQuestionVersions)?.let { issue ->
        error("Backup advanced-content integrity check failed: $issue")
    }
    BackupAdvancedIntegrityRules.validateQuestionPayloads(
        questions, importedContentBlocks, importedQuestionParts,
        contentBlocksComplete = schemaVersion >= 8 && contentBlocksPayloadComplete,
        questionPartsComplete = schemaVersion >= 8 && questionPartsPayloadComplete
    )?.let { issue -> error("Backup question-payload validation failed: $issue") }

    database.withTransaction {
        val dao = database.dao()
        // A backup restore only needs existing rows whose IDs occur in the backup.
        // This avoids loading every question entity for a small incremental restore.
        val importedQuestionIds = questions.map { it.id }
        val existingById = importedQuestionIds.chunked(900)
            .flatMap { dao.getQuestionsByIds(it) }.associateBy { it.id }
        val safeQuestions = questions.map { imported ->
            val existing = existingById[imported.id]
            if (existing == null) imported else imported.copy(
                fsrsStability = if (schemaVersion < 3) existing.fsrsStability else imported.fsrsStability,
                fsrsDifficulty = if (schemaVersion < 3) existing.fsrsDifficulty else imported.fsrsDifficulty,
                difficulty = if (schemaVersion < 4) existing.difficulty else imported.difficulty,
                exam = if (schemaVersion < 4) existing.exam else imported.exam,
                learningStepIndex = if (schemaVersion < 5) existing.learningStepIndex else imported.learningStepIndex,
                sourceTitle = if (schemaVersion < 13) existing.sourceTitle else imported.sourceTitle,
                sourceDetail = if (schemaVersion < 13) existing.sourceDetail else imported.sourceDetail
            )
        }
        // Snapshot dependencies are fetched in batches, replacing up to three DAO
        // round trips per changed question with a small number of bounded queries.
        val existingIds = existingById.keys.toList()
        val oldBlocksByQuestion = existingIds.chunked(900)
            .flatMap { dao.getContentBlocksForQuestions(it) }.groupBy { it.questionId }
        val oldPartsByQuestion = existingIds.chunked(900)
            .flatMap { dao.getQuestionPartsForQuestions(it) }.groupBy { it.questionId }
        val oldLinksByQuestion = existingIds.chunked(900)
            .flatMap { dao.getLinksForQuestions(it) }.groupBy { it.questionId }
        val incomingBlocksByQuestion = importedContentBlocks.groupBy { it.questionId }
        val incomingPartsByQuestion = importedQuestionParts.groupBy { it.questionId }
        val pendingVersionSnapshots = safeQuestions.mapNotNull { incoming ->
            val old = existingById[incoming.id] ?: return@mapNotNull null
            val oldBlocks = oldBlocksByQuestion[incoming.id].orEmpty().sortedBy { it.position }
            val oldParts = oldPartsByQuestion[incoming.id].orEmpty().sortedBy { it.position }
            val incomingBlocks = incomingBlocksByQuestion[incoming.id].orEmpty().sortedBy { it.position }
            val incomingParts = incomingPartsByQuestion[incoming.id].orEmpty().sortedBy { it.position }
            val changed = old.copy(updatedAt = incoming.updatedAt) != incoming ||
                (schemaVersion >= 8 && contentBlocksPayloadComplete && incomingBlocks != oldBlocks) ||
                (schemaVersion >= 8 && questionPartsPayloadComplete && incomingParts != oldParts)
            if (changed) old.id to QuestionVersionRules.createSnapshot(
                old, oldBlocks, oldParts, oldLinksByQuestion[incoming.id].orEmpty().map { it.collectionId }
            ) else null
        }
        dao.upsertQuestions(safeQuestions)
        dao.upsertCollections(collections)
        if (schemaVersion >= 8) {
            val restoredQuestionIds = safeQuestions.map { it.id }.toSet()
            // All dependent rows were validated against incoming question identities
            // before the transaction; no full-library scan is needed here.
            if (contentBlocksPayloadComplete) {
                for (questionIdChunk in restoredQuestionIds.toList().chunked(900)) dao.deleteContentBlocksForQuestions(questionIdChunk)
                dao.upsertContentBlocks(importedContentBlocks.filter { it.questionId in restoredQuestionIds }.distinctBy { it.questionId to it.position })
            }
            if (questionPartsPayloadComplete) {
                for (questionIdChunk in restoredQuestionIds.toList().chunked(900)) dao.deleteQuestionPartsForQuestions(questionIdChunk)
                dao.upsertQuestionParts(importedQuestionParts.filter { it.questionId in restoredQuestionIds }.distinctBy { it.questionId to it.position })
            }
            val sessionCollectionIds = importedSessionPresets.map { it.collectionId }
                .filter { it.isNotBlank() }
            val validSessionCollectionIds = sessionCollectionIds.distinct().chunked(900)
                .flatMap { dao.getExistingCollectionIds(it) }.toSet()
            dao.upsertStudySessionPresets(
                BackupPresetCollectionRules.reconcileStudySessions(importedSessionPresets, validSessionCollectionIds)
            )
        }
        if (schemaVersion >= 7 && importedTags.isNotEmpty()) dao.upsertTags(importedTags)
        if (schemaVersion >= 6 && savedPresets.isNotEmpty()) {
            // Collections have already been upserted above; one identity projection is
            // sufficient, and only incoming preset IDs need their existing metadata rows.
            val presetCollectionIds = savedPresets.mapNotNull { it.collectionId }.filter { it.isNotBlank() }
            val validCollectionIds = presetCollectionIds.distinct().chunked(900)
                .flatMap { dao.getExistingCollectionIds(it) }.toSet()
            val existingPresets = savedPresets.map { it.id }.distinct().chunked(900)
                .flatMap { dao.getSavedFilterPresetsByIds(it) }.associateBy { it.id }
            val safePresets = BackupPresetCollectionRules.reconcileSavedFilters(
                savedPresets.map { preset ->
                    val existing = existingPresets[preset.id]
                    preset.copy(
                        sourceTitle = if (schemaVersion < 14) existing?.sourceTitle.orEmpty() else preset.sourceTitle,
                        sourceDetail = if (schemaVersion < 14) existing?.sourceDetail.orEmpty() else preset.sourceDetail,
                        createdAfter = if (schemaVersion < 15) existing?.createdAfter.orEmpty() else preset.createdAfter,
                        createdBefore = if (schemaVersion < 15) existing?.createdBefore.orEmpty() else preset.createdBefore,
                        updatedAfter = if (schemaVersion < 15) existing?.updatedAfter.orEmpty() else preset.updatedAfter,
                        updatedBefore = if (schemaVersion < 15) existing?.updatedBefore.orEmpty() else preset.updatedBefore
                    )
                },
                validCollectionIds
            )
            dao.upsertSavedFilterPresets(safePresets)
        }
        // Link validation only needs identities referenced by this archive, not every
        // question and collection on the device. Collections already include imported rows.
        val referencedQuestionIds = links.map { it.questionId }.distinct()
        val availableQuestionIds = referencedQuestionIds.chunked(900)
            .flatMap { dao.getExistingQuestionIds(it) }.toSet()
        val referencedCollectionIds = links.map { it.collectionId }.distinct()
        val availableCollectionIds = referencedCollectionIds.chunked(900)
            .flatMap { dao.getExistingCollectionIds(it) }.toSet()
        BackupCollectionLinkRules.validate(links, availableQuestionIds, availableCollectionIds)?.let { issue ->
            error("Backup collection membership validation failed: $issue")
        }
        dao.insertLinks(BackupCollectionLinkRules.deduplicate(links))
        // Existing review-log ownership is relevant only for IDs supplied by this backup.
        // Scope identity reads to incoming IDs instead of materializing the full history table.
        val existingReviewLogQuestionIds = reviewLogs.map { it.id }.distinct().chunked(900)
            .flatMap { dao.getReviewLogIdentityRowsByIds(it) }
            .associate { it.id to it.questionId }
        // Review history may belong to an incoming question that has no collection link.
        // Resolve its own referenced question IDs independently; using only the collection-link
        // projection incorrectly rejected valid backups whenever a reviewed question was not
        // assigned to a collection. Incoming questions are already merged in this transaction.
        val reviewQuestionIds = reviewLogs.map { it.questionId }.distinct()
        val existingReviewQuestionIds = reviewQuestionIds.chunked(900)
            .flatMap { dao.getExistingQuestionIds(it) }.toSet()
        val availableReviewQuestionIds = BackupReviewLogRules.availableQuestionIds(
            importedQuestionIds.toSet(), existingReviewQuestionIds
        )
        BackupReviewLogRules.validate(reviewLogs, availableReviewQuestionIds, existingReviewLogQuestionIds)?.let { issue ->
            error("Backup review-history integrity check failed: $issue")
        }
        if (reviewLogs.isNotEmpty()) dao.insertReviewLogs(reviewLogs)
        if (importedExamAttempts.isNotEmpty()) {
            // Exam-attempt collision checks need only incoming stable IDs; snapshots remain intact.
            val existingAttemptStartedAt = importedExamAttempts.map { it.id }.distinct().chunked(900)
                .flatMap { dao.getExamAttemptIdentityRowsByIds(it) }
                .associate { it.id to it.startedAt }
            BackupExamAttemptRules.validate(importedExamAttempts, existingAttemptStartedAt)?.let { issue ->
                error("Backup exam-history integrity check failed: $issue")
            }
            dao.upsertExamAttempts(importedExamAttempts)
        }
        // Restore validation only needs history for incoming question IDs and stable version IDs.
        // Keep the queries bounded and merge by ID so a conflicting stable ID attached to a
        // different question is still detected without materializing unrelated history.
        val incomingVersionQuestionIds = importedQuestionVersions.map { it.questionId }.distinct()
        val incomingVersionIds = importedQuestionVersions.map { it.id }.distinct()
        val relevantQuestionVersionRows = (
            incomingVersionQuestionIds.chunked(900).flatMap { dao.getQuestionVersionIdentityRowsForQuestions(it) } +
                incomingVersionIds.chunked(900).flatMap { dao.getQuestionVersionIdentityRowsByIds(it) }
            ).distinctBy { it.id }
        BackupQuestionVersionRules.validateAgainstIdentityRows(importedQuestionVersions, relevantQuestionVersionRows)?.let { issue ->
            error("Backup question-version integrity check failed: $issue")
        }
        // Preserve the exact idempotency/collision rules while replacing repeated linear
        // scans and one-row writes with indexed in-memory state and one bulk insert.
        val occupiedVersionSlots = relevantQuestionVersionRows
            .mapTo(HashSet()) { it.questionId to it.versionNumber }
        val existingSnapshotSlots = relevantQuestionVersionRows
            .mapTo(HashSet()) { Triple(it.questionId, it.versionNumber, it.snapshotJson) }
        val nextVersionByQuestion = relevantQuestionVersionRows
            .groupingBy { it.questionId }
            .fold(0) { maxVersion, version -> maxOf(maxVersion, version.versionNumber) }
            .mapValues { (_, maxVersion) -> maxVersion + 1 }
            .toMutableMap()
        val versionsToInsert = ArrayList<QuestionVersionEntity>(importedQuestionVersions.size)
        BackupQuestionVersionRules.orderedForRestore(importedQuestionVersions).forEach { incomingVersion ->
            val snapshotSlot = Triple(incomingVersion.questionId, incomingVersion.versionNumber, incomingVersion.snapshotJson)
            if (snapshotSlot in existingSnapshotSlots) return@forEach
            val questionId = incomingVersion.questionId
            val safeVersion = if ((questionId to incomingVersion.versionNumber) in occupiedVersionSlots) {
                val nextVersion = nextVersionByQuestion[questionId] ?: 1
                incomingVersion.copy(id = UUID.randomUUID().toString(), versionNumber = nextVersion)
                    .also { nextVersionByQuestion[questionId] = nextVersion + 1 }
            } else incomingVersion
            occupiedVersionSlots += questionId to safeVersion.versionNumber
            existingSnapshotSlots += Triple(questionId, safeVersion.versionNumber, safeVersion.snapshotJson)
            val nextAvailable = safeVersion.versionNumber + 1
            nextVersionByQuestion[questionId] = maxOf(nextVersionByQuestion[questionId] ?: 1, nextAvailable)
            versionsToInsert += safeVersion
        }
        if (versionsToInsert.isNotEmpty()) dao.insertQuestionVersions(versionsToInsert)
        if (pendingVersionSnapshots.isNotEmpty()) {
            val pendingIds = pendingVersionSnapshots.map { it.first }
            val nextVersions = pendingIds.chunked(900).flatMap { dao.getNextQuestionVersionNumbers(it) }
                .associate { it.questionId to it.nextVersion }
            val savedAt = System.currentTimeMillis()
            dao.insertQuestionVersions(pendingVersionSnapshots.map { (questionId, snapshotJson) ->
                QuestionVersionEntity(
                    id = UUID.randomUUID().toString(), questionId = questionId,
                    versionNumber = nextVersions[questionId] ?: 1, savedAt = savedAt, snapshotJson = snapshotJson
                )
            })
        }
        if (importedSettings != null) dao.upsertSettings(importedSettings)
    }
}
