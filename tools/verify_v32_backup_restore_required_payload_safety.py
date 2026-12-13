#!/usr/bin/env python3
"""Regression checks for required backup payload and invalid embedded-media safety."""
from pathlib import Path
import re
ROOT = Path(__file__).resolve().parents[1]
app = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
start = re.search(r"\b(?:private|internal)\s+suspend\s+fun\s+importBackup\s*\(", app).start()
end = app.index("\n}\n", app.index("database.withTransaction {", start)) + 2
imp = app[start:end]
checks = {
    "required question array is read without empty-array fallback": 'root.optJSONArray("questions")\n        ?: error("Backup question list is missing or invalid")' in imp,
    "missing or wrongly typed required question list is rejected": 'error("Backup question list is missing or invalid")' in imp,
    "required question array validation precedes parsing": imp.index('error("Backup question list is missing or invalid")') < imp.index('for (i in 0 until qArray.length())'),
    "question row parsing remains strict": "qArray.getJSONObject(i)" in imp and "qArray.optJSONObject(i) ?: continue" not in imp,
    "invalid image handling retains raw payload for distinction": 'val rawMediaBase64 = o.optString("mediaBase64")' in imp,
    "valid image data still uses canonical sanitizer": "MediaImportRules.sanitizeBase64Image(rawMediaBase64)" in imp,
    "non-empty invalid image marks snapshot incomplete": "rawMediaBase64.isNotBlank() && sanitizedMediaBase64 == null" in imp and "contentBlocksPayloadComplete = false" in imp,
    "empty image data remains distinguishable from malformed non-empty data": "rawMediaBase64.isNotBlank()" in imp,
    "invalid media does not become a complete destructive snapshot": imp.index("contentBlocksPayloadComplete = false") < imp.index("if (contentBlocksPayloadComplete) {"),
    "existing blocks are deleted only for complete snapshots using bounded bulk deletes": re.search(
        r"if\s*\(contentBlocksPayloadComplete\)\s*\{\s*"
        r"for\s*\(questionIdChunk in restoredQuestionIds\.toList\(\)\.chunked\(900\)\)\s*"
        r"dao\.deleteContentBlocksForQuestions\(questionIdChunk\)",
        imp,
    ) is not None,
    "complete empty array can still intentionally clear blocks": "val contentArrayPayload = root.optJSONArray(\"contentBlocks\")" in imp and "if (contentBlocksPayloadComplete)" in imp,
    "invalid media is sanitized before any Room transaction": imp.index("sanitizeBase64Image(rawMediaBase64)") < imp.index("database.withTransaction"),
    "advanced integrity validation remains pre-transaction": imp.index("BackupAdvancedIntegrityRules.validate") < imp.index("database.withTransaction"),
    "restore remains transactional": "database.withTransaction {" in imp,
    "schema ceiling remains unchanged": "schemaVersion in 1..15" in imp,
    "CI runs this regression verifier": "tools/verify_v32_backup_restore_required_payload_safety.py" in workflow,
}
failed = [k for k, v in checks.items() if not v]
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"RESULT: {len(checks)-len(failed)}/{len(checks)} checks passed")
raise SystemExit(bool(failed))
