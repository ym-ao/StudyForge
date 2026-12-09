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
