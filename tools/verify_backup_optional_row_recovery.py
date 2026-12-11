#!/usr/bin/env python3
"""Static regression checks for malformed optional backup rows and atomic restore boundaries."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
START = APP.index("private suspend fun importBackup(")
END = APP.index("\n}\n", APP.index("database.withTransaction {", START)) + 2
IMPORT = APP[START:END]
checks = {}
def check(name, condition):
    checks[name] = bool(condition)

optional_arrays = {
    "collections": "cArray", "links": "lArray", "reviewLogs": "reviewArray",
    "tags": "tagArray", "savedFilterPresets": "presetArray", "contentBlocks": "contentArray",
    "questionParts": "partsArray", "studySessionPresets": "sessionsArray",
    "examAttempts": "attemptsArray", "questionVersions": "versionsArray",
}
for field, variable in optional_arrays.items():
    if field in {"contentBlocks", "questionParts"}:
        stem = "contentBlocks" if field == "contentBlocks" else "questionParts"
        check(f"{field}: absent or wrong-typed array is marked incomplete", f'val {"contentArray" if field == "contentBlocks" else "partsArray"}Payload = root.optJSONArray("{field}")' in IMPORT)
        check(f"{field}: malformed non-object row is skipped", f"{variable}.optJSONObject(i)" in IMPORT and f"{stem}PayloadComplete = false" in IMPORT)
        check(f"{field}: incomplete payload is not treated as a complete snapshot", f"if ({stem}PayloadComplete)" in IMPORT)
    else:
        check(f"{field}: optional array defaults safely when absent or wrong-typed", f'optJSONArray("{field}") ?: JSONArray()' in IMPORT)
        check(f"{field}: malformed non-object row is skipped", f"{variable}.optJSONObject(i) ?: continue" in IMPORT)
        check(f"{field}: malformed row handling is documented", "Optional historical rows can be partially corrupted" in IMPORT)

check("core question rows remain strict", "qArray.getJSONObject(i)" in IMPORT and "qArray.optJSONObject(i) ?: continue" not in IMPORT)
check("question IDs remain required", 'o.getString("id")' in IMPORT)
check("collection IDs remain required for object rows", 'CollectionEntity(o.getString("id")' in IMPORT)
check("link question IDs remain required", 'QuestionCollectionCrossRef(o.getString("questionId"), o.getString("collectionId"))' in IMPORT)
check("review log identity remains required", 'id = o.getString("id"), questionId = o.getString("questionId")' in IMPORT)
check("content block question reference remains required", 'questionId = o.getString("questionId")' in IMPORT)
check("question part question reference remains required", 'questionId = o.getString("questionId")' in IMPORT)
check("invalid multi-select is rejected before transaction", IMPORT.index("validateImportedMultiSelect") < IMPORT.index("database.withTransaction"))
check("invalid matching/order is rejected before transaction", IMPORT.index("validateImportedMatchingOrdering") < IMPORT.index("database.withTransaction"))
check("advanced derivation payloads are validated before transaction", IMPORT.index("BackupAdvancedIntegrityRules.validateQuestionPayloads") < IMPORT.index("database.withTransaction"))
check("advanced cross-record integrity is rejected before transaction", IMPORT.index("BackupAdvancedIntegrityRules.validate") < IMPORT.index("database.withTransaction"))
check("transaction starts only after parsing", IMPORT.index("database.withTransaction") > IMPORT.index("versionsArray"))
check("collection links are checked against merged questions", "BackupCollectionLinkRules.validate(links, availableQuestionIds, availableCollectionIds)" in IMPORT)
check("collection links are checked against merged collections using referenced IDs only", "val referencedCollectionIds = links.map { it.collectionId }.distinct()" in IMPORT and "dao.getExistingCollectionIds(it)" in IMPORT and "BackupCollectionLinkRules.validate(links, availableQuestionIds, availableCollectionIds)" in IMPORT)
check("review logs are checked against their own merged question projection", "BackupReviewLogRules.validate(reviewLogs, availableReviewQuestionIds, existingReviewLogQuestionIds)" in IMPORT and "val reviewQuestionIds = reviewLogs.map { it.questionId }.distinct()" in IMPORT)
check("review log ID ownership is protected", "existingReviewLogQuestionIds" in IMPORT)
check("link insertion follows validation", IMPORT.index("BackupCollectionLinkRules.validate") < IMPORT.index("dao.insertLinks"))
check("review insertion follows validation", IMPORT.index("BackupReviewLogRules.validate") < IMPORT.index("dao.insertReviewLogs"))
check("restore writes are enclosed by Room transaction", "database.withTransaction {" in IMPORT)
check("no destructive full-table question replacement", "dao.deleteAllQuestions" not in IMPORT)
check("existing question device state is merged", "existingById[imported.id]" in IMPORT)
check("historical FSRS state preservation remains", "if (schemaVersion < 3) existing.fsrsStability" in IMPORT)
check("historical source metadata preservation remains", "if (schemaVersion < 13) existing.sourceTitle" in IMPORT)
check("schema ceiling remains 15", "schemaVersion in 1..15" in IMPORT)


check("content blocks are deleted only for complete payloads", "if (contentBlocksPayloadComplete)" in IMPORT and "restoredQuestionIds.toList().chunked(900).forEach { questionIds: List<String> ->\n                    dao.deleteContentBlocksForQuestions(questionIds)\n                }" in IMPORT)
check("question parts are deleted only for complete payloads", "if (questionPartsPayloadComplete)" in IMPORT and "restoredQuestionIds.toList().chunked(900).forEach { questionIds: List<String> ->\n                    dao.deleteQuestionPartsForQuestions(questionIds)\n                }" in IMPORT)
check("content block upsert is guarded by payload completeness", IMPORT.index("if (contentBlocksPayloadComplete)", IMPORT.index("database.withTransaction")) < IMPORT.index("dao.upsertContentBlocks"))
check("question part upsert is guarded by payload completeness", IMPORT.index("if (questionPartsPayloadComplete)", IMPORT.index("database.withTransaction")) < IMPORT.index("dao.upsertQuestionParts"))
check("valid empty content-block array can still intentionally clear imported questions", "if (contentBlocksPayloadComplete)" in IMPORT and "dao.deleteContentBlocksForQuestions(questionIds)" in IMPORT and "dao.upsertContentBlocks(importedContentBlocks.filter" in IMPORT)
check("valid empty question-part array can still intentionally clear imported questions", "if (questionPartsPayloadComplete)" in IMPORT and "dao.deleteQuestionPartsForQuestions(questionIds)" in IMPORT and "dao.upsertQuestionParts(importedQuestionParts.filter" in IMPORT)
check("incomplete content blocks do not trigger false image-occlusion validation", "contentBlocksComplete = schemaVersion >= 8 && contentBlocksPayloadComplete" in IMPORT and IMPORT.index("BackupAdvancedIntegrityRules.validateQuestionPayloads") < IMPORT.index("database.withTransaction"))
check("incomplete content-block payload preserves existing rows", "if (contentBlocksPayloadComplete) {\n                restoredQuestionIds.toList().chunked(900).forEach { questionIds: List<String> ->\n                    dao.deleteContentBlocksForQuestions(questionIds)\n                }" in IMPORT)
check("incomplete question-part payload preserves existing rows", "if (questionPartsPayloadComplete) {\n                restoredQuestionIds.toList().chunked(900).forEach { questionIds: List<String> ->\n                    dao.deleteQuestionPartsForQuestions(questionIds)\n                }" in IMPORT)
check("both advanced payload completeness flags are determined before transaction", IMPORT.index("contentBlocksPayloadComplete") < IMPORT.index("database.withTransaction") and IMPORT.index("questionPartsPayloadComplete") < IMPORT.index("database.withTransaction"))
check("incomplete content blocks do not create false version diffs", "schemaVersion >= 8 && contentBlocksPayloadComplete && incomingBlocks != oldBlocks" in IMPORT)
check("incomplete question parts do not create false version diffs", "schemaVersion >= 8 && questionPartsPayloadComplete && incomingParts != oldParts" in IMPORT)

failed = [name for name, passed in checks.items() if not passed]
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + " | " + name)
print(f"RESULT: {len(checks) - len(failed)}/{len(checks)} passed")
if failed:
    raise SystemExit(1)
