#!/usr/bin/env python3
"""Source-contract checks for privacy-conscious aggregate Study Log summaries."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
start = screen.index("internal fun formatStudyLogSummaryExport")
end = screen.index("internal fun formatStudyLogDiagnostics(", start)
formatter = screen[start:end]
checks = {
    "summary export action is available for visible records": 'testTag("study-log-copy-summary")' in screen and 'if (visibleLogs.isNotEmpty())' in screen,
    "summary export uses filtered visible records": 'formatStudyLogSummaryExport(visibleLogs)' in screen,
    "summary export uses platform clipboard": 'clipboardManager.setText(AnnotatedString(formatStudyLogSummaryExport(visibleLogs)))' in screen,
    "summary action has count-aware privacy accessibility description": 'privacy-conscious summary for all ${visibleLogs.size} visible study log entries' in screen,
    "summary identifies itself and reports exact entry count": 'StudyForge Study Log summary' in formatter and 'Entries: ${logs.size}' in formatter,
    "summary reports earliest and latest occurrence timestamps": 'logs.minOf { it.occurredAt }' in formatter and 'logs.maxOf { it.occurredAt }' in formatter and 'Date range:' in formatter,
    "summary reports read and resolved aggregate counts": 'logs.count { it.isResolved }' in formatter and 'logs.count { !it.isResolved }' in formatter and 'logs.count { it.isRead }' in formatter and 'logs.count { !it.isRead }' in formatter,
    "summary reports deterministic category frequency": 'logs.groupingBy { it.failureCategory }.eachCount()' in formatter and 'thenBy { it.key }' in formatter,
    "summary reports recurring question group count without listing identities": 'logs.groupingBy { it.questionId }.eachCount().values.filter { it > 1 }' in formatter and 'Recurring question groups (2+ failures)' in formatter,
    "summary counts repeated question/category pairs without exposing pair identities": 'logs.groupingBy { it.questionId to it.failureCategory }.eachCount().values.filter { it > 1 }' in formatter and 'Recurring question/category patterns (2+ failures)' in formatter,
    "summary reports count of categories with repeated failures": 'Recurring failure categories (2+ entries)' in formatter and 'recurringCategories.size' in formatter,
    "summary lists repeated category names and aggregate counts only": 'recurringCategories.forEach' in formatter and 'repeated entries' in formatter,
    "empty summary includes zero recurrence statistics": 'Recurring question/category patterns (2+ failures): 0' in formatter and 'Recurring failure categories (2+ entries): 0' in formatter,
    "summary formatter never writes question identifiers into the export": 'Question ID:' not in formatter and '${questionId}' not in formatter and 'questionId:' not in formatter,
    "summary formatter excludes prompts and failure messages": 'questionPrompt' not in formatter and 'log.message' not in formatter,
    "summary formatter explicitly documents privacy scope": 'question identifiers, prompts, messages and course labels are omitted' in formatter,
    "Compose regression verifies aggregate content, date range and recurrence statistics": 'studyLogCopiesAggregateSummaryWithoutQuestionContentOrIdentifiers' in tests and 'Date range:' in tests and 'Recurring question/category patterns (2+ failures): 1' in tests and 'Recurring failure categories (2+ entries): 1' in tests and 'TIMEOUT: 2 repeated entries' in tests,
    "Compose regression verifies question identifiers and content are omitted": 'assertFalse(copied.contains("private-question-identifier"))' in tests and 'assertFalse(copied.contains("Private prompt"))' in tests and 'assertFalse(copied.contains("Private stack detail"))' in tests,
    "summary export verifier is wired into Android CI": 'verify_v32_study_log_summary_export.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Study Log summary export: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
