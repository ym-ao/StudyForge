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
