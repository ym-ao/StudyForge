#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
rules = (root / 'app/src/main/java/com/studyforge/app/data/ImageOcclusionRules.kt').read_text()
study = (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text()
tests = (root / 'app/src/test/java/com/studyforge/app/data/ImageOcclusionRulesTest.kt').read_text()
ui_tests = (root / 'app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt').read_text()
checks = [
    ('explicit per-region result model', 'enum class RegionStatus' in rules and 'data class RegionResult' in rules),
    ('grading follows authored region order', 'decodeRegions(regionsJson).map { region ->' in rules),
    ('blank submissions remain unanswered', 'normalizeLabel(submitted).isEmpty() -> RegionStatus.UNANSWERED' in rules),
    ('labels normalize accidental whitespace', 'normalizeLabel(submitted) == normalizeLabel(region.label)' in rules),
    ('label matching remains case-sensitive', 'correct.keys == response.keys' in rules and 'normalizeLabel(label) == normalizeLabel(response[id].orEmpty())' in rules),
    ('study shows correct-region count', 'correctCount of ${regionResults.size} diagram labels correct' in study),
    ('study displays submitted and correct labels', 'Your label:' in study and 'Correct label:' in study),
    ('study distinguishes all three statuses', 'RegionStatus.UNANSWERED' in study and 'RegionStatus.CORRECT' in study and 'RegionStatus.INCORRECT' in study),
    ('JUnit covers correct incorrect and unanswered', 'gradesEachRegionWithoutLosingUnansweredStatus' in tests),
    ('malformed region payload safely yields no rows', 'malformedRegionPayloadProducesNoFeedbackRows' in tests),
    ('Compose input assertions inspect editable text without exact combined-label matching', 'assertTextContains("Wrong label", substring = true)' in ui_tests and 'assertTextContains("Cell membrane", substring = true)' in ui_tests and 'assertTextEquals("Wrong label")' not in ui_tests),
    ('post-submit semantics diagnostic is emitted', 'IMAGE_OCCLUSION_AFTER_SUBMIT' in ui_tests),
    ('failure message includes recursively collected unmerged text semantics for CI-log diagnosis', 'onRoot(useUnmergedTree = true).fetchSemanticsNode()' in ui_tests and 'node.children.flatMap(::collectRenderedSemantics)' in ui_tests and 'SemanticsProperties.Text' in ui_tests and 'rendered semantics:' in ui_tests),
    ('feedback tag is queried in the unmerged semantics tree', 'onAllNodesWithTag("image-occlusion-feedback-count", useUnmergedTree = true)' in ui_tests),
    ('feedback wait failure includes a semantic snapshot', 'val feedbackWait = runCatching' in ui_tests and 'Feedback node did not appear after submit; rendered semantics:' in ui_tests and 'IMAGE_OCCLUSION_IMMEDIATELY_AFTER_SUBMIT' in ui_tests),
    ('submit action remains absent after feedback appears', 'onAllNodesWithTag("image-occlusion-check-labels").fetchSemanticsNodes().isEmpty()' in ui_tests),
    ('diagnostic captures editable text and state descriptions', 'SemanticsProperties.EditableText' in ui_tests and 'SemanticsProperties.StateDescription' in ui_tests and 'rendered semantics:' in ui_tests),
    ('Practice test asserts clickable Study options trigger and waits for popup container, actionable item and all popup semantics roots', 'onNodeWithTag("study-options-overflow-trigger", useUnmergedTree = true)' in ui_tests and 'studyOptionsTrigger.assertHasClickAction()' in ui_tests and 'studyOptionsTrigger.performTouchInput { click() }' in ui_tests and 'waitForImageOcclusionStage("study-options popup container")' in ui_tests and 'waitForImageOcclusionStage("tagged Practice menu item in study-options popup")' in ui_tests and __import__('re').search(r'onNodeWithTag\(\"study-mode-option-Practice\"(?:,\s*useUnmergedTree\s*=\s*true)?\)\.performClick\(\)', ui_tests) is not None and 'onAllNodes(isRoot(), useUnmergedTree = true)' in ui_tests and 'study-options-overflow-trigger' in (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text() and 'study-options-overflow-menu' in (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text() and 'study-mode-option-$item' in (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text() and 'Practice mode never changes your FSRS schedule or review history.' in ui_tests),
    ('Practice queue fixture includes the All query used by Practice mode', 'query.mode in setOf(\"DueNew\", \"All\") && includeInInitialQueue' in ui_tests),
    ('submit interaction targets the tagged clickable Button node with a visible pointer tap', 'onNodeWithTag(\"image-occlusion-check-labels\")' in ui_tests and 'checkLabelsButton.assertHasClickAction()' in ui_tests and 'checkLabelsButton.assertIsEnabled()' in ui_tests and 'checkLabelsButton.performScrollTo()' in ui_tests and 'checkLabelsButton.performTouchInput { click() }' in ui_tests),
    ('strict grading and per-region acceptance assertions remain', 'onNodeWithText("1 of 2 diagram labels correct").assertExists()' in ui_tests and 'onAllNodesWithTag("image-occlusion-check-labels").fetchSemanticsNodes().isEmpty()' in ui_tests and 'Your label: Wrong label' in ui_tests and 'Correct label: Nucleus' in ui_tests),
]
for name, ok in checks:
    print(('PASS' if ok else 'FAIL') + ': ' + name)
print(f'{sum(ok for _, ok in checks)}/{len(checks)} image-occlusion feedback source checks passed')
raise SystemExit(0 if all(ok for _, ok in checks) else 1)
