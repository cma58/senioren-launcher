package com.seniorenlauncher.util

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.provider.Telephony
import android.telecom.TelecomManager
import android.util.Log
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.data.telegram.TgCallManager
import com.seniorenlauncher.data.telegram.TgCallPhase
import com.seniorenlauncher.service.NotificationListener
import com.seniorenlauncher.service.SOSService
import com.seniorenlauncher.service.SosStatus
import com.seniorenlauncher.service.TidyAccessibilityService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.pow

/**
 * "Tidy up when the screen is off": after the screen has been off for [IDLE_MS], the launcher goes
 * back to its home screen and apps the senior is no longer using are closed.
 *
 * Who decides what stays open:
 * 1. Fixed rules, always: our own app, home screens, the keyboard, the phone and SMS apps, anything
 *    playing sound or showing an ongoing notification (navigation, music, a call), apps the helper
 *    pinned, and the most-used apps.
 * 2. Gemini Nano on the phone, when the phone has it ([TidyAi]): it may keep more of the remaining apps.
 *    Android only lets Nano run while our app is in front, so it decides ahead of time and we use
 *    its last answer here.
 *
 * Closing needs the accessibility service ([TidyAccessibilityService]): it knows which app is open
 * and can press Home. Closed apps are stopped with killBackgroundProcesses; Android doesn't let a
 * normal app remove other apps' cards from Recents, but those apps restart fresh-ish from there.
 */
object Tidy {
    private const val TAG = "Tidy"
    const val IDLE_MS = 10 * 60_000L
    private const val PREFS = "tidy"
    private const val KEY_USAGE = "usage"          // {pkg: [lastUsedMs, score, closedAtMs]}
    private const val KEY_AI_KEEP = "ai_keep"      // comma-separated packages
    private const val KEY_AI_AT = "ai_at"          // wall-clock ms of the last Nano answer
    private const val AI_VALID_MS = 12 * 3600_000L
    private const val HALF_LIFE_MS = 7 * 24 * 3600_000.0
    private const val MOST_USED = 3
    private const val MIN_SCORE_FOR_MOST_USED = 3.0
    private const val OPEN_WINDOW_MS = 3 * 24 * 3600_000L

    /** Launcher screens that must not be left by tidying (SOS in progress, a ringing call). */
    val KEEP_ROUTES = setOf("home", "sos", "incoming_call")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _goHome = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    /** The launcher's own screens go back to Home when this fires (collected in AppNavigation). */
    val goHome: SharedFlow<Unit> = _goHome

    @Volatile private var registered = false

    // ---- screen off / on --------------------------------------------------------------------

