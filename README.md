## Latest source update — V3.10 Batch 43.05

## V3.10 Batch 43.05 — optional-content retry test diagnostics (2026-12-30)

- Latest supplied Actions log archive: `logs_142801156872.zip`, SHA-256 `d519cf9932fd4c2dd8692cc4ac57f27b387f6d81a35bc19cd1ad52054fe8004a`; preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`.
- CI run checked out commit `977127e494e22f8a3172dbc77b9784070563a6da`. Android 15 connected suite ran 117 tests: 116 passed, 1 failed in `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry` with a generic 10-second Compose timeout. The uploaded archive did not include the XML test report or a stack frame identifying which wait failed. Do not infer a production UI defect from this evidence.
- Updated the focused Compose regression to exercise the actual Flashcard answer while optional content is pending; capture the expected `LOAD_ERROR`; name each asynchronous checkpoint (loader start, failure recorded, retry affordance, second attempt, successful content); and include attempt/failure state plus a recursive semantics snapshot in timeout diagnostics.
- Preserved the controlled first-failure gate and strict success checks: the retry must load the supplemental block, remove the retry affordance, preserve the revealed answer, and result in exactly two loader attempts.
- Added `verify_batch_43_05_retry_diagnostics.py` and registered it in CI. Updated the current-handoff verifier and Batch 43.04 regression guard for the new test contract and exact Batch 43.05 ZIP identity.
- No production StudyScreen change was made: the available log does not establish that the production retry UI is defective. No runtime tests were deleted; the 116 passing connected tests and migration/backup coverage remain intact.
- The supplied run measured lint 43s, JVM unit tests 12s, and connected Android tests 3m18s. Instrumentation APK verification/build was about 2m11s. This is cached CI timing, not proof of a faster future build. The 205 existing Python verifier commands remain; this batch adds one focused guard.
- Local source/static checks can be run for this batch, but Android/Kotlin compilation, JVM execution on this changed source, emulator execution, APK assembly, signing continuity and physical-device acceptance are **not yet verified**. V3.9 remains OPEN pending a successful exact-source CI run; V3.10 physical-device acceptance remains pending.

## Latest source update — V3.10 Batch 43.04

## V3.10 Batch 43.04 — CI verifier repair and test-suite review (2026-12-30)

- Latest supplied Actions run: `52794650073`; checkout `e6e4db6e2783ea9b6d86f395497e4f259a2c165e`.
- Exact supplied log is preserved at `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 `e5be22febad0b624eec397e69f3d1bd99449d7c20925feff19d1235393571911`).
- CI reached the static verifier stage. The V3.9 checkpoint passed **36/36**. The final V3 acceptance verifier failed **2/179**: stale current ZIP identity and an obsolete optional-content retry assertion that still expected the old message-only `waitUntil` implementation.
- Corrected the handoff verifier's batch/ZIP identity to this cumulative delivery and updated the retry regression assertion to verify the current `CompletableDeferred` handshake, explicit failure release, retry disappearance, and exactly two loader attempts.
- Added `verify_batch_43_04_regressions.py` and registered it in CI to prevent either stale-verifier regression.
- Test-suite review: retained functional JVM and Android connected tests, migration/backup contracts, and current V3.9 coverage. Removed no runtime regression tests because the supplied log contains no evidence that any are redundant or safe to delete. The stale historical source assertion was replaced, not kept as a duplicate.
- Build-time note: this run stopped before Gradle tasks; therefore it provides no measured Gradle/build duration. CI still has 205 pre-existing Python verifier commands; this batch adds one small guard. We did not weaken Android test coverage or remove migrations/backup checks to chase an unmeasured runtime.
- No Android connected-test, Room benchmark, APK, signing, or physical-device result is claimed for Batch 43.04. V3.9 remains OPEN pending exact-source CI evidence; V3.10 physical-device acceptance remains pending.

# StudyForge

**Latest CI:** Batch 43.10, run `52956894754` — reported successful build in 5m27s. See [`BUILD_STATUS.md`](BUILD_STATUS.md) and the concise [CI review](evidence/V3_10_CI_run_52956894754_review.md). Raw CI logs are not packaged; durable summaries and relevant benchmark evidence are retained.
Batch 42.86: removed the instrumentation Context.filesDir setup precondition after Actions checkout 62c898d4d84caea21dfcf227861aab40c18d44bb showed 15 StudyDatabaseRuntimeTest cases aborting in @Before. The benchmark now writes optional report files through the target-app Context and keeps marker-first collection with both-package fallback diagnostics. Exact ZIP-to-commit mapping is unproven; V3.9 remains OPEN.

StudyForge is an offline-first Android question library and learning app built with Kotlin, Jetpack Compose, Room, and deterministic study/review logic.

## Current source baseline

- Development baseline: **V3.2 Batch 42.84** (2026-12-29).

- App identity: **2.1.24**, version code **28**.
- Room schema: **17**; JSON backup schema: **15**.
- Current development line: **V3.2, Batch 42.84**. Batch 42.84 corrects a handoff consistency guard that expected a batch label where the handoff records the exact current ZIP filename. Actions run 52593057104 stopped before Gradle after 178/179 source checks; no Android connected-test, Room benchmark, APK or signing result is claimed from that run. V3.9 remains open pending a clean exact-source run and artifact inspection. V3 remains incomplete and unreleased; V3.10 physical-device acceptance remains mandatory.
- V3 is **not accepted or released**. Android compilation, JUnit, Room instrumentation, lint, APK assembly, GitHub Actions confirmation, and final device acceptance remain required.
- Heavy Android verification checkpoints remain V3.5 and V3.9; consolidated phone acceptance remains V3.10.
- V4 is planning-only.

The original `StudyForge_Plan.txt` is preserved unchanged. Its SHA-256 is `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Start here

1. `HANDOFF_FOR_NEW_CHAT.md` — current continuation instructions and constraints.
2. `COMMON_BUGS.md` — mandatory regression-prevention rules and confirmed recurring bug patterns.
3. `PROJECT_PLAN.md` and `VERSION_3_DELIVERY_PLAN.md` — product scope, release sequence, and acceptance requirements.
4. `ROADMAP.md` and `IMPLEMENTATION_STATUS.md` — current work and implementation boundaries.
5. `BUILD_STATUS.md` and `DEVELOPMENT_LOG.md` — actual checks performed, results, decisions, and known blockers.
6. `TESTING_STRATEGY.md` and `TOOLING.md` — verification cadence and reproducible build environment.

`CHANGELOG.md` is the release history. `SIGNING_SETUP.md` documents signing setup. `THIRD_PARTY_NOTICES.md` contains required notices.

## Documentation policy

The project root contains only active project documents. Per-batch notes and build reports are consolidated in [`docs/archive/LEGACY_BATCH_RECORDS.md`](docs/archive/LEGACY_BATCH_RECORDS.md). Supporting acceptance checklists and historical technical audits are under `docs/reference/`. Do not add a new Markdown file or raw test log for every batch. Append durable progress to `DEVELOPMENT_LOG.md`, actual verification evidence to `BUILD_STATUS.md`, and release-level user-visible changes to `CHANGELOG.md` when appropriate. Raw command output is temporary unless it diagnoses an active failure that cannot be summarized.

## Build

Open the project in a compatible Android Studio installation or use the pinned Gradle Wrapper and Android SDK described in `TOOLING.md`. CI is defined in `.github/workflows/android-apk.yml`. Never treat local static Python checks as proof of Android/Kotlin compilation or runtime success.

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
