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
