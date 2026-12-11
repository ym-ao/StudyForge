#!/usr/bin/env python3
"""Source-contract checks for Forgotten recovery context and empty-state guidance."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
checks = {
    "Forgotten mode shows a dedicated empty-state title": '"Forgotten" -> "No forgotten questions"' in screen,
    "Empty guidance explains lapse eligibility": "Questions enter Forgotten mode after an Again rating" in screen,
    "Empty guidance confirms opening the view does not change scheduling": "this view does not change your schedule" in screen,
    "Forgotten card exposes its historical lapse count": '"Forgotten • ${q.lapseCount}' in screen,
    "Forgotten card exposes incorrect-answer history": '${q.incorrectCount} incorrect' in screen,
    "Recovery context is accessible through a stable semantics test tag": 'testTag("forgotten-question-history")' in screen,
    "History display is scoped to Forgotten mode": 'if (mode == "Forgotten")' in screen,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
