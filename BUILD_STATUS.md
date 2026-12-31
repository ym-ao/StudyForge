# Build and verification status — V3.10 Batch 43.10 (2026-12-31)
## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

- GitHub Actions run `52956894754`: user-reported **success**, with build duration **5m27s**. The run confirms the corrected Batch 43.10 source passed the reported CI build. Individual test counts, APK artifact details, signing evidence and physical-device results are not inferred from the short result message.
- The archive-independence guard scans only Python verifier commands actually invoked by `.github/workflows/android-apk.yml`; its actionable diagnostics and synthetic positive/negative probes remain.
- Local static checks: architecture 13/13; current-handoff consistency 179/179; retry handoff regressions 4/4; retry diagnostics 8/8; Batch 43.07 optimization 10/10; CI inventory 4/4 (207 unique commands); changed Python compilation passed.
- Raw historical build logs and archived CI bundles have been removed from this clean delivery. Concise Markdown reviews and benchmark JSON remain. The latest CI result is summarized in `evidence/V3_10_CI_run_52956894754_review.md`.
- No app version, Room schema, backup schema, FSRS/scheduling, package/signing identity or protected original plan changes.

## V3.10 Batch 43.09 — self-excluding archive-identity guard (2026-12-31)

- Supplied Actions log failed at the CI architecture static guard (11/12): the guard scanned its own source and matched its own marker definitions.
- Corrected the guard to exclude only itself; all other Python source verifiers remain scanned. Added synthetic regression probes.
- Local checks passed: CI architecture 13/13; current handoff 179/179; retry regression 4/4; retry diagnostics 8/8; CI inventory 4/4 (207 unique commands); V2 source-integrity; Batch 43.07 optimization 10/10; changed Python compilation. This is not a full execution of all 207 workflow commands.
- This ZIP has not yet been validated by GitHub Actions. No Gradle, Android connected-test, APK or signing result is claimed for this batch.

## V3.10 Batch 43.08 — permanent archive-independent CI source guards (2026-12-31)

- Removed hardcoded ZIP identity from historical retry and current-handoff source verifiers. The current batch marker is now parsed from the handoff heading rather than duplicated in a Python constant.
- Added an architecture-level regression check prohibiting ZIP/archive filename coupling in `tools/verify_*.py`.
- Corrected the retry verifier workflow step so both scripts execute independently.
- Updated the legacy V2 source-integrity guard to validate the connected-test runtime gate instead of requiring the removed forced DEX rebuild.
- Preserved protected app-version/schema/signing checks and all runtime test gates.
- Static checks are not a substitute for a fresh GitHub Actions run.

## V3.10 Batch 43.07 — CI build-time optimization (2026-12-31)

- Starting source: cumulative Batch 43.05 ZIP. Latest supplied successful Actions log archive `logs_142838680132.zip`, SHA-256 `5bdfbddbc08481dcf43b7b3972de102e7f2a693353d59307cdb031a43e7ea85b`, preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`; extracted `0_build.txt` SHA-256 `a619be25f6035ccb3e2a51489084c439c385eeeb1e920f0aae7666a5681f2fa8`.
- The supplied run checked out commit `081eef2d8ae37b161f172a2939e40bce2711315f`. It completed 117/117 Android 15 connected tests, lint, JVM unit tests, debug APK assembly and signed release APK assembly. Room benchmark evidence contained both 10,000 and 50,000 datasets.
- Measured expensive diagnostic: the pre-emulator `:app:clean --no-build-cache` plus forced `:app:assembleDebug :app:assembleDebugAndroidTest --no-build-cache --rerun-tasks --info` took about 1m42s Gradle build time (roughly 2m15s wall time including daemon/startup and surrounding checks). It was originally added to investigate Kotlin `Intrinsics` packaging. The successful connected suite itself now exercises the instrumentation runtime; the diagnostic's own output also confirmed `Intrinsics` in the instrumentation APK.
- Removed only that redundant forced clean/rebuild DEX diagnostic from the default CI path. Kept the Android 15 connected suite (all 117 tests), lint, JVM tests, debug APK build/upload, conditional signed release APK build/upload, Room 10k/50k evidence collection, and Gradle enhanced caching.
- Added `verify_batch_43_07_ci_optimization.py` with 10 checks guarding the optimization and retained gates. Updated current-handoff verifier to reject reintroduction of the forced clean/rebuild and require the connected runtime gate.
- No Android runtime tests were deleted or weakened. No Gradle version upgrade, parallel emulator execution, or signing-path change was made.
- Expected saving is approximately 1–2 minutes, subject to runner variance. This is a source/workflow change only: the optimized workflow has not yet run in CI. Do not claim a measured post-change speedup or fresh APK build until the exact Batch 43.07 source completes GitHub Actions.
- V3.9 remains open for exact-source acceptance of this new workflow. User-reported full format testing is recorded separately and does not replace CI evidence.

## V3.10 Batch 43.07 — CI build-time optimization (2026-12-31)

- Starting source: cumulative Batch 43.05 ZIP. Latest supplied successful Actions log archive `logs_142838680132.zip`, SHA-256 `5bdfbddbc08481dcf43b7b3972de102e7f2a693353d59307cdb031a43e7ea85b`, preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`; extracted `0_build.txt` SHA-256 `a619be25f6035ccb3e2a51489084c439c385eeeb1e920f0aae7666a5681f2fa8`.
- The supplied run checked out commit `081eef2d8ae37b161f172a2939e40bce2711315f`. It completed 117/117 Android 15 connected tests, lint, JVM unit tests, debug APK assembly and signed release APK assembly. Room benchmark evidence contained both 10,000 and 50,000 datasets.
- Measured expensive diagnostic: the pre-emulator `:app:clean --no-build-cache` plus forced `:app:assembleDebug :app:assembleDebugAndroidTest --no-build-cache --rerun-tasks --info` took about 1m42s Gradle build time (roughly 2m15s wall time including daemon/startup and surrounding checks). It was originally added to investigate Kotlin `Intrinsics` packaging. The successful connected suite itself now exercises the instrumentation runtime; the diagnostic's own output also confirmed `Intrinsics` in the instrumentation APK.
- Removed only that redundant forced clean/rebuild DEX diagnostic from the default CI path. Kept the Android 15 connected suite (all 117 tests), lint, JVM tests, debug APK build/upload, conditional signed release APK build/upload, Room 10k/50k evidence collection, and Gradle enhanced caching.
- Added `verify_batch_43_07_ci_optimization.py` with 10 checks guarding the optimization and retained gates. Updated current-handoff verifier to reject reintroduction of the forced clean/rebuild and require the connected runtime gate.
- No Android runtime tests were deleted or weakened. No Gradle version upgrade, parallel emulator execution, or signing-path change was made.
- Expected saving is approximately 1–2 minutes, subject to runner variance. This is a source/workflow change only: the optimized workflow has not yet run in CI. Do not claim a measured post-change speedup or fresh APK build until the exact Batch 43.07 source completes GitHub Actions.
- V3.9 remains open for exact-source acceptance of this new workflow. User-reported full format testing is recorded separately and does not replace CI evidence.

- Latest supplied Actions log archive: `logs_142801156872.zip`, SHA-256 `d519cf9932fd4c2dd8692cc4ac57f27b387f6d81a35bc19cd1ad52054fe8004a`; preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`.
- CI run checked out commit `977127e494e22f8a3172dbc77b9784070563a6da`. Android 15 connected suite ran 117 tests: 116 passed, 1 failed in `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry` with a generic 10-second Compose timeout. The uploaded archive did not include the XML test report or a stack frame identifying which wait failed. Do not infer a production UI defect from this evidence.
- Updated the focused Compose regression to exercise the actual Flashcard answer while optional content is pending; capture the expected `LOAD_ERROR`; name each asynchronous checkpoint (loader start, failure recorded, retry affordance, second attempt, successful content); and include attempt/failure state plus a recursive semantics snapshot in timeout diagnostics.
- Preserved the controlled first-failure gate and strict success checks: the retry must load the supplemental block, remove the retry affordance, preserve the revealed answer, and result in exactly two loader attempts.
- Added `verify_batch_43_05_retry_diagnostics.py` and registered it in CI. Updated the current-handoff verifier and Batch 43.04 regression guard for the new test contract and exact Batch 43.05 ZIP identity.
- No production StudyScreen change was made: the available log does not establish that the production retry UI is defective. No runtime tests were deleted; the 116 passing connected tests and migration/backup coverage remain intact.
- The supplied run measured lint 43s, JVM unit tests 12s, and connected Android tests 3m18s. Instrumentation APK verification/build was about 2m11s. This is cached CI timing, not proof of a faster future build. The 205 existing Python verifier commands remain; this batch adds one focused guard.
- Local source/static checks can be run for this batch, but Android/Kotlin compilation, JVM execution on this changed source, emulator execution, APK assembly, signing continuity and physical-device acceptance are **not yet verified**. V3.9 remains OPEN pending a successful exact-source CI run; V3.10 physical-device acceptance remains pending.

# Build and verification status — V3.10 Batch 43.04 (2026-12-30)

## V3.10 Batch 43.04 — CI verifier repair and test-suite review (2026-12-30)

- Latest supplied Actions run: `52794650073`; checkout `e6e4db6e2783ea9b6d86f395497e4f259a2c165e`.
- Exact supplied log is preserved at `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 `e5be22febad0b624eec397e69f3d1bd99449d7c20925feff19d1235393571911`).
- CI reached the static verifier stage. The V3.9 checkpoint passed **36/36**. The final V3 acceptance verifier failed **2/179**: stale current ZIP identity and an obsolete optional-content retry assertion that still expected the old message-only `waitUntil` implementation.
- Corrected the handoff verifier's batch/ZIP identity to this cumulative delivery and updated the retry regression assertion to verify the current `CompletableDeferred` handshake, explicit failure release, retry disappearance, and exactly two loader attempts.
- Added `verify_batch_43_04_regressions.py` and registered it in CI to prevent either stale-verifier regression.
- Test-suite review: retained functional JVM and Android connected tests, migration/backup contracts, and current V3.9 coverage. Removed no runtime regression tests because the supplied log contains no evidence that any are redundant or safe to delete. The stale historical source assertion was replaced, not kept as a duplicate.
- Build-time note: this run stopped before Gradle tasks; therefore it provides no measured Gradle/build duration. CI still has 205 pre-existing Python verifier commands; this batch adds one small guard. We did not weaken Android test coverage or remove migrations/backup checks to chase an unmeasured runtime.
- No Android connected-test, Room benchmark, APK, signing, or physical-device result is claimed for Batch 43.04. V3.9 remains OPEN pending exact-source CI evidence; V3.10 physical-device acceptance remains pending.

Batch 42.86: removed the instrumentation Context.filesDir setup precondition after Actions checkout 62c898d4d84caea21dfcf227861aab40c18d44bb showed 15 StudyDatabaseRuntimeTest cases aborting in @Before. The benchmark now writes optional report files through the target-app Context and keeps marker-first collection with both-package fallback diagnostics. Exact ZIP-to-commit mapping is unproven; V3.9 remains OPEN.

- Actions run `52593057104`, checkout commit `21f86b66f2939c57fb34bdd1853322350558eddd`: CI source checks reached `verify_current_handoff_consistency.py` and failed only one of 179 assertions.
- Confirmed mismatch: the verifier expected a batch label after `Current source ZIP:**`; the handoff stores a concrete ZIP filename in backticks. Updated the verifier to compare the exact current ZIP filename.
- The run stopped before Android Gradle stages. The V3.9 evidence artifact was 1,175 bytes and did not establish Room JSON, connected-test XML, JVM/lint or APK outputs. No Android test or build result is claimed.
- V3.9 remains OPEN; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.83 — V3.9 instrumentation-sandbox report collection fix (2026-12-29)

- Actions run `52544040201`, checkout commit `704c8eed464668d69625841c1799bdafec2508d2`: Android 15 connected tests passed **117/117**, zero skipped/failed; Gradle connected-test task reported `BUILD SUCCESSFUL`.
- Batch 42.82's collector failed at sandbox resolution with `run-as: unknown package: com.studyforge.app`. The run's merged instrumentation manifest identifies `com.studyforge.app.test` as the test APK package and `com.studyforge.app` as its target.
- Moved benchmark-report writes to `InstrumentationRegistry.getInstrumentation().context`, explicitly fixed `testApplicationId` to `com.studyforge.app.test`, and changed the collector to read that instrumentation-private file. Added installed-package diagnostics for the missing-package case.
- Exact supplied log is preserved in `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 `637a870ec53d6cc0b99986b7bc4e71f6168b0548b71383b5f293c9fe200bcb2f`) with review in `evidence/V3_9_run_52544040201_review.md`. Local checks are source/static only; Android Kotlin compilation, instrumentation rerun, report collection, JVM/lint/APK/release/signing stages have not been run for Batch 42.83. **V3.9 remains OPEN** until exact-source CI validates both Android Room datasets and remaining gates. V3.10 remains physical-device acceptance.

# Build and verification status — V3.2 Batch 42.84 (2026-12-29)

## V3.2 Batch 42.81 — legacy CI verifier follows V3.9 collector (2026-12-29)

- Actions run `52534457533` checked out `503f13c59babbeb67508de534e127871a0ccad50`. V3.5 source guard passed 12/12 and V3.9 source guard passed 29/29.
- Root cause: `verify_v3_final_acceptance.py` still required `:app:connectedDebugAndroidTest` in workflow YAML. The current workflow delegates this task to `run_v39_connected_tests_and_collect.py`; the stale literal-path assertion rejected the valid workflow → collector → Gradle chain.
- Fixed the legacy guard and added a V3.9 regression assertion. No production Kotlin, schema, version, package/signing, FSRS/scheduling or original plan changes.
- The run stopped before Gradle; no new Android connected-test, Room benchmark, APK or signing result is claimed. V3.9 remains OPEN; V3.10 remains physical-device acceptance.

## Batch 42.80 — V3.5 evidence-guard path correction

- Inspected the supplied Actions log; checkout commit `43e2491cd51e278435353b69b57d0241cdb8da95`. V3.5 report-inspector guard passed 8/8. V3.5 integration guard failed 11/12 because it looked for historical Batch 42.78 in `PROJECT_PLAN.md`, while the authoritative historical entry is in `VERSION_3_DELIVERY_PLAN.md`.
- Corrected `tools/verify_v35_integration_completion.py` to check the delivery-plan history and preserve the Batch 42.76 handoff/evidence requirements. Added a regression-prevention note to `COMMON_BUGS.md`.
- **No Gradle build results were detected.** The connected-test artifact paths and V3.9 evidence paths contained no files. This run did not execute or verify connected tests, Room benchmarks, lint, JVM tests, debug/release APKs or signing.
- Local source validation is not Android runtime evidence. V3.9 remains OPEN; V3.10 remains physical-device acceptance.

# Build and verification status — V3.2 Batch 42.82 (2026-12-29)

## Batch 42.80 — V3.5 evidence-guard path correction

- Fixed `tools/verify_v2_source_integrity.py`: it now verifies that the emulator workflow invokes `tools/run_v39_connected_tests_and_collect.py` as one script command, and that the helper invokes Gradle `:app:connectedDebugAndroidTest` and retrieves the app-private Room JSON.
- Root cause in run `52526328845`: the old verifier required the Gradle task name to appear literally in `.github/workflows/android-apk.yml`, although Batch 42.78 deliberately moved it into the Python collector. The stale assertion stopped CI before Gradle tests or APK tasks ran.
- Local source-integrity verifier now passes. This is static source validation only; it does not establish Android runtime success.
- **V3.9 remains OPEN** pending a fresh exact-source GitHub Actions run, inspection of the 10k/50k Android Room JSON, connected-test reports, standalone APK/release evidence and trusted signing-fingerprint continuity. V3.10 remains physical-device acceptance.

## Batch 42.80 — V3.5 evidence-guard path correction

- Added V3.9 checkpoint specification and CI-wired regression readiness guard. Added one Android Room instrumentation test for deterministic 10k/50k Question + Study Log datasets, p50/p95 query timings, export parity, SQLite page metadata and process PSS (expected connected-test suite total 117).
- Added CI capture/upload of the library/queue and Study Log 10k/50k host benchmark JSON, JVM XML, lint HTML, APK outputs, and release-certificate SHA-256 fingerprint when signing is configured.
- Prior Batch 42.76 workflow run `52509671994` checked out commit `0565557dae6d380d53cc9b69c2dad32b8a984c3b`; full evidence is recorded in `evidence/V3_5_workflow_52509671994_summary.md`. Lint passed; `:app:testDebugUnitTest` passed with `FROM-CACHE`; Android 15 connected tests passed 116/116; debug APK and signed release APK built and uploaded.
- Fresh local host benchmark outputs are preserved in `evidence/V3_9_host_benchmarks_local.json` (SHA-256 `892ed367cf29b0018d88f596c78ca9c9838d9e6df8dc39970a0f631a2a65b07a`); they are not Android measurements.
- CI verifier inventory now contains **205 unique commands**; this is an inventory result, not a claim that all commands were executed locally.
- The log does not establish byte-identical ZIP-to-commit identity or release certificate continuity against a trusted prior release. No JVM XML was included.
- Host SQLite 10k/50k benchmarks are functional/scalability evidence only. A deterministic Android Room 10k/50k instrumentation workload now records p50/p95 queries, export parity, SQLite page metadata and process PSS; its exact-run output remains pending. Compose UI frame/jank profiling remains open.
- V3.9 for Batch 42.77 has not yet run in GitHub Actions. Local Gradle/Android/ADB is unavailable. Physical-device acceptance remains V3.10.
- Protected app 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, FSRS/scheduling, offline-first behavior and original plan checksum remain unchanged.


- Reviewed Actions run `52516832348`, checkout commit `4d78c88bc3307bfd5a593824973067e26062ff86`.
- V3.9 source guard passed 27/27; CI inventory reported 205 unique Python commands; `:app:lintDebug` succeeded; `:app:testDebugUnitTest` succeeded with `FROM-CACHE`; instrumentation packaging and Kotlin runtime DEX checks completed.
- Android 15 connected tests finished **117/117, 0 skipped, 0 failed**. The connected-test task reported `BUILD SUCCESSFUL in 2m 30s`.
- The emulator action then failed in the multiline benchmark-report collection block (`expecting "fi"`). The connected-test result remains valid, but the Android Room JSON was not confirmed in the evidence artifact. Do not treat the benchmark as inspected or passed.
- Batch 42.78 replaces the multiline block with `tools/run_v39_connected_tests_and_collect.py`, which validates both 10k/50k datasets and exact-once export parity. The helper and YAML were syntax/source checked locally; Android CI must execute this exact batch.
- The shell failure prevented later standalone debug/release APK and signing steps. No standalone APK or signing continuity is claimed for run 52516832348. Physical-device acceptance remains V3.10.
- **V3.9 status: OPEN — 117/117 connected tests passed; benchmark report collection failed.**


## Batch 42.76 verification

- Supplied Android 15 connected-test report inspected with the repository's deduplicating report inspector: **116 unique cases, 116 passed, 0 failed, 0 errors, 0 skipped, 0 conflicts**, 0 duplicate records and 0 XML parse errors.
- Category breakdown: Room/database **44/44**; Compose question formats/Study **71/71**; Study Log/navigation **1/1**.
- Required real JSON backup-file round-trip, advanced payload Room reopen, editor/version reopen, Exam-history snapshot round-trip and Image Occlusion submission/per-region feedback tests are present and passed.
- Report timestamp: `2026-12-29T10:08:46`; device `emulator-5554 - 15`. Artifact SHA-256: `9e4a1ffcea987e718fd3fcb21ddc7c9bd16c4c8bde930fad19ab66818b1d8954`.
- Added `tools/verify_v35_integration_completion.py` and wired it into CI. This guards evidence completeness and prevents connected-test evidence from being mistaken for full-workflow acceptance.
- **Not independently verified from supplied artifacts:** exact Git commit/source ZIP relationship; full workflow log/run ID; complete static-stage run; JVM test XML; lint report; APK artifacts; benchmark output; signing-certificate continuity. No claims are made for these gates.
- CI Python verifier inventory after adding the Batch 42.76 evidence guard: **204 unique commands**; inventory guard passed 4/4. This is an inventory result, not a completed 204-command local execution sweep.
- V3.5 connected-test gate is satisfied; overall V3.5 acceptance remains conditional. No local Android Gradle/Kotlin build is claimed. No physical-device testing is claimed; V3.10 remains the physical-device checkpoint.
- Protected app 2.1.24/code 28, Room 17, backup schema 15, signing/package identity, FSRS/scheduling, offline-first behavior and original plan checksum remain unchanged.

## Batch 42.74 source and CI status

- Batch 42.73 GitHub Actions: Python/static source gates passed; Kotlin/test compilation, lint, JVM tests and debug APK assembly passed; Android 15 connected tests: **115/116**.
- Sole failure in the current workflow log: `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`. The test entered `Wrong label` and `Cell membrane`; after the semantics `performClick()` attempt, the button and editable fields remained visible and feedback did not appear.
- The separately uploaded `StudyForge-android-connected-test-reports.zip` is from an earlier run (XML timestamp 08:43:03Z); the current workflow log starts 08:55:19Z. Do not use that stale XML/logcat as Batch 42.73 evidence.
- Batch 42.74 changes the test to `performScrollTo()` followed by a real pointer tap on the enabled Check labels Button, retaining feedback and region-level assertions. `verify_study_format_rendering.py`: **58/58** locally.
- Local Android Gradle/Kotlin/emulator execution is unavailable. Batch 42.74 compilation, APK assembly and connected-test results are pending its exact GitHub Actions run. Physical-device acceptance remains deferred to V3.10.

## Historical Batch 42.72 and Batch 42.73 records

- Batch 42.72 exact CI evidence: source/static gates passed; `:app:lintDebug`, `:app:testDebugUnitTest`, Kotlin compilation, `:app:assembleDebug` and `:app:assembleDebugAndroidTest` passed. Android 15 started 116 connected tests and completed 115 pass / 1 fail.
- Sole connected-test failure: `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, timeout at `study-options trigger expanded state`; the semantics snapshot still showed `Collapsed`. Report artifact: workflow `52482826389`, artifact `18127459461`.
- Batch 42.73 source correction: Compose instrumentation now hosts `StudyScreen` inside the same `Column(Modifier.fillMaxSize())` used by `StudyForgeApp`, both in the shared review helper and direct Numerical Practice test. The existing pointer tap and all menu/answer/grading assertions remain.
- Batch 42.73 local source checks: Image Occlusion core **31/31**, per-region feedback **21/21**, geometry **11/11**, workspace **25/25**, Study format rendering **57/57**, canonical routing **9/9**, backup schema compatibility **30/30**, handoff consistency **168/168**, CI inventory **4/4 (202 unique commands)**, CI architecture **9/9**, and Python `compileall` passed.
- Local Gradle/Android execution is unavailable in this environment. Batch 42.73 Android-test Kotlin compilation, APK assembly and connected-test results are **pending**; do not treat the source-level host correction as runtime closure.
- A full local attempt to execute all 202 CI Python verifiers exceeded the available command time limit at verifier 25 (`verify_v32_backup_restore_scoped_relationship_ids.py`); the first 24 completed and passed. The inventory/architecture guards passed, but a full local 202-command sweep is **not claimed**. Batch 42.72 GitHub Actions had already passed the CI static gates for its exact source.

## Historical Image Occlusion workspace implementation baseline

- Added a first-class `Image Occlusion` app destination (separate from Review and Numerical Practice) with a dedicated full-screen workspace.
- Workspace supports loading the existing Image Occlusion question records, search across prompt/subject/chapter/topic/tags, subject and chapter filters, Draft/Ready grouping, region-count summaries, retry on bounded-load failure, and direct open/edit routing.
- `Create Image Occlusion card` opens the existing Question Editor with Image Occlusion preselected. Editing reuses the same editor and existing embedded-image, accessibility-description, region-validation and overlap-preview workflow.
- Existing Image Occlusion question data, grading, exam-history and backup paths are reused. No new table, schema, backup format, scheduler or parallel review engine was introduced. `Start Image Occlusion practice` enters the existing Study queue in Practice mode with an Image Occlusion-only question-type filter; the learner can return to the workspace. Existing Practice-mode no-schedule semantics remain unchanged. The workspace explicitly routes actual reviews through the existing Study queue / FSRS scheduling path.
- Added Compose instrumentation coverage for workspace listing and create/edit callbacks. Fixed the Batch 42.68 test compile blocker by importing the Compose test `click` touch-injection extension used by `performTouchInput { click() }`.
- Historical Batch 42.72 baseline checks included Image Occlusion core **31/31**, feedback **21/21**, geometry **11/11**, format rendering **54/54**, workspace **24/24**, handoff consistency **168/168**, CI inventory **4/4 (202 commands)** and architecture **9/9**. Batch 42.73 current check totals are recorded above. `StudyForge_Plan.txt` retains its protected SHA-256. No Gradle wrapper, installed Gradle executable or Android SDK is available in this environment; Android/Kotlin compilation, APK assembly and emulator runtime for Batch 42.73 remain pending. Run exact Batch 42.73 CI. Physical-device acceptance remains deferred to V3.10.

- Batch 42.71 GitHub Actions reached the current-handoff consistency verifier and failed **162/168** checks. All six failures were stale current-batch metadata: the verifier constant remained Batch 42.69 and the handoff lacked the expected exact current ZIP marker; the other five current document markers were out of sync with the verifier target.
- Batch 42.72 corrected the documentation verifier and then completed compilation/APK assembly; its connected Android 15 run is 115/116. Batch 42.73 addresses the test-host layout mismatch; fresh runtime verification is pending.
- This batch changes documentation and static-verifier metadata only. App version 2.1.24/versionCode 28, Room schema 17, backup schema 15, signing, FSRS and scheduling remain unchanged.

## V3.2 Batch 42.71 — repair Image Occlusion workspace test fixture (2026-12-29)

- Inspected the exact uploaded Batch 42.70 CI log. All preceding Python/source-verifier gates passed and the main debug app assembly completed, but `:app:compileDebugAndroidTestKotlin` failed at `StudyQuestionFormatRenderingTest.kt:2062:17` because the workspace test's `QuestionEntity` constructor omitted its required `answer` argument.
- Fixed the test fixture by supplying `ImageOcclusionRules.encodeResponse` with the matching R1/R2 region labels. This aligns it with the production entity contract and existing Image Occlusion test fixtures; no production behavior or schema changed.
- Strengthened `verify_v32_image_occlusion_workspace.py` to require the encoded answer payload in the workspace fixture.
- Android/Kotlin compilation, instrumentation execution, APK assembly for this exact source, emulator runtime and physical-device acceptance remain unverified until fresh CI. Physical-device acceptance remains deferred to V3.10.

## V3.2 Batch 42.68 — prior CI evidence (2026-12-23)


- Batch 42.67 exact CI run `51166852321` / commit `706c1395e8932f8c9e4548368e05b18a845bc502`: source-verifier gates passed; app and instrumentation APKs compiled/packaged; Android 15 ran 114 connected tests, 113 passed and 1 failed.
- Sole failure: `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, timeout at the Study options trigger Expanded-state checkpoint; captured state remained `Collapsed`.
- Batch 42.68 uses a pointer tap (`performTouchInput { click() }`) on the unmerged tagged trigger. The Expanded-state, popup, Practice-item and grading assertions remain. Root cause remains unknown.
- Focused local verification: Image Occlusion feedback **21/21**, Study format rendering **54/54**, handoff consistency **165/165**, question-version identity **22/22**, and Python `compileall` passed. The full 201-command sweep was not run to completion and is not claimed.
- Fresh GitHub Actions must run the exact Batch 42.68 ZIP; Android runtime success is not established. Physical-device acceptance remains deferred to V3.10.

## V3.2 Batch 42.66 — make Image Occlusion Practice verifier argument-tolerant (2026-12-23)

- Inspected the supplied Batch 42.65 CI log. The repository-wide handoff-consistency verifier passed **165/165** checks, but the CI-wired Image Occlusion feedback source verifier stopped at **20/21**. No Gradle or Android connected-test execution followed that failure.
- The single failure was a stale exact-string assertion requiring `onNodeWithTag("study-mode-option-Practice").performClick()` with no arguments. The actual test correctly uses `useUnmergedTree = true` for the Practice item click, consistent with the popup and menu-item queries.
- Updated only the existing source verifier to accept either the default merged-tree call or the explicit unmerged-tree argument. The check still requires the Practice tag and an actual `performClick()` call; no runtime assertion was removed.
- No production Kotlin, UI behavior, Room query, queue ordering, grading, FSRS/scheduling, schema, app version, package/signing identity or original plan changed.
- Local verification: the targeted feedback verifier and broader static suite are recorded below after execution. Android Gradle/Kotlin compilation, JVM tests, Room/Compose instrumentation, lint and APK assembly remain unverified until CI runs this exact ZIP. The latest supplied run did not execute Android tests.

## V3.2 Batch 42.66 — current verification status (2026-12-23)

# Build and verification status — V3.2 Batch 42.66 (2026-12-23)

- Latest supplied CI evidence is for Batch 42.65: the handoff-consistency verifier passed **165/165**, then the Image Occlusion feedback source verifier stopped at **20/21**. No Gradle compilation, APK assembly or Android connected tests followed.
- Batch 42.66 corrects the one stale Practice-item click spelling assertion while preserving the requirement for the tagged click. Local targeted checks: feedback **21/21**, format rendering **54/54**, handoff consistency **165/165**; Python compileall passed.
- No new CI result exists for the exact Batch 42.66 ZIP. Kotlin/Gradle, JVM, Room/Compose connected tests, lint, APK assembly and physical-device acceptance remain unverified.

## V3.2 Batch 42.64 — repair popup verifier argument-tolerant matching (2026-12-23)

- The supplied Batch 42.63 CI log stopped before Gradle/Android tests at `verify_study_format_rendering.py`: 52/53 checks passed. The only failure was `Study options trigger and popup expose stable Compose test tags`.
- Confirmed the source had both tags. The verifier's popup-query token incorrectly required a closing parenthesis immediately after the tag string, while the valid test call supplies `useUnmergedTree = true`. This was a stale source-verifier contract, not evidence of a production popup defect.
- Updated the existing verifier to accept the named argument and added an explicit check that popup and Practice-item queries/click use the unmerged semantics tree.
- Local result: **54/54** checks in `verify_study_format_rendering.py` passed.
- No Android Gradle, Kotlin compilation, JVM, Room/Compose instrumentation, lint, APK or physical-device test was run in this environment. Batch 42.63's earlier Room queue and popup runtime outcomes remain unverified for this source. Run full CI on the exact Batch 42.64 ZIP; do not claim runtime success.

## V3.2 Batch 42.63 — isolate Room persistence and Compose popup semantics (2026-12-23)

- Latest completed Android runtime evidence remains Batch 42.62: 112/114 Android 15 connected tests passed; the Ordered queue test and Image Occlusion Practice popup test failed.
- Queue test now reads the two fixture rows back from Room before repository execution and asserts persisted `createdAt` and `subject` values. This separates persistence/mapping from downstream ordering; production SQL is unchanged.
- Popup test now queries the popup container and Practice item with `useUnmergedTree = true`, and clicks the Practice item using that same semantics tree. This checks whether merged semantics hid the tagged popup nodes; it is not a claimed production popup fix.
- Root causes remain unconfirmed. Android Gradle, emulator, instrumentation, APK, lint and physical-device checks were not run in this environment. Run GitHub Actions on this exact ZIP and report the new test count and full failure stage.

## V3.2 Batch 42.62 — state-transition diagnostics and deterministic queue test fixture (2026-12-21)

- Batch 42.61 GitHub Actions completed Kotlin/test compilation, lint and APK assembly, then ran 114 Android 15 connected tests: **112 passed, 2 failed**.
- Image Occlusion Practice still timed out at the Study options Popup container. The trigger exposed a click action, but the captured semantics did not show the Popup. The exact boundary was not yet established.
- A separate Room test failed because its Ordered-mode fixture relied on generated `createdAt` timestamps while expecting an ID tie-break.
- Batch 42.62 adds a trigger `StateDescription` checkpoint (`Collapsed`/`Expanded`) before Popup visibility, and sets identical explicit `createdAt = 100L` values for the two Math fixture rows. No production queue SQL or review behavior changes.
- Static/source checks and ZIP integrity are pending in this handoff. Android runtime verification is pending the exact Batch 42.62 GitHub Actions run. Do not claim 114/114 until CI confirms it.

# Build and verification status — V3.2 Batch 42.65 (2026-12-23)

## V3.2 Batch 42.61 — instrument the Study options trigger and popup boundary (2026-12-20)

- Inspected `logs_136559381791.zip` (`0_build.txt`, `build/system.txt`) from the Batch 42.60 workflow. Android-test Kotlin compilation and target/instrumentation APK assembly succeeded. Android 15 executed **114 connected tests: 113 passed, 1 failed**. The sole failure remains `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, timing out while waiting for the tagged Practice item. Its semantics snapshot contains `Open study options` and the underlying question, but no popup item.
- The evidence does **not** establish whether the trigger click failed, the popup failed to become visible, or popup semantics were not exposed to the query. The prior test selected the trigger by the icon's content description and then waited directly for a child menu item, without independently asserting the matched node had click semantics or checking the popup container first. This is a test-observability/interaction-target gap; no production popup defect is confirmed.
- Added non-visual stable tags to the actual Study options `IconButton` (`study-options-overflow-trigger`) and its `DropdownMenu` container (`study-options-overflow-menu`). The test now targets the tagged IconButton, asserts it has a click action, performs the click, waits for the popup container, and only then waits for the tagged Practice item. This creates distinct failure stages for trigger activation, popup visibility and menu-item availability.
- Preserved explicit Practice selection, the Practice notice, answer-field retention, the tagged submit-button click, strict 1-of-2 grading feedback, per-region labels and all existing FSRS/scheduling assertions. No grading logic, queue behavior, FSRS/scheduling, Room/backup schema, app version/code, package/signing identity, offline-first behavior or original plan changed.
- Extended the existing CI-wired `verify_study_format_rendering.py` contract; no new CI command was added. Static/source verification is required for this ZIP. This environment cannot run the Android Gradle/emulator toolchain, so Kotlin compilation and the 114 connected tests remain pending for the exact Batch 42.61 GitHub Actions run. Android runtime success is **not claimed**.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.60 — remove invalid Compose test API import (2026-12-20)

