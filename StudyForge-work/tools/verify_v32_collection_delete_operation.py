#!/usr/bin/env python3
"""Static contract for the centralized, retry-safe collection delete operation."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
database = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
room = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")

def body(source: str, name: str) -> str:
    start = source.index(f"fun {name}()")
    end = source.find("    @Test", start)
    return source[start:] if end < 0 else source[start:end]

success = body(room, "deletingCollectionClearsOnlyMatchingSavedSessionReferencesAcrossModesAfterRoomReopen")
idempotent = body(room, "collectionDeletionOperationIsIdempotentAndPreservesUnrelatedSessionsAfterRoomReopen")
rollback = body(room, "failedCollectionDeletionTransactionRollsBackSavedSessionCleanupAfterRoomReopen")
checks = {
    "Room Transaction is imported": "import androidx.room.Transaction" in database,
    "DAO exposes one atomic collection-delete operation": "@Transaction\n    suspend fun deleteCollectionAndDetachSavedSessions" in database,
    "atomic operation detaches sessions before deleting collection": database.index("clearStudySessionCollection(collectionId)", database.index("suspend fun deleteCollectionAndDetachSavedSessions")) < database.index("deleteCollection(collectionId)", database.index("suspend fun deleteCollectionAndDetachSavedSessions")),
    "UI delegates deletion to the atomic DAO operation": "dao.deleteCollectionAndDetachSavedSessions(collection.id)" in ui,
    "UI no longer duplicates cleanup/delete transaction": "onDelete = { collection -> scope.launch { dao.deleteCollectionAndDetachSavedSessions(collection.id) } }" in ui,
    "success regression calls shared DAO operation": 'firstDao.deleteCollectionAndDetachSavedSessions("fr-delete-shared")' in success,
    "success regression preserves all four study modes": all(f'"{mode}"' in success for mode in ("Practice", "Review", "Forgotten", "Exam")),
    "idempotency regression repeats the same delete": idempotent.count('deleteCollectionAndDetachSavedSessions("fr-idempotent-delete")') == 2,
    "idempotency regression covers an unknown collection ID": 'deleteCollectionAndDetachSavedSessions("fr-idempotent-never-existed")' in idempotent,
    "idempotency regression preserves unrelated saved-session filters": all(token in idempotent for token in ("affected.copy(collectionId = \"\")", "assertEquals(retained, restored[retained.id])", "assertEquals(unrestricted, restored[unrestricted.id])")),
    "idempotency regression preserves only retained membership links": 'QuestionCollectionCrossRef("fr-idempotent-retain-q", "fr-idempotent-retain")' in idempotent and "reopenedDao.getAllLinks()" in idempotent,
    "idempotency regression verifies state after Room reopen": "firstDb.close()" in idempotent and "val reopenedDao = openDatabase().dao()" in idempotent,
    "failure-injection rollback regression remains present": 'throw IllegalStateException("simulated post-delete transaction failure")' in rollback,
    "new verifier is registered in Android CI": "tools/verify_v32_collection_delete_operation.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
