# Build and verification report — V3.2 Batch 41.7

Date: 2026-12-03

## Result

<text>Batch 41.7 source checks passed. Android runtime acceptance remains pending.</text>

## Root cause and fix

A slow optional rich-content query could still gate the entire Study question card, even though Batch 41.6 had made payload reads concurrent. In Multipart hydration, the UI also awaited the rich-content task before writing the completed child-part result into Compose state. Batch 41.7 makes base question rendering non-blocking and commits Multipart parts first. Rich-content blocks are supplemental; they are loaded asynchronously and update the visible card in place. Multipart pending/error/retry state is local to its part area. Image bitmap decoding is off the Compose main thread.

## Completed checks

| Check | Result |
|---|---:|
| Python commands in Android workflow | **80/80 passed** |
| Study payload loading verifier | **19/19** |
| Question-format rendering verifier | **21/21** |
| Question Pack verifier | **27/27** |
| Typed question-format routing verifier | **15/15** |
| Numerical integration verifier | **10/10** |
| Numerical Study/Exam flow verifier | **11/11** |
| V3 Batch 7 readiness verifier | **9/9** |
| Study performance verifier | Passed |
| Python `compileall` | Passed |
| Standalone Kotlin `BoundedLoad` smoke | Success, timeout and cancellation passed |
| Original `StudyForge_Plan.txt` SHA-256 | Unchanged |
| ZIP archive integrity | Passed after packaging |

All four CI verifier groups contain 20/20 passing commands. Full stdout is in `BUILD_BATCH41_7_CI_VERIFIER_SWEEP.log`.

## Test coverage added

15 Android Compose instrumentation test methods cover all 11 registered question formats plus loading, Multipart-priority and Retry recovery regressions. See `BUILD_BATCH41_7_FORMAT_RENDERING_TEST_MATRIX.md`.

## Not run / still required

- Android lint and Kotlin/Compose compilation
- `:app:testDebugUnitTest`
- `:app:connectedDebugAndroidTest` (including the new 15 Compose rendering tests and Room runtime tests)
- Debug APK assembly
- Physical-device checks for loading latency, card transitions, Multipart rendering, Image Occlusion image decode and retry behavior

The local environment has `kotlinc` but no Gradle executable/wrapper or Android SDK/ADB. Thus static verifiers and a narrow standalone Kotlin smoke test are not substitutes for the Android CI build or runtime suite.

## Invariants

App version 2.1.24/code 28; Room schema 16; backup schema 15; migrations; FSRS/scheduling; package/signing identity; offline-first operation; full-width overlay navigation; and original `StudyForge_Plan.txt` remain unchanged.
