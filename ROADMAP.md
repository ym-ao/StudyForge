## Current focus — V3.10 Batch 43.10
## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

- Corrected the Batch 43.09 scan boundary after the supplied Actions log showed the archive-independence check still failing in CI despite a local 13/13 result.
- The guard now derives its target set from the 207 Python verifier commands actually registered in `.github/workflows/android-apk.yml`, deduplicates resolved paths, and excludes only its own implementation. Non-CI `verify_*.py` utilities are no longer accidentally included.
- Added actionable diagnostics listing every workflow-invoked verifier that contains a prohibited archive/delivery identity marker. Synthetic positive and negative probes remain in place.
- Local results: architecture 13/13; current-handoff consistency 179/179; CI inventory 4/4 (207 commands). These are static checks only. Exact Batch 43.10 GitHub Actions, Gradle, Android connected tests, APK assembly and signing remain unverified.
- Packaging is rebuilt and ZIP integrity/checksums are verified independently; the earlier Batch 43.10 delivery artifact was incomplete and must not be used.


## V3.10 Batch 43.09 — self-excluding archive-identity guard (2026-12-31)

- Repair the false positive in the archive-independence guard by excluding only its own file from the scan.
- Keep synthetic tests proving that other source verifiers containing stale archive identity still fail.
- Keep Android runtime validation pending the exact-source CI run.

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

## V3.10 Batch 43.05 — optional-content retry test diagnostics (2026-12-30)

