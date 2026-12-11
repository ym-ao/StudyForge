# Consolidated historical batch records

> This file preserves the original per-batch Markdown notes, verification reports, and previous handoff directives in one searchable archive. The individual files were consolidated to keep the project root small. Raw `.log` transcripts were generated verification output and are not retained in the source ZIP; durable results and verification boundaries remain in `BUILD_STATUS.md` and `DEVELOPMENT_LOG.md`.

## Archive index

### Original file: `BUILD_BATCH41_10_VERIFICATION_REPORT.md`

# Batch 41.10 verification report

- `verify_v32_forgotten_recovery_queue.py`: 16/16 passed.
- `verify_v32_forgotten_recovery_context.py`: 7/7 passed.
- `verify_navigation_layout.py`: passed.
- `verify_study_ui_performance.py`: passed.
- `python3 -m compileall -q tools`: passed.
- Original plan checksum: verified unchanged.
- Android compile/lint/JUnit/Room instrumentation/Compose instrumentation/APK/device checks: not run locally; GitHub Actions required.

---

### Original file: `BUILD_BATCH41_11_VERIFICATION_REPORT.md`

# Batch 41.11 verification report

- `tools/verify_v32_forgotten_recovery_queue.py`: 17/17 PASS.
- `tools/verify_v32_forgotten_recovery_context.py`: 7/7 PASS.
- `tools/verify_navigation_layout.py`: PASS.
- `tools/verify_study_ui_performance.py`: PASS (static checks; not runtime performance proof).
- `tools/verify_release_2_1_24.py`: PASS.
- `tools/verify_v2_source_integrity.py`: PASS.
- `tools/verify_backup_schema_15.py`: PASS.
- `python3 -m compileall -q tools`: PASS.
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).
- ZIP integrity: verified after archive creation.

Android Gradle/Kotlin/Compose compile, lint, JUnit, Room instrumentation, APK assembly and device tests are not available locally and remain pending GitHub Actions. The new Room regression is added to the existing `StudyDatabaseRuntimeTest` suite and must pass there. Static source checks do not establish runtime behavior.

---

### Original file: `BUILD_BATCH41_12_VERIFICATION_REPORT.md`

# Batch 41.12 verification report

- `tools/verify_v32_forgotten_recovery_queue.py`: 18/18 PASS.
- `tools/verify_v32_forgotten_recovery_context.py`: 7/7 PASS.
- `tools/verify_navigation_layout.py`: PASS.
- `tools/verify_study_ui_performance.py`: PASS (static source checks; not runtime performance proof).
- `tools/verify_release_2_1_24.py`: PASS.
- `tools/verify_v2_source_integrity.py`: PASS.
- `tools/verify_backup_schema_15.py`: PASS.
- `python3 -m compileall -q tools`: PASS.
- Original `StudyForge_Plan.txt` SHA-256 preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room instrumentation, APK assembly and device tests are not available locally and remain pending GitHub Actions.

---

### Original file: `BUILD_BATCH41_1_VERIFICATION_REPORT.md`

# V3.2 Batch 41.1 verification report

Date: 2026-12-01

## User-reported defects addressed

1. **Valid numerical question was rejected.** The Batch 41 regex literals escaped `{` but not `}`, so Java's regular-expression parser rejected the pattern before placeholder validation/substitution could run. Both sites now escape both braces. A unit-test regression asserts that generated prompt and explanation text have every declared placeholder substituted.
2. **Multipart Study card showed its parent placeholder answer.** Normal Study previously did not hydrate `question_parts`; only Exam did. Study now loads ordered part rows and shows each part prompt and points, then each answer and explanation when the learner reveals the card.
3. **No numerical practice item appeared.** The valid numerical fixture was being rejected. After that is fixed, imported numerical templates still remain `DRAFT` by design; Numerical Practice only lists locally `VERIFIED` templates. The app now explains how to review and mark an imported template Verified before practice. It does not silently trust a source-pack Verified flag.

## Changes

- `app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt`
- `app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt`
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt`
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt`
- `app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt`
- `app/src/main/java/com/studyforge/app/ui/NumericalTemplateEditor.kt`
- `app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt`
- `app/src/test/java/com/studyforge/app/data/QuestionPackCodecTest.kt`
- `tools/verify_question_pack.py`, `tools/verify_v31_study_mcq_flow.py`, `tools/verify_v32_study_feedback_accessibility.py`
- `samples/studyforge-numerical-question-pack.sfq.json`
- New `samples/studyforge-batch41-regression-suite.sfq.json` (17 entries)
- `HANDOFF_FOR_NEW_CHAT.md`, `CHANGELOG.md`, `BUILD_STATUS.md`, `IMPLEMENTATION_STATUS.md`

## Checks actually performed

- Android workflow Python source verifiers: **75/75 passed** in bounded runs, excluding the dedicated scalability benchmark command.
- Dedicated Question Pack verifier: **27/27 passed**.
- Standalone Kotlin compile/run of production `NumericalTemplateEngine.kt`: passed. It generated 50 km/h from 100 km / 2 h and substituted prompt/explanation placeholders without duplicated units.
- Host Python SQLite scalability benchmark: passed at 10,000 and 50,000 synthetic rows. This is not Android Room/device performance evidence.
- `python3 -m compileall -q tools`: passed.
- Full static detail: `BUILD_BATCH41_1_STATIC_CHECKS.log`; synthetic host SQLite benchmark detail: `BUILD_BATCH41_1_BENCHMARK.log`.
- Protected original plan SHA-256: matches expected value.
- Archive integrity and final ZIP SHA-256 are recorded in the delivery message and `SHA256SUMS.txt` covers project files.

## Not run

- `:app:compileDebugKotlin`, `:app:lintDebug`, `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest`, APK assembly.
- Full Android runtime execution of `QuestionPackCodec.preview` / Room import transaction.
- Emulator, device import, multipart Study UI verification, Numerical Practice regeneration after local verification, TalkBack.

Reason: no Gradle executable, no Gradle wrapper, no Android SDK/ADB are present; JDK 21 only. Do not infer Android compilation or JUnit success from static checks or the standalone pure-Kotlin engine smoke.

## Expected device regression result

For `samples/studyforge-batch41-regression-suite.sfq.json`: 17 entries; fresh `sfq41b-` IDs; 10 intended-valid; 1 deliberate in-pack duplicate; 4 invalid; 1 unsupported Image Occlusion; 1 unsupported content block. This is the fixture's expected classification after the regex fix, not yet an observed post-fix Android result.

After import, all questions are Draft. The numerical template must be reviewed and marked Verified in its editor before appearing in Numerical Practice. In normal Study, a Multipart card should show both part prompts and, after reveal, both part answers and explanations. Exam should continue to grade each part separately.

## Protected invariants

- app version 2.1.24 / versionCode 28
- Room schema 16 / backup schema 15
- package identity, signing identity, migrations and FSRS/scheduling unchanged
- original `StudyForge_Plan.txt` unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`)
- V4 remains planning-only

V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_21_VERIFICATION_REPORT.md`

# Batch 41.21 verification report

Date: 2026-12-09  
Source baseline: cumulative `StudyForge/` project from Batch 41.20, with Batch 41.21 changes applied.

## Changes checked

- Centralized collection deletion in `StudyDao.deleteCollectionAndDetachSavedSessions`, annotated with Room `@Transaction`.
- Collections UI delegates to that DAO operation.
- Successful deletion and Forgotten recovery runtime regressions use the production DAO operation.
- Added Room regression for duplicate deletion, unknown collection ID, retained saved-session filters, and retained membership links after close/reopen.
- Preserved the failure-injection rollback regression after the actual collection cascade.
- Added the new static verifier to `.github/workflows/android-apk.yml`.

## Lightweight verification results

| Check | Result |
|---|---:|
| `verify_v32_collection_delete_operation.py` | 14/14 |
| `verify_v32_collection_delete_link_atomicity.py` | 13/13 |
| `verify_v32_saved_session_collection_delete_rollback.py` | 11/11 |
| `verify_v32_saved_session_collection_delete_scope.py` | 12/12 |
| `verify_v32_forgotten_deleted_collection_recovery.py` | 10/10 |
| `verify_v32_forgotten_saved_session_filter_roundtrip.py` | 10/10 |
| `verify_v32_saved_session_lifecycle.py` | 9/9 |
| `verify_v32_forgotten_recovery_queue.py` | 19/19 |
| `verify_v32_forgotten_recovery_context.py` | 7/7 |
| `verify_navigation_layout.py` | 3/3 |
| `verify_release_2_1_24.py` | Passed |
| `verify_v2_source_integrity.py` | Passed; instrumentation limitation reported by verifier |
| `python3 -m compileall -q tools` | Passed |

The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Environment and unrun gates

- Java available: OpenJDK 21.0.12.1. Project tooling documentation specifies JDK 17; no JDK 17 installation was verified.
- Global Gradle: unavailable.
- Gradle Wrapper: absent.
- Android SDK `sdkmanager`: unavailable.
- ADB: unavailable.
- Android Kotlin/KSP compilation, Room instrumentation, lint, JUnit, APK assembly, emulator and physical-device checks: **not run**.
- GitHub Actions remains the Android runtime/build gate. No claim is made that the new Room test compiles or passes until CI runs it.
- The supplied project archive is not a Git checkout, so `git diff --check` / `git status` cannot be used in this workspace.

## Preserved invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and original plan checksum remain unchanged by the scoped edits. User phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_22_VERIFICATION_REPORT.md`

# Batch 41.22 verification report

Date: 2026-12-09  
Source baseline: cumulative Batch 41.21 project.

## Changes

- Added stable-ID reconciliation for collection references in restored saved study sessions.
- Preserved collection links when the collection has been renamed (same ID).
- Cleared only orphaned collection references when the referenced ID is absent after collection import.
- Kept unrestricted sessions unchanged and preserved all non-collection preset fields.
- Reused the reconciliation rule in the production backup import path after collection upsert.
- Added two JVM unit tests and a 13-check static verifier registered in Android CI.
- Backup schema remains 15; no migration or schema change.

## Focused static verification

| Check | Result |
|---|---:|
| Saved-session collection restore verifier | 13/13 |
| Atomic collection-delete operation | 14/14 |
| Collection-delete membership-link atomicity | 13/13 |
| Collection-delete rollback | 11/11 |
| Collection-delete scope | 12/12 |
| Forgotten deleted-collection recovery | 10/10 |
| Forgotten saved-session filter round-trip | 10/10 |
| Python compileall (`tools/`) | Passed |

The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Environment and limitations

OpenJDK 21.0.12.1 is available; the project specifies JDK 17. Global Gradle, Gradle Wrapper, Android SDK tools and ADB are unavailable. Kotlin/JVM JUnit, Android/KSP compilation, Room instrumentation, lint, APK assembly, emulator and physical-device checks were not run locally. The newly added JVM tests are source-added but not executed. GitHub Actions must run the Android build and test suite. No phone testing was performed.

## Protected invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum remain unchanged. Personal testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_23_VERIFICATION_REPORT.md`

# Batch 41.23 verification report

Date: 2026-12-09  
Source baseline: cumulative Batch 41.22 project.

## Changes

- Added `BackupCollectionIdentityRules` to validate imported collection identity before the backup transaction can mutate stored data.
- Rejects blank collection IDs and duplicate stable IDs, including duplicate IDs paired with conflicting display names.
- Allows duplicate display names when the underlying stable IDs differ; names are labels, not identity.
- Integrated validation immediately after parsing backup collections and before entering the database import transaction.
- Added two JVM unit-test sources and `tools/verify_v32_backup_collection_identity.py` (10 static checks) to Android CI.
- Existing collection upsert/merge semantics, saved-session reconciliation, backup schema 15, Room schema 17, migrations and FSRS behavior remain unchanged.

## Focused static verification

| Check | Result |
|---|---:|
| Backup collection identity verifier | 10/10 |
| Saved-session collection restore verifier | 13/13 |
| Atomic collection-delete operation | 14/14 |
| Collection-delete membership-link atomicity | 13/13 |
| Collection-delete rollback | 11/11 |
| Collection-delete scope | 12/12 |
| Forgotten deleted-collection recovery | 10/10 |
| Python compileall (`tools/`) | Passed |

The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Environment and limitations

OpenJDK 21.0.12.1 is available; the project specifies JDK 17. No Gradle executable, Gradle Wrapper, Android SDK tools or ADB are available. The new JVM tests are source-added but not executed locally. Kotlin/Compose compilation, Android/KSP compilation, Room instrumentation, lint, APK assembly, emulator and physical-device checks were not run. GitHub Actions remains the runtime gate. No phone testing was performed.

## Protected invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum remain unchanged. Personal testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_24_VERIFICATION_REPORT.md`

# V3.2 Batch 41.24 — Backup collection membership-link integrity

Date: 2026-12-09  
Source baseline: cumulative Batch 41.23 project.

## Changes

- Added `BackupCollectionLinkRules` to validate collection membership links against the merged database state during backup import.
- Rejects blank question IDs, blank collection IDs, links to questions that do not exist after the incoming questions have been merged, and links to collections that do not exist after collection upsert.
- Validation runs inside the existing `database.withTransaction` after question and collection upserts. Any invalid reference raises a clear import error and rolls back the entire transaction, including those earlier upserts.
- This intentionally permits links to either records supplied by the backup or records already present on the device; it does not incorrectly assume every link target must be included in the archive.
- Duplicate `(questionId, collectionId)` links are deduplicated in first-seen order before insertion.
- Added four JVM unit tests and `tools/verify_v32_backup_collection_link_integrity.py` (15 checks) to Android CI.
- Updated the older Forgotten backup round-trip source verifier to assert the current shared stable-ID reconciliation rule introduced in Batch 41.22; its previous string assertion described an obsolete inline implementation.

## Focused static verification

| Check | Result |
|---|---:|
| Backup collection membership-link integrity | 15/15 |
| Backup collection identity | 10/10 |
| Saved-session collection restore | 13/13 |
| Atomic collection-delete operation | 14/14 |
| Collection-delete membership-link atomicity | 13/13 |
| Collection-delete rollback | 11/11 |
| Collection-delete scope | 12/12 |
| Forgotten deleted-collection recovery | 10/10 |
| Saved Forgotten-session filter round-trip | 10/10 |
| Forgotten backup round-trip | 10/10 |
| Python compileall (`tools/`) | Passed |

The protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Environment and limitations

OpenJDK 21.0.12.1 is available; the project specifies JDK 17. No Gradle executable, Gradle Wrapper, Android SDK tools or ADB are available. JVM unit tests were added but not executed locally. Kotlin/Compose compilation, Android/KSP compilation, Room instrumentation, lint, APK assembly, emulator and physical-device checks were not run. GitHub Actions remains the runtime gate. No phone testing was performed. A broad run of every `verify_v32*.py` script exceeded the available command time; all focused checks listed above completed successfully.

## Protected invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum remain unchanged. Personal testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_25_VERIFICATION_REPORT.md`

# V3.2 Batch 41.25 — Backup review-history integrity

Date: 2026-12-09  
Source baseline: cumulative Batch 41.24 project.

## Implementation

- Added `BackupReviewLogRules` for backup review-history validation.
- Rejects blank review-log IDs, blank question IDs, duplicate incoming review-log IDs, and references to questions absent from the merged database state.
- Protects existing review-history identity: an imported review-log ID may update the same question's record (idempotent restore), but cannot overwrite a record belonging to a different question.
- Validation executes inside the existing backup `database.withTransaction` after question upserts and before review logs are inserted. Invalid history aborts the transaction, rolling back all earlier writes in the same restore.
- Added five JVM unit-test cases and `tools/verify_v32_backup_review_log_integrity.py` (16 static contract checks) to Android CI.
- No schema, migration, backup-format, FSRS, scheduling, UI, or release-identity changes.

## Focused verification

| Check | Result |
|---|---:|
| Backup review-log integrity | 16/16 |
| Backup collection membership-link integrity | 15/15 |
| Backup collection identity | 10/10 |
| Saved-session collection restore | 13/13 |
| Advanced backup integrity | 12/12 |
| Backup round-trip acceptance | 13/13 |
| Forgotten backup round-trip | 10/10 |
| Python compileall (`tools/`) | Passed |

Original `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Environment and limitations

The current environment has OpenJDK 21.0.12.1 while the project specifies JDK 17. No global Gradle executable, Gradle Wrapper, Android SDK tools, or ADB are available. The added JVM unit tests were not executed locally. Kotlin/Compose/KSP compilation, Room instrumentation, lint, APK assembly, emulator tests, GitHub Actions, and physical-device tests were not run in this session. Static source verifiers are not substitutes for those runtime gates.

## Protected invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, existing migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and original plan checksum remain unchanged. User phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_26_VERIFICATION_REPORT.md`

# Batch 41.26 verification report

- `verify_v32_backup_exam_attempt_integrity.py`: 15/15
- `verify_v32_backup_review_log_integrity.py`: 16/16
- `verify_v32_backup_collection_link_integrity.py`: 15/15
- `verify_v32_backup_collection_identity.py`: 10/10
- `verify_v32_saved_session_collection_restore.py`: 13/13
- `verify_v32_backup_round_trip_acceptance.py`: 13/13
- `verify_v32_forgotten_backup_roundtrip.py`: 10/10
- `python3 -m compileall -q tools`: passed
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged)

Total focused static source-contract checks: **92/92 passed**.

Not run locally: JVM JUnit execution; Android/KSP compilation; Room instrumentation; lint; APK assembly; emulator; physical-device tests. Environment has OpenJDK 21 only, no Gradle/Wrapper, and no Android SDK/ADB. GitHub Actions is the runtime gate.

---

### Original file: `BUILD_BATCH41_27_VERIFICATION_REPORT.md`

# Batch 41.27 verification report

Focused source-contract verification:

- Question-version identity/idempotency: 21/21
- Exam-attempt identity: 15/15
- Review-history integrity: 16/16
- Collection membership-link integrity: 15/15
- Collection identity: 10/10
- Backup round-trip acceptance: 13/13
- Forgotten backup round-trip: 10/10

**Total: 100/100 focused static checks passed.** `python3 -m compileall -q tools` passed. A repository-level `git diff --check` was unavailable because the supplied ZIP has no `.git` metadata. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Five JVM unit tests were added but not executed locally. Android/KSP compilation, Room instrumentation, lint, APK assembly, emulator and physical-device checks were not run locally because the environment has OpenJDK 21 only (the project specifies JDK 17) and lacks Gradle/Wrapper and Android SDK/ADB. GitHub Actions remains the runtime gate. Personal device testing remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_28_VERIFICATION_REPORT.md`

# Batch 41.28 verification report

Focused source-contract verification:

- Question-version identity/edge cases: 26/26
- Exam-attempt identity: 15/15
- Review-history integrity: 16/16
- Collection membership-link integrity: 15/15
- Collection identity: 10/10
- Backup round-trip acceptance: 13/13
- Forgotten backup round-trip: 10/10

**Total: 105/105 focused static checks passed.** `python3 -m compileall -q tools` exited successfully. The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Five additional JVM test cases were added but not executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator and physical-device checks were not run locally because the environment lacks the project JDK 17, Gradle/Wrapper and Android SDK/ADB. GitHub Actions remains the runtime gate. Personal device testing remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_29_VERIFICATION_REPORT.md`

# Batch 41.29 verification report

Focused source-contract verification:

- Question-version identity/edge cases: 26/26
- Question-version transaction atomicity: 12/12
- Exam-attempt identity: 15/15
- Review-history integrity: 16/16
- Collection membership-link integrity: 15/15
- Collection identity: 10/10
- Backup round-trip acceptance: 13/13
- Forgotten backup round-trip: 10/10

**Total: 117/117 focused static checks passed.** `python3 -m compileall -q tools` exited successfully. The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

A Room instrumentation regression was added to prove that a question-version identity/content conflict rolls back an earlier question upsert, including after database close/reopen. The instrumentation test itself was not executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator and physical-device checks remain pending GitHub Actions. Personal phone testing remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_2_1_VERIFICATION_REPORT.md`

# Batch 41.2.1 — CI verifier correction report

## CI evidence supplied by user
- Migration and backup regression group: 11/11 passed.
- Multipart result/status regression group: 11/11 passed.
- Multi-select regression group: 20/21 passed; the only failure was `Exam eligibility includes multi-select`.

## Root cause
The failing source check looked for the literal `'Multi-select'` in `StudyDatabase.kt`. Batch 41.2 intentionally centralizes supported question types in `QuestionFormatRegistry`, so the DAO receives a registry-derived `examSupportedTypes` list rather than hardcoding individual question type strings.

Source inspection confirmed:
1. `QuestionFormatRegistry` registers `Multi-select` with `examSupported = true`.
2. `QuestionRepository` passes `QuestionFormatRegistry.examSupportedTypes()` to the DAO.
3. `StudyDatabase.kt` applies `lower(q.type) IN (:examSupportedTypes)` for Exam mode.
4. Exam UI uses multi-select checkboxes and shared exact-set grading.

## Change
Updated `tools/verify_v32_multiselect.py` to assert the registry declaration and the registry -> repository -> SQL eligibility wiring.

## Verification actually run
- `python3 tools/verify_v32_multiselect.py`: 22/22 passed.
- No production Kotlin or database code changed.

## Not run
- Full Android Gradle build / Kotlin Compose compilation.
- Android lint.
- JUnit / Room instrumentation.
- Complete GitHub Actions workflow after this verifier-only correction.
- Physical-device Exam testing.

## Protected invariants
No changes to app version/code, Room schema, backup schema, package/signing identity, migrations, FSRS/scheduling or `StudyForge_Plan.txt`.

---

### Original file: `BUILD_BATCH41_2_2_VERIFICATION_REPORT.md`

# Batch 41.2.2 — Verification report

## Scope

Correct CI source-contract checks to reflect the already-implemented registry-backed Exam question routing in Batch 41.2. This batch intentionally does not change production application behavior.

## Findings from the supplied CI failure

The user-provided log showed `tools/verify_v32_matching_ordering.py` at 26/27. Its failing assertion searched for the literal sequence `'Matching', 'Ordering'` inside `StudyDatabase.kt`.

Inspection of the actual source confirmed the intended typed registry path:

1. `QuestionFormatRegistry` declares Matching and Ordering as Exam-supported.
2. `QuestionRepository.createStudyQueueSnapshot(StudyQueueQuery, now)` passes `QuestionFormatRegistry.examSupportedTypes()` to `StudyDao.snapshotStudyQueueIds`.
3. `StudyDao.snapshotStudyQueueIds` uses `lower(q.type) IN (:examSupportedTypes)` for Exam eligibility, while standard Review uses its separate `standardReviewTypes` allow-list.

The old assertion was tied to the pre-registry architecture. No production routing defect was found.

## Proactive verifier audit

The adjacent `tools/verify_v32_image_occlusion.py` contained the same stale expectation, checking for a literal `'Image Occlusion'` in `StudyDatabase.kt`. Its assertion was updated as well, to check the registered Image Occlusion definition, its `examSupported = true` and `questionPackV1 = false` flags, repository propagation of the Exam allow-list, and DAO use of the parameterized SQL predicate.

## Files changed

- `tools/verify_v32_matching_ordering.py` — now validates Matching/Ordering registry declarations, repository handoff and parameterized Exam SQL.
- `tools/verify_v32_image_occlusion.py` — now validates Image Occlusion registry declaration/exclusion and the same Exam routing chain.
- `CHANGELOG.md`
- `DEVELOPMENT_LOG.md`
- `BUILD_STATUS.md`
- `HANDOFF_FOR_NEW_CHAT.md`
- `BUILD_BATCH41_2_2_CI_VERIFIER_SWEEP.log`
- `BUILD_BATCH41_2_2_REMAINING_VERIFIERS.log`
- `BUILD_BATCH41_2_2_VERIFICATION_REPORT.md`
- `SHA256SUMS.txt`

No production Kotlin, SQL, tests, Gradle files, app metadata or database schema were changed.

## Verification actually run

| Check | Result |
|---|---:|
| Matching/Ordering focused verifier | 27/27 passed |
| Image Occlusion focused verifier | 31/31 passed |
| Android workflow Python verifier commands | 77/77 passed |
| Workflow scalability benchmark command | Passed (included in the 77) |
| `python3 -m compileall -q tools` | Passed |
| ZIP integrity | Passed after packaging |
| SHA-256 manifest verification | Passed after packaging |

All 77 Python commands named in `.github/workflows/android-apk.yml` were executed. The run was divided into batches due to the local command time limit: the first 48 commands completed successfully; the updated Matching/Ordering verifier was run separately and passed; the remaining 28 commands completed successfully. There were no failing Python workflow commands.

## Not run / cannot claim

- Android Kotlin/Compose compilation or `:app:assembleDebug`.
- Android lint.
- JUnit / `:app:testDebugUnitTest`.
- Room instrumentation / `:app:connectedDebugAndroidTest`.
- APK installation or physical-device/TalkBack testing.

The local environment has no `gradle` executable, no executable `./gradlew`, and no Android SDK/ADB. GitHub Actions must still verify the actual Android gates. Passing static verifiers does not prove Kotlin compilation or runtime behavior.

## Protected invariants rechecked

- App version `2.1.24`, version code `28`.
- Room schema `16`.
- Backup schema `15`.
- Original `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- No production behavior, migration, FSRS/scheduling, package/signing identity or V4 scope changed. V4 remains planning-only.

## Conclusion

The two identified CI failures were stale source-verifier assumptions about hard-coded SQL type names after adoption of the central typed registry. Both verifiers now test the actual registry -> repository -> SQL contract. All 77 workflow Python checks pass locally. The project is ready for another GitHub Actions run, but Batch 41.2 is not Android-build/device-accepted until that run and device testing succeed.

---

### Original file: `BUILD_BATCH41_2_3_VERIFICATION_REPORT.md`

# Batch 41.2.3 — Android test compilation fix

Date: 2026-12-02

## Reported CI failure

GitHub Actions failed in `:app:compileDebugAndroidTestKotlin`:

```
StudyDatabaseRuntimeTest.kt:421:9 Unresolved reference 'assertFalse'
StudyDatabaseRuntimeTest.kt:423:9 Unresolved reference 'assertFalse'
```

## Root cause

`StudyDatabaseRuntimeTest.kt` called `assertFalse` twice in the numerical queue exclusion test but did not import `org.junit.Assert.assertFalse`.

## Change

Added:

```kotlin
import org.junit.Assert.assertFalse
```

No production source was changed. The two assertions remain intact and continue to verify that Numerical questions are excluded from standard Due and All review queues.

## Local verification

- Confirmed the test file contains the `assertFalse` import.
- Confirmed both call sites remain present.
- Confirmed the diff is limited to the missing test import plus documentation and packaging metadata.

## Not run

- `:app:compileDebugAndroidTestKotlin`
- `:app:connectedDebugAndroidTest`
- Android Gradle build, lint, JUnit and emulator tests

The local environment does not have a usable Gradle wrapper/Android SDK. GitHub Actions must confirm Android test compilation and then execute the Room runtime tests.

## Protected invariants

No changes to app version/code, Room schema, backup schema, migrations, FSRS, scheduling, package/signing identity or `StudyForge_Plan.txt`.

## Status

The reported Kotlin compile error is addressed in source. Batch 41.2 remains unaccepted until the next GitHub Actions run succeeds.

---

### Original file: `BUILD_BATCH41_2_VERIFICATION_REPORT.md`

# Batch 41.2 verification report

## Host checks

The following targeted source verifiers passed:

- `verify_v32_question_format_routing.py`: 15/15
- `verify_question_pack.py`: 27/27
- `verify_v31_numerical_integration.py`: 10/10
- `verify_v31_numerical_practice.py`: 15/15
- `verify_v31_study_mcq_flow.py`: 11/11
- `verify_v32_accessibility_study_practice.py`: 16/16
- `verify_v32_numerical_practice_recovery_accessibility.py`: 9/9
- `verify_v3_batch3_readiness.py`: 7/7
- `verify_v3_batch4_readiness.py`: 11/11
- `python3 -m compileall -q tools`: passed

The relevant legacy verifiers were rerun after the routing changes, including the Room queue readiness gate. One stale numerical-practice recovery assertion and two stale numerical integration/flow source assertions were updated to match the clarified UI routing and copy; all targeted reruns passed. The complete non-benchmark workflow inventory and synthetic 10k/50k scalability benchmark were not rerun as a single full sweep for this routing-only batch.

## Not run

- Android `:app:compileDebugKotlin`
- Android `:app:lintDebug`
- Android `:app:testDebugUnitTest`
- Android `:app:connectedDebugAndroidTest`
- `:app:assembleDebug` / release APK
- Physical-device import, routing, Draft review and numerical generation

Reason: no Gradle executable, no Gradle wrapper, no Android SDK/ADB. JDK 21 and standalone `kotlinc` are available, but are insufficient to compile the Android app.

## Risk note

The added Room instrumentation test exercises the new DAO catalogue and queue routing when run on Android. Until GitHub Actions passes, Room's SQL binding and Compose integration are not considered runtime-verified.

## Final targeted verification counts

Nine targeted Python verifiers passed with 121 source-contract assertions total:

| Verifier | Result |
|---|---:|
| Question format routing | 15/15 |
| Question Pack | 27/27 |
| Numerical integration | 10/10 |
| Numerical Practice | 15/15 |
| Study/Exam numerical flow | 11/11 |
| Study/Practice accessibility | 16/16 |
| Numerical recovery/accessibility | 9/9 |
| V3 Batch 3 queue readiness | 7/7 |
| V3 Batch 4 queue readiness | 11/11 |
| **Total** | **121/121** |

Standalone Kotlin registry smoke passed after checking case-insensitive canonical lookup and the `Multi-select` database spelling. SQLite routing-predicate smoke passed for standard Review allow-list behavior, Exam eligibility and the multipart-child exception. Python `compileall` passed.

## Deliverable archive

- ZIP: `StudyForge-V3.2-Batch-41.2-Question-Format-Routing.zip`
- Archive verification: 270 files under one `StudyForge/` root; `SHA256SUMS.txt` contains hashes for the other 269 files, all verified; `unzip -t` reported no errors. The archive SHA-256 is provided with the download.

---

### Original file: `BUILD_BATCH41_30_VERIFICATION_REPORT.md`

# Batch 41.30 verification report

Focused source-contract verification:

- Question-version identity and edge cases: 26/26
- Question-version transaction atomicity: 12/12
- Question-version idempotent restore across Room reopen: 11/11
- Exam-attempt identity: 15/15
- Review-history integrity: 16/16
- Collection membership-link integrity: 15/15
- Collection identity: 10/10
- Backup round-trip acceptance: 13/13
- Forgotten backup round-trip: 10/10

**Total: 128/128 focused static checks passed.** Python `compileall` passed. The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

The new Room instrumentation regression was added but not executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator and physical-device checks remain pending GitHub Actions. The user requested no intermediate phone testing; testing remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_31_VERIFICATION_REPORT.md`

# Batch 41.31 verification report

- Deterministic restore-order source contract: 13/13 PASS.
- Idempotent restore regression source contract: 11/11 PASS.
- Transaction atomicity regression source contract: 12/12 PASS.
- Python tools compileall: PASS.
- Protected StudyForge_Plan.txt SHA-256: PASS.
- Android/JVM and Room runtime execution: NOT RUN locally; GitHub Actions remains the runtime gate.
- Phone testing: deferred until V3.10 per handoff.

---

### Original file: `BUILD_BATCH41_32_VERIFICATION_REPORT.md`

# Batch 41.32 verification report

| Check | Result |
|---|---:|
| Collision-remap source contract | 12/12 |
| Deterministic restore-order source contract | 13/13 |
| Idempotent restore source contract | 11/11 |
| Transaction atomicity source contract | 12/12 |
| Question-version integrity source contract | 26/26 |
| **Total focused static checks** | **74/74** |

Python compileall: passed. Protected project-plan SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Runtime limitation: JVM/Room tests, Android/KSP compilation, lint, APK assembly, emulator, and device verification have not been run locally. GitHub Actions is the runtime verification gate.

---

### Original file: `BUILD_BATCH41_33_VERIFICATION_REPORT.md`

# Batch 41.33 verification report

| Check | Result |
|---|---:|
| Interrupted restore source contract | 15/15 |
| Question-version identity source contract | 22/22 |
| Repeated multi-record restore idempotency source contract | 15/15 |
| All focused backup and forgotten-backup verifiers (15 scripts) | 192/192 |
| Python compileall (`tools/`) | Passed |
| Protected project-plan checksum | Preserved |
| ZIP integrity | Passed |

Protected `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Runtime verification still pending
The new Room instrumentation test and JVM tests have not been executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and device checks remain pending GitHub Actions. The test injects a late transaction exception and verifies rollback after database close/reopen; it does not simulate an operating-system process kill.

## Compatibility
App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, and 3,000 ms required-payload timeout remain unchanged.

---

### Original file: `BUILD_BATCH41_34_VERIFICATION_REPORT.md`

# Batch 41.34 verification report

| Verification | Result |
|---|---:|
| Backup schema compatibility matrix | 30/30 |
| Schema-10 legacy feature verifier | Passed |
| Schema-12 legacy feature verifier | Passed |
| Schema-13 legacy feature verifier | Passed |
| Schema-15 current export/import verifier | Passed |
| Interrupted/repeated restore and question-version integrity suite | Passed |
| All backup/migration verifier scripts | 32/32 scripts passed |
| Python compileall (`tools/`) | Passed |
| Protected project-plan checksum | Preserved |

Protected `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Runtime verification still pending
Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and device checks were not run for this batch. Static source-contract checks do not substitute for runtime verification.

## Compatibility
App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, and the 3,000 ms required-payload timeout remain unchanged.

---

### Original file: `BUILD_BATCH41_35_VERIFICATION_REPORT.md`

# Batch 41.35 verification report

| Verification | Result |
|---|---:|
| Cross-record backup consistency verifier | 14/14 |
| Backup verifier scripts | 8/8 scripts completed successfully |
| Python compileall (`tools/`) | Passed |
| Protected project-plan checksum | Preserved |

Protected `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Runtime verification still pending
Kotlin compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and device checks were not run for this batch. Static source-contract checks do not substitute for runtime verification.

---

### Original file: `BUILD_BATCH41_38_VERIFICATION_REPORT.md`

# Batch 41.38 verification report

- Legacy backup round-trip harness: **66/66 passed**.
- Legacy fixture matrix: **32/32 passed**.
- Backup schema compatibility matrix: **30/30 passed**.
- Cross-record backup consistency: **14/14 passed**.
- Preset collection-reference reconciliation: **13/13 passed**.
- `python3 -m compileall -q tools`: passed.
- Protected `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device checks were not run. This batch adds fixture-level deterministic round-trip simulation and source-contract assertions, not live database runtime verification.

---

### Original file: `BUILD_BATCH41_39_VERIFICATION_REPORT.md`

# Batch 41.39 Verification Report

- `python3 tools/verify_backup_optional_row_recovery.py` — 54/54 passed.
- `python3 tools/verify_legacy_backup_round_trip.py` — 66/66 passed.
- `python3 tools/verify_legacy_backup_fixture_matrix.py` — 32/32 passed.
- `python3 tools/verify_backup_schema_compatibility_matrix.py` — 30/30 passed.
- `python3 tools/verify_backup_cross_record_consistency.py` — 14/14 passed.
- `python3 tools/verify_backup_preset_collection_reconciliation.py` — 13/13 passed.
- `python3 -m compileall -q tools` — passed.
- Protected `StudyForge_Plan.txt` SHA-256 verified as `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

The new optional-row verifier is a static source-contract test, not an Android/Room runtime test. Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. These remain deferred to the planned V3.5/V3.9 and V3.10 acceptance gates.

---

### Original file: `BUILD_BATCH41_3_VERIFICATION_REPORT.md`

# Batch 41.3 verification report — Numerical template lifecycle fix

Date: 2026-12-03
Baseline: user-uploaded `StudyForge-V3.2-Batch-41.2.3-AndroidTest-Compile-Fix.zip`

## Results

| Check | Result | Scope |
|---|---:|---|
| Workflow Python verifiers | **77/77 passed** | All Python verifier commands in `.github/workflows/android-apk.yml`; excludes the separate scalability benchmark |
| Numerical template lifecycle source verifier | **15/15 passed** | Legacy kind normalization, Library editor/save, review tap route, verified Exam eligibility, coherent attempt seed and regression coverage |
| Study/Exam MCQ-flow source verifier | **11/11 passed** | Updated to enforce stable retried Exam-attempt generation |
| Python compileall | **Passed** | `python3 -m compileall -q tools` |
| Standalone Kotlin smoke | **Passed** | Actual numerical engine + attempt rules compiled and executed; constraint retries, deterministic attempt, shared prompt/MCQ/answer seed, 150 m / 10 s = 15 m/s and unit-aware grading |
| Scalability benchmark | **Not run** | `tools/benchmark_v3_scalability.py` intentionally excluded from this batch's 77-script sweep |
| Android Gradle/Compose build and lint | **Not run locally** | Gradle executable/wrapper and Android SDK/ADB unavailable |
| Kotlin JUnit and Room instrumentation | **Not run locally** | Requires Android Gradle environment / emulator |
| APK assembly and physical-device acceptance | **Pending** | Must be confirmed by GitHub Actions and user device testing |

The standalone Kotlin smoke used lightweight stubs only for the Room entity / JSON codec boundary; the production `NumericalTemplateEngine.kt` and `NumericalTemplateAttemptRules.kt` sources were compiled and run directly. This does not substitute for the added JUnit or Room tests.

## Files changed

- `.github/workflows/android-apk.yml` retains the lifecycle verifier in the workflow.
- Numerical data path: `NumericalTemplateCodec.kt`, `QuestionAuthoringRules.kt`, `QuestionRepository.kt`, `QuestionPackCodec.kt`, `NumericalTemplateAttemptRules.kt`.
- UI path: `NumericalPracticeScreen.kt`, `StudyScreens.kt`, `StudyForgeApp.kt`.
- Regression coverage: `NumericalTemplateEngineTest.kt`, `QuestionPackCodecTest.kt`, `StudyDatabaseRuntimeTest.kt`.
- CI contract checks: `verify_v32_numerical_template_lifecycle.py` and refreshed `verify_v31_study_mcq_flow.py`.

## User-reported defects addressed

Draft cards now open the numerical editor. Legacy uppercase `NUMERICAL_TEMPLATE` blocks decode correctly, so Verified items remain discoverable in Numerical Practice after Library saves. Exam filters to Verified/decodable/generatable numerical templates and uses one deterministic attempt for substitutions, choices and grading. Constraint-rejected values are retried, and numeric entry is retained as a fallback when MCQ labels cannot be generated.

## Protected values

- App: `2.1.24`, version code `28`.
- Room schema: `16`; backup schema: `15`.
- Original `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- No migration, FSRS/scheduling, package/signing identity or V4-scope changes.

## Acceptance blocker

Do not mark this batch or V3 complete until GitHub Actions confirms Android compilation, lint, JUnit, Room instrumentation and APK build, and the built APK is tested on-device against the import → Draft review → Library verification → Numerical Practice → Exam path.


## Batch 41.3.1 CI follow-up
- Fixed missing imports for `androidx.compose.ui.semantics.role` and `androidx.compose.ui.semantics.contentDescription` in `NumericalPracticeScreen.kt`.
- Static source check: both imports exist; the Draft card retains its click handler and semantics assignments.
- Android `compileDebugKotlin`, lint, JUnit, and Room instrumentation are not run in this environment and remain pending GitHub Actions.

---

### Original file: `BUILD_BATCH41_40_VERIFICATION_REPORT.md`

# Batch 41.40 Verification Report

The static and source-contract checks listed in `V3.2_BATCH_41_40_INCOMPLETE_ADVANCED_SNAPSHOT_RECOVERY.md` were run locally and passed. No Android build or runtime tests were run. ZIP integrity is checked after packaging.

---

### Original file: `BUILD_BATCH41_41_VERIFICATION_REPORT.md`

# Batch 41.41 Verification Report

| Verification | Result |
|---|---:|
| Required payload and invalid media safety | 16/16 |
| Optional backup row recovery | 66/66 |
| Interrupted restore contract | 15/15 |
| Advanced-content integrity contract | 12/12 |
| Backup schema compatibility matrix | 30/30 |
| Python tools compileall | Passed |
| Protected plan checksum | Passed |

Protected checksum: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

No Android build, JUnit, Room instrumentation, lint, APK assembly, emulator, or physical-device tests were run in this batch.

---

### Original file: `BUILD_BATCH41_42_VERIFICATION_REPORT.md`

# Batch 41.42 Verification Report

- Change: reject blank/whitespace-only and duplicate question IDs before backup restore transaction.
- Kotlin unit tests added: 3 focused cases.
- Static question identity integration checks: 8/8 passed.
- Required payload/media safety: 16/16 passed.
- Interrupted restore: 15/15 passed.
- Optional row recovery: 66/66 passed.
- Advanced-content integrity: 12/12 passed.
- Cross-record consistency: 14/14 passed.
- Backup schema compatibility: 30/30 passed.
- Backup round-trip acceptance: 13/13 passed.
- Legacy round-trip: 66/66 passed.
- Legacy fixture matrix: 33/33 passed.
- Preset/collection reconciliation: 13/13 passed.
- Media import source verifier: passed after updating its assertion to the raw-payload distinction introduced in Batch 41.41.
- Python tool compileall: passed.
- Protected plan checksum: unchanged (`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`).
- Android build/runtime/device tests: not run.

---

### Original file: `BUILD_BATCH41_43_VERIFICATION_REPORT.md`

# Batch 41.43 verification report

- `python3 tools/verify_v32_library_tag_count_batching.py`: 8/8 passed.
- `python3 tools/verify_study_ui_performance.py`: passed.
- `python3 tools/benchmark_v3_scalability.py --sizes 10000 50000`: all checks passed at both sizes (8/8 checks per size), including first-page/due/collection query-plan gates and bounded queue checks.
- `python3 -m compileall -q tools`: passed.
- `sha256sum StudyForge_Plan.txt`: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Android/Room runtime and device tests: not run.

---

### Original file: `BUILD_BATCH41_44_VERIFICATION_REPORT.md`

# Batch 41.44 verification report

| Suite | Result |
|---|---:|
| Restore database batching | 15/15 |
| Library tag count batching | 8/8 |
| Backup schema compatibility | 30/30 |
| Backup cross-record consistency | 14/14 |
| Preset/collection reconciliation | 13/13 |
| Legacy backup fixture matrix | 33/33 |
| Legacy backup round-trip | 66/66 |
| Question identity integration | 8/8 |
| Advanced backup integrity | 12/12 |
| Interrupted restore | 15/15 |
| Study question loading | 28/28 |
| Bounded load contract | 11/11 |
| Study UI performance verifier | Passed (static-source limitation retained) |
| Python compileall | Passed |
| ZIP integrity of parent archive | Passed |

Protected project-plan checksum verified unchanged. App version remains 2.1.24 (version code 28); Room schema remains 17; backup schema remains 15.

Not run: Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, physical-device testing.

---

### Original file: `BUILD_BATCH41_45_VERIFICATION_REPORT.md`

# Batch 41.45 verification report

| Verification | Result |
|---|---:|
| Bulk Question Pack and tag writes | 14/14 |
| Library tag-count batching | 8/8 |
| Backup restore batching | 15/15 |
| Study question loading | 28/28 |
| Bounded load contract | 11/11 |
| Study UI performance source verifier | Passed |
| Python compileall | Passed |
| Protected plan checksum | Passed |

No Android build or runtime/device test was run. See `V3.2_BATCH_41_45_MEGA_BATCH_2_BULK_WRITE_PATHS.md` for scope and limitations.

---

### Original file: `BUILD_BATCH41_46_VERIFICATION_REPORT.md`

# Batch 41.46 verification report

## Passed targeted source contracts
- Library bulk-edit batching: 15/15.
- Bulk collection contract: passed against batched membership reads/deletes/writes.
- Bulk tagging contract: passed.
- Question Pack and tag-write batching: 14/14.
- Library tag-count batching: 8/8.
- Backup restore batching: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Library bulk-action UI contract: 9/9.
- Python `compileall` for `tools/`: passed.

## Protected compatibility checks
- `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version remains `2.1.24`, version code `28`.
- Room schema remains `17`.
- Backup schema remains `15`.

## Not run
No Android Gradle build, Kotlin compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, or physical-device testing was run. This environment's supplied project snapshot does not include a Gradle wrapper. Phone acceptance remains deferred until V3.10 as directed.

---

### Original file: `BUILD_BATCH41_48_VERIFICATION_REPORT.md`

# Batch 41.48 verification report

Passed:
- Root observation budget: 6/6.
- Identity-only validation reads: 10/10.
- Library bulk edit batching: 15/15.
- Question Pack/tag write batching: 14/14.
- Backup restore batching: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Study UI performance static verifier: passed (runtime/device tests remain necessary).
- Python `compileall` for tools: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.

Not run: Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests. Phone acceptance remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_4_VERIFICATION_REPORT.md`

# V3.2 Batch 41.4 — Verification report

Date: 2026-12-03

## Scope

This batch changes the Study workspace navigation and question-to-question content hydration path. It also records the next content scope for a General MDCAT numerical library in `MDCAT_GENERAL_PHYSICS_NUMERICAL_COVERAGE_PLAN.md`.

## Results

- All **78/78 Python verifier commands** listed in `.github/workflows/android-apk.yml` passed after aligning two legacy source-contract checks with the new bounded current/next cache implementation.
- The separate synthetic scalability benchmark passed as part of the 78-command sweep.
- Focused navigation verifier passed: vertical app navigation, separate Review/Numerical rail items, compact mode/session menus, and no global bottom navigation.
- Focused Study performance verifier passed: one-card queue, bounded current/next content cache, next-question prefetch, top-of-page reset, and existing DB-backed Library/Paging performance contracts.
- Saved-session edit verifier passed; the existing session selection, edit, delete and creation flows remain available.
- V2 source integrity verifier passed: app version/code, Room schema, backup schema, migration and backup contracts remain consistent.
- Batch 7 and Question Pack verifiers were updated because they still expected the previous per-card local DB read. They now verify the current/next cache and bounded multipart preload, matching the new implementation. Their updated checks passed (9/9 and 27/27 respectively).
- `python3 -m compileall -q tools` passed.
- `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

The full workflow verifier log is `BUILD_BATCH41_4_CI_VERIFIER_SWEEP.log`.

## Android/device verification not performed here

This environment does not provide a Gradle executable, project `gradlew` wrapper, Android SDK or `adb`. Therefore Android lint / Compose Kotlin compilation, JUnit, Room instrumentation, APK assembly, emulator execution and physical-device acceptance have **not** been run for Batch 41.4.

The prefetch is bounded to the visible question and one question ahead, and should reduce the content-loading flash seen in the supplied recording. It cannot guarantee smooth frame pacing on the user's phone until the new APK is installed and tested. Confirm rail fit, menu interactions, scroll reset, no blank content on Next, and Matching/MCQ/Multipart/LaTeX/image rendering on device.

## Preserved invariants

- App version `2.1.24`, version code `28`.
- Room schema `16`; backup schema `15`.
- Package and signing identity, migrations, FSRS/scheduling, offline-first behavior.
- `StudyForge_Plan.txt` unchanged with the SHA-256 listed above.
- V4 requirements remain planning-only.

---

### Original file: `BUILD_BATCH41_51_VERIFICATION_REPORT.md`

# Build / verification report — Batch 41.51

| Verification | Result |
|---|---:|
| Backup preset merge projection | 10/10 |
| Identity-only validation reads | 10/10 |
| Backup restore projection/version batching | 14/14 |
| Backup restore batching | 15/15 |
| Advanced backup integrity | 12/12 |
| Backup round-trip acceptance | 13/13 |
| Python tools compileall | Passed |
| Protected plan SHA-256 | Unchanged |

No Android build or runtime/device tests were run. See `V3.2_BATCH_41_51_MEGA_BATCH_2_BACKUP_PRESET_PROJECTION.md` for scope and caveats.

---

### Original file: `BUILD_BATCH41_52_VERIFICATION_REPORT.md`

# Batch 41.52 Verification Report

## Change

Replaced full-table question-version history loading during backup restore with chunked, scoped Room projections by incoming question IDs and stable version IDs. Kept the snapshot JSON column because exact historical-content comparison and idempotency depend on it. Full backup export remains a complete transactionally consistent snapshot.

## Targeted checks

- Scoped question-version projection contract: 14/14.
- Backup restore projection and version batching: 16/16.
- Question-version identity: 22/22.
- Collision remapping: 12/12.
- Question-version transaction contract: 12/12.
- Question-version integrity: 26/26.
- Question-version idempotent restore: 11/11.
- Question-version restore ordering: 13/13.
- Repeated backup restore idempotency: 15/15.
- Backup round-trip acceptance: 13/13.

Python tool compilation passed. See the packaged verifier outputs/log for the exact targeted sweep.

## Not run

No Android Gradle compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, or physical-device testing was run. Phone acceptance remains deferred until V3.10; strategic Android checkpoints remain V3.5 and V3.9.

## Protected invariants

- App version `2.1.24`, version code `28`.
- Room schema `17`; backup schema `15`.
- `StudyForge_Plan.txt` checksum: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- FSRS/scheduling, migrations, package/signing identity, offline-first behavior, retry/cancellation, 3,000 ms required-payload timeout, overlay navigation, and export snapshot consistency remain unchanged.

---

### Original file: `BUILD_BATCH41_53_VERIFICATION_REPORT.md`

# Batch 41.53 Verification Report

| Verification | Result |
|---|---:|
| Scoped collection validation | 10/10 |
| Identity-only validation reads | 10/10 |
| Library bulk-edit batching | 15/15 |
| Backup collection identity | 10/10 |
| Backup collection-link integrity | 15/15 |
| Saved-session collection restore | 13/13 |
| Python tools compileall | Passed |
| Protected plan checksum | Unchanged |

Protected versions: app `2.1.24` / code `28`, Room `17`, backup `15`.

Android compilation and all Android runtime/device tests were intentionally not run. This report records focused source-level verifiers only; it does not imply Android build or runtime success.

---

### Original file: `BUILD_BATCH41_54_VERIFICATION_REPORT.md`

# Batch 41.54 verification report

| Verification | Result |
|---|---:|
| Scoped backup history identity | 13/13 |
| Backup restore projection/version batching | 16/16 |
| Review-log integrity | 16/16 |
| Exam-attempt integrity | 15/15 |
| Advanced backup integrity | 12/12 |
| Backup round-trip acceptance | 13/13 |
| Python tools compileall | Passed |

Protected plan checksum: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).

App version `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` are unchanged.

No Android build, JUnit, instrumentation, lint, APK, emulator, or physical-device tests were run.

---

### Original file: `BUILD_BATCH41_55_VERIFICATION_REPORT.md`

# Build / Verification Report — Batch 41.55

## Scope
Scoped backup restore relationship identity validation to incoming references, replacing full question/collection identity-table scans.

## Checks run

| Verifier | Result |
|---|---:|
| `verify_v32_backup_restore_scoped_relationship_ids.py` | 12/12 |
| `verify_v32_backup_collection_link_integrity.py` | 15/15 |
| `verify_v32_backup_preset_merge_projection.py` | 10/10 |
| `verify_v32_identity_only_validation_reads.py` | 10/10 |
| `verify_v32_scoped_collection_validation.py` | 10/10 |
| `verify_v32_backup_restore_batching.py` | 15/15 |
| `verify_v32_backup_restore_projection_and_version_batching.py` | 16/16 |
| `verify_v32_backup_question_version_scoped_projection.py` | 14/14 |
| `python3 -m compileall -q tools` | Passed |

All listed checks passed. These are source-level/static Python verifiers; they do not establish Android compilation or runtime correctness.

## Protected invariants
- App version remains `2.1.24`, version code `28`.
- Room schema remains `17`.
- Backup schema remains `15`.
- `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Full export snapshot semantics and restore transaction remain intact.
- No Android build, JUnit, Room instrumentation, lint, APK assembly, emulator, or physical-device tests were run.

---

### Original file: `BUILD_BATCH41_57_VERIFICATION_REPORT.md`

# Batch 41.57 verification report

## Implemented
- Moved selected-destination state ahead of root observer setup so Room flows can be scoped to the active destination.
- Home dashboard aggregate observation now runs only on Home.
- All Progress aggregates and bounded history projections now run only on Progress.
- Full Study Log rows are collected only while the Study Logs destination is open.
- Unread Study Log count remains active for the global unread indicator.
- Added `tools/verify_v32_screen_scoped_observers.py` and registered it in the Android CI source-verification step.
- Updated `HANDOFF_FOR_NEW_CHAT.md` with Batch 41.57 continuation details.

## Checks run
- Screen-scoped observers: 18/18 passed.
- Root observation budget: 6/6 passed.
- Progress exam payload on-demand: 10/10 passed.
- V3 Batch 6 source readiness: 13/13 passed.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version remains `2.1.24` / code `28`; Room schema remains `17`; backup schema remains `15`.

## Not run
Android/Kotlin compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. These remain scheduled for the strategic checkpoints; phone acceptance remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_58_VERIFICATION_REPORT.md`

# Build / verification report — Batch 41.58

Batch: V3.2 Mega Batch 2 — Numerical Practice lightweight projections.

Targeted checks passed:
- `verify_v32_numerical_practice_projection.py` — 12/12
- `verify_v32_numerical_template_lifecycle.py` — 15/15
- `verify_v32_numerical_practice_recovery_accessibility.py` — 9/9
- `verify_v32_numerical_editor_accessibility.py` — 8/8
- `verify_study_question_loading.py` — 28/28
- `verify_bounded_load_contract.py` — 11/11
- `verify_v31_numerical_practice.py` — 15/15
- `verify_v31_numerical_integration.py` — 10/10
- `verify_v32_question_format_routing.py` — 15/15
- Python tools compileall — passed

No Android build, JUnit, Room instrumentation, lint, APK assembly, emulator, or device testing was performed. Do not represent these source checks as an Android build/test pass.

---

### Original file: `BUILD_BATCH41_59_VERIFICATION_REPORT.md`

# Build / verification report — Batch 41.59

## Scope
Screen-scoped root reference-data observers for collections, saved filters, tags, study-session presets, study topics, and daily quota statistics.

## Targeted checks

| Check | Result |
|---|---:|
| Reference observer scoping | 16/16 |
| Root observation budget | 6/6 |
| Screen-scoped dashboard/history observers | 18/18 |
| Numerical Practice projection | 12/12 |
| Library tag-count batching | 8/8 |
| Study question loading | 28/28 |
| Bounded load contract | 11/11 |
| Python tools compileall | Passed |

## Protected state
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).
- App version `2.1.24`, version code `28`.
- Room schema `17`.
- Backup schema `15`.

## Not run
Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator tests, and physical-device tests were not run. Device acceptance remains deferred until V3.10, with strategic Android checkpoints at V3.5 and V3.9.

---

### Original file: `BUILD_BATCH41_5_1_VERIFICATION_REPORT.md`

# Batch 41.5.1 Verification Report

## Fix
`app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt`: replaced unsupported `Icons.Default.Quiz` with existing imported `Icons.Default.School` in `EmptyState`.

## Checks
- Targeted source assertion: passed.
- Existing import assertion: passed.
- No remaining `Icons.Default.Quiz` in target file: passed.
- ZIP integrity: verified.

## Not run
Android Gradle compilation/lint, JUnit, Room instrumentation, and device testing. These remain pending GitHub Actions and device validation.

---

### Original file: `BUILD_BATCH41_5_VERIFICATION_REPORT.md`

# Batch 41.5 verification report — overlay navigation and full-width workspace

## Result

The permanent left navigation rail has been removed. Global destinations now use a top-right three-dot overlay, and Study's Review/Numerical Practice selector plus queue/session actions use a separate top-left three-dot overlay. There is no permanent bottom navigation. Library regains the available content width.

## Focused static verification

The following 14 source verifiers and invariants were run successfully:

| Verifier | Result |
|---|---:|
| `verify_navigation_layout.py` | 3/3 |
| `verify_session_preset_edit.py` | 5/5 |
| `verify_study_ui_performance.py` | 5/5 source assertions |
| `verify_v3_library_bulk_actions_compact.py` | 9/9 |
| `verify_v32_library_accessibility.py` | 10/10 |
| `verify_v32_accessibility_study_practice.py` | 16/16 |
| `verify_question_pack.py` | 27/27 |
| `verify_v32_numerical_template_lifecycle.py` | 15/15 |
| `verify_v32_accessibility_advanced_interactions.py` | 22/22 |
| `verify_v32_accessibility_choice_navigation.py` | 17/17 |
| `verify_release_2_1_24.py` | 1/1 |
| `verify_v32_version_snapshot_integrity.py` | 12/12 |
| `verify_migration_15_16.py` | 2/2 |
| `verify_backup_schema_15.py` | 1/1 |

Total: **145 reported static PASS checks** across 14 verifier scripts. `python3 -m compileall -q tools` also passed. Full output is in `BUILD_BATCH41_5_CI_VERIFIER_SWEEP.log`.

## Not run

This environment has Java 21 but no Gradle executable, Gradle wrapper, Android SDK (`ANDROID_HOME` is unset), or ADB. Therefore the following have **not** been verified:

- Android lint and Kotlin/Compose compilation
- JUnit unit tests
- Room instrumentation tests
- APK assembly/signing
- Runtime menu positioning, narrow-screen layout, TalkBack, or physical-device behavior
- Flicker/latency while rapidly advancing between questions

Static source verifiers do not prove runtime layout. The new layout must be built through GitHub Actions and tested on the user's phone before acceptance.

## Protected invariants

- App version `2.1.24`, version code `28`
- Room schema `16`; backup schema `15`
- Package/signing identity, migrations, FSRS and scheduling unchanged
- Offline-first V3 behavior unchanged
- Original `StudyForge_Plan.txt` unchanged; SHA-256 verified as `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`

---

### Original file: `BUILD_BATCH41_60_VERIFICATION_REPORT.md`

# Batch 41.60 verification report

## Scope

Scoped the question-version history Room observer to the active question editor and selected question ID. No data semantics or schema changes.

## Checks run

| Check | Result |
|---|---:|
| Editor version observer scoping | 8/8 |
| Reference observer scoping | 16/16 |
| Screen-scoped observers | 18/18 |
| Progress exam payload on-demand | 10/10 |
| Numerical Practice projection | 12/12 |
| Bounded load contract | 11/11 |
| Python tools compileall | Passed |

## Protected invariants

- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).
- App version: `2.1.24`, code `28`.
- Room schema: `17`.
- Backup schema: `15`.

## Not run

No Android compilation, unit tests, Room instrumentation, lint, APK assembly, emulator, or physical-device testing. Continue to defer phone testing until V3.10 and preserve V3.5/V3.9 strategic checkpoints.

---

### Original file: `BUILD_BATCH41_61_VERIFICATION_REPORT.md`

# Build / verification report — Batch 41.61

## Implemented
- Added `QuestionTableExportRow`, a Room projection for CSV/Anki portable fields only.
- Added `getQuestionTableExportRows()` and routed both export actions through it.
- Added projection-based CSV and Anki serializers while retaining the old `QuestionEntity` APIs as compatibility adapters.
- The Image Occlusion omission count is derived from the same projected rows, keeping the displayed count consistent with the export snapshot.
- Added a JVM test asserting byte-for-byte parity between old entity-based and new projection-based CSV/Anki outputs.
- Registered `verify_v32_table_export_projection.py` in Android CI.

## Checks run
- `verify_v32_table_export_projection.py`: 13/13.
- `verify_v32_table_import_projection.py`: 10/10.
- `verify_question_pack.py`: 27/27.
- `verify_bounded_load_contract.py`: 11/11.
- `verify_v32_screen_scoped_observers.py`: 18/18.
- `python3 -m compileall -q tools`: passed.
- Protected plan SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version remains `2.1.24` / code `28`; Room schema remains `17`; backup schema remains `15`.

## Not run
Android compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator tests, and physical-device tests were not run. The new byte-parity JVM test is registered in the existing unit-test source and awaits the planned V3.5/V3.9 checkpoint. Phone testing remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_62_VERIFICATION_REPORT.md`

# Build Batch 41.62 Verification Report

- `python3 tools/verify_v32_question_pack_scoped_collision_lookup.py`: 10/10.
- `python3 tools/verify_v32_bulk_question_pack_and_tag_writes.py`: 14/14.
- `python3 tools/verify_v32_table_import_projection.py`: 10/10.
- `python3 tools/verify_question_pack.py`: 27/27.
- `python3 -m compileall -q tools`: passed.
- Protected `StudyForge_Plan.txt` SHA-256 must remain `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` must remain unchanged.
- Android compilation and runtime/device tests were not run.

---

### Original file: `BUILD_BATCH41_64_VERIFICATION_REPORT.md`

# Build and verification report — Batch 41.64

## Scope
Removed eight unused, unbounded full-entity DAO entry points after verifying no production call sites existed. Retained database-level Library paging and targeted question/version/content-block APIs. Registered the new static guardrail in Android CI.

## Checks run
- `tools/verify_v32_unused_unbounded_dao_api_removal.py`: 20/20.
- `tools/verify_v32_full_table_read_guardrails.py`: 19/19.
- `tools/verify_v32_screen_scoped_observers.py`: 18/18.
- `tools/verify_v32_screen_scoped_reference_observers.py`: 16/16.
- `tools/verify_v32_editor_version_observer_scoping.py`: 8/8.
- `tools/verify_bounded_load_contract.py`: 11/11.
- `python3 -m compileall -q tools`: passed.
- Protected plan checksum: unchanged (`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`).
- App version: `2.1.24` / code `28`; Room schema `17`; backup schema `15`.

## Not run
No Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, or physical-device testing was run. These remain scheduled for strategic V3.5/V3.9 checkpoints and final V3.10 acceptance.

---

### Original file: `BUILD_BATCH41_65_VERIFICATION_REPORT.md`

# Batch 41.65 Verification Report

## Passed checks

| Check | Result |
|---|---:|
| Tag maintenance keyset batching | 13/13 |
| Question Pack and tag write contract | 14/14 |
| Bulk Library edit batching | 15/15 |
| Unused unbounded DAO API removal | 20/20 |
| Full-table read guardrails | 19/19 |
| Python tools compileall | Passed |
| Protected plan checksum | Unchanged |

## Protected values

- App version: `2.1.24`
- Version code: `28`
- Room schema: `17`
- Backup schema: `15`
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`

## Not run

No Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, or physical-device tests were run. The new Room instrumentation test is queued for the V3.5 strategic checkpoint. Phone acceptance remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_66_VERIFICATION_REPORT.md`

# Batch 41.66 verification report

## Passed
- `verify_v32_bounded_id_set_queries.py`: 15/15.
- `verify_v32_tag_maintenance_keyset_batching.py`: 13/13.
- `verify_v32_full_table_read_guardrails.py`: 19/19.
- `verify_bounded_load_contract.py`: 11/11.
- `verify_v32_bulk_question_pack_and_tag_writes.py`: 14/14.
- `verify_v32_bulk_library_edit_batching.py`: 15/15.
- `verify_v32_unused_unbounded_dao_api_removal.py`: 20/20.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).

## Protected metadata
- Android version name: `2.1.24`.
- Android version code: `28`.
- Room schema: `17`.
- Backup schema: `15`.

## Not run
Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. The new guardrail is source-level CI verification. Next strategic Android test checkpoint remains V3.5; phone acceptance remains V3.10.

---

### Original file: `BUILD_BATCH41_6_VERIFICATION_REPORT.md`

# Batch 41.6 Verification Report

## Scope
Study rich-content and Multipart child payload loading in the normal Review screen. The Batch 41.5 overlay navigation and full-width layout are intentionally preserved.

## Implementation
- Current + next question cache remains bounded to two question IDs.
- Rich-content blocks and Multipart parts for each question now load concurrently.
- Each fetch has a 10-second timeout.
- Parent coroutine cancellation is propagated.
- Query exceptions/timeouts are recorded, loading ends, and the user gets a Retry action.
- Multiple progress rows are consolidated into one `Loading question details…` state.

## Checks
- `tools/verify_study_question_loading.py`: 10/10.
- `tools/verify_study_ui_performance.py`: passed.
- Current Android workflow's Python checks and benchmark: 79/79 passed, in six bounded groups.
- `StudyForge_Plan.txt` SHA-256 verified unchanged.
- ZIP integrity verified.

## Not run
No Gradle/Gradle wrapper or Android SDK/ADB is available here. Android lint, Kotlin/Compose compilation, JUnit, Room instrumentation, APK assembly and physical-device loading/flicker validation remain pending. Do not mark V3.2 accepted until those gates pass.

---

### Original file: `BUILD_BATCH41_7_10_VERIFICATION_REPORT.md`

# Batch 41.7.10 verification report

## Source correction
The shared `BoundedLoad.run` now enters `Dispatchers.IO` before creating
`withTimeoutOrNull`. This prevents a Compose caller/frame dispatcher from
controlling the timeout timer while the injected loader delay runs on a separate
real-time dispatcher. The timeout test uses a plain cancellable five-second
`delay`. The production timeout remains 3,000 ms; the test's 2,500 ms duration
assertion remains intact.

## Static verification
- `python3 tools/verify_study_format_rendering.py`: 33/33 passed.
- `python3 tools/verify_study_question_loading.py`: 22/22 passed.
- `python3 tools/verify_study_failure_log.py`: 13/13 passed.
- `python3 -m compileall -q tools`: exit code 0.
- Each Python process emitted an unrelated spreadsheet-runtime warm-up warning
  on stderr; each command returned exit code 0.
- `StudyForge_Plan.txt` SHA-256 verified unchanged:
  `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Android verification not run
- Java is available, but no Gradle executable or repository Gradle wrapper is
  present.
- Android SDK and ADB are absent.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation,
  connected emulator tests, APK assembly and physical-device tests were not run.
- Therefore this batch is statically checked, not Android-runtime accepted.
  GitHub Actions must rerun the failing Derivation timeout test and full
  connected suite. Room runtime tests must also pass in that run.

## Scope preservation
No database or backup schema, app version, package/signing identity, FSRS,
review scheduling, failure Log, retry policy, or Study screen redesign changes.

---

### Original file: `BUILD_BATCH41_7_11_VERIFICATION_REPORT.md`

# Batch 41.7.11 verification report

## Changes

- Added unit-test source coverage that a timed-out loader is cancelled and its
  `finally` cleanup executes before `BoundedLoad.run` returns.
- Added tests for exception-to-visible-failure mapping, blank exception-message
  fallback, and rejection of zero/negative timeout values.
- Retained the existing successful-load, timeout, and caller-cancellation tests.
- Added `tools/verify_bounded_load_contract.py` and wired it into the existing
  GitHub Actions static-verification phase.
- No production Kotlin behavior changed.

## Source verification

- Bounded-load contract verifier: **11/11**.
- Study format-rendering verifier: **33/33**.
- Study question-loading verifier: **22/22**.
- Study Failure Log verifier: **13/13**.
- `python3 -m compileall -q tools`: exit code 0.
- `BoundedLoadTest.kt` contains seven JUnit test methods.
- Original `StudyForge_Plan.txt` SHA-256 remains
  `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Android verification not performed

No Gradle build, Kotlin/Android compilation, lint, JUnit execution, Room
instrumentation, connected emulator suite, APK build, or new physical-device
acceptance was performed for this isolated regression-coverage batch. Static
source checks do not prove the JUnit tests compile or execute.

The prior Batch 41.7.10 acceptance gate remains open until GitHub Actions passes
`StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout`,
all 16 Room runtime tests, and the complete connected suite. The user's report
that all question formats were tested on the installed app is recorded in the
handoff, but it does not establish those separate CI gates.

## Preserved invariants

- App version 2.1.24 / versionCode 28.
- Room schema 17; backup schema 15.
- 3,000 ms required-payload deadline and 2,500 ms timeout-duration assertion.
- FSRS/scheduling, signing/package identity, offline-first behavior, navigation,
  persistent failure Log, retry behavior, and original plan file unchanged.

---

### Original file: `BUILD_BATCH41_7_12_VERIFICATION_REPORT.md`

# Batch 41.7.12 verification report

## Changes

- Failed or empty Study Log retry hydration no longer silently consumes the retry request.
- The Study screen displays a visible failure or missing-question message and retains the requested question ID.
- `Retry this question` repeats the bounded read for that exact ID; the retry request is consumed only after a question is successfully hydrated.
- Added a Compose regression for failure followed by successful retry and expanded the Study loading source verifier.

## Verification

- Study question loading verifier: **27/27**.
- Bounded-load contract verifier: **11/11**.
- Study Failure Log verifier: **13/13**.
- Format-rendering verifier: **33/33**.
- Focused total: **84/84 source-contract checks passed**.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 verified unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version verified unchanged at 2.1.24 / versionCode 28.

## Android verification not performed

This environment has OpenJDK 21 but no project Gradle wrapper, Gradle executable, Android SDK or ADB. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, connected emulator tests and APK assembly were not run. GitHub Actions must compile and execute the new `failedStudyLogRetryShowsErrorAndCanRetrySameQuestionAgain` test.

## Preserved invariants

- App version 2.1.24 / versionCode 28.
- Room schema 17; backup schema 15.
- Required-payload timeout 3,000 ms; timeout duration assertion 2,500 ms.
- FSRS/scheduling, migrations, signing/package identity, offline-first behavior, full-width overlay navigation, persistent Study Failure Log and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `BUILD_BATCH41_7_13_VERIFICATION_REPORT.md`

# Batch 41.7.13 verification report

## Change

Added a Compose instrumentation regression for a Study Log retry whose initial one-question Room hydration throws a database/read exception. The test verifies that the exception is displayed, the retry request is not consumed, the Retry this question action reloads only the same ID, and a subsequent successful read opens the question and consumes the request.

No production code, database schema, scheduling, timeout, navigation, or question-format behavior changed.

## Lightweight verification

- Study question loading source-contract verifier: **28/28**.
- Study Failure Log verifier: **13/13**.
- Study format-rendering verifier: **33/33**.
- Python `compileall`: passed.
- Archive integrity: to be checked after packaging.

## Android verification not performed

No Gradle wrapper/executable or Android SDK/ADB is available in this environment. The new Compose instrumentation test has not been compiled or executed here. GitHub Actions must compile and run it.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; FSRS/scheduling; 3,000 ms required-payload timeout; signing/package identity; offline-first behavior; full-width overlay navigation; and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `BUILD_BATCH41_7_14_VERIFICATION_REPORT.md`

# Batch 41.7.14 verification report — Study Log retry accessibility

## Change

- Promoted the Study Log screen title and each question entry title to semantic headings, improving TalkBack navigation through a long failure list.
- Marked the Study queue loading status and retry/load error message as polite live regions so status changes are announced without requiring the user to locate the changed text manually.
- Preserved the visible Retry / Retry this question and Mark resolved labels and all retry behavior.
- Added `tools/verify_v32_study_log_retry_accessibility.py` (8/8) to the Android CI static-verification workflow.
- No production data, Room schema, backup schema, FSRS/scheduling, timeout, package identity, or question format behavior changed.

## Lightweight verification

- New Study Log retry accessibility verifier: **8/8**.
- Study question loading verifier: **28/28**.
- Study Failure Log verifier: **13/13**.
- Study format-rendering verifier: **33/33**.
- Python `compileall`: passed.
- ZIP integrity: verified after packaging.
- Original `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Android verification not performed

No Gradle wrapper/executable or Android SDK/ADB is available in this environment. Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly, and TalkBack/device verification were not run. GitHub Actions must compile and run the new verifier and the connected suite. This batch does not require reinstalling the APK unless CI exposes a runtime issue; the changes are Compose accessibility semantics.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; FSRS/scheduling; 3,000 ms required-payload timeout; signing/package identity; offline-first behavior; full-width overlay navigation; and original `StudyForge_Plan.txt` checksum unchanged.

---

### Original file: `BUILD_BATCH41_7_15_VERIFICATION_REPORT.md`

# Batch 41.7.15 verification report — Study Log action semantics

## Lightweight checks

| Check | Result |
|---|---:|
| Study Log retry accessibility | 11/11 |
| Study question loading | 28/28 |
| Study Failure Log architecture | 13/13 |
| Study format rendering source contract | 33/33 |
| **Total focused source checks** | **85/85** |
| Python `compileall` | Passed |
| ZIP integrity | Passed after packaging |

Exact command output is preserved in `BUILD_BATCH41_7_15_STATIC_CHECKS.log`.

## Android toolchain bootstrap attempt

The required bootstrap script was invoked with the documented official Android command-line-tools URL. The script stopped during `apt-get update`; Debian repository requests repeatedly returned `Ign`, and the 60-second command timeout expired. JDK 17, Gradle, Android SDK, ADB and emulator were therefore not installed or verified. JDK 21 is present; `/dev/kvm` is unavailable.

## Android verification not performed

Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly, and TalkBack/physical-device checks were not run. GitHub Actions must compile and execute the workflow. The user has already tested all question formats on device; do not repeat that broad smoke test absent a new regression. A targeted TalkBack check of the updated Study Log actions is still desirable.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; FSRS/scheduling; 3,000 ms required-payload timeout; signing/package identity; migrations; offline-first behavior; full-width overlay navigation; original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `BUILD_BATCH41_7_16_VERIFICATION_REPORT.md`

# Batch 41.7.16 verification report — Study Log cleanup confirmation

## Lightweight checks

| Check | Result |
|---|---:|
| Study Log clear confirmation | 8/8 |
| Study Log retry accessibility | 11/11 |
| Study question loading | 28/28 |
| Study Failure Log architecture | 13/13 |
| Study format rendering source contract | 33/33 |
| **Total focused source checks** | **93/93** |
| Python `compileall` | Passed |
| ZIP integrity | Passed after packaging |

Exact command output is preserved in `BUILD_BATCH41_7_16_STATIC_CHECKS.log`.

## Android verification not performed

Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly, TalkBack and physical-device checks were not run locally. This environment still lacks a verified JDK 17 / Gradle / Android SDK / ADB toolchain, and the previous bootstrap attempt timed out during APT repository refresh. GitHub Actions must compile and execute the workflow, including the new cleanup verifier.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `BUILD_BATCH41_7_17_VERIFICATION_REPORT.md`

# Batch 41.7.17 verification report — Study Log cleanup confirmation regressions

## Lightweight checks

| Check | Result |
|---|---:|
| Study Log cleanup confirmation source + Compose test contract | 14/14 |
| Study Log retry accessibility | 11/11 |
| Study question loading | 28/28 |
| Study Failure Log architecture | 13/13 |
| Study format rendering source contract | 33/33 |
| **Total focused source checks** | **99/99** |
| Python `compileall` | Passed |
| ZIP integrity | Passed after packaging |

Exact output is preserved in `BUILD_BATCH41_7_17_STATIC_CHECKS.log`.

## Android verification not performed

The new Compose instrumentation tests were added to the existing `StudyQuestionFormatRenderingTest` class, which is run by the workflow's `connectedDebugAndroidTest` step. They were **not** compiled or executed locally. Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly, TalkBack and physical-device checks were not run in this environment. GitHub Actions must compile and execute the new interaction tests.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `BUILD_BATCH41_7_18_VERIFICATION_REPORT.md`

# Batch 41.7.18 verification report — Study Log filters

## Lightweight verification

- Study Log filter source + Compose-test contract: 13/13.
- Study Log cleanup confirmation: 14/14.
- Study Log retry accessibility: 11/11.
- Study question loading: 28/28.
- Study Failure Log architecture: 13/13.
- Study format-rendering source contract: 33/33.
- Python `compileall` and ZIP integrity: recorded in the batch static-check log / packaging check.

## Android verification boundary

Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly, TalkBack and physical-device tests were not run locally. The new Compose tests are included in the existing `StudyQuestionFormatRenderingTest` class and must be compiled/executed by GitHub Actions. This is not a request for the user to test an intermediate patch; the user plans consolidated V3 testing after implementation is complete.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `BUILD_BATCH41_7_19_VERIFICATION_REPORT.md`

# Batch 41.7.19 verification report — Study Log search

## Lightweight verification

- Study Log search source + Compose-test contract: 13/13.
- Study Log filters: 13/13.
- Study Log cleanup confirmation: 14/14.
- Study Log retry accessibility: 11/11.
- Study question loading: 28/28.
- Study Failure Log architecture: 13/13.
- Study format-rendering source contract: 33/33.
- Total focused source-contract checks: **124/124**.
- Python `compileall` passed.
- Additional invariant gates passed: app release/version metadata, backup schema 15, overlay navigation layout, and V2 source-integrity contract.
- ZIP integrity and original plan checksum checked during packaging.

## Android verification boundary

Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly, TalkBack and physical-device tests were not run locally. The new Compose tests are in `StudyQuestionFormatRenderingTest` and the static verifier is wired into `.github/workflows/android-apk.yml`; GitHub Actions must compile and execute the connected tests. The user has requested that intermediate patches not require personal installation/testing; consolidate user acceptance after V3 implementation is complete.

## Environment

OpenJDK 21.0.12.1 is present. JDK 17, system Gradle, Gradle Wrapper, Android SDK and ADB are unavailable in this runtime. The documented `scripts/bootstrap_android_tools.sh` was attempted with the official command-line-tools archive URL, but timed out after 90 seconds during APT repository refresh (`deb.debian.org` returned repeated `Ign`). Android build/test results are therefore not claimed.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `BUILD_BATCH41_7_1_VERIFICATION_REPORT.md`

# Build and verification report — V3.2 Batch 41.7.1

Date: 2026-12-03

## CI failure addressed

GitHub Actions reported unresolved imports for `assertDoesNotExist`, `assertExists`, `waitUntil`, and `fetchSemanticsNodes` in `StudyQuestionFormatRenderingTest.kt`.

The test source uses the Compose UI testing API but the module declared only the JUnit4 integration artifact. This patch adds the direct `androidx.compose.ui:ui-test` Android-test dependency, keeping the existing Compose BOM alignment. It also removes imports for `waitUntil` and `fetchSemanticsNodes`, which are accessed as rule/collection member functions rather than top-level imports. Assertion imports remain and resolve from the direct UI-test API artifact.

## Changes

- Added `androidTestImplementation("androidx.compose.ui:ui-test")`.
- Removed invalid top-level imports for `waitUntil` and `fetchSemanticsNodes`.
- Kept all 15 Compose format/loading test methods and assertions unchanged.
- Updated the format-rendering verifier to check the direct API dependency and correct helper usage.
- No production UI, renderer, database, schema, scheduling, or navigation behavior changed.

## Verification

- Focused `verify_study_format_rendering.py`: **22/22 passed**.
- Python `compileall` for `tools/`: passed.
- ZIP integrity: pending final packaging check.
- Android compile/instrumentation: not run locally; GitHub Actions must confirm.

This environment does not provide Gradle wrapper/executable or Android SDK. Do not treat source checks as Android compilation success.

---

### Original file: `BUILD_BATCH41_7_20_VERIFICATION_REPORT.md`

# Batch 41.7.20 verification report — Study Log unread-only filter

Date: 2026-12-08

## Change

The Study Log now has an `Unread (n)` presentation-only filter derived from `StudyFailureLogEntity.isRead`. It composes in this order: resolution filter → unread filter → text search. It does not write read/resolved state, alter cleanup behavior, or change retry callbacks. A dedicated empty state explains how to include read entries again.

Added `studyLogUnreadFilterComposesWithResolutionFilterAndSearch` to `StudyQuestionFormatRenderingTest.kt`, added `tools/verify_v32_study_log_unread_filter.py`, wired the verifier into `.github/workflows/android-apk.yml`, and updated the search verifier's expected composition order.

## Local verification

| Check | Result |
|---|---:|
| Study Log unread filter | 9/9 |
| Study Log search | 13/13 |
| Study Log resolution filters | 13/13 |
| Study Log cleanup confirmation | 14/14 |
| Study Log retry accessibility | 11/11 |
| Study loading | 28/28 |
| Study Failure Log architecture | 13/13 |
| All-format renderer/loading source verifier | 33/33 |
| **Total focused source checks** | **134/134** |
| `python3 -m compileall -q tools` | Passed |
| Original `StudyForge_Plan.txt` SHA-256 | Preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` |

Commands were run from the cumulative source tree using the repository's Python verifiers. These are static/source-contract checks, not Android runtime evidence.

## Not run

Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. GitHub Actions must compile and execute the added Compose regression. The user has deferred personal testing of intermediate patches until V3.10 acceptance.

## Protected invariants reviewed

App version 2.1.24 / versionCode 28; Room schema 17; backup schema 15; registered migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; original plan checksum. No changes intended to these invariants. V4 remains planning-only.

---

### Original file: `BUILD_BATCH41_7_21_VERIFICATION_REPORT.md`

# V3.2 Batch 41.7.21 verification report — Study Log chronological sorting

Date: 2026-12-08

## Change

Added a local Study Log sort control. Newest-first is the default; Oldest-first reverses chronological order. Both directions use question-log ID as a deterministic tie-breaker for equal timestamps. Sorting runs after resolution filtering, unread filtering and text search. It does not mutate persisted records or affect retry/read/resolved callbacks.

Added a Compose regression that checks card positions in both directions, stable test tags for log cards, and `tools/verify_v32_study_log_sort.py`; the verifier is wired into `.github/workflows/android-apk.yml`. Existing unread/search verifiers were updated to reflect the extracted search stage (`searchedLogs`) before sorting.

## Local verification

| Check | Result |
|---|---:|
| Study Log sort | 10/10 |
| Study Log unread filter | 9/9 |
| Study Log search | 13/13 |
| Study Log resolution filters | 13/13 |
| Study Log cleanup confirmation | 14/14 |
| Study Log retry accessibility | 11/11 |
| Study Failure Log architecture | 13/13 |
| Study loading | 28/28 |
| All-format renderer/loading source verifier | 33/33 |
| **Total focused source checks** | **144/144** |
| `python3 -m compileall -q tools` | Passed |

These are source-contract/static checks, not Android runtime evidence.

## Not run

Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. GitHub Actions must compile and execute the new Compose regression. The user defers personal testing of intermediate patches until V3.10 acceptance.

## Protected invariants

App version 2.1.24 / versionCode 28; Room schema 17; backup schema 15; registered migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; original `StudyForge_Plan.txt` checksum. No changes intended to these invariants. V4 remains planning-only.

---

### Original file: `BUILD_BATCH41_7_22_VERIFICATION_REPORT.md`

# Batch 41.7.22 verification report

Source archive: `StudyForge-V3.2-Batch-41.7.21-Study-Log-Sorting.zip` plus the Batch 41.7.22 changes.

## Commands and results

- `python3 tools/verify_v32_study_log_mark_all_read.py` — 10/10.
- `python3 tools/verify_v32_study_log_sort.py` — 10/10.
- `python3 tools/verify_v32_study_log_unread_filter.py` — 9/9.
- `python3 tools/verify_v32_study_log_search.py` — 13/13.
- `python3 tools/verify_v32_study_log_filters.py` — 13/13.
- `python3 tools/verify_v32_study_log_clear_confirmation.py` — 14/14.
- `python3 tools/verify_v32_study_log_retry_accessibility.py` — 11/11.
- `python3 tools/verify_study_failure_log.py` — 13/13.
- `python3 tools/verify_study_question_loading.py` — 28/28.
- `python3 tools/verify_study_format_rendering.py` — 33/33.
- `python3 tools/verify_release_2_1_24.py` — passed.
- `python3 tools/verify_backup_schema_15.py` — passed.
- `python3 -m compileall -q tools` — passed.
- `git diff --check` — unavailable because the supplied cumulative source directory is not a Git checkout; no Git diff result is claimed.
- `sha256sum StudyForge_Plan.txt` — unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- `unzip -t StudyForge-V3.2-Batch-41.7.22-Study-Log-Mark-All-Read.zip` — passed.

Focused counted source-contract checks: **154/154** across the ten count-bearing verifiers. The release and backup verifiers also passed (their scripts do not print a check count).

## Not run

Android Gradle/Compose compilation, lint, JUnit execution, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. The current environment does not provide the repository Gradle wrapper or a verified Android toolchain. GitHub Actions remains the required Android validation gate. This report does not claim Android runtime success.

---

### Original file: `BUILD_BATCH41_7_23_VERIFICATION_REPORT.md`

# Batch 41.7.23 verification report

Source archive: `StudyForge-V3.2-Batch-41.7.22-Study-Log-Mark-All-Read.zip` plus the Batch 41.7.23 implementation.

## Commands and results

- `python3 tools/verify_v32_study_log_expand_details.py` — 10/10.
- `python3 tools/verify_v32_study_log_mark_all_read.py` — 10/10.
- `python3 tools/verify_v32_study_log_sort.py` — 10/10.
- `python3 tools/verify_v32_study_log_unread_filter.py` — 9/9.
- `python3 tools/verify_v32_study_log_search.py` — 13/13.
- `python3 tools/verify_v32_study_log_filters.py` — 13/13.
- `python3 tools/verify_v32_study_log_clear_confirmation.py` — 14/14.
- `python3 tools/verify_v32_study_log_retry_accessibility.py` — 11/11.
- `python3 tools/verify_study_failure_log.py` — 13/13.
- `python3 tools/verify_study_question_loading.py` — 28/28.
- `python3 tools/verify_study_format_rendering.py` — 33/33.
- `python3 tools/verify_release_2_1_24.py` — passed.
- `python3 tools/verify_backup_schema_15.py` — passed.
- `python3 -m compileall -q tools` — passed.
- Original `StudyForge_Plan.txt` SHA-256 — unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Focused counted source-contract checks: **164/164** across the eleven count-bearing verifiers. The release and backup verifiers also passed (their scripts do not print a check count).

## Not run

Android Gradle/Compose compilation, lint, JUnit execution, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. The current environment does not provide a verified Android toolchain or repository Gradle wrapper. GitHub Actions remains the required Android validation gate. This report does not claim Android runtime success.

---

### Original file: `BUILD_BATCH41_7_24_VERIFICATION_REPORT.md`

# Batch 41.7.24 verification report

Source archive: `StudyForge-V3.2-Batch-41.7.23-Study-Log-Expandable-Diagnostics.zip` plus Batch 41.7.24 implementation.

## Commands and results

- `python3 tools/verify_v32_study_log_copy_diagnostics.py` — 10/10.
- `python3 tools/verify_v32_study_log_expand_details.py` — 10/10.
- `python3 tools/verify_v32_study_log_mark_all_read.py` — 10/10.
- `python3 tools/verify_v32_study_log_sort.py` — 10/10.
- `python3 tools/verify_v32_study_log_unread_filter.py` — 9/9.
- `python3 tools/verify_v32_study_log_search.py` — 13/13.
- `python3 tools/verify_v32_study_log_filters.py` — 13/13.
- `python3 tools/verify_v32_study_log_clear_confirmation.py` — 14/14.
- `python3 tools/verify_v32_study_log_retry_accessibility.py` — 11/11.
- `python3 tools/verify_study_failure_log.py` — 13/13.
- `python3 tools/verify_study_question_loading.py` — 28/28.
- `python3 tools/verify_study_format_rendering.py` — 33/33.
- `python3 tools/verify_release_2_1_24.py` — passed.
- `python3 tools/verify_backup_schema_15.py` — passed.
- `python3 -m compileall -q tools` — passed.
- Original `StudyForge_Plan.txt` SHA-256 — unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Focused counted source-contract checks: **174/174** across twelve count-bearing verifiers.

## Not run

Android Gradle/Compose compilation, lint, JUnit execution, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. The environment has no verified Android toolchain or repository Gradle wrapper. GitHub Actions remains the required Android validation gate; in particular, it must compile and execute `studyLogCopiesCompleteDiagnosticsToClipboard` and the full connected suite.

---

### Original file: `BUILD_BATCH41_7_25_VERIFICATION_REPORT.md`

# Batch 41.7.25 verification report

Source archive: `StudyForge-V3.2-Batch-41.7.24-Study-Log-Copy-Diagnostics.zip` plus Batch 41.7.25 implementation.

## Commands and results

- `python3 tools/verify_v32_study_log_bulk_export.py` — 11/11.
- `python3 tools/verify_v32_study_log_copy_diagnostics.py` — 10/10.
- `python3 tools/verify_v32_study_log_expand_details.py` — 10/10.
- `python3 tools/verify_v32_study_log_mark_all_read.py` — 10/10.
- `python3 tools/verify_v32_study_log_sort.py` — 10/10.
- `python3 tools/verify_v32_study_log_unread_filter.py` — 9/9.
- `python3 tools/verify_v32_study_log_search.py` — 13/13.
- `python3 tools/verify_v32_study_log_filters.py` — 13/13.
- `python3 tools/verify_v32_study_log_clear_confirmation.py` — 14/14.
- `python3 tools/verify_v32_study_log_retry_accessibility.py` — 11/11.
- `python3 tools/verify_study_failure_log.py` — 13/13.
- `python3 tools/verify_study_question_loading.py` — 28/28.
- `python3 tools/verify_study_format_rendering.py` — 33/33.
- `python3 tools/verify_release_2_1_24.py` — passed.
- `python3 tools/verify_backup_schema_15.py` — passed.
- `python3 -m compileall -q tools` — passed.
- Original `StudyForge_Plan.txt` SHA-256 — unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Focused counted source-contract checks: **185/185** across thirteen count-bearing verifiers.

## Not run

Android Gradle/Compose compilation, lint, JUnit execution, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. The repository has no Gradle wrapper, no global Gradle executable was found, and Android SDK/ADB are unavailable. GitHub Actions must compile and execute `studyLogCopiesOnlyCurrentlyVisibleFilteredDiagnostics` and the full connected suite.

## Protected invariants

App version 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and the original plan checksum remain unchanged. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_7_26_VERIFICATION_REPORT.md`

# Batch 41.7.26 verification report — Study Log mark unread

Date: 2026-12-08
Source: cumulative `StudyForge/` extracted from Batch 41.7.25; updated to Batch 41.7.26.

## Implemented

- Added a per-entry read-state action. Read entries call `onMarkUnread`; unread entries call the existing `onMarkRead`.
- Added `StudyDao.markStudyFailureLogUnread(id)` using `UPDATE study_failure_logs SET isRead = 0 WHERE id = :id`.
- Connected the callback to the DAO from `StudyForgeApp`.
- Added Compose instrumentation regression `studyLogCanMarkReadEntriesUnreadAndUnreadEntriesRead`, including a resolved-but-unread entry.
- Added `verify_v32_study_log_mark_unread.py` (10 checks) to the Android CI static-verification workflow.

## Executed verification

- Study Log focused source verifiers: **131/131** across 12 scripts (mark unread 10/10; bulk export 11/11; clear confirmation 14/14; copy diagnostics 10/10; expandable details 10/10; filters 13/13; mark all read 10/10; retry accessibility 11/11; search 13/13; sort 10/10; unread filter 9/9; base Failure Log 13/13).
- `python3 -m compileall -q tools`: passed.
- `verify_release_2_1_24.py`: passed.
- `verify_backup_schema_15.py`: passed.
- `verify_migration_16_17.py`: passed.
- `verify_v2_source_integrity.py`: all reported source checks passed; its instrumentation-execution limitation remains.
- `verify_v3_final_acceptance.py`: 11/11 static preparation checks passed; it explicitly does not establish Android runtime acceptance.
- Original `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).

## Not run / remaining gates

Android Kotlin/Compose compilation, Android lint, JUnit execution, Room/Compose instrumentation, APK assembly, emulator tests, TalkBack and physical-device acceptance were **not run**. The source package has no Gradle wrapper, and no verified Gradle/Android SDK/ADB toolchain is available in this environment. GitHub Actions must compile and execute the new Compose test plus the connected suite. Static source checks are not substitutes for those gates.

## Protected invariants

App version 2.1.24 / versionCode 28, Room schema 17, backup schema 15, migration chain, FSRS/scheduling, package/signing identity, offline-first behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum are unchanged. No schema migration was added. V3 acceptance remains open; V4 remains planning-only.

---

### Original file: `BUILD_BATCH41_7_27_VERIFICATION_REPORT.md`

# Batch 41.7.27 verification report — Study Log mark visible read

Date: 2026-12-08
Source: cumulative `StudyForge/` extracted from Batch 41.7.26; updated to Batch 41.7.27.

## Implemented

- Added `Mark visible read (n)` for narrowed Study Log results containing unread entries.
- The callback is derived from the already filtered `visibleLogs` list and marks only unread IDs in that list.
- Existing global `Mark all read` remains unchanged.
- Added count-aware accessibility semantics and a stable test tag.
- Added Compose regression for search + Resolved filter composition, protecting both already-read matches and unread records hidden by the filter.
- Added `verify_v32_study_log_mark_visible_read.py` (10 checks) to Android CI static verification.

## Executed verification

- Study Log focused source verifiers: **141/141** across 13 scripts.
- Study Failure Log architecture: **13/13**.
- Question format rendering source verifier: **33/33**.
- `verify_release_2_1_24.py`: passed.
- `verify_backup_schema_15.py`: passed.
- `verify_migration_16_17.py`: passed.
- `verify_v2_source_integrity.py`: all reported source checks passed; instrumentation-execution limitation remains.
- `verify_v3_final_acceptance.py`: **11/11** static preparation checks passed; not Android runtime acceptance.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).

## Not run / remaining gates

Android Kotlin/Compose compilation, Android lint, JUnit execution, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device acceptance were **not run**. GitHub Actions must compile and execute the new Compose test plus the full connected suite. Static source checks are not substitutes for those gates.

## Protected invariants

App version 2.1.24 / versionCode 28, Room schema 17, backup schema 15, migration chain, package/signing identity, offline-first behavior, FSRS/scheduling, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum are unchanged. No schema migration was added. V3 acceptance remains open; V4 remains planning-only.

---

### Original file: `BUILD_BATCH41_7_28_VERIFICATION_REPORT.md`

# Batch 41.7.28 verification report — Study Log mark visible unread

Date: 2026-12-09  
Source: cumulative `StudyForge/` extracted from Batch 41.7.27; updated to Batch 41.7.28.

## Implemented

- Added `Mark visible unread (n)` for narrowed Study Log results containing read entries.
- The action targets only read IDs from the current `visibleLogs` set and uses the existing Room-backed `onMarkUnread` callback.
- Added count-aware accessibility semantics and a stable test tag.
- Added Compose regression for search + Resolved filter composition, protecting an already-unread match and a read record hidden by the filter.
- Added `verify_v32_study_log_mark_visible_unread.py` (10 checks) to Android CI.
- No Room/schema, migration, backup, FSRS, scheduling, app version, package, signing, or navigation changes.

## Executed verification

- Focused checks: **187/187** across 15 scripts. This includes 13 Study Log UI contracts plus Failure Log architecture (13/13) and question format rendering (33/33).
- `verify_release_2_1_24.py`: passed.
- `verify_backup_schema_15.py`: passed.
- `verify_v2_source_integrity.py`: passed.
- `verify_v3_final_acceptance.py`: **11/11** static preparation checks passed; not Android runtime acceptance.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- ZIP archive integrity checked with `unzip -t` after packaging.

## Not run / remaining gates

OpenJDK 21.0.12.1 is present. No executable Gradle wrapper, global Gradle, or ADB is available in this environment. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack, and physical-device acceptance were not run. GitHub Actions must execute the new Compose test and full connected suite. The user's intermediate device testing remains deferred until V3.10.

## Protected invariants

App 2.1.24 / code 28, Room 17, backup 15, migrations, package/signing identity, offline-first behavior, FSRS/scheduling, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum remain unchanged. V3 acceptance remains open; V4 remains planning-only.

---

### Original file: `BUILD_BATCH41_7_29_VERIFICATION_REPORT.md`

# Batch 41.7.29 verification report — Study Log mark visible resolved

Date: 2026-12-09  
Source: cumulative `StudyForge/` from Batch 41.7.28; updated to Batch 41.7.29.

## Implemented

- Added `Mark visible resolved (n)` for narrowed Study Log search/filter results containing unresolved entries.
- The action targets only unresolved IDs in the current `visibleLogs` list through the existing `onMarkResolved` callback.
- Already-resolved matches and unresolved entries filtered out of the visible result are protected.
- Made the bulk-action row horizontally scrollable to preserve access on narrow screens.
- Added count-aware accessibility semantics, a stable test tag, a Compose regression, and an 11-check source verifier wired into Android CI.
- No Room/schema, migration, backup, FSRS, scheduling, app version, package, signing, or navigation changes.

## Executed verification

- All 14 Study Log verifiers: **152/152** checks passed.
- Study Failure Log architecture: **13/13**.
- Study format-rendering source verifier: **33/33**.
- Release 2.1.24, backup schema 15, V2 source integrity, and V3 static acceptance-preparation verifiers passed.
- `python3 -m compileall -q tools`: exit code 0.
- Original `StudyForge_Plan.txt` checksum preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Not run / remaining gates

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack, and physical-device checks were not run. The new Compose regression is wired into GitHub Actions but has not executed.

Toolchain bootstrap was attempted and stopped because JDK 17 is absent and the current process is non-root; the bootstrap script cannot install JDK 17 through APT. OpenJDK 21 is present, but no Gradle wrapper/global Gradle, Android SDK or ADB is available.

## Protected invariants

App 2.1.24 / code 28, Room schema 17, backup 15, migrations, package/signing identity, offline-first behavior, FSRS/scheduling, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum remain unchanged. Intermediate phone testing remains deferred until V3.10. V3 acceptance remains open; V4 remains planning-only.

---

### Original file: `BUILD_BATCH41_7_2_VERIFICATION_REPORT.md`

# Batch 41.7.2 verification report

## CI failure addressed
GitHub Actions still reported unresolved imports for `androidx.compose.ui.test.assertExists` and `assertDoesNotExist`.

These are `SemanticsNodeInteraction` member assertion methods in the Compose UI test API, not top-level importable symbols. Removed only the two invalid imports; calls such as `.assertExists()` and `.assertDoesNotExist()` remain unchanged.

## Scope
- No production source changed.
- No dependency changes.
- All 15 Compose rendering/loading tests preserved.
- No database, schema, scheduling, navigation, package, or signing changes.

## Verification
- Static source checks: pending package-time execution.
- ZIP integrity: pending package-time execution.
- Android test Kotlin compilation and instrumentation: pending GitHub Actions. This environment has no Android SDK/Gradle toolchain, so no local Android compile is claimed.

---

### Original file: `BUILD_BATCH41_7_31_VERIFICATION_REPORT.md`

# Batch 41.7.31 verification report

## Implemented

- Reopen individual resolved Study Log entries.
- Reopen only resolved entries in a narrowed visible result set.
- Preserve read/unread state with a Room update that changes only `isResolved`.
- Keep retry, diagnostics, review history and FSRS/scheduling independent.
- Add a Compose regression for filtered bulk + per-entry reopen and protection of hidden/read-state records.
- Wire the new source verifier into Android CI and update the existing accessibility verifier for both resolution states.

## Lightweight verification

- All 16 `verify_v32_study_log_*.py` scripts passed.
- New reopen-resolved verifier: 12/12.
- Updated retry/accessibility verifier: 11/11.
- Python `compileall` passed.
- Full per-script output: `BUILD_BATCH41_7_31_STATIC_CHECKS.log`.
- Original `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Not run

The current environment has OpenJDK 21 but no Gradle executable, Gradle wrapper or ADB. Android SDK availability was not established. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run. GitHub Actions remains the required Android compile and instrumentation gate.

## Preserved constraints

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum remain unchanged. User testing of intermediate patches remains deferred until V3.10. V4 is planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_7_33_VERIFICATION_REPORT.md`

# Batch 41.7.33 verification report

| Gate | Result | Evidence |
|---|---|---|
| Study Log focused source verifiers | PASS — 202/202 | 18 scripts, including category filter |
| New category-filter verifier | PASS — 13/13 | `tools/verify_v32_study_log_category_filter.py` |
| Python tooling syntax | PASS | `python3 -m compileall -q tools` |
| Original project plan checksum | PASS | SHA-256 unchanged |
| Android Kotlin/Compose compile | NOT RUN | Gradle/Wrapper and JDK 17 unavailable |
| Android lint / unit tests | NOT RUN | Gradle/Wrapper unavailable |
| Room / Compose instrumentation | NOT RUN | Android SDK / ADB unavailable |
| APK / emulator / TalkBack / device | NOT RUN | Android toolchain unavailable; user defers device testing to V3.10 |

This is source-level verification only. GitHub Actions is required for Android compilation and instrumentation. See `V3.2_BATCH_41_7_33_STUDY_LOG_FAILURE_CATEGORY_FILTER.md` and `BUILD_STATUS.md`.

---

### Original file: `BUILD_BATCH41_7_38_VERIFICATION_REPORT.md`

# Verification report — V3.2 Batch 41.7.38 (2026-12-09)

## Implemented

- Added category-by-category comparison between the current and preceding seven-day UTC periods.
- Displays current count, previous count and the derived change for up to three deterministic category rows.
- Preserves categories that appear only in the previous period, showing zero current failures.
- Added aggregate recurring-category alerts for categories with at least two failures in the current seven-day period, with increasing/decreasing/unchanged labels.
- Kept existing question-level recurring insights, overall trend, filters, exports and collapsed-by-default behavior.
- Added a Compose regression covering a stable overall total while one category rises, a stable category, and a previous-period-only category.
- Added a 15-check source verifier and wired it into `.github/workflows/android-apk.yml`.

## Local verification

- All 23 `tools/verify_v32_study_log_*.py` scripts passed (**276/276 checks**); detailed output is in `BUILD_BATCH41_7_38_STATIC_CHECKS.log`.
- Python `compileall` passed.
- `verify_study_format_rendering.py`: 33/33.
- Navigation layout, release 2.1.24, backup schema 15, V3 paging foundation and V2 source-integrity checks passed.
- `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version remains 2.1.24 / code 28; Room schema 17; backup schema 15.

## Not run / remaining gate

The environment has OpenJDK 21.0.12.1 but no Gradle executable, Gradle Wrapper, Android SDK or ADB. Therefore Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were **not run**. GitHub Actions must compile the project and execute the added Compose regression plus the full connected suite. Static checks do not establish Android compilation or runtime correctness.

User-requested testing cadence remains in effect: do not request intermediate phone testing; consolidate personal acceptance at V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_7_39_VERIFICATION_REPORT.md`

# Batch 41.7.39 verification report

- Source baseline: cumulative `StudyForge` folder from Batch 41.7.38.
- New feature: Study Log recurring patterns grouped by `(questionId, failureCategory)`; threshold 2+; deterministic ordering; latest occurrence shown; maximum five UI rows.
- New Compose regression: `studyLogRecurringFailurePatternsGroupByQuestionAndCategory` (added to Android connected test source; not executed locally).
- New source verifier: `tools/verify_v32_study_log_recurring_patterns.py` — 13/13.
- All 24 focused Study Log verifiers: 291/291 checks passed.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).
- Environment: OpenJDK 21.0.12.1 present. JDK 17, Gradle, wrapper, Android SDK and ADB unavailable.
- Not run: Android Kotlin/Compose compile, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests. GitHub Actions remains required.
- Protected metadata and behavior unchanged: app 2.1.24/code 28, Room 17, backup 15, FSRS/scheduling, retry behavior, 3,000 ms timeout, package/signing identity, offline-first, full-width overlay navigation.

---

### Original file: `BUILD_BATCH41_7_3_VERIFICATION_REPORT.md`

# Batch 41.7.3 verification report

## CI failure addressed
The emulator completed 30/31 tests. The only failure was `failedOptionalContentLoadShowsRetryAndRecovers`, which expected a retry button for a Flashcard after its optional rich-content query failed. That expectation contradicted the non-blocking supplemental-content design.

## Production behavior change
- Optional rich-content errors are hidden for ordinary question types; their base question and answer controls remain usable.
- Explicit retry remains for content-dependent formats: Derivation, Image Occlusion, and Numerical.
- Multipart part-load failures retain their own retry path.
- The retry action still clears cached payload/error state and increments the retry token.

## Test change
- Replaced the stale Flashcard retry/recovery test with `failedOptionalContentLoadDoesNotBlockBaseQuestion`.
- The test now asserts the question is ready, `Show answer` is available, and no blocking retry UI is shown after an optional-content read failure.
- All other format tests remain unchanged.

## Verification status
- Focused format-rendering verifier: 23/23 passed.
- ZIP integrity: passed (402 entries). Original `StudyForge_Plan.txt` SHA-256 unchanged.
- Android compile and instrumentation: pending GitHub Actions. No emulator pass is claimed locally.

---

### Original file: `BUILD_BATCH41_7_40_VERIFICATION_REPORT.md`

# Batch 41.7.40 verification report — 2026-12-09

## Source change

Extended Study Log's privacy-conscious summary clipboard export with:

- recurring exact question/category-pair count (2+ occurrences);
- recurring category count and deterministic category/count rows (2+ visible entries);
- explicit zero values for both recurrence aggregates when the summary is empty.

The export continues to use `visibleLogs`. It does not include question IDs, prompts, messages, subject/chapter labels or pair identities. The full diagnostics export is unchanged.

## Checks run

| Check | Result | Execution environment |
|---|---:|---|
| Focused Study Log source verifiers | 24 scripts, 295/295 checks | Host Python 3 |
| `python3 -m compileall -q tools` | Passed | Host Python 3 |
| `python3 tools/verify_study_format_rendering.py` | 33/33 | Host Python 3 source-contract check |
| `python3 tools/verify_navigation_layout.py` | Passed | Host Python 3 source-contract check |
| `python3 tools/verify_release_2_1_24.py` | Passed | Host Python 3 source-contract check |
| `python3 tools/verify_v2_source_integrity.py` | Passed; instrumentation explicitly marked not run | Host Python 3 source-contract check |
| `python3 tools/verify_backup_schema_15.py` | Passed | Host Python 3 source-contract check |
| `python3 tools/verify_v3_paging_foundation.py` | Passed | Host Python 3 source-contract check |
| `sha256sum StudyForge_Plan.txt` | `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged) | Host |

The first combined verification shell command reached its 120-second command timeout after printing the format-rendering and several architecture checks. The remaining named checks were then run individually and passed. This timeout was a verification-command budget limit, not a reported test failure.

## Android gates not run

Environment inspection: OpenJDK 21.0.12.1 is installed; JDK 17, Gradle executable, Gradle Wrapper, Android SDK (`ANDROID_HOME`) and ADB are unavailable. Therefore Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run. GitHub Actions remains required to compile the app and execute the Compose clipboard regression and full connected suite.

## Preserved invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original project-plan checksum remain unchanged. No database migration or persistence behavior was added. User phone acceptance remains deferred until V3.10; V4 is planning-only and V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_7_41_VERIFICATION_REPORT.md`

# Batch 41.7.41 verification report — 2026-12-09

## Source change

Added a recurring-incident investigation timeline to Study Log Failure insights. Repeated exact `(questionId, failureCategory)` groups show first/latest occurrence, total count, resolved/unresolved counts and up to three latest event timestamps in chronological order. Results are deterministically ordered and limited to five groups. The timeline is read-only, independent of list filters, and does not change persisted records or scheduling.

## Checks run

| Check | Result | Execution environment |
|---|---:|---|
| Focused Study Log source verifiers | 25 scripts, 311/311 checks | Host Python 3 |
| `python3 -m compileall -q tools` | Passed | Host Python 3 |
| `python3 tools/verify_study_format_rendering.py` | 33/33 | Host Python 3 source-contract check |
| `python3 tools/verify_navigation_layout.py` | Passed | Host Python 3 source-contract check |
| `python3 tools/verify_release_2_1_24.py` | Passed | Host Python 3 source-contract check |
| `python3 tools/verify_v2_source_integrity.py` | Passed; instrumentation explicitly marked not run | Host Python 3 source-contract check |
| `python3 tools/verify_backup_schema_15.py` | Passed | Host Python 3 source-contract check |
| `python3 tools/verify_v3_paging_foundation.py` | Passed | Host Python 3 source-contract check |
| `sha256sum StudyForge_Plan.txt` | `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged) | Host |

## Toolchain bootstrap attempt

Re-inspected the environment and attempted `ANDROID_CMDLINE_TOOLS_ZIP_URL=https://dl.google.com/android/repository/commandlinetools-linux-15859902_latest.zip timeout 90s bash scripts/bootstrap_android_tools.sh`. The attempt timed out after 90 seconds during `apt-get update`; Debian package repositories repeatedly returned `Ign`. No toolchain components were verified or installed by this attempt. Current environment has OpenJDK 21.0.12.1; JDK 17, Gradle executable, Gradle Wrapper, Android SDK and ADB remain unavailable.

## Android gates not run

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run. GitHub Actions must compile and execute the new Compose regression and full connected suite. The host source verifiers do not establish Android runtime correctness.

## Preserved invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original project-plan checksum remain unchanged. No schema migration or persistence behavior was added. User phone acceptance remains deferred until V3.10; V4 is planning-only and V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_7_42_VERIFICATION_REPORT.md`

# Build verification report — V3.2 Batch 41.7.42

## Implemented

Study Log recurring-incident navigation: open the latest occurrence for a repeated question/category pair, clear view-only filters that could hide related entries, move chronologically with Previous/Next across all matching records, scroll to and highlight the active record, and close the investigation strip. The helper retains stable log IDs for navigation. No record state or persistence changes.

## Host-side verification

- 26 Study Log source verifiers: **328/328 passed**.
- Study question format rendering source verifier: **33/33 passed**.
- `python3 -m compileall -q tools`: passed.
- Navigation layout verifier: passed.
- Release 2.1.24 verifier: passed.
- Backup schema 15 verifier: passed.
- V2 source-integrity verifier: passed; its own report notes instrumentation tests have not run locally.
- V3 paging foundation verifier: passed.
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).

Exact lightweight command set:

```bash
for f in tools/verify_v32_study_log_*.py; do python3 "$f"; done
python3 tools/verify_study_format_rendering.py
python3 -m compileall -q tools
python3 tools/verify_navigation_layout.py
python3 tools/verify_release_2_1_24.py
python3 tools/verify_backup_schema_15.py
python3 tools/verify_v2_source_integrity.py
python3 tools/verify_v3_paging_foundation.py
```

## Toolchain and unrun gates

Environment recheck found OpenJDK 21.0.12.1, but no JDK 17, Gradle executable, Gradle Wrapper, Android SDK or ADB. `ANDROID_HOME` and `ANDROID_SDK_ROOT` are unset. The preceding bootstrap attempt timed out during Debian APT repository refresh, so this batch did not repeat the blocked package installation or download large Android components. Android Kotlin/Compose compile, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device testing were **not run**. GitHub Actions remains required to compile and execute the new Compose regression.

## Protected project state

App version 2.1.24/code 28; Room schema 17; backup schema 15; migrations; FSRS/scheduling; retry behavior; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; and original plan checksum preserved. No DB migration or persistence behavior added. Personal phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_7_43_VERIFICATION_REPORT.md`

# Build verification report — V3.2 Batch 41.7.43

## Implemented

Read-only comparison of up to two recurring Study Log incidents, including frequency, resolved/unresolved counts, elapsed span and a deterministic persistence comparison. Added a Compose regression and CI-wired source verifier. Corrected the privacy-conscious summary export to print the recurring-question-group count numerically.

## Host-side verification

- Focused Study Log source verifiers: **27 scripts, 341/341 checks passed**.
- `python3 -m compileall -q tools`: passed.
- Study question format-rendering source verifier: **33/33 passed**.
- Navigation layout verifier: passed.
- Release 2.1.24 verifier: passed.
- Backup schema 15 verifier: passed.
- V2 source-integrity verifier: passed; it explicitly notes Android instrumentation has not run locally.
- V3 paging foundation verifier: passed.
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).

Exact lightweight command set:

```bash
for f in tools/verify_v32_study_log_*.py; do python3 "$f"; done
python3 -m compileall -q tools
python3 tools/verify_study_format_rendering.py
python3 tools/verify_navigation_layout.py
python3 tools/verify_release_2_1_24.py
python3 tools/verify_backup_schema_15.py
python3 tools/verify_v2_source_integrity.py
python3 tools/verify_v3_paging_foundation.py
```

## Android/toolchain gates not run

OpenJDK 21.0.12.1 is available; JDK 17, Gradle executable/Wrapper, Android SDK and ADB are unavailable. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were **not run**. GitHub Actions remains required to compile and execute the Compose regression.

## Protected project state

App version 2.1.24/code 28; Room schema 17; backup schema 15; migrations; FSRS/scheduling; retry behavior; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; and original plan checksum preserved. No database migration or persistence behavior added. Personal phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_7_44_VERIFICATION_REPORT.md`

# Build verification report — V3.2 Batch 41.7.44

## Implemented

Final Study Log polish: custom inclusive local-calendar date range, validation for incomplete/invalid/reversed dates, filter/export composition, clear/reset behavior, and cleanup of stale incident comparison/investigation presentation state. Added two Compose regressions and a 20-check CI-wired source verifier. This is the second and final planned comprehensive Study Log update after Batch 41.7.43.

## Host-side verification

- Focused Study Log source verifiers: **28 scripts, 361/361 checks passed**.
- `python3 -m compileall -q tools`: passed.
- Study question format-rendering source verifier: **33/33 passed**.
- Navigation layout verifier: passed.
- Release 2.1.24 verifier: passed.
- Backup schema 15 verifier: passed.
- V2 source-integrity verifier: passed; explicitly notes Android instrumentation has not run locally.
- V3 paging foundation verifier: passed.
- Standalone date-range helper smoke using Kotlin/JVM 1.9.0 and JRE 21 in `Asia/Karachi`: **5/5 passed**.
- Original `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).

Exact lightweight command set:

```bash
for f in tools/verify_v32_study_log_*.py; do python3 "$f"; done
python3 -m compileall -q tools
python3 tools/verify_study_format_rendering.py
python3 tools/verify_navigation_layout.py
python3 tools/verify_release_2_1_24.py
python3 tools/verify_backup_schema_15.py
python3 tools/verify_v2_source_integrity.py
python3 tools/verify_v3_paging_foundation.py
```

Full output is recorded in `BUILD_BATCH41_7_44_STATIC_CHECKS.log`.

## Android/toolchain gates not run

OpenJDK 21.0.12.1 and Kotlin/JVM 1.9.0 are available; JDK 17, Gradle executable/Wrapper, Android SDK and ADB are unavailable. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were **not run**. The standalone helper smoke is not an Android build. GitHub Actions must compile the app and execute the new Compose regressions.

## Protected project state

App version 2.1.24/code 28; Room schema 17; backup schema 15; migrations; FSRS/scheduling; retry behavior; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; and original plan checksum preserved. No database migration or persistence behavior added. Personal phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `BUILD_BATCH41_7_4_VERIFICATION_REPORT.md`

# Batch 41.7.4 verification report

## CI failure addressed

The supplied GitHub Actions log shows one failure in the 32-test `:app:connectedDebugAndroidTest` run: `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried` timed out waiting for a Compose condition after 10 seconds. The remaining tests completed without a reported failure.

## Implementation

The required-content path was inspected and retained: Derivation, Image Occlusion and Numerical still show an explicit Retry action after a failed rich-content load. Optional rich-content failures for ordinary question formats remain non-blocking.

To make the failing Compose path directly observable and prove full recovery:

- Added stable test tags for the required-content error and Retry button.
- Changed the Derivation regression test to wait for the tagged Retry action rather than relying only on button text semantics.
- Made the retry callback return a valid serialized Derivation block on its second invocation.
- Asserted that the error/retry state disappears and the interactive Derivation practice step renders.
- Extended the focused renderer verifier with those regression requirements.

## UI audit

The source review confirms the Batch 41.5 overlay navigation and full-width workspace are still present. There is no permanent left rail or bottom bar. The global app menu floats at the top-right; Study-specific options remain in a separate top-left overlay menu. The question workspace remains a one-card vertical scroll with top reset on question change. Physical-device visual validation remains outstanding.

## Host/source verification

- All 79 non-benchmark Python commands from `.github/workflows/android-apk.yml` passed in four bounded groups.
- `verify_study_format_rendering.py`: 25/25.
- `verify_study_question_loading.py`: 19/19.
- `verify_study_ui_performance.py`: passed.
- `verify_navigation_layout.py`: passed.
- `verify_v32_derivation_practice.py`: 21/21.
- `verify_v32_derivation_integrity.py`: 11/11.
- `verify_v32_derivation_editor.py`: 15/15.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` hash verified unchanged.

The 10k/50k scalability benchmark was not repeated because no database or performance-sensitive code changed in this batch.

## Android/runtime status

No Gradle executable/wrapper or Android SDK/ADB is available in this environment. Therefore Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, the connected Compose tests, APK assembly and physical-device tests were not run. The user-reported timeout remains pending confirmation from a fresh GitHub Actions run on this batch.

## Invariants

App version `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior and the accepted overlay-navigation layout are unchanged. V4 remains planning-only. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `BUILD_BATCH41_7_5_VERIFICATION_REPORT.md`

# Batch 41.7.5 verification report

- Focused Study renderer source verifier: **27/27 passed**.
- Python tool compilation (`python3 -m compileall -q tools`): **passed**.
- Uploaded GitHub Actions log archive: **31/32 connected tests passed**; the sole failure is the combined Derivation retry wait at test line 124.
- Added CI retention for Android connected-test XML/HTML reports and emulator additional output (`if: always()`, 14-day retention).

Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected emulator tests, APK assembly and physical-device tests were **not run locally**. Runtime acceptance remains pending a fresh GitHub Actions run.

---

### Original file: `BUILD_BATCH41_7_7_VERIFICATION_REPORT.md`

# Batch 41.7.7 verification report — Study loading and in-place retry UI

Date: 2026-12-07  
Baseline: user-provided `StudyForge-V3.2-Batch-41.7.6-Derivation-Retry-Test-Fix.zip`  
Bug evidence: user-provided `logs_128975196812.zip`

## Results

| Check | Result | Scope |
|---|---:|---|
| Study format renderer verifier | **32/32 passed** | Static/source-contract checks, including all registered renderer cases and gated Derivation + Multipart retry coverage |
| Study question loading verifier | **23/23 passed** | Static/source-contract checks for bounded loading, cache generation, retries, and parent-card visibility |
| Python compileall | **Passed** | `python3 -m compileall -q tools` |
| Android instrumentation Kotlin compile | **Not run** | No local Gradle executable/wrapper or Android SDK/ADB |
| Android connected tests / Room runtime tests | **Not run** | Requires GitHub Actions / Android emulator |
| APK assembly | **Not run** | Requires Android toolchain |

Full focused command output: `BUILD_BATCH41_7_7_STATIC_CHECKS.log`.

## Diagnosis of the user's latest log

The log archive identifies a test-source compile error at `StudyQuestionFormatRenderingTest.kt:137:73`: `Unresolved reference 'assertDoesNotExist'`. The call was being made on an `onAllNodesWithText` collection, not a single-node interaction. The test now uses `fetchSemanticsNodes().isEmpty()` for the collection. This failure happened during `:app:compileDebugAndroidTestKotlin`, before the connected tests could start; it was not the same as the earlier Compose runtime timeout.

## Implementation summary

Batch 41.7.6 only made the Derivation test loader deterministic. Batch 41.7.7 is the first batch in this retry sequence that changes production Study UI behavior:

- The question card and parent prompt remain visible during supplemental loading/retry.
- A compact status/progress indicator is rendered inside the relevant supplemental-content area rather than replacing the card.
- Derivation, Image Occlusion and Multipart have explicit loading labels; failure shows `Retry details` / `Retry parts`.
- Retry clears only the failed payload source, preserving any healthy cache and the active question/session.
- Empty/malformed required Derivation payloads and invalid/missing Image Occlusion image data are surfaced as recoverable errors.
- Gated Compose test fixtures prove the question remains present during active Derivation and Multipart retry, then assert the content appears after completion.

The previous 8-second per-payload bounded reads, query concurrency, Multipart-first payload commit, cancellation behavior, and Batch 41.7.5 CI artifact upload are retained.

## Environment limitation

The Android toolchain bootstrap was attempted. The setup stopped at `apt-get update` because the configured Debian package repositories timed out, so Gradle/JDK 17/Android SDK/ADB could not be installed. Therefore no claim is made that Kotlin/Compose compilation, emulator tests or APK assembly passed. GitHub Actions is the required next gate.

## Protected invariants

App 2.1.24 / versionCode 28, Room schema 16, backup schema 15, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation and original project plan SHA remain unchanged. V4 remains planning-only.

---

### Original file: `BUILD_BATCH41_7_8_VERIFICATION_REPORT.md`

# Batch 41.7.8 verification report

This is a static/source + host SQLite verification report, not Android runtime acceptance.

| Check | Result |
|---|---:|
| Question-format renderer | 31/31 |
| Study question loading | 22/22 |
| Study failure Log architecture | 13/13 |
| Room 16->17 exact SQL migration smoke | Passed |
| V3 Batch 8 readiness | 9/9 |
| V3 final acceptance preparation | 11/11 |
| V2 source integrity | Passed |
| Python compileall | Passed |

The migration smoke executes the SQL extracted from `MIGRATION_16_17` in SQLite, confirms the existing `questions` row remains, inserts a failure-log row and reads its category back. A Room instrumentation test also now verifies DAO persistence and unread-count behavior, but it has not been executed here.

Android build/runtime checks were not run. The required bootstrap script was attempted but APT repository access timed out. Java 21 is installed; no Gradle executable/wrapper, Android SDK or ADB is available. GitHub Actions must verify Kotlin/Compose compilation, Room migration on Android, connected instrumentation and APK assembly. Physical-device acceptance remains required.

---

### Original file: `BUILD_BATCH41_7_9_VERIFICATION_REPORT.md`

# V3.2 Batch 41.7.9 verification report

## Result

The targeted source changes and focused static verifiers pass. The timeout fix has **not** yet been verified by a fresh Android connected-test run.

## Prior failing evidence

The supplied Batch 41.7.8 connected-test artifact reported 36/37 passing. The only failure was `requiredDerivationTimeoutIsLoggedAsTimeout` at test line 191. Its `TIMEOUT` category assertion succeeded; the minimum elapsed-duration assertion failed.

## Verification in this batch

| Check | Result |
|---|---:|
| Study format renderer source verifier | 32/32 |
| Study loading source verifier | 22/22 |
| Study failure Log architecture verifier | 13/13 |
| Python tool compileall | Passed (exit 0) |
| Original StudyForge plan hash | Unchanged |

The Python process emitted an unrelated spreadsheet-runtime warm-up warning on stderr, but each command returned exit code 0 and all reported source checks passed.

## Android toolchain status

Java/Javac 21.0.12.1 is installed. Gradle, Gradle Wrapper, Android SDK and ADB are absent. `/dev/kvm` is absent. The repository bootstrap script was attempted for 60 seconds and timed out during APT repository refresh.

No Android Kotlin/Compose compile, lint, JUnit, Room instrumentation, connected emulator test, APK assembly or physical-device test was performed.

## Next acceptance step

Push this package to GitHub and rerun Actions. Require the timeout test and the full connected suite to pass. Preserve the 3-second deadline and approved automatic skip / retry-later behavior.

---

### Original file: `BUILD_BATCH41_7_FORMAT_RENDERING_TEST_MATRIX.md`

# Batch 41.7 — Question format Compose test matrix

All cases below are implemented in `app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt` and execute through the existing `:app:connectedDebugAndroidTest` workflow job. They are **added tests, not locally executed Android results**.

| Question format | Compose test assertion |
|---|---|
| Flashcard | Base card, prompt and Show answer control render |
| MCQ | Options and Check answer control render |
| True/False | True/False choice controls render |
| Multi-select | Multi-answer selection instruction and controls render |
| Cloze | Masked deletion prompt renders |
| Matching | Pair selector controls render |
| Ordering | Ordered items and move controls render |
| Multipart | Saved child-part prompts render |
| Derivation | Interactive derivation step UI renders from structured block |
| Numerical | Verified Numerical Practice template produces an equation prompt |
| Image Occlusion | Region answer fields render and the embedded diagram decodes asynchronously |

## Loading/recovery regressions

- A stalled optional rich-content read must not block the base Flashcard renderer.
- A stalled Multipart-part read must not block the parent prompt.
- Available Multipart parts must render within a 2-second test deadline even while the optional rich-content callback remains suspended (the production optional-content deadline is 8 seconds).
- A failed optional-content read must show a Retry action; retrying with a successful callback must clear the error and recover the question.

The suite contains 15 test methods total: 11 format-rendering tests and 4 loading/recovery tests.

---

### Original file: `BUILD_BATCH41_7_VERIFICATION_REPORT.md`

# Build and verification report — V3.2 Batch 41.7

Date: 2026-12-03

## Result

<text>Batch 41.7 source checks passed. Android runtime acceptance remains pending.</text>

## Root cause and fix

A slow optional rich-content query could still gate the entire Study question card, even though Batch 41.6 had made payload reads concurrent. In Multipart hydration, the UI also awaited the rich-content task before writing the completed child-part result into Compose state. Batch 41.7 makes base question rendering non-blocking and commits Multipart parts first. Rich-content blocks are supplemental; they are loaded asynchronously and update the visible card in place. Multipart pending/error/retry state is local to its part area. Image bitmap decoding is off the Compose main thread.

## Completed checks

| Check | Result |
|---|---:|
| Python commands in Android workflow | **80/80 passed** |
| Study payload loading verifier | **19/19** |
| Question-format rendering verifier | **21/21** |
| Question Pack verifier | **27/27** |
| Typed question-format routing verifier | **15/15** |
| Numerical integration verifier | **10/10** |
| Numerical Study/Exam flow verifier | **11/11** |
| V3 Batch 7 readiness verifier | **9/9** |
| Study performance verifier | Passed |
| Python `compileall` | Passed |
| Standalone Kotlin `BoundedLoad` smoke | Success, timeout and cancellation passed |
| Original `StudyForge_Plan.txt` SHA-256 | Unchanged |
| ZIP archive integrity | Passed after packaging |

All four CI verifier groups contain 20/20 passing commands. Full stdout is in `BUILD_BATCH41_7_CI_VERIFIER_SWEEP.log`.

## Test coverage added

15 Android Compose instrumentation test methods cover all 11 registered question formats plus loading, Multipart-priority and Retry recovery regressions. See `BUILD_BATCH41_7_FORMAT_RENDERING_TEST_MATRIX.md`.

## Not run / still required

- Android lint and Kotlin/Compose compilation
- `:app:testDebugUnitTest`
- `:app:connectedDebugAndroidTest` (including the new 15 Compose rendering tests and Room runtime tests)
- Debug APK assembly
- Physical-device checks for loading latency, card transitions, Multipart rendering, Image Occlusion image decode and retry behavior

The local environment has `kotlinc` but no Gradle executable/wrapper or Android SDK/ADB. Thus static verifiers and a narrow standalone Kotlin smoke test are not substitutes for the Android CI build or runtime suite.

## Invariants

App version 2.1.24/code 28; Room schema 16; backup schema 15; migrations; FSRS/scheduling; package/signing identity; offline-first operation; full-width overlay navigation; and original `StudyForge_Plan.txt` remain unchanged.

---

### Original file: `BUILD_BATCH41_8_VERIFICATION_REPORT.md`

# Build and verification report — V3.2 Batch 41.8

**Date:** 2026-12-09  
**Source baseline:** cumulative Batch 41.7.44 + Forgotten recovery queue

## Implemented

- Added a Room-backed `Forgotten` Study mode selecting only `lapseCount > 0` questions.
- Added deterministic priority: lapse count descending, incorrect count descending, due timestamp ascending, stable ID ascending.
- Exposed Forgotten in Study mode chips and the Study overlay menu, added explanatory text, and allowed the mode in saved-session creation/restoration.
- Added unit query-contract coverage and Room instrumentation regression coverage.
- Added `tools/verify_v32_forgotten_recovery_queue.py` (13 checks) to `.github/workflows/android-apk.yml`; updated the navigation mode inventory.

## Checks run

| Check | Result |
|---|---:|
| Forgotten recovery source verifier | 13/13 passed |
| Navigation layout verifier | Passed |
| Study UI performance verifier | Passed |
| Host SQLite predicate/order smoke | Passed; expected 3 lapsed standard-review IDs |
| Python `compileall` | Passed |
| Release identity verifier | Passed |
| V2 source-integrity verifier | Passed |
| Backup schema 15 verifier | Passed |
| V3 final-acceptance preparation verifier | Passed |
| Study Log final-polish verifier | 20/20 passed |
| Original `StudyForge_Plan.txt` SHA-256 | Unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` |

## Not run / limitations

The environment still lacks the project JDK 17, Gradle executable/Wrapper, Android SDK and ADB. Therefore Android Kotlin/Compose compilation, lint, JUnit execution, Room instrumentation (including the new regression), APK assembly, emulator, TalkBack and physical-device testing were **not run**. Static checks and host SQLite smoke do not substitute for Android runtime verification. GitHub Actions must compile and execute the new test.

## Protected invariants

App version `2.1.24` / code `28`; Room schema `17`; JSON backup schema `15`; complete migration chain; FSRS/scheduling behavior; 3-second required-payload timeout; retry/cancellation behavior; package/signing identity; offline-first behavior; full-width overlay navigation; and original plan checksum remain unchanged. V4 remains planning-only. V3 acceptance remains open; user testing remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_9_VERIFICATION_REPORT.md`

# Build and verification report — V3.2 Batch 41.9

**Date:** 2026-12-09  
**Source baseline:** cumulative Batch 41.8 + Forgotten queue regression hardening

## Changes

- Added Room instrumentation coverage that combines Forgotten mode with saved-session subject, chapter, tag, difficulty, status and performance filters and confirms the session limit is respected.
- Added a read-only snapshot regression covering review counters, lapse count, due date, legacy interval/ease/repetition state, learning state, FSRS state and last-reviewed time.
- Added a stable-ID tie-break regression when all earlier priority fields match.
- Expanded the CI-wired Forgotten source verifier from 13 to 16 checks.
- No production behavior or database schema changed.

## Checks run

| Check | Result |
|---|---:|
| Forgotten recovery source verifier | 16/16 passed |
| Navigation layout verifier | Passed |
| Study UI performance verifier | Passed |
| Python `compileall` | Passed |
| ZIP integrity | To be checked at packaging |

## Not run / limitations

Android Kotlin/Compose compilation, lint, JUnit execution, Room instrumentation (including the three new tests), APK assembly, emulator and physical-device/TalkBack testing were not run. The environment lacks Gradle/Wrapper and Android SDK/ADB. GitHub Actions remains the required Android verification gate. Static checks are not runtime proof.

## Protected invariants

App version `2.1.24` / code `28`; Room schema `17`; JSON backup schema `15`; complete migration chain; FSRS/scheduling behavior; 3-second required-payload timeout; retry/cancellation behavior; package/signing identity; offline-first behavior; full-width overlay navigation; and original plan checksum remain unchanged. V4 remains planning-only. V3 acceptance remains open; user testing remains deferred until V3.10.

---

### Original file: `BUILD_BATCH41_VERIFICATION_REPORT.md`

# Batch 41 verification report

Date: 2026-12-01

## Completed checks

- Dedicated `tools/verify_question_pack.py`: **16/16 passed**.
- Existing Android CI Python verifier scripts, excluding the scalability benchmark: **75/75 passed**. This includes the new Question Pack verifier and the Batch 40 bulk-actions verifier.
- Existing scalability benchmark: **passed** at both configured sizes (10,000 and 50,000 questions); all benchmark checks passed.
- `python3 -m compileall -q tools`: **passed**.
- Sample Question Pack parsed as JSON and passed its shape/content checks.
- Protected original plan checksum: **matches** the handoff SHA-256.

Full host-check transcript: `BUILD_BATCH41_STATIC_CHECKS.log`.

## Not run

The following were not run and must not be inferred from static checks:

- `:app:compileDebugKotlin`
- `:app:lintDebug`
- `:app:testDebugUnitTest`
- `:app:connectedDebugAndroidTest`
- `:app:assembleDebug` / release assembly
- APK installation, Question Pack import on a physical device, and TalkBack checks

Reason: this environment has no Gradle executable, no Gradle wrapper, no Android SDK/ADB, and only JDK 21. The project targets Java 17.

The new Kotlin tests in `QuestionPackCodecTest.kt` are committed to the source tree but remain unexecuted pending GitHub Actions.

## Acceptance caveats

- Room transaction behavior and UI behavior still require Android CI and device verification.
- Imported numerical templates are downgraded to `DRAFT`, even when the source pack marked them `VERIFIED`; they must be re-verified locally before generated-value practice.
- Image Occlusion is intentionally excluded from Question Pack v1.
- V3 acceptance remains open.

---

### Original file: `CHANGELOG_BATCH41_18.md`

# Changelog — Batch 41.18

- Added Room close/reopen coverage proving collection deletion clears only saved-session references to the deleted collection across Practice, Review, Forgotten and Exam modes.
- Added preservation checks for presets referencing another collection and presets with no collection filter.
- Added a 12-check static verifier to the Android CI workflow.
- No production code, schema, migration, backup, FSRS, app identity or UI behavior changed.

---

### Original file: `CHANGELOG_BATCH41_19.md`

# Batch 41.19

- Added Room rollback regression for collection deletion when saved-session reference cleanup succeeds but the transaction subsequently fails.
- Verified the exact saved-session preset and collection survive database close/reopen unchanged.
- Added 10-check static verifier and wired it into Android CI.
- No production behavior, schema, migrations, backup, FSRS, UI, or release identity changes.

---

### Original file: `CHANGELOG_BATCH41_5_1.md`

# Batch 41.5.1 — Kotlin compile fix

- Fixed `StudyForgeApp.kt` unresolved reference `Icons.Default.Quiz` in `EmptyState`.
- Reused the already imported and supported `Icons.Default.School` icon. This is a compile-only correction; navigation and application behavior are unchanged.
- No production data, database schema, backup schema, package identity, signing, FSRS, or scheduling changes.

## Verification
- Confirmed the unresolved `Quiz` reference is absent from `StudyForgeApp.kt`.
- Confirmed `School` is imported and used by existing code in the same file.
- ZIP integrity verified after packaging.
- Android Gradle compilation, lint, JUnit, and Room instrumentation must still be run by GitHub Actions.

---

### Original file: `CHANGELOG_BATCH41_6.md`

# Batch 41.6 — Study loading recovery (2026-12-03)

- Kept the full-width overlay navigation and the current/next question cache.
- Loads rich-content blocks and Multipart child parts concurrently for each preloaded question instead of serially.
- Adds independent 10-second timeouts and recoverable error states for both payload reads.
- Consolidates the progress UI into one question-details loading indicator and adds a retry action that reloads only the active card.
- Added `verify_study_question_loading.py` to Android CI. New loading verifier: 10/10; existing Study performance verifier passed; complete current workflow Python verifier/benchmark set: 79/79.
- Android lint/Compose compilation, JUnit, Room instrumentation, APK assembly and phone timing checks remain pending GitHub Actions/device validation. No Room/backup schema, version, FSRS/scheduling, package/signing or original plan changes.

---

### Original file: `CHANGELOG_BATCH41_7.md`

# Batch 41.7 changelog — Study Log diagnostics

## Batch 41.7.38 — Category comparisons and recurring-category alerts (2026-12-09)

- Added category-specific comparison of current vs previous seven-day UTC periods, including previous-only categories and deterministic ordering.
- Added aggregate recurring-category alerts for categories with two or more failures in the current period.
- Extended Compose regression coverage and wired a 15-check static verifier into Android CI.
- No database, schema, persistence, retry, FSRS or scheduling changes. Android compilation/instrumentation remains a CI gate.

## Batch 41.7.37 — Failure trends

- Added aggregate daily failure counts, seven-day comparison, direction indicator and recent category counts.
- Kept trends independent of active list filters and excluded future-dated records.

---

### Original file: `HANDOFF_FOR_NEW_CHAT.md`

# Current continuation directive — StudyForge V3.2 Batch 41.66 (2026-12-10)

Continue from the cumulative Batch 41.66 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability and guardrails) remains underway. Batch 41.66 adds CI regression protection for bounded ID-set reads: the Study queue hard cap and 900-ID query chunks, stable hydration ordering, one-ID retry hydration, and bounded relationship/dependency reads across bulk version snapshots, backup restore, table import, collection membership updates, and Numerical Practice. No runtime behavior or schema changed.

## Batch 41.66 verification
- Bounded ID-query guardrail: 15/15.
- Tag-maintenance keyset batching: 13/13.
- Full-table read guardrails: 19/19.
- Bounded load contract: 11/11.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production reads, full-entity materialization, repeated writes, and unbounded result sets. Preserve complete transactionally consistent backup snapshots and all history semantics. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.65 (2026-12-10)

Continue from the cumulative Batch 41.65 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability and guardrails) remains underway. Batch 41.65 removes an unbounded full-entity query used by tag rename/delete. Both operations now use stable keyset pages of 300 matching questions (`id > :afterId`, ordered by ID, limited in SQL), bulk-upsert each changed page, and retain the existing outer Room transaction. The old unbounded `getQuestionsUsingTag` DAO API is removed. A Room instrumentation test covers 650 matching rows while pages are mutated, guarding against skipped rows.

## Batch 41.65 verification
- Tag-maintenance keyset batching: 13/13.
- Question Pack/tag write contract: 14/14.
- Bulk Library edit batching: 15/15.
- Unused unbounded DAO API removal: 20/20.
- Full-table read guardrails: 19/19.
- Bounded load contract: 11/11.
- Library tag-count batching: 8/8.
- Root observation budget: 6/6.
- Screen-scoped observers: 18/18.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. The new Room instrumentation test is queued for the V3.5 strategic checkpoint.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production reads, full-entity materialization, repeated writes, and unbounded result sets. Preserve complete transactionally consistent backup snapshots and all history semantics. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.64 (2026-12-10)

Continue from the cumulative Batch 41.64 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability and guardrails) remains underway. Batch 41.64 removes eight unused, unbounded full-entity DAO entry points after confirming they have no production call sites: whole-question observation/search, whole-link observation, whole-collection-question observation, and whole-table review-log, exam-attempt, content-block, and question-part observers. Existing screens already use database-level paging, aggregate projections, screen-scoped observers, or targeted per-question reads. The Library PagingSource and targeted detail APIs remain. This is API cleanup only; no runtime behavior, data, schema, migration, backup, scheduling, or visible feature changed.

## Batch 41.64 verification
- Unused unbounded DAO API removal guardrail: 20/20.
- Full-table read guardrails: 19/19.
- Screen-scoped observers: 18/18.
- Screen-scoped reference observers: 16/16.
- Editor version observer scoping: 8/8.
- Bounded load contract: 11/11.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of expensive production queries, full-entity materialization, repeated writes, and remaining unbounded result sets. Do not remove APIs without confirming no production use and preserving targeted replacements. Preserve complete transactionally consistent backup snapshots and all history semantics. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.63 (2026-12-10)

Continue from the cumulative Batch 41.63 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.63 adds CI guardrails for full-table materialization: current production `getAll*` reads are constrained to the single transactionally consistent backup export snapshot, and whole-table observers for questions, links, review logs, exam attempts, content blocks, and question parts are protected against acquiring UI subscriptions. This is a regression-protection batch; no runtime query, DAO behavior, schema, or visible feature changed.

The backup export is deliberately exempt from bounded/paged replacement: it must include complete records from all tables in one Room transaction to preserve a consistent point-in-time snapshot.

## Batch 41.63 verification
- Full-table read guardrails: 19/19.
- Scoped Question Pack collision lookup: 10/10.
- Table export projection: 13/13.
- Screen-scoped observers: 18/18.
- Bounded load contract: 11/11.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production reads, full-entity materialization, repeated writes, and guardrail coverage. Preserve full backup exports and transactionally consistent snapshots, all history semantics, and existing numerical practice behavior. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.62 (2026-12-10)

Continue from the cumulative Batch 41.62 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.62 removes an unbounded identity-only scan from Question Pack preview. The pack is capped at 2,000 questions, so the app now extracts distinct, bounded candidate IDs from the validated pack envelope and checks only those IDs through the existing identity-only Room query, in chunks of 900. The complete preview validation and import transaction/bulk-write path remain unchanged.

## Batch 41.62 verification
- Scoped Question Pack collision lookup: 10/10.
- Bulk Question Pack/tag write contract: 14/14.
- Table import projection compatibility: 10/10.
- Question Pack regression verifier: 27/27.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production reads, full-entity materialization, and repeated writes. Preserve full backup exports and transactionally consistent snapshots, all history semantics, and existing numerical practice behavior. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.61 (2026-12-10)

Continue from the cumulative Batch 41.61 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.61 narrows CSV and Anki TSV export to a dedicated Room projection containing only the 16 portable fields consumed by the interchange formats. The former export path loaded complete `QuestionEntity` rows, including FSRS and scheduling columns that are not exported. Both export formats now consume the projection. Existing `QuestionEntity` export APIs remain compatibility adapters, and a JVM regression test asserts byte-for-byte output parity between entity-based and projection-based exports. The Image Occlusion omission count is computed from the same projected result, preserving exact count and avoiding a second-query race. The projection query intentionally adds no ordering clause, matching the former `SELECT * FROM questions` traversal semantics.

## Batch 41.61 verification
- Table export projection contract: 13/13.
- Table import/export compatibility contract: 10/10.
- Question Pack regression verifier: 27/27.
- Bounded load contract: 11/11.
- Screen-scoped observers: 18/18.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. The byte-parity JVM test is added for the next Android test checkpoint.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production reads, full-entity materialization, and repeated writes. Preserve full backup exports and transactionally consistent snapshots, all history semantics, and existing numerical practice behavior. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.60 (2026-12-10)

Continue from the cumulative Batch 41.60 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.60 scopes the question-version history observer to the active question editor and selected question ID. When the editor is closed or no question is selected, the app uses an empty flow instead of maintaining a Room observer for an empty ID. The editor still receives the same ordered version history when open. DAO query semantics, version snapshots, restore behavior, schema, backups, and scheduling are unchanged.

## Batch 41.60 verification
- Editor version observer scoping: 8/8.
- Reference observer scoping: 16/16.
- Screen-scoped dashboard/history observers: 18/18.
- Progress exam payload on-demand: 10/10.
- Numerical Practice projection: 12/12.
- Bounded load contract: 11/11.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production observers, full-entity materialization, and repeated writes. Preserve full backup exports and transactionally consistent snapshots, all history semantics, and existing numerical practice behavior. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.59 (2026-12-10)

Continue from the cumulative Batch 41.59 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.59 scopes root-level reference-data observers to their consuming destinations: collection rows only run on Library, Collections, Study, or while the question editor is open; saved-filter presets, tags, and derived question tag names only run on Library; study-session presets, topics, and daily quota statistics only run on Study. The editor-open condition preserves collection choices when the editor is launched from Home or another destination. Existing destination inputs, callbacks, tag discovery synchronization, and visible behavior remain intact. No DAO semantics, schema, history, backup, or scheduling behavior changed.

## Batch 41.59 verification
- Reference observer scoping: 16/16.
- Existing root observation budget: 6/6.
- Screen-scoped dashboard/history observers: 18/18.
- Numerical Practice projection: 12/12.
- Library tag-count batching: 8/8.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production observers, full-entity materialization, and repeated writes. Preserve full backup exports and transactionally consistent snapshots, all history semantics, and existing numerical practice behavior. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.58 (2026-12-10)

Continue from the cumulative Batch 41.58 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.58 narrows Numerical Practice catalogue loading: it now fetches a lightweight question projection containing only ID, subject, chapter, topic, and prompt, plus only `numerical_template` content blocks. It retains the existing 1,000-item cap, stable ordering, 900-ID chunks, Draft/Verified lanes, template decoding, legacy uppercase block-kind compatibility, and editor navigation. Full question entities and unrelated content blocks are no longer materialized for this catalogue.

## Batch 41.58 verification
- Numerical Practice projection contract: 12/12.
- Numerical template lifecycle: 15/15.
- Numerical Practice recovery/accessibility: 9/9.
- Numerical editor accessibility: 8/8.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Legacy numerical practice verifier: 15/15.
- Numerical integration verifier: 10/10.
- Question format routing verifier: 15/15.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum must remain `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production paths and on-demand detail payloads. Preserve full exports and transactionally consistent backup snapshots, all history semantics, and existing numerical practice behavior. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.57 (2026-12-10)

Continue from the cumulative Batch 41.57 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.57 scopes high-cost root-level Room observers to the destination that actually displays their data. Home dashboard aggregates are active only on Home; all Progress aggregates and recent history are active only on Progress; the full Study Log history is active only on Study Logs. The unread Study Log count remains independently observed for the navigation badge. Inactive destinations receive lightweight default/empty flows. No DAO semantics, schema, retention behavior, or history contents changed.

## Batch 41.57 verification
- Screen-scoped observer contract: 18/18.
- Root observation budget: 6/6.
- Progress exam payload on-demand: 10/10.
- V3 Batch 6 source readiness: 13/13.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of production observers and on-demand detail payloads. Avoid changing all-history Study Log semantics or complete backup snapshots. Preserve V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.56 (2026-12-10)

Continue from the cumulative Batch 41.56 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.56 removes large saved exam `itemsJson` payloads from the continuously observed Progress history list. Progress now observes ten lightweight summary rows and fetches the exact saved snapshot only when a user expands an attempt. The existing historical detail renderer, deterministic newest-first ordering, and complete backup export payloads are preserved. A failed/missing detail lookup is surfaced as unavailable rather than silently showing an empty attempt.

## Batch 41.56 verification
- Progress exam payload projection verifier: 10/10.
- V3 Batch 6 readiness verifier: 13/13.
- Exam results accessibility verifier: 10/10.
- Exam history status verifier: 15/15.
- Scoped backup relationship verifier from Batch 41.55: 12/12.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of high-volume production observers and data materialization. Prioritize large payloads that are displayed only on demand, without changing user-visible history semantics. Preserve full exports and transactionally consistent backup snapshots. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.55 (2026-12-10)

Continue from the cumulative Batch 41.55 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.55 scopes backup restore relationship validation to IDs referenced by incoming session presets, saved filters, and collection links. It replaces full question/collection identity-table scans with identity-only lookups in 900-ID chunks. Validation still runs after the relevant upserts inside the existing restore transaction. Missing optional preset references are reconciled as before; dangling collection-link references still abort restore. Full backup export remains a complete transactionally consistent snapshot.

## Batch 41.55 verification
- Scoped backup relationship IDs: 12/12.
- Backup collection-link integrity: 15/15.
- Saved-preset restore projection: 10/10.
- Identity-only validation: 10/10.
- Scoped collection validation: 10/10.
- Backup restore batching: 15/15.
- Backup restore projection/version batching: 16/16.
- Scoped question-version projection: 14/14.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production paths. Preserve full export snapshots and all backup/history semantics. Prefer scoped projections and grouped operations only where the caller needs a subset. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.54 (2026-12-10)

Continue from the cumulative Batch 41.54 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.54 scopes backup restore collision checks for review logs and exam attempts to only the incoming stable IDs, using identity-only projections fetched in 900-ID chunks. Existing review-log ownership checks, exam start-time identity checks, validation-before-write ordering, and the enclosing restore transaction are preserved. Full backup export still retains complete history records.

## Batch 41.54 verification
- Scoped backup history identity: 13/13.
- Backup restore projection/version batching: 16/16.
- Review-log integrity: 16/16.
- Exam-attempt integrity: 15/15.
- Advanced backup integrity: 12/12.
- Backup round-trip acceptance: 13/13.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production paths. Preserve complete backup snapshots and all history semantics. Prefer scoped projections and grouped operations where callers need only a subset of records. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.53 (2026-12-10)

Continue from the cumulative Batch 41.53 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.53 narrows collection validation in question version restore and editor save to the collection IDs actually requested, fetched in 900-ID chunks. Bulk add/remove collection now uses a scalar existence query for its single target. Full collection-ID reads remain in backup reconciliation where the complete merged collection set is required. Existing transaction and missing-reference behavior is preserved.

## Batch 41.53 verification
- Scoped collection validation: 10/10.
- Identity-only validation reads: 10/10.
- Library bulk-edit batching: 15/15.
- Backup collection identity: 10/10.
- Backup collection-link integrity: 15/15.
- Saved-session collection restore: 13/13.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production paths. Prefer concrete, scoped improvements; preserve full export snapshots, backup integrity, and all historical semantics. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

---

# Current continuation directive — StudyForge V3.2 Batch 41.52 (2026-12-10)

Continue from the cumulative Batch 41.52 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.52 replaces full-table question-version history loading during backup restore with chunked scoped projections for incoming question IDs and stable version IDs. The stable-ID query is retained separately so collisions against a row owned by a different question are still detected. The projection keeps `snapshotJson` because historical-content integrity and exact-repeat detection depend on it, but excludes unused entity columns. Full backup export remains a complete transactionally consistent snapshot.

Continue auditing remaining high-volume production paths for concrete N+1 reads, unbounded full-entity loads, and repeated per-row writes. Do not reopen completed backup integrity work without a concrete regression. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.52 verification
- Scoped question-version projection contract: 14/14.
- Backup restore projection and version batching: 16/16.
- Question-version identity: 22/22.
- Collision remapping: 12/12.
- Question-version transaction contract: 12/12.
- Question-version integrity: 26/26.
- Question-version idempotent restore: 11/11.
- Question-version restore ordering: 13/13.
- Repeated backup restore idempotency: 15/15.
- Backup round-trip acceptance: 13/13.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume production reads and writes. Preserve complete transactionally consistent backup export and all historical semantics. Prefer query projections, scoped reads, and grouped writes where callers do not need full entities.

---

# Current continuation directive — StudyForge V3.2 Batch 41.51 (2026-12-10)

Continue from the cumulative Batch 41.51 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.51 narrows backup saved-filter reconciliation from loading every saved preset to fetching only IDs present in the incoming backup, in 900-ID chunks. It also removes a redundant in-memory union of imported collection IDs because collections have already been upserted before validation. Existing legacy-field carry-forward, collection reconciliation, bulk upsert, and transaction semantics are preserved.

Continue auditing remaining high-volume production paths for concrete N+1 reads, unbounded full-entity loads, and repeated per-row writes. Do not reopen completed backup integrity work without a concrete regression. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.51 verification
- Backup preset merge projection: 10/10.
- Identity-only validation reads: 10/10.
- Backup restore projection/version batching: 14/14.
- Backup restore batching: 15/15.
- Advanced backup integrity: 12/12.
- Backup round-trip acceptance: 13/13.
- Python tools compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume query and write paths. Preserve transactionally consistent full-backup snapshots and all existing history semantics.

## Batch 41.50 verification
- Backup restore projection/batching: 14/14.
- Question-version identity: 22/22.
- Collision remapping: 12/12.
- Review-log integrity: 16/16.
- Exam-attempt integrity: 15/15.
- Question-version restore ordering: 13/13.
- Transaction rollback: 12/12.
- Question-version integrity: 26/26.
- Idempotent restore: 11/11.
- Repeated restore: 15/15.
- Interrupted restore: 15/15.
- Advanced backup integrity: 12/12.
- Backup round-trip acceptance: 13/13.
- Table import projection: 10/10.
- Full backup snapshot transaction: passed.
- 10,000 randomized legacy-vs-batched version-restore scenarios matched.
- Python compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh audit of remaining high-volume read and write paths. Preserve transactionally consistent full-backup snapshots and all existing history semantics.

---

# Current continuation directive — StudyForge V3.2 Batch 41.49 (2026-12-10)

Continue from the cumulative Batch 41.49 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.49 replaces full `QuestionEntity` table materialization in CSV and Anki TSV import preview with a lightweight Room projection containing only ID, prompt, and answer. This preserves stable-ID update classification and normalized duplicate-content detection while avoiding loading scheduling state, rich-content metadata, and unrelated question fields. CSV/TSV export still uses full entities because those fields are serialized; full backup snapshot semantics remain unchanged.

Continue auditing remaining high-volume production paths for concrete N+1 reads, unbounded full-entity loads, and repeated per-row writes. Do not reopen completed backup integrity work without a concrete regression. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.49 verification
- Table import projection: 10/10.
- Identity-only validation reads: 10/10.
- Question Pack contract: 27/27.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Python compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh source audit for concrete remaining full-entity reads and N+1 workflows. Preserve all import duplicate/update semantics, full export fields, and transactionally consistent backup snapshots.

---

# Current continuation directive — StudyForge V3.2 Batch 41.48 (2026-12-10)

Continue from the cumulative Batch 41.48 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.48 removes an unused, unbounded `observeLinks()` flow from the root app composition. The root was continuously materializing every question-to-collection cross-reference even though the collected list had no consumers. Targeted per-question and batched selected-question membership queries remain available. Transactionally consistent backup export still loads and serializes all links inside its existing snapshot transaction; no backup behavior changed.

Continue auditing remaining high-volume production paths for concrete N+1 reads, unbounded full-entity loads, and repeated per-row writes. Do not reopen completed backup integrity work without a concrete regression. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.48 verification
- Root observation budget: 6/6.
- Identity-only validation reads: 10/10.
- Library bulk edit batching: 15/15.
- Question Pack/tag write batching: 14/14.
- Backup restore batching: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Study UI performance static verifier passed.
- Python compileall passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with a fresh source audit of remaining unbounded read paths and bulk-operation opportunities. Do not arbitrarily cap or page historical data unless the UI contract explicitly supports it; preserve complete exports and existing history semantics.

---

# Current continuation directive — StudyForge V3.2 Batch 41.47 (2026-12-10)

Continue from the cumulative Batch 41.47 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.47 replaces full-entity reads with identity-only projections where callers only need IDs: Question Pack preview uses the existing question-ID query; collection validation in version restore, editor save, bulk collection edits, and backup reconciliation uses a new collection-ID projection. Full reads needed for CSV/TSV export and transactionally consistent full backup export remain intact.

Continue auditing remaining high-volume production paths for concrete N+1 reads, unbounded full-entity loads, and repeated per-row writes. Do not reopen completed backup integrity work without a concrete regression. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.47 verification
- Identity-only validation reads: 10/10.
- Library bulk edit batching: 15/15.
- Question Pack/tag write batching: 14/14.
- Backup restore batching: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 by auditing remaining high-volume workflows for actual full-row reads where projections suffice, repeated DAO operations, and avoidable in-memory materialization. Preserve transactionally consistent backup/export semantics and existing validation behavior.

---

# Current continuation directive — StudyForge V3.2 Batch 41.46 (2026-12-10)

Continue from the cumulative Batch 41.46 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.46 removes repeated per-question DAO work from Library bulk status/difficulty, tag, and collection edits. A shared bulk snapshot builder batches content blocks, multipart parts, collection links, and version counters; bulk history inserts, question upserts, membership deletes, and link inserts replace per-row operations.

Continue auditing remaining high-volume production paths for concrete N+1 reads, unbounded full-entity loads, and repeated per-row writes. Do not reopen completed backup integrity work without a concrete regression. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.46 verification
- Library bulk-edit batching: 15/15.
- Existing bulk collection contract: passed against the new batched path.
- Existing bulk tagging contract: passed.
- Question Pack/tag write batching: 14/14.
- Library tag-count batching: 8/8.
- Backup restore batching: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Library bulk-action UI contract: 9/9.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 by auditing remaining production read/write paths for N+1 patterns and unbounded loads. Preserve transactional full-backup snapshot semantics. Prefer grouped high-impact changes with focused source verifiers.

---

# Current continuation directive — StudyForge V3.2 Batch 41.45 (2026-12-10)

Continue from the cumulative Batch 41.45 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) remains underway. Batch 41.45 reduces repeated DAO work in three more production paths: Question Pack import now checks existing IDs in 900-ID chunks and bulk-writes questions/content/parts in the existing transaction; Library tag rename/delete accumulate changed rows and bulk-upsert them; saved preset save uses a single case-insensitive name lookup instead of loading the full preset table.

Continue auditing for concrete N+1 reads, unbounded full-entity loads, and repeated per-row writes. Do not re-open completed backup integrity work without a concrete regression. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.45 verification
- Bulk Question Pack and tag writes: 14/14.
- Library tag-count batching: 8/8.
- Backup restore batching: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Study UI performance static verifier passed.
- Python compileall passed.
- Protected `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 with another source audit of remaining high-volume production paths, prioritizing bounded query projections and bulk operations. Keep export's transactionally consistent full-backup snapshot semantics intact; do not trade backup consistency for pagination.

---

# Current continuation directive — StudyForge V3.2 Batch 41.44 (2026-12-09)

Continue from the cumulative Batch 41.44 ZIP and top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 2 (scalability) is underway. Batch 41.43 removed the Library tag-count N+1 query. Batch 41.44 extends the scalability work to backup merge and CSV/TSV update paths: matching existing question rows are fetched by incoming IDs in chunks; history snapshot dependencies are loaded in batches; relationship validation uses ID-only projections; bulk deletes replace per-question deletes; version counters are aggregated and history snapshots inserted in batches.

Continue auditing production screens and data workflows for concrete N+1 reads, unbounded full-entity loads, and repeated per-row writes. Do not re-open completed backup integrity work unless a concrete regression appears. Prefer high-impact grouped changes. Keep V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.44 verification
- Restore batching source contract: 15/15.
- Library tag count batching: 8/8.
- Backup schema compatibility: 30/30.
- Backup cross-record consistency: 14/14.
- Preset/collection reconciliation: 13/13.
- Legacy backup fixture matrix: 33/33.
- Legacy backup round-trip: 66/66.
- Question identity integration: 8/8.
- Advanced backup integrity: 12/12.
- Interrupted restore: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Study UI performance source verifier passed (static checks do not replace runtime/device tests).
- Python compileall passed.
- Protected `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, backup schema `15` unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

## Next work
Continue Mega Batch 2 by auditing remaining unbounded full-entity reads and repeated DAO calls in screens and import/export workflows. Avoid changing backup semantics or introducing schema migrations unless a concrete defect requires it.


Continue from the cumulative Batch 41.41 ZIP and the top-level project folder `StudyForge/`.

## Current milestone
Mega Batch 1 (backup and data integrity) has completed its current planned edge-case sweep; do not invent additional restore changes without a concrete defect. Batch 41.43 begins Mega Batch 2 with a concrete Library scalability fix: tag usage counts were fetched once per tag (N+1 database reads). A grouped SQLite recursive-CTE aggregate now returns all tag usage counts in one query and the UI maps those counts to tag IDs.

Do not repeat completed Batch 41.35–41.42 work. Continue Mega Batch 2 by auditing production screens for concrete N+1 database reads and unbounded full-entity loads; prioritize high-impact paths and keep updates grouped. Preserve the V3.5/V3.9 checkpoints and defer phone testing until V3.10.

## Batch 41.43 verification
- Batched Library tag-count verifier: 8/8.
- Study/Library performance source verifier: passed.
- Synthetic SQLite scalability benchmark: all checks passed at 10,000 and 50,000 questions.
- Python compileall: passed.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device checks were not run.

## Batch 41.42 verification
- Question identity integration: 8/8.
- Required payload/media safety: 16/16.
- Interrupted restore: 15/15.
- Optional row recovery: 66/66.
- Advanced-content integrity: 12/12.
- Cross-record consistency: 14/14.
- Backup schema compatibility: 30/30.
- Backup round-trip acceptance: 13/13.
- Legacy round-trip: 66/66.
- Legacy fixture matrix: 33/33.
- Preset/collection reconciliation: 13/13.
- Python compileall: passed.
- Protected `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device checks were not run.

## Protected requirements
Preserve app `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum above. No intermediate phone testing; user phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `PROJECT_FILE_GUIDE.md`

## V3.0 Batch 7 — lazy content and performance diagnostics

- `V3_BATCH_7_SCALABILITY.md` — implementation, host benchmark results, query-plan findings and remaining performance work.
- `tools/benchmark_v3_scalability.py` — deterministic host SQLite benchmark for 10k/50k synthetic libraries; not a substitute for Android profiling.
- `tools/verify_v3_batch7_readiness.py` — static source contract gate for lazy rich-content hydration and benchmark CI wiring.
- `StudyDatabaseRuntimeTest.richContentHydrationIsScopedToActiveQuestionAndExamSnapshot` — Room instrumentation test source; execution pending.

## 2026-11-26 V3.0 Batch 5 — Home and Progress core aggregates

- `app/src/main/java/com/studyforge/app/data/StudyDatabase.kt` — `HomeDashboardStats` and `ProgressCoreStats` compact Room aggregate projections.
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt` — collects Home/Progress aggregate flows and supplies the values to destinations.
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt` — Progress headline cards consume Room aggregate counts.
- `app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt` — aggregate projection instrumentation test source.
- `tools/verify_v3_batch5_readiness.py` — 10-check static readiness gate, wired into `.github/workflows/android-apk.yml` and `verify_v2_source_integrity.py`.
- `V3_BATCH_5_HOME_PROGRESS_AGGREGATES.md`, `VERSION_3_DELIVERY_PLAN.md`, `IMPLEMENTATION_STATUS.md`, `BUILD_STATUS.md`, `DEVELOPMENT_LOG.md`, and `HANDOFF_FOR_NEW_CHAT.md` — scope and verification boundary.

## 2026-11-25 FSRS-6 compatibility correction

- `app/src/main/java/com/studyforge/app/data/ReviewScheduler.kt` — aligned with pinned py-fsrs v6.0.0 commit `352c7a2` including defaults, same-day updates, Hard learning/relearning delays and elapsed-day semantics.
- `app/src/test/java/com/studyforge/app/data/ReviewSchedulerTest.kt` and `Fsrs6ReferenceInvariantTest.kt` — updated/expanded scheduler regressions; 32 tests compiled/executed with a lightweight local JUnit-compatible runner (not Gradle/JUnit).
- `tools/fsrs6_diagnostics/compare_py_fsrs_6_0_0.py` — executable exact-source Kotlin comparison against the pinned fixture plus focused policy probes.
- `BUILD_STATUS.md` and `HANDOFF_FOR_NEW_CHAT.md` — current verification boundary and remaining Android/CI/device acceptance gates.

## 2026-11-25 continued source-vs-plan audit

- `SOURCE_PLAN_AUDIT_2.1.24.md` — records the current metadata audit, corrected plan baseline and reproduced FSRS v6.0.0 sequence mismatch.
- `PROJECT_PLAN.md` — maintained technical baseline now matches Room schema 15, JSON schema 15 and registered migrations through 14→15.
- `tools/verify_v2_source_integrity.py` — additionally prevents the maintained plan metadata from drifting from source.

## 2026-11-25 V2 preparation additions

- `tools/verify_v2_source_integrity.py` — static cross-check of current release metadata, Room migration registration, JSON backup schema compatibility, CI steps and signing configuration. It does not execute Android/Room/backup runtime behavior.
- `.github/workflows/android-apk.yml` — now calls `verify_release_2_1_24.py` (instead of the stale 2.1.23 verifier) and the source-integrity gate.
- `Fsrs6ReferenceInvariantTest.kt` — includes a same-day Hard stability-floor regression case.

## Continued 2.1.24 verification

- `SOURCE_PLAN_AUDIT_2.1.24.md` — source-vs-plan audit and outstanding V1/V2 acceptance gates.
- `app/src/test/java/com/studyforge/app/data/Fsrs6ReferenceInvariantTest.kt` — includes initial-state equation assertions for all four ratings in addition to existing long-term and invariant coverage.
- `BUILD_STATUS.md` — records the exact local checks and explicitly unverified Android/CI/signing/device gates.


## 2.1.24 additions

- `app/src/main/java/com/studyforge/app/data/ReviewScheduler.kt`: corrects FSRS-6 long-term update ordering and the 0.001 stability floor.
- `app/src/test/java/com/studyforge/app/data/Fsrs6ReferenceInvariantTest.kt`: adds four-rating long-term equation fixtures and a stability-floor regression.
- `tools/verify_release_2_1_24.py`: checks release metadata, workflow artifact labels and FSRS regression coverage.
- Room and JSON backup remain schema 15; no migration is introduced.

## 2.1.22 additions

- `app/src/main/java/com/studyforge/app/data/ReviewScheduler.kt`: first-review Good advances to the next configured learning step; first-review Hard enters Learning at step 0.
- `app/src/test/java/com/studyforge/app/data/ReviewSchedulerTest.kt`: regression coverage for the new-card Good/Hard transitions.
- `tools/verify_release_2_1_22.py`: static source/version/schema/workflow consistency check.
- Room and JSON backup remain schema 15; no migration is introduced.

## 2.1.21 additions

- `app/src/main/java/com/studyforge/app/data/QuestionVersionRules.kt`: stable-ID-aware recursive snapshot comparison; embedded media is summarized rather than printed.
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt`: version-history UI shows before/current snippets for changed fields.
- `app/src/test/java/com/studyforge/app/data/QuestionVersionRulesTest.kt`: focused diff tests.
- `tools/verify_release_2_1_21.py`: static release consistency check.
- Room and JSON backup remain schema 15; no migration is introduced.

## 2.1.20 additions

- `QuestionLibraryFilter.kt` — independent source title/reference and created/modified date-range matching.
- `StudyDatabase.kt` — Room schema 15; migrations 13→14 and 14→15 extend saved filter criteria without destructive changes.
- `QuestionTypeAnalytics.kt` — accuracy aggregation from scored review logs by question type.
- `StudyForgeApp.kt` — source/date filter UI, saved-preset application and schema-15 JSON backup fields; question version history displays a core-field change summary.
- `StudyScreens.kt` — progress UI includes accuracy by question type.
- `QuestionLibraryFilterTest.kt`, `SavedFilterPresetTest.kt`, `QuestionTypeAnalyticsTest.kt` — focused regression test source.
- `tools/verify_migration_13_14.py`, `verify_migration_14_15.py`, `verify_backup_schema_15.py`, `verify_release_2_1_20.py` — local migration/backup/release checks.

## 2.1.19 additions

- `QuestionEntity.sourceTitle` and `sourceDetail` store question provenance; migration 12→13 adds both columns non-destructively.
- `QuestionInterchange.previewCsv` and `previewAnkiTsv` classify new/update/duplicate/invalid rows before import.
- `StudyForgeApp.kt` presents the import preview and confirmation, edits provenance, and includes provenance in JSON schema 13 backup and CSV interchange.
- `QuestionVersionRules.kt` includes provenance in content snapshots and restores.
- `tools/verify_migration_12_13.py`, `verify_backup_schema_13.py`, and `verify_release_2_1_19.py` validate the new migration, backup compatibility and source consistency.

## 2.1.9 additions and historical 2.1.8 user-facing workflow additions

- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt` — editor UI for TEXT/HEADING/LIST/LATEX content blocks and multipart question-part authoring; persists block/part changes in a database transaction.
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt` — renders saved content blocks in the study card and provides saved study-session preset save/apply/edit/delete UI with rename collision checks and delete confirmation.
- `app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt` — pure block/part normalization and part validation helpers.
- `app/src/main/java/com/studyforge/app/data/StudySessionRules.kt` — deterministic filtering for saved session criteria.
- `app/src/main/java/com/studyforge/app/data/StudySessionPresetRules.kt` — stable-ID save targeting and case-insensitive rename-conflict checks for saved sessions.
- `app/src/test/java/com/studyforge/app/data/QuestionAuthoringRulesTest.kt` and `StudySessionRulesTest.kt` — regression test source (Android JUnit execution pending).

# Project file guide

## 2.1.7 data-model additions

- `QuestionContentBlockEntity` — ordered rich-content block storage, including optional embedded media fields.
- `QuestionPartEntity` — ordered multipart question storage with point values.
- `StudySessionPresetEntity` — saved study selection criteria.
- These data structures are not yet connected to complete editor, exam grading or session-launcher UI.

- `tools/verify_migration_7_8.py` — extracts and smoke-tests the exact 7→8 SQLite migration SQL.

## Android source

- `app/src/main/java/com/studyforge/app/MainActivity.kt` — Android activity entry point.
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt` — Compose app shell, navigation, library/editor/collections, backup and restore, home UI.
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt` — study modes, configurable exam UI, and progress UI.
- `app/src/main/java/com/studyforge/app/ui/SettingsScreen.kt` — persistent FSRS review and exam settings UI.
- `app/src/main/java/com/studyforge/app/ui/StudyContent.kt` — native LaTeX view and Markdown-like rich-content renderer.
- `app/src/main/java/com/studyforge/app/data/StudyDatabase.kt` — Room entities, DAO, database, and migrations 1-to-2 through 14-to-15.
- `app/src/main/java/com/studyforge/app/data/ReviewScheduler.kt` — FSRS-6 scheduler implementation and review recording.
- `app/src/test/java/com/studyforge/app/data/ReviewSchedulerTest.kt` — scheduler unit tests.

## Build and app configuration

- `app/build.gradle.kts` — Android app config and dependencies.
- `build.gradle.kts` — plugin versions.
- `settings.gradle.kts` — plugin/dependency repositories and included module.
- `gradle.properties` — Gradle properties.
- `.github/workflows/android-apk.yml` — GitHub Actions unit-test and APK build workflow.
- `app/src/main/AndroidManifest.xml` — app manifest.

## Planning and continuity records

- `PROJECT_PLAN.md` — current high-level product/release plan.
- `StudyForge_Plan.txt` — preserved original detailed blueprint.
- `IMPLEMENTATION_STATUS.md` — source-vs-plan feature audit.
- `ROADMAP.md` — upcoming work and milestone status.
- `CHANGELOG.md` — release history.
- `DEVELOPMENT_LOG.md` — dated technical history.
- `BUILD_STATUS.md` — build/test verification status.
- `HANDOFF_FOR_NEW_CHAT.md` — prompt for a fresh conversation.
- `PROJECT_FILE_GUIDE.md` — this source inventory.
- `backup-example.json` — current schema-15 backup structure, including tags, saved library-filter presets, structured content blocks, multipart question parts, session presets and exam attempts.

- `SIGNING_SETUP.md` — secure release-signing setup instructions.


## Signing baseline retained from 2.1.1

`SIGNING_SETUP.md` documents the three required GitHub Actions secrets. The non-secret alias `studyforge-release` is fixed in `.github/workflows/android-apk.yml` and validated before Gradle release packaging.


- `THIRD_PARTY_NOTICES.md` — RaTeX MIT attribution and FSRS algorithm reference.


## 2.1.3 additions

- `app/src/main/java/com/studyforge/app/data/QuestionLibraryFilter.kt` — reusable pure predicate for search and library filter behavior.
- `app/src/test/java/com/studyforge/app/data/QuestionLibraryFilterTest.kt` — focused filter regression tests.
- `StudyDatabase.kt` — additive 3→4 migration adds editorial difficulty and exam labels.


## 2.1.4 additions

- `ReviewScheduler.kt` — ordered multi-step Learning/Relearning sequence and step-position updates.
- `ReviewSchedulerTest.kt` — source tests for sequence advancement, repetition, restart, graduation, and lapse behavior.
- `StudyDatabase.kt` — Room v5, additive migration 4→5 for `learningStepIndex`.
- `backup-example.json` — schema 5 example including `learningStepIndex`.


## 2.1.7 additions

- Structured content block, multipart part, and saved study-session preset entities are defined in `StudyDatabase.kt`.
- Room migration 7→8 and JSON schema 8 backup code are included.
- Complete user-facing editor, grading and session workflows remain unfinished.

## 2.1.6 additions (historical)

- `TagText.kt` — pure Kotlin tag parsing, deduplication, rename and removal helpers.
- `TagTextTest.kt` — tests for exact tag operations and normalization.
- `StudyDatabase.kt` — normalized tag catalogue and migration 6→7.
- `StudyForgeApp.kt` — tag manager UI and schema-7 backup import/export.
- `backup-example.json` — schema 7 example including the tag catalogue.

## 2.1.5 additions

- `StudyDatabase.kt` — `SavedFilterPresetEntity`, saved-preset DAO operations, and additive Room migration 5→6.
- `StudyForgeApp.kt` — save/apply/manage library filter presets and schema-6 JSON import/export.
- `SavedFilterPresetTest.kt` — tests that the complete filter criteria survive conversion to/from a persisted preset.
- `backup-example.json` — schema 7 example containing saved presets and a tag catalogue.


## 2.1.9 additions

- `app/src/main/java/com/studyforge/app/data/ContentBlockParsing.kt` — bounded pure parsers for pipe-separated table rows and numeric x,y graph points.
- `app/src/test/java/com/studyforge/app/data/ContentBlockParsingTest.kt` — five JUnit test cases for table/graph parsing limits and invalid data.
- `app/src/main/java/com/studyforge/app/ui/StudyContent.kt` — offline embedded-image renderer, table preview and graph Canvas preview.
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt` — Android document picker and structured block authoring controls.
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt` — study-card rendering for IMAGE, TABLE and GRAPH blocks.


## 2.1.10 additions

- `app/src/main/java/com/studyforge/app/data/MultipartExamRules.kt` — deterministic weighted per-part scoring and normalized exact-answer matching.
- `app/src/test/java/com/studyforge/app/data/MultipartExamRulesTest.kt` — five regression test cases for weighted points, normalized text matching, unanswered parts, wrong answers and invalid point values.
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt` — exam mode now presents multipart questions, captures each part answer, supports question navigation, and shows weighted per-part and total results.
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt` — passes persisted question parts into StudyScreen.


## 2.1.12 build fixes

- Removed duplicate Compose `FontWeight` import.
- Declared editor error state before image-picker callback use.
- No data schema changes.

## 2.1.11 additions

- `app/src/main/java/com/studyforge/app/data/DerivationRules.kt`: DERIVATION block parser and validation.
- `app/src/test/java/com/studyforge/app/data/DerivationRulesTest.kt`: derivation parsing/validation tests.
- `app/src/test/java/com/studyforge/app/data/Fsrs6ReferenceInvariantTest.kt`: published FSRS-6 equation invariants (not full upstream vectors).
- `tools/verify_migration_8_9.py`: additive SQLite migration smoke test.
- `tools/verify_backup_schema_10.py`: historical schema-12 backup static validation (supersedes the historical schema-9 check).


## 2.1.14 update

`app/src/main/java/com/studyforge/app/data/MultipartExamRules.kt` now supports bounded manual per-part awards; `ui/StudyScreens.kt` exposes examiner scoring on exam results and records review outcomes only after final grading. `MultipartExamRulesTest.kt` includes manual-award test cases. No schema/backup change.


## 2.1.15 additions

- `app/src/main/java/com/studyforge/app/data/StudyDatabase.kt` — `ExamAttemptEntity`, attempt DAO methods, and additive Room migration 9→10. The attempt table intentionally has no FK to questions so history survives question deletion.
- `app/src/main/java/com/studyforge/app/data/ExamAttemptRules.kt` — bounded weighted-score percentage and average/best score helpers.
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt` — saves timed exam snapshots and displays exam history/aggregate scores in Progress.
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt` — observes attempt history and exports/imports it in JSON backup schema 12.
- `app/src/test/java/com/studyforge/app/data/ExamAttemptRulesTest.kt` — percentage and aggregate-score test source.
- `tools/verify_migration_9_10.py` — SQLite regression check for the additive attempt migration and history preservation.
- `tools/verify_backup_schema_10.py` — schema-12 backup fixture check.
- `backup-example.json` — schema 10 example including an empty `examAttempts` array.


## 2.1.16 additions

- `app/src/main/java/com/studyforge/app/data/TextFormattingRules.kt` — pure selection-aware Markdown formatting and selection-range calculation.
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt` — reusable formatting field connected to question and multipart authoring fields; app/backup descriptions updated.
- `app/src/main/java/com/studyforge/app/data/ExamAttemptRules.kt` — median, recent trend and score-band analytics.
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt` — median, score distribution and recent exam trend display.
- `app/src/test/java/com/studyforge/app/data/TextFormattingRulesTest.kt`, `ExamAttemptRulesTest.kt`, and `Fsrs6ReferenceInvariantTest.kt` — expanded regression test source; Android JUnit execution pending.
- `app/build.gradle.kts` and `.github/workflows/android-apk.yml` — version 2.1.16 / versionCode 21 and matching artifact labels.
- `tools/verify_release_2_1_16.py` — source-level release consistency checks, run by GitHub Actions before the Android unit tests.
- Room schema 10, JSON backup schema 12 and all registered migrations are unchanged.


## 2.1.18 additions

- `QuestionInterchange.kt` — CSV and Anki TSV export/import for basic question fields.
- `ClozeRules.kt` — Anki-style cloze masking and answer extraction.
- `ManualScheduleRules.kt` — manual due-date and scheduler-reset transformations.
- `QuestionVersionRules.kt` — content-only version snapshot and restore; preserves scheduler/review fields.
- `StudyDatabase.kt` — Room schema 12, collection-aware saved sessions and question version-history table; additive migrations 10→11 and 11→12.
- `StudyForgeApp.kt` — CSV/Anki import/export, bulk status/difficulty editing, manual schedule menu, version history/restore and schema-12 backup integration.
- `StudyScreens.kt` — collection-aware saved sessions, True/False/Numerical/Cloze study paths and timed Numerical/True-False questions.
- `StudyContent.kt` — Markdown-like renderer for bold, italic, underline, highlight, inline code, headings and lists.
- `QuestionInterchangeTest.kt`, `ClozeRulesTest.kt`, `ManualScheduleRulesTest.kt` — new unit-test source; full Android JUnit not yet executed.
- `tools/verify_migration_10_11.py`, `tools/verify_migration_11_12.py`, `tools/verify_backup_schema_12.py`, `tools/verify_release_2_1_18.py` — focused local/CI source checks.
- `backup-example.json` — schema 12 with `questionVersions` and collection-aware study-session fields.


## 2.1.20 additions
- `app/src/main/java/com/studyforge/app/data/QuestionTypeAnalytics.kt`: scored-review accuracy aggregation by question type.
- `tools/verify_migration_13_14.py` and `tools/verify_migration_14_15.py`: additive SQLite migration checks.
- `tools/verify_backup_schema_15.py` and `tools/verify_release_2_1_20.py`: backup and release source consistency checks.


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

### Android runtime tests

`app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt` contains on-device/emulator Room tests for current-schema persistence and foreign-key cascade behavior. `.github/workflows/android-apk.yml` runs `:app:connectedDebugAndroidTest` on an API 35 emulator. These tests are distinct from the Python static SQLite migration checks and do not yet cover populated historical migrations or the complete Android backup/restore UI flow.



### Android runtime verification

`app/src/androidTest/.../StudyDatabaseRuntimeTest.kt` contains Android SQLite/Room runtime checks. `.github/workflows/android-apk.yml` runs `:app:lintDebug`, `:app:testDebugUnitTest`, and `:app:connectedDebugAndroidTest`. A source file or workflow step is not a passed test; successful CI logs are required.


## 2026-11-25 continuation files

- `app/src/main/java/com/studyforge/app/data/MediaImportRules.kt` validates imported image Base64 and enforces the 1.5 MB decoded image limit already used by the editor.
- `app/src/test/java/com/studyforge/app/data/MediaImportRulesTest.kt` contains five JUnit regression cases (source added; Android JUnit not yet run).
- `tools/verify_backup_media_import.py` checks that backup import uses the validator and that its boundary tests remain present; CI runs this static contract check.

- `app/src/main/java/com/studyforge/app/data/ReviewTrendRules.kt` builds the gap-filled 14-day review timeline and streak from persisted review logs. `ReviewTrendRulesTest.kt` covers dates, accuracy, streaks and timezone bucketing (JUnit source added; not run locally).
- `tools/verify_backup_snapshot.py`: static contract check that all 12 JSON-export data sources are captured in one Room transaction.
- `tools/verify_bulk_tagging.py`: static contract check for transactional bulk tag add/remove and pre-change question-version snapshots.
- `tools/verify_bulk_collection.py`: static contract check for transactional bulk collection membership add/remove and pre-change question-version snapshots.

- `app/src/main/java/com/studyforge/app/data/QuestionLibraryFilter.kt`: shared Library criteria matching and live saved-filter match counts.
- `app/src/test/java/com/studyforge/app/data/QuestionLibraryFilterTest.kt`: saved-filter live-count regression cases (JUnit source; not yet executed in Android).
- `tools/verify_live_smart_filters.py`: static source-contract check for current-data saved-filter counts; CI runs this check.



## 2026-11-25 Library selection consistency

- `app/src/main/java/com/studyforge/app/data/QuestionSelectionRules.kt` — resolves selected question IDs against the complete Library while preserving Library order and ignoring deleted IDs.
- `app/src/test/java/com/studyforge/app/data/QuestionSelectionRulesTest.kt` — regression test source for selection resolution.
- `tools/verify_bulk_selection.py` — static check that all four bulk action paths use the full selected set.


## 2026-11-25 rich-content persistence test addition

- `app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt` — current-schema Room reopen test for ordered TEXT/HINT/IMAGE/TABLE/GRAPH blocks and embedded image metadata.
- `tools/verify_v2_source_integrity.py` — now asserts that the rich-content runtime test and its key fixtures remain present.
- `BUILD_STATUS.md` — records that this is test source only until Android emulator CI executes it.

## 2026-11-26 V3.0 Batch 2 production Library Paging

- `app/src/main/java/com/studyforge/app/ui/PagedLibraryScreen.kt` — active Library destination; collects Paging 3 `LazyPagingItems<QuestionLibraryRow>`, renders bounded lightweight rows, manages database-backed filters/presets/tag CRUD, and retains ID-based selection across loaded pages.
- `app/src/main/java/com/studyforge/app/viewmodel/LibraryViewModel.kt` — owns Library criteria, cancels stale paging flows with `flatMapLatest`, and exposes Room-backed filter/tag counts.
- `app/src/main/java/com/studyforge/app/data/QuestionRepository.kt` — exposes paged Library data, matching count queries, tag usage counts, and bounded Study queue snapshot APIs.
- `app/src/main/java/com/studyforge/app/data/StudyDatabase.kt` — lightweight `QuestionLibraryRow`, Room PagingSource/count SQL and tag-specific lookup/count queries.
- `app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt` — Room runtime test source for paging order/filter/count/invalidation, tag substring matching, and stable Study queue snapshots; not yet executed in Android runtime.
- `tools/verify_v3_batch2_readiness.py` — static production-Library integration gate; CI now runs it after the paging foundation verifier.
- `tools/verify_study_ui_performance.py`, `tools/verify_live_smart_filters.py`, `tools/verify_bulk_tagging.py`, and `tools/verify_bulk_collection.py` — updated static contracts for the active paged Library implementation.
- `V3_BATCH_2_LIBRARY_MIGRATION_AUDIT.md`, `VERSION_3_DELIVERY_PLAN.md`, `BUILD_STATUS.md`, `IMPLEMENTATION_STATUS.md`, `DEVELOPMENT_LOG.md`, and `HANDOFF_FOR_NEW_CHAT.md` — record the source changes, verification boundary and remaining V3 work.

---

### Original file: `V3.1_BATCH_10_SCIENTIFIC_NOTATION.md`

# V3.1 Batch 10 — Scientific-notation expression literals

**Date:** 2026-11-28  
**Source baseline:** cumulative V3.1 Batch 9 / overall Batch 30  
**Status:** source implementation, static checks and standalone Kotlin smoke verification passed; Android/JUnit execution pending.

## Implemented

- Numerical-template formulas now parse scientific-notation literals using lowercase or uppercase exponent markers, optional exponent signs, and decimal mantissas (including `.5e2`).
- Malformed exponent forms such as `1e` and `1e+` are rejected with a clear validation failure instead of being partially interpreted as a variable or expression.
- Updated variable-reference detection so the `e`/`E` in a scientific-notation literal is not mistaken for a template variable.
- Added JUnit regression source for positive/negative exponents, lowercase/uppercase notation, decimal mantissas and malformed literals.
- Added `tools/verify_v31_scientific_notation.py` (11/11) and wired it into Android CI static verification.

## Verification evidence

- Standalone Kotlin smoke harness: 9/9 cases passed, including signed exponent values, decimal mantissas, exponent precedence and malformed-literal rejection.
- Static verifier: 11/11.
- The Batch 30 V3 verifier inventory was 44/44; this batch adds one further V3 verifier (45 total inventory entries), with the new gate run and passed. The earlier 44 were run in bounded groups.
- JUnit source was added but not executed. No Android Gradle/Compose/KSP build, lint, Room instrumentation, emulator, GitHub Actions run, APK or physical-device test was performed.

## Compatibility

No database or backup schema, app version, FSRS/scheduling, package/signing identity or original blueprint changes. Protected baseline remains app 2.1.24/code 28, Room 16, backup 15.

---

### Original file: `V3.1_BATCH_2_TEMPLATE_PERSISTENCE.md`

# V3.1 Batch 2 — Numerical template persistence and interchange

## Implemented

- Added `NumericalTemplateCodec`, a versioned JSON envelope (`formatVersion: 1`) with a 64 KiB payload ceiling, bounded prompt/explanation/formula/unit fields, bounded variable/constraint/equivalent-expression counts, and strict validation through the numerical engine on both encode and decode.
- Added dedicated `numerical_template` structured-content block storage. It does not overload `sourceTitle`, `sourceDetail`, `answer`, or other legacy question fields.
- Added repository save/load methods. Saving replaces the one dedicated block in-place or appends it after existing content blocks; duplicate template blocks are rejected rather than silently selected.
- Existing JSON backup export already snapshots all content blocks. Backup import now explicitly recognizes the dedicated kind and applies its tighter payload size bound. The outer backup remains schema 15; no Room migration is required.
- Existing question-version snapshots already include complete content blocks, so numerical template metadata participates in version history and restore without a new version-table schema.
- Existing CSV/Anki simple interchange is unchanged. Legacy Numerical exact-text grading remains untouched.
- Updated workflow artifact labels and their static integrity checks from V3.0 to V3.1 development artifacts; Android app versionName/versionCode remain unchanged until a real APK release is produced.

## Tests and verification

- Added codec tests for JSON round-trip, dedicated block attachment, unknown/oversized payload rejection, invalid formula rejection and missing-block failure.
- `verify_v31_template_persistence.py`: 9/9 source checks.
- `verify_v31_numerical_engine.py`: 11/11 source checks.
- All workflow Python checks are run separately and recorded in `BUILD_STATUS.md`.

## Boundaries / not yet implemented

- No editor authoring or preview UI in this batch.
- No Study or Exam integration: the new repository APIs and codec are ready for use, but the legacy Numerical grading path intentionally remains unchanged until end-to-end integration tests are added.
- The codec and JUnit tests have not yet been executed by Android Gradle in this environment. Backup behavior is supported by existing generic content-block serialization plus static checks, not a real Android restore test.
- No Room schema migration, JSON backup schema bump, app version bump, FSRS or signing changes.

---

### Original file: `V3.1_BATCH_3_TEMPLATE_AUTHORING.md`

# V3.1 Batch 3 — Numerical template authoring

## Implemented

- Added a numerical-template authoring panel to the existing question editor when the selected question type is Numerical.
- Supports question and explanation placeholders, variable rows (`name,min,max,decimals,unit`), one constraint expression per line, answer formula, answer unit and absolute tolerance.
- Added deterministic seeded preview showing the generated prompt, computed answer and substituted explanation.
- Added Draft and Verified authoring states. The state is stored in the versioned numerical-template payload; older payloads without this field decode as Draft.
- Template formula/variable validation is performed through `NumericalTemplateEngine`; invalid edits block saving the Numerical question until corrected.
- Valid templates are written to the dedicated `numerical_template` content block, so existing question-version snapshots and generic backup content-block handling retain the authoring data.
- Legacy Numerical questions without a template continue using their existing exact-text answer path.

## Verification

- `verify_v31_template_editor.py`: 9/9 source-contract checks.
- All Python checks wired into `.github/workflows/android-apk.yml`: 35/35 passed.
- `NumericalTemplateEngine.kt` compiled independently with local Kotlin compiler 1.9.0.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Limits / not claimed

- Android Gradle/Compose compilation and JUnit execution have not run in this environment. The new editor's UI must be compiled and tested by GitHub Actions.
- Room instrumentation, actual backup export/import and physical-device UI verification remain pending.
- This batch does not connect dynamic templates to Study/Exam grading. That is a later integration batch after authoring/preview is confirmed.
- No Room schema migration, JSON backup schema bump, app version/versionCode bump, FSRS change, signing change or original plan change.

---

### Original file: `V3.1_BATCH_4_NUMERICAL_STUDY_EXAM_INTEGRATION.md`

# V3.1 Batch 4 — Numerical template Study/Exam integration

## Implemented
- Verified numerical templates now opt into generated variants in Study and timed Exam. Draft templates and Numerical questions without a template continue to use the original prompt, answer and exact-match grading path.
- Study loads the dedicated `numerical_template` content block and displays the generated prompt and substituted explanation. Numerical grading uses the generated answer with configured absolute/relative tolerance and supported unit conversion.
- Exam loads template blocks for its eligible numerical questions, displays generated prompts and applies the same tolerance/unit-aware grading.
- Added `NumericalTemplateAttemptRules` with deterministic FNV-1a seed derivation from an attempt key and question ID. Recomputing a variant for the same key/question reproduces the same values and answer after recomposition/process state restoration.
- Exam attempt snapshots now retain the generated prompt, expected answer, numerical seed and template version so completed attempts can be audited without regenerating a different answer.
- Added JUnit regression tests for deterministic reconstruction, question-level seed separation, tolerance grading and unit mismatch. Added a CI source-contract verifier.
- Legacy Numerical grading remains the fallback whenever there is no Verified template.

## Verification
- All 36 Python scripts currently wired into `.github/workflows/android-apk.yml` passed locally.
- New integration verifier: 10/10.
- Numerical engine and attempt-seed helper compiled independently with local Kotlin 1.9.0.
- Original `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Limits / not claimed
- Android Gradle/Compose compilation, full JUnit, Room instrumentation, emulator, APK build and physical-device testing have not run in this environment.
- Study seed reconstruction is derived from the stable queue fingerprint plus question ID; Exam seed reconstruction is derived from the saved start timestamp plus question ID. Completed Exam snapshots persist the exact seed, generated prompt, expected answer and template version. This batch does not add a persistent in-progress Study attempt table or a database migration.
- Numerical template authoring remains opt-in: only `VERIFIED` templates are dynamically used. Draft templates and legacy cards are not silently converted.
- No Room schema, JSON backup schema, app version/versionCode, FSRS, signing or user data changes.

---

### Original file: `V3.1_BATCH_5_NUMERICAL_MCQ_AND_REVIEW.md`

# V3.1 Batch 5 — Numerical MCQ and exact attempt review

## Implemented
- Added a deterministic numerical-template MCQ generator with one correct choice and configurable option count (2–6).
- Distractors use the same answer unit as the generated answer, are kept outside the template grading tolerance, and are retried with deterministic alternate seeds when formatted labels collide.
- Option order is deterministic for the attempt seed. Choice labels are checked after the configured decimal/significant-figure formatting so duplicate visible answers are rejected.
- Study and timed Exam now present generated MCQ choices for `VERIFIED` numerical templates. Existing numerical free-response remains the fallback when no MCQ choice set can be generated; non-verified templates and legacy numerical questions retain their prior behavior.
- Exam grading checks the generated correct option. The result view shows the exact generated answer, while the attempt snapshot now also records generated numerical option labels and correctness alongside the generated prompt, answer, seed and template version.
- Expanded numerical engine tests for deterministic choices, units, unique labels, one correct option, collision/failure, tolerance boundaries, constraints and formatting.

## Compatibility / persistence decision
- No Room migration or new in-progress Study attempt table was added. Batch 4's queue fingerprint + question ID already reconstructs the Study variant; adding persistence without a demonstrated resume inconsistency would be speculative.
- Existing exam snapshots are additive JSON fields; Room schema and backup schema are unchanged.
- Only `VERIFIED` templates use generated MCQ. Draft templates and legacy numerical questions keep existing behavior.
- No app version/versionCode, FSRS, signing, or user data changes.

## Verification
- `verify_v31_numerical_mcq.py`: 11/11 source contract checks passed.
- All 37 Python scripts currently referenced by the Android workflow passed locally.
- `NumericalTemplateEngine.kt` and `NumericalTemplateAttemptRules.kt` compiled with local Kotlin compiler 1.9.0.
- Android Gradle/Compose build, JUnit execution, Room instrumentation, emulator, APK installation and physical-device testing remain pending. Static checks and standalone Kotlin compilation are not substitutes for those checks.

---

### Original file: `V3.1_BATCH_6_EXAM_HISTORY_REVIEW.md`

# V3.1 Batch 6 — complete exam-history choice review

## Changes
- Extended the existing expandable Progress > Exam history details to render the exact generated numerical MCQ options saved with each attempt.
- Historical choice review marks the correct answer, the user's selected answer, and the case where the user selected the correct answer.
- Ordinary MCQ/True-False history now also renders saved `optionsJson` choices with the selected/correct states, using the snapshot's saved expected answer.
- Existing answer, expected-answer, points, marked status and multipart detail remain visible.
- Added `verify_v31_exam_history_review.py` and wired it into Android Actions.

## Compatibility
- Reads the existing `generatedNumericalOptions` and `optionsJson` fields from each attempt's `itemsJson` snapshot.
- No Room schema or migration, JSON backup schema, app version/versionCode, FSRS, signing, or user-data changes.
- Older exam snapshots without generated options continue to use `optionsJson` when available and otherwise retain the existing answer/expected-answer display.

## Verification
- All 38 Python checks referenced by the Android workflow passed locally.
- New exam-history verifier: 7/7.
- `NumericalTemplateEngine.kt` and `NumericalTemplateAttemptRules.kt` compile with the local Kotlin compiler.
- Android Gradle/Compose compilation, JUnit, Room instrumentation, emulator, APK and physical-device acceptance remain pending.

---

### Original file: `V3.1_BATCH_7_STUDY_MCQ_REGRESSION_GATES.md`

# V3.1 Batch 7 — Study numerical MCQ regression gates

## Scope
This batch adds a dedicated CI source-contract verifier for the Study-mode generated numerical MCQ path. It protects the already implemented behavior rather than changing study scheduling or numerical grading.

## Guarded behavior
- Only `VERIFIED` numerical templates opt into generated Study variants.
- Variant and MCQ generation use the same stable queue fingerprint + question ID seed context.
- Generated choices are selectable and checking is disabled until a choice is selected.
- Study grading continues to use the numerical engine's tolerance/unit-aware checker.
- Revealed feedback uses the generated answer and substituted explanation.
- Queue changes reset the selected answer and reveal/check state.
- Distractors remain outside the accepted tolerance.

## Compatibility and safety
- No Kotlin production source changes in this batch.
- No Room schema/migration, backup schema, app version/versionCode, FSRS, signing, or user-data changes.
- Legacy Numerical questions retain the existing exact-match fallback.

## Verification
- Added `tools/verify_v31_study_mcq_flow.py` with 10 source-contract checks and wired it into Android Actions.
- Full workflow Python checks are run against this package; see the handoff for the actual count/result.
- Android Gradle/Compose, JUnit, Room instrumentation, emulator and phone validation remain separate required gates.

## 2026-11-27 follow-up — CI-discovered numerical regressions
- Investigated the first Batch 7 GitHub Actions run. Python gates and lint passed; JUnit reported two failures in unit-aware attempt grading and decimal/significant-figure formatting.
- Corrected embedded response-unit handling and switched numeric formatting to decimal `HALF_UP` rounding using `BigDecimal`.
- Added regression coverage for mismatched units, unit conversion, explicit unit override and the existing formatting boundaries.
- Focused post-fix evidence: engine 11/11, integration 10/10, numerical MCQ 11/11, exam history 7/7, Study MCQ 10/10; Kotlin 1.9.0 compilation and a 7-assertion standalone runtime harness passed.
- This follow-up is not CI-verified until a new GitHub Actions run completes. Android/Room/emulator/device acceptance remains pending.

---

### Original file: `V3.1_BATCH_8_NUMERICAL_PRACTICE.md`

# V3.1 Batch 8 — Dedicated Numerical Practice

**Date:** 2026-11-27  
**Baseline:** V3.1 Batch 7 CI-fix source, app 2.1.24 / versionCode 28, Room 16, backup schema 15.

## Learner-facing behavior added

- Study now has two sections: **Review** and **Numerical Practice**.
- Numerical Practice loads only Numerical questions with a numerical-template content block and only exposes templates whose authoring status is `VERIFIED`.
- The practice screen filters by subject and chapter. `All subjects` and `All chapters` provide mixed pools across the selected scope.
- The question pool is shuffled for a session; Next equation advances through the selected pool.
- Every displayed question is generated through the existing safe numerical engine with a fresh seed.
- After checking an answer, the learner sees correctness feedback, the generated correct answer and the substituted explanation.
- **New values** regenerates the same equation with different variable values. **Next equation** advances to another equation in the selected pool (or regenerates if only one equation matches).
- Free-response checking reuses unit-aware, tolerance-aware numerical grading.
- Practice attempts do not call the FSRS review-recording callback and do not change due dates or flashcard scheduling.

## Data and compatibility

- Added bounded Room query for up to 1,000 Numerical questions that have a numerical-template block.
- Content blocks are fetched in batches of 800 question IDs; no full rich-content table observation was added.
- Templates are decoded and filtered to `VERIFIED` in the app layer.
- No Room entity, schema, migration, backup schema, app version, versionCode, FSRS scheduler, or signing changes.
- Existing ordinary Numerical cards and the existing Study/Exam template path are unchanged.

## Verification

- New `tools/verify_v31_numerical_practice.py`: **13/13** source-contract checks passed.
- All Python checks explicitly listed in the Android workflow: **40/40** passed, including migration, backup, V3.0 readiness, V3.1 engine/persistence/editor/Study/Exam checks and the new practice gate.
- The local container has no Gradle wrapper and no system Gradle installation, so Android lint, Kotlin/Compose compilation, JUnit, Room emulator tests and APK creation were not run here.
- Physical-device acceptance remains required: chapter filtering, all-chapter mixing, answer feedback, New values, Next equation, no FSRS side effects, small-screen layout and dark/light theme.

## Next

Run the GitHub Actions workflow on this exact source. Fix any Kotlin/Compose, Room, lint or JUnit failures before calling the batch build-verified. Then install the resulting APK and test the physical-device checklist above.

---

### Original file: `V3.1_BATCH_9_EXPRESSION_PRECEDENCE.md`

# V3.1 Batch 9 — Numerical expression precedence correction

**Date:** 2026-11-28  
**Source baseline:** V3.2 Batch 29 cumulative source  
**Status:** source correction implemented; standalone Kotlin smoke verification and static checks passed; Android/JUnit execution pending.

## Problem found

The numerical-template expression parser previously evaluated unary signs before exponentiation. This made `-2^2` evaluate as `4` rather than the standard mathematical result `-4`. The parser also needed explicit regression coverage for negative exponents and right-associative exponent chains.

## Implemented

- Reworked the recursive-descent precedence layers so multiplication/division consume unary expressions, unary signs delegate to exponentiation, exponentiation parses a primary and a unary exponent, and parenthesized expressions remain primary expressions.
- Exponentiation is right-associative and binds more tightly than a leading sign.
- Added JUnit source coverage for `-2^2`, `(-2)^2`, `2^-2`, `2^3^2`, and `-2^3^2`.
- Added `tools/verify_v31_expression_precedence.py` (9/9) and wired it into the Android CI static-verification step.

## Verification evidence

- Standalone Kotlin compiler smoke harness: 6/6 expressions passed, including an additional mixed multiplication/parentheses case.
- New source-contract verifier: 9/9.
- V3 verifier inventory: 44/44 scripts passed when run in bounded groups. The first aggregate shell sweep hit the execution time limit; the four remaining V3.0 gates (Batch 7, Batch 8, final acceptance preparation and Paging foundation) were then run individually and passed.
- The JUnit source method was added but **not executed**. No Android Gradle/Compose/KSP build, lint, Android JUnit, Room instrumentation, emulator, GitHub Actions run, APK or physical-device test was performed.

## Compatibility

- No Room schema or migration change (schema 16).
- No backup schema change (schema 15).
- App remains 2.1.24 / versionCode 28.
- FSRS, scheduling, signing identity, package identity and original `StudyForge_Plan.txt` remain unchanged.

## Remaining acceptance

The standalone harness verifies the pure numerical engine file, not Android integration. Run the full Android CI/JUnit suite and verify numerical authoring, Study, MCQ and Exam flows on-device before release acceptance.

---

### Original file: `V3.2_BATCH_13_IMAGE_OCCLUSION_OVERLAP_DIAGNOSTICS.md`

# V3.2 Batch 13 — Image Occlusion overlap diagnostics

## Implemented
- Added a pure geometry diagnostic that finds positive-area intersections between authored rectangular occlusion regions.
- Reports region IDs in authored order and computes the intersected area as a percentage of the full image area.
- Edge-touching rectangles are not treated as overlaps.
- Overlaps are warnings, not validation failures: intentionally layered masks remain supported and grading/persistence semantics are unchanged.
- The editor lists each overlapping pair and explains that layered overlap is allowed but should be checked for label visibility and ambiguity.
- Added JUnit source cases for overlap area, authored ordering, edge-touching and disjoint regions.
- Added `tools/verify_v32_image_occlusion_geometry.py` (11 checks) to the Android CI static-verification step.

## Verification
- All nine `verify_v32_*.py` scripts pass: **158/158 source-contract checks**.
- Kotlin JUnit source was added but not executed. No Gradle/Compose build, lint, Android JUnit, emulator, CI workflow run, APK or physical-device test was performed in this batch.
- This is source-level verification only, not runtime verification.

## Compatibility and scope
- No database/Room schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling, signing, or existing scoring behavior changed.
- Existing image masks, answer maps, and backup representation remain unchanged.

---

### Original file: `V3.2_BATCH_14_ADVANCED_PAYLOAD_STRICTNESS.md`

# V3.2 Batch 14 — Advanced question payload strictness

## Implemented
- Hardened Multi-select JSON-array decoding: every member must be a nonblank string, and duplicate members invalidate the payload.
- Hardened Matching JSON-object decoding: every value must be a nonblank string and every key must be nonblank.
- Hardened Ordering JSON-array decoding: every member must be a nonblank string and duplicate sequence members invalidate the payload.
- Malformed payloads fail closed as empty decoded results. Shared decoding is used by Study/Exam grading, response-state checks, authoring validation, and import validation; malformed content therefore cannot be silently coerced into a valid answer.
- Preserved exact-set Multi-select grading, exact one-to-one Matching grading, and sequence-sensitive Ordering grading.
- Added JUnit source coverage for wrong JSON types, blank values, duplicate members, and false-positive grading prevention.
- Added `tools/verify_v32_advanced_payload_strictness.py` (12 source-contract checks) to Android CI static verification.

## Verification
- All ten `verify_v32_*.py` scripts pass: **170/170 source-contract checks**.
- JUnit source was added but not executed. No Gradle/Compose build, lint, Android JUnit, emulator, CI run, APK, or physical-device test was performed. Full Android verification remains deferred to the agreed halfway checkpoint.
- A broad legacy verifier sweep stopped at the pre-existing `verify_backup_schema_10.py` fixture assertion, which expects schemaVersion 10 against the current project fixture. This historical gate is unrelated to this batch and was not altered.

## Compatibility and scope
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling, signing, or original blueprint changes.

---

### Original file: `V3.2_BATCH_15_ADVANCED_RESPONSE_STATE.md`

# V3.2 Batch 15 — Advanced question response-state accuracy (2026-11-27)

## Implemented
- Corrected timed Exam answer-state detection for Matching: any non-empty, structurally valid partial assignment now counts as answered; empty, malformed, unknown-left, unknown-right, or duplicate-right assignments remain unanswered/invalid.
- Corrected timed Exam answer-state detection for Ordering: the UI's initial displayed sequence is not persisted, so an untouched ordering question remains unanswered. A saved non-empty sequence containing only authored items counts as answered, including a sequence that a learner deliberately restores to the original order.
- Kept grading semantics unchanged: Matching still requires the complete exact one-to-one mapping; Ordering still requires the exact correct sequence. This changes answered-count transparency only, not earned points or partial credit.
- Added focused JUnit source regressions for partial Matching, invalid assignments, untouched Ordering, saved original order, unknown items, and malformed sequences.
- Added `tools/verify_v32_advanced_response_state.py` (12 source-contract checks) and wired it into Android CI static verification.

## Verification
- All eleven `verify_v32_*.py` source verifiers pass: **182/182 source-contract checks**.
- JUnit source was added but not executed. No Gradle/Compose build, Android lint, Android JUnit, emulator, CI run, APK, or physical-device test was performed. Continue to defer full Android verification to the agreed halfway checkpoint.
- The previously noted unrelated legacy `verify_backup_schema_10.py` fixture mismatch remains untouched.

## Compatibility and scope
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling, signing, or original blueprint changes.
- Existing exact grading and all-or-nothing scoring are unchanged.

---

### Original file: `V3.2_BATCH_16_EXAM_HISTORY_STATUS_PARITY.md`

# V3.2 Batch 16 — Advanced-format Exam history status parity (2026-11-27)

- Added `ExamResponseStatusRules`, a schema-free shared status interpreter for Multi-select, Matching, Ordering, and Image Occlusion attempt snapshots.
- New exam snapshots persist an `answerStatus` value (`UNANSWERED`, `CORRECT`, or `INCORRECT`) for each question. Existing historical snapshots remain readable: the history screen derives the status from their existing encoded response, answer and options fields when the new field is absent.
- History status uses the same canonical graders as live exam scoring. Matching preserves Batch 15's valid-partial-is-answered rule while exact correctness still requires every pair. Ordering distinguishes blank from malformed nonblank payloads. Image Occlusion uses its canonical exact-region grader, including whitespace normalization, case sensitivity, and rejection of extra/missing region IDs.
- Fixed Image Occlusion history's per-region display to call `gradeRegions`, so whitespace-only differences now show the same Correct/Incorrect result as Study/Exam grading instead of using raw string equality.
- Added JUnit source cases for exact-set Multi-select, partial Matching, untouched/correct/wrong Ordering, Image Occlusion whitespace/case/extra-region behavior, and malformed nonblank payloads. Added `verify_v32_exam_history_status.py` (15/15) and wired it into Android CI static verification.
- All twelve V3.2 static source verifiers pass **197/197 source-contract checks**. Kotlin JUnit source is not executed; no Gradle/Compose build, lint, emulator, CI run, APK or device test was performed. Continue to defer broad Android verification until the agreed halfway checkpoint.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS, scheduling, signing, or original StudyForge blueprint changes.

---

### Original file: `V3.2_BATCH_17_VERSION_SNAPSHOT_INTEGRITY.md`

# V3.2 Batch 17 — Question-version snapshot integrity (2026-11-27)

- Added `QuestionVersionRules.validateSnapshot`, which reconstructs a saved version and runs the same canonical validators used for live/imported content: Multi-select, Matching, Ordering, Image Occlusion geometry/media/alt text, Derivation blocks, all content blocks, and multipart fields.
- JSON backup import now validates every imported question-version snapshot before entering the Room transaction. A malformed advanced snapshot aborts the import instead of being stored as a latent invalid version.
- Manual version restore validates the saved snapshot before opening its database transaction, preventing invalid historical content from replacing a valid live question.
- Added focused JUnit source cases for valid/invalid Multi-select snapshots, malformed Matching, malformed Derivation, missing Image Occlusion media, and question identity mismatch. Added `verify_v32_version_snapshot_integrity.py` (12 source-contract checks) to CI.
- All thirteen V3.2 static verifiers pass **209/209 source-contract checks**. JUnit source is not executed. Android Gradle/Compose build, lint, emulator, CI, APK and physical-device checks remain deferred to the agreed halfway checkpoint.
- No Room/database schema or migration, JSON backup schema, app version/versionCode, FSRS/scheduling, signing, or original StudyForge blueprint changes.

---

### Original file: `V3.2_BATCH_18_RESPONSE_GRADING_PARITY.md`

# V3.2 Batch 18 — Study/Exam grading parity and numerical regression guards

## Scope
Unify advanced-question response completeness and exact grading across Study, Exam, and saved Exam history. Add regression coverage for deterministic numerical practice attempts and unit-aware grading.

## Implementation
- `AdvancedQuestionResponseRules` now owns shared completeness, correctness, and status interpretation for Multi-select, Matching, Ordering, and Image Occlusion.
- Study feedback and review correctness call the shared grader.
- Exam answered counts and score calculation call the same shared helper.
- `ExamResponseStatusRules` remains as a compatibility facade and maps the shared status enum to its existing public enum.
- Existing grading policy is unchanged: exact-set Multi-select, exact one-to-one Matching, exact sequence Ordering, exact Image Occlusion region mapping. Valid partial Matching assignments count as answered but are not correct; untouched Ordering remains unanswered.
- Added JUnit source tests for shared response completeness/grading and malformed payload handling. Added numerical regression source tests for stable attempt variants and compatible unit conversion.
- Added `tools/verify_v32_response_grading_parity.py` and wired it into `.github/workflows/android-apk.yml`. Updated existing static verifiers to check shared delegation rather than screen-local grader calls.

## Verification
- All 14 `verify_v32_*.py` verifiers passed: **227/227** static source-contract checks.
- ZIP packaging/integrity check is performed for the delivered archive.
- JUnit source was added but not executed. No Gradle/Compose build, lint, emulator, CI workflow, APK, or physical-device testing was performed. Continue to defer those checks to the planned halfway checkpoint.

## Protected invariants
- Room schema 16; no migration.
- JSON backup schema 15; no shape changes.
- App version 2.1.24 / versionCode 28 unchanged.
- FSRS and scheduling untouched.
- Signing configuration untouched.
- Original `StudyForge_Plan.txt` unchanged (SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`).

---

### Original file: `V3.2_BATCH_19_NUMERICAL_PRACTICE_REGENERATION.md`

# V3.2 Batch 19 — Numerical Practice regeneration reliability (2026-11-27)

## Scope
Make standalone Numerical Practice regeneration deterministic and recoverable, and harden transitions between advanced question types so encoded answers are not misinterpreted or shown as raw JSON.

## Implementation
- Added `NumericalPracticeVariantRules`, a pure helper that derives a stable seed from the queue seed, template identity, and generation counter. Reopening the same saved queue state reconstructs the same generated variant; advancing the generation counter changes the deterministic seed.
- Regeneration compares a candidate with the prior variant for the same template/version and retries up to 64 deterministic candidates. It accepts only a candidate whose generated values or evaluated answer differ.
- If a template has fixed values or constraints that prevent a distinct valid variant, generation now returns a clear actionable error rather than silently repeating the same exercise.
- Numerical Practice captures the previous variant before clearing transient answer state, uses the helper instead of a wall-clock seed, and still resets response/answered/correct feedback on each generation.
- Added a Next equation recovery action when generation fails, preventing a fixed-range template from trapping the learner on a disabled Check answer control.
- Clamped the displayed/advanced equation index to the currently filtered queue, avoiding stale saved indices displaying an incorrect equation number or skipping from an invalid position.
- Added three JUnit source regressions for distinct fresh values, stable regeneration, fixed-template failure, and generation-specific seed behavior. Added `verify_v32_numerical_practice_regeneration.py` (14 checks) to the Android workflow's static-verification step.
- Added `QuestionTypeSwitchRules` for safe authoring transitions. Ordering's encoded JSON array is no longer mistaken for a Multi-select correct-answer set; carryover from single-choice/free-text answers is accepted only when it exactly matches a current option. Existing Multi-select selections are filtered to still-present options.
- When leaving Matching, Ordering, Multi-select, or Image Occlusion, the editor converts encoded answer payloads back to readable text rather than exposing raw JSON. Entering Ordering initializes its expected sequence from the current option order.
- Updated the question editor to use the shared transition helper and added five JUnit source regressions for sequence/set distinction, exact carryover, stale-option filtering, readable advanced answers, and Ordering initialization. Added `verify_v32_question_type_switch_safety.py` (13 checks) to the Android workflow static-verification step.

## Verification
- All sixteen V3.2 static source verifiers pass **254/254 source-contract checks**. Two pure numerical Kotlin source files also compile independently and an isolated helper smoke harness passes. JUnit sources remain unexecuted.
- JUnit source is added but not executed. No Gradle/Compose build, lint, Android test, CI workflow run, emulator, APK, or physical-device test is performed in this batch; these remain deferred to the planned halfway checkpoint.

## Protected invariants
- Room schema 16; no migration.
- JSON backup schema 15; no shape changes.
- App version 2.1.24 / versionCode 28 unchanged.
- FSRS and scheduling untouched; standalone numerical practice remains outside flashcard review scheduling.
- Signing configuration untouched.
- Original `StudyForge_Plan.txt` unchanged; expected SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `V3.2_BATCH_1_DERIVATION_PRACTICE.md`

# V3.2 Batch 1 — Interactive Derivation Practice

## Implemented in source
- Reworked the existing DERIVATION renderer into an interactive step-at-a-time practice flow.
- Learners enter an equation for the current step, check it against the authored equation or one of the authored accepted alternatives, or reveal the expected equation and explanation.
- Learners must get the step accepted or reveal it before advancing. Moving between steps resets the attempt state.
- Added optional accepted alternatives to the existing line format: `title | equation | explanation | alternative 1;alternative 2`.
- Existing three-column derivation blocks remain valid and retain their original title/equation/explanation meaning.
- Answer matching is conservative text normalization (whitespace and selected LaTeX wrappers/operators only). It is not symbolic algebra and does not infer mathematical equivalence.
- Added bounded alternative count/length validation, unit tests and a CI source-contract verifier.

## Verification and limits
- `tools/verify_v32_derivation_practice.py`: 13/13 passed.
- `DerivationRules.kt` compiles standalone with the available Kotlin compiler.
- Android lint, Compose/Kotlin app build, JUnit, emulator tests, APK build and physical-device testing have not been run for this batch. Run GitHub Actions on the exact source before installing an APK.
- No Room schema/migration, backup schema, app version/versionCode, FSRS scheduling or signing changes.

## Authoring example
`Rearrange|2x = 8|Divide both sides by two.|x = 4;4 = x`

The optional fourth field is separated from the explanation by `|`; multiple alternatives are separated by semicolons. Do not include `|` or `;` inside an equation/alternative unless the format is extended deliberately.

---

### Original file: `V3.2_BATCH_20_NUMERICAL_PRACTICE_RECOVERY_ACCESSIBILITY.md`

# V3.2 Batch 20 — Numerical Practice recovery and accessibility (2026-11-27)

## Scope
Improve learner recovery from transient Numerical Practice loading failures, make important state changes more discoverable to accessibility services, and stabilize advanced question-type analytics ordering without changing stored data.

## Implementation
- Added a retry path when the verified Numerical Practice catalogue fails to load. Retry re-enters the existing loading state and reruns the same bounded loader; it does not require leaving/reopening Study.
- Added polite accessibility live-region semantics for load errors, generation errors, and answer correctness feedback so TalkBack can announce meaningful state changes.
- Added a deterministic secondary label sort to question-type accuracy analytics when multiple groups share the same latest review timestamp. Counts and grouping semantics are unchanged.
- Added `verify_v32_numerical_practice_recovery_accessibility.py` with nine source-contract checks and wired it into the Android workflow's static verification step.

## Verification
- All seventeen V3.2 static verifiers pass: **263/263 source-contract checks**.
- These are source-contract checks only. No Gradle/Compose build, lint, JUnit execution, Room instrumentation, emulator, CI workflow run, APK, or physical-device test was performed.
- The agreed Android verification checkpoint remains in force.

## Protected invariants
- Room schema 16; no migration.
- JSON backup schema 15; no shape changes.
- App version 2.1.24 / versionCode 28 unchanged.
- FSRS and scheduling untouched; standalone Numerical Practice remains outside flashcard review scheduling.
- Signing configuration untouched.
- Original `StudyForge_Plan.txt` unchanged; SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `V3.2_BATCH_21_ADVANCED_BACKUP_PREFLIGHT_INTEGRITY.md`

# V3.2 Batch 21 — Advanced backup preflight integrity (2026-11-27)

## Goal
Prevent malformed advanced-format backup records from reaching the Room import transaction, especially records that can violate primary-key, foreign-key, or per-question ordering constraints.

## Implementation
- Added `BackupAdvancedIntegrityRules.validate` as a pure preflight entry point.
- Validates unique question, content-block, multipart-part, and question-version IDs.
- Validates that content blocks, multipart parts, and question-version snapshots refer to a question included in the imported backup.
- Validates unique `(questionId, position)` pairs for content blocks and multipart parts, matching the Room unique indexes.
- Runs after the existing canonical advanced payload and question-version snapshot checks and before `database.withTransaction`.
- A failure aborts import with a specific integrity message before any existing user data can be changed.

## Regression coverage
Five JUnit source test methods cover valid records, duplicate question IDs, orphan references, duplicate advanced IDs/positions, and duplicate question-version IDs. These tests are source additions only and have not been executed.

`tools/verify_v32_backup_advanced_integrity.py` adds 12 source-contract checks and is wired into `.github/workflows/android-apk.yml`.

## Verification boundary
All eighteen V3.2 static source verifiers pass **275/275**. No Android Gradle/Compose build, lint, JUnit execution, Room instrumentation, emulator, GitHub Actions run, APK, or physical-device test was performed. Keep those deferred to the agreed halfway checkpoint.

## Protected invariants
- Room schema 16; no migration.
- JSON backup schema 15; exported shape unchanged; imports still accept schemas 1–15.
- App version 2.1.24 / versionCode 28 unchanged.
- FSRS and scheduling untouched.
- Signing configuration untouched.
- Original `StudyForge_Plan.txt` preserved.

---

### Original file: `V3.2_BATCH_22_EXAM_HISTORY_BACKUP_SNAPSHOT_INTEGRITY.md`

# V3.2 Batch 22 — Exam history backup snapshot integrity (2026-11-27)

## Goal
Strengthen advanced-format backup round-trip acceptance by validating saved Exam history item snapshots before import writes.

## Implementation
- Added `ExamAttemptSnapshotRules.validate` for the persisted `itemsJson` array.
- Rejects non-object items, duplicate positive positions, duplicate nonblank question IDs, non-finite/negative item points, malformed multipart records, duplicate nonblank multipart IDs, and non-finite/negative multipart point values.
- Import invokes the validator immediately after parsing each saved attempt and before `database.withTransaction`.
- Optional fields remain optional so older snapshots that predate current identity/position metadata remain importable. Empty legacy arrays remain valid.
- Export remains a single Room transaction snapshot and the schema-15 JSON payload shape is unchanged.

## Regression coverage
Five JUnit source methods cover current advanced snapshots, malformed entries, duplicate positions/question IDs, invalid points/duplicate multipart IDs, and legacy compatibility. A 13-check static verifier is wired into Android CI static verification. JUnit source is not executed.

## Verification boundary
Continue static source verification only. Do not run Android Gradle build/lint/JUnit/Room instrumentation/emulator/CI/APK/device testing until the agreed halfway checkpoint.

## Protected invariants
Room schema 16; JSON backup schema 15; app 2.1.24/code 28; FSRS/scheduling; signing; original `StudyForge_Plan.txt` unchanged.

---

### Original file: `V3.2_BATCH_23_BACKUP_ROUND_TRIP_ACCEPTANCE.md`

# V3.2 Batch 23 — Advanced backup round-trip acceptance (2026-11-27)

## Scope
Harden the advanced question-version portion of JSON backup round-trips and add source-level acceptance checks for both version history and Exam history payload preservation.

## Changes
- `BackupAdvancedIntegrityRules` now rejects question-version records with a version number below 1.
- It also rejects duplicate `(questionId, versionNumber)` pairs before import begins. This prevents malformed backups from silently relying on the import merge path to renumber conflicting records.
- Existing ID uniqueness and question-reference validation remain in place.
- Added a JUnit regression method covering duplicate and invalid version numbers.
- Added a 13-check static verifier for version constraints, export serialization of question-version identity/snapshot, Exam history `itemsJson` export, import snapshot validation, pre-transaction validation ordering, and schema-15 compatibility. Wired into CI static verification.

## Cross-surface boundary
Export continues to serialize question versions and Exam attempt snapshots from the same Room transaction snapshot. Import continues to validate version snapshots and Exam item snapshots before the write transaction. No JSON keys or schema numbers changed.

## Verification boundary
Static source checks only. JUnit source added but not executed. Android build/lint/JUnit/Room instrumentation/emulator/CI/APK/device verification remains deferred to the agreed halfway checkpoint.

## Protected invariants
Room schema 16; JSON backup schema 15; app 2.1.24/code 28; FSRS/scheduling; signing; original `StudyForge_Plan.txt` unchanged.

---

### Original file: `V3.2_BATCH_24_STUDY_PRACTICE_ACCESSIBILITY.md`

# V3.2 Batch 24 — Study and practice accessibility (2026-11-27)

## Scope
Close accessibility gaps in visual study content and the Derivation/Numerical Practice workflows without changing persisted data or grading rules.

## Changes
- `ContentGraph` now exposes a TalkBack semantic description: graph point count, horizontal and vertical ranges, and up to 40 coordinate pairs. For larger graphs it reports how many additional points exist, avoiding an unbounded announcement.
- Derivation Practice title is a semantic heading. Completion progress has a polite live region and a state description. Correct and incorrect step feedback are polite live regions.
- Numerical Practice title and current question prompt are semantic headings. Loading status announces politely. Existing answer feedback semantics remain intact.
- Existing Image Occlusion region-level semantic descriptions are retained.

## Verification
- New static verifier: 16/16 checks passed.
- Wired into `.github/workflows/android-apk.yml` with the other V3.2 static checks.
- Android Gradle build, lint, JUnit, Room instrumentation, emulator, CI/APK and device testing were not run, consistent with the handoff checkpoint.

## Protected invariants
Room schema 16; JSON backup schema 15; app 2.1.24/code 28; FSRS/scheduling; signing; original `StudyForge_Plan.txt` unchanged.

## Next
Continue with accessible controls and feedback across matching, ordering, multipart and image-occlusion interaction paths, then consolidate at the agreed halfway testing checkpoint.

---

### Original file: `V3.2_BATCH_25_ADVANCED_INTERACTION_ACCESSIBILITY.md`

# V3.2 Batch 25 — Advanced interaction accessibility (2026-11-27)

## Scope
Improve TalkBack semantics and feedback for Matching, Ordering, Multipart Exam, and Image Occlusion learner interactions. No persisted data, grading, scheduling, or navigation behavior is changed.

## Implementation
- Matching controls now announce the left/right pair and whether the option is selected; left-side prompts are semantic headings. Study grading feedback is a polite live region.
- Ordering controls use explicit “Move up” / “Move down” labels and item-specific spoken descriptions including the current position. Study grading feedback is announced politely. Exam matching/ordering prompts and controls receive equivalent labels/headings.
- Multipart Exam part titles and prompts are semantic headings. Choice cards expose the part/option and selected state; free-response fields identify their part. The multipart result breakdown is a polite live region.
- Image Occlusion answer fields identify the numbered region and its ID. Study fields expose whether answers remain editable or are locked after checking. Overall grading feedback is announced politely. Existing diagram alt text and region-mask descriptions remain intact.
- Added `tools/verify_v32_accessibility_advanced_interactions.py` and wired it into the Android workflow's static verification stage.

## Verification
- New static source-contract verifier: 22/22 checks passed.
- This is static source verification only. No Gradle/Compose build, lint, JUnit execution, Room instrumentation, emulator, CI workflow run, APK, or physical-device test was performed, consistent with the agreed halfway checkpoint.
- No persisted schema, backup, version, FSRS, scheduling, or signing changes.

## Protected invariants
- Room schema 16; JSON backup schema 15.
- App version 2.1.24 / versionCode 28.
- FSRS and scheduling unchanged.
- Signing configuration unchanged.
- Original `StudyForge_Plan.txt` remains unchanged.

---

### Original file: `V3.2_BATCH_26_CHOICE_NAVIGATION_ACCESSIBILITY.md`

# V3.2 Batch 26 — Choice and navigation accessibility (2026-11-28)

## Scope

Improve TalkBack clarity and state feedback for answer choices and exam navigation without changing answer grading, persistence, scheduling, or database contracts.

## Implementation

- Study MCQ choices expose option identity and selected/correct state.
- Study numerical choices expose option identity and selected state.
- Study multi-select choices expose option identity and selected state; result feedback uses a polite live region.
- Exam question-jump chips expose their question number and current-question state.
- Exam question-position text and answered/marked summary are announced through polite live regions.
- Exam MCQ, numerical and multi-select choices expose option identity and selected state.
- Exam review-mark action exposes the question number and whether it is marked.
- Added `tools/verify_v32_accessibility_choice_navigation.py` and wired it into Android CI static source verification.

## Verification

- Batch 26 targeted verifier: 17/17 passed.
- Batch 25 advanced interaction accessibility: 22/22 passed.
- Batch 24 study-practice accessibility: 16/16 passed.
- Matching/ordering: 27/27 passed.
- Multipart grading: 11/11 passed.
- Image Occlusion: 31/31 passed.
- Image Occlusion feedback: 10/10 passed.
- These are targeted static source checks, not Kotlin compilation or runtime tests.

## Deferred

No Gradle build, lint, JUnit execution, Room instrumentation, emulator, CI/APK or physical-device testing was performed. Continue deferring the test checkpoint as directed.

## Protected invariants

- App version 2.1.24; code 28.
- Room schema 16; backup schema 15.
- FSRS and scheduling unchanged.
- Signing configuration unchanged.
- Original `StudyForge_Plan.txt` unchanged.

---

### Original file: `V3.2_BATCH_27_TOUCH_TARGET_AND_EXAM_ACCESSIBILITY.md`

# V3.2 Batch 27 — Touch targets and Exam navigation accessibility (2026-11-28)

## Scope and implementation

- Increased clickable Study/Exam answer-card minimum height to 48dp, including MCQ, numerical, multipart and advanced single-choice paths.
- Promoted the active Exam question prompt to a semantic heading for more efficient screen-reader navigation.
- Added destination-specific accessible names to Previous and Next question controls.
- Added a descriptive accessible name to the exam review/submit action.
- Added `tools/verify_v32_accessibility_touch_targets.py` (10 checks) and wired it into Android CI static source verification.

## Verification

- Batch 27 targeted static verifier: 10/10 passed.
- These are source-contract checks only; no Kotlin compilation or Android runtime behavior is established.

## Deferred

No Gradle build, lint, JUnit execution, Room instrumentation, emulator, CI/APK or physical-device testing was performed. Continue deferring until the agreed checkpoint.

## Protected invariants

- App version 2.1.24; code 28.
- Room schema 16; backup schema 15.
- FSRS, scheduling, signing and original `StudyForge_Plan.txt` unchanged.

## Next

Continue grouped source-level accessibility improvements and update the handoff. Do not claim runtime verification.

---

### Original file: `V3.2_BATCH_28_LIBRARY_ACCESSIBILITY.md`

# V3.2 Batch 28 — Library accessibility and touch-target consistency

**Date:** 2026-11-28  
**Source baseline:** V3.2 Batch 27 source ZIP  
**Status:** source changes implemented; targeted static checks passed; Android build/runtime validation pending.

## Implemented

- Library result-count changes are exposed as a polite live region so screen-reader users receive updated match counts after search/filter changes.
- Question prompts in Library cards are semantic headings.
- Edit and Delete icon actions have explicit accessible names and 48dp touch targets (replacing the previous 34dp bounds).
- Library multi-select checkboxes expose selected/not-selected state descriptions.
- Append-load errors, initial-load errors and empty-result messages are polite live regions.
- Added `tools/verify_v32_library_accessibility.py` (10/10 static source-contract checks) and wired it into `.github/workflows/android-apk.yml`.
- Corrected the V3.1 numerical integration verifier to match the implemented bounded Exam hydration contract (Numerical + Image Occlusion content blocks for the bounded exam queue); the updated verifier passes 10/10.

## Compatibility and protected invariants

- No data model, Room migration/schema, backup JSON, question payload, scheduling, or FSRS changes.
- App version 2.1.24 / versionCode 28; Room schema 16; backup schema 15.
- Signing configuration and original `StudyForge_Plan.txt` are unchanged.

## Verification boundary

- V3-specific static verifier sweep: 42/42 scripts passed, including the Batch 28 Library accessibility verifier (10/10). Two stale V3.1 source assertions were corrected to match the implemented deterministic bounded-regeneration and bounded Exam-content hydration contracts. These are static source checks, not Android compilation/runtime proof.
- No Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, CI run, APK, or physical-device test was performed.
- Static source checks do not prove runtime accessibility or visual behavior. Confirm TalkBack announcements and touch target behavior on an Android device at the planned checkpoint.

## Next V3 work

Continue the remaining V3.0 and V3.2 acceptance work in grouped batches: verify database paging/session behavior and data round-trips, improve remaining authoring/dialog focus accessibility, complete Android test execution, and perform device/performance acceptance. Do not declare V3 complete until all acceptance gates are met or explicitly deferred by the user.

---

### Original file: `V3.2_BATCH_29_NUMERICAL_EDITOR_ACCESSIBILITY.md`

# V3.2 Batch 29 — Numerical template editor accessibility

**Date:** 2026-11-28  
**Source baseline:** V3.2 Batch 28  
**Status:** source changes implemented; targeted and V3-specific static verification passed; Android build/runtime validation pending.

## Implemented

- Numerical template editor title and seeded preview title are semantic headings.
- Seeded preview content updates are exposed as a polite live region.
- Draft and Verified authoring-status chips expose the current status and describe the status they will set.
- Existing validation and save behavior remains unchanged.
- Added `tools/verify_v32_numerical_editor_accessibility.py` (8/8 checks) and wired it into Android CI static verification.

## Verification

- Batch 29 verifier: 8/8 passed.
- V3-specific static verifier group: 43/43 passed.
- No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, CI run, APK or physical-device test was performed.

## Protected invariants

No question payload, Room schema/migration (16), backup schema (15), app version (2.1.24/code 28), FSRS/scheduling, signing, package identity or original blueprint changes.

## Next

Continue remaining V3 acceptance gaps and grouped accessibility improvements. Runtime/device acceptance and the V2→V3 transition gate remain open; static checks do not establish release readiness.

---

### Original file: `V3.2_BATCH_2_DERIVATION_HINTS.md`

# V3.2 Batch 2 — Derivation hints

## Implemented
- Optional fifth pipe-delimited field on each derivation line: `title | equation | explanation | accepted alternatives | hint`.
- Hint is shown only after the learner taps Show hint; it can be hidden again and never unlocks the next step.
- Hint visibility resets on Previous/Next navigation.
- A completion message appears after the final step is checked correctly or revealed.
- Legacy three-field and Batch 1 four-field records remain parseable.
- Hint length is capped at 1,000 characters.

## Verification
- Parser and validation unit tests added.
- `verify_v32_derivation_practice.py` expanded.
- Android Gradle build, JUnit, emulator and device verification have not yet been run.
- No schema, backup, app version, FSRS or signing changes.

---

### Original file: `V3.2_BATCH_30_CHOICE_CONTROL_SEMANTIC_ROLES.md`

# V3.2 Batch 30 — Explicit roles for custom choice controls (2026-11-28)

**Source baseline:** V3.2 Batch 29 cumulative project  
**Status:** implemented; targeted static verifier passed; Android/runtime acceptance remains pending.

## Implemented

- Added explicit `Role.RadioButton` semantics to the five custom single-choice Card controls used by Study MCQ, Study numerical MCQ, multipart Exam choices, numerical Exam choices and standard Exam choices.
- Existing option labels and selected/correctness state descriptions are preserved, so assistive technology receives both the control type and its current state.
- Added explicit `Role.Button` semantics to the expandable Exam-history attempt rows, including a concise attempt label and expanded/collapsed state description.
- Added `tools/verify_v32_accessibility_choice_roles.py` (10 checks) and wired it into Android CI static verification.
- Reconciled the cumulative source with the later V3.1 numerical-engine batches: expression precedence (`-2^2` → `-4`, right-associative powers) and scientific-notation literals (`1.5e-3`, `2E+4`, `.5e2`) plus malformed-exponent rejection are now present alongside V3.2. Their JUnit regression source and both CI verifiers are included.

## Verification

- Batch 30 targeted static verifier: 10/10 passed.
- Full V3 static verifier inventory: 46/46 scripts passed, including all ten V3.1 verifiers and the new Batch 30 V3.2 verifier.
- Standalone Kotlin numerical-parser smoke harness: 14/14 cases passed, covering precedence, scientific notation and malformed exponents.
- Static source checks are not Kotlin compilation or TalkBack runtime proof.
- No Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, CI workflow run, APK or physical-device test was performed.

## Protected invariants

No question payload, Room schema/migration (16), backup schema (15), app version (2.1.24/code 28), FSRS/scheduling, signing, package identity or original `StudyForge_Plan.txt` changes.

## Next

Continue remaining V3 acceptance work, especially cross-format interaction parity and runtime acceptance. V3 is not release-ready until the documented Android, Room, backup, CI and device gates pass.

---

### Original file: `V3.2_BATCH_31_STUDY_FEEDBACK_ACCESSIBILITY.md`

# V3.2 Batch 31 — Study answer and reveal announcements (2026-11-28)

**Source baseline:** V3.2 Batch 30 cumulative project  
**Status:** implemented; targeted static verifier passed; Android/TalkBack runtime acceptance remains pending.

## Implemented

- Study Multi-select, standard MCQ/True-False and Numerical correctness feedback now use polite live-region semantics.
- Invalid Numerical-template generation feedback is announced politely.
- Revealed answers and explanations are exposed as polite live regions; their Answer and Explanation labels are semantic headings.
- Existing Matching, Ordering and Image Occlusion feedback announcements remain in place.
- Added `tools/verify_v32_study_feedback_accessibility.py` (12 checks) and wired it into Android CI static verification.

## Verification

- Batch 31 targeted static verifier: 12/12 passed.
- Full V3 verifier inventory: 47/47 scripts passed; all 47 verifier files are invoked by the Android CI static-verification step.
- Updated the existing V3.1 Study-MCQ source verifier to assert the newly announced answer/explanation content rather than its pre-accessibility formatting; it now passes 10/10.
- Static source checks are not Kotlin compilation or TalkBack runtime proof.
- No Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, CI workflow run, APK or physical-device test was performed.

## Protected invariants

No question payload, Room schema/migration (16), backup schema (15), app version (2.1.24/code 28), FSRS/scheduling, signing, package identity or original `StudyForge_Plan.txt` changes.

## Next

Continue cross-format accessibility and outstanding V3 acceptance work. Release readiness still requires the documented Android, Room, backup, CI and physical-device gates.

---

### Original file: `V3.2_BATCH_32_EXAM_RESULTS_ACCESSIBILITY.md`

# V3.2 Batch 32 — Exam setup and results accessibility (2026-11-28)

**Source baseline:** V3.2 Batch 31 cumulative project  
**Status:** implemented; targeted static verifier passed; Android/TalkBack runtime acceptance remains pending.

## Implemented

- Exam setup and Exam results titles are semantic headings.
- The Exam score summary merges its related points, weighted percentage, marked count and unanswered count into a polite live region, so the completed score is announced as one coherent result.
- Each per-question result row is a semantic heading, improving navigation through long result reviews.
- Existing multipart breakdown announcements and manual part-score editing remain unchanged.
- Added `tools/verify_v32_exam_results_accessibility.py` (10 checks) and wired it into Android CI static verification.

## Verification

- Batch 32 targeted static verifier: 10/10 passed.
- Full V3 static verifier inventory passed 48/48 scripts; all 48 are wired into Android CI.
- No Gradle/Compose/KSP build, lint, JUnit, Room instrumentation, emulator, CI workflow run, APK or physical-device test was performed.

## Protected invariants

No question payload, Room schema/migration (16), backup schema (15), app version (2.1.24/code 28), FSRS/scheduling, signing, package identity or original `StudyForge_Plan.txt` changes.

## Next

Continue cross-format accessibility and outstanding V3 acceptance work. Release readiness still requires the documented Android, Room, backup, CI and physical-device gates.

---

### Original file: `V3.2_BATCH_34_MATCHING_GROUP_ACCESSIBILITY.md`

# V3.2 Batch 34 — Matching radio-group accessibility (2026-11-28)

- Study and timed Exam Matching options are now grouped with Compose `selectableGroup()` semantics so assistive technology can identify each left-side prompt's mutually exclusive radio choices as one group.
- Each left-side prompt exposes its ordinal (“Pair n of total”) and dynamic response state (“Matched with …” or “No match selected”). The individual radio controls retain their descriptive “Match left with right” names and selected/not-selected states.
- Added `tools/verify_v32_matching_group_accessibility.py` (10/10 source-contract checks) and wired it into Android CI.
- No data/schema, backup, app version, FSRS/scheduling, signing or original blueprint changes.
- Static source verification is not Android compilation or TalkBack runtime proof. Full Android build, JUnit, Room instrumentation, emulator, CI execution, APK and physical-device validation remain pending.

---

### Original file: `V3.2_BATCH_35_ANDROID_TEST_READINESS.md`

# StudyForge V3.2 Batch 35 — Android test readiness audit

Date: 2026-11-28
Source: `StudyForge-V3.2-Batch-35-Cumulative-Image-Multipart-Accessibility.zip`

## Source-level verification performed in this continuation

- Re-extracted the uploaded cumulative source ZIP and confirmed ZIP integrity (`ZipFile.testzip`: PASS).
- Parsed `.github/workflows/android-apk.yml`: 73 Python script invocations plus one separate scalability benchmark invocation.
- Executed all 73 non-benchmark Python workflow scripts locally: **73/73 passed**.
- Executed `tools/benchmark_v3_scalability.py --sizes 10000`: all functional/query-plan checks passed.
- Executed `tools/benchmark_v3_scalability.py --sizes 50000`: all functional/query-plan checks passed.
- `python3 -m compileall -q tools`: PASS.
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged from the protected baseline).

The benchmark is synthetic host SQLite evidence only. It is not Android Room or physical-device performance evidence. Its recent-review query still uses a temporary B-tree for the final ID tie-break; the acceptance runbook says to evaluate this with actual Room/device measurements before considering a schema/index change. Do not add a speculative migration.

## Live Android toolchain inspection and bootstrap attempt

Environment observed during this continuation:

- Linux x86_64 container; 3 visible vCPUs; approximately 5.8 GiB RAM and 30 GiB free disk.
- OpenJDK `21.0.12.1` is installed; project requires JDK 17.
- No Gradle executable and no Gradle Wrapper in the supplied source package.
- No Android SDK (`ANDROID_HOME`/`ANDROID_SDK_ROOT` unset), `sdkmanager`, or `adb`.
- `/dev/kvm` is absent, so hardware-accelerated emulator execution is not available in this container.
- DNS lookup for `services.gradle.org` and `dl.google.com` returned no addresses; APT package candidate for `openjdk-17-jdk` was not available.

Attempted the repository's prescribed bootstrap command with the official Android command-line-tools archive URL:

```bash
ANDROID_CMDLINE_TOOLS_ZIP_URL='https://dl.google.com/android/repository/commandlinetools-linux-15859902_latest.zip' \
  timeout 35s bash scripts/bootstrap_android_tools.sh
```

The attempt stalled at `apt-get update` with repeated `Ign` lines for Debian repositories and was terminated by the 35-second timeout. No toolchain component was installed. Do not claim bootstrap success.

## Android verification remains blocked / pending

Not run in this environment:

- Gradle/AGP/Kotlin/Compose/KSP compilation or `:app:assembleDebug`.
- `:app:lintDebug`.
- `:app:testDebugUnitTest` (33 unit-test source files are present; none were executed).
- `:app:connectedDebugAndroidTest` (one Room instrumentation test source file is present; no emulator/device execution).
- GitHub Actions workflow execution, APK artifact production, signing, or physical-device/TalkBack acceptance.

The existing workflow already defines the intended broad run: Python gates and benchmark, lint, unit tests, API 35 x86_64 emulator Room tests, debug APK build/artifact upload, and optional signed release APK when the existing secrets are configured. The workflow definition is not evidence that any of those jobs have run.

## Next executable sequence on a network-enabled Android runner

1. Re-check OS, disk/RAM, JDK 17, Gradle, SDK, ADB, and KVM; do not redownload verified components.
2. Run `scripts/bootstrap_android_tools.sh` with the current official Google command-line-tools ZIP URL. Confirm JDK 17, Gradle 8.13 wrapper, SDK Platform 36, Build Tools 36.0.0, and ADB by their version outputs. Review and validate generated wrapper files before relying on them.
3. Run `./gradlew --no-daemon :app:assembleDebug` as the bootstrap smoke test.
4. Run `./gradlew --no-daemon :app:lintDebug` and `./gradlew --no-daemon :app:testDebugUnitTest`.
5. With a supported API 35 emulator or connected device, run `./gradlew --no-daemon :app:connectedDebugAndroidTest`.
6. Run the exact GitHub Actions workflow independently and retain run URL, commit SHA, job logs, and APK artifact SHA-256.
7. Complete `V3_FINAL_ACCEPTANCE_RUNBOOK.md` and `V3_FINAL_DEVICE_ACCEPTANCE_CHECKLIST.md`: especially populated Room 15→16 migration, schema-15 backup restore/round trip, data preservation, app update continuity, and physical-device accessibility/performance.

Do not bump app version/code, Room schema, backup schema, change FSRS/scheduling, replace signing identity, or alter the original plan as part of environment setup. Do not label the project accepted or release-ready until the runbook's gates have actual evidence.

---

### Original file: `V3.2_BATCH_35_IMAGE_MULTIPART_ACCESSIBILITY.md`

# V3.2 Batch 35 — Image Occlusion and multipart accessibility parity

Date: 2026-11-28

## Changes

- Study Image Occlusion: each region's grading result has a descriptive accessible name and polite live-region semantics, complementing the aggregate correct-label count.
- Timed Exam Image Occlusion: instructions are a semantic heading; the screen announces how many labels have been entered; each region input reports unanswered/answered state.
- Timed Exam multipart: each part heading announces its ordinal and point value; multiple-choice options are grouped as a selectable radio group; free-response fields expose response state; a polite live region reports the number of answered parts.

## Verification

- `tools/verify_v32_image_multipart_accessibility.py`: 12/12.
- All 74 Python checks invoked by the Android workflow passed. The scalability benchmark was completed separately from the bounded verifier runs.
- Three older source verifiers were corrected to reflect actual current source contracts, then rerun successfully: Cloze CSV import allows a blank answer for Matching rows because Matching pairs are derived from structured content; multipart headings include an ordinal/points description; the multipart radio group adds one selectable-group occurrence.
- This is static source verification and host-side benchmarking only. No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, CI workflow execution, APK or physical-device/TalkBack test was performed.

## Protected invariants

No Room schema/migration, backup schema, app version, FSRS/scheduling, package/signing identity or original `StudyForge_Plan.txt` change. Values remain app 2.1.24/code 28, Room 16 and backup schema 15.

---

### Original file: `V3.2_BATCH_36_ANDROID_COMPILE_FIXES.md`

# V3.2 Batch 36 — Android Kotlin compile-error remediation (2026-11-28)

## User-reported CI failure

The user supplied diagnostics from the GitHub Actions step labelled “Run Android lint”. The failing Gradle task was `:app:compileDebugKotlin`; therefore this was a Kotlin compilation failure before lint could complete. The reported diagnostics named `QuestionVersionRules.kt`, `NumericalPracticeScreen.kt`, `StudyContent.kt`, `StudyForgeApp.kt` and `StudyScreens.kt`.

## Source changes

1. `QuestionVersionRules.validateSnapshot` now supplies the required `QuestionEntity.answer` field when constructing its validation placeholder.
2. `NumericalPracticeScreen.kt` imports the Compose `heading` semantics extension and invokes `heading()` for the screen title and numerical prompt.
3. `StudyContent.kt` imports the Compose `heading`, `liveRegion` and `stateDescription` semantics extensions used by derivation practice.
4. `StudyScreens.kt` imports `selectableGroup` from `androidx.compose.foundation.selection` (the Compose foundation package that owns this modifier) and imports the `role` semantics property setter used by custom controls.
5. `StudyForgeApp.kt` imports `ExamAttemptSnapshotRules` and `BackupAdvancedIntegrityRules`, both of which are defined in the data package and used by backup preflight validation.
6. `MatchingOrderingRules` now provides a `Map<String, String>` encoder overload which delegates to the existing canonical `Collection<MatchingOrderingRules.Pair>` encoder. This keeps one canonical JSON serialization implementation while allowing the Study/Exam selection maps already produced by the UI to be encoded directly.
7. Two stale static source verifiers were corrected: the derivation/numerical heading checks now assert the imported `heading()` extension, and the Matching group verifier now expects the correct foundation `selectableGroup` import.

## Verification performed

- All **74/74** Python commands in `.github/workflows/android-apk.yml` passed locally. The 10k/50k synthetic SQLite scalability benchmark is included as command 31. Full output is retained in `BUILD_BATCH36_STATIC_CHECKS.log`.
- `verify_v32_accessibility_study_practice.py`: **16/16**.
- `verify_v32_matching_group_accessibility.py`: **10/10**. These are part of the 74-command CI set.
- `python3 -m compileall -q tools` passed; generated `__pycache__` and `.pyc` files were removed from the cumulative source archive.
- `MatchingOrderingRules.kt` also passed an isolated Kotlin 1.9.0 syntax compile using signature-compatible `org.json` stubs. This is a narrow syntax check, not an Android/Compose project compile.
- Final archive integrity and checksum verification are recorded in the ZIP delivery check.

## Verification not performed / next step

The Android Kotlin/Compose/KSP compilation and lint task could not be rerun in this environment: the supplied project has no Gradle Wrapper, no `gradle` executable is installed, the environment has OpenJDK 21 rather than the project-required JDK 17, and no Android SDK/ADB is installed. A system `kotlinc` 1.9.0 exists, but the Android/Compose dependency classpath is not present, so it cannot substitute for the project Gradle compile. The user-reported CI failure is therefore addressed at source level but **not yet confirmed fixed by an Android compile**.

Next action: place this cumulative source into the connected GitHub repository and rerun the existing Android workflow. Confirm that `:app:compileDebugKotlin` and `:app:lintDebug` pass before treating this compile issue as closed; then continue with unit tests, Room instrumentation, APK and device acceptance.

## Protected invariants

- App `2.1.24`, versionCode `28`, package `com.studyforge.app`.
- Room schema `16`; JSON backup schema `15`.
- FSRS/scheduling behavior, database migrations, signing identity and package identity unchanged.
- Original `StudyForge_Plan.txt` unchanged; SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Approved V4 product direction/specification retained as planning-only; no V4 feature is claimed implemented.

Batch 36 is a compile-error remediation batch, not V3 final acceptance or release readiness.

---

### Original file: `V3.2_BATCH_37_UNIT_TEST_COMPILE_FIXES.md`

# V3.2 Batch 37 — Unit-test Kotlin compile-error remediation (2026-11-28)

## User-reported CI failure

The user supplied GitHub Actions diagnostics from “Run unit tests”. The failing Gradle task was `:app:compileDebugUnitTestKotlin`. Three calls to `QuestionEntity(...)` in `app/src/test/java/com/studyforge/app/data/QuestionVersionRulesTest.kt` omitted the required `answer` constructor argument:

- line 54: `derivation-q`
- line 91: `content-q`
- line 102: `version-owner`

## Source correction

Added `answer = ""` to those three test fixtures. These tests exercise version snapshot creation/validation, and an empty answer is an explicit neutral fixture value for these scenarios. No production behavior was changed.

## Verification performed

- Confirmed all three reported `QuestionEntity` test fixtures now supply the required `answer` argument.
- Re-ran the 74 Python commands wired into `.github/workflows/android-apk.yml` in bounded groups: **73/73 non-benchmark checks passed**. The synthetic scalability benchmark at command 31 was not rerun in this batch; its previous Batch 36 result remains historical evidence only.
- `python3 -m compileall -q tools` passed; generated Python cache files were removed.
- Full static-check transcript: `BUILD_BATCH37_STATIC_CHECKS.log`.

## Not verified

The Android Gradle task `:app:testDebugUnitTest` was not run locally. This environment still lacks the required Android build toolchain (Gradle/Wrapper and Android SDK; only JDK 21 is available versus project JDK 17). Therefore this source fix is not yet confirmed by the actual Kotlin unit-test compilation or test execution.

Next action: push this cumulative source and rerun GitHub Actions. Confirm `:app:compileDebugUnitTestKotlin` and `:app:testDebugUnitTest` pass. If another failure appears, use the new exact CI diagnostics and continue from this cumulative batch. V3 acceptance remains open.

## Protected invariants

No production Kotlin source, Room schema 16, backup schema 15, migrations, app version 2.1.24/code 28, package/signing identity, FSRS/scheduling, or original `StudyForge_Plan.txt` was changed. Approved V4 specification remains planning-only.

---

### Original file: `V3.2_BATCH_38_TEST_FAILURE_DIAGNOSTICS.md`

# V3.2 Batch 38 — Unit-test execution failure awaiting diagnostics (2026-11-28)

## User-reported CI result

The user reports that GitHub Actions now fails at Gradle task `:app:testDebugUnitTest`. The supplied excerpt contains only the task-level summary:

`Execution failed for task ':app:testDebugUnitTest'.`

It does not include the underlying test failure, failed test class/method, assertion, exception, or stack trace. This is not enough evidence to identify or safely fix a test. The prior Batch 37 compile errors were reported separately and addressed in source, but this new task-level failure does not establish which test failed.

## Required next diagnostic

In GitHub Actions, expand the **Run unit tests** step and provide the first actual failing test output above `* What went wrong:*`, especially lines containing `FAILED`, `Failure`, `AssertionError`, exception names, test class/method, and the stack trace. If the log is truncated, rerun with `--stacktrace --info` or inspect `app/build/reports/tests/testDebugUnitTest/index.html` and `app/build/test-results/testDebugUnitTest/`. Do not change test or production code based only on the task summary.

## Batch contents

This batch makes no source-code changes. It renames the archive's top-level project directory from `StudyForge-B19/` to `StudyForge/`, as requested, and updates the handoff/build status and checksum manifest. All existing project files are retained.

## Verification

- ZIP integrity checked after repacking.
- All files in the regenerated SHA-256 manifest verified.
- Original `StudyForge_Plan.txt` content/hash preserved across the directory rename.
- No claim that `:app:testDebugUnitTest` passes; the failure remains unresolved pending detailed CI diagnostics.

---

### Original file: `V3.2_BATCH_39_UNIT_TEST_ASSERTION_FIX.md`

# StudyForge V3.2 Batch 39 — Correct malformed-derivation test fixture (2026-11-28)

## CI failure

GitHub Actions reported one failure among 245 unit tests:

`QuestionVersionRulesTest > savedVersionValidationRejectsMalformedDerivationAndImageOcclusionContent`

The assertion failed at `QuestionVersionRulesTest.kt:94`, where the test expected the derivation payload `bad|only` to be rejected.

## Root cause

The test fixture was not malformed under the existing `DerivationRules` format. The parser accepts a line containing a title and equation (`title|equation`), and `DerivationRules.validate` accepts a non-empty step with a non-blank equation. The project also explicitly preserves legacy three-column derivations, so changing production parsing/validation to reject this fixture would risk breaking compatible content.

## Change

Changed only the malformed test fixture from `bad|only` to `malformed-without-an-equation`. The parser produces no valid derivation steps from that line, and validation correctly rejects the empty derivation. The adjacent Image Occlusion rejection assertion remains unchanged.

No production Kotlin code, app behavior, database schema, backup schema, FSRS scheduling, package/signing identity, or original `StudyForge_Plan.txt` was changed.

## Verification limits

Run the CI-wired Python source checks and checksum/ZIP integrity verification. This environment does not have Gradle/Android SDK, so `:app:compileDebugUnitTestKotlin` and `:app:testDebugUnitTest` cannot be run locally. The fix is not considered accepted until GitHub Actions confirms the unit-test task passes.

---

### Original file: `V3.2_BATCH_3_DERIVATION_PROGRESS.md`

# V3.2 Batch 3 — Derivation progress and navigation

## Implemented
- Overall progress bar and completed-step count.
- Numbered horizontal step navigation with a sequential unlock rule: a step is selectable only when all earlier steps are complete.
- Completed steps remain marked when revisited; the current typed response, check feedback, reveal state and hint visibility reset when navigating.
- Per-step attempt counter increments on each submitted check.
- The completion banner appears only when every step has been checked successfully or revealed.
- Progress remains local to the currently displayed derivation; it is not persisted across leaving/recreating the view.

## Compatibility and data safety
- Existing three-, four- and five-field derivation lines are unchanged.
- No Room migration, JSON backup schema, app version/versionCode, FSRS, signing, or user-data changes.

## Verification boundary
- Android Gradle/Compose build, JUnit, emulator, CI and physical-device testing were deliberately deferred at the user's request. Do not describe this batch as build-verified.
- Static verifier was updated to include the new interaction contract; run it at the planned halfway testing checkpoint.

---

### Original file: `V3.2_BATCH_40_LIBRARY_BULK_ACTIONS_USABILITY_FIX.md`

# StudyForge V3.2 Batch 40 — Library bulk-actions usability fix

## User-reported issue
During first V3 testing, the Library selection-mode bulk controls occupied too much vertical space. The status, difficulty, tag, and collection controls were always expanded; on a narrow phone screen, labels wrapped/cropped and the question list was pushed down, making bulk actions difficult to use.

## Change
- Keep the selection count and row-selection controls compact.
- Add a collapsed-by-default `Bulk actions` disclosure control.
- Place status, difficulty, tag, and collection actions inside the expanded panel.
- Make the panel vertically bounded and scrollable.
- Make each action group horizontally scrollable so long labels such as `Remove collection` remain reachable on narrow screens.
- Clear selection and collapse the panel after a successful bulk action; also collapse it when leaving selection mode or clearing selection.
- No database, backup, scheduling, or question grading behavior changed.

## Verification
`tools/verify_v3_library_bulk_actions_compact.py` checks the source contract and is wired into `.github/workflows/android-apk.yml`. This is static source verification only. Android Gradle/Compose build, JUnit, emulator, and physical-device testing must still be run in GitHub Actions/on device. Ask the user to verify the compact selection bar, expansion, horizontal scrolling, each action, and narrow-screen layout after installing the resulting APK.

---

### Original file: `V3.2_BATCH_41_10_FORGOTTEN_RECOVERY_CONTEXT.md`

# V3.2 Batch 41.10 — Forgotten recovery context

**Date:** 2026-12-09  
**Baseline:** cumulative V3.2 Batch 41.9

## Scope

Improves clarity in the Forgotten recovery workflow without changing queue selection, saved-session behavior, review writes, FSRS scheduling, schema, migrations or backup formats.

## Changes

- Forgotten mode now has a dedicated empty state explaining that the current session has no questions with a recorded lapse.
- The empty-state guidance explains that Again records a lapse and that simply viewing the queue does not change scheduling.
- Each Forgotten card displays its existing lapse count and incorrect-answer count as read-only historical context.
- Historical context is scoped to Forgotten mode and has a stable Compose semantics tag for future UI coverage.
- Added `tools/verify_v32_forgotten_recovery_context.py` (7 checks) to Android CI.

## Verification

- Forgotten recovery queue verifier: 16/16.
- Forgotten recovery context verifier: 7/7.
- Navigation layout verifier passed.
- Study UI performance verifier passed.
- Python compileall and ZIP integrity are checked for this batch.
- Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly and device testing were not run locally. GitHub Actions remains required.

## Compatibility

Preserves app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_11_FORGOTTEN_RATING_PERSISTENCE.md`

# V3.2 Batch 41.11 — Forgotten recovery rating persistence regression

**Date:** 2026-12-09  
**Baseline:** cumulative V3.2 Batch 41.10

## Scope

Strengthens the Forgotten recovery acceptance contract without changing production behavior, database schema, migrations, saved-session formats, scheduling algorithms, or UI.

## Changes

- Added an Android Room runtime regression that creates four previously lapsed Review-state questions and submits Again, Hard, Good and Easy through the existing `recordGradedReview` transaction.
- Verifies each explicit rating increments review count, persists a future due timestamp and valid FSRS stability/difficulty, and writes the exact rating and review timestamp to the review log.
- Verifies Again adds one additional lapse for a Review-state question while Hard/Good/Easy preserve the cumulative lapse count. Historical lapse count is deliberately not reset by successful recovery ratings.
- Extended the CI-wired Forgotten verifier from 16 to 17 checks to require this runtime regression.

## Verification

- Forgotten queue verifier: 17/17.
- Forgotten recovery context verifier: 7/7.
- Navigation layout verifier passed.
- Study UI performance verifier passed (static source checks only).
- Python compileall passed.
- Release identity, backup schema and V2 source-integrity verifiers passed.
- ZIP integrity passed.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, APK assembly and physical-device testing were not run locally. GitHub Actions remains required.

## Compatibility

Preserves app 2.1.24/code 28, Room schema 17, backup schema 15, existing migrations, FSRS implementation and settings, retry/cancellation behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_12_FORGOTTEN_LIVE_REPRIORITIZATION.md`

# V3.2 Batch 41.12 — Forgotten recovery live reprioritization

**Date:** 2026-12-09  
**Baseline:** cumulative V3.2 Batch 41.11

## Scope

Adds a Room runtime regression for how Forgotten recovery behaves across review transactions and newly opened sessions. No production behavior, schema, migration, backup format, saved-session format, FSRS algorithm, or UI is changed.

## Changes

- Adds `forgottenRecoveryFreshQueueReprioritizesAfterNewAgainRating` to `StudyDatabaseRuntimeTest`.
- Confirms the initial Forgotten queue orders a question with two lapses before one with a single lapse.
- Records an Again rating for the less-lapsed question through the existing `recordGradedReview` transaction.
- Confirms a newly created Forgotten session promotes that question after its lapse count increases.
- Confirms the previously captured session ID snapshot remains unchanged, preserving the existing session-start snapshot contract.
- Extends the CI-wired Forgotten source verifier to require this regression.

## Verification

- Forgotten queue verifier: 18/18.
- Forgotten recovery context verifier: 7/7.
- Navigation layout verifier: passed.
- Study UI performance verifier: passed (static source checks only).
- Release identity, V2 source integrity, backup schema 15 verifiers: passed.
- Python compileall: passed.
- ZIP integrity: verified after archive creation.

Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, APK assembly and physical-device testing were not run locally. The new Room runtime test must pass in GitHub Actions.

## Compatibility

Preserves app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, retry/cancellation behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_13_FORGOTTEN_SAVED_SESSION_DURABILITY.md`

# StudyForge V3.2 Batch 41.13 — Forgotten saved-session durability

**Date:** 2026-12-09  
**Baseline:** cumulative V3.2 Batch 41.12

## Scope

Hardens the saved Forgotten recovery-session contract with a real Room close/reopen regression. No production behavior, schema, migration, backup format, FSRS algorithm, or UI is changed.

## Changes

- Adds `forgottenRecoverySavedSessionPersistsAcrossRoomReopenAndRestoresFilters` to `StudyDatabaseRuntimeTest`.
- Persists a named `Forgotten` session preset with subject, chapter, tag, difficulty, status, performance and question limit.
- Closes and reopens the actual Room database, then asserts the complete preset is unchanged.
- Reconstructs the queue query from the restored preset and verifies that only the matching lapsed question is returned; an unrelated higher-lapse question and a never-lapsed question are excluded.
- Extends the CI-wired Forgotten source verifier with this regression.

## Verification

- Forgotten queue verifier: **19/19 passed**.
- Forgotten recovery context verifier: **7/7 passed**.
- Navigation layout verifier: passed.
- Study UI performance verifier: passed (static source checks only).
- Python `compileall`: passed; generated caches removed from the archive.
- ZIP integrity: checked after archive creation.

Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, APK assembly and physical-device testing were not run locally. The new Room close/reopen test must pass in GitHub Actions; source-contract checks are not Android runtime proof.

## Compatibility

Preserves app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, retry/cancellation behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_14_FORGOTTEN_BACKUP_ROUNDTRIP.md`

# V3.2 Batch 41.14 — Forgotten saved-session backup round-trip integrity

## Scope

This is a focused backup-contract hardening batch for saved Study sessions, especially `Forgotten` recovery presets. It adds a CI-wired source verifier; it does not alter production backup code or persisted formats.

## Changes

- Added `tools/verify_v32_forgotten_backup_roundtrip.py`.
- Verifies backup export writes every `StudySessionPresetEntity` field: ID, name, mode, subject, chapter, topic, tag, difficulty, exam, question type, status, performance, collection ID, question limit, creation time and update time.
- Verifies import reconstructs every corresponding field and accepts `Forgotten` as a valid mode.
- Checks safe import behavior for invalid modes, blank/oversized names, question-limit bounds and collection references that do not exist after restore.
- Confirms the schema-version compatibility gate remains at version 8+, current backup schema remains 15, and the verifier is wired into Android CI.

## Verification

The new verifier is a static source-contract check. It does not execute the private Android backup file-picker/export/import flow. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly and physical-device testing were not run locally. GitHub Actions must run the verifier and Android test jobs.

## Invariants

No production Kotlin, Room schema, migration, backup schema/version, FSRS/scheduling, package/signing identity, app version/versionCode, offline-first behavior or UI changes. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` SHA-256:

`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`

User device testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_15_SAVED_SESSION_LIFECYCLE_OBSERVABILITY.md`

# V3.2 Batch 41.15 — Saved-session lifecycle observability

## Scope

This batch adds a focused Room Android instrumentation regression for the saved Study-session lifecycle. It covers reactive observation after create, rename/update and delete, including the `Forgotten` preset mode. No production Kotlin, database schema, migration, backup format, scheduling, or UI behavior was changed.

## Changes

- Added `savedStudySessionsObserveCreateRenameAndDeleteWithStableIds` to `StudyDatabaseRuntimeTest.kt`.
- Creates two presets and checks that the DAO's Flow emits them in its documented case-insensitive name order.
- Renames the Forgotten preset and verifies the stable primary key, creation timestamp, updated timestamp, and mode are retained while the list reorders by the new name.
- Deletes the other preset and verifies the observed list contains only the retained preset.
- Added `tools/verify_v32_saved_session_lifecycle.py` (9 source-contract checks) and wired it into Android CI.

## Verification

Passed locally:

- Saved-session lifecycle verifier: 9/9.
- Forgotten backup round-trip verifier: 10/10.
- Forgotten recovery queue verifier: 19/19.
- Forgotten recovery context verifier: 7/7.
- Release identity / Room 17 / backup 15 / migration / FSRS / CI wiring verifier.
- V2 source-integrity verifier.
- Navigation layout and Study UI performance source verifiers.
- Python `compileall` and ZIP integrity.

The Room lifecycle test itself was added but was **not executed locally**. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, GitHub Actions and physical-device testing remain pending. The static verifier checks the source contract only and is not proof of Room runtime behavior.

## Invariants

Preserved app 2.1.24/code 28, Room schema 17, backup schema 15, existing migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256:

`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`

User device testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_16_FORGOTTEN_SAVED_SESSION_FILTER_ROUNDTRIP.md`

# V3.2 Batch 41.16 — Forgotten saved-session filter round-trip

Date: 2026-12-09

## Scope

Strengthens the Room close/reopen regression for a saved `Forgotten` session. The test now includes exam, question type, and collection restrictions in addition to subject, chapter, tag, difficulty, status, performance, and question limit. It persists a collection and the matching question-to-collection link, closes and reopens Room, verifies the complete preset is unchanged, reconstructs `StudyQueueQuery` from every persisted criterion, and asserts that the database-backed Forgotten queue contains only the matching question.

Adds `tools/verify_v32_forgotten_saved_session_filter_roundtrip.py` and wires it into `.github/workflows/android-apk.yml`.

## Change boundaries

Test and verifier only. No production Kotlin, Room schema, migration, backup schema, FSRS/scheduling, package/signing identity, offline-first behavior, or UI changes. The original `StudyForge_Plan.txt` is unchanged.

## Verification

The new static verifier checks all 10 filter round-trip contracts. Existing focused Forgotten queue, recovery context, backup round-trip, saved-session lifecycle, navigation, Study UI performance, release identity, and V2 source-integrity verifiers should remain green in CI.

This local environment does not provide Gradle/Android SDK/ADB. The modified Room instrumentation test, Kotlin/Compose compilation, lint, JUnit, Android instrumentation, APK assembly, and physical-device acceptance have not been run locally and must be verified by GitHub Actions. Static source checks do not establish Android runtime correctness.

## Acceptance status

V3 remains open and not release-ready until Android CI and device acceptance pass. User phone testing remains deferred until V3.10. V4 remains planning-only.

---

### Original file: `V3.2_BATCH_41_17_FORGOTTEN_DELETED_COLLECTION_RECOVERY.md`

# V3.2 Batch 41.17 — Forgotten saved-session behavior after collection deletion

Date: 2026-12-09

## Scope

This batch strengthens the saved Forgotten-session edge case when a user deletes a collection that is referenced by a saved session. The app already clears the saved session's collection ID inside the same Room transaction that deletes the collection. The new regression proves that the saved session itself and its other criteria remain durable after the database is closed and reopened.

## Changes

- Added `deletedCollectionClearsForgottenSessionFilterAcrossRoomReopen` to `StudyDatabaseRuntimeTest.kt`.
- The test creates three questions, a collection, a membership link, and a saved Forgotten preset with subject/chapter/tag/difficulty/status/performance filters.
- It performs the same transactional cleanup as the collection-delete UI: clear saved-session collection references, then delete the collection and its membership links.
- It closes and reopens Room, verifies the preset survives with only `collectionId` cleared, and verifies the other filters and session limit remain intact.
- It reconstructs the Forgotten queue from the restored preset and verifies the matching lapsed questions are selected across collections, while a wrong-chapter question remains excluded.
- Added `tools/verify_v32_forgotten_deleted_collection_recovery.py` (10 static source-contract checks) to Android CI.

## Verification

Static verification completed:

- Deleted-collection recovery verifier: 10/10 passed.
- Saved-session lifecycle verifier: 9/9 passed.
- Forgotten backup round-trip verifier: 10/10 passed.
- Forgotten saved-session filter round-trip verifier: 10/10 passed.
- Forgotten recovery queue verifier: 19/19 passed.
- Forgotten recovery context verifier: 7/7 passed.
- Navigation layout, Study UI performance, release identity and V2 source integrity checks passed.
- Python compileall passed.
- Original project-plan SHA-256 matched the protected value.
- ZIP integrity checked after packaging.

The Room instrumentation test has not been run locally. Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, GitHub Actions and physical-device acceptance remain pending. Static checks are not Android runtime proof.

## Preserved invariants

No production Kotlin, Room schema, migrations, backup schema, FSRS/scheduling, package/signing identity, offline-first behavior, or UI behavior changed. Preserve app version 2.1.24/code 28, Room schema 17, backup schema 15, retry/cancellation behavior, the 3,000 ms required-payload timeout, full-width overlay navigation, and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

User phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_18_SAVED_SESSION_COLLECTION_DELETE_SCOPE.md`

# V3.2 Batch 41.18 — Saved-session collection deletion scope across modes

Date: 2026-12-09

## Scope

Extend the collection-deletion regression beyond Forgotten mode. A collection can be referenced by multiple saved sessions in different study modes. Deleting that collection must clear only the matching `collectionId` values, while preserving every other saved-session field and leaving presets that reference another collection or no collection untouched.

## Changes

- Added `deletingCollectionClearsOnlyMatchingSavedSessionReferencesAcrossModesAfterRoomReopen` to `StudyDatabaseRuntimeTest.kt`.
- The Room test creates saved presets for Practice, Review, Forgotten and Exam modes, all referencing one collection, plus an unrelated collection-scoped preset and an unrestricted preset.
- It performs the same atomic cleanup transaction used by the collection-delete UI, closes and reopens Room, then compares every affected preset against an exact copy with only `collectionId` cleared.
- It verifies the unrelated collection and its preset remain intact, and the unrestricted preset is unchanged.
- Added `tools/verify_v32_saved_session_collection_delete_scope.py` (12 static source-contract checks) to Android CI.

## Verification

- New collection-deletion scope verifier: 12/12 passed.
- Existing deleted-collection Forgotten recovery verifier: 10/10 passed.
- Forgotten saved-session filter round-trip: 10/10 passed.
- Saved-session lifecycle: 9/9 passed.
- Forgotten backup round-trip: 10/10 passed.
- Forgotten queue recovery: 19/19 passed.
- Forgotten recovery context: 7/7 passed.
- Navigation layout and Study UI performance static verifiers passed.
- Python verifier scripts compiled/executed successfully; ZIP integrity and protected project-plan checksum checked during packaging.

The Room instrumentation test was not run locally. Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, GitHub Actions and physical-device acceptance remain pending. Static source checks are not Android runtime proof.

## Preserved invariants

No production Kotlin, Room schema, migrations, backup schema, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior or UI behavior changed. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, 3,000 ms required-payload timeout, full-width overlay navigation and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

User phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_19_SAVED_SESSION_COLLECTION_DELETE_ROLLBACK.md`

# V3.2 Batch 41.19 — Saved-session collection deletion transaction rollback

Date: 2026-12-09

## Scope

Strengthens the collection-deletion persistence guarantees by proving that saved-session reference cleanup is rolled back if the collection deletion transaction fails after the cleanup write. The regression specifically protects against a partially applied operation that would leave the collection present but silently broaden a saved study session by removing its collection restriction.

## Changes

- Added `failedCollectionDeletionTransactionRollsBackSavedSessionCleanupAfterRoomReopen` to `StudyDatabaseRuntimeTest.kt`.
- The test creates a real collection and a Forgotten saved-session preset with the collection restriction plus subject, chapter, tag, difficulty, exam, question type, status, performance, limit and timestamps.
- It starts the same Room transaction boundary, runs `clearStudySessionCollection`, then injects an exception before collection deletion.
- It confirms the failure is observed, closes and reopens Room, and verifies the exact preset and collection are both still present.
- Added `tools/verify_v32_saved_session_collection_delete_rollback.py` (10 static source-contract checks) and registered it in Android CI.

## Verification

Focused static checks passed:

- Collection-delete rollback: 10/10.
- Collection-delete scope across modes: 12/12.
- Forgotten deleted-collection recovery: 10/10.
- Forgotten saved-session filter round-trip: 10/10.
- Saved-session lifecycle: 9/9.
- Forgotten backup round-trip: 10/10.
- Forgotten recovery queue: 19/19.
- Forgotten recovery context: 7/7.
- Python `compileall` passed.
- Protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

The new Room instrumentation regression was not run locally. Environment check: OpenJDK 21.0.12.1 is present; Gradle executable/Wrapper and Android SDK are unavailable. Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, APK assembly, emulator and physical-device checks remain pending GitHub Actions / planned acceptance checkpoints. Static checks are not Android runtime proof.

## Preserved invariants

No production Kotlin, Room schema, migrations, backup schema, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior or UI behavior changed. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, 3,000 ms required-payload timeout, full-width overlay navigation and the protected project-plan checksum.

User phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_1_NUMERICAL_AND_MULTIPART_FIX.md`

# V3.2 Batch 41.1 — Numerical Question Pack and multipart Study correction

# V3.2 Batch 41.1 verification report

Date: 2026-12-01

## User-reported defects addressed

1. **Valid numerical question was rejected.** The Batch 41 regex literals escaped `{` but not `}`, so Java's regular-expression parser rejected the pattern before placeholder validation/substitution could run. Both sites now escape both braces. A unit-test regression asserts that generated prompt and explanation text have every declared placeholder substituted.
2. **Multipart Study card showed its parent placeholder answer.** Normal Study previously did not hydrate `question_parts`; only Exam did. Study now loads ordered part rows and shows each part prompt and points, then each answer and explanation when the learner reveals the card.
3. **No numerical practice item appeared.** The valid numerical fixture was being rejected. After that is fixed, imported numerical templates still remain `DRAFT` by design; Numerical Practice only lists locally `VERIFIED` templates. The app now explains how to review and mark an imported template Verified before practice. It does not silently trust a source-pack Verified flag.

## Changes

- `app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt`
- `app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt`
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt`
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt`
- `app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt`
- `app/src/main/java/com/studyforge/app/ui/NumericalTemplateEditor.kt`
- `app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt`
- `app/src/test/java/com/studyforge/app/data/QuestionPackCodecTest.kt`
- `tools/verify_question_pack.py`, `tools/verify_v31_study_mcq_flow.py`, `tools/verify_v32_study_feedback_accessibility.py`
- `samples/studyforge-numerical-question-pack.sfq.json`
- New `samples/studyforge-batch41-regression-suite.sfq.json` (17 entries)
- `HANDOFF_FOR_NEW_CHAT.md`, `CHANGELOG.md`, `BUILD_STATUS.md`, `IMPLEMENTATION_STATUS.md`

## Checks actually performed

- Android workflow Python source verifiers: **75/75 passed** in bounded runs, excluding the dedicated scalability benchmark command.
- Dedicated Question Pack verifier: **26/26 passed**.
- Standalone Kotlin compile/run of production `NumericalTemplateEngine.kt`: passed. It generated 50 km/h from 100 km / 2 h and substituted prompt/explanation placeholders without duplicated units.
- Host Python SQLite scalability benchmark: passed at 10,000 and 50,000 synthetic rows. This is not Android Room/device performance evidence.
- `python3 -m compileall -q tools`: passed.
- Protected original plan SHA-256: matches expected value.
- ZIP integrity and SHA-256: to be checked after archive packaging.

## Not run

- `:app:compileDebugKotlin`, `:app:lintDebug`, `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest`, APK assembly.
- Full Android runtime execution of `QuestionPackCodec.preview` / Room import transaction.
- Emulator, device import, multipart Study UI verification, Numerical Practice regeneration after local verification, TalkBack.

Reason: no Gradle executable, no Gradle wrapper, no Android SDK/ADB are present; JDK 21 only. Do not infer Android compilation or JUnit success from static checks or the standalone pure-Kotlin engine smoke.

## Expected device regression result

For `samples/studyforge-batch41-regression-suite.sfq.json`: 17 entries; 10 intended-valid; 1 duplicate; 4 invalid; 1 unsupported Image Occlusion; 1 unsupported content block. This is the fixture's expected classification after the regex fix, not yet an observed post-fix Android result.

After import, all questions are Draft. The numerical template must be reviewed and marked Verified in its editor before appearing in Numerical Practice. In normal Study, a Multipart card should show both part prompts and, after reveal, both part answers and explanations. Exam should continue to grade each part separately.

## Protected invariants

- app version 2.1.24 / versionCode 28
- Room schema 16 / backup schema 15
- package identity, signing identity, migrations and FSRS/scheduling unchanged
- original `StudyForge_Plan.txt` unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`)
- V4 remains planning-only

V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_20_COLLECTION_DELETE_LINK_ATOMICITY.md`

# V3.2 Batch 41.20 — Collection-delete membership-link atomicity

Date: 2026-12-09

## Scope

Extends the saved-session collection-deletion reliability work to the `question_collection` membership table. The important failure window is after Room's foreign-key cascade has already removed membership rows but before the surrounding transaction commits.

## Changes

- Extended `deletingCollectionClearsOnlyMatchingSavedSessionReferencesAcrossModesAfterRoomReopen` with real question/collection membership links. After a successful delete and Room reopen, only the link to the retained collection remains; links to the deleted collection are gone.
- Strengthened `failedCollectionDeletionTransactionRollsBackSavedSessionCleanupAfterRoomReopen` to delete the collection inside the transaction before injecting failure. This exercises the actual foreign-key cascade, not merely a failure before deletion.
- After closing and reopening Room, the rollback test verifies the complete saved Forgotten preset, collection row, and cascade-deleted membership link are all restored.
- Added `tools/verify_v32_collection_delete_link_atomicity.py` (13 static contract checks) and registered it in Android CI.
- Updated the existing rollback verifier to assert the post-delete failure point and link restoration.

## Verification

- Collection-delete link atomicity verifier: 13/13.
- Updated collection-delete rollback verifier: 11/11.
- Collection-delete scope verifier: 12/12.
- Python compileall and ZIP integrity: pending final packaging.
- Android Room instrumentation, Kotlin/Compose compilation, lint, JUnit, APK assembly and emulator execution were not run locally; GitHub Actions remains the runtime gate.

## Preserved invariants

No production Kotlin, Room schema, migrations, backup schema, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior or UI behavior changed. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, 3,000 ms required-payload timeout, full-width overlay navigation and the original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

User phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_21_ATOMIC_COLLECTION_DELETE_OPERATION.md`

# V3.2 Batch 41.21 — Atomic, retry-safe collection deletion

Date: 2026-12-09

## Scope

Consolidates collection deletion into one Room DAO transaction and verifies that duplicate callbacks/retries or stale requests for an absent collection do not disturb unrelated saved-session filters or collection membership links.

## Changes

- Added `StudyDao.deleteCollectionAndDetachSavedSessions(collectionId)` as a `@Transaction` operation. It clears only saved-session references to the requested collection and then deletes that collection; the existing foreign-key cascade removes only its question membership links.
- Updated the Collections UI to call the single DAO operation instead of reproducing the two-step transaction inline.
- Updated the successful cross-mode collection deletion regression to exercise the same DAO operation used by production UI.
- Added `collectionDeletionOperationIsIdempotentAndPreservesUnrelatedSessionsAfterRoomReopen`: it invokes deletion twice, invokes it again with an unknown ID, reopens Room, and verifies the affected session is detached while retained and unrestricted session filters and the retained membership link remain unchanged.
- Preserved the existing post-cascade injected-failure regression, which continues to prove the enclosing transaction rolls back saved-session cleanup, the collection row, and its membership link together.
- Added `tools/verify_v32_collection_delete_operation.py` (14 static checks) to Android CI and updated the earlier membership-link verifier for the centralized DAO operation.

## Verification

- New atomic-operation verifier: 14/14.
- Collection-delete membership-link verifier: 13/13 (after updating its production-path contract).
- Saved-session collection-delete rollback verifier: 11/11.
- Additional focused source checks and Python compileall are recorded in `BUILD_BATCH41_21_VERIFICATION_REPORT.md`.
- Android Kotlin/Room compilation, Room instrumentation, lint, JUnit and APK assembly are not claimed locally; GitHub Actions remains the runtime gate.

## Preserved invariants

No schema or migration changes. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and the original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

User phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_22_SAVED_SESSION_COLLECTION_RESTORE.md`

# V3.2 Batch 41.22 — saved-session collection restore reconciliation

Date: 2026-12-09

## Scope

This batch hardens backup restoration of saved study-session collection filters. Collection identity is based on the stable collection ID, never the display name. A collection that has merely been renamed keeps the same ID, so its saved-session restriction remains valid after restore. If a backup refers to a collection ID that is not present after collection import, only that preset's `collectionId` is cleared; the session remains available as an unrestricted session and every other filter, mode, timestamp and question limit is preserved.

## Implementation

- Added `StudySessionCollectionRules.reconcile` as the shared pure domain rule.
- Updated backup import to invoke the rule after imported collections have been upserted and their IDs can be read from Room.
- Kept backup export's existing `collectionId` field and backup schema 15 unchanged.
- Added JVM unit tests for stable-ID/rename compatibility, orphan-reference recovery, no name-based matching and idempotency.
- Added `tools/verify_v32_saved_session_collection_restore.py` (13 checks) to Android CI.

## Verification

- Saved-session collection restore verifier: 13/13.
- Atomic collection-delete operation verifier: 14/14.
- Collection-delete membership-link atomicity verifier: 13/13.
- Collection-delete rollback verifier: 11/11.
- Collection-delete scope verifier: 12/12.
- Forgotten deleted-collection recovery verifier: 10/10.
- Forgotten saved-session filter round-trip verifier: 10/10.
- Python `compileall` for `tools/`: passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Limitations

OpenJDK 21.0.12.1 is available; the project specifies JDK 17. Global Gradle, Gradle Wrapper, Android SDK tools and ADB are unavailable. Kotlin/JVM JUnit, Android/KSP compilation, Room instrumentation, lint, APK assembly, emulator and device checks were not run locally. GitHub Actions remains the required build/runtime gate. No phone testing was performed.

## Preserved constraints

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum are preserved. User testing remains deferred until V3.10. Study Log routine development remains closed unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_24_BACKUP_COLLECTION_LINK_INTEGRITY.md`

# V3.2 Batch 41.24 — Backup collection membership-link integrity

Date: 2026-12-09  
Source baseline: cumulative Batch 41.23 project.

## Changes

- Added `BackupCollectionLinkRules` to validate collection membership links against the merged database state during backup import.
- Rejects blank question IDs, blank collection IDs, links to questions that do not exist after the incoming questions have been merged, and links to collections that do not exist after collection upsert.
- Validation runs inside the existing `database.withTransaction` after question and collection upserts. Any invalid reference raises a clear import error and rolls back the entire transaction, including those earlier upserts.
- This intentionally permits links to either records supplied by the backup or records already present on the device; it does not incorrectly assume every link target must be included in the archive.
- Duplicate `(questionId, collectionId)` links are deduplicated in first-seen order before insertion.
- Added four JVM unit tests and `tools/verify_v32_backup_collection_link_integrity.py` (15 checks) to Android CI.
- Updated the older Forgotten backup round-trip source verifier to assert the current shared stable-ID reconciliation rule introduced in Batch 41.22; its previous string assertion described an obsolete inline implementation.

## Focused static verification

| Check | Result |
|---|---:|
| Backup collection membership-link integrity | 15/15 |
| Backup collection identity | 10/10 |
| Saved-session collection restore | 13/13 |
| Atomic collection-delete operation | 14/14 |
| Collection-delete membership-link atomicity | 13/13 |
| Collection-delete rollback | 11/11 |
| Collection-delete scope | 12/12 |
| Forgotten deleted-collection recovery | 10/10 |
| Saved Forgotten-session filter round-trip | 10/10 |
| Forgotten backup round-trip | 10/10 |
| Python compileall (`tools/`) | Passed |

The protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Environment and limitations

OpenJDK 21.0.12.1 is available; the project specifies JDK 17. No Gradle executable, Gradle Wrapper, Android SDK tools or ADB are available. JVM unit tests were added but not executed locally. Kotlin/Compose compilation, Android/KSP compilation, Room instrumentation, lint, APK assembly, emulator and physical-device checks were not run. GitHub Actions remains the runtime gate. No phone testing was performed. A broad run of every `verify_v32*.py` script exceeded the available command time; all focused checks listed above completed successfully.

## Protected invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum remain unchanged. Personal testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_25_BACKUP_REVIEW_HISTORY_INTEGRITY.md`

# V3.2 Batch 41.25 — Backup review-history integrity

This batch hardens backup restore for `review_logs` records. Review history is tied to questions by a Room foreign key, so the importer now validates the merged question set before inserting imported review logs.

The validator rejects blank log/question IDs, duplicate IDs within the archive, missing question references, and an imported ID that already belongs to a different question on the device. Re-importing the same logical log for the same question remains valid. Validation runs inside the existing Room transaction, so a failure rolls back earlier writes from the same backup import.

No database or backup schema changes were made. Five JVM test cases and a 16-check CI source verifier were added. See `BUILD_BATCH41_25_VERIFICATION_REPORT.md` for exact verification results and environment limitations.

---

### Original file: `V3.2_BATCH_41_26_BACKUP_EXAM_ATTEMPT_IDENTITY.md`

# V3.2 Batch 41.26 — Backup exam-attempt identity protection

Date: 2026-12-09

## Change

Added `BackupExamAttemptRules` to protect historical exam-attempt identity during backup merge. It rejects blank IDs, duplicate incoming attempt IDs, and reuse of an existing attempt ID with a different `startedAt` identity. Re-importing the same logical attempt (same ID and original start timestamp) remains valid.

The rule runs inside the existing Room import transaction immediately before `upsertExamAttempts`. It reads existing attempt IDs and their original start timestamps from Room. Any identity conflict throws a clear backup-integrity error and rolls back all earlier writes in that transaction.

Exam attempt snapshots remain self-contained historical records. Their embedded question IDs are deliberately not required to exist in the current library, because a question may have been deleted after an exam was taken. Existing JSON structure/score validation remains unchanged. No scheduler, FSRS, review-history, database schema, backup schema, migration, or app-version behavior changed.

## Coverage

Added five JVM tests for new/re-imported records, blank IDs, duplicate IDs, identity conflicts, and self-contained historical snapshots. Added `tools/verify_v32_backup_exam_attempt_integrity.py` (15 static source-contract checks) to Android CI.

Focused checks completed:

- Exam-attempt identity: 15/15
- Review-history identity: 16/16
- Collection membership-link integrity: 15/15
- Collection identity: 10/10
- Saved-session collection restore: 13/13
- Backup round-trip acceptance: 13/13
- Forgotten backup round-trip: 10/10
- `python3 -m compileall -q tools`: passed

Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Environment limitations

Only OpenJDK 21 is available; this project specifies JDK 17. Gradle/Wrapper and Android SDK/ADB are unavailable. JVM JUnit tests were added but not executed locally. Android/KSP compilation, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. GitHub Actions remains the runtime gate. User device testing remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_27_BACKUP_QUESTION_VERSION_IDENTITY.md`

# V3.2 Batch 41.27 — Backup question-version identity and idempotency

## Changes

- Added `BackupQuestionVersionRules` to validate imported version identities against the existing Room history inside the backup transaction.
- Rejects blank IDs/question IDs, invalid version numbers, duplicate incoming IDs and duplicate incoming `(questionId, versionNumber)` slots.
- Prevents an existing stable version ID from being reassigned to another question/slot or silently overwriting different historical snapshot content.
- Exact repeat imports are skipped, both when the stable ID matches and when the same question/version slot already contains the exact same snapshot under a different ID.
- If a slot is already occupied by different historical content, the existing collision-reconciliation behavior is retained: the incoming version receives a fresh ID and next available version number rather than overwriting history.
- Validation errors abort the existing Room transaction, rolling back earlier backup writes.
- Added five JVM tests and `tools/verify_v32_backup_question_version_integrity.py` (21 source-contract checks), registered in Android CI.

## Compatibility and invariants

No Room or backup schema change. App remains 2.1.24/code 28, Room 17, backup schema 15. No migrations, FSRS/scheduling, package/signing, offline-first, timeout, retry/cancellation, navigation or Study Log behavior changed. Original `StudyForge_Plan.txt` checksum must remain `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification limits

The source verifier and focused backup-integrity verifiers are run locally. JVM tests are added but not executed locally. The environment has OpenJDK 21 only, while the project specifies JDK 17; Gradle/Wrapper and Android SDK/ADB are unavailable. Android/KSP compilation, Room instrumentation, lint, APK assembly, emulator and physical-device checks remain for GitHub Actions / consolidated V3.10 acceptance. User phone testing remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_28_BACKUP_QUESTION_VERSION_EDGE_CASES.md`

# V3.2 Batch 41.28 — Backup question-version identity edge-case coverage

## Changes
- Expanded `BackupQuestionVersionRulesTest` with five focused regressions:
  - blank question IDs and zero/negative version numbers are rejected with exact diagnostics;
  - duplicate `(questionId, versionNumber)` slots are rejected even when incoming IDs differ;
  - a stable ID cannot be moved to a different version number;
  - a same-slot record with different snapshot content is not classified as an exact repeat;
  - exact same-slot/same-snapshot imports are detected when surrounded by unrelated historical versions.
- Expanded `tools/verify_v32_backup_question_version_integrity.py` from 21 to 26 source-contract checks. The verifier was already registered in Android CI, so no workflow change was needed.
- No production Kotlin, database schema, backup schema, migration, or user-visible behavior changed.

## Verification
- Question-version integrity verifier: 26/26.
- Exam-attempt identity verifier: 15/15.
- Review-history integrity verifier: 16/16.
- Collection membership-link integrity verifier: 15/15.
- Collection identity verifier: 10/10.
- Backup round-trip acceptance verifier: 13/13.
- Forgotten backup round-trip verifier: 10/10.
- Python `compileall` passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification limits
The five additional JVM test cases were added but not executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator and physical-device checks were not run. The supplied environment lacks the project JDK 17, Gradle/Wrapper and Android SDK/ADB; GitHub Actions remains the runtime gate. Personal phone testing remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_29_BACKUP_QUESTION_VERSION_TRANSACTION_ATOMICITY.md`

# V3.2 Batch 41.29 — Backup question-version conflict transaction atomicity

## Changes
- Added `backupQuestionVersionConflictRollsBackEarlierQuestionUpsertsAcrossRoomReopen` to `StudyDatabaseRuntimeTest`.
- The Room runtime regression seeds an existing question-version row, begins a backup-like Room transaction, writes an additional question, then attempts to reuse the stable version ID with altered historical snapshot content.
- The test routes the conflict through `BackupQuestionVersionRules.validate`, aborts the transaction, closes and reopens Room, and verifies that the earlier question write was rolled back while the original question and version history remain unchanged.
- Added `tools/verify_v32_backup_question_version_transaction.py` with 12 source-contract checks and registered it in Android CI.
- No production Kotlin, Room schema, migration, backup schema, FSRS/scheduling, package identity, or UI behavior changed.

## Verification
- Question-version identity/edge cases: 26/26.
- Question-version transaction atomicity: 12/12.
- Exam-attempt identity: 15/15.
- Review-history integrity: 16/16.
- Collection membership-link integrity: 15/15.
- Collection identity: 10/10.
- Backup round-trip acceptance: 13/13.
- Forgotten backup round-trip: 10/10.
- Total focused static checks: 117/117.
- Python `compileall` passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification limits
The new Room instrumentation regression was added but not executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator and physical-device checks were not run locally because the environment lacks the project JDK 17, Gradle/Wrapper and Android SDK/ADB. GitHub Actions remains the runtime gate. Personal phone testing remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_2_QUESTION_FORMAT_ROUTING.md`

# V3.2 Batch 41.2 — Typed question-format routing

Date: 2026-12-01

## Objective

Stop treating every question record as if it were an ordinary flashcard. The stored `QuestionEntity.type` is now resolved through one central format registry. The registry declares the canonical type, processor identity, destination, Question Pack v1 eligibility and Exam eligibility.

## Implemented

- Added `QuestionFormatRegistry` as the source of truth for the currently supported question formats.
- Registered explicit processing identities for Flashcard, MCQ, True/False, Multi-select, Cloze, Matching, Ordering, Multipart, Derivation, Numerical and Image Occlusion.
- Numerical routes to `NUMERICAL_PRACTICE`; the normal Review/Due/All/Practice/Topic/Weakest/Ordered queues exclude it in their Room query.
- Exam has a separate registry-backed eligibility list. Numerical remains available to Exam only through its existing verified-template Exam processor.
- Hydrated queue cards are checked against the registry again, protecting against stale saved queue IDs. Exam also retains the existing multipart-child exception.
- `NUMERICAL_TEMPLATE` content blocks are explicitly suppressed from the generic rich-text renderer, so serialized template JSON cannot appear as card text.
- Numerical Practice now loads both Draft and Verified numerical templates. `Needs review` shows imported Drafts, their equation and variables, and the local verification instructions. Only Verified templates enter the generated-value practice queue and grading path.
- Question Pack v1 supported types now derive from the registry. Image Occlusion remains registered for its existing renderer but is explicitly excluded from Question Pack v1.
- Added unit and Room instrumentation regression coverage for routing and Draft catalogue visibility.
- Added `verify_v32_question_format_routing.py` to the Android CI source-verification step.

## Future question-format addition contract

A new format must not be added by adding only a type string. Before it is accepted in authoring/import, its implementation must provide:

1. A canonical registry definition and a unique processor identity.
2. A destination (`STANDARD_REVIEW` or a dedicated feature queue/screen) and explicit Exam eligibility.
3. Authoring/editor controls and format-specific validation.
4. A typed content codec/schema where required; never put opaque structured JSON in a generic text block.
5. A dedicated renderer and answer/input controls appropriate to the format.
6. A grading/evaluation processor and feedback behavior appropriate to the format.
7. Question Pack encode/decode/preview validation and a compatibility policy, if the format is pack-importable.
8. Backup, version-snapshot, restore, analytics and search/filter preservation where applicable.
9. Unit tests, Room runtime tests, accessibility checks and a CI source verifier.

Unknown or unregistered types remain rejected by Question Pack v1. A type with no processor/destination must not be routed into generic Review by fallback.

## Compatibility and invariants

- No Room schema or migration change.
- No backup schema or backup importer change.
- App version remains 2.1.24 / version code 28.
- FSRS scheduling and review-history semantics remain unchanged. Numerical Practice continues not to create FSRS reviews.
- Existing Image Occlusion, Multipart, Derivation and Exam processing paths remain registered; Exam retains its separate eligibility rules.
- Original `StudyForge_Plan.txt` remains unchanged.
- V4 remains planning-only.

## Verification

- New routing source verifier: 15/15 passed.
- Question Pack verifier: 27/27 passed.
- Numerical integration verifier: 10/10 passed.
- Numerical Practice verifier: 15/15 passed.
- Study numerical/Exam flow verifier: 11/11 passed.
- Accessibility Study/Practice verifier: 16/16 passed.
- Room instrumentation test added but not executed in this environment.
- Android Gradle compile, lint, JUnit, Room instrumentation and APK/device verification remain pending because Gradle/Gradle wrapper and Android SDK/ADB are unavailable here. `kotlinc` can validate the standalone registry only; it cannot compile Android/Compose/Room sources.

---

### Original file: `V3.2_BATCH_41_30_BACKUP_QUESTION_VERSION_IDEMPOTENT_RESTORE.md`

# V3.2 Batch 41.30 — Idempotent question-version backup restore

## Changes
- Added `backupQuestionVersionExactRepeatDoesNotDuplicateHistoryAcrossRoomReopen` to `StudyDatabaseRuntimeTest`.
- The Room regression seeds a question and historical version, then imports a backup copy with a different row ID but the same question ID, version number, and snapshot content.
- It runs the same validation/idempotency decision used by backup restore inside a Room transaction, closes and reopens Room, and verifies the question and exactly one original version row remain.
- Added `tools/verify_v32_backup_question_version_idempotent_restore.py` (11 source-contract checks) to Android CI.
- No production Kotlin, Room schema, migration, backup schema, FSRS/scheduling, package identity, or UI behavior changed.

## Verification
- Idempotent restore source-contract checks: 11/11.
- Previous Batch 41.29 focused checks remain in the cumulative project; they were not all rerun as part of this batch.
- Python compileall and ZIP integrity checked for this delivery.
- Original `StudyForge_Plan.txt` SHA-256 is checked against the handoff's protected value.

## Verification limits
The new Room instrumentation regression was added but not executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator and physical-device checks remain pending GitHub Actions. Personal phone testing remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_31_DETERMINISTIC_BACKUP_QUESTION_VERSION_RESTORE_ORDER.md`

# V3.2 Batch 41.31 — Deterministic backup question-version restore order

## Changes
- Added `BackupQuestionVersionRules.orderedForRestore`, sorting imported history by question ID, ascending version number, saved timestamp, and stable row ID.
- Updated production backup restore to process imported question versions through the shared ordering helper before resolving version-number collisions.
- Added JVM coverage for shuffled multi-question payloads and deterministic saved-time/ID tie breakers.
- Added a Room close/reopen regression that imports versions in deliberately scrambled order while a local version-number collision exists; it verifies remapped versions preserve the original historical sequence.
- Added `tools/verify_v32_backup_question_version_restore_order.py` (13 source-contract checks) to Android CI.

## Verification
- Restore-order source-contract verifier: 13/13.
- Previous idempotent-restore verifier: 11/11.
- Previous transaction verifier: 12/12.
- Python `compileall` passed for `tools/`.
- Protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- ZIP integrity checked after packaging.

## Verification limits
The Android/JVM unit tests and Room instrumentation regression were not executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device checks remain pending GitHub Actions. Phone testing remains deferred until V3.10.

## Compatibility
No Room schema, migration, backup schema, app/package/signing identity, FSRS/scheduling, offline-first, retry/cancellation, or UI behavior changes. Preserve app 2.1.24/code 28, Room schema 17, and backup schema 15.

---

### Original file: `V3.2_BATCH_41_32_BACKUP_QUESTION_VERSION_COLLISION_REMAP.md`

# V3.2 Batch 41.32 — Append-only question-version collision remapping

## Changes
- Added `BackupQuestionVersionRules.nextAvailableVersionNumber`, which computes the next version from the highest existing version for the same question (including histories with gaps).
- Updated production backup restore to keep a transaction-local, growing view of question-version history while processing the deterministic order introduced in Batch 41.31.
- Exact-repeat checks and occupied-slot checks now use that growing view, so versions restored earlier in the same import are visible to later decisions.
- Collision remapping now appends after the current highest version and assigns a fresh row ID, without performing per-row DAO lookups for the current version slot and next number.
- Added JVM tests for gaps, per-question maxima, empty history, and successive remaps.
- Added `tools/verify_v32_backup_question_version_collision_remap.py` (12 source-contract checks) to Android CI.
- Updated the existing idempotency and identity verifiers to assert against the growing restore history.

## Verification
- Collision-remap source-contract verifier: 12/12.
- Restore-order verifier: 13/13.
- Idempotent-restore verifier: 11/11.
- Transaction-atomicity verifier: 12/12.
- Question-version integrity verifier: 26/26.
- Python `compileall` passed for `tools/`.
- Protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- ZIP integrity checked after packaging.

## Verification limits
The newly added JVM tests and existing Room instrumentation tests were not executed locally. Android/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device checks remain pending GitHub Actions. GitHub Actions remains the runtime gate. User phone testing remains deferred until V3.10.

## Compatibility
No Room schema, migration, backup schema, app/package/signing identity, FSRS/scheduling, offline-first, retry/cancellation, or UI behavior changes. Preserve app 2.1.24/code 28, Room schema 17, and backup schema 15.

---

### Original file: `V3.2_BATCH_41_33_MEGA_BATCH1_INTERRUPTED_BACKUP_RESTORE_RECOVERY.md`

# V3.2 Batch 41.33 — Mega Batch 1: interrupted backup restore recovery

## Scope
This is the first implementation slice of the consolidated V3 completion plan. It strengthens the all-or-nothing recovery contract for backup imports without changing backup format or database schema.

## Changes
- Added `interruptedLateBackupRestoreRollsBackEveryImportedRecordAcrossRoomReopen` to `StudyDatabaseRuntimeTest`.
- The Room runtime regression writes a representative late-stage restore across questions, collections, membership links, review history, exam history, question-version history, saved sessions, and settings, then injects an interruption after the final write.
- The test closes and reopens the database and verifies that none of the imported records survived, while pre-existing question, review history, and settings remain unchanged.
- This exercises SQLite/Room transaction rollback semantics for a late restore failure. It is not a process-kill test; Android runtime execution remains pending CI.
- Added `tools/verify_v32_backup_interrupted_restore.py` with 15 source-contract checks and registered it in Android CI.
- Added `repeatedBackupRestoreKeepsMergedHistoryAndRelationshipsIdempotentAcrossRoomReopen`, which applies a representative multi-record backup twice and verifies that question, collection, link, review, exam, version, saved-session, and settings records remain singular after Room is reopened.
- Added `tools/verify_v32_backup_repeated_restore_idempotency.py` with 15 source-contract checks and registered it in Android CI.
- Repaired the legacy `verify_v32_backup_question_version_identity.py` contract so it matches the current immutable-ID, growing-history, append-only collision-remapping implementation; registered it in Android CI.

## Verification
- Interrupted-restore source-contract verifier: 15/15.
- Question-version identity source-contract verifier: 22/22.
- All 15 focused backup/forgotten-backup verifier scripts: 192/192 checks passed.
- Python `compileall` for `tools/`: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- ZIP integrity checked after packaging.

## Verification limits
The new Room instrumentation test and JVM tests were not executed locally. Android/KSP compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device checks remain pending GitHub Actions. Do not request phone testing before V3.10. Continue using the user's milestone testing cadence; do not run expensive build/test jobs on every patch.

## Compatibility
No app version, package/signing identity, Room schema, migration, backup schema, FSRS/scheduling, offline-first, retry/cancellation, timeout, or UI behavior changes. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, and the 3,000 ms required-payload timeout.

---

### Original file: `V3.2_BATCH_41_34_MEGA_BATCH1_LEGACY_BACKUP_COMPATIBILITY_AUDIT.md`

# V3.2 Batch 41.34 — Mega Batch 1: legacy backup compatibility audit

## Scope
Audit the complete backup schema compatibility boundary without changing the backup schema, Room schema, migration graph, scheduler behavior, or stored-data semantics.

## Findings and changes
- Confirmed the production importer accepts backup schema versions 1 through 15 and current exports remain schema 15.
- Added `tools/verify_backup_schema_compatibility_matrix.py` with 30 source-contract checks covering the historical feature gates and preservation rules at schema boundaries 1–15.
- Repaired the schema-10, schema-12, and schema-13 verifier scripts. They previously asserted that the current example backup must still be schema 10/12/13, although the current format is schema 15. They now verify that the historical features introduced at those boundaries remain supported by the current schema-15 app.
- Corrected the schema-10 verifier's Room metadata expectation: the backup feature was introduced at Room migration 9→10, while the current Room database is schema 17.
- Registered the compatibility matrix and repaired historical verifiers in Android CI.
- No production Kotlin behavior was changed; this batch closes a CI coverage gap and makes historical backup compatibility checks match the current format.

## Verification
- Compatibility matrix: 30/30.
- Schema 10, 12, 13, and 15 focused verifiers: passed.
- Interrupted restore, repeated restore, question-version identity, restore ordering, collision remapping, transaction atomicity, idempotency, advanced integrity, and round-trip acceptance verifiers: passed.
- All 32 backup/migration verifier scripts: passed.
- Python compileall for `tools/`: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification limits
These are source-contract/static checks. Android/KSP compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device checks were not run for this batch and remain CI/runtime gates. No phone testing is requested before V3.10.

## Compatibility
App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, and the 3,000 ms required-payload timeout remain unchanged.

---

### Original file: `V3.2_BATCH_41_35_MEGA_BATCH1_CROSS_RECORD_BACKUP_CONSISTENCY.md`

# V3.2 Batch 41.35 — Mega Batch 1: cross-record backup consistency

## Scope
Continue the backup/data-integrity mega batch by hardening identity consistency for imported saved-filter and study-session presets. Preserve backup schema 15, Room schema 17, existing merge semantics, collection-link behavior, review history, exam snapshots, and question-version restore behavior.

## Finding and change
- Backup restore previously accepted duplicate IDs within the incoming saved-filter preset array and study-session preset array. Because both collections are restored with Room upserts, duplicate IDs made the final stored record depend on payload order and could silently replace one preset with another.
- Added `BackupPresetIdentityRules` to reject duplicate preset identities before the restore transaction starts.
- Added focused JVM regression tests for duplicate saved-filter IDs, duplicate study-session IDs, blank IDs, and valid distinct identities.
- Wired the new rule into the backup importer and registered `tools/verify_backup_cross_record_consistency.py` in Android CI.
- Added static assertions that existing collection-link, review-log, exam-attempt, and question-version validation remains in its established restore ordering.
- No backup or Room schema changes; no production data migration; no scheduler/FSRS behavior changes.

## Verification
- New cross-record source-contract verifier: 14/14.
- All 8 `verify_backup*.py` scripts executed; all completed successfully. The media verifier explicitly reports that it is a source-contract check, not runtime backup execution.
- Python `compileall` for `tools/`: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification limits
Kotlin compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device checks were not run for this batch. Static source-contract checks do not substitute for runtime verification. Phone testing remains deferred until V3.10.

## Compatibility
App 2.1.24/code 28, Room schema 17, backup schema 15, migration graph, package/signing identity, offline-first behavior, FSRS/scheduling, retry/cancellation behavior, and the 3,000 ms required-payload timeout remain unchanged.

---

### Original file: `V3.2_BATCH_41_36_MEGA_BATCH1_PRESET_COLLECTION_REFERENCES.md`

# V3.2 Batch 41.36 — Mega Batch 1: preset collection-reference consistency

## Scope
Continue backup/restore data-integrity work after Batch 41.35's preset identity checks. This batch covers the cross-record relationship between saved presets and collections without changing backup schema, Room schema, migrations, or merge semantics.

## Finding and change
- Saved-filter presets and study-session presets each persist a collection ID, but their restore paths previously used separate reconciliation implementations.
- Added `BackupPresetCollectionRules` as the shared restore boundary. Both preset types are reconciled against the collection IDs available after incoming collections have been upserted, including collections already on the device.
- References to incoming or pre-existing collections remain valid. Dangling saved-filter references become `null` (unscoped); dangling study-session references become the established empty collection ID (All collections).
- All other preset criteria and metadata are preserved when a dangling reference is cleared.
- Added six JVM regression tests and `tools/verify_backup_preset_collection_reconciliation.py` (13 checks), registered in Android CI.
- No backup/Room schema change, migration change, FSRS/scheduling change, or version/signing change.

## Verification
- Preset collection-reference verifier: 13/13.
- Existing preset identity verifier: 14/14.
- Existing saved-session collection restore verifier was updated for the shared rule and passes: 13/13.
- Additional focused backup checks: collection identity 10/10, collection-link integrity 15/15, advanced integrity 12/12, backup round-trip acceptance 13/13.
- Backup schema compatibility matrix: 30/30.
- Python `compileall` for `tools/`: passed.
- A broad attempt to execute every backup verifier was interrupted by the execution time limit; no complete-suite pass is claimed.
- Protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification limits
Kotlin compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device checks were not run. Static source-contract checks do not substitute for runtime verification. The current environment lacks Gradle/Wrapper and Android SDK tooling. GitHub Actions remains the Android verification gate; phone testing remains deferred until V3.10.

## Compatibility
App 2.1.24/code 28, Room schema 17, backup schema 15, migration graph, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, and full-width overlay navigation remain unchanged.

## Next work
Continue Mega Batch 1 with concrete legacy fixture/round-trip and restore edge-case coverage. Do not duplicate preset identity or collection-reference reconciliation. Keep schema evolution deliberate and avoid expensive Android build/test jobs on every small patch. Then proceed through Mega Batch 2 scalability, Mega Batch 3 numerical engine, Mega Batch 4 advanced learning integration, and Mega Batch 5 release readiness; preserve V3.5/V3.9 checkpoints and final V3.10 acceptance.

---

### Original file: `V3.2_BATCH_41_37_LEGACY_BACKUP_FIXTURE_MATRIX.md`

# StudyForge V3.2 Batch 41.37 — Legacy backup fixture matrix

## Scope
Added representative schema 1, 5, 9, 11, and 14 backup fixtures and a CI verifier that checks their historical shape against the current importer compatibility contract.

## Coverage
- Schema 1 baseline question import with minimal historical fields.
- Schema 5 scheduling and learning-step values.
- Schema 9 FSRS fields plus collection membership relationships.
- Schema 11 fixture deliberately excludes exam-attempt and question-version arrays introduced by later schemas.
- Schema 14 provenance fields while schema-15 saved-filter date bounds remain absent.
- Importer guards for supported schema range, preservation of newer local state during older imports, and optional historical arrays.

## Verification
The fixture verifier is registered in the Android APK workflow. It validates representative fixture shape and source-level importer contracts; it is not a runtime import/export round-trip and does not replace Android/JUnit/Room tests.

No app behavior, backup schema, Room schema, migration, package identity, signing identity, or release version changed.

---

### Original file: `V3.2_BATCH_41_38_LEGACY_BACKUP_ROUND_TRIP.md`

# StudyForge V3.2 Batch 41.38 — Legacy backup round-trip coverage

## Scope
Extended the schema 1/5/9/11/14 legacy fixture matrix with a deterministic import-to-current-export-to-reimport compatibility harness. The harness exercises stable question identity, schema-15 export-envelope upgrade, repeated modern re-import idempotency, collection membership, exam-attempt preservation, and historical device-state merge boundaries.

## Historical merge boundaries covered
- Before schema 3: existing FSRS stability and difficulty are retained for matching device questions.
- Before schema 4: existing difficulty classification and exam assignment are retained.
- Before schema 5: existing learning-step index is retained.
- Before schema 13: existing question provenance is retained.
- Before schema 14: existing saved-filter provenance is retained.
- Before schema 15: existing saved-filter date bounds are retained.
- Schema 14 imports its introduced preset provenance while preserving date bounds not yet represented by that schema.

## Verification
`tools/verify_legacy_backup_round_trip.py`: 66/66 checks passed. The verifier is registered in `.github/workflows/android-apk.yml`.

This is a fixture-level deterministic compatibility harness bound to source contracts. It is not a live Room/database runtime round-trip and does not replace Android/JUnit/instrumentation/device testing.

No app behavior, Room schema 17, backup schema 15, migrations, FSRS algorithm, package/signing identity, or release version changed.

---

### Original file: `V3.2_BATCH_41_39_OPTIONAL_BACKUP_ROW_RECOVERY.md`

# StudyForge V3.2 Batch 41.39 — Optional Backup Row Recovery

## Scope
Harden backup restore against malformed rows inside optional historical arrays without weakening validation for required question data or relationship integrity.

## Changes
- Optional archive arrays for collections, collection links, review logs, tags, saved-filter presets, content blocks, question parts, study-session presets, exam attempts, and question versions now ignore null/primitive array entries via `optJSONObject(i) ?: continue`.
- Missing or wrong-typed optional arrays continue to behave as absent arrays.
- Object rows with missing required identifiers/references still fail during pre-transaction parsing; they are not silently repaired.
- Question rows remain strict. Invalid cross-record references are still validated inside the Room transaction against the merged device + imported identity sets. A validation/database failure therefore rolls back the transaction rather than leaving a partial restore.
- Added a 54-check source-contract verifier and registered it in Android CI.

## Safety boundaries
No schema, migration, app version, backup version, FSRS, scheduling, package/signing, or device-data merge behavior changed. Existing questions are still merged by ID; legacy FSRS and metadata preservation boundaries remain intact.

## Verification
The new verifier checks the parser guards, strict core-row behavior, validation order, merged-reference checks, transaction boundary, and preservation of existing device state. It is a static source-contract test, not an Android/Room runtime test.

---

### Original file: `V3.2_BATCH_41_3_NUMERICAL_TEMPLATE_LIFECYCLE_FIX.md`

# V3.2 Batch 41.3 — Numerical template lifecycle and Exam generation fix (2026-12-03)

## Device evidence

The user tested the Batch 41.2.3 APK and reported three connected failures:

1. Imported Numerical questions appeared under `Needs review`, but tapping a Draft item did nothing.
2. After editing/marking the template Verified in Library and saving, the question disappeared from Numerical Practice.
3. Exam still admitted the Numerical question as a generic card: the prompt showed literal `{distance}` / `{time}` placeholders and the result showed the placeholder answer text (`Generated from the numerical template`) instead of a generated numeric answer. The user also reported incorrect generated values.

## Root causes

- `QuestionAuthoringRules.normalizeBlocks()` uppercased all rich-content block kinds. A Numerical template written as `numerical_template` was therefore persisted as `NUMERICAL_TEMPLATE` after a Library save.
- The Numerical template decoder, Question Pack Draft conversion and Library editor had case-sensitive lookups. The SQL catalogue already compared block kinds without case sensitivity, so it could return the question row while the Kotlin codec rejected the template. Numerical Practice silently dropped the failed decode; Exam's prior broad Numerical eligibility check could still allow the generic question to reach the Exam UI.
- Draft review cards were informational but not tappable, leaving no direct path to the template editor from the Numerical Practice review lane.
- Exam generation used one initial seed for constrained variables and generated MCQ options independently. A constraint-rejected seed or MCQ option collision could leave a question unusable or create inconsistent prompt/choice/grading paths.

## Changes

- Numerical template block detection is now case-insensitive for legacy uppercase records. Library normalization writes the canonical `numerical_template` kind and preserves the numerical payload limit (65,536 characters) instead of truncating it at the generic 20,000-character block limit.
- Repository duplicate detection, Library editor load/update, and Question Pack parsing/Draft conversion all recognize the block kind without case sensitivity.
- Numerical editor save validation now requires exactly one valid structured Numerical template block for a Numerical question; malformed/missing structured data is not silently saved as a normal card.
- Draft cards in `Needs review` are clickable and open that exact question in the Library editor. After saving a Verified template, it is loaded into Numerical Practice's `Practice` lane on refresh.
- Exam admission requires a decodable `VERIFIED` template that can generate an attempt. Draft, malformed, absent and non-generatable templates are excluded from the Exam pool rather than rendered using raw placeholders.
- Exam uses bounded deterministic seed retries (up to 64 candidates). A new `generateExamAttempt()` returns one coherent attempt: the generated prompt, answer and any MCQ options share the same actual seed. If a numeric variant is valid but a multiple-choice set cannot be formed after retries, Exam falls back to numeric text entry rather than displaying a broken question. Normal numerical variant generation retains its separate deterministic retry path.
- Exam result snapshots retain the actual selected attempt seed. Tests cover legacy uppercase blocks, canonical persistence, payload sizes, Draft eligibility, deterministic constraint retries, same-seed Exam prompt/choices/answer, speed calculation and unit-aware grading.
- A CI static source-contract verifier checks the complete lifecycle. An older MCQ-flow verifier was updated to check the new central retry helper rather than the previous inline first-seed implementation.

## Regression example

For a verified speed template with distance `150 m` and time `10 s`, the generated prompt substitutes the values, the formula `distance / time` produces `15`, the answer unit is `m/s`, `15 m/s` is accepted, and `10 m/s` is rejected. The same generated values are used in the prompt, any MCQ options, and answer grading for an Exam attempt.

## Verification

- All **77/77** Python verifier scripts explicitly listed in `.github/workflows/android-apk.yml` passed locally in three bounded groups. This count excludes the separate `tools/benchmark_v3_scalability.py` command, which was not run for this batch.
- The new Numerical lifecycle verifier passed **15/15**. The existing Study/Exam MCQ-flow verifier passed **11/11**.
- `python3 -m compileall -q tools` passed.
- A standalone `kotlinc` compile/run of the actual `NumericalTemplateEngine.kt` and `NumericalTemplateAttemptRules.kt` passed a constraint-retry test, verified deterministic same-seed prompt/MCQ/answer generation, checked `150 m / 10 s = 15 m/s`, and verified unit-aware grading. Lightweight stubs supplied the Android entity/codec boundary; this is not a full Android/JUnit build.
- Not run: Gradle/Compose/Kotlin Android compilation, Android lint, JUnit execution, Room instrumentation, APK assembly or physical-device verification. This environment has no Gradle executable/wrapper or Android SDK/ADB. GitHub Actions and device testing remain required acceptance gates.

## Protected scope

No app version/code, Room schema, backup schema, migration, package/signing identity, FSRS/scheduling behavior or original plan was changed. App remains `2.1.24` / code `28`; Room remains `16`; backup schema remains `15`. `StudyForge_Plan.txt` is byte-for-byte unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`). V4 requirements remain planning-only.

## Next acceptance test

Run GitHub Actions on this cumulative ZIP. After a successful APK build, import the numerical Question Pack regression fixture; confirm imported Numerical items enter `Needs review` as Drafts, tap a Draft card to open its editor, mark a valid template Verified, and save. Confirm that it then appears in Numerical Practice, generated values replace every placeholder, the values change on the next attempt, and Exam shows a generated numerical prompt and grades the same generated answer with the declared unit. Confirm a Draft is never eligible for Exam.

---

### Original file: `V3.2_BATCH_41_40_INCOMPLETE_ADVANCED_SNAPSHOT_RECOVERY.md`

# StudyForge V3.2 Batch 41.40 — Incomplete Advanced Snapshot Recovery

## Problem addressed
A backup can contain a missing, wrongly typed, or partially malformed optional `contentBlocks` or `questionParts` array. Previously these cases were normalized to an empty array, but restore treated that empty list as an intentional full snapshot and deleted the matching device-side rows for every imported question. This could silently erase rich question content or multipart parts when the optional payload was incomplete.

## Changes
- Track whether each advanced-content array is present and structurally complete.
- Continue skipping malformed non-object optional rows, but mark that array's snapshot incomplete.
- Replace/delete existing content blocks only when the content-block array is complete.
- Replace/delete existing question parts only when the question-parts array is complete.
- A valid, explicitly empty array remains a complete snapshot and can intentionally clear the imported questions' corresponding records.
- Skip image-occlusion validation against an incomplete content-block payload; otherwise an omitted array could be misdiagnosed as a broken question.
- Avoid generating misleading question-version diffs from an incomplete advanced-content payload.
- Keep all writes in the existing Room transaction; no schema, migration, backup version, app version, FSRS, or package identity changes.

## Verification
- Optional row recovery verifier: 66/66.
- Legacy round-trip verifier: 66/66.
- Legacy fixture matrix: 32/32.
- Backup schema compatibility matrix: 30/30.
- Cross-record consistency: 14/14.
- Preset/collection reconciliation: 13/13.
- Interrupted restore contract: 15/15.
- Advanced-content integrity contract: 12/12.
- Python tools compileall: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. The existing V3.10 device-acceptance deferral remains in force.

---

### Original file: `V3.2_BATCH_41_41_BACKUP_REQUIRED_PAYLOAD_AND_MEDIA_RECOVERY.md`

# StudyForge V3.2 Batch 41.41 — Required Backup Payload and Invalid Media Recovery

## Scope
Mega Batch 1 backup/data integrity. This batch addresses two concrete restore-safety gaps without changing the database or backup schema.

## Changes
- The top-level `questions` array is now required and must have the expected JSON array type. A missing or wrongly typed core question list is rejected before parsing or any Room transaction, instead of being treated as an empty list while side-data arrays might still be merged.
- A non-empty embedded image payload that fails Base64/size sanitization now marks the `contentBlocks` snapshot incomplete. The importer therefore preserves existing device content blocks instead of treating the invalid image as an intentional empty payload and deleting the existing image/content snapshot.
- Empty media remains distinguishable from malformed non-empty media. Complete valid empty `contentBlocks` arrays retain their intentional-clear behavior.
- Existing preflight validation and transactional restore boundaries remain in place.

## Verification
- `verify_v32_backup_restore_required_payload_safety.py`: 16/16.
- `verify_backup_optional_row_recovery.py`: 66/66.
- `verify_v32_backup_interrupted_restore.py`: 15/15.
- `verify_v32_backup_advanced_integrity.py`: 12/12.
- `verify_backup_schema_compatibility_matrix.py`: 30/30.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device testing were not run; they remain later CI/runtime gates.

---

### Original file: `V3.2_BATCH_41_42_QUESTION_IDENTITY.md`

# V3.2 Batch 41.42 — Backup Question Identity Validation

## Change
The JSON backup importer now validates question identity before opening the Room restore transaction. Blank/whitespace-only question IDs and duplicate question IDs are rejected with a clear integrity error. This prevents malformed core identities from being inserted or from causing two imported records to compete for the same merge key.

A focused Kotlin unit test covers blank IDs, duplicate IDs with differing record content, and valid distinct IDs. A Python source-contract verifier ensures the rule is integrated before the transaction and is registered in CI.

The existing advanced-record validator remains responsible for duplicate question IDs too; the new dedicated rule moves the question-identity guarantee to the earliest clear validation point and gives a specific import diagnostic. Existing relationship validation, transaction boundaries, and device-state merge behavior are unchanged.

## Verification
- New question-identity source contract: 8/8.
- Required payload/media safety: 16/16.
- Interrupted restore contract: 15/15.
- Optional-row recovery: 66/66.
- Advanced-content integrity: 12/12.
- Cross-record consistency: 14/14.
- Backup schema compatibility: 30/30.
- Backup round-trip acceptance: 13/13.
- Legacy round-trip: 66/66.
- Legacy fixture matrix: 33/33.
- Preset/collection reconciliation: 13/13.
- Media import verifier updated for the current raw-payload validation flow and passed.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device testing were not run in this batch. The new Kotlin unit tests are registered by the existing Gradle test task in CI; the focused static verifier is also added to the workflow.

## Protected compatibility
No app version, version code, Room schema, backup schema, migration, FSRS, scheduling, package/signing identity, or navigation behavior was changed.

---

### Original file: `V3.2_BATCH_41_43_MEGA_BATCH2_LIBRARY_TAG_COUNT_BATCHING.md`

# StudyForge V3.2 Batch 41.43 — Mega Batch 2: Library tag-count batching

## Finding
The paged Library already uses Room Paging and lightweight projection rows, but the tag manager loaded usage counts with `tags.associate { ... countTagUsage(...) }`. This issued one database COUNT query per tag whenever the observed tag list changed (an N+1 query pattern).

## Change
- Added a grouped SQLite recursive-CTE query that tokenizes legacy comma-separated `tagsCsv` values and returns one count per normalized tag key.
- Added `TagUsageCountRow`, repository and ViewModel aggregate accessors.
- The Library now performs one aggregate query per tag-list change and maps counts back to tag IDs in memory.
- Missing/unused tags display zero; tags are normalized case-insensitively, and counts use distinct question IDs.
- Kept the previous single-tag count method available for other call sites; no schema or migration change.
- Added `tools/verify_v32_library_tag_count_batching.py` to CI.

## Verification
- Batched tag-count source contract: 8/8.
- Existing Study/Library performance source verifier: passed.
- Synthetic SQLite scalability benchmark: all functional and query-plan checks passed at 10,000 and 50,000 questions.
- `python3 -m compileall -q tools`: passed.
- Protected `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- ZIP integrity: passed.

## Limits
The benchmark is host Python SQLite, not Android Room or device performance evidence. Kotlin compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device checks were not run. User phone testing remains deferred until V3.10.

## Compatibility
No app/version, Room schema, backup schema, migration, FSRS, scheduling, signing, offline-first, retry/cancellation, required-payload timeout, or navigation behavior changed.

## Next
Continue Mega Batch 2 by auditing other repeated database reads and unbounded list access in production screens. Prioritize concrete N+1 or full-entity loading paths; retain bounded Paging and avoid unnecessary schema changes.

---

### Original file: `V3.2_BATCH_41_44_MEGA_BATCH_2_DATABASE_BATCHING.md`

# StudyForge V3.2 Batch 41.44 — Mega Batch 2 database batching

## Scope

Continue the Library scalability milestone by removing unbounded question-entity reads and per-question database round trips from backup merge and CSV/TSV update paths.

## Production changes

- Backup restore now fetches only existing questions whose IDs occur in the backup, in chunks of 900 bind parameters.
- Question-table import now fetches only existing records matching incoming IDs rather than loading the entire question library.
- Existing content blocks, multipart parts, and collection membership for changed questions are fetched in batches for history snapshots.
- Content-block and multipart replacement uses bulk deletes by question-ID chunks rather than one delete statement per question.
- Backup relationship validation uses a compact `SELECT id FROM questions` projection instead of materializing full question entities.
- Question-version counters are aggregated in SQLite for a group of question IDs; CSV/TSV update snapshots and backup-generated snapshots are inserted in batches.
- The changes remain inside the existing Room transaction boundaries. No schema version, migration, backup format, FSRS behavior, app version, or package identity changes.

## Verification

- Restore batching source contract: 15/15.
- Library tag count batching: 8/8.
- Backup schema compatibility: 30/30.
- Backup cross-record consistency: 14/14.
- Preset/collection reconciliation: 13/13.
- Legacy backup fixtures: 33/33.
- Legacy backup round-trip: 66/66.
- Question identity integration: 8/8.
- Advanced backup integrity: 12/12.
- Interrupted restore: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Study UI performance source verifier: passed with its documented limitation that static checks do not replace Android runtime/device testing.
- Python compileall: passed.
- Protected `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. Those remain deferred under the agreed V3.5/V3.9 checkpoints and V3.10 phone acceptance plan.

---

### Original file: `V3.2_BATCH_41_45_MEGA_BATCH_2_BULK_WRITE_PATHS.md`

# StudyForge V3.2 Batch 41.45 — Mega Batch 2 bulk write paths

## Scope
This batch continues the scalability audit from Batch 41.44. It addresses three concrete repeated-database-work paths without changing data semantics or Room schema.

## Changes

1. **Question Pack import**
   - Added an identity-only DAO lookup for existing incoming question IDs.
   - Existing-ID checks are chunked at 900 IDs instead of issuing one `getQuestion` query per incoming item.
   - Duplicate incoming IDs are collapsed before writes.
   - Questions, content blocks, and multipart parts are accumulated and written through bulk DAO methods inside the existing Room transaction.
   - Existing questions are still skipped; the importer still reports imported and skipped counts.

2. **Library tag rename/delete**
   - Tag text transformation still uses the existing `TagText.rename` / `TagText.remove` rules.
   - Changed questions are accumulated and sent through one bulk `upsertQuestions` call rather than one DAO upsert call per question.
   - A single timestamp is used for all changed rows in each operation.
   - Existing transaction boundaries remain unchanged.

3. **Saved filter preset lookup**
   - Added a case-insensitive indexed-query-style single-row lookup (`LIMIT 1`) by name.
   - Saving a preset no longer materializes the complete saved-preset table just to find a name match.

## Verification

- `verify_v32_bulk_question_pack_and_tag_writes.py`: 14/14.
- `verify_v32_library_tag_count_batching.py`: 8/8.
- `verify_v32_backup_restore_batching.py`: 15/15.
- `verify_study_question_loading.py`: 28/28.
- `verify_bounded_load_contract.py`: 11/11.
- `verify_study_ui_performance.py`: passed static source checks.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. Static source checks are not a substitute for runtime tests.

## Protected compatibility
No app version, version code, Room schema, backup schema, migration, FSRS, package/signing identity, offline-first, retry/cancellation, required-payload timeout, or navigation behavior was intentionally changed.

---

### Original file: `V3.2_BATCH_41_46_MEGA_BATCH_2_LIBRARY_BULK_EDIT_BATCHING.md`

# StudyForge V3.2 Batch 41.46 — Mega Batch 2 Library Bulk-Edit Batching

## Scope
Reduced repeated DAO calls in Library multi-select operations while preserving transactional edits and append-only question history.

## Production changes
- Added a shared bulk-version snapshot builder. For a bounded selection, it fetches content blocks, multipart parts, collection links, and next-version counters in 900-ID chunks, groups them in memory, and creates history snapshots without per-question DAO reads.
- Bulk status/difficulty edits now fetch selected questions in chunks, identify only genuinely changed rows, insert all version snapshots in one DAO call, and upsert changed questions in one DAO call.
- Bulk tag add/remove follows the same batched snapshot and write path. The shared timestamp and tag normalization behavior remain intact.
- Bulk collection add/remove now fetches existing memberships in batches, computes membership changes, creates version snapshots in batches, clears memberships with one bounded `IN` delete, inserts all replacement links together, and bulk-upserts changed questions.
- Added a bounded DAO delete for memberships across a selected set of question IDs.

## Verification
- `verify_v32_bulk_library_edit_batching.py`: 15/15.
- `verify_bulk_collection.py`: passed after updating its static contract to the new batched implementation.
- `verify_bulk_tagging.py`: passed.
- `verify_v32_bulk_question_pack_and_tag_writes.py`: 14/14.
- `verify_v32_library_tag_count_batching.py`: 8/8.
- `verify_v32_backup_restore_batching.py`: 15/15.
- `verify_study_question_loading.py`: 28/28.
- `verify_bounded_load_contract.py`: 11/11.
- `verify_v3_library_bulk_actions_compact.py`: 9/9.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device testing were not run. Phone acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_47_IDENTITY_ONLY_VALIDATION_READS.md`

# StudyForge V3.2 Batch 41.47 — Identity-only validation reads

## Scope
Continued Mega Batch 2 scalability work by removing unnecessary full-entity materialization from validation paths that only need database identities.

## Changes
- Added `getAllCollectionIds()` to the Room DAO (`SELECT id FROM collections`).
- Reused the existing `getAllQuestionIds()` projection for Question Pack preview instead of loading every `QuestionEntity` merely to build an ID set.
- Switched version restore, question editor save, and bulk collection edit validation to collection-ID projections.
- Switched backup session-preset reconciliation, saved-filter reconciliation, and cross-record link validation to collection-ID projections.
- Preserved the full-entity reads required by actual CSV/TSV export and transactionally consistent full backup export; no pagination was introduced into backup snapshots.
- Added `verify_v32_identity_only_validation_reads.py` and registered it in the Android CI workflow.

## Verification
- Identity-only validation reads: 10/10.
- Library bulk edit batching: 15/15.
- Question Pack/tag write batching: 14/14.
- Backup restore batching: 15/15.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Protected plan SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24` / version code `28`; Room schema `17` unchanged. Backup schema remains `15`.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. Device acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_48_MEGA_BATCH_2_ROOT_OBSERVATION_BUDGET.md`

# StudyForge V3.2 Batch 41.48 — Mega Batch 2 root observation budget

## Change
Removed an unused `observeLinks()` collection from the root `StudyForgeApp` composition. It continuously materialized every question-to-collection cross-reference even though the collected value had no consumers. The UI already uses targeted membership reads for individual questions and batched membership reads for selected questions. Backup export continues to load all links inside its existing transactionally consistent snapshot; backup JSON serialization is unchanged.

## Verification
Added `tools/verify_v32_root_observation_budget.py` and registered it in the Android CI source-verifier step. The verifier checks that the unused root observer is absent while snapshot export and targeted membership APIs remain present.

No schema, migration, app version, backup format, FSRS, scheduling, or user-visible behavior changed. Android compilation and runtime/device testing were not run; phone acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_49_TABLE_IMPORT_PROJECTION.md`

# V3.2 Batch 41.49 — CSV/Anki preview content projection

## Change
CSV and Anki TSV import preview previously loaded every full `QuestionEntity` before parsing the selected file. Preview only needs each existing question's ID, prompt, and answer to classify stable-ID updates and detect normalized prompt/answer duplicates.

Added `QuestionContentIdentity` and the Room query `getQuestionContentIdentities()` selecting only those three columns. The Backup screen now uses this projection for both preview flows. `QuestionInterchange` retains its existing public preview methods for callers/tests that pass `QuestionEntity`, while adding projection-based preview entry points used by the app. Duplicate normalization, stable-ID update classification, file-size/row limits, and import-time transactional rechecks are unchanged.

CSV/Anki export still loads full question entities because it serializes the complete portable question fields. Full JSON backup snapshot semantics are untouched.

## Verification
- `verify_v32_table_import_projection.py`: 10/10.
- `verify_v32_identity_only_validation_reads.py`: 10/10.
- `verify_question_pack.py`: 27/27.
- `verify_study_question_loading.py`: 28/28.
- `verify_bounded_load_contract.py`: 11/11.
- `python3 -m compileall -q tools`: passed.
- Protected plan checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24` / code `28`, Room schema `17` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and device testing were not run.

---

### Original file: `V3.2_BATCH_41_4_STUDY_WORKSPACE_NAV_AND_TRANSITIONS.md`

# V3.2 Batch 41.4 — Study workspace navigation and question transitions

## User evidence

The user supplied a Study screenshot and a 14.5-second screen recording. The screenshot showed the global bottom navigation consuming a persistent strip of vertical space, with Review / Numerical Practice, Saved sessions, and Due / All / Practice / Random / Ordered / other queue selectors stacked above the active card. The recording showed ordinary one-card navigation across Matching and MCQ questions, with a visible pause/flash around question changes.

## UI changes

- Replaced the global bottom `NavigationBar` with a vertical `NavigationRail` on the left.
- The rail has separate destinations for Review and Numerical Practice, alongside Home, Library, Folders, Backup, Stats, and Settings. Full TalkBack content descriptions remain present.
- Review / Numerical Practice selection is now held at the app navigation level, so switching either item in the rail changes the Study sub-destination directly.
- Removed the stacked in-page Review / Numerical Practice chips.
- Moved Due, All, Practice, Random, Ordered, Topic, Weakest, Step-by-step, and Exam into a compact top-right dropdown.
- Moved saved-session selection, edit, and delete actions into a separate dropdown. New-session creation remains available through the compact Save action.
- Kept the Study screen free of the global brand TopAppBar to maximize vertical working space.
- The active question view resets scroll to the top when a new question becomes active, avoiding inherited scroll position from the prior card.

## Transition/performance changes

- Added a bounded rich-content cache for the active and next question.
- The current question's content blocks are loaded first; the next question is prefetched while the learner is answering the current one.
- Multipart child parts are cached on the same current/next path.
- Cache entries outside the current/next window are discarded, preventing the cache from growing with long review sessions.
- Removed the previous per-card local state that began each question with an empty block list and initiated a new database read only after the card changed. This should prevent the content-empty flash for a prefetched next card.
- No transition animation was added; the aim is to avoid introducing animation jank while reducing the underlying data wait.

## Preserved behavior

- FSRS, rating behavior, due/new limits, saved queue IDs, exam flow, question-format routing, and one-card-at-a-time review semantics are unchanged.
- Numerical Practice remains a distinct Study destination and does not enter standard review scheduling.
- Saved session selection/edit/delete and creation remain available.
- App version `2.1.24` / code `28`, Room schema `16`, backup schema `15`, signing/package identity, migrations, and offline-first behavior are unchanged.
- `StudyForge_Plan.txt` remains untouched. Its required SHA-256 is `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification

All 78 Python verifier commands listed in the CI workflow passed, including the scalability benchmark. Two older source-contract checks were aligned to the current/next cache implementation and passed again (Batch 7: 9/9; Question Pack: 27/27). The focused navigation, Study performance, saved-session editing and V2 source-integrity verifiers passed. CI Android lint/Compose compilation, JUnit, Room instrumentation, APK build, and physical-device checks have not been run in this environment and remain required. See `BUILD_BATCH41_4_CI_VERIFIER_SWEEP.log` and `BUILD_BATCH41_4_VERIFICATION_REPORT.md`.

## Next content milestone — General MDCAT syllabus

The user selected a general MDCAT syllabus rather than a single textbook. The first content expansion is the Physics numerical library aligned to the PM&DC Uniform Curriculum MDCAT 2025, which PM&DC's 19 May 2026 public notice said would apply to MDCAT 2026. The official curriculum contains 16 Physics units: Vectors and Equilibrium; Force and Motion; Work and Energy; Rotational and Circular Motion; Fluid Dynamics; Waves; Thermodynamics; Electrostatics; Current Electricity; Electromagnetism; Electromagnetic Induction; Alternating Current; Electronics; Dawn of Modern Physics; Atomic Spectra; Nuclear Physics.

Next work is content authoring, not just adding a handful of demo templates. Build a coverage matrix against every applicable numerical learning outcome; author multiple problem patterns per applicable equation; include direct, rearranged, multi-step, unit-conversion and graph/data variants where supported by the curriculum; set safe variable ranges and physical constraints; and validate generated variants over multiple seeds. Distinguish genuinely numerical outcomes from conceptual outcomes rather than inventing numerical questions for every bullet. The curriculum's paper weighting is Biology 81, Chemistry 45, Physics 36, English 9, Logical Reasoning 9 (180 total), so non-Physics subjects belong in the broader General MDCAT learning library but not in the Physics numerical template engine by default.

Sources:
- PM&DC Uniform Curriculum MDCAT 2025 (official PDF): https://www.pmdc.pk/Documents/Syllabus/Uniform%20Curriculum%20MDCAT-2025%20%20Final%20%2826-05-2025%29.pdf
- PM&DC Public Notice dated 19 May 2026 confirming the 2025 curriculum applies to MDCAT 2026: https://www.pmdc.pk/Documents/Others/Public%20Notice%20Regarding%20MDCAT-2026%20Date%20Announcement.pdf

Do not label the 2025 curriculum as a confirmed 2027 syllabus; check PM&DC for a newer official curriculum before a future exam-cycle update.

---

### Original file: `V3.2_BATCH_41_50_MEGA_BATCH_2_BACKUP_RESTORE_PROJECTION_AND_VERSION_BATCHING.md`

# StudyForge V3.2 Batch 41.50 — Backup restore projections and version batching

## Scope
Continued Mega Batch 2 with concrete high-volume backup-restore improvements. No backup schema, Room schema, migration, FSRS, or user-visible behavior changes.

## Changes
- Added `ReviewLogIdentityRow` and an ID/question-ID-only DAO projection. Backup review-log ownership validation no longer materializes every review-log payload column.
- Added `ExamAttemptIdentityRow` and an ID/start-timestamp-only DAO projection. Backup exam-attempt identity validation no longer materializes full historical exam snapshots.
- Preserved full `QuestionVersionEntity` reads because stable-ID conflict validation compares historical `snapshotJson`; those payloads are genuinely required.
- Reworked question-version restore to build occupied-slot and exact-snapshot hash sets once, maintain per-question next-version counters, and accumulate remapped versions for one bulk `insertQuestionVersions` call instead of repeated linear scans and one-row DAO writes.
- Retained deterministic ordering, idempotent exact-repeat skipping, fresh IDs for collision remaps, append-only numbering, and the enclosing Room transaction.
- Updated source verifiers that asserted the former per-row restore implementation and registered a new focused verifier in CI.

## Verification
- New restore projection/batching verifier: 14/14.
- Question-version identity: 22/22.
- Collision remapping: 12/12.
- Review-log integrity: 16/16.
- Exam-attempt integrity: 15/15.
- Question-version restore ordering: 13/13.
- Transaction rollback: 12/12.
- Question-version integrity: 26/26.
- Idempotent restore: 11/11.
- Repeated restore: 15/15.
- Interrupted restore: 15/15.
- Advanced backup integrity: 12/12.
- Backup round-trip acceptance: 13/13.
- Table import projection: 10/10.
- Full backup snapshot transaction: passed.
- Randomized equivalence check: 10,000 generated restore scenarios matched the previous collision/idempotency algorithm.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24` / code `28` and Room schema `17` unchanged; backup schema remains `15`.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. Phone acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_51_MEGA_BATCH_2_BACKUP_PRESET_PROJECTION.md`

# StudyForge V3.2 — Batch 41.51: Backup preset merge projection

## Scope

Continued the Mega Batch 2 audit of high-volume database reads. Backup restore previously loaded every saved-filter preset into memory and indexed that full table by ID, even though merge reconciliation only needs rows whose IDs occur in the incoming backup.

## Changes

- Added `getSavedFilterPresetsByIds(ids)` to the Room DAO.
- Backup restore now collects distinct incoming saved-preset IDs, queries them in chunks of 900, and indexes only those existing rows.
- Removed a redundant in-memory union of imported collection IDs: collections are already upserted before the subsequent `getAllCollectionIds()` validation projection.
- Preserved legacy-field carry-forward for backup schemas before 14 and 15, collection-reference reconciliation, bulk upsert, and the enclosing restore transaction.
- Added `verify_v32_backup_preset_merge_projection.py` and registered it in Android CI.
- Updated the existing identity-only validation verifier to assert the new restore sequence.

## Verification

- Backup preset merge projection: 10/10.
- Identity-only validation reads: 10/10.
- Backup restore projection/version batching: 14/14.
- Backup restore batching: 15/15.
- Advanced backup integrity: 12/12.
- Backup round-trip acceptance: 13/13.
- `python3 -m compileall -q tools`: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. Phone acceptance remains deferred until V3.10.

## Protected state

App version `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` are unchanged. No migration or scheduling behavior changed.

---

### Original file: `V3.2_BATCH_41_52_MEGA_BATCH_2_SCOPED_QUESTION_VERSION_RESTORE.md`

# StudyForge V3.2 Batch 41.52 — Scoped Question-Version Restore Reads

## Change

Backup restore previously called `getAllQuestionVersions()` and materialized every historical version row even when the incoming backup touched only a small subset of questions.

The restore path now fetches only relevant history:

- Question-version identity/content projections for incoming question IDs, in chunks of 900.
- Question-version identity/content projections for incoming stable version IDs, also in chunks of 900. This second lookup preserves detection of a stable version ID already assigned to a different question.
- The two result sets are deduplicated by stable version ID.

The projection includes only `id`, `questionId`, `versionNumber`, and `snapshotJson`. `savedAt` and other unused full-entity state are not loaded. Snapshot JSON remains available because exact historical-content integrity and same-slot idempotency depend on it.

The existing validation, deterministic restore ordering, exact-repeat behavior, collision remapping, append-only numbering, bulk insertion, and enclosing Room transaction are preserved. Export continues to read the complete question-version history inside the consistent backup snapshot.

## Coverage

- Added JVM tests for projected stable-ID reassignment, snapshot mutation, and duplicate incoming slots.
- Added Room runtime coverage for both scoped DAO projections, including a stable-ID lookup that finds a row belonging to a different question.
- Added a CI static contract verifier and updated related restore verifiers for the scoped projection.

## Verification

See `BUILD_BATCH41_52_VERIFICATION_REPORT.md`. Android compilation and runtime suites were not run in this batch; the Room test is added for the next strategic Android test checkpoint.

---

### Original file: `V3.2_BATCH_41_53_MEGA_BATCH_2_SCOPED_COLLECTION_VALIDATION.md`

# StudyForge V3.2 Batch 41.53 — Mega Batch 2 Scoped Collection Validation

## Purpose
Reduce collection-table work in question-editor and one-collection bulk-edit paths. These callers need to validate only a known selection or one target collection; scanning every collection ID is unnecessary.

## Changes
- Added `getExistingCollectionIds(ids)` as an ID-only Room projection.
- Question version restore now validates only the collection IDs embedded in that snapshot, in chunks of 900.
- Question editor save now validates only the selected collection IDs, in chunks of 900.
- Bulk add/remove collection checks the single target using `collectionExists(id)` rather than loading all collection IDs.
- Kept full collection-ID reads in backup reconciliation paths where the entire merged set is required to validate arbitrary backup relationships and saved-session references.
- All editor/version writes remain inside their existing Room transactions; missing selected IDs continue to be filtered out safely.
- Added a focused source-contract verifier and registered it in Android CI. Updated the prior identity-only verifier to assert the narrower behavior.

## Verification
- Scoped collection validation: 10/10.
- Identity-only validation reads: 10/10.
- Library bulk-edit batching: 15/15.
- Backup collection identity: 10/10.
- Backup collection-link integrity: 15/15.
- Saved-session collection restore: 13/13.
- Python tools compileall: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24`, version code `28`, and Room schema `17` unchanged. Backup schema remains `15`.

## Not run
No Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, or physical-device testing was run. Per the handoff, phone testing remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_54_MEGA_BATCH_2_SCOPED_BACKUP_HISTORY_IDENTITY.md`

# StudyForge V3.2 Batch 41.54 — Scoped backup history identity reads

## Production changes

Backup restore previously loaded every review-log identity (`id`, `questionId`) and every exam-attempt identity (`id`, `startedAt`) to detect stable-ID collisions. These tables grow with use, but validation only needs existing rows whose IDs occur in the incoming backup.

- Replaced the full-table review-log identity query with `getReviewLogIdentityRowsByIds(ids)`.
- Replaced the full-table exam-attempt identity query with `getExamAttemptIdentityRowsByIds(ids)`.
- Restore deduplicates incoming IDs and fetches existing identity rows in chunks of 900.
- Kept review-log ownership validation, same-question idempotent replacement, and rejection of cross-question ID hijacking.
- Kept exam-attempt start-time identity validation and idempotent same-ID re-import behavior.
- Validation remains before insertion/upsert and inside the existing restore transaction.
- Full backup export still includes complete review-log and exam-attempt records; only restore collision-check reads are scoped.

## Verification

- New scoped backup history identity verifier: 13/13.
- Backup restore projection/version batching: 16/16.
- Review-log integrity: 16/16.
- Exam-attempt integrity: 15/15.
- Advanced backup integrity: 12/12.
- Backup round-trip acceptance: 13/13.
- `python3 -m compileall -q tools`: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24` / code `28`, Room schema `17`, backup schema `15` unchanged.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. These remain for strategic checkpoints; phone acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_55_MEGA_BATCH_2_SCOPED_BACKUP_RELATIONSHIP_IDS.md`

# StudyForge V3.2 Batch 41.55 — Mega Batch 2: Scoped Backup Relationship IDs

## Summary
Backup restore previously loaded every question and collection ID to validate the incoming collection-link payload, and loaded every collection ID separately when reconciling saved-session and saved-filter collection references.

Restore now fetches only the identities referenced by the incoming payload:

- Study-session presets: only nonblank collection IDs referenced by incoming sessions.
- Saved-filter presets: only nonblank collection IDs referenced by incoming saved filters.
- Collection links: only question IDs and collection IDs referenced by incoming links.
- Every lookup is identity-only and split into chunks of 900 IDs.

The queries execute after the corresponding question/collection upserts, so references to records included in the same backup remain valid. Existing reconciliation still clears missing optional preset collection references, while dangling collection-link references still abort the restore transaction. Duplicate-link normalization and insert ordering remain unchanged.

Full backup export remains a complete transactionally consistent snapshot. No schema, migration, version, scheduling, or backup-format changes were made.

## Verification
- New scoped backup relationship verifier: 12/12.
- Backup collection-link integrity: 15/15.
- Saved-preset restore projection: 10/10.
- Identity-only validation: 10/10.
- Scoped collection validation: 10/10.
- Backup restore batching: 15/15.
- Backup restore projection/version batching: 16/16.
- Scoped question-version projection: 14/14.
- `python3 -m compileall -q tools`: passed.
- Protected `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device testing were not run. Device acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_56_MEGA_BATCH_2_PROGRESS_EXAM_PAYLOAD_ON_DEMAND.md`

# V3.2 Batch 41.56 — Mega Batch 2: Progress exam payload on demand

## Problem
The Progress screen observed the ten most recent `ExamAttemptEntity` rows. Each row included `itemsJson`, which can contain complete saved question prompts, options, encoded answers, multipart details, and image-occlusion history. The screen only needs summary values while collapsed, so the root observer was repeatedly materializing large payloads unnecessarily.

## Changes
- Added `RecentExamAttemptRow`, a lightweight projection containing only the fields rendered in collapsed exam history.
- Changed `observeRecentExamAttempts()` to select summary columns only, ordered deterministically by `completedAt DESC, id DESC`, still capped at ten attempts.
- Added `getExamAttemptItemsJson(id)` for a single selected attempt.
- Progress now requests the saved payload only when a user expands an exam row. The existing historical detail renderer continues to consume the exact saved JSON.
- Preserved complete `itemsJson` serialization in backup export and full entity use in restore/history workflows.
- Added a Room instrumentation assertion for the summary query and targeted payload retrieval, including missing IDs.
- Added `tools/verify_v32_progress_exam_payload_on_demand.py` and registered it in CI.
- Updated the older V3 Batch 6 source verifier for deterministic secondary ordering.

## Verification performed
- Progress exam payload projection verifier: 10/10.
- V3 Batch 6 readiness verifier: 13/13.
- Exam results accessibility verifier: 10/10.
- Exam history status verifier: 15/15.
- `python3 -m compileall -q tools`: passed.
- Protected `StudyForge_Plan.txt` checksum unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24` / code `28`, Room schema `17`, and backup schema `15` unchanged.

## Not run
No Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, or physical-device tests were run. The new Room runtime assertion is committed for the next strategic Android checkpoint. Phone acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_57_SCREEN_SCOPED_OBSERVERS.md`

# V3.2 Batch 41.57 — Screen-scoped database observers

## Problem

The root `StudyForgeApp` composition collected the Home dashboard, all Progress aggregates, recent Progress history, and the complete Study Log history regardless of the currently selected destination. Several of these flows are aggregate SQL queries; the Study Log flow also materializes every diagnostic row and its message/prompt fields. They were therefore kept active and re-emitted while the user was working in unrelated screens.

## Changes

- Home dashboard statistics are collected only while Home (tab 0) is selected.
- Progress headline metrics, accuracy/grouping aggregates, recent reviews, daily review chart, exam aggregates, and the ten recent exam summaries are collected only while Progress (tab 5) is selected.
- The complete Study Log history is collected only while Study Logs (tab 7) is selected.
- The lightweight unread-log count remains active independently so the navigation badge stays current.
- When a destination is inactive, its state receives an empty/default flow; selecting the destination switches to the existing Room flow and reloads current data.
- No DAO query, entity, schema, retention rule, history filter, or user-visible destination behavior was changed.

## Preserved behavior

Progress continues to receive the same SQL projections and the same recent exam summary rows. Exam item payloads remain fetched only on expansion as established in Batch 41.56. Study Logs still receives the complete history when opened, preserving its all-history filters, incident analysis, and export behavior. Backup/export behavior is untouched.

## Verification

`tools/verify_v32_screen_scoped_observers.py` checks all 18 gating and wiring contracts. This is a source-level verifier, not a substitute for Kotlin compilation or Android runtime tests.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device testing were not run in this batch. Continue the planned V3.5/V3.9 checkpoints and defer phone acceptance until V3.10.

---

### Original file: `V3.2_BATCH_41_58_MEGA_BATCH_2_NUMERICAL_PRACTICE_PROJECTIONS.md`

# V3.2 Batch 41.58 — Numerical Practice lightweight projections

## Problem
The dedicated Numerical Practice catalogue loaded complete `QuestionEntity` rows and every content block for up to 1,000 numerical questions. The screen only consumes question ID, subject, chapter, topic, prompt, and the structured `numerical_template` block. Full scheduling state, unrelated question columns, and non-template blocks were unnecessary.

## Changes
- Added `NumericalQuestionRow` with only the five question fields consumed by the Numerical Practice UI.
- Replaced the full-entity catalogue query with `getNumericalQuestionRows`, retaining the numerical type/template existence filters, stable subject/chapter/topic/ID ordering, and existing 1,000-row cap.
- Added `getNumericalTemplateBlocksForQuestions` so the catalogue fetches only the structured template blocks.
- Kept ID filtering in 900-row chunks to stay below SQLite bind-variable limits.
- Changed `NumericalPracticeItem` to carry the lightweight row; its UI-visible fields and editor-opening ID remain unchanged.
- Updated Compose and Room runtime tests and legacy source verifiers for the new contract.
- Registered `verify_v32_numerical_practice_projection.py` in Android CI.

## Preserved behavior
- Draft and Verified templates remain available in their existing lanes.
- Template decoding and validation still run through `NumericalTemplateCodec`.
- Uppercase legacy `NUMERICAL_TEMPLATE` kinds remain supported through case-insensitive SQL matching.
- Subject/chapter filters, deterministic ordering, generated variants, and editor navigation are unchanged.
- No schema, migration, scheduling, review-history, backup, or retention behavior changed.

## Verification
- Numerical Practice projection contract: 12/12.
- Numerical template lifecycle: 15/15.
- Numerical Practice recovery/accessibility: 9/9.
- Numerical editor accessibility: 8/8.
- Study question loading: 28/28.
- Bounded load contract: 11/11.
- Legacy numerical practice verifier: 15/15.
- Numerical integration verifier: 10/10.
- Question format routing verifier: 15/15.
- `python3 -m compileall -q tools`: passed.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. This remains a static/source-level verification batch.

---

### Original file: `V3.2_BATCH_41_59_MEGA_BATCH_2_REFERENCE_OBSERVER_SCOPING.md`

# V3.2 Batch 41.59 — Screen-scoped reference-data observers

## Problem

The app root continuously observed several reference-data tables even when their destination screens were not visible. This included collection rows, saved filter presets, tags and derived tag names, study-session presets, study topics, and the daily study quota aggregate.

## Changes

- Collection rows are observed only while Library, Collections, or Study is selected, or while the question editor is open. Keeping the editor condition is important because the editor can be launched from Home and other destinations and still needs the collection choices.
- Saved-filter presets, tag entities, and derived question tag names are observed only on Library.
- Study-session presets, study topics, and daily quota statistics are observed only on Study.
- Inactive destinations receive empty/default flows. Existing destination arguments, write callbacks, tag discovery synchronization, and visible behavior remain intact.
- No DAO schema/query semantics, retention behavior, data, migrations, backup behavior, or scheduling logic changed.

## Verification

- `tools/verify_v32_screen_scoped_reference_observers.py`: 16/16 static contract checks.
- Existing root observation budget, screen-scoped dashboard/history observers, numerical projection, and relevant Library/Study checks are run as targeted regression checks.
- `python3 -m compileall -q tools` passed.
- Protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24` / code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. Device acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_5_OVERLAY_NAVIGATION_AND_FULL_WIDTH_WORKSPACE.md`

# V3.2 Batch 41.5 — Overlay navigation and full-width workspace

## User feedback

The previous Batch 41.4 left NavigationRail permanently occupied the left side of the app. On the user's phone this compressed Library content to a narrow column, causing the matching-question count and filter controls to wrap vertically and become unusable. The user clarified that navigation controls should behave like a file manager's three-dot overflow: menus overlay the page when opened and reserve no persistent rail or bottom-bar area.

## Implemented UI behavior

- Removed the permanent left `NavigationRail` and all persistent bottom navigation.
- All global destinations (Home, Library, Folders, Review, Numerical Practice, Backup, Stats and Settings) are now in a three-dot overflow menu at the top-right.
- On the Study screen the global menu button floats at the top-right over the workspace, so it does not require a `TopAppBar` row.
- A separate three-dot control at the top-left of Study opens an overlay with Review/Numerical Practice, all Study queue modes, saved-session selection/edit/delete, and Save current session.
- Other app destinations retain a compact title bar with the global overflow menu.
- Library is now full-width; its search field, match count, tag/add actions, type filters, more filters and question cards no longer share width with a permanent side rail.
- Existing numerical practice, one-card study, saved sessions, queue semantics and current/next rich-content preloading remain intact.

## Verification

- `tools/verify_navigation_layout.py` updated to assert overlay menus and absence of permanent rail/bottom navigation.
- `tools/verify_session_preset_edit.py` updated to assert saved-session editing/deletion/creation through overflow menus.
- `tools/verify_study_ui_performance.py` passed.
- `tools/verify_v3_library_bulk_actions_compact.py` passed 9/9.
- Additional library accessibility, question-pack, numerical lifecycle and broad CI source checks are reported in `BUILD_BATCH41_5_VERIFICATION_REPORT.md` and `BUILD_BATCH41_5_CI_VERIFIER_SWEEP.log`.
- No Gradle wrapper, installed Gradle, Android SDK or ADB is present in this environment. Compose/Kotlin compilation, JUnit, Room instrumentation and actual APK/device checks were not performed.

## Protected invariants

App version 2.1.24/code 28, Room schema 16, backup schema 15, package/signing identity, migrations, FSRS/scheduling, offline-first V3 behavior and original `StudyForge_Plan.txt` are unchanged. Its required SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `V3.2_BATCH_41_60_MEGA_BATCH_2_EDITOR_VERSION_OBSERVER_SCOPING.md`

# V3.2 Batch 41.60 — Editor question-version observer scoping

## Problem

The app root subscribed to `observeQuestionVersions(editorId ?: "")` for the entire lifetime of the application. When no question editor was open, this still created a Room observer for an empty question ID. The result was normally empty, but the subscription was unnecessary and remained active across every destination.

## Changes

- Added a remembered question-version flow keyed by `editorOpen`, `editorId`, and the DAO.
- The Room history observer is created only while the editor is open and a question ID is selected.
- Outside that state, the editor receives an empty flow.
- The editor continues to receive the same version list when open; the DAO query, newest-first ordering, snapshot contents, and version restore behavior are unchanged.
- No schema, migration, backup, history, or scheduling behavior changed.

## Verification

- `tools/verify_v32_editor_version_observer_scoping.py`: 8/8.
- Reference observer scoping: 16/16.
- Screen-scoped dashboard/history observers: 18/18.
- Progress exam payload on-demand: 10/10.
- Numerical Practice projection: 12/12.
- Bounded load contract: 11/11.
- `python3 -m compileall -q tools`: passed.
- Protected `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App `2.1.24`, version code `28`, Room schema `17`, and backup schema `15` remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. Device acceptance remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_61_MEGA_BATCH_2_TABLE_EXPORT_PROJECTION.md`

# StudyForge V3.2 Batch 41.61 — Mega Batch 2 CSV/Anki Export Projection

## Change

CSV and Anki TSV export now query only the portable fields required by the interchange formats. The former path materialized complete `QuestionEntity` rows, including FSRS and scheduling state that the exports intentionally omit. A dedicated Room projection carries the 16 exported fields, while the existing Image Occlusion omission count is computed from the same projected result, preserving a consistent export/count snapshot without a second database read.

`QuestionInterchange` exposes projection-based export functions. Existing `QuestionEntity` overloads remain as compatibility adapters for callers and tests. The database query deliberately has no added ordering clause, preserving the prior `SELECT * FROM questions` traversal semantics.

## Preserved behavior

- CSV headers, escaping, row field order, options decoding, and Image Occlusion omission remain unchanged.
- Anki TSV fields, escaping, explanation formatting, tags conversion, and Image Occlusion omission remain unchanged.
- The omitted Image Occlusion count remains exact.
- Full JSON backup export remains complete and transactionally consistent.
- No schema, migration, app version, backup version, or scheduling changes.

## Verification

Run `python3 tools/verify_v32_table_export_projection.py`. Android compilation/runtime verification remains deferred to the planned V3.5/V3.9 checkpoints; phone acceptance remains V3.10.

---

### Original file: `V3.2_BATCH_41_62_MEGA_BATCH_2_SCOPED_QUESTION_PACK_COLLISION_LOOKUP.md`

# V3.2 Batch 41.62 — Mega Batch 2 scoped Question Pack collision lookup

Question Pack preview previously called `getAllQuestionIds()` and materialized every question ID in the local library even though a pack is capped at 2,000 questions. The preview now extracts the bounded, distinct candidate IDs from the incoming pack and queries only those IDs using the existing identity-only DAO query in chunks of 900.

The candidate extraction validates the same pack size, format, format version, and question-count envelope before database access. Blank and overlong IDs are excluded from the lookup and remain subject to the normal preview validation/issue reporting. The full preview still performs all question/content validation and duplicate handling; this change only scopes the collision lookup. Question Pack import transaction and bulk-write behavior are unchanged.

## Verification

- New scoped collision lookup source verifier: 10/10.
- Existing Question Pack and bulk-tag write verifier updated for the scoped incoming-ID path.
- Question Pack codec JVM tests added for distinct candidate extraction and invalid envelope rejection.
- Protected plan checksum, app version/code, Room schema, and backup schema remain unchanged.
- Android compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run in this batch.

---

### Original file: `V3.2_BATCH_41_63_FULL_TABLE_READ_GUARDRAILS.md`

# StudyForge V3.2 Batch 41.63 — Full-table read guardrails

## Goal
Add a durable CI guardrail after the recent projection and observer-scoping work. This batch intentionally changes no runtime query, DAO behavior, schema, or user-facing feature.

## Guardrails added
- Every current `getAll*` full-table read used by production UI code is constrained to `exportBackup`.
- The full backup read set must remain inside the single Room transaction that creates the export snapshot.
- Whole-table question, collection-link, review-log, exam-attempt, content-block, and question-part observers must not acquire UI subscriptions; destination-specific flows and scoped projections remain the intended approach.
- The verifier itself is registered in the Android CI workflow so future regressions fail the lightweight source-contract stage.

## Why backup export is exempt
JSON backup export must include complete records from every table and must represent one transactionally consistent point in time. Replacing these reads with independently paged reads could create a mixed-time backup. This guardrail therefore protects the transaction rather than trying to eliminate the necessary full snapshot.

## Verification
- Full-table read guardrails: 19/19.
- Scoped Question Pack collision lookup: 10/10.
- Table export projection: 13/13.
- Screen-scoped observers: 18/18.
- Bounded load contract: 11/11.
- `python3 -m compileall -q tools`: passed.
- `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version `2.1.24` / code `28`, Room schema `17`, backup schema `15` remain unchanged.

Android compilation, JUnit execution, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. Phone testing remains deferred until V3.10; V3.5 and V3.9 remain strategic checkpoints.

---

### Original file: `V3.2_BATCH_41_64_MEGA_BATCH_2_UNUSED_UNBOUNDED_DAO_API_REMOVAL.md`

# V3.2 Batch 41.64 — Mega Batch 2: Remove unused unbounded DAO APIs

## Audit finding
A fresh production-source audit found several unbounded, full-entity DAO APIs that had no production call sites: whole-question observation/search, whole-link observation, whole-collection-question observation, and whole-table review-log, exam-attempt, content-block, and question-part observers. Their UI consumers had already moved to paged, aggregate, screen-scoped, or question-scoped access paths in earlier batches.

## Changes
- Removed the eight unused unbounded DAO APIs from `StudyDao`.
- Kept the database-level Library `PagingSource` and targeted question/version/content-block reads.
- Added `verify_v32_unused_unbounded_dao_api_removal.py` and registered it in Android CI.
- No schema, migration, runtime query, data, backup, scheduling, or visible feature behavior changed. The removal is limited to unused DAO entry points confirmed to have no production call sites.

## Verification
- New DAO API removal guardrail: 20/20.
- Full-table read guardrails: rerun for regression coverage.
- Screen-scoped observer guardrails: rerun for regression coverage.
- Protected app/database/backup versions and `StudyForge_Plan.txt` checksum remain unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and device tests were not run; remain scheduled for V3.5/V3.9 and final V3.10 acceptance as directed.

---

### Original file: `V3.2_BATCH_41_65_MEGA_BATCH_2_TAG_MAINTENANCE_KEYSET_BATCHING.md`

# V3.2 Batch 41.65 — Mega Batch 2 tag-maintenance keyset batching

## Change

Tag rename and tag deletion previously called an unbounded `SELECT *` query for every question carrying the selected tag, then held the complete matching question set in memory before writing. This was bulk-written but still scaled memory with the number of tagged questions.

The app now processes tag maintenance in stable keyset pages of 300 question rows. The Room query filters to the selected tag, advances with `id > :afterId`, orders by ID, and applies `LIMIT`. Each changed page is bulk-upserted before the next page is read. The caller retains the existing single Room transaction for the entire rename or deletion, so the operation remains atomic and uses one timestamp.

The former unbounded `getQuestionsUsingTag` DAO method was removed. The bounded page API replaces it. A Room instrumentation test covers 650 matching rows while each page removes the searched tag, proving that advancing by the last ID does not skip later rows as earlier pages are updated.

## Preserved behavior

- Tag rename still transforms only matching question tags and updates the question timestamp.
- Tag deletion still removes the selected tag from matching questions before deleting the tag record.
- Both operations remain inside their existing Room transaction.
- Bulk upserts remain used per page; no per-row writes were introduced.
- Tag identity/case matching continues to use the same SQLite expression.
- No schema, migration, backup, scheduling, FSRS, or visible UI behavior changed.

## Verification

- New tag-maintenance keyset contract: 13/13.
- Question Pack/tag write contract: 14/14.
- Bulk Library edit batching: 15/15.
- Unused unbounded DAO API removal: 20/20.
- Full-table read guardrails: 19/19.
- Python tools compileall passed.
- `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version remains 2.1.24 (version code 28); Room schema 17; backup schema 15.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests were not run. The new Room instrumentation test is included for the next strategic Android checkpoint.

---

### Original file: `V3.2_BATCH_41_66_MEGA_BATCH_2_BOUNDED_ID_QUERY_GUARDRAILS.md`

# StudyForge V3.2 Batch 41.66 — Mega Batch 2 bounded ID-query guardrails

## Scope

This batch adds regression protection around the bounded `IN (:ids)` query paths identified in the scalability audit. No runtime query, UI behavior, database schema, backup format, scheduling rule, or user data changes.

## Guardrails added

- Study queue hydration remains capped at 500 questions and chunks question IDs into groups of 900 before Room reads.
- Queue hydration preserves the ID snapshot order after the unordered `IN` query returns.
- Retry hydration requests only the single failed question ID.
- Content-block, question-part, and collection-link bulk reads remain filtered by supplied question IDs.
- Bulk version snapshots, backup restore, table import, collection membership updates, and Numerical Practice template hydration retain bounded ID chunks.
- The new `tools/verify_v32_bounded_id_set_queries.py` runs in Android CI and currently passes 15/15 checks.

## Verification

- Bounded ID-query guardrail: 15/15.
- Existing Batch 41.65 tag-maintenance guardrail: 13/13.
- Existing full-table read guardrail: 19/19.
- Existing bounded-load contract: 11/11.
- Python tools compileall: passed.
- Protected `StudyForge_Plan.txt` checksum: unchanged (`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`).
- App version `2.1.24`, version code `28`, Room schema `17`, and backup schema `15`: unchanged.
- Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, and physical-device tests: not run. Device acceptance remains deferred to V3.10; the next strategic Android test checkpoint is V3.5.

## Rationale and limits

This is a CI regression guard, not a claim that every list-valued query in the application is paginated. ID-filtered queries are safe when their caller supplies bounded/chunked IDs; the study queue has an explicit 500-question cap. Full backup export remains intentionally complete and transactionally consistent. Study Log all-history behavior is not altered in this batch.

---

### Original file: `V3.2_BATCH_41_6_STUDY_LOADING_RECOVERY.md`

# V3.2 Batch 41.6 — Study question loading and recovery

## User-reported problem
The overlay navigation/full-width layout is now considered good and must remain unchanged. During normal Review, some question cards take too long to hydrate or appear stuck showing multiple progress indicators. The supplied screenshot shows a Multipart card whose question stem is visible while its part prompts and rich-content block remain in loading state.

## Root cause in the prior source
`StudyScreen` prefetched the visible and next card sequentially. For each card, it awaited the rich-content query and only then awaited the Multipart-parts query. There was no finite timeout or retry path. Both queries therefore contributed serial latency, and a stalled/failed read could leave the screen presenting progress indefinitely or degrade to an empty payload without an actionable recovery state.

## Changes
- Kept the bounded cache at the visible question plus one next question; no whole-deck preloading.
- Fetches the current card's rich-content blocks and Multipart child parts concurrently.
- Applies a 10-second timeout independently to each content query.
- Propagates parent coroutine cancellation so moving to another question does not leave obsolete work running.
- Records fetch errors and resolves the loading state when a query fails or times out.
- Replaces stacked loading bars with one combined `Loading question details…` indicator.
- Shows a concise error and a Retry action. Retry invalidates only the active question's two cached payloads and restarts hydration.
- Preserved all existing overlay navigation, full-width destinations, question layout, review grading and FSRS behavior.

## Verification
- New `tools/verify_study_question_loading.py`: 10/10.
- Existing `tools/verify_study_ui_performance.py`: passed.
- All 79 Python verifier/benchmark commands currently wired into `.github/workflows/android-apk.yml`: 79/79 passed when run in bounded groups. Full transcript: `BUILD_BATCH41_6_CI_VERIFIER_SWEEP.log`.
- The first attempt to execute all 79 in one container call hit its 120-second execution limit; splitting into six groups completed all 79 successfully. This was an execution limit, not a reported test failure.
- ZIP integrity and SHA-256 manifest are checked during packaging.

## Not run
This environment has no Gradle executable/wrapper, Android SDK or ADB. Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, APK assembly and physical-device timing/flicker checks remain pending GitHub Actions and device acceptance. The 10-second behavior is source-verified, not yet measured on-device.

## Protected invariants
No database/Room schema, migration, backup schema, app version/versionCode, signing/package identity, offline-first behavior, FSRS/scheduling logic or original `StudyForge_Plan.txt` changes. `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `V3.2_BATCH_41_7_10_TIMEOUT_CLOCK_ISOLATION.md`

# V3.2 Batch 41.7.10 — timeout clock isolation (2026-12-08)

## Why this batch exists

The Batch 41.7.9 connected-test rerun still failed only at
`StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout`:
the `TIMEOUT` category was correct, but the logged duration was below 2,500 ms.
The prior fix moved only the injected five-second delay to `Dispatchers.Default`.
The actual `withTimeoutOrNull` timer still inherited the Compose caller dispatcher.
That left two different scheduling clocks in the same test: a real-time background
delay and a timeout scheduled from the caller's dispatcher.

## Correction

- `BoundedLoad.run` now enters `withContext(Dispatchers.IO)` before creating its
  `withTimeoutOrNull` scope. Both the timeout timer and payload read therefore run
  on the IO dispatcher, independent of a Compose frame/test dispatcher inherited
  by the screen's `LaunchedEffect`.
- Parent cancellation is still propagated. Exceptions are still converted into
  visible `Failure` results, while the bounded timeout remains a `Failure` with
  the existing timeout message.
- The instrumentation fixture now uses a plain cancellable five-second `delay`.
  It no longer manually switches dispatchers; the production bounded-load wrapper
  owns the dispatcher boundary.
- Study content and Multipart durations continue to use monotonic
  `SystemClock.elapsedRealtime()`.
- The 3,000 ms production deadline and the `durationMillis >= 2,500L` regression
  assertion are unchanged.

## Scope and invariants

This affects the shared bounded data-read helper, used by Study payloads and
other bounded Study/Exam/Numerical reads. It does not change the visible Study
screen, queue policy, failure categories, persistent Log, retry flow, question
records, Room schema, backup schema, FSRS, app version, signing, or package ID.

Preserved identities: app `2.1.24` / version code `28`, Room schema `17`, backup
schema `15`, and original `StudyForge_Plan.txt` SHA-256
`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification

- Renderer verifier: 33/33.
- Study loading verifier: 22/22.
- Study Failure Log verifier: 13/13.
- `python3 -m compileall -q tools`: exit 0.
- The Python verifier processes printed an unrelated spreadsheet-runtime
  warm-up warning on stderr; each command returned exit 0 and all checks passed.
- The Gradle executable, Gradle wrapper, Android SDK and ADB are absent in this
  environment. Android Kotlin/Compose compilation, lint, JUnit, Room
  instrumentation, connected emulator tests, APK assembly and physical-device
  tests were not run.

## Acceptance gate

Push this cumulative ZIP and rerun GitHub Actions. Confirm the timeout regression
and all connected tests pass. In particular, require the 16 Room runtime tests
and the full connected suite to pass. This source correction is not Android-runtime
accepted until CI succeeds; device acceptance remains separate.

---

### Original file: `V3.2_BATCH_41_7_11_BOUNDED_LOAD_CONTRACT.md`

# V3.2 Batch 41.7.11 — bounded-load contract hardening (2026-12-08)

## Purpose

After the timeout clock was isolated from the Compose caller dispatcher in Batch
41.7.10, strengthen the shared loader's unit-level contract so future changes
cannot silently leave timed-out reads running or turn real failures into
permanent loading states.

## Changes

- Added a regression asserting that a timeout cancels the in-flight loader and
  runs its `finally` cleanup before the bounded call returns.
- Added coverage that ordinary loader exceptions become visible `Failure`
  results while preserving a useful exception message.
- Added coverage for blank exception messages, which must use the stable
  `Unable to load data.` fallback.
- Added a guard that non-positive timeout values are rejected before work starts.
- Retained success, finite timeout, and parent-cancellation coverage.
- Added `tools/verify_bounded_load_contract.py` and wired it into the existing
  lightweight GitHub Actions static-verification phase.

## Scope and invariants

No production Kotlin behavior changed in this batch. The 3,000 ms Study required
payload deadline, IO dispatcher isolation, persistent Study Log, automatic skip,
one-question retry, no-review/no-FSRS-update behavior, and full-width Study UI
remain unchanged. No Room/backup schema, app version, package/signing identity,
FSRS/scheduling, or original plan changes.

## Verification

The new source-contract verifier is expected to cover the timeout cancellation,
exception mapping, validation, success and cancellation contracts. Android JUnit
execution is not claimed by this source check. Per the project's testing cadence,
no Gradle build, emulator, connected suite or APK build is run for this isolated
regression-coverage batch. The Batch 41.7.10 CI acceptance gate remains separate:
GitHub Actions must confirm the Derivation timeout regression, all 16 Room
runtime tests and the full connected suite.

---

### Original file: `V3.2_BATCH_41_7_15_STUDY_LOG_ACTION_SEMANTICS.md`

# V3.2 Batch 41.7.15 — Study Log action semantics

## Change

- Added question-specific accessibility labels to each Study Log `Retry` action.
- Added question-specific accessibility labels to each `Mark resolved` action.
- Exposed an explicit semantic state description for resolved versus unresolved failure entries.
- Preserved the visible button labels, callbacks, retry target, and mark-read behavior.
- Extended the existing Study Log accessibility source verifier with checks for the new semantics.

## Verification

- Study Log retry accessibility verifier: pending in this report until run below.
- Study loading, Failure Log, and format-rendering focused verifiers are run separately and recorded in the verification report.
- Python compileall and ZIP integrity are recorded in the verification report.

## Limits

No Android Gradle/Compose compilation, lint, JUnit, Room instrumentation, connected tests, APK assembly, or TalkBack/device verification is claimed. The environment bootstrap was attempted, but APT repository refresh timed out before JDK 17 / Gradle / Android SDK installation. GitHub Actions remains the Android validation gate.

## Preserved invariants

App 2.1.24 / code 28; Room 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; and the original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `V3.2_BATCH_41_7_16_STUDY_LOG_CLEAR_CONFIRMATION.md`

# V3.2 Batch 41.7.16 — Confirm Study Log cleanup

## Change

- Hide `Clear resolved` when there are no resolved failure records.
- Require an explicit confirmation before deleting resolved Study Log entries.
- Show the current resolved-entry count and state clearly that unresolved entries are retained.
- Provide `Cancel` and `Delete resolved` actions; only the confirmation action invokes the existing cleanup callback.
- Keep the existing DAO query restricted to `isResolved = 1`; no database/schema change.
- Add a focused source-contract verifier and wire it into the Android GitHub Actions workflow.

## Verification

- Study Log clear confirmation verifier: 8/8.
- Study Log retry accessibility verifier: 11/11.
- Study question loading verifier: 28/28.
- Study Failure Log architecture verifier: 13/13.
- Study format-rendering source contract: 33/33.
- Total focused checks: 93/93.
- Python `compileall` and ZIP integrity are recorded in the verification report.

## Limits

No Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose test, APK assembly, TalkBack, or physical-device test was run locally. The Android toolchain is unavailable in this environment; GitHub Actions remains the Android validation gate. The user has already completed broad question-format device testing; no repeat is requested for this isolated Study Log cleanup change.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

---

### Original file: `V3.2_BATCH_41_7_17_STUDY_LOG_CLEAR_CONFIRMATION_TESTS.md`

# V3.2 Batch 41.7.17 — Study Log cleanup confirmation regressions

## Change

Extended the existing `StudyQuestionFormatRenderingTest` Compose instrumentation suite with two focused `StudyLogScreen` interaction tests:

- Cancel path: opens the resolved-entry confirmation, verifies the singular count and unresolved-retention explanation, cancels, and asserts the cleanup callback was never invoked and the unresolved row remains visible.
- Confirm path: verifies the plural count for two resolved entries, confirms deletion, and asserts the cleanup callback is invoked exactly once while the unresolved row remains visible.

Added a sample Study Failure Log fixture helper. Production UI and DAO behavior are unchanged; cleanup remains delegated to the resolved-only DAO query. Existing Android CI already runs this Compose instrumentation test class through `connectedDebugAndroidTest`, so no new workflow task was needed.

## Scope and invariants

No production Kotlin changes, database/schema/migration changes, FSRS/scheduling changes, question loading/retry changes, timeout changes, app version changes, backup changes, or signing/package changes. The user has already tested all question formats on device; this batch adds two targeted Study Log interaction regressions and does not request another all-format smoke test.

---

### Original file: `V3.2_BATCH_41_7_18_STUDY_LOG_FILTERS.md`

# V3.2 Batch 41.7.18 — Study Log resolution filters

## Change

- Added All, Open and Resolved filters to the Study Log, with live counts for each category.
- Open shows only unresolved failures; Resolved shows only resolved entries; All restores the complete log.
- Filter controls remain horizontally scrollable on narrow screens.
- Added a distinct empty state when a selected category has no entries, with guidance to switch filters.
- Added Compose interaction regressions for switching between all three filters and for the empty Open state.
- Added `verify_v32_study_log_filters.py` to the Android workflow's lightweight source-verification phase.

## Scope and invariants

Filtering is presentation-only over the already observed Room log list. No records are deleted, hidden from storage, or marked read/resolved by changing filters. Retry, resolve, mark-read and resolved-only cleanup callbacks are unchanged. No database/schema/migration, backup, FSRS/scheduling, timeout, app version, package/signing or navigation behavior changed.

---

### Original file: `V3.2_BATCH_41_7_19_STUDY_LOG_SEARCH.md`

# V3.2 Batch 41.7.19 — Study Log search

## Change

- Added a single-line Search study logs field above the resolution filters.
- Search is case-insensitive and trims surrounding whitespace.
- Search matches question ID, prompt, question type, subject, chapter, failure category, and error message.
- Search composes with the selected All / Open / Resolved filter; the resolution filter is applied first and search narrows that result.
- Added an accessible Clear search action and a dedicated no-match explanation.
- Added Compose regressions for metadata matching, filter composition, no-match feedback, and clearing search.
- Added `verify_v32_study_log_search.py` to the Android workflow's lightweight source-verification phase.

## Scope and invariants

Search is presentation-only over the currently observed Room failure-log list. It does not alter stored records, mark entries read/resolved, change retry behavior, or change resolved-only cleanup. No database/schema/migration, backup, FSRS/scheduling, timeout, app version, package/signing, or navigation behavior changed.

---

### Original file: `V3.2_BATCH_41_7_20_STUDY_LOG_UNREAD_FILTER.md`

# V3.2 Batch 41.7.20 — Study Log unread-only filter

## Change

Added an `Unread (n)` presentation filter to Study Log. It uses each failure entry's existing `isRead` state and composes with the existing All/Open/Resolved resolution filter and case-insensitive search. Toggling the filter does not mutate Room data, mark entries read, resolve failures, or affect retry behavior. The empty state explains how to include previously read entries again.

Added a Compose regression covering unread/read visibility, composition with Open, search composition, and restoring read entries by disabling the filter. Added `verify_v32_study_log_unread_filter.py` to the Android workflow.

## Verification

The focused Python source-contract verifier and existing Study Log search/filter/cleanup/accessibility and loading/rendering verifiers are run for this batch. These checks do not replace Android Kotlin/Compose compilation or instrumentation. GitHub Actions must compile and execute the new Compose regression.

## Invariants

No Room/backup schema, migration, app version/versionCode, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, navigation, or original `StudyForge_Plan.txt` changes. V4 remains planning-only. The user defers personal testing until V3.10 acceptance.

---

### Original file: `V3.2_BATCH_41_7_21_STUDY_LOG_SORT.md`

# V3.2 Batch 41.7.21 — Study Log chronological sorting

## Change

Study Log now supports newest-first (default) and oldest-first ordering. Sorting is local presentation state, happens after resolution/unread/search filtering, and uses the entry ID as a stable tie-breaker for equal timestamps. It does not change database state or retry behavior.

## Regression coverage

Added a Compose test that verifies card vertical positions in both sort directions, plus a source-contract verifier wired into Android CI.

## Verification

144/144 focused source-contract checks passed across Study Log sort, unread/search/resolution/cleanup/accessibility, failure-log architecture, loading and all-format rendering. Python compileall passed. Android compilation and instrumentation remain for GitHub Actions; intermediate personal testing remains deferred until V3.10.

## Invariants

No schema/migration, backup schema, app version, FSRS/scheduling, timeout, package/signing, offline-first or navigation changes. V4 remains planning-only.

---

### Original file: `V3.2_BATCH_41_7_22_STUDY_LOG_MARK_ALL_READ.md`

# V3.2 Batch 41.7.22 — Study Log mark-all-read action (2026-12-08)

Added a `Mark all read` action to the Study Log header when at least one unread entry exists. It invokes the existing `onMarkRead` callback once for each currently unread record and does not touch already-read records, resolution state, retry behavior, search, sorting, or filter state. The action exposes a count-aware accessibility description. No DAO, Room schema, migration, backup, FSRS, scheduling, timeout, release identity, or navigation changes.

Added `studyLogMarkAllReadOnlyMarksUnreadEntries`, a Compose instrumentation regression covering one already-read entry and unread open/resolved entries; it asserts only the unread IDs are sent to the existing callback. Added `verify_v32_study_log_mark_all_read.py` (10 source-contract checks) to the Android CI static-verification step.

Local lightweight verification: mark-all-read 10/10; sort 10/10; unread filter 9/9; search 13/13; resolution filters 13/13; cleanup confirmation 14/14; retry accessibility 11/11. Python compileall passed. These are source checks only. Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator and physical-device tests were not run locally; GitHub Actions remains the Android validation gate. The user defers personal testing until V3.10.

Protected invariants: app 2.1.24/versionCode 28; Room schema 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_23_STUDY_LOG_EXPANDABLE_DIAGNOSTICS.md`

# V3.2 Batch 41.7.23 — Study Log expandable diagnostics (2026-12-08)

## Implementation

- Added per-entry `Show details` / `Hide details` controls to Study Log cards.
- Expanded diagnostics expose the complete question prompt, complete failure message, full question ID and failure category. The compact card retains its existing short prompt/message preview.
- Expansion state is remembered per stable log ID, so expanding one failure does not expand other cards when list contents update.
- Added question-specific accessibility descriptions and an expanded/collapsed state description.
- Added a Compose regression covering expansion, complete diagnostic fields and collapse.
- Added `verify_v32_study_log_expand_details.py` (10 source-contract checks) to the Android workflow.

## Verification

- New expandable-details verifier: 10/10.
- Existing focused Study Log, loading and renderer checks: 154/154 across the other ten counted verifiers; release metadata and backup schema verifiers also passed.
- Combined counted source-contract checks: 164/164.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 verified unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- ZIP integrity: passed after archive creation.
- Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. GitHub Actions remains the Android validation gate.

## Protected invariants

No changes to app version 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, or original `StudyForge_Plan.txt`.
V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_24_STUDY_LOG_COPY_DIAGNOSTICS.md`

# V3.2 Batch 41.7.24 — Study Log copy diagnostics (2026-12-08)

## Implementation

- Added a `Copy details` action inside each expanded Study Log diagnostic panel.
- Copies a plain-text support payload to the Android clipboard, including full question ID/type, subject, chapter, failure category, occurrence time, duration, read/resolved state, full prompt and full failure message.
- Kept the action inside expanded details so the compact list remains unchanged.
- Added a question-specific accessibility description.
- Added a Compose instrumentation regression that expands a record, copies its diagnostics, reads the platform clipboard and checks all key fields and full text.
- Added `tools/verify_v32_study_log_copy_diagnostics.py` (10 source-contract checks) to the Android workflow.

## Verification

- Copy diagnostics: 10/10.
- Expandable details: 10/10.
- Mark all read: 10/10.
- Sorting: 10/10.
- Unread filter: 9/9.
- Search: 13/13.
- Resolution filters: 13/13.
- Clear confirmation: 14/14.
- Retry accessibility: 11/11.
- Failure Log architecture: 13/13.
- Study loading: 28/28.
- Format rendering: 33/33.
- Combined counted source-contract checks: **174/174**.
- `verify_release_2_1_24.py`: passed.
- `verify_backup_schema_15.py`: passed.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Not run

Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. The new clipboard instrumentation test must compile and pass in GitHub Actions. This report does not claim Android runtime success.

## Protected invariants

No changes to app version 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, or original `StudyForge_Plan.txt`. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_25_STUDY_LOG_BULK_EXPORT.md`

# V3.2 Batch 41.7.25 — Study Log filtered bulk diagnostics export (2026-12-08)

## Implementation

- Added a `Copy visible (n)` action above the Study Log cards when the current visible result set is non-empty.
- The export is built from `visibleLogs`, after the existing resolution, unread, search and chronological sorting stages. It therefore exports exactly the records currently shown rather than every stored record.
- The plain-text export includes a title, exact entry count, stable per-entry separators and each record's full existing diagnostic payload (identity/type, subject/chapter, failure category, timestamp, duration, read/resolved state, full prompt and full failure message).
- Added count-aware accessibility text and a stable Compose test tag.
- Added a Compose instrumentation regression that searches for one record, copies the visible result and asserts that a filtered-out record is absent from the clipboard.
- Added `tools/verify_v32_study_log_bulk_export.py` (11 source-contract checks) to the Android workflow.

## Verification

- Bulk export: 11/11.
- Single-entry copy diagnostics: 10/10.
- Expandable details: 10/10.
- Mark all read: 10/10.
- Sorting: 10/10.
- Unread filter: 9/9.
- Search: 13/13.
- Resolution filters: 13/13.
- Clear confirmation: 14/14.
- Retry accessibility: 11/11.
- Failure Log architecture: 13/13.
- Study loading: 28/28.
- Format rendering: 33/33.
- Combined counted source-contract checks: **185/185**.
- `verify_release_2_1_24.py`: passed.
- `verify_backup_schema_15.py`: passed.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Not run

Android Gradle/Kotlin/Compose compilation, lint, JUnit execution, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. No repository Gradle wrapper, global Gradle executable or Android SDK/ADB toolchain is available in this environment. GitHub Actions must compile and execute the new `studyLogCopiesOnlyCurrentlyVisibleFilteredDiagnostics` Compose regression and the complete connected suite. Static checks do not establish Android runtime success.

## Protected invariants

No changes to app version 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, or original `StudyForge_Plan.txt`. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_26_STUDY_LOG_MARK_UNREAD.md`

# V3.2 Batch 41.7.26 — Study Log mark-unread action (2026-12-08)

## Change

Study Log now allows an individual entry's read state to be reversed. Read entries expose `Mark unread`; unread entries expose `Mark read`. The action has question-specific accessibility text. The new callback is connected to a Room DAO update (`isRead = 0`) for the selected record only. Existing mark-read, Mark all read, unread filtering, search, sorting, retry, resolution and cleanup behavior remain unchanged.

This is a read-state-only update. It does not change `isResolved`, retry behavior, review history, FSRS scheduling, question data, backup format, or the database schema. No migration is required.

## Regression coverage

- Added a Compose instrumentation test covering read → unread and unread → read callback routing.
- The fixture includes a resolved unread entry to verify read state is independent of resolution state.
- Added `verify_v32_study_log_mark_unread.py` (10 source-contract checks) and wired it into `.github/workflows/android-apk.yml`.

## Verification

- Study Log focused verifiers: 131/131 checks passed across 12 scripts.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version 2.1.24 / versionCode 28, Room schema 17, backup schema 15 and migration chain preserved by source inspection; the targeted release/backup/migration verifiers are run separately in the batch verification report.
- Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator and physical-device checks were not run locally. GitHub Actions must execute the new Compose test and full connected suite.

## Protected constraints

Preserve package/signing identity, offline-first behavior, FSRS/scheduling, existing migrations, 3,000 ms required-payload timeout, full-width overlay navigation, and the original project plan. The user defers intermediate phone testing until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_27_STUDY_LOG_MARK_VISIBLE_READ.md`

# V3.2 Batch 41.7.27 — Study Log mark visible read (2026-12-08)

## Change

Study Log now offers `Mark visible read (n)` when the current search/filter result is a narrowed subset of all stored log entries and contains unread records. The action marks only unread records in `visibleLogs`, so it composes with All/Open/Resolved, Unread, and search. The existing `Mark all read` action remains global and unchanged. Sorting changes only display order and does not change the selected set.

The new action has a count-aware accessibility description and a stable Compose test tag. It is intentionally hidden when all records are visible, when no visible unread records exist, or when the current result is empty.

## Regression coverage

Added `studyLogMarkVisibleReadRespectsSearchAndResolutionFilters` to `StudyQuestionFormatRenderingTest`. It creates a resolved unread matching record, an already-read matching record, and an unread open record hidden by the resolution filter. After applying Resolved and a search query, the test asserts only the matching unread record is passed to `onMarkRead`.

Added `tools/verify_v32_study_log_mark_visible_read.py` (10 source-contract checks) to `.github/workflows/android-apk.yml`.

## Verification

- Study Log focused source verifiers: **141/141** across 13 scripts.
- Study Failure Log architecture verifier: **13/13**.
- Question format rendering source verifier: **33/33**.
- Release 2.1.24, backup schema 15, migration 16→17, V2 source integrity, and V3 final-acceptance preparation verifiers passed.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android Kotlin/Compose compilation, lint, JUnit execution, Room/Compose instrumentation, APK assembly, emulator, TalkBack, and physical-device checks were not run locally. GitHub Actions must compile and execute the new Compose regression and full connected suite. Static source checks are not Android runtime acceptance.

## Protected constraints

Preserve app version 2.1.24 / versionCode 28, Room schema 17, backup schema 15, migration chain, package/signing identity, offline-first behavior, FSRS/scheduling, the 3,000 ms required-payload timeout, full-width overlay navigation, and original project plan. No database schema or migration change. The user defers intermediate phone testing until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_28_STUDY_LOG_MARK_VISIBLE_UNREAD.md`

# V3.2 Batch 41.7.28 — Study Log mark visible unread (2026-12-09)

## Change

Study Log now offers `Mark visible unread (n)` when the current search/filter result is a narrowed subset of all stored log entries and contains read records. The action marks only read records in `visibleLogs` through the existing `onMarkUnread` callback. It composes with resolution filters and search; the Unread filter naturally excludes read records, so the action is absent when that filter is active. Existing per-entry `Mark unread` and global `Mark all read` behavior remain unchanged.

The action has a count-aware accessibility description and stable Compose test tag. It is hidden when all records are visible, no visible read records exist, or the result is empty. No Room/schema/backup changes are required.

## Regression coverage

Added `studyLogMarkVisibleUnreadRespectsSearchAndResolutionFilters` to `StudyQuestionFormatRenderingTest`. It creates a resolved read match, a resolved unread match, and a read open record hidden by the resolution filter. After applying Resolved and a search query, the test asserts only the matching read record is passed to `onMarkUnread`.

Added `tools/verify_v32_study_log_mark_visible_unread.py` (10 source-contract checks) to `.github/workflows/android-apk.yml`.

## Verification

- Study Log and adjacent focused source verifiers: **187/187** across 15 scripts, including the Failure Log architecture and format-rendering checks.
- `verify_release_2_1_24.py`: passed.
- `verify_backup_schema_15.py`: passed.
- `verify_v2_source_integrity.py`: passed; it reports Android instrumentation as a separate pending gate.
- `verify_v3_final_acceptance.py`: **11/11** static preparation checks passed; this is not runtime acceptance.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack, and physical-device checks were not run locally. OpenJDK 21.0.12.1 is present; no executable Gradle wrapper, global Gradle, or ADB is available. GitHub Actions must compile and execute the new Compose regression and full connected suite. Static source checks are not Android runtime acceptance.

## Protected constraints

Preserve app version 2.1.24 / versionCode 28, Room schema 17, backup schema 15, migration chain, package/signing identity, offline-first behavior, FSRS/scheduling, the 3,000 ms required-payload timeout, full-width overlay navigation, and original project plan. No database schema or migration change. The user defers intermediate phone testing until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_29_STUDY_LOG_MARK_VISIBLE_RESOLVED.md`

# V3.2 Batch 41.7.29 — Study Log mark visible resolved (2026-12-09)

## Change

Added `Mark visible resolved (n)` when the active Study Log search/filter result is a narrowed subset containing unresolved records. The action calls the existing `onMarkResolved` callback only for unresolved IDs in `visibleLogs`; already-resolved records and unresolved records excluded by search or filters are untouched. It retains the existing per-entry resolution behavior and does not add database or schema operations.

The bulk-action row is horizontally scrollable so the additional action does not force buttons to wrap or shrink on narrow screens. The action has a count-aware accessibility description and a stable Compose test tag.

## Regression coverage

Added `studyLogMarkVisibleResolvedRespectsSearchAndPreservesHiddenEntries` to `StudyQuestionFormatRenderingTest`. It creates a matching unresolved record, an already-resolved matching record, and an unresolved record hidden by the search. The test asserts only the matching unresolved ID is sent to `onMarkResolved`.

Added `tools/verify_v32_study_log_mark_visible_resolved.py` (11 source-contract checks) to Android CI.

## Verification

- All 14 Study Log source verifiers passed: **152/152 checks**.
- `verify_study_failure_log.py`: 13/13.
- `verify_study_format_rendering.py`: 33/33 source checks.
- `verify_release_2_1_24.py`, `verify_backup_schema_15.py`, `verify_v2_source_integrity.py`, and `verify_v3_final_acceptance.py` passed their static gates. The latter two explicitly retain their Android/runtime limitations.
- `python3 -m compileall -q tools` exited 0. The Python runtime emitted unrelated spreadsheet warmup diagnostic text to stderr; no compile error was reported.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run. The Compose regression is wired into GitHub Actions but has not yet executed. The toolchain bootstrap was attempted; it stopped because JDK 17 is missing and the current process is non-root, so the script cannot install it through APT. OpenJDK 21 is present; no Gradle wrapper/global Gradle, Android SDK or ADB is available.

## Protected constraints

Preserve app version 2.1.24 / versionCode 28, Room schema 17, backup schema 15, migrations, package/signing identity, offline-first behavior, FSRS/scheduling, the 3,000 ms required-payload timeout, full-width overlay navigation and original project plan. No database schema, migration, backup, scheduling or release identity changes. Intermediate phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_30_STUDY_LOG_RESET_VIEW.md`

# V3.2 Batch 41.7.30 — Study Log reset view and visible count (2026-12-09)

## Change

Added a compact `Showing n of total entries` status row to Study Log. Its accessibility semantics announce both values and its stable test tag supports UI regression checks. When any view option is active (search, resolution filter, unread-only filter, or oldest-first sort), a `Reset view` action appears. It clears the search, restores the All resolution filter, disables unread-only mode, and restores newest-first ordering. The action changes only local presentation state; it does not invoke read, unread, resolve, retry, or deletion callbacks.

## Regression coverage

Added `studyLogResetViewClearsSearchFiltersAndSortWithoutMutatingEntries` to `StudyQuestionFormatRenderingTest`. It checks the visible count before and after narrowing, applies search and sorting, resets the view, confirms all entries return and newest-first is restored, and verifies read/resolved state and mutation callbacks remain unchanged.

Added `tools/verify_v32_study_log_reset_view.py` (14 source-contract checks) to `.github/workflows/android-apk.yml`.

## Verification

All 15 Study Log source verifiers passed: **166/166 checks**. `python3 -m compileall -q tools` passed. These are host-side source checks only. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run. The Compose regression is wired into GitHub Actions and still requires CI execution.

## Protected constraints

Preserve app version 2.1.24 / versionCode 28, Room schema 17, backup schema 15, migrations, package/signing identity, offline-first behavior, FSRS/scheduling, the 3,000 ms required-payload timeout, full-width overlay navigation, and the original `StudyForge_Plan.txt` checksum. No database schema, migration, backup, scheduling or release-identity changes. Intermediate phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_31_STUDY_LOG_REOPEN_RESOLVED.md`

# V3.2 Batch 41.7.31 — Study Log reopen resolved entries

## Change

Resolved Study Log entries now expose a `Reopen` action. Reopening sets only `isResolved = 0`; it preserves the existing read/unread state and does not retry the question, delete diagnostics, modify review history, or touch FSRS scheduling.

When the current search/filter result is a narrowed subset containing resolved entries, a `Reopen visible (n)` bulk action reopens only resolved IDs in `visibleLogs`. This composes with resolution, unread, search and sort filtering. Per-entry and bulk actions have state/count-aware accessibility descriptions and stable test tags.

The new `StudyDao.reopenStudyFailureLog` Room query changes only the existing `isResolved` column. No schema or migration change is required. The new Compose regression verifies filtered bulk targeting, per-entry reopening, and preservation of read-state callbacks and hidden records. `tools/verify_v32_study_log_reopen_resolved.py` (12 checks) is wired into Android CI. The existing retry/accessibility verifier was updated to require both resolve and reopen semantics.

## Verification

- New reopen-resolved source verifier: 12/12.
- Study Log retry/accessibility verifier: updated for conditional resolve/reopen labels; rerun result recorded in the batch log.
- All other focused Study Log source verifiers were run against this cumulative source.
- `python3 -m compileall -q tools` passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. GitHub Actions must compile the DAO/UI changes and execute `studyLogCanReopenResolvedEntriesWithoutChangingReadStateOrOtherEntries` plus the full connected suite.

## Preserved constraints

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and the original plan checksum remain unchanged. User defers personal testing of intermediate patches until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_32_STUDY_LOG_EXPAND_VISIBLE_DETAILS.md`

# V3.2 Batch 41.7.32 — Expand/collapse visible Study Log details

## Change

The Study Log bulk-action row now includes `Expand visible details` and `Collapse visible details`. Expansion state is tracked by stable log-entry ID. Expanding applies only to IDs in the current `visibleLogs` result; collapsing removes only those visible IDs and preserves expansion state for entries currently hidden by search or filters. The existing per-entry Show/Hide details action remains available and continues to expose state-aware accessibility descriptions.

The visible-details action has a stable Compose test tag and count-aware accessibility descriptions. A new Compose regression verifies bulk expansion, bulk collapse, and subsequent individual expansion. The existing expandable-details source verifier was updated to validate the new ID-set state model. `tools/verify_v32_study_log_expand_visible_details.py` (11 checks) is wired into Android CI.

No database, backup, review-history, FSRS, scheduling, retry, or diagnostic-record behavior changes.

## Verification

- All 17 focused Study Log source verifiers passed; 189 checks total.
- New visible-details verifier: 11/11.
- Updated existing expandable-details verifier: 10/10.
- `python3 -m compileall -q tools` passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. GitHub Actions must compile the changes and execute `studyLogCanExpandAndCollapseOnlyCurrentlyVisibleDetails` plus the full connected suite.

## Preserved constraints

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and the original plan checksum remain unchanged. User defers personal testing of intermediate patches until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_33_STUDY_LOG_FAILURE_CATEGORY_FILTER.md`

# V3.2 Batch 41.7.33 — Study Log failure-category filter

## Change

Added a presentation-only failure-category filter to the Study Log. Available category chips are derived from categories present in the current `logs` collection, display category counts, and include an `All categories` control. Category filtering composes with the existing resolution filter, unread-only filter, text search, and chronological sorting. Selecting an already-selected category toggles it off. The category selection participates in `Reset view`, and the empty state explains how to restore other categories.

The category controls remain available when a previously selected category becomes stale after the underlying list changes, allowing the user to clear that selection. Category chip tags are stable and normalized for Compose tests. Added `studyLogFailureCategoryFilterComposesWithSearchAndCanBeReset` and `tools/verify_v32_study_log_category_filter.py` (13 checks), wired into `.github/workflows/android-apk.yml`. Existing search and unread-filter source verifiers were updated to assert the extended filter pipeline.

No database query, schema, migration, backup, read/resolved state, retry, review-history, FSRS, scheduling, or question-rendering behavior changes. The category filter is in-memory presentation state only.

## Verification

- All 18 focused Study Log source verifiers passed: **202/202 checks**.
- New category-filter verifier: **13/13**.
- Existing search verifier: 13/13; unread filter verifier: 9/9; all other Study Log verifiers passed unchanged.
- `python3 -m compileall -q tools` passed.
- `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- App version remains 2.1.24 / code 28; Room schema remains 17; backup schema remains 15.

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. OpenJDK 21.0.12.1 is present; JDK 17, Gradle/Gradle Wrapper, Android SDK and ADB are unavailable in this environment. GitHub Actions must compile the changes and execute the new Compose regression plus the complete connected suite. Static source checks do not establish Android build/runtime correctness.

## Preserved constraints

App 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum remain unchanged. User defers personal intermediate-patch testing until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_34_STUDY_LOG_TIME_RANGE_FILTER.md`

# V3.2 Batch 41.7.34 — Study Log relative time-range filter

## Change

Added a presentation-only time-range filter to Study Log:

- All time (default), last 24 hours, last 7 days, and last 30 days.
- Each preset displays the number of stored log entries within that range.
- Filtering uses each record's `occurredAt` timestamp and excludes future-dated records from bounded ranges.
- Time filtering composes with resolution, unread-only, failure-category and text-search filters; sorting remains the final presentation step.
- Reset view restores All time alongside the existing filter/search/sort reset behavior.
- A dedicated empty state explains how to widen the selected time range.
- Added stable test tags and Compose regression coverage for range/category/search composition, reset, and protection of read/resolved records.

## Scope and invariants

This is local presentation state only. It does not mutate Study Log records, read/resolved state, retry behavior, cleanup, database schema, backup schema, migrations, FSRS, review scheduling, question loading, app version, package/signing identity, or navigation. All time remains the default so existing entries remain visible unless the user selects a bounded range.

## Verification

- 19 focused Study Log source verifiers: 218/218 checks passed.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. The Compose regression and Android build remain pending GitHub Actions.

---

### Original file: `V3.2_BATCH_41_7_35_STUDY_LOG_FAILURE_INSIGHTS.md`

# V3.2 Batch 41.7.35 — Study Log failure frequency insights

## Scope

Adds a collapsed-by-default, presentation-only Failure insights panel to Study Log. It reports counts by failure category and identifies recurring question IDs (two or more log records), ordered by descending occurrence count with deterministic tie-breaking. The panel shows the four most frequent categories and up to five recurring questions, including a short prompt and the categories observed for that question. The panel is based on the complete in-memory `logs` list and is independent of the active list filters; it does not change the visible log set.

## Safety and compatibility

- No Room entity, DAO, schema, migration, backup, or persisted preference changes.
- No retry, read/resolved, question content, FSRS, or scheduling mutation.
- Existing search, category, resolution, unread, time-range, sorting, bulk actions, and reset behavior are unchanged.
- Insights are collapsed by default and have accessible expand/collapse semantics and stable test tags.

## Verification

- Added `tools/verify_v32_study_log_failure_insights.py` (14 static source-contract checks), wired into `.github/workflows/android-apk.yml`.
- Added Compose instrumentation regression `studyLogFailureInsightsShowCategoryFrequencyAndRecurringQuestionsWithoutMutatingLogs`.
- Android compilation and instrumentation were not run locally because the environment does not provide Gradle/Wrapper or Android SDK/ADB; GitHub Actions remains the Android verification gate.

---

### Original file: `V3.2_BATCH_41_7_35_VERIFICATION_REPORT.md`

# Batch 41.7.35 verification report

- Feature verifier: `python3 tools/verify_v32_study_log_failure_insights.py` — 14/14.
- Study Log verifier suite: all 20 `tools/verify_v32_study_log_*.py` scripts passed.
- Python syntax: `python3 -m compileall -q tools` — passed.
- Current release verifier: `tools/verify_release_2_1_24.py` — passed.
- Source integrity: `tools/verify_v2_source_integrity.py` — passed (current version/code, Room 17, backup 15, migrations, FSRS-6 and CI contracts).
- V3 paging foundation: `tools/verify_v3_paging_foundation.py` — passed.
- Navigation layout: `tools/verify_navigation_layout.py` — passed.
- Study format source verifier: `tools/verify_study_format_rendering.py` — 33/33.
- `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` (unchanged).
- Toolchain: OpenJDK 21.0.12.1; Gradle, Wrapper, Android SDK, and ADB unavailable. Android build/lint/unit/instrumentation/emulator/device checks were not run.
- Historical scripts hard-coded to older release/schema versions are archival and not applicable to current 2.1.24 / backup schema 15; current release/source-integrity verifiers pass.

---

### Original file: `V3.2_BATCH_41_7_36_STUDY_LOG_SUMMARY_EXPORT.md`

# V3.2 Batch 41.7.36 — Privacy-conscious Study Log summary export

## Scope

Adds a second clipboard export action, `Copy summary`, alongside the existing full `Copy visible (n)` diagnostics export. The summary uses the current filtered `visibleLogs` set, so active search, category, time-range, unread, resolution and sorting choices are respected.

The aggregate-only summary includes the exact entry count, earliest/latest occurrence timestamps, read/unread and resolved/unresolved totals, deterministic failure-category frequencies, and the number of recurring question groups (two or more records). It deliberately does not emit question IDs, prompts, failure messages, subject names or chapter names. Question IDs are used only in memory to count distinct recurring groups; they are not included in the exported text. The existing full diagnostics export remains available and unchanged in scope.

## Safety and compatibility

- No Room entity, DAO, schema, migration, backup or persisted preference changes.
- No retry, read/resolved, question content, FSRS or scheduling mutation.
- Summary export is clipboard-only and presentation-only.
- Summary export follows the currently visible filtered list; it does not export hidden records.
- Existing full diagnostics export remains available for users who intentionally need detailed support data.
- Empty input is handled with explicit zero counts and `Date range: no entries` by the formatter.

## Verification

- Added `tools/verify_v32_study_log_summary_export.py` (15 static source-contract checks), wired into `.github/workflows/android-apk.yml`.
- Added Compose regression `studyLogCopiesAggregateSummaryWithoutQuestionContentOrIdentifiers`, which checks aggregate counts, date range, category frequency and omission of question IDs/prompts/messages.
- Updated the existing bulk-export verifier for the clearer `Copy full diagnostics` accessibility description.
- All 21 focused Study Log source verifiers passed, including the new verifier and updated bulk-export verifier; `python3 -m compileall -q tools` passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Android Kotlin/Compose compilation, lint, JUnit and instrumentation were not run locally because Gradle/Wrapper and Android SDK/ADB are unavailable. GitHub Actions must compile the UI/test changes and execute the new Compose regression plus the full connected suite.

---

### Original file: `V3.2_BATCH_41_7_37_STUDY_LOG_FAILURE_TRENDS.md`

# V3.2 Batch 41.7.37 — Study Log failure trends

## Scope

Adds an aggregate trend section inside the existing collapsed-by-default Study Log Failure insights panel. It compares the current rolling seven-day period (six complete UTC days plus today through the current instant) with the immediately preceding seven-day period. It shows seven daily counts, an increasing/decreasing/unchanged comparison, and up to three deterministic failure-category counts for the current period. Future-dated records are excluded. Trend aggregates use all in-memory Study Log entries and are explicitly independent of the list filters below; the existing failure insights, filters and exports remain available.

The current seven-day window is seven UTC calendar-day buckets (the six preceding UTC days plus today through the current instant), compared with the immediately preceding seven UTC calendar days. The trend builder is a pure presentation helper. It does not mutate records, persist trend data, expose question IDs/prompts/messages, or change retry, read/resolved, database, FSRS or scheduling behavior.

## Compatibility

- No Room entity, DAO, schema, migration, backup or preference changes.
- App version remains 2.1.24 / code 28; Room schema remains 17; backup schema remains 15.
- Existing full-width Study layout and overlay navigation are unchanged.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification

- Added Compose regression `studyLogFailureTrendsCompareSevenDayPeriodsAndShowCategoryCounts`.
- Added `tools/verify_v32_study_log_trends.py` (14 static source-contract checks), wired into Android CI.
- All 22 focused Study Log source verifiers passed (150/150 checks); Python `compileall` passed. Adjacent format rendering (33/33), navigation, release metadata, backup schema, V3 paging and source-integrity checks passed.
- Android Kotlin/Compose compilation, lint, JUnit and instrumentation were not run locally because Gradle/Wrapper and Android SDK/ADB are unavailable. GitHub Actions must compile the UI/test changes and execute the new Compose regression plus the full connected suite.

---

### Original file: `V3.2_BATCH_41_7_38_STUDY_LOG_CATEGORY_TRENDS.md`

# V3.2 Batch 41.7.38 — Study Log category comparisons and recurring-category alerts

## Scope

Extends the existing collapsed-by-default Study Log Failure insights panel with category-specific comparison across the current and preceding seven-day UTC windows. Each category present in either period receives current and previous counts plus a derived delta. Categories are ordered deterministically by current-period count, then change, then category name; the UI shows up to three comparison rows. Categories absent from the current period remain visible with a current count of zero when they occurred in the previous period.

Adds a small `Recurring failure-category alerts` section for categories with at least two failures in the current seven-day period. Each alert labels the category as increasing, decreasing or unchanged relative to its previous-period count. This is an aggregate diagnostic cue, not an automated diagnosis or notification. Existing question-level recurring insights remain unchanged.

All aggregates use the complete in-memory Study Log list, independent of active list filters. The comparison helper is presentation-only and does not mutate records, persist state, or change retries, read/resolved state, question content, database behavior, FSRS or scheduling.

## Regression coverage

- Extended Compose regression `studyLogFailureTrendsCompareSevenDayPeriodsAndShowCategoryCounts` to cover a stable overall total with a rising category, a stable category, and a category present only in the previous period.
- Added `tools/verify_v32_study_log_category_trends.py` (15 source-contract checks) and wired it into Android CI.
- Updated the existing trend verifier for the adjusted comparison fixture.

## Compatibility

- No Room entity, DAO, schema, migration, backup or preference changes.
- App remains 2.1.24 / code 28; Room schema 17; backup schema 15.
- FSRS, scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width Study layout and overlay navigation are unchanged.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Verification

See `BUILD_BATCH41_7_38_VERIFICATION_REPORT.md` and `BUILD_BATCH41_7_38_STATIC_CHECKS.log`. Static verifiers and Python compileall passed. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally because Gradle/Wrapper and Android SDK/ADB are unavailable. GitHub Actions must compile the changes and execute the Compose regression and full connected suite.

---

### Original file: `V3.2_BATCH_41_7_39_STUDY_LOG_RECURRING_PATTERNS.md`

# V3.2 Batch 41.7.39 — Study Log recurring failure patterns

## Change

Extended the existing collapsed-by-default Study Log Failure insights panel with a distinct **Recurring failure patterns** section. It groups records by the exact `(questionId, failureCategory)` pair, includes only pairs with at least two occurrences, and orders them deterministically by descending count, latest occurrence, question ID, then category. Each displayed row shows the category, occurrence count, short question ID and latest occurrence time; at most five patterns are displayed.

This complements (rather than replaces) the existing question-level recurring summary and category-level trend comparisons. It distinguishes a question that repeatedly fails for the same reason from one whose failures span different categories. Aggregation uses the full in-memory log list, independent of active list filters. It is presentation-only and does not change records, read/resolved state, retry behavior, persistence, Room schema, FSRS or scheduling.

## Regression coverage

Added Compose instrumentation test `studyLogRecurringFailurePatternsGroupByQuestionAndCategory`. Its fixture verifies that two TIMEOUT records for the same question form one recurring pattern, while a different category for that question and the same category for another question do not inflate that group. It checks the latest timestamp and confirms read/resolved states remain unchanged. Added `tools/verify_v32_study_log_recurring_patterns.py` (15 source-contract checks) and wired it into `.github/workflows/android-apk.yml`.

## Verification performed

- All 24 `tools/verify_v32_study_log_*.py` focused source verifiers: **291/291 checks passed**.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Environment inspection: OpenJDK 21.0.12.1 is present; JDK 17, Gradle executable, Gradle Wrapper, Android SDK and ADB are not available. No Android build or instrumentation command was run.

## Required follow-up / limits

GitHub Actions must compile the Kotlin/Compose source and execute the new Compose regression plus the existing connected suite. Android lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device behavior are not claimed as passed locally. User has deferred personal intermediate-patch testing until consolidated V3.10 acceptance; do not request an intermediate phone test.

Preserved: app version 2.1.24 / version code 28, Room schema 17, backup schema 15, migrations, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, FSRS/scheduling and the original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_40_STUDY_LOG_RECURRING_SUMMARY_EXPORT.md`

# V3.2 Batch 41.7.40 — Study Log recurring-pattern summary export

## Change

Extended the privacy-conscious `Copy summary` export with two recurrence aggregates computed from the currently visible Study Log entries:

- `Recurring question/category patterns (2+ failures)`: count of distinct `(questionId, failureCategory)` pairs with at least two occurrences.
- `Recurring failure categories (2+ entries)`: count of categories with at least two visible occurrences, followed by deterministic category/count rows.

The export continues to report entry count, date range, read/resolved totals, recurring question-group count and full category frequencies. Empty summaries now explicitly report zero recurring question/category patterns and zero recurring categories. Category labels and aggregate counts are included, but question IDs, prompts, messages, subject/chapter labels and pair identities are not. The action continues to summarize `visibleLogs`, so active search and filters define the export scope. The full diagnostics export is unchanged.

## Regression coverage

Extended Compose regression `studyLogCopiesAggregateSummaryWithoutQuestionContentOrIdentifiers` to assert the new pair recurrence count, recurring-category count and repeated category aggregate row. Extended `tools/verify_v32_study_log_summary_export.py` from 15 to 19 source-contract checks, including empty-state recurrence output and privacy constraints. The existing verifier remains wired into `.github/workflows/android-apk.yml`.

## Verification

- Study Log source-contract verifiers: run as a complete set; see `BUILD_BATCH41_7_40_STATIC_CHECKS.log`.
- `python3 -m compileall -q tools`: run; see verification report.
- `StudyForge_Plan.txt` SHA-256 must remain `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks are not claimed locally because Gradle/Wrapper, Android SDK and ADB are unavailable. GitHub Actions must execute them.

## Preserved invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum remain unchanged. No persistence or database changes. User defers personal intermediate-patch testing until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_41_STUDY_LOG_INVESTIGATION_TIMELINE.md`

# V3.2 Batch 41.7.41 — Study Log recurring incident investigation timeline

## Change

Extended the expanded-by-default-on-demand Study Log Failure insights panel with a **Recurring incident timeline**. It groups records by the exact `(questionId, failureCategory)` pair and includes only groups with at least two occurrences. Each group reports its total occurrences, first and latest timestamps, resolved/unresolved counts, and the latest three timestamps in chronological order. Up to five incident groups are shown, ordered deterministically by latest occurrence descending, count descending, question ID and category. A dedicated empty state appears when no repeated incident group exists.

The timeline is presentation-only and computed from the current in-memory Study Log records independently of list filters. It does not mutate records, change read/resolved state, persist timeline state, retry questions or affect FSRS scheduling. Existing recurring-pattern summaries and diagnostics exports are unchanged.

## Regression coverage

Added Compose regression `studyLogInvestigationTimelinePreservesChronologyAndResolutionCounts`. It checks exact question/category grouping, chronological ordering, first/latest timestamps, the three-event sequence, resolved/unresolved totals, UI rendering and preservation of source read/resolved flags. Added `tools/verify_v32_study_log_investigation_timeline.py` (16 source-contract checks) and wired it into `.github/workflows/android-apk.yml`. Updated the existing Study Log sort verifier to account for the timeline helper's additional deterministic timestamp/ID ordering.

## Verification

- Study Log source verifiers: 25 scripts, 311/311 checks passed.
- `python3 -m compileall -q tools`: passed.
- `python3 tools/verify_study_format_rendering.py`: 33/33 passed.
- Navigation layout, release 2.1.24, V2 source-integrity, backup schema 15 and V3 paging foundation checks passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Android/toolchain status

The documented bootstrap script was attempted with the official Android command-line-tools archive URL. It timed out after 90 seconds during `apt-get update` while Debian repositories repeatedly returned `Ign`. Environment inspection shows OpenJDK 21.0.12.1, but no JDK 17, Gradle executable, Gradle Wrapper, Android SDK or ADB. Therefore Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. GitHub Actions remains required to compile the app and execute the new Compose regression and full connected suite.

## Preserved invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migration chain, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum remain unchanged. No database migration or persistence behavior was added. User personal testing remains deferred until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_42_STUDY_LOG_INVESTIGATION_NAVIGATION.md`

# V3.2 Batch 41.7.42 — Study Log recurring-incident investigation navigation

## Change

Extended the Study Log recurring-incident timeline with an actionable investigation workflow. Each repeated exact `(questionId, failureCategory)` group now has an **Investigate latest** action. Selecting it clears only the presentation filters/search/sort that could hide related records, then opens a compact navigation strip for that incident. Previous/Next moves chronologically across every matching log record, including occurrences outside the latest-three timestamp preview. The requested record is brought into view and highlighted; the strip reports the selected occurrence position and identifies the latest occurrence. Close exits the investigation navigation.

The selected incident identity and occurrence index are local Compose presentation state. Navigation does not mark records read, resolve/reopen failures, retry questions, mutate Room data, persist investigation state, or affect FSRS/scheduling. The incident helper now retains occurrence IDs in addition to timestamps so navigation targets stable records. Existing timeline summary, recurrence grouping, filters, exports and default-collapsed insights behavior remain intact.

## Regression coverage

- Extended `studyLogInvestigationTimelinePreservesChronologyAndResolutionCounts` to verify stable occurrence IDs.
- Added `studyLogInvestigationNavigationOpensLatestAndMovesAcrossRelatedRecords`, covering latest-first entry, filter reset, previous/next traversal across three records, target highlighting, close behavior and preservation of read/resolved flags.
- Added `tools/verify_v32_study_log_investigation_navigation.py` (15 source-contract checks), wired into `.github/workflows/android-apk.yml`.
- Updated the existing timeline verifier for retained occurrence IDs and the sort verifier for the additional chronological ordering expression.

## Verification

- Focused Study Log source verifiers: 26 scripts, **328/328 checks passed**.
- `python3 -m compileall -q tools`: passed.
- Study question format rendering source verifier: **33/33**.
- Navigation layout, release 2.1.24, backup schema 15, V2 source-integrity and V3 paging foundation checks passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Android/toolchain status

Environment recheck: OpenJDK 21.0.12.1 is present; no JDK 17, Gradle executable, Gradle Wrapper, Android SDK or ADB is available (`ANDROID_HOME`/`ANDROID_SDK_ROOT` unset). The previous documented bootstrap attempt remains blocked by Debian repository timeouts; no repeated large download was attempted. Therefore Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run. The new Compose regression is wired into Android CI and must execute there.

## Preserved invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migration chain, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum remain unchanged. User personal testing remains deferred until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_43_STUDY_LOG_INCIDENT_COMPARISON.md`

# V3.2 Batch 41.7.43 — Study Log recurring-incident comparison

## Change

Added a read-only comparison workflow to the existing Recurring incident timeline. Users can select up to two recurring `(questionId, failureCategory)` incidents. Selecting a third replaces the oldest selection; selecting an already-selected incident removes it. The comparison reports each incident's occurrence count, resolved/unresolved counts, elapsed span between first and latest occurrence, and a deterministic persistence conclusion: higher occurrence count wins; when counts tie, the longer elapsed span wins; otherwise the incidents are tied. The comparison can be cleared without changing the underlying log records.

Also corrected the privacy-conscious summary export's recurring-question-group value to emit the numeric group count rather than Kotlin's list representation. The existing Compose summary-export regression already expects the numeric output.

No database migration, persistence change, retry behavior, read/resolved state transition, FSRS/scheduling, timeout, release identity or navigation layout change.

## Regression coverage

- Added `studyLogRecurringIncidentsCanBeComparedWithoutChangingRecords`, covering selection of two incidents, one-selection guidance, occurrence/resolution/span comparison, persistence conclusion, clear behavior, and preservation of read/resolved flags.
- Added `tools/verify_v32_study_log_incident_comparison.py` (13 source-contract checks), wired into `.github/workflows/android-apk.yml`.
- Existing summary-export verifier and Compose regression now cover the numeric recurring-question-group count.

## Verification

- Focused Study Log source verifiers: 27 scripts, **341/341 checks passed**.
- `python3 -m compileall -q tools`: passed.
- Study question format-rendering source verifier: **33/33**.
- Navigation layout, release 2.1.24, backup schema 15, V2 source-integrity and V3 paging foundation checks passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Android/toolchain status

OpenJDK 21.0.12.1 is available; JDK 17, Gradle executable/Wrapper, Android SDK and ADB are unavailable in this environment. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run. The new Compose regression is wired into Android CI and must execute there. No claim of Android build/runtime success is made.

## Preserved invariants

App 2.1.24/code 28, Room schema 17, backup schema 15, migration chain, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum remain unchanged. Personal phone testing remains deferred until V3.10. V4 remains planning-only; V3 acceptance remains open.

---

### Original file: `V3.2_BATCH_41_7_44_STUDY_LOG_FINAL_POLISH.md`

# V3.2 Batch 41.7.44 — Study Log final completion and polish

## Scope

This is the second and final planned comprehensive Study Log update, following Batch 41.7.43. It closes the planned Study Log work rather than creating another incremental feature sequence.

## Implemented

- Added a custom date-range filter with start and end dates entered as `YYYY-MM-DD` local calendar dates.
- The selected end date is inclusive: filtering uses the local start of the start date through (but not including) the local start of the day after the end date. This handles local timezone and daylight-saving boundaries using `java.time`.
- Custom date filtering composes with resolution, unread, failure category, search and sort filters, and therefore also controls both full and privacy-conscious visible-entry exports.
- Partial, malformed, impossible, reversed, and out-of-supported-range dates are rejected. An invalid/partial custom range shows no entries rather than silently falling back to an unfiltered list.
- Added an independent Clear custom dates action; quick relative-time presets clear custom dates; Reset view clears custom dates together with all other view state; investigating an incident also clears custom dates so the target is not hidden.
- Added empty/active/error guidance and stable UI test tags for custom date entry and status.
- Hardened transient incident UI state: if deletion or record updates remove a recurring incident from the timeline, stale comparison selections are pruned and an investigation navigator for that incident closes. This affects presentation state only.
- Preserved existing bulk-action scoping: bulk resolution/reopen/read-state actions only operate on the currently narrowed visible subset where their existing controls are offered. Existing Mark all read behavior remains intact.

## Regression coverage

- Added `studyLogCustomDateRangeIsInclusiveComposesWithFiltersAndResets`.
- Added `studyLogInvalidCustomDateRangeDoesNotSilentlyShowUnfilteredEntries`.
- Added `tools/verify_v32_study_log_final_polish.py` (20 source-contract checks), wired into `.github/workflows/android-apk.yml`.
- Standalone Kotlin 1.9.0/JRE 21 smoke-tested the date-range helper in `Asia/Karachi`: valid inclusive range, correct local-day boundaries, reversed range, impossible date and incomplete range (5/5).

## Verification

- Focused Study Log verifiers: **28 scripts, 361/361 checks passed**.
- `python3 -m compileall -q tools`: passed.
- Study question format-rendering verifier: **33/33**.
- Navigation layout verifier: passed.
- Release 2.1.24 verifier: passed.
- Backup schema 15 verifier: passed.
- V2 source-integrity verifier: passed; its instrumentation limitation remains explicit.
- V3 paging foundation verifier: passed.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Full command output: `BUILD_BATCH41_7_44_STATIC_CHECKS.log`.

## Android/toolchain gates not run

OpenJDK 21.0.12.1 and `kotlinc-jvm 1.9.0` are available. JDK 17, Gradle executable/Wrapper, Android SDK and ADB are unavailable. The standalone helper smoke does **not** compile the Android/Compose app. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were **not run**. GitHub Actions remains required to compile the app and execute the Compose regressions.

## Protected project state

App version 2.1.24/code 28, Room schema 17, backup schema 15, migration chain, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original project-plan checksum remain unchanged. No database migration or persistence behavior was added. User defers personal intermediate-patch testing until V3.10. V4 remains planning-only; V3 acceptance remains open.

## Study Log closure

The planned Study Log feature sequence is complete at Batch 41.7.44. Do not create more routine Study Log batches unless a concrete defect is found by CI, milestone verification or user acceptance. Remaining V3 work and V3.10 acceptance continue separately.

---

### Original file: `V3.2_BATCH_41_7_4_DERIVATION_RETRY_UI_REGRESSION.md`

# V3.2 Batch 41.7.4 — Required Derivation retry regression

## Trigger

GitHub Actions completed the `:app:connectedDebugAndroidTest` job with one Compose instrumentation failure: `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried`. The condition did not become true within the test's 10-second `waitUntil` window. The other 31 tests in the 32-test job passed.

## Investigation

The production renderer already classifies Derivation, Image Occlusion and Numerical payload failures as required-content errors. It preserves a visible Retry action for those types, while ordinary Flashcard/MCQ/etc. content-block failures remain non-blocking. That separation is intentional and remains unchanged.

The previous Derivation test used a text-only lookup for the Retry control and, after retry, returned an empty content list. This did not prove that a valid structured Derivation payload was restored and rendered.

## Changes

- Added stable Compose test tags to the required-content error message and Retry button. These tags do not change visible styling or interaction.
- Reworked `failedRequiredDerivationContentCanBeRetried` so the first payload read fails, the test waits for the actual tagged Retry action, and the second read returns a valid serialized `DERIVATION` block.
- The test now verifies that the error state is removed and the interactive `Derivation practice` step, title and prompt return after retry.
- Extended `verify_study_format_rendering.py` to guard the test tags and the successful structured-payload recovery assertion.

## UI review

Inspected the current navigation and Study composition in `StudyForgeApp.kt` and `StudyScreens.kt`:

- The approved file-manager-style overlay navigation remains in place. There is no permanent NavigationRail or bottom navigation, so Library and Study retain their full content width.
- The global three-dot menu floats at the top-right on Study; the Study-specific three-dot menu is at the top-left and contains Review/Numerical Practice, queue modes and saved-session actions.
- The Study question flow remains one card at a time in a vertically scrollable workspace. The active question's scroll position is reset to the top on question change; there is no fixed bottom action bar.
- These findings are a source/layout review only. No emulator screenshot or physical-device rendering check was possible in this environment. On-device validation should specifically check the two overlay-menu anchors, full-width Library rows, long Derivation content and rapid Next transitions.

## Verification

- `verify_study_format_rendering.py`: 25/25.
- `verify_study_question_loading.py`: 19/19.
- `verify_study_ui_performance.py`: passed.
- `verify_navigation_layout.py`: passed.
- Derivation practice/integrity/editor verifiers: 21/21, 11/11 and 15/15.
- All 79 non-benchmark Python commands in `.github/workflows/android-apk.yml`: passed in four bounded groups.
- `python3 -m compileall -q tools`: passed.
- The scalability benchmark was intentionally not rerun because this batch changes only Compose UI semantics and instrumentation assertions; no database or performance-sensitive data path changed.

## Not verified

The environment has no Gradle executable or wrapper, Android SDK or ADB. Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, `:app:connectedDebugAndroidTest`, APK assembly and physical-device UI testing were not run locally. The reported CI timeout is not considered closed until GitHub Actions reruns this batch and the Derivation retry test passes.

## Protected invariants

No schema, migration, backup, FSRS/scheduling, app version, package/signing identity, offline-first behavior or product navigation architecture changes. Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

### Original file: `V3.2_BATCH_41_7_5_DERIVATION_RETRY_DIAGNOSTICS.md`

# V3.2 Batch 41.7.5 — Derivation retry failure isolation and CI report retention

## Trigger and confirmed evidence

The supplied GitHub Actions log archive confirms `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried` fails at `StudyQuestionFormatRenderingTest.kt:124`. The failed condition combines two independent facts: the content loader has been invoked (`attempts >= 1`) and the Retry semantics node is visible. The log does not establish which half is false. The other 31/32 connected tests passed, including all other question-format rendering tests and all 16 Room runtime tests.

The emulator-console warning is non-fatal in this run: the emulator proceeded to execute all 32 tests. The failure is the Compose `waitUntil` timeout, not Kotlin compilation or emulator startup.

## Changes

- Split the combined Derivation retry wait into two explicit waits: first confirm the injected content loader was invoked, then confirm the tagged Retry action was published by the UI. This preserves the required retry behavior and makes the next CI failure identify the failing stage precisely.
- Added an `if: always()` GitHub Actions artifact-upload step immediately after the connected Android test step. It retains connected-test XML results, the HTML report, and additional emulator output for 14 days, including when the test step fails.
- Extended `verify_study_format_rendering.py` to guard both diagnostic stages and the CI report-upload contract.

## Verification

- `python3 tools/verify_study_format_rendering.py`: 27/27.
- `python3 -m compileall -q tools`: passed.
- The uploaded log archive was inspected; the failure location is line 124 of the test and all other 31 tests passed.

## Important limitation

This batch does **not** claim the runtime retry defect is fixed. The available archive contains only the Gradle build log and runner diagnostics, not the XML/HTML test report or Compose hierarchy. This change isolates the exact failing stage and ensures the next Actions run retains the detailed report. No Gradle executable/wrapper or Android SDK/ADB is available in this environment, so Android compilation, lint, unit tests, Room instrumentation and connected Compose tests were not rerun locally. The next GitHub Actions run must pass the Derivation retry test before the issue is closed.

## Protected invariants

No production Kotlin, database schema, migrations, backup schema, FSRS/scheduling, app version/code, signing/package identity, offline-first behavior, question-format retry contract or approved overlay navigation was changed. Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

### Original file: `V3.2_BATCH_41_7_6_DERIVATION_RETRY_TEST_DETERMINISM.md`

# V3.2 Batch 41.7.6 — Derivation retry test determinism

## Trigger and evidence

The user supplied the GitHub Actions artifact `StudyForge-android-connected-test-reports.zip`. The XML report records 32 connected tests, 1 failure, and 0 errors. The failure is `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried`, at `StudyQuestionFormatRenderingTest.kt:128`, with `ComposeTimeoutException: Condition still not satisfied after 4000 ms`. The preceding wait for `attempts >= 1` passed. The remaining 31 tests passed, including all 16 Room runtime tests.

The per-test logcat contains the same Compose timeout and no separate application crash or exception explaining it. The emulator ran the suite; its console warning was not the failure.

## Source finding

The test loader previously threw only when `attempts.incrementAndGet() == 1`, then returned a valid Derivation block on any subsequent call. This makes the intended failure transient. If the Compose hydration effect is restarted and the injected loader is called again before the Retry UI is observed, a later automatic call can succeed and make the Retry button disappear. The XML proves the loader was invoked but does not record the exact number of invocations, so this is the concrete test-fixture race enabled by the source, not a claim that the report directly logged a second call.

The test helper's expected text is the base question prompt, which is intentionally available while supplemental content loads. It does not wait for the Derivation step before the failure check.

## Changes

- Changed the injected loader to keep returning the temporary failure while `allowSuccessfulRetry` is false, regardless of how many automatic hydration attempts occur.
- The test enables successful loading immediately before clicking the tagged Retry control.
- Added an assertion that the real Derivation step is absent before retry; after retry, the test still verifies the Retry UI disappears and the serialized Derivation step is rendered.
- Updated the focused renderer verifier to guard the persistent-failure fixture, explicit retry gate, and pre-retry absence assertion.
- Kept the Batch 41.7.5 GitHub Actions artifact upload, which preserves XML/HTML reports and emulator output for 14 days.

No production Kotlin behavior or dependencies changed. No schema, migration, backup, FSRS/scheduling, version, package/signing identity, or navigation changes.

## Verification

- `python3 tools/verify_study_format_rendering.py`: 29/29.
- `python3 -m compileall -q tools`: passed.
- ZIP integrity: passed.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose instrumentation and APK assembly were not run locally because this environment has no Gradle executable/wrapper or Android SDK/ADB. GitHub Actions remains the runtime gate.

## Acceptance condition

Push this batch and rerun GitHub Actions. The issue is not closed until `failedRequiredDerivationContentCanBeRetried` passes in the connected emulator run. If it fails, the retained report artifact should identify the updated assertion line and failure stage.

## Protected invariants

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

### Original file: `V3.2_BATCH_41_7_7_STUDY_LOADING_RETRY_UI_FIX.md`

# V3.2 Batch 41.7.7 — Study loading and in-place retry UI fix (2026-12-07)

## Trigger and evidence

The user supplied the Batch 41.7.6 project ZIP and the GitHub Actions log archive `logs_128975196812.zip`. The handoff explicitly states that Batch 41.7.6 changed only the Derivation instrumentation fixture; it did not change the production Study loading UI. The new Actions log fails before any Android tests run:

```text
:app:compileDebugAndroidTestKotlin
StudyQuestionFormatRenderingTest.kt:137:73 Unresolved reference 'assertDoesNotExist'.
```

The failing expression used `assertDoesNotExist()` on an `onAllNodesWithText(...)` collection. The collection API is inspected with `fetchSemanticsNodes()`; `assertDoesNotExist()` remains valid for a single-node interaction. The Gradle task-level exception is only the wrapper around this exact Kotlin compiler diagnostic. Emulator shutdown / console messages after the failed task are not the cause.

The earlier loading bug report and Batch 41.6/41.7 handoff describe a separate runtime concern: the parent question could already be visible while its Multipart child rows or required rich content were still waiting. The screen should not imply that the entire question is being reloaded.

## Changes

### Production Study UI

- Keeps the parent question card and prompt rendered while supplemental Derivation/Image Occlusion content or Multipart child parts are loading. No full-card loading replacement was introduced.
- Shows a small in-place spinner and progress indicator inside the affected detail area. Derivation reads `Question is ready. Loading derivation steps…`; Image Occlusion reads `Question is ready. Loading its diagram…`; Multipart has its own `Loading multipart parts…` status.
- On failure, replaces the loading status with a recovery message and a targeted action: `Retry details` for rich content or `Retry parts` for Multipart child rows.
- Retry invalidates only the failed payload cache and error state. It does not discard a healthy other payload or restart the study queue, so the same parent question remains on screen.
- A successful Room query that returns an empty or malformed required Derivation payload is no longer treated as a successful blank load. Missing/invalid required Derivation steps and invalid/missing Image Occlusion image data become explicit recoverable errors.
- Required payload validation that may parse large content or decode image metadata runs on `Dispatchers.Default`; Compose state updates remain on the main coroutine context.
- Existing per-payload bounded 8-second queries, cancellation propagation, visible/next prefetch, concurrent content/parts reads, and Multipart-first commit behavior remain.

### Regression tests and compile correction

- Replaced the invalid collection call at the source of the latest compiler failure with `fetchSemanticsNodes().isEmpty()`.
- Kept the Derivation loader failing until the user-driven Retry click; gates its successful response so the test can assert that the parent card remains visible while its details are actually loading, then verifies the structured Derivation content appears.
- Added equivalent gated Multipart failure/retry coverage: parent prompt stays visible while the parts query retries, then both child prompts render after the response is released.
- Added a missing-required-Derivation-payload case to ensure a successful-but-empty query does not result in a blank, apparently-ready Derivation.
- Retained the optional-content failure rule: a normal Flashcard remains answerable and does not show a required-content Retry action.
- Kept the GitHub Actions `if: always()` connected-test report upload from Batch 41.7.5 so future XML/HTML/logcat artifacts remain available for 14 days.

## Verification

- `python3 tools/verify_study_format_rendering.py`: **32/32 passed**.
- `python3 tools/verify_study_question_loading.py`: **23/23 passed**.
- `python3 -m compileall -q tools`: passed.
- ZIP integrity and checksum manifest: verified for this package.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose instrumentation and APK assembly: **not run**. The local environment still has no Gradle executable/wrapper or Android SDK/ADB. The required bootstrap was attempted, but `apt-get update` timed out against the configured Debian package repositories before the Android toolchain could be installed. A source/static pass is not proof of Android compilation or emulator success.

## User-visible behavior

During a supplemental retry, the app shows the same question and marks only its missing details as loading. Multipart parent prompts remain visible while child rows retry. The app does not replace the entire question with a reload screen. The initial Study queue is a separate operation and still has its own queue-level loading/error state before a question is available.

## Protected invariants

No change to app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, approved overlay navigation, or the original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

## Acceptance gate

Push this batch and run GitHub Actions. First confirm `:app:compileDebugAndroidTestKotlin` passes; then confirm the controlled Derivation and Multipart retry tests, the full connected test suite, Room runtime tests and APK build pass. Install on the user's phone and inspect a slow/failing Derivation and Multipart detail load. Do not treat the issue as closed until Actions and device acceptance confirm the behavior.

---

### Original file: `V3.2_BATCH_41_7_8_TIMED_STUDY_LOADING_AND_FAILURE_LOG.md`

# V3.2 Batch 41.7.8 — Timed Study loading and persistent failure Log

## User-approved behavior

- The user approved automatic skip with retry later and a **3-second** required-payload deadline. The queue card rows are loaded once for the session; rich content and Multipart parts for the visible/next questions are prefetched in batches, so Next does not trigger a full-queue reload.
- When a required question payload (Derivation, Image Occlusion, Numerical template, or Multipart parts) fails or exceeds the deadline, record the failure and remove that question only from the in-memory active study queue. The source question remains in Room; no review is recorded and FSRS is not changed.
- The Log destination is available from the existing app navigation overlay. A small red dot appears on the navigation control and beside the Log destination while unread failures exist.
- Log records include question ID/prompt/type/subject/chapter, failure category, reason, elapsed milliseconds, timestamp, read state and resolved state. Logs persist in Room.
- A Log entry can retry the individual question in an isolated one-question Study queue. The retry reloads only that selected question in an isolated one-question Study queue; the rest of the active queue is not reloaded.

## Failure categories

- `TIMEOUT`: a payload query exceeded 3 seconds.
- `LOAD_ERROR`: the query failed with an exception or other bounded-load failure.
- `RENDER_ERROR`: the query returned data that did not satisfy the required format validation or missing required Multipart parts (Derivation, Image Occlusion, Numerical, Multipart).

Standard question cards with optional supplemental blocks remain usable when those optional blocks fail. The current implementation does not attempt to catch arbitrary Compose renderer crashes globally. It records load failures and required-format payload validation failures at their source, where the question identity and reason are available.

## Persistence

- Added `study_failure_logs` and indexes for `occurredAt` and `isRead`.
- Room schema advances additively from 16 to 17 using `MIGRATION_16_17`.
- Backup JSON schema remains 15; diagnostic logs are local app diagnostics and are not included in user-content backup exports.
- App identity remains 2.1.24 / version code 28.
- Existing question rows, review history, FSRS state, scheduling, collections, signing identity and migrations are preserved.

## Verification

- Question-format renderer source verifier: 31/31.
- Study loading source verifier: 22/22.
- Study failure Log source verifier: 13/13.
- SQLite execution of exact 16->17 migration SQL: passed; existing question row retained and a log row inserted/read.
- Batch 8 readiness: 9/9.
- V3 final acceptance preparation: 11/11 (static only).
- V2 source integrity: passed.
- Python compileall: passed.
- Android Gradle/Kotlin/Compose compilation, Room runtime instrumentation, connected Compose tests, lint, APK assembly and physical-device acceptance were not run. The bootstrap script was attempted; configured Debian APT repositories timed out. Java 21 is present; Gradle, Gradle wrapper, Android SDK and ADB are absent.

## Acceptance checks on GitHub Actions/device

1. Android test Kotlin compilation succeeds.
2. Room 16->17 upgrade succeeds with existing user data intact.
3. Simulate a delayed/failed Derivation, Image Occlusion, Numerical template and Multipart payload: each should be logged and skipped from the active session without FSRS changes.
4. The question remains in Library and can be retried from Log.
5. Successful retry opens only that question and loads its required content.
6. Unread red indicator appears/disappears as logs are read; resolved logs can be cleared.
7. Ordinary optional supplemental-content failure does not incorrectly skip a base question.

Do not call this runtime-accepted until CI and device checks pass.

---

### Original file: `V3.2_BATCH_41_7_9_TIMEOUT_DURATION_FIX.md`

# V3.2 Batch 41.7.9 — Study timeout duration reliability

## Why this batch exists

The supplied Batch 41.7.8 connected Android report contained 37 tests: 36 passed and one failed:
`StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout`, at line 191. The `TIMEOUT` category assertion passed; the elapsed-duration assertion (`durationMillis >= 2,500 ms`) failed.

The failure exposed two timing weaknesses in the regression path: the injected five-second delay inherited the Compose loader coroutine context, and production elapsed duration was calculated from wall-clock time. Wall-clock time can jump and is not the correct source for measuring elapsed intervals.

## Changes

- The Derivation timeout instrumentation test now runs its artificial five-second cancellable delay on `Dispatchers.Default`, keeping the delay independent of Compose/UI-thread scheduling.
- Study content and Multipart load-duration measurements now use Android `SystemClock.elapsedRealtime()` for monotonic elapsed time.
- The test retains both meaningful assertions: failure category must be `TIMEOUT`, and recorded duration must be at least 2,500 ms.
- The actual required-payload deadline remains **3,000 ms**. Automatic skip, persistent Log, individual retry, question persistence, and no-FSRS-update behavior are unchanged.
- Updated the renderer source verifier to guard the background delay and monotonic duration measurement.

## Verification performed

- `python3 tools/verify_study_format_rendering.py`: **32/32**.
- `python3 tools/verify_study_question_loading.py`: **22/22**.
- `python3 tools/verify_study_failure_log.py`: **13/13**.
- `python3 -m compileall -q tools`: exit code 0.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Environment rechecked: Java/Javac 21.0.12.1; no Gradle executable, no Gradle wrapper, no Android SDK/ADB; `/dev/kvm` absent.
- The documented bootstrap script was attempted with a 60-second limit. It timed out during Debian APT repository refresh. Android Gradle/Kotlin compilation, lint, JUnit, Room instrumentation, connected emulator tests, APK assembly, and physical-device tests were **not run**.

## Acceptance status

This is a source-level reliability correction, **not yet Android-runtime verified**. Push the ZIP and rerun GitHub Actions. Confirm `requiredDerivationTimeoutIsLoggedAsTimeout` and the complete connected suite pass before accepting the timeout fix. Do not increase the timeout or change the agreed skip-and-retry behavior.

---

### Original file: `V3.2_BATCH_41_7_STUDY_FORMAT_RENDERER_LOADING_FIX.md`

# V3.2 Batch 41.7 — Study format rendering and non-blocking hydration

Date: 2026-12-03

## User-reported problem

After Batch 41.6, Study could still appear stuck while loading question content. The user asked whether formats were failing to render and requested testing across every question format.

## Root cause found

Batch 41.6 launched rich-content and Multipart-part reads concurrently, but the Study card still treated completion of the rich-content read as a prerequisite for the whole card. The hydration coroutine also awaited the rich-content task before committing the Multipart parts result. Consequently, a stalled optional `question_content_blocks` read could delay otherwise-ready Multipart child content, and the base question renderer did not have to be shown while the supplemental query was pending.

## Changes

- The base Study question card now renders immediately after the queue card is loaded. Optional rich-content blocks enhance the card when available but do not gate the prompt, answer controls, or main renderer.
- Multipart child parts are committed to the UI cache before the optional rich-content task is awaited. A slow rich-content query no longer holds up a completed Multipart parts query.
- Multipart's pending state is local to the parts area (`study-multipart-parts-loading`). The parent question prompt remains visible while parts are loading.
- A failed or timed-out payload query exposes the existing Retry action. Retrying clears the relevant cached payload/error and starts a fresh bounded load.
- The current + next question cache remains bounded. Cache invalidation remains keyed to the same effect generation as hydration.
- Image decoding in standard rich-content blocks and Image Occlusion diagrams remains asynchronous on `Dispatchers.Default`, rather than decoding Base64/bitmap bytes on the Compose UI thread.
- Added Compose UI test dependencies to the Android test configuration and retained the instrumentation suite in the workflow's `connectedDebugAndroidTest` step.

## Renderer coverage

The Android Compose test suite now covers all 11 registered question formats:

1. Flashcard
2. MCQ
3. True/False
4. Multi-select
5. Cloze
6. Matching
7. Ordering
8. Multipart
9. Derivation
10. Numerical Practice
11. Image Occlusion, including asynchronous diagram decode and accessibility description

Four additional UI regression cases exercise delayed optional content, delayed Multipart parts, Multipart parts arriving before a stalled rich-content query, and an error → Retry → successful recovery path. Total: 15 Compose instrumentation test methods.

## Verification

- All 80 Python scripts/benchmarks explicitly listed in `.github/workflows/android-apk.yml` passed in four bounded groups (20 per group).
- `verify_study_question_loading.py`: 19/19.
- `verify_study_format_rendering.py`: 21/21.
- `verify_study_ui_performance.py`: passed.
- `verify_question_pack.py`: 27/27.
- `verify_v32_question_format_routing.py`: 15/15.
- `verify_v31_numerical_integration.py`: 10/10.
- `verify_v31_study_mcq_flow.py`: 11/11.
- `verify_v3_batch7_readiness.py`: 9/9.
- `python3 -m compileall -q tools`: passed.
- Standalone Kotlin smoke test compiled and passed for `BoundedLoad` success, timeout and caller-cancellation behavior.

## Not verified locally

This container has no Gradle executable or wrapper and no Android SDK/ADB. Therefore Android lint, Kotlin/Compose compilation, JUnit execution, Room instrumentation, the new Compose UI instrumentation suite, APK assembly and physical-device rendering/performance have **not** been run here. The 15 Compose tests are added to the existing Android emulator CI job; GitHub Actions must execute them. Do not describe all renderers as runtime-passed until that job passes.

## Protected invariants

Unchanged: app version 2.1.24 / version code 28, Room schema 16, backup schema 15, migrations, package/signing identity, FSRS/scheduling behavior, offline-first behavior and the original `StudyForge_Plan.txt` (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`). No schema migration was introduced. The previously accepted full-width layout with overlay three-dot navigation is unchanged.

---

### Original file: `V3.2_BATCH_41_8_FORGOTTEN_QUESTION_RECOVERY.md`

# V3.2 Batch 41.8 — Forgotten-question recovery queue

**Date:** 2026-12-09  
**Baseline:** cumulative V3.2 Batch 41.7.44

## Purpose

The original product blueprint calls for forgotten-question recovery. The Study queue now has a dedicated **Forgotten** mode so learners can deliberately revisit questions that have previously lapsed, without having to mix them into every other study mode.

## Behavior

- Room selects only questions with `lapseCount > 0`.
- Recovery is bounded by the existing Study session limit and uses the existing database-side stable ID snapshot / active-card hydration path.
- Ordering is deterministic: highest lapse count first, then highest incorrect-answer count, then earliest due timestamp, then question ID.
- Standard-review format eligibility, saved-session filters, collection/topic/subject/chapter/tag filters, and existing queue behavior continue to apply.
- The mode is available in the Study mode chips and overlay menu, and it can be saved/restored as a named session.
- Opening the queue does not change scheduling, counters, or review history. Choosing Again/Hard/Good/Easy uses the existing FSRS review callback and the question's current New/Learning/Relearning/Review state.
- Numerical templates remain in Numerical Practice and are not admitted to the standard Forgotten queue.

## Regression coverage

- Unit query-contract coverage accepts the new mode.
- Room instrumentation regression `forgottenRecoveryQueueIncludesOnlyLapsedCardsAndPrioritizesRepeatedLapses` asserts that non-lapsed cards and numerical templates are excluded and that repeated lapses sort first.
- `tools/verify_v32_forgotten_recovery_queue.py` adds 13 source-contract checks and is wired into Android CI.
- `tools/verify_navigation_layout.py` now includes Forgotten in its mode inventory.

## Verification performed for this batch

- Forgotten recovery verifier: 13/13.
- Navigation layout verifier: passed.
- Study UI performance verifier: passed.
- Host SQLite smoke using the same lapsed-card predicate and ordering: passed with the expected three IDs; non-lapsed and numerical rows were excluded.
- Python compileall and the adjacent release, backup, V2 source-integrity, V3 acceptance-preparation and Study Log closure checks are recorded in `BUILD_BATCH41_8_VERIFICATION_REPORT.md`.
- Android Kotlin/Compose compilation, JUnit, Room instrumentation, APK assembly, emulator and physical-device checks were not run in this environment. GitHub Actions remains required.

## Compatibility

No Room schema or migration, JSON backup schema, app version/versionCode, FSRS algorithm/parameters, scheduling rules, signing identity, package identity, offline-first behavior, timeout/retry contract, or original `StudyForge_Plan.txt` was changed. Existing saved-session mode values remain valid; the new mode is accepted by the same existing saved-session serialization/import allowlist.

---

### Original file: `V3.2_BATCH_41_9_FORGOTTEN_QUEUE_REGRESSION_HARDENING.md`

# V3.2 Batch 41.9 — Forgotten queue regression hardening

**Date:** 2026-12-09  
**Baseline:** cumulative V3.2 Batch 41.8

## Scope

Strengthens the new Forgotten recovery queue's Room runtime regression coverage without changing production behavior, schema, migrations, scheduling, or UI.

## Added coverage

- Verifies Forgotten mode continues to honor saved-session filters (subject, chapter, tag, difficulty, status and performance) and the configured session limit.
- Verifies taking a queue snapshot is read-only for review counts, correctness counters, lapse count, due time, interval, ease, repetitions, learning state, FSRS stability/difficulty and last-reviewed timestamp.
- Verifies the stable question-ID tie-break when lapse count, incorrect count and due time are identical.
- Extends the CI-wired Forgotten source verifier with these three regression contracts.

## Verification

The focused source verifier and adjacent navigation/performance checks are recorded in `BUILD_BATCH41_9_STATIC_CHECKS.log`. Python compileall is also recorded there. Android Kotlin/Compose compilation, JUnit, Room instrumentation, APK assembly and device testing remain pending GitHub Actions; this environment does not provide Gradle/Wrapper or Android SDK/ADB.

## Compatibility

No production Kotlin, Room schema/migration, backup schema, app version/code, FSRS/scheduling logic, package/signing identity, offline-first behavior, timeout/retry behavior, navigation layout, or original `StudyForge_Plan.txt` content changed. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15 and the original plan SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open and user testing remains deferred until V3.10.

---

### Original file: `V3.2_BATCH_41_ADVANCED_QUESTION_PACK_IMPORT.md`

# StudyForge V3.2 Batch 41 — Advanced Question Pack import

Date: 2026-12-01

## Objective

Introduce a question-content-only `.sfq.json` interchange format. It is intentionally independent of the complete application backup format (`app=StudyForge`, backup schema 15).

## Implemented

- `QuestionPackCodec` defines the dedicated `studyforge-question-pack` identifier and format version 1.
- Bounded parsing: 8 MB maximum payload, 2,000 questions, 64 content blocks and 64 multipart parts per question.
- Supports Flashcard, MCQ, True/False, Multi-select, Cloze, Matching, Ordering, Numerical, Multipart and Derivation question types.
- Preserves question metadata, options, LaTeX, tags, rich content blocks, embedded image data and multipart part grading fields.
- Imported numerical templates, including templates marked VERIFIED by their source, are downgraded to DRAFT and must be locally re-verified before generated-value practice can use them. Numerical content is validated through the existing `NumericalTemplateCodec` and `NumericalTemplateEngine`; prompt/explanation placeholders must refer to declared variables. The existing expression parser validates formulas, constraints and equivalent expressions without evaluating arbitrary code.
- Image Occlusion question types and Image Occlusion content blocks are reported as unsupported rather than treated as ordinary questions. Unknown rich-content block kinds are separately reported as unsupported; they are never silently discarded.
- Preview separates valid questions, invalid entries, duplicate IDs and unsupported Image Occlusion.
- Dedicated import action is exposed under Backup & Import. Confirmed imports create Draft questions and reset all incoming review/scheduling fields to new-card defaults.
- Import is performed in `RoomDatabase.withTransaction`; existing question IDs are rechecked inside the transaction and never overwritten. A database failure rolls the whole transaction back.
- Imported block/part IDs are regenerated to avoid collisions with existing globally keyed child rows.
- Existing full backup schema and backup importer remain unchanged. The full-backup importer still requires `app=StudyForge` and schema version 1–15; a Question Pack carries a different root identifier and is rejected by that guard.
- Added a realistic speed-distance-time numerical sample with variable ranges, units, constraints, formula, tolerances, equivalent expression and DRAFT authoring status.
- Added Kotlin unit tests and a Python static verifier; the verifier is wired into Android CI.

## Verification performed in this environment

- `tools/verify_question_pack.py`: **16/16 checks passed**.
- Existing Android CI Python verifier scripts: **75/75 passed** (excluding the separately run benchmark).
- Existing scalability benchmark passed at 10,000 and 50,000 questions.
- `python3 -m compileall -q tools`: passed.
- Sample `.sfq.json`: parsed with Python JSON parser and its format/sample fields checked by the static verifier.
- ZIP integrity and checksums are generated after packaging.

## Not run / limitations

- `:app:compileDebugKotlin`, `:app:lintDebug`, `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest` and APK assembly were not run. This environment has no Gradle executable, no Gradle wrapper in the project, and no Android SDK/ADB. Only JDK 21 is present while the project targets Java 17.
- Kotlin unit tests are added but have not been executed. CI must confirm Kotlin/Compose compilation, JUnit behavior, Room transaction behavior and runtime import behavior.
- No physical-device import test or TalkBack test was performed.
- Full host-side verifier results are recorded in `BUILD_BATCH41_STATIC_CHECKS.log`. The new dedicated verifier completed successfully.

## Protected invariants checked

- App version 2.1.24, versionCode 28.
- Room schema 16.
- Backup schema 15.
- Package identity `com.studyforge.app`.
- No Room entity/schema/migration changes.
- No FSRS/scheduling implementation changes.
- Original `StudyForge_Plan.txt` remains unchanged; its expected SHA-256 is checked during packaging.
- V4 remains planning-only.

---

### Original file: `V3.2_BATCH_4_DERIVATION_AUTHORING.md`

# V3.2 Batch 4 — Structured derivation authoring

## Implemented
- A dedicated structured editor for each DERIVATION block replaces the fragile raw pipe-delimited text area.
- Each step exposes title, expected equation (with LaTeX preview), explanation, accepted alternatives and optional hint.
- Authors can add, remove, move up and move down steps. The editor keeps at least one step and caps the derivation at 40 steps.
- The editor shows validation feedback and an interactive learner preview.
- The structured model serializes into the established line-based five-field format. Existing legacy content remains readable; no schema or backup migration is required.

## Source verification
- `tools/verify_v32_derivation_editor.py`: 15/15 passed.
- `tools/verify_v32_derivation_practice.py`: 21/21 passed.
- Added JUnit source tests for five-field ordered round-trip and compatibility with legacy three-field readers. These tests have not been run through Gradle.
- Android build, lint, Compose compilation, JUnit, emulator, CI and physical-device tests are deferred to the user's requested halfway checkpoint.

## Limits
- Existing content storage uses a pipe-delimited line format. A literal pipe typed into a field is normalized to the broken-bar character during serialization so it cannot corrupt field boundaries.
- Answer grading remains conservative text normalization, not symbolic algebra.
- No Room schema, backup schema, app version/versionCode, FSRS, signing or user data changes.

---

### Original file: `V3.2_BATCH_5_DERIVATION_INTEGRITY.md`

# V3.2 Batch 5 — Derivation content integrity

## Implemented
- Added a derivation-specific validator for backup-imported content blocks. It accepts legacy three-field and current five-field step lines using the same canonical parser and validation rules as the editor.
- Backup import now validates all imported derivation blocks before entering the database transaction. An invalid derivation aborts the import with the affected question ID and a useful validation message, preventing malformed content from replacing existing user data.
- Enforced the editor's 20,000-character derivation payload limit on imported derivation blocks.
- Added regression coverage for legacy/current import formats, malformed/missing equations, oversized payloads, and version-history restoration of all five fields in the original step order.
- Confirmed by source-contract checks that backup export retains each block's original text and position, and question version snapshots/restores carry content-block text and position without parsing/re-serializing the derivation.
- Added `tools/verify_v32_derivation_integrity.py` to the Android CI source-check stage.

## Compatibility and safety
- No backup schema version change; no Room schema or migration change.
- No app version/versionCode, FSRS, signing or scheduling changes.
- Legacy three-field and four-field derivations remain supported.
- No automatic content rewriting or equation normalization is performed during backup export/import or version restore.

## Verification performed
- Derivation integrity source-contract verifier: 11/11 passed.
- Structured editor source-contract verifier: 15/15 passed.
- Learner derivation source-contract verifier: 21/21 passed.
- Android Gradle/Compose build, JUnit, emulator, CI and physical-device testing remain deferred until the agreed halfway checkpoint.

---

### Original file: `V3.2_BATCH_7_MULTI_SELECT.md`

# V3.2 Batch 7 — Multi-select questions

## Implemented in source

- Added the `Multi-select` question type using the existing `questions.answer` and `optionsJson` fields; no Room entity or migration change.
- Added canonical JSON-array answer encoding/decoding and exact-set grading. The learner must select every correct option and no incorrect option; partial selections and extra selections are incorrect. The format requires at least two unique options, at least one correct option.
- Extended the Question Editor with a per-option correct-answer selector, validation, saved answer-set serialization, and a learner-facing preview.
- Added checkbox-based multi-answer selection to Study and timed Exam. Study reports correctness and reveals the correct set; Exam treats the item as an all-or-nothing one-point question.
- Added Exam queue eligibility checks that exclude malformed multi-select questions, answer-count handling, readable result details, and encoded response and correct-answer fields in new attempt snapshots, plus per-option correctness/selection feedback in Exam history. JSON backup imports validate multi-select option/answer consistency before any database transaction.
- Added Library and saved Study-session type filters, CSV interchange validation/export compatibility, and regression source tests.
- Existing MCQ, True/False, Numerical, Cloze, Flashcard and multipart behavior remains unchanged. Existing backup/version snapshots already preserve the question type, answer string and options JSON without transformation.

## Verification performed

- `tools/verify_v32_multiselect.py`: 21/21 source-contract checks.
- `tools/verify_v32_multipart_grading.py`: 11/11.
- `tools/verify_v32_derivation_practice.py`: 21/21.
- `tools/verify_v32_derivation_editor.py`: 15/15.
- `tools/verify_v32_derivation_integrity.py`: 11/11.
- `tools/verify_v2_source_integrity.py`: passed; reports current Room schema 16 / backup schema 15 and no source-integrity regression.
- Added JUnit source cases for exact-set grading, option validation, and CSV round-trip/import rejection. They were not executed.

## Verification intentionally deferred

Per the agreed cadence, no Gradle/Android build, lint, JUnit execution, Room instrumentation, emulator, CI, APK, or physical-device test was run for this batch. Static source-contract checks do not prove Compose compilation or runtime behavior. Test at the halfway checkpoint.

## Compatibility and boundaries

- No Room schema/migration, JSON backup schema, app version/versionCode, FSRS, scheduler policy, signing identity, or original `StudyForge_Plan.txt` change.
- Correct answer is stored as a JSON array of option strings in the existing `answer` field. Options remain in the existing `optionsJson` field.
- Scoring is deliberately exact-set / all-or-nothing; partial credit for multi-select is not implemented in this batch.
- CSV export writes the JSON answer array into the existing answer column and options into the existing options column; import validates the set before allowing the row.

---

### Original file: `V3.2_BATCH_8_MATCHING_ORDERING.md`

# V3.2 Batch 8 — Matching and Ordering

## Scope
Added two advanced question types using the existing `QuestionEntity` fields. No Room migration or backup schema change is required.

## Matching format
- Authoring lines use `Left => Right`, with at least two unique, non-empty left and right values.
- `optionsJson` stores the left-side values in authored order.
- `answer` stores the canonical JSON object mapping each left value to its correct right value.
- Learners assign one right value to each left value. A right value cannot be assigned to multiple left values.
- Grading requires the exact complete mapping; there is no partial credit.

## Ordering format
- `optionsJson` stores each unique item.
- `answer` stores the canonical JSON array for the correct sequence.
- Learners reorder the displayed items using move-up/move-down controls.
- Grading requires the exact sequence and complete item set; there is no partial credit.

## Integration
- Structured authoring and learner previews.
- Study interactions, answer checking/reveal, and rating correctness.
- Timed Exam eligibility, answer tracking, scoring, results and saved attempt snapshots.
- Library and Study type filters; Exam question query includes both types.
- CSV export/import uses existing `options` and `answer` fields. Import validation checks the exact mapping/sequence before import.
- JSON backup restore validates both formats before the transaction can replace existing data.
- Existing three-/four-/five-field derivation, Multi-select, multipart, numerical and ordinary question formats remain unchanged.

## Interchange constraints
The `|` character is reserved as the existing CSV options separator and cannot appear inside Matching values or Ordering items. Matching uses `=>` as its pair separator.

## Verification status
- `tools/verify_v32_matching_ordering.py`: 27/27 source-contract checks passed.
- Added `MatchingOrderingRulesTest.kt` covering pair parsing, uniqueness, mapping grading, order validation/grading and backup validation. These JUnit tests were added but deliberately not executed.
- No Gradle build, Android lint, JUnit, emulator, CI, APK or physical-device test was run, per the user's request to defer broad testing until the halfway checkpoint.
- No Room schema/migration, backup schema, app version/versionCode, FSRS, scheduling or signing change.

---

### Original file: `V3.2_BATCH_9_IMAGE_OCCLUSION.md`

# V3.2 Batch 9 — Image Occlusion and Diagram Labelling

## Persisted representation
- Question type: `Image Occlusion`.
- `optionsJson`: JSON array of region objects (`id`, `x`, `y`, `width`, `height`, `label`). Geometry uses percentages relative to the full embedded image.
- `answer`: JSON object mapping region ID to the canonical correct label.
- One existing `IMAGE` content block contains Base64 image bytes, MIME type and alt text. This reuses the current content-block persistence, version snapshots and JSON backup format.

## Authoring
Use one row per region:

```text
id|x|y|width|height|correct label
```

Coordinates are finite percentages from 0 to 100. Rectangles must remain inside the image. IDs are unique (max 30 characters), labels are required (max 200 characters), and a question supports at most 100 regions. Add an embedded image through Structured content blocks and provide meaningful alt text.

## Learner and exam behavior
- The diagram renderer overlays a numbered rectangle over every defined region.
- Learners enter a label for every region. Check is enabled only after every region has a non-empty response.
- Study reveals the correct labels after checking; Exam keeps the masks closed until submission and uses the same exact all-regions grading.
- Scoring is all-or-nothing in this batch; partial credit is not implemented.

## Portability and safety
- JSON backup and question-version snapshots already preserve the question fields and image content block; restore validates geometry, answer-map integrity, embedded image bytes and alt text before any database transaction.
- CSV and Anki TSV cannot preserve the embedded image or region geometry. Export omits these questions and reports the omitted count; import rejects them with instructions to use JSON backup.
- No Room/database schema, backup schema, app version/versionCode, FSRS, scheduling or signing changes.

## Verification status
- Source-contract verifier: 20/20.
- All seven `verify_v32_*.py` scripts passed locally (126 checks total).
- `ImageOcclusionRulesTest.kt` was added but not executed.
- Gradle/Compose compilation, lint, JUnit, emulator, CI, APK and physical-device testing remain deferred to the agreed halfway checkpoint.

---

### Original file: `V3_BATCH_2_LIBRARY_MIGRATION_AUDIT.md`

# V3.0 Batch 2 — Production Library Paging migration report

**Date:** 2026-11-26  
**Baseline:** app 2.1.24 / versionCode 28 / Room schema 15 / JSON backup schema 15  
**Status:** production Library Paging path source-integrated with filters, presets, tag CRUD and ID-based bulk actions; Android runtime validation remains open.

## Implemented

- The active root-navigation Library destination is `PagedLibraryScreen`; it receives `LibraryViewModel`, saved presets and collections, not `List<QuestionEntity>` or the complete collection-link list.
- `PagedLibraryScreen` collects `viewModel.rows` using `collectAsLazyPagingItems()` and renders `QuestionLibraryRow` with stable question IDs, bounded Paging load state, append/refresh error handling and retry.
- Search is debounced and criteria are held in `LibraryViewModel`; query changes use `flatMapLatest` to cancel stale streams. Active filters are sent to Room for type, status, difficulty, subject, chapter, topic, tag, exam, source title/detail, created/updated date ranges, collection and performance.
- Current and saved-preset match counts use `QuestionRepository.countLibrary()` / Room `COUNT(*)`; the active Library no longer computes counts by filtering a full question list.
- Selection is an ID set independent of loaded entity objects. It survives paging boundaries while the screen is alive. “Select loaded rows” is explicitly scoped to rows currently held by Paging; selected IDs are hydrated in chunks of at most 900 for transactional status/difficulty/tag/collection bulk operations.
- Edit, delete and schedule actions resolve records by ID on demand. Bulk content/collection changes continue to write version snapshots.
- Room page/count tag predicates were aligned to case-insensitive substring matching to preserve the previous Library filter semantics. Global tag-manager create/rename/delete UI and usage counts are restored using tag-specific Room queries; the unused legacy full-list Library composable was removed. Global tag-manager create/rename/delete and usage counts are restored through tag-specific Room queries.

## Verification

- `python3 tools/verify_v3_batch2_readiness.py` — PASS (static source-shape checks only).
- `python3 tools/verify_v3_paging_foundation.py` — PASS.
- `python3 tools/verify_backup_schema_15.py` — PASS.
- `python3 tools/verify_v2_source_integrity.py` — PASS, including its existing source-contract checks.
- Added a Room instrumentation assertion for partial, case-insensitive tag matching. It has **not** been executed in Android runtime here.
- No Gradle executable, Gradle wrapper, Android SDK or emulator is available in this environment. Kotlin/Compose/KSP compilation, unit tests, Room instrumentation, emulator and device validation are therefore NOT VERIFIED.

## Remaining before Batch 2 is complete

1. Add Compose/instrumentation coverage for rapid criteria changes, selection across page boundaries, selection after deletion, bulk operations, preset/tag count refresh, and paging empty/error/retry states.
2. Validate the actual screen and large datasets in GitHub Actions/emulator; run 10k/50k benchmarks and inspect query plans before adding indexes.

## Boundaries preserved

- App remains 2.1.24 / versionCode 28.
- Room schema remains 15; JSON backup schema remains 15; no migration was added.
- FSRS scheduler, backup serialization, signing identity and original `StudyForge_Plan.txt` were not changed.
- No APK was built or released. V2 CI, migration, backup/restore, signing and device acceptance gates remain separate release gates.

---

### Original file: `V3_BATCH_4_STUDY_QUEUE_MIGRATION.md`

# V3.0 Batch 4 — production Study queue migration

**Date:** 2026-11-26  
**Status:** Source implementation complete; Android build/runtime/device validation pending.  
**Baseline preserved:** app 2.1.24 / versionCode 28; Room schema 15; JSON backup schema 15.

## What changed

- The production `StudyScreen` no longer accepts `List<QuestionEntity>` as its source of study cards. It requests a bounded ID snapshot from `QuestionRepository`, then hydrates only those IDs in snapshot order.
- `StudyForgeApp` wires the production screen to `createStudyQueueSnapshot(StudyQueueQuery, now)` and `loadStudyQueueCards(ids)`.
- Topic chips are populated by a Room `SELECT DISTINCT trim(topic)` flow rather than deriving topics from the full question list.
- Due mode is split into separate database snapshots for New and Review cards so the configured daily new-card and review-card quotas remain independent. The SQL path supports Oldest, Weakest and Random review ordering; due cards are filtered by due time in SQLite.
- Saved-session subject, chapter, topic, tag, difficulty, exam, question type, status, collection and performance criteria are applied in Room before the bounded limit.
- Ordered, Weakest, Random and Topic modes are selected in the database. Random order is materialized in the ID snapshot.
- Exam mode now asks Room only for eligible MCQ, True/False, Numerical or multipart questions. The configured randomize setting is passed into the query; non-random exam order uses creation time.
- Active queue IDs and a criteria fingerprint use Compose saved state, allowing the same bounded queue order and current index to be restored after activity/process recreation when Android restores saved instance state. Cards are rehydrated by ID.
- Loading, query-error and retry UI states are included. A completed Due card is removed from the in-memory active ID snapshot immediately; updated review-log quotas cause a fresh Due snapshot when the database emits the new log.
- Added Room instrumentation source for DueNew/DueReview quota partitioning, Weakest ordering and Exam eligibility; extended query validation tests and added a Batch 4 source-readiness verifier wired into GitHub Actions and the V2 source-integrity gate.

## Compatibility and safety

- No Room entity, table, index, migration or schema-version changes.
- No JSON backup schema change.
- No FSRS scheduler/rating behavior change is intended; existing `onReview` and `recordGradedReview` pathways remain the review boundary.
- No app version, versionCode, package identity, signing configuration or original `StudyForge_Plan.txt` change.
- The Study session snapshot is bounded to at most 500 IDs (or the saved preset's lower limit). This is intentional; the screen no longer materializes the full question table to create a session.

## Verification performed in this environment

- `python3 tools/verify_v3_batch4_readiness.py`: 11/11 source-shape checks passed.
- `python3 tools/verify_v3_batch3_readiness.py`: 7/7 checks passed.
- `python3 tools/verify_v3_batch2_readiness.py`: passed.
- `python3 tools/verify_v3_paging_foundation.py`: passed, including existing SQLite page/count SQL checks.
- `python3 tools/verify_backup_schema_15.py`: passed.
- `python3 tools/verify_v2_source_integrity.py`: passed, including the new Batch 4 CI wiring; Android runtime remains explicitly unverified.
- `python3 tools/verify_study_ui_performance.py`: passed after updating its Study checks to the new bounded-snapshot architecture.
- Independently executed the new Study snapshot SQL with Python SQLite against representative New/Review/Due/Exam records. DueNew, DueReview Oldest/Weakest, Exam eligibility and randomized Exam selection returned the expected records.
- ZIP integrity and SHA-256 manifest are generated for the delivery archive.

## Not verified / remaining

- Android Gradle, Kotlin, Compose, Room KSP compilation.
- JUnit and Room instrumentation execution on Android.
- GitHub Actions emulator run and physical-device Study UI testing.
- Process-death restoration under real Android lifecycle conditions; saved-state wiring is source-implemented but not runtime-proven.
- Full-library Home/Progress/other consumer observation remains elsewhere in `StudyForgeApp`; this batch removes the full question list from `StudyScreen`, not from every app destination.
- Review logs and rich content/parts are still observed as full lists; aggregate and lazy rich-content migrations remain future work.
- Large-library 10k/50k performance and memory benchmarks.

Do not treat this source batch as a release or as full V3.0 completion.

---

### Original file: `V3_BATCH_5_HOME_PROGRESS_AGGREGATES.md`

# V3.0 Batch 5 — Home and Progress core aggregates

**Date:** 2026-11-26  
**Status:** Source implementation complete for core dashboard/headline aggregates; Android build/runtime/device validation pending.  
**Baseline preserved:** app 2.1.24 / versionCode 28; Room schema 15; JSON backup schema 15.

## What changed

- Added `HomeDashboardStats`, populated by a Room scalar aggregate query for question count, collection count, summed question review count, and due count.
- Home now consumes the aggregate projection instead of calculating those four values by iterating the full observed question list.
- Added `ProgressCoreStats`, populated by Room for question count, due/new/learning/mastered counts, total/scored/correct reviews, 30-day scored/correct reviews, last-seven-day review count, and all-time distinct active review days.
- Progress headline cards and learning-status totals now consume `ProgressCoreStats`.
- Added Room instrumentation test source covering aggregate correctness with New, Learning and mastered Review questions plus scored review logs.
- Added `tools/verify_v3_batch5_readiness.py` and wired it into GitHub Actions static verification and the V2 source-integrity verifier.

## Verification performed in this environment

- `python3 tools/verify_v3_batch5_readiness.py`: 10/10 source-shape checks passed.
- Executed the exact Home and Progress aggregate SQL against a representative in-memory SQLite dataset; counts and 30-day/7-day windows returned the expected values.
- Prior Batch 2, 3, 4, Paging foundation, backup schema 15 and V2 source-integrity checks are re-run for this package (results recorded in delivery notes).
- Android Room instrumentation test is added but has **not** been executed here.

## Explicit scope boundary

This batch migrates Home dashboard totals and Progress headline aggregates only. Detailed Progress topic/type/subject/chapter/mistake-category analytics, bounded recent-review prompt hydration, and exam score distribution/median/trend/history remain on full-list inputs. Root `observeQuestions()` remains for legacy editor, tag discovery, export/backup and other flows. Do not describe this batch as eliminating all full-table observations.

## Compatibility and safety

- No Room entities, tables, indexes, migrations or schema version changes.
- No JSON backup schema change.
- No FSRS scheduler or rating behavior change.
- No app version, versionCode, package identity, signing configuration or original `StudyForge_Plan.txt` change.
- No APK was built or released.

Historical point-in-time scripts for backup schemas 10/12/13 and app releases 2.1.16–2.1.23 were also swept; their hard-coded historical metadata assertions fail against the current schema-15 / 2.1.24 source by design. Current schema-15 and 2.1.24 gates pass.

## Not verified

- Android Gradle/Kotlin/Compose/Room KSP compilation.
- JUnit and Room instrumentation execution.
- GitHub Actions emulator run and physical-device testing.
- 10k/50k dataset performance, query plans, memory or frame-time benchmarks.

---

### Original file: `V3_BATCH_6_DETAILED_ANALYTICS_MIGRATION.md`

# V3.0 Batch 6 — Detailed Analytics & Full-List Elimination

**Date:** 2026-11-26  
**Source baseline:** Batch 5 ZIP  
**Status:** Source implementation and static/SQLite checks completed; Android compilation and runtime validation pending.

## Implemented

- Moved Progress question-type accuracy, weak-topic counts, weak-subject counts, weak-chapter counts and mistake-category counts into compact Room projections.
- Added an eight-row recent-review projection that joins the current question prompt in SQLite; the Progress screen no longer receives all review logs or all questions.
- Moved the 14-day review activity aggregation into SQLite and retained calendar gap-filling, accuracy labels and current streak calculation in the screen.
- Moved exam attempt count, average, best, median, five-vs-previous-five trend and score-band counts into one Room aggregate projection.
- Limited displayed exam history to the latest ten attempts. Full history remains available to explicit backup export.
- Replaced the Study screen's full review-log input with two scalar daily quota counts (new cards and reviews).
- Removed root-level full `observeQuestions()`, `observeReviewLogs()` and `observeExamAttempts()` collection. The editor now resolves its selected question by stable ID; legacy comma-separated tag discovery uses a recursive Room query.
- Added Room instrumentation test source for analytics projections, bounded recent history, exam aggregates, daily quotas and legacy CSV tag discovery.
- Added `verify_v3_batch6_readiness.py` to CI and updated the source-integrity check for the database-backed daily trend.

## Preserved

- Room schema 15 and JSON backup schema 15; no migration was added.
- App version 2.1.24 / versionCode 28, package identity and signing configuration.
- FSRS scheduler and review-log records. Study daily quota semantics remain New vs non-New review counts.
- Complete backup export/import: backup still explicitly reads all persisted records on user action inside the existing transaction.
- Original `StudyForge_Plan.txt` unchanged.

## Verification evidence

- Batch 6 static readiness: 13/13.
- Existing Batch 5 (10/10), Batch 4 (11/11), Batch 3 (7/7), Batch 2, Paging foundation and schema-15 backup gates pass.
- V2 source-integrity checks pass after updating the trend assertion to the Room projection contract.
- Exact exam aggregate SQL smoke-tested in SQLite with ten known scores; average 55, best 100, median 55, recent trend +50 and bands 3/2/2/3.
- Recursive tag-token SQL smoke-tested with mixed case and whitespace.
- ZIP integrity verified after packaging.

## Not verified here

No Gradle executable/wrapper or Android SDK is available in this local environment. Kotlin/Compose/KSP compilation, JUnit, Room instrumentation, emulator CI, physical-device behavior and 10k/50k performance measurements remain pending. Static checks and SQLite smoke tests are not substitutes for those gates.

## Remaining V3.0 work

- Review and remove remaining full-list consumers for rich content blocks, question parts, collection links and backup/export paths where it is safe and useful; explicit backup export must remain a complete snapshot.
- Inspect query plans and add indexes only when supported by measured evidence.
- Build 10k functional and 50k stress datasets; record query latency, memory, and frame performance.
- Run the complete Android/CI/device acceptance suite and confirm the UI behavior on the user's phone.

---

### Original file: `V3_BATCH_7_SCALABILITY.md`

# V3.0 Batch 7 — Lazy rich-content hydration and scalability diagnostics

**Date:** 2026-11-26  
**Source baseline:** Batch 6 detailed analytics ZIP  
**Status:** source implementation and host-SQLite synthetic benchmark completed; Android/Room/device acceptance pending.

## Implemented

- Removed the root `StudyForgeApp` collectors that emitted every `QuestionContentBlockEntity` and every `QuestionPartEntity` into Compose state.
- The one-card Study screen now requests rich blocks only for the currently active question ID, orders them by `position`, and shows a loading indicator while they hydrate. A failure does not crash Study; the card continues without optional blocks.
- Exam multipart eligibility now loads parts only for the bounded active exam queue (Study queue contract maximum: 500 IDs), instead of observing the entire `question_parts` table. The Start Exam action waits for hydration and surfaces a load error rather than silently starting with incomplete eligibility.
- Added `getQuestionPartsForQuestions(ids)` as a bounded Room DAO query. Existing per-question block/part read APIs remain available to editor/history workflows.
- Added an Android Room instrumentation test source proving block reads are question-scoped and multipart reads are restricted to the requested exam ID set.
- Added `tools/benchmark_v3_scalability.py`, a deterministic synthetic SQLite workload benchmark for 10k and 50k questions. It checks data completeness, unique IDs, bounded queue size, page/queue/collection/recent-review/rich-content query timings and `EXPLAIN QUERY PLAN` output. It is wired into GitHub Actions.
- Added `tools/verify_v3_batch7_readiness.py` (9/9 source-contract checks) and wired it into CI.

## Host benchmark results

Environment: Python `sqlite3` with synthetic tables and the currently declared Room entity indexes mirrored in the benchmark schema. Seven repetitions per query; median elapsed time. These numbers are host-side diagnostics, not Android Room/device performance results.

| Query | 10k median | 50k median | Rows returned at 50k |
|---|---:|---:|---:|
| Library first page | 0.715 ms | 4.789 ms | 30 |
| Due queue snapshot | 2.063 ms | 7.741 ms | 500 |
| Collection first page | 2.631 ms | 14.161 ms | 30 |
| Recent review history | 0.021 ms | 0.068 ms | 8 |
| Active-card rich content | 0.016 ms | 0.006 ms | 1 |

Functional benchmark checks passed at both sizes. The timings are not release targets and must not be compared directly to phone latency.

## Query-plan findings and remaining optimization

The benchmark exposes real index opportunities rather than hiding them:

- Library first page: SQLite reports `SCAN questions` and a temporary B-tree for `ORDER BY`.
- Due queue snapshot: SQLite reports `SCAN questions` and a temporary B-tree for `ORDER BY`.
- Collection first page: SQLite scans candidate questions, while the cross-reference lookup uses the composite primary-key index.
- Recent reviews use the `reviewedAt` index and question primary-key lookup; SQLite still sorts the final tie-breaker.
- Active-card rich-content lookup uses the `(questionId, position)` index as intended.

No speculative Room index or schema migration was added in this batch. The query-plan evidence should guide a separately reviewed additive migration (likely sort/due indexes) with populated-database migration tests before changing Room schema 15. The collection-first-page query also needs a measured rewrite/plan review. This is an explicit outstanding performance task, not a claim that all hot queries are indexed.

## Verification

- Batch 7 static readiness: 9/9.
- Batch 6: 13/13; Batch 5: 10/10; Batch 4: 11/11; Batch 3: 7/7.
- Paging foundation, Batch 2, backup schema 15, release metadata 2.1.24 and V2 source-integrity checks passed locally.
- Synthetic SQLite functional benchmark: 10k and 50k datasets passed all integrity/bounds checks.
- Room instrumentation test source was added but not executed. No Gradle/Android build, Kotlin/KSP/Compose compile, Android JUnit, emulator, GitHub Actions run, memory/frame measurement or physical-device benchmark was performed in this environment.

## Compatibility and release boundary

- App remains 2.1.24 / versionCode 28.
- Room schema remains 15; JSON backup schema remains 15.
- No migration, FSRS, signing identity, backup contract or original `StudyForge_Plan.txt` change.
- No APK was built or released. V3.0 is not acceptance-complete.

## Next work

Use the captured query plans to design and test a minimal additive Room index migration for Library ordering and Study due ordering, and optimize collection paging. Then run the complete Android CI/emulator suite, profile on a documented physical device, and validate populated migrations, backup/restore and process restoration before V3.0 closeout.

---

### Original file: `V3_BATCH_8_DATABASE_OPTIMIZATION.md`

# V3.0 Batch 8 — Query-plan-driven database optimization

**Date:** 2026-11-26  
**Source baseline:** Batch 7 lazy-content/scalability ZIP  
**Status:** source implementation and host SQLite migration/benchmark checks completed; Android/Room/device acceptance pending.

## Why this batch exists

Batch 7's synthetic SQLite `EXPLAIN QUERY PLAN` output showed that the Library first-page and simple Due queue queries scanned `questions` and used temporary sorting. The collection first-page query also scanned candidate questions, although membership lookup used the `question_collection` primary-key index. Batch 8 adds only the two question indexes supported by that evidence.

## Implemented

- Room database version advanced from 15 to 16.
- Added additive `MIGRATION_15_16`, creating:
  - `index_questions_updatedAt_id` on `questions(updatedAt DESC, id ASC)`.
  - `index_questions_dueAt_id` on `questions(dueAt ASC, id ASC)`.
- Declared matching Room entity indexes so fresh databases and migrated databases have the same schema.
- Rewrote the simple Due queue ordering as `dueAt ASC, id ASC`. SQLite sorts NULL before non-NULL in ascending order, preserving the prior explicit null-first semantics while making the index usable.
- Collection first-page continues to filter membership with the existing `(questionId, collectionId)` primary-key index and now scans questions in Library display order through the new sort index. This removes the full table scan and temporary sort in the synthetic plan, but sparse collections can still require scanning many ordered question candidates.
- Updated the 10k/50k host SQLite benchmark to gate the Library, Due and collection plans on index use and absence of a temporary ORDER BY B-tree.
- Added `tools/verify_migration_15_16.py`, which executes the exact migration SQL against populated SQLite data, checks row preservation/index creation/order and verifies query plans.
- Added Room instrumentation test source for current-schema index presence and null-first Due order.
- Added `tools/verify_v3_batch8_readiness.py` and CI wiring.

## Host SQLite results

Environment: Python `sqlite3`, synthetic data, seven repetitions, median query time. These are diagnostics only, not Android Room or physical-device timings.

| Query | 10k median | 50k median | Plan result |
|---|---:|---:|---|
| Library first page | 0.100 ms | 0.061 ms | ordered `index_questions_updatedAt_id` scan |
| Due queue snapshot | 0.291 ms | 0.324 ms | covering `index_questions_dueAt_id` scan |
| Collection first page | 0.069 ms | 0.072 ms | ordered question index + cross-reference primary-key lookup |
| Recent reviews | 0.026 ms | 0.110 ms | review timestamp index; final tie-break sort remains |
| Active-card content | 0.007 ms | 0.007 ms | `(questionId, position)` index |

The timings vary with host/cache and synthetic distribution. The important result is the query-plan regression gate, not the absolute latency.

## Compatibility

- App version remains 2.1.24 / versionCode 28.
- Room schema is now 16; migration 15→16 is additive and does not rewrite question rows.
- JSON backup schema remains 15; import compatibility remains schemas 1–15.
- FSRS, backup payload, signing identity and original `StudyForge_Plan.txt` remain unchanged.
- No APK was built or released.

## Verification boundary

- Exact migration SQL against a populated host SQLite database: implemented as a verifier; run locally for this package.
- Synthetic 10k/50k functional and query-plan checks: run locally for this package.
- Static Batch 8 source checks: run locally for this package.
- Android Gradle/KSP/Compose compilation, JUnit, Room instrumentation execution, actual Room 15→16 migration on Android, GitHub Actions, emulator, physical-device query/memory/frame profiling and backup/restore round-trip: not executed here.

## Remaining V3.0 acceptance

1. Run the CI lint, unit-test and emulator instrumentation workflow.
2. Test a populated real Room schema-15 database upgrading to 16, preserving all question/review/collection rows.
3. Run JSON backup/restore against schema 15 before and after Room migration.
4. Profile 10k/50k libraries on a documented Android device, including cold/warm query latency, scrolling frames and memory.
5. Review the generic saved-session Due queue query separately: its conditional multi-mode `ORDER BY` is more complex than the simple Due snapshot and may not use the due index for every mode/order combination.
6. Consider a dedicated collection-membership-first paging strategy only if device measurements show the ordered-question scan is costly for sparse collections.

---

