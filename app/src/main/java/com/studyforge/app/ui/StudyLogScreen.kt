package com.studyforge.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.studyforge.app.data.StudyFailureLogEntity
import java.text.DateFormat
import java.util.Date
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@Composable
fun StudyLogScreen(
    logs: List<StudyFailureLogEntity>,
    onMarkRead: (String) -> Unit,
    onMarkResolved: (String) -> Unit,
    onClearResolved: () -> Unit,
    onRetryQuestion: (String) -> Unit,
    onMarkUnread: (String) -> Unit = {},
    onReopenResolved: (String) -> Unit = {}
) {
    val clipboardManager = LocalClipboardManager.current
    var showClearResolvedConfirmation by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("all") }
    var selectedFailureCategory by remember { mutableStateOf<String?>(null) }
    var selectedTimeRange by remember { mutableStateOf("all") }
    var customStartDate by remember { mutableStateOf("") }
    var customEndDate by remember { mutableStateOf("") }
    var unreadOnly by remember { mutableStateOf(false) }
    var oldestFirst by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var expandedLogIds by remember { mutableStateOf(emptySet<String>()) }
    var showFailureInsights by remember { mutableStateOf(false) }
    var selectedIncidentKey by remember { mutableStateOf<Pair<String, String>?>(null) }
    var selectedIncidentOccurrenceIndex by remember { mutableStateOf(0) }
    var selectedComparisonIncidentKeys by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
    var highlightedIncidentLogId by remember { mutableStateOf<String?>(null) }
    val failureCategoryCounts = remember(logs) { logs.groupingBy { it.failureCategory }.eachCount().entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key }) }
    val recurringQuestionCounts = remember(logs) {
        logs.groupBy { it.questionId }
            .map { (questionId, entries) -> RecurringStudyFailure(questionId, entries.size, entries.first().questionPrompt, entries.map { it.failureCategory }.distinct().sorted()) }
            .filter { it.failureCount > 1 }
            .sortedWith(compareByDescending<RecurringStudyFailure> { it.failureCount }.thenBy { it.questionId })
    }
    val resolvedCount = logs.count { it.isResolved }
    val unresolvedCount = logs.size - resolvedCount
    val resolutionFilteredLogs = when (selectedFilter) {
        "open" -> logs.filterNot { it.isResolved }
        "resolved" -> logs.filter { it.isResolved }
        else -> logs
    }
    val unreadCount = logs.count { !it.isRead }
    val availableFailureCategories = logs.map { it.failureCategory }.distinct().sorted()
    val readFilteredLogs = if (unreadOnly) resolutionFilteredLogs.filterNot { it.isRead } else resolutionFilteredLogs
    val categoryFilteredLogs = selectedFailureCategory?.let { category ->
        readFilteredLogs.filter { it.failureCategory == category }
    } ?: readFilteredLogs
    val nowMillis = System.currentTimeMillis()
    val timeRangeCutoff = when (selectedTimeRange) {
        "24h" -> nowMillis - 24L * 60 * 60 * 1000
        "7d" -> nowMillis - 7L * 24 * 60 * 60 * 1000
        "30d" -> nowMillis - 30L * 24 * 60 * 60 * 1000
        else -> null
    }
    val customDateRange = remember(customStartDate, customEndDate) {
        parseStudyLogDateRange(customStartDate, customEndDate)
    }
    val hasCustomDateInput = customStartDate.isNotBlank() || customEndDate.isNotBlank()
    val relativeTimeFilteredLogs = timeRangeCutoff?.let { cutoff ->
        categoryFilteredLogs.filter { it.occurredAt >= cutoff && it.occurredAt <= nowMillis }
    } ?: categoryFilteredLogs
    val timeFilteredLogs = when {
        hasCustomDateInput && customDateRange == null -> emptyList()
        customDateRange != null -> categoryFilteredLogs.filter {
            it.occurredAt >= customDateRange.first && it.occurredAt < customDateRange.second
        }
        else -> relativeTimeFilteredLogs
    }
    val normalizedSearchQuery = searchQuery.trim()
    val searchedLogs = if (normalizedSearchQuery.isBlank()) timeFilteredLogs else {
        timeFilteredLogs.filter { log ->
            listOf(
                log.questionId,
                log.questionPrompt,
                log.questionType,
                log.subject,
                log.chapter,
                log.failureCategory,
                log.message
            ).any { it.contains(normalizedSearchQuery, ignoreCase = true) }
        }
    }
    val hasActiveViewOptions = selectedFilter != "all" || unreadOnly || selectedFailureCategory != null || selectedTimeRange != "all" || hasCustomDateInput || oldestFirst || normalizedSearchQuery.isNotBlank()
    val visibleLogs = if (oldestFirst) {
        searchedLogs.sortedWith(compareBy<StudyFailureLogEntity> { it.occurredAt }.thenBy { it.id })
    } else {
        searchedLogs.sortedWith(compareByDescending<StudyFailureLogEntity> { it.occurredAt }.thenBy { it.id })
    }
    val investigationTimeline = remember(logs) { buildStudyFailureInvestigationTimeline(logs) }
    LaunchedEffect(investigationTimeline) {
        val validIncidentKeys = investigationTimeline.map { it.questionId to it.failureCategory }.toSet()
        selectedComparisonIncidentKeys = selectedComparisonIncidentKeys.filter { it in validIncidentKeys }
        val currentIncidentKey = selectedIncidentKey
        if (currentIncidentKey != null && currentIncidentKey !in validIncidentKeys) {
            selectedIncidentKey = null
            highlightedIncidentLogId = null
            selectedIncidentOccurrenceIndex = 0
        }
    }
    val selectedIncidentEntries = selectedIncidentKey?.let { (questionId, category) ->
        logs.filter { it.questionId == questionId && it.failureCategory == category }
            .sortedWith(compareBy<StudyFailureLogEntity> { it.occurredAt }.thenBy { it.id })
    }.orEmpty()
    LaunchedEffect(selectedIncidentEntries, selectedIncidentOccurrenceIndex) {
        highlightedIncidentLogId = selectedIncidentEntries.getOrNull(selectedIncidentOccurrenceIndex)?.id
    }

    // This list-backed overload is retained for compatibility and focused UI tests.
    // Production navigation uses StudyLogPagedScreen, which remains database-paged and virtualized.
    // A single scroll container keeps the legacy screen's full set of controls and rows reachable.
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Study logs", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
                Text("Loading failures are recorded here without changing review scheduling.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (unreadCount > 0) {
                    TextButton(
                        onClick = { logs.filterNot { it.isRead }.forEach { onMarkRead(it.id) } },
                        modifier = Modifier.semantics {
                            contentDescription = "Mark all $unreadCount unread study log entries as read"
                        }
                    ) { Text("Mark all read") }
                }
                if (resolvedCount > 0) {
                    TextButton(onClick = { showClearResolvedConfirmation = true }) { Text("Clear resolved") }
                }
            }
        }
        if (logs.isNotEmpty()) {
            Card(Modifier.fillMaxWidth().testTag("study-log-failure-insights")) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Failure insights", style = MaterialTheme.typography.titleSmall)
                            Text("${recurringQuestionCounts.size} recurring questions • ${failureCategoryCounts.size} categories", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(
                            onClick = { showFailureInsights = !showFailureInsights },
                            modifier = Modifier.testTag("study-log-toggle-failure-insights").semantics {
                                contentDescription = if (showFailureInsights) "Hide failure frequency insights" else "Show failure frequency insights"
                                stateDescription = if (showFailureInsights) "Expanded" else "Collapsed"
                            }
                        ) { Text(if (showFailureInsights) "Hide" else "View") }
                    }
                    if (showFailureInsights) {
                        val trend = remember(logs, nowMillis) { buildStudyFailureTrend(logs, nowMillis) }
                        Text("Failure trends · last 7 days", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${trend.currentPeriodCount} failures in the last 7 days · ${trend.previousPeriodCount} in the previous 7 days",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("study-log-trend-period-summary").semantics {
                                contentDescription = "${trend.currentPeriodCount} failures in the last seven days and ${trend.previousPeriodCount} in the previous seven days"
                            }
                        )
                        Text(
                            trend.changeDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (trend.isIncreasing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("study-log-trend-direction")
                        )
                        trend.dailyCounts.forEachIndexed { index, count ->
                            val label = if (index == trend.dailyCounts.lastIndex) "Today" else "${trend.dailyCounts.lastIndex - index}d ago"
                            val bar = if (count == 0) "—" else "▮".repeat(count.coerceAtMost(20))
                            Text(
                                "$label · $bar $count",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.testTag("study-log-trend-day-$index").semantics {
                                    contentDescription = "$label: $count failures"
                                }
                            )
                        }
                        Text("Category changes vs previous 7 days", style = MaterialTheme.typography.labelMedium)
                        if (trend.categoryComparisons.isEmpty()) {
                            Text("No category activity in the compared periods.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            trend.categoryComparisons.take(3).forEach { comparison ->
                                val deltaLabel = when {
                                    comparison.change > 0 -> "+${comparison.change}"
                                    comparison.change < 0 -> comparison.change.toString()
                                    else -> "no change"
                                }
                                Text(
                                    "${comparison.category.replace('_', ' ')} · ${comparison.currentCount} now / ${comparison.previousCount} before · $deltaLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (comparison.change > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("study-log-trend-category-comparison-${comparison.category.lowercase().replace(Regex("[^a-z0-9]+"), "-")}")
                                        .semantics { contentDescription = "${comparison.category.replace('_', ' ')}: ${comparison.currentCount} in the last seven days, ${comparison.previousCount} in the previous seven days, $deltaLabel" }
                                )
                            }
                        }
                        val recurringCategories = trend.categoryComparisons.filter { it.currentCount >= 2 }
                        Text("Recurring failure-category alerts", style = MaterialTheme.typography.labelMedium)
                        if (recurringCategories.isEmpty()) {
                            Text("No category has repeated twice in the last 7 days.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            recurringCategories.take(3).forEach { category ->
                                Text(
                                    "${category.category.replace('_', ' ')} · ${category.currentCount} recent failures${if (category.change > 0) " · increasing" else if (category.change < 0) " · decreasing" else " · unchanged"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.testTag("study-log-trend-recurring-category-${category.category.lowercase().replace(Regex("[^a-z0-9]+"), "-")}")
                                )
                            }
                        }
                        Text("Most frequent categories · last 7 days", style = MaterialTheme.typography.labelMedium)
                        if (trend.categoryCounts.isEmpty()) {
                            Text("No failures in the last 7 days.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            trend.categoryCounts.take(3).forEach { (category, count) ->
                                Text(
                                    "${category.replace('_', ' ')} · $count",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.testTag("study-log-trend-category-${category.lowercase().replace(Regex("[^a-z0-9]+"), "-")}")
                                )
                            }
                        }
                        Text("Trends use all log entries, independent of the filters below.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Most frequent failure categories", style = MaterialTheme.typography.labelMedium)
                        failureCategoryCounts.take(4).forEach { entry ->
                            Text("${entry.key.replace('_', ' ')} • ${entry.value} ${if (entry.value == 1) "entry" else "entries"}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("study-log-insight-category-${entry.key.lowercase().replace(Regex("[^a-z0-9]+"), "-")}"))
                        }
                        Text("Recurring questions", style = MaterialTheme.typography.labelMedium)
                        if (recurringQuestionCounts.isEmpty()) {
                            Text("No repeated question failures yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            recurringQuestionCounts.take(5).forEach { recurring ->
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp), modifier = Modifier.testTag("study-log-recurring-${recurring.questionId}")) {
                                    Text("${recurring.failureCount} failures • Question ${recurring.questionId.take(12)}", style = MaterialTheme.typography.bodySmall)
                                    Text(recurring.questionPrompt, style = MaterialTheme.typography.bodySmall, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Categories: ${recurring.categories.joinToString()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        val recurringPatterns = remember(logs) { buildRecurringStudyFailurePatterns(logs) }
                        Text("Recurring failure patterns", style = MaterialTheme.typography.labelMedium)
                        if (recurringPatterns.isEmpty()) {
                            Text("No question/category combination has failed more than once.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            recurringPatterns.take(5).forEach { pattern ->
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(1.dp),
                                    modifier = Modifier.testTag("study-log-recurring-pattern-${pattern.questionId}-${pattern.failureCategory}")
                                ) {
                                    Text(
                                        "${pattern.failureCategory.replace('_', ' ')} · ${pattern.failureCount} failures · Question ${pattern.questionId.take(12)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        "Last occurred ${DateFormat.getDateTimeInstance().format(Date(pattern.lastOccurredAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text("Recurring incident timeline", style = MaterialTheme.typography.labelMedium)
                        if (investigationTimeline.isEmpty()) {
                            Text(
                                "No repeated incidents are available to investigate yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("study-log-investigation-timeline-empty")
                            )
                        } else {
                            investigationTimeline.take(5).forEach { incident ->
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("study-log-investigation-incident-${incident.questionId}-${incident.failureCategory}")
                                ) {
                                    Text(
                                        "${incident.failureCategory.replace('_', ' ')} · ${incident.failureCount} occurrences · Question ${incident.questionId.take(12)}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        "First ${DateFormat.getDateTimeInstance().format(Date(incident.firstOccurredAt))} · Latest ${DateFormat.getDateTimeInstance().format(Date(incident.lastOccurredAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "Status: ${incident.unresolvedCount} unresolved · ${incident.resolvedCount} resolved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "Recent sequence: ${incident.recentOccurrences.joinToString(" → ") { DateFormat.getDateTimeInstance().format(Date(it)) }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(
                                        onClick = {
                                            selectedIncidentKey = incident.questionId to incident.failureCategory
                                            selectedIncidentOccurrenceIndex = incident.occurrenceIds.lastIndex
                                            highlightedIncidentLogId = incident.occurrenceIds.lastOrNull()
                                            selectedFilter = "all"
                                            selectedFailureCategory = null
                                            selectedTimeRange = "all"
                                            customStartDate = ""
                                            customEndDate = ""
                                            unreadOnly = false
                                            oldestFirst = false
                                            searchQuery = ""
                                        },
                                        modifier = Modifier.testTag("study-log-investigation-open-${incident.questionId}-${incident.failureCategory}").semantics {
                                            contentDescription = "Investigate the latest of ${incident.failureCount} related ${incident.failureCategory.replace('_', ' ').lowercase()} failures for question ${incident.questionId.take(12)}"
                                        }
                                    ) { Text("Investigate latest") }
                                    TextButton(
                                        onClick = {
                                            val key = incident.questionId to incident.failureCategory
                                            selectedComparisonIncidentKeys = when {
                                                key in selectedComparisonIncidentKeys -> selectedComparisonIncidentKeys - key
                                                selectedComparisonIncidentKeys.size < 2 -> selectedComparisonIncidentKeys + key
                                                else -> selectedComparisonIncidentKeys.drop(1) + key
                                            }
                                        },
                                        modifier = Modifier.testTag("study-log-compare-toggle-${incident.questionId}-${incident.failureCategory}").semantics {
                                            contentDescription = if ((incident.questionId to incident.failureCategory) in selectedComparisonIncidentKeys) {
                                                "Remove this incident from comparison"
                                            } else {
                                                "Add this incident to comparison"
                                            }
                                        }
                                    ) {
                                        Text(if ((incident.questionId to incident.failureCategory) in selectedComparisonIncidentKeys) "Remove comparison" else "Compare")
                                    }
                                }
                            }
                        }
                        val selectedComparisonIncidents = selectedComparisonIncidentKeys.mapNotNull { key ->
                            investigationTimeline.firstOrNull { it.questionId == key.first && it.failureCategory == key.second }
                        }
                        if (selectedComparisonIncidentKeys.isNotEmpty()) {
                            Card(Modifier.fillMaxWidth().testTag("study-log-incident-comparison")) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text("Incident comparison · ${selectedComparisonIncidents.size}/2", style = MaterialTheme.typography.labelMedium)
                                    if (selectedComparisonIncidents.size < 2) {
                                        Text("Select one more recurring incident to compare frequency, duration and resolution status.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        val comparison = compareStudyFailureIncidents(selectedComparisonIncidents[0], selectedComparisonIncidents[1])
                                        Text("Incident A · ${comparison.first.failureCategory.replace('_', ' ')} · ${comparison.first.failureCount} failures", style = MaterialTheme.typography.bodySmall)
                                        Text("${comparison.first.unresolvedCount} unresolved · ${comparison.first.resolvedCount} resolved · ${comparison.first.durationLabel}", style = MaterialTheme.typography.labelSmall)
                                        Text("Incident B · ${comparison.second.failureCategory.replace('_', ' ')} · ${comparison.second.failureCount} failures", style = MaterialTheme.typography.bodySmall)
                                        Text("${comparison.second.unresolvedCount} unresolved · ${comparison.second.resolvedCount} resolved · ${comparison.second.durationLabel}", style = MaterialTheme.typography.labelSmall)
                                        Text(comparison.persistenceDescription, style = MaterialTheme.typography.bodySmall, modifier = Modifier.testTag("study-log-incident-comparison-result"))
                                    }
                                    TextButton(onClick = { selectedComparisonIncidentKeys = emptyList() }, modifier = Modifier.testTag("study-log-incident-comparison-clear")) {
                                        Text("Clear comparison")
                                    }
                                }
                            }
                        }
                        Text(
                            "Incident timelines group the same question and failure category; records are not changed.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search study logs") },
                leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            androidx.compose.material3.Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                }
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == "all",
                    onClick = { selectedFilter = "all" },
                    label = { Text("All (${logs.size})") }
                )
                FilterChip(
                    selected = selectedFilter == "open",
                    onClick = { selectedFilter = "open" },
                    label = { Text("Open ($unresolvedCount)") }
                )
                FilterChip(
                    selected = selectedFilter == "resolved",
                    onClick = { selectedFilter = "resolved" },
                    label = { Text("Resolved ($resolvedCount)") }
                )
                FilterChip(
                    selected = unreadOnly,
                    onClick = { unreadOnly = !unreadOnly },
                    label = { Text("Unread ($unreadCount)") }
                )
                FilterChip(
                    selected = oldestFirst,
                    onClick = { oldestFirst = !oldestFirst },
                    label = { Text(if (oldestFirst) "Oldest first" else "Newest first") }
                )
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("all" to "All time", "24h" to "24 hours", "7d" to "7 days", "30d" to "30 days").forEach { (range, label) ->
                    val rangeCount = when (range) {
                        "24h" -> logs.count { it.occurredAt >= nowMillis - 24L * 60 * 60 * 1000 && it.occurredAt <= nowMillis }
                        "7d" -> logs.count { it.occurredAt >= nowMillis - 7L * 24 * 60 * 60 * 1000 && it.occurredAt <= nowMillis }
                        "30d" -> logs.count { it.occurredAt >= nowMillis - 30L * 24 * 60 * 60 * 1000 && it.occurredAt <= nowMillis }
                        else -> logs.size
                    }
                    FilterChip(
                        selected = selectedTimeRange == range,
                        onClick = {
                            selectedTimeRange = range
                            customStartDate = ""
                            customEndDate = ""
                        },
                        label = { Text("$label ($rangeCount)") },
                        modifier = Modifier.testTag("study-log-time-$range")
                    )
                }
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Custom date range", style = MaterialTheme.typography.labelMedium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = customStartDate,
                        onValueChange = { customStartDate = it.take(10); selectedTimeRange = "all" },
                        modifier = Modifier.weight(1f).testTag("study-log-custom-start-date"),
                        singleLine = true,
                        label = { Text("Start · YYYY-MM-DD") },
                        placeholder = { Text("2026-12-01") }
                    )
                    OutlinedTextField(
                        value = customEndDate,
                        onValueChange = { customEndDate = it.take(10); selectedTimeRange = "all" },
                        modifier = Modifier.weight(1f).testTag("study-log-custom-end-date"),
                        singleLine = true,
                        label = { Text("End · YYYY-MM-DD") },
                        placeholder = { Text("2026-12-09") }
                    )
                }
                when {
                    !hasCustomDateInput -> Text(
                        "Enter both dates to filter a specific period. End date is inclusive.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    customDateRange == null -> Text(
                        "Enter valid dates in YYYY-MM-DD format, with the start date on or before the end date.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("study-log-custom-date-error")
                    )
                    else -> Text(
                        "Custom range active · end date inclusive",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("study-log-custom-date-active")
                    )
                }
                if (hasCustomDateInput) {
                    TextButton(
                        onClick = { customStartDate = ""; customEndDate = "" },
                        modifier = Modifier.testTag("study-log-clear-custom-date")
                    ) { Text("Clear custom dates") }
                }
            }
            if (availableFailureCategories.size > 1 || selectedFailureCategory != null) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedFailureCategory == null,
                        onClick = { selectedFailureCategory = null },
                        label = { Text("All categories") }
                    )
                    availableFailureCategories.forEach { category ->
                        val categoryCount = logs.count { it.failureCategory == category }
                        FilterChip(
                            selected = selectedFailureCategory == category,
                            onClick = {
                                selectedFailureCategory = if (selectedFailureCategory == category) null else category
                            },
                            label = { Text("$category ($categoryCount)") },
                            modifier = Modifier.testTag("study-log-category-${category.lowercase().replace(Regex("[^a-z0-9]+"), "-")}")
                        )
                    }
                }
            }
        }
        if (logs.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Showing ${visibleLogs.size} of ${logs.size} entries",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics {
                        contentDescription = "Showing ${visibleLogs.size} of ${logs.size} study log entries"
                    }.testTag("study-log-visible-count")
                )
                if (hasActiveViewOptions) {
                    TextButton(
                        onClick = {
                            searchQuery = ""
                            selectedFilter = "all"
                            unreadOnly = false
                            selectedFailureCategory = null
                            selectedTimeRange = "all"
                            customStartDate = ""
                            customEndDate = ""
                            oldestFirst = false
                        },
                        modifier = Modifier.semantics {
                            contentDescription = "Clear search and reset all study log filters and sorting"
                        }.testTag("study-log-reset-filters")
                    ) { Text("Reset view") }
                }
            }
        }
        if (selectedIncidentKey != null && selectedIncidentEntries.isNotEmpty()) {
            val (incidentQuestionId, incidentCategory) = selectedIncidentKey!!
            val selectedOccurrence = selectedIncidentEntries.getOrNull(selectedIncidentOccurrenceIndex)
            Card(Modifier.fillMaxWidth().testTag("study-log-investigation-navigation")) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Investigating ${incidentCategory.replace('_', ' ')}", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "Occurrence ${selectedIncidentOccurrenceIndex + 1} of ${selectedIncidentEntries.size}${if (selectedIncidentOccurrenceIndex == selectedIncidentEntries.lastIndex) " · latest" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("study-log-investigation-position")
                        )
                    }
                    TextButton(
                        onClick = { selectedIncidentOccurrenceIndex = (selectedIncidentOccurrenceIndex - 1).coerceAtLeast(0) },
                        enabled = selectedIncidentOccurrenceIndex > 0,
                        modifier = Modifier.testTag("study-log-investigation-previous").semantics {
                            contentDescription = "View previous related failure for question ${incidentQuestionId.take(12)}"
                        }
                    ) { Text("Previous") }
                    TextButton(
                        onClick = { selectedIncidentOccurrenceIndex = (selectedIncidentOccurrenceIndex + 1).coerceAtMost(selectedIncidentEntries.lastIndex) },
                        enabled = selectedIncidentOccurrenceIndex < selectedIncidentEntries.lastIndex,
                        modifier = Modifier.testTag("study-log-investigation-next").semantics {
                            contentDescription = "View next related failure for question ${incidentQuestionId.take(12)}"
                        }
                    ) { Text("Next") }
                    TextButton(
                        onClick = {
                            selectedIncidentKey = null
                            highlightedIncidentLogId = null
                        },
                        modifier = Modifier.testTag("study-log-investigation-close")
                    ) { Text("Close") }
                }
            }
        }
        if (visibleLogs.isNotEmpty()) {
            val visibleUnreadCount = visibleLogs.count { !it.isRead }
            val visibleReadCount = visibleLogs.count { it.isRead }
            val visibleUnresolvedCount = visibleLogs.count { !it.isResolved }
            val visibleResolvedCount = visibleLogs.count { it.isResolved }
            val allVisibleDetailsExpanded = visibleLogs.all { it.id in expandedLogIds }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TextButton(
                    onClick = {
                        expandedLogIds = if (allVisibleDetailsExpanded) {
                            expandedLogIds - visibleLogs.map { it.id }.toSet()
                        } else {
                            expandedLogIds + visibleLogs.map { it.id }
                        }
                    },
                    modifier = Modifier.semantics {
                        contentDescription = if (allVisibleDetailsExpanded) {
                            "Collapse details for all ${visibleLogs.size} visible study log entries"
                        } else {
                            "Expand details for all ${visibleLogs.size} visible study log entries"
                        }
                    }.testTag("study-log-toggle-visible-details")
                ) {
                    Text(if (allVisibleDetailsExpanded) "Collapse visible details" else "Expand visible details")
                }
                if (visibleUnreadCount > 0 && visibleLogs.size < logs.size) {
                    TextButton(
                        onClick = { visibleLogs.filterNot { it.isRead }.forEach { onMarkRead(it.id) } },
                        modifier = Modifier.semantics {
                            contentDescription = "Mark ${visibleUnreadCount} visible unread study log entries as read"
                        }.testTag("study-log-mark-visible-read")
                    ) { Text("Mark visible read ($visibleUnreadCount)") }
                }
                if (visibleReadCount > 0 && visibleLogs.size < logs.size) {
                    TextButton(
                        onClick = { visibleLogs.filter { it.isRead }.forEach { onMarkUnread(it.id) } },
                        modifier = Modifier.semantics {
                            contentDescription = "Mark ${visibleReadCount} visible read study log entries as unread"
                        }.testTag("study-log-mark-visible-unread")
                    ) { Text("Mark visible unread ($visibleReadCount)") }
                }
                if (visibleResolvedCount > 0 && visibleLogs.size < logs.size) {
                    TextButton(
                        onClick = { visibleLogs.filter { it.isResolved }.forEach { onReopenResolved(it.id) } },
                        modifier = Modifier.semantics {
                            contentDescription = "Reopen ${visibleResolvedCount} visible resolved study log entries"
                        }.testTag("study-log-reopen-visible-resolved")
                    ) { Text("Reopen visible ($visibleResolvedCount)") }
                }
                if (visibleUnresolvedCount > 0 && visibleLogs.size < logs.size) {
                    TextButton(
                        onClick = { visibleLogs.filterNot { it.isResolved }.forEach { onMarkResolved(it.id) } },
                        modifier = Modifier.semantics {
                            contentDescription = "Mark ${visibleUnresolvedCount} visible unresolved study log entries as resolved"
                        }.testTag("study-log-mark-visible-resolved")
                    ) { Text("Mark visible resolved ($visibleUnresolvedCount)") }
                }
                TextButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(formatStudyLogDiagnosticsExport(visibleLogs)))
                    },
                    modifier = Modifier.semantics {
                        contentDescription = "Copy full diagnostics for all ${visibleLogs.size} visible study log entries"
                    }.testTag("study-log-copy-visible")
                ) { Text("Copy visible (${visibleLogs.size})") }
                TextButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(formatStudyLogSummaryExport(visibleLogs)))
                    },
                    modifier = Modifier.semantics {
                        contentDescription = "Copy privacy-conscious summary for all ${visibleLogs.size} visible study log entries without question content or identifiers"
                    }.testTag("study-log-copy-summary")
                ) { Text("Copy summary") }
            }
        }
        if (logs.isEmpty() || visibleLogs.isEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        when {
                            logs.isEmpty() -> "No study failures"
                            visibleLogs.isEmpty() && normalizedSearchQuery.isNotBlank() -> "No matching study logs"
                            hasCustomDateInput && customDateRange == null -> "Enter a valid custom date range"
                            hasCustomDateInput -> "No study logs in this custom date range"
                            selectedFilter == "open" && !unreadOnly -> "No unresolved failures"
                            selectedFilter == "resolved" && !unreadOnly -> "No resolved failures"
                            unreadOnly -> "No unread study logs"
                            selectedFailureCategory != null -> "No ${selectedFailureCategory!!.lowercase()} study logs"
                            selectedTimeRange != "all" -> "No study logs in this time range"
                            else -> "No study log entries"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        when {
                            logs.isEmpty() -> "Timeouts, loading errors and invalid required payloads will appear here."
                            normalizedSearchQuery.isNotBlank() && visibleLogs.isEmpty() -> "Try a different search or clear it to see more study log entries."
                            hasCustomDateInput && customDateRange == null -> "Use YYYY-MM-DD for both dates and make sure the start date is not after the end date."
                            hasCustomDateInput -> "Change the custom dates or clear them to see more study log entries."
                            unreadOnly -> "Turn off Unread to include entries you have already read."
                            selectedFailureCategory != null -> "Choose All categories or another failure category to see more entries."
                            selectedTimeRange != "all" -> "Choose All time or a wider time range to see older study log entries."
                            else -> "Choose another filter to view the other study log entries."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            visibleLogs.forEachIndexed { index, log ->
                val detailsExpanded = log.id in expandedLogIds
                val isInvestigationTarget = log.id == highlightedIncidentLogId
                Box(
                    Modifier.fillMaxWidth().then(
                        if (isInvestigationTarget) Modifier.testTag("study-log-investigation-highlight-${log.id}")
                        else Modifier
                    )
                ) {
                    Card(
                        Modifier.fillMaxWidth()
                            .semantics { traversalIndex = index.toFloat() }
                            .testTag("study-log-${log.questionId}"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isInvestigationTarget) MaterialTheme.colorScheme.secondaryContainer
                            else if (log.isResolved) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                        )
                    ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Question ${log.questionId.take(12)}", style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
                            Text(
                                if (log.isResolved) "Resolved" else log.failureCategory.replace('_', ' '),
                                color = if (log.isResolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.semantics {
                                    stateDescription = if (log.isResolved) "Resolved" else "Unresolved study failure"
                                }
                            )
                        }
                        Text("${log.questionType} • ${log.subject.ifBlank { "No subject" }} • ${log.chapter.ifBlank { "No chapter" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(log.questionPrompt, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                        Text(log.message, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                        Text("${log.durationMillis} ms • ${DateFormat.getDateTimeInstance().format(Date(log.occurredAt))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(
                            onClick = { expandedLogIds = if (detailsExpanded) expandedLogIds - log.id else expandedLogIds + log.id },
                            modifier = Modifier.semantics {
                                contentDescription = if (detailsExpanded) "Hide full details for question ${log.questionId.take(12)}" else "Show full details for question ${log.questionId.take(12)}"
                                stateDescription = if (detailsExpanded) "Expanded" else "Collapsed"
                            }.testTag("study-log-details-expand-${log.id}")
                        ) { Text(if (detailsExpanded) "Hide details" else "Show details") }
                        if (detailsExpanded) {
                            Column(
                                Modifier.fillMaxWidth().testTag("study-log-details-${log.id}"),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Full question prompt", style = MaterialTheme.typography.labelMedium)
                                Text(log.questionPrompt, style = MaterialTheme.typography.bodyMedium)
                                Text("Full failure message", style = MaterialTheme.typography.labelMedium)
                                Text(log.message, style = MaterialTheme.typography.bodySmall)
                                Text("Question ID: ${log.questionId}", style = MaterialTheme.typography.bodySmall)
                                Text("Failure category: ${log.failureCategory}", style = MaterialTheme.typography.bodySmall)
                                TextButton(
                                    onClick = { clipboardManager.setText(AnnotatedString(formatStudyLogDiagnostics(log))) },
                                    modifier = Modifier.semantics {
                                        contentDescription = "Copy full diagnostics for question ${log.questionId.take(12)}"
                                    }
                                ) { Text("Copy details") }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onRetryQuestion(log.questionId) },
                                modifier = Modifier.semantics {
                                    contentDescription = "Retry loading question ${log.questionId.take(12)}"
                                }
                            ) {
                                androidx.compose.material3.Icon(Icons.Default.Refresh, contentDescription = null)
                                Text("Retry")
                            }
                            TextButton(
                                onClick = {
                                    if (log.isResolved) onReopenResolved(log.id) else onMarkResolved(log.id)
                                },
                                modifier = Modifier.semantics {
                                    contentDescription = if (log.isResolved) {
                                        "Reopen resolved failure for question ${log.questionId.take(12)}"
                                    } else {
                                        "Mark question ${log.questionId.take(12)} failure as resolved"
                                    }
                                }.testTag("study-log-resolution-${log.id}")
                            ) {
                                androidx.compose.material3.Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Text(if (log.isResolved) "Reopen" else "Mark resolved")
                            }
                            TextButton(
                                onClick = { if (log.isRead) onMarkUnread(log.id) else onMarkRead(log.id) },
                                modifier = Modifier.semantics {
                                    contentDescription = if (log.isRead) "Mark question ${log.questionId.take(12)} failure as unread" else "Mark question ${log.questionId.take(12)} failure as read"
                                }
                            ) { Text(if (log.isRead) "Mark unread" else "Mark read") }
                        }
                    }
                    }
                }
            }
        }
    }

    if (showClearResolvedConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearResolvedConfirmation = false },
            title = { Text("Clear resolved study logs?") },
            text = {
                Text("This permanently deletes $resolvedCount resolved failure ${if (resolvedCount == 1) "entry" else "entries"}. Unresolved entries will be kept.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showClearResolvedConfirmation = false
                    onClearResolved()
                }) { Text("Delete resolved") }
            },
            dismissButton = {
                TextButton(onClick = { showClearResolvedConfirmation = false }) { Text("Cancel") }
            }
        )
    }
}



