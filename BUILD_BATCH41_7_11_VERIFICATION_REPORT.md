# Batch 41.7.11 verification report

## Changes

- Added unit-test source coverage that a timed-out loader is cancelled and its
  `finally` cleanup executes before `BoundedLoad.run` returns.
- Added tests for exception-to-visible-failure mapping, blank exception-message
  fallback, and rejection of zero/negative timeout values.
- Retained the existing successful-load, timeout, and caller-cancellation tests.
- Added `tools/verify_bounded_load_contract.py` and wired it into the existing
  GitHub Actions static-verification phase.
- No production Kotlin behavior changed.

## Source verification

- Bounded-load contract verifier: **11/11**.
- Study format-rendering verifier: **33/33**.
- Study question-loading verifier: **22/22**.
- Study Failure Log verifier: **13/13**.
- `python3 -m compileall -q tools`: exit code 0.
- `BoundedLoadTest.kt` contains seven JUnit test methods.
- Original `StudyForge_Plan.txt` SHA-256 remains
  `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Android verification not performed

No Gradle build, Kotlin/Android compilation, lint, JUnit execution, Room
instrumentation, connected emulator suite, APK build, or new physical-device
acceptance was performed for this isolated regression-coverage batch. Static
source checks do not prove the JUnit tests compile or execute.

The prior Batch 41.7.10 acceptance gate remains open until GitHub Actions passes
`StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout`,
all 16 Room runtime tests, and the complete connected suite. The user's report
that all question formats were tested on the installed app is recorded in the
handoff, but it does not establish those separate CI gates.

## Preserved invariants

- App version 2.1.24 / versionCode 28.
- Room schema 17; backup schema 15.
- 3,000 ms required-payload deadline and 2,500 ms timeout-duration assertion.
- FSRS/scheduling, signing/package identity, offline-first behavior, navigation,
  persistent failure Log, retry behavior, and original plan file unchanged.