- Latest supplied Actions log archive: `logs_142801156872.zip`, SHA-256 `d519cf9932fd4c2dd8692cc4ac57f27b387f6d81a35bc19cd1ad52054fe8004a`; preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`.
- CI run checked out commit `977127e494e22f8a3172dbc77b9784070563a6da`. Android 15 connected suite ran 117 tests: 116 passed, 1 failed in `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry` with a generic 10-second Compose timeout. The uploaded archive did not include the XML test report or a stack frame identifying which wait failed. Do not infer a production UI defect from this evidence.
- Updated the focused Compose regression to exercise the actual Flashcard answer while optional content is pending; capture the expected `LOAD_ERROR`; name each asynchronous checkpoint (loader start, failure recorded, retry affordance, second attempt, successful content); and include attempt/failure state plus a recursive semantics snapshot in timeout diagnostics.
- Preserved the controlled first-failure gate and strict success checks: the retry must load the supplemental block, remove the retry affordance, preserve the revealed answer, and result in exactly two loader attempts.
- Added `verify_batch_43_05_retry_diagnostics.py` and registered it in CI. Updated the current-handoff verifier and Batch 43.04 regression guard for the new test contract and exact Batch 43.05 ZIP identity.
- No production StudyScreen change was made: the available log does not establish that the production retry UI is defective. No runtime tests were deleted; the 116 passing connected tests and migration/backup coverage remain intact.
- The supplied run measured lint 43s, JVM unit tests 12s, and connected Android tests 3m18s. Instrumentation APK verification/build was about 2m11s. This is cached CI timing, not proof of a faster future build. The 205 existing Python verifier commands remain; this batch adds one focused guard.
- Local source/static checks can be run for this batch, but Android/Kotlin compilation, JVM execution on this changed source, emulator execution, APK assembly, signing continuity and physical-device acceptance are **not yet verified**. V3.9 remains OPEN pending a successful exact-source CI run; V3.10 physical-device acceptance remains pending.

## Current focus — V3.10 Batch 43.04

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

- Fix the handoff consistency verifier's current-ZIP assertion: compare the exact cumulative ZIP filename stored in Markdown code formatting, rather than expecting the batch label in that position.
- Actions run 52593057104 checked out 21f86b66f2939c57fb34bdd1853322350558eddd and stopped at 178/179 source checks, before Android Gradle stages. The sole failure was the ZIP-name assertion.
- V3.9 remains OPEN pending exact-source connected tests, inspected Android Room 10k/50k metrics, connected-test XML, JVM/lint outputs, APKs and signing evidence. V3.10 remains physical-device acceptance.

## Current focus — V3.2 Batch 42.74

- Batch 42.73 CI passed source gates, Kotlin/test compilation, lint, JVM tests and debug APK assembly; Android 15 connected tests were 115/116.
- The current workflow log shows the Image Occlusion Practice test passed the Study Options interaction and answer entry, but semantics `performClick()` on Check labels did not produce feedback. The separate report ZIP is stale relative to the workflow log and is not accepted as this run's XML evidence.
- Batch 42.74 scrolls the submit Button into view and dispatches a real pointer tap, retaining strict per-region feedback assertions. Run the exact Batch 42.74 source through GitHub Actions and inspect the matching XML artifact. Physical-device acceptance remains V3.10.

## Current focus — V3.2 Batch 42.68

- Batch 42.66 CI built and packaged both APKs and ran 114 Android 15 connected tests: 113 passed, 1 failed at the Image Occlusion Study options trigger Expanded-state checkpoint. The Ordered-mode Room test passed.
- Batch 42.68 uses a pointer tap on the tagged Study options trigger, retaining the Expanded-state, popup, Practice-item and grading assertions. Root cause remains unknown; this is a targeted interaction diagnostic.
- Run GitHub Actions on the exact Batch 42.68 ZIP and inspect all 114 connected-test XML/logcat results. Do not change production menu behavior without evidence.
- Preserve V3.10 physical-device acceptance deferral and all protected version/schema/signing/FSRS invariants.

## V3.2 Batch 42.64 checkpoint (2026-12-23)

- [x] Repair the stale Study options popup source-verifier token so valid named arguments are accepted.
- [x] Add explicit static coverage for unmerged popup and Practice-item semantics interactions.
- [ ] Run the exact Batch 42.64 source through full GitHub Actions, including all 114 connected tests.
- [ ] Reassess the Room Ordered-mode and Image Occlusion popup runtime failures from actual test reports; no production fix is authorized without evidence.

## Current focus — V3.2 Batch 42.63

- Run the exact Batch 42.63 ZIP through GitHub Actions.
- For Ordered queue failure, inspect whether the new Room read-back assertions pass. If they pass but ordering still reverses, inspect generated SQL/DAO binding and SQLite result order before any production query change. If they fail, investigate entity persistence/mapping first.
- For popup failure, inspect whether unmerged-tree queries expose the popup and Practice item. If still absent despite Expanded state, add a minimal isolated Popup lifecycle test and inspect popup host/window behavior before changing the production menu.
- Do not weaken assertions or claim a fix without runtime evidence. Preserve V3.10 physical-device acceptance deferral and all protected invariants.

## Current focus — V3.2 Batch 42.62

- Batch 42.61 Android 15 CI executed 114 tests: 112 passed and 2 failed. One failure is the Image Occlusion Practice menu popup checkpoint; the other is an Ordered-mode Room test whose fixture relied on generated timestamps despite expecting an ID tie-break.
- Batch 42.62 independently observes the Study options trigger state (`Expanded`/`Collapsed`) before waiting for Popup content, and makes the Ordered-mode fixture deterministic by setting equal explicit `createdAt` timestamps.
- Run GitHub Actions on the exact Batch 42.62 ZIP. Determine whether the next popup failure occurs at state expansion or Popup presentation. Do not modify production menu or queue behavior without runtime evidence.
- Target remains 114/114 connected tests passing. Physical-device acceptance remains deferred until V3.10.

## Current focus — V3.2 Batch 42.61

- Batch 42.60 compiled and assembled both APKs, then Android 15 executed 114 connected tests: 113 passed and 1 failed. The remaining failure is the Image Occlusion Practice test, which did not find the tagged Practice menu item after tapping the Study options trigger. The snapshot showed the trigger but no popup item; the exact cause is not established.
- Batch 42.61 adds stable test tags to the clickable IconButton and DropdownMenu container. The test asserts click semantics and waits separately for trigger/popup/menu-item stages. Run GitHub Actions on this exact ZIP; do not claim runtime success until all 114 tests pass.
- Physical-device acceptance remains deferred until V3.10.

## Previous focus — V3.2 Batch 42.60

- Batch 42.60 removes the invalid top-level `onAllNodes` import while preserving `composeRule.onAllNodes(...)` popup-root diagnostics. The existing source verifier now guards against reintroducing the import.
- The Batch 42.59 workflow failed during Android-test Kotlin compilation before emulator execution. Run GitHub Actions on the exact Batch 42.60 ZIP; do not claim connected-test success until the Android 15 run completes.
- Physical-device acceptance remains deferred until V3.10.

## Current focus — V3.2 Batch 42.59

- Inspected the supplied `StudyForge-android-connected-test-reports.zip` from Batch 42.58. Android 15 executed **114 connected tests: 113 passed, 1 failed**. The sole failure was `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`, which timed out at the disabled `Study mode` popup-heading text checkpoint.
- The prior diagnostic snapshot inspected only the main Compose root. Because `DropdownMenu` content is hosted in a separate popup semantics root, the snapshot could not establish whether the popup opened. No production popup or grading defect is confirmed.
- Batch 42.59 removes the brittle heading checkpoint, waits directly for the actionable `study-mode-option-Practice` tag, and captures all Compose semantics roots on timeout. Strict Practice-mode and per-region grading assertions remain unchanged. No production behavior changed.
- Source checks: format rendering **50/50**, Image Occlusion feedback **21/21**, handoff consistency **163/163**, CI Python inventory **4/4 (201 unique commands)**, CI verification architecture **9/9**, and Python `compileall` passed. A broad sweep of all CI Python verifiers exceeded the local execution time limit and is not claimed as passed.
- This environment cannot run the Android Gradle/emulator toolchain. Run GitHub Actions on the exact Batch 42.59 ZIP; Android runtime success is not yet claimed. Physical-device acceptance remains deferred until V3.10.

## Current focus — V3.2 Batch 42.56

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

# Roadmap — current focus: V3.2 Batch 42.55

## Batch 42.54 — repair stale format-rendering source verifier

The supplied CI run stopped at 47/48 static format-rendering checks because the verifier still expected the old `Check labels` child-text token after Batch 42.53 changed the test to target the stable tagged Button. No Gradle/Android build or connected tests ran. Batch 42.54 aligns the existing verifier. Next: run this exact ZIP through GitHub Actions and inspect each stage separately; do not infer connected-test results from the prior static-check failure. Physical-device acceptance remains V3.10.

# Roadmap — current focus: V3.2 Batch 42.53

## Batch 42.53 — Image Occlusion Practice-mode and submit-target regression repair

The latest Actions log confirms the APK/DEX gate passed and 113/114 connected tests passed. Source review found the remaining test's mode/fixture mismatch and that it clicked the child Text instead of the tagged Button. Batch 42.53 corrects the Practice queue fixture, selects Practice through the real menu, and targets the tagged submit button. Run GitHub Actions on this exact ZIP and require all 114 connected tests to pass; Android runtime acceptance is not yet claimed. Physical-device acceptance remains V3.10.

# Roadmap — current focus: V3.2 Batch 42.52

## Batch 42.52 — Image Occlusion unmerged-tag wait and failure evidence

The Batch 42.51 Actions log confirms 113/114 connected tests passed; the remaining Image Occlusion test timed out while waiting for a feedback tag in the merged semantics tree. Batch 42.52 queries the tag in the unmerged tree and preserves failure-time semantic evidence. This is not a claimed production fix. Run GitHub Actions on the exact ZIP, inspect connected-test XML and require all 114 tests to pass. Physical-device acceptance remains V3.10.

# Roadmap — current focus: V3.2 Batch 42.51

## Batch 42.51 — Image Occlusion submit-state diagnostics

The supplied Batch 42.50 Actions log proves the instrumentation APK DEX gate passed and all 114 connected tests ran: 113 passed and the Image Occlusion feedback test failed. Its diagnostic text still contains the Check labels action after the tap. The separate XML artifact was not included. Batch 42.51 adds stable semantic tags, waits for the feedback state, asserts the submit action disappears, and records editable text/content/state descriptions. This does not claim a production fix. Run GitHub Actions on this exact ZIP; require compilation, DEX verification and all 114 connected tests. Use the richer semantics report to isolate any remaining state-transition failure before modifying production behavior. Physical-device acceptance remains V3.10.

# Roadmap — current focus: V3.2 Batch 42.49

## Batch 42.49 — expose rendered feedback in CI failure output

Batch 42.48's full Actions log confirms the APK DEX gate passed and 113/114 connected tests passed. The remaining Image Occlusion test reaches the final feedback assertion but the Actions log lacks the separate semantics/Logcat artifact. Batch 42.49 adds the displayed unmerged text semantics to the assertion's failure message while preserving the existing Logcat dump and strict grading/per-region assertions. Run GitHub Actions on this exact cumulative ZIP. If it fails, inspect the emitted rendered text before changing production grading. Physical-device acceptance remains V3.10.

# Roadmap — current focus: V3.2 Batch 42.48

## Batch 42.48 — Compose editable-text assertion correction

The Batch 42.47 report confirms the instrumentation APK DEX gate passed and 113/114 connected tests passed. The only failure was a false-negative exact text assertion: Compose exposed the entered value in `EditableText` together with the field's instructional label. Batch 42.48 changes only those test assertions to substring-aware `assertTextContains`; the enabled-action check, post-submit semantics dump and strict feedback expectations remain. Run GitHub Actions on this exact source, confirm the APK DEX gate and all 114 tests. If the feedback assertion still fails, inspect `IMAGE_OCCLUSION_AFTER_SUBMIT`; do not change production grading without evidence. Physical-device acceptance remains V3.10.

# Roadmap — current focus: V3.2 Batch 42.45

# Roadmap — current focus: V3.2 Batch 42.45

## Batch 42.45 — force Kotlin runtime into instrumentation DEX inputs

Batch 42.44 established that the target APK includes `Intrinsics`, but the instrumentation APK does not, even though the Kotlin stdlib JAR resolves. The instrumentation external DEX merge task does not receive the transformed stdlib artifact. Batch 42.45 exposes the pinned JAR as a file dependency through a dedicated resolvable configuration. Await the next CI run; preserve the final test-APK DEX assertion. If it passes, proceed to V3.5 Android integration verification. If it fails, inspect the file dependency's transformed artifact handoff before changing dependencies again.


## Batch 42.44 — Current focus

Compare `Intrinsics` class definitions in the clean-built target APK and instrumentation APK, while tracing both AGP packaging paths. The instrumentation APK must still contain the class before emulator startup. Use the next CI comparison output to identify whether the class is absent from both APKs or only from the test APK; do not add another dependency workaround without that evidence.

## Batch 42.43 — Previous focus

Trace `mergeExtDexDebugAndroidTest` directly and compare its actual D8 inputs with the resolved Kotlin-stdlib artifact and selected variant. Batch 42.42 omitted the external DEX merge task from its structured init-script trace; the supplied Gradle `--info` log lists external D8 inputs without a Kotlin-stdlib transform.

## Batch 42.42 — Previous focus

Added dependency insight and AGP DEX-builder/merge/package tracing. The actual Gradle log showed that the structured trace omitted `mergeExtDexDebugAndroidTest`, so Batch 42.43 adds the missing task and resolved-artifact detail.

## Batch 42.41 — Previous focus

Force a clean uncached instrumentation APK rebuild and verify the resolved Kotlin stdlib JAR plus the final DEX class definitions. The fresh APK still omitted `Intrinsics.class`, ruling out the stale-cache explanation; next inspect AGP packaging inputs/artifact transforms.

## Batch 42.39 — Previous focus

Added Kotlin stdlib to `androidTestImplementation`; the next CI run reproduced the same `Intrinsics` failure, showing this alone was insufficient.

## Batch 42.38 — Previous focus

Complete the audit of backup source verifiers after `exportBackup` and `importBackup` became internal for direct instrumentation access. Eighteen import/export verifiers now accept either visibility, and the CI handoff guard protects the matcher inventory. Next: run the exact cumulative source through GitHub Actions and inspect connected-test XML at the V3.5 checkpoint.

## Batch 42.37 — Previous focus

Repair the two CI-wired backup import source-contract verifiers that still assumed `private suspend fun importBackup` after the production entry point became `internal`. Both now use a visibility-tolerant declaration matcher. Focused source checks pass; a fresh complete Android workflow run is still required to establish V3.5 integration acceptance.

## Batch 42.35 — Previous focus: V3.5 Android integration evidence preflight

Added a real production JSON export → file reopen → clean Room database import → exact record comparison instrumentation scenario. Static backup verifier passes 35/35. Next validate this test and the accumulated V3.2 Room/Compose regressions in the V3.5 Android integration checkpoint; do not substitute static checks for runtime evidence.

## Batch 42.33 — Previous focus

Added a Room close/reopen instrumentation scenario for editor update semantics: preserve the previous question version, atomically replace structured payload/Multipart parts/collection membership, and retain the saved Exam-attempt snapshot. Extended the existing backup round-trip verifier to require this regression (21/21). Android execution remains pending V3.5. Next audit backup export/import execution-level coverage and complete the V3.5 Android checkpoint preparation.

## Batch 42.31 — Previous focus

Added Room close/reopen instrumentation source coverage for Numerical, Derivation, Multipart and Image Occlusion payload records plus saved question-version snapshots. The CI-wired backup round-trip source verifier now requires the regression. Android execution remains pending. Next audit editor create/edit/save/reopen parity and full Exam submission/history plus backup/restore round-trip parity, then prepare the V3.5 Android integration checkpoint.

## Batch 42.29 — Previous focus

Extend supported question-format learner-interaction acceptance beyond the prior render-only coverage. True/False now tests incorrect-choice submission and correct-answer reveal; Cloze and Flashcard test their answer-reveal actions. Static renderer verifier passed 44/44. Android execution remains pending.

## Batch 42.23 — Previous focus

Resolve the latest four Study Log connected-test failures in source: global Open count fixture, dialog button interaction, and stable investigation highlighting. Await a fresh GitHub Actions emulator run; no connected runtime pass is claimed.

# Roadmap — current focus: V3.2 Batch 42.23

## Batch 42.23 — Current focus

Resolve the latest four Study Log connected-test failures in source: global Open count fixture, dialog button interaction, and stable investigation highlighting. Await a fresh GitHub Actions emulator run; no connected runtime pass is claimed.

## Batch 42.22 — Previous focus

Repair the legacy Study Log connected-test source/layout mismatches and make controls wrap on narrow screens. Await a fresh GitHub Actions emulator run; no connected runtime pass is claimed.

# Roadmap — current focus: V3.2 Batch 42.19

## Batch 42.19 — Current focus

Improve CI diagnosis: separate static migration guards, static backup/restore guards, Study Log source guards and general source guards into distinct stages; preserve independent JVM and Room/Compose runtime stages; remove brittle exact Compose modifier-chain assumptions. The next GitHub Actions run must validate each layer separately. No production or schema changes in this batch.

## Batch 42.18 — Previous focus

Follow up the latest 29-failure connected-test report: preserve unread state in the Room fixture expectation, scroll legacy Study Log controls into view before interactions, scroll Exam-history response details into view before assertions, and render saved Matching/Ordering responses even without optional choices arrays. Static checks pass; fresh Android connected-test evidence is still required.

## Batch 42.17 — Previous focus


## Batch 42.16 — Previous focus

Stabilized the Study Log resolved-cleanup confirmation assertion against merged Compose AlertDialog semantics. The expected count and wording remain checked, and cleanup-once/unresolved-retention assertions remain.

## Batch 42.15 — Previous focus

The current migration/backup CI blocker was two stale SQL-fragment expectations in the Numerical template block-identity verifier. The Room catalogue and hydration queries already use ASCII-whitespace-aware normalization; the verifier is now aligned. Rerun the full workflow and reassess the outstanding connected Study Log and Exam-history failures.

## Batch 42.14 — Previous focus

The Numerical Practice catalogue verifier was aligned with the DAO's ASCII-whitespace-normalized question and template-kind expressions; production code was unchanged.

## Batch 42.13 — Previous focus

The immediate CI blocker was a stale collection-rollback source verifier; it now matches the actual Room test fixture. The next CI run must proceed through the remaining migration/backup checks and re-evaluate the still-open Study Log and Exam-history connected-test failures.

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

# Roadmap — current focus: V3.2 Batch 42.11

- Batch 42.11 corrects five database connected-test failures and leaves the paginated Study Log timeout plus 28 UI/history rendering failures explicitly open. Next gate: reconcile legacy Study Log UI tests with the repository-backed production screen and diagnose the Exam-history renderer.
- Batch 42.08 fixed the shared numerical placeholder-display defect; the uploaded CI run subsequently passed all 378 JVM unit tests.

## V3.2 Batch 42.00 — root Markdown inventory diagnostics (2026-12-11)

- The CI handoff guard now verifies the exact 13 maintained root Markdown filenames and reports any unexpected or missing entries. This makes repository cleanup failures diagnosable without weakening the invariant.
- Next strategic evidence remains the V3.5 Android integration checkpoint. V3.9 remains broad regression/performance verification and V3.10 remains physical-device acceptance.


## V3.2 Batch 41.99 — Numerical Practice UI acceptance coverage (2026-12-11)

- Added production Compose coverage for chapter selection and post-answer **New values** regeneration; the test verifies that the actual generated prompt changes and the answer field resets.
- Added a CI-wired 10/10 source guard. CI verifier inventory is now 198 unique commands; inventory check 4/4 and Python compileall passed.
- Next evidence is execution in the V3.5 Android CI workflow. This batch adds test source only; it does not certify Compose, Android or phone behavior.

## V3.2 Batch 41.98 — V3.5 CI source-preflight guard alignment

- The current 197-command Python source preflight has been completed after repairing eleven stale verifier expectations. The new CI-wired alignment verifier passes 9/9.
- V3.5 is now blocked on running the exact current ZIP through GitHub Actions/Android tooling. The linked `main` branch is older than this ZIP and must be updated first. No Android build/runtime result or APK is claimed.
- V3.9 remains the second broad regression checkpoint; V3.10 remains the only phone acceptance milestone.

## V3.2 Batch 41.97C — Study Log performance evidence and documentation closure (2026-12-11)

- Added `tools/benchmark_v32_study_log.py` to model the current Room Study Log table/indexes and exercise 50-row first/next keyset pages, filtered search, global/category aggregates, incident history/summary lookup, bulk resolve+read, and full chunked export. Registered the benchmark in Android CI.
- Host SQLite 10k/50k results: first-page median 0.094/0.105 ms; next-page 0.101/0.106 ms; filtered search 1.771/13.436 ms; global aggregate 1.326/7.338 ms; category aggregate 1.675/10.615 ms; incident history 1.465/8.172 ms; incident summary 0.425/2.761 ms. Exact-once export returned all 10,000/50,000 rows in 50-row chunks. Python page materialization peak was approximately 24.6 KB in both runs.
- Query plans still show a temporary B-tree for the `id` tie-break on occurrence-ordered pages/history; filtered search uses the `isRead` index and a temporary ORDER BY; aggregates and grouped incident summaries scan the table. These are measured host SQLite observations, not proof of Android bottlenecks. No speculative index or schema migration was added; remeasure on Room/emulator at V3.5/V3.9 before deciding.
- Updated the pagination design status, Room-17 acceptance checklist baseline, README, handoff, implementation/build status, runbook notes and temporary remaining-work plan. App/version, Room schema 17, backup schema 15, FSRS, package/signing identity, offline-first behavior and original plan remain protected.
- Host benchmark and source verifiers are static/host evidence only. Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator and phone acceptance remain unrun in this environment. No phone testing before V3.10.

## V3.2 Batch 41.97B — Study Log database-backed UI migration (2026-12-11)

- Replaced the production Study Log full-history observer with a database-backed screen using 50-row keyset pages. Resolution, unread, category, relative/custom date, search and sort constraints now feed the SQL query model; stable `(occurredAt, id)` cursor ordering is retained.
- Moved global totals, unread/resolved counts, category counts, recurring question/category incident summaries and 14-day trend/category comparisons to Room aggregate projections. Incident navigation loads all occurrences for the selected question/category independently of the visible page, and two incidents can be compared from their global summaries.
- Preserved distinct bulk scopes: mark-all-read affects the full table; matching actions use the complete SQL filter; page actions touch only loaded rows. Resolve-and-mark-read now uses one filtered SQL update. Reopen remains separate and does not change read state. Resolved-only cleanup remains explicitly confirmed.
- Full diagnostics and privacy-conscious summary exports now iterate bounded keyset chunks inside one Room read transaction, pinning a consistent SQLite snapshot and excluding concurrent backdated inserts/state changes. Page loading includes explicit empty, error/retry and load-more states.
- Added Room runtime regression source for keyset pages, global aggregate/incident parity and complete repository export iteration, plus a Compose production-screen test for the 50-row/load-more flow. Added CI verifier `verify_v32_study_log_paged_ui.py` (23/23), updated the full-table observer guard (23/23), and reconciled three legacy callback verifiers with the production screen. All 31 current Study Log source-verifier scripts passed 92/92 checks; CI inventory passed 4/4 with 195 unique commands; Python compileall passed.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This environment has Kotlin/JDK but no Gradle executable, checked-in wrapper, Android SDK or ADB. Static checks and added runtime-test source are not runtime execution. No phone testing before V3.10.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` changes. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected.

