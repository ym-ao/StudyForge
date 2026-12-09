# Batch 41.7.17 verification report — Study Log cleanup confirmation regressions

## Lightweight checks

| Check | Result |
|---|---:|
| Study Log cleanup confirmation source + Compose test contract | 14/14 |
| Study Log retry accessibility | 11/11 |
| Study question loading | 28/28 |
| Study Failure Log architecture | 13/13 |
| Study format rendering source contract | 33/33 |
| **Total focused source checks** | **99/99** |
| Python `compileall` | Passed |
| ZIP integrity | Passed after packaging |

Exact output is preserved in `BUILD_BATCH41_7_17_STATIC_CHECKS.log`.

## Android verification not performed

The new Compose instrumentation tests were added to the existing `StudyQuestionFormatRenderingTest` class, which is run by the workflow's `connectedDebugAndroidTest` step. They were **not** compiled or executed locally. Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly, TalkBack and physical-device checks were not run in this environment. GitHub Actions must compile and execute the new interaction tests.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
