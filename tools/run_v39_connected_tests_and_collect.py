#!/usr/bin/env python3
"""Run V3.9 connected tests and safely collect/validate the Room benchmark JSON."""
from __future__ import annotations

import json
import os
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
REPORT_RELATIVE = Path("files/v39-android-room-performance.json")


def validate_report(payload: object, require_complete: bool) -> tuple[bool, str]:
    if not isinstance(payload, dict):
        return False, "top-level JSON value is not an object"
    datasets = payload.get("datasets")
    if not isinstance(datasets, list) or not datasets:
        return False, "datasets is missing or empty"
    sizes: list[int] = []
    for item in datasets:
        if not isinstance(item, dict):
            return False, "dataset entry is not an object"
        rows = item.get("rows")
        if not isinstance(rows, int):
            return False, "dataset row count is missing or not an integer"
        sizes.append(rows)
        export = item.get("export")
        if not isinstance(export, dict):
            return False, f"{rows}-row dataset has no export evidence"
        if export.get("rows_exported") != rows or export.get("unique_ids") != rows:
            return False, f"{rows}-row dataset export is not exact-once"
        measurements = item.get("measurements")
        if not isinstance(measurements, dict) or not measurements:
            return False, f"{rows}-row dataset has no query measurements"
        for label, measurement in measurements.items():
            if not isinstance(measurement, dict):
                return False, f"measurement {label} is not an object"
            if not isinstance(measurement.get("median_ms"), (int, float)):
                return False, f"measurement {label} has no median_ms"
            if not isinstance(measurement.get("p95_ms"), (int, float)):
                return False, f"measurement {label} has no p95_ms"
    if require_complete and sorted(sizes) != [10_000, 50_000]:
        return False, f"expected 10k and 50k datasets, found {sorted(sizes)}"
    return True, f"validated dataset sizes: {sorted(sizes)}"


