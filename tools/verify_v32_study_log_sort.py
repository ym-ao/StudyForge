#!/usr/bin/env python3
"""Source-contract checks for deterministic Study Log ordering."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "newest-first is the default sort mode": 'var oldestFirst by remember { mutableStateOf(false) }' in ui and 'if (oldestFirst)' in ui,
    "newest-first ordering uses descending occurrence time": 'compareByDescending<StudyFailureLogEntity> { it.occurredAt }' in ui,
    "oldest-first ordering uses ascending occurrence time": 'compareBy<StudyFailureLogEntity> { it.occurredAt }' in ui,
    "equal timestamps have deterministic ID tie-breaking": ui.count('.thenBy { it.id }') == 4,
    "sort is applied after search and filters": ui.index('val searchedLogs =') < ui.index('val visibleLogs = if (oldestFirst)'),
    "sort toggle is presentation-only local state": 'onClick = { oldestFirst = !oldestFirst }' in ui,
    "sort control communicates active direction": 'Text(if (oldestFirst) "Oldest first" else "Newest first")' in ui,
    "cards expose stable test identity and traversal order": 'testTag("study-log-${log.questionId}")' in ui and "traversalIndex = index.toFloat()" in ui,
    "Compose regression checks both sort directions": 'studyLogSortsNewestFirstByDefaultAndCanShowOldestFirst' in tests and 'assertTrue(newestIndex < oldestIndexBeforeToggle)' in tests and 'assertTrue(oldestIndex < newestIndexAfterToggle)' in tests,
    "existing unread/search/resolution controls remain": all(x in ui for x in ['Unread ($unreadCount)', 'Search study logs', 'Open ($unresolvedCount)', 'Resolved ($resolvedCount)']),
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log sort: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
