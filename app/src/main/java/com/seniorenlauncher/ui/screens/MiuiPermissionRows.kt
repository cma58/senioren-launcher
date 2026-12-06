package com.seniorenlauncher.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.seniorenlauncher.R
import com.seniorenlauncher.util.Miui
import com.seniorenlauncher.util.i18n

/** Xiaomi's own permissions, re-checked when the user comes back from MIUI's settings. */
data class MiuiState(val autostart: Boolean?, val popups: Boolean?) {
    /** False only when a permission is known to be off (unknown never blocks). */
    val ok get() = autostart != false && popups != false
}

@Composable
fun rememberMiuiState(): MiuiState {
    val context = LocalContext.current
    var state by remember { mutableStateOf(MiuiState(Miui.autostartAllowed(context), Miui.popupsAllowed(context))) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) state = MiuiState(Miui.autostartAllowed(context), Miui.popupsAllowed(context))
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }
    return state
}

/**
 * Autostart + pop-ups/lock screen rows (Xiaomi only; nothing on other phones).
 * [onlyMissing]: hide rows that are already allowed (Settings shows only what needs fixing).
 */
@Composable
fun MiuiPermissionRows(state: MiuiState, isSenior: Boolean, onlyMissing: Boolean = false) {
    val context = LocalContext.current
    if (!Miui.isMiui(context)) return
    Column {
        if (!(onlyMissing && state.autostart != false)) {
            PermissionRow(
                title = i18n(R.string.miui_autostart),
                description = i18n(R.string.miui_autostart_desc),
                isGranted = state.autostart == true,
                icon = Icons.Default.RestartAlt,
                isSenior = isSenior,
                onClick = { Miui.openAutostart(context) }
            )
            Spacer(Modifier.height(16.dp))
        }
        if (!(onlyMissing && state.popups != false)) {
            PermissionRow(
                title = i18n(R.string.miui_popups),
                description = i18n(R.string.miui_popups_desc),
                isGranted = state.popups == true,
                icon = Icons.Default.Layers,
                isSenior = isSenior,
                onClick = { Miui.openOtherPermissions(context) }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
