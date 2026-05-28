package com.app.docservice.auth.service

import com.app.docservice.config.JwtConfig
import io.ktor.server.config.MapApplicationConfig
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test

class JwtServiceTest {
    private val jwtService = JwtService(
        JwtConfig(
            MapApplicationConfig(
                "jwt.secret" to "test-secret-key-min-32-characters-long",
                "jwt.issuer" to "http://localhost:8080",
                "jwt.audience" to "api-consumers"
            )
        )
    )

    @Test
    fun `generates and verifies access token`() {
        val token = jwtService.generateAccessToken("user-1", "user@example.com", "ADMIN")
        val decoded = jwtService.verifyAccessToken(token)
        assertEquals("user-1", decoded.subject)
        assertEquals("user@example.com", decoded.getClaim("email").asString())
        assertEquals("ADMIN", decoded.getClaim("role").asString())
    }

    @Test
    fun `refresh token has refresh type`() {
        val token = jwtService.generateRefreshToken("user-1")
        val decoded = jwtService.verifyRefreshToken(token)
        assertEquals("refresh", decoded.getClaim("type").asString())
        assertNotNull(decoded.subject)
    }
}
