#!/usr/bin/env python3
"""Static source-contract checks for the isolated .sfq.json question-only importer."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parents[1]
codec = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt").read_text()
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
engine = (ROOT / "app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt").read_text()
authoring = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt").read_text()
backup = ui[ui.index("fun importBackup"):ui.index("\n}", ui.index("fun importBackup")) + 2]
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/QuestionPackCodecTest.kt").read_text()
sample = json.loads((ROOT / "samples/studyforge-numerical-question-pack.sfq.json").read_text())
regression_suite = json.loads((ROOT / "samples/studyforge-batch41-regression-suite.sfq.json").read_text())
regression_numerical = next(q for q in regression_suite["questions"] if q["type"] == "Numerical")
regression_multipart = next(q for q in regression_suite["questions"] if q["type"] == "Multipart")

checks = {
    "dedicated format and version": 'const val FORMAT = "studyforge-question-pack"' in codec and "FORMAT_VERSION = 1" in codec,
    "full backup is not accepted by question pack": 'root.optString("format") == FORMAT' in codec and "Full backup JSON cannot be imported here" in codec,
    "image occlusion explicitly unsupported": 'rawType.equals("Image Occlusion", true)' in codec and "unsupported += id" in codec,
    "unknown rich-content kinds surfaced as unsupported": "unsupportedContent +=" in codec and "supportedBlockKinds" in codec,
    "supported advanced question types": all(f'"{x}"' in (ROOT / 'app/src/main/java/com/studyforge/app/data/QuestionFormatRegistry.kt').read_text() for x in ["Flashcard", "MCQ", "True/False", "Multi-select", "Cloze", "Matching", "Ordering", "Numerical", "Multipart", "Derivation"]) and 'QuestionFormatRegistry.questionPackV1Types()' in codec,
    "numerical template codec validation": "validateImportedNumerical(question, blocks)" in codec and "NumericalTemplateCodec.fromContentBlocks" in authoring and "undefined variable" in authoring,
    "placeholder regex escapes both braces": 'Regex("\\\\{([A-Za-z][A-Za-z0-9_]*)\\\\}")' in authoring and 'Regex("\\\\{([A-Za-z][A-Za-z0-9_]*)\\\\}")' in engine,
    "numerical engine substitutes prompt and explanation placeholders": "private fun substitute" in engine and "generatedPromptAndExplanationReplaceEveryDeclaredPlaceholder" in (ROOT / "app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt").read_text(),
    "Study loads multipart part rows into the bounded current/next cache": "loadQuestionParts(missingPartIds)" in study and "activeQuestionParts = questionPartsCache[q.id].orEmpty()" in study and "questionPartsCache.containsKey(q.id)" in study,
    "Study reveals child answers instead of parent placeholder": 'else if (canonicalQuestionType(q) == "Multipart")' in study and 'Text("Answer"' in study,
    "draft numerical template explains re-verification requirement": "Needs review" in (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text() and "authoringStatus != \"VERIFIED\"" in (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text(),
    "import preview explains numerical re-verification": "mark each template Verified" in ui,
    "import preview explains multipart part handling": "Study shows each part" in ui,
    "rich content and multipart serialized": '"contentBlocks"' in codec and '"parts"' in codec and "QuestionPartEntity" in codec,
    "duplicate IDs skipped": "existingIds" in codec and "duplicates += id" in codec,
    "draft-only import": 'status = "Draft"' in codec and 'Text("Import as Drafts")' in ui,
    "verified numerical templates downgraded until re-verification": 'authoringStatus = "DRAFT"' in codec and "map(QuestionPackCodec::asDraft)" in ui,
    "transactional import and duplicate recheck": "database.withTransaction" in ui and "dao.getExistingQuestionIds(it)" in ui and "dao.upsertQuestions(draftQuestions)" in ui,
    "full backup importer remains isolated": 'root.optString("app") == "StudyForge"' in backup and "schemaVersion in 1..15" in backup,
    "separate picker and preview": "onImportQuestionPack" in ui and "Preview StudyForge Question Pack" in ui,
    "round-trip and validation tests present": all(x in tests for x in ["questionPackRoundTripsRichBlocksAndMultipartParts", "rejectsUnknownNumericalPlaceholders", "rejectsMalformedNumericalPlaceholderBraces", "verifiedNumericalTemplatesBecomeDraftUntilLocallyReverified", "reportsUnknownRichContentAsUnsupportedInsteadOfDroppingIt", "rejectsMalformedNumericalEquation", "skipsExistingAndRepeatedQuestionIds", "rejectsInvalidTypesAndSeparatesImageOcclusion"]),
    "sample pack is valid shape": sample["format"] == "studyforge-question-pack" and sample["formatVersion"] == 1 and len(sample["questions"]) == 1,
    "sample numerical equation and variable placeholders": "distance / time" in sample["questions"][0]["contentBlocks"][0]["text"] and "{distance}" in sample["questions"][0]["prompt"],
    "17-entry regression suite contains all supported question types": len(regression_suite["questions"]) == 17 and {q["type"] for q in regression_suite["questions"][:10]} == {"Flashcard", "MCQ", "True/False", "Multi-select", "Cloze", "Matching", "Ordering", "Numerical", "Multipart", "Derivation"},
    "regression suite uses fresh IDs and one intentional in-pack duplicate": all(q["id"].startswith("sfq41b-") for q in regression_suite["questions"]) and regression_suite["questions"][0]["id"] == regression_suite["questions"][-1]["id"] and len({q["id"] for q in regression_suite["questions"]}) == 16,
    "regression numerical sample uses engine-appended units once": "{distance} km" not in regression_numerical["prompt"] and "{distance}" in next(b["text"] for b in regression_numerical["contentBlocks"] if b["kind"].lower() == "numerical_template"),
    "multipart sample follows accepted-alternative separator rules": "\n" in next(p["acceptedAnswers"] for p in regression_multipart["parts"] if p["id"] == "part-a"),
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
