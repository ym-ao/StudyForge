#!/usr/bin/env python3
"""V3.2 Batch 23 static checks for advanced backup round-trip acceptance."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupAdvancedIntegrityRules.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupAdvancedIntegrityRulesTest.kt").read_text()
checks = {
    "question-version IDs remain unique": 'duplicate(questionVersions.map { it.id })' in rules,
    "question versions must reference imported questions": 'it.questionId !in questionIds' in rules,
    "question-version numbers must be positive": 'it.versionNumber < 1' in rules,
    "per-question version numbers must be unique": 'it.questionId to it.versionNumber' in rules,
    "duplicate version number regression exists": 'duplicateQuestionVersionNumbersAndInvalidNumbersAreRejected' in tests,
    "version-number rejection has exact assertions": 'Duplicate question-version number 2 for question q1' in tests and 'has an invalid version number' in tests,
    "export reads question versions in one Room snapshot": 'questionVersions = dao.getAllQuestionVersions()' in app and 'val snapshot = database.withTransaction' in app,
    "export writes question-version identity and snapshot": all(x in app for x in ('.put("questionVersions"', '.put("questionId", version.questionId)', '.put("versionNumber", version.versionNumber)', '.put("snapshotJson", version.snapshotJson)')),
    "export writes Exam history item snapshots": '.put("itemsJson", attempt.itemsJson)' in app,
    "import validates question-version snapshots": 'QuestionVersionRules.validateSnapshot(snapshot, questionId)' in app,
    "import validates cross-record advanced integrity before transaction": app.find('BackupAdvancedIntegrityRules.validate(questions, importedContentBlocks, importedQuestionParts, importedQuestionVersions)') < app.find('database.withTransaction', app.find('BackupAdvancedIntegrityRules.validate(questions, importedContentBlocks, importedQuestionParts, importedQuestionVersions)')),
    "import validates Exam history snapshots before transaction": app.find('ExamAttemptSnapshotRules.validate(itemSnapshots)') < app.find('database.withTransaction', app.find('ExamAttemptSnapshotRules.validate(itemSnapshots)')),
    "backup schema remains 15": '.put("schemaVersion", 15)' in app and 'schemaVersion in 1..15' in app,
}
for label, passed in checks.items(): print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
