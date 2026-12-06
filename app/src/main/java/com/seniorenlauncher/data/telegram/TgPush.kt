package com.seniorenlauncher.data.telegram

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.seniorenlauncher.BuildConfig
import org.json.JSONObject

/**
 * Telegram push through Firebase Cloud Messaging (optional).
 *
 * Active only when the build has Firebase credentials (git-ignored `firebase.properties`, see
 * TELEGRAM.md) and the phone has Google Play services. The FCM token is registered with Telegram
 * (`registerDevice`); incoming pushes wake TDLib (`processPushNotification`). While push works,
 * the keep-alive service isn't needed.
 */
object TgPush {
    private const val TAG = "TelegramClient"

    val isConfigured: Boolean get() = BuildConfig.FIREBASE_APP_ID.isNotEmpty() && BuildConfig.FIREBASE_API_KEY.isNotEmpty()

    /** Registered with Telegram: pushes will wake us. */
    @Volatile var active = false
        private set

    /** Call at process start, so an FCM push can be handled even before anything else ran. */
    fun init(ctx: Context) { ensureFirebase(ctx.applicationContext) }

    private fun ensureFirebase(ctx: Context): Boolean {
        if (!isConfigured) return false
        return try {
            if (FirebaseApp.getApps(ctx).isEmpty()) {
                FirebaseApp.initializeApp(
                    ctx, FirebaseOptions.Builder()
                        .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                        .setApiKey(BuildConfig.FIREBASE_API_KEY)
                        .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                        .setGcmSenderId(BuildConfig.FIREBASE_SENDER_ID)
                        .build()
                )
            }
            true
        } catch (e: Exception) {
            Log.w(TAG, "Firebase init", e)
            false
        }
    }

    /** Called when Telegram is signed in: get the FCM token and give it to Telegram. */
    fun register(ctx: Context) {
        if (!ensureFirebase(ctx.applicationContext)) return
        try {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { t ->
                val token = if (t.isSuccessful) t.result else null
                if (token.isNullOrBlank()) { Log.w(TAG, "no FCM token", t.exception); return@addOnCompleteListener }
                registerToken(ctx.applicationContext, token)
            }
        } catch (e: Exception) {
            Log.w(TAG, "FCM token", e)
        }
    }

    internal fun registerToken(ctx: Context, token: String) {
        TelegramClient.request(
            JSONObject().put("@type", "registerDevice")
                .put("device_token", JSONObject().put("@type", "deviceTokenFirebaseCloudMessaging").put("token", token).put("encrypt", false))
                .put("other_user_ids", org.json.JSONArray())
        ) { r ->
            active = r.optString("@type") != "error"
            Log.i(TAG, "FCM registerDevice: ${if (active) "ok" else r.optString("message")}")
            if (active) com.seniorenlauncher.service.TgKeepAliveService.stop(ctx)
        }
    }

    /** A Telegram push arrived: start TDLib and let it fetch what's new (call, message). */
    internal fun onPush(ctx: Context, data: Map<String, String>) {
        TelegramClient.start(ctx.applicationContext)
        val payload = JSONObject(data as Map<*, *>).toString()
        TelegramClient.request(JSONObject().put("@type", "processPushNotification").put("payload", payload))
    }
}

/** FCM entry point (declared in the manifest; does nothing unless [TgPush.isConfigured]). */
class TgPushService : FirebaseMessagingService() {
    override fun onMessageReceived(message: RemoteMessage) {
        if (TgPush.isConfigured) TgPush.onPush(this, message.data)
    }

    override fun onNewToken(token: String) {
        if (TgPush.isConfigured && TelegramClient.hasSession(this)) {
            TelegramClient.start(applicationContext)
            TgPush.registerToken(applicationContext, token)
        }
    }
}
