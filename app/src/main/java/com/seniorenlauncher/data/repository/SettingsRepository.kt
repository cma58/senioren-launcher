package com.seniorenlauncher.data.repository

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.seniorenlauncher.data.model.AppTheme
import com.seniorenlauncher.data.model.AppSettings
import com.seniorenlauncher.data.model.LayoutType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.util.Calendar

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val THEME = stringPreferencesKey("theme")
        val LAYOUT = stringPreferencesKey("layout")
        val FONT_SIZE = intPreferencesKey("font_size")
        val LANGUAGE = stringPreferencesKey("language")
        val NIGHT_MODE_AUTO = booleanPreferencesKey("night_mode_auto")
        val FALL_DETECTION = booleanPreferencesKey("fall_detection")
        val BATTERY_ALERT = booleanPreferencesKey("battery_alert")
        val CHARGING_REMINDER = booleanPreferencesKey("charging_reminder")
        val SCAM_PROTECTION = booleanPreferencesKey("scam_protection")
        /** Old plain-text PIN: only read once, to convert it to [PIN_HASH]. */
        val PIN_CODE = stringPreferencesKey("pin_code")
        /** "p1$iterations$salt$hash" (PBKDF2-HMAC-SHA256); absent = no PIN chosen yet (factory PIN [DEFAULT_PIN]). */
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_FAILS = intPreferencesKey("pin_fails")
        val PIN_LOCKED_UNTIL = longPreferencesKey("pin_locked_until")
        const val DEFAULT_PIN = "1234"
        private const val PIN_ITERATIONS = 20_000
        /** Wrong PINs before the keypad waits; the wait doubles from 30 s up to 15 min. */
        private const val PIN_FREE_TRIES = 5
        val SETTINGS_LOCKED = booleanPreferencesKey("settings_locked")
        val VISIBLE_APPS = stringPreferencesKey("visible_apps")
        val APP_MAPPINGS = stringPreferencesKey("app_mappings")
        val APP_ORDER = stringPreferencesKey("app_order")
        val HAS_COMPLETED_SETUP = booleanPreferencesKey("has_completed_setup")
        val PRIVACY_ACCEPTED = booleanPreferencesKey("privacy_accepted")
        val USER_PHONE_NUMBER = stringPreferencesKey("user_phone_number")
        val SOS_PHONE_NUMBER = stringPreferencesKey("sos_phone_number")
        val STEPS_TODAY = intPreferencesKey("steps_today")
        val LAST_SENSOR_VALUE = floatPreferencesKey("last_sensor_value")
        val LAST_STEPS_UPDATE_DAY = intPreferencesKey("last_steps_update_day")
        val TELEGRAM_CALLS_ALL = booleanPreferencesKey("telegram_calls_all")
        val TELEGRAM_CALLS_INTERNATIONAL = booleanPreferencesKey("telegram_calls_international")
        val RESTART_SETUP_ON_REBOOT = booleanPreferencesKey("restart_setup_on_reboot")
        val LAST_BOOT_ID = androidx.datastore.preferences.core.stringPreferencesKey("last_boot_id")
        val TELEGRAM_PHOTOS = booleanPreferencesKey("telegram_photos")
        val AUTO_ANSWER_STARRED = booleanPreferencesKey("auto_answer_starred")
        val TIDY_SCREEN_OFF = booleanPreferencesKey("tidy_screen_off")
        val KEEP_OPEN_APPS = stringPreferencesKey("keep_open_apps")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_YEAR)
        val lastUpdateDay = prefs[LAST_STEPS_UPDATE_DAY] ?: -1
        
        AppSettings(
            theme = try { AppTheme.valueOf(prefs[THEME] ?: AppTheme.CLASSIC.name) } catch(e: Exception) { AppTheme.CLASSIC },
            layout = try { LayoutType.valueOf(prefs[LAYOUT] ?: LayoutType.GRID_2x3.name) } catch(e: Exception) { LayoutType.GRID_2x3 },
            fontSize = prefs[FONT_SIZE] ?: 18,
            language = prefs[LANGUAGE] ?: com.seniorenlauncher.util.LocaleHelper.default(),
            nightModeAuto = prefs[NIGHT_MODE_AUTO] ?: true,
            fallDetectionEnabled = prefs[FALL_DETECTION] ?: false,
            batteryAlertEnabled = prefs[BATTERY_ALERT] ?: true,
            chargingReminderEnabled = prefs[CHARGING_REMINDER] ?: true,
            scamProtectionEnabled = prefs[SCAM_PROTECTION] ?: false,
            pinIsSet = prefs[PIN_HASH] != null || prefs[PIN_CODE].let { it != null && it != DEFAULT_PIN },
            settingsLocked = prefs[SETTINGS_LOCKED] ?: false,
            appOrder = prefs[APP_ORDER]?.split(",")?.filter { it.isNotEmpty() } ?: emptyList(),
            visibleApps = prefs[VISIBLE_APPS]?.split(",")?.filter { it.isNotEmpty() }?.toSet() ?: AppSettings().visibleApps,
            appMappings = prefs[APP_MAPPINGS]?.let { jsonStr ->
                try {
                    val json = JSONObject(jsonStr)
                    val map = mutableMapOf<String, String>()
                    json.keys().forEach { key -> map[key] = json.getString(key) }
                    map
                } catch(e: Exception) { emptyMap<String, String>() }
            } ?: emptyMap(),
            hasCompletedSetup = prefs[HAS_COMPLETED_SETUP] ?: false,
            privacyAccepted = prefs[PRIVACY_ACCEPTED] ?: false,
            userPhoneNumber = prefs[USER_PHONE_NUMBER],
            stepsToday = if (currentDay == lastUpdateDay) (prefs[STEPS_TODAY] ?: 0) else 0,
            telegramCallsAll = prefs[TELEGRAM_CALLS_ALL] ?: false,
            telegramCallsInternational = prefs[TELEGRAM_CALLS_INTERNATIONAL] ?: true,
            restartSetupOnReboot = prefs[RESTART_SETUP_ON_REBOOT] ?: false,
            telegramPhotos = prefs[TELEGRAM_PHOTOS] ?: true,
            autoAnswerStarred = prefs[AUTO_ANSWER_STARRED] ?: false,
            tidyOnScreenOff = prefs[TIDY_SCREEN_OFF] ?: true,
            keepOpenApps = prefs[KEEP_OPEN_APPS]?.split(",")?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
        )
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val current = settingsFlow.first()
        val updated = transform(current)
        context.dataStore.edit { prefs ->
            prefs[THEME] = updated.theme.name
            prefs[LAYOUT] = updated.layout.name
            prefs[FONT_SIZE] = updated.fontSize
            prefs[LANGUAGE] = updated.language
            prefs[NIGHT_MODE_AUTO] = updated.nightModeAuto
            prefs[FALL_DETECTION] = updated.fallDetectionEnabled
            prefs[BATTERY_ALERT] = updated.batteryAlertEnabled
            prefs[CHARGING_REMINDER] = updated.chargingReminderEnabled
            prefs[SCAM_PROTECTION] = updated.scamProtectionEnabled
            prefs[SETTINGS_LOCKED] = updated.settingsLocked
            prefs[VISIBLE_APPS] = updated.visibleApps.joinToString(",")
            prefs[HAS_COMPLETED_SETUP] = updated.hasCompletedSetup
            prefs[PRIVACY_ACCEPTED] = updated.privacyAccepted
            if (updated.userPhoneNumber != null) prefs[USER_PHONE_NUMBER] = updated.userPhoneNumber
            prefs[TELEGRAM_CALLS_ALL] = updated.telegramCallsAll
            prefs[TELEGRAM_CALLS_INTERNATIONAL] = updated.telegramCallsInternational
            prefs[RESTART_SETUP_ON_REBOOT] = updated.restartSetupOnReboot
            prefs[TELEGRAM_PHOTOS] = updated.telegramPhotos
            prefs[AUTO_ANSWER_STARRED] = updated.autoAnswerStarred
            prefs[TIDY_SCREEN_OFF] = updated.tidyOnScreenOff
            prefs[KEEP_OPEN_APPS] = updated.keepOpenApps.joinToString(",")
        }
    }

    suspend fun setTelegramPhotos(enabled: Boolean) {
        context.dataStore.edit { it[TELEGRAM_PHOTOS] = enabled }
    }

    suspend fun setTidyOnScreenOff(enabled: Boolean) {
        context.dataStore.edit { it[TIDY_SCREEN_OFF] = enabled }
    }

    suspend fun setKeepOpenApps(apps: Set<String>) {
        context.dataStore.edit { it[KEEP_OPEN_APPS] = apps.joinToString(",") }
    }

    suspend fun setAutoAnswerStarred(enabled: Boolean) {
        context.dataStore.edit { it[AUTO_ANSWER_STARRED] = enabled }
    }

    suspend fun setTelegramCallsAll(enabled: Boolean) {
        context.dataStore.edit { it[TELEGRAM_CALLS_ALL] = enabled }
    }

    suspend fun setTelegramCallsInternational(enabled: Boolean) {
        context.dataStore.edit { it[TELEGRAM_CALLS_INTERNATIONAL] = enabled }
    }

    suspend fun setRestartSetupOnReboot(enabled: Boolean) {
        context.dataStore.edit { it[RESTART_SETUP_ON_REBOOT] = enabled }
    }

    /**
     * Called when the app process starts. On the first start after a reboot, if "restart the setup after
     * reboot" is armed: clears the flag and sends the launcher back into the setup wizard. Done at
     * process start (not on BOOT_COMPLETED, which arrives up to a minute after the home screen shows).
     */
    suspend fun consumeRestartSetupOnReboot(): Boolean {
        val boot = currentBootId()
        var fired = false
        context.dataStore.edit { prefs ->
            val last = prefs[LAST_BOOT_ID]
            if (last == boot) return@edit
            prefs[LAST_BOOT_ID] = boot
            // First start of this version: only remember the boot (no way to tell whether it is new).
            if (last != null && prefs[RESTART_SETUP_ON_REBOOT] == true) {
                prefs[RESTART_SETUP_ON_REBOOT] = false
                prefs[HAS_COMPLETED_SETUP] = false
                prefs.remove(USER_PHONE_NUMBER)
                fired = true
            }
        }
        return fired
    }

    /** Identifies this boot: Android's boot counter, else the boot time to the minute. */
    private fun currentBootId(): String {
        val count = try {
            android.provider.Settings.Global.getInt(context.contentResolver, android.provider.Settings.Global.BOOT_COUNT, -1)
        } catch (_: Exception) { -1 }
        if (count >= 0) return "c$count"
        return "t" + (System.currentTimeMillis() - android.os.SystemClock.elapsedRealtime()) / 60_000
    }

    val sosPhoneNumberFlow: Flow<String?> = context.dataStore.data.map { it[SOS_PHONE_NUMBER] }

    suspend fun setPrivacyAccepted(accepted: Boolean) {
        context.dataStore.edit { it[PRIVACY_ACCEPTED] = accepted }
    }

    suspend fun setSosPhoneNumber(number: String?) {
        context.dataStore.edit {
            if (number == null) it.remove(SOS_PHONE_NUMBER)
            else it[SOS_PHONE_NUMBER] = number
        }
    }

    suspend fun setTheme(theme: AppTheme) {
        context.dataStore.edit { it[THEME] = theme.name }
    }

    suspend fun setLayout(layout: LayoutType) {
        context.dataStore.edit { it[LAYOUT] = layout.name }
    }

    suspend fun setFontSize(size: Int) {
        context.dataStore.edit { it[FONT_SIZE] = size }
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[LANGUAGE] = lang }
    }

    suspend fun setNightModeAuto(enabled: Boolean) {
        context.dataStore.edit { it[NIGHT_MODE_AUTO] = enabled }
    }

    suspend fun setFallDetection(enabled: Boolean) {
        context.dataStore.edit { it[FALL_DETECTION] = enabled }
    }

    suspend fun setBatteryAlert(enabled: Boolean) {
        context.dataStore.edit { it[BATTERY_ALERT] = enabled }
    }

    suspend fun setChargingReminder(enabled: Boolean) {
        context.dataStore.edit { it[CHARGING_REMINDER] = enabled }
    }

    suspend fun setPinCode(pin: String) {
        val hash = hashPin(pin)
        context.dataStore.edit {
            it[PIN_HASH] = hash
            it.remove(PIN_CODE)
            it.remove(PIN_FAILS)
            it.remove(PIN_LOCKED_UNTIL)
        }
    }

    /** True once the helper chose a PIN (in the setup, in Settings or by SMS #PIN). */
    suspend fun isPinSet(): Boolean = settingsFlow.first().pinIsSet

    /** Is this the PIN? Without a chosen PIN the factory PIN [DEFAULT_PIN] opens the settings. No attempt limit: see [checkPin]. */
    suspend fun pinMatches(pin: String): Boolean {
        val stored = storedPinHash() ?: return pin == DEFAULT_PIN
        return verifyPin(pin, stored)
    }

    sealed class PinCheck {
        object Ok : PinCheck()
        object Wrong : PinCheck()
        /** Too many wrong PINs: the keypad waits [seconds]. */
        data class Locked(val seconds: Int) : PinCheck()
    }

    /** PIN typed on the phone: after [PIN_FREE_TRIES] wrong ones, each next try waits longer (kept across restarts). */
    suspend fun checkPin(pin: String): PinCheck {
        val now = System.currentTimeMillis()
        val until = context.dataStore.data.first()[PIN_LOCKED_UNTIL] ?: 0L
        if (until > now) return PinCheck.Locked(((until - now + 999) / 1000).toInt())
        if (pinMatches(pin)) {
            context.dataStore.edit { it.remove(PIN_FAILS); it.remove(PIN_LOCKED_UNTIL) }
            return PinCheck.Ok
        }
        var wait = 0
        context.dataStore.edit {
            val fails = (it[PIN_FAILS] ?: 0) + 1
            it[PIN_FAILS] = fails
            if (fails >= PIN_FREE_TRIES) {
                wait = minOf(30 shl minOf(fails - PIN_FREE_TRIES, 5), 15 * 60)
                it[PIN_LOCKED_UNTIL] = now + wait * 1000L
            }
        }
        return if (wait > 0) PinCheck.Locked(wait) else PinCheck.Wrong
    }

    /** The stored hash; converts an old plain-text PIN on first use (a never-changed "1234" counts as not chosen). */
    private suspend fun storedPinHash(): String? {
        val prefs = context.dataStore.data.first()
        prefs[PIN_HASH]?.let { return it }
        val old = prefs[PIN_CODE] ?: return null
        if (old == DEFAULT_PIN) { context.dataStore.edit { it.remove(PIN_CODE) }; return null }
        val hash = hashPin(old)
        context.dataStore.edit { it[PIN_HASH] = hash; it.remove(PIN_CODE) }
        return hash
    }

    /** Called at app start: removes the plain-text PIN from storage. */
    suspend fun migratePin() { storedPinHash() }

    private suspend fun hashPin(pin: String): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
        val salt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
        "p1$" + PIN_ITERATIONS + "$" + b64(salt) + "$" + b64(pbkdf2(pin, salt, PIN_ITERATIONS))
    }

    private suspend fun verifyPin(pin: String, stored: String): Boolean = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
        val parts = stored.split('$')
        if (parts.size != 4 || parts[0] != "p1") return@withContext false
        val iterations = parts[1].toIntOrNull() ?: return@withContext false
        val salt = android.util.Base64.decode(parts[2], android.util.Base64.NO_WRAP)
        val expected = android.util.Base64.decode(parts[3], android.util.Base64.NO_WRAP)
        java.security.MessageDigest.isEqual(pbkdf2(pin, salt, iterations), expected)
    }

    private fun pbkdf2(pin: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = javax.crypto.spec.PBEKeySpec(pin.toCharArray(), salt, iterations, 256)
        return try {
            javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally { spec.clearPassword() }
    }

    private fun b64(bytes: ByteArray) = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)

    suspend fun setSettingsLocked(locked: Boolean) {
        context.dataStore.edit { it[SETTINGS_LOCKED] = locked }
    }

    suspend fun setVisibleApps(apps: Set<String>) {
        context.dataStore.edit { it[VISIBLE_APPS] = apps.joinToString(",") }
    }

    suspend fun setAppOrder(order: List<String>) {
        context.dataStore.edit { it[APP_ORDER] = order.joinToString(",") }
    }

    suspend fun setAppMappings(mappings: Map<String, String>) {
        val json = JSONObject(mappings)
        context.dataStore.edit { it[APP_MAPPINGS] = json.toString() }
    }

    suspend fun setHasCompletedSetup(completed: Boolean) {
        context.dataStore.edit { it[HAS_COMPLETED_SETUP] = completed }
    }

    suspend fun setUserPhoneNumber(number: String?) {
        context.dataStore.edit {
            if (number == null) it.remove(USER_PHONE_NUMBER)
            else it[USER_PHONE_NUMBER] = number
        }
    }

    suspend fun updateSteps(sensorValue: Float) {
        context.dataStore.edit { prefs ->
            val calendar = Calendar.getInstance()
            val today = calendar.get(Calendar.DAY_OF_YEAR)
            val lastUpdateDay = prefs[LAST_STEPS_UPDATE_DAY] ?: -1
            val lastSensorValue = prefs[LAST_SENSOR_VALUE] ?: sensorValue
            
            var currentSteps = prefs[STEPS_TODAY] ?: 0
            
            if (today != lastUpdateDay) {
                // Nieuwe dag: reset
                currentSteps = 0
                prefs[LAST_STEPS_UPDATE_DAY] = today
            } else {
                // Zelfde dag: bereken verschil
                val diff = sensorValue - lastSensorValue
                if (diff > 0) {
                    currentSteps += diff.toInt()
                } else if (diff < 0) {
                    // Waarschijnlijk reboot: voeg de volledige nieuwe sensorwaarde toe
                    currentSteps += sensorValue.toInt()
                }
            }
            
            prefs[STEPS_TODAY] = currentSteps
            prefs[LAST_SENSOR_VALUE] = sensorValue
        }
    }
}