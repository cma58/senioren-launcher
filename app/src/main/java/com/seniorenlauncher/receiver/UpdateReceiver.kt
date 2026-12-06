package com.seniorenlauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.util.Log
import com.seniorenlauncher.remote.UpgradeRequest
import com.seniorenlauncher.util.UpdateManager

/** Result of an update install session started by [UpdateManager.downloadAndInstall]. */
class UpdateReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_INSTALL_STATUS = "com.seniorenlauncher.UPDATE_INSTALL_STATUS"
        private const val TAG = "UpdateManager"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INSTALL_STATUS) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                Log.i(TAG, "install: waiting for the user to tap Update")
                val confirm = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                    else @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_INTENT)
                confirm?.let { UpdateManager.askUser(context, it) }
                UpgradeRequest.report(context, com.seniorenlauncher.util.i18n(com.seniorenlauncher.R.string.rc_upgrade_wait_tap), done = false)
            }
            PackageInstaller.STATUS_SUCCESS -> {
                Log.i(TAG, "install: done")
                UpgradeRequest.reportIfUpgraded(context)
            }
            // Refused by the phone (a maker's restriction such as Xiaomi's), not by the user (who gets
            // "User rejected…"): try the phone's installer screen instead.
            PackageInstaller.STATUS_FAILURE_BLOCKED,
            PackageInstaller.STATUS_FAILURE_ABORTED.takeIf { intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)?.contains("Permission denied") == true } -> {
                Log.w(TAG, "install failed ($status): ${intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)}; trying the phone's installer")
                UpdateManager.installWithSystemInstaller(context)
                UpgradeRequest.report(context, com.seniorenlauncher.util.i18n(com.seniorenlauncher.R.string.rc_upgrade_wait_tap), done = false)
            }
            else -> {
                val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                Log.w(TAG, "install failed ($status): $msg")
                UpgradeRequest.report(context, com.seniorenlauncher.util.i18n(com.seniorenlauncher.R.string.rc_upgrade_failed, msg ?: status.toString()), done = true)
            }
        }
    }
}
