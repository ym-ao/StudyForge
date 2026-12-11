#!/usr/bin/env python3
"""Static source-contract checks for Study/Exam choice and navigation accessibility."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
s = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
checks = {
    "Study MCQ options expose option identity": 'contentDescription = "Option ${prefix}, $option"' in s,
    "Study MCQ options expose selected/correct state": 'stateDescription = when { isCorrectOption -> "Correct answer"; selectedAnswer == option -> "Selected"; else -> "Not selected" }' in s,
    "Study numerical choices expose identity and selected state": 'contentDescription = "Option ${' in s and 'stateDescription = if (selectedAnswer == option.label) "Selected" else "Not selected"' in s,
    "Study multi-select checkboxes expose option identity": 'contentDescription = "Option ${' in s and 'stateDescription = if (selected) "Selected" else "Not selected"' in s,
    "Study multi-select grading feedback is announced": 'All correct options selected' in s and 'modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }' in s,
    "Study MCQ grading feedback is announced": 'Not quite — review the correct answer.' in s,
    "Study numerical grading feedback is announced": 'Check the expected value below' in s,
    "Exam question jump chips expose question and answer status": 'Go to question ${ix + 1}' in s and 'stateDescription = if (ix == safeIndex) "Current question" else "Not current"' in s,
    "Exam question position changes are announced": 'Question ${safeIndex + 1} of ${examQuestions.size}' in s and 'modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }' in s,
    "Exam numerical choices expose identity and selected state": 'Numerical choice ${(' in s and 'stateDescription = if (answers[q.id] == option.label) "Selected" else "Not selected"' in s,
    "Exam MCQ choices expose option identity and selected state": 'contentDescription = "Option ${(' in s and 'stateDescription = if (answers[q.id] == option) "Selected" else "Not selected"' in s,
    "Exam multi-select checkboxes expose option identity": 'contentDescription = "Option ${(' in s and 'answers[q.id] = MultiSelectRules.encode(next)' in s,
    "Exam answered/marked summary is a live region": 'Answered: ${examQuestions.count { hasAnswer(it) }}' in s and 'Marked: ${marked.values.count { it }}' in s,
    "Review mark control announces question and state": 'Mark question ${safeIndex + 1} for review' in s and 'Marked for review" else "Not marked for review"' in s,
    "Existing matching/ordering accessible controls retained": 'Move $item up from position ${itemIndex + 1}' in s and 'Match $left with $right' in s,
    "Multipart accessible choices retained": 'Part ${partIndex + 1}, option $option' in s,
    "Image occlusion accessible fields retained": 'Exam answer for diagram region ${regionIndex + 1}, ${region.id}' in s,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
