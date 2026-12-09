#!/usr/bin/env python3
"""Source-contract checks for Study Log text search and filter composition."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "search state is local to the Study Log screen": 'var searchQuery by remember { mutableStateOf("") }' in ui,
    "search control has a clear accessible label": 'label = { Text("Search study logs") }' in ui and 'contentDescription = "Clear search"' in ui,
    "search is case-insensitive and whitespace-trimmed": 'val normalizedSearchQuery = searchQuery.trim()' in ui and 'contains(normalizedSearchQuery, ignoreCase = true)' in ui,
    "search covers question identity and prompt": 'log.questionId' in ui and 'log.questionPrompt' in ui,
    "search covers subject, chapter and type": all(x in ui for x in ['log.questionType', 'log.subject', 'log.chapter']),
    "search covers failure category and error message": 'log.failureCategory' in ui and 'log.message' in ui,
    "search is applied after the selected resolution filter": ui.index('val resolutionFilteredLogs = when (selectedFilter)') < ui.index('val readFilteredLogs = if (unreadOnly)') < ui.index('val categoryFilteredLogs =') < ui.index('val timeFilteredLogs =') < ui.index('val searchedLogs = if (normalizedSearchQuery.isBlank()) timeFilteredLogs'),
    "no-match state has a dedicated explanation": '"No matching study logs"' in ui and '"Try a different search or clear it' in ui,
    "clear action resets the search query": 'IconButton(onClick = { searchQuery = "" })' in ui,
    "Compose test covers chapter, prompt, message, ID and type search": all(x in tests for x in ['performTextInput("kinematics")', 'performTextInput("acceleration")', 'performTextInput("payload")', 'performTextInput("open-question")', 'performTextInput("derivation")']),
    "Compose test covers metadata search and filter composition": 'studyLogSearchMatchesQuestionAndMetadataAndCombinesWithResolutionFilter' in tests,
    "Compose test covers clearing search": 'studyLogSearchCanBeClearedToRestoreFilteredEntries' in tests,
    "Compose tests assert no-match state and restored entries": all(x in tests for x in ['"No matching study logs"', 'onNodeWithContentDescription("Clear search").performClick()', '"Question open-question").assertExists()']),
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log search: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
