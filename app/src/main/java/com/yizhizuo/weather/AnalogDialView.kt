package com.yizhizuo.weather

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/** 模拟小表盘：圆框 + 刻度 + 仅 3/6/9/12 数字 + 时/分/秒针（对齐 H5 miniDial）。 */
class AnalogDialView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var hour = 0
    private var minute = 0
    private var second = 0

    private val density = resources.displayMetrics.density

    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.parseColor("#9a9aa0")
        strokeWidth = 2.4f * density
    }
    private val faceFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#ffffff")
    }
    private val tickMinorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#c9c9cc")
        strokeWidth = 1.6f * density
    }
    private val tickMajorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0d0d0d")
        strokeWidth = 2.2f * density
    }
    private val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#b8b8b8")
        textSize = 11f * density
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val hourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0d0d0d")
        strokeWidth = 3.4f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val minPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#b8b8b8")
        strokeWidth = 2.2f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F3D08B")
        strokeWidth = 1.2f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0d0d0d")
    }

    fun setTime(h: Int, m: Int, s: Int) {
        hour = h; minute = m; second = s
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = width * 0.46f
        canvas.drawCircle(cx, cy, r, faceFillPaint)
        canvas.drawCircle(cx, cy, r, facePaint)

        // 刻度
        for (i in 0 until 12) {
            val a = Math.toRadians(i * 30.0)
            val major = i % 3 == 0
            val r1 = if (major) width * 0.38f else width * 0.41f
            val r2 = width * 0.44f
            canvas.drawLine(
                (cx + r1 * sin(a)).toFloat(), (cy - r1 * cos(a)).toFloat(),
                (cx + r2 * sin(a)).toFloat(), (cy - r2 * cos(a)).toFloat(),
                if (major) tickMajorPaint else tickMinorPaint
            )
        }
        // 数字 3/6/9/12
        val nums = mapOf(3 to "3", 6 to "6", 9 to "9", 12 to "12")
        nums.forEach { (i, label) ->
            val a = Math.toRadians(i * 30.0)
            val nx = (cx + width * 0.29f * sin(a)).toFloat()
            val ny = (cy - width * 0.29f * cos(a)).toFloat()
            canvas.drawText(label, nx, ny + numPaint.textSize * 0.35f, numPaint)
        }

        val sec = second * 6.0
        val min = minute * 6 + second / 60.0
        val hr = (hour % 12) * 30 + minute * 0.5
        hand(canvas, hr, width * 0.17f, hourPaint)
        hand(canvas, min, width * 0.23f, minPaint)
        hand(canvas, sec, width * 0.27f, secPaint)
        canvas.drawCircle(cx, cy, width * 0.03f, capPaint)
    }

    private fun hand(canvas: Canvas, deg: Double, len: Float, paint: Paint) {
        val a = Math.toRadians(deg)
        val cx = width / 2f
        val cy = height / 2f
        canvas.drawLine(cx, cy, (cx + len * sin(a)).toFloat(), (cy - len * cos(a)).toFloat(), paint)
    }
}
