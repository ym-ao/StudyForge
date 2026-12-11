#!/usr/bin/env python3
"""Accessibility contract checks for Study Log retry and loading recovery."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
log_ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
study = (root / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
checks = {
    "Study Log screen title is a semantic heading": 'Text("Study logs"' in log_ui and "modifier = Modifier.semantics { heading() }" in log_ui,
    "each logged question is a semantic heading": 'Text("Question ${log.questionId.take(12)}"' in log_ui and "modifier = Modifier.semantics { heading() }" in log_ui,
    "retry action remains visibly labelled": 'Text("Retry")' in log_ui and "onRetryQuestion(log.questionId)" in log_ui,
    "retry action exposes a question-specific accessible label": 'contentDescription = "Retry loading question ${log.questionId.take(12)}"' in log_ui,
    "resolution state is announced semantically": 'stateDescription = if (log.isResolved) "Resolved" else "Unresolved study failure"' in log_ui,
    "resolution action exposes state-specific question label": '"Reopen resolved failure for question ${log.questionId.take(12)}"' in log_ui and '"Mark question ${log.questionId.take(12)} failure as resolved"' in log_ui,
    "resolution action supports resolve and reopen labels": 'Text(if (log.isResolved) "Reopen" else "Mark resolved")' in log_ui and "onMarkResolved(log.id)" in log_ui and "onReopenResolved(log.id)" in log_ui,
    "queue loading status is announced politely": 'Text("Loading study queue…"' in study and "liveRegion = LiveRegionMode.Polite" in study,
    "retry/load error is announced politely": 'Text(queueError.orEmpty()' in study and "liveRegion = LiveRegionMode.Polite" in study,
    "retry still targets only the selected question": "loadStudyQueueCards(listOf(requestedId))" in study,
    "retry request is consumed only after successful hydration": study.index("onRetryQuestionConsumed()") > study.index("val question = retryResult.value.firstOrNull()"),
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log retry accessibility: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
