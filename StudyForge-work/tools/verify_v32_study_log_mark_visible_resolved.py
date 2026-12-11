#!/usr/bin/env python3
"""Source-contract checks for filtered Study Log mark-visible-resolved action."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
screen = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (root / ".github/workflows/android-apk.yml").read_text()
checks = {
    "visible unresolved count is derived from filtered visible entries": "val visibleUnresolvedCount = visibleLogs.count { !it.isResolved }" in screen,
    "bulk action is only offered for a narrowed visible set": "visibleUnresolvedCount > 0 && visibleLogs.size < logs.size" in screen,
    "action marks only unresolved visible entries resolved": "visibleLogs.filterNot { it.isResolved }.forEach { onMarkResolved(it.id) }" in screen,
    "button label exposes affected count": 'Text("Mark visible resolved ($visibleUnresolvedCount)")' in screen,
    "accessibility description exposes affected count": 'contentDescription = "Mark ${visibleUnresolvedCount} visible unresolved study log entries as resolved"' in screen,
    "stable test tag is present": 'testTag("study-log-mark-visible-resolved")' in screen,
    "bulk-action row remains horizontally scrollable on narrow screens": "Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())" in screen,
    "Compose regression covers search-filtered subset": "studyLogMarkVisibleResolvedRespectsSearchAndPreservesHiddenEntries" in tests,
    "Compose regression checks only matching unresolved ID": 'assertEquals(listOf("matching-open"), markedResolved)' in tests,
    "Compose regression protects already-resolved and hidden entries": 'markedResolved.contains("matching-resolved")' in tests and 'markedResolved.contains("hidden-open")' in tests,
    "verifier is wired into Android CI": "verify_v32_study_log_mark_visible_resolved.py" in workflow,
}
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
