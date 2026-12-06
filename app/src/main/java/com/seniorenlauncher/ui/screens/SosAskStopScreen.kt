package com.seniorenlauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seniorenlauncher.R
import com.seniorenlauncher.service.SOSService
import com.seniorenlauncher.util.i18n
import kotlinx.coroutines.delay

/**
 * The senior hung up an SOS call before anyone answered: ask whether to stop. Without an answer the
 * SOS keeps calling when the countdown runs out (someone who can't answer may need help most).
 */
@Composable
fun SosAskStopScreen(deadlineMs: Long) {
    val context = LocalContext.current
    var left by remember { mutableIntStateOf(SOSService.ASK_SECONDS) }
    LaunchedEffect(deadlineMs) {
        while (true) {
            left = ((deadlineMs - System.currentTimeMillis() + 999) / 1000).toInt().coerceAtLeast(0)
            if (left == 0) break
            delay(250)
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            i18n(R.string.sos_ask_stop_title), color = Color.White, fontSize = 36.sp, lineHeight = 42.sp,
            fontWeight = FontWeight.Black, textAlign = TextAlign.Center
        )
        Text(
            i18n(R.string.sos_ask_stop_text, left), color = Color.White.copy(alpha = 0.85f), fontSize = 22.sp,
            lineHeight = 28.sp, textAlign = TextAlign.Center
        )
        Text("$left", color = Color(0xFFF87171), fontSize = 72.sp, fontWeight = FontWeight.Black)
        Button(
            onClick = { SOSService.imSafe(context) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = Color.White),
            shape = RoundedCornerShape(40.dp)
        ) {
            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(12.dp))
            Text(i18n(R.string.ik_ben_veilig), fontSize = 26.sp, fontWeight = FontWeight.Black)
        }
        Button(
            onClick = { SOSService.keepCalling() },
            modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C), contentColor = Color.White),
            shape = RoundedCornerShape(40.dp)
        ) {
            Icon(Icons.Default.Call, null, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(12.dp))
            Text(i18n(R.string.sos_keep_calling), fontSize = 26.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(24.dp))
    }
}
