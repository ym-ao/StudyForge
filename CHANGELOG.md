## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

- GitHub Actions run `52956894754`: user-reported **success**, with build duration **5m27s**. The run confirms the corrected Batch 43.10 source passed the reported CI build. Individual test counts, APK artifact details, signing evidence and physical-device results are not inferred from the short result message.
- The archive-independence guard scans only Python verifier commands actually invoked by `.github/workflows/android-apk.yml`; its actionable diagnostics and synthetic positive/negative probes remain.
- Local static checks: architecture 13/13; current-handoff consistency 179/179; retry handoff regressions 4/4; retry diagnostics 8/8; Batch 43.07 optimization 10/10; CI inventory 4/4 (207 unique commands); changed Python compilation passed.
- Raw historical build logs and archived CI bundles have been removed from this clean delivery. Concise Markdown reviews and benchmark JSON remain. The latest CI result is summarized in `evidence/V3_10_CI_run_52956894754_review.md`.
- No app version, Room schema, backup schema, FSRS/scheduling, package/signing identity or protected original plan changes.

## V3.10 Batch 43.09 — self-excluding archive-identity guard (2026-12-31)

- Fixed the archive-independence guard's self-match false positive.
- Added synthetic regression probes for stale ZIP identity and hardcoded delivery filenames.
- No app/runtime behavior changed.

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

## V3.2 Batch 42.84 — 2026-12-29
Batch 42.86: removed the instrumentation Context.filesDir setup precondition after Actions checkout 62c898d4d84caea21dfcf227861aab40c18d44bb showed 15 StudyDatabaseRuntimeTest cases aborting in @Before. The benchmark now writes optional report files through the target-app Context and keeps marker-first collection with both-package fallback diagnostics. Exact ZIP-to-commit mapping is unproven; V3.9 remains OPEN.

- Fixed `verify_current_handoff_consistency.py` to compare the exact current cumulative ZIP filename in `HANDOFF_FOR_NEW_CHAT.md`, including its Markdown code formatting.
- Preserved the supplied Actions log and documented that the run stopped before Android Gradle stages; no runtime/build results are inferred.

## V3.2 Batch 42.83 — 2026-12-29

- Fixed V3.9 report ownership: the Room benchmark test writes to `InstrumentationRegistry.getInstrumentation().context`; the instrumentation APK ID is explicitly `com.studyforge.app.test`; the collector reads that sandbox and reports installed-package diagnostics if missing.
- Production package remains `com.studyforge.app`. No production behavior or protected schema/version/scheduling invariant changed.
- Exact-source Android CI rerun is still required; no runtime collection success is claimed.

## V3.2 Batch 42.81 — legacy CI verifier follows V3.9 collector (2026-12-29)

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

# Changelog — current source V3.2 Batch 42.81

## V3.2 Batch 42.79 — V3.9 CI verifier compatibility fix (2026-12-29)

- Inspected the Batch 42.78 Actions run `52526328845`. The workflow stopped in `tools/verify_v2_source_integrity.py:134`: an outdated assertion expected `connectedDebugAndroidTest` in workflow YAML even though the task had moved into `tools/run_v39_connected_tests_and_collect.py`.
- Updated the legacy verifier to validate both required wiring edges: the emulator workflow must invoke the Python collector as a single command, and the collector must invoke Gradle `:app:connectedDebugAndroidTest` and retrieve `v39-android-room-performance.json` through ADB.
- The corrected verifier passes locally. The fix does not claim that Android tests, Room benchmarks, lint, JVM tests or APK/release tasks ran; the previous workflow stopped before Gradle execution.
- Protected app version/code, Room/backup schemas, package/signing identity, offline-first behavior, FSRS/scheduling and the original `StudyForge_Plan.txt` remain unchanged. V3.9 remains open pending exact-source CI and evidence inspection; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.78 — repair V3.9 CI benchmark report collection (2026-12-29)

- Fixed the emulator-runner report collection orchestration by moving connected-test execution and Android Room JSON retrieval into a single Python command.
- Added strict report validation for 10k/50k datasets, p50/p95 query timings and exact-once export parity; valid partial reports are retained on connected-test failure.
- Reconciled Actions run 52516832348: Android 15 connected tests passed 117/117, but the report-copy shell block failed after tests. Standalone debug/release APK and signing steps were not completed in that run.
- Preserved the full log and run review. V3.9 remains open pending corrected exact-source CI and artifact inspection; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.77 — V3.9 regression checkpoint preparation (2026-12-29)

- Added a source-anchored V3.9 regression/performance checkpoint specification and a CI-wired readiness guard covering protected app identity, Room/backup lifecycle tests, question-format Study/Practice coverage, Study queue/FSRS, Study Log paging, and required Android CI tasks. Added Android Room 10k/50k instrumentation with query p50/p95, keyset export parity, SQLite page metadata and process PSS capture (one new connected test; expected suite total 117).
- CI now captures both 10k/50k host benchmark reports as JSON and uploads them with JVM XML, lint HTML, APK outputs and the public release certificate SHA-256 fingerprint when signing is configured.
- Reconciled full Batch 42.76 Actions evidence: run 52509671994 checked out commit `0565557dae6d380d53cc9b69c2dad32b8a984c3b`, passed lint, completed 116/116 Android 15 connected tests, and built/uploaded debug and signed release APKs. The JVM task was a cache hit.
- Host SQLite results remain distinct from Android/Room/device profiling. Exact ZIP-to-commit identity and signing fingerprint continuity remain unverified. V3.9 awaits its own exact-source CI run; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.74 — Image Occlusion submit interaction test (2026-12-29)

- Batch 42.73 CI's current workflow log showed the Image Occlusion test reached answer entry but `performClick()` did not move the UI into feedback state. The separately uploaded report ZIP was stale (its XML timestamp predates the workflow).
- Updated the test to scroll the enabled Check labels Button into view and dispatch a real pointer tap. Kept the strict feedback count, locked-field, submit-button removal and per-region grading assertions.
- Added a CI source-verifier contract for the scroll-then-pointer interaction. Focused local verifier passes 58/58; exact Android runtime confirmation is pending Batch 42.74 CI. No production behavior changed.

## V3.2 Batch 42.73 — StudyScreen Compose test host layout fix (2026-12-29)

- Matched the StudyScreen instrumentation host layout to production by wrapping direct StudyScreen mounts in the same full-size parent Column used by StudyForgeApp.
- Root cause was a test-host mismatch, not a confirmed production menu callback defect: the test mounted multiple emitted sibling layout nodes directly at the Compose root, unlike the production parent Column. The full-size content sibling could intercept the pointer tap.
- Preserved the pointer tap, Expanded-state checkpoint, popup and Practice-item checks, answer entry and per-region grading assertions. Added a CI source guard and COMMON_BUGS prevention note.
- Test-only correction. Batch 42.72 CI compiled and packaged both APKs and ran 116 Android 15 tests (115 passed, 1 failed). Batch 42.73 Android CI/runtime confirmation remains pending.

## V3.2 Batch 42.68 — Study options pointer-tap diagnostic (2026-12-23)

- Changed the Image Occlusion Practice Compose test to dispatch a pointer tap to the tagged Study options trigger after Batch 42.67 CI showed the unmerged-tree semantics click still left the trigger `Collapsed`.
- Preserved the trigger click-action assertion, Expanded-state checkpoint, popup and Practice-item waits, and strict answer/grading assertions.
- No production UI behavior or protected data/scheduling/signing invariants changed. Root cause remains unknown; fresh Android CI is required.

## [Unreleased] — V3.2 Batch 42.67

- Updated the Image Occlusion Practice test to select the tagged Study options IconButton in the unmerged semantics tree. The click and Expanded-state assertions remain; this is a test-selector experiment, not a confirmed production fix. Batch 42.66 CI was 113/114 connected tests, with the sole failure at the trigger Expanded-state checkpoint.

- Corrected the Image Occlusion feedback source verifier to accept the existing unmerged-semantics Practice-item click call with `useUnmergedTree = true`.
- Preserved the required tagged Practice-item interaction and click assertion. No production behavior changed. Android runtime validation remains pending.

## V3.2 Batch 42.65 (2026-12-23)
- Repaired five stale current-source metadata and historical selector assertions in the CI handoff-consistency verifier.
- Reconciled current batch headings/source markers across project documentation.
- No production code or runtime behavior changed.

## [Unreleased] — V3.2 Batch 42.64

- Fixed a false-negative in the Study options Compose source verifier: popup-tag queries with `useUnmergedTree = true` are now accepted.
- Added a source guard preserving unmerged popup and Practice-item semantics queries.
- No production behavior changed; Android runtime validation remains pending.

## V3.2 Batch 42.63 — isolate Room persistence and Compose popup semantics (2026-12-23)

Added Room read-back assertions to distinguish fixture persistence from Ordered-mode SQL/repository behavior. Updated the Image Occlusion popup test to query tagged popup nodes in the unmerged semantics tree. Corrected the earlier unsupported timestamp root-cause claim in COMMON_BUGS.md. No production SQL, FSRS/scheduling, schema, signing or user-facing menu behavior changed. Batch 42.62 Android 15 CI remains 112/114; Batch 42.63 runtime verification is pending.

## V3.2 Batch 42.62 — state-transition diagnostics and deterministic queue test fixture (2026-12-21)

Added an independent Expanded/Collapsed state checkpoint to distinguish the Study options trigger callback from DropdownMenu presentation. Stabilized the Ordered-mode Room test by explicitly assigning equal `createdAt` values to the two rows that should reach the ID tie-break. Updated `COMMON_BUGS.md` and handoff instructions. No production queue SQL, grading, FSRS/scheduling or user-facing menu behavior changed. Batch 42.61 Android 15 CI had 112/114 tests passing; Batch 42.62 runtime validation is pending.

# Changelog — current source V3.2 Batch 42.61

## V3.2 Batch 42.61 — instrument the Study options trigger and popup boundary (2026-12-20)

Added stable, non-visual tags to the Study options IconButton and DropdownMenu container. The Image Occlusion Practice test now asserts click semantics on the actual trigger and waits separately for popup visibility and the tagged Practice item. Existing grading assertions remain unchanged. The latest Batch 42.60 run had 113/114 connected tests passing; the underlying popup activation cause is not yet established. Android CI validation for Batch 42.61 is pending.

## V3.2 Batch 42.60 — remove invalid Compose test API import (2026-12-20)

Removed the invalid top-level `onAllNodes` import while retaining the `composeRule.onAllNodes(...)` member call used for popup-root diagnostics. Added an existing-verifier guard and documented the compiler/import lesson in `COMMON_BUGS.md`. No production behavior changed. Android CI validation is pending.


## V3.2 Batch 42.59 — use actionable popup semantics and capture all Compose roots (2026-12-19)

Replaced the disabled `Study mode` heading checkpoint with a wait for the actual tagged Practice menu action. Expanded timeout snapshots to include all Compose semantics roots, including the separate `DropdownMenu` popup root. Preserved the strict Image Occlusion Practice feedback assertions. Added the confirmed lesson to `COMMON_BUGS.md`. No production behavior changed; Android CI validation is pending.

## V3.2 Batch 42.58 — add stage-specific Image Occlusion Compose timeout diagnostics (2026-12-19)

Added stage-specific timeout messages and unmerged semantics snapshots to the three pre-submission Image Occlusion Practice UI waits. This identifies which transition is missing without weakening the existing feedback/grading assertions or changing production behavior. Added the confirmed diagnostics gap to `COMMON_BUGS.md` and extended the existing CI source verifier. Android CI validation is pending.


## V3.2 Batch 42.55 — stabilize Practice-mode menu selection in Image Occlusion UI test (2026-12-18)

- Inspected the complete `StudyForge-full-log.txt` from GitHub Actions run `50325668803`, which checked out commit `af12f693d5a7b2cb6449b1ca792db5938ecb9ee3`. The static verifier inventory, migration/backup/source-contract checks, Kotlin compilation, lint, JVM unit tests, target and instrumentation APK assembly, and the instrumentation DEX gate all passed. The Android 15 emulator booted and executed all **114 connected tests: 113 passed, 1 failed**. The only failure remained `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`.
- The failing action was the test's attempt to find the literal text `Practice` in the overflow menu. The UI source conditionally prefixes the selected menu item with `✓  `. The log does not include a semantics snapshot at this earlier failure point, so it cannot establish whether the menu item was hidden/not opened or merely had the decorated label. In either case, the exact-text selector was brittle and failed before answer entry or grading; this is not evidence of a grading defect.
- Added a stable `study-mode-option-$item` semantics tag to the existing Study mode menu items. The Image Occlusion test now waits for and clicks `study-mode-option-Practice` in the unmerged semantics tree rather than relying on the visible label. The test still verifies the Practice-mode notice, both answer fields, enabled submit action, strict 1-of-2 grading result, per-region labels, and retained input. No queue, grading, FSRS or scheduling behavior changed.
- Extended the existing CI-wired format-rendering verifier and handoff-consistency checks; no new CI command was added. A fresh GitHub Actions run is required to confirm the new selector and all 114 connected tests. The supplied run did **not** pass the connected suite; its exact result is 113/114.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.54 — format-rendering verifier alignment (2026-12-18)

Updated the existing CI-wired format-rendering source verifier to recognize the stable Image Occlusion submit Button tag introduced in Batch 42.53, rather than the obsolete child-text click token. Local format-rendering checks pass 48/48. The supplied CI run stopped before Gradle/Android execution; runtime acceptance remains pending. No production behavior changed.

## V3.2 Batch 42.53 — Image Occlusion Practice-mode test repair (2026-12-18)

Corrected the Image Occlusion Compose regression fixture to serve Practice mode's `All` queue, explicitly select Practice through the Study options menu, and click the tagged submit Button rather than its child Text. Strict feedback assertions remain. Android CI rerun pending; no production behavior changed.

## V3.2 Batch 42.49 — connected-test diagnostics (2026-12-13)

Added rendered Compose text semantics to the Image Occlusion connected-test failure message so GitHub Actions logs expose the actual post-submit feedback. No production behavior changed.

## V3.2 Batch 42.48 — Compose editable-text assertion correction (2026-12-13)

Corrected false-negative Image Occlusion instrumentation assertions by checking the editable field text as a substring while allowing its instructional label. Preserved the diagnostic semantics dump and strict feedback acceptance assertions. No production behavior changed; Android CI validation is pending.

## V3.2 Batch 42.47 — Image Occlusion feedback diagnostics (2026-12-13)

Added stronger input-retention and enabled-action assertions to the Image Occlusion connected test, plus a post-submit Compose semantics dump. Existing grading and feedback acceptance assertions remain intact. This is diagnostic test coverage only; no user-visible production behavior changed.

