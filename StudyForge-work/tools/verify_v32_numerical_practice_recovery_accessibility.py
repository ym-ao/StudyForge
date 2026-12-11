#!/usr/bin/env python3
"""Source-contract checks for Numerical Practice recovery and accessible feedback (V3.2 Batch 20)."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt").read_text()
db = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
checks = {
    "question loading can be retried after an error": "var loadAttempt by rememberSaveable" in screen and "LaunchedEffect(loadAttempt)" in screen,
    "retry action is visible on load failure": 'Text("Retry loading questions")' in screen and "onClick = { loadAttempt++ }" in screen,
    "retry re-enters loading state": "LaunchedEffect(loadAttempt)" in screen and "loading = true" in screen,
    "load errors announce politely to accessibility services": "liveRegion = LiveRegionMode.Polite" in screen and "loadError.orEmpty()" in screen,
    "answer feedback announces result changes": "if (correct) \"Correct — well done!\"" in screen and "modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }" in screen,
    "generation errors announce recovery guidance": "generationError.orEmpty()" in screen and "liveRegion = LiveRegionMode.Polite" in screen,
    "practice check remains gated on nonblank response and generated variant": "enabled = variant != null && response.isNotBlank()" in screen,
    "practice attempts remain separate from review scheduling": "do not change flashcard review scheduling" in screen or "practice attempts do not change flashcard review scheduling" in screen,
    "question-type analytics has deterministic tie ordering": "ORDER BY MAX(l.reviewedAt) DESC, label COLLATE NOCASE ASC" in db,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
