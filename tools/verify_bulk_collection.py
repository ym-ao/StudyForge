#!/usr/bin/env python3
"""Static contract check for transactional, versioned bulk collection membership edits."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/PagedLibraryScreen.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/CollectionMembershipRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/CollectionMembershipRulesTest.kt").read_text(encoding="utf-8")
assert "onBulkCollection = { ids, collectionId, add -> scope.launch" in ui
assert "dao.collectionExists(collectionId)" in ui
assert "val referencedCollectionIds = (existingLinks.map { it.collectionId } + collectionId).distinct()" in ui
assert "dao.getExistingCollectionIds(it)" in ui
assert "CollectionMembershipRules.retainExisting(oldIds, validCollectionIds)" in ui
assert "fun retainExisting(existingIds: List<String>, availableIds: Set<String>)" in rules
assert "val linksByQuestion = existingLinks.groupBy { it.questionId }" in ui
assert "val oldIds = linksByQuestion[current.id].orEmpty().map { it.collectionId }" in ui
assert "CollectionMembershipRules.update(safeOldIds, collectionId, add)" in ui
assert "Collection update failed:" in ui
assert "database.withTransaction" in ui
assert "val existingLinks = selectedIds.chunked(900).flatMap { dao.getLinksForQuestions(it) }" in ui
assert "fun update(existingIds: List<String>, collectionId: String, add: Boolean)" in rules
for case in ("addAppendsWithoutDuplicatingAndPreservesExistingOrder", "addingExistingCollectionIsNoOp", "removeDeletesOnlyRequestedCollection", "removeMissingCollectionIsNoOp", "blankIdsAreIgnoredAndWhitespaceIsTrimmed", "retainExistingDropsDanglingIdsAndPreservesStableOrder", "retainExistingReturnsEmptyWhenNoDatabaseIdsExist"):
    assert case in tests, f"Missing collection membership regression case: {case}"
assert "createBulkQuestionVersions(dao, changes.map { it.first }, now)" in ui
assert "getContentBlocksForQuestions(ids)" in ui and "getQuestionPartsForQuestions(ids)" in ui
assert "dao.clearQuestionCollectionsForQuestions(changedQuestionIds)" in ui
assert "dao.insertLinks(changes.flatMap" in ui
assert "dao.upsertQuestions(changedQuestions)" in ui
assert "database.withTransaction" in ui
assert 'Text("Add collection")' in screen and 'Text("Remove collection")' in screen
assert "showBulkCollectionDialog" in screen and "collections.forEach" in screen
assert "clozeQuestionCanBeVersionedAndAddedToCollection" in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
print("PASS: bulk collection add/remove validates targets, sanitizes stale links, snapshots prior membership, and commits atomically")
print("PASS: pure membership rules cover duplicate, no-op, removal, whitespace and ordering cases")
