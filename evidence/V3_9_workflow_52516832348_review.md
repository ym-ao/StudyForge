# V3.9 workflow review — run 52516832348

- Workflow: https://github.com/ym-ao/StudyForge/actions/runs/52516832348
- Repository checkout: `ym-ao/StudyForge`, branch `main`
- Checked-out commit: `4d78c88bc3307bfd5a593824973067e26062ff86`
- Full supplied log: `raw CI log/artifact (not bundled; see the retained review summary)`

## Confirmed successful gates

- V3.9 source guard: **27/27**.
- CI Python command inventory: **205 unique commands**.
- `:app:lintDebug`: `BUILD SUCCESSFUL`.
- `:app:testDebugUnitTest`: `BUILD SUCCESSFUL`, task marked `FROM-CACHE`; this is a successful cached Gradle task, not a claim of fresh execution.
- Instrumentation APK compilation/packaging and Kotlin runtime DEX checks completed before emulator execution.
- Android 15 emulator connected instrumentation: **117 tests finished, 0 skipped, 0 failed**; Gradle reported `BUILD SUCCESSFUL in 2m 30s`.
- Connected-test report artifact uploaded: artifact ID `18143661008`, SHA-256 `ce1f1179c72e6e6866a1b0cfdf8693f49d170b384912418f8593a92a9a3d8d46`.
- V3.9 regression evidence artifact uploaded: artifact ID `18144225077`, SHA-256 `9a311b0ef1b7669a8d077ed58b5fee19ff7a2e84bda04a9efef749575d3b1c2c`.

## Failure and evidence boundary

After the connected tests passed, the emulator-runner's multiline `if ... then ... else ... fi` report-copy block was split into separate shell invocations. The first `if` command therefore failed with `/usr/bin/sh: Syntax error: end of file unexpected (expecting "fi")`. The step failed with exit code 2. This is a CI evidence-collection defect, not a connected-test failure.

The log does **not** establish that `android-room-performance.json` was copied into the V3.9 evidence artifact. The 117-test result confirms the instrumentation test method completed, but the actual 10k/50k timing, PSS, page-count and query-plan values have not been inspected from a preserved JSON report. Do not publish Android performance numbers from this run.

Because the emulator step failed, later standalone debug/release APK and release-signing steps did not execute. The instrumentation APK was built as part of the connected-test task, but no standalone debug or signed release APK is claimed for this run. Release certificate continuity remains open.

## Correction in Batch 42.78

The workflow now calls `tools/run_v39_connected_tests_and_collect.py` as one command. The helper runs the Gradle connected-test task, pulls the app-private report with `adb exec-out run-as`, validates JSON structure, both 10k/50k datasets and exact-once export parity, and returns a failure if a successful test run does not produce complete benchmark evidence. When tests fail, it still attempts to preserve a valid partial report before returning the original test exit code.

V3.9 remains **OPEN** until this corrected exact source completes CI and the JSON artifact, APKs, and remaining release evidence are inspected. V3.10 remains the physical-device acceptance milestone.
