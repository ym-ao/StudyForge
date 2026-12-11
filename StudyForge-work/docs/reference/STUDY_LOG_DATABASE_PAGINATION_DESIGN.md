# Study Log database pagination — implementation contract

**Status:** implemented in V3.2 Batches 41.97A–41.97B; measured host evidence recorded in Batch 41.97C.  
**Current behavior:** production Study Log uses 50-row SQL keyset pages ordered deterministically by `(occurredAt DESC, id DESC)`. Search, category/time, unread/resolved and sort filters run in SQL before page limits. Global insights use Room aggregate/group projections; incident history is fetched independently of visible pages; bulk actions retain global/matching/page scopes; exports stream bounded chunks inside a Room read transaction. No history retention cap or pruning is introduced. See [`STUDY_LOG_BENCHMARK_RESULTS.md`](STUDY_LOG_BENCHMARK_RESULTS.md) for the Batch 41.97C host-only 10k/50k evidence and query-plan caveats.

## Required page boundary

Use keyset pagination, not offset pagination, with the existing deterministic descending order. The cursor must contain both `occurredAt` and `id`; the next page predicate must be equivalent to:

```sql
WHERE occurredAt < :cursorOccurredAt
   OR (occurredAt = :cursorOccurredAt AND id < :cursorId)
ORDER BY occurredAt DESC, id DESC
LIMIT :pageSize
```

The first page has no cursor. A page size is an internal tuning value, not a history-retention limit. A stable composite index on `(occurredAt DESC, id DESC)` should be considered only after checking the Room query plan and measuring representative data; any schema change requires a migration and populated-database preservation tests.

## Semantics that must remain complete

1. **Search and filters:** search text, category, time range, unread/resolved state, and sorting must be applied in SQL before the page limit. Changing criteria resets the cursor and starts a fresh query.
2. **Incident investigation:** opening an incident or recurring pattern must be able to retrieve every matching record, not only records already loaded into the visible page.
3. **Insights:** totals, trends, recurring patterns, category breakdowns, and comparisons must be database aggregates over the complete matching history. Never calculate global insights from currently loaded pages.
4. **Unread counts and bulk actions:** unread totals remain global; mark-all/mark-visible/read/resolved operations must keep their distinct scopes and must not be limited to loaded page contents unless the action explicitly says “visible”.
5. **Export:** full-history and filtered exports must stream/query all matching records in deterministic order. Export must not serialize only the currently loaded pages.
6. **Virtualized UI:** keep lazy rendering, stable row keys, loading/append/error/retry/empty states, and preserve scroll position when appending a page.
7. **Concurrent writes:** inserts at the top must not cause duplicates or skipped rows while paging older history. Define refresh behavior and test inserts/deletes between page requests.
8. **Data retention:** no automatic pruning, silent truncation, or arbitrary maximum history count.

## Required verification before implementation is accepted

- Room DAO tests for first page, subsequent page, equal timestamps, duplicate prevention, stable ordering, filters, and criteria reset.
- Paging tests for insert/delete between requests, refresh, retry, and empty/end-of-list behavior.
- Parity tests proving aggregates, incident investigations, unread counts, bulk actions, and exports match the full-history baseline.
- A synthetic 10k/50k host SQLite benchmark recording query plans, first/next page latency, filtered search, aggregate and incident query latency, bulk-update timing, bounded page materialization and exact-once export correctness. Android Room/emulator memory/frame measurements remain required at V3.5/V3.9; host measurements are not substitutes.
- Room migration tests on populated databases if an index/schema change is introduced.
- Android UI verification for append/loading/error/retry and no loss of the existing Study Log actions.

**Do not ship a partial paging conversion.** Until every complete-history consumer has a database-backed equivalent, retain the existing screen-scoped full-history observer rather than applying a `LIMIT` that would silently change behavior.
