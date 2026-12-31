### 2026-12-31 — archive-identity scan scope did not match CI (Batch 43.10)
- **Symptom:** Batch 43.09 local guard passed, but Actions still failed the archive-independence check.
- **Correction:** derive the scan set from actual workflow-invoked Python verifier commands, deduplicate resolved paths, and print exact offenders.
- **Prevention:** static policy scans must use the same authoritative execution inventory as CI; broad filename globs can create local/CI scope mismatch.
- **Verification boundary:** local static checks only; exact-source Actions run is still required.

### 2026-12-31 — archive-independence guard scanned itself (Batch 43.09)
- **Symptom:** CI architecture verification failed 11/12 at “source verifiers do not depend on ZIP/archive identity or delivery filenames,” even though delivery-name coupling had been removed from the other verifiers.
- **Root cause:** the guard scanned every `verify_*.py`, including its own source file. Its own forbidden-marker definitions matched the patterns it was searching for.
- **Correction:** exclude only `verify_ci_verification_architecture.py` itself from the production-source scan. Keep every other verifier in scope and add synthetic positive/negative probes to prove stale ZIP identity and hardcoded delivery filenames are still detected.
- **Prevention:** a source scanner must not scan its own implementation as if it were a target file when its implementation necessarily contains the detection patterns. Explicitly test both self-exclusion and detection of a synthetic bad target.
- **Verification boundary:** this was a static CI guard failure before Gradle. It says nothing about Android compilation, connected tests, APK assembly or signing.

### 2026-12-31 — historical CI regression guard depended on current ZIP filename (Batch 43.08)
- **Symptom:** a source-only CI guard failed after each cumulative ZIP rename/version bump, even when the retry implementation was unchanged.
- **Root cause:** the Batch 43.05 retry regression verifier hardcoded its historical ZIP filename and compared it with the current handoff. The current-handoff verifier separately duplicated the latest ZIP filename.
- **Permanent correction:** source verifiers must validate source contracts and protected project invariants, never delivery archive names. The current-handoff verifier derives its batch marker from the handoff heading rather than duplicating a batch constant. ZIP structure and checksums belong to the packaging/manifest verification step. The CI architecture verifier rejects archive-name coupling in source guards.
- **Related stale guard found during full inventory:** `verify_v2_source_integrity.py` still required the removed forced DEX rebuild. It now verifies the retained connected Android runtime gate and ensures the redundant diagnostic stays removed.
- **Related workflow correction:** invoke each Python verifier as a separate shell command in a block scalar; never put a second script path on a continuation line after a single-line `run:` command.
- **Prevention:** new source guards must not inspect `Current source ZIP`, hardcode archive filenames, or compare ZIP identity. Keep actual application version/schema/signing checks authoritative and independent.
- **Verification boundary:** local static checks only until GitHub Actions validates this exact source.

### 2026-12-30 — optional-content retry timeout lacked a failing-stage identity (Batch 43.05)
- **Evidence:** Actions run checked out `977127e494e22f8a3172dbc77b9784070563a6da`; 116/117 Android 15 connected tests passed. The optional-content retry test failed with a generic 10-second `ComposeTimeoutException`. The supplied log archive did not include the XML report or a stack frame identifying which wait failed.
- **Confirmed issue:** the test had several sequential `waitUntil` calls without stage labels or a semantics snapshot. This is a test-diagnostics defect. The log does not establish a production retry UI defect.
- **Correction:** exercise the base Flashcard answer while optional content is pending; capture the expected `LOAD_ERROR`; name each asynchronous stage; and include loader attempts, failure state and recursive semantics in timeout diagnostics. Preserve the strict retry-success and exactly-two-attempt assertions.
- **Prevention:** multi-stage asynchronous Compose tests must report the exact failed stage and relevant semantics. Do not change production UI or relax outcome assertions until a stage-specific failure establishes the cause.
- **Verification boundary:** static source guards are not Android runtime evidence. Require a fresh exact-source emulator run before closing this issue.

### 2026-12-30 — stale CI acceptance assertions blocked Batch 43.04
- **Evidence:** Actions run `52794650073`, checkout `e6e4db6e2783ea9b6d86f395497e4f259a2c165e`; V3.9 guard passed 36/36 while the final V3 acceptance verifier failed 2/179.
- **Root causes:** current cumulative ZIP metadata was still pinned to Batch 42.86; a historical optional-content retry assertion still expected the old message-based wait instead of the current deterministic `CompletableDeferred` loader handshake.
- **Correction:** synchronize the verifier's exact batch/ZIP identity and assert loader-start signal, controlled failure release, successful retry cleanup and exactly two attempts. Add a focused CI regression guard for both contracts.
- **Prevention:** when tests evolve, update historical source guards to validate the current behavior while retaining historical chronology. Do not assert incidental UI text when a deterministic state transition is the actual contract.
- **Verification boundary:** local static validation only until CI reruns the exact Batch 43.04 ZIP.

