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
    fun redactStructuredAndLegacyFields() {
        val log = "🔒 token=atlify_test-key,\t\"invite\":\"ab1_m-N\"\n(skriv-pair:abc23) ?t=atlify1_a_B&ok"
        val expected = "🔒 token=[REDACTED],\t\"invite\":\"[REDACTED]\"\n([REDACTED]) ?t=[REDACTED]&ok"
        assertEquals(expected, AtlifyLog.diagnostic(log, null))
        assertEquals(expected, AtlifyLog.redact(expected))
    }

    @Test
    fun diagnosticRedactsNestedErrors() {
        val error = IllegalStateException("failed", Exception("ticket=atlify1_private"))
        error.addSuppressed(Exception("old=skriv-pair:private"))
        val output = AtlifyLog.diagnostic("invite=ab1_private", error)
        assertEquals(false, output.contains("private"))
        assertEquals(3, output.split("[REDACTED]").size - 1)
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
