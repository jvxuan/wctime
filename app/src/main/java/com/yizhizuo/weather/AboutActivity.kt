package com.yizhizuo.weather

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.widget.ImageButton
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class AboutActivity : BaseActivity() {

    private companion object {
        const val RELEASES_URL = "https://github.com/jvxuan/wctime/releases"
        const val LATEST_API = "https://api.github.com/repos/jvxuan/wctime/releases/latest"
    }

    private var checking = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }

        val descTv = findViewById<TextView>(R.id.about_desc)
        val desc = getString(R.string.about_desc)
        val descSp = SpannableString(desc)
        val lastBreak = desc.lastIndexOf('\n')
        if (lastBreak >= 0) {
            descSp.setSpan(
                ForegroundColorSpan(getColor(R.color.brand)),
                lastBreak + 1, desc.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        descTv.text = descSp
        findViewById<TextView>(R.id.about_note).text = getString(R.string.about_note)
        findViewById<TextView>(R.id.about_meta).text = getString(R.string.about_meta)
        findViewById<TextView>(R.id.about_author).text = getString(R.string.about_author)
        findViewById<TextView>(R.id.about_author_bio).text = getString(R.string.about_author_bio)
        findViewById<TextView>(R.id.about_app).text = getString(R.string.brand)

        val version = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: ""
        } catch (_: Exception) { "" }
        findViewById<TextView>(R.id.about_version).text =
            "${getString(R.string.about_version)}: $version"

        val updateBtn = findViewById<android.view.View>(R.id.about_update)
        val status = findViewById<TextView>(R.id.about_update_status)
        updateBtn.setOnClickListener { checkLatest(updateBtn, status) }

        findViewById<TextView>(R.id.about_email).setOnClickListener {
            runCatching {
                startActivity(
                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${getString(R.string.about_email)}"))
                )
            }
        }
    }

    /** 点击后请求 GitHub latest Release：检查中显示进度；失败可点状态重试；成功后最新灰字 / 有新版显示版本号并跳 Releases。 */
    private fun checkLatest(btn: android.view.View, status: TextView) {
        val localVersion = try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: ""
        } catch (_: Exception) { "" }
        if (localVersion.isBlank() || checking) return
        checking = true
        btn.visibility = android.view.View.GONE
        status.visibility = android.view.View.VISIBLE
        status.setOnClickListener(null)
        status.setTextColor(getColor(R.color.muted))
        status.text = getString(R.string.about_checking)
        lifecycleScope.launch {
            val remote = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = (URL(LATEST_API).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 8000
                        setRequestProperty("Accept", "application/vnd.github+json")
                    }
                    val body = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    JSONObject(body).optString("tag_name")
                        .removePrefix("v").removePrefix("V").trim()
                }.getOrNull()
            }
            checking = false
            if (remote.isNullOrBlank()) {
                status.text = getString(R.string.about_check_failed)
                status.setTextColor(getColor(R.color.muted))
                status.setOnClickListener { checkLatest(btn, status) }
                return@launch
            }
            if (compareVersion(localVersion, remote) >= 0) {
                status.text = getString(R.string.about_up_to_date)
                status.setTextColor(getColor(R.color.muted))
                status.setOnClickListener(null)
            } else {
                status.text = "v$remote"
                status.setTextColor(getColor(R.color.brand))
                status.setOnClickListener {
                    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES_URL))) }
                }
            }
        }
    }

    private fun compareVersion(a: String, b: String): Int {
        val pa = a.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val pb = b.split(".").map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val n = maxOf(pa.size, pb.size)
        for (i in 0 until n) {
            val x = pa.getOrElse(i) { 0 }
            val y = pb.getOrElse(i) { 0 }
            if (x != y) return x.compareTo(y)
        }
        return 0
    }
}
