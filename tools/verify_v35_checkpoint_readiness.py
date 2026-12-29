#!/usr/bin/env python3
"""Guard the V3.5 Android integration checkpoint and its evidence requirements."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
runner_helper = (ROOT / "tools/run_v39_connected_tests_and_collect.py").read_text()
status = (ROOT / "BUILD_STATUS.md").read_text()
strategy = (ROOT / "TESTING_STRATEGY.md").read_text()
tooling = (ROOT / "TOOLING.md").read_text()
benchmark = (ROOT / "tools/benchmark_v3_scalability.py").read_text()
handoff = (ROOT / "HANDOFF_FOR_NEW_CHAT.md").read_text()
checks: list[tuple[str, bool]] = []

def check(label: str, condition: bool) -> None:
    checks.append((label, bool(condition)))

# The milestone must exercise the complete Android pipeline, not just static checks.
for label, command in [
    ("Android lint", "gradle --no-daemon :app:lintDebug"),
    ("complete JVM unit suite", "gradle --no-daemon :app:testDebugUnitTest"),
    ("Room/Compose connected instrumentation", ":app:connectedDebugAndroidTest"),
    ("debug APK assembly", "gradle --no-daemon :app:assembleDebug"),
    ("release APK assembly", "gradle --no-daemon :app:assembleRelease"),
]:
    check(f"CI contains {label} gate", command in (runner_helper if label == "Room/Compose connected instrumentation" else workflow))

check("10k and 50k benchmark sizes are defaulted", "default=[10_000, 50_000]" in benchmark)
check("benchmark explicitly disclaims Android/device certification", "not Android Room/device measurements" in benchmark)
check("CI executes scalability benchmark", "python3 tools/benchmark_v3_scalability.py" in workflow)
check("CI uploads connected-test reports", "StudyForge-android-connected-test-reports" in workflow)
check("V3.5 run-specific evidence capture checklist exists", (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").is_file())
evidence = (ROOT / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text()
check("evidence checklist requires exact ZIP hash, commit SHA and workflow run", all(term in evidence for term in ("SHA-256 of the exact ZIP", "Git commit SHA built by Actions", "Workflow run ID, URL")))
check("evidence checklist separates JVM and connected-test XML counts", "`:app:testDebugUnitTest`" in evidence and "connected-test category" in evidence and "XML total" in evidence)
check("evidence checklist names real backup-file round-trip test", "realJsonBackupFileRoundTripRestoresAdvancedPayloadsAndHistoryIntoCleanDatabase" in evidence)
check("evidence checklist treats absent signing secrets as skipped, not passed", "not a signed-release pass" in evidence)
check("evidence checklist preserves historical connected-test baseline pending exact XML", "100-test / 96-pass / 4-failure baseline" in evidence)
check("evidence checklist keeps physical-device acceptance at V3.10", "until V3.10" in evidence)
check("CI uploads APK artifacts", "StudyForge-V3.1-dev-debug-apk" in workflow and "StudyForge-V3.1-dev-signed-apk" in workflow)
check("V3.5 is named as the first broad Android checkpoint", "V3.5" in status and "V3.5" in strategy)
check("toolchain bootstrap must inspect and verify actual tools", "Verify JDK 17" in tooling and "actual version outputs" in tooling)
check("phone testing remains deferred until V3.10", "V3.10" in handoff and "Do not ask the user for intermediate phone testing" in handoff)
check("V3.9 remains a distinct later regression checkpoint", "V3.9" in handoff)
check("V3.5 gates require actual CI evidence", all(term in status for term in ["full Android CI workflow", "Room instrumentation", "10k/50k", "CI run/commit/artifacts"]))

for label, ok in checks:
    print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"RESULT: {sum(ok for _, ok in checks)}/{len(checks)} checks passed")
sys.exit(0 if all(ok for _, ok in checks) else 1)
