## Current handoff — V3.10 Batch 43.10 (2026-12-31)

- GitHub Actions run `52956894754`: user-reported **success**, with build duration **5m27s**. The run confirms the corrected Batch 43.10 source passed the reported CI build. Individual test counts, APK artifact details, signing evidence and physical-device results are not inferred from the short result message.
- CI source verification is independent of ZIP/archive filename. The archive-independence guard scans only Python verifier commands actually invoked by `.github/workflows/android-apk.yml`; its actionable diagnostics and synthetic positive/negative probes remain.
- Local static checks: architecture 13/13; current-handoff consistency 179/179; retry handoff regressions 4/4; retry diagnostics 8/8; Batch 43.07 optimization 10/10; CI inventory 4/4 (207 unique commands); changed Python compilation passed.
- Raw historical build logs and archived CI bundles have been removed from this clean delivery. Concise Markdown reviews and benchmark JSON remain. The latest CI result is summarized in `evidence/V3_10_CI_run_52956894754_review.md`.
- No app version, Room schema, backup schema, FSRS/scheduling, package/signing identity or protected original plan changes.

## V3.10 Batch 43.09 — self-excluding archive-identity guard (2026-12-31)

- Latest supplied GitHub Actions log checked out commit `7acaa7b986d24b1cb4af1fbb3f254b82b4a5b471`. All earlier static checks passed, including the 179/179 current-handoff checks, retry diagnostics, migration/backup source guards and the 207-command inventory.
- The run then failed only at `verify_ci_verification_architecture.py`: 11/12 checks passed. The failing check was the new archive-independence rule, before Gradle, Android tests or APK assembly.
- Confirmed root cause: the archive-independence guard scanned every `verify_*.py` file including its own source. Its own marker definitions necessarily contained the forbidden strings, so the guard detected itself and failed even though the other source verifiers no longer depended on delivery ZIP names.
- Permanent correction: exclude only the architecture guard's own file from the production-source scan; continue scanning every other verifier. Added an in-script synthetic regression probe proving the guard still detects both a stale ZIP-identity assertion and a hardcoded delivery filename, while accepting unrelated app/schema checks.
- No source verifier, app behavior, runtime test, app version, Room schema, backup schema, signing path or workflow runtime gate was removed or weakened. The check count increases by one because the self-exclusion/regression behavior is now explicitly guarded.
- Local validation on this cumulative source: CI architecture guard **13/13**; current-handoff consistency **179/179**; retry handoff regression **4/4**; retry diagnostics **8/8**; CI command inventory **4/4** with 207 unique commands; V2 source-integrity guard passed; Batch 43.07 optimization guard **10/10**; changed Python files compile. These are local static checks, not a full execution of all 207 workflow commands. The supplied Actions run stopped before Gradle, so Android connected tests, APK assembly and signing for Batch 43.09 remain unverified until GitHub Actions runs this exact source.

## V3.10 Batch 43.08 — permanent archive-independent CI source guards (2026-12-31)

- Root cause: `verify_batch_43_05_handoff_regressions.py` hardcoded the Batch 43.05 ZIP filename and required it to appear in the current handoff. `verify_current_handoff_consistency.py` also duplicated the current ZIP filename as a constant.
- Permanent correction: removed ZIP/archive filename assertions from source verifiers. The current-handoff verifier derives its batch marker from the handoff heading instead of duplicating a batch constant, then checks project documentation. Actual app version, versionCode, Room schema, backup schema, package/signing and feature contracts remain protected by dedicated checks.
- CI architecture guard now scans source verifiers to reject future archive-name coupling. ZIP structure/checksums remain a packaging concern, not a CI source acceptance condition.
- The broad 207-command CI inventory exposed one additional stale assertion in `verify_v2_source_integrity.py` that still required the removed forced DEX rebuild. Replaced it with checks for the retained Android connected-test gate and continued absence of the redundant diagnostic.
- Fixed the malformed retry-verifier workflow step: both Batch 43.05 scripts now execute as separate commands in a YAML block, rather than passing the second script path as an argument to the first.
- Preserved all retry behavior assertions and runtime tests. No Android tests were removed or weakened.
- Local validation only until GitHub Actions runs this exact source.

## V3.10 Batch 43.07 — CI build-time optimization (2026-12-31)
- Starting source: cumulative Batch 43.05 ZIP. Latest supplied successful Actions log archive `logs_142838680132.zip`, SHA-256 `5bdfbddbc08481dcf43b7b3972de102e7f2a693353d59307cdb031a43e7ea85b`, preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`; extracted `0_build.txt` SHA-256 `a619be25f6035ccb3e2a51489084c439c385eeeb1e920f0aae7666a5681f2fa8`.
- The supplied run checked out commit `081eef2d8ae37b161f172a2939e40bce2711315f`. It completed 117/117 Android 15 connected tests, lint, JVM unit tests, debug APK assembly and signed release APK assembly. Room benchmark evidence contained both 10,000 and 50,000 datasets.
- Measured expensive diagnostic: the pre-emulator `:app:clean --no-build-cache` plus forced `:app:assembleDebug :app:assembleDebugAndroidTest --no-build-cache --rerun-tasks --info` took about 1m42s Gradle build time (roughly 2m15s wall time including daemon/startup and surrounding checks). It was originally added to investigate Kotlin `Intrinsics` packaging. The successful connected suite itself now exercises the instrumentation runtime; the diagnostic's own output also confirmed `Intrinsics` in the instrumentation APK.
- Removed only that redundant forced clean/rebuild DEX diagnostic from the default CI path. Kept the Android 15 connected suite (all 117 tests), lint, JVM tests, debug APK build/upload, conditional signed release APK build/upload, Room 10k/50k evidence collection, and Gradle enhanced caching.
- Added `verify_batch_43_07_ci_optimization.py` with 10 checks guarding the optimization and retained gates. Updated current-handoff verifier to reject reintroduction of the forced clean/rebuild and require the connected runtime gate.
- No Android runtime tests were deleted or weakened. No Gradle version upgrade, parallel emulator execution, or signing-path change was made.
- Expected saving is approximately 1–2 minutes, subject to runner variance. This is a source/workflow change only: the optimized workflow has not yet run in CI. Do not claim a measured post-change speedup or fresh APK build until the exact Batch 43.07 source completes GitHub Actions.
- V3.9 remains open for exact-source acceptance of this new workflow. User-reported full format testing is recorded separately and does not replace CI evidence.

## Previous handoff — V3.10 Batch 43.05 (2026-12-30)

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


## Previous handoff — V3.2 Batch 43.03 (2026-12-30)

## Current focus — V3.2 Batch 43.03

- Base: Batch 43.02 cumulative ZIP. New CI log archive SHA-256: `e2bc3d3d38736d7dc23add9839357fa9d526c25695468a9ea9bbeacd220a533a`; run `52779969655`; checkout commit `a2b55d779cbc95054238992e2c05022acec92ac6`. Exact ZIP-to-commit mapping is not independently proven.
- Batch 43.02 CI: lint and JVM unit tests passed. Android 15 connected suite ran 117 tests; 116 passed and one timed out in `StudyQuestionFormatRenderingTest.failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry`.
- The failure was a 10-second Compose timeout waiting for the optional-content retry affordance. The test's first loader failure was not explicitly synchronized with the test. The log does not prove a separate production UI defect.
- The Room benchmark collector recovered and validated both dataset sizes `[10000, 50000]`, although the connected-test Gradle task failed because of the UI test.
- Batch 43.03 makes the retry test deterministic using `CompletableDeferred`: it waits for the first loader attempt to start, releases the controlled failure, and waits for the retry test tag before retrying. Production StudyScreen code is unchanged.
- Debug and instrumentation APK assembly passed. Release APK/signing acceptance is not established by this run.
- The Numerical CSV/Anki protection and 14-question `.sfq.json` test pack are unchanged.
- No Batch 43.03 Android runtime pass is claimed until CI runs this exact ZIP. V3.10 physical-device acceptance remains pending.


## Current focus — V3.2 Batch 43.02

- Base: Batch 43.01 cumulative ZIP; the previous CI log is run `52774880669`, checkout `fb2e212df5c6428989b1de882121560c93930bf6`. Exact ZIP-to-checkout identity is not independently proven.
- CI result: `:app:lintDebug` passed. `:app:testDebugUnitTest` compiled and ran 381 tests, with one failure in `csvPreviewRejectsNumericalBecauseItCannotCarryTemplateBlocks` at line 251.
- Root cause confirmed in the test source: the CSV fixture used a literal `\\n`, so the parser received no data row. This is a test-fixture defect; the production Numerical rejection branch was not reached by that test.
- Batch 43.02 changes the fixture to an actual newline escape and records the regression-prevention rule. No claim of JVM/Android success until CI reruns this exact ZIP.
- Numerical CSV/Anki export omission and CSV preview rejection remain the intended production behaviour. The 14-question `.sfq.json` test pack from Batch 43.01 is unchanged.
- Protected invariants remain unchanged; physical-device acceptance remains V3.10.


## Current focus — V3.2 Batch 43.01

- Starting source: exact Batch 42.86 ZIP (`StudyForge.used.zip`), SHA-256 `32261f2ef1bba00395f44f476d8ec848fc6ea60690205a0da493d5d98e62ddca`.
- Batch 43.01 fixes lossy Numerical CSV/Anki interchange: CSV preview rejects Numerical rows because the flat schema cannot carry `numerical_template` content blocks; CSV and Anki exports omit Numerical questions rather than silently flattening them.
- Added JVM regression tests for the rejection and both export omissions. Added the prevention rule to `COMMON_BUGS.md`.
- Delivered a `.sfq.json` Question Pack test fixture with 14 questions total: 5 Numerical and one each of Flashcard, MCQ, True/False, Multi-select, Matching, Ordering, Cloze, Derivation and Multipart. Image Occlusion is excluded by the existing Question Pack v1 contract.
- Protected invariants retained: app version 2.1.24 / versionCode 28; Room schema 17; backup schema 15; package/signing identity; FSRS/scheduling; offline-first; original `StudyForge_Plan.txt` unchanged.
- Verification boundary: source edits and regression tests are included, but no Kotlin compile, JVM execution, Android connected tests, APK build, signing check or physical-device acceptance is claimed. Run GitHub Actions on this exact ZIP before installing a build.
- V3.9 remains functionally successful based on the prior 117/117 Android 15 connected tests and both Room benchmark workloads; the formal evidence qualifications recorded in the prior batch remain until exact ZIP/commit identity, fresh JVM execution and signing continuity are verified.
- Physical-device acceptance remains V3.10.


**Current source ZIP:** `StudyForge-V3.10-Batch-43.05-Optional-Content-Retry-Diagnostics.zip`.

### Batch 42.86 — remove the failing instrumentation filesDir precondition
- Latest supplied Actions log SHA-256: `6ae90297d0af1535282583dde1734185827daabb4a238c2b59921d756370fa08`.
- Actions checkout commit: `62c898d4d84caea21dfcf227861aab40c18d44bb`. Exact ZIP-to-commit mapping is not established; collector diagnostic wording in the log differs from the Batch 42.85 collector source.
- Early source guards passed: report inspector 8/8, V3.5 integration guard 12/12, V3.9 guard 35/35, CI inventory 4/4 (205 commands).
- Android 15 started 117 connected tests. Fifteen `StudyDatabaseRuntimeTest` cases failed in the shared `@Before` setup because `InstrumentationRegistry.getInstrumentation().context.filesDir` could not be created. The benchmark body did not execute, so no JSON marker or Android Room 10k/50k report was produced. The post-task instrumentation package was also unavailable.
- Root cause: Batch 42.85 made the instrumentation APK's `filesDir` a hard setup precondition. Batch 42.86 removes that dependency, writes the optional report through the target-app Context while the test runs, retains marker-first capture, and tries both target/instrumentation package sandboxes for fallback diagnostics.
- Exact log preserved at `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 above). Review: `evidence/V3_9_instrumentation_setup_batch_42_86_review.md`.
- Local static checks only; no Batch 42.86 Android runtime result is claimed. V3.9 remains OPEN; V3.10 remains physical-device acceptance.

Next: run this exact Batch 42.86 ZIP through GitHub Actions. Confirm the 117-test connected suite is clean, the marker is captured and validates both 10k/50k datasets, inspect matching connected-test XML, then inspect JVM/lint/APK/release/signing evidence. Do not close V3.9 from source guards alone.

---

## Historical handoff — V3.2 Batch 42.85 (2026-12-29)



**Current source ZIP:** `StudyForge-V3.2-Batch-42.85-V39-Report-Capture-Fix.zip`.

### Batch 42.85 — make V3.9 benchmark evidence survive instrumentation cleanup

