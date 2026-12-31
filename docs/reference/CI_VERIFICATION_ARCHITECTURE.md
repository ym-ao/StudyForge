## V3.10 Batch 43.10 — workflow-scoped archive-independence guard (2026-12-31)

- Corrected the Batch 43.09 scan boundary after the supplied Actions log showed the archive-independence check still failing in CI despite a local 13/13 result.
- The guard now derives its target set from the 207 Python verifier commands actually registered in `.github/workflows/android-apk.yml`, deduplicates resolved paths, and excludes only its own implementation. Non-CI `verify_*.py` utilities are no longer accidentally included.
- Added actionable diagnostics listing every workflow-invoked verifier that contains a prohibited archive/delivery identity marker. Synthetic positive and negative probes remain in place.
- Local results: architecture 13/13; current-handoff consistency 179/179; CI inventory 4/4 (207 commands). These are static checks only. Exact Batch 43.10 GitHub Actions, Gradle, Android connected tests, APK assembly and signing remain unverified.
- Packaging is rebuilt and ZIP integrity/checksums are verified independently; the earlier Batch 43.10 delivery artifact was incomplete and must not be used.

# CI verification architecture

## Purpose

CI output must identify the subsystem and verification layer that actually failed. A workflow step name is not evidence that the named subsystem failed. Static source checks must not be presented as migration, backup, Room, or Compose runtime tests.

## CI stages and interpretation

1. **CI verifier inventory** — checks that registered Python verifier commands exist and are unique.
2. **Migration source-contract guards (static)** — source-level safeguards for migration registration and compatibility assumptions. A failure means a static contract needs review; it does not prove a Room migration failed.
3. **Backup and restore source-contract guards (static)** — source-level safeguards for backup schemas, payload validation, identity and restore invariants. A failure does not prove an export/import operation failed.
4. **Study Log source-contract guards (static)** — lightweight structural checks only. User-visible behavior is verified by Compose instrumentation tests.
5. **General architecture and feature source-contract guards (static)** — other static/source checks and host-side benchmarks.
6. **Android lint and JVM unit tests** — actual Android lint and JVM execution.
7. **Room/Compose connected tests on API 35 emulator** — actual Room and UI runtime behavior. These are the runtime authority for database and UI behavior covered by instrumentation tests.
8. **APK assembly/signing** — build/package verification, not migration or backup behavior testing.

## Rules for adding or changing checks

- Put each check in the narrowest truthful CI step. Never place Study Log/UI checks under a migration/backup step.
- Label source inspection explicitly as **static** or **source-contract**. Do not call it a runtime test.
- Migration behavior must be tested by executable Room migration tests using historical schemas and representative populated data. Static guards may additionally protect migration registration and schema artifacts.
- Backup behavior must be tested by executable export/import round-trip tests, legacy fixture restore tests, corruption/rollback tests, and cross-record integrity tests. Static guards may additionally protect schema constants and preflight architecture.
- Compose behavior (labels, filtering, search, scrolling, callbacks and dialogs) belongs in Compose instrumentation tests. Static guards should verify only essential wiring/architecture and must not duplicate exact UI assertion strings or exact modifier chains.
- A source verifier must not assert a specific formatting or chain syntax when multiple equivalent implementations are valid. Prefer parsing a function/test block and checking the semantic contract, or move the behavior assertion to the runtime test.
- Never weaken a meaningful runtime assertion merely to make a static verifier pass.
- Diagnose failures from the exact failing command, test name, stack trace and report. The workflow step title is only a grouping label.
- Report each layer separately: static guards, JVM tests, Room/Compose connected tests, lint, and APK assembly.
- Keep the CI command inventory unique; every Python command is executed exactly once.
- A source scanner must exclude its own implementation when its detection markers are embedded in that implementation. Keep all other target files in scope and add synthetic positive/negative probes so self-exclusion cannot become a blanket bypass.

## Failure triage

| Failing output | Correct interpretation |
|---|---|
| `Run migration source-contract guards (static)` | Inspect the named migration verifier and its source contract; do not infer a failed database upgrade. |
| `Run backup and restore source-contract guards (static)` | Inspect the named backup verifier; do not infer a failed backup round trip. |
| `Run Study Log source-contract guards (static)` | Inspect the named Study Log static check; runtime behavior is determined by Compose/Room tests. |
| `:app:testDebugUnitTest` | JVM test failure; use the exact JUnit test and stack trace. |
| `:app:connectedDebugAndroidTest` | Android/Room/Compose runtime failure; use XML, HTML and Logcat. |
| `:app:lintDebug` | Static Android lint issue. |
| `:app:assembleDebug` / `assembleRelease` | Build or packaging failure. |


## Batch 42.20 verifier maintenance note

The unread-filter source guard must inspect the named Compose test body and accept optional semantics modifiers such as `performScrollTo()` before `performClick()`. It continues to require the meaningful filter/search assertions. Do not encode a single exact Compose modifier chain in a source-contract guard; the instrumentation test remains the runtime authority.


## Batch 42.21 verifier maintenance note

The expandable-details source guard must inspect the body of `studyLogCanExpandAndCollapseFullFailureDetails` and allow valid Compose modifiers such as `performScrollTo()` before `performClick()` for both Show details and Hide details. It must continue to require the collapsed/expanded/collapsed visibility assertions. Avoid exact modifier-chain matching; Android instrumentation remains the runtime authority.