## V3.2 Batch 42.46 — connected-test regression repairs (2026-12-13)

- The inspected Batch 42.45 Android 15 connected-test XML reports 114 tests, 111 passed and 3 failed; the instrumentation APK Kotlin `Intrinsics` DEX gate passed before emulator startup.
- Corrected the backup round-trip test fixture to use canonical lowercase `latex`, fixed the Ordering test to perform the final move needed to reach the expected sequence, and hardened Image Occlusion multi-field response updates.
- Focused static checks passed. The changes await a fresh GitHub Actions build and connected-test XML; no runtime pass is claimed.

## V3.2 Batch 42.37 — backup verifier visibility matcher repair (2026-12-13)

- Repaired both CI-wired backup source-contract verifiers to recognize `internal suspend fun importBackup(...)` as well as a private declaration, avoiding brittle exact-substring assumptions.
- The supplied CI log showed the cross-record verifier failing immediately after the optional-row verifier passed. Inspection of the actual Batch 42.36 tree also showed the optional-row verifier still contained its old private-only matcher, so both are fixed together.
- No production Kotlin or backup behavior changed; full Android workflow success remains unverified pending a fresh run.

## V3.2 Batch 42.35 — V3.5 Android integration evidence preflight (2026-12-13)

- Added a run-specific checklist for exact ZIP/commit/Actions identity, separate JVM and connected-test XML results, Room/Compose/migration/backup coverage, APK artifacts, signing continuity and benchmark scope.
- Strengthened existing V3.5 readiness and handoff-consistency verifiers. No new CI command or production behavior was added; Android runtime acceptance remains pending.

## V3.2 Batch 42.30 — Multipart, Numerical and Image Occlusion interaction acceptance (2026-12-13)

- Added Compose instrumentation source coverage for revealing all Multipart part answers/explanations, submitting Image Occlusion region labels and inspecting per-region feedback, and checking Numerical Practice grading feedback plus the generated expected answer.
- Added Exam-history Compose coverage for saved Image Occlusion labels and Multipart per-part outcomes. Extended the existing CI-wired question-format renderer verifier; no workflow command was added.
- Static source checks passed: renderer 48/48; Multipart grading 11/11; Image Occlusion 31/31; Image Occlusion feedback 10/10; Numerical Practice UI acceptance 10/10; Numerical regeneration 14/14; Exam history parity 33/33; Exam evaluator parity 10/10; CI inventory 4/4 (201 commands); CI architecture 9/9; handoff consistency 125/125; Python compileall passed.
- Android instrumentation/build/runtime, Room, lint and APK gates remain pending. No production behavior or protected app/schema/backup/FSRS/scheduling/signing/offline-first invariant changed. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.23 — connected-test follow-up: filter counts, dialog actions and investigation highlight (2026-12-12)

- Inspected the latest Android 15 connected-test report: **100 tests, 96 passed, 4 failed**. The failures are limited to one investigation-navigation Compose test, one unread/resolution/search composition test, and two resolved-cleanup dialog tests.
- Corrected the unread-filter regression fixture to use `Open (2)`, matching the UI's documented global resolution-chip count (two open records overall) while unread-only filtering still narrows the visible rows to one. No filter semantics or record state were changed.
- Removed invalid `performScrollTo()` calls from the Cancel and Delete buttons inside `AlertDialog`; dialog actions are not children of the screen's vertical scroll container. Their cancellation/no-callback and confirmation/exactly-once callback assertions remain.
- Made the selected investigation highlight tag a stable wrapper separate from the Card's own stable question tag, and set the latest occurrence ID immediately when opening the investigation. The chronological selection, navigation bounds, and read/resolution immutability assertions remain.
- Updated the three focused source guards to encode these actual UI/test contracts. **This package has not been run on Android instrumentation locally.** The 4 failures are addressed in source, not declared resolved; a fresh GitHub Actions connected-test run must verify the result.
- **Local verification:** all **32 Study Log source verifiers passed**; unread filter **10/10**; clear confirmation **16/16**; investigation navigation **15/15**; runtime regression contracts **20/20**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency **123/123**; Python `compileall tools` passed. The protected original plan checksum is unchanged.
- No Room SQL, migrations, backup/restore, database schema, FSRS/scheduling, app version, package or signing identity changed. Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## V3.2 Batch 42.22 — Study Log connected-test source and layout repairs (2026-12-12)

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

## V3.2 Batch 42.19 — CI verification architecture separation (2026-12-12)

- Split static migration, backup/restore, Study Log and general source guards into distinct CI stages; runtime JVM and Room/Compose tests remain separate.
- Repaired the Study Log search source verifier so valid Compose scroll-then-click chains are accepted.
- Added CI verification architecture and failure-triage documentation. No production behavior or schema changed.

## V3.2 Batch 42.18 — Study Log connected-test follow-up (2026-12-12)

- Corrected the Room test's resolved+unread count to preserve the original resolved-but-unread row.
- Added scroll-into-view behavior to legacy Study Log Compose interactions and Exam-history response assertions.
- Rendered saved Matching/Ordering details independently of optional choices arrays; expanded the regression fixture to cover absent choices.
- Static checks only; fresh Android connected-test run remains required.

## V3.2 Batch 42.16 — Study Log confirmation semantics test stabilization (2026-12-12)

- Investigated the Android emulator failure in `studyLogClearResolvedConfirmationInvokesCleanupOnceAndRetainsUnresolvedEntry`. The production `StudyLogScreen` computes the resolved count from the supplied log rows and renders the expected dynamic confirmation sentence; the test fixture supplies two resolved entries and one unresolved entry. The failure was at the Compose semantics lookup for the exact full sentence, not a reported cleanup callback or data-retention assertion.
- Stabilized the UI assertion by first asserting the confirmation dialog title, then waiting up to five seconds for both the dialog title and expected full confirmation sentence to appear in the semantics tree, and matching that complete sentence as a substring. This accommodates Compose `AlertDialog` semantics that may merge adjacent title/body text into a single node without weakening the expected count or wording. The test still presses “Delete resolved”, checks that the unresolved question remains visible, and verifies cleanup is invoked exactly once.
- No production Kotlin, SQL, database behavior, schema, backup format, app version, FSRS/scheduling behavior, package/signing identity, or offline-first behavior changed. This is a connected-test assertion stabilization, not proof that the emulator test now passes; GitHub Actions must rerun it.
- Local source checks for this batch: focused source guards and Python compilation are recorded in `BUILD_STATUS.md`. Android Gradle, JVM JUnit, connected Room/Compose tests, lint, APK assembly and device acceptance were not run in this container.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

## V3.2 Batch 42.15 — Numerical template Room verifier alignment (2026-12-12)

- Investigated the GitHub Actions migration/backup regression failure in `verify_v32_numerical_template_block_identity.py` (9/11). Both failing checks expected the older `lower(trim(...))` SQL fragments, but the Room catalogue and hydration queries already use the newer ASCII-whitespace-aware `trim(lower(...), char(9) || ... || ' ')` predicate introduced in Batch 42.11. The runtime Room test already inserts a mixed-case kind padded with a tab/newline and exercises both catalogue and hydration paths.
- Updated only the two stale source-verifier expectations to match the exact qualified catalogue predicate (`b.kind`) and hydration predicate (`kind`). The verifier still requires both query paths and the padded legacy-kind runtime fixture; no production SQL, Kotlin, test assertion, database behavior, schema, or scheduling behavior changed.
- Local checks: numerical-template block identity verifier **11/11**; Python compileall passed; handoff consistency and CI inventory results are recorded in this batch. Android Gradle, JVM JUnit, and connected Room/Compose tests were not run in this environment. Previously reported Study Log and Exam-history connected-test issues remain open pending a new connected-test report.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

## V3.2 Batch 42.14 — Numerical Practice catalogue verifier alignment (2026-12-12)

- Updated the stale Numerical Practice source verifier to recognize the DAO's ASCII-whitespace-normalized question type and template block kind while retaining the bounded catalogue assertion. No production code changed.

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

- Inspected the supplied complete GitHub Actions log archive. The migration/backup regression step passed, Android lint passed, and `:app:testDebugUnitTest` passed with **378 tests and 0 failures**. The emulator booted, but connected tests did not start because `:app:compileDebugAndroidTestKotlin` failed.
- Repaired four Android-test source compilation errors without changing production behavior: removed obsolete explicit imports for Compose test APIs that are available as interaction members; replaced a nonexistent bulk DAO insert call with the existing suspend `insertStudyFailureLog` in a deterministic loop; and initially attempted to select the first matching Compose node with `.onFirst()`; Batch 42.10 replaces this unsupported call with indexed collection access.
- Added/updated handoff consistency checks for the instrumentation test source. The new Android-test compilation must be confirmed by GitHub Actions; this environment did not run Gradle/Android SDK or the emulator.
- CI evidence from the supplied run: `:app:lintDebug` **BUILD SUCCESSFUL**; `:app:testDebugUnitTest` **BUILD SUCCESSFUL** (378 tests); emulator boot **successful**; connected test compile **failed before runtime tests**. No Room connected-test pass is claimed.
- Protected app identity/version, Room schema, backup schema, FSRS/scheduling, signing, offline-first behavior and original `StudyForge_Plan.txt` remain unchanged. No phone testing before V3.10.

## V3.2 Batch 42.08 — Numerical placeholder precision and deterministic generation regression (2026-12-12)

- Investigated the two remaining GitHub Actions failures in `NumericalTemplateEngineTest`: the exact same-seed test failed on its rendered-prompt assertion, and the placeholder test failed on its expected prompt text. Both failures shared one root cause: generated variable placeholders were formatted with a hard-coded ten decimal places, yielding values such as `100.0000000000 km` instead of the variable's configured display precision.
- Changed placeholder rendering to call the existing formatter with each variable's own `decimals` setting. Seeded value generation, expression evaluation, stored numeric values, answer grading, and MCQ generation are unchanged. Added regression coverage proving mixed variable precisions render independently (for example, `12.00 km` and `3.0 h`).
- The reported GitHub run compiled unit-test Kotlin and executed 378 tests with two failures. This patch addresses the common source-level cause of both failures; Local verification: Numerical engine source checks **17/17**; Numerical MCQ **11/11**; Numerical integration **10/10**; Numerical Practice **15/15**; template block identity **11/11**; template lifecycle **15/15**; handoff consistency **82/82**; CI inventory **4/4 (199 commands)**; Python `compileall` passed. Direct Kotlin/JVM compilation and smoke passed **5/5 assertions** (same-seed repeatability, exact prompt, exact explanation, answer value and mixed variable precision). The full Android JUnit task must still be rerun in GitHub Actions; no post-fix JUnit pass is claimed. Kotlin nullable-receiver diagnostics in `QuestionVersionRulesTest` are warnings, not the cause of this test-task failure.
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

- Updated `verify_backup_optional_row_recovery.py` to validate the actual bounded, completeness-guarded deletion loops instead of obsolete `forEach` source spelling.
- Preserved all backup safety assertions; focused verifier now passes 66/66. No production or schema behavior changed.

## V3.2 Batch 42.03 — Kotlin compile regression repairs (2026-12-12)

