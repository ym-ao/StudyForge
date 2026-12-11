#!/usr/bin/env python3
"""Guard Study Log retry identity and explicit read-state semantics."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SCREEN = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
TESTS = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
STUDY = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()

checks = {
    "retry passes the original stable question ID": "onClick = { onRetryQuestion(log.questionId) }" in SCREEN,
    "retry does not implicitly mark the log read": "onClick = { onRetryQuestion(log.questionId); onMarkRead(log.id) }" not in SCREEN,
    "read state remains explicitly user-controlled": "if (log.isRead) onMarkUnread(log.id) else onMarkRead(log.id)" in SCREEN,
    "log retains original prompt snapshot": "Text(log.questionPrompt" in SCREEN,
    "retry lookup remains bounded": "timeoutMillis = 3_000L" in STUDY and "loadStudyQueueCards(listOf(requestedId))" in STUDY,
    "missing source question has explicit recovery feedback": "This question could not be found in the Library" in STUDY,
    "regression covers deleted source identity and unread preservation": "deleted-source-question" in TESTS and "readChanges.isEmpty()" in TESTS,
    "regression verifies retained original prompt": "Original prompt retained after source deletion" in TESTS,
}

for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
