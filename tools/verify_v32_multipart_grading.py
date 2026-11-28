#!/usr/bin/env python3
"""Source-contract checks for transparent multipart grading and score snapshots."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
rules = (root / 'app/src/main/java/com/studyforge/app/data/MultipartExamRules.kt').read_text()
ui = (root / 'app/src/main/java/com/studyforge/app/ui/StudyScreens.kt').read_text()
tests = (root / 'app/src/test/java/com/studyforge/app/data/MultipartExamRulesTest.kt').read_text()
checks = {
    'multipart result exposes explicit status': 'enum class PartStatus' in rules and 'data class PartResult' in rules,
    'unanswered differs from incorrect': 'PartStatus.UNANSWERED' in rules and 'PartStatus.INCORRECT' in rules,
    'manual marking is distinguishable from automatic grading': 'PartStatus.MANUALLY_AWARDED' in rules,
    'manual points are clamped to the part maximum': 'coerceIn(0.0, maximum)' in rules,
    'score reports unanswered and manually marked counts': 'unansweredParts =' in rules and 'manualMarkedParts =' in rules,
    'exam results display part grading status': 'Status: $statusLabel' in ui,
    'exam result summary separates grading outcomes': 'automatically correct' in ui and 'manually marked' in ui and 'unanswered' in ui,
    'attempt snapshots persist status and manual marker': '.put("manualMarked"' in ui and '.put("status"' in ui,
    'tests cover all automatic statuses': 'partResultDistinguishesUnansweredIncorrectAndCorrect' in tests,
    'tests cover bounded manual marks': 'manualAwardHasExplicitStatusAndIsBounded' in tests,
    'tests cover outcome counts': 'scoreSeparatesManualAndUnansweredPartCounts' in tests,
}
for name, ok in checks.items():
    print(('PASS' if ok else 'FAIL') + ': ' + name)
failed = [name for name, ok in checks.items() if not ok]
print(f'{len(checks)-len(failed)}/{len(checks)} checks passed')
if failed:
    raise SystemExit(1)
