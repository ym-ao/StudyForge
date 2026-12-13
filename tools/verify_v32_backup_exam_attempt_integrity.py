#!/usr/bin/env python3
"""Static contract for stable, transaction-safe exam-attempt backup restore."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupExamAttemptRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupExamAttemptRulesTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
transaction = app[app.index("database.withTransaction {", re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start()):]
checks = {
    "exam attempts have a dedicated identity rule": "object BackupExamAttemptRules" in rules,
    "blank attempt IDs are rejected": 'it.id.isBlank()' in rules,
    "duplicate incoming attempt IDs are rejected": 'duplicate exam attempt ID' in rules,
    "existing attempt IDs cannot be reassigned to a different start identity": 'startedAt != it.startedAt' in rules,
    "same-ID repeat imports with matching start identity are accepted": 'acceptsNewAndIdempotentlyReimportedAttempts' in tests,
    "blank IDs are covered by a JVM test": 'rejectsBlankAttemptIds' in tests,
    "duplicate IDs are covered by a JVM test": 'rejectsDuplicateIncomingAttemptIds' in tests,
    "identity hijack is covered by a JVM test": 'rejectsExistingAttemptIdentityHijack' in tests,
    "historical snapshots remain independent of current question existence": 'historicalSnapshotsDoNotRequireQuestionsToRemainInLibrary' in tests,
    "Room existing attempt identities are read": 'dao.getExamAttemptIdentityRowsByIds(it)' in transaction,
    "validation precedes exam-attempt upsert": transaction.index('BackupExamAttemptRules.validate(importedExamAttempts') < transaction.index('dao.upsertExamAttempts(importedExamAttempts)'),
    "invalid attempt history aborts the enclosing transaction": 'error("Backup exam-history integrity check failed: $issue")' in transaction,
    "existing self-contained snapshot validation remains": 'ExamAttemptSnapshotRules.validate(itemSnapshots)' in app,
    "historical question IDs are not incorrectly required to exist": 'availableQuestionIds' not in rules,
    "verifier is registered in Android CI": 'tools/verify_v32_backup_exam_attempt_integrity.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
