package com.seniorenlauncher.util
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

object LocaleHelper {
    private const val PREFS = "locale_prefs"
    private const val KEY = "language"

    /** Phone languages whose speakers usually read Russian more easily than English. */
    private val RUSSIAN_FALLBACK = setOf("uk", "be", "kk", "ky", "uz", "tg", "tk", "hy", "az", "ka", "mo")

    /** The phone's own locale (not the app's, which [setLocale] changes). */
    private fun systemLocale(): Locale = Resources.getSystem().configuration.locales[0]

    /**
     * Language used until one is chosen in the setup wizard: the phone's language when the app has it,
     * Russian on phones set to a neighbouring language, otherwise English.
     */
    fun default(): String {
        val phone = systemLocale().language
        return when {
            phone in SUPPORTED -> phone
            phone in RUSSIAN_FALLBACK -> "ru"
            else -> "en"
        }
    }

    fun setLocale(ctx: Context, lang: String): Context {
        val locale = Locale(lang); Locale.setDefault(locale)
        val config = Configuration(ctx.resources.configuration); config.setLocale(locale)
        return ctx.createConfigurationContext(config)
    }

    /** Taal die synchroon beschikbaar is (SharedPreferences), zodat ook services/receivers de juiste taal gebruiken. */
    fun saved(ctx: Context): String =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: default()

    fun save(ctx: Context, lang: String) {
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, lang).putBoolean(CHOSEN, true).apply()
    }

    private const val CHOSEN = "chosen"

    /** True zodra de gebruiker (of een bestaande installatie) een taal heeft vastgelegd. */
    fun isChosen(ctx: Context): Boolean =
        ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(CHOSEN, false)

    /** BCP-47 tag voor TextToSpeech en dergelijke. North American voices on phones set to the US or Canada. */
    fun ttsTag(lang: String): String {
        val country = systemLocale().country
        val northAmerica = country == "US" || country == "CA"
        return when (lang) {
            "ru" -> "ru-RU"; "de" -> "de-DE"; "tr" -> "tr-TR"; "ar" -> "ar"
            "en" -> if (northAmerica) "en-US" else "en-GB"
            "fr" -> if (northAmerica) "fr-CA" else "fr-FR"
            else -> "nl-NL"
        }
    }

    val SUPPORTED = mapOf("nl" to "Nederlands","fr" to "Français","de" to "Deutsch","en" to "English","tr" to "Türkçe","ar" to "العربية","ru" to "Русский")

    /** [SUPPORTED] with the phone's own language first, for the language picker. */
    fun supportedPhoneFirst(): List<Pair<String, String>> {
        val first = default()
        return SUPPORTED.toList().sortedBy { (code, _) -> if (code == first) 0 else 1 }
    }
}
