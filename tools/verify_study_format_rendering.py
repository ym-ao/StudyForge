#!/usr/bin/env python3
"""Ensure every registered format has a runtime Compose render regression test."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
registry = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt").read_text(encoding="utf-8")
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
study_app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
ui_test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")
bounded_load = (ROOT / "app/src/main/java/com/studyforge/app/data/BoundedLoad.kt").read_text(encoding="utf-8")
content = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyContent.kt").read_text(encoding="utf-8")
checks = {
    "Flashcard review UI tested": "flashcardRendersAnswerRevealInsteadOfLoadingForever" in ui_test,
    "Flashcard learner can reveal the answer": all(token in ui_test for token in ["flashcardPracticeRevealsTheAnswer", "Show answer", "Distance divided by time."]),
    "MCQ review UI tested": "mcqRendersSingleChoiceControls" in ui_test,
    "MCQ learner can submit an incorrect choice and see the correct answer": all(token in ui_test for token in ["mcqPracticeChecksAnIncorrectChoiceAndRevealsTheCorrectAnswer", "Option A, 3", "Not quite — review the correct answer.", "Answer: 4"]),
    "True/False review UI tested": "trueFalseRendersSingleChoiceControls" in ui_test,
    "True/False learner can submit an incorrect choice and see the correct answer": all(token in ui_test for token in ["trueFalsePracticeSubmitsAnIncorrectChoiceAndRevealsTheCorrectAnswer", "Option B, False", "Not quite — review the correct answer.", "Answer: True"]),
    "Multi-select review UI tested": "multiSelectRendersMultiAnswerControls" in ui_test,
    "Multi-select learner can submit the complete correct set": all(token in ui_test for token in ["multiSelectPracticeChecksTheCompleteSelectedSet", "Option A, 2", "Option B, 3", "All correct options selected", "Correct answers: 2; 3"]),
    "Cloze review UI tested": "clozeRendersMaskedDeletion" in ui_test,
    "Cloze learner can reveal the deleted answer": all(token in ui_test for token in ["clozePracticeRevealsTheDeletedAnswer", "Show answer", "ClozeRules.mask(prompt)", "newton"]),
    "Matching review UI tested": "matchingRendersPairSelectors" in ui_test,
    "Matching learner can submit an incorrect pair mapping": all(token in ui_test for token in ["matchingPracticeSubmitsSelectedPairsAndReportsIncorrectMapping", "Match Mass with second (s)", "Match Time with kilogram (kg)", "Some matches are incorrect."]),
    "legacy mixed-case/whitespace Matching type renders in Study": "studyLogRetryCanonicalizesLegacyMatchingTypeCasingAndWhitespace" in ui_test and 'type = "  mAtChInG  "' in ui_test and 'includeInInitialQueue = false' in ui_test,
    "Ordering review UI tested": "orderingRendersMoveControls" in ui_test,
    "Ordering learner can reorder items and submit the correct sequence": all(token in ui_test for token in ["orderingPracticeMovesItemsAndSubmitsTheCorrectSequence", "Move First up from position 3", "Move First up from position 2", "Correct order"]),
    "Multipart review UI tested": "multipartLoadsAndRendersSubquestions" in ui_test,
    "Multipart learner can reveal all part answers and explanations": all(token in ui_test for token in ["multipartPracticeRevealsEveryPartAnswerAndExplanation", "Reveal all part answers", "15 m/s", "Divide distance by time.", "The SI unit is metre per second."]),
    "empty Multipart payload is logged and skipped": "emptyMultipartPartsAreLoggedAsInvalidAndSkipped" in ui_test and "Required Multipart parts are missing" in study,
    "Derivation review UI tested": "derivationRendersInteractiveSteps" in ui_test,
    "Numerical Practice UI tested": "numericalPracticeRendersVerifiedTemplateAndGeneratedValues" in ui_test,
    "Image Occlusion review UI tested": "imageOcclusionRendersDiagramAndRegionAnswerFields" in ui_test,
    "Image Occlusion learner can submit labels and inspect per-region feedback": all(token in ui_test for token in ["imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback", "Answer for diagram region 1, R1", "image-occlusion-check-labels", "1 of 2 diagram labels correct", "Correct label: Nucleus"]),
    "Numerical Practice learner receives grading feedback and correct answer after submission": all(token in ui_test for token in ["numericalPracticeFiltersByChapterAndRegeneratesValuesAfterAnswer", "Not quite. Review the correct answer and working below.", "Correct answer:"]),
    "Exam history preserves Image Occlusion region labels and Multipart part outcomes": all(token in ui_test for token in ["examHistoryRendersSavedImageOcclusionAndMultipartPartOutcomes", "Correct label: Nucleus", "Your label: Wrong label", "Part A: Calculate speed", "Your answer: km/h • Expected: m/s"]),
    "all registry types are covered in UI tests": all(f'Definition("{name}"' in registry and token in ui_test for name, token in [
        ("Flashcard", "flashcardRenders"), ("MCQ", "mcqRenders"), ("True/False", "trueFalseRenders"),
        ("Multi-select", "multiSelectRenders"), ("Cloze", "clozeRenders"), ("Matching", "matchingRenders"),
        ("Ordering", "orderingRenders"), ("Multipart", "multipartLoads"), ("Derivation", "derivationRenders"),
        ("Numerical", "numericalPracticeRenders"), ("Image Occlusion", "imageOcclusionRenders")]),
    "base renderer becomes ready independently of optional supplemental payloads": 'testTag("study-question-ready")' in study and "val requiredPayloadPending" in study,
    "loading regression cases cover optional content and required Multipart wait state": "slowOptionalContentDoesNotBlockBaseQuestionRenderer" in ui_test and "multipartQuestionWaitsForRequiredPartsBeforeRendering" in ui_test,
    "optional payload failure keeps a standard card answerable and retryable": "failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry" in ui_test and 'testTag("study-question-content-retry")' in study,
    "required Derivation failure is logged and skipped": "failedRequiredDerivationIsLoggedAndSkippedWithoutShowingPartialQuestion" in ui_test and '"LOAD_ERROR"' in ui_test and "activeQuestions.filterNot { it.id == q.id }" in study,
    "required payloads are gated behind a preparing state": 'testTag("study-question-preparing")' in study and "Loading required question content…" in study,
    "Derivation timeout is logged with the timeout category": "requiredDerivationTimeoutIsLoggedAsTimeout" in ui_test and '"TIMEOUT"' in ui_test and "3-second loading limit" in study,
    "bounded timeout timer is isolated from the Compose caller dispatcher": "withContext(Dispatchers.IO)" in bounded_load and "withTimeoutOrNull(timeoutMillis) { block() }" in bounded_load,
    "timeout regression uses a real delay and monotonic elapsed-duration measurement": "contentLoader = { delay(5_000L); emptyList() }" in ui_test and "android.os.SystemClock.elapsedRealtime()" in study and "System.currentTimeMillis() - contentLoadStartedAt" not in study and "System.currentTimeMillis() - partsLoadStartedAt" not in study,
    "invalid Derivation payload is logged and skipped": "missingRequiredDerivationPayloadIsLoggedAsInvalidAndSkipped" in ui_test and '"RENDER_ERROR"' in study,
    "retry from Study Log reloads the selected question": "retryFromStudyLogLoadsOnlyTheRequestedQuestion" in ui_test and "loadStudyQueueCards(listOf(requestedId))" in study,
    "automatic skip does not show a partial Derivation or Multipart prompt": 'onNodeWithText(question.prompt).assertDoesNotExist()' in ui_test and '"study-question-preparing"' in study,
    "Log workflow tests retain structured failure metadata": "AtomicReference<StudyFailureLogEntity?>" in ui_test and "questionId" in ui_test,
    "CI preserves connected Android test XML and HTML reports on failure": "Upload Android connected-test reports" in (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8") and "if: always()" in (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8") and "app/build/reports/androidTests/connected/debug/**" in (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8"),
    "Multipart child content is prioritized over stalled optional blocks": "multipartPartsRenderBeforeSlowOptionalContentFinishes" in ui_test and "expectedTextTimeoutMillis = 2_000L" in ui_test,
    "all registered formats have real Compose render assertions": all(token in ui_test for token in ["Show answer", "Check answer", "Select all correct answers", "Match each item with its corresponding pair", "Arrange the items in the correct order", "Derivation practice", "Numerical Practice", "Image Occlusion"]),
    "legacy type casing is canonicalized at normal queue boundary": "question.copy(type = format.type)" in study,
    "Study rendering and grading route through canonical registered types": "private fun canonicalQuestionType(question: QuestionEntity)" in study and "QuestionFormatRegistry.canonicalType(question.type)" in study and "canonicalQuestionType(q)" in study and "q.type ==" not in study and "q.type in setOf" not in study,
    "Study Log retry applies the same runtime-only canonicalization": "val routedQuestion = question.copy(type = canonicalQuestionType(question))" in study and "activeQuestions = listOf(routedQuestion)" in study,
    "Exam payload loading and format eligibility use canonical types": 'questions.filter { canonicalQuestionType(it) in setOf("Numerical", "Image Occlusion") }' in study and "when (question?.let(::canonicalQuestionType))" in study and 'canonicalQuestionType(q) in setOf("Matching", "Ordering")' in study,
    "large image decoding is off the Compose main thread": "produceState<Pair<Boolean, androidx.compose.ui.graphics.ImageBitmap?>>(false to null, base64)" in content and "withContext(Dispatchers.Default)" in content,
    "Image Occlusion UI test waits for decoded diagram bitmap": "onAllNodesWithContentDescription(\"Sample labelled diagram\")" in ui_test,
    "Compose JUnit4 and direct UI-test APIs are installed": 'androidTestImplementation("androidx.compose.ui:ui-test-junit4")' in (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8") and 'androidTestImplementation("androidx.compose.ui:ui-test")' in (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8"),
    "Compose test helpers use rule and collection members without invalid imports": "import androidx.compose.ui.test.waitUntil" not in ui_test and "import androidx.compose.ui.test.fetchSemanticsNodes" not in ui_test,
}
checks["Practice mode selection uses a stable tagged menu item"] = 'study-mode-option-$item' in study and 'study-mode-option-Practice' in ui_test
checks["Study options trigger and popup expose stable Compose test tags"] = all(token in study for token in ['testTag("study-options-overflow-trigger")', 'testTag("study-options-overflow-menu")']) and all(token in ui_test for token in ['onNodeWithTag("study-options-overflow-trigger", useUnmergedTree = true)', 'onAllNodesWithTag("study-options-overflow-menu"'])
checks["Study options popup queries preserve unmerged popup semantics"] = all(token in ui_test for token in ['onAllNodesWithTag("study-options-overflow-menu", useUnmergedTree = true)', 'onAllNodesWithTag("study-mode-option-Practice", useUnmergedTree = true)', 'onNodeWithTag("study-mode-option-Practice", useUnmergedTree = true)'])
checks["Image Occlusion Practice asserts the unmerged clickable trigger and separates popup from item readiness"] = all(token in ui_test for token in ['onNodeWithTag("study-options-overflow-trigger", useUnmergedTree = true)', "studyOptionsTrigger.assertHasClickAction()", "studyOptionsTrigger.performTouchInput { click() }", "waitForImageOcclusionStage(\"study-options popup container\")", "waitForImageOcclusionStage(\"tagged Practice menu item in study-options popup\")", "waitForImageOcclusionStage(\"Practice-mode explanatory notice\")", "Timed out waiting for Image Occlusion stage", "collectStageSemantics", "onAllNodes(isRoot(), useUnmergedTree = true)", "DropdownMenu is hosted in a separate popup semantics root"])
checks["production app hosts StudyScreen in a full-size parent Column"] = 'Column(Modifier.fillMaxSize()) {' in study_app and '3 -> StudyScreen(' in study_app
checks["both direct StudyScreen Compose test mounts mirror the production parent Column"] = ui_test.count("Column(Modifier.fillMaxSize()) {") >= 2 and ui_test.count("StudyScreen(") >= 2 and "Match the production host in StudyForgeApp" in ui_test
checks["Image Occlusion pointer test preserves its real tap and Expanded-state assertion"] = "studyOptionsTrigger.performTouchInput { click() }" in ui_test and 'waitForImageOcclusionStage("study-options trigger expanded state")' in ui_test and 'waitForImageOcclusionStage("study-options popup container")' in ui_test
checks["Image Occlusion Practice submit button is scrolled into view and receives a real pointer tap"] = all(token in ui_test for token in ["checkLabelsButton.assertHasClickAction()", "checkLabelsButton.assertIsEnabled()", "checkLabelsButton.performScrollTo()", "checkLabelsButton.performTouchInput { click() }", "waitForImageOcclusionStage", "image-occlusion-feedback-count"])
checks["Image Occlusion Practice independently verifies trigger state before Popup visibility"] = 'stateDescription = if (studyOverflowExpanded) "Expanded" else "Collapsed"' in study and 'waitForImageOcclusionStage("study-options trigger expanded state")' in ui_test and 'SemanticsProperties.StateDescription] == "Expanded"' in ui_test
checks["Compose onAllNodes is called through the test rule and is not imported as a top-level symbol"] = "import androidx.compose.ui.test.onAllNodes\n" not in ui_test and "composeRule.onAllNodes(isRoot(), useUnmergedTree = true)" in ui_test

for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)


# Compose SemanticsNodeInteraction assertion helpers are member calls; importing
# them as top-level symbols breaks Android-test Kotlin compilation.
ui_test_source = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")
assert "import androidx.compose.ui.test.assertExists" not in ui_test_source
assert "import androidx.compose.ui.test.assertDoesNotExist" not in ui_test_source
assert ".assertExists()" in ui_test_source and ".assertDoesNotExist()" in ui_test_source
assert 'onAllNodesWithText("Rearrange Newton\'s second law").assertDoesNotExist()' not in ui_test_source


# Optional rich-content failure is non-blocking for standard question formats and can be retried.
study_source = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
assert 'canonicalQuestionType(q) in setOf("Derivation", "Image Occlusion", "Numerical")' in study_source
assert "failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry" in ui_test_source
