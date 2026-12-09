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
