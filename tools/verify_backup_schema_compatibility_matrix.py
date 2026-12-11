#!/usr/bin/env python3
"""Static compatibility matrix for every supported StudyForge backup schema (1..15)."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
EXAMPLE = json.loads((ROOT / "backup-example.json").read_text(encoding="utf-8"))
WORKFLOW = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
checks = {
    "current export remains schema 15": EXAMPLE.get("schemaVersion") == 15 and '.put("schemaVersion", 15)' in APP,
    "import accepts every historical schema from 1 through 15": "schemaVersion in 1..15" in APP,
    "schema 1 baseline question fields remain optional-safe": 'o.optString("type", "Flashcard")' in APP and 'o.optString("optionsJson", "[]")' in APP,
    "schema 2 baseline defaults remain present": 'o.optDouble("easeFactor", 2.5)' in APP,
    "schema 3 FSRS values preserve existing values for older imports": "fsrsStability = if (schemaVersion < 3) existing.fsrsStability" in APP and "fsrsDifficulty = if (schemaVersion < 3) existing.fsrsDifficulty" in APP,
    "schema 4 difficulty and exam preserve existing values for older imports": "difficulty = if (schemaVersion < 4) existing.difficulty" in APP and "exam = if (schemaVersion < 4) existing.exam" in APP,
    "schema 5 learning step preserves existing value for older imports": "learningStepIndex = if (schemaVersion < 5) existing.learningStepIndex" in APP,
    "schema 6 saved filter presets are gated": "if (schemaVersion >= 6 && savedPresets.isNotEmpty())" in APP,
    "schema 7 tags are gated": "if (schemaVersion >= 7 && importedTags.isNotEmpty())" in APP,
    "schema 8 rich content and parts are gated": "if (schemaVersion >= 8) {" in APP and "schemaVersion >= 8 && contentBlocksPayloadComplete && incomingBlocks != oldBlocks" in APP,
    "schema 9 remains inside supported legacy range": "schemaVersion in 1..15" in APP,
    "schema 10 exam attempts are gated": "if (schemaVersion >= 10)" in APP and 'root.put("examAttempts", JSONArray()' in APP,
    "schema 11 remains inside supported legacy range": "schemaVersion in 1..15" in APP,
    "schema 12 question versions are gated": "if (schemaVersion >= 12)" in APP and 'root.put("questionVersions", JSONArray()' in APP,
    "schema 13 question provenance is gated on import": 'sourceTitle = if (schemaVersion >= 13)' in APP and 'sourceDetail = if (schemaVersion >= 13)' in APP,
    "schema 13 provenance is preserved on older merges": "sourceTitle = if (schemaVersion < 13) existing.sourceTitle" in APP and "sourceDetail = if (schemaVersion < 13) existing.sourceDetail" in APP,
    "schema 14 saved-filter provenance is gated": "sourceTitle = if (schemaVersion < 14) existing?.sourceTitle.orEmpty()" in APP and "sourceDetail = if (schemaVersion < 14) existing?.sourceDetail.orEmpty()" in APP,
    "schema 15 saved-filter date bounds are gated": all(f'{field} = if (schemaVersion < 15) existing?.{field}.orEmpty()' in APP for field in ("createdAfter", "createdBefore", "updatedAfter", "updatedBefore")),
    "legacy schema imports do not clear existing FSRS state": "fsrsStability = if (schemaVersion < 3) existing.fsrsStability" in APP,
    "legacy schema imports do not clear newer question provenance": "sourceTitle = if (schemaVersion < 13) existing.sourceTitle" in APP,
    "legacy schema imports do not clear newer saved-filter date filters": "createdAfter = if (schemaVersion < 15) existing?.createdAfter.orEmpty()" in APP,
    "backup export snapshots are read transactionally": "val snapshot = database.withTransaction" in APP,
    "backup export includes rich content": 'root.put("contentBlocks", JSONArray()' in APP and 'root.put("questionParts", JSONArray()' in APP,
    "backup export includes collection membership and review history": 'root.put("links", JSONArray()' in APP and 'root.put("reviewLogs", JSONArray()' in APP,
    "backup export includes sessions and saved filters": 'root.put("studySessionPresets", JSONArray()' in APP and 'root.put("savedFilterPresets", JSONArray()' in APP,
    "backup export includes exams and question versions": 'root.put("examAttempts", JSONArray()' in APP and 'root.put("questionVersions", JSONArray()' in APP,
    "schema compatibility verifier is registered in Android CI": "tools/verify_backup_schema_compatibility_matrix.py" in WORKFLOW,
    "legacy schema-10 verifier is registered in Android CI": "tools/verify_backup_schema_10.py" in WORKFLOW,
    "legacy schema-12 verifier is registered in Android CI": "tools/verify_backup_schema_12.py" in WORKFLOW,
    "legacy schema-13 verifier is registered in Android CI": "tools/verify_backup_schema_13.py" in WORKFLOW,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
