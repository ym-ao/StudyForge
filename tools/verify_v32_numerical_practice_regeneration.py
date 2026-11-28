#!/usr/bin/env python3
"""Source-contract checks for reliable standalone Numerical Practice regeneration (V3.2 Batch 19)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/NumericalPracticeVariantRules.kt").read_text()
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/NumericalTemplateAttemptRulesTest.kt").read_text()
checks = {
    "practice generation has a pure deterministic helper": "object NumericalPracticeVariantRules" in rules,
    "seed includes queue identity template and generation": all(x in rules for x in ("queueSeed", "template.id", "generation")),
    "candidate seeds are retried deterministically": "MAX_DISTINCT_ATTEMPTS" in rules and "generation + retry" in rules,
    "same-template previous variant is compared": "it.templateId == template.id && it.templateVersion == template.version" in rules,
    "fresh values must differ from previous values or answer": "candidate.values != comparablePrevious.values || candidate.answer != comparablePrevious.answer" in rules,
    "impossible regeneration returns actionable error": "Increase its variable ranges or review its constraints" in rules,
    "screen uses helper instead of wall-clock random seed": "NumericalPracticeVariantRules.generate(template, shuffleSeed, variantCounter, previous)" in screen and "System.currentTimeMillis() xor" not in screen,
    "previous variant is captured before screen state is cleared": "val previousVariant = variant" in screen and screen.index("val previousVariant = variant") < screen.index("variant = null"),
    "regeneration resets answer and correctness state": "response = \"\"" in screen and "answered = false" in screen and "correct = false" in screen,
    "failed generation offers a next-equation recovery": "if (generationError != null)" in screen and 'Text("Next equation")' in screen,
    "displayed equation index is clamped with filtered queue": "val displayIndex = itemIndex.coerceIn" in screen and 'Equation ${displayIndex + 1}' in screen,
    "different generated values regression test exists": "numericalPracticeNewValuesAreStableAndActuallyDifferent" in tests,
    "fixed-value regeneration failure regression test exists": "numericalPracticeRejectsFreshValuesForFixedTemplate" in tests,
    "generation seed stability regression test exists": "numericalPracticeSeedIsStableAndGenerationSpecific" in tests,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
