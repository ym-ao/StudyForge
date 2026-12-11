#!/usr/bin/env python3
"""Static regression gate for overlay-only app and Study navigation."""
from pathlib import Path

root = Path(__file__).resolve().parents[1]
source = (root / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text(encoding="utf-8")
study = (root / "app/src/main/java/com/studyforge/app/ui/StudyScreens.kt").read_text(encoding="utf-8")

# Global destinations must be reachable from the root three-dot menu.
for label in ("Home", "Library", "Folders", "Review", "Numerical Practice", "Backup", "Stats", "Settings"):
    assert f'"{label}" to ' in source, f"Missing global navigation destination: {label}"
assert "Icons.Default.MoreVert" in source
assert 'contentDescription = "Open app navigation"' in source
assert "appNavigationExpanded" in source and "DropdownMenu(" in source
assert 'if (label == "Review") studySection = "Review"' in source
assert 'if (label == "Numerical Practice") studySection = "Numerical Practice"' in source

# A persistent rail or bottom navigation would shrink the question/library viewport.
assert "NavigationRail(" not in source and "NavigationRailItem(" not in source
assert "NavigationBar {" not in source and "bottomBar =" not in source

# Study's left-side overlay provides the upper Review/Numerical destinations;
# modes, sessions and save actions stay inside the same overlay.
assert 'contentDescription = "Open study options"' in study
assert 'onStudySectionChange("Review")' in study
assert 'onStudySectionChange("Numerical Practice")' in study
for mode in ("Due", "All", "Practice", "Random", "Ordered", "Topic", "Weakest", "Forgotten", "Step-by-step", "Exam"):
    assert f'"{mode}"' in study, f"Missing Study mode: {mode}"
assert '"Saved sessions (${sessionPresets.size})"' in study
assert '"Save current session"' in study
assert "DropdownMenu(expanded = sessionsMenuExpanded" in study

# Library layout must now be allowed to take the full content width (no nav-rail wrapper).
assert "Box(Modifier.fillMaxSize().padding(padding))" in source
assert "Box(Modifier.align(Alignment.TopEnd)" in source
assert "if (selectedTab == 3)" in source
print("PASS: all 8 app destinations use a global three-dot overlay")
print("PASS: Review/Numerical Practice and all queue/session actions use Study overflow menus")
print("PASS: no permanent navigation rail or bottom bar reserves width/height")
