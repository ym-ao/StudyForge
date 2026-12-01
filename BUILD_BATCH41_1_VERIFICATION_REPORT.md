# V3.2 Batch 41.1 verification report

Date: 2026-12-01

## User-reported defects addressed

1. **Valid numerical question was rejected.** The Batch 41 regex literals escaped `{` but not `}`, so Java's regular-expression parser rejected the pattern before placeholder validation/substitution could run. Both sites now escape both braces. A unit-test regression asserts that generated prompt and explanation text have every declared placeholder substituted.
2. **Multipart Study card showed its parent placeholder answer.** Normal Study previously did not hydrate `question_parts`; only Exam did. Study now loads ordered part rows and shows each part prompt and points, then each answer and explanation when the learner reveals the card.
3. **No numerical practice item appeared.** The valid numerical fixture was being rejected. After that is fixed, imported numerical templates still remain `DRAFT` by design; Numerical Practice only lists locally `VERIFIED` templates. The app now explains how to review and mark an imported template Verified before practice. It does not silently trust a source-pack Verified flag.

## Changes

- `app/src/main/java/com/studyforge/app/data/QuestionPackCodec.kt`
- `app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt`
- `app/src/main/java/com/studyforge/app/ui/StudyScreens.kt`
- `app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt`
- `app/src/main/java/com/studyforge/app/ui/NumericalPracticeScreen.kt`
- `app/src/main/java/com/studyforge/app/ui/NumericalTemplateEditor.kt`
- `app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt`
- `app/src/test/java/com/studyforge/app/data/QuestionPackCodecTest.kt`
- `tools/verify_question_pack.py`, `tools/verify_v31_study_mcq_flow.py`, `tools/verify_v32_study_feedback_accessibility.py`
- `samples/studyforge-numerical-question-pack.sfq.json`
- New `samples/studyforge-batch41-regression-suite.sfq.json` (17 entries)
- `HANDOFF_FOR_NEW_CHAT.md`, `CHANGELOG.md`, `BUILD_STATUS.md`, `IMPLEMENTATION_STATUS.md`

## Checks actually performed

- Android workflow Python source verifiers: **75/75 passed** in bounded runs, excluding the dedicated scalability benchmark command.
- Dedicated Question Pack verifier: **27/27 passed**.
- Standalone Kotlin compile/run of production `NumericalTemplateEngine.kt`: passed. It generated 50 km/h from 100 km / 2 h and substituted prompt/explanation placeholders without duplicated units.
- Host Python SQLite scalability benchmark: passed at 10,000 and 50,000 synthetic rows. This is not Android Room/device performance evidence.
- `python3 -m compileall -q tools`: passed.
- Full static detail: `BUILD_BATCH41_1_STATIC_CHECKS.log`; synthetic host SQLite benchmark detail: `BUILD_BATCH41_1_BENCHMARK.log`.
- Protected original plan SHA-256: matches expected value.
- Archive integrity and final ZIP SHA-256 are recorded in the delivery message and `SHA256SUMS.txt` covers project files.

## Not run

- `:app:compileDebugKotlin`, `:app:lintDebug`, `:app:testDebugUnitTest`, `:app:connectedDebugAndroidTest`, APK assembly.
- Full Android runtime execution of `QuestionPackCodec.preview` / Room import transaction.
- Emulator, device import, multipart Study UI verification, Numerical Practice regeneration after local verification, TalkBack.

Reason: no Gradle executable, no Gradle wrapper, no Android SDK/ADB are present; JDK 21 only. Do not infer Android compilation or JUnit success from static checks or the standalone pure-Kotlin engine smoke.

## Expected device regression result

For `samples/studyforge-batch41-regression-suite.sfq.json`: 17 entries; fresh `sfq41b-` IDs; 10 intended-valid; 1 deliberate in-pack duplicate; 4 invalid; 1 unsupported Image Occlusion; 1 unsupported content block. This is the fixture's expected classification after the regex fix, not yet an observed post-fix Android result.

After import, all questions are Draft. The numerical template must be reviewed and marked Verified in its editor before appearing in Numerical Practice. In normal Study, a Multipart card should show both part prompts and, after reveal, both part answers and explanations. Exam should continue to grade each part separately.

## Protected invariants

- app version 2.1.24 / versionCode 28
- Room schema 16 / backup schema 15
- package identity, signing identity, migrations and FSRS/scheduling unchanged
- original `StudyForge_Plan.txt` unchanged (SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`)
- V4 remains planning-only

V3 acceptance remains open.
