# Current continuation directive — V3.2 Batch 41.11 Forgotten recovery rating persistence regression (2026-12-09)

Continue from the cumulative Batch 41.11 ZIP; top-level project folder remains `StudyForge/`. This batch adds a Room Android runtime regression proving that explicit Again, Hard, Good and Easy ratings from the Forgotten recovery workflow persist through the existing `recordGradedReview` transaction, FSRS scheduler and review-log table. It checks review-count increments, due-time/FSRS metadata updates, exact rating/timestamp log persistence, and cumulative lapse semantics (Again adds a lapse for a Review-state card; successful ratings do not erase historical lapse count). Production behavior, schema, migrations, backup formats and UI are unchanged. Details: `V3.2_BATCH_41_11_FORGOTTEN_RATING_PERSISTENCE.md`.

Focused Forgotten queue verifier passes 17/17; recovery context 7/7; navigation and Study UI performance source verifiers pass. Release identity, V2 source-integrity, backup schema 15 and Python compileall pass. ZIP integrity is checked in the final artifact. The new Room instrumentation regression has NOT run locally. Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, APK assembly and physical-device checks remain pending GitHub Actions; do not claim they passed.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10; do not request intermediate phone testing. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.9 Forgotten queue regression hardening (2026-12-09)

Continue from the cumulative Batch 41.9 ZIP; top-level project folder remains `StudyForge/`. This batch builds on Batch 41.8 Forgotten recovery by adding Room instrumentation regressions for saved-session filter compatibility and session limits, read-only queue snapshots across review/FSRS metadata, and stable question-ID tie-breaking when all higher-priority fields tie. The CI-wired Forgotten source verifier now checks 16 contracts. No production Kotlin, schema, migration, scheduling, backup, or UI behavior changed. Details are in `V3.2_BATCH_41_9_FORGOTTEN_QUEUE_REGRESSION_HARDENING.md` and `BUILD_BATCH41_9_VERIFICATION_REPORT.md`.

Focused checks: Forgotten verifier 16/16, navigation layout verifier, Study UI performance verifier, and Python compileall passed. The three new Room instrumentation tests have NOT run locally. No Gradle/Wrapper or Android SDK/ADB is available; GitHub Actions must compile and execute the Android suite. Do not claim Android compilation, lint, JUnit, Room instrumentation, APK assembly, emulator or device tests passed.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, retry/cancellation behavior, package/signing identity, offline-first behavior, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User defers personal testing until V3.10; do not request intermediate phone testing. Study Log routine feature development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.8 Forgotten-question recovery (2026-12-09)

Continue from the cumulative Batch 41.8 ZIP; top-level project folder remains `StudyForge/`. This batch follows the final planned Study Log closure at 41.7.44 and moves to the next V3 product gap: forgotten-question recovery. Study now offers a dedicated **Forgotten** mode selecting only `lapseCount > 0` questions, with deterministic ordering by lapse count descending, incorrect count descending, due timestamp ascending, and ID ascending. It is exposed in the mode chips and overlay menu and can be saved/restored as a named session. Opening the queue does not mutate scheduling or review history; explicit Again/Hard/Good/Easy choices use the existing FSRS path and current New/Learning/Relearning/Review state. Numerical templates remain excluded from standard review. Added unit query-contract coverage, Room regression `forgottenRecoveryQueueIncludesOnlyLapsedCardsAndPrioritizesRepeatedLapses`, and CI-wired `tools/verify_v32_forgotten_recovery_queue.py` (13 checks). Updated `verify_navigation_layout.py`.

