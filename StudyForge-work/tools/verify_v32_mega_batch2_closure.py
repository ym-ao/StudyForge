#!/usr/bin/env python3
"""Final source/CI closure gate for V3.2 Mega Batch 2."""
from pathlib import Path
import hashlib
import re

ROOT = Path(__file__).resolve().parents[1]
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
app_gradle = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
log = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text(encoding="utf-8")
pagination = (ROOT / "docs/reference/STUDY_LOG_DATABASE_PAGINATION_DESIGN.md").read_text(encoding="utf-8")
plan = ROOT / "StudyForge_Plan.txt"

required_guards = [
    "verify_v32_full_table_read_guardrails.py",
    "verify_v32_backup_snapshot_scalability.py",
    "verify_v32_remaining_full_scan_budget.py",
    "verify_v32_unused_unbounded_dao_api_removal.py",
    "verify_v32_tag_maintenance_keyset_batching.py",
    "verify_v32_bounded_id_set_queries.py",
    "verify_v32_bulk_library_edit_batching.py",
    "verify_v32_bulk_question_pack_and_tag_writes.py",
    "verify_v32_identity_only_validation_reads.py",
    "verify_v32_scoped_collection_validation.py",
    "verify_v32_backup_restore_scoped_relationship_ids.py",
    "verify_v32_root_observation_budget.py",
    "verify_v32_progress_exam_payload_on_demand.py",
    "verify_v32_screen_scoped_observers.py",
    "verify_v32_table_import_projection.py",
    "verify_v32_table_export_projection.py",
]
checks = {}
for name in required_guards:
    checks[f"{name} exists"] = (ROOT / "tools" / name).is_file()
    checks[f"{name} is executed by Android CI"] = f"tools/{name}" in workflow

checks["final closure verifier is registered in Android CI"] = "tools/verify_v32_mega_batch2_closure.py" in workflow
checks["all eleven complete-table reads remain within backup snapshot"] = all(
    len(re.findall(rf"dao\.{method}\(\)", ui)) == 1
    for method in ["getAllQuestions", "getAllCollections", "getAllLinks", "getAllReviewLogs",
                   "getAllSavedFilterPresets", "getAllTags", "getAllContentBlocks",
                   "getAllQuestionParts", "getAllStudySessionPresets", "getAllExamAttempts",
                   "getAllQuestionVersions"]
)
checks["Study Log production route uses repository-backed bounded screen"] = "repository = studyLogRepository" in ui and "observeStudyFailureLogs()" not in ui
checks["Study Log retains deterministic timestamp and ID ordering"] = "occurredAt DESC, id DESC" in dao and "upperBound" in log
checks["Study Log remains virtualized"] = "LazyColumn" in log
checks["Study Log pagination contract preserves complete-history consumers"] = all(
    phrase in pagination for phrase in ["Incident investigation", "Insights", "Unread counts and bulk actions",
                                        "Export", "no automatic pruning", "Do not ship a partial paging conversion"]
)
checks["app identity remains 2.1.24 / versionCode 28"] = 'versionName = "2.1.24"' in app_gradle and "versionCode = 28" in app_gradle
checks["Room schema remains 17"] = "version = 17" in (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
checks["backup schema remains 15"] = '.put("schemaVersion", 15)' in ui
checks["original project plan checksum is unchanged"] = hashlib.sha256(plan.read_bytes()).hexdigest() == "8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc"

for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
failed = [label for label, ok in checks.items() if not ok]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
