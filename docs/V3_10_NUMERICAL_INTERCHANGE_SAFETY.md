# V3.10 — Numerical interchange safety (Batch 43.01)

## Confirmed issue
The CSV/Anki interchange row model stores flat fields only. It has no content-block payload for a numerical template. Before this batch, CSV preview admitted `Numerical` rows and both CSV and Anki TSV exports included Numerical questions, so a round-trip could lose the executable template.

## Correction
- CSV preview rejects Numerical rows with a message directing users to `.sfq.json` or full JSON backup.
- CSV export omits Numerical questions.
- Anki TSV export omits Numerical questions.
- Added JVM regression tests for preview rejection and both export omissions.

## Supported testing pack
`testdata/V3_10_All_Question_Formats_5_Numerical.sfq.json` contains 14 questions:
- 5 Numerical questions, each with one versioned `numerical_template` content block.
- 1 each: Flashcard, MCQ, True/False, Multi-select, Matching, Ordering, Cloze, Derivation and Multipart.
- Image Occlusion is excluded because Question Pack v1 does not support it.

## Verification boundary
The ZIP contains source changes and JVM regression tests. This batch has not been compiled or executed by Gradle/Android locally. Run CI against the exact ZIP and inspect the matching JVM and connected-test reports before claiming runtime success.

- Corrected CSV boundary fixture: `testdata/V3_10_CSV_Validation_Limits.csv` includes exactly 100,000 and 100,001 character prompt cases plus a Numerical row that must now be rejected.
