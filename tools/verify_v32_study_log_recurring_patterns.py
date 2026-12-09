#!/usr/bin/env python3
"""Source-contract checks for question/category recurring failure grouping."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
start = screen.index("internal fun buildRecurringStudyFailurePatterns")
end = screen.index("private data class RecurringStudyFailure", start)
helper = screen[start:end]
checks = {
    "pattern key combines question and failure category": ".groupBy { it.questionId to it.failureCategory }" in helper,
    "single-occurrence combinations are excluded": "if (entries.size < 2) null" in helper,
    "group count is derived from source entries": "failureCount = entries.size" in helper,
    "latest occurrence is retained": "lastOccurredAt = entries.maxOf { it.occurredAt }" in helper,
    "ordering is deterministic after count and recency": "thenBy { it.questionId }" in helper and "thenBy { it.failureCategory }" in helper,
    "helper does not mutate log records": ".groupBy { it.questionId to it.failureCategory }" in helper and "logs.sort" not in helper and "logs.remove" not in helper,
    "insight panel labels recurring failure patterns": 'Text("Recurring failure patterns"' in screen,
    "empty state explains no repeated question-category pairs": "No question/category combination has failed more than once." in screen,
    "pattern rows expose stable test tags": "study-log-recurring-pattern-${pattern.questionId}-${pattern.failureCategory}" in screen,
    "pattern display includes latest occurrence": "Last occurred ${DateFormat.getDateTimeInstance().format(Date(pattern.lastOccurredAt))}" in screen,
    "Compose regression covers same question and same category recurrence": "buildRecurringStudyFailurePatterns(logs)" in tests and 'assertEquals("TIMEOUT", patterns.single().failureCategory)' in tests,
    "Compose regression distinguishes a different category and question": 'failureCategory = "LOAD_ERROR"' in tests and '"question-other"' in tests,
    "Compose regression checks source state is unchanged": "assertEquals(readStates, logs.map { it.isRead })" in tests and "assertEquals(resolvedStates, logs.map { it.isResolved })" in tests,
    "Compose regression is included in Android test source": "studyLogRecurringFailurePatternsGroupByQuestionAndCategory" in tests,
    "recurring-pattern verifier is wired into Android CI": "verify_v32_study_log_recurring_patterns.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Study Log recurring patterns: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
