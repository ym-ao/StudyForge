# Batch 42.81 — stale V3 acceptance verifier root-cause review

- **Actions run:** `52534457533`
- **Checkout commit:** `503f13c59babbeb67508de534e127871a0ccad50`
- **Supplied log SHA-256:** `d05ee8a212813c907041130d498e096836664da99e8dc932361f71336b3e7405`
- **Observed failure:** `tools/verify_v3_final_acceptance.py` reported `CI includes Android lint, JUnit and emulator instrumentation` as FAIL (10/11).
- **Confirmed cause:** the legacy verifier searched `.github/workflows/android-apk.yml` for the literal `:app:connectedDebugAndroidTest`. The current workflow intentionally delegates connected-test execution to `tools/run_v39_connected_tests_and_collect.py`, which invokes Gradle `:app:connectedDebugAndroidTest` and collects the Room report using ADB. The workflow also retains direct lint and JVM unit-test steps. The verifier encoded the pre-collector workflow shape and therefore rejected the current valid wiring.
- **Correction:** update the legacy verifier to check direct lint/JUnit gates in workflow YAML and separately verify the workflow → collector → Gradle instrumentation chain. Add a V3.9 guard assertion so this legacy contract cannot silently regress.
- **Evidence boundary:** all V3.5 (12/12) and V3.9 source guards (29/29) passed before the legacy failure. The run stopped before Gradle; connected-test XML was not produced and the 2,202-byte V3.9 artifact contained only two host benchmark outputs. No fresh Android connected-test, Room metric, APK or signing result is claimed.
