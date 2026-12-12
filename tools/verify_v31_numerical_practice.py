#!/usr/bin/env python3
"""Source-contract checks for the dedicated learner-facing Numerical Practice mode."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
ui = (root / 'app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt').read_text()
study = (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text()
app = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text()
dao = (root / 'app/src/main/java/com/studyforge/app/data/StudyDatabase.kt').read_text()
checks = {
    'Study exposes a dedicated Numerical Practice section': 'FilterChip(selected == "Numerical Practice"' in ui and 'studySection == "Numerical Practice"' in study,
    'Numerical Practice is separate from the ordinary review queue': 'NumericalPracticeScreen(loadItems = loadNumericalPracticeItems' in study,
    'Practice catalogue is bounded and includes all numerical templates for routing by authoring state': "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical'" in dao and 'LIMIT :limit' in dao and "trim(lower(b.kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in dao,
    'Template content is loaded in bounded question-ID chunks': 'questions.chunked(900)' in app and 'getNumericalTemplateBlocksForQuestions' in dao,
    'Draft and Verified templates are loaded into the dedicated section': 'dao.getNumericalQuestionRows(1000)' in app and 'items.filter { it.template.authoringStatus != "VERIFIED" }' in ui,
    'Only Verified templates generate practice variants': 'items.filter { it.template.authoringStatus == "VERIFIED" }' in ui,
    'Draft templates have a dedicated Needs review lane': 'Needs review (${draftItems.size})' in ui and 'Open this question in Library' in ui,
    'Subject filter includes an all-subjects option': 'All subjects' in ui,
    'Chapter filter includes an all-chapters option': 'All chapters' in ui,
    'Each new variant uses deterministic attempt-local generation with bounded distinct retries': 'NumericalPracticeVariantRules.generate(template, shuffleSeed, variantCounter, previous)' in ui and 'fun generate(' in (root / 'app/src/main/java/com/studyforge/app/data/NumericalPracticeVariantRules.kt').read_text() and 'MAX_DISTINCT_ATTEMPTS' in (root / 'app/src/main/java/com/studyforge/app/data/NumericalPracticeVariantRules.kt').read_text(),
    'Learner answers are checked with unit/tolerance-aware grading': 'NumericalTemplateEngine.isCorrect(currentItem.template, generated, response)' in ui,
    'After answering, learner can regenerate values for the same equation': 'Text("New values")' in ui and 'onClick = { variantCounter++ }' in ui,
    'After answering, learner can advance to the next equation': 'Text("Next equation")' in ui and 'itemIndex = if (filteredItems.size <= 1)' in ui,
    'Answer feedback reveals the generated correct answer and explanation': 'Correct answer:' in ui and 'variant!!.explanation' in ui,
    'Numerical practice does not record FSRS reviews': 'onReview(' not in ui,
}
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'} {name}")
print(f"RESULT {sum(checks.values())}/{len(checks)}")
if not all(checks.values()):
    raise SystemExit(1)
