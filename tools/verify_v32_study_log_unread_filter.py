#!/usr/bin/env python3
"""Structural source guard for the Study Log unread-only filter.

Compose behavior belongs to the Android instrumentation test. This guard only
checks that the intended test exercises the filter/search composition; it must
not depend on optional semantics modifiers such as performScrollTo().
"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")


def test_body(source: str, name: str) -> str:
    """Return one @Test function body, respecting nested braces and strings."""
    match = re.search(r"@Test\s+fun\s+" + re.escape(name) + r"\s*\([^)]*\)\s*\{", source)
    if not match:
        return ""
    opening = source.find("{", match.start())
    depth = 0
    in_string = False
    escaped = False
    for index in range(opening, len(source)):
        char = source[index]
        if in_string:
            if escaped:
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == '"':
                in_string = False
            continue
        if char == '"':
            in_string = True
        elif char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return source[opening + 1:index]
    return ""


def node_text_is_clicked(body: str, text: str) -> bool:
    """Accept any same-line Compose modifier chain before performClick()."""
    escaped_text = re.escape(text)
    pattern = (
        r'onNodeWithText\("' + escaped_text + r'"\)'
        r'[^\n]*?\.performClick\(\)'
    )
    return bool(re.search(pattern, body))


composition_test = test_body(tests, "studyLogUnreadFilterComposesWithResolutionFilterAndSearch")
checks = {
    "unread filter is local UI state": 'var unreadOnly by remember { mutableStateOf(false) }' in ui,
    "unread count is derived from persisted read state": 'logs.count { !it.isRead }' in ui,
    "unread filter composes after resolution filtering": ui.index('val resolutionFilteredLogs = when (selectedFilter)') < ui.index('val readFilteredLogs = if (unreadOnly)'),
    "search composes after unread filtering": ui.index('val readFilteredLogs = if (unreadOnly)') < ui.index('val categoryFilteredLogs =') < ui.index('val timeFilteredLogs =') < ui.index('val searchedLogs = if (normalizedSearchQuery.isBlank()) timeFilteredLogs'),
    "unread chip reports count and toggles without mutation": 'label = { Text("Unread ($unreadCount)") }' in ui and 'onClick = { unreadOnly = !unreadOnly }' in ui,
    "resolution chip count remains global while unread-only filtering narrows visible rows": 'val unresolvedCount = logs.size - resolvedCount' in ui and 'label = { Text("Open ($unresolvedCount)") }' in ui and 'onNodeWithText("Open (2)")' in composition_test,
    "empty unread state explains how to restore read entries": '"No unread study logs"' in ui and '"Turn off Unread to include entries you have already read."' in ui,
    "Compose regression covers unread/read visibility": bool(composition_test) and 'onNodeWithTag("study-log-open-read-question").assertDoesNotExist()' in composition_test,
    "Compose regression exercises Open filter and search composition": bool(composition_test) and node_text_is_clicked(composition_test, "Open (2)") and 'performTextInput("resolved-unread")' in composition_test and 'onNodeWithText("No matching study logs").assertExists()' in composition_test,
    "existing search and resolution controls remain": 'label = { Text("Search study logs") }' in ui and 'label = { Text("Open ($unresolvedCount)") }' in ui and 'label = { Text("Resolved ($resolvedCount)") }' in ui,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log unread filter: {sum(checks.values())}/{len(checks)} checks passed")
sys.exit(0 if all(checks.values()) else 1)