- Inspected `logs_136515669687.zip` from the Batch 42.59 workflow. The run failed before emulator execution at `:app:compileDebugAndroidTestKotlin`; Kotlin reported `Unresolved reference 'onAllNodes'` at line 17 of `StudyQuestionFormatRenderingTest.kt`. No connected-test results were produced by this run.
- Confirmed the source already invokes the API through the rule as `composeRule.onAllNodes(isRoot(), useUnmergedTree = true)`. The separate `import androidx.compose.ui.test.onAllNodes` line is invalid because this API is exposed as a test-rule member, not a top-level symbol in the project's Compose UI-test API.
- Removed only the invalid import. Preserved the all-popup-roots semantics snapshot and all Image Occlusion interaction/grading assertions. Extended the existing `verify_study_format_rendering.py` guard to prevent reintroducing the invalid import while requiring the rule-member call.
- Added the compiler/import lesson to `COMMON_BUGS.md`. Updated the handoff, project baseline, implementation/build status, roadmap, development log, changelog and README. No production Kotlin, grading, queue, FSRS/scheduling, Room/backup schema, app version, package/signing identity or original plan changed.
- This environment cannot run the Android Gradle/emulator toolchain. Static verifiers can establish source-contract consistency only; the exact Batch 42.60 GitHub Actions run must confirm Android-test Kotlin compilation, APK assembly and all 114 connected tests. Android runtime success is **not claimed**.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Build and verification status — V3.2 Batch 42.60 (2026-12-20)

## V3.2 Batch 42.59 — use actionable popup semantics and capture all Compose roots (2026-12-19)

- Inspected the supplied `StudyForge-android-connected-test-reports.zip` from the Batch 42.58 GitHub Actions run. Android 15 executed **114 connected tests: 113 passed, 1 failed**. The only failure was `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, which timed out at `Study mode popup heading`. The failure snapshot showed the `Open study options` trigger and the underlying question, but not the popup heading.
- The prior diagnostic helper captured only `onRoot()`, while Material `DropdownMenu` content is hosted in a separate popup semantics root. Therefore that snapshot could not prove whether the popup opened. The test also used a disabled presentation heading as its first popup checkpoint. The report establishes that this text checkpoint did not resolve; it does not prove a production popup defect.
- Removed the disabled `Study mode` heading text wait. The test now waits directly for the actionable stable `study-mode-option-Practice` tag after tapping `Open study options`. Timeout snapshots now enumerate all Compose semantics roots with `onAllNodes(isRoot(), useUnmergedTree = true)`, so a future failure can distinguish missing popup content from a selector mismatch. The Practice notice, answer-entry checks, enabled submit action, strict 1-of-2 result, per-region labels and retained-input assertions remain unchanged.
- Updated the existing CI-wired format-rendering verifier and added the confirmed selector/diagnostics lesson to `COMMON_BUGS.md`. No new CI command was added. No production Kotlin, queue, grading, FSRS/scheduling, database, backup, app-version or signing behavior changed.
- This environment cannot run the Android Gradle/emulator toolchain. Source-level checks are required locally where available, and a fresh GitHub Actions run on the exact Batch 42.59 ZIP is required. Android runtime success is **not claimed**.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.


- Inspected the supplied `logs_136155975396.zip` (`0_build.txt`, 967 KB; no connected-test XML/HTML report was included). The Android 15 emulator executed all **114 connected tests: 113 passed, 1 failed**. The only failure was `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, with `ComposeTimeoutException: Condition still not satisfied after 5000 ms`. The optional-content retry test passed in this run.
- The available log does not identify which `waitUntil` in the Image Occlusion test timed out and contains no semantic snapshot for the pre-submission waits. The current test has separate waits for the Study mode popup heading, tagged Practice item and Practice-mode notice; therefore the exact failed stage and underlying UI/runtime cause remain **unconfirmed**. This is not evidence of a production grading defect.
- Added a named wait helper for those three stages. On timeout it now reports the exact stage and a recursively collected unmerged Compose semantics snapshot. The post-submit feedback wait and strict 1-of-2/per-region grading assertions remain unchanged. No production Kotlin or app behavior changed.
- Updated the existing CI-wired format-rendering verifier to require the named diagnostic stages and snapshot path. Added the confirmed diagnostics gap to `COMMON_BUGS.md`; future multi-stage Compose waits must report which stage failed and relevant semantics.
- This environment cannot run the Android Gradle/emulator toolchain, so this batch has source-level checks only. Run GitHub Actions on the exact Batch 42.58 ZIP. If it fails, the new stage label and semantics snapshot should identify whether the popup, menu item, Practice notice or later feedback transition is missing.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original plan checksum remain unchanged. Physical-device acceptance remains deferred until V3.10.


## V3.2 Batch 42.56 — stabilize Study-mode selection and optional-content retry UI tests (2026-12-19)

- Inspected the supplied `logs_136021270462.zip` from GitHub Actions run `50330942664`. Static verifier inventory, migration/backup/source-contract checks, Kotlin compilation, lint, JVM unit tests, target/instrumentation APK assembly and the instrumentation DEX gate passed. The freshly assembled target and instrumentation APKs both contained `kotlin.jvm.internal.Intrinsics`. Android 15 executed all **114 connected tests: 112 passed, 2 failed**.
- Failure 1: `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` timed out after five seconds while locating the Practice menu item. The workflow log does not include a stack source line or the semantic snapshot needed to prove whether the popup failed to open or the item selector failed. The test now waits for the visible `Study mode` popup heading before waiting for and clicking the item tag in the merged semantics tree. This adds a diagnostic boundary without changing queue or grading behavior.
- Failure 2: `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry` immediately asserted the retry card after the base question became ready. Optional-content loading is asynchronous, so the test could observe the base card before the expected failure notice had been emitted. The test now waits (up to 10 seconds) for the explicit failure notice before asserting the retry card and clicking Retry. No production loading/retry behavior changed.
- Updated the existing CI-wired Image Occlusion source verifier and handoff-consistency verifier; no new CI command was added. Local source checks passed: format rendering **49/49**, Image Occlusion feedback **21/21**, optional rich-content retry **9/9**, Study question loading **29/29**, handoff consistency **161/161**, CI Python inventory **4/4 (201 unique commands)**, and CI verification architecture **9/9**. Python `compileall tools`, Android workflow YAML parsing, and Bash syntax checks for `update.sh` and `scripts/bootstrap_android_tools.sh` passed. The protected `StudyForge_Plan.txt` SHA-256 remains unchanged.
- Toolchain inspection found OpenJDK **21.0.12.1**, but no JDK 17, Gradle executable, checked-in wrapper, Android SDK, or ADB. The documented bootstrap was attempted with the official Android command-line-tools URL, but stopped immediately because JDK 17 is missing and the environment does not permit the required root-level APT installation. No local Gradle/Kotlin/Android build or emulator test is claimed. The supplied GitHub Actions run at that point was runtime evidence for the previous Batch 42.55 source, not for Batch 42.56.
- This batch changes only Compose instrumentation-test synchronization/diagnostics, existing source-verifier expectations, and project documentation; no production Kotlin or app behavior changed.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10. A fresh GitHub Actions run on the exact Batch 42.56 ZIP is required; no Android runtime pass is claimed for this batch.



## Batch 42.55 verification status

- Supplied CI log: `StudyForge-full-log.txt`, GitHub Actions run `50325668803`, commit `af12f693d5a7b2cb6449b1ca792db5938ecb9ee3`.
- Static CI source/migration/backup checks passed. Kotlin compilation, lint, JVM unit tests, target/instrumentation APK assembly and the instrumentation DEX `Intrinsics` gate passed. Android 15 emulator connected tests executed **114 tests: 113 passed, 1 failed**.
- Sole failure: `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, before the test reached answer entry/submission. The exact text lookup for `Practice` found no node. The UI source conditionally decorates the selected item as `✓  Practice`, but this log has no semantics snapshot at that earlier point and cannot distinguish a hidden/unopened menu from a decorated label. Batch 42.55 adds stable `study-mode-option-$item` semantics tags and makes the test wait for/click `study-mode-option-Practice` in the unmerged tree.
- No grading, queue, FSRS/scheduling, database/schema, backup, signing or app-version behavior changed. The 113/114 run is not a connected-test pass; fresh GitHub Actions execution is required.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, and original plan SHA-256 remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Build and verification status — V3.2 Batch 42.54 (2026-12-18)

## Batch 42.54 verification status

- Supplied CI archive: `logs_135984096805.zip`.
- CI stopped in the static general architecture/feature source-contract step. `verify_study_format_rendering.py` reported **47/48** because its Image Occlusion acceptance check still expected the old `"Check labels"` text token, while the current test correctly targets the stable `"image-occlusion-check-labels"` Button tag.
- The connected-test report upload step found no files because connected tests were never reached. This is not a runtime test failure and does not provide a connected-test count.
- Corrected the stale verifier token and added a handoff-consistency assertion. Focused local checks: format rendering **48/48**, Image Occlusion feedback **21/21**, Image Occlusion source **31/31**.
- No Kotlin/Gradle compilation, Android lint/JVM/Room/Compose tests, APK assembly, instrumentation DEX check, or emulator tests were run for Batch 42.54 locally. The supplied CI run did not reach these stages either. A new GitHub Actions run on the exact Batch 42.54 ZIP is required.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan SHA-256 remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Build and verification status — V3.2 Batch 42.53 (2026-12-18)

## Batch 42.53 verification status

- Inspected `logs_133432344044.zip`: Android-test Kotlin compilation, lint, JVM unit-test task, target/instrumentation APK assembly and the instrumentation APK `Intrinsics` DEX gate succeeded. The Android 15 emulator executed **114 connected tests: 113 passed, 1 failed**. The sole failure is `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`.
- The failure semantics snapshot still contained `Check labels` after the test called `onNodeWithText("Check labels").performClick()`. Source review found two test-contract mismatches: the test title claimed Practice while the shared renderer remained in default Due mode, and the helper queue callback only returned the fixture for `DueNew` instead of Practice's `All` query. The test also clicked the child Text node rather than the button's stable tag.
- Batch 42.53 makes the fixture serve both `DueNew` and `All`, explicitly selects Practice via the actual Study overflow menu and waits for the Practice-mode notice, then performs the submit action on `image-occlusion-check-labels`. Existing grading and per-region feedback assertions remain strict.
- Local checks are source/static only; Gradle, Android SDK and ADB are unavailable here. The Batch 42.53 Android build and connected suite have **not** been run. Do not claim 114/114 until the matching GitHub Actions reports prove it.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Device acceptance remains V3.10.

# Build and verification status — V3.2 Batch 42.52 (2026-12-14)

## Batch 42.52 verification status

- Inspected `logs_133376432269.zip`: 114 connected tests executed, 113 passed, one failed (`imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`) with a five-second Compose `waitUntil` timeout. The ZIP does not contain the separate connected-test XML artifact.
- The failed wait queried the feedback test tag in the merged semantics tree, while diagnostics traversed the unmerged tree. Batch 42.52 now queries the feedback tag with `useUnmergedTree = true`, logs semantics immediately after the click, and attaches recursive Text/EditableText/ContentDescription/StateDescription data if the wait still times out. The strict grading count and per-region assertions remain.
- This is test-only observability hardening. No production grading/state, schema, scheduling, signing or plan changes.
- Local checks are source/static only. Android/Kotlin compilation, lint/JUnit, APK/DEX and emulator execution are not available locally and are not claimed.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Device acceptance remains V3.10.

# Build and verification status — V3.2 Batch 42.51 (2026-12-14)

## Batch 42.51 verification status

- Inspected the supplied `logs_133236440065.zip`. It contains only `0_build.txt` and `build/system.txt`; the separate `StudyForge-android-connected-test-reports.zip` was not included. The build log proves the instrumentation APK DEX gate passed and all **114 connected tests executed: 113 passed, 1 failed**. The sole failure is `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`; the assertion's recursively collected `Text` semantics show the original `Check labels` action still present after the test click, with no feedback count.
- Re-examined the exact Batch 42.50 production and test source. The production click handler assigns `checked = true`; no source evidence yet justifies changing grading or production state behavior. Batch 42.51 strengthens the existing Compose regression: the feedback count receives a stable test tag; the submit action receives a stable test tag; the test waits up to five seconds for feedback, asserts the submit action disappears, and captures `Text`, `EditableText`, `ContentDescription` and `StateDescription` from the unmerged semantics tree if it still fails. This is diagnostic/acceptance hardening, not a claimed production fix.
- Extended the already CI-wired Image Occlusion feedback verifier and handoff consistency guard. No new verifier command or CI workflow step was added.
- Focused local verification passed: Image Occlusion feedback **16/16**, geometry **11/11**, Image Occlusion source **31/31**, format rendering **48/48**, response-grading parity **19/19**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, handoff consistency **153/153**, V2 source integrity passed, Python `compileall tools`, Android workflow YAML parsing and Bash syntax. These are static/source checks only.
- **Not run locally:** Kotlin/Gradle compilation, Android lint/JUnit, APK assembly/DEX inspection or emulator tests. This environment still lacks Gradle, Android SDK and ADB. GitHub Actions must compile the exact ZIP and execute all 114 connected tests. No Android runtime pass is claimed.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Build and verification status — V3.2 Batch 42.50 (2026-12-14)

## Batch 42.50 verification status

- The supplied Batch 42.49 Actions log fails at `:app:compileDebugAndroidTestKotlin`, before APK packaging or connected tests. The reported errors are confined to the newly added test diagnostic: `isDisplayed()` is a Boolean, not a `SemanticsMatcher`, and `SemanticsConfiguration.getOrNull` is not available for the attempted call. The log contains no connected-test XML for this run.
- Replaced the invalid query with a recursive traversal of the unmerged root `SemanticsNode` tree, safely collecting each node's `SemanticsProperties.Text` for the assertion failure message. Retained the Logcat dump and all strict Image Occlusion input, enabled-action, expected-count and per-region assertions. Production code is unchanged.
- Updated the existing Image Occlusion feedback verifier and current-handoff consistency guard to enforce the recursive semantics traversal.
- Focused static checks passed: Image Occlusion source **31/31**, geometry **11/11**, feedback **14/14**, format rendering **48/48**, response-grading parity **19/19**, handoff consistency **153/153**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, and the V2 source-integrity verifier. Python `compileall tools`, Android workflow YAML parsing and Bash syntax checks for `update.sh` and the bootstrap script passed. These checks validate source contracts and tooling syntax; they do not compile Kotlin or execute Android tests.
- **Toolchain bootstrap attempt:** OpenJDK **21.0.12.1** is present. No Gradle executable, checked-in wrapper, Android SDK, `sdkmanager` or ADB is present. `bash scripts/bootstrap_android_tools.sh` was attempted; Debian Trixie APT repositories repeatedly returned `Ign` and the command timed out before installation. No Android build or runtime task was run.
- **Not run:** Kotlin/Gradle compilation, Android lint/JUnit, Room/Compose instrumentation, APK assembly, DEX inspection, emulator or physical-device acceptance. The new diagnostic's Kotlin compilation and the full 114-test suite require GitHub Actions confirmation.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Build and verification status — V3.2 Batch 42.49 (2026-12-13)

## Batch 42.49 verification status

- Inspected the complete Batch 42.48 GitHub Actions log ZIP. The instrumentation APK `Intrinsics` DEX gate passed; all **114 connected tests** ran, with **113 passed and 1 failed**. The sole failure remains `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` at the strict `1 of 2 diagram labels correct` assertion.
- The uploaded connected-test report/Logcat artifact for this run was not supplied. The Actions log does not expose the post-submit semantics dump, so the actual feedback rendered by the app remains unverified.
- Added a displayed, unmerged Compose text-semantics snapshot to the failing assertion message. This supplements (does not replace) the Logcat dump and strict expected count/per-region assertions, ensuring the next failure's rendered text appears in the Actions log itself. No production grading or state behavior changed.
- Local static verification passed: Image Occlusion source **31/31**, geometry **11/11**, feedback **14/14**, question-format routing **15/15**, format-rendering **48/48**, response-grading parity **19/19**, handoff consistency **153/153**, CI inventory **4/4 (201 commands)**, CI architecture **9/9**, and V2 source integrity **153/153**. Python `compileall tools`, Android workflow YAML parsing and `bash -n update.sh` also passed.
- **Not run for Batch 42.49:** Kotlin/Gradle compilation, Android lint/JUnit, Room/Compose instrumentation, APK assembly, DEX inspection or emulator/device acceptance. GitHub Actions must compile the test and confirm the instrumentation APK gate plus all 114 connected tests.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Build and verification status — V3.2 Batch 42.48 (2026-12-13)

## Batch 42.48 verification status

- Inspected the exact Batch 42.47 CI log and connected-test XML. The instrumentation APK DEX gate passed (`target_has_intrinsics=True instrumentation_has_intrinsics=True`). All **114 tests** ran; **113 passed and 1 failed**.
- The sole failure was at the diagnostic input assertion, not the grading assertion. Compose semantics reported `EditableText = 'Wrong label'` and `InputText = 'Wrong label'`, while the same merged node also contained its instructional label as `Text`. The exact `assertTextEquals("Wrong label")` matcher therefore produced a false negative despite the input being retained.
- Replaced the two editable-field exact assertions with `assertTextContains(..., substring = true)`. The pre-submit Check labels enabled assertion, post-submit semantics dump and original strict 1-of-2/per-region feedback assertions remain.
- Extended the existing Image Occlusion feedback verifier with source guards for the editable-text matcher and retained diagnostics/feedback assertions.
- Local static verification passed: Image Occlusion source **31/31**, geometry **11/11**, feedback **12/12**, question-format routing **15/15**, and handoff consistency **152/152**. Python `compileall tools`, Android workflow YAML parsing and `bash -n update.sh` also passed. The Python environment emitted a non-fatal spreadsheet-runtime warmup warning during verifier startup; all five verifier processes returned exit code 0.
- **Not run for Batch 42.48:** Kotlin/Gradle compilation, Android lint/JUnit, Room/Compose instrumentation, APK assembly or emulator/device acceptance. GitHub Actions must verify compilation, the instrumentation APK DEX gate and the full 114-test connected suite. No runtime pass is claimed.
- No production code, grading/state behavior, schema/migration, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

# Build and verification status — V3.2 Batch 42.46 (2026-12-13)

## Batch 42.46 verification status

- Inspected the exact connected-test report ZIP from the Batch 42.45 run. The instrumentation APK `Intrinsics` DEX gate passed before emulator tests; the XML reports **114 tests, 111 passed, 3 failed**.
- Repaired the three reported failures: canonicalized the backup round-trip fixture to lowercase `latex`; corrected the Ordering test's move sequence so it actually submits the correct order; and hardened Image Occlusion field updates to merge from the latest response state, with explicit Compose idle boundaries in the test.
- The backup and Ordering changes are test-only. The Image Occlusion change is a focused production UI state-update hardening. No database schema, migration, app version/code, FSRS/scheduling, signing/package identity, offline-first behavior or original plan changed.
- Focused source-contract checks passed: backup round-trip **35/35**, Image Occlusion feedback **10/10**, Matching/Ordering **27/27**; handoff consistency **150/150**. In-process Python syntax compilation passed for **209/209** tool scripts; workflow YAML parsed; Bash syntax passed for **3/3** shell scripts; the SHA-256 manifest covers **372/372** packaged files. Python process startup emitted a non-fatal spreadsheet-runtime warmup warning; the focused verifier processes still returned exit code 0. A longer combined verifier invocation was interrupted by the environment's 60-second execution limit, so it is not counted as a completed check.
- **Toolchain inspection:** OpenJDK **21.0.12.1** is present. No Gradle executable, repository Gradle wrapper, Android SDK (`ANDROID_HOME`/`ANDROID_SDK_ROOT` unset), `sdkmanager`, or ADB is present; common SDK paths are absent. A pinned Android toolchain bootstrap cannot be completed in this restricted workspace without fetching the missing Gradle/SDK distributions.
- **Not run:** Kotlin/Gradle compilation, Android lint, JVM tests, Room/Compose connected tests, APK rebuild, or device acceptance. The three fixes are not yet runtime-confirmed; next CI must inspect the XML and confirm all 114 tests pass.
- The original plan SHA-256 and protected App 2.1.24/code 28, Room schema 17, backup schema 15 remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Build and verification status — V3.2 Batch 42.45 (2026-12-13)

## Batch 42.45 verification status

- The supplied Batch 42.44 CI run proved the target APK defines `Intrinsics`, while the instrumentation APK does not. The Kotlin stdlib 2.2.10 JAR resolves and contains the class; the target external DEX merge receives the transformed stdlib artifact, but `mergeExtDexDebugAndroidTest` does not.
- Replaced the instrumentation Maven module dependency with a dedicated resolvable configuration exposed as a local file dependency to `androidTestImplementation`. Updated the existing preflight to report the dedicated configuration and runtime file collection. This is a targeted packaging-path experiment, not a confirmed fix.
- - Local static verification passed: V2 source integrity; handoff consistency **145/145**; CI Python inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python `compileall tools`; workflow YAML parsing; embedded Bash syntax; and embedded DEX-inspector Python compilation. The original plan SHA-256 is unchanged.
- **Not run:** Gradle/AGP dependency resolution, target/test APK assembly, DEX inspection, Android lint/JUnit/Room instrumentation, emulator or physical-device acceptance. This environment has OpenJDK 21 but no Gradle executable/wrapper, Android SDK or ADB. The next GitHub Actions run must verify that the file dependency reaches `mergeExtDexDebugAndroidTest` and that the instrumentation APK defines `Intrinsics`.
- The instrumentation APK `Intrinsics` assertion remains mandatory before emulator startup. No production/test source, app dependency behavior beyond this test-only packaging experiment, Room/backup schema, app version/code, FSRS/scheduling, signing/package identity, offline-first behavior or blueprint changed. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 remain protected. Phone acceptance remains V3.10.

# Build and verification status — V3.2 Batch 42.45 (2026-12-13)

## Batch 42.44 verification status

- Added a same-clean-build comparison of the normal target APK and Android instrumentation APK. The AGP trace now covers target and test DEX builder/external merge/library merge/project merge/package tasks, and the DEX inspector emits per-APK class results plus `APK_COMPARISON target_has_intrinsics=... instrumentation_has_intrinsics=...`.
- The instrumentation APK must still define `Lkotlin/jvm/internal/Intrinsics;`; target APK presence is diagnostic only and does not bypass the existing pre-emulator gate. No dependency workaround or runtime fix is claimed.
- Local static verification: pending final rerun. Gradle, Android SDK and ADB are unavailable; APK assembly, AGP execution, DEX inspection and emulator tests were not run locally.
- No production/test source, dependency declaration, protected app/schema/FSRS/scheduling/signing/offline-first invariant changed. App 2.1.24/code 28, Room schema 17, backup schema 15 and plan SHA-256 remain protected. Phone acceptance remains V3.10.


## Batch 42.43 verification status

- The supplied Batch 42.42 log confirms `:app:mergeExtDexDebugAndroidTest` is the D8 merge task for external instrumentation dependencies. The previous init-script task list omitted it, although Gradle `--info` exposed its merge input paths. The log's displayed D8 input list does not show a Kotlin-stdlib transform, while `dependencyInsight` resolves Kotlin stdlib 2.2.10 on `debugAndroidTestRuntimeClasspath`.
- Added structured trace output for `mergeExtDexDebugAndroidTest` and for the resolved Kotlin-stdlib artifact/selected variant. The next CI run will directly compare the resolved artifact with the external DEX merge task's inputs. No dependency or production-code change is justified yet.
- The existing APK DEX assertion remains active. This is diagnostic-only; no Android runtime fix or connected-test pass is claimed.
- Local verification: pending final static rerun. Gradle, Android SDK and ADB are unavailable here; no Gradle dependency resolution, AGP task execution, APK assembly, DEX inspection or emulator test is claimed locally.
- No production Kotlin, test sources, dependency declarations, protected app/schema/FSRS/scheduling/signing/offline-first invariant changed. Protected values: App 2.1.24/code 28, Room schema 17, backup schema 15, plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Phone acceptance remains V3.10.


## Batch 42.42 verification status

- The supplied Batch 42.41 run performed a clean, uncached rebuild: Kotlin compilation, instrumentation compilation, DEX merging and APK packaging all completed. The resolved stdlib JAR contains `Intrinsics.class`, yet the fresh instrumentation APK DEX files do not define it. This is no longer plausibly explained by stale build-cache outputs. Deprecation warnings are non-fatal and unrelated.
- Added a Gradle `dependencyInsight` report for `debugAndroidTestRuntimeClasspath` and a temporary init-script trace of the actual AGP task inputs for Android-test DEX building/merging and APK packaging. The workflow also lists intermediate stdlib/DEX artifacts. The goal is to identify the exact boundary where the resolved stdlib artifact is dropped; no further duplicate dependency was added.
- The existing DEX gate remains in place, so the emulator stage is blocked until the instrumentation APK contains the class. This batch is diagnostic-only and does not claim the runtime issue fixed.
- Local verification: pending final static rerun. Gradle, Android SDK and ADB are unavailable in this environment; no Gradle dependency insight, AGP trace, APK assembly, DEX inspection or emulator test is claimed locally.
- No production Kotlin, test sources, dependency declarations, protected app/schema/FSRS/scheduling/signing/offline-first invariant changed. Protected values: App 2.1.24/code 28, Room schema 17, backup schema 15, plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Phone acceptance remains V3.10.

# Build and verification status — V3.2 Batch 42.42 (2026-12-13)

## Batch 42.41 verification status

- The Batch 42.40 pre-emulator gate failed after Gradle dependency resolution and APK assembly: `Lkotlin/jvm/internal/Intrinsics;` was not defined in the instrumentation APK. The build log showed DEX merge/package tasks served `FROM-CACHE`; the failure did not prove whether the stdlib JAR itself contained the class or whether cached outputs obscured packaging.
- Strengthened the existing preflight to verify the resolved Kotlin stdlib 2.2.10 JAR contains `kotlin/jvm/internal/Intrinsics.class`, then clean the app build and assemble the instrumentation APK with `--no-build-cache --rerun-tasks`. DEX diagnostics now report all DEX entries and defined-class counts. This isolates artifact resolution from fresh APK packaging.
- This batch does **not** claim the runtime issue fixed. If the fresh APK still lacks the class, inspect AGP test APK packaging inputs/artifact transforms; do not add further duplicate stdlib declarations without evidence.
- Local verification: source/static checks, workflow YAML, embedded shell syntax, Python compile checks and ZIP integrity are to be run/recorded for this archive. No Gradle executable/wrapper, Android SDK or ADB is available here; no Android build, DEX or emulator test is claimed.
- No production source or protected app/schema/FSRS/scheduling/signing/offline-first invariant changed. Protected values: App 2.1.24/code 28, Room schema 17, backup schema 15, plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Phone acceptance remains V3.10.

## Batch 42.40 verification status

- The supplied post-Batch-42.39 log reproduced `ClassNotFoundException: kotlin.jvm.internal.Intrinsics` in the installed instrumentation APK. Batch 42.39's direct `androidTestImplementation` dependency alone did not establish runtime packaging.
- Added explicit `androidTestRuntimeOnly("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")` and a CI pre-emulator gate that emits `debugAndroidTestRuntimeClasspath`, checks that Kotlin stdlib 2.2.10 is resolved, builds `assembleDebugAndroidTest`, and parses every DEX file's class definitions for `Lkotlin/jvm/internal/Intrinsics;`. This will show whether resolution and APK packaging are both correct before the emulator is launched.
- Extended existing source-integrity and handoff-consistency guards. No new Python verifier command was added; CI Python inventory remains 4/4 (201 unique commands). No application Kotlin/runtime behavior or protected schema/version/scheduling/signing invariant changed.
- Local checks: `verify_v2_source_integrity.py` passed; handoff consistency **144/144**; CI Python inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python `compileall tools` passed; workflow YAML parsed; the embedded preflight shell passed `bash -n`; original plan SHA-256 remained unchanged. OpenJDK 21.0.12.1 is available; Gradle, wrapper, Android SDK and ADB are absent. Therefore Gradle dependency resolution, instrumentation APK assembly, DEX class-definition inspection and connected tests were not run locally. The GitHub Actions gate is the required evidence.
- Do not claim the issue fixed until the CI DEX gate passes and `connectedDebugAndroidTest` runs past class loading. Inspect the exact connected-test XML for actual test totals and failures.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Phone acceptance remains V3.10.


## Batch 42.39 verification status

- Diagnosed `ClassNotFoundException: kotlin.jvm.internal.Intrinsics` from `:app:connectedDebugAndroidTest` as a missing Kotlin runtime class in the separate instrumentation APK. Added direct `androidTestImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")`, aligned with the Kotlin Android/Compose plugin version.
- Extended the existing CI-wired V2 source-integrity verifier and handoff consistency guard to protect the instrumentation dependency. No CI workflow command was added.
- Focused verification: V2 source-integrity guard passed; handoff consistency **143/143**; CI Python inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python `compileall tools` passed; original plan SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Environment: OpenJDK **21.0.12.1** is present; no Gradle executable, checked-in Gradle wrapper, Android SDK/`ANDROID_HOME`, or ADB is available. Android Gradle, instrumentation compilation and connected runtime tests were not run locally. A fresh GitHub Actions run must establish whether class loading is fixed and provide connected-test XML.
- No production Kotlin, Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original project plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and the original plan checksum.

## Batch 42.38 verification status

- Repaired 18 stale CI-wired backup verifiers: 15 expected `importBackup` to be private and 3 expected `exportBackup` to be private. They now accept both private and internal declarations; export snapshot guards also locate the correct end boundary at `importBackup`.
- Focused verifier results: preset/collection reconciliation 13/13; backup snapshot passed; required-payload safety 16/16; question identity 8/8; collection links 15/15; Exam attempts 15/15; question-version integrity 26/26; restore projection/batching 16/16; scoped version projection 14/14; history identity 15/15; review-log integrity 21/21; question-version identity 22/22; scoped relationship IDs 12/12; question-version transaction 12/12; derivation integrity 12/12; full-scan budget 24/24; full-table guardrails 23/23; snapshot scalability 13/13.
- The CI-wired handoff consistency verifier now checks the complete 18-script visibility-matcher inventory and rejects remaining private-only backup entry-point assumptions. No new CI command was added. Final checks: optional-row recovery **66/66**; cross-record consistency **15/15**; backup round-trip acceptance **35/35**; CI inventory **4/4 (201 commands)**; CI architecture **9/9**; handoff consistency **141/141**; Python `compileall tools` passed; all 18 repaired verifiers passed their focused checks (individual counts above). The protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Static source checks do not establish Android compilation or runtime correctness. No Gradle/JVM/Room/Compose/lint/APK or full GitHub Actions run is claimed. Fresh CI evidence and connected-test XML are still required.
- No production Kotlin, backup behavior, Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected app 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain unchanged.

## Batch 42.38 verification status

- Repaired both CI-wired backup source-contract verifiers to recognize the current `internal suspend fun importBackup(...)` declaration as well as a private declaration. The previous Batch 42.36 archive still had the old private-only matcher in both files, so both stale assumptions were fixed together.
- Optional-row recovery: **66/66**; cross-record consistency: **15/15**; backup round-trip acceptance: **35/35**; CI Python inventory: **4/4 (201 unique commands)**; CI architecture: **9/9**; handoff consistency: **139/139**; Python `compileall tools` passed.
- The supplied CI failure is repaired at source level. The full GitHub Actions workflow has not yet been rerun; no Android/JVM/Room/Compose/lint/APK runtime pass is claimed. Use a fresh run on this exact ZIP/commit and inspect its XML reports.
- No production Kotlin or backup behavior changed. App **2.1.24 / code 28**, Room schema **17**, backup schema **15**, FSRS/scheduling, package/signing identity, offline-first behavior and original plan checksum remain protected. No phone testing before V3.10.

---


# Build and verification status — V3.2 Batch 42.37 (2026-12-13)

## Batch 42.34 verification status

