package com.example.lichviet

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import kotlin.math.ceil

/**
 * Chữ 1 dòng, căn giữa, có viền đen và đổ bóng.
 */
class OutlineText @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity

    private fun basePaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }

    private val fillPaint = basePaint()
    private val strokePaint = basePaint().apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        color = Color.BLACK
    }
    private val shadowPaint = basePaint().apply {
        style = Paint.Style.STROKE
        strokeJoin = Paint.Join.ROUND
        color = Color.BLACK
    }

    var text: String = ""
        set(value) {
            field = value
            requestLayout()
            invalidate()
        }

    var textColor: Int = Color.WHITE
        set(value) {
            field = value
            invalidate()
        }

    var textSizeSp: Float = 40f
        set(value) {
            field = value
            applySize()
            requestLayout()
            invalidate()
        }

    private var pad = 0f

    init {
        applySize()
    }

    private fun applySize() {
        val px = textSizeSp * scaledDensity
        fillPaint.textSize = px
        strokePaint.textSize = px
        shadowPaint.textSize = px
        val sw = px * 0.16f
        strokePaint.strokeWidth = sw
        shadowPaint.strokeWidth = sw
        val shadowR = px * 0.10f
        shadowPaint.setShadowLayer(shadowR, px * 0.06f, px * 0.08f, Color.argb(230, 0, 0, 0))
        pad = sw / 2f + shadowR + px * 0.08f + density
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val fm = fillPaint.fontMetrics
        val h = ceil(fm.descent - fm.ascent + pad * 2).toInt()
        val w = ceil(fillPaint.measureText(text) + pad * 2).toInt()
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        val fm = fillPaint.fontMetrics
        val x = width / 2f
        val y = (height - (fm.descent - fm.ascent)) / 2f - fm.ascent
        canvas.drawText(text, x, y, shadowPaint)   // bóng đổ (theo hình viền)
        canvas.drawText(text, x, y, strokePaint)   // viền đen
        fillPaint.color = textColor
        canvas.drawText(text, x, y, fillPaint)     // chữ
    }
}
