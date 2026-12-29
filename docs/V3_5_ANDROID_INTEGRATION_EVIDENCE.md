# V3.5 Android integration checkpoint — evidence capture

**Purpose:** collect reproducible, run-specific evidence for the first broad Android integration checkpoint. This checklist is not an acceptance result. Fill it from the GitHub Actions run for the exact cumulative source archive after it has been committed/pushed.

## Batch 42.76 connected-test evidence — 2026-12-29

**Evidence source:** user-supplied `StudyForge-android-connected-test-reports.zip`, preserved in `evidence/StudyForge-android-connected-test-reports.zip` and inspected from the contained Android 15 JUnit XML report.

- XML report: `outputs/androidTest-results/connected/debug/TEST-emulator-5554 - 15-_app-.xml`
- XML timestamp: `2026-12-29T10:08:46`
- Device: `emulator-5554 - 15` (Android 15 / API 35)
- XML cases: **116**
- Deduplicated unique cases: **116**
- Duplicate records: **0**
- Outcomes: **116 passed, 0 failed, 0 errors, 0 skipped, 0 conflicts**
- XML parse errors: **0**
- Protected release identity: app **2.1.24 / versionCode 28**, Room schema **17**, JSON backup schema **15**; FSRS/scheduling and signing/package identity are not modified by this evidence-only batch.
- Inspector command: `python3 tools/inspect_v35_android_test_reports.py StudyForge-android-connected-test-reports.zip`
- Inspector result: `XML testcase records: 116`; `Unique test cases: 116`; `passed=116, failed=0, error=0, skipped=0, conflict=0`.

### Connected-test category breakdown

| Category | Unique cases | Outcome |
|---|---:|---|
| Room runtime / database | 44 | 44 passed |
| Compose question formats / Study | 71 | 71 passed |
| Study Log / navigation | 1 | 1 passed |
| **Total** | **116** | **116 passed** |

The report includes the required `realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase` test, advanced-payload Room reopen coverage, editor/version reopen coverage, Exam-history snapshot round-trip coverage, and `imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback`. The four Image Occlusion workspace/practice/render/submit cases all passed.

**Artifact SHA-256:** `9e4a1ffcea987e718fd3fcb21ddc7c9bd16c4c8bde930fad19ab66818b1d8954`

### Evidence boundary and remaining gates

This establishes a clean Android 15 connected-test report. The report archive alone does not identify the Git commit or prove that its source was byte-identical to the Batch 42.75 ZIP. The full GitHub Actions workflow log, workflow run URL/ID, exact commit SHA, JVM unit-test XML, lint report, APK artifacts, benchmark output, and release-signing evidence were not included with this report and are **not independently verified** here. Do not infer those gates from the connected-test pass.

The connected-test report also does not prove release signing continuity or physical-device acceptance. Signing continuity is **not evidenced** by this artifact. The conditional release-signing gate must be recorded as passed only with certificate evidence, or skipped if signing secrets were absent. V3.9 remains the later Android regression checkpoint; V3.10 remains physical-device acceptance.

**Decision:** V3.5 connected-test gate is satisfied by this report. Overall V3.5 acceptance remains conditional until the exact source commit and the remaining full-workflow gates are evidenced. No failed or missing gate is silently promoted to passed.



## 1. Source identity — required before interpreting results

- [ ] Batch/archive name:
- [ ] SHA-256 of the exact ZIP:
- [ ] Git commit SHA built by Actions:
- [ ] Confirm the commit contains the same source as the archive (record any packaging-only differences):
- [ ] Branch and workflow trigger:
- [ ] Workflow run ID, URL and UTC completion time:
- [ ] Runner OS/image and Java/Gradle versions from logs:

Do not associate an Actions screenshot or artifact with this batch unless the run's commit SHA is verified against the exact source. A successful workflow badge without the commit and artifacts is insufficient for detailed acceptance.

## 2. Static and host-JVM gates

