package com.yizhizuo.weather

/** 内置城市目录：稳定 id、地区分组、三语名、经纬度、IANA 时区。供两级城市选择器与坐标/时区兜底使用。 */
object CityCatalog {

    data class CityEntry(
        val id: String,
        val region: String,
        val lat: Double,
        val lon: Double,
        val tz: String,
        val zh: String,
        val zhTW: String,
        val en: String
    )

    /** 地区 key → 三语名（zh, zhTW, en）。 */
    private val REGIONS: List<Pair<String, List<String>>> = listOf(
        "cn" to listOf("中国内地", "中國內地", "Mainland China"),
        "hmt" to listOf("港澳台", "港澳台", "HK · Macau · Taipei"),
        "asia" to listOf("亚洲", "亞洲", "Asia"),
        "europe" to listOf("欧洲", "歐洲", "Europe"),
        "na" to listOf("北美", "北美", "North America"),
        "oceania" to listOf("大洋洲", "大洋洲", "Oceania"),
        "latam" to listOf("拉美", "拉美", "Latin America"),
        "africa" to listOf("非洲", "非洲", "Africa")
    )

    val ENTRIES: List<CityEntry> = listOf(
        // 中国内地
        CityEntry("beijing", "cn", 39.9075, 116.3972, "Asia/Shanghai", "北京", "北京", "Beijing"),
        CityEntry("shanghai", "cn", 31.2304, 121.4737, "Asia/Shanghai", "上海", "上海", "Shanghai"),
        CityEntry("guangzhou", "cn", 23.1291, 113.2644, "Asia/Shanghai", "广州", "廣州", "Guangzhou"),
        CityEntry("shenzhen", "cn", 22.5431, 114.0579, "Asia/Shanghai", "深圳", "深圳", "Shenzhen"),
        CityEntry("foshan", "cn", 23.0268, 113.1219, "Asia/Shanghai", "佛山", "佛山", "Foshan"),
        CityEntry("dongguan", "cn", 23.0207, 113.7518, "Asia/Shanghai", "东莞", "東莞", "Dongguan"),
        CityEntry("chengdu", "cn", 30.5728, 104.0668, "Asia/Shanghai", "成都", "成都", "Chengdu"),
        CityEntry("chongqing", "cn", 29.5630, 106.5516, "Asia/Shanghai", "重庆", "重慶", "Chongqing"),
        CityEntry("hangzhou", "cn", 30.2741, 120.1551, "Asia/Shanghai", "杭州", "杭州", "Hangzhou"),
        CityEntry("nanjing", "cn", 32.0603, 118.7969, "Asia/Shanghai", "南京", "南京", "Nanjing"),
        CityEntry("wuhan", "cn", 30.5928, 114.3055, "Asia/Shanghai", "武汉", "武漢", "Wuhan"),
        CityEntry("xian", "cn", 34.3416, 108.9398, "Asia/Shanghai", "西安", "西安", "Xi'an"),
        // 港澳台
        CityEntry("hongkong", "hmt", 22.3193, 114.1694, "Asia/Hong_Kong", "香港", "香港", "Hong Kong"),
        CityEntry("macau", "hmt", 22.1987, 113.5439, "Asia/Macau", "澳门", "澳門", "Macau"),
        CityEntry("taipei", "hmt", 25.0330, 121.5654, "Asia/Taipei", "台北", "臺北", "Taipei"),
        // 亚洲
        CityEntry("tokyo", "asia", 35.6762, 139.6503, "Asia/Tokyo", "东京", "東京", "Tokyo"),
        CityEntry("seoul", "asia", 37.5665, 126.9780, "Asia/Seoul", "首尔", "首爾", "Seoul"),
        CityEntry("singapore", "asia", 1.3521, 103.8198, "Asia/Singapore", "新加坡", "新加坡", "Singapore"),
        CityEntry("bangkok", "asia", 13.7563, 100.5018, "Asia/Bangkok", "曼谷", "曼谷", "Bangkok"),
        CityEntry("kualalumpur", "asia", 3.1390, 101.6869, "Asia/Kuala_Lumpur", "吉隆坡", "吉隆坡", "Kuala Lumpur"),
        CityEntry("jakarta", "asia", -6.2088, 106.8456, "Asia/Jakarta", "雅加达", "雅加達", "Jakarta"),
        CityEntry("manila", "asia", 14.5995, 120.9842, "Asia/Manila", "马尼拉", "馬尼拉", "Manila"),
        CityEntry("mumbai", "asia", 19.0761, 72.8777, "Asia/Kolkata", "孟买", "孟買", "Mumbai"),
        CityEntry("dubai", "asia", 25.2048, 55.2708, "Asia/Dubai", "迪拜", "迪拜", "Dubai"),
        CityEntry("istanbul", "asia", 41.0082, 28.9784, "Europe/Istanbul", "伊斯坦布尔", "伊斯坦堡", "Istanbul"),
        // 欧洲
        CityEntry("london", "europe", 51.5074, -0.1278, "Europe/London", "伦敦", "倫敦", "London"),
        CityEntry("paris", "europe", 48.8566, 2.3522, "Europe/Paris", "巴黎", "巴黎", "Paris"),
        CityEntry("moscow", "europe", 55.7558, 37.6173, "Europe/Moscow", "莫斯科", "莫斯科", "Moscow"),
        CityEntry("berlin", "europe", 52.5200, 13.4050, "Europe/Berlin", "柏林", "柏林", "Berlin"),
        CityEntry("rome", "europe", 41.9028, 12.4964, "Europe/Rome", "罗马", "羅馬", "Rome"),
        CityEntry("madrid", "europe", 40.4168, -3.7038, "Europe/Madrid", "马德里", "馬德里", "Madrid"),
        CityEntry("amsterdam", "europe", 52.3676, 4.9041, "Europe/Amsterdam", "阿姆斯特丹", "阿姆斯特丹", "Amsterdam"),
        CityEntry("zurich", "europe", 47.3769, 8.5417, "Europe/Zurich", "苏黎世", "蘇黎世", "Zurich"),
        // 北美
        CityEntry("newyork", "na", 40.7128, -74.0060, "America/New_York", "纽约", "紐約", "New York"),
        CityEntry("losangeles", "na", 34.0522, -118.2437, "America/Los_Angeles", "洛杉矶", "洛杉磯", "Los Angeles"),
        CityEntry("sanfrancisco", "na", 37.7749, -122.4194, "America/Los_Angeles", "旧金山", "舊金山", "San Francisco"),
        CityEntry("chicago", "na", 41.8781, -87.6298, "America/Chicago", "芝加哥", "芝加哥", "Chicago"),
        CityEntry("toronto", "na", 43.6532, -79.3832, "America/Toronto", "多伦多", "多倫多", "Toronto"),
        CityEntry("winnipeg", "na", 49.8951, -97.1384, "America/Winnipeg", "温尼伯", "溫尼伯", "Winnipeg"),
        CityEntry("vancouver", "na", 49.2827, -123.1207, "America/Vancouver", "温哥华", "溫哥華", "Vancouver"),
        CityEntry("montreal", "na", 45.5017, -73.5673, "America/Toronto", "蒙特利尔", "蒙特利爾", "Montreal"),
        CityEntry("calgary", "na", 51.0447, -114.0719, "America/Edmonton", "卡尔加里", "卡爾加里", "Calgary"),
        CityEntry("ottawa", "na", 45.4215, -75.6972, "America/Toronto", "渥太华", "渥太華", "Ottawa"),
        // 大洋洲
        CityEntry("sydney", "oceania", -33.8688, 151.2093, "Australia/Sydney", "悉尼", "悉尼", "Sydney"),
        CityEntry("melbourne", "oceania", -37.8136, 144.9631, "Australia/Melbourne", "墨尔本", "墨爾本", "Melbourne"),
        CityEntry("auckland", "oceania", -36.8485, 174.7633, "Pacific/Auckland", "奥克兰", "奧克蘭", "Auckland"),
        // 拉美
        CityEntry("mexicocity", "latam", 19.4326, -99.1332, "America/Mexico_City", "墨西哥城", "墨西哥城", "Mexico City"),
        CityEntry("saopaulo", "latam", -23.5505, -46.6333, "America/Sao_Paulo", "圣保罗", "聖保羅", "São Paulo"),
        CityEntry("buenosaires", "latam", -34.6037, -58.3816, "America/Argentina/Buenos_Aires", "布宜诺斯艾利斯", "布宜諾斯艾利斯", "Buenos Aires"),
        CityEntry("lima", "latam", -12.0464, -77.0428, "America/Lima", "利马", "利馬", "Lima"),
        CityEntry("santiago", "latam", -33.4489, -70.6693, "America/Santiago", "圣地亚哥", "聖地亞哥", "Santiago"),
        // 非洲
        CityEntry("cairo", "africa", 30.0444, 31.2357, "Africa/Cairo", "开罗", "開羅", "Cairo"),
        CityEntry("johannesburg", "africa", -26.2041, 28.0473, "Africa/Johannesburg", "约翰内斯堡", "約翰內斯堡", "Johannesburg"),
        CityEntry("nairobi", "africa", -1.2921, 36.8219, "Africa/Nairobi", "内罗毕", "奈洛比", "Nairobi")
    )

