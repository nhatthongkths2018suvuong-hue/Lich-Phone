package com.example.lichviet

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import java.time.LocalDate
import java.time.YearMonth

class MonthActivity : Activity() {

    private lateinit var ym: YearMonth
    private lateinit var title: TextView
    private lateinit var grid: LinearLayout

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val start = LocalDate.ofEpochDay(
            intent.getLongExtra("epochDay", LocalDate.now().toEpochDay())
        )
        ym = YearMonth.from(start)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#FFF6E0"))
            setPadding(dp(8), dp(12), dp(8), dp(8))
        }

        // Thanh tiêu đề
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(navButton("◀") { ym = ym.minusMonths(1); rebuild() })
        title = TextView(this).apply {
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#B01010"))
            setTypeface(typeface, Typeface.BOLD)
        }
        header.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(navButton("▶") { ym = ym.plusMonths(1); rebuild() })
        root.addView(header)

        // Hàng tên thứ
        val names = arrayOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        val wk = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (i in 0 until 7) {
            wk.addView(
                TextView(this).apply {
                    text = names[i]
                    gravity = Gravity.CENTER
                    textSize = 15f
                    setPadding(0, dp(10), 0, dp(6))
                    setTextColor(if (i == 6) Color.parseColor("#D01010") else Color.parseColor("#5A4A20"))
                    setTypeface(typeface, Typeface.BOLD)
                },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
        }
        root.addView(wk)

        grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(grid, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val todayBtn = TextView(this).apply {
            text = "Hôm nay"
            gravity = Gravity.CENTER
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(0, dp(12), 0, dp(12))
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor("#C9981F"))
            }
            setOnClickListener {
                ym = YearMonth.now()
                rebuild()
            }
        }
        root.addView(
            todayBtn,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(6) }
        )

        setContentView(root)
        rebuild()
    }

    private fun navButton(label: String, onClick: () -> Unit): TextView = TextView(this).apply {
        text = label
        textSize = 24f
        gravity = Gravity.CENTER
        setTextColor(Color.parseColor("#8A5A00"))
        setPadding(dp(18), dp(8), dp(18), dp(8))
        setOnClickListener { onClick() }
    }

    private fun rebuild() {
        title.text = "Tháng ${ym.monthValue} / ${ym.year}"
        grid.removeAllViews()
        val offset = ym.atDay(1).dayOfWeek.value - 1
        val days = ym.lengthOfMonth()
        val rows = (offset + days + 6) / 7
        val today = LocalDate.now()
        var day = 1 - offset

        for (r in 0 until rows) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            grid.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
            for (c in 0 until 7) {
                val cell = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                }
                row.addView(
                    cell,
                    LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                        setMargins(dp(2), dp(2), dp(2), dp(2))
                    }
                )
                if (day in 1..days) {
                    val date = ym.atDay(day)
                    val l = LunarCalendar.solarToLunar(date)
                    val solar = TextView(this).apply {
                        text = day.toString()
                        textSize = 20f
                        setTypeface(typeface, Typeface.BOLD)
                        setTextColor(if (c == 6) Color.parseColor("#D01010") else Color.parseColor("#222222"))
                    }
                    val lunar = TextView(this).apply {
                        text = if (l.day == 1) "${l.day}/${l.month}" else l.day.toString()
                        textSize = 12f
                        setTextColor(if (l.day == 1) Color.parseColor("#C0392B") else Color.parseColor("#777777"))
                    }
                    cell.addView(solar)
                    cell.addView(lunar)
                    if (date == today) {
                        cell.background = GradientDrawable().apply {
                            cornerRadius = dp(12).toFloat()
                            setColor(Color.parseColor("#FFD966"))
                        }
                    }
                    cell.setOnClickListener {
                        setResult(RESULT_OK, Intent().putExtra("epochDay", date.toEpochDay()))
                        finish()
                    }
                }
                day++
            }
        }
    }
}
