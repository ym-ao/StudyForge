#!/usr/bin/env python3
"""Static source-contract checks for standard arithmetic precedence in numerical templates."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
engine = (ROOT / "app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "multiplication and division consume unary expressions": "var value = unary()" in engine and "value * unary()" in engine and "val divisor = unary()" in engine,
    "unary signs delegate to exponentiation": "take('-') -> -unary()" in engine and "else -> power()" in engine,
    "power parses a primary and right-associative unary exponent": "var value = primary()" in engine and "value = value.pow(unary())" in engine,
    "parenthesized expressions remain supported": "take('(')" in engine and 'require(take(\')\')) { "Missing closing parenthesis." }' in engine,
    "negative-base grouping has a regression test": 'answer("(-2)^2")' in tests,
    "leading negative exponent precedence has a regression test": 'answer("-2^2")' in tests,
    "negative exponent has a regression test": 'answer("2^-2")' in tests,
    "right-associative exponent chain has a regression test": 'answer("2^3^2")' in tests,
    "precedence verifier is part of Android CI static gates": "verify_v31_expression_precedence.py" in workflow,
}
for label, passed in checks.items():
    print(f'{"PASS" if passed else "FAIL"}: {label}')
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
