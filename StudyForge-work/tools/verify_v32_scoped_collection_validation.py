#!/usr/bin/env python3
"""Ensure editor and one-item collection validation avoid scanning all collections."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
db = (root / 'app/src/main/java/com/studyforge/app/data/StudyDatabase.kt').read_text(encoding='utf-8')
app = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text(encoding='utf-8')
checks = [
    ('requested collection ID projection is declared', '@Query("SELECT id FROM collections WHERE id IN (:ids)")\n    suspend fun getExistingCollectionIds(ids: List<String>): List<String>' in db),
    ('single collection existence query is scalar', '@Query("SELECT EXISTS(SELECT 1 FROM collections WHERE id = :id)")\n    suspend fun collectionExists(id: String): Boolean' in db),
    ('version restore scopes validation to snapshot memberships', 'snapshot.collectionIds.distinct()' in app and 'dao.getExistingCollectionIds(it)' in app),
    ('version restore chunks requested IDs safely', 'requestedCollectionIds.chunked(900)' in app),
    ('editor save scopes validation to selected memberships', 'selectedCollections.distinct()' in app and 'dao.getExistingCollectionIds(it)' in app),
    ('editor save chunks requested IDs safely', 'requestedCollectionIds.chunked(900)' in app),
    ('bulk collection action checks only its target ID', 'if (dao.collectionExists(collectionId))' in app),
    ('restore no longer scans the full collection identity table', 'dao.getAllCollectionIds().toSet()' not in app),
    ('no full collection entity reads used for editor validation', 'dao.getAllCollections().map { it.id }' not in app),
    ('collection validation remains inside existing transaction', app.index('database.withTransaction {', app.index('onSave = { question')) < app.index('dao.getExistingCollectionIds(it)', app.index('onSave = { question'))),
]
for label, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
if not all(ok for _, ok in checks):
    raise SystemExit(1)
print(f'PASS: {len(checks)}/{len(checks)} scoped collection validation checks')
