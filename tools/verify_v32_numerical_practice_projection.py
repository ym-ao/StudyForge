#!/usr/bin/env python3
"""Guard the lightweight, template-only numerical practice loading path."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
screens = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text()
checks = {
    "numerical row projection declared": "data class NumericalQuestionRow(val id: String, val subject: String, val chapter: String, val topic: String, val prompt: String)" in dao,
    "DAO selects only displayed question fields": "SELECT q.id, q.subject, q.chapter, q.topic, q.prompt FROM questions q" in dao,
    "numerical type filter trims ASCII whitespace and canonicalizes case": "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical'" in dao,
    "template existence filter trims ASCII whitespace and canonicalizes case": "trim(lower(b.kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in dao,
    "stable ordering and 1000-row safety cap retained": "ORDER BY q.subject COLLATE NOCASE, q.chapter COLLATE NOCASE, q.topic COLLATE NOCASE, q.id" in dao and "LIMIT :limit" in dao and "getNumericalQuestionRows(limit: Int)" in dao,
    "template-only block projection uses the same ASCII whitespace normalization": "getNumericalTemplateBlocksForQuestions(questionIds: List<String>)" in dao and "AND trim(lower(kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in dao,
    "screen model uses lightweight row": "val question: NumericalQuestionRow" in screens,
    "loader uses projected questions": "dao.getNumericalQuestionRows(1000)" in app,
    "loader batches ID filters below SQLite bind limit": "questions.chunked(900).flatMap { chunk -> dao.getNumericalTemplateBlocksForQuestions(chunk.map { it.id }) }" in app,
    "loader no longer fetches every content block": "dao.getContentBlocksForQuestions(chunk.map { it.id })" not in app[app.find("loadNumericalPracticeItems = {"):app.find("onOpenNumericalQuestion =")],
    "template codec still validates parsed blocks": "NumericalTemplateCodec.fromContentBlocks(question.id, byQuestion[question.id].orEmpty())" in app,
    "all existing displayed row fields remain consumed": all(x in ui for x in ["question.subject", "question.chapter", "question.topic", "question.prompt", "question.id"]),
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"{len(checks) - len(failed)}/{len(checks)} numerical practice projection checks passed")
if failed:
    raise SystemExit(1)
