package com.example.ytshortsautoscroller

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var btnEnableAccessibility: Button
    private lateinit var tvStatus: TextView
    private lateinit var tvCount: TextView
    private lateinit var tvLog: TextView
    private lateinit var scrollLog: ScrollView
    private lateinit var etFallbackSeconds: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnStart = findViewById(R.id.btnStart)
        btnStop = findViewById(R.id.btnStop)
        btnEnableAccessibility = findViewById(R.id.btnEnableAccessibility)
        tvStatus = findViewById(R.id.tvStatus)
        tvCount = findViewById(R.id.tvCount)
        tvLog = findViewById(R.id.tvLog)
        scrollLog = findViewById(R.id.scrollLog)
        etFallbackSeconds = findViewById(R.id.etFallbackSeconds)

        btnEnableAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(
                this,
                "Enable 'YT Shorts Auto Scroller' in Accessibility settings",
                Toast.LENGTH_LONG
            ).show()
        }

        btnStart.setOnClickListener {
            startAutomation()
        }

        btnStop.setOnClickListener {
            stopAutomation()
        }

        AutomationState.onUpdate = {
            runOnUiThread { refreshUi() }
        }

        if (AutomationState.getLogsText().isEmpty()) {
            AutomationState.log("Ready. First enable Accessibility Service, then tap Start Automation.")
        }
        refreshUi()
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    override fun onDestroy() {
        super.onDestroy()
        AutomationState.onUpdate = null
    }

    private fun startAutomation() {
        if (!AutomationState.isServiceConnected) {
            AutomationState.log("ERROR: Accessibility Service is not enabled yet.")
            Toast.makeText(
                this,
                "Please enable Accessibility Service first!",
                Toast.LENGTH_LONG
            ).show()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            return
        }

        val sec = etFallbackSeconds.text.toString().trim().toLongOrNull()
        AutomationState.fallbackSeconds = if (sec != null && sec >= 5L) sec else 25L
        etFallbackSeconds.setText(AutomationState.fallbackSeconds.toString())

        AutomationState.resetCount()
        AutomationState.isRunning = true
        AutomationState.setStatus("Running")
        AutomationState.log(
            "Automation started (fallback interval: ${AutomationState.fallbackSeconds}s). Opening YouTube Shorts..."
        )
        refreshUi()

        openYouTubeShorts()
    }

    private fun stopAutomation() {
        AutomationState.isRunning = false
        AutomationState.setStatus("Stopped")
        AutomationState.log("Automation stopped.")
        refreshUi()
    }

    private fun openYouTubeShorts() {
        val shortsIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/shorts")).apply {
            setPackage("com.google.android.youtube")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            startActivity(shortsIntent)
        } catch (e: Exception) {
            val launchIntent = packageManager.getLaunchIntentForPackage("com.google.android.youtube")
            if (launchIntent != null) {
                startActivity(launchIntent)
                AutomationState.log("Opened YouTube app. Navigate to the Shorts tab manually.")
            } else {
                AutomationState.log("ERROR: YouTube app not found on this device.")
                Toast.makeText(this, "YouTube app not installed", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun refreshUi() {
        tvStatus.text = AutomationState.statusText
        tvCount.text = AutomationState.swipedCount.toString()
        tvLog.text = AutomationState.getLogsText()
        scrollLog.post { scrollLog.fullScroll(ScrollView.FOCUS_DOWN) }

        btnStart.isEnabled = !AutomationState.isRunning
        btnStop.isEnabled = AutomationState.isRunning
    }
}
