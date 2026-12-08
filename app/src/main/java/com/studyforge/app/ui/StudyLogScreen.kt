package com.studyforge.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.studyforge.app.data.StudyFailureLogEntity
import java.text.DateFormat
import java.util.Date

@Composable
fun StudyLogScreen(
    logs: List<StudyFailureLogEntity>,
    onMarkRead: (String) -> Unit,
    onMarkResolved: (String) -> Unit,
    onClearResolved: () -> Unit,
    onRetryQuestion: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Study logs", style = MaterialTheme.typography.headlineSmall)
                Text("Loading failures are recorded here without changing review scheduling.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onClearResolved) { Text("Clear resolved") }
        }
        if (logs.isEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No study failures", style = MaterialTheme.typography.titleMedium)
                    Text("Timeouts, loading errors and invalid required payloads will appear here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(logs, key = { it.id }) { log ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
                    containerColor = if (log.isResolved) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                )) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Question ${log.questionId.take(12)}", style = MaterialTheme.typography.titleSmall)
                            Text(if (log.isResolved) "Resolved" else log.failureCategory.replace('_', ' '), color = if (log.isResolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                        }
                        Text("${log.questionType} • ${log.subject.ifBlank { "No subject" }} • ${log.chapter.ifBlank { "No chapter" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(log.questionPrompt, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                        Text(log.message, style = MaterialTheme.typography.bodySmall)
                        Text("${log.durationMillis} ms • ${DateFormat.getDateTimeInstance().format(Date(log.occurredAt))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onRetryQuestion(log.questionId); onMarkRead(log.id) }) {
                                androidx.compose.material3.Icon(Icons.Default.Refresh, contentDescription = null)
                                Text("Retry")
                            }
                            TextButton(onClick = { onMarkResolved(log.id) }) {
                                androidx.compose.material3.Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Text("Mark resolved")
                            }
                            if (!log.isRead) TextButton(onClick = { onMarkRead(log.id) }) { Text("Mark read") }
                        }
                    }
                }
            }
        }
    }
}
