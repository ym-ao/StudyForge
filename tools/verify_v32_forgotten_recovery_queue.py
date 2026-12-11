#!/usr/bin/env python3
"""Source-contract checks for the Forgotten-question recovery queue."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
read = lambda path: (ROOT / path).read_text(encoding="utf-8")
dao = read("app/src/main/java/com/studyforge/app/data/StudyDatabase.kt")
repo = read("app/src/main/java/com/studyforge/app/data/QuestionRepository.kt")
rules = read("app/src/main/java/com/studyforge/app/data/StudySessionRules.kt")
screen = read("app/src/main/java/com/studyforge/app/ui/StudyScreens.kt")
app = read("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
unit = read("app/src/test/java/com/studyforge/app/data/StudyQueueQueryTest.kt")
runtime = read("app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt")
workflow = read(".github/workflows/android-apk.yml")
checks = {
    "Forgotten is a supported saved-session mode": '"Forgotten"' in rules and '"Forgotten"' in repo,
    "Room filters recovery to questions with at least one lapse": ":mode != 'Forgotten' OR q.lapseCount > 0" in dao,
    "Room prioritizes lapse history, recent recovery ratings, then due date": all(x in dao for x in ["CASE WHEN :mode = 'Forgotten' THEN q.lapseCount END DESC", "CASE WHEN :mode = 'Forgotten' THEN q.incorrectCount END DESC", "CASE WHEN :mode = 'Forgotten' THEN q.lastReviewedAt END DESC", "CASE WHEN :mode = 'Forgotten' THEN q.dueAt END ASC"]),
    "Forgotten ordering has a stable ID tie-break": "q.id ASC" in dao,
    "Forgotten mode is excluded from the generic updated-time ordering": "'Ordered', 'Weakest', 'Forgotten', 'Random', 'Exam'" in dao,
    "Study selector offers Forgotten in the mode chips": 'listOf("Due", "All", "Practice", "Random", "Ordered", "Topic", "Weakest", "Forgotten", "Step-by-step", "Exam").chunked(3)' in screen,
    "Study overflow menu offers Forgotten": 'listOf("Due", "All", "Practice", "Random", "Ordered", "Topic", "Weakest", "Forgotten", "Step-by-step", "Exam").forEach' in screen,
    "Recovery guidance explains lapse prioritization and explicit rating behavior": '"Forgotten" -> Text("Recover previously lapsed questions' in screen and "Ratings update FSRS only when you choose" in screen,
    "Saved-session backup/import accepts Forgotten mode": '"Forgotten"' in app and 'takeIf { it in setOf(' in app,
    "Unit query contract accepts Forgotten": 'StudyQueueQuery(mode = "Forgotten").validate()' in unit,
    "Room regression excludes non-lapsed and numerical cards and asserts priority": "forgottenRecoveryQueueIncludesOnlyLapsedCardsAndPrioritizesRepeatedLapses" in runtime and 'listOf("forgotten-many-lapses", "forgotten-two-lapses", "forgotten-one-lapse")' in runtime,
    "Forgotten queue retains saved-session filters and the configured session limit": "forgottenRecoveryPreservesSavedSessionFiltersAndSessionLimit" in runtime and 'tag = "core"' in runtime and 'performance = \"Weak\"' in runtime and "limit = 1" in runtime,
    "Opening Forgotten is read-only for review and FSRS scheduling metadata": "openingForgottenQueueDoesNotChangeReviewOrSchedulingMetadata" in runtime and all(x in runtime for x in ["original.lapseCount", "original.dueAt", "original.fsrsStability", "original.fsrsDifficulty", "original.lastReviewedAt"]),
    "Complete Forgotten priority ties use stable question ID ordering": "forgottenRecoveryUsesStableQuestionIdForCompletePriorityTies" in runtime and 'listOf("fr-tie-a", "fr-tie-b")' in runtime,
    "Explicit Again/Hard/Good/Easy ratings persist through FSRS and review logs": "forgottenRecoveryExplicitRatingsPersistThroughExistingFsrsAndReviewLogPath" in runtime and all(x in runtime for x in ["ReviewScheduler.AGAIN", "ReviewScheduler.HARD", "ReviewScheduler.GOOD", "ReviewScheduler.EASY", "db.recordGradedReview(", "dao.getAllReviewLogs()"]),
    "Fresh Forgotten sessions reprioritize after a new Again rating without mutating an existing snapshot": "forgottenRecoveryFreshQueueReprioritizesAfterNewAgainRating" in runtime and all(x in runtime for x in ["val beforeReview = repository.createStudyQueueSnapshot(query, now = 100L)", "val afterReview = repository.createStudyQueueSnapshot(query, now = 201L)", 'assertEquals(listOf("fr-live-b", "fr-live-a"), afterReview)', "Existing session snapshots stay fixed"]),
    "Saved Forgotten sessions survive Room reopen and restore their filters and limit": "forgottenRecoverySavedSessionPersistsAcrossRoomReopenAndRestoresFilters" in runtime and all(x in runtime for x in ["database!!.close()", "val restored = reopenedDao.getAllStudySessionPresets().single()", "assertEquals(preset, restored)", 'mode = restored.mode', 'limit = restored.questionLimit', 'listOf("fr-persist-match")']),
    "Navigation regression inventory includes Forgotten": '"Weakest", "Forgotten", "Step-by-step"' in read("tools/verify_navigation_layout.py"),
    "Recovery verifier is wired into Android CI": "tools/verify_v32_forgotten_recovery_queue.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
