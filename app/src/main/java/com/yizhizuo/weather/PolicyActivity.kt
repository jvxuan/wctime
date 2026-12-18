package com.yizhizuo.weather

import android.os.Bundle
import android.text.Html
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** 隐私政策正文（对齐 H5 PRIVACY 三语章节）。 */
class PolicyActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_policy)

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
        val html = when (LangPrefs.current) {
            LangPrefs.KEY_EN -> EN_HTML
            LangPrefs.KEY_ZH_TW -> ZH_TW_HTML
            else -> ZH_HTML
        }
        @Suppress("DEPRECATION")
        findViewById<TextView>(R.id.policy_body).text = Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY)
    }

    companion object {
        private const val ZH_HTML = """
            <p>本政策说明 WCtime（天气日历时间）在使用过程中对信息的处理方式。本应用以本地使用为主，尽量减少对个人信息的收集。</p>
            <h2>本地存储</h2>
            <ul>
            <li>城市、天气备注、日期标注等内容仅保存在当前设备的本地存储（localStorage）。</li>
            <li>清除应用数据后，本地记录将一并删除。</li>
            </ul>
            <h2>数据上传</h2>
            <ul>
            <li>应用默认不连接后台服务器，不上传你的个人数据。</li>
            <li>天气数据来自公开气象接口（Open-Meteo），请求不含个人身份信息。</li>
            </ul>
            <h2>数据备份</h2>
            <ul>
            <li>你可在「数据备份」中导出或导入 JSON 文件。</li>
            <li>导出文件仅保存在你选择的设备或存储位置。</li>
            </ul>
        """

        private const val ZH_TW_HTML = """
            <p>本政策說明 WCtime（天氣日曆時間）在使用過程中對資訊的處理方式。本應用以本機使用為主，盡量減少對個人資訊的蒐集。</p>
            <h2>本機儲存</h2>
            <ul>
            <li>城市、天氣備註、日期標註等內容僅儲存在目前裝置的本機儲存（localStorage）。</li>
            <li>清除應用資料後，本機記錄將一併刪除。</li>
            </ul>
            <h2>資料上傳</h2>
            <ul>
            <li>應用預設不連接後台伺服器，不上傳你的個人資料。</li>
            <li>天氣資料來自公開氣象接口（Open-Meteo），請求不含個人身份資訊。</li>
            </ul>
            <h2>資料備份</h2>
            <ul>
            <li>你可在「資料備份」中匯出或匯入 JSON 檔案。</li>
            <li>匯出檔案僅儲存在你選擇的裝置或儲存位置。</li>
            </ul>
        """

        private const val EN_HTML = """
            <p>This policy explains how WCtime (Weather Calendar Time) handles information while you use it. The app works mainly on-device and collects as little personal data as possible.</p>
            <h2>Local storage</h2>
            <ul>
            <li>Cities, weather notes and marked dates are stored only in this device's local storage (localStorage).</li>
            <li>Clearing app data removes all local records.</li>
            </ul>
            <h2>Data upload</h2>
            <ul>
            <li>The app does not connect to a backend server by default and does not upload your personal data.</li>
            <li>Weather data comes from the public Open-Meteo API; requests carry no personal identity info.</li>
            </ul>
            <h2>Backup</h2>
            <ul>
            <li>You can export or import a JSON file in Backup.</li>
            <li>Exported files are kept only on the device or storage location you choose.</li>
            </ul>
        """
    }
}