Focused verifier passed 13/13; navigation and Study UI performance verifiers passed; host SQLite filter/order smoke passed; Python compileall, release 2.1.24, backup schema 15, V2 source integrity, V3 acceptance preparation and Study Log final-polish checks passed. Original `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Android compile/lint/JUnit/Room instrumentation/APK/emulator/TalkBack/physical-device checks were not run because JDK 17, Gradle/Wrapper, Android SDK and ADB are unavailable; GitHub Actions remains required.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal testing until V3.10; do not request intermediate phone testing. Study Log routine feature development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.44 Study Log final completion (2026-12-09)

Continue from the cumulative Batch 41.7.44 ZIP; top-level project folder remains `StudyForge/`. This is the final planned Study Log update requested by the user as the second of two comprehensive updates. It adds custom inclusive local-calendar date-range filtering (`YYYY-MM-DD`) using timezone-aware `[startOfDay(start), startOfDay(dayAfterEnd))` boundaries. Invalid, partial, impossible, reversed and out-of-supported-range dates are rejected; invalid/partial input yields no visible entries instead of silently reverting to all records. Custom ranges compose with resolution, unread, category, search, sort and visible exports; Clear custom dates, quick relative-time presets, Reset view and incident investigation handle the date state. Stale incident comparison selections are pruned and an investigation navigator closes if its recurring source incident disappears. Existing bulk-action scoping remains unchanged. Added Compose regressions `studyLogCustomDateRangeIsInclusiveComposesWithFiltersAndResets` and `studyLogInvalidCustomDateRangeDoesNotSilentlyShowUnfilteredEntries`, plus `tools/verify_v32_study_log_final_polish.py` (20 checks) wired into Android CI.

All 28 focused Study Log source verifiers passed 361/361; Python compileall, format rendering (33/33), navigation layout, release 2.1.24, backup schema 15, V2 source-integrity and V3 paging checks passed. Standalone Kotlin/JVM 1.9.0 date-range helper smoke passed 5/5 in Asia/Karachi. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. OpenJDK 21.0.12.1 and kotlinc 1.9.0 are available; JDK 17, Gradle executable/Wrapper, Android SDK and ADB unavailable. Android Kotlin/Compose compilation, lint, JUnit, instrumentation, APK, emulator, TalkBack and device checks were not run; GitHub Actions remains required.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal testing until V3.10; do not request intermediate phone testing. The requested two-update Study Log sequence is complete; do not create more routine Study Log batches unless a concrete defect is found. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.43 Study Log recurring-incident comparison (2026-12-09)

Continue from the cumulative Batch 41.7.43 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.43 adds a read-only comparison workflow for up to two recurring exact `(questionId, failureCategory)` incidents. The user can add/remove comparison selections; selecting a third replaces the oldest. The comparison reports each incident's occurrence count, resolved/unresolved counts, elapsed span from first to latest occurrence, and a deterministic persistence conclusion (higher occurrence count; duration breaks ties). Clearing comparison changes only local presentation state. Also fixed the privacy-conscious summary export to print the recurring-question-group count numerically rather than rendering the underlying Kotlin list. Added Compose regression `studyLogRecurringIncidentsCanBeComparedWithoutChangingRecords` and `tools/verify_v32_study_log_incident_comparison.py` (13 checks), wired into Android CI.

All 27 focused Study Log source verifiers passed (341/341); Python compileall and format rendering (33/33) passed. Navigation layout, release 2.1.24, backup schema 15, V2 source-integrity and V3 paging foundation checks passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. OpenJDK 21.0.12.1 is present; JDK 17, Gradle executable/Wrapper, Android SDK and ADB unavailable. Android Kotlin/Compose compilation, lint, JUnit, instrumentation, APK, emulator, TalkBack and device checks were not run; GitHub Actions remains required.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal testing of intermediate patches until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open. The user explicitly requested that all remaining Study Log functionality be completed in two updates; Batch 41.7.43 is the first. Batch 41.7.44 should be the final comprehensive Study Log polish/closure batch, then stop creating incremental Study Log batches unless a real defect is found.

---

# Current continuation directive — V3.2 Batch 41.7.42 Study Log recurring-incident investigation navigation (2026-12-09)

Continue from the cumulative Batch 41.7.42 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.42 adds an actionable investigation workflow to the recurring incident timeline. Each exact repeated `(questionId, failureCategory)` group has an **Investigate latest** action; selecting it clears only presentation filters/search/sort that could hide related records, then opens a local Previous/Next navigator across all matching occurrences in chronological order. The selected record is scrolled into view and highlighted; the position indicator identifies the latest occurrence; Close exits navigation. Timeline groups now retain occurrence IDs as stable navigation targets. No Room mutation, read/resolved state change, retry, persistence, FSRS or scheduling change. Added Compose regression `studyLogInvestigationNavigationOpensLatestAndMovesAcrossRelatedRecords`, extended the timeline regression to assert stable occurrence IDs, and added `tools/verify_v32_study_log_investigation_navigation.py` (15 checks) wired into Android CI. Updated the existing timeline and sort verifiers. Details: `V3.2_BATCH_41_7_42_STUDY_LOG_INVESTIGATION_NAVIGATION.md`.

All 26 focused Study Log source verifiers passed (328/328); Python compileall and format rendering (33/33) passed. Navigation layout, release 2.1.24, backup schema 15, V2 source-integrity and V3 paging foundation checks passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Environment recheck: OpenJDK 21.0.12.1 present; JDK 17, Gradle executable/Wrapper, Android SDK and ADB unavailable. Android Kotlin/Compose compilation, lint, JUnit, instrumentation, APK, emulator, TalkBack and device checks were not run; GitHub Actions remains required. The previous Android toolchain bootstrap attempt timed out during Debian APT repository refresh; no repeated large download was attempted.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal testing of intermediate patches until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.41 Study Log recurring incident investigation timeline (2026-12-09)

Continue from the cumulative Batch 41.7.41 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.41 adds a read-only **Recurring incident timeline** inside the expanded Study Log Failure insights panel. It groups exact `(questionId, failureCategory)` pairs with at least two records and shows total occurrences, first/latest timestamps, resolved/unresolved counts and the latest three event timestamps in chronological order. Up to five groups are shown in deterministic latest-time/count/question/category order. The helper reads all in-memory logs independent of active list filters and does not mutate records or persist state. Existing recurring-pattern summaries and diagnostics exports remain unchanged. Added Compose regression `studyLogInvestigationTimelinePreservesChronologyAndResolutionCounts` and `tools/verify_v32_study_log_investigation_timeline.py` (16 checks), wired into Android CI. Updated the existing Study Log sort verifier for the additional stable chronological event ordering. Details: `V3.2_BATCH_41_7_41_STUDY_LOG_INVESTIGATION_TIMELINE.md`.

All 25 focused Study Log source verifiers passed (311/311 checks); Python compileall and format rendering (33/33) passed. Navigation, release 2.1.24, backup schema 15, V2 source integrity and V3 paging checks passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. The documented Android toolchain bootstrap was attempted with the official command-line-tools URL but timed out after 90 seconds during `apt-get update` while Debian repositories repeatedly returned `Ign`. OpenJDK 21.0.12.1 is installed; JDK 17, Gradle executable/Wrapper, Android SDK and ADB remain unavailable. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run; GitHub Actions remains required.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal testing of intermediate patches until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.40 Study Log recurring-pattern summary export (2026-12-09)

Continue from the cumulative Batch 41.7.40 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.40 extends the privacy-conscious Copy summary export using the current visible Study Log entries. It adds a count of recurring exact `(questionId, failureCategory)` pairs (two or more occurrences), plus a count and deterministic aggregate rows for failure categories with at least two visible occurrences. Empty summaries explicitly report zero for both recurrence aggregates. Category labels/counts remain shareable; question IDs, prompts, messages, course labels and pair identities remain omitted. Existing full diagnostics export is unchanged. Extended Compose regression `studyLogCopiesAggregateSummaryWithoutQuestionContentOrIdentifiers` and `tools/verify_v32_study_log_summary_export.py` (19 checks, still wired into Android CI). Details: `V3.2_BATCH_41_7_40_STUDY_LOG_RECURRING_SUMMARY_EXPORT.md`.

Run all focused Study Log source verifiers and `python3 -m compileall -q tools`; record exact totals in the build report. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, retry behavior, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Android compilation/lint/JUnit/instrumentation/APK/emulator/TalkBack/device checks are not locally verified because Gradle/Wrapper, Android SDK and ADB are unavailable; GitHub Actions is required. User defers personal intermediate-patch testing until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.39 Study Log recurring failure patterns (2026-12-09)

Continue from the cumulative Batch 41.7.39 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.39 extends the existing collapsed-by-default Study Log Failure insights panel with recurring patterns grouped by the exact `(questionId, failureCategory)` pair. Only pairs with at least two occurrences are shown; results are deterministically ordered by descending count, latest occurrence, question ID and category, and up to five rows show category, count, short question ID and latest timestamp. This is distinct from the existing question-level recurring summary and category-level trends. Aggregation uses all in-memory logs independent of active list filters and does not mutate records or persist state. Added Compose regression `studyLogRecurringFailurePatternsGroupByQuestionAndCategory` and `tools/verify_v32_study_log_recurring_patterns.py` (15 checks), wired into Android CI. Details: `V3.2_BATCH_41_7_39_STUDY_LOG_RECURRING_PATTERNS.md`.

All 24 focused Study Log source verifiers passed (291/291 checks); Python compileall passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Environment inspection found OpenJDK 21.0.12.1, but no JDK 17, Gradle executable, Gradle Wrapper, Android SDK or ADB. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally; GitHub Actions must compile and execute the new Compose regression and full connected suite. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal testing of intermediate patches until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.38 Study Log category comparisons and recurring-category alerts (2026-12-09)

Continue from the cumulative Batch 41.7.38 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.38 extends the existing Study Log Failure insights with per-category comparisons between the current and preceding seven-day UTC periods. It displays current/previous counts and deltas for up to three deterministic categories, including categories present only in the previous period. It adds aggregate recurring-category alerts for categories with at least two current-period failures, labeled increasing/decreasing/unchanged. Existing question-level recurring insights, filters, exports and collapsed-by-default behavior remain. All trend data is presentation-only, based on the full in-memory log set independent of active list filters, and does not mutate records or persist state. Added Compose coverage for a stable overall total with a rising category, a stable category and a previous-period-only category; added `tools/verify_v32_study_log_category_trends.py` (15 checks) and wired it into Android CI. Updated the prior trend verifier for the expanded fixture. Details: `V3.2_BATCH_41_7_38_STUDY_LOG_CATEGORY_TRENDS.md`.

All 23 focused Study Log source verifiers passed (276/276 checks); Python compileall and format rendering (33/33) passed. Navigation, release metadata, backup schema, V3 paging and V2 source-integrity checks passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally because Gradle/Wrapper and Android SDK/ADB are unavailable; GitHub Actions must compile and execute the Compose regression and full connected suite. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal testing of intermediate patches until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.37 Study Log failure trends (2026-12-09)

Continue from the cumulative Batch 41.7.37 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.37 adds aggregate daily failure counts for the last seven UTC days, comparison of the current seven-day period with the preceding seven-day period, an increasing/decreasing/unchanged indicator, and up to three deterministic recent failure-category counts inside the existing collapsed-by-default Failure insights panel. Future-dated entries are excluded. Trends use all in-memory Study Log records independent of the active list filters and do not expose question identifiers, prompts or messages. The helper is presentation-only and does not mutate records or persist trend state. Added Compose regression `studyLogFailureTrendsCompareSevenDayPeriodsAndShowCategoryCounts` and `tools/verify_v32_study_log_trends.py` (14 checks), wired into Android CI. Details: `V3.2_BATCH_41_7_37_STUDY_LOG_FAILURE_TRENDS.md`. All 22 focused Study Log source verifiers passed (150/150 checks); Python compileall, format rendering (33/33), navigation, release metadata, backup schema, V3 paging and source-integrity checks passed.

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally because Gradle/Wrapper and Android SDK/ADB are unavailable; GitHub Actions must compile and execute the new Compose regression and full connected suite. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User defers personal testing of intermediate patches until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.36 Study Log privacy-conscious summary export (2026-12-09)

Continue from the cumulative Batch 41.7.36 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.36 adds a `Copy summary` clipboard action beside the existing full diagnostics export. It summarizes the current `visibleLogs` set, including entry count, earliest/latest occurrence timestamps, read/unread and resolved/unresolved totals, deterministic category frequencies, and count of recurring question groups (2+ records). It omits question IDs, prompts, failure messages, subject names and chapter names from exported text; IDs are used only transiently to count recurring groups. The existing full diagnostics export remains available. Empty input is explicitly handled. Added Compose regression `studyLogCopiesAggregateSummaryWithoutQuestionContentOrIdentifiers` and `tools/verify_v32_study_log_summary_export.py` (15 checks), wired into Android CI. Updated the bulk-export verifier for the clearer full-diagnostics accessibility label. Details: `V3.2_BATCH_41_7_36_STUDY_LOG_SUMMARY_EXPORT.md`.

All 21 focused Study Log source verifiers passed; `python3 -m compileall -q tools` passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally because Gradle/Wrapper and Android SDK/ADB are unavailable; GitHub Actions must compile and execute the new Compose regression and full connected suite. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and original plan checksum. User defers personal testing of intermediate patches until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.35 Study Log failure insights (2026-12-09)

Continue from the cumulative Batch 41.7.35 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.35 adds a collapsed-by-default, presentation-only Study Log Failure insights panel. It reports failure counts by category and recurring question IDs (two or more records), ordered by descending frequency with deterministic tie-breaking. It shows up to four categories and five recurring questions, including short prompt/category context. Insights use the complete in-memory log list and do not alter the active visible-list filters. Added Compose regression `studyLogFailureInsightsShowCategoryFrequencyAndRecurringQuestionsWithoutMutatingLogs` and `tools/verify_v32_study_log_failure_insights.py` (14 checks), wired into Android CI. No persistence, schema, retry, read/resolved, FSRS, scheduling or question-rendering behavior changed. Details: `V3.2_BATCH_41_7_35_STUDY_LOG_FAILURE_INSIGHTS.md`.

Android compilation and instrumentation were not run locally because Gradle/Wrapper and Android SDK/ADB are unavailable; GitHub Actions must compile and execute the new Compose regression and full connected suite. Run all lightweight source verifiers and Python compileall before handoff. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User defers personal testing of intermediate patches until V3.10; do not request intermediate phone testing. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.34 Study Log time-range filter (2026-12-09)

Continue from the cumulative Batch 41.7.34 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.34 adds a presentation-only Study Log time-range filter: All time (default), last 24 hours, last 7 days and last 30 days. Presets display matching record counts and use `occurredAt`; bounded ranges exclude future-dated entries. Time filtering composes with resolution, unread-only, failure-category and search filters; sorting remains the final presentation step. Reset view restores All time. Added a dedicated empty state, stable test tags, Compose regression `studyLogTimeRangeFilterComposesWithCategoryAndSearchAndCanBeReset`, and `tools/verify_v32_study_log_time_range.py` (15 checks) wired into Android CI. Existing search, unread, category and reset verifiers were aligned with the new filter stage. Details: `V3.2_BATCH_41_7_34_STUDY_LOG_TIME_RANGE_FILTER.md`.

All 19 focused Study Log source verifiers passed (218/218 checks); `python3 -m compileall -q tools` passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. App remains 2.1.24/code 28, Room 17, backup schema 15. No Gradle executable/wrapper or Android SDK/ADB is available. Android compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and device checks were not run; GitHub Actions must compile and execute the new Compose regression and full connected suite.

The user defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Preserve migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and the original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.33 Study Log failure-category filter (2026-12-09)

Continue from the cumulative Batch 41.7.33 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.33 adds a presentation-only failure-category filter to Study Log. Category chips are derived from current records, display counts, include All categories, toggle off when selected again, and compose with resolution/unread/search/sort. The selection participates in Reset view; category empty-state guidance and stable test tags are included. Added Compose regression `studyLogFailureCategoryFilterComposesWithSearchAndCanBeReset` and `tools/verify_v32_study_log_category_filter.py` (15 checks), wired into Android CI. Existing search and unread verifiers were updated for the additional category-filter stage. No persistence, schema, retry, FSRS, scheduling or question-rendering behavior changed. Details: `V3.2_BATCH_41_7_33_STUDY_LOG_FAILURE_CATEGORY_FILTER.md`.

All 18 focused Study Log source verifiers passed (202/202 checks); `python3 -m compileall -q tools` passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. App remains 2.1.24/code 28, Room 17, backup schema 15. OpenJDK 21.0.12.1 is present; JDK 17, Gradle/Wrapper, Android SDK and ADB are unavailable. Android compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and device checks were not run. GitHub Actions must compile and execute the Compose regression and full connected suite.

The user defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Preserve all V3 invariants and the original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.32 Study Log expand/collapse visible details (2026-12-09)

Continue from the cumulative Batch 41.7.32 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.32 adds `Expand visible details` / `Collapse visible details` to the Study Log bulk-action row. Expansion state is tracked by stable log ID. Bulk expansion applies only to current `visibleLogs`; bulk collapse removes only currently visible IDs, preserving expansion state for entries hidden by search/filter. Per-entry Show/Hide details remains available. Added count-aware accessibility semantics, stable test tag, Compose regression `studyLogCanExpandAndCollapseOnlyCurrentlyVisibleDetails`, and `verify_v32_study_log_expand_visible_details.py` (11 checks) wired into Android CI. The existing expandable-details verifier was updated for the ID-set state model. Details: `V3.2_BATCH_41_7_32_STUDY_LOG_EXPAND_VISIBLE_DETAILS.md`.

All 17 focused Study Log source verifiers passed (189 checks total); `python3 -m compileall -q tools` passed. Original `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. GitHub Actions must compile the UI/test changes and execute the new Compose regression plus the full connected suite.

The user explicitly defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Continue cumulative batches and lightweight source verification, then arrange consolidated V3.10 acceptance. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.31 Study Log reopen resolved entries (2026-12-09)

Continue from the cumulative Batch 41.7.31 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.31 adds a per-entry `Reopen` action for resolved Study Log records and a conditional `Reopen visible (n)` action for a narrowed search/filter result. Bulk reopening sends only resolved IDs from `visibleLogs`; per-entry reopening targets only that row. The Room query sets only `isResolved = 0`, preserving `isRead`; it does not retry, delete diagnostics, alter review history or touch FSRS/scheduling. Added count-aware accessibility semantics, stable tags, Compose regression `studyLogCanReopenResolvedEntriesWithoutChangingReadStateOrOtherEntries`, and `verify_v32_study_log_reopen_resolved.py` (12 checks) wired into Android CI. Updated the existing retry/accessibility verifier to require both resolve and reopen labels. Details: `V3.2_BATCH_41_7_31_STUDY_LOG_REOPEN_RESOLVED.md`.

All 16 focused Study Log source verifiers passed, including the new 12-check verifier and updated retry/accessibility verifier; `python3 -m compileall -q tools` passed. The new verifier and Compose test are source-added but the Compose test has not run locally. Original `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. OpenJDK 21 is present; no Gradle executable/wrapper or ADB is available. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. GitHub Actions must compile the DAO/UI changes and execute the new Compose regression plus the full connected suite.

The user explicitly defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Continue cumulative batches and lightweight source verification, then arrange consolidated V3.10 acceptance. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.30 Study Log reset view (2026-12-09)

Continue from the cumulative Batch 41.7.30 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.30 adds a semantic `Showing n of total entries` count and a conditional `Reset view` action. Reset clears search, restores the All resolution filter, disables unread-only mode and restores newest-first sorting. It only changes local presentation state and does not mutate read/resolved records or invoke retry/cleanup. A Compose regression covers reset behavior and record-state preservation; `verify_v32_study_log_reset_view.py` (14 checks) is wired into Android CI. Details: `V3.2_BATCH_41_7_30_STUDY_LOG_RESET_VIEW.md`.

All 15 Study Log source verifiers passed **166/166 checks**; `python3 -m compileall -q tools` passed. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and physical-device checks were not run locally. The Compose test awaits GitHub Actions execution. See `BUILD_BATCH41_7_30_STATIC_CHECKS.log`.

The user explicitly defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original plan checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.29 Study Log mark-visible-resolved action (2026-12-09)

Continue from the cumulative Batch 41.7.29 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.29 adds `Mark visible resolved (n)` when the active Study Log search/filter result is a narrowed subset containing unresolved records. It sends only unresolved IDs from `visibleLogs` through the existing `onMarkResolved` callback, protecting already-resolved matches and unresolved records filtered out of the current result. The bulk-action row is horizontally scrollable to preserve narrow-screen access. Added count-aware accessibility semantics, a Compose regression, and `verify_v32_study_log_mark_visible_resolved.py` (11 checks) wired into Android CI.

All 14 Study Log source verifiers passed 152/152; Study Failure Log architecture passed 13/13; format-rendering source checks passed 33/33. Release 2.1.24, backup schema 15, V2 source integrity and V3 static acceptance-preparation verifiers passed; `python3 -m compileall -q tools` exited 0. Original `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