/** Parses an inclusive local-calendar date range into [start, endExclusive) epoch milliseconds. */
internal fun parseStudyLogDateRange(startText: String, endText: String): Pair<Long, Long>? {
    if (startText.isBlank() || endText.isBlank()) return null
    return try {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE
        val start = LocalDate.parse(startText.trim(), formatter)
        val end = LocalDate.parse(endText.trim(), formatter)
        if (start.year !in 1900..9999 || end.year !in 1900..9999 || start.isAfter(end)) return null
        val zone = ZoneId.systemDefault()
        val startMillis = start.atStartOfDay(zone).toInstant().toEpochMilli()
        val endExclusiveMillis = end.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        startMillis to endExclusiveMillis
    } catch (_: DateTimeParseException) {
        null
    } catch (_: ArithmeticException) {
        null
    } catch (_: java.time.DateTimeException) {
        null
    }
}



internal data class StudyFailureTrend(
    val dailyCounts: List<Int>,
    val currentPeriodCount: Int,
    val previousPeriodCount: Int,
    val changeDescription: String,
    val isIncreasing: Boolean,
    val categoryCounts: List<Pair<String, Int>>,
    val categoryComparisons: List<StudyFailureCategoryComparison>
)

internal data class StudyFailureCategoryComparison(
    val category: String,
    val currentCount: Int,
    val previousCount: Int
) {
    val change: Int get() = currentCount - previousCount
}

