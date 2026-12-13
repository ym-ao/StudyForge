#!/usr/bin/env python3
"""Static contract for referentially safe backup collection membership restore."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupCollectionLinkRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupCollectionLinkRulesTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
transaction = app[app.index("database.withTransaction {", re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start()):]
checks = {
    "membership integrity has a dedicated rule": "object BackupCollectionLinkRules" in rules,
    "blank question references are rejected": 'it.questionId.isBlank()' in rules,
    "blank collection references are rejected": 'it.collectionId.isBlank()' in rules,
    "unknown question references are rejected": 'it.questionId !in availableQuestionIds' in rules,
    "unknown collection references are rejected": 'it.collectionId !in availableCollectionIds' in rules,
    "validation reports the invalid question ID": 'missing question: ${it.questionId}' in rules,
    "validation reports the invalid collection ID": 'missing collection: ${it.collectionId}' in rules,
    "duplicate composite links are normalized": 'distinctBy { it.questionId to it.collectionId }' in rules,
    "validation runs after question and collection upserts": transaction.index("dao.upsertQuestions(safeQuestions)") < transaction.index("dao.upsertCollections(collections)") < transaction.index("BackupCollectionLinkRules.validate(links"),
    "only IDs referenced by incoming links are read from merged Room state": 'referencedQuestionIds.chunked(900)' in transaction and 'referencedCollectionIds.chunked(900)' in transaction and 'dao.getExistingQuestionIds(it)' in transaction and 'dao.getExistingCollectionIds(it)' in transaction,
    "invalid references abort the enclosing transaction": 'error("Backup collection membership validation failed: $issue")' in transaction,
    "deduplicated links are the only links inserted": 'dao.insertLinks(BackupCollectionLinkRules.deduplicate(links))' in transaction,
    "unit tests cover blank and missing references plus merge compatibility": all(x in tests for x in ("rejectsBlankQuestionAndCollectionIds", "rejectsLinksToQuestionsOrCollectionsThatDoNotExistAfterMerge", "acceptsLinksToIncomingAndExistingRecords")),
    "unit tests cover stable deduplication order": "deduplicatesCompositeKeysWithoutReorderingDistinctMemberships" in tests,
    "verifier is registered in Android CI": "tools/verify_v32_backup_collection_link_integrity.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
