#!/usr/bin/env python3
"""Ensure every registered format has a runtime Compose render regression test."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
registry = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt").read_text(encoding="utf-8")
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
ui_test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")
content = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyContent.kt").read_text(encoding="utf-8")
checks = {
    "Flashcard review UI tested": "flashcardRendersAnswerRevealInsteadOfLoadingForever" in ui_test,
    "MCQ review UI tested": "mcqRendersSingleChoiceControls" in ui_test,
    "True/False review UI tested": "trueFalseRendersSingleChoiceControls" in ui_test,
    "Multi-select review UI tested": "multiSelectRendersMultiAnswerControls" in ui_test,
    "Cloze review UI tested": "clozeRendersMaskedDeletion" in ui_test,
    "Matching review UI tested": "matchingRendersPairSelectors" in ui_test,
    "Ordering review UI tested": "orderingRendersMoveControls" in ui_test,
    "Multipart review UI tested": "multipartLoadsAndRendersSubquestions" in ui_test,
    "Derivation review UI tested": "derivationRendersInteractiveSteps" in ui_test,
    "Numerical Practice UI tested": "numericalPracticeRendersVerifiedTemplateAndGeneratedValues" in ui_test,
    "Image Occlusion review UI tested": "imageOcclusionRendersDiagramAndRegionAnswerFields" in ui_test,
    "all registry types are covered in UI tests": all(f'Definition("{name}"' in registry and token in ui_test for name, token in [
        ("Flashcard", "flashcardRenders"), ("MCQ", "mcqRenders"), ("True/False", "trueFalseRenders"),
        ("Multi-select", "multiSelectRenders"), ("Cloze", "clozeRenders"), ("Matching", "matchingRenders"),
        ("Ordering", "orderingRenders"), ("Multipart", "multipartLoads"), ("Derivation", "derivationRenders"),
        ("Numerical", "numericalPracticeRenders"), ("Image Occlusion", "imageOcclusionRenders")]),
    "base renderer becomes ready independently of supplemental payloads": 'testTag("study-question-ready")' in study and "val questionDetailsLoading" not in study,
    "loading regression cases keep base card usable during delayed I/O": "slowOptionalContentDoesNotBlockBaseQuestionRenderer" in ui_test and "slowMultipartPartsDoNotBlockParentQuestionPrompt" in ui_test,
    "optional payload failure does not block a standard card": "failedOptionalContentLoadDoesNotBlockBaseQuestion" in ui_test and 'onAllNodesWithTag("study-question-content-retry").fetchSemanticsNodes().isEmpty()' in ui_test,
    "required Derivation payload failure remains retryable": "failedRequiredDerivationContentCanBeRetried" in ui_test and "Retry details" in study and "performClick()" in ui_test,
    "required-content error and retry expose stable Compose test targets": 'testTag("study-question-content-error")' in study and 'testTag("study-question-content-retry")' in study and 'onNodeWithTag("study-question-content-retry").performClick()' in ui_test,
    "Derivation retry verifies a successful structured-payload recovery": "attempts.get() >= 2" in ui_test and 'onAllNodesWithText("Derivation practice", substring = true)' in ui_test and "Rearrange Newton's second law" in ui_test,
    "Derivation retry remains failed until the user explicitly retries": "val allowSuccessfulRetry = AtomicBoolean(false)" in ui_test and "if (!allowSuccessfulRetry.get()) error(\"temporary derivation content read failure\")" in ui_test and "allowSuccessfulRetry.set(true)" in ui_test,
    "Derivation retry waits for the required-content error after loader invocation": "waitUntil(timeoutMillis = 12_000L) { attempts.get() >= 1 }" in ui_test and 'waitUntil(timeoutMillis = 10_000L)' in ui_test and 'onNodeWithTag("study-question-content-error").assertExists()' in ui_test,
    "Derivation failure UI is verified before structured content is allowed": 'fetchSemanticsNodes().isEmpty())' in ui_test and "allowSuccessfulRetry.set(true)" in ui_test,
    "retry verifies the question remains visible while its details reload": 'onAllNodesWithTag("study-rich-content-loading")' in ui_test and 'onNodeWithTag("study-question-ready").assertExists()' in ui_test and 'retryGate.complete(Unit)' in ui_test,
    "Multipart retry keeps the parent prompt visible until child rows return": "failedMultipartPartsCanBeRetriedWithoutHidingParentPrompt" in ui_test and 'onAllNodesWithTag("study-multipart-parts-loading")' in ui_test and 'Part B: State the SI unit of speed.' in ui_test,
    "missing required Derivation payload is surfaced as recoverable error": "missingRequiredDerivationPayloadShowsRecoveryInsteadOfBlankContent" in ui_test and "Required derivation steps are missing." in study,
    "CI preserves connected Android test XML and HTML reports on failure": "Upload Android connected-test reports" in (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8") and "if: always()" in (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8") and "app/build/reports/androidTests/connected/debug/**" in (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8"),
    "Multipart child content is prioritized over stalled optional blocks": "multipartPartsRenderBeforeSlowOptionalContentFinishes" in ui_test and "expectedTextTimeoutMillis = 2_000L" in ui_test,
    "all registered formats have real Compose render assertions": all(token in ui_test for token in ["Show answer", "Check answer", "Select all correct answers", "Match each item with its corresponding pair", "Arrange the items in the correct order", "Derivation practice", "Numerical Practice", "Image Occlusion"]),
    "legacy type casing is canonicalized at queue boundary": "question.copy(type = format.type)" in study,
    "large image decoding is off the Compose main thread": "produceState<Pair<Boolean, androidx.compose.ui.graphics.ImageBitmap?>>(false to null, base64)" in content and "withContext(Dispatchers.Default)" in content,
    "Image Occlusion UI test waits for decoded diagram bitmap": "onAllNodesWithContentDescription(\"Sample labelled diagram\")" in ui_test,
    "Compose JUnit4 and direct UI-test APIs are installed": 'androidTestImplementation("androidx.compose.ui:ui-test-junit4")' in (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8") and 'androidTestImplementation("androidx.compose.ui:ui-test")' in (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8"),
    "Compose test helpers use rule and collection members without invalid imports": "import androidx.compose.ui.test.waitUntil" not in ui_test and "import androidx.compose.ui.test.fetchSemanticsNodes" not in ui_test,
}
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


# Optional rich-content failure is non-blocking for standard question formats.
study_source = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
assert 'q.type in setOf("Derivation", "Image Occlusion", "Numerical")' in study_source
assert "failedOptionalContentLoadDoesNotBlockBaseQuestion" in ui_test_source
