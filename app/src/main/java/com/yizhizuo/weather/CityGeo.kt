package com.yizhizuo.weather

/** 常用城市内置经纬度，避免中文地名在 Open-Meteo 地理编码上错配到同名地点。未命中再走在线 geocoding。 */
object CityGeo {

    /** 可选城市名列表（内置坐标齐全），供城市选择器使用。 */
    val CITIES: List<String> = CityCatalog.ENTRIES.map { it.zh }

    /** 返回 (lat, lon)；未命中返回 null。 */
    fun lookup(name: String): Pair<Double, Double>? = CityCatalog.lookup(name)
}
