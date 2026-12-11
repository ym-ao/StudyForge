from pathlib import Path

root = Path(__file__).resolve().parents[1]
dao = (root / 'app/src/main/java/com/studyforge/app/data/StudyDatabase.kt').read_text()
interchange = (root / 'app/src/main/java/com/studyforge/app/data/QuestionInterchange.kt').read_text()
app = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text()
workflow = (root / '.github/workflows/android-apk.yml').read_text()
tests = (root / 'app/src/test/java/com/studyforge/app/data/QuestionInterchangeTest.kt').read_text()

checks = {
    'export projection includes portable question fields': 'SELECT id, type, prompt, answer, explanation, optionsJson, subject, chapter, topic, tagsCsv, difficulty, exam, status, latex, sourceTitle, sourceDetail FROM questions' in dao,
    'export projection excludes full entity query': 'suspend fun getQuestionTableExportRows(): List<QuestionTableExportRow>' in dao and 'getQuestionTableExportRows(): List<QuestionEntity>' not in dao,
    'image occlusion omission count uses canonical format identity': 'questions.count { QuestionFormatRegistry.matches(it.type, "Image Occlusion") }' in app,
    'CSV export consumes projection': 'fun exportCsvRows(questions: List<QuestionTableExportRow>)' in interchange,
    'Anki export consumes projection': 'fun exportAnkiTsvRows(questions: List<QuestionTableExportRow>)' in interchange,
    'legacy CSV API remains compatible': 'fun exportCsv(questions: List<QuestionEntity>): String = exportCsvRows(questions.map(::toExportRow))' in interchange,
    'legacy Anki API remains compatible': 'fun exportAnkiTsv(questions: List<QuestionEntity>): String = exportAnkiTsvRows(questions.map(::toExportRow))' in interchange,
    'unit test asserts byte-identical projected exports': 'projectedCsvAndAnkiExportsMatchEntityExportByteForByte' in tests,
    'CSV screen uses projection': 'val questions = dao.getQuestionTableExportRows(); exportQuestionTable(appContext, questions, uri, anki = false)' in app,
    'Anki screen uses projection': 'val questions = dao.getQuestionTableExportRows(); exportQuestionTable(appContext, questions, uri, anki = true)' in app,
    'screen no longer loads all question entities for table export': 'onExportCsv = { uri -> scope.launch { val questions = dao.getAllQuestions()' not in app and 'onExportAnki = { uri -> scope.launch { val questions = dao.getAllQuestions()' not in app,
    'omitted count stays consistent with both exported projection snapshots': app.count('questions.count { QuestionFormatRegistry.matches(it.type, "Image Occlusion") }') >= 2,
    'CI runs table export projection verifier': 'verify_v32_table_export_projection.py' in workflow,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'} {name}")
print(f"{len(checks)-len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
