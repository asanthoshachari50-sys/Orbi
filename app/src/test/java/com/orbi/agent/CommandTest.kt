package com.orbi.agent
import org.junit.Test
import org.junit.Assert.*

class CommandTest {
    @Test fun labelsRoundTrip() {
        Command.values().forEach { assertEquals(it, Command.parse(it.title)) }
        assertEquals(Command.HOME, Command.parse(" GO HOME "))
        assertEquals(Command.ALERT, Command.parse("show notifications"))
    }
    @Test fun rejectUnrecognizedActions() {
        listOf("", "do not go home", "back then home", "pay", "scroll").forEach {
            assertNull(Command.parse(it))
        }
    }
}
