#!/usr/bin/env python3
"""Guard the production Numerical Practice chapter/regeneration Compose acceptance path."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text(encoding="utf-8")
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
checks: list[tuple[str, bool]] = []

def check(label: str, condition: bool) -> None:
    checks.append((label, bool(condition)))

check("production screen exposes all-chapter and per-chapter selection", 'selectedChapter == "All chapters"' in screen and 'FilterChip(selectedChapter == chapter' in screen)
check("chapter filtering scopes verified practice items", "verifiedItems.filter" in screen and "selectedChapter == \"All chapters\" || item.question.chapter.equals(selectedChapter, true)" in screen)
check("new-values action is only available in the answered branch", 'else {\n                            Row(Modifier.fillMaxWidth()' in screen and 'OutlinedButton(onClick = { variantCounter++ }' in screen)
check("new generation receives prior variant for distinct-value enforcement", "NumericalPracticeVariantRules.generate(template, shuffleSeed, variantCounter, previous)" in screen)
check("distinct generation compares generated values and answer", "candidate.values != comparablePrevious.values || candidate.answer != comparablePrevious.answer" in (ROOT / "app/src/main/java/com/studyforge/app/data/NumericalPracticeVariantRules.kt").read_text(encoding="utf-8"))
check("Compose acceptance test exercises the production Numerical Practice screen", "NumericalPracticeScreen(" in test and "numericalPracticeFiltersByChapterAndRegeneratesValuesAfterAnswer" in test)
check("Compose test selects a specific chapter and verifies the filtered equation", 'composeRule.onNodeWithText("Forces").performClick()' in test and '"Equation 1 of 1"' in test and '"A body of mass"' in test)
check("Compose test submits an answer before requesting new values", 'onNodeWithText("Check answer").performClick()' in test and 'onNodeWithText("New values").assertExists().performClick()' in test)
check("Compose test asserts regenerated prompt values differ", "initialPrompt" in test and "!= initialPrompt" in test)
check("Android CI runs the Numerical Practice UI acceptance source", "python3 tools/verify_v32_numerical_practice_ui_acceptance.py" in workflow)

for label, passed in checks:
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"RESULT: {sum(passed for _, passed in checks)}/{len(checks)} checks passed")
sys.exit(0 if all(passed for _, passed in checks) else 1)
