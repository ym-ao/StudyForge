#!/usr/bin/env python3
"""Guard canonical question-type dispatch across grading and import validation."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

response = read("app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt")
author = read("app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt")
registry = read("app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt")
response_tests = read("app/src/test/java/com/studyforge/app/data/AdvancedQuestionResponseRulesTest.kt")
author_tests = read("app/src/test/java/com/studyforge/app/data/QuestionAuthoringRulesTest.kt")
checks = [
    ("grading resolves types through the shared registry", "QuestionFormatRegistry.canonicalType(type)" in response),
    ("both completeness and correctness use canonical dispatch", response.count("when (canonicalType(type))") == 2),
    ("unknown types retain conservative generic fallback", "?: type.trim()" in response and "else -> responseEncoded == answerEncoded" in response),
    ("multi-select import validation uses canonical type", 'canonicalType(question.type) != "Multi-select"' in author),
    ("matching and ordering import validation is scoped by canonical type", 'canonicalType(question.type)' in author and '"Matching" -> MatchingOrderingRules.validateMatching' in author and '"Ordering" -> MatchingOrderingRules.validateOrdering' in author),
    ("image-occlusion import validation uses canonical type", 'canonicalType(question.type) != "Image Occlusion"' in author),
    ("response regression covers casing and surrounding whitespace for all advanced formats", "registeredAdvancedFormatsUseCanonicalDispatchForLegacyTypeCasingAndWhitespace" in response_tests and all(x in response_tests for x in ["MULTI-SELECT", "MATCHING", "ORDERING", "IMAGE OCCLUSION"])),
    ("import regression covers legacy type formatting", "importedAdvancedFormatValidationUsesCanonicalRegisteredTypes" in author_tests and "MATCHING" in author_tests and "MULTI-SELECT" in author_tests and "IMAGE OCCLUSION" in author_tests),
    ("registry canonicalization remains trim-and-case insensitive", "type.trim().lowercase()" in registry),
]
failed = [name for name, ok in checks if not ok]
for name, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"RESULT: {len(checks) - len(failed)}/{len(checks)} checks passed")
sys.exit(0 if not failed else 1)