def main() -> int:
    print("V3.9: running Android 15 connected instrumentation suite", flush=True)
    test = subprocess.run(
        ["gradle", "--no-daemon", ":app:connectedDebugAndroidTest"],
        cwd=ROOT,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        errors="replace",
        check=False,
    )
    test_status = test.returncode
    gradle_output = test.stdout or ""
    # Keep the complete Gradle/instrumentation output in the Actions log while
    # also retaining it for marker-based collection before app uninstall.
    print(gradle_output, end="", flush=True)

    runner_temp = Path(os.environ.get("RUNNER_TEMP", "/tmp"))
    output_dir = runner_temp / "studyforge-v39-benchmarks"
    output_dir.mkdir(parents=True, exist_ok=True)
    report_path = output_dir / "android-room-performance.json"

    marker = "V39_ANDROID_ROOM_PERFORMANCE_JSON="
    marker_lines = [line.split(marker, 1)[1].strip() for line in gradle_output.splitlines() if marker in line]
    if not marker_lines:
        # Instrumentation stdout is not consistently forwarded by every AGP/
        # emulator combination. Logcat survives test-APK uninstall and is the
        # second collection channel for the same single-line payload.
        logcat = subprocess.run(
            ["adb", "logcat", "-d", "-s", "StudyForgeV39:I"],
            cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.PIPE, check=False,
        )
        logcat_text = logcat.stdout.decode("utf-8", errors="replace")
        marker_lines = [line.split(marker, 1)[1].strip() for line in logcat_text.splitlines() if marker in line]
        if marker_lines:
            print("PASS: Android Room benchmark marker recovered from retained emulator logcat")
    if marker_lines:
        try:
            payload = json.loads(marker_lines[-1])
            valid, message = validate_report(payload, require_complete=(test_status == 0))
            if not valid:
                raise ValueError(message)
            report_path.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")
            print(f"PASS: Android Room benchmark JSON captured from instrumentation output at {report_path}")
            print(f"PASS: {message}")
            if test_status != 0:
                print(f"FAIL: connected-test Gradle task exited {test_status}; captured report is diagnostic only")
                return test_status
            print("PASS: V3.9 connected tests and Room benchmark evidence collection completed")
            return 0
        except (json.JSONDecodeError, ValueError) as exc:
            print(f"FAIL: instrumentation JSON marker was invalid: {exc}", file=sys.stderr)

    print("V3.9: no instrumentation JSON marker found; trying app-private file fallback", flush=True)
    # The report is deliberately written through InstrumentationRegistry.context,
    # so it lives in the test APK sandbox rather than the target app sandbox.
    # AGP/connected-test cleanup can remove the target app after the suite.
    package = "com.studyforge.app.test"
    home = subprocess.run(
        ["adb", "exec-out", "run-as", package, "pwd"],
        cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.PIPE, check=False,
    )
    report_status = 0
    if home.returncode != 0:
        installed = subprocess.run(
            ["adb", "shell", "pm", "list", "packages", "-3"],
            cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.PIPE, check=False,
        )
        print(
            "FAIL: cannot resolve instrumentation sandbox with run-as for "
            f"{package!r}: "
            + home.stderr.decode("utf-8", errors="replace")[-2000:]
            + "\nInstalled third-party packages: "
            + installed.stdout.decode("utf-8", errors="replace")[-4000:],
            file=sys.stderr,
        )
        report_status = 1
        pulled = None
    else:
        app_data_dir = home.stdout.decode("utf-8", errors="strict").strip()
        if not app_data_dir.startswith("/"):
            print(
                "FAIL: run-as returned an invalid app data directory: "
                + repr(app_data_dir),
                file=sys.stderr,
            )
            report_status = 1
            pulled = None
        else:
            # Use the absolute path reported by run-as rather than assuming its
            # working directory. This avoids silently reading a different or
            # empty relative path on emulator-runner shell variants.
            absolute_report = str(Path(app_data_dir) / REPORT_RELATIVE)
            metadata = subprocess.run(
                ["adb", "exec-out", "run-as", package, "ls", "-l", absolute_report],
                cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.PIPE, check=False,
            )
            print(
                "V3.9 report file metadata: "
                + metadata.stdout.decode("utf-8", errors="replace").strip(),
                flush=True,
            )
            pulled = subprocess.run(
                ["adb", "exec-out", "run-as", package, "cat", absolute_report],
                cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.PIPE, check=False,
            )
            if metadata.returncode != 0 or pulled.returncode != 0 or not pulled.stdout.strip():
                print(
                    "FAIL: Android Room report could not be read "
                    f"(ls={metadata.returncode}, cat={pulled.returncode}, "
                    f"bytes={len(pulled.stdout)}): "
                    + pulled.stderr.decode("utf-8", errors="replace")[-2000:],
                    file=sys.stderr,
                )
                report_status = 1
            else:
                try:
                    raw = pulled.stdout.decode("utf-8-sig").strip()
                    payload = json.loads(raw)
                    valid, message = validate_report(payload, require_complete=(test_status == 0))
                    if not valid:
                        raise ValueError(message)
                    report_path.write_text(json.dumps(payload, indent=2) + "\\n", encoding="utf-8")
                    print(f"PASS: Android Room benchmark JSON saved to {report_path}")
                    print(f"PASS: {message}")
                except (UnicodeDecodeError, json.JSONDecodeError, ValueError) as exc:
                    prefix = pulled.stdout[:160].decode("utf-8", errors="backslashreplace")
                    print(
                        "FAIL: Android Room benchmark report validation failed: "
                        f"{exc}; bytes={len(pulled.stdout)}; prefix={prefix!r}",
                        file=sys.stderr,
                    )
                    report_status = 1

    if test_status != 0:
        print(f"FAIL: connected-test Gradle task exited {test_status}; report collection status={report_status}")
        return test_status
    if report_status != 0:
        return report_status
    print("PASS: V3.9 connected tests and Room benchmark evidence collection completed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
