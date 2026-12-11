#!/usr/bin/env python3
"""Source-contract checks for validated advanced question-version snapshots (V3.2 Batch 17)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionVersionRules.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/QuestionVersionRulesTest.kt").read_text()
checks = {
    "version snapshots expose a shared validation entry point": "fun validateSnapshot(snapshotJson: String, questionId: String): String?" in rules,
    "snapshot identity is checked through restore": "restore(snapshotJson, QuestionEntity(id = questionId" in rules,
    "multi-select snapshots use canonical validation": "validateImportedMultiSelect(question)" in rules,
    "matching and ordering snapshots use canonical validation": "validateImportedMatchingOrdering(question)" in rules,
    "image occlusion snapshots require valid embedded media": "validateImportedImageOcclusion(question, restored.contentBlocks)" in rules,
    "derivation snapshots use canonical validation": "validateImportedDerivations(restored.contentBlocks)" in rules,
    "all content blocks and parts are validated": "validateBlocks(restored.contentBlocks)" in rules and "validateParts(restored.parts)" in rules,
    "backup version imports validate before staging": "QuestionVersionRules.validateSnapshot(snapshot, questionId)" in app,
    "version restore validates before database transaction": app.find("QuestionVersionRules.validateSnapshot(version.snapshotJson") < app.find("database.withTransaction", app.find("QuestionVersionRules.validateSnapshot(version.snapshotJson")),
    "invalid version imports fail with question context": '"Question version $questionId is invalid:' in app,
    "advanced payload snapshot regression tests exist": "savedVersionValidationRejectsMalformedAdvancedPayloadsBeforeRestore" in tests,
    "derivation, image occlusion, and identity regression tests exist": all(x in tests for x in ("savedVersionValidationRejectsMalformedDerivationAndImageOcclusionContent", "savedVersionIdentityMustMatchRequestedQuestion")),
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
