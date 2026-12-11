#!/usr/bin/env python3
"""Static contract for saved-session collection-reference backup reconciliation."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/StudySessionCollectionRules.kt").read_text(encoding="utf-8")
backup_rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupPresetCollectionRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/StudySessionCollectionRulesTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
checks = {
    "restore reconciliation is a dedicated domain rule": "object StudySessionCollectionRules" in rules,
    "valid references use stable collection IDs": "collectionId in availableCollectionIds" in rules,
    "missing references are safely cleared": 'preset.copy(collectionId = "")' in rules,
    "unrestricted presets remain unchanged": "collectionId.isBlank()" in rules,
    "reconciliation preserves every unrelated preset field via copy": "preset.copy(collectionId = \"\")" in rules,
    "backup restore obtains only referenced IDs after collection import": app.index("dao.upsertCollections(collections)") < app.index("val sessionCollectionIds = importedSessionPresets.map { it.collectionId }") and "sessionCollectionIds.distinct().chunked(900)" in app and "dao.getExistingCollectionIds(it)" in app,
    "backup restore uses the shared reconciliation rule": "BackupPresetCollectionRules.reconcileStudySessions(importedSessionPresets, validSessionCollectionIds)" in app and "StudySessionCollectionRules.reconcile(" in backup_rules,
    "backup still exports collection IDs": '.put("collectionId", preset.collectionId)' in app,
    "rename-compatible stable-ID behavior is tested": 'collectionId = "collection-stable-id"' in tests and 'setOf("collection-stable-id")' in tests,
    "missing collection recovery is tested": 'collectionId = "deleted-id"' in tests and 'copy(collectionId = "")' in tests,
    "name matching is explicitly rejected": "DoesNotMatchCollectionNames" in tests and 'setOf("physics-id")' in tests,
    "idempotent reconciliation is tested": "assertEquals(once, twice)" in tests,
    "verifier is registered in Android CI": "tools/verify_v32_saved_session_collection_restore.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