Toolchain bootstrap was attempted and stopped because JDK 17 is missing and this process is non-root; OpenJDK 21 is present, but no Gradle wrapper/global Gradle, Android SDK or ADB is available. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and device checks were not run locally. GitHub Actions must execute the new Compose regression and full connected suite.

The user explicitly defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Continue cumulative batches and lightweight source verification, then arrange consolidated V3.10 acceptance. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.28 Study Log mark-visible-unread action (2026-12-09)

Continue from the cumulative Batch 41.7.28 ZIP; top-level project folder remains `StudyForge/`. Batch 41.7.28 adds `Mark visible unread (n)` when the active Study Log search/filter result is a narrowed subset containing read records. It marks only read IDs from `visibleLogs` through the existing Room-backed `onMarkUnread` callback. It composes with search and resolution filters; Unread filtering naturally excludes read entries. Existing per-entry and global read actions remain unchanged. Added count-aware accessibility semantics, a Compose regression protecting already-unread and filtered-out entries, and `verify_v32_study_log_mark_visible_unread.py` (10 checks) wired into Android CI.

Focused source checks passed 187/187 across 15 scripts; release 2.1.24, backup schema 15, V2 source integrity and V3 static acceptance-preparation verifiers passed; Python compileall passed. Original `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. OpenJDK 21.0.12.1 is present; no executable Gradle wrapper, global Gradle or ADB is available. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and device checks were not run locally. GitHub Actions must execute the new Compose regression and full connected suite.

The user explicitly defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Continue cumulative batches and lightweight source verification, then arrange consolidated V3.10 acceptance. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.27 Study Log mark-visible-read action (2026-12-08)

Continue from the cumulative Batch 41.7.27 ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing. Batch 41.7.27 adds `Mark visible read (n)` when the active Study Log search/filter result is a narrowed subset and contains unread records. The action marks only unread records from `visibleLogs`, so it composes with All/Open/Resolved, Unread, and search. The existing global `Mark all read` remains unchanged. Added count-aware accessibility semantics, a Compose regression covering search + Resolved filtering (including protection of already-read and hidden unread entries), and `verify_v32_study_log_mark_visible_read.py` (10 checks) wired into Android CI.

Study Log focused source verifiers passed 141/141 across 13 scripts; Study Failure Log architecture passed 13/13; format-rendering source checks passed 33/33; release, backup-schema, migration, source-integrity and V3 acceptance-preparation verifiers passed; Python compileall passed. Original `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack and device checks were not run locally. GitHub Actions must compile and execute `studyLogMarkVisibleReadRespectsSearchAndResolutionFilters` and the full connected suite.

The user explicitly defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Continue cumulative batches and lightweight source verification, then arrange consolidated V3.10 acceptance. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.26 Study Log mark-unread action (2026-12-08)

Continue from the cumulative Batch 41.7.26 ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing. Batch 41.7.26 adds per-entry read-state reversal: read entries expose `Mark unread`, unread entries expose `Mark read`, with question-specific accessibility descriptions. The new `onMarkUnread` callback is connected to a Room DAO update setting only the selected row's `isRead = 0`. No Room schema/migration, backup, resolution, retry, review history or FSRS behavior changes. Added a Compose regression for both transitions (including resolved/unread independence) and `verify_v32_study_log_mark_unread.py` (10 checks) wired into Android CI.

Study Log focused source verifiers passed 131/131 across 12 scripts; Python compileall passed; original `StudyForge_Plan.txt` checksum remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator and device checks were not run locally. GitHub Actions must compile and execute `studyLogCanMarkReadEntriesUnreadAndUnreadEntriesRead` and the full connected suite.

The user explicitly defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Continue cumulative batches and lightweight source verification, then arrange consolidated V3.10 acceptance. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.25 Study Log filtered bulk diagnostics export (2026-12-08)

Continue from the cumulative Batch 41.7.25 ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

Batch 41.7.25 adds `Copy visible (n)` to Study Log. It exports the exact `visibleLogs` list after resolution, unread, search and chronological sorting filters, with a count header, entry separators and the full existing per-entry diagnostic payload. The action is hidden when there are no visible results and exposes count-aware accessibility text. A Compose instrumentation regression searches for one record, copies the current result and verifies a filtered-out record is excluded. `verify_v32_study_log_bulk_export.py` (11 checks) is wired into Android CI.

Focused source checks passed 185/185 across thirteen count-bearing verifiers; release 2.1.24 and backup schema 15 checks passed; Python compileall passed. The original `StudyForge_Plan.txt` checksum remains unchanged. Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator and device checks were not run locally; the environment lacks a Gradle wrapper/executable and Android SDK/ADB. GitHub Actions must compile and execute `studyLogCopiesOnlyCurrentlyVisibleFilteredDiagnostics` and the full connected suite.

The user explicitly defers personal testing of intermediate patches until V3.10. Do not ask for intermediate installation/testing. Continue cumulative batches and lightweight source verification, then arrange consolidated V3.10 acceptance. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.24 Study Log copy diagnostics (2026-12-08)

Continue from the cumulative Batch 41.7.24 ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

Batch 41.7.24 adds a `Copy details` action inside expanded Study Log entries. It copies a structured plain-text diagnostic payload to the Android clipboard: full question ID/type, subject, chapter, failure category, occurrence time, duration, read/resolved state, full prompt and full failure message. The action has a question-specific accessibility description. A Compose instrumentation regression verifies actual clipboard contents, and `verify_v32_study_log_copy_diagnostics.py` is wired into the Android workflow.

Focused source checks: copy diagnostics 10/10; expandable details 10/10; mark-all-read 10/10; sorting 10/10; unread filter 9/9; search 13/13; resolution filters 13/13; clear confirmation 14/14; retry accessibility 11/11; Failure Log 13/13; Study loading 28/28; format rendering 33/33 (174/174 total). Release 2.1.24 and backup schema 15 verifiers passed; Python compileall passed. The new clipboard Compose test has not been executed locally and must pass in GitHub Actions.