/** Builds UTC-day aggregate trends without exposing or mutating individual log records. */
internal fun buildStudyFailureTrend(
    logs: List<StudyFailureLogEntity>,
    nowMillis: Long
): StudyFailureTrend {
    val dayMillis = 24L * 60L * 60L * 1000L
    val todayStart = Math.floorDiv(nowMillis, dayMillis) * dayMillis
    val sevenDayStart = todayStart - 6L * dayMillis
    val currentPeriodStart = todayStart - 6L * dayMillis
    val previousPeriodStart = todayStart - 13L * dayMillis
    val previousPeriodEnd = currentPeriodStart
    val recent = logs.filter { it.occurredAt >= currentPeriodStart && it.occurredAt <= nowMillis }
    val previousLogs = logs.filter { it.occurredAt >= previousPeriodStart && it.occurredAt < previousPeriodEnd }
    val previousCount = previousLogs.size
    val dailyCounts = (0..6).map { dayOffset ->
        val start = sevenDayStart + dayOffset * dayMillis
        val end = if (dayOffset == 6) nowMillis else start + dayMillis - 1L
        logs.count { it.occurredAt >= start && it.occurredAt <= end }
    }
    val currentCount = recent.size
    val changeDescription = when {
        currentCount > previousCount -> "Increasing · ${currentCount - previousCount} more than the previous 7 days"
        currentCount < previousCount -> "Decreasing · ${previousCount - currentCount} fewer than the previous 7 days"
        else -> "Unchanged · same as the previous 7 days"
    }
    val categories = recent.groupingBy { it.failureCategory }.eachCount().entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        .map { it.key to it.value }
    val currentCategoryCounts = recent.groupingBy { it.failureCategory }.eachCount()
    val previousCategoryCounts = previousLogs.groupingBy { it.failureCategory }.eachCount()
    val categoryComparisons = (currentCategoryCounts.keys + previousCategoryCounts.keys).distinct()
        .map { category ->
            StudyFailureCategoryComparison(
                category = category,
                currentCount = currentCategoryCounts[category] ?: 0,
                previousCount = previousCategoryCounts[category] ?: 0
            )
        }
        .sortedWith(compareByDescending<StudyFailureCategoryComparison> { it.currentCount }
            .thenByDescending { it.change }
            .thenBy { it.category })
    return StudyFailureTrend(
        dailyCounts = dailyCounts,
        currentPeriodCount = currentCount,
        previousPeriodCount = previousCount,
        changeDescription = changeDescription,
        isIncreasing = currentCount > previousCount,
        categoryCounts = categories,
        categoryComparisons = categoryComparisons
    )
}

