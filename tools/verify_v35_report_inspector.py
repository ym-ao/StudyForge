#!/usr/bin/env python3
"""Guard the V3.5 connected-test report inspection utility and documentation."""
from pathlib import Path
import sys
root = Path(__file__).resolve().parents[1]
script = (root / "tools/inspect_v35_android_test_reports.py").read_text()
workflow = (root / ".github/workflows/android-apk.yml").read_text()
evidence = (root / "docs/V3_5_ANDROID_INTEGRATION_EVIDENCE.md").read_text()
checks = [
    ("report inspector accepts CI ZIP artifacts", "zipfile.is_zipfile(path)" in script),
    ("report inspector accepts extracted report directories", "path.is_dir()" in script),
    ("report inspector parses JUnit testcase records", "local(node.tag) != \"testcase\"" in script),
    ("report inspector deduplicates stable classname/name identities", "grouped[key].append" in script and "Duplicate testcase records" in script),
    ("conflicting retry outcomes are not counted as passes", "counts[\"conflict\"] += 1" in script and "mixed outcomes remain conflicts" in script),
    ("failures and errors are printed with test identity", "FAILURE [{outcome}]" in script),
    ("CI executes the report-inspector source guard", "python3 tools/verify_v35_report_inspector.py" in workflow),
    ("evidence checklist documents report-inspector invocation", "inspect_v35_android_test_reports.py" in evidence),
]
for label, ok in checks: print(f"{'PASS' if ok else 'FAIL'}: {label}")
print(f"RESULT: {sum(ok for _, ok in checks)}/{len(checks)} checks passed")
sys.exit(0 if all(ok for _, ok in checks) else 1)
