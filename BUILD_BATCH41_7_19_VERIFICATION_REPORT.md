# Batch 41.7.19 verification report — Study Log search

## Lightweight verification

- Study Log search source + Compose-test contract: 13/13.
- Study Log filters: 13/13.
- Study Log cleanup confirmation: 14/14.
- Study Log retry accessibility: 11/11.
- Study question loading: 28/28.
- Study Failure Log architecture: 13/13.
- Study format-rendering source contract: 33/33.
- Total focused source-contract checks: **124/124**.
- Python `compileall` passed.
- Additional invariant gates passed: app release/version metadata, backup schema 15, overlay navigation layout, and V2 source-integrity contract.
- ZIP integrity and original plan checksum checked during packaging.

## Android verification boundary

Android Kotlin/Compose compilation, lint, JUnit, Room instrumentation, connected Compose tests, APK assembly, TalkBack and physical-device tests were not run locally. The new Compose tests are in `StudyQuestionFormatRenderingTest` and the static verifier is wired into `.github/workflows/android-apk.yml`; GitHub Actions must compile and execute the connected tests. The user has requested that intermediate patches not require personal installation/testing; consolidate user acceptance after V3 implementation is complete.

## Environment

OpenJDK 21.0.12.1 is present. JDK 17, system Gradle, Gradle Wrapper, Android SDK and ADB are unavailable in this runtime. The documented `scripts/bootstrap_android_tools.sh` was attempted with the official command-line-tools archive URL, but timed out after 90 seconds during APT repository refresh (`deb.debian.org` returned repeated `Ign`). Android build/test results are therefore not claimed.

## Preserved invariants

App 2.1.24 / versionCode 28; Room 17; backup schema 15; migrations; FSRS/scheduling; 3,000 ms required-payload timeout; package/signing identity; offline-first behavior; full-width overlay navigation; and original `StudyForge_Plan.txt` SHA-256 `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`.
