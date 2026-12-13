#!/usr/bin/env python3
"""Static contract for immutable question-version identity and collision-safe restore."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupQuestionVersionRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupQuestionVersionRulesTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
transaction_start = app.index("database.withTransaction {", re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start())
transaction = app[transaction_start:]
restore_start = transaction.index("val occupiedVersionSlots = relevantQuestionVersionRows")
restore_end = transaction.index("pendingVersionSnapshots.map", restore_start)
restore = transaction[restore_start:restore_end]
checks = {
    "question-version identity has a dedicated validator": "object BackupQuestionVersionRules" in rules,
    "blank version IDs are rejected": "it.id.isBlank()" in rules,
    "blank question IDs are rejected": "it.questionId.isBlank()" in rules,
    "non-positive version numbers are rejected": "it.versionNumber < 1" in rules,
    "duplicate incoming IDs are rejected": "duplicate question-version ID" in rules,
    "duplicate incoming question/version slots are rejected": "duplicate question-version number" in rules,
    "stable IDs cannot be reassigned": "conflicts with an existing version identity" in rules,
    "stable-ID historical snapshots cannot be mutated": "conflicting historical content" in rules,
    "exact historical repeats are recognized": "fun isAlreadyPresent" in rules,
    "JVM coverage rejects blank and duplicate identities": "rejectsBlankAndDuplicateIncomingIdentities" in tests,
    "JVM coverage rejects stable-ID reassignment and content mutation": "rejectsStableIdReassignmentAndHistoricalContentMutation" in tests,
    "JVM coverage handles same-slot exact repeats idempotently": "sameSlotAndSameSnapshotWithDifferentBackupIdIsIdempotent" in tests,
    "JVM coverage preserves different snapshots as new history": "sameSlotWithDifferentSnapshotAndDifferentIdsIsPreservedAsNewHistory" in tests,
    "backup parser requires stable version IDs": "require(versionId.isNotBlank())" in app,
    "snapshot structure is validated before restore": "QuestionVersionRules.validateSnapshot(snapshot, questionId)" in app,
    "relevant history is loaded inside the restore transaction": "val relevantQuestionVersionRows" in transaction and "dao.getQuestionVersionIdentityRowsForQuestions(it)" in transaction,
    "incoming history is validated before version writes": transaction.index("BackupQuestionVersionRules.validateAgainstIdentityRows(importedQuestionVersions") < transaction.index("dao.insertQuestionVersions(versionsToInsert)"),
    "restore checks a growing history for exact repeats": "snapshotSlot in existingSnapshotSlots" in restore,
    "restore appends collisions after the current per-question maximum": "nextVersionByQuestion[questionId]" in restore,
    "remapped rows get fresh stable row IDs": "id = UUID.randomUUID().toString()" in restore,
    "restored versions update the transaction-local history": "versionsToInsert += safeVersion" in restore,
    "identity verifier is registered in Android CI": "tools/verify_v32_backup_question_version_identity.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
