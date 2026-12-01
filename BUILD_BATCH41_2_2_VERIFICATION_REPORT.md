# Batch 41.2.2 — Verification report

## Scope

Correct CI source-contract checks to reflect the already-implemented registry-backed Exam question routing in Batch 41.2. This batch intentionally does not change production application behavior.

## Findings from the supplied CI failure

The user-provided log showed `tools/verify_v32_matching_ordering.py` at 26/27. Its failing assertion searched for the literal sequence `'Matching', 'Ordering'` inside `StudyDatabase.kt`.

Inspection of the actual source confirmed the intended typed registry path:

1. `QuestionFormatRegistry` declares Matching and Ordering as Exam-supported.
2. `QuestionRepository.createStudyQueueSnapshot(StudyQueueQuery, now)` passes `QuestionFormatRegistry.examSupportedTypes()` to `StudyDao.snapshotStudyQueueIds`.
3. `StudyDao.snapshotStudyQueueIds` uses `lower(q.type) IN (:examSupportedTypes)` for Exam eligibility, while standard Review uses its separate `standardReviewTypes` allow-list.

The old assertion was tied to the pre-registry architecture. No production routing defect was found.

## Proactive verifier audit

The adjacent `tools/verify_v32_image_occlusion.py` contained the same stale expectation, checking for a literal `'Image Occlusion'` in `StudyDatabase.kt`. Its assertion was updated as well, to check the registered Image Occlusion definition, its `examSupported = true` and `questionPackV1 = false` flags, repository propagation of the Exam allow-list, and DAO use of the parameterized SQL predicate.

## Files changed

- `tools/verify_v32_matching_ordering.py` — now validates Matching/Ordering registry declarations, repository handoff and parameterized Exam SQL.
- `tools/verify_v32_image_occlusion.py` — now validates Image Occlusion registry declaration/exclusion and the same Exam routing chain.
- `CHANGELOG.md`
- `DEVELOPMENT_LOG.md`
- `BUILD_STATUS.md`
- `HANDOFF_FOR_NEW_CHAT.md`
- `BUILD_BATCH41_2_2_CI_VERIFIER_SWEEP.log`
- `BUILD_BATCH41_2_2_REMAINING_VERIFIERS.log`
- `BUILD_BATCH41_2_2_VERIFICATION_REPORT.md`
- `SHA256SUMS.txt`

No production Kotlin, SQL, tests, Gradle files, app metadata or database schema were changed.

## Verification actually run

| Check | Result |
|---|---:|
| Matching/Ordering focused verifier | 27/27 passed |
| Image Occlusion focused verifier | 31/31 passed |
| Android workflow Python verifier commands | 77/77 passed |
| Workflow scalability benchmark command | Passed (included in the 77) |
| `python3 -m compileall -q tools` | Passed |
| ZIP integrity | Passed after packaging |
| SHA-256 manifest verification | Passed after packaging |

All 77 Python commands named in `.github/workflows/android-apk.yml` were executed. The run was divided into batches due to the local command time limit: the first 48 commands completed successfully; the updated Matching/Ordering verifier was run separately and passed; the remaining 28 commands completed successfully. There were no failing Python workflow commands.

## Not run / cannot claim

- Android Kotlin/Compose compilation or `:app:assembleDebug`.
- Android lint.
- JUnit / `:app:testDebugUnitTest`.
- Room instrumentation / `:app:connectedDebugAndroidTest`.
- APK installation or physical-device/TalkBack testing.

The local environment has no `gradle` executable, no executable `./gradlew`, and no Android SDK/ADB. GitHub Actions must still verify the actual Android gates. Passing static verifiers does not prove Kotlin compilation or runtime behavior.

## Protected invariants rechecked

- App version `2.1.24`, version code `28`.
- Room schema `16`.
- Backup schema `15`.
- Original `StudyForge_Plan.txt` SHA-256: `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
- No production behavior, migration, FSRS/scheduling, package/signing identity or V4 scope changed. V4 remains planning-only.

## Conclusion

The two identified CI failures were stale source-verifier assumptions about hard-coded SQL type names after adoption of the central typed registry. Both verifiers now test the actual registry -> repository -> SQL contract. All 77 workflow Python checks pass locally. The project is ready for another GitHub Actions run, but Batch 41.2 is not Android-build/device-accepted until that run and device testing succeed.
