#!/usr/bin/env python3
"""Guard bounded Study queue snapshot restoration, including valid empty snapshots."""
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
repo = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionRepository.kt").read_text(encoding="utf-8")
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(encoding="utf-8")
runtime = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")

checks = {
    "Study screen uses a bounded database ID snapshot rather than a full question list": "createStudyQueueIds: suspend" in study and "questions: List<QuestionEntity>" not in study.split("fun StudyScreen(", 1)[1].split("@Composable", 1)[0],
    "root wires repository snapshot creation": "questionRepository.createStudyQueueSnapshot(query, now)" in app,
    "root wires ordered card hydration": "questionRepository.loadStudyQueueCards(ids)" in app,
    "queue IDs survive saved-state recreation": "activeQueueIds by rememberSaveable" in study,
    "queue fingerprint survives saved-state recreation": "activeQueueFingerprint by rememberSaveable" in study,
    "snapshot readiness survives saved-state recreation": "activeQueueSnapshotReady by rememberSaveable" in study,
    "empty snapshot is treated as a loaded snapshot": "activeQueueSnapshotReady && activeQueueFingerprint == queueFingerprint" in study,
    "successful queue creation marks snapshot ready": study.index("activeQueueSnapshotReady = true", study.index("val ids = if")) < study.index("val loadedCards = loadStudyQueueCards(ids)"),
    "explicit queue retry invalidates the previous fingerprint": 'activeQueueFingerprint = ""; queueRefreshToken++' in study,
    "log retry restores a one-question snapshot": "activeQueueIds = listOf(routedQuestion.id)" in study and "activeQueueSnapshotReady = true" in study,
    "Due mode separately applies new and review daily quotas": 'queryFor("DueNew"' in study and 'queryFor("DueReview"' in study and "remainingNew" in study and "remainingReviews" in study,
    "session limit is validated to 1..500": "require(limit in 1..MAX_STUDY_SESSION_SIZE)" in repo and "const val MAX_STUDY_SESSION_SIZE = 500" in repo,
    "card hydration preserves the original snapshot order": "return ids.mapNotNull(byId::get)" in repo,
    "Room snapshot has deterministic ID tie-break": "q.id ASC" in dao and "LIMIT :limit" in dao,
    "Room runtime tests cover stable snapshots and due quota partitions": "studyQueueSnapshotHasStableIdsAndLoadsCardsInSnapshotOrder" in runtime and "dueStudyQueueSeparatesNewAndReviewCapsAndPreservesReviewOrder" in runtime,
    "Room runtime test protects empty point-in-time snapshots until explicit refresh": "emptyStudyQueueSnapshotStaysEmptyUntilExplicitRefresh" in runtime and "repository.loadStudyQueueCards(initialSnapshot).isEmpty()" in runtime and "val refreshedSnapshot = repository.createStudyQueueSnapshot(query, now = 100L)" in runtime,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"RESULT: {sum(checks.values())}/{len(checks)} checks passed")
sys.exit(0 if all(checks.values()) else 1)
