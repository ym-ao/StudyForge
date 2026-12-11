#!/usr/bin/env python3
"""Source-contract checks for Image Occlusion overlap diagnostics (V3.2 Batch 13)."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
rules = (ROOT / "app/src/main/java/com/studyforge/app/data/ImageOcclusionRules.kt").read_text()
ui = (ROOT / "app/src/main/java/com/studyforge/app/ui/StudyForgeApp.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/ImageOcclusionRulesTest.kt").read_text()
checks = {
    "overlap result model exists": "data class Overlap(val firstId: String, val secondId: String, val areaPercent: Double)" in rules,
    "diagnostic function exists": "fun findOverlaps(regions: List<Region>): List<Overlap>" in rules,
    "checks each pair in authored order": "for (i in 0 until regions.lastIndex)" in rules and "for (j in i + 1 until regions.size)" in rules,
    "uses rectangle intersection width": "minOf(firstRight, second.x + second.width) - maxOf(first.x, second.x)" in rules,
    "uses rectangle intersection height": "minOf(firstBottom, second.y + second.height) - maxOf(first.y, second.y)" in rules,
    "edge contact is not overlap": "overlapWidth > 0.0 && overlapHeight > 0.0" in rules,
    "overlap diagnostic does not alter validation": "return when {\n            validation.error != null" in rules,
    "editor surfaces intentional overlap warning": "Overlapping regions detected. This is allowed for layered diagrams" in ui,
    "editor lists involved region IDs": '"${overlap.firstId} overlaps ${overlap.secondId}' in ui,
    "test covers positive-area overlap and area": "reportsOverlapsWithoutRejectingIntentionalLayeredRegions" in tests and "4.0" in tests,
    "test covers touching/disjoint geometry": "doesNotReportTouchingOrDisjointRegionsAsOverlapping" in tests,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
