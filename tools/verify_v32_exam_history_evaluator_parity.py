#!/usr/bin/env python3
"""Guard agreement between live Exam evaluation and reopened/legacy history status."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RULES = ROOT / "app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt"
EVALUATOR = ROOT / "app/src/main/java/com/studyforge/app/data/ExamQuestionEvaluationRules.kt"
STATUS_TEST = ROOT / "app/src/test/java/com/studyforge/app/data/ExamResponseStatusRulesTest.kt"
ADVANCED_TEST = ROOT / "app/src/test/java/com/studyforge/app/data/AdvancedQuestionResponseRulesTest.kt"
EVALUATOR_TEST = ROOT / "app/src/test/java/com/studyforge/app/data/ExamQuestionEvaluationRulesTest.kt"
SCREEN = ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt"
WORKFLOW = ROOT / ".github/workflows/android-apk.yml"

def read(path: Path) -> str:
    if not path.is_file():
        raise SystemExit(f"FAIL missing {path.relative_to(ROOT)}")
    return path.read_text(encoding="utf-8")

rules, evaluator, status_test, advanced_test, evaluator_test, screen, workflow = map(
    read, (RULES, EVALUATOR, STATUS_TEST, ADVANCED_TEST, EVALUATOR_TEST, SCREEN, WORKFLOW)
)
checks = {
    "history fallback delegates to canonical completeness": "!hasResponse(type, answerEncoded, optionsJson, responseEncoded) -> Status.UNANSWERED" in rules,
    "history fallback uses canonical correctness after completeness": "isCorrect(type, answerEncoded, optionsJson, responseEncoded) -> Status.CORRECT" in rules,
    "live Exam evaluator uses the same completeness rule": "AdvancedQuestionResponseRules.hasResponse(type, correctAnswer, optionsJson, response)" in evaluator,
    "live Exam evaluator uses the same correctness rule": "AdvancedQuestionResponseRules.isCorrect(type, correctAnswer, optionsJson, response)" in evaluator,
    "partial valid Matching remains an answered incorrect response": "partialMatchingIsAnsweredButNotCorrect" in status_test and "Status.INCORRECT" in status_test,
    "incomplete Image Occlusion history parity is tested": "incompleteImageOcclusionHistoryMatchesLiveExamEvaluation" in status_test,
    "history fallback and live evaluator parity is tested": "savedHistoryFallbackStatusMatchesLiveEvaluatorForIncompleteImageOcclusion" in evaluator_test,
    "malformed payload follows evaluator completeness": "malformedResponsesFollowCanonicalExamCompletenessAndRemainUnanswered" in advanced_test and "malformedAdvancedPayloadUsesLiveExamCompletenessSemantics" in status_test,
    "saved new attempts persist live evaluator status": '.put("answerStatus", evaluation(question).status.name)' in screen,
    "CI executes the parity verifier": "python3 tools/verify_v32_exam_history_evaluator_parity.py" in workflow,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'} {name}")
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
