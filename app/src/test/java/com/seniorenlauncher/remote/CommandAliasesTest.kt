package com.seniorenlauncher.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandAliasesTest {

    @Test fun englishAndFrenchBecomeTheOriginalKeyword() {
        assertEquals("#WAAR", CommandAliases.canonical("#WHERE"))
        assertEquals("#WAAR", CommandAliases.canonical("#où"))
        assertEquals("#BEL_TERUG", CommandAliases.canonical("#CallBack"))
        assertEquals("#STATUS", CommandAliases.canonical("#état"))
    }

    @Test fun argumentsAreKeptAsTyped() {
        assertEquals("#VEILIG ON", CommandAliases.canonical("#SAFE ON"))
        assertEquals("#BLOKKEER 514 555 0199", CommandAliases.canonical("#bloquer 514 555 0199"))
        assertEquals("#BERICHT Dinner at six!", CommandAliases.canonical("#message Dinner at six!"))
        assertEquals("#WEKKER 08:30 Pills", CommandAliases.canonical("  #Alarm 08:30 Pills  "))
    }

    @Test fun accentsApostrophesAndHyphensDontMatter() {
        assertEquals("#AGENDA_VANDAAG", CommandAliases.canonical("#AUJOURD'HUI"))
        assertEquals("#AGENDA_VANDAAG", CommandAliases.canonical("#aujourd’hui"))
        assertEquals("#SPEAKER", CommandAliases.canonical("#Haut-Parleur"))
        assertEquals("#UPGRADE", CommandAliases.canonical("#MISE-À-JOUR"))
    }

    @Test fun onlyWholeKeywordsAreTranslated() {
        assertEquals("#WHEREVER", CommandAliases.canonical("#WHEREVER"))
        assertEquals("#WEKKERS_LIJST", CommandAliases.canonical("#ALARMS"))
        assertEquals("#WEKKER 7:00", CommandAliases.canonical("#ALARM 7:00"))
    }

    @Test fun originalKeywordsAndUnknownTextAreLeftAlone() {
        assertEquals("#WAAR", CommandAliases.canonical("#WAAR"))
        assertEquals("#1234", CommandAliases.canonical("#1234"))
        assertEquals("#VOLUME 8", CommandAliases.canonical("#VOLUME 8"))
        assertEquals("hello", CommandAliases.canonical("hello"))
    }

    @Test fun noAliasIsAnOriginalKeywordOrUsedTwice() {
        val originals = CommandAliases.ALIASES.keys
        val names = CommandAliases.ALIASES.values.flatten()
        assertEquals(names.size, names.toSet().size)
        assertTrue(names.none { it in originals })
        assertTrue(names.all { CommandAliases.normalize(it) == it })
    }
}
