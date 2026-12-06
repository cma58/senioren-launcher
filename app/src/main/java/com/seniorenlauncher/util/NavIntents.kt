package com.seniorenlauncher.util

import android.content.Context
import android.content.Intent
import android.util.Base64
import android.util.Log
import com.seniorenlauncher.MainActivity
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * MainActivity is exported (it is the home screen and handles DIAL / SENDTO from other apps), so any app
 * could start it with our internal extras ("NAVIGATE_TO" -> place a Telegram call, show a full-screen
 * alarm over the lock screen, install an update...). Intents built here carry a random per-install token;
 * MainActivity drops the internal extras of any intent without it ([sanitize]).
 *
 * The token is kept in private prefs (not backed up, see res/xml/data_extraction_rules.xml) so that
 * notifications posted before a restart of the app still work.
 */
object NavIntents {
    private const val TAG = "NavIntents"
    private const val PREFS = "nav_guard"
    private const val KEY = "token"
    private const val EXTRA_TOKEN = "com.seniorenlauncher.NAV_TOKEN"

    /** Extras only this app may set on an intent to MainActivity. */
    private val INTERNAL_EXTRAS = listOf(
        "NAVIGATE_TO", "ALARM_LABEL", "ALARM_ID", "ALARM_SOUND", "ALARM_HOUR", "ALARM_MINUTE",
        "isAgendaEvent", "agendaTitle", "SMS_ADDRESS", "TG_USER_ID", "TG_NAME"
    )

    @Volatile private var cached: String? = null

    private fun token(context: Context): String {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val t = prefs.getString(KEY, null) ?: ByteArray(32).also { SecureRandom().nextBytes(it) }
                .let { Base64.encodeToString(it, Base64.NO_WRAP or Base64.URL_SAFE) }
                .also { prefs.edit().putString(KEY, it).commit() }
            cached = t
            return t
        }
    }

    /** An intent to MainActivity that it will trust (use for every intent carrying "NAVIGATE_TO"). */
    fun main(context: Context): Intent =
        Intent(context, MainActivity::class.java).putExtra(EXTRA_TOKEN, token(context))

    private fun isTrusted(context: Context, intent: Intent): Boolean {
        val t = intent.getStringExtra(EXTRA_TOKEN) ?: return false
        return MessageDigest.isEqual(t.toByteArray(), token(context).toByteArray())
    }

    /** Removes the internal extras from an intent that did not come from this app. */
    fun sanitize(context: Context, intent: Intent?) {
        if (intent == null) return
        val extras = try { intent.extras } catch (e: Exception) { null } ?: return
        if (INTERNAL_EXTRAS.none { extras.containsKey(it) }) return
        if (isTrusted(context, intent)) return
        Log.w(TAG, "ignored internal extras from another app: ${INTERNAL_EXTRAS.filter { extras.containsKey(it) }}")
        INTERNAL_EXTRAS.forEach { intent.removeExtra(it) }
    }
}
