#!/usr/bin/env python3
"""Structural source guard for Study Log search; behavior is exercised by Compose tests.

Do not assert exact chained Compose syntax here. Modifier chains such as
performScrollTo().performClick() are implementation details of the test and may
legitimately evolve while preserving the interaction contract.
"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")

def test_body(source: str, name: str) -> str:
    match = re.search(r"@Test\s+fun\s+" + re.escape(name) + r"\s*\([^)]*\)\s*\{", source)
    if not match:
        return ""
    opening = source.find("{", match.start())
    depth = 0
    in_string = False
    escaped = False
    for i in range(opening, len(source)):
        ch = source[i]
        if in_string:
            if escaped: escaped = False
            elif ch == "\\": escaped = True
            elif ch == '"': in_string = False
            continue
        if ch == '"': in_string = True
        elif ch == '{': depth += 1
        elif ch == '}':
            depth -= 1
            if depth == 0:
                return source[opening + 1:i]
    return ""

clear_test = test_body(tests, "studyLogSearchCanBeClearedToRestoreFilteredEntries")
metadata_test = test_body(tests, "studyLogSearchMatchesQuestionAndMetadataAndCombinesWithResolutionFilter")
checks = {
    "search state is local to the Study Log screen": 'var searchQuery by remember { mutableStateOf("") }' in ui,
    "search control has an accessible label and clear action": 'label = { Text("Search study logs") }' in ui and 'contentDescription = "Clear search"' in ui,
    "search is case-insensitive and whitespace-trimmed": 'val normalizedSearchQuery = searchQuery.trim()' in ui and 'contains(normalizedSearchQuery, ignoreCase = true)' in ui,
    "search covers question identity and prompt": 'log.questionId' in ui and 'log.questionPrompt' in ui,
    "search covers subject, chapter and type": all(x in ui for x in ['log.questionType', 'log.subject', 'log.chapter']),
    "search covers failure category and error message": 'log.failureCategory' in ui and 'log.message' in ui,
    "search is applied after resolution, unread, category and time filters": all(x in ui for x in ['val resolutionFilteredLogs = when (selectedFilter)', 'val readFilteredLogs = if (unreadOnly)', 'val categoryFilteredLogs =', 'val timeFilteredLogs =', 'val searchedLogs = if (normalizedSearchQuery.isBlank()) timeFilteredLogs']),
    "no-match state has a dedicated explanation": '"No matching study logs"' in ui and '"Try a different search or clear it' in ui,
    "clear action resets the search query": 'IconButton(onClick = { searchQuery = "" })' in ui,
    "Compose metadata/filter behavior test exists": bool(metadata_test) and all(x in metadata_test for x in ['performTextInput("kinematics")', 'performTextInput("acceleration")', 'performTextInput("payload")', 'performTextInput("open-question")', 'performTextInput("derivation")']),
    "Compose clear-search test verifies no-match and restored result": bool(clear_test) and 'onNodeWithText("No matching study logs").assertExists()' in clear_test and 'onNodeWithText("Question open-question").assertExists()' in clear_test,
    "Compose clear-search test invokes clear action (scroll modifiers allowed)": bool(re.search(r'onNodeWithContentDescription\("Clear search"\)[^\n]*performClick\(\)', clear_test)),
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log search structural checks: {sum(checks.values())}/{len(checks)}")
sys.exit(0 if all(checks.values()) else 1)
