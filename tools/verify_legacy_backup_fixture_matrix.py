#!/usr/bin/env python3
"""Validate representative historical backup fixtures against importer compatibility rules."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FIXTURES = ROOT / "tools/fixtures/legacy_backups"
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
MATRIX = {
    1: {"question_defaults": {"easeFactor": 2.5, "type": "Flashcard", "optionsJson": "[]"}},
    5: {"question_defaults": {"easeFactor": 2.35, "learningStepIndex": 2}},
    9: {"collections": True, "links": True, "question_fields": ("fsrsStability", "fsrsDifficulty", "difficulty", "exam")},
    11: {"unsupported_absent": ("questionVersions",), "supported_present": ("examAttempts",)},
    14: {"question_fields": ("sourceTitle", "sourceDetail"), "preset_fields": ("sourceTitle", "sourceDetail")},
}
checks = {}
for version, expectations in MATRIX.items():
    path = FIXTURES / f"schema-{version}.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    checks[f"schema {version} fixture identifies StudyForge and its exact version"] = data.get("app") == "StudyForge" and data.get("schemaVersion") == version
    checks[f"schema {version} fixture contains at least one stable-ID question"] = bool(data.get("questions")) and all(q.get("id") for q in data["questions"])
    for field in expectations.get("question_fields", ()):
        checks[f"schema {version} preserves representative question field {field}"] = field in data["questions"][0]
    for field, expected in expectations.get("question_defaults", {}).items():
        checks[f"schema {version} records legacy/default boundary {field}"] = data["questions"][0].get(field, expected) == expected
    for field in expectations.get("preset_fields", ()):
        checks[f"schema {version} includes preset compatibility field {field}"] = field in data["savedFilterPresets"][0]
    for field in expectations.get("supported_present", ()):
        checks[f"schema {version} fixture includes supported {field}"] = field in data
    for field in expectations.get("unsupported_absent", ()):
        checks[f"schema {version} does not claim unsupported {field}"] = field not in data
    for field in ("collections", "links"):
        if expectations.get(field):
            checks[f"schema {version} fixture includes {field} relationship data"] = bool(data.get(field))

checks.update({
    "importer accepts every schema from 1 through 15": "schemaVersion in 1..15" in APP,
    "pre-FSRS backups preserve existing FSRS state": "fsrsStability = if (schemaVersion < 3) existing.fsrsStability" in APP and "fsrsDifficulty = if (schemaVersion < 3) existing.fsrsDifficulty" in APP,
    "pre-schema-13 backups preserve existing provenance": "sourceTitle = if (schemaVersion < 13) existing.sourceTitle" in APP and "sourceDetail = if (schemaVersion < 13) existing.sourceDetail" in APP,
    "schema-14 imports do not assume schema-15 date bounds": all(f'{field} = if (schemaVersion < 15) existing?.{field}.orEmpty()' in APP for field in ("createdAfter", "createdBefore", "updatedAfter", "updatedBefore")),
    "required question array is rejected when absent or wrongly typed": 'root.optJSONArray("questions")\n        ?: error("Backup question list is missing or invalid")' in APP,
    "optional historical arrays retain empty-array fallback": all(f'optJSONArray("{field}") ?: JSONArray()' in APP for field in ("collections", "links", "reviewLogs", "tags", "savedFilterPresets")),
})
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
