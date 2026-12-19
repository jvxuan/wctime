package com.yizhizuo.weather

import android.content.Context
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ImageView
import android.widget.ImageButton
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

/** 天气页控制器：城市切换 + Open-Meteo 实况 / 24h / 15 天。 */
class WeatherController(
    private val activity: MainActivity,
    private val root: View
) {
    private val ctx: Context = activity
    private val repo = WeatherRepository()

    private var cities: List<String> = emptyList()
    private var active: String = ""

    private val cityMenu: LinearLayout = root.findViewById(R.id.wx_city_menu)
    private val curEmoji: ImageView = root.findViewById(R.id.wx_cur_emoji)
    private val curTemp: TextView = root.findViewById(R.id.wx_cur_temp)
    private val curType: TextView = root.findViewById(R.id.wx_cur_type)
    private val curDate: TextView = root.findViewById(R.id.wx_cur_date)
    private val curHigh: TextView = root.findViewById(R.id.wx_cur_high)
    private val curLow: TextView = root.findViewById(R.id.wx_cur_low)
    private val hourTitle: TextView = root.findViewById(R.id.wx_hour_title)
    private val dayTitle: TextView = root.findViewById(R.id.wx_day_title)
    private val hourlyBox: LinearLayout = root.findViewById(R.id.wx_hourly)
    private val dailyBox: LinearLayout = root.findViewById(R.id.wx_daily_top)
    private val dailyLowBox: LinearLayout = root.findViewById(R.id.wx_daily_low)
    private val hourlyTrend: TempTrendView = root.findViewById(R.id.wx_hourly_trend)
    private val dailyTrend: TempTrendView = root.findViewById(R.id.wx_daily_trend)
    private val status: TextView = root.findViewById(R.id.wx_status)
    private val statusBox: LinearLayout = root.findViewById(R.id.wx_status_box)
    private val currentCard: LinearLayout = root.findViewById(R.id.wx_current_card)
    private val curPrev: ImageButton = root.findViewById(R.id.wx_cur_prev)
    private val curNext: ImageButton = root.findViewById(R.id.wx_cur_next)
    private val hourlyCard: LinearLayout = root.findViewById(R.id.wx_hourly_card)
    private val dailyCard: LinearLayout = root.findViewById(R.id.wx_daily_card)

    fun onEnter() {
        currentCard.setOnTouchListener { _, ev ->
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> touchX = ev.x
                MotionEvent.ACTION_UP -> {
                    val dx = ev.x - touchX
                    if (Math.abs(dx) > 40) cycleCity(if (dx < 0) 1 else -1)
                }
            }
            false
        }
        curPrev.setOnClickListener { cycleCity(-1) }
        curNext.setOnClickListener { cycleCity(1) }
        hourTitle.text = "${ctx.getString(R.string.hour_title)}:"
        dayTitle.text = "${ctx.getString(R.string.day_title)}:"
        curDate.text = todayLabel()
        activity.lifecycleScope.launch {
            val (list, activeCity) = PrefsStore.loadWxCities(ctx)
            cities = list
            active = activeCity.ifEmpty { list.firstOrNull().orEmpty() }
            renderChips()
            loadWeather(active)
        }
    }

    private var touchX = 0f

    private fun cycleCity(dir: Int) {
        if (cities.size < 2) return
        var i = cities.indexOf(active)
        if (i < 0) i = 0
        i = (i + dir + cities.size) % cities.size
        active = cities[i]
        activity.lifecycleScope.launch {
            PrefsStore.saveWxCities(ctx, cities, active)
        }
        renderChips()
        loadWeather(active)
    }

    private fun renderChips() {
        cityMenu.removeAllViews()
        cities.forEach { city ->
            val on = city == active
            val chip = TextView(ctx).apply {
                text = CityCatalog.localize(city, effLang())
                textSize = 14f
                setPadding(0, 4, 0, 4)
                gravity = Gravity.CENTER
                background = if (on) ctx.getDrawable(R.drawable.chip_active) else null
                setTextColor(if (on) ctx.getColor(R.color.text) else ctx.getColor(R.color.muted))
                setTypeface(typeface, android.graphics.Typeface.NORMAL)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(10) }
                setOnClickListener {
                    if (city == active) return@setOnClickListener
                    active = city
                    activity.lifecycleScope.launch {
                        PrefsStore.saveWxCities(ctx, cities, active)
                    }
                    renderChips()
                    loadWeather(active)
                }
            }
            cityMenu.addView(chip)
        }
        val enabled = cities.size >= 2
        curPrev.isEnabled = enabled
        curNext.isEnabled = enabled
        curPrev.alpha = if (enabled) 1f else 0.3f
        curNext.alpha = if (enabled) 1f else 0.3f
    }

    private fun loadWeather(city: String) {
        if (city.isEmpty()) return
        clearWeather()
        statusBox.visibility = View.VISIBLE
        status.text = ctx.getString(R.string.wx_loading)
        activity.lifecycleScope.launch {
            val result = runCatching { repo.fetch(city) }.getOrNull()
            if (result == null) {
                status.text = ctx.getString(R.string.wx_fail)
                return@launch
            }
            statusBox.visibility = View.GONE
            currentCard.visibility = View.VISIBLE
            hourlyCard.visibility = View.VISIBLE
            dailyCard.visibility = View.VISIBLE
            renderCurrent(result)
            renderHourly(result)
            renderDaily(result)
        }
    }

    private fun clearWeather() {
        curEmoji.setImageResource(0)
        curTemp.text = ""
        curType.text = ""
        curHigh.text = ""
        curLow.text = ""
        hourlyBox.removeAllViews()
        dailyBox.removeAllViews()
        dailyLowBox.removeAllViews()
        currentCard.visibility = View.GONE
        hourlyCard.visibility = View.GONE
        dailyCard.visibility = View.GONE
    }

    private fun renderCurrent(r: WxResult) {
        curEmoji.setImageResource(typeIconRes(r.type))
        curTemp.text = fmtTemp(r.temp)
        curType.text = typeLabel(r.type)
        curHigh.text = if (r.high != null && !r.high.isNaN())
            "${ctx.getString(R.string.high)} ${r.high.roundToInt()}°" else ""
        curLow.text = if (r.low != null && !r.low.isNaN())
            "${ctx.getString(R.string.low)} ${r.low.roundToInt()}°" else ""
    }

    private fun typeIconRes(type: String): Int = when (type) {
        "sunny" -> R.drawable.ic_wx_sunny
        "cloudy" -> R.drawable.ic_wx_cloudy
        "overcast" -> R.drawable.ic_wx_overcast
        "rain" -> R.drawable.ic_wx_rain
        "storm" -> R.drawable.ic_wx_storm
        "snow" -> R.drawable.ic_wx_snow
        else -> R.drawable.ic_wx_overcast
    }

    private fun iconView(res: Int, size: Int): ImageView = ImageView(ctx).apply {
        setImageResource(res)
        layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        setPadding(0, 2, 0, 2)
    }

    private fun renderHourly(r: WxResult) {
        hourlyBox.removeAllViews()
        val temps = mutableListOf<Double>()
        // 当前时段：按当前小时匹配；匹配不到（跨天/边界）回退首列。
        val curHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val nowIdx = r.hourly.indexOfFirst { it.time.take(2).toIntOrNull() == curHour }
        val highlightIdx = if (nowIdx >= 0) nowIdx else 0
        r.hourly.forEachIndexed { idx, h ->
            val col = column(width = 50).apply {
                if (idx == highlightIdx) setBackgroundResource(R.drawable.bg_hour_pill)
                setPadding(0, dp(8), 0, dp(8))
                (layoutParams as LinearLayout.LayoutParams).apply {
                    marginStart = dp(1)
                    marginEnd = dp(1)
                }
            }
            col.addView(label(h.time, 12f, R.color.muted))
            col.addView(iconView(typeIconRes(h.type), 28))
            col.addView(centerText(typeLabel(h.type), 11f, R.color.muted))
            col.addView(centerText(fmtTemp(h.temp), 13f, R.color.brand, topMargin = 3))
            hourlyBox.addView(col)
            h.temp.takeIf { !it.isNaN() }?.let { temps.add(it) }
        }
        hourlyTrend.setData(temps, null, 66)
    }

    private fun renderDaily(r: WxResult) {
        dailyBox.removeAllViews()
        dailyLowBox.removeAllViews()
        val today = todayKey()
        val mdFmt = SimpleDateFormat("MM/dd", Locale.US)
        val mdCal = Calendar.getInstance()
        val highs = mutableListOf<Double>()
        val lows = mutableListOf<Double>()
        r.daily.forEach { d ->
            val isToday = d.date == today
            val col = column(width = 50).apply {
                if (isToday) setBackgroundResource(R.drawable.bg_hour_pill)
                setPadding(0, dp(8), 0, dp(8))
                (layoutParams as LinearLayout.LayoutParams).apply {
                    marginStart = dp(1)
                    marginEnd = dp(1)
                }
            }
            val lowCol = column(width = 50).apply {
                (layoutParams as LinearLayout.LayoutParams).apply {
                    marginStart = dp(1)
                    marginEnd = dp(1)
                }
            }
            runCatching {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(d.date)?.let { mdCal.time = it }
            }
            val pill = TextView(ctx).apply {
                text = weekLabel(d.date)
                textSize = 11f
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(dp(27), dp(27))
                setTextColor(ctx.getColor(if (isToday) R.color.text else R.color.muted))
                background = ctx.getDrawable(if (isToday) R.drawable.pill_brand else R.drawable.pill_gray)
                setPadding(0, 0, 0, 0)
                isSingleLine = true
            }
            col.addView(pill)
            col.addView(centerText(mdFmt.format(mdCal.time), 11f, R.color.muted))
            col.addView(iconView(typeIconRes(d.type), 28))
            col.addView(centerText(typeLabel(d.type), 11f, R.color.muted))
            col.addView(centerText("${d.high.roundToInt()}°", 13f, R.color.brand, topMargin = 3))
            lowCol.addView(centerText("${d.low.roundToInt()}°", 12f, R.color.muted))
            dailyBox.addView(col)
            dailyLowBox.addView(lowCol)
            d.high.takeIf { !it.isNaN() }?.let { highs.add(it) }
            d.low.takeIf { !it.isNaN() }?.let { lows.add(it) }
        }
        dailyTrend.setData(highs, lows, 64)
    }

    private fun column(width: Int): LinearLayout {
        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(dp(width), LinearLayout.LayoutParams.WRAP_CONTENT)
            setPadding(0, 0, 0, 0)
        }
    }

    private fun dp(v: Int): Int = (v * ctx.resources.displayMetrics.density).toInt()

    private fun centerText(text: String, size: Float, colorRes: Int = R.color.text, bold: Boolean = false, topMargin: Int = 0): TextView {
        return TextView(ctx).apply {
            this.text = text
            textSize = size
            gravity = Gravity.CENTER
            setTextColor(ctx.getColor(colorRes))
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            isSingleLine = true
            setPadding(0, 1, 0, 1)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.topMargin = dp(topMargin)
            layoutParams = lp
        }
    }

    private fun label(text: String, size: Float, colorRes: Int): TextView = centerText(text, size, colorRes)

    private fun typeLabel(type: String): String {
        val res = when (type) {
            "sunny" -> R.string.wx_type_sunny
            "cloudy" -> R.string.wx_type_cloudy
            "overcast" -> R.string.wx_type_overcast
            "rain" -> R.string.wx_type_rain
            "storm" -> R.string.wx_type_storm
            "snow" -> R.string.wx_type_snow
            else -> R.string.wx_type_rain
        }
        return ctx.getString(res)
    }

    private fun fmtTemp(t: Double?): String {
        if (t == null || t.isNaN()) return "--°"
        return "${t.roundToInt()}°"
    }

    /** 今日卡顶部日期：英文 Sat, Dec 19；中文 12月19日 周六。 */
    private fun todayLabel(): String {
        val now = Calendar.getInstance().time
        return when (effLang()) {
            LangPrefs.KEY_EN -> SimpleDateFormat("EEE, MMM d", Locale.ENGLISH).format(now)
            LangPrefs.KEY_ZH_TW -> SimpleDateFormat("M月d日 EEE", Locale.TRADITIONAL_CHINESE).format(now)
            else -> SimpleDateFormat("M月d日 EEE", Locale.SIMPLIFIED_CHINESE).format(now)
        }
    }

    private fun weekLabel(date: String): String {
        val cal = Calendar.getInstance()
        runCatching {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)?.let { cal.time = it }
        }
        val res = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> R.string.week_sun
            Calendar.MONDAY -> R.string.week_mon
            Calendar.TUESDAY -> R.string.week_tue
            Calendar.WEDNESDAY -> R.string.week_wed
            Calendar.THURSDAY -> R.string.week_thu
            Calendar.FRIDAY -> R.string.week_fri
            else -> R.string.week_sat
        }
        return ctx.getString(res)
    }

    private fun effLang(): String = when (LangPrefs.current) {
        LangPrefs.KEY_SYSTEM -> LangPrefs.defaultBySystem()
        else -> LangPrefs.current
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
}
