#!/usr/bin/env python3
"""Static source-contract checks for accessible Exam setup and results."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
checks = {
    "Exam setup title is a semantic heading": 'Text("Exam mode", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })' in study,
    "Exam results title is a semantic heading": 'Text("Exam results", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })' in study,
    "Exam score summary merges descendants": "Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }" in study,
    "Exam score summary announces points": 'Text("${"%.2f".format(totalEarned)} / ${"%.2f".format(totalPossible)} points"' in study,
    "Exam score summary includes weighted percentage": 'Text("$percent% weighted score")' in study,
    "Exam score summary includes marked and unanswered counts": 'Text("Marked: ${marked.values.count { it }} • Unanswered: ${examQuestions.count { !hasAnswer(it) }}"' in study,
    "Each result question is a semantic heading": 'modifier = Modifier.semantics { heading() }' in study and 'Question ${i + 1}' in study,
    "Multipart breakdown remains a polite live region": 'Multipart breakdown:' in study and 'modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }' in study,
    "Manual part grading remains editable in result review": 'Examiner-awarded points (0–${part.points})' in study,
    "Exam results verifier is wired into CI": "verify_v32_exam_results_accessibility.py" in (ROOT / ".github/workflows/android-apk.yml").read_text(),
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
