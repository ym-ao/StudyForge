#!/usr/bin/env python3
"""Source contract for bounded, batched backup and table-import database access."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
def read(path): return (root / path).read_text(encoding='utf-8')
db = read('app/src/main/java/com/studyforge/app/data/StudyDatabase.kt')
app = read('app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt')
checks = [
    ('backup merge fetches only imported question IDs', 'importedQuestionIds.chunked(900)' in app and 'dao.getQuestionsByIds(it)' in app),
    ('question-table import fetches only matching existing IDs', 'incomingIds.chunked(900)' in app),
    ('content blocks are bulk-loaded for changed questions', 'dao.getContentBlocksForQuestions(it)' in app),
    ('question parts are bulk-loaded for changed questions', 'dao.getQuestionPartsForQuestions(it)' in app),
    ('collection membership is bulk-loaded for version snapshots', 'dao.getLinksForQuestions(it)' in app and 'suspend fun getLinksForQuestions(questionIds: List<String>)' in db),
    ('content block replacement uses bounded bulk deletes', 'suspend fun deleteContentBlocksForQuestions(questionIds: List<String>)' in db and 'for (questionIdChunk in restoredQuestionIds.toList().chunked(900)) dao.deleteContentBlocksForQuestions(questionIdChunk)' in app),
    ('question part replacement uses bounded bulk deletes', 'suspend fun deleteQuestionPartsForQuestions(questionIds: List<String>)' in db and 'for (questionIdChunk in restoredQuestionIds.toList().chunked(900)) dao.deleteQuestionPartsForQuestions(questionIdChunk)' in app),
    ('backup link validation uses bounded ID-only projection for referenced question IDs', 'referencedQuestionIds.chunked(900)' in app and 'dao.getExistingQuestionIds(it)' in app and 'SELECT id FROM questions WHERE id IN (:ids)' in db),
    ('bulk query parameters are chunked below SQLite bind limits', 'chunked(900)' in app),
    ('history version counters are aggregated in SQLite', 'getNextQuestionVersionNumbers(questionIds: List<String>)' in db and 'MAX(versionNumber)' in db),
    ('CSV/TSV updates batch old content, parts, links, and version counters', 'changedIds.chunked(900)' in app and 'dao.insertQuestionVersions(snapshots)' in app),
    ('backup restore inserts generated snapshots in one batch', 'dao.insertQuestionVersions(pendingVersionSnapshots.map' in app),
    ('restore remains transactionally atomic', 'database.withTransaction {' in app and 'dao.upsertQuestions(safeQuestions)' in app),
    ('restore does not load the complete question table for merge', 'val existingById = dao.getAllQuestions().associateBy { it.id }' not in app),
    ('no per-question content-block deletes remain in restore', 'restoredQuestionIds.forEach(dao::deleteContentBlocks)' not in app),
]
for label, ok in checks: print(f"{'PASS' if ok else 'FAIL'}: {label}")
if not all(ok for _, ok in checks): raise SystemExit(1)
print(f'PASS: {len(checks)}/{len(checks)} restore batching checks')