### 2026-12-30 — optional-content retry UI test raced its asynchronous loader (Batch 43.03)
- **Evidence:** CI run `52779969655`, checkout commit `a2b55d779cbc95054238992e2c05022acec92ac6`; JVM tests and lint passed, but one of 117 Android connected tests timed out after 10 seconds in `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry`.
- **Root cause of test nondeterminism:** the test launched an asynchronous content read that immediately threw, then polled Compose semantics for the error card. It did not synchronize the first loader attempt with the test, so emulator scheduling could leave the test waiting without a controlled failure handoff. The log establishes the timeout, not a separate production rendering defect.
- **Correction:** gate the first loader attempt with `CompletableDeferred`; wait until the loader has started, explicitly release the expected failure, then wait for the stable `study-question-content-retry` test tag before tapping retry. This preserves the intended two-attempt success assertion.
- **Prevention:** asynchronous UI tests must coordinate loader start/completion with deferreds or equivalent deterministic signals, not rely only on arbitrary timing and long text matching.
- **Verification boundary:** Batch 43.03 contains a test-only determinism change. CI rerun is required to establish that the connected test passes.

### 2026-12-30 — Batch 43.01 CSV Numerical rejection test used a literal `\\n` (Batch 43.02)
- **Evidence:** CI run `52774880669`, checkout commit `fb2e212df5c6428989b1de882121560c93930bf6`; `:app:lintDebug` passed, but `:app:testDebugUnitTest` had 381 tests with one failure at `QuestionInterchangeTest.kt:251`.
- **Root cause:** `csvPreviewRejectsNumericalBecauseItCannotCarryTemplateBlocks` passed a Kotlin string containing the two literal characters `\\` and `n`, so the CSV parser saw one header record instead of a header plus a Numerical row. The preview therefore produced no row-level issue; the production rejection branch was not exercised.
- **Correction:** Use an actual Kotlin newline escape (`\\n` in source) between the header and Numerical row. Keep assertions on empty valid rows and the explicit `numerical_template`/`.sfq.json` diagnostic.
- **Prevention:** For delimited-import tests, assert parsed record count or include a direct parser assertion before checking semantic validation. Distinguish a source escape from a literal backslash sequence.
- **Verification boundary:** Batch 43.02 includes the test-fixture correction; CI must rerun the exact ZIP to prove the JVM suite passes.

### 2026-12-30 — CSV/Anki interchange could silently lose Numerical templates (Batch 43.01)
- **Symptom:** CSV preview accepted the `Numerical` type, while the interchange row schema had no content-block field. CSV and Anki exports could also flatten a Numerical question to prompt/answer text, dropping its executable template.
- **Confirmed cause:** `QuestionInterchange.Row` stores only portable scalar fields; `previewDelimited` admitted `Numerical` without a `numerical_template` block, and both export paths excluded Image Occlusion but not Numerical.
- **Correction:** CSV preview now rejects Numerical rows with an explicit instruction to use `.sfq.json` or a full JSON backup. CSV and Anki TSV exports omit Numerical questions rather than producing lossy records. Added JVM regression tests for rejection and export omission.
- **Prevention:** Any question format whose meaning depends on rich content blocks or structured child records must be excluded from flat interchange unless the format has a lossless, versioned serialization contract. Test both import and export boundaries.
- **Verification boundary:** Source patch and test additions are delivered; Android/JVM execution still requires CI on the exact Batch 43.01 ZIP.

### 2026-12-29 — handoff ZIP guard compared a batch label instead of the filename (Batch 42.84)
- **Symptom:** Actions run `52593057104`, checkout `21f86b66f2939c57fb34bdd1853322350558eddd`, failed `verify_current_handoff_consistency.py` at `handoff names current cumulative ZIP` (178/179).
- **Confirmed cause:** the verifier built an expected string using the batch label, while `HANDOFF_FOR_NEW_CHAT.md` correctly stores the actual cumulative ZIP filename in Markdown backticks.
- **Correction:** compare the exact concrete ZIP filename, including the Markdown formatting, and keep the current batch constant synchronized.
- **Prevention:** whenever a guard validates a documented filename, compare against the actual filename representation; do not substitute a release/batch label. Add a positive and negative fixture for the field format.
- **Verification boundary:** the run stopped before Android Gradle stages. No connected-test, Room benchmark, APK or signing result can be inferred.

### 2026-12-29 — legacy V3 acceptance guard rejected collector-based instrumentation wiring (Batch 42.81)
- **Symptom:** Actions run `52534457533`, checkout `503f13c59babbeb67508de534e127871a0ccad50`, failed `verify_v3_final_acceptance.py` at “CI includes Android lint, JUnit and emulator instrumentation” (10/11).
- **Confirmed cause:** the old guard required `:app:connectedDebugAndroidTest` to appear literally in workflow YAML. The current workflow delegates that Gradle task to `tools/run_v39_connected_tests_and_collect.py`; the workflow-to-collector-to-Gradle chain is valid.
- **Correction:** make the legacy guard validate lint/JUnit in workflow YAML and connected instrumentation in the referenced collector. Add a V3.9 regression assertion for this exact contract.
- **Prevention:** when CI moves a task behind a helper/collector, update every legacy verifier to validate the complete invocation chain, not the old literal location. Inventory all guards that parse workflow YAML after orchestration changes.
- **Verification boundary:** this failure occurred before Gradle. No Android runtime or APK result can be inferred from the run.

