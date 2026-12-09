# Batch 41.7 changelog — Study Log diagnostics

## Batch 41.7.38 — Category comparisons and recurring-category alerts (2026-12-09)

- Added category-specific comparison of current vs previous seven-day UTC periods, including previous-only categories and deterministic ordering.
- Added aggregate recurring-category alerts for categories with two or more failures in the current period.
- Extended Compose regression coverage and wired a 15-check static verifier into Android CI.
- No database, schema, persistence, retry, FSRS or scheduling changes. Android compilation/instrumentation remains a CI gate.

## Batch 41.7.37 — Failure trends

- Added aggregate daily failure counts, seven-day comparison, direction indicator and recent category counts.
- Kept trends independent of active list filters and excluded future-dated records.
