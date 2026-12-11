#!/usr/bin/env python3
"""Static contract for deterministic ordering of restored question-version history."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupQuestionVersionRules.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
unit = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupQuestionVersionRulesTest.kt").read_text(encoding="utf-8")
runtime = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
name = "backupQuestionVersionsRestoreInHistoricalOrderRegardlessOfPayloadOrderAcrossRoomReopen"
start = runtime.index(name)
end = runtime.find("\n    @Test", start)
test = runtime[start:end if end >= 0 else len(runtime)]
checks = {
    "restore ordering helper exists": "fun orderedForRestore(incoming: List<QuestionVersionEntity>)" in rules,
    "ordering groups by question identity": "compareBy<QuestionVersionEntity> { it.questionId }" in rules,
    "ordering preserves ascending historical version number": ".thenBy { it.versionNumber }" in rules,
    "ordering has saved-time and stable-ID tie breakers": ".thenBy { it.savedAt }" in rules and ".thenBy { it.id }" in rules,
    "production restore consumes deterministic ordering": "BackupQuestionVersionRules.orderedForRestore(importedQuestionVersions).forEach" in app,
    "unit test covers unordered multi-question payload": "ordersBackupVersionsByQuestionAndHistoricalVersionNotPayloadOrder" in unit,
    "unit test covers deterministic tie breakers": "orderingUsesSavedAtThenStableIdAsDeterministicTieBreakers" in unit,
    "Room regression starts with a local conflicting version": 'snapshotJson = "local-version-one"' in test,
    "Room regression imports versions in deliberately scrambled order": '"backup-order-v3"' in test and '"backup-order-v1"' in test and '"backup-order-v2"' in test,
    "Room regression uses production ordering helper": "BackupQuestionVersionRules.orderedForRestore(imported)" in test,
    "Room regression closes and reopens database": "firstDb.close()" in test and "val reopenedDao = openDatabase().dao()" in test,
    "Room regression verifies preserved historical sequence": 'listOf("local-version-one", "backup-version-one", "backup-version-two", "backup-version-three")' in test,
    "ordering verifier is registered in Android CI": "tools/verify_v32_backup_question_version_restore_order.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