internal class StudyFailureIncidentComparison {
    data class Side(
        val failureCategory: String,
        val failureCount: Int,
        val resolvedCount: Int,
        val unresolvedCount: Int,
        val durationMillis: Long
    ) {
        val durationLabel: String get() = when {
            durationMillis < 60_000L -> "${durationMillis / 1_000L}s span"
            durationMillis < 3_600_000L -> "${durationMillis / 60_000L}m span"
            durationMillis < 86_400_000L -> "${durationMillis / 3_600_000L}h span"
            else -> "${durationMillis / 86_400_000L}d span"
        }
    }

    val first: Side
    val second: Side
    val persistenceDescription: String

    constructor(firstIncident: StudyFailureInvestigationIncident, secondIncident: StudyFailureInvestigationIncident) {
        fun side(incident: StudyFailureInvestigationIncident) = Side(
            failureCategory = incident.failureCategory,
            failureCount = incident.failureCount,
            resolvedCount = incident.resolvedCount,
            unresolvedCount = incident.unresolvedCount,
            durationMillis = (incident.lastOccurredAt - incident.firstOccurredAt).coerceAtLeast(0L)
        )
        first = side(firstIncident)
        second = side(secondIncident)
        persistenceDescription = when {
            first.failureCount > second.failureCount -> "Incident A is more frequent (${first.failureCount} vs ${second.failureCount} occurrences)."
            second.failureCount > first.failureCount -> "Incident B is more frequent (${second.failureCount} vs ${first.failureCount} occurrences)."
            first.durationMillis > second.durationMillis -> "Both have the same occurrence count; incident A spans a longer period."
            second.durationMillis > first.durationMillis -> "Both have the same occurrence count; incident B spans a longer period."
            else -> "Both incidents have the same occurrence count and time span."
        }
    }
}

