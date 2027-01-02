package com.atlify.heim

import org.junit.Assert.*
import org.junit.Test

class HomePeerTest {
    @Test fun reviewUsesTheRequestedPermission() {
        for (permission in listOf(
            "Lytt · Save listening progress",
            "Lytt · Back up and retrieve audio files",
            "Skriv · Read and edit text drafts",
        )) {
            assertEquals(permission, requestedAccess("Phone app · 12345678\n$permission"))
        }
        assertTrue(requestedAccess("Phone app · 12345678").isEmpty())
        assertTrue(requestedAccess("Phone app · 12345678\n ").isEmpty())
    }

    @Test fun onlyHeimApprovesKnownApps() {
        val heim = "com.atlify.heim"
        val lytt = "com.atlify.lytt"
        val skriv = "com.atlify.skriv"
        for (mode in listOf("locate", "review")) {
            for (app in listOf(lytt, skriv)) {
                assertTrue(allowed(heim, app, true, mode))
                assertFalse(allowed(heim, app, false, mode))
                assertFalse(allowed(app, heim, true, mode))
                assertFalse(allowed(heim, "$app.debug", true, mode))
                assertTrue(allowed("$heim.heimqa", "$app.heimqa", true, mode))
            }
            assertFalse(allowed(heim, null, true, mode))
            assertFalse(allowed(heim, "com.atlify.fake", true, mode))
            assertFalse(allowed(lytt, skriv, true, mode))
        }
        for (mode in listOf("backup", "recover")) {
            assertFalse(allowed(heim, skriv, true, mode))
            assertTrue(allowed(heim, heim, true, mode))
            assertFalse(allowed(lytt, lytt, true, mode))
        }
        assertTrue(allowed(lytt, lytt, true, "link"))
        for (mode in listOf("link", "approve", "activate", "status", "revoke", "", null)) {
            assertFalse(allowed(heim, heim, true, mode))
        }
    }

    @Test fun normalizeOnlyHexDigits() {
        val code = "fedcba98".repeat(8)
        assertEquals(code, codeDigits(groupCode(code).uppercase()))
        assertEquals("feed0123", codeDigits(" FEED-0123\n"))
    }
}