- `tools/verify_v32_backup_round_trip_acceptance.py`: **35/35** passed. New static guards require a real provider-backed JSON export/import instrumentation scenario, invocation of the production backup entry points, import into a clean Room database, and exact comparison of advanced payload and history records.
- CI Python inventory: **4/4 (201 unique commands)**; CI architecture: **9/9**; Python `compileall tools` passed. Handoff consistency and protected blueprint checksum are checked again after documentation updates.
- Added Android instrumentation source `realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase`. It exercises the real JSON file URI path, but **has not been compiled or executed**. No Gradle/JVM/Room/Compose/lint/APK result is claimed; Android integration remains pending the V3.5 GitHub Actions checkpoint.
- Environment recheck: OpenJDK 21.0.12.1 and `kotlinc` are present; no checked-in Gradle wrapper, global Gradle executable, Android SDK or ADB is available. Re-attempted `timeout 45s env ANDROID_CMDLINE_TOOLS_ZIP_URL='https://dl.google.com/android/repository/commandlinetools-linux-15859902_latest.zip' bash scripts/bootstrap_android_tools.sh`; it stalled on Debian Trixie APT `Ign` responses and timed out after 45 seconds before installing anything. No Android build/test was run. Follow `TOOLING.md` for a network-enabled V3.5 bootstrap.
- No Room/backup schema, app version, FSRS/scheduling, signing identity or offline-first invariant changed. Original plan checksum remains protected.

## Batch 42.33 verification status

- `tools/verify_v32_backup_round_trip_acceptance.py`: **29/29** passed. This is static export/import source parity, including advanced content/media, Multipart scoring/tolerances, Exam scores/items, question versions and saved Study-session filters; it also guards incomplete-snapshot preservation and pre-transaction semantic validation.
- `tools/verify_v32_backup_question_payload_semantics.py`: **17/17**; `tools/verify_v32_exam_attempt_history_parity.py`: **33/33**; `tools/verify_v32_exam_history_evaluator_parity.py`: **10/10**.
- CI Python inventory: **4/4 (201 unique commands)**; CI architecture: **9/9**; handoff consistency: **128/128**; Python `compileall` passed.
- No actual JSON file export/clear/import runtime round-trip was added or executed. No Android build, JUnit, Room/Compose instrumentation, lint or APK build is claimed. Android integration remains pending GitHub Actions at V3.5.
- No production or protected version/schema/FSRS/scheduling/signing/offline-first invariant changed. Original plan checksum remains unchanged.

## Batch 42.32 verification status

- `tools/verify_v32_backup_round_trip_acceptance.py`: **21/21** passed, including checks for editor update transaction, previous-version snapshot, restored payload/collection membership and Exam-attempt persistence across Room reopen.
- `tools/verify_v32_backup_question_payload_semantics.py`: **17/17**; `tools/verify_v32_exam_attempt_history_parity.py`: **33/33**; `tools/verify_v32_exam_history_evaluator_parity.py`: **10/10**.
- CI Python inventory: **4/4 (201 unique commands)**; CI verification architecture: **9/9**; handoff consistency: **128/128**; Python `compileall` passed.
- Environment inspection: OpenJDK **21.0.12.1** present; no Gradle executable, checked-in wrapper, Android SDK or ADB. Attempted the documented bootstrap using `bash scripts/bootstrap_android_tools.sh` with the documented official SDK-tools URL; it reached `apt-get update` but timed out after 45 seconds while Debian repositories remained unreachable (`Ign` responses). No JDK 17, Gradle, SDK, wrapper or ADB was installed. Android/JUnit/Room/Compose/lint/APK tasks were not run. The new Room scenario is source-only until GitHub Actions executes it at V3.5.
- No production code or protected version/schema/FSRS/scheduling/signing/offline-first invariant changed. Original plan checksum remains unchanged.

## Batch 42.31 verification status

- `tools/verify_v32_backup_round_trip_acceptance.py`: **16/16** passed. The new checks require the advanced-format Room close/reopen instrumentation test and assert coverage of Numerical, Derivation, Multipart, Image Occlusion, ordered Multipart parts, content blocks and saved version snapshots.
- This is static/source verification only. The added Android Room instrumentation test was not executed: this environment has JDK 21 but no Gradle executable or checked-in Gradle Wrapper, Android SDK, or ADB. Android/Kotlin compilation, JUnit, Room/Compose instrumentation, lint and APK tasks remain pending GitHub Actions at V3.5.
- No production code, Room schema/migrations, backup schema, app version, FSRS/scheduling, package/signing identity or offline-first behavior changed. Original plan checksum remains unchanged.

## Batch 42.30 verification status

- Question-format renderer verifier: **48/48**; Multipart grading: **11/11**; Image Occlusion source verifier: **31/31**; Image Occlusion feedback: **10/10**; Numerical Practice UI acceptance: **10/10**; Numerical regeneration: **14/14**; Exam-attempt history parity: **33/33**; Exam history evaluator parity: **10/10**.
- Added Compose source scenarios for Multipart answer/explanation reveal, Image Occlusion label submission/per-region feedback, Numerical Practice incorrect-answer feedback/expected answer, and Exam-history parity for Image Occlusion and Multipart.
- CI Python command inventory: **4/4**, **201 unique commands**; CI verification architecture: **9/9**; handoff consistency: **125/125**; Python `compileall` passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- These are instrumentation-test source additions only. Android Compose instrumentation, Gradle/JVM, Room, lint and APK tasks were not run in this environment.
- No new CI workflow command was added. Protected app/schema/backup/FSRS/scheduling/signing/offline-first invariants were not changed.
- CI verifier inventory remains **201 unique Python verifier commands**; exact focused outcomes are recorded below after execution.
- Environment has no usable Gradle/Android SDK/ADB toolchain; no Android/Kotlin compilation or emulator test is claimed.

## Batch 42.29 verification status

- Existing question-format renderer source verifier: **44/44** passed. It guarded True/False incorrect-answer submission/correct-answer reveal, Cloze answer reveal, and Flashcard answer reveal.
- Android Compose instrumentation, Gradle/JVM, Room, lint and APK tasks were not run in that environment.
- No new CI workflow command was added. Protected invariants were unchanged.

## Batch 42.28 verification status

- Question-format renderer verifier: **41/41**; CI inventory: **4/4 (201 unique commands)**; CI architecture: **9/9**; handoff consistency: **125/125**.
- Added Matching incorrect-mapping submission and Ordering reorder/correct-submission Compose instrumentation scenarios. Android runtime execution remains pending.
- Gradle/JVM/Compose/Room/lint/APK tasks were not run locally.


## Batch 42.27 verification status

- Renderer source verifier: **39/39**; question-format routing: **15/15**; format lifecycle canonicalization: **30/30**.
- CI Python command inventory: **4/4 (201 unique commands)**; CI architecture: **9/9**; handoff consistency: **125/125**; Python `compileall` passed.
- Added Compose instrumentation source coverage for MCQ incorrect-answer feedback/correct-answer reveal and Multi-select complete-set submission/success feedback. These tests have not been executed.
- Android Gradle compilation, JVM tests, Compose/Room connected tests, lint, and APK builds were not run locally. Await exact GitHub Actions evidence and connected-test XML.

## Batch 42.26 verification status

- Static/source verifiers passed: Derivation practice **22/22**, Derivation editor **15/15**, Derivation integrity **12/12**, Derivation payload integrity **10/10**, question-format routing **15/15**, format lifecycle canonicalization **30/30**.
- Python `compileall` passed. The new Compose test source was not executed.


## Batch 42.25 verification status

- Documentation-only source/test path audit added. Verified presence of key source/test files for Numerical Practice, Derivation, format rendering, Exam history, Study sessions, Study Log paging and Room runtime/migrations.
- No executable test suite or Android build was run in this batch. This environment lacks the Android/Gradle toolchain; GitHub connected-test XML remains pending.
- Historical detailed connected report remains 100 tests / 96 passed / 4 failed until the exact successful run XML is inspected.

## Batch 42.24 verification status

- Documentation-only batch: added `docs/V3_COMPLETION_ACCEPTANCE_MATRIX.md` with source/test pointers, end-to-end acceptance evidence requirements, and V3.5/V3.9/V3.10 gates. No Android production or database behavior changed.
- The user-provided GitHub Actions screenshot shows a successful `build` job, including the Room runtime test step, but does not expose the connected-test XML summary. Exact workflow commit and XML artifact were not available for inspection in this batch.
- Retain the last detailed connected-test XML baseline recorded by Batch 42.23: 100 tests, 96 passed, 4 failed. The four source fixes are not declared runtime-resolved until the exact matching successful run's XML is inspected.
- Local checks: handoff consistency **125/125**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Study Log source verifiers **32/32**; Python `compileall tools` passed. These are static/source checks only. Android Gradle, JVM, Room/Compose connected tests, lint and APK tasks were not run locally.

# Build and verification status — V3.2 Batch 42.23 (2026-12-12)

## Batch 42.23 verification status

- Latest Android 15 report: 100 connected tests, 96 passed and 4 failed. Addressed the four reported test failures in source: global Open-chip count expectation, invalid dialog-button scrolling, and stable/immediate investigation highlight identity.
- All **32 Study Log source verifiers passed**; unread filter **10/10**; clear confirmation **16/16**; investigation navigation **15/15**; runtime regression contracts **20/20**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency **123/123**; Python `compileall tools` passed.
- Android Gradle/JVM/Room/Compose connected tests, lint and APK assembly were not run locally. The four failures remain pending fresh emulator verification.

## Batch 42.22 verification status

- Reconciled the 100-test connected report against Batch 42.21 source. The 24 failures were in the legacy Study Log Compose suite plus one Exam-history interaction. Identified stale ID/label/read-state/time fixtures and an off-screen Exam-history click, alongside horizontal overflow risk in the legacy screen.
- Changed the legacy list-backed Study Log controls to responsive `FlowRow` wrapping and separated the header actions from the title/subtitle so they remain reachable on narrow screens. Production paged navigation and persistence are untouched.
- Updated affected Compose tests and source verifiers that encoded the old horizontal-scroll/text-selector assumptions. All **32 Study Log verifiers passed**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency **119/119**; Python `compileall tools` passed.
- The supplied emulator report is pre-fix evidence. Android Gradle/JVM/Room/Compose connected tests, lint and APK assembly were not run locally; a fresh CI run is required to establish runtime status.

## Batch 42.21 verification status

- Repaired `verify_v32_study_log_expand_details.py`: the real Compose test already uses `performScrollTo().performClick()` for Show details and Hide details; the previous exact-string verifier rejected those valid modifier chains. The verifier now inspects the named test body and retains checks for both actions and collapsed/expanded/collapsed prompt visibility.
- Focused source checks: expandable details **10/10**; visible expandable details **11/11**; unread filter **9/9**; Study Log search **12/12**; Study Log filters **13/13**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python `compileall tools`: passed.
- No production Kotlin or runtime behavior changed. Android Gradle/JVM/Room/Compose/lint/APK runtime tasks were not run locally; no runtime pass is claimed.

## Batch 42.20 verification status

- Repaired `verify_v32_study_log_unread_filter.py`: the previous exact chain check rejected the existing valid `Open (1)` `performScrollTo().performClick()` interaction. The verifier now scopes assertions to the named Compose test and allows optional scroll modifiers.
- Focused unread-filter source guard: **9/9**; Study Log search: **12/12**; Study Log filters: **13/13**; CI inventory: **4/4 (201 unique commands)**; CI architecture: **9/9**; handoff consistency: **111/111**; Python `compileall tools`: passed.
- No production, Room, migration, backup, schema, FSRS/scheduling or signing changes. Android Gradle/JVM/Room/Compose/lint/APK runtime tasks are not run locally.


## Batch 42.19 verification status

- CI workflow is separated into inventory, static migration guards, static backup/restore guards, static Study Log guards, and general static architecture/feature guards. Android lint, JVM tests, Room/Compose connected tests and APK build remain separate steps.
- The 201 Python CI verifier commands remain unique and are each invoked exactly once.
- `verify_v32_study_log_search.py` no longer rejects valid Compose `performScrollTo().performClick()` chains; it checks the clear-search test body and relevant assertions instead.
- `docs/reference/CI_VERIFICATION_ARCHITECTURE.md` documents what each stage proves and how to triage failures.
- Android Gradle/JVM/Room/Compose/lint/APK runtime tasks were not run locally; GitHub Actions must validate the reorganized workflow. No new migration/backup runtime pass is claimed.


## Batch 42.18 verification status

- `verify_v32_study_log_runtime_regressions.py`: **20/20**.
- `verify_v32_study_log_investigation_navigation.py`: **15/15**.
- `verify_v32_study_log_paged_ui.py`: **23/23**.
- Study Log filters: **13/13**; time range: **13/13**.
- `verify_ci_python_command_inventory.py`: **4/4 (200 unique CI commands)**.
- Python `compileall tools`: passed.
- The latest supplied connected-test baseline is **100 tests / 29 failures** (one Room assertion, 27 Study Log UI tests, one Exam-history rendering test). Batch 42.18 corrects the known unread/resolved fixture expectation, adds explicit scroll-into-view behavior to legacy Study Log UI tests and Exam-history assertions, and makes saved Matching/Ordering rendering independent of optional choices arrays.
- **Not run locally:** Gradle/Kotlin Android build, JVM JUnit, Room/Compose connected tests, lint, APK assembly, emulator or phone acceptance. The 20/20 etc. results are source-contract checks only; no post-fix connected-test pass is claimed.

## Batch 42.17 verification status

- `verify_v32_study_log_runtime_regressions.py`: **18/18**.
- `verify_v32_study_log_investigation_navigation.py`: **15/15**.
- `verify_v32_study_log_paged_ui.py`: **23/23**.
- Study Log clear confirmation **15/15**; filters **13/13**; time range **13/13**; search **13/13**; base failure-log architecture **13/13**; copy diagnostics **10/10**; mark-all-read **10/10**; expandable details **10/10**; expand-visible-details **11/11**; investigation timeline **18/18**; incident comparison **13/13**; final polish **20/20**.
- `verify_current_handoff_consistency.py`: **100/100**; `verify_ci_python_command_inventory.py`: **4/4 (200 unique CI commands)**; Python `compileall tools`: passed.
- A host SQLite statement smoke confirmed the intended global bulk-resolution predicate changes all three matching open rows and leaves zero open matches. This does **not** exercise Android Room's `SupportSQLiteQuery` binding/transaction adapter.
- Android environment inspection: Java is present; Gradle, Gradle Wrapper, Android SDK/ADB and `kotlinc` are absent. Android Gradle/JVM/connected tests cannot be run locally without bootstrapping the toolchain.
- The uploaded emulator report remains the pre-fix evidence: **100 tests, 31 failures**. No post-fix Android test result is available. Date/category filter assertions and Exam-history saved Matching/Ordering rendering remain open pending GitHub Actions. Do not interpret the static checks as connected-test success.

## Batch 42.16 verification status

- Compose Study Log confirmation assertion: source-reviewed and updated to wait for the full expected sentence and match it as a substring; the expected count (2), exact sentence, confirmation action, unresolved-entry retention assertion, and exactly-once cleanup assertion remain intact.
- Numerical-template block identity: **11/11**; Numerical Practice catalogue: **15/15**; Numerical Practice projection: **12/12**; question-format routing: **15/15**; preflight alignment: **9/9**; saved-session rollback: **11/11**.
- CI Python command inventory: **4/4 (199 commands)**; handoff consistency: **94/94**; Python `compileall`: passed.
- These are local static/source checks. Android Gradle/JVM/connected tests: **not run locally**. The change specifically targets the reported connected emulator failure; only a new GitHub Actions run can confirm the runtime result.

## Batch 42.15 verification status

- Numerical-template block identity verifier: **11/11 passed locally**.
- CI Python command inventory: **4/4 passed (199 commands)**.
- Handoff consistency: **93/93 passed locally**.
- Python `compileall`: passed.
- These are static/source checks only; Android Gradle/JVM/connected tests were not run.
- Android Gradle/JVM/connected tests: not run in this environment.

## Batch 42.14 verification status

- Numerical Practice verifier: 15/15 passed locally.
- Handoff consistency: 90/90 passed locally.
- Android Gradle/JVM/connected tests: not run for this verifier-only batch.

## Batch 42.13 verification status

- Rollback verifier: 11/11 passed locally.
- Handoff consistency: 90/90 passed locally.
- Android Gradle/JVM/connected tests: not run in this environment; GitHub Actions must confirm.

## V3.2 Batch 42.11 — Database connected-test regression corrections (2026-12-12)

