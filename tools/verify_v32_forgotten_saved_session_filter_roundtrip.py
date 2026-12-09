#!/usr/bin/env python3
"""Static contract for complete Forgotten saved-session filter restoration."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
room = (ROOT / "app/src/androidTest/java/com/studyforge/app/data/StudyDatabaseRuntimeTest.kt").read_text(encoding="utf-8")
repo = (ROOT / "app/src/main/java/com/studyforge/app/data/QuestionRepository.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
start = room.index("fun forgottenRecoverySavedSessionPersistsAcrossRoomReopenAndRestoresFilters()")
end = room.index("    @Test", start)
test = room[start:end]
checks = {
    "saved Forgotten preset persists its complete filter configuration across Room reopen": "assertEquals(preset, restored)" in test,
    "saved session includes exam and question-type filters": 'exam = "Final"' in test and 'questionType = "Flashcard"' in test,
    "saved session includes collection restriction": 'collectionId = "fr-persist-collection"' in test,
    "matching question is linked to the saved collection before database close": 'insertLinks(listOf(QuestionCollectionCrossRef("fr-persist-match", "fr-persist-collection")))' in test,
    "restored query rebuilds exam and type criteria": "exam = restored.exam" in test and "questionType = restored.questionType" in test,
    "restored query rebuilds collection criterion": "collectionId = restored.collectionId" in test,
    "restored query rebuilds subject chapter tag difficulty status performance and question limit": all(token in test for token in ("subject = restored.subject", "chapter = restored.chapter", "tag = restored.tag", "difficulty = restored.difficulty", "status = restored.status", "performance = restored.performance", "limit = restored.questionLimit")),
    "repository sends restored criteria to the database snapshot query": "query.exam, query.questionType" in repo and "query.collectionId, query.performance" in repo,
    "Room regression asserts the exact filtered Forgotten queue": 'listOf("fr-persist-match")' in test and 'mode = restored.mode' in test,
    "filter round-trip verifier is wired into Android CI": "tools/verify_v32_forgotten_saved_session_filter_roundtrip.py" in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