    fun init(app: Context) {
        if (registered) return
        registered = true
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        ContextCompat.registerReceiver(app, object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                when (i.action) {
                    Intent.ACTION_SCREEN_OFF -> schedule(c)
                    Intent.ACTION_SCREEN_ON -> cancel(c)
                }
            }
        }, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun alarmIntent(c: Context) = PendingIntent.getBroadcast(
        c, 4711, Intent(c, TidyReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun schedule(c: Context) {
        try {
            c.getSystemService(AlarmManager::class.java)?.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP, SystemClock.elapsedRealtime() + IDLE_MS, alarmIntent(c)
            )
        } catch (e: Exception) { Log.w(TAG, "schedule", e) }
    }

    private fun cancel(c: Context) {
        try { c.getSystemService(AlarmManager::class.java)?.cancel(alarmIntent(c)) } catch (_: Exception) {}
    }

    // ---- the tidy run -----------------------------------------------------------------------

    /** Screen has been off for a while: tidy up (unless the screen came back on, or something is going on). */
    fun run(ctx: Context, done: () -> Unit = {}) {
        val c = ctx.applicationContext
        scope.launch {
            try {
                val settings = LauncherApp.instance.settingsRepository.settingsFlow.first()
                if (!settings.tidyOnScreenOff) return@launch
                if (c.getSystemService(PowerManager::class.java)?.isInteractive == true) return@launch
                if (busy(c)) { Log.i(TAG, "busy (call or SOS): not tidying"); return@launch }

                _goHome.tryEmit(Unit)

                val svc = TidyAccessibilityService.instance ?: run {
                    Log.i(TAG, "launcher went home; closing other apps is not allowed (accessibility off)")
                    return@launch
                }
                val decision = decide(c, settings.keepOpenApps)
                Log.i(TAG, "keep=${decision.keep} close=${decision.close} (ai=${decision.usedAi})")
                if (decision.close.isEmpty()) return@launch

                val fg = TidyAccessibilityService.foreground
                if (fg != null && fg in decision.close) {
                    svc.goHome()
                    delay(1500)   // let it go to the background first
                }
                val am = c.getSystemService(ActivityManager::class.java)
                for (pkg in decision.close) {
                    try { am?.killBackgroundProcesses(pkg) } catch (e: Exception) { Log.w(TAG, "kill $pkg", e) }
                }
                markClosed(c, decision.close)
            } catch (e: Exception) {
                Log.w(TAG, "tidy", e)
            } finally {
                done()
            }
        }
    }

    private fun busy(c: Context): Boolean {
        val tg = TgCallManager.current.value
        if (tg != null && tg.phase !is TgCallPhase.Ended) return true
        val sos = SOSService.status.value
        if (sos is SosStatus.Sending || sos is SosStatus.AskStop) return true
        return try { c.getSystemService(TelecomManager::class.java)?.isInCall == true } catch (_: SecurityException) { false }
    }

    // ---- what is open, what stays -----------------------------------------------------------

    data class AppUse(val pkg: String, val last: Long, val score: Double, val closedAt: Long)

    data class Decision(val keep: Set<String>, val close: Set<String>, val usedAi: Boolean)

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    @Synchronized
    private fun readUsage(c: Context): MutableMap<String, AppUse> {
        val out = mutableMapOf<String, AppUse>()
        try {
            val j = JSONObject(prefs(c).getString(KEY_USAGE, "{}") ?: "{}")
            for (k in j.keys()) {
                val a = j.getJSONArray(k)
                out[k] = AppUse(k, a.getLong(0), a.getDouble(1), a.optLong(2, 0))
            }
        } catch (_: Exception) {}
        return out
    }

    @Synchronized
    private fun writeUsage(c: Context, m: Map<String, AppUse>) {
        val j = JSONObject()
        val cutoff = System.currentTimeMillis() - 60L * 24 * 3600_000   // forget apps unused for 60 days
        m.values.filter { it.last > cutoff }.forEach { j.put(it.pkg, org.json.JSONArray().put(it.last).put(it.score).put(it.closedAt)) }
        prefs(c).edit().putString(KEY_USAGE, j.toString()).apply()
    }

    private fun decayed(u: AppUse, now: Long) = u.score * 0.5.pow((now - u.last) / HALF_LIFE_MS)

    /** An app came to the front (from the accessibility service). */
    @Synchronized
    fun recordOpened(c: Context, pkg: String) {
        val now = System.currentTimeMillis()
        val m = readUsage(c)
        val old = m[pkg]
        m[pkg] = AppUse(pkg, now, (old?.let { decayed(it, now) } ?: 0.0) + 1.0, old?.closedAt ?: 0)
        writeUsage(c, m)
    }

    @Synchronized
    private fun markClosed(c: Context, pkgs: Set<String>) {
        val now = System.currentTimeMillis()
        val m = readUsage(c)
        pkgs.forEach { p -> m[p]?.let { m[p] = it.copy(closedAt = now) } }
        writeUsage(c, m)
    }

    /** Apps opened recently and not closed since: our idea of what is "open". */
    fun openApps(c: Context): List<AppUse> {
        val now = System.currentTimeMillis()
        return readUsage(c).values.filter { it.last > it.closedAt && now - it.last < OPEN_WINDOW_MS }
    }

    fun mostUsed(c: Context): Set<String> {
        val now = System.currentTimeMillis()
        return readUsage(c).values.map { it.pkg to decayed(it, now) }
            .filter { it.second >= MIN_SCORE_FOR_MOST_USED }
            .sortedByDescending { it.second }.take(MOST_USED).map { it.first }.toSet()
    }

    /** Packages the fixed rules always keep (own app, system essentials, busy apps, pinned, most used). */
    fun ruleKeep(c: Context, pinned: Set<String>): Set<String> {
        val keep = mutableSetOf(c.packageName, "com.android.systemui", "android")
        keep += pinned
        keep += mostUsed(c)
        val pm = c.packageManager
        // Home screens, keyboards, phone and SMS apps
        try {
            pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)
                .forEach { keep += it.activityInfo.packageName }
        } catch (_: Exception) {}
        try {
            c.getSystemService(InputMethodManager::class.java)?.enabledInputMethodList?.forEach { keep += it.packageName }
        } catch (_: Exception) {}
        try { c.getSystemService(TelecomManager::class.java)?.defaultDialerPackage?.let { keep += it } } catch (_: Exception) {}
        try { Telephony.Sms.getDefaultSmsPackage(c)?.let { keep += it } } catch (_: Exception) {}
        // Busy: playing sound, or an ongoing notification (navigation, music, call, recording, download)
        keep += busyPackages(c)
        return keep
    }

