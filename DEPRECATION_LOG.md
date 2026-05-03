# Deprecation Log

This log was created before the cleanup pass on 2026-05-03.

## Stability Review

- The main projects dashboard data flow is `ProjectsFragment` -> `ProjectsViewModel` -> `SketchwareProjectRepository` -> `ProjectIndexStore`/Room -> `ProjectsScreen`.
- The projects Compose host uses `DisposeOnViewTreeLifecycleDestroyed`, and `ProjectsFragment` clears its menu, search view, and `ComposeView` references in `onDestroyView`.
- The Android 12+ `PendingIntent` paths now include explicit immutable flags where appropriate.
- Broadcast registration paths use `ContextCompat.registerReceiver` with exported/not-exported flags for target SDK 34 compatibility.
- `BinaryExecutor` reads stdout and stderr concurrently, and native build tools resolve from the app native library directory instead of executing binaries from cache.
- Arabic localization resources were already absent before this cleanup; this pass removes the remaining runtime locale shim and RTL manifest flag.

## Deletions Planned For This Pass

| File/Class | Reason for deletion | Modern replacement |
| --- | --- | --- |
| `app/src/main/java/pro/sketchware/utility/locale/LocaleHelper.kt` | Runtime Arabic/English locale switching was disabled; the app is returning to English-only behavior. | Default Android/AppCompat context and locale handling. |
| `app/src/main/AndroidManifest.xml` `android:supportsRtl="true"` | RTL support was only needed for the removed Arabic UI flow. | Default LTR application behavior. |
| `app/src/main/java/com/besome/sketch/adapters/ProjectsAdapter.java` | Legacy RecyclerView dashboard adapter is no longer referenced after the projects dashboard moved to Compose. | `ProjectsScreen.kt` and `ProjectsViewModel.kt`. |
| `app/src/main/res/layout/myprojects.xml` | Legacy XML projects dashboard layout is no longer inflated. | `ProjectsFragment.kt` creates a `ComposeView` and renders `ProjectsScreen.kt`. |
| `app/src/main/res/layout/myprojects_item.xml` | Legacy project row XML was only used by the deleted RecyclerView adapter. | Compose project card content in `ProjectsScreen.kt`. |
| `app/src/main/res/layout/myprojects_item_special.xml` | Legacy restore/special project row XML was only used by the deleted RecyclerView adapter. | Compose restore-projects card content in `ProjectsScreen.kt`. |
| `app/src/main/res/layout/bottom_sheet_project_options.xml` | Legacy project options bottom sheet XML was only used by the deleted RecyclerView adapter. | Compose actions menu and dialogs in `ProjectsScreen.kt`. |

## Verified Already Absent

| Path | Status |
| --- | --- |
| `app/src/main/res/values-ar/` | Already removed before this cleanup; scan verified absent. |
| `app/src/main/res/xml/locales_config.xml` | Already removed before this cleanup; scan verified absent. |
| `app/src/main/res/font/tajawal_regular.ttf` | Already removed before this cleanup; scan verified absent. |

## Deferred Technical Debt

| Area | Why it was not deleted in this pass | Required follow-up |
| --- | --- | --- |
| Project settings XML and `MyProjectSettingActivity.java` | A Compose screen exists, but the production create/edit project flow still launches `MyProjectSettingActivity`; deleting it now would break project setup. | Wire `ProjectSettingsScreen.kt` to the production Activity/ViewModel before removing the XML activity. |
| Generated AsyncTask component strings and handlers | They are part of Sketchware's user-project code generation surface, not active host-app background task execution. | Migrate generated-project compatibility separately so existing user projects are not broken. |
| Project metadata disk parsing in `ProjectIndexStore` and `SketchwareProjectRepository` | Room stores the project index, but the indexer still needs to parse existing projects from disk. | Add schema-aware migrations and cache validation before removing legacy disk parsing. |

## Follow-up Stabilization Completed

| Area | Change | Result |
| --- | --- | --- |
| `ProjectIndexStore.kt` | Replaced internal `runBlocking` calls with suspend Room APIs. | Project indexing no longer blocks a thread inside the repository coroutine path. |
| `MyProjectSettingActivity.java` | Renamed `SaveProjectAsyncTask` to `SaveProjectTask`. | Removes misleading AsyncTask-era naming while keeping the existing coroutine-backed `MA` compatibility wrapper. |
| `ExportProjectActivity.java` | Renamed `BuildingAsyncTask` to `BuildingTask` and corrected stale AsyncTask comments. | Build/export progress code now reflects the coroutine-backed `MA` task model instead of Android `AsyncTask`. |
