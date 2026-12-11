## V3.2 Batch 42.10 — Compose semantics collection API correction (2026-12-12)

- Inspected the newly uploaded GitHub Actions archive. Migration/backup checks, Android lint and all **378 JVM unit tests** passed; the Android emulator booted. Connected tests still did not execute because `:app:compileDebugAndroidTestKotlin` failed at `StudyQuestionFormatRenderingTest.kt:927` with `Unresolved reference 'onFirst'`.
- Batch 42.09's replacement used `.onFirst()`, which is not part of the Compose `SemanticsNodeInteractionCollection` API available to this project. Replaced the invalid call with indexed collection access: `composeRule.onAllNodesWithText("Show details")[0].performClick()`. This selects the first matching semantics node using the supported collection indexing API and leaves production code unchanged.
- Updated the handoff-consistency verifier to require the supported `onAllNodesWithText(...)[0]` form and reject the unsupported `.onFirst()` call. This is a targeted test-source and verifier correction only.
- CI evidence: `:app:testDebugUnitTest` **BUILD SUCCESSFUL** (378 tests); `:app:lintDebug` **passed**; emulator boot **successful**; connected test compilation **failed before execution**. This environment did not run Gradle/Android SDK or the emulator; GitHub Actions must confirm the correction and run the connected Room/Compose tests.
- Protected app identity/version, Room schema, backup schema, FSRS/scheduling, signing, offline-first behavior and original `StudyForge_Plan.txt` remain unchanged. App 2.1.24/code 28, Room schema 17 and backup schema 15 are preserved. No phone testing before V3.10.

## V3.2 Batch 42.09 — Android instrumentation-test compilation repairs (2026-12-12)

- Inspected the supplied complete GitHub Actions log archive. The migration/backup regression step passed, Android lint passed, and `:app:testDebugUnitTest` passed with **378 tests and 0 failures**. The emulator booted, but connected tests did not start because `:app:compileDebugAndroidTestKotlin` failed.
- Repaired four Android-test source compilation errors without changing production behavior: removed obsolete explicit imports for Compose test APIs that are available as interaction members; replaced a nonexistent bulk DAO insert call with the existing suspend `insertStudyFailureLog` in a deterministic loop; and replaced unsupported `.first()` on a Compose interaction collection with `.onFirst()`.
- Added/updated handoff consistency checks for the instrumentation test source. The new Android-test compilation must be confirmed by GitHub Actions; this environment did not run Gradle/Android SDK or the emulator.
- CI evidence from the supplied run: `:app:lintDebug` **BUILD SUCCESSFUL**; `:app:testDebugUnitTest` **BUILD SUCCESSFUL** (378 tests); emulator boot **successful**; connected test compile **failed before runtime tests**. No Room connected-test pass is claimed.
- Protected app identity/version, Room schema, backup schema, FSRS/scheduling, signing, offline-first behavior and original `StudyForge_Plan.txt` remain unchanged. No phone testing before V3.10.

## V3.2 Batch 42.08 — Numerical placeholder precision and deterministic generation regression (2026-12-12)

- Investigated the two remaining GitHub Actions failures in `NumericalTemplateEngineTest`: the exact same-seed test failed on its rendered-prompt assertion, and the placeholder test failed on its expected prompt text. Both failures shared one root cause: generated variable placeholders were formatted with a hard-coded ten decimal places, yielding values such as `100.0000000000 km` instead of the variable's configured display precision.
- Changed placeholder rendering to call the existing formatter with each variable's own `decimals` setting. Seeded value generation, expression evaluation, stored numeric values, answer grading, and MCQ generation are unchanged. Added regression coverage proving mixed variable precisions render independently (for example, `12.00 km` and `3.0 h`).
- The reported GitHub run compiled unit-test Kotlin and executed 378 tests with two failures. This patch addresses the common source-level cause of both failures; Local verification: Numerical engine source checks **17/17**; Numerical MCQ **11/11**; Numerical integration **10/10**; Numerical Practice **15/15**; template block identity **11/11**; template lifecycle **15/15**; handoff consistency **82/82**; CI inventory **4/4 (199 commands)**; Python `compileall` passed. Direct Kotlin/JVM compilation and smoke passed **5/5 assertions** (same-seed repeatability, exact prompt, exact explanation, answer value and mixed variable precision). The full Android JUnit task must still be rerun in GitHub Actions; no post-fix JUnit pass is claimed. Kotlin nullable-receiver diagnostics in `QuestionVersionRulesTest` are warnings, not the cause of this test-task failure.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original `StudyForge_Plan.txt` change. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15. No phone testing before V3.10.

## V3.2 Batch 42.07 — Unit-test regressions: version restore, exam grading and numerical display (2026-12-12)

- Investigated the four failures reported by GitHub Actions in `:app:testDebugUnitTest` (376 tests, 4 failures). Corrected the backup-history regression fixture so a same-slot/different-snapshot import uses a distinct backup ID; stable-ID reassignment and same-ID historical mutation rejection remain intact, while the existing restore code remaps occupied slots to a new append-only version.
- Fixed Image Occlusion attempt classification: every authored region must have a nonblank response to count as attempted; an extra/unknown region ID now remains an answered-but-incorrect response. Kept strict `hasCompleteResponse` payload validation and exact-key correctness unchanged.
- Updated numerical formatting to retain configured decimal places (`12.00` rather than `12`) so live practice and saved Exam history preserve the same displayed precision. Replaced the stale MCQ failure test (which contradicted the tolerance-aware distractor algorithm) with coverage that large finite tolerance bands succeed and an effectively unrepresentable `Double.MAX_VALUE` tolerance fails safely.
- Focused source verifiers: backup question-version integrity **26/26**; backup question-version identity **22/22**; response-grading parity **19/19**; Numerical MCQ **11/11**; Exam-history parity **33/33**. Direct Kotlin/JVM Numerical smoke: **7 assertions passed**. Android/JUnit task itself is not available in this container and must be rerun in GitHub Actions.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original `StudyForge_Plan.txt` change. Protected values remain App 2.1.24/code 28, Room schema 17, backup schema 15. No phone testing before V3.10.

## V3.2 Batch 42.06 — Image Occlusion Exam-history label verifier alignment (2026-12-12)

- Investigated the reported `verify_v32_exam_attempt_history_parity.py` failure (32/33). The production Image Occlusion history row already renders the saved human-readable label with `region.optString("label")` and the stable region ID; the verifier still searched for the obsolete `${region.label}` Kotlin interpolation.
- Updated the verifier assertion to match the actual safe `JSONObject.optString("label")` access while retaining the label-plus-ID requirement. No production Kotlin or persisted history format changes.
- Focused reruns: Exam-attempt history parity 33/33; Image Occlusion source checks 31/31; Image Occlusion feedback 10/10; Image Occlusion geometry 11/11; current handoff consistency 75/75 before batch metadata rollover.
- This is a source-verifier alignment change only. Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions and device acceptance remain unverified; the complete workflow must be rerun. No phone testing before V3.10.
- Protected values unchanged: App 2.1.24/code 28, Room schema 17, backup schema 15; FSRS/scheduling, package/signing identity, offline-first behavior and original project plan preserved.

# StudyForge — current continuation handoff

## V3.2 Batch 42.05 — backup restore batching verifier alignment (2026-12-12)

- Investigated the new CI failures in `verify_v32_backup_restore_batching.py` (two failures: content-block and question-part bulk-delete checks). Production restore already uses bounded 900-ID `for` loops invoking the bulk DAO methods; the verifier still required the previous `forEach(dao::delete...)` spelling.
- Updated both assertions to require the actual bounded loop and matching suspend DAO declarations. No production Kotlin changes.
- Focused checks: restore batching 15/15; optional-row recovery 66/66; required-payload safety 16/16; handoff consistency 75/75; CI Python inventory 4/4 (199 commands).
- The supplied CI excerpt shows these two checks as the only failures in that section; the corrected verifier now passes locally. Full workflow rerun remains necessary.
- Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly and device acceptance are not established by these source checks. No phone testing before V3.10.
- Protected values unchanged: App 2.1.24/code 28, Room schema 17, backup schema 15; FSRS/scheduling and package/signing identity preserved.

## V3.2 Batch 42.04 — backup optional-row verifier alignment (2026-12-12)

