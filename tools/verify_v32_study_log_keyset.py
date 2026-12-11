#!/usr/bin/env python3
"""Source-contract and SQLite behavior checks for Study Log keyset query primitives."""
from pathlib import Path
import sqlite3

ROOT = Path(__file__).resolve().parents[1]
DB = (ROOT / 'app/src/main/java/com/studyforge/app/data/StudyDatabase.kt').read_text()
QUERY = (ROOT / 'app/src/main/java/com/studyforge/app/data/StudyLogQuery.kt').read_text()
REPO = (ROOT / 'app/src/main/java/com/studyforge/app/data/StudyLogRepository.kt').read_text()
checks = []
def check(name, condition):
    checks.append((name, bool(condition)))

check('Room raw-query page endpoint', 'loadStudyFailureLogPage(query: SupportSQLiteQuery)' in DB)
check('Room raw-query count endpoint', 'countStudyFailureLogs(query: SupportSQLiteQuery)' in DB)
check('Room bulk-update endpoint', 'updateStudyFailureLogs(query: SupportSQLiteQuery)' in DB)
check('stable timestamp plus ID keyset', 'occurredAt < ? OR (occurredAt = ? AND id < ?)' in QUERY and 'occurredAt > ? OR (occurredAt = ? AND id > ?)' in QUERY)
check('bounded page size', 'limit.coerceIn(1, 500)' in QUERY)
check('bound user search parameters', 'SimpleSQLiteQuery' in QUERY and 'args += pattern' in QUERY)
check('search includes all seven fields', all(x in QUERY for x in ['questionId LIKE ?', 'questionPrompt LIKE ?', 'questionType LIKE ?', 'subject LIKE ?', 'chapter LIKE ?', 'failureCategory LIKE ?', 'message LIKE ?']))
check('snapshot upper bound', 'upperBound: StudyLogCursor?' in QUERY and 'id <= ?' in QUERY)
check('export uses bounded keyset callback and fixed high-water', 'getStudyFailureLogHighWaterMark()' in REPO and 'cursor = StudyLogCursor(last.occurredAt, last.id)' in REPO and 'consume(page)' in REPO)
check('bulk action only allows explicit Boolean fields', 'setOf("isRead", "isResolved")' in QUERY)
check('incident lookup is database-scoped', 'getStudyFailureIncidentHistory(questionId: String, category: String)' in DB)
check('global aggregate handles empty table', 'COALESCE(SUM(' in DB)

# Exercise the SQL contract against SQLite with timestamp ties, wildcard input, and writes.
con = sqlite3.connect(':memory:')
con.execute('''CREATE TABLE study_failure_logs (
 id TEXT PRIMARY KEY, questionId TEXT, questionPrompt TEXT, questionType TEXT,
 subject TEXT, chapter TEXT, failureCategory TEXT, message TEXT,
 durationMillis INTEGER, occurredAt INTEGER, isRead INTEGER, isResolved INTEGER)''')
rows = [
 ('a','q1','Prompt alpha','MCQ','Physics','1','timeout','network',1,100,0,0),
 ('b','q2','Prompt beta','MCQ','Physics','1','timeout','slow',1,100,1,0),
 ('c','q3','Prompt gamma','Cloze','Math','2','invalid','bad payload',1,99,0,1),
 ('d','q4','100% literal','MCQ','Math','2','timeout','literal percent',1,98,0,0),
 ('e','q5','Underscore_value','MCQ','Math','3','timeout','underscore',1,98,1,1),
]
con.executemany('INSERT INTO study_failure_logs VALUES (?,?,?,?,?,?,?,?,?,?,?,?)', rows)
page_sql = '''SELECT id, occurredAt FROM study_failure_logs WHERE isResolved=0
 ORDER BY occurredAt DESC, id DESC LIMIT ?'''
first = con.execute(page_sql, (2,)).fetchall()
cur_t, cur_id = first[-1][1], first[-1][0]
next_sql = '''SELECT id, occurredAt FROM study_failure_logs WHERE isResolved=0
 AND (occurredAt < ? OR (occurredAt = ? AND id < ?))
 ORDER BY occurredAt DESC, id DESC LIMIT ?'''
second = con.execute(next_sql, (cur_t, cur_t, cur_id, 2)).fetchall()
check('SQLite keyset has no duplicate or skipped tied timestamp', [x[0] for x in first + second] == ['b','a','d'])
search_sql = "SELECT id FROM study_failure_logs WHERE questionPrompt LIKE ? ESCAPE '\\' COLLATE NOCASE"
check('SQLite literal percent search is escaped', con.execute(search_sql, ('%100\\%%',)).fetchall() == [('d',)])
con.execute('UPDATE study_failure_logs SET isRead=1 WHERE isResolved=0 AND failureCategory=?', ('timeout',))
check('SQLite filtered bulk update preserves resolved rows', con.execute('SELECT COUNT(*) FROM study_failure_logs WHERE isResolved=1 AND isRead=1').fetchone()[0] == 1)
check('SQLite global aggregate remains correct', con.execute('SELECT COUNT(*), COALESCE(SUM(isRead=0),0), COALESCE(SUM(isResolved=1),0) FROM study_failure_logs').fetchone() == (5,1,2))

failed = [name for name, ok in checks if not ok]
for name, ok in checks:
    print(('PASS' if ok else 'FAIL') + ': ' + name)
print(f'{len(checks)-len(failed)}/{len(checks)} checks passed')
if failed:
    raise SystemExit(1)
