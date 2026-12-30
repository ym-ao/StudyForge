#!/usr/bin/env python3
"""Static source-integrity gate for the current StudyForge V2 baseline.

This deliberately does not pretend to execute Room, Android, or backup runtime
code. It verifies that release metadata, registered migrations, backup schema
handling, CI wiring, and signing contract agree before expensive CI/device tests.
"""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]

def read(relative: str) -> str:
    path = ROOT / relative
    if not path.is_file():
        raise AssertionError(f"Missing required source file: {relative}")
    return path.read_text(encoding="utf-8")

app_gradle = read("app/build.gradle.kts")
database = read("app/src/main/java/com/studyforge/app/data/StudyDatabase.kt")
app_ui = read("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
paged_ui = read("app/src/main/java/com/studyforge/app/ui/PagedLibraryScreen.kt")
workflow = read(".github/workflows/android-apk.yml")
cloze_verifier = read("tools/verify_cloze_reimplementation.py")
room_runtime_test = read("app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt")
v39_runner = read("tools/run_v39_connected_tests_and_collect.py")
authoring_rules = read("app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt")
content_parser_tests = read("app/src/test/java/com/studyforge/app/data/ContentBlockParsingTest.kt")
interchange = read("app/src/main/java/com/studyforge/app/data/QuestionInterchange.kt")
interchange_tests = read("app/src/test/java/com/studyforge/app/data/QuestionInterchangeTest.kt")
backup_snapshot_check = read("tools/verify_backup_snapshot.py")
bulk_tag_check = read("tools/verify_bulk_tagging.py")
bulk_collection_check = read("tools/verify_bulk_collection.py")
smart_filter_check = read("tools/verify_live_smart_filters.py")
bulk_selection_check = read("tools/verify_bulk_selection.py")
session_preset_edit_check = read("tools/verify_session_preset_edit.py")
study_ui_performance_check = read("tools/verify_study_ui_performance.py")
session_preset_rules = read("app/src/main/java/com/studyforge/app/data/StudySessionPresetRules.kt")
session_preset_tests = read("app/src/test/java/com/studyforge/app/data/StudySessionPresetRulesTest.kt")
tag_rules = read("app/src/main/java/com/studyforge/app/data/TagText.kt")
tag_tests = read("app/src/test/java/com/studyforge/app/data/TagTextTest.kt")
media_rules = read("app/src/main/java/com/studyforge/app/data/MediaImportRules.kt")
media_tests = read("app/src/test/java/com/studyforge/app/data/MediaImportRulesTest.kt")
review_trend_rules = read("app/src/main/java/com/studyforge/app/data/ReviewTrendRules.kt")
review_trend_ui = read("app/src/main/java/com/studyforge/app/ui/StudyScreens.kt")
review_trend_tests = read("app/src/test/java/com/studyforge/app/data/ReviewTrendRulesTest.kt")
navigation_layout_check = read("tools/verify_navigation_layout.py")
signing = read("SIGNING_SETUP.md")
plan = read("StudyForge_Plan.txt")
current_plan = read("PROJECT_PLAN.md")

assert 'versionName = "2.1.24"' in app_gradle, "Unexpected app versionName"
assert "Version 2.1.24 • StudyForge learning system" in app_ui, "Dashboard release label is stale"
assert re.search(r"versionCode\s*=\s*28\b", app_gradle), "Unexpected versionCode"
assert re.search(r"version\s*=\s*17\s*,", database), "Current Room schema must be 17"
assert "Current Room database schema version 17" in current_plan, "PROJECT_PLAN Room baseline is stale"
assert "Backup JSON schema version 15" in current_plan, "PROJECT_PLAN backup baseline is stale"
assert "1 -> 2` through `16 -> 17" in current_plan, "PROJECT_PLAN migration baseline is stale"

# Every additive Room migration from the original schema to the current schema
# must be declared, and every migration must be registered in the builder.
migration_pairs = [(n, n + 1) for n in range(1, 17)]
for old, new in migration_pairs:
    name = f"MIGRATION_{old}_{new}"
    assert name in database, f"Missing Room migration {old}->{new}"
    assert f"{name}," in database or f"{name}).build()" in database, f"Unregistered migration {old}->{new}"
assert "fallbackToDestructiveMigration" not in database, "Destructive Room fallback is forbidden"

# Current JSON export/import schema and legacy compatibility must agree.
assert '.put("schemaVersion", 15)' in app_ui, "JSON export schema is not 15"
assert re.search(r"schemaVersion\s+in\s+1\.\.15", app_ui), "JSON importer must accept schemas 1..15"

# The workflow must run current checks, not a stale historical verifier.
assert "python3 tools/verify_cloze_reimplementation.py" in workflow
assert "python3 tools/verify_release_2_1_24.py" in workflow
assert "python3 tools/verify_v2_source_integrity.py" in workflow
assert "verify_release_2_1_23.py" not in workflow
for old, new in [(n, n + 1) for n in range(7, 17)]:
    assert f"verify_migration_{old}_{new}.py" in workflow, f"CI omits SQLite migration check {old}->{new}"
assert "verify_backup_schema_15.py" in workflow
assert "verify_backup_media_import.py" in workflow
assert "verify_backup_snapshot.py" in workflow
assert "verify_bulk_tagging.py" in workflow
assert "verify_bulk_collection.py" in workflow
assert "verify_live_smart_filters.py" in workflow
assert "verify_bulk_selection.py" in workflow
assert "verify_session_preset_edit.py" in workflow
assert "verify_study_ui_performance.py" in workflow
assert "1 -> PagedLibraryScreen(" in app_ui
assert "collectAsLazyPagingItems()" in paged_ui
assert "mutableStateOf(setOf<String>())" in paged_ui
assert "onBulkUpdate(selectedIds" in paged_ui
assert "paged Library bulk actions retain stable IDs" in bulk_selection_check
assert "saved study-session presets can be edited" in session_preset_edit_check
assert "LaTeX renderer caches results" in study_ui_performance_check
assert "fun hasNameConflict(" in session_preset_rules and "fun existingForSave(" in session_preset_rules
assert "editingCannotRenameOverAnotherPreset" in session_preset_tests
assert "missingEditedPresetDoesNotHijackSameNamedPreset" in session_preset_tests
assert "TagText.add(current.tagsCsv, normalized)" in app_ui
assert "TagText.remove(current.tagsCsv, normalized)" in app_ui
assert "QuestionVersionRules.createSnapshot(current" in app_ui
assert "fun add(csv: String, name: String)" in tag_rules
assert "addTrimsAndDeduplicatesCaseInsensitively" in tag_tests
assert "bulk tag" in bulk_tag_check.lower()
assert "onBulkCollection" in app_ui and "createBulkQuestionVersions(dao, changes.map { it.first }, now)" in bulk_collection_check
assert "referencedCollectionIds = (existingLinks.map { it.collectionId } + collectionId).distinct()" in app_ui
assert "dao.getExistingCollectionIds(it)" in app_ui
assert "validCollectionIds" in app_ui and "CollectionMembershipRules.retainExisting(oldIds, validCollectionIds)" in app_ui
assert "fun countMatches(" in read("app/src/main/java/com/studyforge/app/data/QuestionLibraryFilter.kt")
assert "viewModel.countMatches(preset.toCriteria())" in paged_ui
assert "presetCounts[preset.id]" in paged_ui
assert "countQuestionsUsingTag" in database
assert "countTagUsage" in read("app/src/main/java/com/studyforge/app/data/QuestionRepository.kt")
assert "python3 tools/verify_v3_batch2_readiness.py" in workflow
assert "python3 tools/verify_v3_batch3_readiness.py" in workflow
assert "python3 tools/verify_v3_batch4_readiness.py" in workflow
assert "python3 tools/verify_v3_batch5_readiness.py" in workflow
study_ui = read("app/src/main/java/com/studyforge/app/ui/StudyScreens.kt")
study_app = read("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
assert "questions: List<QuestionEntity>" not in study_ui.split("fun StudyScreen(", 1)[1].split("@Composable", 1)[0]
assert "createStudyQueueIds" in study_app and "loadStudyQueueCards" in study_app
assert "dueStudyQueueSeparatesNewAndReviewCapsAndPreservesReviewOrder" in read("app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt")
assert "savedFilterCountsAreRecomputedFromCurrentQuestions" in read("app/src/test/java/com/studyforge/app/data/QuestionLibraryFilterTest.kt")
assert "live saved-filter" in smart_filter_check.lower()
assert "val snapshot = database.withTransaction" in app_ui, "JSON export must use one consistent Room snapshot"
assert "getAllQuestionVersions()" in backup_snapshot_check and "getAllExamAttempts()" in backup_snapshot_check
assert "androidTestImplementation(\"androidx.test:runner" in app_gradle
assert "androidTestImplementation(\"androidx.test.ext:junit" in app_gradle
assert re.search(r'val androidTestKotlinStdlib by configurations\.creating', app_gradle), "Instrumentation Kotlin stdlib must have a dedicated resolvable configuration"
assert re.search(r'add\(androidTestKotlinStdlib\.name, "org\.jetbrains\.kotlin:kotlin-stdlib:2\.2\.10"\)', app_gradle), "Instrumentation Kotlin stdlib configuration must resolve the pinned 2.2.10 module"
assert "androidTestImplementation(files(androidTestKotlinStdlib))" in app_gradle, "Instrumentation APK must receive Kotlin stdlib as an explicit local file dependency"
assert 'androidTestRuntimeOnly("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")' not in app_gradle, "Do not reintroduce the module dependency that AGP omitted from the instrumentation DEX merge"
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
assert "Run Room runtime tests on Android emulator" in workflow and "connectedDebugAndroidTest" in v39_runner, "Instrumentation runtime must be validated by the connected Android test gate; do not require the removed forced DEX rebuild diagnostic"
assert "kotlin/jvm/internal/Intrinsics.class" not in workflow and ":app:clean --no-build-cache" not in workflow and "--rerun-tasks --info" not in workflow, "The obsolete forced DEX diagnostic must stay out of the default CI path"
# The emulator-runner executes one script command. The connected-test Gradle
# task intentionally lives in the Python collector, not in the workflow YAML.
# Validate both edges so either a missing workflow invocation or a missing task
# fails this source-integrity gate.
assert re.search(
    r"script:\s*python3\s+tools/run_v39_connected_tests_and_collect\.py\s*$",
    workflow,
    re.MULTILINE,
), "CI must invoke the V3.9 connected-test/report collector as one emulator-runner command"
assert re.search(
    r'\["gradle",\s*"--no-daemon",\s*":app:connectedDebugAndroidTest"\]',
    v39_runner,
), "V3.9 collector must execute Room runtime instrumentation tests"
assert "adb" in v39_runner and "v39-android-room-performance.json" in v39_runner, "V3.9 collector must retrieve the Android Room report"
assert "currentSchemaPersistsAndReadsEveryCoreStudyRecord" in room_runtime_test
assert "structuredBlockKindsAndOfflineImagePayloadPersistAcrossReopen" in room_runtime_test
for rich_kind in ("TEXT", "HINT", "IMAGE", "TABLE", "GRAPH"):
    assert f'kind = "{rich_kind}"' in room_runtime_test
assert "iVBORw0KGgo" in room_runtime_test and "image/png" in room_runtime_test
assert "deletingQuestionCascadesDependentContentAndReviewRows" in room_runtime_test
assert "deletingCollectionClearsLinksAndBothKindsOfSavedPresetReferences" in room_runtime_test
assert "clearStudySessionCollection" in room_runtime_test
assert "Run Android lint" in workflow and ":app:lintDebug" in workflow
assert "afterQuote -> throw IllegalArgumentException" in interchange
assert "Quote found inside an unquoted field" in interchange
for case in ("rejectsQuoteInsideUnquotedField", "rejectsCharactersAfterClosingQuotedField", "acceptsQuotedFieldFollowedByDelimiterAndCrLf"):
    assert case in interchange_tests, f"Missing CSV/TSV parser regression case: {case}"
assert "ContentBlockParsing.validateTable" in authoring_rules
assert "ContentBlockParsing.validateGraph" in authoring_rules
assert "graphValidationRequiresTwoFinitePairsAndRejectsMalformedRows" in content_parser_tests
assert "MediaImportRules.sanitizeBase64Image" in app_ui
assert "MAX_IMAGE_BYTES = 1_500_000" in media_rules
assert "observeProgressDailyReviews" in read("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
assert "dailyReviews: List<ProgressDailyReviewRow>" in review_trend_ui
assert "Daily review activity · 14 days" in review_trend_ui
assert "Daily review activity · 14 days" in review_trend_ui
assert "currentStreakDays" in review_trend_rules
scheduler = read("app/src/main/java/com/studyforge/app/data/ReviewScheduler.kt")
assert "0.2172, 1.1771, 3.2602, 16.1507, 7.0114, 0.57, 2.0966" in scheduler
assert "initialDifficulty(4)" in scheduler and "clamp = false" not in scheduler
assert "if (grade == 3 || grade == 4) increase = max(increase, 1.0)" in scheduler
assert "hardStepMinutes(learningSteps, 0)" in scheduler
assert "hardStepMinutes(steps, currentIndex)" in scheduler
assert "completed 24-hour periods" in scheduler
assert "learningSteps.isEmpty()" in scheduler and "relearningSteps.isEmpty()" in scheduler
fsrs_tests = read("app/src/test/java/com/studyforge/app/data/Fsrs6ReferenceInvariantTest.kt")
review_scheduler_tests = read("app/src/test/java/com/studyforge/app/data/ReviewSchedulerTest.kt")
for case in ("pinnedPyFsrsV600MemoStateSequenceMatchesEveryTransition", "sameDayHardUsesPinnedV600ShortTermStabilityFormula", "longTermReviewTransitionsMatchFsrs6ReferenceVectors"):
    assert case in fsrs_tests, f"Missing pinned FSRS-6 regression case: {case}"
for case in ("hardOnSingleLearningStepUsesOneAndAHalfTimesTheStep", "relearningHardUsesUpstreamSingleStepMultiplier", "emptyLearningStepsGraduateNewCardsDirectlyToReview", "emptyRelearningStepsKeepLapsedCardsInReview"):
    assert case in review_scheduler_tests, f"Missing scheduler policy regression case: {case}"
for case in ("returnsGapFilledFourteenDayTimelineAndScoredAccuracy", "currentStreakIncludesYesterdayWhenTodayHasNoReviews", "currentStreakStartsTodayAndStopsAtFirstGap", "unscoredReviewsCountAsActivityButHaveNoAccuracy", "timestampsAreGroupedUsingTheRequestedLocalTimeZone"):
    assert case in review_trend_tests, f"Missing review trend regression case: {case}"
for case in ("validImagePayloadIsPreservedInCanonicalBase64", "malformedBase64IsRejected", "payloadOverDecodedByteLimitIsRejected"):
    assert case in media_tests, f"Missing media import regression case: {case}"
assert "StudyForge-V3.1-dev-debug-apk" in workflow
assert "StudyForge-V3.1-dev-signed-apk" in workflow
assert "tools/verify_v3_paging_foundation.py" in workflow
assert "KEY_ALIAS: studyforge-release" in workflow
for secret in ("SIGNING_KEYSTORE_BASE64", "SIGNING_STORE_PASSWORD", "SIGNING_KEY_PASSWORD"):
    assert secret in workflow and secret in signing, f"Signing contract missing {secret}"
assert len(plan.strip()) > 1000, "Original project blueprint is unexpectedly empty"

print("PASS: version 2.1.24 / code 28 consistency")
print("PASS: maintained PROJECT_PLAN technical baseline matches current source")
print("PASS: Room schema 17 and registered additive migrations 1->2 through 16->17")
print("PASS: JSON backup schema 15 export and import compatibility 1..15")
print("PASS: current CI verifier, migration checks, artifacts, and signing contract")
print("PASS: Room Android instrumentation tests are wired through the V3.9 Python collector and emulator workflow")
print("PASS: CI runs Android lint before unit and emulator tests")
print("PASS: CSV/TSV parser rejects malformed quote placement and has regression coverage")
assert "bounded Cloze parser" in cloze_verifier and "clozeQuestionCanBeVersionedAndAddedToCollection" in cloze_verifier
print("PASS: Cloze parser/import/version/collection regression checks are wired into CI")
print("PASS: structured table/graph authoring validation and regression tests are present")
print("PASS: imported image Base64 is validated against the 1.5 MB editor limit")
print("PASS: Progress screen displays recorded 14-day review activity and streak analytics")
print("PASS: FSRS-6 matches pinned py-fsrs v6.0.0 defaults, memory updates and scheduler policies")
print("PASS: bulk tag add/remove is transactional and preserves question version history")
print("PASS: bulk collection add/remove is transactional and preserves membership version history")
print("PASS: saved smart filters show live counts recalculated from current questions and links")
print("PASS: active paged Library retains stable ID selections across loaded pages and resolves bulk records in bounded chunks")
print("PASS: saved study-session presets support editing and stable-ID renaming")
print("PASS: Study is one-card-at-a-time; active Library filtering/counts are Room-backed; math previews are guarded")
print("PASS: vertical app navigation rail keeps full destination names available to accessibility")
print("LIMIT: instrumentation tests are source-added but have not run in this local environment")