- Repaired `tools/verify_backup_optional_row_recovery.py` after the reported 60/66 CI failure. The production restore code uses bounded `for` loops over question-ID chunks of 900; the verifier had stale exact-string assertions requiring the earlier `forEach(dao::delete...)` spelling.
- Updated the verifier to recognize the actual guarded bounded-loop implementation for content-block and question-part deletion. It continues to require the corresponding completeness guards, guarded upserts, preservation of existing rows for incomplete payloads, intentional clearing for valid empty arrays, and transaction/schema protections.
- Focused reruns: optional-row recovery verifier 66/66; required-payload safety verifier 16/16; Kotlin compile regression verifier 7/7; handoff consistency 75/75; CI inventory 4/4 (199 commands); Python compileall passed.
- This is a verifier alignment change only. No production Kotlin behavior, backup format/schema, Room schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original plan changed.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. A new GitHub Actions run is required to confirm the full pipeline. No phone testing before V3.10.
- Protected values remain App 2.1.24/code 28, Room schema 17 and backup schema 15.

## V3.2 Batch 42.03 — Kotlin compile regression repairs (2026-12-12)

- Fixed the missing `QuestionFormatRegistry` and `BackupQuestionIdentityRules` imports in `StudyForgeApp.kt`, resolving the reported unresolved references and the dependent type-inference diagnostic.
- Replaced suspend DAO member references passed to ordinary `forEach` with direct suspend calls inside the existing `importBackup` suspend function, for content-block and question-part cleanup.
- Supplied the required `read = true` argument to the Study Log matching-read repository call.
- Replaced invalid `JSONObject` property access (`region.label`) with `region.optString("label")` in saved Image Occlusion history rendering.
- Added CI-wired `verify_v32_kotlin_compile_regressions.py` (7/7). Focused existing checks passed: backup question identity 8/8, Study Log paged UI 23/23, Image Occlusion 31/31, Image Occlusion feedback 10/10, Image Occlusion geometry 11/11, handoff consistency 73/73, CI inventory 4/4 (199 commands), and Python `compileall`.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This container has no Gradle executable or checked-in wrapper, Android SDK or ADB. The supplied GitHub failure is the reported pre-fix compile evidence; the repairs are not yet certified by a new Android build.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` change. App 2.1.24/code 28, Room schema 17 and backup schema 15 remain protected. Continue V3.5/V3.9/V3.10 checkpoints; no phone testing before V3.10.

## V3.2 Batch 42.03 — Kotlin compile regression repairs (2026-12-12)

- Fixed the missing `QuestionFormatRegistry` and `BackupQuestionIdentityRules` imports in `StudyForgeApp.kt`, resolving the reported unresolved references and the dependent type-inference diagnostic.
- Replaced suspend DAO member references passed to ordinary `forEach` with direct suspend calls inside the existing `importBackup` suspend function, for content-block and question-part cleanup.
- Supplied the required `read = true` argument to the Study Log matching-read repository call.
- Replaced invalid `JSONObject` property access (`region.label`) with `region.optString("label")` in saved Image Occlusion history rendering.
- Added CI-wired `verify_v32_kotlin_compile_regressions.py` (7/7). Focused existing checks passed: backup question identity 8/8, Study Log paged UI 23/23, Image Occlusion 31/31, Image Occlusion feedback 10/10, Image Occlusion geometry 11/11, handoff consistency 73/73, CI inventory 4/4 (199 commands), and Python `compileall`.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This container has no Gradle executable or checked-in wrapper, Android SDK or ADB. The supplied GitHub failure is the reported pre-fix compile evidence; the repairs are not yet certified by a new Android build.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` change. App 2.1.24/code 28, Room schema 17 and backup schema 15 remain protected. Continue V3.5/V3.9/V3.10 checkpoints; no phone testing before V3.10.

**Current source ZIP:** V3.2 Batch 42.10 (2026-12-12) — `StudyForge-V3.2-Batch-42.10-Compose-Collection-API-Fix.zip`.
**Project folder:** `StudyForge/`.
**Current workstream:** Mega Batch 2 is closed at Batch 41.70. Batch 41.74 restored the chronological development log; Batch 41.75 added V3.5 checkpoint readiness guardrails; Batch 41.76 repaired a Library bulk-collection source defect and aligned CI verifiers with the bounded database implementation. Batch 41.77 added conservative index-ordered fast paths for unfiltered Study queues; Batch 41.78 audited the CI verifier inventory and repaired two stale saved-session backup checks; Batch 41.79 hardened saved Study queue restoration for valid empty snapshots and corrected the stale V3.0 Study migration status. Batch 41.80 fixed low-answer numerical MCQ distractor collapse and expanded dimension-safe Physics unit conversions. Batch 41.81 unified canonical type dispatch for advanced grading and import validation across Multi-select, Matching, Ordering and Image Occlusion, with a 9/9 CI-wired source verifier. Batch 41.82 hardened derivation payload validation against silently dropped malformed lines and made pipe/broken-bar serialization lossless, with a 10/10 CI verifier and 4/4 direct Kotlin/JVM smoke. Batch 41.83 closed a remaining runtime-routing gap for legacy type casing/whitespace across Study, Study Log retry and Exam; its CI verifier passed 9/9 and the expanded format-rendering verifier passed 37/37. Batch 41.84 extended canonical question-format handling through Room filters/queues, editor loading, CSV/Anki interchange and table import while preserving stored type spellings. Batch 41.85 unified trim/case-insensitive numerical-template content-block identity across codec, authoring, repository, editor, Question Pack and Room catalogue/hydration; its CI verifier passed 11/11 and refreshed Numerical/Derivation/format checks passed. Batch 41.86 added cross-format backup/Question Pack semantic validation for MCQ, True/False, Cloze, Numerical, Derivation, Multipart and Image Occlusion payloads, with complete-snapshot safeguards and strict multipart numeric validation; its new CI verifier passed 17/17 and focused backup/Derivation/Numerical/Question Pack checks passed, with 185 unique CI Python commands. Batch 41.87 extended complete semantic validation to saved question-version restore and version-backup preflight, including single-choice, Cloze, Numerical, Derivation, Multipart and Image Occlusion relationships; malformed present Multipart grading values are no longer defaulted; editor collection state now matches committed valid links. New CI verifier passed 15/15; focused version/backup checks passed and CI inventory is 186 unique commands. Continue remaining V3 end-to-end format acceptance and prepare the V3.5 Android integration checkpoint without requesting phone testing before V3.10. Batch 41.87 closes the saved-version recovery semantic gap; Batch 41.88 hardens snapshot envelope completeness and stable child/collection identity before restore. Batch 41.89 adds the shared editor save-time semantic gate across all registered advanced formats. Batch 41.90 consolidates timed Exam completeness, grading, weighted points and saved response status into one evaluator, retaining Numerical attempt grading and Multipart partial credit. Batch 41.91 made Numerical Exam history self-contained and improved Image Occlusion/Multipart history detail. Batch 41.92 tightened Numerical snapshot validation and added Multi-select/Matching/Ordering history, Study Log retry-context, and Room history round-trip regression fixtures. Batch 41.93 hardened Exam history backup semantics against JSON type coercion, invalid status values and impossible Multipart awards while preserving legacy rows. Batch 41.94 aligned reopened/legacy Exam history status with the live evaluator completeness contract, including incomplete Image Occlusion and malformed advanced responses. Batch 41.95 fixed Study Log retry read-state mutation so failed/deleted-source retries do not silently mark unresolved failures read. Batch 41.96 fixed the review-history reference projection bug; Batch 41.97A added database query/repository primitives for Study Log keyset paging; Batch 41.97B migrated production UI consumers to bounded SQL pages, global Room insights, independent incident lookup, correctly scoped bulk actions and transactional full exports. Batch 41.97C recorded host 10k/50k Study Log benchmark evidence and closed the pagination design/release-documentation updates. V3.5 Android integration evidence is now the next checkpoint. Batch 41.98 repaired eleven stale CI source-guard assumptions exposed by the V3.5 preflight, added a CI-wired 9/9 alignment verifier, and completed the full 197-command Python preflight after correction. Batch 41.99 added production Compose acceptance coverage for Numerical Practice chapter filtering and changed-value regeneration after answer submission; its CI source verifier passed 10/10 and the inventory contains 198 unique commands. Batch 42.00 strengthens the root-document guard from a count-only check to an exact 13-file maintained Markdown inventory and prints the precise unexpected/missing filenames when the repository drifts. Batch 42.03 repairs the reported Kotlin compile failures: missing question-format/backup-identity imports, suspend DAO invocation syntax, a missing Study Log read-state argument, and invalid JSONObject label access; a 7/7 source verifier is registered in CI. A follow-up updater maintenance patch adds a root-level Termux `update.sh` that validates the ZIP before changes, removes obsolete root Markdown files absent from the incoming archive, preserves `.git`, `.github`, local configuration and the signing key, then invokes the existing `~/ship.sh` workflow. The Android/Gradle/Room/Compose/lint/APK/GitHub Actions gates remain unrun locally. Environment recheck found OpenJDK 21 but no Gradle, ADB or ANDROID_HOME; a 75-second bootstrap attempt stalled at Debian apt metadata refresh and timed out. The linked GitHub main branch still points to commit f892576efbe9e79f1e33d6d91a920f37d17ea0ab (2026-12-09), which predates this source ZIP; push this exact baseline before expecting V3.5 GitHub Actions evidence. 



