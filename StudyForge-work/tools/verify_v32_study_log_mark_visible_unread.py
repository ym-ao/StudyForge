#!/usr/bin/env python3
"""Source-contract checks for filtered Study Log mark-visible-unread action."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
screen = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (root / ".github/workflows/android-apk.yml").read_text()
checks = {
    "visible read count is derived from filtered visible entries": "val visibleReadCount = visibleLogs.count { it.isRead }" in screen,
    "bulk action is only offered for a narrowed visible set": "visibleReadCount > 0 && visibleLogs.size < logs.size" in screen,
    "action marks only read visible entries unread": "visibleLogs.filter { it.isRead }.forEach { onMarkUnread(it.id) }" in screen,
    "button label exposes affected count": 'Text("Mark visible unread ($visibleReadCount)")' in screen,
    "accessibility description exposes affected count": 'contentDescription = "Mark ${visibleReadCount} visible read study log entries as unread"' in screen,
    "stable test tag is present": 'testTag("study-log-mark-visible-unread")' in screen,
    "Compose regression covers search and resolution filter composition": "studyLogMarkVisibleUnreadRespectsSearchAndResolutionFilters" in tests,
    "Compose regression checks only matching read ID": 'assertEquals(listOf("matching-read"), markedUnread)' in tests,
    "Compose regression protects already-unread and hidden entries": 'markedUnread.contains("matching-unread")' in tests and 'markedUnread.contains("hidden-read")' in tests,
    "verifier is wired into Android CI": "verify_v32_study_log_mark_visible_unread.py" in workflow,
}
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
