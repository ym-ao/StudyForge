package com.studyforge.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import io.ratex.RaTeXView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.studyforge.app.data.ContentBlockParsing
import com.studyforge.app.data.DerivationRules
import com.studyforge.app.data.ImageOcclusionRules

/** Native Canvas-based math rendering with a non-crashing plain-text fallback. */
@Composable
fun LatexFormulaView(latex: String, modifier: Modifier = Modifier) {
    val source = latex.trim().take(5000)
    if (source.isBlank()) return
    AndroidView(
        modifier = modifier.fillMaxWidth().heightIn(min = 42.dp, max = 240.dp),
        factory = { context ->
            FrameLayout(context).apply { renderFormulaSafely(source) }
        },
        update = { container -> container.renderFormulaSafely(source) }
    )
}

/** Avoid repeating expensive parsing on unrelated Compose recompositions. */
private fun FrameLayout.renderFormulaSafely(source: String) {
    if (tag == source && childCount > 0) return
    tag = source
    removeAllViews()

    val rendered = if (source.length <= 1500) {
        runCatching {
            RaTeXView(context).apply {
                latex = source
                fontSize = 22f
                displayMode = true
            }
        }.getOrNull()
    } else null

    if (rendered != null) {
        addView(rendered, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    } else {
        val fallback = TextView(context).apply {
            text = if (source.length > 1500) {
                "Formula is too long to preview. Open the question to edit it."
            } else {
                "Formula preview unavailable\n$source"
            }
            textSize = 16f
            setPadding(10, 8, 10, 8)
        }
        addView(fallback, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }
}

/** Small offline Markdown-like renderer for headings, bullets, bold, italic and inline code. */
@Composable
fun RichContentText(content: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyLarge) {
    if (content.isBlank()) return
    val annotated = AnnotatedString.Builder()
    content.lineSequence().forEachIndexed { lineIndex, line ->
        if (lineIndex > 0) annotated.append("\n")
        val trimmed = line.trimStart()
        when {
            trimmed.startsWith("### ") -> appendStyledLine(annotated, trimmed.removePrefix("### "), SpanStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp))
            trimmed.startsWith("## ") -> appendStyledLine(annotated, trimmed.removePrefix("## "), SpanStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp))
            trimmed.startsWith("# ") -> appendStyledLine(annotated, trimmed.removePrefix("# "), SpanStyle(fontWeight = FontWeight.Bold, fontSize = 20.sp))
            trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                annotated.append("• ")
                appendInlineMarkup(annotated, trimmed.drop(2))
            }
            else -> appendInlineMarkup(annotated, line)
        }
    }
    Text(annotated.toAnnotatedString(), modifier = modifier, style = style)
}

private fun appendStyledLine(builder: AnnotatedString.Builder, text: String, style: SpanStyle) {
    builder.pushStyle(style)
    appendInlineMarkup(builder, text)
    builder.pop()
}

private fun appendInlineMarkup(builder: AnnotatedString.Builder, text: String) {
    val pattern = Regex("\\*\\*(.+?)\\*\\*|\\*(.+?)\\*|`(.+?)`|__(.+?)__|==(.+?)==")
    var cursor = 0
    for (match in pattern.findAll(text)) {
        if (match.range.first > cursor) builder.append(text.substring(cursor, match.range.first))
        when {
            match.groups[1] != null -> {
                builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                builder.append(match.groups[1]!!.value)
                builder.pop()
            }
            match.groups[2] != null -> {
                builder.pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                builder.append(match.groups[2]!!.value)
                builder.pop()
            }
            match.groups[3] != null -> {
                builder.pushStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color.LightGray.copy(alpha = 0.25f), textDecoration = TextDecoration.None))
                builder.append(match.groups[3]!!.value)
                builder.pop()
            }
            match.groups[4] != null -> {
                builder.pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                builder.append(match.groups[4]!!.value)
                builder.pop()
            }
            else -> {
                builder.pushStyle(SpanStyle(background = Color.Yellow.copy(alpha = 0.35f)))
                builder.append(match.groups[5]!!.value)
                builder.pop()
            }
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) builder.append(text.substring(cursor))
}

/** Renders image bytes embedded in the local question record; no network or URI permission is needed. */
@Composable
fun OfflineImageBlock(base64: String, description: String) {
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
        !decoded.first -> androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        decoded.second != null -> androidx.compose.foundation.Image(
            bitmap = decoded.second!!,
            contentDescription = description.ifBlank { "Question image" },
            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
            contentScale = androidx.compose.ui.layout.ContentScale.Fit
        )
        else -> Text("Image unavailable or invalid", color = MaterialTheme.colorScheme.error)
    }
}


