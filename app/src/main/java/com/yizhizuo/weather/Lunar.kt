package com.yizhizuo.weather

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

/** 农历换算与节日（规则照搬 H5 index.html 的 LUNAR_INFO / solar2lunar / 节日表）。 */
object Lunar {

    private val INFO = intArrayOf(
        0x04bd8,0x04ae0,0x0a570,0x054d5,0x0d260,0x0d950,0x16554,0x056a0,0x09ad0,0x055d2,0x04ae0,0x0a5b6,
        0x0a4d0,0x0d250,0x1d255,0x0b540,0x0d6a0,0x0ada2,0x095b0,0x14977,0x04970,0x0a4b0,0x0b4b5,0x06a50,
        0x06d40,0x1ab54,0x02b60,0x09570,0x052f2,0x04970,0x06566,0x0d4a0,0x0ea50,0x06e95,0x05ad0,0x02b60,
        0x186e3,0x092e0,0x1c8d7,0x0c950,0x0d4a0,0x1d8a6,0x0b550,0x056a0,0x1a5b4,0x025d0,0x092d0,0x0d2b2,
        0x0a950,0x0b557,0x06ca0,0x0b550,0x15355,0x04da0,0x0a5b0,0x14573,0x052b0,0x0a9a8,0x0e950,0x06aa0,
        0x0aea6,0x0ab50,0x04b60,0x0aae4,0x0a570,0x05260,0x0f263,0x0d950,0x05b57,0x056a0,0x096d0,0x04dd5,
        0x04ad0,0x0a4d0,0x0d4d4,0x0d250,0x0d558,0x0b540,0x0b6a0,0x195a6,0x095b0,0x049b0,0x0a974,0x0a4b0,
        0x0b27a,0x06a50,0x06d40,0x0af46,0x0ab60,0x09570,0x04af5,0x04970,0x064b0,0x074a3,0x0ea50,0x06b58,
        0x055c0,0x0ab60,0x096d5,0x092e0,0x0c960,0x0d954,0x0d4a0,0x0da50,0x07552,0x056a0,0x0abb7,0x025d0,
        0x092d0,0x0cab5,0x0a950,0x0b4a0,0x0baa4,0x0ad50,0x055d9,0x04ba0,0x0a5b0,0x15176,0x052b0,0x0a930,
        0x07954,0x06aa0,0x0ad50,0x05b52,0x04b60,0x0a6e6,0x0a4e0,0x0d260,0x0ea65,0x0d530,0x05aa0,0x076a3,
        0x096d0,0x04afb,0x04ad0,0x0a4d0,0x1d0b6,0x0d250,0x0d520,0x0dd45,0x0b5a0,0x056d0,0x055b2,0x049b0,
        0x0a577,0x0a4b0,0x0aa50,0x1b255,0x06d20,0x0ada0,0x14b63,0x09370,0x049f8,0x04970,0x064b0,0x168a6,
        0x0ea50,0x06b20,0x1a6c4,0x0aae0,0x0a2e0,0x0d2e3,0x0c960,0x0d557,0x0d4a0,0x0da50,0x05d55,0x056a0,
        0x0a6d0,0x055d4,0x052d0,0x0a9b8,0x0a950,0x0b4a0,0x0b6a6,0x0ad50,0x055a0,0x0aba4,0x0a5b0,0x052b0,0x0b273,
        0x06930,0x07337,0x06aa0,0x0ad50,0x14b55,0x04b60,0x0a570,0x054e4,0x0d160,0x0e968,0x0d520,
        0x0daa0,0x16aa6,0x056d0,0x04ae0,0x0a9d4,0x0a2d0,0x0d150,0x0f252,0x0d520
    )

