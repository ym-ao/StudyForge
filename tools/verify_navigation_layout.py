#!/usr/bin/env python3
"""Static regression gate for the vertical app rail and Study sub-destinations."""
from pathlib import Path
root = Path(__file__).resolve().parents[1]
source = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
study = (root / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")
for label in ("Home", "Library", "Folders", "Review", "Numerical", "Backup", "Stats", "Settings"):
    assert f'NavItem("{label}"' in source, f"Missing vertical navigation destination: {label}"
assert "NavigationRail(" in source and "NavigationRailItem(" in source
assert "NavigationBar {" not in source and "bottomBar =" not in source
assert 'studySection = it' in source
assert 'contentDescription = "Numerical Practice"' in source
assert 'onClick = { modeMenuExpanded = true }' in study
assert 'DropdownMenu(expanded = modeMenuExpanded' in study
assert 'onClick = { sessionsMenuExpanded = true }' in study
assert 'DropdownMenu(expanded = sessionsMenuExpanded' in study
print("PASS: app navigation is vertical and Review/Numerical Practice are separate Study rail destinations")
print("PASS: Study queue modes and saved sessions are compact top-right dropdowns")
