# Batch 41.2.1 — CI verifier correction report

## CI evidence supplied by user
- Migration and backup regression group: 11/11 passed.
- Multipart result/status regression group: 11/11 passed.
- Multi-select regression group: 20/21 passed; the only failure was `Exam eligibility includes multi-select`.

## Root cause
The failing source check looked for the literal `'Multi-select'` in `StudyDatabase.kt`. Batch 41.2 intentionally centralizes supported question types in `QuestionFormatRegistry`, so the DAO receives a registry-derived `examSupportedTypes` list rather than hardcoding individual question type strings.

Source inspection confirmed:
1. `QuestionFormatRegistry` registers `Multi-select` with `examSupported = true`.
2. `QuestionRepository` passes `QuestionFormatRegistry.examSupportedTypes()` to the DAO.
3. `StudyDatabase.kt` applies `lower(q.type) IN (:examSupportedTypes)` for Exam mode.
4. Exam UI uses multi-select checkboxes and shared exact-set grading.

## Change
Updated `tools/verify_v32_multiselect.py` to assert the registry declaration and the registry -> repository -> SQL eligibility wiring.

## Verification actually run
- `python3 tools/verify_v32_multiselect.py`: 22/22 passed.
- No production Kotlin or database code changed.

## Not run
- Full Android Gradle build / Kotlin Compose compilation.
- Android lint.
- JUnit / Room instrumentation.
- Complete GitHub Actions workflow after this verifier-only correction.
- Physical-device Exam testing.

## Protected invariants
No changes to app version/code, Room schema, backup schema, package/signing identity, migrations, FSRS/scheduling or `StudyForge_Plan.txt`.
