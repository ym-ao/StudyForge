#!/usr/bin/env python3
"""Regression contracts for the Batch 42.17 Study Log connected-test fixes."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
repo = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyLogRepository.kt").read_text()
query = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyLogQuery.kt").read_text()
legacy = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
paged = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text()
room_tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text()
paged_tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyLogPagedScreenTest.kt").read_text()
ui_tests = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()

checks = {
    "repository bulk read-state changes use the statement update path": "executeBulkUpdate(StudyLogQuerySql.bulkUpdate(filter, \"isRead\", read))" in repo,
    "repository bulk resolution delegates through the same statement update path": "executeBulkUpdate(" in repo and "StudyLogQuerySql.bulkResolve(filter)" in repo,
    "bulk statements bind query arguments before executeUpdateDelete": "query.bindTo(statement)" in repo and "statement.executeUpdateDelete()" in repo,
    "bulk mutations remain transactional when the Room database is supplied": "owner.withTransaction" in repo and "owner.openHelper.writableDatabase.compileStatement(query.sql)" in repo,
    "bulk update fallback remains available for DAO-only repository construction": "if (owner == null) return dao.updateStudyFailureLogs(query)" in repo,
    "legacy list-backed screen is scrollable without changing production paging": "verticalScroll(rememberScrollState())" in legacy and "visibleLogs.forEachIndexed { index, log ->" in legacy,
    "legacy Study Log Compose tests scroll off-screen controls into view before interaction": "import androidx.compose.ui.test.performScrollTo" in ui_tests and ui_tests.count(".performScrollTo().performClick()") >= 35,
    "legacy details retain stable per-entry test/accessibility identity": 'testTag("study-log-details-expand-${log.id}")' in legacy,
    "production paged screen retains LazyColumn virtualization": "LazyColumn(Modifier.weight(1f, fill = true)" in paged,
    "production page count is placed before the long filter controls": paged.find('modifier = Modifier.testTag("study-log-visible-count")') < paged.find('listOf("all" to "All", "open" to "Open", "resolved" to "Resolved")'),
    "production load-more action is reachable beside the page count": paged.find('modifier = Modifier.testTag("study-log-load-more")') < paged.find('listOf("all" to "All", "open" to "Open", "resolved" to "Resolved")'),
    "production load-more remains guarded by hasMore and loading state": "if (hasMore && !loading)" in paged and "repository.loadPage(requestQuery, requestCursor, STUDY_LOG_PAGE_SIZE, requestUpperBound)" in paged,
    "queue ordering regression expects updatedAt DESC and id ASC": 'listOf("fast-space-subject", "fast-future", "fast-due-last", "fast-due-first-b", "fast-due-first-a", "fast-due-null")' in room_tests,
    "global bulk resolution includes concurrent matching rows and preserves pre-existing unread state": "assertEquals(3, repository.markMatchingResolved(StudyLogQuery(resolution = \"open\", category = \"TIMEOUT\"), true))" in room_tests and "assertEquals(0, repository.count(StudyLogQuery(resolution = \"open\", category = \"TIMEOUT\")))" in room_tests and "assertEquals(1, repository.count(StudyLogQuery(resolution = \"resolved\", unreadOnly = true, category = \"TIMEOUT\")))" in room_tests,
    "paged UI test continues to verify the 50-row first page and 51-row append": "productionScreenLoadsFiftyRowsThenContinuesTheKeysetPage" in paged_tests and "Showing 50 of 51 matching entries" in paged_tests and "Showing 51 of 51 matching entries" in paged_tests,
    "category-filter Compose assertions wait for the filtered count to settle": ui_tests.count('onAllNodesWithText("Showing 1 of 4 entries").fetchSemanticsNodes().isNotEmpty()') >= 2,
    "Exam-history regression waits for payload then scrolls saved Ordering response into view": "composeRule.waitUntil(timeoutMillis = 5_000L) { loadedId.get() == attempt.id }" in ui_tests and 'onNodeWithText("Expected sequence: A → B → C").performScrollTo().assertExists()' in ui_tests,
    "Matching and Ordering history render without optional choices arrays": "Saved Matching/Ordering responses are self-contained" in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text() and '.put("correctAnswer", "A → B → C").put("optionsJson", "[]")' in ui_tests,
    "cleanup dialog title assertions tolerate merged AlertDialog semantics": ui_tests.count('onNodeWithText("Clear resolved study logs?", substring = true)') >= 3 and 'onAllNodesWithText("Clear resolved study logs?", substring = true)' in ui_tests,
    "regression verifier is registered in Android CI": "tools/verify_v32_study_log_runtime_regressions.py" in workflow,
}
for label, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"Study Log runtime regression contracts: {sum(checks.values())}/{len(checks)} checks passed")
sys.exit(0 if all(checks.values()) else 1)
