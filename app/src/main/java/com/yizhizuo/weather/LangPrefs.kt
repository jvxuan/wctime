package com.yizhizuo.weather

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** 应用内语言偏好：缓存当前选择，供 attachBaseContext 同步读取；切换后写 DataStore 并刷新缓存。 */
object LangPrefs {

    const val KEY_SYSTEM = "system"
    const val KEY_ZH = "zh"
    const val KEY_ZH_TW = "zhTW"
    const val KEY_EN = "en"

    @Volatile
    var current: String = KEY_SYSTEM

    fun localeFor(lang: String): Locale = when (lang) {
        KEY_ZH -> Locale("zh")
        KEY_ZH_TW -> Locale("zh", "TW")
        KEY_EN -> Locale("en")
        else -> Locale.getDefault()
    }

    /** 未显式选择（system）时，按系统语言归一到具体语言键，保证语言按钮有选中态。 */
    fun defaultBySystem(): String {
        val loc = Locale.getDefault()
        return when (loc.language) {
            "en" -> KEY_EN
            "zh" -> if (loc.country == "TW" || loc.country == "HK" || loc.country == "MO") KEY_ZH_TW else KEY_ZH
            else -> KEY_ZH
        }
    }

    /** 按当前偏好生成配置后的 Context 包装。 */
    fun wrap(base: Context): Context {
        val locale = localeFor(current)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}
