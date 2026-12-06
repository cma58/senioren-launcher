package com.seniorenlauncher.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.seniorenlauncher.util.Tidy
import java.util.concurrent.ConcurrentHashMap

/**
 * "Tidy up" helper: notes which app is in front (only the app, never what is on the screen; the
 * service can't read window content), so [Tidy] knows which apps are open and can press Home
 * before closing the app the senior left open.
 */
class TidyAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile var instance: TidyAccessibilityService? = null
            private set
        /** The app in front right now (a launchable app; keyboards, the notification shade etc. are ignored). */
        @Volatile var foreground: String? = null
            private set
    }

    private val launchable = ConcurrentHashMap<String, Boolean>()

    override fun onServiceConnected() {
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == foreground || !isApp(pkg)) return
        foreground = pkg
        if (pkg != packageName) Tidy.recordOpened(this, pkg)
    }

    /** Only real apps count (a launcher icon or a home screen), not the keyboard or system overlays. */
    private fun isApp(pkg: String): Boolean = launchable.getOrPut(pkg) {
        pkg == packageName || try {
            packageManager.getLaunchIntentForPackage(pkg) != null ||
                packageManager.queryIntentActivities(
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setPackage(pkg), 0
                ).isNotEmpty()
        } catch (_: Exception) { false }
    }

    fun goHome() = performGlobalAction(GLOBAL_ACTION_HOME)

    override fun onInterrupt() {}

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        return super.onUnbind(intent)
    }
}
