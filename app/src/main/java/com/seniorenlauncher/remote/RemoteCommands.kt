package com.seniorenlauncher.remote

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import com.seniorenlauncher.util.PhoneMatch
import com.seniorenlauncher.util.RemoteCommandGuard
import com.seniorenlauncher.R
import com.seniorenlauncher.util.i18n

/**
 * Remote commands from SOS contacts ("#WAAR", "#1234 #VEILIG AAN", see COMMANDS.md), by SMS ([com.seniorenlauncher.receiver.SmsReceiver])
 * or Telegram ([com.seniorenlauncher.data.telegram.TelegramClient]). Replies go back on the same channel, in the
 * launcher's language (strings_remote.xml). The emoji at the start of some reply lines are read by the Nanny app.
 */
object RemoteCommands {
    private const val TAG = "RemoteCommands"

    /** A message that is meant as a command: every command starts with "#" (the old LAUN_ names are now #ZOEK / #GELUID). */
    fun looksLikeCommand(text: String): Boolean = text.trim().startsWith("#")

    /** The PIN in a command message, made unreadable for storage ("#1234 #VEILIG AAN" -> "#**** #VEILIG AAN"). */
    fun redactPin(text: String): String = text.replace(PIN_TOKEN_ANYWHERE, "#****")

    /** "#1234": the helper's PIN at the start of a command message. */
    private val PIN_TOKEN = Regex("^#\\d{4,8}$")
    internal val PIN_TOKEN_ANYWHERE = Regex("#\\d{4,8}(?=\\s|$|#)")

    /** Commands that only read information or help find the phone: no PIN needed (replies go to the SOS contact's own number). */
    private val NO_PIN = listOf(
        "#WAAR", "#STATUS", "#STAPPEN", "#INFO_PLUS", "#NETWERK", "#PRIVACY", "#LAATSTE_OPROEP",
        "#AGENDA_VANDAAG", "#WEKKERS_LIJST", "#APP_LIJST", "#HULP", "#HELP", "#PING", "#BEL_TERUG",
        "#LAMP", "#FLASH", "#KNIPPER", "#ZOEK", "#GELUID"
    )

    /** Every command that changes something on the phone: needs the PIN. */
    private val WITH_PIN = listOf(
        "#SPEAKER", "#WIFI", "#BT", "#BLUETOOTH", "#STIL", "#UPDATE_CHECK", "#LETTER", "#THEMA",
        "#VERWIJDER_CONTACT", "#NOTIFICATIES_WEG", "#VEILIG", "#BLOKKEER", "#SCHERM_TIJD", "#SOS_NU",
        "#RESTART", "#UPGRADE", "#VOLUME_MEDIA", "#RADIO_STOP", "#OPEN", "#WEKKER", "#MEDICIJN", "#VOORRAAD",
        "#AGENDA", "#BERICHT", "#CONTACT", "#HELDER", "#VOLUME", "#SLOT", "#PIN"
    )

    // #LAMP_AUTO starts with #LAMP but switches the light on for minutes: checked first.
    private fun needsPin(cmdUpper: String) =
        cmdUpper.startsWith("#LAMP_AUTO") || (NO_PIN.none { cmdUpper.startsWith(it) } && WITH_PIN.any { cmdUpper.startsWith(it) })

