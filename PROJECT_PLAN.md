# StudyForge — Master Project Plan

**Current source version:** 2.1.24  
**Android versionCode:** 28  

**Current source development is V3.2 Batch 42.74.** Batch 42.73 CI completed source gates, Kotlin/test compilation, lint, JVM tests and debug APK assembly, then ran 116 Android 15 connected tests (115 passed, 1 failed). The failure moved past Study Options and occurred after the Image Occlusion answer fields were populated: `performClick()` on Check labels did not produce the checked/feedback state. Batch 42.74 scrolls the submit Button into view and dispatches a real pointer tap while retaining strict per-region grading assertions. The uploaded report ZIP is stale relative to the workflow log and is not used as Batch 42.73 evidence. This is a test-harness correction; production grading behavior and protected invariants are unchanged. Fresh exact-source CI must confirm the failing test passes.
**Latest implementation baseline: V3.2 Batch 42.74 (2026-12-29). Batch 42.58 Android 15 evidence is 113/114 connected tests, with the only failure at the disabled `Study mode` popup-heading wait. Batch 42.59 replaces that presentation-only checkpoint with the actionable tagged Practice menu item and expands timeout diagnostics to every Compose semantics root. This batch has source-level verification only; exact Batch 42.59 Android build and emulator acceptance remain pending.** Batch 42.20 fixes a brittle unread-filter static verifier that rejected the existing valid scroll-then-click Compose interaction; its focused guard passes 9/9 and handoff consistency passes 111/111; no runtime assertion or production behavior changed. Batch 42.19 separates static migration, backup/restore, Study Log and general source guards from executable Android/JVM/Room/Compose tests; fixes a brittle Study Log search verifier that rejected a valid scroll-then-click Compose chain; and documents failure triage. This process-only batch does not alter production, migration, backup or scheduling behavior.  Batch 42.18 follows the latest 100-test/29-failure emulator report: corrects the Room fixture expectation while preserving unread state, scrolls legacy Study Log and Exam-history test targets into view, and renders saved Matching/Ordering responses without optional choices arrays. Local source verifiers pass, but fresh connected Android runtime evidence remains pending. Batch 42.17 established the transactional bulk-update execution path, reconciled the documented queue-order expectation, retained the production database-paged screen, and made the legacy compatibility screen scrollable.  Batch 42.13 corrects a stale CI rollback verifier to compare the exact inserted collection entity after Room reopen; no production or test behavior changed. Batch 42.12 corrects a stale V3.5 preflight verifier assertion to match the Batch 42.11 ASCII-whitespace-normalized Numerical template SQL; no production behavior changed. The next GitHub run must confirm each newly separated static stage, JVM tests, and connected tests independently. Batch 42.11 fixes a Numerical catalogue ASCII-whitespace SQL defect, Forgotten recovery recent-lapse priority, and three stale Room connected-test expectations. The paginated Study Log UI timeout and 28 UI/history rendering failures remain open; no connected-test pass is claimed. Batch 42.09 repairs the other Android instrumentation-test source compilation issues after CI passed 378 JVM unit tests and Android lint.  Batch 42.08 fixes numerical placeholder rendering to respect per-variable decimal precision after the next CI run reduced the Batch 42.07 failures to two related prompt assertions. Batch 42.07 resolves four reported unit-test regressions: preserves immutable question-version identity while testing occupied-slot remapping, distinguishes answered-but-invalid Image Occlusion submissions from incomplete responses, and aligns numerical display precision and tolerance-aware MCQ tests. Focused source checks and a Numerical Kotlin/JVM smoke passed; full JUnit/Android CI rerun is pending. Study Log production UI now uses bounded database pages, global aggregates, independent incident history, scoped bulk actions and complete transactional exports; Batch 41.97C records host 10k/50k benchmark evidence and closes the pagination documentation; Android Room/emulator gates remain pending at V3.5/V3.9. Batch 42.00 makes the root Markdown inventory guard exact and diagnostic. Batch 42.03 repairs the reported Kotlin compile diagnostics and adds a 7/7 CI source guard. Batch 42.18 follows up the latest 100-test/29-failure emulator report: corrects the fixture count while preserving unread state, scrolls legacy Study Log test targets and Exam-history details into view, and renders saved Matching/Ordering responses without optional choices arrays. Static checks pass; connected runtime remains pending.
**Plan status:** Living plan; original blueprint preserved in `StudyForge_Plan.txt`  
**Platform:** Android (Kotlin + Jetpack Compose)  
**Working style:** Develop in staged releases, with each ZIP containing the source and updated project records.

