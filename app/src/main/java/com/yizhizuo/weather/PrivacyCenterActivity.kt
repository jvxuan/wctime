package com.yizhizuo.weather

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class PrivacyCenterActivity : AppCompatActivity() {

    private lateinit var radioOn: ImageView
    private lateinit var radioOff: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy_center)

        findViewById<ImageButton>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<LinearLayout>(R.id.row_policy).setOnClickListener {
            startActivity(Intent(this, PolicyActivity::class.java))
        }

        radioOn = findViewById(R.id.radio_on)
        radioOff = findViewById(R.id.radio_off)

        findViewById<LinearLayout>(R.id.opt_on).setOnClickListener { select(on = true) }
        findViewById<LinearLayout>(R.id.opt_off).setOnClickListener { select(on = false) }

        refresh()
    }

    private fun refresh() {
        lifecycleScope.launch {
            val on = !PrefsStore.analyticsOptedOut(this@PrivacyCenterActivity)
            radioOn.background = getDrawable(if (on) R.drawable.radio_on else R.drawable.radio_off)
            radioOff.background = getDrawable(if (!on) R.drawable.radio_on else R.drawable.radio_off)
        }
    }

    private fun select(on: Boolean) {
        lifecycleScope.launch {
            PrefsStore.setAnalyticsOptedOut(this@PrivacyCenterActivity, !on)
            Toast.makeText(
                this@PrivacyCenterActivity,
                if (on) R.string.analytics_toast_on else R.string.analytics_toast_off,
                Toast.LENGTH_SHORT
            ).show()
            refresh()
        }
    }
}
