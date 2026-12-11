# StudyForge

StudyForge is an offline-first Android question library and learning app built with Kotlin, Jetpack Compose, Room, and deterministic study/review logic.

## Current source baseline

- Development baseline: **V3.2 Batch 42.03** (2026-12-12).

- App identity: **2.1.24**, version code **28**.
- Room schema: **17**; JSON backup schema: **15**.
- Current development line: **V3.2, Batch 42.03**. Study Log production UI now uses bounded SQL keyset pages, global Room insights, independent incident lookup, scoped bulk actions and transactionally consistent full exports; Batch 41.97C records 10k/50k host SQLite evidence; Batch 41.98 reconciles eleven stale CI source guards and adds a 9/9 preflight alignment verifier; Batch 41.99 adds production Numerical Practice chapter/regeneration Compose coverage and a 10/10 source guard. Batch 42.03 repairs reported Kotlin compile errors and adds a 7/7 source guard; the CI inventory now contains 199 unique Python commands. Android Room/emulator/build gates remain pending at V3.5/V3.9; the current source ZIP must be pushed before GitHub Actions can certify it.
- V3 is **not accepted or released**. Android compilation, JUnit, Room instrumentation, lint, APK assembly, GitHub Actions confirmation, and final device acceptance remain required.
- Heavy Android verification checkpoints remain V3.5 and V3.9; consolidated phone acceptance remains V3.10.
- V4 is planning-only.

The original `StudyForge_Plan.txt` is preserved unchanged. Its SHA-256 is `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Start here

1. `HANDOFF_FOR_NEW_CHAT.md` — current continuation instructions and constraints.
2. `PROJECT_PLAN.md` and `VERSION_3_DELIVERY_PLAN.md` — product scope, release sequence, and acceptance requirements.
3. `ROADMAP.md` and `IMPLEMENTATION_STATUS.md` — current work and implementation boundaries.
4. `BUILD_STATUS.md` and `DEVELOPMENT_LOG.md` — actual checks performed, results, decisions, and known blockers.
5. `TESTING_STRATEGY.md` and `TOOLING.md` — verification cadence and reproducible build environment.

`CHANGELOG.md` is the release history. `SIGNING_SETUP.md` documents signing setup. `THIRD_PARTY_NOTICES.md` contains required notices.

## Documentation policy

The project root contains only active project documents. Per-batch notes and build reports are consolidated in [`docs/archive/LEGACY_BATCH_RECORDS.md`](docs/archive/LEGACY_BATCH_RECORDS.md). Supporting acceptance checklists and historical technical audits are under `docs/reference/`. Do not add a new Markdown file or raw test log for every batch. Append durable progress to `DEVELOPMENT_LOG.md`, actual verification evidence to `BUILD_STATUS.md`, and release-level user-visible changes to `CHANGELOG.md` when appropriate. Raw command output is temporary unless it diagnoses an active failure that cannot be summarized.

## Build

Open the project in a compatible Android Studio installation or use the pinned Gradle Wrapper and Android SDK described in `TOOLING.md`. CI is defined in `.github/workflows/android-apk.yml`. Never treat local static Python checks as proof of Android/Kotlin compilation or runtime success.
