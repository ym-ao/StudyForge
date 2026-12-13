#!/usr/bin/env python3
"""Static contract for narrow backup identity reads and batched version restore."""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
db = (root / 'app/src/main/java/com/studyforge/app/data/StudyDatabase.kt').read_text()
app = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text()
workflow = (root / '.github/workflows/android-apk.yml').read_text()
start = app.index('database.withTransaction {', re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start())
transaction = app[start:]
checks = {
    'review-log identity query selects only ID and question ID': 'SELECT id, questionId FROM review_logs WHERE id IN (:ids)' in db,
    'exam-attempt identity query selects only ID and start timestamp': 'SELECT id, startedAt FROM exam_attempts WHERE id IN (:ids)' in db,
    'review validation uses narrow identity rows': 'dao.getReviewLogIdentityRowsByIds(it)' in transaction and 'reviewLogs.map { it.id }.distinct().chunked(900)' in transaction,
    'exam validation uses narrow identity rows': 'dao.getExamAttemptIdentityRowsByIds(it)' in transaction and 'importedExamAttempts.map { it.id }.distinct().chunked(900)' in transaction,
    'question-version history is fetched only for incoming question IDs': 'dao.getQuestionVersionIdentityRowsForQuestions(it)' in transaction,
    'stable version-ID conflicts are fetched by incoming IDs': 'dao.getQuestionVersionIdentityRowsByIds(it)' in transaction,
    'question-version validation uses the narrow projection': 'BackupQuestionVersionRules.validateAgainstIdentityRows(importedQuestionVersions, relevantQuestionVersionRows)' in transaction,
    'restore indexes occupied version slots once': 'val occupiedVersionSlots = relevantQuestionVersionRows' in transaction,
    'restore indexes existing snapshot slots once': 'val existingSnapshotSlots = relevantQuestionVersionRows' in transaction,
    'restore tracks next version numbers per question': 'nextVersionByQuestion' in transaction,
    'restore skips already-present snapshots by set membership': 'snapshotSlot in existingSnapshotSlots' in transaction,
    'collision remapping retains fresh IDs': 'id = UUID.randomUUID().toString()' in transaction,
    'restored versions are accumulated before persistence': 'versionsToInsert += safeVersion' in transaction,
    'question versions are inserted in one bulk DAO call': 'dao.insertQuestionVersions(versionsToInsert)' in transaction,
    'empty version batch is not sent to Room': 'if (versionsToInsert.isNotEmpty())' in transaction,
    'backup projection and batching verifier is registered in CI': 'verify_v32_backup_restore_projection_and_version_batching.py' in workflow,
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
assert all(checks.values()), 'Backup restore projection/batching contract failed'
print(f'{len(checks)}/{len(checks)} checks passed')
