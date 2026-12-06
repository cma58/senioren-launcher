package com.seniorenlauncher.util

import android.content.Context
import android.util.Log

/**
 * Limits on SMS remote commands (see SmsReceiver): at most [MAX_PER_HOUR] command messages an hour, and
 * after [MAX_WRONG_PINS] wrong PINs no PIN command is accepted for an hour. SMS senders can be faked, so a
 * 4-digit PIN must not be guessable by sending thousands of messages.
 * Kept in private prefs that are not backed up.
 */
object RemoteCommandGuard {
    private const val TAG = "RemoteCommandGuard"
    private const val PREFS = "remote_commands"
    private const val HOUR = 60 * 60 * 1000L
    const val MAX_PER_HOUR = 20
    const val MAX_WRONG_PINS = 3

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Counts one command message; false when the hourly limit is used up (the message is then ignored). */
    @Synchronized
    fun allowMessage(context: Context): Boolean {
        val now = System.currentTimeMillis()
        val p = prefs(context)
        val recent = (p.getString("times", "") ?: "").split(',').mapNotNull { it.toLongOrNull() }.filter { now - it in 0 until HOUR }
        if (recent.size >= MAX_PER_HOUR) { Log.w(TAG, "too many command messages this hour, ignored"); return false }
        p.edit().putString("times", (recent + now).joinToString(",")).apply()
        return true
    }

    fun isLockedOut(context: Context): Boolean = prefs(context).getLong("locked_until", 0) > System.currentTimeMillis()

    @Synchronized
    fun wrongPin(context: Context) {
        val p = prefs(context)
        val fails = p.getInt("fails", 0) + 1
        if (fails >= MAX_WRONG_PINS) {
            Log.w(TAG, "$fails wrong PINs: PIN commands blocked for an hour")
            p.edit().putInt("fails", 0).putLong("locked_until", System.currentTimeMillis() + HOUR).apply()
        } else {
            p.edit().putInt("fails", fails).apply()
        }
    }

    fun goodPin(context: Context) { prefs(context).edit().putInt("fails", 0).apply() }
}