## V3.2 Batch 42.00 — root Markdown inventory diagnostics (2026-12-11)

- Strengthened `verify_current_handoff_consistency.py` to compare the exact 13 maintained root Markdown filenames rather than checking only the count. A stale file replacing a required document can no longer pass merely because the total remains 13.
- On mismatch, CI now prints the exact unexpected and missing root-level Markdown filenames, making stale repository files directly actionable. The guard remains strict; it does not silently ignore extra documents.
- This is CI/documentation integrity work only. No app runtime, database, backup, FSRS, signing, offline-first or original-plan behavior changed. Android build/runtime gates remain scheduled for V3.5/V3.9/V3.10; no phone testing before V3.10.

## V3.2 Batch 41.99 — Numerical Practice UI acceptance coverage (2026-12-11)

- Added a production-screen Compose regression that filters Numerical Practice to one selected chapter, submits an answer, requests New values, and asserts that the generated prompt changes and answer entry resets.
- Added CI-wired `tools/verify_v32_numerical_practice_ui_acceptance.py` (10/10). CI inventory is 198 unique commands and its inventory verifier passed 4/4; Python compileall passed.
- The Compose test source has not been executed locally. Android/JUnit/Room/Compose/lint/APK/Actions/emulator gates remain pending V3.5. No phone testing before V3.10. No production behavior or protected version/schema/FSRS/signing/offline-first/blueprint invariants changed.

## V3.2 Batch 41.98 — V3.5 CI source-preflight guard alignment (2026-12-11)

- Executed all 196 Python commands then registered in the Android workflow against this extracted source baseline. Eleven stale source-verifier assumptions failed; inspection showed they asserted obsolete implementation spellings/locations rather than defects in current runtime code. Corrected the guards to match the current repository-backed Study Log screen, canonical format dispatch, trimmed numerical-template block identity, retry queue identity, export projection, and multipart accessibility branch.
- Added `tools/verify_v35_preflight_guard_alignment.py` (9/9) and registered it in CI, bringing the inventory to 197 commands. The eleven repaired verifiers were rerun and passed; all other workflow Python commands passed on their first run.
- The full Android Gradle/Kotlin/KSP build, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator and phone gates were not run locally. This environment has no Gradle executable, checked-in Gradle wrapper, Android SDK or ADB. Python source checks are not Android runtime evidence.
- GitHub `main` was checked and remains at `f892576efbe9e79f1e33d6d91a920f37d17ea0ab` (2026-12-09), before the current 2026-12-11 Batch 41.97C/41.98 ZIP. The current source must be pushed before the V3.5 workflow can certify it. No phone testing before V3.10.
- App 2.1.24/code 28, Room schema 17, backup schema 15, FSRS/scheduling, signing/package identity, offline-first behavior and the original `StudyForge_Plan.txt` checksum remain unchanged.


## V3.2 Batch 41.97B — Study Log database-backed UI migration (2026-12-11)

- Replaced the production Study Log full-history observer with a database-backed screen using 50-row keyset pages. Resolution, unread, category, relative/custom date, search and sort constraints now feed the SQL query model; stable `(occurredAt, id)` cursor ordering is retained.
- Moved global totals, unread/resolved counts, category counts, recurring question/category incident summaries and 14-day trend/category comparisons to Room aggregate projections. Incident navigation loads all occurrences for the selected question/category independently of the visible page, and two incidents can be compared from their global summaries.
- Preserved distinct bulk scopes: mark-all-read affects the full table; matching actions use the complete SQL filter; page actions touch only loaded rows. Resolve-and-mark-read now uses one filtered SQL update. Reopen remains separate and does not change read state. Resolved-only cleanup remains explicitly confirmed.
- Full diagnostics and privacy-conscious summary exports now iterate bounded keyset chunks inside one Room read transaction, pinning a consistent SQLite snapshot and excluding concurrent backdated inserts/state changes. Page loading includes explicit empty, error/retry and load-more states.
- Added Room runtime regression source for keyset pages, global aggregate/incident parity and complete repository export iteration, plus a Compose production-screen test for the 50-row/load-more flow. Added CI verifier `verify_v32_study_log_paged_ui.py` (23/23), updated the full-table observer guard (23/23), and reconciled three legacy callback verifiers with the production screen. All 31 current Study Log source-verifier scripts passed 92/92 checks; CI inventory passed 4/4 with 195 unique commands; Python compileall passed.
- **Not run:** Android Gradle/Kotlin/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. This environment has Kotlin/JDK but no Gradle executable, checked-in wrapper, Android SDK or ADB. Static checks and added runtime-test source are not runtime execution. No phone testing before V3.10.
- No Room/backup schema, app version/code, FSRS/scheduling, package/signing identity, offline-first behavior or original `StudyForge_Plan.txt` changes. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected.

## V3.2 Batch 41.97A — Study Log database query foundation (2026-12-11)

- Added SQL-side Study Log filters/search with bound parameters and wildcard escaping; deterministic keyset pages use `(occurredAt, id)` for both directions and a bounded page size (1–500).
- Added Room raw-query page/count/bulk-update APIs, global aggregate/category/recurring-question queries, and a database-scoped incident history query. Added `StudyLogRepository` for page retrieval, filtered bulk state changes, incident lookup and high-water-bounded chunked export iteration.
- New CI verifier `verify_v32_study_log_keyset.py` passed 16/16, including host SQLite checks for tied timestamp paging, literal wildcard search, filtered bulk updates and aggregate counts. Python compileall passed.
- **Not complete:** `StudyForgeApp` still collects `observeStudyFailureLogs()` and `StudyLogScreen` still applies filters/insights/actions/export to the full in-memory list. Batch 41.97B must wire every UI consumer to the repository/aggregate APIs and remove the unbounded observer without changing behavior. Batch 41.97C then records 10k/50k evidence and reconciles release docs.
- No schema/version/FSRS/signing/offline-first changes. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun; no phone testing before V3.10.

## V3.2 Batch 41.97C — Study Log performance evidence and documentation closure (2026-12-11)

- Added and CI-registered `tools/benchmark_v32_study_log.py`, modeling the current Room Study Log table and indexes. It measures first/next 50-row keyset pages, SQL filtered search, global/category aggregates, incident history and summary lookup, bulk resolve+read, and full exact-once 50-row chunked export.
- Host SQLite medians (10k → 50k): first page 0.094 → 0.105 ms; next page 0.115 → 0.116 ms; filtered search 1.789 → 10.098 ms; global aggregate 1.164 → 7.152 ms; category aggregate 1.632 → 9.977 ms; incident history 1.597 → 7.792 ms; incident summary 0.459 → 2.636 ms. Export covered all rows exactly once; Python materialization peak for one page was about 24.6 KB at both sizes.
- Plans show the current occurrence index plus a temporary B-tree for the `id` tie-break; filtered search uses the `isRead` index plus temporary ORDER BY; global/category/incident summary aggregates scan rows. Do not add indexes speculatively: validate actual Room/emulator plans and latency at V3.5/V3.9 first.
- These are host-only measurements, not Android/Room/device certification. Android Gradle/Kotlin/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator and phone acceptance remain unrun locally. No phone testing before V3.10.

## Next substantial work

V3.5 is the next Android integration checkpoint: run the existing CI workflow on this exact source, including Gradle/KSP build, full JUnit, lint, API 35 Room/Compose instrumentation, populated migration/backup checks and both 10k/50k host benchmarks; capture run URL, commit SHA, reports and APK artifact. If Android measurements demonstrate a bottleneck, make only a measurement-justified fix and include migration preservation tests. Then proceed to V3.9 regression and V3.10 phone acceptance.

## V3.2 Batch 41.96 — backup review-history reference closure (2026-12-11)