### 2026-12-29 — V3.5 evidence guard checked historical batch in the wrong plan file (Batch 42.80)
- **Symptom:** The supplied Actions log checked out commit `43e2491cd51e278435353b69b57d0241cdb8da95`. `verify_v35_report_inspector.py` passed 8/8, but `verify_v35_integration_completion.py` failed 11/12 at “handoff preserves Batch 42.76 as prior V3.5 evidence”.
- **Confirmed cause:** The guard loaded `PROJECT_PLAN.md` and expected the historical heading `V3.2 Batch 42.78` there. The historical per-batch record is correctly maintained in `VERSION_3_DELIVERY_PLAN.md`; `PROJECT_PLAN.md` is the current master plan and does not contain that historical heading. This was a verifier/document-location mismatch, not missing V3.5 evidence.
- **Correction:** Batch 42.80 checks Batch 42.78 in the handoff and the Batch 42.79 historical heading in `VERSION_3_DELIVERY_PLAN.md`, while separately requiring Batch 42.76 in the handoff and V3.5 evidence record.
- **Prevention:** A historical evidence guard must inspect the authoritative chronological history file, not assume the current master plan contains every batch heading. Add a negative regression check or source contract for the selected document path.
- **Verification boundary:** The log shows the source guard failed before any Gradle result; no Android connected tests, benchmark JSON or APK outputs were produced in that run.

### 2026-12-29 — Image Occlusion submit semantics click did not transition to feedback (Batch 42.74)
- **Symptom:** Batch 42.73's current GitHub Actions log ran 116 Android 15 tests with 115 passing. The Image Occlusion Practice test entered both labels, invoked `performClick()` on `image-occlusion-check-labels`, but timed out waiting for `image-occlusion-feedback-count`; the final semantics snapshot still contained editable fields and the Check labels button.
- **Evidence quality:** The separately uploaded connected-test report ZIP is stale relative to the workflow log. Its XML timestamp is 08:43:03Z and logcat is around 08:42Z; the workflow log began at 08:55:19Z and connected tests ran around 09:00Z. Its older Study Options trigger failure must not be conflated with this run.
- **Diagnosis:** The current log establishes that the semantics click did not produce the expected visible state transition in this instrumentation path. It does not establish a production grading defect. Batch 42.73's parent-Column correction allowed this run to progress beyond the menu and into answer entry; the prior test-host mismatch hypothesis was incomplete.
- **Correction:** Batch 42.74 requires the test to assert the Check labels Button is clickable and enabled, scroll it into the visible review viewport, and dispatch a real pointer tap. The strict feedback and per-region grading assertions remain. This is a focused test-interaction correction, not an assertion relaxation.
- **Prevention:** For controls below focused text fields in a scrollable screen, bring the actual button into view before simulating a user tap. Keep the expected state transition and downstream grading assertions; do not replace them with a click-only success check.
- **Verification boundary:** `verify_study_format_rendering.py` passes 58/58 locally. Exact Batch 42.74 Android 15 CI must confirm the interaction. Do not claim runtime closure until the matching XML from that same workflow run passes.

### 2026-12-29 — Image Occlusion pointer test mounted StudyScreen without its production parent layout (Batch 42.73)
- **Symptom:** Batch 42.72 built the app and instrumentation APKs and ran 116 Android 15 connected tests; 115 passed. `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` found the Study options trigger but its pointer tap left it `Collapsed`.
- **Evidence:** The production host in `StudyForgeApp.kt` places the selected screen inside `Column(Modifier.fillMaxSize())`. The shared `renderReviewQuestion` test helper instead mounted `StudyScreen` directly as the `MaterialTheme` root. `StudyScreen` emits its top options `Row` and a subsequent full-size review `Column` as sibling layout nodes. The test therefore did not reproduce the production parent layout; root siblings could overlap and the later full-size review content could intercept a pointer tap on the earlier options row. The direct Numerical Practice StudyScreen test had the same host mismatch.
- **Correction:** Batch 42.73 wraps both direct StudyScreen instrumentation mounts in the same full-size parent `Column` used by the production app. It retains the real pointer tap, Expanded-state checkpoint, popup/container/item checks, Practice notice, answer submission and per-region grading assertions. The test was not weakened and no production menu behavior was changed.
- **Prevention:** Compose screen tests must reproduce the production parent layout and constraints, not just invoke the screen composable in isolation. When pointer input fails but semantics are present, compare the test host tree and production host tree (including parent layout and overlay order) before changing callbacks or relaxing assertions.
- **Verification boundary:** Source-level checks can verify that both test mounts use the production parent layout. The fix still requires a fresh Android 15 connected-test run; do not claim runtime closure until the failing test passes in CI.

### 2026-12-23 — Study options trigger remained Collapsed after unmerged-tree semantics click
- **Symptom:** Batch 42.67 CI ran 114 Android 15 connected tests; 113 passed and the Image Occlusion Practice test again timed out at the Study options trigger Expanded-state checkpoint. The all-roots snapshot still showed `StateDescription=Collapsed`; popup and Practice-item waits were not reached.
- **Root cause:** **Not established.** The unmerged-tree selector did not resolve the failure. The report does not establish whether Compose semantics dispatch, pointer hit-testing, callback execution, or state lifecycle is responsible.
- **Batch 42.68 diagnostic:** Keep the unmerged tagged trigger and click-action assertion, but use `performTouchInput { click() }` to dispatch a pointer tap. Keep the Expanded-state, popup, item and grading assertions. This is a test-interaction diagnostic, not a production fix claim.
- **Prevention:** Do not treat `assertHasClickAction()` plus `performClick()` as proof that a user-equivalent tap reached the intended control. When the state remains unchanged, preserve all outcome assertions and test pointer input before modifying production behavior.
- **Evidence:** Uploaded `StudyForge-full-log.txt`, workflow run `51166852321`, commit `706c1395e8932f8c9e4548368e05b18a845bc502`, Android 15 connected tests 113/114; failure at `study-options trigger expanded state`.

