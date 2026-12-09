#!/usr/bin/env python3
"""Source-contract checks for filtered Study Log mark-visible-read action."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
screen = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (root / ".github/workflows/android-apk.yml").read_text()
checks = {
    "visible unread count is derived from filtered visible entries": "val visibleUnreadCount = visibleLogs.count { !it.isRead }" in screen,
    "bulk action is only offered for a narrowed visible set": "visibleUnreadCount > 0 && visibleLogs.size < logs.size" in screen,
    "action marks only unread visible entries": "visibleLogs.filterNot { it.isRead }.forEach { onMarkRead(it.id) }" in screen,
    "button label exposes affected count": 'Text("Mark visible read ($visibleUnreadCount)")' in screen,
    "accessibility description exposes affected count": 'contentDescription = "Mark ${visibleUnreadCount} visible unread study log entries as read"' in screen,
    "stable test tag is present": 'testTag("study-log-mark-visible-read")' in screen,
    "Compose regression covers search and resolution filter composition": "studyLogMarkVisibleReadRespectsSearchAndResolutionFilters" in tests,
    "Compose regression checks only matching unread ID": 'assertEquals(listOf("matching-unread"), markedRead)' in tests,
    "Compose regression protects already-read and hidden entries": 'markedRead.contains("matching-read")' in tests and 'markedRead.contains("hidden-unread")' in tests,
    "verifier is wired into Android CI": "verify_v32_study_log_mark_visible_read.py" in workflow,
}
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
