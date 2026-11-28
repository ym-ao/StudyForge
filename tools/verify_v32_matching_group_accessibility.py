#!/usr/bin/env python3
"""Static source-contract checks for accessible Matching radio groups."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "Compose selectableGroup semantics is imported": "import androidx.compose.foundation.selection.selectableGroup" in study,
    "Study Matching groups each set of right-side choices": study.count("Column(Modifier.selectableGroup())") >= 2,
    "Study Matching identifies the prompt position": 'stateDescription = "Pair ${pairIndex + 1} of ${options.size}. "' in study,
    "Study Matching announces current selected pair": 'chosenPairs[left]?.let { "Matched with $it" }' in study,
    "Study Matching announces unanswered pair": '?: "No match selected")' in study,
    "Exam Matching uses indexed pair prompts": study.count("options.forEachIndexed { pairIndex, left ->") >= 2,
    "Exam Matching uses the same selectable radio-group semantics": study.count("Column(Modifier.selectableGroup())") >= 3,
    "Study and Exam retain explicit choice descriptions": study.count('contentDescription = "Match $left with $right"') == 2,
    "Study and Exam retain selected-state semantics": study.count('stateDescription = if (chosenPairs[left] == right) "Selected" else "Not selected"') == 2,
    "Matching group accessibility verifier is wired into CI": "verify_v32_matching_group_accessibility.py" in workflow,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