| Gate | Required evidence | Result / counts | Artifact or log reference |
|---|---|---|---|
| CI Python verifier inventory | Inventory summary and unique command count | | |
| Migration source guards | Workflow log stage summary | | |
| Backup/restore source guards | Workflow log stage summary, including backup-file round-trip guard | | |
| Study Log source guards | Workflow log stage summary | | |
| General architecture/source guards | Workflow log stage summary | | |
| `:app:testDebugUnitTest` | JUnit XML total, passed, failed, skipped; list every failure | | |
| `:app:lintDebug` | Task result and report artifact/path | | |

Static source guards and JVM tests are separate evidence classes. Do not combine their counts.

Before manually counting XML, run the repository's deduplicating report inspector against the exact artifact ZIP:

```bash
python3 tools/inspect_v35_android_test_reports.py StudyForge-android-connected-test-reports.zip
```

It also accepts an extracted report directory. It reports unique `(classname, test name)` cases, duplicate records, mixed retry outcomes, XML parse errors and every failure/error. A mixed pass/fail duplicate is a conflict, never silently counted as a pass. Keep the original XML artifact as the authoritative evidence and record the inspector output alongside it.

## 3. Android emulator / Room / Compose gates

- [ ] Confirm `:app:compileDebugAndroidTestKotlin` completed.
- [ ] Confirm emulator boot completed (API 35 / configured AVD).
- [ ] Confirm `:app:connectedDebugAndroidTest` completed.
- [ ] Download and inspect `StudyForge-android-connected-test-reports` from this exact run.

| connected-test category | XML total | Passed | Failed | Skipped | Failure names / notes |
|---|---:|---:|---:|---:|---|
| Room runtime and migrations | | | | | |
| Backup export/import file round-trip | | | | | |
| Compose question-format interactions | | | | | |
| Study Log and navigation | | | | | |
| Exam/history/session | | | | | |
| Other connected tests | | | | | |
| **Total (deduplicated test cases)** | | | | | |

Inspect every XML file, not just the aggregate HTML summary. Record retries and duplicate test names separately; do not count retries as additional unique tests. Compare the exact test-case names with the historical 100-test / 96-pass / 4-failure baseline in the handoff. Only replace that historical baseline after the matching post-fix XML has been inspected.

Required new Room test to locate in XML:

`realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase`

Also confirm the existing advanced-payload Room reopen and editor/version/Exam-history reopen tests ran.

## 4. APK and signing gates

| Gate | Required evidence | Result / artifact |
|---|---|---|
| `:app:assembleDebug` | Successful task and uploaded debug APK | |
| `:app:assembleRelease` | Successful task and uploaded release APK, if signing is configured | |
| Signing configuration | Whether release secrets were present; if absent, record as **skipped**, not passed | |
| Signing continuity | Compare signing certificate SHA-256 with the approved prior release identity without exposing secrets | |
| Package/version continuity | Package ID, versionName 2.1.24 and versionCode 28 | |

The workflow intentionally skips signed release assembly when the signing keystore secrets are absent. That skip is not a signed-release pass. Do not change or regenerate the protected signing identity to make the gate green.

## 5. Scalability evidence

- [ ] Record the 10k and 50k host benchmark outputs from the workflow.
- [ ] Label these results as host SQLite measurements, not Android Room/device performance.
- [ ] Record the benchmark seed, repetitions, medians/tail values and output artifact.
- [ ] Android Room/device performance remains a separate V3.9 measurement unless the run explicitly includes a valid Android benchmark.

## 6. Decision and unresolved items

- [ ] Every failure is listed with test/task name, root cause, and disposition.
- [ ] No failed/skipped test is silently treated as passed.
- [ ] Migration, backup/restore, review/Exam history and Study Log integrity have no unexplained failure.
- [ ] All mandatory V3.5 gates have evidence or are explicitly marked pending/blocked.
- [ ] V3.5 acceptance decision and reviewer/date:

**Do not declare V3.5 accepted** while a required gate is missing, while a connected-test XML failure is unexplained, or while the exact source commit is unverified. Continue to defer physical-device acceptance until V3.10.
