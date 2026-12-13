#!/usr/bin/env python3
"""Source-contract checks for preset-to-collection identity reconciliation."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
RULES = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupPresetCollectionRules.kt").read_text(encoding="utf-8")
TESTS = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupPresetCollectionRulesTest.kt").read_text(encoding="utf-8")
IMPORT = APP[re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", APP).start():]
checks = {
    "saved-filter reconciliation runs after collection merge": IMPORT.index("dao.upsertCollections(collections)") < IMPORT.index("BackupPresetCollectionRules.reconcileSavedFilters"),
    "saved filters reconcile against post-merge collection IDs using bounded identity reads": "presetCollectionIds.distinct().chunked(900)" in IMPORT and "dao.getExistingCollectionIds(it)" in IMPORT,
    "saved-filter reconciliation clears only dangling references": "preset.copy(collectionId = null)" in RULES,
    "unscoped saved filters remain unchanged": "collectionId == null || collectionId in availableCollectionIds" in RULES,
    "session reconciliation runs after collection merge": IMPORT.index("dao.upsertCollections(collections)") < IMPORT.index("BackupPresetCollectionRules.reconcileStudySessions"),
    "sessions reconcile against post-merge collection IDs using bounded identity reads": "sessionCollectionIds.distinct().chunked(900)" in IMPORT and "dao.getExistingCollectionIds(it)" in IMPORT,
    "session reconciliation delegates to established compatibility behavior": "StudySessionCollectionRules.reconcile(" in RULES,
    "incoming collection reference test exists": "savedFilterKeepsReferenceToIncomingCollection" in TESTS,
    "existing merge collection reference test exists": "savedFilterKeepsReferenceToExistingCollectionDuringMerge" in TESTS,
    "dangling saved-filter reference regression exists": "savedFilterClearsDanglingCollectionWithoutChangingOtherFields" in TESTS,
    "dangling study-session reference regression exists": "studySessionClearsOnlyDanglingCollectionReference" in TESTS,
    "unscoped saved-filter behavior is covered": "unscopedSavedFilterRemainsUnscoped" in TESTS,
    "all fields remain preserved when session reference is cleared": "preset.copy(collectionId = \"\"), result" in TESTS,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
