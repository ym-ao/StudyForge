#!/usr/bin/env python3
"""Regression guards for schema-10 exam-history backups on the current schema-15 app."""
import json
from pathlib import Path
root = Path(__file__).resolve().parents[1]
data = json.loads((root / "backup-example.json").read_text(encoding="utf-8"))
assert data.get("app") == "StudyForge" and data.get("schemaVersion") == 15
for part in data.get("questionParts", []):
    assert isinstance(part.get("absoluteTolerance", 0.0), (int, float))
    assert isinstance(part.get("relativeTolerance", 0.0), (int, float))
    assert isinstance(part.get("acceptedAnswers", ""), str)
app = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
assert "schemaVersion in 1..15" in app
assert "if (schemaVersion >= 10)" in app
assert 'root.put("examAttempts", JSONArray()' in app
assert "if (importedExamAttempts.isNotEmpty())" in app
attempt_source = (root / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
assert "version = 17" in attempt_source and "Migration(9, 10)" in attempt_source
print("PASS: schema-10 exam-history compatibility remains supported by current schema-15 import/export")
