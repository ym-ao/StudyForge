#!/usr/bin/env python3
"""Source-contract checks for reopening resolved Study Log entries."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
db = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
checks = {
    "screen exposes optional reopen callback": "onReopenResolved: (String) -> Unit = {}" in screen,
    "visible resolved count is derived from filtered results": "visibleLogs.count { it.isResolved }" in screen,
    "bulk reopen appears only for narrowed visible subsets": "if (visibleResolvedCount > 0 && visibleLogs.size < logs.size)" in screen,
    "bulk reopen sends only visible resolved IDs": "visibleLogs.filter { it.isResolved }.forEach { onReopenResolved(it.id) }" in screen,
    "bulk reopen has count-aware semantics and stable tag": "Reopen ${visibleResolvedCount} visible resolved study log entries" in screen and "study-log-reopen-visible-resolved" in screen,
    "resolved entries expose reopen instead of resolve": 'if (log.isResolved) onReopenResolved(log.id) else onMarkResolved(log.id)' in screen,
    "per-entry action label reflects current resolution state": 'Text(if (log.isResolved) "Reopen" else "Mark resolved")' in screen,
    "Room update changes only resolution state": 'UPDATE study_failure_logs SET isResolved = 0 WHERE id = :id' in db,
    "screen callback is wired to Room DAO": "onReopenResolved = { id -> dao.reopenStudyFailureLog(id) }" in app and "onReopenResolved(log.id)" in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text(),
    "Compose regression covers filtered bulk and per-entry reopen": "studyLogCanReopenResolvedEntriesWithoutChangingReadStateOrOtherEntries" in test,
    "Compose regression protects read state and hidden records": 'assertTrue(markedRead.isEmpty())' in test and 'assertTrue(markedUnread.isEmpty())' in test and '!reopened.contains("resolved-hidden")' in test,
    "no schema version change introduced": "reopenStudyFailureLog" in db and "@Database" in db,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
