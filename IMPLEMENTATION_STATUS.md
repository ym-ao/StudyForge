## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

CI run `52956894754` was reported successful (5m27s). No app/runtime implementation changed in this batch; raw historical logs were removed while concise review records remain.

## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

- Corrected the Batch 43.09 scan boundary after the supplied Actions log showed the archive-independence check still failing in CI despite a local 13/13 result.
- The guard now derives its target set from the 207 Python verifier commands actually registered in `.github/workflows/android-apk.yml`, deduplicates resolved paths, and excludes only its own implementation. Non-CI `verify_*.py` utilities are no longer accidentally included.
- Added actionable diagnostics listing every workflow-invoked verifier that contains a prohibited archive/delivery identity marker. Synthetic positive and negative probes remain in place.
- Local results: architecture 13/13; current-handoff consistency 179/179; CI inventory 4/4 (207 commands). These are static checks only. Exact Batch 43.10 GitHub Actions, Gradle, Android connected tests, APK assembly and signing remain unverified.
- Packaging is rebuilt and ZIP integrity/checksums are verified independently; the earlier Batch 43.10 delivery artifact was incomplete and must not be used.

## V3.10 Batch 43.09 — self-excluding archive-identity guard (2026-12-31)

- Fixed the CI architecture guard false positive: it was scanning its own source and matching its own forbidden-marker definitions.
- The guard now excludes only itself, scans all other `verify_*.py` source guards, and includes synthetic positive/negative probes to prevent regression.
- No Android implementation or runtime tests changed. Local source checks are not a substitute for a fresh exact-source Actions run.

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

- Batch 42.86: Removed the Android instrumentation Context `filesDir` precondition that caused 15 Android 15 connected tests to abort in shared setup. Optional report persistence now uses the target-app Context, while marker-first capture remains the primary CI path and fallback diagnostics check both package identities.
- Exact ZIP-to-commit mapping for the supplied run is unproven. No Batch 42.86 Android runtime pass is claimed; V3.9 remains OPEN pending exact-source CI evidence.


- Updated the current handoff consistency guard to validate the concrete current ZIP filename, matching the handoff's Markdown code-formatted value.
- This is a CI verifier/documentation correction only; no production Kotlin, database schema, backup schema, package/signing identity, FSRS/scheduling or original plan changes.
- Android Gradle/runtime stages were not reached in the supplied run. V3.9 remains OPEN.

## V3.2 Batch 42.83 — V3.9 instrumentation-sandbox report collection fix (2026-12-29)

- Benchmark output now uses the instrumentation APK's private context; Gradle explicitly fixes its test application ID to `com.studyforge.app.test`; collector reads that package and emits installed-package diagnostics if unavailable.
- Production app identity and behavior are unchanged. Static validation is pending final execution in this batch; Android runtime and V3.9 evidence remain open until exact-source CI.

## V3.2 Batch 42.82 — V3.9 report collector path/diagnostics fix (historical, 2026-12-29)

- Actions run `52534457533` checked out `503f13c59babbeb67508de534e127871a0ccad50`. V3.5 source guard passed 12/12 and V3.9 source guard passed 29/29.
- Root cause: `verify_v3_final_acceptance.py` still required `:app:connectedDebugAndroidTest` in workflow YAML. The current workflow delegates this task to `run_v39_connected_tests_and_collect.py`; the stale literal-path assertion rejected the valid workflow → collector → Gradle chain.
- Fixed the legacy guard and added a V3.9 regression assertion. No production Kotlin, schema, version, package/signing, FSRS/scheduling or original plan changes.
- The run stopped before Gradle; no new Android connected-test, Room benchmark, APK or signing result is claimed. V3.9 remains OPEN; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.80 — correct V3.5 evidence guard history source (2026-12-29)

- The supplied follow-up Actions log showed `verify_v35_integration_completion.py` at 11/12. The failed check searched `PROJECT_PLAN.md` for the Batch 42.78 historical heading, although that heading belongs to `VERSION_3_DELIVERY_PLAN.md`.
- Updated the guard to validate the historical delivery-plan entries and retain the independent Batch 42.76 handoff/evidence assertions. Updated `COMMON_BUGS.md` with the confirmed cause and prevention rule.
- The workflow stopped in static validation before Gradle; no Android runtime or APK outcome is inferred.

## V3.2 Batch 42.80 — repair V3.9 CI verifier compatibility (2026-12-29)

- Inspected Actions run `52516832348`, checkout commit `4d78c88bc3307bfd5a593824973067e26062ff86`. V3.9 source guard passed 27/27; lint passed; JVM task passed `FROM-CACHE`; instrumentation packaging/DEX checks passed; Android 15 connected tests completed 117/117 with zero skips/failures.
- Root cause of workflow failure: `reactivecircus/android-emulator-runner` executes multiline script lines as separate shell commands, so the report-copy `if/then/else/fi` block failed with `expecting "fi"` after tests completed.
- Added `tools/run_v39_connected_tests_and_collect.py`; workflow now invokes it as one command. It runs connected tests, pulls the private report with `adb exec-out run-as`, validates JSON, both dataset sizes and exact-once export parity, and preserves partial report evidence when tests fail.
- Preserved the complete log and review summary under `evidence/`. Connected-test artifact ID `18143661008`; V3.9 evidence artifact ID `18144225077`. Android Room metrics were not confirmed in the uploaded evidence. Standalone debug/release APK and release-signing steps did not run after the shell failure.
- **V3.9 remains OPEN** pending corrected exact-source CI, inspection of Android Room performance JSON, standalone APK/release gates and trusted signing-fingerprint continuity. V3.10 remains physical-device acceptance.

## V3.2 Batch 42.79 — V3.9 CI verifier compatibility fix (2026-12-29)

- Inspected the Batch 42.78 Actions run `52526328845`. The workflow stopped in `tools/verify_v2_source_integrity.py:134`: an outdated assertion expected `connectedDebugAndroidTest` in workflow YAML even though the task had moved into `tools/run_v39_connected_tests_and_collect.py`.
- Updated the legacy verifier to validate both required wiring edges: the emulator workflow must invoke the Python collector as a single command, and the collector must invoke Gradle `:app:connectedDebugAndroidTest` and retrieve `v39-android-room-performance.json` through ADB.
- The corrected verifier passes locally. The fix does not claim that Android tests, Room benchmarks, lint, JVM tests or APK/release tasks ran; the previous workflow stopped before Gradle execution.
- Protected app version/code, Room/backup schemas, package/signing identity, offline-first behavior, FSRS/scheduling and the original `StudyForge_Plan.txt` remain unchanged. V3.9 remains open pending exact-source CI and evidence inspection; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.76 — V3.5 integration closeout evidence (2026-12-29)

- Inspected the supplied Android 15 connected-test XML using `tools/inspect_v35_android_test_reports.py`: 116 XML records, 116 unique cases, 116 passed, 0 failed/errors/skipped/conflicts, 0 duplicates and 0 parse errors.
- Coverage in the artifact: Room/database 44/44; Compose question formats/Study 71/71; Study Log/navigation 1/1. The required real JSON backup-file round-trip, advanced payload Room reopen, editor/version reopen, Exam-history snapshot round-trip and Image Occlusion submit/per-region feedback tests are present and passed.
- Added the run-specific connected-test evidence and artifact SHA-256 to `docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md`; added `tools/verify_v35_integration_completion.py` and wired it into CI.
- This report does not prove exact source commit identity or the full Actions workflow's static/JVM/lint/APK/benchmark/signing gates. Overall V3.5 acceptance remains conditional on those artifacts. No production Kotlin behavior changed.

## V3.2 Batch 42.75 — V3.5 integration preparation (2026-12-29)

