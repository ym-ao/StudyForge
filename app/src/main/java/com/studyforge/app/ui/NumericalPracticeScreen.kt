package com.studyforge.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.studyforge.app.data.NumericalTemplateEngine
import com.studyforge.app.data.NumericalPracticeVariantRules
import kotlin.random.Random

@Composable
fun StudySectionPicker(selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(selected == "Review", { onSelect("Review") }, label = { Text("Review") })
        FilterChip(selected == "Numerical Practice", { onSelect("Numerical Practice") }, label = { Text("Numerical Practice") })
    }
}

@Composable
fun NumericalPracticeScreen(
    loadItems: suspend () -> List<NumericalPracticeItem>,
    onOpenQuestion: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var items by remember { mutableStateOf<List<NumericalPracticeItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadAttempt by rememberSaveable { mutableIntStateOf(0) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var selectedSubject by rememberSaveable { mutableStateOf("All subjects") }
    var selectedChapter by rememberSaveable { mutableStateOf("All chapters") }
    var itemIndex by rememberSaveable { mutableIntStateOf(0) }
    var variantCounter by rememberSaveable { mutableIntStateOf(0) }
    var shuffleSeed by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var variant by remember { mutableStateOf<NumericalTemplateEngine.Variant?>(null) }
    var response by rememberSaveable { mutableStateOf("") }
    var answered by rememberSaveable { mutableStateOf(false) }
    var correct by rememberSaveable { mutableStateOf(false) }
    var generationError by remember { mutableStateOf<String?>(null) }
    var selectedQueue by rememberSaveable { mutableStateOf("Practice") }

    LaunchedEffect(loadAttempt) {
        loading = true
        loadError = null
        val result = com.studyforge.app.data.BoundedLoad.run(
            timeoutMillis = 10_000L,
            timeoutMessage = "Loading numerical templates took too long. Check storage and retry."
        ) { loadItems() }
        when (result) {
            is com.studyforge.app.data.BoundedLoad.Result.Success -> items = result.value
            is com.studyforge.app.data.BoundedLoad.Result.Failure -> loadError = result.message
        }
        loading = false
    }

    val verifiedItems = remember(items) { items.filter { it.template.authoringStatus == "VERIFIED" } }
    val draftItems = remember(items) { items.filter { it.template.authoringStatus != "VERIFIED" } }
    LaunchedEffect(verifiedItems.size, draftItems.size) {
        if (verifiedItems.isEmpty() && draftItems.isNotEmpty()) selectedQueue = "Needs review"
        else if (verifiedItems.isNotEmpty() && selectedQueue == "Needs review" && draftItems.isEmpty()) selectedQueue = "Practice"
    }
    val subjects = remember(items) { items.map { it.question.subject.trim() }.filter { it.isNotBlank() }.distinct().sortedBy { it.lowercase() } }
    val filteredItems = remember(verifiedItems, selectedSubject, selectedChapter, shuffleSeed) {
        verifiedItems.filter { item ->
            (selectedSubject == "All subjects" || item.question.subject.equals(selectedSubject, true)) &&
                (selectedChapter == "All chapters" || item.question.chapter.equals(selectedChapter, true))
        }.shuffled(Random(shuffleSeed))
    }
    val filteredDraftItems = remember(draftItems, selectedSubject, selectedChapter) {
        draftItems.filter { item ->
            (selectedSubject == "All subjects" || item.question.subject.equals(selectedSubject, true)) &&
                (selectedChapter == "All chapters" || item.question.chapter.equals(selectedChapter, true))
        }
    }
    val chapters = remember(items, selectedSubject) {
        items.filter { selectedSubject == "All subjects" || it.question.subject.equals(selectedSubject, true) }
            .map { it.question.chapter.trim() }.filter { it.isNotBlank() }.distinct().sortedBy { it.lowercase() }
    }
    val displayIndex = itemIndex.coerceIn(0, (filteredItems.size - 1).coerceAtLeast(0))
    val currentItem = filteredItems.getOrNull(displayIndex)

    LaunchedEffect(selectedQueue, currentItem?.question?.id, currentItem?.template?.id, shuffleSeed, variantCounter) {
        val previousVariant = variant
        variant = null
        generationError = null
        response = ""
        answered = false
        correct = false
        if (selectedQueue != "Practice") return@LaunchedEffect
        val template = currentItem?.template ?: return@LaunchedEffect
        val previous = previousVariant?.takeIf { it.templateId == template.id && it.templateVersion == template.version }
        val generated = NumericalPracticeVariantRules.generate(template, shuffleSeed, variantCounter, previous)
        generated.onSuccess { variant = it }.onFailure { generationError = it.message ?: "Could not generate this question." }
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Numerical Practice",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Text("Numerical templates have their own processing path. Drafts are reviewed here; only verified equations generate values and accept graded answers. Practice attempts do not change flashcard review scheduling or history.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selectedQueue == "Practice", { selectedQueue = "Practice" }, label = { Text("Practice (${verifiedItems.size})") })
            FilterChip(selectedQueue == "Needs review", { selectedQueue = "Needs review" }, label = { Text("Needs review (${draftItems.size})") })
        }

        Text("Subject", style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selectedSubject == "All subjects", {
                selectedSubject = "All subjects"; selectedChapter = "All chapters"; itemIndex = 0; shuffleSeed++
            }, label = { Text("All subjects") })
            subjects.forEach { subject ->
                FilterChip(selectedSubject == subject, {
                    selectedSubject = subject; selectedChapter = "All chapters"; itemIndex = 0; shuffleSeed++
                }, label = { Text(subject) })
            }
        }

        Text("Chapter", style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selectedChapter == "All chapters", {
                selectedChapter = "All chapters"; itemIndex = 0; shuffleSeed++
            }, label = { Text("All chapters") })
            chapters.forEach { chapter ->
                FilterChip(selectedChapter == chapter, {
                    selectedChapter = chapter; itemIndex = 0; shuffleSeed++
                }, label = { Text(chapter) })
            }
        }

        when {
            loading -> {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text(
                    "Loading numerical templates…",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            loadError != null -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    loadError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                OutlinedButton(onClick = { loadAttempt++ }, modifier = Modifier.fillMaxWidth()) {
                    Text("Retry loading questions")
                }
            }
            items.isEmpty() -> Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("No numerical templates yet", fontWeight = FontWeight.SemiBold)
                    Text("Import a Numerical question pack or create a Numerical question in Library. It will appear here for review and practice.", style = MaterialTheme.typography.bodySmall)
                }
            }
            selectedQueue == "Needs review" -> {
                if (filteredDraftItems.isEmpty()) {
                    Text("No numerical drafts match this subject and chapter.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    filteredDraftItems.forEach { draft ->
                        Card(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { onOpenQuestion(draft.question.id) }
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "Open numerical draft for ${draft.question.subject} ${draft.question.chapter}: ${draft.template.prompt}"
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("DRAFT • ${draft.question.subject.ifBlank { "Uncategorized" }} • ${draft.question.chapter.ifBlank { "No chapter" }}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(draft.template.prompt, style = MaterialTheme.typography.titleSmall)
                                Text("Equation: ${draft.template.answerExpression}", style = MaterialTheme.typography.bodySmall)
                                Text("Variables: ${draft.template.variables.joinToString { variable -> "${variable.name} (${variable.minimum}–${variable.maximum} ${variable.unit})" }}", style = MaterialTheme.typography.bodySmall)
                                Text("Open this question in Library by tapping this card. Review its variables, constraints, equation, units and tolerances in the Numerical template editor, then mark it Verified and save. It will move into Practice automatically.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            filteredItems.isEmpty() -> Text(if (draftItems.isNotEmpty()) "No verified numerical equations match these filters. Check Needs review for imported drafts." else "No numerical equations match this subject and chapter.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            currentItem != null -> {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${currentItem.question.subject.ifBlank { "Uncategorized" }}  •  ${currentItem.question.chapter.ifBlank { "All chapters" }}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        if (currentItem.question.topic.isNotBlank()) Text(currentItem.question.topic, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Equation ${displayIndex + 1} of ${filteredItems.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            variant?.prompt ?: currentItem.question.prompt,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text("Target equation: ${currentItem.template.answerExpression}${currentItem.template.answerUnit.takeIf { it.isNotBlank() }?.let { "  ($it)" }.orEmpty()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = response,
                            onValueChange = { if (!answered) response = it.take(100) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !answered && variant != null,
                            label = { Text("Your answer") },
                            placeholder = { Text(if (currentItem.template.answerUnit.isBlank()) "Enter a number" else "Include unit, e.g. 12 ${currentItem.template.answerUnit}") },
                            singleLine = true
                        )
                        if (generationError != null) Text(
                            generationError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        if (answered && variant != null) {
                            Text(
                                if (correct) "Correct — well done!" else "Not quite. Review the correct answer and working below.",
                                color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                            Text("Correct answer: ${NumericalTemplateEngine.format(variant!!.answer, currentItem.template.decimalPlaces, currentItem.template.significantFigures)}${variant!!.answerUnit.takeIf { it.isNotBlank() }?.let { " $it" }.orEmpty()}", fontWeight = FontWeight.SemiBold)
                            if (variant!!.explanation.isNotBlank()) Text(variant!!.explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (generationError != null) {
                            Text("Try another equation. This template may not have enough valid value combinations to generate a fresh version.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Button(onClick = {
                                itemIndex = if (filteredItems.size <= 1) 0 else (displayIndex + 1) % filteredItems.size
                                variantCounter++
                            }, modifier = Modifier.fillMaxWidth(), enabled = filteredItems.size > 0) { Text("Next equation") }
                        } else if (!answered) {
                            Button(
                                onClick = {
                                    val generated = variant ?: return@Button
                                    correct = NumericalTemplateEngine.isCorrect(currentItem.template, generated, response)
                                    answered = true
                                },
                                enabled = variant != null && response.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Check answer") }
                        } else {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { variantCounter++ }, modifier = Modifier.weight(1f)) { Text("New values") }
                                Button(onClick = {
                                    itemIndex = if (filteredItems.size <= 1) 0 else (displayIndex + 1) % filteredItems.size
                                    variantCounter++
                                }, modifier = Modifier.weight(1f)) { Text("Next equation") }
                            }
                        }
                    }
                }
            }
        }
    }
}
