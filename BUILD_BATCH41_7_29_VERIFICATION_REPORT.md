# Batch 41.7.29 verification report — Study Log mark visible resolved

Date: 2026-12-09  
Source: cumulative `StudyForge/` from Batch 41.7.28; updated to Batch 41.7.29.

## Implemented

- Added `Mark visible resolved (n)` for narrowed Study Log search/filter results containing unresolved entries.
- The action targets only unresolved IDs in the current `visibleLogs` list through the existing `onMarkResolved` callback.
- Already-resolved matches and unresolved entries filtered out of the visible result are protected.
- Made the bulk-action row horizontally scrollable to preserve access on narrow screens.
- Added count-aware accessibility semantics, a stable test tag, a Compose regression, and an 11-check source verifier wired into Android CI.
- No Room/schema, migration, backup, FSRS, scheduling, app version, package, signing, or navigation changes.

## Executed verification

- All 14 Study Log verifiers: **152/152** checks passed.
- Study Failure Log architecture: **13/13**.
- Study format-rendering source verifier: **33/33**.
- Release 2.1.24, backup schema 15, V2 source integrity, and V3 static acceptance-preparation verifiers passed.
- `python3 -m compileall -q tools`: exit code 0.
- Original `StudyForge_Plan.txt` checksum preserved: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Not run / remaining gates

Android Kotlin/Compose compilation, lint, JUnit, Room/Compose instrumentation, APK assembly, emulator, TalkBack, and physical-device checks were not run. The new Compose regression is wired into GitHub Actions but has not executed.

Toolchain bootstrap was attempted and stopped because JDK 17 is absent and the current process is non-root; the bootstrap script cannot install JDK 17 through APT. OpenJDK 21 is present, but no Gradle wrapper/global Gradle, Android SDK or ADB is available.

## Protected invariants

App 2.1.24 / code 28, Room schema 17, backup 15, migrations, package/signing identity, offline-first behavior, FSRS/scheduling, 3,000 ms required-payload timeout, full-width overlay navigation and original plan checksum remain unchanged. Intermediate phone testing remains deferred until V3.10. V3 acceptance remains open; V4 remains planning-only.
