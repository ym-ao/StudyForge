#!/usr/bin/env python3
"""Ensure Question Pack preview checks only IDs present in the bounded incoming pack."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
def read(path): return (root / path).read_text(encoding="utf-8")
codec = read("app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt")
app = read("app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt")
test = read("app/src/test/java/com/studyforge/app/data/QuestionPackCodecTest.kt")
db = read("app/src/main/java/com/studyforge/app/data/StudyDatabase.kt")
checks = [
    ("candidate extraction validates pack size", "payload.length in 2..MAX_PACK_CHARS" in codec),
    ("candidate extraction validates format and version", "root.optString(\"format\") == FORMAT" in codec and "root.optInt(\"formatVersion\", -1) == FORMAT_VERSION" in codec),
    ("candidate extraction enforces pack question cap", "array.length() in 0..MAX_QUESTIONS" in codec),
    ("candidate extraction excludes blank and oversized IDs", "it.isNotBlank() && it.length <= 128" in codec),
    ("candidate IDs are deduplicated", "}.distinct()" in codec),
    ("DAO performs ID-only scoped lookup", "SELECT id FROM questions WHERE id IN (:ids)" in db),
    ("Question Pack preview chunks only incoming IDs", "candidateIds.chunked(900).flatMap { dao.getExistingQuestionIds(it) }" in app),
    ("Question Pack no longer scans all question IDs for preview", "QuestionPackCodec.preview(raw, dao.getAllQuestionIds().toSet())" not in app),
    ("preview still receives existing identity set", "QuestionPackCodec.preview(raw, existingIds)" in app),
    ("candidate extraction has JVM regression coverage", "candidateQuestionIdsExtractsOnlyDistinctBoundedIncomingIds" in test and "candidateQuestionIdsRejectsInvalidEnvelope" in test and "candidateQuestionIdsExcludesBlankAndOversizedIds" in test),
]
for label, ok in checks: print(f"{'PASS' if ok else 'FAIL'}: {label}")
if not all(ok for _, ok in checks): raise SystemExit(1)
print(f"PASS: {len(checks)}/{len(checks)} scoped Question Pack collision checks")
