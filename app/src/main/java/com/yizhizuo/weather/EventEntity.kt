package com.yizhizuo.weather

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 日历日期标注；calType = "solar"（新历）/ "lunar"（农历）；repeat=true 按每年月日重复。 */
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val note: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val repeat: Boolean,
    val calType: String
)
