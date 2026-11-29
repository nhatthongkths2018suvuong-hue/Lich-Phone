package com.example.lich

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

/** Màn hình lịch tháng. Toạ độ tham chiếu 1080 px rộng, co giãn theo màn hình. */
class MonthView(ctx: Context) : View(ctx) {

    var onPick: ((Int, Int, Int) -> Unit)? = null
    var onBack: (() -> Unit)? = null

    private var vy = 2000
    private var vm = 1
    private var selD = 0
    private var selM = 0
    private var selY = 0
    private var lunars: Array<LunarDate> = emptyArray()
    private var idx0 = 0
    private var todayD = 0
    private var todayM = 0
    private var todayY = 0

    private fun paint(size: Float, color: Int, bold: Boolean = true) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        textAlign = Paint.Align.CENTER
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    private val pTitle = paint(108f, Color.parseColor("#E81414")).apply { setShadowLayer(4f, 2f, 3f, 0x88000000.toInt()) }
    private val pArrow = paint(120f, Color.parseColor("#1414B4"))
    private val pYear = paint(42f, Color.parseColor("#1414B4"))
    private val pWd = paint(44f, Color.WHITE)
    private val pSolar = paint(58f, Color.parseColor("#101080"))
    private val pLunar = paint(32f, Color.parseColor("#555555"), bold = false)
    private val pBtn = paint(46f, Color.WHITE)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val gold = Ornament.goldPaint(300f, 380f)

    init {
        val c = Calendar.getInstance()
        todayD = c.get(Calendar.DAY_OF_MONTH)
        todayM = c.get(Calendar.MONTH) + 1
        todayY = c.get(Calendar.YEAR)
    }

    fun setSelected(d: Int, m: Int, y: Int) {
        selD = d; selM = m; selY = y
    }

    fun setMonth(year: Int, month: Int) {
        vy = year; vm = month
        val n = Lunar.daysInMonth(vm, vy)
        lunars = Array(n) { Lunar.solarToLunar(it + 1, vm, vy) }
        idx0 = (Lunar.weekday(Lunar.jdFromDate(1, vm, vy)) + 6) % 7
        invalidate()
    }

    private fun shift(delta: Int) {
        var mm = vm + delta
        var yy = vy
        if (mm < 1) { mm = 12; yy-- }
        if (mm > 12) { mm = 1; yy++ }
        if (yy < 1900 || yy > 2199) return
        setMonth(yy, mm)
    }

    // Hình học lưới (đơn vị tham chiếu)
    private val gridTop = 405f
    private val gridLeft = 20f
    private val cellW = 1040f / 7f
    private fun gridBottom(hr: Float) = hr - 260f
    private fun cellH(hr: Float) = (gridBottom(hr) - gridTop) / 6f

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val s = w / 1080f
        val hr = height / s

        c.drawPaint(Ornament.backgroundGradient(height.toFloat()))
        c.save()
        c.scale(s, s)

        Ornament.drawHeader(c)
        c.drawText(String.format(Locale.US, "%02d/%d", vm, vy), 540f, 206f, pTitle)
        c.drawText("‹", 110f, 200f, pArrow)
        c.drawText("›", 970f, 200f, pArrow)
        c.drawText("Năm " + Lunar.yearCanChi(lunars[minOf(14, lunars.size - 1)].year), 540f, 285f, pYear)

        // Hàng thứ
        c.drawRoundRect(RectF(20f, 312f, 1060f, 385f), 18f, 18f, gold)
        val names = arrayOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
        for (i in 0 until 7) {
            pWd.color = if (i == 6) Color.parseColor("#C00000") else Color.WHITE
            c.drawText(names[i], gridLeft + cellW * (i + 0.5f), 363f, pWd)
        }

        // Lưới ngày
        val ch = cellH(hr)
        for (dIdx in lunars.indices) {
            val day = dIdx + 1
            val pos = idx0 + dIdx
            val row = pos / 7
            val col = pos % 7
            val l = gridLeft + col * cellW + 4f
            val t = gridTop + row * ch + 4f
            val rect = RectF(l, t, l + cellW - 8f, t + ch - 8f)
            val isToday = day == todayD && vm == todayM && vy == todayY
            val isSel = day == selD && vm == selM && vy == selY

            fill.color = if (isToday) 0xFFF5B83A.toInt() else 0x99FFFFFF.toInt()
            c.drawRoundRect(rect, 16f, 16f, fill)
            if (isSel) {
                stroke.strokeWidth = 5f; stroke.color = 0xFFE81414.toInt()
                c.drawRoundRect(rect, 16f, 16f, stroke)
            }

            val sunday = col == 6
            pSolar.color = if (sunday) Color.parseColor("#D01010") else Color.parseColor("#101080")
            val cx = rect.centerX()
            c.drawText(day.toString(), cx, rect.centerY() + 4f, pSolar)

            val ld = lunars[dIdx]
            val label = if (ld.day == 1) "1/" + ld.month + (if (ld.leap) "N" else "") else ld.day.toString()
            pLunar.color = if (ld.day == 1) Color.parseColor("#C00000") else Color.parseColor("#555555")
            c.drawText(label, cx, rect.bottom - 14f, pLunar)
        }

        // Thanh dưới
        fill.color = 0xFF6E6B22.toInt()
        c.drawRect(0f, hr - 240f, 1080f, hr, fill)
        fill.color = 0xFF98A63A.toInt()
        c.drawRect(0f, hr - 240f, 1080f, hr - 233f, fill)
        val btn = Ornament.goldPaint(hr - 200f, hr - 90f)
        c.drawRoundRect(RectF(150f, hr - 200f, 480f, hr - 90f), 30f, 30f, btn)
        c.drawRoundRect(RectF(600f, hr - 200f, 930f, hr - 90f), 30f, 30f, btn)
        c.drawText("Hôm nay", 315f, hr - 128f, pBtn)
        c.drawText("Quay lại", 765f, hr - 128f, pBtn)

        c.restore()
    }

    private val detector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent) = true

        override fun onSingleTapUp(e: MotionEvent): Boolean {
            val s = width / 1080f
            val hr = height / s
            val x = e.x / s
            val y = e.y / s
            if (y < 270f) {
                if (x < 260f) shift(-1) else if (x > 820f) shift(1)
            } else if (y > hr - 210f) {
                if (x < 540f) setMonth(todayY, todayM) else onBack?.invoke()
            } else if (y >= gridTop && y < gridBottom(hr) && x >= gridLeft && x < gridLeft + 1040f) {
                val col = ((x - gridLeft) / cellW).toInt()
                val row = ((y - gridTop) / cellH(hr)).toInt()
                val day = row * 7 + col - idx0 + 1
                if (day in 1..lunars.size) onPick?.invoke(day, vm, vy)
            }
            return true
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy2: Float): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y
            if (abs(dx) > 120f && abs(dx) > abs(dy) * 1.5f) {
                shift(if (dx < 0) 1 else -1)
                return true
            }
            return false
        }
    })

    override fun onTouchEvent(event: MotionEvent): Boolean = detector.onTouchEvent(event)
}
