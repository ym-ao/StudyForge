## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

CI run `52956894754` was reported successful (5m27s). Raw historical logs and CI artifact bundles were removed; concise reviews and benchmark JSON remain.

## 2026-12-31 — Batch 43.10 CI success and evidence cleanup

GitHub Actions run `52956894754` was reported successful; build duration was 5m27s. The result is summarized in `evidence/V3_10_CI_run_52956894754_review.md`. Removed bulky raw `.txt` logs and archived CI `.zip` bundles from `evidence/`; retained concise Markdown reviews and benchmark JSON. No source code or runtime tests were removed as part of this cleanup.

## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

- Corrected the Batch 43.09 scan boundary after the supplied Actions log showed the archive-independence check still failing in CI despite a local 13/13 result.
- The guard now derives its target set from the 207 Python verifier commands actually registered in `.github/workflows/android-apk.yml`, deduplicates resolved paths, and excludes only its own implementation. Non-CI `verify_*.py` utilities are no longer accidentally included.
- Added actionable diagnostics listing every workflow-invoked verifier that contains a prohibited archive/delivery identity marker. Synthetic positive and negative probes remain in place.
- Local results: architecture 13/13; current-handoff consistency 179/179; CI inventory 4/4 (207 commands). These are static checks only. Exact Batch 43.10 GitHub Actions, Gradle, Android connected tests, APK assembly and signing remain unverified.
- Packaging is rebuilt and ZIP integrity/checksums are verified independently; the earlier Batch 43.10 delivery artifact was incomplete and must not be used.

## V3.10 Batch 43.09 — self-excluding archive-identity guard (2026-12-31)

- Diagnosed the supplied Actions failure at `verify_ci_verification_architecture.py` (11/12): its archive-independence scan included the guard's own source and matched its own marker definitions.
- Excluded only the architecture guard from its scan of other source verifiers and added synthetic probes for stale ZIP-identity and hardcoded delivery-filename regressions.
- Preserved the full CI verifier inventory and Android runtime gates. No app behavior or runtime tests changed.
- Local checks: architecture guard 13/13; current-handoff consistency 179/179; Batch 43.05 handoff regression 4/4; retry diagnostics 8/8; CI inventory 4/4 with 207 unique commands; V2 source-integrity and Batch 43.07 optimization 10/10; changed Python compilation. The full 207-command workflow sweep was not completed locally.
- The supplied Actions run stopped before Gradle; no Android test, APK or signing result is claimed for this batch.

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

## V3.10 Batch 43.05 — optional-content retry test diagnostics (2026-12-30)

- Latest supplied Actions log archive: `logs_142801156872.zip`, SHA-256 `d519cf9932fd4c2dd8692cc4ac57f27b387f6d81a35bc19cd1ad52054fe8004a`; preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`.
- CI run checked out commit `977127e494e22f8a3172dbc77b9784070563a6da`. Android 15 connected suite ran 117 tests: 116 passed, 1 failed in `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry` with a generic 10-second Compose timeout. The uploaded archive did not include the XML test report or a stack frame identifying which wait failed. Do not infer a production UI defect from this evidence.
- Updated the focused Compose regression to exercise the actual Flashcard answer while optional content is pending; capture the expected `LOAD_ERROR`; name each asynchronous checkpoint (loader start, failure recorded, retry affordance, second attempt, successful content); and include attempt/failure state plus a recursive semantics snapshot in timeout diagnostics.
- Preserved the controlled first-failure gate and strict success checks: the retry must load the supplemental block, remove the retry affordance, preserve the revealed answer, and result in exactly two loader attempts.
- Added `verify_batch_43_05_retry_diagnostics.py` and registered it in CI. Updated the current-handoff verifier and Batch 43.04 regression guard for the new test contract and exact Batch 43.05 ZIP identity.
- No production StudyScreen change was made: the available log does not establish that the production retry UI is defective. No runtime tests were deleted; the 116 passing connected tests and migration/backup coverage remain intact.
- The supplied run measured lint 43s, JVM unit tests 12s, and connected Android tests 3m18s. Instrumentation APK verification/build was about 2m11s. This is cached CI timing, not proof of a faster future build. The 205 existing Python verifier commands remain; this batch adds one focused guard.
- Local source/static checks can be run for this batch, but Android/Kotlin compilation, JVM execution on this changed source, emulator execution, APK assembly, signing continuity and physical-device acceptance are **not yet verified**. V3.9 remains OPEN pending a successful exact-source CI run; V3.10 physical-device acceptance remains pending.

## V3.10 Batch 43.04 — CI verifier repair and test-suite review (2026-12-30)

- Latest supplied Actions run: `52794650073`; checkout `e6e4db6e2783ea9b6d86f395497e4f259a2c165e`.
- Exact supplied log is preserved at `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 `e5be22febad0b624eec397e69f3d1bd99449d7c20925feff19d1235393571911`).
- CI reached the static verifier stage. The V3.9 checkpoint passed **36/36**. The final V3 acceptance verifier failed **2/179**: stale current ZIP identity and an obsolete optional-content retry assertion that still expected the old message-only `waitUntil` implementation.
- Corrected the handoff verifier's batch/ZIP identity to this cumulative delivery and updated the retry regression assertion to verify the current `CompletableDeferred` handshake, explicit failure release, retry disappearance, and exactly two loader attempts.
- Added `verify_batch_43_04_regressions.py` and registered it in CI to prevent either stale-verifier regression.
- Test-suite review: retained functional JVM and Android connected tests, migration/backup contracts, and current V3.9 coverage. Removed no runtime regression tests because the supplied log contains no evidence that any are redundant or safe to delete. The stale historical source assertion was replaced, not kept as a duplicate.
- Build-time note: this run stopped before Gradle tasks; therefore it provides no measured Gradle/build duration. CI still has 205 pre-existing Python verifier commands; this batch adds one small guard. We did not weaken Android test coverage or remove migrations/backup checks to chase an unmeasured runtime.
- No Android connected-test, Room benchmark, APK, signing, or physical-device result is claimed for Batch 43.04. V3.9 remains OPEN pending exact-source CI evidence; V3.10 physical-device acceptance remains pending.

## V3.2 Batch 42.86 — V3.9 instrumentation Context correction (2026-12-30)
Batch 42.86: removed the instrumentation Context.filesDir setup precondition after Actions checkout 62c898d4d84caea21dfcf227861aab40c18d44bb showed 15 StudyDatabaseRuntimeTest cases aborting in @Before. The benchmark now writes optional report files through the target-app Context and keeps marker-first collection with both-package fallback diagnostics. Exact ZIP-to-commit mapping is unproven; V3.9 remains OPEN.
- Inspected the latest supplied Android 15 Actions log (SHA-256 `6ae90297d0af1535282583dde1734185827daabb4a238c2b59921d756370fa08`, checkout commit `62c898d4d84caea21dfcf227861aab40c18d44bb`). Fifteen `StudyDatabaseRuntimeTest` cases failed in the shared `@Before` because the instrumentation Context `filesDir` could not be created. The benchmark test body never ran, so no JSON marker or Android Room metrics were produced. Exact ZIP-to-commit mapping is unproven.
- Removed the instrumentation Context `filesDir` hard precondition. Optional report files now use the target-app Context from `ApplicationProvider`; compact Logcat/stdout marker capture remains primary. The collector now tries both target and instrumentation package IDs for fallback and reports installed-package diagnostics.
- This changes test harness/evidence handling only. Protected app/version/schema/signing, FSRS/scheduling, offline-first and original plan invariants remain unchanged. V3.9 remains OPEN; V3.10 remains physical-device acceptance. A fresh exact Batch 42.86 Actions run is required.


- Inspected Actions run `52593057104`, checkout `21f86b66f2939c57fb34bdd1853322350558eddd`. The current handoff consistency guard returned 178/179; its sole failure was `handoff names current cumulative ZIP`.
- Root cause: the guard expected the batch label after the Markdown field prefix, but the handoff correctly contained the concrete ZIP filename inside backticks. Updated the guard to compare the exact filename.
- The CI run stopped before Android Gradle stages. Its V3.9 evidence artifact was 1,175 bytes; it does not establish Android connected tests, Room metrics, JVM/lint, APK or signing results.
- V3.9 remains OPEN; V3.10 remains physical-device acceptance. Full log and review are preserved in the `evidence/` directory.

## V3.2 Batch 42.83 — V3.9 instrumentation sandbox correction (2026-12-29)

- Inspected Actions run `52544040201` (checkout `704c8eed464668d69625841c1799bdafec2508d2`). Android 15 connected tests passed 117/117 with zero skipped/failed; report collection failed at `run-as` because `com.studyforge.app` was unknown at that point.
- The merged test manifest identifies `com.studyforge.app.test` as the instrumentation package. Moved report writes to `InstrumentationRegistry.getInstrumentation().context`, made the test application ID explicit in Gradle, and updated the collector to read the instrumentation package.
- Added installed-package diagnostics for future failures and source-guard coverage for the report-storage/package contract.
- The log does not prove the precise runner cleanup behavior; the source correction avoids depending on the target app sandbox after test execution. Android compilation and exact-source runtime validation remain pending.

## V3.2 Batch 42.82 — V3.9 report collector path/diagnostics fix (2026-12-29)

- Actions run `52534457533` checked out `503f13c59babbeb67508de534e127871a0ccad50`. V3.5 source guard passed 12/12 and V3.9 source guard passed 29/29.
- Root cause: `verify_v3_final_acceptance.py` still required `:app:connectedDebugAndroidTest` in workflow YAML. The current workflow delegates this task to `run_v39_connected_tests_and_collect.py`; the stale literal-path assertion rejected the valid workflow → collector → Gradle chain.
- Fixed the legacy guard and added a V3.9 regression assertion. No production Kotlin, schema, version, package/signing, FSRS/scheduling or original plan changes.
- The run stopped before Gradle; no new Android connected-test, Room benchmark, APK or signing result is claimed. V3.9 remains OPEN; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.81 — V3.5 evidence-guard path correction (2026-12-29)

- Inspected the newly supplied `StudyForge-full-log.txt`. Actions checked out commit `43e2491cd51e278435353b69b57d0241cdb8da95`. `verify_v35_report_inspector.py` passed 8/8; `verify_v35_integration_completion.py` failed 11/12 because its historical Batch 42.78 assertion read `PROJECT_PLAN.md` instead of `VERSION_3_DELIVERY_PLAN.md`.
- Corrected the guard to read the authoritative chronological delivery plan and require both Batch 42.78 and 42.79 history entries, while preserving the Batch 42.76 handoff/evidence checks. Added a confirmed regression-prevention entry to `COMMON_BUGS.md`.
- The failure occurred before Gradle execution. The connected-test report upload found no files; the V3.9 evidence upload also found no benchmark, JVM, lint or APK files; the Gradle summary reported no Gradle build results. No Android tests, Room metrics, APK builds or signing results are claimed for this run.
- Batch 42.79's workflow-to-collector-to-Gradle source-integrity correction remains in place. V3.9 remains OPEN pending exact-source CI and inspection of Android Room JSON, connected-test reports, APK outputs and signing continuity. V3.10 remains physical-device acceptance.
- No production Kotlin, app version, Room/backup schema, package/signing identity, offline-first behavior, FSRS/scheduling or original plan content changed.

## V3.2 Batch 42.79 — V3.9 CI verifier compatibility fix (2026-12-29)

- Inspected the Batch 42.78 Actions run `52526328845`. The workflow stopped in `tools/verify_v2_source_integrity.py:134`: an outdated assertion expected `connectedDebugAndroidTest` in workflow YAML even though the task had moved into `tools/run_v39_connected_tests_and_collect.py`.
- Updated the legacy verifier to validate both required wiring edges: the emulator workflow must invoke the Python collector as a single command, and the collector must invoke Gradle `:app:connectedDebugAndroidTest` and retrieve `v39-android-room-performance.json` through ADB.
- The corrected verifier passes locally. The fix does not claim that Android tests, Room benchmarks, lint, JVM tests or APK/release tasks ran; the previous workflow stopped before Gradle execution.
- Protected app version/code, Room/backup schemas, package/signing identity, offline-first behavior, FSRS/scheduling and the original `StudyForge_Plan.txt` remain unchanged. V3.9 remains open pending exact-source CI and evidence inspection; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.77 — V3.9 regression checkpoint preparation (2026-12-29)

Added the V3.9 regression/performance checkpoint specification and CI-wired `verify_v39_regression_checkpoint.py`, covering protected app/package/plan identity and the critical existing Room/backup, format, Study queue/FSRS, Study Log and CI task matrix. Added a real Android Room instrumentation workload for deterministic 10k/50k Question and Study Log datasets, measuring query p50/p95, keyset export parity, SQLite page metadata and process PSS (one additional connected test; expected total 117); the CI emulator pulls its JSON report even when the test stage fails after writing it. Updated the workflow to capture both host 10k/50k benchmark outputs as machine-readable JSON and upload all reports with JVM XML, lint HTML, APK outputs and the public release-certificate SHA-256 fingerprint when signing is configured. Reconciled the supplied full Batch 42.76 Actions log (run `52509671994`, checkout commit `0565557dae6d380d53cc9b69c2dad32b8a984c3b`): lint passed, JVM task succeeded from cache, Android 15 connected tests 116/116, debug and signed release APK builds/uploads passed. Exact Batch 42.76 ZIP-to-commit identity and trusted prior signing-fingerprint continuity remain unverified. Host SQLite benchmarks are not Android Room/device performance. The CI verifier inventory is now 205 unique commands; this is not a local full-sweep claim. Batch 42.77 has not yet run its own Actions workflow; V3.9 remains prepared, not accepted. No production Kotlin, schema, FSRS/scheduling, package identity or original plan content changed.

## V3.2 Batch 42.76 — V3.5 integration closeout evidence (2026-12-29)

- Inspected `StudyForge-android-connected-test-reports.zip` with the repository's report inspector: 116 records / 116 unique cases; 116 passed; 0 failed, errors, skipped, conflicts, duplicates or parse errors.
- XML timestamp: 2026-12-29T10:08:46; Android 15 emulator. Breakdown: Room/database 44/44; Compose question formats/Study 71/71; Study Log/navigation 1/1.
- Verified presence of the real JSON backup-file round-trip, advanced payload Room reopen, editor/version reopen, Exam-history snapshot round-trip and Image Occlusion submission/per-region feedback tests.
- Recorded artifact SHA-256 and evidence limitations. The XML does not establish exact source commit identity or the other full-workflow gates. Added `verify_v35_integration_completion.py` and wired it into CI.
- No production Kotlin changes. Overall V3.5 acceptance remains conditional on exact-commit, JVM/lint/APK/benchmark and signing evidence; V3.9/V3.10 remain distinct.

## V3.2 Batch 42.75 — V3.5 integration preparation (2026-12-29)
Added `tools/inspect_v35_android_test_reports.py` to inspect connected-test JUnit XML from a ZIP, directory or single XML. It deduplicates by class/test identity, reports duplicate and mixed retry outcomes, and lists every failure/error. Added CI-wired `verify_v35_report_inspector.py` (8/8) and documented the report command and interpretation in `docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md`. Synthetic ZIP tests passed for duplicate deduplication, failure retention and mixed-outcome conflict detection. Selected V3.5 readiness, backup, bounded-query, history, Image Occlusion, release-integrity and Python compile checks passed. CI inventory now has 203 unique Python commands; a complete local sweep is not claimed due execution limits. Android Gradle/Kotlin/JUnit/Room/Compose/lint/APK/emulator checks remain pending exact-source GitHub Actions; no production behavior or protected version/schema/FSRS/signing/offline-first/original-plan invariant changed.

## V3.2 Batch 42.74 — scroll to and pointer-tap Image Occlusion submit (2026-12-29)

- Inspected the Batch 42.73 workflow log and the separately uploaded connected-test report ZIP. The workflow log is the authoritative run evidence: it completed 116 Android 15 tests with 115 passing and one Image Occlusion Practice failure after both fields were populated; the Check labels button remained visible and feedback did not appear after `performClick()`.
- The report ZIP is stale relative to that workflow: its XML timestamp is 08:43:03Z and logcat timestamps are around 08:42Z, while the supplied workflow began at 08:55:19Z and ran connected tests around 09:00Z. Its older Study Options trigger failure is not attributed to Batch 42.73.
- The Batch 42.73 parent-Column test-host correction advanced the test beyond the earlier Study Options checkpoint, so the earlier root-layout explanation was incomplete. No production UI/grading defect is established by this evidence.
- Batch 42.74 updates the test to assert the Check labels Button has click action and is enabled, scrolls it into the visible review viewport, then uses `performTouchInput { click() }`. Existing feedback count, button removal and per-region correctness/incorrect-answer assertions remain strict.
- `verify_study_format_rendering.py` passes **58/58** locally. Android Gradle/Kotlin/emulator execution is unavailable here; exact Batch 42.74 CI is required. No production, DB/backup schema, FSRS/scheduling, version/signing or original plan changes.

## V3.2 Batch 42.73 — align Compose test host with production layout (2026-12-29)

- Inspected the Batch 42.72 connected-test XML and logcat artifact: 115/116 Android 15 tests passed; the only failure was the Image Occlusion Practice Study options trigger remaining Collapsed after a pointer tap.
- Compared the exact production host in `StudyForgeApp.kt` with both test mounts. Production places `StudyScreen` inside `Column(Modifier.fillMaxSize())`; the tests mounted it directly at the Compose root. The root-level host did not reproduce production layout for the emitted options-row and full-size content siblings.
- Wrapped the shared `renderReviewQuestion` helper and direct Numerical Practice test in the production-equivalent parent Column. Preserved pointer interaction, state/popup/menu assertions and full Image Occlusion answer/grading checks. Added a source-verifier guard and documented the layout-testing rule in `COMMON_BUGS.md`.
- Local Android build/runtime was not available. Exact Batch 42.73 CI must verify instrumentation compilation and all 116 connected tests. No production code or protected version/schema/signing/FSRS/scheduling invariant changed.

## V3.2 Batch 42.72 — repair current-batch CI metadata (2026-12-29)

- The uploaded Batch 42.71 workflow stopped at `verify_current_handoff_consistency.py`: 162/168 checks passed; six failures were current-batch metadata mismatches. The verifier still set `BATCH` to 42.69, and the handoff did not contain the required exact current source ZIP marker.
- Updated the verifier constant to Batch 42.72, added the exact ZIP marker, and aligned the current headings/markers in the master plan, implementation status, build status, roadmap and development log.
- The failure occurred before Gradle. This run supplies no Kotlin compilation, APK assembly, instrumentation or connected-test evidence. No production source or protected version/schema/signing/FSRS/scheduling invariant changed.

## V3.2 Batch 42.71 — fix workspace instrumentation fixture (2026-12-29)

- The uploaded Batch 42.70 GitHub Actions log confirms the prior source-verifier gates passed and `:app:assembleDebug` completed. The build then stopped at Android test Kotlin compilation with `StudyQuestionFormatRenderingTest.kt:2062:17 No value passed for parameter 'answer'`.
- Root cause: the new workspace listing test instantiated `QuestionEntity` using named properties after `prompt`, but omitted the entity's required third constructor parameter, `answer`.
- Added the encoded R1/R2 response labels to that fixture and strengthened the workspace source verifier to protect the required answer payload. No production source, persistence, schema, queue, grading or scheduling behavior changed.
- Fresh CI is required to confirm instrumentation compilation and downstream connected tests. No APK/runtime success is claimed for Batch 42.71.

## V3.2 Batch 42.69 — standalone Image Occlusion workspace (2026-12-29)

Implemented a separate top-level Image Occlusion destination, rather than nesting it under Review. The workspace loads existing Image Occlusion records with a bounded timeout, provides search and subject/chapter filters, All/Ready/Drafts grouping, region-count summaries and retry behavior. Selecting a card opens the existing Question Editor; creating a card opens that editor with Image Occlusion selected by default. The workspace does not duplicate card storage, review queues, grading, history or scheduling. Existing content-block, region validation, overlap, accessibility, backup and FSRS paths remain authoritative. Added a Compose regression test for listing and create/edit/practice routing, plus a filtered-queue assertion. `Start Image Occlusion practice` enters the existing Study queue in Practice mode with the question type filtered to Image Occlusion and offers a return to the workspace. Fixed the missing Compose `click` import in the previously failing instrumentation test compile. Local static checks include the CI command inventory **4/4 (202 unique commands)** and verification architecture **9/9**. Android CI/build/runtime acceptance remains pending for this exact ZIP.

## V3.2 Batch 42.68 — pointer-tap diagnostic for Study options trigger (2026-12-23)

- Reviewed the Batch 42.67 CI run (workflow `51166852321`, commit `706c1395e8932f8c9e4548368e05b18a845bc502`): source verifiers passed, app and instrumentation APKs packaged, and Android 15 ran 114 connected tests with 113 passed and one failure.
- The Image Occlusion Practice test still failed at the trigger Expanded-state checkpoint; its semantics snapshot reported `Collapsed`. The Batch 42.67 unmerged-tree selector experiment was insufficient.
- Changed only the Compose test interaction to `performTouchInput { click() }` while retaining the tagged trigger, click-action assertion, state/popup/item waits and strict grading checks. Production UI behavior and protected invariants are unchanged.
- Root cause remains unknown. This is not a runtime fix claim; exact Batch 42.68 CI is required.

## V3.2 Batch 42.67 — target the Study options IconButton in the unmerged semantics tree (2026-12-23)

- Inspected the exact Batch 42.66 GitHub Actions run (checkout commit `96a71925d259a79c877fc7b3791c6f03e07bb4d8`). CI passed the Python source-verifier gates and compiled/packaged the Android app and instrumentation APKs. Android 15 executed all **114 connected tests; 113 passed and 1 failed**.
- The sole failure was `StudyQuestionFormatRenderingTest.imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, timing out at the **trigger expanded-state** checkpoint. The all-roots semantics snapshot still showed the trigger as `Collapsed`; popup and Practice-item stages were therefore not reached. The earlier Batch 42.66 verifier-only fix exposed this runtime failure but did not resolve it.
- Batch 42.67 changes only the test selector for the Study options IconButton to `useUnmergedTree = true`, matching the explicit unmerged-tree selection already used for popup and Practice-item nodes. The click-action assertion, click, Expanded-state wait, popup wait, actionable-item wait and strict grading assertions remain intact.
- This is a targeted semantics-selector experiment, **not a confirmed root-cause fix**. No production UI behavior, Room query, queue ordering, grading, FSRS/scheduling, app version, Room/backup schema, package/signing identity or original plan changed.
- Local verification: Image Occlusion feedback **21/21**, format rendering **54/54**, handoff consistency **165/165**, question-version identity **22/22**, and Python `compileall` passed. The broad 201-verifier sweep timed out; its active verifier passed when rerun independently, so no full-sweep pass is claimed.
- Local source-verifier results and ZIP/checksum integrity are recorded below after execution. Android Gradle/Compose runtime and the 114-test suite require a fresh GitHub Actions run on this exact ZIP. Physical-device acceptance remains deferred to V3.10.

## V3.2 Batch 42.66 — make Image Occlusion Practice verifier argument-tolerant (2026-12-23)

- Inspected the supplied Batch 42.65 CI log. The repository-wide handoff-consistency verifier passed **165/165** checks, but the CI-wired Image Occlusion feedback source verifier stopped at **20/21**. No Gradle or Android connected-test execution followed that failure.
- The single failure was a stale exact-string assertion requiring `onNodeWithTag("study-mode-option-Practice").performClick()` with no arguments. The actual test correctly uses `useUnmergedTree = true` for the Practice item click, consistent with the popup and menu-item queries.
- Updated only the existing source verifier to accept either the default merged-tree call or the explicit unmerged-tree argument. The check still requires the Practice tag and an actual `performClick()` call; no runtime assertion was removed.
- No production Kotlin, UI behavior, Room query, queue ordering, grading, FSRS/scheduling, schema, app version, package/signing identity or original plan changed.
- Local verification: Image Occlusion feedback **21/21**, format rendering **54/54**, handoff consistency **165/165**, Python compileall passed. Android Gradle/Kotlin compilation, JVM tests, Room/Compose instrumentation, lint and APK assembly remain unverified until CI runs this exact ZIP. The latest supplied run did not execute Android tests.

## V3.2 Batch 42.65 — align current-source metadata and historical verifier contracts (2026-12-23)

- The supplied Batch 42.64 CI run failed before Android/Gradle execution: the repository-wide handoff-consistency verifier reported **160/165** checks. Five checks were stale: implementation heading, roadmap current-focus heading, Practice selector contract, historical popup-heading evidence location/current actionable-item selector, and development-log heading.
- Updated the existing verifier to use Batch 42.65 as the current source, accept the current unmerged-semantics Practice selector/click, and find the historical disabled-heading checkpoint in `COMMON_BUGS.md` where that confirmed diagnostic history is recorded. No meaningful runtime assertion was removed or relaxed.
- Reconciled current-source markers in the handoff, project plan, implementation status, build status, roadmap and development log. Older batch records remain historical.
- This is a static-verifier/documentation consistency repair only. It does not fix or claim a fix for the unresolved Room Ordered-mode result or Compose popup runtime behavior.
- Full Android CI, Kotlin/Gradle, JVM, Room/Compose connected tests, lint, APK assembly and physical-device acceptance were not run locally. The latest supplied Batch 42.64 log stopped at static checks, so Android runtime remains unverified.

## V3.2 Batch 42.64 — repair popup verifier argument-tolerant matching (2026-12-23)

The supplied Batch 42.63 log failed one static check (52/53) because the verifier expected `onAllNodesWithTag("study-options-overflow-menu")` with no additional arguments. The actual valid Compose call passes `useUnmergedTree = true`, so the exact-string check rejected the source it was intended to validate. Updated the existing check to accept the call with named arguments and added a separate guard requiring the popup container, Practice item lookup and click to use the unmerged semantics tree. `verify_study_format_rendering.py` now passes 54/54 locally. No production code changed. Android runtime gates remain pending the exact Batch 42.64 GitHub Actions run.

## V3.2 Batch 42.63 — isolate Room persistence and Compose popup semantics (2026-12-23)

- Revisited both Batch 42.62 failures against the exact Batch 42.62 source. The previous timestamp-default explanation for Ordered mode is disproved: both rows already specify `createdAt = 100L`, but CI still returned the reverse order.
- Added Room read-back assertions for `sq-weak` and `sq-strong` (`createdAt` and `subject`) before the repository snapshot call. This makes persisted fixture state an explicit checkpoint. No production SQL or repository behavior was altered.
- Changed popup container and Practice item queries to use the unmerged Compose semantics tree. This tests the selector/semantics-tree hypothesis without changing user-facing menu behavior.
- Updated COMMON_BUGS.md to correct the disproved diagnosis and keep both root causes explicitly unknown.
- Verification performed here: source diff inspection, required-string checks, archive integrity and SHA-256 manifest refresh. Android runtime/toolchain tests were not run; Batch 42.63 must be validated by GitHub Actions.

## V3.2 Batch 42.62 — state-transition diagnostics and deterministic queue test fixture (2026-12-21)

- Batch 42.61 GitHub Actions completed Kotlin/test compilation, lint and APK assembly, then ran 114 Android 15 connected tests: **112 passed, 2 failed**.
- Image Occlusion Practice still timed out at the Study options Popup container. The trigger exposed a click action, but the captured semantics did not show the Popup. The exact boundary was not yet established.
- A separate Room test failed because its Ordered-mode fixture relied on generated `createdAt` timestamps while expecting an ID tie-break.
- Batch 42.62 adds a trigger `StateDescription` checkpoint (`Collapsed`/`Expanded`) before Popup visibility, and sets identical explicit `createdAt = 100L` values for the two Math fixture rows. No production queue SQL or review behavior changes.
- Static/source checks and ZIP integrity are pending in this handoff. Android runtime verification is pending the exact Batch 42.62 GitHub Actions run. Do not claim 114/114 until CI confirms it.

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

# Development log — V3.2 Batch 42.59 (2026-12-19)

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



## V3.2 Batch 42.55 — stabilize Practice-mode menu selection in Image Occlusion UI test (2026-12-18)

- Inspected the complete `StudyForge-full-log.txt` from GitHub Actions run `50325668803`, which checked out commit `af12f693d5a7b2cb6449b1ca792db5938ecb9ee3`. The static verifier inventory, migration/backup/source-contract checks, Kotlin compilation, lint, JVM unit tests, target and instrumentation APK assembly, and the instrumentation DEX gate all passed. The Android 15 emulator booted and executed all **114 connected tests: 113 passed, 1 failed**. The only failure remained `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`.
- The failing action was the test's attempt to find the literal text `Practice` in the overflow menu. The UI source conditionally prefixes the selected menu item with `✓  `. The log does not include a semantics snapshot at this earlier failure point, so it cannot establish whether the menu item was hidden/not opened or merely had the decorated label. In either case, the exact-text selector was brittle and failed before answer entry or grading; this is not evidence of a grading defect.
- Added a stable `study-mode-option-$item` semantics tag to the existing Study mode menu items. The Image Occlusion test now waits for and clicks `study-mode-option-Practice` in the unmerged semantics tree rather than relying on the visible label. The test still verifies the Practice-mode notice, both answer fields, enabled submit action, strict 1-of-2 grading result, per-region labels, and retained input. No queue, grading, FSRS or scheduling behavior changed.
- Extended the existing CI-wired format-rendering verifier and handoff-consistency checks; no new CI command was added. A fresh GitHub Actions run is required to confirm the new selector and all 114 connected tests. The supplied run did **not** pass the connected suite; its exact result is 113/114.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.54 — repair stale format-rendering source verifier (2026-12-18)

- Inspected the exact `logs_135984096805.zip`. The CI run did **not** reach Gradle compilation, APK/DEX verification, or connected Android tests. It stopped in the static general architecture/feature source-contract step: `verify_study_format_rendering.py` reported **47/48**. Its only failure was a stale literal check for the child text `Check labels`; Batch 42.53 had correctly changed the Compose interaction to target the stable clickable Button tag `image-occlusion-check-labels`. The runtime test was not executed in this run, and the missing connected-test artifact is expected because the emulator step was never reached.
- Updated only the existing CI-wired `tools/verify_study_format_rendering.py` acceptance contract to look for the stable `image-occlusion-check-labels` test tag instead of the obsolete `Check labels` text-click token. The runtime test's explicit Practice-mode selection, `All` queue fixture, tagged Button click, strict 1-of-2 grading result, per-region labels, and input-retention assertions are unchanged. Added a handoff-consistency guard for the corrected verifier contract; no new CI command was added. No production Kotlin, grading, FSRS/scheduling, Room/backup schema, app version/code, signing identity, offline-first behavior, or original plan changed.
- Focused local checks passed: format-rendering source **48/48**, Image Occlusion feedback **21/21**, Image Occlusion source **31/31**. These are source/static checks only.
- The supplied CI run did not reach Gradle compilation, lint/JVM/Room/Compose tests, APK assembly, instrumentation DEX verification or connected Android tests. The absence of connected-test XML is expected because the workflow stopped earlier; no runtime pass/failure count is inferred.
- Protected app/schema/backup/FSRS/scheduling/signing/offline-first/original-plan invariants remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Development log — V3.2 Batch 42.53 (2026-12-18)

## V3.2 Batch 42.53 — Image Occlusion Practice-mode and submit-target regression repair (2026-12-18)

Inspected `logs_133432344044.zip`: Android-test Kotlin compilation, lint, JVM unit-test task, target/instrumentation APK assembly and instrumentation DEX verification succeeded; 114 Android 15 connected tests ran with 113 passed and one Image Occlusion Practice feedback test failed. Its semantics snapshot retained the `Check labels` action after the test clicked the child text node. Re-inspection found the shared test helper left the screen in Due mode despite the Practice test name, and its queue fixture did not supply a question for the `All` query used by Practice. Corrected the fixture to support `DueNew` and `All`, selected Practice via the real overflow menu and waited for its mode indicator, and targeted the stable tagged submit Button. Existing strict count, per-region feedback and retained-input assertions remain. No production behavior, schema, scheduler, signing or plan change. Local static verification only; Android CI must run on the exact ZIP.

# Development log — V3.2 Batch 42.52 (2026-12-14)

## V3.2 Batch 42.51 — Image Occlusion submit-state diagnostics (2026-12-14)

Inspected the supplied Batch 42.50 build log: instrumentation APK DEX verification passed and all 114 connected tests ran, with 113 passed and one Image Occlusion feedback test failing. The log ZIP did not contain the separate connected-test XML. The failure's semantics snapshot still showed the Check labels action after submission. Re-inspected the production callback (`checked = true`) and avoided an unsupported production-state change. Added stable semantic tags for the submit action and feedback count; the Compose test now waits for feedback, asserts the submit action disappears, and captures Text, EditableText, ContentDescription and StateDescription recursively. Extended the existing CI-wired feedback verifier and handoff consistency guard without adding a workflow command. This is diagnostic/acceptance hardening, not a claimed production fix. Static checks passed: Image Occlusion feedback 16/16, geometry 11/11, Image Occlusion source 31/31, format rendering 48/48, response parity 19/19, CI inventory 4/4 (201 commands), CI architecture 9/9, handoff consistency 153/153, V2 source integrity, Python compileall, workflow YAML and Bash syntax. Android build and emulator acceptance remain for GitHub Actions. Protected app/schema/scheduler/signing/offline/original-plan invariants remain unchanged; device acceptance stays V3.10.

## V3.2 Batch 42.52 — Image Occlusion unmerged-tag wait and failure evidence (2026-12-14)

- Inspected `logs_133376432269.zip`: Android 15 executed **114 connected tests, 113 passed and 1 failed**. The only failure is `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, with `ComposeTimeoutException` at the five-second `waitUntil`. The ZIP contains workflow logs but no connected-test XML, so the exact runtime semantics tree remains unavailable.
- Re-inspected Batch 42.51 source. The wait queried `image-occlusion-feedback-count` in Compose's default merged semantics tree, while the diagnostic traversal used the unmerged tree. A merged ancestor can hide a descendant test tag; the wait may therefore be false even if feedback is present. This is a test-observability hypothesis, not proof that the production transition works.
- Updated the wait to query the feedback tag with `useUnmergedTree = true`. The test logs immediately after submission and captures Text, EditableText, ContentDescription and StateDescription in the assertion if the wait still fails. Strict count, per-region feedback, retained input and submit-action disappearance assertions remain. No production grading/state logic changed.
- Extended the existing CI-wired Image Occlusion feedback verifier and handoff consistency guard; no new CI command was added. Android compilation, lint/JUnit, APK DEX inspection and emulator tests must run in GitHub Actions on this exact ZIP.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Development log — V3.2 Batch 42.51 (2026-12-14)

