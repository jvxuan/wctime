package com.yizhizuo.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Open-Meteo 天气数据拉取；地理编码结果进程内缓存。 */
class WeatherRepository {

    private val geoCache = mutableMapOf<String, Pair<Double, Double>>()

    suspend fun fetch(city: String): WxResult = withContext(Dispatchers.IO) {
        val geo = geoCache[city] ?: CityGeo.lookup(city) ?: run {
            val gj = getJson("https://geocoding-api.open-meteo.com/v1/search?name=" +
                java.net.URLEncoder.encode(city, "UTF-8") +
                "&count=1&language=zh&format=json")
            val results = gj.optJSONArray("results") ?: throw IllegalStateException("no geo")
            val r = results.getJSONObject(0)
            val g = r.getDouble("latitude") to r.getDouble("longitude")
            geoCache[city] = g
            g
        }
        geoCache[city] = geo
        val (lat, lon) = geo
        val forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,weather_code" +
            "&hourly=temperature_2m,weather_code" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
            "&forecast_days=15&timezone=auto"
        val wj = getJson(forecastUrl)

        val cur = wj.optJSONObject("current") ?: JSONObject()
        val d = wj.optJSONObject("daily") ?: JSONObject()
        val h = wj.optJSONObject("hourly") ?: JSONObject()

        // 未来 24 小时：从当前小时起取 24 条，丢弃 30 分钟前的历史小时
        val hTimes = h.optJSONArray("time")
        val hTemp = h.optJSONArray("temperature_2m")
        val hCode = h.optJSONArray("weather_code")
        val hourly = mutableListOf<WxHourly>()
        val nowMs = System.currentTimeMillis()
        // Open-Meteo 在 timezone=auto 时按城市当地时区返回时间，用其偏移解析，
        // 不能用手机系统时区，否则跨时区城市的“当前小时”会错位。
        val offsetSec = wj.optInt("utc_offset_seconds", 0)
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone(gmtOffsetId(offsetSec))
        }
        // 高亮列：落在当前整点小时内的那条；若当前小时已被过滤（分钟>=30），回退首列。
        var hourHighlight = 0
        if (hTimes != null && hTemp != null && hCode != null) {
            for (i in 0 until hTimes.length()) {
                if (hourly.size >= 24) break
                val t = hTimes.optString(i)
                val tMs = runCatching { fmt.parse(t)?.time ?: 0L }.getOrDefault(0L)
                if (tMs < nowMs - 30 * 60_000L) continue
                val addedIdx = hourly.size
                if (tMs <= nowMs && nowMs < tMs + 3600_000L) hourHighlight = addedIdx
                hourly.add(
                    WxHourly(
                        time = t.substringAfter('T').take(5),
                        type = wmoToType(hCode.optInt(i, -1)),
                        temp = hTemp.optDouble(i, Double.NaN)
                    )
                )
            }
        }
        if (hourly.isEmpty()) hourHighlight = 0
        else hourHighlight = hourHighlight.coerceIn(0, hourly.size - 1)

        val dTimes = d.optJSONArray("time")
        val dCode = d.optJSONArray("weather_code")
        val dMax = d.optJSONArray("temperature_2m_max")
        val dMin = d.optJSONArray("temperature_2m_min")
        val daily = mutableListOf<WxDaily>()
        if (dTimes != null && dCode != null && dMax != null && dMin != null) {
            for (i in 0 until dTimes.length()) {
                daily.add(
                    WxDaily(
                        date = dTimes.optString(i),
                        type = wmoToType(dCode.optInt(i, -1)),
                        high = dMax.optDouble(i, Double.NaN),
                        low = dMin.optDouble(i, Double.NaN)
                    )
                )
            }
        }

        WxResult(
            type = wmoToType(cur.optInt("weather_code", -1)),
            temp = if (cur.has("temperature_2m")) cur.optDouble("temperature_2m", Double.NaN) else null,
            high = if (dMax != null && dMax.length() > 0) dMax.optDouble(0, Double.NaN) else null,
            low = if (dMin != null && dMin.length() > 0) dMin.optDouble(0, Double.NaN) else null,
            hourly = hourly,
            daily = daily,
            hourHighlight = hourHighlight
        )
    }

    private fun gmtOffsetId(offsetSec: Int): String {
        val sign = if (offsetSec >= 0) "+" else "-"
        val a = kotlin.math.abs(offsetSec)
        return "GMT$sign%02d:%02d".format(a / 3600, (a % 3600) / 60)
    }

    private fun getJson(url: String): JSONObject {
        var last: Exception? = null
        repeat(2) {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
            }
            try {
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code !in 200..299) throw IllegalStateException("HTTP $code")
                return JSONObject(body)
            } catch (e: Exception) {
                last = e
            } finally {
                conn.disconnect()
            }
        }
        throw last ?: IllegalStateException("network error")
    }

    companion object {
        fun wmoToType(code: Int): String = when (code) {
            0 -> "sunny"
            1, 2 -> "cloudy"
            3, 45, 48 -> "overcast"
            71, 73, 75, 77, 85, 86 -> "snow"
            95, 96, 99 -> "storm"
            else -> "rain"
        }

        fun emoji(type: String): String = when (type) {
            "sunny" -> "☀️"
            "cloudy" -> "⛅"
            "overcast" -> "☁️"
            "rain" -> "🌧️"
            "storm" -> "⛈️"
            "snow" -> "❄️"
            else -> "🌡️"
        }
    }
}
