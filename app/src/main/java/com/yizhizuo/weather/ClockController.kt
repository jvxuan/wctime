package com.yizhizuo.weather

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** 世界时钟：3 列网格，表盘 + 城市名 + 日期时间，无卡片外框，每秒刷新。 */
class ClockController(
    private val activity: MainActivity,
    private val root: View
) {
    private val ctx: Context = activity
    private val listBox: LinearLayout = root.findViewById(R.id.world_list)
    private val handler = Handler(Looper.getMainLooper())
    private var cities: List<String> = emptyList()

    private class Cell(
        val dial: AnalogDialView,
        val nameTv: TextView,
        val dateTv: TextView
    )

    private val cells = mutableListOf<Cell>()

    private val tick = object : Runnable {
        override fun run() {
            renderTimes()
            handler.postDelayed(this, 1000)
        }
    }

    fun onEnter() {
        activity.lifecycleScope.launch {
            val (list, _) = PrefsStore.loadClockCities(ctx)
            cities = list
            buildRows()
        }
        handler.removeCallbacks(tick)
        handler.post(tick)
    }

    fun onLeave() {
        handler.removeCallbacks(tick)
    }

    private fun buildRows() {
        listBox.removeAllViews()
        cells.clear()
        // 单列宽：满行三等分；拿不到实测宽时回退 112dp
        val colWidth = if (listBox.width > 0) listBox.width / 3 else dp(112)
        cities.chunked(3).forEach { rowCities ->
            val full = rowCities.size == 3
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.START
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            rowCities.forEach { city ->
                val cell = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    layoutParams = if (full) {
                        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    } else {
                        LinearLayout.LayoutParams(colWidth, LinearLayout.LayoutParams.WRAP_CONTENT)
                    }
                    setPadding(dp(2), dp(6), dp(2), dp(6))
                }
                val nameTv = TextView(ctx).apply {
                    text = CityCatalog.localize(city, effLang())
                    textSize = 12f
                    setTextColor(ctx.getColor(R.color.brand))
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                }
                val dial = AnalogDialView(ctx).apply {
                    layoutParams = LinearLayout.LayoutParams(dp(104), dp(104))
                }
                val dateTv = TextView(ctx).apply {
                    textSize = 10f
                    setTextColor(ctx.getColor(R.color.muted))
                    gravity = Gravity.CENTER
                }
                cell.addView(nameTv)
                cell.addView(dial)
                cell.addView(dateTv)
                row.addView(cell)
                cells.add(Cell(dial, nameTv, dateTv))
            }
            listBox.addView(row)
        }
        renderTimes()
    }

    private fun renderTimes() {
        val now = System.currentTimeMillis()
        val dateFmt = SimpleDateFormat("MM/dd HH:mm", Locale.US)
        cities.forEachIndexed { i, city ->
            val cell = cells.getOrNull(i) ?: return@forEachIndexed
            val tz = CityTz.zone(city)
            val tzObj = tz?.let { TimeZone.getTimeZone(it) } ?: TimeZone.getDefault()
            val cal = Calendar.getInstance(tzObj)
            cal.timeInMillis = now
            dateFmt.timeZone = tzObj
            cell.dial.setTime(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND))
            cell.dateTv.text = dateFmt.format(cal.time)
        }
    }

    private fun effLang(): String = when (LangPrefs.current) {
        LangPrefs.KEY_SYSTEM -> LangPrefs.defaultBySystem()
        else -> LangPrefs.current
    }

    private fun dp(v: Int): Int = (v * ctx.resources.displayMetrics.density).toInt()
}
