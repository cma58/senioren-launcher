package com.seniorenlauncher.service
import com.seniorenlauncher.R
import com.seniorenlauncher.util.i18n

import android.Manifest
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.telephony.SmsManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.Task
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.data.model.QuickContact
import android.app.Activity
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import com.seniorenlauncher.MainActivity
import com.seniorenlauncher.data.telegram.TelegramClient
import com.seniorenlauncher.data.telegram.TgCallManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

/** Where the last SOS stands, for the UI. */
sealed interface SosStatus {
    data object Idle : SosStatus
    data object Sending : SosStatus
    data class Sent(val sms: Int, val telegram: Int, val called: Boolean) : SosStatus
    data class Failed(val reason: SosFailure) : SosStatus
    /** The senior hung up before anyone answered: "Stop calling for help?" until [deadlineMs]. */
    data class AskStop(val deadlineMs: Long) : SosStatus
}

enum class SosFailure { NoContacts, NoSimNoTelegram, SendFailed }

class SOSService : Service() {
    companion object {
        private val _status = MutableStateFlow<SosStatus>(SosStatus.Idle)
        val status: StateFlow<SosStatus> = _status.asStateFlow()

        /** Close the result screen. */
        fun clearStatus() { _status.value = SosStatus.Idle }

        /** Put at the start of every SOS message so a caregiver's phone with this app can recognise it. */
        const val SOS_MARKER = "\uD83C\uDD98 "

        /** Answered and this long: someone really talked with the senior (shorter = maybe voicemail). */
        private const val TALKED_SECONDS = 10L
        /** How long "Stop calling for help?" waits before calling on. */
        const val ASK_SECONDS = 15

        @Volatile private var stopCalls = false
        @Volatile private var askDecision: CompletableDeferred<Boolean>? = null
        /** Who got the alarm, so "I'm safe" can tell them it was a false alarm. */
        @Volatile private var alarmSmsTo: List<String> = emptyList()
        @Volatile private var alarmTgTo: List<Long> = emptyList()

        /** Stop calling the SOS contacts (no message). */
        fun stopCalling() { stopCalls = true }

        /** "Keep calling" on the "Stop calling for help?" screen. */
        fun keepCalling() { askDecision?.complete(false) }

        /**
         * "I'm safe": stop calling, put the sound settings back, and tell everyone who got the alarm
         * that it was a false alarm.
         */
        fun imSafe(context: Context) {
            val ctx = context.applicationContext
            stopCalls = true
            askDecision?.complete(true)
            com.seniorenlauncher.util.EmergencyAudio.restore(ctx)
            val sms = alarmSmsTo; val tg = alarmTgTo
            alarmSmsTo = emptyList(); alarmTgTo = emptyList()
            if (sms.isNotEmpty() || tg.isNotEmpty()) {
                val text = i18n(R.string.sos_false_alarm_msg)
                CoroutineScope(Dispatchers.IO).launch {
                    @Suppress("DEPRECATION")
                    val smsManager = try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) ctx.getSystemService(SmsManager::class.java) else SmsManager.getDefault()
                    } catch (e: Exception) { null }
                    sms.forEach { n -> try { smsManager?.sendTextMessage(n, null, text, null, null) } catch (e: Exception) { Log.w("SOSService", "false alarm sms", e) } }
                    tg.forEach { id -> try { TelegramClient.sendText(id, text) } catch (e: Exception) { Log.w("SOSService", "false alarm tg", e) } }
                    Log.i("SOSService", "false alarm sent: sms=${sms.size} telegram=${tg.size}")
                }
            }
            clearStatus()
        }
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val tag = "SOSService"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = NotificationCompat.Builder(this, LauncherApp.CH_SOS)
            .setContentTitle(i18n(R.string.sos_alarm_actief))
            .setContentText(i18n(R.string.uw_locatie_is_verzonden_en))
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                1001, 
                notification, 
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION or ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(1001, notification)
        }

        scope.launch {
            try {
                processSOS()
            } catch (e: Exception) {
                Log.e(tag, "Fout bij uitvoeren SOS", e)
            } finally {
                // We stoppen de service niet direct, zodat de intercom-modus actief kan blijven
                delay(10000)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private suspend fun processSOS() {
        val context = applicationContext
        _status.value = SosStatus.Sending
        // Silent mode / Do Not Disturb must not hide the call-back.
        com.seniorenlauncher.util.EmergencyAudio.enable(context)
        val dao = LauncherApp.instance.database.contactDao()
        val sosContacts = dao.getSosContacts().first()

        if (sosContacts.isEmpty()) {
            Log.w(tag, "Geen SOS contacten gevonden")
            reportFailure(SosFailure.NoContacts)
            return
        }

        // 1. Locatie ophalen
        val location = try {
            getLocation()
        } catch (e: Exception) {
            Log.e(tag, "Fout bij ophalen locatie", e)
            null
        }

        val mapsUrl = location?.let { "https://www.google.com/maps?q=${it.latitude},${it.longitude}" }
        val message = SOS_MARKER + if (mapsUrl != null) {
            i18n(R.string.sionro_noodgeval_ik_heb_direct, mapsUrl)
        } else {
            i18n(R.string.sionro_noodgeval_ik_heb_direct_2)
        }

        // 2. SMS to every SOS contact when there is a SIM; wait for each send result.
        val hasSim = com.seniorenlauncher.util.SimUtil.hasUsableSim(this)
        val smsOk = java.util.Collections.synchronizedSet(mutableSetOf<String>())
        if (hasSim) {
            coroutineScope {
                sosContacts.map { contact ->
                    async {
                        if (sendSmsConfirmed(contact.phoneNumber, message)) {
                            smsOk += contact.phoneNumber
                            Log.d(tag, "SOS SMS verstuurd naar ${contact.name}")
                        } else Log.w(tag, "SOS SMS mislukt naar ${contact.name}")
                    }
                }.awaitAll()
            }
        } else Log.w(tag, "Geen SIM-kaart: SOS via Telegram")

        // 3. Telegram for every contact the SMS did not reach (all of them without a SIM).
        var tgOk = 0
        val tgSentIds = mutableListOf<Long>()
        val tgTargets = mutableListOf<Pair<Long, String>>()
        val needTelegram = sosContacts.filter { it.phoneNumber !in smsOk }
        if (needTelegram.isNotEmpty() || !hasSim) {
            if (TelegramClient.awaitReady(context)) {
                for (contact in sosContacts) {
                    val chatId = TelegramClient.chatForPhone(contact.phoneNumber) ?: continue
                    tgTargets += chatId to contact.name
                    if (contact in needTelegram && TelegramClient.sendTextConfirmed(chatId, message)) {
                        tgOk++
                        tgSentIds += chatId
                        Log.d(tag, "SOS Telegram verstuurd naar ${contact.name}")
                    }
                }
            } else Log.w(tag, "Telegram niet beschikbaar voor SOS")
        }

        // 4. Calls: phone calls with a SIM, otherwise Telegram calls (on speaker).
        val canCall = if (hasSim) ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
            else tgTargets.isNotEmpty()
        val sent = smsOk.size + tgOk
        Log.i(tag, "SOS result: sim=$hasSim sms=${smsOk.size} telegram=$tgOk canCall=$canCall")
        if (sent == 0 && !canCall) {
            reportFailure(if (hasSim) SosFailure.SendFailed else SosFailure.NoSimNoTelegram)
            return
        }
        alarmSmsTo = smsOk.toList(); alarmTgTo = tgSentIds.toList()
        _status.value = SosStatus.Sent(sms = smsOk.size, telegram = tgOk, called = canCall)
        updateNotification(i18n(R.string.sos_alarm_actief), i18n(R.string.sos_sent_summary, smsOk.size, tgOk))
        if (canCall) callUntilAnswered(sosContacts, tgTargets, hasSim)
    }

    /** How an SOS call went. */
    private data class Outcome(val answered: Boolean, val talkedSec: Long, val seniorHungUp: Boolean)

    /**
     * Calls the SOS contacts in turn (up to three rounds; calling the same person again within 15
     * minutes rings through "repeat callers" on most phones):
     * - answered and talked for a while (either side hung up) -> someone knows: stop;
     * - the senior hung up before anyone answered (or within a few seconds) -> ask "Stop calling for
     *   help?" with a countdown; no answer = keep calling;
     * - no answer, busy, declined, or a very short answered call (voicemail) -> next contact.
     */
    private suspend fun callUntilAnswered(contacts: List<QuickContact>, tg: List<Pair<Long, String>>, hasSim: Boolean) {
        stopCalls = false
        val count = if (hasSim) contacts.size else tg.size
        repeat(3) { round ->
            for (i in 0 until count) {
                if (stopCalls) return
                val o = if (hasSim) phoneCallAndWait(contacts[i].phoneNumber) else tgCallAndWait(tg[i])
                Log.i(tag, "SOS call round ${round + 1}, contact ${i + 1}: $o")
                if (stopCalls) return
                when {
                    o.answered && o.talkedSec >= TALKED_SECONDS -> { Log.i(tag, "SOS: someone answered, stop calling"); return }
                    o.seniorHungUp -> if (askToStop()) return
                    else -> Unit
                }
                delay(3000)
            }
        }
    }

    /** "Stop calling for help?" Returns true when the senior chose "I'm safe". */
    private suspend fun askToStop(): Boolean {
        val decision = CompletableDeferred<Boolean>()
        askDecision = decision
        val before = _status.value
        _status.value = SosStatus.AskStop(System.currentTimeMillis() + ASK_SECONDS * 1000L)
        try {
            // NAV_SOS_ASK_STOP: MainActivity shows itself over the lock screen for it.
            startActivity(com.seniorenlauncher.util.NavIntents.main(this).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra("NAVIGATE_TO", com.seniorenlauncher.MainActivity.NAV_SOS_ASK_STOP))
        } catch (e: Exception) { Log.w(tag, "open ask screen", e) }
        val stop = withTimeoutOrNull(ASK_SECONDS * 1000L) { decision.await() } ?: false
        askDecision = null
        Log.i(tag, "SOS ask-stop answer: ${if (stop) "I'm safe" else "keep calling"}")
        if (stop) return true
        if (_status.value is SosStatus.AskStop) _status.value = before
        return false
    }

    /** Places a phone call and waits until it ends. */
    private suspend fun phoneCallAndWait(number: String): Outcome {
        SeniorInCallService.setForceSpeaker(true)
        val start = System.currentTimeMillis()
        if (!makeEmergencyCall(number)) return Outcome(false, 0, false)
        val tm = getSystemService(TelephonyManager::class.java)
        @Suppress("DEPRECATION")
        fun lineBusy(): Boolean = try {
            (tm?.callState ?: TelephonyManager.CALL_STATE_IDLE) != TelephonyManager.CALL_STATE_IDLE
        } catch (e: Exception) { false }
        fun inCall(): Boolean = SeniorInCallService.currentCall.value != null || lineBusy()
        withTimeoutOrNull(15_000) { while (!inCall()) delay(300) } ?: return Outcome(false, 0, false)
        withTimeoutOrNull(20 * 60_000L) { while (inCall()) delay(500) }
        val end = System.currentTimeMillis()
        // The in-call service (launcher = default phone app) tells us who hung up and whether it was answered.
        SeniorInCallService.lastCallEnd.value?.takeIf { it.endedAt >= start }?.let { e ->
            val talked = e.activeMs / 1000
            val local = e.cause == android.telecom.DisconnectCause.LOCAL
            return Outcome(e.answered, talked, seniorHungUp = local && (!e.answered || talked < TALKED_SECONDS))
        }
        // Otherwise we only know how long the line was busy, ringing included (~30 s).
        val sec = ((end - start) / 1000 - 30).coerceAtLeast(0)
        return Outcome(answered = sec >= 25, talkedSec = sec, seniorHungUp = false)
    }

    /** Places a Telegram call and waits until it ends. */
    private suspend fun tgCallAndWait(target: Pair<Long, String>): Outcome {
        withContext(Dispatchers.Main) { TgCallManager.start(applicationContext, target.first, target.second, speaker = true) }
        var activeSince = 0L
        var endedLocally = false
        withTimeoutOrNull(20 * 60_000L) {
            delay(1000)
            while (true) {
                val c = TgCallManager.current.value ?: break
                val ph = c.phase
                if (ph is com.seniorenlauncher.data.telegram.TgCallPhase.Active) activeSince = ph.sinceMs
                if (ph is com.seniorenlauncher.data.telegram.TgCallPhase.Ended) { endedLocally = c.endedLocally; break }
                delay(500)
            }
        }
        val talked = if (activeSince > 0) (System.currentTimeMillis() - activeSince) / 1000 else 0
        return Outcome(activeSince > 0, talked, seniorHungUp = endedLocally && (activeSince == 0L || talked < TALKED_SECONDS))
    }

    /** Sends an SMS (in parts if long) and waits for the radio's result. True only if every part was sent. */
    @Suppress("DEPRECATION")
    private suspend fun sendSmsConfirmed(number: String, text: String): Boolean {
        val sms = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) getSystemService(SmsManager::class.java)
            else SmsManager.getDefault()) ?: return false
        val parts = try { sms.divideMessage(text) } catch (e: Exception) { arrayListOf(text) }
        val action = "com.seniorenlauncher.SOS_SMS_SENT." + System.nanoTime()
        val done = CompletableDeferred<Boolean>()
        var remaining = parts.size
        var allOk = true
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) {
                if (resultCode != Activity.RESULT_OK) allOk = false
                remaining -= 1
                if (remaining <= 0) done.complete(allOk)
            }
        }
        ContextCompat.registerReceiver(this, receiver, IntentFilter(action), ContextCompat.RECEIVER_NOT_EXPORTED)
        return try {
            val sent = ArrayList(parts.indices.map { idx ->
                PendingIntent.getBroadcast(this, idx, Intent(action).setPackage(packageName),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_ONE_SHOT)
            })
            if (parts.size == 1) sms.sendTextMessage(number, null, text, sent[0], null)
            else sms.sendMultipartTextMessage(number, null, parts, sent, null)
            withTimeoutOrNull(30_000) { done.await() } ?: false
        } catch (e: Exception) {
            Log.e(tag, "SMS naar $number mislukt", e)
            false
        } finally {
            try { unregisterReceiver(receiver) } catch (_: Exception) {}
        }
    }

    /** Nobody was reached: tell the senior clearly, also over the lock screen. */
    private fun reportFailure(reason: SosFailure) {
        Log.e(tag, "SOS NOT SENT: $reason")
        _status.value = SosStatus.Failed(reason)
        val open = com.seniorenlauncher.util.NavIntents.main(this).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("NAVIGATE_TO", MainActivity.NAV_SOS_FAILED)
        }
        val pi = PendingIntent.getActivity(this, 1002, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(this, LauncherApp.CH_SOS)
            .setContentTitle(i18n(R.string.sos_not_coming_title))
            .setContentText(i18n(R.string.sos_not_coming_notif))
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(pi)
            .setFullScreenIntent(pi, true)
            .setAutoCancel(true)
            .build()
        getSystemService(NotificationManager::class.java)?.notify(1003, n)
        try { startActivity(open) } catch (e: Exception) { Log.w(tag, "open failure screen", e) }
    }

    private fun updateNotification(title: String, text: String) {
        val n = NotificationCompat.Builder(this, LauncherApp.CH_SOS)
            .setContentTitle(title).setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setOngoing(true).setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM).build()
        getSystemService(NotificationManager::class.java)?.notify(1001, n)
    }

    private fun makeEmergencyCall(phoneNumber: String): Boolean {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) return false
        return try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$phoneNumber")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(tag, "SOS call failed", e)
            false
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCoroutine { cont ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                cont.resume(task.result)
            } else {
                cont.resumeWithException(task.exception ?: Exception("Task failed"))
            }
        }
    }

    private suspend fun getLocation(): Location? {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return null
        }

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        return try {
            val lastLocation = fusedLocationClient.lastLocation.awaitTask()
            if (lastLocation != null && (System.currentTimeMillis() - lastLocation.time) < 60000) {
                lastLocation
            } else {
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).awaitTask()
            }
        } catch (e: Exception) {
            Log.e(tag, "Fout in getLocation", e)
            null
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
