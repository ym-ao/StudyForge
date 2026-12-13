#!/usr/bin/env python3
"""Static contract for referentially safe, identity-preserving review-history restore."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupReviewLogRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupReviewLogRulesTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
transaction = app[app.index("database.withTransaction {", re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start()):]
checks = {
    "review history has a dedicated integrity rule": "object BackupReviewLogRules" in rules,
    "blank review-log IDs are rejected": 'it.id.isBlank()' in rules,
    "blank question references are rejected": 'it.questionId.isBlank()' in rules,
    "duplicate incoming review-log IDs are rejected": 'duplicate review log ID' in rules,
    "unknown merged question references are rejected": 'it.questionId !in availableQuestionIds' in rules,
    "existing log identity cannot be reassigned to another question": 'existing != it.questionId' in rules,
    "same-question repeat imports remain valid": 'allowsIdempotentReplacementForSameQuestionButRejectsIdentityHijack' in tests,
    "incoming and existing question references are tested": 'acceptsIncomingAndExistingQuestionReferences' in tests,
    "blank identifiers are tested": 'rejectsBlankLogAndQuestionIds' in tests,
    "duplicate IDs are tested": 'rejectsDuplicateIncomingLogIds' in tests,
    "missing question references are tested": 'rejectsReferencesToMissingQuestions' in tests,
    "existing identity hijack is tested": 'existing-question' in tests and 'already belongs to question' in tests,
    "validation occurs after question merge and before log insertion": transaction.index('dao.upsertQuestions(safeQuestions)') < transaction.index('BackupReviewLogRules.validate(reviewLogs') < transaction.index('dao.insertReviewLogs(reviewLogs)'),
    "existing review-log ownership is read from Room": 'dao.getReviewLogIdentityRowsByIds(it)' in transaction,
    "review question IDs are resolved independently of collection links": 'val reviewQuestionIds = reviewLogs.map { it.questionId }.distinct()' in transaction,
    "review validation uses its own merged question projection": 'BackupReviewLogRules.validate(reviewLogs, availableReviewQuestionIds, existingReviewLogQuestionIds)' in transaction,
    "unlinked incoming-question regression is present": 'acceptsIncomingQuestionWithoutCollectionMembership' in tests,
    "available question projection includes only trusted identity sources": 'incomingQuestionIds + existingQuestionIds' in rules,
    "projection has a direct unit test": 'availableQuestionProjectionIncludesOnlyIncomingAndExistingIdentities' in tests,
    "invalid review history aborts the enclosing transaction": 'error("Backup review-history integrity check failed: $issue")' in transaction,
    "verifier is registered in Android CI": "tools/verify_v32_backup_review_log_integrity.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
