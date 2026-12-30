#!/usr/bin/env python3
"""Guard current batch metadata and chronological development-log continuity."""
from pathlib import Path
import hashlib
import sys

ROOT = Path(__file__).resolve().parents[1]
BATCH = "V3.10 Batch 43.05"
CURRENT_ZIP = "StudyForge-V3.10-Batch-43.05-Optional-Content-Retry-Diagnostics.zip"
EXPECTED_PLAN_SHA256 = "8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc"
checks = []

def check(label: str, condition: bool) -> None:
    checks.append((label, bool(condition)))

handoff = (ROOT / "HANDOFF_FOR_NEW_CHAT.md").read_text()
project = (ROOT / "PROJECT_PLAN.md").read_text()
implementation = (ROOT / "IMPLEMENTATION_STATUS.md").read_text()
build = (ROOT / "BUILD_STATUS.md").read_text()
roadmap = (ROOT / "ROADMAP.md").read_text()
delivery = (ROOT / "VERSION_3_DELIVERY_PLAN.md").read_text()
log = (ROOT / "DEVELOPMENT_LOG.md").read_text()

check("handoff names current cumulative ZIP", f"**Current source ZIP:** `{CURRENT_ZIP}`." in handoff)
common_bugs_path = ROOT / "COMMON_BUGS.md"
common_bugs = common_bugs_path.read_text() if common_bugs_path.is_file() else ""
check("COMMON_BUGS.md exists and is referenced as mandatory in handoff", common_bugs_path.is_file() and "Read `COMMON_BUGS.md` before every new batch" in handoff)
check("COMMON_BUGS.md preserves core Compose, fixture, async, verifier and evidence prevention rules", all(term in common_bugs for term in ("stable semantics/test tags", "active mode, queue/filter parameters", "explicit success/failure state", "brittle spelling", "Static source checks", "exact ZIP checksum/commit")))
app_gradle = (ROOT / "app/build.gradle.kts").read_text()
check("instrumentation APK receives pinned Kotlin stdlib through a dedicated file dependency", 'val androidTestKotlinStdlib by configurations.creating' in app_gradle and 'add(androidTestKotlinStdlib.name, "org.jetbrains.kotlin:kotlin-stdlib:2.2.10")' in app_gradle and 'androidTestImplementation(files(androidTestKotlinStdlib))' in app_gradle and 'id("org.jetbrains.kotlin.android") version "2.2.10"' in (ROOT / "build.gradle.kts").read_text())
workflow_text = (ROOT / ".github/workflows/android-apk.yml").read_text()
check("CI traces external DEX merge and resolved stdlib artifact before final instrumentation APK DEX assertion", "mergeExtDexDebugAndroidTest" in workflow_text and "ANDROID_TEST_RESOLVED_STDLIB" in workflow_text and "ANDROID_TEST_RUNTIME_STDLIB_FILE" in workflow_text and "ANDROID_TEST_PACKAGING_INPUT" in workflow_text and "debugAndroidTestRuntimeClasspath" in workflow_text and "Lkotlin/jvm/internal/Intrinsics;" in workflow_text and workflow_text.index("Verify Kotlin runtime is packaged in instrumentation APK") < workflow_text.index("Run Room runtime tests on Android emulator"))
check("CI clean-build comparison inspects Intrinsics in both target and instrumentation APK DEX files", "assembleDebug :app:assembleDebugAndroidTest" in workflow_text and "APK_COMPARISON target_has_intrinsics=" in workflow_text and "TARGET_APK=" in workflow_text and "TEST_APK=" in workflow_text and "dexBuilderDebug" in workflow_text and "mergeExtDexDebug" in workflow_text)
check("V2 source-integrity verifier protects the instrumentation stdlib file-dependency route", 'Instrumentation Kotlin stdlib must have a dedicated resolvable configuration' in (ROOT / "tools/verify_v2_source_integrity.py").read_text() and 'Instrumentation APK must receive Kotlin stdlib as an explicit local file dependency' in (ROOT / "tools/verify_v2_source_integrity.py").read_text())
check("master plan current-source marker matches handoff", f"Current source development is {BATCH}" in project)
check("implementation status heading matches", implementation.splitlines()[0].startswith("## " + BATCH + " —") and "(2026-12-30)" in implementation.splitlines()[0])
check("build status heading matches", next((line for line in build.splitlines() if line.startswith("# Build and verification status")), "").endswith(BATCH + " (2026-12-30)"))
check("roadmap current-focus heading matches", roadmap.splitlines()[0] == "## Current focus — " + BATCH)
check("Batch 42.69 standalone Image Occlusion workspace verifier is registered in Android CI", "python3 tools/verify_v32_image_occlusion_workspace.py" in workflow_text and (ROOT / "tools/verify_v32_image_occlusion_workspace.py").is_file())
check("Batch 42.69 workspace is an independent destination and uses the scoped Image Occlusion DAO query", '"Image Occlusion" to 8' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text() and "getImageOcclusionQuestions(limit: Int)" in (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text())
check("Batch 42.69 practice reuses the Study queue and filters question type without a parallel scheduler", 'questionTypeFilter = studyQuestionTypeFilter' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text() and 'questionType = if (questionTypeFilter != "All") questionTypeFilter' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text())
check("V3 completion acceptance matrix exists", (ROOT / "docs/V3_COMPLETION_ACCEPTANCE_MATRIX.md").is_file())
check("V3.5 run-specific Android evidence checklist exists", (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").is_file())
check("V3.5 checklist requires exact source/run identity and XML inspection", all(term in (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text() for term in ("SHA-256 of the exact ZIP", "Git commit SHA built by Actions", "Download and inspect", "100-test / 96-pass / 4-failure baseline")))
check("V3.5 checklist does not misclassify skipped signed release as passed", "not a signed-release pass" in (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text())
check("Batch 42.31 advanced-format Room reopen regression is recorded", "advancedQuestionPayloadsAndVersionSnapshotsPersistAcrossRoomReopen" in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text() and "advanced-format Room close/reopen payload" in handoff)
check("Batch 42.32 editor update/version/Exam Room reopen regression is recorded", "editorUpdatePersistsNewPayloadAndPreviousVersionAcrossRoomReopen" in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text() and "editor update, version recovery and Exam-history Room acceptance" in handoff)
check("Batch 42.32 backup round-trip guard requires editor regression", "editorUpdatePersistsNewPayloadAndPreviousVersionAcrossRoomReopen" in (ROOT / "tools/verify_v32_backup_round_trip_acceptance.py").read_text())
check("Batch 42.33 backup serialization parity audit is preserved", "backup serialization parity and restore-preflight audit" in handoff and "29/29" in build)
check("Batch 42.33 parity guard covers advanced payload, Multipart, Exam, versions and saved sessions", all(x in (ROOT / "tools/verify_v32_backup_round_trip_acceptance.py").read_text() for x in ("export and import both retain structured content-block identity", "Multipart part grading and tolerance fields", "Exam attempt scores and item snapshots", "question-version identity and snapshot data", "saved study-session filters")))
room_test_source = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
check("Batch 42.34 real JSON backup-file Room round-trip test is recorded", "realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase" in room_test_source and "real JSON backup-file round-trip instrumentation" in handoff)
check("Batch 42.34 test invokes production export and import into a clean database", "exportBackup(context, source, backupUri)" in room_test_source and "importBackup(context, restoredDatabase, backupUri)" in room_test_source and "context.deleteDatabase(databaseName)" in room_test_source)
check("Batch 42.34 test-only provider remains outside production source", (ROOT / "app/src/androidTest/java/com/studyforge/app/testing/BackupRoundTripContentProvider.kt").is_file() and (ROOT / "app/src/androidTest/AndroidManifest.xml").is_file())
check("Batch 42.34 static/runtime evidence distinction is explicit", "has not been compiled or executed" in handoff and "not been compiled or executed" in build)
check("Batch 42.37 optional-row verifier accepts internal importBackup declaration", "(?:private|internal)\\s+suspend\\s+fun\\s+importBackup" in (ROOT / "tools/verify_backup_optional_row_recovery.py").read_text())
check("Batch 42.37 cross-record verifier accepts internal importBackup declaration", "(?:private|internal)\\s+suspend\\s+fun\\s+importBackup" in (ROOT / "tools/verify_backup_cross_record_consistency.py").read_text())
backup_visibility_verifiers = [
    "verify_v32_derivation_integrity.py", "verify_backup_preset_collection_reconciliation.py",
    "verify_backup_snapshot.py", "verify_v32_backup_restore_required_payload_safety.py",
    "verify_v32_backup_question_identity.py", "verify_v32_backup_collection_link_integrity.py",
    "verify_v32_backup_exam_attempt_integrity.py", "verify_v32_backup_question_version_integrity.py",
    "verify_v32_backup_restore_projection_and_version_batching.py", "verify_v32_backup_question_version_scoped_projection.py",
    "verify_v32_backup_history_identity_scope.py", "verify_v32_backup_review_log_integrity.py",
    "verify_v32_backup_question_version_identity.py", "verify_v32_backup_restore_scoped_relationship_ids.py",
    "verify_v32_backup_question_version_transaction.py", "verify_v32_remaining_full_scan_budget.py",
    "verify_v32_full_table_read_guardrails.py", "verify_v32_backup_snapshot_scalability.py",
]
check("all 18 backup verifiers use visibility-tolerant import/export declaration matching", all(
    "(?:private|internal)\\s+suspend\\s+fun\\s+" in (ROOT / "tools" / name).read_text()
    for name in backup_visibility_verifiers
))
check("no backup verifier retains a private-only import/export declaration assumption", not any(
    "private suspend fun importBackup" in path.read_text() or "private suspend fun exportBackup" in path.read_text()
    for path in (ROOT / "tools").glob("*.py") if path.name != "verify_current_handoff_consistency.py"
))
check("Batch 42.50 historical CI failure and current Batch 42.52 semantics-tree diagnosis are recorded", "113 passed and 1 failed" in build and "113 passed and 1 failed" in handoff and "imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback" in build)
check("historical Batch 42.50 run records instrumentation APK DEX gate passed before connected tests", "instrumentation APK `Intrinsics` DEX gate passed" in build and "instrumentation APK `Intrinsics` DEX gate passed" in handoff)
check("current batch records canonical lowercase content-block fixture",  'id = "backup-file-roundtrip-block", questionId = question.id, position = 0,\n            kind = "latex"' in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text())
check("current batch ordering interaction reaches the correct sequence",  'Move Third down from position 2' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())
check("current batch Image Occlusion updates merge against latest response state", 'decodeResponse(selectedAnswer.orEmpty()) + (region.id to value.take(200))' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text())
check("current batch Image Occlusion test asserts both field values are retained", 'firstAnswerField.assertTextContains("Wrong label", substring = true)' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'secondAnswerField.assertTextContains("Cell membrane", substring = true)' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())
check("current batch Image Occlusion test verifies enabled submission and emits post-submit semantics", 'checkLabelsButton.assertIsEnabled()' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'onRoot().printToLog("IMAGE_OCCLUSION_AFTER_SUBMIT")' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())
check("Batch 42.51 captures editable text and state descriptions recursively", 'SemanticsProperties.EditableText' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'SemanticsProperties.StateDescription' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'node.children.flatMap(::collectRenderedSemantics)' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())
check("Batch 42.52 queries feedback tag in unmerged tree and preserves strict assertions", 'onAllNodesWithTag("image-occlusion-feedback-count", useUnmergedTree = true)' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'val feedbackWait = runCatching' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'onAllNodesWithTag("image-occlusion-check-labels").fetchSemanticsNodes().isEmpty()' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'onNodeWithText("1 of 2 diagram labels correct").assertExists()' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'onNodeWithText("Correct label: Nucleus").assertExists()' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())
ui_test_source = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
check("Batch 42.55 Practice selection preserves the stable tagged menu item in the unmerged semantics tree", 'onAllNodesWithTag("study-mode-option-Practice", useUnmergedTree = true)' in ui_test_source and 'study-mode-option-$item' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text() and 'Practice mode never changes your FSRS schedule or review history.' in ui_test_source)
check("Batch 42.53 queue fixture returns the question for Practice's All query", 'query.mode in setOf("DueNew", "All") && includeInInitialQueue' in ui_test_source)
check("Batch 42.54 format-rendering verifier follows the tagged Image Occlusion submit Button", '"image-occlusion-check-labels"' in (ROOT / "tools/verify_study_format_rendering.py").read_text() and '"Check labels"' not in (ROOT / "tools/verify_study_format_rendering.py").read_text())
check("Batch 42.55 handoff records the 113/114 connected-test result", "113 passed, 1 failed" in handoff and "study-mode-option-Practice" in handoff)
check("Batch 42.56 popup-heading checkpoint remains documented historically and current actionable-item wait uses unmerged semantics", 'Study mode popup heading' in common_bugs and 'waitForImageOcclusionStage("tagged Practice menu item in study-options popup")' in ui_test_source and 'onNodeWithTag("study-mode-option-Practice", useUnmergedTree = true).performClick()' in ui_test_source and 'onAllNodes(isRoot(), useUnmergedTree = true)' in ui_test_source)
check("Batch 42.60 records the invalid onAllNodes import compile failure and guards the rule-member fix", "Unresolved reference 'onAllNodes'" in handoff and "import androidx.compose.ui.test.onAllNodes\n" not in ui_test_source and "composeRule.onAllNodes(isRoot(), useUnmergedTree = true)" in ui_test_source and "Compose onAllNodes is called through the test rule" in (ROOT / "tools/verify_study_format_rendering.py").read_text())
check("Batch 42.61 historical trigger checkpoint remains documented and current test uses a pointer tap with separate popup/item waits", all(term in ui_test_source for term in ("studyOptionsTrigger.assertHasClickAction()", "studyOptionsTrigger.performTouchInput { click() }", 'waitForImageOcclusionStage("study-options popup container")', 'waitForImageOcclusionStage("tagged Practice menu item in study-options popup")')) and all(term in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text() for term in ('testTag("study-options-overflow-trigger")', 'testTag("study-options-overflow-menu")')) and "Batch 42.61" in handoff)
check(
    "Batch 43.05 optional-content retry test verifies usable base answer and diagnoses every async stage",
    "failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry" in ui_test_source
    and "CompletableDeferred<Unit>()" in ui_test_source
    and "firstAttemptStarted.complete(Unit)" in ui_test_source
    and "releaseFirstAttemptFailure.await()" in ui_test_source
    and "releaseFirstAttemptFailure.complete(Unit)" in ui_test_source
    and 'waitForRetryStage("first loader attempt started")' in ui_test_source
    and 'waitForRetryStage("first loader failure was recorded")' in ui_test_source
    and 'waitForRetryStage("retry affordance became visible")' in ui_test_source
    and 'waitForRetryStage("second loader attempt started")' in ui_test_source
    and 'waitForRetryStage("retried content became visible")' in ui_test_source
    and 'onNodeWithText("Show answer").performClick()' in ui_test_source
    and 'assertEquals("LOAD_ERROR", requireNotNull(failure.get()).failureCategory)' in ui_test_source
    and 'onNodeWithTag("study-question-content-retry").assertDoesNotExist()' in ui_test_source
    and 'assertEquals("Exactly one retry should follow the initial failed attempt.", 2, attempts.get())' in ui_test_source
)

check("Batch 42.54 handoff distinguishes the static-verifier stop from Android runtime execution", "did **not** reach Gradle compilation, APK/DEX verification, or connected Android tests" in handoff and "47/48" in handoff)
check("Batch 42.53 submits through the tagged clickable Button node", 'onNodeWithTag("image-occlusion-check-labels")' in ui_test_source and 'checkLabelsButton.assertHasClickAction()' in ui_test_source and 'checkLabelsButton.performTouchInput { click() }' in ui_test_source)

check("delivery plan preserves Batch 42.23 source-fix entry", "## V3.2 Batch 42.23 — connected-test follow-up: filter counts, dialog actions and investigation highlight (2026-12-12)" in delivery)
check("development log heading identifies current batch", log.splitlines()[0].startswith("## " + BATCH + " —") and "(2026-12-30)" in log.splitlines()[0])
check("Batch 42.23 historical 100-test / 4-failure report remains accurate", "100 tests, 96 passed, 4 failed" in handoff and "100 connected tests, 96 passed and 4 failed" in build)
check("Batch 42.23 retains direct dialog-button interactions", 'onNodeWithText("Cancel").performClick()' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and 'onNodeWithText("Delete resolved").performClick()' in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())
check("Batch 42.23 retains stable investigation highlight wrapper", 'Modifier.testTag("study-log-investigation-highlight-${log.id}")' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text())
check("Batch 42.23 leaves emulator verification explicitly pending", "fresh GitHub Actions connected-test run" in handoff and "no connected runtime pass is claimed" in roadmap)
check("Batch 42.18 connected report baseline is recorded as 29 failures", "100 tests with 29 failures" in handoff and "100 tests / 29 failures" in build)
check("Batch 42.18 preserves unread state in the Room fixture", "resolved+unread count is therefore one" in handoff and "assertEquals(1, repository.count(StudyLogQuery(resolution = \"resolved\", unreadOnly = true, category = \"TIMEOUT\")))" in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text())
check("Batch 42.18 scrolls legacy Study Log targets before interactions", "performScrollTo().performClick()" in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())
check("Batch 42.18 renders Matching and Ordering without optional choices", "Saved Matching/Ordering responses are self-contained" in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text())
check("development log preserves Batch 42.07 entry", "## V3.2 Batch 42.07 — Unit-test regressions: version restore, exam grading and numerical display" in log)
check("handoff preserves Batch 42.07 entry", "## V3.2 Batch 42.07 — Unit-test regressions: version restore, exam grading and numerical display" in handoff)
check("development log preserves Batch 42.06 entry", "## V3.2 Batch 42.06 — Image Occlusion Exam-history label verifier alignment" in log)
check("handoff preserves Batch 42.06 entry", "## V3.2 Batch 42.06 — Image Occlusion Exam-history label verifier alignment" in handoff)
check("development log preserves Batch 41.83 entry", "## V3.2 Batch 41.83 — canonical runtime routing" in log)
check("development log preserves Batch 41.82 entry", "## V3.2 Batch 41.82 — derivation payload integrity and lossless editor serialization" in log)
check("development log preserves Batch 41.81 entry", "## V3.2 Batch 41.81 — canonical advanced-format dispatch and import validation" in log)
check("development log preserves Batch 41.79 entry", "## V3.2 Batch 41.79 — Study session snapshot restoration hardening" in log)
check("development log preserves Batch 41.78 entry", "## V3.2 Batch 41.78 — CI regression inventory and saved-session backup verifier alignment" in log)
check("development log preserves Batch 41.77 entry", "## V3.2 Batch 41.77 — unfiltered Study queue index fast paths" in log)
check("development log preserves Batch 41.76 entry", "## V3.2 Batch 41.76 — bulk collection integrity and CI verifier alignment" in log)
check("development log preserves Batch 41.74 entry", "## V3.2 Batch 41.74 — development-log recovery and audit-guard repair" in log)
check("development log preserves Batch 41.73 entry", "## V3.2 Batch 41.73 — rapid-batch completeness audit" in log)
check("development log preserves Batch 41.72 entry", "## V3.2 Batch 41.72 — recoverable optional Study content failures" in log)
check("development log preserves Batch 41.71 entry", "## V3.2 Batch 41.71 — V3 acceptance verifier path repair" in log)
check("development log is not a copied build-status document", not log.startswith("# Build and verification status"))
check("V3.5 Android checkpoint remains explicit", "V3.5" in roadmap and "V3.5 readiness gates" in build)
check("V3.10 device acceptance remains explicit", "V3.10" in handoff and "V3.10" in roadmap)
actual_plan_sha = hashlib.sha256((ROOT / "StudyForge_Plan.txt").read_bytes()).hexdigest()
check("original plan checksum remains protected", actual_plan_sha == EXPECTED_PLAN_SHA256)
EXPECTED_ROOT_MARKDOWN = {
    "BUILD_STATUS.md", "CHANGELOG.md", "DEVELOPMENT_LOG.md",
    "HANDOFF_FOR_NEW_CHAT.md", "IMPLEMENTATION_STATUS.md", "PROJECT_PLAN.md",
    "README.md", "ROADMAP.md", "SIGNING_SETUP.md", "TESTING_STRATEGY.md",
    "THIRD_PARTY_NOTICES.md", "TOOLING.md", "VERSION_3_DELIVERY_PLAN.md",
    "COMMON_BUGS.md",
}
actual_root_markdown = {path.name for path in ROOT.glob("*.md")}
unexpected_root_markdown = sorted(actual_root_markdown - EXPECTED_ROOT_MARKDOWN)
missing_root_markdown = sorted(EXPECTED_ROOT_MARKDOWN - actual_root_markdown)
check("active root Markdown inventory matches the 14 maintained documents", actual_root_markdown == EXPECTED_ROOT_MARKDOWN)
if unexpected_root_markdown:
    print("Unexpected root Markdown files: " + ", ".join(unexpected_root_markdown))
if missing_root_markdown:
    print("Missing maintained root Markdown files: " + ", ".join(missing_root_markdown))
check("current project plan no longer reports stale Batch 41.71", "Current source development is V3.2 Batch 41.71" not in project)
check("advanced-format canonicalization verifier remains in CI", "tools/verify_v32_format_type_canonicalization.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
android_log_test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyLogPagedScreenTest.kt").read_text()
format_render_test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
check("Study Log paging instrumentation test uses existing singular DAO insert", "dao.insertStudyFailureLog(" in android_log_test and "insertStudyFailureLogs(" not in android_log_test)
check("Study Log paging test has no obsolete Compose assertExists import", "import androidx.compose.ui.test.assertExists" not in android_log_test)
check("question rendering instrumentation test has no obsolete fetchSemanticsNode import", "import androidx.compose.ui.test.fetchSemanticsNode" not in format_render_test)
check("question rendering test selects first matching semantics node through indexed collection access", '.onAllNodesWithText("Show details")[0].performScrollTo().performClick()' in format_render_test and ".onFirst()" not in format_render_test)
check("numerical physics unit and distractor regression tests are present", "physicsDerivedUnitsAndCommonAliasesConvertWithinTheirDimensions" in (ROOT / "app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt").read_text() and "distractorsRemainDistinctForSmallAnswersAndLargeToleranceBands" in (ROOT / "app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt").read_text())
check("new Study snapshot restoration verifier remains in CI", "tools/verify_v32_study_session_snapshot_restore.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("derivation payload integrity verifier remains in CI", "tools/verify_v32_derivation_payload_integrity.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Study runtime canonical-routing verifier remains in CI", "tools/verify_v32_study_format_canonical_routing.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("question-format lifecycle verifier remains in CI", "tools/verify_v32_format_lifecycle_canonicalization.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("backup question-payload semantic verifier remains in CI", "tools/verify_v32_backup_question_payload_semantics.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.86 handoff records complete backup payload validation", "complete question-payload semantics for backup restore" in handoff)
check("Batch 41.87 handoff records complete version-recovery validation", "complete semantic validation to saved question-version restore" in handoff)
check("Batch 41.87 version-snapshot semantic verifier remains in CI", "tools/verify_v32_version_snapshot_semantic_completeness.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.88 snapshot-envelope verifier remains in CI", "tools/verify_v32_version_snapshot_envelope_integrity.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.88 handoff records envelope and stable identity checks", "snapshot envelope completeness and stable child/collection identity" in handoff)
check("Batch 41.89 authoring payload parity verifier remains in CI", "tools/verify_v32_authoring_payload_parity.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.89 handoff records shared final authoring validation", "shared advanced-format authoring acceptance gate" in handoff)
check("Batch 42.07 Image Occlusion attempt completeness distinguishes extra IDs", "hasAllRegionsAnswered" in (ROOT / "app/src/main/java/com/studyforge/app/data/ImageOcclusionRules.kt").read_text())
check("Batch 42.08 Numerical placeholder rendering uses each variable's configured decimal precision", "format(values.getValue(variable.name), variable.decimals, 0)" in (ROOT / "app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt").read_text())
check("Batch 42.12 preflight guard matches ASCII-whitespace-normalized Numerical template SQL", "trim(lower(kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in (ROOT / "tools/verify_v35_preflight_guard_alignment.py").read_text() and "trim(lower(b.kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in (ROOT / "tools/verify_v35_preflight_guard_alignment.py").read_text())
check("Batch 42.11 Numerical SQL normalizes ASCII whitespace in question and template kinds", "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical'" in (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text() and "trim(lower(kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text())
check("Batch 42.11 Forgotten recovery prefers the most recently reviewed card after lapse-count priorities", "CASE WHEN :mode = 'Forgotten' THEN q.lastReviewedAt END DESC" in (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text())
check("Batch 42.11 Study Log fixture accounts for concurrent fifth insert", "assertEquals(5, aggregate.total)" in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text())
check("Batch 42.07 backup collision test uses distinct stable IDs", "sameSlotWithDifferentSnapshotAndDifferentIdsIsPreservedAsNewHistory" in (ROOT / "app/src/test/java/com/studyforge/app/data/BackupQuestionVersionRulesTest.kt").read_text())
check("Batch 41.90 Exam evaluation verifier remains in CI", "tools/verify_v32_exam_question_evaluation.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.90 handoff records unified Exam evaluation", "shared Exam response evaluation and weighted-result consistency" in handoff)


check("Batch 41.90 history preserves chronological entry", "## V3.2 Batch 41.90 — shared Exam response evaluation and weighted-result consistency" in log)
check("Batch 41.91 Exam history parity verifier remains in CI", "tools/verify_v32_exam_attempt_history_parity.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.91 handoff records self-contained Numerical history", "self-contained Exam history and advanced-response parity" in handoff)
check("Batch 41.91 records readable Image Occlusion and Multipart history", "improved Image Occlusion/Multipart history detail" in handoff)

check("Batch 41.92 Exam history parity verifier remains in CI", "tools/verify_v32_exam_attempt_history_parity.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.92 handoff records strict snapshot and cross-format history coverage", "Batch 41.92 tightened Numerical snapshot validation" in handoff)
check("Batch 41.92 Room round-trip and Compose history fixtures are present", "examHistoryItemsJsonRoundTripsAdvancedResponseSnapshots" in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text() and "examHistoryRendersSavedMultiSelectMatchingAndOrderingResponses" in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())
check("Batch 41.92 Study Log retry-context test is present", "studyLogRetryUsesSavedQuestionIdentityAndPreservesFailureContext" in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())


check("Batch 41.93 Exam snapshot semantic verifier remains in CI", "tools/verify_v32_exam_snapshot_semantic_integrity.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.93 handoff records strict Exam history semantics", "strict Exam history semantics for backup restore" in handoff)
check("Batch 41.93 protects legacy history and Multipart award bounds", "awarded points above saved possible points" in handoff and "remain readable" in handoff)

check("Batch 41.94 Exam history evaluator-parity verifier remains in CI", "tools/verify_v32_exam_history_evaluator_parity.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.94 handoff records live/history status parity", "live Exam and reopened-history status parity" in handoff)
check("Batch 41.94 preserves incomplete Image Occlusion parity coverage", "incompleteImageOcclusionHistoryMatchesLiveExamEvaluation" in (ROOT / "app/src/test/java/com/studyforge/app/data/ExamResponseStatusRulesTest.kt").read_text())
check("Batch 41.95 Study Log retry read-state verifier remains in CI", "tools/verify_v32_study_log_retry_read_state.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.95 handoff records retry unread-state preservation", "failed/deleted-source retries do not silently mark unresolved failures read" in handoff)
check("Batch 41.95 regression covers deleted source and unread preservation", "retryingStudyLogEntryPreservesUnreadStateUntilExplicitlyMarkedRead" in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())

check("Batch 41.96 review-history projection verifier remains in CI", "tools/verify_v32_backup_review_log_integrity.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.96 handoff records independent review-question projection", "checked against the incoming question identities plus existing Room question IDs" in handoff)
check("Batch 41.96 tests unlinked incoming question identities", "availableQuestionProjectionIncludesOnlyIncomingAndExistingIdentities" in (ROOT / "app/src/test/java/com/studyforge/app/data/BackupReviewLogRulesTest.kt").read_text())

check("Batch 41.97A Study Log keyset verifier remains in CI", "tools/verify_v32_study_log_keyset.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.97B paged UI verifier remains in CI", "tools/verify_v32_study_log_paged_ui.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.97B production UI no longer observes the full log table", "observeStudyFailureLogs()" not in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text())
check("Batch 41.97B Room page/insight/export regression source is present", "studyLogDatabasePagesKeepGlobalInsightsAndIncidentHistoryIndependent" in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text())
check("Batch 41.97B handoff records complete screen migration", "migrated production UI consumers to bounded SQL pages" in handoff)
check("V3 acceptance runbook uses Room schema 17", "| Room schema | `17` |" in (ROOT / "docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md").read_text())


check("Batch 41.97C Study Log benchmark is registered in CI", "tools/benchmark_v32_study_log.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.97C benchmark models the Room entity indexes", "index_study_failure_logs_occurredAt" in (ROOT / "tools/benchmark_v32_study_log.py").read_text() and "index_study_failure_logs_isRead" in (ROOT / "tools/benchmark_v32_study_log.py").read_text())
check("Batch 41.97C handoff records host-only benchmark limits", "host-only measurements, not Android/Room/device certification" in handoff)

check("Batch 41.99 Numerical Practice UI acceptance verifier remains registered", "tools/verify_v32_numerical_practice_ui_acceptance.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.99 handoff records chapter and changed-value Compose coverage", "chapter filtering and changed-value regeneration after answer submission" in handoff)
check("Batch 41.98 CI preflight guard-alignment verifier remains registered", "tools/verify_v35_preflight_guard_alignment.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 41.98 handoff records repaired stale CI guard assumptions", "repaired eleven stale CI source-guard assumptions" in handoff)
check("Batch 42.03 Kotlin compile regression verifier remains in CI", "tools/verify_v32_kotlin_compile_regressions.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 42.03 handoff records compile repairs", "Kotlin compile regression repairs" in handoff and "JSONObject" in handoff)


rollback_verifier = (ROOT / "tools/verify_v32_saved_session_collection_delete_rollback.py").read_text()
rollback_room_test = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
check("Batch 42.13 rollback verifier matches the exact inserted collection fixture", 'val collection = CollectionEntity("fr-rollback-collection", "Rollback collection")' in rollback_room_test and "listOf(collection)" in rollback_verifier and "reopenedDao.getAllCollections()" in rollback_verifier)

# Batch 42.14: assert the Numerical Practice catalogue verifier matches the normalized DAO SQL.
practice_verifier = (ROOT / "tools/verify_v31_numerical_practice.py").read_text()
check("Batch 42.14 Numerical Practice verifier matches ASCII-whitespace-normalized question and block kinds", "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical'" in practice_verifier and "trim(lower(b.kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in practice_verifier and "LIMIT :limit" in practice_verifier)


# Batch 42.15: Room block-identity verifier must match both ASCII-whitespace-aware SQL predicates.
block_identity_verifier = (ROOT / "tools/verify_v32_numerical_template_block_identity.py").read_text()
check("Batch 42.15 Room catalogue and hydration verifier matches normalized SQL", "trim(lower(b.kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in block_identity_verifier and "trim(lower(kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in block_identity_verifier)


# Batch 42.16: preserve the complete expected cleanup confirmation while tolerating merged Compose dialog semantics.
format_test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
check("Batch 42.16 Study Log cleanup confirmation waits for the full expected sentence and tolerates merged semantics", "studyLogClearResolvedConfirmationInvokesCleanupOnceAndRetainsUnresolvedEntry" in format_test and "This permanently deletes 2 resolved failure entries. Unresolved entries will be kept." in format_test and "onAllNodesWithText(confirmationText, substring = true)" in format_test and "waitUntil(timeoutMillis = 5_000L)" in format_test and "Clear resolved study logs?" in format_test and "assertEquals(1, cleanupCalls.get())" in format_test)


# Batch 42.17: guard the Study Log connected-test regression repairs and honest open items.
runtime_verifier = (ROOT / "tools/verify_v32_study_log_runtime_regressions.py").read_text()
repository = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyLogRepository.kt").read_text()
legacy_study_log = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
paged_study_log = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text()
check("Batch 42.17 runtime regression verifier is registered in Android CI", "tools/verify_v32_study_log_runtime_regressions.py" in (ROOT / ".github/workflows/android-apk.yml").read_text())
check("Batch 42.17 bulk updates execute bound SQLite statements and return affected rows", "query.bindTo(statement)" in repository and "statement.executeUpdateDelete()" in repository and "owner.withTransaction" in repository)
check("Batch 42.17 legacy Study Log compatibility overload remains scrollable and test-tagged", "verticalScroll(rememberScrollState())" in legacy_study_log and 'testTag("study-log-details-expand-${log.id}")' in legacy_study_log)
check("Batch 42.17 production Study Log remains lazy and exposes count/load-more near the heading", "LazyColumn(Modifier.weight(1f, fill = true)" in paged_study_log and "study-log-visible-count" in paged_study_log and "study-log-load-more" in paged_study_log)
check("Batch 42.17 explicitly leaves date/category and Exam-history runtime failures open", "date/category filter assertions and Exam-history saved Matching/Ordering rendering failure" in handoff and "not been rerun" in handoff)
check("Batch 42.17 cleanup-dialog tests tolerate merged title/body semantics", "onAllNodesWithText(\"Clear resolved study logs?\", substring = true)" in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text())

# Batch 42.19: CI verification layers are explicitly separated and documented.
workflow_text = (ROOT / ".github/workflows/android-apk.yml").read_text()
check("Batch 42.20 unread-filter verifier accepts scroll modifiers", "performScrollTo" in (ROOT / "tools/verify_v32_study_log_unread_filter.py").read_text() and "studyLogUnreadFilterComposesWithResolutionFilterAndSearch" in (ROOT / "tools/verify_v32_study_log_unread_filter.py").read_text())
check("Batch 42.20 handoff records the unread-filter verifier repair", "unread-filter source-verifier false negative" in handoff)
check("Batch 42.21 expandable-details verifier accepts scroll modifiers", "node_text_is_clicked" in (ROOT / "tools/verify_v32_study_log_expand_details.py").read_text() and "performClick" in (ROOT / "tools/verify_v32_study_log_expand_details.py").read_text() and "studyLogCanExpandAndCollapseFullFailureDetails" in (ROOT / "tools/verify_v32_study_log_expand_details.py").read_text())
check("Batch 42.21 handoff records the expandable-details verifier repair", "expandable-details source-verifier false negative" in handoff)
check("Batch 42.22 legacy Study Log controls wrap responsively", "FlowRow(" in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text() and "horizontalScroll(rememberScrollState())" not in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text())
check("Batch 42.22 sorted cards expose accessibility traversal order", "traversalIndex = index.toFloat()" in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text() and "SemanticsProperties.TraversalIndex" in format_render_test)
check("Batch 42.22 Compose tests use stable card tags for truncated IDs", 'onNodeWithTag("study-log-open-question")' in format_render_test and 'onNodeWithText("Question open-question")' not in format_render_test)
check("Batch 42.22 retry preserves unread state", 'Retry must preserve the current read state' in format_render_test)
check("Batch 42.22 Exam history scrolls attempt into view", 'onNodeWithContentDescription("Exam attempt 1, 33 percent").performScrollTo().performClick()' in format_render_test)
check("Batch 42.22 handoff records connected-test baseline and runtime caveat", "100-test Android 15 connected-test XML" in handoff and "fresh GitHub Actions emulator run" in handoff)
check("Batch 42.19 has distinct static migration and backup stages", "Run migration source-contract guards (static)" in workflow_text and "Run backup and restore source-contract guards (static)" in workflow_text)
check("Batch 42.19 Study Log source guards are not in migration/backup stage", "Run Study Log source-contract guards (static)" in workflow_text and "tools/verify_v32_study_log_search.py" in workflow_text)
check("Batch 42.19 documents static versus runtime verification", (ROOT / "docs/reference/CI_VERIFICATION_ARCHITECTURE.md").is_file() and "static" in (ROOT / "docs/reference/CI_VERIFICATION_ARCHITECTURE.md").read_text().lower())
check("Batch 42.19 search verifier accepts scroll modifiers", "performScrollTo().performClick()" in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text() and "scroll modifiers allowed" in (ROOT / "tools/verify_v32_study_log_search.py").read_text())
check("Batch 42.19 handoff records 201 unique Python CI commands", "201 unique commands" in handoff and "201 Python CI verifier commands" in build)

check("Batch 42.75 report inspector accepts CI ZIPs and extracted directories", "zipfile.is_zipfile(path)" in (ROOT / "tools/inspect_v35_android_test_reports.py").read_text() and "path.is_dir()" in (ROOT / "tools/inspect_v35_android_test_reports.py").read_text())
check("Batch 42.75 report inspector guard is wired into CI", "python3 tools/verify_v35_report_inspector.py" in workflow_text)
check("Batch 42.75 handoff requires exact-run XML inspection", "inspect_v35_android_test_reports.py StudyForge-android-connected-test-reports.zip" in handoff)
check("Batch 42.75 evidence checklist documents deduplicated retry conflicts", "mixed retry outcomes" in (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text())
check("Batch 42.78/42.79 preserve 205-command inventory and document both sequential CI blockers", "205 unique Python commands" in handoff and "205 unique commands" in build and "52516832348" in handoff and "52526328845" in handoff and "stopped before Gradle" in handoff)

check("Batch 42.76 records 116/116 connected-test evidence", "Deduplicated unique cases" in (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text() and "116 passed" in (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text())
check("Batch 42.76 V3.5 closeout preserves ZIP identity and signing-fingerprint caveats", "Exact Batch 42.76 ZIP-to-commit identity" in (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text() and "fingerprint continuity" in (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text())


check("V3.9 checkpoint specification and source guard are present", (ROOT / "docs/V3_9_ANDROID_REGRESSION_CHECKPOINT.md").is_file() and (ROOT / "tools/verify_v39_regression_checkpoint.py").is_file())
check("V3.9 source guard and single-command collector are wired into CI", "python3 tools/verify_v39_regression_checkpoint.py" in workflow_text and "script: python3 tools/run_v39_connected_tests_and_collect.py" in workflow_text)
check("V3.9 status records the latest instrumentation setup failure and exact-source caveat", "V3.9 status: OPEN — the latest supplied Actions log checked out `62c898d4d84caea21dfcf227861aab40c18d44bb` and reached Android 15 instrumentation, but 15 `StudyDatabaseRuntimeTest` cases failed in shared setup because the instrumentation Context `filesDir` could not be created. The benchmark method did not run, so no marker or Android Room report was produced; the instrumentation package was unavailable to the post-task fallback. Batch 42.86 removes the instrumentation `filesDir` precondition, writes optional report files through the target-app Context, and retains marker-first capture with both-package fallback diagnostics. Exact ZIP-to-commit mapping remains unproven; exact-source runtime validation is required." in (ROOT / "docs/V3_9_ANDROID_REGRESSION_CHECKPOINT.md").read_text())
check("Batch 42.76 full Actions evidence summary is preserved", (ROOT / "evidence/V3_5_workflow_52509671994_summary.md").is_file() and "0565557dae6d380d53cc9b69c2dad32b8a984c3b" in (ROOT / "evidence/V3_5_workflow_52509671994_summary.md").read_text())

for label, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"RESULT: {sum(ok for _, ok in checks)}/{len(checks)} checks passed")
sys.exit(0 if all(ok for _, ok in checks) else 1)


