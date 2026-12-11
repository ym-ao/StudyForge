#!/usr/bin/env python3
"""Static source-contract checks for scientific-notation numeric literals."""
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
engine = (ROOT / "app/src/main/java/com/studyforge/app/data/NumericalTemplateEngine.kt").read_text()
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/NumericalTemplateEngineTest.kt").read_text()
workflow = (ROOT / ".github/workflows/android-apk.yml").read_text()
checks = {
    "numeric literals recognize integer and decimal starts": "val startsNumber = source[index].isDigit() || source[index] == '.'" in engine,
    "decimal literals require at least one digit": "require(digits > 0)" in engine,
    "scientific notation accepts e and E": "source[index] == 'e' || source[index] == 'E'" in engine,
    "scientific exponent accepts an optional sign": "source[index] == '+' || source[index] == '-'" in engine,
    "scientific exponent requires digits": "Scientific notation requires exponent digits" in engine,
    "numeric literal is parsed and checked for finiteness": "toDoubleOrNull()" in engine and "return finite(number)" in engine,
    "variable-reference scan excludes exponent markers": "(?<![0-9.])[A-Za-z][A-Za-z0-9_]*" in engine,
    "negative exponent notation has regression coverage": 'answer("1.5e-3")' in tests and 'answer("2.5e-4")' in tests,
    "positive exponent notation has regression coverage": 'answer("2E+4")' in tests and 'answer("1.5e3")' in tests,
    "malformed exponent forms are rejected by regression tests": 'answerExpression = "1e"' in tests and 'answerExpression = "1e+"' in tests,
    "scientific notation verifier is wired into CI": "verify_v31_scientific_notation.py" in workflow,
}
for label, passed in checks.items(): print(f'{"PASS" if passed else "FAIL"}: {label}')
print(f"{sum(checks.values())}/{len(checks)} checks passed")
raise SystemExit(0 if all(checks.values()) else 1)
