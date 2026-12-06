package com.example.socialblocker

import java.time.LocalTime

// Everything the blocker enforces. Deliberately hard-coded: change it here, rebuild, reinstall with adb.
object Rules {
    // Block windows, every day, phone's local time. Start inclusive, end exclusive.
    // LocalTime.MAX means "until midnight"; such a window runs on into one starting at 00:00.
    val WINDOWS = listOf(
        LocalTime.MIDNIGHT to LocalTime.of(14, 0),
        LocalTime.of(15, 0) to LocalTime.of(21, 30),
        LocalTime.of(23, 30) to LocalTime.MAX,
    )

    // Package -> name shown on the status screen.
    val BLOCKED_APPS = mapOf(
        "com.instagram.android" to "Instagram",
        "com.google.android.youtube" to "YouTube",
        "com.twitter.android" to "X",
        "com.linkedin.android" to "LinkedIn",
    )

    val BLOCKED_DOMAINS = listOf(
        "instagram.com", "youtube.com", "youtu.be", "x.com", "twitter.com", "linkedin.com",
    )

    // Browser package -> view id of its address bar.
    // shortcut: browsers not listed here are not filtered; add their url-bar id if you start using one.
    val URL_BARS = mapOf(
        "com.android.chrome" to "com.android.chrome:id/url_bar",
        "com.sec.android.app.sbrowser" to "com.sec.android.app.sbrowser:id/location_bar_edit_text",
        "org.mozilla.firefox" to "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
        "com.microsoft.emmx" to "com.microsoft.emmx:id/url_bar",
        "com.brave.browser" to "com.brave.browser:id/url_bar",
    )

    // Apps whose screens could switch the blocker off, force-stop, pause or uninstall it.
    // Any of their screens that shows our app name is closed, at any hour.
    val GUARDED_APPS = setOf(
        "com.android.settings",
        "com.samsung.accessibility",            // Samsung's Accessibility settings
        "com.google.android.packageinstaller",  // uninstall dialog
        "com.android.packageinstaller",
        "com.samsung.android.forest",           // Samsung Digital Wellbeing (can pause apps)
        "com.google.android.apps.wellbeing",
    )

    // Headlines on the block screen, one picked at random each time.
    val MESSAGES = listOf(
        "Close it. Get back to work.",
        "This is not what you sat down to do.",
        "The feed will still be there later. This hour won't.",
        "You made this rule for a reason. Keep it.",
        "Nothing in there beats finishing what you started.",
        "Five minutes of scrolling is never five minutes.",
        "Do the hard thing first.",
        "Future you is watching. Make them proud.",
        "Boredom is the price of focus. Pay it.",
        "You don't need a break. You need to start.",
    )

    /** End of the block window containing [t], or null when [t] is free time. */
    fun blockedUntil(t: LocalTime): LocalTime? {
        val end = WINDOWS.firstOrNull { (start, end) -> !t.isBefore(start) && t.isBefore(end) }?.second ?: return null
        if (end != LocalTime.MAX) return end
        return WINDOWS.firstOrNull { it.first == LocalTime.MIDNIGHT }?.second ?: end
    }

    /** HH:mm, with end-of-day shown as 24:00. */
    fun fmt(t: LocalTime): String = if (t == LocalTime.MAX) "24:00" else "%02d:%02d".format(t.hour, t.minute)

    /** Start of the next block window after [t], wrapping to tomorrow's first. */
    fun nextBlockStart(t: LocalTime): LocalTime =
        WINDOWS.map { it.first }.firstOrNull { it.isAfter(t) } ?: WINDOWS.first().first

    /** True when the address-bar text points at a blocked domain or one of its subdomains. */
    fun isBlockedUrl(text: String): Boolean {
        val host = text.trim().lowercase().substringAfter("://").takeWhile { it !in "/?#: " }
        return BLOCKED_DOMAINS.any { host == it || host.endsWith(".$it") }
    }
}
