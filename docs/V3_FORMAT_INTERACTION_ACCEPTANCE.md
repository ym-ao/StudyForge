# V3.2 Batch 42.28 — Matching and Ordering interaction acceptance

**Baseline:** Batch 42.26 cumulative source (2026-12-13).
**Scope:** Extend the supported question-format Compose acceptance coverage from rendering to learner submission and feedback for Matching and Ordering.

## Gaps found

The existing `mcqRendersSingleChoiceControls` and `multiSelectRendersMultiAnswerControls` tests verified that controls were rendered, but did not interact with those controls or submit answers.

## Changes

- `mcqPracticeChecksAnIncorrectChoiceAndRevealsTheCorrectAnswer` selects an incorrect MCQ option, submits it, checks the incorrect-feedback message, and verifies the correct answer is revealed.
- `multiSelectPracticeChecksTheCompleteSelectedSet` selects both correct options, submits the set, checks the success message, and verifies the displayed correct-answer summary.
- Extended the existing CI-wired `verify_study_format_rendering.py` to require both interaction scenarios and their key assertions. No workflow command was added.

## Verification

- Renderer source verifier: **39/39**.
- Question-format routing: **15/15**.
- Format lifecycle canonicalization: **30/30**.
- CI inventory: **4/4 (201 unique commands)**.
- CI verification architecture: **9/9**.
- Handoff consistency: **125/125**.
- Python `compileall`: passed.

These are static/source checks. The added Compose tests have not been executed. Android Gradle/JUnit/Compose/Room/lint/APK verification remains pending on GitHub Actions.

## Non-changes

No production Kotlin behavior, Room schema/migrations, backup schema, app version, FSRS/scheduling, package/signing identity, offline-first behavior, or protected original plan was changed. Physical-device acceptance remains deferred until V3.10.


## Batch 42.28 — Matching and Ordering

- Matching: Compose scenario selects a complete but incorrect mapping, submits it, and asserts the incorrect-feedback state.
- Ordering: Compose scenario moves the initially reversed first item to the top through the accessible move-up controls, submits, and asserts the correct-order state.
- These are instrumentation test sources; Android execution is pending.
