package com.seniorenlauncher.util

import android.content.Context
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import java.util.Locale

/**
 * Compares phone numbers in full. [PhoneNumberUtils.compare] and contact lookups match on the last
 * 7–9 digits only, so a number abroad with the same ending counted as "the same person". That is not
 * good enough to decide who may send SMS commands, sound the caregiver alarm or be answered automatically.
 */
object PhoneMatch {

    /** Country for numbers written without "+": the SIM's, else the network's, else the phone's language region. */
    fun countryIso(context: Context): String {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val iso = try { listOf(tm?.simCountryIso, tm?.networkCountryIso).firstOrNull { !it.isNullOrBlank() } } catch (_: Exception) { null }
        return (iso ?: Locale.getDefault().country).uppercase(Locale.ROOT)
    }

    /** "+31612345678" (E.164) when the number can be read, otherwise its digits ("+" kept, "00" read as "+"). */
    fun normalize(number: String, iso: String): String {
        val cleaned = number.trim()
        val e164 = try { PhoneNumberUtils.formatNumberToE164(cleaned, iso) } catch (_: Exception) { null }
        if (!e164.isNullOrBlank()) return e164
        val digits = cleaned.filter { it.isDigit() }
        return when {
            cleaned.startsWith("+") -> "+$digits"
            digits.startsWith("00") -> "+" + digits.drop(2)
            else -> digits
        }
    }

    /** For logs: "…678" instead of the whole number. */
    fun mask(number: String?): String {
        val digits = number.orEmpty().filter { it.isDigit() }
        return if (digits.length <= 3) "…" else "…" + digits.takeLast(3)
    }

    /** True only when both are the same full number (local and international ways of writing it are equal). */
    fun same(context: Context, a: String?, b: String?): Boolean {
        if (a.isNullOrBlank() || b.isNullOrBlank()) return false
        val iso = countryIso(context)
        val na = normalize(a, iso)
        val nb = normalize(b, iso)
        return na.count { it.isDigit() } >= 6 && na == nb
    }
}
