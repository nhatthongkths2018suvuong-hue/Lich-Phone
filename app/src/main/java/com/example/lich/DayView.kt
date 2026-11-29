package com.example.lich

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Màn hình xem ngày. Toàn bộ bố cục được vẽ theo toạ độ của ảnh mẫu (1080 px rộng),
 * rồi co giãn theo chiều rộng màn hình. Phần trên neo vào mép trên, phần dưới neo vào mép dưới.
 */
class DayView(ctx: Context) : View(ctx) {

    var onMonth: (() -> Unit)? = null
    var onConvert: (() -> Unit)? = null
    var onSwipe: ((Int) -> Unit)? = null
    var onToday: (() -> Unit)? = null

    private var d = 1
    private var m = 1
    private var y = 2000
    private var jd = 0
    private var lunar = LunarDate(1, 1, 2000, false)
    private var quote = ""
    private var hoangDao = false
    private var bg: Bitmap? = null
    private var bgJd = -1

    // Chiều cao vùng dưới (tính từ y=82 của ảnh mẫu đến hết thanh dưới cùng)
    private val h0 = 2276f

    companion object {
        /** Độ nhạt của hình nền: 0 = giữ nguyên, 0.3 = nhạt vừa, 0.6 = rất nhạt, 1 = trắng hoàn toàn */
        const val BG_FADE = 0.65f
    }