    /**
     * Runs a command message from an SOS contact and replies on the same channel. Returns false when the
     * sender is not an SOS contact (nothing was done; the caller treats it as a normal message).
     */
    suspend fun handle(context: Context, body: String, source: CommandSource): Boolean {
        val dao = LauncherApp.instance.database.contactDao()
        val sosContacts = dao.getSosContactsSync()
        
        val contact = authorize(context, source, sosContacts)
        if (contact == null) {
            Log.w(TAG, "command from ${source.describe()}: not an SOS contact, ignored")
            return false
        }
        Log.i(TAG, "command from ${source.describe()}")
        if (!RemoteCommandGuard.allowMessage(context)) return true

        val results = mutableListOf<String>()
        
        // One message can hold several commands: split before every '#'
        val parts = body.split(Regex("(?=#)")).filter { it.isNotBlank() && it.contains("#") }.map { it.trim() }
        val pinToken = parts.firstOrNull { PIN_TOKEN.matches(it) }
        val typed = parts.filterNot { PIN_TOKEN.matches(it) }
        // English and French names ("#WHERE", "#OÙ") become the original keyword before the PIN check,
        // so they follow exactly the same rules. [typed] keeps the words the helper used, for messages.
        val commands = typed.map { CommandAliases.canonical(it) }
        val asTyped = commands.zip(typed).toMap()

        // Commands that change something need the helper's PIN as the first word: "#1234 #VEILIG UIT".
        var pinOk = false
        val protectedCmds = commands.filter { needsPin(it.uppercase()) }
        if (protectedCmds.isNotEmpty()) {
            val repo = LauncherApp.instance.settingsRepository
            val problem = when {
                !repo.isPinSet() -> i18n(R.string.rc_pin_not_set)
                RemoteCommandGuard.isLockedOut(context) -> i18n(R.string.rc_pin_locked)
                pinToken == null -> i18n(R.string.rc_pin_needed, (asTyped[protectedCmds.first()] ?: protectedCmds.first()).substringBefore(' '))
                repo.pinMatches(pinToken.drop(1)) -> { RemoteCommandGuard.goodPin(context); pinOk = true; null }
                else -> { RemoteCommandGuard.wrongPin(context); i18n(R.string.rc_pin_wrong) }
            }
            if (problem != null) {
                Log.w(TAG, "PIN command refused: $problem")
                results.add(problem)
            }
        }
        val changed = mutableListOf<String>()

        for (cmd in commands) {
            val cmdUpper = cmd.uppercase()
            if (needsPin(cmdUpper)) {
                if (!pinOk) continue
                changed.add((asTyped[cmd] ?: cmd).substringBefore(' ').uppercase())
            }
            when {
                cmdUpper.startsWith("#GELUID") || cmdUpper.startsWith("#ZOEK") -> results.add(processSystemCommand(context, cmdUpper))
                cmdUpper.startsWith("#WAAR") -> results.add(processLocation(context))
                cmdUpper.startsWith("#SPEAKER") -> {
                    SeniorInCallService.setForceSpeaker(true)
                    results.add(i18n(R.string.rc_speaker_on))
                }
                cmdUpper.startsWith("#WIFI") -> results.add(processWifi(context, cmdUpper))
                cmdUpper.startsWith("#BT") || cmdUpper.startsWith("#BLUETOOTH") -> results.add(processBluetooth(context, cmdUpper))
                cmdUpper.startsWith("#STIL") -> results.add(processSilentMode(context, cmdUpper))
                cmdUpper.startsWith("#BEL_TERUG") -> results.add(processCallMeBack(context, source, contact))
                cmdUpper.startsWith("#UPGRADE") || cmdUpper.startsWith("#UPDATE_CHECK") -> processUpgrade(context, source)?.let { results.add(it) }
                cmdUpper.startsWith("#PRIVACY") -> results.add(processPrivacyStatus(context))
                cmdUpper.startsWith("#LETTER") -> results.add(processFontSize(cmd))
                cmdUpper.startsWith("#THEMA") -> results.add(processTheme(cmd))
                cmdUpper.startsWith("#APP_LIJST") -> results.add(processAppList(context))
                cmdUpper.startsWith("#VERWIJDER_CONTACT") -> results.add(processDeleteContact(cmd))
                cmdUpper.startsWith("#NOTIFICATIES_WEG") -> results.add(processClearNotifications(context))
                cmdUpper.startsWith("#INFO_PLUS") -> results.add(processInfoPlus(context))
                cmdUpper.startsWith("#VEILIG") -> results.add(processScamProtection(cmdUpper))
                cmdUpper.startsWith("#BLOKKEER") -> results.add(processBlockNumber(cmd))
                cmdUpper.startsWith("#SCHERM_TIJD") -> results.add(processScreenTimeout(context, cmd))
                cmdUpper.startsWith("#LAATSTE_OPROEP") -> results.add(processLastCall(context))
                cmdUpper.startsWith("#SOS_NU") -> results.add(processForceSos(context))
                cmdUpper.startsWith("#RESTART") -> results.add(processRestart(context))
                cmdUpper.startsWith("#AGENDA_VANDAAG") -> results.add(processAgendaToday(context))
                cmdUpper.startsWith("#WEKKERS_LIJST") -> results.add(processAlarmsList())
                cmdUpper.startsWith("#VOLUME_MEDIA") -> results.add(processMediaVolume(context, cmd))
                cmdUpper.startsWith("#NETWERK") -> results.add(processNetworkInfo(context))
                cmdUpper.startsWith("#RADIO_STOP") -> results.add(processRadioStop(context))
                cmdUpper.startsWith("#OPEN") -> results.add(processOpenApp(context, cmd))
                cmdUpper.startsWith("#WEKKER") -> results.add(processAlarm(context, cmd))
                cmdUpper.startsWith("#MEDICIJN") -> results.add(processMedication(context, cmd))
                cmdUpper.startsWith("#VOORRAAD") -> results.add(processStock(cmd))
                cmdUpper.startsWith("#AGENDA") -> results.add(processCalendar(context, cmd))
                cmdUpper.startsWith("#STATUS") -> results.add(processStatus(context))
                cmdUpper.startsWith("#STAPPEN") -> results.add(processStepsStatus())
                cmdUpper.startsWith("#BERICHT") -> results.add(processPopupMessage(context, cmd))
                cmdUpper.startsWith("#PING") -> results.add(processPing(context))
                cmdUpper.startsWith("#FLASH") || cmdUpper.startsWith("#FLASHLIGHT") -> results.add(processFlashlight(context, cmdUpper))
                cmdUpper.startsWith("#CONTACT") -> results.add(processAddContact(context, cmd))
                cmdUpper.startsWith("#HELDER") -> results.add(processBrightness(context, cmd))
                cmdUpper.startsWith("#VOLUME") -> results.add(processVolume(context, cmd))
                cmdUpper.startsWith("#SLOT") -> results.add(processLockSettings(cmd))
                cmdUpper.startsWith("#PIN") -> results.add(processChangePin(cmd))
                cmdUpper.startsWith("#LAMP_AUTO") -> results.add(processFlashlightAuto(context, cmdUpper))
                cmdUpper.startsWith("#LAMP") -> results.add(processFlashlight(context, cmdUpper))
                cmdUpper.startsWith("#KNIPPER") -> results.add(processFlashlightBlink(context))
                cmdUpper.startsWith("#HULP") || cmdUpper.startsWith("#HELP") -> {
                    sendHelpMessages(context, source)
                    results.add(i18n(R.string.rc_help_sent))
                }
            }
        }

        if (changed.isNotEmpty()) notifyRemoteChange(context, contact.name.ifBlank { contact.phoneNumber }, changed)

        if (results.isNotEmpty()) {
            reply(context, source, "Sionro Remote:\n" + results.joinToString("\n"))
        }
        return true
    }

