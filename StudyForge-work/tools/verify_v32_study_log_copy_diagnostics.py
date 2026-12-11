#!/usr/bin/env python3
"""Source-contract checks for copying complete Study Log diagnostics."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (root / ".github/workflows/android-apk.yml").read_text()
checks = {
    "copy action is only exposed in expanded diagnostic details": 'Text("Copy details")' in ui and 'if (detailsExpanded)' in ui,
    "copy action writes to the platform clipboard": 'clipboardManager.setText(AnnotatedString(formatStudyLogDiagnostics(log)))' in ui,
    "copy action has question-specific accessibility text": 'Copy full diagnostics for question ${log.questionId.take(12)}' in ui,
    "diagnostic export includes full question ID and type": 'Question ID: ${log.questionId}' in ui and 'Question type: ${log.questionType}' in ui,
    "diagnostic export includes subject and chapter": 'Subject: ${log.subject}' in ui and 'Chapter: ${log.chapter}' in ui,
    "diagnostic export includes failure category and timing": 'Failure category: ${log.failureCategory}' in ui and 'Duration: ${log.durationMillis} ms' in ui and 'Occurred at:' in ui,
    "diagnostic export includes read and resolved state": 'Read: ${log.isRead}' in ui and 'Resolved: ${log.isResolved}' in ui,
    "diagnostic export includes complete prompt and message": 'appendLine(log.questionPrompt)' in ui and 'append(log.message)' in ui,
    "Compose regression checks actual clipboard content": 'studyLogCopiesCompleteDiagnosticsToClipboard' in tests and 'getText()?.text' in tests and 'Copy details' in tests,
    "copy feature verifier is wired into Android workflow": 'verify_v32_study_log_copy_diagnostics.py' in workflow,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log copy diagnostics: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
