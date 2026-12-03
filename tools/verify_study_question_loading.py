#!/usr/bin/env python3
"""Regression checks for bounded, concurrent Study rich-content hydration."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
checks = {
    "preload remains bounded to visible and next question": "activeQuestions.drop(start).take(2)" in ui,
    "rich-content and multipart reads launch concurrently": "val blocksTask = if (!questionContentCache.containsKey(question.id)) async" in ui and "val partsTask = if (question.type == \"Multipart\" && !questionPartsCache.containsKey(question.id)) async" in ui,
    "both reads have finite timeout": ui.count("withTimeoutOrNull(10_000L)") >= 2,
    "parent cancellation is propagated": ui.count("catch (cancelled: CancellationException)") >= 2 and "throw cancelled" in ui,
    "content-load errors leave the loading state": "questionContentErrors[question.id] =" in ui and "questionContentCache[question.id] = emptyList()" in ui,
    "multipart-load errors leave the loading state": "questionPartsErrors[question.id] =" in ui and "questionPartsCache[question.id] = emptyList()" in ui,
    "queue changes clear content errors": "questionContentErrors.clear()" in ui,
    "one combined progress indicator replaces stacked indicators": "Loading question details…" in ui and "questionDetailsLoading" in ui,
    "failed content exposes a retry action": 'TextButton(onClick = {' in ui and 'Text("Retry loading question")' in ui,
    "retry invalidates both caches and restarts hydration": "questionContentCache.remove(q.id)" in ui and "questionPartsCache.remove(q.id)" in ui and "contentRetryToken++" in ui and "contentRetryToken)" in ui,
}
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