### 2026-12-23 — Study options trigger remained Collapsed after unmerged-tree semantics click
- **Symptom:** Batch 42.67 CI ran 114 Android 15 connected tests; 113 passed and the Image Occlusion Practice test again timed out at the Study options trigger Expanded-state checkpoint. The all-roots snapshot still showed `StateDescription=Collapsed`; popup and Practice-item waits were not reached.
- **Root cause:** **Not established.** The unmerged-tree selector did not resolve the failure. The report does not establish whether Compose semantics dispatch, pointer hit-testing, callback execution, or state lifecycle is responsible.
- **Batch 42.68 diagnostic:** Keep the unmerged tagged trigger and click-action assertion, but use `performTouchInput { click() }` to dispatch a pointer tap. Keep the Expanded-state, popup, item and grading assertions. This is a test-interaction diagnostic, not a production fix claim.
- **Prevention:** Do not treat `assertHasClickAction()` plus `performClick()` as proof that a user-equivalent tap reached the intended control. When the state remains unchanged, preserve all outcome assertions and test pointer input before modifying production behavior.
- **Evidence:** Uploaded `StudyForge-full-log.txt`, workflow run `51166852321`, commit `706c1395e8932f8c9e4548368e05b18a845bc502`, Android 15 connected tests 113/114; failure at `study-options trigger expanded state`.

### 2026-12-23 — Study options trigger remained Collapsed after a merged-tree test click
- **Symptom:** Batch 42.66 Android 15 CI ran 114 connected tests; 113 passed and `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` failed while waiting for the Study options trigger's Expanded state. Its semantics snapshot still reported `StateDescription=Collapsed`; popup and Practice-item waits were not reached.
- **Root cause:** **Not established.** The report does not prove whether the default merged-tree selector dispatched the click to the intended IconButton, whether a state update was immediately reverted, or whether another Compose lifecycle issue occurred.
- **Batch 42.67 experiment:** Select the tagged IconButton with `useUnmergedTree = true`, matching the unmerged-tree strategy already used for popup and Practice-item nodes. Keep the click-action assertion and all state/popup/item waits. This is a focused test-selector experiment, not a production fix claim.
- **Prevention:** When a Compose control's tagged clickable parent is being tested alongside unmerged popup descendants, select the trigger explicitly in the unmerged tree and retain a separate state-transition assertion. Do not infer a production callback defect from a failed semantics selector.
- **Evidence:** Batch 42.66 CI log `StudyForge-full-log(6).txt`, Android 15 `:app:connectedDebugAndroidTest`, 113/114 passed; failure at `study-options trigger expanded state`.

### 2026-12-23 — Practice-item click verifier rejected valid unmerged-tree argument

- **Symptom:** The CI-wired Image Occlusion feedback source verifier reported 20/21 checks even though the Practice menu item was selected through a tagged `performClick()` call.
- **Confirmed cause:** The verifier searched for the exact no-argument spelling `onNodeWithTag("study-mode-option-Practice").performClick()`, while the current Compose test correctly supplies `useUnmergedTree = true` to access the popup item.
- **Fix:** Make the verifier accept the optional named `useUnmergedTree = true` argument while still requiring the exact Practice tag and `performClick()` action.
- **Prevention:** For Compose test source contracts, match optional named arguments structurally or with a narrowly scoped regex; do not require a call to end immediately after its first argument when supported overloads permit more arguments.
- **Evidence:** Batch 42.65 CI passed the 165/165 handoff checks, then failed this single source check before Gradle/Android tests.

# StudyForge — Common Bugs and Prevention Rules

**Purpose:** A persistent regression-prevention guide for every future StudyForge change. Read this file together with `HANDOFF_FOR_NEW_CHAT.md` before editing code, tests, CI verifiers, or project documentation. Add a dated entry whenever a new bug is confirmed. Do not record guesses as confirmed bugs.

This document supplements the authoritative product plan and the detailed historical evidence. It does not override `StudyForge_Plan.txt`, protected invariants, acceptance requirements, or actual source/test behavior.

## Rules before making a change

