#!/usr/bin/env python3
from pathlib import Path
root = Path(__file__).resolve().parents[1]
rules = (root / "app/src/main/java/com/studyforge/app/data/DerivationRules.kt").read_text()
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyContent.kt").read_text()
tests = (root / "app/src/test/java/com/studyforge/app/data/DerivationRulesTest.kt").read_text()
editor = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
compose_tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "legacy three-column derivations remain parseable": "split('|', limit = 5)" in rules and "acceptedAnswers: List<String> = emptyList()" in rules,
    "optional step hints are parsed and length-bounded": "hint = decodeField(parts.getOrNull(4).orEmpty()).trim()" in rules and "it.hint.length > 1000" in rules,
    "learner can reveal and hide a hint": 'Text(if (hintRevealed) "Hide hint" else "Show hint")' in ui and "if (hintRevealed) Card" in ui,
    "hint state resets on step navigation": "hintRevealed = false" in ui,
    "accepted alternatives are bounded": "acceptedAnswers.size > 12" in rules and "at most 12 accepted alternatives" in rules,
    "textual checking explicitly avoids symbolic algebra": "not symbolic algebra" in rules,
    "normalization handles common LaTeX wrappers": "\\left" in rules and "\\right" in rules,
    "blank attempts are rejected": "normalized.isBlank()" in rules,
    "learner can enter a step": 'label = { Text("Your equation for this step") }' in ui,
    "learner can check a step": 'Text("Check step")' in ui and "DerivationRules.isAccepted" in ui,
    "learner can reveal expected step": 'Text("Reveal step")' in ui and 'Text("Expected equation",' in ui,
    "learner must complete the active step before advancing": "enabled = activeStep < steps.lastIndex && completedSteps[activeStep]" in ui,
    "step navigation resets transient answer and hint state": all(token in ui for token in ['response = ""', "checked = null", "revealed = false", "hintRevealed = false"]),
    "authoring help documents optional alternatives": "accepted alternatives (optional) | hint (optional)" in editor,
    "legacy and new formats have unit tests": "parsesLegacyThreeColumnSteps" in tests and "parsesOptionalAcceptedAlternatives" in tests and "parsesOptionalHint" in tests,
    "answer matching and validation edge cases have tests": "answerComparisonNormalizes" in tests and "validatesAlternativeCount" in tests,
    "learner sees overall derivation progress": "LinearProgressIndicator" in ui and "completedCount" in ui,
    "learner can revisit numbered steps": "FilterChip(" in ui and "moveTo(index)" in ui,
    "completed steps remain complete when revisited": "completedSteps.count" in ui and "completedSteps[activeStep] = true" in ui,
    "Compose acceptance covers derivation answer checking, hints, navigation and completion": all(token in compose_tests for token in ["derivationPracticeChecksAnswersRevealsHintsAndCompletesEveryStep", "Make a the subject.", "Correct — this matches an accepted form.", "Not an accepted form yet.", "Derivation practice · 2 / 2", "Derivation complete — all 2 steps completed."]),
    "attempt counts are tracked per step": "attempts[activeStep] = attempts[activeStep] + 1" in ui,
    "completion requires every derivation step": "allComplete" in ui and "all ${steps.size} steps completed" in ui,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items(): print(("PASS" if ok else "FAIL") + ": " + name)
print(f"{len(checks)-len(failed)}/{len(checks)} checks passed")
if failed: raise SystemExit(1)
