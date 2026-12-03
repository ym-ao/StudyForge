# Batch 41.6 — Study loading recovery (2026-12-03)

- Kept the full-width overlay navigation and the current/next question cache.
- Loads rich-content blocks and Multipart child parts concurrently for each preloaded question instead of serially.
- Adds independent 10-second timeouts and recoverable error states for both payload reads.
- Consolidates the progress UI into one question-details loading indicator and adds a retry action that reloads only the active card.
- Added `verify_study_question_loading.py` to Android CI. New loading verifier: 10/10; existing Study performance verifier passed; complete current workflow Python verifier/benchmark set: 79/79.
- Android lint/Compose compilation, JUnit, Room instrumentation, APK assembly and phone timing checks remain pending GitHub Actions/device validation. No Room/backup schema, version, FSRS/scheduling, package/signing or original plan changes.
