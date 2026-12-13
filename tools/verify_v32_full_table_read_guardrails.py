#!/usr/bin/env python3
"""Keep unbounded full-table reads confined to the consistent backup snapshot."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")

snapshot_start = re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+exportBackup\s*\(", ui).start()
snapshot_end = re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", ui).start()
export = ui[snapshot_start:snapshot_end]
methods = [
    "getAllQuestions", "getAllCollections", "getAllLinks", "getAllReviewLogs",
    "getAllSavedFilterPresets", "getAllTags", "getAllContentBlocks",
    "getAllQuestionParts", "getAllStudySessionPresets", "getAllExamAttempts",
    "getAllQuestionVersions",
]
checks = {}
checks["full backup reads are inside one Room transaction"] = "database.withTransaction" in export and "val snapshot = database.withTransaction" in export
for method in methods:
    calls = list(re.finditer(rf"\bdao\.{method}\(\)", ui))
    checks[f"{method} is used only by the consistent backup snapshot"] = len(calls) == 1 and snapshot_start <= calls[0].start() < snapshot_end

# These whole-table observers are intentionally not consumed by production UI;
# screen-specific flows and projections are used instead.
for method in ["observeQuestions", "observeLinks", "observeReviewLogs", "observeExamAttempts", "observeContentBlocks", "observeQuestionParts"]:
    calls = list(re.finditer(rf"\bdao\.{method}\(\)", ui))
    checks[f"unused whole-table observer {method} has no UI subscription"] = len(calls) == 0

checks["Study Log history ordering has a stable ID tie-break"] = 'ORDER BY occurredAt DESC, id DESC' in dao
checks["Study Log production route no longer subscribes to the full-history observer"] = "observeStudyFailureLogs()" not in ui
study_log_ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text(encoding="utf-8")
checks["Study Log remains virtualized with LazyColumn"] = "LazyColumn" in study_log_ui
checks["Room regression covers equal-timestamp log ordering"] = "studyFailureLogsUseStableIdTieBreakForEqualTimestamps" in (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
checks["guardrail is registered in Android CI"] = "tools/verify_v32_full_table_read_guardrails.py" in workflow
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
