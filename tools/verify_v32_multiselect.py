#!/usr/bin/env python3
"""Source-contract checks for V3.2 multi-select question coverage."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
rules = (root / 'app/src/main/java/com/studyforge/app/data/MultiSelectRules.kt').read_text()
author = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text()
study = (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text()
interchange = (root / 'app/src/main/java/com/studyforge/app/data/QuestionInterchange.kt').read_text()
dao = (root / 'app/src/main/java/com/studyforge/app/data/StudyDatabase.kt').read_text()
registry = (root / 'app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt').read_text()
repository = (root / 'app/src/main/java/com/studyforge/app/data/QuestionRepository.kt').read_text()
tests = (root / 'app/src/test/java/com/studyforge/app/data/MultiSelectRulesTest.kt').read_text()
authoring_rules = (root / 'app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt').read_text()
backup_import = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text()
authoring_tests = (root / 'app/src/test/java/com/studyforge/app/data/QuestionAuthoringRulesTest.kt').read_text()
checks = {
    'canonical JSON set encoding exists': 'fun encode(values: Collection<String>)' in rules and 'JSONArray' in rules,
    'validation requires at least two options': 'normalized.size < 2' in rules,
    'validation requires one or more correct answers': 'correct.isEmpty()' in rules,
    'grading requires exact set equality': 'actual == expected' in rules,
    'editor exposes Multi-select type': '"Multi-select"' in author,
    'editor lets author mark multiple correct options': 'multiCorrectOptions' in author and 'Correct options' in author,
    'editor persists selected correct set': 'MultiSelectRules.encode(MultiSelectRules.validate' in author,
    'editor includes a learner-facing option preview': 'Learner preview' in author and 'Select all correct answers' in author,
    'type switching preserves readable answer content': 'QuestionTypeSwitchRules.multiSelectCorrectOptions' in author and 'QuestionTypeSwitchRules.answerForTypeChange' in author,
    'Study supports multiple selections and shared exact grading': 'Select all correct answers' in study and 'AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson' in study,
    'Exam eligibility registers multi-select centrally': 'Definition(\"Multi-select\", \"multi_select\", Destination.STANDARD_REVIEW, examSupported = true)' in registry,
    'Exam queue passes registry-supported types to SQL eligibility': 'QuestionFormatRegistry.examSupportedTypes()' in repository and "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:examSupportedTypes)" in dao,
    'Exam UI uses checkboxes for multi-select': 'canonicalQuestionType(q) == "Multi-select"' in study and 'Checkbox(checked = selected' in study,
    'Exam scoring uses shared exact-set grader': 'AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson' in study and 'MultiSelectRules.isCorrect(answerEncoded, responseEncoded)' in (root / 'app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt').read_text(),
    'CSV interchange accepts and validates multi-select': 'Multi-select' in interchange and 'Invalid multi-select row' in interchange,
    'tests cover set grading and validation': 'gradingRequiresExactSet' in tests and 'validationRequiresOptions' in tests,
    'exam excludes malformed multi-select content': 'MultiSelectRules.validate(optionValues' in study,
    'exam snapshots retain readable and encoded responses': 'responseEncoded' in study and 'correctAnswerEncoded' in study and 'MultiSelectRules.decode(answers[question.id].orEmpty())' in study,
    'CSV round-trip has dedicated regression coverage': 'multiSelectCsvRoundTripsCorrectSetAndRejectsInvalidSets' in (root / 'app/src/test/java/com/studyforge/app/data/QuestionInterchangeTest.kt').read_text(),
    'backup import validates before writing': 'validateImportedMultiSelect(question)' in backup_import and 'validateImportedMultiSelect' in authoring_rules,
    'backup validation has regression coverage': 'importedMultiSelectRequiresValidOptionsAndCorrectSet' in authoring_tests,
    'exam history marks each selected and correct choice': 'val isMultiSelect = questionType == \"Multi-select\"' in study and 'label in correctSet' in study and 'label in selectedSet' in study,
}
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + name)
failed = [name for name, ok in checks.items() if not ok]
print(f'{len(checks)-len(failed)}/{len(checks)} checks passed')
if failed:
    raise SystemExit(1)
