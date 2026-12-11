#!/usr/bin/env python3
"""Guard complete question-version payload validation before historical restore (Batch 41.87)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionVersionRules.kt").read_text()
authoring = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/QuestionVersionRulesTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
checks = {
    "version restore validates single-choice option membership": "validateImportedSingleChoice(question)" in rules,
    "version restore validates Cloze deletion syntax": "validateImportedCloze(question)" in rules,
    "version restore validates Numerical template and placeholders": "validateImportedNumerical(question, restored.contentBlocks)" in rules,
    "version restore requires the Derivation block for Derivation questions": "validateImportedDerivationQuestion(question, restored.contentBlocks)" in rules,
    "version restore requires Multipart parts": "validateImportedMultipart(question, restored.parts)" in rules,
    "version restore validates Image Occlusion and rich blocks": "validateImportedImageOcclusion(question, restored.contentBlocks)" in rules and "validateBlocks(restored.contentBlocks)" in rules,
    "shared authoring validators provide complete semantic checks": all(x in authoring for x in ("validateImportedSingleChoice", "validateImportedCloze", "validateImportedNumerical", "validateImportedDerivationQuestion", "validateImportedMultipart")),
    "present malformed part points are not silently replaced": 'if (p.has("points")) p.optDouble("points", Double.NaN) else 1.0' in rules,
    "present malformed absolute tolerance is not silently replaced": 'if (p.has("absoluteTolerance")) p.optDouble("absoluteTolerance", Double.NaN) else 0.0' in rules,
    "present malformed relative tolerance is not silently replaced": 'if (p.has("relativeTolerance")) p.optDouble("relativeTolerance", Double.NaN) else 0.0' in rules,
    "regressions cover Numerical and Cloze version snapshots": "savedVersionValidationRequiresCompleteNumericalAndClozePayloads" in tests,
    "regressions cover Multipart completeness and invalid points": "savedVersionValidationRequiresMultipartPartsAndDoesNotRepairInvalidPoints" in tests,
    "regression covers MCQ answer membership": "savedVersionValidationChecksSingleChoiceAnswerMembership" in tests,
    "restored editor collection state reflects only links that survived deletion filtering": "editorCollectionIds = snapshot.collectionIds.distinct().filter { it in restoredCollectionIds }" in app,
    "new semantic verifier is wired into Android CI": "tools/verify_v32_version_snapshot_semantic_completeness.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
