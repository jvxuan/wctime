package com.yizhizuo.weather

/** 未来 24 小时单条。 */
data class WxHourly(
    val time: String,
    val type: String,
    val temp: Double
)

/** 未来 15 天单条。 */
data class WxDaily(
    val date: String,
    val type: String,
    val high: Double,
    val low: Double
)

/** 一次天气拉取结果。 */
data class WxResult(
    val type: String,
    val temp: Double?,
    val high: Double?,
    val low: Double?,
    val hourly: List<WxHourly>,
    val daily: List<WxDaily>
)
