package com.yizhizuo.weather

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dataStore by preferencesDataStore("wct_prefs")

/** 语言偏好需在 attachBaseContext 同步读取，独立走 SharedPreferences，避免 DataStore 异步时序导致界面语言不生效。 */
private const val LANG_PREFS = "wct_lang"
private const val LANG_KEY = "app_lang"
private val Context.langSp get() = getSharedPreferences(LANG_PREFS, Context.MODE_PRIVATE)

fun loadLangSync(context: Context): String {
    val saved = context.langSp.getString(LANG_KEY, LangPrefs.KEY_SYSTEM) ?: LangPrefs.KEY_SYSTEM
    return if (saved == LangPrefs.KEY_SYSTEM) LangPrefs.defaultBySystem() else saved
}

fun saveLangSync(context: Context, lang: String) {
    context.langSp.edit().putString(LANG_KEY, lang).apply()
}
private val LOCATION_KEY = stringPreferencesKey("location")
private val WX_CITIES_KEY = stringPreferencesKey("wx_cities")
private val CLOCK_CITIES_KEY = stringPreferencesKey("clock_cities")
private val WX_ACTIVE_KEY = stringPreferencesKey("wx_active")
private val CLOCK_ACTIVE_KEY = stringPreferencesKey("clock_active")
private val ANALYTICS_KEY = stringPreferencesKey("analytics")

object PrefsStore {

    val DEFAULT_WX_CITIES = listOf("佛山", "香港", "北京")
    val DEFAULT_CLOCK_CITIES = listOf(
        "香港", "东京", "新加坡", "迪拜", "伦敦", "巴黎", "莫斯科", "纽约", "洛杉矶", "悉尼"
    )

    suspend fun saveLang(context: Context, lang: String) = saveLangSync(context, lang)

    suspend fun loadLang(context: Context): String = loadLangSync(context)

    suspend fun saveLocation(context: Context, loc: String) {
        context.dataStore.edit { it[LOCATION_KEY] = loc }
    }

    suspend fun loadLocation(context: Context): String {
        return context.dataStore.data.first()[LOCATION_KEY] ?: ""
    }

    suspend fun saveWxCities(context: Context, cities: List<String>, active: String) {
        context.dataStore.edit {
            it[WX_CITIES_KEY] = cities.joinToString(",")
            it[WX_ACTIVE_KEY] = active
        }
    }

    suspend fun loadWxCities(context: Context): Pair<List<String>, String> {
        val p = context.dataStore.data.first()
        val cities = split(p[WX_CITIES_KEY]) ?: DEFAULT_WX_CITIES
        val active = p[WX_ACTIVE_KEY] ?: cities.firstOrNull().orEmpty()
        return cities to active
    }

    suspend fun saveClockCities(context: Context, cities: List<String>, active: String) {
        context.dataStore.edit {
            it[CLOCK_CITIES_KEY] = cities.joinToString(",")
            it[CLOCK_ACTIVE_KEY] = active
        }
    }

    suspend fun loadClockCities(context: Context): Pair<List<String>, String> {
        val p = context.dataStore.data.first()
        val cities = split(p[CLOCK_CITIES_KEY]) ?: DEFAULT_CLOCK_CITIES
        val active = p[CLOCK_ACTIVE_KEY] ?: cities.firstOrNull().orEmpty()
        return cities to active
    }

    suspend fun setAnalyticsOptedOut(context: Context, off: Boolean) {
        context.dataStore.edit { it[ANALYTICS_KEY] = if (off) "off" else "on" }
    }

    suspend fun analyticsOptedOut(context: Context): Boolean {
        return context.dataStore.data.first()[ANALYTICS_KEY] == "off"
    }

    private fun split(raw: String?): List<String>? {
        if (raw == null) return null
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { null }
    }
}
