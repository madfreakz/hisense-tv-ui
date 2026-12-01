package com.livingroom.tvlauncher.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import com.livingroom.tvlauncher.MainActivity

/**
 * Non-destructively redirects the stock Google TV Home launcher to [MainActivity]
 * whenever Home or Back-exit brings the stock launcher foreground, keeping stock
 * Google TV system packages enabled.
 */
class HomeRedirectAccessibilityService : AccessibilityService() {

    private var lastRedirectElapsedMs: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in STOCK_LAUNCHER_PACKAGES) return

        val cls = event.className?.toString().orEmpty()
        if (IGNORED_WINDOW_TOKENS.any { token -> cls.contains(token, ignoreCase = true) }) {
            return
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastRedirectElapsedMs < REDIRECT_DEBOUNCE_MS) return
        lastRedirectElapsedMs = now

        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
        }
        runCatching { startActivity(intent) }
    }

    override fun onInterrupt() = Unit

    private companion object {
        val STOCK_LAUNCHER_PACKAGES = setOf(
            "com.google.android.apps.tv.launcherx",
            "com.google.android.tvlauncher"
        )
        val IGNORED_WINDOW_TOKENS = listOf("Dialog", "Toast", "Popup", "Menu")
        const val REDIRECT_DEBOUNCE_MS = 250L
    }
}
