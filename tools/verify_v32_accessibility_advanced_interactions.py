#!/usr/bin/env python3
"""Static source-contract checks for accessible V3.2 advanced interactions."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
content = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyContent.kt").read_text()
checks = {
    "Compose semantics imports are present": "import androidx.compose.ui.semantics.semantics" in study,
    "matching radio controls expose spoken item pair": 'contentDescription = "Match $left with $right"' in study,
    "matching selection state is announced": 'stateDescription = if (chosenPairs[left] == right) "Selected" else "Not selected"' in study,
    "matching left-side prompts remain semantic headings with response state": study.count("heading()") >= 2 and 'stateDescription = "Pair ${pairIndex + 1} of ${options.size}. "' in study,
    "matching result feedback is a polite live region": 'Some matches are incorrect.' in study and 'modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }' in study,
    "ordering move-up controls have item-specific labels": 'contentDescription = "Move $item up from position ${itemIndex + 1}"' in study,
    "ordering move-down controls have item-specific labels": 'contentDescription = "Move $item down from position ${itemIndex + 1}"' in study,
    "ordering result feedback is a polite live region": 'That order is not correct.' in study,
    "study image-occlusion fields identify region and edit state": 'contentDescription = "Answer for diagram region ${regionIndex + 1}, ${region.id}"' in study and 'Answer editable' in study,
    "image-occlusion study feedback is announced politely": 'All diagram labels are correct' in study,
    "exam image-occlusion fields identify each region": 'contentDescription = "Exam answer for diagram region ${regionIndex + 1}, ${region.id}"' in study,
    "multipart part titles are semantic headings": 'contentDescription = "Part ${partIndex + 1} of ${qParts.size}, worth ${part.points} points"' in study and 'heading()' in study,
    "multipart prompts are semantic headings": 'Text(part.prompt, fontWeight = FontWeight.Medium, modifier = Modifier.semantics { heading() })' in study,
    "multipart choice controls expose selected state": 'contentDescription = "Part ${partIndex + 1}, option $option"' in study and 'stateDescription = if (answers[part.id] == option) "Selected" else "Not selected"' in study,
    "multipart free-response fields identify their part": 'contentDescription = "Answer for multipart part ${partIndex + 1}: ${part.prompt}"' in study,
    "exam matching controls expose spoken pair labels": 'contentDescription = "Match $left with $right"' in study,
    "exam matching prompt and left-side items remain semantic headings": 'Text("Match each item with its corresponding pair", modifier = Modifier.semantics { heading() })' in study and study.count("heading()") >= 2 and 'stateDescription = "Pair ${pairIndex + 1} of ${options.size}. "' in study,
    "exam ordering controls expose spoken movement labels": 'contentDescription = "Move $item up from position ${itemIndex + 1}"' in study and 'contentDescription = "Move $item down from position ${itemIndex + 1}"' in study,
    "exam ordering prompt is a semantic heading": 'Text("Arrange the items using the arrows", modifier = Modifier.semantics { heading() })' in study,
    "multipart summary is announced as a polite live region": 'Multipart breakdown:' in study and 'modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }' in study,
    "diagram masks retain region-level semantic descriptions": 'Diagram region ${index + 1}, ${region.id}, answer hidden' in content,
    "diagram image retains meaningful alt text": 'contentDescription = description.ifBlank { "Diagram with occluded regions" }' in content,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
