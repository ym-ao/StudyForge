# V3 Completion Acceptance Matrix

**Planning baseline:** V3.2 Batch 42.24 (documentation-only acceptance inventory)  
**Source baseline:** `StudyForge-V3.2-Batch-42.23-Connected-Test-Follow-Up.zip`  
**Status:** Work inventory established; acceptance is not declared.

This matrix turns the existing V3 roadmap into evidence-based completion gates. It does not replace `StudyForge_Plan.txt`, authorize feature expansion, or change implementation contracts. A source file or test method existing is not proof that the feature passed runtime acceptance.

## Evidence labels

- **Source present:** implementation/test source exists in the baseline.
- **Static verified:** a source-contract verifier passed; it does not execute Android behavior.
- **JVM passed / Room passed / Compose passed:** the relevant executable test ran successfully on the exact cumulative commit.
- **Pending:** evidence has not yet been inspected or is not available for this baseline.
- **Accepted:** all required evidence for that row and its downstream lifecycle has been reviewed.

## Current CI evidence reconciliation

The supplied Batch 42.23 handoff records an earlier Android 15 connected-test report of **100 tests: 96 passed, 4 failed** and says the four failures were addressed in source but still require a fresh emulator run. A later user screenshot shows a GitHub Actions `build` job succeeded and visibly includes the Room runtime test step. The screenshot does not expose the XML counts or test names.

Therefore the fresh run is **workflow-success evidence**, while exact connected-test totals and per-test outcomes remain **pending report inspection**. Do not overwrite the 96/4 historical baseline until the XML artifact from the exact matching commit is inspected.

## Acceptance inventory

| Workstream | Source/evidence locations | Required end-to-end evidence | Current status |
|---|---|---|---|
| Question-format lifecycle | `QuestionFormatRegistry.kt`, `StudyScreens.kt`, `StudyContent.kt`, `StudyQuestionFormatRenderingTest.kt`; format-specific `*RulesTest.kt` | Create/edit, validate, save/reopen, Study render/answer/grade, Exam, history, version restore, backup round-trip for each supported format | Source present; complete matrix pending |
| MCQ / True-False | `AdvancedQuestionResponseRules.kt`, `QuestionAuthoringRules.kt`, `StudyQuestionFormatRenderingTest.kt` | Authoring, rendering, grading, saved history, backup and legacy compatibility | Evidence review pending |
| Multi-select | `MultiSelectRules.kt`, advanced response tests and rendering tests | Selection semantics, validation, grading, history and backup | Evidence review pending |
| Matching / Ordering | `MatchingOrderingRules.kt`, `StudyScreens.kt`, rendering tests | Pair/order validation, rendering, answer grading and history snapshots, including absent optional choices | Evidence review pending |
| Cloze | `ClozeRules.kt`, rendering tests | Cloze parsing, answer evaluation, editor/save/reopen and backup | Evidence review pending |
| Multipart | `MultipartExamRules.kt`, exam evaluation/history tests | Part-level validation, scoring/partial credit, result/history restore | Evidence review pending |
| Numerical Practice | `NumericalTemplateEngine.kt`, `NumericalTemplateCodec.kt`, `NumericalPracticeScreen.kt`, `NumericalTemplateEngineTest.kt` | Seeded generation, units/dimensions, precision/tolerance, distractors, authoring, Study/Exam/history/backup | Source and focused tests present; Android acceptance pending |
| Derivation | `DerivationRules.kt`, Derivation editor/practice source, derivation tests | Lossless authoring, malformed mixed payload rejection, save/reopen, practice/evaluation, history and backup | Source and focused tests present; Android acceptance pending |
| Image Occlusion | `ImageOcclusionRules.kt`, rendering/history tests | Mask geometry, rendering, answer evaluation, Exam/history/backup | Evidence review pending |
| Rich content blocks | `ContentBlockParsing.kt`, `TextFormattingRules.kt`, media import and question rendering tests | Text, equations, images, tables/graphs and supported block content survive authoring, rendering, history and restore | Evidence review pending |
| Study queue / scheduling | `ReviewScheduler.kt`, `StudySessionRules.kt`, queue/recovery tests | Due/New ordering, caps, stable snapshots, rating transitions, Forgotten recovery and persisted scheduling | Protected behavior; regression evidence review pending |
| Session/process restoration | `StudySessionRules.kt`, `StudySessionCollectionRules.kt`, `StudySessionPresetRules.kt`, snapshot restoration tests | Pause/resume, navigation, background/process recreation, restored queue and answers | Focused source tests present; Android acceptance pending |
| Exam and saved history | `ExamAttemptRules.kt`, `ExamAttemptHistoryRules.kt`, snapshot/evaluation rules and history tests | Completeness, scoring, snapshots, reopen/retry, version stability and backup | Evidence review pending |
| Backup / restore | `QuestionInterchange.kt`, `Backup*Rules.kt`, backup tests | Schema-15 populated round-trip, IDs/relationships/media/history/versions, malformed input rejection, transaction rollback and idempotency | Static/source coverage present; populated Android runtime acceptance pending |
| Room migrations | `StudyDatabase.kt`, `StudyDatabaseRuntimeTest.kt` | Supported historical schemas to Room 17 with populated fixtures and no loss | Android runtime report required |
| Study Log | `StudyLogQuery.kt`, `StudyLogRepository.kt`, `StudyLogPagedScreen.kt`, `StudyLogPagedScreenTest.kt`, `StudyDatabaseRuntimeTest.kt` | Keyset paging, stable cursors, filters, bulk scopes, incident navigation, full-history parity, retry/read state and cleanup | Latest source fixes present; fresh connected XML pending |
| Performance | `tools/benchmark_v32_study_log.py`, `StudyDatabaseRuntimeTest.v39AndroidRoomPerformanceRunsDeterministicTenAndFiftyThousandRowWorkloads`, Study Log Room implementation | Host functional/scalability benchmarks plus Android Room 10k/50k page/search/aggregate/incident/export p50/p95, exact-once export, SQLite page metadata, representative query plans and process PSS; UI frame/jank separately | Host evidence exists; Android instrumentation is source-added and awaits exact V3.9 CI report; UI frame/jank remains separate |
| Accessibility / responsive UI | Compose UI tests and production screens | Semantics, keyboard, scrolling, dialogs, narrow-screen layouts and process restoration | Coverage review and Android evidence pending |