- Added a reusable connected-test JUnit XML inspector for CI artifact ZIPs, extracted directories and individual XML files. It deduplicates `(classname, test name)` identities, surfaces mixed outcomes as conflicts, and prints all failures/errors.
- Added an 8/8 source guard to the Android workflow and documented the exact report-inspection procedure in the V3.5 evidence checklist.
- This batch strengthens validation/evidence handling; no production app behavior or data model changed. Android runtime gates remain pending exact-source GitHub Actions.

## V3.2 Batch 42.74 — make Image Occlusion submission test user-visible (2026-12-29)

- Batch 42.73 exact CI completed static gates, Kotlin/test compilation, lint, JVM tests and debug APK assembly; Android 15 ran 116 connected tests: 115 passed, 1 failed.
- The current workflow log shows the Image Occlusion Practice test progressed beyond Study Options and populated both answer fields, but after `performClick()` the rendered semantics still contained editable fields and `Check labels`, with no feedback node. The previous parent-Column diagnosis did not explain this later failure.
- The uploaded connected-test report ZIP is stale: its XML timestamp is 08:43:03Z, earlier than the workflow log's 08:55:19Z start. Its older Study Options trigger failure is not treated as the Batch 42.73 failure.
- Batch 42.74 scrolls the Check labels Button into the visible review viewport, asserts clickability/enabled state, and dispatches a real pointer tap. Strict post-submit feedback and per-region assertions remain unchanged; a source-verifier guard protects the interaction.
- Test-only change. Production grading, queue, persistence, schema, FSRS/scheduling, app version/code, signing and original plan remain unchanged. Exact Batch 42.74 Android CI is required; runtime closure is not claimed.

## V3.2 Batch 42.73 — StudyScreen Compose test host layout fix (2026-12-29)

- Batch 42.72 CI passed source gates, lint, JVM unit tests, Kotlin compilation and debug app/instrumentation APK assembly. Android 15 ran 116 connected tests: 115 passed and one Image Occlusion Practice interaction test failed at the Study options trigger Expanded-state checkpoint.
- Compared the test host with production: `StudyForgeApp` hosts `StudyScreen` inside a full-size `Column`, while the shared Compose test helper mounted it directly at the root. Because `StudyScreen` emits a top options row followed by a full-size content column, the root-level test did not reproduce production sibling layout and could allow content to intercept pointer input.
- Wrapped the shared review test helper and direct Numerical Practice StudyScreen test in the production-equivalent `Column(Modifier.fillMaxSize())`. Kept the pointer tap, Expanded-state, popup, Practice item, Practice notice, answer submission and strict per-region feedback assertions. Added a source guard for the host contract.
- Test-harness only; no production UI behavior, app version, Room/backup schema, database, signing, FSRS or scheduling logic changed. Fresh exact Batch 42.73 Android CI is required to confirm runtime closure.

## V3.2 Batch 42.72 — CI current-batch metadata consistency (2026-12-29)

- Fixed the instrumentation fixture's missing required `QuestionEntity.answer` value using the encoded labels for both occlusion regions.
- Added a source-verifier assertion that the fixture contains the encoded answer payload.
- This is test-only; production behavior and protected database/backup/scheduling invariants are unchanged. Exact Batch 42.71 CI remains pending.

- Repaired the CI handoff-consistency contract after Batch 42.71: its verifier constant still targeted Batch 42.69 and the handoff lacked the exact current source ZIP marker.
- Updated the verifier to Batch 42.72 and synchronized the current batch headings/markers across the handoff, master plan, implementation status, build status, roadmap and development log.
- Batch 42.71 CI failed at the static documentation gate (162/168); no Gradle build, Kotlin compilation, APK assembly or Android tests ran. Batch 42.72 requires a fresh exact-source CI run. No production code or protected invariant changed.

## V3.2 Batch 42.71 — Image Occlusion destination (2026-12-29)

- **Implemented in source:** standalone app destination and workspace screen; search; subject/chapter filters; All/Ready/Drafts grouping; diagram count, region count and state display; bounded question/image-block loading and retry; edit existing cards; create with Image Occlusion preselected; Start Practice opens the existing Study queue in Practice mode filtered to Image Occlusion, with a return action.
- **Reused paths:** `QuestionEntity`, existing embedded IMAGE content blocks, `ImageOcclusionRules`, existing Question Editor validation/preview, existing review queue, grading, exam history and JSON backup. No schema or backup version change. Practice uses the existing queue and does not create a parallel scheduler; standard Study ratings remain governed by existing scheduling rules.
- **Added test source:** Compose workspace list plus create/edit callback regression. Batch 42.68's unresolved `click` test symbol is addressed with the corresponding Compose UI test import.
- **Not yet verified:** Android/Kotlin compilation, test execution, APK assembly, Android 15 connected tests and physical-device behavior. Exact Batch 42.71 CI evidence is required.

## V3.2 Batch 42.68 — pointer-tap diagnostic for Study options trigger (2026-12-23)

- Batch 42.67 CI run `51166852321` (commit `706c1395e8932f8c9e4548368e05b18a845bc502`) passed static source gates, packaged both APKs and ran 114 Android 15 connected tests: 113 passed, 1 failed.
- The remaining failure was the Image Occlusion Practice test's Study options trigger Expanded-state wait; the all-roots snapshot still reported `Collapsed`. The Batch 42.67 unmerged-tree selector experiment was insufficient.
- Batch 42.68 changes only the Compose test interaction to `performTouchInput { click() }` while retaining the unmerged tagged trigger, click-action assertion, state/popup/item waits and strict grading assertions. This is a diagnostic, not a confirmed root-cause fix.
- No production Kotlin behavior or protected app/data/scheduling/signing invariants changed. Focused local checks are recorded in BUILD_STATUS.md; fresh Android CI is required.

## V3.2 Batch 42.66 — make Image Occlusion Practice verifier argument-tolerant (2026-12-23)

- Inspected the supplied Batch 42.65 CI log. The repository-wide handoff-consistency verifier passed **165/165** checks, but the CI-wired Image Occlusion feedback source verifier stopped at **20/21**. No Gradle or Android connected-test execution followed that failure.
- The single failure was a stale exact-string assertion requiring `onNodeWithTag("study-mode-option-Practice").performClick()` with no arguments. The actual test correctly uses `useUnmergedTree = true` for the Practice item click, consistent with the popup and menu-item queries.
- Updated only the existing source verifier to accept either the default merged-tree call or the explicit unmerged-tree argument. The check still requires the Practice tag and an actual `performClick()` call; no runtime assertion was removed.
- No production Kotlin, UI behavior, Room query, queue ordering, grading, FSRS/scheduling, schema, app version, package/signing identity or original plan changed.
- Local verification: the targeted feedback verifier and broader static suite are recorded below after execution. Android Gradle/Kotlin compilation, JVM tests, Room/Compose instrumentation, lint and APK assembly remain unverified until CI runs this exact ZIP. The latest supplied run did not execute Android tests.

## V3.2 Batch 42.65 — align current-source metadata and historical verifier contracts (2026-12-23)

The Study options popup source verifier now accepts the valid `onAllNodesWithTag(..., useUnmergedTree = true)` call and separately guards the unmerged popup/item lookup and click. The affected verifier passes 54/54 locally. This is a verifier alignment fix only; it does not establish a Compose popup runtime fix or Room queue ordering fix. Full Android CI validation is pending.

## V3.2 Batch 42.63 — failure-boundary isolation (2026-12-23)

- Ordered queue: Room read-back assertions now verify the persisted timestamps and shared subject values before repository ordering is tested. The actual cause of the reversed result remains unknown until the next CI run.
- Image Occlusion popup: popup container and Practice item lookups now use the unmerged semantics tree. The popup presentation failure remains unresolved; no production UI workaround has been introduced without evidence.
- Batch 42.62 result: 112/114 Android 15 connected tests passed. Batch 42.63 has not yet run on Android CI.

## V3.2 Batch 42.62 — state-transition diagnostics and deterministic queue test fixture (2026-12-21)

