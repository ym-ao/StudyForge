#!/usr/bin/env python3
"""Static source-contract checks for touch targets and Exam navigation semantics."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
s = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
checks = {
    "48dp touch-target sizing is imported": "import androidx.compose.foundation.layout.heightIn" in s,
    "Study choice cards use 48dp minimum height": "heightIn(min = 48.dp).clickable(enabled = !checked)" in s,
    "Study numerical choices use 48dp minimum height": "heightIn(min = 48.dp).clickable { selectedAnswer = option.label }" in s,
    "Exam multipart choices use 48dp minimum height": "heightIn(min = 48.dp).clickable { answers[part.id] = option }" in s,
    "Exam numerical choices use 48dp minimum height": "heightIn(min = 48.dp).clickable { answers[q.id] = option.label }" in s,
    "Exam single-choice options use 48dp minimum height": "heightIn(min = 48.dp).clickable { answers[q.id] = option }" in s,
    "Exam question prompt is a semantic heading": "style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() }" in s,
    "Previous question control names its destination": 'contentDescription = "Go to previous question, ${safeIndex}"' in s,
    "Next question control names its destination": 'contentDescription = "Go to next question, ${safeIndex + 2}"' in s,
    "Submit action has a descriptive accessible name": 'contentDescription = "Review and submit exam"' in s,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