## Mandatory CI report review for Batch 42.23

1. Confirm the successful workflow run's commit SHA matches the exact Batch 42.23 source.
2. Download the connected-test report artifact from that run.
3. Read the XML summary and enumerate every test case, failure, skipped test and retry.
4. Confirm the four earlier Study Log failures are absent or document any remaining failure precisely.
5. Check Room runtime tests separately from Compose UI tests.
6. Record the artifact name, commit SHA, workflow run URL/ID, total/passed/failed/skipped counts and date in `BUILD_STATUS.md`.
7. Update the handoff and implementation status only after this evidence is reconciled.

## V3 checkpoint gates

### V3.5 — Android integration

- Exact cumulative source builds with Gradle/Kotlin/KSP.
- JVM unit tests pass.
- Room runtime and historical migration tests pass.
- Compose connected tests pass on the Android emulator.
- Android lint passes.
- Debug and signed release APKs assemble.
- Package and signing identity continuity is checked.
- Populated-database/backup checks are included.

### V3.9 — broad regression and performance

- Full verifier inventory, JVM, Room, Compose, lint and APK checks pass.
- All format lifecycle rows have evidence and no unexplained gaps.
- Backup/restore, migration, Exam/review history and Study Log parity pass.
- Android Room 10k/50k instrumentation report is inspected for both datasets, API/device, seed, repetitions, p50/p95, exact-once export, SQLite page metadata and process PSS.
- UI frame/jank measurements are captured separately or remain explicitly open; process PSS is not UI frame evidence.
- Any performance threshold is declared before results are interpreted; host SQLite timings are not substituted for Android measurements.

### V3.10 — physical-device acceptance

Only at this milestone request the planned phone session. Record device model, Android version, APK version/code and signing identity. Verify install/update, existing-data retention, representative author/edit/study/exam/history flows, Study Log, backup/restore, offline-first behavior, navigation, keyboard/dialog/scrolling and background/process restoration. Record defects and acceptance explicitly.

## Protected invariants

Unless an independently justified change is approved, preserve app version/code **2.1.24 / 28**, Room schema **17**, JSON backup schema **15**, package identity, release signing identity, offline-first behavior, FSRS/scheduling behavior, migration compatibility, and the original `StudyForge_Plan.txt` byte-for-byte. Its expected SHA-256 is:

`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`

No physical-device acceptance is requested before V3.10. V4 remains planning-only until V3.10 is accepted.

## Next action

Inspect the successful GitHub Actions run's exact commit and connected-test XML. The GitHub connection is not yet confirmed in this work session, so this document deliberately leaves those report fields pending rather than fabricating results.
