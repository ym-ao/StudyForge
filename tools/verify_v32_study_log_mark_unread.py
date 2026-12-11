#!/usr/bin/env python3
"""Source-contract checks for restoring read Study Log entries to unread."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
app = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
dao = (root / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (root / ".github/workflows/android-apk.yml").read_text()
checks = {
    "single-entry read state control is always available": 'Text(if (log.isRead) "Mark unread" else "Mark read")' in ui,
    "read entries invoke the unread callback": 'if (log.isRead) onMarkUnread(log.id) else onMarkRead(log.id)' in ui,
    "unread entries retain the existing mark-read callback": 'if (log.isRead) onMarkUnread(log.id) else onMarkRead(log.id)' in ui,
    "read/unread action has state-specific accessibility text": 'as unread" else "Mark question ${log.questionId.take(12)} failure as read"' in ui,
    "DAO persists unread state without a schema change": '@Query("UPDATE study_failure_logs SET isRead = 0 WHERE id = :id")' in dao and 'suspend fun markStudyFailureLogUnread(id: String)' in dao,
    "screen callback is connected to the DAO": 'onMarkUnread = { id -> dao.markStudyFailureLogUnread(id) }' in app and 'if (log.isRead) onMarkUnread(log.id) else onMarkRead(log.id)' in (root / 'app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt').read_text(),
    "Compose regression covers both state transitions": 'studyLogCanMarkReadEntriesUnreadAndUnreadEntriesRead' in tests and 'assertEquals(listOf("read-entry"), markedUnread)' in tests and 'assertEquals(listOf("unread-entry"), markedRead)' in tests,
    "unread restoration test uses a resolved entry too": 'sampleStudyFailureLog("unread-entry", "unread-question", resolved = true).copy(isRead = false)' in tests,
    "bulk mark-all-read behavior remains available": 'Text("Mark all read")' in ui and 'logs.filterNot { it.isRead }.forEach { onMarkRead(it.id) }' in ui,
    "mark-unread verifier is wired into Android CI": 'verify_v32_study_log_mark_unread.py' in workflow,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log mark unread: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
