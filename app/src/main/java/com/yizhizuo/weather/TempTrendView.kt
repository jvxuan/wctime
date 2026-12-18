package com.yizhizuo.weather

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View

/**
 * 温度趋势折线。
 * - 单组模式（low == null）：一条灰线 + 主色节点，用于逐小时预报。
 * - 双组模式：高温暖色线 + 低温冷色线，两组共用同一温度量程，用于 15 天预报。
 */
class TempTrendView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var high: List<Double> = emptyList()
    private var low: List<Double>? = null
    private var colWidth: Int = 0

    private val density = resources.displayMetrics.density

    private val singleLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8e8e8e")
        strokeWidth = 1.5f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        style = Paint.Style.STROKE
    }
    private val singleDot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F3D08B")
        style = Paint.Style.FILL
    }
    private val highLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8606C")
        strokeWidth = 1.5f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        style = Paint.Style.STROKE
    }
    private val highRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8606C")
        style = Paint.Style.FILL
    }
    private val lowLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5B9BD5")
        strokeWidth = 1.5f * density
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        style = Paint.Style.STROKE
    }
    private val lowRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#5B9BD5")
        style = Paint.Style.FILL
    }

    fun setData(highs: List<Double>, lows: List<Double>?, colWidth: Int) {
        high = highs
        low = lows
        this.colWidth = colWidth
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val h = MeasureSpec.getSize(heightMeasureSpec).takeIf { it > 0 } ?: dp(40)
        val w = if (colWidth > 0 && high.isNotEmpty()) colWidth * high.size
        else MeasureSpec.getSize(widthMeasureSpec)
        super.onMeasure(
            MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY)
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (high.size < 2) return
        val all = high + (low ?: emptyList())
        val min = all.minOrNull() ?: return
        val max = all.maxOrNull() ?: return
        val span = (max - min).takeIf { it > 0 } ?: 1.0

        if (low == null) {
            drawSeries(canvas, high, min, span, singleLine, singleDot)
        } else {
            drawSeries(canvas, high, min, span, highLine, highRing, hollow = true)
            drawSeries(canvas, low!!, min, span, lowLine, lowRing, hollow = true)
        }
    }

    private fun drawSeries(
        canvas: Canvas,
        values: List<Double>,
        min: Double,
        span: Double,
        linePaint: Paint,
        dotPaint: Paint,
        hollow: Boolean = false
    ) {
        if (values.size < 2) return
        val padY = dp(8).toFloat()
        val n = values.size
        val xAt = { i: Int ->
            if (colWidth > 0) (colWidth * (i + 0.5f)) else width * (i + 0.5f) / n
        }
        val yAt = { t: Double ->
            val ratio = ((t - min) / span).toFloat()
            (height - padY) - ratio * (height - padY * 2)
        }
        val path = Path()
        path.moveTo(xAt(0), yAt(values[0]))
        for (i in 1 until n) path.lineTo(xAt(i), yAt(values[i]))
        canvas.drawPath(path, linePaint)
        values.forEachIndexed { i, _ ->
            canvas.drawCircle(xAt(i), yAt(values[i]), dpF(3.5f), dotPaint)
        }
    }

    private fun dp(v: Int): Int = (v * density).toInt()
    private fun dpF(v: Float): Float = v * density
}
