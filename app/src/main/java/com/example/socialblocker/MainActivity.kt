package com.example.socialblocker

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import java.time.LocalTime

class MainActivity : Activity() {

    override fun onResume() {
        super.onResume()
        paintWindow()
        val on = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("$packageName/") == true

        val page = column().apply {
            add(label(30f, R.font.barlow_condensed_bold, text = getString(R.string.app_name)), top = 32)
            add(timeCard(), top = 24)

            if (on) {
                val wall = currentWall()
                add(stamp(wall?.stamp ?: Rules.fmt(Rules.nextBlockStart(LocalTime.now())),
                    if (wall != null) Ui.RED else Ui.INK), top = 12, height = dpi(118))
                add(caption(wall?.caption ?: "Free until"), top = 6)
            } else {
                add(stamp("OFF", Ui.INK), top = 12, height = dpi(118))
                add(caption("Protection is"), top = 6)
                add(step(1, "Battery: Unrestricted",
                    "Do this first. Once protection is on, this app's settings pages lock.",
                    "Open app settings", filled = false) {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
                }, top = 36)
                add(step(2, "Turn on protection",
                    "Installed apps → Social Blocker → On.",
                    "Open Accessibility", filled = true) {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }, top = 28)
            }

            add(row("Hours", Rules.WINDOWS.joinToString("\n") { (s, e) -> "${Rules.fmt(s)}–${Rules.fmt(e)}" }, "Every day"), top = 32)
            add(row("Apps", Rules.BLOCKED_APPS.values.joinToString(", ")))
            add(row("Websites", Rules.BLOCKED_DOMAINS.joinToString(", "), "In Chrome, Samsung Internet, Firefox, Edge and Brave"))
            if (on) add(label(15f, R.font.barlow_medium, Ui.SEPIA, text = "The rules live in the code. There is no off switch."), top = 20)
            setPadding(paddingLeft, 0, paddingRight, dpi(40))
        }
        setContentView(ScrollView(this).apply { addView(page) })
    }

    /** One ordered setup step: red numeral, title, why, and the button that goes there. */
    private fun step(n: Int, title: String, body: String, action: String, filled: Boolean, go: () -> Unit) =
        LinearLayout(this).apply {
            addView(label(34f, R.font.barlow_condensed_bold, Ui.RED, text = "$n").apply {
                includeFontPadding = false
            }, LinearLayout.LayoutParams(dpi(36), LinearLayout.LayoutParams.WRAP_CONTENT))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                add(label(19f, R.font.barlow_semibold, text = title))
                add(label(16f, R.font.barlow_medium, Ui.SEPIA, text = body).apply { setLineSpacing(0f, 1.15f) }, top = 4)
                add(pill(action, filled, go), top = 14)
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }

    /** A ruled time-card row: hairline, tracked caption, value, optional quieter note. */
    private fun row(name: String, value: String, note: String? = null) = column(padH = 0).apply {
        add(View(context).apply { setBackgroundColor(Ui.RULE) }, height = dpi(1))
        add(caption(name), top = 14)
        add(label(18f, R.font.barlow_medium, text = value).apply { setLineSpacing(0f, 1.15f) }, top = 4)
        if (note != null) add(label(16f, R.font.barlow_medium, Ui.SEPIA, text = note), top = 2)
        setPadding(0, 0, 0, dpi(16))
    }
}
