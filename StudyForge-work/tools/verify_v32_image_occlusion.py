#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
checks = []
def check(name, condition):
    checks.append((name, bool(condition)))

rules = (root / "app/src/main/java/com/studyforge/app/data/ImageOcclusionRules.kt").read_text()
authoring = (root / "app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt").read_text()
editor = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
study = (root / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
content = (root / "app/src/main/java/com/studyforge/app/ui/StudyContent.kt").read_text()
tests = (root / "app/src/test/java/com/studyforge/app/data/ImageOcclusionRulesTest.kt").read_text()
backup = (root / "app/src/main/java/com/studyforge/app/data/BackupAdvancedIntegrityRules.kt").read_text()
interchange = (root / "app/src/main/java/com/studyforge/app/data/QuestionInterchange.kt").read_text()
registry = (root / "app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt").read_text()
repository = (root / "app/src/main/java/com/studyforge/app/data/QuestionRepository.kt").read_text()
database = (root / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
checks += [
    ("normalized coordinate bounds", "x + it.width > 100.0" in rules and "y + it.height > 100.0" in rules),
    ("unique region IDs", "regions.map { it.id }.distinct().size" in rules),
    ("finite coordinates and region cap", "!it.x.isFinite()" in rules and "rows.size > 100" in rules),
    ("canonical region JSON", "fun encodeRegions" in rules and "fun decodeRegions" in rules),
    ("canonical response JSON", "fun encodeResponse" in rules and "fun decodeResponse" in rules),
    ("complete response gating", "fun hasCompleteResponse" in rules),
    ("label grading ignores accidental whitespace and preserves case", "fun isCorrect" in rules and "normalizeLabel(label) == normalizeLabel(response[id].orEmpty())" in rules),
    ("pre-import and shared authoring image validation", "validateImportedImageOcclusion" in authoring and "validateImportedImageOcclusion(question" in backup and "validateImportedImageOcclusion(question, blocks)?.let" in authoring),
    ("embedded image required", "has no embedded diagram image" in authoring),
    ("alt text required", "needs an accessible diagram description" in authoring),
    ("editor type and region syntax", '"Image Occlusion"' in editor and "id|x|y|width|height|correct label" in editor),
    ("editor requires image", "Add an embedded diagram image" in editor),
    ("image region mask renderer", "fun ImageOcclusionDiagram" in content and "region.width" in content),
    ("study answer entry and reveal", "Label each numbered region" in study and "revealAnswers = checked" in study),
    ("study avoids duplicate unmasked image", 'canonicalQuestionType(q) != "Image Occlusion"' in study),
    ("exam response and grading", "hasImageOcclusion" in study and "AdvancedQuestionResponseRules.isCorrect(canonicalQuestionType(q), q.answer, q.optionsJson" in study and "ImageOcclusionRules.isCorrect(answerEncoded, responseEncoded)" in (root / "app/src/main/java/com/studyforge/app/data/AdvancedQuestionResponseRules.kt").read_text()),
    ("CSV excludes media-only format", 'QuestionFormatRegistry.matches(it.type, \"Image Occlusion\")' in interchange),
    ("library and study type filters", '"Image Occlusion"' in (root / "app/src/main/java/com/studyforge/app/ui/PagedLibraryScreen.kt").read_text() and '"Image Occlusion"' in study),
    ("Exam registry and SQL query support Image Occlusion",
     'Definition("Image Occlusion", "image_occlusion_regions", Destination.STANDARD_REVIEW, questionPackV1 = false, examSupported = true)' in registry
     and "QuestionFormatRegistry.examSupportedTypes()" in repository
     and "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:examSupportedTypes)" in database
     and ":mode != 'Exam' OR trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:examSupportedTypes)" in database),
    ("JUnit regression source exists", (root / "app/src/test/java/com/studyforge/app/data/ImageOcclusionRulesTest.kt").exists()),
    ("diagram masks expose screen-reader descriptions", "semantics(mergeDescendants = true)" in content and "answer hidden" in content),
    ("revealed masks announce the correct label", "region.label" in content and "contentDescription" in content),
    ("study explains mask-to-field order", "masks are numbered in the same order as the fields below" in study),
    ("exam explains mask-to-field order", "Masks are numbered in the same order as the fields below" in study),
    ("study fields include region-specific guidance", "Enter the name or term for diagram region" in study),
    ("edge-case tests cover unknown IDs and blank values", "rejectsBlankAndUnknownRegionResponses" in tests),
    ("edge-case tests cover duplicate IDs and region cap", "rejectsDuplicateIdsAndTooManyRegions" in tests),
    ("edge-case tests cover malformed response JSON", "malformedResponseIsNotGradedAsCorrect" in tests),
    ("exam history renders region-level image-occlusion review", "Diagram labels" in study and "savedRegions" in study),
    ("exam history distinguishes unanswered/correct/incorrect labels", '"Unanswered"' in study and '"Incorrect"' in study and '"Correct"' in study),
    ("exam history reads encoded response and answer snapshots", "responseEncoded" in study and "correctAnswerEncoded" in study),
]
for name, passed in checks:
    print(("PASS" if passed else "FAIL") + ": " + name)
print(f"{sum(ok for _, ok in checks)}/{len(checks)} image-occlusion source checks passed")
raise SystemExit(0 if all(ok for _, ok in checks) else 1)
