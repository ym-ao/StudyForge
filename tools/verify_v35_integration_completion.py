from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
evidence = (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text()
handoff = (ROOT / "HANDOFF_FOR_NEW_CHAT.md").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
delivery = (ROOT / "VERSION_3_DELIVERY_PLAN.md").read_text()
checks = []

def check(label, condition):
    checks.append((label, bool(condition)))

check("V3.5 evidence records the supplied Android 15 connected-test report", "2026-12-29T10:08:46" in evidence and "StudyForge-android-connected-test-reports.zip" in evidence)
check("connected-test evidence records 116 unique passing cases", "Deduplicated unique cases" in evidence and "116 passed" in evidence)
check("connected-test evidence records zero failures, errors, skips and conflicts", "failed=0" in evidence and "error=0" in evidence and "skipped=0" in evidence and "conflict=0" in evidence)
check("Room runtime and backup round-trip coverage is recorded", "realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase" in evidence)
check("Image Occlusion submission and per-region feedback are recorded", "imageOcclusionPracticeSubmitsLabelsAndShowsPerRegionFeedback" in evidence)
check("full Batch 42.76 Actions log and run ID are recorded", "52509671994" in evidence and "evidence/V3_5_workflow_52509671994_summary.md" in evidence)
check("signed APK build is separated from certificate continuity", "signed release APK build/upload succeeded" in evidence and "fingerprint continuity" in evidence)
check("V3.9 and V3.10 remain separate checkpoints", "V3.9" in evidence and "V3.10" in evidence)
check("protected app, Room and backup versions are explicit", "2.1.24 / versionCode 28" in evidence and "Room schema **17**" in evidence and "JSON backup schema **15**" in evidence)
check("CI runs this V3.5 completion source guard", "python3 tools/verify_v35_integration_completion.py" in workflow)
check("handoff preserves Batch 42.76 as prior V3.5 evidence and delivery history", "Batch 42.76" in handoff and "Batch 42.76" in evidence and "Batch 42.78" in handoff and "## V3.2 Batch 42.79" in delivery)
check("V3.5 evidence retains exact-source and signing-continuity caveats", "Overall V3.5 acceptance remains conditional" in evidence)

for label, passed in checks:
    print(("PASS" if passed else "FAIL") + ": " + label)
print(f"RESULT: {sum(p for _, p in checks)}/{len(checks)} checks passed")
raise SystemExit(0 if all(p for _, p in checks) else 1)