## V3.2 Batch 42.50 — repair Compose semantics diagnostic compilation (2026-12-14)

- Inspected the supplied Batch 42.49 GitHub Actions log. The instrumentation APK DEX gate was not the blocker; Android-test Kotlin compilation failed in `StudyQuestionFormatRenderingTest.kt` because `isDisplayed()` returns a Boolean rather than the `SemanticsMatcher` required by `onAllNodes`, and the attempted `getOrNull` access did not match the Compose semantics API. Connected tests therefore did not run in this supplied build.
- Replaced the invalid matcher-based collection with a recursive walk of the unmerged root `SemanticsNode` tree. Each node's `SemanticsProperties.Text` is read safely, and the collected text remains attached to the strict feedback assertion message. The existing `IMAGE_OCCLUSION_AFTER_SUBMIT` Logcat dump, editable-field checks, enabled-button assertion, expected 1-of-2 count and per-region assertions remain intact. No production grading/state logic changed.
- Updated the existing CI-wired Image Occlusion feedback verifier and current-handoff consistency guard to require the valid recursive diagnostic rather than the invalid `isDisplayed()` matcher.
- Focused checks passed: Image Occlusion source **31/31**, geometry **11/11**, feedback **14/14**, format rendering **48/48**, response-grading parity **19/19**, handoff consistency **153/153**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, and V2 source-integrity verifier (all reported checks passed). Python `compileall tools`, Android workflow YAML parsing and Bash syntax checks for `update.sh` and the bootstrap script passed. These are source/static checks only.
- Environment: OpenJDK 21.0.12.1 is present; Gradle, the repository wrapper, Android SDK and ADB are absent. The required toolchain bootstrap was attempted through `bash scripts/bootstrap_android_tools.sh` but timed out while Debian Trixie APT repositories repeatedly returned `Ign`; no SDK/build tools were installed. Kotlin/Gradle compilation, Android lint/JUnit, APK assembly, DEX inspection and emulator tests remain unrun.
- Next: run GitHub Actions on this exact cumulative ZIP. Confirm Android-test Kotlin compilation, instrumentation APK DEX gate and all 114 connected tests. If the Image Occlusion feedback assertion still fails, use the recursively collected semantics in the failure message before considering any production change.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and `StudyForge_Plan.txt` checksum remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Development log — V3.2 Batch 42.49 (2026-12-13)

## V3.2 Batch 42.49 — include rendered semantics in connected-test failure output (2026-12-13)

- Inspected the complete Batch 42.48 GitHub Actions log ZIP. The instrumentation APK DEX gate passed and the emulator executed all 114 tests; 113 passed and the sole failure remained `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` at the strict `1 of 2 diagram labels correct` assertion. The log does not include the separate uploaded connected-test report or the `IMAGE_OCCLUSION_AFTER_SUBMIT` Logcat dump, so the actual rendered feedback is still unknown.
- Kept the field-retention assertions, enabled-button check, post-submit Logcat dump and strict expected count/per-region assertions. Added a displayed, unmerged Compose text-semantics snapshot to the failing assertion message so the next ordinary Actions log contains the rendered text even if the separate report artifact is unavailable. This is diagnostic-only; no production grading/state logic was changed.
- Extended the existing CI-wired Image Occlusion feedback verifier and current-handoff consistency verifier to guard the failure-message diagnostic and preserve strict acceptance assertions.
- Local static checks passed: Image Occlusion source 31/31, geometry 11/11, feedback 14/14, question-format routing 15/15, format-rendering 48/48, response-grading parity 19/19, handoff consistency 153/153, CI inventory 4/4 (201 commands), CI architecture 9/9, V2 source integrity 153/153, Python compileall, workflow YAML parsing and Bash syntax. Kotlin/Gradle compilation, Android lint/JUnit, APK assembly, DEX inspection and emulator execution are not available in this environment. GitHub Actions must confirm compilation and all 114 connected tests. If the count still fails, the failure message should reveal whether the app displayed a different count, the all-correct message, or no feedback text.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan checksum remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Development log — V3.2 Batch 42.48 (2026-12-13)

## V3.2 Batch 42.48 — Compose editable-text assertion correction (2026-12-13)

- The Batch 42.47 CI report confirms the instrumentation APK DEX gate passed and 114 Android 15 connected tests ran; 113 passed and one failed.
- The failure was the first diagnostic field assertion. Compose semantics showed `EditableText = 'Wrong label'` and `InputText = 'Wrong label'`, but the merged node also included the instructional label. The exact `assertTextEquals` matcher compared combined text plus editable text against only the input value and failed despite retained state.
- Changed the two editable-field checks to substring-aware `assertTextContains` assertions. Kept the Check labels enabled assertion, post-submit semantics dump and original strict feedback assertions. Extended the existing Image Occlusion feedback verifier to guard this matcher contract.
- No production code or grading/state behavior changed. Local Android compilation/emulator execution is not claimed; GitHub Actions must validate the batch and, if feedback still fails, provide the post-submit semantics tree.

## V3.2 Batch 42.47 — Image Occlusion feedback diagnostics (2026-12-13)

