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
