#!/usr/bin/env python3
"""Static source-contract checks for Image Occlusion and multipart Exam accessibility."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
screens = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "Study Image Occlusion region result exposes a descriptive announcement": 'contentDescription = "Diagram region ${resultIndex + 1}, ${result.region.id}: $statusText"' in screens,
    "Study Image Occlusion per-region result uses polite live region": 'liveRegion = LiveRegionMode.Polite' in screens[screens.index('contentDescription = "Diagram region ${resultIndex + 1}, ${result.region.id}: $statusText"'):screens.index('contentDescription = "Diagram region ${resultIndex + 1}, ${result.region.id}: $statusText"') + 250],
    "Exam Image Occlusion prompt is a semantic heading": '"Label each numbered diagram region. Masks are numbered in the same order as the fields below."' in screens and 'modifier = Modifier.semantics { heading() }' in screens[screens.index('"Label each numbered diagram region. Masks are numbered in the same order as the fields below."'):screens.index('"Label each numbered diagram region. Masks are numbered in the same order as the fields below."') + 250],
    "Exam Image Occlusion announces entered-label progress": '"Diagram labels entered: ${regions.count { !response[it.id].isNullOrBlank() }} of ${regions.size}"' in screens,
    "Exam Image Occlusion region fields expose unanswered state": 'stateDescription = if (response[region.id].isNullOrBlank()) "Not answered" else "Answer entered"' in screens,
    "Multipart part headings announce ordinal and points": 'contentDescription = "Part ${partIndex + 1} of ${qParts.size}, worth ${part.points} points"' in screens,
    "Multipart multiple-choice options are grouped semantically": 'Column(Modifier.selectableGroup())' in screens[screens.index('if (qParts.isNotEmpty()) {', screens.index('examQuestions.forEachIndexed')):screens.index('} else if (canonicalQuestionType(q) == "Image Occlusion")', screens.index('if (qParts.isNotEmpty()) {', screens.index('examQuestions.forEachIndexed')))],
    "Multipart text responses expose answered state": 'stateDescription = if (answers[part.id].isNullOrBlank()) "Not answered" else "Answer entered"' in screens,
    "Multipart answered-part count is announced politely": '"Multipart parts answered: ${qParts.count { !answers[it.id].isNullOrBlank() }} of ${qParts.size}"' in screens,
    "Study region result summary remains available": '"$correctCount of ${regionResults.size} diagram labels correct"' in screens,
    "Existing radio-button role is retained for multipart choices": 'role = Role.RadioButton' in screens,
    "New Image Occlusion and multipart accessibility verifier is wired into CI": "verify_v32_image_multipart_accessibility.py" in workflow,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
