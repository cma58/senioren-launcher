package com.seniorenlauncher.receiver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsCommandInputTest {
    @Test
    fun acceptsFullInternationalNumbersWithCommonFormattingWithoutRegion() {
        assertTrue(isAuthorizedSmsSender("+32 470 12 34 56", listOf("0032 (470)\u00a012-34.56"), "") { _, _ ->
            error("International numbers do not require a national formatter")
        })
    }

    @Test
    fun rejectsAnotherCountryWithSameNationalNumber() {
        assertFalse(matches("+32470123456", "+33470123456"))
    }

    @Test
    fun rejectsInvalidOrMissingSendersAndContacts() {
        val invalid = listOf("", "UNKNOWN", "+", "++32470123456", "0032+470123456", "+03470123456",
            "+32470123456#9", "+32470123456 ext 9", "+123456", "+1234567890123456", "0470123456")
        invalid.forEach { number ->
            assertFalse(number, matches(number, "+32470123456"))
            assertFalse(number, matches("+32470123456", number))
        }
        assertFalse(isAuthorizedSmsSender("+32470123456", emptyList(), "") { _, _ -> null })
    }

    @Test
    fun nationalNumberUsesTheSelectedRegionAndFullCanonicalResult() {
        val formatNational: (String, String) -> String? = { number, country ->
            assertEquals("0470123456", number)
            when (country) {
                "BE" -> "+32470123456"
                "FR" -> "+33470123456"
                else -> null
            }
        }
        assertTrue(isAuthorizedSmsSender("+32470123456", listOf("0470 12 34 56"), "be", formatNational))
        assertTrue(isAuthorizedSmsSender("0470 12 34 56", listOf("+32470123456"), "be", formatNational))
        assertFalse(isAuthorizedSmsSender("+32470123456", listOf("0470 12 34 56"), "fr", formatNational))
        assertFalse(isAuthorizedSmsSender("+32470123456", listOf("0470 12 34 56"), "", formatNational))
    }

    @Test
    fun supportsDutchAndCompanionAppSwitchArguments() {
        listOf("AAN", "ON", "on").forEach { assertEquals(true, smsSwitchValue("#STIL $it")) }
        listOf("UIT", "OFF", "off").forEach { assertEquals(false, smsSwitchValue("#SLOT $it")) }
        assertEquals(true, smsSwitchValue("#VEILIG\tON"))
        listOf("#WIFI", "#BT ONAFHANKELIJK", "#SLOT UIT AAN").forEach { assertNull(smsSwitchValue(it)) }
    }

    @Test
    fun acceptsOnlyPinValuesThatCanBeEnteredOnTheKeypad() {
        assertEquals("0420", smsSettingsPin("#pin 0420"))
        listOf("#PIN", "#PIN abcd", "#PIN 123", "#PIN 12345", "#PIN １２３４", "#PIN 12 34")
            .forEach { assertNull(smsSettingsPin(it)) }
    }

    private fun matches(sender: String, contact: String): Boolean =
        isAuthorizedSmsSender(sender, listOf(contact), "") { _, _ -> null }
}