- Inspected the full Android connected-test XML and per-test Logcat artifacts from the Batch 42.10 run. The run had 34 failures among 100 connected tests: five Room/database assertions, one paginated Study Log Compose timeout, and 28 UI/history rendering assertions. The 378 JVM unit tests, Android-test compilation and emulator startup had succeeded in that run.
- Fixed a real Numerical Practice SQL normalization defect: SQLite's default `trim()` does not remove tabs/newlines. Both the Numerical catalogue row query and template-block projection now normalize ASCII whitespace (tab, LF, VT, FF, CR and space) and case consistently for question type and block kind. The Room regression fixture now includes whitespace-padded mixed-case values to exercise both query paths.
- Fixed Forgotten queue ranking so, after lapse-count and incorrect-count priority, the most recently reviewed/lapsed card is preferred before due-date and stable-ID tie-breaks. This satisfies the existing fresh-session-after-Again contract while leaving the FSRS rating/scheduling calculation and existing session snapshots unchanged.
- Corrected three connected-test fixture/assertion defects revealed by the report: due-queue expected IDs now follow the documented ascending dueAt/id order (including the whitespace-subject row); collection rollback compares against the exact inserted entity rather than constructing a second entity with a new wall-clock `createdAt`; Study Log aggregate/incident assertions now include the fifth concurrent insert already made earlier in that test.
- Focused local source verifiers: Forgotten recovery **19/19**; Numerical Practice projection **12/12**; question-format routing **15/15**; Study queue fast paths **11/11**; handoff consistency was **86/86** before this batch's metadata rollover. Python `compileall` passed. These are source checks, not Android/JUnit execution.
- **Still unresolved from the supplied connected-test run:** the paginated Study Log UI test timeout and 28 UI/history rendering failures. Most of the Study Log failures call the legacy list-backed `StudyLogScreen(logs = ...)` overload, while production navigation uses the repository-backed paginated overload. They require a deliberate test/production-path reconciliation; no assertion was removed or weakened in this batch. The separate Exam-history rendering failure also remains open. GitHub Actions must rerun the connected suite after this batch.
- No Android Gradle/JUnit/instrumentation rerun was possible in this container. No claim is made that the connected tests pass. App 2.1.24/code 28, Room schema 17, JSON backup schema 15, signing/package identity, offline-first behavior, original `StudyForge_Plan.txt` (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`) and no-phone-testing-before-V3.10 policy remain protected.

## V3.2 Batch 42.10 — Compose semantics collection API correction (2026-12-12)

- Inspected the newly uploaded GitHub Actions archive. Migration/backup checks, Android lint and all **378 JVM unit tests** passed; the Android emulator booted. Connected tests still did not execute because `:app:compileDebugAndroidTestKotlin` failed at `StudyQuestionFormatRenderingTest.kt:927` with `Unresolved reference 'onFirst'`.
- Batch 42.09's replacement used `.onFirst()`, which is not part of the Compose `SemanticsNodeInteractionCollection` API available to this project. Replaced the invalid call with indexed collection access: `composeRule.onAllNodesWithText("Show details")[0].performClick()`. This selects the first matching semantics node using the supported collection indexing API and leaves production code unchanged.
- Updated the handoff-consistency verifier to require the supported `onAllNodesWithText(...)[0]` form and reject the unsupported `.onFirst()` call. This is a targeted test-source and verifier correction only.
- CI evidence: `:app:testDebugUnitTest` **BUILD SUCCESSFUL** (378 tests); `:app:lintDebug` **passed**; emulator boot **successful**; connected test compilation **failed before execution**. This environment did not run Gradle/Android SDK or the emulator; GitHub Actions must confirm the correction and run the connected Room/Compose tests.
- Protected app identity/version, Room schema, backup schema, FSRS/scheduling, signing, offline-first behavior and original `StudyForge_Plan.txt` remain unchanged. App 2.1.24/code 28, Room schema 17 and backup schema 15 are preserved. No phone testing before V3.10.

## V3.2 Batch 42.09 — Android instrumentation-test compilation repairs (2026-12-12)

- Supplied GitHub Actions run: migration/backup checks **passed**; `:app:lintDebug` **passed**; `:app:testDebugUnitTest` **passed (378 tests, 0 failures)**; Android emulator **booted**.
- Connected-test stage failed at `:app:compileDebugAndroidTestKotlin` with the Android-test source compilation errors reported in that run. Batch 42.09 repairs those sources. The connected Android/Room runtime tests have not yet run successfully; rerun GitHub Actions to confirm.

## V3.2 Batch 42.08 — Numerical placeholder precision and deterministic generation regression (2026-12-12)

- Corrected the shared placeholder-rendering defect identified by the two remaining NumericalTemplateEngineTest failures. Added mixed-precision regression coverage.
- Source checks and direct Kotlin/JVM smoke are recorded in the Batch 42.08 entry above. The previous GitHub run reported 378 tests with two failures; the complete Android JUnit task has not yet been rerun, so no post-fix JUnit pass is claimed.

## V3.2 Batch 42.07 — Unit-test regressions: version restore, exam grading and numerical display

- Backup question-version integrity: **26/26**; identity/collision remapping: **22/22**.
- Response-grading parity: **19/19**; Numerical MCQ source checks: **11/11**; Exam-history parity: **33/33**.
- Direct Kotlin/JVM Numerical smoke: **7/7 assertions passed**.
- Full `:app:testDebugUnitTest` and Android Gradle/Kotlin/KSP/APK build: **not run locally**; GitHub Actions rerun is required. The supplied CI log reported 376 tests with four failures before these changes; no post-fix JUnit pass is claimed.

## V3.2 Batch 42.06 — Image Occlusion Exam-history label verifier alignment

- Exam-attempt history parity: **33/33 passed**.
- Image Occlusion source checks: **31/31 passed**; feedback: **10/10**; geometry: **11/11**.
- Backup restore batching: **15/15**; optional-row recovery: **66/66**; required-payload safety: **16/16**.
- Kotlin compile regression source checks: **7/7**.
- Handoff consistency: **75/75**; CI inventory: **4/4** (199 commands); Python compileall passed.
- Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly and full GitHub Actions rerun: **pending**.

## V3.2 Batch 42.06 — Image Occlusion Exam-history label verifier alignment

- `python3 tools/verify_v32_backup_restore_batching.py`: **15/15 passed**.
- `python3 tools/verify_backup_optional_row_recovery.py`: **66/66 passed**.
- `python3 tools/verify_v32_backup_restore_required_payload_safety.py`: **16/16 passed**.
- `python3 tools/verify_current_handoff_consistency.py`: **75/75 passed**.
- `python3 tools/verify_ci_python_command_inventory.py`: **4/4 passed** (199 commands).
- Android Gradle/APK/GitHub Actions full rerun: **pending**.

## V3.2 Batch 42.04 — backup verifier alignment

- `python3 tools/verify_backup_optional_row_recovery.py`: **66/66 passed**.\n- `python3 tools/verify_v32_backup_restore_required_payload_safety.py`: **16/16 passed**.\n- `python3 tools/verify_v32_kotlin_compile_regressions.py`: **7/7 passed** (inherited Batch 42.03 source check).
- `python3 tools/verify_current_handoff_consistency.py`: **75/75 passed**.
- `python3 tools/verify_ci_python_command_inventory.py`: **4/4 passed** (199 commands).
- `python3 -m compileall`: **passed**.
- Focused existing checks: backup question identity **8/8**; Study Log paged UI **23/23**; Image Occlusion **31/31**; Image Occlusion feedback **10/10**; Image Occlusion geometry **11/11**; handoff consistency **73/73**; CI inventory **4/4** (**199** unique commands); Python `compileall` passed.
- **Not run:** Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. Gradle, wrapper, Android SDK and ADB are absent in this environment. Static source checks do not prove Android compilation.
- The uploaded workflow log reported the pre-fix compile errors. A fresh GitHub Actions run on this exact source is required to verify the repair.


## V3.2 Batch 42.00 — root Markdown inventory diagnostics

- `python3 tools/verify_current_handoff_consistency.py`: **73/73 passed**. The verifier compares the exact maintained 13-file root Markdown set and reports unexpected/missing filenames.
- `python3 tools/verify_ci_python_command_inventory.py`: **4/4 passed**; **198** unique CI Python commands remain registered.
- `python3 -m compileall -q tools`: passed.
- Local verification is recorded below after execution. This is a Python source guard, not Android build/runtime evidence.
- Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator and phone acceptance remain pending their planned V3.5/V3.9/V3.10 checkpoints. No phone testing before V3.10.


## V3.2 Batch 41.99 — Numerical Practice UI acceptance source (2026-12-11)

- `python3 tools/verify_v32_numerical_practice_ui_acceptance.py`: **10/10 passed**.
- `python3 tools/verify_ci_python_command_inventory.py`: **4/4 passed**, with **198** unique CI Python commands.
- `python3 -m compileall -q tools`: passed.
- Added Android Compose test source for the production Numerical Practice screen, including chapter filtering and changed-value regeneration after an answer. **Not run:** Gradle/Kotlin/KSP compilation, JUnit/Compose instrumentation, Room instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. The Compose test is scheduled to execute at V3.5 CI; no phone testing before V3.10.
- Toolchain recheck: OpenJDK 21 is present; Gradle, ADB and `ANDROID_HOME` are absent. `timeout 75s bash scripts/bootstrap_android_tools.sh` was attempted with the documented official command-line-tools URL but stalled during `apt-get update` against Debian repositories and timed out. No Android build/test was run.
- No production behavior or Room/backup schema/migration, app version/code, FSRS/scheduling, signing/package identity, offline-first behavior, or original plan changes.

# Build and verification status — V3.2 Batch 41.98 (2026-12-11)

## V3.2 Batch 41.98 — V3.5 CI source-preflight guard alignment (2026-12-11)

- Completed a source-level preflight of all 196 Python commands in the Android workflow. Eleven stale static assertions were found and corrected to match the already-implemented repository-backed Study Log screen, canonical question-format routing, numerical template query, saved retry identity, export projection and multipart accessibility branch. The eleven repaired checks were rerun successfully; the other workflow Python commands passed.
- Added and CI-registered `verify_v35_preflight_guard_alignment.py` (9/9). CI inventory is now 197 commands.
- **Android integration checkpoint is not yet passed:** no Gradle/Kotlin/KSP build, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone run was executed locally. Gradle, wrapper, Android SDK and ADB are absent.
- The linked GitHub `main` branch remains at `f892576efbe9e79f1e33d6d91a920f37d17ea0ab` (2026-12-09), older than this source ZIP. Push Batch 41.98 before using GitHub Actions to certify the current source.
- No app/Room/backup version, FSRS, signing/package identity or offline-first behavior changes. Original `StudyForge_Plan.txt` checksum remains unchanged.


## V3.2 Batch 41.97C — Study Log performance evidence and documentation closure (2026-12-11)

- Added a reproducible host SQLite benchmark matching the current Study Log entity/indexes and wired it into CI. It exercises first/next 50-row keyset pages, filtered search, global/category aggregates, incident history/summary, bulk resolve+read and full exact-once export.
- 10k/50k host medians (ms): first page 0.094/0.105; next page 0.101/0.106; filtered search 1.771/13.436; global aggregate 1.326/7.338; category aggregate 1.675/10.615; incident history 1.465/8.172; incident summary 0.425/2.761. Full export verified exactly 10k/50k unique rows in bounded 50-row chunks; Python one-page materialization peak was approximately 24.6 KB at both sizes.
- Query plans retain temporary B-tree work for the `id` ordering tie-break and filtered search sorting; aggregates/grouped summaries scan the table. This is host SQLite evidence only. No speculative index/schema change; actual Room/emulator profiling is required at V3.5/V3.9 before optimizing.
- Updated design contract and acceptance documentation to Room schema 17. App 2.1.24/code 28, Room 17, backup 15, FSRS/scheduling, signing/package identity, offline-first behavior and original plan checksum remain unchanged.
- Not run: Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. No phone testing before V3.10.

## V3.2 Batch 41.97B — Study Log database-backed UI migration (2026-12-11)

- Replaced the production Study Log full-history observer with a database-backed screen using 50-row keyset pages. Resolution, unread, category, relative/custom date, search and sort constraints now feed the SQL query model; stable `(occurredAt, id)` cursor ordering is retained.
- Moved global totals, unread/resolved counts, category counts, recurring question/category incident summaries and 14-day trend/category comparisons to Room aggregate projections. Incident navigation loads all occurrences for the selected question/category independently of the visible page, and two incidents can be compared from their global summaries.
- Preserved distinct bulk scopes: mark-all-read affects the full table; matching actions use the complete SQL filter; page actions touch only loaded rows. Resolve-and-mark-read now uses one filtered SQL update. Reopen remains separate and does not change read state. Resolved-only cleanup remains explicitly confirmed.
- Full diagnostics and privacy-conscious summary exports now iterate bounded keyset chunks inside one Room read transaction, pinning a consistent SQLite snapshot and excluding concurrent backdated inserts/state changes. Page loading includes explicit empty, error/retry and load-more states.
- Added Room runtime regression source for keyset pages, global aggregate/incident parity and complete repository export iteration, plus a Compose production-screen test for the 50-row/load-more flow. Added CI verifier `verify_v32_study_log_paged_ui.py` (23/23), updated the full-table observer guard (23/23), and reconciled three legacy callback verifiers with the production screen. All 31 current Study Log source-verifier scripts passed 92/92 checks; CI inventory passed 4/4 with 195 unique commands; Python compileall passed.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This environment has Kotlin/JDK but no Gradle executable, checked-in wrapper, Android SDK or ADB. Static checks and added runtime-test source are not runtime execution. No phone testing before V3.10.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` changes. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected.

## 2026-12-11 — V3.2 Batch 41.97A Study Log database query foundation

- `verify_v32_study_log_keyset.py`: 16/16 passed. The verifier exercises deterministic keyset behavior on tied timestamps, escaped search wildcards, filtered bulk updates and aggregate counts in host SQLite, alongside source contracts for Room query/repository APIs.
- `python3 -m compileall -q tools`: passed.
- Not run: Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone tests. The new query/repository layer is not yet connected to `StudyLogScreen`; do not treat this as full pagination completion.

# Build and verification status — V3.2 Batch 41.96 (2026-12-11)

## V3.2 Batch 41.96 — backup review-history reference closure (2026-12-11)

- Fixed a real backup-restore cross-record bug: review-log question validation previously reused the set of question IDs referenced by collection links. A valid review log for an incoming question with no collection membership could therefore be rejected even though the question was included in the same backup; conversely, review history should be validated against its own referenced question identities, not an unrelated relationship table.
- Restore now builds a dedicated review-question projection from the incoming question IDs plus only the existing question IDs resolved from Room for the incoming review logs. It then validates review-log IDs, question references and existing log ownership before inserting history. The check remains inside the enclosing Room transaction, so invalid references abort the restore atomically. Self-contained Exam attempts remain independent of live question existence.
- Added a pure projection helper and JUnit cases for incoming unlinked questions, existing question identities and empty projections. Updated the CI-wired review-log integrity verifier to **21/21** and the scoped history identity verifier to **15/15**. Additional focused checks: optional backup-row recovery **66/66**, cross-record consistency **15/15**, scoped relationship IDs **12/12**, restore batching **15/15**, interrupted restore **15/15**, and backup round-trip acceptance **13/13**. Python `compileall` passed.
- Repaired two stale static verifier assumptions: optional-row recovery now checks the current shared semantic validation entry point, and scoped review-history verification checks the dedicated question projection. No backup schema or Room schema change; no history truncation, FSRS, app identity, signing or offline-first changes.
- Study Log database-backed pagination remains deliberately unconverted in this batch: its current global insights, incident timelines, bulk actions and complete exports still consume full-history semantics. A partial `LIMIT` conversion would silently break those behaviors. The complete query/aggregate/export parity implementation remains the final planned source batch.
- These are focused source/static checks, not Android/JUnit runtime results. Android Gradle build, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator and phone acceptance remain pending. No phone testing before V3.10.


## V3.2 Batch 41.95 — Study Log retry identity and unread-state preservation (2026-12-11)

- Fixed a cross-screen lifecycle defect: pressing Retry on a Study Log entry previously marked it read immediately, before the requested source question had been loaded. A deleted/missing source or a subsequent bounded-load failure could therefore leave an unresolved failure silently marked read even though retry did not succeed.
- Retry now passes the original stable question ID without mutating read state. The existing explicit Mark read/Mark unread action remains the only read-state mutation from this screen. The immutable prompt snapshot remains visible in the log, and the Study screen retains bounded retry loading plus explicit missing-source feedback.
- Added Compose regression coverage for retrying a deleted-source identity: exact ID is forwarded, unread state remains unchanged, and the original prompt snapshot remains available. Added CI-wired `verify_v32_study_log_retry_read_state.py` (**8/8**). CI inventory passed **4/4** with **193** unique commands; current handoff consistency passed **57/57**; Python `compileall` passed.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original blueprint changes. This batch's Compose test source is not executed locally; Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain pending the planned checkpoints.

## V3.2 Batch 41.94 — live Exam and reopened-history status parity (2026-12-11)

- Closed a cross-screen consistency defect: legacy/reopened Exam history derived status from non-empty payload text, while the live Exam evaluator derived `answered` from each format's canonical completeness rule. Incomplete Image Occlusion responses and malformed advanced payloads could therefore display as Incorrect in history while the live evaluator counted them Unanswered.
- `AdvancedQuestionResponseRules.status` now uses the same `hasResponse` completeness gate as `ExamQuestionEvaluationRules`, then the same correctness grader. Valid partial Matching/Multi-select responses remain answered and Incorrect; incomplete Image Occlusion and malformed advanced payloads follow the live evaluator's Unanswered result.
- Added JUnit regression coverage for incomplete Image Occlusion live/history parity and malformed advanced payload behavior; retained existing partial Matching, valid Ordering and Multi-select semantics. Added CI-wired `verify_v32_exam_history_evaluator_parity.py` (10/10 source-contract checks).
- Focused source verifiers passed: new history/evaluator parity **10/10**; Exam evaluator **19/19**; Exam history snapshot parity **33/33**; Exam history status **15/15**; advanced response state **12/12**; Study/Exam response grading parity **18/18**; Exam backup snapshot integrity **13/13**; strict Exam snapshot semantics **15/15**; handoff consistency **51/51**; CI inventory **4/4** (**192** unique commands); Python `compileall` passed. These are source/static checks, not JUnit or Android runtime execution.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original blueprint changes. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun in this environment.

## V3.2 Batch 41.93 — strict Exam history semantics for backup restore (2026-12-11)

- Hardened `ExamAttemptSnapshotRules` so present position fields must be exact integral JSON numbers; score fields must be actual finite non-negative JSON numbers; optional text/Boolean fields reject type coercion; saved answer status must match the shared Exam status enum.
- Multipart history now rejects non-array containers, malformed typed fields, unknown status values, invalid numeric awards, and awarded points above the saved possible points. Existing duplicate question/position/part checks and self-contained Numerical snapshot validation remain in place.
- Kept optional-field compatibility: legacy Exam rows without newer fields remain readable, and current `MANUALLY_AWARDED` Multipart rows remain accepted. No Room migration, backup schema change, live-question dependency or history truncation was introduced.
- Added four JUnit regression groups for coercion/fractional fields, status/type mismatches, malformed Multipart awards, and legacy/current compatibility. Added CI-wired `verify_v32_exam_snapshot_semantic_integrity.py` (**15/15**).
- Focused source checks passed: new semantic verifier **15/15**, Exam history parity **33/33**, Exam evaluation **19/19**, Exam status **15/15**, Exam result accessibility **10/10**, backup snapshot integrity **13/13**, backup attempt identity **15/15**, backup round-trip **13/13**, backup history identity scope **13/13**, V3.5 readiness **15/15**, handoff consistency **51/51**, and CI inventory **4/4** (**191** unique Python verifier commands); Python `compileall` passed. Kotlin 1.9/JDK 21 syntax compilation of the changed validator passed against temporary minimal JSON/rule API stubs only; this does not verify Android compilation or real `org.json` runtime behavior. These are static/source checks; Android/JUnit execution remains unverified.
- Environment recheck: OpenJDK 21 and Kotlin compiler 1.9.0 are present; Gradle executable, checked-in wrapper, Android SDK/ADB remain absent. **Not run:** Kotlin/Gradle Android compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. No full 191-command sweep is claimed.
- Protected invariants unchanged: app 2.1.24/code 28, Room schema 17, backup schema 15, registered migrations, FSRS/scheduling, package/signing identity, offline-first behavior, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V3.5/V3.9/V3.10 verification cadence remains unchanged.


## V3.2 Batch 41.92 — Exam history round-trip and strict snapshot validation (2026-12-11)

- Extended the Batch 41.91 Numerical Exam snapshot validator to reject malformed/coerced field types, fractional or out-of-range seeds/template versions, invalid variable identifiers, oversized variable maps, and incomplete/duplicate/invalid MCQ choice sets. Valid numeric-entry attempts and templates with no generated variables remain supported. New snapshots still remain version 1; legacy rows remain readable.
- Added regression coverage for strict snapshot boundaries, numeric-entry compatibility, zero-variable templates, malformed choice sets and the 32-variable bound.
- Added Compose history coverage for saved Multi-select exact-set responses, partial Matching pairs and Ordering sequences, including expected values and persisted status. Added Study Log retry coverage proving the original question ID is sent to retry and the failure prompt/message remain visible.
- Added a Room runtime fixture that persists, closes/reopens the database, and reads back the exact advanced Exam `itemsJson` payload for Multi-select, Matching, Ordering and Multipart records. No Room schema or backup schema change.
- Focused checks: Exam history parity **33/33**; Exam evaluation **19/19**; Exam history status **15/15**; Exam result accessibility **10/10**; backup snapshot integrity **13/13**; backup attempt identity **15/15**; backup history identity **13/13**; V3.5 readiness **15/15**; handoff consistency **48/48**; CI inventory **4/4** (**190** unique Python verifier commands); Python `compileall` passed. Kotlin 1.9/JDK 21 compiled `NumericalTemplateEngine.kt` and `ExamAttemptHistoryRules.kt` against temporary minimal `org.json` compile stubs; this is syntax/host compilation evidence only, not an `org.json` runtime test or Android build.
- Toolchain bootstrap was attempted with the documented official Android command-line-tools URL, but `apt-get update` stalled on Debian repository access and the 75-second attempt timed out. JDK 17, Gradle/Wrapper, Android SDK and ADB remain unavailable. **Not run:** JUnit, Gradle/KSP Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. No full 190-command sweep is claimed.
- Protected invariants unchanged: app 2.1.24/code 28, Room schema 17, backup schema 15, registered migrations, FSRS/scheduling, package/signing identity, offline-first behavior, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V3.5/V3.9/V3.10 verification cadence remains unchanged.

## V3.2 Batch 41.91 — self-contained Exam history and advanced-response parity (2026-12-11)

- Closed a cross-screen history gap for generated Numerical Exam questions. Saved attempt items now carry a versioned, self-contained numerical snapshot: template identity/version, deterministic seed, exact generated variable values, numeric expected result and display unit, generated prompt/explanation, grading tolerances/precision, and the exact generated MCQ labels/correctness. History no longer needs to regenerate an old variant from a question/template that may have been edited or deleted.
- Added strict snapshot construction checks for template identity/version, finite generated values and tolerance data, and one-correct-choice integrity. A structural validator distinguishes complete new snapshots from legacy attempts; old rows remain readable and show a clear seed-only legacy note rather than pretending missing values were saved.
- Improved Image Occlusion attempt history to show authored region labels alongside stable region IDs. Expanded Multipart history rows to show per-part status, the awarded/possible points, whether the award was manual, the automatic score, and submitted/expected responses.
- Added three JUnit regression tests for exact generated Numerical values and grading context, generated choice persistence, and malformed/mismatched snapshot rejection. Added CI-wired `verify_v32_exam_attempt_history_parity.py` (**19/19**).
- Focused static/source checks passed: history parity **23/23**; Exam evaluation **19/19**; handoff consistency **44/44**; V3.5 readiness **15/15**; CI inventory **4/4** (**190** unique Python commands); Python `compileall` passed. These checks do not execute Android/JUnit code.
- **Not run:** Kotlin/Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. The current environment lacks Gradle/Wrapper and Android SDK/ADB. No full 190-command suite sweep is claimed.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

## V3.2 Batch 41.90 — shared Exam response evaluation and weighted-result consistency (2026-12-11)

- Consolidated timed-Exam response completeness, grading, earned/possible points and saved answer status into `ExamQuestionEvaluationRules`. Ordinary and registered advanced formats delegate to the same canonical response/grading rules used by Study; generated Numerical attempts can supply their verified attempt-specific result.
- Multipart evaluation remains keyed by persisted part IDs and delegates to `MultipartExamRules`, preserving per-part points, tolerances, accepted answers and examiner-awarded partial credit. Non-finite manual awards remain unable to add credit. The same evaluation now drives the Exam UI's answered count, score totals and persisted attempt `answerStatus`, avoiding disagreement between the displayed result and saved history.
- Removed duplicated Exam introduction copy and corrected the supported-format description to include the implemented Image Occlusion path and all current eligible question families.
- Added four JUnit regression cases for advanced-format unanswered/partial/correct states, weighted Multipart partial credit, generated Numerical grading and non-finite manual awards. Added CI-wired `verify_v32_exam_question_evaluation.py` (**19/19**). These JUnit cases are source coverage until Android CI executes them.
- Focused source checks passed: Exam evaluation **19/19**; handoff consistency **40/40**; CI inventory **4/4** (**189** unique commands); authoring parity **18/18**; advanced payload strictness **12/12**; Multipart grading **11/11**; backup payload semantics **17/17**; saved-version envelope **11/11**; canonical Study routing **9/9**; type canonicalization **9/9**; format lifecycle **30/30**; Numerical lifecycle **15/15**; Derivation integrity **12/12**; Derivation payload **10/10**; Derivation practice **21/21**; Matching/Ordering **27/27**; Image Occlusion **31/31**; version semantic completeness **15/15**; V3.5 checkpoint readiness **15/15**. Python `compileall` passed. These are focused static/source checks, not a full 189-command sweep.
- **Not run:** Kotlin/Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. The current container has OpenJDK 21 but no Gradle executable, checked-in Gradle wrapper, Android SDK (`ANDROID_HOME` is unset), or ADB. No full CI verifier inventory sweep is claimed.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

- Closed a real authoring-to-persistence validation gap: the editor previously had format-specific inline checks, but its final save boundary did not consistently require the same complete payload relationships enforced by Question Pack, backup restore and saved-version recovery. Added `QuestionAuthoringRules.validateForAuthoring` as the shared final gate.
- The shared gate validates MCQ/True-False option membership, Multi-select answer sets, Matching/Ordering payloads, Cloze deletions, Numerical template decoding and declared placeholders, required Derivation blocks, required Multipart parts, Image Occlusion region/media/accessibility integrity, plus all structured blocks and parts.
- The editor now calls the shared gate after constructing the final `QuestionEntity` and before invoking persistence. A failed validation remains in the editor with an error; it does not invoke the save callback. Existing backup and version-recovery paths continue to use the same lower-level authoring rules.
- Added a broad JUnit regression group covering valid and invalid Numerical, Derivation, Multipart, Cloze, MCQ, True/False, Multi-select, Matching, Ordering and Image Occlusion authoring payloads. Added CI-wired `verify_v32_authoring_payload_parity.py` (**18/18**).
- Focused source checks passed: authoring payload parity **18/18**, CI Python command inventory **4/4** (**188** unique commands), current handoff consistency **36/36**; Python `compileall` passed. Related pre-existing format, backup and recovery verifiers are retained in CI.
- **Not run:** Kotlin/Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. The new JUnit group is source coverage only until Android CI executes it; no full 188-command sweep is claimed.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

## V3.2 Batch 41.88 — saved-version snapshot envelope and cross-path recovery integrity (2026-12-10)

- Hardened the saved question-version boundary before format-specific semantic validation. Snapshot owner identity must be a nonblank string matching the requested question; all persisted scalar content fields and the `contentBlocks`, `parts`, and `collectionIds` arrays must be present with the expected JSON types. This prevents restore fallbacks from borrowing current scalar values or silently clearing omitted child collections from a damaged historical snapshot.
- Added stable child-record integrity checks: content-block and Multipart row IDs must be nonblank and unique; positions must be integral, in-range, non-negative and unique; collection IDs must be nonblank strings and unique. Snapshot payloads are capped at the same 20 MB boundary used by backup preflight.
- Added three JUnit regression groups for missing/wrong-type envelope fields, duplicate/blank child identity and positions, invalid collection IDs, wrong owners and oversized snapshots. Added CI verifier `verify_v32_version_snapshot_envelope_integrity.py` (**11/11**).
- Focused checks passed: new envelope verifier **11/11**, version semantic completeness **15/15**, version snapshot integrity **12/12**, backup payload semantics **17/17**, backup advanced integrity **12/12**, backup round-trip **13/13**, backup history identity scope **13/13**, CI inventory **4/4** (**187** unique Python commands), handoff consistency **36/36**, V3.5 readiness **15/15**; Python `compileall` passed.
- **Not run:** Kotlin/Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. Regression tests are source-only until Android CI executes them; the complete 187-command suite was not run as one sweep.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

---


- Extended saved-version preflight to reuse the complete authoring validators for MCQ/True-False answer membership, Cloze deletion syntax, Numerical template presence/codec/placeholders, required Derivation blocks, Multipart parts, Image Occlusion media, and existing Multi-select/Matching/Ordering/rich-block rules. A damaged historical snapshot can no longer pass merely because its remaining blocks are individually valid.
- Hardened historical Multipart restoration: absent legacy grading fields retain documented defaults, while present-but-malformed points/tolerances remain invalid and are rejected instead of being silently replaced with permissive defaults.
- Corrected editor collection state after version restore so it reflects only collection links that survived the transaction's deleted-collection filtering.
- Added JUnit regression source for valid/missing/undefined-variable Numerical templates, malformed Cloze, missing Multipart parts, invalid points/tolerances, legacy snapshots with absent grading fields, and MCQ answer membership. Added CI verifier `verify_v32_version_snapshot_semantic_completeness.py` (**15/15**).
- Focused source verifiers passed: version snapshot integrity **12/12**, backup version identity **26/26**, restore ordering **13/13**, collision remap **12/12**, idempotent restore **11/11**, backup payload semantics **17/17**, new snapshot semantic completeness **15/15**, CI inventory **4/4** with **186** unique Python commands. Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The JUnit cases are regression source only; source verifiers do not prove Android runtime behavior. The full 186-command suite was not run as one sweep.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

---

## Previous build status — V3.2 Batch 41.86

## V3.2 Batch 41.86 — complete question-payload semantics for backup restore (2026-12-10)

- Expanded backup preflight from record identity/relationship checks to cross-format semantic validation before the Room transaction. A complete content-block snapshot now requires Numerical questions to have exactly one decodable numerical template with valid declared placeholders, Derivation questions to retain a structured DERIVATION block, and Image Occlusion questions to retain their validated embedded diagram. A complete parts snapshot now requires Multipart questions to contain at least one valid part.
- Reused the same shared authoring validators for Question Pack imports: MCQ/True-False unique options and answer membership, Cloze deletion syntax, Numerical template association/codec/placeholders, Derivation block requirements, and Multipart part requirements. This reduces drift between JSON backup and Question Pack acceptance.
- Backup preflight now validates imported rich blocks and multipart part fields. Invalid multipart points/tolerances are rejected rather than silently rewritten to defaults. Required format-to-payload relationships are gated on complete schema-8+ snapshots, so missing or partially malformed optional legacy arrays are not misread as intentional clears. All checks run before the restore transaction; backup schema remains 15.
- Added JUnit regression source for valid/missing/malformed Numerical templates, legacy-padded template block kind, wrong-type template attachment, Derivation/Multi-part missing-payload behavior, partial-snapshot compatibility, invalid multipart part fields, MCQ answer membership and Cloze syntax. Added CI verifier `verify_v32_backup_question_payload_semantics.py` (**17/17**).
- Focused source verifiers passed: backup advanced integrity **12/12**, new payload semantics **17/17**, backup round-trip **13/13**, restore required-payload safety **16/16**, backup question identity **8/8**, question-version integrity **26/26**, Derivation integrity **12/12**, Derivation payload integrity **10/10**, Derivation practice **21/21**, Numerical template block identity **11/11**, Numerical template lifecycle **15/15**, Numerical Practice **15/15**, Question Pack **27/27**, format lifecycle canonicalization **30/30**, format type canonicalization **9/9**, CI inventory **4/4** with **185** unique Python commands. Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The new JUnit tests are source coverage only until Android CI executes them. The full 185-command CI suite was not run as one sweep.

## Environment limitation — Batch 41.86

- Live inspection: OpenJDK 21.0.12 and Kotlin compiler 1.9 are present. No `./gradlew` wrapper, system `gradle`, Android SDK or ADB is available in this workspace. Therefore no Android/Kotlin project compilation or JUnit execution was possible; source verifiers are not substitutes for those gates.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

---


## V3.2 Batch 41.85 — Numerical template content-block identity hardening (2026-12-10)

- Closed a remaining numerical-template lifecycle inconsistency: legacy/imported `numerical_template` content-block kinds with mixed case plus surrounding tabs/newlines/spaces were recognized by some Kotlin paths but missed by exact/`lower()` Room queries and a few authoring payload-size checks.
- Added `NumericalTemplateCodec.isTemplateBlockKind`, a single trim + case-insensitive predicate. Applied it to codec lookup/duplicate detection, authoring normalization and payload bounds, repository save/load, editor validation/update, and Question Pack import/draft conversion. Room catalogue and template-only hydration now use `lower(trim(kind))`, retaining the lightweight projection and bounded ID-chunk loading.
- Added unit regressions for padded/mixed-case block kinds, lossless large-payload normalization, and duplicate padded template blocks. Extended Room instrumentation source to store a padded/mixed-case kind and verify both catalogue discovery and template-only hydration. Added CI verifier `verify_v32_numerical_template_block_identity.py` (**11/11**).
- Updated earlier lifecycle/projection source verifiers to assert the stronger trim-aware contract. Focused checks passed: numerical engine **17/17**, integration **10/10**, numerical MCQ **11/11**, Numerical Practice **15/15**, regeneration **14/14**, template lifecycle **15/15**, block identity **11/11**, practice projection **12/12**, Derivation payload integrity **10/10**, Derivation integrity **12/12**, Derivation practice **21/21**, format rendering **37/37**. CI inventory passed **4/4** with **184** unique commands; Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The Room test is regression source only until Android CI runs.
- No schema/migration/app version/backup version/FSRS/scheduling/signing/offline-first/original-plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

---


## V3.2 Batch 41.84 — canonical question-format lifecycle consistency (2026-12-10)

- Extended canonical question-format handling across the full lifecycle: Room Library page/count queries, Study queue fast/general paths, Exam eligibility, saved in-memory filters, editor initialization, CSV/Anki import/export and table import. Legacy registered type casing and ASCII whitespace now resolve consistently; imported and same-format edited values retain their original type spelling.
- Added JUnit regression source for CSV/Anki, Library and saved Study filters, plus Room instrumentation source for Library counts and filtered/unfiltered Study queues. New CI-wired source verifier passed **30/30**; direct Kotlin/JVM registry smoke passed **5/5**; format-rendering verifier passed **37/37**; advanced-format canonicalization verifier passed **9/9**; CI inventory passed **4/4** with **183** unique commands; Python `compileall` passed.
- **Not run:** JUnit, Gradle/KSP Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. Registry smoke compiled only `QuestionFormatRegistry.kt` with Kotlin/JVM; it is not a project build.
- The full CI Python inventory contains 183 unique verifier commands. Focused compatibility verifiers were refreshed where older assertions still expected pre-41.83 exact-type dispatch; this keeps the regression suite aligned with canonical runtime routing rather than weakening its behavior checks.
- Synthetic host SQLite scalability benchmark remained healthy after the whitespace-aware query predicates: **18/18** checks at **10,000** rows and **18/18** at **50,000** rows, with the expected due/updated ordering indexes. These are host SQLite measurements, not Android Room/device performance evidence.
- A full sequential run of all 183 CI Python commands was attempted but the session hit its 300-second execution limit before an aggregate result was available; no full-suite pass is claimed. The focused checks listed above did complete.
- Toolchain bootstrap was attempted using `scripts/bootstrap_android_tools.sh` and the documented official command-line-tools URL; `apt-get update` timed out before installation. The environment remains JDK 21/Kotlin 1.9.0 with no JDK 17, Gradle executable/Wrapper, Android SDK or ADB. No Android build was attempted.

- No schema/migration/app version/backup version/FSRS/scheduling/signing/offline-first/original-plan change. V3.5/V3.9/V3.10 checkpoints remain unchanged.

---

## V3.2 Batch 41.83 — canonical runtime routing for legacy question types (2026-12-10)

- Closed a remaining cross-layer gap after Batch 41.81: Study rendering/grading, required-payload preloading, Study Log retry, and timed Exam payload selection/eligibility now resolve registered types through `QuestionFormatRegistry` instead of relying on exact persisted-string casing/whitespace. The normal queue and retry paths use canonical runtime copies only; Room values are not rewritten.
- Added a Compose regression source case for a Matching question stored as `  mAtChInG  ` and expanded the format-rendering guard. Added CI-wired `verify_v32_study_format_canonical_routing.py` (**9/9**); format rendering verifier passed **37/37**; numerical integration verifier passed **10/10**. Advanced-format canonicalization **9/9**, derivation payload integrity **10/10**, derivation integrity **12/12**, derivation practice **21/21**, numerical engine **17/17**, numerical MCQ **11/11**, numerical practice **15/15**, CI inventory **4/4** with **182** unique commands, and Python `compileall` passed.
- **Not run:** JUnit, Gradle/KSP Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The current environment has JDK 21 but no Gradle executable/Wrapper or Android SDK/ADB; this is source/static evidence, not Android acceptance.
- No schema/migration/app version/backup version/FSRS/scheduling/signing/offline-first/original-plan change. V3.5/V3.9/V3.10 verification cadence remains unchanged.

- Fixed derivation payload integrity: `DerivationRules.validateSource` now rejects any nonblank malformed line instead of allowing `parse` to silently drop it when other valid steps exist. Both structured authoring validation and backup/import derivation validation use the strict source validator.
- Made derivation editor serialization lossless for literal pipe (`|`) and broken-bar (`¦`) characters while retaining the existing five-column, line-oriented legacy representation. Existing legacy single broken-bar escapes decode to the intended pipe; new literal broken bars are doubled before serialization.
- Added JUnit regression source for mixed malformed lines, strict block/import validation, and delimiter round-tripping. Added CI-wired `verify_v32_derivation_payload_integrity.py` (**10/10**).
- Direct Kotlin/JVM compile of `DerivationRules.kt` plus smoke harness passed **4/4** assertions: current serializer round-trip, strict mixed-line rejection, valid legacy multi-line acceptance, and decoding a pre-existing broken-bar pipe escape. Python verifier passed **10/10**; Python compileall and CI inventory checks are recorded separately below.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. Local environment still lacks Gradle wrapper/executable and Android SDK/ADB. This is source/JVM evidence, not Android acceptance.
- No Room/backup schema, migration, app version/code, FSRS/scheduling, signing, offline-first behavior, or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

---

# Build and verification status — V3.2 Batch 41.81 (2026-12-10)

- Closed a cross-layer consistency gap for legacy/noncanonical question type strings. `AdvancedQuestionResponseRules` now resolves registered formats through `QuestionFormatRegistry` before completeness and correctness dispatch, preventing registered advanced types with harmless casing/whitespace differences from falling through to generic string grading.
- Backup/import authoring validation now uses the same canonical type resolution for Multi-select, Matching, Ordering and Image Occlusion. Matching/Ordering malformed options are rejected once the type is recognized; unknown future types remain outside these format-specific validators.
- Added JUnit regression source covering mixed-case/whitespace advanced-format grading and import validation, including Image Occlusion's required embedded-image gate. No payload format or stored question type is rewritten; no schema, migration, scheduler, FSRS, backup version, app version, or offline-first behavior changed.
- Added CI-wired `verify_v32_format_type_canonicalization.py` (**9/9**). Focused source verifiers passed: Multi-select **22/22**, Matching/Ordering **27/27**, format rendering **33/33**, Multipart grading **11/11**, Derivation integrity **11/11**, Derivation practice **21/21**, Derivation editor **15/15**, Image Occlusion **31/31**, canonicalization **9/9** (combined **180/180**). CI inventory passed **4/4** with **180** unique Python verifier commands; Python `compileall` passed.
- JUnit, Gradle/Kotlin Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator and phone acceptance were **not run**. The local environment has Kotlin 1.9/JDK 21 but no Gradle executable/Wrapper or Android SDK/ADB. V3.5/V3.9/V3.10 verification cadence remains unchanged.

---

- Fixed numerical MCQ distractor generation for answers near zero: variable deterministic magnitudes now provide more than two possible distractors and remain outside grading tolerance. Expanded the SI unit registry for common Physics quantities, dimension-safe conversions, aliases, superscripts and case-sensitive prefixes. Kelvin only; Celsius/Fahrenheit remain unsupported pending affine-offset conversion.
- Direct Kotlin 1.9/JVM compile + smoke: **18/18 unit conversions** and **1,000/1,000** deterministic Physics generation/MCQ cases passed. Focused CI source verifiers: numerical engine **17/17**, MCQ **11/11**, numerical integration **10/10**, Numerical Practice **15/15**, template persistence **9/9**, expression precedence **9/9**, scientific notation **11/11**, CI inventory **4/4** (179 commands). Python `compileall` passed.
- Added JUnit regression source for small-answer distractors, high tolerance, SI prefix case sensitivity, derived-unit conversions and a 1,000-seed property-style sweep; JUnit was **not run**. **Not run:** Gradle/Kotlin Android build, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance.
- No schema/migration/app version/FSRS/scheduling/signing/offline-first/original-plan change. V3.5/V3.9/V3.10 checkpoints remain unchanged.

---

- `verify_v32_study_session_snapshot_restore.py`: **16/16** source-contract checks passed. It verifies bounded Study queue repository wiring, saved-state queue IDs/fingerprint/readiness, correct treatment of empty snapshots, explicit Retry invalidation, separate DueNew/DueReview caps, ordered card hydration, and matching Room runtime test coverage.
- Focused source checks passed: V3.0 Study snapshot integration **11/11**; Study UI performance contract passed; Study queue fast paths **11/11**; Study question loading **29/29**; Study failure/retry architecture **13/13**; Room migration 16→17 verifier passed; bounded ID-set queries **15/15**; handoff consistency **21/21**; CI inventory **4/4** (179 commands now registered). `python3 -m compileall -q tools` passed. Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator and phone acceptance were **not run**.
- No schema/migration/version/FSRS/scheduling/signing/offline-first change. `StudyForge_Plan.txt` checksum remains protected. V3.5/V3.9/V3.10 checkpoints remain unchanged.

---

- Executed all 178 Python verifier commands in the updated Android workflow in bounded groups. The initial pass identified two stale saved-session backup assertions; after updating them to the current bounded stable-ID reconciliation path, both passed: forgotten-session backup round-trip **10/10** and saved-session collection restore **13/13**. The remaining workflow verifiers passed in their respective groups.
- Added and ran `verify_ci_python_command_inventory.py`: **4/4**. It confirms all workflow Python verifier paths exist, invocations are unique, and the saved-session backup checks remain registered. Android workflow inventory is **178** Python commands; all **178/178** passed.
- `python3 -m compileall -q tools`: passed. `verify_current_handoff_consistency.py` updated for Batch 41.78 and passed. Original plan checksum verified: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- This is source/CI-verifier verification only. **Not run:** Android Gradle/KSP compilation, Android JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator, or phone acceptance. Local environment still lacks the Android Gradle toolchain. No app runtime, schema, version, FSRS/scheduling, signing or offline-first behavior changed.

---

# Build and verification status — V3.2 Batch 41.78 (2026-12-10)

- Added Room/repository fast paths for unfiltered Due/DueNew/DueReview and All Study snapshots. Routing is gated on every filter being default; all filtered, randomized and weakest-order cases retain the general query. The due path uses stable dueAt/id ordering and the existing index; All uses updatedAt/id ordering. No schema migration or scheduler behavior change.
- Added Room runtime coverage for due eligibility, New/Review separation, unsupported Numerical exclusion, equal-due-time ID tie-breaking, whitespace-filter fallback, All ordering and future-card exclusion; test source is added but not executed locally. New CI static verifier passed **11/11**.
- Expanded synthetic host SQLite benchmark: **17/17 checks at 10,000** and **17/17 at 50,000**; DueNew, DueReview and All query plans use expected ordering indexes without temporary ORDER BY trees. Host timings are not Android performance evidence. Python compileall and targeted source verifiers passed.
- **Not run:** Android Gradle/KSP, JUnit, Room instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. Local environment still lacks Gradle/Android SDK. No Room/backup schema, app version, FSRS/scheduling, signing, offline-first or plan checksum change. V3.5/V3.9/V3.10 cadence remains.

- Fixed a concrete source defect in Library bulk collection edits: the handler referenced an out-of-scope `validIds` variable. It now validates only the collection IDs referenced by the selected questions plus the target collection, using bounded 900-ID Room lookups. Dangling historical links are filtered through a pure, tested rule before membership updates; edits remain transactional and versioned.
- Added `CollectionMembershipRules.retainExisting` and two JUnit regression cases for dangling IDs, stable ordering, duplicates, and empty available-ID sets. JUnit was not run locally.
- Aligned CI-wired static regression verifiers with the current bounded implementation rather than obsolete full-table/one-row-write assumptions: backup question-version identity projection and batched insertion, optional backup-link validation, saved-filter/session collection reconciliation, bulk Library collection membership, bulk selection hydration, and current V2 source-integrity checks.
- Focused static checks passed: backup cross-record **15/15**; optional-row recovery **66/66**; preset/collection reconciliation **13/13**; handoff consistency **18/18**; current V2 source integrity passed; schema-12 compatibility passed; bulk collection and bulk selection source contracts passed. Python `compileall` passed. Kotlin 1.9 compiled `CollectionMembershipRules.kt`; a direct JVM smoke harness passed **3/3** assertions.
- A broad sweep of all CI-listed Python verifiers exceeded the 300-second command limit; it is not claimed as passed. The previous attempt to run every historical `verify_*.py` also included intentionally obsolete release-version scripts and is not a valid current-CI result.
- **Not run:** Android Gradle/KSP compilation, Android JUnit, Room instrumentation, lint, APK assembly, GitHub Actions, emulator, or physical-device acceptance. This environment has OpenJDK 21 and Kotlin compiler 1.9, but no Gradle executable/wrapper or Android SDK/ADB. Phone testing remains deferred until V3.10.
- No Room/backup schema, migration, app version, versionCode, FSRS/scheduling, signing, offline-first, or Study Log scope change. `StudyForge_Plan.txt` remains byte-for-byte unchanged. V3.5 remains the first broad Android checkpoint; V3.9 later regression; V3.10 device acceptance.

---

# Build and verification status — V3.2 Batch 41.75 (2026-12-10)

- Added CI-wired `verify_v35_checkpoint_readiness.py`: **15/15** checks passed. It protects lint, complete JVM tests, Room/Compose connected instrumentation, debug/release APK assembly, 10k/50k benchmark invocation, report/APK artifact uploads, and V3.9/V3.10 cadence.
- Synthetic host SQLite benchmark: **10,000 questions 9/9** and **50,000 questions 9/9**. Query timings are host-Python measurements only and are not Android Room/device performance evidence.
- Existing handoff consistency verifier: **16/16**; `python3 -m compileall -q tools` passed.
- **Not run:** Android/Kotlin/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, GitHub Actions execution, emulator, or physical-device acceptance. Live environment has OpenJDK 21 only; Java 17, Gradle/Wrapper, Android SDK/ADB and KVM are unavailable. Ran `scripts/bootstrap_android_tools.sh` with the documented official Android command-line-tools URL; the bootstrap stopped during `apt-get update` after the 45-second command timeout while Debian repositories remained unreachable. No toolchain component was installed. Do not claim Android gates passed.
- No production runtime, Room/backup schema, migrations, app version, FSRS/scheduling, signing, offline-first, timeout or navigation behavior changed. V3.5 remains the first broad Android checkpoint; V3.9 later regression; V3.10 phone acceptance.

---

# Build and verification status — V3.2 Batch 41.74 (2026-12-10)

- Follow-up audit found `DEVELOPMENT_LOG.md` had been replaced by a duplicate build-status record in the recent cumulative ZIPs. Restored the last known genuine log from Batch 41.70 and reconstructed Batches 41.71–41.73. This corrects a documentation-history loss that the prior audit guard had failed to detect.
- Strengthened `verify_current_handoff_consistency.py` to require the current development-log heading and verify preceding batch entries. Result: **16/16**. Python compileall, project-plan checksum, root-doc count, ZIP checksums and archive integrity are verified for this source package.
- **Not run:** Android/Kotlin/KSP compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution, populated-data Android benchmarks or physical-device testing. The local Android toolchain/network limitations remain; V3.5/V3.9/V3.10 gates are unchanged.
- App **2.1.24 / code 28**, Room schema **17**, backup schema **15**, migrations, FSRS/scheduling, package/signing, offline-first behavior, required-payload timeout and navigation invariants remain protected. `StudyForge_Plan.txt` checksum remains unchanged.

---

# Build and verification status — V3.2 Batch 41.73 (2026-12-10)

- `verify_current_handoff_consistency.py`: **12/12** checks passed after correcting the stale master-plan marker. It is registered in `.github/workflows/android-apk.yml`.
- `python3 -m compileall -q tools` and the focused current-batch regression/readiness checks passed (listed in this batch report). A broad attempt to execute every verifier in one local sweep exceeded the command time limit; it is **not** reported as a pass.
- Focused verification results for Batch 41.73: handoff consistency **12/12**; V3 acceptance verifier paths **6/6**; V3 Batch 5 readiness **10/10**; V3 final-acceptance preparation **11/11**; release 2.1.24 integrity **passed**; backup schema 15 **passed**; optional rich-content retry **9/9**; Study loading **29/29**; Study format rendering **33/33**; Study failure-log architecture **13/13**; bounded-load contract **11/11**; Mega Batch 2 closure **42/42**; backup snapshot scalability **13/13**; remaining full-scan budget **24/24**. Python `compileall` passed.
- Android Kotlin/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution and physical-device testing remain unrun. The local environment still lacks JDK 17, Gradle, Android SDK/ADB and KVM; prior network/DNS bootstrap attempts were blocked.
- Protected app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, required-payload timeout and navigation invariants remain unchanged. V3.5/V3.9 Android checkpoints and V3.10 phone acceptance remain in force.

---

# Build and verification status — V3.2 Batch 41.72 (2026-12-10)

- Fixed optional Study rich-content failure recovery. Ordinary cards remain answerable, now disclose when supplemental blocks failed to load, and offer an in-card retry that clears stale cache/error state and reuses the bounded current/next-card hydration flow. Required Derivation, Image Occlusion, Numerical and Multipart payload behavior is unchanged.
- Added a Compose regression for fail → visible warning → retry → successful rich-content rendering, plus CI-wired `verify_v32_optional_rich_content_retry.py` (9/9). Updated existing Study loading verifier (29/29) and format-rendering verifier (33/33).
- `python3 -m compileall -q tools` and targeted source verifiers passed. Android Compose regression source was added but not run locally. Android Kotlin/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution and physical-device testing were not run. The environment has OpenJDK 21 only; JDK 17, Gradle, Android SDK and ADB remain unavailable. APT and direct external downloads fail because DNS/network access is unavailable. No `/dev/kvm` is exposed.
- No Room/backup schema, migration, app version, FSRS, scheduling, package/signing, offline-first, retry timeout or navigation invariant was changed. `StudyForge_Plan.txt` remains byte-for-byte protected. V3.5 is still the first broad Android verification checkpoint; V3.9 later regression; V3.10 phone acceptance.

---

# Build and verification status — V3.2 Batch 41.71 (2026-12-10)

- Fixed two stale file references in CI-wired V3 acceptance preparation scripts after documentation consolidation: the final acceptance verifier now reads `docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md`, and the V3.0 Batch 5 readiness verifier reads its preserved historical record in `docs/archive/LEGACY_BATCH_RECORDS.md`. Both previously raised `FileNotFoundError` before checking their contracts.
- Added `verify_v3_acceptance_verifier_paths.py` and registered it before the dependent checks in Android CI. Path-integrity verifier passed **6/6**; V3 Batch 5 readiness passed **10/10**; V3 final acceptance preparation passed **11/11**; Python `compileall` passed.
- This is a CI/static-verifier reliability fix only: no production runtime, Room schema, backup schema, app version, FSRS, signing, or navigation behavior changed.
- **Not run:** Android/Kotlin/KSP build, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution, populated-data performance benchmarks, or physical-device testing. The environment currently has OpenJDK 21 is present but Java 17, Gradle executable/wrapper, Android SDK tools, and ADB are absent; an `apt-get update` bootstrap attempt timed out while contacting Debian repositories, so installation could not proceed.
- Protected app **2.1.24 / code 28**, Room **17**, backup schema **15**, migrations, and `StudyForge_Plan.txt` SHA-256 remain unchanged. V3.5 remains the first broad Android verification checkpoint; V3.9 is the later regression checkpoint and phone acceptance remains V3.10.

---

# Build and verification status — V3.2 Batch 41.70 (2026-12-10)

- **Mega Batch 2 closed:** three-update sequence 41.68–41.70 is complete. Batch 41.70 adds a CI-wired closure verifier and a full-history Study Log pagination contract; it makes no runtime/schema change.
- **Batch 41.70 checks passed:** closure **42/42**; remaining full-scan budget **24/24**; backup snapshot **13/13**; full-table/Study Log **23/23**; bounded ID sets **15/15**; tag keyset batching **13/13**; bulk Question Pack/tag writes **14/14**; bulk Library edits **15/15**; unused unbounded DAO API removal **20/20**; bounded load contract **11/11**; Library tag counts **8/8**; root observer budget **6/6**; screen-scoped observers **18/18**; Numerical Practice projection **12/12**; backup restore batching **15/15**; backup restore projection/version batching **16/16**. Python `compileall` passed.
- During the audit, the existing backup-restore batching verifier was found to assert a removed full-table ID query. Its expectation now correctly checks the bounded ID-only query for incoming referenced question IDs; corrected verifier passes **15/15**. This was a stale test expectation, not a production-code defect.
- `StudyForge_Plan.txt` SHA-256 verified unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. App **2.1.24 / code 28**, Room **17**, backup schema **15**, migrations, FSRS/scheduling, package/signing identity and offline-first behavior remain unchanged.
- **Not run:** Android/Kotlin/KSP compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution, 10k/50k Android device benchmarks, or physical-device testing. Static Python source checks do not substitute for these gates.
- **V3.5 readiness gates:** run the full Android CI workflow on this exact cumulative source; resolve any Kotlin/KSP/Compose compile failures; pass the complete JUnit and Room instrumentation suites including migrations and backup/restore integrity; run lint and APK assembly; inspect 10k/50k query/performance evidence; record the CI run/commit/artifacts. Do not request phone acceptance before V3.10. V3.9 remains the later regression checkpoint.
- Study Log pagination remains intentionally deferred until all complete-history consumers are database-backed; see `docs/reference/STUDY_LOG_DATABASE_PAGINATION_DESIGN.md`. Do not silently truncate history.

---

# Build and verification status — V3.2 Batch 41.69 (2026-12-10)

- Added CI-wired `verify_v32_remaining_full_scan_budget.py`. It passed **24/24** checks covering the eleven remaining full-table entity reads, single-transaction backup capture, snapshot-only serialization, 900-ID relationship hydration chunks, and Study Log history guarantees.
- This is a source audit/regression gate; no runtime code or schema changed. Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution, and physical-device testing were **not run**.
- App **2.1.24 / code 28**, Room **17**, backup schema **15**, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, timeout and navigation invariants remain unchanged. `StudyForge_Plan.txt` remains protected byte-for-byte.

---

# Build and verification status — V3.2 Batch 41.68 (2026-12-10)

- Added `verify_v32_backup_snapshot_scalability.py` and registered it in Android CI. The 13 checks protect complete backup table coverage, one-transaction snapshot capture, JSON serialization from the captured snapshot, schema version 15, and bulk CSV question writes. This is a static regression guardrail; backup runtime behavior is unchanged.
- Backup snapshot guardrail passed **13/13**; Study Log/full-table guardrail **23/23**; bounded ID-set queries **15/15**; tag-maintenance keyset batching **13/13**; Python `compileall` passed.
- **Not run:** Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution, or physical-device testing.
- App **2.1.24 / code 28**, Room **17**, backup schema **15**, migrations, FSRS/scheduling, package/signing identity and offline-first behavior unchanged. `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Phone acceptance remains V3.10; strategic Android checkpoints remain V3.5 and V3.9.

---

# Build and verification status — V3.2 Batch 41.67 (2026-12-10)

- Made Study Log history ordering deterministic when multiple failures share a timestamp: `occurredAt DESC, id DESC`. Added a Room instrumentation regression source for the tie-break.
- Extended the full-table-read CI guardrail to ensure the Study Log's complete history remains subscribed only on its own screen and rendered through `LazyColumn`; the full history is intentionally not truncated because search, filters, insights and exports depend on it. Database-level Study Log pagination remains a separate design task that must preserve those semantics.
- Extended guardrail passed **23/23**. Android instrumentation test source was added but **not executed**. No Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, CI confirmation or physical-device test was run.
- App **2.1.24 / code 28**, Room **17**, backup schema **15**, migrations, FSRS/scheduling, package/signing identity and offline-first behavior unchanged. Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- User phone acceptance remains deferred to V3.10; strategic Android checkpoints remain V3.5 and V3.9.

---

# Build and verification status — V3.2 Batch 41.66 (2026-12-10)

- Added CI regression coverage for bounded ID-set reads: Study queue cap, 900-ID chunking, stable hydration order, retry hydration, and bounded relationship/dependency reads across snapshot, restore, import, collection, and Numerical Practice paths. No runtime behavior or schema changed.
- Batch 41.66 bounded ID-query guardrail: **15/15**. Tag-maintenance keyset batching: **13/13**. Full-table read guardrails: **19/19**. Bounded load contract: **11/11**. Python `compileall` passed.
- Cumulative recent checks include Question Pack/tag writes **14/14**, Library bulk edits **15/15**, unused unbounded DAO API removal **20/20**, Library tag-count batching **8/8**, root observation budget **6/6**, and screen-scoped observers **18/18**.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. App **2.1.24 / code 28**, Room **17**, and backup schema **15** unchanged.
- **Not run:** Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions confirmation, or physical-device tests. This update is source/static-verification only. User phone acceptance remains deferred to V3.10; strategic Android checkpoints remain V3.5 and V3.9.
- Detailed historical batch evidence is consolidated in `docs/archive/LEGACY_BATCH_RECORDS.md`; raw generated `.log` transcripts are not retained.

---

# Build and verification status — V3.2 Batch 41.8 (2026-12-09)

- Added a Room-backed Forgotten Study mode for previously lapsed questions (`lapseCount > 0`), deterministic repeat-lapse priority, Study chip/overlay access, and saved-session support. Added unit and Room instrumentation regression source plus a 13-check verifier wired into CI.
- Forgotten verifier passed 13/13; navigation and Study UI performance verifiers passed; host SQLite filter/order smoke passed; Python compileall, release 2.1.24, backup schema 15, V2 source integrity, V3 acceptance preparation and Study Log closure checks passed. Original plan checksum unchanged.
- Android compile/lint/JUnit/Room instrumentation/APK/emulator/TalkBack/device tests were not run: no JDK 17, Gradle/Wrapper, Android SDK or ADB in this environment. GitHub Actions remains required.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, retry/timeout, package/signing identity, offline-first behavior and full-width overlay navigation. User testing remains deferred until V3.10; V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; checks: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.44 (2026-12-09)

- Final planned Study Log update after Batch 41.7.43. Added inclusive local-calendar custom date-range filtering (`YYYY-MM-DD`), invalid/partial/reversed-range handling (invalid input yields no records), composition with existing filters/search/sort/exports, clear/reset and quick-preset behavior, and stale incident comparison/investigation state cleanup. Added two Compose regressions and a 20-check CI-wired verifier.
- Focused Study Log checks passed **361/361 across 28 scripts**; Python compileall passed; format rendering passed 33/33; navigation, release 2.1.24, backup schema 15, V2 source-integrity and V3 paging checks passed. Standalone Kotlin/JVM date-range helper smoke passed 5/5 in Asia/Karachi. Original plan checksum unchanged.
- Environment: OpenJDK 21.0.12.1 and kotlinc-jvm 1.9.0; no JDK 17, Gradle executable/Wrapper, Android SDK or ADB. Android compile/lint/JUnit/instrumentation/APK/emulator/TalkBack/device checks were not run locally; GitHub Actions remains required.
- User defers personal intermediate-patch testing until V3.10. The planned Study Log feature sequence is complete; no more routine Study Log batches unless a concrete defect is found. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; focused output: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.43 (2026-12-09)

- Added a read-only comparison for two recurring Study Log incidents. It reports occurrence counts, resolved/unresolved totals, elapsed first-to-latest span and which incident is more frequent (duration breaks count ties). Added selection controls, a clear action, Compose regression coverage and a 13-check CI-wired source verifier. Corrected the aggregate summary's recurring-question-group count to output a numeric value.
- Focused Study Log checks passed **341/341 across 27 scripts**; Python compileall passed; format rendering passed 33/33; navigation, release 2.1.24, backup schema 15, V2 source-integrity and V3 paging checks passed. Original plan checksum unchanged.
- Environment: OpenJDK 21.0.12.1; no JDK 17, Gradle executable/Wrapper, Android SDK or ADB. Android compile/lint/JUnit/instrumentation/APK/emulator/TalkBack/device checks were not run locally; GitHub Actions remains required.
- User defers personal intermediate-patch testing until V3.10. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; focused output: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.42 (2026-12-09)

- Added Study Log recurring-incident navigation: Investigate latest, presentation-filter reset to expose the full incident, chronological Previous/Next traversal, scroll-to-target, active-entry highlight and Close. Stable log IDs are retained in the read-only timeline model. Added a Compose regression, a 15-check CI-wired navigation verifier, and updated timeline/sort verifiers.
- All 26 focused Study Log source verifiers passed **328/328**; Python compileall passed; format rendering passed 33/33. Navigation layout, release 2.1.24, V2 source integrity, backup schema 15 and V3 paging checks passed. Original plan checksum unchanged.
- Environment recheck: OpenJDK 21.0.12.1 present; JDK 17, Gradle executable/Wrapper, Android SDK and ADB unavailable. Android compile/lint/JUnit/instrumentation/APK/emulator/TalkBack/device checks were not run. GitHub Actions remains the Android build/runtime gate.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, retry behavior, 3-second required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal intermediate testing until V3.10. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; focused output: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.41 (2026-12-09)

- Added a read-only recurring-incident investigation timeline to Study Log Failure insights. Repeated exact `(questionId, failureCategory)` groups show first/latest timestamps, total occurrences, resolved/unresolved counts and up to three chronological event timestamps; groups are deterministically ordered and capped at five. Added a Compose regression and CI-wired 16-check verifier; refreshed the sort verifier for the helper's deterministic timestamp/ID ordering.
- All 25 focused Study Log source verifiers passed **311/311**; Python compileall passed. Format rendering passed 33/33; navigation, release 2.1.24, V2 source integrity, backup schema 15 and V3 paging checks passed. Original plan checksum unchanged.
- Toolchain bootstrap was attempted with the documented official Android command-line-tools URL but timed out after 90 seconds during `apt-get update` (`deb.debian.org` repeatedly returned `Ign`). OpenJDK 21.0.12.1 is present; JDK 17, Gradle/Wrapper, Android SDK and ADB remain unavailable. Android compile/lint/JUnit/instrumentation/APK/emulator/TalkBack/device checks were not run; GitHub Actions remains the Android build/runtime gate.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, retry behavior, 3-second required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal intermediate testing until V3.10. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; focused output: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.40 (2026-12-09)

- Extended privacy-conscious Copy summary with counts of recurring `(questionId, failureCategory)` patterns and recurring categories (2+ visible occurrences), including deterministic aggregate category rows and explicit zero values for empty summaries. No question IDs, prompts, messages, pair identities or course labels are exported. Existing full diagnostics export is unchanged.
- Extended Compose clipboard regression and the CI-wired summary verifier to 19 checks. See `docs/archive/LEGACY_BATCH_RECORDS.md` and `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Focused verifier totals and compileall results are recorded in `docs/archive/LEGACY_BATCH_RECORDS.md` and the verification report. Original plan checksum unchanged; app 2.1.24/code 28, Room 17 and backup schema 15 preserved.
- Environment: OpenJDK 21.0.12.1; no JDK 17, Gradle executable/Wrapper, Android SDK or ADB. Android compile/lint/JUnit/instrumentation/APK/emulator/TalkBack/device checks were not run locally; GitHub Actions remains required.
- User defers personal intermediate-patch testing until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

- Added per-category comparisons between the current and preceding seven-day UTC periods, including current/previous counts and deltas; previous-period-only categories remain visible with zero current failures. Added aggregate recurring-category alerts for categories with at least two recent failures, labeled increasing/decreasing/unchanged. Existing question-level insights and all Study Log actions remain.
- Added/extended Compose regression coverage and CI verifier `verify_v32_study_log_category_trends.py` (15 checks). All 23 focused Study Log source verifiers passed **276/276**; Python compileall passed; format rendering passed 33/33; navigation, release 2.1.24, backup schema 15, V3 paging and V2 source-integrity checks passed.
- Original `StudyForge_Plan.txt` SHA-256 unchanged; app 2.1.24/code 28, Room 17, backup schema 15 preserved. No migration, persistence, FSRS, scheduling, retry or required-payload timeout changes.
- Environment: OpenJDK 21.0.12.1; no Gradle executable/Wrapper, Android SDK or ADB. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and device checks were not run. GitHub Actions remains the Android compile/runtime gate.
- User defers personal intermediate-patch testing until V3.10. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; focused output: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.33 (2026-12-09)

- Added a presentation-only Study Log failure-category filter with category counts, an All categories control, composability with resolution/unread/search/sort, category-specific empty-state guidance, reset-view integration, and stable Compose test tags. Added a Compose regression and a 13-check CI-wired verifier; updated existing search/unread source verifiers for the extended filter pipeline. No persistence or FSRS behavior changed.
- All 18 focused Study Log source verifiers passed **202/202**; the new category-filter verifier passed 13/13. `python3 -m compileall -q tools` passed. Original plan checksum unchanged; app 2.1.24/code 28, Room 17 and backup schema 15 preserved.
- Environment check: OpenJDK 21.0.12.1 is present; JDK 17, Gradle/Wrapper, Android SDK and ADB are unavailable. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and device checks were not run. GitHub Actions remains the Android build/runtime gate.
- User defers personal intermediate-patch testing until V3.10. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; focused output: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.29 (2026-12-09)

- Added filtered-result `Mark visible resolved (n)` to Study Log. Only unresolved IDs from the current `visibleLogs` result reach the existing `onMarkResolved` callback; already-resolved matches and filtered-out unresolved records are protected. The bulk-action row is horizontally scrollable. Added a Compose regression and an 11-check CI-wired verifier.
- All 14 Study Log verifiers passed **152/152**; Failure Log architecture 13/13; format-rendering source checks 33/33. Release 2.1.24, backup schema 15, V2 source integrity and V3 static acceptance-preparation checks passed. Python compileall exited 0. Original plan checksum unchanged.
- Toolchain bootstrap was attempted but stopped because JDK 17 is missing and this process is non-root. OpenJDK 21 is present; no Gradle wrapper/global Gradle, Android SDK or ADB is available. Android compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and device checks were not run. GitHub Actions must execute the new Compose regression and full connected suite.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan hash. Intermediate phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; focused output: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.28 (2026-12-09)

- Added filtered-result `Mark visible unread (n)` to Study Log. It marks only read records in the current narrowed `visibleLogs` set using the existing Room-backed callback; search and resolution filters compose with the action. Added count-aware accessibility semantics, a Compose regression, and a 10-check verifier wired into Android CI. No schema/migration change.
- Focused source checks passed **187/187 across 15 scripts**; release 2.1.24, backup schema 15, V2 source integrity and V3 static acceptance-preparation checks passed. Python compileall passed. Original plan checksum unchanged.
- OpenJDK 21.0.12.1 is present; no executable Gradle wrapper, global Gradle or ADB is available. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and device tests were not run locally. GitHub Actions remains the Android execution gate.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migration chain, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior and full-width overlay navigation. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`; focused output: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.27 (2026-12-08)

- Added filtered-result `Mark visible read (n)` to Study Log. It marks only unread records in the current narrowed visible list after resolution filters and search; the existing global `Mark all read` remains unchanged. Added count-aware accessibility text, a Compose regression for search + Resolved filter composition, and a 10-check verifier wired into Android CI.
- Study Log source verifiers passed 141/141 across 13 scripts; Failure Log architecture 13/13; format-rendering source checks 33/33. Release 2.1.24, backup schema 15, migration 16→17, V2 source integrity and V3 final-acceptance preparation verifiers passed. Python compileall passed. Original plan checksum unchanged.
- Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and device tests were not run locally. GitHub Actions must execute the new Compose regression and connected suite.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migration chain, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior and full-width overlay navigation. V4 remains planning-only; V3 acceptance remains open.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.26 (2026-12-08)

- Added an individual `Mark unread` action for read Study Log entries, paired with the existing `Mark read` action for unread entries. Connected it to a targeted Room update of `isRead = 0`; no schema or migration change. Added a Compose regression for both transitions and resolved/unread independence, plus a 10-check CI-wired verifier.
- Study Log focused source verifiers passed 131/131 across 12 scripts; `python3 -m compileall -q tools` passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and device tests were not run locally. GitHub Actions must compile and execute the new Compose regression and full connected suite.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior and full-width overlay navigation. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.25 (2026-12-08)

- Added `Copy visible (n)` to export the exact filtered/sorted Study Log result set, including complete diagnostics for each visible entry. Added a Compose clipboard regression proving search-filtered-out records are excluded, plus an 11-check CI-wired source verifier.
- Focused source checks passed 185/185 across thirteen count-bearing verifiers; release metadata and backup-schema checks passed; Python compileall passed.
- Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and device tests were not run locally. No Gradle wrapper/global Gradle or Android SDK/ADB are available; GitHub Actions must run the new Compose regression and full connected suite.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan hash. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.19 (2026-12-08)

- Added Study Log text search across question ID, prompt, question type, subject, chapter, failure category and error message. Search composes with All/Open/Resolved filters; includes clear action and a no-match state. Added Compose regressions and CI source verifier.
- Focused source checks: search 13/13, filters 13/13, cleanup confirmation 14/14, retry accessibility 11/11, Study loading 28/28, Failure Log 13/13, format rendering 33/33 (**125/125 total**). Python compileall passed; release/version, backup-schema, navigation-layout and V2 source-integrity gates also passed.
- Not run locally: Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, TalkBack or physical-device tests. OpenJDK 21.0.12.1 is present; JDK 17, Gradle/Wrapper, Android SDK and ADB are absent. The documented `scripts/bootstrap_android_tools.sh` was attempted with the official command-line-tools archive URL, but timed out after 90 seconds during APT repository refresh (`deb.debian.org` returned repeated `Ign`). GitHub Actions remains responsible for Android compilation and connected-test execution. User defers personal testing of intermediate patches until V3 is complete.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior, overlay navigation and original plan hash. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.18 (2026-12-08)

- Added presentation-only Study Log filters (All/Open/Resolved), live category counts, horizontally scrollable controls, and a helpful empty state for a category with no entries. Added Compose regression tests and a CI-wired source verifier.
- Filtering does not change stored logs, read/resolved status, retry behavior, or cleanup semantics.
- Focused source checks passed: filters 13/13, cleanup confirmation 14/14, retry accessibility 11/11, Study loading 28/28, Failure Log 13/13 and format rendering 33/33 (**112/112**). Additional release/version, backup, Room migration, CI wiring and V2 integrity gates passed; Python compileall passed.
- Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly and device/TalkBack checks were not run locally. The user has requested to defer personal testing until all V3 patches are complete; this batch does not ask for intermediate device testing.
- Preserved app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior, overlay navigation and original plan hash. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.17 (2026-12-08)

- Added two targeted Compose instrumentation regressions for Study Log resolved-entry cleanup: Cancel verifies no cleanup callback; confirmation verifies singular/plural count copy, exactly one callback invocation, and that unresolved entries remain visible. Production code/DAO are unchanged. Existing connected Android test workflow executes the test class.
- Focused source checks: cleanup confirmation 14/14, retry accessibility 11/11, Study loading 28/28, Failure Log 13/13, format rendering 33/33 (**99/99 total**). Python compileall passed.
- Not run locally: Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, TalkBack or physical-device tests. GitHub Actions must compile and execute the new Compose tests. User's all-format device testing remains accepted; no repeat requested.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior, overlay navigation and original plan hash. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.16 (2026-12-08)

- Added a confirmation dialog to the Study Log's resolved-entry cleanup. `Clear resolved` is hidden when there are no resolved records; confirmation shows the current count, explains unresolved records are retained, and requires `Delete resolved`. Cancel/dismiss performs no deletion. Existing DAO SQL remains `WHERE isResolved = 1`.
- Focused source checks: cleanup confirmation 8/8, retry accessibility 11/11, Study loading 28/28, Failure Log 13/13, format rendering 33/33 (93/93 total). Python compileall passed.
- Not run: Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, TalkBack or physical-device tests. Local Android toolchain remains unavailable; GitHub Actions is required. The user has already tested all question formats on device, so no broad repeat is requested for this isolated Study Log change.
- Preserved app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, 3-second required-payload timeout, package/signing identity, offline-first behavior, overlay navigation and original plan hash. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build status addendum — V3.2 Batch 41.7.12 (2026-12-08)

- Fixed Study Log retry failure recovery. A failed/empty one-question hydration now displays a visible error, retains the requested question ID and offers `Retry this question`; the retry request is consumed only after successful hydration.
- Added a Compose regression that forces the first retry attempt to return no card, presses the retry action, then verifies the same requested ID succeeds on the second attempt.
- Focused source checks: Study loading 27/27, bounded-load contract 11/11, Study Failure Log 13/13, format rendering 33/33 — **84/84 passed**. `python3 -m compileall -q tools` passed.
- Android build/Compose instrumentation not run locally: JDK 21 is present, but Gradle/Gradle Wrapper, Android SDK and ADB are absent. GitHub Actions must validate the new Compose regression. Static checks are not Android runtime evidence.
- App 2.1.24/code 28, Room 17, backup schema 15, 3-second required-payload deadline, FSRS/scheduling, package/signing identity, migrations and original StudyForge_Plan.txt checksum remain unchanged.


## Build status addendum — Batch 41.7.11 bounded-load contract hardening (2026-12-08)

- Added BoundedLoad unit-test cases for cancellation cleanup after timeout, exception-to-visible-failure mapping, blank-message fallback and rejection of non-positive deadlines. Existing success, timeout and caller-cancellation cases are retained.
- Added `tools/verify_bounded_load_contract.py` to the workflow's lightweight verifier phase.
- This batch adds test source and a static source-contract check only. It does not establish that Android JUnit tests compiled or executed. No Gradle/emulator run was started for this isolated test-coverage change.
- The earlier Batch 41.7.10 acceptance gate remains open: GitHub Actions must pass `requiredDerivationTimeoutIsLoggedAsTimeout`, all 16 Room runtime tests and the complete connected suite.
# Build and verification status — V3.2 Batch 41.7.10 (2026-12-08)

- Investigated the Batch 41.7.9 connected-test rerun: the Derivation timeout test still recorded `TIMEOUT`, but its elapsed-duration assertion remained below 2,500 ms.
- Identified that `BoundedLoad.run` created `withTimeoutOrNull` in the Compose caller context even though the test's artificial delay ran on a background dispatcher. This could mix a caller/test clock for the timeout with real elapsed time for the delay.
- Updated `BoundedLoad.run` to establish `Dispatchers.IO` before creating the timeout scope. The timeout timer and the suspending payload read now share the IO real-time dispatcher. Parent cancellation and visible failure handling are preserved.
- Simplified the timeout test fixture to a cancellable five-second delay; the production helper now owns the dispatcher boundary. The 3,000 ms deadline and 2,500 ms minimum-duration assertion remain unchanged. Monotonic `SystemClock.elapsedRealtime()` measurements from Batch 41.7.9 remain.
- Focused checks: renderer 33/33; Study loading 22/22; Study Failure Log 13/13; Python compileall exit 0. The unrelated spreadsheet-runtime warm-up warning appeared on stderr, but all commands returned exit 0. See `docs/archive/LEGACY_BATCH_RECORDS.md` and `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected tests, APK assembly and physical-device acceptance were not run. Gradle, wrapper, Android SDK and ADB are absent in this environment.
- Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.9 (2026-12-08)

- Investigated the supplied connected-test report: 36/37 tests passed. The sole failure was `requiredDerivationTimeoutIsLoggedAsTimeout` at line 191; its `TIMEOUT` category assertion passed, but the recorded elapsed-duration assertion failed.
- Updated the timeout test fixture to run its artificial five-second cancellable delay on `Dispatchers.Default`, independent of Compose/UI-thread scheduling.
- Replaced wall-clock elapsed-duration calculations for Study rich-content and Multipart payload reads with monotonic Android `SystemClock.elapsedRealtime()`.
- Preserved the 3-second deadline, automatic skip, persistent Study Log, selected-question retry, source question, and FSRS/review behavior. No schema, backup, version, signing, or package identity changes.
- Focused checks: renderer 32/32; Study loading 22/22; Study Log architecture 13/13; Python compileall exit 0. See `docs/archive/LEGACY_BATCH_RECORDS.md` and `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected tests, APK assembly and physical-device acceptance were not run. Java/Javac 21.0.12.1 are present; Gradle, wrapper, Android SDK and ADB are absent. `/dev/kvm` is absent. A 60-second bootstrap attempt timed out during Debian APT repository refresh.
- Preserve app 2.1.24/code 28, Room 17, backup schema 15, all prior migrations, FSRS/scheduling, signing/package identity, offline-first behavior, overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.8 (2026-12-08)

- Implemented the user-approved 3-second timed payload-loading policy and persistent Study Log. Required payload failures/timeouts are recorded with question metadata, failure category, reason, duration and timestamp; failed questions are removed only from the active in-memory session queue, not deleted from Library or graded. No FSRS/review update occurs for a skipped question.
- Added a Log destination to the existing overlay navigation and a small red unread indicator on the navigation control and Log menu item. Log entries can be marked read/resolved, resolved entries can be cleared, and an individual question can be retried from Log in an isolated one-question Study queue.
- Added Room `study_failure_logs`, indexes, and additive migration 16->17. Backup JSON schema remains 15; app version 2.1.24/code 28 remains unchanged.
- Focused checks: renderer 31/31; loading 22/22; Study Log architecture 13/13; exact migration SQL SQLite smoke passed; Batch 8 readiness 9/9; V3 final acceptance preparation 11/11; V2 source integrity passed; Python compileall passed.
- Android Gradle/Compose compilation, lint, JUnit, Room runtime/connected instrumentation, APK assembly and physical-device acceptance were not run. `bash scripts/bootstrap_android_tools.sh` was attempted but APT repository refresh timed out; Java 21 is present but Gradle, wrapper, Android SDK and ADB are absent. See `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Preserve original `StudyForge_Plan.txt` unchanged; V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.7 (2026-12-07)

- Fixed the exact compile blocker in the supplied Actions log: `StudyQuestionFormatRenderingTest.kt:137:73` called `assertDoesNotExist()` on an `onAllNodesWithText` collection. It now uses `fetchSemanticsNodes().isEmpty()`; single-node `assertDoesNotExist()` assertions remain valid.
- This batch changes the actual Study UI, unlike 41.7.6: the parent question card stays visible while Derivation/Image Occlusion details or Multipart child parts load/retry. The indicator and status are local to the missing details. Retry now says `Retry details` / `Retry parts` and invalidates only the failed payload source.
- Empty or malformed required Derivation payloads and invalid/missing Image Occlusion image payloads now become explicit retryable errors instead of a blank success state. Added controlled, gated Compose retry tests for Derivation and Multipart, plus a missing-required-Derivation case.
- Focused static checks: renderer 32/32; Study loading 23/23; `python3 -m compileall -q tools` passed. Full output: `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Not run: Android Kotlin/Compose compile, lint, JUnit, Room/connected instrumentation or APK assembly. The Android toolchain bootstrap stopped because `apt-get update` timed out against the configured Debian repositories; Gradle/Android SDK/ADB are still unavailable. GitHub Actions must confirm compilation and runtime behavior.
- Protected invariants unchanged: app 2.1.24/code 28, Room 16, backup 15, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation and original plan hash. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7.6 (2026-12-07)

- Used the uploaded connected-test XML/logcat artifact to isolate the remaining failure: `failedRequiredDerivationContentCanBeRetried` reaches the loader-invocation wait, then times out waiting for Retry UI at test line 128. The other 31/32 tests passed, including all 16 Room runtime tests.
- Fixed the regression fixture's nondeterminism: automatic/restarted content reads continue to fail until the test explicitly enables recovery immediately before clicking Retry. The test asserts the Derivation step is absent before retry and rendered after the successful structured-payload retry. No production Kotlin changed.
- Focused renderer verifier: 29/29; Python compileall passed. Batch 41.7.5's CI report artifact upload remains enabled.
- Not run: Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly or device tests. No Gradle executable/wrapper or Android SDK/ADB is available here. GitHub Actions must confirm the fix.
- Protected invariants unchanged: app 2.1.24/code 28, Room 16, backup 15, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation and original plan hash. V4 remains planning-only.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.7 (2026-12-03)

- Corrected the remaining Study loading gate. The base question card now renders while supplemental rich-content blocks load; Multipart child parts are committed first and do not wait for the rich-content query. Multipart loading/error/retry state is local to the parts area. Image decoding is off the Compose UI thread.
- Added 15 Compose instrumentation test methods covering all 11 registered question formats (Flashcard, MCQ, True/False, Multi-select, Cloze, Matching, Ordering, Multipart, Derivation, Numerical Practice and Image Occlusion) plus four loading/recovery cases. They are included in the existing emulator `connectedDebugAndroidTest` job but have not been run locally.
- All 80 Python commands explicitly listed in `.github/workflows/android-apk.yml` passed in four groups of 20. Focused verifiers passed: Study loading 19/19, question renderer coverage 21/21, Question Pack 27/27, typed routing 15/15, numerical integration 10/10, Study/Exam numerical flow 11/11 and Batch 7 readiness 9/9. Python compileall and standalone Kotlin `BoundedLoad` success/timeout/cancellation smoke passed.
- Not run: Android lint, Kotlin/Compose compilation, JUnit, Room/Compose instrumentation, APK assembly or physical-device testing. The environment has no Gradle executable/wrapper or Android SDK/ADB. GitHub Actions must execute the new 15-test Compose matrix before runtime acceptance.
- Protected invariants unchanged: app 2.1.24/code 28, Room 16, backup 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; test matrix: `docs/archive/LEGACY_BATCH_RECORDS.md`; CI sweep: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

# Build and verification status — V3.2 Batch 41.3 (2026-12-03)

- Fixed numerical template kind normalization/decoding across the Library, Question Pack and Numerical Practice lifecycle. Legacy uppercase `NUMERICAL_TEMPLATE` blocks remain readable; new saves use canonical lowercase. Draft cards now open the template editor; malformed templates cannot be silently saved.
- Exam requires a Verified, decodable and generatable template. Constraint retries and one shared deterministic attempt keep generated prompt, answer and optional MCQ choices consistent; numeric-entry fallback is available when an MCQ set cannot be generated.
- All 77/77 Python verifier scripts wired into the Android workflow passed in three bounded groups; the separate `benchmark_v3_scalability.py` command was excluded. New lifecycle verifier: 15/15; refreshed Study/Exam MCQ-flow verifier: 11/11. Python compileall and standalone Kotlin engine/attempt smoke passed. See `docs/archive/LEGACY_BATCH_RECORDS.md` and `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Not run: Android Gradle/Compose/Kotlin build, lint, JUnit, Room instrumentation, APK assembly or physical-device tests. This environment has no Gradle executable/wrapper or Android SDK/ADB. GitHub Actions and device testing remain required.
- Protected values unchanged: app 2.1.24/code 28, Room 16, backup 15, migrations, FSRS/scheduling, package/signing identity and original `StudyForge_Plan.txt`. V4 remains planning-only.

---

# Build and verification status — V3.2 Batch 41.2.2 (2026-12-02)

- Corrected two stale CI source-contract verifiers that expected question type strings to be hard-coded in `StudyDatabase.kt`, despite Batch 41.2's approved `QuestionFormatRegistry` architecture. Matching/Ordering and Image Occlusion Exam support are verified through registry declarations -> repository allow-list -> parameterized Room SQL.
- Matching/Ordering verifier: 27/27 passed. Image Occlusion verifier: 31/31 passed. All 77 Python commands explicitly listed in `.github/workflows/android-apk.yml` passed in locally executed batches, including the scalability benchmark. `python3 -m compileall -q tools` passed. See `docs/archive/LEGACY_BATCH_RECORDS.md` and `docs/archive/LEGACY_BATCH_RECORDS.md`.
- No production Kotlin or SQL changed. No Room/backup schema, migration, FSRS/scheduling, app version, signing/package identity or original plan changes.
- Not run: Android Gradle/Kotlin/Compose build, lint, JUnit, Room instrumentation, APK assembly or physical-device tests. This environment has no Gradle executable, Gradle wrapper or Android SDK/ADB. GitHub Actions remains the authoritative Android build/runtime gate.

---

# Build and verification status — V3.2 Batch 41.2 (2026-12-01)

- Implemented typed question-format routing through `QuestionFormatRegistry`. Standard Study queues use a registry allow-list; Numerical and unregistered types are excluded. Exam eligibility uses its own registry list and retains multipart questions backed by child rows.
- Numerical template JSON is no longer rendered as generic text. Numerical Practice loads both Draft and Verified templates and exposes separate Needs review / Practice lanes. Only Verified templates generate variants and are graded.
- Targeted verifiers passed: routing 15/15; Question Pack 27/27; numerical integration 10/10; numerical practice 15/15; Study/Exam flow 11/11; accessibility 16/16; numerical recovery/accessibility 9/9. Standalone Kotlin registry and SQLite predicate smoke checks passed. `python3 -m compileall -q tools` passed.
- Added Room runtime coverage for numerical Draft catalogue inclusion and exclusion from standard Review. This test was not executed locally.
- Not run: Android compile, lint, JUnit, Room instrumentation, APK assembly or physical-device tests. No Gradle executable/wrapper or Android SDK/ADB is available. See `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15; no migration, FSRS/scheduling, signing/package identity or original plan changes. V4 remains planning-only.

---

# Build and verification status — V3.2 Batch 41.1 (2026-12-01)

- Device screenshots from the user's Batch 41 test revealed a false rejection of a valid numerical question and missing Multipart parts in normal Study. Source corrections now escape both placeholder braces, render variable values without duplicated units in the sample, and load/render child multipart rows in the Study card.
- Numerical content is still intentionally imported as Draft. The app now explains that each template must be reviewed and marked Verified before it appears in Numerical Practice; the importer safety boundary was not weakened.
- Android CI's 75 Python source-verifier commands passed (excluding its separate benchmark command). The updated Question Pack verifier passed 27/27. Standalone Kotlin engine smoke compile/run passed for speed = 100 km / 2 h = 50 km/h and correct prompt/explanation substitution. Host SQLite scalability benchmark passed at 10k and 50k.
- Not run: Android Gradle/Kotlin/Compose build, lint, JUnit, Room instrumentation, APK assembly, emulator, physical-device import and TalkBack. There is no Gradle executable/wrapper or Android SDK/ADB in this environment; only JDK 21 is installed. These remain required CI/device gates.
- Batch 41.1 is not runtime-accepted yet. Install the resulting CI APK and test `samples/studyforge-batch41-regression-suite.sfq.json` (fresh `sfq41b-` IDs avoid collision with the earlier imported Batch 41 test entries); expected preview: 17 total, 10 valid, 1 in-pack duplicate, 4 invalid, 1 unsupported Image Occlusion, 1 unsupported rich-content block. Verify that all valid questions are Drafts, numerical templates require local re-verification, and multipart children render in Study.
- Protected metadata unchanged: app 2.1.24/code 28, Room 16, backup 15; no migration/schema changes; FSRS/scheduling, signing/package identity and original `StudyForge_Plan.txt` preserved. V4 remains planning-only.

---

# Batch 39 addendum — Unit-test fixture correction (2026-11-28)

CI evidence: 245 unit tests completed, 1 failed. The failing test was `QuestionVersionRulesTest.savedVersionValidationRejectsMalformedDerivationAndImageOcclusionContent` at line 94. Its input `bad|only` is accepted by the existing parser as a title plus equation, so the test expectation was incorrect. Batch 39 changes only the test fixture to `malformed-without-an-equation`; production behavior is unchanged. See `docs/archive/LEGACY_BATCH_RECORDS.md`.

Local Android Gradle/JUnit execution remains unavailable. The actual unit-test task must be rerun in GitHub Actions before closing this failure.

---

# Build and verification status — V3.2 Batch 38 (2026-11-28)

- User reports GitHub Actions fails at `:app:testDebugUnitTest`, but supplied log excerpt contains only the Gradle task-level failure and no failing test name, assertion, exception or stack trace. No source fix can be safely inferred. Request detailed failing-test output before changing code. See `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Batch 38 makes no source-code changes. Archive root folder renamed to `StudyForge/` at user request; all files retained. Checksums regenerated and verified; ZIP integrity passed.
- Batch 37's 73/73 non-benchmark Python static checks remain the latest static evidence. They do not validate Android unit-test execution.
- Android `:app:testDebugUnitTest` remains failed/unresolved pending detailed test output. Do not mark V3 acceptance complete.

# Build and verification status — V3.2 Batch 37 (2026-11-28)

- Fixed three missing required `QuestionEntity.answer` arguments in `QuestionVersionRulesTest.kt`, resolving the exact source omissions reported by the user for `:app:compileDebugUnitTestKotlin`. No production source was changed.
- All **73/73 non-benchmark** Python checks wired into Android CI passed in bounded runs. Workflow command 31 (`benchmark_v3_scalability.py`) was not rerun in this batch. `python3 -m compileall -q tools` passed; caches removed. See `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Android Gradle unit-test compilation/execution was not run locally. The environment lacks Gradle/Wrapper and Android SDK and has JDK 21 rather than required JDK 17. GitHub Actions must confirm `:app:compileDebugUnitTestKotlin` and `:app:testDebugUnitTest`.
- V3 remains not release-ready. No production code, app version 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, migrations, signing/package identity or original `StudyForge_Plan.txt` changes.

# Build and verification status — V3.2 Batch 35 (2026-11-28)

- Batch 35 Image Occlusion/multipart accessibility verifier: 12/12 passed. The complete Android-workflow Python gate contains 74 checks; all 74 passed. The 10k/50k scalability benchmark completed successfully in a separate run. Stale Cloze, advanced-interaction and Matching group verifier expectations were updated to match the current supported source behavior and then passed.
- These are static/source and host benchmark checks only. No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, GitHub Actions run, APK or physical-device/TalkBack test was performed.
- Static source checks do not establish Kotlin compilation or runtime behavior.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15; FSRS/scheduling and signing identity unchanged.

# Build and verification status — V3.2 Batch 34 (2026-11-28)

- Batch 34 targeted verifier: 10/10 passed. Full V3 verifier sweep: **50/50 scripts passed**; all 50 are present in the Android CI workflow. The pre-existing advanced-interaction verifier was updated to assert the strengthened Matching headings/state semantics instead of the former exact source formatting.
- No Android Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, GitHub Actions run, APK or physical-device/TalkBack test is claimed.
- Static source checks do not establish Kotlin compilation or runtime behavior.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15.


# Build and verification status — V3.2 Batch 33 (2026-11-28)

- Batch 33 Ordering accessibility verifier: 10/10 passed. Full V3 static verifier inventory: 49/49 scripts passed; 596 explicitly counted assertions across 47 scripts plus two additional pass gates. All 49 verifier scripts are wired into Android CI.
- No Android Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, GitHub Actions run, APK or physical-device/TalkBack test was performed. Static source checks do not establish Kotlin compilation or runtime behavior.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15.

# Build and verification status — V3.2 Batch 32 (2026-11-28)

- Batch 32 targeted static verifier: 10/10 passed. Full V3 static verifier inventory passed 48/48; all 48 are wired into CI.
- No Android Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, GitHub Actions run, APK or physical-device test was run.
- Static source checks do not establish Kotlin compilation or TalkBack runtime behavior.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15.

# Build and verification status — V3.2 Batch 31 (2026-11-28)

- Batch 31 targeted static verifier: 12/12 passed. Full V3 static verifier inventory: 47/47 scripts passed; CI invokes all 47.
- No Android Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, GitHub Actions run, APK or physical-device test was run.
- Static source checks do not establish Kotlin compilation or TalkBack runtime behavior.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15.

# Build and verification status — V3.2 Batch 30 (2026-11-28)

- Batch 30 targeted static verifier: 10/10 passed. Full V3 static verifier inventory: 46/46 scripts passed. Standalone Kotlin numerical-parser smoke harness: 14/14 cases passed.
- No Android Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, GitHub Actions run, APK or physical-device test was run.
- Static source checks do not establish Kotlin compilation or TalkBack runtime behavior.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15.

# Build and verification status — V3.2 Batch 29 (2026-11-28)

- V3-specific static verifier sweep: 43/43 scripts passed. Batch 29 targeted verifier: 8/8; Batch 28 Library verifier: 10/10.
- No Android Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, CI workflow, APK or physical-device test was run.
- Static source checks do not establish Kotlin compilation or runtime correctness.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15.

# Build and verification status — V3.2 Batch 28 (2026-11-28)

- V3-specific static verifier sweep: 42/42 scripts passed (includes Batch 28 10/10). Two stale V3.1 source assertions were corrected and re-run successfully. No Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, CI workflow, APK or physical-device test was run.
- No Android Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, CI workflow, APK or physical-device test was run.
- Do not interpret static checks as Kotlin compilation or runtime proof.
- Protected metadata remains app 2.1.24/code 28, Room 16, backup 15.

# Build and verification status — V3.2 Batch 21 (2026-11-27)

- All eighteen V3.2 static source verifiers pass: **275/275 source-contract checks**. The Batch 21 verifier contributes 12 checks.
- Five JUnit source test methods were added but **not executed**.
- Android Gradle/Compose build, lint, Room instrumentation, emulator, GitHub Actions, APK and physical-device testing remain deferred to the agreed halfway checkpoint.
- No Android compilation or runtime success is claimed.

---

# V3.2 Batch 19 — Numerical Practice regeneration reliability (2026-11-27)

- Added deterministic standalone Numerical Practice variant generation with up to 64 reproducible retries to ensure "New values" does not silently repeat the previous variant when a distinct valid set exists.
- Fixed-value/over-constrained templates now produce an actionable generation error; the learner can continue to the next equation instead of being stuck.
- Regeneration still resets answer feedback; queue index display/navigation is clamped against the filtered question list.
- Added three Numerical Practice and five question-type transition JUnit source regressions; added 14-check regeneration and 13-check type-switch static verifiers to the Android workflow. Ordering sequences are not misinterpreted as Multi-select sets, and advanced answers are converted back to readable text when switching away from those types.
- All sixteen V3.2 static verifiers pass **254/254 source-contract checks**. The numerical engine/practice helper compiled independently and an isolated regeneration smoke harness passed; the type-switch helper syntax-compiled against dependency-signature stubs; JUnit source is not executed; Android Gradle/Compose build, lint, emulator, CI, APK and physical-device testing remain deferred to the planned halfway checkpoint.
- No Room/database schema or migration (still 16), JSON backup schema (still 15), app version/versionCode (2.1.24/28), FSRS/scheduling, signing, or original StudyForge blueprint changes. `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

# V3.2 Batch 18 — Study/Exam grading parity and numerical regression guards (2026-11-27)

- Added `AdvancedQuestionResponseRules` as the single schema-free response completeness and exact-grading entry point for Multi-select, Matching, Ordering and Image Occlusion.
- Study answer feedback, Study review correctness, Exam answered counts, Exam scoring and saved Exam-history status now delegate to the same advanced-format rules. This removes duplicated per-screen grading decisions while preserving existing semantics: Multi-select exact-set; Matching one-to-one exact correctness while valid partial mappings count as answered; Ordering sequence-sensitive and unanswered until a valid sequence is saved; Image Occlusion exact region-ID set with whitespace-normalized, case-sensitive labels.
- Kept `ExamResponseStatusRules` as a compatibility facade so existing snapshot/history callers and older saved attempts remain supported. No answer snapshot or backup schema change.
- Added focused JUnit source tests for shared completeness/grading across all four advanced formats and malformed non-empty responses. Added numerical attempt regression source tests for deterministic same-attempt reconstruction, question-specific seed separation, unit conversion and dimension mismatch rejection.
- Added `verify_v32_response_grading_parity.py` (18 checks) to CI and updated existing source verifiers to assert the shared-rule delegation. All fourteen V3.2 static verifiers pass **227/227 source-contract checks**.
- JUnit source is not executed. Android Gradle/Compose build, lint, emulator, CI, APK and physical-device testing remain deferred to the agreed halfway checkpoint.
- No Room/database schema or migration (still 16), JSON backup schema (still 15), app version/versionCode (2.1.24/28), FSRS/scheduling, signing, or original StudyForge blueprint changes. `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

# Build and verification status — V3.2 Batch 18 (2026-11-27)

- Source-contract verifiers: **227/227 passed** across fourteen V3.2 scripts.
- Kotlin JUnit source cases were added but **not executed**.
- Android Gradle/Compose build, lint, emulator, CI, APK and physical-device testing remain deferred to the agreed halfway checkpoint.
- No claim of Android compilation or runtime verification is made.

# V3.2 Batch 16 — Advanced-format Exam history status parity (2026-11-27)

- Added a shared, schema-free status interpreter for Multi-select, Matching, Ordering and Image Occlusion. New attempt snapshots persist `answerStatus`; older snapshots derive the same status from their existing encoded fields.
- History now follows canonical live graders: exact-set Multi-select, exact Matching (while valid partial mappings remain answered), exact sequence Ordering, and exact-region Image Occlusion. Malformed nonblank payloads do not appear unanswered.
- Corrected per-region Image Occlusion history to use `gradeRegions`, preserving whitespace normalization and case-sensitive labels.
- Added JUnit source coverage and `verify_v32_exam_history_status.py` (15/15), wired into Android CI static verification. All twelve V3.2 source verifiers pass **197/197**. JUnit/Android/CI/device execution remains deferred to the halfway checkpoint.
- No Room/backup schema, app version, FSRS, scheduling, signing, or original blueprint changes.

# V3.2 Batch 15 — Advanced question response-state accuracy (2026-11-27)

- Timed Exam now counts a structurally valid partial Matching assignment as answered, while rejecting unknown keys/values and duplicate right-side assignments.
- Untouched Ordering questions no longer count as answered merely because the UI displays an initial sequence. A saved sequence counts as answered even if the learner deliberately restores the displayed starting order.
- Exact Matching and sequence-sensitive Ordering grading remain unchanged; no partial credit was introduced.
- Added focused JUnit source regressions and `verify_v32_advanced_response_state.py` (12/12), wired into Android CI static verification.
- All eleven V3.2 source verifiers pass: **182/182 source-contract checks**. JUnit/Android/CI/device execution remains deferred to the halfway checkpoint.
- No Room/backup schema, app version, FSRS, scheduling, signing, or original blueprint changes.

# V3.2 Batch 12 — Image Occlusion answer normalization (2026-11-27)

- Improved Image Occlusion label grading so accidental leading/trailing whitespace and repeated whitespace do not cause a correct diagram label to be marked incorrect.
- Kept label comparison case-sensitive to preserve meaningful scientific notation and abbreviations (for example, `DNA` versus `Dna`). Whitespace-only submissions remain UNANSWERED; authored region IDs must still match exactly, and extra/missing response keys remain incorrect.
- Applied the same normalization to per-region Study feedback and whole-question Study/Exam correctness, preventing feedback/scoring disagreement. The learner's original submitted text remains visible in feedback/history.
- Added JUnit source coverage for whitespace normalization, case sensitivity, and whitespace-only unanswered labels. Updated both Image Occlusion source-contract verifiers.
- All eight `verify_v32_*.py` scripts pass: **147/147 source-contract checks**. Kotlin JUnit source was not executed; this is not Android build/runtime verification.
- No database/backup schema, app version/versionCode, FSRS, scheduling, signing, or CI workflow behavior changed. Full Android verification remains deferred to the agreed halfway checkpoint.

# Build status addendum — V3.2 Batch 11 Image Occlusion per-region feedback (2026-11-27)

- Added `ImageOcclusionRules.gradeRegions`, returning one ordered result per authored region with submitted label and explicit CORRECT / INCORRECT / UNANSWERED status.
- Study Check feedback now displays the number of correct regions, then each region's status, submitted label, and correct label. The exact all-regions correctness rule used by Study scheduling and Exam scoring is unchanged; no partial credit was introduced.
- Added JUnit test source for correct/incorrect/unanswered region grading and malformed region payloads. Added `tools/verify_v32_image_occlusion_feedback.py` (9/9) and wired it into `.github/workflows/android-apk.yml`.
- All eight `verify_v32_*.py` scripts passed locally: 146 source-contract checks. This does not execute Kotlin JUnit tests or constitute Android build/runtime verification.
- No Gradle/Compose/KSP build, Android lint, JUnit execution, Room instrumentation, GitHub Actions run, emulator, APK, or physical-device test was performed. Testing remains deferred to the agreed halfway checkpoint.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling, or signing changes.

## Toolchain inspection — 2026-11-27 Batch 10 environment

- Host: Linux x86_64; Java is OpenJDK 21.0.12.1.
- No global Gradle, repository Gradle wrapper, Android SDK environment variables, `adb`, or `sdkmanager` were found.
- No Android toolchain installation or Gradle build was attempted because the agreed V3.2 halfway verification checkpoint has not yet been reached. Reassess/bootstrap at that checkpoint; project tooling specifies JDK 17 and AGP 8.13.2 compatibility.
- This environment inspection is not build or runtime evidence.

# Build status addendum — V3.2 Batch 10 Image Occlusion accessibility/history (2026-11-27)

- Added per-mask Compose semantics for screen readers, including hidden/revealed state descriptions and revealed correct labels.
- Study and Exam now explain the relationship between numbered masks and corresponding answer fields and provide field-specific guidance.
- Progress > Exam history now renders each saved Image Occlusion region with the learner label, correct label, and per-region Correct/Incorrect/Unanswered status using existing snapshot JSON.
- Added source-level edge-case JUnit cases for blank and unknown-region responses, duplicate IDs, the 100-region cap, and malformed response JSON. These tests are added but not executed.
- `tools/verify_v32_image_occlusion.py`: 31/31 source-contract checks passed. All seven `verify_v32_*.py` verifiers passed: 137 checks total.
- No Gradle/Android build, lint, JUnit execution, Room instrumentation, emulator, CI, APK or physical-device test was run. These remain deferred to the halfway checkpoint.
- No Room/database schema or migration, backup schema, app version/versionCode, FSRS, scheduling, or signing changes.

# Build status addendum — V3.2 Batch 7 Multi-select (2026-11-27)

- Added the Multi-select question type across authoring, Study, timed Exam, Library/Study-session filters, CSV interchange, and JSON backup import validation using existing question fields. Correct answers are stored as a JSON array in `answer`; options remain in `optionsJson`.
- Grading requires exact set equality. A learner must select every correct option and no incorrect option. Authoring/import validation requires at least two unique options, at least one correct option.
- Exam queue eligibility excludes malformed multi-select questions. New attempt snapshots store readable response/correct-answer text and encoded response/correct-answer sets; Exam history marks each correct and selected option.
- Added `MultiSelectRulesTest`, CSV interchange regression source, and `tools/verify_v32_multiselect.py` (21/21), wired into the existing CI workflow.
- Local static checks passed: multi-select 21/21; multipart grading 11/11; derivation practice 21/21; derivation editor 15/15; derivation integrity 11/11; current source-integrity verifier passed.
- Android Gradle/Compose build, lint, JUnit, Room instrumentation, CI, emulator, APK and physical-device tests were not run, per the user's instruction to defer broad testing until the halfway checkpoint.
- No Room schema/migration, JSON backup schema, app version/versionCode, FSRS/scheduling, signing, or original `StudyForge_Plan.txt` changes. Multi-select is exact-set/all-or-nothing; partial credit is not included.

# Build status addendum — V3.1 Batch 1 numerical engine foundation (2026-11-27)

- Began V3.1 after the user explicitly confirmed V3.0 verification and requested the next update. This batch adds a pure Kotlin, versioned numerical-template model and deterministic engine in `NumericalTemplateEngine.kt`.
- Implemented bounded typed variables, prompt/explanation placeholder substitution, seeded variant generation, cross-variable comparison constraints, finite-result/overflow checks, and a recursive-descent arithmetic parser. The parser whitelists arithmetic/comparison syntax and does not execute user text as code.
- Added a small explicit unit registry (length, time, mass, volume, temperature, pressure, energy and speed), compatible-dimension conversion, absolute/relative tolerance grading, decimal/significant-figure formatting, accepted equivalent expressions, and seeded distinct MCQ distractors.
- Added seven focused JUnit test cases and `tools/verify_v31_numerical_engine.py` (11/11 source-contract checks). The new verifier is wired into GitHub Actions. Compiled the engine with local `kotlinc` 1.9.0 and ran a standalone smoke test: PASS. All 33 Python scripts invoked by the current workflow passed locally, including the new V3.1 verifier.
- Existing legacy Numerical study grading and backup/import formats are unchanged. No Room entity/schema migration or backup schema change in this foundational batch. Template persistence in question records, editor authoring/preview UI, template draft/verified workflow, and end-to-end study/exam integration are deliberately still pending; do not call V3.1 complete.
- No Android Gradle build, Android lint, Gradle JUnit task, Room instrumentation or phone verification was possible in this environment (JDK 17/Gradle/Android SDK/ADB unavailable and downloads blocked by DNS). Local Kotlin smoke compilation is not an Android build.
- `StudyForge_Plan.txt` remains unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`). FSRS, app identity/version, signing contract, Room schema 16 and JSON backup schema 15 remain unchanged.

