# V3.2 Batch 41.7.21 verification report — Study Log chronological sorting

Date: 2026-12-08

## Change

Added a local Study Log sort control. Newest-first is the default; Oldest-first reverses chronological order. Both directions use question-log ID as a deterministic tie-breaker for equal timestamps. Sorting runs after resolution filtering, unread filtering and text search. It does not mutate persisted records or affect retry/read/resolved callbacks.

Added a Compose regression that checks card positions in both directions, stable test tags for log cards, and `tools/verify_v32_study_log_sort.py`; the verifier is wired into `.github/workflows/android-apk.yml`. Existing unread/search verifiers were updated to reflect the extracted search stage (`searchedLogs`) before sorting.

## Local verification

| Check | Result |
|---|---:|
| Study Log sort | 10/10 |
| Study Log unread filter | 9/9 |
| Study Log search | 13/13 |
| Study Log resolution filters | 13/13 |
| Study Log cleanup confirmation | 14/14 |
| Study Log retry accessibility | 11/11 |
| Study Failure Log architecture | 13/13 |
| Study loading | 28/28 |
| All-format renderer/loading source verifier | 33/33 |
| **Total focused source checks** | **144/144** |
| `python3 -m compileall -q tools` | Passed |

These are source-contract/static checks, not Android runtime evidence.

## Not run

Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. GitHub Actions must compile and execute the new Compose regression. The user defers personal testing of intermediate patches until V3.10 acceptance.

## Protected invariants

App version 2.1.24 / versionCode 28; Room schema 17; backup schema 15; registered migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; original `StudyForge_Plan.txt` checksum. No changes intended to these invariants. V4 remains planning-only.
