# Study Log host SQLite benchmark — Batch 41.97C

**Run date:** 2026-12-11  
**Runner:** Python 3.13.5, SQLite 3.46.1  
**Command:** `python3 tools/benchmark_v32_study_log.py`  
**Scope:** synthetic host SQLite only; not Room, Android, emulator or physical-device certification.

The benchmark reproduces the current `StudyFailureLogEntity` columns and its two Room indexes (`occurredAt`, `isRead`). It measures the first and next 50-row keyset pages, the complete SQL filter shape (resolution, unread, category, date and seven-field search), global and category aggregates, incident history and grouped incident summary, a filtered resolve+read update, and full exact-once export in 50-row chunks. Each query latency is the median of nine executions.

## Measurements

All latency values are milliseconds.

| Workload | 10,000 rows | 50,000 rows | Rows returned at 10k / 50k |
|---|---:|---:|---:|
| First keyset page | 0.094 | 0.105 | 50 / 50 |
| Next keyset page | 0.101 | 0.106 | 50 / 50 |
| Filtered search page | 1.771 | 13.436 | 50 / 50 |
| Global aggregate | 1.326 | 7.338 | 1 / 1 |
| Category aggregate | 1.675 | 10.615 | 4 / 4 |
| Incident history | 1.465 | 8.172 | 250 / 250 |
| Incident summary lookup | 0.425 | 2.761 | 1 / 1 |
| Filtered resolve+read update | 3.672 | 34.033 | 2,143 / 10,715 rows updated |

- Full export returned exactly 10,000 / 50,000 distinct IDs once each, using 50-row chunks.
- Python `tracemalloc` peak while materializing one page: 24,581 bytes / 24,590 bytes. This measures Python allocations only, not SQLite native memory or Android heap.
- All 10 benchmark functional checks passed at both sizes, including exact filter semantics, deterministic incident ordering, exact bulk-update scope and exact-once export.

## Query-plan observations

- First/next keyset pages and incident history scan using `index_study_failure_logs_occurredAt`, with a temporary B-tree for the final `id` ordering term.
- Filtered search uses `index_study_failure_logs_isRead` and a temporary B-tree for ordering.
- Global aggregates scan the table; category and grouped incident summaries scan and use temporary grouping/ordering structures.
- No composite index or Room schema migration was added. These plans identify candidates for Android measurement, not a proven device bottleneck. Recheck actual Room-generated query plans, latency, heap and scroll/frame behavior at V3.5/V3.9 before deciding whether an index or query rewrite is justified.

## Verification boundary

The benchmark passed as a host Python/SQLite run. It does not prove Kotlin/Room compilation, Room transaction behavior, Android memory usage, Compose scrolling performance, emulator behavior or physical-device responsiveness. Those gates remain part of V3.5/V3.9; phone acceptance remains V3.10.
