#!/usr/bin/env python3
"""Ensure Progress observes lightweight exam summaries and loads large payloads only on expansion."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
def read(path): return (root / path).read_text()
db = read('app/src/main/java/com/studyforge/app/data/StudyDatabase.kt')
app = read('app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt')
screens = read('app/src/main/java/com/studyforge/app/ui/StudyScreens.kt')
checks = [
    ('summary projection exists without saved item JSON', 'data class RecentExamAttemptRow' in db and 'val scorePercent: Double' in db and 'val itemsJson' not in db[db.index('data class RecentExamAttemptRow'):db.index('@Entity(', db.index('data class RecentExamAttemptRow'))]),
    ('recent history query selects summary columns only', 'fun observeRecentExamAttempts(): Flow<List<RecentExamAttemptRow>>' in db and 'SELECT id, completedAt, durationSeconds, questionCount, answeredCount, markedCount' in db),
    ('recent history ordering is deterministic and bounded', 'ORDER BY completedAt DESC, id DESC LIMIT 10' in db),
    ('large exam payload has a separate targeted query', 'SELECT itemsJson FROM exam_attempts WHERE id = :id LIMIT 1' in db and 'suspend fun getExamAttemptItemsJson(id: String): String?' in db),
    ('root passes targeted payload loader rather than full entities', 'onLoadExamAttemptItems = { id -> dao.getExamAttemptItemsJson(id) }' in app),
    ('Progress screen consumes summary rows', 'recentExamAttempts: List<RecentExamAttemptRow>' in screens),
    ('payload loads only after an attempt is expanded', 'onLoadExamAttemptItems(attempt.id)' in screens and 'if (expandedAttemptId == attempt.id)' in screens),
    ('UI no longer reads payload from observed row', 'attempt.itemsJson' not in screens),
    ('details remain rendered from the fetched saved snapshot', 'JSONArray(detailJson ?: "[]")' in screens),
    ('backup export still serializes complete exam snapshots', '.put("itemsJson", attempt.itemsJson)' in app),
]
for label, ok in checks:
    print(('PASS' if ok else 'FAIL') + ': ' + label)
assert all(ok for _, ok in checks), 'Progress exam payload projection contract failed'
print(f'Progress exam payload projection: {len(checks)}/{len(checks)} checks passed')
