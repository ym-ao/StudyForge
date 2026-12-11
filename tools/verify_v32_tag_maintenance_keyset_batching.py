#!/usr/bin/env python3
"""Guard bounded keyset paging for tag rename/delete maintenance."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")

helper_start = app.index("private suspend fun updateQuestionsUsingTagInBatches")
helper_end = app.index("private suspend fun createBulkQuestionVersions", helper_start)
helper = app[helper_start:helper_end]
checks = {
    "tag maintenance query is keyset bounded": "id > :afterId" in dao and "ORDER BY id ASC LIMIT :limit" in dao,
    "tag maintenance query returns only matching tag rows": "lower(:tag)" in dao and "tagsCsv" in dao,
    "unbounded full-tag query API is removed": "fun getQuestionsUsingTag(tag: String): List<QuestionEntity>" not in dao,
    "maintenance helper uses a fixed bounded page size": "getQuestionsUsingTagAfter(tag, afterId, 300)" in helper,
    "maintenance helper advances by the last stable ID": "afterId = page.last().id" in helper,
    "maintenance helper writes each page as a bulk upsert": "dao.upsertQuestions(changed)" in helper,
    "rename uses bounded maintenance helper": "updateQuestionsUsingTagInBatches(dao, old, updatedAt)" in app,
    "delete uses bounded maintenance helper": "updateQuestionsUsingTagInBatches(dao, tag.name, updatedAt)" in app,
    "tag rename retains transaction": "onRenameTag = { old, new -> scope.launch" in app and "dao.deleteTag(old.lowercase()); dao.upsertTag" in app,
    "tag deletion retains transaction": "onDeleteTag = { tag -> scope.launch" in app and "dao.deleteTag(tag.id)" in app,
    "Room runtime test covers page mutation without skipped rows": "tagMaintenanceKeysetPagesDoNotSkipRowsWhenEachPageRemovesTheTag" in test and "val total = 650" in test,
    "Room runtime test verifies all rows were processed": "assertEquals(total, processed)" in test,
    "guardrail is registered in CI": "tools/verify_v32_tag_maintenance_keyset_batching.py" in workflow,
}
for label, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
failed = [label for label, ok in checks.items() if not ok]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