> **Current source status:** StudyForge 2.1.24 / versionCode 28, Room schema 17, JSON backup schema 15. Current source development is V3.2 Batch 42.74; Batch 42.73 passed source gates, Kotlin/test compilation, lint, JVM tests and APK assembly, then Android 15 connected tests were 115/116; the current log's failure occurred after field entry when semantics `performClick()` did not submit Image Occlusion labels; Batch 42.74 scrolls the submit Button into view and uses a real pointer tap while preserving strict feedback assertions; the uploaded connected-test report ZIP was stale relative to the workflow log; exact Batch 42.74 runtime acceptance is pending; the supplied Batch 42.58 connected-test report is 113/114, with the sole timeout at a disabled popup-heading selector; Batch 42.59 waits for the actionable Practice menu item and captures every Compose semantics root; Android runtime acceptance for Batch 42.59 is pending; Batch 42.56 adds test synchronization/diagnostics for the Practice menu and optional-content retry; Android runtime acceptance for this exact batch is pending; Batch 42.53 corrects the Image Occlusion Practice fixture and tagged submit interaction; Batch 42.53 repairs the Image Occlusion Practice-mode test fixture and targets the tagged submit Button after the 42.52 CI run exposed a remaining test interaction failure; Android rerun pending; Batch 42.34 adds production backup-file round-trip instrumentation source coverage (execution pending V3.5); Batch 42.33 adds backup export/import field-parity static guards; Batch 42.32 adds editor update/version/Exam-history Room close-reopen instrumentation source coverage; Batch 42.31 adds advanced-format Room close/reopen payload and version-snapshot coverage; Batch 41.97A added the Study Log SQL/query foundation and Batch 41.97B migrated the production screen off the unbounded observer while preserving global insight, incident, bulk-action and full-export behavior; Batch 41.97C records the 10k/50k Study Log host benchmark and reconciles release documentation; Batch 41.98 repairs eleven stale CI source-guard assumptions and adds a 9/9 alignment guard; Batch 41.99 adds Numerical Practice chapter/regeneration Compose acceptance source with a 10/10 CI guard and raises the CI inventory to 198 commands; Batch 42.03 adds a compile-regression verifier for 199 commands; Android integration remains pending until this ZIP is pushed and CI runs; Android Room/emulator measurements remain pending at V3.5/V3.9; Batch 41.96 resolves review-history references independently of collection membership with atomic restore validation; Batch 41.95 preserves Study Log unread state when retrying a deleted or unavailable source question, retaining the original prompt snapshot and exact retry identity; its CI source verifier passed 8/8 while Compose/Android execution remains pending. Batch 41.94 aligns reopened/legacy Exam history status with the live evaluator completeness contract for incomplete Image Occlusion and malformed advanced responses, with focused source checks passing and Android/JUnit execution pending. Batch 41.93 hardens Exam history backup semantics against JSON type coercion, invalid status values and impossible Multipart awards while preserving legacy rows; its CI-wired source verifier passed 15/15, with Android/JUnit execution pending. Batch 41.92 tightens self-contained Numerical snapshot validation and adds Multi-select/Matching/Ordering Compose history coverage, Study Log retry-context coverage, and an advanced Exam-history Room round-trip fixture, with focused source verification passing 33/33 while Android/JUnit/Room execution remains pending. Batch 41.91 made generated Numerical Exam history self-contained and improved Image Occlusion/Multipart response history; its CI-wired source verifier passed 19/19. Batch 41.90 centralizes timed Exam response completeness, earned/possible points and persisted answer status through a shared evaluator, retaining generated Numerical grading and Multipart manual partial credit; its CI verifier passed 19/19 while Android/JUnit execution remains pending. Batch 41.89 added a shared final authoring gate before editor persistence, applying the same complete payload rules used by Question Pack, backup restore and saved-version recovery across MCQ/True-False, Multi-select, Matching/Ordering, Cloze, Numerical, Derivation, Multipart and Image Occlusion; its CI verifier passed 18/18 while Android/JUnit execution remains pending. Batch 41.87 extended complete semantic validation to saved question-version recovery, building on Batch 41.86 backup and Question Pack validation across MCQ, True/False, Cloze, Numerical, Derivation, Multipart and Image Occlusion; Android/JUnit/Room execution remains pending. Batch 41.86 backup/Question Pack semantic verifier passed 17/17. Batch 41.85 unified trim/case-insensitive numerical-template block identity across codec, authoring, repository, editor, Question Pack and Room hydration. Batch 41.84 extended canonical question-type handling across Room Library filters, Study queue queries, editor loading, CSV/Anki import/export and table import while preserving stored type spellings; its source verifier passed 30/30, registry JVM smoke passed 5/5, and CI inventory passed 4/4 with 183 commands, while Android/JUnit/Room execution remains pending. Batch 41.83 closed a remaining cross-layer routing gap by applying canonical registered question types to Study rendering/grading, required-payload loading, Study Log retry and timed Exam selection without rewriting stored type strings; its verifier passed 9/9 and format-rendering checks passed 37/37, while Android/JUnit execution remains pending.  Mega Batch 2 is closed after hardening scalability through bounded database reads/writes, scoped observers, projections, keyset batching, and CI regression guardrails. Batch 41.70 source checks passed (closure 42/42, remaining full-scan budget 24/24, backup snapshot 13/13, Study Log/full-table 23/23, bounded ID queries 15/15, tag maintenance 13/13, backup restore batching 15/15); Batch 41.71 verifier path integrity passed 6/6, Batch 5 readiness 10/10 and final acceptance preparation 11/11. Batch 41.72 optional Study-content retry checks passed 9/9, Study loading 29/29, and format rendering 33/33; the Compose regression source was added but Android execution remains pending. Batch 41.73 corrected the stale master-plan marker and added a 12/12 CI-wired handoff-consistency guard. Batch 41.74 recovered the genuine chronological development log after discovering it had been overwritten by a duplicate build-status document, and strengthened the handoff-consistency guard to 16 checks; the broad all-verifier sweep exceeded the local command time limit and is not claimed as passed. Batch 41.75 added a CI-wired V3.5 checkpoint readiness verifier (15/15); the 10k/50k host SQLite benchmark passed 9/9 at each size, without claiming Android performance or Android build verification. Batch 41.76 repaired the Library bulk-collection handler by replacing an out-of-scope ID reference with bounded referenced-collection lookups and deterministic dangling-link filtering; added two JUnit regression cases; aligned CI static verifiers with the current bounded backup/preset/bulk contracts. Focused source checks passed (cross-record 15/15, optional recovery 66/66, preset reconciliation 13/13, handoff 18/18, V2 integrity/schema-12/bulk checks); Kotlin helper compile and JVM smoke 3/3 passed. A broad CI static sweep timed out at 300 seconds; Android build/runtime gates remain unrun. Batch 41.77 added conservative index-ordered fast paths for unfiltered Due/DueNew/DueReview and All Study snapshots; Batch 41.78 audited all 178 CI Python verifier commands, repaired two stale saved-session backup assertions to match bounded stable-ID reconciliation, added a 4/4 CI inventory guard (178 commands now wired), and passed all 178 commands across bounded groups after correction; Python compileall passed. Android build/runtime/CI/device gates remain unrun; the 11/11 CI source verifier and 17/17 host SQLite checks at both 10k and 50k passed. Room runtime regression source covers stable tie order and whitespace-filter fallback, but Android execution remains pending. Batch 41.81 unified canonical advanced-format dispatch and backup/import validation for Multi-select, Matching, Ordering and Image Occlusion; focused regression source checks passed 180/180 and CI inventory is 180 unique verifier commands. Batch 41.82 hardened derivation source validation so malformed nonblank lines cannot be silently dropped from mixed-validity payloads, and made literal pipe/broken-bar characters round-trip through the legacy-compatible editor format; its CI verifier passed 10/10 and direct Kotlin/JVM smoke passed 4/4. JUnit/Android execution remains pending. Batch 41.80 fixed the numerical MCQ distractor collapse for small answers by varying deterministic distractor magnitudes outside the grading tolerance; expanded dimension-aware Physics unit conversion for derived SI units, common prefixes, aliases and superscript notation while preserving SI symbol case (mJ/MJ, mW/MW); Kelvin remains the only supported temperature unit because affine offsets are not implemented. Added regression source including a 1,000-seed generated MCQ sweep. Direct Kotlin/JVM smoke passed 18/18 unit conversions and 1,000/1,000 generation/MCQ cases; focused numerical source verifiers passed (engine 17/17, MCQ 11/11, integration 10/10, practice 15/15, persistence 9/9, expression 9/9, scientific notation 11/11), Python compileall passed. JUnit and Android build/runtime gates were not run. Study Log database pagination remains explicitly deferred until complete-history consumers have database-backed parity. V3 remains incomplete and unreleased; strategic Android test checkpoints are V3.5/V3.9 and consolidated phone acceptance is V3.10. V4 remains planning-only. The original `StudyForge_Plan.txt` remains authoritative and unchanged.

## Product vision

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
