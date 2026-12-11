#!/usr/bin/env python3
"""Static contract for bounded saved-filter reads during backup restore."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
def read(path): return (root / path).read_text(encoding='utf-8')
db = read('app/src/main/java/com/studyforge/app/data/StudyDatabase.kt')
app = read('app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt')
checks = [
    ('DAO exposes ID-filtered saved-preset lookup', '@Query("SELECT * FROM saved_filter_presets WHERE id IN (:ids)")\n    suspend fun getSavedFilterPresetsByIds(ids: List<String>): List<SavedFilterPresetEntity>' in db),
    ('restore queries only incoming preset IDs', 'savedPresets.map { it.id }.distinct().chunked(900)' in app and 'dao.getSavedFilterPresetsByIds(it)' in app),
    ('restore retains existing preset metadata by ID', '.flatMap { dao.getSavedFilterPresetsByIds(it) }.associateBy { it.id }' in app),
    ('restore no longer materializes every saved preset', 'dao.getAllSavedFilterPresets().associateBy { it.id }' not in app),
    ('only referenced collection identities are read after imported collections are upserted', 'dao.upsertCollections(collections)' in app and 'presetCollectionIds.distinct().chunked(900)' in app and 'dao.getExistingCollectionIds(it)' in app),
    ('incoming collection IDs are not redundantly unioned in memory', '(dao.getAllCollectionIds() + collections.map { it.id }).toSet()' not in app),
    ('legacy metadata preservation remains intact', 'schemaVersion < 14' in app and 'schemaVersion < 15' in app),
    ('saved preset reconciliation and bulk upsert remain intact', 'BackupPresetCollectionRules.reconcileSavedFilters(' in app and 'dao.upsertSavedFilterPresets(safePresets)' in app),
    ('restore remains inside the existing transaction', 'database.withTransaction' in app),
    ('query inputs are chunked below SQLite bind limits', '.distinct().chunked(900)' in app),
]
for label, ok in checks: print(f"{'PASS' if ok else 'FAIL'}: {label}")
if not all(ok for _, ok in checks): raise SystemExit(1)
print(f'PASS: {len(checks)}/{len(checks)} saved-preset restore projection checks')
