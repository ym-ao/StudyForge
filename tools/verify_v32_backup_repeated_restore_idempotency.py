#!/usr/bin/env python3
"""Static contract for idempotent repeated multi-record backup restoration."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
runtime = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
name = "repeatedBackupRestoreKeepsMergedHistoryAndRelationshipsIdempotentAcrossRoomReopen"
start = runtime.index(name)
end = runtime.find("\n    @Test", start)
test = runtime[start:end if end >= 0 else len(runtime)]
checks = {
    "multi-record repeated-restore regression is present": name in runtime,
    "the same backup payload is applied twice": "repeat(2)" in test,
    "both restore passes are transaction-scoped": "firstDb.withTransaction {" in test,
    "question and collection rows are restored": "dao.upsertQuestion(question)" in test and "dao.upsertCollection(collection)" in test,
    "collection membership is restored idempotently": "dao.insertLinks(listOf(link))" in test,
    "review history is restored": "dao.insertReviewLogs(listOf(review))" in test,
    "exam history is restored": "dao.upsertExamAttempts(listOf(attempt))" in test,
    "question-version identity is validated": "BackupQuestionVersionRules.validate(listOf(version), existingHistory)" in test,
    "exact question-version repeats are skipped": "BackupQuestionVersionRules.isAlreadyPresent(version, growingHistory)" in test,
    "saved sessions and settings are restored": "dao.upsertStudySessionPresets(listOf(session))" in test and "dao.upsertSettings(importedSettings)" in test,
    "database is closed and reopened": "firstDb.close()" in test and "val reopenedDao = openDatabase().dao()" in test,
    "questions, collections, and links remain singular": all(x in test for x in ["assertEquals(listOf(question), reopenedDao.getAllQuestions())", "assertEquals(listOf(collection), reopenedDao.getAllCollections())", "assertEquals(listOf(link), reopenedDao.getAllLinks())"]),
    "review, exam, and question-version history remain singular": all(x in test for x in ["assertEquals(listOf(review), reopenedDao.getAllReviewLogs())", "assertEquals(listOf(attempt), reopenedDao.getAllExamAttempts())", "assertEquals(listOf(version), reopenedDao.getAllQuestionVersions())"]),
    "saved session and settings retain the imported values": "assertEquals(listOf(session), reopenedDao.getAllStudySessionPresets())" in test and "assertEquals(importedSettings, reopenedDao.getSettings())" in test,
    "repeated-restore verifier is registered in Android CI": "tools/verify_v32_backup_repeated_restore_idempotency.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
