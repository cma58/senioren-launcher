package com.seniorenlauncher.receiver

import java.util.Locale

internal fun isAuthorizedSmsSender(
    sender: String,
    sosNumbers: Iterable<String>,
    country: String,
    formatNationalNumber: (number: String, country: String) -> String?,
): Boolean {
    val normalizedSender = normalizeSmsNumber(sender, country, formatNationalNumber) ?: return false
    return sosNumbers.any { normalizeSmsNumber(it, country, formatNationalNumber) == normalizedSender }
}

private val internationalNumber = Regex("^\\+[1-9][0-9]{6,14}$")
private val numberSeparators = " ()-.\u00A0\u202F"

private fun normalizeSmsNumber(
    number: String,
    country: String,
    formatNationalNumber: (String, String) -> String?,
): String? {
    val compact = number.trim().filterNot { it in numberSeparators }
    if (compact.isEmpty() || compact.any { it !in "0123456789+" }) return null
    val international = if (compact.startsWith("00")) "+" + compact.drop(2) else compact
    if (international.startsWith("+")) return international.takeIf(internationalNumber::matches)
    if (country.isBlank() || international.any { it !in '0'..'9' }) return null

    return formatNationalNumber(international, country.uppercase(Locale.ROOT))
        ?.takeIf(internationalNumber::matches)
}

internal fun smsSwitchValue(command: String): Boolean? =
    when (command.dropWhile { !it.isWhitespace() }.trim().uppercase(Locale.ROOT)) {
        "AAN", "ON" -> true
        "UIT", "OFF" -> false
        else -> null
    }

internal fun smsSettingsPin(command: String): String? =
    command.dropWhile { !it.isWhitespace() }.trim()
        .takeIf { pin -> pin.length == 4 && pin.all { it in '0'..'9' } }

internal fun legacyStatusReply(battery: Int, ringerVolume: Int, silent: Boolean, dnd: String): String {
    val ringer = if (silent) "🔕" else "🔊"
    return "Status:\n🔋 $battery%\n$ringer Vol: $ringerVolume/15\n🌙 DND: $dnd"
}
