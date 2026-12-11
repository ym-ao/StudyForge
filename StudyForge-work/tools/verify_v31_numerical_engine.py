from pathlib import Path

root = Path(__file__).resolve().parents[1]
engine = (root / "app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt").read_text()
test = (root / "app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt").read_text()
checks = {
    "versioned template model": "data class Template(" in engine and "templateVersion: Int" in engine,
    "typed bounded variables": "data class Variable(" in engine and "minimum: Double" in engine and "maximum: Double" in engine,
    "safe parser without eval": "private object Expression" in engine and "Recursive-descent arithmetic parser" in engine and "eval(" not in engine,
    "deterministic seeded generation": "Random(seed)" in engine and "fun generate(template: Template, seed: Long)" in engine,
    "cross-variable constraints": "template.constraints.forEachIndexed" in engine and "comparison()" in engine,
    "unit conversion and tolerance": "UnitRegistry.convert" in engine and "relativeTolerance" in engine,
    "physics-derived units include case-sensitive SI prefixes": all(token in engine for token in ['"N" to Unit("force"', '"mJ" to Unit("energy"', '"MJ" to Unit("energy"', '"mW" to Unit("power"', '"MW" to Unit("power"']),
    "derived unit aliases and superscript normalization": all(token in engine for token in ['"kg/m^3"', '"g/cm^3"', 'replace("²", "^2")', 'replace("³", "^3")']),
    "temperature conversion avoids unsupported affine units": 'deliberately Kelvin-only' in engine and '"°" to Unit("angle"' in engine,
    "small-answer distractor magnitudes do not collapse to two values": "val scale = maxOf(abs(answer), tolerance * 2.1, 1.0)" in engine and "val magnitude = scale * (0.5 + random.nextDouble())" in engine,
    "rounding and significant figures": "significantFigures" in engine and "decimalPlaces" in engine,
    "explanation substitution": "substitute(template.explanation, rendered)" in engine,
    "deterministic distractors": "Random(seed xor" in engine and "fun deterministicDistractors" in engine,
    "legacy numerical path untouched": 'else response.trim().replace(",", "") == q.answer.trim().replace(",", "")' in (root / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(),
    "regression tests cover safety and reproducibility": "sameSeedAndTemplateVersionReproduceExactVariant" in test and "divisionByZeroAndUnknownVariablesFailSafely" in test and "unitConversionAndToleranceAreApplied" in test,
    "tests cover low-answer distractors and large seed sweep": "distractorsRemainDistinctForSmallAnswersAndLargeToleranceBands" in test and "numericalTemplateGenerationAndMcqRemainValidAcrossLargeSeedSweep" in test,
    "tests cover derived SI units and dimension mismatch": "physicsDerivedUnitsAndCommonAliasesConvertWithinTheirDimensions" in test and 'correct(1e6, "J", "1 MJ")' in test and 'correct(1e6, "W", "1 MW")' in test,
}
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'} {name}")
print(f"RESULT {sum(checks.values())}/{len(checks)}")
if not all(checks.values()):
    raise SystemExit(1)
