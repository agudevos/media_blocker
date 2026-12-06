package com.example.socialblocker

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.time.LocalTime

/** Time-card palette: card-stock cream, ink, punch red. */
object Ui {
    const val CREAM = 0xFFF1E7D4.toInt()
    const val INK = 0xFF2A2420.toInt()
    const val RED = 0xFFB8321E.toInt()      // 4.8:1 on cream
    const val SEPIA = 0xFF6E5A45.toInt()    // secondary text, 5:1 on cream
    const val RULE = 0xFFC9B79C.toInt()     // hairline dividers
    const val SLOT = 0xFF957F63.toInt()     // hollow slots, 3:1 on cream so free hours read as printed boxes
    const val ON_RED = 0xFFF8EFE0.toInt()
}

fun Context.dp(v: Float): Float = v * resources.displayMetrics.density
fun Context.dpi(v: Int): Int = dp(v.toFloat()).toInt()

fun Activity.paintWindow() {
    window.statusBarColor = Ui.CREAM
    window.navigationBarColor = Ui.CREAM
    @Suppress("DEPRECATION")
    window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
}

fun Context.label(sp: Float, font: Int, color: Int = Ui.INK, tracking: Float = 0f, text: CharSequence = "") =
    TextView(this).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        typeface = resources.getFont(font)
        setTextColor(color)
        letterSpacing = tracking
        breakStrategy = android.text.Layout.BREAK_STRATEGY_BALANCED // no lone last word
        this.text = text
    }

/** Tracked condensed caps, the time card's printed column heads. */
fun Context.caption(text: String, color: Int = Ui.SEPIA) =
    label(15f, R.font.barlow_condensed_semibold, color, 0.16f, text.uppercase())

fun Context.pill(text: String, filled: Boolean, onClick: () -> Unit) = Button(this).apply {
    this.text = text
    isAllCaps = false
    stateListAnimator = null
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
    typeface = resources.getFont(R.font.barlow_semibold)
    setTextColor(if (filled) Ui.ON_RED else Ui.RED)
    minHeight = dpi(56)
    val shape = GradientDrawable().apply {
        cornerRadius = dp(28f)
        if (filled) setColor(Ui.RED) else setStroke(dpi(2), Ui.RED)
    }
    val ripple = if (filled) 0x33F8EFE0 else 0x26B8321E
    background = RippleDrawable(ColorStateList.valueOf(ripple), shape, null)
    setOnClickListener { onClick() }
}

fun Context.column(padH: Int = 28) = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dpi(padH), 0, dpi(padH), 0)
}

fun LinearLayout.add(v: View, top: Int = 0, height: Int = LinearLayout.LayoutParams.WRAP_CONTENT, weight: Float = 0f) {
    addView(v, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, height, weight).apply {
        topMargin = context.dpi(top)
    })
}

/** Today as a time card: 48 half-hour slots, blocked ones punched red, a triangle under now. */
class DayStrip(context: Context) : View(context) {
    private val now = LocalTime.now()
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Ui.RED }
    private val hollow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = context.dp(1f); color = Ui.SLOT
    }
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Ui.INK }
    private val ticks = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Ui.SEPIA
        typeface = context.resources.getFont(R.font.barlow_condensed_semibold)
        textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 13f, context.resources.displayMetrics)
    }
    private val slotH = context.dp(52f)

    init {
        val hours = Rules.WINDOWS.joinToString(", ") { (s, e) -> "${Rules.fmt(s)} to ${Rules.fmt(e)}" }
        contentDescription = "Today. Blocked $hours. Now ${Rules.fmt(now)}."
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val h = slotH + context.dp(14f) + ticks.textSize + context.dp(8f)
        setMeasuredDimension(getDefaultSize(suggestedMinimumWidth, widthSpec), h.toInt())
    }

    override fun onDraw(c: Canvas) {
        val gap = context.dp(1.5f)
        val w = (width - gap * 47) / 48
        val half = hollow.strokeWidth / 2
        for (i in 0 until 48) {
            val x = i * (w + gap)
            if (Rules.blockedUntil(LocalTime.of(i / 2, i % 2 * 30)) != null) {
                c.drawRoundRect(RectF(x, 0f, x + w, slotH), dp(1f), dp(1f), fill)
            } else {
                c.drawRoundRect(RectF(x + half, half, x + w - half, slotH - half), dp(1f), dp(1f), hollow)
            }
        }
        val cx = (now.hour * 2 + now.minute / 30) * (w + gap) + w / 2
        val top = slotH + dp(4f)
        c.drawPath(Path().apply {
            moveTo(cx, top); lineTo(cx + dp(6f), top + dp(8f)); lineTo(cx - dp(6f), top + dp(8f)); close()
        }, ink)
        val base = height - dp(2f)
        listOf(0, 6, 12, 18, 24).forEach { h ->
            val x = h * 2 * (w + gap)
            ticks.textAlign = when (h) { 0 -> Paint.Align.LEFT; 24 -> Paint.Align.RIGHT; else -> Paint.Align.CENTER }
            c.drawText("%02d".format(h), x.coerceAtMost(width.toFloat()), base, ticks)
        }
    }

    private fun dp(v: Float) = context.dp(v)
}

/** The strip inside its ink-ruled card. */
fun Context.timeCard() = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dpi(14), dpi(16), dpi(14), dpi(10))
    background = GradientDrawable().apply { cornerRadius = dp(6f); setStroke(dpi(2), Ui.INK) }
    addView(DayStrip(context))
}

/** The stamped time: huge red condensed numerals, shrinking to fit longer words. */
fun Context.stamp(text: String, color: Int = Ui.RED) = label(112f, R.font.barlow_condensed_bold, color, -0.01f, text).apply {
    maxLines = 1
    includeFontPadding = false
    setAutoSizeTextTypeUniformWithConfiguration(48, 112, 4, TypedValue.COMPLEX_UNIT_SP)
    gravity = Gravity.START or Gravity.BOTTOM
}
