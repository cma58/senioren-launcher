package com.seniorenlauncher.data.telegram

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.CallLog
import android.provider.ContactsContract
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.MainActivity
import com.seniorenlauncher.R
import com.seniorenlauncher.util.i18n

/**
 * Telegram calls in the phone's own call log, so they show in the Phone screen's history next to
 * normal calls. Entries carry PHONE_ACCOUNT_ID "telegram:<userId>" so the history can mark them and
 * call back over Telegram. The number is the Telegram phone number when we know it, else "tg:<userId>".
 */
object TgCallLog {
    private const val TAG = "TgCallManager"
    const val ACCOUNT_PREFIX = "telegram:"
    const val NAV_CALL_BACK = "tg_call_back"
    private const val MISSED_NOTIF_BASE = 47300

    fun numberFor(call: TgCall): String =
        call.phone.filter { it.isDigit() }.takeIf { it.isNotEmpty() }?.let { "+$it" } ?: "tg:${call.userId}"

    /** Telegram user id from a call-log PHONE_ACCOUNT_ID, or null for normal calls. */
    fun userIdFromAccount(accountId: String?): Long? =
        accountId?.takeIf { it.startsWith(ACCOUNT_PREFIX) }?.removePrefix(ACCOUNT_PREFIX)?.toLongOrNull()

    fun add(context: Context, call: TgCall, type: Int, durationSec: Long) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "no WRITE_CALL_LOG: Telegram call not logged")
            return
        }
        try {
            val v = ContentValues().apply {
                put(CallLog.Calls.NUMBER, numberFor(call))
                put(CallLog.Calls.TYPE, type)
                put(CallLog.Calls.DATE, System.currentTimeMillis() - durationSec * 1000)
                put(CallLog.Calls.DURATION, durationSec)
                put(CallLog.Calls.CACHED_NAME, call.name)
                put(CallLog.Calls.NEW, if (type == CallLog.Calls.MISSED_TYPE) 1 else 0)
                put(CallLog.Calls.IS_READ, if (type == CallLog.Calls.MISSED_TYPE) 0 else 1)
                put(CallLog.Calls.PHONE_ACCOUNT_ID, ACCOUNT_PREFIX + call.userId)
            }
            context.contentResolver.insert(CallLog.Calls.CONTENT_URI, v)
        } catch (e: Exception) {
            Log.w(TAG, "call log", e)
        }
    }

    /** "Missed Telegram call — Anna tried to call you" with a Call back button. */
    fun notifyMissed(context: Context, call: TgCall) {
        try {
            val open = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("NAVIGATE_TO", NAV_CALL_BACK)
                putExtra("TG_USER_ID", call.userId)
                putExtra("TG_NAME", call.name)
            }
            val id = MISSED_NOTIF_BASE + (call.userId % 1000).toInt()
            val pi = PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val who = call.name.ifBlank { "Telegram" }
            val n = NotificationCompat.Builder(context, LauncherApp.CH_SMS)
                .setSmallIcon(android.R.drawable.stat_notify_missed_call)
                .setContentTitle(i18n(R.string.tgc_missed_title))
                .setContentText(i18n(R.string.tgc_missed_text, who))
                .setCategory(NotificationCompat.CATEGORY_MISSED_CALL)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .addAction(android.R.drawable.sym_action_call, i18n(R.string.tgc_call_back), pi)
                .build()
            context.getSystemService(NotificationManager::class.java)?.notify(id, n)
        } catch (e: Exception) {
            Log.w(TAG, "missed notification", e)
        }
    }

    /**
     * Is this Telegram caller a starred Android contact? Several ways, because Telegram often hides the
     * caller's number (their privacy setting):
     * 1./2. the caller's number from Telegram, looked up in the contacts;
     * 3. the caller's name equal to a starred contact's name;
     * 4. each starred contact's numbers, looked up in Telegram (as when calling them), compared by user id.
     */
    suspend fun isStarredCaller(context: Context, userId: Long, phone: String, name: String = ""): Boolean {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "auto-answer: no contacts permission"); return false
        }
        if (isStarred(context, phone)) { Log.i(TAG, "auto-answer: caller's number is a starred contact"); return true }
        val starred = starredContacts(context)
        Log.i(TAG, "auto-answer: caller number ${if (phone.isBlank()) "hidden" else "not starred"}; ${starred.size} starred numbers")
        // 3. Same name as a starred contact (Telegram usually shows the name saved in the phone's contacts).
        val n = norm(name)
        if (n.isNotEmpty() && starred.any { norm(it.first) == n }) { Log.i(TAG, "auto-answer: caller's name is a starred contact"); return true }
        // 4. Each starred number looked up in Telegram (international format, so local numbers like 06... are found too).
        for (num in starred.map { it.second }.distinct().take(20)) {
            val id = kotlinx.coroutines.withTimeoutOrNull(4000) { telegramUserFor(num) }
            if (id == userId) { Log.i(TAG, "auto-answer: matched a starred contact via Telegram"); return true }
        }
        Log.i(TAG, "auto-answer: caller is not a starred contact")
        return false
    }

    private fun norm(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

    /** Starred contacts as (display name, number digits in international format when possible). */
    private fun starredContacts(context: Context): List<Pair<String, String>> {
        val iso = (context.getSystemService(Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager)
            ?.let { tm -> listOf(tm.simCountryIso, tm.networkCountryIso).firstOrNull { !it.isNullOrBlank() } }
            ?.uppercase() ?: java.util.Locale.getDefault().country
        return try {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.CommonDataKinds.Phone.STARRED} = 1", null, null
            )?.use { c ->
                buildList {
                    while (c.moveToNext()) {
                        val raw = c.getString(1) ?: continue
                        val e164 = android.telephony.PhoneNumberUtils.formatNumberToE164(raw, iso) ?: raw
                        val digits = e164.filter { it.isDigit() }
                        if (digits.length >= 6) add((c.getString(0) ?: "") to digits)
                    }
                }
            } ?: emptyList()
        } catch (e: Exception) { Log.w(TAG, "auto-answer: contacts", e); emptyList() }
    }

    private suspend fun telegramUserFor(digits: String): Long? = kotlinx.coroutines.suspendCancellableCoroutine { cont ->
        TelegramClient.request(
            org.json.JSONObject().put("@type", "searchUserByPhoneNumber").put("phone_number", digits).put("only_local", false)
        ) { u ->
            val id = if (u.optString("@type") == "user") u.optLong("id") else null
            if (cont.isActive) cont.resumeWith(Result.success(id))
        }
    }

    fun isStarred(context: Context, phone: String): Boolean {
        if (phone.isBlank()) return false
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return false
        return try {
            val number = "+" + phone.filter { it.isDigit() }
            context.contentResolver.query(
                Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number)),
                arrayOf(ContactsContract.PhoneLookup.STARRED), null, null, null
            )?.use { c -> var starred = false; while (c.moveToNext()) if (c.getInt(0) == 1) starred = true; starred } ?: false
        } catch (e: Exception) { false }
    }
}