# Build status addendum — compact Study screen layout (2026-11-26)

- Removed the global `StudyForge / Build your own learning system` app bar while the Study destination is selected; the app bar remains on all other tabs.
- Removed the duplicate `Study` heading inside the Study page. The bottom navigation continues to identify the selected destination.
- Reduced Study page outer padding/vertical gaps and made the question card more compact after reveal/check (smaller card padding/gaps and prompt typography) to expose more of the answer, explanation and rating controls without changing their behavior.
- Targeted static checks passed: `python3 tools/verify_navigation_layout.py` and `python3 tools/verify_study_ui_performance.py`. These validate source contracts only; Android Compose compilation and physical-phone visual confirmation have not yet been run for this edit.
- No FSRS, question data, Room/backup schema, migration, app version, signing, or original `StudyForge_Plan.txt` changes.
- Local environment recheck: Java 21; no Gradle executable, Gradle wrapper, or ADB. A Gradle build/APK cannot be produced in this environment. Push this source and run the GitHub Actions workflow, then install its exact debug APK for visual confirmation.

# Build status addendum — CI success reported; physical-device acceptance pending (2026-11-26)

- User reported that the latest GitHub Actions workflow completed successfully after the duplicate `@Composable` and `LibraryViewModel.repository` compile fixes, and after the Room PagingSource invalidation test was changed to wait for Room's asynchronous invalidation notification.
- This is recorded as **user-reported CI success**. The Actions URL, commit SHA, individual job summaries, artifact name and APK bytes were not provided in this session, so they have not been independently verified here.
- Added `docs/reference/V3_FINAL_DEVICE_ACCEPTANCE_CHECKLIST.md` to capture the exact APK, commit, SHA-256, phone/Android version, data-safety preflight, Library/Study/Cloze checks, populated migration evidence, backup/restore, and performance/UI results.
- No app runtime source, Gradle configuration, version metadata, Room schema, backup schema, FSRS behavior or signing configuration was changed. App remains `com.studyforge.app` 2.1.24/code 28; Room 16; JSON backup 15. `StudyForge_Plan.txt` remains unchanged.
- Still open: physical-phone install/update and core workflow acceptance; provenance-confirmed populated Room 15→16 migration; schema-15 backup restore and current-schema backup round-trip; large-library device performance and UI profiling; final acceptance decision. A successful CI run alone does not close these gates.

