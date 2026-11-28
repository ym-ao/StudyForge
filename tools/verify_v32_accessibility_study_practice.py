#!/usr/bin/env python3
"""Static source-contract checks for Batch 24 study/practice accessibility."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyContent.kt").read_text()
practice = (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text()
checks = {
    "graph canvas exposes semantic description": "semantics { contentDescription = graphDescription }" in study,
    "graph description reports point count": 'append("Line graph with ${points.size} plotted points. ")' in study,
    "graph description reports x range": 'append("Horizontal values range from $minX to $maxX. ")' in study,
    "graph description reports y range": 'append("Vertical values range from $minY to $maxY. ")' in study,
    "graph description includes plotted coordinates": 'joinToString("; ")' in study and '"x $x, y $y"' in study,
    "graph description caps coordinate announcement": "points.take(40)" in study,
    "derivation progress is a heading": "import androidx.compose.ui.semantics.heading" in study and "Modifier.semantics { heading() }" in study,
    "derivation completion progress announces updates": 'stateDescription = "$completedCount of ${steps.size} steps completed"' in study,
    "derivation completion progress uses polite live region": "liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite" in study,
    "correct derivation feedback announces politely": 'Correct — this matches an accepted form.' in study and "liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite" in study,
    "incorrect derivation feedback announces politely": 'Not an accepted form yet.' in study,
    "numerical practice screen title is a heading": '"Numerical Practice"' in practice and "import androidx.compose.ui.semantics.heading" in practice and "Modifier.semantics { heading() }" in practice,
    "numerical loading status announces politely": 'Loading verified numerical equations…' in practice and "liveRegion = LiveRegionMode.Polite" in practice,
    "numerical question prompt is a heading": 'variant?.prompt ?: currentItem.question.prompt' in practice and "import androidx.compose.ui.semantics.heading" in practice and practice.count("Modifier.semantics { heading() }") >= 2,
    "existing numerical answer feedback remains live": 'if (correct) "Correct — well done!"' in practice and "liveRegion = LiveRegionMode.Polite" in practice,
    "image occlusion regions retain semantic descriptions": 'contentDescription = if (revealAnswers)' in study,
}
for label, ok in checks.items(): print(f"{'PASS' if ok else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
