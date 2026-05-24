package com.app.docservice.common.util

import java.security.MessageDigest
import java.util.Base64

object TokenHashUtil {
    fun hashToken(token: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(token.toByteArray(Charsets.UTF_8))
        return Base64.getEncoder().encodeToString(digest)
    }
}