internal fun compareStudyFailureIncidents(
    first: StudyFailureInvestigationIncident,
    second: StudyFailureInvestigationIncident
): StudyFailureIncidentComparison = StudyFailureIncidentComparison(first, second)

internal data class RecurringStudyFailurePattern(
    val questionId: String,
    val failureCategory: String,
    val failureCount: Int,
    val lastOccurredAt: Long
)

/** Groups repeated failures by both question and category without mutating source records. */
internal fun buildRecurringStudyFailurePatterns(
    logs: List<StudyFailureLogEntity>
): List<RecurringStudyFailurePattern> = logs
    .groupBy { it.questionId to it.failureCategory }
    .mapNotNull { (key, entries) ->
        if (entries.size < 2) null else RecurringStudyFailurePattern(
            questionId = key.first,
            failureCategory = key.second,
            failureCount = entries.size,
            lastOccurredAt = entries.maxOf { it.occurredAt }
        )
    }
    .sortedWith(
        compareByDescending<RecurringStudyFailurePattern> { it.failureCount }
            .thenByDescending { it.lastOccurredAt }
            .thenBy { it.questionId }
            .thenBy { it.failureCategory }
    )

internal data class StudyFailureInvestigationIncident(
    val questionId: String,
    val failureCategory: String,
    val failureCount: Int,
    val firstOccurredAt: Long,
    val lastOccurredAt: Long,
    val resolvedCount: Int,
    val unresolvedCount: Int,
    val recentOccurrences: List<Long>,
    val occurrenceIds: List<String>
)