- Fixed restore validation so review logs are checked against the incoming question identities plus existing Room question IDs resolved specifically for those review-log references. They no longer depend on the unrelated collection-link question projection; valid incoming questions without collection membership can retain their review history.
- The validation remains before review-log insertion and inside the enclosing Room transaction. Invalid/missing question references and review-log identity hijacks still abort atomically. Exam attempts remain self-contained and are not required to point to live Library questions.
- Added `BackupReviewLogRules.availableQuestionIds` and JUnit coverage for incoming unlinked questions, existing IDs and empty projections. CI verifier `verify_v32_backup_review_log_integrity.py` passed 21/21; scoped history identity 15/15; optional-row recovery 66/66; cross-record consistency 15/15; scoped relationship IDs 12/12; restore batching 15/15; interrupted restore 15/15; backup round-trip 13/13; Python compileall passed.
- Updated two stale source-verifier assumptions to current shared validation/projection contracts. No Room or backup schema change; no FSRS, app identity, signing, offline-first or original plan change.
- Full Study Log database pagination is intentionally not partially applied: complete-history insights, incident navigation, bulk actions and export must be moved together. That complete work remains Batch 41.97. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun; no phone testing before V3.10.

## Next substantial batch

Batch 41.97 is the final planned implementation batch: complete Study Log database-backed filtering, deterministic keyset paging, global aggregate/insight parity, incident investigation, bulk action scope, full-history export, concurrent-write behavior, and measured 10k/50k performance; then reconcile release documentation and run the V3.9 regression checkpoint. V3.5 remains the earlier Android integration checkpoint. If either checkpoint reveals defects, add only evidence-driven corrective work. Do not request phone testing before V3.10.

## V3.2 Batch 41.95 — Study Log retry identity and unread-state preservation (2026-12-11)

- Retry now forwards the exact source question ID without marking the failure log read. Previously the UI marked the entry read immediately, even if the question had been deleted or bounded retry loading later failed.
- The log retains its original prompt snapshot and explicit read/unread controls; Study retry remains bounded and missing-source feedback remains explicit. Added Compose regression coverage and CI verifier `verify_v32_study_log_retry_read_state.py` (8/8).
- No schema, FSRS, app identity, signing, offline-first or original-plan change. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain pending; V3.5/V3.9/V3.10 cadence and no-phone-testing-before-V3.10 rule remain in force.

## V3.2 Batch 41.94 — live Exam and reopened-history status parity (2026-12-11)

- Fixed status drift between live Exam results and legacy/reopened history fallback. History status now uses the same canonical `hasResponse` completeness gate as `ExamQuestionEvaluationRules` before applying the shared correctness grader.
- Incomplete Image Occlusion and malformed advanced payloads now remain `UNANSWERED` consistently; valid partial Matching/Multi-select responses remain answered and incorrect.
- Added JUnit regression source for live-versus-history parity and malformed response handling. Added CI verifier `verify_v32_exam_history_evaluator_parity.py` (10/10 source-contract checks).
- No schema, FSRS, app identity, signing, offline-first or original-plan change. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun; V3.5/V3.9/V3.10 cadence and no-phone-testing-before-V3.10 rule remain in force.

## Next substantial batch

Batch 41.96 should complete the remaining cross-screen lifecycle and backup/restore compatibility audit, then close Study Log database-backed history/query parity while preserving all current filters, insights, bulk actions and complete export. Batch 41.97 performs measured 10k/50k scalability, performance and release-documentation cleanup before V3.9. Do not request phone testing before V3.10.

## V3.2 Batch 41.93 — strict Exam history semantics for backup restore (2026-12-11)

- Hardened backup preflight for saved Exam history: exact integral positions, actual numeric finite non-negative points, strict optional text/Boolean types, canonical response status, and Multipart container/field/status/award validation.
- Rejects Multipart awarded points above saved possible points. Existing duplicate identity checks and self-contained Numerical snapshot validation remain active.
- Legacy records with absent optional fields remain readable; current manual Multipart award status remains valid. No Room or backup schema change.
- Added four JUnit regression groups and CI-wired `verify_v32_exam_snapshot_semantic_integrity.py` (**15/15**). Focused source checks: semantic integrity **15/15**, Exam history parity **33/33**, Exam evaluation **19/19**, Exam status **15/15**, Exam result accessibility **10/10**, backup snapshot integrity **13/13**, backup attempt identity **15/15**, backup round-trip **13/13**, backup history identity scope **13/13**, V3.5 readiness **15/15**, handoff consistency **51/51**, CI inventory **4/4** (**191** commands), and Python `compileall` passed. Kotlin 1.9/JDK 21 syntax compilation used temporary JSON/rule API stubs only; it does not prove Android compilation or real JSON runtime behavior.
- OpenJDK 21 and Kotlin 1.9.0 are present; Gradle/Wrapper and Android SDK/ADB are absent. Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone gates remain unrun. No full verifier sweep is claimed.
- Protected app 2.1.24/code 28, Room schema 17, backup schema 15, FSRS, signing/package identity, offline-first behavior and original plan checksum remain unchanged. Keep V3.5/V3.9/V3.10 cadence; phone acceptance remains V3.10.

## Next substantial batch

Continue cross-screen Exam/Study/Study Log regression closure, inspect backup compatibility for all newly self-contained attempt payloads, and prepare the V3.5 Android integration evidence. Preserve legacy attempt readability and complete, transactionally consistent backup snapshots. Do not request phone testing before V3.10.

## V3.2 Batch 41.92 — Exam history round-trip and strict snapshot validation (2026-12-11)

- Hardened the self-contained Numerical attempt snapshot validator: exact numeric/integer fields, template-matched variable maps, bounded variable counts, valid variable names, bounded unique MCQ choices, strict Boolean correctness flags and required string fields. Numeric-entry and zero-variable attempts remain supported; legacy rows remain readable.
- Added Compose regression source for Multi-select, Matching and Ordering history detail parity and Study Log retry identity/context. Added a Room close/reopen fixture for advanced Exam `itemsJson` persistence.
- Focused source verifier passed **33/33**; CI inventory passed **4/4** with **190** unique verifier commands; Python compileall passed. Kotlin source compilation used temporary `org.json` stubs only.
- Android/JUnit/Room/Compose/lint/APK/CI/emulator/phone acceptance remains unrun. Toolchain bootstrap timed out at Debian APT metadata access. No schema/version/FSRS/signing/offline-first/original-plan change.

## Next substantial batch

Batch 41.92 adds strict snapshot validation, Multi-select/Matching/Ordering Compose history coverage, Study Log retry-context coverage, and a Room `itemsJson` close/reopen round-trip fixture. Next continue end-to-end Exam/Study/Study Log regression closure, inspect backup compatibility for the new attempt payloads, and prepare the V3.5 Android integration checkpoint. Keep legacy attempt rows readable; do not change the Room or backup schema without a demonstrated need. Prefer coherent feature batches, not cosmetic micro-patches. Maintain the existing V3.5/V3.9/V3.10 testing cadence.

## V3.2 Batch 41.91 — self-contained Exam history and advanced-response parity (2026-12-11)

- Closed a cross-screen history gap for generated Numerical Exam questions. Saved attempt items now carry a versioned, self-contained numerical snapshot: template identity/version, deterministic seed, exact generated variable values, numeric expected result and display unit, generated prompt/explanation, grading tolerances/precision, and the exact generated MCQ labels/correctness. History no longer needs to regenerate an old variant from a question/template that may have been edited or deleted.
- Added strict snapshot construction checks for template identity/version, finite generated values and tolerance data, and one-correct-choice integrity. A structural validator distinguishes complete new snapshots from legacy attempts; old rows remain readable and show a clear seed-only legacy note rather than pretending missing values were saved.
- Improved Image Occlusion attempt history to show authored region labels alongside stable region IDs. Expanded Multipart history rows to show per-part status, the awarded/possible points, whether the award was manual, the automatic score, and submitted/expected responses.
- Added three JUnit regression tests for exact generated Numerical values and grading context, generated choice persistence, and malformed/mismatched snapshot rejection. Added CI-wired `verify_v32_exam_attempt_history_parity.py` (**19/19**).
- Focused static/source checks passed: history parity **23/23**; Exam evaluation **19/19**; handoff consistency **44/44**; V3.5 readiness **15/15**; CI inventory **4/4** (**190** unique Python commands); Python `compileall` passed. These checks do not execute Android/JUnit code.
- **Not run:** Kotlin/Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. The current environment lacks Gradle/Wrapper and Android SDK/ADB. No full 190-command suite sweep is claimed.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

