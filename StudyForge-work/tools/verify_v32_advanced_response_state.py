#!/usr/bin/env python3
"""Source-contract checks for truthful advanced-question answered state (V3.2 Batch 15)."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/MatchingOrderingRules.kt").read_text()
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
evaluator = (ROOT / "app/src/main/java/com/studyforge/app/data/ExamQuestionEvaluationRules.kt").read_text()
advanced = (ROOT / "app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/MatchingOrderingRulesTest.kt").read_text()
checks = {
    "partial matching uses authored-pair validation": "fun hasMatchingResponse(encoded: String, authoredPairs: String)" in rules,
    "matching rejects unknown left keys": "response.keys.all { it in authored.keys }" in rules,
    "matching rejects unknown right values": "response.values.all { it in authored.values }" in rules,
    "matching rejects duplicate right assignments": "response.values.size == response.values.distinct().size" in rules,
    "empty matching remains unanswered": "if (authored.isEmpty() || response.isEmpty()) return false" in rules,
    "ordering response validates against authored items": "fun hasOrderingResponse(encoded: String, authoredItems: Collection<String>)" in rules,
    "ordering rejects unknown items": "response.all { it in authored }" in rules,
    "ordering requires a saved non-empty sequence": "if (authored.size < 2 || response.isEmpty()) return false" in rules,
    "Study and Exam matching answer state uses shared partial response rule": "AdvancedQuestionResponseRules.hasResponse(type, correctAnswer, optionsJson, response)" in evaluator and "MatchingOrderingRules.hasMatchingResponse(responseEncoded, answerEncoded)" in advanced,
    "Study and Exam ordering answer state uses shared saved sequence rule": '"Ordering" -> {' in advanced and "MatchingOrderingRules.hasOrderingResponse(responseEncoded, items)" in advanced and "AdvancedQuestionResponseRules.hasResponse(type, correctAnswer, optionsJson, response)" in evaluator,
    "partial matching regression coverage exists": "partialMatchingCountsAsAnsweredOnlyForValidAuthoredSelections" in tests,
    "untouched ordering regression coverage exists": "orderingDefaultDisplayIsNotCountedUntilASequenceIsSaved" in tests,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
