#!/usr/bin/env python3
"""Guard CI verification-stage separation and prevent misleading attribution."""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text(encoding="utf-8")
commands = re.findall(r"^\s*python3 (tools/[^\s|]+\.py)(?:\s*\|.*)?$", workflow, re.MULTILINE)

def step_body(name: str) -> str:
    match = re.search(r"^      - name: " + re.escape(name) + r"\n(.*?)(?=^      - name: |\Z)", workflow, re.M | re.S)
    return match.group(1) if match else ""

study_log_step = step_body("Run Study Log source-contract guards (static)")
migration_step = step_body("Run migration source-contract guards (static)")
backup_step = step_body("Run backup and restore source-contract guards (static)")
checks = {
    "migration checks have a dedicated static stage": bool(migration_step),
    "backup checks have a dedicated static stage": bool(backup_step),
    "Study Log checks have a dedicated static stage": bool(study_log_step),
    "general source guards are explicitly static": bool(step_body("Run general architecture and feature source-contract guards (static)")),
    "Study Log search verifier is isolated from migration and backup stages": "verify_v32_study_log_search.py" in study_log_step and "verify_v32_study_log_search.py" not in migration_step and "verify_v32_study_log_search.py" not in backup_step,
    "Python CI commands remain unique": len(commands) == len(set(commands)),
    "all registered Python commands exist": all((ROOT / command).is_file() for command in commands),
    "verification architecture guide exists": (ROOT / "docs/reference/CI_VERIFICATION_ARCHITECTURE.md").is_file(),
    "Android runtime stages remain distinct": "Run unit tests" in workflow and "Run Room runtime tests on Android emulator" in workflow,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
print(f"CI architecture: {sum(checks.values())}/{len(checks)} checks passed; {len(commands)} unique Python commands")
sys.exit(0 if all(checks.values()) else 1)
