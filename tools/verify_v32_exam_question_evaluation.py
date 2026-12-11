#!/usr/bin/env python3
"""Guard shared Exam response completeness, scoring and persisted status semantics."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RULES = ROOT / "app/src/main/java/com/studyforge/app/data/ExamQuestionEvaluationRules.kt"
SCREEN = ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt"
TEST = ROOT / "app/src/test/java/com/studyforge/app/data/ExamQuestionEvaluationRulesTest.kt"
WORKFLOW = ROOT / ".github/workflows/android-apk.yml"

def read(path: Path) -> str:
    if not path.is_file():
        raise SystemExit(f"FAIL missing {path.relative_to(ROOT)}")
    return path.read_text(encoding="utf-8")

rules, screen, test, workflow = map(read, (RULES, SCREEN, TEST, WORKFLOW))
checks = {
    "shared evaluator exists": "object ExamQuestionEvaluationRules" in rules,
    "evaluation exposes answered and weighted score": all(x in rules for x in ("val answered: Boolean", "val earnedPoints: Double", "val possiblePoints: Double")),
    "multipart delegates to canonical part grader": "MultipartExamRules.score(parts, partResponses, manualPartAwards)" in rules,
    "multipart manual partial credit retained": "manualPartAwards" in rules and "score.earned" in rules,
    "ordinary formats use shared response completeness": "AdvancedQuestionResponseRules.hasResponse" in rules,
    "ordinary formats use shared canonical grader": "AdvancedQuestionResponseRules.isCorrect" in rules,
    "numerical can use generated-attempt result": "numericalCorrect: Boolean?" in rules,
    "finite bounded percentage": "coerceIn(0.0, 100.0)" in rules,
    "Exam screen imports shared evaluator": "import com.studyforge.app.data.ExamQuestionEvaluationRules" in screen,
    "Exam screen uses shared evaluator": "ExamQuestionEvaluationRules.evaluate(" in screen,
    "answered count derives from evaluation": "fun hasAnswer(q: QuestionEntity): Boolean = evaluation(q).answered" in screen,
    "earned score derives from evaluation": "fun earned(q: QuestionEntity): Double = evaluation(q).earnedPoints" in screen,
    "possible score derives from evaluation": "fun possible(q: QuestionEntity): Double = evaluation(q).possiblePoints" in screen,
    "saved attempt status uses identical evaluation": '.put("answerStatus", evaluation(question).status.name)' in screen,
    "multipart regression covers weighted manual credit": "manualPartAwards = mapOf(\"p2\" to 1.5)" in test and "3.5, result.earnedPoints" in test,
    "advanced incomplete and complete responses covered": "advancedFormatsShareResponseCompletenessAndScoring" in test,
    "numerical generated grader path covered": "numericalResultCanUseGeneratedAttemptGrader" in test,
    "non-finite manual award regression covered": "nonFiniteManualAwardsDoNotEarnCredit" in test,
    "CI executes verifier": "python3 tools/verify_v32_exam_question_evaluation.py" in workflow,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'} {name}")
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
