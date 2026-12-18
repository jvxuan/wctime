package com.yizhizuo.weather

import java.util.Locale

/** 常用城市 → IANA 时区；未命中回退本地时区。规则照搬 H5 CITY_TZ。 */
object CityTz {

    private val MAP = mapOf(
        "北京" to "Asia/Shanghai", "上海" to "Asia/Shanghai", "广州" to "Asia/Shanghai",
        "深圳" to "Asia/Shanghai", "佛山" to "Asia/Shanghai", "东莞" to "Asia/Shanghai",
        "成都" to "Asia/Shanghai", "重庆" to "Asia/Shanghai", "杭州" to "Asia/Shanghai",
        "南京" to "Asia/Shanghai", "武汉" to "Asia/Shanghai", "西安" to "Asia/Shanghai",
        "中国" to "Asia/Shanghai",
        "香港" to "Asia/Hong_Kong", "hongkong" to "Asia/Hong_Kong", "hong kong" to "Asia/Hong_Kong",
        "澳门" to "Asia/Macau", "台北" to "Asia/Taipei", "taipei" to "Asia/Taipei",
        "东京" to "Asia/Tokyo", "tokyo" to "Asia/Tokyo", "大阪" to "Asia/Tokyo",
        "首尔" to "Asia/Seoul", "seoul" to "Asia/Seoul",
        "新加坡" to "Asia/Singapore", "singapore" to "Asia/Singapore",
        "曼谷" to "Asia/Bangkok", "bangkok" to "Asia/Bangkok",
        "吉隆坡" to "Asia/Kuala_Lumpur", "kuala lumpur" to "Asia/Kuala_Lumpur",
        "雅加达" to "Asia/Jakarta", "jakarta" to "Asia/Jakarta",
        "迪拜" to "Asia/Dubai", "dubai" to "Asia/Dubai", "孟买" to "Asia/Kolkata", "mumbai" to "Asia/Kolkata",
        "伦敦" to "Europe/London", "london" to "Europe/London",
        "巴黎" to "Europe/Paris", "paris" to "Europe/Paris",
        "柏林" to "Europe/Berlin", "berlin" to "Europe/Berlin",
        "莫斯科" to "Europe/Moscow", "moscow" to "Europe/Moscow",
        "马德里" to "Europe/Madrid", "罗马" to "Europe/Rome", "rome" to "Europe/Rome",
        "纽约" to "America/New_York", "new york" to "America/New_York",
        "华盛顿" to "America/New_York", "多伦多" to "America/Toronto", "toronto" to "America/Toronto",
        "洛杉矶" to "America/Los_Angeles", "los angeles" to "America/Los_Angeles",
        "旧金山" to "America/Los_Angeles", "san francisco" to "America/Los_Angeles",
        "温哥华" to "America/Vancouver", "vancouver" to "America/Vancouver",
        "悉尼" to "Australia/Sydney", "sydney" to "Australia/Sydney",
        "墨尔本" to "Australia/Melbourne", "melbourne" to "Australia/Melbourne"
    )

    fun zone(name: String): String? {
        val n = name.trim().lowercase(Locale.US)
        if (n.isEmpty()) return null
        CityCatalog.zoneOf(name)?.let { return it }
        MAP[n]?.let { return it }
        for ((k, v) in MAP) {
            if (n.contains(k) || k.contains(n)) return v
        }
        return null
    }
}
