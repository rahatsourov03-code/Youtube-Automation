package com.example.ytshortsautoscroller

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AutomationState {
    @Volatile
    var isRunning: Boolean = false

    @Volatile
    var isServiceConnected: Boolean = false

    @Volatile
    var swipedCount: Int = 0

    @Volatile
    var fallbackSeconds: Long = 25L

    @Volatile
    var statusText: String = "Idle"

    private val logs = mutableListOf<String>()

    var onUpdate: (() -> Unit)? = null

    fun setStatus(text: String) {
        statusText = text
        onUpdate?.invoke()
    }

    fun incrementCount() {
        swipedCount += 1
        onUpdate?.invoke()
    }

    fun resetCount() {
        swipedCount = 0
        onUpdate?.invoke()
    }

    fun log(message: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        synchronized(logs) {
            logs.add("[$ts] $message")
            if (logs.size > 150) {
                logs.removeAt(0)
            }
        }
        onUpdate?.invoke()
    }

    fun getLogsText(): String {
        synchronized(logs) {
            return logs.joinToString("\n")
        }
    }
}
