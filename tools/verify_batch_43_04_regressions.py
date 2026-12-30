#!/usr/bin/env python3
"""Regression checks for current handoff and optional-content retry verifier contracts."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
guard = (ROOT / "tools/verify_current_handoff_consistency.py").read_text()
handoff = (ROOT / "HANDOFF_FOR_NEW_CHAT.md").read_text()
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
expected = "StudyForge-V3.10-Batch-43.04-CI-Verifier-Repair-and-Test-Review.zip"
checks = {
    "current ZIP identity is exact and versioned": expected in guard and f"**Current source ZIP:** `{expected}`." in handoff,
    "retry verifier checks explicit loader-start synchronization": "firstAttemptStarted.complete(Unit)" in guard and "firstAttemptStarted.complete(Unit)" in test,
    "retry verifier checks controlled failure release": "releaseFirstAttemptFailure.complete(Unit)" in guard and "releaseFirstAttemptFailure.complete(Unit)" in test,
    "retry verifier checks successful second attempt": "assertEquals(2, attempts.get())" in guard and "assertEquals(2, attempts.get())" in test,
    "obsolete message-only assertion removed": "Some additional question content could not be loaded." not in guard,
}
for label, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"RESULT: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
