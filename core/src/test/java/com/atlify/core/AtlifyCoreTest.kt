package com.atlify.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AtlifyCoreTest {
    @Test
    fun redactStripsTokensAndTickets() {
        val raw = "connect " + "atlify_skriv_" + "0123456789abcdef with ticket atlify1_abcDEF123456 ok"
        assertEquals("connect [REDACTED] with ticket [REDACTED] ok", AtlifyLog.redact(raw))
    }
}
