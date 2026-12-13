#!/usr/bin/env python3
"""Static contract for atomic rollback of backup question-version conflicts."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
runtime = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupQuestionVersionRules.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")

transaction_start = app.index("database.withTransaction {", re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start())
transaction = app[transaction_start:]
test_name = "backupQuestionVersionConflictRollsBackEarlierQuestionUpsertsAcrossRoomReopen"
test_start = runtime.index(test_name)
test_end = runtime.find("\n    @Test", test_start)
test = runtime[test_start:test_end if test_end >= 0 else len(runtime)]
checks = {
    "backup import remains transaction-scoped": "database.withTransaction {" in transaction,
    "question upserts occur before version validation": transaction.index("dao.upsertQuestions(safeQuestions)") < transaction.index("BackupQuestionVersionRules.validateAgainstIdentityRows"),
    "version validation reads scoped persisted history": "dao.getQuestionVersionIdentityRowsForQuestions(it)" in transaction and "dao.getQuestionVersionIdentityRowsByIds(it)" in transaction,
    "version conflict throws from the import transaction": 'Backup question-version integrity check failed' in transaction,
    "version validation precedes imported version writes": transaction.index("BackupQuestionVersionRules.validateAgainstIdentityRows") < transaction.index("dao.insertQuestionVersions(versionsToInsert)"),
    "runtime regression exercises a conflicting stable ID": test_name in runtime and 'snapshotJson = "tampered-snapshot"' in test,
    "runtime regression injects conflict after an earlier question upsert": test.index("firstDao.upsertQuestion(importedQuestion)") < test.index("BackupQuestionVersionRules.validate"),
    "runtime regression asserts transaction failure": 'assertTrue("the conflicting historical version must abort backup restore", transactionFailed)' in test,
    "runtime regression closes and reopens Room": "firstDb.close()" in test and "val reopenedDao = openDatabase().dao()" in test,
    "runtime regression proves earlier question write rolled back": "assertEquals(null, reopenedDao.getQuestion(importedQuestion.id))" in test,
    "runtime regression preserves existing history": "assertEquals(listOf(existingVersion), reopenedDao.getAllQuestionVersions())" in test,
    "transaction verifier is registered in Android CI": "tools/verify_v32_backup_question_version_transaction.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