/** Builds a read-only chronological view of repeated question/category incidents. */
internal fun buildStudyFailureInvestigationTimeline(
    logs: List<StudyFailureLogEntity>
): List<StudyFailureInvestigationIncident> = logs
    .groupBy { it.questionId to it.failureCategory }
    .mapNotNull { (key, entries) ->
        if (entries.size < 2) null else {
            val chronological = entries.sortedWith(compareBy<StudyFailureLogEntity> { it.occurredAt }.thenBy { it.id })
            StudyFailureInvestigationIncident(
                questionId = key.first,
                failureCategory = key.second,
                failureCount = chronological.size,
                firstOccurredAt = chronological.first().occurredAt,
                lastOccurredAt = chronological.last().occurredAt,
                resolvedCount = chronological.count { it.isResolved },
                unresolvedCount = chronological.count { !it.isResolved },
                recentOccurrences = chronological.takeLast(3).map { it.occurredAt },
                occurrenceIds = chronological.map { it.id }
            )
        }
    }
    .sortedWith(
        compareByDescending<StudyFailureInvestigationIncident> { it.lastOccurredAt }
            .thenByDescending { it.failureCount }
            .thenBy { it.questionId }
            .thenBy { it.failureCategory }
    )

private data class RecurringStudyFailure(
    val questionId: String,
    val failureCount: Int,
    val questionPrompt: String,
    val categories: List<String>
)

