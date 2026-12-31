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

## V3.2 Batch 42.86 — V3.9 benchmark report capture correction (2026-12-29)
Batch 42.86: removed the instrumentation Context.filesDir setup precondition after Actions checkout 62c898d4d84caea21dfcf227861aab40c18d44bb showed 15 StudyDatabaseRuntimeTest cases aborting in @Before. The benchmark now writes optional report files through the target-app Context and keeps marker-first collection with both-package fallback diagnostics. Exact ZIP-to-commit mapping is unproven; V3.9 remains OPEN.

- Actions run `52593057104` checked out `21f86b66f2939c57fb34bdd1853322350558eddd`. CI source guards reached the current handoff consistency check and failed 178/179 at the ZIP identity assertion.
- The guard expected a batch label, while the handoff correctly stored a concrete ZIP filename in backticks. Batch 42.84 updates the assertion to compare the exact filename.
- The run stopped before Android Gradle execution. No connected-test, Room benchmark, JVM/lint, APK or signing result is claimed. V3.9 remains OPEN; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.81 — legacy V3 acceptance verifier follows collector wiring (2026-12-29)

- Actions run `52534457533` checked out `503f13c59babbeb67508de534e127871a0ccad50`. V3.5 source guard passed 12/12 and V3.9 source guard passed 29/29.
- The legacy `verify_v3_final_acceptance.py` guard incorrectly required `:app:connectedDebugAndroidTest` in workflow YAML. The current emulator step invokes `tools/run_v39_connected_tests_and_collect.py`, which runs the Gradle task and collects the Room JSON. The old guard therefore rejected a valid workflow-to-collector-to-Gradle chain.
- Batch 42.81 updates the legacy guard and adds a V3.9 regression assertion. The workflow stopped before Gradle, so no Android runtime, Room metrics, APK or signing result is claimed.
- V3.9 remains OPEN; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.80 — V3.5 evidence-guard path correction (2026-12-29)

- Corrected `verify_v35_integration_completion.py` to check Batch 42.78 in the handoff and the historical Batch 42.79 heading in this chronological delivery plan, not `PROJECT_PLAN.md`.
- Inspected the supplied Actions log: report-inspector 8/8 passed; V3.5 integration guard failed 11/12 before Gradle because of the stale history-file reference. No connected tests, Room JSON, lint/JVM results or APK outputs were produced.
- V3.9 remains OPEN pending a clean exact-source CI run and artifact inspection; V3.10 remains physical-device acceptance.

## V3.2 Batch 42.79 — V3.9 report-collection correction (2026-12-29)

- Added `docs/V3_9_ANDROID_REGRESSION_CHECKPOINT.md` with the full V3.9 regression matrix, performance evidence policy, CI acceptance procedure and protected invariants.
- Added `tools/verify_v39_regression_checkpoint.py` and wired it into Android CI. It guards critical Room/backup, question-format, Study queue/FSRS, Study Log and CI gates. Added a real Android Room instrumentation workload for deterministic 10k/50k Question + Study Log datasets, query p50/p95, export parity, SQLite page metadata and process PSS; CI pulls its JSON report.
- CI now preserves machine-readable 10k/50k library/queue and Study Log benchmark JSON, JVM XML, lint HTML, APK outputs and (when configured) the public release-certificate SHA-256 fingerprint in `StudyForge-V3.9-regression-evidence`.
- Reconciled Batch 42.76 Actions run 52509671994: commit `0565557dae6d380d53cc9b69c2dad32b8a984c3b`; lint passed; JVM task passed from cache; Android 15 connected tests 116/116; debug and signed release APK builds/uploads succeeded. The full evidence summary is in `evidence/V3_5_workflow_52509671994_summary.md`.
- Host-only synthetic 10k/50k performance remains separate from Android/Room/phone profiling. Signing fingerprint continuity and exact Batch 42.76 ZIP-to-commit identity remain unverified.
- Actions run `52516832348` completed 117/117 Android 15 connected tests, but failed after the tests because the emulator-runner split a multiline shell `if/then/else/fi` report-copy block into separate commands. Lint passed; JVM task passed from cache; standalone debug/release APK and signing steps did not execute.
- Batch 42.78 replaces the inline shell block with a one-command Python collector that validates the app-private Room JSON, both 10k/50k datasets and exact-once export. V3.9 remains OPEN until the corrected exact-source CI run succeeds and its evidence is inspected. Physical-device acceptance remains V3.10.

## V3.2 Batch 42.76 — V3.5 integration closeout evidence (2026-12-29)

Recorded the supplied Android 15 connected-test report: 116/116 unique cases passed, no failures/errors/skips/conflicts, with 44 Room/database, 71 Compose question-format/Study and one Study Log case. Added exact report metadata, SHA-256, required coverage checks and explicit evidence boundaries to the V3.5 evidence document. Added a CI-wired closeout source guard. Full workflow/commit identity and release-signing evidence remain conditional; no production behavior or protected version/schema/scheduling/signing invariant changed.

## V3.2 Batch 42.75 — V3.5 integration preparation (2026-12-29)

Added a reusable JUnit XML report inspector for the exact connected-test artifact ZIP, extracted report directories and individual XML files. The inspector deduplicates by `(classname, test name)`, preserves failures, exposes mixed retry outcomes as conflicts, and reports malformed/no-test inputs. Added an 8/8 CI-wired source guard and expanded the V3.5 evidence checklist with the invocation and interpretation rules. No production behavior, persistence, scheduling or protected release identity changed. Exact-source GitHub Actions Android gates remain pending.

## V3.2 Batch 42.56 — stabilize Study-mode selection and optional-content retry UI tests (2026-12-19)

- Inspected the supplied `logs_136021270462.zip` from GitHub Actions run `50330942664`. Static verifier inventory, migration/backup/source-contract checks, Kotlin compilation, lint, JVM unit tests, target/instrumentation APK assembly and the instrumentation DEX gate passed. The freshly assembled target and instrumentation APKs both contained `kotlin.jvm.internal.Intrinsics`. Android 15 executed all **114 connected tests: 112 passed, 2 failed**.
- Failure 1: `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` timed out after five seconds while locating the Practice menu item. The workflow log does not include a stack source line or the semantic snapshot needed to prove whether the popup failed to open or the item selector failed. The test now waits for the visible `Study mode` popup heading before waiting for and clicking the item tag in the merged semantics tree. This adds a diagnostic boundary without changing queue or grading behavior.
- Failure 2: `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry` immediately asserted the retry card after the base question became ready. Optional-content loading is asynchronous, so the test could observe the base card before the expected failure notice had been emitted. The test now waits (up to 10 seconds) for the explicit failure notice before asserting the retry card and clicking Retry. No production loading/retry behavior changed.
- Updated the existing CI-wired Image Occlusion source verifier and handoff-consistency verifier; no new CI command was added. Local source checks passed: format rendering **49/49**, Image Occlusion feedback **21/21**, optional rich-content retry **9/9**, Study question loading **29/29**, handoff consistency **161/161**, CI Python inventory **4/4 (201 unique commands)**, and CI verification architecture **9/9**. Python `compileall tools`, Android workflow YAML parsing, and Bash syntax checks for `update.sh` and `scripts/bootstrap_android_tools.sh` passed. The protected `StudyForge_Plan.txt` SHA-256 remains unchanged.
- Toolchain inspection found OpenJDK **21.0.12.1**, but no JDK 17, Gradle executable, checked-in wrapper, Android SDK, or ADB. The documented bootstrap was attempted with the official Android command-line-tools URL, but stopped immediately because JDK 17 is missing and the environment does not permit the required root-level APT installation. No local Gradle/Kotlin/Android build or emulator test is claimed. The supplied GitHub Actions run is the Android runtime evidence for the previous Batch 42.55 source, not for this Batch 42.56 change.
- This batch changes only Compose instrumentation-test synchronization/diagnostics, existing source-verifier expectations, and project documentation; no production Kotlin or app behavior changed.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10. A fresh GitHub Actions run on the exact Batch 42.56 ZIP is required; no Android runtime pass is claimed for this batch.

## V3.2 Batch 42.53 — Image Occlusion Practice-mode and submit-target regression repair (2026-12-18)

- Inspected the exact `logs_133432344044.zip`. GitHub Actions successfully completed the Android-test Kotlin compilation, lint, JVM unit-test task, clean target/instrumentation APK assembly and instrumentation DEX gate (`Intrinsics` is present in both APKs). The Android 15 emulator executed **114 connected tests: 113 passed and 1 failed**. The sole failure is `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`.
- The failure snapshot still showed `Check labels` after the test's `onNodeWithText("Check labels").performClick()`. Re-inspection found that the test was named Practice but its shared helper left StudyScreen in the default Due mode; its queue fixture only returned a question for `DueNew`, not the `All` query used by Practice mode. The test also targeted the child text rather than the submit button's stable test tag.
- Updated the test fixture to return its question for both `DueNew` and `All`; explicitly selected Practice through the real three-dot Study options menu and waited for the Practice-mode indicator; and changed submission to `onNodeWithTag("image-occlusion-check-labels").performClick()` so the interaction targets the clickable Button node. The existing enabled-state, unmerged feedback wait, strict 1-of-2 count, per-region labels, and retained-field assertions remain.
- No production Kotlin, grading logic, FSRS/scheduling, Room/backup schema, app version/code, package/signing identity, offline-first behavior or original project plan changed. This is a test-fixture/interaction-target correction, not a claim that Android runtime acceptance is now complete.
- Extended the existing CI-wired Image Occlusion feedback verifier and handoff-consistency guard; no new CI command was added. Local focused static checks and source verifiers must be rerun against this exact cumulative ZIP. Android compilation and all 114 connected tests still require GitHub Actions.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.52 — Image Occlusion unmerged-tag wait and failure evidence (2026-12-14)

