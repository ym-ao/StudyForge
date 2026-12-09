# Build and verification report — V3.2 Batch 41.9

**Date:** 2026-12-09  
**Source baseline:** cumulative Batch 41.8 + Forgotten queue regression hardening

## Changes

- Added Room instrumentation coverage that combines Forgotten mode with saved-session subject, chapter, tag, difficulty, status and performance filters and confirms the session limit is respected.
- Added a read-only snapshot regression covering review counters, lapse count, due date, legacy interval/ease/repetition state, learning state, FSRS state and last-reviewed time.
- Added a stable-ID tie-break regression when all earlier priority fields match.
- Expanded the CI-wired Forgotten source verifier from 13 to 16 checks.
- No production behavior or database schema changed.

## Checks run

| Check | Result |
|---|---:|
| Forgotten recovery source verifier | 16/16 passed |
| Navigation layout verifier | Passed |
| Study UI performance verifier | Passed |
| Python `compileall` | Passed |
| ZIP integrity | To be checked at packaging |

## Not run / limitations

Android Kotlin/Compose compilation, lint, JUnit execution, Room instrumentation (including the three new tests), APK assembly, emulator and physical-device/TalkBack testing were not run. The environment lacks Gradle/Wrapper and Android SDK/ADB. GitHub Actions remains the required Android verification gate. Static checks are not runtime proof.

## Protected invariants

App version `2.1.24` / code `28`; Room schema `17`; JSON backup schema `15`; complete migration chain; FSRS/scheduling behavior; 3-second required-payload timeout; retry/cancellation behavior; package/signing identity; offline-first behavior; full-width overlay navigation; and original plan checksum remain unchanged. V4 remains planning-only. V3 acceptance remains open; user testing remains deferred until V3.10.
