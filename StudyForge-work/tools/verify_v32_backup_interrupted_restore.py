#!/usr/bin/env python3
"""Static contract for all-or-nothing backup restore interruption recovery."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
runtime = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
test_name = "interruptedLateBackupRestoreRollsBackEveryImportedRecordAcrossRoomReopen"
start = runtime.index(test_name)
end = runtime.find("\n    @Test", start)
test = runtime[start:end if end >= 0 else len(runtime)]
checks = {
    "late interruption regression is present": test_name in runtime,
    "test uses a single Room transaction": "firstDb.withTransaction {" in test,
    "test writes an imported question before interruption": "firstDao.upsertQuestion(importedQuestion)" in test,
    "test writes collection and membership before interruption": "firstDao.upsertCollection(importedCollection)" in test and "firstDao.insertLinks" in test,
    "test writes review history before interruption": "firstDao.insertReviewLogs(listOf(importedReview))" in test,
    "test writes exam history before interruption": "firstDao.upsertExamAttempts(listOf(importedAttempt))" in test,
    "test writes question-version history before interruption": "firstDao.upsertQuestionVersion(importedVersion)" in test,
    "test writes saved session and settings before interruption": "firstDao.upsertStudySessionPresets" in test and "firstDao.upsertSettings" in test,
    "failure is injected after the final write": test.index("firstDao.upsertSettings") < test.index("simulated process interruption after final backup write"),
    "failure is asserted": 'assertTrue("the simulated interruption must abort the restore transaction", transactionFailed)' in test,
    "database is closed and reopened": "firstDb.close()" in test and "val reopenedDao = openDatabase().dao()" in test,
    "imported question and collection are absent after reopen": "assertEquals(null, reopenedDao.getQuestion(importedQuestion.id))" in test and "assertEquals(emptyList<CollectionEntity>(), reopenedDao.getAllCollections())" in test,
    "review exam version and session imports are absent after reopen": all(x in test for x in ["assertEquals(listOf(originalReview), reopenedDao.getAllReviewLogs())", "assertEquals(emptyList<ExamAttemptEntity>(), reopenedDao.getAllExamAttempts())", "assertEquals(emptyList<QuestionVersionEntity>(), reopenedDao.getAllQuestionVersions())", "assertEquals(emptyList<StudySessionPresetEntity>(), reopenedDao.getAllStudySessionPresets())"]),
    "existing question review and settings survive": all(x in test for x in ["assertEquals(originalQuestion, reopenedDao.getQuestion(originalQuestion.id))", "assertEquals(listOf(originalReview), reopenedDao.getAllReviewLogs())", "assertEquals(originalSettings, reopenedDao.getSettings())"]),
    "verifier is registered in Android CI": "tools/verify_v32_backup_interrupted_restore.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
