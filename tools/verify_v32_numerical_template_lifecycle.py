#!/usr/bin/env python3
"""Regression source-contract checks for the numerical template lifecycle fix."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
source = lambda path: (ROOT / path).read_text()
codec = source("app/src/main/java/com/studyforge/app/data/NumericalTemplateCodec.kt")
authoring = source("app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt")
repository = source("app/src/main/java/com/studyforge/app/data/QuestionRepository.kt")
pack = source("app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt")
editor = source("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
practice = source("app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt")
study = source("app/src/main/java/com/studyforge/app/ui/StudyScreens.kt")
attempt = source("app/src/main/java/com/studyforge/app/data/NumericalTemplateAttemptRules.kt")
unit_tests = source("app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt")
pack_tests = source("app/src/test/java/com/studyforge/app/data/QuestionPackCodecTest.kt")
runtime_tests = source("app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt")
checks = {
    "decoder accepts legacy uppercase and canonical lowercase numerical block kinds":
        'it.kind.equals(CONTENT_BLOCK_KIND, ignoreCase = true)' in codec,
    "Library normalization preserves the canonical numerical block kind":
        'rawKind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true) -> NumericalTemplateCodec.CONTENT_BLOCK_KIND' in authoring,
    "normalization retains the larger numerical-template payload limit":
        'NumericalTemplateCodec.MAX_PAYLOAD_CHARS else 20000' in authoring,
    "template repository recognizes either case and prevents duplicate template blocks":
        'it.kind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true)' in repository,
    "Library editor reads and updates a normalized uppercase legacy block":
        'contentBlocks.firstOrNull { it.kind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true) }' in editor
        and 'contentBlocks.indexOfFirst { it.kind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true) }' in editor,
    "Numerical editor refuses to save a missing or invalid structured template":
        'A Numerical question must contain exactly one valid numerical template' in editor
        and 'NumericalTemplateCodec.decode(contentBlocks.single' in editor,
    "Question Pack import supports larger template payloads and downgrades either block-kind case":
        'NumericalTemplateCodec.MAX_PAYLOAD_CHARS else MAX_TEXT' in pack
        and 'block.kind.equals(NumericalTemplateCodec.CONTENT_BLOCK_KIND, ignoreCase = true)' in pack,
    "Draft review cards open the Numerical editor directly":
        '.clickable { onOpenQuestion(draft.question.id) }' in practice
        and 'onOpenNumericalQuestion' in study
        and 'editorOpen = true' in editor,
    "Exam only admits a verified, decodable and generatable numerical template":
        'NumericalTemplateAttemptRules.isExamEligible(q.id, examContentBlocks[q.id].orEmpty())' in study
        and 'fun isExamEligible(' in attempt
        and 'authoringStatus == "VERIFIED"' in attempt,
    "Exam reconstructs and stores the exact generated numerical seed":
        'numericalVariantFor(question)?.seed ?: JSONObject.NULL' in study,
    "Exam uses one retried attempt for the generated prompt, MCQ choices and grading with numeric-entry fallback":
        'fun numericalAttemptFor(q: QuestionEntity)' in study
        and 'NumericalTemplateAttemptRules.generateExamAttempt(template, "exam-$startedAt", q.id)' in study
        and 'else if (generatedMcq != null)' in study
        and 'numericalVariantFor(q) == null' in study,
    "Exam and practice generation retry deterministic seeds rejected by constraints":
        'MAX_VALID_VARIANT_ATTEMPTS = 64' in attempt
        and 'firstSeed + attempt * RETRY_SEED_STRIDE' in attempt,
    "unit tests cover case normalization, exam eligibility and exact speed calculation":
        'numericalTemplateCodecAcceptsLegacyUppercaseKind' in unit_tests
        and 'numericalExamEligibilityRequiresVerifiedDecodableTemplate' in unit_tests
        and 'numericalAttemptGenerationProducesSubstitutedPromptAndMatchingAnswer' in unit_tests,
    "unit tests cover constraint retry, same-seed Exam MCQ generation and uppercase Question Pack draft safety":
        'numericalAttemptGenerationRetriesConstraintRejectedSeedsDeterministically' in unit_tests
        and 'numericalExamAttemptKeepsPromptAnswerAndChoicesOnOneRetriedSeed' in unit_tests
        and 'uppercaseNumericalBlockIsRecognizedAndDowngradedToDraftOnPackImport' in pack_tests,
    "Room runtime test covers legacy uppercase block storage and numerical catalogue retrieval":
        'copy(kind = "NUMERICAL_TEMPLATE")' in runtime_tests
        and 'NumericalTemplateCodec.fromContentBlocks' in runtime_tests,
}
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"RESULT {sum(checks.values())}/{len(checks)}")
if not all(checks.values()):
    raise SystemExit(1)
