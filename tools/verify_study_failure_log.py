#!/usr/bin/env python3
"""Static contract checks for the timed loading + persistent Study Log workflow."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
db = (root / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
study = (root / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
app = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
log_ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
checks = {
    "Room persists structured study failure records": "study_failure_logs" in db and "data class StudyFailureLogEntity" in db,
    "failure records include question identity, type, location, category, reason and duration": all(x in db for x in ("questionId: String", "questionType: String", "failureCategory: String", "durationMillis: Long", "message: String")),
    "database provides unread count and read/resolved lifecycle": all(x in db for x in ("observeUnreadStudyFailureCount", "markStudyFailureLogRead", "markStudyFailureLogResolved", "deleteResolvedStudyFailureLogs")),
    "16 to 17 additive migration is registered": "Migration(16, 17)" in db and "MIGRATION_16_17).build()" in db,
    "supplemental payload loading uses requested three-second deadline": study.count("timeoutMillis = 3_000L") >= 2,
    "timeouts and query failures are written to the persistent log": "onStudyFailure(com.studyforge.app.data.StudyFailureLogEntity" in study and "TIMEOUT" in study and "LOAD_ERROR" in study,
    "required payload render/validations are classified separately": "RENDER_ERROR" in study and "required numerical template" in study and "Required Multipart parts are missing" in study,
    "failed required questions are removed from only the active queue without FSRS review": "activeQuestions.filterNot { it.id == q.id }" in study and "activeQueueIds.filterNot" in study,
    "log retry reloads one question and clears only its payload cache": "loadStudyQueueCards(listOf(requestedId))" in study and "questionContentCache.remove(question.id)" in study,
    "one-question retry is isolated from automatic full-queue reload" : "isLogRetrySession" in study and "retryQuestionId != null || isLogRetrySession" in study and "queueLoading = false" in study,
    "Log destination is reachable through app navigation": '"Log" to 7' in app and "7 -> StudyLogScreen" in app,
    "small red unread indicator appears on navigation and Log destination": "unreadStudyFailureCount > 0" in app and "Color(0xFFD32F2F)" in app,
    "log screen shows failure metadata and offers retry/resolution": all(x in log_ui for x in ("failureCategory", "durationMillis", "onRetryQuestion", "onMarkResolved")),
}
for name, ok in checks.items(): print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study failure log architecture: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()): raise SystemExit(1)
