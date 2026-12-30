#!/usr/bin/env python3
"""Batch 43.07 guard: remove redundant forced rebuild while preserving CI gates."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
collector = (ROOT / "tools/run_v39_connected_tests_and_collect.py").read_text()
checks = {
    "obsolete forced clean is removed": ":app:clean --no-build-cache" not in workflow,
    "obsolete rerun-tasks diagnostic is removed": "--rerun-tasks --info" not in workflow,
    "obsolete Kotlin DEX diagnostic step is removed": "Verify Kotlin runtime is packaged in instrumentation APK" not in workflow,
    "Android 15 connected suite remains enabled": "Run Room runtime tests on Android emulator" in workflow and ":app:connectedDebugAndroidTest" in collector,
    "connected suite still requires complete 10k and 50k benchmark evidence": "require_complete=(test_status == 0)" in collector and "[10_000, 50_000]" in collector,
    "lint gate remains": "gradle --no-daemon :app:lintDebug" in workflow,
    "JVM unit-test gate remains": "gradle --no-daemon :app:testDebugUnitTest" in workflow,
    "debug APK build and upload remain": "gradle --no-daemon :app:assembleDebug" in workflow and "StudyForge-V3.1-dev-debug-apk" in workflow,
    "signed release build remains conditional on validated signing": "gradle --no-daemon :app:assembleRelease" in workflow and "steps.signing.outputs.configured == 'true'" in workflow,
    "Gradle enhanced cache remains enabled": "gradle/actions/setup-gradle@v6" in workflow and "cache-disabled: false" not in workflow,
}
for label, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + label)
print(f"Batch 43.07 CI optimization: {sum(checks.values())}/{len(checks)}")
raise SystemExit(0 if all(checks.values()) else 1)