---

# Build status addendum — CI Kotlin compile-error correction (2026-11-26)

- User-provided GitHub Actions compiler output identified two source errors: a duplicate `@Composable` annotation on `SelectionFormattingField` in `StudyForgeApp.kt`, and `LibraryViewModel.repository` being referenced by member functions without being declared as a property.
- Corrected the duplicate annotation by retaining one `@Composable`. Changed the constructor parameter to `private val repository: QuestionRepository`, preserving the existing factory injection and allowing `countMatches` / `countTagUsage` to access the repository property.
- These changes address the two reported Kotlin compiler diagnostics. They have **not** yet been verified by Gradle compilation, Android lint, JUnit, Room instrumentation, or GitHub Actions in this environment (no Gradle/Android SDK and network download access is blocked). The next CI run is the required confirmation; any additional diagnostics must be handled from its output.
- No FSRS, app identity, version, Room/backup schema, migration, signing, or original `StudyForge_Plan.txt` changes were made.

---

# Build status addendum — V3.0 Batch 9 environment and acceptance preparation (2026-11-26)

- Source: supplied `StudyForge-V3.0-Batch-9-Environment-Prepared.zip`, extracted without changing production source. Environment inspection was performed before installation attempts. Container: Linux x86_64, 5.8 GiB RAM, approximately 30 GiB free disk. Java/Javac 21.0.12 are present; JDK 17, Gradle 8.13, Gradle Wrapper, Android SDK, SDK Platform 36, Build Tools 36.0.0, ADB and Android Emulator are absent. No SDK environment variables are set. No Gradle wrapper JAR or other cached Gradle distribution was found.
- Attempted the repository bootstrap with `bash scripts/bootstrap_android_tools.sh`. The script reached `apt-get update` while trying to provision JDK 17, but Debian repository DNS resolution was unavailable; the attempt was stopped after 30 seconds. Direct HTTPS checks to `services.gradle.org` and `dl.google.com` also failed with `curl: (6) Could not resolve host`. Therefore Gradle, JDK 17 and Android SDK packages could not be installed, and wrapper generation / Android build could not proceed.
- Emulator feasibility check: `/dev/kvm` is absent and no `vmx`/`svm` CPU virtualization flag is exposed. Do not attempt to install or start an emulator in this environment.
- Ran every Python verifier listed in the current `.github/workflows/android-apk.yml` migration/backup regression step: **31 scripts passed, 0 failed**. This includes all migration verifiers 7→8 through 15→16, backup/schema/media/snapshot checks, V2 source integrity, V3 Paging and Batch 2–8 readiness, and V3 final acceptance. `verify_v3_final_acceptance.py` reports **11/11** static checks passed.
- Ran `python3 tools/benchmark_v3_scalability.py`: synthetic host SQLite checks passed at 10,000 and 50,000 questions. All functional/index-plan checks passed. Library, simple Due and collection first-page plans use the intended indexes; recent reviews still report a temporary B-tree for the final ORDER BY term. Median timings are host SQLite only (10k→50k): Library 0.043→0.042 ms; Due snapshot 0.129→0.147 ms; collection page 0.048→0.051 ms; recent reviews 0.019→0.062 ms; active-card content 0.005→0.006 ms. These are not Android/Room/device measurements.
- Android lint, Kotlin/Compose/KSP compilation, Gradle JUnit, Room instrumentation, populated Android Room migration, Android JSON backup/restore, GitHub Actions execution, APK build/signing, and physical-device profiling/acceptance remain **not run**. The working directory has no `.git` metadata and no GitHub connector is available in this execution environment, so no push or workflow dispatch was performed.
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`; it was not modified. App identity remains 2.1.24/code 28; Room 16; JSON backup 15; FSRS and signing configuration unchanged. No APK/release produced.
- Bootstrap script executable permission was corrected so the documented `./scripts/bootstrap_android_tools.sh` invocation is usable in the prepared source package.

# Build status addendum — V3.0 Batch 7 (2026-11-26)

- Removed root-level full-table rich-content and multipart-part observers. Study hydrates rich blocks for the active question only; Exam hydrates multipart parts for the bounded active queue only, waits before enabling Start Exam, and shows a load error. Added Room runtime test source for the bounded DAO paths.
- Added a host-Python SQLite synthetic benchmark for 10k and 50k question datasets, including Library page, Due queue, collection page, recent review and active-card rich-content queries plus query plans. Functional checks passed at both sizes. Median host timings (10k → 50k): Library 0.715 → 4.789 ms; Due 2.063 → 7.741 ms; collection 2.631 → 14.161 ms; recent reviews 0.021 → 0.068 ms; active content 0.016 → 0.006 ms. These are host-only measurements, not Android device performance.
- Query plans reveal `SCAN questions` + temporary ordering for Library and Due queue; collection paging scans questions while indexed membership lookups work. No speculative schema/index migration was introduced. A measured Room index migration and collection query rewrite remain outstanding.
- Local static checks passed: Batch 7 9/9; Batch 6 13/13; Batch 5 10/10; Batch 4 11/11; Batch 3 7/7; Batch 2 readiness; Paging foundation; schema-15 backup; release 2.1.24; V2 source integrity.
- Android Gradle/Kotlin/Compose/KSP compilation, JUnit, Room instrumentation execution, GitHub Actions, emulator, memory/frame profiling and physical-device testing were not performed.
- App remains 2.1.24/code 28, Room 15, JSON backup 15; FSRS, signing identity and original `StudyForge_Plan.txt` unchanged. No APK/release.

---

# Build status addendum — V3.0 Batch 6 (2026-11-26)

- Added Room-backed detailed Progress aggregates (type, topic, subject, chapter and mistake category), SQLite-grouped 14-day activity, an eight-row recent-review join, exam aggregate statistics (count/average/best/median/trend/bands), ten-row exam history, and scalar Study daily quota counts.
- Removed root-level full question, review-log and exam-attempt observation. Editor fetches by stable question ID; legacy comma-separated tag discovery uses a recursive Room query. Full backup/export remains an explicit complete transactional read.
- Local verification: Batch 6 static gate 13/13; Batch 5 10/10; Batch 4 11/11; Batch 3 7/7; Batch 2 readiness; Paging foundation; schema-15 backup; V2 source integrity. Exact exam aggregate SQL and tag-token SQL smoke-tested against SQLite. Room instrumentation test source added but not run.
- Android Gradle/Kotlin/Compose/KSP compilation, JUnit, Room instrumentation execution, GitHub Actions, APK build, signing and device testing were not performed. 10k/50k query/memory/frame benchmarks remain pending.
- App remains 2.1.24/code 28, Room 15, backup 15; FSRS, signing identity and original `StudyForge_Plan.txt` unchanged. No APK/release.

---

# Build status addendum — V3.0 Batch 5 (2026-11-26)

- Added Room aggregate projections for Home dashboard totals and Progress headline counts/accuracy windows. Added a Room instrumentation test source and `tools/verify_v3_batch5_readiness.py`; wired the verifier into GitHub Actions and the V2 source-integrity gate.
- Local verification: Batch 5 static gate 10/10; Batch 4 11/11; Batch 3 7/7; Batch 2 readiness; Paging foundation; schema-15 backup; V2 source integrity; and exact aggregate SQL smoke-tested against SQLite.
- A broad historical-verifier sweep also ran point-in-time scripts for backup schemas 10/12/13 and releases 2.1.16–2.1.23; those historical metadata assertions fail against the current 2.1.24/schema-15 source by design. Current 2.1.24/schema-15 gates pass.
- Scope boundary: detailed Progress analytics and recent-review prompt hydration still consume full lists; root question observation remains for editor, tag discovery, export/backup and other legacy consumers. This batch does not eliminate every app-wide full-table observation.
- No Android Gradle/KSP compile, JUnit, Room instrumentation execution, GitHub Actions run, APK build, signing operation or device test was performed. 10k/50k performance benchmarks remain pending.
- App remains 2.1.24/code 28, Room 15, backup 15; FSRS, signing identity and original `StudyForge_Plan.txt` unchanged. No APK/release.

---

# Build status addendum — V3 planning baseline (2026-11-26)

- This ZIP adds the V3 delivery plan and reconciles the maintained roadmap, master plan, and handoff with the latest user-reported device results.
- No Android source code or build configuration was changed in this planning update.
- No Gradle build, JUnit, emulator instrumentation, APK build, signing operation, or device test was run for this documentation-only package.
- Source identity remains app 2.1.24 / versionCode 28; Room schema 15; JSON backup schema 15. FSRS, question records, and signing setup are unchanged.
- User-confirmed on-device results recorded here: Cloze no longer crashes, one-card Study works, Again/rating labels work, and Dark Mode works. Compact bottom-navigation source fix and Progress/other-screen visual polish still need final device confirmation.
- V3 is planned as 3.0 (scalable data/study foundation), 3.1 (deterministic numerical engine), and 3.2 (stepwise problem solving/advanced formats). No V3 implementation has started.

---

## 2026-11-25 — FSRS-6 pinned v6.0.0 compatibility correction

- Corrected `ReviewScheduler.kt` to match the exact `py-fsrs` v6.0.0 reference at commit `352c7a2838071447fb1c55d9fbbbc04fa637ee81`: all 21 default weights, clamped initial-Easy mean-reversion target, and the same-day stability floor for Good/Easy only (not Hard).
- Corrected learning/relearning Hard scheduling: step 0 keeps its position and uses the midpoint of the first two configured steps, or 1.5 times the only step; later steps repeat their configured delay.
- Corrected elapsed-day calculation to match Python `timedelta.days` (completed 24-hour periods, not local calendar-day boundaries) and interval rounding to ties-to-even.
- Added exact behavior for empty learning/relearning step lists: no learning steps means new cards graduate directly to Review; no relearning steps means a lapse remains in Review.
- Updated initial-state, same-day, long-term, learning/relearning, empty-step, and pinned `test_memo_state` regression fixtures. The diagnostic compiles the actual scheduler and checks every transition plus focused Hard/elapsed-time policy probes.
- Local results: pinned fixture matches at every transition; final StudyForge state S=49.447237416 / D=6.827105750 (rounded S=49.4472 / D=6.8271). A lightweight Kotlin/JUnit-compatible runner compiled and executed 32 scheduler regression tests: 32 passed, 0 failed. The standalone diagnostic also passed all four focused policy probes.
- Verification boundary: this environment has `kotlinc` and Java but no Gradle executable or Gradle wrapper in the ZIP. Android Gradle/JUnit/Room/emulator execution and GitHub Actions remain unverified. No APK/release was produced; app version 2.1.24/versionCode 28, Room 15 and JSON backup 15 remain unchanged. `StudyForge_Plan.txt` was not modified.

Reference implementation: `https://github.com/open-spaced-repetition/py-fsrs/blob/352c7a2/fsrs/fsrs.py`. Reference fixture: `https://github.com/open-spaced-repetition/py-fsrs/blob/352c7a2/tests/test_basic.py` (`test_memo_state`).

