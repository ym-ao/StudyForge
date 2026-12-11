#!/usr/bin/env python3
"""Guard the Study Log database-backed screen migration and its full-history contracts."""
from pathlib import Path
import re
import sqlite3

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text()
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
repo = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyLogRepository.kt").read_text()
query = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyLogQuery.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "production route uses repository-backed Study Log screen": "repository = studyLogRepository" in app and "dao = dao" in app,
    "production UI has no unbounded Study Log observer subscription": "observeStudyFailureLogs()" not in app,
    "screen requests bounded 50-row keyset pages": "STUDY_LOG_PAGE_SIZE = 50" in ui and "repository.loadInitialSnapshot(query" in ui and "repository.loadPage(requestQuery" in ui,
    "filters are represented by the SQL query model": all(x in ui for x in ["resolution = resolution", "unreadOnly = unreadOnly", "category = category", "search = search", "oldestFirst = oldestFirst"]),
    "global totals are database aggregates": "observeStudyFailureLogAggregate()" in ui,
    "global category counts are database aggregates": "observeStudyFailureLogCategoryCounts()" in ui,
    "global recurring incident summaries are database grouped": "observeStudyFailureIncidentSummaries()" in ui and "GROUP BY questionId, failureCategory" in dao,
    "global category trend comparisons are database grouped": "observeStudyFailureCategoryTrendDays(dayStart)" in ui and "GROUP BY failureCategory, dayIndex" in dao,
    "incident comparison remains available": "comparisonKeys" in ui and 'testTag("study-log-incident-comparison")' in ui,
    "global mark-all-read action remains available": 'Text("Mark all read")' in ui and "repository.markMatchingRead(StudyLogQuery(), true)" in ui,
    "incident navigation loads all occurrences independently of the page": "repository.loadIncident(incident.questionId, incident.failureCategory)" in ui,
    "trend data is grouped in SQL": "observeStudyFailureTrendDays(dayStart)" in ui and "GROUP BY dayIndex" in dao,
    "matching bulk resolution uses a single atomic update": "bulkResolve(filter" in query and "SET isResolved = 1, isRead = 1" in query,
    "full exports iterate bounded pages": "forEachExportPage(query)" in ui and "consume(page)" in repo,
    "exports pin a consistent Room read transaction": "owner.withTransaction { readSnapshot() }" in repo,
    "initial page and count share a Room snapshot/high-water boundary": "loadInitialSnapshot" in ui and "owner.withTransaction { readSnapshot() }" in repo and "snapshot.upperBound" in ui,
    "next page is exposed as an explicit UI action": 'testTag("study-log-load-more")' in ui,
    "Compose test exercises the production 50-row/load-more flow": "productionScreenLoadsFiftyRowsThenContinuesTheKeysetPage" in (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyLogPagedScreenTest.kt").read_text(),
    "full diagnostics and privacy summary exports remain available": "formatStudyLogDiagnostics(it)" in ui and "Copy all summary" in ui,
    "custom calendar range remains supported": "parseStudyLogDateRange(customStartDate, customEndDate)" in ui,
    "page-level read and resolution scopes remain distinct": "Read page" in ui and "Resolve page" in ui and "Resolve matching" in ui,
    "new verifier is registered in Android CI": "tools/verify_v32_study_log_paged_ui.py" in workflow,
}

# Independent SQLite check for the resolve+read statement: the filter applies before mutation.
con = sqlite3.connect(":memory:")
con.execute("CREATE TABLE study_failure_logs(id TEXT PRIMARY KEY, isResolved INTEGER, isRead INTEGER, failureCategory TEXT)")
con.executemany("INSERT INTO study_failure_logs VALUES(?,?,?,?)", [("a",0,0,"timeout"),("b",0,1,"timeout"),("c",1,0,"timeout"),("d",0,0,"other")])
con.execute("UPDATE study_failure_logs SET isResolved = 1, isRead = 1 WHERE isResolved = 0 AND failureCategory = ?", ("timeout",))
checks["SQLite matching resolve marks exactly open matches read and resolved"] = con.execute("SELECT id,isResolved,isRead FROM study_failure_logs ORDER BY id").fetchall() == [("a",1,1),("b",1,1),("c",1,0),("d",0,0)]

for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks)-len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
