package com.seniorenlauncher.util

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.seniorenlauncher.BuildConfig
import com.seniorenlauncher.LauncherApp
import com.seniorenlauncher.R
import com.seniorenlauncher.data.api.GitHubAsset
import com.seniorenlauncher.data.api.GitHubRelease
import com.seniorenlauncher.data.api.GitHubService
import com.seniorenlauncher.receiver.UpdateReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Updates straight from the GitHub releases of [GitHubService.REPO]:
 * [checkForUpdates] finds a higher version, [downloadAndInstall] downloads its APK, checks that it is this
 * app signed with the same key, and installs it with Android's PackageInstaller.
 *
 * The first update needs one "Update" tap (the app was installed by someone else). From then on the
 * launcher is the app's installer, and on Android 12+ later updates install without asking.
 */
class UpdateManager(private val context: Context) {

    // Plain OkHttp + org.json: Retrofit's suspend functions break in the minified release build
    // (R8 strips the generic types -> ClassCastException), so the check never worked there.
    private val http = OkHttpClient.Builder().connectTimeout(20, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()

    private fun latestRelease(): GitHubRelease {
        val req = Request.Builder().url("https://api.github.com/repos/${GitHubService.REPO}/releases/latest")
            .header("Accept", "application/vnd.github+json").build()
        val json = http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw java.io.IOException("HTTP ${r.code}")
            org.json.JSONObject(r.body?.string() ?: throw java.io.IOException("empty reply"))
        }
        val assets = json.optJSONArray("assets") ?: org.json.JSONArray()
        return GitHubRelease(
            tagName = json.getString("tag_name"),
            name = json.optString("name"),
            body = json.optString("body"),
            assets = (0 until assets.length()).map { i ->
                val a = assets.getJSONObject(i)
                GitHubAsset(a.getString("name"), a.getString("browser_download_url"), a.optLong("size"))
            }
        )
    }

    suspend fun checkForUpdates(): GitHubRelease? = withContext(Dispatchers.IO) {
        try {
            val latest = latestRelease()
            val remote = latest.tagName.removePrefix("v").trim()
            val local = BuildConfig.VERSION_NAME.removePrefix("v").trim()
            Log.i(TAG, "latest release $remote, installed $local")
            if (isNewer(remote, local) && latest.assets.any { it.name.endsWith(".apk") }) return@withContext latest
            // Up to date (e.g. just updated): drop an old "new version" notification.
            context.getSystemService(NotificationManager::class.java)?.cancel(UpdateCheckWorker.NOTIF_ID)
        } catch (e: Exception) {
            Log.w(TAG, "check for updates failed", e)
        }
        null
    }

    /**
     * Downloads the release APK and hands it to the PackageInstaller. Returns false when nothing was started
     * (no APK, download failed, not our app). The outcome arrives in [UpdateReceiver].
     */
    suspend fun downloadAndInstall(release: GitHubRelease): Boolean = withContext(Dispatchers.IO) {
        val asset = release.assets.firstOrNull { it.name.endsWith(".apk") } ?: return@withContext false
        pendingVersion = release.tagName.removePrefix("v")
        val apk = downloadedApk(context)
        apk.parentFile?.apply { mkdirs(); listFiles()?.forEach { it.delete() } }
        try {
            Log.i(TAG, "downloading ${asset.name} (${asset.size / 1024} KB)")
            val url = asset.downloadUrl.replaceFirst("http://", "https://")
            http.newCall(Request.Builder().url(url).build()).execute().use { r ->
                if (!r.isSuccessful) { Log.w(TAG, "download failed: HTTP ${r.code}"); return@withContext false }
                (r.body ?: return@withContext false).byteStream().use { input -> apk.outputStream().use { input.copyTo(it) } }
            }
            if (asset.size > 0 && apk.length() != asset.size) {
                Log.w(TAG, "download incomplete: ${apk.length()} of ${asset.size} bytes"); return@withContext false
            }
            if (!isOurApp(apk)) return@withContext false
            // Xiaomi refuses installs through the PackageInstaller API from normal apps ("Permission denied"
            // in assertCallerAndPackage, after Play Protect already allowed it): use its installer screen.
            if (Miui.isMiui(context)) installWithSystemInstaller(context) else install(apk)
            true
        } catch (e: Exception) {
            Log.w(TAG, "update failed", e)
            false
        }
    }

