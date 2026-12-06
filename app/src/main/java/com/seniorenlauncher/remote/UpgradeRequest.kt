package com.seniorenlauncher.remote

import android.content.Context
import android.util.Log
import com.seniorenlauncher.BuildConfig
import com.seniorenlauncher.util.UpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Who asked for #UPGRADE, so the outcome can be reported to them. Installing replaces and restarts the app,
 * so the request is kept in prefs: the result arrives in the new version (UpdateReceiver, or [reportIfUpgraded]
 * when the app starts).
 */
object UpgradeRequest {
    private const val TAG = "UpgradeRequest"
    private const val PREFS = "upgrade_request"
    private const val MAX_AGE_MS = 24 * 60 * 60 * 1000L

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun remember(context: Context, source: CommandSource, from: String, to: String) {
        val e = prefs(context).edit().clear()
            .putString("from", from).putString("to", to).putLong("time", System.currentTimeMillis())
        when (source) {
            is CommandSource.Sms -> e.putString("kind", "sms").putString("number", source.number)
            is CommandSource.Telegram -> e.putString("kind", "tg").putLong("chat", source.chatId)
                .putLong("user", source.userId).putString("phone", source.phone)
        }
        e.commit()
    }

    fun clear(context: Context) { prefs(context).edit().clear().commit() }

    private fun pending(context: Context): Triple<CommandSource, String, String>? {
        val p = prefs(context)
        val time = p.getLong("time", 0)
        if (time == 0L) return null
        if (System.currentTimeMillis() - time > MAX_AGE_MS) { clear(context); return null }
        val source = when (p.getString("kind", null)) {
            "sms" -> CommandSource.Sms(p.getString("number", null) ?: return null)
            "tg" -> CommandSource.Telegram(p.getLong("chat", 0), p.getLong("user", 0), p.getString("phone", "") ?: "")
            else -> return null
        }
        return Triple(source, p.getString("from", "") ?: "", p.getString("to", "") ?: "")
    }

    /** Reports to whoever asked, if anyone. [done]: the request is finished (success or failure) and forgotten. */
    fun report(context: Context, text: String, done: Boolean) {
        val (source, _, _) = pending(context) ?: return
        if (done) clear(context)
        send(context, source, text)
    }

    /** At app start: the version that was asked for is now running -> "⬆️ ✅ Updated to …" (in the phone's language). */
    fun reportIfUpgraded(context: Context) {
        val (source, from, to) = pending(context) ?: return
        val now = BuildConfig.VERSION_NAME
        if (now != from && !UpdateManager.isNewer(to, now)) {
            clear(context)
            send(context, source, com.seniorenlauncher.util.i18n(com.seniorenlauncher.R.string.rc_upgrade_done, now, from))
        }
    }

    private fun send(context: Context, source: CommandSource, text: String) {
        val ctx = context.applicationContext
        Log.i(TAG, "upgrade report to ${source.describe()}: $text")
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (source is CommandSource.Telegram &&
                    !com.seniorenlauncher.data.telegram.TelegramClient.awaitReady(ctx, 60_000)) {
                    Log.w(TAG, "Telegram not ready: upgrade report not sent"); return@launch
                }
                RemoteCommands.reply(ctx, source, "Sionro Remote:\n$text")
            } catch (e: Exception) { Log.w(TAG, "report", e) }
        }
    }
}
