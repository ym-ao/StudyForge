#!/usr/bin/env python3
"""Static contract for saved Forgotten sessions after collection deletion."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
room = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
db = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
name = "deletedCollectionClearsForgottenSessionFilterAcrossRoomReopen"
start = room.index(f"fun {name}()")
end = room.index("    @Test", start)
test = room[start:end]
checks = {
    "Room regression uses a real collection, membership link, and Forgotten preset": all(x in test for x in ("upsertCollection(CollectionEntity(\"fr-delete-collection\"", "QuestionCollectionCrossRef(\"fr-delete-collection-a\"", 'mode = "Forgotten"', 'collectionId = "fr-delete-collection"')),
    "test uses the same atomic collection deletion operation as the app": 'firstDb.dao().deleteCollectionAndDetachSavedSessions("fr-delete-collection")' in test or 'firstDao.deleteCollectionAndDetachSavedSessions("fr-delete-collection")' in test,
    "collection deletion preserves the saved preset while clearing only its collection criterion": 'assertEquals(preset.copy(collectionId = ""), restored)' in test,
    "test closes and reopens Room before reading the saved preset": "firstDb.close()" in test and "val reopenedDao = openDatabase().dao()" in test,
    "deleted collection is absent after reopening": "reopenedDao.getAllCollections().isEmpty()" in test,
    "restored Forgotten query retains subject chapter tag difficulty status performance and limit": all(token in test for token in ("subject = restored.subject", "chapter = restored.chapter", "tag = restored.tag", "difficulty = restored.difficulty", "status = restored.status", "performance = restored.performance", "limit = restored.questionLimit")),
    "collection cleanup DAO clears the saved session reference": "suspend fun clearStudySessionCollection(collectionId: String)" in db and "SET collectionId = '' WHERE collectionId = :collectionId" in db,
    "app delegates collection deletion to the shared atomic DAO operation": "dao.deleteCollectionAndDetachSavedSessions(collection.id)" in app,
    "restored queue contains matching lapsed questions across collections only": 'listOf("fr-delete-collection-a", "fr-delete-collection-b")' in test and 'id = "fr-delete-collection-c"' in test,
    "test is registered in Android CI": "tools/verify_v32_forgotten_deleted_collection_recovery.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
