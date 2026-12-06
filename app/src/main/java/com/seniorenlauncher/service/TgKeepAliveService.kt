package com.seniorenlauncher.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.MainActivity
import com.seniorenlauncher.R
import com.seniorenlauncher.data.telegram.TelegramClient
import com.seniorenlauncher.data.telegram.TgPush
import com.seniorenlauncher.util.i18n

/**
 * Keeps the built-in Telegram connected in the background (foreground service with a small,
 * silent notification), so Telegram calls and messages arrive while the screen is off. Not needed
 * when Firebase push is set up and registered with Telegram ([TgPush.active]).
 */
class TgKeepAliveService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val open = PendingIntent.getActivity(this, 0, com.seniorenlauncher.util.NavIntents.main(this), PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(this, LauncherApp.CH_TG_KEEPALIVE)
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle("Telegram")
            .setContentText(i18n(R.string.tg_keepalive_text))
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setVisibility(NotificationCompat.VISIBILITY_SECRET)
            .setContentIntent(open)
            .build()
        try {
            val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
            ServiceCompat.startForeground(this, NOTIF_ID, n, type)
        } catch (e: Exception) {
            Log.w(TAG, "startForeground", e)
            stopSelf()
            return START_NOT_STICKY
        }
        if (!TelegramClient.hasSession(this) || TgPush.active) {
            stopSelf()
            return START_NOT_STICKY
        }
        TelegramClient.start(this)
        return START_STICKY
    }

    companion object {
        private const val TAG = "TelegramClient"
        private const val NOTIF_ID = 47400

        /**
         * Start when signed in to Telegram and push isn't doing the job. Android only allows this
         * from the foreground or right after boot, so it's called from MainActivity and BootReceiver.
         */
        fun startIfNeeded(context: Context) {
            if (!TelegramClient.isConfigured || !TelegramClient.hasSession(context) || TgPush.active) return
            try {
                androidx.core.content.ContextCompat.startForegroundService(context, Intent(context, TgKeepAliveService::class.java))
            } catch (e: Exception) {
                Log.w(TAG, "keep-alive start", e)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, TgKeepAliveService::class.java))
        }
    }
}
