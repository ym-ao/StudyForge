# Batch 41.7.4 — Derivation retry regression hardening

## Scope

Continues from Batch 41.7.3. The supplied GitHub Actions log reports a timeout in `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried` after 31/32 emulator tests passed.

## Change

Strengthened the Derivation retry UI regression so that the first payload read fails and the retry returns a real serialized `DERIVATION` content block. The test now verifies both the successful retry state and the recovered interactive Derivation content (`Derivation practice` and the expected step heading), rather than treating an empty successful payload as recovery.

No production Kotlin behavior was changed in this batch. The reported timeout is not conclusively diagnosed from the supplied log because it omits the exact source line/condition that timed out. This batch improves the regression's success criteria but does not claim to have fixed the emulator runtime failure.

## Verification

- `tools/verify_study_format_rendering.py`: 23/23 passed.
- `tools/verify_study_question_loading.py`: 19/19 passed.
- First 43 workflow Python verifiers completed and passed in the bounded sweep. The sweep exceeded the available execution window while proceeding through the remaining checks; the remaining verifiers and scalability benchmark are not claimed as passed. See `BUILD_BATCH41_7_4_STATIC_CHECKS.log`.
- Android lint, JUnit, emulator instrumentation, APK assembly and physical-device tests were not run here; Android SDK/Gradle are unavailable.
- Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.

## Next required verification

Run GitHub Actions on this ZIP. If the same test fails, capture the complete failure stack trace / XML test result so the exact timed-out `waitUntil` condition can be identified. Do not relax the timeout or mark the test passed without a real emulator run.
