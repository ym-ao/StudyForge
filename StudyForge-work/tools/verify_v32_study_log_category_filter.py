#!/usr/bin/env python3
"""Source-contract checks for composable Study Log failure-category filtering."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "category options derive from current log records": "logs.map { it.failureCategory }.distinct().sorted()" in screen,
    "category filtering is presentation-only": "readFilteredLogs.filter { it.failureCategory == category }" in screen,
    "category filter composes with time range": screen.index('val categoryFilteredLogs =') < screen.index('val timeFilteredLogs ='),
    "category filter composes with search": "timeFilteredLogs.filter { log ->" in screen,
    "category controls remain available to clear a stale selection": "availableFailureCategories.size > 1 || selectedFailureCategory != null" in screen,
    "category chips expose counts": 'Text("$category ($categoryCount)")' in screen,
    "all categories option clears category selection": 'selectedFailureCategory = null' in screen,
    "category selection toggles": "selectedFailureCategory = if (selectedFailureCategory == category) null else category" in screen,
    "category filter participates in reset visibility": "selectedFailureCategory != null" in screen,
    "reset clears category selection": "selectedFailureCategory = null" in screen,
    "category-specific empty state is provided": 'No ${selectedFailureCategory!!.lowercase()} study logs' in screen,
    "category chips have stable test tags": 'study-log-category-${category.lowercase()' in screen,
    "compose regression covers category filter and reset": "studyLogFailureCategoryFilterComposesWithSearchAndCanBeReset" in test,
    "compose regression checks filtered visible count": 'assertTextEquals("Showing 2 of 3 entries")' in test,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