## V3.2 Batch 41.97A — Study Log database query foundation (2026-12-11)

- Added Room query/repository primitives for filtered deterministic keyset pages, matching counts, global aggregates, category/recurring summaries, incident history, filtered bulk updates and high-water-bounded export iteration. New CI verifier passed 16/16 host/source checks.
- The existing screen still consumes the full-history observer; Batch 41.97B must wire every UI consumer before this is considered complete. Batch 41.97C owns measured scalability and release-documentation closure.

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

## V3.2 Batch 41.95 — live Exam and reopened-history status parity (2026-12-11)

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

## V3.2 Batch 41.93 — strict Exam history semantics for backup restore (2026-12-11)

- Extended the Batch 41.91 Numerical Exam snapshot validator to reject malformed/coerced field types, fractional or out-of-range seeds/template versions, invalid variable identifiers, oversized variable maps, and incomplete/duplicate/invalid MCQ choice sets. Valid numeric-entry attempts and templates with no generated variables remain supported. New snapshots still remain version 1; legacy rows remain readable.
- Added regression coverage for strict snapshot boundaries, numeric-entry compatibility, zero-variable templates, malformed choice sets and the 32-variable bound.
- Added Compose history coverage for saved Multi-select exact-set responses, partial Matching pairs and Ordering sequences, including expected values and persisted status. Added Study Log retry coverage proving the original question ID is sent to retry and the failure prompt/message remain visible.
- Added a Room runtime fixture that persists, closes/reopens the database, and reads back the exact advanced Exam `itemsJson` payload for Multi-select, Matching, Ordering and Multipart records. No Room schema or backup schema change.
- Focused checks: Exam history parity **33/33**; Exam evaluation **19/19**; Exam history status **15/15**; Exam result accessibility **10/10**; backup snapshot integrity **13/13**; backup attempt identity **15/15**; backup history identity **13/13**; V3.5 readiness **15/15**; handoff consistency **48/48**; CI inventory **4/4** (**190** unique Python verifier commands); Python `compileall` passed. Kotlin 1.9/JDK 21 compiled `NumericalTemplateEngine.kt` and `ExamAttemptHistoryRules.kt` against temporary minimal `org.json` compile stubs; this is syntax/host compilation evidence only, not an `org.json` runtime test or Android build.
- Toolchain bootstrap was attempted with the documented official Android command-line-tools URL, but `apt-get update` stalled on Debian repository access and the 75-second attempt timed out. JDK 17, Gradle/Wrapper, Android SDK and ADB remain unavailable. **Not run:** JUnit, Gradle/KSP Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. No full 190-command sweep is claimed.
- Protected invariants unchanged: app 2.1.24/code 28, Room schema 17, backup schema 15, registered migrations, FSRS/scheduling, package/signing identity, offline-first behavior, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V3.5/V3.9/V3.10 verification cadence remains unchanged.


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

