package com.studyforge.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studyforge.app.data.ImageOcclusionRules
import com.studyforge.app.data.QuestionEntity
import com.studyforge.app.data.QuestionContentBlockEntity

@Composable
fun ImageOcclusionWorkspaceScreen(
    loadQuestions: suspend () -> List<QuestionEntity>,
    loadImageBlocks: suspend (List<String>) -> List<QuestionContentBlockEntity>,
    onOpenQuestion: (String) -> Unit,
    onCreateQuestion: () -> Unit,
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    var questions by remember { mutableStateOf<List<QuestionEntity>>(emptyList()) }
    var imageBlocksByQuestion by remember { mutableStateOf<Map<String, QuestionContentBlockEntity>>(emptyMap()) }
    var previewsLoading by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadToken by rememberSaveable { mutableIntStateOf(0) }
    var search by rememberSaveable { mutableStateOf("") }
    var selectedSubject by rememberSaveable { mutableStateOf("All subjects") }
    var selectedChapter by rememberSaveable { mutableStateOf("All chapters") }
    var selectedGroup by rememberSaveable { mutableStateOf("All diagrams") }

    LaunchedEffect(reloadToken) {
        loading = true
        loadError = null
        when (val result = com.studyforge.app.data.BoundedLoad.run(
            timeoutMillis = 15_000L,
            timeoutMessage = "Loading Image Occlusion diagrams took too long. Check storage and retry."
        ) { loadQuestions() }) {
            is com.studyforge.app.data.BoundedLoad.Result.Success -> {
                questions = result.value
                imageBlocksByQuestion = emptyMap()
            }
            is com.studyforge.app.data.BoundedLoad.Result.Failure -> loadError = result.message
        }
        loading = false
    }

    val subjects = remember(questions) { questions.map { it.subject.trim() }.filter { it.isNotBlank() }.distinct().sortedBy { it.lowercase() } }
    val chapters = remember(questions, selectedSubject) {
        questions.filter { selectedSubject == "All subjects" || it.subject.equals(selectedSubject, true) }
            .map { it.chapter.trim() }.filter { it.isNotBlank() }.distinct().sortedBy { it.lowercase() }
    }
    val filtered = remember(questions, search, selectedSubject, selectedChapter, selectedGroup) {
        questions.filter { question ->
            (selectedSubject == "All subjects" || question.subject.equals(selectedSubject, true)) &&
                (selectedChapter == "All chapters" || question.chapter.equals(selectedChapter, true)) &&
                (selectedGroup == "All diagrams" || if (selectedGroup == "Drafts") question.status.equals("Draft", true) else question.status.equals("Verified", true)) &&
                (search.isBlank() || listOf(question.prompt, question.subject, question.chapter, question.topic, question.tagsCsv)
                    .any { it.contains(search.trim(), true) })
        }.sortedWith(compareBy<QuestionEntity> { it.subject.lowercase() }.thenBy { it.chapter.lowercase() }.thenBy { it.prompt.lowercase() })
    }
    val previewQuestionIds = remember(filtered) { filtered.take(12).map { it.id } }
    LaunchedEffect(previewQuestionIds) {
        if (previewQuestionIds.isEmpty()) {
            imageBlocksByQuestion = emptyMap()
            previewsLoading = false
        } else {
            previewsLoading = true
            when (val result = com.studyforge.app.data.BoundedLoad.run(
                timeoutMillis = 10_000L,
                timeoutMessage = "Loading diagram previews took too long."
            ) { loadImageBlocks(previewQuestionIds) }) {
                is com.studyforge.app.data.BoundedLoad.Result.Success -> {
                    imageBlocksByQuestion = result.value.filter { it.kind.equals("IMAGE", true) && it.mediaBase64.isNotBlank() }
                        .associateBy { it.questionId }
                }
                is com.studyforge.app.data.BoundedLoad.Result.Failure -> imageBlocksByQuestion = emptyMap()
            }
            previewsLoading = false
        }
    }
    val draftCount = questions.count { it.status.equals("Draft", true) }
    val readyCount = questions.count { it.status.equals("Verified", true) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Image Occlusion", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Manage diagram-based recall cards in one place. Create or edit masks, find diagrams by subject and chapter, and open any card in the existing editor. Reviews continue to use the standard Study queue and scheduling system.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SummaryCard("All diagrams", questions.size.toString(), Modifier.weight(1f))
                    SummaryCard("Ready", readyCount.toString(), Modifier.weight(1f))
                    SummaryCard("Drafts", draftCount.toString(), Modifier.weight(1f))
                }
                Button(onClick = onStartPractice, enabled = !loading && questions.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Start Image Occlusion practice") }
                OutlinedButton(onClick = onCreateQuestion, modifier = Modifier.fillMaxWidth()) { Text("Create Image Occlusion card") }
                OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Search diagrams, topics or tags") }, singleLine = true)
                Text("Card status", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All diagrams", "Ready", "Drafts").forEach { group ->
                        FilterChip(selectedGroup == group, { selectedGroup = group }, label = { Text(group) })
                    }
                }
                Text("Subject", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selectedSubject == "All subjects", { selectedSubject = "All subjects"; selectedChapter = "All chapters" }, label = { Text("All subjects") })
                    subjects.forEach { subject -> FilterChip(selectedSubject == subject, { selectedSubject = subject; selectedChapter = "All chapters" }, label = { Text(subject) }) }
                }
                Text("Chapter", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selectedChapter == "All chapters", { selectedChapter = "All chapters" }, label = { Text("All chapters") })
                    chapters.forEach { chapter -> FilterChip(selectedChapter == chapter, { selectedChapter = chapter }, label = { Text(chapter) }) }
                }
                when {
                    loading -> { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Loading Image Occlusion cards…", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    loadError != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(loadError.orEmpty(), color = MaterialTheme.colorScheme.error)
                        OutlinedButton(onClick = { reloadToken++ }, modifier = Modifier.fillMaxWidth()) { Text("Retry") }
                    }
                    questions.isEmpty() -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("No Image Occlusion cards yet", fontWeight = FontWeight.SemiBold)
                            Text("Create a card here or choose Image Occlusion as the question type in Library. Add an embedded diagram image, accessible description and labelled regions.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    filtered.isEmpty() -> Text("No diagrams match these filters.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    else -> Text(
                        "${filtered.size} diagram(s) • previews for the first 12 matches" + if (questions.size == 1000) " • first 1,000 loaded" else "",
                        style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (!loading && loadError == null && questions.isNotEmpty()) {
            items(filtered, key = { it.id }) { question ->
                val regions = remember(question.id, question.optionsJson) { ImageOcclusionRules.decodeRegions(question.optionsJson) }
                Card(modifier = Modifier.fillMaxWidth().clickable { onOpenQuestion(question.id) }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        imageBlocksByQuestion[question.id]?.let { block ->
                            ImageOcclusionThumbnail(block.mediaBase64, block.altText)
                        } ?: if (previewsLoading && question.id in previewQuestionIds) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        } else Unit
                        Text(question.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${question.subject.ifBlank { "Uncategorized" }} • ${question.chapter.ifBlank { "No chapter" }}${question.topic.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${regions.size} occlusion region(s) • ${question.status}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Tap to edit diagram, labels and region masks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ImageOcclusionThumbnail(base64: String, description: String) {
    val decoded by produceState<Pair<Boolean, androidx.compose.ui.graphics.ImageBitmap?>>(false to null, base64) {
        value = withContext(Dispatchers.Default) {
            val bitmap = runCatching {
                val bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
            true to bitmap
        }
    }
    when {
        !decoded.first -> LinearProgressIndicator(Modifier.fillMaxWidth())
        decoded.second != null -> Image(
            bitmap = decoded.second!!,
            contentDescription = description.ifBlank { "Image Occlusion diagram preview" },
            modifier = Modifier.fillMaxWidth().heightIn(max = 150.dp),
            contentScale = ContentScale.Fit
        )
        else -> Text("Diagram preview unavailable", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
