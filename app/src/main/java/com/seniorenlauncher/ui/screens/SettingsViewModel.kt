package com.seniorenlauncher.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.data.model.*
import com.seniorenlauncher.service.FallDetectionService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {
    private val repository = LauncherApp.instance.settingsRepository

    val settings: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun updateTheme(t: AppTheme) {
        viewModelScope.launch { repository.setTheme(t) }
    }

    fun updateLayout(l: LayoutType) {
        viewModelScope.launch { repository.setLayout(l) }
    }

    fun updateFontSize(s: Int) {
        viewModelScope.launch { repository.setFontSize(s) }
    }

    fun updateLanguage(l: String) {
        viewModelScope.launch { repository.setLanguage(l) }
    }

    fun toggleNightMode() {
        viewModelScope.launch { repository.setNightModeAuto(!settings.value.nightModeAuto) }
    }

    fun toggleFallDetection() {
        viewModelScope.launch {
            val newValue = !settings.value.fallDetectionEnabled
            repository.setFallDetection(newValue)
            
            val context = LauncherApp.instance.applicationContext
            val intent = Intent(context, FallDetectionService::class.java)
            if (newValue) {
                if (hasFallDetectionPermissions(context)) {
                    try {
                        context.startForegroundService(intent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        // Revert setting if service failed to start (e.g. background restriction)
                        repository.setFallDetection(false)
                    }
                }
            } else {
                context.stopService(intent)
            }
        }
    }

    private fun hasFallDetectionPermissions(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.FOREGROUND_SERVICE_HEALTH) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }

    fun toggleScamProtection() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(scamProtectionEnabled = !it.scamProtectionEnabled) }
        }
    }

    fun toggleBatteryAlert() {
        viewModelScope.launch { repository.setBatteryAlert(!settings.value.batteryAlertEnabled) }
    }

    fun toggleDefaultLauncher() {
        // Handled in UI via intent
    }

    fun toggleChargingReminder() {
        viewModelScope.launch { repository.setChargingReminder(!settings.value.chargingReminderEnabled) }
    }
    
    fun setAppMapping(appId: String, packageName: String) {
        viewModelScope.launch {
            val m = settings.value.appMappings.toMutableMap()
            m[appId] = packageName
            repository.setAppMappings(m)
        }
    }

    fun addAppMappingsBulk(newMappings: Map<String, String>) {
        viewModelScope.launch {
            val m = settings.value.appMappings.toMutableMap()
            m.putAll(newMappings)
            repository.setAppMappings(m)
            
            val s = settings.value.visibleApps.toMutableSet()
            s.addAll(newMappings.keys)
            repository.setVisibleApps(s)
        }
    }

    /** Verplaats een tegel [delta] plaatsen (-1 = eerder, +1 = later) binnen de huidige volgorde. */
    fun moveApp(id: String, delta: Int, current: List<String>) {
        viewModelScope.launch {
            val l = current.toMutableList()
            val i = l.indexOf(id)
            val j = i + delta
            if (i < 0 || j !in l.indices) return@launch
            l.removeAt(i); l.add(j, id)
            repository.setAppOrder(l)
        }
    }

    fun updateVisibleApps(apps: Set<String>) {
        viewModelScope.launch {
            repository.setVisibleApps(apps)
        }
    }

    fun toggleAppVisibility(id: String) {
        viewModelScope.launch {
            val s = settings.value.visibleApps.toMutableSet()
            if (s.contains(id)) s.remove(id) else s.add(id)
            repository.setVisibleApps(s)
        }
    }

    fun lockSettings() {
        viewModelScope.launch { repository.setSettingsLocked(true) }
    }

    fun unlockSettings() {
        viewModelScope.launch { repository.setSettingsLocked(false) }
    }

    fun setPinCode(pin: String) {
        viewModelScope.launch { repository.setPinCode(pin) }
    }

    fun toggleTelegramCallsAll() {
        viewModelScope.launch { repository.setTelegramCallsAll(!settings.value.telegramCallsAll) }
    }

    fun toggleTelegramCallsInternational() {
        viewModelScope.launch { repository.setTelegramCallsInternational(!settings.value.telegramCallsInternational) }
    }

    fun toggleTelegramPhotos() {
        viewModelScope.launch { repository.setTelegramPhotos(!settings.value.telegramPhotos) }
    }

    fun toggleTidy() {
        viewModelScope.launch { repository.setTidyOnScreenOff(!settings.value.tidyOnScreenOff) }
    }

    fun setKeepOpenApps(apps: Set<String>) {
        viewModelScope.launch { repository.setKeepOpenApps(apps) }
    }

    fun toggleAutoAnswerStarred() {
        viewModelScope.launch {
            val on = !repository.settingsFlow.first().autoAnswerStarred
            repository.setAutoAnswerStarred(on)
            android.util.Log.i("TgCallManager", "auto-answer: setting switched ${if (on) "on" else "off"}")
        }
    }

    fun toggleRestartSetupOnReboot() {
        viewModelScope.launch { repository.setRestartSetupOnReboot(!settings.value.restartSetupOnReboot) }
    }

    fun completeSetup() {
        viewModelScope.launch { repository.setHasCompletedSetup(true) }
    }

    fun acceptPrivacy() {
        viewModelScope.launch { repository.setPrivacyAccepted(true) }
    }

    suspend fun checkPin(pin: String): com.seniorenlauncher.data.repository.SettingsRepository.PinCheck = repository.checkPin(pin)

    fun setUserPhoneNumber(number: String?) {
        viewModelScope.launch { repository.setUserPhoneNumber(number) }
    }
}
