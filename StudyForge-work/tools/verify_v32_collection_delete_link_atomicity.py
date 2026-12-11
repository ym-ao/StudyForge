#!/usr/bin/env python3
"""Static contract for collection-delete membership-link atomicity."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
room = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
success_name = "deletingCollectionClearsOnlyMatchingSavedSessionReferencesAcrossModesAfterRoomReopen"
rollback_name = "failedCollectionDeletionTransactionRollsBackSavedSessionCleanupAfterRoomReopen"

def body(name: str) -> str:
    start = room.index(f"fun {name}()")
    end = room.index("    @Test", start)
    return room[start:end]

success = body(success_name)
rollback = body(rollback_name)
checks = {
    "successful delete starts with real shared and retained collections": all(token in success for token in ('CollectionEntity("fr-delete-shared"', 'CollectionEntity("fr-delete-retained"')),
    "successful delete creates questions and real membership links": all(token in success for token in ('fr-delete-linked-shared', 'fr-delete-linked-retained', 'firstDao.insertLinks')),
    "all four saved-session modes are covered": all(f'"{mode}"' in success for mode in ("Practice", "Review", "Forgotten", "Exam")),
    "only matching collection references are cleared": 'preset.copy(collectionId = "")' in success and 'assertEquals(retained, restored[retained.id])' in success and 'assertEquals(unrestricted, restored[unrestricted.id])' in success,
    "successful deletion uses the centralized Room transaction": 'firstDao.deleteCollectionAndDetachSavedSessions("fr-delete-shared")' in success,
    "successful deletion cascades only the deleted collection links": 'QuestionCollectionCrossRef("fr-delete-linked-retained", "fr-delete-retained")' in success and "reopenedDao.getAllLinks()" in success,
    "success path closes and reopens Room": "firstDb.close()" in success and "val reopenedDao = openDatabase().dao()" in success,
    "rollback path creates a linked question": "fr-rollback-linked-question" in rollback and "firstDao.insertLinks" in rollback,
    "rollback deletes collection before injecting failure": rollback.index('firstDao.deleteCollection("fr-rollback-collection")') < rollback.index('throw IllegalStateException("simulated post-delete transaction failure")'),
    "rollback restores exact saved preset and collection": "assertEquals(preset, reopenedDao.getAllStudySessionPresets().single())" in rollback and 'reopenedDao.getAllCollections()' in rollback,
    "rollback restores cascade-deleted membership link": 'QuestionCollectionCrossRef("fr-rollback-linked-question", "fr-rollback-collection")' in rollback and "reopenedDao.getAllLinks()" in rollback,
    "rollback path verifies durability after Room reopen": "firstDb.close()" in rollback and "val reopenedDao = openDatabase().dao()" in rollback,
    "atomicity regression is registered in Android CI": "tools/verify_v32_collection_delete_link_atomicity.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
