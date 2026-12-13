#!/usr/bin/env python3
"""Regression contract for scoped backup review-log and exam-attempt identity reads."""
from pathlib import Path
import re
ROOT = Path(__file__).resolve().parents[1]
db = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
start = app.index("database.withTransaction {", re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start())
transaction = app[start:]
checks = {
    "review log lookup is scoped by incoming IDs": 'SELECT id, questionId FROM review_logs WHERE id IN (:ids)' in db,
    "exam attempt lookup is scoped by incoming IDs": 'SELECT id, startedAt FROM exam_attempts WHERE id IN (:ids)' in db,
    "review log IDs are deduplicated before querying": 'reviewLogs.map { it.id }.distinct().chunked(900)' in transaction,
    "exam attempt IDs are deduplicated before querying": 'importedExamAttempts.map { it.id }.distinct().chunked(900)' in transaction,
    "review log lookups use bounded chunks": 'dao.getReviewLogIdentityRowsByIds(it)' in transaction,
    "exam attempt lookups use bounded chunks": 'dao.getExamAttemptIdentityRowsByIds(it)' in transaction,
    "review ownership validation remains": 'BackupReviewLogRules.validate(reviewLogs, availableReviewQuestionIds, existingReviewLogQuestionIds)' in transaction,
    "review question references are independently projected": 'val reviewQuestionIds = reviewLogs.map { it.questionId }.distinct()' in transaction,
    "incoming unlinked questions remain valid review parents": 'BackupReviewLogRules.availableQuestionIds(' in transaction and 'importedQuestionIds.toSet(), existingReviewQuestionIds' in transaction,
    "exam identity validation remains": 'BackupExamAttemptRules.validate(importedExamAttempts, existingAttemptStartedAt)' in transaction,
    "review logs are inserted only after validation": transaction.index('BackupReviewLogRules.validate(reviewLogs') < transaction.index('dao.insertReviewLogs(reviewLogs)'),
    "exam attempts are upserted only after validation": transaction.index('BackupExamAttemptRules.validate(importedExamAttempts') < transaction.index('dao.upsertExamAttempts(importedExamAttempts)'),
    "full backup export still retains complete review logs": 'reviewLogs = dao.getAllReviewLogs()' in app,
    "full backup export still retains complete exam attempts": 'examAttempts = dao.getAllExamAttempts()' in app,
    "verifier is registered in CI": 'verify_v32_backup_history_identity_scope.py' in workflow,
}
for label, ok in checks.items(): print(f"{'PASS' if ok else 'FAIL'}: {label}")
assert all(checks.values()), "Backup history identity scope contract failed"
print(f"{len(checks)}/{len(checks)} checks passed")
