# Batch 41.1 device acceptance checklist

Install the APK produced by GitHub Actions from this corrected project before running these checks. The source/static checks have passed, but the following Android runtime checks remain pending.

## Question Pack preview and import

- [ ] Select `samples/studyforge-batch41-regression-suite.sfq.json` in Backup & Import.
- [ ] Preview shows 17 questions total.
- [ ] Preview shows 10 valid, 1 duplicate, 4 invalid, 1 unsupported Image Occlusion, and 1 unsupported content block.
- [ ] Invalid numerical items report the actual unknown-variable / malformed-placeholder / malformed-equation reason, not a regex syntax error.
- [ ] Cancel and confirm that no questions were added.
- [ ] Import as Drafts and confirm the result reports 10 added and 1 duplicate skipped (the new `sfq41b-` namespace should avoid collisions with the previously imported Batch 41 test entries).
- [ ] Confirm every imported question is Draft and that existing questions/review history/settings/collections remain unchanged.
- [ ] Re-import the same pack and confirm all ten previously imported IDs are skipped as duplicates, with no overwrite.

## Numerical template

- [ ] Confirm `sfq-numerical-01` appears in Library as a Draft after import.
- [ ] Open its Numerical Template editor; inspect variables, ranges, units, constraint, equation, answer unit and tolerances.
- [ ] Confirm the seeded preview renders a prompt such as `A vehicle travels 100 km in 2 h` (the exact random values may vary) and does not duplicate units.
- [ ] Mark the reviewed template Verified and save it.
- [ ] Confirm it now appears in Numerical Practice.
- [ ] Generate more than one variant and confirm the variable values can change while the equation/answer remain consistent.
- [ ] Answer one variant correctly and one incorrectly; check unit conversion and tolerance behavior.
- [ ] Move to the next question / regenerate and confirm a new seed/variant is produced as designed.

## Multipart Study and Exam

- [ ] Study the imported Multipart card.
- [ ] Confirm both child part prompts and their individual point values appear; the parent placeholder answer `See the two marked parts.` must not be displayed as the answer.
- [ ] Reveal answers and confirm each part's own answer and explanation appears under the corresponding part.
- [ ] Confirm the normal Study review controls still work and no crash occurs when navigating away and back.
- [ ] Start an Exam containing the Multipart question; answer each part separately and verify per-part automatic grading and manual-award behavior remain intact.

## Safety and backup isolation

- [ ] Confirm a full-backup JSON is rejected by the Question Pack picker/importer.
- [ ] Confirm a Question Pack is rejected by the full-backup importer.
- [ ] Verify an existing question with a matching ID is skipped, never overwritten.
- [ ] Verify a forced database failure rolls back the whole pack (requires a controlled test/instrumentation setup; do not simulate by corrupting live user data).
- [ ] Export and restore a full backup in a safe test environment and confirm review history, scheduling, collections and settings are preserved.

## Build and accessibility gates

- [ ] GitHub Actions Android Kotlin/Compose compilation passes.
- [ ] Android lint passes.
- [ ] JUnit unit tests pass, including `QuestionPackCodecTest` and `NumericalTemplateEngineTest`.
- [ ] Room connected instrumentation tests pass.
- [ ] Debug APK builds and installs on the phone.
- [ ] TalkBack can navigate the preview, errors, multipart parts and numerical editor controls.

Do not mark Batch 41.1 or V3 acceptance complete until the relevant runtime and device boxes above are checked. The preview counts listed above are the expected fixture result after the source fix; they have not yet been observed on the corrected APK.