- Inspected `logs_133376432269.zip`: Android 15 executed **114 connected tests, 113 passed and 1 failed**. The only failure is `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, with `ComposeTimeoutException` at the five-second `waitUntil`. The ZIP contains workflow logs but no connected-test XML, so the exact runtime semantics tree remains unavailable.
- Re-inspected Batch 42.51 source. The wait queried `image-occlusion-feedback-count` in Compose's default merged semantics tree, while the diagnostic traversal used the unmerged tree. A merged ancestor can hide a descendant test tag; the wait may therefore be false even if feedback is present. This is a test-observability hypothesis, not proof that the production transition works.
- Updated the wait to query the feedback tag with `useUnmergedTree = true`. The test logs immediately after submission and captures Text, EditableText, ContentDescription and StateDescription in the assertion if the wait still fails. Strict count, per-region feedback, retained input and submit-action disappearance assertions remain. No production grading/state logic changed.
- Extended the existing CI-wired Image Occlusion feedback verifier and handoff consistency guard; no new CI command was added. Android compilation, lint/JUnit, APK DEX inspection and emulator tests must run in GitHub Actions on this exact ZIP.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.47 — Image Occlusion feedback diagnostics (2026-12-13)

The Batch 42.46 connected report passed the instrumentation APK gate and reported 113/114 connected tests passing. Added assertions proving both entered Image Occlusion values remain in their fields, the submit action is enabled, and the post-submit Compose semantics tree is emitted for diagnosis. The original 1-of-2 and per-region acceptance assertions remain unchanged. This is test-only diagnostics; no production grading/state behavior changed. GitHub Actions must compile and execute the test before the actual feedback state can be diagnosed.

## V3.2 Batch 42.46 — connected-test regression repairs

The Batch 42.45 connected-test report confirms the instrumentation APK `Intrinsics` gate passed; 114 tests ran with 111 passes and 3 failures. Batch 42.46 fixes the canonical lowercase backup fixture, the Ordering test's incomplete move sequence, and Image Occlusion's response-state merge. Focused source checks passed; Kotlin/Gradle compilation and a fresh Android connected run remain required before acceptance.

## V3.2 Batch 42.45 — instrumentation Kotlin runtime packaging experiment

Batch 42.44's same-build APK comparison found `Intrinsics` in the target APK but not the instrumentation APK. The resolved stdlib module was not represented in `mergeExtDexDebugAndroidTest` inputs. Batch 42.45 routes the pinned stdlib JAR through a dedicated resolvable configuration and a local file dependency on `androidTestImplementation`, and updates the CI artifact trace. This is not yet a confirmed fix; the instrumentation APK DEX assertion remains mandatory. Static source/CI checks passed (V2 integrity, handoff 145/145, CI inventory 4/4, architecture 9/9, compileall, YAML, Bash and embedded Python syntax); Android build/runtime execution must be confirmed by CI.

## V3.2 Batch 42.40 — instrumentation runtime class packaging verification (2026-12-13)

The Batch 42.39 dependency-only attempt did not stop the missing `kotlin.jvm.internal.Intrinsics` crash. Batch 42.40 adds an explicit runtime-only dependency and a CI preflight that inspects the resolved `debugAndroidTestRuntimeClasspath` and actual instrumentation APK DEX class definitions before emulator launch. The preflight is designed to distinguish unresolved dependency from DEX packaging. It has not yet run; no Android runtime pass is claimed.

## V3.2 Batch 42.39 — instrumentation APK Kotlin runtime dependency repair (2026-12-13)

- Investigated the Android 15 connected-test runtime crash: `ClassNotFoundException: kotlin.jvm.internal.Intrinsics` while starting `:app:connectedDebugAndroidTest`.
- Added a direct Kotlin stdlib 2.2.10 dependency to `androidTestImplementation`, because the instrumentation test APK is packaged separately from the app APK. Extended existing CI-wired source-integrity and handoff guards; no new workflow command was added.
- Static/source verification only. Gradle, instrumentation compilation and Android connected tests were not run locally; a fresh GitHub Actions run and connected-test XML inspection are required.
- No production Kotlin, schema, app version, FSRS/scheduling, signing identity, offline-first behavior or original blueprint changed.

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

- Fixed the unread-filter static verifier to inspect the named Compose test and accept `performScrollTo().performClick()` without requiring an exact modifier chain.
- The verifier still requires the Open-filter interaction, unread/read visibility, search input and no-match assertion. No runtime assertions were weakened.
- Focused static checks pass; fresh Android/JVM/Room/Compose execution remains required.

## V3.2 Batch 42.19 — CI verification architecture separation (2026-12-12)

- CI stages now report verifier inventory, static migration guards, static backup/restore guards, Study Log source guards, and general static guards separately.
- The Study Log search verifier accepts equivalent Compose scroll-then-click chains and checks the clear-search test's behavior rather than exact modifier syntax.
- Actual JVM, Room/Compose connected tests, lint and APK assembly remain independent execution stages. Fresh GitHub Actions evidence is required; no runtime pass is claimed by this process-only refactor.

## V3.2 Batch 42.18 — Study Log connected-test follow-up (2026-12-12)

- Reopened the latest Android connected-test XML and per-test Logcat. The supplied run contains 100 tests with 29 failures: one Room assertion, 27 Study Log Compose tests and one Exam-history rendering test. The earlier 31-failure count belongs to the prior report and is not reused as the current baseline.
- Corrected the Room fixture's final unread/resolved count. The original `paged-log-01` record is created resolved but unread; the global bulk-resolution operation intentionally does not alter read state. After resolving the three open matching TIMEOUT records, the correct resolved+unread count is therefore one, not zero. The operation's affected-row assertion (3), zero-open-match assertion, and read-state preservation remain explicit.
- Added `performScrollTo()` before legacy list-backed Study Log UI test interactions. The compatibility screen is a single vertically scrollable non-lazy column; controls and entries below the viewport must be brought into view before touch-driven Compose interactions. This retains the original callback, clipboard, filtering, ordering, investigation and record-state assertions rather than weakening or deleting them. Production navigation remains on the repository-backed paged screen.
- Stabilized the Exam-history test's viewport handling: it now waits for the saved-attempt payload callback, then scrolls the saved Ordering response into view before asserting the rendered sequence. The prior wait searched for off-screen text without first requesting it into view.
- Made saved Matching/Ordering history details independent of the optional `optionsJson` choices array. These formats carry their response and expected values in their encoded snapshots; legacy history rows without choices still render matching pairs or the user's/expected Ordering sequences. The Compose fixture now deliberately omits optional choices for Matching and Ordering to cover this fallback.
- Updated the CI-wired Study Log regression verifier. Local focused checks: runtime regression contracts **20/20**; investigation navigation **15/15**; production paged UI **23/23**; Study Log filters **13/13**; time range **13/13**; CI inventory **4/4 (200 unique commands)**; Python `compileall tools` passed.
- **Runtime status:** Android Gradle/JVM/Room/Compose/lint/APK and connected emulator tests were not run in this container. These static checks do not establish that any of the 29 connected-test failures are fixed. A fresh GitHub Actions connected-test run is required; retain all remaining failures as open until its XML is inspected.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

## V3.2 Batch 42.17 — Study Log connected-test regression repairs (2026-12-12)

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
- Repaired four Android-test source compilation errors without changing production behavior: removed obsolete explicit imports for Compose test APIs that are available as interaction members; replaced a nonexistent bulk DAO insert call with the existing suspend `insertStudyFailureLog` in a deterministic loop; and initially attempted `.onFirst()` for selecting a matching Compose node; Batch 42.10 replaces that unsupported method with indexed collection access.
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

- Corrected the stale `verify_v32_exam_attempt_history_parity.py` assertion: production history UI safely reads the saved label with `region.optString("label")`; the verifier had expected obsolete `${region.label}` syntax. The label and stable region ID remain required.
- Focused checks: Exam-history parity 33/33; Image Occlusion 31/31; Image Occlusion feedback 10/10; Image Occlusion geometry 11/11; restore batching 15/15; backup optional-row recovery 66/66; required-payload safety 16/16; Kotlin compile regression 7/7; handoff consistency 75/75; CI inventory 4/4 (199 commands); Python compileall passed.
- Verifier-only change; no production Kotlin, history persistence, backup/Room schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed.
- Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly and full GitHub Actions rerun remain pending. No phone testing before V3.10.

## V3.2 Batch 42.04 — backup optional-row verifier alignment (2026-12-12)

- Updated `verify_backup_optional_row_recovery.py` and `verify_v32_backup_restore_required_payload_safety.py` to recognize the actual bounded `for`-loop deletion implementation guarded by payload completeness.
- Preserved all safety requirements; focused checks pass 66/66 and 16/16. No production runtime or schema changes.
- Android build and full GitHub Actions remain pending; a new CI run is required.

## V3.2 Batch 42.03 — Kotlin compile regression repairs (2026-12-12)

- Fixed the missing `QuestionFormatRegistry` and `BackupQuestionIdentityRules` imports in `StudyForgeApp.kt`, resolving the reported unresolved references and the dependent type-inference diagnostic.
- Replaced suspend DAO member references passed to ordinary `forEach` with direct suspend calls inside the existing `importBackup` suspend function, for content-block and question-part cleanup.
- Supplied the required `read = true` argument to the Study Log matching-read repository call.
- Replaced invalid `JSONObject` property access (`region.label`) with `region.optString("label")` in saved Image Occlusion history rendering.
- Added CI-wired `verify_v32_kotlin_compile_regressions.py` (7/7). Focused existing checks passed: backup question identity 8/8, Study Log paged UI 23/23, Image Occlusion 31/31, Image Occlusion feedback 10/10, Image Occlusion geometry 11/11, handoff consistency 73/73, CI inventory 4/4 (199 commands), and Python `compileall`.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This container has no Gradle executable or checked-in wrapper, Android SDK or ADB. The supplied GitHub failure is the reported pre-fix compile evidence; the repairs are not yet certified by a new Android build.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` change. App 2.1.24/code 28, Room schema 17 and backup schema 15 remain protected. Continue V3.5/V3.9/V3.10 checkpoints; no phone testing before V3.10.

