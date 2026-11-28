#!/usr/bin/env python3
"""Static source-contract checks for Library accessibility and touch targets."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
s = (ROOT / "app/src/main/java/com/studyforge/app/ui/PagedLibraryScreen.kt").read_text()
checks = {
    "Library result count is announced politely": "liveRegion = LiveRegionMode.Polite" in s and "matching questions" in s,
    "Question prompt is exposed as a semantic heading": "modifier = Modifier.semantics { heading() }" in s,
    "Edit action has a descriptive accessible name": 'contentDescription = "Edit question"' in s,
    "Delete action has a descriptive accessible name": 'contentDescription = "Delete question"' in s,
    "Edit action uses a 48dp touch target": "modifier = Modifier.size(48.dp)) { Icon(Icons.Default.Edit" in s,
    "Delete action uses a 48dp touch target": "modifier = Modifier.size(48.dp)) { Icon(Icons.Default.Delete" in s,
    "Selection exposes selected state": 'stateDescription = if (row.id in selectedIds) "Selected" else "Not selected"' in s,
    "Append failures are announced": 'Couldn\'t load more:' in s and 'liveRegion = LiveRegionMode.Polite' in s,
    "Initial load failures are announced": 'Couldn\'t load Library.' in s and 'liveRegion = LiveRegionMode.Polite' in s,
    "Empty search results are announced": 'No questions match these filters.' in s and 'liveRegion = LiveRegionMode.Polite' in s,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(f'{"PASS" if ok else "FAIL"}: {name}')
print(f"\\n{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
