#!/usr/bin/env python3
"""Source-contract checks for the Study Log unread-only filter."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "unread filter is local UI state": 'var unreadOnly by remember { mutableStateOf(false) }' in ui,
    "unread count is derived from persisted read state": 'logs.count { !it.isRead }' in ui,
    "unread filter composes after resolution filtering": ui.index('val resolutionFilteredLogs = when (selectedFilter)') < ui.index('val readFilteredLogs = if (unreadOnly)'),
    "search composes after unread filtering": ui.index('val readFilteredLogs = if (unreadOnly)') < ui.index('val categoryFilteredLogs =') < ui.index('val timeFilteredLogs =') < ui.index('val searchedLogs = if (normalizedSearchQuery.isBlank()) timeFilteredLogs'),
    "unread chip reports count and toggles without mutation": 'label = { Text("Unread ($unreadCount)") }' in ui and 'onClick = { unreadOnly = !unreadOnly }' in ui,
    "empty unread state explains how to restore read entries": '"No unread study logs"' in ui and '"Turn off Unread to include entries you have already read."' in ui,
    "Compose regression covers unread/read visibility": 'studyLogUnreadFilterComposesWithResolutionFilterAndSearch' in tests and '"Question open-read-question").assertDoesNotExist()' in tests,
    "Compose regression covers resolution and search composition": all(x in tests for x in ['"Open (1)").performClick()', 'performTextInput("resolved-unread")', '"No matching study logs"']),
    "existing search and resolution controls remain": 'label = { Text("Search study logs") }' in ui and 'label = { Text("Open ($unresolvedCount)") }' in ui and 'label = { Text("Resolved ($resolvedCount)") }' in ui,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log unread filter: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
