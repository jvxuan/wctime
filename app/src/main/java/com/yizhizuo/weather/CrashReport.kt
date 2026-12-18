package com.yizhizuo.weather

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AlertDialog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 崩溃取证：把栈写入 filesDir/crash.txt，并弹窗展示 + 复制，便于无设备环境定位。 */
object CrashReport {

    fun record(context: Context, throwable: Throwable): String {
        val trace = Log.getStackTraceString(throwable)
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val body = "\n===== $stamp =====\n$trace\n"
        runCatching {
            listOfNotNull(
                File(context.filesDir, "crash.txt"),
                context.getExternalFilesDir(null)?.let { File(it, "crash.txt") }
            ).forEach { file ->
                val existing = if (file.exists()) file.readText(Charsets.UTF_8) else ""
                file.writeText("$existing$body", Charsets.UTF_8)
            }
        }
        return trace
    }

    fun showDialog(activity: android.app.Activity, throwable: Throwable) {
        val trace = record(activity, throwable)
        val clipboard = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        AlertDialog.Builder(activity)
            .setTitle("启动出错")
            .setMessage(trace.take(2000))
            .setPositiveButton("复制") { _, _ ->
                clipboard.setPrimaryClip(ClipData.newPlainText("crash", trace))
            }
            .setNegativeButton("关闭", null)
            .show()
    }
}
