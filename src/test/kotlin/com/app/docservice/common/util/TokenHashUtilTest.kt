package com.app.docservice.common.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class TokenHashUtilTest {
    @Test
    fun `hash is deterministic`() {
        val hash1 = TokenHashUtil.hashToken("sample-token")
        val hash2 = TokenHashUtil.hashToken("sample-token")
        assertEquals(hash1, hash2)
    }

    @Test
    fun `different tokens produce different hashes`() {
        val hash1 = TokenHashUtil.hashToken("token-a")
        val hash2 = TokenHashUtil.hashToken("token-b")
        assertNotEquals(hash1, hash2)
    }
}
