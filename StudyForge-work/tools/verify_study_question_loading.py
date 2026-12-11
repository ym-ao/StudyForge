#!/usr/bin/env python3
"""Regression gate for atomic, batched and bounded Study payload hydration."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
ui_test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
loader = (ROOT / "app/src/main/java/com/studyforge/app/data/BoundedLoad.kt").read_text(encoding="utf-8")
checks = {
    "preload is bounded to visible and next card": "activeQuestions.drop(start).take(2)" in study,
    "cache invalidation is tied to the hydration effect generation": "hydratedPayloadGeneration != payloadGeneration" in study and "LaunchedEffect(activeQuestions, index, studySection, mode, queueFingerprint, queueRefreshToken, contentRetryToken)" in study,
    "the former sibling cache-clearing effect is gone": "LaunchedEffect(queueFingerprint, queueRefreshToken) {\n        questionContentCache.clear()" not in study,
    "content query is batched for visible and next cards": "loadContentBlocks(missingContentIds)" in study and "dao.getContentBlocksForQuestions(questionIds)" in app,
    "multipart query is batched for visible and next cards": "loadQuestionParts(missingPartIds)" in study,
    "independent content tables load concurrently": "val blocksTask = if (missingContentIds.isNotEmpty()) async" in study and "val partsTask = if (missingPartIds.isNotEmpty()) async" in study and "supervisorScope" in study,
    "multipart payload is committed before supplemental content": study.index("partsTask?.await()") < study.index("blocksTask?.await()"),
    "optional supplemental blocks do not gate ordinary base questions": '.testTag("study-question-ready")' in study and "val questionDetailsLoading" not in study,
    "Multipart cards use a dedicated preparing state while child parts load": "questionPartsLoading" in study and "Loading question parts…" in study and 'testTag("study-question-preparing")' in study,
    "both payload queries have a finite deadline": study.count("timeoutMillis = 3_000L") >= 2,
    "the main study queue also has a finite deadline": "timeoutMillis = 15_000L" in study,
    "parent cancellation is propagated by bounded loader": "catch (cancelled: CancellationException)" in loader and "throw cancelled" in loader,
    "timeouts and exceptions become visible failures": "Result.Failure(timeoutMessage)" in loader and "Result.Failure(error.message" in loader,
    "required empty or malformed payloads become logged failures": "Required derivation steps are missing." in study and "validateImportedImageOcclusion" in study and '"RENDER_ERROR"' in study,
    "required rich-content cards are withheld until their payload is ready": "val requiredPayloadPending = requiredContentLoading || questionPartsLoading" in study and 'testTag("study-question-preparing")' in study and 'testTag("study-question-ready")' in study,
    "required Derivation and Multipart failures remain log-retry workflows": "failedRequiredDerivationIsLoggedAndSkippedWithoutShowingPartialQuestion" in ui_test and "failedMultipartPartsAreLoggedAndSkippedWithoutShowingPartialQuestion" in ui_test and "failedStudyLogRetryShowsErrorAndCanRetrySameQuestionAgain" in ui_test,
    "optional supplemental-content failure has a non-blocking retry affordance": 'testTag("study-question-content-retry")' in study and "Retry additional content" in study and "failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry" in ui_test,
    "3-second required-content timeout has runtime test coverage": 'timeoutMillis = 3_000L' in study and "requiredDerivationTimeoutIsLoggedAsTimeout" in ui_test,
    "Log retry reloads a single selected question": "retryFromStudyLogLoadsOnlyTheRequestedQuestion" in ui_test and "loadStudyQueueCards(listOf(requestedId))" in study,
    "failed Log retry remains visible instead of becoming an empty queue": "queueError = retryResult.message" in study and "This question could not be found in the Library" in study,
    "failed Log retry keeps the requested question ID for another attempt": "LaunchedEffect(retryQuestionId, retryLoadToken)" in study and "retryLoadToken++" in study,
    "retry action reloads only the same requested question": 'Text(if (retryQuestionId != null) "Retry this question" else "Retry")' in study and "loadStudyQueueCards(listOf(requestedId))" in study,
    "retry request is consumed only after successful hydration": study.index("onRetryQuestionConsumed()") > study.index("activeQuestions = listOf(routedQuestion)") and "Keep the requested ID so the user can retry this exact question again." in study,
    "empty-result Log retry has Compose recovery coverage": "failedStudyLogRetryShowsErrorAndCanRetrySameQuestionAgain" in ui_test and "assertEquals(2, attempts.get())" in ui_test,
    "database-exception Log retry has Compose recovery coverage": "failedStudyLogRetryShowsReadErrorAndCanRecoverOnSecondAttempt" in ui_test and "Temporary database read failure" in ui_test,
    "multipart failures leave a recoverable log record": "questionPartsCache[id] = emptyList()" in study and "questionPartsErrors[id] = result.message" in study,
    "queue format names are normalized before rendering": "question.copy(type = format.type)" in study,
    "exam payload reads are bounded and concurrent": "Exam question data took too long to load" in study and "partsTask.await() to contentTask.await()" in study,
    "numerical catalogue load is bounded": "Loading numerical templates took too long" in (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text(encoding="utf-8"),
}
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
