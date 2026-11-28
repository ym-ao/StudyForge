#!/usr/bin/env python3
"""Source-contract checks for safe transitions between advanced authoring types (V3.2 Batch 19)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionTypeSwitchRules.kt").read_text()
editor = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/QuestionTypeSwitchRulesTest.kt").read_text()
checks = {
    "question type transitions use a shared pure helper": "object QuestionTypeSwitchRules" in rules,
    "Ordering JSON sequence is not decoded as a Multi-select set": "previousType == \"Multi-select\"" in rules and "Only a single-choice/free-text answer" in rules,
    "single-choice option carryover requires exact option membership": "it in options" in rules,
    "carried Multi-select values are restricted to current options": "MultiSelectRules.decode(answer).intersect(options)" in rules,
    "Matching answer is converted to readable pairs": '"Matching" -> MatchingOrderingRules.decodePairs(answer)' in rules,
    "Ordering answer is converted to readable sequence": '"Ordering" -> MatchingOrderingRules.decodeOrder(answer)' in rules,
    "Image Occlusion answer is converted to readable labels": '"Image Occlusion" -> ImageOcclusionRules.decodeResponse(answer)' in rules,
    "new Ordering answer starts from current option order": 'if (nextType == "Ordering") return optionLines' in rules,
    "editor delegates type switching to shared helper": "QuestionTypeSwitchRules.multiSelectCorrectOptions" in editor and "QuestionTypeSwitchRules.answerForTypeChange" in editor,
    "ordering-to-multiselect regression test exists": "orderingSequenceIsNotMistakenForMultiSelectCorrectSet" in tests,
    "exact MCQ-to-multiselect carryover regression test exists": "mcqCorrectOptionCanCarryIntoMultiSelectWhenItMatchesExactly" in tests,
    "matching and image occlusion readable fallback tests exist": "matchingAndImageOcclusionBecomeReadableWhenLeavingTheirTypes" in tests,
    "ordering option-order initialization regression test exists": "orderingInitialAnswerUsesTheCurrentOptionsInDisplayOrder" in tests,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
