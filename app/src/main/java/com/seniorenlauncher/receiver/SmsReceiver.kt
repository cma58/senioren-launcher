package com.seniorenlauncher.receiver

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.location.Location
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.StatFs
import android.provider.CallLog
import android.provider.CalendarContract
import android.provider.Settings
import android.provider.Telephony
import android.telephony.PhoneNumberUtils
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Tasks
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.MainActivity
import com.seniorenlauncher.data.model.AlarmEntry
import com.seniorenlauncher.data.model.AppTheme
import com.seniorenlauncher.data.model.BlockedNumber
import com.seniorenlauncher.data.model.Medication
import com.seniorenlauncher.data.model.QuickContact
import com.seniorenlauncher.service.RadioService
import com.seniorenlauncher.service.SOSService
import com.seniorenlauncher.service.SeniorInCallService
import com.seniorenlauncher.util.AlarmScheduler
import com.seniorenlauncher.util.MedicationAlarmScheduler
import com.seniorenlauncher.util.PhoneMatch
import com.seniorenlauncher.util.RemoteCommandGuard
import com.seniorenlauncher.remote.CommandSource
import com.seniorenlauncher.remote.RemoteCommands
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Caregiver side: a senior's SOS (marked with 🆘) sounds a loud alarm, even on silent.
        // Handled for SMS_RECEIVED only, which every app gets, so it fires once.
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            try {
                val msgs = Telephony.Sms.Intents.getMessagesFromIntent(intent)
                val body = msgs.joinToString("") { it.displayMessageBody ?: "" }
                val from = msgs.firstOrNull()?.displayOriginatingAddress
                if (from != null && com.seniorenlauncher.util.CaregiverAlarm.isSosMessage(body)) {
                    val ctx = context.applicationContext
                    val pending = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            if (com.seniorenlauncher.util.CaregiverAlarm.isKnownSender(ctx, from)) {
                                withContext(Dispatchers.Main) { com.seniorenlauncher.util.CaregiverAlarm.trigger(ctx, from, body) }
                            } else {
                                Log.w("CaregiverAlarm", "SOS SMS from ${PhoneMatch.mask(from)}, not a saved contact: no alarm")
                            }
                        } catch (e: Exception) {
                            Log.w("SmsReceiver", "SOS check", e)
                        } finally {
                            pending.finish()
                        }
                    }
                }
            } catch (e: Exception) { android.util.Log.w("SmsReceiver", "SOS check", e) }
            return
        }
        if (intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        val fullBody = messages.joinToString("") { it.displayMessageBody ?: "" }
        val address = messages.firstOrNull()?.displayOriginatingAddress ?: "Onbekend"
        val timestamp = messages.firstOrNull()?.timestampMillis ?: System.currentTimeMillis()

        // Telegram sign-in: fill in the login code automatically
        try { com.seniorenlauncher.data.telegram.TelegramClient.onSmsReceived(fullBody) } catch (e: Throwable) { }

        val cleanBody = fullBody.trim()
        val upperBody = cleanBody.uppercase()

        val isCommand = RemoteCommands.looksLikeCommand(cleanBody)
        if (isCommand) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    RemoteCommands.handle(context.applicationContext, cleanBody, CommandSource.Sms(address))
                } finally {
                    pendingResult.finish()
                }
            }
        } else {
            showNotification(context.applicationContext, address, fullBody)
        }

        // A command may carry the PIN ("#1234 #VEILIG UIT"): never keep it readable in the Messages app.
        val stored = if (isCommand) RemoteCommands.redactPin(fullBody) else fullBody
        saveMessageToInbox(context.applicationContext, address, stored, timestamp)
    }

    private fun saveMessageToInbox(context: Context, address: String, body: String, date: Long) {
        val v = ContentValues().apply { put(Telephony.Sms.ADDRESS, address); put(Telephony.Sms.BODY, body); put(Telephony.Sms.DATE, date); put(Telephony.Sms.READ, 0); put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX) }
        try { context.contentResolver.insert(Telephony.Sms.Inbox.CONTENT_URI, v) } catch (e: Exception) {}
    }

    private fun showNotification(context: Context, address: String, body: String) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val intent = com.seniorenlauncher.util.NavIntents.main(context).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP; putExtra("NAVIGATE_TO", "sms"); putExtra("SMS_ADDRESS", address) }
        val pi = PendingIntent.getActivity(context, address.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val builder = NotificationCompat.Builder(context, LauncherApp.CH_SMS).setSmallIcon(android.R.drawable.stat_notify_chat).setContentTitle(address).setContentText(body).setPriority(NotificationCompat.PRIORITY_MAX).setAutoCancel(true).setContentIntent(pi)
        nm.notify(address.hashCode(), builder.build())
    }
}