## V3.2 Batch 42.00 — root Markdown inventory diagnostics (2026-12-11)

Strengthened the handoff-consistency CI guard to compare the exact 13 maintained root Markdown filenames and print unexpected/missing entries on mismatch. This catches same-count substitutions as well as stale extras. It does not relax the clean-root invariant or change app behavior. Android integration remains at V3.5; broad regression at V3.9; device acceptance at V3.10.

## V3.2 Batch 41.99 — Numerical Practice UI acceptance coverage (2026-12-11)

Added a production Compose regression for chapter-scoped Numerical Practice and fresh-value regeneration after answer submission. The CI-wired source guard passed 10/10 and the CI verifier inventory now contains 198 unique commands. Android/Compose execution remains part of V3.5; no phone testing before V3.10.

## V3.2 Batch 41.98 — V3.5 CI source-preflight guard alignment (2026-12-11)

- Repaired eleven stale Python source-verifier assumptions found while preflighting the existing Android CI workflow. The repaired checks now match the current paged Study Log route, canonical type dispatch, Numerical template query, retry queue identity, projected exports and multipart accessibility code.
- Added `verify_v35_preflight_guard_alignment.py` (9/9) to CI; Python command inventory is 197. All 197 source commands passed after the eleven repaired guards were rerun.
- This is not the V3.5 Android integration pass. The current source ZIP must first be pushed; linked GitHub `main` is still at a 2026-12-09 commit. Android build/JUnit/Room/Compose/lint/APK evidence is pending.

## V3.2 Batch 41.97C — Study Log performance evidence and documentation closure (2026-12-11)

- Completed the 10k/50k host SQLite benchmark for the database-backed Study Log, covering keyset pages, filtered search, global/category aggregates, incident history/summary, bulk resolve+read and exact-once full export.
- Recorded medians, query plans and bounded page-materialization evidence in `HANDOFF_FOR_NEW_CHAT.md`, `ROADMAP.md`, `BUILD_STATUS.md` and the temporary remaining-work plan. The benchmark is part of the existing Android CI workflow.
- Host-only measurements show temporary B-tree sorting for the timestamp/ID tie-break and filtered search; aggregate/grouped queries scan the table. No speculative index or migration was introduced. Android Room/emulator evidence remains required at V3.5/V3.9.
- Updated the pagination design contract and acceptance documents to the current Room schema 17 baseline. App 2.1.24/code 28, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan are protected.
- Not run locally: Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. No phone testing before V3.10.

## V3.2 Batch 41.97B — Study Log database-backed UI migration (2026-12-11)

