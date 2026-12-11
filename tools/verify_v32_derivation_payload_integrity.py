#!/usr/bin/env python3
"""Guard strict derivation payload parsing and lossless editor serialization."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

rules = read("app/src/main/java/com/studyforge/app/data/DerivationRules.kt")
author = read("app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt")
rules_tests = read("app/src/test/java/com/studyforge/app/data/DerivationRulesTest.kt")
author_tests = read("app/src/test/java/com/studyforge/app/data/QuestionAuthoringRulesTest.kt")
workflow = read(".github/workflows/android-apk.yml")
checks = [
    ("derivation parser validates every nonblank source line", "fun validateSource(source: String)" in rules and "indexOfFirst" in rules and "split('|', limit = 5).size < 2" in rules),
    ("malformed mixed blocks are rejected rather than silently dropped", "validateSource(block.text)" in author),
    ("legacy five-column delimiters remain stable", "joinToString(\" | \", transform = ::encodeField)" in rules),
    ("literal pipe and broken-bar characters are escaped losslessly", '.replace("¦", "¦¦")' in rules and '.replace("|", "¦")' in rules and "private fun decodeField" in rules),
    ("accepted alternatives are decoded after delimiter splitting", ".split(';').map(::decodeField)" in rules),
    ("step-count and equation validation remain enforced", "steps.size > 40" in rules and "steps.any { it.equation.isBlank() }" in rules),
    ("unit tests cover lossless delimiter round trip", "structuredEditorRoundTripsPipeAndBrokenBarCharacters" in rules_tests),
    ("unit tests cover mixed malformed source lines", "strictSourceValidationRejectsMalformedLineEvenWhenOtherStepsAreValid" in rules_tests),
    ("authoring/import tests cover partially malformed blocks", "importedDerivationsRejectPartiallyMalformedBlocksInsteadOfDroppingLines" in author_tests),
    ("verifier is wired into Android CI", "verify_v32_derivation_payload_integrity.py" in workflow),
]
failed = [name for name, ok in checks if not ok]
for name, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"RESULT: {len(checks) - len(failed)}/{len(checks)} checks passed")
sys.exit(0 if not failed else 1)
