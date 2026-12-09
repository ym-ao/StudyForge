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