## V3.2 Batch 41.90 — shared Exam response evaluation and weighted-result consistency (2026-12-11)

- Consolidated timed-Exam response completeness, grading, earned/possible points and saved answer status into `ExamQuestionEvaluationRules`. Ordinary and registered advanced formats delegate to the same canonical response/grading rules used by Study; generated Numerical attempts can supply their verified attempt-specific result.
- Multipart evaluation remains keyed by persisted part IDs and delegates to `MultipartExamRules`, preserving per-part points, tolerances, accepted answers and examiner-awarded partial credit. Non-finite manual awards remain unable to add credit. The same evaluation now drives the Exam UI's answered count, score totals and persisted attempt `answerStatus`, avoiding disagreement between the displayed result and saved history.
- Removed duplicated Exam introduction copy and corrected the supported-format description to include the implemented Image Occlusion path and all current eligible question families.
- Added four JUnit regression cases for advanced-format unanswered/partial/correct states, weighted Multipart partial credit, generated Numerical grading and non-finite manual awards. Added CI-wired `verify_v32_exam_question_evaluation.py` (**19/19**). These JUnit cases are source coverage until Android CI executes them.
- Focused source checks passed: Exam evaluation **19/19**; handoff consistency **40/40**; CI inventory **4/4** (**189** unique commands); authoring parity **18/18**; advanced payload strictness **12/12**; Multipart grading **11/11**; backup payload semantics **17/17**; saved-version envelope **11/11**; canonical Study routing **9/9**; type canonicalization **9/9**; format lifecycle **30/30**; Numerical lifecycle **15/15**; Derivation integrity **12/12**; Derivation payload **10/10**; Derivation practice **21/21**; Matching/Ordering **27/27**; Image Occlusion **31/31**; version semantic completeness **15/15**. Python `compileall` passed. These are focused static/source checks, not a full 189-command sweep.
- **Not run:** Kotlin/Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. The current container has OpenJDK 21 but no Gradle executable, checked-in Gradle wrapper, Android SDK (`ANDROID_HOME` is unset), or ADB. No full CI verifier inventory sweep is claimed.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

## V3.2 Batch 41.89 — shared advanced-format authoring acceptance gate (2026-12-11)


- Closed a real authoring-to-persistence validation gap: the editor previously had format-specific inline checks, but its final save boundary did not consistently require the same complete payload relationships enforced by Question Pack, backup restore and saved-version recovery. Added `QuestionAuthoringRules.validateForAuthoring` as the shared final gate.
- The shared gate validates MCQ/True-False option membership, Multi-select answer sets, Matching/Ordering payloads, Cloze deletions, Numerical template decoding and declared placeholders, required Derivation blocks, required Multipart parts, Image Occlusion region/media/accessibility integrity, plus all structured blocks and parts.
- The editor now calls the shared gate after constructing the final `QuestionEntity` and before invoking persistence. A failed validation remains in the editor with an error; it does not invoke the save callback. Existing backup and version-recovery paths continue to use the same lower-level authoring rules.
- Added a broad JUnit regression group covering valid and invalid Numerical, Derivation, Multipart, Cloze, MCQ, True/False, Multi-select, Matching, Ordering and Image Occlusion authoring payloads. Added CI-wired `verify_v32_authoring_payload_parity.py` (**18/18**).
- Focused source checks passed: authoring payload parity **18/18**, CI Python command inventory **4/4** (**188** unique commands), current handoff consistency **36/36**; Python `compileall` passed. Related pre-existing format, backup and recovery verifiers are retained in CI.
- **Not run:** Kotlin/Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. The new JUnit group is source coverage only until Android CI executes it; no full 188-command sweep is claimed.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.


## V3.2 Batch 41.88 — saved-version snapshot envelope and cross-path recovery integrity (2026-12-10)

- Hardened the saved question-version boundary before format-specific semantic validation. Snapshot owner identity must be a nonblank string matching the requested question; all persisted scalar content fields and the `contentBlocks`, `parts`, and `collectionIds` arrays must be present with the expected JSON types. This prevents restore fallbacks from borrowing current scalar values or silently clearing omitted child collections from a damaged historical snapshot.
- Added stable child-record integrity checks: content-block and Multipart row IDs must be nonblank and unique; positions must be integral, in-range, non-negative and unique; collection IDs must be nonblank strings and unique. Snapshot payloads are capped at the same 20 MB boundary used by backup preflight.
- Added three JUnit regression groups for missing/wrong-type envelope fields, duplicate/blank child identity and positions, invalid collection IDs, wrong owners and oversized snapshots. Added CI verifier `verify_v32_version_snapshot_envelope_integrity.py` (**11/11**).
- Focused checks passed: new envelope verifier **11/11**, version semantic completeness **15/15**, version snapshot integrity **12/12**, backup payload semantics **17/17**, backup advanced integrity **12/12**, backup round-trip **13/13**, backup history identity scope **13/13**, CI inventory **4/4** (**187** unique Python commands), handoff consistency **36/36**, V3.5 readiness **15/15**; Python `compileall` passed.
- **Not run:** Kotlin/Gradle/KSP compilation, JUnit execution, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator or phone acceptance. Regression tests are source-only until Android CI executes them; the complete 187-command suite was not run as one sweep.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original `StudyForge_Plan.txt` checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

---

## V3.2 Batch 41.87 — complete question-version recovery semantics (2026-12-10)

- Saved-version validation now applies the same full format/payload validators as backup and Question Pack preflight: MCQ/True-False answer membership, Cloze deletion syntax, Numerical template and placeholder integrity, required Derivation block, Multipart parts, Image Occlusion media, and existing Multi-select/Matching/Ordering/rich-block checks.
- Historical Multipart restore defaults only genuinely absent legacy fields; malformed present points/tolerances remain invalid and fail validation. Editor collection state now reflects only collection links that survived restore filtering.
- Added regression source for valid/missing/invalid Numerical, Cloze, Multipart, legacy part fields and MCQ answer membership. CI verifier `verify_v32_version_snapshot_semantic_completeness.py` passed 15/15. Focused checks: snapshot integrity 12/12, backup version identity 26/26, restore ordering 13/13, collision remap 12/12, idempotency 11/11, backup payload semantics 17/17, new semantic completeness 15/15, CI inventory 4/4 (186 commands); Python compileall passed.
- Not run: Gradle/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator or phone acceptance. Full 186-command sweep not run.
- Protected invariants and V3.5/V3.9/V3.10 cadence unchanged.

---

## V3.2 Batch 41.86 — complete question-payload semantics for backup restore (2026-12-10)