- Batch 42.61 GitHub Actions completed Kotlin/test compilation, lint and APK assembly, then ran 114 Android 15 connected tests: **112 passed, 2 failed**.
- Image Occlusion Practice still timed out at the Study options Popup container. The trigger exposed a click action, but the captured semantics did not show the Popup. The exact boundary was not yet established.
- A separate Room test failed because its Ordered-mode fixture relied on generated `createdAt` timestamps while expecting an ID tie-break.
- Batch 42.62 adds a trigger `StateDescription` checkpoint (`Collapsed`/`Expanded`) before Popup visibility, and sets identical explicit `createdAt = 100L` values for the two Math fixture rows. No production queue SQL or review behavior changes.
- Static/source checks and ZIP integrity are pending in this handoff. Android runtime verification is pending the exact Batch 42.62 GitHub Actions run. Do not claim 114/114 until CI confirms it.

# Implementation status — V3.2 Batch 42.61 (2026-12-20)

## V3.2 Batch 42.61 — instrument the Study options trigger and popup boundary (2026-12-20)

- Inspected `logs_136559381791.zip` (`0_build.txt`, `build/system.txt`) from the Batch 42.60 workflow. Android-test Kotlin compilation and target/instrumentation APK assembly succeeded. Android 15 executed **114 connected tests: 113 passed, 1 failed**. The sole failure remains `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, timing out while waiting for the tagged Practice item. Its semantics snapshot contains `Open study options` and the underlying question, but no popup item.
- The evidence does **not** establish whether the trigger click failed, the popup failed to become visible, or popup semantics were not exposed to the query. The prior test selected the trigger by the icon's content description and then waited directly for a child menu item, without independently asserting the matched node had click semantics or checking the popup container first. This is a test-observability/interaction-target gap; no production popup defect is confirmed.
- Added non-visual stable tags to the actual Study options `IconButton` (`study-options-overflow-trigger`) and its `DropdownMenu` container (`study-options-overflow-menu`). The test now targets the tagged IconButton, asserts it has a click action, performs the click, waits for the popup container, and only then waits for the tagged Practice item. This creates distinct failure stages for trigger activation, popup visibility and menu-item availability.
- Preserved explicit Practice selection, the Practice notice, answer-field retention, the tagged submit-button click, strict 1-of-2 grading feedback, per-region labels and all existing FSRS/scheduling assertions. No grading logic, queue behavior, FSRS/scheduling, Room/backup schema, app version/code, package/signing identity, offline-first behavior or original plan changed.
- Extended the existing CI-wired `verify_study_format_rendering.py` contract; no new CI command was added. Static/source verification is required for this ZIP. This environment cannot run the Android Gradle/emulator toolchain, so Kotlin compilation and the 114 connected tests remain pending for the exact Batch 42.61 GitHub Actions run. Android runtime success is **not claimed**.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Implementation status — V3.2 Batch 42.60 (2026-12-20)

## V3.2 Batch 42.60 — remove invalid Compose test API import (2026-12-20)

- Inspected `logs_136515669687.zip` from the Batch 42.59 workflow. The run failed before emulator execution at `:app:compileDebugAndroidTestKotlin`; Kotlin reported `Unresolved reference 'onAllNodes'` at line 17 of `StudyQuestionFormatRenderingTest.kt`. No connected-test results were produced by this run.
- Confirmed the source already invokes the API through the rule as `composeRule.onAllNodes(isRoot(), useUnmergedTree = true)`. The separate `import androidx.compose.ui.test.onAllNodes` line is invalid because this API is exposed as a test-rule member, not a top-level symbol in the project's Compose UI-test API.
- Removed only the invalid import. Preserved the all-popup-roots semantics snapshot and all Image Occlusion interaction/grading assertions. Extended the existing `verify_study_format_rendering.py` guard to prevent reintroducing the invalid import while requiring the rule-member call.
- Added the compiler/import lesson to `COMMON_BUGS.md`. Updated the handoff, project baseline, implementation/build status, roadmap, development log, changelog and README. No production Kotlin, grading, queue, FSRS/scheduling, Room/backup schema, app version, package/signing identity or original plan changed.
- This environment cannot run the Android Gradle/emulator toolchain. Static verifiers can establish source-contract consistency only; the exact Batch 42.60 GitHub Actions run must confirm Android-test Kotlin compilation, APK assembly and all 114 connected tests. Android runtime success is **not claimed**.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Implementation status — V3.2 Batch 42.59 (2026-12-19)

## V3.2 Batch 42.59 — use actionable popup semantics and capture all Compose roots (2026-12-19)

- Inspected the supplied `StudyForge-android-connected-test-reports.zip` from the Batch 42.58 GitHub Actions run. Android 15 executed **114 connected tests: 113 passed, 1 failed**. The only failure was `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, which timed out at `Study mode popup heading`. The failure snapshot showed the `Open study options` trigger and the underlying question, but not the popup heading.
- The prior diagnostic helper captured only `onRoot()`, while Material `DropdownMenu` content is hosted in a separate popup semantics root. Therefore that snapshot could not prove whether the popup opened. The test also used a disabled presentation heading as its first popup checkpoint. The report establishes that this text checkpoint did not resolve; it does not prove a production popup defect.
- Removed the disabled `Study mode` heading text wait. The test now waits directly for the actionable stable `study-mode-option-Practice` tag after tapping `Open study options`. Timeout snapshots now enumerate all Compose semantics roots with `onAllNodes(isRoot(), useUnmergedTree = true)`, so a future failure can distinguish missing popup content from a selector mismatch. The Practice notice, answer-entry checks, enabled submit action, strict 1-of-2 result, per-region labels and retained-input assertions remain unchanged.
- Updated the existing CI-wired format-rendering verifier and added the confirmed selector/diagnostics lesson to `COMMON_BUGS.md`. No new CI command was added. No production Kotlin, queue, grading, FSRS/scheduling, database, backup, app-version or signing behavior changed.
- This environment cannot run the Android Gradle/emulator toolchain. Source-level checks are required locally where available, and a fresh GitHub Actions run on the exact Batch 42.59 ZIP is required. Android runtime success is **not claimed**.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

## Latest update — V3.2 Batch 42.59 (2026-12-19)

## V3.2 Batch 42.56 — stabilize Study-mode selection and optional-content retry UI tests (2026-12-19)

- Inspected the supplied `logs_136021270462.zip` from GitHub Actions run `50330942664`. Static verifier inventory, migration/backup/source-contract checks, Kotlin compilation, lint, JVM unit tests, target/instrumentation APK assembly and the instrumentation DEX gate passed. The freshly assembled target and instrumentation APKs both contained `kotlin.jvm.internal.Intrinsics`. Android 15 executed all **114 connected tests: 112 passed, 2 failed**.
- Failure 1: `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` timed out after five seconds while locating the Practice menu item. The workflow log does not include a stack source line or the semantic snapshot needed to prove whether the popup failed to open or the item selector failed. The test now waits for the visible `Study mode` popup heading before waiting for and clicking the item tag in the merged semantics tree. This adds a diagnostic boundary without changing queue or grading behavior.
- Failure 2: `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry` immediately asserted the retry card after the base question became ready. Optional-content loading is asynchronous, so the test could observe the base card before the expected failure notice had been emitted. The test now waits (up to 10 seconds) for the explicit failure notice before asserting the retry card and clicking Retry. No production loading/retry behavior changed.
- Updated the existing CI-wired Image Occlusion source verifier and handoff-consistency verifier; no new CI command was added. Local source checks passed: format rendering **49/49**, Image Occlusion feedback **21/21**, optional rich-content retry **9/9**, Study question loading **29/29**, handoff consistency **161/161**, CI Python inventory **4/4 (201 unique commands)**, and CI verification architecture **9/9**. Python `compileall tools`, Android workflow YAML parsing, and Bash syntax checks for `update.sh` and `scripts/bootstrap_android_tools.sh` passed. The protected `StudyForge_Plan.txt` SHA-256 remains unchanged.
- Toolchain inspection found OpenJDK **21.0.12.1**, but no JDK 17, Gradle executable, checked-in wrapper, Android SDK, or ADB. The documented bootstrap was attempted with the official Android command-line-tools URL, but stopped immediately because JDK 17 is missing and the environment does not permit the required root-level APT installation. No local Gradle/Kotlin/Android build or emulator test is claimed. The supplied GitHub Actions run is the Android runtime evidence for the previous Batch 42.55 source, not for this Batch 42.56 change.
- This batch changes only Compose instrumentation-test synchronization/diagnostics, existing source-verifier expectations, and project documentation; no production Kotlin or app behavior changed.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10. A fresh GitHub Actions run on the exact Batch 42.56 ZIP is required; no Android runtime pass is claimed for this batch.



