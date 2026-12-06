package com.seniorenlauncher.util

import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.seniorenlauncher.LauncherApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

/**
 * Gemini Nano (on the phone, through Android's AICore; no API key, nothing leaves the phone) helps
 * [Tidy] decide which open apps to keep. Phones without it (most budget phones) use the rules only.
 *
 * Android runs Nano only for the app in front, so we ask while the launcher's home screen is shown
 * ([maybeRun] from MainActivity.onResume) and keep the answer for the next screen-off.
 */
object TidyAi {
    private const val TAG = "Tidy"
    private const val MIN_INTERVAL_MS = 15 * 60_000L

    enum class State { Unknown, Available, Downloading, Unavailable }

    private val _state = MutableStateFlow(State.Unknown)
    val state: StateFlow<State> = _state

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile private var lastRun = 0L
    @Volatile private var running = false
    @Volatile private var downloadStarted = false

    fun maybeRun(ctx: Context) {
        val c = ctx.applicationContext
        if (running) return
        if (_state.value == State.Unavailable) return
        if (lastRun != 0L && SystemClock.elapsedRealtime() - lastRun < MIN_INTERVAL_MS) return
        running = true
        scope.launch {
            try { run(c) } catch (t: Throwable) {
                Log.i(TAG, "Gemini Nano: ${t.javaClass.simpleName}: ${t.message}")
                if (_state.value == State.Unknown) _state.value = State.Unavailable
            } finally {
                running = false
            }
        }
    }

    private suspend fun run(c: Context) {
        val settings = LauncherApp.instance.settingsRepository.settingsFlow.first()
        if (!settings.tidyOnScreenOff) return
        val model = Generation.getClient()
        try {
            when (model.checkStatus()) {
                FeatureStatus.AVAILABLE -> _state.value = State.Available
                FeatureStatus.DOWNLOADABLE, FeatureStatus.DOWNLOADING -> {
                    _state.value = State.Downloading
                    if (!downloadStarted) {
                        downloadStarted = true
                        scope.launch {
                            try { model.download().collect { } } catch (t: Throwable) { Log.i(TAG, "Nano download: ${t.message}") }
                            downloadStarted = false
                        }
                    }
                    return
                }
                else -> { _state.value = State.Unavailable; Log.i(TAG, "Gemini Nano not available on this phone"); return }
            }
            lastRun = SystemClock.elapsedRealtime()

            val cands = Tidy.candidates(c, settings.keepOpenApps)
            if (cands.isEmpty()) { Tidy.saveAiKeep(c, emptySet()); return }
            val now = System.currentTimeMillis()
            val list = cands.joinToString("\n") { u ->
                "${Tidy.label(c, u.pkg)} | ${u.pkg} | ${(now - u.last) / 60_000} min ago | used ${"%.0f".format(u.score)} times lately"
            }
            val prompt = """
                You help tidy up the phone of an elderly person. Soon the screen will have been off for a while,
                and apps that are no longer needed get closed so the phone stays simple and fast.
                For each app below decide KEEP or CLOSE.
                KEEP: the person will probably come back to it soon, or closing it could lose something
                (a message or email being written, a form, a game in progress, a video call, a document).
                CLOSE: opened once and forgotten (calculator, settings, camera, gallery, a web page, a shop, a news app, a video watched).
                Apps (name | package | last used | how often):
                $list
                Answer with only the package names to KEEP, one per line, nothing else. Answer NONE if all can be closed.
            """.trimIndent()
            val text = withTimeout(30_000) { model.generateContent(prompt) }.candidates.firstOrNull()?.text.orEmpty()
            val byPkg = cands.map { it.pkg }.toSet()
            val keep = text.lines().map { it.trim().trim('-', '*', ' ', '`') }.filter { it in byPkg }.toSet()
            Tidy.saveAiKeep(c, keep)
            Log.i(TAG, "Gemini Nano keeps $keep of $byPkg")
        } finally {
            try { model.close() } catch (_: Throwable) {}
        }
    }
}