- Supplied Actions run `52595533531`, checkout commit `822b9c753eff40f76472c6683685b7d93f2e5369`.
- Batch 42.84 source guards passed, and the workflow reached Android 15 connected instrumentation.
- `lintDebug` passed; `testDebugUnitTest` passed from cache.
- Connected tests: 117 started, one failed. The V3.9 Room benchmark test reported `FileNotFoundException` for `v39-android-room-performance.json`; post-task `run-as com.studyforge.app.test` then reported unknown package.
- Batch 42.85 creates the instrumentation `filesDir` before writing and captures the compact benchmark JSON marker from Gradle output before the instrumentation APK is removed. The app-private file collector remains a fallback/diagnostic path.
- Exact log preserved at `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 `d4ff3bbbba94fd936c1c29bbf7b61d67e04a4a22df6285237e4ba2720139852b`). Review: `evidence/V3_9_report_capture_batch_42_85_review.md`.
- Local source/static checks only; Batch 42.85 has not yet been run in GitHub Actions. V3.9 remains OPEN; V3.10 remains physical-device acceptance.

Next: run this exact Batch 42.85 ZIP through GitHub Actions. Verify the connected suite passes, the compact marker is captured and validates both 10k/50k datasets, the exact connected-test XML is clean, and JVM/lint/APK/release/signing evidence is inspected. Do not close V3.9 based on source guards alone.

---

## Historical handoff — V3.2 Batch 42.84 (2026-12-29)

**Current source ZIP:** `StudyForge-V3.2-Batch-42.84-Handoff-ZIP-Guard-Fix.zip`.

### Batch 42.84 — correct current ZIP identity assertion in CI
- Latest supplied Actions log: run `52593057104`, checkout commit `21f86b66f2939c57fb34bdd1853322350558eddd`.
- CI source/static guards reached the handoff-consistency verifier and reported **178/179 checks passed**. The sole failure was `handoff names current cumulative ZIP`.
- Confirmed cause: the verifier expected the literal batch label after the `Current source ZIP` field, but the handoff correctly records the concrete ZIP filename in backticks.
- Correction: compare the exact current cumulative ZIP filename, including Markdown code formatting, and advance the current batch constant to Batch 42.84.
- The V3.9 evidence artifact for this run was only 1,175 bytes. The workflow stopped at the source verifier before Android Gradle stages; no connected-test execution, Room JSON, JVM/lint outputs, APKs or signing evidence are claimed.
- Full supplied log is preserved at `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 `d16831068050c0a51221a3d55ba5e6a8318d844a430c787ab2569acdc8474ff1`). Review: `evidence/V3_9_handoff_zip_guard_batch_42_84_review.md`.
- **V3.9 remains OPEN** pending a clean exact-source CI run with inspected Android Room 10k/50k JSON, connected-test XML, JVM/lint outputs, debug/release APKs and signing evidence. V3.10 remains physical-device acceptance.

### Protected invariants
- App version 2.1.24 / versionCode 28; Room schema 17; JSON backup schema 15.
- Package/signing identity, FSRS/scheduling behavior and offline-first behavior unchanged.
- `StudyForge_Plan.txt` remains byte-for-byte unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`).
- Read `COMMON_BUGS.md` before every batch. Do not claim Android/Gradle/connected tests passed without exact-run evidence.

### Next action
Run the exact Batch 42.84 source through GitHub Actions. Confirm the source verifier passes, then verify that the workflow reaches `:app:connectedDebugAndroidTest`, collects a non-empty Room report containing both 10k and 50k datasets, and uploads matching connected-test XML. Review JVM/lint outputs, debug/release APKs and signing evidence. Keep V3.9 open until all mandatory evidence is accepted.

## Current handoff — V3.2 Batch 42.83 (2026-12-29)

**Current source ZIP:** `StudyForge-V3.2-Batch-42.83-V39-Instrumentation-Report-Sandbox-Fix.zip`.

### Batch 42.83 — move Android Room evidence into instrumentation APK storage
- Latest supplied Actions log: run `52544040201`, checkout commit `704c8eed464668d69625841c1799bdafec2508d2`.
- Android 15 connected instrumentation completed **117/117 tests, zero skipped and zero failed**; Gradle reported `BUILD SUCCESSFUL` for `:app:connectedDebugAndroidTest`.
- The Batch 42.82 collector then failed before reading JSON: `run-as: unknown package: com.studyforge.app`. The merged test manifest confirms the instrumentation package is `com.studyforge.app.test` and its target is `com.studyforge.app`; the Gradle configuration had not explicitly fixed the test package ID.
- **Evidence-supported diagnosis:** the collector attempted to access the target application sandbox after the connected-test task, but that target package was not available to `run-as` at collection time. The log does not prove exactly which Gradle/runner cleanup action made it unavailable.
- **Correction:** explicitly set `testApplicationId = "com.studyforge.app.test"`; write the benchmark report using `InstrumentationRegistry.getInstrumentation().context` into the instrumentation APK's private files directory; collect it using `run-as com.studyforge.app.test`. If the test package is unavailable, the collector now prints the installed third-party package list to make the next failure diagnosable.
- Production app package remains `com.studyforge.app`; no production runtime behavior, Room/backup schema, app version, signing identity, FSRS/scheduling or original plan changed.
- Local source/static checks do not prove that the test APK remains installed after the suite or that the report is successfully collected. A fresh exact-source Actions rerun is required. **V3.9 remains OPEN**; V3.10 remains physical-device acceptance.
- Historical V3.5 baseline from Batch 42.76 remains preserved in `VERSION_3_DELIVERY_PLAN.md` and `evidence/V3_5_ANDROID_INTEGRATION_EVIDENCE.md`; its exact ZIP-to-commit identity and trusted signing-certificate continuity remain caveats.
- Batch 42.82 remains historical: its path/BOM diagnostics did not address the missing target package. The latest connected-test artifact for run `52544040201` is artifact `18155042116` (368,557 bytes; SHA-256 `c814e1a00f531aae8b20779f8fb78070bde23d33e32d3418fa0bea19a657920d`). Full log and review are preserved in `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 `637a870ec53d6cc0b99986b7bc4e71f6168b0548b71383b5f293c9fe200bcb2f`) and `evidence/V3_9_run_52544040201_review.md`.
- Historical blockers remain documented: run `52516832348` exposed the multiline-shell collector issue; run `52526328845` stopped before Gradle on the stale V2 verifier. The CI inventory contains 205 unique Python commands; this is an inventory result, not a claim that all were locally executed. Batch 42.78 introduced the one-command V3.9 collector; Batch 42.79 repaired the workflow-to-collector source-integrity verifier.

### Protected invariants
- App version 2.1.24 / versionCode 28; Room schema 17; JSON backup schema 15.
- Package/signing identity, FSRS/scheduling behavior and offline-first behavior unchanged.
- `StudyForge_Plan.txt` remains byte-for-byte unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`).
- Read `COMMON_BUGS.md` before every batch. Do not claim Android/Gradle/connected tests passed without exact-run evidence.

### Next action
Run the exact Batch 42.83 source through GitHub Actions. Confirm the collector reads the exact non-empty report file, inspect both Android Room dataset entries and connected-test XML, then review JVM/lint outputs, debug/release APKs and signing evidence. Keep V3.9 open until all mandatory evidence is accepted.

## V3.2 Batch 42.68 — use pointer input for the Study options trigger interaction (2026-12-23)

- Inspected the exact Batch 42.67 GitHub Actions run, workflow run `51166852321`, checkout commit `706c1395e8932f8c9e4548368e05b18a845bc502`. The Python verifier gates passed, and both app and instrumentation APKs compiled/packaged. Android 15 ran all **114 connected tests; 113 passed and 1 failed**.
- The sole failure remained `StudyQuestionFormatRenderingTest.imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, timing out at the trigger Expanded-state checkpoint. The all-roots snapshot still reported `StateDescription=Collapsed`; popup and Practice-item waits were not reached. This shows the Batch 42.67 unmerged-selector experiment was insufficient, but does not establish a production callback defect.
- Batch 42.68 keeps the unmerged tagged trigger and click-action assertion, but changes the interaction from `performClick()` semantics dispatch to `performTouchInput { click() }`, exercising a real pointer tap at the node's bounds. All Expanded-state, popup, Practice-item, answer-submission and grading assertions remain.
- This is a focused test-interaction diagnostic, **not a confirmed root-cause fix**. No production UI behavior, Room query, queue ordering, grading, FSRS/scheduling, app version, Room/backup schema, package/signing identity or original plan changed.
- No full 201-verifier sweep or Android runtime pass is claimed for Batch 42.68. Run GitHub Actions on the exact Batch 42.68 ZIP. Physical-device acceptance remains deferred to V3.10.

## V3.2 Batch 42.67 — target the Study options IconButton in the unmerged semantics tree (2026-12-23)

- The exact Batch 42.67 CI run (workflow `51166852321`, checkout commit `706c1395e8932f8c9e4548368e05b18a845bc502`) passed source-verifier gates and packaged both APKs. Android 15 ran **114 connected tests; 113 passed and 1 failed**.
- The sole failure was the Image Occlusion Practice test timing out at the trigger Expanded-state checkpoint; the snapshot still showed `Collapsed`. Selecting the trigger in the unmerged semantics tree did not resolve the failure.
- Batch 42.67 was a test-selector experiment only. The cause remains unknown; no production behavior or protected invariant changed.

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

### Exact current source
- `StudyForge-V3.2-Batch-42.64-Study-Options-Verifier-Fix.zip`
- Based cumulatively on Batch 42.63. Read this section and `COMMON_BUGS.md` before continuing.

### What changed
- Fixed the existing `verify_study_format_rendering.py` check for Study options trigger/popup tags. The verifier previously required the popup query to end immediately after the tag string, but the valid Compose call passes `useUnmergedTree = true` as a named argument. It now checks the call prefix without rejecting valid arguments.
- Added a separate source-contract check that requires the popup container, Practice item lookup and Practice item click to use the unmerged semantics tree.
- No production UI, Room query, repository, queue ordering, grading, FSRS, scheduling or persistence behavior changed.

### Verification
- `tools/verify_study_format_rendering.py`: **54/54 passed** locally.
- Original plan checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Android Gradle, Kotlin compilation, JVM tests, Room/Compose instrumentation, lint, APK assembly and physical-device acceptance were not run here. The supplied Batch 42.63 CI log stopped at this verifier (52/53); this fix only addresses that static verifier mismatch. Queue ordering and popup runtime outcomes remain unverified until CI runs the exact Batch 42.64 ZIP.

### Next actions
1. Run the full GitHub Actions workflow on Batch 42.64.
2. Inspect connected-test XML/HTML reports, not only the workflow summary.
3. If either previously failing runtime test remains, follow its precise failure stage; do not change production code without runtime evidence.

---

## V3.2 Batch 42.63 — isolate Room persistence and Compose popup semantics (2026-12-23)

### Exact current source
- `StudyForge-V3.2-Batch-42.63-Room-Persistence-and-Popup-Semantics.zip`
- Based cumulatively on Batch 42.62. Read this section and `COMMON_BUGS.md` before continuing.

### What changed
- `StudyDatabaseRuntimeTest.studyQueueSnapshotAppliesPresetFiltersAndModeOrderingInDatabase` now reads `sq-weak` and `sq-strong` back from Room before invoking the repository, asserting their persisted `createdAt` values are both `100L` and their subjects are both `Math`. This distinguishes fixture persistence from later SQL/repository ordering.
- `StudyQuestionFormatRenderingTest.imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` now queries the tagged popup container and Practice item using `useUnmergedTree = true`, and clicks the Practice item in that tree. This checks whether merged semantics hid the popup nodes.
- No production query, repository, popup behavior, grading, FSRS, scheduling or persistence implementation was changed.

### Open failures and next actions
1. **Ordered queue:** Batch 42.62 still returned `[sq-weak, sq-strong, sq-other]` although both fixture rows explicitly specify `createdAt = 100L`. The earlier unequal-default-timestamp diagnosis is disproved. Root cause is unknown. Run CI. If Room read-back assertions pass but the order still reverses, inspect Room-generated query/bindings and SQLite runtime ordering before changing SQL. If read-back fails, investigate persistence/entity mapping first.
2. **Image Occlusion popup:** Expanded-state checkpoint passes but popup content is absent. Batch 42.63 tests unmerged semantics. If it still fails, create a minimal isolated Compose Popup/DropdownMenu lifecycle test and inspect popup host/window behavior before changing production UI.
3. Do not weaken assertions, modify production SQL speculatively, or mark either bug fixed without a passing Android runtime test.

### Verification status
- Last Android runtime result: Batch 42.62, Android 15, 112/114 passed, 2 failed.
- Batch 42.63: source-level changes only; Android Gradle, emulator, instrumentation, lint and APK builds were not run in this environment. GitHub Actions must validate the exact ZIP.
- Expected target remains 114/114, but this is not yet achieved.

### Protected invariants
- Keep app version/versionCode, Room schema 17, backup schema 15, package/application ID, signing identity, blueprint checksum, offline-first behavior, FSRS formulas/state transitions, review history, and scheduling contracts unchanged.
- Physical-device acceptance remains deferred to V3.10 unless the user explicitly changes that plan.

---

## V3.2 Batch 42.62 — distinguish Study options state from Popup rendering; stabilize Ordered-mode fixture (2026-12-21)

- Inspected `logs_136842204728.zip` (`0_build.txt`, `build/system.txt`) for the Batch 42.61 GitHub Actions run. Kotlin/test compilation, lint and APK assembly succeeded. Android 15 executed all **114 connected tests; 112 passed and 2 failed**.
- Failure 1: `StudyQuestionFormatRenderingTest.imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` timed out at `study-options popup container`. The trigger tag was present and had a click action, but the all-roots semantics snapshot showed no popup container or Practice item. The report does not establish whether the trigger callback updated state or whether the Popup failed to present.
- Failure 2: `StudyDatabaseRuntimeTest.studyQueueSnapshotAppliesPresetFiltersAndModeOrderingInDatabase` expected `[sq-strong, sq-weak, sq-other]` but received `[sq-weak, sq-strong, sq-other]`. `Ordered` SQL sorts matching subject/chapter/topic rows by `createdAt ASC`, then `id ASC`; the fixture relied on auto-generated timestamps while expecting the ID tie-break. This is a nondeterministic test fixture, not evidence of a production ordering regression.
- Added a `StateDescription` to the actual Study options trigger that reports `Collapsed`/`Expanded` from `studyOverflowExpanded`. The Compose test now waits for the expanded state before waiting for the Popup container and Practice item. This distinguishes callback/state propagation from Popup presentation without changing the user-facing menu behavior.
- Made the two Math fixtures in the Ordered-mode Room test use the same explicit `createdAt = 100L`, so the documented ID tie-break deterministically yields `sq-strong` before `sq-weak`. Production SQL and queue ordering are unchanged.
- Extended the existing CI-wired format-rendering and study-queue verifier contracts. Added both lessons to `COMMON_BUGS.md`. Updated the handoff, build status, implementation status, development log, changelog, roadmap and README. No new CI command was introduced.
- Source-level verification and ZIP integrity are required for this batch. This environment does not run the Android Gradle/emulator toolchain; Batch 42.62 must be tested by GitHub Actions. Do not claim runtime success until the exact ZIP completes all 114 tests.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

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

