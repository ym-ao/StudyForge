#!/usr/bin/env python3
"""V3.2 Batch 23 static checks for advanced backup round-trip acceptance."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupAdvancedIntegrityRules.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupAdvancedIntegrityRulesTest.kt").read_text()
room_tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
checks = {
    "production backup entry points are callable by instrumentation without reflection": "internal suspend fun exportBackup(" in app and "internal suspend fun importBackup(" in app,
    "real backup-file round-trip instrumentation test exists": "realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase" in room_tests,
    "round-trip test invokes the production JSON exporter and importer": "exportBackup(context, source, backupUri)" in room_tests and "importBackup(context, restoredDatabase, backupUri)" in room_tests,
    "round-trip test uses a content URI backed by a test provider": "com.studyforge.app.backup-roundtrip-test" in room_tests and "BackupRoundTripContentProvider" in (ROOT / "app/src/androidTest/java/com/studyforge/app/testing/BackupRoundTripContentProvider.kt").read_text(),
    "round-trip restores into a clean database": "context.deleteDatabase(databaseName)" in room_tests and "val restoredDatabase = openDatabase()" in room_tests,
    "round-trip compares advanced payload and history records": all(token in room_tests for token in ("restored.getAllContentBlocks()", "restored.getAllQuestionParts()", "restored.getAllQuestionVersions()", "restored.getAllReviewLogs()", "restored.getAllExamAttempts()", "restored.getAllStudySessionPresets()")),
    "question-version IDs remain unique": 'duplicate(questionVersions.map { it.id })' in rules,
    "question versions must reference imported questions": 'it.questionId !in questionIds' in rules,
    "question-version numbers must be positive": 'it.versionNumber < 1' in rules,
    "per-question version numbers must be unique": 'it.questionId to it.versionNumber' in rules,
    "duplicate version number regression exists": 'duplicateQuestionVersionNumbersAndInvalidNumbersAreRejected' in tests,
    "version-number rejection has exact assertions": 'Duplicate question-version number 2 for question q1' in tests and 'has an invalid version number' in tests,
    "export reads question versions in one Room snapshot": 'questionVersions = dao.getAllQuestionVersions()' in app and 'val snapshot = database.withTransaction' in app,
    "export writes question-version identity and snapshot": all(x in app for x in ('.put("questionVersions"', '.put("questionId", version.questionId)', '.put("versionNumber", version.versionNumber)', '.put("snapshotJson", version.snapshotJson)')),
    "export writes Exam history item snapshots": '.put("itemsJson", attempt.itemsJson)' in app,
    "import validates question-version snapshots": 'QuestionVersionRules.validateSnapshot(snapshot, questionId)' in app,
    "import validates cross-record advanced integrity before transaction": app.find('BackupAdvancedIntegrityRules.validate(questions, importedContentBlocks, importedQuestionParts, importedQuestionVersions)') < app.find('database.withTransaction', app.find('BackupAdvancedIntegrityRules.validate(questions, importedContentBlocks, importedQuestionParts, importedQuestionVersions)')),
    "import validates Exam history snapshots before transaction": app.find('ExamAttemptSnapshotRules.validate(itemSnapshots)') < app.find('database.withTransaction', app.find('ExamAttemptSnapshotRules.validate(itemSnapshots)')),
    "backup schema remains 15": '.put("schemaVersion", 15)' in app and 'schemaVersion in 1..15' in app,
    "advanced-format payload Room reopen regression exists": "advancedQuestionPayloadsAndVersionSnapshotsPersistAcrossRoomReopen" in room_tests,
    "Room reopen regression covers Numerical, Derivation, Multipart and Image Occlusion": all(f' type = "{kind}"' in room_tests for kind in ("Numerical", "Derivation", "Multipart", "Image Occlusion")) and "roundtrip-multipart" in room_tests and "roundtrip-occlusion-regions" in room_tests,
    "Room reopen regression compares complete content blocks, Multipart parts and version snapshots": "reopened.getContentBlocks(questionId).sortedBy { it.position }" in room_tests and 'reopened.getQuestionParts(\"roundtrip-multipart\")' in room_tests and "reopened.getQuestionVersionById(expected.id)" in room_tests,
    "editor update close/reopen regression exists": "editorUpdatePersistsNewPayloadAndPreviousVersionAcrossRoomReopen" in room_tests,
    "editor update regression snapshots the old question and dependent payload": all(x in room_tests for x in ("QuestionVersionRules.createSnapshot(old, oldBlocks, oldParts, oldCollectionIds)", "dao.getContentBlocks(updated.id)", "dao.getQuestionParts(updated.id)")),
    "editor update regression performs atomic dependent-row replacement": all(x in room_tests for x in ("db.withTransaction {", "dao.upsertQuestion(updated)", "dao.deleteContentBlocks(updated.id)", "dao.deleteQuestionParts(updated.id)", "dao.clearQuestionCollections(updated.id)")),
    "editor update regression verifies current content and old version after reopen": all(x in room_tests for x in ("reopened.getQuestion(updated.id)", "reopened.getQuestionVersionById(\"editor-roundtrip-version-1\")", "restoredOriginal.question.prompt", "restoredOriginal.contentBlocks", "restoredOriginal.parts", "restoredOriginal.collectionIds")),
    "editor update regression preserves saved Exam history across reopen": "reopened.getExamAttemptItemsJson(\"editor-roundtrip-exam\")" in room_tests and "editor-roundtrip-exam" in room_tests,
    "export and import both retain structured content-block identity and media fields": all(x in app for x in ('.put("contentBlocks"', '.put("id", block.id)', '.put("mediaBase64", block.mediaBase64)', 'root.optJSONArray("contentBlocks")', 'o.optString("mediaBase64")', 'o.optString("mediaMimeType")')),
    "export and import both retain Multipart part grading and tolerance fields": all(x in app for x in ('.put("questionParts"', '.put("absoluteTolerance", part.absoluteTolerance)', '.put("relativeTolerance", part.relativeTolerance)', '.put("acceptedAnswers", part.acceptedAnswers)', 'root.optJSONArray("questionParts")', 'o.optDouble("absoluteTolerance", 0.0)', 'o.optDouble("relativeTolerance", 0.0)', 'o.optString("acceptedAnswers")')),
    "export and import both retain Exam attempt scores and item snapshots": all(x in app for x in ('.put("examAttempts"', '.put("earnedPoints", attempt.earnedPoints)', '.put("possiblePoints", attempt.possiblePoints)', '.put("itemsJson", attempt.itemsJson)', 'root.optJSONArray("examAttempts")', 'o.optString("itemsJson", "[]")', 'earnedPoints = earned.coerceAtMost', 'possiblePoints = possible.coerceAtMost')),
    "export and import both retain question-version identity and snapshot data": all(x in app for x in ('.put("questionVersions"', '.put("id", version.id)', '.put("questionId", version.questionId)', '.put("versionNumber", version.versionNumber)', '.put("snapshotJson", version.snapshotJson)', 'root.optJSONArray("questionVersions")', 'val snapshot = o.optString("snapshotJson")')),
    "export and import both retain saved study-session filters": all(x in app for x in ('.put("studySessionPresets"', '.put("questionType", preset.questionType)', '.put("collectionId", preset.collectionId)', 'root.optJSONArray("studySessionPresets")', 'questionType = o.optString("questionType", "All")', 'collectionId = o.optString("collectionId")')),
    "advanced payload completeness prevents partial destructive replacement": all(x in app for x in ('contentBlocksPayloadComplete = contentArrayPayload != null', 'questionPartsPayloadComplete = partsArrayPayload != null', 'if (contentBlocksPayloadComplete) {', 'if (questionPartsPayloadComplete) {')),
    "advanced payload semantic validation precedes the restore transaction": app.find('BackupAdvancedIntegrityRules.validateQuestionPayloads(') < app.find('database.withTransaction', app.find('BackupAdvancedIntegrityRules.validateQuestionPayloads(')),
    "Exam history validation precedes the restore transaction": app.find('ExamAttemptSnapshotRules.validate(itemSnapshots)') < app.find('database.withTransaction', app.find('ExamAttemptSnapshotRules.validate(itemSnapshots)')),
}
for label, passed in checks.items(): print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
