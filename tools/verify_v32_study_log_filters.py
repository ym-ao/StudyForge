#!/usr/bin/env python3
"""Source-contract checks for Study Log resolution filters."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "filter defaults to all entries": 'mutableStateOf("all")' in ui and 'else -> logs' in ui,
    "open filter excludes resolved entries": '"open" -> logs.filterNot { it.isResolved }' in ui,
    "resolved filter includes only resolved entries": '"resolved" -> logs.filter { it.isResolved }' in ui,
    "all filter displays the total count": 'label = { Text("All (${logs.size})") }' in ui,
    "open filter displays unresolved count": 'label = { Text("Open ($unresolvedCount)") }' in ui,
    "resolved filter displays resolved count": 'label = { Text("Resolved ($resolvedCount)") }' in ui,
    "filter controls wrap responsively on narrow screens": ui.count("FlowRow(") >= 3 and "horizontalScroll(rememberScrollState())" not in ui,
    "empty selected filter has a distinct explanation": '"No unresolved failures"' in ui and '"No resolved failures"' in ui,
    "list is rendered from filtered entries": 'visibleLogs.forEachIndexed { index, log ->' in ui and 'verticalScroll(rememberScrollState())' in ui,
    "filter interaction regression test exists": 'studyLogFiltersShowOnlyTheSelectedResolutionState' in tests,
    "filter test checks each state and restores all entries": all(x in tests for x in ['"Open (1)"', '"Resolved (2)"', '"All (3)"']),
    "empty-filter regression test exists": 'studyLogShowsHelpfulEmptyStateForSelectedFilter' in tests,
    "filter test checks empty state copy": '"No unresolved failures"' in tests and '"Choose another filter to view the other study log entries."' in tests,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log filters: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
