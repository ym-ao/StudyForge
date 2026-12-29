#!/usr/bin/env python3
"""Static contract for the standalone Image Occlusion workspace and routing."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
screen = (ROOT / "app/src/main/java/com/studyforge/app/ui/ImageOcclusionWorkspaceScreen.kt").read_text()
test = (ROOT / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
dao = (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
checks = []

def check(label, condition):
    checks.append((label, bool(condition)))

check("Image Occlusion has its own top-level app destination", '"Image Occlusion" to 8' in app)
check("workspace is dispatched independently from Study and Numerical Practice", '8 -> ImageOcclusionWorkspaceScreen(' in app)
check("workspace loads only Image Occlusion rows through a scoped SQL query", 'dao.getImageOcclusionQuestions(1000)' in app and 'getImageOcclusionQuestions(limit: Int)' in dao and "= 'image occlusion'" in dao)
check("workspace offers a dedicated practice entry point", 'Start Image Occlusion practice' in screen and 'onStartPractice = {' in app)
check("filtered Image Occlusion entry defaults to non-scheduling Practice mode", 'rememberSaveable(questionTypeFilter) { mutableStateOf(if (questionTypeFilter == "All") "Due" else "Practice") }' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text())
check("practice uses the existing Study queue with an explicit question-type filter", 'questionTypeFilter = studyQuestionTypeFilter' in app and 'questionType = if (questionTypeFilter != "All") questionTypeFilter' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text())
check("practice provides a route back to the Image Occlusion workspace", 'Back to Image Occlusion workspace' in (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text() and 'onExitQuestionTypeFilter = { studyQuestionTypeFilter = "All"; selectedTab = 8 }' in app)
check("workspace uses the existing Question Editor for edit", 'editorInitialType = "Image Occlusion"' in app and 'editorId = id; editorSessionKey += 1; editorOpen = true' in app)
check("create action preselects Image Occlusion in the existing editor", 'onCreateQuestion = {' in app and 'editorInitialType = "Image Occlusion"; editorId = null' in app)
check("existing collection metadata remains available while workspace is open", 'selectedTab == 8 || editorOpen' in app)
check("workspace supports prompt/subject/chapter/topic/tag search", all(x in screen for x in ('question.prompt', 'question.subject', 'question.chapter', 'question.topic', 'question.tagsCsv')))
check("workspace supports subject filtering", 'selectedSubject == "All subjects" || question.subject.equals(selectedSubject, true)' in screen)
check("workspace supports chapter filtering", 'selectedChapter == "All chapters" || question.chapter.equals(selectedChapter, true)' in screen)
check("Ready grouping means Verified cards rather than every non-Draft status", 'question.status.equals("Verified", true)' in screen)
check("workspace labels status filters clearly and exposes the bounded catalogue cap", 'Card status' in screen and 'first 1,000 loaded' in screen)
check("workspace supports All/Ready/Drafts grouping", all(x in screen for x in ('"All diagrams"', '"Ready"', '"Drafts"')))
check("workspace loads embedded diagram blocks in bounded ID chunks and shows previews", 'loadImageBlocks(previewQuestionIds)' in screen and 'filtered.take(12)' in screen and 'ImageOcclusionThumbnail' in screen and 'getImageBlocksForQuestions(questionIds: List<String>)' in dao)
check("workspace displays region counts from existing ImageOcclusionRules", 'ImageOcclusionRules.decodeRegions(question.optionsJson)' in screen and 'occlusion region(s)' in screen)
check("workspace loading is bounded and retryable", 'BoundedLoad.run(' in screen and 'timeoutMillis = 15_000L' in screen and 'reloadToken++' in screen)
check("workspace empty state explains required image and accessible description", 'embedded diagram image' in screen and 'accessible description' in screen)
check("Compose test covers workspace listing and region count", 'imageOcclusionWorkspaceListsCardsAndRoutesCreateAndEditActions' in test and '2 occlusion region(s)' in test)
check("workspace fixture supplies encoded answers for every occlusion region", 'answer = ImageOcclusionRules.encodeResponse(mapOf(' in test and '\"R1\" to \"Nucleus\", \"R2\" to \"Mitochondrion\"' in test)
check("Compose test proves practice queue query carries Image Occlusion type filter", 'imageOcclusionWorkspacePracticeUsesFilteredPracticeQueue' in test and 'assertEquals("Image Occlusion", query.get()?.questionType)' in test)
check("Compose test covers edit, create and practice callbacks", 'assertEquals(question.id, opened.get())' in test and 'assertTrue(createRequested)' in test and 'assertTrue(practiceRequested)' in test)
check("workspace does not introduce a second scheduler or persistence entity", 'recordGradedReview' not in screen and 'RoomDatabase' not in screen and '@Entity' not in screen)

for label, passed in checks:
    print(("PASS: " if passed else "FAIL: ") + label)
print(f"RESULT: {sum(ok for _, ok in checks)}/{len(checks)} checks passed")
raise SystemExit(0 if all(ok for _, ok in checks) else 1)