    /** 地区列表（key → 显示名），按当前语言。 */
    fun regions(lang: String): List<Pair<String, String>> =
        REGIONS.map { (key, names) -> key to names[langIndex(lang)] }

    /** 某地区下的城市条目。 */
    fun citiesOf(region: String): List<CityEntry> = ENTRIES.filter { it.region == region }

    /** 城市在当前语言下的显示名。 */
    fun displayName(entry: CityEntry, lang: String): String = when (lang) {
        LangPrefs.KEY_ZH_TW -> entry.zhTW
        LangPrefs.KEY_EN -> entry.en
        else -> entry.zh
    }

    /** 按展示名 / 别名 / id 反查条目（兼容存量中文名与英文名）。 */
    fun byAlias(name: String): CityEntry? {
        val n = name.trim().lowercase()
        if (n.isEmpty()) return null
        return ENTRIES.firstOrNull {
            it.id == n ||
                it.zh.lowercase() == n || it.zhTW.lowercase() == n || it.en.lowercase() == n
        }
    }

    /** 坐标兜底：未命中返回 null。 */
    fun lookup(name: String): Pair<Double, Double>? =
        byAlias(name)?.let { it.lat to it.lon }

    /** 时区兜底：未命中返回 null。 */
    fun zoneOf(name: String): String? = byAlias(name)?.tz

    /** 把存量展示名归一到当前语言的显示名；未命中原样返回。 */
    fun localize(name: String, lang: String): String =
        byAlias(name)?.let { displayName(it, lang) } ?: name

    private fun langIndex(lang: String): Int = when (lang) {
        LangPrefs.KEY_ZH_TW -> 1
        LangPrefs.KEY_EN -> 2
        else -> 0
    }
}
