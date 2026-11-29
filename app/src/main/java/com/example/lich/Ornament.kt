package com.example.lich

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** Vẽ đường viền vàng. Toạ độ tham chiếu: chiều ngang 1080. */
object Ornament {
    const val HEADER_H = 215f

    fun goldPaint(top: Float, bottom: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        shader = LinearGradient(
            0f, top, 0f, bottom,
            intArrayOf(0xFFF8DC6C.toInt(), 0xFFE3B53E.toInt(), 0xFFCB9C24.toInt()),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
    }

    private val headerPath = Path().apply {
        moveTo(0f, 0f)
        lineTo(1080f, 0f)
        lineTo(1080f, 160f)
        quadTo(1000f, 215f, 905f, 175f)
        cubicTo(800f, 130f, 740f, 45f, 540f, 40f)
        cubicTo(340f, 45f, 280f, 130f, 175f, 175f)
        quadTo(80f, 215f, 0f, 160f)
        close()
    }

    private val fill = goldPaint(0f, HEADER_H)
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 5f; color = 0xFFB98A12.toInt()
    }
    private val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeWidth = 3f; color = 0xCCFFF3B8.toInt()
    }

    fun drawHeader(c: Canvas) {
        c.drawPath(headerPath, fill)
        c.save()
        c.translate(0f, -14f)
        c.drawPath(headerPath, inner)
        c.restore()
        c.drawPath(headerPath, edge)
    }

    private val starPath = Path()
    fun drawStar(c: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        starPath.reset()
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) r else r * 0.42f
            val ang = Math.toRadians((-90 + i * 36).toDouble())
            val x = cx + (rad * cos(ang)).toFloat()
            val y = cy + (rad * sin(ang)).toFloat()
            if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
        }
        starPath.close()
        c.drawPath(starPath, paint)
    }

    fun backgroundGradient(h: Float): Paint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(0xFFF8C8D2.toInt(), 0xFFFBDDDF.toInt(), 0xFFFAEAA8.toInt(), 0xFFF4D060.toInt()),
            floatArrayOf(0f, 0.4f, 0.75f, 1f), Shader.TileMode.CLAMP
        )
    }
}

/** Thanh tiêu đề vàng dùng cho màn "Đổi ngày". */
class HeaderView(ctx: Context, private val title: String) : View(ctx) {
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E81414"); textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD; textSize = 95f
        setShadowLayer(3f, 2f, 2f, 0x66000000)
    }

    override fun onMeasure(wSpec: Int, hSpec: Int) {
        val w = MeasureSpec.getSize(wSpec)
        setMeasuredDimension(w, (250f * w / 1080f + 0.5f).toInt())
    }

    override fun onDraw(c: Canvas) {
        val s = width / 1080f
        c.scale(s, s)
        Ornament.drawHeader(c)
        c.drawText(title, 540f, 225f, text)
    }
}
