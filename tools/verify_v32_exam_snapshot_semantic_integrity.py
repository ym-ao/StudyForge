#!/usr/bin/env python3
"""Guard strict-but-legacy-compatible Exam history backup snapshot validation."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/ExamAttemptSnapshotRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/ExamAttemptSnapshotRulesTest.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
checks = {
    "history positions require exact integral numeric values": "exactLong(item.opt(\"position\"))" in rules and "position > Int.MAX_VALUE" in rules,
    "point fields reject strings, negatives and non-finite values": "item.opt(field) as? Number" in rules and "isFinite() && value.toDouble() >= 0.0" in rules,
    "text and Boolean fields reject coerced JSON types": "optionalString(item" in rules and "optionalBoolean(item" in rules,
    "persisted response status is restricted to the shared enum": "ExamResponseStatusRules.Status.values()" in rules,
    "multipart container rejects a non-array value": 'item.has("parts") && !item.isNull("parts") && item.optJSONArray("parts") == null' in rules,
    "multipart rows validate text and Boolean types": "optionalString(part" in rules and "optionalBoolean(part" in rules,
    "multipart status is restricted to its shared enum": "MultipartExamRules.PartStatus.values()" in rules,
    "multipart awarded points cannot exceed possible points": "awarded.toDouble() > possible.toDouble()" in rules,
    "self-contained Numerical snapshot validation remains": "ExamAttemptHistoryRules.isValidNumericalAttemptSnapshot" in rules,
    "legacy optional fields remain accepted": "acceptsLegacyHistoryWithAbsentOptionalFieldsAndCurrentMultipartStatuses" in tests,
    "fractional/coerced positions and point fields are covered": "rejectsCoercedOrFractionalPositionAndPointFields" in tests,
    "invalid status and wrong-typed fields are covered": "rejectsInvalidStatusAndWrongTypedHistoryFields" in tests,
    "malformed multipart fields and impossible awards are covered": "rejectsMalformedMultipartFieldsAndImpossibleAwards" in tests,
    "backup import invokes snapshot validation before persistence": app.index("ExamAttemptSnapshotRules.validate(itemSnapshots)") < app.index("dao.upsertExamAttempts(importedExamAttempts)"),
    "verifier is wired into Android CI": "tools/verify_v32_exam_snapshot_semantic_integrity.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