## V3.2 Batch 42.59 — use actionable popup semantics and capture all Compose roots (2026-12-19)

- Inspected the supplied `StudyForge-android-connected-test-reports.zip` from the Batch 42.58 GitHub Actions run. Android 15 executed **114 connected tests: 113 passed, 1 failed**. The only failure was `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, which timed out at `Study mode popup heading`. The failure snapshot showed the `Open study options` trigger and the underlying question, but not the popup heading.
- The prior diagnostic helper captured only `onRoot()`, while Material `DropdownMenu` content is hosted in a separate popup semantics root. Therefore that snapshot could not prove whether the popup opened. The test also used a disabled presentation heading as its first popup checkpoint. The report establishes that this text checkpoint did not resolve; it does not prove a production popup defect.
- Removed the disabled `Study mode` heading text wait. The test now waits directly for the actionable stable `study-mode-option-Practice` tag after tapping `Open study options`. Timeout snapshots now enumerate all Compose semantics roots with `onAllNodes(isRoot(), useUnmergedTree = true)`, so a future failure can distinguish missing popup content from a selector mismatch. The Practice notice, answer-entry checks, enabled submit action, strict 1-of-2 result, per-region labels and retained-input assertions remain unchanged.
- Updated the existing CI-wired format-rendering verifier and added the confirmed selector/diagnostics lesson to `COMMON_BUGS.md`. No new CI command was added. No production Kotlin, queue, grading, FSRS/scheduling, database, backup, app-version or signing behavior changed.
- This environment cannot run the Android Gradle/emulator toolchain. Source-level checks are required locally where available, and a fresh GitHub Actions run on the exact Batch 42.59 ZIP is required. Android runtime success is **not claimed**.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.58 — add stage-specific Image Occlusion Compose timeout diagnostics (2026-12-19)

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
- Focused verification: format-rendering source verifier **48/48**; Image Occlusion feedback **21/21**; Image Occlusion source **31/31**. These are local static/source checks only. The supplied CI run did not execute Kotlin compilation, lint/JVM/Room/Compose tests, APK assembly, DEX inspection, or emulator tests. Run the exact Batch 42.54 ZIP through GitHub Actions to establish those results.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

**Previous source ZIP:** V3.2 Batch 42.71 (2026-12-29) — `StudyForge-V3.2-Batch-42.71-Image-Occlusion-Test-Fixture-Fix.zip`.

**Mandatory regression-prevention reference:** Read `COMMON_BUGS.md` before every new batch. Apply its prevention rules when changing production code, Compose tests, fixtures, source verifiers, CI workflows or documentation. When a new bug is confirmed, add a dated entry to `COMMON_BUGS.md` and update this handoff if it changes the next-step instructions or a protected constraint. Do not add raw CI logs or downloaded ZIPs to the repository.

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

## V3.2 Batch 42.51 — Image Occlusion submit-state diagnostics (2026-12-14)

- Inspected the supplied `logs_133236440065.zip`. It contains only the main build log and system log; the separately uploaded connected-test XML artifact is absent. The log proves the instrumentation APK DEX gate passed and all **114 connected tests executed: 113 passed, 1 failed**. The only failure is `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`. Its failure message's recursively collected `Text` values still include `Check labels` and contain no feedback count after the click.
- Re-inspected the exact Batch 42.50 source. The production button callback assigns `checked = true`, while the current failure evidence does not reveal why the rendered tree remains in its unchecked branch. Do not change grading/state behavior speculatively.
- Added stable semantic tags for the Image Occlusion submit action and feedback count. The Compose test now waits up to five seconds for the feedback count after tapping, asserts the submit action is gone, and expands its failure snapshot to collect `Text`, `EditableText`, `ContentDescription` and `StateDescription` recursively from the unmerged tree. The strict 1-of-2 count and per-region label assertions remain.
- Extended the existing CI-wired Image Occlusion feedback verifier and handoff consistency verifier; no new CI command was added. Focused static checks passed: feedback **16/16**, geometry **11/11**, Image Occlusion source **31/31**, format rendering **48/48**, response-grading parity **19/19**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, handoff consistency **153/153**, V2 source integrity, Python `compileall tools`, workflow YAML parsing and Bash syntax.
- Android Gradle/Kotlin compilation, lint/JUnit, APK assembly/DEX inspection and emulator execution are unavailable locally because Gradle, Android SDK and ADB are absent. These checks must run in GitHub Actions on this exact ZIP; no Android runtime pass is claimed.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan checksum remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.50 — repair Compose semantics diagnostic compilation (2026-12-14)

- Inspected the supplied Batch 42.49 GitHub Actions log. The run failed at `:app:compileDebugAndroidTestKotlin` before APK assembly/connected tests. Compiler diagnostics identify the new failure-message collector: `isDisplayed()` returns `Boolean`, but `onAllNodes` requires a `SemanticsMatcher`; the attempted `SemanticsConfiguration.getOrNull` call is also unavailable.
- Replaced the invalid collector with a recursive walk of `composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode()`. It safely reads each node's `SemanticsProperties.Text` and traverses child nodes, retaining the resulting text in the strict feedback assertion message. The `IMAGE_OCCLUSION_AFTER_SUBMIT` Logcat dump, editable-field retention checks, enabled-button check, expected 1-of-2 count and per-region assertions remain unchanged. No production grading/state logic changed.
- Updated the existing CI-wired Image Occlusion feedback verifier and current-handoff consistency verifier to require the recursive diagnostic.
- Focused checks passed: Image Occlusion source **31/31**, geometry **11/11**, feedback **14/14**, format rendering **48/48**, response-grading parity **19/19**, handoff consistency **153/153**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, and the V2 source-integrity verifier. Python `compileall tools`, Android workflow YAML parsing and Bash syntax checks for `update.sh` and the bootstrap script passed. These are source/static checks only.
- Toolchain recheck: OpenJDK 21.0.12.1 is present; Gradle, repository wrapper, Android SDK, `sdkmanager` and ADB are absent. Attempted `bash scripts/bootstrap_android_tools.sh`; Debian Trixie APT repositories repeatedly returned `Ign` and the attempt timed out before installation. Android/Kotlin compilation, lint/JUnit, APK/DEX inspection and emulator tests are not run for this batch.
- The next GitHub Actions run must compile the instrumentation test, pass the instrumentation APK DEX gate, and execute all 114 connected tests. If the Image Occlusion assertion still fails, inspect the recursively collected rendered text before considering any production change.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan checksum remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.49 — include rendered semantics in connected-test failure output (2026-12-13)

- Inspected the complete Batch 42.48 GitHub Actions log ZIP. The instrumentation APK DEX gate passed and the emulator executed all 114 tests; 113 passed and the sole failure remained `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` at the strict `1 of 2 diagram labels correct` assertion. The log does not include the separate uploaded connected-test report or the `IMAGE_OCCLUSION_AFTER_SUBMIT` Logcat dump, so the actual rendered feedback is still unknown.
- Kept the field-retention assertions, enabled-button check, post-submit Logcat dump and strict expected count/per-region assertions. Added a displayed, unmerged Compose text-semantics snapshot to the failing assertion message so the next ordinary Actions log contains the rendered text even if the separate report artifact is unavailable. This is diagnostic-only; no production grading/state logic was changed.
- Extended the existing CI-wired Image Occlusion feedback verifier and current-handoff consistency verifier to guard the failure-message diagnostic and preserve strict acceptance assertions.
- Local source/static checks only; Kotlin/Gradle compilation, Android lint/JUnit, APK assembly, DEX inspection and emulator execution are not available in this environment. GitHub Actions must confirm compilation and all 114 connected tests. If the count still fails, the failure message should reveal whether the app displayed a different count, the all-correct message, or no feedback text.
- Protected App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior and original plan checksum remain unchanged. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.48 — Compose editable-text assertion correction (2026-12-13)

- Inspected the exact Batch 42.47 GitHub Actions log and connected-test XML. The instrumentation APK `Intrinsics` DEX gate passed (`target_has_intrinsics=True instrumentation_has_intrinsics=True`); all 114 Android 15 tests ran, with **113 passed and 1 failed**.
- The sole failure occurs before submission, at the diagnostic assertion for `Wrong label`. Compose semantics explicitly show `EditableText = 'Wrong label'` and `InputText = 'Wrong label'`, alongside the field's instructional `Text` label. `assertTextEquals("Wrong label")` incorrectly requires the combined `Text + EditableText` semantics to equal only the entered value. This is a test matcher false negative, not evidence of lost answer state or a grading defect.
- Replaced the two exact `assertTextEquals` checks for the editable Image Occlusion fields with substring-aware `assertTextContains` checks, so they verify the entered text while allowing the visible instructional label. The exact feedback count and per-region assertions remain unchanged; the pre-submit enabled-button check and `IMAGE_OCCLUSION_AFTER_SUBMIT` dump remain in place.
- Extended the existing Image Occlusion feedback source verifier to guard the correct editable-text matcher and retention of the post-submit diagnostic/strict feedback assertions. No production code, grading, state, schema, app version, FSRS/scheduling, signing identity or offline-first behavior changed.
- Local static checks passed: Image Occlusion source 31/31, geometry 11/11, feedback 12/12, question-format routing 15/15 and handoff consistency 152/152; Python `compileall tools`, Android workflow YAML parsing and `bash -n update.sh` also passed. Kotlin/Android compilation is unavailable locally. GitHub Actions must confirm compilation, the instrumentation APK DEX gate and the 114-test connected suite; if the test reaches the feedback assertion and still fails, inspect the semantics dump before any production change. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.47 — Image Occlusion feedback diagnostics (2026-12-13)

- The supplied Batch 42.46 connected-test report shows the instrumentation APK `Intrinsics` gate passed and **114 tests, 113 passed, 1 failed** on Android 15. The sole failure remains `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, which cannot find the expected `1 of 2 diagram labels correct` feedback text.
- Do not infer a grading defect from the assertion alone: the report does not reveal whether both field values survived, whether the Check labels action was enabled, or what feedback text was actually rendered.
- Added diagnostic assertions that each Image Occlusion text field retains its expected value after both edits, that **Check labels** is enabled before submission, and a Compose semantics-tree dump tagged `IMAGE_OCCLUSION_AFTER_SUBMIT` immediately after submission. The original expected 1-of-2 count, per-region feedback, and field-presence assertions remain unchanged. No production grading or state logic was changed.
- This is a test-diagnostic batch. Local static checks passed: Image Occlusion feedback **10/10**, question-format routing **15/15**, handoff consistency **152/152**, Python `compileall tools`, Android workflow YAML parsing and `bash -n update.sh`. Android compilation and emulator execution are not available locally; the next GitHub Actions run must compile the test and provide the semantics dump. Use that evidence to select a narrowly scoped follow-up rather than changing grading behavior speculatively.
- No schema/migration, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.46 — repair three connected Android test regressions (2026-12-13)

- Inspected the supplied `StudyForge-android-connected-test-reports.zip` from the Batch 42.45 source run. The instrumentation APK `Intrinsics` DEX gate passed (the connected emulator suite started), and the Room/Compose XML reports **114 tests, 111 passed, 3 failed**. This confirms the Batch 42.45 packaging experiment cleared the pre-emulator class gate for this run; it does not yet establish a fully green connected suite.
- Failure 1: `realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase` compared an uppercase `LATEX` fixture entity against the lowercase canonical `latex` value produced by the backup round-trip. Updated the test fixture to use the canonical lowercase content-block kind; production serialization behavior is unchanged.
- Failure 2: `orderingPracticeMovesItemsAndSubmitsTheCorrectSequence` moved `First` twice but left `Third` ahead of `Second`, so the test submitted `[First, Third, Second]` while expecting the correct order. Added the missing accessible move of `Third` down from position 2. No production ordering behavior changed.
- Failure 3: `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` did not find the expected per-region count after editing both fields. Hardened the production field update to merge against the latest `selectedAnswer` state rather than a potentially captured decoded map, and added explicit Compose idle boundaries between edits and submission. This is a targeted state-update hardening; Android runtime confirmation is still required.
- No schema, migration, app version/code, FSRS/scheduling, signing/package identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.
- Local verification: backup round-trip **35/35**, Image Occlusion feedback **10/10**, Matching/Ordering **27/27**, handoff consistency **150/150**; Python syntax **209/209**, workflow YAML, Bash syntax **3/3**, and SHA-256 manifest **372/372** passed. OpenJDK **21.0.12.1** is present, but Gradle, the repository wrapper, Android SDK, `sdkmanager`, and ADB are absent; the three fixes have **not** been compiled or executed on an emulator. The next GitHub Actions run must confirm all 114 connected tests pass and retain the instrumentation APK DEX gate.

## V3.2 Batch 42.45 — force Kotlin runtime into instrumentation DEX inputs (2026-12-13)