    /** The senior always sees that the phone was changed from a distance, and by whom. */
    private fun notifyRemoteChange(context: Context, who: String, commands: List<String>) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val text = com.seniorenlauncher.util.i18n(com.seniorenlauncher.R.string.remote_cmd_text, who, commands.distinct().joinToString(", "))
            val n = NotificationCompat.Builder(context, LauncherApp.CH_SMS)
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .setContentTitle(com.seniorenlauncher.util.i18n(com.seniorenlauncher.R.string.remote_cmd_title))
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .build()
            nm.notify(47300, n)
        } catch (e: Exception) { Log.w(TAG, "remote change notification", e) }
    }

    /**
     * The SOS contact who sent this, compared on the full number. (It used to be the last 7-9 digits, so a
     * number abroad with the same ending could send commands and receive the replies, such as the location.)
     * Telegram: the number Telegram reports for the sender (verified by Telegram, unlike an SMS sender), or,
     * when they hide it, each SOS contact's number looked up in Telegram and compared by user id.
     */
    private suspend fun authorize(context: Context, source: CommandSource, sosContacts: List<QuickContact>): QuickContact? =
        when (source) {
            is CommandSource.Sms ->
                if (source.number.isBlank()) null
                else sosContacts.firstOrNull { PhoneMatch.same(context, source.number, it.phoneNumber) }
            is CommandSource.Telegram -> {
                val digits = source.phone.filter { it.isDigit() }
                val byPhone = if (digits.isEmpty()) null
                    else sosContacts.firstOrNull { PhoneMatch.same(context, "+$digits", it.phoneNumber) }
                byPhone ?: run {
                    val iso = PhoneMatch.countryIso(context)
                    sosContacts.firstOrNull { c ->
                        val d = PhoneMatch.normalize(c.phoneNumber, iso).filter { it.isDigit() }
                        d.length >= 6 && kotlinx.coroutines.withTimeoutOrNull(5000) {
                            com.seniorenlauncher.data.telegram.TelegramClient.userIdForPhone(d)
                        } == source.userId
                    }
                }
            }
        }

    private fun processWifi(context: Context, command: String): String {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val turnOn = switchOn(command, false)
            @Suppress("DEPRECATION")
            wifiManager.isWifiEnabled = turnOn
            switched("Wi-Fi", turnOn)
        } catch (e: Exception) { i18n(R.string.rc_wifi_error) }
    }

    private fun processBluetooth(context: Context, command: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            return i18n(R.string.rc_bt_no_permission)
        }
        return try {
            val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val adapter = btManager.adapter
            val turnOn = switchOn(command, false)
            @Suppress("DEPRECATION")
            if (turnOn) adapter.enable() else adapter.disable()
            switched("Bluetooth", turnOn)
        } catch (e: Exception) { i18n(R.string.rc_bt_error) }
    }

    private fun processSilentMode(context: Context, command: String): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val turnOn = switchOn(command, false)
        am.ringerMode = if (turnOn) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
        return switched(i18n(R.string.rc_silent_mode), turnOn)
    }

    /** "✅ Wi-Fi ON" in the phone's language. */
    private fun switched(what: String, on: Boolean) =
        i18n(R.string.rc_switched, what, i18n(if (on) R.string.rc_on else R.string.rc_off))

    /** "#WIFI AAN" / "#WIFI ON" -> true, "UIT" / "OFF" -> false, no word -> [default]. */
    private fun switchOn(cmdUpper: String, default: Boolean): Boolean {
        val words = cmdUpper.uppercase().split(Regex("\\s+"))
        return when {
            words.any { it == "AAN" || it == "ON" } -> true
            words.any { it == "UIT" || it == "OFF" } -> false
            else -> default
        }
    }

    /** Calls the sender back: a phone call after an SMS, a Telegram call (on the speaker) after a Telegram message. */
    private fun processCallMeBack(context: Context, source: CommandSource, contact: QuickContact): String = when (source) {
        is CommandSource.Sms -> try {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:${source.number}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            i18n(R.string.rc_callback_phone)
        } catch (e: Exception) { i18n(R.string.rc_call_no_permission) }
        is CommandSource.Telegram -> try {
            com.seniorenlauncher.data.telegram.TgCallManager.start(context, source.userId, contact.name)
            i18n(R.string.rc_callback_tg)
        } catch (e: Exception) { i18n(R.string.rc_call_error) }
    }

    /**
     * #UPGRADE (also #UPDATE_CHECK): installs the newest release from GitHub. Replies right away (installing
     * restarts the app), and again with the outcome (see [UpgradeRequest]). Null: nothing more to reply.
     */
    private suspend fun processUpgrade(context: Context, source: CommandSource): String? {
        val from = com.seniorenlauncher.BuildConfig.VERSION_NAME
        val um = com.seniorenlauncher.util.UpdateManager(context)
        val release = um.checkForUpdates() ?: return i18n(R.string.rc_upgrade_latest, from)
        val to = release.tagName.removePrefix("v")
        if (com.seniorenlauncher.util.UpdateCheckWorker.isBusy(context)) {
            com.seniorenlauncher.util.UpdateCheckWorker.schedule(context)
            return i18n(R.string.rc_upgrade_busy, from, to)
        }
        UpgradeRequest.remember(context, source, from, to)
        reply(context, source, "Sionro Remote:\n" + i18n(R.string.rc_upgrade_start, from, to))
        if (!um.downloadAndInstall(release)) {
            UpgradeRequest.clear(context)
            return i18n(R.string.rc_upgrade_download_failed, to)
        }
        return null
    }

    private fun processPrivacyStatus(context: Context): String {
        val gps = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val sms = ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
        val call = ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED
        fun ok(b: Boolean) = i18n(if (b) R.string.rc_yes_ok else R.string.rc_no)
        return "🛡️ ${i18n(R.string.rc_privacy)}:\n📍 GPS: ${ok(gps)}\n📩 SMS: ${ok(sms)}\n📞 ${i18n(R.string.rc_calls)}: ${ok(call)}"
    }

    private suspend fun processFontSize(body: String): String {
        val size = body.filter { it.isDigit() }.toIntOrNull() ?: 3
        val fontSize = when(size) {
            1 -> 16; 2 -> 20; 3 -> 24; 4 -> 30; 5 -> 36; else -> 24
        }
        LauncherApp.instance.settingsRepository.setFontSize(fontSize)
        return i18n(R.string.rc_font_size, size)
    }

    private suspend fun processTheme(body: String): String {
        val theme = when {
            body.contains("1") || body.contains("KLASSIEK") -> AppTheme.CLASSIC
            body.contains("2") || body.contains("CONTRAST") -> AppTheme.HIGH_CONTRAST
            body.contains("3") || body.contains("LICHT") -> AppTheme.LIGHT
            else -> AppTheme.CLASSIC
        }
        LauncherApp.instance.settingsRepository.setTheme(theme)
        return i18n(R.string.rc_theme_changed)
    }

    private suspend fun processScamProtection(command: String): String {
        val turnOn = switchOn(command, false)
        LauncherApp.instance.settingsRepository.updateSettings { it.copy(scamProtectionEnabled = turnOn) }
        return switched("Anti-Scam", turnOn)
    }

    private suspend fun processBlockNumber(body: String): String {
        val number = body.substringAfter("#BLOKKEER").trim().replace(" ", "")
        if (number.isEmpty()) return i18n(R.string.rc_block_usage)
        LauncherApp.instance.database.blockedDao().insert(BlockedNumber(phoneNumber = number))
        return i18n(R.string.rc_blocked, number)
    }

    private fun processScreenTimeout(context: Context, body: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(context)) return i18n(R.string.rc_no_write_settings)
        val time = when {
            body.contains("1") -> 30000
            body.contains("2") -> 60000
            body.contains("5") -> 300000
            body.contains("MAX") -> 1800000
            else -> 60000
        }
        return try {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, time)
            i18n(R.string.rc_screen_timeout_set)
        } catch (e: Exception) { i18n(R.string.rc_screen_timeout_error) }
    }

    private fun processNetworkInfo(context: Context): String {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        val provider = tm.networkOperatorName?.takeIf { it.isNotBlank() } ?: i18n(R.string.rc_unknown)
        val type = when(tm.networkType) {
            TelephonyManager.NETWORK_TYPE_NR -> "5G"
            TelephonyManager.NETWORK_TYPE_LTE -> "4G"
            TelephonyManager.NETWORK_TYPE_HSPA -> "3G"
            else -> "2G/" + i18n(R.string.rc_unknown)
        }
        return "📶 ${i18n(R.string.rc_network)}: $provider ($type)"
    }

    private fun processRadioStop(context: Context): String {
        context.stopService(Intent(context, RadioService::class.java))
        return i18n(R.string.rc_radio_stopped)
    }

    private fun processLastCall(context: Context): String {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) return i18n(R.string.rc_no_call_log_permission)
        val cursor = context.contentResolver.query(CallLog.Calls.CONTENT_URI, null, null, null, CallLog.Calls.DATE + " DESC")
        cursor?.use {
            if (it.moveToFirst()) {
                val number = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER))
                val name = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME)) ?: i18n(R.string.rc_unknown)
                val type = it.getInt(it.getColumnIndexOrThrow(CallLog.Calls.TYPE))
                val typeStr = when(type) {
                    CallLog.Calls.INCOMING_TYPE -> i18n(R.string.rc_call_incoming)
                    CallLog.Calls.OUTGOING_TYPE -> i18n(R.string.rc_call_outgoing)
                    CallLog.Calls.MISSED_TYPE -> i18n(R.string.rc_call_missed)
                    else -> i18n(R.string.rc_unknown)
                }
                return "☎️ ${i18n(R.string.rc_last_call)}: $name ($number), $typeStr"
            }
        }
        return i18n(R.string.rc_no_calls)
    }

    private fun processForceSos(context: Context): String {
        context.startService(Intent(context, SOSService::class.java))
        return i18n(R.string.rc_sos_started)
    }

    private fun processRestart(context: Context): String {
        val intent = com.seniorenlauncher.util.NavIntents.main(context).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
        // Optioneel: Na korte delay proces killen voor echt schone lei
        Handler(Looper.getMainLooper()).postDelayed({
            android.os.Process.killProcess(android.os.Process.myPid())
        }, 1000)
        return i18n(R.string.rc_restarting)
    }

    private fun processAgendaToday(context: Context): String {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) return i18n(R.string.rc_no_calendar_permission)
        val startOfDay = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0) }.timeInMillis
        val endOfDay = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59) }.timeInMillis
        val selection = "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} <= ?"
        val selectionArgs = arrayOf(startOfDay.toString(), endOfDay.toString())
        val cursor = context.contentResolver.query(CalendarContract.Events.CONTENT_URI, arrayOf(CalendarContract.Events.TITLE, CalendarContract.Events.DTSTART), selection, selectionArgs, CalendarContract.Events.DTSTART + " ASC")
        val events = mutableListOf<String>()
        cursor?.use {
            while (it.moveToNext()) {
                val title = it.getString(0)
                val date = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(it.getLong(1)))
                events.add("$date: $title")
            }
        }
        return if (events.isEmpty()) "📅 ${i18n(R.string.rc_agenda_empty)}"
            else "📅 ${i18n(R.string.rc_agenda_today)}:\n" + events.joinToString("\n").take(140)
    }

    private suspend fun processAlarmsList(): String {
        val alarms = LauncherApp.instance.database.alarmDao().getAllSync()
        val list = alarms.filter { it.enabled }.map { "${it.hour}:${String.format("%02d", it.minute)} (${it.label})" }
        return if (list.isEmpty()) "⏰ ${i18n(R.string.rc_alarms_empty)}"
            else "⏰ ${i18n(R.string.rc_alarms)}:\n" + list.joinToString("\n").take(140)
    }

    private fun processMediaVolume(context: Context, body: String): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        try {
            val input = body.split(" ").getOrNull(1)?.toInt()?.coerceIn(0, 10) ?: 10
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, (input * max / 10), 0)
            return i18n(R.string.rc_media_volume, input)
        } catch (e: Exception) { return i18n(R.string.rc_media_volume_error) }
    }

    private fun processFlashlightAuto(context: Context, body: String): String {
        val min = body.split(" ").getOrNull(1)?.toLongOrNull()?.coerceIn(1, 30) ?: 5
        processFlashlight(context, "#LAMP AAN")
        Handler(Looper.getMainLooper()).postDelayed({
            processFlashlight(context, "#LAMP UIT")
        }, min * 60 * 1000L)
        return i18n(R.string.rc_flash_minutes, min.toInt())
    }

    private fun processAppList(context: Context): String {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .map { pm.getApplicationLabel(it).toString() }
            .distinct().take(15)
        return "📲 ${i18n(R.string.rc_apps)}: " + apps.joinToString(", ")
    }

    private suspend fun processDeleteContact(body: String): String {
        val name = body.substringAfter("VERWIJDER_CONTACT").trim()
        val dao = LauncherApp.instance.database.contactDao()
        val all = dao.getAllSync()
        val contact = all.find { it.name.contains(name, ignoreCase = true) }
        return if (contact != null) {
            dao.delete(contact)
            i18n(R.string.rc_contact_deleted, name)
        } else i18n(R.string.rc_contact_not_found)
    }

    private fun processClearNotifications(context: Context): String {
        com.seniorenlauncher.service.NotificationListener.dismissAll()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancelAll()
        return i18n(R.string.rc_notifications_cleared)
    }

    private fun processInfoPlus(context: Context): String {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val batt = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        val stat = StatFs(context.filesDir.absolutePath)
        val freeMB = (stat.availableBlocksLong * stat.blockSizeLong) / (1024 * 1024)
        return "ℹ️ ${i18n(R.string.rc_info)}:\n🔋 $batt%\n💾 ${i18n(R.string.rc_mb_free, freeMB.toInt())}\n📱 Android ${Build.VERSION.RELEASE}"
    }

    private fun processSystemCommand(context: Context, command: String): String {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.isNotificationPolicyAccessGranted) nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
        val streams = listOf(AudioManager.STREAM_RING, AudioManager.STREAM_NOTIFICATION, AudioManager.STREAM_SYSTEM, AudioManager.STREAM_MUSIC, AudioManager.STREAM_ALARM)
        for (s in streams) { try { audioManager.setStreamVolume(s, audioManager.getStreamMaxVolume(s), 0) } catch (e: Exception) {} }
        if (command.startsWith("#ZOEK")) {
            context.startActivity(com.seniorenlauncher.util.NavIntents.main(context).apply { 
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("NAVIGATE_TO", "alarm_trigger"); putExtra("ALARM_LABEL", "TELEFOON ZOEKEN") 
            })
            return i18n(R.string.rc_search_started)
        }
        return i18n(R.string.rc_volume_max)
    }

    private fun processFlashlight(context: Context, command: String): String {
        return try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.firstOrNull() ?: return i18n(R.string.rc_no_flashlight)
            val turnOn = (command.contains("AAN") || command.contains("ON")) && !command.contains("UIT") && !command.contains("OFF")
            cameraManager.setTorchMode(cameraId, turnOn)
            switched(i18n(R.string.rc_flashlight), turnOn)
        } catch (e: Exception) { i18n(R.string.rc_flash_error) }
    }

    private fun processFlashlightBlink(context: Context): String {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.firstOrNull() ?: return i18n(R.string.rc_no_flashlight)
        val handler = Handler(Looper.getMainLooper())
        for (i in 0..19) {
            handler.postDelayed({ try { cameraManager.setTorchMode(cameraId, i % 2 == 0) } catch (e: Exception) {} }, i * 300L)
        }
        return i18n(R.string.rc_flash_blinking)
    }

    private fun processOpenApp(context: Context, body: String): String {
        val appName = body.substringAfter("#OPEN").trim()
        if (appName.isEmpty()) return i18n(R.string.rc_open_usage)
        val pm = context.packageManager
        val pkg = pm.getInstalledApplications(0).find { pm.getApplicationLabel(it).toString().contains(appName, ignoreCase = true) }
        return if (pkg != null) {
            val intent = pm.getLaunchIntentForPackage(pkg.packageName)
            if (intent != null) { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); i18n(R.string.rc_app_opened, appName) }
            else i18n(R.string.rc_app_start_failed)
        } else i18n(R.string.rc_app_not_found)
    }

    private suspend fun processLocation(context: Context): String {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return i18n(R.string.rc_no_location_permission)
        return withContext(Dispatchers.IO) {
            try {
                val client = LocationServices.getFusedLocationProviderClient(context)
                val lastLoc = Tasks.await(client.lastLocation, 5, TimeUnit.SECONDS)
                
                val finalLoc = if (lastLoc != null && (System.currentTimeMillis() - lastLoc.time) < 120000) {
                    lastLoc
                } else {
                    // Forceer een nieuwe locatie als de oude te oud is (> 2 min)
                    Tasks.await(client.getCurrentLocation(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, null), 15, TimeUnit.SECONDS)
                }

                if (finalLoc != null) "📍 ${i18n(R.string.rc_location)}: https://www.google.com/maps/search/?api=1&query=${finalLoc.latitude},${finalLoc.longitude}"
                else i18n(R.string.rc_location_unknown)
            } catch (e: Exception) { i18n(R.string.rc_location_error, e.message ?: e.javaClass.simpleName) }
        }
    }

    private fun processStatus(context: Context): String {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val dnd = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            when(nm.currentInterruptionFilter) {
                NotificationManager.INTERRUPTION_FILTER_ALL -> i18n(R.string.rc_off)
                NotificationManager.INTERRUPTION_FILTER_NONE -> i18n(R.string.rc_dnd_on)
                NotificationManager.INTERRUPTION_FILTER_PRIORITY, NotificationManager.INTERRUPTION_FILTER_ALARMS -> i18n(R.string.rc_dnd_priority)
                else -> i18n(R.string.rc_unknown)
            }
        } else "-"

        val silentEmoji = if(am.ringerMode != AudioManager.RINGER_MODE_NORMAL) "🔕" else "🔊"

        val ring = "${am.getStreamVolume(AudioManager.STREAM_RING)}/${am.getStreamMaxVolume(AudioManager.STREAM_RING)}"
        return "📊 ${i18n(R.string.rc_status)}:\n🔋 ${bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)}%\n$silentEmoji ${i18n(R.string.rc_volume)}: $ring\n🌙 ${i18n(R.string.rc_dnd)}: $dnd"
    }

    private suspend fun processStepsStatus(): String {
        val settings = LauncherApp.instance.settingsRepository.settingsFlow.first()
        val steps = settings.stepsToday
        val km = String.format("%.1f", steps * 0.00075)
        return "👣 ${i18n(R.string.rc_steps_today)}: $steps ($km km)"
    }

    private fun processBrightness(context: Context, body: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.System.canWrite(context)) return i18n(R.string.rc_no_write_settings)
        try {
            val input = body.split(" ").getOrNull(1)?.toInt()?.coerceIn(1, 10) ?: 10
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, (input * 25.5).toInt())
            return i18n(R.string.rc_brightness, input)
        } catch (e: Exception) { return i18n(R.string.rc_brightness_error) }
    }

    private fun processVolume(context: Context, body: String): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        try {
            val input = body.split(" ").getOrNull(1)?.toInt()?.coerceIn(0, 10) ?: 10
            am.setStreamVolume(AudioManager.STREAM_RING, (input * am.getStreamMaxVolume(AudioManager.STREAM_RING) / 10), 0)
            return i18n(R.string.rc_volume_level, input)
        } catch (e: Exception) { return i18n(R.string.rc_volume_error) }
    }

    private fun processPopupMessage(context: Context, body: String): String {
        val msg = body.substringAfter(" ", "").trim()
        if (msg.isEmpty()) return i18n(R.string.rc_message_usage)
        context.startActivity(com.seniorenlauncher.util.NavIntents.main(context).apply { 
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("NAVIGATE_TO", "alarm_trigger"); putExtra("ALARM_LABEL", msg); putExtra("isAgendaEvent", true); putExtra("agendaTitle", "BERICHT VAN BEHEERDER")
        })
        return i18n(R.string.rc_message_shown)
    }

    private fun processPing(context: Context): String {
        context.startActivity(com.seniorenlauncher.util.NavIntents.main(context).apply { 
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("NAVIGATE_TO", "alarm_trigger"); putExtra("ALARM_LABEL", i18n(R.string.rc_ping_text, i18n(R.string.begrepen))); putExtra("isAgendaEvent", true); putExtra("agendaTitle", i18n(R.string.rc_ping_title))
        })
        return i18n(R.string.rc_check_started)
    }

    private suspend fun processLockSettings(body: String): String {
        val lock = switchOn(body.uppercase(), true)
        LauncherApp.instance.settingsRepository.setSettingsLocked(lock)
        return i18n(if (lock) R.string.rc_settings_locked else R.string.rc_settings_open)
    }

    private suspend fun processChangePin(body: String): String {
        val newPin = body.substringAfter("#PIN").trim()
        if (!Regex("\\d{4}").matches(newPin)) return i18n(R.string.rc_pin_format)
        LauncherApp.instance.settingsRepository.setPinCode(newPin)
        return i18n(R.string.rc_pin_changed)
    }

    private suspend fun processAddContact(context: Context, body: String): String {
        val parts = body.split(" ").filter { it.isNotBlank() }
        if (parts.size < 3) return i18n(R.string.rc_contact_usage)
        LauncherApp.instance.database.contactDao().insert(QuickContact(name = parts[1], phoneNumber = parts[2], isSosContact = false))
        return i18n(R.string.rc_contact_added)
    }

    private suspend fun processStock(body: String): String {
        val parts = body.split(" ").filter { it.isNotBlank() }
        if (parts.size < 3) return i18n(R.string.rc_stock_usage)
        val dao = LauncherApp.instance.database.medicationDao()
        val med = dao.getAllSync().find { it.name.contains(parts[1], ignoreCase = true) }
        return if (med != null) { dao.update(med.copy(stockCount = parts[2].toIntOrNull() ?: 0)); i18n(R.string.rc_stock_updated) }
        else i18n(R.string.rc_not_found)
    }

    private suspend fun processAlarm(context: Context, body: String): String {
        val regex = Regex("#WEKKER\\s+(\\d{1,2})[:.,\\s]+(\\d{1,2})(?:\\s+(.*))?", RegexOption.IGNORE_CASE)
        val m = regex.find(body) ?: return "❌ #WEKKER 08:30"
        val h = m.groupValues[1].toInt(); val min = m.groupValues[2].toInt(); val l = m.groupValues[3].ifBlank { i18n(R.string.wekker) }
        if (h in 0..23 && min in 0..59) {
            val alarm = AlarmEntry(hour = h, minute = min, label = l, daysOfWeek = "1,2,3,4,5,6,7")
            val id = LauncherApp.instance.database.alarmDao().insert(alarm)
            AlarmScheduler.scheduleAlarm(context, alarm.copy(id = id))
            return i18n(R.string.rc_alarm_set, "$h:${String.format("%02d", min)}")
        }
        return i18n(R.string.rc_time_error)
    }

    private suspend fun processMedication(context: Context, body: String): String {
        val regex = Regex("#MEDICIJN\\s+(\\d{1,2})[:.,\\s]+(\\d{1,2})\\s+([^\\s]+)(?:\\s+(.*))?", RegexOption.IGNORE_CASE)
        val m = regex.find(body) ?: return i18n(R.string.rc_med_usage)
        val h = m.groupValues[1].toInt(); val min = m.groupValues[2].toInt(); val n = m.groupValues[3]; val d = m.groupValues[4].ifBlank { i18n(R.string.rc_one_pill) }
        if (h in 0..23 && min in 0..59) {
            val med = Medication(name = n, dose = d, times = String.format("%02d:%02d", h, min), stockCount = 30)
            val id = LauncherApp.instance.database.medicationDao().insert(med)
            MedicationAlarmScheduler.scheduleAlarms(context, med.copy(id = id))
            return i18n(R.string.rc_med_added)
        }
        return i18n(R.string.rc_time_error)
    }

    private suspend fun processCalendar(context: Context, body: String): String {
        val regex = Regex("#AGENDA\\s+(\\d{1,2})[-/.,\\s]+(\\d{1,2})\\s+(\\d{1,2})[:.,\\s]+(\\d{1,2})\\s+(.*)", RegexOption.IGNORE_CASE)
        val m = regex.find(body) ?: return i18n(R.string.rc_agenda_usage)
        val d = m.groupValues[1].toInt(); val mo = m.groupValues[2].toInt() - 1; val h = m.groupValues[3].toInt(); val mi = m.groupValues[4].toInt(); val t = m.groupValues[5]
        return try {
            val cal = Calendar.getInstance().apply { set(Calendar.MONTH, mo); set(Calendar.DAY_OF_MONTH, d); set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, mi); set(Calendar.SECOND, 0) }
            if (cal.timeInMillis < System.currentTimeMillis()) cal.add(Calendar.YEAR, 1)
            val v = ContentValues().apply { put(CalendarContract.Events.DTSTART, cal.timeInMillis); put(CalendarContract.Events.DTEND, cal.timeInMillis + 3600000); put(CalendarContract.Events.TITLE, t); put(CalendarContract.Events.CALENDAR_ID, getPrimaryCalendarId(context)); put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().id) }
            context.contentResolver.insert(CalendarContract.Events.CONTENT_URI, v)
            i18n(R.string.rc_event_added, t)
        } catch (e: Exception) { i18n(R.string.rc_agenda_error) }
    }

    private fun getPrimaryCalendarId(context: Context): Long {
        var firstId = 1L
        try {
            val projection = arrayOf(CalendarContract.Calendars._ID, CalendarContract.Calendars.IS_PRIMARY)
            context.contentResolver.query(CalendarContract.Calendars.CONTENT_URI, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idIdx = cursor.getColumnIndex(CalendarContract.Calendars._ID)
                    val priIdx = cursor.getColumnIndex(CalendarContract.Calendars.IS_PRIMARY)
                    firstId = cursor.getLong(idIdx)
                    do {
                        val id = cursor.getLong(idIdx)
                        if (priIdx != -1 && cursor.getInt(priIdx) == 1) return id
                    } while (cursor.moveToNext())
                }
            }
        } catch (e: Exception) { }
        return firstId
    }

    private fun sendHelpMessages(context: Context, source: CommandSource) {
        listOf(R.string.rc_help_0, R.string.rc_help_1, R.string.rc_help_2, R.string.rc_help_3, R.string.rc_help_4)
            .forEach { reply(context, source, i18n(it)) }
    }

    /** Sends a reply on the channel the command came in on. */
    fun reply(context: Context, source: CommandSource, message: String) {
        when (source) {
            is CommandSource.Sms -> smsReply(context, source.number, message)
            is CommandSource.Telegram -> com.seniorenlauncher.data.telegram.TelegramClient.sendText(source.chatId, message)
        }
    }

    private fun smsReply(context: Context, address: String, message: String) {
        try {
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.getSystemService(SmsManager::class.java) else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            val parts = smsManager.divideMessage(message)
            if (parts.size > 1) smsManager.sendMultipartTextMessage(address, null, parts, null, null)
            else smsManager.sendTextMessage(address, null, message, null, null)
        } catch (e: Exception) { Log.e(TAG, "SMS reply failed") }
    }
}
