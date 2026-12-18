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
    private val TITLE = "IN HOME"
    private val SUBTITLE = "INhome Comfort Mystery"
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

    private fun shape(color: Int, radiusDp: Int, oval: Boolean = false): GradientDrawable {
        val g = GradientDrawable()
        g.setColor(color)
        if (oval) g.shape = GradientDrawable.OVAL else g.cornerRadius = dp(radiusDp).toFloat()
        return g
    }

    private fun key(label: String, cmd: Int?, wDp: Int, hDp: Int, round: Boolean,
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
        val lp = LinearLayout.LayoutParams(dp(wDp), dp(hDp))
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

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        ir = getSystemService(Context.CONSUMER_IR_SERVICE) as ConsumerIrManager

        val red = Color.rgb(220, 60, 40)
        val body = LinearLayout(this)
        body.orientation = LinearLayout.VERTICAL
        body.gravity = Gravity.CENTER_HORIZONTAL
        body.background = shape(Color.WHITE, 40)
        body.setPadding(dp(20), dp(24), dp(20), dp(24))

        val title = TextV
