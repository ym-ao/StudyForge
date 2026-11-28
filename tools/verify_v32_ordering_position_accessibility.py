#!/usr/bin/env python3
"""Static source-contract checks for accessible Ordering position feedback."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
study = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "Study Ordering item exposes dynamic position state": 'stateDescription = "Position ${itemIndex + 1} of ${currentOrder.size}"' in study,
    "Exam Ordering item exposes dynamic position state": study.count('stateDescription = "Position ${itemIndex + 1} of ${currentOrder.size}"') == 2,
    "Study move-up action retains item and prior position": 'contentDescription = "Move $item up from position ${itemIndex + 1}"' in study,
    "Study move-down action retains item and current position": 'contentDescription = "Move $item down from position ${itemIndex + 1}"' in study,
    "Exam move-up action retains item and prior position": study.count('contentDescription = "Move $item up from position ${itemIndex + 1}"') == 2,
    "Exam move-down action retains item and current position": study.count('contentDescription = "Move $item down from position ${itemIndex + 1}"') == 2,
    "Study first/last movement buttons are disabled at boundaries": 'enabled = !checked && itemIndex > 0' in study and 'enabled = !checked && itemIndex < currentOrder.lastIndex' in study,
    "Exam first/last movement buttons are disabled at boundaries": 'enabled = itemIndex > 0' in study and 'enabled = itemIndex < currentOrder.lastIndex' in study,
    "Position feedback uses the current rendered order size": 'currentOrder.size' in study,
    "Ordering accessibility verifier is wired into CI": "verify_v32_ordering_position_accessibility.py" in workflow,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
