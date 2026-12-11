#!/usr/bin/env python3
"""Static contract for identity-only validation queries in high-volume flows."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
def read(path): return (root / path).read_text(encoding='utf-8')
db = read('app/src/main/java/com/studyforge/app/data/StudyDatabase.kt')
app = read('app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt')
checks = [
    ('question identity projection exists', '@Query("SELECT id FROM questions")\n    suspend fun getAllQuestionIds()' in db),
    ('collection identity projection exists', '@Query("SELECT id FROM collections")\n    suspend fun getAllCollectionIds()' in db),
    ('Question Pack preview checks only incoming IDs', 'candidateIds.chunked(900).flatMap { dao.getExistingQuestionIds(it) }' in app and 'QuestionPackCodec.preview(raw, existingIds)' in app),
    ('version restore validates only requested collection IDs', 'snapshot.collectionIds.distinct()' in app and 'dao.getExistingCollectionIds(it)' in app),
    ('question editor validates only selected collection IDs', 'selectedCollections.distinct()' in app and 'dao.getExistingCollectionIds(it)' in app),
    ('bulk collection edit uses a scalar existence check', 'dao.collectionExists(collectionId)' in app),
    ('backup session preset reconciliation uses collection IDs', 'sessionCollectionIds.distinct().chunked(900)' in app and 'dao.getExistingCollectionIds(it)' in app),
    ('backup saved-filter reconciliation uses collection ID projection after upsert', 'dao.upsertCollections(collections)' in app and 'presetCollectionIds.distinct().chunked(900)' in app),
    ('backup relationship validation uses identity projections', 'referencedQuestionIds.chunked(900)' in app and 'referencedCollectionIds.chunked(900)' in app),
    ('ID-only validation paths no longer map full question/collection lists', 'dao.getAllQuestions().map { it.id }' not in app and 'dao.getAllCollections().map { it.id }' not in app),
]
for label, ok in checks: print(f"{'PASS' if ok else 'FAIL'}: {label}")
if not all(ok for _, ok in checks): raise SystemExit(1)
print(f'PASS: {len(checks)}/{len(checks)} identity-only validation checks')
