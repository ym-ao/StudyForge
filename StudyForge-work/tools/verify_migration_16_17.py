#!/usr/bin/env python3
"""Execute the additive StudyForge 16 -> 17 diagnostic-log migration on SQLite."""
import sqlite3
from pathlib import Path
import re
source = (Path(__file__).resolve().parents[1] / "app/src/main/java/com/studyforge/app/data/StudyDatabase.kt").read_text()
match = re.search(r"private val MIGRATION_16_17 = object : Migration\(16, 17\).*?override fun migrate\(db: SupportSQLiteDatabase\) \{(.*?)\n            }", source, re.S)
assert match, "Missing 16->17 migration"
sql = re.findall(r'db\.execSQL\("(.*?)"\)', match.group(1))
assert len(sql) == 3, f"Expected table + two indexes, found {len(sql)} statements"
conn = sqlite3.connect(":memory:")
conn.execute("CREATE TABLE questions (id TEXT PRIMARY KEY)")
conn.execute("INSERT INTO questions VALUES ('existing-question')")
for statement in sql: conn.execute(statement)
conn.execute("INSERT INTO study_failure_logs VALUES (?,?,?,?,?,?,?,?,?,?,?,?)", (
    "log-1", "existing-question", "Prompt", "Derivation", "Physics", "Chapter 1", "TIMEOUT", "Exceeded 3 seconds", 3000, 1, 0, 0
))
assert conn.execute("SELECT questionId, failureCategory FROM study_failure_logs").fetchone() == ("existing-question", "TIMEOUT")
assert conn.execute("SELECT COUNT(*) FROM questions").fetchone()[0] == 1
print("PASS: additive 16->17 creates persistent diagnostic logs and indexes without modifying existing questions")
