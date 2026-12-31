## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

- GitHub Actions run `52956894754`: user-reported **success**, with build duration **5m27s**. The run confirms the corrected Batch 43.10 source passed the reported CI build. Individual test counts, APK artifact details, signing evidence and physical-device results are not inferred from the short result message.
- The archive-independence guard scans only Python verifier commands actually invoked by `.github/workflows/android-apk.yml`; its actionable diagnostics and synthetic positive/negative probes remain.
- Local static checks: architecture 13/13; current-handoff consistency 179/179; retry handoff regressions 4/4; retry diagnostics 8/8; Batch 43.07 optimization 10/10; CI inventory 4/4 (207 unique commands); changed Python compilation passed.
- Raw historical build logs and archived CI bundles have been removed from this clean delivery. Concise Markdown reviews and benchmark JSON remain. The latest CI result is summarized in `evidence/V3_10_CI_run_52956894754_review.md`.
- No app version, Room schema, backup schema, FSRS/scheduling, package/signing identity or protected original plan changes.

## V3.10 Batch 43.09 — self-excluding archive-identity guard (2026-12-31)

- CI source-guard maintenance: prevent the archive-independence checker from scanning itself while retaining coverage of all other verifiers and synthetic regression cases.
- No V4 work is started in this batch.

- Removed hardcoded ZIP identity from historical retry and current-handoff source verifiers. The current batch marker is now parsed from the handoff heading rather than duplicated in a Python constant.
- Added an architecture-level regression check prohibiting ZIP/archive filename coupling in `tools/verify_*.py`.
- Corrected the retry verifier workflow step so both scripts execute independently.
- Updated the legacy V2 source-integrity guard to validate the connected-test runtime gate instead of requiring the removed forced DEX rebuild.
- Preserved protected app-version/schema/signing checks and all runtime test gates.
- Static checks are not a substitute for a fresh GitHub Actions run.

## V3.10 Batch 43.07 — CI build-time optimization (2026-12-31)