---

Earlier FSRS mismatch notes below are historical and superseded by the latest status above.


# Build status — StudyForge 2.1.24 (FSRS-6 compatibility correction; no release bump)

- Added stable-ID-safe saved-session rename behavior, visible duplicate-name blocking, and confirmed deletion with active-selection cleanup.
- Added `StudySessionPresetRules`, four JUnit regression cases, and extended static verifier/source-integrity coverage. Local static checks and standalone Kotlin helper assertions are recorded in the handoff for this continuation.
- App identity remains 2.1.24/versionCode 28; Room and JSON backup schema remain 15. The original `StudyForge_Plan.txt` remains unchanged.
- Android Gradle/Compose/KSP/JUnit, Room runtime migration, Android backup/restore, GitHub Actions, signed APK and physical-device acceptance remain unverified. No APK release is claimed.

---

## Latest continuation — 2026-11-25 bulk-selection consistency (FSRS excluded)

- Fixed a Library multi-select edge case: changing filters after selecting questions could leave hidden IDs selected, while bulk actions only applied to the visible subset. All four bulk action paths now resolve selected IDs against the complete current Library. “Select visible” still selects only the filtered view; IDs for deleted questions are ignored safely.
- Added `QuestionSelectionRules` and three JUnit regression cases for full-library selection, stable Library ordering, stale IDs and empty selection. Added `tools/verify_bulk_selection.py` to GitHub Actions and the current source-integrity gate.
- Static source contract checks pass. Android JUnit/Compose runtime remains unrun. FSRS source/tests untouched; app remains 2.1.24/versionCode 28, Room 15, backup 15. No schema, migration, signing, release or original plan change.

# Build status — StudyForge 2.1.24 (2026-11-25 live smart-filter counts; FSRS excluded)

- Saved Library filter presets now display a live match count. Counts are recalculated from current questions and collection links through `QuestionLibraryFilter.countMatches`; no count is persisted, preventing stale values after data changes.
- Added JUnit source for current-data and deleted-collection behavior, plus `tools/verify_live_smart_filters.py` wired into CI and the current source-integrity gate. The static contract verifier passes locally; Android JUnit/UI execution remains unrun.
- This improves saved-filter presets but does not introduce a separate dynamic-collection data model or background refresh service.
- FSRS source/tests remain untouched. App identity remains 2.1.24/versionCode 28, Room schema 15 and JSON backup schema 15. No APK release, schema/migration/signing change or original blueprint edit.
- Android Gradle/Compose/KSP/JUnit, Room runtime migrations, actual Android backup/restore, GitHub Actions, signed APK/certificate continuity and physical-device acceptance remain unverified.

---

# Build status — StudyForge 2.1.24 (2026-11-25 bulk collection continuation; FSRS excluded)

- Added Library multi-select bulk add-to-collection and remove-from-collection actions. A selected collection ID is revalidated against the current database inside the transaction. Each changed question receives a pre-change snapshot including its old collection membership; membership replacement and question `updatedAt` updates are committed atomically. No-op membership operations create no history entry.
- Added `tools/verify_bulk_collection.py` and wired it into GitHub Actions and the current source-integrity gate. The static contract verifier passes locally; six standalone Kotlin assertions passed for ordering, duplicate prevention, no-op add/remove, whitespace normalization and blank-ID handling. Android JUnit/UI remains unrun.
- FSRS source/tests were not changed. Android Gradle/Compose/KSP/JUnit, Room runtime migrations, real Android backup/restore, GitHub Actions, signed APK/certificate continuity and physical-device acceptance remain unverified.
- App identity remains 2.1.24/versionCode 28, Room schema 15, JSON backup schema 15. No APK release, schema/migration/signing change or original blueprint edit.

---

# Build status — StudyForge 2.1.24 (2026-11-25 bulk-tag continuation; no release bump)

- Added multi-select Library bulk tag add/remove. Tag additions update the normalized tag catalogue; removals update selected questions only.
- Corrected stale multipart-editor helper text that incorrectly claimed partial-credit scoring was not connected.
- Every changed question gets a pre-change content-version snapshot inside the same Room transaction. No-op changes do not create redundant versions. Comma-containing tag names are rejected to protect the current comma-separated tag representation.
- Added `TagText.add` regression source, `tools/verify_bulk_tagging.py`, and a CI step. Six standalone Kotlin tag-rule assertions passed; the static bulk-tag, release, source-integrity, backup and SQLite migration checks passed locally.
- FSRS source/tests were not changed. Android Gradle/Compose/KSP/JUnit, Room runtime migration, actual backup/restore, GitHub Actions, signed APK/certificate continuity and physical-device acceptance remain unverified.
- App identity remains 2.1.24/versionCode 28, Room 15, JSON backup 15. No APK release, schema change, signing change or original blueprint edit.

---

# Build status — StudyForge 2.1.24 (2026-11-25 consistent-backup continuation; no release bump)

- Current identity remains app 2.1.24 / versionCode 28, Room schema 15, JSON backup schema 15.
- JSON export now reads all 12 persisted record groups inside a single Room transaction, then serializes/writes the stable snapshot after the transaction. This avoids cross-table inconsistencies if edits occur while export is running.
- Added `tools/verify_backup_snapshot.py`; it verifies that every exported table source is read inside the transaction. Added it to GitHub Actions and `verify_v2_source_integrity.py`.
- Locally passed: `verify_backup_snapshot.py`, `verify_release_2_1_24.py`, `verify_v2_source_integrity.py`, `verify_backup_schema_15.py`, `verify_backup_media_import.py`, and SQLite migration smoke checks 7→8 through 14→15.
- FSRS source and tests were not changed in this continuation. The upstream mismatch remains explicitly unresolved.
- Not run: Android Gradle/Compose/KSP compilation, Android JUnit, Room runtime migration instrumentation, actual Android JSON backup/restore round-trip, GitHub Actions, signed APK/certificate continuity, physical-device acceptance. No Gradle executable, Gradle wrapper or Android SDK is available in this environment.
- No APK release, version bump, schema change, signing-key access or original blueprint change.

---

# Build status — StudyForge 2.1.24 (V2 preparation continuation; no release bump)

- Current baseline remains app 2.1.24 / versionCode 28, Room schema 15, JSON backup schema 15.
- Corrected `.github/workflows/android-apk.yml` to call `verify_release_2_1_24.py` instead of the stale 2.1.23 verifier. Added `verify_v2_source_integrity.py` to CI.
- Added a same-day Hard FSRS-6 regression test to ensure the short-term memory update does not reduce stability below its prior value.
- Local checks passed: release verifier; new V2 source-integrity gate; SQLite migration smoke checks 7→8 through 14→15; schema-15 backup static check.
- Python compilation of all `tools/*.py` and ZIP integrity are checked during packaging.
- **Not run / not verified:** Android Gradle/Compose/KSP/JUnit; Room runtime migrations; actual Android backup/restore; GitHub Actions execution; signed APK/certificate continuity; physical-device acceptance.
- This is not a new APK release. No versionCode increment, signing-key access, or schema change was made.

---

# Build status — StudyForge 2.1.24 (continued audit; no release bump)

- Current app remains **2.1.24 / versionCode 28**; Room schema 15; JSON backup schema 15. This is a development/audit continuation, not a new APK release.
- Expanded `Fsrs6ReferenceInvariantTest.kt` with initial-state assertions for all four ratings (Again/Hard/Good/Easy), covering stability and difficulty from the published default weights.
- Added `docs/reference/SOURCE_PLAN_AUDIT_2.1.24.md` documenting the actual source-vs-plan state, FSRS conformance boundary, and outstanding V1/V2 gates.
- Passed locally: `verify_release_2_1_24.py`; SQLite/static migration checks 7→8 through 14→15; schema-15 backup static check.
- Standalone `kotlinc` scheduler-core harness passed 8 assertions (four initial-state and four long-term stability fixtures). The harness excludes Android Room transaction wiring and is not Android/JUnit execution.
- **Still not verified:** full upstream golden-vector corpus parity; Android Gradle/Compose/KSP/JUnit; Room runtime migration tests; Android JSON backup/restore round-trip; GitHub Actions; signed APK/certificate continuity; physical-device acceptance.
- No versionCode increment is appropriate because no APK release was produced. Existing private signing key and credentials were not accessed, changed, or included.

---


# Build status — StudyForge 2.1.24 (current)

- **versionName:** `2.1.24`
- **versionCode:** `28`
- **Room database:** schema `15`; migrations 1→2 through 14→15 retained.
- **JSON backup:** schema `15`; imports schemas `1–15` retained.
- **Workflow artifacts:** `StudyForge-2.1.24-debug-apk` and `StudyForge-2.1.24-release-apk`; signed release still requires the existing external signing secrets/key.

## 2.1.24 source changes and verification boundary

- Corrected FSRS-6 long-term stability to use pre-review difficulty before updating difficulty; aligned memory-state stability floor to 0.001.
- Added four-rating reference-equation fixtures (Again/Hard/Good/Easy) plus a minimum-stability case, based on py-fsrs v6.0.0 equations and default 21 weights.
- Passed locally: `tools/verify_release_2_1_24.py`; SQLite/static migration checks 7→8 through 14→15; schema-15 backup static check.
- Standalone `kotlinc` harness compiled the exact `ReviewScheduler` object (Room transaction wiring excluded) and matched all four expected long-term reference-equation values to 1e-9: Again 1.3024312523883599 / 8.347534; Hard 17.775317698817506 / 6.671767; Good 22.928695874322422 / 4.996; Easy 34.21415450301846 / 3.320233 (stability / difficulty).
- Full Android Gradle/Compose/KSP compilation and JUnit, Room runtime migrations, Android backup/restore, GitHub Actions, signed APK/certificate continuity and physical-device acceptance remain unverified.
- No Gradle wrapper is present in the supplied source ZIP; no Gradle executable is assumed.

---

# Build status — StudyForge 2.1.22 (current)

- **versionName:** `2.1.22`
- **versionCode:** `26`
- **Room database:** schema `15`; no schema change; migrations 1→2 through 14→15 remain registered.
- **JSON backup:** schema `15`; import accepts schemas `1–15`; no backup-format change.
- **Workflow artifacts:** `StudyForge-2.1.22-debug-apk` and `StudyForge-2.1.22-release-apk`; signed release still requires the existing external signing secrets/key.

## 2.1.22 source changes and local checks

- Corrected first-review Good to advance to the second configured Learning step when present.
- Corrected first-review Hard to enter Learning at step 0 when learning steps are configured; Easy and final Good continue to graduate.
- Preserved StudyForge's configured Hard-repeat-current-step behavior; this is a product scheduling policy and is not claimed as exact parity with the upstream Hard-step interval calculation.
- Added `ReviewSchedulerTest` cases for first-review Good and Hard transitions.
- Passed locally: migration smoke checks 7→8 through 14→15; schema-15 backup export/import static checks; and `tools/verify_release_2_1_22.py` source/version/schema/workflow checks.
- Standalone Kotlin smoke harness compiled the exact scheduler core (with Android Room wiring excluded) and passed 4 assertions: new-card Good, new-card Hard, new-card Easy and one-step Good graduation.

## Verification boundary

- Full Android Gradle/Compose/KSP compilation and JUnit: **not run** in this environment; no Gradle executable or Gradle wrapper is included in this ZIP.
- Room runtime migration and actual Android JSON backup/restore round-trip: **not tested**.
- GitHub Actions: **not run/verified**.
- Signed APK and certificate continuity: **not verified**. Existing private signing key was not accessed, modified, regenerated or included.
- Physical Android device installation/update and UI interaction: **not tested**.
- Earlier current-source verification scripts and exact migration checks are retained; historical scripts that expect schema 10, 12 or 13 are archival checks and are not current-release gates.

## V1/V2 still open

Full fixture-by-fixture upstream FSRS-6 scheduler conformance, broader smart-collection/bulk workflows, advanced editor/accessibility acceptance, deeper skill and progress-over-time analytics, reliable time-spent metrics, complete Android/Room/backup tests, CI, signing and device acceptance remain outstanding. V3 work has not started.

---

# Historical build status — StudyForge 2.1.20

- **versionName:** `2.1.20`
- **versionCode:** `24`
- **Room database:** schema `15`; migrations 1→2 through 14→15 are registered. Migration 13→14 adds source-title/reference fields to saved filters; migration 14→15 adds created/modified date-range fields.
- **JSON backup:** schema `15`; import accepts schemas `1–15`. New saved-filter fields default to empty when importing older backups.
- **Workflow artifacts:** `StudyForge-2.1.20-debug-apk` and `StudyForge-2.1.20-release-apk`; signed release requires the existing external signing secrets/key.

## 2.1.20 local checks

- `tools/verify_migration_13_14.py`: passed; exact SQLite SQL adds source-title/reference preset fields and preserves existing rows.
- `tools/verify_migration_14_15.py`: passed; exact SQLite SQL adds four date-range fields and preserves existing rows.
- `tools/verify_backup_schema_15.py`: static schema/export/import checks.
- `tools/verify_release_2_1_20.py`: static version, schema, workflow, filters, analytics and version-summary consistency checks.
- Standalone Kotlin harness: 6 assertions passed for source/date filtering and question-type accuracy.
- New JUnit source covers independent source/date filters, preset round-trip, and question-type accuracy. Android JUnit execution is pending.
- A parser-only `kotlinc` scan did not produce `expecting`/unexpected-token syntax diagnostics, but reported thousands of unresolved Android/Compose/Room references without the Android classpath; this is not a compile result.

## Verification boundary

- Full Android Gradle/Compose/KSP compilation and JUnit: **not run**; no Gradle executable/wrapper is available in this environment.
- Kotlin parser-only diagnostics: not yet established for this release; do not treat static checks as compilation.
- Room runtime migration and actual Android JSON backup/restore round-trip: **not tested**.
- GitHub Actions: **not run/verified**.
- Signed APK and certificate continuity: **not verified**. Existing private signing key was not accessed, modified, regenerated or included.
- Physical Android device installation/update and UI interaction: **not tested**.

## V1/V2 still open

Official FSRS-6 upstream reference vectors, full smart-collection/bulk workflows, richer version diff/audit attribution, advanced editor/accessibility acceptance, complete Android/Room/backup tests, CI, signing and device acceptance remain outstanding. V3 work has not started.


## 2.1.23 source-package checks

- Source version: 2.1.23 / versionCode 27; Room schema 15; JSON backup schema 15.
- Added HINT authoring and learner reveal UI using existing structured content-block fields; no database/backup schema change.
- Local Python static verifier: passed. Migration/backup scripts for 7→8 through 14→15 and schema 15: all passed in this environment.
- Android Gradle/JUnit, Room runtime migration, actual Android backup/restore, GitHub Actions, release signing and device acceptance: not verified in this package.
- This execution environment does not have the `gradle` executable or a Gradle wrapper in the source package, so Android compilation/JUnit could not be run locally.

## 2026-11-25 V2 continuation — Room runtime test source

- Added Android instrumentation tests for the generated Room schema using a file-backed Android SQLite database: core records are written, the database is closed/reopened, and the records are read back. Coverage includes questions, collections/membership, settings, tags, rich blocks, multipart parts, review logs, study-session presets, exam attempts, question versions and saved filters.
- Added a second runtime test for question-delete cascade behavior across content blocks, multipart parts and review logs.
- Added AndroidX test dependencies and wired `:app:connectedDebugAndroidTest` into GitHub Actions using an Android API 35 emulator.
- The tests and CI wiring are source changes only at this point. They have not run in this environment because no Android SDK/Gradle installation or emulator is available. They test the current schema; historical populated migration tests and a full UI backup/restore round-trip remain open.

## 2026-11-25 additional structured-editor validation

- Table blocks are now validated before save: at least one row, at most 30 rows, and at most 8 columns per row.
- Graph blocks are now validated before save: at least two data rows, at most 200 rows, and every nonblank row must contain exactly two finite numeric values. This prevents malformed rows from being silently omitted from the saved graph preview.
- Added unit-test source for valid and invalid table/graph content and editor save validation. These JUnit tests have not run locally because Gradle is unavailable.



## 2026-11-25 continuation — collection cleanup and Android lint gate

- Added an Android Room instrumentation case for collection deletion. It verifies collection-question links are removed, saved-filter preset collection references become null through the Room `SET_NULL` foreign key, and study-session preset references are explicitly cleared using the same cleanup call as the collection-delete UI.
- Added `:app:lintDebug` to GitHub Actions before unit and emulator tests so Compose/Android lint findings fail the workflow rather than being silently skipped.
- Extended the static source-integrity verifier to require the new runtime test and lint workflow step.
- These additions are source-only until GitHub Actions executes. No Android build, lint, unit-test or emulator result is claimed locally.


## 2026-11-25 continuation — safe embedded-image backup import

- The JSON backup importer previously accepted Base64 strings using a character-only regular expression and a loose 8,000,000-character truncation. That could preserve malformed Base64 or accept decoded image payloads larger than the editor's 1.5 MB limit.
- Added `MediaImportRules.sanitizeBase64Image`, which rejects empty/malformed payloads, checks encoded length before decoding, enforces the same 1,500,000-byte decoded limit as the image picker, and returns canonical Base64 for valid data. The importer now uses this helper.
- Added five JUnit regression cases for valid/canonical payloads, malformed data, empty data, decoded oversize and encoded-length oversize. Android JUnit remains unrun.
- Added a CI static contract check `tools/verify_backup_media_import.py` and wired it into the existing workflow. A standalone `kotlinc` harness compiled the exact helper and passed five smoke assertions; all existing Python release, source-integrity, migration and schema-15 backup checks passed.
- No app version, Room schema, JSON backup schema, migration, signing configuration or original blueprint change. Full Android backup/restore remains unverified.


## 2026-11-25 continuation — review activity timeline

- Added `ReviewTrendRules` to aggregate persisted review logs into a gap-filled 14-day local-calendar timeline with daily review totals, scored accuracy, active-day count and current streak. Unscored review logs count as activity but are excluded from accuracy. If there are no reviews today, a streak may continue from yesterday.
- Added the 14-day activity card to Progress. It uses actual `reviewedAt` timestamps and recorded correctness only; no time-spent estimate is inferred.
- Added five JUnit regression scenarios for gap filling, accuracy, streak behavior and timezone bucketing. A standalone `kotlinc` harness compiled the exact helper against the Room entity shape and passed 19 assertions. Android JUnit remains unrun.
- No schema/version/backup changes.


## 2026-11-25 continuation — FSRS difficulty mean-reversion correction

- Further comparison with the upstream FSRS scheduler formula found that mean reversion must use the *unclamped* initial Easy difficulty as its target, then clamp the final updated difficulty to 1–10. StudyForge had been clamping the target to 1 before mean reversion. Corrected `ReviewScheduler.nextDifficulty` and updated the four long-term rating fixtures; long-term stability values remain unchanged because the stability update uses pre-review difficulty.
- The correction follows the reference scheduler's `_next_difficulty` formula. A standalone Kotlin harness compiled the scheduler core and reproduced the updated four-rating values.
- A separate attempt to reproduce py-fsrs v6.0.0 `test_memo_state` (Again, Good×5, then same-time Good; elapsed-day inputs 0, 0, 1, 3, 8, 21; 1m/10m learning steps) did **not** match the upstream expected final state: StudyForge produced S=53.6269, D=6.3464 versus the upstream test's S=49.4472, D=6.8271. This is an explicit unresolved conformance gap, not a passing golden-vector test. No further scheduler policy change was made without a complete diagnosis.
- No version, Room schema, JSON schema or migration change. Full upstream fixture-by-fixture parity remains blocked.


## 2026-11-25 continuation — dashboard version label

- Corrected the Home dashboard's hard-coded release label from 2.1.18 to the actual source version 2.1.24. Extended the static integrity verifier to prevent the label from becoming stale again.
- No behavior, data schema, versionCode or release signing changes.


# Build status — 2026-11-25 continued source audit (no release bump)

- Source baseline confirmed: app 2.1.24/versionCode 28, Room schema 15, JSON backup schema 15/imports 1–15, additive migrations 1→2 through 14→15 registered.
- Corrected stale maintained-plan metadata in `PROJECT_PLAN.md`; `verify_v2_source_integrity.py` now checks that its current technical baseline agrees with source.
- Current local checks passed with `python3 -S`: release 2.1.24 verifier, V2 source-integrity verifier, media-import contract, schema-15 backup check, and SQLite migration smoke checks 7→8 through 14→15.
- Replayed the exact FSRS `test_memo_state` sequence using a standalone Kotlin harness compiled from the included `ReviewScheduler` object (Room wiring excluded). StudyForge produced S=53.626902917141386/D=6.34635796621067; pinned py-fsrs v6.0.0 test expects S=49.4472/D=6.8271. This is a reproduced failure, not a pass.
- No scheduler fix, app version bump, APK release, Room/backup schema change or signing-key operation was made.
- Not run/verified: Android Gradle/Compose/KSP/JUnit, Room runtime migration, Android JSON backup/restore, GitHub Actions, signed APK/certificate continuity and physical-device acceptance. No Gradle wrapper, Gradle executable or Android SDK is available in this environment.


## 2026-11-25 additional local verification — interchange parser

- Strict CSV/TSV quote-state parsing added; exact production parser compiled with kotlinc and passed six smoke assertions.
- Added Android JUnit regression source for malformed quote placement and CRLF. These JUnit tests are not claimed as executed.
- Current static/release/migration/backup verifiers are to be rerun for this continuation. No Android build, lint, JUnit, emulator, signed APK, CI or physical-device result is claimed.


## 2026-11-25 — saved study-session preset editing (FSRS excluded)

- Saved study-session rows now expose Edit. The dialog loads all persisted filter fields and current mode/topic; saving edits by stable preset ID, including when the user renames it. Save current resets the editor for a new preset.
- Static verifier: `tools/verify_session_preset_edit.py`, wired into GitHub Actions and `verify_v2_source_integrity.py`.
- Local static verification only; Android Compose/JUnit execution is not available in this environment. FSRS source/tests untouched; app/Room/backup versions, migrations, signing and original plan unchanged.


# Build status — StudyForge 2.1.24 (2026-11-25 rich-content Room runtime coverage; no release bump)

- Expanded `StudyDatabaseRuntimeTest` with a current-schema Android SQLite persistence case for ordered TEXT, HINT, IMAGE, TABLE and GRAPH content blocks. The IMAGE fixture checks embedded Base64, MIME type and alt text after closing and reopening the Room database.
- Extended `verify_v2_source_integrity.py` to require this instrumentation case and its rich-block/media assertions. The source-integrity verifier passes locally.
- This is current-schema Room persistence coverage only. It does not exercise JSON export/import, historical Room migrations, or Compose rendering/accessibility. The Android instrumentation test has not been executed; Android Gradle/JUnit, CI, signing and physical-device acceptance remain unverified.
- App remains 2.1.24/versionCode 28, Room 15, JSON backup 15. No migration, backup schema, release, signing or FSRS change.

## 2026-11-25 FSRS-6 conformance diagnosis — pinned-reference mismatch identified

- Built and ran `tools/fsrs6_diagnostics/compare_py_fsrs_6_0_0.py`. It extracts and compiles the exact production `ReviewScheduler` object with minimal Room/entity stubs using `kotlinc`, then replays the pinned `py-fsrs` v6.0.0 `test_memo_state` fixture. In parallel, it runs a local reference port of the exact upstream implementation/defaults from commit `352c7a2`. No network or third-party Python package is required; `kotlinc` and a JRE are required.
- The reference port reproduces the upstream golden result exactly: final S=49.4472374165 and D=6.8271057501 (rounded S=49.4472 / D=6.8271). The exact StudyForge Kotlin source returns S=53.6269029171 and D=6.3463579662.
- Root cause confirmed: the comparison was mixing different default parameter vectors. Pinned py-fsrs v6.0.0 `fsrs/fsrs.py` has defaults `[0.2172, 1.1771, 3.2602, 16.1507, 7.0114, 0.57, 2.0966, 0.0069, 1.5261, 0.112, 1.0178, 1.849, 0.1133, 0.3127, 2.2934, 0.2191, 3.0004, 0.7536, 0.3332, 0.1437, 0.2]`; StudyForge currently uses `[0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001, 1.8722, 0.1666, 0.796, 1.4835, 0.0614, 0.2629, 1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542]`. The vectors differ in all 21 positions. The first mismatch is already visible on the initial Again: upstream S/D=0.2172/7.0114; StudyForge=0.212/6.4133.
- Two additional pinned-v6.0.0 behavioral differences were found: (1) upstream v6.0.0 clamps initial Easy difficulty before using it as the mean-reversion target; StudyForge currently passes `clamp=false`; (2) upstream v6.0.0 short-term stability increase is clamped to >=1 for Good/Easy, not Hard, while StudyForge clamps every grade >= Hard. The Hard difference does not cause the `test_memo_state` fixture failure because that fixture contains no Hard ratings.
- This corrects an earlier investigation note that relied on the newer `main/fsrs/scheduler.py` formula and treated its unclamped mean-reversion target as the pinned v6.0.0 contract. The actual pinned commit's source is `fsrs/fsrs.py`, and its behavior is different. Do not use current-main source as a substitute for the pinned reference.
- No production FSRS code was changed. This task was diagnosis only. Before changing production, decide explicitly whether StudyForge's compatibility target is the exact py-fsrs v6.0.0 defaults/behavior or a newer FSRS-6 parameter baseline. If the target remains pinned v6.0.0, the defaults and the two behavioral differences above must be reconciled and regression-tested together.
- Source references: pinned upstream implementation `https://raw.githubusercontent.com/open-spaced-repetition/py-fsrs/352c7a2/fsrs/fsrs.py`; pinned fixture `https://raw.githubusercontent.com/open-spaced-repetition/py-fsrs/352c7a2/tests/test_basic.py`. Local diagnostic output was reproduced successfully on 2026-11-25. This is a standalone source harness, not Android Gradle/JUnit or emulator verification.

## 2026-11-25 — GitHub Actions Kotlin compile correction

- Investigated the user-reported `:app:compileDebugKotlin` failure in `StudyScreens.kt` (`Box` unresolved at line 187; composable-context follow-on diagnostics at lines 188 and 191).
- The corrected project source used `Box` in the saved-session dialog but lacked `import androidx.compose.foundation.layout.Box`. Added that import.
- This is a targeted compile-source fix; no production logic or version/schema/signing metadata changed. The next GitHub Actions run is required to verify that the cascading composable errors disappear and to identify any further compiler errors.
- Not claimed as fixed by a successful Android build: Gradle/Android compile, lint, JUnit, emulator and device tests remain pending until CI is rerun.


## 2026-11-25 — GitHub Actions unit-test failure follow-up

The first Android CI run after the missing Compose `Box` import fix completed 141 unit tests and reported 5 failures. The five failures were reviewed individually:

- `MultipartExamRulesTest.invalidManualAwardFallsBackToAutomaticMarking`: production defect. Non-finite manual awards (`NaN`, positive/negative infinity) previously returned zero instead of falling back to automatic marking. Fixed in `MultipartExamRules.earnedPoints`; finite manual awards remain clamped to `[0, part.points]`.
- `QuestionInterchangeTest.previewRejectsUnsupportedTypesAndInvalidMcqOptions`: the invalid-MCQ fixture was actually valid (`answer=A`, options `A | B`). Corrected the fixture to options `B | C` and added a valid-MCQ acceptance assertion. Import validation logic was not weakened.
- `QuestionTypeAnalyticsTest.accuracyUsesOnlyScoredReviewsAndGroupsByCurrentQuestionType`: production ordering defect. Analytics now preserves first-seen review-log group order instead of alphabetically reordering ties. Scoring still excludes unscored logs and groups using the current question type.
- `TagTextTest.addTrimsAndDeduplicatesCaseInsensitively`: the first fixture attempted to assert deduplication without including the existing `MDCAT` tag. Corrected the fixture to include that existing tag; implementation remains case-insensitive and preserves existing spelling.
- `TextFormattingRulesTest.headingPrefixesCurrentLineAndPreservesCaret`: the fixture used a literal backslash-plus-`n` instead of an actual newline. Corrected the test input/expected value to use an actual newline; production formatting behavior is unchanged.

Validation in this environment: targeted Kotlin smoke harness passed for the five affected areas; `verify_release_2_1_24.py`, `verify_v2_source_integrity.py`, and the pinned FSRS-6 diagnostic passed. A full Gradle/JUnit run has NOT been executed locally (Gradle is unavailable here). The next GitHub Actions run is required to confirm the complete 141-test suite.

## 2026-11-25 — GitHub Actions emulator boot timeout follow-up

- The user's CI run reached the `Run Room runtime tests on Android emulator` step but failed with `Timeout waiting for emulator to boot`. This is an emulator startup/infrastructure failure: the action did not reach its `connectedDebugAndroidTest` script, so no Room runtime assertion is reported as failed by this log.
- Updated `.github/workflows/android-apk.yml` to enable KVM permissions on the GitHub-hosted Ubuntu runner before launching the AVD, explicitly retain Linux hardware acceleration, and increase `emulator-boot-timeout` from the action's 600-second default to 900 seconds. API 35, x86_64, Pixel 2 profile and the Room test command remain unchanged.
- This is a CI reliability adjustment only. No app source, Room schema/migrations, JSON backup schema, FSRS logic, app version, versionCode, signing material or original plan was changed.
- Required confirmation: rerun GitHub Actions. A successful emulator boot is not yet claimed, and the Room runtime tests remain unexecuted until the connected Android test task completes.


## 2026-11-25 — new-chat ZIP audit and local verification

- Opened and extracted the supplied `StudyForge-2.1.24-v2-ci-emulator-boot-fix.zip` (132 archive entries). Read the requested project documents, original `StudyForge_Plan.txt`, this handoff, current source-plan audit, build/development logs, signing instructions and third-party notices; inspected the current Kotlin/data/test tree, Gradle configuration, Room migration registration, backup paths, manifest and GitHub Actions workflow.
- Confirmed source metadata: app 2.1.24 / versionCode 28; Room schema 15; JSON backup schema 15; migrations 1→2 through 14→15 registered; backup imports schemas 1–15. No Gradle wrapper, Gradle executable or Android SDK is present in this execution environment.
- Re-ran 11 current verification scripts: release verifier, V2 source-integrity verifier, backup snapshot/schema/media checks, bulk collection/tag/selection checks, live smart-filter checks, saved-session editing checks, and the pinned FSRS diagnostic. All 11 passed. Also ran all eight current SQLite migration smoke scripts (7→8 through 14→15); all passed.
- The pinned py-fsrs v6.0.0 diagnostic compared every transition in `test_memo_state`; the final state matched S=49.447237416 / D=6.827105750. This is standalone scheduler-core verification, not Android Gradle/JUnit or full upstream-suite parity.
- Source-level CI wiring includes lint, unit tests, and API 35 Room instrumentation. The latest user-reported workflow failure was emulator boot timeout before `connectedDebugAndroidTest`; the workflow now enables KVM and allows 900 seconds. This change still requires a fresh GitHub Actions run.
- Remaining acceptance gates: successful GitHub Actions lint/build/JUnit/emulator run; actual Android JSON export/import round-trip; populated historical Room migration runtime coverage; signed APK certificate continuity using the existing external key; and physical-device update/offline/backup acceptance. Continue auditing approved V1/V2 requirements (advanced editor/accessibility, broader smart collections/bulk workflows, deeper analytics/time-spent reliability, and audit attribution). Do not start V3.
- No production source, app version/versionCode, Room/backup schema, signing material, or original blueprint was changed in this audit. No APK was built or released. The original `StudyForge_Plan.txt` remains unchanged.

