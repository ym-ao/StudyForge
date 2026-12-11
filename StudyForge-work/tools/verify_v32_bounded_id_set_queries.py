#!/usr/bin/env python3
"""Guard SQLite IN-query bind bounds and the Study queue's hard ID ceiling."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
repo = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionRepository.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
screens = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")

checks = {
    "question hydration is restricted to a 500-question session maximum": "const val MAX_STUDY_SESSION_SIZE = 500" in repo and "require(limit in 1..MAX_STUDY_SESSION_SIZE)" in repo,
    "question hydration chunks IDs below SQLite bind limits": "ids.chunked(SQLITE_SAFE_BIND_CHUNK).flatMap { dao.getQuestionsByIds(it) }" in repo and "private const val SQLITE_SAFE_BIND_CHUNK = 900" in repo,
    "question hydration preserves the caller's stable ID order": "return ids.mapNotNull(byId::get)" in repo,
    "retry hydration requests only one question ID": "loadStudyQueueCards(listOf(requestedId))" in screens,
    "Study queue card hydration uses the bounded repository path": "loadStudyQueueCards = { ids -> questionRepository.loadStudyQueueCards(ids) }" in app,
    "content-block lookup is an ID-filtered query": 'WHERE questionId IN (:questionIds)' in dao,
    "question-part lookup is an ID-filtered query": 'WHERE questionId IN (:questionIds)' in dao and "getQuestionPartsForQuestions" in dao,
    "collection-link lookup is an ID-filtered query": 'SELECT * FROM question_collection WHERE questionId IN (:questionIds)' in dao,
    "bulk version snapshots chunk question IDs before dependency reads": "questions.map { it.id }.distinct().chunked(900).forEach { ids ->" in app,
    "backup restore chunks question IDs before loading existing rows": "importedQuestionIds.chunked(900)" in app,
    "backup restore chunks dependency relationship reads": all(x in app for x in ["existingIds.chunked(900)", "dao.getContentBlocksForQuestions(it)", "dao.getQuestionPartsForQuestions(it)", "dao.getLinksForQuestions(it)"]),
    "table import chunks incoming question IDs before entity reads": "incomingIds.chunked(900).flatMap { dao.getQuestionsByIds(it) }" in app,
    "collection bulk actions chunk selected IDs before link reads": "selectedIds.chunked(900).flatMap { dao.getLinksForQuestions(it) }" in app,
    "numerical catalogue chunks template dependency IDs": "questions.chunked(900).flatMap { chunk -> dao.getNumericalTemplateBlocksForQuestions(chunk.map { it.id }) }" in app,
    "guardrail is registered in Android CI": "tools/verify_v32_bounded_id_set_queries.py" in workflow,
}

for label, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
failed = [label for label, ok in checks.items() if not ok]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
