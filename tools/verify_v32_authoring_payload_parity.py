#!/usr/bin/env python3
"""Guard the shared advanced-format authoring validation boundary."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
rules_path = ROOT / "app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt"
ui_path = ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt"
test_path = ROOT / "app/src/test/java/com/studyforge/app/data/QuestionAuthoringRulesTest.kt"
workflow_path = ROOT / ".github/workflows/android-apk.yml"
rules = rules_path.read_text()
ui = ui_path.read_text()
tests = test_path.read_text()
workflow = workflow_path.read_text()
checks = [
    ("shared final authoring gate exists", "fun validateForAuthoring(" in rules),
    ("MCQ and True/False use shared option membership validation", "validateImportedSingleChoice(question)?.let" in rules),
    ("Multi-select uses shared answer-set validation", "validateImportedMultiSelect(question)?.let" in rules),
    ("Matching and Ordering use shared semantic validation", "validateImportedMatchingOrdering(question)?.let" in rules),
    ("Cloze requires a valid deletion marker", "validateImportedCloze(question)?.let" in rules),
    ("Numerical validates template and variable placeholders", "validateImportedNumerical(question, blocks)?.let" in rules),
    ("Derivation requires a structured block", "validateImportedDerivationQuestion(question, blocks)?.let" in rules),
    ("Multipart requires at least one valid part", "validateImportedMultipart(question, parts)?.let" in rules),
    ("Image Occlusion validates diagram and accessible description", "validateImportedImageOcclusion(question, blocks)?.let" in rules),
    ("all structured blocks and parts receive final validation", "validateBlocks(blocks)?.let" in rules and "validateParts(parts)?.let" in rules),
    ("editor invokes final shared gate before persistence callback", "QuestionAuthoringRules.validateForAuthoring(" in ui and "if (authoringIssue != null)" in ui),
    ("regression tests cover Numerical missing and undefined placeholders", "validateForAuthoring(numerical, emptyList(), emptyList())" in tests and "Find {missing}" in tests),
    ("regression tests cover Derivation and Multipart required payloads", "author-derivation" in tests and "author-multipart" in tests),
    ("regression tests cover Cloze and single-choice membership", "author-cloze" in tests and "author-mcq" in tests),
    ("regression tests cover Matching, Ordering and Multi-select", "author-matching" in tests and "author-ordering" in tests and "author-multi" in tests),
    ("regression tests cover Image Occlusion media integrity", "author-occlusion" in tests and "not-base64" in tests),
    ("verifier is wired into Android CI", "tools/verify_v32_authoring_payload_parity.py" in workflow),
    ("backup and version validators continue sharing authoring rules", "QuestionAuthoringRules.validateImportedNumerical" in (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionVersionRules.kt").read_text() and "QuestionAuthoringRules.validateImportedNumerical" in (ROOT / "app/src/main/java/com/studyforge/app/data/BackupAdvancedIntegrityRules.kt").read_text()),
]
for label, passed in checks:
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"RESULT: {sum(ok for _, ok in checks)}/{len(checks)} checks passed")
sys.exit(0 if all(ok for _, ok in checks) else 1)
