# V3.9 instrumentation setup failure review — Batch 42.86

- Supplied Actions log: `StudyForge-full-log.txt` (SHA-256 `6ae90297d0af1535282583dde1734185827daabb4a238c2b59921d756370fa08`).
- Checkout commit shown by Actions: `62c898d4d84caea21dfcf227861aab40c18d44bb`.
- Exact ZIP-to-commit mapping is **not established** by this log. The CI log's collector diagnostic wording also differs from the Batch 42.85 collector source, so this run is not accepted as proof that the exact Batch 42.85 ZIP was tested.
- Source/static guards passed early in the run: report inspector 8/8, V3.5 integration guard 12/12, V3.9 regression guard 35/35 and CI inventory 4/4 (205 commands).
- Android 15 connected instrumentation started 117 tests. Fifteen tests in `StudyDatabaseRuntimeTest` failed at `setUp()` line 46 with `IllegalStateException: Unable to create instrumentation report directory: /data/user/0/com.studyforge.app.test/files`. The same setup exception is repeated across the failed cases; this is one shared test-harness setup failure, not 15 independent Room assertion failures.
- The V3.9 JSON marker was absent because the test class failed in `@Before`, before the benchmark method could run. The collector then attempted the instrumentation package and reported it unknown. The report artifact was not recovered; the run did not establish Android Room 10k/50k metrics.
- Earlier emulator startup logged a transient `adb: device offline`; the emulator subsequently reported boot complete and the connected test task started. The log also reports emulator color-buffer errors, but the direct test failure is the `filesDir` setup check; no evidence proves the graphics warnings caused it.

## Root cause and correction

The new hard precondition added in Batch 42.85 assumes the instrumentation APK's `Context.filesDir` can be created. The Android 15 run disproves that assumption: `mkdirs()` did not make the directory available, so every test in this class aborted before its test body. Batch 42.86 removes the instrumentation-context directory dependency. It uses the already-provisioned target application Context from `ApplicationProvider` for optional report-file writes while the test is running. The compact `Log.i`/stdout marker remains the primary collection path. If marker capture fails, the collector tries both target and instrumentation package sandboxes and prints package diagnostics rather than assuming the test package is present.

## Validation boundary

This is a source-level correction. Local source guards, Python compilation, workflow YAML, protected plan hash, checksums and ZIP integrity must pass before delivery. The Android 15 connected suite, JSON marker, complete 10k/50k report, connected-test XML, JVM/lint/APK/release and signing evidence still require a fresh run of the exact Batch 42.86 source. V3.9 remains OPEN; V3.10 remains physical-device acceptance.