    val MONTHS = arrayOf("正月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "冬月", "腊月")
    val DAYS = arrayOf("初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十")

    private val SOLAR_FESTIVALS = mapOf(
        "01-01" to "元旦", "02-14" to "情人节", "03-08" to "妇女节", "04-01" to "愚人节",
        "05-01" to "劳动节", "06-01" to "儿童节", "07-01" to "建党节", "08-01" to "建军节",
        "09-10" to "教师节", "10-01" to "国庆节", "10-31" to "万圣节", "11-11" to "光棍节",
        "12-24" to "平安夜", "12-25" to "圣诞节", "12-31" to "跨年夜"
    )

    private val LUNAR_FESTIVALS = mapOf(
        "1-1" to "春节", "1-15" to "元宵", "5-5" to "端午", "7-7" to "七夕",
        "8-15" to "中秋", "9-9" to "重阳", "12-8" to "腊八"
    )

    data class LunarDate(val lYear: Int, val lMonth: Int, val lDay: Int, val isLeap: Boolean)

    private fun leapMonth(y: Int) = INFO[y - 1900] and 0xf
    private fun leapDays(y: Int) = if (leapMonth(y) != 0) if (INFO[y - 1900] and 0x10000 != 0) 30 else 29 else 0
    private fun monthDays(y: Int, m: Int) = if (INFO[y - 1900] and (0x10000 shr m) != 0) 30 else 29

    private fun lYearDays(y: Int): Int {
        var sum = 348
        val info = INFO[y - 1900]
        var i = 0x8000
        while (i > 0x8) {
            if (info and i != 0) sum += 1
            i = i shr 1
        }
        return sum + leapDays(y)
    }

    private fun utcMillis(y: Int, m: Int, d: Int): Long {
        val c = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        c.set(y, m - 1, d, 0, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    fun solar2lunar(y: Int, m: Int, d: Int): LunarDate {
        var offset = floor((utcMillis(y, m, d) - utcMillis(1900, 1, 31)) / 86400000.0).toInt()
        var lYear = 1900
        var temp = 0
        while (lYear < 2101 && offset > 0) {
            temp = lYearDays(lYear)
            offset -= temp
            lYear++
        }
        if (offset < 0) {
            offset += temp
            lYear--
        }
        val leap = leapMonth(lYear)
        var isLeap = false
        var lMonth = 1
        var mDays: Int
        var i = 1
        while (i < 13) {
            if (leap > 0 && i == leap + 1 && !isLeap) {
                i--
                isLeap = true
                mDays = leapDays(lYear)
            } else {
                mDays = monthDays(lYear, i)
            }
            offset -= mDays
            if (offset < 0) {
                offset += mDays
                lMonth = i
                break
            }
            if (isLeap && i == leap + 1) isLeap = false
            i++
        }
        return LunarDate(lYear, if (isLeap) leap else lMonth, offset + 1, isLeap)
    }

    /** 公历节日，key=MM-dd。 */
    fun solarFestival(month: Int, day: Int): String =
        SOLAR_FESTIVALS["%02d-%02d".format(month, day)] ?: ""

    /** 二十四节气（按太阳视黄经，北京时间交节日）；key=M-d，按年缓存。 */
    fun solarTerm(year: Int, month: Int, day: Int): String =
        termMap(year)["$month-$day"] ?: ""

    private data class Term(val approxMonth: Int, val approxDay: Int, val lon: Double, val zh: String)

    // 近似交节日期仅用于圈定 ±4 天搜索窗口；真实日期由黄经求解。
    private val TERMS = listOf(
        Term(1, 6, 285.0, "小寒"), Term(1, 20, 300.0, "大寒"),
        Term(2, 4, 315.0, "立春"), Term(2, 19, 330.0, "雨水"),
        Term(3, 6, 345.0, "惊蛰"), Term(3, 21, 0.0, "春分"),
        Term(4, 5, 15.0, "清明"), Term(4, 20, 30.0, "谷雨"),
        Term(5, 6, 45.0, "立夏"), Term(5, 21, 60.0, "小满"),
        Term(6, 6, 75.0, "芒种"), Term(6, 21, 90.0, "夏至"),
        Term(7, 7, 105.0, "小暑"), Term(7, 23, 120.0, "大暑"),
        Term(8, 8, 135.0, "立秋"), Term(8, 23, 150.0, "处暑"),
        Term(9, 8, 165.0, "白露"), Term(9, 23, 180.0, "秋分"),
        Term(10, 8, 195.0, "寒露"), Term(10, 23, 210.0, "霜降"),
        Term(11, 7, 225.0, "立冬"), Term(11, 22, 240.0, "小雪"),
        Term(12, 7, 255.0, "大雪"), Term(12, 22, 270.0, "冬至")
    )

    private const val DAY_MS = 86400000L
    private val termCache = HashMap<Int, Map<String, String>>()

    private fun termMap(year: Int): Map<String, String> {
        termCache[year]?.let { return it }
        val map = HashMap<String, String>()
        for (t in TERMS) {
            val center = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(year, t.approxMonth - 1, t.approxDay, 0, 0, 0)
            }.timeInMillis
            var lo = center - 4 * DAY_MS
            var hi = center + 4 * DAY_MS
            repeat(60) {
                val mid = (lo + hi) / 2
                if (angleDiff(sunLongitude(mid), t.lon) < 0) lo = mid else hi = mid
            }
            val bj = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = (lo + hi) / 2 + 8 * 3600_000L
            }
            map["${bj.get(Calendar.MONTH) + 1}-${bj.get(Calendar.DAY_OF_MONTH)}"] = t.zh
        }
        termCache[year] = map
        return map
    }

    /** 太阳黄经相对目标角的最短有向差，归一化到 (-180,180]；交节前为负、后为正。 */
    private fun angleDiff(lon: Double, target: Double): Double {
        var d = (lon - target) % 360.0
        if (d < 0) d += 360.0
        return if (d > 180.0) d - 360.0 else d
    }

    /** 给定毫秒时刻的太阳视黄经（低精度天文公式，精度足以判定节气日期）。 */
    private fun sunLongitude(ms: Long): Double {
        val jd = ms / 86400000.0 + 2440587.5
        val t = (jd - 2451545.0) / 36525.0
        val l0 = (280.46646 + t * (36000.76983 + 0.0003032 * t)) % 360.0
        val m = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        val mr = Math.toRadians(m)
        val c = (Math.sin(mr) * (1.914602 - t * (0.004817 + 0.000014 * t))
            + Math.sin(2 * mr) * (0.019993 - 0.000101 * t)
            + Math.sin(3 * mr) * 0.000289)
        val omega = Math.toRadians(125.04 - 1934.136 * t)
        var lon = (l0 + c - 0.00569 - 0.00478 * Math.sin(omega)) % 360.0
        if (lon < 0) lon += 360.0
        return lon
    }

    /** 农历节日；含除夕（腊月最后一天）。 */
    fun lunarFestival(l: LunarDate): String {
        if (l.isLeap) return ""
        LUNAR_FESTIVALS["${l.lMonth}-${l.lDay}"]?.let { return it }
        if (l.lMonth == 12 && l.lDay == monthDays(l.lYear, 12)) return "除夕"
        return ""
    }

    /** 日历格内副标题用的农历标签：初一显示月名（闰前缀），其余显示日名。 */
    fun cellLabel(l: LunarDate): String {
        val month = (if (l.isLeap) "闰" else "") + MONTHS[l.lMonth - 1]
        return if (l.lDay == 1) month else DAYS[l.lDay - 1]
    }

    /** 详情卡完整农历短名，如「农历八月十五」。 */
    fun shortName(l: LunarDate): String =
        "农历" + MONTHS[l.lMonth - 1] + DAYS[l.lDay - 1]

    /** 内置节日英文名（key 为中文节日名）；英文环境使用，未命中回退原名。 */
    private val FESTIVAL_EN = mapOf(
        "元旦" to "New Year's Day",
        "情人节" to "Valentine's Day",
        "妇女节" to "Women's Day",
        "愚人节" to "April Fools' Day",
        "劳动节" to "Labour Day",
        "儿童节" to "Children's Day",
        "建党节" to "CPC Founding Day",
        "建军节" to "Army Day",
        "教师节" to "Teachers' Day",
        "国庆节" to "National Day",
        "万圣节" to "Halloween",
        "光棍节" to "Singles' Day",
        "平安夜" to "Christmas Eve",
        "圣诞节" to "Christmas",
        "跨年夜" to "New Year's Eve",
        "春节" to "Spring Festival",
        "元宵" to "Lantern Festival",
        "端午" to "Dragon Boat Festival",
        "七夕" to "Qixi Festival",
        "中秋" to "Mid-Autumn Festival",
        "重阳" to "Double Ninth Festival",
        "腊八" to "Laba Festival",
        "除夕" to "Chinese New Year's Eve",
        "小寒" to "Minor Cold", "大寒" to "Major Cold",
        "立春" to "Beginning of Spring", "雨水" to "Rain Water",
        "惊蛰" to "Awakening of Insects", "春分" to "Spring Equinox",
        "清明" to "Pure Brightness", "谷雨" to "Grain Rain",
        "立夏" to "Beginning of Summer", "小满" to "Grain Buds",
        "芒种" to "Grain in Ear", "夏至" to "Summer Solstice",
        "小暑" to "Minor Heat", "大暑" to "Major Heat",
        "立秋" to "Beginning of Autumn", "处暑" to "End of Heat",
        "白露" to "White Dew", "秋分" to "Autumn Equinox",
        "寒露" to "Cold Dew", "霜降" to "Frost's Descent",
        "立冬" to "Beginning of Winter", "小雪" to "Minor Snow",
        "大雪" to "Major Snow", "冬至" to "Winter Solstice"
    )

    /** 按语言返回节日名：英文环境取映射，其余（含繁中）沿用原名。 */
    fun festLabel(name: String, english: Boolean): String =
        if (english) FESTIVAL_EN[name] ?: name else name
}
