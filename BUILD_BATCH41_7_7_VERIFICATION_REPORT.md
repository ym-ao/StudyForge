# Batch 41.7.7 verification report — Study loading and in-place retry UI

Date: 2026-12-07  
Baseline: user-provided `StudyForge-V3.2-Batch-41.7.6-Derivation-Retry-Test-Fix.zip`  
Bug evidence: user-provided `logs_128975196812.zip`

## Results

| Check | Result | Scope |
|---|---:|---|
| Study format renderer verifier | **32/32 passed** | Static/source-contract checks, including all registered renderer cases and gated Derivation + Multipart retry coverage |
| Study question loading verifier | **23/23 passed** | Static/source-contract checks for bounded loading, cache generation, retries, and parent-card visibility |
| Python compileall | **Passed** | `python3 -m compileall -q tools` |
| Android instrumentation Kotlin compile | **Not run** | No local Gradle executable/wrapper or Android SDK/ADB |
| Android connected tests / Room runtime tests | **Not run** | Requires GitHub Actions / Android emulator |
| APK assembly | **Not run** | Requires Android toolchain |

Full focused command output: `BUILD_BATCH41_7_7_STATIC_CHECKS.log`.

## Diagnosis of the user's latest log

The log archive identifies a test-source compile error at `StudyQuestionFormatRenderingTest.kt:137:73`: `Unresolved reference 'assertDoesNotExist'`. The call was being made on an `onAllNodesWithText` collection, not a single-node interaction. The test now uses `fetchSemanticsNodes().isEmpty()` for the collection. This failure happened during `:app:compileDebugAndroidTestKotlin`, before the connected tests could start; it was not the same as the earlier Compose runtime timeout.

## Implementation summary

Batch 41.7.6 only made the Derivation test loader deterministic. Batch 41.7.7 is the first batch in this retry sequence that changes production Study UI behavior:

- The question card and parent prompt remain visible during supplemental loading/retry.
- A compact status/progress indicator is rendered inside the relevant supplemental-content area rather than replacing the card.
- Derivation, Image Occlusion and Multipart have explicit loading labels; failure shows `Retry details` / `Retry parts`.
- Retry clears only the failed payload source, preserving any healthy cache and the active question/session.
- Empty/malformed required Derivation payloads and invalid/missing Image Occlusion image data are surfaced as recoverable errors.
- Gated Compose test fixtures prove the question remains present during active Derivation and Multipart retry, then assert the content appears after completion.

The previous 8-second per-payload bounded reads, query concurrency, Multipart-first payload commit, cancellation behavior, and Batch 41.7.5 CI artifact upload are retained.

## Environment limitation

The Android toolchain bootstrap was attempted. The setup stopped at `apt-get update` because the configured Debian package repositories timed out, so Gradle/JDK 17/Android SDK/ADB could not be installed. Therefore no claim is made that Kotlin/Compose compilation, emulator tests or APK assembly passed. GitHub Actions is the required next gate.

## Protected invariants

App 2.1.24 / versionCode 28, Room schema 16, backup schema 15, migrations, FSRS/scheduling, signing/package identity, offline-first behavior, approved overlay navigation and original project plan SHA remain unchanged. V4 remains planning-only.