## Previous roadmap focus — V3.2 Batch 41.86

## V3.2 Batch 41.86 — complete question-payload semantics for backup restore (2026-12-10)

- Expanded backup preflight from record identity/relationship checks to cross-format semantic validation before the Room transaction. A complete content-block snapshot now requires Numerical questions to have exactly one decodable numerical template with valid declared placeholders, Derivation questions to retain a structured DERIVATION block, and Image Occlusion questions to retain their validated embedded diagram. A complete parts snapshot now requires Multipart questions to contain at least one valid part.
- Reused the same shared authoring validators for Question Pack imports: MCQ/True-False unique options and answer membership, Cloze deletion syntax, Numerical template association/codec/placeholders, Derivation block requirements, and Multipart part requirements. This reduces drift between JSON backup and Question Pack acceptance.
- Backup preflight now validates imported rich blocks and multipart part fields. Invalid multipart points/tolerances are rejected rather than silently rewritten to defaults. Required format-to-payload relationships are gated on complete schema-8+ snapshots, so missing or partially malformed optional legacy arrays are not misread as intentional clears. All checks run before the restore transaction; backup schema remains 15.
- Added JUnit regression source for valid/missing/malformed Numerical templates, legacy-padded template block kind, wrong-type template attachment, Derivation/Multi-part missing-payload behavior, partial-snapshot compatibility, invalid multipart part fields, MCQ answer membership and Cloze syntax. Added CI verifier `verify_v32_backup_question_payload_semantics.py` (**17/17**).
- Focused source verifiers passed: backup advanced integrity **12/12**, new payload semantics **17/17**, backup round-trip **13/13**, restore required-payload safety **16/16**, backup question identity **8/8**, question-version integrity **26/26**, Derivation integrity **12/12**, Derivation payload integrity **10/10**, Derivation practice **21/21**, Numerical template block identity **11/11**, Numerical template lifecycle **15/15**, Numerical Practice **15/15**, Question Pack **27/27**, format lifecycle canonicalization **30/30**, format type canonicalization **9/9**, CI inventory **4/4** with **185** unique Python commands. Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The new JUnit tests are source coverage only until Android CI executes them. The full 185-command CI suite was not run as one sweep.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

