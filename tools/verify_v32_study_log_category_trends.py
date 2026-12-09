#!/usr/bin/env python3
"""Source-contract checks for category comparisons and recurring failure alerts."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
helper_start = screen.index("internal fun buildStudyFailureTrend")
helper_end = screen.index("private data class RecurringStudyFailure", helper_start)
helper = screen[helper_start:helper_end]
checks = {
    "category comparison model exposes current and previous counts": "data class StudyFailureCategoryComparison" in screen and "val currentCount: Int" in screen and "val previousCount: Int" in screen,
    "category comparison delta is derived without stored mutable state": "val change: Int get() = currentCount - previousCount" in screen,
    "previous-period records are isolated using the existing UTC window": "val previousLogs = logs.filter" in helper and "it.occurredAt < previousPeriodEnd" in helper,
    "current category frequencies are aggregated": "currentCategoryCounts = recent.groupingBy { it.failureCategory }.eachCount()" in helper,
    "previous category frequencies are aggregated": "previousCategoryCounts = previousLogs.groupingBy { it.failureCategory }.eachCount()" in helper,
    "categories present in either period are compared": "currentCategoryCounts.keys + previousCategoryCounts.keys" in helper,
    "missing period counts safely default to zero": "currentCategoryCounts[category] ?: 0" in helper and "previousCategoryCounts[category] ?: 0" in helper,
    "category ordering is deterministic": "thenBy { it.category }" in helper,
    "category comparison UI is capped at three rows": "trend.categoryComparisons.take(3)" in screen,
    "category comparison UI exposes accessible change descriptions": "study-log-trend-category-comparison-" in screen and "in the previous seven days" in screen,
    "recurring category alerts require at least two recent failures": "filter { it.currentCount >= 2 }" in screen,
    "recurring category alert UI is capped at three rows": "recurringCategories.take(3)" in screen,
    "Compose regression covers category counts across both periods": "snapshot.categoryComparisons.map" in tests and '"TIMEOUT" to (2 to 1)' in tests and '"LOAD_ERROR" to (1 to 1)' in tests and '"DERIVATION" to (0 to 1)' in tests,
    "Compose regression covers a rising recurring category alert": 'snapshot.categoryComparisons.first { it.category == "TIMEOUT" }.change' in tests and 'study-log-trend-recurring-category-timeout' in tests,
    "category trend verifier is wired into Android CI": "verify_v32_study_log_category_trends.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Study Log category trends: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
