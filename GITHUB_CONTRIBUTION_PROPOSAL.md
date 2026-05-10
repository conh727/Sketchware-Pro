# GitHub Contribution Proposal

Target repository: https://github.com/Sketchware-Pro/Sketchware-Pro

Date: 2026-05-10

## Suggested Title

Modernize Android compatibility, storage handling, build setup, and Kotlin project generation

## Short Summary

This source tree contains a broad modernization pass for Sketchware Pro. The main goal is to keep the app usable on newer Android versions while preserving the existing project-building workflow.

The work covers Android 15 / `targetSdk` compatibility, scoped storage migration helpers, safer file sharing through `FileProvider`, build-system updates, release-build fixes, basic test setup, and Kotlin project generation support.

## Main Changes

- Updated the app build target to `targetSdk = 36`.
- Migrated annotation processing from KAPT to KSP where applicable.
- Added a basic JUnit unit-test setup.
- Fixed release signing so release builds do not silently use the debug keystore.
- Enabled release minification and resource shrinking with R8.
- Added R8/ProGuard rules for embedded build tools and compiler dependencies.
- Kept native libraries extracted with `jniLibs.useLegacyPackaging = true` so bundled build tools such as `libaapt2.so` are available from `applicationInfo.nativeLibraryDir` at runtime.
- Added Android 15 back-navigation compatibility through a central `BaseAppCompatActivity` bridge.
- Removed global cleartext HTTP traffic.
- Added `network_security_config.xml`.
- Disabled app-data backup for sensitive local project data.
- Expanded FileProvider paths and replaced several direct `file://` openings with `content://` URIs.
- Added an install-permission check before installing generated APKs.
- Added `StoragePaths` as a central storage path resolver.
- Added `StorageMigrationHelper` to gradually copy legacy `/storage/emulated/0/.sketchware` data into scoped app storage.
- Made all-files access optional on Android 11+ instead of blocking startup.
- Added Kotlin source generators for activities, blocks, helpers, events, and lifecycle events.
- Replaced a generated `AsyncTask` template with an `ExecutorService + Handler` runner while keeping the old `execute(...)` style for generated projects.
- Converted image import safety helpers to Kotlin.

## Verified Locally

The following checks completed successfully on the prepared source tree:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew :app:assembleRelease
```

Current lint status:

```text
0 errors, 2112 warnings
```

The generated debug APK includes AAPT2 native libraries for supported ABIs:

```text
lib/arm64-v8a/libaapt2.so
lib/armeabi-v7a/libaapt2.so
lib/x86/libaapt2.so
lib/x86_64/libaapt2.so
```

## Known Remaining Work

- Test scoped-storage migration on real devices with existing legacy `.sketchware` data.
- Add a clear storage choice screen for scoped storage vs full storage access.
- Continue replacing old direct `Environment.getExternalStorageDirectory()` calls.
- Review remaining storage-sensitive flows such as backup, export, project tracking, and project building.
- Gradually reduce the remaining lint warnings.
- Add more real unit and integration tests.
- Continue removing legacy `AsyncTask` usage inside the app code.
- Continue cleaning older generator code and the legacy `a.a.a` package.

## Recommended PR Split

Because this change set is large, it will be easier to review if submitted as smaller pull requests:

1. Runtime build-tool fix: keep `libaapt2.so` extracted with `jniLibs.useLegacyPackaging = true`.
2. Build-system cleanup: KSP, release signing, R8 rules, test setup, and dependency updates.
3. Android 15 compatibility: target SDK update and back-navigation fixes.
4. Security cleanup: FileProvider usage, cleartext policy, backup rules, and APK install permission.
5. Scoped storage: `StoragePaths`, optional all-files access, and migration helper.
6. Kotlin project generation: Kotlin compiler assets and Kotlin code generators.
7. Image import safety: Kotlin resolver/safety helpers and related import-flow cleanup.

## Pull Request Body Draft

This PR is part of a modernization effort for Sketchware Pro.

It focuses on keeping the app compatible with newer Android versions and improving the local project build flow. The most important runtime fix is preserving extracted native libraries with `jniLibs.useLegacyPackaging = true`, because Sketchware resolves bundled tools such as AAPT2 from `applicationInfo.nativeLibraryDir` while compiling user projects.

The broader work also includes safer file sharing through `FileProvider`, scoped-storage path helpers, a gradual legacy data migration helper, Android 15 back-navigation compatibility, release-build hardening, and Kotlin project generation support.

Local verification passed for debug build, lint, unit tests, and release assembly. Lint currently reports no errors, with remaining warnings to reduce in follow-up PRs.

## Publishing Notes

- Do not include local secrets, `local.properties`, keystores, APKs, AABs, Gradle caches, or generated build folders.
- Prefer opening smaller PRs instead of one large PR.
- The official repository asks contributors to fork the repository, test changes, then open a pull request for review.
