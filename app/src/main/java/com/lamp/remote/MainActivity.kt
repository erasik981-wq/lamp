package com.lamp.remote

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private lateinit var ir: ConsumerIrManager

    private fun nec(cmd: Int): IntArray {
        val p = ArrayList<Int>()
        p.add(9000); p.add(4500)
        for (b in intArrayOf(0, 255, cmd, cmd xor 255)) {
            for (i in 0..7) {
                p.add(560)
                p.add(if (((b shr i) and 1) == 1) 1690 else 560)
            }
        }
        p.add(560)
        return p.toIntArray()
    }

    private fun send(cmd: Int?) {
        if (cmd == null) {
            Toast.makeText(this, "Код не найден", Toast.LENGTH_SHORT).show()
            return
        }
        if (ir.hasIrEmitter()) ir.transmit(38000, nec(cmd))
        else Toast.makeText(this, "Нет ИК-порта", Toast.LENGTH_SHORT).show()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, r: Int, oval: Boolean = false): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(color)
        if (oval) g.shape = GradientDrawable.OVAL else g.cornerRadius = dp(r).toFloat()
        return g
    }

    private fun key(label: String, cmd: Int?, w: Int, h: Int, round: Boolean,
                    bg: Int = Color.rgb(238, 238, 240), fg: Int = Color.rgb(40, 40, 45)): TextView {
        val t = TextView(this)
        t.text = label
        t.gravity = Gravity.CENTER
        t.textSize = 14f
        t.setTypeface(null, Typeface.BOLD)
        t.setTextColor(fg)
        t.background = shape(bg, 28, round)
        t.alpha = if (cmd == null) 0.45f else 1f
        t.setOnClickListener { send(cmd) }
        val lp = LinearLayout.LayoutParams(dp(w), dp(h))
        lp.setMargins(dp(6), dp(6), dp(6), dp(6))
        t.layoutParams = lp
        return t
    }

    private fun hrow(vararg v: View): LinearLayout {
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        r.gravity = Gravity.CENTER
        for (x in v) r.addView(x)
        return r
    }

    private fun spacer(): View {
        val s = View(this)
        s.layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
        return s
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView {
        val t = TextView(this)
        t.text = text
        t.textSize = size
        t.setTextColor(color)
        t.gravity = Gravity.CENTER
        if (bold) t.setTypeface(null, Typeface.BOLD)
        return t
    }

    private fun wide(r: LinearLayout): LinearLayout {
        r.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT)
        return r
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        ir = getSystemService(Context.CONSUMER_IR_SERVICE) as ConsumerIrManager

        val red = Color.rgb(220, 60, 40)
        val body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        body.gravity = Gravity.CENTER_HORIZONTAL
        body.background = shape(Color.WHITE, 40)
        body.setPadding(dp(20), dp(24), dp(20), dp(24))

        body.addView(label("IN HOME", 22f, Color.rgb(30, 30, 35), true))
        val sub = label("Comfort Mystery", 14f, Color.GRAY, false)
        sub.setPadding(0, 0, 0, dp(12))
        body.addView(sub)

        val top = wide(hrow(
            key("⏻", 0x46, 56, 56, true, red, Color.WHITE),
            spacer(),
            key("30min", null, 76, 44, false)))
        body.addView(top)
        body.addView(wide(hrow(key("⟲", 0x45, 56, 56, true), spacer())))

        val pad = LinearLayout(this)
        pad.orientation = LinearLayout.VERTICAL
        pad.gravity = Gravity.CENTER
        pad.background = shape(Color.rgb(246, 246, 248), 0, true)
        pad.setPadding(dp(10), dp(10), dp(10), dp(10))
        pad.addView(hrow(key("☀+", 0x40, 60, 60, true)))
        pad.addView(hrow(
            key("K−", null, 60, 60, true),
            key("☾", 0x15, 60, 60, true),
            key("K+", 0x5e, 60, 60, true)))
        pad.addView(hrow(key("☀−", 0x53, 60, 60, true)))
        val padLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT)
        padLp.setMargins(0, dp(8), 0, dp(8))
        pad.layoutParams = padLp
        body.addView(pad)

        val pill = hrow(
            key("20%", 0x15, 78, 48, false, Color.TRANSPARENT),
            key("50%", 0x1c, 78, 48, false, Color.TRANSPARENT),
            key("100%", 0x18, 78, 48, false, Color.TRANSPARENT))
        pill.background = shape(Color.rgb(238, 238, 240), 30)
        body.addView(pill)

        body.addView(hrow(
            key("3000K", 0x0c, 76, 76, true),
            key("4000K", 0x07, 76, 76, true),
            key("6500K", 0x09, 76, 76, true)))

        val wrap = FrameLayout(this)
        wrap.setPadding(dp(16), dp(24), dp(16), dp(24))
        wrap.addView(body)
        val sv = ScrollView(this)
        sv.setBackgroundColor(Color.rgb(24, 24, 28))
        sv.addView(wrap)
        setContentView(sv)
    }
}
