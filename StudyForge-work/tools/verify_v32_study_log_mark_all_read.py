#!/usr/bin/env python3
"""Source-contract checks for the Study Log mark-all-read action."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "bulk action is visible only when unread entries exist": 'if (unreadCount > 0)' in ui and 'Text("Mark all read")' in ui,
    "bulk action selects only unread records": 'logs.filterNot { it.isRead }.forEach { onMarkRead(it.id) }' in ui,
    "bulk action uses existing per-record persistence callback": 'onMarkRead(it.id)' in ui,
    "bulk action does not alter resolution or retry callbacks": 'onMarkResolved' not in ui[ui.index('onClick = { logs.filterNot'):ui.index(') { Text("Mark all read") }')],
    "bulk action has a count-aware accessible description": 'Mark all $unreadCount unread study log entries as read' in ui,
    "regression includes an already-read record": 'sampleStudyFailureLog("already-read"' in tests,
    "regression includes unread open and resolved records": 'sampleStudyFailureLog("unread-one"' in tests and 'sampleStudyFailureLog("unread-two"' in tests,
    "Compose regression asserts only unread IDs are marked": 'studyLogMarkAllReadOnlyMarksUnreadEntries' in tests and 'assertEquals(listOf("unread-one", "unread-two"), markedRead)' in tests,
    "existing filter and search controls remain": all(x in ui for x in ['Unread ($unreadCount)', 'Search study logs', 'Open ($unresolvedCount)', 'Resolved ($resolvedCount)']),
    "existing sorting remains downstream of search": 'val visibleLogs = if (oldestFirst)' in ui and ui.index('val searchedLogs =') < ui.index('val visibleLogs = if (oldestFirst)'),
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log mark-all-read: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
