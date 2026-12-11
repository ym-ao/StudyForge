#!/usr/bin/env python3
"""Source-contract checks for Exam history backup snapshot integrity (V3.2 Batch 22)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/ExamAttemptSnapshotRules.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/ExamAttemptSnapshotRulesTest.kt").read_text()
checks = {
    "Exam snapshot validator is centralized": "fun validate(items: JSONArray)" in rules,
    "non-object history entries are rejected": "is not an object" in rules,
    "duplicate saved positions are rejected": "Duplicate exam history position" in rules,
    "duplicate question identities are rejected": "Duplicate exam history question ID" in rules,
    "negative or non-finite item points are rejected": "invalid $field" in rules and "value.toDouble() >= 0.0" in rules,
    "multipart records are structurally checked": "invalid multipart record" in rules,
    "duplicate multipart IDs are rejected": "duplicate multipart ID" in rules,
    "multipart point values are checked": "invalid multipart $field" in rules,
    "import invokes validator for parsed history JSON": "ExamAttemptSnapshotRules.validate(itemSnapshots)" in app,
    "history validation occurs before import transaction": app.find("ExamAttemptSnapshotRules.validate(itemSnapshots)") < app.find("database.withTransaction", app.find("ExamAttemptSnapshotRules.validate(itemSnapshots)")),
    "current advanced snapshot regression exists": "acceptsCurrentAdvancedExamSnapshotShape" in tests,
    "legacy snapshot compatibility regression exists": "acceptsLegacySnapshotsWithoutOptionalIdentityFields" in tests,
    "malformed and duplicate snapshot regressions exist": all(x in tests for x in ("rejectsNonObjectHistoryItems", "rejectsDuplicatePositionsAndQuestionIds", "rejectsInvalidPointValuesAndDuplicateMultipartIds")),
}
for label, passed in checks.items(): print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
