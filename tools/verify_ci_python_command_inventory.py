#!/usr/bin/env python3
"""Ensure every Python verifier invoked by Android CI exists and is unique."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
commands = re.findall(r"^\s*python3 (tools/[^\s|]+\.py)(?:\s*\|.*)?$", workflow, re.MULTILINE)
checks: list[tuple[str, bool]] = []

def check(label: str, condition: bool) -> None:
    checks.append((label, bool(condition)))

check("CI Python verifier inventory is non-empty", bool(commands))
check("every CI Python verifier path exists", all((ROOT / path).is_file() for path in commands))
check("CI does not invoke the same Python verifier more than once", len(commands) == len(set(commands)))
check(
    "current saved-session backup verifiers remain in CI",
    "tools/verify_v32_forgotten_backup_roundtrip.py" in commands
    and "tools/verify_v32_saved_session_collection_restore.py" in commands,
)
for label, passed in checks:
    print(f"{'PASS' if passed else 'FAIL'}: {label}")
print(f"RESULT: {sum(passed for _, passed in checks)}/{len(checks)} checks passed ({len(commands)} CI commands)")
sys.exit(0 if all(passed for _, passed in checks) else 1)
