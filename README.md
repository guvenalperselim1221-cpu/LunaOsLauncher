# LunaOS Launcher

A purple-and-dark Android launcher. Not a ROM, not ties to any other LunaOS
kit you may have — this is a standalone launcher APK, built in Java, that
installs like any other app and can be set as your default Home.

## What's actually implemented

- Detects every installed app via `PackageManager` and shows it in the drawer
- Launches apps on tap, same as any launcher
- Home grid: long-press to remove an icon or open app info; drag to reorder
  (backed by `ItemTouchHelper`, persisted to `SharedPreferences`)
- App drawer with a live-filtering search bar
- Folders: long-press an app in the drawer → **Add to Home**, then group apps
  into a folder from the home screen's context menu; rename/delete from the
  folder sheet
- `TextClock` time + date widgets on the home screen (system clock, always
  correct, no custom timer code to get wrong)
- Light/dark/system theme switch in Settings, applied via `AppCompatDelegate`
  and backed by `values-night/`
- "Change wallpaper" → system wallpaper picker (`ACTION_SET_WALLPAPER`)
- "Set as default launcher" → `RoleManager.ROLE_HOME` request on Android 10+,
  falls back to app-details settings below that
- Responsive grid: column count is computed from `screenWidthDp`, not hardcoded

## What's scoped out, on purpose

- **Custom icon packs for every installed app** — reskinning third-party apps
  needs a themed-icon asset per app or an icon-pack contract; this launcher
  ships its own custom adaptive icon (the moon mark) but does not reskin
  other apps' icons. Saying otherwise without the assets would be the "fake
  button" this project explicitly said no to.
- **Widgets** (the `AppWidgetHost` kind, e.g. a resizable calendar widget) —
  a real implementation is a project on its own; not requested explicitly,
  not included.

## Project layout

```
LunaOSLauncher/
├── app/src/main/java/os/luna/launcher/
│   ├── MainActivity.java        home screen
│   ├── AppDrawerActivity.java   drawer + search
│   ├── FolderActivity.java      folder edit sheet
│   ├── SettingsActivity.java    theme / wallpaper / default-launcher
│   ├── LunaApplication.java     applies saved theme at process start
│   ├── model/                   AppInfo, FolderInfo, HomeItem
│   ├── data/                    AppRepository, PrefsManager
│   ├── adapter/                 HomeAdapter, DrawerAdapter, FolderAdapter
│   └── util/RoleHelper.java
├── app/src/main/res/            layouts, drawables, colors (day + night)
├── .github/workflows/build-apk.yml
└── INSTALL.md                   phone-only build & install guide — start here
```

## Build status

Nothing has been compiled here. This container has no Android SDK, no
device, no signing key — the build happens on GitHub's servers via the
included Actions workflow. **INSTALL.md** walks through triggering that
build and getting the APK back, entirely from your phone.