    /** Same package, higher version, same signing key: anything else is refused before installing. */
    private fun isOurApp(apk: File): Boolean {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) PackageManager.GET_SIGNING_CERTIFICATES else @Suppress("DEPRECATION") PackageManager.GET_SIGNATURES
        val archive = pm.getPackageArchiveInfo(apk.path, flags)
        if (archive == null) { Log.w(TAG, "downloaded file is not an APK"); return false }
        if (archive.packageName != context.packageName) { Log.w(TAG, "APK is ${archive.packageName}, not this app"); return false }
        val installed = pm.getPackageInfo(context.packageName, flags)
        if (versionCode(archive) <= versionCode(installed)) { Log.w(TAG, "APK is not newer (${versionCode(archive)})"); return false }
        if (signatures(archive) != signatures(installed)) { Log.w(TAG, "APK is signed with another key"); return false }
        return true
    }

    @Suppress("DEPRECATION")
    private fun versionCode(p: PackageInfo): Long = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) p.longVersionCode else p.versionCode.toLong()

    @Suppress("DEPRECATION")
    private fun signatures(p: PackageInfo): Set<String> {
        val sigs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) p.signingInfo?.apkContentsSigners else p.signatures
        return sigs?.map { it.toCharsString() }?.toSet() ?: emptySet()
    }

    private fun install(apk: File) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(context.packageName)
            setSize(apk.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
        }
        val id = installer.createSession(params)
        installer.openSession(id).use { session ->
            apk.inputStream().use { input ->
                session.openWrite("base.apk", 0, apk.length()).use { out ->
                    input.copyTo(out)
                    session.fsync(out)
                }
            }
            val status = Intent(context, UpdateReceiver::class.java).setAction(UpdateReceiver.ACTION_INSTALL_STATUS)
            // Mutable: the installer adds the result extras to it.
            val pi = PendingIntent.getBroadcast(context, id, status,
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0))
            session.commit(pi.intentSender)
        }
        Log.i(TAG, "install session $id committed")
    }

    companion object {
        private const val TAG = "UpdateManager"
        /** Version being installed, for the "tap to install" notification. */
        @Volatile private var pendingVersion = ""

        /** True when [remote] is a higher version than [local] ("1.10.0" > "1.9.2"); a differing tag alone is not enough. */
        fun isNewer(remote: String, local: String): Boolean {
            fun parts(v: String) = v.removePrefix("v").split('.', '-').map { p -> p.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
            val r = parts(remote); val l = parts(local)
            for (i in 0 until maxOf(r.size, l.size)) {
                val d = r.getOrElse(i) { 0 } - l.getOrElse(i) { 0 }
                if (d != 0) return d > 0
            }
            return false
        }

        /** Where the downloaded update is kept until it is installed (a FileProvider "cache-path"). */
        fun downloadedApk(context: Context) = File(File(context.cacheDir, "updates"), "update.apk")

        /**
         * Hands the downloaded APK to the phone's own installer screen ("Update" / "Install"). Used on Xiaomi
         * and whenever the PackageInstaller session is refused.
         */
        fun installWithSystemInstaller(context: Context) {
            val apk = downloadedApk(context)
            if (!apk.exists()) { Log.w(TAG, "no downloaded update to install"); return }
            val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
            Log.i(TAG, "install: opening the phone's installer")
            askUser(context, Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        }

        /** Android wants a tap ("Update"): open the confirmation now, and leave a notification in case it can't show. */
        fun askUser(context: Context, confirm: Intent) {
            confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try { context.startActivity(confirm) } catch (e: Exception) { Log.w(TAG, "confirm screen", e) }
            try {
                val pi = PendingIntent.getActivity(context, UpdateCheckWorker.NOTIF_ID, confirm,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                val n = NotificationCompat.Builder(context, LauncherApp.CH_UPDATE)
                    .setSmallIcon(android.R.drawable.stat_sys_download_done)
                    .setContentTitle(i18n(R.string.upd_title, pendingVersion))
                    .setContentText(i18n(R.string.upd_text))
                    .setContentIntent(pi)
                    .setAutoCancel(true)
                    .build()
                context.getSystemService(NotificationManager::class.java)?.notify(UpdateCheckWorker.NOTIF_ID, n)
            } catch (e: Exception) { Log.w(TAG, "notify", e) }
        }
    }
}
