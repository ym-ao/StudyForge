#!/usr/bin/env python3
"""Protect the optional-content retry UI test's staged diagnostics and outcomes."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
production = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
stages = (
    "first loader attempt started",
    "first loader failure was recorded",
    "retry affordance became visible",
    "second loader attempt started",
    "retried content became visible",
)
checks = {
    "base flashcard answer is exercised while optional content is pending": 'onNodeWithText("Show answer").performClick()' in test and 'onNodeWithText("Mass multiplied by velocity.").assertExists()' in test,
    "first loader attempt and controlled failure remain synchronized": "firstAttemptStarted.complete(Unit)" in test and "releaseFirstAttemptFailure.await()" in test and "releaseFirstAttemptFailure.complete(Unit)" in test,
    "every asynchronous boundary has a named diagnostic stage": all(f'waitForRetryStage("{stage}")' in test for stage in stages),
    "timeout failure includes attempts, loader/failure state and semantics": all(term in test for term in ("attempts=${attempts.get()}", "loaderStarted=${firstAttemptStarted.isCompleted}", "semantics=$snapshot", "onAllNodes(isRoot(), useUnmergedTree = true)")),
    "the first failure is logged as LOAD_ERROR": 'assertEquals("LOAD_ERROR", requireNotNull(failure.get()).failureCategory)' in test and 'failureCategory = if (result.message.contains("3-second")) "TIMEOUT" else "LOAD_ERROR"' in production,
    "retry action invalidates cache and triggers a fresh optional-content load": 'questionContentCache.remove(q.id)' in production and 'questionContentErrors.remove(q.id)' in production and 'contentRetryToken++' in production,
    "successful retry displays content and removes the retry affordance": 'Additional definition details loaded after retry.' in test and 'onNodeWithTag("study-question-content-retry").assertDoesNotExist()' in test,
    "exactly one retry follows the first failed attempt": 'assertEquals("Exactly one retry should follow the initial failed attempt.", 2, attempts.get())' in test,
}
for label, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"RESULT: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
