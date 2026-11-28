#!/usr/bin/env python3
"""Static source-contract checks for numerical-template authoring accessibility."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
s = (ROOT / "app/src/main/java/com/studyforge/app/ui/NumericalTemplateEditor.kt").read_text()
checks = {
    "Numerical template editor title is a semantic heading": 'Text("Numerical template"' in s and 'modifier = Modifier.semantics { heading() }' in s,
    "Seeded preview title is a semantic heading": 'Text("Seeded preview"' in s and 'modifier = Modifier.semantics { heading() }' in s,
    "Preview updates are announced politely": 'liveRegion = LiveRegionMode.Polite' in s,
    "Draft status exposes current state": 'Current authoring status: Draft' in s,
    "Verified status exposes current state": 'Current authoring status: Verified' in s,
    "Draft status action explains its result": 'Set authoring status to Draft' in s,
    "Verified status action explains its result": 'Set authoring status to Verified' in s,
    "Validation/save action remains available": 'Validate and save template draft' in s,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items(): print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"{len(checks)-len(failed)}/{len(checks)} checks passed")
if failed: raise SystemExit(1)
