package com.yizhizuo.weather

import android.app.Application
import android.content.Context

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        installCrashHandler()
        // 同步读取语言偏好，保证首个 Activity 的 attachBaseContext 即按所选语言配置。
        LangPrefs.current = loadLangSync(this)
    }

    /** 未捕获异常落盘到 filesDir 与外部目录 crash.txt；随后转默认处理器。 */
    private fun installCrashHandler() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                CrashReport.record(this@App, throwable)
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    companion object {
        fun versionName(context: Context): String = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (_: Exception) {
            ""
        }
    }
}
