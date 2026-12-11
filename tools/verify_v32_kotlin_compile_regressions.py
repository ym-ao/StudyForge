#!/usr/bin/env python3
"""Source guards for the Batch 42.03 Kotlin compile regressions."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
log = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyLogPagedScreen.kt").read_text()
screens = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()

checks = {
    "question format registry import is explicit": "import com.studyforge.app.data.QuestionFormatRegistry" in app,
    "backup question identity rules import is explicit": "import com.studyforge.app.data.BackupQuestionIdentityRules" in app,
    "content-block deletion invokes suspend DAO method directly": "for (questionIdChunk in restoredQuestionIds.toList().chunked(900)) dao.deleteContentBlocksForQuestions(questionIdChunk)" in app,
    "question-part deletion invokes suspend DAO method directly": "for (questionIdChunk in restoredQuestionIds.toList().chunked(900)) dao.deleteQuestionPartsForQuestions(questionIdChunk)" in app,
    "matching-read repository call supplies read state": "repository.markMatchingRead(query.copy(unreadOnly = true), true)" in log,
    "image-occlusion history reads JSON label safely": 'region.optString("label")' in screens,
    "no invalid JSONObject property access remains": "${region.label}" not in screens,
}
for label, passed in checks.items():
    print(("PASS: " if passed else "FAIL: ") + label)
print(f"RESULT: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
