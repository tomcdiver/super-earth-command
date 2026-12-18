# Super Earth Command 1.1.0

An unofficial, fan-made Android home-screen launcher inspired by the military interface of Helldivers 2 and the focused, vertically organised app navigation of Niagara Launcher. It is not affiliated with Arrowhead Game Studios, Sony Interactive Entertainment, or Niagara Launcher.

## Included

- Android HOME launcher intent, so Android can offer it as a default Home app.
- Dark charcoal / Super Earth yellow visual theme.
- Live local clock and date, with 12-hour / 24-hour preference.
- Live battery percentage and battery status bar.
- Searchable, vertically scrolling application directory.
- App launch by tapping; long-press an app in the directory to pin/unpin it.
- Horizontal favourites row on the home screen.
- Persistent preferences for favourites, app labels, clock format and three dark terminal backdrops.
- Shortcuts to Android Wi-Fi, Bluetooth, display, sound and general Settings.
- Scrollable settings page for smaller screens.
- No analytics, account sign-in, advertising SDKs, or network permission requested by the app.

## Requirements

- Windows 10/11 (for `BUILD-APK.bat`) or macOS/Linux (for `gradlew`).
- JDK 17 or newer (Android Gradle Plugin 8.8.2 requires JDK 17).
- Android SDK Platform 35 and Android Build Tools installed.
- Internet connection for the first Gradle distribution and dependency download.

## Easiest Windows build

1. Extract the entire ZIP to a normal folder (not inside the ZIP preview).
2. Install Android Studio and use its SDK Manager to install Android SDK Platform 35 and Build Tools.
3. Open the extracted `SuperEarthCommand-1.1.0` folder in Android Studio once, and let project sync finish. Set the Gradle JDK to 17 or newer if prompted.
4. Close Android Studio if desired.
5. Double-click `BUILD-APK.bat` in the project root.
6. The debug APK is created at `app\\build\\outputs\\apk\\debug\\app-debug.apk`.

The included `gradlew.bat` is a small bootstrap script. It downloads Gradle 8.10.2 from the official Gradle distribution host into the user's Gradle cache the first time, then runs the requested task. It is not the standard Gradle wrapper JAR distribution.

## Build from Android Studio terminal

Open the project root (the folder containing `settings.gradle.kts`) and run:

```powershell
.\gradlew.bat assembleDebug
```

## Install and select as Home app

Install `app-debug.apk` on the Android device. Then open Android Settings → Apps → Default apps → Home app and select **Super Earth Command**. Menu wording can vary by Android / Samsung software version. The launcher replaces the Home-screen launcher only; it does not replace One UI's Settings, notification shade, lock screen, or the Android operating system.

## Important limitations in 1.1.0

- This is a home-screen launcher, not a replacement Android operating system.
- It does not yet host arbitrary Android home-screen widgets.
- Weather, location, notifications, call/SMS access and network telemetry are intentionally not included.
- App discovery is based on Android's launcher activity visibility rules; some manufacturer/system apps may not be exposed as launchable activities.
- The app list refreshes when the application directory is opened; a live package-change broadcast refresh is a future improvement.
- The debug APK is suitable for personal testing. A public release needs a separately generated, safely stored signing key and release build configuration.

## Verification status

The source package has been checked for archive integrity, required Gradle configuration, launcher manifest intent filters, resource XML well-formedness, and the presence of the main UI features. This environment does not have the Android SDK or Gradle installed and cannot access the Gradle distribution host, so a real Android compile, emulator run, and device test have **not** been performed here. The first build on your PC is the actual compile check; report any Gradle error and its first `What went wrong` section for diagnosis.