- The supplied Batch 42.46 connected-test report shows the instrumentation APK `Intrinsics` gate passed and **113/114** Android 15 connected tests passed. The sole failure remains `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, which cannot find the expected `1 of 2 diagram labels correct` feedback text.
- Do not infer a grading defect from the assertion alone: the report does not reveal whether both field values survived, whether the Check labels action was enabled, or what feedback text was actually rendered.
- Added diagnostic assertions that each Image Occlusion text field retains its expected value after both edits, that **Check labels** is enabled before submission, and a Compose semantics-tree dump tagged `IMAGE_OCCLUSION_AFTER_SUBMIT` immediately after submission. The original expected 1-of-2 count, per-region feedback, and field-presence assertions remain unchanged. No production grading or state logic was changed.
- This is a test-diagnostic batch. Android compilation and emulator execution are not available locally; the next GitHub Actions run must compile the test and provide the semantics dump. Use that evidence to select a narrowly scoped follow-up rather than changing grading behavior speculatively.
- No schema/migration, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.46 — connected-test regression repairs

- Inspected the exact connected-test report ZIP. The instrumentation APK `Intrinsics` assertion passed and 114 emulator tests ran; 111 passed and three failed.
- The backup round-trip failure was a fixture mismatch: the test used uppercase `LATEX`, while the backup round-trip correctly returned canonical lowercase `latex`. Changed only the test fixture to canonical lowercase.
- The Ordering test's two moves left the sequence as `[First, Third, Second]`; added the missing `Third`-down interaction so the test actually submits `[First, Second, Third]`.
- Hardened Image Occlusion field edits to merge against the latest encoded `selectedAnswer` rather than a captured decoded response map; added `waitForIdle()` boundaries in the instrumentation test between text edits and submission.
- Focused source checks passed: backup round-trip 35/35, Image Occlusion feedback 10/10, Matching/Ordering 27/27. A combined verifier invocation exceeded the environment's 60-second limit and is not counted as complete. No Gradle/Kotlin compilation or emulator rerun is claimed.
- No schema/migration, app version/code, FSRS/scheduling, signing identity, offline-first behavior or original plan changed. Physical-device acceptance remains V3.10.

# Development log — V3.2 Batch 42.45 (2026-12-13)

## V3.2 Batch 42.45 — force Kotlin runtime into instrumentation DEX inputs

- The supplied Batch 42.44 run confirmed the class is present in the target APK but absent from the instrumentation APK. The resolved stdlib JAR contains `Intrinsics.class`, and the target DEX merge receives the transformed stdlib artifact; the instrumentation external DEX merge does not.
- Replaced the instrumentation Maven module dependency with a dedicated resolvable configuration exposed to `androidTestImplementation` as a file dependency. Updated the existing CI preflight to report the configuration artifact and runtime file collection. This is an evidence-based packaging-path experiment, not a confirmed fix.
- The instrumentation APK class assertion remains a hard pre-emulator gate. Local static checks passed: V2 source integrity, handoff consistency 145/145, CI inventory 4/4 (201 commands), CI architecture 9/9, Python compileall, workflow YAML, embedded Bash and DEX-inspector syntax. No Gradle/AGP/APK/emulator/device pass is claimed because Gradle, SDK and ADB are unavailable.
- No production Kotlin/test source, schema, app version/code, FSRS/scheduling, signing identity, offline-first behavior or original project plan changed. Physical-device acceptance remains V3.10.


## Batch 42.43 — trace external Android-test DEX merge inputs

- The supplied Batch 42.42 log exposed a tracing omission: `mergeExtDexDebugAndroidTest` was not included in the init-script task list. Its Gradle `--info` D8 merge line lists external transformed inputs but not the Kotlin stdlib transform. The previous trace therefore did not provide structured input records for the decisive external merge task.
- Added that task to the trace and added structured resolved-artifact output for the Kotlin stdlib on `debugAndroidTestRuntimeClasspath`, including selected variant attributes and the artifact file. This is diagnostic-only; no duplicate dependency, production source, test source or protected project behavior changed.
- Static verification only. No Gradle/Android SDK/ADB is available locally; CI must produce the new trace and the final DEX gate result before the root cause or runtime fix can be claimed.

# Development log — V3.2 Batch 42.43 (2026-12-13)

## V3.2 Batch 42.42 — AGP instrumentation DEX input tracing

- Batch 42.41's fresh uncached build confirmed the Kotlin stdlib JAR contains `Intrinsics.class` while the freshly assembled instrumentation APK still omits it. This proves the issue is beyond dependency resolution and is not explained by stale DEX cache outputs.
- Added exact dependency insight plus temporary Gradle task-input tracing for Android-test DEX builder, DEX merge and APK package tasks, and intermediate artifact inventory. No further dependency declaration or production code was changed.
- This is diagnostic-only. Static checks are not Android build/runtime acceptance; Gradle/SDK/ADB are unavailable locally. The CI DEX gate must pass before connected Room/Compose tests can run.
- Protected app 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, signing identity, offline-first behavior and original plan checksum remain unchanged. Physical-device acceptance remains V3.10.

# Development log — V3.2 Batch 42.44 (2026-12-13)

## V3.2 Batch 42.44 — target and instrumentation APK comparison

- Extended the existing clean pre-emulator diagnostic to build `assembleDebug` and `assembleDebugAndroidTest` together, trace target and test AGP DEX builder/merge/package tasks, and inspect both APKs for `Lkotlin/jvm/internal/Intrinsics;`. The structured `APK_COMPARISON` line will distinguish a class missing from both APKs from a test-APK-only packaging gap.
- Kept the instrumentation APK class-definition assertion unchanged. Target APK presence is diagnostic only; the emulator remains blocked unless the test APK itself defines the class. No new CI command, dependency declaration, production Kotlin, test source, schema, version, scheduling or signing change.
- Local static verification and ZIP integrity are recorded in `BUILD_STATUS.md`. No Gradle/Android SDK/ADB is available here, so APK assembly, DEX inspection and connected runtime tests are not claimed.


## Batch 42.41 — clean instrumentation APK rebuild diagnostics

- The Batch 42.40 DEX gate confirmed that resolving Kotlin stdlib 2.2.10 and assembling the test APK did not result in `Intrinsics` being defined in the instrumentation APK. Strengthened the existing preflight to verify the resolved JAR contents and force a clean, uncached, rerun-task instrumentation APK build; report DEX files and class counts. This is diagnostic isolation, not a claimed runtime fix.
- No production Kotlin, test sources, app/schema/FSRS/scheduling/signing/offline-first behavior or original plan changed. Android build/runtime remains unverified locally because Gradle/Android SDK/ADB are unavailable.

# Development log — V3.2 Batch 42.41 (2026-12-13)

## V3.2 Batch 42.40 — instrumentation runtime class packaging verification (2026-12-13)

- The CI gate independently verifies runtime classpath resolution and actual DEX class definition before emulator startup. Verification: V2 source-integrity guard passed; handoff consistency **144/144**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python `compileall tools`, workflow YAML parsing and embedded Bash syntax passed; original plan checksum preserved. No Android build, APK assembly, DEX inspection or connected runtime pass is claimed because Gradle/SDK/ADB are unavailable locally.

## V3.2 Batch 42.39 — instrumentation APK Kotlin runtime dependency repair (2026-12-13)

- Investigated the Android 15 connected-test runtime failure `ClassNotFoundException: kotlin.jvm.internal.Intrinsics` during `:app:connectedDebugAndroidTest`. The instrumentation test APK is separate from the application APK and lacked the Kotlin standard-library class at runtime.
- Added explicit `androidTestImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")`, matching the Kotlin Android and Compose plugin versions. Extended the existing CI-wired V2 source-integrity and handoff-consistency verifiers; no new workflow command was added.
- Focused verification: pending final rerun below. This environment has no Gradle executable/wrapper or Android SDK/ADB, so no Android build, instrumentation compilation or connected runtime test is claimed. GitHub Actions must verify class loading and the connected suite; inspect the exact XML before reporting test totals.
- No production Kotlin, Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` changed. Protected app 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.38 — complete backup verifier visibility audit (2026-12-13)

- Investigated the supplied CI traceback in `verify_backup_preset_collection_reconciliation.py`. The production `importBackup` entry point is `internal`, but the verifier still searched for the obsolete exact `private` declaration.
- Audited every Python verifier for stale backup entry-point assumptions. Found and repaired **15 import-side** verifiers and **3 export-side** verifiers (18 total), including the related export snapshot/full-scan guards whose function boundary logic also assumed `private`. All now recognize either `private` or `internal` declarations with whitespace-tolerant regular expressions.
- Extended the existing CI-wired handoff consistency verifier to protect all 18 corrected scripts and reject future private-only backup entry-point assumptions. No CI workflow command was added; the workflow command inventory remains unchanged.
- Focused checks are recorded in `BUILD_STATUS.md`. This is static verifier maintenance only: no production Kotlin, backup behavior, Room/backup schema, app version, FSRS/scheduling, signing identity, offline-first behavior or original plan changed.
- Android/JVM/Room/Compose/lint/APK and full GitHub Actions runtime acceptance are not claimed. A fresh workflow run on this exact archive and inspection of its connected-test XML remain required; physical-device acceptance remains V3.10.

## V3.2 Batch 42.37 — backup import verifier visibility matcher repair

- Reproduced the supplied CI failure in `verify_backup_cross_record_consistency.py`: it searched for `private suspend fun importBackup`, but the production function is `internal suspend fun importBackup` so the script raised `ValueError` before its checks.
- Inspected the full Batch 42.36 source and found the same stale private-only matcher still present in `verify_backup_optional_row_recovery.py`; the prior delivery had not actually fixed it. Updated both scripts to accept either private or internal visibility using a whitespace-tolerant regular expression and a clear missing-declaration diagnostic.
- Focused verification: optional-row recovery **66/66**; cross-record consistency **15/15**; backup round-trip acceptance **35/35**; CI inventory **4/4 (201 commands)**; CI architecture **9/9**; handoff consistency **139/139**; Python `compileall tools` passed. No CI command was added.
- No production Kotlin or backup behavior changed. The new static results repair the two observed verifier crashes but do not establish a full Android workflow pass; fresh GitHub Actions evidence is still required. Protected versions/schemas/FSRS/signing identity and original plan remain unchanged; phone acceptance stays deferred until V3.10.

## V3.2 Batch 42.35 — V3.5 Android integration evidence preflight

- Reviewed the complete Batch 42.34 handoff, the V3.5 workflow and the existing checkpoint guards. Added a practical evidence-capture document so the next full Android run is tied to the exact archive/commit and has inspectable, separate JVM and connected-test XML results.
- The checklist records the production backup-file round-trip test by exact method name; captures Room/migration, Compose, Study Log and Exam/history totals; requires debug/release artifact evidence and signing-certificate continuity; and distinguishes host 10k/50k SQLite timings from Android Room/device performance. Missing signing secrets or missing reports are explicitly not counted as passes.
- Extended the existing V3.5 readiness verifier from 15 to **22** checks and the current handoff consistency guard with Batch 42.35 and checklist integrity requirements. No new workflow command was added.
- Verification: V3.5 readiness **22/22**; V3.5 preflight alignment **9/9**; backup round-trip acceptance **35/35**; CI inventory **4/4 (201 commands)**; CI architecture **9/9**; handoff consistency and Python compileall rerun after metadata update. Original plan SHA-256 remains protected.
- Environment bootstrap was retried with the official Android tools URL but timed out at Debian Trixie APT `Ign` responses after 60 seconds. OpenJDK 21.0.12.1 exists; Gradle, wrapper, Android SDK and ADB do not. No Android/JVM/Room/Compose/lint/APK runtime gate is claimed.
- No production Kotlin, Room/backup schema, app version, FSRS/scheduling, package/signing identity, offline-first behavior or original blueprint changed. Phone acceptance remains deferred to V3.10.

# Development log — V3.2 Batch 42.37 (2026-12-13)

## V3.2 Batch 42.34 — real JSON backup-file round-trip instrumentation (2026-12-13)

- Continued from Batch 42.33 and read the full handoff plus the required project, delivery, roadmap, implementation, build, development, testing and tooling documents. Replaced the previously documented gap with a real Android instrumentation scenario that invokes the production `exportBackup` and `importBackup` functions through a test-only content provider.
- Added `realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase` to `StudyDatabaseRuntimeTest`. It seeds a Multipart question, structured LaTeX content block, part grading/tolerances, collection and link, complete saved-version snapshot, review log, Exam attempt with a valid item/part snapshot, and saved Study-session preset. It exports schema-15 JSON to a real provider-backed file, reopens the file, closes and deletes the source Room database, imports into a clean Room database, then compares all seeded record families exactly.
- Changed only the Kotlin visibility of the existing top-level backup entry points from `private` to `internal` so instrumentation can invoke the exact production functions without reflection. Added a provider isolated to `src/androidTest` and its test manifest. No new CI command was added; extended the already CI-wired `verify_v32_backup_round_trip_acceptance.py` from **29/29** to **35/35** to guard the real-file test, production entry-point calls, clean-database import, and record comparisons.
- Static/source checks passed: backup round-trip acceptance **35/35**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency is recorded below after final verification; Python `compileall` passed. ZIP integrity and protected blueprint checksum are verified before delivery.
- **Runtime limitation:** the new Android instrumentation test is authored but has not been compiled or executed in this environment. Re-attempted the documented toolchain bootstrap with the official Android command-line-tools URL; Debian Trixie APT repositories returned `Ign` and the 45-second timeout expired before installation. No Android Gradle build, JVM suite, Room/Compose connected test, lint or APK build is claimed. GitHub Actions at V3.5 must execute the new test. The test source uses the actual production export/import functions; static verification does not prove it compiles or passes on Android.
- No Room schema/migrations, JSON backup schema/serialization, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.33 — backup serialization parity and restore-preflight audit (2026-12-13)

- Continued from Batch 42.32 and read the complete current handoff before making changes. Audited the production JSON backup writer and importer field-by-field for structured content blocks/media, Multipart grading/tolerances, Exam scores and item snapshots, question-version identity/snapshots, and saved Study-session filters.
- Extended the existing CI-wired `verify_v32_backup_round_trip_acceptance.py` from **21/21** to **29/29**. New checks require export/import field parity for those five record families, verify incomplete advanced-payload snapshots cannot trigger destructive dependent-row replacement, and verify advanced-payload and Exam-history semantic checks occur before the Room restore transaction. No new CI workflow command was added.
- Focused checks passed: backup round-trip/source parity **29/29**; backup question-payload semantics **17/17**; Exam history parity **33/33**; Exam evaluator parity **10/10**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency **128/128**; Python `compileall` passed.
- **Scope limitation:** this batch adds static export/import source-parity guards only. It does not claim an actual JSON file export → clear database → import → compare runtime round-trip. Existing Room fixtures test persistence/reopen and Exam JSON snapshots, but a real end-to-end backup-file round-trip still needs dedicated Android instrumentation coverage and execution at the V3.5 checkpoint.
- No production Kotlin, Room SQL/schema/migrations, backup schema/serialization, app version, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.


## V3.2 Batch 42.32 — editor update, version recovery and Exam-history Room acceptance (2026-12-13)

- Audited the editor save transaction, saved-version snapshot/restore rules, Exam-attempt persistence and backup export/import. Existing source guards already cover backup schema, transactional snapshot, advanced payload validation, Exam snapshot validation and restore transaction boundaries; no additional production change was justified.
- Added `editorUpdatePersistsNewPayloadAndPreviousVersionAcrossRoomReopen` to `StudyDatabaseRuntimeTest`. It seeds an existing Multipart question with content blocks, parts and collection membership; mirrors the editor's atomic update path; records the previous version snapshot; saves a new payload and collection link; persists an Exam-attempt item snapshot; closes/reopens Room; and checks current content, previous-version restoration, collection membership and saved Exam history.
- Extended the existing CI-wired `verify_v32_backup_round_trip_acceptance.py` from **16/16** to **21/21** to require the editor update/reopen regression and its key transaction/version/history assertions. No new CI workflow command was added.
- Focused static checks: backup round-trip acceptance **21/21**; backup payload semantics **17/17**; Exam history parity **33/33**; Exam evaluator parity **10/10**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency **126/126**; Python `compileall` passed.
- The new Room test is instrumentation-test source only and has not run locally. This environment has OpenJDK 21 but no Gradle executable/wrapper, Android SDK or ADB; no Android compilation, JUnit, Room/Compose instrumentation, lint or APK build is claimed. GitHub Actions at V3.5 remains the next Android integration checkpoint.
- No production Kotlin, Room SQL/schema/migrations, backup schema/serialization, app version, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.


- Reviewed the existing V3 lifecycle coverage and found that the Room reopen test covered generic rich-content blocks, while Multipart parts and advanced-format content/version records did not have one combined persistence assertion across a database close/reopen boundary.
- Added `advancedQuestionPayloadsAndVersionSnapshotsPersistAcrossRoomReopen` to `StudyDatabaseRuntimeTest`. It writes Numerical, Derivation, Multipart and Image Occlusion question rows; structured template/derivation/occlusion content blocks; ordered Multipart parts; and a version snapshot for each question, then closes and reopens Room and compares the persisted records exactly.
- Extended the already CI-wired `verify_v32_backup_round_trip_acceptance.py` to require this runtime regression. No CI workflow command was added.
- Static verifier: **16/16**. Android Room instrumentation was not run locally; this test is source-only evidence until the V3.5 GitHub Actions connected-test run executes it. No editor screen interaction, full JSON backup export/import UI, or full Exam submission workflow was newly certified by this batch.
- No production Kotlin, Room SQL/schema/migrations, JSON backup schema/serialization, app version, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.


## V3.2 Batch 42.30 — Multipart, Numerical and Image Occlusion interaction acceptance (2026-12-13)

- Extended the Compose acceptance suite where a source review found genuine interaction gaps: Multipart now reveals all part answers and explanations; Image Occlusion now submits region labels and checks per-region feedback; Numerical Practice now checks incorrect-answer feedback and the generated expected answer after regeneration.
- Added Exam-history parity coverage for saved Image Occlusion labels and Multipart part-level outcomes. Existing Numerical Exam history snapshot rendering and validation remain covered by the established history suites.
- Extended the existing CI-wired `verify_study_format_rendering.py`; no workflow command was added. Focused static checks are recorded in `BUILD_STATUS.md`.
- These are instrumentation-test source additions, not executed Android evidence. Gradle/JUnit/Room/Compose/lint/APK gates remain pending GitHub Actions. No production behavior, protected schema/version/FSRS/scheduling/signing/offline-first invariant changed. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.29 — True/False, Cloze and Flashcard interaction acceptance (2026-12-13)

- Extended the existing question-format Compose acceptance suite with learner-driven interaction tests: True/False submits an incorrect choice and checks feedback plus the correct answer; Cloze reveals its masked deletion; Flashcard reveals its answer.
- Extended the existing CI-wired `verify_study_format_rendering.py`; no new workflow command was added. The renderer verifier passed **44/44**.
- These are instrumentation-test source additions; Android execution is pending. No production behavior or protected schema/version/FSRS/scheduling/signing/offline-first invariant changed. Physical-device acceptance remains deferred until V3.10.


## V3.2 Batch 42.28 — Matching and Ordering learner interaction acceptance (2026-12-13)

- Added Compose instrumentation scenarios that drive Matching and Ordering controls rather than only asserting that they render. Matching selects a deliberately incorrect complete mapping, submits it, and checks incorrect feedback. Ordering starts from the reversed default display, moves the first item upward twice, submits, and checks correct-order feedback.
- Extended the existing CI-wired `verify_study_format_rendering.py`; no new workflow command was added. Renderer verifier: **41/41**; CI inventory: **4/4 (201 unique commands)**; CI architecture: **9/9**; handoff consistency: **125/125**; Python compile check passed.
- These Compose tests are source additions and have **not** been executed on Android. Gradle compilation, JVM tests, Room/Compose instrumentation, lint and APK gates remain pending exact GitHub Actions evidence. No production behavior, Room/backup schema, app version, FSRS/scheduling, package/signing identity or offline-first behavior changed. Physical-device acceptance remains deferred until V3.10.


## V3.2 Batch 42.27 — MCQ and Multi-select learner interaction acceptance

Added two Compose instrumentation scenarios to move MCQ and Multi-select beyond render-only smoke coverage. MCQ now exercises selecting an incorrect option, submitting, checking error feedback and revealing the correct answer. Multi-select exercises choosing both correct options, submitting the set and checking success feedback and the canonical answer summary. Extended the existing CI-wired renderer verifier without increasing the workflow command count. Static results: renderer 39/39, format routing 15/15, format lifecycle 30/30, CI inventory 4/4 (201 commands), CI architecture 9/9, handoff 125/125, Python compileall passed. Android instrumentation/build/runtime execution remains pending. No production behavior or protected invariants changed.

## V3.2 Batch 42.26 — Derivation interaction acceptance

Added a Compose instrumentation acceptance scenario for the learner-facing Derivation flow. It drives hint reveal/hide, correct and incorrect answer feedback, step navigation, expected-equation reveal, and completion across two steps. The prior rendering test only checked the entry point, leaving interactive behavior unexercised at Compose level. Extended the existing CI-wired Derivation practice source verifier to guard the new scenario. Static checks: 22/22 practice, 15/15 editor, 12/12 integrity, 10/10 payload integrity, 15/15 format routing, 30/30 format lifecycle canonicalization; Python compileall passed. Android/Compose execution remains pending; no production code or protected invariants changed.


## V3.2 Batch 42.25 — source-to-test acceptance audit (2026-12-13)

- Added `docs/V3_SOURCE_TEST_ACCEPTANCE_AUDIT.md` documenting verified source/test path presence for Numerical Practice, Derivation, question-format rendering, Exam history, Study sessions, Study Log paging, and Room runtime/migrations. The audit explicitly distinguishes source presence from executed test evidence.
- Documentation-only batch. No production Kotlin, Room schema/migrations, backup schema, app version, FSRS/scheduling, package/signing identity, offline-first behavior, or protected original plan changed.
- GitHub XML inspection remains pending; no new Android/JVM/Room/Compose/lint/APK run is claimed.

## V3.2 Batch 42.24 — V3 completion acceptance inventory (2026-12-13)

- Added `docs/V3_COMPLETION_ACCEPTANCE_MATRIX.md` to map V3 workstreams to implementation/test locations and explicit evidence requirements. The matrix covers question-format lifecycles, Numerical Practice, Derivation, Study queue/scheduling, session restoration, Exam/history, backup/restore, Room migrations, Study Log, performance, accessibility and the V3.5/V3.9/V3.10 gates.
- This is documentation and acceptance planning only; no production behavior, schema, migration, backup contract, scheduling, app identity or signing material changed. Local checks: handoff consistency **125/125**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, Study Log source verifiers **32/32**, and Python `compileall tools` passed. These checks are static/source evidence, not Android runtime execution.
- The supplied screenshot shows a successful GitHub Actions build job and a successful Room runtime-test step. It does not expose connected-test XML totals. The exact run commit and XML artifact remain pending inspection; preserve the last detailed 100-test / 96-passed / 4-failed report as the last inspectable test baseline.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

# Development log — V3.2 Batch 42.23 (2026-12-12)

## V3.2 Batch 42.23 — connected-test follow-up: filter counts, dialog actions and investigation highlight (2026-12-12)

- Inspected the latest Android 15 connected-test report: **100 tests, 96 passed, 4 failed**. The failures are limited to one investigation-navigation Compose test, one unread/resolution/search composition test, and two resolved-cleanup dialog tests.
- Corrected the unread-filter regression fixture to use `Open (2)`, matching the UI's documented global resolution-chip count (two open records overall) while unread-only filtering still narrows the visible rows to one. No filter semantics or record state were changed.
- Removed invalid `performScrollTo()` calls from the Cancel and Delete buttons inside `AlertDialog`; dialog actions are not children of the screen's vertical scroll container. Their cancellation/no-callback and confirmation/exactly-once callback assertions remain.
- Made the selected investigation highlight tag a stable wrapper separate from the Card's own stable question tag, and set the latest occurrence ID immediately when opening the investigation. The chronological selection, navigation bounds, and read/resolution immutability assertions remain.
- Updated the three focused source guards to encode these actual UI/test contracts. **This package has not been run on Android instrumentation locally.** The 4 failures are addressed in source, not declared resolved; a fresh GitHub Actions connected-test run must verify the result.
- No Room SQL, migrations, backup/restore, database schema, FSRS/scheduling, app version, package or signing identity changed. Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

# Development log — V3.2 Batch 42.22 (2026-12-12)

- Reopened the 100-test Android 15 connected-test XML (76 passed / 24 failed) against the cumulative Batch 42.21 source. Confirmed the Study Log production and instrumentation-test files in uploaded Batch 42.20 are identical to Batch 42.21; Batch 42.21 only changed a static verifier.
- Corrected the legacy list-backed Study Log's narrow-screen interaction layout: header actions and filter/action groups now wrap with `FlowRow` rather than overflowing horizontally. The production database-backed paged screen, paging behavior, database operations and scheduling are unchanged.
- Reconciled stale Compose assertions with existing UI contracts: use stable card test tags where visible question IDs are intentionally truncated; match the 12-character retry accessibility label; use the actual active sort label and assert sort order through accessibility traversal indices rather than clipped viewport coordinates; preserve unread state on retry; use current-relative trend fixtures; wait for asynchronous investigation highlighting; and scroll the saved Exam-history attempt into view before clicking it.
- Updated CI source guards for responsive wrapping and tag-based test assertions. All **32 Study Log source verifiers** passed locally. CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, handoff consistency **119/119**, and Python `compileall tools` passed. ZIP integrity and the protected plan checksum are verified in the final package.
- **Runtime status:** the supplied emulator report is a baseline, not a post-fix result. Android Gradle/JVM/Room/Compose connected tests, lint and APK assembly were not run in this container. Do not claim the 24 connected-test failures are resolved until a fresh GitHub Actions emulator run reports them.
- Scope is limited to the legacy list-backed Study Log UI, its Compose test assertions/fixtures, and associated static verifiers. No Room SQL, migrations, backup/restore, database schema, FSRS/scheduling, app version, package or signing identity changed. Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.


## V3.2 Batch 42.21 — expandable-details source-verifier false negative (2026-12-12)

- Reproduced the CI failure: `studyLogCanExpandAndCollapseFullFailureDetails` uses `performScrollTo().performClick()` for both details actions, while the source verifier required exact `.performClick()` strings.
- Updated the verifier to scope checks to the named Compose test body and accept optional same-line Compose modifiers. Both click actions and collapsed/expanded/collapsed prompt assertions remain required; no test or production behavior was weakened.
- Focused checks: expandable details **10/10**; visible details **11/11**; unread filter **9/9**; search **12/12**; filters **13/13**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python compileall passed. Android runtime/build tasks were not run locally.

## V3.2 Batch 42.20 — unread-filter source-verifier false negative (2026-12-12)

- Reproduced the new CI failure from the supplied output: the `studyLogUnreadFilterComposesWithResolutionFilterAndSearch` Compose test already performs `performScrollTo().performClick()` on `Open (1)`, but `verify_v32_study_log_unread_filter.py` required the brittle literal substring `"Open (1)").performClick()` and rejected the valid scroll modifier.
- Updated the unread-filter verifier to extract the named Compose test body and verify its actual filter/search contract. Its click matcher accepts optional same-line Compose modifier chains; it still requires the Open filter interaction, `resolved-unread` search input, no-match assertion, and unread/read visibility coverage. No runtime assertion was removed or weakened.
- Focused local result: unread-filter source guard **9/9**. CI command inventory and architecture, related Study Log guards, handoff consistency and Python compilation are rerun for this batch and recorded in `BUILD_STATUS.md`.
- No production Kotlin, Room SQL, migration, backup/restore, schema, FSRS/scheduling, app version, package or signing behavior changed. This is a static verifier false negative; it is not evidence of a Room/backup regression. Android Gradle/JVM/Room/Compose/lint/APK runtime tasks were not run locally.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

# Development log — V3.2 Batch 42.20 (2026-12-12)

- Separated the CI source-contract checks into distinct inventory, migration, backup/restore, Study Log, and general architecture/feature stages. All are labelled static; JVM and Room/Compose connected runtime stages remain separate.
- Corrected the Study Log search verifier's false negative for a valid `performScrollTo().performClick()` chain by checking test-method semantics rather than exact modifier syntax.
- Added `docs/reference/CI_VERIFICATION_ARCHITECTURE.md` with verification-layer responsibilities and failure triage. No production code, migration, backup schema, FSRS/scheduling or signing behavior changed.
- Local verification: Study Log search **12/12**; CI inventory **4/4 (201 Python commands)**; CI architecture **9/9**; Python `compileall tools` passed. Handoff consistency is validated after final metadata update. Android Gradle/JVM/Room/Compose/lint/APK runtime tasks were not run locally.

# Development log — V3.2 Batch 42.18 (2026-12-12)

- Reopened the latest Android connected-test XML and per-test Logcat. The supplied run contains 100 tests with 29 failures: one Room assertion, 27 Study Log Compose tests and one Exam-history rendering test. The earlier 31-failure count belongs to the prior report and is not reused as the current baseline.
- Corrected the Room fixture's final unread/resolved count. The original `paged-log-01` record is created resolved but unread; the global bulk-resolution operation intentionally does not alter read state. After resolving the three open matching TIMEOUT records, the correct resolved+unread count is therefore one, not zero. The operation's affected-row assertion (3), zero-open-match assertion, and read-state preservation remain explicit.
- Added `performScrollTo()` before legacy list-backed Study Log UI test interactions. The compatibility screen is a single vertically scrollable non-lazy column; controls and entries below the viewport must be brought into view before touch-driven Compose interactions. This retains the original callback, clipboard, filtering, ordering, investigation and record-state assertions rather than weakening or deleting them. Production navigation remains on the repository-backed paged screen.
- Stabilized the Exam-history test's viewport handling: it now waits for the saved-attempt payload callback, then scrolls the saved Ordering response into view before asserting the rendered sequence. The prior wait searched for off-screen text without first requesting it into view.
- Made saved Matching/Ordering history details independent of the optional `optionsJson` choices array. These formats carry their response and expected values in their encoded snapshots; legacy history rows without choices still render matching pairs or the user's/expected Ordering sequences. The Compose fixture now deliberately omits optional choices for Matching and Ordering to cover this fallback.
- Updated the CI-wired Study Log regression verifier. Local focused checks: runtime regression contracts **20/20**; investigation navigation **15/15**; production paged UI **23/23**; Study Log filters **13/13**; time range **13/13**; CI inventory **4/4 (200 unique commands)**; Python `compileall tools` passed.
- **Runtime status:** Android Gradle/JVM/Room/Compose/lint/APK and connected emulator tests were not run in this container. These static checks do not establish that any of the 29 connected-test failures are fixed. A fresh GitHub Actions connected-test run is required; retain all remaining failures as open until its XML is inspected.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

# Development log — V3.2 Batch 42.18 (2026-12-12)

- Reopened the complete Batch 42.16 cumulative source and the supplied 100-test Android emulator report. Confirmed 31 failures: two Room/database tests, one production paged-screen test, 27 other Study Log UI tests plus the separately reported Exam-history rendering test (28 question-format/history UI failures total).
- Corrected the unfiltered All-mode connected-test expectation to match the documented DAO order `updatedAt DESC, id ASC` for equal due dates; no queue SQL or scheduling behavior changed.
- Investigated the Study Log bulk-resolution count. The repository previously passed an `UPDATE` statement through a Room `@RawQuery` row-count adapter, which returned zero in the connected test. Mutations now compile the same bound SQL as a SQLite statement, bind all query arguments, and call `executeUpdateDelete()` inside a Room transaction. The global bulk-action contract includes a newer matching insert, so the regression now expects all three matching open TIMEOUT rows to be resolved and confirms no open rows remain; it is not page-limited.
- Repaired the list-backed legacy Study Log overload used by the older Compose interaction suite: it now renders its supplied rows in one scrollable non-lazy column, with stable per-entry details tags and investigation highlighting. This overload is retained only for compatibility/tests; app navigation continues to use the database-backed, keyset-paged, virtualized production screen.
- Moved the production paged screen's current-page count and Load more action alongside the screen heading so the initial status and append action are reachable before the long filter controls. The production log rows remain lazy, database-paged and bounded to 50 per request.
- Added `verify_v32_study_log_runtime_regressions.py` to Android CI and updated the investigation-navigation verifier for the legacy compatibility layout. Updated Room regression expectations to reflect the documented global bulk-action scope. Added bounded Compose waits after category selection in the two failing filter combinations, and made the Exam-history regression wait for both the saved-payload callback and rendered Ordering response before asserting the remaining saved answer details. The cleanup-dialog title assertions now use substring matching as well, covering AlertDialog title/body semantics merging.
- **Not yet resolved or verified:** the date/category filter assertions and Exam-history saved Matching/Ordering rendering failure require a fresh emulator run and targeted follow-up if they persist. The full 31-failure suite has not been rerun after these changes. The batch is not declared green.
- Local verification is limited to the focused static/source checks listed in `BUILD_STATUS.md` and Python compilation. Android Gradle, JVM JUnit, connected Room/Compose tests, lint, APK assembly and device acceptance were not run in this container.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.


## V3.2 Batch 42.16 — Study Log confirmation semantics test stabilization (2026-12-12)

- Investigated the Android emulator failure in `studyLogClearResolvedConfirmationInvokesCleanupOnceAndRetainsUnresolvedEntry`. The production `StudyLogScreen` computes the resolved count from the supplied log rows and renders the expected dynamic confirmation sentence; the test fixture supplies two resolved entries and one unresolved entry. The failure was at the Compose semantics lookup for the exact full sentence, not a reported cleanup callback or data-retention assertion.
- Stabilized the UI assertion by first asserting the confirmation dialog title, then waiting up to five seconds for both the dialog title and expected full confirmation sentence to appear in the semantics tree, and matching that complete sentence as a substring. This accommodates Compose `AlertDialog` semantics that may merge adjacent title/body text into a single node without weakening the expected count or wording. The test still presses “Delete resolved”, checks that the unresolved question remains visible, and verifies cleanup is invoked exactly once.
- No production Kotlin, SQL, database behavior, schema, backup format, app version, FSRS/scheduling behavior, package/signing identity, or offline-first behavior changed. This is a connected-test assertion stabilization, not proof that the emulator test now passes; GitHub Actions must rerun it.
- Local source checks for this batch: focused source guards and Python compilation are recorded in `BUILD_STATUS.md`. Android Gradle, JVM JUnit, connected Room/Compose tests, lint, APK assembly and device acceptance were not run in this container.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

## V3.2 Batch 42.15 — Numerical template Room verifier alignment (2026-12-12)

- Investigated the GitHub Actions migration/backup regression failure in `verify_v32_numerical_template_block_identity.py` (9/11). Both failing checks expected the older `lower(trim(...))` SQL fragments, but the Room catalogue and hydration queries already use the newer ASCII-whitespace-aware `trim(lower(...), char(9) || ... || ' ')` predicate introduced in Batch 42.11. The runtime Room test already inserts a mixed-case kind padded with a tab/newline and exercises both catalogue and hydration paths.
- Updated only the two stale source-verifier expectations to match the exact qualified catalogue predicate (`b.kind`) and hydration predicate (`kind`). The verifier still requires both query paths and the padded legacy-kind runtime fixture; no production SQL, Kotlin, test assertion, database behavior, schema, or scheduling behavior changed.
- Local source checks: Numerical template block identity **11/11**; Numerical Practice catalogue **15/15**; Numerical Practice projection **12/12**; question-format routing **15/15**; preflight alignment **9/9**; saved-session rollback **11/11**; CI inventory **4/4 (199 commands)**; handoff consistency **93/93**; Python `compileall` passed. These are static/source checks only, not Android build or runtime test results. Android Gradle, JVM JUnit, and connected Room/Compose tests were not run in this environment. Previously reported Study Log and Exam-history connected-test issues remain open pending a new connected-test report.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

## V3.2 Batch 42.14 — Numerical Practice catalogue verifier alignment (2026-12-12)

- Investigated the CI Numerical Practice source-verifier failure (14/15). The DAO query already applies ASCII-whitespace and case normalization to both `questions.type` and `question_content_blocks.kind`, as introduced in Batch 42.11. The older `verify_v31_numerical_practice.py` still expected the pre-normalization `lower(q.type)` and `lower(trim(b.kind))` expressions.
- Updated only that stale verifier to assert the actual normalized DAO expressions while retaining the bounded `LIMIT :limit` requirement. No production SQL, Kotlin, test expectation, database behavior, or scheduling behavior changed.
- Local focused checks and handoff consistency are recorded for this batch. Android Gradle, JVM JUnit, and connected Room/Compose tests have not been rerun for this verifier-only correction. Previously reported Study Log and Exam-history connected-test issues remain open pending a new connected-test report.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

## V3.2 Batch 42.13 — Saved-session collection rollback verifier alignment (2026-12-12)

- Investigated the GitHub Actions migration/backup regression failure: `verify_v32_saved_session_collection_delete_rollback.py` reported 10/11, with only “collection remains present after rollback” failing. The Room instrumentation test already stores the inserted collection in `val collection = CollectionEntity(...)` and correctly asserts `listOf(collection)` after closing and reopening Room.
- The verifier was stale: it expected the collection constructor to be repeated inline inside `listOf(...)`, even though the test intentionally compares against the exact inserted entity. Updated the verifier to require the `collection` fixture declaration, `listOf(collection)`, and `reopenedDao.getAllCollections()`. No production code, Room transaction, test assertion, schema, or runtime behavior changed.
- This is a CI source-verifier correction only. Focused verifier and handoff checks are recorded below; Android Gradle, JVM JUnit and connected Room/Compose tests have not been run for this batch. The previously open connected Study Log and Exam-history issues remain unresolved pending a fresh connected-test report.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

## V3.2 Batch 42.12 — Numerical template preflight guard alignment (2026-12-12)

- Investigated the CI migration/backup regression step failure: `verify_v35_preflight_guard_alignment.py` was the only failing verifier (8/9). The Numerical template SQL itself and its dedicated question-format routing verifier already used the Batch 42.11 ASCII-whitespace normalization for tabs, line feeds, vertical tabs, form feeds, carriage returns and spaces.
- Repaired the stale preflight assertion, which still expected the pre-Batch-42.11 `lower(trim(kind))` expression. It now verifies the actual `trim(lower(kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ')` DAO expression and the matching qualified `b.kind` expression in the routing verifier. No SQL, production Kotlin, runtime behavior or test expectation was changed.
- This is a CI source-guard correction only. Focused verifier reruns are recorded below; Android Gradle, JVM JUnit and connected Room/Compose tests have not been run for this batch. The connected-test failures still open from Batch 42.11 remain open and must be reassessed from the next GitHub report.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.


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

- Inspected the supplied complete GitHub Actions log archive. The migration/backup regression step passed, Android lint passed, and `:app:testDebugUnitTest` passed with **378 tests and 0 failures**. The emulator booted, but connected tests did not start because `:app:compileDebugAndroidTestKotlin` failed.
- Repaired four Android-test source compilation errors without changing production behavior: removed obsolete explicit imports for Compose test APIs that are available as interaction members; replaced a nonexistent bulk DAO insert call with the existing suspend `insertStudyFailureLog` in a deterministic loop; and attempted to select the first matching Compose node with `.onFirst()`; the subsequent CI run showed that this method is not available in the project's Compose test API.
- Added/updated handoff consistency checks for the instrumentation test source. The new Android-test compilation must be confirmed by GitHub Actions; this environment did not run Gradle/Android SDK or the emulator.
- CI evidence from the supplied run: `:app:lintDebug` **BUILD SUCCESSFUL**; `:app:testDebugUnitTest` **BUILD SUCCESSFUL** (378 tests); emulator boot **successful**; connected test compile **failed before runtime tests**. No Room connected-test pass is claimed.
- Protected app identity/version, Room schema, backup schema, FSRS/scheduling, signing, offline-first behavior and original `StudyForge_Plan.txt` remain unchanged. No phone testing before V3.10.

# V3.2 Batch 42.08 — Numerical placeholder precision and deterministic generation regression (2026-12-12)

- Investigated the two remaining GitHub Actions failures in `NumericalTemplateEngineTest`: the exact same-seed test failed on its rendered-prompt assertion, and the placeholder test failed on its expected prompt text. Both failures shared one root cause: generated variable placeholders were formatted with a hard-coded ten decimal places, yielding values such as `100.0000000000 km` instead of the variable's configured display precision.
- Changed placeholder rendering to call the existing formatter with each variable's own `decimals` setting. Seeded value generation, expression evaluation, stored numeric values, answer grading, and MCQ generation are unchanged. Added regression coverage proving mixed variable precisions render independently (for example, `12.00 km` and `3.0 h`).
- The reported GitHub run compiled unit-test Kotlin and executed 378 tests with two failures. This patch addresses the common source-level cause of both failures; Local verification: Numerical engine source checks **17/17**; Numerical MCQ **11/11**; Numerical integration **10/10**; Numerical Practice **15/15**; template block identity **11/11**; template lifecycle **15/15**; handoff consistency **82/82**; CI inventory **4/4 (199 commands)**; Python `compileall` passed. Direct Kotlin/JVM compilation and smoke passed **5/5 assertions** (same-seed repeatability, exact prompt, exact explanation, answer value and mixed variable precision). The full Android JUnit task must still be rerun in GitHub Actions; no post-fix JUnit pass is claimed. Kotlin nullable-receiver diagnostics in `QuestionVersionRulesTest` are warnings, not the cause of this test-task failure.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original `StudyForge_Plan.txt` change. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15. No phone testing before V3.10.

- Investigated the four failures reported by GitHub Actions in `:app:testDebugUnitTest` (376 tests, 4 failures). Corrected the backup-history regression fixture so a same-slot/different-snapshot import uses a distinct backup ID; stable-ID reassignment and same-ID historical mutation rejection remain intact, while the existing restore code remaps occupied slots to a new append-only version.
- Fixed Image Occlusion attempt classification: every authored region must have a nonblank response to count as attempted; an extra/unknown region ID now remains an answered-but-incorrect response. Kept strict `hasCompleteResponse` payload validation and exact-key correctness unchanged.
- Updated numerical formatting to retain configured decimal places (`12.00` rather than `12`) so live practice and saved Exam history preserve the same displayed precision. Replaced the stale MCQ failure test (which contradicted the tolerance-aware distractor algorithm) with coverage that large finite tolerance bands succeed and an effectively unrepresentable `Double.MAX_VALUE` tolerance fails safely.
- Focused source verifiers: backup question-version integrity **26/26**; backup question-version identity **22/22**; response-grading parity **19/19**; Numerical MCQ **11/11**; Exam-history parity **33/33**. Direct Kotlin/JVM Numerical smoke: **7 assertions passed**. Android/JUnit task itself is not available in this container and must be rerun in GitHub Actions.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original `StudyForge_Plan.txt` change. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15. No phone testing before V3.10.

## V3.2 Batch 42.07 — Unit-test regressions: version restore, exam grading and numerical display (2026-12-12)

- Investigated the four failures reported by GitHub Actions in `:app:testDebugUnitTest` (376 tests, 4 failures). Corrected the backup-history regression fixture so a same-slot/different-snapshot import uses a distinct backup ID; stable-ID reassignment and same-ID historical mutation rejection remain intact, while the existing restore code remaps occupied slots to a new append-only version.
- Fixed Image Occlusion attempt classification: every authored region must have a nonblank response to count as attempted; an extra/unknown region ID now remains an answered-but-incorrect response. Kept strict `hasCompleteResponse` payload validation and exact-key correctness unchanged.
- Updated numerical formatting to retain configured decimal places (`12.00` rather than `12`) so live practice and saved Exam history preserve the same displayed precision. Replaced the stale MCQ failure test (which contradicted the tolerance-aware distractor algorithm) with coverage that large finite tolerance bands succeed and an effectively unrepresentable `Double.MAX_VALUE` tolerance fails safely.
- Focused source verifiers: backup question-version integrity **26/26**; backup question-version identity **22/22**; response-grading parity **19/19**; Numerical MCQ **11/11**; Exam-history parity **33/33**. Direct Kotlin/JVM Numerical smoke: **7 assertions passed**. Android/JUnit task itself is not available in this container and must be rerun in GitHub Actions.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original `StudyForge_Plan.txt` change. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15. No phone testing before V3.10.

## V3.2 Batch 42.06 — Image Occlusion Exam-history label verifier alignment (2026-12-12)

- Investigated the reported `verify_v32_exam_attempt_history_parity.py` failure (32/33). The production Image Occlusion history row already renders the saved human-readable label with `region.optString("label")` and the stable region ID; the verifier still searched for the obsolete `${region.label}` Kotlin interpolation.
- Updated the verifier assertion to match the actual safe `JSONObject.optString("label")` access while retaining the label-plus-ID requirement. No production Kotlin or persisted history format changes.
- Focused reruns: Exam-attempt history parity 33/33; Image Occlusion source checks 31/31; Image Occlusion feedback 10/10; Image Occlusion geometry 11/11; current handoff consistency 75/75 before batch metadata rollover.
- This is a source-verifier alignment change only. Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions and device acceptance remain unverified; the complete workflow must be rerun. No phone testing before V3.10.
- Protected values unchanged: App 2.1.24/code 28, Room schema 17, backup schema 15; FSRS/scheduling, package/signing identity, offline-first behavior and original project plan preserved.


## V3.2 Batch 42.05 — backup restore batching verifier alignment (2026-12-12)

- Investigated the new CI failures in `verify_v32_backup_restore_batching.py` (two failures: content-block and question-part bulk-delete checks). Production restore already uses bounded 900-ID `for` loops invoking the bulk DAO methods; the verifier still required the previous `forEach(dao::delete...)` spelling.
- Updated both assertions to require the actual bounded loop and matching suspend DAO declarations. No production Kotlin changes.
- Focused checks: restore batching 15/15; optional-row recovery 66/66; required-payload safety 16/16; handoff consistency 75/75; CI Python inventory 4/4 (199 commands).
- The supplied CI excerpt shows these two checks as the only failures in that section; the corrected verifier now passes locally. Full workflow rerun remains necessary.
- Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly and device acceptance are not established by these source checks. No phone testing before V3.10.
- Protected values unchanged: App 2.1.24/code 28, Room schema 17, backup schema 15; FSRS/scheduling and package/signing identity preserved.

## V3.2 Batch 42.04 — backup optional-row verifier alignment (2026-12-12)

- Investigated the reported `verify_backup_optional_row_recovery.py` result (60/66). All six failures were stale source-shape assertions: production code uses bounded `for (questionIdChunk in restoredQuestionIds.toList().chunked(900))` loops, while the verifier expected the previous `forEach(dao::delete...)` spelling.
- Updated the verifier to assert the current guarded chunked-loop form for both content blocks and question parts. Retained checks for completeness guards, guarded upserts, valid empty-array clearing, preservation of existing rows on incomplete payloads, pre-transaction completeness determination, version-diff suppression, transaction boundaries and schema ceiling.
- Focused reruns: optional-row recovery 66/66; required-payload safety 16/16; Kotlin compile regression 7/7; handoff consistency 75/75; CI inventory 4/4 (199 commands); Python compileall passed.
- Verifier-only change; no production Kotlin, backup schema, Room schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed.
- Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator and phone acceptance remain unrun locally. A new GitHub Actions run is required. No phone testing before V3.10.
- Protected values remain App 2.1.24/code 28, Room schema 17 and backup schema 15.

## V3.2 Batch 42.03 — Kotlin compile regression repairs (2026-12-12)

- Fixed the missing `QuestionFormatRegistry` and `BackupQuestionIdentityRules` imports in `StudyForgeApp.kt`, resolving the reported unresolved references and the dependent type-inference diagnostic.
- Replaced suspend DAO member references passed to ordinary `forEach` with direct suspend calls inside the existing `importBackup` suspend function, for content-block and question-part cleanup.
- Supplied the required `read = true` argument to the Study Log matching-read repository call.
- Replaced invalid `JSONObject` property access (`region.label`) with `region.optString("label")` in saved Image Occlusion history rendering.
- Added CI-wired `verify_v32_kotlin_compile_regressions.py` (7/7). Focused existing checks passed: backup question identity 8/8, Study Log paged UI 23/23, Image Occlusion 31/31, Image Occlusion feedback 10/10, Image Occlusion geometry 11/11, handoff consistency 73/73, CI inventory 4/4 (199 commands), and Python `compileall`.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This container has no Gradle executable or checked-in wrapper, Android SDK or ADB. The supplied GitHub failure is the reported pre-fix compile evidence; the repairs are not yet certified by a new Android build.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` change. App 2.1.24/code 28, Room schema 17 and backup schema 15 remain protected. Continue V3.5/V3.9/V3.10 checkpoints; no phone testing before V3.10.


## V3.2 Batch 42.00 — root Markdown inventory diagnostics (2026-12-11)

- Replaced the count-only root Markdown assertion in `verify_current_handoff_consistency.py` with an exact allowlist of the 13 maintained root-level documents. This catches stale extras and accidental removal/replacement of a required document, including same-count substitutions.
- Added actionable CI diagnostics that list unexpected and missing root Markdown filenames. The check remains strict and does not mask repository drift.
- Updated current-batch markers and delivery notes. Preserved the chronological history of prior batches and the original `StudyForge_Plan.txt` checksum.
- This is source/CI guardrail work. Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions and device acceptance were not run locally. The planned V3.5/V3.9/V3.10 verification cadence remains unchanged; no phone testing before V3.10.

# Development log — V3.2 Batch 41.98 (2026-12-11)

## V3.2 Batch 41.98 — V3.5 CI source-preflight guard alignment (2026-12-11)

- Ran the 196 Python source commands then registered in `.github/workflows/android-apk.yml`. Eleven stale source assertions were identified: old Study Log observer assumptions, old export/type-dispatch spellings, retry snapshot identity, rich-content canonical type checks, and multipart accessibility branch matching. Corrected the verifiers without changing app behavior.
- Reran all eleven repaired verifiers successfully; the remaining workflow Python commands passed on their first execution. Added `verify_v35_preflight_guard_alignment.py` (9/9) and registered it in CI. Inventory is now 197 commands.
- Android/Gradle/Kotlin/KSP/JUnit/Room/Compose/lint/APK/GitHub Actions/emulator/phone gates remain unrun locally. The exact current source has not yet been pushed: linked GitHub `main` is at `f892576efbe9e79f1e33d6d91a920f37d17ea0ab` from 2026-12-09.
- No schema, app identity, FSRS, signing, offline-first or original plan changes.

## V3.2 Batch 41.97C — Study Log performance evidence and documentation closure (2026-12-11)

- Added `tools/benchmark_v32_study_log.py` and registered it in the Android CI workflow. The host benchmark models the current Room Study Log entity/indexes and exercises 50-row first/next keyset pages, SQL filtered search, global/category aggregates, incident history/summary, bulk resolve+read, and complete chunked export.
- Host SQLite medians at 10k → 50k rows (ms): first page 0.094 → 0.105; next page 0.115 → 0.116; filtered search 1.789 → 10.098; global aggregate 1.164 → 7.152; category aggregate 1.632 → 9.977; incident history 1.597 → 7.792; incident summary 0.459 → 2.636. Export returned every row exactly once in 50-row chunks. Python page materialization peak was ~24.6 KB at both sizes.
- Query plans still use a temporary B-tree for the `id` ordering tie-break; filtered search uses the `isRead` index plus temporary sorting; global/category/incident-summary aggregates scan the table. No speculative index/schema migration was added. Re-evaluate with actual Room/emulator plans and measurements at V3.5/V3.9.
- Updated the pagination design contract, README, roadmap, handoff, implementation/build status, delivery plan and Room-17 acceptance checklist/runbook. Protected app/version, Room 17, backup 15, FSRS, signing/package identity, offline-first behavior and original plan remain unchanged.
- Host/static evidence only. Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator and phone acceptance were not run locally. No phone testing before V3.10.

## V3.2 Batch 41.97B — Study Log database-backed UI migration (2026-12-11)

- Replaced the production Study Log full-history observer with a database-backed screen using 50-row keyset pages. Resolution, unread, category, relative/custom date, search and sort constraints now feed the SQL query model; stable `(occurredAt, id)` cursor ordering is retained.
- Moved global totals, unread/resolved counts, category counts, recurring question/category incident summaries and 14-day trend/category comparisons to Room aggregate projections. Incident navigation loads all occurrences for the selected question/category independently of the visible page, and two incidents can be compared from their global summaries.
- Preserved distinct bulk scopes: mark-all-read affects the full table; matching actions use the complete SQL filter; page actions touch only loaded rows. Resolve-and-mark-read now uses one filtered SQL update. Reopen remains separate and does not change read state. Resolved-only cleanup remains explicitly confirmed.
- Full diagnostics and privacy-conscious summary exports now iterate bounded keyset chunks inside one Room read transaction, pinning a consistent SQLite snapshot and excluding concurrent backdated inserts/state changes. Page loading includes explicit empty, error/retry and load-more states.
- Added Room runtime regression source for keyset pages, global aggregate/incident parity and complete repository export iteration, plus a Compose production-screen test for the 50-row/load-more flow. Added CI verifier `verify_v32_study_log_paged_ui.py` (23/23), updated the full-table observer guard (23/23), and reconciled three legacy callback verifiers with the production screen. All 31 current Study Log source-verifier scripts passed 92/92 checks; CI inventory passed 4/4 with 195 unique commands; Python compileall passed.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This environment has Kotlin/JDK but no Gradle executable, checked-in wrapper, Android SDK or ADB. Static checks and added runtime-test source are not runtime execution. No phone testing before V3.10.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` changes. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected.

## 2026-12-11 — V3.2 Batch 41.97A Study Log query foundation

- Added Room-backed query primitives and `StudyLogRepository` for deterministic keyset pages, SQL-side filters/search, global aggregates, category/recurrence summaries, incident history, filtered bulk state changes and high-water-bounded complete export iteration. Search is parameter-bound with wildcard escaping; page size is bounded to 1–500.
- Added CI source/SQLite verifier (16/16). No schema/version/FSRS/signing/offline-first change.
- UI migration remains open: `StudyForgeApp` still collects `observeStudyFailureLogs()` and `StudyLogScreen` still filters the full list in Compose. Batch 41.97B must connect every consumer before the full-history observer can be removed.

# Development log — V3.2 Batch 41.96 (2026-12-11)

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

## V3.2 Batch 41.89 — shared advanced-format authoring acceptance gate (2026-12-11)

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


## 2026-12-10 — V3.2 Batch 41.87: question-version recovery semantic completeness

- Version restore and version-backup preflight now validate the full format-to-payload relationship, not only individually valid blocks. Shared checks cover single-choice options/answer membership, Cloze deletion syntax, Numerical template identity/codec/placeholders, required Derivation blocks, Multipart parts, Image Occlusion media, and existing advanced-format validators.
- Historical part decoding now preserves legacy defaults only for absent fields; malformed present points and tolerances are retained as invalid values so validation rejects them.
- Editor collection state now mirrors the valid collection links committed by version restoration.
- Added regression test source and a 15/15 CI source verifier. Focused version/backup verifiers passed and CI inventory is 186 unique Python commands. Python compileall passed. Android/JUnit/Room/Compose/lint/APK/CI/device execution was not performed.
- No schema, release identity, FSRS, signing, offline-first or original plan changes.

## V3.2 Batch 41.86 — complete question-payload semantics for backup restore (2026-12-10)

- Expanded backup preflight from record identity/relationship checks to cross-format semantic validation before the Room transaction. A complete content-block snapshot now requires Numerical questions to have exactly one decodable numerical template with valid declared placeholders, Derivation questions to retain a structured DERIVATION block, and Image Occlusion questions to retain their validated embedded diagram. A complete parts snapshot now requires Multipart questions to contain at least one valid part.
- Reused the same shared authoring validators for Question Pack imports: MCQ/True-False unique options and answer membership, Cloze deletion syntax, Numerical template association/codec/placeholders, Derivation block requirements, and Multipart part requirements. This reduces drift between JSON backup and Question Pack acceptance.
- Backup preflight now validates imported rich blocks and multipart part fields. Invalid multipart points/tolerances are rejected rather than silently rewritten to defaults. Required format-to-payload relationships are gated on complete schema-8+ snapshots, so missing or partially malformed optional legacy arrays are not misread as intentional clears. All checks run before the restore transaction; backup schema remains 15.
- Added JUnit regression source for valid/missing/malformed Numerical templates, legacy-padded template block kind, wrong-type template attachment, Derivation/Multi-part missing-payload behavior, partial-snapshot compatibility, invalid multipart part fields, MCQ answer membership and Cloze syntax. Added CI verifier `verify_v32_backup_question_payload_semantics.py` (**17/17**).
- Focused source verifiers passed: backup advanced integrity **12/12**, new payload semantics **17/17**, backup round-trip **13/13**, restore required-payload safety **16/16**, backup question identity **8/8**, question-version integrity **26/26**, Derivation integrity **12/12**, Derivation payload integrity **10/10**, Derivation practice **21/21**, Numerical template block identity **11/11**, Numerical template lifecycle **15/15**, Numerical Practice **15/15**, Question Pack **27/27**, format lifecycle canonicalization **30/30**, format type canonicalization **9/9**, CI inventory **4/4** with **185** unique Python commands. Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The new JUnit tests are source coverage only until Android CI executes them. The full 185-command CI suite was not run as one sweep.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

---


## V3.2 Batch 41.85 — Numerical template content-block identity hardening (2026-12-10)

- Closed a remaining numerical-template lifecycle inconsistency: legacy/imported `numerical_template` content-block kinds with mixed case plus surrounding tabs/newlines/spaces were recognized by some Kotlin paths but missed by exact/`lower()` Room queries and a few authoring payload-size checks.
- Added `NumericalTemplateCodec.isTemplateBlockKind`, a single trim + case-insensitive predicate. Applied it to codec lookup/duplicate detection, authoring normalization and payload bounds, repository save/load, editor validation/update, and Question Pack import/draft conversion. Room catalogue and template-only hydration now use `lower(trim(kind))`, retaining the lightweight projection and bounded ID-chunk loading.
- Added unit regressions for padded/mixed-case block kinds, lossless large-payload normalization, and duplicate padded template blocks. Extended Room instrumentation source to store a padded/mixed-case kind and verify both catalogue discovery and template-only hydration. Added CI verifier `verify_v32_numerical_template_block_identity.py` (**11/11**).
- Updated earlier lifecycle/projection source verifiers to assert the stronger trim-aware contract. Focused checks passed: numerical engine **17/17**, integration **10/10**, numerical MCQ **11/11**, Numerical Practice **15/15**, regeneration **14/14**, template lifecycle **15/15**, block identity **11/11**, practice projection **12/12**, Derivation payload integrity **10/10**, Derivation integrity **12/12**, Derivation practice **21/21**, format rendering **37/37**. CI inventory passed **4/4** with **184** unique commands; Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The Room test is regression source only until Android CI runs.
- No schema/migration/app version/backup version/FSRS/scheduling/signing/offline-first/original-plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.


## V3.2 Batch 41.84 — canonical question-format lifecycle consistency (2026-12-10)

- Extended `QuestionFormatRegistry` with shared canonical matching and dispatch helpers. Library filtering and saved in-memory Study presets now handle registered type casing/whitespace consistently while retaining a conservative fallback for unknown types.
- Closed database-boundary gaps: Room Library page/count filters, filtered Study snapshots, Exam eligibility and both unfiltered Study fast paths now trim ASCII whitespace and fold case before comparing persisted type strings. Added Android Room regression source for legacy casing plus tab/newline padding.
- CSV import now validates Cloze, MCQ, Multi-select, Matching and Ordering using canonical registered types while retaining the original imported type spelling. CSV/Anki export now omits legacy-cased Image Occlusion records consistently. The table-import persistence path also validates through the registry instead of silently downgrading accepted legacy types to Flashcard.
- The editor now opens legacy registered types using canonical UI dispatch and preserves the original persisted type spelling when saving the same format. Export omission counts and Question Pack preview messaging use canonical matching.
- Added JUnit regression source for mixed-case/whitespace interchange, library filters and saved Study presets; added Room instrumentation source for database filters and queue paths. Added CI-wired `verify_v32_format_lifecycle_canonicalization.py` (**30/30**). Registry direct Kotlin/JVM smoke passed **5/5**; format-rendering verifier passed **37/37**; prior advanced-format canonicalization passed **9/9**; CI inventory passed **4/4** with **183** unique commands; Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. This batch has source/static and isolated registry JVM evidence only.
- The full CI Python inventory contains 183 unique verifier commands. Focused compatibility verifiers were refreshed where older assertions still expected pre-41.83 exact-type dispatch; this keeps the regression suite aligned with canonical runtime routing rather than weakening its behavior checks.
- Synthetic host SQLite scalability benchmark remained healthy after the whitespace-aware query predicates: **18/18** checks at **10,000** rows and **18/18** at **50,000** rows, with the expected due/updated ordering indexes. These are host SQLite measurements, not Android Room/device performance evidence.
- A full sequential run of all 183 CI Python commands was attempted but the session hit its 300-second execution limit before an aggregate result was available; no full-suite pass is claimed. The focused checks listed above did complete.
- Toolchain bootstrap was attempted using `scripts/bootstrap_android_tools.sh` and the documented official command-line-tools URL; `apt-get update` timed out before installation. The environment remains JDK 21/Kotlin 1.9.0 with no JDK 17, Gradle executable/Wrapper, Android SDK or ADB. No Android build was attempted.

- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.


## V3.2 Batch 41.83 — canonical runtime routing for legacy question types (2026-12-10)

- Closed a remaining cross-layer gap after Batch 41.81: Study rendering/grading, required-payload preloading, Study Log retry, and timed Exam payload selection/eligibility now resolve registered types through `QuestionFormatRegistry` instead of relying on exact persisted-string casing/whitespace. The normal queue and retry paths use canonical runtime copies only; Room values are not rewritten.
- Added a Compose regression source case for a Matching question stored as `  mAtChInG  ` and expanded the format-rendering guard. Added CI-wired `verify_v32_study_format_canonical_routing.py` (**9/9**); format rendering verifier passed **37/37**; numerical integration verifier passed **10/10**. Advanced-format canonicalization **9/9**, derivation payload integrity **10/10**, derivation integrity **12/12**, derivation practice **21/21**, numerical engine **17/17**, numerical MCQ **11/11**, numerical practice **15/15**, CI inventory **4/4** with **182** unique commands, and Python `compileall` passed.
- **Not run:** JUnit, Gradle/KSP Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The current environment has JDK 21 but no Gradle executable/Wrapper or Android SDK/ADB; this is source/static evidence, not Android acceptance.
- No schema/migration/app version/backup version/FSRS/scheduling/signing/offline-first/original-plan change. V3.5/V3.9/V3.10 verification cadence remains unchanged.

## V3.2 Batch 41.82 — derivation payload integrity and lossless editor serialization (2026-12-10)

The derivation parser previously skipped malformed nonblank lines. If a payload contained valid steps around a malformed line, authoring/import validation could accept it while the editor and Study renderer silently omitted that line. Added `DerivationRules.validateSource` and routed both structured-block and backup/import validation through it, so every nonblank line must contain the required title/equation delimiter and the complete parsed step list must pass existing bounds. Serialization now escapes literal pipe and broken-bar characters reversibly while retaining the legacy-compatible five-column line representation and decoding existing single-broken-bar pipe escapes. Added JUnit source for mixed malformed payload rejection and lossless round-trip; added CI-wired verifier (**10/10**). Direct Kotlin/JVM compile + smoke passed **4/4**. Python compileall and CI inventory were checked for this batch. Android Gradle/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator and phone gates were not run. No schema/version/FSRS/scheduling/signing/offline-first/original-plan change; V3.5/V3.9/V3.10 schedule remains.

## V3.2 Batch 41.81 — canonical advanced-format dispatch and import validation (2026-12-10)

- Closed a cross-layer consistency gap for legacy/noncanonical question type strings. `AdvancedQuestionResponseRules` now resolves registered formats through `QuestionFormatRegistry` before completeness and correctness dispatch, preventing registered advanced types with harmless casing/whitespace differences from falling through to generic string grading.
- Backup/import authoring validation now uses the same canonical type resolution for Multi-select, Matching, Ordering and Image Occlusion. Matching/Ordering malformed options are rejected once the type is recognized; unknown future types remain outside these format-specific validators.
- Added JUnit regression source covering mixed-case/whitespace advanced-format grading and import validation, including Image Occlusion's required embedded-image gate. No payload format or stored question type is rewritten; no schema, migration, scheduler, FSRS, backup version, app version, or offline-first behavior changed.
- Added CI-wired `verify_v32_format_type_canonicalization.py` (**9/9**). Focused source verifiers passed: Multi-select **22/22**, Matching/Ordering **27/27**, format rendering **33/33**, Multipart grading **11/11**, Derivation integrity **11/11**, Derivation practice **21/21**, Derivation editor **15/15**, Image Occlusion **31/31**, canonicalization **9/9** (combined **180/180**). CI inventory passed **4/4** with **180** unique Python verifier commands; Python `compileall` passed.
- JUnit, Gradle/Kotlin Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator and phone acceptance were **not run**. The local environment has Kotlin 1.9/JDK 21 but no Gradle executable/Wrapper or Android SDK/ADB. V3.5/V3.9/V3.10 verification cadence remains unchanged.

## V3.2 Batch 41.80 — Numerical physics units and MCQ distractor reliability (2026-12-10)

- Fixed a concrete numerical MCQ defect: when the correct answer was below 2, the old minimum distractor magnitude of 1.0 collapsed all generated distractors to only `answer ± 1`, so three distinct distractors could not be produced. Distractor magnitudes now vary deterministically while remaining outside the configured grading-tolerance band.
- Expanded the deterministic unit registry for common Physics/MDCAT quantities: derived SI force, energy, power, pressure, voltage, charge, resistance, frequency, magnetic field/flux, capacitance, acceleration, area, volume and density units; common prefixes, aliases, superscript notation and degree/radian conversion are supported. SI symbols retain case sensitivity (`mJ` vs `MJ`, `mW` vs `MW`). Celsius/Fahrenheit are deliberately not accepted because offset conversion is not implemented; Kelvin remains supported.
- Added JUnit regression source for low-answer distractors, large tolerance bands, derived-unit/dimension checks, SI prefix case, and a 1,000-seed Physics generation + MCQ uniqueness sweep.
- Direct Kotlin 1.9/JVM smoke harness compiled `NumericalTemplateEngine.kt` and passed **18/18 unit-conversion cases** plus **1,000/1,000 seeded generation/MCQ cases**. CI source verifiers passed: numerical engine **17/17**, MCQ **11/11**, numerical integration **10/10**, Numerical Practice **15/15**, template persistence **9/9**, expression precedence **9/9**, scientific notation **11/11**, CI inventory **4/4** (179 commands). Python `compileall` passed.
- This changes only deterministic numerical-engine unit support and MCQ distractor generation. No Room/backup schema, migration, app version/code, FSRS/scheduling, signing, offline-first behavior, or original plan changed. JUnit/Gradle/Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator and phone acceptance were not run. V3.5/V3.9/V3.10 verification cadence remains unchanged.

## V3.2 Batch 41.79 — Study session snapshot restoration hardening (2026-12-10)

- Audited the production Study integration against the V3.0 delivery checklist. The active Study screen already uses the bounded Room ID-snapshot API, restores the ordered IDs/fingerprint through Compose saved state, hydrates only the selected cards in snapshot order, separates DueNew and DueReview daily caps, and preserves the 500-question session bound. This corrects a stale delivery-plan statement that still described the old full-question-list Study implementation as outstanding.
- Fixed one edge case in saved-session restoration: an empty queue is a valid completed snapshot, not evidence that no snapshot has been created. Added a separately saved `activeQueueSnapshotReady` flag so an empty result remains empty after recomposition/process saved-state restoration; explicit Retry still invalidates the fingerprint and requests a fresh snapshot. Study Log single-question retry also marks its replacement snapshot ready.
- Added CI-wired `verify_v32_study_session_snapshot_restore.py` covering active repository wiring, bounded snapshots, saved-state queue identity/readiness, empty-snapshot handling, explicit refresh invalidation, Due quota partitions, ordered hydration and the existing Room regression coverage. It passed 16/16, including a Room runtime regression source proving an empty point-in-time queue stays empty after later inserts until the user explicitly refreshes/starts a new session.
- This is a focused Study-session state correction and source-contract update. No Room/backup schema, migration, app version, versionCode, FSRS algorithm, scheduling policy, signing identity, offline-first behavior, or original blueprint changed. Android compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution and phone acceptance were not run; the V3.5/V3.9/V3.10 verification cadence remains in force.

## V3.2 Batch 41.78 — CI regression inventory and saved-session backup verifier alignment (2026-12-10)

- Audited all 177 Python verifier invocations that existed in the Batch 41.77 Android workflow, executing them in bounded groups. The first pass exposed two stale saved-session backup checks that expected an obsolete full-collection ID variable / direct rule call rather than the current post-merge, referenced-only, 900-ID-chunked lookup and shared reconciliation helper.
- Updated `verify_v32_forgotten_backup_roundtrip.py` and `verify_v32_saved_session_collection_restore.py` to assert the current bounded stable-ID reconciliation contract, preserving the safety checks for stable IDs, missing references, rename behavior, unrelated preset fields, and idempotence. Both corrected verifiers passed 10/10 and 13/13 respectively.
- Added `verify_ci_python_command_inventory.py` to Android CI. It checks that the workflow's Python verifier inventory is non-empty, every referenced script exists, no verifier is invoked twice, and the saved-session backup verifiers remain registered. It passed 4/4; the workflow now contains 178 Python verifier commands.
- All 178 workflow Python commands passed across bounded groups after the two stale assertions were corrected; `python3 -m compileall -q tools` passed; current handoff consistency was updated for Batch 41.78. The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- This batch changes CI/source-verifier reliability only; no app runtime code, Room schema, backup schema, migrations, version metadata, FSRS/scheduling, signing identity, offline-first behavior, or original blueprint changed. Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator, and physical-device acceptance were not run. V3.5/V3.9/V3.10 testing cadence remains unchanged.

## V3.2 Batch 41.77 — unfiltered Study queue index fast paths (2026-12-10)

- Added dedicated Room fast paths for unfiltered Due, DueNew and DueReview queues. They retain the due-time eligibility rules, standard-review format allow-list, stable `dueAt ASC, id ASC` order and hard session limit while avoiding the general filter query's CASE-based sort. Added a matching unfiltered All-mode fast path using the existing `updatedAt DESC, id ASC` index order.
- Repository routing is conservative: the fast path is used only when every saved-preset/filter field is at its default and ordering is compatible. Any subject/chapter/topic/tag/type/status/collection/performance filter, randomized order, or weakest order continues through the general query. No schema/index migration was needed.
- Added Room runtime regression coverage for null/overdue/future due dates, DueNew/DueReview separation, unsupported Numerical exclusion, equal-due-time ID tie-breaking, whitespace-filter fallback, All-mode order and bounded snapshots. Added CI-wired `verify_v32_study_queue_fast_paths.py` (11/11).
- Expanded the host SQLite 10k/50k benchmark to include DueNew, DueReview and unfiltered All queue query plans and bounds. Results: 17/17 checks passed at both sizes; the due variants and All queue use their intended ordering indexes without temporary ORDER BY trees. Host timings are diagnostics, not Android Room/device measurements.
- Android Gradle/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, GitHub Actions and phone acceptance were not run locally. Existing app/schema/backup/FSRS/signing/offline-first invariants remain unchanged; `StudyForge_Plan.txt` checksum is preserved.


## V3.2 Batch 41.76 — bulk collection integrity and CI verifier alignment (2026-12-10)

- Replaced an out-of-scope `validIds` reference in the Library bulk-collection handler with bounded, scoped validation of collection IDs actually referenced by the selected questions and the target collection. Added `CollectionMembershipRules.retainExisting` to discard dangling links deterministically while retaining stable order; added two JUnit regression cases.
- Updated CI-wired source verifiers to assert the current bounded backup and Library contracts: question-version identity projections + batched writes, referenced-only collection-link validation, preset reconciliation by bounded IDs, and deduplicated bulk selection hydration. This removes stale checks that required old full-table reads or obsolete one-row writes.
- Focused checks: backup cross-record 15/15; optional-row recovery 66/66; preset/collection reconciliation 13/13; handoff consistency 18/18; V2 source integrity, schema-12 compatibility, bulk collection and bulk selection contracts passed. Python compileall passed; Kotlin 1.9 compiled the pure collection rules and a direct JVM smoke harness passed 3/3.
- Full CI static-verifier sweep exceeded the 300-second command limit and is not claimed as passed. Android Gradle/JUnit/Room/lint/APK/CI/emulator/device gates remain unrun. No schema/version/FSRS/scheduling/signing/blueprint change.

## V3.2 Batch 41.75 — V3.5 integration checkpoint readiness guard (2026-12-10)

- Added a CI-wired 15-check verifier protecting V3.5 Android lint, complete JVM tests, Room/Compose connected instrumentation, debug/release APK assembly, 10k/50k benchmark execution, report/APK artifact uploads, and the V3.9/V3.10 acceptance cadence. Synthetic host SQLite benchmark passed 9/9 at 10,000 and 50,000 rows; these are not Android Room/device measurements.
- Existing handoff consistency passed 16/16 and Python compileall passed. Android build/JUnit/Room/lint/APK/CI/device gates remained unrun. No runtime/schema change.

## V3.2 Batch 41.74 — development-log recovery and audit-guard repair (2026-12-10)

- Restored the genuine chronological development log from the last known correct Batch 41.70 archive and reconstructed concise entries for Batches 41.71–41.73 after discovering the log had been overwritten by a duplicate build-status document.
- Strengthened `verify_current_handoff_consistency.py` to require the exact current development-log heading and preserve prior batch entries. The verifier passed 16/16. A broad all-verifier sweep exceeded the local command time limit and is not claimed as passed. No runtime/schema change.

## V3.2 Batch 41.73 — rapid-batch completeness audit (2026-12-10)

- Corrected the stale current-source marker in `PROJECT_PLAN.md` and added the CI-wired handoff-consistency verifier. Its original version passed 12/12; Batch 41.74 later strengthened the development-log checks after identifying a false-positive condition.
- Android build/runtime and device gates remained unrun; V3.5/V3.9/V3.10 cadence remained in force.

## V3.2 Batch 41.72 — recoverable optional Study content failures (2026-12-10)

- Standard Study cards now remain answerable when optional rich content fails to load, while showing a non-blocking warning and an in-card retry action. Retry clears stale content cache/error state and reuses the existing bounded visible/next-card hydration path. Required Derivation, Image Occlusion, Numerical and Multipart payload behavior remains unchanged.
- Added Compose regression source for fail → warning → retry → successful rich-content display. Static checks: optional retry 9/9; Study loading 29/29; format rendering 33/33. Android execution was not run locally.

## V3.2 Batch 41.71 — V3 acceptance verifier path repair (2026-12-10)

- Repaired stale paths in the V3 final-acceptance and Batch 5 readiness verifiers after documentation consolidation. Added CI-wired path-integrity checks (6/6); Batch 5 readiness passed 10/10 and final-acceptance preparation passed 11/11. No runtime or schema change.

# Development log — V3.2 Batch 41.67 (2026-12-10)

- Study Failure Log ordering now uses a stable ID tie-break for equal occurrence timestamps. Added a Room runtime regression source and expanded the CI static guardrail to keep the full-history subscription screen-scoped and the list virtualized. No history truncation or schema change; database-level paging is deferred until it can preserve all filters, search, insights and export behavior.

---

# 2026-12-10 — V3.2 Mega Batch 2, Batches 41.43–41.66

Continued the scalability and guardrail work across bounded database batching, bulk writes, stable identity-only reads, screen-scoped observers, on-demand Progress payloads, Numerical Practice projections, editor-scoped version observation, table-export projections, scoped Question Pack collision checks, full-table read protection, removal of unused unbounded DAO APIs, keyset-batched tag maintenance, and bounded ID-set query contracts. The current source remains app 2.1.24/code 28, Room schema 17, backup schema 15. The protected original plan checksum remains unchanged.

Batch 41.66 static checks: bounded ID-query 15/15; tag maintenance 13/13; full-table read guardrails 19/19; bounded-load contract 11/11; Python compileall passed. Android build/JUnit/Room instrumentation/lint/APK/emulator/device testing was not run. Testing cadence remains V3.5/V3.9 strategic Android checkpoints and V3.10 consolidated phone acceptance. Study Log routine work remains closed; V4 remains planning-only.

Historical batch-level implementation notes and focused verification reports are consolidated in `docs/archive/LEGACY_BATCH_RECORDS.md`; raw generated logs were removed from the source handoff.

---

## V3.2 Batch 41.7.29 — Study Log mark-visible-resolved action (2026-12-09)

- Added a bulk `Mark visible resolved` action for narrowed Study Log results. It targets only unresolved records in `visibleLogs`, protecting already-resolved matches and unresolved records hidden by search/filtering.
- Made the action row horizontally scrollable to prevent the additional control from crowding narrow layouts.
- Added a Compose regression and CI-wired 11-check source verifier. All Study Log verifiers passed 152/152; Failure Log architecture passed 13/13 and format-rendering source checks passed 33/33.
- Android compilation/instrumentation remain unrun locally. Toolchain bootstrap stopped because JDK 17 is missing and the current process is non-root; OpenJDK 21 is present but Gradle/SDK/ADB are absent. User's intermediate phone testing remains deferred until V3.10.

## V3.2 Batch 41.7.28 — Study Log mark-visible-unread action (2026-12-09)

- Added a bulk `Mark visible unread` action for a narrowed Study Log result set. It targets only currently visible entries that are marked read, so hidden records and already-unread matches are not changed.
- Added Compose coverage for search combined with the Resolved filter, plus a CI-wired 10-check source verifier. No database schema, migration, scheduling, or backup behavior changed.
- Focused checks passed 187/187 across 15 scripts; Python compileall passed. Android build/instrumentation remains a CI gate; intermediate phone testing remains deferred to V3.10.

## V3.2 Batch 41.7.26 — Study Log mark-unread action (2026-12-08)

- Added an individual read-state reversal in Study Log. A read entry now offers `Mark unread`; an unread entry offers `Mark read`. The Room DAO updates only the selected row's `isRead` value.
- Added Compose coverage for both transitions and confirmed the test fixture keeps resolution independent from read state. Added a CI-wired 10-check source verifier.
- Focused Study Log checks passed 131/131; Python compileall passed. Android compile/runtime remains pending CI; no intermediate phone test requested.

## V3.2 Batch 41.7.18 — Study Log resolution filters (2026-12-08)

- Added All/Open/Resolved filters with live counts; filtering only changes the visible list and does not mutate Room records or read/resolved state.
- Added a distinct empty state for a selected filter with no entries, plus Compose interaction regressions for filter switching and the empty Open state.
- Added a focused Python source-contract verifier to the Android workflow. Android execution remains deferred to the consolidated V3 testing process; the user does not need to test this intermediate patch.

## V3.2 Batch 41.7.17 — Study Log cleanup confirmation regressions (2026-12-08)

- Added Compose instrumentation coverage for Cancel and Confirm in the Study Log's resolved-entry cleanup dialog. Cancel must leave the cleanup callback untouched; Confirm must call it once. Tests verify singular/plural counts and that unresolved rows remain visible.
- No production behavior or database query changed. The existing `connectedDebugAndroidTest` workflow runs the expanded test class.
- Focused checks: 99/99 across cleanup confirmation, retry accessibility, Study loading, Failure Log architecture and format rendering; Python compileall passed. Android compile/runtime execution remains pending GitHub Actions.

## V3.2 Batch 41.7.14 — Study Log retry accessibility (2026-12-08)

- Promoted the Study Log screen title and per-question titles to semantic headings for TalkBack navigation.
- Marked Study queue loading and retry/load errors as polite live regions so asynchronous status changes are announced. Retry labels, selected-question-only recovery, and consume-on-success behavior are unchanged.
- Added `verify_v32_study_log_retry_accessibility.py` (8/8) to CI. Focused checks: Study loading 28/28, Study Failure Log 13/13, format rendering 33/33; Python compileall passed.
- No Android Gradle/Compose compile, lint, JUnit, Room/Compose instrumentation, APK or device/TalkBack test was run locally; GitHub Actions remains the Android verification gate.
- No Room/backup schema, app version, FSRS/scheduling, package/signing identity, timeout, or original plan changes.

## V3.2 Batch 41.7.12 — Study Log retry failure recovery (2026-12-08)

- Fixed a silent failure in the one-question Study Log retry path: a failed or empty card hydration previously consumed the retry request and fell through to the generic empty-queue state.
- Failed retries now show the actual loading error (or a clear missing-question message), retain the selected question ID, and expose `Retry this question`. Pressing it repeats only that same question's bounded load; the retry request is consumed only after successful hydration.
- Added a Compose regression covering first-attempt failure followed by successful retry, asserting that the request remains available after failure and that both attempts target only the selected question.
- Extended the Study loading source verifier with retry-failure, retained-ID, same-question retry and consume-on-success checks.
- No schema, backup, app version, package/signing identity, FSRS/scheduling, timeout or navigation changes. The production required-payload deadline remains 3,000 ms.
- Android Compose instrumentation/build is not run locally because this environment has no Gradle wrapper/executable or Android SDK/ADB. The new runtime regression must be confirmed by GitHub Actions; source checks are not runtime proof.

## V3.2 Batch 41.7.11 — bounded-load contract hardening (2026-12-08)

- Added unit regression coverage that timeout cancels the in-flight payload read, ordinary exceptions remain visible failures, blank exception messages use a stable fallback, and non-positive deadlines are rejected. Existing success, timeout and parent-cancellation tests remain.
- Added `verify_bounded_load_contract.py` and wired it into the lightweight Android CI static-verification phase.
- Production behavior is unchanged: Batch 41.7.10 IO dispatcher isolation and the 3-second required-payload deadline remain intact. Android JUnit execution is not claimed; no heavy Gradle/emulator run was performed for this isolated test-contract batch.
- The Batch 41.7.10 connected-test acceptance gate remains open until GitHub Actions confirms the timeout regression, 16 Room runtime tests and full connected suite.

## V3.2 Batch 41.7.10 — timeout clock isolation (2026-12-08)

- Reviewed the user's Batch 41.7.9 project baseline after the connected-test failure persisted. Confirmed the timeout test had a real background delay but `BoundedLoad.run` still created its timeout in the Compose caller context.
- Moved the entire bounded operation into `withContext(Dispatchers.IO)` before starting `withTimeoutOrNull`, ensuring the timer and loader use the same real-time dispatcher and do not inherit the Compose test/frame dispatcher.
- Simplified the test loader to a cancellable five-second `delay`; retained the `TIMEOUT` category assertion, `durationMillis >= 2,500L`, the 3-second production deadline and monotonic elapsed measurement.
- Parent cancellation remains propagated and exception/timeout results remain visible failures. No Room/backup schema, app version, signing, package identity, queue policy, Log, retry or FSRS changes.
- Renderer verifier 33/33; Study loading verifier 22/22; Study Failure Log verifier 13/13; Python compileall exit 0. Android compile and connected tests remain pending because Gradle/wrapper/SDK/ADB are absent. See `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

## V3.2 Batch 41.7.9 — timeout duration reliability (2026-12-08)

- Read the Batch 41.7.8 handoff, tooling/testing strategy and the supplied project ZIP. Inspected the connected-test report diagnosis: 36/37 passed; the only failure was the Derivation timeout test's elapsed-duration assertion at line 191 after its `TIMEOUT` category assertion had passed.
- Made the timeout fixture's artificial five-second cancellable delay run on `Dispatchers.Default`, avoiding reliance on Compose/UI-thread scheduling for the delay.
- Changed Study rich-content and Multipart duration measurement to Android monotonic `SystemClock.elapsedRealtime()` rather than wall-clock `System.currentTimeMillis()`.
- Preserved the 3-second required-payload deadline, automatic skip, persistent Log, one-question retry and no-FSRS-update contract. No Room/backup schema, app version, signing or package identity changes.
- Renderer verifier 32/32; Study loading verifier 22/22; Study Log verifier 13/13; Python compileall exit 0. The original plan SHA-256 is unchanged.
- Android build and connected instrumentation remain pending: Gradle/wrapper/Android SDK/ADB are absent; bootstrap attempt timed out during APT refresh. See `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

## V3.2 Batch 41.7.7 — Study loading and in-place retry UI (2026-12-07)

- Read the user's Batch 41.7.6 handoff and the new Actions log archive. Confirmed 41.7.6 changed only the Derivation test fixture. The new failure is a compile-time issue at `StudyQuestionFormatRenderingTest.kt:137:73`: collection `onAllNodesWithText(...)` was incorrectly followed by `assertDoesNotExist()`. Changed it to `fetchSemanticsNodes().isEmpty()`.
- Implemented the requested screen behavior: Study keeps the parent question/prompt visible while supplemental Derivation/Image Occlusion content or Multipart children load. Loading and failure states occupy only the details area. Retrying a detail read no longer suggests the entire question is reloading.
- Added explicit in-place loading labels and progress indicators; targeted Retry details/Retry parts controls; retry invalidates only the failed data source; required empty/malformed Derivation and invalid/missing Image Occlusion content are shown as recoverable errors.
- Added controlled retry tests for both Derivation and Multipart. Each holds the second read open so the test can assert that the base question remains rendered during active retry. Also covered empty required Derivation payload recovery.
- Renderer verifier 32/32; loading verifier 23/23; Python compileall passed. Android Kotlin/Compose compilation and emulator tests remain pending; attempted Android toolchain setup hit an apt repository timeout before installation. Full log: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

## V3.2 Batch 41.3 — Numerical template lifecycle and Exam generation fix (2026-12-03)

- Device evidence tied three symptoms to the persisted rich-content block kind: Draft cards could not be opened; after Library save as Verified, numerical templates disappeared because the DAO retrieved `NUMERICAL_TEMPLATE` but the codec only accepted lowercase; Exam admitted generic Numerical cards and rendered unsubstituted placeholders / generic answer text.
- Normalization now canonicalizes the special kind without destroying legacy uppercase compatibility and respects the 65,536-character Numerical payload limit. Repository/editor/Question Pack lookups are case-insensitive. Numerical save requires exactly one valid template. Draft cards navigate directly into that question's Library editor.
- Exam now requires Verified + decodable + generatable templates. Bounded deterministic retries select one actual attempt seed shared across generated prompt, answer and MCQ options; numeric-entry fallback remains available if choices cannot be formed. The ordinary numerical-attempt path remains separate to preserve existing study behavior.
- Added regression tests for legacy uppercase storage/decoding, payload length, Draft Exam exclusion, constraint retry, same-seed prompt/choice/answer and `150 m / 10 s = 15 m/s` unit-aware grading. Refreshed the older MCQ-flow verifier to assert the new centralized path.
- 77/77 workflow Python verifier scripts passed (benchmark excluded); lifecycle 15/15 and MCQ flow 11/11; compileall and direct Kotlin engine/attempt smoke passed. Full Android build/JUnit/Room instrumentation/APK/device test still pending; no Gradle/Android SDK is available locally.

---

## V3.2 Batch 41.2.2 — Typed-format Exam verifier alignment (2026-12-02)

- Fixed the Matching/Ordering source-contract check that still expected hard-coded type names in `StudyDatabase.kt`. Exam eligibility is intentionally registry-driven: Matching and Ordering are registered with `examSupported = true`, `QuestionRepository` passes `QuestionFormatRegistry.examSupportedTypes()`, and the DAO query applies `lower(q.type) IN (:examSupportedTypes)` for Exam mode.
- Audited the adjacent Image Occlusion verifier and found the same stale assumption. Updated it to verify Image Occlusion's registry registration, Question Pack v1 exclusion, repository wiring and parameterized DAO predicate rather than expecting a literal type name in SQL.
- No production Kotlin, SQL, Room schema, migration, backup, FSRS/scheduling, app version, package/signing identity or original plan was changed. Only two Python source verifiers plus documentation, verification logs and checksums changed.
- Focused results: Matching/Ordering 27/27; Image Occlusion 31/31. All 77 Python commands listed in `.github/workflows/android-apk.yml` passed locally, including the 10k/50k scalability benchmark. `python3 -m compileall -q tools` passed. Full transcript: `docs/archive/LEGACY_BATCH_RECORDS.md`.
- This is not a complete Android CI result. Gradle and `./gradlew` are unavailable in this environment, as are Android SDK/ADB. Android compilation, lint, JUnit, Room instrumentation, APK build and physical-device verification were not run. GitHub Actions must still confirm those gates.

## V3.2 Batch 37 — Unit-test Kotlin compile-error remediation (2026-11-28)

- Fixed the three missing `answer` constructor arguments in `QuestionVersionRulesTest.kt` reported by `:app:compileDebugUnitTestKotlin`. No production code or schema changed.
- 73/73 non-benchmark Android-CI Python checks passed in bounded runs; workflow benchmark command 31 was not rerun. Python compileall passed.
- Actual Gradle unit-test compile/run remains unverified; rerun GitHub Actions. See `docs/archive/LEGACY_BATCH_RECORDS.md` and `docs/archive/LEGACY_BATCH_RECORDS.md`.

## V3.2 Batch 35 — Image Occlusion and multipart accessibility parity (2026-11-28)

- Study Image Occlusion per-region grading results now expose a descriptive screen-reader label and polite live-region semantics, in addition to the existing aggregate score announcement.
- Timed Exam Image Occlusion now exposes its instruction as a semantic heading, announces the number of labels entered, and reports whether each region field is unanswered or has an answer.
- Timed Exam multipart sections now announce each part's ordinal and point value, group multiple-choice options with `selectableGroup()` semantics, expose answered state on free-response fields, and announce the answered-parts count politely.
- Added `verify_v32_image_multipart_accessibility.py` (12/12) and wired it into CI. Refreshed three stale static verifier expectations: Cloze import accepts answer-less Matching rows, multipart headings now include ordinal/points descriptions, and the additional multipart radio group increases selectable-group count. All 74 CI-wired Python checks passed; the scalability benchmark was run separately from the bounded verifier batches.
- Static source checks only. No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, GitHub Actions run, APK or physical-device/TalkBack test was performed.
- No Room/backup schema, app version, FSRS/scheduling, signing, package identity or original blueprint changes. Protected values remain app 2.1.24/code 28, Room 16, backup 15.

## V3.2 Batch 34 — Matching radio-group accessibility (2026-11-28)

- Added `selectableGroup()` semantics around each Matching question's radio choices in both Study and timed Exam.
- Each left-side prompt now announces “Pair n of total” and its current matched value or unanswered state. Individual choice labels and selected-state descriptions remain.
- Added `verify_v32_matching_group_accessibility.py` (10/10) to CI. No schema, backup, app version, FSRS/scheduling, signing or blueprint changes.
- Static source checks only; Android compilation and TalkBack behavior remain untested.


## V3.2 Batch 33 — Ordering position announcements (2026-11-28)

- Added dynamic `stateDescription` to each Ordering item label in Study and timed Exam: “Position n of total”. It reflects the current order after move-up/move-down actions.
- Existing accessible move action names and disabled boundary controls remain in place. Added a 10-check source verifier and CI wiring. Full V3 static inventory passed 49/49 (596 explicitly counted assertions across 47 scripts plus two additional pass gates); all 49 verifier scripts are present in CI.
- No schema, backup format, app version, FSRS/scheduling, signing or original blueprint changes. Android/TalkBack runtime validation remains pending.

## V3.2 Batch 32 — Exam result navigation and announcements (2026-11-28)

- Promoted Exam setup/results titles and per-question result labels to semantic headings.
- Grouped the completed score summary (points, weighted percentage, marked and unanswered counts) into a merged polite live region for a coherent announcement.
- Preserved multipart breakdown announcements and manual part-score editing. Added `verify_v32_exam_results_accessibility.py` (10/10) to CI. Full V3 static verifier inventory passed 48/48; all 48 are wired into CI.
- No Android build, lint, JUnit, Room instrumentation, emulator, CI workflow run, APK or physical-device test was performed. No schema, backup, app version, FSRS/scheduling, signing or blueprint changes.

## V3.2 Batch 31 — Study answer/reveal announcements (2026-11-28)

- Added polite live-region semantics to Study Multi-select, MCQ/True-False and Numerical correctness feedback and invalid numerical-template feedback.
- Revealed answers and explanations are announced politely; Answer and Explanation labels are semantic headings. Existing Matching, Ordering and Image Occlusion announcements remain.
- Added `verify_v32_study_feedback_accessibility.py` (12/12) to Android CI static verification. Refreshed the V3.1 Study-MCQ verifier to assert the announced answer/explanation content. Full V3 verifier inventory passed 47/47; all 47 are invoked by CI.
- No Android build, lint, JUnit, Room instrumentation, emulator, CI workflow run, APK or physical-device test was performed. No schema, backup, app version, FSRS/scheduling, signing or blueprint changes.

## V3.2 Batch 30 — Choice-control semantic roles (2026-11-28)

- Added explicit `Role.RadioButton` semantics to custom single-choice cards in Study MCQ, Study numerical MCQ, multipart Exam, numerical Exam and standard Exam paths. Existing selected/correctness descriptions remain intact.
- Added `Role.Button`, attempt identity and expanded/collapsed state to expandable Exam-history rows.
- Added `verify_v32_accessibility_choice_roles.py` (10/10) to the Android CI static-verification step.
- Reconciled V3.1 numerical parser batches 9 and 10 into this V3.2 cumulative tree: precedence and scientific notation are retained with JUnit source and CI verifiers. Full V3 static inventory passed 46/46; standalone Kotlin parser smoke passed 14/14.
- No Android build, lint, JUnit, Room instrumentation, emulator, CI workflow run, APK or device test was performed. No schema, backup, app version, FSRS/scheduling, signing or blueprint changes.

## V3.2 Batch 29 — Numerical template editor accessibility (2026-11-28)

- Numerical template editor and seeded-preview titles are semantic headings; preview changes announce politely; Draft/Verified chips expose current status and the action they perform.
- Added `verify_v32_numerical_editor_accessibility.py` (8/8) and wired it into CI static verification. V3-specific verifier group passes 43/43.
- Android Gradle/Compose/KSP, lint, JUnit, Room instrumentation, emulator, CI, APK and device tests were not run.
- No schema/version/FSRS/scheduling/signing/original-blueprint changes.

## V3.2 Batch 28 — Library accessibility and touch-target consistency (2026-11-28)

- Library result counts now announce politely; question prompts are semantic headings; Edit/Delete actions have explicit names and 48dp targets; multi-select checkboxes expose selected state; loading errors and empty results are announced politely.
- Added `verify_v32_library_accessibility.py` (10/10) and wired it into CI static verification. Corrected a stale V3.1 integration verifier to reflect bounded Exam loading for Numerical + Image Occlusion; it passes 10/10.
- V3-specific static verifier group: 42/42 passed after correcting two stale V3.1 source assertions. Android Gradle/Compose/KSP, lint, JUnit, Room instrumentation, emulator, CI, APK and device tests were not run.
- No schema, backup, version, FSRS/scheduling, signing or original blueprint changes.

## Current implementation progress — 2026-11-27 (V3.2 Batch 24 — Study and practice accessibility)

- Added a spoken semantic description to plotted graph canvases, including point count, x/y ranges, and up to 40 explicit coordinates (with a count for any remainder), so the graph is not visual-only for TalkBack users.
- Promoted the Derivation Practice title and Numerical Practice title/question prompt to semantic headings. Derivation completion progress and correct/incorrect step feedback now announce politely; Numerical Practice loading status also announces politely. Existing Image Occlusion region descriptions and Numerical Practice answer feedback are preserved.
- Added a 16-check static accessibility source-contract verifier and wired it into Android CI static verification. The new verifier passed 16/16. No JUnit or Android tasks were run.
- No question/backup payload, Room schema, backup schema, app version/versionCode, FSRS/scheduling, signing, or original blueprint changes.

## Current implementation progress — 2026-11-27 (V3.2 Batch 23 — Advanced backup round-trip acceptance)

- Strengthened pre-transaction advanced backup validation: question-version numbers must be positive and unique per question, in addition to existing version-ID uniqueness and parent-question checks.
- Added a JUnit regression method for duplicate and invalid question-version numbers.
- Added a 13-check static acceptance verifier covering question-version export fields, Exam history `itemsJson` export, snapshot validation on import, validation-before-transaction ordering, and schema-15 compatibility; wired it into Android CI static verification.
- Export remains based on one Room transaction snapshot containing questions, advanced content, question versions, and Exam attempts. No backup JSON shape or schema change.
- JUnit source was not executed. Android build/lint/JUnit/Room instrumentation/emulator/CI/APK/device verification remains deferred to the agreed halfway checkpoint.
- Room schema 16, JSON backup schema 15, app 2.1.24/code 28, FSRS/scheduling, signing, and original blueprint remain unchanged.

## Current implementation progress — 2026-11-27 (V3.2 Batch 22 — Exam history backup snapshot integrity)

- Added a dedicated structural preflight for imported Exam attempt item snapshots. It rejects non-object entries, duplicate saved positions/question IDs, invalid or negative item point values, malformed multipart entries, duplicate multipart IDs, and invalid multipart point values.
- Wired validation into JSON backup import immediately after parsing each attempt's `itemsJson` and before the Room transaction. Older snapshots without optional identity/position fields remain accepted; backup schema remains 15.
- Added five JUnit source regression methods and a 13-check static source-contract verifier wired into Android CI static verification. Tests were not executed; Android build/lint/JUnit/Room/emulator/CI/APK/device verification remains deferred to the agreed halfway checkpoint.
- No export JSON shape, Room schema/migration, app version/versionCode, FSRS/scheduling, signing, or original blueprint changes.

# V3.2 Batch 21 — Advanced backup preflight integrity (2026-11-27)

- Added `BackupAdvancedIntegrityRules` to validate imported advanced records before opening the Room transaction. It rejects duplicate question/content-block/part/version IDs, orphaned content blocks/parts/question versions, and duplicate per-question content-block or multipart positions that would otherwise violate Room uniqueness constraints or be silently collapsed.
- Wired the preflight into JSON backup import after all advanced records and question-version snapshots have been parsed/validated, but before `database.withTransaction`; failures include a specific integrity reason and leave existing user data untouched.
- Added five focused JUnit source test methods covering valid records, duplicate question IDs, orphan references, duplicate advanced IDs/positions, and duplicate version IDs. Added `verify_v32_backup_advanced_integrity.py` (12 source-contract checks) to Android CI static verification.
- All eighteen V3.2 static verifiers pass **275/275 source-contract checks**. JUnit source is not executed. No Gradle/Compose build, lint, Room instrumentation, emulator, CI run, APK, or physical-device test was performed; keep these deferred to the agreed halfway checkpoint.
- No Room schema/migration (16), JSON backup schema (15), app version/versionCode (2.1.24/28), FSRS/scheduling, signing, or original StudyForge blueprint changes. Existing export shape and legacy schema acceptance remain unchanged.

---

# Development log — V3.2 Batch 19 (2026-11-27)

- Implemented `NumericalPracticeVariantRules` for stable queue/template/generation seeds and bounded distinct-variant retries.
- Fixed a learner trap after impossible regeneration by offering a next-equation recovery action. Corrected stale filtered-queue index display/navigation.
- Added three numerical practice JUnit source cases and `verify_v32_numerical_practice_regeneration.py` to the workflow static-verification stage.
- Added `QuestionTypeSwitchRules` to protect advanced authoring transitions and readable answer fallback; added five JUnit source cases and `verify_v32_question_type_switch_safety.py`.
- Full Android/JUnit/device verification intentionally deferred to the halfway checkpoint.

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

## V3.2 Batch 15 — 2026-11-27

Corrected Exam answered-state handling for Matching and Ordering without changing grading. A valid partial Matching assignment counts as answered; unknown/duplicate mappings do not. An untouched Ordering question no longer counts as answered merely because its initial sequence is rendered; a saved sequence does count, including one restored to its initial arrangement. Added JUnit source regressions and a 12-check CI static verifier. All eleven V3.2 verifiers pass 182/182. Android/JUnit execution remains deferred to the agreed halfway checkpoint. No schema/version/FSRS/scheduling/signing changes.

# V3.2 Batch 12 — Image Occlusion answer normalization (2026-11-27)

- Improved Image Occlusion label grading so accidental leading/trailing whitespace and repeated whitespace do not cause a correct diagram label to be marked incorrect.
- Kept label comparison case-sensitive to preserve meaningful scientific notation and abbreviations (for example, `DNA` versus `Dna`). Whitespace-only submissions remain UNANSWERED; authored region IDs must still match exactly, and extra/missing response keys remain incorrect.
- Applied the same normalization to per-region Study feedback and whole-question Study/Exam correctness, preventing feedback/scoring disagreement. The learner's original submitted text remains visible in feedback/history.
- Added JUnit source coverage for whitespace normalization, case sensitivity, and whitespace-only unanswered labels. Updated both Image Occlusion source-contract verifiers.
- All eight `verify_v32_*.py` scripts pass: **147/147 source-contract checks**. Kotlin JUnit source was not executed; this is not Android build/runtime verification.
- No database/backup schema, app version/versionCode, FSRS, scheduling, signing, or CI workflow behavior changed. Full Android verification remains deferred to the agreed halfway checkpoint.

## Current update — 2026-11-27 (V3.2 Batch 9 — Image Occlusion and Diagram Labelling)
- Added an Image Occlusion question type using existing question fields and content blocks: `optionsJson` stores region IDs and normalized image-relative rectangles (x/y/width/height percentages); `answer` stores the canonical region-ID→correct-label JSON map; an existing embedded IMAGE content block stores image bytes and accessible alt text.
- Added structured region authoring syntax (`id|x|y|width|height|correct label`), coordinate/ID/label bounds, diagram preview with numbered occlusion masks, and mandatory embedded image + alt text validation.
- Added reusable diagram renderer with rectangular masks positioned over the offline image; Study learners type labels for each numbered region, check the complete response, and then see the correct labels. Exam eligibility, response entry, exact grading, readable result review, and encoded history snapshots support the new format.
- Backup/version history already persist content blocks and existing question fields; JSON backup restore now validates region geometry, answer mapping, embedded image bytes, and alt text before the import transaction. No Room or backup schema migration.
- CSV/Anki TSV intentionally omit Image Occlusion because those portable text formats cannot carry embedded image media/geometry; export reports the omitted count and import explains that JSON backup is required.
- Added `ImageOcclusionRulesTest.kt` (not run) and `tools/verify_v32_image_occlusion.py` (20/20 source-contract checks). The complete V3.2 source verifier set passed locally.
- Android Gradle/Compose compilation, lint, JUnit, emulator, CI, APK and physical-device testing remain deferred until the agreed halfway checkpoint. Do not treat source checks as Android build/runtime evidence.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling or signing changes. Scoring is exact all-regions matching; no partial credit in this batch.

## 2026-11-27 — V3.1 Batch 7 CI failure follow-up

- Inspected GitHub Actions run 45899413233: all Python gates and Android lint passed; JUnit failed 2 of 169 tests, skipping emulator and APK steps.
- Fixed two confirmed numerical regressions: parsed response units were ignored by attempt grading, and binary floating-point ties-to-even caused an expected half-up decimal-format mismatch.
- Added unit suffix/conversion/override regression assertions. Formatting now uses `BigDecimal` with `RoundingMode.HALF_UP` and plain trimmed output.
- Focused gates passed: engine 11/11, integration 10/10, MCQ 11/11, exam-history 7/7, Study MCQ 10/10. Kotlin 1.9.0 compilation passed and a 7-assertion runtime harness passed.
- Full workflow rerun, Android JUnit, Room instrumentation, emulator, APK and device testing remain pending. No Room/backup schema, app version, FSRS, signing, or original plan changes.

## 2026-11-26 — V3.0 Batch 7: lazy rich-content hydration and scale diagnostics

- Removed root full-table rich-content block and multipart-part observers. Study loads only the active card's blocks; Exam loads parts only for the bounded active queue snapshot and waits for successful hydration before starting.
- Added bounded DAO hydration query and Android Room instrumentation test source.
- Added a synthetic SQLite 10k/50k benchmark and `EXPLAIN QUERY PLAN` diagnostics. Functional integrity/bounds checks pass. Host timings and full-scan findings are documented in `docs/archive/LEGACY_BATCH_RECORDS.md`; they are not device performance evidence.
- Added Batch 7 static verifier (9/9) and CI execution steps. Previous current V3/backup/release/source-integrity gates passed locally.
- Remaining: query-plan-driven index migration and collection paging optimization; Android/KSP/Compose build, JUnit, Room instrumentation, GitHub Actions, memory/frame/device profiling and V2 acceptance. No APK.
- App 2.1.24/code 28, Room 15, backup 15; FSRS/signing/original plan unchanged.

## 2026-11-26 — V3.0 Batch 5 Home and Progress core aggregates

- Added `HomeDashboardStats` and `ProgressCoreStats` Room projections; Home totals and Progress headline counts/accuracy windows now use database aggregates instead of recomputing those metrics from full lists in Compose.
- Added `dashboardAndProgressAggregatesAreComputedByRoom` instrumentation-test source and `tools/verify_v3_batch5_readiness.py`; CI and the V2 source-integrity gate require the new verifier.
- Local checks: Batch 5 static gate 10/10; Batch 4 11/11; Batch 3 7/7; Batch 2 readiness; Paging foundation; schema-15 backup; V2 source integrity; exact aggregate SQL smoke-tested in SQLite. Historical schema/release verifiers that hard-code old versions naturally fail against current 2.1.24/schema-15 source.
- Detailed Progress groupings, recent review prompt resolution, exam analytics/history, and remaining root full-list consumers are explicitly not migrated.
- Android Gradle/KSP, JUnit, Room instrumentation, CI, APK, signing and device validation remain unverified. No app/schema/backup version change; FSRS and original plan untouched.

---

## 2026-11-25 — saved-session safety follow-up (FSRS excluded)

- Fixed a rename collision in saved study-session editing: editing always resolves the original preset by stable ID; attempting to rename it to another preset's name now shows a visible conflict and disables Save rather than overwriting the other preset. New presets retain the existing behavior where saving with an existing name updates that preset.
- Added a confirmation dialog before deleting a saved session. Confirming deletion clears the active selection when that preset was in use; cancelling leaves it intact.
- Added `StudySessionPresetRules` and four focused JUnit regression cases for rename collisions, unchanged names, create-by-existing-name behavior, and stale edit IDs. Extended `tools/verify_session_preset_edit.py` and the source-integrity gate.
- FSRS source/tests and `StudyForge_Plan.txt` remain untouched. App remains 2.1.24/versionCode 28, Room schema 15, JSON backup schema 15; no migration, release, or signing changes. Android Gradle/JUnit/Compose runtime still requires CI/device verification.

## 2026-11-25 continued V2 preparation — bulk Library tags (no release bump)
- Corrected stale multipart-editor helper text: multipart exam scoring and post-submission point adjustments are already connected; the editor no longer claims otherwise.

- Added bulk Add tag / Remove tag actions to Library multi-select. The operation affects only the currently visible selected questions.
- Tag additions create/update the normalized tag catalogue entry. A comma is rejected because question tags are currently stored as comma-separated text and a comma would split one requested tag into multiple tags.
- Changed questions receive a pre-change content snapshot in question version history, and tag updates run in one Room transaction. Unchanged questions do not receive redundant versions.
- Added `TagText.add` regression cases and `tools/verify_bulk_tagging.py`; wired the verifier into GitHub Actions and the current source-integrity gate.
- Six standalone Kotlin tag-rule assertions and current static/release/backup/SQLite migration checks passed locally. Android JUnit and full app runtime remain unverified.
- FSRS code and tests were not touched. No version, Room/JSON schema, migration, signing or original blueprint change.

# 2026-11-25 — StudyForge 2.1.24 V2 preparation continuation

- Reopened the exact `StudyForge-2.1.24-continued-audit.zip` source package and reviewed its handoff, current audit, implementation matrix, roadmap, build workflow, Gradle config, scheduler, tests and Room migrations before editing.
- Found a real CI mismatch: `.github/workflows/android-apk.yml` still called `verify_release_2_1_23.py` even though the current app and artifacts are 2.1.24. Corrected it to call `verify_release_2_1_24.py`.
- Added `tools/verify_v2_source_integrity.py` and wired it into CI. It statically checks app/versionCode, Room schema and registered migrations 1→2 through 14→15, JSON export/import schema 15/1–15, current release verifier, migration smoke-check workflow steps, artifact names and signing-secret/alias contract. It explicitly identifies itself as static validation, not runtime testing.
- Added a same-day Hard short-term FSRS-6 regression case to `Fsrs6ReferenceInvariantTest.kt`; expected behavior is no reduction below the prior stability for this fixture.
- Local execution passed: `verify_release_2_1_24.py`, `verify_v2_source_integrity.py`, SQLite migration checks 7→8 through 14→15, and `verify_backup_schema_15.py`.
- The Android Gradle/JUnit suite, Room runtime migration, app-level backup/restore, GitHub Actions, signed release APK and physical device were not available/used here and remain unverified.
- Original `StudyForge_Plan.txt` was not edited. Room and backup schema remain 15. App version remains 2.1.24 / versionCode 28; no APK release is claimed.

---

## 2026-11-24 — StudyForge 2.1.21 implementation

- Started from the verified 2.1.20 self-contained ZIP and retained Room schema 15 / JSON backup schema 15; no data-model migration was needed.
- Implemented a recursive, stable-ID-aware comparison of stored question snapshots against current content, including metadata, rich-content blocks, multipart parts and collection membership.
- Added before/current values in the version-history UI, bounded display output, and size-only summaries for embedded image payloads.
- Added focused QuestionVersionRules JVM tests and a release consistency checker; configured a JVM JSON implementation for tests.
- No actor identity was fabricated. Current version history has timestamps and version numbers but no authenticated user identity.
- Full Android build/JUnit, Room runtime, JSON round-trip, CI, signing and device verification remain pending.

---

# StudyForge 2.1.19 — 2026-11-24

- Started from the exact 2.1.18 self-contained ZIP and inspected its handoff, original plan, source tree, Room entities/DAO/migrations, backup/import/export, editor, study screens, tests and workflow.
- Added question provenance fields `sourceTitle` and `sourceDetail` with an additive Room migration 12→13; old questions receive empty values and retain all prior content. Added editor fields, search inclusion and study-card display.
- Extended CSV columns to include provenance. JSON schema 13 exports/imports provenance; older schema imports remain supported. Version snapshots include and restore provenance while continuing to preserve live scheduler/review state.
- Added preview-first CSV/Anki TSV import. The preview classifies new rows, stable-ID updates, duplicates and invalid rows; duplicate IDs/content are skipped, and malformed/unsupported rows receive row-numbered diagnostics. Import is only committed after the user confirms.
- Added tests for duplicate detection, invalid rows, stable-ID updates, Anki duplicates and source-field CSV/search behavior. Added exact SQLite migration 12→13, schema-13 backup and release source checks.
- Preserved the original `StudyForge_Plan.txt`, package/application ID, fixed signing alias and external signing-secret contract. No signing key or credentials were accessed or packaged.
- Local verification actually executed: SQLite migration scripts 7→8, 8→9, 9→10, 10→11, 11→12 and 12→13 all passed; schema-13 backup check and release source check passed; standalone Kotlin interchange harness passed 10 assertions. Parser-only scan found no syntax diagnostics but had 7,736 dependency-related diagnostics and is not a full compile.
- Full Android build/JUnit, Room runtime, backup round-trip, CI, signed APK and device acceptance remain pending.

---

# StudyForge 2.1.18 — 2026-11-24

- Started from the exact 2.1.16 self-contained ZIP, re-read its handoff and original `StudyForge_Plan.txt`, and audited the current Room schema, backup code, editor, study/exam screens, library, and workflow before changing source.
- Added CSV question import/export and Anki-compatible TSV import/export for simple fields; documented that JSON remains the only complete backup format.
- Added True/False, exact-match Numerical and Cloze authoring/study paths, including timed-exam support for True/False and Numerical questions.
- Added multi-select bulk status/difficulty changes, manual due-date controls and scheduler reset that retains lifetime counters/review logs.
- Added collection-aware saved study sessions with collection deletion cleanup and schema-11 backup compatibility.
- Added persistent question-version snapshots, history/restore UI and schema-12 backup support. Version restoration intentionally restores content/collections only and preserves current scheduling/review state.
- Improved multi-line heading/bullet formatting, added underline/highlight rendering and expanded question status selection. Question edits, bulk metadata changes and CSV/JSON imports snapshot previous content before replacing it; restoring a version also snapshots the current state so it can be undone. Added focused tests for interchange, cloze, manual scheduling, collection filters and formatting.
- Added additive Room migrations 10→11 and 11→12; no existing table is rebuilt. Original `StudyForge_Plan.txt` was preserved unchanged.
- Local checks: SQLite migrations 7→8 through 11→12, schema-12 backup checks, release source check, standalone Kotlin helpers and session filter harness passed. A parser-only scan had no syntax diagnostics but is not a full compile.
- Full Android build/JUnit, Room runtime, backup round-trip, CI, signing and device acceptance remain pending; no APK build is claimed.

---

# StudyForge 2.1.9 — 2026-11-23

- Uploaded `StudyForge-v2.1.8-self-contained-handoff.zip` was extracted and its handoff instructions followed. Audited the existing content-block entity, Room schema 8, backup import/export, editor, study-card renderer and workflow before modifying code.
- Confirmed schema-8 `QuestionContentBlockEntity` already has `mediaBase64`, `mediaMimeType` and `altText`, and JSON export/import already preserves those fields. Reused existing storage; no migration or backup schema change.
- Added Android OpenDocument image selection to IMAGE content blocks. The app reads the selected image immediately, validates image MIME type, caps the original bytes at 1.5 MB and stores Base64 bytes plus MIME type and alt text.
- Added offline image bitmap rendering to the editor preview and study card.
- Added TABLE block editing and preview (pipe-delimited cells, newline rows; bounded preview 30×8).
- Added GRAPH block editing and preview (numeric x,y pairs; comma/semicolon/tab separators; connected point plot capped at 200 points).
- Added pure `ContentBlockParsing` helper and five JUnit test cases. Test execution is pending because Gradle/Android SDK are unavailable.
- Updated version to 2.1.9 / versionCode 14 and workflow artifact labels. Room remains 8; JSON backup remains 8.
- Original `StudyForge_Plan.txt` was not modified. Full Android build, CI, backup round-trip and device verification are not claimed.

---

# StudyForge 2.1.8 — 2026-11-23

- Uploaded source ZIP `StudyForge-v2.1.7-self-contained-handoff.zip` was inspected before editing. Read the handoff, plan, implementation matrix, roadmap, changelog, development/build logs, README, signing setup, third-party notices, Room entities/DAO/migrations, Compose editor/study screens, backup code and workflow.
- Source-vs-plan audit confirmed that 2.1.7 added schema-8 data/backup foundations only. The existing `question_content_blocks`, `question_parts`, and `study_session_presets` tables were not yet connected to complete UI workflows.
- Added DAO Flow observers for content blocks and question parts without changing Room schema.
- Added editor UI for ordered TEXT, HEADING, LIST and LATEX content blocks, including create/edit/reorder/delete. Added study-card rendering for those block types.
- Added multipart part authoring for prompt, answer, explanation and positive point values. This is authoring only; multipart exam navigation and weighted partial-credit grading remain outstanding.
- Added saved study-session preset save/apply/delete UI. Current UI captures mode, selected topic and question limit; full criteria controls remain outstanding.
- Added `QuestionAuthoringRules` for validation and normalization, plus `StudySessionRules` for deterministic preset filtering. Added unit test source for both helpers.
- No Room migration or JSON backup schema change was required. App version advanced to 2.1.8 / versionCode 13; workflow artifact labels updated. Existing signing alias/secrets contract preserved.
- Original `StudyForge_Plan.txt` preserved byte-for-byte.
- Verification performed in this environment: ZIP source extraction; static source wiring/metadata consistency checks; balanced delimiter checks on edited Kotlin files; project plan hash comparison; package manifest/checksum checks to be recorded in `BUILD_STATUS.md`.
- Not available: Gradle executable, Kotlin compiler, Android SDK. Therefore no full Kotlin/Compose compile, Android JUnit, Room runtime, backup round-trip, GitHub Actions, signed APK or device test is claimed.

# StudyForge 2.1.7 — 2026-11-23

- Started from the exact 2.1.6 self-contained ZIP and audited its current database, backup code and status documents.
- Added `QuestionContentBlockEntity` for ordered portable rich-content records, `QuestionPartEntity` for multipart structure and weighted point values, and `StudySessionPresetEntity` for reusable study selection criteria.
- Added DAO APIs and additive Room migration 7→8. Child content/parts cascade with their question; no existing question/review tables are rebuilt.
- Added JSON schema-8 export/import for all three data models, retaining schema 1–7 import compatibility and bounding imported text/media payload sizes.
- Bumped app version to 2.1.7 / versionCode 12 and Room schema to 8. Updated the current handoff, roadmap, status, README, file guide, changelog and build record.
- `tools/verify_migration_7_8.py` extracted the exact migration SQL from source and passed 7 SQLite checks with foreign keys enabled. Full Android build and runtime verification unavailable: no Gradle wrapper or installed Gradle executable is present in the working environment.
- Explicitly recorded that rich editor UI, multipart exam grading and custom-session UI are still not implemented; this release is a data/backup foundation only. Original `StudyForge_Plan.txt` preserved unchanged.

---

## StudyForge 2.1.6 — 2026-11-23

- Audited the 2.1.5 tag storage and backup paths. Existing question tags are comma-separated strings; kept that representation for compatibility while adding a normalized tag catalogue for management.
- Added `TagEntity`, a unique case-sensitive name index (IDs are normalized lowercase), DAO methods and Room migration 6→7.
- Added tag catalogue synchronization from current question tags. Added Library tag manager actions to create, rename and delete. Rename/delete traverse the current question set and write changed tag strings inside `database.withTransaction`; comparisons are exact and case-insensitive.
- Added `TagText` pure Kotlin helpers for parsing, deduplication, rename, removal and discovery, with five JUnit test cases.
- JSON backup schema 7 exports/imports the tag catalogue. Import still accepts schemas 1–6; older imports leave existing tag catalogue entries intact while imported question tags are discovered through the question Flow.
- Bumped app version to 2.1.6 / versionCode 11, Room schema 7, and aligned debug/release workflow artifact names. Preserved signing alias and secrets contract; no private key included.
- Verification performed: standalone Kotlin harness passed 5/5 tag-helper checks; exact migration 6→7 SQL passed a SQLite smoke test preserving representative legacy rows and enforcing the tag-name unique index; schema-7 backup example JSON parsed successfully. Full Android build, Android JUnit, Room runtime migration, backup round-trip, GitHub Actions, signed APK and device test are pending.

# StudyForge Development Log

## StudyForge 2.1.5 — 2026-11-23

- Inspected the complete 2.1.4 self-contained ZIP before editing, including the active handoff, source, Room schema/migrations, JSON import/export, workflow, test sources, and current roadmap/status. Preserved the original `StudyForge_Plan.txt` unchanged.
- Added a persisted `SavedFilterPresetEntity` containing every current library-filter field and created DAO flow/read/upsert/delete operations.
- Added Library UI to save the current criteria, apply saved presets, update by case-insensitive existing name, and manage/delete with confirmation.
- Added Room migration 5→6 to create a preset table and collection index. The optional collection foreign key uses `ON DELETE SET NULL` so deleting a collection does not delete the preset.
- Upgraded JSON backups to schema 6. Export includes presets; import accepts schema 1–6 and only imports presets from schema 6. Older schema imports leave existing local presets untouched. Imported collection references are validated against the merged collection set.
- Added `SavedFilterPresetTest` source for full criteria round-trip, defaults, trimmed names, and stable identity/timestamps when updating.
- Bumped app to 2.1.5 / versionCode 10 and aligned GitHub Actions artifact labels. Kept the fixed `studyforge-release` alias and the same three signing secrets; no private key is included.
- Local check results: the actual data-layer sources compiled against lightweight Android/Room/Flow stubs; a mapper harness passed 5 checks; SQLite migration 5→6 smoke test passed 5 checks; backup example JSON parsed with all preset fields. The UI source parser scan found no Kotlin syntax diagnostics, but used no Android/Compose classpath.
- Verification boundary: these are focused local checks only. Full Android Gradle/KSP/JUnit/Room runtime, GitHub Actions, signed APK and device update remain pending.


## StudyForge 2.1.4 — 2026-11-23

- Inspected the full 2.1.3 source ZIP, current Room/backup schema, scheduler, UI settings, build workflow, roadmap, and new-chat handoff before editing.
- Found that 2.1.3 stored multi-step delay strings but only scheduled the first valid delay. Implemented sequential Learning/Relearning states and a persistent step index.
- Defined behavior: Again starts/restarts the applicable sequence; Hard repeats the current step; Good advances; Easy or the final Good graduates; a failure on a Review card increments lapse count once and enters Relearning.
- Added the current step cue in the study view and labels Learning/Relearning entries distinctly in review logs.
- Added Room migration 4→5 and backup schema 5. Older schema imports retain an existing step index for matching questions.
- Updated app version, artifact names, README, plan, roadmap, status matrix, file guide, changelog, build status, and handoff. Original `StudyForge_Plan.txt` remains unchanged.
- Compiled the real scheduler source with lightweight test stubs and ran a standalone Kotlin smoke harness: 22 assertions passed.
- Full Android Gradle/JUnit build and CI are unavailable in this environment; runtime Room tests, backup round-trip, signing, and device update remain pending.

## StudyForge 2.1.3 feature release — 2026-11-23

- Inspected the complete 2.1.2 ZIP, original `StudyForge_Plan.txt`, implementation matrix, roadmap, handoff, source, database schema, backup importer/exporter, and GitHub workflow.
- Added question editorial difficulty and exam/syllabus metadata; distinguished the categorical field from FSRS numeric memory difficulty.
- Added additive Room migration 3→4 and JSON backup schema 4. Older schema 1–3 merges retain existing FSRS state and new metadata for matching IDs when the old backup does not contain those fields.
- Added Markdown formatting starter toolbars in prompt, answer, and explanation fields. These are append-at-end shortcuts, not a full selection-aware block editor.
- Extracted library predicates to `QuestionLibraryFilter` and added difficulty, exam, and performance filtering with unit tests.
- Added timed MCQ exam navigation chips and a difficulty-based score summary.
- Kept the existing FSRS scheduler, 2.1.2 capabilities, fixed signing alias, private key identity, and original five-version requirements.
- Updated app version to 2.1.3 / versionCode 8 and CI artifact names.
- Verification boundary: no Android SDK/Gradle build or connected GitHub Actions run was available in this environment. Unit tests, Room runtime migration, backup round-trip, signed APK, and on-device UI behavior remain unverified.


## StudyForge 2.1.2 — V1/V2 feature implementation — 2026-11-23

- Used the full uploaded project ZIP and `HANDOFF_FOR_NEW_CHAT.md` as the working source of truth; preserved the original five-version plan.
- Implemented FSRS-6 scheduling source with the published 21 default parameters, stability/difficulty storage, whole local study-day elapsed intervals, retrievability and retention-target interval calculation. Legacy interval/ease data is retained and safely used to seed an unconverted card's first FSRS review.
- Added Room database version 3 and migration 2→3 for FSRS columns and `study_settings`; no destructive migration was added.
- Added a settings screen and persisted user-selected desired retention, max interval, daily new/review caps, order, retry delay, exam count/duration, and randomization.
- Expanded study modes to Due, All, Practice, Random, Ordered, Topic, Weakest, and a basic answer-then-explanation Step-by-step flow. Practice does not update scheduler/review history.
- Added configurable timed MCQ exam behavior, mark-for-review, submit confirmation and result review.
- Added type/status/subject/chapter/topic/tag/collection filters and broader search.
- Integrated native offline LaTeX rendering for the saved equation field and Markdown-like content previews; full structured rich-content editor remains unfinished.
- Updated JSON backup to schema 3 with FSRS state and settings; schema 1/2 remain accepted. Importing an older schema preserves already-stored FSRS memory state for matching current question IDs and leaves current settings unchanged if absent in that backup.
- Updated scheduler test source for FSRS initial states, lapse/relearning delays, retention/max-interval behaviour, retrievability, the 90% stability point, and whole local study-day handling. A standalone Kotlin smoke test of the scheduler passed; a SQLite smoke test executed the 2→3 migration SQL against a populated test table and confirmed existing row preservation/settings-table creation; and the schema-3 example JSON parsed successfully. The JUnit suite, Room runtime migration, and Android build were not run because this environment lacks Gradle and Android SDK. GitHub Actions build, Room runtime migration, official FSRS vector comparison, signed APK and device testing remain pending.
- Added separate RaTeX MIT-code and KaTeX-font SIL Open Font License 1.1 notices, with the font attribution and full OFL text.
- Kept the same release-signing alias workflow (`studyforge-release`) and do not regenerate or bundle the private keystore.
- Updated `CHANGELOG.md`, `ROADMAP.md`, `BUILD_STATUS.md`, `IMPLEMENTATION_STATUS.md`, `README.md`, `PROJECT_PLAN.md`, `README.md`, and this handoff file. Previous entries were retained.


## 2.1.1 signing workflow patch — 2026-11-23

- Inspected the supplied 2.1.0 ZIP and followed its `HANDOFF_FOR_NEW_CHAT.md` instructions.
- Investigated the reported GitHub Actions failure: `:app:packageRelease` could not find the alias value passed from `SIGNING_KEY_ALIAS`; the log rendered the requested alias as replacement characters.
- Removed reliance on the `SIGNING_KEY_ALIAS` GitHub secret because the documented alias is a non-secret constant: `studyforge-release`.
- Added a `keytool` preflight validation before Gradle release packaging, with a targeted diagnostic on mismatch.
- Updated app version to 2.1.1 / versionCode 6 and aligned artifact names.
- Kept the Room database at version 2, JSON backup schema at version 2, and preserved the original product plan and all previous release records.
- Verification boundary: source/workflow edits only. No Android Gradle executable/SDK or actual GitHub Actions run was available here; CI, APK signature, and phone installation remain unverified.


This log is append-only in spirit: new dated entries are added at the top; historical release notes are retained.

## 2.1.0 signing and release workflow — 2026-11-23

- Audited the complete 2.0.1 handoff ZIP before editing. Preserved the original `StudyForge_Plan.txt` and the existing source, database version 2, and JSON backup schema version 2.
- Bumped Android metadata to version 2.1.0 / versionCode 5.
- Added a release signing configuration sourced only from CI environment variables.
- Updated GitHub Actions to run unit tests, build the debug APK, and conditionally build/upload a release APK if signing secrets are configured. The temporary keystore is removed from the runner at job end.
- Added `SIGNING_SETUP.md` and updated README, file guide, plan, roadmap, implementation status, changelog, build status, and this handoff.
- Created a private signing keystore separately from the source package. The `.jks`, Base64 encoding, and private credentials file are not included in the source ZIP and must never be committed to GitHub.
- No Room schema migration was made; existing question IDs, collections, review logs, database version 2, and JSON schema version 2 are unchanged by this source update.
- FSRS, configurable review/exam settings, offline LaTeX rendering, and the full filter/rich-editor requirements remain open. They were not silently removed or described as completed.
- Verification boundary: no Android SDK/Gradle build was available in this environment. No CI, APK signature, or physical-device update test has yet been confirmed.

## Historical source snapshot — 2.1.0 (retained)

**Date:** 2026-11-23
**App versionCode:** 5
**Room database version:** 2
**JSON backup schema:** 2
**Release status:** Source package and project handoff docs prepared. Successful CI build not yet evidenced in the supplied material.

### Project documentation and handoff package — 2026-11-23

- Added the original user-supplied `StudyForge_Plan.txt` to the source project so the product blueprint travels with the code.
- Added `PROJECT_PLAN.md` with the approved five-major-version release structure and current project decisions.
- Added `IMPLEMENTATION_STATUS.md` to distinguish source implementation from incomplete requirements and verified build/device behavior.
- Reworked `ROADMAP.md` so it follows the approved Version 1–5 structure and records the incomplete Version 1/2 requirements.
- Added `HANDOFF_FOR_NEW_CHAT.md` with a copy-paste prompt for continuing development in a fresh ChatGPT conversation.
- Updated README and build-status records to identify the documentation bundle and the verification boundary.
- No Kotlin/Gradle application implementation was changed in this documentation-only package update. App version remains 2.0.1 / versionCode 4.

### Static audit findings

- `StudyDatabase.kt` contains the corrected import `androidx.room.migration.Migration` and the Room 1-to-2 migration.
- `ReviewScheduler.kt` is explicitly SM-2-inspired; it is not FSRS. The five-version plan calls for FSRS, so Version 2.0 remains incomplete.
- LaTeX is stored and previewed as source text; a MathJax/KaTeX equation renderer was not found.
- The question editor is a basic form, not yet the full structured content-block editor.
- Library search is present; current filter UI is limited to question type.
- Exam mode is MCQ-only, up to 10 questions, with a fixed 15-minute duration.
- Basic review logs, mistake categories, and progress summaries exist.
- Dynamic numerical templates, AI generation/publishing, and cloud sync are not present in this source package.

### Verification boundary

- Static source inspection was completed for the supplied ZIP.
- Four scheduler unit test methods are present in `app/src/test`.
- This environment did not have a configured Android SDK or Gradle executable, so no Android Gradle test/build was run during this package update.
- The latest supplied failure log was from the previous 2.0.0 workflow run and reported unresolved `Migration`. The 2.0.1 source has the corrected import, but no succeeding 2.0.1 GitHub Actions result was supplied.
- Do not mark 2.0.1 CI-verified until the GitHub Actions unit-test and APK-build jobs complete successfully. Device installation/update also remains unverified.

## 2.0.1 patch — 2026-11-23 (source history)

- Corrected `StudyDatabase.kt` to import `androidx.room.migration.Migration`.
- Set app metadata to version 2.0.1 (versionCode 4).
- Updated GitHub Actions artifact naming and README instructions.
- The exact prior unresolved-import source error is corrected in the provided file; full CI compilation remains pending evidence.

## 2.0.0 — 2026-11-23 (source history)

- Added due/all/practice/exam modes, Again/Hard/Good/Easy review ratings, review logs, mistake categories, basic analytics, and JSON schema v2 scheduling/history support.
- Added Room migration from database version 1 to 2.
- Added scheduler unit tests and wired unit tests into GitHub Actions before APK assembly.
- Scheduler is SM-2-inspired, not FSRS; exam is limited; LaTeX rendering remains outstanding.

## 1.0.1 — 2026-11-22 (source history)

- Corrected Compose BOM dependency declaration by placing `platform(...)` inside the Gradle `dependencies` block.
- Set app metadata to version 1.0.1 (versionCode 2).

## 1.0.0 — 2026-11-21 (source history)

- Initial local question-library foundation with flashcards, MCQs, collections, JSON backup/restore, basic study UI, and GitHub Actions APK workflow.

## Ongoing development rules

- Keep the five-major-version plan as the roadmap authority unless the user explicitly changes it.
- Check source code against the plan; never infer completion from a changelog entry alone.
- Preserve database data and backward-compatible imports where feasible.
- Append new release entries and keep previous history.
- Record build/test/device verification honestly.


## 2026-11-23 — StudyForge 2.1.10

- Audited uploaded 2.1.9 handoff and source before editing. Confirmed app 2.1.9/code 14, Room 8, JSON schema 8 and existing persisted multipart `question_parts`.
- Implemented multipart exam eligibility and part-by-part answer entry. Parts with options render selectable options; other parts accept short text.
- Implemented deterministic weighted score aggregation and results review. Matching is trimmed, whitespace-collapsed and case-insensitive exact text. Each part earns its configured points or zero.
- Preserved existing standard MCQ exam flow and review recording behavior.
- Added five focused multipart scoring JUnit test cases.
- No Room/backup schema change; no destructive migration.
- Updated version to 2.1.10 / versionCode 15 and CI artifact labels.
- Full Android Gradle/Compose/KSP build and official JUnit task are not available here; CI, signing, backup round-trip and device checks remain pending.


## 2026-11-23 — StudyForge 2.1.11

- Started from the uploaded 2.1.10 source ZIP and followed its handoff. Inspected Room models/migrations, backup import/export, session screen, multipart exam rules, derivation/content-block UI, FSRS scheduler, workflow and project records.
- Extended saved study-session criteria with question type, status and performance; exposed existing subject/chapter/topic/tag/difficulty/exam fields in the save dialog; included Exam as a supported mode and passed filtered questions into the exam screen.
- Added DERIVATION content block authoring. Each line stores title, LaTeX equation and explanation separated by pipes. Added validation and a stepwise reveal component used by the editor and study card.
- Added accepted text alternatives and absolute/relative tolerance to multipart grading. Added Room migration 8→9 and schema-9 backup serialization/import.
- Expanded recorded-data analytics: 7-day review count, distinct active review days, exam response count/accuracy and chapter mistake aggregation.
- Added FSRS-6 invariant tests for retrievability at stability, published Good initial stability and 90% interval behavior. These do not claim full official vector parity.
- Added migration/backup smoke scripts. Original `StudyForge_Plan.txt` preserved unchanged.

### Verification performed

- Kotlin helper harness passed: tolerance, accepted alternatives, derivation parser/validation and full saved-session criteria filtering.
- SQLite migration 7→8: 7 checks passed.
- SQLite migration 8→9: row preservation/defaults/new field updates passed.
- Schema-9 JSON example parses and static optional-field check passes.
- Kotlin parser-only scan found no syntax diagnostics; this does not establish full compilation.

### Outstanding verification and scope

- Full Gradle/Android/Compose/KSP/JUnit build, Room runtime migration, backup round-trip, CI, signed APK and device testing are pending.
- FSRS upstream golden vectors remain pending.
- Manual examiner marking and within-part partial credit remain pending.
- Exam analytics currently aggregate per-question review logs rather than persisted whole-exam attempts.


## 2026-11-23 — StudyForge 2.1.12 CI compile-error fixes

- Started from the uploaded `StudyForge-v2.1.11-self-contained-handoff.zip` and followed its `HANDOFF_FOR_NEW_CHAT.md`.
- Reproduced the exact source locations from the user's GitHub Actions log.
- `StudyContent.kt`: removed the second duplicate `androidx.compose.ui.text.font.FontWeight` import.
- `StudyForgeApp.kt`: moved `var error by remember { mutableStateOf<String?>(null) }` above the image-picker callback, so `.onFailure` assigns to the declared state.
- Advanced app version to 2.1.12 / versionCode 17 and updated workflow artifact names. Room schema 9 and JSON backup schema 9 remain unchanged.
- Original `StudyForge_Plan.txt` was not edited. Existing signing workflow and alias remain unchanged.
- Static assertions confirmed exactly one `FontWeight` import and that the error state declaration precedes the image picker callback.
- Full Gradle/Android build and JUnit execution could not be run here; GitHub Actions and device verification remain pending.


## 2026-11-23 — StudyForge 2.1.13 unit-test fixture correction

- Inspected the user's `StudyForge-Unit-Test-Reports.zip` rather than guessing from the Gradle summary.
- Report totals: 55 tests across 10 test classes; 54 passed and 1 failed.
- Sole failure: `TagTextTest.renameAvoidsDuplicateNames`, line 16. Expected `Physics, MDCAT`, actual `Physics`; test input was `Physics, Chemistry`, so `MDCAT` was not present to preserve.
- Corrected the test input to `Physics, Chemistry, MDCAT`. Kept production `TagText.rename` unchanged because its behavior was consistent with the supplied input.
- Bumped app to 2.1.13 / versionCode 18; Room and JSON schemas remain 9. Updated workflow artifact names and release docs.
- Full Gradle/JUnit rerun, CI, signed APK and device verification remain pending.


## 2026-11-24 — StudyForge 2.1.14 manual multipart marking

- Audited the uploaded 2.1.13 ZIP against the handoff, original plan, current implementation matrix, Room source, backup import/export and CI workflow.
- Corrected current-version metadata in PROJECT_PLAN.md (2.1.13/versionCode 18 had been contradicted by a stale versionCode 17 header); preserved the historical 2.1.10 snapshot as history.
- Implemented manual examiner-awarded points per multipart part on the results screen. Awards are finite and clamped to [0, part maximum]. Automatic grading remains the default.
- Exam review logs are now recorded only after the final grading action, using the adjusted total.
- Added unit test source for manual award override, clamping and invalid award fallback.
- Advanced app to 2.1.14/versionCode 19; Room and JSON backup schemas remain 9. Updated workflow artifact labels.
- A standalone Kotlin harness compiled the pure multipart grading helper against a minimal entity stub and passed its manual-award, bounds and aggregation assertions. The Gradle/JUnit suite could not be run because Gradle is not installed and the source ZIP has no wrapper. No GitHub Actions run, signed APK validation or Android-device test was performed in this environment.


## 2026-11-24 — StudyForge 2.1.15 implementation

- Audited the uploaded 2.1.14 source ZIP and handoff before editing. Existing Room schema 9 and JSON backup schema 9 were the source baseline.
- Added `ExamAttemptEntity` and DAO observation/upsert methods; Room migration 9→10 creates an indexed attempt-history table. It deliberately has no question foreign key so completed attempt snapshots survive question deletion.
- Timed exam submission now persists an attempt snapshot with stable question IDs, question metadata, user responses, correct-answer snapshots, per-part automatic/manual awarded points, possible points, marked/answered state, duration and weighted total. Existing review-log creation still occurs after the final grading action.
- Progress UI now reports saved attempt count, average/best percentage, and recent attempt history.
- JSON backup advances to schema 10, includes `examAttempts`, accepts legacy schemas 1–9, and upserts attempts only when present. It never deletes pre-existing attempts when an older backup is imported.
- Added `ExamAttemptRulesTest`, SQLite migration 9→10 and schema-10 backup checks; wired the Python checks into GitHub Actions.
- Local checks: migration 7→8 (7 checks), migration 8→9, migration 9→10, and schema-10 backup fixture all passed. Full Android build/test and device checks were not available/performed.


## 2026-11-24 — StudyForge 2.1.16 editor and analytics improvements

- Started from the supplied 2.1.15 source package and preserved its original five-version blueprint, app ID, signing workflow, Room schema 10, JSON schema 10, migrations 1→2 through 9→10, and backup compatibility.
- Implemented selection-aware Markdown formatting for Bold, Italic, Heading, Bullet and Code. It wraps selected text or inserts a placeholder with the inner text selected when the cursor has no selection. Wired the component into question prompt, answer, explanation, and multipart prompt/answer/explanation and plain-text/heading/list content-block authoring.
- Added pure Kotlin formatting regression test source for selected text, empty selection, heading insertion, bullet removal and reversed selection. A standalone kotlinc harness executed five matching assertions successfully.
- Expanded exam analytics with median score, score-band distribution, and latest-five vs previous-five trend; trend is suppressed until ten attempts exist. Non-finite imported percentages are normalized to zero before aggregation. Added JUnit test source for these calculations.
- Expanded FSRS-6 same-day checks for the short-term update equation for Good, Easy and Again ratings. These are equation-based checks, not upstream end-to-end golden vectors.
- Advanced app metadata to 2.1.16 / versionCode 21 and updated workflow artifact labels. No Room or JSON schema change was needed.
- Full Android Gradle/Compose/KSP compilation and JUnit, Room runtime migration, Android backup/restore round-trip, GitHub Actions, signed release/certificate continuity and device installation remain unverified. The existing private signing key was not accessed or changed.


## 2026-11-24 — StudyForge 2.1.20 implementation

- Started from the 2.1.19 self-contained source ZIP. Preserved original `StudyForge_Plan.txt`, existing app identity and signing contract.
- Added independent source-title/source-reference and created/modified date-range filters. Date boundaries are inclusive and use local `yyyy-MM-dd` calendar dates. Saved presets and JSON backups retain all six new criteria fields.
- Added additive Room migration 13→14 for source filters and 14→15 for four date boundaries; existing presets receive empty defaults.
- Added core-field change summaries in question version history. This is not a line-level diff or full audit attribution.
- Added question-type accuracy analytics based on scored review logs; unscored logs are excluded and deleted-question logs remain visible in their own category.
- Added filter, preset, question-type analytics tests plus SQLite migration and static backup/release verification scripts.
- Advanced app to 2.1.20/versionCode 24, Room schema 15 and JSON schema 15; updated workflow artifact names and validation steps.
- Android Gradle compilation/JUnit, Room runtime, full backup round-trip, CI, signing/certificate continuity and device acceptance have not been performed.


## 2026-11-24 — StudyForge 2.1.22 first-review Learning correction

- Started from the uploaded `StudyForge-v2.1.21-self-contained-handoff.zip`; read the complete handoff and inspected the current project plan, original blueprint, implementation matrix, roadmap, build records, Kotlin source, Room entities/DAO/migrations, tests, backup import/export, manifest and GitHub Actions workflow.
- Confirmed app 2.1.21/versionCode 25, Room schema 15, JSON backup schema 15, registered migrations 1→2 through 14→15, and backup imports 1–15. Confirmed the ZIP contains no Gradle wrapper and this environment has no Gradle executable.
- Source audit found a first-review state-transition gap: Good on a new card bypassed the configured next Learning step, and Hard on a new card graduated directly to Review. Corrected Good to advance to step 1 when a second step exists and Hard to enter Learning at step 0. Easy and final Good still graduate.
- Preserved the explicit StudyForge policy that Hard repeats the current step; this release does not claim full upstream scheduler-policy parity. Upstream state-transition documentation was consulted for New/Learning Good and Hard behavior.
- Added JUnit test source for the new Good and Hard transitions. A standalone `kotlinc` harness compiled the scheduler core with Android Room wiring excluded and passed four assertions (new Good, new Hard, new Easy, one-step Good graduation). Android JUnit has not been run.
- Advanced app metadata to 2.1.22/versionCode 26 and updated workflow artifact labels. Room and JSON backup remain schema 15; no migration or backup-format change.
- Corrected stale current-version metadata in `PROJECT_PLAN.md` and the audit basis in `IMPLEMENTATION_STATUS.md`; updated release records and handoff. Original `StudyForge_Plan.txt` was not modified.
- Local Python checks passed for migrations 7→8 through 14→15, schema-15 backup export/import static checks and the 2.1.22 source consistency check. No Gradle build, Android JUnit, Room runtime, app backup/restore round-trip, GitHub Actions, signing verification or device test was performed. Existing private signing key and credentials were not accessed or changed.


## 2.1.23 — learner-revealed hint blocks

- Added `HINT` as a supported structured content-block kind. Authors can add, edit, reorder and delete hint blocks in the question editor; existing content-block storage, question snapshots and JSON backup paths are reused.
- During study, hint content is hidden behind a **Reveal hint** action and is displayed only after the learner chooses to reveal it. Hint reveal state is scoped to the current question in the active screen; it is not persisted as a review event.
- No Room migration or JSON backup schema change: both remain version 15. Existing backups and unknown/older block kinds retain their prior behavior.
- Added static release consistency checks and updated GitHub Actions artifact labels to 2.1.23.
- Verification in this package: Python source-consistency and migration/backup smoke scripts are run locally and recorded in `BUILD_STATUS.md`. Android Gradle/JUnit, Room runtime, CI, signing and device acceptance are not claimed unless separately evidenced.


## 2.1.24 — FSRS-6 reference-equation correction

- Corrected long-term review transitions to calculate new stability from the pre-review difficulty, then calculate the updated difficulty separately from that same prior state, matching the py-fsrs FSRS-6 update order.
- Corrected the FSRS memory-state lower bound from 0.1 to 0.001 in stability/retrievability/interval calculations, consistent with the upstream FSRS-6 reference implementation.
- Added four-rating long-term reference-equation regression fixtures for Again, Hard, Good and Easy (S=10, D=5, elapsed=5 study days, desired retention 0.90, default 21 weights), plus a lower-bound case. Fixtures follow py-fsrs v6.0.0 equations; this does not certify full scheduler/API parity or StudyForge's distinct learning-step policy.
- App version 2.1.24 / versionCode 28. Room schema 15 and JSON backup schema 15 remain unchanged; migrations 1→2 through 14→15 and backup imports 1–15 are retained.
- Existing HINT blocks and all previously implemented features remain in source. Original `StudyForge_Plan.txt` and signing identity are preserved.
- Android Gradle/JUnit, Room runtime, app backup/restore, GitHub Actions, signed APK and physical-device verification are not claimed without external evidence.

- Local checks executed: release consistency verifier passed; migration smoke/static checks 7→8, 8→9, 9→10, 10→11, 11→12, 12→13, 13→14 and 14→15 passed; schema-15 backup static check passed. Standalone Kotlin harness compiled the exact scheduler core (excluding Room transaction wiring) and matched all four rating outputs to 1e-9.
- No Gradle executable or Gradle wrapper is available in this environment; Android JUnit/build, Room runtime, backup round-trip, CI, signed APK and device checks were not run.


## 2.1.24 continued verification — initial-state coverage and plan audit

- Re-opened the complete 2.1.24 source package and handoff; confirmed version 2.1.24/versionCode 28, Room schema 15, backup schema 15, and the outstanding V1/V2 acceptance gates.
- Added four initial-state FSRS-6 equation assertions covering stability and difficulty for Again, Hard, Good and Easy using the published default 21 weights. Existing four-rating long-term equation fixtures remain.
- Added `docs/reference/SOURCE_PLAN_AUDIT_2.1.24.md`; explicitly distinguishes equation-derived fixtures from a true upstream-generated golden-vector corpus. Full upstream parity remains outstanding.
- Passed `verify_release_2_1_24.py`, migration/static checks 7→8 through 14→15, and schema-15 backup static checks. Standalone Kotlin scheduler-core harness passed four initial-state plus four long-term assertions.
- No Android Gradle/JUnit, Room runtime, app backup/restore, GitHub Actions, signing, or device verification was performed. No APK was built; versionCode remains 28. Existing signing identity was not accessed or changed.

## 2026-11-25 — V2 Room runtime verification added

Added `StudyDatabaseRuntimeTest` under `app/src/androidTest`. It opens the actual generated Room database on Android SQLite, persists representative records from the current schema, closes/reopens the database and checks persistence. A second test checks foreign-key cascade behavior when a question is deleted. AndroidX instrumentation dependencies were added, and GitHub Actions now invokes `:app:connectedDebugAndroidTest` on an API 35 emulator before building the APK.

No runtime result is claimed yet: the emulator job must run in GitHub Actions. These tests do not yet construct every historical schema version or prove migrations 1→15 with populated records; nor do they execute the app's complete JSON export/import flow.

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


## 2026-11-25 — StudyForge 2.1.24 source-vs-plan audit and FSRS reproduction (no release)

- Reopened the uploaded ZIP and checked all requested project documents, current source modules, Gradle/manifest/workflow, Room schema/migrations, backup paths and test sources. Confirmed 2.1.24/versionCode 28, Room 15, JSON backup 15/imports 1–15, migrations 1→2 through 14→15.
- Found a stale current technical baseline in `PROJECT_PLAN.md` (schema 10 / migration through 9→10) and corrected it to schema 15 / migrations through 14→15. Extended the CI source-integrity script to enforce this. The original detailed blueprint remains unchanged.
- Built a standalone Kotlin harness around the exact `ReviewScheduler` object and replayed the pinned py-fsrs v6.0.0 `test_memo_state` sequence. The final StudyForge state reproduces the known mismatch: S=53.626902917141386/D=6.34635796621067 versus upstream S=49.4472/D=6.8271.
- Deliberately made no scheduler math change: intermediate state parity must be diagnosed first, with StudyForge's local-calendar-day and Hard-repeat-step product policies separated from upstream behavior.
- Passed local static release/source-integrity/media-import/schema-15 backup checks and SQLite migration smoke checks 7→8 through 14→15. No Android/Gradle/JUnit, Room runtime, actual backup/restore, GitHub Actions, signing or device verification occurred.
- No APK release or versionCode/schema change.


## 2026-11-25 continuation — strict CSV/Anki quoted-field parsing

- Hardened the shared CSV/TSV parser: a quote may only open a field at its beginning; after a closing quote only a delimiter, record separator or end-of-input is accepted. Malformed quote placement now produces a row-level import preview issue instead of being silently reinterpreted. RFC-style doubled quotes, quoted delimiters, quoted newlines and CRLF remain supported.
- Added JUnit regression source for quotes inside unquoted fields, trailing characters after a closing quote, and valid quoted fields with CRLF. Existing CSV round-trip and Anki quoted-tab/newline cases remain in the suite.
- Compiled the exact production parser with a lightweight entity stub using kotlinc and passed six standalone smoke assertions, including export/import round-trip and malformed-input rejection. Android JUnit remains unexecuted because Gradle/Android SDK are unavailable here.
- No scheduler math, Room schema, JSON backup schema, migration, app version, versionCode, release signing or original blueprint changes.

## 2026-11-25 continuation — consistent JSON backup snapshot

- Changed JSON export to capture all 12 database-backed record groups (questions, collections, links, review logs, settings, saved filters, tags, content blocks, multipart parts, study-session presets, exam attempts and question versions) inside one Room transaction. JSON formatting and file writing happen after the transaction using the detached snapshot.
- This prevents concurrent edits during export from producing a backup assembled from different database moments, such as a question from before an edit and its rich blocks or collection links from after it.
- Added `tools/verify_backup_snapshot.py` and wired it into GitHub Actions and the current source-integrity gate. The static contract check passed locally. It does not replace Android runtime or real export/import testing.
- No FSRS changes, version/versionCode bump, Room/backup schema change, migration, signing change or original blueprint edit.



## 2026-11-25 continuation — bulk collection membership (FSRS excluded)

- Added multi-select Library actions to add selected questions to, or remove them from, one chosen collection.
- The operation revalidates the collection in the DB transaction, saves a pre-change question-version snapshot with the old collection IDs, updates link rows, and touches the question timestamp. Repeating an already-satisfied operation does not create a version.
- Added `tools/verify_bulk_collection.py` and CI/source-integrity wiring. Static contract check and six standalone Kotlin assertions passed locally (stable ordering, duplicate prevention, no-op operations, whitespace and blank IDs); full Compose/Room runtime verification is still pending.
- No FSRS source/tests were changed; no schema/version/signing/original-plan changes.

## 2026-11-25 — live saved-filter counts (FSRS excluded)

- Saved Library filter presets now show a live matching-question count beside each chip. Counts are recalculated from the current question list and current collection links, so question edits, tag/status/difficulty changes and collection membership changes are reflected without persisting stale count values.
- Added a pure `QuestionLibraryFilter.countMatches` helper and JUnit source for current-data recalculation and deleted-collection references. Added `tools/verify_live_smart_filters.py` to GitHub Actions and the current source-integrity gate; its static contract check passes locally.
- This is a live-count improvement to existing saved-filter presets, not a separate Room-backed dynamic-collection type or a background auto-refresh service. Applying a preset still applies its saved criteria to the current Library data.
- No FSRS source/tests, app version/versionCode, Room schema, JSON backup schema, migration, signing identity or original blueprint were changed. Android JUnit/UI runtime remains untested.



## 2026-11-25 — Library multi-select consistency (FSRS excluded)

- Fixed bulk operations to resolve the selected ID set against all current Library questions, not only the currently filtered subset. This prevents the selected count from overstating the number of records modified after filters change. The “Select visible” control continues to select only visible results.
- Added `QuestionSelectionRules` with regression test source for full-library resolution, Library ordering, stale IDs and empty selections. Added a static CI verifier and wired it into the source-integrity gate.
- Static checks pass; Android JUnit/Compose runtime not run. FSRS source/tests unchanged. No app/Room/backup version or schema change.


## 2026-11-25 — saved study-session preset editing (FSRS excluded)

- Saved study-session rows now expose Edit. The dialog loads all persisted filter fields and current mode/topic; saving edits by stable preset ID, including when the user renames it. Save current resets the editor for a new preset.
- Static verifier: `tools/verify_session_preset_edit.py`, wired into GitHub Actions and `verify_v2_source_integrity.py`.
- Local static verification only; Android Compose/JUnit execution is not available in this environment. FSRS source/tests untouched; app/Room/backup versions, migrations, signing and original plan unchanged.


## 2026-11-25 — rich-content Room persistence test coverage (FSRS excluded)

Expanded `StudyDatabaseRuntimeTest` with a close/reopen persistence case covering ordered TEXT, HINT, IMAGE, TABLE and GRAPH blocks. The image fixture verifies embedded Base64, MIME type and alt text survive Room persistence. Updated `verify_v2_source_integrity.py` to require this case. The verifier passed locally. No Android instrumentation execution is claimed, and this is not a backup round-trip or historical migration test. App 2.1.24/versionCode 28, Room 15 and JSON backup 15 remain unchanged; FSRS and signing identity are untouched.

## 2026-11-25 FSRS-6 conformance diagnosis — pinned-reference mismatch identified

- Built and ran `tools/fsrs6_diagnostics/compare_py_fsrs_6_0_0.py`. It extracts and compiles the exact production `ReviewScheduler` object with minimal Room/entity stubs using `kotlinc`, then replays the pinned `py-fsrs` v6.0.0 `test_memo_state` fixture. In parallel, it runs a local reference port of the exact upstream implementation/defaults from commit `352c7a2`. No network or third-party Python package is required; `kotlinc` and a JRE are required.
- The reference port reproduces the upstream golden result exactly: final S=49.4472374165 and D=6.8271057501 (rounded S=49.4472 / D=6.8271). The exact StudyForge Kotlin source returns S=53.6269029171 and D=6.3463579662.
- Root cause confirmed: the comparison was mixing different default parameter vectors. Pinned py-fsrs v6.0.0 `fsrs/fsrs.py` has defaults `[0.2172, 1.1771, 3.2602, 16.1507, 7.0114, 0.57, 2.0966, 0.0069, 1.5261, 0.112, 1.0178, 1.849, 0.1133, 0.3127, 2.2934, 0.2191, 3.0004, 0.7536, 0.3332, 0.1437, 0.2]`; StudyForge currently uses `[0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001, 1.8722, 0.1666, 0.796, 1.4835, 0.0614, 0.2629, 1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542]`. The vectors differ in all 21 positions. The first mismatch is already visible on the initial Again: upstream S/D=0.2172/7.0114; StudyForge=0.212/6.4133.
- Two additional pinned-v6.0.0 behavioral differences were found: (1) upstream v6.0.0 clamps initial Easy difficulty before using it as the mean-reversion target; StudyForge currently passes `clamp=false`; (2) upstream v6.0.0 short-term stability increase is clamped to >=1 for Good/Easy, not Hard, while StudyForge clamps every grade >= Hard. The Hard difference does not cause the `test_memo_state` fixture failure because that fixture contains no Hard ratings.
- This corrects an earlier investigation note that relied on the newer `main/fsrs/scheduler.py` formula and treated its unclamped mean-reversion target as the pinned v6.0.0 contract. The actual pinned commit's source is `fsrs/fsrs.py`, and its behavior is different. Do not use current-main source as a substitute for the pinned reference.
- No production FSRS code was changed. This task was diagnosis only. Before changing production, decide explicitly whether StudyForge's compatibility target is the exact py-fsrs v6.0.0 defaults/behavior or a newer FSRS-6 parameter baseline. If the target remains pinned v6.0.0, the defaults and the two behavioral differences above must be reconciled and regression-tested together.
- Source references: pinned upstream implementation `https://raw.githubusercontent.com/open-spaced-repetition/py-fsrs/352c7a2/fsrs/fsrs.py`; pinned fixture `https://raw.githubusercontent.com/open-spaced-repetition/py-fsrs/352c7a2/tests/test_basic.py`. Local diagnostic output was reproduced successfully on 2026-11-25. This is a standalone source harness, not Android Gradle/JUnit or emulator verification.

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


## 2026-11-25 CI build failure correction — missing Compose Box import

- User-provided GitHub Actions log showed `:app:compileDebugKotlin` failing at `StudyScreens.kt:187` with `Unresolved reference 'Box'`, followed by two composable-context errors at lines 188 and 191.
- Inspected the exact source in the FSRS-6 corrected project ZIP. `StudyScreen` already uses `Box { ... }` inside its `@Composable` dialog content, but the file's imports omitted `androidx.compose.foundation.layout.Box`.
- Added the missing `Box` import only. The two composable-context diagnostics are expected to be cascading errors from the unresolved `Box` call; they must be confirmed gone by the next GitHub Actions compile.
- No runtime behavior, scheduler logic, app version/versionCode, Room schema, JSON backup schema, migrations, signing configuration or original plan changed.
- Verification boundary: source/import inspection completed locally. A full Android Gradle compile/lint/JUnit run has not been executed here; rerun GitHub Actions to confirm compilation and reveal any subsequent independent errors.


## 2026-11-25 — Triage of five GitHub unit-test failures

Reviewed the CI report (`141 tests completed, 5 failed`) and traced each failure to source or fixture behavior. Fixed two production issues: invalid/non-finite manual multipart awards now fall back to automatic marking, and question-type analytics preserve first-seen review group order. Corrected three test-fixture defects without weakening product validation: invalid MCQ now has an answer absent from its options (plus a valid-MCQ acceptance assertion); tag deduplication fixture now contains the duplicate tag; heading test now uses an actual newline rather than an escaped literal sequence.

Targeted Kotlin smoke checks passed across multipart grading, CSV/MCQ preview, question-type analytics, tag operations, and heading formatting. The pinned FSRS-6 golden diagnostic and V2 source/release verifiers also passed. Full Android Gradle/JUnit verification remains pending in GitHub Actions.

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


## 2026-11-26 — V3 pagination scope and Cloze crash report

- Added formal V3 Room Paging 3/database pagination scope to `ROADMAP.md`, including paged Library queries, DB-backed search/filter/sort, incremental Study loading, lazy math rendering, large-library performance tests, and data/FSRS preservation.
- Logged a critical V2 device report: Study crashes after reaching an imported Cloze card; Study now crashes on every entry; assigning a Cloze question to a collection also crashes. Source inspection does not establish root cause. Existing Cloze tests are limited to pure masking/extraction.
- Next: obtain Logcat stack trace, isolate minimal Cloze record, and test import → Study reveal → collection membership/version snapshot on device. No code fix is claimed.
- Original `StudyForge_Plan.txt`, app version, Room schema, backup schema and signing configuration are unchanged.

## 2026-11-26 — Cloze remove-and-replace audit

Replaced the minimal regex-based Cloze helper with a bounded scanner that parses indexed deletions and optional hints, supports whole-note and per-index masking, and leaves malformed notation unchanged. Unified Cloze answer normalization between CSV import and the question editor, added import validation, masked the editor preview, and cached Cloze rendering data in Study. Hardened collection save paths by filtering stale collection IDs and surfacing persistence failures rather than allowing unhandled coroutine exceptions to close the app. Added unit and Room runtime regression coverage. See `docs/reference/CLOZE_REIMPLEMENTATION_AUDIT.md` for before/after comparison and verification limitations. Standalone Kotlin Cloze and CSV harnesses passed (7 + 4 checks); Android Gradle/Room tests and physical-device verification remain pending.


## 2026-11-26 — Study rating button narrow-screen layout fix

- Fixed the rating row where the five-character “Again” label wrapped onto two lines on the user's phone. All four rating buttons retain equal weight, but now use compact horizontal content padding (4 dp) and explicitly single-line labels (`maxLines = 1`, `softWrap = false`).
- Added static regression assertions to `tools/verify_study_ui_performance.py` so future changes cannot silently remove the compact padding or single-line label behavior.
- No FSRS logic, rating values, question data, Room schema, backup schema, app version/versionCode, signing configuration, or original `StudyForge_Plan.txt` was changed.
- Verification: release 2.1.24, Cloze reimplementation, Study/Library performance, and V2 source-integrity scripts pass. Android Gradle/Compose compilation and a physical-device visual retest still require GitHub Actions and the user's phone; no APK was built here.


## 2026-11-26 — V3.0 batch 1: Paging data foundation

Started V3.0 implementation by explicit user direction. Added Paging 3 runtime/Compose and Room Paging dependencies; a lightweight `QuestionLibraryRow` projection; parameterized Room `PagingSource` and count queries; `QuestionRepository`; criteria-driven `LibraryViewModel`; reusable paged Compose list with stable keys/load states; bounded Study queue ID snapshots and ordered hydration in safe bind chunks. Added Android Room runtime tests for deterministic paging order, query/count filters, Room invalidation, and stable Study snapshot order after due-date mutation. Added a SQLite-executed static verifier for both DAO SQL queries.

No app version/versionCode bump, no Room schema migration (still 15), no backup schema change (still 15), no FSRS or signing change. Production Library/Study UI has not yet adopted the new APIs; this is a foundation batch, not full V3.0 completion. Android Gradle/KSP and emulator tests are pending because Gradle/Android SDK are unavailable in this environment.


## 2026-11-26 — V3.0 Batch 2 production Library paging integration

- Replaced the active Library destination with `PagedLibraryScreen`; it collects `LibraryViewModel.rows` as `LazyPagingItems<QuestionLibraryRow>` and no longer accepts the full question list. The root app continues to collect full questions for Home/Study/Progress legacy consumers; this batch isolates the Library destination only.
- Moved active Library criteria into the ViewModel/Room paging query, including search, type/status/difficulty, subject/chapter/topic/tag, exam/source, date, collection and performance criteria. Debounced search updates the current ViewModel criteria without overwriting other filters.
- Replaced saved-filter full-list counts with Room `COUNT(*)` calls. Added saved preset apply/save/delete-confirmation UI.
- Added stable ID selection across loaded pages and ID-based bulk status/difficulty/tag/collection actions. Selected records are hydrated in <=900-ID chunks; existing transactional content/version snapshots and collection membership logic are retained. Edit/delete/manual schedule resolve the record on demand.
- Added lifecycle ViewModel Compose dependency and a Room regression assertion for case-insensitive substring tag matching. No schema, backup, FSRS, app version, signing or original blueprint changes.
- Static verification: `verify_v3_batch2_readiness.py`, `verify_v3_paging_foundation.py`, `verify_backup_schema_15.py`, and `verify_v2_source_integrity.py` passed. These are source/static checks, not Android build or runtime evidence.
- Restored global tag-manager create/rename/delete UI and database-backed tag usage counts in the paged destination; removed the unused legacy full-list Library composable. Paging Compose/KSP/Room runtime, CI, emulator and phone validation remain pending because this environment lacks Gradle/Android SDK. See `docs/archive/LEGACY_BATCH_RECORDS.md`.

## 2026-11-26 — V3.0 Batch 4: production Study queue migration

- Removed the full question list from the production `StudyScreen` API. The screen now obtains bounded stable ID snapshots through `QuestionRepository` and hydrates only those IDs in snapshot order.
- Added a Room distinct-topic stream; moved saved-session filters, Due/Ordered/Weakest/Random/Topic selection and Exam eligibility into the DB query. Due New and Review quotas are independently capped; review order supports Oldest/Weakest/Random. Exam randomization is query-controlled.
- Saved active queue IDs and a criteria fingerprint through Compose saved state so Android-restored screen state can rehydrate the same queue; added loading/error/retry handling and runtime-test source for Due partitions and Exam eligibility.
- Local verification: Batch 4 source gate 11/11; Batch 3 gate 7/7; Batch 2 readiness; Paging foundation; backup schema 15; V2 source integrity; updated Study UI performance checks; and a standalone SQLite execution smoke test for Due/Exam queue SQL all passed. Batch 4 readiness is wired into GitHub Actions. These do not replace Android/Room/Compose runtime execution.
- Remaining: run Gradle/KSP/Compose compilation, JUnit and Room instrumentation in CI; test process restoration and Study behavior on device; migrate Home/Progress aggregates and rich-content loading; run 10k/50k benchmarks. Global full question observation still exists for non-Study destinations and legacy consumers.
- No FSRS, schema, backup, version, signing or original plan changes; no APK produced.

## 2026-11-26 — V3.0 Batch 6: detailed analytics and root full-list removal

- Moved detailed Progress type/topic/subject/chapter/mistake analytics, 14-day daily review grouping, exam response accuracy, exam count/average/best/median/recent trend/score bands into Room projections. Progress receives an eight-row recent-review join and the latest ten exam attempts rather than complete tables.
- Replaced Study's full review-log observation with scalar daily New/Review quota counts. Removed root `observeQuestions()`, `observeReviewLogs()` and `observeExamAttempts()` collectors; editor content resolves by stable ID, and legacy comma-separated tag discovery uses a recursive SQL CTE.
- Preserved full transactional backup/export reads on explicit user action, schema 15, backup 15, app 2.1.24/code 28, FSRS and signing identity. Original `StudyForge_Plan.txt` checksum remains identical to Batch 5.
- Static gates: Batch 6 13/13, Batch 5 10/10, Batch 4 11/11, Batch 3 7/7, Batch 2, Paging foundation, schema-15 backup, release 2.1.24 and V2 source integrity pass. SQLite expected-value smoke tests pass for exam aggregates and case-insensitive CSV tag discovery. Room instrumentation tests were added but not executed.
- Remaining: Android Gradle/Kotlin/Compose/KSP compile, JUnit, Room instrumentation, GitHub Actions, physical-device UI acceptance and 10k/50k performance measurements. No APK built or released.
- See `docs/archive/LEGACY_BATCH_RECORDS.md` and the current `HANDOFF_FOR_NEW_CHAT.md`.


## V3.0 Batch 8 update — 2026-11-26

- Reopened the Batch 7 source package and used its query-plan evidence to add Room schema 16 with additive migration 15→16. Added `questions(updatedAt DESC, id ASC)` for Library ordering and `questions(dueAt ASC, id ASC)` for the simple Due snapshot.
- The Due query now orders by `dueAt ASC, id ASC`; SQLite's NULL-first ascending behavior preserves the prior explicit null-first ordering.
- The 10k/50k synthetic SQLite benchmark now requires Library, Due and collection first-page queries to use the appropriate ordered question index without a temporary ORDER BY B-tree. Both sizes passed all functional and plan checks.
- Added a populated SQLite exact-migration verifier, Android Room index/order test source, Batch 8 source gate and CI wiring. Also repaired a stale Study UI verifier assertion that still expected the pre-Batch-7 in-memory rich-content grouping after active-card-only hydration replaced it.
- Local CI-wired Python verification scripts passed, including migrations 7→8 through 15→16, schema-15 backup checks, release 2.1.24, V2 source integrity and V3.0 Batches 1–8. The Room instrumentation test source has not been executed.
- App remains 2.1.24 / versionCode 28; Room 16, JSON backup 15. FSRS, signing identity and original `StudyForge_Plan.txt` unchanged. No APK produced.

## 2026-11-26 — V3.0 Batch 9: final acceptance preparation

- Reopened the Batch 8 source and reran the CI-wired Python migration, backup, V2/V3 readiness, release-integrity and UI source checks. All 28 standalone verifier scripts before the benchmark completed successfully; the 10k/50k benchmark also completed successfully when run separately. The populated SQLite 15→16 migration verifier passed.
- Re-ran the synthetic host benchmark at 10k and 50k questions. Library, Due and collection plans use their intended indexes without temporary ORDER BY trees. Recent reviews still use a temporary B-tree for the final ID tie-break; this is recorded as a measured follow-up, not silently changed.
- Added `docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md` with the precise GitHub Actions, Android/Room populated migration, backup/restore and physical-device acceptance steps.
- Added `tools/verify_v3_final_acceptance.py` (11/11 static preparation checks) and wired it into the CI workflow. It explicitly labels itself as a static gate, not an Android test.
- Environment check: Java/Javac and Kotlin compiler exist, but Gradle, Android SDK tools and ADB do not. No Gradle lint/build, JUnit, Room instrumentation, emulator, APK, signing, or device profiling was run.
- App remains 2.1.24/code 28; Room 16; JSON backup 15. FSRS, signing identity and original `StudyForge_Plan.txt` unchanged. No APK produced. V3.0 is not accepted until the runbook's Android and device gates pass.


## 2026-11-27 — V3.1 Batch 8: dedicated Numerical Practice

- Added Study section switch between Review and Numerical Practice.
- Added subject/chapter filtering with All subjects and All chapters options.
- Added shuffled equation pool, fresh seeded variants, free-response checking, answer/explanation reveal, New values and Next equation actions.
- Catalogue is restricted to verified templates and uses bounded Room retrieval plus batched content hydration. Practice does not write FSRS review logs.
- Added 13 source-contract checks and wired them into Android CI. All 40 workflow Python checks pass locally. Android Gradle/Compose/JUnit/emulator build and physical-device acceptance remain pending.
- No schema, backup, version, scheduler, signing or user-data changes.


## 2026-11-27 — V3.2 Batch 1: interactive Derivation Practice

- Replaced the passive DERIVATION step viewer with learner input, authored-answer checking, explicit expected-step reveal and gated progression.
- Extended the existing line format with an optional fourth field for semicolon-separated accepted alternatives; old three-field blocks remain compatible.
- Matching is deliberately conservative textual normalization, not symbolic algebra.
- Added four DerivationRules JUnit tests and a 13-check CI source verifier. Static verifier passed 13/13; pure Kotlin rules compile standalone.
- Android lint/Compose build/JUnit/emulator/APK/device checks remain pending. No schema, backup, app version, FSRS or signing changes.

## Current update — 2026-11-27 (V3.2 Batch 2 — Derivation hints)

- Extended the derivation step format with an optional fifth field for a learner hint: `title | equation | explanation | accepted alternatives | hint`.
- Added a Show/Hide hint control that does not reveal the expected equation; hint visibility resets when changing steps.
- Added a derivation completion message after the final step is checked or revealed.
- Preserved the legacy three-field and Batch 1 four-field formats. Hint text is bounded to 1,000 characters; equations/explanations and accepted alternatives retain existing limits.
- Added parser/validation tests and expanded the CI source-contract verifier. Android build and device verification remain pending.
- No database/schema, backup, app version, FSRS, or signing changes.



## 2026-11-27 — V3.2 Batch 4: structured derivation authoring

- Replaced raw DERIVATION text entry with a per-step structured editor for title, expected equation, explanation, accepted alternatives and optional hint.
- Added inline LaTeX preview, add/remove/reorder actions, validation feedback, and learner preview.
- Serialized edits into the established line-based format; no Room/backup migration.
- Added ordered five-field serialization and legacy-reader regression cases plus a 15-check CI source verifier. Editor verifier passed 15/15; derivation practice verifier passed 21/21.
- Android build, lint, JUnit, emulator, CI and device checks intentionally deferred until the agreed halfway checkpoint.


## 2026-11-27 — V3.2 Batch 16: advanced Exam history status parity

- Added `ExamResponseStatusRules` and persisted `answerStatus` in new exam item snapshots. Legacy snapshots derive status from the same existing encoded fields without a migration.
- Matching partial assignments are reported as answered but incorrect until the full exact mapping is complete. Ordering uses the saved sequence, Multi-select uses exact-set grading, and Image Occlusion uses canonical exact-region grading. Nonblank malformed payloads are incorrect rather than unanswered.
- Image Occlusion per-region history now uses `gradeRegions`, fixing a discrepancy where whitespace-normalized correct labels appeared incorrect in history.
- Added `ExamResponseStatusRulesTest.kt` and `verify_v32_exam_history_status.py` (15/15); wired the verifier into `.github/workflows/android-apk.yml`. All twelve V3.2 static verifiers pass 197/197.
- JUnit, Gradle/Compose build, lint, Room instrumentation, emulator, CI, APK and physical-device verification remain deferred to the agreed halfway checkpoint.
- No Room/backup schema, app version/versionCode, FSRS/scheduling, signing, or original blueprint changes.

# V3.2 Batch 17 — Question-version snapshot integrity (2026-11-27)

- Added `QuestionVersionRules.validateSnapshot`, which reconstructs a saved version and runs the same canonical validators used for live/imported content: Multi-select, Matching, Ordering, Image Occlusion geometry/media/alt text, Derivation blocks, all content blocks, and multipart fields.
- JSON backup import now validates every imported question-version snapshot before entering the Room transaction. A malformed advanced snapshot aborts the import instead of being stored as a latent invalid version.
- Manual version restore validates the saved snapshot before opening its database transaction, preventing invalid historical content from replacing a valid live question.
- Added focused JUnit source cases for valid/invalid Multi-select snapshots, malformed Matching, malformed Derivation, missing Image Occlusion media, and question identity mismatch. Added `verify_v32_version_snapshot_integrity.py` (12 source-contract checks) to CI.
- All thirteen V3.2 static verifiers pass **209/209 source-contract checks**. JUnit source is not executed. Android Gradle/Compose build, lint, emulator, CI, APK and physical-device checks remain deferred to the agreed halfway checkpoint.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS/scheduling, signing, or original StudyForge blueprint changes.



## 2026-11-27 — V3.2 Batch 20: Numerical Practice recovery and accessibility

- Added an in-screen retry action for verified Numerical Practice catalogue load failures. Retrying reuses the existing loader and loading state without requiring screen recreation.
- Added polite accessibility live-region semantics to answer correctness, generation errors, and load errors so dynamic feedback is announced to assistive technology.
- Stabilized question-type accuracy analytics ordering when latest-review timestamps tie, without changing grouping or scoring.
- Added `verify_v32_numerical_practice_recovery_accessibility.py` (9 checks) to the Android workflow static-verification step. All seventeen V3.2 verifiers pass **263/263 source-contract checks**.
- No Gradle/Compose build, lint, JUnit, Room instrumentation, emulator, CI workflow, APK, or device test was run; the planned halfway checkpoint remains in force.
- No Room/backup schema, app version/versionCode, FSRS/scheduling, signing, or original blueprint changes.

## 2026-11-27 — V3.2 Batch 25

Implemented accessible semantics and feedback across Matching, Ordering, Multipart Exam and Image Occlusion learner paths. Added and wired the 22-check static verifier. No Android build, lint, JUnit, instrumentation, emulator, CI/APK or device testing was run, per handoff.

## 2026-11-28 — V3.2 Batch 26

Implemented the next grouped accessibility pass for Study and Exam answer choices and navigation. Choice semantics now communicate option identity and selection/correctness; Exam navigation communicates the current question, progress summary and review-mark state. Added a dedicated 17-check source verifier and CI static-verifier invocation. Batch 26 verifier passed 17/17; Batch 25 22/22; Batch 24 16/16; matching/ordering 27/27; multipart 11/11; Image Occlusion 31/31; Image Occlusion feedback 10/10. These are static checks only. No Android build or runtime tests were run, in accordance with the deferred testing checkpoint. Protected schema/version/FSRS/scheduling/signing invariants remain unchanged.


## 2026-11-28 — V3.2 Batch 36 Kotlin compile-error remediation

Reconciled the user-reported GitHub Actions Kotlin compiler diagnostics against the cumulative Batch 35 + V4-plan source ZIP. Fixed the missing required `QuestionEntity.answer` constructor argument in version snapshot validation; repaired Compose semantics imports and extension calls in Numerical Practice and Study content; corrected the Matching `selectableGroup` import and `role` semantics import; imported backup preflight validation rules in `StudyForgeApp`; and added a Map encoder overload that delegates to canonical Matching pair serialization. Updated two stale Python verifier expectations to assert the correct Compose APIs.

All 74 Python commands in the Android workflow passed locally, including the 10k/50k host SQLite benchmark. Detailed output is in `docs/archive/LEGACY_BATCH_RECORDS.md`. `python3 -m compileall -q tools` passed, and `MatchingOrderingRules.kt` passed a narrow Kotlin 1.9.0 syntax compile against signature-compatible `org.json` stubs. Android Gradle/Kotlin/Compose/KSP compile and lint were not executed because Gradle/Wrapper, JDK 17 and Android SDK/ADB are unavailable here. The next real GitHub Actions run must confirm the compile and lint tasks. No schema, FSRS, scheduling, app version, package/signing identity or original StudyForge plan changes.


## 2026-12-03 — V3.2 Batch 41.7 Study format renderer/loading investigation

The user reported that Batch 41.6 still appeared stuck and asked to test every format. Source inspection found that the complete card remained gated on the optional rich-content query; Multipart hydration also awaited that query before committing child-part rows. The implementation now renders the base question independently, commits Multipart parts first, keeps part loading local, and retains bounded error/retry handling. Embedded images decode away from the Compose main thread.

Added 15 Android Compose instrumentation tests covering all 11 registry formats and four loading/recovery cases, including a fast-deadline case proving Multipart parts are displayed before a suspended rich-content callback completes. All 80 workflow Python checks pass. Android Gradle, lint, JUnit, Room/Compose instrumentation, APK and phone testing remain pending; this container has no Gradle or Android SDK.

## 2026-12-06 — V3.2 Batch 41.7.4: required Derivation retry test and UI audit

Investigated the user's `:app:connectedDebugAndroidTest` failure: one Compose test, `failedRequiredDerivationContentCanBeRetried`, timed out while the other tests in the 32-test run completed. The existing production branch already preserves required-content retry for Derivation; ordinary formats keep the earlier optional-content isolation behavior. Added stable test tags to the required-content error and Retry control and strengthened the test to require a real structured Derivation payload to load after retry, with the interactive step shown.

Reviewed the current navigation and Study source layout. The accepted file-manager-style overlay menus and full-width workspace remain; no permanent rail or bottom bar has returned. Study remains a one-question vertical scroll and resets to top on question change. This is a source review only, not a device screenshot check.

All 79 non-benchmark Python commands in the Android workflow passed in bounded groups; focused Study/loading/navigation/Derivation checks and Python compileall passed. Android Gradle/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly and device UI tests remain pending because this environment has no Gradle/Wrapper or Android SDK/ADB.

## 2026-12-08 — V3.2 Batch 41.7.15 Study Log action semantics

Extended the Study Log accessibility pass beyond headings and live regions. Retry and Mark resolved now expose question-specific accessible action labels, and each failure entry announces whether it is resolved or unresolved. Visible labels, action callbacks, selected-question retry behavior, data/schema, FSRS and timeout behavior are unchanged. The dedicated accessibility verifier was extended. Toolchain bootstrap was attempted but timed out during APT repository refresh; Android compilation and runtime checks remain for GitHub Actions. Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.


## 2026-12-08 — V3.2 Batch 41.7.19: Study Log search

- Added case-insensitive search across question ID, prompt, question type, subject, chapter, failure category and error message. Search combines with All/Open/Resolved filters and includes a clear action plus a dedicated no-match state.
- Added Compose regressions for metadata search, resolution-filter composition, no-match feedback and clearing the search. Wired `verify_v32_study_log_search.py` into Android CI.
- Focused static checks passed 125/125 across the new search verifier and the existing Study Log/loading/rendering verifiers; Python compileall passed. These are source checks, not Android runtime results.
- Android Gradle/Compose build, lint, JUnit, Room/Compose instrumentation, APK and device tests were not run locally because JDK 17, Gradle/Wrapper, Android SDK and ADB are unavailable. The user defers intermediate personal testing until V3 is complete.
- No database/backup schema, migration, app version, FSRS/scheduling, timeout, package/signing or navigation changes. Original plan hash preserved; V4 remains planning-only.


## 2026-12-08 — V3.2 Batch 41.7.20: Study Log unread-only filter

- Added an `Unread (n)` filter derived from the existing `isRead` state. It composes with All/Open/Resolved and text search; it is presentation-only and does not mutate read/resolved state or retry behavior.
- Added a Compose regression for unread/read visibility, resolution/search composition and restoring read entries, plus `verify_v32_study_log_unread_filter.py` in Android CI.
- Lightweight source verification is recorded in `docs/archive/LEGACY_BATCH_RECORDS.md`. Android compilation and instrumentation remain CI gates; no intermediate phone test requested.
- No schema, migration, app version, FSRS/scheduling, timeout, package/signing, navigation or original plan changes.


## 2026-12-08 — V3.2 Batch 41.7.21: Study Log chronological sorting

Added newest-first default and oldest-first toggle to Study Log. Sorting follows resolution/unread/search filtering and uses deterministic ID tie-breaking for equal timestamps. Added a Compose card-position regression and CI-wired source verifier. Focused source checks passed 144/144 and Python compileall passed. Android Gradle/Compose build, lint, JUnit, instrumentation, APK and device checks remain unrun locally; GitHub Actions is required. User personal testing remains deferred until V3.10. No protected invariant changes. Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.

## 2026-12-08 — V3.2 Batch 41.7.22: Study Log mark-all-read

Added a conditional `Mark all read` header action that sends only unread log IDs through the existing per-record read callback. Added count-aware accessibility semantics and a Compose regression covering already-read, unread-open and unread-resolved records. Wired a 10-check source verifier into Android CI. Focused checks passed: mark-all-read 10/10, sort 10/10, unread 9/9, search 13/13, resolution filters 13/13, cleanup confirmation 14/14 and retry accessibility 11/11; Python compileall passed. Android compilation/instrumentation remains for CI. No protected invariants changed; user testing remains deferred until V3.10.


## 2026-12-08 — V3.2 Batch 41.7.23: Study Log expandable diagnostics

Added per-entry Show/Hide details controls to reveal the complete question prompt, full failure message, full question ID and failure category while retaining compact previews by default. Expansion state is keyed to each stable log ID; the control exposes question-specific accessibility text and expanded/collapsed state. Added a Compose expansion/collapse regression and a 10-check CI-wired source verifier. Android build/instrumentation remains unrun locally and must be validated by GitHub Actions. No protected invariants changed; user testing remains deferred until V3.10. Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.


## V3.2 Batch 41.7.24 — Study Log copy diagnostics (2026-12-08)

- Added a per-entry `Copy details` action inside expanded Study Log diagnostics. The clipboard payload contains complete question identity/type, subject/chapter, failure category, occurrence timestamp, duration, read/resolved state, full prompt and full failure message.
- Added question-specific accessibility text and a Compose instrumentation test that checks actual clipboard contents. Added a 10-check source verifier to Android CI.
- Focused checks: 174/174 across twelve verifiers; release metadata and backup schema checks passed; Python compileall passed.
- Android compilation, lint, JUnit, Room/Compose instrumentation, APK and device verification remain pending GitHub Actions. No protected version/schema/FSRS/signing/navigation/original-plan changes.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.


## 2026-12-08 — V3.2 Batch 41.7.25: Study Log filtered bulk diagnostics export

Added `Copy visible (n)` to export exactly the Study Log records currently visible after resolution, unread, search and sorting controls. Each entry reuses the complete single-record diagnostic payload and is separated in a readable plain-text report with a total count. Added count-aware accessibility text and a Compose regression proving a search-hidden record is not copied. Added an 11-check source verifier to Android CI. Focused checks passed 185/185; release and backup-schema checks and Python compileall passed. Android compilation and instrumentation remain unrun locally and must pass in GitHub Actions. Protected version/schema/FSRS/signing/navigation/original-plan invariants remain unchanged; user device testing remains deferred until V3.10. Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.

## 2026-12-08 — V3.2 Batch 41.7.27

Implemented Study Log `Mark visible read (n)` for narrowed visible results. The operation uses the composed visible list and touches only unread IDs in that list; the global Mark all read action is unchanged. Added a Compose regression for search plus Resolved filtering and a 10-check CI source verifier. Study Log checks passed 141/141, Failure Log architecture 13/13, format-rendering source checks 33/33, release/backup/migration/integrity preparation checks passed, and Python compileall passed. Android compilation and runtime instrumentation remain pending CI; no phone testing requested before V3.10.

## 2026-12-09 — V3.2 Batch 41.36: Mega Batch 1 preset collection-reference consistency

Backup review identified two separate code paths reconciling preset collection references. Added `BackupPresetCollectionRules` as the shared restore boundary and routed both saved-filter and study-session presets through it after collection upserts. A reference to an incoming or already-existing collection remains intact; a dangling saved-filter reference becomes null and a dangling session reference becomes the established empty/All value. Tests assert unrelated fields are preserved. Added six JVM test cases and CI verifier `verify_backup_preset_collection_reconciliation.py` (13/13). Existing preset identity (14/14), compatibility matrix (30/30), collection identity (10/10), collection-link integrity (15/15), saved-session collection restore (13/13), advanced integrity (12/12), and backup round-trip acceptance (13/13) verifiers pass; Python compileall passes. Android/Kotlin/JUnit/Room runtime verification was not run; the current environment lacks the Android build toolchain. All protected app/schema/scheduler/signing/offline/timeout/navigation invariants and the original blueprint checksum remain unchanged. Device testing stays deferred until V3.10.


## 2026-12-10 — V3.2 Batch 41.68: backup snapshot scalability guardrail

Added a CI-wired static verifier ensuring every complete-table backup read remains inside the single Room transaction, all persisted content/history tables remain in the snapshot and JSON output, JSON serialization starts after the snapshot closes, and CSV import retains its bulk upsert. This protects the backup consistency boundary while Mega Batch 2 continues; no runtime behavior or schema changed. Guardrail passed 13/13; Study Log/full-table 23/23; bounded ID queries 15/15; tag maintenance 13/13; Python compileall passed. Android build and runtime suites were not run.

## 2026-12-10 — V3.2 Batch 41.69: remaining full-scan budget guardrail

Completed a production call-site audit of the remaining full-entity table reads and large relationship hydration paths. Added `verify_v32_remaining_full_scan_budget.py` and registered it in Android CI. The 24 checks ensure all eleven intentional full-table entity reads remain exclusive to the complete, single-transaction backup snapshot; backup JSON serialization uses only the captured snapshot; bulk question-version relationship hydration continues to chunk IDs at 900; and Study Log history remains screen-scoped, deterministically ordered, virtualized, and not silently truncated. No runtime behavior or schema changed.


## 2026-12-10 — V3.2 Batch 41.70: Mega Batch 2 closure

Closed the promised three-update Mega Batch 2 sequence. Added `verify_v32_mega_batch2_closure.py`, a CI-wired 42-check gate confirming the key scalability verifiers remain present and CI-executed, the intentional complete-table backup snapshot boundary remains protected, Study Log history stays complete/screen-scoped/virtualized/deterministic, and app/schema/blueprint invariants remain unchanged. Added `docs/reference/STUDY_LOG_DATABASE_PAGINATION_DESIGN.md` to specify a stable `(occurredAt, id)` keyset cursor and the required database-backed parity for search, filters, investigations, insights, unread counts, bulk actions and exports before any pagination limit is introduced. Fixed a stale backup-restore verifier expectation: it now checks bounded ID-only lookup of referenced question IDs rather than the removed full-table identity scan (15/15).

Batch checks: closure 42/42; full-scan budget 24/24; backup snapshot 13/13; full-table/Study Log 23/23; bounded ID sets 15/15; tag keyset 13/13; bulk Question Pack/tag 14/14; bulk Library 15/15; unbounded DAO removal 20/20; bounded load 11/11; tag counts 8/8; root observer budget 6/6; screen-scoped observers 18/18; Numerical Practice projection 12/12; backup restore batching 15/15; backup restore projection/version batching 16/16; Python compileall passed. No runtime/schema changes. Android build/JUnit/Room/lint/APK/emulator/CI/device tests were not run. Protected app 2.1.24/code 28, Room 17, backup 15, and original plan checksum remain unchanged. Mega Batch 2 is source/static-hardening complete; V3 acceptance remains open.


## 2026-12-11 — V3.2 Batch 41.99: Numerical Practice chapter/regeneration UI acceptance

- Added an Android Compose regression against the production `NumericalPracticeScreen`, rather than testing only the template engine. The scenario loads verified Physics equations from separate chapters, selects the Forces chapter, confirms the queue narrows to its single matching equation, submits an answer, taps **New values**, and asserts the generated prompt actually changes before answer entry is re-enabled.
- Added CI-wired `tools/verify_v32_numerical_practice_ui_acceptance.py` (**10/10**) to keep the UI test, chapter-scoped queue, answered-only regeneration control, and distinct-prior-variant generation contract connected. CI Python verifier inventory is now **198** unique commands (**4/4** inventory checks). Python `compileall` passed.
- This closes a missing *runtime-test source* for two user-visible Numerical Practice promises: chapter filtering and fresh values after an answered attempt. It does not claim that Compose/Android execution has passed; the new test will execute at the V3.5 Android CI checkpoint.
- No production behavior, Room/backup schema, migration, app version/code, FSRS/scheduling, signing/package identity, offline-first behavior, or original blueprint was changed. Phone testing remains deferred until V3.10.

## Follow-up maintenance — Termux updater synchronization (2026-12-11)

- Added a complete root-level `update.sh` replacement for copying to `~/update.sh`. It validates ZIP integrity and archive paths before modifying the project, stages extraction in a temporary directory, removes obsolete root-level Markdown files absent from the incoming ZIP, preserves the signing key, `.git`, `.github` and other local files, retains the existing `app/src` replacement behavior, marks the ZIP `.used`, and invokes the existing `~/ship.sh` with the supplied commit message.
- `ship.sh` is intentionally unchanged. Historical entries in `DEVELOPMENT_LOG.md` are not removed; cleanup applies only to separate obsolete root-level Markdown files.
- Validation: Bash syntax passed. Android build/runtime gates were not run.


## V3.2 Batch 42.19 — CI verification architecture separation (2026-12-12)

- Replaced the misleading combined migration/backup workflow step with independently named static stages for inventory, migrations, backup/restore, Study Log, and general architecture/feature source guards. Existing Python verifier commands are retained exactly once; runtime Gradle/Room/Compose tests remain distinct.
- Repaired the Study Log search static verifier to accept valid scroll-then-click Compose interaction chains and to inspect the clear-search test's semantic assertions rather than an exact modifier-chain spelling.
- Added `docs/reference/CI_VERIFICATION_ARCHITECTURE.md` describing the static/runtime taxonomy, migration and backup test expectations, and failure triage.
- No production app, Room migration, backup schema, FSRS/scheduling, app identity or signing changes. Local static validation is recorded in `BUILD_STATUS.md`; Android/Gradle/emulator validation remains for GitHub Actions.


## V3.2 Batch 42.70 — Image Occlusion observer-verifier alignment (2026-12-29)

- Root cause of the supplied CI failure: the production collections flow already included the standalone Image Occlusion destination (`selectedTab == 8`), but `verify_v32_screen_scoped_reference_observers.py` still asserted the pre-destination condition and therefore rejected the updated source. This was a stale verifier contract, not a missing production observer subscription.
- Updated the verifier to require the tab-8 observer activation and added an explicit check that tab 8 remains the standalone Image Occlusion destination. The observer remains scoped to Library/Folders/Review, Image Occlusion, or an open editor; unrelated screens still receive the empty flow.
- Verification: targeted observer verifier and Python tool compilation run in this environment. Android Gradle build, lint, JUnit, instrumentation, APK assembly and device checks are not claimed; GitHub Actions remains the Android verification gate.
- No production Kotlin behavior, app version/code, Room schema, backup schema, FSRS/scheduling, signing, or original plan changes.
## V3.2 Batch 42.78 — repair V3.9 Android Room report collection (2026-12-29)

- Inspected the supplied full log for Actions run `52516832348` (checkout commit `4d78c88bc3307bfd5a593824973067e26062ff86`). The V3.9 source guard passed 27/27, lint passed, the JVM unit-test task passed from cache, instrumentation packaging/DEX checks completed, and Android 15 connected tests finished **117/117 with zero skips/failures**.
- Root cause: the emulator-runner executes script lines independently; its multiline `if/then/else/fi` report collection block was split and failed with `Syntax error: end of file unexpected (expecting "fi")` after tests had passed.
- Replaced the inline shell block with a single Python command. The helper runs Gradle connected tests, pulls the app-private report using `adb exec-out run-as`, validates the JSON and both 10k/50k datasets, and requires exact-once export parity. It preserves a valid partial report when the test task fails.
- Preserved the full supplied log and a run review in `evidence/`. The run uploaded connected-test artifact ID `18143661008` and V3.9 evidence artifact ID `18144225077`; Android Room metrics were not confirmed in that evidence. Standalone debug/release APK and release-signing steps did not execute after the collector failure.
- Local checks cover Python syntax, YAML structure, collector schema validation and source guards only. Exact Batch 42.78 Android CI is required. V3.9 remains open; V3.10 remains physical-device acceptance. No production Kotlin, schema, FSRS/scheduling, app identity or original plan content changed.



## V3.2 Batch 42.82 — V3.9 report collection follow-up (2026-12-29)

## 2026-12-29 — V3.2 Batch 42.82
- Reviewed Actions run 52539100937: 117/117 Android 15 connected tests passed; the report collector failed JSON parsing after tests. Corrected the collector's sandbox-path resolution and diagnostics without asserting an unproven deeper cause. V3.9 remains open pending exact-source CI rerun.
## 2026-12-30 — Batch 43.01 Numerical interchange safety

- Fixed lossy Numerical handling in flat CSV/Anki interchange: preview rejects Numerical rows with a format-specific explanation; exports omit Numerical records.
- Added JVM regression tests covering both import rejection and CSV/Anki export omission.
- Prepared a Question Pack v1 fixture with five numerical templates and one of every other supported format (15 total; Image Occlusion excluded by contract).
- No Gradle/Kotlin/JVM/Android runtime tests were run locally. CI verification is required on the exact cumulative ZIP.

## 2026-12-30 — Batch 43.02 CSV test-fixture correction

- Reviewed CI run 52774880669: lint passed; 381 JVM tests ran with one failure at QuestionInterchangeTest.kt:251.
- Root cause was a literal backslash-n in the new CSV test fixture, leaving no data row for the Numerical validator.
- Replaced it with a real Kotlin newline escape. Production import/export behaviour is unchanged.
- CI rerun is required; no JVM/Android pass is claimed.


## 2026-12-30 — Batch 43.03 optional-content retry test determinism

- Reviewed GitHub Actions run `52779969655` (checkout `a2b55d779cbc95054238992e2c05022acec92ac6`).
- Lint and JVM unit tests passed; connected suite had 116/117 passing, with one 10-second Compose timeout in the optional-content retry test.
- Collector validated Room benchmark datasets of 10,000 and 50,000 rows.
- Made the test deterministic using `CompletableDeferred` to synchronize loader start and release the expected first-attempt failure; switched UI wait to the stable retry test tag.
- Production StudyScreen behaviour unchanged. CI rerun is required; no Batch 43.03 runtime pass is claimed.
