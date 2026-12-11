#!/usr/bin/env python3
"""Source-contract checks for typed question-format routing (Batch 41.2)."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
registry = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt").read_text()
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
repo = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionRepository.kt").read_text()
pack = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt").read_text()
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
practice = (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
unit = (ROOT / "app/src/test/java/com/studyforge/app/data/StudyQueueQueryTest.kt").read_text()
runtime = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
checks = {
    "registry defines canonical formats with explicit processors": "data class Definition(" in registry and "val processor: String" in registry and "allDefinitions()" in registry,
    "Numerical has a dedicated Numerical Practice destination": 'Definition("Numerical", "numerical_template_engine", Destination.NUMERICAL_PRACTICE' in registry,
    "multipart and derivation have their own processors": '"multipart_parts"' in registry and '"derivation_steps"' in registry,
    "Image Occlusion stays registered but excluded from Question Pack v1": 'Definition("Image Occlusion"' in registry and 'questionPackV1 = false' in registry,
    "Question Pack accepts only registered formats": "QuestionFormatRegistry.questionPackV1Types()" in pack and "canonicalType(rawType)" in pack,
    "registry destination drives SQL standard-review allow-list": "standardReviewTypes()" in repo and "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:standardReviewTypes)" in dao,
    "Exam eligibility also comes from the format registry": "examSupportedTypes()" in repo and "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:examSupportedTypes)" in dao,
    "Exam remains a separate supported processing path": "(:mode = 'Exam' OR trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:standardReviewTypes))" in dao,
    "hydrated stale snapshots are checked by the router": 'val allowed = if (mode == "Exam") format.examSupported' in study and 'format.destination == QuestionFormatRegistry.Destination.STANDARD_REVIEW' in study and 'question.copy(type = format.type)' in study,
    "serialized numerical template blocks never fall through to generic text": '"NUMERICAL_TEMPLATE" -> Unit' in study,
    "all numerical templates are loaded into the Numerical section with ASCII whitespace normalization": "dao.getNumericalQuestionRows(1000)" in app and "trim(lower(b.kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in dao,
    "Numerical section separates Drafts from Verified practice": 'items.filter { it.template.authoringStatus == "VERIFIED" }' in practice and 'items.filter { it.template.authoringStatus != "VERIFIED" }' in practice,
    "Draft numerical templates have a dedicated review lane": 'Needs review (${draftItems.size})' in practice and "Open this question in Library" in practice,
    "unit tests cover registry contracts": "questionFormatsHaveExplicitProcessorsAndDestinations" in unit,
    "Room runtime test proves Draft routing and standard queue exclusion": "numericalDraftsBelongToNumericalCatalogueAndNeverEnterStandardReview" in runtime,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