- Replaced the production Study Log full-history observer with a database-backed screen using 50-row keyset pages. Resolution, unread, category, relative/custom date, search and sort constraints now feed the SQL query model; stable `(occurredAt, id)` cursor ordering is retained.
- Moved global totals, unread/resolved counts, category counts, recurring question/category incident summaries and 14-day trend/category comparisons to Room aggregate projections. Incident navigation loads all occurrences for the selected question/category independently of the visible page, and two incidents can be compared from their global summaries.
- Preserved distinct bulk scopes: mark-all-read affects the full table; matching actions use the complete SQL filter; page actions touch only loaded rows. Resolve-and-mark-read now uses one filtered SQL update. Reopen remains separate and does not change read state. Resolved-only cleanup remains explicitly confirmed.
- Full diagnostics and privacy-conscious summary exports now iterate bounded keyset chunks inside one Room read transaction, pinning a consistent SQLite snapshot and excluding concurrent backdated inserts/state changes. Page loading includes explicit empty, error/retry and load-more states.
- Added Room runtime regression source for keyset pages, global aggregate/incident parity and complete repository export iteration, plus a Compose production-screen test for the 50-row/load-more flow. Added CI verifier `verify_v32_study_log_paged_ui.py` (23/23), updated the full-table observer guard (23/23), and reconciled three legacy callback verifiers with the production screen. All 31 current Study Log source-verifier scripts passed 92/92 checks; CI inventory passed 4/4 with 195 unique commands; Python compileall passed.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This environment has Kotlin/JDK but no Gradle executable, checked-in wrapper, Android SDK or ADB. Static checks and added runtime-test source are not runtime execution. No phone testing before V3.10.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` changes. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected.


## V3.2 Batch 41.97A — Study Log database query foundation (2026-12-11)

- Added deterministic keyset query primitives and a repository for database-side Study Log filters, global aggregates, incident history, filtered bulk updates and complete high-water-bounded export iteration. CI source/SQLite verifier passed 16/16.
- UI integration is not complete: the screen still consumes the unbounded full-history observer. Batch 41.97B must migrate every consumer; Batch 41.97C handles scalability evidence and documentation.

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
- Focused source verifiers: new parity verifier **10/10**; existing Exam evaluator, status, advanced-response and history-snapshot checks are run separately below. Python `compileall` and the CI inventory are checked for this batch. These source checks do not execute JUnit or Android runtime behavior.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original blueprint changes. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun in this environment.

## V3.2 Batch 41.93 — strict Exam history semantics for backup restore (2026-12-11)

- Hardened `ExamAttemptSnapshotRules` so present position fields must be exact integral JSON numbers; score fields must be actual finite non-negative JSON numbers; optional text/Boolean fields reject type coercion; saved answer status must match the shared Exam status enum.
- Multipart history now rejects non-array containers, malformed typed fields, unknown status values, invalid numeric awards, and awarded points above the saved possible points. Existing duplicate question/position/part checks and self-contained Numerical snapshot validation remain in place.
- Kept optional-field compatibility: legacy Exam rows without newer fields remain readable, and current `MANUALLY_AWARDED` Multipart rows remain accepted. No Room migration, backup schema change, live-question dependency or history truncation was introduced.
- Added four JUnit regression groups for coercion/fractional fields, status/type mismatches, malformed Multipart awards, and legacy/current compatibility. Added CI-wired `verify_v32_exam_snapshot_semantic_integrity.py` (**15/15**).
- Focused source checks passed: new semantic verifier **15/15**, Exam history parity **33/33**, backup Exam identity **15/15**, and CI inventory **4/4** (**191** unique Python verifier commands); Python `compileall` passed. These are static/source checks; Android/JUnit execution remains unverified.
- Environment recheck: OpenJDK 21 and Kotlin compiler 1.9.0 are present; Gradle executable, checked-in wrapper, Android SDK/ADB remain absent. **Not run:** Kotlin/Gradle Android compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. No full 191-command sweep is claimed.
- Protected invariants unchanged: app 2.1.24/code 28, Room schema 17, backup schema 15, registered migrations, FSRS/scheduling, package/signing identity, offline-first behavior, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V3.5/V3.9/V3.10 verification cadence remains unchanged.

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

## V3.2 Batch 41.87 — complete question-version recovery semantics (2026-12-10)

Saved question-version restore now applies the same complete format-to-payload validators used by backup and Question Pack preflight. This includes MCQ/True-False answer membership, Cloze deletion syntax, Numerical template/placeholder integrity, required Derivation blocks, Multipart parts, Image Occlusion media, and existing Multi-select/Matching/Ordering/rich-block checks. Present-but-invalid Multipart grading fields are rejected while absent legacy fields keep their defaults. Editor collection state reflects committed valid links. Focused source checks passed; Android/JUnit/Room execution remains pending V3.5.

---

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

- Shared trim/case-insensitive numerical template block recognition across codec, authoring, repository, editor, Question Pack and Room projection queries. Regression source covers padded legacy kinds, duplicate detection, payload bounds and Room catalogue hydration. CI verifier 11/11; Android execution pending.
- No schema, migration, release identity, FSRS/scheduling, backup schema, signing or original-plan change.

## V3.2 Batch 41.84 — canonical question-format lifecycle consistency (2026-12-10)

- Extended `QuestionFormatRegistry` with shared canonical matching and dispatch helpers. Library filtering and saved in-memory Study presets now handle registered type casing/whitespace consistently while retaining a conservative fallback for unknown types.
- Closed database-boundary gaps: Room Library page/count filters, filtered Study snapshots, Exam eligibility and both unfiltered Study fast paths now trim ASCII whitespace and fold case before comparing persisted type strings. Added Android Room regression source for legacy casing plus tab/newline padding.
- CSV import now validates Cloze, MCQ, Multi-select, Matching and Ordering using canonical registered types while retaining the original imported type spelling. CSV/Anki export now omits legacy-cased Image Occlusion records consistently. The table-import persistence path also validates through the registry instead of silently downgrading accepted legacy types to Flashcard.
- The editor now opens legacy registered types using canonical UI dispatch and preserves the original persisted type spelling when saving the same format. Export omission counts and Question Pack preview messaging use canonical matching.
- Added JUnit regression source for mixed-case/whitespace interchange, library filters and saved Study presets; added Room instrumentation source for database filters and queue paths. Added CI-wired `verify_v32_format_lifecycle_canonicalization.py` (**30/30**). Registry direct Kotlin/JVM smoke passed **5/5**; format-rendering verifier passed **37/37**; prior advanced-format canonicalization passed **9/9**; CI inventory passed **4/4** with **183** unique commands; Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. This batch has source/static and isolated registry JVM evidence only.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

## V3.2 Batch 41.83 — canonical runtime routing for legacy question types (2026-12-10)

- Closed a remaining cross-layer gap after Batch 41.81: Study rendering/grading, required-payload preloading, Study Log retry, and timed Exam payload selection/eligibility now resolve registered types through `QuestionFormatRegistry` instead of relying on exact persisted-string casing/whitespace. The normal queue and retry paths use canonical runtime copies only; Room values are not rewritten.
- Added a Compose regression source case for a Matching question stored as `  mAtChInG  ` and expanded the format-rendering guard. Added CI-wired `verify_v32_study_format_canonical_routing.py` (**9/9**); format rendering verifier passed **37/37**; numerical integration verifier passed **10/10**. Advanced-format canonicalization **9/9**, derivation payload integrity **10/10**, derivation integrity **12/12**, derivation practice **21/21**, numerical engine **17/17**, numerical MCQ **11/11**, numerical practice **15/15**, CI inventory **4/4** with **182** unique commands, and Python `compileall` passed.
- **Not run:** JUnit, Gradle/KSP Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The current environment has JDK 21 but no Gradle executable/Wrapper or Android SDK/ADB; this is source/static evidence, not Android acceptance.
- No schema/migration/app version/backup version/FSRS/scheduling/signing/offline-first/original-plan change. V3.5/V3.9/V3.10 verification cadence remains unchanged.

## V3.2 Batch 41.82 — derivation payload integrity and lossless editor serialization (2026-12-10)

- Strict derivation source validation now checks every nonblank line. A malformed line in a mixed valid/invalid derivation is rejected instead of being silently omitted by the permissive display parser. Structured authoring and backup/import validation both use the strict validator.
- The legacy-compatible five-column line format now escapes literal pipe and broken-bar characters losslessly. New serialized literal broken bars are doubled; a single legacy broken-bar escape continues to decode as a pipe.
- Added JUnit regression source for mixed malformed payloads, import/authoring validation and delimiter round-trip. Added CI-wired `verify_v32_derivation_payload_integrity.py` (**10/10**). Direct Kotlin/JVM compile + smoke passed **4/4**.
- No schema/migration/app version/backup version/FSRS/scheduling/signing/offline-first/original-plan change. JUnit and Android build/runtime gates remain pending; V3.5/V3.9/V3.10 cadence is unchanged.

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
- Added CI-wired `verify_v32_study_session_snapshot_restore.py` covering active repository wiring, bounded snapshots, saved-state queue identity/readiness, empty-snapshot handling, explicit refresh invalidation, Due quota partitions, ordered hydration and the existing Room regression coverage. It passed 16/16, including a Room runtime regression source for an empty point-in-time queue that remains empty after later inserts until explicit refresh.
- This is a focused Study-session state correction and source-contract update. No Room/backup schema, migration, app version, versionCode, FSRS algorithm, scheduling policy, signing identity, offline-first behavior, or original blueprint changed. Android compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution and phone acceptance were not run; the V3.5/V3.9/V3.10 verification cadence remains in force.

## V3.2 Batch 41.78 — CI regression inventory and saved-session backup verifier alignment (2026-12-10)

- Executed all 177 Python verifier commands from the prior Android workflow in bounded groups. The sweep identified two stale backup/session verifiers that were still expecting a removed direct reconciliation call and obsolete collection-ID variable.
- Updated the verifiers to match the current bounded post-merge identity lookup: only nonblank collection IDs referenced by incoming saved sessions are queried, IDs are chunked to 900, and the shared reconciliation rule clears missing IDs without changing other preset fields. Corrected checks passed 10/10 and 13/13.
- Added a CI inventory verifier (4/4) that checks every workflow Python script exists, duplicate invocations are absent, and the saved-session restore verifiers remain wired. Android workflow now contains 178 Python verifier commands.
- All 177 pre-existing workflow commands passed across bounded groups after the two corrections; Python compileall passed. This is CI/static-verification hardening only, not Android build or runtime evidence. No runtime/schema/version/FSRS/blueprint changes.

## V3.2 Batch 41.77 — unfiltered Study queue index fast paths (2026-12-10)

- Added dedicated Room fast paths for unfiltered Due, DueNew and DueReview queues. They retain the due-time eligibility rules, standard-review format allow-list, stable `dueAt ASC, id ASC` order and hard session limit while avoiding the general filter query's CASE-based sort. Added a matching unfiltered All-mode fast path using the existing `updatedAt DESC, id ASC` index order.
- Repository routing is conservative: the fast path is used only when every saved-preset/filter field is at its default and ordering is compatible. Any subject/chapter/topic/tag/type/status/collection/performance filter, randomized order, or weakest order continues through the general query. No schema/index migration was needed.
- Added Room runtime regression coverage for null/overdue/future due dates, DueNew/DueReview separation, unsupported Numerical exclusion, equal-due-time ID tie-breaking, whitespace-filter fallback, All-mode order and bounded snapshots. Added CI-wired `verify_v32_study_queue_fast_paths.py` (11/11).
- Expanded the host SQLite 10k/50k benchmark to include DueNew, DueReview and unfiltered All queue query plans and bounds. Results: 17/17 checks passed at both sizes; the due variants and All queue use their intended ordering indexes without temporary ORDER BY trees. Host timings are diagnostics, not Android Room/device measurements.
- Android Gradle/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, GitHub Actions and phone acceptance were not run locally. Existing app/schema/backup/FSRS/signing/offline-first invariants remain unchanged; `StudyForge_Plan.txt` checksum is preserved.

## V3.2 Batch 41.76 — bulk collection integrity and CI verifier alignment (2026-12-10)

- Fixed the Library bulk collection handler's out-of-scope `validIds` reference. The handler now obtains only referenced collection identities plus the target through bounded 900-ID DAO queries; stale links are filtered with `CollectionMembershipRules.retainExisting` before the transactional, versioned membership update.
- Added pure-rule regression coverage for dangling IDs and stable ordering. Updated CI source verifiers to match the current bounded backup identity-projection, preset reconciliation, and bulk Library behavior rather than obsolete implementation details.
- Focused source checks passed: backup cross-record 15/15; optional backup recovery 66/66; preset reconciliation 13/13; handoff consistency 18/18; current V2 integrity, schema-12 compatibility, bulk collection and bulk selection checks passed. Kotlin 1.9 helper compile and 3/3 JVM smoke assertions passed.
- Full CI static sweep timed out after 300 seconds; Android build/JUnit/Room/lint/APK/CI/emulator/device tests were not run. No schema, app version, backup schema, FSRS or scheduling change.

## V3.2 Batch 41.75 — V3.5 integration checkpoint readiness guard (2026-12-10)

- Added a CI-wired 15-check verifier protecting V3.5 Android lint, complete JVM tests, Room/Compose instrumentation, debug/release APK assembly, 10k/50k benchmark execution, report/APK artifact uploads, and the V3.9/V3.10 acceptance cadence.
- Readiness verifier: 15/15. Synthetic host SQLite benchmark: 9/9 checks at 10,000 questions and 9/9 at 50,000 questions. These are not Android Room/device performance measurements.
- Existing handoff consistency: 16/16; Python compileall passed. Android build/JUnit/Room/lint/APK/CI/device gates remain unrun. No runtime/schema change.

## V3.2 Batch 41.74 — development-log recovery and verifier correction (2026-12-10)

- Recovered the chronological development log from the last known good Batch 41.70 archive after discovering that recent cumulative archives contained a duplicate build-status document at `DEVELOPMENT_LOG.md`. Reconstructed concise entries for Batches 41.71–41.73 from their recorded handoffs/status summaries.
- Corrected the handoff-consistency verifier so it requires the current development-log heading and preserved prior batch entries, rather than accepting the older 41.72 note as proof that the latest update was logged. Strengthened verifier passed 16/16.
- Documentation and static guardrail only; no runtime/schema or release invariant changed. Android build/JUnit/Room/lint/APK/emulator/phone gates remain as scheduled.


## V3.2 Batch 41.73 — rapid-batch completeness audit (2026-12-10)

- Audited the cumulative handoff and active project records after the recent rapid batches. Found and corrected a stale current-source marker in `PROJECT_PLAN.md` (it still said Batch 41.71 while all other active status records identified Batch 41.72).
- Added `verify_current_handoff_consistency.py`, CI-wired beside the V3 acceptance path checks. It checks the current batch across the handoff, master plan, implementation/build status, roadmap, delivery plan and development log; it also protects the original plan checksum, root Markdown count, and V3.5/V3.10 milestones.
- This is an audit/documentation/CI-guardrail update only; no application runtime, database, backup, scheduling, version or signing behavior changed.
- Added a 12-check handoff-consistency verifier and CI wiring. The verifier passed **12/12**; Python compileall and focused V3 acceptance/backup/Study regression checks were also run. A full all-verifier sweep exceeded the local command time limit and is not claimed as passed. Android build/runtime and device gates remain unrun, as scheduled.


## V3.2 Batch 41.72 — recoverable optional Study content failures (2026-12-10)

- Fixed a Study usability gap: optional rich-content query failures previously left ordinary question cards usable but silently omitted supplemental blocks with no in-card recovery action. Standard cards now show a non-blocking warning and a **Retry additional content** action. Retry clears the stale empty cache/error and re-enters the existing bounded, two-card prefetch flow; it does not reload the Study queue or block the base question.
- Required Derivation, Image Occlusion and Numerical payloads retain their existing required-payload gate and Study Log recovery path. Multipart parts remain separately required. No database/schema, backup, FSRS, schedule, timeout, or version changes.
- Added a Compose regression that forces the first optional payload read to fail, confirms the base Flashcard remains answerable, retries, then confirms the rich block appears on the second read. Added CI-wired `verify_v32_optional_rich_content_retry.py` (9/9) and updated Study loading/format verifiers for the new contract.
- Source checks: optional retry 9/9; Study loading 29/29; format rendering 33/33. Android Compose test source added but not executed locally; Android build/JUnit/Room/lint/APK/device gates remain deferred to the planned V3.5/V3.9/V3.10 checkpoints.

## V3.2 Batch 29 — Numerical template editor accessibility (2026-11-28)

- Added semantic headings for the numerical-template editor and seeded preview, polite preview live announcements, and current/action state descriptions for Draft/Verified chips.
- Added an 8-check verifier and CI wiring; V3-specific static verifier group passes 43/43. Android build/runtime/device verification remains pending.

## V3.2 Batch 28 — Library accessibility (2026-11-28)

- Added polite live-region announcements for Library result counts, loading errors and empty results; semantic headings for question prompts; descriptive Edit/Delete labels with 48dp targets; and selected-state descriptions for multi-select checkboxes.
- Added a 10-check static verifier and CI wiring.
- The V3-specific static verifier group passed 42/42. Android build/runtime/device verification remains pending. No schema/version/FSRS/scheduling/signing/blueprint changes.

## Current update — 2026-11-27 (V3.2 Batch 11 — Image Occlusion per-region feedback)

- Added a reusable `gradeRegions` result model that reports each authored region in original diagram order as CORRECT, INCORRECT, or UNANSWERED, including the learner's submitted label.
- Updated Study after Check labels to show a correct-region count and per-region status, submitted label, and expected label. Exact all-regions correctness remains the scheduling/grading rule; this is transparent formative feedback, not partial credit.
- Added JUnit source coverage for correct, incorrect, unanswered, ordering, and malformed-region behavior. Added `verify_v32_image_occlusion_feedback.py` (9/9 source-contract checks) and wired it into Android CI's static verification step.
- All eight `verify_v32_*.py` scripts pass (146 checks total). JUnit source is not executed; no Gradle/Android build, lint, emulator, CI run, APK, or physical-device test was performed. These remain deferred to the agreed halfway checkpoint.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling, or signing changes.

## Current update — 2026-11-27 (V3.2 Batch 10 — Image Occlusion accessibility and history review)

- Added screen-reader descriptions to each diagram mask. Hidden masks announce their region number/ID and that the answer is hidden; revealed masks announce the correct label.
- Clarified that diagram mask numbering matches the answer-field order in both Study and Exam, and added region-specific supporting guidance to each label field.
- Improved Progress > Exam history for Image Occlusion: saved attempts now show each numbered region's submitted label, correct label, and Correct/Incorrect/Unanswered status from the existing encoded snapshots.
- Expanded `ImageOcclusionRulesTest.kt` with unknown-ID, blank-response, duplicate-ID, 101-region-limit and malformed-JSON cases.
- Expanded `verify_v32_image_occlusion.py` to 31 source-contract checks; it passes 31/31. All seven `verify_v32_*.py` scripts pass (137 checks total).
- Android Gradle/Compose compilation, lint, JUnit execution, emulator, CI, APK and physical-device testing remain deferred to the agreed halfway checkpoint. Source-contract checks are not Android runtime evidence.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling or signing changes. Existing exact all-regions scoring is unchanged.

## Current update — 2026-11-27 (V3.2 Batch 9 — Image Occlusion and Diagram Labelling)
- Added an Image Occlusion question type using existing question fields and content blocks: `optionsJson` stores region IDs and normalized image-relative rectangles (x/y/width/height percentages); `answer` stores the canonical region-ID→correct-label JSON map; an existing embedded IMAGE content block stores image bytes and accessible alt text.
- Added structured region authoring syntax (`id|x|y|width|height|correct label`), coordinate/ID/label bounds, diagram preview with numbered occlusion masks, and mandatory embedded image + alt text validation.
- Added reusable diagram renderer with rectangular masks positioned over the offline image; Study learners type labels for each numbered region, check the complete response, and then see the correct labels. Exam eligibility, response entry, exact grading, readable result review, and encoded history snapshots support the new format.
- Backup/version history already persist content blocks and existing question fields; JSON backup restore now validates region geometry, answer mapping, embedded image bytes, and alt text before the import transaction. No Room or backup schema migration.
- CSV/Anki TSV intentionally omit Image Occlusion because those portable text formats cannot carry embedded image media/geometry; export reports the omitted count and import explains that JSON backup is required.
- Added `ImageOcclusionRulesTest.kt` (not run) and `tools/verify_v32_image_occlusion.py` (20/20 source-contract checks). The complete V3.2 source verifier set passed locally.
- Android Gradle/Compose compilation, lint, JUnit, emulator, CI, APK and physical-device testing remain deferred until the agreed halfway checkpoint. Do not treat source checks as Android build/runtime evidence.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling or signing changes. Scoring is exact all-regions matching; no partial credit in this batch.

## Current update — 2026-11-27 (V3.2 Batch 8 — Matching and Ordering)
- Added Matching and Ordering question types using existing question fields: JSON left-to-right mappings for Matching and JSON correct-order arrays for Ordering.
- Added authoring/previews, Study interactions, exact grading, Exam eligibility/results/snapshots, CSV import/export validation, backup pre-restore validation and type filters.
- Source-contract checks: 27/27. JUnit cases were added but not run; Android build/lint, JUnit, emulator, CI and device testing remain deferred until the halfway checkpoint.
- No Room/schema, backup schema, app version, FSRS, scheduling or signing changes.

## Current update — 2026-11-27 (V3.2 Batch 7 — Multi-select)
- Added Multi-select authoring/preview, exact-set grading, checkbox interactions in Study and Exam, validated Exam eligibility, readable/encoded result snapshots and per-option history feedback, filters, CSV interchange and pre-transaction JSON backup validation.
- Correct answers use a JSON array in the existing answer field; no schema migration. Multi-select scoring is all-or-nothing.
- Source checks: 21/21 multi-select, plus the existing V3.2 derivation/multipart source checks. JUnit/Android/CI/device testing deferred to the halfway checkpoint.
- No Room/backup schema, app version, FSRS, signing or original plan changes.

## Current update — 2026-11-27 (V3.2 Batch 6 — Transparent multipart grading)
- Added a pure per-part grading result with explicit UNANSWERED, CORRECT, INCORRECT and MANUALLY_AWARDED states.
- Multipart score summaries now separate automatically correct, automatically incorrect, manually marked and unanswered parts; manual marks count as answered and remain clamped to the configured part maximum.
- Exam result review displays each part's status, automatic points and final awarded points. Saved exam snapshots now include a manual-mark flag and status while retaining all prior snapshot fields.
- Added focused JUnit source cases for status distinctions, bounded manual awards and score outcome counts, plus `verify_v32_multipart_grading.py` (11/11) wired into CI.
- Android Gradle/Compose build, JUnit, emulator, CI and physical-device testing remain deferred until the agreed halfway checkpoint. These source checks do not establish Android build/runtime success.
- No Room/database migration, backup schema, app version/versionCode, FSRS, scheduling or signing changes.

## Current implementation progress — 2026-12-10 (V3.2 Batch 41.87)

Saved question-version recovery now uses complete cross-format payload validation. Numerical/Cloze/Multipart/MCQ/True-False/Derivation/Image Occlusion version snapshots are checked before replacing current content; malformed present Multipart grading values are not silently defaulted. Focused source checks and CI inventory passed (186 commands registered). Android/JUnit/Room/Compose execution remains pending V3.5.

## Current implementation progress — 2026-11-27 (V3.2 Batch 5)
- Added safe validation of imported derivation blocks before any database transaction, preserving existing user content if a backup contains malformed/oversized derivation data.
- Added source regression coverage for legacy/current import, malformed content and full version snapshot restoration; verified raw text/order preservation for export and version history.
- Source checks: integrity 11/11, editor 15/15, learner practice 21/21. Android/JUnit/device verification remains deferred to the halfway checkpoint.
- No backup or Room schema change.

## Current implementation progress — 2026-11-27 (V3.2 Batch 4)

- Added structured derivation authoring with separate fields for step title, expected equation, explanation, accepted alternatives and hint.
- Authors can add/remove/reorder steps within the 1–40 step limits and see equation and learner previews.
- Existing line-based storage and old derivation formats remain compatible; no migration introduced.
- Static checks passed 15/15 for the editor and 21/21 for derivation practice. Android/JUnit/device verification remains deferred to the halfway checkpoint.

## Current update — 2026-11-27 (V3.2 Batch 2 — Derivation hints)

- Extended the derivation step format with an optional fifth field for a learner hint: `title | equation | explanation | accepted alternatives | hint`.
- Added a Show/Hide hint control that does not reveal the expected equation; hint visibility resets when changing steps.
- Added a derivation completion message after the final step is checked or revealed.
- Preserved the legacy three-field and Batch 1 four-field formats. Hint text is bounded to 1,000 characters; equations/explanations and accepted alternatives retain existing limits.
- Added parser/validation tests and expanded the CI source-contract verifier. Android build and device verification remain pending.
- No database/schema, backup, app version, FSRS, or signing changes.

## Current implementation progress — 2026-11-27 (V3.2 Batch 3)

- Derivation practice now displays overall completion progress and a completed-step count.
- Numbered step navigation supports revisiting completed work, but prevents jumping ahead until all preceding steps are complete.
- Completion markers persist while moving between steps in the currently open derivation; transient typed response, hint visibility and reveal state reset on navigation.
- Per-step check-attempt counts are displayed. The final completion message now requires every step to be checked or revealed.
- No persistence/schema change; progress is session-local and is not retained after leaving/recreating the derivation view.
- Android build/JUnit/emulator/CI/device verification is intentionally deferred until the user's requested halfway checkpoint.

## Current implementation progress — 2026-11-27 (V3.2 Batch 1)

- Added interactive DERIVATION step practice with typed attempts, conservative text matching, explicit reveal and gated step progression.
- Added optional accepted alternative expressions while retaining the legacy three-field format.
- Added JUnit source coverage and CI static verifier (13/13). Standalone Kotlin rules compilation passed.
- Full Android build/JUnit/emulator/device verification remains pending. No schema, backup, app version, FSRS or signing change.

# StudyForge — Version 3 Delivery Plan

**Planning baseline:** 2026-11-26  
**Status:** V3.2 Batches 1–11 source implemented; Android CI and device acceptance pending. V3.0/V3.1 acceptance gates remain open until evidenced.  
**Current source baseline:** 2.1.24 / versionCode 28 / Room schema 17 / JSON backup schema 15.  
**Source of truth:** the current source tree and this plan; the original `StudyForge_Plan.txt` remains preserved and unchanged.

## Current implementation progress — 2026-11-27 (V3.1 Batch 8)

- Added the learner-facing Study > Numerical Practice section on top of the V3.1 numerical-template engine.
- Subject/chapter filters include All subjects and All chapters. The pool is shuffled and generated variants use fresh seeds.
- Learners can check a free-response answer, see the generated answer and explanation, repeat the same equation with New values, or advance to the Next equation.
- Only VERIFIED templates participate; numerical practice is separate from FSRS review logging.
- Bounded Room catalogue query (maximum 1,000) and batched rich-block hydration; no schema or backup change.
- Source gates pass; Android lint/Compose/JUnit/emulator and device verification remain pending.

## Current implementation progress — 2026-11-26

The user explicitly authorized beginning V3 work. Implementation is proceeding on the V3 planning-baseline source package. This does not mean V2 release acceptance is complete: the bottom-navigation fix still needs exact-APK confirmation, Progress/other-screen polish remains open, and final CI, populated migration, backup/restore, and signing/update checks remain release gates. V3 work is kept as source work only; no APK version or Room schema version is bumped in this batch.

### V3.0 batch 1 — data-layer foundation (implemented in source; Android build pending)

- Added Room Paging 3, Paging runtime and Compose dependencies.
- Added a lightweight `QuestionLibraryRow` projection that excludes answer, explanation, LaTeX and rich content payloads.
- Added parameterized Room paging and count queries for text, type, status, difficulty, subject, chapter, topic, tag, exam, source, date, collection and performance criteria.
- Added deterministic `updatedAt DESC, id ASC` ordering.
- Added `QuestionRepository` with 30-row pages, prefetch distance 10 and bounded 90-row loaded window.
- Added `LibraryViewModel` with criteria-driven cancellation/replacement of stale paging streams.
- Added a reusable Compose `PagedQuestionRows` renderer with stable keys and refresh/append loading, empty, error and retry states.
- Added bounded Study queue ID snapshots (maximum 500) and ordered card hydration in SQLite-safe chunks; this prevents rating-induced sort changes from shifting the active session order.
- Added Room runtime regression coverage for stable page order, DB filters, lightweight result rows, queue snapshot order and rating-time reordering.
- Kept Room schema 15 and JSON backup schema 15 unchanged. FSRS rules and existing UI flows are not changed in this batch.

### V3.0 batch 2 — production Library Paging integration (source implemented; runtime validation pending)

- Replaced the active Library destination with `PagedLibraryScreen`, which collects the `LibraryViewModel` Paging flow through `collectAsLazyPagingItems()` and renders the lightweight `QuestionLibraryRow` projection with stable IDs.
- Moved the active Library's query, type/status/difficulty, subject/chapter/topic/tag, exam/source, date, collection and performance criteria into the criteria-driven ViewModel/Room query path. Search remains debounced; changing criteria replaces the paging stream.
- Replaced in-memory saved-preset match calculations with Room `COUNT(*)` queries. Preset chips show fresh counts and presets can be applied, saved and deleted with confirmation.
- Reworked active Library selection to retain stable question IDs across loaded pages. “Select loaded rows” is explicit; status/difficulty/tag/collection bulk actions hydrate selected entities in SQLite-safe chunks and preserve per-question version snapshots and transactional membership changes.
- Edit/open, delete and manual scheduling resolve the current record by stable ID on demand; rich answer/explanation/media payloads are not part of paged rows.
- Added the `lifecycle-viewmodel-compose` dependency and kept the Room page/count query tag matching case-insensitive substring-compatible with the former Library filter. Added a Room instrumentation assertion for that behavior.
- Updated the Batch 2 readiness verifier. It now passes its source-shape checks for active production wiring, Paging collection, Room counts and ID-based selection/bulk operations.
- Restored global tag-manager create/rename/delete UI and database-backed tag usage counts; tag rename/delete load only questions containing the exact tag token. Removed the unused legacy full-list Library composable after feature parity migration. No Room schema, JSON backup schema, FSRS, versionName/versionCode, or signing identity changes.

Global tag-manager CRUD has now been restored in the paged destination. Tag usage counts and tag-to-question lookups are database-backed; create/rename/delete and bulk tag edits remain transactional at the app boundary. The root app still observes the full question list for Home/Study/Progress and other legacy consumers; this batch removes that list from the active Library destination, not from the whole app. The Study screen has not adopted bounded queue snapshots yet.

### V3.0 batch 3 — database-side bounded Study queue contract (source implemented; integration/runtime validation pending)

- Added `StudyQueueQuery`, an immutable session-start criteria object covering existing Study modes, Topic selection, saved-preset subject/chapter/topic/tag/difficulty/exam/type/status/performance filters, collection membership, and a validated 1–500 question bound.
- Added a parameterized Room query that selects only question IDs, applies supported criteria in SQLite, and orders Due, Ordered, Weakest, Random, and default modes explicitly with a stable question-ID tie-breaker. Random order is materialized once in the returned ID snapshot, so later rating updates cannot reshuffle the active snapshot.
- Added a repository entry point for the richer queue contract while retaining the original queue API for compatibility. Card hydration remains on-demand and reorders fetched entities to the snapshot ID order.
- Added Room instrumentation coverage for saved-preset filters, collection membership, Due/Ordered ordering, and Weakest selection, plus pure query-contract validation tests and a source-readiness verifier.
- No Room schema, backup schema, FSRS policy, app version, or signing identity changes.

**Boundary:** this batch establishes the database-side queue contract; the current `StudyScreen` still receives the legacy full question list and has not yet switched to this API. Session progress/process-recreation persistence, per-day Due quotas/order parity, and full Study UI integration remain open. This is not the V3.0 Study migration acceptance gate.


### V3.0 batch 5 — Home and Progress core aggregates (source implemented; Android runtime pending)

- Added compact Room aggregate projections for Home dashboard totals: question count, collection count, summed question review count, and due count. Home no longer derives those dashboard metrics by scanning the observed question list.
- Added a Room aggregate projection for Progress headline metrics: total/due/new/learning/mastered question counts; total/scored/correct reviews; 30-day scored/correct reviews; last-seven-day review count; and distinct active review days. Progress headline values now consume this projection rather than recounting the complete question and review-log lists.
- Added a Room instrumentation test source that seeds mixed New/Learning/Review records and scored logs, then asserts Home and Progress aggregate values. Added `verify_v3_batch5_readiness.py` to CI and the source-integrity gate.
- No Room schema, JSON backup schema, FSRS, app version, versionCode, package identity, signing configuration, or original `StudyForge_Plan.txt` changes.

**Boundary:** this is the core aggregate migration, not removal of every full-list observation. `StudyForgeApp` still observes full questions for legacy tag discovery, editor/export/backup and other consumers; Progress still uses full review logs and question rows for detailed topic/type/subject/chapter analytics and recent review prompt resolution; exam attempts remain observed as a full list for score distribution, median/trend, and history. Those detailed projections and bounded recent-history queries remain open. Android Gradle/KSP, Room instrumentation, CI and device execution remain unverified in this environment.





### V3.0 batch 7 — lazy rich-content hydration and scalability diagnostics (source implemented; Android runtime pending)

- Removed root full-table `observeContentBlocks()` and `observeQuestionParts()` collectors. Study loads ordered rich blocks only for the active question; Exam loads multipart parts only for the bounded active queue IDs and blocks exam start until hydration succeeds.
- Added a bounded Room `IN (:questionIds)` parts query and instrumentation test source for per-question/active-snapshot hydration.
- Added a reproducible host-side SQLite synthetic benchmark at 10k/50k questions for Library paging, Due queue, collection paging, recent reviews and active-card rich content, including `EXPLAIN QUERY PLAN`. Added a 9-check source gate and CI steps.
- Host functional checks pass at both sizes. Query plans identify unindexed scans for Library first-page order and Due queue order, and a scan for collection paging. The content-block query uses the `(questionId, position)` index. No speculative Room index migration was introduced; index and collection-query optimization remain explicit next work.
- Host benchmark timings are diagnostics only, not Android device performance evidence. Android compilation, JUnit, Room instrumentation, CI execution, memory/frame profiling and physical-device benchmarks remain unverified.
- No Room/backup schema, FSRS, app version, versionCode, signing identity or original `StudyForge_Plan.txt` changes.

### V3.0 batch 6 — detailed analytics and remaining root full-list removal (source implemented; Android runtime pending)

- Moved detailed Progress type accuracy, weak topics, weak subjects, weak chapters and mistake-category counts into Room aggregate projections.
- Added an eight-row recent-review projection joined to question prompts, plus a database-grouped 14-day daily activity projection. The Progress screen no longer receives full question or review-log lists.
- Moved exam attempt count, average, best, median, latest-five-vs-previous-five trend and score-band counts into a Room aggregate; only the latest ten attempts are observed for history display.
- Replaced Study's full review-log input with scalar New/Review daily quota counts.
- Removed root-level full question, review-log and exam-attempt observations. The editor resolves its selected question by ID; legacy comma-separated tag discovery uses a recursive Room query.
- Added Room instrumentation coverage and a Batch 6 CI source gate. SQLite smoke tests verified the exam aggregate values and case-insensitive tag splitting.
- Preserved full explicit backup/export snapshots, Room schema 15, backup schema 15, app identity 2.1.24/code 28 and FSRS behavior.

**Boundary:** this removes the root's full question/review-log/exam-attempt observers, but other full-list flows remain where the current UI or explicit backup/export requires them (notably content blocks, question parts, collection links, and complete backup snapshots). Android Gradle/KSP compilation, Room instrumentation, CI/device execution and 10k/50k benchmarks remain unverified.

### Not yet complete in V3.0

- The active Library is paged, Study uses bounded queue snapshots, and the root no longer observes the full question/review-log/exam-attempt tables. Full-list rich-content, question-part, collection-link and explicit backup/export flows remain.
- Home dashboard and all current Progress headline/detail analytics use Room projections (Batches 5–6); recent review history and exam history are bounded. Collections and rich-content/query boundaries remain.
- The active Study screen is already switched to bounded Room session snapshots; queue IDs/fingerprint and the empty-snapshot readiness marker are saved for process recreation. DueNew/DueReview quotas and the 500-card bound are wired. The remaining gate is Android/Compose process-recreation and mode/order runtime acceptance, plus measured 10k/50k device performance.
- Add measured indexes only after query-plan/benchmark evidence; run 10k/50k datasets and capture memory/query/frame metrics.
- Full Gradle, KSP, Room instrumentation, emulator and device validation remain pending.

## 1. Version 3 mission

Version 3 turns StudyForge from a feature-rich personal question library into a scalable, deterministic problem-solving and study system. Work is grouped into three substantial releases, not many small feature drops:

1. **3.0 — Scalable data and study foundation**
2. **3.1 — Deterministic numerical question engine**
3. **3.2 — Stepwise problem solving and advanced question formats**

The order is intentional. The data/query foundation comes first so advanced content and larger libraries do not deepen the current full-list loading bottleneck. Numerical and richer question formats build on that foundation.

## 2. Non-negotiable constraints

- Remain offline-first. Core Library, authoring, and Study flows must work without network access.
- Preserve existing question IDs, collection memberships, review logs, FSRS memory state, review history, presets, exam attempts, and question versions.
- Do not change FSRS scheduling policy as part of pagination or UI work. Any later scheduler change requires a separately approved specification and reference tests.
- Keep current backup imports compatible. Any schema change must be additive, migrated, runtime-tested on populated databases, and covered by old-backup fixtures.
- Prefer no Room schema change for paging itself; add indexes or a search table only when query plans and benchmarks justify them.
- Never silently turn imported or AI-generated content into Verified content.
- No credentials, signing keys, or private API secrets in source control or APKs.
- Do not call a batch complete based only on source edits. Record unit tests, Room runtime tests, CI build, migration/backup tests, and device acceptance separately.
- Do not modify `StudyForge_Plan.txt`; it is the preserved original blueprint.

## 3. Release batches

### Version 3.0 — Scalable data and study foundation

**Goal:** stop loading the entire question library into shared app memory and make Library/Study remain responsive as the collection grows.

#### Data architecture

- Add the compatible AndroidX Paging 3 runtime and Compose integration.
- Introduce a clear `QuestionRepository` and screen `ViewModel` boundary around database access; avoid keeping every question in a root composable state object.
- Add Room DAO paging queries returning `PagingSource<Int, QuestionEntity>` (or a projection/summary type where a full entity is unnecessary).
- Expose `Pager` / `Flow<PagingData<…>>` from the ViewModel and render through Compose lazy layouts with stable item keys and explicit loading, empty, error, and retry states.
- Keep paging configuration centralized and benchmark-tuned. Initial planning target: 30 rows per page with a modest prefetch distance; treat these as tunable values, not a permanent contract.
- Ensure every sort has a stable secondary key (question ID) to prevent duplicate/missing rows when records share the same sort value.

#### Database-backed Library operations

- Move text search, type/status/difficulty filters, subject/chapter/topic, tags, exam, source, date ranges, collection membership, and supported performance criteria into SQL/DAO queries.
- Keep query construction parameterized; do not concatenate untrusted user text into SQL.
- Add indexes only for measured hot query paths; capture query plans and verify that filtering does not degrade into a full-table scan for common filters.
- Debounce text entry, cancel obsolete queries, and reset paging correctly when criteria change.
- Preserve saved filter preset semantics and live counts. Counts must be computed by the database for the active criteria rather than by first loading every question.
- Preserve clear selection semantics: “select visible page/results” and “select all matching records” must be distinct. Bulk actions over all matches must execute transactionally without materializing the full result set in Compose memory.

#### Incremental Study queue

- Keep the learner-facing one-card-at-a-time Anki-style interaction.
- Load the active question and the next small amount of work on demand rather than loading every candidate question and its rich content up front.
- Use a stable session queue contract. Because rating a card changes due/sort fields, a naive offset-paged query can skip or repeat cards. Choose and test either a session-start queue snapshot of IDs/order or a stable keyset/cursor strategy with equivalent guarantees.
- Preserve Due/New/Practice/Exam mode semantics, rating actions, review-log order, and existing FSRS transitions.
- Loading or refreshing the Study queue must not double-record reviews or lose the active card after process recreation.

#### Rich content and memory

- Library rows show lightweight summaries. Do not instantiate LaTeX renderers, image decoders, graph renderers, or full content-block trees for every row.
- Render heavy math/media only for visible or opened content; use bounded caches and dispose resources when no longer needed.
- Fetch rich blocks/media for the active question when needed, not for the whole library.
- Rework backup export/import for large datasets so consistency is retained without avoidable whole-database in-memory duplication. Keep the current all-record-group consistency guarantee; use a tested chunk/stream strategy where practical.

#### V3.0 acceptance gates

- No Library or Study screen path requires collecting the entire `questions` table merely to display a page or start a bounded session.
- Search, filters, sort, saved presets, collection filters, and bulk actions work across page boundaries and after database edits.
- Tests prove no duplicate or missing rows when a row is edited/deleted while paging, when filters change, and when pages are invalidated.
- Tests prove a rated Study card is not repeated or skipped and that the session survives process recreation according to its documented policy.
- Run a 10,000-question functional dataset and a 50,000-question stress dataset with mixed question types, tags, collection links, and some math/media content.
- Record first-page query latency, scrolling/frame behavior, memory use, and query plans on a documented reference device; compare against a V2 baseline. Targets are set from measurements rather than guessed device-independent claims.
- Verify offline behavior, backup/restore, and all supported Room migrations on populated databases.

### Version 3.1 — Deterministic numerical question engine

**Goal:** replace exact-text-only numerical checking with a reusable, reproducible numerical-template system.

- Introduce versioned numerical templates with prompt/explanation templates, typed variables, allowed ranges, constraints, units, formula definitions, answer format, and grading policy.
- Use a safe deterministic expression evaluator; never execute arbitrary code or `eval` imported/user text.
- Generate reproducible variants from a stored seed/variant ID. Save enough template/version metadata to reproduce the exact question and answer later.
- Validate variable bounds and cross-variable constraints before displaying a variant; reject impossible or invalid combinations.
- Support unit-aware answers and conversions, absolute and relative tolerances, accepted equivalent forms, fractions/decimals/scientific notation, rounding rules, and significant figures.
- Provide deterministic explanation substitution using the same generated variables and intermediate values used to calculate the answer.
- Add automatic MCQ distractor rules for supported numerical templates, with checks that distractors are distinct, valid, and do not accidentally equal the correct answer under the configured tolerance.
- Add template preview, test-variant generation, validation diagnostics, and draft/verified status handling in the editor.
- Include a safe fallback path for old ordinary Numerical questions so they continue to work during migration.

#### V3.1 acceptance gates

- Same seed + same template version always produces the same valid variant and answer.
- Invalid ranges, impossible constraints, division by zero, overflow, unsupported units, and malformed formulas fail with user-visible validation rather than crashing.
- Unit conversion, tolerance, significant-figure, rounding, and accepted-equivalent-form tests cover boundary values.
- MCQ distractors are deterministic for a seed and never collide with the correct answer within grading tolerance.
- Existing V2 numerical cards and backups continue to load and grade according to their documented legacy behavior.

### Version 3.2 — Stepwise problem solving and advanced question formats

**Goal:** make StudyForge useful for solving multi-step science and mathematics problems, not only recalling a final answer.

- Complete structured derivation authoring and Study rendering: ordered steps, optional intermediate expressions, learner reveal/attempt controls, and final solution reveal.
- Add richer multipart/partial-credit grading with explicit per-part answer rules, accepted alternatives, tolerances where appropriate, and manual marking only where automation cannot be reliable.
- Add selected advanced formats from the original blueprint in a deliberate order: multi-select; matching and ordering; image occlusion/diagram labeling. Each format must have an explicit persisted model, editor, preview, Study interaction, exam scoring, import/export, and accessibility behavior before it is considered complete.
- **Batch 8 implemented:** Matching and Ordering use the existing question answer/options fields with canonical JSON mapping/sequence payloads, structured authoring, Study/Exam interactions, exact grading, CSV interchange validation, backup pre-restore validation, and attempt-history snapshots. Static source-contract verifier: 27/27; Android/JUnit/device verification remains deferred.
- Make format-specific analytics reflect the actual grading model; avoid treating an unscored or manually pending response as incorrect.
- Keep content blocks extensible and versioned. Validate block payloads before save/import and render unsupported future block kinds safely.
- Improve accessible equation/diagram descriptions and keyboard/screen-reader interaction for new question formats.

#### V3.2 acceptance gates

- Derivation steps preserve order and content through edit, version restore, export/import, offline rendering, and Study.
- Each advanced format passes editor → persistence → Study → exam → grading → analytics → backup/restore round-trip tests.
- Partial credit and manual grading are transparent to the learner and reflected correctly in scores and analytics.
- Malformed/imported rich content fails safely and does not crash Library, Study, collection assignment, or backup restore.

## 4. Architecture sequence

```text
Room entities and DAO queries
          |
          v
