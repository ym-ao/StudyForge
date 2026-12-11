#!/usr/bin/env python3
"""Static checks for avoiding unused, unbounded root-level Room observations."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
app = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
db = (root / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
checks = {
    "root composition does not continuously materialize every question-collection link": "dao.observeLinks().collectAsState" not in app,
    "backup export still reads links inside its consistent snapshot": "links = dao.getAllLinks()" in app,
    "backup JSON still serializes link rows": 'root.put("links", JSONArray().apply { links.forEach' in app,
    "collection membership remains available through targeted per-question lookup": "suspend fun getCollectionIds(questionId: String): List<String>" in db,
    "bounded multi-question membership lookup remains available": "suspend fun getLinksForQuestions" in db,
    "no replacement all-link collector was introduced": app.count("observeLinks()") == 0,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
if not all(checks.values()):
    raise SystemExit(1)
print(f"PASS: {len(checks)}/{len(checks)} root observation budget checks")
