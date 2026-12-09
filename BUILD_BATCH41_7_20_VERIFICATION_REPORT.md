# Batch 41.7.20 verification report — Study Log unread-only filter

Date: 2026-12-08

## Change

The Study Log now has an `Unread (n)` presentation-only filter derived from `StudyFailureLogEntity.isRead`. It composes in this order: resolution filter → unread filter → text search. It does not write read/resolved state, alter cleanup behavior, or change retry callbacks. A dedicated empty state explains how to include read entries again.

Added `studyLogUnreadFilterComposesWithResolutionFilterAndSearch` to `StudyQuestionFormatRenderingTest.kt`, added `tools/verify_v32_study_log_unread_filter.py`, wired the verifier into `.github/workflows/android-apk.yml`, and updated the search verifier's expected composition order.

## Local verification

| Check | Result |
|---|---:|
| Study Log unread filter | 9/9 |
| Study Log search | 13/13 |
| Study Log resolution filters | 13/13 |
| Study Log cleanup confirmation | 14/14 |
| Study Log retry accessibility | 11/11 |
| Study loading | 28/28 |
| Study Failure Log architecture | 13/13 |
| All-format renderer/loading source verifier | 33/33 |
| **Total focused source checks** | **134/134** |
| `python3 -m compileall -q tools` | Passed |
| Original `StudyForge_Plan.txt` SHA-256 | Preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` |

Commands were run from the cumulative source tree using the repository's Python verifiers. These are static/source-contract checks, not Android runtime evidence.

## Not run

Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device tests were not run locally. GitHub Actions must compile and execute the added Compose regression. The user has deferred personal testing of intermediate patches until V3.10 acceptance.

## Protected invariants reviewed

App version 2.1.24 / versionCode 28; Room schema 17; backup schema 15; registered migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; original plan checksum. No changes intended to these invariants. V4 remains planning-only.
