#!/usr/bin/env python3
"""Guard the complete, transactionally consistent backup snapshot boundary."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
start = re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+exportBackup\s*\(", ui).start()
end = re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", ui).start()
export = ui[start:end]
checks = {}
checks["backup reads occur inside one Room transaction"] = bool(re.search(r"val snapshot = database\.withTransaction\s*\{", export))
checks["all-table reads are performed before leaving the transaction"] = all(
    method in export[:export.index("\n    val questions = snapshot.questions")]
    for method in ["getAllQuestions()", "getAllCollections()", "getAllLinks()", "getAllReviewLogs()",
                   "getAllSavedFilterPresets()", "getAllTags()", "getAllContentBlocks()",
                   "getAllQuestionParts()", "getAllStudySessionPresets()", "getAllExamAttempts()",
                   "getAllQuestionVersions()"]
)
checks["backup snapshot includes every persisted content and history table"] = all(
    field in export for field in ["questions:", "collections:", "links:", "reviewLogs:", "settings:",
                                  "savedPresets:", "tags:", "contentBlocks:", "questionParts:",
                                  "sessionPresets:", "examAttempts:", "questionVersions:"]
)
checks["backup retains current schema version"] = '.put("schemaVersion", 15)' in export
checks["questions are serialized from the captured snapshot"] = "questions.forEach" in export and "dao.getAllQuestions()" in export
checks["review history is serialized from the captured snapshot"] = "reviewLogs.forEach" in export and "dao.getAllReviewLogs()" in export
checks["exam attempts are serialized from the captured snapshot"] = "examAttempts.forEach" in export and "dao.getAllExamAttempts()" in export
checks["rich content blocks are serialized from the captured snapshot"] = "contentBlocks.forEach" in export and "dao.getAllContentBlocks()" in export
checks["question parts are serialized from the captured snapshot"] = "questionParts.forEach" in export and "dao.getAllQuestionParts()" in export
checks["question versions are serialized from the captured snapshot"] = "questionVersions.forEach" in export and "dao.getAllQuestionVersions()" in export
checks["snapshot is captured before JSON serialization starts"] = export.index("database.withTransaction") < export.index("val root = JSONObject()")
checks["bulk CSV import uses batched upsert, not per-row question writes"] = "dao.upsertQuestions(imported)" in ui and "imported.forEach { dao.upsertQuestion" not in ui
checks["guardrail is registered in Android CI"] = "tools/verify_v32_backup_snapshot_scalability.py" in workflow
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
