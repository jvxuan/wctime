package com.yizhizuo.weather

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** 日历页控制器：月历网格 + 农历/节日 + 标注详情，观察 Room 标注列表。 */
class CalController(
    private val activity: MainActivity,
    private val root: View,
    private val repository: EventRepository
) {
    private val ctx: Context = activity

    private var events: List<EventEntity> = emptyList()
    private val now = Calendar.getInstance()
    private var viewYear = now.get(Calendar.YEAR)
    private var viewMonth = now.get(Calendar.MONTH)
    private var selectedKey = keyOf(now)

    private val title: TextView = root.findViewById(R.id.cal_title)
    private val weekRow: GridLayout = root.findViewById(R.id.week_row)
    private val grid: GridLayout = root.findViewById(R.id.cal_grid)
    private val detail: LinearLayout = root.findViewById(R.id.cal_detail)
    private val todayRef: TextView = root.findViewById(R.id.cal_today)
    private val dayDiffTv: TextView = root.findViewById(R.id.cal_day_diff)

    private var collected = false

    fun onEnter() {
        root.findViewById<View>(R.id.cal_prev).setOnClickListener { shiftMonth(-1) }
        root.findViewById<View>(R.id.cal_next).setOnClickListener { shiftMonth(1) }
        if (!collected) {
            collected = true
            activity.lifecycleScope.launch {
                repository.observeAll().collect { list ->
                    events = list
                    renderGrid()
                    renderDetail()
                }
            }
        }
        renderWeek()
        renderGrid()
        renderDetail()
    }

    private fun shiftMonth(delta: Int) {
        var m = viewMonth + delta
        var y = viewYear
        if (m < 0) { m = 11; y-- }
        if (m > 11) { m = 0; y++ }
        viewMonth = m
        viewYear = y
        renderGrid()
    }

    private fun renderWeek() {
        weekRow.removeAllViews()
        val labels = listOf(
            R.string.week_mon, R.string.week_tue, R.string.week_wed, R.string.week_thu,
            R.string.week_fri, R.string.week_sat, R.string.week_sun
        )
        labels.forEach { res ->
            val slot = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                }
            }
            val tv = TextView(ctx).apply {
                text = ctx.getString(res)
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(ctx.getColor(R.color.muted))
                background = ctx.getDrawable(R.drawable.week_circle)
                layoutParams = LinearLayout.LayoutParams(dp(34), dp(34))
            }
            slot.addView(tv)
            weekRow.addView(slot)
        }
    }

    private data class Cell(val day: Int, val other: Boolean, val cal: Calendar)

    private fun renderGrid() {
        title.text = "%04d/%02d".format(viewYear, viewMonth + 1)
        grid.removeAllViews()
        val en = LangPrefs.current == LangPrefs.KEY_EN

        val first = Calendar.getInstance().apply { set(viewYear, viewMonth, 1) }
        val startOffset = (first.get(Calendar.DAY_OF_WEEK) + 6) % 7
        val daysInMonth = Calendar.getInstance().apply { set(viewYear, viewMonth + 1, 0) }.get(Calendar.DAY_OF_MONTH)
        val prevDays = Calendar.getInstance().apply { set(viewYear, viewMonth, 0) }.get(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<Cell>()
        for (i in 0 until startOffset) {
            val d = prevDays - startOffset + 1 + i
            cells.add(Cell(d, true, Calendar.getInstance().apply { set(viewYear, viewMonth - 1, d) }))
        }
        for (d in 1..daysInMonth) {
            cells.add(Cell(d, false, Calendar.getInstance().apply { set(viewYear, viewMonth, d) }))
        }
        var next = 1
        while (cells.size % 7 != 0) {
            cells.add(Cell(next, true, Calendar.getInstance().apply { set(viewYear, viewMonth + 1, next) }))
            next++
        }

        val today = keyOf(now)
        cells.forEachIndexed { idx, cell ->
            val key = keyOf(cell.cal)
            val evts = eventsOnDate(cell.cal)
            val lunar = Lunar.solar2lunar(
                cell.cal.get(Calendar.YEAR), cell.cal.get(Calendar.MONTH) + 1, cell.cal.get(Calendar.DAY_OF_MONTH)
            )
            val gy = cell.cal.get(Calendar.YEAR)
            val gm = cell.cal.get(Calendar.MONTH) + 1
            val gd = cell.cal.get(Calendar.DAY_OF_MONTH)
            val solarFest = Lunar.solarFestival(gm, gd)
            val lunarFest = Lunar.lunarFestival(lunar)
            val term = Lunar.solarTerm(gy, gm, gd)

            val sub = when {
                evts.isNotEmpty() -> evts[0].title
                solarFest.isNotEmpty() -> Lunar.festLabel(solarFest, en)
                lunarFest.isNotEmpty() -> Lunar.festLabel(lunarFest, en)
                term.isNotEmpty() -> Lunar.festLabel(term, en)
                else -> Lunar.cellLabel(lunar)
            }
            val important = evts.isNotEmpty() || solarFest.isNotEmpty() || lunarFest.isNotEmpty() || term.isNotEmpty()

            val isToday = key == today
            val isSel = key == selectedKey
            val box = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(2), dp(4), dp(2), dp(4))
                val lp = GridLayout.LayoutParams().apply {
                    width = 0; height = dp(46)
                    columnSpec = GridLayout.spec(idx % 7, 1f)
                    rowSpec = GridLayout.spec(idx / 7, 1f)
                }
                layoutParams = lp
                background = when {
                    isSel -> ctx.getDrawable(R.drawable.cal_sel)
                    isToday -> ctx.getDrawable(R.drawable.bg_today_cell)
                    else -> null
                }
                setOnClickListener {
                    selectedKey = key
                    renderGrid()
                    renderDetail()
                }
            }
            val dayTv = TextView(ctx).apply {
                text = cell.day.toString()
                gravity = Gravity.CENTER
                textSize = 15f
                if (isToday) {
                    setBackgroundResource(0)
                    setTextColor(ctx.getColor(R.color.brand))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(2) }
                } else {
                    setTextColor(if (cell.other) ctx.getColor(R.color.dimmer) else ctx.getColor(R.color.text))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(2) }
                }
            }
            val subTv = TextView(ctx).apply {
                text = sub
                gravity = Gravity.CENTER
                textSize = 9f
                maxLines = 1
                setTextColor(when {
                    cell.other -> ctx.getColor(R.color.dimmer)
                    important -> ctx.getColor(R.color.brand)
                    else -> ctx.getColor(R.color.muted)
                })
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                if (evts.isNotEmpty()) setTypeface(typeface, android.graphics.Typeface.BOLD)
            }
            box.addView(dayTv)
            box.addView(subTv)
            grid.addView(box)
        }
    }

    private fun renderDetail() {
        detail.removeAllViews()
        val pd = parseKey(selectedKey)
        val y = pd.get(Calendar.YEAR); val m = pd.get(Calendar.MONTH) + 1; val d = pd.get(Calendar.DAY_OF_MONTH)
        val lunar = Lunar.solar2lunar(y, m, d)
        val en = LangPrefs.current == LangPrefs.KEY_EN

        val dateStr = localDateStr(pd)
        val weekStr = weekName(pd)
        val dateTv = TextView(ctx).apply {
            text = dateStr
            gravity = Gravity.CENTER
            textSize = 14f
            setTextColor(ctx.getColor(R.color.text))
        }
        val weekTv = TextView(ctx).apply {
            text = weekStr
            gravity = Gravity.CENTER
            textSize = 13f
            setTextColor(ctx.getColor(R.color.muted))
        }
        val titleBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        titleBox.addView(dateTv)
        titleBox.addView(weekTv)

        val solarFest = Lunar.solarFestival(m, d)
        val lunarFest = Lunar.lunarFestival(lunar)
        val term = Lunar.solarTerm(y, m, d)
        val festZh = when {
            solarFest.isNotEmpty() -> solarFest
            lunarFest.isNotEmpty() -> lunarFest
            else -> term
        }
        val fest = Lunar.festLabel(festZh, en)
        val evts = eventsOnDate(pd)

        if (fest.isNotEmpty() || evts.isNotEmpty()) {
            val maxW = maxOf(
                measureW(dateStr, 14f),
                measureW(weekStr, 13f)
            )
            val sep = View(ctx).apply {
                setBackgroundColor(ctx.getColor(R.color.div_soft))
                layoutParams = LinearLayout.LayoutParams(maxW, dp(1)).apply { topMargin = dp(8) }
            }
            titleBox.addView(sep)
        }
        detail.addView(titleBox)

        if (fest.isNotEmpty()) {
            val festType = when {
                solarFest.isNotEmpty() -> R.string.ev_solar
                lunarFest.isNotEmpty() -> R.string.ev_lunar
                else -> R.string.ev_term
            }
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setPadding(0, dp(12), 0, 0)
            }
            row.addView(TextView(ctx).apply {
                text = fest
                gravity = Gravity.CENTER
                textSize = 14f
                setTextColor(ctx.getColor(R.color.brand))
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            row.addView(TextView(ctx).apply {
                text = "${ctx.getString(R.string.ev_fest)} · ${ctx.getString(festType)}"
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(ctx.getColor(R.color.muted))
            })
            detail.addView(row)
        }
        evts.forEach { e ->
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setPadding(0, dp(12), 0, 0)
            }
            row.addView(TextView(ctx).apply {
                text = e.title
                gravity = Gravity.CENTER
                textSize = 14f
                setTextColor(ctx.getColor(R.color.brand))
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            })
            if (e.note.isNotBlank()) {
                row.addView(TextView(ctx).apply {
                    text = e.note
                    gravity = Gravity.CENTER
                    textSize = 13f
                    setTextColor(ctx.getColor(R.color.muted))
                })
            }
            val metaText = if (e.repeat) {
                "${evMeta(e)} · ${ctx.getString(R.string.ev_repeat_short)}"
            } else evMeta(e)
            row.addView(TextView(ctx).apply {
                text = metaText
                gravity = Gravity.CENTER
                textSize = 12f
                setTextColor(ctx.getColor(R.color.muted))
            })
            detail.addView(row)
        }

        // 非今天时，详情下方显示今天参照日期与相差天数
        if (selectedKey != keyOf(now)) {
            val todayCal = Calendar.getInstance()
            val base = "${ctx.getString(R.string.today)}: ${localDateStr(todayCal)}"
            todayRef.text = base
            todayRef.visibility = View.VISIBLE
            val diffDays = Math.round((pd.timeInMillis - todayCal.timeInMillis) / 86400000.0)
            when {
                diffDays > 0 -> {
                    dayDiffTv.text = ctx.getString(R.string.day_future, diffDays)
                    dayDiffTv.visibility = View.VISIBLE
                }
                diffDays < 0 -> {
                    dayDiffTv.text = ctx.getString(R.string.day_past, -diffDays)
                    dayDiffTv.visibility = View.VISIBLE
                }
                else -> dayDiffTv.visibility = View.GONE
            }
        } else {
            todayRef.visibility = View.GONE
            dayDiffTv.visibility = View.GONE
        }
    }

    private fun eventsOnDate(cal: Calendar): List<EventEntity> {
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val lunar = Lunar.solar2lunar(y, m, d)
        return events.filter { e ->
            if (e.month == 0 || e.day == 0) return@filter false
            when (e.calType) {
                "lunar" -> if (e.repeat) e.month == lunar.lMonth && e.day == lunar.lDay
                else e.year == y && e.month == lunar.lMonth && e.day == lunar.lDay
                else -> if (e.repeat) e.month == m && e.day == d
                else e.year == y && e.month == m && e.day == d
            }
        }
    }

    private fun evMeta(e: EventEntity): String {
        val base = if (e.repeat) "%02d/%02d".format(e.month, e.day)
        else "%04d/%02d/%02d".format(e.year, e.month, e.day)
        val tag = if (e.calType == "lunar") ctx.getString(R.string.ev_lunar) else ctx.getString(R.string.ev_solar)
        return "$tag · $base"
    }

    private fun weekName(cal: Calendar): String {
        val res = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> R.string.week_sun
            Calendar.MONDAY -> R.string.week_mon
            Calendar.TUESDAY -> R.string.week_tue
            Calendar.WEDNESDAY -> R.string.week_wed
            Calendar.THURSDAY -> R.string.week_thu
            Calendar.FRIDAY -> R.string.week_fri
            else -> R.string.week_sat
        }
        return if (LangPrefs.current == LangPrefs.KEY_EN) ctx.getString(res)
        else ctx.getString(R.string.week_prefix) + ctx.getString(res)
    }

    private fun localDateStr(cal: Calendar): String {
        val en = LangPrefs.current == LangPrefs.KEY_EN
        return if (en) SimpleDateFormat("MMM d, yyyy", Locale.ENGLISH).format(cal.time)
        else SimpleDateFormat("yyyy年M月d日", Locale.getDefault()).format(cal.time)
    }

    companion object {
        fun keyOf(cal: Calendar): String =
            "%04d-%02d-%02d".format(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))

        fun parseKey(key: String): Calendar {
            val p = key.split("-").map { it.toInt() }
            return Calendar.getInstance().apply { set(p[0], p[1] - 1, p[2]) }
        }
    }

    private fun dp(v: Int): Int = (v * ctx.resources.displayMetrics.density).toInt()

    private fun measureW(text: String, sp: Float): Int {
        val tv = TextView(ctx)
        tv.textSize = sp
        return tv.paint.measureText(text).toInt()
    }
}
