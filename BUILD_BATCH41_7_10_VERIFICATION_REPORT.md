# Batch 41.7.10 verification report

## Source correction
The shared `BoundedLoad.run` now enters `Dispatchers.IO` before creating
`withTimeoutOrNull`. This prevents a Compose caller/frame dispatcher from
controlling the timeout timer while the injected loader delay runs on a separate
real-time dispatcher. The timeout test uses a plain cancellable five-second
`delay`. The production timeout remains 3,000 ms; the test's 2,500 ms duration
assertion remains intact.

## Static verification
- `python3 tools/verify_study_format_rendering.py`: 33/33 passed.
- `python3 tools/verify_study_question_loading.py`: 22/22 passed.
- `python3 tools/verify_study_failure_log.py`: 13/13 passed.
- `python3 -m compileall -q tools`: exit code 0.
- Each Python process emitted an unrelated spreadsheet-runtime warm-up warning
  on stderr; each command returned exit code 0.
- `StudyForge_Plan.txt` SHA-256 verified unchanged:
  `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Android verification not run
- Java is available, but no Gradle executable or repository Gradle wrapper is
  present.
- Android SDK and ADB are absent.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation,
  connected emulator tests, APK assembly and physical-device tests were not run.
- Therefore this batch is statically checked, not Android-runtime accepted.
  GitHub Actions must rerun the failing Derivation timeout test and full
  connected suite. Room runtime tests must also pass in that run.

## Scope preservation
No database or backup schema, app version, package/signing identity, FSRS,
review scheduling, failure Log, retry policy, or Study screen redesign changes.
