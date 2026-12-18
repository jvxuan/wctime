package com.yizhizuo.weather

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : BaseActivity() {

    private lateinit var repository: EventRepository
    private lateinit var topTitle: TextView
    private lateinit var btnTopCity: ImageButton
    private lateinit var btnTopEvent: ImageButton

    private lateinit var wxController: WeatherController
    private lateinit var calController: CalController
    private lateinit var clockController: ClockController
    private lateinit var eventDialogs: EventDialogManager

    private lateinit var wxPane: View
    private lateinit var calPane: View
    private lateinit var timePane: View
    private lateinit var settingsPane: View

    companion object {
        const val TAB_WX = "wx"
        const val TAB_CAL = "cal"
        const val TAB_TIME = "time"
        const val TAB_SETTINGS = "settings"

        /** recreate（切语言）后恢复到的 Tab，避免重建后跳回天气页。 */
        var restoreTab = TAB_WX
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_main)

            repository = EventRepository(AppDb.get(this).eventDao())

            topTitle = findViewById(R.id.top_title)
            btnTopCity = findViewById(R.id.btn_top_city)
            btnTopEvent = findViewById(R.id.btn_top_event)

            wxPane = findViewById(R.id.wx_pane)
            calPane = findViewById(R.id.cal_pane)
            timePane = findViewById(R.id.time_pane)
            settingsPane = findViewById(R.id.settings_pane)

            wxController = WeatherController(this, wxPane)
            calController = CalController(this, calPane, repository)
            clockController = ClockController(this, timePane)
            eventDialogs = EventDialogManager(this, repository)

            val nav = findViewById<BottomNavigationView>(R.id.bottom_nav)
            applyNavLabel(nav)
            nav.setOnItemSelectedListener { item ->
                when (item.itemId) {
                    R.id.nav_wx -> switchTab(TAB_WX)
                    R.id.nav_cal -> switchTab(TAB_CAL)
                    R.id.nav_time -> switchTab(TAB_TIME)
                    R.id.nav_settings -> switchTab(TAB_SETTINGS)
                }
                true
            }

            btnTopCity.setOnClickListener {
                val scope = if (currentTab == TAB_TIME) "clock" else "wx"
                CityManagerDialog(this, scope) { refreshCurrent() }.show()
            }
            btnTopEvent.setOnClickListener { eventDialogs.openList() }

            setupSettings()

            LangPrefs.current = loadLangSync(this)
            refreshLang?.invoke()
            switchTab(restoreTab)
        } catch (e: Throwable) {
            CrashReport.showDialog(this, e)
        }
    }

    private fun applyNavLabel(nav: BottomNavigationView) {
        nav.itemIconTintList = null
        nav.elevation = 0f
        fun walk(v: View) {
            if (v is TextView) {
                v.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                val lp = v.layoutParams
                if (lp is android.view.ViewGroup.MarginLayoutParams) {
                    lp.topMargin = 0
                    v.layoutParams = lp
                }
            } else if (v is android.view.ViewGroup) {
                for (i in 0 until v.childCount) walk(v.getChildAt(i))
            }
        }
        walk(nav)
    }

    private var currentTab = TAB_WX

    private fun switchTab(tab: String) {
        currentTab = tab
        restoreTab = tab
        clockController.onLeave()
        wxPane.visibility = if (tab == TAB_WX) View.VISIBLE else View.GONE
        calPane.visibility = if (tab == TAB_CAL) View.VISIBLE else View.GONE
        timePane.visibility = if (tab == TAB_TIME) View.VISIBLE else View.GONE
        settingsPane.visibility = if (tab == TAB_SETTINGS) View.VISIBLE else View.GONE

        when (tab) {
            TAB_WX -> wxController.onEnter()
            TAB_CAL -> calController.onEnter()
            TAB_TIME -> clockController.onEnter()
        }

        btnTopCity.visibility = if (tab == TAB_WX || tab == TAB_TIME) View.VISIBLE else View.GONE
        btnTopEvent.visibility = if (tab == TAB_CAL) View.VISIBLE else View.GONE

        val titleRes = when (tab) {
            TAB_CAL -> R.string.nav_cal
            TAB_TIME -> R.string.nav_time
            TAB_SETTINGS -> R.string.nav_settings
            else -> R.string.nav_wx
        }
        topTitle.setText(titleRes)
    }

    private fun refreshCurrent() {
        when (currentTab) {
            TAB_WX -> wxController.onEnter()
            TAB_TIME -> clockController.onEnter()
        }
    }

    private var refreshLang: (() -> Unit)? = null

    private fun setupSettings() {
        val zh = settingsPane.findViewById<TextView>(R.id.lang_zh)
        val zhTw = settingsPane.findViewById<TextView>(R.id.lang_zh_tw)
        val en = settingsPane.findViewById<TextView>(R.id.lang_en)
        zh.text = getString(R.string.lang_zh)
        zhTw.text = getString(R.string.lang_zh_tw)
        en.text = getString(R.string.lang_en)
        val paint = { b: TextView, on: Boolean ->
            b.background = getDrawable(if (on) R.drawable.btn_primary else R.drawable.btn_normal)
            b.setTextColor(getColor(if (on) R.color.panel else R.color.muted))
        }
        val refresh = {
            paint(zh, LangPrefs.current == LangPrefs.KEY_ZH)
            paint(zhTw, LangPrefs.current == LangPrefs.KEY_ZH_TW)
            paint(en, LangPrefs.current == LangPrefs.KEY_EN)
        }
        refreshLang = refresh
        refresh()
        val choose = { lang: String ->
            saveLangSync(this@MainActivity, lang)
            LangPrefs.current = lang
            recreate()
        }
        zh.setOnClickListener { choose(LangPrefs.KEY_ZH) }
        zhTw.setOnClickListener { choose(LangPrefs.KEY_ZH_TW) }
        en.setOnClickListener { choose(LangPrefs.KEY_EN) }

        settingsPane.findViewById<View>(R.id.row_backup).setOnClickListener {
            startActivity(Intent(this, BackupActivity::class.java))
        }
        settingsPane.findViewById<View>(R.id.row_sponsor).setOnClickListener {
            startActivity(Intent(this, SponsorActivity::class.java))
        }
        settingsPane.findViewById<View>(R.id.row_privacy).setOnClickListener {
            startActivity(Intent(this, PrivacyCenterActivity::class.java))
        }
        settingsPane.findViewById<View>(R.id.row_about).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }
}
