#!/usr/bin/env python3
"""Source-contract checks for V3.2 Matching and Ordering question formats."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
def read(path):
    return (ROOT / path).read_text(encoding="utf-8")

rules = read("app/src/main/java/com/studyforge/app/data/MatchingOrderingRules.kt")
author = read("app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt")
interchange = read("app/src/main/java/com/studyforge/app/data/QuestionInterchange.kt")
editor = read("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
study = read("app/src/main/java/com/studyforge/app/ui/StudyScreens.kt")
database = read("app/src/main/java/com/studyforge/app/data/StudyDatabase.kt")
registry = read("app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt")
repository = read("app/src/main/java/com/studyforge/app/data/QuestionRepository.kt")
tests = read("app/src/test/java/com/studyforge/app/data/MatchingOrderingRulesTest.kt")
interchange_tests = read("app/src/test/java/com/studyforge/app/data/QuestionInterchangeTest.kt")
checks = [
    ("matching pair parser uses explicit separator", 'split("=>", limit = 2)' in rules),
    ("matching requires at least two pairs", 'Matching needs at least two' in rules),
    ("matching left values must be unique", 'pairs.map { it.left }.distinct()' in rules),
    ("matching right values must be unique", 'pairs.map { it.right }.distinct()' in rules),
    ("matching canonical payload is JSON object", 'JSONObject()' in rules and 'fun encodePairs' in rules),
    ("matching exact-set grading exists", 'fun isMatchingCorrect' in rules and 'actual == expected' in rules),
    ("ordering canonical payload is JSON array", 'fun encodeOrder' in rules and 'JSONArray(' in rules),
    ("ordering validates exact item membership", 'expected.toSet() != values.toSet()' in rules),
    ("ordering grading is sequence-sensitive", 'actual == expected' in rules),
    ("empty matching response is not answered", 'fun hasMatchingResponse' in rules),
    ("empty ordering response is not answered", 'fun hasOrderingResponse' in rules),
    ("backup import validates advanced types", 'validateImportedMatchingOrdering' in author),
    ("matching backup validation checks payload", 'MatchingOrderingRules.validateMatching' in author),
    ("ordering backup validation checks payload", 'MatchingOrderingRules.validateOrdering' in author),
    ("CSV accepts matching and ordering", '"Matching", "Ordering"' in interchange),
    ("CSV matching rows are validated", 'canonicalType == "Matching"' in interchange),
    ("CSV ordering rows are validated", 'canonicalType == "Ordering"' in interchange),
    ("editor exposes both question formats", '"Matching", "Ordering"' in editor),
    ("editor uses left-right pair authoring", 'Pairs (one Left => Right per line)' in editor),
    ("editor exposes correct sequence field", 'Correct order (one item per line)' in editor),
    ("Study renders matching radio choices", 'canonicalQuestionType(q) == "Matching"' in study and 'RadioButton' in study),
    ("Study renders accessible ordering move controls", 'canonicalQuestionType(q) == "Ordering"' in study and 'Text("Move up")' in study and 'Text("Move down")' in study and 'contentDescription = "Move $item up' in study and 'contentDescription = "Move $item down' in study),
    ("Study and Exam grading share matching/ordering rules", "AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson" in study and "MatchingOrderingRules.isMatchingCorrect(answerEncoded, responseEncoded)" in (ROOT / "app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt").read_text() and "MatchingOrderingRules.isOrderingCorrect(answerEncoded, responseEncoded)" in (ROOT / "app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt").read_text()),
    ("Exam registry and SQL query include both advanced formats",
     'Definition("Matching", "matching", Destination.STANDARD_REVIEW, examSupported = true)' in registry
     and 'Definition("Ordering", "ordering", Destination.STANDARD_REVIEW, examSupported = true)' in registry
     and "QuestionFormatRegistry.examSupportedTypes()" in repository
     and "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:examSupportedTypes)" in database
     and ":mode != 'Exam' OR trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:examSupportedTypes)" in database),
    ("learner type filters include advanced formats", '"Multi-select", "Matching", "Ordering"' in study),
    ("regression tests cover matching and ordering", 'matchingGradingRequiresEveryExactPair' in tests and 'orderingGradingIsSequenceSensitive' in tests),
    ("CSV export/import round-trip has regression coverage", 'matchingAndOrderingCsvRoundTripCanonicalPayloads' in interchange_tests),
]
failed = [name for name, ok in checks if not ok]
for name, ok in checks:
    print(("PASS" if ok else "FAIL") + " - " + name)
print(f"{len(checks) - len(failed)}/{len(checks)} source-contract checks passed")
if failed:
    raise SystemExit(1)