1. **Inspect the exact current source and exact failure evidence.** Identify the ZIP/commit, workflow run, failing task, test name, assertion, stack trace and available Compose semantics/log snapshot. Never diagnose from a filename, old summary, or a previous batch's result alone.
2. **Separate test defects from production defects.** A failing UI test is not proof of a production bug. Reproduce the user-visible path and inspect the fixture, selected mode/filter, async state and target semantics before changing production code.
3. **Do not weaken assertions to make CI green.** Preserve meaningful outcome checks: submitted response, grading, expected answer, persistence, retry result and relevant state. Fix the selector, fixture, synchronization or implementation that is actually wrong.
4. **Treat Compose UI as asynchronous and semantics-aware.** Wait for the state that makes the next action valid. Do not assume a parent screen being visible means a popup, snackbar, dialog, lazy item or optional-content result is ready.
5. **Keep test fixtures aligned with the real query path.** Check active mode, queue/filter parameters, IDs, seeded records and expected counts. A fixture that only serves `DueNew` cannot validate a path querying `All`.
6. **Prefer stable semantics/test tags for interactive controls.** Text may be decorated, localized, truncated, merged with parent semantics, or not be the clickable node. Target the actual clickable control with a stable tag and use merged/unmerged semantics intentionally.
7. **Make source verifiers describe valid source behavior, not brittle spelling.** A verifier must tolerate semantically equivalent valid code (for example, scroll modifiers in a Compose interaction, visibility modifiers, or internal declarations where valid). When production/test code intentionally changes, update the existing verifier's contract rather than adding duplicate CI commands.
8. **Wait for the specific asynchronous outcome.** For loading/retry flows, wait for the explicit success/failure state before asserting its dependent UI. Do not use arbitrary sleeps as the default synchronization strategy.
9. **Distinguish evidence levels.** Static source checks, Python verifiers, Kotlin compilation, JVM tests, Room/Compose instrumentation, APK/DEX checks, emulator tests and physical-device acceptance are separate gates. Never report a later gate as passed based on an earlier one.
10. **Preserve protected project invariants.** Before and after changes, verify app identity/version, Room and backup schemas, migration compatibility, signing/package identity, offline-first behavior, FSRS/scheduling, original plan checksum and any batch-specific protected contract. Do not modify them incidentally.
11. **Avoid documentation drift.** Update current baseline markers when a new batch becomes current. Historical batch entries may retain their old version numbers and results. Regenerate `SHA256SUMS.txt` after all file changes.
12. **Keep the repository free of run artifacts.** Do not commit downloaded workflow ZIPs, raw logs, APKs, build outputs, caches, temporary files or duplicate project ZIPs. Summarize durable findings in the existing status/log documents and this guide.

## Confirmed recurring bug patterns

### 1. Compose selectors that target visible text instead of the clickable control

- **Observed:** Image Occlusion submission used a child text selector (`Check labels`) even though the clickable action was a Button with the stable tag `image-occlusion-check-labels`. A child-text click could leave the action visible and never invoke the Button.
- **Prevention:** Click the actual tagged Button node. Assert it is enabled before clicking and verify the resulting feedback, not merely that the control exists.
- **Evidence:** V3.2 Batches 42.53–42.54; `StudyQuestionFormatRenderingTest.kt`; `tools/verify_study_format_rendering.py`.

### 2. Compose menu selection can fail because the popup is not ready or labels are decorated

- **Observed:** The Practice menu item was selected using a brittle text assumption. The selected item can include a checkmark prefix, and a test that does not establish popup visibility can time out before item lookup.
- **Prevention:** Open the real menu, wait for a visible popup-specific heading/state, then locate the item by a stable tag such as `study-mode-option-Practice`. Keep a separate diagnostic wait for popup opening and item availability.
- **Evidence:** V3.2 Batches 42.53, 42.55 and 42.56; `StudyQuestionFormatRenderingTest.kt`.

### 3. Test fixtures can disagree with the active Study mode or filter

- **Observed:** A test named for Practice mode inherited the default Due mode, and its fake queue returned a question only for `DueNew`, while Practice queried `All`. The test therefore did not exercise the intended path.
- **Prevention:** Explicitly select the intended mode through the UI and make fake repositories return the fixture for the exact query/filter values used by that mode. Assert the mode indicator before interacting with the question.
- **Evidence:** V3.2 Batch 42.53; Image Occlusion Practice interaction test.

### 4. Tests can assert asynchronous UI too early

- **Observed:** The optional-rich-content retry test asserted the retry card as soon as the base question appeared. Base-question readiness occurs before optional-content loading necessarily emits its failure notice.
- **Prevention:** Wait for the explicit failure notice (or success/loading terminal state) before asserting the dependent Retry UI. Keep the base question and optional-content state as separate assertions.
- **Evidence:** V3.2 Batch 42.56; `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry`.

### 5. Static source verifiers can become stale after a valid interaction refactor

- **Observed:** A verifier continued searching for the old `Check labels` text after the Compose test correctly moved to a stable Button tag. Other historical verifier failures also rejected valid scroll-then-click chains or valid declaration visibility.
- **Prevention:** When source is intentionally refactored, inspect whether the verifier is checking behavior or merely a former spelling. Update the existing verifier to accept the valid contract; retain meaningful checks and do not bypass the verifier.
- **Evidence:** V3.2 Batches 42.14–42.16, 42.19–42.21 and 42.54; relevant `tools/verify_*.py` history.

### 6. Passing static checks must not be described as passing Android runtime tests

- **Observed:** Multiple batches passed source verifiers while Android compilation/emulator execution remained pending. A previous batch's connected-test result does not certify a later ZIP.
- **Prevention:** Tie every result to the exact ZIP checksum/commit and workflow run. Report each gate separately and state explicitly when a test has not run. Require the exact current batch's CI run before claiming its connected tests pass.
- **Evidence:** V3.2 Batch 42.56 and `docs/reference/CI_VERIFICATION_ARCHITECTURE.md`.

## New confirmed bug entries

### 2026-12-23 — current-source consistency verifier retained stale batch and selector assumptions
- **Symptom:** Batch 42.64 GitHub Actions stopped in `verify_current_handoff_consistency.py` with 160/165 checks. Five checks rejected the current source: implementation heading date, roadmap current-focus heading, Practice selector semantics, historical popup-heading evidence location/current actionable selector, and development-log heading.
- **Root cause:** The verifier still hard-coded Batch 42.62 as current and assumed older merged-tree selector syntax. It also searched for a historical popup-heading diagnosis in the handoff after that evidence had been moved to this bug log. These were stale verifier/documentation contracts, not five application defects.
- **Fix:** Batch 42.65 updates the current-batch and date expectations, validates the current unmerged-tree Practice item query/click, and checks the historical disabled-heading checkpoint in `COMMON_BUGS.md`. The verifier now passes 165/165 locally.
- **Prevention:** Current-source guards must derive their expected batch/date from the canonical current handoff marker or be updated atomically with every batch. Historical checks must target the document that actually owns the evidence. Selector checks must assert the intended stable tag and semantics-tree mode without requiring obsolete API syntax.
- **Evidence:** Batch 42.64 `StudyForge-full-log(4).txt`, static verifier result 160/165; Batch 42.65 `tools/verify_current_handoff_consistency.py` 165/165.


