#!/usr/bin/env python3
"""Protect the semantics and bounded routing of unfiltered Study queue fast paths."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
db = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
repo = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionRepository.kt").read_text()
tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
checks = {
    "due_fast_path_is_bounded": "snapshotUnfilteredDueStudyQueueIds" in db and "ORDER BY dueAt ASC, id ASC LIMIT :limit" in db,
    "due_fast_path_filters_due_new_review": "(:mode = 'Due' OR (:mode = 'DueNew' AND learningState = 'New')" in db and "(:mode = 'DueReview' AND learningState != 'New')" in db,
    "due_fast_path_excludes_nonstandard_formats": "trim(lower(type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:standardReviewTypes)" in db,
    "all_fast_path_preserves_updated_order": "ORDER BY updatedAt DESC, id ASC LIMIT :limit" in db,
    "fast_path_requires_no_filters": "val hasNoFilters =" in repo and "query.collectionId.isEmpty() && query.performance == \"All\"" in repo and "query.subject.isEmpty()" in repo,
    "due_fast_path_only_for_oldest_order": "query.reviewOrder in setOf(\"Oldest\", \"Due first\")" in repo,
    "all_fast_path_only_for_all_mode": "if (query.mode == \"All\")" in repo,
    "filtered_queries_keep_general_path": "return dao.snapshotStudyQueueIds(" in repo,
    "runtime_test_covers_due_new_review_and_all": "unfilteredStudyQueueFastPathsPreserveDueAndAllModeSemantics" in tests and all(x in tests for x in ("StudyQueueQuery(mode = \"DueNew\"", "StudyQueueQuery(mode = \"DueReview\"", "StudyQueueQuery(mode = \"All\"")),
    "runtime_test_excludes_numerical_and_future": "fast-numerical" in tests and "fast-future" in tests,
    "runtime_test_covers_stable_ties_and_whitespace_fallback": "fast-due-first-a" in tests and "subject = \" \"" in tests,
    "ordered_mode_test_uses_explicit_equal_created_at_for_id_tiebreak": 'id = "sq-weak"' in tests and 'id = "sq-strong"' in tests and tests.count("createdAt = 100L, dueAt = 100L") >= 1 and tests.count("createdAt = 100L, dueAt = 200L") >= 1,
}
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {name}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
