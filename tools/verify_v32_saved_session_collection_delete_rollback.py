#!/usr/bin/env python3
"""Static contract for atomic rollback of saved-session collection cleanup."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
room = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
db = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
name = "failedCollectionDeletionTransactionRollsBackSavedSessionCleanupAfterRoomReopen"
start = room.index(f"fun {name}()")
end = room.index("    @Test", start)
test = room[start:end]
checks = {
    "regression uses a real saved Forgotten session and collection": all(token in test for token in ('CollectionEntity("fr-rollback-collection"', 'mode = "Forgotten"', 'collectionId = "fr-rollback-collection"')),
    "preset includes non-collection filters and timestamps to detect unintended mutation": all(token in test for token in ('subject = "Physics"', 'chapter = "Waves"', 'tag = "revision"', 'difficulty = "Hard"', 'exam = "Final"', 'questionType = "Flashcard"', 'status = "Verified"', 'performance = "Weak"', 'questionLimit = 23', 'createdAt = 7_000L', 'updatedAt = 8_000L')),
    "cleanup occurs inside a Room transaction": "firstDb.withTransaction" in test and "firstDao.clearStudySessionCollection" in test,
    "failure is injected after both reference cleanup and collection deletion": test.index("firstDao.clearStudySessionCollection") < test.index('firstDao.deleteCollection("fr-rollback-collection")') < test.index('throw IllegalStateException("simulated post-delete transaction failure")'),
    "test confirms the injected failure was caught": "transactionFailed = true" in test and 'assertTrue("the injected transaction failure must be observed", transactionFailed)' in test,
    "database is closed and reopened before persistence assertions": "firstDb.close()" in test and "val reopenedDao = openDatabase().dao()" in test,
    "saved session remains byte-for-byte equivalent after rollback": "assertEquals(preset, reopenedDao.getAllStudySessionPresets().single())" in test,
    "collection remains present after rollback": "val collection = CollectionEntity(\"fr-rollback-collection\", \"Rollback collection\")" in test and "listOf(collection)" in test and "reopenedDao.getAllCollections()" in test,
    "foreign-key cascade membership deletion is also rolled back": 'QuestionCollectionCrossRef("fr-rollback-linked-question", "fr-rollback-collection")' in test and "reopenedDao.getAllLinks()" in test,
    "DAO cleanup remains scoped to the selected collection ID": "SET collectionId = '' WHERE collectionId = :collectionId" in db,
    "rollback regression is registered in Android CI": "tools/verify_v32_saved_session_collection_delete_rollback.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
