#!/usr/bin/env python3
"""Ensure backup restore validates only relationship IDs referenced by incoming rows."""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
app = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text(encoding='utf-8')
db = (root / 'app/src/main/java/com/studyforge/app/data/StudyDatabase.kt').read_text(encoding='utf-8')
start = re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start()
transaction = app[app.index('database.withTransaction {', start):]
checks = [
    ('question ID lookup is identity-only and scoped', '@Query("SELECT id FROM questions WHERE id IN (:ids)")' in db and 'referencedQuestionIds.chunked(900)' in transaction and 'dao.getExistingQuestionIds(it)' in transaction),
    ('collection ID lookup is identity-only and scoped', '@Query("SELECT id FROM collections WHERE id IN (:ids)")' in db and 'referencedCollectionIds.chunked(900)' in transaction and 'dao.getExistingCollectionIds(it)' in transaction),
    ('session preset validation uses only referenced collection IDs', 'sessionCollectionIds.distinct().chunked(900)' in transaction),
    ('saved-filter validation uses only referenced collection IDs', 'presetCollectionIds.distinct().chunked(900)' in transaction),
    ('session preset reconciliation remains active', 'BackupPresetCollectionRules.reconcileStudySessions(importedSessionPresets, validSessionCollectionIds)' in transaction),
    ('saved-filter reconciliation remains active', 'BackupPresetCollectionRules.reconcileSavedFilters(' in transaction),
    ('link validation still rejects dangling references', 'BackupCollectionLinkRules.validate(links, availableQuestionIds, availableCollectionIds)' in transaction),
    ('link validation follows imported question and collection upserts', transaction.index('dao.upsertQuestions(safeQuestions)') < transaction.index('dao.upsertCollections(collections)') < transaction.index('BackupCollectionLinkRules.validate(links')),
    ('all scoped lookups respect SQLite bind limits', all(x in transaction for x in ('sessionCollectionIds.distinct().chunked(900)', 'presetCollectionIds.distinct().chunked(900)', 'referencedQuestionIds.chunked(900)', 'referencedCollectionIds.chunked(900)'))),
    ('backup restore no longer scans complete question or collection identity tables', 'dao.getAllQuestionIds().toSet()' not in transaction and 'dao.getAllCollectionIds().toSet()' not in transaction),
    ('full backup export snapshot remains complete', 'questions = dao.getAllQuestions()' in app and 'links = dao.getAllLinks()' in app and 'reviewLogs = dao.getAllReviewLogs()' in app),
    ('validation remains inside existing transaction', 'database.withTransaction {' in app[start:]),
]
for label, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
if not all(ok for _, ok in checks):
    raise SystemExit(1)
print(f'PASS: {len(checks)}/{len(checks)} scoped backup relationship checks')
