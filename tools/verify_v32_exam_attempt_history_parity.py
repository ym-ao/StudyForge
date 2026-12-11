#!/usr/bin/env python3
"""Guard self-contained Exam history snapshots and advanced-format detail parity."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RULES = ROOT / "app/src/main/java/com/studyforge/app/data/ExamAttemptHistoryRules.kt"
SCREEN = ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt"
TEST = ROOT / "app/src/test/java/com/studyforge/app/data/ExamAttemptHistoryRulesTest.kt"
COMPOSE_TEST = ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt"
ROOM_TEST = ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt"
BACKUP_RULES = ROOT / "app/src/main/java/com/studyforge/app/data/ExamAttemptSnapshotRules.kt"
BACKUP_TEST = ROOT / "app/src/test/java/com/studyforge/app/data/ExamAttemptSnapshotRulesTest.kt"
WORKFLOW = ROOT / ".github/workflows/android-apk.yml"

def read(path: Path) -> str:
    if not path.is_file():
        raise SystemExit(f"FAIL missing {path.relative_to(ROOT)}")
    return path.read_text(encoding="utf-8")

rules, screen, test, compose_test, room_test, backup_rules, backup_test, workflow = map(read, (RULES, SCREEN, TEST, COMPOSE_TEST, ROOM_TEST, BACKUP_RULES, BACKUP_TEST, WORKFLOW))
checks = {
    "history rules own a versioned numerical snapshot": "object ExamAttemptHistoryRules" in rules and "SNAPSHOT_VERSION = 1" in rules,
    "snapshot preserves template identity and version": 'put("templateId", variant.templateId)' in rules and 'put("templateVersion", variant.templateVersion)' in rules,
    "snapshot preserves deterministic seed": 'put("seed", variant.seed)' in rules,
    "snapshot preserves exact generated variables": 'put("values", JSONObject()' in rules and 'variant.values.toSortedMap()' in rules,
    "snapshot preserves numeric answer and display unit": 'put("answerValue", variant.answer)' in rules and 'put("answerDisplay", answerDisplay)' in rules and 'put("answerUnit", variant.answerUnit)' in rules,
    "snapshot preserves generated prompt and explanation": 'put("prompt", variant.prompt)' in rules and 'put("explanation", variant.explanation)' in rules,
    "snapshot preserves grading tolerances and precision": all(x in rules for x in ('put("absoluteTolerance"', 'put("relativeTolerance"', 'put("decimalPlaces"', 'put("significantFigures"')),
    "snapshot preserves generated choice labels and correctness": 'put("choices", JSONArray()' in rules and 'put("correct", option.isCorrect)' in rules,
    "snapshot rejects mismatched template identity": 'variant.templateId == template.id' in rules and 'variant.templateVersion == template.version' in rules,
    "snapshot rejects non-finite generated values": 'variant.values.values.all(Double::isFinite)' in rules and 'variant.answer.isFinite()' in rules,
    "snapshot rejects missing or unexpected generated variables": "variant.values.keys == template.variables.map { it.name }.toSet()" in rules and "snapshotRejectsMissingOrUnexpectedGeneratedVariables" in test,
    "snapshot rejects invalid template metadata and answer-unit mismatch": "template.decimalPlaces in 0..10" in rules and "variant.answerUnit == template.answerUnit" in rules and "snapshotRejectsInvalidTemplateMetadataAndMismatchedAnswerUnit" in test,
    "snapshot structural validator checks generated values": "fun isValidNumericalAttemptSnapshot" in rules and 'snapshot.optJSONObject("values")' in rules and "exactLong(seed)" in rules,
    "snapshot validator enforces bounded variable maps and valid identifiers": "values.length() <= 32" in rules and 'Regex("[A-Za-z][A-Za-z0-9_]{0,31}")' in rules,
    "snapshot validator requires exact integer seed and template version": "exactLong(seed) != null" in rules and "templateVersionValid" in rules and "decimalPlacesValue in 0L..10L" in rules,
    "snapshot validator enforces bounded unique MCQ options": "choices.length() in 2..6" in rules and "distinct().size == labels.size" in rules and "correctFlags.count { it == true } == 1" in rules,
    "snapshot validator rejects coerced field types": "answerUnit is String" in rules and "explanation is String" in rules and "correctFlags.all { it is Boolean }" in rules,
    "JUnit covers malformed sets, numeric entry and bounds": all(x in test for x in ("structuralValidatorRejectsMalformedChoiceSetsAndCoercedFieldTypes", "numericEntrySnapshotAndEmptyVariableMapRemainValid", "structuralValidatorRejectsFractionalSeedAndOversizedVariableMap")),
    "Exam persists full Numerical snapshot": '.put("numericalAttempt", numericalVariantFor(question)' in screen and 'ExamAttemptHistoryRules.numericalAttemptSnapshot' in screen,
    "history renders exact generated variable values": 'Generated attempt values' in screen and 'values.keys().asSequence().sorted()' in screen,
    "history prefers choices embedded in the self-contained snapshot": 'item.optJSONObject("numericalAttempt")?.optJSONArray("choices")' in screen and '?: item.optJSONArray("generatedNumericalOptions")' in screen,
    "history renders saved expected result and explanation": 'Generated expected result:' in screen and 'Generated explanation:' in screen,
    "history displays persisted status for generated Numerical attempts": 'if (persistedStatus != null || historyType in setOf(' in screen,
    "legacy Numerical attempt history remains readable": 'Legacy Numerical attempt: seed' in screen,
    "Image Occlusion history displays human-readable region labels": '${region.optString("label")} ($regionId)' in screen,
    "Multipart history exposes per-part status and manual award provenance": 'manual award; automatic' in screen and 'part.optString("status")' in screen,
    "backup preflight validates new numerical history snapshots": 'ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot(numericalAttempt)' in backup_rules,
    "backup accepts complete and rejects malformed Numerical history": all(x in backup_test for x in ('acceptsSelfContainedNumericalAttemptHistory', 'acceptsExplicitNullNumericalSnapshotForNonNumericalQuestion', 'rejectsMalformedPresentNumericalAttemptHistory')),
    "JUnit covers snapshot values, options and malformed payloads": all(x in test for x in ('snapshotRetainsExactGeneratedValuesAndGradingContext', 'snapshotRetainsGeneratedChoiceLabelsAndSingleCorrectChoice', 'malformedOrMismatchedAttemptCannotBePersistedAsValidHistory')),
    "Compose history test covers Multi-select Matching and Ordering detail parity": all(x in compose_test for x in ("examHistoryRendersSavedMultiSelectMatchingAndOrderingResponses", "Expected: A; B", "B → Not matched (expected: y)", "Expected sequence: A → B → C")),
    "Study Log retry retains question identity and failure context": all(x in compose_test for x in ("studyLogRetryUsesSavedQuestionIdentityAndPreservesFailureContext", "Original prompt retained in the incident", "Original required-content failure message", 'onNodeWithText("Original required-content failure message").assertExists()')),
    "Room runtime fixture round-trips advanced Exam history JSON": "examHistoryItemsJsonRoundTripsAdvancedResponseSnapshots" in room_test and "getExamAttemptItemsJson(attempt.id)" in room_test,
    "CI executes history parity verifier": "python3 tools/verify_v32_exam_attempt_history_parity.py" in workflow,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'} {name}")
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