/** Stable, plain-text diagnostic payload suitable for clipboard sharing and support reports. */
internal fun formatStudyLogDiagnosticsExport(logs: List<StudyFailureLogEntity>): String = buildString {
    appendLine("StudyForge Study Log export")
    appendLine("Entries: ${logs.size}")
    logs.forEachIndexed { index, log ->
        appendLine()
        appendLine("========== Entry ${index + 1} of ${logs.size} ==========")
        append(formatStudyLogDiagnostics(log))
        if (index != logs.lastIndex) appendLine()
    }
}

/** Aggregate-only support summary. Deliberately excludes question IDs, prompts, messages and course labels. */
internal fun formatStudyLogSummaryExport(logs: List<StudyFailureLogEntity>): String = buildString {
    appendLine("StudyForge Study Log summary")
    appendLine("Entries: ${logs.size}")
    if (logs.isEmpty()) {
        appendLine("Date range: no entries")
        appendLine("Resolved: 0")
        appendLine("Unresolved: 0")
        appendLine("Read: 0")
        appendLine("Unread: 0")
        appendLine("Recurring question groups (2+ failures): 0")
        appendLine("Recurring question/category patterns (2+ failures): 0")
        appendLine("Recurring failure categories (2+ entries): 0")
        appendLine("Failure categories: none")
        return@buildString
    }

    val earliest = logs.minOf { it.occurredAt }
    val latest = logs.maxOf { it.occurredAt }
    appendLine("Date range: ${DateFormat.getDateTimeInstance().format(Date(earliest))} — ${DateFormat.getDateTimeInstance().format(Date(latest))}")
    appendLine("Resolved: ${logs.count { it.isResolved }}")
    appendLine("Unresolved: ${logs.count { !it.isResolved }}")
    appendLine("Read: ${logs.count { it.isRead }}")
    appendLine("Unread: ${logs.count { !it.isRead }}")
    val recurringGroups = logs.groupingBy { it.questionId }.eachCount().values.filter { it > 1 }
    appendLine("Recurring question groups (2+ failures): ${recurringGroups.size}")
    val recurringPatterns = logs.groupingBy { it.questionId to it.failureCategory }.eachCount().values.filter { it > 1 }
    appendLine("Recurring question/category patterns (2+ failures): ${recurringPatterns.size}")
    val categoryCounts = logs.groupingBy { it.failureCategory }.eachCount().entries
        .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
    val recurringCategories = categoryCounts.filter { it.value > 1 }
    appendLine("Recurring failure categories (2+ entries): ${recurringCategories.size}")
    recurringCategories.forEach { appendLine("- ${it.key}: ${it.value} repeated entries") }
    appendLine("Failure categories:")
    categoryCounts.forEach { appendLine("- ${it.key}: ${it.value}") }
    appendLine("Privacy: aggregate counts only; question identifiers, prompts, messages and course labels are omitted.")
}

internal fun formatStudyLogDiagnostics(log: StudyFailureLogEntity): String = buildString {
    appendLine("StudyForge failure diagnostics")
    appendLine("Question ID: ${log.questionId}")
    appendLine("Question type: ${log.questionType}")
    appendLine("Subject: ${log.subject}")
    appendLine("Chapter: ${log.chapter}")
    appendLine("Failure category: ${log.failureCategory}")
    appendLine("Occurred at: ${DateFormat.getDateTimeInstance().format(Date(log.occurredAt))}")
    appendLine("Duration: ${log.durationMillis} ms")
    appendLine("Read: ${log.isRead}")
    appendLine("Resolved: ${log.isResolved}")
    appendLine()
    appendLine("Question prompt:")
    appendLine(log.questionPrompt)
    appendLine()
    appendLine("Failure message:")
    append(log.message)
}
