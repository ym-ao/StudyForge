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
# Do not scan this guard's own source text: its marker definitions and synthetic
# regression probes necessarily contain the very strings it is searching for.
# Scan every other verifier, which is the production surface that can couple CI
# source validation to a particular delivery archive.
# Restrict the policy scan to verifier scripts actually invoked by this CI
# workflow. Repository tools that are not CI gates are outside this policy's
# scope. Resolve and deduplicate paths so the inventory is deterministic.
source_verifier_paths = sorted({
    (ROOT / command).resolve()
    for command in commands
    if (ROOT / command).resolve() != Path(__file__).resolve()
})
identity_markers = (
    "Current source " + "ZIP",
    "CURRENT_" + "ZIP",
    "current " + "ZIP identity",
    "StudyForge-V3.10-Batch" + "-",
)
def has_delivery_identity_coupling(source: str) -> bool:
    return any(marker in source for marker in identity_markers)

checks = {
    "migration checks have a dedicated static stage": bool(migration_step),
    "backup checks have a dedicated static stage": bool(backup_step),
    "Study Log checks have a dedicated static stage": bool(study_log_step),
    "general source guards are explicitly static": bool(step_body("Run general architecture and feature source-contract guards (static)")),
    "Study Log search verifier is isolated from migration and backup stages": "verify_v32_study_log_search.py" in study_log_step and "verify_v32_study_log_search.py" not in migration_step and "verify_v32_study_log_search.py" not in backup_step,
    "Python CI commands remain unique": len(commands) == len(set(commands)),
    "current-handoff verifier derives its batch marker from the handoff instead of duplicating a batch constant": (
        "current_batch_match = re.search" in (ROOT / "tools/verify_current_handoff_consistency.py").read_text(encoding="utf-8")
        and 'BATCH = "V3.' not in (ROOT / "tools/verify_current_handoff_consistency.py").read_text(encoding="utf-8")
    ),
    "workflow-invoked source verifiers do not depend on ZIP/archive identity or delivery filenames": all(
        not has_delivery_identity_coupling(path.read_text(encoding="utf-8"))
        for path in source_verifier_paths
    ),
    "archive-identity guard excludes only itself and detects a synthetic regression": (
        Path(__file__).resolve() not in source_verifier_paths
        and len(source_verifier_paths) > 0
        and has_delivery_identity_coupling("assert current ZIP identity is exact")
        and has_delivery_identity_coupling("StudyForge-V3.10-Batch-43.99.zip")
        and not has_delivery_identity_coupling("check app version, Room schema and backup schema")
    ),
    "Batch 43.05 retry checks are separate executable workflow commands": (
        "- name: Validate Batch 43.05 retry regression contract\n        run: |\n          python3 tools/verify_batch_43_05_handoff_regressions.py\n          python3 tools/verify_batch_43_05_retry_diagnostics.py" in workflow
    ),
    "all registered Python commands exist": all((ROOT / command).is_file() for command in commands),
    "verification architecture guide exists": (ROOT / "docs/reference/CI_VERIFICATION_ARCHITECTURE.md").is_file(),
    "Android runtime stages remain distinct": "Run unit tests" in workflow and "Run Room runtime tests on Android emulator" in workflow,
}
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
if not checks["workflow-invoked source verifiers do not depend on ZIP/archive identity or delivery filenames"]:
    offenders = [
        str(path.relative_to(ROOT))
        for path in source_verifier_paths
        if has_delivery_identity_coupling(path.read_text(encoding="utf-8"))
    ]
    print("Archive-identity coupling found in: " + ", ".join(offenders))
print(f"CI architecture: {sum(checks.values())}/{len(checks)} checks passed; {len(commands)} unique Python commands")
sys.exit(0 if all(checks.values()) else 1)
