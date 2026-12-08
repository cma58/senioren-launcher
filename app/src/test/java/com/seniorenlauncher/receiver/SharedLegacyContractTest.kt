package com.seniorenlauncher.receiver

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class SharedLegacyContractTest {
    @Test
    fun producesStatusThatMatchesCanonicalFixtures() {
        val fixtures = File(requireNotNull(System.getProperty("ecosystemReplyFixtures")))
            .readLines().drop(1).associateBy { it.substringBefore('\t') }
        mapOf("status_normal" to "OFF", "status_silent" to "ON (Silent)").forEach { (id, dnd) ->
            val columns = fixtures.getValue(id).split('\t')
            val payload = legacyStatusReply(columns[2].toInt(), columns[3].toInt(), columns[4].toBoolean(), dnd)
            assertEquals(columns[1].replace("\\n", "\n"), "Sionro Remote:\n$payload")
        }
    }
}