- Starting source: cumulative Batch 43.05 ZIP. Latest supplied successful Actions log archive `logs_142838680132.zip`, SHA-256 `5bdfbddbc08481dcf43b7b3972de102e7f2a693353d59307cdb031a43e7ea85b`, preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`; extracted `0_build.txt` SHA-256 `a619be25f6035ccb3e2a51489084c439c385eeeb1e920f0aae7666a5681f2fa8`.
- The supplied run checked out commit `081eef2d8ae37b161f172a2939e40bce2711315f`. It completed 117/117 Android 15 connected tests, lint, JVM unit tests, debug APK assembly and signed release APK assembly. Room benchmark evidence contained both 10,000 and 50,000 datasets.
- Measured expensive diagnostic: the pre-emulator `:app:clean --no-build-cache` plus forced `:app:assembleDebug :app:assembleDebugAndroidTest --no-build-cache --rerun-tasks --info` took about 1m42s Gradle build time (roughly 2m15s wall time including daemon/startup and surrounding checks). It was originally added to investigate Kotlin `Intrinsics` packaging. The successful connected suite itself now exercises the instrumentation runtime; the diagnostic's own output also confirmed `Intrinsics` in the instrumentation APK.
- Removed only that redundant forced clean/rebuild DEX diagnostic from the default CI path. Kept the Android 15 connected suite (all 117 tests), lint, JVM tests, debug APK build/upload, conditional signed release APK build/upload, Room 10k/50k evidence collection, and Gradle enhanced caching.
- Added `verify_batch_43_07_ci_optimization.py` with 10 checks guarding the optimization and retained gates. Updated current-handoff verifier to reject reintroduction of the forced clean/rebuild and require the connected runtime gate.
- No Android runtime tests were deleted or weakened. No Gradle version upgrade, parallel emulator execution, or signing-path change was made.
- Expected saving is approximately 1–2 minutes, subject to runner variance. This is a source/workflow change only: the optimized workflow has not yet run in CI. Do not claim a measured post-change speedup or fresh APK build until the exact Batch 43.07 source completes GitHub Actions.
- V3.9 remains open for exact-source acceptance of this new workflow. User-reported full format testing is recorded separately and does not replace CI evidence.

Current source development is V3.10 Batch 43.10.

## V3.10 Batch 43.05 — optional-content retry test diagnostics (2026-12-30)

- Latest supplied Actions log archive: `logs_142801156872.zip`, SHA-256 `d519cf9932fd4c2dd8692cc4ac57f27b387f6d81a35bc19cd1ad52054fe8004a`; preserved byte-for-byte at `raw CI log/artifact (not bundled; see the retained review summary)`.
- CI run checked out commit `977127e494e22f8a3172dbc77b9784070563a6da`. Android 15 connected suite ran 117 tests: 116 passed, 1 failed in `failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry` with a generic 10-second Compose timeout. The uploaded archive did not include the XML test report or a stack frame identifying which wait failed. Do not infer a production UI defect from this evidence.
- Updated the focused Compose regression to exercise the actual Flashcard answer while optional content is pending; capture the expected `LOAD_ERROR`; name each asynchronous checkpoint (loader start, failure recorded, retry affordance, second attempt, successful content); and include attempt/failure state plus a recursive semantics snapshot in timeout diagnostics.
- Preserved the controlled first-failure gate and strict success checks: the retry must load the supplemental block, remove the retry affordance, preserve the revealed answer, and result in exactly two loader attempts.
- Added `verify_batch_43_05_retry_diagnostics.py` and registered it in CI. Updated the current-handoff verifier and Batch 43.04 regression guard for the new test contract and exact Batch 43.05 ZIP identity.
- No production StudyScreen change was made: the available log does not establish that the production retry UI is defective. No runtime tests were deleted; the 116 passing connected tests and migration/backup coverage remain intact.
- The supplied run measured lint 43s, JVM unit tests 12s, and connected Android tests 3m18s. Instrumentation APK verification/build was about 2m11s. This is cached CI timing, not proof of a faster future build. The 205 existing Python verifier commands remain; this batch adds one focused guard.
- Local source/static checks can be run for this batch, but Android/Kotlin compilation, JVM execution on this changed source, emulator execution, APK assembly, signing continuity and physical-device acceptance are **not yet verified**. V3.9 remains OPEN pending a successful exact-source CI run; V3.10 physical-device acceptance remains pending.

# StudyForge — Master Project Plan

## V3.10 Batch 43.04 — CI verifier repair and test-suite review (2026-12-30)

- Latest supplied Actions run: `52794650073`; checkout `e6e4db6e2783ea9b6d86f395497e4f259a2c165e`.
- Exact supplied log is preserved at `raw CI log/artifact (not bundled; see the retained review summary)` (SHA-256 `e5be22febad0b624eec397e69f3d1bd99449d7c20925feff19d1235393571911`).
- CI reached the static verifier stage. The V3.9 checkpoint passed **36/36**. The final V3 acceptance verifier failed **2/179**: stale current ZIP identity and an obsolete optional-content retry assertion that still expected the old message-only `waitUntil` implementation.
- Corrected the handoff verifier's batch/ZIP identity to this cumulative delivery and updated the retry regression assertion to verify the current `CompletableDeferred` handshake, explicit failure release, retry disappearance, and exactly two loader attempts.
- Added `verify_batch_43_04_regressions.py` and registered it in CI to prevent either stale-verifier regression.
- Test-suite review: retained functional JVM and Android connected tests, migration/backup contracts, and current V3.9 coverage. Removed no runtime regression tests because the supplied log contains no evidence that any are redundant or safe to delete. The stale historical source assertion was replaced, not kept as a duplicate.
- Build-time note: this run stopped before Gradle tasks; therefore it provides no measured Gradle/build duration. CI still has 205 pre-existing Python verifier commands; this batch adds one small guard. We did not weaken Android test coverage or remove migrations/backup checks to chase an unmeasured runtime.
- No Android connected-test, Room benchmark, APK, signing, or physical-device result is claimed for Batch 43.04. V3.9 remains OPEN pending exact-source CI evidence; V3.10 physical-device acceptance remains pending.
Current source development is V3.10 Batch 43.05. Batch 42.86: removed the instrumentation Context.filesDir setup precondition after Actions checkout 62c898d4d84caea21dfcf227861aab40c18d44bb showed 15 StudyDatabaseRuntimeTest cases aborting in @Before. The benchmark now writes optional report files through the target-app Context and keeps marker-first collection with both-package fallback diagnostics. Exact ZIP-to-commit mapping is unproven; V3.9 remains OPEN.

**Current source version:** 2.1.24
**Android versionCode:** 28

**Current source development is V3.2 Batch 42.86 (2026-12-29).** Batch 42.85 corrects V3.9 Room benchmark report persistence and collection after Actions run 52595533531 reached Android 15 instrumentation but the benchmark test failed writing its report and post-task instrumentation-package collection failed. Exact-source runtime validation remains pending; V3.9 is OPEN.

**Plan status:** Living plan; original blueprint preserved in `StudyForge_Plan.txt`  
**Platform:** Android (Kotlin + Jetpack Compose)  
**Working style:** Develop in staged releases, with each ZIP containing the source and updated project records.

> **Current source status:** StudyForge 2.1.24 / versionCode 28, Room schema 17, JSON backup schema 15. Current source is V3.2 Batch 42.84. Actions run 52593057104 checked out `21f86b66f2939c57fb34bdd1853322350558eddd`; 178/179 source checks passed and the only failure was a handoff ZIP filename assertion. Batch 42.84 corrects the assertion to compare the exact filename recorded in the handoff. The run stopped before Android Gradle stages; V3.9 runtime and performance evidence remain pending. V3.9 remains open; V3.10 is physical-device acceptance.

## Batch 42.84 — exact current ZIP identity guard (2026-12-29)\n\n- Corrected `verify_current_handoff_consistency.py`: it now compares the exact current ZIP filename, not a batch label where the handoff contains a filename.\n- The supplied run `52593057104` stopped before Gradle at this single guard failure (178/179). No Android runtime, Room benchmark, APK or signing result is claimed.\n- V3.9 remains OPEN; V3.10 remains physical-device acceptance.\n\n## Product vision

StudyForge is a customizable, offline-first Android learning and question-management app inspired by flashcard tools, but intended to support richer question types, mathematical content, dynamic numerical questions, AI-assisted generation, API-based publishing, spaced repetition, learning analytics, backup, and optional synchronization.

It should support MDCAT, board examinations, science, mathematics, and other learning needs. Personal/local use must remain possible without an account. The design should remain extensible without making the first useful releases dependent on cloud services.

## Non-negotiable product principles

1. **Offline first:** question creation, local library management, and study should work without an internet connection.
2. **Data ownership:** users must be able to export, back up, and restore their content.
3. **Stable identity and history:** question edits and migrations must not silently discard question IDs, collection links, scheduling data, or review history.
4. **Extensible question model:** new formats and content blocks should not force a full database redesign.
5. **Deterministic correctness:** numerical answer checking and validation should use tested code/formulas, not unverified AI claims.
6. **Safe AI integration:** AI-generated content starts as draft/unverified; private provider keys must never be embedded in the APK or committed to GitHub.
7. **Honest verification:** distinguish code written, tests run, CI build passed, and app tested on the user's device.

## Five major development versions

The following is the user's approved major-release structure. Smaller patch/minor releases are allowed inside each major version. A major version must not be described as complete merely because a basic implementation exists; use the acceptance criteria and implementation matrix.

### Version 1.0 — Core app

First useful offline-first release:

- Question library and collections.
- Rich question editor.
- LaTeX equation rendering.
- Flashcards and MCQs.
- Tags, search, and filters.
- Local database.
- JSON import/export.
- Basic review history.
- GitHub Actions APK building.

The first useful APK should be genuinely usable for study, not an empty prototype. The architecture should prepare for later releases without prematurely introducing AI/cloud dependencies. The 2.1.2 source added native offline LaTeX renderer integration and Markdown-like content previews. The 2.1.3 source adds exam/difficulty metadata, formatting shortcuts across question/answer/explanation fields, performance/exam/difficulty filters, and exam question navigation. The 2.1.5 source adds named saved library-filter presets with persistence and backup support. The 2.1.6 source adds a dedicated tag manager and normalized tag catalogue while retaining the legacy question tag strings. Structured TEXT/HEADING/LIST/LATEX/IMAGE/TABLE/GRAPH/DERIVATION blocks, offline image embedding, and selection-aware formatting are now source-implemented; advanced block-specific authoring and end-to-end runtime verification remain open.

### Version 2.0 — Learning engine

- Spaced repetition using **FSRS**.
- Exam mode and timed tests.
- Multiple study modes.
- Mistake tracking.
- Weak-topic analytics.
- Custom review settings.

The 2.1.2 source adds an FSRS-6 scheduler, persisted review/exam settings, additional study modes, configurable MCQ exams, and expanded analytics. The 2.1.3 source adds timed-exam question navigation and difficulty-based result breakdown. The 2.1.4 source adds ordered multi-step learning/relearning progression with saved step position; 2.1.5 adds saved library-filter presets; 2.1.6 adds tag management and a normalized catalogue. Version 2 remains open until CI/regression and real-device acceptance checks pass, and remaining advanced analytics/custom learning variants are complete.

### Version 3.0 — Scalable data and study foundation

- Room Paging 3 for the Library, with database-backed search, filters, sorting, and lazy loading.
- Repository/ViewModel data boundary; avoid holding the entire question table in root Compose state.
- Incremental one-card-at-a-time Study queue with stable session ordering so ratings cannot cause skipped or repeated cards.
- On-demand LaTeX, image, graph, and rich-content rendering; benchmark-driven indexes and large-library performance tests.
- Preserve offline-first behavior, question identity, collection membership, review logs, FSRS state, and backup compatibility.

### Version 3.1 — Deterministic numerical question engine

- Versioned variable-based numerical templates and reproducible variants.
- Safe deterministic formula evaluation; variable range/constraint validation.
- Units and conversions, absolute/relative tolerance, equivalent answers, rounding, and significant figures.
- Explanation substitution and validated automatic MCQ distractors.

### Version 3.2 — Stepwise problem solving and advanced formats

- Structured step-by-step derivations and progressive reveal/attempt flows.
- Rich multipart/partial-credit grading and accepted answer alternatives.
- Selected advanced formats from the original blueprint: multi-select, matching/ordering, and image occlusion/diagram labeling.
- End-to-end editor, Study, exam, scoring, analytics, accessibility, and backup/restore support for every added format.

The detailed sequence, acceptance gates, performance targets, data-safety constraints, and V2 exit gate are maintained in `VERSION_3_DELIVERY_PLAN.md`. V3 source implementation may proceed in an isolated workstream by user direction; do not merge/release V3 or declare V2 closed until the V2 transition checks are closed or explicitly accepted as deferred.

### Version 4.0 — AI and automation

- In-app AI generation through provider-independent interfaces.
- External API publishing, JSON/script workflows, validation pipeline, and draft/approve/publish workflow.
- Optional web dashboard.
- AI output remains editable and unverified until the user approves it. Provider secrets stay server-side and never ship in the APK.

### Version 5.0 — Cloud and expansion

- Optional accounts and cloud synchronization.
- Multi-device support and conflict resolution.
- Question sharing and multi-user expansion.
- Advanced analytics that require cross-device or broader learning-history aggregation.
- Local-only use must continue working without an account; sync must not silently overwrite conflicting edits.

## Smaller release numbering

Use semantic versioning within the major release, for example:

- `1.0.0` — initial release.
- `1.0.1` — patch/bug fixes.
- `1.1.0` — compatible feature additions.
- `1.2.0` — further improvements.
- `2.0.0` — major learning-engine milestone.

The historical paragraph below describes the 2.1.10 source snapshot, not the current source. Version 2.1.7 added schema-8 persistence and JSON backup foundations for structured content blocks, multipart question parts, and saved study-session presets. Version 2.1.8 adds user-facing text/heading/list/LaTeX block authoring and study-card rendering, multipart part authoring (not partial-credit grading), and basic saved-session save/apply/delete UI. Version 2.1.9 adds image selection with embedded offline rendering, plus table and numeric graph content blocks using the existing schema-8 media fields and backup serialization. Multipart timed exam presentation and weighted all-or-nothing per-part scoring are now implemented in source; manual within-part partial credit was added in 2.1.14; persisted whole-exam attempts, full session criteria editing, structured derivations, and richer table/graph authoring remain outstanding. That historical source retained the 2.1.6 tag manager, 2.1.5 saved filters, 2.1.4 ordered multi-step Learning/Relearning progression, 2.1.3 question metadata/filters/exam navigation, FSRS-6 scheduler, persisted study settings/modes, LaTeX renderer integration, and fixed signing workflow. That historical 2.1.10 snapshot used Room schema 8 and JSON backup schema 8. The release remains a source candidate until CI, migration, backup, and device checks pass. Do not reuse a version code. Increment it for every APK release. Do not mark Version 1 or Version 2 finished while important approved requirements remain incomplete.

## Next recommended work

The user has now reported the main V2 feature set tested, including Cloze stability, Anki-style one-card Study, rating controls and Dark Mode. The V3 scope is planned; V3.0 Batch 1 data foundation and Batch 2 production Library Paging integration are implemented in source. The final V2 transition gates listed in `VERSION_3_DELIVERY_PLAN.md` still need to close before a release/merge. Before merging Version 3.0 implementation:

1. Validate FSRS-6 against official upstream golden vectors for initial states, same-day updates, review transitions and short-term sequences.
2. Add and run Room runtime migration tests across the supported migration chain, preserving populated question, collection, review, content-block, multipart, preset and attempt records.
3. Execute a real Android JSON export/import round-trip covering image bytes, content blocks, multipart grading metadata, settings, tags, collections, review history, saved presets and exam attempts.
4. Finish richer table/graph and structured-content authoring where the original blueprint requires it; verify offline rendering on-device.
5. Audit review-recovery controls and any remaining custom learning-session variants against the original blueprint.
6. Run full Gradle/Compose/KSP/JUnit, GitHub Actions, signed APK certificate-continuity checks, and install/update/offline acceptance on the Android phone.

Avoid scope creep: keep dynamic numerical templates for Version 3, AI/API workflows for Version 4, and cloud/multi-user expansion for Version 5 unless the user explicitly changes the roadmap.

## Technical baseline from current source

- Kotlin + Jetpack Compose.
- Room / SQLite local database.
- App ID: `com.studyforge.app`.
- Minimum SDK 26; compile SDK 36; target SDK 35.
- Java 17 target.
- Android Gradle Plugin 8.13.2; Gradle 8.13 in GitHub Actions.
- Current Room database schema version 17; additive migrations `1 -> 2` through `16 -> 17` are registered in `StudyDatabase.kt`.
- Backup JSON schema version 15; import accepts schema versions 1 through 15.
- Current scheduler code `ReviewScheduler.kt` matches the pinned py-fsrs v6.0.0 21-parameter vector and passes the pinned `test_memo_state` fixture in a standalone Kotlin harness. Full upstream-suite parity and Android Gradle/JUnit/device verification remain outstanding.
- GitHub Actions workflow: `.github/workflows/android-apk.yml`.

These values must be checked against the source before changing them. Database and backup schema changes require deliberate migration/backward-compatibility work.

## Data safety and release process

For each release:

1. Read the current source, HANDOFF, PROJECT_PLAN, ROADMAP, IMPLEMENTATION_STATUS, BUILD_STATUS, and DEVELOPMENT_LOG. Consult the consolidated historical archive only when an older detail is needed; do not expect raw generated log files to be present.
2. Keep the source tree intact; make only the required code/config changes.
3. Review database migrations and import/export compatibility before changing models.
4. Add tests for new logic and regression cases.
5. Update `versionName`, `versionCode`, and workflow artifact naming consistently.
6. Update the canonical project records: `ROADMAP.md`, `DEVELOPMENT_LOG.md`, `BUILD_STATUS.md`, and `IMPLEMENTATION_STATUS.md`; update `CHANGELOG.md` for release-level changes.
7. Keep historical substance by appending to the canonical records or the consolidated archive; do not create a separate top-level Markdown report for every batch.
8. Build/test using GitHub Actions. Do not claim CI passed without the actual successful run result.
9. Provide a complete GitHub-ready ZIP containing source, workflow, project docs, and handoff prompt.
10. Give Android/Termux-friendly update instructions. Recommend a backup before installing an update and never advise uninstalling the old app as a routine update step.

## Source of truth

- `StudyForge_Plan.txt` is the original detailed product blueprint supplied by the user. Preserve it as a historical source document.
- `PROJECT_PLAN.md` is the current release-level plan and sequencing guide.
- `IMPLEMENTATION_STATUS.md` describes what the included source actually implements versus what remains planned.
- `CHANGELOG.md` is the immutable release history (append new entries; do not rewrite historical releases).
- `ROADMAP.md` is the live status and next-work list.
- `DEVELOPMENT_LOG.md` records dated technical progress and decisions.
- `BUILD_STATUS.md` records actual build/test evidence and known failures.
- `HANDOFF_FOR_NEW_CHAT.md` contains the current prompt to continue in a fresh chat.
- `README.md` is the entry point and documentation map.
- `TESTING_STRATEGY.md` and `TOOLING.md` define the planned verification cadence and build environment.
- `docs/archive/LEGACY_BATCH_RECORDS.md` preserves the content of retired per-batch notes, verification reports, and previous handoff directives in one searchable file.
- `docs/reference/` holds supporting acceptance checklists and technical audits.

Documentation hygiene: keep active documents at the root; consolidate historical batch notes rather than creating one file per batch. Do not commit routine raw `.log` output. Keep the project history, but keep the source ZIP navigable.


## 2.1.1 patch scope

The 2.1.1 patch hardens the release-signing workflow: the non-secret alias is fixed to `studyforge-release` and checked with `keytool` before Gradle packages the APK. The original five-major-version product requirements are unchanged.


## 2.1.3 feature scope

Version 2.1.3 advances unfinished Version 1 and Version 2 features. The exact source-level scope and its limitations are recorded in `IMPLEMENTATION_STATUS.md`. This release does not remove any original requirement, and it does not move Version 3/4/5 features into the current milestone.


## 2.1.3 release addition

- Added question editorial difficulty and exam/syllabus fields.
- Added editor formatting shortcut toolbars for prompt, answer, and explanation fields.
- Added library difficulty, exam, and performance filters.
- Added timed-exam question jump navigation and difficulty-based result summaries.
- Room migration 3→4 adds the new question metadata fields; JSON schema 4 exports them while remaining backward compatible with schemas 1–3.
- This release does not change or reduce the approved five-major-version scope.


## 2.1.4 feature scope

Version 2.1.4 advances the Version 2 learning engine. The scheduler now processes ordered comma-separated Learning/Relearning delays, persists the current step, and exposes step progress in the study UI. The exact grade transitions, migration and backup behavior, tests, and verification boundary are recorded in `IMPLEMENTATION_STATUS.md`, `ROADMAP.md`, `CHANGELOG.md`, and `BUILD_STATUS.md`. This is a source-progress release, not a claim that Version 2 is complete or that an APK has been verified.


## 2.1.5 saved filter preset feature

Version 2.1.5 adds reusable named library-filter presets without changing the original five-major-version scope. The preset record stores each filter field explicitly, including an optional collection reference. Room migration 5→6 creates the preset table and index; deleting a referenced collection sets the preset collection filter to `null` rather than deleting the preset. JSON schema 6 exports presets and imports them by stable ID. Older schema imports leave existing device presets untouched. The feature remains source-implemented until Android JUnit, Room runtime, GitHub Actions, and physical-device checks pass.


## 2.1.6 tag manager feature

Version 2.1.6 adds a dedicated Library tag manager to create, rename and delete tags and show usage counts. The existing question `tagsCsv` field remains for compatibility; a normalized `tags` catalogue is added with Room migration 6→7. Rename/delete operations update exact matching tag names in question records transactionally. JSON backup schema 7 includes the catalogue and accepts older schemas 1–6. This is source implementation only until Android JUnit, Room runtime migration, backup round-trip, CI, signed APK and device checks pass.


## 2.1.7 structured-data foundation

The 2.1.7 source adds ordered `question_content_blocks`, `question_parts`, and `study_session_presets` Room tables via migration 7→8. JSON backup schema 8 exports/imports these records and retains import support for schemas 1–7. These tables are not yet connected to complete Compose editor, multipart grading, or custom-session UI workflows. They are foundations only; those accepted product requirements remain open until usable UI and end-to-end tests are delivered.


## 2.1.8 release progress

- Connected existing schema-8 content block records to the editor and study card for text, headings, lists and LaTeX. Blocks can be created, edited, reordered and deleted.
- Added multipart question-part authoring for prompt, answer, explanation and positive point values. Partial-credit exam grading is not implemented yet.
- Added saved study-session preset management: save current mode/topic/question limit, apply a saved preset, and delete a preset.
- Added pure validation and filtering helpers with test source.
- No database/backup schema bump was needed. Full Android build, JUnit, Room runtime, backup round-trip, CI, signing and device checks remain pending.


## 2.1.9 release progress

- Image/media picker and offline rendering are implemented in source using existing schema-8 Base64 media fields, MIME type and alt text.
- TABLE blocks support pipe-delimited cells and newline-separated rows; GRAPH blocks support numeric x,y point series and a simple offline plot.
- No Room or backup schema change was required. Five parser JUnit test cases were added but not executed.
- Full Android build, CI, signed APK, backup round-trip and physical-device checks remain pending.

## 2.1.10 delivery update

Multipart questions now participate in timed exams. The exam captures a response for each saved part and calculates a weighted score from the part point values. Current text grading is normalized exact-match and each part is all-or-nothing. Advanced within-part partial credit, numeric tolerances, accepted-answer alternatives, manual marking, full custom-session criteria editing and structured derivations remain outstanding. This delivery does not change the approved original five-version scope.


## 2.1.10 release progress

Multipart question parts now participate in timed exams. Each part accepts an option selection or short-text answer and earns its configured points on a normalized exact match. The results screen shows per-part feedback and total weighted percentage. No database or backup schema change was needed. Advanced within-part partial credit, numeric tolerance, accepted-answer aliases, manual marking, full custom-session criteria editing and structured derivations remain outstanding. Android Gradle/JUnit, CI, signing, backup round-trip and device acceptance are still pending.


Current source development is V3.2 Batch 42.84

## Batch 42.83 — V3.9 instrumentation report storage (2026-12-29)
- Store Android Room benchmark JSON in the instrumentation APK's private files directory, not the target app's sandbox after connected-test cleanup.
- Explicitly configure test application ID `com.studyforge.app.test`; collect through `run-as` for that package and print installed-package diagnostics on failure.
- Preserve strict Android Room 10k/50k and exact-once export validation. Acceptance remains pending fresh exact-source CI evidence.

### Batch 43.01 — Numerical interchange safety (2026-12-30)

- CSV preview rejects Numerical rows because flat CSV/Anki interchange cannot serialize the required `numerical_template` content block.
- CSV and Anki TSV exports omit Numerical questions to prevent silent template loss.
- Added regression tests and `testdata/V3_10_All_Question_Formats_5_Numerical.sfq.json` (14 questions: five Numerical plus one of each other Question Pack v1 format).
- Kotlin/JVM/Android execution is pending exact-ZIP CI; no runtime pass is claimed.

### Batch 43.03 — optional-content retry test determinism (2026-12-30)

- Latest CI run `52779969655`: lint and JVM tests passed; 116/117 Android connected tests passed.
- Sole failure was a 10-second Compose timeout in the optional-content retry test. The test now coordinates its first loader failure with `CompletableDeferred`.
- Room benchmark collector validated 10,000- and 50,000-row datasets.
- Batch 43.03 requires an exact-ZIP CI rerun. No Android runtime pass is claimed yet.
