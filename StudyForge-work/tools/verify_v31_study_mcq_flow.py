#!/usr/bin/env python3
"""Source-contract regression checks for generated numerical MCQs in Study."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text()
engine = (root / 'app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt').read_text()
checks = {
    'Numerical questions are excluded from the normal Review renderer': 'format.destination == QuestionFormatRegistry.Destination.STANDARD_REVIEW' in ui,
    'Numerical template payload cannot fall through to generic rich text': '"NUMERICAL_TEMPLATE" -> Unit' in ui,
    'Numerical variant generation remains in the dedicated Numerical Practice screen': 'NumericalPracticeVariantRules.generate(template, shuffleSeed, variantCounter, previous)' in (root / 'app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt').read_text(),
    'Exam numerical MCQ options remain generated from the stable retried exam attempt': 'NumericalTemplateAttemptRules.generateExamAttempt(template, "exam-$startedAt", q.id)' in ui and 'fun numericalMcqFor(q: QuestionEntity)' in ui,
    'Exam numerical answer controls remain available': 'if (canonicalQuestionType(q) == "Numerical")' in ui and 'numericalMcqFor(q)' in ui,
    'Numerical Practice requires an answer before checking': 'enabled = variant != null && response.isNotBlank()' in (root / 'app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt').read_text(),
    'Numerical Practice checks answers with tolerance-aware engine': 'NumericalTemplateEngine.isCorrect(currentItem.template, generated, response)' in (root / 'app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt').read_text(),
    'Exam reveals generated answer after checking': 'numericalVariantFor(q)' in ui and 'Correct answer:' in ui,
    'Numerical Practice reveals generated explanation after checking': 'variant!!.explanation' in (root / 'app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt').read_text(),
    'Normal Review queue is kept separate from numerical templates': 'standardReviewTypes()' in (root / 'app/src/main/java/com/studyforge/app/data/QuestionRepository.kt').read_text(),
    'MCQ distractors are rejected when within accepted tolerance': 'abs(it - question.answer) > tolerance' in engine,
}
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'} {name}")
print(f"RESULT {sum(checks.values())}/{len(checks)}")
if not all(checks.values()):
    raise SystemExit(1)
