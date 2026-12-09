#!/usr/bin/env python3
"""Source-contract checks for expanding/collapsing visible Study Log details."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "expanded state is tracked by stable log ID": "var expandedLogIds by remember { mutableStateOf(emptySet<String>()) }" in screen,
    "visible expansion state is derived only from visible rows": "val allVisibleDetailsExpanded = visibleLogs.all { it.id in expandedLogIds }" in screen,
    "bulk action expands only current visible IDs": "expandedLogIds + visibleLogs.map { it.id }" in screen,
    "bulk action collapses only current visible IDs": "expandedLogIds - visibleLogs.map { it.id }.toSet()" in screen,
    "bulk action exposes state-aware accessibility semantics": "Expand details for all ${visibleLogs.size} visible study log entries" in screen and "Collapse details for all ${visibleLogs.size} visible study log entries" in screen,
    "bulk action has stable test tag": "study-log-toggle-visible-details" in screen,
    "individual detail toggle remains available": "expandedLogIds = if (detailsExpanded) expandedLogIds - log.id else expandedLogIds + log.id" in screen,
    "details visibility follows tracked IDs": "val detailsExpanded = log.id in expandedLogIds" in screen,
    "Compose regression covers expand collapse and individual toggle": "studyLogCanExpandAndCollapseOnlyCurrentlyVisibleDetails" in test,
    "Compose regression checks both visible detail panels": 'study-log-details-expand-one' in test and 'study-log-details-expand-two' in test,
    "verifier is wired into Android CI": "verify_v32_study_log_expand_visible_details.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
