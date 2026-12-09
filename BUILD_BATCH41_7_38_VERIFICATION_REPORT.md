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
