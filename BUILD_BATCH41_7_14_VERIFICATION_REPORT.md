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