    private fun busyPackages(c: Context): Set<String> {
        val out = mutableSetOf<String>()
        try {
            val msm = c.getSystemService(MediaSessionManager::class.java)
            msm?.getActiveSessions(ComponentName(c, NotificationListener::class.java))?.forEach { s ->
                val st = s.playbackState?.state
                if (st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING) out += s.packageName
            }
        } catch (_: Exception) {}
        try {
            NotificationListener.instance?.activeNotifications?.forEach { sbn -> if (sbn.isOngoing) out += sbn.packageName }
        } catch (_: Exception) {}
        return out
    }

    /** Open apps the rules would close: what Gemini Nano gets to look at. */
    fun candidates(c: Context, pinned: Set<String>): List<AppUse> {
        val keep = ruleKeep(c, pinned)
        return openApps(c).filter { it.pkg !in keep }
    }

    fun decide(c: Context, pinned: Set<String>): Decision {
        val ruleKeep = ruleKeep(c, pinned)
        val open = openApps(c).map { it.pkg }.toSet()
        val ai = aiKeep(c)
        val keep = open.filter { it in ruleKeep || it in ai }.toSet()
        return Decision(keep, open - keep, ai.isNotEmpty())
    }

    // ---- Gemini Nano's last answer ----------------------------------------------------------

    fun saveAiKeep(c: Context, pkgs: Set<String>) {
        prefs(c).edit().putString(KEY_AI_KEEP, pkgs.joinToString(",")).putLong(KEY_AI_AT, System.currentTimeMillis()).apply()
    }

    private fun aiKeep(c: Context): Set<String> {
        val p = prefs(c)
        if (System.currentTimeMillis() - p.getLong(KEY_AI_AT, 0) > AI_VALID_MS) return emptySet()
        return p.getString(KEY_AI_KEEP, "")!!.split(",").filter { it.isNotBlank() }.toSet()
    }

    fun label(c: Context, pkg: String): String = try {
        c.packageManager.getApplicationLabel(c.packageManager.getApplicationInfo(pkg, 0)).toString()
    } catch (_: PackageManager.NameNotFoundException) { pkg }

    /** Is our accessibility service switched on in Android's settings? */
    fun accessibilityEnabled(c: Context): Boolean {
        val enabled = Settings.Secure.getString(c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        val me = ComponentName(c, TidyAccessibilityService::class.java)
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == me }
    }
}

/** Fires [Tidy.IDLE_MS] after the screen went off. */
class TidyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        Tidy.run(context) { pending.finish() }
    }
}
