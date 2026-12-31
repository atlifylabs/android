package com.atlify.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AtlifyCoreTest {
    @Test
    fun redactStripsTokensAndTickets() {
        val raw = "connect " + "atlify_skriv_" + "0123456789abcdef with ticket atlify1_abcDEF123456 ok"
        assertEquals("connect [REDACTED] with ticket [REDACTED] ok", AtlifyLog.redact(raw))
    }

    @Test
    fun appearanceModeResolvesLightDarkAndSystem() {
        assertEquals(AtlifyAppearance.SYSTEM, AtlifyAppearance.fromKey(null))
        assertEquals(AtlifyAppearance.LIGHT, AtlifyAppearance.fromKey("light"))
        assertEquals(AtlifyAppearance.DARK, AtlifyAppearance.fromKey("DARK"))
        assertEquals(true, AtlifyAppearance.DARK.resolveDark(systemIsDark = false))
        assertEquals(false, AtlifyAppearance.LIGHT.resolveDark(systemIsDark = true))
        assertEquals(true, AtlifyAppearance.SYSTEM.resolveDark(systemIsDark = true))
        assertEquals(AtlifyAppearance.LIGHT, AtlifyAppearance.SYSTEM.next())
        assertEquals(AtlifyAppearance.DARK, AtlifyAppearance.LIGHT.next())
        assertEquals(AtlifyAppearance.SYSTEM, AtlifyAppearance.DARK.next())
    }
}
