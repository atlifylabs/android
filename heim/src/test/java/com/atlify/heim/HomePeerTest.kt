package com.atlify.heim

import org.junit.Assert.*
import org.junit.Test

class HomePeerTest {
    @Test fun onlyAnIdentifiedPeerCanRequestReview() {
        val lytt = "com.atlify.lytt"
        val skriv = "com.atlify.skriv"
        for (mode in listOf("locate", "review")) {
            assertTrue(allowed(lytt, skriv, true, mode))
            assertTrue(allowed(skriv, lytt, true, mode))
            assertFalse(allowed(lytt, skriv, false, mode))
            assertFalse(allowed(lytt, null, true, mode))
            assertFalse(allowed(lytt, lytt, true, mode))
            assertFalse(allowed(lytt, "$skriv.other", true, mode))
            assertFalse(allowed(lytt, "$skriv.debug", true, mode))
            assertTrue(allowed("$lytt.heimqa", "$skriv.heimqa", true, mode))
        }
        for (mode in listOf("link", "backup", "recover", "devices")) {
            assertFalse(allowed(lytt, skriv, true, mode))
            assertTrue(allowed(lytt, lytt, false, mode))
        }
        listOf("activate", "restore", "approve", "create", "", null).forEach {
            assertFalse(allowed(lytt, lytt, true, it))
            assertFalse(allowed(lytt, skriv, true, it))
        }
    }

    @Test fun normalizeOnlyHexDigits() {
        val code = "fedcba98".repeat(8)
        assertEquals(code, codeDigits(groupCode(code).uppercase()))
        assertEquals("feed0123", codeDigits(" FEED-0123\n"))
    }
}
