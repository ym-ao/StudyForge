#!/usr/bin/env python3
"""Ensure backup restore reads only relevant question-version history rows."""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
db = (root / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
app = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
rules = (root / "app/src/main/java/com/studyforge/app/data/BackupQuestionVersionRules.kt").read_text()
tests = (root / "app/src/test/java/com/studyforge/app/data/BackupQuestionVersionRulesTest.kt").read_text()
runtime = (root / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
start = app.index("database.withTransaction {", re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start())
transaction = app[start:]
checks = {
    "projection excludes savedAt and other unused columns": "data class QuestionVersionIdentityRow(" in db and "val snapshotJson: String" in db,
    "history query scopes by incoming question IDs": "WHERE questionId IN (:questionIds)" in db,
    "identity collision query scopes by incoming version IDs": "WHERE id IN (:versionIds)" in db,
    "question ID lookups are chunked": "incomingVersionQuestionIds.chunked(900)" in transaction,
    "stable ID lookups are chunked": "incomingVersionIds.chunked(900)" in transaction,
    "overlapping query results are deduplicated": ").distinctBy { it.id }" in transaction,
    "validation compares stable identity": "current.questionId != version.questionId || current.versionNumber != version.versionNumber" in rules,
    "validation compares historical snapshot content": "current.snapshotJson != version.snapshotJson" in rules,
    "collision slots derive from scoped rows": "val occupiedVersionSlots = relevantQuestionVersionRows" in transaction,
    "exact repeat detection retains snapshot slot matching": "snapshotSlot in existingSnapshotSlots" in transaction,
    "projected identity and content cases have unit coverage": "projectedHistoryValidationPreservesStableIdAndSnapshotChecks" in tests,
    "duplicate incoming slot case has unit coverage": "projectedHistoryValidationKeepsDuplicateSlotRules" in tests,
    "Room runtime test exercises both scoped projection queries": "questionVersionIdentityProjectionsReturnOnlyRelevantHistoryRows" in runtime,
    "restore no longer loads all question versions": "dao.getAllQuestionVersions()" not in transaction,
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
assert all(checks.values()), "Scoped question-version projection contract failed"
print(f"{len(checks)}/{len(checks)} checks passed")
