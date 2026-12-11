#!/usr/bin/env python3
"""Regression guards for schema-12 question-version backups on the current schema-15 app."""
import json
from pathlib import Path
root = Path(__file__).resolve().parents[1]
data = json.loads((root / "backup-example.json").read_text(encoding="utf-8"))
assert data.get("app") == "StudyForge" and data.get("schemaVersion") == 15
assert isinstance(data.get("questionVersions"), list)
app = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
assert "schemaVersion in 1..15" in app
assert '.put("schemaVersion", 15)' in app
assert 'root.put("questionVersions", JSONArray()' in app
assert 'if (schemaVersion >= 12)' in app
assert 'BackupQuestionVersionRules.validateAgainstIdentityRows(importedQuestionVersions, relevantQuestionVersionRows)' in app
assert 'BackupQuestionVersionRules.orderedForRestore(importedQuestionVersions)' in app
assert 'dao.insertQuestionVersions(versionsToInsert)' in app
rules = (root / "app/src/main/java/com/studyforge/app/data/QuestionVersionRules.kt").read_text(encoding="utf-8")
assert "fsrsStability" not in rules and "reviewCount" not in rules
print("PASS: schema-12 question-version history remains supported by current schema-15 import/export")