- Expanded backup preflight from record identity/relationship checks to cross-format semantic validation before the Room transaction. A complete content-block snapshot now requires Numerical questions to have exactly one decodable numerical template with valid declared placeholders, Derivation questions to retain a structured DERIVATION block, and Image Occlusion questions to retain their validated embedded diagram. A complete parts snapshot now requires Multipart questions to contain at least one valid part.
- Reused the same shared authoring validators for Question Pack imports: MCQ/True-False unique options and answer membership, Cloze deletion syntax, Numerical template association/codec/placeholders, Derivation block requirements, and Multipart part requirements. This reduces drift between JSON backup and Question Pack acceptance.
- Backup preflight now validates imported rich blocks and multipart part fields. Invalid multipart points/tolerances are rejected rather than silently rewritten to defaults. Required format-to-payload relationships are gated on complete schema-8+ snapshots, so missing or partially malformed optional legacy arrays are not misread as intentional clears. All checks run before the restore transaction; backup schema remains 15.
- Added JUnit regression source for valid/missing/malformed Numerical templates, legacy-padded template block kind, wrong-type template attachment, Derivation/Multi-part missing-payload behavior, partial-snapshot compatibility, invalid multipart part fields, MCQ answer membership and Cloze syntax. Added CI verifier `verify_v32_backup_question_payload_semantics.py` (**17/17**).
- Focused source verifiers passed: backup advanced integrity **12/12**, new payload semantics **17/17**, backup round-trip **13/13**, restore required-payload safety **16/16**, backup question identity **8/8**, question-version integrity **26/26**, Derivation integrity **12/12**, Derivation payload integrity **10/10**, Derivation practice **21/21**, Numerical template block identity **11/11**, Numerical template lifecycle **15/15**, Numerical Practice **15/15**, Question Pack **27/27**, format lifecycle canonicalization **30/30**, format type canonicalization **9/9**, CI inventory **4/4** with **185** unique Python commands. Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The new JUnit tests are source coverage only until Android CI executes them. The full 185-command CI suite was not run as one sweep.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc` remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

---

## V3.2 Batch 41.85 — Numerical template content-block identity hardening (2026-12-10)

- Closed a remaining numerical-template lifecycle inconsistency: legacy/imported `numerical_template` content-block kinds with mixed case plus surrounding tabs/newlines/spaces were recognized by some Kotlin paths but missed by exact/`lower()` Room queries and a few authoring payload-size checks.
- Added `NumericalTemplateCodec.isTemplateBlockKind`, a single trim + case-insensitive predicate. Applied it to codec lookup/duplicate detection, authoring normalization and payload bounds, repository save/load, editor validation/update, and Question Pack import/draft conversion. Room catalogue and template-only hydration now use `lower(trim(kind))`, retaining the lightweight projection and bounded ID-chunk loading.
- Added unit regressions for padded/mixed-case block kinds, lossless large-payload normalization, and duplicate padded template blocks. Extended Room instrumentation source to store a padded/mixed-case kind and verify both catalogue discovery and template-only hydration. Added CI verifier `verify_v32_numerical_template_block_identity.py` (**11/11**).
- Updated earlier lifecycle/projection source verifiers to assert the stronger trim-aware contract. Focused checks passed: numerical engine **17/17**, integration **10/10**, numerical MCQ **11/11**, Numerical Practice **15/15**, regeneration **14/14**, template lifecycle **15/15**, block identity **11/11**, practice projection **12/12**, Derivation payload integrity **10/10**, Derivation integrity **12/12**, Derivation practice **21/21**, format rendering **37/37**. CI inventory passed **4/4** with **184** unique commands; Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. The Room test is regression source only until Android CI runs.
- No schema/migration/app version/backup version/FSRS/scheduling/signing/offline-first/original-plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected. V3.5/V3.9/V3.10 cadence is unchanged.

## V3.2 Batch 41.84 — canonical question-format lifecycle consistency (2026-12-10)

- Extended `QuestionFormatRegistry` with shared canonical matching and dispatch helpers. Library filtering and saved in-memory Study presets now handle registered type casing/whitespace consistently while retaining a conservative fallback for unknown types.
- Closed database-boundary gaps: Room Library page/count filters, filtered Study snapshots, Exam eligibility and both unfiltered Study fast paths now trim ASCII whitespace and fold case before comparing persisted type strings. Added Android Room regression source for legacy casing plus tab/newline padding.
- CSV import now validates Cloze, MCQ, Multi-select, Matching and Ordering using canonical registered types while retaining the original imported type spelling. CSV/Anki export now omits legacy-cased Image Occlusion records consistently. The table-import persistence path also validates through the registry instead of silently downgrading accepted legacy types to Flashcard.
- The editor now opens legacy registered types using canonical UI dispatch and preserves the original persisted type spelling when saving the same format. Export omission counts and Question Pack preview messaging use canonical matching.
- Added JUnit regression source for mixed-case/whitespace interchange, library filters and saved Study presets; added Room instrumentation source for database filters and queue paths. Added CI-wired `verify_v32_format_lifecycle_canonicalization.py` (**30/30**). Registry direct Kotlin/JVM smoke passed **5/5**; format-rendering verifier passed **37/37**; prior advanced-format canonicalization passed **9/9**; CI inventory passed **4/4** with **183** unique commands; Python `compileall` passed.
- **Not run:** Android Gradle/KSP compilation, JUnit, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator or phone acceptance. This batch has source/static and isolated registry JVM evidence only.
- No Room schema/migration, app version/code, backup schema, FSRS/scheduling, signing/package identity, offline-first behavior or original plan change. App 2.1.24/code 28, Room schema 17, backup schema 15 and original plan checksum remain protected. V3.5/V3.9/V3.10 testing cadence is unchanged.

## V3.2 Batch 41.83 — canonical runtime routing for legacy question types (2026-12-10)

- Study rendering/grading, required-payload preloading, Study Log retry, and timed Exam payload selection/eligibility now resolve registered types through `QuestionFormatRegistry`; legacy casing/whitespace variants no longer fall through exact-string UI dispatch. Canonicalization is runtime-only and does not rewrite Room values.
- Added a Compose regression source case for `  mAtChInG  `; CI-wired verifier passed **9/9**, format rendering **37/37**, numerical integration **10/10**. CI inventory now has **182** unique commands. JUnit/Android gates remain pending.
- No schema/version/FSRS/scheduling/signing/offline-first/original-plan changes.

## V3.2 Batch 41.82 — derivation payload integrity and lossless editor serialization (2026-12-10)

- Strict validation now rejects malformed nonblank derivation lines even when other lines are valid; both structured authoring and backup/import paths use `DerivationRules.validateSource`.
- Literal pipe and broken-bar characters round-trip through the legacy-compatible five-column editor serialization. Existing single-broken-bar pipe escapes remain readable.
- JUnit regression source added; CI verifier passed **10/10**; direct Kotlin/JVM compile/smoke passed **4/4**. Android/JUnit/Room/Compose/lint/APK/CI/device gates were not run.
- No schema/version/FSRS/scheduling/signing/offline-first/original-plan changes. Testing remains V3.5, V3.9 and V3.10; no intermediate phone testing.

## V3.2 Batch 41.81 — canonical advanced-format dispatch and import validation (2026-12-10)

- Closed a cross-layer consistency gap for legacy/noncanonical question type strings. `AdvancedQuestionResponseRules` now resolves registered formats through `QuestionFormatRegistry` before completeness and correctness dispatch, preventing registered advanced types with harmless casing/whitespace differences from falling through to generic string grading.
- Backup/import authoring validation now uses the same canonical type resolution for Multi-select, Matching, Ordering and Image Occlusion. Matching/Ordering malformed options are rejected once the type is recognized; unknown future types remain outside these format-specific validators.
- Added JUnit regression source covering mixed-case/whitespace advanced-format grading and import validation, including Image Occlusion's required embedded-image gate. No payload format or stored question type is rewritten; no schema, migration, scheduler, FSRS, backup version, app version, or offline-first behavior changed.
- Added CI-wired `verify_v32_format_type_canonicalization.py` (**9/9**). Focused source verifiers passed: Multi-select **22/22**, Matching/Ordering **27/27**, format rendering **33/33**, Multipart grading **11/11**, Derivation integrity **11/11**, Derivation practice **21/21**, Derivation editor **15/15**, Image Occlusion **31/31**, canonicalization **9/9** (combined **180/180**). CI inventory passed **4/4** with **180** unique Python verifier commands; Python `compileall` passed.
- JUnit, Gradle/Kotlin Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions execution, emulator and phone acceptance were **not run**. The local environment has Kotlin 1.9/JDK 21 but no Gradle executable/Wrapper or Android SDK/ADB. V3.5/V3.9/V3.10 verification cadence remains unchanged.

## V3.2 Batch 41.80 — Numerical physics units and MCQ distractor reliability (2026-12-10)

- Fixed a concrete numerical MCQ defect: when the correct answer was below 2, the old minimum distractor magnitude of 1.0 collapsed all generated distractors to only `answer ± 1`, so three distinct distractors could not be produced. Distractor magnitudes now vary deterministically while remaining outside the configured grading-tolerance band.
- Expanded the deterministic unit registry for common Physics/MDCAT quantities: derived SI force, energy, power, pressure, voltage, charge, resistance, frequency, magnetic field/flux, capacitance, acceleration, area, volume and density units; common prefixes, aliases, superscript notation and degree/radian conversion are supported. SI symbols retain case sensitivity (`mJ` vs `MJ`, `mW` vs `MW`). Celsius/Fahrenheit are deliberately not accepted because offset conversion is not implemented; Kelvin remains supported.
- Added JUnit regression source for low-answer distractors, large tolerance bands, derived-unit/dimension checks, SI prefix case, and a 1,000-seed Physics generation + MCQ uniqueness sweep.
- Direct Kotlin 1.9/JVM smoke harness compiled `NumericalTemplateEngine.kt` and passed **18/18 unit-conversion cases** plus **1,000/1,000 seeded generation/MCQ cases**. CI source verifiers passed: numerical engine **17/17**, MCQ **11/11**, numerical integration **10/10**, Numerical Practice **15/15**, template persistence **9/9**, expression precedence **9/9**, scientific notation **11/11**, CI inventory **4/4** (179 commands). Python `compileall` passed.
- This changes only deterministic numerical-engine unit support and MCQ distractor generation. No Room/backup schema, migration, app version/code, FSRS/scheduling, signing, offline-first behavior, or original plan changed. JUnit/Gradle/Android compilation, Room/Compose instrumentation, lint, APK assembly, GitHub Actions, emulator and phone acceptance were not run. V3.5/V3.9/V3.10 verification cadence remains unchanged.

## V3.2 Batch 41.79 — Study session snapshot restoration hardening (2026-12-10)

- The active Study screen is already wired to bounded Room queue ID snapshots; it persists queue IDs and fingerprint with saved state, hydrates selected cards in snapshot order, separates DueNew/DueReview daily quotas, and caps sessions at 500. Corrected stale V3.0 delivery text that still called the full-list Study migration outstanding.
- Added saved `activeQueueSnapshotReady` state so a legitimate empty queue is distinguishable from an uninitialized queue and remains empty across saved-state restoration. Explicit Retry still invalidates the fingerprint; Study Log retry initializes its one-question snapshot.
- Added `verify_v32_study_session_snapshot_restore.py` to Android CI (16/16). The workflow now has 179 unique Python verifier commands; the inventory guard passed 4/4. Focused checks: Study snapshot integration 11/11, queue fast paths 11/11, Study loading 29/29, Study failure/retry 13/13, bounded ID queries 15/15, handoff consistency 21/21, Python compileall passed. No schema/version/FSRS/scheduling/signing/offline-first/blueprint change. Android build/JUnit/Room/Compose/lint/APK/CI/device gates were not run.

## V3.2 Batch 41.78 — CI regression inventory and saved-session backup verifier alignment (2026-12-10)

- Audited all 177 Python verifier invocations from the Batch 41.77 Android workflow in bounded groups. The audit found two stale saved-session backup verifiers expecting obsolete implementation details; corrected them to assert bounded 900-ID lookups of only nonblank collection IDs referenced by imported sessions and the shared stable-ID reconciliation rule.
- Corrected verifiers passed: forgotten-session backup round-trip 10/10; saved-session collection restore 13/13. Added `verify_ci_python_command_inventory.py` (4/4) to ensure all workflow Python verifier paths exist, no duplicate command is present, and the saved-session verifiers remain wired. The workflow now contains 178 Python commands. All 178 workflow commands passed across bounded groups after the two corrections; Python compileall passed.
- No runtime/schema/version/FSRS/signing/offline-first/blueprint change. Android Gradle/KSP, JUnit, Room/Compose instrumentation, lint, APK, GitHub Actions, emulator and phone checks were not run. Original plan checksum remains unchanged.

## V3.2 Batch 41.77 — unfiltered Study queue index fast paths (2026-12-10)

- Added dedicated Room fast paths for unfiltered Due, DueNew and DueReview queues. They retain the due-time eligibility rules, standard-review format allow-list, stable `dueAt ASC, id ASC` order and hard session limit while avoiding the general filter query's CASE-based sort. Added a matching unfiltered All-mode fast path using the existing `updatedAt DESC, id ASC` index order.
- Repository routing is conservative: the fast path is used only when every saved-preset/filter field is at its default and ordering is compatible. Any subject/chapter/topic/tag/type/status/collection/performance filter, randomized order, or weakest order continues through the general query. No schema/index migration was needed.
- Added Room runtime regression coverage for null/overdue/future due dates, DueNew/DueReview separation, unsupported Numerical exclusion, equal-due-time ID tie-breaking, whitespace-filter fallback, All-mode order and bounded snapshots. Added CI-wired `verify_v32_study_queue_fast_paths.py` (11/11).
- Expanded the host SQLite 10k/50k benchmark to include DueNew, DueReview and unfiltered All queue query plans and bounds. Results: 17/17 checks passed at both sizes; the due variants and All queue use their intended ordering indexes without temporary ORDER BY trees. Host timings are diagnostics, not Android Room/device measurements.
- Android Gradle/KSP compilation, JUnit, Room instrumentation, lint, APK assembly, GitHub Actions and phone acceptance were not run locally. Existing app/schema/backup/FSRS/signing/offline-first invariants remain unchanged; `StudyForge_Plan.txt` checksum is preserved.

## V3.2 Batch 41.76 — bulk collection integrity and CI verifier alignment

The Library bulk collection handler previously referenced an out-of-scope `validIds` value. It now validates only collection IDs referenced by the selected questions plus the target collection, using bounded 900-ID lookups, and filters dangling links through `CollectionMembershipRules.retainExisting` before the existing transactional/versioned membership update. Two JUnit regression cases were added. CI-wired static verifiers were updated for the current bounded backup question-version identity projection and batch insert, referenced-only link validation, preset collection reconciliation, and bulk selection/collection contracts. Focused source checks passed: backup cross-record 15/15, optional recovery 66/66, preset reconciliation 13/13, handoff consistency 18/18, plus current V2 integrity/schema-12/bulk checks. Kotlin helper compile and 3/3 JVM smoke assertions passed. The broad CI static sweep timed out at 300 seconds; Android build/JUnit/Room/lint/APK/CI/emulator/device gates remain unrun. No schema/version/FSRS/scheduling/signing/blueprint change.

## V3.2 Batch 41.75 — V3.5 integration checkpoint readiness guard (2026-12-10)

Added `verify_v35_checkpoint_readiness.py` and registered it in Android CI. The verifier checks that the V3.5 pipeline retains lint, full JVM tests, Room/Compose connected instrumentation, debug/release APK assembly, 10k/50k synthetic benchmark execution, connected-test reports, and APK artifacts; it also protects the V3.9/V3.10 testing cadence and honest benchmark/toolchain evidence. Readiness verifier passed 15/15. The existing 10k/50k host SQLite benchmark passed 9/9 checks at each size. Current-handoff verifier passed 16/16; Python compileall passed. Android Gradle/Kotlin build, JUnit, Room instrumentation, lint, APK assembly, CI execution and phone acceptance were not run in this environment. No runtime/schema/version change.

## V3.2 Batch 41.74 — development-log recovery and audit-guard repair

The follow-up audit found that `DEVELOPMENT_LOG.md` had been accidentally overwritten by a duplicate of the build-status document in the 41.71–41.73 cumulative archives. Restored the last known genuine development log from Batch 41.70 and reconstructed concise entries for Batches 41.71–41.73 from their handoffs/status records. Corrected `verify_current_handoff_consistency.py` so it requires the exact current development-log heading and preserved prior batch entries. The strengthened verifier passed 16/16. No runtime/schema change. Android build/runtime gates remain unrun and scheduled for V3.5/V3.9/V3.10.

## V3.2 Batch 41.73 — rapid-batch completeness audit

The audit found one definite record drift: `PROJECT_PLAN.md` still identified Batch 41.71 while the active handoff/status records identified Batch 41.72. Corrected the master-plan marker and added CI-wired `verify_current_handoff_consistency.py` (12/12), which protects the current batch markers, V3.5/V3.10 milestones, root active Markdown count, and original plan checksum. This is documentation/CI guardrail work only; no runtime or schema change. A full all-verifier local sweep exceeded the command time limit and is not claimed as passed. Android gates remain scheduled for V3.5/V3.9/V3.10.

## Batch 41.72 — recoverable optional Study content failures

Ordinary Study cards previously remained answerable after optional rich-content loading failed, but the supplemental blocks were silently absent and no retry action was available. They now show a non-blocking warning and `Retry additional content`; retry clears stale cache/error state and restarts the existing bounded visible/next-card prefetch. Required Derivation, Image Occlusion, Numerical and Multipart payload paths are unchanged. Compose regression source covers fail → warning → retry → successful content display. Optional retry verifier 9/9; Study loading 29/29; format rendering 33/33; Python compileall passed. Android execution remains unrun locally.

## Batch 41.71 — V3 acceptance verifier path repair

Batch 41.71 fixes two stale paths in CI-wired source verifiers after documentation consolidation. `verify_v3_final_acceptance.py` now reads `docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md`; `verify_v3_batch5_readiness.py` now reads the archived Batch 5 record in `docs/archive/LEGACY_BATCH_RECORDS.md`. Added `verify_v3_acceptance_verifier_paths.py` (6/6) and registered it before the dependent checks in Android CI. Batch 5 readiness passed 10/10; final acceptance preparation passed 11/11; Python compileall passed. No runtime or schema change.

Toolchain inspection: OpenJDK 21 is present; Java 17, Gradle/Wrapper, Android SDK tools and ADB are absent. An `apt-get update` bootstrap attempt timed out while contacting Debian repositories. Do not claim Android build or runtime tests. V3.5 remains the next broad Android checkpoint.

## Current state

Batch 41.68 adds a CI-wired backup snapshot scalability guardrail (13/13). It verifies that all complete-table backup reads occur inside one Room transaction, all persisted content/history tables remain represented in the snapshot and JSON serialization, the schema remains 15, serialization begins only after snapshot capture, and CSV import continues to use a bulk question upsert. This is a regression gate, not a backup implementation change.

Batch 41.67 makes Study Log ordering deterministic for equal timestamps (`occurredAt DESC, id DESC`), adds a Room runtime regression for that tie-break, and extends the full-table-read guardrail to protect the Study Log full-history observer as screen-scoped and virtualized. Batch 41.66 adds CI guardrails for bounded ID-set reads: the Study queue hard cap and 900-ID query chunks, stable hydration ordering, one-ID retry hydration, and bounded relationship/dependency reads across bulk version snapshots, backup restore, table import, collection membership updates, and Numerical Practice. Batch 41.65 introduced keyset-batched tag rename/delete over 300-row SQL pages. These two batches add guardrails and bounded query paths; they do not change runtime behavior or schema.

Batch 41.67 full-table/Study Log guardrail: 23/23; Batch 41.66 bounded ID-query guardrail 15/15; tag-maintenance keyset batching 13/13; full-table read guardrails 19/19; bounded load contract 11/11; Python `compileall` passed. The prior batch also passed Question Pack/tag write 14/14, bulk Library edit 15/15, unused unbounded DAO API removal 20/20, Library tag-count batching 8/8, root observation budget 6/6, and screen-scoped observer checks 18/18.

Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions confirmation, and physical-device tests were not run for Batch 41.66. Static verifiers do not prove Android compilation or runtime correctness.


Batch 41.69 adds a 24-check CI guardrail for remaining full-scan budget: eleven full-table entity reads are permitted only inside the complete single-transaction backup snapshot; backup serialization consumes that snapshot; bulk question-version hydration chunks IDs at 900; and Study Log remains screen-scoped, virtualized, deterministic and untruncated. No runtime behavior or schema changed. The new verifier passed 24/24. Android build and runtime tests were not run.

## Protected requirements

Preserve app version `2.1.24`, version code `28`, Room schema `17`, backup schema `15`, registered migrations, FSRS/scheduling behavior, package/signing identity, offline-first operation, retry/cancellation behavior, the 3,000 ms required-payload timeout, and full-width overlay navigation. Preserve `StudyForge_Plan.txt` byte-for-byte; its SHA-256 must remain `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Preserve complete transactionally consistent backup snapshots and all review/history semantics.

