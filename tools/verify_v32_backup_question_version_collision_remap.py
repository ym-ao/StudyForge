#!/usr/bin/env python3
"""Static contract for deterministic, append-only question-version collision remapping."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupQuestionVersionRules.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
unit = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupQuestionVersionRulesTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
start = app.index("val occupiedVersionSlots = relevantQuestionVersionRows")
end = app.index("pendingVersionSnapshots.map", start)
restore = app[start:end]
checks = {
    "next-version helper is defined": "fun nextAvailableVersionNumber(questionId: String, history: List<QuestionVersionEntity>): Int" in rules,
    "next-version helper uses the maximum for the matching question": "filter { it.questionId == questionId }.maxOfOrNull { it.versionNumber }" in rules,
    "empty history starts at version one": "?: 0) + 1" in rules,
    "restore maintains a growing in-memory history": "val occupiedVersionSlots = relevantQuestionVersionRows" in restore,
    "idempotency checks the growing history": "snapshotSlot in existingSnapshotSlots" in restore,
    "slot collisions check the growing history": "occupiedVersionSlots" in restore and "incomingVersion.versionNumber" in restore,
    "collision remapping uses append-only numbering": "nextVersionByQuestion[questionId]" in restore,
    "remapped rows receive fresh row IDs": "id = UUID.randomUUID().toString()" in restore,
    "successfully restored rows update the growing history": "versionsToInsert += safeVersion" in restore,
    "unit test covers gaps and per-question maxima": "nextAvailableVersionNumberAppendsAfterHighestExistingVersionIncludingGaps" in unit,
    "unit test covers successive remaps": "successiveRemappedVersionsUseTheGrowingRestoreHistory" in unit,
    "collision-remap verifier is registered in Android CI": "tools/verify_v32_backup_question_version_collision_remap.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
