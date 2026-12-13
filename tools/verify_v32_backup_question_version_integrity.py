#!/usr/bin/env python3
"""Static contract for idempotent, identity-safe question-version restore."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupQuestionVersionRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupQuestionVersionRulesTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
transaction = app[app.index("database.withTransaction {", re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start()):]
checks = {
    "dedicated question-version identity rules exist": "object BackupQuestionVersionRules" in rules,
    "blank version IDs are rejected": 'it.id.isBlank()' in rules,
    "blank question IDs are rejected": 'it.questionId.isBlank()' in rules,
    "invalid version numbers are rejected": 'it.versionNumber < 1' in rules,
    "duplicate incoming IDs are rejected": 'duplicate question-version ID' in rules,
    "duplicate incoming question/version slots are rejected": 'duplicate question-version number' in rules,
    "stable ID cannot be reassigned": 'conflicts with an existing version identity' in rules,
    "stable ID historical content cannot be overwritten": 'conflicting historical content' in rules,
    "exact repeats are recognized": 'isAlreadyPresent' in rules,
    "new and exact repeat cases have JVM coverage": 'acceptsNewAndExactRepeatedVersions' in tests,
    "blank and duplicate identity cases have JVM coverage": 'rejectsBlankAndDuplicateIncomingIdentities' in tests,
    "identity and content conflicts have JVM coverage": 'rejectsStableIdReassignmentAndHistoricalContentMutation' in tests,
    "same-slot exact duplicate imports are idempotent": 'sameSlotAndSameSnapshotWithDifferentBackupIdIsIdempotent' in tests,
    "different historical content is preserved as new history": 'sameSlotWithDifferentSnapshotAndDifferentIdsIsPreservedAsNewHistory' in tests,
    "relevant existing history is read inside transaction": 'dao.getQuestionVersionIdentityRowsForQuestions(it)' in transaction and 'dao.getQuestionVersionIdentityRowsByIds(it)' in transaction,
    "validation precedes version writes": transaction.index('BackupQuestionVersionRules.validateAgainstIdentityRows') < transaction.index('dao.insertQuestionVersions(versionsToInsert)'),
    "exact historical repeats are skipped": 'snapshotSlot in existingSnapshotSlots' in transaction,
    "conflicts abort enclosing backup transaction": 'Backup question-version integrity check failed' in transaction,
    "backup parser rejects missing stable version IDs instead of inventing replacements": 'require(versionId.isNotBlank())' in app,
    "existing snapshot structure validation remains": 'QuestionVersionRules.validateSnapshot(snapshot, questionId)' in app,
    "blank question IDs and non-positive version numbers have JVM coverage": "rejectsBlankQuestionIdsAndNonPositiveVersionNumbers" in tests,
    "duplicate question/version slots with distinct IDs have JVM coverage": "rejectsDuplicateQuestionVersionSlotsEvenWhenIdsDiffer" in tests,
    "stable IDs cannot move to another version number": "rejectsStableIdReassignmentToAnotherVersionNumber" in tests,
    "different content in an occupied slot is not treated as a repeat": "sameSlotDifferentSnapshotIsNotMistakenForAnExactRepeat" in tests,
    "exact repeat detection works across multi-version history": "exactRepeatAmongSeveralHistoricalRowsIsStillDetected" in tests,
    "verifier is registered in Android CI": 'tools/verify_v32_backup_question_version_integrity.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
