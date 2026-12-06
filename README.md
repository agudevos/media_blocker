# Social Blocker

**An Android commitment device that blocks social media on a fixed schedule, with no off switch.**

Social Blocker blocks Instagram, YouTube, X and LinkedIn, both the apps and their websites, during set hours every day. There is no settings screen, no snooze and no "5 more minutes". The rules are compiled into the app, so changing them means editing the code on a PC and reinstalling. That friction is the point: you can't argue yourself out of the rule while you're reaching for the phone.

<p align="center">
  <img src="docs/screenshots/block-screen.png" alt="Block screen: a red 'NICE TRY' stamp over a day-long time strip, with a 'Back to work' button" width="280">
  &nbsp;&nbsp;&nbsp;
  <img src="docs/screenshots/status-screen.png" alt="Status screen: the day's time strip, 'Free until 23:30', and the blocked hours, apps and websites" width="280">
</p>

---

## Features

- **Blocks apps and websites.** Instagram, YouTube, X and LinkedIn, plus their domains in Chrome, Samsung Internet, Firefox, Edge and Brave.
- **Fixed daily schedule.** By default 00:00–14:00, 15:00–21:30 and 23:30–24:00, in the phone's local time.
- **A wall, not a nag.** A full-screen block page shows when the block ends and one short line ("Close it. Get back to work."). Its only button goes to the home screen, never back into the blocked app.
- **Protects itself around the clock.** Settings screens that could switch it off, force-stop, pause or uninstall it are closed on sight ("Nice try.").
- **Clock tampering doesn't help.** If automatic date/time or time zone is turned off, everything stays blocked until it's turned back on.
- **Tiny and private.** About 425 lines of Kotlin, no AndroidX, no third-party libraries, no network access and no permissions besides one Accessibility Service.
- **Always reversible.** `adb uninstall` and Android Safe Mode always remove it. It never makes a change to the phone you can't undo.

## How it works

The app is a single [Accessibility Service](https://developer.android.com/guide/topics/ui/accessibility/service) that listens for window changes:

1. **Blocked app opened** during a block window → the block screen is shown on top.
2. **Supported browser in front** → the service reads the address bar by its view id. If the host is a blocked domain or one of its subdomains, the block screen is shown.
3. **Guarded system app in front** (Settings, Accessibility settings, package installer, Digital Wellbeing) → if the screen mentions "Social Blocker", it's closed. This runs 24/7, otherwise the blocker could be switched off during free time and stay off.

The block screen runs in its own task, is hidden from Recents and finishes as soon as it leaves the foreground, so Back and Recents can't drop you back into the app you were trying to open.

## Tech stack

| | |
|---|---|
| Language | Kotlin 2.0 |
| UI | Plain Android Views built in code, no XML layouts, no AndroidX |
| Build | Gradle 8.9 (wrapper), Android Gradle Plugin 8.7, JDK 17 |
| Android | minSdk 26 (Android 8.0), targetSdk 34 |
| Tests | JUnit 4 unit tests for the schedule and URL matching |
| Fonts | [Barlow](https://github.com/jpt/barlow), SIL Open Font License |

## Project structure

```
app/src/main/java/com/example/socialblocker/
├── Rules.kt          # Everything that's enforced: hours, apps, domains, browsers, guarded apps, messages
├── BlockerService.kt # The Accessibility Service that decides when to block
├── BlockActivity.kt  # The full-screen block wall
├── MainActivity.kt   # Status screen and the two setup steps
└── Ui.kt             # Shared views: palette, type, the time strip, buttons
app/src/test/.../RulesTest.kt   # Unit tests for the schedule and URL matching
```

## Getting started

You need a PC with the Android SDK, an Android phone and a USB cable.

```sh
./gradlew assembleDebug          # gradlew.bat on Windows
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then set the battery to **Unrestricted** first and turn on the Accessibility service second. The order matters, because once protection is on the app's own Settings pages are locked.

Full steps, including Samsung's "restricted settings" quirk and how to get out in an emergency, are in **[docs/INSTALLATION.md](docs/INSTALLATION.md)**.

## Customizing

All the rules live in [`Rules.kt`](app/src/main/java/com/example/socialblocker/Rules.kt). Change the hours, add an app or a domain, rebuild and reinstall. See **[docs/CUSTOMIZING.md](docs/CUSTOMIZING.md)** for examples.

## Limitations

This is a speed bump for your own impulses, not parental-control software. Known gaps:

- **Unlisted browsers aren't filtered.** Only the five browsers in `URL_BARS` are checked. Any other browser, or an in-app browser, gets through.
- **Address-bar ids can change.** A browser update that renames its URL bar view silently stops website blocking for that browser until the id in `Rules.kt` is updated.
- **Built and tested on one phone** (Samsung Galaxy S22 Ultra, One UI). Settings package names and screens differ between manufacturers, so self-protection may need new entries in `GUARDED_APPS` on other devices.
- **Safe Mode and `adb` always win.** That's on purpose: see [Reversibility](docs/INSTALLATION.md#emergency-exit).

## Disclaimer

Not affiliated with or endorsed by Instagram, YouTube, X, LinkedIn or their owners. Their names appear only to identify the apps being blocked.

## License

The bundled Barlow fonts are licensed under the [SIL Open Font License 1.1](FONT-LICENSE-OFL.txt).
