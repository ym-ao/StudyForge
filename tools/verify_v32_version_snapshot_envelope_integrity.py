#!/usr/bin/env python3
"""Guard structural completeness and stable child identity for saved question versions (Batch 41.88)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionVersionRules.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/QuestionVersionRulesTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "snapshot envelope validates typed owner identity before decoding": "validateSnapshotEnvelope(root, questionId)" in rules and 'root.opt("id") !is String' in rules and 'root.optString("id") != questionId' in rules,
    "all persisted scalar content fields must be present and strings": '"prompt", "answer", "explanation", "subject", "chapter", "topic", "type"' in rules and 'root.opt(field) !is String' in rules,
    "content block, part and collection arrays must be present": all(f'root.optJSONArray("{field}")' in rules for field in ("contentBlocks", "parts", "collectionIds")),
    "child rows require stable unique IDs": 'if (id.isBlank())' in rules and 'if (!ids.add(id))' in rules,
    "child positions must be integral in-range non-negative and unique": 'position.toDouble() % 1.0 != 0.0' in rules and 'numericPosition > Int.MAX_VALUE.toDouble()' in rules and 'positionValue < 0' in rules and '!positions.add(positionValue)' in rules,
    "collection IDs must be nonblank strings and unique": 'value !is String || value.isBlank()' in rules and '!collectionIds.add(value)' in rules,
    "snapshot size is bounded before JSON restoration": 'snapshotJson.length <= 20_000_000' in rules,
    "missing-envelope regressions cover fields and arrays": "savedVersionValidationRejectsIncompleteSnapshotEnvelopeInsteadOfUsingRestoreFallbacks" in tests,
    "duplicate child and collection identity regressions exist": "savedVersionValidationRejectsDuplicateOrUnstableChildAndCollectionIdentity" in tests,
    "oversized and wrong-owner regressions exist": "savedVersionValidationRejectsOversizedAndWrongOwnerSnapshots" in tests,
    "new verifier is wired into Android CI": "tools/verify_v32_version_snapshot_envelope_integrity.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
