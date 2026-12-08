# Current continuation directive — V3.2 Batch 41.7.11 bounded-load contract hardening (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`.
Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

## User/device status

The user reports that the app is installed and all question formats have been
tested on device. Treat format-rendering/device smoke coverage as completed for
the user's current acceptance pass; do not ask them to repeat every format unless
a new regression warrants it. This does not by itself prove the timed-out
Derivation path, Room migration tests or the full connected suite passed.

## Latest source update

Batch 41.7.10 isolated the `BoundedLoad` timeout timer from the Compose caller
by wrapping the bounded operation in `withContext(Dispatchers.IO)`. The production
required-payload deadline remains 3,000 ms and the instrumentation test retains
its `durationMillis >= 2,500L` assertion.

Batch 41.7.11 adds unit-test source coverage for timeout cancellation cleanup,
ordinary exception mapping, blank-message fallback and rejection of non-positive
timeout values. It adds `tools/verify_bounded_load_contract.py` to the existing
CI static-verification phase. No production behavior changed.

## Verification and limitations

Run `python3 tools/verify_bounded_load_contract.py` and the existing focused
Study renderer/loading/Failure Log verifiers. These are source checks, not Android
JUnit or runtime evidence. No Gradle/emulator tests were run for Batch 41.7.11.

The prior Batch 41.7.10 handoff still requires GitHub Actions to pass
`StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout`,
all 16 Room runtime tests and the complete connected suite. Do not weaken the
3-second production timeout or the 2,500 ms duration assertion. Inspect fresh
XML/logcat if the test fails again.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, all prior migrations,
FSRS/scheduling, signing/package identity, offline-first behavior, overlay
navigation and original `StudyForge_Plan.txt` SHA-256
`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.10 timeout clock isolation (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`.
Read this directive, `TOOLING.md`, and `TESTING_STRATEGY.md` before continuing.

## Latest connected-test evidence and diagnosis

The user's Batch 41.7.9 connected-test rerun still failed only at
`StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout`.
The `TIMEOUT` category assertion passed, but `durationMillis >= 2,500 ms` failed.
Batch 41.7.9 had moved the injected delay to `Dispatchers.Default` and changed
elapsed measurement to `SystemClock.elapsedRealtime()`, but the shared
`BoundedLoad.run` still created `withTimeoutOrNull` in the caller's context.
That left the timeout timer potentially coupled to the Compose caller/frame
dispatcher while the injected delay used a real background dispatcher.

## Batch 41.7.10 correction

- `BoundedLoad.run` now wraps the bounded operation in `withContext(Dispatchers.IO)`
  before creating `withTimeoutOrNull`. The timeout timer and payload read therefore
  use the IO dispatcher rather than inheriting the Compose caller dispatcher.
- The instrumentation test uses a plain cancellable five-second `delay`; the
  shared production helper supplies the IO dispatcher boundary.
- Parent cancellation remains propagated; exceptions remain visible failures.
- Study content and Multipart duration measurement still uses monotonic
  `SystemClock.elapsedRealtime()`.
- The production deadline remains **3,000 ms** and the instrumentation assertion
  remains `durationMillis >= 2,500L`. Do not weaken either value.

## Verification and limitations

