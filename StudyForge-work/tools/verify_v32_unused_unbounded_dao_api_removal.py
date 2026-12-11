#!/usr/bin/env python3
"""Prevent unused unbounded DAO APIs from becoming accidental UI data paths."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")

removed = [
    "observeQuestions", "searchQuestions", "observeLinks", "observeCollectionQuestions",
    "observeReviewLogs", "observeExamAttempts", "observeContentBlocks", "observeQuestionParts",
]
checks = {}
for method in removed:
    checks[f"unused unbounded DAO API {method} is removed"] = not re.search(rf"\bfun\s+{method}\s*\(", dao)
    checks[f"removed API {method} has no production call site"] = not re.search(rf"\b{method}\s*\(", ui)

checks["Library retains database-level PagingSource"] = "fun pageLibraryRows(" in dao and "PagingSource<Int, QuestionLibraryRow>" in dao
checks["targeted per-question version history remains available"] = "fun observeQuestionVersions(questionId: String)" in dao
checks["targeted per-question content block reads remain available"] = "suspend fun getContentBlocks(questionId: String)" in dao
checks["guardrail is registered in Android CI"] = "tools/verify_v32_unused_unbounded_dao_api_removal.py" in workflow

for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