- Fixed the missing `QuestionFormatRegistry` and `BackupQuestionIdentityRules` imports in `StudyForgeApp.kt`, resolving the reported unresolved references and the dependent type-inference diagnostic.
- Replaced suspend DAO member references passed to ordinary `forEach` with direct suspend calls inside the existing `importBackup` suspend function, for content-block and question-part cleanup.
- Supplied the required `read = true` argument to the Study Log matching-read repository call.
- Replaced invalid `JSONObject` property access (`region.label`) with `region.optString("label")` in saved Image Occlusion history rendering.
- Added CI-wired `verify_v32_kotlin_compile_regressions.py` (7/7). Focused existing checks passed: backup question identity 8/8, Study Log paged UI 23/23, Image Occlusion 31/31, Image Occlusion feedback 10/10, Image Occlusion geometry 11/11, handoff consistency 73/73, CI inventory 4/4 (199 commands), and Python `compileall`.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This container has no Gradle executable or checked-in wrapper, Android SDK or ADB. The supplied GitHub failure is the reported pre-fix compile evidence; the repairs are not yet certified by a new Android build.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` change. App 2.1.24/code 28, Room schema 17 and backup schema 15 remain protected. Continue V3.5/V3.9/V3.10 checkpoints; no phone testing before V3.10.

## V3.2 Batch 42.00 — root Markdown inventory diagnostics (2026-12-11)

- Strengthened the handoff-consistency CI guard to validate the exact 13 maintained root Markdown documents, catching both unexpected stale files and missing required documents. CI failure output now names the precise files to add/remove.
- No app runtime, database, backup, FSRS, signing or offline-first behavior changed.

## V3.2 Batch 41.98 — V3.5 CI source-preflight guard alignment (2026-12-11)

- Reconciled eleven stale CI source verifiers with the current bounded Study Log UI, canonical question-format routing, Numerical template query, retry identity, export projection and multipart accessibility implementation. Added a 9/9 CI-wired preflight alignment guard; inventory is 197 Python commands.
- This is source-verifier alignment, not Android build/runtime acceptance. The current ZIP must be pushed before V3.5 GitHub Actions verification.

## V3.2 Batch 41.97C — Study Log performance evidence and documentation closure (2026-12-11)

- Added a CI-registered 10k/50k host SQLite benchmark for Study Log keyset pages, full SQL filters, global/category aggregates, incident history/summary, bulk resolve+read and complete exact-once export.
- Recorded measured host query plans and timings in `docs/reference/STUDY_LOG_BENCHMARK_RESULTS.md`; no speculative Room index or schema migration was added.
- Reconciled the pagination design and acceptance docs to the implemented database-backed screen and Room schema 17. Android Room/emulator profiling remains pending at V3.5/V3.9; phone acceptance remains V3.10.

---

## V3.2 Batch 41.97B — Study Log database-backed UI migration (2026-12-11)

- Replaced the production full-history observer with 50-row keyset paging and SQL-side resolution, unread, category, relative/custom date, search and sort filters.
- Moved global totals, category/recurrence/incident summaries and trend comparisons into Room aggregate projections. Incident navigation remains independent of the loaded page; incident comparison remains available.
- Preserved global, matching and visible-page action scopes. Resolve-and-mark-read is atomic. Complete diagnostics and privacy-conscious exports iterate bounded chunks inside a consistent Room read transaction.
- Added Room and Compose regression source and CI verifier `verify_v32_study_log_paged_ui.py` (23/23); all 32 focused Study Log verifiers passed. Android runtime/build gates remain pending V3.5/V3.9; phone acceptance remains V3.10.

---

## V3.2 Batch 41.87 — complete question-version recovery semantics (2026-12-10)

- Extended saved-version preflight to reuse the complete authoring validators for MCQ/True-False answer membership, Cloze deletion syntax, Numerical template presence/codec/placeholders, required Derivation blocks, Multipart parts, Image Occlusion media, and existing Multi-select/Matching/Ordering/rich-block rules. A damaged historical snapshot can no longer pass merely because its remaining blocks are individually valid.
- Hardened historical Multipart restoration: absent legacy grading fields retain documented defaults, while present-but-malformed points/tolerances remain invalid and are rejected instead of being silently replaced with permissive defaults.
- Corrected editor collection state after version restore so it reflects only collection links that survived the transaction's deleted-collection filtering.
- Added JUnit regression source for valid/missing/undefined-variable Numerical templates, malformed Cloze, missing Multipart parts, invalid points/tolerances, legacy snapshots with absent grading fields, and MCQ answer membership. Added CI verifier `verify_v32_version_snapshot_semantic_completeness.py` (**15/15**).
- Focused source verifiers passed: version snapshot integrity **12/12**, backup version identity **26/26**, restore ordering **13/13**, collision remap **12/12**, idempotent restore **11/11**, backup payload semantics **17/17**, new snapshot semantic completeness **15/15**, CI inventory **4/4** with **186** unique Python commands. Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The JUnit cases are regression source only; source verifiers do not prove Android runtime behavior. The full 186-command suite was not run as one sweep.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

---

## V3.2 Batch 41.85 — Numerical template lifecycle hardening
- Standardized legacy numerical-template content-block identity across authoring, persistence, import, editor and Room query paths, including padded/mixed-case kind values. Added unit/Room regression source and CI verifier.

## V3.2 Batch 41.8 — Forgotten-question recovery queue (2026-12-09)
- Added a dedicated Forgotten Study mode backed by Room (`lapseCount > 0`), ordered by lapse frequency, incorrect-answer count, due time and stable ID.
- Added the mode to Study chips/overlay navigation and saved sessions. Opening the queue is read-only; FSRS changes only when the learner chooses a rating.
- Added a unit query-contract regression, Room instrumentation regression and a 13-check CI-wired source verifier. Android runtime execution remains pending CI. No schema/version/FSRS/signing/plan changes.

## V3.2 Batch 41.7.44 — Study Log final completion and polish (2026-12-09)
- Added custom inclusive local-calendar date-range filtering with `YYYY-MM-DD` inputs, timezone-aware day boundaries, invalid/partial/reversed-date handling, filter/search/sort/export composition, independent clear, and integration with quick presets, Reset view and incident investigation. Invalid custom input shows no entries instead of silently removing the filter.
- Pruned stale recurring-incident comparison selections and closes investigation navigation when source incidents are removed. Existing bulk actions remain scoped to the narrowed visible subset.
- Added two Compose regressions and CI-wired `verify_v32_study_log_final_polish.py` (20 checks). All 28 focused Study Log verifiers passed 361/361; Python compileall passed; standalone Kotlin/JVM date helper smoke passed 5/5; format rendering passed 33/33. Android compile/instrumentation remain CI gates. No schema, persistence, FSRS, retry, release identity or plan changes. This is the final planned Study Log batch unless a concrete defect is found.

## V3.2 Batch 41.7.43 — Study Log recurring-incident comparison (2026-12-09)

- Added read-only comparison of up to two recurring question/category incidents, including occurrence counts, resolved/unresolved counts, elapsed span and deterministic persistence comparison. Added selection, replacement/removal, clear action and Compose regression; wired a 13-check source verifier into Android CI.
- Corrected privacy-conscious summary export to report the recurring-question-group count as a number.
- Focused Study Log source checks passed 341/341 across 27 scripts; Python compileall and format rendering 33/33 passed. Android compile/instrumentation remain CI gates. No schema, persistence, FSRS, retry, release identity or plan changes.

## V3.2 Batch 41.7.42 — Study Log recurring-incident investigation navigation (2026-12-09)

- Added **Investigate latest** for recurring question/category incidents, a Previous/Next navigator across all related records, automatic scroll-to-target, latest-position indication, active-record highlight and Close.
- Opening an incident clears only presentation filters/search/sort that could hide related entries. Stable occurrence IDs are retained in the read-only timeline model; no record, read/resolved, retry, persistence or FSRS state is changed.
- Added Compose navigation regression and a 15-check CI-wired verifier; extended timeline coverage and refreshed the sort verifier. All 26 focused Study Log verifiers passed 328/328; Python compileall and format rendering 33/33 passed. Android compilation/instrumentation remain CI gates.

## V3.2 Batch 41.7.41 — Study Log recurring incident investigation timeline (2026-12-09)

- Added a chronological investigation view for repeated exact question/category incidents, including first/latest timestamps, resolved/unresolved counts and the latest three occurrences in order. Up to five deterministic groups are displayed in the expanded Failure insights panel.
- Added a Compose regression and a 16-check source verifier wired into Android CI; refreshed the sort verifier for the additional stable chronological ordering.
- Study Log source verifiers passed 311/311 across 25 scripts; Python compileall passed. Android compilation and instrumentation remain CI gates. No persistence, schema, retry, FSRS, scheduling, app identity or navigation changes.

## V3.2 Batch 41.7.37 — Study Log failure trends (2026-12-09)

- Added aggregate daily failure counts for the last seven days, a comparison against the previous seven days, and deterministic recent category counts inside the existing collapsed Failure insights panel. Future-dated records are excluded; trend insights explicitly use all log entries independent of active list filters.
- Added a Compose regression for period comparison, daily buckets, increasing trend and category frequency, plus a 14-check source verifier wired into Android CI.
- No persistence, schema, retry, read/resolved, FSRS, scheduling, app identity or navigation changes. Android compilation/instrumentation remain CI gates.

## V3.2 Batch 41.7.29 — Study Log mark visible resolved (2026-12-09)

- Added `Mark visible resolved (n)` for narrowed Study Log results; only unresolved IDs in the current visible result are passed to the existing resolution callback.
- Added count-aware accessibility semantics, a Compose regression protecting already-resolved and filtered-out entries, and an 11-check verifier wired into Android CI.
- Kept the bulk-action row horizontally scrollable for narrow screens. No schema, backup, FSRS, scheduling, app identity or navigation changes.
- Study Log source verifiers passed 152/152; adjacent architecture/format, release, backup, source-integrity and static acceptance-preparation checks passed. Android build/instrumentation remain CI gates.

## V3.2 Batch 41.7.28 — Study Log mark visible unread (2026-12-09)

- Added `Mark visible unread (n)` for narrowed search/filter results containing read entries; it marks only read IDs in the visible set. Existing per-entry and global read actions remain unchanged.
- Added a Compose regression for search + Resolved filter composition and a 10-check source verifier wired into Android CI.
- Focused checks passed 187/187 across 15 scripts; release, backup, V2 integrity, V3 static acceptance-preparation and Python compile checks passed. Android compile/instrumentation remain CI gates.

## V3.2 Batch 41.7.26 — Study Log mark-unread action (2026-12-08)

- Added a per-entry `Mark unread` action for read Study Log entries; unread entries retain `Mark read`. Both states have question-specific accessibility descriptions.
- Added a Room DAO update for the selected log's `isRead` flag only; resolution/retry state and database schema are unchanged. Added a Compose state-transition regression and a 10-check verifier wired into Android CI.
- Study Log focused verifiers passed 131/131 across 12 scripts; Python compileall passed. Android compile/instrumentation remain CI gates.

## V3.2 Batch 41.7.25 — Study Log filtered bulk diagnostics export (2026-12-08)

- Added `Copy visible (n)` to copy the exact current Study Log result set after resolution, unread, search and sort filters. The report contains a count and complete per-entry diagnostics.
- Added a Compose clipboard regression proving filtered-out records are excluded and an 11-check source verifier wired into Android CI.
- Focused checks passed 185/185; release metadata, backup schema and Python compile checks passed. Android compilation/instrumentation remain CI gates. No protected version, schema, migration, FSRS, signing, navigation or original plan changes.

## V3.2 Batch 41.7.23 — Study Log expandable diagnostics (2026-12-08)

- Added per-entry Show/Hide details controls so long question prompts and failure messages can be inspected in full without making every Study Log card taller by default.
- Expanded details include full question ID and failure category; expansion is independent per log entry and exposes accessible expanded/collapsed state.
- Added a Compose expansion/collapse regression and a 10-check source verifier wired into Android CI. Android compilation and instrumentation remain CI gates.
- No persistence, schema, scheduling, retry, version, signing, navigation or original plan changes.

## V3.2 Batch 41.7.11 — bounded-load contract hardening (2026-12-08)

- Strengthened BoundedLoad regression tests for timeout cancellation cleanup, exception-to-failure mapping, safe fallback messages and invalid timeout rejection.
- Added a CI-wired static contract verifier. No production runtime behavior or persistence/scheduling identity changed.

## V3.2 Batch 41.7.7 — Study loading and in-place retry UI (2026-12-07)

- Responded to the Batch 41.7.6 follow-up Actions log: fixed the Android-test Kotlin compile error at `StudyQuestionFormatRenderingTest.kt:137:73` by replacing the invalid collection-level `assertDoesNotExist()` with `fetchSemanticsNodes().isEmpty()`.
- Changed the actual Study screen loading experience. The parent question remains visible while only Derivation/Image Occlusion details or Multipart child parts load. A local spinner/progress bar and clear status appear in the corresponding area; retry actions are `Retry details` or `Retry parts`.
- Retry invalidates only the failed payload source, not the whole question or healthy supplemental cache. Missing/invalid required Derivation and Image Occlusion payloads are surfaced as recoverable errors rather than a blank success state.
- Added gated Compose regression tests for Derivation and Multipart retry, checking that the question card/prompt remains visible during the retry and the structured content appears after the load completes. Added missing-required-Derivation recovery coverage.
- Focused verifiers: renderer 32/32; Study loading 23/23; Python compileall passed. Android build/emulator tests/APK remain unverified because local toolchain bootstrap timed out during `apt-get update`; rerun GitHub Actions before treating this as accepted.
- No app version/code, schema, migration, FSRS/scheduling, signing/package identity, navigation identity or original plan changes.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

## V3.2 Batch 41.4 — Study workspace navigation and question transitions (2026-12-03)

- Replaced the persistent bottom navigation bar with a vertical left NavigationRail. Review and Numerical Practice now have distinct rail destinations; the Study section choice is owned by app-level state.
- Moved Study modes into a compact top-right dropdown and saved-session selection/edit/delete into a second dropdown; saved-session creation remains available. Removed the stacked in-page Study section chips and retained the Study-focused header-free layout.
- Added current/next rich-content prefetch with a bounded two-question cache, including Multipart child parts. Scroll resets to the top as the active question changes. The goal is to remove the per-question empty-card/database-read flash seen in the user's recording without adding costly transition animation.
- Updated navigation, Study performance, saved-session and V2 source-integrity verifiers. All 78 Python CI verifier commands and the scalability benchmark passed; two legacy source-contract checks were aligned to bounded prefetch and passed again. Android lint/Compose compile, JUnit, Room instrumentation, APK and device checks remain pending CI; see `docs/archive/LEGACY_BATCH_RECORDS.md`.
- Prepared the next content milestone: General MDCAT Physics numerical coverage based on the PM&DC Uniform Curriculum MDCAT 2025 (the PM&DC notice dated 19 May 2026 states it applies to MDCAT 2026). All 16 Physics units and candidate numerical template families are documented in `docs/reference/MDCAT_GENERAL_PHYSICS_NUMERICAL_COVERAGE_PLAN.md`. This is a plan only; templates are not yet bulk-authored.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

## V3.2 Batch 41.3 — Numerical template lifecycle and Exam generation (2026-12-03)

- Fixed case-sensitive decoding of `numerical_template` blocks after Library normalization had persisted them as `NUMERICAL_TEMPLATE`; legacy uppercase blocks are now supported, and new saves use the canonical lowercase kind. Numerical payloads retain their 65,536-character limit.
- Made Numerical Draft review cards tappable to open the matching Library editor, and made the Numerical editor reject missing/invalid template payloads.
- Exam now admits only Verified, decodable and generatable Numerical templates. Bounded deterministic retries keep prompt substitution, optional MCQ choices, answer and grading on one actual attempt seed; numeric-entry fallback prevents a valid generated question from becoming unusable when MCQ choice labels cannot be built.
- Added codec/normalization/Question Pack/Room lifecycle regression coverage and updated the MCQ-flow source verifier. All 77 workflow Python verifiers passed (the separate scalability benchmark was not run); focused Kotlin engine/attempt smoke passed. Android build/JUnit/Room/device acceptance remains pending GitHub Actions. No schema/version/FSRS/signing/original-plan changes.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.

---

## V3.2 Batch 41.2.2 — Typed-format Exam verifier alignment (2026-12-02)

- Fixed the Matching/Ordering source-contract check that still expected hard-coded type names in `StudyDatabase.kt`. Exam eligibility is intentionally registry-driven: Matching and Ordering are registered with `examSupported = true`, `QuestionRepository` passes `QuestionFormatRegistry.examSupportedTypes()`, and the DAO query applies `lower(q.type) IN (:examSupportedTypes)` for Exam mode.
- Audited the adjacent Image Occlusion verifier and found the same stale assumption. Updated it to verify Image Occlusion's registry registration, Question Pack v1 exclusion, repository wiring and parameterized DAO predicate rather than expecting a literal type name in SQL.
- No production Kotlin, SQL, Room schema, migration, backup, FSRS/scheduling, app version, package/signing identity or original plan was changed. Only two Python source verifiers plus documentation, verification logs and checksums changed.
- Focused results: Matching/Ordering 27/27; Image Occlusion 31/31. All 77 Python commands listed in `.github/workflows/android-apk.yml` passed locally, including the 10k/50k scalability benchmark. `python3 -m compileall -q tools` passed. Full transcript: `BUILD_STATUS.md`.
- This is not a complete Android CI result. Gradle and `./gradlew` are unavailable in this environment, as are Android SDK/ADB. Android compilation, lint, JUnit, Room instrumentation, APK build and physical-device verification were not run. GitHub Actions must still confirm those gates.

## V3.2 Batch 41.2 — Typed question-format routing (2026-12-01)

- Added a central question-format registry with canonical type, explicit processor identity, destination, Question Pack v1 eligibility and Exam eligibility. Question Pack v1 now accepts only registered/importable formats; Image Occlusion remains on its existing processor and is excluded from this pack format.
- The Room standard Review queue now uses the registry's standard-review allow-list, so Numerical and unknown/unregistered formats cannot enter or crowd out ordinary Review. Exam uses its own registry-backed allow-list and preserves the multipart-child exception. Hydrated saved queue IDs are checked against the router again.
- Numerical template blocks no longer fall through to generic rich-text rendering. Numerical Practice now loads Draft and Verified templates into separate `Needs review` and `Practice` lanes. Only Verified templates generate values and accept graded answers; Drafts show their equation/variable summary and verification instructions.
- Added unit and Room runtime regression-test source, plus a CI-wired format-routing verifier. No Room/backup schema, app version, FSRS/scheduling, signing, package identity or original plan changes.
- Targeted static verifiers: routing 15/15, Question Pack 27/27, numerical integration 10/10, numerical practice 15/15, Study/Exam numerical flow 11/11, accessibility 16/16 and recovery/accessibility 9/9. Standalone registry Kotlin smoke and SQLite routing-predicate smoke passed. Android Gradle build, lint, JUnit, Room instrumentation, APK and physical-device verification were not run because Gradle/Wrapper and Android SDK/ADB are unavailable. See `docs/archive/LEGACY_BATCH_RECORDS.md`.

## V3.2 Batch 41.1 — Numerical Question Pack and multipart Study correction (2026-12-01)

- Fixed both malformed numerical placeholder regexes by escaping the closing brace. This restores validation of declared `{variable}` placeholders and substitution in generated prompts/explanations. Added a Kotlin regression test for generated values and placeholder substitution.
- Corrected the speed/distance/time example to rely on the numerical engine's variable-unit suffix, avoiding duplicated units such as `100 km km`.
- Normal Study now loads persisted multipart child rows and displays each part prompt, point value, answer and explanation on reveal; the parent placeholder answer is no longer shown. Exam's existing per-part input/grading flow remains unchanged.
- Numerical Drafts now explain that they require local review and the template's Verified status before appearing in Numerical Practice. The Question Pack preview warns about this Draft/re-verification boundary.
- Added a 17-entry regression pack with fresh `sfq41b-` IDs (avoiding collisions with questions imported from the earlier Batch 41 test), all 10 supported types, valid numerical and multipart examples, four invalid cases, one intentional in-pack duplicate, Image Occlusion rejection and an unsupported rich-content block. The numerical preview should now classify the valid numerical case as ready (10 valid / 4 invalid overall for this fixture); confirm the counts on-device after installing the updated APK.
- Updated stale source verifiers for the new safe numerical state messaging and the changed answer-rendering structure. No Room schema, backup schema, app version, FSRS/scheduling, migration, signing or V4 scope changes.
- Static CI verifiers: 75/75 passed; Question Pack verifier: 27/27. Standalone Kotlin numerical-engine smoke compile/run passed, including formula result and prompt/explanation substitution. Host SQLite scalability benchmark passed at 10k and 50k rows.
- Android Gradle compile, lint, JUnit, Room instrumentation, APK build and physical-device verification were not run in this environment; Batch 41.1 remains pending GitHub Actions and device acceptance.

## V3.2 Batch 37 — Unit-test Kotlin compile-error remediation (2026-11-28)

- Fixed the three missing `answer` constructor arguments in `QuestionVersionRulesTest.kt` reported by `:app:compileDebugUnitTestKotlin`. No production code or schema changed.
- 73/73 non-benchmark Android-CI Python checks passed in bounded runs; workflow benchmark command 31 was not rerun. Python compileall passed.
- Actual Gradle unit-test compile/run remains unverified; rerun GitHub Actions. See `docs/archive/LEGACY_BATCH_RECORDS.md` and `BUILD_STATUS.md`.

## V3.2 Batch 36 — Android Kotlin compile-error remediation (2026-11-28)

- Addressed the source causes identified by the user-reported `:app:compileDebugKotlin` failure: required `QuestionEntity.answer`, Compose heading/live-region/state-description/role imports, correct foundation `selectableGroup` import, missing backup validator imports, and a Matching encoder overload for the UI's map-shaped selections.
- Updated the two stale static verifiers to assert the correct Compose extension imports and usage. All 74 Python commands wired into Android CI passed locally, including the synthetic 10k/50k scalability benchmark. Full transcript: `BUILD_STATUS.md`.
- Android Gradle/Kotlin/Compose/KSP compilation and lint were not rerun because this environment lacks Gradle/Wrapper and Android SDK, and has JDK 21 rather than required JDK 17. The next GitHub Actions run must confirm `:app:compileDebugKotlin` and `:app:lintDebug` pass. V3 acceptance remains open.
- No schema, app version, FSRS/scheduling, signing, package identity or original `StudyForge_Plan.txt` changes.

## V3.2 Batch 35 — Image Occlusion and multipart accessibility parity (2026-11-28)

- Study Image Occlusion per-region grading results now expose a descriptive screen-reader label and polite live-region semantics, in addition to the existing aggregate score announcement.
- Timed Exam Image Occlusion now exposes its instruction as a semantic heading, announces the number of labels entered, and reports whether each region field is unanswered or has an answer.
- Timed Exam multipart sections now announce each part's ordinal and point value, group multiple-choice options with `selectableGroup()` semantics, expose answered state on free-response fields, and announce the answered-parts count politely.
- Added `verify_v32_image_multipart_accessibility.py` (12/12) and wired it into CI. Refreshed three stale static verifier expectations: Cloze import accepts answer-less Matching rows, multipart headings now include ordinal/points descriptions, and the additional multipart radio group increases selectable-group count. All 74 CI-wired Python checks passed; the scalability benchmark was run separately from the bounded verifier batches.
- Static source checks only. No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, GitHub Actions run, APK or physical-device/TalkBack test was performed.
- No Room/backup schema, app version, FSRS/scheduling, signing, package identity or original blueprint changes. Protected values remain app 2.1.24/code 28, Room 16, backup 15.

## V3.2 Batch 34 — Matching radio-group accessibility (2026-11-28)

- Grouped each Matching prompt's mutually exclusive choices with Compose `selectableGroup()` semantics in Study and timed Exam.
- Matching prompt headings now announce their pair position and dynamic current response (“Matched with …” / “No match selected”); individual radio descriptions and selected states remain.
- Added a 10-check source-contract verifier and CI wiring. Full V3 static verifier sweep passed 50/50 scripts, all 50 wired into CI. Android/TalkBack runtime validation remains pending.

## V3.2 Batch 33 — Ordering position accessibility (2026-11-28)

- Study and timed Exam Ordering rows now expose the current item position and total sequence length as accessibility state. The position is derived from the rendered order, so it updates when an item is moved. Existing move controls and disabled first/last boundaries are preserved.
- Added `verify_v32_ordering_position_accessibility.py` (10/10) and wired it into Android CI. Full V3 static verifier inventory passed 49/49; 596 explicitly counted assertions across 47 scripts plus two additional pass gates; all 49 are wired into CI. TalkBack runtime validation remains pending.

## V3.2 Batch 32 — Exam results accessibility (2026-11-28)

- Exam setup/results titles and per-question result labels are semantic headings.
- The completed score summary announces points, weighted percentage, marked count and unanswered count together as one polite live region.
- Added a 10-check static verifier and CI wiring. Full V3 static verifier inventory passed 48/48; Android/TalkBack runtime validation remains pending.

## V3.2 Batch 31 — Study feedback accessibility (2026-11-28)

- Study Multi-select, MCQ/True-False and Numerical correctness feedback now announces politely; numerical-template errors are announced too.
- Revealed answers and explanations are live regions, with semantic Answer/Explanation headings.
- Added a 12-check verifier and CI wiring. Full V3 static inventory: 47/47 scripts passed. No Android/TalkBack runtime tests were run.

## V3.2 Batch 30 — Explicit choice-control semantics (2026-11-28)

- Custom single-choice cards across Study and Exam now expose the RadioButton role while preserving option labels and selected/correctness state.
- Expandable Exam-history rows expose the Button role, attempt identity and expanded/collapsed state.
- Added a 10-check static verifier and CI wiring. Merged V3.1 expression-precedence and scientific-notation parser fixes, their regression test source and CI verifiers into the same cumulative tree. Full V3 static inventory: 46/46 scripts passed; standalone Kotlin parser smoke harness: 14/14. Android/Compose/TalkBack runtime validation remains pending.

## V3.2 Batch 29 — Numerical template editor accessibility (2026-11-28)

- Improved semantic headings, preview announcements and Draft/Verified status semantics in the numerical-template authoring surface. Added an 8-check verifier and CI wiring. V3 verifier group: 43/43 passed.

## V3.2 Batch 28 — Library accessibility (2026-11-28)

- Improved TalkBack semantics and 48dp touch targets for Library question actions, selection state, result counts, loading failures and empty results.
- Added a 10-check static verifier and CI wiring; refreshed two stale V3.1 source assertions. V3-specific static verifier group passes 42/42.

# V3.2 Batch 21 — Advanced backup preflight integrity (2026-11-27)

- Added `BackupAdvancedIntegrityRules` to validate imported advanced records before opening the Room transaction. It rejects duplicate question/content-block/part/version IDs, orphaned content blocks/parts/question versions, and duplicate per-question content-block or multipart positions that would otherwise violate Room uniqueness constraints or be silently collapsed.
- Wired the preflight into JSON backup import after all advanced records and question-version snapshots have been parsed/validated, but before `database.withTransaction`; failures include a specific integrity reason and leave existing user data untouched.
- Added five focused JUnit source test methods covering valid records, duplicate question IDs, orphan references, duplicate advanced IDs/positions, and duplicate version IDs. Added `verify_v32_backup_advanced_integrity.py` (12 source-contract checks) to Android CI static verification.
- All eighteen V3.2 static verifiers pass **275/275 source-contract checks**. JUnit source is not executed. No Gradle/Compose build, lint, Room instrumentation, emulator, CI run, APK, or physical-device test was performed; keep these deferred to the agreed halfway checkpoint.
- No Room schema/migration (16), JSON backup schema (15), app version/versionCode (2.1.24/28), FSRS/scheduling, signing, or original StudyForge blueprint changes. Existing export shape and legacy schema acceptance remain unchanged.

---

# Changelog — V3.2 Batch 19 (2026-11-27)

- Numerical Practice "New values" now deterministically generates a distinct valid variant when possible, rather than risking a repeated variant from a wall-clock seed.
- Fixed/over-constrained templates display an actionable error and offer Next equation recovery.
- Numerical Practice resets transient answer state on regeneration and clamps queue indices after filtering/restoration.
- Added deterministic generation and fixed-template regression test sources plus a 14-check static source verifier in the Android workflow.
- Hardened authoring type transitions: Ordering arrays are not treated as Multi-select sets, exact option carryover is enforced, and advanced encoded answers are rendered as readable text when switching types. Added five regression test sources and a 13-check static verifier.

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

# V3.2 Batch 17 — Question-version snapshot integrity (2026-11-27)

- Added `QuestionVersionRules.validateSnapshot`, which reconstructs a saved version and runs the same canonical validators used for live/imported content: Multi-select, Matching, Ordering, Image Occlusion geometry/media/alt text, Derivation blocks, all content blocks, and multipart fields.
- JSON backup import now validates every imported question-version snapshot before entering the Room transaction. A malformed advanced snapshot aborts the import instead of being stored as a latent invalid version.
- Manual version restore validates the saved snapshot before opening its database transaction, preventing invalid historical content from replacing a valid live question.
- Added focused JUnit source cases for valid/invalid Multi-select snapshots, malformed Matching, malformed Derivation, missing Image Occlusion media, and question identity mismatch. Added `verify_v32_version_snapshot_integrity.py` (12 source-contract checks) to CI.
- All thirteen V3.2 static verifiers pass **209/209 source-contract checks**. JUnit source is not executed. Android Gradle/Compose build, lint, emulator, CI, APK and physical-device checks remain deferred to the agreed halfway checkpoint.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS/scheduling, signing, or original StudyForge blueprint changes.

# V3.2 Batch 15 — Advanced question response-state accuracy (2026-11-27)

- Timed Exam now counts a structurally valid partial Matching assignment as answered, while rejecting unknown keys/values and duplicate right-side assignments.
- Untouched Ordering questions no longer count as answered merely because the UI displays an initial sequence. A saved sequence counts as answered even if the learner deliberately restores the displayed starting order.
- Exact Matching and sequence-sensitive Ordering grading remain unchanged; no partial credit was introduced.
- Added focused JUnit source regressions and `verify_v32_advanced_response_state.py` (12/12), wired into Android CI static verification.
- All eleven V3.2 source verifiers pass: **182/182 source-contract checks**. JUnit/Android/CI/device execution remains deferred to the halfway checkpoint.
- No Room/backup schema, app version, FSRS, scheduling, signing, or original blueprint changes.

## V3.2 Batch 11 — 2026-11-27

- Study Image Occlusion now provides ordered per-region formative feedback after Check, including correct count, submitted and expected labels, and Correct/Incorrect/Unanswered status.
- Added reusable per-region grading helper, regression test source, and CI source-contract verifier (9/9).
- All eight V3.2 static verifiers pass (146/146). Android/JUnit/device verification remains deferred to the halfway checkpoint.

## Current update — 2026-11-27 (V3.2 Batch 9 — Image Occlusion and Diagram Labelling)
- Added an Image Occlusion question type using existing question fields and content blocks: `optionsJson` stores region IDs and normalized image-relative rectangles (x/y/width/height percentages); `answer` stores the canonical region-ID→correct-label JSON map; an existing embedded IMAGE content block stores image bytes and accessible alt text.
- Added structured region authoring syntax (`id|x|y|width|height|correct label`), coordinate/ID/label bounds, diagram preview with numbered occlusion masks, and mandatory embedded image + alt text validation.
- Added reusable diagram renderer with rectangular masks positioned over the offline image; Study learners type labels for each numbered region, check the complete response, and then see the correct labels. Exam eligibility, response entry, exact grading, readable result review, and encoded history snapshots support the new format.
- Backup/version history already persist content blocks and existing question fields; JSON backup restore now validates region geometry, answer mapping, embedded image bytes, and alt text before the import transaction. No Room or backup schema migration.
- CSV/Anki TSV intentionally omit Image Occlusion because those portable text formats cannot carry embedded image media/geometry; export reports the omitted count and import explains that JSON backup is required.
- Added `ImageOcclusionRulesTest.kt` (not run) and `tools/verify_v32_image_occlusion.py` (20/20 source-contract checks). The complete V3.2 source verifier set passed locally.
- Android Gradle/Compose compilation, lint, JUnit, emulator, CI, APK and physical-device testing remain deferred until the agreed halfway checkpoint. Do not treat source checks as Android build/runtime evidence.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling or signing changes. Scoring is exact all-regions matching; no partial credit in this batch.

## 2026-11-27 — V3.2 Batch 8: Matching and Ordering
- Added Matching and Ordering question types with canonical JSON answer payloads and validation.
- Added authoring fields/previews, Study interactions, exact-set/sequence grading, timed Exam support, result review, and saved attempt history.
- Added CSV import/export validation and JSON backup pre-restore validation; no schema migration.
- Source-contract verifier passed 26/26; JUnit/Android/emulator/CI/device testing intentionally deferred.

## 2026-11-27 — V3.2 Batch 7 — Multi-select questions
- Added a new Multi-select question type with JSON-array correct-answer storage in the existing answer field and exact-set grading.
- Added editor correct-option checkboxes, learner preview and validation, Study/Exam multi-answer selection, Exam eligibility/scoring/results, Library and Study-session type filters, and CSV interchange validation.
- Exam snapshots store readable and encoded response/correct-answer sets, and history marks each correct/selected option. Malformed multi-select questions are excluded from timed exams, and JSON backup import validates the option/answer set before writing.
- Added JUnit regression source and `verify_v32_multiselect.py` (21/21). JUnit and all Android/device testing remain deferred to the halfway checkpoint.
- No Room/backup schema, app version, FSRS, signing, or original plan changes. Multi-select is all-or-nothing; no partial credit in this batch.

## 2026-11-27 — V3.2 Batch 4
- Added structured derivation authoring for all five step fields, equation preview, validation, learner preview, and add/remove/reorder controls.
- Kept the existing serialized content format and legacy compatibility; no schema or backup change.
- Static source checks passed. Android/JUnit/emulator/device verification deferred to the planned halfway checkpoint.

## 2026-11-27 — V3.2 Batch 3
- Added derivation progress tracking, sequentially unlocked numbered step navigation, revisiting completed steps, per-step attempt counts, and an all-steps completion state.
- No schema, backup, version, FSRS or signing changes. Android verification deferred to the planned halfway checkpoint.

## Unreleased — V3.0 Batch 7 (2026-11-26)

- Study now loads rich content only for the active question; Exam loads multipart parts only for its bounded active question snapshot. Removed the corresponding root full-table observers.
- Added bounded Room multipart hydration and instrumentation test source.
- Added synthetic SQLite 10k/50k functional benchmark and query-plan diagnostics, plus Batch 7 source gate in CI. Query plans reveal outstanding Library/Due/collection scan optimization; no speculative Room migration added.
- Android build/runtime/device performance validation remains pending. No APK, app-version, Room-schema or backup-schema change.

# Unreleased — Version 3.0 development (2026-11-26)

- Started V3.0 data-layer foundation with Room Paging 3, lightweight Library rows, query repository/ViewModel, paged Compose list component, and bounded Study queue ID snapshots.
- Added Room instrumentation regressions for paged query ordering/filtering and stable queue hydration.
- Not yet wired into the existing Library/Study production screens; not release-ready.
- No app version, Room schema, backup schema, FSRS, or signing changes.

## Unreleased — Appearance
- Added persistent System / Light / Dark appearance selection in Settings.
- Theme preference is stored separately in app preferences; no Room schema, backup schema, FSRS, or release-version changes.

## 2.1.24 source continuation — FSRS-6 pinned v6.0.0 compatibility correction

- Aligned the 21 FSRS parameters and memory update formulas with pinned py-fsrs v6.0.0 commit `352c7a2`.
- Corrected Hard learning/relearning intervals, elapsed 24-hour day calculation, ties-to-even interval rounding, and empty learning/relearning step behavior.
- Added pinned per-transition and scheduler policy regressions. Standalone Kotlin/JUnit-compatible runner: 32 passed, 0 failed; diagnostic fixture passes.
- Android Gradle/JUnit/CI/device verification remains pending. No APK release or version/schema change.

## 2.1.24 source continuation — saved-session safety (no APK release)

### Fixed
- Prevented saved-session rename collisions from overwriting a different preset. Editing targets the original stable ID; conflicting names are blocked with an explanation.
- Added delete confirmation for saved sessions and clears the active preset selection only after confirmed deletion.
- Added regression coverage for stable-ID editing, case-insensitive name conflicts, create-by-existing-name updates, and stale edit IDs.

This is source work only; no version bump or APK release. FSRS remains excluded and unchanged.

## 2.1.24 source continuation — Library bulk-selection consistency

- Bulk status, difficulty, tag and collection actions now apply to every selected question in the current Library, even if a later filter change hides some selected rows. “Select visible” remains scoped to the current filtered results.
- Added a pure selection resolver and regression test source; Android runtime tests remain pending.

## [2.1.24] — 2026-11-25

### Added — Library bulk tag editing (source continuation; no APK release)
- Multi-select questions and add or remove one tag across the current visible selection.
- Changed questions save their previous content in version history; tag changes run transactionally.
- Comma-containing tag names are rejected to preserve the comma-separated tag storage format.
- Corrected stale multipart-editor guidance that incorrectly said partial-credit exam scoring was not connected.
- Added standalone tag-rule regression coverage and a CI static contract verifier. Android JUnit/device behavior remains unverified.

### Fixed — FSRS-6 long-term memory-state updates
- New stability now uses the pre-review difficulty; the difficulty transition is calculated separately from the same prior state.
- FSRS stability/retrievability/interval math now respects the upstream 0.001 memory-state floor rather than the previous 0.1 approximation.
- Added four-rating reference-equation fixtures and a minimum-stability regression case.

### Compatibility and verification
- App 2.1.24 / versionCode 28; Room schema 15 and JSON backup schema 15 are unchanged.
- Static release/migration/backup checks and a standalone Kotlin scheduler harness passed locally. Full Android Gradle/JUnit, CI, signing and device verification remain pending.

---


### 2.1.24 continued V2 preparation — 2026-11-25 (no release bump)

- Corrected the GitHub Actions workflow to invoke the current `verify_release_2_1_24.py` instead of the stale 2.1.23 verifier.
- Added a static V2 source-integrity check for version/schema/migration registration, backup compatibility, CI workflow and signing contract; wired it into CI.
- Added a same-day Hard FSRS-6 stability-floor regression test.
- Local release/source-integrity, SQLite migration 7→8 through 14→15, and schema-15 backup checks passed. Android/JUnit, runtime migration/backup, CI execution, signing and device acceptance remain pending.
- No APK release, versionCode change, Room/backup schema change, or signing-key change.

## [2.1.22] — 2026-11-24

### Fixed — first-review Learning progression
- A new card rated Good now advances to the second configured Learning step when one exists, rather than skipping directly to Review.
- A new card rated Hard now enters Learning at step 0 rather than graduating directly to Review.
- Easy still graduates immediately; Good graduates when no next learning step exists. Existing Again, Hard-repeat, step advancement and restart behavior remain in place.
- Preserved StudyForge's product-specific Hard-repeat-current-step policy; this is not a claim of exact upstream Hard-step interval parity.

### Compatibility
- App version 2.1.22 / versionCode 26. Room schema 15 and JSON backup schema 15 remain unchanged; no migration is required.
- Existing app ID, signing alias, signing secret names and original `StudyForge_Plan.txt` are unchanged.

### Verification boundary
- Added focused JUnit source; Android Gradle/JUnit has not been run. Full Android build, Room runtime, backup round-trip, CI, signing and device acceptance remain unverified.

---

## [2.1.21] - 2026-11-24

### Added — full question version comparison
- Replaced the core-field-only change summary with a structured comparison of the saved snapshot against the current question content.
- The comparison covers scalar question metadata, prompt/answer/explanation, source references, tags, options, LaTeX, ordered rich-content blocks, multipart fields and collection membership. Array items with stable IDs are matched by ID rather than display position.
- Version history displays the changed field path and truncated before/current values. Embedded media payloads are represented by size-only summaries so image data is not printed into the history UI.
- Review logs, scheduling state and FSRS memory remain outside content snapshots and are not modified by comparison or restore.

### Data compatibility
- App version 2.1.21 / versionCode 25. Room remains schema 15 and JSON backup remains schema 15; no database migration or backup-format change was required.
- Existing version snapshots remain readable. The diff uses fields already stored in snapshots and treats absent legacy fields as absent rather than overwriting them.
- Added a JVM JSON test dependency for version-diff tests. The existing app ID, signing alias, signing secret names and original `StudyForge_Plan.txt` are unchanged.

### Verification boundary
- Static release consistency and migration/backup source checks are run locally; full Android Gradle/JUnit, Room runtime, backup round-trip, GitHub Actions, signed APK and device verification remain pending unless separately evidenced in `BUILD_STATUS.md`.
- Actor identity attribution is not claimed: this local-only history records version number and timestamp, not which person made an edit. Adding multi-user/actor attribution would require an explicit identity model and is not inferred.

---

## [2.1.19] - 2026-11-24

### Added — provenance and safer imports
- Added per-question source title and source detail fields for textbooks, notes, documents, chapters, pages, sections and URLs. Source details are editable, searchable, shown with study-question metadata, included in CSV interchange, JSON backups and question-version snapshots.
- Added additive Room migration 12→13. Existing question rows retain all content and receive empty source fields; no table rebuild or destructive fallback is used.
- Added CSV and Anki TSV import preview before writing. The preview reports new rows, stable-ID updates, duplicate rows and invalid rows, shows sample questions and requires explicit confirmation before importing.
- Added duplicate detection for repeated stable IDs, repeated prompt/answer pairs in the same file, and exact normalized prompt/answer duplicates already in the library. Duplicate rows are skipped rather than silently overwriting another question.
- Added row-number diagnostics for missing required fields, oversized text fields, unsupported question types/status/difficulty and invalid MCQ/True-False options/answers. Existing schedules and review counters remain preserved for ID-matched updates; blank source fields in older CSV files do not erase saved provenance.

### Data compatibility
- App version 2.1.19 / versionCode 23.
- Room schema 13; migration 12→13 adds `sourceTitle` and `sourceDetail` with empty defaults. Migrations 1→2 through 12→13 remain registered.
- JSON backup schema 13 exports/imports provenance. Older backup schemas 1–12 remain supported; when an older backup is merged into an existing question, current provenance is preserved instead of being cleared. Question-version restore includes source metadata while preserving current scheduling/review state.
- CSV gains optional `sourceTitle` and `sourceDetail` columns; older CSV/Anki formats remain accepted. JSON remains the complete backup format.
- Original `StudyForge_Plan.txt`, app ID, fixed signing alias and signing-secret names are preserved.

### Verification boundary
- Executed locally: SQLite migration scripts 7→8 through 12→13 passed; schema-13 backup compatibility and release source checks passed; standalone Kotlin import harness passed 10 assertions. A parser-only Kotlin scan found no syntax diagnostics but is not a full Android compile.
- Full Android Gradle/Compose/KSP/JUnit, Room runtime migration, Android backup/restore round-trip, GitHub Actions, signing continuity and physical-device acceptance remain unverified.

---

## [2.1.18] - 2026-11-24

### Added — remaining V1/V2 workflows
- Added simple-question CSV import/export with quoted commas, quotes, multiline fields, common header aliases and ID-based merges. Added Anki-compatible three-field TSV import/export (Front, Back, Tags).
- Added True/False, exact-match Numerical and Anki-style Cloze question authoring and study workflows. True/False and Numerical questions can also be used in timed exams; Numerical grading is exact-match in this release.
- Added multi-select library actions for bulk status and difficulty changes; expanded status choices to Draft, Unverified, Verified, Incorrect and Archived.
- Added manual due-date actions (due now, tomorrow, in seven days) and scheduler reset. Reset preserves lifetime review counters and the review log.
- Added collection-aware saved study-session filters; deleting a collection clears its reference from saved sessions.
- Added persistent question content version snapshots, version history UI and restore. Restoring content preserves current review history and FSRS scheduling state.
- Extended formatting shortcuts with underline and highlight markup; heading/bullet prefixes apply to all selected lines. The Markdown-like renderer displays the new styles.

### Data compatibility
- App version 2.1.18 / versionCode 22.
- Room schema 12: migration 10→11 adds saved-session collection filtering; migration 11→12 adds indexed question-version history. Existing migrations 1→2 through 11→12 remain registered and additive.
- JSON backup schema 12 exports/imports question versions and collection-aware study sessions; backup imports 1–12 remain supported. CSV/Anki are intentionally lightweight and do not replace full JSON backup.
- Original `StudyForge_Plan.txt`, app ID, fixed signing alias and secret names are preserved.

### Verification boundary
- Focused local SQLite migration checks 7→8 through 11→12, schema-12 backup checks, release source checks, and standalone Kotlin harness checks for formatting, cloze parsing, CSV/Anki interchange, manual scheduling and collection-aware session filtering passed.
- Kotlin parser scan reported no syntax diagnostics, but it is not a Gradle/Android compilation.
- Full Android Gradle/Compose/KSP/JUnit, Room runtime migration, Android JSON backup/restore round-trip, GitHub Actions, signed APK/certificate continuity and physical-device acceptance remain unverified.

---

## [2.1.8] - 2026-11-23

### Added — structured authoring and study-session workflows
- Connected the existing schema-8 content-block table to the question editor. Users can add, edit, reorder and delete TEXT, HEADING, LIST and LATEX blocks.
- Added study-card rendering for saved text, heading, list and LaTeX blocks.
- Connected multipart question records to the editor for part prompts, answers, explanations and positive point values.
- Added saved study-session preset UI to save the current mode/topic/question limit, apply a saved preset, and delete presets.
- Added pure Kotlin helpers for block/part normalization, multipart validation, and preset filtering, with JUnit test source.

### Scope and limitations
- Image/media picker/rendering, tables, graphs, selection-aware formatting, multipart exam presentation, answer capture and weighted partial-credit grading remain unfinished.
- Session preset UI currently captures mode, selected topic and question limit; full subject/chapter/tag/difficulty/exam editing remains unfinished.
- Structured derivation authoring/execution remains unfinished. No original V1/V2 requirement was removed.

### Data compatibility
- App metadata updated to 2.1.8 / versionCode 13.
- Room remains schema 8 and JSON backup remains schema 8; no migration or backup schema change was required.
- Existing schema-8 backup data and imports for schemas 1–8 remain unchanged.
- Original `StudyForge_Plan.txt`, app ID, fixed signing alias and three signing-secret names are preserved.

### Verification boundary
- Source-level wiring and static consistency checks performed; existing migration 7→8 SQLite smoke script rerun successfully (7 checks).
- Added `QuestionAuthoringRulesTest` and `StudySessionRulesTest` source; Android JUnit has not been run.
- Full Gradle/KSP/Room compile, runtime migration, JSON export/import round trip, GitHub Actions, signed APK, signature continuity and physical-device testing remain pending.

---

# Changelog

## [2.1.7] - 2026-11-23

### Added — structured-content data foundation
- Added ordered question content-block records with text/LaTeX/image/table/graph-ready block kinds, optional embedded Base64 media, MIME type and alt text fields.
- Added ordered multipart question-part records with prompt, answer, explanation, options JSON and positive point values.
- Added saved study-session preset records with mode and subject/chapter/topic/tag/difficulty/exam filters plus question limit.
- Added DAO operations and additive Room migration 7→8; question-owned content blocks and parts cascade only when their parent question is deleted.
- Upgraded JSON backup schema to 8; content blocks, parts and session presets are exported/imported. Schemas 1–7 remain accepted.

### Important limitation
- This release adds persistence and interchange foundations only. The current Compose editor, study flow and exam screen do not yet provide complete UI workflows for authoring/rendering rich blocks, multipart grading, or running saved custom sessions. Those remain outstanding features, not completed functionality.

### Verification
- `tools/verify_migration_7_8.py` extracted the exact migration SQL from source and passed 7 SQLite checks with foreign keys enabled.
- Full Android Gradle/KSP/Room build, Android JUnit, Room runtime migration, backup round-trip, GitHub Actions, signed APK and device update are not verified.
- App metadata updated to 2.1.7 / versionCode 12; original product plan and signing identity preserved.

---


## [2.1.6] - 2026-11-23

- Added a dedicated Library tag manager: create, rename and delete tags, with live question-usage counts.
- Renaming and deleting tags update affected question tag strings inside a database transaction; exact tag matching avoids partial-name edits.
- Added a normalized Room tag catalogue and non-destructive migration 6→7. Existing comma-separated question tags remain supported for backward compatibility.
- Upgraded JSON backup schema to 7; tag catalogue is exported/imported. Schemas 1–6 remain accepted. Older backups rebuild catalogue entries from imported question tags without deleting local catalogue entries.
- Added pure Kotlin tag text helper tests. Android JUnit, full Gradle build, Room runtime migration, CI, signed APK and device checks remain pending.
- App metadata updated to 2.1.6 / versionCode 11; workflow artifact names aligned. Existing signing identity and original five-version product plan are preserved.


## [2.1.5] - 2026-11-23

### Added — saved library filter presets
- Save the current library search and filter criteria under a named preset.
- Apply saved presets from the Library screen without manually rebuilding the filter combination.
- Saving with an existing case-insensitive name updates the same preset ID; creation and update timestamps are retained/updated appropriately.
- Manage saved presets and require confirmation before deleting one.
- Persist every supported filter field: query, type, status, subject, chapter, topic, tag, collection, difficulty, exam and performance.

### Data and compatibility
- Room schema 5→6 adds `saved_filter_presets` and an index for its optional collection reference. Deleting a collection sets the preset's collection filter to null instead of deleting the preset.
- JSON backup schema 5→6 exports/imports saved filter presets. Import supports schemas 1–6; older backups leave locally saved presets unchanged.
- App metadata updated to 2.1.5 / versionCode 10; debug/release artifact names updated.
- Original question IDs, review history, FSRS state, study settings, collection links and release-signing identity remain compatibility requirements.

### Verification boundary
- Focused source, SQLite migration, backup JSON and archive checks are recorded in `BUILD_STATUS.md`.
- Android Gradle build, Android JUnit execution, Room runtime validation, GitHub Actions, signed APK and physical-device update remain unverified.

### Still open
- Dedicated tag manager, full structured rich editor/media/tables/graphs, structured derivations, custom study sessions, multipart/partial-credit exams, deeper analytics and FSRS reference-vector validation remain on the approved roadmap.


## [2.1.4] - 2026-11-23

### Added — Version 2 learning progression
- Implemented ordered multi-step Learning and Relearning sequences using the existing configurable minute-delay settings.
- New-card Again starts Learning at step 1. Good advances through configured steps; Hard repeats the current step; Again restarts the sequence; Easy or final Good graduates to FSRS review.
- Again on a graduated Review card starts Relearning and increments lapse count once. Relearning uses its own configured ordered delay sequence.
- Repeated configured delay values are preserved as separate steps; invalid values are ignored and an empty sequence safely falls back to 10 minutes.
- Added visible current-step information on the study card and distinct Learning/Relearning review-log mode labels.
- Added scheduler regression test source for progression, graduation, restart, Hard-repeat, relearning, and repeated delay values.

### Data and compatibility
- Room schema 4→5 adds `learningStepIndex` with a safe default of `-1`; migrations 1→2→3→4→5 remain registered.
- JSON backup schema 4→5 exports the current step position and imports schema versions 1–5. Older schema merges preserve the existing step index for matching question IDs.
- App metadata updated to 2.1.4 / versionCode 9; debug and release artifact names updated.
- Existing application ID, question IDs, collection links, review history, FSRS state, and fixed release-signing alias are retained.

### Verification
- Standalone Kotlin compilation and smoke harness passed 22 scheduler assertions covering learning/relearning progress, restart, Hard repeat, graduation, lapse accounting, and delay parsing.
- SQLite smoke migration and archive/schema integrity checks are recorded in `BUILD_STATUS.md`.
- Android Gradle build, Android JUnit suite, Room runtime validation, JSON backup round-trip, GitHub Actions, signed APK, and device installation remain unverified.

### Still open
- Full structured editor/media/tables/graphs, saved filter presets, tag manager, structured derivations, custom sessions, multipart/partial-credit exams, and expanded analytics remain incomplete and retained in the roadmap.


## [2.1.3] - 2026-11-23

### Added
- Editorial question difficulty (Unrated/Easy/Medium/Hard) and exam/syllabus metadata.
- Formatting shortcut toolbars for question, answer, and explanation fields.
- Library filters for difficulty, exam/syllabus, and recorded performance (Unattempted/Weak/Strong).
- Timed MCQ exam question navigation strip with jump-to-question and answer/mark status.
- Exam result summary grouped by editorial difficulty.
- Focused `QuestionLibraryFilterTest` coverage for search, metadata, performance, and collection filtering.

### Changed
- Room database version 3→4 using additive `difficulty` and `exam` columns with safe defaults.
- JSON backup schema 3→4; exports new metadata and continues to accept backup schemas 1, 2, and 3.
- Older backup merges preserve existing FSRS memory state and 2.1.3 editorial metadata when those fields are absent from the source backup.
- App metadata updated to 2.1.3 / versionCode 8; CI artifact names updated.

### Compatibility
- Existing question IDs, collection links, review logs, and scheduler values are preserved by the additive Room migration.
- Existing 2.1.2 backups and older schema-1/2 backups remain importable.
- Existing release signing alias and key configuration are retained.

### Verification
- Source consistency and targeted static checks only. Android Gradle build, JUnit execution, Room runtime migration, backup round-trip, signed APK, and device installation remain unverified.

### Still open
- Full structured/media editor, saved filter presets, tag manager, multi-step FSRS learning/relearning, structured derivations, custom study sessions, and multipart/partial-credit exams remain incomplete and retained in the roadmap.



## [2.1.2] - 2026-11-23

### Added — Version 1 core improvements
- Added native Canvas-based offline LaTeX rendering for the existing equation field and Markdown-like rich-content previews for headings, lists, bold, italic, and inline code.
- Expanded library filters for question type, status, subject, chapter, topic, tag, and collection; search now includes answer and explanation text.

### Added — Version 2 learning engine
- Replaced the previous SM-2-inspired scheduler with an FSRS-6 source implementation using the published 21-parameter default set, memory stability/difficulty, whole local study-day elapsed intervals, retrievability, and retention-target intervals.
- Added a Room-backed study settings screen for desired retention, maximum interval, daily new/review caps, review order, retry delay, exam length/duration, and randomization.
- Added Random, Ordered, Topic-focused, Weakest-first, and basic Step-by-step study modes; retained Due, All, and Practice.
- Expanded timed MCQ exams with configurable count/duration, optional randomization, mark-for-review, submit confirmation, and result review.
- Expanded progress analysis with actual recorded weak-subject counts.

### Data and compatibility
- Increased Room schema to version 3 with a non-destructive 2→3 migration for FSRS memory values and persistent study settings.
- Increased JSON backup schema to 3; exports FSRS state and settings and continues importing schemas 1 and 2.
- Added accurate third-party notices distinguishing RaTeX MIT-licensed renderer code from KaTeX fonts licensed under SIL Open Font License 1.1.
- Preserved question IDs, review logs, collections, historical release records, and the original five-version plan.
- Kept the 2.1.1 fixed signing alias and preflight validation; the existing private signing key is unchanged and excluded from this source ZIP.

### Tests and verification
- Replaced SM-2-oriented scheduler tests with FSRS-focused unit test source.
- Android Gradle build, CI, migration runtime, official FSRS reference-vector validation, signed APK verification, and device installation are not yet verified. See `BUILD_STATUS.md`.

### Remaining scope
- Rich editor media/blocks/tables/graphs, advanced filters, full multi-step scheduler progression, structured derivation blocks, advanced exam navigation, and expanded instrumented tests remain incomplete. These are not removed from the approved plan.



## [2.1.1] - 2026-11-23

### Fixed
- Removed the non-secret signing alias from GitHub Actions secret configuration; the workflow now supplies the documented alias `studyforge-release` directly.
- Added a `keytool` preflight check to validate that the decoded keystore opens with the configured store password and contains the expected alias before Gradle release packaging.
- Added clearer signing diagnostics so an alias/keystore mismatch fails in the preparation step rather than surfacing later as an opaque `packageRelease` error.

### Changed
- Updated app metadata to 2.1.1 (versionCode 6) and aligned APK artifact names.
- Reduced required GitHub Actions signing secrets from four to three: keystore Base64, store password, and key password.

### Verification
- Workflow and Gradle configuration inspected in source. Android Gradle build, GitHub Actions execution, APK signature, and device installation remain unverified.

### Compatibility
- No application database, Room migration, JSON backup schema, question data, review history, or signing key was intentionally changed.
- The original five-major-version requirements remain intact; incomplete FSRS, LaTeX rendering, editor/filter, and study-engine features remain on the roadmap.



## [Project documentation bundle] - 2026-11-23

### Documentation only
- Added the original product blueprint, current master plan, implementation-status audit, source file guide, and new-chat handoff prompt to the source package.
- Updated the roadmap and build/development records to distinguish implemented source from incomplete planned features and unverified builds.
- No application code or app version metadata changed in this documentation-only package update.


All notable StudyForge changes are recorded here. Newest release first.

## [2.1.0] - 2026-11-23

### Added
- Added optional Gradle release signing driven only by CI environment variables. No passwords or keystore are embedded in source.
- Updated GitHub Actions to build and upload a signed release APK when repository signing secrets are configured, while retaining the debug APK artifact.
- Added signing setup and first-install transition instructions, including the debug-to-release signature mismatch warning.
- Added ignore rules for keystores and signing credential files.

### Changed
- Updated app version metadata to 2.1.0 (versionCode 5).
- Updated workflow artifact names for 2.1.0.

### Verification
- Source/configuration changes were inspected in this package. Android Gradle tests, APK assembly, APK signature verification, and device installation are not yet verified; check the GitHub Actions run after configuring the repository secrets.

### Still outstanding
- FSRS scheduler, configurable review/exam settings, fully rendered offline LaTeX, expanded filters/study modes, and additional regression coverage remain approved requirements in the roadmap. This release does not mark those requirements complete.


## [2.0.1] - 2026-11-23

### Fixed
- Corrected the Room `Migration` import to `androidx.room.migration.Migration`, fixing Kotlin compilation in the database migration.
- Updated the debug APK artifact name and app metadata to 2.0.1 (versionCode 4).

### Verification
- Confirmed the erroneous import is removed and the migration class uses the Room migration package.
- GitHub Actions build is still required to verify Kotlin compilation and APK assembly.


## [2.0.0] - 2026-11-23

### Added
- Due, All, Practice, and timed Exam study modes.
- Again / Hard / Good / Easy review ratings with a 10-minute relearning step and progressively longer review intervals.
- Review history with rating, timestamp, correctness, study mode, mistake category, and scheduled due date.
- Mistake categories for common MCQ errors.
- Progress dashboard with due count, accuracy, recent accuracy, learning-state counts, weak topics, and frequent mistake categories.
- Timed exam mode: up to 10 randomly selected MCQs in 15 minutes, with score and answer explanations.
- Version 1-to-2 Room database migration.
- Version 2 JSON export/import with review history and scheduling state; Version 1 backup import remains supported.
- Unit tests for core review-scheduling intervals.
- GitHub Actions runs unit tests before assembling the debug APK.

### Changed
- Updated app version to 2.0.0 (versionCode 3).
- Question and collection edits now use upsert semantics to avoid deleting linked review history or collection links.
- Editing question content preserves its review schedule and performance counters.
- Home screen displays the due count and learning-engine release.

### Notes
- Scheduler is SM-2-inspired and intentionally not described as FSRS.
- LaTeX remains source-only; rendered math is still planned.
- Local-first behaviour remains; no login, AI provider key, or cloud account is required.

## [1.0.1] - 2026-11-22

### Fixed
- Corrected Compose BOM dependency declaration by placing `platform(...)` inside the Gradle `dependencies` block.
- Updated app version metadata to 1.0.1 (versionCode 2).

## [1.0.0] - 2026-11-21

### Added
- Offline question library with flashcards and MCQs.
- Collections with many-to-many question links.
- Question create/edit, search, basic study screen, review counters, and JSON backup/restore.
- GitHub Actions debug APK workflow.

## [2.1.9] - 2026-11-23

### Added — image/media, table and graph content blocks
- Added Android document-picker image selection for IMAGE blocks. Image bytes are embedded in the existing `mediaBase64` field with MIME type and alt text; image display is offline and does not rely on a persisted external URI.
- Added a 1.5 MB per-image input limit and image MIME validation.
- Added TABLE block editor/preview using pipe-separated cells and newline-separated rows (preview bounded to 30 rows and 8 columns).
- Added GRAPH block editor/preview using numeric x,y pairs separated by comma, semicolon or tab; preview bounded to 200 points.
- Added pure parsing helpers and JUnit test source for table/graph formats.

### Data compatibility
- App version 2.1.9 / versionCode 14. Room schema remains 8 and JSON backup schema remains 8; existing content-block media fields and backup serialization are reused. No database migration was required.
- Existing backup schema 1–8 import compatibility retained. Original `StudyForge_Plan.txt` and signing identity contract preserved.

### Verification boundary
- Source inspection and static checks performed. Pure parser test source added but Android JUnit has not been executed. Full Android Gradle/KSP build, Room runtime, backup round-trip, CI, signed APK and device verification remain pending.
- This release completes the requested image/media and table/graph authoring milestones in source; it does not complete all V1/V2 requirements.

---



## 2.1.10 — Multipart exams and weighted part scoring

- Added multipart question support to timed exam selection.
- Added per-part answer capture with MCQ option selection or short-text entry.
- Added deterministic weighted scoring using each part's configured points.
- Added per-part result feedback, expected-answer review and total weighted percentage.
- Added multipart grading helper and five regression test cases.
- No Room migration or JSON schema change; reuses schema-8 `question_parts` and existing backup data.
- Full Android build, JUnit, CI, signed APK and device verification remain pending.


## [2.1.11] — 2026-11-23

### Added
- Full saved study-session criteria editing for subject, chapter, topic, tag, difficulty, exam/syllabus, question type, status, performance, mode and question limit. Saved Exam sessions now apply the preset filter.
- DERIVATION content blocks with one-step-at-a-time reveal and LaTeX equation rendering.
- Multipart answer alternatives plus absolute and relative numeric tolerance.
- Expanded progress analytics for 7-day activity, distinct review days, exam response accuracy and chapter-level mistakes.
- FSRS-6 mathematical invariant tests based on the published forgetting-curve definition and default initial stability.
- SQLite migration and schema-9 backup verification scripts.

### Changed
- Room schema 8→9 adds absoluteTolerance, relativeTolerance and acceptedAnswers to question_parts, plus questionType, status and performance to study_session_presets.
- JSON backup schema 8→9; imports schemas 1–8 with defaults for the new fields.
- versionCode 15→16; GitHub Actions artifact names updated to 2.1.11.

### Limitations
- Multipart grading remains all-or-nothing per part; manual marking and within-part partial credit are not implemented.
- FSRS tests are invariant checks, not the full upstream reference-vector suite.
- No full Android build, GitHub Actions, signed APK, backup round-trip or device test has been verified.


## [2.1.12] — 2026-11-23

### Fixed
- Removed the duplicate `FontWeight` import that caused an ambiguous-import Kotlin compiler error in `StudyContent.kt`.
- Moved the question-editor `error` state declaration above the image-picker callback that assigns to it, fixing the unresolved/invalid assignment at the callback.

### Changed
- App version advanced to 2.1.12 / versionCode 17.
- GitHub Actions artifact names updated to 2.1.12.
- Room schema remains 9; JSON backup schema remains 9. No database or backup format change.

### Verification boundary
- The two reported compile errors were corrected by source inspection. Full Android compilation, JUnit, GitHub Actions, signed APK and device verification remain pending.


## [2.1.13] — 2026-11-23

### Fixed
- Corrected `TagTextTest.renameAvoidsDuplicateNames` input fixture to include the unrelated `MDCAT` tag that the assertion expects to remain.
- Kept production tag-renaming logic unchanged; the failing report showed the test expected a tag absent from its input.
- Advanced app version to 2.1.13 / versionCode 18 and aligned CI artifact names.
- Room schema 9 and JSON backup schema 9 remain unchanged.

### Verification
- Inspected uploaded GitHub Actions XML/HTML reports: 55 tests, 54 passed, 1 failed.
- Corrected fixture source-inspected; full Gradle/JUnit rerun remains pending.


## [2.1.14] — 2026-11-24

- Added manual examiner-awarded partial credit for multipart exam answers, bounded by each part's configured points.
- Retained automatic exact/alternative/numeric-tolerance marking as the default score.
- Delayed exam review-history updates until final grading is confirmed, so adjusted scores determine the recorded outcome.
- Added regression tests for manual award overrides, bounds, and invalid values.
- App version 2.1.14 / versionCode 19. Room schema 9 and JSON backup schema 9 remain unchanged.
- Whole-exam attempt history and persistent per-attempt analytics remain outstanding.


## 2.1.15 — Persisted exam attempts and history

- App version 2.1.15 / versionCode 20.
- Room schema 10 adds `exam_attempts` with additive migration 9→10. The attempt record stores timestamps, duration, answered/marked counts, weighted points, percentage and a self-contained JSON snapshot of each question/part response and grading result.
- Attempt history intentionally has no foreign key to the question library, so deleting or editing a question does not erase completed exam records.
- Progress now shows saved exam count, average and best score, and the ten most recent attempts.
- JSON backup schema 10 exports/imports attempt history. Import still accepts schemas 1–9; old backups do not delete existing attempt history.
- Added pure exam-score aggregation tests, SQLite migration 9→10 regression script, and schema-10 backup fixture validation. GitHub Actions now runs the migration/backup scripts before Gradle unit tests.
- Verification boundary: focused Python SQLite/JSON checks passed locally. Android Gradle/KSP/JUnit, Room runtime, full Android backup/restore round-trip, CI, signed APK/certificate continuity and device testing remain unverified.


## [2.1.16] — Selection-aware editor formatting and exam analytics

- App version 2.1.16 / versionCode 21. Room schema 10 and JSON backup schema 10 remain unchanged.
- Replaced append-only formatting shortcuts with selection-aware Bold, Italic, Heading, Bullet and Code actions. Selected text is wrapped/prefixed; an empty selection inserts a placeholder and keeps it selected for immediate replacement.
- Applied the formatting field to the question prompt, answer, explanation, plain-text/heading/list content blocks, and multipart prompt/answer/explanation fields.
- Added median exam score, four score-distribution bands, and a recent-vs-previous five-attempt trend to Progress. Non-finite imported score values are safely normalized for analytics. Trend appears only when ten or more saved attempts are available.
- Added pure Kotlin formatting regression tests and expanded FSRS-6 same-day short-term equation checks.
- Local formatting helper harness: 5 assertions passed. Full Android Gradle/JUnit, Room runtime, backup round-trip, CI, signed APK and device verification remain pending.


## [2.1.20] — 2026-11-24

### Added
- Added independent source-title and source-reference filters in the question library.
- Added inclusive created-date and modified-date ranges using `YYYY-MM-DD`; invalid dates are rejected by the filter matcher rather than silently interpreted.
- Saved filter presets now retain all source/date criteria, and JSON backups export/import the expanded preset fields.
- Question version history now shows a core-field comparison summary against the current saved question. It is a summary, not a character-level diff.
- Progress now reports scored-review accuracy by question type, excluding unscored review rows and retaining a separate bucket for deleted-question history.

### Compatibility
- Room schema 15; additive migrations 13→14 (source criteria) and 14→15 (created/modified date criteria). Earlier migrations remain registered.
- JSON backup schema 15; importer continues accepting schemas 1–15. Older backups default new saved-filter fields to empty.
- App version 2.1.20 / versionCode 24; workflow artifact labels updated.

### Verification boundary
- Exact SQLite migration scripts and static source/backup checks were run locally; results are recorded in `BUILD_STATUS.md`.
- Android Gradle/Compose/KSP/JUnit, Room runtime migration, app-level backup/restore, GitHub Actions, signing continuity and physical-device acceptance remain unverified.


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

## 2.1.24 — V2 verification continuation (2026-11-25)

- Added Android instrumentation tests for current Room schema persistence across close/reopen and question-dependent cascade deletion.
- Added AndroidX instrumentation test dependencies and an API 35 emulator step to GitHub Actions (`:app:connectedDebugAndroidTest`).
- Extended the static V2 integrity gate to detect missing instrumentation source/dependencies/CI wiring.
- These tests are added but not yet executed; no Android build, emulator, CI, historical migration-runtime, backup/restore, signing or device result is claimed.
- Structured TABLE and GRAPH blocks now receive pre-save validation (row/column bounds, minimum graph points, exact numeric x,y pairs, and finite values), with regression test source added.


## Unreleased V2 verification improvements (2026-11-25)

- Added Room runtime instrumentation coverage for collection deletion cleanup and saved-filter/study-session preset references.
- Added Android lint to the GitHub Actions verification pipeline and static integrity checks.
- No app version, Room schema, backup schema, or signing identity changed.

## 2026-11-25 continuation — consistent JSON backup snapshot

- Changed JSON export to capture all 12 database-backed record groups (questions, collections, links, review logs, settings, saved filters, tags, content blocks, multipart parts, study-session presets, exam attempts and question versions) inside one Room transaction. JSON formatting and file writing happen after the transaction using the detached snapshot.
- This prevents concurrent edits during export from producing a backup assembled from different database moments, such as a question from before an edit and its rich blocks or collection links from after it.
- Added `tools/verify_backup_snapshot.py` and wired it into GitHub Actions and the current source-integrity gate. The static contract check passed locally. It does not replace Android runtime or real export/import testing.
- No FSRS changes, version/versionCode bump, Room/backup schema change, migration, signing change or original blueprint edit.



## 2026-11-25 — Library bulk collection membership

- Added multi-select add-to-collection and remove-from-collection actions.
- Validates target collections inside a Room transaction, snapshots previous content and collection membership for changed questions, and updates membership atomically.
- Added a static source-contract verifier and CI gate. Android runtime/UI tests remain pending.
- No FSRS, version, Room schema, JSON schema, migration, signing or original-plan changes.

## 2026-11-25 — live saved-filter counts (FSRS excluded)

- Saved Library filter presets now show a live matching-question count beside each chip. Counts are recalculated from the current question list and current collection links, so question edits, tag/status/difficulty changes and collection membership changes are reflected without persisting stale count values.
- Added a pure `QuestionLibraryFilter.countMatches` helper and JUnit source for current-data recalculation and deleted-collection references. Added `tools/verify_live_smart_filters.py` to GitHub Actions and the current source-integrity gate; its static contract check passes locally.
- This is a live-count improvement to existing saved-filter presets, not a separate Room-backed dynamic-collection type or a background auto-refresh service. Applying a preset still applies its saved criteria to the current Library data.
- No FSRS source/tests, app version/versionCode, Room schema, JSON backup schema, migration, signing identity or original blueprint were changed. Android JUnit/UI runtime remains untested.



## 2026-11-25 — saved study-session preset editing (FSRS excluded)

- Added an Edit action to each saved study-session preset. The editor is prefilled with its saved name, question limit, collection, subject, chapter, tag, difficulty, exam, question type, status and performance filters; its mode and topic are restored before editing.
- Updates target the original preset by stable ID, so changing its name updates that preset instead of creating a duplicate. Creating a new preset remains a separate action, and delete remains available.
- Added `tools/verify_session_preset_edit.py` and wired it into CI and the source-integrity gate. This is a static source-contract check; Android Compose/JUnit runtime has not been run locally.
- No FSRS files, app version, Room schema, backup schema, migrations, signing identity or original `StudyForge_Plan.txt` were changed.

## 2.1.24 — CI compile fix (2026-11-25)

- Added the missing Jetpack Compose `Box` layout import to `StudyScreens.kt`, resolving the reported unresolved-reference source defect. Android CI rerun is pending; no release version bump.


## 2.1.24 — CI unit-test follow-up (2026-11-25)

- Fixed multipart grading so invalid manual awards fall back to automatic answer marking.
- Preserved first-seen review order in question-type analytics.
- Corrected three unit-test fixtures that had asserted invalid scenarios incorrectly; added explicit acceptance coverage for a valid MCQ import.
- Full Android unit-test rerun is pending GitHub Actions.

## 2.1.24 V2 source hotfix work — Cloze stability (unreleased)

- Replaced minimal regex Cloze parsing with a bounded parser for indexed deletions and hints.
- Normalized/validated Cloze CSV import answers from source markers and updated editor/Study previews.
- Hardened collection assignment and question save error handling.
- Added Cloze, CSV, version snapshot, and Room collection runtime regression tests.
- Not a release; app version and versionCode remain unchanged. Device/CI verification is pending.


## V2 UI polish — bottom navigation

- Replaced long bottom-navigation display labels with compact Folders and Stats labels so all seven destinations remain on one line on narrow phones.
- Preserved full Collections and Progress names in accessibility content descriptions.
- Set compact single-line label typography and added a CI static regression check.
- No database, backup schema, FSRS, or release version changes.


## Unreleased — V3.0 Batch 3 (2026-11-26)

- Added a validated bounded Study queue query contract and database-side ID snapshot query with saved-session filters, collection membership, performance criteria, mode ordering, and stable tie-breaking.
- Added tests and a source-readiness verifier.
- Study UI integration and Android runtime validation remain pending; no release version change.


## V3.0 development — Batch 8 (2026-11-26, unreleased source)

- Added Room 15→16 additive indexes for Library updated-time ordering and Due queue ordering, based on captured SQLite query plans.
- Updated the synthetic 10k/50k benchmark to assert ordered index use for Library, Due and collection first-page queries.
- Added migration preservation/query-plan checks and Android Room index/order instrumentation coverage.
- Room schema 16; JSON backup schema 15; app version 2.1.24/code 28 unchanged. Android build, Room instrumentation, CI and device acceptance remain pending.

## V3.0 development — Batch 9 final acceptance preparation (2026-11-26, unreleased source)

- Added the final Android/Room, populated migration, backup/restore and physical-device acceptance runbook.
- Added an 11-check static final-acceptance preparation verifier and wired it into CI.
- Re-ran the current migration/backup/source readiness checks and 10k/50k synthetic host SQLite benchmark. Android build/runtime/device acceptance remains pending.
- No app version, Room schema, backup schema, FSRS, signing identity or original plan changes. No APK produced.


## Unreleased — V3.1 Batch 8 (2026-11-27)
- Added a dedicated Study > Numerical Practice section with subject/chapter and all-chapter selection.
- Added fresh-value repeats, next-equation navigation, tolerance-aware answer checking and generated solution feedback.
- Numerical practice remains separate from FSRS review scheduling. Android CI and device verification pending.


## Unreleased — V3.2 Batch 1
- Added interactive step-by-step Derivation Practice with answer checking and expected-step reveal.
- Added optional accepted alternative expressions while preserving legacy derivation blocks.

## Current update — 2026-11-27 (V3.2 Batch 2 — Derivation hints)

- Extended the derivation step format with an optional fifth field for a learner hint: `title | equation | explanation | accepted alternatives | hint`.
- Added a Show/Hide hint control that does not reveal the expected equation; hint visibility resets when changing steps.
- Added a derivation completion message after the final step is checked or revealed.
- Preserved the legacy three-field and Batch 1 four-field formats. Hint text is bounded to 1,000 characters; equations/explanations and accepted alternatives retain existing limits.
- Added parser/validation tests and expanded the CI source-contract verifier. Android build and device verification remain pending.
- No database/schema, backup, app version, FSRS, or signing changes.


## V3.2 Batch 12 — Image Occlusion answer normalization (2026-11-27)

- Diagram-label grading now ignores accidental leading/trailing/repeated whitespace while preserving case-sensitive scientific labels.
- Per-region feedback and whole-question Study/Exam grading share the same normalization. Whitespace-only labels remain unanswered.
- Added regression JUnit source for whitespace and case behavior; all eight V3.2 source verifiers pass (147/147).
- Android/JUnit runtime verification remains deferred to the agreed halfway checkpoint.

## 2026-11-27 — V3.2 Batch 14 — strict advanced-question payload decoding
- Hardened Multi-select, Matching and Ordering JSON decoders to reject non-string members, blank entries and duplicate selections/order entries rather than silently coercing malformed payloads.
- Exact-set, one-to-one mapping and sequence-sensitive grading semantics are unchanged. Existing import and Exam validation paths use these shared rules.
- Added malformed-payload JUnit source cases and CI static verifier (12/12). All ten V3.2 source verifiers pass (170/170).
- JUnit/Gradle/Android/emulator/device tests remain deferred to the halfway checkpoint. No schema/version/FSRS/signing changes.


## Unreleased — V3.2 Batch 16 (2026-11-27)

- Improved advanced-format Exam history with persisted answer status and backward-compatible derivation for older snapshots.
- Aligned Multi-select, Matching, Ordering and Image Occlusion history with canonical live grading; corrected per-region Image Occlusion whitespace status.
- Added JUnit source regressions and a 15-check static CI verifier. All 12 V3.2 source verifiers pass 197/197; Android/JUnit execution remains deferred.

## V3.2 Batch 25 — Advanced interaction accessibility

- Added TalkBack labels, selected-state announcements, semantic headings and polite result announcements across Matching, Ordering, Multipart Exam and Image Occlusion interactions.
- Added a 22-check static source verifier to Android CI static verification. Android build/runtime testing remains deferred to the agreed checkpoint.

## V3.2 Batch 26 — Choice and navigation accessibility (2026-11-28)

- Added accessible option identity and selected/correct-state announcements for Study MCQ, numerical and multi-select choices, and corresponding Exam choices.
- Improved Exam question-jump chips, question-position and answered/marked announcements, and review-mark state semantics.
- Added a 17-check static source verifier and wired it into Android CI static verification. Existing Batch 24/25 and advanced-interaction verifiers remain in CI.
- Targeted static checks passed 134/134 across Batch 24–26, matching/ordering, multipart, and Image Occlusion verifiers. These checks do not replace compilation or runtime tests.
- Android build, lint, JUnit execution, instrumentation, emulator and device testing remain deferred to the agreed checkpoint. No schema/version/FSRS/scheduling/signing changes.


## V3.2 Batch 27 — Touch targets and Exam navigation accessibility (2026-11-28)

- Raised clickable Study/Exam answer-card minimum height to 48dp across standard, numerical and multipart choices.
- Marked the Exam prompt as a semantic heading and gave Previous/Next and review/submit controls descriptive accessible names.
- Added a 10-check static verifier and wired it into Android CI static source verification.
- Targeted source checks passed 10/10; Android build/runtime and device tests remain deferred. Protected schemas, app version, FSRS, scheduling, signing and original blueprint unchanged.


## V3.2 Batch 41 — Advanced Question Pack import (2026-12-01)

- Added the separate, versioned `.sfq.json` question-only format and bounded codec.
- Added validation/preview and Draft-only transactional import in Backup & Import.
- Added numerical-template, rich-content, multipart and sample-pack coverage.
- Image Occlusion remains excluded from Question Pack v1; full backup schema/import behavior is unchanged.
- Added CI static verifier `verify_question_pack.py`; Android/Kotlin test execution remains pending CI.

## 2026-12-02 — Batch 41.2.1 CI verifier correction
- Corrected the multi-select Exam eligibility static check to follow the central QuestionFormatRegistry -> QuestionRepository -> Room DAO allow-list path.
- Confirmed Multi-select is registered as Exam-supported; no production behavior change.
- Focused verifier: 22/22 passed.

## 2026-12-02 — Batch 41.2.3 Android test compilation fix
- Added the missing `org.junit.Assert.assertFalse` import to `StudyDatabaseRuntimeTest.kt`.
- The two numerical queue assertions at lines 421 and 423 used `assertFalse` without importing it, causing `:app:compileDebugAndroidTestKotlin` to fail before Room runtime tests could execute.
- No production Kotlin, SQL, Room schema, migrations, backup, FSRS, scheduling, app version, signing identity or original plan changes.
- Source-level import/use consistency check passed. Android instrumentation compilation and execution must be rerun in GitHub Actions.


## Batch 41.3.1 — Numerical draft-card semantics compile fix
- Fixed Android Kotlin compilation in `NumericalPracticeScreen.kt` by importing the Compose semantics `role` and `contentDescription` properties used by the tappable Draft card.
- No runtime behavior, persistence schema, app version, or backup format changed.
- Verification: confirmed both semantics imports are present and the existing Draft card remains clickable; Android compilation must be confirmed by GitHub Actions.

## V3.2 Batch 41.5 — Overlay navigation and full-width workspace (2026-12-03)

- Replaced the permanent left NavigationRail with a three-dot app-navigation menu. Home, Library, Folders, Review, Numerical Practice, Backup, Stats and Settings are available from an overlay; no persistent left rail or bottom navigation reserves space.
- Kept Study full-screen: the global app menu floats at the top-right without a toolbar row. The Study overflow menu sits at the top-left and contains Review/Numerical Practice, queue modes, saved-session selection/edit/delete, and Save current session.
- Restored the full available width to Library and other destinations, addressing the extreme text wrapping caused by the narrow content column in the user's screenshot.
- Preserved current/next rich-content preloading and question scroll reset behavior. No database, backup, FSRS, scheduling, version, package/signing or original-plan changes.
- Updated navigation and saved-session CI source verifiers for the overlay-based controls. Android Compose compilation and physical-device validation remain required.

## V3.2 Batch 41.6 — Study question loading recovery (2026-12-03)

- Addressed the user's report that Study cards occasionally take too long to load or appear stuck. The previous preloader awaited rich-content blocks and Multipart parts sequentially and had no timeout/retry state.
- Kept the full-width overlay navigation and bounded current/next cache. For each card, content blocks and Multipart parts now fetch concurrently, each with a 10-second timeout. Parent cancellation is propagated when the learner changes cards.
- Failed/timed-out reads exit the loading state and show an actionable Retry button. The two separate progress rows are consolidated into one question-details loading indicator.
- Added `verify_study_question_loading.py` to Android CI. It passes 10/10; the existing Study performance verifier passes. The current workflow's 79 Python verifiers/benchmarks all pass when executed in bounded groups; see `BUILD_STATUS.md`.
- Android Compose/Kotlin compile, lint, JUnit, Room instrumentation, APK and device performance are not verified locally and remain pending. No schema, migration, app version, FSRS/scheduling, signing, package or original-plan change.
- Details: `docs/archive/LEGACY_BATCH_RECORDS.md`; report: `docs/archive/LEGACY_BATCH_RECORDS.md`.


## V3.2 Batch 41.7 — Study renderer and loading recovery (2026-12-03)

- Fixed a remaining loading gate: optional rich-content blocks no longer prevent the base question card and its answer controls from rendering. Multipart parts are now committed before waiting for supplemental content, so a slow content-block read cannot hold back the visible child questions.
- Multipart loading status is local to the child-parts area. Payload failures remain recoverable through Retry. Image and Image Occlusion bitmap decoding runs off the Compose main thread. The full-width workspace and three-dot overlay navigation are unchanged.
- Added 15 Android Compose instrumentation test methods: all 11 registered question formats plus delayed optional payload, delayed Multipart parts, Multipart-before-rich-content priority, and failed-read Retry recovery. These run in the existing emulator `connectedDebugAndroidTest` workflow job; they have not yet been executed locally.
- All 80 Python CI verifier/benchmark commands passed in four groups. Focused checks: loading 19/19; format rendering 21/21; Question Pack 27/27; typed routing 15/15. A standalone Kotlin smoke test passed for bounded load success, timeout and cancellation.
- Android lint/Compose compilation, JUnit, Room and Compose instrumentation execution, APK assembly and phone tests remain pending GitHub Actions. No schema, version, FSRS, scheduling, signing, package identity or original plan change.


## Batch 41.7.1 — Compose test API compile fix
- Added the direct Compose `ui-test` Android-test dependency alongside the JUnit4 integration artifact.
- Removed invalid top-level imports for `waitUntil` and `fetchSemanticsNodes`; both are accessed as test-rule/collection members.
- Preserved the 15 format-rendering and loading regression tests without changing production behavior.
- Android test compilation remains pending GitHub Actions.


## Batch 41.7.2 — Compose assertion import fix
- Removed invalid top-level imports for `assertExists` and `assertDoesNotExist`; both are invoked as `SemanticsNodeInteraction` member functions.
- Kept all 15 Compose format-rendering and loading tests and their assertions.
- No production code or dependencies changed from Batch 41.7.1.
- Android test compilation remains pending GitHub Actions.
\n\n## Batch 41.7.3 — Optional-content failure isolation\n- Standard question formats no longer display a blocking retry state when optional rich-content loading fails.\n- Derivation, Image Occlusion, Numerical supplemental payloads and Multipart parts retain explicit retry handling.\n- Replaced the outdated Flashcard retry test with a regression test asserting the base card remains answerable after optional-content failure.\n- No database/schema, FSRS, scheduling, navigation, or package identity changes. Android instrumentation remains pending CI.\n
## V3.2 Batch 41.7.4 — Required Derivation retry regression
- Added stable Compose semantics tags for required-content errors and their Retry action.
- Strengthened the Derivation retry regression: the first structured-content read fails; the retry returns a valid serialized Derivation block; the test asserts the interactive step UI recovers.
- Preserved the non-blocking optional-content behavior for ordinary formats and the required retry behavior for Derivation/Image Occlusion/Numerical and Multipart parts.
- Source review confirms the full-width overlay navigation remains unchanged; Android/device visual validation is still pending.


## Batch 41.7.5 — Derivation retry diagnostics

- Split the flaky Derivation retry Compose wait into separate loader-invocation and Retry-UI publication stages.
- Preserve connected Android test XML/HTML and emulator output as a GitHub Actions artifact, even when connected tests fail.
- Focused renderer verifier: 27/27; Python compileall passed. Android runtime acceptance remains pending GitHub Actions.


## V3.2 Batch 41.7.6 — Derivation retry test determinism (2026-12-07)

- Used the connected-test XML artifact to identify that the loader-invocation wait passed but the Retry UI wait timed out.
- Made the test fixture keep failing until the explicit Retry action is clicked, preventing an automatic second load from hiding the failure state.
- Asserted the Derivation step is absent before retry and rendered after successful retry.
- No production Kotlin, persistence, database, scheduling or UI behavior changed. Focused renderer verifier 29/29; Android runtime verification remains pending GitHub Actions.

## V3.2 Batch 41.7.19 — Study Log search (2026-12-08)

- Added case-insensitive search over question ID, prompt, question type, subject, chapter, failure category and error message.
- Search composes with All/Open/Resolved filters, supports clearing, and explains when no entries match.
- Added Compose regressions and a CI-wired source-contract verifier. User testing remains deferred until the V3 patch set is complete.


## V3.2 Batch 41.7.21 — Study Log chronological sorting (2026-12-08)

- Added newest-first default ordering and an Oldest-first toggle to Study Log.
- Sorting composes with existing resolution, unread and search filters; equal timestamps use stable ID tie-breaking.
- Added a Compose ordering regression and a CI-wired source-contract verifier.
- Focused source checks passed 144/144; Python compileall passed. Android compilation/instrumentation remain for GitHub Actions.
- No schema, app version, FSRS/scheduling, timeout, package/signing or navigation changes.


## V3.2 Batch 41.7.24
- Added copy-to-clipboard export for complete expanded Study Log diagnostics, with question-specific accessibility and Compose clipboard regression coverage.

## V3.2 Batch 41.7.27 — Study Log mark visible read

- Added a filtered-result `Mark visible read (n)` action that affects only unread records currently visible after resolution filters and search.
- Preserved the existing global `Mark all read` behavior.
- Added a count-aware accessibility description and Compose regression coverage for combined search/resolution filtering.
- Added the focused source verifier to Android CI.


## 2026-12-09 — Batch 41.7.40 Study Log recurring-pattern summary export

- Extended privacy-conscious summary export with recurring exact question/category-pair counts and category recurrence counts/aggregate rows for categories with at least two visible entries.
- Empty summaries explicitly report zero recurrence counts. Question identifiers, prompts, messages, pair identities and course labels remain excluded; existing full diagnostics export is unchanged.
- Extended the Compose clipboard regression and CI-wired summary verifier to 19 source checks.

## V3.2 Batch 41.9 — Forgotten queue regression hardening (2026-12-09)

- Added Room instrumentation coverage for Forgotten queue saved-session filters and session limits.
- Added read-only snapshot assertions for review history counters and FSRS/scheduling metadata.
- Added deterministic stable-ID tie-break coverage for complete priority ties.
- Expanded the Forgotten source verifier to 16 checks; focused source, navigation, performance and Python compile checks passed.
- Android build, JUnit, Room instrumentation, APK and device acceptance remain pending GitHub Actions / V3.10.

## V3.2 Batch 41.10 — Forgotten recovery context

- Added a dedicated Forgotten-mode empty state that explains lapse eligibility and confirms the queue view itself does not change scheduling.
- Added read-only per-question lapse and incorrect-answer history context in Forgotten mode.
- Added a CI-wired seven-check source verifier. No queue, scheduling, schema, backup or navigation behavior changed.
- Android build/instrumentation and physical-device acceptance remain pending; user testing stays deferred until V3.10.


## V3.2 Batch 41.12 — Forgotten recovery live reprioritization

- Added Room runtime coverage proving a newly recorded Again rating updates Forgotten priority for newly opened sessions.
- Verified existing session-start ID snapshots remain unchanged after the review transaction.
- Extended the Forgotten CI source verifier.
- No production behavior, schema, migration, backup, FSRS or UI changes.

## V3.2 Batch 41.36 — Mega Batch 1 preset collection-reference consistency (2026-12-09)

- Centralized restore reconciliation for saved-filter and study-session preset collection references against the post-merge collection identity set.
- Presets keep links to collections included in the backup or already present on the device. Dangling links are safely cleared (saved filters become unscoped; study sessions use the existing All-collections representation), without changing any other preset field.
- Added six JVM regression cases and a 13-check CI-wired source verifier. Backup schema 15, Room schema 17, migrations, and merge behavior are unchanged.
- Focused static checks passed; Android/Kotlin/JUnit/Room runtime checks remain pending GitHub Actions. Phone testing remains deferred until V3.10.

## V3.2 Batch 42.82 — 2026-12-29
- Hardened V3.9 Android Room benchmark report retrieval: resolve the app sandbox directory, read by absolute path, inspect file metadata, support UTF-8 BOM and emit bounded malformed-payload diagnostics. Dataset and export validation remain strict.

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
