#!/usr/bin/env python3
"""Static source-contract checks for polite Study answer/reveal announcements."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
checks = {
    "Study multi-select correctness feedback is a polite live region": 'if (right) "All correct options selected"' in study and 'modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }' in study,
    "Study MCQ correctness feedback is announced": 'if (right) "Correct answer" else "Not quite — review the correct answer."' in study,
    "Study numerical correctness feedback is announced": 'if (correct) "Correct answer" else "Check the expected value below"' in study,
    "invalid or unverified numerical template feedback is announced": all(text in study for text in ["This numerical question has no valid numerical template.", "This imported numerical template is still a Draft.", "This verified numerical template could not generate a valid question."]),
    "revealed answer heading is navigable as a heading": 'Text("Answer", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.semantics { heading() })' in study,
    "revealed answer content is announced politely": 'RichContentText(revealedAnswer, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })' in study,
    "explanation heading is navigable as a heading": 'Text("Explanation", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.semantics { heading() })' in study,
    "explanation content is announced politely": 'RichContentText(displayExplanation, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })' in study,
    "matching feedback remains a polite live region": 'Some matches are incorrect.' in study and 'modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }' in study,
    "ordering feedback remains a polite live region": 'That order is not correct.' in study,
    "image-occlusion feedback remains a polite live region": 'All diagram labels are correct' in study,
    "accessibility feedback verifier is wired into CI": "verify_v32_study_feedback_accessibility.py" in (ROOT / ".github/workflows/android-apk.yml").read_text(),
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
