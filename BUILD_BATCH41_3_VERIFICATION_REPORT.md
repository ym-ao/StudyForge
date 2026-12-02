# Batch 41.3 verification report — Numerical template lifecycle fix

Date: 2026-12-03
Baseline: user-uploaded `StudyForge-V3.2-Batch-41.2.3-AndroidTest-Compile-Fix.zip`

## Results

| Check | Result | Scope |
|---|---:|---|
| Workflow Python verifiers | **77/77 passed** | All Python verifier commands in `.github/workflows/android-apk.yml`; excludes the separate scalability benchmark |
| Numerical template lifecycle source verifier | **15/15 passed** | Legacy kind normalization, Library editor/save, review tap route, verified Exam eligibility, coherent attempt seed and regression coverage |
| Study/Exam MCQ-flow source verifier | **11/11 passed** | Updated to enforce stable retried Exam-attempt generation |
| Python compileall | **Passed** | `python3 -m compileall -q tools` |
| Standalone Kotlin smoke | **Passed** | Actual numerical engine + attempt rules compiled and executed; constraint retries, deterministic attempt, shared prompt/MCQ/answer seed, 150 m / 10 s = 15 m/s and unit-aware grading |
| Scalability benchmark | **Not run** | `tools/benchmark_v3_scalability.py` intentionally excluded from this batch's 77-script sweep |
| Android Gradle/Compose build and lint | **Not run locally** | Gradle executable/wrapper and Android SDK/ADB unavailable |
| Kotlin JUnit and Room instrumentation | **Not run locally** | Requires Android Gradle environment / emulator |
| APK assembly and physical-device acceptance | **Pending** | Must be confirmed by GitHub Actions and user device testing |

The standalone Kotlin smoke used lightweight stubs only for the Room entity / JSON codec boundary; the production `NumericalTemplateEngine.kt` and `NumericalTemplateAttemptRules.kt` sources were compiled and run directly. This does not substitute for the added JUnit or Room tests.

## Files changed

- `.github/workflows/android-apk.yml` retains the lifecycle verifier in the workflow.
- Numerical data path: `NumericalTemplateCodec.kt`, `QuestionAuthoringRules.kt`, `QuestionRepository.kt`, `QuestionPackCodec.kt`, `NumericalTemplateAttemptRules.kt`.
- UI path: `NumericalPracticeScreen.kt`, `StudyScreens.kt`, `StudyForgeApp.kt`.
- Regression coverage: `NumericalTemplateEngineTest.kt`, `QuestionPackCodecTest.kt`, `StudyDatabaseRuntimeTest.kt`.
- CI contract checks: `verify_v32_numerical_template_lifecycle.py` and refreshed `verify_v31_study_mcq_flow.py`.

## User-reported defects addressed

Draft cards now open the numerical editor. Legacy uppercase `NUMERICAL_TEMPLATE` blocks decode correctly, so Verified items remain discoverable in Numerical Practice after Library saves. Exam filters to Verified/decodable/generatable numerical templates and uses one deterministic attempt for substitutions, choices and grading. Constraint-rejected values are retried, and numeric entry is retained as a fallback when MCQ labels cannot be generated.

## Protected values

- App: `2.1.24`, version code `28`.
- Room schema: `16`; backup schema: `15`.
- Original `StudyForge_Plan.txt` SHA-256 unchanged: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- No migration, FSRS/scheduling, package/signing identity or V4-scope changes.

## Acceptance blocker

Do not mark this batch or V3 complete until GitHub Actions confirms Android compilation, lint, JUnit, Room instrumentation and APK build, and the built APK is tested on-device against the import → Draft review → Library verification → Numerical Practice → Exam path.


## Batch 41.3.1 CI follow-up
- Fixed missing imports for `androidx.compose.ui.semantics.role` and `androidx.compose.ui.semantics.contentDescription` in `NumericalPracticeScreen.kt`.
- Static source check: both imports exist; the Draft card retains its click handler and semantics assignments.
- Android `compileDebugKotlin`, lint, JUnit, and Room instrumentation are not run in this environment and remain pending GitHub Actions.