## V3.2 Batch 42.55 — stabilize Practice-mode menu selection in Image Occlusion UI test (2026-12-18)

- Inspected the complete `StudyForge-full-log.txt` from GitHub Actions run `50325668803`, which checked out commit `af12f693d5a7b2cb6449b1ca792db5938ecb9ee3`. The static verifier inventory, migration/backup/source-contract checks, Kotlin compilation, lint, JVM unit tests, target and instrumentation APK assembly, and the instrumentation DEX gate all passed. The Android 15 emulator booted and executed all **114 connected tests: 113 passed, 1 failed**. The only failure remained `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`.
- The failing action was the test's attempt to find the literal text `Practice` in the overflow menu. The UI source conditionally prefixes the selected menu item with `✓  `. The log does not include a semantics snapshot at this earlier failure point, so it cannot establish whether the menu item was hidden/not opened or merely had the decorated label. In either case, the exact-text selector was brittle and failed before answer entry or grading; this is not evidence of a grading defect.
- Added a stable `study-mode-option-$item` semantics tag to the existing Study mode menu items. The Image Occlusion test now waits for and clicks `study-mode-option-Practice` in the unmerged semantics tree rather than relying on the visible label. The test still verifies the Practice-mode notice, both answer fields, enabled submit action, strict 1-of-2 grading result, per-region labels, and retained input. No queue, grading, FSRS or scheduling behavior changed.
- Extended the existing CI-wired format-rendering verifier and handoff-consistency checks; no new CI command was added. A fresh GitHub Actions run is required to confirm the new selector and all 114 connected tests. The supplied run did **not** pass the connected suite; its exact result is 113/114.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

# Implementation status — V3.2 Batch 42.55 (2026-12-18)

## V3.2 Batch 42.55 — static verifier alignment

The supplied `logs_135984096805.zip` stopped before Gradle tasks or connected tests. The only reported failure was a stale source-verifier expectation: it searched for the child text `Check labels`, but the Batch 42.53 test now clicks the stable `image-occlusion-check-labels` Button tag. Updated the existing format-rendering verifier; its local result is 48/48, with Image Occlusion feedback 21/21 and source 31/31. This is a static-verifier repair, not an Android runtime fix or pass. Fresh GitHub Actions execution is required.

# Implementation status — V3.2 Batch 42.53 (2026-12-18)

## V3.2 Batch 42.53 — Image Occlusion Practice-mode and submit-target regression repair

The Batch 42.52 GitHub Actions log shows the instrumentation DEX gate passed and 113/114 connected tests passed. The sole failure's semantics still showed the submit action after a text-node click. The test had not selected Practice mode, and its helper did not return the question for Practice's `All` query. Batch 42.53 corrects the fixture, selects Practice through the actual overflow menu, waits for the Practice indicator, and clicks the stable tagged Button node. Strict grading/per-region assertions remain. No production grading or scheduler code changed. Static verification only; fresh GitHub Actions execution is required.

# Implementation status — V3.2 Batch 42.52 (2026-12-14)

## V3.2 Batch 42.52 — Image Occlusion unmerged-tag wait and failure evidence

The Batch 42.51 Android 15 run executed 114 connected tests: 113 passed and one Image Occlusion feedback test timed out while waiting for a feedback tag in the merged Compose semantics tree. Batch 42.52 changes the test query to the unmerged tree and emits the semantic snapshot even when the wait fails. This addresses a plausible test-observability defect, not a confirmed production fix. No production grading/state code changed. GitHub Actions must compile and execute the exact ZIP.

# Implementation status — V3.2 Batch 42.51 (2026-12-14)

## V3.2 Batch 42.51 — Image Occlusion submit-state diagnostics

The supplied Batch 42.50 Actions log shows 113/114 connected tests passed; the sole Image Occlusion feedback test still sees the original Check labels action after tapping it. The uploaded log ZIP omits the separate connected-test XML. The exact source click handler assigns `checked = true`, so no production grading/state change is justified yet. Added stable semantic tags to the submit action and feedback count, waits for the feedback count, asserts the submit action disappears, and expands failure diagnostics to include Text, EditableText, content descriptions and state descriptions. This is diagnostic/acceptance hardening only; Android execution remains pending.

# Implementation status — V3.2 Batch 42.49 (2026-12-13)

## V3.2 Batch 42.49 — expose post-submit Compose text in CI failure output

The Batch 42.48 GitHub Actions log shows 113/114 connected tests passed; the sole Image Occlusion test now passes the editable-field checks and enabled-button check but fails to find the expected `1 of 2 diagram labels correct` text. The separate connected-test report/Logcat dump was not supplied, so the actual rendered feedback is unknown. Batch 42.49 captures all displayed unmerged Compose text semantics in the assertion failure message, while preserving the Logcat dump and strict count/per-region assertions. Diagnostic-only; no production behavior changed. Android compilation and emulator execution remain pending GitHub Actions.

# Implementation status — V3.2 Batch 42.48 (2026-12-13)

## V3.2 Batch 42.48 — Compose editable-text assertion correction

The Batch 42.47 report shows 113/114 tests passed. The sole failure was a false-negative test assertion: Compose exposed the correct editable value (`EditableText`) plus the field's instructional label, while `assertTextEquals` expected only the entered value. Replaced the two editable-field assertions with substring-aware `assertTextContains`; retained the pre-submit enabled-button check, post-submit semantics dump and strict feedback assertions. No production behavior changed. Android compilation and emulator execution remain pending GitHub Actions.

# Implementation status — V3.2 Batch 42.46 (2026-12-13)

## V3.2 Batch 42.46 — connected-test regression repairs

The Batch 42.45 connected report proves the instrumentation APK DEX gate passed and the emulator suite ran: **114 tests, 111 passed, 3 failed**. Batch 42.46 corrects the uppercase-vs-canonical-lowercase backup fixture, fixes the Ordering test's incomplete move sequence, and hardens Image Occlusion multi-field updates to merge from current response state. Focused static checks passed (backup round-trip 35/35, Image Occlusion feedback 10/10, Matching/Ordering 27/27). No Kotlin/Gradle compile or emulator rerun is available locally; all three fixes await fresh GitHub Actions confirmation.

# Implementation status — V3.2 Batch 42.45 (2026-12-13)

## V3.2 Batch 42.45 — force Kotlin runtime into instrumentation DEX inputs

The Batch 42.44 comparison showed `Intrinsics` in the target APK but not the instrumentation APK. Although Kotlin stdlib 2.2.10 resolves on the Android-test runtime configuration, its transformed DEX artifact is absent from `mergeExtDexDebugAndroidTest` inputs. Re-exposed the pinned stdlib JAR through a dedicated resolvable configuration as a file dependency on `androidTestImplementation`, and updated CI diagnostics. This is an unconfirmed packaging-path experiment; the final instrumentation APK assertion remains mandatory. Local static checks passed: V2 source integrity, handoff consistency 145/145, CI inventory 4/4 (201 commands), CI architecture 9/9, Python compileall, workflow YAML, embedded Bash and DEX-inspector syntax. Gradle/SDK/ADB are unavailable, so no Android build/runtime pass is claimed.


## Batch 42.44 — target and instrumentation APK comparison

