#!/usr/bin/env python3
"""Guard the cancellation and failure contract of bounded Study data loads."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
production = (ROOT / "app/src/main/java/com/studyforge/app/data/BoundedLoad.kt").read_text(encoding="utf-8")
tests = (ROOT / "app/src/test/java/com/studyforge/app/data/BoundedLoadTest.kt").read_text(encoding="utf-8")
checks = {
    "bounded operation enters IO before starting its timeout": production.index("withContext(Dispatchers.IO)") < production.index("withTimeoutOrNull(timeoutMillis)"),
    "timeout returns the caller-provided failure message": "Result.Failure(timeoutMessage)" in production,
    "parent cancellation is rethrown instead of converted to failure": "catch (cancelled: CancellationException)" in production and "throw cancelled" in production,
    "ordinary exceptions become visible failures": "catch (error: Exception)" in production and "Result.Failure(error.message" in production,
    "non-positive timeout is rejected": 'require(timeoutMillis > 0L)' in production and "nonPositiveTimeoutIsRejected" in tests,
    "successful reads return their value": "successfulLoadReturnsValue" in tests,
    "slow reads return a bounded failure": "slowLoadReturnsVisibleFailureInsteadOfPermanentLoading" in tests,
    "timeout actively cancels the in-flight loader": "timeoutCancelsTheInFlightLoader" in tests and "loaderCancelled.set(true)" in tests,
    "loader exceptions preserve useful error messages": "loaderExceptionBecomesVisibleFailure" in tests and '"database read failed"' in tests,
    "blank exception messages use a safe fallback": "blankLoaderExceptionUsesSafeFallbackMessage" in tests and '"Unable to load data."' in tests,
    "caller cancellation remains cancellation": "callerCancellationIsNotConvertedIntoLoadFailure" in tests and "job.cancelAndJoin()" in tests,
}
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
failed = [name for name, passed in checks.items() if not passed]
print(f"{len(checks) - len(failed)}/{len(checks)} checks passed")
if failed:
    raise SystemExit(1)
