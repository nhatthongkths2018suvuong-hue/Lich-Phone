package com.example.lich

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class ConvertActivity : Activity() {

    private var solarMode = true
    private var updating = false
    private var curSolar: IntArray? = null

    private lateinit var etD: EditText
    private lateinit var etM: EditText
    private lateinit var etY: EditText
    private lateinit var cbLeap: CheckBox
    private lateinit var tvResult: TextView
    private lateinit var btnSolar: Button
    private lateinit var btnLunar: Button
    private lateinit var btnView: Button
    private lateinit var tvD: TextView
    private lateinit var tvM: TextView
    private lateinit var tvY: TextView

    private val navy = Color.parseColor("#1414B4")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun roundBg(color: Int, stroke: Int = Color.TRANSPARENT) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(14).toFloat(); setStroke(dp(2), stroke)
    }

    private fun label(text: String) = TextView(this).apply {
        this.text = text; textSize = 16f; setTextColor(navy); typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
    }

    private fun field(maxLen: Int) = EditText(this).apply {
        inputType = InputType.TYPE_CLASS_NUMBER
        filters = arrayOf(InputFilter.LengthFilter(maxLen))
        gravity = Gravity.CENTER
        textSize = 24f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(navy)
        background = roundBg(0xCCFFFFFF.toInt(), 0xFFB98A12.toInt())
        setPadding(dp(8), dp(10), dp(8), dp(10))
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) { if (!updating) compute() }
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val d0 = intent.getIntExtra("d", 1)
        val m0 = intent.getIntExtra("m", 1)
        val y0 = intent.getIntExtra("y", 2000)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFFF8C8D2.toInt(), 0xFFFBDDDF.toInt(), 0xFFFAEAA8.toInt())
            )
        }
        root.addView(
            HeaderView(this, "Đổi ngày"),
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )

        val scroll = ScrollView(this)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(20))
        }
        scroll.addView(box)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        // Chọn chiều đổi
        val modeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        btnSolar = Button(this).apply { text = "Dương → Âm"; isAllCaps = false; textSize = 16f }
        btnLunar = Button(this).apply { text = "Âm → Dương"; isAllCaps = false; textSize = 16f }
        val lpMode = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(dp(4), 0, dp(4), 0)
        }
        modeRow.addView(btnSolar, lpMode)
        modeRow.addView(btnLunar, lpMode)
        box.addView(modeRow)

        // Ô nhập
        etD = field(2); etM = field(2); etY = field(4)
        tvD = label("Ngày"); tvM = label("Tháng"); tvY = label("Năm")
        val labels = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val inputs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val lpCell = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(dp(6), 0, dp(6), 0)
        }
        val lpYear = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f).apply {
            setMargins(dp(6), 0, dp(6), 0)
        }
        labels.addView(tvD, lpCell); labels.addView(tvM, lpCell); labels.addView(tvY, lpYear)
        inputs.addView(etD, lpCell); inputs.addView(etM, lpCell); inputs.addView(etY, lpYear)
        val lpTop = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(20) }
        box.addView(labels, lpTop)
        box.addView(inputs)

        cbLeap = CheckBox(this).apply {
            text = "Tháng nhuận"; textSize = 17f; setTextColor(navy)
            setOnCheckedChangeListener { _, _ -> if (!updating) compute() }
        }
        box.addView(cbLeap, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(8); gravity = Gravity.CENTER_HORIZONTAL })

        // Kết quả
        tvResult = TextView(this).apply {
            textSize = 20f; setTextColor(navy); typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundBg(0xB3FFFFFF.toInt())
            setPadding(dp(14), dp(18), dp(14), dp(18))
        }
        box.addView(tvResult, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(22) })

        btnView = Button(this).apply {
            text = "Xem ngày này"; isAllCaps = false; textSize = 18f
            setTextColor(Color.WHITE); typeface = Typeface.DEFAULT_BOLD
            background = roundBg(0xFFE0A820.toInt())
            setOnClickListener {
                val r = curSolar
                if (r != null) {
                    setResult(RESULT_OK, Intent().putExtra("d", r[0]).putExtra("m", r[1]).putExtra("y", r[2]))
                    finish()
                }
            }
        }
        box.addView(btnView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52))
            .apply { topMargin = dp(18) })

        btnSolar.setOnClickListener { switchMode(true) }
        btnLunar.setOnClickListener { switchMode(false) }

        setContentView(root)

        // Khởi tạo: dương lịch = ngày đang xem
        updating = true
        etD.setText(d0.toString()); etM.setText(m0.toString()); etY.setText(y0.toString())
        updating = false
        applyModeStyle()
        compute()
    }

    private fun applyModeStyle() {
        fun style(b: Button, on: Boolean) {
            b.background = roundBg(if (on) 0xFFE0A820.toInt() else 0xCCFFFFFF.toInt(), 0xFFB98A12.toInt())
            b.setTextColor(if (on) Color.WHITE else navy)
            b.typeface = Typeface.DEFAULT_BOLD
        }
        style(btnSolar, solarMode)
        style(btnLunar, !solarMode)
        cbLeap.visibility = if (solarMode) android.view.View.GONE else android.view.View.VISIBLE
    }

    private fun switchMode(solar: Boolean) {
        if (solar == solarMode) return
        val cur = curSolar
        solarMode = solar
        if (cur != null) {
            updating = true
            if (solar) {
                etD.setText(cur[0].toString()); etM.setText(cur[1].toString()); etY.setText(cur[2].toString())
                cbLeap.isChecked = false
            } else {
                val l = Lunar.solarToLunar(cur[0], cur[1], cur[2])
                etD.setText(l.day.toString()); etM.setText(l.month.toString()); etY.setText(l.year.toString())
                cbLeap.isChecked = l.leap
            }
            updating = false
        }
        applyModeStyle()
        compute()
    }

    private fun fail(msg: String) {
        curSolar = null
        tvResult.text = msg
        btnView.isEnabled = false
        btnView.alpha = 0.5f
    }

    private fun ok(text: String, solar: IntArray) {
        curSolar = solar
        tvResult.text = text
        btnView.isEnabled = true
        btnView.alpha = 1f
    }

    private fun compute() {
        val d = etD.text.toString().toIntOrNull()
        val m = etM.text.toString().toIntOrNull()
        val y = etY.text.toString().toIntOrNull()
        if (d == null || m == null || y == null) { fail("Nhập đủ ngày, tháng, năm"); return }
        if (y < 1900 || y > 2199) { fail("Năm hợp lệ: 1900 – 2199"); return }
        if (m < 1 || m > 12) { fail("Tháng không hợp lệ"); return }

        if (solarMode) {
            if (d < 1 || d > Lunar.daysInMonth(m, y)) { fail("Ngày dương lịch không hợp lệ"); return }
            val l = Lunar.solarToLunar(d, m, y)
            val jd = Lunar.jdFromDate(d, m, y)
            ok(
                "Âm lịch: ${l.day}/${l.month}${if (l.leap) " (nhuận)" else ""}/${l.year}\n" +
                    "Ngày ${Lunar.dayCanChi(jd)}, tháng ${Lunar.monthCanChi(l.month, l.year)}, năm ${Lunar.yearCanChi(l.year)}\n" +
                    Lunar.WEEKDAYS[Lunar.weekday(jd)],
                intArrayOf(d, m, y)
            )
        } else {
            val leap = cbLeap.isChecked
            val r = if (d in 1..30) Lunar.lunarToSolar(d, m, y, leap) else null
            if (r == null) { fail("Ngày âm lịch không hợp lệ"); return }
            val back = Lunar.solarToLunar(r[0], r[1], r[2])
            if (back.day != d || back.month != m || back.leap != leap) { fail("Ngày âm lịch không hợp lệ"); return }
            val jd = Lunar.jdFromDate(r[0], r[1], r[2])
            ok(
                "Dương lịch: ${r[0]}/${r[1]}/${r[2]}\n" +
                    "Ngày ${Lunar.dayCanChi(jd)}, tháng ${Lunar.monthCanChi(m, y)}, năm ${Lunar.yearCanChi(y)}\n" +
                    Lunar.WEEKDAYS[Lunar.weekday(jd)],
                r
            )
        }
    }
}