- The supplied Batch 42.44 CI log reports `APK_COMPARISON target_has_intrinsics=True instrumentation_has_intrinsics=False`. The resolved Kotlin stdlib 2.2.10 JAR contains `Intrinsics.class`, and target `mergeExtDexDebug` receives its transformed DEX input; instrumentation `mergeExtDexDebugAndroidTest` does not. The loss is therefore between the resolved Android-test configuration artifact and AGP's instrumentation external-DEX input collection.
- Replaced the direct Maven module dependency on the Android-test variant with a dedicated resolvable configuration for the pinned Kotlin stdlib JAR, then exposed that JAR to `androidTestImplementation` as a file dependency. This is a targeted packaging-path experiment intended to make AGP treat the JAR as an explicit test-APK input instead of omitting the module artifact. It is not yet a confirmed fix.
- Updated the existing CI preflight to inspect the dedicated configuration and the Android-test runtime file collection. The final DEX assertion remains unchanged and mandatory: `Intrinsics` must be defined in the instrumentation APK before emulator tests can start. No new CI Python command was added.
- - Local static verification passed: V2 source integrity; handoff consistency **145/145**; CI Python inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python `compileall tools`; workflow YAML parsing; embedded Bash syntax; and embedded DEX-inspector Python compilation. The original plan SHA-256 is unchanged.
- **Not run:** Gradle/AGP dependency resolution, target/test APK assembly, DEX inspection, Android lint/JUnit/Room instrumentation, emulator or physical-device acceptance. This environment has OpenJDK 21 but no Gradle executable/wrapper, Android SDK or ADB. The next GitHub Actions run must verify that the file dependency reaches `mergeExtDexDebugAndroidTest` and that the instrumentation APK defines `Intrinsics`.
- No production Kotlin or Android test source, Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.44 — compare target and instrumentation APK runtime classes (2026-12-13)

- Batch 42.43's trace can now show whether Kotlin stdlib reaches `mergeExtDexDebugAndroidTest`, but the supplied evidence still does not compare the instrumentation APK with the normal target application APK. That leaves an important class-loader distinction unresolved.
- Extended the existing clean, uncached pre-emulator preflight to assemble `:app:assembleDebug` and `:app:assembleDebugAndroidTest` in the same Gradle invocation. The temporary AGP task-input trace now covers both target and instrumentation DEX build/merge/package tasks. A shared DEX inspector reports whether `Lkotlin/jvm/internal/Intrinsics;` is defined in each APK and prints a side-by-side `APK_COMPARISON` result.
- The existing hard gate remains: the instrumentation APK itself must define `Intrinsics` before the emulator step. The target APK result is diagnostic and does not silently relax that requirement. Do not add another dependency workaround until the two-APK result and AGP inputs identify the missing boundary.
- No production Kotlin, Android test source, dependency declaration, Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original project plan changed. No new CI workflow command or Python verifier was added; the existing handoff-consistency guard now protects the two-APK comparison.
- Local verification: V2 source-integrity **145/145**; handoff consistency **145/145**; CI Python inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python `compileall tools`, workflow YAML, embedded Bash syntax and embedded DEX-inspector Python compilation passed. Original plan SHA-256 is unchanged. OpenJDK 21 is present; Gradle executable/wrapper, Android SDK and ADB are unavailable, so target/test APK assembly, AGP task execution, DEX inspection and emulator tests are not run locally. GitHub Actions must provide the comparison output.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.43 — trace the external Android-test DEX merge boundary (2026-12-13)

- Re-inspected the exact Batch 42.42 source ZIP alongside the supplied CI log. The Gradle `--info` output for `:app:mergeExtDexDebugAndroidTest` lists the external D8 inputs, but the Batch 42.42 init-script trace omitted this task; therefore its structured `ANDROID_TEST_PACKAGING_INPUT` records could not directly establish whether the resolved stdlib artifact reached the external DEX merge.
- Added `mergeExtDexDebugAndroidTest` to the existing task-input trace and added structured reporting of the resolved `debugAndroidTestRuntimeClasspath` Kotlin-stdlib artifact, file path, existence, size and selected variant attributes. The CI output can now compare the resolved artifact with the external DEX task's actual inputs and the D8 `--info` merge list.
- This is diagnostic-only. No additional dependency declaration, production Kotlin, Android test source, Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original project plan changed. The existing final APK DEX assertion remains; connected tests remain blocked until it passes.
- Local verification is limited to source/static checks, workflow YAML and embedded shell syntax, Python compile checks, project guards and ZIP integrity. No Gradle executable/wrapper, Android SDK or ADB is available here, so artifact resolution, AGP task execution, APK DEX inspection and emulator tests remain unexecuted locally.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.42 — AGP instrumentation DEX input tracing (2026-12-13)

- The supplied Batch 42.41 log proves the clean uncached rebuild ran all 50 actionable tasks, Kotlin stdlib 2.2.10 resolved and its JAR contained `kotlin/jvm/internal/Intrinsics.class`, but the freshly assembled instrumentation APK still omitted the class. This rules out the earlier stale-cache hypothesis; the deprecation warnings are unrelated.
- Do not add another duplicate Kotlin stdlib declaration or alter production dependencies without evidence. Strengthened the existing pre-emulator gate to run Gradle `dependencyInsight` for the exact Android-test runtime dependency, and added a temporary Gradle init-script trace that prints actual inputs to `dexBuilderDebugAndroidTest`, `mergeLibDexDebugAndroidTest`, `mergeProjectDexDebugAndroidTest` and `packageDebugAndroidTest`. It also lists intermediate Kotlin-stdlib/DEX artifacts. This should show where the resolved JAR is lost between dependency resolution, AGP transforms, D8 and APK packaging.
- This is a diagnostic-only CI workflow change. No production Kotlin, test source, app dependencies, Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Existing DEX assertion remains; connected tests do not run until it passes.
- Local verification is limited to source/static checks, YAML and embedded Bash syntax, Python compile checks and ZIP integrity. No Gradle executable/wrapper, Android SDK or ADB is available here, so the dependency insight, AGP task-input trace, APK DEX inspection and emulator run remain unexecuted locally.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.41 — clean instrumentation APK rebuild diagnostics (2026-12-13)

- The Batch 42.40 CI preflight successfully resolved Kotlin stdlib 2.2.10 and assembled the Android test APK, but its DEX gate found that `Lkotlin/jvm/internal/Intrinsics;` was not defined in the instrumentation APK. This is stronger evidence than the earlier class-loading log: dependency graph resolution alone is not proof of APK packaging.
- The prior preflight assembled without cleaning and reported DEX merge tasks as `FROM-CACHE`. Updated the preflight to locate the exact resolved Kotlin stdlib 2.2.10 JAR, verify that the JAR itself contains `kotlin/jvm/internal/Intrinsics.class`, then run `:app:clean` and rebuild `:app:assembleDebugAndroidTest` with `--no-build-cache --rerun-tasks`. The DEX inspection now reports every DEX file and defined-class count before checking the required class.
- This is a diagnostic isolation batch, not a claim that the instrumentation APK packaging defect is fixed. If the fresh APK still omits the class while the JAR contains it, the next investigation must inspect Android Gradle Plugin test APK packaging inputs/artifact transforms rather than adding another duplicate dependency declaration.
- No production Kotlin, test source, app version/code, Room/backup schema, FSRS/scheduling, package/signing identity, offline-first behavior, or original blueprint changed. No new CI workflow step or Python verifier command was added; only the existing pre-emulator step was strengthened.
- Local verification is limited to source/static checks, workflow YAML and shell syntax, Python compile checks and ZIP integrity. This environment has no Gradle wrapper/executable, Android SDK or ADB, so the clean Gradle rebuild, resolved JAR inspection, DEX inspection and emulator run remain unexecuted locally. The next GitHub Actions run must show both the JAR check and fresh DEX check before connected tests can be interpreted.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.40 — instrumentation runtime class packaging verification (2026-12-13)

- The supplied Batch 42.39 rerun still failed with `ClassNotFoundException: kotlin.jvm.internal.Intrinsics` from the installed `com.studyforge.app.test` APK. This proves the prior `androidTestImplementation` declaration alone did not resolve the observed runtime failure; no claim is made that the cause is now conclusively known.
- Added the same Kotlin 2.2.10 stdlib explicitly to `androidTestRuntimeOnly` as well as `androidTestImplementation`, so the dependency is directly represented on the instrumentation runtime configuration.
- Added a pre-emulator CI diagnostic gate: print `debugAndroidTestRuntimeClasspath`, require the resolved Kotlin stdlib, assemble the instrumentation APK, and parse its DEX class definitions to require `kotlin.jvm.internal.Intrinsics`. This distinguishes dependency resolution from actual APK packaging and fails with a direct diagnostic before emulator launch if the class is absent. The existing connected-test step remains unchanged.
- Extended existing source-integrity and handoff-consistency guards. No new Python verifier command was added; the established 201-command Python inventory is unchanged. No production Kotlin, Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original blueprint changed.
- Local verification is limited to Python/source checks, workflow YAML parsing and ZIP integrity. This environment has OpenJDK 21.0.12.1 but no Gradle executable/wrapper, Android SDK or ADB, so the dependency report, Android test APK assembly, DEX inspection and connected runtime test were not run locally. The next GitHub Actions run must show the resolved runtime dependency and DEX check passing before any emulator result is interpreted.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15 and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.39 — instrumentation APK Kotlin runtime dependency repair (2026-12-13)

- Investigated the supplied Android 15 connected-test runtime failure: `ClassNotFoundException: kotlin.jvm.internal.Intrinsics` while executing `:app:connectedDebugAndroidTest`. The missing class belongs to Kotlin stdlib; the instrumentation APK is a separate APK from the application APK.
- Added an explicit, version-aligned `androidTestImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.10")` dependency so Kotlin runtime classes are packaged into the instrumentation APK. The app implementation dependency graph and production runtime are unchanged.
- Extended the existing CI-wired `verify_v2_source_integrity.py` and handoff-consistency guard to require the direct instrumentation dependency and alignment with Kotlin plugin 2.2.10. No new CI workflow command was added.
- Focused verification: V2 source-integrity guard passed; handoff consistency **143/143**; CI Python inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python `compileall tools` passed. OpenJDK 21.0.12.1 is present, but Gradle, wrapper, Android SDK and ADB are absent. No Android build or connected runtime execution is claimed. The next GitHub Actions run must confirm `connectedDebugAndroidTest` proceeds past test APK class loading and execute the connected suite. Do not claim Room/Compose runtime tests passed until matching XML is inspected.
- No production Kotlin, Room schema/migrations, backup schema/serialization, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original project blueprint changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.38 — complete backup verifier visibility audit (2026-12-13)

- Investigated the supplied CI traceback in `verify_backup_preset_collection_reconciliation.py`. The production `importBackup` entry point is `internal`, but the verifier still searched for the obsolete exact `private` declaration.
- Audited every Python verifier for stale backup entry-point assumptions. Found and repaired **15 import-side** verifiers and **3 export-side** verifiers (18 total), including the related export snapshot/full-scan guards whose function boundary logic also assumed `private`. All now recognize either `private` or `internal` declarations with whitespace-tolerant regular expressions.
- Extended the existing CI-wired handoff consistency verifier to protect all 18 corrected scripts and reject future private-only backup entry-point assumptions. No CI workflow command was added; the workflow command inventory remains unchanged.
- Focused checks are recorded in `BUILD_STATUS.md`. This is static verifier maintenance only: no production Kotlin, backup behavior, Room/backup schema, app version, FSRS/scheduling, signing identity, offline-first behavior or original plan changed.
- Android/JVM/Room/Compose/lint/APK and full GitHub Actions runtime acceptance are not claimed. A fresh workflow run on this exact archive and inspection of its connected-test XML remain required; physical-device acceptance remains V3.10.

## V3.2 Batch 42.37 — repair remaining backup verifier visibility assumptions (2026-12-13)

- Read the complete Batch 42.35 handoff and inspected the actual Batch 42.36 source tree after the next GitHub Actions run failed in `verify_backup_cross_record_consistency.py`. The failure was the same stale visibility assumption as the prior optional-row verifier: both searched only for `private suspend fun importBackup`, while production correctly declares the instrumentation-accessible entry point `internal suspend fun importBackup`.
- Repaired both existing CI-wired scripts, `verify_backup_optional_row_recovery.py` and `verify_backup_cross_record_consistency.py`, to locate either `private` or `internal` `suspend fun importBackup(...)` using a whitespace-tolerant regular expression and to emit a clear diagnostic if the declaration is absent. This repairs the incomplete Batch 42.36 attempt as well: its claimed optional-row verifier repair had not actually been applied in the delivered source tree.
- Focused verification: optional-row recovery **66/66**; cross-record consistency **15/15**; backup round-trip acceptance **35/35**; CI Python inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency and Python compileall rerun after final documentation changes. No new CI command was added.
- No production Kotlin, backup import/export behavior, Room schema/migrations, backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original project plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, and original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- This repairs the two static verifier crashes visible in the supplied CI logs; it does not establish that the full workflow now passes. Android/JVM/Room/Compose/lint/APK tasks still require a fresh GitHub Actions run and matching reports. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.35 — V3.5 Android integration evidence preflight (2026-12-13)

- Read the complete Batch 42.34 handoff and the required tooling/testing strategy, then re-inspected the V3.5 workflow, checkpoint readiness guards, backup round-trip instrumentation and protected project values.
- Added `docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md`, a run-specific capture checklist requiring exact ZIP SHA-256, Git commit SHA, Actions run ID/URL, JVM XML counts, connected-test XML counts by category, inspection of the new production JSON backup-file round-trip test, APK artifacts, signing continuity, and honest treatment of skipped gates.
- Extended the existing CI-wired `verify_v35_checkpoint_readiness.py` with seven checklist-contract checks, and extended `verify_current_handoff_consistency.py` to require the new evidence checklist and current batch metadata. No CI workflow command was added; the inventory remains 201 unique Python commands.
- Re-ran the V3.5 readiness guard **22/22**, V3.5 preflight alignment **9/9**, backup round-trip acceptance **35/35**, CI inventory **4/4 (201 commands)** and CI architecture **9/9**. Python `compileall tools` and ZIP integrity checks passed; protected `StudyForge_Plan.txt` SHA-256 remains unchanged.
- Environment recheck: OpenJDK **21.0.12.1** is present; global Gradle, checked-in wrapper, Android SDK/`ANDROID_HOME`, and ADB are absent. Re-attempted `scripts/bootstrap_android_tools.sh` with the official command-line-tools URL; Debian Trixie APT repositories returned `Ign` and the 60-second timeout expired before installation. No Gradle/JVM/Room/Compose/lint/APK task was run. No Android runtime pass is claimed.
- The workflow includes lint, JVM tests, API-35 connected Room/Compose tests, debug APK and conditional signed-release APK tasks, plus host 10k/50k benchmark. The signed release step is skipped if signing secrets are absent; that is not a pass. The exact successful workflow run and connected-test XML are still unavailable in this session. Retain the historical 100 connected tests / 96 passed / 4 failed baseline until the exact post-fix XML from the matching source commit is inspected.
- No production Kotlin, Room schema/migrations, backup schema/serialization, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.34 — real JSON backup-file round-trip instrumentation (2026-12-13)

