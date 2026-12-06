package com.example.socialblocker

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import java.time.LocalTime

/** What the block wall says: stamped time, caption under it, one line. */
data class Wall(val stamp: String, val caption: String, val line: String)

/** The wall for right now, or null in free time. */
fun Context.currentWall(): Wall? {
    // A manually set clock or time zone could skip the windows, so treat it as always blocked.
    val autoClock = Settings.Global.getInt(contentResolver, Settings.Global.AUTO_TIME, 1) == 1 &&
        Settings.Global.getInt(contentResolver, Settings.Global.AUTO_TIME_ZONE, 1) == 1
    if (!autoClock) return Wall("ALL DAY", "Blocked · clock set by hand", "Turn automatic date and time zone back on.")
    val until = Rules.blockedUntil(LocalTime.now()) ?: return null
    return Wall(Rules.fmt(until), "Blocked until", Rules.MESSAGES.random())
}

class BlockerService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return

        // Self-protection runs 24/7, otherwise it could be switched off in free time and stay off.
        if (pkg in Rules.GUARDED_APPS) {
            if (screenShowsMyName()) block(Wall("NICE TRY", "Social Blocker is protected", "It can't be switched off from the phone."))
            return
        }

        val wall = currentWall() ?: return
        if (pkg in Rules.BLOCKED_APPS) return block(wall)

        val barId = Rules.URL_BARS[pkg] ?: return
        val url = rootInActiveWindow?.findAccessibilityNodeInfosByViewId(barId)?.firstOrNull()?.text ?: return
        if (Rules.isBlockedUrl(url.toString())) block(wall)
    }

    private fun screenShowsMyName(): Boolean =
        rootInActiveWindow?.findAccessibilityNodeInfosByText(getString(R.string.app_name))?.isNotEmpty() == true

    private fun block(w: Wall) = BlockActivity.show(this, w.stamp, w.caption, w.line)

    override fun onInterrupt() {}
}
