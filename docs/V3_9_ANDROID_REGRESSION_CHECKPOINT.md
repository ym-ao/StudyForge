# V3.9 Android regression and performance checkpoint

**Current source:** V3.2 Batch 42.84 — handoff ZIP identity guard correction (2026-12-29)  
**Status:** OPEN — run 52593057104 stopped before Gradle at the handoff ZIP-name guard (178/179). Batch 42.84 corrects the guard; Android Room report collection and connected-test execution remain unverified in this run.

**V3.9 status: OPEN — the latest supplied Actions log checked out `62c898d4d84caea21dfcf227861aab40c18d44bb` and reached Android 15 instrumentation, but 15 `StudyDatabaseRuntimeTest` cases failed in shared setup because the instrumentation Context `filesDir` could not be created. The benchmark method did not run, so no marker or Android Room report was produced; the instrumentation package was unavailable to the post-task fallback. Batch 42.86 removes the instrumentation `filesDir` precondition, writes optional report files through the target-app Context, and retains marker-first capture with both-package fallback diagnostics. Exact ZIP-to-commit mapping remains unproven; exact-source runtime validation is required.**

## Purpose

V3.9 is the second broad Android checkpoint after V3.5 integration. It re-runs the accumulated regression suite against one exact cumulative source revision, preserves run-specific reports, and records what the available performance evidence actually measures. It is not a feature freeze or a substitute for V3.10 physical-device acceptance.

## Regression coverage carried into this checkpoint

| Area | Existing regression evidence to retain | Required result in the V3.9 run |
|---|---|---|
| Room migrations and populated database | `StudyDatabaseRuntimeTest.kt`; migration verifiers 7→17 | All migration/source guards and Android Room runtime tests pass; populated records survive supported migrations. |
| Backup / restore | schema-15 compatibility verifiers; `realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase` | Legacy compatibility, payload identity, relationships, media, history, versions, idempotency, rollback and real file round-trip tests pass. |
| Question authoring and formats | `StudyQuestionFormatRenderingTest.kt`; format rules and lifecycle verifiers | MCQ, True/False, Multi-select, Matching, Ordering, Cloze, Flashcard, Multipart, Numerical, Derivation and Image Occlusion paths remain green where covered. |
| Study queue / scheduler | `StudyDatabaseRuntimeTest.kt`, `StudyQueueQueryTest.kt`, `ReviewSchedulerTest.kt`, `Fsrs6ReferenceInvariantTest.kt` | Stable IDs/order, preset filters, new/due/review caps, session restore, Forgotten recovery, explicit ratings and FSRS reference vectors pass. |
| Exam and history | Room runtime and question-format rendering tests | Saved response snapshots, scoring/evaluation parity, version stability, reopen and backup history paths pass. |
| Study Log | `StudyLogPagedScreenTest.kt`, `StudyQuestionFormatRenderingTest.kt`, Study Log source guards | Keyset paging, stable cursors, filters, bulk action scopes, retry context, incident navigation, trends, export and cleanup regressions pass. |
| Accessibility / UI | existing Compose accessibility and responsive-layout guards | Semantics, touch targets, keyboard/scroll interactions, dialogs and narrow-screen layout guards pass. |
| Packaging / release | Android CI workflow | Kotlin instrumentation runtime packaging, lint, JVM task, Android 15 connected tests, debug APK and conditional signed release APK complete. |

A source guard verifies that these critical test files and named regression cases remain present. It does not replace executing the tests.

## Performance evidence policy

### Host-only evidence already available

The supplied workflow run `52509671994` executed the host Python/SQLite benchmarks with synthetic datasets of 10,000 and 50,000 rows. The V3.2 Study Log benchmark reported:

| Study Log operation | 10k rows median | 50k rows median |
|---|---:|---:|
| First page (50 rows) | 0.061 ms | 0.062 ms |
| Next page (50 rows) | 0.064 ms | 0.065 ms |
| Filtered search page | 1.234 ms | 7.627 ms |
| Global aggregate | 0.800 ms | 5.121 ms |
| Category aggregate | 1.103 ms | 7.171 ms |
| Incident history | 1.009 ms | 6.014 ms |
| Incident summary lookup | 0.340 ms | 2.407 ms |

