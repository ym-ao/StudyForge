# V3.2 Batch 42.26 — Derivation interaction acceptance

**Baseline:** Batch 42.25 cumulative source (2026-12-13).
**Scope:** Close a source-level acceptance gap in the interactive Derivation learner flow. This batch adds a real Compose instrumentation test; it does not claim that the Android test has executed.

## Gap found

The existing Compose test `derivationRendersInteractiveSteps` proved that a Derivation block reached the Study renderer and displayed the practice entry point. The dedicated Kotlin/JVM tests covered parsing, serialization, validation and textual answer matching. However, no Compose instrumentation test drove the learner through the interactive controls.

## Change

Added `derivationPracticeChecksAnswersRevealsHintsAndCompletesEveryStep` to `StudyQuestionFormatRenderingTest`.

The test exercises a two-step derivation and asserts:

1. Initial step/progress display and disabled forward navigation.
2. Hint reveal and hide behavior.
3. Correct answer checking and progression to the next step.
4. Incorrect answer feedback on the second step.
5. Expected-equation reveal and final completion state.

Extended the existing CI-wired `verify_v32_derivation_practice.py` source verifier to require this Compose acceptance scenario and its key assertions. No new workflow command was added.

## Verification performed in this environment

- Derivation practice source verifier: **22/22**.
- Derivation editor source verifier: **15/15**.
- Derivation integrity source verifier: **12/12**.
- Derivation payload integrity source verifier: **10/10**.
- Question-format routing source verifier: **15/15**.
- Format lifecycle canonicalization source verifier: **30/30**.
- Python `compileall`: passed.

These are static/source checks. Android Gradle compilation, JVM execution, Compose instrumentation execution, Room runtime tests, lint, and APK builds were not run in this environment. The new Compose test must be confirmed by the next successful GitHub Actions connected-test report.

## Non-changes

No production Kotlin behavior, Room schema/migrations, JSON backup schema, app version, FSRS/scheduling, package/signing identity, or protected original plan was changed. Physical-device acceptance remains deferred until V3.10.
