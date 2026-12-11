#!/usr/bin/env python3
"""Guard canonical question-format handling across filtering and interchange."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
registry = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt").read_text()
interchange = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionInterchange.kt").read_text()
library = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionLibraryFilter.kt").read_text()
sessions = (ROOT / "app/src/main/java/com/studyforge/app/data/StudySessionRules.kt").read_text()
database = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
app_ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
room_tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
interchange_tests = (ROOT / "app/src/test/java/com/studyforge/app/data/QuestionInterchangeTest.kt").read_text()
library_tests = (ROOT / "app/src/test/java/com/studyforge/app/data/QuestionLibraryFilterTest.kt").read_text()
session_tests = (ROOT / "app/src/test/java/com/studyforge/app/data/StudySessionRulesTest.kt").read_text()

checks = [
    ("registry exposes canonical matching", "fun matches(type: String, expected: String)" in registry),
    ("registry exposes canonical dispatch with safe unknown fallback", "fun dispatchType(type: String): String" in registry),
    ("registered matching compares canonical definitions", "actualCanonical == expectedCanonical" in registry),
    ("unknown types retain trimmed case-insensitive fallback", "type.trim().equals(expected.trim(), ignoreCase = true)" in registry),
    ("Library filter uses shared canonical matching", "QuestionFormatRegistry.matches(question.type, criteria.type)" in library),
    ("Study preset filter uses shared canonical matching", "QuestionFormatRegistry.matches(question.type, preset.questionType)" in sessions),
    ("CSV export excludes legacy-cased Image Occlusion", 'QuestionFormatRegistry.matches(it.type, "Image Occlusion")' in interchange),
    ("Anki export excludes legacy-cased Image Occlusion", interchange.count('QuestionFormatRegistry.matches(it.type, "Image Occlusion")') == 2),
    ("CSV import uses canonical dispatch for Cloze derivation", 'val parsedType = QuestionFormatRegistry.dispatchType(parsedRow.type)' in interchange and 'if (parsedType == "Cloze")' in interchange),
    ("CSV import rejects unsupported canonical types", "canonicalType == null || canonicalType !in setOf(" in interchange),
    ("CSV import rejects Image Occlusion by canonical type", 'if (canonicalType == "Image Occlusion")' in interchange),
    ("CSV import canonicalizes MCQ validation", 'if (canonicalType == "MCQ" || canonicalType == "True/False")' in interchange),
    ("CSV import canonicalizes Multi-select validation", '} else if (canonicalType == "Multi-select") {' in interchange),
    ("CSV import canonicalizes Matching validation", '} else if (canonicalType == "Matching") {' in interchange),
    ("CSV import canonicalizes Ordering validation", '} else if (canonicalType == "Ordering") {' in interchange),
    ("interchange regression covers mixed legacy type spellings", "csvInterchangeDispatchesLegacyTypeCasingWithoutRewritingImportedType" in interchange_tests),
    ("interchange regression covers Image Occlusion export omission", "csvAndAnkiExportsOmitLegacyCasedImageOcclusionRows" in interchange_tests),
    ("Library regression covers legacy type filtering", "registeredQuestionTypeFilterMatchesLegacyCasingAndWhitespace" in library_tests),
    ("Study preset regression covers legacy type filtering", "savedStudyPresetTypeMatchesLegacyCasingAndWhitespace" in session_tests),
    ("tests assert imported stored spelling is preserved", 'listOf("mCq", "cLoZe", "MULTI-SELECT", "matching", "ORDERING")' in interchange_tests),
    ("Room Library page query trims and folds type values", "trim(lower(type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = trim(lower(:type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ')" in database),
    ("Room Library count query trims and folds type values", database.count("trim(lower(type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = trim(lower(:type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ')") == 2),
    ("Room fast Study queue allow-list trims persisted types", database.count("trim(lower(type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:standardReviewTypes)") == 2),
    ("Room filtered Study snapshot trims persisted and preset types", "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = trim(lower(:questionType), char(9) || char(10) || char(11) || char(12) || char(13) || ' ')" in database),
    ("Room Exam allow-list trims persisted types", "trim(lower(q.type), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') IN (:examSupportedTypes)" in database),
    ("editor opens legacy Ordering and registered formats canonically", 'QuestionFormatRegistry.matches(initial.type, "Ordering")' in app_ui and 'QuestionFormatRegistry.canonicalType(it.type) ?: it.type' in app_ui),
    ("editor preserves original stored type spelling on same-format save", 'initial?.type?.takeIf { QuestionFormatRegistry.matches(it, type) } ?: type' in app_ui),
    ("table import validates registered types canonically without rewriting spelling", 'QuestionFormatRegistry.canonicalType(it) in setOf("Flashcard"' in app_ui),
    ("export omission counts use canonical Image Occlusion matching", app_ui.count('QuestionFormatRegistry.matches(it.type, "Image Occlusion")') == 2),
    ("Room regression covers Library, filtered Study and fast Study queue", "databaseTypeFiltersAndStudyQueuesMatchLegacyCasingAndWhitespace" in room_tests and "examSnapshot" in room_tests),
]
for label, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"RESULT: {sum(ok for _, ok in checks)}/{len(checks)} checks passed")
sys.exit(0 if all(ok for _, ok in checks) else 1)
