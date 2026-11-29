package com.example.lichviet

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.time.LocalDate

class ConvertActivity : Activity() {

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun label(content: String, size: Float = 16f, bold: Boolean = false, color: String = "#222222") =
        TextView(this).apply {
            text = content
            textSize = size
            setTextColor(Color.parseColor(color))
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun edit(hintText: String, value: String) = EditText(this).apply {
        setText(value)
        hint = hintText
        inputType = InputType.TYPE_CLASS_NUMBER
        gravity = Gravity.CENTER
        textSize = 20f
        setSelectAllOnFocus(true)
    }

    private fun inputRow(d: EditText, m: EditText, y: EditText): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(d, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(m, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            addView(y, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.6f))
        }

    private fun describe(date: LocalDate): String {
        val l = LunarCalendar.solarToLunar(date)
        val leap = if (l.leap) " (nhuận)" else ""
        return "Dương lịch: ${LunarCalendar.weekdayName(date)}, " +
            "${date.dayOfMonth}/${date.monthValue}/${date.year}\n" +
            "Âm lịch: ${l.day}/${l.month}$leap/${l.year}\n" +
            "Ngày ${LunarCalendar.dayCanChi(date)}, tháng ${LunarCalendar.monthCanChi(l)}, " +
            "năm ${LunarCalendar.yearCanChi(l.year)}"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val today = LocalDate.now()
        val tl = LunarCalendar.solarToLunar(today)

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(24))
        }

        // ---- Dương -> Âm ----
        box.addView(label("Dương lịch → Âm lịch", 20f, true, "#B01010"))
        box.addView(label("Ngày / Tháng / Năm (dương)", 13f, false, "#666666"))
        val sd = edit("Ngày", today.dayOfMonth.toString())
        val sm = edit("Tháng", today.monthValue.toString())
        val sy = edit("Năm", today.year.toString())
        box.addView(inputRow(sd, sm, sy))
        val btn1 = Button(this).apply { text = "Đổi sang âm lịch" }
        box.addView(btn1)
        val res1 = label("", 17f, true, "#0A0A8C")
        res1.setPadding(0, dp(6), 0, dp(24))
        box.addView(res1)

        btn1.setOnClickListener {
            val d = sd.text.toString().toIntOrNull()
            val m = sm.text.toString().toIntOrNull()
            val y = sy.text.toString().toIntOrNull()
            val date = try {
                LocalDate.of(y!!, m!!, d!!)
            } catch (e: Throwable) {
                null
            }
            if (date == null || date.year !in 1900..2100) {
                res1.text = "Ngày dương lịch không hợp lệ (năm 1900–2100)."
            } else {
                res1.text = describe(date)
            }
        }

        // ---- Âm -> Dương ----
        box.addView(label("Âm lịch → Dương lịch", 20f, true, "#B01010"))
        box.addView(label("Ngày / Tháng / Năm (âm)", 13f, false, "#666666"))
        val ld = edit("Ngày", tl.day.toString())
        val lm = edit("Tháng", tl.month.toString())
        val ly = edit("Năm", tl.year.toString())
        box.addView(inputRow(ld, lm, ly))
        val cbLeap = CheckBox(this).apply {
            text = "Tháng nhuận"
            isChecked = tl.leap
        }
        box.addView(cbLeap)
        val btn2 = Button(this).apply { text = "Đổi sang dương lịch" }
        box.addView(btn2)
        val res2 = label("", 17f, true, "#0A0A8C")
        res2.setPadding(0, dp(6), 0, 0)
        box.addView(res2)

        btn2.setOnClickListener {
            val d = ld.text.toString().toIntOrNull()
            val m = lm.text.toString().toIntOrNull()
            val y = ly.text.toString().toIntOrNull()
            if (d == null || m == null || y == null || y !in 1900..2100) {
                res2.text = "Ngày âm lịch không hợp lệ (năm 1900–2100)."
            } else {
                val date = LunarCalendar.lunarToSolar(d, m, y, cbLeap.isChecked)
                res2.text = if (date == null) {
                    "Ngày âm lịch này không tồn tại (tháng thiếu, hoặc năm đó không có tháng nhuận này)."
                } else {
                    describe(date)
                }
            }
        }

        setContentView(ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#FFF6E0"))
            addView(box)
        })
    }
}