The clean pre-emulator build now assembles both APKs, traces target and instrumentation AGP DEX packaging tasks, and compares the DEX class definitions for Kotlin `Intrinsics`. The test-APK assertion remains mandatory; the target APK result is diagnostic only. No dependency or production behavior change, and no Android runtime acceptance claimed.

## Batch 42.43 — external instrumentation DEX merge tracing

The CI diagnostic traces `mergeExtDexDebugAndroidTest`, the external D8 merge task omitted from Batch 42.42's structured task-input list, and reports the resolved Kotlin-stdlib artifact and variant attributes. This isolates whether the resolved artifact reaches AGP's external DEX transform. Diagnostic-only; no dependency or production behavior change, and no Android runtime acceptance claimed.


## Batch 42.42 — AGP instrumentation DEX input tracing

Added dependency insight and actual Android Gradle Plugin DEX-builder/merge/package task-input tracing after Batch 42.41 proved a clean APK still omitted `Intrinsics` despite the resolved JAR containing it. Diagnostic only; no further dependency or production-code change. CI must identify the artifact handoff before connected tests can proceed.

## Batch 42.39 — instrumentation APK Kotlin runtime dependency repair

Added the Kotlin 2.2.10 standard library directly to `androidTestImplementation` after Android 15 failed to load `kotlin.jvm.internal.Intrinsics` from the separate instrumentation APK. This did not prevent the same failure on the next run; Batch 42.40 adds runtime-classpath and DEX-level verification.

## Batch 42.38 — complete backup verifier visibility audit

Audited all Python source verifiers for backup entry-point visibility assumptions. Repaired 15 import-side and 3 export-side verifiers to accept either private or internal declarations, including snapshot boundary guards. The existing CI-wired handoff guard now protects the full 18-script inventory. No production code changed; Android runtime acceptance remains pending.

## Batch 42.37 — backup import verifier matcher repair

Both existing CI backup verifiers now locate the top-level `importBackup` function whether it is declared `private` or `internal`, matching the production source and test-access visibility introduced for the real backup-file instrumentation scenario. This changes static verifier parsing only; no production Kotlin behavior changed. Android integration remains pending a fresh GitHub Actions run.

## Batch 42.35 — V3.5 Android integration evidence preflight

Added a run-specific checklist for exact archive/commit/Actions identity, JVM and connected-test XML totals, Room/Compose/migration/backup evidence, APK artifacts, signing continuity and benchmark scope. Existing V3.5 readiness and handoff guards enforce the checklist. Android execution is still pending; no runtime acceptance is claimed.

## Batch 42.34 — real JSON backup-file round-trip instrumentation

Added an Android Room instrumentation scenario that calls the actual production JSON backup exporter and importer through a test-only content provider. It writes a schema-15 backup file, deletes the source database, imports into a clean database and compares question, structured content, Multipart grading, collection membership, saved version, review log, Exam attempt and Study-session records. The existing CI source verifier requires the scenario (35/35). The test has not yet been Android-compiled or executed; V3.5 CI is the required runtime checkpoint.


## Batch 42.33 — backup serialization parity audit

Extended the existing CI-wired backup verifier to require matching writer/importer fields for advanced content/media, Multipart grading and tolerances, Exam score/item snapshots, question-version snapshots and saved Study-session filters. It also guards incomplete advanced-payload snapshot preservation and pre-transaction semantic validation. Static verifier: 29/29. This is not a real JSON file export/import runtime round-trip; Android instrumentation remains pending V3.5.


## Batch 42.32 — editor update, saved-version and Exam-history Room-reopen acceptance

Added a Room instrumentation scenario mirroring the production editor's atomic update path: old question/payload/collection state is snapshotted, new question/content blocks/Multipart parts/collection membership are committed, and an Exam-attempt snapshot is saved. After closing and reopening Room, the test checks the new state and restores the prior version snapshot to verify the original payload and collection membership. The existing backup round-trip verifier now requires this test (21/21). This is instrumentation-test source only; Android execution remains pending V3.5.

## Batch 42.31 — advanced-format payload and version Room-reopen acceptance

- Added a Room instrumentation source test that persists Numerical, Derivation, Multipart and Image Occlusion question rows, content blocks, Multipart parts and per-question version snapshots, closes the database, reopens it and asserts exact record equality.
- Extended the existing CI-wired backup round-trip verifier; no new workflow command. Static verifier: **16/16**.
- Android Room instrumentation was not run locally; runtime evidence remains pending the V3.5 GitHub Actions checkpoint. No production behavior or protected schema/version/scheduling/signing invariant changed.

## Batch 42.30 — Multipart, Numerical and Image Occlusion interaction acceptance

Compose instrumentation source now covers Multipart reveal of all part answers/explanations, Image Occlusion region submission with per-region feedback, Numerical Practice incorrect-answer feedback and expected-answer display, and Exam-history rendering of Image Occlusion labels and Multipart part outcomes. These tests have not been executed on Android.

## Batch 42.29 — True/False, Cloze and Flashcard interaction acceptance

True/False now has a Compose instrumentation scenario that submits an incorrect option and checks incorrect feedback plus the correct answer. Cloze and Flashcard each have a scenario that activates Show answer and checks the revealed answer. These are source-level test additions; Android runtime execution remains pending.

## Batch 42.28 — Matching and Ordering interaction acceptance

Matching now has Compose instrumentation source coverage for submitting a complete but incorrect pair mapping and checking feedback. Ordering now has source coverage for moving items through the reorder controls and submitting the correct sequence. Neither test has yet been executed on Android.


## Batch 42.27 — MCQ and Multi-select learner interaction acceptance

MCQ now has Compose instrumentation source coverage for selecting an incorrect option, submitting, receiving incorrect feedback and seeing the correct answer. Multi-select now has source coverage for selecting the full correct set, submitting and receiving success feedback plus the canonical answer summary. These are test-source additions; runtime status remains pending until Android instrumentation executes on the exact cumulative commit.

## Batch 42.26 — Derivation interaction acceptance

Derivation learner interaction has explicit Compose instrumentation source coverage for hint reveal/hide, answer checking, correct/incorrect feedback, step progression, expected-equation reveal, and final completion. Runtime status remains pending.


- Added a source-to-test acceptance audit documenting key production/test path presence. No feature implementation changed; source inventory is not runtime acceptance.
- Added a V3 completion acceptance matrix covering supported question formats, Derivation, Numerical Practice, Study engine/session restoration, Exam history, backup/restore, migrations, Study Log, performance and accessibility. Each workstream identifies source/test locations and the evidence required before acceptance.
- No feature implementation changed. Batch 42.23's four connected-test source fixes remain pending exact XML confirmation from the successful GitHub Actions run; the screenshot does not show test totals or test-case outcomes.
- V3.5 Android integration, V3.9 broad regression/performance, and V3.10 physical-device acceptance remain open.

# Implementation status — V3.2 Batch 42.23 (2026-12-12)

- Addressed the four failures in the latest 100-test Android 15 connected report: adjusted the Open-chip count expectation to the global count contract, removed invalid scroll-to actions from AlertDialog buttons, and made the investigation highlight tag stable and immediately assigned. All 32 Study Log source verifiers pass; unread filter 10/10, clear confirmation 16/16, investigation navigation 15/15, runtime regression contracts 20/20, CI inventory 4/4 (201 commands), architecture 9/9, handoff 123/123 and Python compileall pass. Fresh emulator verification is required; no runtime pass is claimed.

## Previous batch — V3.2 Batch 42.22

- Reconciled the 100-test connected report against Batch 42.21. Corrected stale card-ID/label/read-state/time assertions, made the legacy Study Log controls and header actions wrap responsively, exposed stable accessibility traversal order for sorted cards, waited for asynchronous investigation highlighting, and scrolled the Exam-history attempt into view before clicking. All 32 Study Log source verifiers passed; CI inventory 4/4 (201 commands), architecture 9/9, handoff consistency 119/119, and Python compileall passed. The supplied emulator report is pre-fix; Android connected runtime remains pending.

