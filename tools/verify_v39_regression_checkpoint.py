#!/usr/bin/env python3
"""Guard V3.9 regression scope, protected invariants, and CI evidence capture."""
from pathlib import Path
import hashlib
import json
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
checks: list[tuple[str, bool]] = []

def check(label: str, condition: bool) -> None:
    checks.append((label, bool(condition)))

workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
plan = (ROOT / "StudyForge_Plan.txt").read_bytes()
gradle = (ROOT / "app/build.gradle.kts").read_text()
db = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
formats = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
study_log = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyLogPagedScreenTest.kt").read_text()
fsrs = (ROOT / "app/src/test/java/com/studyforge/app/data/Fsrs6ReferenceInvariantTest.kt").read_text()
scheduler = (ROOT / "app/src/test/java/com/studyforge/app/data/ReviewSchedulerTest.kt").read_text()
benchmark = (ROOT / "tools/benchmark_v3_scalability.py").read_text()
study_log_benchmark = (ROOT / "tools/benchmark_v32_study_log.py").read_text()
checkpoint = ROOT / "docs/V3_9_ANDROID_REGRESSION_CHECKPOINT.md"

check("V3.9 checkpoint specification exists", checkpoint.is_file())
check("app identity remains 2.1.24 / code 28", 'versionCode = 28' in gradle and 'versionName = "2.1.24"' in gradle)
check("production application package identity remains stable", 'applicationId = "com.studyforge.app"' in gradle)
check("instrumentation package identity remains explicit and isolated", 'testApplicationId = "com.studyforge.app.test"' in gradle and 'testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"' in gradle)
check("Room benchmark uses the provisioned target-app Context instead of instrumentation filesDir", 'context = ApplicationProvider.getApplicationContext()' in db and 'context.openFileOutput("v39-android-room-performance.json"' in db and 'InstrumentationRegistry.getInstrumentation().context' not in db and 'reportContext' not in db)
check("original plan checksum is unchanged", hashlib.sha256(plan).hexdigest() == "8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc")
check("Room reopen, editor/version, Exam history and real backup-file round-trip tests remain", all(name in db for name in (
    "advancedQuestionPayloadsAndVersionSnapshotsPersistAcrossRoomReopen",
    "editorUpdatePersistsNewPayloadAndPreviousVersionAcrossRoomReopen",
    "examHistoryItemsJsonRoundTripsAdvancedResponseSnapshots",
    "realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase",
)))
check("Study queue ordering, snapshot, preset and Forgotten recovery regressions remain", all(name in db for name in (
    "studyQueueSnapshotHasStableIdsAndLoadsCardsInSnapshotOrder",
    "studyQueueSnapshotAppliesPresetFiltersAndModeOrderingInDatabase",
    "forgottenRecoverySavedSessionPersistsAcrossRoomReopenAndRestoresFilters",
    "openingForgottenQueueDoesNotChangeReviewOrSchedulingMetadata",
)))
check("FSRS reference vectors and scheduler transition tests remain", "longTermReviewTransitionsMatchFsrs6ReferenceVectors" in fsrs and "fsrs6UsesCompletedTwentyFourHourPeriodsNotCalendarMidnights" in scheduler)
check("question-format Study/Practice regression matrix retains core formats", all(name in formats for name in (
    "mcqPracticeChecksAnIncorrectChoiceAndRevealsTheCorrectAnswer",
    "trueFalsePracticeSubmitsAnIncorrectChoiceAndRevealsTheCorrectAnswer",
    "multiSelectPracticeChecksTheCompleteSelectedSet",
    "clozePracticeRevealsTheDeletedAnswer",
    "matchingPracticeSubmitsSelectedPairsAndReportsIncorrectMapping",
    "orderingPracticeMovesItemsAndSubmitsTheCorrectSequence",
    "multipartPracticeRevealsEveryPartAnswerAndExplanation",
    "derivationPracticeChecksAnswersRevealsHintsAndCompletesEveryStep",
    "imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback",
)))
check("Study Log keyset paging and UI interaction regression remain", "productionScreenLoadsFiftyRowsThenContinuesTheKeysetPage" in study_log and "studyLogInvestigationTimelinePreservesChronologyAndResolutionCounts" in formats)
check("Android Room 10k/50k performance instrumentation is present", "v39AndroidRoomPerformanceRunsDeterministicTenAndFiftyThousandRowWorkloads" in db and "measureV39AndroidQuery" in db and "listOf(10_000, 50_000)" in db)
check("Android Room benchmark records p50/p95, PSS, database pages, query plans and exact-once export", all(token in db for token in ("median_ms", "p95_ms", "pss_delta_kb", "page_count", "rows_exported", "unique_ids", "EXPLAIN QUERY PLAN", "query_plans")))
check("Android Room benchmark does not hard-fail on an unprovisioned instrumentation filesDir", 'reportContext.filesDir.mkdirs()' not in db and 'Unable to create instrumentation report directory' not in db and 'context.openFileOutput("v39-android-room-performance.json"' in db)
check("Android Room benchmark clears stale target-app output and persists a partial report after each dataset", 'context.deleteFile("v39-android-room-performance.json")' in db and 'context.openFileOutput("v39-android-room-performance.json"' in db and "report.put(\"datasets\", datasets)" in db)
check("CI runs V3.9 checkpoint source guard", "python3 tools/verify_v39_regression_checkpoint.py" in workflow)
collector = ROOT / "tools/run_v39_connected_tests_and_collect.py"
collector_text = collector.read_text() if collector.is_file() else ""
check("Android Room benchmark emits compact JSON for CI capture", 'Log.i("StudyForgeV39", reportMarker)' in db and 'println(reportMarker)' in db and 'marker = "V39_ANDROID_ROOM_PERFORMANCE_JSON="' in collector_text)
for task in (":app:lintDebug", ":app:testDebugUnitTest", ":app:assembleDebug", ":app:assembleRelease"):
    check(f"CI retains {task} gate", task in workflow)
