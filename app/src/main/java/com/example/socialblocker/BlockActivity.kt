package com.example.socialblocker

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout

/** Full-screen wall shown over a blocked app. The only way out is the home screen. */
class BlockActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        paintWindow()
        val wall = column().apply {
            add(timeCard(), top = 72)
            add(stamp(intent.getStringExtra(STAMP).orEmpty()).also { punch(it) }, top = 48, height = dpi(118))
            add(caption(intent.getStringExtra(CAPTION).orEmpty()), top = 6)
            add(label(22f, R.font.barlow_medium, text = intent.getStringExtra(LINE).orEmpty()).apply {
                setLineSpacing(0f, 1.2f)
            }, top = 28)
            add(FrameLayout(context), height = 0, weight = 1f)
            add(pill("Back to work", filled = true) { goHome() })
            setPadding(paddingLeft, 0, paddingRight, dpi(28))
        }
        setContentView(wall)
    }

    /** The time card's one motion: the stamp lands like a punch-clock strike. Skipped under Remove animations. */
    private fun punch(v: View) {
        if (!ValueAnimator.areAnimatorsEnabled()) return
        v.pivotX = 0f
        v.pivotY = dp(118f) // the stamp's fixed height: it strikes down onto its baseline
        v.scaleX = 1.18f
        v.scaleY = 1.18f
        v.animate().scaleX(1f).scaleY(1f).setStartDelay(60).setDuration(240)
            .setInterpolator(DecelerateInterpolator(2.5f)).start()
    }

    @Deprecated("Back must not return to the blocked app")
    override fun onBackPressed() = goHome()

    // Never linger in the background with a stale time.
    override fun onStop() {
        super.onStop()
        finish()
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    companion object {
        private const val STAMP = "stamp"
        private const val CAPTION = "caption"
        private const val LINE = "line"

        /** Accessibility services may start activities from the background; bursts reuse the one instance. */
        fun show(ctx: Context, stamp: String, caption: String, line: String) = ctx.startActivity(
            Intent(ctx, BlockActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
                .putExtra(STAMP, stamp)
                .putExtra(CAPTION, caption)
                .putExtra(LINE, line)
        )
    }
}
