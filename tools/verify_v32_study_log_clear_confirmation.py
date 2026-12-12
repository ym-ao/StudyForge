#!/usr/bin/env python3
"""Source-contract checks for safe Study Log resolved-entry cleanup."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
db = (root / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
app = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
ui_tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "resolved count is derived from currently observed log entries": "val resolvedCount = logs.count { it.isResolved }" in ui,
    "cleanup action is hidden when there are no resolved entries": 'if (resolvedCount > 0)' in ui and 'Text("Clear resolved")' in ui,
    "cleanup requires an explicit confirmation dialog": 'AlertDialog(' in ui and 'Text("Clear resolved study logs?")' in ui,
    "confirmation states the deletion scope and preserves unresolved entries": 'permanently deletes $resolvedCount resolved failure' in ui and 'Unresolved entries will be kept.' in ui,
    "cancel dismisses without invoking cleanup": 'Text("Cancel")' in ui and 'onDismissRequest = { showClearResolvedConfirmation = false }' in ui,
    "destructive callback is invoked only by confirmation": "confirmButton = {" in ui and ui.index("confirmButton = {") < ui.index("onClearResolved()") < ui.index("dismissButton = {"),
    "database deletion remains restricted to resolved rows": 'DELETE FROM study_failure_logs WHERE isResolved = 1' in db,
    "screen callback still delegates to the resolved-only DAO operation": 'onClearResolved = { dao.deleteResolvedStudyFailureLogs() }' in app and 'scope.launch { onClearResolved(); refreshToken++ }' in (root / 'app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt').read_text(),
    "Compose dialog actions are clicked directly without invalid scroll-to requests": 'onNodeWithText("Cancel").performClick()' in ui_tests and 'onNodeWithText("Delete resolved").performClick()' in ui_tests and 'onNodeWithText("Cancel").performScrollTo()' not in ui_tests and 'onNodeWithText("Delete resolved").performScrollTo()' not in ui_tests,
    "Compose cancellation regression is present": "studyLogClearResolvedCancelKeepsCleanupCallbackUntouched" in ui_tests,
    "cancel regression verifies cleanup callback is never called": "assertEquals(0, cleanupCalls.get())" in ui_tests,
    "Compose confirmation regression is present": "studyLogClearResolvedConfirmationInvokesCleanupOnceAndRetainsUnresolvedEntry" in ui_tests,
    "confirmation regression verifies cleanup is called exactly once": "assertEquals(1, cleanupCalls.get())" in ui_tests,
    "Compose tests cover singular and plural resolved-entry counts": "1 resolved failure entry" in ui_tests and "2 resolved failure entries" in ui_tests,
    "dialog title assertions tolerate merged AlertDialog semantics": ui_tests.count('onNodeWithText("Clear resolved study logs?", substring = true)') >= 3 and 'onAllNodesWithText("Clear resolved study logs?", substring = true)' in ui_tests,
    "Compose tests verify unresolved entries remain visible": ui_tests.count('onNodeWithTag("study-log-open-question").assertExists()') >= 2,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log clear confirmation: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
