#!/usr/bin/env python3
from pathlib import Path

root = Path(__file__).resolve().parents[1]
ui = (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text()
rules = (root / 'app/src/main/java/com/studyforge/app/data/NumericalTemplateAttemptRules.kt').read_text()
tests = (root / 'app/src/test/java/com/studyforge/app/data/NumericalTemplateAttemptRulesTest.kt').read_text()
checks = {
    'Numerical format is routed out of standard Review': 'format.destination == QuestionFormatRegistry.Destination.STANDARD_REVIEW' in ui,
    'Numerical template block is never rendered as generic rich text': '"NUMERICAL_TEMPLATE" -> Unit' in ui,
    'Dedicated Numerical Practice screen owns generated variants': 'NumericalPracticeScreen(loadItems = loadNumericalPracticeItems' in ui,
    'Numerical Practice loads all numerical templates for Draft and Verified lanes': 'dao.getNumericalQuestionRows(1000)' in (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text(),
    'Only verified templates generate practice variants': 'items.filter { it.template.authoringStatus == "VERIFIED" }' in (root / 'app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt').read_text(),
    'Exam loads numerical and diagram blocks only for bounded exam questions using canonical types': 'val contentIds = questions.filter { canonicalQuestionType(it) in setOf("Numerical", "Image Occlusion") }.map { it.id }' in ui and 'loadContentBlocks(contentIds)' in ui,
    'Exam grading uses generated attempt variant': 'NumericalTemplateEngine.isCorrect(template, variant, response)' in ui,
    'Exam attempt snapshot records seed and generated answer': 'numericalAttemptSeed' in ui and 'correctAnswer' in ui,
    'Stable attempt key reconstructs seed': 'studyforge-numerical-attempt|' in rules,
    'Regression tests cover resume, isolation and units': all(x in tests for x in ['sameAttemptAndQuestionReconstructSameVariant', 'differentQuestionGetsIndependentSeed', 'gradingUsesAttemptVariantAndUnits']),
}
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + name)
print(f'{sum(checks.values())}/{len(checks)} checks passed')
raise SystemExit(0 if all(checks.values()) else 1)
