package com.studyforge.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.studyforge.app.data.StudyDao
import com.studyforge.app.data.StudyFailureLogEntity
import com.studyforge.app.data.StudyLogCursor
import com.studyforge.app.data.StudyLogQuery
import com.studyforge.app.data.StudyLogRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

private const val STUDY_LOG_PAGE_SIZE = 50

@Composable
fun StudyLogScreen(
    repository: StudyLogRepository,
    dao: StudyDao,
    onMarkRead: suspend (String) -> Unit,
    onMarkResolved: suspend (String) -> Unit,
    onMarkUnread: suspend (String) -> Unit,
    onReopenResolved: suspend (String) -> Unit,
    onRetryQuestion: (String) -> Unit,
    onClearResolved: suspend () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val aggregate by dao.observeStudyFailureLogAggregate().collectAsState(initial = com.studyforge.app.data.StudyLogAggregate(0, 0, 0, 0))
    val categories by dao.observeStudyFailureLogCategoryCounts().collectAsState(initial = emptyList())
    val incidents by dao.observeStudyFailureIncidentSummaries().collectAsState(initial = emptyList())
    val now = remember { System.currentTimeMillis() }
    val dayStart = Math.floorDiv(now, 86_400_000L) * 86_400_000L - 13L * 86_400_000L
    val trendDays by dao.observeStudyFailureTrendDays(dayStart).collectAsState(initial = emptyList())
    val categoryTrendDays by dao.observeStudyFailureCategoryTrendDays(dayStart).collectAsState(initial = emptyList())

    var resolution by remember { mutableStateOf("all") }
    var unreadOnly by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf<String?>(null) }
    var timeRange by remember { mutableStateOf("all") }
    var search by remember { mutableStateOf("") }
    var customStartDate by remember { mutableStateOf("") }
    var customEndDate by remember { mutableStateOf("") }
    var expandedLogIds by remember { mutableStateOf(emptySet<String>()) }
    var oldestFirst by remember { mutableStateOf(false) }
    var showInsights by remember { mutableStateOf(false) }
    var showClearConfirmation by remember { mutableStateOf(false) }
    var incidentKey by remember { mutableStateOf<Pair<String, String>?>(null) }
    var incidentEntries by remember { mutableStateOf<List<StudyFailureLogEntity>>(emptyList()) }
    var incidentIndex by remember { mutableStateOf(0) }
    var incidentLoading by remember { mutableStateOf(false) }
    var comparisonKeys by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
    var page by remember { mutableStateOf<List<StudyFailureLogEntity>>(emptyList()) }
    var totalMatching by remember { mutableStateOf(0) }
    var matchingUnreadCount by remember { mutableStateOf(0) }
    var matchingOpenCount by remember { mutableStateOf(0) }
    var matchingResolvedCount by remember { mutableStateOf(0) }
    var cursor by remember { mutableStateOf<StudyLogCursor?>(null) }
    var pageUpperBound by remember { mutableStateOf<StudyLogCursor?>(null) }
    var hasMore by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var refreshToken by remember { mutableStateOf(0) }

    val hasCustomDateInput = customStartDate.isNotBlank() || customEndDate.isNotBlank()
    val customDateRange = remember(customStartDate, customEndDate) { parseStudyLogDateRange(customStartDate, customEndDate) }
    val timeBounds = remember(timeRange, now, customDateRange, hasCustomDateInput) {
        when {
            hasCustomDateInput && customDateRange != null -> customDateRange
            hasCustomDateInput -> Long.MAX_VALUE to Long.MIN_VALUE
            timeRange == "24h" -> (now - 86_400_000L) to now
            timeRange == "7d" -> (now - 7L * 86_400_000L) to now
            timeRange == "30d" -> (now - 30L * 86_400_000L) to now
            else -> null
        }
    }
    val query = remember(resolution, unreadOnly, category, timeBounds, search, oldestFirst) {
        StudyLogQuery(
            resolution = resolution,
            unreadOnly = unreadOnly,
            category = category,
            startInclusive = timeBounds?.first,
            endExclusive = when {
                customDateRange != null && hasCustomDateInput -> customDateRange.second
                timeBounds != null -> timeBounds.second + 1L
                else -> null
            },
            search = search,
            oldestFirst = oldestFirst
        )
    }

    LaunchedEffect(query, refreshToken) {
        loading = true
        loadError = null
        page = emptyList()
        cursor = null
        pageUpperBound = null
        totalMatching = 0
        matchingUnreadCount = 0
        matchingOpenCount = 0
        matchingResolvedCount = 0
        try {
            val snapshot = repository.loadInitialSnapshot(query, STUDY_LOG_PAGE_SIZE)
            totalMatching = snapshot.totalCount
            matchingUnreadCount = snapshot.unreadCount
            matchingOpenCount = snapshot.openCount
            matchingResolvedCount = snapshot.resolvedCount
            pageUpperBound = snapshot.upperBound
            page = snapshot.rows
            val last = snapshot.rows.lastOrNull()
            cursor = last?.let { StudyLogCursor(it.occurredAt, it.id) }
            hasMore = snapshot.rows.size == STUDY_LOG_PAGE_SIZE && snapshot.rows.size < snapshot.totalCount
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            loadError = error.message ?: "Unable to load Study Log entries"
        } finally {
            loading = false
        }
    }

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val visibleUnread = page.count { !it.isRead }
    val visibleRead = page.count { it.isRead }
    val visibleResolved = page.count { it.isResolved }
    val visibleUnresolved = page.size - visibleResolved

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Study logs", style = MaterialTheme.typography.headlineSmall)
                Text("${aggregate.total} total · ${aggregate.unread} unread · ${aggregate.unresolved} unresolved · ${aggregate.resolved} resolved", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { scope.launch { repository.markMatchingRead(StudyLogQuery(), true); refreshToken++ } }, enabled = aggregate.unread > 0) { Text("Mark all read") }
                TextButton(onClick = { showClearConfirmation = true }, enabled = aggregate.resolved > 0) { Text("Clear resolved") }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "Showing ${page.size} of $totalMatching matching entries",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("study-log-visible-count")
            )
            if (hasMore && !loading) {
                TextButton(
                    onClick = {
                        scope.launch {
                            val requestQuery = query
                            val requestCursor = cursor ?: return@launch
                            val requestUpperBound = pageUpperBound
                            loading = true
                            loadError = null
                            try {
                                val next = repository.loadPage(requestQuery, requestCursor, STUDY_LOG_PAGE_SIZE, requestUpperBound)
                                if (query == requestQuery && cursor == requestCursor) {
                                    page = page + next
                                    val last = next.lastOrNull()
                                    cursor = last?.let { StudyLogCursor(it.occurredAt, it.id) } ?: cursor
                                    hasMore = next.size == STUDY_LOG_PAGE_SIZE && page.size < totalMatching
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (error: Exception) {
                                if (query == requestQuery && cursor == requestCursor) loadError = error.message ?: "Unable to load the next page"
                            } finally {
                                if (query == requestQuery) loading = false
                            }
                        }
                    },
                    modifier = Modifier.testTag("study-log-load-more")
                ) { Text("Load more") }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("all" to "All", "open" to "Open", "resolved" to "Resolved").forEach { (value, label) ->
                FilterChip(selected = resolution == value, onClick = { resolution = value }, label = { Text(label) })
            }
            FilterChip(selected = unreadOnly, onClick = { unreadOnly = !unreadOnly }, label = { Text("Unread") })
            FilterChip(selected = oldestFirst, onClick = { oldestFirst = !oldestFirst }, label = { Text(if (oldestFirst) "Oldest" else "Newest") })
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("all" to "All time", "24h" to "24h", "7d" to "7 days", "30d" to "30 days").forEach { (value, label) ->
                FilterChip(selected = timeRange == value, onClick = { timeRange = value }, label = { Text(label) })
            }
        }
        OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Search question, subject, chapter or error") })
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Custom date range · inclusive end date", style = MaterialTheme.typography.labelMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = customStartDate, onValueChange = { customStartDate = it.take(10); timeRange = "all" }, modifier = Modifier.weight(1f).testTag("study-log-custom-start-date"), singleLine = true, label = { Text("Start · YYYY-MM-DD") })
                OutlinedTextField(value = customEndDate, onValueChange = { customEndDate = it.take(10); timeRange = "all" }, modifier = Modifier.weight(1f).testTag("study-log-custom-end-date"), singleLine = true, label = { Text("End · YYYY-MM-DD") })
            }
            if (hasCustomDateInput && customDateRange == null) Text("Enter both valid dates, with start on or before end.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("study-log-custom-date-error"))
            if (hasCustomDateInput) TextButton(onClick = { customStartDate = ""; customEndDate = "" }) { Text("Clear custom dates") }
        }
        if (categories.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = category == null, onClick = { category = null }, label = { Text("All categories") })
                categories.forEach { item ->
                    FilterChip(selected = category == item.category, onClick = { category = if (category == item.category) null else item.category }, label = { Text("${item.category} (${item.count})") })
                }
            }
        }
        Card(Modifier.fillMaxWidth().testTag("study-log-failure-insights")) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Failure insights", style = MaterialTheme.typography.titleSmall)
                    TextButton(onClick = { showInsights = !showInsights }, modifier = Modifier.testTag("study-log-toggle-failure-insights")) { Text(if (showInsights) "Hide" else "View") }
                }
                if (showInsights) {
                    val daily = (0L..13L).map { day -> trendDays.firstOrNull { it.dayIndex == Math.floorDiv(now, 86_400_000L) - (13L - day) }?.count ?: 0 }
                    Text("Failure trends · last 7 days: ${daily.takeLast(7).sum()} · previous 7 days: ${daily.take(7).sum()}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("study-log-trend-period-summary"))
                    categories.take(8).forEach { Text("${it.category.replace('_', ' ')} · ${it.count}", style = MaterialTheme.typography.bodySmall) }
                    Text("Category changes vs previous 7 days", style = MaterialTheme.typography.labelMedium)
                    categoryTrendDays.groupBy { it.category }.map { (name, rows) ->
                        val currentStart = Math.floorDiv(now, 86_400_000L) - 6L
                        val previousStart = currentStart - 7L
                        val current = rows.filter { it.dayIndex >= currentStart }.sumOf { it.count }
                        val previous = rows.filter { it.dayIndex in previousStart until currentStart }.sumOf { it.count }
                        Triple(name, current, previous)
                    }.sortedByDescending { it.second - it.third }.take(5).forEach { (name, current, previous) ->
                        val delta = current - previous
                        Text("${name.replace('_', ' ')} · $current now / $previous before · ${if (delta > 0) "+$delta" else delta}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Recurring incidents", style = MaterialTheme.typography.labelMedium)
                    if (incidents.isEmpty()) Text("No repeated question/category incidents yet.", style = MaterialTheme.typography.bodySmall)
                    incidents.take(8).forEach { incident ->
                        TextButton(onClick = {
                            incidentKey = incident.questionId to incident.failureCategory
                            incidentLoading = true
                            scope.launch {
                                try {
                                    incidentEntries = repository.loadIncident(incident.questionId, incident.failureCategory)
                                    incidentIndex = incidentEntries.lastIndex.coerceAtLeast(0)
                                } catch (_: Exception) {
                                    incidentEntries = emptyList()
                                } finally {
                                    incidentLoading = false
                                }
                            }
                        }, modifier = Modifier.fillMaxWidth().testTag("study-log-incident-${incident.questionId}-${incident.failureCategory}")) {
                            Text("${incident.failureCategory.replace('_', ' ')} · ${incident.failureCount} · ${incident.questionPrompt.take(72)}")
                        }
                        Text("First ${DateFormat.getDateTimeInstance().format(Date(incident.firstOccurredAt))} · latest ${DateFormat.getDateTimeInstance().format(Date(incident.lastOccurredAt))} · ${incident.unresolvedCount} open / ${incident.resolvedCount} resolved", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = {
                            val key = incident.questionId to incident.failureCategory
                            comparisonKeys = when {
                                key in comparisonKeys -> comparisonKeys - key
                                comparisonKeys.size < 2 -> comparisonKeys + key
                                else -> comparisonKeys.drop(1) + key
                            }
                        }) { Text(if ((incident.questionId to incident.failureCategory) in comparisonKeys) "Remove comparison" else "Compare incident") }
                    }
                }
            }
        }
        if (incidentKey != null) {
            Card(Modifier.fillMaxWidth().testTag("study-log-investigation-navigation")) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Incident history · ${incidentKey!!.second.replace('_', ' ')}")
                    if (incidentLoading) Text("Loading incident history…")
                    else if (incidentEntries.isEmpty()) Text("No occurrences found.")
                    else {
                        val item = incidentEntries.getOrNull(incidentIndex)
                        Text("Occurrence ${incidentIndex + 1} of ${incidentEntries.size}")
                        item?.let { Text("${DateFormat.getDateTimeInstance().format(Date(it.occurredAt))} · ${it.message}") }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { incidentIndex = (incidentIndex - 1).coerceAtLeast(0) }, enabled = incidentIndex > 0) { Text("Previous") }
                            TextButton(onClick = { incidentIndex = (incidentIndex + 1).coerceAtMost(incidentEntries.lastIndex) }, enabled = incidentIndex < incidentEntries.lastIndex) { Text("Next") }
                            TextButton(onClick = { incidentKey = null; incidentEntries = emptyList() }) { Text("Close") }
                        }
                    }
                }
            }
        }
        if (comparisonKeys.isNotEmpty()) {
            val selected = comparisonKeys.mapNotNull { key -> incidents.firstOrNull { it.questionId == key.first && it.failureCategory == key.second } }
            Card(Modifier.fillMaxWidth().testTag("study-log-incident-comparison")) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Incident comparison · ${selected.size}/2", style = MaterialTheme.typography.labelMedium)
                    selected.forEachIndexed { index, incident ->
                        Text("${if (index == 0) "A" else "B"} · ${incident.failureCategory.replace('_', ' ')} · ${incident.failureCount} failures · ${incident.unresolvedCount} unresolved / ${incident.resolvedCount} resolved", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { comparisonKeys = emptyList() }) { Text("Clear comparison") }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { scope.launch { repository.markMatchingRead(query.copy(unreadOnly = true), true); refreshToken++ } }, enabled = matchingUnreadCount > 0) { Text("Mark matching read") }
                TextButton(onClick = { scope.launch { repository.markMatchingResolved(query.copy(resolution = "open"), true); refreshToken++ } }, enabled = matchingOpenCount > 0) { Text("Resolve matching") }
                TextButton(onClick = { scope.launch { repository.markMatchingResolved(query.copy(resolution = "resolved"), false); refreshToken++ } }, enabled = matchingResolvedCount > 0) { Text("Reopen matching") }
            }
        }
        if (page.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                TextButton(onClick = { scope.launch { page.filterNot { it.isRead }.forEach { onMarkRead(it.id) }; refreshToken++ } }, enabled = visibleUnread > 0, modifier = Modifier.testTag("study-log-mark-visible-read")) { Text("Read page ($visibleUnread)") }
                TextButton(onClick = { scope.launch { page.filter { it.isRead }.forEach { onMarkUnread(it.id) }; refreshToken++ } }, enabled = visibleRead > 0, modifier = Modifier.testTag("study-log-mark-visible-unread")) { Text("Unread page ($visibleRead)") }
                TextButton(onClick = { scope.launch { page.filterNot { it.isResolved }.forEach { onMarkResolved(it.id) }; refreshToken++ } }, enabled = visibleUnresolved > 0, modifier = Modifier.testTag("study-log-mark-visible-resolved")) { Text("Resolve page ($visibleUnresolved)") }
                TextButton(onClick = { scope.launch { page.filter { it.isResolved }.forEach { onReopenResolved(it.id) }; refreshToken++ } }, enabled = visibleResolved > 0, modifier = Modifier.testTag("study-log-reopen-visible-resolved")) { Text("Reopen page ($visibleResolved)") }
                TextButton(onClick = { scope.launch {
                    val out = StringBuilder("StudyForge Study Log diagnostics\n\n")
                    repository.forEachExportPage(query) { chunk -> chunk.forEach { out.append(formatStudyLogDiagnostics(it)).append("\n\n") } }
                    clipboard.setText(AnnotatedString(out.toString()))
                } }, modifier = Modifier.testTag("study-log-copy-visible")) { Text("Copy all diagnostics") }
                TextButton(onClick = { scope.launch {
                    val out = StringBuilder("StudyForge Study Log summary\n\n")
                    repository.forEachExportPage(query) { chunk -> chunk.forEach { log -> out.append("${DateFormat.getDateTimeInstance().format(Date(log.occurredAt))} · ${log.failureCategory} · ${if (log.isResolved) "Resolved" else "Open"} · ${if (log.isRead) "Read" else "Unread"}\n") } }
                    clipboard.setText(AnnotatedString(out.toString()))
                } }, modifier = Modifier.testTag("study-log-copy-summary")) { Text("Copy all summary") }
            }
        }
        when {
            loading -> Text("Loading Study Log…")
            loadError != null -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { Text(loadError!!, color = MaterialTheme.colorScheme.error); Button(onClick = { refreshToken++ }) { Text("Retry") } }
            page.isEmpty() -> Text(if (aggregate.total == 0) "No study failures" else "No matching Study Log entries", style = MaterialTheme.typography.titleMedium)
            else -> {
                LazyColumn(Modifier.weight(1f, fill = true), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(page, key = { it.id }) { log ->
                        Card(Modifier.fillMaxWidth().testTag("study-log-${log.questionId}")) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Question ${log.questionId.take(12)}", style = MaterialTheme.typography.titleSmall)
                                    Text(if (log.isResolved) "Resolved" else log.failureCategory.replace('_', ' '), color = if (log.isResolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                }
                                Text("${log.questionType} · ${log.subject.ifBlank { "No subject" }} · ${log.chapter.ifBlank { "No chapter" }}", style = MaterialTheme.typography.bodySmall)
                                Text(log.questionPrompt, maxLines = 3)
                                Text(log.message, style = MaterialTheme.typography.bodySmall, maxLines = if (log.id in expandedLogIds) Int.MAX_VALUE else 2)
                                Text("${log.durationMillis} ms · ${DateFormat.getDateTimeInstance().format(Date(log.occurredAt))}", style = MaterialTheme.typography.labelSmall)
                                TextButton(onClick = { expandedLogIds = if (log.id in expandedLogIds) expandedLogIds - log.id else expandedLogIds + log.id }) { Text(if (log.id in expandedLogIds) "Hide details" else "Show full details") }
                                if (log.id in expandedLogIds) {
                                    Text("Full question prompt", style = MaterialTheme.typography.labelMedium)
                                    Text(log.questionPrompt)
                                    Text("Full failure message", style = MaterialTheme.typography.labelMedium)
                                    Text(log.message)
                                    Text("Question ID: ${log.questionId} · Category: ${log.failureCategory}", style = MaterialTheme.typography.bodySmall)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { onRetryQuestion(log.questionId) }) { Text("Retry") }
                                    TextButton(onClick = { scope.launch { if (log.isResolved) onReopenResolved(log.id) else onMarkResolved(log.id); refreshToken++ } }) { Text(if (log.isResolved) "Reopen" else "Resolve") }
                                    TextButton(onClick = { scope.launch { if (log.isRead) onMarkUnread(log.id) else onMarkRead(log.id); refreshToken++ } }) { Text(if (log.isRead) "Mark unread" else "Mark read") }
                                    TextButton(onClick = { clipboard.setText(AnnotatedString(formatStudyLogDiagnostics(log))) }) { Text("Copy details") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text("Clear resolved study logs?") },
            text = { Text("This permanently deletes ${aggregate.resolved} resolved entries. Unresolved entries will be kept.") },
            confirmButton = { TextButton(onClick = { showClearConfirmation = false; scope.launch { onClearResolved(); refreshToken++ } }) { Text("Delete resolved") } },
            dismissButton = { TextButton(onClick = { showClearConfirmation = false }) { Text("Cancel") } }
        )
    }
}
