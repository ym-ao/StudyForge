#!/usr/bin/env python3
"""Static source-contract checks for explicit TalkBack roles on custom choice controls."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
checks = {
    "Compose RadioButton role is imported": "import androidx.compose.ui.semantics.Role" in study,
    "custom single-choice controls declare an explicit radio role": study.count("role = Role.RadioButton") == 5,
    "Study MCQ choices retain selected and correctness state": 'stateDescription = when { isCorrectOption -> "Correct answer"; selectedAnswer == option -> "Selected"; else -> "Not selected" }' in study,
    "Study numerical MCQ choices retain selected state": 'stateDescription = if (selectedAnswer == option.label) "Selected" else "Not selected"' in study,
    "Multipart Exam choices retain selected state": 'stateDescription = if (answers[part.id] == option) "Selected" else "Not selected"' in study,
    "Numerical Exam choices retain selected state": 'stateDescription = if (answers[q.id] == option.label) "Selected" else "Not selected"' in study,
    "Exam MCQ choices retain selected state": 'stateDescription = if (answers[q.id] == option) "Selected" else "Not selected"' in study,
    "Exam history expander declares button role": "role = Role.Button" in study,
    "Exam history expander describes expanded state": 'stateDescription = if (expandedAttemptId == attempt.id) "Details expanded" else "Details collapsed"' in study,
    "Exam history expander identifies the attempt": 'contentDescription = "Exam attempt ${index + 1}, ${attempt.scorePercent.toInt()} percent"' in study,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
