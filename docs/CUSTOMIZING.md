# Customizing the rules

← [Back to README](../README.md)

Everything the blocker enforces lives in one file: [`app/src/main/java/com/example/socialblocker/Rules.kt`](../app/src/main/java/com/example/socialblocker/Rules.kt). There's deliberately no in-app way to change it. Edit the file, run the tests, then [rebuild and reinstall](INSTALLATION.md#updating).

```sh
./gradlew test assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The status screen reads these lists directly, so it always shows what's actually enforced.

## Block hours: `WINDOWS`

Each window is `start to end` in the phone's local time, every day. The start is inclusive and the end is exclusive. Use `LocalTime.MAX` for "until midnight".

```kotlin
val WINDOWS = listOf(
    LocalTime.of(9, 0) to LocalTime.of(12, 30),
    LocalTime.of(13, 30) to LocalTime.of(18, 0),
)
```

A window that ends at `LocalTime.MAX` runs straight into one that starts at `LocalTime.MIDNIGHT`, so the block screen shows the real end time the next morning. Keep windows in order and non-overlapping.

## Blocked apps: `BLOCKED_APPS`

A map of package name to the name shown on the status screen. Find an app's package name in its Play Store URL (`?id=...`) or with:

```sh
adb shell pm list packages | grep -i tiktok
```

```kotlin
"com.zhiliaoapp.musically" to "TikTok",
```

## Blocked websites: `BLOCKED_DOMAINS`

Bare domains. Subdomains are matched automatically, so `"reddit.com"` also covers `www.reddit.com` and `old.reddit.com`.

## Supported browsers: `URL_BARS`

Browser package name to the view id of its address bar. Websites are only filtered in the browsers listed here. To add one, find its address bar id:

1. Open the browser on the connected phone with a page loaded.
2. Run `adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml`.
3. Search `ui.xml` for the URL text and copy that node's `resource-id`.

```kotlin
"com.opera.browser" to "com.opera.browser:id/url_field", // example: use the id you found
```

If a browser update renames its address bar, website blocking stops working in that browser until you update the id.

## Self-protection: `GUARDED_APPS`

System apps whose screens could switch the blocker off, force-stop it, pause it or uninstall it. Any of their screens that shows the text "Social Blocker" is closed, at any hour. The defaults cover stock Android and Samsung. On other manufacturers, add their Settings or Digital Wellbeing package if it differs.

Don't add anything here that would stop Safe Mode or `adb uninstall` from working. The blocker must always stay removable.

## Block screen lines: `MESSAGES`

One is picked at random each time the block screen appears. Keep them to one short line: the screen is read in two seconds.
