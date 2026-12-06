# Batch 41.7.4 verification report

## CI failure addressed

The supplied GitHub Actions log shows one failure in the 32-test `:app:connectedDebugAndroidTest` run: `StudyQuestionFormatRenderingTest.failedRequiredDerivationContentCanBeRetried` timed out waiting for a Compose condition after 10 seconds. The remaining tests completed without a reported failure.

## Implementation

The required-content path was inspected and retained: Derivation, Image Occlusion and Numerical still show an explicit Retry action after a failed rich-content load. Optional rich-content failures for ordinary question formats remain non-blocking.

To make the failing Compose path directly observable and prove full recovery:

- Added stable test tags for the required-content error and Retry button.
- Changed the Derivation regression test to wait for the tagged Retry action rather than relying only on button text semantics.
- Made the retry callback return a valid serialized Derivation block on its second invocation.
- Asserted that the error/retry state disappears and the interactive Derivation practice step renders.
- Extended the focused renderer verifier with those regression requirements.

## UI audit

The source review confirms the Batch 41.5 overlay navigation and full-width workspace are still present. There is no permanent left rail or bottom bar. The global app menu floats at the top-right; Study-specific options remain in a separate top-left overlay menu. The question workspace remains a one-card vertical scroll with top reset on question change. Physical-device visual validation remains outstanding.

## Host/source verification

- All 79 non-benchmark Python commands from `.github/workflows/android-apk.yml` passed in four bounded groups.
- `verify_study_format_rendering.py`: 25/25.
- `verify_study_question_loading.py`: 19/19.
- `verify_study_ui_performance.py`: passed.
- `verify_navigation_layout.py`: passed.
- `verify_v32_derivation_practice.py`: 21/21.
- `verify_v32_derivation_integrity.py`: 11/11.
- `verify_v32_derivation_editor.py`: 15/15.
- `python3 -m compileall -q tools`: passed.
- Original `StudyForge_Plan.txt` hash verified unchanged.

The 10k/50k scalability benchmark was not repeated because no database or performance-sensitive code changed in this batch.

## Android/runtime status

No Gradle executable/wrapper or Android SDK/ADB is available in this environment. Therefore Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, the connected Compose tests, APK assembly and physical-device tests were not run. The user-reported timeout remains pending confirmation from a fresh GitHub Actions run on this batch.

## Invariants

App version `2.1.24` / version code `28`, Room schema `16`, backup schema `15`, migrations, FSRS/scheduling, package/signing identity, offline-first behavior and the accepted overlay-navigation layout are unchanged. V4 remains planning-only. Original `StudyForge_Plan.txt` SHA-256 remains `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