---


- **Latest update:** Batch 41.86 adds pre-transaction semantic validation across backup restore and Question Pack imports for MCQ/True-False, Cloze, Numerical, Derivation, Multipart and Image Occlusion. Complete-snapshot flags preserve partial legacy payload behavior; multipart numeric corruption is rejected instead of silently defaulted. New verifier **17/17**; focused backup/Derivation/Numerical/Question Pack checks passed; CI inventory **4/4** (185 commands). Android/JUnit/Room execution remains pending.
- **Previous update:** closed the remaining legacy question-type routing gap across Study, Study Log retry and timed Exam. Canonical runtime routing now handles casing/whitespace variants without rewriting stored values; verifier passed **9/9**, format rendering **37/37**, numerical integration **10/10**. JUnit/Android execution remains pending.
- **Previous update:** hardened Derivation payload integrity. Mixed valid/malformed blocks are now rejected instead of silently losing malformed lines; literal pipe and broken-bar characters round-trip through the structured editor's legacy-compatible text representation. New CI verifier passed **10/10** and direct Kotlin/JVM smoke passed **4/4**. JUnit/Android execution remains pending.
- **Previous update:** Batch 41.81 unified advanced-format dispatch and backup/import validation for Multi-select, Matching, Ordering and Image Occlusion. Focused source checks passed **180/180**; CI inventory contained 180 unique commands. Android/JUnit execution remains pending.
- **Numerical Practice:** Batch 41.80 fixed deterministic low-answer MCQ distractor collapse and expanded dimension-aware Physics unit conversions. Direct Kotlin/JVM smoke passed **18/18** unit cases and **1,000/1,000** seeded generation/MCQ cases. JUnit/Android execution remains pending.
- **Study foundation:** active Study uses bounded Room ID snapshots, stable ID-ordered hydration, separate DueNew/DueReview daily caps, a 500-question session limit, and a saved readiness flag that distinguishes a valid empty snapshot from an uninitialized one. Android process-recreation/runtime acceptance remains pending.
- **Remaining V3 work:** complete end-to-end acceptance of all question formats, Derivation and Numerical Practice workflows; execute JUnit and Android integration gates; resolve any concrete build/runtime defects; measure 10k/50k Android query, memory and frame metrics; preserve complete backup/history semantics. Study Log database pagination remains deferred until all complete-history consumers have database-backed parity.
- **Next strategic checkpoint:** V3.5 Android integration: full Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly and populated-database checks on the exact cumulative source. V3.9 is the later regression checkpoint; V3.10 is consolidated phone acceptance. Do not request intermediate phone testing.
- **Protected invariants:** app 2.1.24/code 28, Room schema 17, backup schema 15, registered migrations, FSRS/scheduling, signing/package identity, offline-first behavior and the original `StudyForge_Plan.txt` checksum. Mega Batch 2 remains closed; V4 remains planning-only.


## CI verification quality gate (Batch 42.19)

CI checks are categorized and reported separately as static migration guards, static backup/restore guards, Study Log source guards, general static guards, JVM tests, Room/Compose connected tests, lint, and APK builds. Do not interpret a static source-guard failure as a migration/backup runtime failure. See `docs/reference/CI_VERIFICATION_ARCHITECTURE.md`.


## Current focus — V3.2 Batch 42.83

### V3.9 — instrumentation report collection (Batch 42.83)
- Benchmark output moved to the explicitly named instrumentation APK sandbox (`com.studyforge.app.test`) after run `52544040201` showed the target package unavailable to `run-as` after 117/117 tests.
- Await fresh exact-source Actions evidence proving report retrieval, both 10k/50k datasets, connected-test XML and remaining build/release gates. V3.9 remains open.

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
