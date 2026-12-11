#!/usr/bin/env python3
"""Source-contract checks for Study Log reset-view and visible-count behavior."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "active view options include resolution filter": 'selectedFilter != "all"' in screen,
    "active view options include unread filter": "|| unreadOnly" in screen,
    "active view options include sort order": "|| oldestFirst" in screen,
    "active view options include search": "normalizedSearchQuery.isNotBlank()" in screen,
    "active view options include time range": 'selectedTimeRange != "all"' in screen,
    "visible count reports current and total entries": '"Showing ${visibleLogs.size} of ${logs.size} entries"' in screen,
    "visible count has semantic announcement": 'Showing ${visibleLogs.size} of ${logs.size} study log entries' in screen,
    "reset control is conditional": "if (hasActiveViewOptions)" in screen,
    "reset clears search": 'searchQuery = ""' in screen,
    "reset restores all resolution entries": 'selectedFilter = "all"' in screen,
    "reset disables unread-only mode": "unreadOnly = false" in screen,
    "reset restores newest-first sorting": "oldestFirst = false" in screen,
    "reset restores all-time range": 'selectedTimeRange = "all"' in screen,
    "reset action has accessibility description and stable tag": 'study-log-reset-filters' in screen and "Clear search and reset all study log filters and sorting" in screen,
    "compose regression verifies count and reset": "studyLogResetViewClearsSearchFiltersAndSortWithoutMutatingEntries" in test,
    "compose regression protects read and resolved state": "assertTrue(readChanges.isEmpty())" in test and "assertTrue(resolvedChanges.isEmpty())" in test,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
