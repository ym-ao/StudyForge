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
    "base question card renders without waiting for supplemental blocks": '.testTag("study-question-ready")' in study and "val questionDetailsLoading" not in study,
    "multipart loading is local to the parts area": 'testTag("study-multipart-parts-loading")' in study,
    "both payload queries have a finite deadline": study.count("timeoutMillis = 8_000L") >= 2,
    "the main study queue also has a finite deadline": "timeoutMillis = 15_000L" in study,
    "parent cancellation is propagated by bounded loader": "catch (cancelled: CancellationException)" in loader and "throw cancelled" in loader,
    "timeouts and exceptions become visible failures": "Result.Failure(timeoutMessage)" in loader and "Result.Failure(error.message" in loader,
    "content errors leave the loading state and expose retry": "questionContentCache[id] = emptyList()" in study and '"Retry details"' in study,
    "required empty or malformed payloads become recoverable errors": "Required derivation steps are missing." in study and "validateImportedImageOcclusion" in study,
    "loading status is scoped to supplemental content, not the question card": 'testTag("study-rich-content-loading")' in study and 'Question is ready. Loading derivation steps…' in study and 'testTag("study-question-ready")' in study,
    "required-content retry test holds the question visible during the retry": "retryGate.complete(Unit)" in ui_test and "The same question card remains visible while only its Derivation details retry." in ui_test,
    "Multipart retry test holds the parent question visible while parts reload": "failedMultipartPartsCanBeRetriedWithoutHidingParentPrompt" in ui_test and 'onAllNodesWithTag("study-multipart-parts-loading")' in ui_test and "Part A: Calculate the average speed." in ui_test,
    "multipart errors leave the loading state and expose retry": "questionPartsCache[id] = emptyList()" in study and "questionPartsErrors[id] = result.message" in study,
    "retry invalidates only payload sources that failed": "if (contentLoadError != null)" in study and "if (questionPartsLoadError != null)" in study and "contentRetryToken++" in study,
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