The host benchmark also completed exact-once export coverage (10,000/10,000 and 50,000/50,000 IDs), bounded 50-row pages, filter/order/aggregate checks and scoped bulk-update checks. Its reported Python page-materialization peak is Python allocation telemetry, not Android heap usage. The general library/queue benchmark likewise reported its functional/index/boundedness checks passing at both sizes. A fresh local rerun of both host scripts on the Batch 42.77 source is preserved as `evidence/V3_9_host_benchmarks_local.json` with its explicit host-only evidence label.

**These numbers are not Android Room measurements, emulator measurements, phone measurements, frame-time measurements, or a certification of user-perceived performance.** Host SQLite and Android Room have different runtime, storage, scheduling and UI costs. Do not compare these timings to Android budgets.

### V3.9 CI evidence capture added

The workflow is intended to save machine-readable output for both host benchmarks and upload a V3.9 evidence artifact containing:

- `library-study-queue.json` — synthetic 10k/50k library and queue workload;
- `study-log.json` — synthetic 10k/50k host Study Log workload, query plans and functional checks;
- `android-room-performance.json` — real Android Room 10k/50k workload, p50/p95 query measurements, export parity, SQLite page metadata, Android process PSS and representative SQLite query plans;
- `release-signing-certificate.txt` — public SHA-256 certificate fingerprint when release signing is configured;
- JVM test XML, lint HTML and the produced APKs when present.

The connected-test XML remains in its dedicated artifact. Artifacts are uploaded with `if: always()` so failures retain diagnostic output.

### Android/Room instrumentation executed; measurement artifact not yet recovered

The Android instrumentation suite now includes `v39AndroidRoomPerformanceRunsDeterministicTenAndFiftyThousandRowWorkloads`. It seeds deterministic 10k and 50k Question + Study Log datasets in a real Room database on the Android test target, then records p50/p95 timings after warmups for first/next Study Log pages, filtered search, count, aggregates, incident history, Library count, Study queue snapshot and question hydration. It also records full keyset export row/unique-ID parity, SQLite page count/page size, representative `EXPLAIN QUERY PLAN` details, seed duration, Android process PSS before/after, API level and emulator model. The Batch 42.77 run completed the instrumentation test, but its report-collection step failed before the JSON was preserved. Batch 42.78 replaces the multiline shell block with a single Python collector command that validates both datasets and export parity.

This is Android Room/SQLite instrumentation, not a physical-phone benchmark. It does not yet measure Compose frame/jank behavior while scrolling Library, Study queue or Study Log. The new instrumentation method adds one connected test to the previous 116-case suite. Run `52516832348` confirmed **117 connected tests** completed with zero skips and failures. The V3.9 CI run must inspect the report and confirm both dataset entries and all functional parity assertions. The UI frame/jank profile remains an explicit follow-up if not supplied by a dedicated Macrobenchmark run.

No absolute Android latency threshold is retroactively invented from host data. Compare repeated runs only under the same emulator/API/runner configuration and declare any regression threshold before interpreting results. Do not add indexes or rewrite queries speculatively; use measured Android/Room evidence and preserve migration tests for any schema change.

## V3.9 run review — Actions run 52516832348

The supplied log records checkout commit `4d78c88bc3307bfd5a593824973067e26062ff86` on `main`. The V3.9 source guard passed 27/27; the CI inventory recorded 205 unique Python commands; lint succeeded; the JVM unit-test task succeeded but was marked `FROM-CACHE`; instrumentation APK compilation/packaging and Kotlin runtime DEX checks completed; Android 15 connected instrumentation finished **117/117 with zero skips and zero failures**. The connected-test report artifact (ID `18143661008`) and V3.9 evidence artifact (ID `18144225077`) were uploaded.

The workflow then failed in the report collector. The emulator runner executed the multiline `if/then/else/fi` script block as separate shell commands, producing `Syntax error: end of file unexpected (expecting "fi")`. This is a post-test CI collection failure, not a connected-test failure. The actual Android Room JSON was not confirmed in the uploaded evidence artifact, so the 10k/50k p50/p95, PSS, SQLite page and query-plan measurements cannot yet be interpreted. Later standalone debug/release APK and release-signing steps did not run. See `evidence/V3_9_workflow_52516832348_review.md` and the preserved full log.

