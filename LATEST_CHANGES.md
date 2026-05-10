# Latest Project Changes

Date: 2026-05-10

This file summarizes the latest maintenance, build, security, storage, and compatibility changes applied to this Sketchware Pro source tree before publishing it to GitHub.

## Build Status

Verified successfully:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:lintDebug
./gradlew :app:assembleRelease
```

Current lint result:

```text
0 errors, 2112 warnings
```

## Main Fixes

- Updated `targetSdk` to 36.
- Migrated Room/Hilt annotation processing from KAPT to KSP.
- Added a basic unit test setup with JUnit.
- Fixed release signing so release builds no longer use the debug keystore by default.
- Enabled release minification and resource shrinking with R8.
- Added R8/ProGuard keep and warning rules for the embedded compiler/build-tool dependencies.
- Disabled Crashlytics mapping upload when Firebase secrets are not configured locally.
- Added mock `google-services.json` generation for local debug/release builds.
- Updated Coil libraries to 2.7.0.
- Updated `protobuf-java` to 4.29.0.
- Kept `jniLibs.useLegacyPackaging = true` because Sketchware executes bundled build tools such as `libaapt2.so` from `applicationInfo.nativeLibraryDir` while compiling user projects.

## Android 15 / Back Navigation

- Added a central back dispatcher bridge in `BaseAppCompatActivity`.
- Converted legacy `onBackPressed()` overrides to `handleBackPressed()` in affected activities.
- Fixed the `GestureBackNavigation` lint errors introduced by `targetSdk = 36`.
- `BuildingDialog` no longer overrides deprecated back handling directly.

## Security And Google Play Readiness

- Removed global cleartext HTTP traffic.
- Added `network_security_config.xml`.
- Disabled Android backup for app data.
- Added `backup_rules.xml` and `data_extraction_rules.xml`.
- Enabled RTL support in the manifest.
- Expanded FileProvider paths.
- Removed the unsafe `disableDeathOnFileUriExposure` workaround.
- Replaced several direct `file://` openings with FileProvider `content://` intents.
- Added an install permission check before launching generated APK installation.

## Scoped Storage Work

- Added `StoragePaths` as a central storage path resolver.
- Initialized `StoragePaths` from `SketchApplication`.
- Routed `wq.getAbsolutePathOf()` through `StoragePaths`.
- Updated `FilePathUtil` to use `StoragePaths`.
- Updated `FileUtil.getExternalStorageDir()` to return the configured storage base.
- Made all-files storage access optional on Android 11+ instead of blocking app startup.
- Added `StorageMigrationHelper` to gradually copy old `/storage/emulated/0/.sketchware` data into scoped app storage.
- The migration copies missing files only, records progress per top-level directory, and never deletes the old legacy data.

## Kotlin Generator Work

- Added Kotlin generator files for activities, blocks, helpers, events, and lifecycle events.
- Updated parts of Java/Kotlin manager behavior so Kotlin files can be created and registered more cleanly.
- Replaced the generated `AsyncTask` template with an `ExecutorService + Handler` based runner while preserving the old `execute(...)` style for generated projects.

## Image Import / Safety Work

- Converted image import safety helpers to Kotlin.
- Added safer image import and file resolver utilities.
- Cleaned related image/font/sound import flows.

## Remaining Work

- Test the scoped-storage migration on a real device with an existing legacy `.sketchware` folder.
- Add a proper storage choice screen explaining scoped storage vs full storage access.
- Continue replacing direct `Environment.getExternalStorageDirectory()` calls in older files.
- Review high-priority storage files such as `BackupFactory`, `ExportProjectActivity`, `ProjectTracker`, and `ProjectBuilder`.
- Gradually reduce the remaining lint warnings.
- Add more real unit and integration tests.
- Continue removing legacy `AsyncTask` usage inside app code.
- Continue converting old code generators and helper components to Kotlin.
- Clean the legacy obfuscated `a.a.a` package over time.

## Notes For GitHub Publishing

- Do not publish local secrets such as `local.properties`, `google-services.json`, keystores, APKs, Gradle build output, or cache folders.
- The prepared source archive excludes generated build folders and local machine files.
- Release signing expects these environment variables if a signed release build is needed:
  - `RELEASE_KEYSTORE_PATH`
  - `RELEASE_KEYSTORE_PASSWORD`
  - `RELEASE_KEY_ALIAS`
  - `RELEASE_KEY_PASSWORD`