/** Embedded diagram with normalized rectangular occlusion masks. Region coordinates are percentages of the image. */
@Composable
fun ImageOcclusionDiagram(base64: String, description: String, regions: List<ImageOcclusionRules.Region>, revealAnswers: Boolean) {
    val decoded by produceState<Pair<Boolean, androidx.compose.ui.graphics.ImageBitmap?>>(false to null, base64) {
        value = withContext(Dispatchers.Default) {
            val bitmap = runCatching {
                val bytes = android.util.Base64.decode(base64, android.util.Base64.DEFAULT)
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
            true to bitmap
        }
    }
    val bitmap = decoded.second
    if (!decoded.first) {
        androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        return
    }
    if (bitmap == null) {
        Text("Diagram unavailable or invalid", color = MaterialTheme.colorScheme.error)
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat())) {
        androidx.compose.foundation.Image(
            bitmap = bitmap,
            contentDescription = description.ifBlank { "Diagram with occluded regions" },
            modifier = Modifier.fillMaxWidth().aspectRatio(bitmap.width.toFloat() / bitmap.height.toFloat()),
            contentScale = androidx.compose.ui.layout.ContentScale.FillBounds
        )
        regions.forEachIndexed { index, region ->
            val left = maxWidth * (region.x / 100.0).toFloat()
            val top = maxHeight * (region.y / 100.0).toFloat()
            val width = maxWidth * (region.width / 100.0).toFloat()
            val height = maxHeight * (region.height / 100.0).toFloat()
            Box(
                modifier = Modifier.offset(x = left, y = top).size(width = width, height = height)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f), RoundedCornerShape(5.dp))
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(5.dp))
                    .semantics(mergeDescendants = true) {
                        contentDescription = if (revealAnswers) {
                            "Diagram region ${index + 1}, ${region.id}: ${region.label}"
                        } else {
                            "Diagram region ${index + 1}, ${region.id}, answer hidden"
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(if (revealAnswers) region.label else (index + 1).toString(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

/** Table block format: pipe-separated cells, one row per line. */
@Composable
fun ContentTable(source: String) {
    val rows = androidx.compose.runtime.remember(source) { ContentBlockParsing.tableRows(source) }
    if (rows.isEmpty()) return
    val columns = rows.maxOf { it.size }.coerceAtMost(8)
    Column(Modifier.fillMaxWidth()) {
        rows.take(30).forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(columns) { columnIndex ->
                    val cell = row.getOrNull(columnIndex).orEmpty()
                    androidx.compose.foundation.layout.Box(
                        Modifier.weight(1f).padding(1.dp)
                            .background(if (rowIndex == 0) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                            .padding(7.dp)
                    ) {
                        Text(cell, style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (rowIndex == 0) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }
}

/** Graph block format: numeric x,y pairs, one pair per line. Axes are normalized to the data range. */
@Composable
fun ContentGraph(source: String) {
    val points = androidx.compose.runtime.remember(source) { ContentBlockParsing.graphPoints(source) }
    if (points.size < 2) {
        Text("Enter at least two numeric x,y pairs, one per line.", style = MaterialTheme.typography.bodySmall)
        return
    }
    val minX = points.minOf { it.first }; val maxX = points.maxOf { it.first }
    val minY = points.minOf { it.second }; val maxY = points.maxOf { it.second }
    val spanX = (maxX - minX).takeIf { it != 0f } ?: 1f
    val spanY = (maxY - minY).takeIf { it != 0f } ?: 1f
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.tertiary
    val graphDescription = buildString {
        append("Line graph with ${points.size} plotted points. ")
        append("Horizontal values range from $minX to $maxX. ")
        append("Vertical values range from $minY to $maxY. ")
        append("Coordinates: ")
        append(points.take(40).joinToString("; ") { (x, y) -> "x $x, y $y" })
        if (points.size > 40) append("; and ${points.size - 40} more points")
    }
    androidx.compose.foundation.Canvas(
        Modifier.fillMaxWidth().heightIn(min = 180.dp).height(210.dp).padding(8.dp)
            .semantics { contentDescription = graphDescription }
    ) {
        val left = 24f; val right = size.width - 12f; val top = 12f; val bottom = size.height - 24f
        drawLine(axisColor, androidx.compose.ui.geometry.Offset(left, bottom), androidx.compose.ui.geometry.Offset(right, bottom), 2f)
        drawLine(axisColor, androidx.compose.ui.geometry.Offset(left, top), androidx.compose.ui.geometry.Offset(left, bottom), 2f)
        val mapped = points.map { (x, y) ->
            androidx.compose.ui.geometry.Offset(left + (x - minX) / spanX * (right - left), bottom - (y - minY) / spanY * (bottom - top))
        }
        for (i in 0 until mapped.lastIndex) drawLine(lineColor, mapped[i], mapped[i + 1], 3f)
        mapped.forEach { drawCircle(pointColor, 4f, it) }
    }
    Text("x: $minX to $maxX    y: $minY to $maxY", style = MaterialTheme.typography.labelSmall)
}


/** Structured derivation authoring; persists through the existing text block representation. */
@Composable
fun DerivationEditor(source: String, onSourceChange: (String) -> Unit) {
    val steps = remember(source) {
        mutableStateListOf<DerivationRules.Step>().apply {
            addAll(DerivationRules.parse(source).ifEmpty { listOf(DerivationRules.Step("", "", "")) })
        }
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
        Text("Derivation steps", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text("Build the solution one step at a time. Equations are checked against the expected equation and accepted alternatives; this is text matching, not symbolic algebra.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        steps.forEachIndexed { index, step ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Text("Step ${index + 1}", modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {
                            if (index > 0) { val item = steps.removeAt(index); steps.add(index - 1, item); onSourceChange(DerivationRules.serialize(steps)) }
                        }, enabled = index > 0) { Text("Up") }
                        TextButton(onClick = {
                            if (index < steps.lastIndex) { val item = steps.removeAt(index); steps.add(index + 1, item); onSourceChange(DerivationRules.serialize(steps)) }
                        }, enabled = index < steps.lastIndex) { Text("Down") }
                        TextButton(onClick = {
                            if (steps.size > 1) { steps.removeAt(index); onSourceChange(DerivationRules.serialize(steps)) }
                        }, enabled = steps.size > 1) { Text("Remove") }
                    }
                    OutlinedTextField(step.title, { value -> steps[index] = step.copy(title = value.take(120)); onSourceChange(DerivationRules.serialize(steps)) }, modifier = Modifier.fillMaxWidth(), label = { Text("Step title") }, singleLine = true)
                    OutlinedTextField(step.equation, { value -> steps[index] = step.copy(equation = value.take(2000)); onSourceChange(DerivationRules.serialize(steps)) }, modifier = Modifier.fillMaxWidth(), label = { Text("Expected equation (LaTeX supported)") }, minLines = 2)
                    if (step.equation.isNotBlank()) LatexFormulaView(step.equation)
                    OutlinedTextField(step.explanation, { value -> steps[index] = step.copy(explanation = value.take(2000)); onSourceChange(DerivationRules.serialize(steps)) }, modifier = Modifier.fillMaxWidth(), label = { Text("Explanation (optional)") }, minLines = 2)
                    OutlinedTextField(step.acceptedAnswers.joinToString("; "), { value -> steps[index] = step.copy(acceptedAnswers = value.split(';').map(String::trim).filter(String::isNotBlank).take(12)); onSourceChange(DerivationRules.serialize(steps)) }, modifier = Modifier.fillMaxWidth(), label = { Text("Accepted alternatives (separate with ;)") }, minLines = 1)
                    OutlinedTextField(step.hint, { value -> steps[index] = step.copy(hint = value.take(1000)); onSourceChange(DerivationRules.serialize(steps)) }, modifier = Modifier.fillMaxWidth(), label = { Text("Optional hint") }, minLines = 2)
                }
            }
        }
        OutlinedButton(onClick = {
            if (steps.size < 40) { steps.add(DerivationRules.Step("", "", "")); onSourceChange(DerivationRules.serialize(steps)) }
        }, enabled = steps.size < 40) { Text("Add derivation step (${steps.size}/40)") }
        DerivationRules.validate(steps.toList())?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}

/** Interactive, deterministic derivation practice. It checks authored text forms, not algebraic equivalence. */
@Composable
fun DerivationBlock(source: String) {
    val steps = androidx.compose.runtime.remember(source) { DerivationRules.parse(source).take(40) }
    var activeStep by androidx.compose.runtime.remember(source) { androidx.compose.runtime.mutableIntStateOf(0) }
    var response by androidx.compose.runtime.remember(source) { androidx.compose.runtime.mutableStateOf("") }
    var checked by androidx.compose.runtime.remember(source) { androidx.compose.runtime.mutableStateOf<Boolean?>(null) }
    var revealed by androidx.compose.runtime.remember(source) { androidx.compose.runtime.mutableStateOf(false) }
    var hintRevealed by androidx.compose.runtime.remember(source) { androidx.compose.runtime.mutableStateOf(false) }
    val completedSteps = androidx.compose.runtime.remember(source) {
        androidx.compose.runtime.mutableStateListOf<Boolean>().apply { repeat(steps.size) { add(false) } }
    }
    val attempts = androidx.compose.runtime.remember(source) {
        androidx.compose.runtime.mutableStateListOf<Int>().apply { repeat(steps.size) { add(0) } }
    }
    if (steps.isEmpty()) return
    val step = steps[activeStep.coerceIn(steps.indices)]
    val completedCount = completedSteps.count { it }
    val allComplete = completedCount == steps.size
    fun moveTo(index: Int) {
        activeStep = index.coerceIn(steps.indices)
        response = ""
        checked = null
        revealed = false
        hintRevealed = false
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
        Text(
            "Derivation practice · ${activeStep + 1} / ${steps.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() }
        )
        androidx.compose.material3.LinearProgressIndicator(
            progress = { completedCount.toFloat() / steps.size.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "$completedCount of ${steps.size} steps completed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.semantics {
                liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite
                stateDescription = "$completedCount of ${steps.size} steps completed"
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
        ) {
            steps.forEachIndexed { index, _ ->
                androidx.compose.material3.FilterChip(
                    selected = activeStep == index,
                    onClick = { moveTo(index) },
                    enabled = index == 0 || (0 until index).all { completedSteps[it] },
                    label = { Text(if (completedSteps[index]) "✓ ${index + 1}" else "${index + 1}") }
                )
            }
        }
        Text("${activeStep + 1}. ${step.title.ifBlank { "Find the next step" }}", fontWeight = FontWeight.SemiBold)
        androidx.compose.material3.OutlinedTextField(
            value = response,
            onValueChange = { response = it; checked = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Your equation for this step") },
            placeholder = { Text("Enter an equation or expression") },
            minLines = 1,
            maxLines = 3,
            enabled = !revealed
        )
        if (step.hint.isNotBlank()) {
            androidx.compose.material3.OutlinedButton(onClick = { hintRevealed = !hintRevealed }) { Text(if (hintRevealed) "Hide hint" else "Show hint") }
            if (hintRevealed) Card(colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Text(step.hint, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.Button(
                onClick = {
                    attempts[activeStep] = attempts[activeStep] + 1
                    checked = DerivationRules.isAccepted(step, response)
                    if (checked == true) completedSteps[activeStep] = true
                },
                enabled = response.isNotBlank() && !revealed
            ) { Text("Check step") }
            androidx.compose.material3.OutlinedButton(
                onClick = { revealed = true; checked = null; completedSteps[activeStep] = true },
                enabled = !revealed
            ) { Text("Reveal step") }
        }
        Text("Attempts on this step: ${attempts[activeStep]}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        when {
            checked == true -> Text(
                "Correct — this matches an accepted form.",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite }
            )
            checked == false -> Text(
                "Not an accepted form yet. Try again or reveal the step.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite }
            )
            completedSteps[activeStep] && !revealed -> Text("Previously completed. You can practise this step again.", color = MaterialTheme.colorScheme.primary)
        }
        if (revealed) {
            Text("Expected equation", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            LatexFormulaView(step.equation)
            if (step.explanation.isNotBlank()) RichContentText(step.explanation)
        }
        Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.OutlinedButton(onClick = { moveTo(activeStep - 1) }, enabled = activeStep > 0) { Text("Previous") }
            androidx.compose.material3.Button(
                onClick = { moveTo(activeStep + 1) },
                enabled = activeStep < steps.lastIndex && completedSteps[activeStep]
            ) { Text("Next step") }
        }
        if (allComplete) {
            Card(colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
                Text("Derivation complete — all ${steps.size} steps completed.", modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onTertiaryContainer, fontWeight = FontWeight.SemiBold)
            }
        } else if (activeStep == steps.lastIndex) {
            Text("Final step · ${steps.size - completedCount} remaining", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
