#!/usr/bin/env python3
"""Host SQLite scalability benchmark for the V3.2 database-backed Study Log.

This deliberately models the current Room StudyFailureLogEntity indexes and
StudyLogQuery SQL. Results are host-only evidence, never Android/Room/device
performance certification. No index is added by this benchmark.
"""
from __future__ import annotations

import argparse
import json
import sqlite3
import statistics
import tempfile
import time
import tracemalloc
from pathlib import Path

NOW = 1_800_000_000_000
DAY = 86_400_000
PAGE = 50
SCHEMA = """
CREATE TABLE study_failure_logs (
 id TEXT NOT NULL PRIMARY KEY,
 questionId TEXT NOT NULL,
 questionPrompt TEXT NOT NULL,
 questionType TEXT NOT NULL,
 subject TEXT NOT NULL,
 chapter TEXT NOT NULL,
 failureCategory TEXT NOT NULL,
 message TEXT NOT NULL,
 durationMillis INTEGER NOT NULL,
 occurredAt INTEGER NOT NULL,
 isRead INTEGER NOT NULL DEFAULT 0,
 isResolved INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX index_study_failure_logs_occurredAt ON study_failure_logs(occurredAt);
CREATE INDEX index_study_failure_logs_isRead ON study_failure_logs(isRead);
"""

FIRST_PAGE_SQL = """SELECT * FROM study_failure_logs
WHERE (occurredAt < ? OR (occurredAt = ? AND id <= ?))
ORDER BY occurredAt DESC, id DESC LIMIT ?"""
PAGE_SQL = """SELECT * FROM study_failure_logs
WHERE (occurredAt < ? OR (occurredAt = ? AND id < ?))
  AND (occurredAt < ? OR (occurredAt = ? AND id <= ?))
ORDER BY occurredAt DESC, id DESC LIMIT ?"""
FILTERED_SQL = """SELECT * FROM study_failure_logs
WHERE isResolved = 0 AND isRead = 0 AND failureCategory = ?
  AND occurredAt >= ? AND (
    questionId LIKE ? ESCAPE '\\' COLLATE NOCASE OR
    questionPrompt LIKE ? ESCAPE '\\' COLLATE NOCASE OR
    questionType LIKE ? ESCAPE '\\' COLLATE NOCASE OR
    subject LIKE ? ESCAPE '\\' COLLATE NOCASE OR
    chapter LIKE ? ESCAPE '\\' COLLATE NOCASE OR
    failureCategory LIKE ? ESCAPE '\\' COLLATE NOCASE OR
    message LIKE ? ESCAPE '\\' COLLATE NOCASE)
ORDER BY occurredAt DESC, id DESC LIMIT ?"""
INCIDENT_HISTORY_SQL = """SELECT * FROM study_failure_logs
WHERE questionId=? AND failureCategory=? ORDER BY occurredAt ASC,id ASC"""
AGGREGATE_SQL = """SELECT COUNT(*) AS total,
SUM(CASE WHEN isRead=0 THEN 1 ELSE 0 END) AS unread,
SUM(CASE WHEN isResolved=1 THEN 1 ELSE 0 END) AS resolved,
SUM(CASE WHEN isResolved=0 THEN 1 ELSE 0 END) AS unresolved
FROM study_failure_logs"""
CATEGORY_SQL = "SELECT failureCategory, COUNT(*) FROM study_failure_logs GROUP BY failureCategory ORDER BY 2 DESC, 1 ASC"
INCIDENT_SQL = """SELECT questionId, failureCategory, COUNT(*), MIN(occurredAt), MAX(occurredAt)
FROM study_failure_logs GROUP BY questionId, failureCategory
HAVING questionId=? AND failureCategory=? ORDER BY MIN(occurredAt), questionId"""


