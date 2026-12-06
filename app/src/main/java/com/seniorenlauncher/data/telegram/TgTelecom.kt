package com.seniorenlauncher.data.telegram

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telecom.CallAudioState
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log
import com.seniorenlauncher.ui.telegram.TelegramCallActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Telegram calls as real calls in Android's call system (self-managed ConnectionService), so the
 * phone knows a call is going on: a SIM call during a Telegram call gets busy/call-waiting handling,
 * Bluetooth headsets and car kits can answer/hang up, music pauses. Our own screen and ringing stay.
 *
 * Everything here is best-effort: if Telecom refuses (old phone, policy, another call), the
 * Telegram call itself goes on exactly as without it.
 */
object TgTelecom {
    private const val TAG = "TgCallManager"
    private const val ACCOUNT_ID = "telegram"
    const val EXTRA_USER_ID = "tg_user_id"

    @Volatile private var registered = false
    @Volatile var connection: TgConnection? = null
        internal set
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private fun handle(ctx: Context) = PhoneAccountHandle(ComponentName(ctx, TgConnectionService::class.java), ACCOUNT_ID)

    private fun telecom(ctx: Context) = ctx.getSystemService(TelecomManager::class.java)

    /** Registers the "Telegram" calling account once, and mirrors call state into the connection. */
    fun register(ctx: Context) {
        if (registered) return
        try {
            val account = PhoneAccount.builder(handle(ctx), "Telegram")
                .setCapabilities(PhoneAccount.CAPABILITY_SELF_MANAGED or PhoneAccount.CAPABILITY_SUPPORTS_VIDEO_CALLING or
                    PhoneAccount.CAPABILITY_VIDEO_CALLING)
                .setSupportedUriSchemes(listOf(PhoneAccount.SCHEME_TEL, PhoneAccount.SCHEME_SIP))
                .build()
            telecom(ctx)?.registerPhoneAccount(account)
            registered = true
            scope.launch { TgCallManager.current.collect { c -> mirror(c) } }
        } catch (e: Exception) {
            Log.w(TAG, "Telecom register", e)
        }
    }

    private fun uriFor(c: TgCall): Uri =
        c.phone.filter { it.isDigit() }.takeIf { it.isNotEmpty() }?.let { Uri.fromParts(PhoneAccount.SCHEME_TEL, "+$it", null) }
            ?: Uri.fromParts(PhoneAccount.SCHEME_SIP, "tg${c.userId}@telegram", null)

    /** Incoming Telegram call: tell Telecom (returns false if Telecom won't take it, e.g. during an emergency call). */
    fun reportIncoming(ctx: Context, c: TgCall): Boolean {
        register(ctx)
        if (!registered) return true
        return try {
            val tm = telecom(ctx) ?: return true
            if (!tm.isIncomingCallPermitted(handle(ctx))) {
                Log.i(TAG, "Telecom: incoming not permitted (another call)")
                return false
            }
            tm.addNewIncomingCall(handle(ctx), Bundle().apply {
                putParcelable(TelecomManager.EXTRA_INCOMING_CALL_ADDRESS, uriFor(c))
                putLong(EXTRA_USER_ID, c.userId)
            })
            true
        } catch (e: Exception) {
            Log.w(TAG, "Telecom incoming", e); true
        }
    }

