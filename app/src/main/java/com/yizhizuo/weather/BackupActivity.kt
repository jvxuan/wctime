package com.yizhizuo.weather

import android.content.ContentValues
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupActivity : AppCompatActivity() {

    private lateinit var repository: EventRepository

    private val importPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri ?: return@registerForActivityResult
        lifecycleScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val text = contentResolver.openInputStream(uri)?.bufferedReader()
                        .use { it?.readText() } ?: return@withContext false
                    val data = JSONObject(text)
                    val settings = data.optJSONObject("settings")
                    val eventsArr = settings?.optJSONArray("events")
                    val events = mutableListOf<EventEntity>()
                    if (eventsArr != null) {
                        for (i in 0 until eventsArr.length()) {
                            val e = eventsArr.getJSONObject(i)
                            events.add(
                                EventEntity(
                                    id = e.optString("id"),
                                    title = e.optString("title"),
                                    note = e.optString("note"),
                                    year = e.optInt("year"),
                                    month = e.optInt("month"),
                                    day = e.optInt("day"),
                                    repeat = e.optBoolean("repeat"),
                                    calType = e.optString("calType", "solar")
                                )
                            )
                        }
                    }
                    repository.replaceAll(events)
                    settings?.let { s ->
                        val wx = s.optJSONArray("wxCities")
                        val clock = s.optJSONArray("clockCities")
                        lifecycleScope.launch {
                            PrefsStore.saveLang(this@BackupActivity, s.optString("lang", LangPrefs.current))
                            if (wx != null) {
                                val list = JSONArray(wx).let { arr ->
                                    (0 until arr.length()).map { arr.getString(it) }
                                }
                                PrefsStore.saveWxCities(this@BackupActivity, list, s.optString("wxActiveCity", list.firstOrNull() ?: ""))
                            }
                            if (clock != null) {
                                val list = JSONArray(clock).let { arr ->
                                    (0 until arr.length()).map { arr.getString(it) }
                                }
                                PrefsStore.saveClockCities(this@BackupActivity, list, s.optString("clockActiveCity", list.firstOrNull() ?: ""))
                            }
                        }
                    }
                    true
                }.getOrDefault(false)
            }
            Toast.makeText(
                this@BackupActivity,
                if (ok) R.string.imported else R.string.bad_file,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_backup)
        repository = EventRepository(AppDb.get(this).eventDao())

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<Button>(R.id.btn_export).apply {
            text = getString(R.string.export_btn)
            setBackgroundDrawable(getDrawable(R.drawable.btn_primary))
            setTextColor(getColor(R.color.panel))
            setOnClickListener { exportBackup() }
        }
        findViewById<Button>(R.id.btn_import).apply {
            text = getString(R.string.import_btn)
            setBackgroundDrawable(getDrawable(R.drawable.btn_primary))
            setTextColor(getColor(R.color.panel))
            setOnClickListener { importPicker.launch(arrayOf("application/json", "application/octet-stream", "text/*")) }
        }
    }

    private fun exportBackup() {
        lifecycleScope.launch {
            val success = withContext(Dispatchers.IO) {
                runCatching {
                    val events = repository.getAll()
                    val eventsArr = JSONArray()
                    events.forEach { e ->
                        eventsArr.put(JSONObject().apply {
                            put("id", e.id); put("title", e.title); put("note", e.note)
                            put("year", e.year); put("month", e.month); put("day", e.day)
                            put("repeat", e.repeat); put("calType", e.calType)
                        })
                    }
                    val (wx, wxActive) = PrefsStore.loadWxCities(this@BackupActivity)
                    val (clock, clockActive) = PrefsStore.loadClockCities(this@BackupActivity)
                    val settings = JSONObject().apply {
                        put("lang", LangPrefs.current)
                        put("wxCities", JSONArray(wx))
                        put("wxActiveCity", wxActive)
                        put("clockCities", JSONArray(clock))
                        put("clockActiveCity", clockActive)
                        put("events", eventsArr)
                    }
                    val root = JSONObject().apply {
                        put("app", "weather-calendar")
                        put("exported_at", System.currentTimeMillis())
                        put("settings", settings)
                        put("records", JSONObject())
                    }
                    val name = "weather-calendar-" +
                        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) + ".json"
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, name)
                        put(MediaStore.Downloads.MIME_TYPE, "application/json")
                    }
                    val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: return@runCatching false
                    contentResolver.openOutputStream(uri)?.use {
                        it.write(root.toString(2).toByteArray())
                    }
                    true
                }.getOrDefault(false)
            }
            Toast.makeText(
                this@BackupActivity,
                if (success) R.string.saved else R.string.bad_file,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
