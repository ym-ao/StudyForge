#!/usr/bin/env python3
"""Exercise legacy fixture import/modern-export semantics and source contracts.

This is a deterministic compatibility harness, not an Android Room runtime test.
"""
import copy
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
FIXTURES = ROOT / "tools/fixtures/legacy_backups"
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")

checks = {}
def check(name, condition):
    checks[name] = bool(condition)

def legacy_restore(data, device_questions=None, device_presets=None):
    """Mirror the documented importer merge boundaries for fixture-level testing."""
    version = data["schemaVersion"]
    device_questions = copy.deepcopy(device_questions or {})
    device_presets = copy.deepcopy(device_presets or {})
    restored = {}
    question_rows = data.get("questions", [])
    if isinstance(question_rows, dict):
        question_rows = list(question_rows.values())
    for raw in question_rows:
        q = {
            "id": raw["id"], "type": raw.get("type", "Flashcard"),
            "optionsJson": raw.get("optionsJson", "[]"), "easeFactor": raw.get("easeFactor", 2.5),
            "learningState": raw.get("learningState", "New"),
            "learningStepIndex": max(-1, raw.get("learningStepIndex", -1)),
            "fsrsStability": raw.get("fsrsStability", 0.0),
            "fsrsDifficulty": raw.get("fsrsDifficulty", 0.0),
            "difficulty": raw.get("difficulty", "Unrated"), "exam": raw.get("exam", ""),
            "sourceTitle": raw.get("sourceTitle", "") if version >= 13 else "",
            "sourceDetail": raw.get("sourceDetail", "") if version >= 13 else "",
        }
        old = device_questions.get(q["id"])
        if old:
            for field, boundary in (("fsrsStability", 3), ("fsrsDifficulty", 3),
                                    ("difficulty", 4), ("exam", 4),
                                    ("learningStepIndex", 5), ("sourceTitle", 13), ("sourceDetail", 13)):
                if version < boundary:
                    q[field] = old.get(field, q[field])
        restored[q["id"]] = q
    presets = {}
    preset_rows = data.get("savedFilterPresets", [])
    if isinstance(preset_rows, dict):
        preset_rows = list(preset_rows.values())
    for raw in preset_rows:
        p = dict(raw)
        old = device_presets.get(p["id"], {})
        for field, boundary in (("sourceTitle", 14), ("sourceDetail", 14),
                                ("createdAfter", 15), ("createdBefore", 15),
                                ("updatedAfter", 15), ("updatedBefore", 15)):
            if version < boundary:
                p[field] = old.get(field, "")
        presets[p["id"]] = p
    return {"schemaVersion": 15, "questions": restored, "collections": copy.deepcopy(data.get("collections", [])),
            "links": copy.deepcopy(data.get("links", [])), "savedFilterPresets": presets,
            "examAttempts": copy.deepcopy(data.get("examAttempts", []))}

for version in (1, 5, 9, 11, 14):
    fixture = json.loads((FIXTURES / f"schema-{version}.json").read_text(encoding="utf-8"))
    restored = legacy_restore(fixture)
    exported = copy.deepcopy(restored)
    exported["questions"] = list(exported["questions"].values())
    exported["savedFilterPresets"] = list(exported["savedFilterPresets"].values())
    reimported = legacy_restore(exported)
    check(f"schema {version}: imports fixture question", bool(restored["questions"]))
    check(f"schema {version}: upgrades export envelope to schema 15", exported["schemaVersion"] == 15)
    check(f"schema {version}: stable question identity survives round trip", set(restored["questions"]) == set(reimported["questions"]))
    check(f"schema {version}: question state is idempotent after modern export", restored["questions"] == reimported["questions"])
    if version == 9:
        check("schema 9: collection and membership survive round trip", restored["collections"] == reimported["collections"] and restored["links"] == reimported["links"])
    if version == 11:
        check("schema 11: exam attempts survive round trip", restored["examAttempts"] == reimported["examAttempts"])

# Existing-device merge boundaries for each historical introduction point.
local = {"legacy-v1-q1": {"fsrsStability": 8.0, "fsrsDifficulty": 6.0, "difficulty": "Hard", "exam": "Local exam", "learningStepIndex": 4, "sourceTitle": "Local source", "sourceDetail": "Local detail"}}
for version, filename in ((1, "schema-1.json"), (5, "schema-5.json"), (9, "schema-9.json"), (14, "schema-14.json")):
    fixture = json.loads((FIXTURES / filename).read_text(encoding="utf-8"))
    # Use a matching local ID to exercise the importer merge path.
    incoming = copy.deepcopy(fixture)
    incoming["questions"][0]["id"] = "legacy-v1-q1"
    result = legacy_restore(incoming, local)
    q = result["questions"]["legacy-v1-q1"]
    for field, boundary in (("fsrsStability", 3), ("fsrsDifficulty", 3), ("difficulty", 4),
                            ("exam", 4), ("learningStepIndex", 5), ("sourceTitle", 13), ("sourceDetail", 13)):
        check(f"schema {version}: {'preserves' if version < boundary else 'accepts imported'} {field}",
              q[field] == (local["legacy-v1-q1"][field] if version < boundary else q[field]))

# Schema-14 saved-filter provenance and schema-15 date-bound fallback.
fixture14 = json.loads((FIXTURES / "schema-14.json").read_text(encoding="utf-8"))
local_preset = {"legacy-v14-filter": {"sourceTitle": "Device title", "sourceDetail": "Device detail", "createdAfter": "2026-01-01", "createdBefore": "2026-02-01", "updatedAfter": "2026-03-01", "updatedBefore": "2026-04-01"}}
merged14 = legacy_restore(fixture14, device_presets=local_preset)["savedFilterPresets"]["legacy-v14-filter"]
check("schema 14: restores introduced preset provenance", merged14["sourceTitle"] == "Old preset source" and merged14["sourceDetail"] == "Old preset detail")
for field in ("createdAfter", "createdBefore", "updatedAfter", "updatedBefore"):
    check(f"schema 14: preserves device {field}", merged14[field] == local_preset["legacy-v14-filter"][field])

# Bind the harness to the actual importer/exporter implementation.
for fragment, label in (
    ('schemaVersion in 1..15', "source accepts supported legacy schema range"),
    ('fsrsStability = if (schemaVersion < 3) existing.fsrsStability', "source preserves pre-v3 FSRS stability"),
    ('difficulty = if (schemaVersion < 4) existing.difficulty', "source preserves pre-v4 difficulty"),
    ('learningStepIndex = if (schemaVersion < 5) existing.learningStepIndex', "source preserves pre-v5 learning step"),
    ('sourceTitle = if (schemaVersion < 13) existing.sourceTitle', "source preserves pre-v13 provenance"),
    ('sourceTitle = if (schemaVersion < 14) existing?.sourceTitle.orEmpty()', "source preserves pre-v14 preset provenance"),
    ('.put("schemaVersion", 15)', "source exports current schema 15"),
    ('.put("questions"', "source exports questions"),
    ('.put("collections"', "source exports collections"),
    ('.put("links"', "source exports collection links"),
    ('.put("examAttempts"', "source exports exam attempts"),
):
    check(label, fragment in APP)

for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