## Previous batch — V3.2 Batch 42.21

- Fixed the expandable-details static verifier false negative: the Compose regression already scrolls Show details and Hide details into view before clicking. The guard now inspects the named test body and accepts modifier chains while preserving both interaction and visibility assertions. Focused verifier passes 10/10; Android runtime tests remain pending.
- Fixed the unread-filter source verifier false negative. It now extracts `studyLogUnreadFilterComposesWithResolutionFilterAndSearch` and validates the relevant filter/search assertions without requiring a specific Compose modifier chain. Focused verifier passes **9/9**. No production Kotlin or persistence behavior changed; Android runtime tests remain for GitHub Actions.


# Implementation status — V3.2 Batch 42.19 (2026-12-12)

- Separated CI's former combined migration/backup mega-step into five truthful groups: command inventory, static migration guards, static backup/restore guards, static Study Log guards, and general static architecture/feature guards. JVM, Room/Compose connected tests, lint and APK build remain separate stages.
- Preserved all previous Python CI verifier commands exactly once and added one architecture guard, for 201 unique commands.
- Fixed the Study Log search verifier's false failure: a valid `performScrollTo().performClick()` interaction was rejected by an exact source-string assertion. The verifier now checks the test method's semantic assertions while allowing scroll modifiers.
- Added the CI verification architecture guide. No production, migration, backup, schema, scheduling or signing behavior changed.
- Local static checks: search verifier **12/12**; CI inventory **4/4**; CI architecture **9/9**; Python `compileall tools` passed. Current handoff-consistency check is rerun below after final metadata reconciliation.
- Android Gradle/JVM/Room/Compose/lint/APK/connected-emulator tasks were not run locally. The latest supplied runtime baseline remains 100 tests / 29 failures until a fresh emulator report supersedes it.

- Reopened the latest Android connected-test XML and per-test Logcat. The supplied run contains 100 tests with 29 failures: one Room assertion, 27 Study Log Compose tests and one Exam-history rendering test. The earlier 31-failure count belongs to the prior report and is not reused as the current baseline.
- Corrected the Room fixture's final unread/resolved count. The original `paged-log-01` record is created resolved but unread; the global bulk-resolution operation intentionally does not alter read state. After resolving the three open matching TIMEOUT records, the correct resolved+unread count is therefore one, not zero. The operation's affected-row assertion (3), zero-open-match assertion, and read-state preservation remain explicit.
- Added `performScrollTo()` before legacy list-backed Study Log UI test interactions. The compatibility screen is a single vertically scrollable non-lazy column; controls and entries below the viewport must be brought into view before touch-driven Compose interactions. This retains the original callback, clipboard, filtering, ordering, investigation and record-state assertions rather than weakening or deleting them. Production navigation remains on the repository-backed paged screen.
- Stabilized the Exam-history test's viewport handling: it now waits for the saved-attempt payload callback, then scrolls the saved Ordering response into view before asserting the rendered sequence. The prior wait searched for off-screen text without first requesting it into view.
- Made saved Matching/Ordering history details independent of the optional `optionsJson` choices array. These formats carry their response and expected values in their encoded snapshots; legacy history rows without choices still render matching pairs or the user's/expected Ordering sequences. The Compose fixture now deliberately omits optional choices for Matching and Ordering to cover this fallback.
- Updated the CI-wired Study Log regression verifier. Local focused checks: runtime regression contracts **20/20**; investigation navigation **15/15**; production paged UI **23/23**; Study Log filters **13/13**; time range **13/13**; CI inventory **4/4 (200 unique commands)**; Python `compileall tools` passed.
- **Runtime status:** Android Gradle/JVM/Room/Compose/lint/APK and connected emulator tests were not run in this container. These static checks do not establish that any of the 29 connected-test failures are fixed. A fresh GitHub Actions connected-test run is required; retain all remaining failures as open until its XML is inspected.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

# Implementation status — V3.2 Batch 42.18 (2026-12-12)

- Reopened the complete Batch 42.16 cumulative source and the supplied 100-test Android emulator report. Confirmed 31 failures: two Room/database tests, one production paged-screen test, 27 other Study Log UI tests plus the separately reported Exam-history rendering test (28 question-format/history UI failures total).
- Corrected the unfiltered All-mode connected-test expectation to match the documented DAO order `updatedAt DESC, id ASC` for equal due dates; no queue SQL or scheduling behavior changed.
- Investigated the Study Log bulk-resolution count. The repository previously passed an `UPDATE` statement through a Room `@RawQuery` row-count adapter, which returned zero in the connected test. Mutations now compile the same bound SQL as a SQLite statement, bind all query arguments, and call `executeUpdateDelete()` inside a Room transaction. The global bulk-action contract includes a newer matching insert, so the regression now expects all three matching open TIMEOUT rows to be resolved and confirms no open rows remain; it is not page-limited.
- Repaired the list-backed legacy Study Log overload used by the older Compose interaction suite: it now renders its supplied rows in one scrollable non-lazy column, with stable per-entry details tags and investigation highlighting. This overload is retained only for compatibility/tests; app navigation continues to use the database-backed, keyset-paged, virtualized production screen.
- Moved the production paged screen's current-page count and Load more action alongside the screen heading so the initial status and append action are reachable before the long filter controls. The production log rows remain lazy, database-paged and bounded to 50 per request.
- Added `verify_v32_study_log_runtime_regressions.py` to Android CI and updated the investigation-navigation verifier for the legacy compatibility layout. Updated Room regression expectations to reflect the documented global bulk-action scope. Added bounded Compose waits after category selection in the two failing filter combinations, and made the Exam-history regression wait for both the saved-payload callback and rendered Ordering response before asserting the remaining saved answer details. The cleanup-dialog title assertions now use substring matching as well, covering AlertDialog title/body semantics merging.
- **Not yet resolved or verified:** the date/category filter assertions and Exam-history saved Matching/Ordering rendering failure require a fresh emulator run and targeted follow-up if they persist. The full 31-failure suite has not been rerun after these changes. The batch is not declared green.
- Local verification is limited to the focused static/source checks listed in `BUILD_STATUS.md` and Python compilation. Android Gradle, JVM JUnit, connected Room/Compose tests, lint, APK assembly and device acceptance were not run in this container.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.


## Batch 42.16 — Study Log confirmation semantics test stabilization

The reported emulator failure occurred while locating the resolved-cleanup confirmation sentence in Compose semantics. The fixture supplies two resolved rows and one unresolved row, and production code renders the corresponding count-based sentence. The instrumentation test now waits for and asserts the dialog title, then waits for the full expected sentence, and uses substring matching to tolerate merged AlertDialog semantics. It retains the cleanup-once and unresolved-entry assertions. Production code is unchanged; the emulator rerun is still required.

## Batch 42.15 — Numerical template Room verifier correction

The 9/11 CI failure came from two stale SQL string expectations in the block-identity verifier. Room catalogue and hydration already use ASCII-whitespace-aware normalization, and the runtime fixture covers tab/newline-padded mixed-case legacy data. Updated only the verifier to match the actual expressions. No production or test behavior changed.

## Batch 42.14 — Numerical Practice catalogue verifier correction

The CI failure was a stale assertion in `verify_v31_numerical_practice.py`; the DAO already normalizes ASCII whitespace for question and content-block kinds. Updated the verifier to match the production SQL and retain the bounded catalogue requirement. No production behavior changed.

## Batch 42.13 — CI rollback verifier correction

The saved-session collection rollback test already compares the reopened Room row with the exact inserted `collection` fixture. The 10/11 CI failure was a stale static verifier that expected an inline constructor; the verifier now checks `listOf(collection)`. No production or test behavior changed. Connected Study Log and Exam-history issues remain open.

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

