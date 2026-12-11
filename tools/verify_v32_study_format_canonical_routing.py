#!/usr/bin/env python3
"""Guard canonical question-type routing across Study, retry and timed Exam UI."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
ui_test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")
render_verifier = (ROOT / "tools/verify_study_format_rendering.py").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
checks = [
    ("runtime routing resolves registered types through the shared registry", "QuestionFormatRegistry.canonicalType(question.type) ?: question.type.trim()" in study),
    ("normal Study queue keeps canonical runtime copies without mutating stored rows", "question.copy(type = format.type)" in study and "loadedCards.mapNotNull" in study),
    ("Study Log retry uses the same canonical runtime representation", "val routedQuestion = question.copy(type = canonicalQuestionType(question))" in study and "activeQuestions = listOf(routedQuestion)" in study),
    ("all Study rendering and grading dispatches use canonical type routing", "q.type ==" not in study and "q.type in setOf" not in study and "when (canonicalQuestionType(q))" in study),
    ("required-payload preloading recognizes legacy Multipart and advanced formats", "preload.filter { canonicalQuestionType(it) == \"Multipart\" }" in study and "when (question?.let(::canonicalQuestionType))" in study),
    ("Exam payload loading and eligibility use canonical registered types", "questions.filter { canonicalQuestionType(it) in setOf(\"Numerical\", \"Image Occlusion\") }" in study and "canonicalQuestionType(q) in setOf(\"Matching\", \"Ordering\")" in study),
    ("Compose regression covers mixed-case and whitespace legacy Matching type", "studyLogRetryCanonicalizesLegacyMatchingTypeCasingAndWhitespace" in ui_test and 'type = "  mAtChInG  "' in ui_test and 'includeInInitialQueue = false' in ui_test),
    ("format rendering verifier includes canonical routing coverage", "Study rendering and grading route through canonical registered types" in render_verifier and "Exam payload loading and format eligibility use canonical types" in render_verifier),
    ("canonical routing verifier is wired into Android CI", "verify_v32_study_format_canonical_routing.py" in workflow),
]
failed = [name for name, ok in checks if not ok]
for name, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"RESULT: {len(checks) - len(failed)}/{len(checks)} checks passed")
sys.exit(0 if not failed else 1)
