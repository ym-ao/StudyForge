#!/usr/bin/env python3
"""Guard backup restore's cross-format advanced-payload semantics."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/BackupAdvancedIntegrityRules.kt").read_text()
authoring = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
pack = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BackupAdvancedIntegrityRulesTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "backup semantic validator is centralized": "fun validateQuestionPayloads(" in rules,
    "incomplete snapshots do not enforce required block relationships": "if (contentBlocksComplete)" in rules,
    "incomplete snapshots do not enforce required multipart relationships": "if (questionPartsComplete)" in rules,
    "numerical template association and codec validity are checked": "validateImportedNumerical" in authoring and "NumericalTemplateCodec.fromContentBlocks" in authoring,
    "numerical placeholders are checked against declared variables": "undefined variable" in authoring and "placeholders.all { it in known }" in authoring,
    "derivation questions require a structured block with whitespace-tolerant kind matching": "validateImportedDerivationQuestion" in authoring and "Derivation questions need a DERIVATION content block." in authoring and 'block.kind.trim().equals("DERIVATION"' in authoring,
    "multipart questions require at least one part": "validateImportedMultipart" in authoring and "Multipart questions need at least one part." in authoring,
    "MCQ and True/False answers must match unique options": "validateImportedSingleChoice" in authoring and "options.contains(question.answer)" in authoring,
    "Cloze questions must contain a valid deletion": "validateImportedCloze" in authoring and "ClozeRules.hasCloze" in authoring,
    "multipart numeric/prompt fields are validated": "QuestionAuthoringRules.validateParts(questionParts)" in rules,
    "backup semantic validation runs before Room transaction": app.find("validateQuestionPayloads(") < app.find("database.withTransaction", app.find("validateQuestionPayloads(")),
    "Question Pack shares the same numerical and derivation validation": "validateImportedNumerical(question, blocks)" in pack and "validateImportedDerivationQuestion(question, blocks)" in pack,
    "regression tests cover valid numerical templates and missing template payloads": "completeNumericalBackupRequiresOneValidTemplateAndKnownPlaceholders" in tests,
    "regression tests cover partial snapshots and multipart semantics": "completeDerivationAndMultipartBackupsRequireTheirPayloads" in tests and "invalidMultipartPartValuesAreRejectedDuringBackupPreflight" in tests,
    "regression tests cover MCQ and Cloze backup validation": "backupPreflightValidatesSingleChoiceAndClozeSemantics" in tests,
    "invalid multipart numeric values are rejected instead of silently rewritten": "require(points.isFinite()" in app and "require(absoluteTolerance.isFinite()" in app and "require(relativeTolerance.isFinite()" in app,
    "new verifier is wired into Android CI": "tools/verify_v32_backup_question_payload_semantics.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
