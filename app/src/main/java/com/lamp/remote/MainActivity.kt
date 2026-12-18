package com.lamp.remote

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var ir: ConsumerIrManager
    private var scan = 0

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

    private fun send(cmd: Int) {
        if (ir.hasIrEmitter()) ir.transmit(38000, nec(cmd))
        else Toast.makeText(this, "Нет ИК-порта", Toast.LENGTH_SHORT).show()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun btn(text: String, color: Int, action: () -> Unit): Button {
        val b = Button(this)
        b.text = text
        b.setTextColor(Color.WHITE)
        b.setBackgroundColor(color)
        b.setOnClickListener { action() }
        val lp = LinearLayout.LayoutParams(0, dp(64), 1f)
        lp.setMargins(dp(4), dp(4), dp(4), dp(4))
        b.layoutParams = lp
        return b
    }

    private fun row(root: LinearLayout, vararg v: Button) {
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        for (x in v) r.addView(x)
        root.addView(r)
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        ir = getSystemService(Context.CONSUMER_IR_SERVICE) as ConsumerIrManager
        val gray = Color.rgb(70, 70, 75)
        val red = Color.rgb(200, 40, 30)
        val warm = Color.rgb(170, 110, 30)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(12), dp(24), dp(12), dp(12))
        root.setBackgroundColor(Color.rgb(20, 20, 24))

        row(root, btn("Вкл/Выкл", red) { send(0x46) }, btn("Мигнуть", gray) { send(0x47) })
        row(root, btn("Режим", gray) { send(0x45) })
        row(root, btn("Ярче", gray) { send(0x40) }, btn("Темнее", gray) { send(0x53) })
        row(root, btn("Холоднее K+", gray) { send(0x5e) })
        row(root, btn("20%", gray) { send(0x15) }, btn("50%", gray) { send(0x1c) }, btn("100%", gray) { send(0x18) })
        row(root, btn("3000K", warm) { send(0x0c) }, btn("Жёлтый", warm) { send(0x07) }, btn("Белый", gray) { send(0x09) })

        val info = TextView(this)
        info.setTextColor(Color.LTGRAY)
        info.gravity = Gravity.CENTER
        info.text = "Поиск кодов: 0x00"
        fun show() { info.text = "Поиск кодов: 0x" + scan.toString(16).padStart(2, '0') }
        row(root, btn("<", gray) { scan = (scan + 255) % 256; show() },
            btn("Отправить", gray) { send(scan) },
            btn(">", gray) { scan = (scan + 1) % 256; show() })
        root.addView(info)
        val sv = ScrollView(this)
        sv.setBackgroundColor(Color.rgb(20, 20, 24))
        sv.addView(root)
        setContentView(sv)
    }
}
