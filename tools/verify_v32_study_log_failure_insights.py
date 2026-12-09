#!/usr/bin/env python3
"""Static contract checks for Study Log failure frequency insights."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "insights panel is present": 'testTag("study-log-failure-insights")' in screen,
    "insights panel is initially collapsed": 'mutableStateOf(false)' in screen and 'var showFailureInsights' in screen,
    "insights visibility has an accessible toggle": 'study-log-toggle-failure-insights' in screen and 'contentDescription = if (showFailureInsights)' in screen,
    "category frequency is grouped from log records": 'logs.groupingBy { it.failureCategory }.eachCount()' in screen,
    "category ranking is deterministic": 'thenBy { it.key }' in screen,
    "recurring questions are grouped by stable question ID": 'logs.groupBy { it.questionId }' in screen,
    "single-occurrence questions are excluded from recurring list": 'filter { it.failureCount > 1 }' in screen,
    "recurring questions are ordered by descending frequency": 'compareByDescending<RecurringStudyFailure> { it.failureCount }' in screen,
    "insights are bounded to top five recurring questions": 'recurringQuestionCounts.take(5)' in screen,
    "insights do not mutate logs or scheduling": 'onRetryQuestion' not in screen[screen.index('if (showFailureInsights)'):screen.index('OutlinedTextField(')],
    "recurring question rows have stable test tags": 'study-log-recurring-${recurring.questionId}' in screen,
    "Compose regression covers category and recurring frequency": 'studyLogFailureInsightsShowCategoryFrequencyAndRecurringQuestionsWithoutMutatingLogs' in tests,
    "Compose regression protects read and resolved states": 'originalReadStates' in tests and 'originalResolvedStates' in tests,
    "verifier is wired into Android CI": 'tools/verify_v32_study_log_failure_insights.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
