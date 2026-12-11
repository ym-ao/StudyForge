#!/usr/bin/env python3
"""Static contract for collection deletion across saved-session modes."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
room = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
db = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
name = "deletingCollectionClearsOnlyMatchingSavedSessionReferencesAcrossModesAfterRoomReopen"
start = room.index(f"fun {name}()")
end = room.index("    @Test", start)
test = room[start:end]
checks = {
    "regression covers Practice Review Forgotten and Exam presets": all(f'"{mode}"' in test for mode in ("Practice", "Review", "Forgotten", "Exam")),
    "matching presets all reference the collection being deleted": 'collectionId = "fr-delete-shared"' in test,
    "unrelated collection preset is retained": 'collectionId = "fr-delete-retained"' in test and "assertEquals(retained, restored[retained.id])" in test,
    "unrestricted preset is retained unchanged": "assertEquals(unrestricted, restored[unrestricted.id])" in test,
    "all non-collection criteria and timestamps are populated for affected presets": all(token in test for token in ("subject = \"Physics\"", "chapter = \"Motion\"", "topic = \"Kinematics\"", "tag = \"core\"", "difficulty = \"Hard\"", "exam = \"MDCAT\"", "questionType = \"Numerical\"", "status = \"Verified\"", "performance = \"Weak\"", "createdAt = 1_000L + index", "updatedAt = 2_000L + index")),
    "deletion and reference cleanup use the shared atomic DAO operation": 'firstDao.deleteCollectionAndDetachSavedSessions("fr-delete-shared")' in test,
    "Room is closed and reopened before assertions": "firstDb.close()" in test and "val reopenedDao = openDatabase().dao()" in test,
    "only matching collection references are cleared": "preset.copy(collectionId = \"\"), restored[preset.id]" in test,
    "deleted collection is absent while retained collection remains": 'listOf("fr-delete-retained")' in test,
    "DAO cleanup is scoped to the deleted collection ID": "SET collectionId = '' WHERE collectionId = :collectionId" in db,
    "app delegates to the shared atomic DAO operation": "dao.deleteCollectionAndDetachSavedSessions(collection.id)" in app,
    "verifier is registered in Android CI": "tools/verify_v32_saved_session_collection_delete_scope.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
