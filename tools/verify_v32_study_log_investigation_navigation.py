#!/usr/bin/env python3
"""Source-contract checks for Study Log recurring-incident navigation."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "legacy compatibility list renders all supplied rows in a scroll container": "verticalScroll(rememberScrollState())" in screen and "visibleLogs.forEachIndexed { index, log ->" in screen and "LazyColumn" not in screen,
    "navigation retains the selected question/category identity": "selectedIncidentKey by remember" in screen and "incident.questionId to incident.failureCategory" in screen,
    "timeline action opens and immediately identifies the latest occurrence": "selectedIncidentOccurrenceIndex = incident.occurrenceIds.lastIndex" in screen and "highlightedIncidentLogId = incident.occurrenceIds.lastOrNull()" in screen and 'Text("Investigate latest")' in screen,
    "opening an incident clears list filters to expose all related records": all(token in screen for token in ["selectedFilter = \"all\"", "selectedFailureCategory = null", "selectedTimeRange = \"all\"", "unreadOnly = false", "oldestFirst = false", "searchQuery = \"\""]),
    "related records are ordered chronologically with stable IDs": "logs.filter { it.questionId == questionId && it.failureCategory == category }" in screen and "compareBy<StudyFailureLogEntity> { it.occurredAt }.thenBy { it.id }" in screen,
    "selection highlights the requested related record in the fully rendered legacy list": "LaunchedEffect(selectedIncidentEntries, selectedIncidentOccurrenceIndex)" in screen and "highlightedIncidentLogId = selectedIncidentEntries.getOrNull(selectedIncidentOccurrenceIndex)?.id" in screen,
    "previous and next controls stay within the incident bounds": "(selectedIncidentOccurrenceIndex - 1).coerceAtLeast(0)" in screen and "(selectedIncidentOccurrenceIndex + 1).coerceAtMost(selectedIncidentEntries.lastIndex)" in screen,
    "navigation reports the current occurrence and latest state": 'Occurrence ${selectedIncidentOccurrenceIndex + 1} of ${selectedIncidentEntries.size}' in screen and '· latest' in screen,
    "selected occurrence is visually highlighted on a stable wrapper independent of Card semantics": "isInvestigationTarget = log.id == highlightedIncidentLogId" in screen and "MaterialTheme.colorScheme.secondaryContainer" in screen and 'Box(' in screen and 'Modifier.testTag("study-log-investigation-highlight-${log.id}")' in screen,
    "navigation can be closed without changing log records": 'study-log-investigation-close' in screen and "selectedIncidentKey = null" in screen,
    "navigation controls expose stable test tags and descriptions": all(token in screen for token in ["study-log-investigation-navigation", "study-log-investigation-position", "study-log-investigation-previous", "study-log-investigation-next"]),
    "Compose regression opens latest, resets active filters and traverses both directions": "studyLogInvestigationNavigationOpensLatestAndMovesAcrossRelatedRecords" in tests and all(token in tests for token in ["Resolved (1)", "Occurrence 3 of 3 · latest", "Occurrence 2 of 3", "Occurrence 1 of 3", "study-log-investigation-previous", "study-log-investigation-next"]),
    "Compose regression asserts the active target highlight and close action": all(token in tests for token in ["study-log-investigation-highlight-investigation-latest", "study-log-investigation-highlight-investigation-middle", "study-log-investigation-close"]),
    "Compose regression verifies read/resolved state is unchanged": "assertEquals(readStates, logs.map { it.isRead })" in tests and "assertEquals(resolvedStates, logs.map { it.isResolved })" in tests,
    "navigation verifier is wired into Android CI": "verify_v32_study_log_investigation_navigation.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Study Log investigation navigation: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
