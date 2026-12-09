#!/usr/bin/env python3
"""Source-contract checks for aggregate Study Log failure trends."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
start = screen.index("internal fun buildStudyFailureTrend")
end = screen.index("private data class RecurringStudyFailure", start)
helper = screen[start:end]
checks = {
    "trend panel is nested in the existing collapsed insights panel": 'if (showFailureInsights)' in screen and 'Failure trends · last 7 days' in screen,
    "trend aggregates all logs independently of active filters": 'buildStudyFailureTrend(logs, nowMillis)' in screen and 'independent of the filters below' in screen,
    "trend compares the current and previous seven-day periods": 'currentPeriodCount' in helper and 'previousPeriodCount' in helper and 'todayStart - 13L * dayMillis' in helper,
    "trend excludes future-dated entries": 'it.occurredAt <= nowMillis' in helper,
    "trend uses stable UTC epoch-day boundaries": 'Math.floorDiv(nowMillis, dayMillis)' in helper,
    "trend produces seven daily buckets": '(0..6).map { dayOffset ->' in helper,
    "daily buckets are bounded by their day and current time": 'start + dayMillis - 1L' in helper and 'if (dayOffset == 6) nowMillis' in helper,
    "trend computes increasing, decreasing and unchanged descriptions": 'Increasing ·' in helper and 'Decreasing ·' in helper and 'Unchanged ·' in helper,
    "category trend counts are deterministic": 'groupingBy { it.failureCategory }.eachCount()' in helper and 'thenBy { it.key }' in helper,
    "category display is capped at three rows": 'trend.categoryCounts.take(3)' in screen,
    "trend UI has stable semantics and test tags": 'study-log-trend-period-summary' in screen and 'study-log-trend-direction' in screen and 'study-log-trend-day-$index' in screen,
    "Compose regression checks period comparison, daily buckets and categories": 'studyLogFailureTrendsCompareSevenDayPeriodsAndShowCategoryCounts' in tests and 'assertEquals(3, snapshot.currentPeriodCount)' in tests and 'assertEquals(3, snapshot.previousPeriodCount)' in tests and 'assertEquals(listOf(0, 0, 0, 0, 1, 1, 1), snapshot.dailyCounts)' in tests,
    "Compose regression verifies unchanged total trend and category counts": 'assertFalse(snapshot.isIncreasing)' in tests and 'listOf("TIMEOUT" to 2, "LOAD_ERROR" to 1)' in tests,
    "trend verifier is wired into Android CI": 'verify_v32_study_log_trends.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Study Log trends: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
