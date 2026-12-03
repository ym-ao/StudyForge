# Batch 41.5.1 — Kotlin compile fix

- Fixed `StudyForgeApp.kt` unresolved reference `Icons.Default.Quiz` in `EmptyState`.
- Reused the already imported and supported `Icons.Default.School` icon. This is a compile-only correction; navigation and application behavior are unchanged.
- No production data, database schema, backup schema, package identity, signing, FSRS, or scheduling changes.

## Verification
- Confirmed the unresolved `Quiz` reference is absent from `StudyForgeApp.kt`.
- Confirmed `School` is imported and used by existing code in the same file.
- ZIP integrity verified after packaging.
- Android Gradle compilation, lint, JUnit, and Room instrumentation must still be run by GitHub Actions.