- Renderer verifier 33/33; Study loading verifier 22/22; Study Failure Log verifier
  13/13; Python compileall exit 0. The original plan SHA-256 remains
  `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Gradle executable, wrapper, Android SDK and ADB are absent in this environment.
  Android compile, lint, JUnit, Room instrumentation, connected emulator tests,
  APK assembly and physical-device tests were not run.
- Details: `V3.2_BATCH_41_7_10_TIMEOUT_CLOCK_ISOLATION.md`.

## Next acceptance action

Push this ZIP and rerun GitHub Actions. Require
`requiredDerivationTimeoutIsLoggedAsTimeout`, all 16 Room runtime tests, and the
complete connected suite to pass. Then perform separate physical-device
acceptance. Do not increase the 3-second timeout or redesign the Study screen.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, all prior migrations,
FSRS/scheduling, signing/package identity, offline-first behavior, overlay
navigation and original `StudyForge_Plan.txt` SHA-256
`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.9 timeout duration reliability (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read this directive, `TOOLING.md`, and `TESTING_STRATEGY.md` before continuing.

## Latest connected-test evidence

The supplied Batch 41.7.8 Android connected-test report contains 37 tests: 36 passed and one failed. The sole failure is `StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout` at line 191. The `TIMEOUT` failure-category assertion passed; the elapsed-duration assertion `durationMillis >= 2,500 ms` failed.

## Batch 41.7.9 source correction

- The Derivation timeout test now runs its injected five-second cancellable delay on `Dispatchers.Default`, rather than inheriting the Compose/UI-thread coroutine context.
- Study rich-content and Multipart elapsed-duration measurement now uses monotonic `android.os.SystemClock.elapsedRealtime()` rather than wall-clock `System.currentTimeMillis()`.
- The test still asserts both `TIMEOUT` classification and a minimum recorded duration. Do not weaken or delete this assertion.
- The production timeout remains exactly **3,000 ms**. Automatic skip, persistent Log, one-question retry, source question retention, and no-review/no-FSRS-update behavior remain unchanged.
- No Room/backup schema, app version, package/signing identity, or scheduling changes.

## Verification and limitations

- Renderer verifier 32/32; Study loading verifier 22/22; Study Failure Log verifier 13/13; `python3 -m compileall -q tools` exit 0.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Java/Javac 21.0.12.1 are present. Gradle executable, Gradle wrapper, Android SDK and ADB are absent; `/dev/kvm` is absent. A 60-second bootstrap attempt timed out during Debian APT repository refresh.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected emulator tests, APK assembly and physical-device checks were not run. Static verifier success is not Android runtime acceptance.

## Next acceptance action

Push this ZIP and rerun GitHub Actions. Require the timeout test and the full connected suite to pass. If it fails again, inspect the new XML and logcat before changing the implementation. Do not increase the 3-second timeout or redesign the Study screen.

Details: `V3.2_BATCH_41_7_9_TIMEOUT_DURATION_FIX.md`; report: `BUILD_BATCH41_7_9_VERIFICATION_REPORT.md`.

---

# Current continuation directive — V3.2 Batch 41.7.8 Timed Study loading and persistent failure Log (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read this directive, `TOOLING.md`, and `TESTING_STRATEGY.md` before continuing.

## User-approved behavior

The user explicitly chose: **skip automatically and offer retry later; initial payload timeout = 3 seconds**. Required payloads that fail or exceed 3 seconds are recorded in a persistent Study Log, then removed from the active in-memory study queue without a review/FSRS update. The original question remains in Room/Library. The Log destination is added to the existing overlay navigation, with a small red unread dot. Log entries can be retried individually in a one-question Study queue.

## Batch 41.7.8 changes

- Added Room `study_failure_logs`, entity/DAO flows/actions, indexes and additive migration `16 -> 17`. The backup JSON schema remains 15; diagnostics are not exported as question content. App remains 2.1.24/code 28.
- Applied 3-second bounded reads to question content and Multipart parts. Required advanced question cards show a Preparing state instead of a partial prompt until payloads are ready; failed questions are logged and skipped. Logged `TIMEOUT`, `LOAD_ERROR` and `RENDER_ERROR` with question ID, prompt, type, subject/chapter, reason, elapsed duration and timestamp.
- Required Derivation, Image Occlusion, Numerical-template and Multipart payload failures are skipped from the active in-memory session. They are not deleted, graded, or scheduled. Optional rich-content failures on ordinary base questions are logged but do not force a skip.
- Added the Log destination, unread count/red dot, read/resolved actions, clear-resolved action and individual retry flow. Retry reloads only the selected question in an isolated one-question Study queue; it does not reload the rest of the active queue.
- Added Room runtime coverage for log persistence/unread state and a host SQLite verifier that executes the exact 16->17 migration SQL.

## Verification and limitations

- Renderer 31/31; Study loading 22/22; Study Log architecture 13/13; SQLite migration smoke passed; Batch 8 readiness 9/9; V3 final acceptance preparation 11/11; V2 source integrity passed; Python compileall passed.
- Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected emulator tests, APK assembly and device tests were not run. The bootstrap script was attempted but APT repository access timed out. Java 21 is present; Gradle, Gradle wrapper, Android SDK and ADB are absent.
- Next: push this ZIP and run GitHub Actions. Confirm the 16->17 Room upgrade and connected tests; then install on device and test forced slow/failing Derivation, Image Occlusion, Numerical and Multipart payloads. Do not mark accepted until CI and device checks pass.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, all prior migrations, FSRS/scheduling, signing/package identity, offline-first behavior, overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

Details: `V3.2_BATCH_41_7_8_TIMED_STUDY_LOADING_AND_FAILURE_LOG.md`; report: `BUILD_BATCH41_7_8_VERIFICATION_REPORT.md`.

---

# Current continuation directive — V3.2 Batch 41.7.7 Study loading and retry UI (2026-12-07)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. User provided the Batch 41.7.6 source ZIP and `logs_128975196812.zip`. Read this directive, `TOOLING.md`, and `TESTING_STRATEGY.md` before continuing.

## Latest evidence

The supplied Actions log fails during `:app:compileDebugAndroidTestKotlin`, before emulator tests begin. Exact compiler diagnostic: `StudyQuestionFormatRenderingTest.kt:137:73 Unresolved reference 'assertDoesNotExist'`. The invalid call was applied to an `onAllNodesWithText(...)` collection. Batch 41.7.7 now uses `fetchSemanticsNodes().isEmpty()` for that collection; single-node `assertDoesNotExist()` remains valid. This is distinct from the earlier Compose timeout in Batch 41.7.5/41.7.6.

The handoff confirms Batch 41.7.6 changed only the test fixture, not production Study UI behavior. The underlying loading report concerns the parent Multipart prompt being visible while child parts and/or rich content continue loading. The intended behavior is **not** to replace the whole card or show the entire question reloading. Keep the base question visible and show loading/retry only in the missing detail area.

## Batch 41.7.7 implementation

- Production `StudyScreens.kt`: local spinner/progress text for Derivation steps, Image Occlusion diagram and Multipart child rows; base question card/prompt stays mounted while supplemental payload reads are pending.
- Failure UI offers `Retry details` or `Retry parts`. Retry invalidates only the source that failed, retaining healthy content/parts cache and the existing question/session.
- Missing/invalid required Derivation steps and invalid/missing Image Occlusion diagram payloads become explicit recoverable errors rather than successful blank caches. Heavy payload validation executes on `Dispatchers.Default`.
- Retains finite per-query 8-second `BoundedLoad`, cancellation propagation, current/next prefetch, concurrent content/parts queries, Multipart-first commit behavior and Batch 41.7.5 CI report artifact upload (14-day retention).
- Test source fixes the compile error and adds gated retry tests for both Derivation and Multipart. Each test holds the successful retry response until after asserting that the same question/prompt remains visible during the in-place loading state. Empty required Derivation content also has explicit recovery coverage.

## Current checks and limitations

- `tools/verify_study_format_rendering.py`: 31/31.
- `tools/verify_study_question_loading.py`: 22/22.
- `python3 -m compileall -q tools`: passed.
- See `BUILD_BATCH41_7_7_STATIC_CHECKS.log` and `BUILD_BATCH41_7_7_VERIFICATION_REPORT.md`.
- Android Kotlin/Compose compile, lint, JUnit, Room instrumentation, connected Compose tests and APK assembly were not run. A required toolchain-bootstrap attempt timed out in `apt-get update`; no Gradle executable/wrapper or Android SDK/ADB is available locally. Do not represent static checks as Android build/runtime acceptance.

## Next action / acceptance

Push this batch and rerun GitHub Actions. First require `:app:compileDebugAndroidTestKotlin` to pass. Then inspect the connected-test reports and require the Derivation and Multipart retry tests, all Room runtime tests, the full connected test suite and APK assembly to pass. Install the APK on the user's phone and verify a slow/failing Derivation and Multipart load. Do not close the loading issue before both CI and device checks succeed.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

Details: `V3.2_BATCH_41_7_7_STUDY_LOADING_RETRY_UI_FIX.md`.

---

# Current continuation directive — V3.2 Batch 41.7.6 Derivation retry test determinism (2026-12-07)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user supplied the Batch 41.7.5 Android connected-test report artifact. Its XML confirms 31/32 connected tests passed and the only failure is `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried`, at test line 128: the 4-second wait for `study-question-content-retry` timed out. The preceding wait for `attempts >= 1` succeeded. All 16 Room runtime tests and the other question-format tests passed.

Source review found the test's injected loader failed only on its first invocation and returned a valid Derivation block on every later invocation. If the Compose hydration effect is restarted and invokes the loader again before the error UI is observed, the second automatic read can succeed and remove the Retry UI. The test was therefore not holding the failure condition stable until the explicit retry interaction. Batch 41.7.6 changes only the instrumentation fixture: it now keeps failing until an `AtomicBoolean` is enabled immediately before the test clicks Retry; it asserts the structured step is absent before retry and verifies it appears after retry. The base question prompt remains the initial expected text. No production Kotlin, persistence, schema, scheduling or UI behavior changed.

The Batch 41.7.5 CI artifact upload remains in place. Focused renderer verifier: 29/29; `python3 -m compileall -q tools` passed. No Gradle executable/wrapper or Android SDK/ADB is available locally. Android test compilation and emulator execution remain unverified; do not claim the retry test passes until GitHub Actions reruns this batch.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

Details: `V3.2_BATCH_41_7_6_DERIVATION_RETRY_TEST_DETERMINISM.md`.

---

# Current continuation directive — V3.2 Batch 41.7.5 Derivation retry diagnostics (2026-12-07)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user supplied the GitHub Actions log archive for Batch 41.7.4. It confirms `failedRequiredDerivationContentCanBeRetried` timed out at `StudyQuestionFormatRenderingTest.kt:124`; 31/32 connected tests passed, including all 16 Room runtime tests. The failing wait combined loader invocation and Retry-node visibility, so the archive could not identify which condition was missing.

Batch 41.7.5 splits that wait into two stages (loader invocation, then Retry UI publication) without weakening the required-content retry contract. It also adds an `if: always()` GitHub Actions upload step retaining connected-test XML, HTML and emulator additional output for 14 days. The focused renderer verifier now guards both diagnostic stages and report retention.

Verification: renderer verifier 27/27; `python3 -m compileall -q tools` passed. No Gradle executable/wrapper or Android SDK/ADB is available locally. Android compilation, lint, JUnit, Room instrumentation, connected Compose tests and APK assembly were not rerun. **Do not claim the retry defect fixed.** Push this ZIP and rerun GitHub Actions. If it fails, download the new `StudyForge-android-connected-test-reports` artifact; the split failure will reveal whether the loader never ran or the UI failed to publish Retry.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No production Kotlin or database behavior changed. V4 remains planning-only.

Details: `V3.2_BATCH_41_7_5_DERIVATION_RETRY_DIAGNOSTICS.md`.

---

# Current continuation directive — V3.2 Batch 41.7.4 Derivation retry and UI audit (2026-12-06)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user's latest GitHub Actions run completed the `:app:connectedDebugAndroidTest` suite with one Compose timeout: `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried` did not reach its expected UI condition within 10 seconds. The 32-test run reported no other failure.

Batch 41.7.4 retains the intended production distinction: rich content is optional for ordinary question types, but required for Derivation, Image Occlusion and Numerical, so their failures retain an explicit Retry action. Added stable Compose test tags for the required-content error and Retry action. Strengthened the Derivation test so the initial read fails, the retry returns a real serialized `DERIVATION` block, and the interactive Derivation practice step is asserted after recovery. Do not weaken or remove the required retry contract.

UI source audit: Batch 41.5's approved file-manager-style three-dot overlay navigation remains; no permanent NavigationRail or bottom navigation is present. The global app menu floats at the top-right of Study, the Study-specific menu remains top-left, and the Study content remains one vertically scrollable question workspace with scroll-to-top on question changes. Library is allowed the full content width. This is source inspection only; it is not a screenshot, emulator or physical-device visual acceptance. On device, check the two menu anchors, narrow-width Library rows, long Derivation content and rapid question transitions.

Verification: all 79 non-benchmark Python commands in `.github/workflows/android-apk.yml` passed in four bounded groups; focused Study renderer (25/25), loading (19/19), Derivation practice (21/21), Derivation integrity (11/11), Derivation editor (15/15) and navigation checks passed; `python3 -m compileall -q tools` passed. The scalability benchmark was not rerun because no database or performance-sensitive path changed. See `V3.2_BATCH_41_7_4_DERIVATION_RETRY_UI_REGRESSION.md` and `BUILD_BATCH41_7_4_VERIFICATION_REPORT.md`.

Important limitation: no Gradle executable/wrapper or Android SDK/ADB is available here. Android lint, Kotlin/Compose compilation, JUnit, Room instrumentation, the connected Compose instrumentation suite, APK assembly and physical-device UI tests were not run. The reported timeout remains pending a fresh GitHub Actions run on this ZIP; do not claim the retry test is runtime-passed until that rerun succeeds.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior and original `StudyForge_Plan.txt` unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`). V4 remains planning-only.

Details: `V3.2_BATCH_41_7_4_DERIVATION_RETRY_UI_REGRESSION.md`.

---

# Current continuation directive — V3.2 Batch 41.3 numerical lifecycle / Exam generation fix (2026-12-03)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Baseline was the user-uploaded `StudyForge-V3.2-Batch-41.2.3-AndroidTest-Compile-Fix.zip`. The user device-tested it and reported: Numerical Draft cards in `Needs review` could not be opened; after setting a template Verified in Library it disappeared from Numerical Practice; Exam displayed raw `{distance}` / `{time}` placeholders and a generic template answer instead of a correct generated numeric question.

The primary persistence defect was a content-block kind case mismatch. `QuestionAuthoringRules.normalizeBlocks()` uppercased `numerical_template` to `NUMERICAL_TEMPLATE`, while the decoder, Question Pack Draft conversion and Library editor compared the kind case-sensitively. The DAO still found the row, but the Kotlin decoder rejected it, causing the Numerical loader to drop it. The old Exam eligibility path also admitted any Numerical type, even without a Verified, decodable template. A further Exam robustness issue was first-seed-only generation and no numeric-entry fallback when MCQ choice labels could not be created.

Batch 41.3 fixes the full lifecycle: legacy uppercase/lowercase block kinds decode; Library normalization writes canonical lowercase and preserves payloads up to 65,536 chars; repository/editor/Question Pack lookups are case-insensitive; Numerical save requires exactly one valid template; Draft review cards open the exact question in the Library editor; Exam requires a Verified and generatable template; deterministic candidate retries produce one coherent attempt with the same seed for prompt, answer and optional choices; numeric-entry fallback is used if MCQ choices cannot be made. Normal numerical retry generation is kept separate from Exam MCQ attempts to avoid changing standard attempt behavior. Details: `V3.2_BATCH_41_3_NUMERICAL_TEMPLATE_LIFECYCLE_FIX.md`.

Verification: all 77 Python verifier scripts in `.github/workflows/android-apk.yml` passed in a clean bounded sweep; the separate scalability benchmark was excluded. The numerical lifecycle verifier passed 15/15, the Study/Exam MCQ-flow verifier passed 11/11, `python3 -m compileall -q tools` passed, and the standalone Kotlin numerical engine/attempt smoke compiled and passed constraint retry, shared prompt/choice/answer seed, 150 m / 10 s = 15 m/s and unit-aware grading. See `BUILD_BATCH41_3_CI_VERIFIER_SWEEP.log`, `BUILD_BATCH41_3_STATIC_CHECKS.log` and `BUILD_BATCH41_3_VERIFICATION_REPORT.md`.

Important limitation: no Gradle executable/wrapper or Android SDK/ADB is available in this environment. Android Kotlin/Compose compilation, lint, JUnit execution, Room instrumentation, APK assembly, emulator and physical-device testing were not run. The new unit and Room regression tests are source additions, not locally executed. Run GitHub Actions on this ZIP and do not claim runtime acceptance until it passes. Then install the APK and test the full numerical lifecycle using the updated regression pack.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, package/signing identity, migrations, FSRS/scheduling and offline-first V3. The original `StudyForge_Plan.txt` remains unchanged with SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 requirements remain planning-only.

---

# Current continuation directive — V3.2 Batch 41.2.2 CI verifier alignment (2026-12-02)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. User supplied the Batch 41.2.1 ZIP and a GitHub Actions failure at `tools/verify_v32_matching_ordering.py`: 26/27 source-contract checks, failing only `exam query includes both advanced formats`.

Root cause was a stale verifier, not a missing Exam production route. Batch 41.2 moved Exam type eligibility into `QuestionFormatRegistry`: Matching and Ordering are both registered with `examSupported = true`; `QuestionRepository` supplies `QuestionFormatRegistry.examSupportedTypes()` to `StudyDao.snapshotStudyQueueIds`; and the Room query filters Exam rows using `lower(q.type) IN (:examSupportedTypes)`. The old verifier incorrectly expected literal names `'Matching', 'Ordering'` in `StudyDatabase.kt`. Updated the verifier to validate the registry declaration, repository wiring and SQL parameterized allow-list.

A proactive audit found the same stale pattern in `tools/verify_v32_image_occlusion.py`, which expected `'Image Occlusion'` directly in `StudyDatabase.kt`. Updated it to confirm the Image Occlusion registry entry (still excluded from Question Pack v1 but supported in Exam), repository allow-list wiring and DAO SQL predicate.

Results: Matching/Ordering 27/27; Image Occlusion 31/31. All 77 Python commands listed in `.github/workflows/android-apk.yml` passed in locally executed batches, including `benchmark_v3_scalability.py`. `python3 -m compileall -q tools` passed. Full log: `BUILD_BATCH41_2_2_CI_VERIFIER_SWEEP.log`; report: `BUILD_BATCH41_2_2_VERIFICATION_REPORT.md`.

Only these two Python verifier scripts, batch documentation/logs and SHA-256 manifest changed. No production Kotlin/SQL, app version/code, Room schema, backup schema, migration, FSRS/scheduling, package/signing identity or original `StudyForge_Plan.txt` changed. Original plan SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

This local check does not constitute Android build acceptance. `gradle`, `./gradlew` and Android SDK/ADB are unavailable here. Android compilation, lint, JUnit, Room instrumentation, APK assembly and device verification were not run. Push this cumulative ZIP and rerun GitHub Actions; continue from any actual Android/Kotlin/JUnit failure without weakening production contracts or merely relaxing source checks.

---

# Current continuation directive — V3.2 Batch 41.2 typed question-format routing (2026-12-01)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user approved a central typed question-format architecture and explicitly requires every future question format to be processed by its own appropriate processor rather than falling through to generic flashcard rendering.

Batch 41.2 adds `QuestionFormatRegistry`, with canonical type, processor identity, destination, Question Pack v1 eligibility and Exam eligibility. The Room standard Review queue now uses a registry-derived allow-list, so Numerical and unknown/unregistered types cannot enter or crowd out ordinary Study queues. Exam uses a separate registry-derived allow-list and retains the multipart-child exception. Hydrated session snapshots are rechecked against the registry. Numerical template blocks are suppressed from generic rich text.

Numerical Practice now loads all numerical templates, including imported Drafts. It separates `Needs review` from `Practice`: Draft templates are listed with equation/variable metadata and instructions to review and verify them in Library; only Verified templates generate randomized values and accept numerical grading. Numerical Practice does not create FSRS reviews. Image Occlusion remains on its existing processor and remains unsupported in Question Pack v1. Multipart and Derivation retain their dedicated processing identities and existing renderer/step paths.

Future format contract: register the canonical type and processor/destination; implement editor, typed codec/content schema, dedicated renderer and answer controls, grading/feedback, import validation and backup/version/analytics preservation as applicable; add unit/Room/accessibility/CI tests. Unknown formats are rejected by Question Pack and excluded from standard Study rather than using generic fallback.

Details: `V3.2_BATCH_41_2_QUESTION_FORMAT_ROUTING.md`; report: `BUILD_BATCH41_2_VERIFICATION_REPORT.md`; static verifier: `tools/verify_v32_question_format_routing.py` (15/15). Targeted Question Pack and numerical integration/practice/accessibility verifiers passed. The full workflow verifier sweep was run in bounded batches; see the verification report for its precise scope. Standalone `kotlinc` registry smoke and SQLite routing-predicate smoke passed. The new Room instrumentation test is added but not run. No Gradle executable/wrapper or Android SDK/ADB is available; do not claim Android/Compose compile, lint, JUnit, Room instrumentation, APK or device verification passed.

Preserve app 2.1.24/code 28, Room 16, backup 15, signing/package identity, migrations, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.1 numerical and multipart correction (2026-12-01)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user tested the Batch 41 Question Pack regression suite on an Android device and supplied screenshots. Evidence showed: (1) the valid numerical test item was rejected with a Java regex syntax error; (2) normal Study displayed the multipart parent placeholder answer instead of the actual child parts; and (3) no numerical item was visible. Source inspection confirmed the first two are production defects. The third also reflected the expected Draft safety rule: imported Question Pack numerical templates are downgraded to `DRAFT`, and Numerical Practice lists only templates marked `VERIFIED`.

Batch 41.1 changes:
- Corrected both numerical placeholder regexes to escape the closing brace in `QuestionPackCodec` validation and `NumericalTemplateEngine` substitution.
- Updated numerical sample prompts so variable units appended by the engine appear once (for example, `100 km`, not `100 km km`). Added a generated prompt/explanation substitution regression test.
- Normal Study now loads `QuestionPartEntity` children for Multipart questions and displays each part prompt/points; revealing the card shows each part's answer and explanation. Exam's existing graded multipart flow remains intact.
- Draft numerical templates now display a local-review/re-verification explanation. Numerical Practice's empty state and Question Pack preview explain that imported numerical templates must be reviewed and marked Verified in the numerical editor before the dedicated practice section will list them.
- Added `samples/studyforge-batch41-regression-suite.sfq.json`, a 17-question suite with a fresh `sfq41b-` ID namespace (so the previously imported Batch 41 test entries do not turn into duplicates), 10 intended-valid questions (one each for all supported types), four intentional invalid entries, one intentional in-pack duplicate, one unsupported Image Occlusion item and one unsupported rich-content block.
- Details: `V3.2_BATCH_41_1_NUMERICAL_AND_MULTIPART_FIX.md`; verification: `BUILD_BATCH41_1_VERIFICATION_REPORT.md` and `BUILD_BATCH41_1_STATIC_CHECKS.log`.

Verification status: the 75 non-benchmark Python verifiers wired into Android CI passed; the dedicated Question Pack verifier passed 27/27; the standalone Kotlin numerical engine smoke compile/run passed; the host SQLite scalability benchmark passed at 10k/50k. These checks do not prove Android Compose compilation or full importer runtime behavior. Gradle, Gradle wrapper, Android SDK and ADB are not available here; JDK 21 is present. Do not claim Android compile, lint, JUnit, Room instrumentation, APK assembly or device checks passed. Next: push this cumulative ZIP, run GitHub Actions, fix any actual Android/JUnit failure, install the built APK, import the new regression suite and verify counts 17 total / 10 valid / 1 intentional in-pack duplicate / 4 invalid / 1 Image Occlusion unsupported / 1 unsupported content block. Confirm Multipart Study shows both child prompts and answers on reveal. Confirm numerical import is Draft, then edit/review and mark its template Verified before testing generated variants in Numerical Practice.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, package/signing identity, existing migrations, FSRS/scheduling and the original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 stays planning-only.

---

# Current continuation directive — V3.2 Batch 41 advanced Question Pack import (2026-12-01)

Continue from this cumulative ZIP. Batch 41 implements the first version of the dedicated `.sfq.json` StudyForge Question Pack format. Details: `V3.2_BATCH_41_ADVANCED_QUESTION_PACK_IMPORT.md`; static verifier: `tools/verify_question_pack.py`; sample: `samples/studyforge-numerical-question-pack.sfq.json`.

The Question Pack root identifier is `studyforge-question-pack`, format version 1. It imports question content only, not backup/application state. It supports Flashcard, MCQ, True/False, Multi-select, Cloze, Matching, Ordering, Numerical, Multipart and Derivation. Image Occlusion is explicitly unsupported by this format and remains on existing mechanisms. Numerical templates use the existing `NumericalTemplateCodec` / `NumericalTemplateEngine` and are validated for expression safety and declared placeholders.

Import is exposed under Backup & Import. The preview separates valid, invalid, duplicate, unsupported Image Occlusion and unknown rich-content block kinds. Confirmed questions are created as Drafts in a Room transaction; IDs already in the database are skipped and never overwritten. Child block/part IDs are regenerated to prevent collisions. The transaction does not touch settings, collections, review logs, scheduling or existing questions. The full-backup schema and importer are unchanged; they continue to require the `app=StudyForge` header and backup schema 1–15.

Verification completed: the new Python static verifier passed 16/16; all 75 non-benchmark Python CI verifiers passed; the existing scalability benchmark passed at 10,000 and 50,000 questions; `python3 -m compileall -q tools` passed; the sample JSON parsed and passed the static shape checks. Full host-side results are in `BUILD_BATCH41_STATIC_CHECKS.log`. Kotlin tests were added but not run. No Gradle executable, wrapper, Android SDK or ADB is available; only JDK 21 is present. Do not claim Android compilation, lint, JUnit, Room instrumentation, APK assembly or device testing passed.

Next required gate: run GitHub Actions and resolve any Kotlin compile, lint or JUnit failures. Then install the resulting APK and test `.sfq.json` import on-device, including duplicate IDs, malformed files, numerical generation, multipart/rich blocks, Image Occlusion rejection, cancel, and transaction failure behavior. V3 acceptance remains open.

Preserve app 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, package/signing identity, existing migrations and original `StudyForge_Plan.txt`. Keep the approved V4 requirements planning-only and do not implement V4 features in this batch.

---

# Current continuation directive — V3.2 Batch 39 derivation validation unit-test fixture correction (2026-11-28)

Continue from this cumulative ZIP; top-level directory remains `StudyForge/`. GitHub Actions reported 245 unit tests with one failure: `QuestionVersionRulesTest.savedVersionValidationRejectsMalformedDerivationAndImageOcclusionContent`, assertion at line 94. Root cause: the fixture `bad|only` is accepted by the current legacy-compatible derivation parser as a title plus nonblank equation, so it is not malformed. Batch 39 changes only that test fixture to `malformed-without-an-equation`, which parses to no steps and should be rejected. Production parser/validator is intentionally unchanged to preserve legacy derivation compatibility. Details: `V3.2_BATCH_39_UNIT_TEST_ASSERTION_FIX.md`.

Static Python source checks and archive/checksum integrity are to be rerun for this batch. Gradle/JUnit execution is not available in this environment; do not claim `:app:testDebugUnitTest` passes until GitHub Actions confirms it. Preserve app 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, package/signing identity, existing migrations, original `StudyForge_Plan.txt`, and approved V4 plan. V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 37 unit-test Kotlin compile-error remediation (2026-11-28)

Continue from this cumulative Batch 37 ZIP. Batch 37 fixes the three missing required `QuestionEntity.answer` constructor arguments in `app/src/test/java/com/studyforge/app/data/QuestionVersionRulesTest.kt` reported by GitHub Actions at `:app:compileDebugUnitTestKotlin`. Details are in `V3.2_BATCH_37_UNIT_TEST_COMPILE_FIXES.md`.

Verification: all 73 non-benchmark Python checks wired into the Android workflow passed in bounded runs; the workflow's scalability benchmark (command 31) was not rerun in this batch. Python `compileall` passed and caches were removed. The actual Gradle unit-test compile and execution were NOT run locally because Gradle/Wrapper and Android SDK are unavailable and only JDK 21 is present. Push this cumulative source and rerun Actions; do not mark the unit-test failure fixed until `:app:compileDebugUnitTestKotlin` and `:app:testDebugUnitTest` pass.

Preserve app 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, package/signing identity, existing migrations and original `StudyForge_Plan.txt`. No production code or schema change in Batch 37. V3 acceptance remains open. Keep approved V4 architecture/specification planning-only and finish V3 acceptance before V4.

---

# Current continuation directive — V3.2 Batch 36 Kotlin compile-error remediation (2026-11-28)

Continue from this cumulative Batch 36 ZIP. It includes the approved V4 product specification and the Batch 35 baseline, plus fixes for the user-reported CI `:app:compileDebugKotlin` errors. Batch 36 changes are documented in `V3.2_BATCH_36_ANDROID_COMPILE_FIXES.md`; the exact 74-command Python workflow transcript is `BUILD_BATCH36_STATIC_CHECKS.log`.

All 74 CI Python checks passed locally after correcting the source and two stale verifier expectations. This is host/source verification only. The actual Android Gradle/Kotlin/Compose/KSP compile and lint were NOT rerun: no Gradle executable or wrapper is available, JDK 17 is absent (only JDK 21 exists), and Android SDK/ADB are absent. The next action is to rerun the real GitHub Actions workflow and confirm `:app:compileDebugKotlin` and `:app:lintDebug` pass. Do not claim the user-reported build failure is closed until this evidence exists.

Continue V3 acceptance after the compile gate: JUnit, Room instrumentation, real backup/export/restore, APK/artifact/signing continuity, and physical-device/TalkBack tests. V3 is not release-ready.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, package/signing identity, existing migration compatibility and original `StudyForge_Plan.txt`. No schema or scheduling change is authorized by this batch. Keep approved V4 requirements planning-only and finish V3 acceptance before V4.

---

# Current continuation directive — V4 product direction recorded (2026-11-28)

The user explicitly approved the product direction in `V4_PRODUCT_ARCHITECTURE_SPEC.md`. Treat its four decisions as V4 product requirements: (1) separately installable plugins, (2) offline AI Import processing plus optional cloud AI, (3) automatic Image Occlusion suggestions plus manual editing, and (4) individual review/approval of every generated question before import into the active library. The spec also records the proposed Core/plugin boundaries, plugin lifecycle/security/data-preservation requirements, and V4.0–V4.6 roadmap.

This is planning documentation only: do not claim these V4 capabilities are implemented. Preserve offline-first V3 behavior. Finish V3 acceptance before starting V4.0. Keep the original `StudyForge_Plan.txt` unchanged; this new spec is a separate planning reference.

Continue to preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, package/signing identity and existing V3 compatibility. No schema or scheduling change is authorized by this V4 plan.

---

# StudyForge V3.2 Batch 35 — Image Occlusion and multipart accessibility (2026-11-28)

Continue from the cumulative Batch 35 source ZIP. Batch 35 adds accessible per-region Study Image Occlusion grading announcements, Exam Image Occlusion label-progress announcements and unanswered/answered field state, plus multipart Exam semantic part headings, radio-choice grouping, free-response state and polite answered-parts count. The Batch 35 verifier passes 12/12 and is wired into CI.

Verification: all 74 Python checks invoked by `.github/workflows/android-apk.yml` passed. The scalability benchmark was completed in a separate bounded run. Three stale source verifiers were updated to reflect current behavior: Cloze import's valid blank-answer Matching rows, multipart heading semantics, and the extra selectable group introduced for multipart options. These are static/source and host benchmark checks, not Android runtime proof.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, package/signing identity and original `StudyForge_Plan.txt`. No schema or scheduling changes in Batch 35.

No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, actual GitHub Actions run, APK or physical-device/TalkBack test was performed. Do not describe the project as release-ready. Continue auditing remaining V3 feature acceptance and prepare real Android test execution; do not claim background work after a response.

Continuation audit (2026-11-28): all 73 non-benchmark Python workflow scripts were independently rerun and passed; the synthetic host SQLite benchmark passed separately at 10k and 50k. `python3 -m compileall -q tools` and ZIP integrity passed. Android toolchain bootstrap was attempted but blocked at APT network access; environment has JDK 21 only, no Gradle/wrapper/SDK/ADB and no `/dev/kvm`. See `V3.2_BATCH_35_ANDROID_TEST_READINESS.md` and the latest `BUILD_STATUS.md` addendum for exact evidence and next steps. The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

--- Previous cumulative handoff notes ---




# StudyForge V3.2 Batch 29 — Numerical template editor accessibility (2026-11-28)

- Continue from the cumulative Batch 29 source ZIP; Batch 28 Library accessibility is included.
- Batch 28: Library result-count polite live announcements, semantic question headings, descriptive Edit/Delete actions with 48dp touch targets, checkbox selected-state descriptions, and polite load-error/empty-result announcements.
- Batch 29: Numerical template editor and seeded preview titles are semantic headings; preview updates announce politely; Draft/Verified status chips expose current status and action intent.
- Added `verify_v32_library_accessibility.py` (10/10) and `verify_v32_numerical_editor_accessibility.py` (8/8), both wired into Android CI static verification.
- Corrected two stale V3.1 verifier assertions to reflect actual deterministic bounded Numerical Practice regeneration and bounded Exam hydration of Numerical + Image Occlusion content.
- V3-specific static verifier group: 43/43 scripts passed. This is source-contract verification only.
- No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, CI run, APK or device test was performed.
- Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling/signing, package identity, and original `StudyForge_Plan.txt`.
- V3 remains source work in progress. V3.0 Android/Room/device performance and migration/backup acceptance, V3.1 numerical acceptance, V3.2 format/accessibility acceptance and V2→V3 transition gates remain open.
- Continue grouped V3 development without requiring a new “next update” prompt. Save every completed batch as a cumulative source ZIP with logs, verifiers, checksums and this handoff. Do not claim background work continues after a response; resume when the user returns.


# Current continuation directive — V3.2 Batch 38 (2026-11-28)

Continue from this cumulative ZIP; its top-level directory is now `StudyForge/` (renamed from `StudyForge-B19/` at the user's request). User reports GitHub Actions failure at `:app:testDebugUnitTest`, but provided only the Gradle task-level summary, with no failing test, assertion, exception or stack trace. Do not guess or edit tests blindly. Ask for the expanded “Run unit tests” failure output or `app/build/reports/tests/testDebugUnitTest/index.html` / `app/build/test-results/testDebugUnitTest/`. The diagnostic request and instructions are in `V3.2_BATCH_38_TEST_FAILURE_DIAGNOSTICS.md`. No source code was changed in Batch 38. Preserve all protected V3 invariants and the approved V4 plan; V3 remains not release-ready.

# Current continuation directive — V3.2 Batch 40 Library bulk-actions usability (2026-11-28)

Continue from the cumulative Batch 40 ZIP. The user tested V3.0 on a phone and reported that Library selection-mode bulk actions (status, difficulty, tags, collections) permanently occupied excessive screen space and overflowed/wrapped, preventing access to controls and question rows. Batch 40 changes `PagedLibraryScreen`: compact selection bar, collapsed-by-default Bulk actions disclosure, bounded vertical scrolling, horizontally scrollable action groups, and auto-collapse/selection clearing after successful actions and on exit/clear. Static verifier `verify_v3_library_bulk_actions_compact.py` is wired into Android CI. No Room schema, backup schema, app version/versionCode, FSRS, scheduling, package/signing identity or original blueprint changes. This is not device-verified; user must install CI APK and test all actions on narrow screens. Preserve V4 requirements as planning-only and continue V3 acceptance.

# CI follow-up — Batch 41.2 multi-select Exam eligibility verifier correction (2026-12-02)

GitHub Actions reported 20/21 checks in `tools/verify_v32_multiselect.py`, with only `Exam eligibility includes multi-select` failing. Inspection of the actual Batch 41.2 source confirmed this was a stale static-verifier expectation, not a missing production eligibility rule: Batch 41.2 moved Exam-supported types into `QuestionFormatRegistry`; `Multi-select` is registered with `examSupported = true`; `QuestionRepository` passes `QuestionFormatRegistry.examSupportedTypes()` into the Room DAO; and the DAO SQL filters Exam rows using `lower(q.type) IN (:examSupportedTypes)`. The old check incorrectly expected the literal `'Multi-select'` in `StudyDatabase.kt`, despite the registry-driven architecture.

Updated `tools/verify_v32_multiselect.py` to assert the central registry declaration and the registry-to-repository-to-SQL wiring. The focused verifier now passes 22/22. No production Kotlin, database schema, migration, backup, FSRS, scheduling, app version, signing identity or original plan changes were made. This correction only aligns the CI source contract with the approved typed-format registry design.

The supplied CI log also reports the preceding migration/backup group 11/11 and multipart result group 11/11 passing. This follow-up locally reran the corrected multi-select verifier; it did not rerun Android Gradle compilation, lint, JUnit, Room instrumentation or a complete GitHub Actions workflow. Push this ZIP and rerun Actions to confirm the workflow is green.

# CI follow-up — Batch 41.2.3 Android test compilation fix (2026-12-02)

GitHub Actions failed compiling `StudyDatabaseRuntimeTest.kt` because `assertFalse` was used at lines 421 and 423 without importing it. Batch 41.2.3 adds `import org.junit.Assert.assertFalse`. This is test-only; no production behavior or protected project invariant changed. The source-level import/use consistency was checked locally, but Android test compilation and Room instrumentation were not runnable locally. Push the cumulative ZIP and rerun Actions; do not claim Batch 41.2 accepted until `:app:compileDebugAndroidTestKotlin` and the Room runtime tests pass.


## Latest follow-up — Batch 41.3.1
The GitHub Actions Kotlin compile error in `NumericalPracticeScreen.kt` was caused by missing imports for Compose semantics properties `role` and `contentDescription`. Both imports have been added. The Draft card still uses `Modifier.clickable` and retains its accessible button role and description. No Android build is claimed locally; rerun GitHub Actions to confirm.

# Current continuation directive — V3.2 Batch 41.5 overlay navigation (2026-12-03)

Continue from cumulative Batch 41.5. The user rejected Batch 41.4's permanent left NavigationRail because it narrowed the content pane and caused Library text and controls to wrap vertically. The user specifically wants file-manager-style three-dot menus that overlay content when opened and do not reserve a permanent rail/bottom-bar area.

Batch 41.5 removes the NavigationRail and persistent bottom navigation. Global destinations are in a top-right three-dot menu; on Study that button floats over the workspace and does not reserve a toolbar row. A separate top-left Study three-dot menu contains Review/Numerical Practice, all Study queue modes, saved-session selection/edit/delete and Save current session. Library and all destinations regain full content width. Current/next rich-content preloading and question scroll reset remain in place.

Important: user specifically objected to the prior left-rail layout; do not reintroduce a permanent rail or bottom navigation unless explicitly requested. Prefer overlay menus. Verify Library full-width layout on a narrow phone, menu dismissal, destination changes, Review/Numerical Practice switching, all nine queue modes, saved-session load/edit/delete/save and FAB access. Then test rapid transitions across Matching, MCQ, Multipart and rich-content cards for flicker. Android compile/device testing remains outstanding because this environment has no Gradle, wrapper or Android SDK.

Preserve app version 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, migrations, signing/package identity, offline-first behavior and original `StudyForge_Plan.txt`; V4 capabilities remain planning-only. V3 is not release-ready until Android/JUnit/Room/APK/device acceptance passes.

# Current continuation directive — V3.2 Batch 41.6 Study question loading recovery (2026-12-03)

Continue from Batch 41.6 cumulative ZIP. The user approved Batch 41.5's file-manager-style three-dot overlay navigation and full-width layout; preserve it exactly. The latest device screenshot shows a Multipart card's parent prompt visible while multiple progress bars remain on screen. The user reports loading sometimes takes too long or appears stuck.

Batch 41.6 keeps the bounded cache at the visible + next question but loads each card's content blocks and Multipart parts concurrently. Each Room payload fetch has a 10-second timeout. Query errors/timeouts set visible recoverable error state instead of an indefinite spinner; Retry invalidates and reloads just the active card. The two separate progress indicators are replaced by one combined loading indicator. Parent coroutine cancellation is propagated on navigation.

The new `tools/verify_study_question_loading.py` is wired into `.github/workflows/android-apk.yml`. It passes 10/10; `verify_study_ui_performance.py` passes; all 79 Python verifier/benchmark commands in the current workflow passed in bounded groups. See `BUILD_BATCH41_6_VERIFICATION_REPORT.md` and `BUILD_BATCH41_6_CI_VERIFIER_SWEEP.log`.

Still pending: GitHub Actions Android lint and Kotlin/Compose compile, JUnit, Room instrumentation, APK assembly, and on-device tests measuring whether the loading state resolves promptly under normal and slow database conditions. Verify the Retry path after a simulated query failure if feasible. Do not claim the loading fix device-confirmed until user tests it. No Gradle/Android SDK/ADB was available locally.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, migrations, signing/package identity, offline-first behavior and `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 capabilities remain planning-only and V3 is not release-ready pending Android and device acceptance.


# Current continuation directive — V3.2 Batch 41.7 format renderer and loading regression (2026-12-03)

Continue from the cumulative Batch 41.7 ZIP. The user says Batch 41.6 still appeared stuck and suspects formats may not render; they explicitly requested testing all formats. Preserve the accepted full-width workspace with overlay three-dot navigation; do not restore a permanent rail or bottom bar.

Batch 41.7 fixes a remaining loading gate. A slow optional rich-content query no longer blocks the base question card or its answer controls. Multipart child-part rows are committed before waiting for supplemental content, and the parent prompt remains usable while parts are pending. Multipart loading/error/retry is confined to its parts area. Bitmap decoding for rich-content images and Image Occlusion diagrams runs off the Compose main thread. Bounded current/next cache, finite query deadlines and visible Retry behavior remain.

Added `StudyQuestionFormatRenderingTest.kt` with 15 Compose instrumentation tests: all 11 registry formats (Flashcard, MCQ, True/False, Multi-select, Cloze, Matching, Ordering, Multipart, Derivation, Numerical Practice and Image Occlusion) plus slow optional-content, slow Multipart-part, Multipart-before-stalled-content, and failed-read Retry/recovery cases. The tests are wired into the existing Android emulator `connectedDebugAndroidTest` job. **They have not been executed locally and must pass in GitHub Actions.**

All 80 Python CI verifier/benchmark commands passed in four groups of 20. Focused verifiers: loading 19/19, format rendering 21/21, Question Pack 27/27, typed routing 15/15, numerical integration 10/10, numerical Study/Exam flow 11/11 and Batch 7 readiness 9/9. Python compileall and standalone Kotlin `BoundedLoad` success/timeout/cancellation smoke passed.

Not run: Android lint, Kotlin/Compose compilation, unit tests, Room instrumentation, new Compose instrumentation tests, APK assembly or phone tests. This environment has no Gradle executable/wrapper or Android SDK/ADB. Ask the user to push this ZIP and provide GitHub Actions output. When CI succeeds, the device test should rapidly navigate all 11 formats, particularly Multipart and Image Occlusion; confirm no indefinite loading, retry after a forced failure, and smooth image decode.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, migrations, FSRS/scheduling, signing/package identity, offline-first behavior and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 is not release-ready pending Android CI and physical-device acceptance.


# Current continuation directive — V3.2 Batch 41.7.1 Compose test compile fix (2026-12-03)

Continue from cumulative Batch 41.7.1. GitHub Actions for Batch 41.7 failed compiling `StudyQuestionFormatRenderingTest.kt` because Compose test assertion and helper symbols were unresolved. Batch 41.7.1 adds explicit `androidTestImplementation("androidx.compose.ui:ui-test")` alongside `ui-test-junit4`, removes invalid imports for `waitUntil` and `fetchSemanticsNodes` (these are rule/collection members), and keeps assertion imports/tests. No production code changed. Verify the focused Python renderer verifier and ZIP integrity; Android test compilation and all instrumentation remain pending GitHub Actions. Preserve Batch 41.7's all-format renderer/loading fixes and accepted full-width overlay navigation. Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 is not release-ready pending Android CI and device acceptance.


# Current continuation directive — V3.2 Batch 41.7.2 Compose assertion import fix (2026-12-03)

Continue from Batch 41.7.2. GitHub Actions still reported unresolved imports `androidx.compose.ui.test.assertExists` and `assertDoesNotExist` in `StudyQuestionFormatRenderingTest.kt`. They are SemanticsNodeInteraction member functions; remove their top-level imports and preserve `.assertExists()` / `.assertDoesNotExist()` calls. Batch 41.7.2 changes only those imports and verifier/report/changelog/handoff metadata. Preserve all 15 Compose tests and all Batch 41.7 renderer behavior. Android compilation remains pending CI. Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, migrations, FSRS, offline-first behavior and original plan hash `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.
\n\n# Current continuation directive — V3.2 Batch 41.7.3 optional-content failure isolation (2026-12-03)\n\nContinue from Batch 41.7.3. CI ran 31 Compose tests; 30 passed and only `failedOptionalContentLoadShowsRetryAndRecovers` failed after 10 seconds. The test expected a retry button for a Flashcard when its optional rich-content query failed. Batch 41.7.3 fixes production behavior so optional rich-content errors do not block standard question formats; retry UI remains for Derivation, Image Occlusion, Numerical content and Multipart parts. It replaces the stale test with `failedOptionalContentLoadDoesNotBlockBaseQuestion`, asserting `Show answer` remains available and no retry is shown. Run focused verifier and ZIP integrity; Android CI remains pending. Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, original StudyForge_Plan.txt SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`, full-width layout and overlay navigation. V4 remains planning-only.\n

# Current continuation directive — V3.2 Batch 41.7.4 Derivation retry and UI audit (2026-12-06)

The user's CI report showed one timeout in `failedRequiredDerivationContentCanBeRetried` during a 32-test Android Compose run. Batch 41.7.4 adds stable test tags for required-content error/retry controls and strengthens retry testing so the second read returns a valid Derivation block and the interactive step is rendered. The production contract remains: ordinary supplemental-content failures are non-blocking; Derivation, Image Occlusion and Numerical content failures retain retry.

The current Batch 41.5 overlay navigation/full-width layout was reviewed in source and remains intact: no persistent rail or bottom bar; app menu at Study top-right, Study menu at top-left; question workspace remains a one-card vertical scroll. This is not a device visual check.

All 79 non-benchmark Python workflow commands passed in bounded groups, along with focused Study, navigation, Derivation checks and `python3 -m compileall -q tools`. No Gradle/Wrapper or Android SDK/ADB is available; Android compilation, lint, JUnit, Room/Compose instrumentation, APK and physical-device acceptance remain pending GitHub Actions. Preserve app 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, signing/package identity, offline-first behavior and the original `StudyForge_Plan.txt` hash. V4 remains planning-only.
