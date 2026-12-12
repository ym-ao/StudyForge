# V3.2 Batch 42.25 — source-to-test acceptance audit

**Baseline:** Batch 42.24 cumulative source (2026-12-13).
**Scope:** Source inventory only. This audit does not claim any JVM, Room, Compose, migration, backup, or physical-device test has executed.

## Verified path inventory

### Numerical Practice

- [present] `app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt`
- [present] `app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt`
- [present] `app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt`
- [present] `app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt`

### Derivation

- [present] `app/src/main/java/com/studyforge/app/data/DerivationRules.kt`
- [present] `app/src/test/java/com/studyforge/app/data/DerivationRulesTest.kt`
- [present] `app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt`

### Question-format rendering

- [present] `app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt`
- [present] `app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt`

### Exam history

- [present] `app/src/main/java/com/studyforge/app/data/ExamAttemptRules.kt`
- [present] `app/src/main/java/com/studyforge/app/data/ExamAttemptHistoryRules.kt`
- [present] `app/src/test/java/com/studyforge/app/data/ExamAttemptHistoryRulesTest.kt`
- [present] `app/src/test/java/com/studyforge/app/data/ExamAttemptSnapshotRulesTest.kt`

### Study session

- [present] `app/src/main/java/com/studyforge/app/data/StudySessionRules.kt`
- [present] `app/src/test/java/com/studyforge/app/data/StudySessionRulesTest.kt`

### Study Log paging

- [present] `app/src/main/java/com/studyforge/app/data/StudyLogQuery.kt`
- [present] `app/src/main/java/com/studyforge/app/data/StudyLogRepository.kt`
- [present] `app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt`
- [present] `app/src/androidTest/java/com/studyforge/app/ui/StudyLogPagedScreenTest.kt`

### Room runtime / migrations

- [present] `app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt`

## What this establishes

- The key production and test source files for these workstreams are present in the Batch 42.24 tree.
- Presence of a test source file is not proof that every lifecycle stage is covered or that the test passes.
- The current CI workflow contains separate static guards, JVM tests, Room/Compose connected tests, lint, and APK build stages; each result must be read from the exact run.
- The four Study Log failures reported in the earlier 100-test XML remain unconfirmed as resolved until the matching successful run XML is inspected.

## Next execution priorities

1. Obtain the exact successful GitHub Actions run and its connected-test XML.
2. Run the full V3.5 Android integration pipeline on the exact cumulative commit.
3. Review lifecycle test methods for each question type, then add only missing assertions or fix demonstrated defects.
4. Keep populated migration/backup acceptance and Android 10k/50k measurements as explicit gates.
5. Keep physical-device testing deferred until V3.10.

## Non-changes

No Kotlin production code, Room schema/migrations, JSON backup schema, app version, FSRS/scheduling behavior, package/signing identity, or protected original plan was changed in this batch.
