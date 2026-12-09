#!/usr/bin/env python3
"""Static source contract for saved Study session lifecycle observation."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
room = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
db = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
start = room.index("fun savedStudySessionsObserveCreateRenameAndDeleteWithStableIds()")
end = room.index("    @Test", start)
test = room[start:end]
checks = {
    "Room runtime test covers saved-session create, rename and delete": all(token in test for token in ("upsertStudySessionPreset(evening)", "upsertStudySessionPreset(morning)", "upsertStudySessionPreset(renamed)", 'deleteStudySessionPreset("session-evening")')),
    "Saved-session observation is checked after each lifecycle operation": test.count("observeStudySessionPresets().first()") == 3,
    "Create observation verifies deterministic case-insensitive name order": 'listOf("session-evening", "session-morning")' in test and 'ORDER BY name COLLATE NOCASE' in db,
    "Rename preserves the saved-session primary key": 'afterRename.map { it.id }' in test and 'listOf("session-morning", "session-evening")' in test,
    "Rename preserves creation time and updates modification time": 'assertEquals(100L, afterRename.first().createdAt)' in test and 'assertEquals(300L, afterRename.first().updatedAt)' in test,
    "Forgotten mode and its session configuration survive rename": 'assertEquals("Forgotten", afterRename.first().mode)' in test,
    "Delete observation removes only the selected preset": 'assertEquals(listOf("session-morning"), afterDelete.map { it.id })' in test,
    "DAO exposes reactive saved-session observation": 'fun observeStudySessionPresets(): Flow<List<StudySessionPresetEntity>>' in db,
    "Lifecycle verifier is wired into Android CI": 'tools/verify_v32_saved_session_lifecycle.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