def make_db(path: Path, count: int) -> sqlite3.Connection:
    db = sqlite3.connect(path)
    db.executescript(SCHEMA)
    rows = []
    for i in range(count):
        rows.append((f"log-{i:08d}", f"question-{i % max(1, count // 250)}",
                     f"Question prompt {i % 1000}", ("MCQ", "Numerical", "Cloze")[i % 3],
                     f"Subject {i % 12}", f"Chapter {i % 80}",
                     ("wrong-answer", "timeout", "hint-used", "skipped")[i % 4],
                     f"Synthetic diagnostic message {i}", i % 120_000,
                     NOW - (i // 3) * 1000, int(i % 5 == 0), int(i % 7 == 0)))
    with db:
        db.executemany("INSERT INTO study_failure_logs VALUES (?,?,?,?,?,?,?,?,?,?,?,?)", rows)
    return db


def median_query(db: sqlite3.Connection, sql: str, args: tuple, repeats: int = 9) -> tuple[float, int]:
    samples, count = [], 0
    for _ in range(repeats):
        start = time.perf_counter()
        rows = db.execute(sql, args).fetchall()
        samples.append((time.perf_counter() - start) * 1000)
        count = len(rows)
    return statistics.median(samples), count


def plan(db: sqlite3.Connection, sql: str, args: tuple) -> list[str]:
    return [row[3] for row in db.execute("EXPLAIN QUERY PLAN " + sql, args)]


def benchmark(count: int) -> dict:
    with tempfile.TemporaryDirectory(prefix="studyforge-study-log-") as folder:
        db = make_db(Path(folder) / "study-log.db", count)
        high = db.execute("SELECT occurredAt,id FROM study_failure_logs ORDER BY occurredAt DESC,id DESC LIMIT 1").fetchone()
        first_rows = db.execute(FIRST_PAGE_SQL, (high[0], high[0], high[1], PAGE)).fetchall()
        cursor = (first_rows[-1][9], first_rows[-1][0]) if first_rows else high
        params = {
            "first_page": (high[0], high[0], high[1], PAGE),
            "next_page": (cursor[0], cursor[0], cursor[1], high[0], high[0], high[1], PAGE),
            "filtered_search_page": ("timeout", NOW - 30 * DAY, *(["%Prompt 1%"] * 7), PAGE),
            "incident_history": (f"question-{17 % max(1, count // 250)}", "timeout"),
            "incident_summary_lookup": (f"question-{17 % max(1, count // 250)}", "timeout"),
        }
        queries = {
            "first_page": FIRST_PAGE_SQL,
            "next_page": PAGE_SQL,
            "filtered_search_page": FILTERED_SQL,
            "global_aggregate": AGGREGATE_SQL,
            "category_aggregate": CATEGORY_SQL,
            "incident_history": INCIDENT_HISTORY_SQL,
            "incident_summary_lookup": INCIDENT_SQL,
        }
        timings, plans = {}, {}
        for name, sql in queries.items():
            args = params.get(name, ())
            ms, rows = median_query(db, sql, args)
            timings[name] = {"median_ms": round(ms, 3), "rows_returned": rows}
            plans[name] = plan(db, sql, args)

        # Export all rows in bounded keyset chunks and verify exact once-only coverage.
        exported, cursor_tuple, high_tuple = 0, None, high
        export_ids = set()
        while True:
            if cursor_tuple is None:
                sql = "SELECT id,occurredAt FROM study_failure_logs WHERE (occurredAt < ? OR (occurredAt = ? AND id <= ?)) ORDER BY occurredAt DESC,id DESC LIMIT ?"
                args = (high_tuple[0], high_tuple[0], high_tuple[1], PAGE)
            else:
                sql = "SELECT id,occurredAt FROM study_failure_logs WHERE (occurredAt < ? OR (occurredAt = ? AND id < ?)) AND (occurredAt < ? OR (occurredAt = ? AND id <= ?)) ORDER BY occurredAt DESC,id DESC LIMIT ?"
                args = (cursor_tuple[0], cursor_tuple[0], cursor_tuple[1], high_tuple[0], high_tuple[0], high_tuple[1], PAGE)
            chunk = db.execute(sql, args).fetchall()
            if not chunk:
                break
            export_ids.update(row[0] for row in chunk)
            exported += len(chunk)
            cursor_tuple = (chunk[-1][1], chunk[-1][0])
            if len(chunk) < PAGE:
                break

        # Measure Python allocation while materializing a single page; not SQLite native memory.
        tracemalloc.start()
        db.execute(FIRST_PAGE_SQL, (high[0], high[0], high[1], PAGE)).fetchall()
        _, peak = tracemalloc.get_traced_memory()
        tracemalloc.stop()

        # A bulk update is measured on a disposable table copy to preserve query/aggregate data.
        expected_bulk = db.execute("SELECT COUNT(*) FROM study_failure_logs WHERE isResolved=0 AND failureCategory=?", ("timeout",)).fetchone()[0]
        db.execute("SAVEPOINT bulk_bench")
        start = time.perf_counter()
        changed = db.execute("UPDATE study_failure_logs SET isResolved=1,isRead=1 WHERE isResolved=0 AND failureCategory=?", ("timeout",)).rowcount
        bulk_ms = (time.perf_counter() - start) * 1000
        db.execute("ROLLBACK TO bulk_bench")
        db.execute("RELEASE bulk_bench")

        filtered_rows = db.execute(FILTERED_SQL, params["filtered_search_page"]).fetchall()
        filtered_term = "prompt 1"
        filtered_valid = all(
            row[11] == 0 and row[10] == 0 and row[6] == "timeout" and row[9] >= NOW - 30 * DAY
            and any(filtered_term in str(row[index]).casefold() for index in (1, 2, 3, 4, 5, 6, 7))
            for row in filtered_rows
        )
        incident_rows = db.execute(INCIDENT_HISTORY_SQL, params["incident_history"]).fetchall()
        incident_ordered = [(row[9], row[0]) for row in incident_rows] == sorted((row[9], row[0]) for row in incident_rows)
        checks = {
            "dataset_count_exact": db.execute("SELECT COUNT(*) FROM study_failure_logs").fetchone()[0] == count,
            "first_page_bounded": timings["first_page"]["rows_returned"] <= PAGE,
            "next_page_bounded": timings["next_page"]["rows_returned"] <= PAGE,
            "page_ids_unique": len({r[0] for r in first_rows}) == PAGE,
            "filtered_rows_obey_every_filter": filtered_valid,
            "incident_history_is_deterministically_ordered": incident_ordered and all(row[1] == params["incident_history"][0] and row[6] == params["incident_history"][1] for row in incident_rows),
            "export_complete_exact_once": exported == count and len(export_ids) == count,
            "aggregate_parity": sum(db.execute("SELECT COUNT(*) FROM study_failure_logs WHERE isResolved=?", (v,)).fetchone()[0] for v in (0, 1)) == count,
            "bulk_update_touched_exact_matching_scope": changed == expected_bulk and changed > 0,
            "python_page_peak_bytes_recorded": peak > 0,
        }
        db.close()
        return {"rows": count, "page_size": PAGE, "timings": timings, "query_plans": plans,
                "export": {"rows_exported": exported, "unique_ids": len(export_ids), "chunk_size": PAGE},
                "bulk_resolve_mark_read": {"matching_rows_updated": changed, "elapsed_ms": round(bulk_ms, 3)},
                "python_page_materialization_peak_bytes": peak,
                "checks": checks, "all_checks_pass": all(checks.values())}


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--sizes", nargs="+", type=int, default=[10_000, 50_000])
    args = parser.parse_args()
    output = {"benchmark": "StudyForge V3.2 Study Log keyset/aggregate/export workload",
              "environment": "host Python sqlite3; synthetic rows; NOT Android Room/device measurements",
              "index_model": "current Room entity indexes: occurredAt and isRead; no speculative composite index",
              "results": [benchmark(size) for size in args.sizes]}
    print(json.dumps(output, indent=2))
    if not all(item["all_checks_pass"] for item in output["results"]):
        raise SystemExit("Study Log benchmark functional checks failed")


if __name__ == "__main__":
    main()
