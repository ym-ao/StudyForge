#!/usr/bin/env python3
"""Source-contract checks for Study/Exam advanced response grading parity (V3.2 Batch 18)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt").read_text()
history = (ROOT / "app/src/main/java/com/studyforge/app/data/ExamResponseStatusRules.kt").read_text()
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
evaluator = (ROOT / "app/src/main/java/com/studyforge/app/data/ExamQuestionEvaluationRules.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/AdvancedQuestionResponseRulesTest.kt").read_text()
num_tests = (ROOT / "app/src/test/java/com/studyforge/app/data/NumericalTemplateAttemptRulesTest.kt").read_text()
checks = {
    "shared advanced response rules exist": "object AdvancedQuestionResponseRules" in rules,
    "multi-select completeness uses canonical selection decoder": "MultiSelectRules.hasSelection(responseEncoded)" in rules,
    "matching accepts structurally valid partial assignments as answered": "MatchingOrderingRules.hasMatchingResponse(responseEncoded, answerEncoded)" in rules,
    "ordering validates response against authored options": "MatchingOrderingRules.hasOrderingResponse(responseEncoded, items)" in rules,
    "image occlusion attempt completeness requires every authored region": "ImageOcclusionRules.hasAllRegionsAnswered(optionsJson, responseEncoded)" in rules,
    "image occlusion exact correctness still rejects extra region IDs": "ImageOcclusionRules.isCorrect(answerEncoded, responseEncoded)" in rules,
    "all advanced correctness uses canonical graders": all(x in rules for x in ("MultiSelectRules.isCorrect", "MatchingOrderingRules.isMatchingCorrect", "MatchingOrderingRules.isOrderingCorrect", "ImageOcclusionRules.isCorrect")),
    "history status shares the live completeness gate": "!hasResponse(type, answerEncoded, optionsJson, responseEncoded) -> Status.UNANSWERED" in rules and "else -> Status.INCORRECT" in rules,
    "exam history preserves compatibility facade": "AdvancedQuestionResponseRules.status" in history,
    "Study review uses shared advanced grader": '"Multi-select", "Matching", "Ordering", "Image Occlusion" -> AdvancedQuestionResponseRules.isCorrect' in study,
    "Exam completeness uses shared response rules": "AdvancedQuestionResponseRules.hasResponse(type, correctAnswer, optionsJson, response)" in evaluator,
    "Exam score uses shared advanced grader": 'AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson' in study,
    "multi-select parity regression test exists": "multiSelectCompletenessAndExactSetGradingAgree" in tests,
    "partial matching parity regression test exists": "partialMatchingIsAnsweredAndIncorrectAcrossStudyAndExam" in tests,
    "ordering parity regression test exists": "orderingRequiresAValidFullSequence" in tests,
    "image occlusion parity regression test exists": "imageOcclusionUsesTheSameWhitespaceTolerantExactGrader" in tests,
    "malformed payload parity test follows live completeness": "malformedResponsesFollowCanonicalExamCompletenessAndRemainUnanswered" in tests,
    "numerical attempt reproducibility regression test exists": "generatedVariantIsStableForSameAttemptAndQuestion" in num_tests,
    "numerical unit conversion and mismatch regression test exists": "generatedAnswerGradingHonorsUnitsAndRejectsDimensionMismatch" in num_tests,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
