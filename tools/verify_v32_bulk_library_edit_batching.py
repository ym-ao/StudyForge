#!/usr/bin/env python3
"""Static source contract for batched Library bulk-edit operations."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
def read(path): return (root / path).read_text(encoding='utf-8')
db = read('app/src/main/java/com/studyforge/app/data/StudyDatabase.kt')
app = read('app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt')
helper = app[app.index('private suspend fun createBulkQuestionVersions'):app.index('@OptIn(ExperimentalMaterial3Api::class)')]
checks = [
    ('bulk version helper batches content-block reads', 'getContentBlocksForQuestions(ids)' in helper and 'chunked(900)' in helper),
    ('bulk version helper batches multipart reads', 'getQuestionPartsForQuestions(ids)' in helper),
    ('bulk version helper batches collection-link reads', 'getLinksForQuestions(ids)' in helper),
    ('bulk version helper batches version counters', 'getNextQuestionVersionNumbers(ids)' in helper),
    ('bulk version helper creates append-only snapshots', 'QuestionVersionRules.createSnapshot' in helper and 'QuestionVersionEntity(' in helper),
    ('bulk status/difficulty edit fetches selected questions in chunks', 'ids.distinct().chunked(900).flatMap { dao.getQuestionsByIds(it) }' in app),
    ('bulk status/difficulty edit inserts history in one batch', 'dao.insertQuestionVersions(createBulkQuestionVersions(dao, changedQuestions, now))' in app),
    ('bulk status/difficulty edit upserts changed questions in one batch', 'dao.upsertQuestions(changedQuestions)' in app),
    ('bulk tag edit avoids per-question snapshot reads', 'onBulkTag = { ids, tagName, add -> scope.launch' in app and 'dao.getContentBlocks(current.id)' not in app and 'dao.getQuestionParts(current.id)' not in app),
    ('bulk tag edit uses batched snapshot creation and writes', 'createBulkQuestionVersions(dao, changedQuestions, now)' in app and 'dao.upsertQuestions(changedQuestions)' in app),
    ('bulk collection edit reads memberships in batches', 'getLinksForQuestions(it)' in app),
    ('bulk collection edit clears memberships with one bounded delete', 'clearQuestionCollectionsForQuestions(changedQuestionIds)' in app),
    ('bulk collection edit writes links as one batch', 'dao.insertLinks(changes.flatMap' in app),
    ('DAO supports bounded membership deletion', 'suspend fun clearQuestionCollectionsForQuestions(questionIds: List<String>)' in db and 'DELETE FROM question_collection WHERE questionId IN (:questionIds)' in db),
    ('bulk operations retain transaction boundaries', app.count('database.withTransaction {') >= 3),
]
for label, ok in checks: print(f"{'PASS' if ok else 'FAIL'}: {label}")
if not all(ok for _, ok in checks): raise SystemExit(1)
print(f'PASS: {len(checks)}/{len(checks)} bulk Library edit batching checks')
