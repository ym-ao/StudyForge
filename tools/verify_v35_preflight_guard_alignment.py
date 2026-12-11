#!/usr/bin/env python3
"""Prevent stale CI source guards from contradicting the current V3 implementation."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
checks: dict[str, bool] = {}

def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8")

app = read("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
study = read("app/src/main/java/com/studyforge/app/ui/StudyScreens.kt")
dao = read("app/src/main/java/com/studyforge/app/data/StudyDatabase.kt")
checks["production Study Log route uses repository-backed screen"] = "repository = studyLogRepository" in app and "observeStudyFailureLogs()" not in app
checks["legacy scan and observer guards assert bounded Study Log behavior"] = all(
    term in read(path) for path, term in [
        ("tools/verify_v32_remaining_full_scan_budget.py", "Study Log production route uses bounded repository screen"),
        ("tools/verify_v32_mega_batch2_closure.py", "Study Log production route uses repository-backed bounded screen"),
        ("tools/verify_v32_screen_scoped_observers.py", "production Study Log route uses bounded repository screen"),
    ]
)
checks["question retry guards follow canonical routed question identity"] = "activeQuestions = listOf(routedQuestion)" in study and "activeQueueIds = listOf(routedQuestion.id)" in study
checks["Study Log and numerical guards use canonical type dispatch"] = (
    "QuestionFormatRegistry.matches(it.type, \"Image Occlusion\")" in read("tools/verify_v32_table_export_projection.py")
    and "canonicalQuestionType(q) == \"Numerical\"" in read("tools/verify_v31_study_mcq_flow.py")
    and "canonicalQuestionType(q) !in setOf(\"Derivation\", \"Image Occlusion\", \"Numerical\")" in read("tools/verify_v32_optional_rich_content_retry.py")
)
checks["numerical template query guard matches ASCII-whitespace-normalized kind identity"] = (
    "trim(lower(kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in dao
    and "trim(lower(b.kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in read("tools/verify_v32_question_format_routing.py")
)
checks["Cloze import guard follows registry dispatch"] = "QuestionFormatRegistry.dispatchType(type)" in read("tools/verify_cloze_reimplementation.py")
checks["multipart accessibility guard locates canonical Image Occlusion branch"] = "canonicalQuestionType(q) == \"Image Occlusion\"" in read("tools/verify_v32_image_multipart_accessibility.py")
checks["all repaired source guards remain registered in Android CI"] = all(
    name in read(".github/workflows/android-apk.yml") for name in [
        "verify_v32_remaining_full_scan_budget.py", "verify_v32_mega_batch2_closure.py",
        "verify_v32_screen_scoped_observers.py", "verify_v32_table_export_projection.py",
        "verify_study_question_loading.py", "verify_v32_study_session_snapshot_restore.py",
        "verify_v32_optional_rich_content_retry.py", "verify_cloze_reimplementation.py",
        "verify_v31_study_mcq_flow.py", "verify_v32_image_multipart_accessibility.py",
        "verify_v32_question_format_routing.py",
    ]
)
checks["preflight guard is itself registered in Android CI"] = "tools/verify_v35_preflight_guard_alignment.py" in read(".github/workflows/android-apk.yml")

for label, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"RESULT: {sum(checks.values())}/{len(checks)} checks passed")
sys.exit(0 if all(checks.values()) else 1)