- Read the full Batch 42.33 handoff and all required project/delivery/roadmap/implementation/build/development/testing/tooling documents before editing.
- Added `realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase` to `StudyDatabaseRuntimeTest`. It calls the production `exportBackup` and `importBackup` functions through an Android-test-only content provider, exports a schema-15 JSON file, closes/deletes the source Room database, imports into a clean database, and compares the question, content block, Multipart part grading/tolerances, collection/link, version snapshot, review log, Exam attempt/item snapshot and saved Study-session preset.
- Changed backup entry-point visibility from private to internal solely for direct instrumentation invocation; no production behavior changed. Added a test-only provider and Android test manifest. Extended the existing CI-wired backup acceptance verifier to **35/35**; no CI command was added.
- Static checks: backup acceptance **35/35**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; Python compileall passed. Handoff consistency is re-run after final metadata edits.
- The test is instrumentation source only and has not been compiled or executed. Re-attempted `scripts/bootstrap_android_tools.sh` with the documented official SDK-tools URL; APT returned `Ign` for Debian Trixie repositories and the 45-second timeout expired before installation. No Android Gradle/JUnit/Room/Compose/lint/APK pass is claimed. V3.5 GitHub Actions must execute it. Do not infer runtime success from the static verifier.
- Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity and offline-first behavior. `StudyForge_Plan.txt` remains byte-for-byte unchanged with SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains V3.10.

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
- Focused static checks: backup round-trip acceptance **21/21**; backup payload semantics **17/17**; Exam history parity **33/33**; Exam evaluator parity **10/10**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency **128/128**; Python `compileall` passed.
- The new Room test is instrumentation-test source only and has not run locally. This environment has OpenJDK 21 but no Gradle executable/wrapper, Android SDK or ADB. The documented bootstrap was attempted with the official SDK-tools URL but timed out after 45 seconds during `apt-get update` while Debian repositories returned `Ign`; no toolchain components were installed. No Android compilation, JUnit, Room/Compose instrumentation, lint or APK build is claimed. GitHub Actions at V3.5 remains the next Android integration checkpoint.
- No production Kotlin, Room SQL/schema/migrations, backup schema/serialization, app version, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Physical-device acceptance remains deferred until V3.10.

## V3.2 Batch 42.31 — advanced-format Room close/reopen payload and version acceptance (2026-12-13)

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

## V3.2 Batch 42.27 — MCQ and Multi-select learner interaction acceptance (2026-12-13)

- Audited the supported-format renderer tests and found MCQ and Multi-select had render-only coverage: neither test submitted an answer through the learner controls.
- Added `mcqPracticeChecksAnIncorrectChoiceAndRevealsTheCorrectAnswer`, covering selection, submission, incorrect feedback and the displayed correct answer.
- Added `multiSelectPracticeChecksTheCompleteSelectedSet`, covering independent option selection, submission of the complete correct set, success feedback and the canonical answer summary.
- Extended the existing CI-wired `verify_study_format_rendering.py`; no additional workflow command was introduced. Static checks passed: renderer **39/39**, format routing **15/15**, format lifecycle canonicalization **30/30**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, handoff consistency **125/125**, and Python `compileall`.
- The new Compose tests have not been executed on Android. Android Gradle/JUnit/Compose/Room/lint/APK gates remain pending exact GitHub Actions evidence. No production behavior, schema, backup contract, app version, FSRS/scheduling, package/signing identity or offline-first behavior changed. Physical-device testing remains deferred until V3.10.

## V3.2 Batch 42.26 — Derivation interaction acceptance (2026-12-13)

- Reviewed the Derivation practice UI and found that the prior Compose smoke test only established that the practice screen rendered; it did not drive learner interactions.
- Added `derivationPracticeChecksAnswersRevealsHintsAndCompletesEveryStep` to `StudyQuestionFormatRenderingTest`, covering initial progression lock, hint reveal/hide, correct answer checking, next-step navigation, incorrect feedback, expected-equation reveal, and completion.
- Extended the already CI-wired `verify_v32_derivation_practice.py` rather than adding another workflow command.
- Static checks passed: Derivation practice **22/22**, editor **15/15**, integrity **12/12**, payload integrity **10/10**, question-format routing **15/15**, format lifecycle canonicalization **30/30**, and Python `compileall`.
- The new Compose test has **not** been executed here. Android Gradle/JUnit/Compose/Room/lint/APK gates remain pending confirmation from GitHub Actions XML on the exact cumulative commit. No production behavior or protected schema/version/signing/FSRS/offline-first invariant changed. Phone testing remains deferred until V3.10.

## V3.2 Batch 42.26 — Derivation interaction acceptance (2026-12-13)

- Added `docs/V3_SOURCE_TEST_ACCEPTANCE_AUDIT.md`, checking that the key production/test source paths for Numerical Practice, Derivation, format rendering, Exam history, Study sessions, Study Log paging, and Room runtime/migrations exist in the Batch 42.24 cumulative tree. This is an inventory only; source presence does not prove lifecycle completeness or runtime success.
- No production Kotlin, Room SQL/schema/migrations, backup schema/serialization, app version, FSRS/scheduling, package/signing identity, offline-first behavior, or protected plan changed.
- The latest inspected connected-test XML is the Batch 42.45 run: **114 tests, 111 passed, 3 failed**. The instrumentation APK `Intrinsics` DEX gate passed before emulator startup. Batch 42.46 contains targeted fixes for all three reported failures; they remain pending a fresh connected-test run.
- Physical-device acceptance remains deferred to V3.10.

## V3.2 Batch 42.24 — V3 completion acceptance inventory (2026-12-13)

- Added `docs/V3_COMPLETION_ACCEPTANCE_MATRIX.md`, mapping the remaining V3 feature areas to their source/test locations and the required lifecycle evidence. It defines V3.5 Android integration, V3.9 broad regression/performance, and V3.10 physical-device acceptance gates.
- This is a documentation/acceptance-planning batch only. Local checks passed: handoff consistency **125/125**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, Study Log source verifiers **32/32**, and Python `compileall tools`. These are static/source checks only. No production Kotlin, Room SQL, migration, backup serialization, app version, FSRS/scheduling, package identity, or signing identity changed.
- The earlier screenshot-only success remains historical evidence and is superseded as the latest detailed result by the inspected 114-test XML report. Do not use that screenshot to infer test totals.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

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

- Reproduced the CI failure in `verify_v32_study_log_expand_details.py`: the actual Compose regression `studyLogCanExpandAndCollapseFullFailureDetails` already uses `performScrollTo().performClick()` for both Show details and Hide details, while the verifier required exact no-scroll click strings.
- Updated the verifier to extract the named test body and accept optional same-line Compose modifiers. It still requires both interactions and collapsed/expanded/collapsed prompt visibility assertions; no production or runtime behavior changed.
- Focused local checks: expandable details **10/10**; visible details **11/11**; unread filter **9/9**; search **12/12**; filters **13/13**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency **113/113**; Python `compileall tools` passed. Android Gradle/JVM/Room/Compose/lint/APK runtime tasks were not run locally.

## V3.2 Batch 42.20 — unread-filter source-verifier false negative (2026-12-12)

- Repaired `verify_v32_study_log_unread_filter.py`: its exact click-chain check rejected the existing valid `performScrollTo().performClick()` Compose interaction. It now inspects the named Compose test body and checks filter/search behavior without depending on optional modifier syntax.
- Focused source checks for Batch 42.20 passed: unread filter **9/9**, search **12/12**, filters **13/13**, CI inventory **4/4 (201 unique commands)**, CI architecture **9/9**, handoff consistency **111/111**, and Python compileall. Android runtime/build tasks were not run.

## V3.2 Batch 42.19 — CI verification architecture separation (2026-12-12)

- Split the former misleading `Run migration and backup regression checks` mega-step into separately named CI stages: verifier inventory; migration source-contract guards (static); backup/restore source-contract guards (static); Study Log source-contract guards (static); and general architecture/feature source-contract guards (static). The existing 200 Python commands remain present exactly once, with one additional architecture verifier (201 total) and retain their relative order within each category. Android lint, JVM tests, API 35 Room/Compose connected tests, and APK assembly remain separate runtime/build stages.
- Corrected `verify_v32_study_log_search.py`: the previous failure required an exact Compose chain `onNodeWithContentDescription(...).performClick()` and rejected the valid `performScrollTo().performClick()` chain. It now checks the relevant Compose test body and behavior while allowing scrolling modifiers; it does not assert exact chain formatting.
- Added `docs/reference/CI_VERIFICATION_ARCHITECTURE.md` with the layer taxonomy, check-authoring rules, failure triage and explicit distinction between static source guards and executable migration/backup/runtime tests.
- **Scope:** this refactor fixes misleading CI attribution and one brittle static verifier. It does not change Room migrations, backup schema/serialization/restore logic, Study Log production behavior, FSRS/scheduling, app version, package/signing identity, or database schemas. It does not claim that migration or backup runtime tests have newly passed; the next GitHub Actions run must report each layer independently.
- **Local verification:** Study Log search verifier **12/12**; CI inventory **4/4 (201 unique commands)**; CI architecture **9/9**; handoff consistency **104/104**; Python `compileall tools` passed. Android Gradle/JVM/Room/Compose/lint/APK tasks are not run in this container. Preserve the last supplied connected-test baseline (100 tests / 29 failures) until a fresh emulator report proves otherwise.
- Protected values remain App 2.1.24/code 28, Room schema 17, JSON backup schema 15, package/signing identity, offline-first behavior, FSRS/scheduling behavior, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No phone testing before V3.10.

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
- Repaired four Android-test source compilation errors without changing production behavior: removed obsolete explicit imports for Compose test APIs that are available as interaction members; replaced a nonexistent bulk DAO insert call with the existing suspend `insertStudyFailureLog` in a deterministic loop; and replaced unsupported `.first()` on a Compose interaction collection with `.onFirst()`.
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

# StudyForge — current continuation handoff

## V3.2 Batch 42.05 — backup restore batching verifier alignment (2026-12-12)

- Investigated the new CI failures in `verify_v32_backup_restore_batching.py` (two failures: content-block and question-part bulk-delete checks). Production restore already uses bounded 900-ID `for` loops invoking the bulk DAO methods; the verifier still required the previous `forEach(dao::delete...)` spelling.
- Updated both assertions to require the actual bounded loop and matching suspend DAO declarations. No production Kotlin changes.
- Focused checks: restore batching 15/15; optional-row recovery 66/66; required-payload safety 16/16; handoff consistency 75/75; CI Python inventory 4/4 (199 commands).
- The supplied CI excerpt shows these two checks as the only failures in that section; the corrected verifier now passes locally. Full workflow rerun remains necessary.
- Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly and device acceptance are not established by these source checks. No phone testing before V3.10.
- Protected values unchanged: App 2.1.24/code 28, Room schema 17, backup schema 15; FSRS/scheduling and package/signing identity preserved.

## V3.2 Batch 42.04 — backup optional-row verifier alignment (2026-12-12)

- Repaired `tools/verify_backup_optional_row_recovery.py` after the reported 60/66 CI failure. The production restore code uses bounded `for` loops over question-ID chunks of 900; the verifier had stale exact-string assertions requiring the earlier `forEach(dao::delete...)` spelling.
- Updated the verifier to recognize the actual guarded bounded-loop implementation for content-block and question-part deletion. It continues to require the corresponding completeness guards, guarded upserts, preservation of existing rows for incomplete payloads, intentional clearing for valid empty arrays, and transaction/schema protections.
- Focused reruns: optional-row recovery verifier 66/66; required-payload safety verifier 16/16; Kotlin compile regression verifier 7/7; handoff consistency 75/75; CI inventory 4/4 (199 commands); Python compileall passed.
- This is a verifier alignment change only. No production Kotlin behavior, backup format/schema, Room schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. A new GitHub Actions run is required to confirm the full pipeline. No phone testing before V3.10.
- Protected values remain App 2.1.24/code 28, Room schema 17 and backup schema 15.

## V3.2 Batch 42.03 — Kotlin compile regression repairs (2026-12-12)

