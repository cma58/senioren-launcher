package com.seniorenlauncher.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seniorenlauncher.R
import com.seniorenlauncher.data.model.AppSettings
import com.seniorenlauncher.util.AppLauncher
import com.seniorenlauncher.util.InstalledApp
import com.seniorenlauncher.util.Tidy
import com.seniorenlauncher.util.TidyAi
import com.seniorenlauncher.util.i18n
import kotlinx.coroutines.delay

/** Setup wizard step "Tidy up": the same controls as in Settings, with a Next button that stays visible. */
@Composable
fun TidySetupScreen(onNext: () -> Unit, settingsVm: SettingsViewModel) {
    val settings by settingsVm.settings.collectAsState()
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 24.dp)
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                i18n(R.string.tidy_title),
                fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            TidySettingsGroup(
                settings = settings,
                onToggleTidy = { settingsVm.toggleTidy() },
                onSetKeepOpenApps = { settingsVm.setKeepOpenApps(it) }
            )
            Spacer(Modifier.height(16.dp))
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(70.dp),
            shape = RoundedCornerShape(20.dp)
        ) { Text(i18n(R.string.volgende_2), fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(16.dp))
    }
}

/** Settings group "Tidy up": close idle apps when the screen is off. */
@Composable
fun TidySettingsGroup(
    settings: AppSettings,
    onToggleTidy: () -> Unit,
    onSetKeepOpenApps: (Set<String>) -> Unit
) {
    val context = LocalContext.current
    val hint: @Composable (String) -> Unit = {
        Text(it, fontSize = 14.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    // Re-check the accessibility switch while this screen is shown (the helper comes back from Android's settings).
    var allowed by remember { mutableStateOf(Tidy.accessibilityEnabled(context)) }
    LaunchedEffect(Unit) {
        while (true) { allowed = Tidy.accessibilityEnabled(context); delay(1500) }
    }
    val ai by TidyAi.state.collectAsState()
    var showPicker by remember { mutableStateOf(false) }

    SettingsGroup(title = i18n(R.string.tidy_title), icon = Icons.Default.CleaningServices) {
        SettToggle(i18n(R.string.tidy_toggle), settings.tidyOnScreenOff) { onToggleTidy() }
        hint(i18n(R.string.tidy_hint))
        if (settings.tidyOnScreenOff) {
            Spacer(Modifier.height(12.dp))
            if (allowed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF22C55E), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(i18n(R.string.tidy_allowed), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
            } else {
                Button(
                    onClick = {
                        try {
                            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    shape = RoundedCornerShape(20.dp)
                ) { Text(i18n(R.string.tidy_allow), fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(6.dp))
                hint(i18n(R.string.tidy_allow_hint))
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    // Sideloaded apps: Android 13+ greys out the switch until "Allow restricted settings".
                    Spacer(Modifier.height(6.dp))
                    Text(
                        i18n(R.string.tidy_setup_restricted),
                        modifier = Modifier.clickable {
                            try {
                                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    android.net.Uri.fromParts("package", context.packageName, null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (_: Exception) {}
                        },
                        fontSize = 14.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            SettRow(i18n(R.string.tidy_keep, settings.keepOpenApps.size)) { showPicker = true }
            hint(i18n(R.string.tidy_keep_hint))
            Spacer(Modifier.height(12.dp))
            hint(
                when (ai) {
                    TidyAi.State.Available -> i18n(R.string.tidy_ai_nano)
                    TidyAi.State.Downloading -> i18n(R.string.tidy_ai_downloading)
                    else -> i18n(R.string.tidy_ai_rules)
                }
            )
            Spacer(Modifier.height(12.dp))
            hint(i18n(R.string.tidy_chrome))
        }
    }

    if (showPicker) {
        KeepOpenPicker(
            selected = settings.keepOpenApps,
            onDone = { onSetKeepOpenApps(it); showPicker = false },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun KeepOpenPicker(selected: Set<String>, onDone: (Set<String>) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<InstalledApp>?>(null) }
    var chosen by remember { mutableStateOf(selected) }
    LaunchedEffect(Unit) { apps = AppLauncher.getInstalledApps(context) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(i18n(R.string.tidy_keep_title), fontSize = 22.sp, fontWeight = FontWeight.Black) },
        text = {
            val list = apps
            if (list == null) {
                Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                // Chosen apps first, so the helper sees at a glance what is pinned.
                val sorted = remember(list) { list.sortedBy { if (it.packageName in selected) 0 else 1 } }
                LazyColumn(Modifier.heightIn(max = 460.dp)) {
                    items(sorted, key = { it.packageName }) { app ->
                        val on = app.packageName in chosen
                        Row(
                            Modifier.fillMaxWidth()
                                .clickable { chosen = if (on) chosen - app.packageName else chosen + app.packageName }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = on, onCheckedChange = { chosen = if (on) chosen - app.packageName else chosen + app.packageName })
                            Spacer(Modifier.width(8.dp))
                            Text(app.name, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onDone(chosen) }, modifier = Modifier.heightIn(min = 56.dp)) {
                Text(i18n(R.string.tidy_done), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    )
}
