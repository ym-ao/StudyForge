# Batch 42.76 GitHub Actions evidence summary

- Workflow: `https://github.com/ym-ao/StudyForge/actions/runs/52509671994`
- Run ID: `52509671994`
- Checked-out commit: `0565557dae6d380d53cc9b69c2dad32b8a984c3b`
- Job result: success.
- Runner: Ubuntu 26.04 hosted runner; JDK 17; Gradle 8.13.

## Verified from the supplied full Actions log

| Gate | Log evidence | Interpretation |
|---|---|---|
| CI Python/static verifier stages | Completed; verifier inventory reported 204 unique commands; CI architecture guard passed 9/9 | Workflow stages passed; inventory count is not a claim that every command was run locally. |
| Android lint | `:app:lintDebug` — `BUILD SUCCESSFUL` | Passed. |
| JVM unit task | `:app:testDebugUnitTest` — `FROM-CACHE`; `BUILD SUCCESSFUL` | Successful Gradle task with cached outputs; do not label as freshly executed. No JVM XML artifact was attached to the supplied log archive. |
| Kotlin runtime packaging | DEX diagnostics found `kotlin/jvm/internal/Intrinsics` in target and instrumentation APKs | Passed. |
| Android 15 connected tests | 116 started, 116 finished, 0 skipped, 0 failed; `BUILD SUCCESSFUL` | Passed on `emulator-5554 - 15` / API 35. |
| Debug APK | `:app:assembleDebug` successful and artifact uploaded | Artifact ID `18140256802`; artifact name `StudyForge-V3.1-dev-debug-apk`. |
| Release signing preparation | Keystore and expected alias `studyforge-release` validated | Configuration/alias gate passed. No prior-release certificate fingerprint comparison is shown. |
| Signed release APK | `:app:assembleRelease` successful and artifact uploaded | Artifact ID `18141135351`; artifact name `StudyForge-V3.1-dev-signed-apk`. |
| Host scalability benchmarks | Library/queue and Study Log scripts ran at 10k/50k | Functional host SQLite evidence only, not Android Room/device performance. |

Connected-test artifact: `https://github.com/ym-ao/StudyForge/actions/runs/52509671994/artifacts/18140900373` (artifact ID `18140900373`).

Debug APK artifact: `https://github.com/ym-ao/StudyForge/actions/runs/52509671994/artifacts/18140256802` (artifact ID `18140256802`).

Signed release APK artifact: `https://github.com/ym-ao/StudyForge/actions/runs/52509671994/artifacts/18141135351` (artifact ID `18141135351`).

## Evidence boundaries

- The Actions log establishes the checked-out Git commit above. It does not independently establish byte-for-byte identity between that commit and the Batch 42.76 ZIP.
- The successful JVM Gradle task was a cache hit; the supplied archive does not include a JVM JUnit XML report.
- Signed release APK assembly and upload succeeded. Certificate continuity against a previously distributed APK is not established without a trusted prior fingerprint comparison.
- Host Python/SQLite benchmark outputs are not Android/Room/device performance results.
- No physical-device acceptance is established; that remains V3.10.
