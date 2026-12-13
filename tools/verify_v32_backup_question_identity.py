#!/usr/bin/env python3
"""Static integration guard for strict question identity validation on backup import."""
from pathlib import Path
import re
root = Path(__file__).resolve().parents[1]
app = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
rules = (root / "app/src/main/java/com/studyforge/app/data/BackupQuestionIdentityRules.kt").read_text()
test = (root / "app/src/test/java/com/studyforge/app/data/BackupQuestionIdentityRulesTest.kt").read_text()
workflow = (root / ".github/workflows/android-apk.yml").read_text()
checks = {
    "blank IDs rejected": 'questions.firstOrNull { it.id.isBlank() }' in rules,
    "duplicate IDs rejected": 'questions.groupingBy { it.id }.eachCount()' in rules,
    "stable duplicate identity included in diagnostic": 'Backup contains duplicate question ID: $duplicateId' in rules,
    "validation occurs before first database transaction": app.index('BackupQuestionIdentityRules.validate(questions)') < app.index('database.withTransaction {', re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start()),
    "blank-ID unit regression exists": 'blankQuestionIdsAreRejected' in test,
    "duplicate-ID unit regression exists": 'duplicateQuestionIdsAreRejectedEvenWhenContentDiffers' in test,
    "distinct IDs remain supported": 'distinctQuestionIdsRemainValid' in test,
    "CI runs identity integration verifier": 'tools/verify_v32_backup_question_identity.py' in workflow,
}
for label, ok in checks.items(): print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"RESULT: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