    /** Outgoing Telegram call: tell Telecom (best-effort). */
    fun reportOutgoing(ctx: Context, c: TgCall) {
        register(ctx)
        if (!registered) return
        try {
            val tm = telecom(ctx) ?: return
            if (!tm.isOutgoingCallPermitted(handle(ctx))) return
            tm.placeCall(uriFor(c), Bundle().apply {
                putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle(ctx))
                putBundle(TelecomManager.EXTRA_OUTGOING_CALL_EXTRAS, Bundle().apply { putLong(EXTRA_USER_ID, c.userId) })
            })
        } catch (e: SecurityException) {
            Log.w(TAG, "Telecom outgoing", e)
        } catch (e: Exception) {
            Log.w(TAG, "Telecom outgoing", e)
        }
    }

    /** Speaker / earpiece through Telecom when a connection exists. */
    @Suppress("DEPRECATION")
    fun setSpeaker(on: Boolean) {
        try { connection?.setAudioRoute(if (on) CallAudioState.ROUTE_SPEAKER else CallAudioState.ROUTE_WIRED_OR_EARPIECE) } catch (_: Exception) {}
    }

    /** Keep the Telecom connection's state in step with our call. */
    private fun mirror(c: TgCall?) {
        val conn = connection ?: return
        try {
            when (val p = c?.phase) {
                null -> { conn.setDisconnected(DisconnectCause(DisconnectCause.LOCAL)); conn.destroy(); connection = null }
                is TgCallPhase.Outgoing -> conn.setDialing()
                TgCallPhase.Incoming -> conn.setRinging()
                TgCallPhase.Connecting, is TgCallPhase.Active -> if (conn.state != Connection.STATE_ACTIVE) conn.setActive()
                is TgCallPhase.Ended -> {
                    val cause = when {
                        c.endedLocally -> DisconnectCause.LOCAL
                        p.reason == TgCallEnd.Missed -> DisconnectCause.MISSED
                        p.reason == TgCallEnd.Busy -> DisconnectCause.BUSY
                        p.reason == TgCallEnd.Declined -> DisconnectCause.REJECTED
                        p.reason == TgCallEnd.Failed -> DisconnectCause.ERROR
                        else -> DisconnectCause.REMOTE
                    }
                    conn.setDisconnected(DisconnectCause(cause))
                    conn.destroy()
                    connection = null
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Telecom mirror", e)
        }
    }

    /** One Telegram call in Telecom; its buttons (headset, car, system) drive our call. */
    class TgConnection(private val ctx: Context) : Connection() {
        init {
            connectionProperties = PROPERTY_SELF_MANAGED
            audioModeIsVoip = true
            // No hold: when a SIM call is answered during a Telegram call, Telecom ends the Telegram call.
            connectionCapabilities = CAPABILITY_MUTE
        }

        override fun onAnswer() = answer()
        override fun onAnswer(videoState: Int) = answer()

        private fun answer() {
            // Answer through the call screen (it asks for the microphone and starts the call service).
            ctx.startActivity(Intent(ctx, TelegramCallActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(TelegramCallActivity.EXTRA_ANSWER, true))
        }

        override fun onReject() { TgCallManager.hangUp() }
        override fun onDisconnect() { TgCallManager.hangUp() }
        override fun onAbort() { TgCallManager.hangUp() }

        override fun onShowIncomingCallUi() {
            // Our own ringing and full-screen screen are already showing (TgCallManager.onIncoming).
        }
    }
}

/** Telecom entry point for the "Telegram" calling account. */
class TgConnectionService : ConnectionService() {

    private fun newConnection(request: ConnectionRequest?, incoming: Boolean): Connection {
        val c = TgTelecom.TgConnection(applicationContext)
        val call = TgCallManager.current.value
        c.setAddress(request?.address, TelecomManager.PRESENTATION_ALLOWED)
        call?.name?.takeIf { it.isNotBlank() }?.let { c.setCallerDisplayName(it, TelecomManager.PRESENTATION_ALLOWED) }
        c.setVideoState(request?.videoState ?: 0)
        if (incoming) c.setRinging() else c.setDialing()
        TgTelecom.connection = c
        return c
    }

    override fun onCreateIncomingConnection(account: PhoneAccountHandle?, request: ConnectionRequest?): Connection =
        newConnection(request, incoming = true)

    override fun onCreateOutgoingConnection(account: PhoneAccountHandle?, request: ConnectionRequest?): Connection =
        newConnection(request, incoming = false)

    override fun onCreateIncomingConnectionFailed(account: PhoneAccountHandle?, request: ConnectionRequest?) {
        Log.i("TgCallManager", "Telecom refused incoming Telegram call: decline as busy")
        if (TgCallManager.current.value?.phase == TgCallPhase.Incoming) TgCallManager.hangUp()
    }

    override fun onCreateOutgoingConnectionFailed(account: PhoneAccountHandle?, request: ConnectionRequest?) {
        Log.i("TgCallManager", "Telecom refused outgoing Telegram call (call goes on without it)")
    }
}
