# Batch 41.2.3 — Android test compilation fix

Date: 2026-12-02

## Reported CI failure

GitHub Actions failed in `:app:compileDebugAndroidTestKotlin`:

```
StudyDatabaseRuntimeTest.kt:421:9 Unresolved reference 'assertFalse'
StudyDatabaseRuntimeTest.kt:423:9 Unresolved reference 'assertFalse'
```

## Root cause

`StudyDatabaseRuntimeTest.kt` called `assertFalse` twice in the numerical queue exclusion test but did not import `org.junit.Assert.assertFalse`.

## Change

Added:

```kotlin
import org.junit.Assert.assertFalse
```

No production source was changed. The two assertions remain intact and continue to verify that Numerical questions are excluded from standard Due and All review queues.

## Local verification

- Confirmed the test file contains the `assertFalse` import.
- Confirmed both call sites remain present.
- Confirmed the diff is limited to the missing test import plus documentation and packaging metadata.

## Not run

- `:app:compileDebugAndroidTestKotlin`
- `:app:connectedDebugAndroidTest`
- Android Gradle build, lint, JUnit and emulator tests

The local environment does not have a usable Gradle wrapper/Android SDK. GitHub Actions must confirm Android test compilation and then execute the Room runtime tests.

## Protected invariants

No changes to app version/code, Room schema, backup schema, migrations, FSRS, scheduling, package/signing identity or `StudyForge_Plan.txt`.

## Status

The reported Kotlin compile error is addressed in source. Batch 41.2 remains unaccepted until the next GitHub Actions run succeeds.
