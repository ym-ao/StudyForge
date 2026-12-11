#!/usr/bin/env python3
"""Source-contract checks for advanced backup preflight integrity (V3.2 Batch 21)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupAdvancedIntegrityRules.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupAdvancedIntegrityRulesTest.kt").read_text()
checks = {
    "backup preflight has one canonical advanced-record validator": "fun validate(" in rules,
    "duplicate question IDs are rejected": '"Duplicate question ID:' in rules,
    "duplicate content-block IDs are rejected": '"Duplicate content-block ID:' in rules,
    "orphaned content blocks are rejected": "it.questionId !in questionIds" in rules and "Content block" in rules,
    "duplicate content-block positions are rejected": '"Duplicate content-block position' in rules,
    "orphaned multipart parts are rejected": "Question part" in rules and "questionParts.firstOrNull" in rules,
    "duplicate multipart positions are rejected": '"Duplicate question-part position' in rules,
    "orphaned question versions are rejected": "questionVersions.firstOrNull { it.questionId !in questionIds }" in rules,
    "duplicate question-version IDs are rejected": '"Duplicate question-version ID:' in rules,
    "preflight runs before the import transaction": app.find("BackupAdvancedIntegrityRules.validate(questions") < app.find("database.withTransaction", app.find("BackupAdvancedIntegrityRules.validate(questions")),
    "preflight failures identify backup integrity context": '"Backup advanced-content integrity check failed:' in app,
    "valid, duplicate, orphan, and position regression cases exist": all(x in tests for x in ("validAdvancedRecordsPassPreflight", "duplicateQuestionIdsAreRejected", "orphanedAdvancedRecordsAreRejected", "duplicateAdvancedIdsAndPositionsAreRejected", "duplicateQuestionVersionIdsAreRejected")),
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