- Fixed the four reported Android instrumentation-test Kotlin compilation errors in test sources only. No production app code changed.
- The uploaded CI log confirms Android lint passed and all 378 local JVM unit tests passed. Emulator booted, but connected tests were blocked at Android-test source compilation; no connected Room runtime pass is claimed.
- Updated source-level handoff checks. GitHub Actions must rerun `:app:compileDebugAndroidTestKotlin` and connected tests to verify this repair.
- Protected app/database/backup/FSRS/scheduling/signing/offline-first invariants remain unchanged. No phone testing before V3.10.

## V3.2 Batch 42.08 — Numerical placeholder precision and deterministic generation regression (2026-12-12)

- Root cause: variable placeholders were formatted with a hard-coded ten decimal places. They now use each variable's configured `decimals` value, fixing the two reported prompt-rendering assertions without changing seeded generation or answer evaluation.
- Added a regression test for mixed per-variable precision (`12.00 km` and `3.0 h`). Local verification: Numerical engine source checks **17/17**; Numerical MCQ **11/11**; Numerical integration **10/10**; Numerical Practice **15/15**; template block identity **11/11**; template lifecycle **15/15**; handoff consistency **82/82**; CI inventory **4/4 (199 commands)**; Python `compileall` passed. Direct Kotlin/JVM compilation and smoke passed **5/5 assertions** (same-seed repeatability, exact prompt, exact explanation, answer value and mixed variable precision). The full Android JUnit task must still be rerun in GitHub Actions; no post-fix JUnit pass is claimed.
- Protected app/database/backup/FSRS/scheduling/signing/offline-first invariants remain unchanged. No phone testing before V3.10.

## V3.2 Batch 42.07 — Unit-test regressions: version restore, exam grading and numerical display (2026-12-12)

- Corrected backup version-history test identity setup without weakening stable-ID mutation rejection; restore collision remapping remains append-only.
- Separated Image Occlusion attempt completeness from strict payload completeness so extra region IDs are graded incorrect rather than unanswered.
- Preserved fixed decimal precision in Numerical output and updated MCQ tolerance-boundary regressions.
- Focused verifiers passed: 26/26, 22/22, 19/19, 11/11 and 33/33 respectively; Numerical Kotlin/JVM smoke passed 7/7. Full Android JUnit and APK build remain pending GitHub Actions rerun.

## V3.2 Batch 42.06 — Image Occlusion Exam-history label verifier alignment (2026-12-12)

- Corrected the stale `verify_v32_exam_attempt_history_parity.py` assertion: production history UI safely reads the saved label with `region.optString("label")`; the verifier had expected obsolete `${region.label}` syntax. The label and stable region ID remain required.
- Focused checks: Exam-history parity 33/33; Image Occlusion 31/31; Image Occlusion feedback 10/10; Image Occlusion geometry 11/11; restore batching 15/15; backup optional-row recovery 66/66; required-payload safety 16/16; Kotlin compile regression 7/7; handoff consistency 75/75; CI inventory 4/4 (199 commands); Python compileall passed.
- Verifier-only change; no production Kotlin, history persistence, backup/Room schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed.
- Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly and full GitHub Actions rerun remain pending. No phone testing before V3.10.

## V3.2 Batch 42.06 — Image Occlusion Exam-history label verifier alignment (2026-12-12)

- Corrected two stale source assertions to recognize the actual bounded 900-ID bulk-delete loops for content blocks and question parts. Restore batching verifier passes 15/15; no production behavior changed.

## V3.2 Batch 42.04 — backup optional-row verifier alignment (2026-12-12)

