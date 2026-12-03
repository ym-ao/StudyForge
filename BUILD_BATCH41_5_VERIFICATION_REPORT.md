# Batch 41.5 verification report — overlay navigation and full-width workspace

## Result

The permanent left navigation rail has been removed. Global destinations now use a top-right three-dot overlay, and Study's Review/Numerical Practice selector plus queue/session actions use a separate top-left three-dot overlay. There is no permanent bottom navigation. Library regains the available content width.

## Focused static verification

The following 14 source verifiers and invariants were run successfully:

| Verifier | Result |
|---|---:|
| `verify_navigation_layout.py` | 3/3 |
| `verify_session_preset_edit.py` | 5/5 |
| `verify_study_ui_performance.py` | 5/5 source assertions |
| `verify_v3_library_bulk_actions_compact.py` | 9/9 |
| `verify_v32_library_accessibility.py` | 10/10 |
| `verify_v32_accessibility_study_practice.py` | 16/16 |
| `verify_question_pack.py` | 27/27 |
| `verify_v32_numerical_template_lifecycle.py` | 15/15 |
| `verify_v32_accessibility_advanced_interactions.py` | 22/22 |
| `verify_v32_accessibility_choice_navigation.py` | 17/17 |
| `verify_release_2_1_24.py` | 1/1 |
| `verify_v32_version_snapshot_integrity.py` | 12/12 |
| `verify_migration_15_16.py` | 2/2 |
| `verify_backup_schema_15.py` | 1/1 |

Total: **145 reported static PASS checks** across 14 verifier scripts. `python3 -m compileall -q tools` also passed. Full output is in `BUILD_BATCH41_5_CI_VERIFIER_SWEEP.log`.

## Not run

This environment has Java 21 but no Gradle executable, Gradle wrapper, Android SDK (`ANDROID_HOME` is unset), or ADB. Therefore the following have **not** been verified:

- Android lint and Kotlin/Compose compilation
- JUnit unit tests
- Room instrumentation tests
- APK assembly/signing
- Runtime menu positioning, narrow-screen layout, TalkBack, or physical-device behavior
- Flicker/latency while rapidly advancing between questions

Static source verifiers do not prove runtime layout. The new layout must be built through GitHub Actions and tested on the user's phone before acceptance.

## Protected invariants

- App version `2.1.24`, version code `28`
- Room schema `16`; backup schema `15`
- Package/signing identity, migrations, FSRS and scheduling unchanged
- Offline-first V3 behavior unchanged
- Original `StudyForge_Plan.txt` unchanged; SHA-256 verified as `8d5bebe805901cae7d243c41595458ccbe2a288d7ec49b01129f5443e4981abc`