Add entries below using this format:

```text
### YYYY-MM-DD — Short bug title
- **Symptom:** What failed, with exact test/task or user-visible behavior.
- **Root cause:** Confirmed cause only; write “not yet established” if unknown.
- **Fix:** What changed and where.
- **Prevention:** The rule future changes must follow.
- **Evidence:** Exact batch, workflow run, test/verifier and result.
```

Do not delete older confirmed entries merely because a later batch fixes them. Mark a pattern as superseded only when its prevention rule genuinely changes.

### 2026-12-19 — Compose timeout did not identify which UI wait failed
- **Symptom:** GitHub Actions reported `ComposeTimeoutException: Condition still not satisfied after 5000 ms` for `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, but the build log did not identify which of several sequential `waitUntil` calls timed out. The run completed 114 connected tests with 113 passed and 1 failed.
- **Root cause:** The test used multiple raw five-second Compose waits without stage-specific failure messages or a semantics snapshot on the pre-submission waits. The underlying UI/runtime cause of the timeout is **not yet established**; this is a confirmed test-diagnostics gap, not proof of a production defect.
- **Fix:** Batch 42.58 wraps the popup-heading, tagged Practice-item and Practice-notice waits in a named stage helper that reports a recursively collected unmerged semantics snapshot on timeout. The existing post-submit feedback diagnostics and strict grading assertions remain.
- **Prevention:** Every multi-stage Compose UI test must name asynchronous wait stages and include relevant semantics in timeout failures. Do not change production behavior or relax assertions until the stage and actual UI state are known.
- **Evidence:** `logs_136155975396.zip`, `0_build.txt`, `:app:connectedDebugAndroidTest`; `StudyQuestionFormatRenderingTest.imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`; V3.2 Batch 42.58.


### 2026-12-19 — Disabled popup heading is an unreliable Compose test checkpoint
- **Symptom:** Batch 42.58 failed `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` at the `Study mode popup heading` wait. The captured main-root semantics contained the `Open study options` trigger but did not show popup content.
- **Root cause:** The test used the disabled, presentation-only `Study mode` heading as its popup-open checkpoint. The evidence confirms that this selector did not resolve; it does **not** establish whether the popup itself failed to open, because the old diagnostic snapshot inspected only the main semantics root and omitted the separate `DropdownMenu` popup root.
- **Fix:** Batch 42.59 removes the heading-text checkpoint and waits directly for the actionable, stable `study-mode-option-Practice` tag. Timeout diagnostics now collect every Compose semantics root, including popup roots.
- **Prevention:** For Compose popups, synchronize on the actionable tagged item rather than a disabled heading or decorative label. When diagnosing popup failures, capture all semantics roots, not only `onRoot()`. Preserve the subsequent Practice notice and strict grading assertions.
- **Evidence:** Batch 42.58 connected-test report `TEST-emulator-5554 - 15-_app-.xml` and `logcat-com.studyforge.app.ui.StudyQuestionFormatRenderingTest-imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback.txt`; Batch 42.59 source change. The underlying production popup behavior remains unconfirmed until a fresh emulator run.

### 2026-12-20 — Compose test-rule member imported as a nonexistent top-level symbol
- **Symptom:** Batch 42.59 failed at `:app:compileDebugAndroidTestKotlin` before emulator execution. Kotlin reported `Unresolved reference 'onAllNodes'` at line 17 of `StudyQuestionFormatRenderingTest.kt`.
- **Root cause:** `onAllNodes` is invoked as a member of the Compose test rule (`composeRule.onAllNodes(...)`) in this Compose UI-test API, but Batch 42.59 also added an invalid top-level import for it. The import cannot be resolved even though the rule-member call is valid.
- **Fix:** Batch 42.60 removes only `import androidx.compose.ui.test.onAllNodes`; it preserves `composeRule.onAllNodes(isRoot(), useUnmergedTree = true)` and all popup-root diagnostics. The existing format-rendering verifier now explicitly rejects reintroducing that invalid import.
- **Prevention:** Before adding Compose test imports, verify whether an API is a top-level extension/function or a member exposed by `ComposeTestRule`/`SemanticsNodeInteractionsProvider`. Do not import rule-member APIs as top-level symbols. Run Android-test Kotlin compilation, not just text-based source checks, before claiming a test-source fix is validated.
- **Evidence:** `logs_136515669687.zip`, `0_build.txt`, compiler diagnostic at `StudyQuestionFormatRenderingTest.kt:17:33`; task `:app:compileDebugAndroidTestKotlin`; Batch 42.59 source.

### 2026-12-20 — Study options trigger click and popup readiness were not independently verified
- **Symptom:** Batch 42.60 executed 114 Android 15 connected tests: 113 passed and 1 failed. `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` timed out waiting for `study-mode-option-Practice`. Its failure snapshot contained `ContentDescription=Open study options` and the question UI, but no popup item.
- **Root cause:** **Not yet established.** The evidence does not distinguish a missed trigger click, a popup that failed to expand, or popup semantics not being exposed to the item query. The test selected the trigger through the icon content description and waited directly for a menu child without independently asserting click semantics or popup-container visibility.
- **Fix:** Batch 42.61 adds non-visual test tags to the actual Study options `IconButton` and `DropdownMenu` container. The test targets the tagged button, asserts `assertHasClickAction()`, performs the click, waits for the popup container, then waits for the tagged Practice item.
- **Prevention:** For Compose menus, target the actual clickable parent with a stable test tag and assert click semantics. Synchronize separately on popup-container visibility and the required actionable child. Keep diagnostics stage-specific. Do not infer or change production menu behavior until the next runtime report identifies which stage fails.
- **Evidence:** `logs_136559381791.zip`, `0_build.txt`, `:app:connectedDebugAndroidTest`; 114 tests, 113 passed/1 failed; `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`; V3.2 Batches 42.60–42.61.



### 2026-12-21 — Ordered-mode Room test relied on generated timestamps for an ID tie-break
- **Symptom:** Batch 42.61 failed `StudyDatabaseRuntimeTest.studyQueueSnapshotAppliesPresetFiltersAndModeOrderingInDatabase`: expected `[sq-strong, sq-weak, sq-other]`, actual `[sq-weak, sq-strong, sq-other]`.
- **Root cause:** The production `Ordered` query sorts by subject, chapter, topic, `createdAt ASC`, then `id ASC`. The two fixture rows had the same subject/chapter/topic but used `QuestionEntity.createdAt` defaults (`System.currentTimeMillis()`), so their timestamps were not guaranteed to tie. The test expected the ID tie-break without establishing equal timestamps.
- **Fix:** Batch 42.62 sets `createdAt = 100L` explicitly on both `sq-weak` and `sq-strong`. The fixture now deliberately reaches the ID tie-break and expects `sq-strong` before `sq-weak`. Production SQL and queue behavior are unchanged.
- **Prevention:** Any test asserting a secondary or tertiary ordering key must explicitly set all preceding sort keys to equal values. Never rely on wall-clock defaults, insertion timing or same-millisecond execution to create a tie.
- **Evidence:** `logs_136842204728.zip`, `0_build.txt`, Android 15 `:app:connectedDebugAndroidTest`; failure at `studyQueueSnapshotAppliesPresetFiltersAndModeOrderingInDatabase`; expected `[sq-strong, sq-weak, sq-other]`, actual `[sq-weak, sq-strong, sq-other]`.


### 2026-12-21 — Popup trigger click action did not establish that expanded state reached Compose
- **Symptom:** Batch 42.61 failed `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` while waiting for `study-options popup container`. The trigger was present and had a click action, but the semantics snapshot contained no Popup container or Practice item.
- **Root cause:** **Not yet established.** `assertHasClickAction()` proves only that the node exposes a click action; it does not prove that `onClick` changed `studyOverflowExpanded` or that the state reached recomposition. The previous test checked Popup visibility without observing the state mutation independently.
- **Fix:** Batch 42.62 exposes a non-visual `StateDescription` (`Collapsed`/`Expanded`) on the existing trigger based on `studyOverflowExpanded`. The test now waits for `Expanded` before waiting for the Popup container and menu item. No user-facing behavior or menu selection logic was changed.
- **Prevention:** For state-driven Compose popups, verify the trigger callback's state transition independently from Popup visibility. A click action assertion alone is insufficient. Keep separate waits for trigger state, Popup presentation and actionable menu content; do not change production behavior until the failing boundary is established.
- **Evidence:** `logs_136842204728.zip`, `0_build.txt`, Android 15 `:app:connectedDebugAndroidTest`; 112/114 passed, 2 failed; `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback` timed out at `study-options popup container`.



### 2026-12-23 — Batch 42.62 disproved the prior Ordered-fixture timestamp diagnosis
- **Correction to the 2026-12-21 entry above:** Batch 42.62 explicitly assigned `createdAt = 100L` to both `sq-weak` and `sq-strong`, yet Android 15 CI still returned `[sq-weak, sq-strong, sq-other]` instead of `[sq-strong, sq-weak, sq-other]`. Therefore the earlier claim that unequal default timestamps were the confirmed root cause is disproved by the latest run and must not be treated as current truth.
- **Current root cause:** **Unknown.** The source SQL's final `q.id ASC` tie-break predicts `sq-strong` before `sq-weak` if both rows persist the same preceding sort values. Batch 42.63 adds Room read-back assertions for the two persisted `createdAt` and `subject` values before invoking the repository. The next runtime result will determine whether the discrepancy is already present in persisted data or occurs in the query/repository path.
- **Popup status:** The Expanded-state checkpoint passes, but the popup container remains absent in the reported semantics. Root cause remains unknown. Batch 42.63 queries popup container and Practice item tags in the unmerged semantics tree to rule out merged-tree selector hiding; this is a test-observation adjustment, not a claimed production fix.
- **Prevention:** Do not record a root cause from a plausible explanation alone. Separate entity persistence, SQL ordering, repository path and Compose popup rendering into independently observable boundaries. Keep both failures open until runtime evidence demonstrates the failing boundary.
- **Evidence:** Batch 42.62 Android 15 connected-test report, `logs_136842204728.zip`, 112/114 passed; Batch 42.63 adds focused read-back and unmerged-tree assertions. No Batch 42.63 Android runtime result is available yet.

### 7. Static source verifier can reject a valid call because of optional named arguments

- **Observed:** The Study options popup verifier required the literal token `onAllNodesWithTag("study-options-overflow-menu")`. The valid Compose test call includes `useUnmergedTree = true`, so the check failed despite the tag and call being present.
- **Root cause:** The verifier encoded an exact call spelling rather than validating the intended call contract and its named argument.
- **Fix:** Match the call prefix in the existing tag check, then separately require the intended unmerged-tree arguments for popup and Practice-item lookup/click.
- **Prevention:** For source contracts, distinguish required identifiers from optional/named arguments. Keep a dedicated assertion for any argument that is behaviorally important; do not weaken the contract to a bare substring.
- **Evidence:** V3.2 Batch 42.64; `tools/verify_study_format_rendering.py` (54/54 local checks).



### 2026-12-29 — V3.9 Android Room report collector parsed non-JSON output after 117/117 tests passed
- **Symptom:** Actions run `52539100937` completed all 117 Android 15 connected tests with zero failures, then the collector failed while parsing the app-private Room benchmark report: `Expecting value: line 1 column 1 (char 0)`.
- **Root cause established:** The collector treated a successful `adb exec-out run-as ... cat files/...` process as sufficient proof that it had read the intended report. It did not resolve or verify the app sandbox working directory, inspect the target file metadata, or include the returned byte prefix in the parse failure. The evidence establishes a non-JSON payload at the collector boundary; it does **not** establish whether the underlying cause was a wrong relative path, unexpected stdout, or report contents.
- **Correction in Batch 42.82:** Resolve the app-private data directory using `run-as ... pwd`, construct the report path from that returned absolute directory, inspect file metadata before reading, decode UTF-8 with optional BOM support, and include byte count/prefix diagnostics for malformed payloads. Dataset and exact-once export validation remain strict.
- **Prevention:** Never infer successful file retrieval from exit code alone. Resolve the sandbox path, verify target metadata and non-empty bytes, and preserve bounded raw diagnostics before JSON parsing. Do not relax schema or dataset validation to make a collector pass.
- **Evidence boundary:** Run `52539100937` proves 117/117 connected tests passed and report collection failed. The Batch 42.82 source fix requires a fresh exact-source Actions rerun; no new Android runtime result is claimed.


## V3.9 CI report collector: target app package unavailable after connected tests
- **Symptom:** `run-as: unknown package: com.studyforge.app` after `:app:connectedDebugAndroidTest` completed successfully.
- **Evidence:** Actions run `52544040201` completed 117/117 Android 15 tests, then failed while resolving the target app sandbox. The merged instrumentation manifest identifies `com.studyforge.app.test` as the test APK package. The log does not identify the exact cleanup action that made the target package unavailable.
- **Correction in Batch 42.83:** write the benchmark report through `InstrumentationRegistry.getInstrumentation().context`, explicitly configure `testApplicationId = "com.studyforge.app.test"`, and collect from that package with `run-as`. Print `pm list packages -3` output if the package cannot be resolved.
- **Prevention:** CI artifacts produced by instrumentation should be stored in a sandbox whose lifecycle matches the instrumentation APK, not assumed to remain in the target app sandbox after the connected-test task. Keep the package ID explicit and test the full write-to-collection path in CI.
- **Evidence boundary:** this is a source-level correction only until an exact Batch 42.83 run proves the test package remains accessible and the 10k/50k JSON validates.


## V3.9 instrumentation report must not depend on post-task APK sandbox

The connected-test runner can remove the instrumentation package before the collector runs, so `run-as com.studyforge.app.test` is not a reliable sole evidence channel. Emit compact benchmark JSON to a unique instrumentation output marker and capture it from the Gradle subprocess before falling back to private-file diagnostics. Ensure the instrumentation files directory exists before any file write.


### 2026-12-30 — instrumentation Context filesDir must not be a connected-test setup prerequisite
- **Symptom:** Android 15 connected tests repeatedly failed in `StudyDatabaseRuntimeTest.setUp()` with `Unable to create instrumentation report directory: /data/user/0/com.studyforge.app.test/files`; 15 tests aborted before their test bodies, and no benchmark marker was emitted.
- **Root cause:** The test harness assumed `InstrumentationRegistry.getInstrumentation().context.filesDir` could be created on every emulator/AGP combination. The observed Android 15 run disproved that assumption. The missing marker was downstream: the benchmark method never executed.
- **Correction in Batch 42.86:** Remove the instrumentation-context directory precondition and use the target-app `ApplicationProvider` Context for optional report-file writes while instrumentation is active. Keep compact Logcat/stdout marker capture as the primary CI evidence path. Try target and instrumentation package IDs only for the optional post-task fallback and print installed-package diagnostics if neither exists.
- **Prevention:** Do not let optional benchmark artifact storage abort unrelated Room regression tests. Prefer an app context already exercised by the test suite; make marker emission independent of private-file persistence. Keep the benchmark method's data validation strict and do not convert setup failures into passes.
- **Evidence:** `raw CI log/artifact (not bundled; see the retained review summary)`; `evidence/V3_9_instrumentation_setup_batch_42_86_review.md`. Exact ZIP-to-commit mapping remains unproven; a fresh exact-source Android 15 run is required.
