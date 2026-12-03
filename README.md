# AIPont TV Launcher

Lightweight Android TV HOME launcher for the Blaupunkt AI PONT (Android 11, ARMv7).

## Build online
1. Create a GitHub repository.
2. Upload the contents of this folder to the repository root.
3. Open **Actions** → **Build AIPont TV Launcher** → **Run workflow**.
4. When complete, open the run and download the `aipont-launcher-debug` artifact.
5. Extract the artifact; it contains `app-debug.apk`.

A push to `main` also starts a build automatically.

## Install from Mac
With ADB connected to the TV:

```bash
adb install -r app-debug.apk
```

Then open the launcher once from the TV's Apps list. To test HOME handling, press HOME and choose **AIPont**. Keep the stock launcher installed.

## Restore stock HOME
If AIPont was selected as default and you want the stock launcher:

```bash
adb shell pm clear-preferred-activities ua.aipont.launcher
adb shell cmd package set-home-activity com.google.android.tvlauncher/.MainActivity
```

## Notes
- This first build is a functional starter: app discovery, dock, grid and D-pad focus.
- It does not disable or remove any preinstalled apps.
- It does not change the system launcher automatically.
- Debug APK is unsigned for Play Store distribution but can be sideloaded.
