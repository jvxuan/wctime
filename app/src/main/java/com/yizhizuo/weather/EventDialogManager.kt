package com.yizhizuo.weather

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Calendar

/** 日期标注：列表弹窗 + 新增/编辑弹窗。 */
class EventDialogManager(
    private val activity: MainActivity,
    private val repository: EventRepository
) {
    private val ctx: Context = activity

    fun openList() {
        val dialog = Dialog(activity)
        dialog.setContentView(R.layout.dialog_event_list)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val lp = attributes
            lp.width = android.view.WindowManager.LayoutParams.MATCH_PARENT
            lp.height = android.view.WindowManager.LayoutParams.WRAP_CONTENT
            lp.horizontalMargin = 0f
            lp.gravity = Gravity.BOTTOM
            attributes = lp
        }
        dialog.findViewById<TextView>(R.id.event_title).text = ctx.getString(R.string.event_manage)
        dialog.findViewById<Button>(R.id.btn_event_add).apply {
            text = ctx.getString(R.string.ev_add)
            setBackgroundDrawable(ctx.getDrawable(R.drawable.btn_primary))
            setTextColor(ctx.getColor(R.color.panel))
        }
        dialog.findViewById<ImageButton>(R.id.btn_event_close).setOnClickListener { dialog.dismiss() }

        val listBox = dialog.findViewById<LinearLayout>(R.id.event_list)
        activity.lifecycleScope.launch {
            repository.observeAll().collect { events ->
                if (!dialog.isShowing) return@collect
                renderList(listBox, events, dialog)
            }
        }

        dialog.findViewById<Button>(R.id.btn_event_add).setOnClickListener {
            dialog.dismiss()
            openEdit(null)
        }
        run {
            val handle = dialog.findViewById<View>(R.id.dialog_handle)
            SheetDrag.attach(handle, handle.parent as View) { dialog.dismiss() }
        }
        dialog.show()
    }

    private fun renderList(box: LinearLayout, events: List<EventEntity>, parent: Dialog) {
        box.removeAllViews()
        if (events.isEmpty()) {
            box.addView(TextView(ctx).apply {
                text = ctx.getString(R.string.ev_empty)
                setTextColor(ctx.getColor(R.color.muted))
                gravity = Gravity.CENTER
                setPadding(0, 40, 0, 40)
            })
            return
        }
        events.forEach { e ->
            val row = android.view.LayoutInflater.from(ctx).inflate(R.layout.event_item, box, false)
            val titleTv = row.findViewById<TextView>(R.id.ev_title)
            titleTv.text = e.title

            val date = if (e.repeat) "%02d/%02d".format(e.month, e.day)
            else "%04d/%02d/%02d".format(e.year, e.month, e.day)
            val type = ctx.getString(
                if (e.calType == "lunar") R.string.ev_lunar else R.string.ev_solar
            )
            val meta = buildString {
                append(type).append(" · ").append(date)
                if (e.repeat) append(" · ").append(ctx.getString(R.string.ev_repeat_short))
            }
            row.findViewById<TextView>(R.id.ev_meta).text = meta

            val noteTv = row.findViewById<TextView>(R.id.ev_note)
            if (e.note.isNotBlank()) {
                noteTv.text = e.note
                noteTv.visibility = View.VISIBLE
            } else {
                noteTv.visibility = View.GONE
            }

            row.findViewById<ImageButton>(R.id.ev_edit).setOnClickListener { openEdit(e) }
            row.findViewById<ImageButton>(R.id.ev_del).setOnClickListener {
                activity.lifecycleScope.launch {
                    repository.deleteById(e.id)
                    Toast.makeText(ctx, R.string.ev_deleted, Toast.LENGTH_SHORT).show()
                }
            }
            box.addView(row)
        }
    }

    private fun openEdit(existing: EventEntity?) {
        val dialog = Dialog(activity)
        dialog.setContentView(R.layout.dialog_event_edit)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val lp = attributes
            lp.width = android.view.WindowManager.LayoutParams.MATCH_PARENT
            lp.height = android.view.WindowManager.LayoutParams.WRAP_CONTENT
            lp.horizontalMargin = 0f
            lp.gravity = Gravity.BOTTOM
            attributes = lp
        }

        val titleEt = dialog.findViewById<EditText>(R.id.ev_title)
        val noteEt = dialog.findViewById<EditText>(R.id.ev_note)
        val yEt = dialog.findViewById<EditText>(R.id.ev_y)
        val mEt = dialog.findViewById<EditText>(R.id.ev_m)
        val dEt = dialog.findViewById<EditText>(R.id.ev_d)
        val repeatSwitch = dialog.findViewById<FrameLayout>(R.id.repeat_switch)
        val repeatTrack = dialog.findViewById<View>(R.id.repeat_track)
        val repeatThumb = dialog.findViewById<View>(R.id.repeat_thumb)
        val solarBtn = dialog.findViewById<Button>(R.id.ev_type_solar)
        val lunarBtn = dialog.findViewById<Button>(R.id.ev_type_lunar)

        var repeat = existing?.repeat ?: true
        fun renderRepeat() {
            repeatTrack.setBackgroundResource(if (repeat) R.drawable.pin_track_on else R.drawable.pin_track_off)
            val travelPx = (16 * ctx.resources.displayMetrics.density).toInt()
            repeatThumb.animate().translationX(if (repeat) travelPx.toFloat() else 0f).setDuration(150).start()
        }
        repeatSwitch.setOnClickListener { repeat = !repeat; renderRepeat() }
        renderRepeat()

        dialog.findViewById<TextView>(R.id.ev_edit_title).text =
            ctx.getString(if (existing == null) R.string.ev_add else R.string.ev_edit)
        dialog.findViewById<TextView>(R.id.ev_lbl_title).text = ctx.getString(R.string.ev_title)
        dialog.findViewById<TextView>(R.id.ev_lbl_note).text = ctx.getString(R.string.ev_note)
        dialog.findViewById<TextView>(R.id.ev_lbl_type).text = ctx.getString(R.string.ev_type)
        dialog.findViewById<TextView>(R.id.ev_lbl_date).text = ctx.getString(R.string.ev_date)
        solarBtn.text = ctx.getString(R.string.ev_solar)
        lunarBtn.text = ctx.getString(R.string.ev_lunar)
        dialog.findViewById<Button>(R.id.btn_ev_cancel).apply {
            text = ctx.getString(R.string.cancel)
            setBackgroundDrawable(ctx.getDrawable(R.drawable.btn_normal))
            setTextColor(ctx.getColor(R.color.text))
        }
        dialog.findViewById<Button>(R.id.btn_ev_ok).apply {
            text = ctx.getString(R.string.ok)
            setBackgroundDrawable(ctx.getDrawable(R.drawable.btn_primary))
            setTextColor(ctx.getColor(R.color.panel))
        }

        var calType = existing?.calType ?: "solar"
        fun paintType() {
            val active = { b: Button, on: Boolean ->
                b.background = ctx.getDrawable(if (on) R.drawable.btn_primary else R.drawable.btn_normal)
                b.setTextColor(ctx.getColor(if (on) R.color.panel else R.color.text))
            }
            active(solarBtn, calType == "solar")
            active(lunarBtn, calType == "lunar")
        }
        solarBtn.setOnClickListener { calType = "solar"; paintType() }
        lunarBtn.setOnClickListener { calType = "lunar"; paintType() }
        paintType()

        if (existing != null) {
            titleEt.setText(existing.title)
            noteEt.setText(existing.note)
            yEt.setText(existing.year.toString())
            mEt.setText("%02d".format(existing.month))
            dEt.setText("%02d".format(existing.day))
        }

        dialog.findViewById<ImageButton>(R.id.btn_ev_close).setOnClickListener { dialog.dismiss() }
        dialog.findViewById<Button>(R.id.btn_ev_cancel).setOnClickListener { dialog.dismiss() }

        dialog.findViewById<Button>(R.id.btn_ev_ok).setOnClickListener {
            val title = titleEt.text.toString().trim()
            val note = noteEt.text.toString().trim()
            val yRaw = yEt.text.toString().trim()
            val m = mEt.text.toString().trim().toIntOrNull()
            val d = dEt.text.toString().trim().toIntOrNull()

            fun invalid() = Toast.makeText(ctx, R.string.ev_date_invalid, Toast.LENGTH_SHORT).show()

            if (title.isEmpty()) {
                Toast.makeText(ctx, R.string.ev_title_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (m == null || m !in 1..12 || d == null) {
                invalid(); return@setOnClickListener
            }

            var year: Int
            if (repeat) {
                // 每年重复：年可留空；填了则需在 1900–2100
                year = if (yRaw.isEmpty()) 0 else yRaw.toIntOrNull()?.takeIf { it in 1900..2100 } ?: run {
                    invalid(); return@setOnClickListener
                }
                val maxDay = if (calType == "lunar") 30 else 31
                if (d !in 1..maxDay) { invalid(); return@setOnClickListener }
            } else {
                year = yRaw.toIntOrNull() ?: run { invalid(); return@setOnClickListener }
                if (year !in 1900..2100) { invalid(); return@setOnClickListener }
                val maxDay = Calendar.getInstance().apply { set(year, m - 1, 1) }
                    .getActualMaximum(Calendar.DAY_OF_MONTH)
                if (d !in 1..maxDay) { invalid(); return@setOnClickListener }
            }

            var month = m
            var day = d
            if (calType == "lunar") {
                val refYear = if (year > 0) year else Calendar.getInstance().get(Calendar.YEAR)
                val ln = Lunar.solar2lunar(refYear, m, d)
                month = ln.lMonth
                day = ln.lDay
            }
            val event = EventEntity(
                id = existing?.id ?: EventRepository.newId(),
                title = title, note = note, year = year, month = month, day = day,
                repeat = repeat, calType = calType
            )
            activity.lifecycleScope.launch {
                repository.upsert(event)
                Toast.makeText(ctx, R.string.ev_saved, Toast.LENGTH_SHORT).show()
            }
            dialog.dismiss()
        }
        run {
            val handle = dialog.findViewById<View>(R.id.dialog_handle)
            SheetDrag.attach(handle, handle.parent as View) { dialog.dismiss() }
        }
        dialog.show()
    }

    private fun evMeta(e: EventEntity): String {
        val base = if (e.repeat) "%02d/%02d".format(e.month, e.day)
        else "%04d/%02d/%02d".format(e.year, e.month, e.day)
        val tag = if (e.calType == "lunar") ctx.getString(R.string.ev_lunar) else ctx.getString(R.string.ev_solar)
        return "$tag · $base"
    }
}
