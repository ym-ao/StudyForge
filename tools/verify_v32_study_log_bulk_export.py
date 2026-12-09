#!/usr/bin/env python3
"""Source-contract checks for exporting the currently visible Study Log entries."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
ui = (root / "app/src/main/java/com/studyforge/app/ui/StudyLogScreen.kt").read_text()
tests = (root / "app/src/androidTest/java/com/studyforge/app/ui/StudyQuestionFormatRenderingTest.kt").read_text()
workflow = (root / ".github/workflows/android-apk.yml").read_text()
checks = {
    "bulk export is only offered when filtered visible entries exist": 'if (visibleLogs.isNotEmpty())' in ui and 'Text("Copy visible (${visibleLogs.size})")' in ui,
    "bulk export copies the visible list rather than the unfiltered source list": 'formatStudyLogDiagnosticsExport(visibleLogs)' in ui and 'formatStudyLogDiagnosticsExport(logs)' not in ui,
    "bulk export uses the platform clipboard": 'clipboardManager.setText(AnnotatedString(formatStudyLogDiagnosticsExport(visibleLogs)))' in ui,
    "bulk export exposes count-aware accessibility text": 'Copy full diagnostics for all ${visibleLogs.size} visible study log entries' in ui,
    "export includes a title and exact entry count": 'StudyForge Study Log export' in ui and 'Entries: ${logs.size}' in ui,
    "export preserves each complete diagnostic record": 'append(formatStudyLogDiagnostics(log))' in ui and 'Entry ${index + 1} of ${logs.size}' in ui,
    "single-entry diagnostic formatter remains available": 'formatStudyLogDiagnostics(log)' in ui and 'Question ID: ${log.questionId}' in ui,
    "Compose regression applies search before exporting": 'studyLogCopiesOnlyCurrentlyVisibleFilteredDiagnostics' in tests and 'performTextInput("projectile")' in tests and 'Copy visible (1)' in tests,
    "Compose regression excludes records hidden by the active filter": 'assertFalse(copied.contains(hidden.questionId))' in tests and 'Must not be included in this export' in tests,
    "Compose regression imports the explicit negative assertion": 'import org.junit.Assert.assertFalse' in tests,
    "bulk export verifier is wired into Android CI": 'verify_v32_study_log_bulk_export.py' in workflow,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"Study Log bulk export: {sum(checks.values())}/{len(checks)} checks passed")
if not all(checks.values()):
    raise SystemExit(1)
