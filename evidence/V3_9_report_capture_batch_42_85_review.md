# V3.9 report persistence and collection review — Batch 42.85

- GitHub Actions run: `52595533531`.
- Checkout commit: `822b9c753eff40f76472c6683685b7d93f2e5369`.
- Supplied log SHA-256: `d4ff3bbbba94fd936c1c29bbf7b61d67e04a4a22df6285237e4ba2720139852b`.
- `:app:lintDebug` passed; `:app:testDebugUnitTest` passed from cache.
- Android 15 connected suite started 117 tests; one failed in `v39AndroidRoomPerformanceRunsDeterministicTenAndFiftyThousandRowWorkloads` with `FileNotFoundException` for `v39-android-room-performance.json`.
- After the test task, `run-as com.studyforge.app.test` reported unknown package. The test APK sandbox therefore cannot be treated as a durable post-task collection channel.
- Batch 42.85 creates the instrumentation `filesDir` before writing and emits a compact one-line JSON marker. The collector captures Gradle output and validates that marker before attempting the legacy app-private file fallback.
- This is a targeted correction based on the observed report-write/collection failures. The precise reason the prior report write raised `ENOENT` is not established by the supplied log; directory creation is a defensive correction, not a claim that the underlying Android runtime cause is proven.
- V3.9 remains OPEN. No successful connected-test result, complete Android Room benchmark, APK/release/signing evidence, or physical-device acceptance is claimed for this run.