## Testing schedule and scope

- Do not ask the user for intermediate phone testing. User phone acceptance is deferred until V3.10.
- Use costly Android build/JUnit/Room/emulator tooling strategically at V3.5 and V3.9, and for serious concrete failures. Final consolidated acceptance is V3.10.
- Study Log routine feature development is complete unless a concrete defect appears.
- V4 remains planning-only. V3 acceptance remains open.

## Next work

Mega Batch 2 is complete; do not reopen it as routine work. The active Study queue is source-integrated and its saved-state empty-snapshot edge case is guarded. Batch 41.83 applied canonical format routing through Study, retry and timed Exam paths; Batch 41.84 extends it through Room filters/queues, authoring and interchange. Continue remaining V3 end-to-end question-format acceptance, numerical/derivation workflow closure, and prepare the V3.5 Android checkpoint. The next strategic verification checkpoint is V3.5. Batch 41.84 extends type canonicalization into database filters, saved Study filters, editor/interchange/import/export; its 30/30 verifier, 5/5 isolated registry JVM smoke and 18/18 host SQLite benchmark checks at both 10k and 50k passed, while Android/JUnit/Room gates remain pending. Toolchain bootstrap was attempted but timed out during apt metadata refresh; JDK 17, Gradle and Android SDK remain unavailable. Numerical unit and MCQ source hardening is in Batch 41.80; advanced-format grading/import canonicalization is in Batch 41.81; strict derivation payload validation is in Batch 41.82; cross-screen runtime routing is in Batch 41.83. JUnit/Android execution is still outstanding. Use `BUILD_STATUS.md` for its exact readiness gates. The V3.5 readiness contract is now CI-guarded; the next meaningful evidence must come from a successful GitHub Actions run on this cumulative source. Study Log database pagination remains a deliberate follow-up design item, not an excuse to truncate current history. Keep backup export as a complete, single-transaction snapshot; it is intentionally not paginated.

