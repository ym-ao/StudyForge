#!/usr/bin/env python3
"""Protect recoverable optional rich-content failures in the Study card."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text(encoding="utf-8")
checks = {
    "optional rich-content errors are distinguished from required-format failures": 'contentLoadError != null && canonicalQuestionType(q) !in setOf("Derivation", "Image Occlusion", "Numerical")' in study,
    "base question remains available while supplemental content failed": 'testTag("study-question-ready")' in study and "Some additional question content could not be loaded" in study,
    "failure message is visible and explains the base question remains usable": "You can still study the main question." in study,
    "retry removes stale empty cache and clears the previous error": "questionContentCache.remove(q.id)" in study and "questionContentErrors.remove(q.id)" in study,
    "retry triggers the bounded payload hydration effect": "contentRetryToken++" in study and "contentRetryToken)" in study,
    "retry is exposed as an accessible labeled action": 'Text("Retry additional content")' in study and 'testTag("study-question-content-retry")' in study,
    "Compose test proves base card remains answerable and payload recovers": "failedOptionalContentLoadKeepsBaseQuestionAvailableAndCanRetry" in test and "Show answer" in test and "Additional definition details loaded after retry." in test,
    "Compose test verifies retry actually performs a second load": "assertEquals(2, attempts.get())" in test,
    "required rich-content formats retain their separate blocking/recovery path": "requiredPayloadPending" in study and "failedRequiredDerivationIsLoggedAndSkippedWithoutShowingPartialQuestion" in test,
}
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"Optional rich-content retry contract: {sum(checks.values())}/{len(checks)}")
if not all(checks.values()):
    raise SystemExit(1)
