package com.yizhizuo.weather

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

/** 城市管理弹窗：天气 / 时钟两份列表共用；添加、删除、重命名、上下排序、点选当前。 */
class CityManagerDialog(
    private val activity: MainActivity,
    private val scope: String,
    private val onChanged: () -> Unit
) {
    private val ctx: Context = activity
    private var cities: MutableList<String> = mutableListOf()
    private var active: String = ""

    fun show() {
        val dialog = Dialog(activity)
        dialog.setContentView(R.layout.dialog_city)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val lp = attributes
            lp.width = android.view.WindowManager.LayoutParams.MATCH_PARENT
            lp.height = android.view.WindowManager.LayoutParams.WRAP_CONTENT
            lp.horizontalMargin = 0f
            lp.gravity = Gravity.BOTTOM
            attributes = lp
        }
        dialog.findViewById<TextView>(R.id.city_modal_title).text =
            ctx.getString(if (scope == "clock") R.string.city_clock else R.string.city_wx)
        dialog.findViewById<Button>(R.id.btn_add_city).apply {
            text = ctx.getString(R.string.add)
            setBackgroundDrawable(ctx.getDrawable(R.drawable.btn_primary))
            setTextColor(ctx.getColor(R.color.panel))
        }
        dialog.findViewById<Button>(R.id.btn_city_done).apply {
            text = ctx.getString(R.string.done)
            setBackgroundDrawable(ctx.getDrawable(R.drawable.btn_normal))
            setTextColor(ctx.getColor(R.color.text))
        }
        dialog.findViewById<ImageButton>(R.id.btn_city_close).setOnClickListener { dialog.dismiss() }
        dialog.findViewById<Button>(R.id.btn_city_done).setOnClickListener { dialog.dismiss() }

        activity.lifecycleScope.launch {
            val pair = if (scope == "clock") PrefsStore.loadClockCities(ctx) else PrefsStore.loadWxCities(ctx)
            cities = pair.first.toMutableList()
            active = pair.second
            render(dialog)
        }

        val pickerLauncher = { openPicker(dialog) }
        dialog.findViewById<View>(R.id.in_city).setOnClickListener { pickerLauncher() }
        dialog.findViewById<Button>(R.id.btn_add_city).setOnClickListener { pickerLauncher() }

        run {
            val handle = dialog.findViewById<View>(R.id.dialog_handle)
            SheetDrag.attach(handle, handle.parent as View) { dialog.dismiss() }
        }
        dialog.show()
    }

    private fun openPicker(main: Dialog) {
        val picker = Dialog(activity)
        picker.setContentView(R.layout.dialog_city_picker)
        picker.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val lp = attributes
            lp.width = android.view.WindowManager.LayoutParams.MATCH_PARENT
            lp.height = android.view.WindowManager.LayoutParams.WRAP_CONTENT
            lp.horizontalMargin = 0f
            lp.gravity = Gravity.BOTTOM
            attributes = lp
        }
        val lang = effLang()
        val baseTitle = ctx.getString(if (scope == "clock") R.string.city_clock else R.string.city_wx)
        val back = picker.findViewById<ImageButton>(R.id.picker_back)
        val title = picker.findViewById<TextView>(R.id.picker_title)
        val list = picker.findViewById<LinearLayout>(R.id.picker_list)

        var showRegions: () -> Unit = {}
        var showCities: (String) -> Unit = {}

        fun renderRegions() {
            back.setOnClickListener { picker.dismiss() }
            title.text = baseTitle
            list.removeAllViews()
            CityCatalog.regions(lang).forEach { (regionKey, regionName) ->
                val row = pickerRow(regionName, "›")
                row.setOnClickListener { showCities(regionKey) }
                list.addView(row)
            }
        }

        fun renderCities(regionKey: String) {
            val regionName = CityCatalog.regions(lang).firstOrNull { it.first == regionKey }?.second.orEmpty()
            back.setOnClickListener { showRegions() }
            title.text = regionName
            list.removeAllViews()
            CityCatalog.citiesOf(regionKey).forEach { entry ->
                val added = entryAdded(entry)
                val row = pickerRow(CityCatalog.displayName(entry, lang), null)
                row.setTextColor(ctx.getColor(if (added) R.color.dimmer else R.color.text))
                if (!added) row.setOnClickListener {
                    if (entryAdded(entry)) return@setOnClickListener
                    cities.add(CityCatalog.displayName(entry, lang))
                    picker.dismiss()
                    persist(); render(main)
                }
                list.addView(row)
            }
        }

        showRegions = { renderRegions() }
        showCities = { renderCities(it) }
        renderRegions()
        picker.show()
    }

    /** 选择器行：主文字 + 可选尾部箭头。 */
    private fun pickerRow(text: String, trailing: String?): TextView = TextView(ctx).apply {
        val sb = StringBuilder(text)
        if (trailing != null) sb.append("   ").append(trailing)
        setText(sb.toString())
        textSize = 14f
        gravity = Gravity.CENTER_VERTICAL
        background = ctx.getDrawable(R.drawable.cm_item_bg)
        setPadding(dp(12), dp(10), dp(12), dp(10))
        setTextColor(ctx.getColor(R.color.text))
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(5) }
    }

    private fun entryAdded(entry: CityCatalog.CityEntry): Boolean =
        cities.any { CityCatalog.byAlias(it)?.id == entry.id }

    private fun effLang(): String = when (LangPrefs.current) {
        LangPrefs.KEY_SYSTEM -> LangPrefs.defaultBySystem()
        else -> LangPrefs.current
    }

    private fun render(dialog: Dialog) {
        val box = dialog.findViewById<LinearLayout>(R.id.city_list)
        box.removeAllViews()
        if (cities.isEmpty()) {
            box.addView(TextView(ctx).apply {
                text = ctx.getString(R.string.city_empty)
                setTextColor(ctx.getColor(R.color.muted))
                gravity = Gravity.CENTER
                setPadding(0, 40, 0, 40)
            })
            return
        }
        cities.forEachIndexed { i, name ->
            val row = android.view.LayoutInflater.from(ctx).inflate(R.layout.cm_item, box, false)
            val nameTv = row.findViewById<TextView>(R.id.cm_name)
            nameTv.text = CityCatalog.localize(name, effLang())
            nameTv.setOnClickListener {
                active = name
                persist(); render(dialog)
            }
            val up = row.findViewById<ImageButton>(R.id.cm_up)
            val down = row.findViewById<ImageButton>(R.id.cm_down)
            val rename = row.findViewById<ImageButton>(R.id.cm_rename)
            val del = row.findViewById<ImageButton>(R.id.cm_del)
            up.setOnClickListener { move(i, -1, dialog) }
            down.setOnClickListener { move(i, 1, dialog) }
            rename.setOnClickListener { rename(i, dialog) }
            del.setOnClickListener { remove(i, dialog) }
            up.isEnabled = i > 0
            up.alpha = if (i > 0) 1f else 0.35f
            down.isEnabled = i < cities.size - 1
            down.alpha = if (i < cities.size - 1) 1f else 0.35f
            box.addView(row)
        }
    }

    private fun divider(): View = View(ctx).apply {
        val w = (0.5f * ctx.resources.displayMetrics.density).toInt()
        layoutParams = LinearLayout.LayoutParams(w, dp(12)).apply {
            marginStart = dp(5)
            marginEnd = dp(5)
        }
        setBackgroundColor(0xffffffff.toInt())
    }

    private fun iconBtn(res: Int, enabled: Boolean, tint: Int? = null, startMargin: Int = 0, onClick: () -> Unit): ImageButton {
        return ImageButton(ctx).apply {
            setImageResource(res)
            background = ctx.getDrawable(android.R.color.transparent)
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.35f
            tint?.let { imageTintList = android.content.res.ColorStateList.valueOf(ctx.getColor(it)) }
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(dp(24), dp(24)).apply {
                marginStart = dp(startMargin)
            }
        }
    }

    private fun move(i: Int, dir: Int, dialog: Dialog) {
        val j = i + dir
        if (j < 0 || j >= cities.size) return
        val t = cities[i]; cities[i] = cities[j]; cities[j] = t
        persist(); render(dialog)
        val box = dialog.findViewById<LinearLayout>(R.id.city_list)
        val row = box?.getChildAt(j)
        if (row != null) {
            val hl = ctx.getDrawable(R.drawable.cm_item_highlight)?.constantState?.newDrawable()
            val bg = ctx.getDrawable(R.drawable.cm_item_bg)?.constantState?.newDrawable()
            if (hl != null && bg != null) {
                val td = android.graphics.drawable.TransitionDrawable(arrayOf(hl, bg))
                row.background = td
                td.startTransition(1000)
                row.postDelayed({ row.setBackgroundResource(R.drawable.cm_item_bg) }, 1000)
            } else {
                row.setBackgroundResource(R.drawable.cm_item_bg)
            }
        }
    }

    private fun remove(i: Int, dialog: Dialog) {
        cities.removeAt(i)
        persist(); render(dialog)
        Toast.makeText(ctx, R.string.cleared, Toast.LENGTH_SHORT).show()
    }

    private fun rename(i: Int, dialog: Dialog) {
        val dlg = Dialog(activity)
        dlg.setContentView(R.layout.dialog_modal)
        dlg.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(android.view.WindowManager.LayoutParams.MATCH_PARENT,
                android.view.WindowManager.LayoutParams.WRAP_CONTENT)
            attributes.horizontalMargin = 0.08f
        }
        val title = dlg.findViewById<TextView>(R.id.modal_title)
        val input = dlg.findViewById<EditText>(R.id.modal_input)
        val cancel = dlg.findViewById<Button>(R.id.modal_cancel)
        val ok = dlg.findViewById<Button>(R.id.modal_ok)
        title.setText(R.string.rename_title)
        input.setHint(R.string.city_rename_ph)
        input.setText(cities[i])
        input.setSelection(cities[i].length)
        cancel.setOnClickListener { dlg.dismiss() }
        ok.setOnClickListener {
            val v = input.text.toString().trim()
            if (v.isEmpty()) { Toast.makeText(ctx, R.string.name_empty, Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            if (cities.contains(v)) { Toast.makeText(ctx, R.string.city_dup, Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            cities[i] = v
            persist(); render(dialog)
            Toast.makeText(ctx, R.string.renamed, Toast.LENGTH_SHORT).show()
            dlg.dismiss()
        }
        run {
            val handle = dlg.findViewById<View>(R.id.dialog_handle)
            SheetDrag.attach(handle, handle.parent as View) { dlg.dismiss() }
        }
        dlg.show()
    }

    private fun persist() {
        activity.lifecycleScope.launch {
            if (active !in cities) active = cities.firstOrNull().orEmpty()
            if (scope == "clock") PrefsStore.saveClockCities(ctx, cities, active)
            else PrefsStore.saveWxCities(ctx, cities, active)
            // 保存落盘后再回调刷新，避免下一屏读到写入前的旧顺序
            onChanged()
        }
    }

    private fun dp(v: Int): Int = (v * ctx.resources.displayMetrics.density).toInt()
}
