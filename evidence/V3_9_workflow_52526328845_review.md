# V3.9 workflow 52526328845 review — Batch 42.78

- Checked-out commit: `280efa0a284be2dfd5e00fcfa932a059b6e13ee4`.
- The workflow stopped in `tools/verify_v2_source_integrity.py` at line 134. Its stale assertion required the literal `connectedDebugAndroidTest` string in `.github/workflows/android-apk.yml`.
- Batch 42.78 had intentionally moved the Gradle invocation into `tools/run_v39_connected_tests_and_collect.py`; the workflow calls that helper as one emulator-runner script command. The verifier had not been updated to follow the new call path.
- The failure occurred before Gradle execution. No connected Android tests, Android Room benchmark JSON, lint/unit Gradle task execution, standalone APK build, or release signing result is established by this run.
- The V3.9 evidence artifact was only 1,167 bytes (artifact `18147270805`, SHA-256 `3de99ee9535825d9f2ab4d10f2c4660a3036221ed284792bf1a9f61a1c2d4f31`) and did not contain the missing runtime evidence.
- Batch 42.79 updates the legacy source-integrity verifier to require both edges: workflow → single-command Python collector, and collector → `:app:connectedDebugAndroidTest` plus ADB report retrieval.
- Local static validation of the corrected verifier passes. A fresh exact-source Actions run is still required.