- Fixed the missing `QuestionFormatRegistry` and `BackupQuestionIdentityRules` imports in `StudyForgeApp.kt`, resolving the reported unresolved references and the dependent type-inference diagnostic.
- Replaced suspend DAO member references passed to ordinary `forEach` with direct suspend calls inside the existing `importBackup` suspend function, for content-block and question-part cleanup.
- Supplied the required `read = true` argument to the Study Log matching-read repository call.
- Replaced invalid `JSONObject` property access (`region.label`) with `region.optString("label")` in saved Image Occlusion history rendering.
- Added CI-wired `verify_v32_kotlin_compile_regressions.py` (7/7). Focused existing checks passed: backup question identity 8/8, Study Log paged UI 23/23, Image Occlusion 31/31, Image Occlusion feedback 10/10, Image Occlusion geometry 11/11, handoff consistency 73/73, CI inventory 4/4 (199 commands), and Python `compileall`.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This container has no Gradle executable or checked-in wrapper, Android SDK or ADB. The supplied GitHub failure is the reported pre-fix compile evidence; the repairs are not yet certified by a new Android build.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` change. App 2.1.24/code 28, Room schema 17 and backup schema 15 remain protected. Continue V3.5/V3.9/V3.10 checkpoints; no phone testing before V3.10.

## V3.2 Batch 42.03 — Kotlin compile regression repairs (2026-12-12)

- Fixed the missing `QuestionFormatRegistry` and `BackupQuestionIdentityRules` imports in `StudyForgeApp.kt`, resolving the reported unresolved references and the dependent type-inference diagnostic.
- Replaced suspend DAO member references passed to ordinary `forEach` with direct suspend calls inside the existing `importBackup` suspend function, for content-block and question-part cleanup.
- Supplied the required `read = true` argument to the Study Log matching-read repository call.
- Replaced invalid `JSONObject` property access (`region.label`) with `region.optString("label")` in saved Image Occlusion history rendering.
- Added CI-wired `verify_v32_kotlin_compile_regressions.py` (7/7). Focused existing checks passed: backup question identity 8/8, Study Log paged UI 23/23, Image Occlusion 31/31, Image Occlusion feedback 10/10, Image Occlusion geometry 11/11, handoff consistency 73/73, CI inventory 4/4 (199 commands), and Python `compileall`.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This container has no Gradle executable or checked-in wrapper, Android SDK or ADB. The supplied GitHub failure is the reported pre-fix compile evidence; the repairs are not yet certified by a new Android build.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` change. App 2.1.24/code 28, Room schema 17 and backup schema 15 remain protected. Continue V3.5/V3.9/V3.10 checkpoints; no phone testing before V3.10.

**Current source ZIP:** V3.2 Batch 42.53 (2026-12-18) — `StudyForge-V3.2-Batch-42.53-Image-Occlusion-Practice-Submit-Fix.zip`.
**Current workstream:** isolate why the Image Occlusion submit action remains visible after the Compose test taps it. Batch 42.51 adds stable semantic tags, a bounded wait for the feedback count, an assertion that the submit action disappears, and expanded editable/content/state-description diagnostics. No production grading/state change is justified yet. Run GitHub Actions on this exact ZIP and inspect all 114 connected tests plus the separate XML artifact. Do not request phone testing before V3.10.
**Project folder:** `StudyForge/`.
**Current workstream:** Mega Batch 2 is closed at Batch 41.70. Batch 41.74 restored the chronological development log; Batch 41.75 added V3.5 checkpoint readiness guardrails; Batch 41.76 repaired a Library bulk-collection source defect and aligned CI verifiers with the bounded database implementation. Batch 41.77 added conservative index-ordered fast paths for unfiltered Study queues; Batch 41.78 audited the CI verifier inventory and repaired two stale saved-session backup checks; Batch 41.79 hardened saved Study queue restoration for valid empty snapshots and corrected the stale V3.0 Study migration status. Batch 41.80 fixed low-answer numerical MCQ distractor collapse and expanded dimension-safe Physics unit conversions. Batch 41.81 unified canonical type dispatch for advanced grading and import validation across Multi-select, Matching, Ordering and Image Occlusion, with a 9/9 CI-wired source verifier. Batch 41.82 hardened derivation payload validation against silently dropped malformed lines and made pipe/broken-bar serialization lossless, with a 10/10 CI verifier and 4/4 direct Kotlin/JVM smoke. Batch 41.83 closed a remaining runtime-routing gap for legacy type casing/whitespace across Study, Study Log retry and Exam; its CI verifier passed 9/9 and the expanded format-rendering verifier passed 37/37. Batch 41.84 extended canonical question-format handling through Room filters/queues, editor loading, CSV/Anki interchange and table import while preserving stored type spellings. Batch 41.85 unified trim/case-insensitive numerical-template content-block identity across codec, authoring, repository, editor, Question Pack and Room catalogue/hydration; its CI verifier passed 11/11 and refreshed Numerical/Derivation/format checks passed. Batch 41.86 added cross-format backup/Question Pack semantic validation for MCQ, True/False, Cloze, Numerical, Derivation, Multipart and Image Occlusion payloads, with complete-snapshot safeguards and strict multipart numeric validation; its new CI verifier passed 17/17 and focused backup/Derivation/Numerical/Question Pack checks passed, with 185 unique CI Python commands. Batch 41.87 extended complete semantic validation to saved question-version restore and version-backup preflight, including single-choice, Cloze, Numerical, Derivation, Multipart and Image Occlusion relationships; malformed present Multipart grading values are no longer defaulted; editor collection state now matches committed valid links. New CI verifier passed 15/15; focused version/backup checks passed and CI inventory is 186 unique commands. Continue remaining V3 end-to-end format acceptance and prepare the V3.5 Android integration checkpoint without requesting phone testing before V3.10. Batch 41.87 closes the saved-version recovery semantic gap; Batch 41.88 hardens snapshot envelope completeness and stable child/collection identity before restore. Batch 41.89 adds the shared editor save-time semantic gate across all registered advanced formats. Batch 41.90 consolidates timed Exam completeness, grading, weighted points and saved response status into one evaluator, retaining Numerical attempt grading and Multipart partial credit. Batch 41.91 made Numerical Exam history self-contained and improved Image Occlusion/Multipart history detail. Batch 41.92 tightened Numerical snapshot validation and added Multi-select/Matching/Ordering history, Study Log retry-context, and Room history round-trip regression fixtures. Batch 41.93 hardened Exam history backup semantics against JSON type coercion, invalid status values and impossible Multipart awards while preserving legacy rows. Batch 41.94 aligned reopened/legacy Exam history status with the live evaluator completeness contract, including incomplete Image Occlusion and malformed advanced responses. Batch 41.95 fixed Study Log retry read-state mutation so failed/deleted-source retries do not silently mark unresolved failures read. Batch 41.96 fixed the review-history reference projection bug; Batch 41.97A added database query/repository primitives for Study Log keyset paging; Batch 41.97B migrated production UI consumers to bounded SQL pages, global Room insights, independent incident lookup, correctly scoped bulk actions and transactional full exports. Batch 41.97C recorded host 10k/50k Study Log benchmark evidence and closed the pagination design/release-documentation updates. V3.5 Android integration evidence is now the next checkpoint. Batch 41.98 repaired eleven stale CI source-guard assumptions exposed by the V3.5 preflight, added a CI-wired 9/9 alignment verifier, and completed the full 197-command Python preflight after correction. Batch 41.99 added production Compose acceptance coverage for Numerical Practice chapter filtering and changed-value regeneration after answer submission; its CI source verifier passed 10/10 and the inventory contains 198 unique commands. Batch 42.00 strengthens the root-document guard from a count-only check to an exact 13-file maintained Markdown inventory and prints the precise unexpected/missing filenames when the repository drifts. Batch 42.03 repairs the reported Kotlin compile failures: missing question-format/backup-identity imports, suspend DAO invocation syntax, a missing Study Log read-state argument, and invalid JSONObject label access; a 7/7 source verifier is registered in CI. A follow-up updater maintenance patch adds a root-level Termux `update.sh` that validates the ZIP before changes, removes obsolete root Markdown files absent from the incoming archive, preserves `.git`, `.github`, local configuration and the signing key, then invokes the existing `~/ship.sh` workflow. The Android/Gradle/Room/Compose/lint/APK/GitHub Actions gates remain unrun locally. Environment recheck found OpenJDK 21 but no Gradle, ADB or ANDROID_HOME; a 75-second bootstrap attempt stalled at Debian apt metadata refresh and timed out. The linked GitHub main branch still points to commit f892576efbe9e79f1e33d6d91a920f37d17ea0ab (2026-12-09), which predates this source ZIP; push this exact baseline before expecting V3.5 GitHub Actions evidence. 



## V3.2 Batch 42.00 — root Markdown inventory diagnostics (2026-12-11)

- Strengthened `verify_current_handoff_consistency.py` to compare the exact 13 maintained root Markdown filenames rather than checking only the count. A stale file replacing a required document can no longer pass merely because the total remains 13.
- On mismatch, CI now prints the exact unexpected and missing root-level Markdown filenames, making stale repository files directly actionable. The guard remains strict; it does not silently ignore extra documents.
- This is CI/documentation integrity work only. No app runtime, database, backup, FSRS, signing, offline-first or original-plan behavior changed. Android build/runtime gates remain scheduled for V3.5/V3.9/V3.10; no phone testing before V3.10.

## V3.2 Batch 41.99 — Numerical Practice UI acceptance coverage (2026-12-11)

- Added a production-screen Compose regression that filters Numerical Practice to one selected chapter, submits an answer, requests New values, and asserts that the generated prompt changes and answer entry resets.
- Added CI-wired `tools/verify_v32_numerical_practice_ui_acceptance.py` (10/10). CI inventory is 198 unique commands and its inventory verifier passed 4/4; Python compileall passed.
- The Compose test source has not been executed locally. Android/JUnit/Room/Compose/lint/APK/Actions/emulator gates remain pending V3.5. No phone testing before V3.10. No production behavior or protected version/schema/FSRS/signing/offline-first/blueprint invariants changed.

## V3.2 Batch 41.98 — V3.5 CI source-preflight guard alignment (2026-12-11)

- Executed all 196 Python commands then registered in the Android workflow against this extracted source baseline. Eleven stale source-verifier assumptions failed; inspection showed they asserted obsolete implementation spellings/locations rather than defects in current runtime code. Corrected the guards to match the current repository-backed Study Log screen, canonical format dispatch, trimmed numerical-template block identity, retry queue identity, export projection, and multipart accessibility branch.
- Added `tools/verify_v35_preflight_guard_alignment.py` (9/9) and registered it in CI, bringing the inventory to 197 commands. The eleven repaired verifiers were rerun and passed; all other workflow Python commands passed on their first run.
- The full Android Gradle/Kotlin/KSP build, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator and phone gates were not run locally. This environment has no Gradle executable, checked-in Gradle wrapper, Android SDK or ADB. Python source checks are not Android runtime evidence.
- GitHub `main` was checked and remains at `f892576efbe9e79f1e33d6d91a920f37d17ea0ab` (2026-12-09), before the current 2026-12-11 Batch 41.97C/41.98 ZIP. The current source must be pushed before the V3.5 workflow can certify it. No phone testing before V3.10.
- App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, signing/package identity, offline-first behavior and the original `StudyForge_Plan.txt` checksum remain unchanged.


## V3.2 Batch 41.97B — Study Log database-backed UI migration (2026-12-11)

