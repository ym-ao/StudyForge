#!/usr/bin/env python3
"""Source-contract checks for advanced-format exam-history status parity (V3.2 Batch 16)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/ExamResponseStatusRules.kt").read_text()
shared = (ROOT / "app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt").read_text()
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/ExamResponseStatusRulesTest.kt").read_text()
checks = {
    "shared history status model exists": "object ExamResponseStatusRules" in rules,
    "multi-select history delegates to exact-set grader": "AdvancedQuestionResponseRules.status" in rules and "MultiSelectRules.isCorrect(answerEncoded, responseEncoded)" in shared,
    "matching partial response is answered but not correct": "MatchingOrderingRules.hasMatchingResponse(responseEncoded, answerEncoded)" in shared and "MatchingOrderingRules.isMatchingCorrect(answerEncoded, responseEncoded)" in shared,
    "ordering history validates authored sequence": "MatchingOrderingRules.hasOrderingResponse(responseEncoded, items)" in shared,
    "image occlusion history delegates to canonical exact-region grader": "ImageOcclusionRules.isCorrect(answerEncoded, responseEncoded)" in shared,
    "whitespace-only image labels use shared correctness semantics": "normalizeLabel" in (ROOT / "app/src/main/java/com/studyforge/app/data/ImageOcclusionRules.kt").read_text() and "ImageOcclusionRules.isCorrect(answerEncoded, responseEncoded)" in shared,
    "history fallback uses canonical response completeness": '!hasResponse(type, answerEncoded, optionsJson, responseEncoded) -> Status.UNANSWERED' in shared,
    "new exam snapshots persist evaluator-derived answer status": '.put("answerStatus", evaluation(question).status.name)' in study,
    "history renders persisted or backward-compatible status": 'item.optString("answerStatus")' in study and "ExamResponseStatusRules.status(" in study,
    "image region history uses shared region result": "val regionResults = ImageOcclusionRules.gradeRegions" in study,
    "multi-select history status tests exist": "multiSelectHistoryUsesExactSetGrading" in tests,
    "partial matching history test exists": "partialMatchingIsAnsweredButNotCorrect" in tests,
    "ordering history state tests exist": "orderingHistoryDistinguishesUntouchedInvalidAndCorrect" in tests,
    "image whitespace and case tests exist": "imageOcclusionHistoryUsesWhitespaceTolerantCaseSensitiveGrading" in tests,
    "malformed payload history test follows evaluator completeness": "malformedAdvancedPayloadUsesLiveExamCompletenessSemantics" in tests and "incompleteImageOcclusionHistoryMatchesLiveExamEvaluation" in tests,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
