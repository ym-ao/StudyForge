#!/usr/bin/env python3
"""Static checks for backup preset identity and cross-record restore ordering."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
RULES = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupPresetIdentityRules.kt").read_text(encoding="utf-8")
TESTS = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupPresetIdentityRulesTest.kt").read_text(encoding="utf-8")
WORKFLOW = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
match = re.search(r"(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", APP)
if match is None:
    raise SystemExit("FAIL: could not locate private/internal suspend importBackup declaration")
IMPORT = APP[match.start():]
checks = {
    "saved-filter preset identities are validated before transaction": IMPORT.index("validateSavedFilters(savedPresets)") < IMPORT.index("database.withTransaction"),
    "study-session preset identities are validated before transaction": IMPORT.index("validateStudySessions(importedSessionPresets)") < IMPORT.index("database.withTransaction"),
    "duplicate saved-filter IDs are rejected": "validateSavedFilters" in RULES and '"saved-filter preset"' in RULES,
    "duplicate study-session IDs are rejected": "validateStudySessions" in RULES and '"study-session preset"' in RULES,
    "blank IDs are rejected by shared identity validator": 'ids.firstOrNull { it.isBlank() }' in RULES,
    "duplicate IDs are rejected by shared identity validator": 'ids.groupingBy { it }.eachCount()' in RULES,
    "saved-filter duplicate regression is covered": "rejectsDuplicateSavedFilterIdentityEvenWhenContentDiffers" in TESTS,
    "study-session duplicate regression is covered": "rejectsDuplicateStudySessionIdentity" in TESTS,
    "blank identity regression is covered": "rejectsBlankSavedFilterIdentity" in TESTS,
    "cross-record verifier is registered in CI": "tools/verify_backup_cross_record_consistency.py" in WORKFLOW,
    "collection links are still validated after parent records are merged": IMPORT.index("dao.upsertCollections(collections)") < IMPORT.index("BackupCollectionLinkRules.validate(links"),
    "review history is still validated after question merge": IMPORT.index("dao.upsertQuestions(safeQuestions)") < IMPORT.index("BackupReviewLogRules.validate(reviewLogs"),
    "exam history identity validation remains in restore transaction": "BackupExamAttemptRules.validate(importedExamAttempts" in APP,
    "question-version identity validation uses scoped identity projections": (
        "BackupQuestionVersionRules.validateAgainstIdentityRows(importedQuestionVersions, relevantQuestionVersionRows)" in IMPORT
        and "getQuestionVersionIdentityRowsForQuestions(it)" in IMPORT
        and "getQuestionVersionIdentityRowsByIds(it)" in IMPORT
    ),
    "question-version restore preserves deterministic ordering and batched insert": (
        "BackupQuestionVersionRules.orderedForRestore(importedQuestionVersions)" in IMPORT
        and "dao.insertQuestionVersions(versionsToInsert)" in IMPORT
    ),
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
