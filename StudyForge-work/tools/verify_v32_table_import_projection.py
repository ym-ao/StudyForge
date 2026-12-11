from pathlib import Path
root = Path(__file__).resolve().parents[1]
db = (root / 'app/src/main/java/com/studyforge/app/data/StudyDatabase.kt').read_text()
app = (root / 'app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt').read_text()
interchange = (root / 'app/src/main/java/com/studyforge/app/data/QuestionInterchange.kt').read_text()
tests = (root / 'app/src/test/java/com/studyforge/app/data/QuestionInterchangeTest.kt').read_text()
workflow = (root / '.github/workflows/android-apk.yml').read_text()
checks = {
    'Room projection selects only id, prompt and answer': 'SELECT id, prompt, answer FROM questions' in db,
    'projection uses a dedicated lightweight row type': 'data class QuestionContentIdentity(val id: String, val prompt: String, val answer: String)' in db,
    'CSV preview uses the projection query': 'dao.getQuestionContentIdentities(), uri, anki = false' in app,
    'Anki preview uses the projection query': 'dao.getQuestionContentIdentities(), uri, anki = true' in app,
    'preview retains content normalization and duplicate detection': 'existing.associateBy { contentKey(it.prompt, it.answer) }' in interchange,
    'preview retains stable-ID update classification': 'existingById' in interchange and 'updates++' in interchange,
    'legacy preview API remains compatible': 'fun previewCsv(source: String, existing: List<QuestionEntity>)' in interchange and 'fun previewAnkiTsv(source: String, existing: List<QuestionEntity>)' in interchange,
    'projection behavior has unit regression coverage': 'lightweightContentProjectionPreservesDuplicateAndStableIdPreviewRules' in tests,
    'verifier is registered in CI': 'verify_v32_table_import_projection.py' in workflow,
    'CSV and Anki exports use portable-field projection': 'dao.getQuestionTableExportRows()' in app and 'fun exportCsvRows(questions: List<QuestionTableExportRow>)' in interchange and 'fun exportAnkiTsvRows(questions: List<QuestionTableExportRow>)' in interchange,
}
for label, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + label)
assert all(checks.values()), 'Table import projection contract failed'
print(f'{len(checks)}/{len(checks)} checks passed')
