package com.jarvis.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackendUrlTest {
    private fun valid(url: String, local: Boolean = false) =
        parseBackendUrl(url, local) is BackendUrlResult.Valid

    @Test fun httpsAcceptedAndSlashTrimmed() {
        assertEquals(BackendUrlResult.Valid("https://api.example.com"),
            parseBackendUrl("  https://api.example.com/ ", false))
    }

    @Test fun localHttpOnlyWhenAllowed() {
        assertTrue(valid("http://10.0.2.2:8000", true))
        assertTrue(valid("http://192.168.1.5:8000", true))
        assertTrue(!valid("http://192.168.1.5:8000", false))
    }

    @Test fun publicHttpAndLookalikesRejected() {
        listOf("http://example.com", "http://172.32.0.1", "http://10.example.com",
            "http://999.0.0.1", "ftp://10.0.0.1", "example.com", "",
            "https://user:pw@example.com", "https://example.com?x=1"
        ).forEach { assertTrue(it, !valid(it, true)) }
    }
}
