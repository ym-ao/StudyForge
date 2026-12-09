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
