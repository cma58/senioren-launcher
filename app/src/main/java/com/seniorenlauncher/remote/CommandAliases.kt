package com.seniorenlauncher.remote

import java.text.Normalizer

/**
 * English and French names for the remote commands. Each command keeps its original (Dutch) keyword, which
 * [RemoteCommands] and the Nanny app use; [canonical] turns "#WHERE" or "#OÙ" into "#WAAR" before anything
 * else looks at the command, so the PIN rules and the handlers stay the same for every language.
 *
 * Only the keyword is translated, and only when it matches a whole alias: "#WHERE" becomes "#WAAR", but
 * "#WHEREVER" is left alone. Accents, apostrophes and hyphens don't matter ("#AUJOURD'HUI", "#HAUT-PARLEUR").
 * The words after the keyword are kept as typed; ON and OFF work in every language.
 */
object CommandAliases {

    /** Original keyword -> its English and French names. */
    internal val ALIASES: Map<String, List<String>> = mapOf(
        // Information and finding the phone (no PIN)
        "#WAAR" to listOf("#WHERE", "#LOCATION", "#OU", "#POSITION"),
        "#STATUS" to listOf("#ETAT"),
        "#STAPPEN" to listOf("#STEPS", "#PAS"),
        "#INFO_PLUS" to listOf("#INFO"),
        "#NETWERK" to listOf("#NETWORK", "#RESEAU"),
        "#PRIVACY" to listOf("#CONFIDENTIALITE"),
        "#LAATSTE_OPROEP" to listOf("#LAST_CALL", "#DERNIER_APPEL"),
        "#AGENDA_VANDAAG" to listOf("#TODAY", "#AUJOURDHUI"),
        "#WEKKERS_LIJST" to listOf("#ALARMS", "#REVEILS"),
        "#APP_LIJST" to listOf("#APPS", "#APPLIS"),
        "#HULP" to listOf("#AIDE"),
        "#PING" to listOf("#OK", "#CAVA"),
        "#BEL_TERUG" to listOf("#CALLBACK", "#CALL_ME", "#RAPPELER", "#RAPPELLE_MOI"),
        "#LAMP" to listOf("#LIGHT", "#LAMPE"),
        "#KNIPPER" to listOf("#BLINK", "#CLIGNOTER"),
        "#ZOEK" to listOf("#FIND", "#RING", "#TROUVER", "#SONNER"),
        "#GELUID" to listOf("#LOUD", "#FORT"),
        // Changes (need the PIN)
        "#LAMP_AUTO" to listOf("#LIGHT_AUTO", "#LAMPE_AUTO"),
        "#SPEAKER" to listOf("#HAUT_PARLEUR"),
        "#STIL" to listOf("#SILENT", "#SILENCE"),
        "#UPGRADE" to listOf("#UPDATE", "#MISE_A_JOUR"),
        "#LETTER" to listOf("#TEXT_SIZE", "#TAILLE"),
        "#THEMA" to listOf("#THEME"),
        "#VERWIJDER_CONTACT" to listOf("#DELETE_CONTACT", "#SUPPRIMER_CONTACT"),
        "#NOTIFICATIES_WEG" to listOf("#CLEAR_NOTIFICATIONS", "#EFFACER_NOTIFICATIONS"),
        "#VEILIG" to listOf("#SAFE", "#ANTISCAM", "#ANTIFRAUDE"),
        "#BLOKKEER" to listOf("#BLOCK", "#BLOQUER"),
        "#SCHERM_TIJD" to listOf("#SCREEN_TIMEOUT", "#DELAI_ECRAN"),
        "#SOS_NU" to listOf("#SOS_NOW", "#SOS_MAINTENANT"),
        "#RESTART" to listOf("#REDEMARRER"),
        "#RADIO_STOP" to listOf("#ARRET_RADIO"),
        "#OPEN" to listOf("#OUVRIR"),
        "#WEKKER" to listOf("#ALARM", "#REVEIL"),
        "#MEDICIJN" to listOf("#MEDICATION", "#MEDS", "#MEDICAMENT"),
        "#VOORRAAD" to listOf("#STOCK"),
        "#AGENDA" to listOf("#EVENT", "#RDV", "#RENDEZ_VOUS"),
        "#BERICHT" to listOf("#MESSAGE"),
        "#HELDER" to listOf("#BRIGHTNESS", "#LUMINOSITE"),
        "#SLOT" to listOf("#LOCK", "#VERROU"),
        "#PIN" to listOf("#NIP"),
    )

    private val LOOKUP: Map<String, String> = buildMap {
        for ((original, names) in ALIASES) for (name in names) {
            check(put(name, original) == null) { "alias $name is used twice" }
        }
    }

    /** "#Où est-il" stays as is (unknown keyword); "#où" -> "#WAAR"; "#Block 0612" -> "#BLOKKEER 0612". */
    fun canonical(command: String): String {
        val trimmed = command.trim()
        val keyword = trimmed.substringBefore(' ')
        val original = LOOKUP[normalize(keyword)] ?: return trimmed
        val rest = trimmed.substring(keyword.length)
        return original + rest
    }

    /** Upper case, without accents, apostrophes or hyphens: "#Haut-Parleur" -> "#HAUT_PARLEUR". */
    internal fun normalize(keyword: String): String =
        Normalizer.normalize(keyword, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("['’]"), "")
            .replace('-', '_')
            .uppercase()
}
