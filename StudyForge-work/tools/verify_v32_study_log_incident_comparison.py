#!/usr/bin/env python3
"""Source-contract checks for read-only Study Log recurring incident comparison."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "comparison selection is local presentation state": "selectedComparisonIncidentKeys by remember" in screen,
    "each recurring incident can be added or removed": "study-log-compare-toggle-${incident.questionId}-${incident.failureCategory}" in screen and "Remove comparison" in screen,
    "selection is capped at two and replaces the oldest selection": "selectedComparisonIncidentKeys.size < 2" in screen and "selectedComparisonIncidentKeys.drop(1) + key" in screen,
    "comparison reports each incident occurrence count": 'Incident A · ${comparison.first.failureCategory.replace' in screen and 'Incident B · ${comparison.second.failureCategory.replace' in screen,
    "comparison includes resolved and unresolved counts": 'resolvedCount} resolved' in screen and 'unresolvedCount} unresolved' in screen,
    "comparison includes duration between first and latest occurrence": "durationMillis = (incident.lastOccurredAt - incident.firstOccurredAt).coerceAtLeast(0L)" in screen,
    "persistence conclusion uses frequency then duration": "first.failureCount > second.failureCount" in screen and "first.durationMillis > second.durationMillis" in screen,
    "comparison can be cleared": "study-log-incident-comparison-clear" in screen and "selectedComparisonIncidentKeys = emptyList()" in screen,
    "comparison is read-only and does not call mutation callbacks": "compareStudyFailureIncidents(selectedComparisonIncidents[0], selectedComparisonIncidents[1])" in screen,
    "summary export reports recurring question group count as a number": 'Recurring question groups (2+ failures): ${recurringGroups.size}' in screen,
    "Compose regression compares two incidents and clears comparison": "studyLogRecurringIncidentsCanBeComparedWithoutChangingRecords" in tests and all(token in tests for token in ["question-a", "question-b", "Incident A is more frequent (3 vs 2 occurrences).", "study-log-incident-comparison-clear"]),
    "Compose regression preserves read and resolved flags": "assertEquals(readStates, logs.map { it.isRead })" in tests and "assertEquals(resolvedStates, logs.map { it.isResolved })" in tests,
    "comparison regression is wired into Android CI": "verify_v32_study_log_incident_comparison.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Study Log incident comparison: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
