from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def read(path):
    return (ROOT / path).read_text()

codec = read("app/src/main/java/com/studyforge/app/data/NumericalTemplateCodec.kt")
authoring = read("app/src/main/java/com/studyforge/app/data/QuestionAuthoringRules.kt")
database = read("app/src/main/java/com/studyforge/app/data/StudyDatabase.kt")
repository = read("app/src/main/java/com/studyforge/app/data/QuestionRepository.kt")
pack = read("app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt")
editor = read("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
unit = read("app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt")
room = read("app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt")
checks = {
    "single shared trimmed case-insensitive kind predicate": "fun isTemplateBlockKind(kind: String): Boolean" in codec and "kind.trim().equals(CONTENT_BLOCK_KIND, ignoreCase = true)" in codec,
    "codec lookup uses shared predicate": "blocks.filter { it.questionId == questionId && isTemplateBlockKind(it.kind) }" in codec,
    "authoring canonicalizes padded kind": "NumericalTemplateCodec.isTemplateBlockKind(rawKind)" in authoring,
    "authoring selects numerical payload bound using normalized kind": "if (NumericalTemplateCodec.isTemplateBlockKind(block.kind))" in authoring,
    "Room catalogue trims legacy kind": "trim(lower(b.kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in database,
    "Room hydration trims legacy kind": "trim(lower(kind), char(9) || char(10) || char(11) || char(12) || char(13) || ' ') = 'numerical_template'" in database,
    "repository duplicate detection uses shared predicate": "blocks.count { NumericalTemplateCodec.isTemplateBlockKind(it.kind) }" in repository,
    "Question Pack validates canonical block identity": "NumericalTemplateCodec.isTemplateBlockKind(kind)" in pack and "NumericalTemplateCodec.isTemplateBlockKind(block.kind)" in pack,
    "editor save and validation use canonical block identity": editor.count("NumericalTemplateCodec.isTemplateBlockKind(it.kind)") >= 3,
    "unit tests cover whitespace, case and duplicate identities": all(x in unit for x in ("numericalTemplateKindMatchingTrimsLegacyWhitespaceAcrossCodecAndNormalization", "paddedNumericalKindKeepsLargePayloadDuringAuthoringNormalization", "numericalTemplateCodecRejectsDuplicatePaddedTemplateBlocks")),
    "Room test exercises padded block kind through catalogue and hydration": "NuMeRiCaL_TeMpLaTe" in room and "getNumericalTemplateBlocksForQuestions" in room and "getNumericalTemplateBlocksForQuestions" in room,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + " " + name)
print(f"{sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
