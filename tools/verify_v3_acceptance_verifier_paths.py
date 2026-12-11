#!/usr/bin/env python3
"""Protect CI source verifiers from stale paths after documentation consolidation."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
final_gate = (ROOT / "tools/verify_v3_final_acceptance.py").read_text()
batch5_gate = (ROOT / "tools/verify_v3_batch5_readiness.py").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
archive = ROOT / "docs/archive/LEGACY_BATCH_RECORDS.md"
runbook = ROOT / "docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md"
checks = {
    "final acceptance verifier reads the consolidated reference runbook": 'ROOT / "docs/reference/V3_FINAL_ACCEPTANCE_RUNBOOK.md"' in final_gate and runbook.is_file(),
    "final acceptance runbook retains populated migration acceptance guidance": "populated" in runbook.read_text().lower(),
    "final acceptance runbook retains physical-device acceptance guidance": "Physical-device acceptance" in runbook.read_text(),
    "Batch 5 readiness verifier reads the consolidated historical archive": 'ROOT / "docs/archive/LEGACY_BATCH_RECORDS.md"' in batch5_gate and archive.is_file(),
    "historical Batch 5 baseline remains present in the archive": "V3_BATCH_5_HOME_PROGRESS_AGGREGATES.md" in archive.read_text() and "Room schema 15" in archive.read_text(),
    "path-integrity gate runs in Android CI before dependent readiness checks": "verify_v3_acceptance_verifier_paths.py" in workflow and workflow.index("verify_v3_acceptance_verifier_paths.py") < workflow.index("verify_v3_batch5_readiness.py") and workflow.index("verify_v3_acceptance_verifier_paths.py") < workflow.index("verify_v3_final_acceptance.py"),
}
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
print(f"V3 acceptance verifier path integrity: {sum(checks.values())}/{len(checks)}")
if not all(checks.values()):
    raise SystemExit(1)
