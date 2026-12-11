#!/usr/bin/env python3
"""Static source contract for batched Question Pack and tag-manager writes."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
def read(path): return (root / path).read_text(encoding='utf-8')
db = read('app/src/main/java/com/studyforge/app/data/StudyDatabase.kt')
app = read('app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt')
checks = [
    ('DAO exposes identity-only lookup for incoming IDs', 'suspend fun getExistingQuestionIds(ids: List<String>): List<String>' in db and 'SELECT id FROM questions WHERE id IN (:ids)' in db),
    ('Question Pack existence checks are batched in 900-ID chunks', 'candidateIds.chunked(900).flatMap { dao.getExistingQuestionIds(it) }' in app),
    ('Question Pack import removes duplicate incoming identities before writes', 'preview.valid.distinctBy { it.question.id }' in app),
    ('Question Pack import uses bulk question upsert', 'dao.upsertQuestions(draftQuestions)' in app),
    ('Question Pack import aggregates content blocks', 'drafts.flatMap { it.blocks }' in app and 'dao.upsertContentBlocks(draftBlocks)' in app),
    ('Question Pack import aggregates multipart parts', 'drafts.flatMap { it.parts }' in app and 'dao.upsertQuestionParts(draftParts)' in app),
    ('Question Pack import remains inside one transaction', 'database.withTransaction {' in app and 'val existingIds = preview.valid.map' in app),
    ('tag rename uses bounded keyset pages and bulk upserts', 'updateQuestionsUsingTagInBatches(dao, old, updatedAt)' in app and 'dao.upsertQuestions(changed)' in app),
    ('tag delete uses bounded keyset pages and bulk upserts', 'updateQuestionsUsingTagInBatches(dao, tag.name, updatedAt)' in app and 'dao.upsertQuestions(changed)' in app),
    ('tag rename avoids unbounded full-result materialization', 'dao.getQuestionsUsingTag(old)' not in app),
    ('tag delete avoids unbounded full-result materialization', 'dao.getQuestionsUsingTag(tag.name)' not in app),
    ('tag changes preserve one shared update timestamp per operation', app.count('val updatedAt = System.currentTimeMillis()') >= 2),
    ('preset name lookup is a single case-insensitive database query', 'suspend fun getSavedFilterPresetByName(name: String): SavedFilterPresetEntity?' in db and 'lower(name) = lower(:name) LIMIT 1' in db),
    ('saving a preset no longer loads the full preset table', 'dao.getSavedFilterPresetByName(name.trim())' in app and 'dao.getAllSavedFilterPresets().firstOrNull' not in app),
]
for label, ok in checks: print(f"{'PASS' if ok else 'FAIL'}: {label}")
if not all(ok for _, ok in checks): raise SystemExit(1)
print(f"PASS: {len(checks)}/{len(checks)} bulk question-pack/tag-write checks")
