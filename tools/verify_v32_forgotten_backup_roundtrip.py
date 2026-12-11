#!/usr/bin/env python3
"""Source-contract checks for saved Forgotten-session backup round trips."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")

export_start = app.index('root.put("studySessionPresets"')
export_end = app.index('root.put("questionVersions"', export_start)
export = app[export_start:export_end]
import_start = app.index('val importedSessionPresets = mutableListOf<StudySessionPresetEntity>()')
import_end = app.index('val importedExamAttempts = mutableListOf<ExamAttemptEntity>()', import_start)
restore = app[import_start:import_end]

fields = {
    "id": '"id", preset.id',
    "name": '"name", preset.name',
    "mode": '"mode", preset.mode',
    "subject": '"subject", preset.subject',
    "chapter": '"chapter", preset.chapter',
    "topic": '"topic", preset.topic',
    "tag": '"tag", preset.tag',
    "difficulty": '"difficulty", preset.difficulty',
    "exam": '"exam", preset.exam',
    "questionType": '"questionType", preset.questionType',
    "status": '"status", preset.status',
    "performance": '"performance", preset.performance',
    "collectionId": '"collectionId", preset.collectionId',
    "questionLimit": '"questionLimit", preset.questionLimit',
    "createdAt": '"createdAt", preset.createdAt',
    "updatedAt": '"updatedAt", preset.updatedAt',
}
checks = {
    "Backup export includes all saved-session fields": all(token in export for token in fields.values()),
    "Backup import restores all saved-session fields": all(f'{field} = o.' in restore for field in fields),
    "Backup import accepts Forgotten as a saved-session mode": '"Forgotten"' in restore,
    "Invalid or unknown session modes safely fall back to Practice": '?: "Practice"' in restore,
    "Imported session names are trimmed, bounded and nonblank": 'o.optString("name").trim().take(50)' in restore and 'if (name.isNotBlank())' in restore,
    "Imported question limits are bounded to the supported range": 'o.optInt("questionLimit", 20).coerceIn(1, 500)' in restore,
    "Imported session collection references use bounded stable-ID reconciliation": all(token in app for token in ('val sessionCollectionIds = importedSessionPresets.map { it.collectionId }', 'sessionCollectionIds.distinct().chunked(900)', 'dao.getExistingCollectionIds(it)', 'BackupPresetCollectionRules.reconcileStudySessions(importedSessionPresets, validSessionCollectionIds)')),
    "Session presets remain gated to backup schema version 8 and newer": 'if (schemaVersion >= 8)' in app and 'dao.upsertStudySessionPresets(' in app,
    "Current backup schema remains version 15": 'put("schemaVersion", 15)' in app,
    "Backup round-trip verifier is wired into Android CI": 'tools/verify_v32_forgotten_backup_roundtrip.py' in workflow,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"Result: {sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