Batch 42.78 changes only the CI orchestration/evidence collection and documentation: a single Python command runs the connected tests, pulls the app-private JSON with `adb exec-out run-as`, validates both 10k/50k datasets and exact-once exports, and returns a failure when a successful test run lacks complete report evidence.

## Exact-source GitHub Actions acceptance procedure

1. Run the corrected workflow from the exact Batch 42.78 source and record the ZIP SHA-256, commit SHA, branch, workflow run ID/URL, runner, JDK and Gradle versions.
2. Confirm the V3.9 source guard, complete unique Python verifier inventory, migration/backup/Study Log/architecture guards and both benchmark scripts pass.
3. Confirm `:app:lintDebug`, `:app:testDebugUnitTest`, instrumentation APK compilation/DEX verification, and `:app:connectedDebugAndroidTest` complete. Inspect the connected XML from that same run; record unique, passed, failed, error, skipped and duplicate/conflicting test counts.
4. Confirm `:app:assembleDebug` and, only when signing secrets are configured, `:app:assembleRelease` complete. A missing signing configuration is **skipped**, not passed.
5. Download and inspect `StudyForge-V3.9-regression-evidence`; compare the public certificate fingerprint with a trusted fingerprint from a previously distributed release. A captured fingerprint alone does not prove continuity.
6. Record any failed, skipped or unavailable gate as open. Do not infer Android performance from host benchmarks or accept V3.9 until all mandatory evidence has been reviewed.

## Prior workflow evidence — Batch 42.76 baseline

The supplied Actions log for run `52509671994` checked out commit `0565557dae6d380d53cc9b69c2dad32b8a984c3b`. It records lint success, `:app:testDebugUnitTest` success with the task marked `FROM-CACHE`, Android 15 connected tests **116/116 with zero skipped/failed**, debug APK build/upload, release keystore and expected alias validation, and signed release APK build/upload. The signed APK build is established; certificate fingerprint continuity against an earlier distributed release is not. The log also ran the host-only 10k/50k benchmarks.

The workflow log proves the checked-out commit and successful gates for that run, but the exact Batch 42.76 ZIP-to-commit byte identity was not independently established. Therefore this evidence is a prior CI baseline, not a claim that the exact Batch 42.78 ZIP has already passed V3.9.

## Protected invariants

- App version `2.1.24`, versionCode `28`.
- Package/application ID `com.studyforge.app`.
- Room schema `17`; JSON backup schema `15`; existing migrations and legacy compatibility.
- FSRS formulas, scheduling state transitions, review history and queue semantics.
- Offline-first behavior and release signing identity.
- Original `StudyForge_Plan.txt` remains byte-for-byte unchanged; SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

No production Kotlin, persistence schema, scheduler, or UI behavior is changed in this checkpoint-preparation batch. V3.10 remains the physical-device acceptance milestone; do not request intermediate phone testing.

## Exit criteria

V3.9 is accepted only after exact-source CI evidence is reconciled, all regression gates pass, any failure is resolved and rerun, the Android/Room 10k/50k report is inspected for both datasets and functional parity, any UI frame/jank follow-up is explicitly tracked, and release signing continuity is checked against a trusted prior fingerprint. Until then, status remains **OPEN — 117/117 connected tests passed; benchmark report collection failed**.


## Latest run review — Actions run 52534457533 (Batch 42.81)

The supplied log checked out commit `503f13c59babbeb67508de534e127871a0ccad50`. V3.5 integration passed 12/12 and V3.9 source guard passed 29/29. The workflow then failed in `tools/verify_v3_final_acceptance.py` because it searched workflow YAML for `:app:connectedDebugAndroidTest`, although the current emulator step invokes `tools/run_v39_connected_tests_and_collect.py`, which runs that Gradle task and retrieves the Room JSON via ADB. This is a stale verifier contract, not a connected-test failure. The run stopped before Gradle; its connected-test artifact was empty and its V3.9 evidence artifact contained only two host benchmark files (2,202 bytes). No fresh Android Room metrics, connected-test results, APK outputs or signing evidence are accepted from this run. Batch 42.81 updates the legacy verifier to validate the complete workflow → collector → Gradle chain and adds a regression assertion. See `evidence/V3_9_stale_legacy_verifier_batch_42_81_review.md`.


