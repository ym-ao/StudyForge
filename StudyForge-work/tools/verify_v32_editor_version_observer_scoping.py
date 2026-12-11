#!/usr/bin/env python3
"""Ensure question-version history is observed only while its editor is open."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()

checks = {
    "version observer is keyed to editor visibility and identity": "remember(editorOpen, editorId, dao)" in APP,
    "version observer is absent without an active editor": "editorId?.takeIf { editorOpen }?.let(dao::observeQuestionVersions) ?: flowOf(emptyList())" in APP,
    "inactive editor receives an empty version flow": "?: flowOf(emptyList())" in APP,
    "version history is collected from scoped flow": "val questionVersions by questionVersionsFlow.collectAsState(initial = emptyList())" in APP,
    "version history remains supplied to editor": "versions = questionVersions," in APP,
    "editor open and ID remain the observer lifecycle keys": "LaunchedEffect(editorOpen, editorId)" in APP,
    "no unconditional empty-ID history observer remains": 'dao.observeQuestionVersions(editorId ?: "")' not in APP,
    "DAO history query semantics remain unchanged": 'SELECT * FROM question_versions WHERE questionId = :questionId ORDER BY versionNumber DESC' in (ROOT / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text(),
}

failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f"{'PASS' if ok else 'FAIL'}: {name}")
print(f"\n{len(checks) - len(failed)}/{len(checks)} editor-version observer checks passed")
if failed:
    raise SystemExit(1)