- Updated two backup regression verifiers to recognize the current guarded bounded deletion loops; optional-row recovery passes 66/66 and required-payload safety passes 16/16. No production code changed.\n\n## V3.2 Batch 42.03 — Kotlin compile regression repairs (2026-12-12)\n\n- Fixed the missing `QuestionFormatRegistry` and `BackupQuestionIdentityRules` imports in `StudyForgeApp.kt`, resolving the reported unresolved references and the dependent type-inference diagnostic.
- Replaced suspend DAO member references passed to ordinary `forEach` with direct suspend calls inside the existing `importBackup` suspend function, for content-block and question-part cleanup.
- Supplied the required `read = true` argument to the Study Log matching-read repository call.
- Replaced invalid `JSONObject` property access (`region.label`) with `region.optString("label")` in saved Image Occlusion history rendering.
- Added CI-wired `verify_v32_kotlin_compile_regressions.py` (7/7). Focused existing checks passed: backup question identity 8/8, Study Log paged UI 23/23, Image Occlusion 31/31, Image Occlusion feedback 10/10, Image Occlusion geometry 11/11, handoff consistency 73/73, CI inventory 4/4 (199 commands), and Python `compileall`.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This container has no Gradle executable or checked-in wrapper, Android SDK or ADB. The supplied GitHub failure is the reported pre-fix compile evidence; the repairs are not yet certified by a new Android build.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` change. App 2.1.24/code 28, Room schema 17 and backup schema 15 remain protected. Continue V3.5/V3.9/V3.10 checkpoints; no phone testing before V3.10.


## V3.2 Batch 42.00 — root Markdown inventory diagnostics (2026-12-11)

- The handoff-consistency verifier now checks the exact 13 maintained root Markdown filenames, not only the total count. It reports unexpected and missing names on failure.
- This prevents a same-count substitution from passing the root-document guard and makes stale root files diagnosable from the CI log.
- CI source guard only; no app runtime or data contract changed. Android build/runtime acceptance remains pending at V3.5/V3.9/V3.10.


## V3.2 Batch 41.99 — Numerical Practice UI acceptance coverage (2026-12-11)

- Added a production-screen Compose regression for Numerical Practice: chapter-scoped selection across separate chapters, one-equation filtered state, answer submission, and the New values action. The test asserts that the generated prompt changes from the prior variant and that the answer controls become available again.
- Added CI-wired `verify_v32_numerical_practice_ui_acceptance.py` (**10/10**). CI inventory now contains **198** unique Python commands and passed **4/4** inventory checks; Python compileall passed.
- This is additional Android test source, not executed Android evidence. Compose/JUnit execution remains pending V3.5 CI. No runtime production logic or protected app/data invariants changed.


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

## V3.2 Batch 41.97A — Study Log database query foundation (2026-12-11)

- Added typed database query filters for resolution state, unread-only, category, time bounds, search text and sort direction. User search values are bound parameters and wildcard/backslash characters are escaped rather than interpolated into SQL.
- Added Room raw-query endpoints for bounded pages, matching counts and filtered bulk state updates. Pages use deterministic keyset continuation on `(occurredAt, id)` in both sort directions, with a fixed upper-bound cursor available for stable exports under concurrent inserts. Page size is clamped to 1–500.
- Added global Room aggregate/category/recurring-question queries and an incident-history query independent of the currently loaded page. Added a repository for bounded page retrieval, filtered bulk operations and complete high-water-bounded export iteration.
- Added CI-wired `verify_v32_study_log_keyset.py`; 16/16 source-contract and host-SQLite behavior checks passed, including timestamp ties, wildcard escaping, filtered bulk update and aggregate parity. Python `compileall` passed.
- **Important boundary:** the existing `StudyLogScreen` and `StudyForgeApp` still consume the legacy full-history observer. The new database query/repository primitives are not yet wired into the screen; UI state, aggregate parity, incident navigation, bulk action scope and clipboard export migration remain Batch 41.97B. This is not yet the Study Log pagination completion or a release-ready result.
- No Room schema, backup schema, app version/code, FSRS/scheduling, package/signing identity or offline-first changes. Android Gradle/Kotlin/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain pending; no phone testing before V3.10.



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
- Focused source checks passed: new semantic verifier **15/15**, Exam history parity **33/33**, backup Exam identity **15/15**, and CI inventory **4/4** (**191** unique Python verifier commands); Python `compileall` passed. These are static/source checks; Android/JUnit execution remains unverified.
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


- Extended saved-version preflight to reuse the complete authoring validators for MCQ/True-False answer membership, Cloze deletion syntax, Numerical template presence/codec/placeholders, required Derivation blocks, Multipart parts, Image Occlusion media, and existing Multi-select/Matching/Ordering/rich-block rules. A damaged historical snapshot can no longer pass merely because its remaining blocks are individually valid.
- Hardened historical Multipart restoration: absent legacy grading fields retain documented defaults, while present-but-malformed points/tolerances remain invalid and are rejected instead of being silently replaced with permissive defaults.
- Corrected editor collection state after version restore so it reflects only collection links that survived the transaction's deleted-collection filtering.
- Added JUnit regression source for valid/missing/undefined-variable Numerical templates, malformed Cloze, missing Multipart parts, invalid points/tolerances, legacy snapshots with absent grading fields, and MCQ answer membership. Added CI verifier `verify_v32_version_snapshot_semantic_completeness.py` (**15/15**).
- Focused source verifiers passed: version snapshot integrity **12/12**, backup version identity **26/26**, restore ordering **13/13**, collision remap **12/12**, idempotent restore **11/11**, backup payload semantics **17/17**, new snapshot semantic completeness **15/15**, CI inventory **4/4** with **186** unique Python commands. Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The JUnit cases are regression source only; source verifiers do not prove Android runtime behavior. The full 186-command suite was not run as one sweep.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

---

## Previous implementation status — V3.2 Batch 41.86

- Backup and Question Pack semantic integrity: shared authoring validators now enforce MCQ/True-False option/answer membership, Cloze syntax, Numerical template identity/codec/placeholders, Derivation block presence and Multipart part presence/validity. Complete snapshot flags preserve partial/legacy optional payload behavior; malformed Multipart numeric values are rejected rather than defaulted. Added CI verifier (17/17); focused backup/Question Pack/Derivation/Numerical checks passed. Android/JUnit/Room execution remains pending.

## Previous implementation — Batch 41.85

- Numerical template content-block identity: a shared trim/case-insensitive predicate now governs codec lookup, authoring normalization and payload sizing, repository duplicate/save behavior, editor validation/update, Question Pack import/draft conversion, and Room catalogue/hydration SQL. Added JUnit and Room regression source for padded/mixed-case kinds, large payload preservation and duplicate detection. CI verifier passed 11/11; numerical lifecycle 15/15 and practice projection 12/12. Android/JUnit/Room execution remains pending.


- Canonical question-format lifecycle: the shared registry now supplies matching/dispatch helpers used by Library filters, in-memory Study presets, Room Library page/count queries, Room Study/Exam queues and fast paths, editor initialization, CSV/Anki interchange and table import/export. Registered legacy type casing and surrounding ASCII whitespace route consistently; same-format editor saves and table imports preserve the original stored spelling. Added JUnit/Room regression source; CI verifier passed 30/30 and isolated registry JVM smoke passed 5/5. Android/JUnit/Room execution remains pending.

- Runtime question-format routing: Study rendering/grading, required-payload loading, Study Log retry and timed Exam selection now use canonical registered types for legacy casing/whitespace variants. Stored Room values remain unchanged. Added a Compose regression source case and CI verifier (9/9); format-rendering checks passed 37/37 and numerical integration 10/10. Android execution remains pending.

- Derivation payload integrity: strict source validation now rejects partially malformed blocks rather than silently dropping malformed lines. Editor serialization round-trips literal pipe and broken-bar characters while retaining the legacy-compatible five-column text payload. Added JUnit regression source and a 10/10 CI verifier; direct Kotlin/JVM smoke passed 4/4. Android/JUnit execution remains pending.

- Advanced question-format consistency: grading dispatch and backup/import validation now canonicalize registered question types through `QuestionFormatRegistry`. This covers legacy casing/surrounding-whitespace variants for Multi-select, Matching, Ordering and Image Occlusion without rewriting persisted type strings or payloads. Added JUnit regression source and CI verifier (9/9); focused format verifiers passed 180/180. Android/JUnit execution remains pending.

- Numerical engine hardening: fixed deterministic MCQ distractor collapse for small answers; expanded dimension-aware Physics unit conversion with case-sensitive SI prefixes and superscript aliases; kept affine temperature units unsupported until offset conversion exists. Added regression source for low answers, large tolerance bands, dimensional mismatch, and a 1,000-seed generation/MCQ sweep. Direct Kotlin/JVM smoke passed 18/18 unit conversions and 1,000 generated MCQ cases. Android/JUnit execution remains pending.

- Study session restoration now distinguishes an intentionally empty queue snapshot from an uninitialized snapshot using a saved readiness flag. Queue IDs and fingerprint remain saved; explicit Retry invalidates the fingerprint to rebuild the queue. Study Log retry initializes a one-question snapshot. CI source verifier passed 16/16; a Room runtime regression source also protects the empty point-in-time snapshot behavior. Android execution remains pending.
- Corrected the V3.0 status: active Study is already wired to bounded Room ID snapshots and ordered card hydration, with separate DueNew/DueReview quotas and a 500-card cap. Remaining V3.0 acceptance work is Android integration/runtime verification and measured 10k/50k device performance, not the original full-list migration.

- Added conservative index-ordered Study queue fast paths for unfiltered Due/DueNew/DueReview and All sessions; filtered or non-default-order sessions retain the full criteria query. Room runtime regression source covers eligibility/order/type boundaries.
- CI-wired fast-path verifier passed 11/11; expanded 10k/50k host SQLite benchmark passed 17/17 at each size. Android execution remains pending at V3.5/V3.9/V3.10.

- Repaired Library bulk collection membership validation: the handler no longer references an out-of-scope identifier. It validates only selected questions' referenced collection IDs plus the target using bounded DAO lookups, then removes dangling links through a pure rule before the existing atomic, versioned update.
- Added two unit-test cases for dangling-ID filtering, stable order, duplicate handling and empty valid-ID sets. Test source is present; JUnit has not run locally.
- Updated CI-wired static verifiers to the current implementation contracts for backup version identity projection/batched writes, optional backup link validation, saved preset collection reconciliation, bulk selection and bulk collection edits.
- Focused verification passed: backup cross-record 15/15, optional recovery 66/66, preset reconciliation 13/13, handoff consistency 18/18, current V2 source integrity, schema-12 compatibility, bulk collection and bulk selection checks. Kotlin helper compile and JVM smoke 3/3; Python compileall passed.
- Broad CI static verifier sweep timed out at 300 seconds. Android compilation, JUnit, Room instrumentation, lint, APK assembly, CI, emulator and device acceptance remain unverified. V3.5/V3.9/V3.10 gates remain in force.
- App version 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, signing, offline-first behavior and original plan checksum remain unchanged.


## V3.2 Batch 42.58 update (2026-12-19)

The latest supplied Android 15 CI run executed 114 connected tests: 113 passed and one Image Occlusion Practice test timed out after five seconds. The log does not identify which of the test's multiple Compose waits failed, and the optional-content retry test passed. Batch 42.58 adds named wait-stage diagnostics and a recursive unmerged semantics snapshot to the popup-heading, Practice-item and Practice-notice waits. The existing strict post-submit grading assertions are preserved. Focused source verification passed 50/50, handoff consistency passed 163/163, Python tool compilation passed, and the original plan checksum is unchanged. Android/Kotlin compilation and emulator tests have not been run locally; exact Batch 42.58 GitHub Actions validation is required.


## Batch 42.70 — CI observer check aligned

The collections observer's production condition already included Image Occlusion tab 8. Only the CI verifier was stale. Updated its expected condition and added a standalone-tab mapping assertion. Focused source checks passed; broad CI Python sweep timed out locally, and Android build/runtime gates remain unverified.


## V3.2 Batch 42.82 — V3.9 report collection follow-up (2026-12-29)

## Batch 42.82 status
- V3.9 collector source fix implemented and statically verifiable. Android Room report retrieval is not yet runtime-verified; exact-source GitHub Actions rerun remains required.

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
