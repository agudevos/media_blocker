# Installation

← [Back to README](../README.md)

## Prerequisites

- **JDK 17**
- **Android SDK** with platform 34 and platform-tools (`adb`). Installing [Android Studio](https://developer.android.com/studio) is the easiest way to get both.
- An Android phone running **Android 8.0 or later**, with **USB debugging** on (Settings → About phone → tap *Build number* 7 times, then Developer options → USB debugging).

## 1. Build

Clone the repo and point Gradle at your SDK. Android Studio does this for you; from the command line, create `local.properties` in the project root:

```properties
sdk.dir=/path/to/Android/Sdk
```

On Windows the SDK is usually at `C:/Users/<you>/AppData/Local/Android/Sdk`. This file is machine-specific and git-ignored.

Then build and run the tests:

```sh
./gradlew assembleDebug test     # gradlew.bat on Windows
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## 2. Install

With the phone connected by USB:

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows, `adb` lives at `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe` if it's not on your `PATH`.

> **Installing by tapping the APK instead?** Android 13+ (and Samsung's One UI) blocks Accessibility access for sideloaded apps. Before step 3, go to App info → ⋮ → **Allow restricted settings**. Installing with `adb` skips this.

## 3. Turn it on

**Order matters.** Once protection is on, the app's own Settings pages are locked, so the battery setting has to come first.

1. Settings → Apps → Social Blocker → Battery → **Unrestricted**. This stops Android from killing the service in the background.
2. Open Social Blocker → **Open Accessibility** → Installed apps → Social Blocker → **On** → Allow.

The status screen now shows when the next block starts (or when the current one ends) instead of "OFF".

## Updating

To change the rules or pull a new version, rebuild and install over the top:

```sh
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Android only accepts an update signed with the same key as the installed app. Debug builds are signed with the debug key at `~/.android/debug.keystore` (`%USERPROFILE%\.android\debug.keystore` on Windows), so **always update from the same PC**, or copy that keystore over. Building on another machine means uninstalling first.

## Emergency exit

The blocker can always be removed. Both of these work at any hour:

**With a PC:**

```sh
adb uninstall com.example.socialblocker
```

**Without a PC:** boot into Safe Mode (open the power menu, long-press *Power off*, confirm Safe Mode). Third-party Accessibility services don't run there, so go to Settings → Apps → Social Blocker → **Uninstall**, then restart.

### If it stops blocking after a force-stop

Force-stopping the app (for example `adb shell am force-stop com.example.socialblocker`) makes Android switch its Accessibility service off. Turn it back on from the app (**Open Accessibility** → On), or over adb:

```sh
adb shell settings put secure enabled_accessibility_services com.example.socialblocker/com.example.socialblocker.BlockerService
adb shell settings put secure accessibility_enabled 1
```

The first command **replaces** the whole list of enabled Accessibility services. If you use others, add them to the value, separated by `:`.