    private fun paint(size: Float, color: Int, bold: Boolean = true, shadow: Boolean = false) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            textAlign = Paint.Align.CENTER
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            if (shadow) setShadowLayer(4f, 2f, 3f, 0x88000000.toInt())
        }

    private val pMonth = paint(108f, Color.parseColor("#E81414"), shadow = true)
    private val pBig = paint(420f, Color.parseColor("#E81414"), shadow = true)
    private val pWeekday = paint(98f, Color.parseColor("#14E014"), shadow = true)
    private val pLabel = paint(46f, Color.WHITE, shadow = true)
    private val pCanChi = paint(52f, Color.parseColor("#1414B4"))
    private val pClock = paint(52f, Color.parseColor("#20E0E8"), shadow = true)
    private val pLunarDay = paint(118f, Color.WHITE, shadow = true)
    private val pLunarMonth = paint(60f, Color.parseColor("#B9E01F"), shadow = true)
    private val pHoang = paint(46f, Color.WHITE, bold = false, shadow = true)
    private val pBtn = paint(40f, Color.WHITE, bold = false, shadow = true)
    private val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 45f
        color = Color.parseColor("#0A0A90")
        typeface = Typeface.DEFAULT_BOLD
        setShadowLayer(5f, 0f, 0f, Color.WHITE)
    }

    private val goldPanel = Ornament.goldPaint(1600f, 2043f)
    private val panelPath = Path().apply {
        moveTo(0f, 1663f)
        quadTo(70f, 1608f, 170f, 1653f)
        cubicTo(260f, 1693f, 360f, 1708f, 420f, 1733f)
        lineTo(540f, 1748f)
        lineTo(660f, 1733f)
        cubicTo(720f, 1708f, 820f, 1693f, 910f, 1653f)
        quadTo(1010f, 1608f, 1080f, 1663f)
        lineTo(1080f, 2043f)
        lineTo(0f, 2043f)
        close()
    }
    private val panelEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 5f; color = 0xFFB98A12.toInt()
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val timeFmt = SimpleDateFormat("H:mm:ss", Locale.US)

    private val octOuter = octagon(540f, 1838f, 145f)
    private val octInner = octagon(540f, 1838f, 122f)
    private val octOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = android.graphics.LinearGradient(
            0f, 1690f, 0f, 1985f,
            0xFFF4D56E.toInt(), 0xFFB48A18.toInt(), android.graphics.Shader.TileMode.CLAMP
        )
    }
    private val octInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = android.graphics.LinearGradient(
            0f, 1716f, 0f, 1960f,
            0xFFC9A21B.toInt(), 0xFF765A06.toInt(), android.graphics.Shader.TileMode.CLAMP
        )
    }

    private fun octagon(cx: Float, cy: Float, apothem: Float): Path {
        val r = apothem / cos(Math.toRadians(22.5)).toFloat()
        val p = Path()
        for (i in 0 until 8) {
            val a = Math.toRadians(22.5 + 45.0 * i)
            val px = cx + r * cos(a).toFloat()
            val py = cy + r * sin(a).toFloat()
            if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close()
        return p
    }

    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            invalidate()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        handler.post(tick)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    fun setDate(day: Int, month: Int, year: Int) {
        d = day; m = month; y = year
        jd = Lunar.jdFromDate(d, m, y)
        lunar = Lunar.solarToLunar(d, m, y)
        hoangDao = Lunar.isHoangDao(jd, lunar.month)
        quote = Content.quote(context, jd)
        bgJd = -1
        invalidate()
    }

    private fun ensureBackground() {
        if (bgJd == jd) return
        bgJd = jd
        bg = Content.loadBackground(context, jd, width, height)
    }

    override fun onDraw(c: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val s = w / 1080f
        ensureBackground()

        // ---- Hình nền ----
        val b = bg
        if (b != null) {
            val scale = maxOf(w / b.width, h / b.height)
            val dw = b.width * scale
            val dh = b.height * scale
            val dst = RectF((w - dw) / 2, (h - dh) / 2, (w + dw) / 2, (h + dh) / 2)
            c.drawBitmap(b, null, dst, null)
            // Phủ lớp trắng mờ để hình nền nhạt đi, dễ đọc chữ hơn
            fillPaint.shader = null
            fillPaint.color = Color.argb((BG_FADE * 255).toInt(), 255, 255, 255)
            c.drawRect(0f, 0f, w, h, fillPaint)
        } else {
            c.drawPaint(Ornament.backgroundGradient(h))
        }

        // Màu theo thứ: CN đỏ, T7 xanh lá, còn lại xanh lam
        val wd = Lunar.weekday(jd)
        val dateColor = when (wd) {
            0 -> Color.parseColor("#E81414")
            6 -> Color.parseColor("#12C812")
            else -> Color.parseColor("#1F4FE0")
        }
        pMonth.color = dateColor
        pBig.color = dateColor
        pWeekday.color = dateColor

        // ---- Phần trên (neo mép trên) ----
        c.save()
        c.scale(s, s)
        Ornament.drawHeader(c)
        c.drawText(String.format(Locale.US, "%02d/%d", m, y), 540f, 206f, pMonth)
        c.drawText(d.toString(), 540f, 603f, pBig)
        c.restore()

        // ---- Phần dưới (neo mép dưới) ----
        c.save()
        c.translate(0f, h - h0 * s)
        c.scale(s, s)

        // Danh ngôn
        if (quote.isNotEmpty()) {
            val layout = StaticLayout.Builder
                .obtain(quote, 0, quote.length, quotePaint, 1000)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .build()
            c.save()
            c.translate(40f, 1395f - layout.getLineBaseline(0))
            layout.draw(c)
            c.restore()
        }

        // Thứ
        c.drawText(Lunar.WEEKDAYS[wd], 540f, 1583f, pWeekday)

        // Panel vàng phía dưới
        c.drawPath(panelPath, goldPanel)
        c.drawPath(panelPath, panelEdge)
        fillPaint.shader = null
        fillPaint.color = 0xFF6E6B22.toInt()
        c.drawRect(0f, 2043f, 1080f, 2276f, fillPaint)
        fillPaint.color = 0xFF98A63A.toInt()
        c.drawRect(0f, 2043f, 1080f, 2050f, fillPaint)

        // Dải Hoàng Đạo / Hắc Đạo
        fillPaint.color = 0x66000000
        c.drawRect(0f, 1973f, 1080f, 2040f, fillPaint)
        c.drawText(if (hoangDao) "Ngày Hoàng Đạo" else "Ngày Hắc Đạo", 540f, 2026f, pHoang)
        fillPaint.color = if (hoangDao) 0xFFF7C531.toInt() else 0xFF555555.toInt()
        Ornament.drawStar(c, 328f, 2008f, 25f, fillPaint)
        Ornament.drawStar(c, 752f, 2008f, 25f, fillPaint)

        // Hình bát giác ở giữa: ngày/tháng âm
        c.drawPath(octOuter, octOuterPaint)
        strokePaint.strokeWidth = 4f; strokePaint.color = 0xFF8A6508.toInt()
        c.drawPath(octOuter, strokePaint)
        c.drawPath(octInner, octInnerPaint)
        strokePaint.strokeWidth = 3f; strokePaint.color = 0xFFF3DC8A.toInt()
        c.drawPath(octInner, strokePaint)
        c.drawText(lunar.day.toString(), 540f, 1843f, pLunarDay)
        strokePaint.strokeWidth = 4f; strokePaint.color = 0xFFE8D030.toInt()
        c.drawLine(467f, 1865f, 612f, 1865f, strokePaint)
        c.drawText(lunar.month.toString() + if (lunar.leap) "N" else "", 540f, 1923f, pLunarMonth)

        // Cột trái: Ngày
        c.drawText("Ngày", 180f, 1773f, pLabel)
        c.drawText(Lunar.dayCanChi(jd), 180f, 1843f, pCanChi)
        strokePaint.strokeWidth = 2f; strokePaint.color = 0x99FFFFFF.toInt()
        c.drawLine(45f, 1870f, 315f, 1870f, strokePaint)
        c.drawText(timeFmt.format(Date()), 180f, 1936f, pClock)

        // Cột phải: Tháng
        c.drawText("Tháng", 900f, 1773f, pLabel)
        c.drawText(Lunar.monthCanChi(lunar.month, lunar.year), 900f, 1843f, pCanChi)
        c.drawLine(765f, 1870f, 1035f, 1870f, strokePaint)
        c.drawText(Lunar.yearCanChi(lunar.year), 900f, 1936f, pClock)

        // Hai nút
        c.save()
        c.translate(410f, 2068f); c.scale(0.62f, 0.62f)
        drawCalendarIcon(c, 0f, 0f)
        c.restore()
        c.drawText("Lịch tháng", 410f, 2192f, pBtn)
        c.save()
        c.translate(680f, 2068f); c.scale(0.62f, 0.62f)
        drawSwapIcon(c, 0f, 0f)
        c.restore()
        c.drawText("Đổi ngày", 680f, 2192f, pBtn)

        c.restore()
    }

    private fun drawCalendarIcon(c: Canvas, cx: Float, top: Float) {
        val l = cx - 62f; val r = cx + 62f; val t = top + 8f; val b = top + 125f
        fillPaint.color = 0xFFF4F4F4.toInt()
        c.drawRoundRect(RectF(l, t, r, b), 14f, 14f, fillPaint)
        strokePaint.strokeWidth = 3f; strokePaint.color = 0xFF9A9A9A.toInt()
        c.drawRoundRect(RectF(l, t, r, b), 14f, 14f, strokePaint)
        fillPaint.color = 0xFFE0453A.toInt()
        c.drawRoundRect(RectF(l, t, r, t + 34f), 14f, 14f, fillPaint)
        c.drawRect(l, t + 20f, r, t + 34f, fillPaint)
        fillPaint.color = 0xFF555555.toInt()
        for (i in 0 until 4) c.drawRoundRect(RectF(l + 16f + i * 28f, t - 6f, l + 24f + i * 28f, t + 14f), 3f, 3f, fillPaint)
        fillPaint.color = 0xFF4A90D9.toInt()
        for (row in 0 until 3) for (col in 0 until 4) {
            val x = l + 10f + col * 26f
            val yy = t + 44f + row * 24f
            c.drawRect(x, yy, x + 18f, yy + 16f, fillPaint)
        }
    }

    private fun drawSwapIcon(c: Canvas, cx: Float, top: Float) {
        strokePaint.strokeWidth = 20f
        strokePaint.color = 0xFFF39A28.toInt()
        c.drawArc(RectF(cx - 55f, top + 10f, cx + 55f, top + 80f), 180f, 180f, false, strokePaint)
        fillPaint.color = 0xFFF39A28.toInt()
        val a = Path().apply {
            moveTo(cx + 55f - 28f, top + 45f); lineTo(cx + 55f + 28f, top + 45f); lineTo(cx + 55f, top + 78f); close()
        }
        c.drawPath(a, fillPaint)
        strokePaint.color = 0xFF3F8FD8.toInt()
        c.drawArc(RectF(cx - 55f, top + 45f, cx + 55f, top + 115f), 0f, 180f, false, strokePaint)
        fillPaint.color = 0xFF3F8FD8.toInt()
        val bb = Path().apply {
            moveTo(cx - 55f - 28f, top + 80f); lineTo(cx - 55f + 28f, top + 80f); lineTo(cx - 55f, top + 47f); close()
        }
        c.drawPath(bb, fillPaint)
        strokePaint.strokeWidth = 3f
    }

    private val detector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent) = true

        override fun onSingleTapUp(e: MotionEvent): Boolean {
            val s = width / 1080f
            val xx = e.x / s
            val yy = (e.y - (height - h0 * s)) / s
            if (yy > 2030f && abs(xx - 545f) < 330f) {
                if (xx < 545f) onMonth?.invoke() else onConvert?.invoke()
            }
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            onToday?.invoke()
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y
            if (abs(dx) > 120f && abs(dx) > abs(dy) * 1.5f) {
                onSwipe?.invoke(if (dx < 0) 1 else -1)
                return true
            }
            return false
        }
    })

    override fun onTouchEvent(event: MotionEvent): Boolean = detector.onTouchEvent(event)
}