## Documentation rules — keep the ZIP clean

The root contains the active documents only. Do not create a separate top-level Markdown note, build report, or `.log` file for each batch. Append a concise durable entry to `DEVELOPMENT_LOG.md`, actual verification results and explicit unrun gates to `BUILD_STATUS.md`, and current remaining work to `ROADMAP.md` / `IMPLEMENTATION_STATUS.md`. Update `CHANGELOG.md` only for release-level changes. Older batch notes and reports are consolidated in `docs/archive/LEGACY_BATCH_RECORDS.md`; supporting checklists/audits are in `docs/reference/`. Raw command logs are temporary and should not be packaged unless needed to investigate an active failure.

## Read before editing

Read this handoff, `PROJECT_PLAN.md`, `VERSION_3_DELIVERY_PLAN.md`, `ROADMAP.md`, `IMPLEMENTATION_STATUS.md`, `BUILD_STATUS.md`, and `DEVELOPMENT_LOG.md`. Read `TESTING_STRATEGY.md` and `TOOLING.md` before choosing expensive verification. Consult the historical archive only when an older implementation detail is needed.


## Batch 41.70 — Mega Batch 2 closure

Batch 41.70 closes the three-update Mega Batch 2 commitment. It adds a CI-wired 42-check closure verifier that confirms the key scalability regression scripts exist and are executed by Android CI, complete-table backup reads remain within the snapshot boundary, Study Log history stays complete/screen-scoped/virtualized/deterministic, and protected app/schema/blueprint invariants remain unchanged. It also fixes a stale backup-restore verifier expectation: link validation now correctly expects a bounded ID-only lookup for IDs referenced by the incoming backup, rather than the removed full question-ID scan. The corrected verifier passes 15/15.

A Study Log database-pagination implementation contract is documented at `docs/reference/STUDY_LOG_DATABASE_PAGINATION_DESIGN.md`. Pagination itself is deliberately not partially implemented: all-history search/filter, incident investigation, insights, unread counts, bulk-action scopes and exports must first be migrated to database-backed equivalents. No `LIMIT` or retention cap may truncate history.

Batch 41.70 verification: closure 42/42; remaining full-scan budget 24/24; backup snapshot 13/13; full-table/Study Log 23/23; bounded ID sets 15/15; tag keyset batching 13/13; bulk Question Pack/tag writes 14/14; bulk Library edits 15/15; unused unbounded DAO API 20/20; bounded load contract 11/11; Library tag counts 8/8; root observer budget 6/6; screen-scoped observers 18/18; Numerical Practice projection 12/12; backup restore batching 15/15; backup restore projection/version batching 16/16; Python compileall passed. `StudyForge_Plan.txt` checksum is unchanged. Android compilation, JUnit, Room instrumentation, lint, APK assembly, emulator, GitHub Actions execution, and physical-device testing were not run.

Mega Batch 2 is complete as a source/static-hardening workstream, not as Android-accepted or release-ready. V3.5 remains the next strategic Android verification checkpoint; V3.9 remains the later regression checkpoint; physical-device acceptance remains V3.10. V3 acceptance remains open and V4 remains planning-only.


## Follow-up maintenance — Termux updater synchronization

- Added a complete root-level `update.sh` replacement for copying to `~/update.sh`. It validates ZIP integrity and archive paths before touching the project, stages extraction in a temporary directory, removes stale root-level Markdown files not present in the incoming ZIP, preserves the signing key, `.git`, `.github` and other local files, retains the existing `app/src` replacement behavior, marks the ZIP `.used`, and invokes the existing `~/ship.sh` with the supplied commit message.
- `ship.sh` is intentionally unchanged. The update script does not delete historical entries from `DEVELOPMENT_LOG.md`; it only removes separate obsolete root-level Markdown files absent from the current ZIP.
- Validation: Bash syntax and isolated synchronization simulation passed. Android build/runtime gates were not run.
