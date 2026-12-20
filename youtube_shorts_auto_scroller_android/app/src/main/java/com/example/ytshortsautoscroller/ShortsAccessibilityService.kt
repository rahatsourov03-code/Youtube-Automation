package com.example.ytshortsautoscroller

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ShortsAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastSwipeTimeMs: Long = 0L
    private var lastProgressFraction: Float = -1f
    private var lastProgressDetectedMs: Long = 0L
    private var currentShortStartedMs: Long = 0L
    private var isInYouTube: Boolean = false

    private val tickRunnable = object : Runnable {
        override fun run() {
            if (AutomationState.isRunning && isInYouTube) {
                checkAndAutoSwipe()
            }
            handler.postDelayed(this, 600L)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        AutomationState.isServiceConnected = true
        AutomationState.log("Accessibility Service connected.")
        handler.post(tickRunnable)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        isInYouTube = (pkg == "com.google.android.youtube")

        if (!AutomationState.isRunning || !isInYouTube) return

        if (currentShortStartedMs == 0L) {
            currentShortStartedMs = System.currentTimeMillis()
        }

        val root = rootInActiveWindow ?: return
        val progress = findPlaybackProgressFraction(root)
        if (progress != null) {
            handleProgressReading(progress)
        }
    }

    override fun onInterrupt() {
        AutomationState.log("Accessibility Service interrupted.")
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(tickRunnable)
        AutomationState.isServiceConnected = false
        AutomationState.isRunning = false
        AutomationState.setStatus("Service Stopped")
        AutomationState.log("Accessibility Service disconnected.")
    }

    private fun checkAndAutoSwipe() {
        val now = System.currentTimeMillis()
        val cooldownMs = 2500L
        if (now - lastSwipeTimeMs < cooldownMs) return

        if (currentShortStartedMs == 0L) {
            currentShortStartedMs = now
        }

        val root = rootInActiveWindow
        if (root != null) {
            val progress = findPlaybackProgressFraction(root)
            if (progress != null) {
                handleProgressReading(progress)
                return
            }
        }

        // Fallback: if YouTube does not expose playback progress on this screen/version,
        // wait for the user-configured interval before swiping.
        val noProgressForMs = now - lastProgressDetectedMs
        val elapsedOnShortMs = now - currentShortStartedMs
        val fallbackMs = (AutomationState.fallbackSeconds.coerceAtLeast(5L)) * 1000L

        if (noProgressForMs > 4000L && elapsedOnShortMs >= fallbackMs) {
            performSwipeUp("Fallback interval (${AutomationState.fallbackSeconds}s)")
        }
    }

    private fun handleProgressReading(progress: Float) {
        val now = System.currentTimeMillis()
        lastProgressDetectedMs = now
        val cooldownMs = 2500L

        if (now - lastSwipeTimeMs >= cooldownMs) {
            val nearEnd = progress >= 0.96f
            val loopedBack = (lastProgressFraction >= 0.85f && progress <= 0.15f)

            if (nearEnd) {
                performSwipeUp("Progress reached ${(progress * 100).toInt()}%")
                return
            } else if (loopedBack) {
                performSwipeUp("Loop wrap detected")
                return
            }
        }

        lastProgressFraction = progress
    }

    private fun findPlaybackProgressFraction(node: AccessibilityNodeInfo?): Float? {
        if (node == null) return null

        val className = node.className?.toString() ?: ""
        val range = node.rangeInfo
        if (range != null && range.max > range.min) {
            val isSeek = className.contains("SeekBar", ignoreCase = true) ||
                className.contains("ProgressBar", ignoreCase = true)
            if (isSeek) {
                val frac = (range.current - range.min) / (range.max - range.min)
                if (frac in 0f..1f) return frac
            }
        }

        for (i in 0 until node.childCount) {
            val found = findPlaybackProgressFraction(node.getChild(i))
            if (found != null) return found
        }
        return null
    }

    private fun performSwipeUp(reason: String) {
        val dm = resources.displayMetrics
        val startX = dm.widthPixels * 0.5f
        val startY = dm.heightPixels * 0.78f
        val endY = dm.heightPixels * 0.22f

        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(startX, endY)
        }

        val stroke = GestureDescription.StrokeDescription(path, 0L, 280L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()

        val dispatched = dispatchGesture(gesture, null, null)
        if (dispatched) {
            val now = System.currentTimeMillis()
            lastSwipeTimeMs = now
            currentShortStartedMs = now
            lastProgressFraction = -1f
            AutomationState.incrementCount()
            AutomationState.setStatus("Running")
            AutomationState.log("Swiped to next Short ($reason). Total: ${AutomationState.swipedCount}")
        } else {
            AutomationState.log("Failed to dispatch swipe gesture.")
        }
    }
}