## Latest run review — Actions run 52539100937 (Batch 42.82 source-fix basis)

The supplied log checked out commit `a57c2cf7ea6848f991f17d137e1166422f4948dc`. Android 15 connected instrumentation completed **117/117 tests with zero skipped and zero failed**, and the connected-test Gradle task reported `BUILD SUCCESSFUL`. The collector then failed with `Expecting value: line 1 column 1 (char 0)`, indicating that the bytes it attempted to parse were not a JSON document. This is a post-test collection/validation failure, not a test assertion failure.

The collector's prior implementation used a relative `files/v39-android-room-performance.json` path and did not inspect the resolved app sandbox directory, target file metadata, or a bounded prefix of the returned payload. Batch 42.82 now resolves the app data directory with `run-as ... pwd`, constructs an absolute report path, checks file metadata, decodes UTF-8 with optional BOM, and includes byte count/prefix in malformed-payload diagnostics. This is a robustness and observability correction. The log does not establish the deeper reason the returned bytes were non-JSON, so no narrower runtime root cause is claimed.

Artifacts uploaded by run `52539100937`: connected-test reports ID `18151934273`, 367,734 bytes, SHA-256 `5d84a4db818c6e42f46e54677677ea0a9274d2f03a91fff95c3186d020d0b428`; V3.9 evidence ID `18152977021`, 24,113,705 bytes, SHA-256 `3e3d5f47a61ea5aa83719850721bb1a9d8a1e91c80eec52372b90a11d7c16a20`. The evidence artifact did not establish a validated Android Room JSON report. A fresh exact-source run is required before accepting Android metrics or V3.9.


## Latest run review — Actions run 52544040201 (Batch 42.83 source-fix basis)

The run checked out `704c8eed464668d69625841c1799bdafec2508d2`. Android 15 connected tests completed **117/117**, with zero skips and failures, and Gradle reported `BUILD SUCCESSFUL` for the connected-test task. The collector then failed at `run-as` with `unknown package: com.studyforge.app`. The merged instrumentation manifest in the log identifies `com.studyforge.app.test` as the instrumentation APK and `com.studyforge.app` as its target. The log does not prove exactly why the target package was unavailable after the suite.

Batch 42.83 explicitly sets `testApplicationId = "com.studyforge.app.test"`, writes the report through `InstrumentationRegistry.getInstrumentation().context`, and reads it from the instrumentation package. It also prints the installed third-party package list if that package cannot be resolved. This is a source-level correction; exact-source CI must confirm the instrumentation sandbox is still available after the connected-test task and validate both 10k/50k datasets. V3.9 remains OPEN.


## Batch 42.85 report capture correction

The supplied run reached connected instrumentation but the benchmark test failed with a missing report file, and post-task `run-as` could not resolve the instrumentation package. The test now creates its instrumentation files directory and emits compact JSON on one marker line; the collector captures and validates that marker from Gradle output before attempting the legacy sandbox fallback. This correction requires a fresh exact-source CI run.


## Batch 42.86 instrumentation Context correction

The latest supplied Android 15 log shows 15 connected tests failing at the same `StudyDatabaseRuntimeTest.setUp()` check: `InstrumentationRegistry.getInstrumentation().context.filesDir` could not be created. The test class therefore aborted before the V3.9 benchmark body ran, explaining the missing JSON marker. Batch 42.86 no longer treats instrumentation `filesDir` creation as a prerequisite. Optional report files use the target-app Context obtained through `ApplicationProvider`; the compact marker remains primary. The collector tries both target and instrumentation package IDs only as a fallback and prints installed-package diagnostics. This is a test-harness/evidence-path correction, not a production Room behavior change.

The supplied log's checkout commit is `62c898d4d84caea21dfcf227861aab40c18d44bb`, but exact ZIP-to-commit identity is not established. V3.9 remains OPEN until a fresh exact Batch 42.86 run passes connected tests and produces validated 10k/50k Android Room JSON plus matching connected-test XML and the remaining JVM/lint/APK/release/signing evidence.