QuestionRepository
          |
          v
Screen ViewModels (query/filter/session state)
          |
          +------------------------+
          |                        |
          v                        v
Library Pager / Flow        Study queue source
          |                        |
          v                        v
Compose LazyPagingItems     One active Study card
          |                        |
          +-----------+------------+
                      v
             On-demand rich content
            (LaTeX / images / graphs)
```

Paging 3 is intended for the Library and other genuinely long lists. Study should use a session-aware queue abstraction; blindly applying ordinary list offsets to a query whose sort keys change after each rating is not acceptable.

## 5. Cross-version testing strategy

- **Pure logic tests:** filter query mapping, sort keys, numerical parsing/evaluation, units, tolerance, random-seed reproducibility, derivation ordering, format validation.
- **Room tests:** query correctness, paging invalidation, indexes/query plans, bulk selection across pages, populated historical migrations, collection joins, deletion/cascade behavior.
- **Compose/instrumentation tests:** load/error/empty/retry states, rapid filter changes, scrolling, navigation, math/media deferred rendering, accessibility labels, no crash with every question type.
- **Data safety tests:** backup/export/import of all record groups, media, review history, collection membership, presets, attempts, versions, and legacy backups.
- **Performance tests:** 10k and 50k datasets, query latency, memory, scroll smoothness, and repeated search/filter cycles on a documented device.
- **CI gates:** full Gradle build, unit tests, lint, emulator instrumentation, migration suite, backup round-trip, and artifact/version consistency.
- **Device acceptance:** install as an update over the previous signed build; verify offline behavior and that no existing user data or signing identity is lost.

## 6. Explicitly out of scope for Version 3

- AI provider integrations, in-app AI generation, API publishing, and the web dashboard remain Version 4 scope.
- Accounts, cloud synchronization, multi-device conflict resolution, and sharing remain Version 5 scope.
- Do not add mandatory accounts, network dependence, analytics telemetry, or remote services to the local-first core.
- Do not combine a broad FSRS algorithm rewrite with the Paging migration.

## 7. V2 → V3 transition gate

V3.0 source implementation has started by user instruction. Before merging or releasing V3.0, close the remaining V2 release checks (or obtain explicit approval to defer them):

- Confirm the compact bottom-navigation label fix on the installed APK; the source package exists, but the user has not yet confirmed that exact build on-device.
- Complete the reported Progress-tab/other-screen visual polish with screenshots and verify Light and Dark themes.
- Run the current GitHub Actions workflow against the exact final V2 source and resolve all failures.
- Complete populated Room migration runtime tests and real backup/restore acceptance (including media/history/collections), or explicitly record any deferred gate with user approval.
- Verify update installation and signing-certificate continuity using the existing release identity; do not access or change credentials casually.

Once these checks are green or explicitly accepted as deferred, freeze V2 and designate the tested V2 source baseline for V3.0. The current V3 work is an isolated source workstream; do not ship it or merge it into a release build until the transition gate is resolved. Record any V2 hotfixes separately.

## 8. Release discipline

- Keep the current app at 2.1.24/versionCode 28 until a real new APK release is built.
- Proposed milestone tags are `3.0.0`, `3.1.0`, and `3.2.0`; exact Android versionCode values are assigned only when each APK release is actually created.
- Each release ZIP includes source, updated roadmap, implementation status, build status, checksums, tests, and a new handoff summary.
- No milestone is complete until its acceptance gates and data-safety checks pass.

### V3.0 batch 4 — production Study queue migration (source implemented; Android/runtime validation pending)

- Replaced the production `StudyScreen` full-question-list input with a repository callback that selects a bounded queue ID snapshot in Room and hydrates only those IDs in snapshot order.
- Added a distinct-topic Room flow. Due New and Review cards are queried independently to preserve their separate daily quotas and Oldest/Weakest/Random review ordering.
- Applied saved-session criteria in SQLite; retained Ordered, Weakest, Random and Topic modes; added SQL-side Exam eligibility for MCQ, True/False, Numerical and multipart questions with the configured randomize behavior.
- Saved active queue IDs and a criteria fingerprint through Compose saved state to rehydrate the same session queue when Android restores the screen. Added loading/error/retry states and tests for due partitions and Exam eligibility.
- Source gates and standalone SQLite execution pass. Android Gradle/KSP/Compose, Room instrumentation, process restoration, emulator/device, CI and 10k/50k performance testing remain pending.

**Remaining V3.0 work:** remove full-list consumers from Home/Progress and other destinations where appropriate; database-back review-log aggregates; lazy-load rich content/parts; measure 10k/50k query, memory and frame performance; run full Android acceptance. Review logs and rich content remain full-list inputs. This batch does not declare V3.0 complete.

## V3.2 Batch 42.37 — backup source-contract verifier matcher repair (2026-12-13)

- Follow-up to the supplied CI failure: `verify_backup_cross_record_consistency.py` searched only for the obsolete private import declaration. Updated it to accept the current internal declaration; audited and fixed the same stale assumption in `verify_backup_optional_row_recovery.py`, which remained unfixed in the previous delivered source.
- Existing CI command inventory remains unchanged at 201 unique Python commands. Static guards are rerun; a complete Android workflow pass is not claimed until the next Actions run.



## V3.2 Batch 42.82 — V3.9 report collector follow-up
- Source-level collector fix: runtime-resolved absolute app sandbox path, metadata inspection, BOM-tolerant UTF-8 decoding and bounded malformed-payload diagnostics.
- No runtime acceptance claim. Fresh exact-source CI must recover and validate 10k/50k Android Room JSON before V3.9 closure.


## V3.2 Batch 42.83 — V3.9 instrumentation report storage (2026-12-29)

- Run `52544040201` completed 117/117 Android 15 connected tests, then failed because `run-as` could not resolve target package `com.studyforge.app`. The merged test manifest records instrumentation package `com.studyforge.app.test`.
- Moved the benchmark JSON into the instrumentation package sandbox, explicitly configured its application ID, and changed the collector to read that package. Added installed-package diagnostics.
- No Android runtime result is claimed for this source correction. V3.9 remains open pending exact-source CI report validation and APK/release/signing evidence.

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
