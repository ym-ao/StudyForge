#!/usr/bin/env python3
"""Static source-contract checks for the isolated .sfq.json question-only importer."""
from pathlib import Path
import json

ROOT = Path(__file__).resolve().parents[1]
codec = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt").read_text()
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
backup = ui[ui.index("fun importBackup"):ui.index("\n}", ui.index("fun importBackup")) + 2]
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/QuestionPackCodecTest.kt").read_text()
sample = json.loads((ROOT / "samples/studyforge-numerical-question-pack.sfq.json").read_text())

checks = {
    "dedicated format and version": 'const val FORMAT = "studyforge-question-pack"' in codec and "FORMAT_VERSION = 1" in codec,
    "full backup is not accepted by question pack": 'root.optString("format") == FORMAT' in codec and "Full backup JSON cannot be imported here" in codec,
    "image occlusion explicitly unsupported": 'type.equals("Image Occlusion", true)' in codec and "unsupported += id" in codec,
    "unknown rich-content kinds surfaced as unsupported": "unsupportedContent +=" in codec and "supportedBlockKinds" in codec,
    "supported advanced question types": all(f'"{x}"' in codec for x in ["Flashcard", "MCQ", "True/False", "Multi-select", "Cloze", "Matching", "Ordering", "Numerical", "Multipart", "Derivation"]),
    "numerical template codec validation": "NumericalTemplateCodec.fromContentBlocks" in codec and "undefined variable" in codec,
    "rich content and multipart serialized": '"contentBlocks"' in codec and '"parts"' in codec and "QuestionPartEntity" in codec,
    "duplicate IDs skipped": "existingIds" in codec and "duplicates += id" in codec,
    "draft-only import": 'status = "Draft"' in codec and 'Text("Import as Drafts")' in ui,
    "verified numerical templates downgraded until re-verification": 'authoringStatus = "DRAFT"' in codec and "QuestionPackCodec.asDraft(item)" in ui,
    "transactional import and duplicate recheck": "database.withTransaction" in ui and "dao.getQuestion(item.question.id)" in ui,
    "full backup importer remains isolated": 'root.optString("app") == "StudyForge"' in backup and "schemaVersion in 1..15" in backup,
    "separate picker and preview": "onImportQuestionPack" in ui and "Preview StudyForge Question Pack" in ui,
    "round-trip and validation tests present": all(x in tests for x in ["questionPackRoundTripsRichBlocksAndMultipartParts", "rejectsUnknownNumericalPlaceholders", "rejectsMalformedNumericalPlaceholderBraces", "verifiedNumericalTemplatesBecomeDraftUntilLocallyReverified", "reportsUnknownRichContentAsUnsupportedInsteadOfDroppingIt", "rejectsMalformedNumericalEquation", "skipsExistingAndRepeatedQuestionIds", "rejectsInvalidTypesAndSeparatesImageOcclusion"]),
    "sample pack is valid shape": sample["format"] == "studyforge-question-pack" and sample["formatVersion"] == 1 and len(sample["questions"]) == 1,
    "sample numerical equation and variable placeholders": "distance / time" in sample["questions"][0]["contentBlocks"][0]["text"] and "{distance}" in sample["questions"][0]["prompt"],
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
