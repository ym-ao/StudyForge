#!/usr/bin/env python3
"""Guard against keeping expensive dashboard/history observers active off-screen."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()

checks = {
    "flowOf import available": "import kotlinx.coroutines.flow.flowOf" in APP,
    "navigation state precedes observer setup": APP.index("var selectedTab by rememberSaveable") < APP.index("val homeStatsFlow = remember"),
    "home dashboard only active on home tab": "if (selectedTab == 0) dao.observeHomeDashboardStats" in APP,
    "progress headline only active on progress tab": "if (selectedTab == 5) dao.observeProgressCoreStats" in APP,
    "type accuracy only active on progress tab": "if (selectedTab == 5) dao.observeProgressTypeAccuracy()" in APP,
    "weak topics only active on progress tab": "if (selectedTab == 5) dao.observeProgressWeakTopics()" in APP,
    "weak subjects only active on progress tab": "if (selectedTab == 5) dao.observeProgressWeakSubjects()" in APP,
    "weak chapters only active on progress tab": "if (selectedTab == 5) dao.observeProgressWeakChapters()" in APP,
    "mistake categories only active on progress tab": "if (selectedTab == 5) dao.observeProgressMistakeCategories()" in APP,
    "recent reviews only active on progress tab": "if (selectedTab == 5) dao.observeProgressRecentReviews()" in APP,
    "daily reviews only active on progress tab": "if (selectedTab == 5) dao.observeProgressDailyReviews(progressDailyStart)" in APP,
    "exam aggregates only active on progress tab": "if (selectedTab == 5) dao.observeProgressExamStats()" in APP,
    "exam response aggregates only active on progress tab": "if (selectedTab == 5) dao.observeProgressExamResponseStats()" in APP,
    "recent exam summaries only active on progress tab": "if (selectedTab == 5) dao.observeRecentExamAttempts()" in APP,
    "production Study Log route uses bounded repository screen": "repository = studyLogRepository" in APP and "observeStudyFailureLogs()" not in APP,
    "unread badge remains independently observed": "dao.observeUnreadStudyFailureCount().collectAsState" in APP,
    "progress screen still receives scoped values": "recentExamAttempts = recentExamAttempts" in APP and "recentReviews = progressRecentReviews" in APP,
    "paged Study Log screen is a separate production composable": "fun StudyLogScreen(\n    repository: StudyLogRepository" in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text(),
}

failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"\n{len(checks) - len(failed)}/{len(checks)} screen-scoped observer checks passed")
if failed:
    raise SystemExit(1)
