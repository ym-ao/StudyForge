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
