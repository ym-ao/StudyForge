#!/usr/bin/env python3
"""Guard the deliberately small set of full-entity reads left in production."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
start = re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+exportBackup\s*\(", ui).start()
end = re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", ui).start()
backup = ui[start:end]

checks = {}
# The full entity table scans are legitimate only for a user-requested complete backup.
full_scans = [
    "getAllQuestions", "getAllCollections", "getAllLinks", "getAllReviewLogs",
    "getAllSavedFilterPresets", "getAllTags", "getAllContentBlocks",
    "getAllQuestionParts", "getAllStudySessionPresets", "getAllExamAttempts",
    "getAllQuestionVersions",
]
for method in full_scans:
    matches = list(re.finditer(rf"\bdao\.{method}\(\)", ui))
    checks[f"{method} remains exclusive to complete backup capture"] = (
        len(matches) == 1 and start <= matches[0].start() < end
    )
checks["complete backup capture is transactionally consistent"] = "val snapshot = database.withTransaction" in backup
checks["backup serialization consumes the captured snapshot"] = "val questions = snapshot.questions" in backup
checks["backup does not serialize directly from live DAO reads"] = "val root = JSONObject()" in backup and "dao.getAll" not in backup[backup.index("val questions = snapshot.questions"):]

# Large relationship hydration is performed with bounded ID chunks, never one query per question.
hydration_start = ui.index("private suspend fun createBulkQuestionVersions") if "private suspend fun createBulkQuestionVersions" in ui else -1
if hydration_start >= 0:
    hydration_end = ui.find("\nprivate ", hydration_start + 1)
    hydration = ui[hydration_start:hydration_end if hydration_end >= 0 else len(ui)]
else:
    hydration = ""
checks["relationship hydration chunks incoming IDs at SQLite-safe size"] = "chunked(900)" in hydration
for method in ["getContentBlocksForQuestions", "getQuestionPartsForQuestions", "getLinksForQuestions", "getNextQuestionVersionNumbers"]:
    checks[f"{method} is called from chunked hydration"] = method in hydration and "chunked(900)" in hydration

# Complete history is retained through bounded SQL pages and complete exports;
# the production route must not subscribe to the old full-table observer.
checks["Study Log production route uses bounded repository screen"] = (
    "repository = studyLogRepository" in ui
    and "observeStudyFailureLogs()" not in ui
)
study_log = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text(encoding="utf-8")
checks["Study Log renders with LazyColumn"] = "LazyColumn" in study_log
checks["Study Log keeps deterministic ordering"] = "occurredAt DESC, id DESC" in dao and "upperBound" in study_log
checks["Study Log history is not silently truncated"] = "LIMIT" not in re.search(r'@Query\("SELECT \* FROM study_failure_logs[^\"]*"\)', dao).group(0)
checks["guardrail is registered in Android CI"] = "tools/verify_v32_remaining_full_scan_budget.py" in workflow

for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
