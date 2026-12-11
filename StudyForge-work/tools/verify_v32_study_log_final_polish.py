#!/usr/bin/env python3
"""Source-contract checks for the final Study Log completion/polish batch."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "custom start and end dates are local presentation state": all(x in screen for x in ['var customStartDate by remember { mutableStateOf("") }', 'var customEndDate by remember { mutableStateOf("") }']),
    "custom date parser uses ISO local calendar dates": 'DateTimeFormatter.ISO_LOCAL_DATE' in screen and 'LocalDate.parse(startText.trim(), formatter)' in screen and 'LocalDate.parse(endText.trim(), formatter)' in screen,
    "custom date parser rejects reversed and out-of-supported-range dates": 'start.isAfter(end)' in screen and 'start.year !in 1900..9999' in screen and 'end.year !in 1900..9999' in screen,
    "custom range uses local start-of-day boundaries": 'ZoneId.systemDefault()' in screen and 'start.atStartOfDay(zone)' in screen and 'end.plusDays(1).atStartOfDay(zone)' in screen,
    "custom range includes the entire selected end date": 'it.occurredAt >= customDateRange.first && it.occurredAt < customDateRange.second' in screen,
    "partial or invalid custom input yields no unfiltered results": 'hasCustomDateInput && customDateRange == null -> emptyList()' in screen,
    "custom date fields have stable UI test tags": 'study-log-custom-start-date' in screen and 'study-log-custom-end-date' in screen,
    "custom date validation and active states are visible": 'study-log-custom-date-error' in screen and 'study-log-custom-date-active' in screen,
    "custom date range can be cleared independently": 'study-log-clear-custom-date' in screen and 'customStartDate = ""; customEndDate = ""' in screen,
    "custom dates participate in reset visibility and reset behavior": 'hasCustomDateInput || oldestFirst' in screen and 'customStartDate = ""' in screen and 'customEndDate = ""' in screen,
    "quick time presets clear custom dates before applying": 'selectedTimeRange = range' in screen and screen.index('selectedTimeRange = range') < screen.index('customStartDate = ""', screen.index('selectedTimeRange = range')),
    "custom range composes after resolution, unread and category filters": screen.index('val resolutionFilteredLogs =') < screen.index('val readFilteredLogs =') < screen.index('val categoryFilteredLogs =') < screen.index('val customDateRange =') < screen.index('val timeFilteredLogs ='),
    "custom range then composes with text search and sorting": screen.index('val timeFilteredLogs =') < screen.index('val searchedLogs =') < screen.index('val visibleLogs ='),
    "bulk resolution and reopen actions remain limited to narrowed visible sets": 'visibleResolvedCount > 0 && visibleLogs.size < logs.size' in screen and 'visibleUnresolvedCount > 0 && visibleLogs.size < logs.size' in screen,
    "stale incident comparison selections are pruned when incident records disappear": 'LaunchedEffect(investigationTimeline)' in screen and 'selectedComparisonIncidentKeys = selectedComparisonIncidentKeys.filter { it in validIncidentKeys }' in screen,
    "stale investigation navigation closes when its incident disappears": 'currentIncidentKey !in validIncidentKeys' in screen and 'highlightedIncidentLogId = null' in screen,
    "Compose regression covers inclusive custom range and filter composition": 'studyLogCustomDateRangeIsInclusiveComposesWithFiltersAndResets' in test,
    "Compose regression covers invalid custom ranges without exposing all records": 'studyLogInvalidCustomDateRangeDoesNotSilentlyShowUnfilteredEntries' in test,
    "custom date regressions protect read and resolved state": 'assertTrue(readChanges.isEmpty())' in test and 'assertTrue(resolvedChanges.isEmpty())' in test,
    "final Study Log verifier is wired into Android CI": 'tools/verify_v32_study_log_final_polish.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