check("CI connected-test gate remains in the V3.9 runner helper", ":app:connectedDebugAndroidTest" in collector_text)
check("10k/50k synthetic library benchmark remains explicitly host-only", "default=[10_000, 50_000]" in benchmark and "not Android Room/device measurements" in benchmark)
check("Study Log benchmark remains explicitly host-only", "performance certification" in study_log_benchmark and "host-only evidence" in study_log_benchmark)
local_benchmarks = ROOT / "evidence/V3_9_host_benchmarks_local.json"
try:
    local_data = json.loads(local_benchmarks.read_text())
    local_benchmark_valid = (
        "not Android Room or device performance" in local_data.get("evidence_type", "")
        and {10_000, 50_000} <= {
            item.get("questions", item.get("rows"))
            for result in local_data.get("results", {}).values()
            for item in result.get("results", [])
        }
    )
except (OSError, ValueError, AttributeError, TypeError):
    local_benchmark_valid = False
check("fresh local host benchmark JSON records both 10k/50k datasets with explicit scope", local_benchmark_valid)
check("CI captures host and Android Room benchmark JSON outputs", all(name in workflow for name in ("studyforge-v39-benchmarks/library-study-queue.json", "studyforge-v39-benchmarks/study-log.json")) and "android-room-performance.json" in collector_text and "v39-android-room-performance.json" in collector_text)
check("CI uses one Python command for connected tests and report collection", "script: python3 tools/run_v39_connected_tests_and_collect.py" in workflow and "if adb shell" not in workflow)
check("V3.9 collector captures benchmark JSON from instrumentation output before APK cleanup", all(token in collector_text for token in ("stdout=subprocess.PIPE", "stderr=subprocess.STDOUT", "V39_ANDROID_ROOM_PERFORMANCE_JSON=", "adb", "logcat", "StudyForgeV39:I", "json.loads(marker_lines[-1])")))
check("V3.9 collector checks target and instrumentation package fallbacks with diagnostics", all(token in collector_text for token in ("run-as", "com.studyforge.app", "com.studyforge.app.test", "packages =", "pwd", "absolute_report", "ls", "pm", "list", "packages", "prefix=")))
check("V3.9 collector accepts a UTF-8 BOM while preserving strict JSON and dataset validation", '"utf-8-sig"' in collector_text and "json.loads(raw)" in collector_text)
check("V3.9 collector validates 10k/50k exact-once exports and p50/p95 before successful completion", all(token in collector_text for token in ("[10_000, 50_000]", "rows_exported", "unique_ids", "median_ms", "p95_ms", "require_complete=(test_status == 0)")))
check("CI uploads V3.9 benchmark and JVM/lint evidence", "StudyForge-V3.9-regression-evidence" in workflow and "app/build/test-results/testDebugUnitTest" in workflow and "app/build/reports/lint-results-debug.html" in workflow)
check("CI connected-test XML artifact upload remains present", "StudyForge-android-connected-test-reports" in workflow)
legacy_acceptance = (ROOT / "tools/verify_v3_final_acceptance.py").read_text()
check("legacy V3 acceptance guard follows workflow-to-collector-to-Gradle instrumentation wiring", all(token in legacy_acceptance for token in ("run_v39_connected_tests_and_collect.py", ":app:connectedDebugAndroidTest", "CI routes emulator instrumentation through the V3.9 collector to Gradle")))
check("V3.10 remains the only physical-device acceptance milestone", "V3.10" in checkpoint.read_text() and "physical-device" in checkpoint.read_text().lower())
check("V3.9 remains open after instrumentation setup failure and exact-source uncertainty", "V3.9 status: OPEN — the latest supplied Actions log checked out `62c898d4d84caea21dfcf227861aab40c18d44bb` and reached Android 15 instrumentation, but 15 `StudyDatabaseRuntimeTest` cases failed in shared setup because the instrumentation Context `filesDir` could not be created. The benchmark method did not run, so no marker or Android Room report was produced; the instrumentation package was unavailable to the post-task fallback. Batch 42.86 removes the instrumentation `filesDir` precondition, writes optional report files through the target-app Context, and retains marker-first capture with both-package fallback diagnostics. Exact ZIP-to-commit mapping remains unproven; exact-source runtime validation is required." in checkpoint.read_text())

for label, passed in checks:
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"RESULT: {sum(p for _, p in checks)}/{len(checks)} checks passed")
sys.exit(0 if all(p for _, p in checks) else 1)