- Replaced the production Study Log full-history observer with a database-backed screen using 50-row keyset pages. Resolution, unread, category, relative/custom date, search and sort constraints now feed the SQL query model; stable `(occurredAt, id)` cursor ordering is retained.
- Moved global totals, unread/resolved counts, category counts, recurring question/category incident summaries and 14-day trend/category comparisons to Room aggregate projections. Incident navigation loads all occurrences for the selected question/category independently of the visible page, and two incidents can be compared from their global summaries.
- Preserved distinct bulk scopes: mark-all-read affects the full table; matching actions use the complete SQL filter; page actions touch only loaded rows. Resolve-and-mark-read now uses one filtered SQL update. Reopen remains separate and does not change read state. Resolved-only cleanup remains explicitly confirmed.
- Full diagnostics and privacy-conscious summary exports now iterate bounded keyset chunks inside one Room read transaction, pinning a consistent SQLite snapshot and excluding concurrent backdated inserts/state changes. Page loading includes explicit empty, error/retry and load-more states.
- Added Room runtime regression source for keyset pages, global aggregate/incident parity and complete repository export iteration, plus a Compose production-screen test for the 50-row/load-more flow. Added CI verifier `verify_v32_study_log_paged_ui.py` (23/23), updated the full-table observer guard (23/23), and reconciled three legacy callback verifiers with the production screen. All 31 current Study Log source-verifier scripts passed 92/92 checks; CI inventory passed 4/4 with 195 unique commands; Python compileall passed.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This environment has Kotlin/JDK but no Gradle executable, checked-in wrapper, Android SDK or ADB. Static checks and added runtime-test source are not runtime execution. No phone testing before V3.10.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` changes. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected.

## V3.2 Batch 41.97A — Study Log database query foundation (2026-12-11)

- Added SQL-side Study Log filters/search with bound parameters and wildcard escaping; deterministic keyset pages use `(occurredAt, id)` for both directions and a bounded page size (1–500).
- Added Room raw-query page/count/bulk-update APIs, global aggregate/category/recurring-question queries, and a database-scoped incident history query. Added `StudyLogRepository` for page retrieval, filtered bulk state changes, incident lookup and high-water-bounded chunked export iteration.
- New CI verifier `verify_v32_study_log_keyset.py` passed 16/16, including host SQLite checks for tied timestamp paging, literal wildcard search, filtered bulk updates and aggregate counts. Python compileall passed.
- **Not complete:** `StudyForgeApp` still collects `observeStudyFailureLogs()` and `StudyLogScreen` still applies filters/insights/actions/export to the full in-memory list. Batch 41.97B must wire every UI consumer to the repository/aggregate APIs and remove the unbounded observer without changing behavior. Batch 41.97C then records 10k/50k evidence and reconciles release docs.
- No schema/version/FSRS/signing/offline-first changes. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun; no phone testing before V3.10.

## V3.2 Batch 41.97C — Study Log performance evidence and documentation closure (2026-12-11)

- Added and CI-registered `tools/benchmark_v32_study_log.py`, modeling the current Room Study Log table and indexes. It measures first/next 50-row keyset pages, SQL filtered search, global/category aggregates, incident history and summary lookup, bulk resolve+read, and full exact-once 50-row chunked export.
- Host SQLite medians (10k → 50k): first page 0.094 → 0.105 ms; next page 0.115 → 0.116 ms; filtered search 1.789 → 10.098 ms; global aggregate 1.164 → 7.152 ms; category aggregate 1.632 → 9.977 ms; incident history 1.597 → 7.792 ms; incident summary 0.459 → 2.636 ms. Export covered all rows exactly once; Python materialization peak for one page was about 24.6 KB at both sizes.
- Plans show the current occurrence index plus a temporary B-tree for the `id` tie-break; filtered search uses the `isRead` index plus temporary ORDER BY; global/category/incident summary aggregates scan rows. Do not add indexes speculatively: validate actual Room/emulator plans and latency at V3.5/V3.9 first.
- These are host-only measurements, not Android/Room/device certification. Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator and phone acceptance remain unrun locally. No phone testing before V3.10.

## Next substantial work

V3.5 is the next Android integration checkpoint: run the existing CI workflow on this exact source, including Gradle/KSP build, full JUnit, lint, API 35 Room/Compose instrumentation, populated migration/backup checks and both 10k/50k host benchmarks; capture run URL, commit SHA, reports and APK artifact. If Android measurements demonstrate a bottleneck, make only a measurement-justified fix and include migration preservation tests. Then proceed to V3.9 regression and V3.10 phone acceptance.

## V3.2 Batch 41.96 — backup review-history reference closure (2026-12-11)

- Fixed restore validation so review logs are checked against the incoming question identities plus existing Room question IDs resolved specifically for those review-log references. They no longer depend on the unrelated collection-link question projection; valid incoming questions without collection membership can retain their review history.
- The validation remains before review-log insertion and inside the enclosing Room transaction. Invalid/missing question references and review-log identity hijacks still abort atomically. Exam attempts remain self-contained and are not required to point to live Library questions.
- Added `BackupReviewLogRules.availableQuestionIds` and JUnit coverage for incoming unlinked questions, existing IDs and empty projections. CI verifier `verify_v32_backup_review_log_integrity.py` passed 21/21; scoped history identity 15/15; optional-row recovery 66/66; cross-record consistency 15/15; scoped relationship IDs 12/12; restore batching 15/15; interrupted restore 15/15; backup round-trip 13/13; Python compileall passed.
- Updated two stale source-verifier assumptions to current shared validation/projection contracts. No Room or backup schema change; no FSRS, app identity, signing, offline-first or original plan change.
- Full Study Log database pagination is intentionally not partially applied: complete-history insights, incident navigation, bulk actions and export must be moved together. That complete work remains Batch 41.97. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun; no phone testing before V3.10.

## Next substantial batch

Batch 41.97 is the final planned implementation batch: complete Study Log database-backed filtering, deterministic keyset paging, global aggregate/insight parity, incident investigation, bulk action scope, full-history export, concurrent-write behavior, and measured 10k/50k performance; then reconcile release documentation and run the V3.9 regression checkpoint. V3.5 remains the earlier Android integration checkpoint. If either checkpoint reveals defects, add only evidence-driven corrective work. Do not request phone testing before V3.10.

## V3.2 Batch 41.95 — Study Log retry identity and unread-state preservation (2026-12-11)

- Retry now forwards the exact source question ID without marking the failure log read. Previously the UI marked the entry read immediately, even if the question had been deleted or bounded retry loading later failed.
- The log retains its original prompt snapshot and explicit read/unread controls; Study retry remains bounded and missing-source feedback remains explicit. Added Compose regression coverage and CI verifier `verify_v32_study_log_retry_read_state.py` (8/8).
- No schema, FSRS, app identity, signing, offline-first or original-plan change. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain pending; V3.5/V3.9/V3.10 cadence and no-phone-testing-before-V3.10 rule remain in force.

## V3.2 Batch 41.94 — live Exam and reopened-history status parity (2026-12-11)

- Fixed status drift between live Exam results and legacy/reopened history fallback. History status now uses the same canonical `hasResponse` completeness gate as `ExamQuestionEvaluationRules` before applying the shared correctness grader.
- Incomplete Image Occlusion and malformed advanced payloads now remain `UNANSWERED` consistently; valid partial Matching/Multi-select responses remain answered and incorrect.
- Added JUnit regression source for live-versus-history parity and malformed response handling. Added CI verifier `verify_v32_exam_history_evaluator_parity.py` (10/10 source-contract checks).
- No schema, FSRS, app identity, signing, offline-first or original-plan change. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun; V3.5/V3.9/V3.10 cadence and no-phone-testing-before-V3.10 rule remain in force.

## Next substantial batch

Batch 41.96 should complete the remaining cross-screen lifecycle and backup/restore compatibility audit, then close Study Log database-backed history/query parity while preserving all current filters, insights, bulk actions and complete export. Batch 41.97 performs measured 10k/50k scalability, performance and release-documentation cleanup before V3.9. Do not request phone testing before V3.10.

## V3.2 Batch 41.93 — strict Exam history semantics for backup restore (2026-12-11)

- Hardened backup preflight for saved Exam history: exact integral positions, actual numeric finite non-negative points, strict optional text/Boolean types, canonical response status, and Multipart container/field/status/award validation.
- Rejects Multipart awarded points above saved possible points. Existing duplicate identity checks and self-contained Numerical snapshot validation remain active.
- Legacy records with absent optional fields remain readable; current manual Multipart award status remains valid. No Room or backup schema change.
- Added four JUnit regression groups and CI-wired `verify_v32_exam_snapshot_semantic_integrity.py` (**15/15**). Focused source checks: semantic integrity **15/15**, Exam history parity **33/33**, Exam evaluation **19/19**, Exam status **15/15**, Exam result accessibility **10/10**, backup snapshot integrity **13/13**, backup attempt identity **15/15**, backup round-trip **13/13**, backup history identity scope **13/13**, V3.5 readiness **15/15**, handoff consistency **51/51**, CI inventory **4/4** (**191** commands), and Python `compileall` passed. Kotlin 1.9/JDK 21 syntax compilation used temporary JSON/rule API stubs only; it does not prove Android compilation or real JSON runtime behavior.
- OpenJDK 21 and Kotlin 1.9.0 are present; Gradle/Wrapper and Android SDK/ADB are absent. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun. No full verifier sweep is claimed.
- Protected app 2.1.24/code 28, Room schema 17, backup schema 15, FSRS, signing/package identity, offline-first behavior and original plan checksum remain unchanged. Keep V3.5/V3.9/V3.10 cadence; phone acceptance remains V3.10.

## Next substantial batch

Continue cross-screen Exam/Study/Study Log regression closure, inspect backup compatibility for all newly self-contained attempt payloads, and prepare the V3.5 Android integration evidence. Preserve legacy attempt readability and complete, transactionally consistent backup snapshots. Do not request phone testing before V3.10.

## V3.2 Batch 41.92 — Exam history round-trip and strict snapshot validation (2026-12-11)

- Hardened the self-contained Numerical attempt snapshot validator: exact numeric/integer fields, template-matched variable maps, bounded variable counts, valid variable names, bounded unique MCQ choices, strict Boolean correctness flags and required string fields. Numeric-entry and zero-variable attempts remain supported; legacy rows remain readable.
- Added Compose regression source for Multi-select, Matching and Ordering history detail parity and Study Log retry identity/context. Added a Room close/reopen fixture for advanced Exam `itemsJson` persistence.
- Focused source verifier passed **33/33**; CI inventory passed **4/4** with **190** unique verifier commands; Python compileall passed. Kotlin source compilation used temporary `org.json` stubs only.
- Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone acceptance remains unrun. Toolchain bootstrap timed out at Debian APT metadata access. No schema/version/FSRS/signing/offline-first/original-plan change.

## Next substantial batch

Batch 41.92 adds strict snapshot validation, Multi-select/Matching/Ordering Compose history coverage, Study Log retry-context coverage, and a Room `itemsJson` close/reopen round-trip fixture. Next continue end-to-end Exam/Study/Study Log regression closure, inspect backup compatibility for the new attempt payloads, and prepare the V3.5 Android integration checkpoint. Keep legacy attempt rows readable; do not change the Room or backup schema without a demonstrated need. Prefer coherent feature batches, not cosmetic micro-patches. Maintain the existing V3.5/V3.9/V3.10 testing cadence.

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
- Focused source checks passed: Exam evaluation **19/19**; handoff consistency **40/40**; CI inventory **4/4** (**189** unique commands); authoring parity **18/18**; advanced payload strictness **12/12**; Multipart grading **11/11**; backup payload semantics **17/17**; saved-version envelope **11/11**; canonical Study routing **9/9**; type canonicalization **9/9**; format lifecycle **30/30**; Numerical lifecycle **15/15**; Derivation integrity **12/12**; Derivation payload **10/10**; Derivation practice **21/21**; Matching/Ordering **27/27**; Image Occlusion **31/31**; version semantic completeness **15/15**. Python `compileall` passed. These are focused static/source checks, not a full 189-command sweep.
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

- Saved-version validation now applies the same full format/payload validators as backup and Question Pack preflight: MCQ/True-False answer membership, Cloze deletion syntax, Numerical template and placeholder integrity, required Derivation block, Multipart parts, Image Occlusion media, and existing Multi-select/Matching/Ordering/rich-block checks.
- Historical Multipart restore defaults only genuinely absent legacy fields; malformed present points/tolerances remain invalid and fail validation. Editor collection state now reflects only collection links that survived restore filtering.
- Added regression source for valid/missing/invalid Numerical, Cloze, Multipart, legacy part fields and MCQ answer membership. CI verifier `verify_v32_version_snapshot_semantic_completeness.py` passed 15/15. Focused checks: snapshot integrity 12/12, backup version identity 26/26, restore ordering 13/13, collision remap 12/12, idempotency 11/11, backup payload semantics 17/17, new semantic completeness 15/15, CI inventory 4/4 (186 commands); Python compileall passed.
- Not run: Gradle/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator or phone acceptance. Full 186-command sweep not run.
- Protected invariants and V3.5/V3.9/V3.10 cadence unchanged.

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
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

## V3.2 Batch 41.83 — canonical runtime routing for legacy question types (2026-12-10)

- Study rendering/grading, required-payload preloading, Study Log retry, and timed Exam payload selection/eligibility now resolve registered types through `QuestionFormatRegistry`; legacy casing/whitespace variants no longer fall through exact-string UI dispatch. Canonicalization is runtime-only and does not rewrite Room values.
- Added a Compose regression source case for `  mAtChInG  `; CI-wired verifier passed **9/9**, format rendering **37/37**, numerical integration **10/10**. CI inventory now has **182** unique commands. JUnit/Android gates remain pending.
- No schema/version/FSRS/scheduling/signing/offline-first/original-plan changes.

## V3.2 Batch 41.82 — derivation payload integrity and lossless editor serialization (2026-12-10)

- Strict validation now rejects malformed nonblank derivation lines even when other lines are valid; both structured authoring and backup/import paths use `DerivationRules.validateSource`.
- Literal pipe and broken-bar characters round-trip through the legacy-compatible five-column editor serialization. Existing single-broken-bar pipe escapes remain readable.
- JUnit regression source added; CI verifier passed **10/10**; direct Kotlin/JVM compile/smoke passed **4/4**. Android/JUnit/Room/Compose/lint/APK/CI/device gates were not run.
- No schema/version/FSRS/scheduling/signing/offline-first/original-plan changes. Testing remains V3.5, V3.9 and V3.10; no intermediate phone testing.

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

- The active Study screen is already wired to bounded Room queue ID snapshots; it persists queue IDs and fingerprint with saved state, hydrates selected cards in snapshot order, separates DueNew/DueReview daily quotas, and caps sessions at 500. Corrected stale V3.0 delivery text that still called the full-list Study migration outstanding.
- Added saved `activeQueueSnapshotReady` state so a legitimate empty queue is distinguishable from an uninitialized queue and remains empty across saved-state restoration. Explicit Retry still invalidates the fingerprint; Study Log retry initializes its one-question snapshot.
- Added `verify_v32_study_session_snapshot_restore.py` to Android CI (16/16). The workflow now has 179 unique Python verifier commands; the inventory guard passed 4/4. Focused checks: Study snapshot integration 11/11, queue fast paths 11/11, Study loading 29/29, Study failure/retry 13/13, bounded ID queries 15/15, handoff consistency 21/21, Python compileall passed. No schema/version/FSRS/scheduling/signing/offline-first/blueprint change. Android build/JUnit/Room/Compose/lint/APK/CI/device gates were not run.

## V3.2 Batch 41.78 — CI regression inventory and saved-session backup verifier alignment (2026-12-10)

- Audited all 177 Python verifier invocations from the Batch 41.77 Android workflow in bounded groups. The audit found two stale saved-session backup verifiers expecting obsolete implementation details; corrected them to assert bounded 900-ID lookups of only nonblank collection IDs referenced by imported sessions and the shared stable-ID reconciliation rule.
- Corrected verifiers passed: forgotten-session backup round-trip 10/10; saved-session collection restore 13/13. Added `verify_ci_python_command_inventory.py` (4/4) to ensure all workflow Python verifier paths exist, no duplicate command is present, and the saved-session verifiers remain wired. The workflow now contains 178 Python commands. All 178 workflow commands passed across bounded groups after the two corrections; Python compileall passed.
- No runtime/schema/version/FSRS/signing/offline-first/blueprint change. Android Gradle/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator and phone checks were not run. Original plan checksum remains unchanged.

## V3.2 Batch 41.77 — unfiltered Study queue index fast paths (2026-12-10)

- Added dedicated Room fast paths for unfiltered Due, DueNew and DueReview queues. They retain the due-time eligibility rules, standard-review format allow-list, stable `dueAt ASC, id ASC` order and hard session limit while avoiding the general filter query's CASE-based sort. Added a matching unfiltered All-mode fast path using the existing `updatedAt DESC, id ASC` index order.
- Repository routing is conservative: the fast path is used only when every saved-preset/filter field is at its default and ordering is compatible. Any subject/chapter/topic/tag/type/status/collection/performance filter, randomized order, or weakest order continues through the general query. No schema/index migration was needed.
- Added Room runtime regression coverage for null/overdue/future due dates, DueNew/DueReview separation, unsupported Numerical exclusion, equal-due-time ID tie-breaking, whitespace-filter fallback, All-mode order and bounded snapshots. Added CI-wired `verify_v32_study_queue_fast_paths.py` (11/11).
- Expanded the host SQLite 10k/50k benchmark to include DueNew, DueReview and unfiltered All queue query plans and bounds. Results: 17/17 checks passed at both sizes; the due variants and All queue use their intended ordering indexes without temporary ORDER BY trees. Host timings are diagnostics, not Android Room/device measurements.
- Android Gradle/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, GitHub Actions and phone acceptance were not run locally. Existing app/schema/backup/FSRS/signing/offline-first invariants remain unchanged; `StudyForge_Plan.txt` checksum is preserved.

## V3.2 Batch 41.76 — bulk collection integrity and CI verifier alignment

The Library bulk collection handler previously referenced an out-of-scope `validIds` value. It now validates only collection IDs referenced by the selected questions plus the target collection, using bounded 900-ID lookups, and filters dangling links through `CollectionMembershipRules.retainExisting` before the existing transactional/versioned membership update. Two JUnit regression cases were added. CI-wired static verifiers were updated for the current bounded backup question-version identity projection and batch insert, referenced-only link validation, preset collection reconciliation, and bulk selection/collection contracts. Focused source checks passed: backup cross-record 15/15, optional recovery 66/66, preset reconciliation 13/13, handoff consistency 18/18, plus current V2 integrity/schema-12/bulk checks. Kotlin helper compile and 3/3 JVM smoke assertions passed. The broad CI static sweep timed out at 300 seconds; Android build/JUnit/Room/lint/APK/CI/emulator/device gates remain unrun. No schema/version/FSRS/scheduling/signing/blueprint change.

## V3.2 Batch 41.75 — V3.5 integration checkpoint readiness guard (2026-12-10)

Added `verify_v35_checkpoint_readiness.py` and registered it in Android CI. The verifier checks that the V3.5 pipeline retains lint, full JVM tests, Room/Compose connected instrumentation, debug/release APK assembly, 10k/50k synthetic benchmark execution, connected-test reports, and APK artifacts; it also protects the V3.9/V3.10 testing cadence and honest benchmark/toolchain evidence. Readiness verifier passed 15/15. The existing 10k/50k host SQLite benchmark passed 9/9 checks at each size. Current-handoff verifier passed 16/16; Python compileall passed. Android Gradle/Kotlin build, JUnit, Room instrumentation, lint, APK assembly, CI execution and phone acceptance were not run in this environment. No runtime/schema/version change.

## V3.2 Batch 41.74 — development-log recovery and audit-guard repair

The follow-up audit found that `DEVELOPMENT_LOG.md` had been accidentally overwritten by a duplicate of the build-status document in the 41.71–41.73 cumulative archives. Restored the last known genuine development log from Batch 41.70 and reconstructed concise entries for Batches 41.71–41.73 from their handoffs/status records. Corrected `verify_current_handoff_consistency.py` so it requires the exact current development-log heading and preserved prior batch entries. The strengthened verifier passed 16/16. No runtime/schema change. Android build/runtime gates remain unrun and scheduled for V3.5/V3.9/V3.10.

## V3.2 Batch 41.73 — rapid-batch completeness audit

The audit found one definite record drift: `PROJECT_PLAN.md` still identified Batch 41.71 while the active handoff/status records identified Batch 41.72. Corrected the master-plan marker and added CI-wired `verify_current_handoff_consistency.py` (12/12), which protects the current batch markers, V3.5/V3.10 milestones, root active Markdown count, and original plan checksum. This is documentation/CI guardrail work only; no runtime or schema change. A full all-verifier local sweep exceeded the command time limit and is not claimed as passed. Android gates remain scheduled for V3.5/V3.9/V3.10.

## Batch 41.72 — recoverable optional Study content failures

Ordinary Study cards previously remained answerable after optional rich-content loading failed, but the supplemental blocks were silently absent and no retry action was available. They now show a non-blocking warning and `Retry additional content`; retry clears stale cache/error state and restarts the existing bounded visible/next-card prefetch. Required Derivation, Image Occlusion, Numerical and Multipart payload paths are unchanged. Compose regression source covers fail → warning → retry → successful content display. Optional retry verifier 9/9; Study loading 29/29; format rendering 33/33; Python compileall passed. Android execution remains unrun locally.

## Batch 41.71 — V3 acceptance verifier path repair

Batch 41.71 fixes two stale paths in CI-wired source verifiers after documentation consolidation. `verify_v3_final_acceptance.py` now reads `docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md`; `verify_v3_batch5_readiness.py` now reads the archived Batch 5 record in `docs/archive/LEGACY_BATCH_RECORDS.md`. Added `verify_v3_acceptance_verifier_paths.py` (6/6) and registered it before the dependent checks in Android CI. Batch 5 readiness passed 10/10; final acceptance preparation passed 11/11; Python compileall passed. No runtime or schema change.

Toolchain inspection: OpenJDK 21 is present; Java 17, Gradle/Wrapper, Android SDK tools and ADB are absent. An `apt-get update` bootstrap attempt timed out while contacting Debian repositories. Do not claim Android build or runtime tests. V3.5 remains the next broad Android checkpoint.

## Current state

Batch 41.68 adds a CI-wired backup snapshot scalability guardrail (13/13). It verifies that all complete-table backup reads occur inside one Room transaction, all persisted content/history tables remain represented in the snapshot and JSON serialization, the schema remains 15, serialization begins only after snapshot capture, and CSV import continues to use a bulk question upsert. This is a regression gate, not a backup implementation change.

Batch 41.67 makes Study Log ordering deterministic for equal timestamps (`occurredAt DESC, id DESC`), adds a Room runtime regression for that tie-break, and extends the full-table-read guardrail to protect the Study Log full-history observer as screen-scoped and virtualized. Batch 41.66 adds CI guardrails for bounded ID-set reads: the Study queue hard cap and 900-ID query chunks, stable hydration ordering, one-ID retry hydration, and bounded relationship/dependency reads across bulk version snapshots, backup restore, table import, collection membership updates, and Numerical Practice. Batch 41.65 introduced keyset-batched tag rename/delete over 300-row SQL pages. These two batches add guardrails and bounded query paths; they do not change runtime behavior or schema.

Batch 41.67 full-table/Study Log guardrail: 23/23; Batch 41.66 bounded ID-query guardrail 15/15; tag-maintenance keyset batching 13/13; full-table read guardrails 19/19; bounded load contract 11/11; Python `compileall` passed. The prior batch also passed Question Pack/tag write 14/14, bulk Library edit 15/15, unused unbounded DAO API removal 20/20, Library tag-count batching 8/8, root observation budget 6/6, and screen-scoped observer checks 18/18.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions confirmation, and physical-device tests were not run for Batch 41.66. Static verifiers do not prove Android compilation or runtime correctness.


Batch 41.69 adds a 24-check CI guardrail for remaining full-scan budget: eleven full-table entity reads are permitted only inside the complete single-transaction backup snapshot; backup serialization consumes that snapshot; bulk question-version hydration chunks IDs at 900; and Study Log remains screen-scoped, virtualized, deterministic and untruncated. No runtime behavior or schema changed. The new verifier passed 24/24. Android build and runtime tests were not run.

## Protected requirements

Preserve app version `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, registered migrations, FSRS/scheduling behavior, package/signing identity, offline-first operation, retry/cancellation behavior, the 3,000 ms required-payload timeout, and full-width overlay navigation. Preserve `StudyForge_Plan.txt` byte-for-byte; its SHA-256 must remain `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Preserve complete transactionally consistent backup snapshots and all review/history semantics.

## Testing schedule and scope

- Do not ask the user for intermediate phone testing. User phone acceptance is deferred until V3.10.
- Use costly Android build/JUnit/Room/emulator tooling strategically at V3.5 and V3.9, and for serious concrete failures. Final consolidated acceptance is V3.10.
- Study Log routine feature development is complete unless a concrete defect appears.
- V4 remains planning-only. V3 acceptance remains open.

## Next work

Run GitHub Actions on the exact Batch 42.75 ZIP. Confirm the 203-command CI Python inventory, all static source-contract stages, Kotlin/KSP compilation, lint, full JVM suite, instrumentation Kotlin stdlib/DEX packaging gate, Android 15 connected Room/Compose suite, debug APK and conditional signed-release gate. Download the connected-test report artifact from that same workflow run and inspect it with `python3 tools/inspect_v35_android_test_reports.py StudyForge-android-connected-test-reports.zip`; then manually inspect every failure and compare XML test identities with the handoff baseline. Record exact ZIP SHA-256, commit SHA, workflow run ID, artifact IDs and separate JVM/connected test totals in `docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md`. Do not claim V3.5 acceptance while any required gate or evidence is missing. Physical-device acceptance remains deferred until V3.10.

## Documentation rules — keep the ZIP clean

The root contains the active documents only. Do not create a separate top-level Markdown note, build report, or `.log` file for each batch. Append a concise durable entry to `DEVELOPMENT_LOG.md`, actual verification results and explicit unrun gates to `BUILD_STATUS.md`, and current remaining work to `ROADMAP.md` / `IMPLEMENTATION_STATUS.md`. Update `CHANGELOG.md` only for release-level changes. Older batch notes and reports are consolidated in `docs/archive/LEGACY_BATCH_RECORDS.md`; supporting checklists/audits are in `docs/reference/`. Raw command logs are temporary and should not be packaged unless needed to investigate an active failure.

## Read before editing

Read this handoff, `PROJECT_PLAN.md`, `VERSION_3_DELIVERY_PLAN.md`, `ROADMAP.md`, `IMPLEMENTATION_STATUS.md`, `BUILD_STATUS.md`, and `DEVELOPMENT_LOG.md`. Read `TESTING_STRATEGY.md` and `TOOLING.md` before choosing expensive verification. Consult the historical archive only when an older implementation detail is needed.


## Batch 41.70 — Mega Batch 2 closure

Batch 41.70 closes the three-update Mega Batch 2 commitment. It adds a CI-wired 42-check closure verifier that confirms the key scalability regression scripts exist and are executed by Android CI, complete-table backup reads remain within the snapshot boundary, Study Log history stays complete/screen-scoped/virtualized/deterministic, and protected app/schema/blueprint invariants remain unchanged. It also fixes a stale backup-restore verifier expectation: link validation now correctly expects a bounded ID-only lookup for IDs referenced by the incoming backup, rather than the removed full question-ID scan. The corrected verifier passes 15/15.

A Study Log database-pagination implementation contract is documented at `docs/reference/STUDY_LOG_DATABASE_PAGINATION_DESIGN.md`. Pagination itself is deliberately not partially implemented: all-history search/filter, incident investigation, insights, unread counts, bulk-action scopes and exports must first be migrated to database-backed equivalents. No `LIMIT` or retention cap may truncate history.

Batch 41.70 verification: closure 42/42; remaining full-scan budget 24/24; backup snapshot 13/13; full-table/Study Log 23/23; bounded ID sets 15/15; tag keyset batching 13/13; bulk Question Pack/tag writes 14/14; bulk Library edits 15/15; unused unbounded DAO API 20/20; bounded load contract 11/11; Library tag counts 8/8; root observer budget 6/6; screen-scoped observers 18/18; Numerical Practice projection 12/12; backup restore batching 15/15; backup restore projection/version batching 16/16; Python compileall passed. `StudyForge_Plan.txt` checksum is unchanged. Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution, and physical-device testing were not run.

Mega Batch 2 is complete as a source/static-hardening workstream, not as Android-accepted or release-ready. V3.5 remains the next strategic Android verification checkpoint; V3.9 remains the later regression checkpoint; physical-device acceptance remains V3.10. V3 acceptance remains open and V4 remains planning-only.


## Follow-up maintenance — Termux updater synchronization

- Added a complete root-level `update.sh` replacement for copying to `~/update.sh`. It validates ZIP integrity and archive paths before touching the project, stages extraction in a temporary directory, removes stale root-level Markdown files not present in the incoming ZIP, preserves the signing key, `.git`, `.github` and other local files, retains the existing `app/src` replacement behavior, marks the ZIP `.used`, and invokes the existing `~/ship.sh` with the supplied commit message.
- `ship.sh` is intentionally unchanged. The update script does not delete historical entries from `DEVELOPMENT_LOG.md`; it only removes separate obsolete root-level Markdown files absent from the current ZIP.
- Validation: Bash syntax and isolated synchronization simulation passed. Android build/runtime gates were not run.

## Batch 42.70 — Image Occlusion observer verifier correction

The standalone Image Occlusion destination is tab 8 and the production collections observer already includes `selectedTab == 8`. The supplied CI failure was caused by a stale exact-string assertion in `tools/verify_v32_screen_scoped_reference_observers.py`, which still expected only tabs 1–3 or an open editor. The verifier now explicitly requires tab 8 and checks the standalone destination mapping. Focused observer, Image Occlusion geometry/accessibility, format-routing, Kotlin compile-regression source checks, CI command inventory and Python compileall passed. A broad sweep of all 202 CI Python commands exceeded the local execution time limit; do not claim it passed. Android build/lint/JUnit/instrumentation/APK/device checks remain for GitHub Actions.

- Corrected CSV boundary fixture: `testdata/V3_10_CSV_Validation_Limits.csv` includes exactly 100,000 and 100,001 character prompt cases plus a Numerical row that must now be rejected.
