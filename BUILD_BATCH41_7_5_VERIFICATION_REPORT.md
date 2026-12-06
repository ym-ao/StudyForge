# Batch 41.7.5 verification report

- Focused Study renderer source verifier: **27/27 passed**.
- Python tool compilation (`python3 -m compileall -q tools`): **passed**.
- Uploaded GitHub Actions log archive: **31/32 connected tests passed**; the sole failure is the combined Derivation retry wait at test line 124.
- Added CI retention for Android connected-test XML/HTML reports and emulator additional output (`if: always()`, 14-day retention).

Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected emulator tests, APK assembly and physical-device tests were **not run locally**. Runtime acceptance remains pending a fresh GitHub Actions run.
