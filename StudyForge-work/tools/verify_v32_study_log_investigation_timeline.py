#!/usr/bin/env python3
"""Source-contract checks for chronological recurring Study Log incident investigation."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
start = screen.index("internal fun buildStudyFailureInvestigationTimeline")
end = screen.index("private data class RecurringStudyFailure", start)
helper = screen[start:end]
checks = {
    "timeline groups by exact question and failure category": ".groupBy { it.questionId to it.failureCategory }" in helper,
    "single-occurrence records are excluded from recurring incidents": "if (entries.size < 2) null" in helper,
    "timeline sorts each incident chronologically with stable ID ties": "compareBy<StudyFailureLogEntity> { it.occurredAt }.thenBy { it.id }" in helper,
    "first and latest occurrence timestamps are retained": "firstOccurredAt = chronological.first().occurredAt" in helper and "lastOccurredAt = chronological.last().occurredAt" in helper,
    "recent event sequence is capped at the latest three timestamps": "chronological.takeLast(3).map { it.occurredAt }" in helper,
    "timeline retains stable IDs for every related occurrence": "occurrenceIds = chronological.map { it.id }" in helper,
    "resolved and unresolved counts are reported independently": "chronological.count { it.isResolved }" in helper and "chronological.count { !it.isResolved }" in helper,
    "incident groups have deterministic recency and identity ordering": "compareByDescending<StudyFailureInvestigationIncident> { it.lastOccurredAt }" in helper and "thenBy { it.questionId }" in helper and "thenBy { it.failureCategory }" in helper,
    "timeline helper is read-only and does not mutate source records": ".groupBy { it.questionId to it.failureCategory }" in helper and "logs.sort" not in helper and "logs.remove" not in helper,
    "timeline appears inside the expanded Failure insights panel": 'Text("Recurring incident timeline"' in screen and "if (showFailureInsights)" in screen,
    "timeline has an explicit empty state": 'study-log-investigation-timeline-empty' in screen and "No repeated incidents are available to investigate yet." in screen,
    "timeline rows expose stable test tags": 'study-log-investigation-incident-${incident.questionId}-${incident.failureCategory}' in screen,
    "timeline UI includes first and latest timestamps": 'First ${DateFormat.getDateTimeInstance().format(Date(incident.firstOccurredAt))}' in screen and 'Latest ${DateFormat.getDateTimeInstance().format(Date(incident.lastOccurredAt))}' in screen,
    "timeline UI includes resolution-state counts and recent sequence": 'Status: ${incident.unresolvedCount} unresolved · ${incident.resolvedCount} resolved' in screen and 'Recent sequence:' in screen,
    "Compose regression verifies chronology and state counts": "studyLogInvestigationTimelinePreservesChronologyAndResolutionCounts" in tests and "incident.recentOccurrences" in tests and 'assertEquals(1, incident.resolvedCount)' in tests and 'assertEquals(2, incident.unresolvedCount)' in tests,
    "Compose regression verifies stable occurrence IDs": 'assertEquals(listOf(first.id, middle.id, latest.id), incident.occurrenceIds)' in tests,
    "Compose regression verifies UI and source states remain unchanged": 'study-log-investigation-incident-question-retry-TIMEOUT' in tests and 'Status: 2 unresolved · 1 resolved' in tests and 'assertEquals(readStates, logs.map { it.isRead })' in tests and 'assertEquals(resolvedStates, logs.map { it.isResolved })' in tests,
    "investigation timeline verifier is wired into Android CI": "verify_v32_study_log_investigation_timeline.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Study Log investigation timeline: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