---

## 2026-11-26 — Study crash hardening and one-card UX / Library responsiveness

- Hardened `LatexFormulaView`: math parsing is cached between unrelated Compose recompositions, input above 1,500 characters uses a bounded plain-text fallback, and parser construction/assignment failures display a readable fallback instead of propagating into the Study/Library UI. The exact physical-device crash cause is not proven without its Android stack trace; malformed/unsupported imported formulas are a plausible trigger.
- Study queue derivations (today's logs, due cards, sorted/mode-specific queue, active saved-session filter) are now memoized so answer reveal, option selection and other local state changes do not repeatedly filter/sort the full question list. Content blocks are grouped by question ID once rather than scanning the complete block list for each recomposition.
- The Study flow continues to display exactly one active question. Added explicit card position/progress, renamed the reveal action to “Show answer”, and made Due mode move through the queue via Again/Hard/Good/Easy ratings rather than manual Previous/Next skipping. Practice and other exploratory modes retain manual navigation.
- Library search is debounced by 180 ms, and filtering plus saved-filter count calculations run on Dispatchers.Default rather than the UI thread. Question previews are capped at 360 characters and math is represented by a light “Math formula available” hint; the full formula is rendered only after opening the question or in the single active Study card. This reduces repeated native math-view creation while scrolling the Library.
- Added `tools/verify_study_ui_performance.py` and wired it into CI plus `verify_v2_source_integrity.py`.
- No FSRS source/test changes, Room migration, backup-schema change, version bump, signing change, APK build or release. Identity remains 2.1.24/versionCode 28, Room 15, JSON backup 15; original `StudyForge_Plan.txt` remains unchanged.
- Verification boundary: static source checks can run locally. Android Gradle/Compose compilation, Android unit tests, runtime crash reproduction and physical-device acceptance still require CI/device execution. A crash log is still needed to identify the precise original exception.

## 2026-11-26 — Cloze reimplementation source check (unreleased)

The Cloze source implementation has been replaced with the bounded scanner described in `docs/reference/CLOZE_REIMPLEMENTATION_AUDIT.md`. Standalone Kotlin harnesses passed: 7 parser/rendering checks and 5 CSV interchange checks. Current source-contract verification scripts passed, including the new Cloze verifier and the bulk-collection verifier. A Room Android instrumentation regression now exercises a Cloze question through question-version creation and collection assignment, but it has not been executed locally. Gradle and Android SDK are not installed in this environment, so no Android APK was built and no device crash was reproduced. Treat this as source-ready for CI, not as a verified release or confirmed phone-crash fix.


## 2026-11-26 — rating button layout patch

- Source fix: compact equal-width Again/Hard/Good/Easy buttons and single-line labels for narrow devices.
- Static verification: `verify_study_ui_performance.py` now asserts compact 4 dp horizontal content padding and `maxLines = 1` / `softWrap = false`.
- No Android APK was built in this environment; run GitHub Actions and visually confirm on the phone before treating the UI fix as device-verified.

## 2026-11-26 — bottom navigation label clipping fix

- Fixed narrow-screen bottom navigation labels: `Collections` displays as `Folders`, and `Progress` displays as `Stats`; full names remain available to accessibility services.
- Forced all seven display labels onto one line with compact 10sp typography. Touch targets and tab routing are unchanged.
- Added and CI-wired `tools/verify_navigation_layout.py`; aggregate V2 source-integrity verification now requires this regression gate.
- Current CI-wired Python source/migration checks pass locally. Android lint, Gradle/JUnit, emulator instrumentation, APK build and phone confirmation remain pending.
- No version, FSRS, Room/backup schema, signing, or original plan changes.


# Build status addendum — V3.0 batch 1 (2026-11-26)

- Added Paging 3 runtime/Compose and Room Paging dependencies.
- Added lightweight Library paging projection, filtered `PagingSource`/count DAO queries, repository, ViewModel, Compose paged-row component, bounded Study queue snapshot API, and Room instrumentation regressions.
- No Room/backup schema change; no app version bump; FSRS and signing configuration untouched.
- Static source review and archive-level checks are available, but Android Gradle/KSP compilation and emulator tests are **not verified**: this environment has no Gradle executable or Android SDK. Run GitHub Actions before treating this batch as buildable.
- Production Library/Study screens still use legacy full-list state; this is an architectural foundation only, not the completed pagination migration.

- The workflow now runs `verify_v3_paging_foundation.py`; development APK artifact labels are marked `V3.0-dev` to avoid presenting this as a 2.1.24 release.
- Local result: all 22 verification scripts invoked by the workflow pass, and the pinned FSRS diagnostic still passes. Ten historical version/schema fixture scripts are intentionally not part of current CI and fail when run against the current schema-15/version-2.1.24 source because they assert old snapshot values.


# Build status addendum — V3.0 Batch 2 Library integration (2026-11-26)

- Source implementation: active Library route now uses Paging 3 `LazyPagingItems` and lightweight Room projection rows. Database-backed filter counts, saved-preset counts, criteria-driven search/filtering, ID-based selection and chunked bulk status/difficulty/tag/collection actions are wired.
- Local static checks PASS: `verify_v3_batch2_readiness.py`, `verify_v3_paging_foundation.py`, `verify_backup_schema_15.py`, `verify_v2_source_integrity.py`. The new Room tag-substring instrumentation assertion is source-added only.
- Not verified: Gradle/Kotlin/Compose/KSP compilation, Android JUnit, Room instrumentation, emulator CI, signed APK, or physical-device behavior. This environment has no Gradle executable/wrapper or Android SDK.
- Global tag-manager CRUD has been restored in the paged destination. App-wide `observeQuestions()` remains for Home/Study/Progress; only the active Library path is paged.
- No APK, release or version bump. App remains 2.1.24/code 28; Room/backup schema 15; FSRS, signing identity and original plan unchanged.


# Build status addendum — V3.0 Batch 3 (2026-11-26)

- Added the bounded database-side Study queue query contract and wired its source-readiness verifier into CI. The query applies Study mode, saved-preset filters, collection membership and performance criteria before returning bounded IDs; hydration preserves snapshot order.
- Added `StudyQueueQueryTest` and Room instrumentation coverage for query validation, filters and mode ordering. These tests are source additions only; they have not been run by Gradle or on an Android emulator.
- Local source verifiers: Batch 3 readiness passed 7/7; Batch 2 readiness, Paging foundation, V2 source integrity, release 2.1.24, and all current non-historical checks passed. The all-files sweep also ran retired historical backup-schema 10/12/13 and release 2.1.16/2.1.18–2.1.23 scripts; those 10 failures are expected because those scripts assert obsolete fixture/version values, not current regressions.
- This environment still has no Gradle executable/wrapper or Android SDK/ADB, so Kotlin/KSP compilation, JUnit, Room instrumentation, APK build and device acceptance were not run.
- Active StudyScreen still consumes the full question list; queue API/UI integration, process recreation, exact daily quota/order parity, database aggregate migration, and 10k/50k benchmarks remain open.
- App remains 2.1.24/versionCode 28, Room schema 15, JSON backup schema 15. FSRS, signing setup and original `StudyForge_Plan.txt` are unchanged. No APK was produced.

## 2026-11-26 — V3.0 Batch 4 production Study queue migration

- Replaced `StudyScreen`'s full `List<QuestionEntity>` input with bounded Room ID snapshots and on-demand card hydration. Production app wiring now uses `QuestionRepository`; topic choices come from a distinct-topic Room flow.
- Preserved separate daily New/Review caps with independent `DueNew` and `DueReview` queries, including Oldest/Weakest/Random review ordering. Saved-session criteria are applied in SQLite. Exam mode selects eligible MCQ/True-False/Numerical/multipart records in Room and respects the exam randomize setting.
- Active queue IDs/fingerprint use Compose saved state to rehydrate the same snapshot after Android restores activity state. Added loading/error/retry states and queue tests.
- Static verifiers passed: Batch 4 (11/11), Batch 3 (7/7), Batch 2 readiness, Paging foundation, schema-15 backup, and V2 source integrity. The Study snapshot SQL also executed successfully in a standalone Python SQLite smoke test.
- Verification boundary: no Android Gradle/Kotlin/Compose/KSP build, JUnit, Room instrumentation, emulator, CI or physical-device test was run. Saved-state process restoration is source-wired, not runtime-proven. Home/Progress still use the global full question stream; review logs and rich content are still full-list inputs. 10k/50k benchmarks remain outstanding.
- No app version/versionCode, Room schema, backup schema, FSRS policy, signing identity or original `StudyForge_Plan.txt` change. No APK built or released.


## 2026-11-26 — V3.0 Batch 8 source update

- Room schema advanced additively from 15 to 16 with only two query-plan-driven indexes: Library sort `(updatedAt DESC, id ASC)` and Due ordering `(dueAt ASC, id ASC)`. Backup JSON schema remains 15.
- Due queue SQL now uses `dueAt ASC, id ASC`; SQLite's ascending NULL ordering preserves the previous explicit null-first order.
- Updated synthetic 10k/50k host SQLite benchmark to assert the Library, Due and collection-first-page query plans use the ordered question index without a temporary ORDER BY B-tree.
- Added populated-SQLite migration verifier and Room instrumentation test source for index presence/order; wired Batch 8 gates into CI.
- Android Gradle/KSP/JUnit, actual Room migration instrumentation, GitHub Actions and physical-device profiling remain unverified. No APK produced. App remains 2.1.24/versionCode 28; FSRS, signing and original `StudyForge_Plan.txt` unchanged.

# Build status addendum — V3.0 Batch 9 final acceptance preparation (2026-11-26)

- Added `docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md` covering GitHub Actions, Android lint/JUnit, API 35 Room instrumentation, populated schema-15→16 migration preservation, JSON backup/restore, and physical-device acceptance.
- Added `tools/verify_v3_final_acceptance.py`; 11/11 static preparation checks pass and the verifier is wired into CI.
- Re-ran all CI-wired Python migration, backup, V2/V3 source gates and the 10k/50k host SQLite benchmark. Migration 15→16 preserved populated rows and query-plan checks passed. Recent-review query still has a temporary B-tree for its final ID tie-break and is documented for measurement-led follow-up.
- Local environment has Java/Javac and kotlinc but no Gradle executable/wrapper, Android SDK tools or ADB. Android lint/compile, JUnit, Room instrumentation, emulator, APK, signing and physical-device profiling remain unverified. Do not describe V3.0 as accepted.
- App remains 2.1.24/code 28, Room 16, backup 15; FSRS/signing/original `StudyForge_Plan.txt` unchanged. No APK produced.

---

# Toolchain bootstrap attempt — 2026-11-26 (ChatGPT execution environment)

## Environment inspected

- OS/architecture: Debian GNU/Linux 13 (trixie), x86_64.
- Available resources at inspection: approximately 30 GiB free disk, 5.8 GiB RAM, 3 visible vCPUs.
- Java/Javac: OpenJDK 21.0.12.1 is present; the project specifies Java 17. JDK 17 is not installed.
- Gradle/Gradle Wrapper: no `gradle` executable and no wrapper files in the supplied source package.
- Android SDK/ADB: no `sdkmanager`, `avdmanager`, `adb`, Android platform or build-tools found in standard locations.
- Emulator acceleration: `/dev/kvm` is absent; no `/dev/dri` device is available. Emulator acceleration is therefore not available in this container as inspected.
- Network: DNS resolution failed for `services.gradle.org` (`curl: (6) Could not resolve host`). This prevents downloading Gradle, JDK packages, or Google Android command-line tools in this environment. APT package metadata also exposes no install candidates in the current container.

## Actions completed here

- Extracted and inspected the supplied V3.0 Batch 9 project archive and its tooling/handoff instructions.
- Ran current source/static readiness gates: V3 final acceptance preparation (11/11), Batch 8 (9/9), Batch 7 (9/9), Batch 6 (15/15), Batch 5 (10/10), Batch 4 (11/11), Batch 3 (7/7), Batch 2, Paging foundation, backup schema 15, and V2 source integrity. All reported PASS.
- `python3 -m compileall -q tools` passed. `MatchingOrderingRules.kt` passed an isolated Kotlin 1.9.0 syntax compile against signature-compatible `org.json` stubs; this does not replace Gradle compilation.
- ZIP integrity check passed.
- Added `scripts/bootstrap_android_tools.sh`, a reproducible Debian/Ubuntu bootstrap for JDK 17, checksum-verified Gradle 8.13, Android command-line tools, SDK Platform 36, Build Tools 36.0.0, ADB, Gradle Wrapper generation and a debug-build smoke test. The Google command-line-tools ZIP URL is supplied explicitly to avoid guessing a changing package revision.

## Not completed / verification boundary

- Actual installation is blocked by unavailable network/DNS and missing package sources; no Android toolchain component was newly installed.
- No Gradle build, Kotlin/Compose/KSP compile, Android JUnit, Room instrumentation, emulator test, APK build, signing, or physical-device test was run here.
- No emulator attempt was made because KVM is unavailable.
- This container's environment may be ephemeral; installation and build verification must be rerun in a network-enabled development runner using `scripts/bootstrap_android_tools.sh`.

Do not report the Android toolchain as installed or V3.0 as accepted. GitHub Actions remains the independent Android build/test route.


## 2026-11-26 — Room PagingSource invalidation instrumentation race fix

- GitHub Actions successfully reached `:app:connectedDebugAndroidTest` and started all 15 instrumentation tests. One test failed: `StudyDatabaseRuntimeTest.pagedLibraryUsesLightweightRowsStableOrderingAndDatabaseFilters`, at the immediate assertion that `source.invalid` was already true after `upsertQuestion`. The emulator-console warning occurred during startup/teardown, but the test process did start and execute all 15 tests; it is not the reported assertion failure.
- Root cause indicated by the test sequence: the test checked Room's PagingSource invalidation flag synchronously in the same coroutine turn as the completed DAO write. Room's InvalidationTracker delivers invalidation asynchronously, so the write can return before `PagingSource.invalid` is updated. This is a test timing race; the log does not demonstrate a broken Library query or a failed app feature.
- Updated the instrumentation test to wait up to 5 seconds, polling every 10 ms for `source.invalid`, then assert the flag. A genuine missing invalidation now fails with a bounded timeout and remains diagnosable. Production DAO/query behavior and database schema are unchanged.
- Re-ran all 31 Python checks explicitly listed in the current GitHub Actions workflow, including migration 7→16, backup checks, V2/V3 readiness and 10k/50k host SQLite benchmark: all 31 passed after this test-only change.
- Android instrumentation has NOT yet been rerun after the fix. The updated test must be confirmed by the next GitHub Actions emulator run. Gradle/Android build cannot be executed in this container because the Android toolchain/Gradle wrapper is absent. Do not mark V3.0 accepted until the emulator suite and remaining CI stages pass.

# Build status addendum — V3.1 Batch 2 template persistence (2026-11-27)

- Added `NumericalTemplateCodec.kt`: deterministic versioned JSON envelope for the numerical-template model, strict format-version checks, engine validation on encode/decode, bounded payload/fields/arrays, and safe rejection of malformed/unsupported payloads.
- Added dedicated structured content-block kind `numerical_template`; repository save/load methods preserve all unrelated question fields and existing content blocks. The block is included by the existing JSON backup snapshot and question-version snapshot mechanisms. Backup import now accepts the dedicated kind and enforces the 64 KiB payload ceiling.
- No Room migration or backup schema bump was needed: existing `question_content_blocks` is version-independent structured storage and is already exported/imported in schema 15. Existing old backups without this block continue through the unchanged path. Legacy Numerical exact-text grading and CSV/Anki remain unchanged.
- Added three JUnit codec test cases (JSON round-trip/attachment, unknown/oversized payload rejection, invalid formula/missing block). `verify_v31_template_persistence.py` passes 9/9; Batch 1 engine verifier passes 11/11.
- The workflow debug and signed-development artifact labels are now V3.1. Updated the legacy static artifact-label assertions accordingly; app `versionName=2.1.24`, `versionCode=28`, Room schema 16, backup schema 15, FSRS and signing identity remain unchanged.
- Full Python workflow suite result is recorded below after execution. Android Gradle compilation, Android JUnit, Room instrumentation, actual Android backup restore and phone verification remain unrun because JDK 17/Gradle/Android SDK/ADB are unavailable and download DNS is blocked.
- `StudyForge_Plan.txt` remains byte-for-byte unchanged with SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Final local regression result for this batch: **34/34 Python workflow checks passed, 0 failed** (including both V3.1 verifiers and all inherited migration/backup/V2/V3 static gates). This does not represent Android Gradle/JUnit execution.

## 2026-11-27 — V3.1 Batch 3 numerical template authoring
- Added the Numerical question editor template panel, variable/constraint/formula/unit/tolerance editing, seeded preview, and Draft/Verified status persistence.
- 35/35 workflow Python checks pass locally; new editor verifier passes 9/9; numerical engine independently compiles with Kotlin 1.9.0.
- Android Gradle/Compose build and JUnit remain pending; do not treat source checks as Android build verification.

# Build status addendum — V3.2 Batch 13 (2026-11-27)

- Added Image Occlusion rectangle-overlap diagnostics in the authoring editor. The diagnostic reports positive-area overlaps in authored order, calculates overlap as a percentage of the image area, and excludes edge-touching rectangles. Intentional overlaps remain valid; no grading or persistence behavior changed.
- Added JUnit source cases for overlapping, touching, and disjoint regions. Added `verify_v32_image_occlusion_geometry.py` (11/11) to CI static verification.
- All nine V3.2 source-contract verifiers pass: **158/158 checks**. These are static source checks only. JUnit source was not run; no Gradle/Compose build, lint, Android JUnit, emulator, CI, APK, or phone test was run.
- No Room/database schema or migration, backup schema, app version/versionCode, FSRS, scheduling, signing, or original blueprint changes.

# Build status addendum — V3.2 Batch 14 (2026-11-27)

- Hardened canonical JSON decoding for Multi-select, Matching, and Ordering advanced-question payloads. Non-string JSON members, blank entries/keys/values, and duplicate selection/order entries now fail closed rather than being coerced, silently dropped, or deduplicated into a potentially valid response.
- Exact-set Multi-select grading, exact one-to-one Matching grading, and sequence-sensitive Ordering grading remain unchanged. Import/Exam eligibility paths already consume these shared validators/decoders, so malformed legacy or imported content cannot become accidentally eligible through lossy decoding.
- Added focused JUnit source cases for wrong JSON types, blanks, duplicates, and false-positive grading prevention. Added `verify_v32_advanced_payload_strictness.py` (12/12) to the Android CI static-verification step.
- All ten `verify_v32_*.py` scripts pass: **170/170 source-contract checks**. Kotlin JUnit source was not executed. No Gradle/Compose build, lint, Android JUnit, emulator, CI workflow run, APK, or physical-device test was performed; the agreed halfway checkpoint remains pending.
- A broader legacy `tools/verify_*.py` sweep was attempted but stopped at the historical `verify_backup_schema_10.py` fixture assertion (`schemaVersion == 10`) against the current project fixture. This unrelated legacy gate is not included in the V3.2 source-contract total and was not changed.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling, signing, or original blueprint changes.

## 2026-11-28 — Batch 26 source update

- Implemented Study and Exam answer-choice identity/selection semantics, question-jump/current-question semantics, live progress announcements, and review-mark state semantics.
- Batch 26 static verifier: 17/17. Batch 25: 22/22. Batch 24: 16/16. Matching/ordering: 27/27. Multipart: 11/11. Image Occlusion: 31/31. Image Occlusion feedback: 10/10.
- The listed results are targeted static source checks only; no Kotlin compile, Gradle build, lint, JUnit execution, instrumentation, emulator, CI/APK or device test was run.
- App 2.1.24/code 28; Room 16; backup 15. FSRS, scheduling and signing unchanged.


V3.2 Batch 27 source update: added 48dp clickable answer-card minimums and Exam navigation semantics. New static verifier 10/10. No Android build/runtime/device verification performed; preserve the agreed deferred checkpoint.

# Build status addendum — Batch 35 continuation audit and Android test readiness (2026-11-28)

- Independently reran all 73 non-benchmark Python script invocations from `.github/workflows/android-apk.yml`: **73/73 passed**. Ran `tools/benchmark_v3_scalability.py` separately at 10,000 and 50,000 rows; all functional and query-plan checks passed at both sizes. `python3 -m compileall -q tools` and ZIP integrity checks passed.
- The 10k/50k benchmark is synthetic host SQLite only. The recent-review query continues to use a temporary B-tree for its final ID tie-break; retain the measurement-led follow-up in `docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md` and do not add a speculative schema migration.
- Rechecked Android bootstrap environment: OpenJDK 21.0.12.1 is present, but project-required JDK 17, Gradle, Gradle Wrapper, Android SDK, sdkmanager and ADB are absent. `/dev/kvm` is absent. DNS for Gradle/Google download hosts does not resolve and APT package metadata has no JDK 17 candidate.
- Attempted `scripts/bootstrap_android_tools.sh` using the documented official Android command-line-tools archive URL. The attempt stalled during `apt-get update` (`Ign` for Debian repositories) and was stopped after 35 seconds; no toolchain component was installed.
- Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, GitHub Actions, APK/signing and physical-device/TalkBack acceptance remain unrun. See `docs/archive/LEGACY_BATCH_RECORDS.md` for exact environment evidence and the next executable sequence.
- `StudyForge_Plan.txt` remains byte-for-byte unchanged; SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. App remains 2.1.24/code 28, Room 16, backup schema 15; FSRS, scheduling, package/signing identity unchanged.


# Build status addendum — V3.2 Batch 36 Kotlin compile-error remediation (2026-11-28)

- Applied source fixes for every distinct root cause represented in the user-supplied compiler diagnostics: required QuestionEntity answer argument; imported Compose semantics extensions; corrected `selectableGroup` package and `role` property import; imported the two backup-integrity validator objects; and added canonical Map-to-pair Matching encoding.
- Corrected two stale source-contract verifiers that had been asserting invalid/incorrect Compose import forms.
- Re-ran the exact 74 Python commands in the current Android workflow: **74/74 passed**. This includes the host-only 10k/50k scalability benchmark (command 31). The two affected accessibility verifiers pass 16/16 and 10/10. See `docs/archive/LEGACY_BATCH_RECORDS.md`.
- `python3 -m compileall -q tools` passed. `MatchingOrderingRules.kt` passed an isolated Kotlin 1.9.0 syntax compile against signature-compatible `org.json` stubs; this does not replace Gradle compilation.
- **Android compile remains unverified:** no Gradle executable or wrapper is available; JDK 17 is absent (only JDK 21 is installed); Android SDK/ADB are absent. Kotlin compiler 1.9.0 is present but has no Android/Compose dependency classpath. The user-reported GitHub Actions failure can only be closed after rerunning the real workflow and confirming `:app:compileDebugKotlin`/`:app:lintDebug`.
- No Room schema migration, backup schema change, app version/versionCode, FSRS/scheduling, package/signing identity, or original blueprint change. App 2.1.24/code 28, Room schema 16, backup schema 15 remain. `StudyForge_Plan.txt` SHA-256 is unchanged at `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Batch 36 is a targeted source correction only. It does not constitute V3 acceptance, Android runtime testing, or release readiness.

## Build status addendum — V3.2 Batch 40 Library bulk-actions usability (2026-11-28)

- Responded to first-device-test feedback: Library selection controls were permanently expanded and overflowed on a narrow phone screen. Bulk actions are now collapsed by default behind a `Bulk actions` toggle; the selection bar remains compact. Expanded status/difficulty/tag/collection groups scroll horizontally, and the panel is height-bounded with vertical scrolling.
- Successful bulk actions clear selection and collapse the panel; clearing selection or exiting selection mode also collapses it.
- Added `tools/verify_v3_library_bulk_actions_compact.py` and wired it into Android CI. This verifier checks source structure only; it does not replace Compose build or device verification.
- No database/backup schema, app version/versionCode, FSRS/scheduling, package/signing identity, or original `StudyForge_Plan.txt` changes.
- Awaiting GitHub Actions Android build and user device verification of all bulk actions and narrow-screen layout. V3 remains not release-ready.

## Build status addendum — Batch 41.6 Study loading recovery (2026-12-03)

- User reports that the Batch 41.5 overlay layout is now good, but Review question details occasionally load slowly or appear stuck. The screenshot shows the Multipart parent prompt with child/content payload placeholders still loading.
- Updated `StudyScreens.kt`: preserve bounded current/next cache, fetch content blocks and Multipart child parts concurrently, apply independent 10-second query timeouts, propagate parent cancellation, record failures and provide an active-card Retry action. Consolidate multiple progress rows into one question-details loading state.
- Added `tools/verify_study_question_loading.py` to Android workflow. New verifier 10/10; existing Study UI performance verifier passed. All 79 workflow Python commands/benchmark checks passed in six bounded groups after a single combined run exceeded the container's execution limit.
- This is source/static verification only. Android compile/lint, JUnit, Room instrumentation, APK assembly and physical-device wait/flicker checks remain pending. Do not change the Batch 41.5 overlay navigation/full-width design; user explicitly approved that layout.
- Protected values remain unchanged: app 2.1.24/code 28, Room schema 16, backup schema 15, signing/package identity, FSRS/scheduling, offline-first architecture, V4 planning-only status, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Build status addendum — Batch 41.7.4 required Derivation retry regression (2026-12-06)

- Investigated the reported single `:app:connectedDebugAndroidTest` timeout in `failedRequiredDerivationContentCanBeRetried` (one failure in a 32-test run).
- Kept required-payload retry behavior for Derivation, Image Occlusion and Numerical separate from non-blocking optional rich-content failures on standard question types.
- Added stable Compose tags for the required-content error/Retry action. The test now waits for the tagged action and retries into a valid serialized Derivation block, asserting that the interactive step UI returns.
- Audited the current navigation/Study layout in source: overlay menus remain, no persistent rail/bottom bar is present, the workspace remains full-width, and the question column remains vertically scrollable with scroll-to-top on card changes.
- All 79 non-benchmark Android workflow Python commands passed in four bounded groups; focused Study/loading/navigation/Derivation checks and `python3 -m compileall -q tools` passed. The benchmark was not rerun because no database/performance path changed.
- Android Gradle/Compose compilation, lint, JUnit, Room instrumentation, connected Compose instrumentation, APK assembly and device screenshot checks remain unrun; this environment has no Gradle/Wrapper or Android SDK/ADB. Rerun GitHub Actions before considering the timeout resolved.
- App 2.1.24/code 28, Room 16, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, accepted overlay navigation and the original plan file remain unchanged.

## Build status addendum — Batch 41.7.15 (2026-12-08)

- Added question-specific accessibility labels to Study Log Retry and Mark resolved actions, plus semantic resolved/unresolved state descriptions. Visible labels and action callbacks are unchanged.
- Extended `tools/verify_v32_study_log_retry_accessibility.py` to assert the new semantics.
- Toolchain bootstrap was attempted using `scripts/bootstrap_android_tools.sh` and the documented official Android command-line-tools URL. It timed out after 60 seconds during `apt-get update` (`deb.debian.org` requests repeatedly returned `Ign`). JDK 17, Gradle, Android SDK and ADB remain unavailable; JDK 21 is present and `/dev/kvm` is absent.
- Android compilation, lint, JUnit, Room/Compose instrumentation, APK assembly and TalkBack/device checks were not run. See `docs/archive/LEGACY_BATCH_RECORDS.md`.


## 2026-12-08 — Batch 41.7.21 local verification

- Focused source-contract checks: 144/144 passed across nine Study Log/loading/rendering verifiers.
- `python3 -m compileall -q tools`: passed.
- Android Gradle/Kotlin/Compose build, lint, JUnit, Room/Compose instrumentation and APK assembly: not run locally; GitHub Actions remains required.
- Physical-device testing: deferred by user until V3.10 consolidated acceptance.


# Build and verification status — V3.2 Batch 41.7.23

- Added expandable per-entry Study Log diagnostics and a Compose regression for full prompt/message visibility and collapse behavior. Added `verify_v32_study_log_expand_details.py` to Android CI.
- Focused checks passed 164/164 across eleven count-bearing verifiers; release metadata and backup schema verifiers passed; Python compileall passed. See `docs/archive/LEGACY_BATCH_RECORDS.md` for exact commands and limitations.
- Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and physical-device checks are not claimed locally; GitHub Actions remains authoritative.
- Protected app 2.1.24/code 28, Room 17, backup 15, migrations, FSRS/scheduling, 3,000 ms timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum remain unchanged.


## Batch 41.7.24 status (2026-12-08)
- Static checks: 174/174 focused source-contract checks passed; release 2.1.24 and backup schema 15 verifiers passed; Python compileall passed.
- Android Gradle/Compose compile, lint, JUnit, Room/Compose instrumentation, APK assembly and device checks: not run locally; GitHub Actions required.
- New required CI regression: `studyLogCopiesCompleteDiagnosticsToClipboard`.

## 2026-12-09 — V3.2 Batch 41.7.35 Study Log failure insights

- Added a collapsed-by-default, presentation-only Study Log insights panel with deterministic failure-category frequency counts and recurring-question frequency (question IDs with at least two records).
- Added Compose instrumentation regression `studyLogFailureInsightsShowCategoryFrequencyAndRecurringQuestionsWithoutMutatingLogs` and CI verifier `tools/verify_v32_study_log_failure_insights.py` (14/14).
- All 20 `verify_v32_study_log_*.py` scripts passed, including the new verifier; `python3 -m compileall -q tools` passed. Current release/source-integrity, V3 paging foundation, navigation layout, and study-format source verifiers passed.
- Preserved app version 2.1.24/code 28, Room schema 17, backup schema 15, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Environment: OpenJDK 21.0.12.1. No Gradle executable, Gradle Wrapper, Android SDK, or ADB available. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack, and physical-device checks were not run. GitHub Actions remains the required Android verification gate.
- Historical verifier scripts pinned to older backup/release versions (backup schema 10/12/13 and releases 2.1.16–2.1.23) are archival and naturally fail against the current 2.1.24/schema-15 source; current `verify_release_2_1_24.py` and `verify_v2_source_integrity.py` pass.


## 2026-12-09 — Batch 41.7.39 Study Log recurring failure patterns

- Added deterministic question/category recurrence grouping (two or more records) to the collapsed Study Log insights panel, showing count and latest occurrence for up to five patterns. Existing question-level summaries and category trends remain.
- Added Compose regression `studyLogRecurringFailurePatternsGroupByQuestionAndCategory` and CI source verifier `tools/verify_v32_study_log_recurring_patterns.py` (15/15).
- All 24 focused Study Log verifiers passed (291/291 checks); `python3 -m compileall -q tools` passed.
- `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Environment inspection: OpenJDK 21.0.12.1 is present; JDK 17, Gradle executable, Gradle Wrapper, Android SDK and ADB are unavailable. Android compile/lint/JUnit/instrumentation/APK/emulator/TalkBack/physical-device checks were not run. GitHub Actions is required for Android verification.
- App 2.1.24/code 28, Room 17, backup schema 15, FSRS/scheduling, retry behavior, 3,000 ms timeout, package/signing identity, offline-first behavior and full-width overlay navigation remain unchanged.

## 2026-12-09 — Batch 41.36 verification
- `verify_backup_preset_collection_reconciliation.py`: 13/13.
- Existing `verify_backup_cross_record_consistency.py`: 14/14.
- `verify_backup_schema_compatibility_matrix.py`: 30/30.
- Related regressions: collection identity 10/10; collection-link integrity 15/15; saved-session collection restore 13/13 (updated to recognize the shared rule); advanced integrity 12/12; backup round-trip acceptance 13/13.
- `python3 -m compileall -q tools`: passed.
- Kotlin compilation/JUnit/Room instrumentation/lint/APK/emulator/physical-device checks were not run. A broad attempt to run every backup verifier was interrupted by the execution time limit; no all-suite pass is claimed.
- Protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.



## Batch 42.70 — CI verifier correction

The screen-scoped collections observer already includes Image Occlusion tab 8. The CI source verifier was stale and expected the old condition. Its contract now explicitly checks both observer activation for tab 8 and the standalone destination mapping. This is a verifier-only correction; Android build/runtime status remains pending GitHub Actions.

### Batch 43.01 — Numerical interchange safety (2026-12-30)

- CSV preview rejects Numerical rows because flat CSV/Anki interchange cannot serialize the required `numerical_template` content block.
- CSV and Anki TSV exports omit Numerical questions to prevent silent template loss.
- Added regression tests and `testdata/V3_10_All_Question_Formats_5_Numerical.sfq.json` (14 questions: five Numerical plus one of each other Question Pack v1 format).
- Kotlin/JVM/Android execution is pending exact-ZIP CI; no runtime pass is claimed.

### Batch 43.03 — optional-content retry test determinism (2026-12-30)

- Latest CI run `52779969655`: lint and JVM tests passed; 116/117 Android connected tests passed.
- Sole failure was a 10-second Compose timeout in the optional-content retry test. The test now coordinates its first loader failure with `CompletableDeferred`.
- Room benchmark collector validated 10,000- and 50,000-row datasets.
- Batch 43.03 requires an exact-ZIP CI rerun. No Android runtime pass is claimed yet.
