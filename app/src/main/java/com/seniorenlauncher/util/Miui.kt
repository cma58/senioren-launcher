package com.seniorenlauncher.util

import android.app.AppOpsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log

/**
 * Xiaomi (MIUI / HyperOS) has its own permissions on top of Android's, which the normal permission
 * screens never show. Without them the launcher can't receive Telegram calls in the background:
 * - Autostart: once MIUI has stopped the launcher, nothing may start it again (keep-alive, push,
 *   boot, alarms are all refused: "process is not permitted to auto start"), so only the official
 *   Telegram app gets the call and opens its own call screen;
 * - "Display pop-up windows while running in the background" and "Show on lock screen": our call
 *   screen (and SOS/alarm screens) can't open over other apps or the lock screen.
 */
object Miui {
    private const val TAG = "Miui"
    private const val OP_AUTO_START = 10008
    private const val OP_SHOW_WHEN_LOCKED = 10020
    private const val OP_BACKGROUND_START_ACTIVITY = 10021
    private const val SECURITY_CENTER = "com.miui.securitycenter"

    fun isMiui(context: Context): Boolean =
        Build.MANUFACTURER.lowercase().let { it == "xiaomi" || it == "redmi" || it == "poco" } ||
            try { context.packageManager.getPackageInfo(SECURITY_CENTER, 0); true } catch (_: Exception) { false }

    /** MIUI op allowed? null when it can't be checked (not MIUI, or the check is blocked). */
    private fun opAllowed(context: Context, op: Int): Boolean? = try {
        val ops = context.getSystemService(AppOpsManager::class.java)
        val m = AppOpsManager::class.java.getMethod("checkOpNoThrow", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, String::class.java)
        (m.invoke(ops, op, context.applicationInfo.uid, context.packageName) as Int) == AppOpsManager.MODE_ALLOWED
    } catch (e: Throwable) {
        Log.w(TAG, "op $op", e); null
    }

    /** null = not a Xiaomi phone or unknown. */
    fun autostartAllowed(context: Context): Boolean? = if (!isMiui(context)) null else opAllowed(context, OP_AUTO_START)

    /** Pop-up windows from the background and showing on the lock screen; null = not Xiaomi or unknown. */
    fun popupsAllowed(context: Context): Boolean? {
        if (!isMiui(context)) return null
        val bg = opAllowed(context, OP_BACKGROUND_START_ACTIVITY) ?: return null
        val lock = opAllowed(context, OP_SHOW_WHEN_LOCKED) ?: return null
        return bg && lock
    }

    fun openAutostart(context: Context) {
        open(context, Intent().setComponent(ComponentName(SECURITY_CENTER, "com.miui.permcenter.autostart.AutoStartManagementActivity")))
    }

    /** MIUI's "Other permissions" page for the launcher (pop-up windows, lock screen). */
    fun openOtherPermissions(context: Context) {
        val pkg = context.packageName
        open(
            context,
            Intent("miui.intent.action.APP_PERM_EDITOR")
                .setClassName(SECURITY_CENTER, "com.miui.permcenter.permissions.PermissionsEditorActivity")
                .putExtra("extra_pkgname", pkg),
            Intent("miui.intent.action.APP_PERM_EDITOR")
                .setClassName(SECURITY_CENTER, "com.miui.permcenter.permissions.AppPermissionsEditorActivity")
                .putExtra("extra_pkgname", pkg)
        )
    }

    /**
     * "Run in the background": on Xiaomi its Battery saver page for the launcher ("No restrictions"),
     * elsewhere the App info page (Battery → Unrestricted).
     */
    fun openBackgroundSettings(context: Context) {
        val label = try { context.applicationInfo.loadLabel(context.packageManager).toString() } catch (_: Exception) { "" }
        if (isMiui(context)) open(
            context,
            Intent().setComponent(ComponentName("com.miui.powerkeeper", "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"))
                .putExtra("package_name", context.packageName).putExtra("package_label", label)
        ) else open(context)
    }

    /** Android's own "background restricted" switch (Battery → Restricted); false on old phones. */
    fun backgroundRestricted(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            context.getSystemService(android.app.ActivityManager::class.java)?.isBackgroundRestricted == true

    /** Tries each screen in turn; the launcher's App info page is the last resort. */
    private fun open(context: Context, vararg intents: Intent) {
        val all = intents.toList() + Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        for (i in all) {
            try {
                context.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (e: Exception) {
                Log.w(TAG, "can't open ${i.component ?: i.action}", e)
            }
        }
    }
}
