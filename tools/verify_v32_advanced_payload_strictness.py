#!/usr/bin/env python3
"""Source-contract checks for strict advanced-question JSON decoding (V3.2 Batch 14)."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
mult = (ROOT / "app/src/main/java/com/studyforge/app/data/MultiSelectRules.kt").read_text()
match = (ROOT / "app/src/main/java/com/studyforge/app/data/MatchingOrderingRules.kt").read_text()
tests_m = (ROOT / "app/src/test/java/com/studyforge/app/data/MultiSelectRulesTest.kt").read_text()
tests_x = (ROOT / "app/src/test/java/com/studyforge/app/data/MatchingOrderingRulesTest.kt").read_text()
checks = {
    "multi-select rejects non-string JSON members": "array.opt(index) as? String ?: error(\"Multi-select entries must be strings\")" in mult,
    "multi-select rejects blank JSON members": "require(value.isNotBlank())" in mult,
    "multi-select rejects duplicate JSON members": "values.distinct().size != values.size" in mult,
    "multi-select exact grading remains set based": "actual == expected" in mult,
    "matching rejects non-string JSON values": "json.opt(key) as? String ?: error(\"Matching values must be strings\")" in match,
    "matching rejects blank keys and values": "key.isNotBlank() && value.isNotBlank()" in match,
    "ordering rejects non-string JSON members": "array.opt(index) as? String ?: error(\"Ordering entries must be strings\")" in match,
    "ordering rejects blank JSON members": "require(value.isNotBlank())" in match,
    "ordering rejects duplicate sequence members": "decoded.distinct().size != decoded.size" in match,
    "multi-select malformed payload regression tests exist": "malformedTypedBlankAndDuplicateJsonEntriesFailClosed" in tests_m,
    "matching/order malformed payload regression tests exist": "malformedTypedBlankAndDuplicatePayloadsFailClosed" in tests_x,
    "matching and ordering remain exact graded": "actual == expected" in match and "actual == expected" in match,
}
for label, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'} {label}")
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
