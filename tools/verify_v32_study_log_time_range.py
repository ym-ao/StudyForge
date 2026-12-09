#!/usr/bin/env python3
"""Source-contract checks for Study Log relative time-range filtering."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "time-range selection is local presentation state": 'var selectedTimeRange by remember { mutableStateOf("all") }' in screen,
    "24-hour, 7-day and 30-day cutoffs are supported": all(x in screen for x in ['"24h" -> nowMillis - 24L * 60 * 60 * 1000', '"7d" -> nowMillis - 7L * 24 * 60 * 60 * 1000', '"30d" -> nowMillis - 30L * 24 * 60 * 60 * 1000']),
    "range filtering excludes future-dated records": 'it.occurredAt >= cutoff && it.occurredAt <= nowMillis' in screen,
    "time filtering composes after resolution unread and category filters": screen.index('val readFilteredLogs =') < screen.index('val categoryFilteredLogs =') < screen.index('val timeFilteredLogs ='),
    "search narrows the time-filtered records": 'timeFilteredLogs.filter { log ->' in screen,
    "time presets display record counts": 'Text("$label ($rangeCount)")' in screen and 'study-log-time-$range' in screen,
    "all-time option is available": '"all" to "All time"' in screen,
    "time range participates in reset visibility and reset action": 'selectedTimeRange != "all"' in screen and 'selectedTimeRange = "all"' in screen,
    "empty state explains widening the date range": '"No study logs in this time range"' in screen and '"Choose All time or a wider time range' in screen,
    "Compose regression covers time/category/search composition and reset": 'studyLogTimeRangeFilterComposesWithCategoryAndSearchAndCanBeReset' in test,
    "Compose regression checks 7-day filtering and reset counts": all(x in test for x in ['study-log-time-7d', 'Showing 2 of 4 entries', 'Showing 4 of 4 entries']),
    "Compose regression protects read and resolved records": 'assertTrue(readChanges.isEmpty())' in test and 'assertTrue(resolvedChanges.isEmpty())' in test,
    "time-range verifier is wired into Android CI": 'tools/verify_v32_study_log_time_range.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
