#!/usr/bin/env python3
"""Static contract for idempotent question-version backup restore across Room reopen."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
runtime = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupQuestionVersionRules.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
name = "backupQuestionVersionExactRepeatDoesNotDuplicateHistoryAcrossRoomReopen"
start = runtime.index(name)
end = runtime.find("\n    @Test", start)
test = runtime[start:end if end >= 0 else len(runtime)]
checks = {
    "test imports a foreign backup row ID": 'id = "backup-version-foreign-id"' in test,
    "test preserves the same question and version slot": "questionId = question.id" in test and "versionNumber = 1" in test,
    "test uses identical historical snapshot content": 'snapshotJson = "same-historical-snapshot"' in test,
    "test validates against persisted Room history": "firstDao.getAllQuestionVersions()" in test and "BackupQuestionVersionRules.validate" in test,
    "test exercises exact-repeat idempotency predicate": "BackupQuestionVersionRules.isAlreadyPresent(importedRepeat, existingHistory)" in test,
    "test skips insertion when history already exists": "if (!BackupQuestionVersionRules.isAlreadyPresent" in test and "upsertQuestionVersion(safeVersion)" in test,
    "test closes and reopens Room": "firstDb.close()" in test and "val reopenedDao = openDatabase().dao()" in test,
    "test proves no duplicate history row was created": "assertEquals(listOf(storedVersion), reopenedDao.getAllQuestionVersions())" in test,
    "production backup restore uses the same idempotency predicate": "snapshotSlot in existingSnapshotSlots" in app,
    "rule matches same slot and snapshot independent of row ID": "current.questionId == incoming.questionId && current.versionNumber == incoming.versionNumber" in rules and "current.snapshotJson == incoming.snapshotJson" in rules,
    "idempotent restore verifier is registered in Android CI": "tools/verify_v32_backup_question_version_idempotent_restore.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