The user explicitly defers personal testing of intermediate patches until all V3 patches are complete. Do not ask them to install/test each patch; continue implementation and lightweight source verification, then arrange consolidated V3.10 acceptance. Android compilation/instrumentation remains for CI and milestone checkpoints.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.23 Study Log expandable diagnostics (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing. Batch 41.7.23 adds per-entry Show/Hide details controls in Study Log. Expanded diagnostics show the full prompt, full failure message, full question ID and failure category; expansion state is isolated by stable log ID and accessible state semantics are exposed. A Compose regression and CI-wired `verify_v32_study_log_expand_details.py` are included.

The user defers personal testing of intermediate patches until V3.10 acceptance. Do not request intermediate installation/testing. Continue cumulative batches and lightweight source verification; use planned heavy checkpoints. Android compilation/instrumentation remains for CI and milestone checkpoints.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.22 Study Log mark-all-read (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing. Batch 41.7.22 adds a conditional `Mark all read` header action using the existing per-record `onMarkRead` callback, targeting only unread records. It does not alter resolution/retry state or persistence semantics. A Compose regression covers read/unread and open/resolved combinations; `verify_v32_study_log_mark_all_read.py` (10 checks) is wired into Android CI. Focused static checks passed: mark-all-read 10/10, sort 10/10, unread 9/9, search 13/13, resolution filters 13/13, cleanup confirmation 14/14 and retry accessibility 11/11. Python compileall passed. Android Gradle/Compose compilation, lint, JUnit, instrumentation, APK, emulator and device checks remain for CI/checkpoints. User defers personal testing until V3.10; do not request intermediate installation/testing.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.21 Study Log chronological sorting (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing. Batch 41.7.21 adds newest-first default and oldest-first Study Log sorting, applied after resolution/unread/search filters with deterministic ID tie-breaking. A Compose position-order regression and `verify_v32_study_log_sort.py` are included and the verifier is wired into Android CI. Existing unread/search verifiers were updated for the intermediate `searchedLogs` stage. Focused source checks passed 144/144; Python compileall passed. Android build/instrumentation remains for CI. The user defers personal testing until V3.10; do not ask for intermediate installation/testing. Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.20 Study Log unread filter (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

Batch 41.7.20 adds an `Unread (n)` presentation-only filter derived from the existing `isRead` field. It composes with the All/Open/Resolved filter and case-insensitive search; it does not mutate Room read/resolved state or alter retry behavior. The empty state explains how to include read entries again. A Compose regression covers unread/read visibility and composition with resolution/search. `verify_v32_study_log_unread_filter.py` is wired into Android CI, and the existing search verifier now checks the extended composition order.

Focused static checks passed 134/134 across unread filter, search, resolution filters, cleanup confirmation, retry accessibility, Study loading, Failure Log architecture and all-format renderer/loading; `python3 -m compileall -q tools` passed. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK, emulator, TalkBack and device tests were not run locally. GitHub Actions must compile and execute the new Compose regression. The user defers personal testing of intermediate patches until V3.10 acceptance.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation and the original plan checksum. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.19 Study Log search (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

Batch 41.7.19 adds case-insensitive Study Log search across question ID, prompt, question type, subject, chapter, failure category and message. Search composes with All/Open/Resolved filters, has a clear action and a dedicated no-match state. Compose regressions cover metadata matching, filter composition, no-match feedback and clearing search. `verify_v32_study_log_search.py` is wired into the Android workflow.

The user explicitly defers personal testing of intermediate patches until all V3 patches are complete. Do not ask them to install/test each patch; continue implementation and lightweight source verification, then arrange consolidated V3.10 acceptance. Android compilation/instrumentation remains for CI and milestone checkpoints.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.18 Study Log resolution filters (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

Batch 41.7.18 adds presentation-only All/Open/Resolved filters to Study Log, with counts and a category-specific empty state. Filter switching does not mutate Room data or read/resolved state. Compose regressions cover filter switching and the empty Open state; `verify_v32_study_log_filters.py` is wired into the Android workflow.

The user has explicitly requested to defer personal testing of intermediate patches until all V3 patches are complete. Do not ask them to install/test each patch; continue implementation and lightweight source verification, then arrange consolidated V3.10 acceptance testing. Android compilation/instrumentation remains for CI and milestone checkpoints.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.17 Study Log cleanup confirmation regressions (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

Batch 41.7.17 adds two Compose instrumentation regressions to the existing `StudyQuestionFormatRenderingTest`: Cancel verifies singular resolved-count wording, unresolved-entry retention wording, and zero cleanup callback calls; Confirm verifies plural count wording, exactly one cleanup callback call, and continued visibility of unresolved entries. Production code and DAO behavior are unchanged. The existing GitHub Actions `connectedDebugAndroidTest` step executes this test class.

Focused checks: Study Log cleanup confirmation 14/14, retry accessibility 11/11, Study loading 28/28, Failure Log architecture 13/13, format rendering 33/33 (99/99 total); Python compileall passed. Android compile, lint, JUnit, Room/Compose instrumentation, APK assembly and device/TalkBack checks were not run locally. GitHub Actions must compile and execute the new Compose tests. The user has already tested all question formats on device; do not repeat that broad smoke test absent a new regression.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.16 Study Log cleanup confirmation (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

Batch 41.7.16 makes the Study Log's `Clear resolved` operation safer: the action is hidden when no resolved records exist, and a confirmation dialog reports the number of resolved records, states unresolved entries will be kept, and offers Cancel / Delete resolved. Only confirmation invokes the existing DAO cleanup, whose SQL remains restricted to `isResolved = 1`. No schema, migration, FSRS, scheduling, retry, or question-rendering behavior changed.

Focused source checks: clear confirmation 8/8; retry accessibility 11/11; Study loading 28/28; Failure Log architecture 13/13; format rendering 33/33 (93/93 total). Python compileall passed. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, TalkBack and device checks were not run locally; GitHub Actions is required. The user has already tested all question formats on device; do not repeat that broad smoke test absent a new regression.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.15 Study Log action semantics (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

Batch 41.7.15 extends Study Log accessibility: Retry and Mark resolved actions now expose question-specific accessibility labels, and each failure entry exposes an explicit resolved/unresolved semantic state. Visible button labels, callbacks, mark-read behavior and selected-question-only retry flow are unchanged. The existing accessibility verifier has been extended.

The user reports the app is installed and all question formats have been tested; do not repeat all-format device testing absent a new regression. The Android toolchain bootstrap was attempted using the documented script and official command-line-tools URL, but timed out after 60 seconds during `apt-get update` (Debian repository requests returned `Ign`). JDK 21 is present; JDK 17, Gradle, Android SDK and ADB remain unavailable; `/dev/kvm` is absent. Android compile, lint, JUnit, Room/Compose instrumentation, APK assembly and TalkBack/device checks were not run. Require GitHub Actions for Android validation.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.14 Study Log retry accessibility (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

The user reports the app is installed and all question formats have been tested. Do not repeat full-format physical-device smoke testing absent a new regression. Batch 41.7.14 improves accessibility of the existing Study Log retry recovery: the Study Log screen title and each question title are semantic headings, while Study queue loading and retry/load errors are polite live regions. The visible Retry / Retry this question and Mark resolved actions and the selected-question-only retry flow are unchanged.

Lightweight checks: new Study Log retry accessibility verifier 8/8; Study loading 28/28; Study Failure Log 13/13; format rendering 33/33; Python compileall passed. The verifier is wired into `.github/workflows/android-apk.yml`. No Android Gradle/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly or TalkBack/device verification was run locally; Gradle/Wrapper and Android SDK/ADB are unavailable. GitHub Actions must compile and run the new verifier and connected tests.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.13 Study Log database-exception retry recovery (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

The user confirmed Batch 41.7.11 Actions succeeded and tested all question formats on the installed app. Batch 41.7.12 added retry recovery for an empty/missing question result. Batch 41.7.13 adds a Compose instrumentation regression for the distinct case where the one-question Study Log hydration throws a database/read exception. The test asserts the error remains visible, the retry ID is retained, Retry this question reloads only that same ID, and a second successful read opens the question and consumes the retry request. No production code changed.

Lightweight checks: Study loading verifier 28/28, Study Failure Log verifier 13/13, format-rendering verifier 33/33, and Python compileall passed. Android Compose test compilation/execution, Android lint, JUnit, Room instrumentation and APK assembly were not run locally because Gradle/Wrapper and Android SDK/ADB are unavailable. Push the ZIP and require GitHub Actions to compile and execute the new test. No need to repeat all-format physical-device testing absent a new regression.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, migrations, FSRS/scheduling, 3,000 ms required-payload timeout, package/signing identity, offline-first behavior, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 41.7.12 Study Log retry failure recovery (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

## User/device and CI status

The user reports the previous Batch 41.7.11 Actions run succeeded and that the installed app has been tested across all question formats. Treat the format device smoke pass as complete; do not ask the user to repeat every format without a new regression. The user's success confirmation closes the previously pending Batch 41.7.10 timeout/Room/connected-suite acceptance gate for that run.

## Batch 41.7.12 change

A failed or empty Study Log one-question retry previously consumed `retryQuestionId` and left the user at the generic empty-queue state with no useful recovery path. The retry flow now surfaces the bounded-load error or a clear missing-question message, retains the requested ID, and shows `Retry this question`. That action repeats the bounded load for the same ID. `onRetryQuestionConsumed` is called only after a question is successfully hydrated. A Compose regression exercises first-attempt failure followed by successful retry and checks that only the requested question is loaded.

The 3,000 ms production required-payload timeout, 2,500 ms duration assertion, automatic skip, persistent Log, no-review/no-FSRS-update behavior, and full-width overlay navigation are unchanged.

## Verification status

Focused source checks passed: Study loading 27/27, bounded-load contract 11/11, Study Failure Log 13/13, and format-rendering 33/33 (84/84 total). `python3 -m compileall -q tools` passed. The original plan checksum and app version 2.1.24/code 28 remain unchanged. The new Compose instrumentation test must compile and pass in GitHub Actions. This environment has no Gradle wrapper/executable or Android SDK/ADB; do not claim Android compilation or runtime success from static checks.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, all prior migrations, FSRS/scheduling, signing/package identity, offline-first behavior, overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.11 bounded-load contract hardening (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`.
Read `TOOLING.md` and `TESTING_STRATEGY.md` before continuing.

## User/device status

The user reports that the app is installed and all question formats have been
tested on device. Treat format-rendering/device smoke coverage as completed for
the user's current acceptance pass; do not ask them to repeat every format unless
a new regression warrants it. This does not by itself prove the timed-out
Derivation path, Room migration tests or the full connected suite passed.

## Latest source update

Batch 41.7.10 isolated the `BoundedLoad` timeout timer from the Compose caller
by wrapping the bounded operation in `withContext(Dispatchers.IO)`. The production
required-payload deadline remains 3,000 ms and the instrumentation test retains
its `durationMillis >= 2,500L` assertion.

Batch 41.7.11 adds unit-test source coverage for timeout cancellation cleanup,
ordinary exception mapping, blank-message fallback and rejection of non-positive
timeout values. It adds `tools/verify_bounded_load_contract.py` to the existing
CI static-verification phase. No production behavior changed.

## Verification and limitations

Run `python3 tools/verify_bounded_load_contract.py` and the existing focused
Study renderer/loading/Failure Log verifiers. These are source checks, not Android
JUnit or runtime evidence. No Gradle/emulator tests were run for Batch 41.7.11.

The prior Batch 41.7.10 handoff still requires GitHub Actions to pass
`StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout`,
all 16 Room runtime tests and the complete connected suite. Do not weaken the
3-second production timeout or the 2,500 ms duration assertion. Inspect fresh
XML/logcat if the test fails again.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, all prior migrations,
FSRS/scheduling, signing/package identity, offline-first behavior, overlay
navigation and original `StudyForge_Plan.txt` SHA-256
`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.10 timeout clock isolation (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`.
Read this directive, `TOOLING.md`, and `TESTING_STRATEGY.md` before continuing.

## Latest connected-test evidence and diagnosis

The user's Batch 41.7.9 connected-test rerun still failed only at
`StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout`.
The `TIMEOUT` category assertion passed, but `durationMillis >= 2,500 ms` failed.
Batch 41.7.9 had moved the injected delay to `Dispatchers.Default` and changed
elapsed measurement to `SystemClock.elapsedRealtime()`, but the shared
`BoundedLoad.run` still created `withTimeoutOrNull` in the caller's context.
That left the timeout timer potentially coupled to the Compose caller/frame
dispatcher while the injected delay used a real background dispatcher.

## Batch 41.7.10 correction

- `BoundedLoad.run` now wraps the bounded operation in `withContext(Dispatchers.IO)`
  before creating `withTimeoutOrNull`. The timeout timer and payload read therefore
  use the IO dispatcher rather than inheriting the Compose caller dispatcher.
- The instrumentation test uses a plain cancellable five-second `delay`; the
  shared production helper supplies the IO dispatcher boundary.
- Parent cancellation remains propagated; exceptions remain visible failures.
- Study content and Multipart duration measurement still uses monotonic
  `SystemClock.elapsedRealtime()`.
- The production deadline remains **3,000 ms** and the instrumentation assertion
  remains `durationMillis >= 2,500L`. Do not weaken either value.

## Verification and limitations

- Renderer verifier 33/33; Study loading verifier 22/22; Study Failure Log verifier
  13/13; Python compileall exit 0. The original plan SHA-256 remains
  `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Gradle executable, wrapper, Android SDK and ADB are absent in this environment.
  Android compile, lint, JUnit, Room instrumentation, connected emulator tests,
  APK assembly and physical-device tests were not run.
- Details: `V3.2_BATCH_41_7_10_TIMEOUT_CLOCK_ISOLATION.md`.

## Next acceptance action

Push this ZIP and rerun GitHub Actions. Require
`requiredDerivationTimeoutIsLoggedAsTimeout`, all 16 Room runtime tests, and the
complete connected suite to pass. Then perform separate physical-device
acceptance. Do not increase the 3-second timeout or redesign the Study screen.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, all prior migrations,
FSRS/scheduling, signing/package identity, offline-first behavior, overlay
navigation and original `StudyForge_Plan.txt` SHA-256
`8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.7.9 timeout duration reliability (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read this directive, `TOOLING.md`, and `TESTING_STRATEGY.md` before continuing.

## Latest connected-test evidence

The supplied Batch 41.7.8 Android connected-test report contains 37 tests: 36 passed and one failed. The sole failure is `StudyQuestionFormatRenderingTest.requiredDerivationTimeoutIsLoggedAsTimeout` at line 191. The `TIMEOUT` failure-category assertion passed; the elapsed-duration assertion `durationMillis >= 2,500 ms` failed.

## Batch 41.7.9 source correction

- The Derivation timeout test now runs its injected five-second cancellable delay on `Dispatchers.Default`, rather than inheriting the Compose/UI-thread coroutine context.
- Study rich-content and Multipart elapsed-duration measurement now uses monotonic `android.os.SystemClock.elapsedRealtime()` rather than wall-clock `System.currentTimeMillis()`.
- The test still asserts both `TIMEOUT` classification and a minimum recorded duration. Do not weaken or delete this assertion.
- The production timeout remains exactly **3,000 ms**. Automatic skip, persistent Log, one-question retry, source question retention, and no-review/no-FSRS-update behavior remain unchanged.
- No Room/backup schema, app version, package/signing identity, or scheduling changes.

## Verification and limitations

- Renderer verifier 32/32; Study loading verifier 22/22; Study Failure Log verifier 13/13; `python3 -m compileall -q tools` exit 0.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- Java/Javac 21.0.12.1 are present. Gradle executable, Gradle wrapper, Android SDK and ADB are absent; `/dev/kvm` is absent. A 60-second bootstrap attempt timed out during Debian APT repository refresh.
- Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected emulator tests, APK assembly and physical-device checks were not run. Static verifier success is not Android runtime acceptance.

## Next acceptance action

Push this ZIP and rerun GitHub Actions. Require the timeout test and the full connected suite to pass. If it fails again, inspect the new XML and logcat before changing the implementation. Do not increase the 3-second timeout or redesign the Study screen.

Details: `V3.2_BATCH_41_7_9_TIMEOUT_DURATION_FIX.md`; report: `BUILD_BATCH41_7_9_VERIFICATION_REPORT.md`.

---

# Current continuation directive — V3.2 Batch 41.7.8 Timed Study loading and persistent failure Log (2026-12-08)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Read this directive, `TOOLING.md`, and `TESTING_STRATEGY.md` before continuing.

## User-approved behavior

The user explicitly chose: **skip automatically and offer retry later; initial payload timeout = 3 seconds**. Required payloads that fail or exceed 3 seconds are recorded in a persistent Study Log, then removed from the active in-memory study queue without a review/FSRS update. The original question remains in Room/Library. The Log destination is added to the existing overlay navigation, with a small red unread dot. Log entries can be retried individually in a one-question Study queue.

## Batch 41.7.8 changes

- Added Room `study_failure_logs`, entity/DAO flows/actions, indexes and additive migration `16 -> 17`. The backup JSON schema remains 15; diagnostics are not exported as question content. App remains 2.1.24/code 28.
- Applied 3-second bounded reads to question content and Multipart parts. Required advanced question cards show a Preparing state instead of a partial prompt until payloads are ready; failed questions are logged and skipped. Logged `TIMEOUT`, `LOAD_ERROR` and `RENDER_ERROR` with question ID, prompt, type, subject/chapter, reason, elapsed duration and timestamp.
- Required Derivation, Image Occlusion, Numerical-template and Multipart payload failures are skipped from the active in-memory session. They are not deleted, graded, or scheduled. Optional rich-content failures on ordinary base questions are logged but do not force a skip.
- Added the Log destination, unread count/red dot, read/resolved actions, clear-resolved action and individual retry flow. Retry reloads only the selected question in an isolated one-question Study queue; it does not reload the rest of the active queue.
- Added Room runtime coverage for log persistence/unread state and a host SQLite verifier that executes the exact 16->17 migration SQL.

## Verification and limitations

- Renderer 31/31; Study loading 22/22; Study Log architecture 13/13; SQLite migration smoke passed; Batch 8 readiness 9/9; V3 final acceptance preparation 11/11; V2 source integrity passed; Python compileall passed.
- Android Gradle/Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected emulator tests, APK assembly and device tests were not run. The bootstrap script was attempted but APT repository access timed out. Java 21 is present; Gradle, Gradle wrapper, Android SDK and ADB are absent.
- Next: push this ZIP and run GitHub Actions. Confirm the 16->17 Room upgrade and connected tests; then install on device and test forced slow/failing Derivation, Image Occlusion, Numerical and Multipart payloads. Do not mark accepted until CI and device checks pass.

Preserve app 2.1.24/code 28, Room 17, backup schema 15, all prior migrations, FSRS/scheduling, signing/package identity, offline-first behavior, overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

Details: `V3.2_BATCH_41_7_8_TIMED_STUDY_LOADING_AND_FAILURE_LOG.md`; report: `BUILD_BATCH41_7_8_VERIFICATION_REPORT.md`.

---

# Current continuation directive — V3.2 Batch 41.7.7 Study loading and retry UI (2026-12-07)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. User provided the Batch 41.7.6 source ZIP and `logs_128975196812.zip`. Read this directive, `TOOLING.md`, and `TESTING_STRATEGY.md` before continuing.

## Latest evidence

The supplied Actions log fails during `:app:compileDebugAndroidTestKotlin`, before emulator tests begin. Exact compiler diagnostic: `StudyQuestionFormatRenderingTest.kt:137:73 Unresolved reference 'assertDoesNotExist'`. The invalid call was applied to an `onAllNodesWithText(...)` collection. Batch 41.7.7 now uses `fetchSemanticsNodes().isEmpty()` for that collection; single-node `assertDoesNotExist()` remains valid. This is distinct from the earlier Compose timeout in Batch 41.7.5/41.7.6.

The handoff confirms Batch 41.7.6 changed only the test fixture, not production Study UI behavior. The underlying loading report concerns the parent Multipart prompt being visible while child parts and/or rich content continue loading. The intended behavior is **not** to replace the whole card or show the entire question reloading. Keep the base question visible and show loading/retry only in the missing detail area.

## Batch 41.7.7 implementation

- Production `StudyScreens.kt`: local spinner/progress text for Derivation steps, Image Occlusion diagram and Multipart child rows; base question card/prompt stays mounted while supplemental payload reads are pending.
- Failure UI offers `Retry details` or `Retry parts`. Retry invalidates only the source that failed, retaining healthy content/parts cache and the existing question/session.
- Missing/invalid required Derivation steps and invalid/missing Image Occlusion diagram payloads become explicit recoverable errors rather than successful blank caches. Heavy payload validation executes on `Dispatchers.Default`.
- Retains finite per-query 8-second `BoundedLoad`, cancellation propagation, current/next prefetch, concurrent content/parts queries, Multipart-first commit behavior and Batch 41.7.5 CI report artifact upload (14-day retention).
- Test source fixes the compile error and adds gated retry tests for both Derivation and Multipart. Each test holds the successful retry response until after asserting that the same question/prompt remains visible during the in-place loading state. Empty required Derivation content also has explicit recovery coverage.

## Current checks and limitations

- `tools/verify_study_format_rendering.py`: 31/31.
- `tools/verify_study_question_loading.py`: 22/22.
- `python3 -m compileall -q tools`: passed.
- See `BUILD_BATCH41_7_7_STATIC_CHECKS.log` and `BUILD_BATCH41_7_7_VERIFICATION_REPORT.md`.
- Android Kotlin/Compose compile, lint, JUnit, Room instrumentation, connected Compose tests and APK assembly were not run. A required toolchain-bootstrap attempt timed out in `apt-get update`; no Gradle executable/wrapper or Android SDK/ADB is available locally. Do not represent static checks as Android build/runtime acceptance.

## Next action / acceptance

Push this batch and rerun GitHub Actions. First require `:app:compileDebugAndroidTestKotlin` to pass. Then inspect the connected-test reports and require the Derivation and Multipart retry tests, all Room runtime tests, the full connected test suite and APK assembly to pass. Install the APK on the user's phone and verify a slow/failing Derivation and Multipart load. Do not close the loading issue before both CI and device checks succeed.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

Details: `V3.2_BATCH_41_7_7_STUDY_LOADING_RETRY_UI_FIX.md`.

---

# Current continuation directive — V3.2 Batch 41.7.6 Derivation retry test determinism (2026-12-07)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user supplied the Batch 41.7.5 Android connected-test report artifact. Its XML confirms 31/32 connected tests passed and the only failure is `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried`, at test line 128: the 4-second wait for `study-question-content-retry` timed out. The preceding wait for `attempts >= 1` succeeded. All 16 Room runtime tests and the other question-format tests passed.

Source review found the test's injected loader failed only on its first invocation and returned a valid Derivation block on every later invocation. If the Compose hydration effect is restarted and invokes the loader again before the error UI is observed, the second automatic read can succeed and remove the Retry UI. The test was therefore not holding the failure condition stable until the explicit retry interaction. Batch 41.7.6 changes only the instrumentation fixture: it now keeps failing until an `AtomicBoolean` is enabled immediately before the test clicks Retry; it asserts the structured step is absent before retry and verifies it appears after retry. The base question prompt remains the initial expected text. No production Kotlin, persistence, schema, scheduling or UI behavior changed.

The Batch 41.7.5 CI artifact upload remains in place. Focused renderer verifier: 29/29; `python3 -m compileall -q tools` passed. No Gradle executable/wrapper or Android SDK/ADB is available locally. Android test compilation and emulator execution remain unverified; do not claim the retry test passes until GitHub Actions reruns this batch.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

Details: `V3.2_BATCH_41_7_6_DERIVATION_RETRY_TEST_DETERMINISM.md`.

---

# Current continuation directive — V3.2 Batch 41.7.5 Derivation retry diagnostics (2026-12-07)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user supplied the GitHub Actions log archive for Batch 41.7.4. It confirms `failedRequiredDerivationContentCanBeRetried` timed out at `StudyQuestionFormatRenderingTest.kt:124`; 31/32 connected tests passed, including all 16 Room runtime tests. The failing wait combined loader invocation and Retry-node visibility, so the archive could not identify which condition was missing.

Batch 41.7.5 splits that wait into two stages (loader invocation, then Retry UI publication) without weakening the required-content retry contract. It also adds an `if: always()` GitHub Actions upload step retaining connected-test XML, HTML and emulator additional output for 14 days. The focused renderer verifier now guards both diagnostic stages and report retention.

Verification: renderer verifier 27/27; `python3 -m compileall -q tools` passed. No Gradle executable/wrapper or Android SDK/ADB is available locally. Android compilation, lint, JUnit, Room instrumentation, connected Compose tests and APK assembly were not rerun. **Do not claim the retry defect fixed.** Push this ZIP and rerun GitHub Actions. If it fails, download the new `StudyForge-android-connected-test-reports` artifact; the split failure will reveal whether the loader never ran or the UI failed to publish Retry.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. No production Kotlin or database behavior changed. V4 remains planning-only.

Details: `V3.2_BATCH_41_7_5_DERIVATION_RETRY_DIAGNOSTICS.md`.

---

# Current continuation directive — V3.2 Batch 41.7.4 Derivation retry and UI audit (2026-12-06)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user's latest GitHub Actions run completed the `:app:connectedDebugAndroidTest` suite with one Compose timeout: `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried` did not reach its expected UI condition within 10 seconds. The 32-test run reported no other failure.

Batch 41.7.4 retains the intended production distinction: rich content is optional for ordinary question types, but required for Derivation, Image Occlusion and Numerical, so their failures retain an explicit Retry action. Added stable Compose test tags for the required-content error and Retry action. Strengthened the Derivation test so the initial read fails, the retry returns a real serialized `DERIVATION` block, and the interactive Derivation practice step is asserted after recovery. Do not weaken or remove the required retry contract.

UI source audit: Batch 41.5's approved file-manager-style three-dot overlay navigation remains; no permanent NavigationRail or bottom navigation is present. The global app menu floats at the top-right of Study, the Study-specific menu remains top-left, and the Study content remains one vertically scrollable question workspace with scroll-to-top on question changes. Library is allowed the full content width. This is source inspection only; it is not a screenshot, emulator or physical-device visual acceptance. On device, check the two menu anchors, narrow-width Library rows, long Derivation content and rapid question transitions.

Verification: all 79 non-benchmark Python commands in `.github/workflows/android-apk.yml` passed in four bounded groups; focused Study renderer (25/25), loading (19/19), Derivation practice (21/21), Derivation integrity (11/11), Derivation editor (15/15) and navigation checks passed; `python3 -m compileall -q tools` passed. The scalability benchmark was not rerun because no database or performance-sensitive path changed. See `V3.2_BATCH_41_7_4_DERIVATION_RETRY_UI_REGRESSION.md` and `BUILD_BATCH41_7_4_VERIFICATION_REPORT.md`.

Important limitation: no Gradle executable/wrapper or Android SDK/ADB is available here. Android lint, Kotlin/Compose compilation, JUnit, Room instrumentation, the connected Compose instrumentation suite, APK assembly and physical-device UI tests were not run. The reported timeout remains pending a fresh GitHub Actions run on this ZIP; do not claim the retry test is runtime-passed until that rerun succeeds.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior and original `StudyForge_Plan.txt` unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`). V4 remains planning-only.

Details: `V3.2_BATCH_41_7_4_DERIVATION_RETRY_UI_REGRESSION.md`.

---

# Current continuation directive — V3.2 Batch 41.3 numerical lifecycle / Exam generation fix (2026-12-03)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. Baseline was the user-uploaded `StudyForge-V3.2-Batch-41.2.3-AndroidTest-Compile-Fix.zip`. The user device-tested it and reported: Numerical Draft cards in `Needs review` could not be opened; after setting a template Verified in Library it disappeared from Numerical Practice; Exam displayed raw `{distance}` / `{time}` placeholders and a generic template answer instead of a correct generated numeric question.

The primary persistence defect was a content-block kind case mismatch. `QuestionAuthoringRules.normalizeBlocks()` uppercased `numerical_template` to `NUMERICAL_TEMPLATE`, while the decoder, Question Pack Draft conversion and Library editor compared the kind case-sensitively. The DAO still found the row, but the Kotlin decoder rejected it, causing the Numerical loader to drop it. The old Exam eligibility path also admitted any Numerical type, even without a Verified, decodable template. A further Exam robustness issue was first-seed-only generation and no numeric-entry fallback when MCQ choice labels could not be created.

Batch 41.3 fixes the full lifecycle: legacy uppercase/lowercase block kinds decode; Library normalization writes canonical lowercase and preserves payloads up to 65,536 chars; repository/editor/Question Pack lookups are case-insensitive; Numerical save requires exactly one valid template; Draft review cards open the exact question in the Library editor; Exam requires a Verified and generatable template; deterministic candidate retries produce one coherent attempt with the same seed for prompt, answer and optional choices; numeric-entry fallback is used if MCQ choices cannot be made. Normal numerical retry generation is kept separate from Exam MCQ attempts to avoid changing standard attempt behavior. Details: `V3.2_BATCH_41_3_NUMERICAL_TEMPLATE_LIFECYCLE_FIX.md`.

Verification: all 77 Python verifier scripts in `.github/workflows/android-apk.yml` passed in a clean bounded sweep; the separate scalability benchmark was excluded. The numerical lifecycle verifier passed 15/15, the Study/Exam MCQ-flow verifier passed 11/11, `python3 -m compileall -q tools` passed, and the standalone Kotlin numerical engine/attempt smoke compiled and passed constraint retry, shared prompt/choice/answer seed, 150 m / 10 s = 15 m/s and unit-aware grading. See `BUILD_BATCH41_3_CI_VERIFIER_SWEEP.log`, `BUILD_BATCH41_3_STATIC_CHECKS.log` and `BUILD_BATCH41_3_VERIFICATION_REPORT.md`.

Important limitation: no Gradle executable/wrapper or Android SDK/ADB is available in this environment. Android Kotlin/Compose compilation, lint, JUnit execution, Room instrumentation, APK assembly, emulator and physical-device testing were not run. The new unit and Room regression tests are source additions, not locally executed. Run GitHub Actions on this ZIP and do not claim runtime acceptance until it passes. Then install the APK and test the full numerical lifecycle using the updated regression pack.

Preserve app `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, package/signing identity, migrations, FSRS/scheduling and offline-first V3. The original `StudyForge_Plan.txt` remains unchanged with SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 requirements remain planning-only.

---

# Current continuation directive — V3.2 Batch 41.2.2 CI verifier alignment (2026-12-02)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. User supplied the Batch 41.2.1 ZIP and a GitHub Actions failure at `tools/verify_v32_matching_ordering.py`: 26/27 source-contract checks, failing only `exam query includes both advanced formats`.

Root cause was a stale verifier, not a missing Exam production route. Batch 41.2 moved Exam type eligibility into `QuestionFormatRegistry`: Matching and Ordering are both registered with `examSupported = true`; `QuestionRepository` supplies `QuestionFormatRegistry.examSupportedTypes()` to `StudyDao.snapshotStudyQueueIds`; and the Room query filters Exam rows using `lower(q.type) IN (:examSupportedTypes)`. The old verifier incorrectly expected literal names `'Matching', 'Ordering'` in `StudyDatabase.kt`. Updated the verifier to validate the registry declaration, repository wiring and SQL parameterized allow-list.

A proactive audit found the same stale pattern in `tools/verify_v32_image_occlusion.py`, which expected `'Image Occlusion'` directly in `StudyDatabase.kt`. Updated it to confirm the Image Occlusion registry entry (still excluded from Question Pack v1 but supported in Exam), repository allow-list wiring and DAO SQL predicate.

Results: Matching/Ordering 27/27; Image Occlusion 31/31. All 77 Python commands listed in `.github/workflows/android-apk.yml` passed in locally executed batches, including `benchmark_v3_scalability.py`. `python3 -m compileall -q tools` passed. Full log: `BUILD_BATCH41_2_2_CI_VERIFIER_SWEEP.log`; report: `BUILD_BATCH41_2_2_VERIFICATION_REPORT.md`.

Only these two Python verifier scripts, batch documentation/logs and SHA-256 manifest changed. No production Kotlin/SQL, app version/code, Room schema, backup schema, migration, FSRS/scheduling, package/signing identity or original `StudyForge_Plan.txt` changed. Original plan SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

This local check does not constitute Android build acceptance. `gradle`, `./gradlew` and Android SDK/ADB are unavailable here. Android compilation, lint, JUnit, Room instrumentation, APK assembly and device verification were not run. Push this cumulative ZIP and rerun GitHub Actions; continue from any actual Android/Kotlin/JUnit failure without weakening production contracts or merely relaxing source checks.

---

# Current continuation directive — V3.2 Batch 41.2 typed question-format routing (2026-12-01)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user approved a central typed question-format architecture and explicitly requires every future question format to be processed by its own appropriate processor rather than falling through to generic flashcard rendering.

Batch 41.2 adds `QuestionFormatRegistry`, with canonical type, processor identity, destination, Question Pack v1 eligibility and Exam eligibility. The Room standard Review queue now uses a registry-derived allow-list, so Numerical and unknown/unregistered types cannot enter or crowd out ordinary Study queues. Exam uses a separate registry-derived allow-list and retains the multipart-child exception. Hydrated session snapshots are rechecked against the registry. Numerical template blocks are suppressed from generic rich text.

Numerical Practice now loads all numerical templates, including imported Drafts. It separates `Needs review` from `Practice`: Draft templates are listed with equation/variable metadata and instructions to review and verify them in Library; only Verified templates generate randomized values and accept numerical grading. Numerical Practice does not create FSRS reviews. Image Occlusion remains on its existing processor and remains unsupported in Question Pack v1. Multipart and Derivation retain their dedicated processing identities and existing renderer/step paths.

Future format contract: register the canonical type and processor/destination; implement editor, typed codec/content schema, dedicated renderer and answer controls, grading/feedback, import validation and backup/version/analytics preservation as applicable; add unit/Room/accessibility/CI tests. Unknown formats are rejected by Question Pack and excluded from standard Study rather than using generic fallback.

Details: `V3.2_BATCH_41_2_QUESTION_FORMAT_ROUTING.md`; report: `BUILD_BATCH41_2_VERIFICATION_REPORT.md`; static verifier: `tools/verify_v32_question_format_routing.py` (15/15). Targeted Question Pack and numerical integration/practice/accessibility verifiers passed. The full workflow verifier sweep was run in bounded batches; see the verification report for its precise scope. Standalone `kotlinc` registry smoke and SQLite routing-predicate smoke passed. The new Room instrumentation test is added but not run. No Gradle executable/wrapper or Android SDK/ADB is available; do not claim Android/Compose compile, lint, JUnit, Room instrumentation, APK or device verification passed.

Preserve app 2.1.24/code 28, Room 16, backup 15, signing/package identity, migrations, FSRS/scheduling and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.

---

# Current continuation directive — V3.2 Batch 41.1 numerical and multipart correction (2026-12-01)

Continue from this cumulative ZIP; top-level project folder remains `StudyForge/`. The user tested the Batch 41 Question Pack regression suite on an Android device and supplied screenshots. Evidence showed: (1) the valid numerical test item was rejected with a Java regex syntax error; (2) normal Study displayed the multipart parent placeholder answer instead of the actual child parts; and (3) no numerical item was visible. Source inspection confirmed the first two are production defects. The third also reflected the expected Draft safety rule: imported Question Pack numerical templates are downgraded to `DRAFT`, and Numerical Practice lists only templates marked `VERIFIED`.

Batch 41.1 changes:
- Corrected both numerical placeholder regexes to escape the closing brace in `QuestionPackCodec` validation and `NumericalTemplateEngine` substitution.
- Updated numerical sample prompts so variable units appended by the engine appear once (for example, `100 km`, not `100 km km`). Added a generated prompt/explanation substitution regression test.
- Normal Study now loads `QuestionPartEntity` children for Multipart questions and displays each part prompt/points; revealing the card shows each part's answer and explanation. Exam's existing graded multipart flow remains intact.
- Draft numerical templates now display a local-review/re-verification explanation. Numerical Practice's empty state and Question Pack preview explain that imported numerical templates must be reviewed and marked Verified in the numerical editor before the dedicated practice section will list them.
- Added `samples/studyforge-batch41-regression-suite.sfq.json`, a 17-question suite with a fresh `sfq41b-` ID namespace (so the previously imported Batch 41 test entries do not turn into duplicates), 10 intended-valid questions (one each for all supported types), four intentional invalid entries, one intentional in-pack duplicate, one unsupported Image Occlusion item and one unsupported rich-content block.
- Details: `V3.2_BATCH_41_1_NUMERICAL_AND_MULTIPART_FIX.md`; verification: `BUILD_BATCH41_1_VERIFICATION_REPORT.md` and `BUILD_BATCH41_1_STATIC_CHECKS.log`.

Verification status: the 75 non-benchmark Python verifiers wired into Android CI passed; the dedicated Question Pack verifier passed 27/27; the standalone Kotlin numerical engine smoke compile/run passed; the host SQLite scalability benchmark passed at 10k/50k. These checks do not prove Android Compose compilation or full importer runtime behavior. Gradle, Gradle wrapper, Android SDK and ADB are not available here; JDK 21 is present. Do not claim Android compile, lint, JUnit, Room instrumentation, APK assembly or device checks passed. Next: push this cumulative ZIP, run GitHub Actions, fix any actual Android/JUnit failure, install the built APK, import the new regression suite and verify counts 17 total / 10 valid / 1 intentional in-pack duplicate / 4 invalid / 1 Image Occlusion unsupported / 1 unsupported content block. Confirm Multipart Study shows both child prompts and answers on reveal. Confirm numerical import is Draft, then edit/review and mark its template Verified before testing generated variants in Numerical Practice.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, package/signing identity, existing migrations, FSRS/scheduling and the original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 stays planning-only.

---

# Current continuation directive — V3.2 Batch 41 advanced Question Pack import (2026-12-01)

Continue from this cumulative ZIP. Batch 41 implements the first version of the dedicated `.sfq.json` StudyForge Question Pack format. Details: `V3.2_BATCH_41_ADVANCED_QUESTION_PACK_IMPORT.md`; static verifier: `tools/verify_question_pack.py`; sample: `samples/studyforge-numerical-question-pack.sfq.json`.

The Question Pack root identifier is `studyforge-question-pack`, format version 1. It imports question content only, not backup/application state. It supports Flashcard, MCQ, True/False, Multi-select, Cloze, Matching, Ordering, Numerical, Multipart and Derivation. Image Occlusion is explicitly unsupported by this format and remains on existing mechanisms. Numerical templates use the existing `NumericalTemplateCodec` / `NumericalTemplateEngine` and are validated for expression safety and declared placeholders.

Import is exposed under Backup & Import. The preview separates valid, invalid, duplicate, unsupported Image Occlusion and unknown rich-content block kinds. Confirmed questions are created as Drafts in a Room transaction; IDs already in the database are skipped and never overwritten. Child block/part IDs are regenerated to prevent collisions. The transaction does not touch settings, collections, review logs, scheduling or existing questions. The full-backup schema and importer are unchanged; they continue to require the `app=StudyForge` header and backup schema 1–15.

Verification completed: the new Python static verifier passed 16/16; all 75 non-benchmark Python CI verifiers passed; the existing scalability benchmark passed at 10,000 and 50,000 questions; `python3 -m compileall -q tools` passed; the sample JSON parsed and passed the static shape checks. Full host-side results are in `BUILD_BATCH41_STATIC_CHECKS.log`. Kotlin tests were added but not run. No Gradle executable, wrapper, Android SDK or ADB is available; only JDK 21 is present. Do not claim Android compilation, lint, JUnit, Room instrumentation, APK assembly or device testing passed.

Next required gate: run GitHub Actions and resolve any Kotlin compile, lint or JUnit failures. Then install the resulting APK and test `.sfq.json` import on-device, including duplicate IDs, malformed files, numerical generation, multipart/rich blocks, Image Occlusion rejection, cancel, and transaction failure behavior. V3 acceptance remains open.

Preserve app 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, package/signing identity, existing migrations and original `StudyForge_Plan.txt`. Keep the approved V4 requirements planning-only and do not implement V4 features in this batch.

---

# Current continuation directive — V3.2 Batch 39 derivation validation unit-test fixture correction (2026-11-28)

Continue from this cumulative ZIP; top-level directory remains `StudyForge/`. GitHub Actions reported 245 unit tests with one failure: `QuestionVersionRulesTest.savedVersionValidationRejectsMalformedDerivationAndImageOcclusionContent`, assertion at line 94. Root cause: the fixture `bad|only` is accepted by the current legacy-compatible derivation parser as a title plus nonblank equation, so it is not malformed. Batch 39 changes only that test fixture to `malformed-without-an-equation`, which parses to no steps and should be rejected. Production parser/validator is intentionally unchanged to preserve legacy derivation compatibility. Details: `V3.2_BATCH_39_UNIT_TEST_ASSERTION_FIX.md`.

Static Python source checks and archive/checksum integrity are to be rerun for this batch. Gradle/JUnit execution is not available in this environment; do not claim `:app:testDebugUnitTest` passes until GitHub Actions confirms it. Preserve app 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, package/signing identity, existing migrations, original `StudyForge_Plan.txt`, and approved V4 plan. V3 acceptance remains open.

---

# Current continuation directive — V3.2 Batch 37 unit-test Kotlin compile-error remediation (2026-11-28)

Continue from this cumulative Batch 37 ZIP. Batch 37 fixes the three missing required `QuestionEntity.answer` constructor arguments in `app/src/test/java/com/studyforge/app/data/QuestionVersionRulesTest.kt` reported by GitHub Actions at `:app:compileDebugUnitTestKotlin`. Details are in `V3.2_BATCH_37_UNIT_TEST_COMPILE_FIXES.md`.

Verification: all 73 non-benchmark Python checks wired into the Android workflow passed in bounded runs; the workflow's scalability benchmark (command 31) was not rerun in this batch. Python `compileall` passed and caches were removed. The actual Gradle unit-test compile and execution were NOT run locally because Gradle/Wrapper and Android SDK are unavailable and only JDK 21 is present. Push this cumulative source and rerun Actions; do not mark the unit-test failure fixed until `:app:compileDebugUnitTestKotlin` and `:app:testDebugUnitTest` pass.

Preserve app 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, package/signing identity, existing migrations and original `StudyForge_Plan.txt`. No production code or schema change in Batch 37. V3 acceptance remains open. Keep approved V4 architecture/specification planning-only and finish V3 acceptance before V4.

---

# Current continuation directive — V3.2 Batch 36 Kotlin compile-error remediation (2026-11-28)

Continue from this cumulative Batch 36 ZIP. It includes the approved V4 product specification and the Batch 35 baseline, plus fixes for the user-reported CI `:app:compileDebugKotlin` errors. Batch 36 changes are documented in `V3.2_BATCH_36_ANDROID_COMPILE_FIXES.md`; the exact 74-command Python workflow transcript is `BUILD_BATCH36_STATIC_CHECKS.log`.

All 74 CI Python checks passed locally after correcting the source and two stale verifier expectations. This is host/source verification only. The actual Android Gradle/Kotlin/Compose/KSP compile and lint were NOT rerun: no Gradle executable or wrapper is available, JDK 17 is absent (only JDK 21 exists), and Android SDK/ADB are absent. The next action is to rerun the real GitHub Actions workflow and confirm `:app:compileDebugKotlin` and `:app:lintDebug` pass. Do not claim the user-reported build failure is closed until this evidence exists.

Continue V3 acceptance after the compile gate: JUnit, Room instrumentation, real backup/export/restore, APK/artifact/signing continuity, and physical-device/TalkBack tests. V3 is not release-ready.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, package/signing identity, existing migration compatibility and original `StudyForge_Plan.txt`. No schema or scheduling change is authorized by this batch. Keep approved V4 requirements planning-only and finish V3 acceptance before V4.

---

# Current continuation directive — V4 product direction recorded (2026-11-28)

The user explicitly approved the product direction in `V4_PRODUCT_ARCHITECTURE_SPEC.md`. Treat its four decisions as V4 product requirements: (1) separately installable plugins, (2) offline AI Import processing plus optional cloud AI, (3) automatic Image Occlusion suggestions plus manual editing, and (4) individual review/approval of every generated question before import into the active library. The spec also records the proposed Core/plugin boundaries, plugin lifecycle/security/data-preservation requirements, and V4.0–V4.6 roadmap.

This is planning documentation only: do not claim these V4 capabilities are implemented. Preserve offline-first V3 behavior. Finish V3 acceptance before starting V4.0. Keep the original `StudyForge_Plan.txt` unchanged; this new spec is a separate planning reference.

Continue to preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, package/signing identity and existing V3 compatibility. No schema or scheduling change is authorized by this V4 plan.

---

# StudyForge V3.2 Batch 35 — Image Occlusion and multipart accessibility (2026-11-28)

Continue from the cumulative Batch 35 source ZIP. Batch 35 adds accessible per-region Study Image Occlusion grading announcements, Exam Image Occlusion label-progress announcements and unanswered/answered field state, plus multipart Exam semantic part headings, radio-choice grouping, free-response state and polite answered-parts count. The Batch 35 verifier passes 12/12 and is wired into CI.

Verification: all 74 Python checks invoked by `.github/workflows/android-apk.yml` passed. The scalability benchmark was completed in a separate bounded run. Three stale source verifiers were updated to reflect current behavior: Cloze import's valid blank-answer Matching rows, multipart heading semantics, and the extra selectable group introduced for multipart options. These are static/source and host benchmark checks, not Android runtime proof.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, package/signing identity and original `StudyForge_Plan.txt`. No schema or scheduling changes in Batch 35.

No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, actual GitHub Actions run, APK or physical-device/TalkBack test was performed. Do not describe the project as release-ready. Continue auditing remaining V3 feature acceptance and prepare real Android test execution; do not claim background work after a response.

Continuation audit (2026-11-28): all 73 non-benchmark Python workflow scripts were independently rerun and passed; the synthetic host SQLite benchmark passed separately at 10k and 50k. `python3 -m compileall -q tools` and ZIP integrity passed. Android toolchain bootstrap was attempted but blocked at APT network access; environment has JDK 21 only, no Gradle/wrapper/SDK/ADB and no `/dev/kvm`. See `V3.2_BATCH_35_ANDROID_TEST_READINESS.md` and the latest `BUILD_STATUS.md` addendum for exact evidence and next steps. The original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

--- Previous cumulative handoff notes ---




# StudyForge V3.2 Batch 29 — Numerical template editor accessibility (2026-11-28)

- Continue from the cumulative Batch 29 source ZIP; Batch 28 Library accessibility is included.
- Batch 28: Library result-count polite live announcements, semantic question headings, descriptive Edit/Delete actions with 48dp touch targets, checkbox selected-state descriptions, and polite load-error/empty-result announcements.
- Batch 29: Numerical template editor and seeded preview titles are semantic headings; preview updates announce politely; Draft/Verified status chips expose current status and action intent.
- Added `verify_v32_library_accessibility.py` (10/10) and `verify_v32_numerical_editor_accessibility.py` (8/8), both wired into Android CI static verification.
- Corrected two stale V3.1 verifier assertions to reflect actual deterministic bounded Numerical Practice regeneration and bounded Exam hydration of Numerical + Image Occlusion content.
- V3-specific static verifier group: 43/43 scripts passed. This is source-contract verification only.
- No Android Gradle/Compose/KSP build, lint, JUnit execution, Room instrumentation, emulator, CI run, APK or device test was performed.
- Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling/signing, package identity, and original `StudyForge_Plan.txt`.
- V3 remains source work in progress. V3.0 Android/Room/device performance and migration/backup acceptance, V3.1 numerical acceptance, V3.2 format/accessibility acceptance and V2→V3 transition gates remain open.
- Continue grouped V3 development without requiring a new “next update” prompt. Save every completed batch as a cumulative source ZIP with logs, verifiers, checksums and this handoff. Do not claim background work continues after a response; resume when the user returns.


# Current continuation directive — V3.2 Batch 38 (2026-11-28)

Continue from this cumulative ZIP; its top-level directory is now `StudyForge/` (renamed from `StudyForge-B19/` at the user's request). User reports GitHub Actions failure at `:app:testDebugUnitTest`, but provided only the Gradle task-level summary, with no failing test, assertion, exception or stack trace. Do not guess or edit tests blindly. Ask for the expanded “Run unit tests” failure output or `app/build/reports/tests/testDebugUnitTest/index.html` / `app/build/test-results/testDebugUnitTest/`. The diagnostic request and instructions are in `V3.2_BATCH_38_TEST_FAILURE_DIAGNOSTICS.md`. No source code was changed in Batch 38. Preserve all protected V3 invariants and the approved V4 plan; V3 remains not release-ready.

# Current continuation directive — V3.2 Batch 40 Library bulk-actions usability (2026-11-28)

Continue from the cumulative Batch 40 ZIP. The user tested V3.0 on a phone and reported that Library selection-mode bulk actions (status, difficulty, tags, collections) permanently occupied excessive screen space and overflowed/wrapped, preventing access to controls and question rows. Batch 40 changes `PagedLibraryScreen`: compact selection bar, collapsed-by-default Bulk actions disclosure, bounded vertical scrolling, horizontally scrollable action groups, and auto-collapse/selection clearing after successful actions and on exit/clear. Static verifier `verify_v3_library_bulk_actions_compact.py` is wired into Android CI. No Room schema, backup schema, app version/versionCode, FSRS, scheduling, package/signing identity or original blueprint changes. This is not device-verified; user must install CI APK and test all actions on narrow screens. Preserve V4 requirements as planning-only and continue V3 acceptance.

# CI follow-up — Batch 41.2 multi-select Exam eligibility verifier correction (2026-12-02)

GitHub Actions reported 20/21 checks in `tools/verify_v32_multiselect.py`, with only `Exam eligibility includes multi-select` failing. Inspection of the actual Batch 41.2 source confirmed this was a stale static-verifier expectation, not a missing production eligibility rule: Batch 41.2 moved Exam-supported types into `QuestionFormatRegistry`; `Multi-select` is registered with `examSupported = true`; `QuestionRepository` passes `QuestionFormatRegistry.examSupportedTypes()` into the Room DAO; and the DAO SQL filters Exam rows using `lower(q.type) IN (:examSupportedTypes)`. The old check incorrectly expected the literal `'Multi-select'` in `StudyDatabase.kt`, despite the registry-driven architecture.

Updated `tools/verify_v32_multiselect.py` to assert the central registry declaration and the registry-to-repository-to-SQL wiring. The focused verifier now passes 22/22. No production Kotlin, database schema, migration, backup, FSRS, scheduling, app version, signing identity or original plan changes were made. This correction only aligns the CI source contract with the approved typed-format registry design.

The supplied CI log also reports the preceding migration/backup group 11/11 and multipart result group 11/11 passing. This follow-up locally reran the corrected multi-select verifier; it did not rerun Android Gradle compilation, lint, JUnit, Room instrumentation or a complete GitHub Actions workflow. Push this ZIP and rerun Actions to confirm the workflow is green.

# CI follow-up — Batch 41.2.3 Android test compilation fix (2026-12-02)

GitHub Actions failed compiling `StudyDatabaseRuntimeTest.kt` because `assertFalse` was used at lines 421 and 423 without importing it. Batch 41.2.3 adds `import org.junit.Assert.assertFalse`. This is test-only; no production behavior or protected project invariant changed. The source-level import/use consistency was checked locally, but Android test compilation and Room instrumentation were not runnable locally. Push the cumulative ZIP and rerun Actions; do not claim Batch 41.2 accepted until `:app:compileDebugAndroidTestKotlin` and the Room runtime tests pass.


## Latest follow-up — Batch 41.3.1
The GitHub Actions Kotlin compile error in `NumericalPracticeScreen.kt` was caused by missing imports for Compose semantics properties `role` and `contentDescription`. Both imports have been added. The Draft card still uses `Modifier.clickable` and retains its accessible button role and description. No Android build is claimed locally; rerun GitHub Actions to confirm.

# Current continuation directive — V3.2 Batch 41.5 overlay navigation (2026-12-03)

Continue from cumulative Batch 41.5. The user rejected Batch 41.4's permanent left NavigationRail because it narrowed the content pane and caused Library text and controls to wrap vertically. The user specifically wants file-manager-style three-dot menus that overlay content when opened and do not reserve a permanent rail/bottom-bar area.

Batch 41.5 removes the NavigationRail and persistent bottom navigation. Global destinations are in a top-right three-dot menu; on Study that button floats over the workspace and does not reserve a toolbar row. A separate top-left Study three-dot menu contains Review/Numerical Practice, all Study queue modes, saved-session selection/edit/delete and Save current session. Library and all destinations regain full content width. Current/next rich-content preloading and question scroll reset remain in place.

Important: user specifically objected to the prior left-rail layout; do not reintroduce a permanent rail or bottom navigation unless explicitly requested. Prefer overlay menus. Verify Library full-width layout on a narrow phone, menu dismissal, destination changes, Review/Numerical Practice switching, all nine queue modes, saved-session load/edit/delete/save and FAB access. Then test rapid transitions across Matching, MCQ, Multipart and rich-content cards for flicker. Android compile/device testing remains outstanding because this environment has no Gradle, wrapper or Android SDK.

Preserve app version 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, migrations, signing/package identity, offline-first behavior and original `StudyForge_Plan.txt`; V4 capabilities remain planning-only. V3 is not release-ready until Android/JUnit/Room/APK/device acceptance passes.

# Current continuation directive — V3.2 Batch 41.6 Study question loading recovery (2026-12-03)

Continue from Batch 41.6 cumulative ZIP. The user approved Batch 41.5's file-manager-style three-dot overlay navigation and full-width layout; preserve it exactly. The latest device screenshot shows a Multipart card's parent prompt visible while multiple progress bars remain on screen. The user reports loading sometimes takes too long or appears stuck.

Batch 41.6 keeps the bounded cache at the visible + next question but loads each card's content blocks and Multipart parts concurrently. Each Room payload fetch has a 10-second timeout. Query errors/timeouts set visible recoverable error state instead of an indefinite spinner; Retry invalidates and reloads just the active card. The two separate progress indicators are replaced by one combined loading indicator. Parent coroutine cancellation is propagated on navigation.

The new `tools/verify_study_question_loading.py` is wired into `.github/workflows/android-apk.yml`. It passes 10/10; `verify_study_ui_performance.py` passes; all 79 Python verifier/benchmark commands in the current workflow passed in bounded groups. See `BUILD_BATCH41_6_VERIFICATION_REPORT.md` and `BUILD_BATCH41_6_CI_VERIFIER_SWEEP.log`.

Still pending: GitHub Actions Android lint and Kotlin/Compose compile, JUnit, Room instrumentation, APK assembly, and on-device tests measuring whether the loading state resolves promptly under normal and slow database conditions. Verify the Retry path after a simulated query failure if feasible. Do not claim the loading fix device-confirmed until user tests it. No Gradle/Android SDK/ADB was available locally.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, FSRS/scheduling, migrations, signing/package identity, offline-first behavior and `StudyForge_Plan.txt` checksum `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 capabilities remain planning-only and V3 is not release-ready pending Android and device acceptance.


# Current continuation directive — V3.2 Batch 41.7 format renderer and loading regression (2026-12-03)

Continue from the cumulative Batch 41.7 ZIP. The user says Batch 41.6 still appeared stuck and suspects formats may not render; they explicitly requested testing all formats. Preserve the accepted full-width workspace with overlay three-dot navigation; do not restore a permanent rail or bottom bar.

Batch 41.7 fixes a remaining loading gate. A slow optional rich-content query no longer blocks the base question card or its answer controls. Multipart child-part rows are committed before waiting for supplemental content, and the parent prompt remains usable while parts are pending. Multipart loading/error/retry is confined to its parts area. Bitmap decoding for rich-content images and Image Occlusion diagrams runs off the Compose main thread. Bounded current/next cache, finite query deadlines and visible Retry behavior remain.

Added `StudyQuestionFormatRenderingTest.kt` with 15 Compose instrumentation tests: all 11 registry formats (Flashcard, MCQ, True/False, Multi-select, Cloze, Matching, Ordering, Multipart, Derivation, Numerical Practice and Image Occlusion) plus slow optional-content, slow Multipart-part, Multipart-before-stalled-content, and failed-read Retry/recovery cases. The tests are wired into the existing Android emulator `connectedDebugAndroidTest` job. **They have not been executed locally and must pass in GitHub Actions.**

All 80 Python CI verifier/benchmark commands passed in four groups of 20. Focused verifiers: loading 19/19, format rendering 21/21, Question Pack 27/27, typed routing 15/15, numerical integration 10/10, numerical Study/Exam flow 11/11 and Batch 7 readiness 9/9. Python compileall and standalone Kotlin `BoundedLoad` success/timeout/cancellation smoke passed.

Not run: Android lint, Kotlin/Compose compilation, unit tests, Room instrumentation, new Compose instrumentation tests, APK assembly or phone tests. This environment has no Gradle executable/wrapper or Android SDK/ADB. Ask the user to push this ZIP and provide GitHub Actions output. When CI succeeds, the device test should rapidly navigate all 11 formats, particularly Multipart and Image Occlusion; confirm no indefinite loading, retry after a forced failure, and smooth image decode.

Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, migrations, FSRS/scheduling, signing/package identity, offline-first behavior and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 is not release-ready pending Android CI and physical-device acceptance.


# Current continuation directive — V3.2 Batch 41.7.1 Compose test compile fix (2026-12-03)

Continue from cumulative Batch 41.7.1. GitHub Actions for Batch 41.7 failed compiling `StudyQuestionFormatRenderingTest.kt` because Compose test assertion and helper symbols were unresolved. Batch 41.7.1 adds explicit `androidTestImplementation("androidx.compose.ui:ui-test")` alongside `ui-test-junit4`, removes invalid imports for `waitUntil` and `fetchSemanticsNodes` (these are rule/collection members), and keeps assertion imports/tests. No production code changed. Verify the focused Python renderer verifier and ZIP integrity; Android test compilation and all instrumentation remain pending GitHub Actions. Preserve Batch 41.7's all-format renderer/loading fixes and accepted full-width overlay navigation. Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior and `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only; V3 is not release-ready pending Android CI and device acceptance.


# Current continuation directive — V3.2 Batch 41.7.2 Compose assertion import fix (2026-12-03)

Continue from Batch 41.7.2. GitHub Actions still reported unresolved imports `androidx.compose.ui.test.assertExists` and `assertDoesNotExist` in `StudyQuestionFormatRenderingTest.kt`. They are SemanticsNodeInteraction member functions; remove their top-level imports and preserve `.assertExists()` / `.assertDoesNotExist()` calls. Batch 41.7.2 changes only those imports and verifier/report/changelog/handoff metadata. Preserve all 15 Compose tests and all Batch 41.7 renderer behavior. Android compilation remains pending CI. Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, migrations, FSRS, offline-first behavior and original plan hash `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. V4 remains planning-only.
\n\n# Current continuation directive — V3.2 Batch 41.7.3 optional-content failure isolation (2026-12-03)\n\nContinue from Batch 41.7.3. CI ran 31 Compose tests; 30 passed and only `failedOptionalContentLoadShowsRetryAndRecovers` failed after 10 seconds. The test expected a retry button for a Flashcard when its optional rich-content query failed. Batch 41.7.3 fixes production behavior so optional rich-content errors do not block standard question formats; retry UI remains for Derivation, Image Occlusion, Numerical content and Multipart parts. It replaces the stale test with `failedOptionalContentLoadDoesNotBlockBaseQuestion`, asserting `Show answer` remains available and no retry is shown. Run focused verifier and ZIP integrity; Android CI remains pending. Preserve app 2.1.24/code 28, Room schema 16, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, original StudyForge_Plan.txt SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`, full-width layout and overlay navigation. V4 remains planning-only.\n

# Current continuation directive — V3.2 Batch 41.7.4 Derivation retry and UI audit (2026-12-06)

The user's CI report showed one timeout in `failedRequiredDerivationContentCanBeRetried` during a 32-test Android Compose run. Batch 41.7.4 adds stable test tags for required-content error/retry controls and strengthens retry testing so the second read returns a valid Derivation block and the interactive step is rendered. The production contract remains: ordinary supplemental-content failures are non-blocking; Derivation, Image Occlusion and Numerical content failures retain retry.

The current Batch 41.5 overlay navigation/full-width layout was reviewed in source and remains intact: no persistent rail or bottom bar; app menu at Study top-right, Study menu at top-left; question workspace remains a one-card vertical scroll. This is not a device visual check.

All 79 non-benchmark Python workflow commands passed in bounded groups, along with focused Study, navigation, Derivation checks and `python3 -m compileall -q tools`. No Gradle/Wrapper or Android SDK/ADB is available; Android compilation, lint, JUnit, Room/Compose instrumentation, APK and physical-device acceptance remain pending GitHub Actions. Preserve app 2.1.24/code 28, Room 16, backup 15, FSRS/scheduling, signing/package identity, offline-first behavior and the original `StudyForge_Plan.txt` hash. V4 remains planning-only.


# Current continuation directive — V3.2 Batch 41.10 Forgotten recovery context (2026-12-09)

Continue from the cumulative Batch 41.10 ZIP; top-level project folder remains `StudyForge/`. This batch improves Forgotten-mode clarity only: a dedicated empty state explains that no questions in the current session have a recorded lapse, that Again records a lapse, and that opening the queue does not change scheduling. Each Forgotten card shows read-only lapse and incorrect-answer counts, scoped only to Forgotten mode. Added `tools/verify_v32_forgotten_recovery_context.py` (7 checks) to Android CI. Queue selection, saved sessions, review writes, FSRS scheduling, schema, migrations and backup formats are unchanged.

Focused Forgotten queue verifier passed 16/16; new context verifier passed 7/7; navigation layout and Study UI performance verifiers passed; Python compileall and ZIP integrity are recorded in the batch report. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly and physical-device checks were not run locally; GitHub Actions remains required.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User defers personal testing until V3.10; do not request intermediate phone testing. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.


# Current continuation directive — V3.2 Batch 41.12 Forgotten live reprioritization (2026-12-09)

Continue from the cumulative Batch 41.12 ZIP. This batch adds a Room runtime regression proving that after a previously less-lapsed question receives an Again rating, a newly opened Forgotten session reprioritizes it according to the increased lapse count. The already-created session-start ID snapshot remains unchanged. Production code, schema, migrations, backup formats, saved-session formats, FSRS implementation and UI are unchanged. The CI-wired Forgotten verifier now passes 18/18; recovery context verifier 7/7; navigation, Study UI performance static checks, release identity, V2 source integrity, backup schema 15 and Python compileall passed.

Android Kotlin/Compose compile, lint, JUnit, Room instrumentation, APK assembly and device testing were not run locally. The new Room runtime test must pass in GitHub Actions. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.


# Current continuation directive — V3.2 Batch 41.13 Forgotten saved-session durability (2026-12-09)

Continue from the cumulative Batch 41.13 ZIP. This batch adds a Room close/reopen instrumentation regression proving a saved `Forgotten` session preset persists its mode, subject, chapter, tag, difficulty, status, performance and question limit. It reconstructs the queue query from the restored preset and verifies only the matching lapsed question is returned. Production code, schema, migrations, backup formats, FSRS, saved-session format and UI are unchanged. Forgotten queue verifier passes 19/19; recovery context verifier 7/7; navigation and Study UI performance static checks pass; Python compileall passes.

Android Kotlin/Compose compile, lint, JUnit, Room instrumentation, APK assembly and device testing were not run locally. The new Room close/reopen test must pass in GitHub Actions. Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.


# Current continuation directive — V3.2 Batch 41.14 Forgotten saved-session backup round-trip integrity (2026-12-09)

Continue from the cumulative Batch 41.14 ZIP. This batch adds `tools/verify_v32_forgotten_backup_roundtrip.py` and wires it into Android CI. It checks that all 16 `StudySessionPresetEntity` fields are exported and imported, `Forgotten` remains accepted, malformed modes safely fall back to Practice, imported names and limits are bounded, collection references are sanitized, session import remains gated to backup schema 8+, and current backup schema remains 15. No production Kotlin or persisted format changed. This is static source-contract verification, not execution of the Android backup picker/export/import flow.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open. Android Gradle/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly and physical-device testing remain pending GitHub Actions/device acceptance.


# Current continuation directive — V3.2 Batch 41.15 saved-session lifecycle observability (2026-12-09)

Continue from the cumulative Batch 41.15 ZIP. This batch adds a Room Android instrumentation regression `savedStudySessionsObserveCreateRenameAndDeleteWithStableIds`: it observes saved presets after create, rename/update and delete; checks deterministic case-insensitive name ordering, stable primary key, preserved creation timestamp, updated modification timestamp, and `Forgotten` mode retention. It adds `tools/verify_v32_saved_session_lifecycle.py` (9 checks) to Android CI. No production Kotlin, Room schema, migrations, backup format, FSRS/scheduling, or UI behavior changed.

Static checks passed: new lifecycle verifier 9/9; Forgotten backup verifier 10/10; Forgotten queue verifier 19/19; Forgotten context verifier 7/7; release identity / Room 17 / backup 15 / migration / FSRS / CI verifier; V2 source integrity; navigation layout; Study UI performance; Python compileall; ZIP integrity. The Room instrumentation test itself was not executed locally. Android Gradle/Kotlin/Compose compile, lint, JUnit, Room/Compose instrumentation, APK assembly, GitHub Actions and physical-device testing remain pending. Static source checks are not Android runtime proof.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open.


# Current continuation directive — V3.2 Batch 41.16 Forgotten saved-session filter round-trip (2026-12-09)

Continue from cumulative Batch 41.16. The existing Room close/reopen test for a saved `Forgotten` session now persists and restores the complete queue criteria, including exam, question type, and collection restriction in addition to subject, chapter, tag, difficulty, status, performance, and limit. The test creates a real collection and question link before closing Room, then reconstructs `StudyQueueQuery` from every restored criterion and asserts the database-backed queue returns only the matching lapsed question. Added `tools/verify_v32_forgotten_saved_session_filter_roundtrip.py` (10 static source-contract checks) to Android CI. No production code, Room schema, migration, backup schema, FSRS/scheduling, or UI behavior changed.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation, and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, GitHub Actions and device testing remain pending.


# Current continuation directive — V3.2 Batch 41.17 Forgotten saved-session behavior after collection deletion (2026-12-09)

Continue from the cumulative Batch 41.17 ZIP. This batch adds `deletedCollectionClearsForgottenSessionFilterAcrossRoomReopen` to Room instrumentation. It creates a saved Forgotten preset that references a collection, performs the same transaction as the collection-delete UI (clear the saved-session collection ID, then delete the collection and membership links), closes and reopens Room, verifies the preset survives with only its collection criterion cleared, and reconstructs the queue to prove the remaining subject/chapter/tag/difficulty/status/performance filters and limit still apply. Added `tools/verify_v32_forgotten_deleted_collection_recovery.py` (10 static source-contract checks) to Android CI. No production Kotlin, Room schema, migration, backup schema, FSRS/scheduling, or UI behavior changed.

Preserve app 2.1.24/code 28, Room schema 17, backup schema 15, migrations, FSRS/scheduling, package/signing identity, offline-first behavior, retry/cancellation behavior, 3,000 ms required-payload timeout, full-width overlay navigation and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`. User phone testing remains deferred until V3.10. Study Log routine development is complete unless a concrete defect appears. V4 remains planning-only; V3 acceptance remains open. Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, GitHub Actions and device testing remain pending.
