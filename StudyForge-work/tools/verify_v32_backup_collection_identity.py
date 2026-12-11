#!/usr/bin/env python3
"""Static contract for unambiguous collection identity in backup imports."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupCollectionIdentityRules.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupCollectionIdentityRulesTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
checks = {
    "collection identity validation is a dedicated rule": "object BackupCollectionIdentityRules" in rules,
    "blank collection IDs are rejected": 'it.id.isBlank()' in rules and "blank ID" in rules,
    "duplicate stable IDs are rejected": 'groupingBy { it.id }.eachCount()' in rules and "duplicate collection ID" in rules,
    "collection display names are not used as identity": 'groupingBy { it.id }' in rules and 'groupingBy { it.name }' not in rules,
    "backup validates parsed collections before mutation": app.index("BackupCollectionIdentityRules.validate(collections)") < app.index("val links = mutableListOf<QuestionCollectionCrossRef>()"),
    "backup import reports identity validation errors": "Backup collection identity validation failed" in app,
    "same ID with different names is covered": "duplicateCollectionIdsAreRejectedEvenWhenNamesDiffer" in tests,
    "blank IDs are covered": 'id = " "' in tests,
    "duplicate names with distinct IDs remain valid": "blankIdsAreRejectedButDuplicateNamesRemainValid" in tests and 'id = "physics-a"' in tests and 'id = "physics-b"' in tests,
    "verifier is registered in Android CI": "tools/verify_v32_backup_collection_identity.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
