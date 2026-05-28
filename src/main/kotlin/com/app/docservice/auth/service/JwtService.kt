package com.app.docservice.auth.service

import com.app.docservice.common.exception.AuthException
import com.app.docservice.config.JwtConfig
import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.auth0.jwt.interfaces.DecodedJWT
import java.util.Date

class JwtService(private val config: JwtConfig) {
    private val algorithm: Algorithm = Algorithm.HMAC256(config.secret)
    private val verifier = JWT.require(algorithm)
        .withIssuer(config.issuer)
        .withAudience(config.audience)
        .build()

    fun generateAccessToken(userId: String, email: String, role: String): String {
        return JWT.create()
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .withSubject(userId)
            .withClaim("email", email)
            .withClaim("role", role)
            .withClaim("type", "access")
            .withExpiresAt(Date(System.currentTimeMillis() + 1000L * 60 * 60))
            .sign(algorithm)
    }

    fun generateRefreshToken(userId: String): String {
        return JWT.create()
            .withIssuer(config.issuer)
            .withAudience(config.audience)
            .withSubject(userId)
            .withClaim("type", "refresh")
            .withExpiresAt(Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 30))
            .sign(algorithm)
    }

    fun verifyAccessToken(token: String): DecodedJWT {
        val decoded = verifyToken(token) ?: throw AuthException("Invalid token")
        if (decoded.getClaim("type").asString() != "access") {
            throw AuthException("Invalid token type")
        }
        return decoded
    }

    fun verifyRefreshToken(token: String): DecodedJWT {
        val decoded = verifyToken(token) ?: throw AuthException("Invalid refresh token")
        if (decoded.getClaim("type").asString() != "refresh") {
            throw AuthException("Invalid refresh token")
        }
        return decoded
    }

    private fun verifyToken(token: String): DecodedJWT? {
        return try {
            verifier.verify(token)
        } catch (_: Exception) {
            null
        }
    }

    fun getUserIdFromToken(token: String): String? {
        return verifyAccessToken(token).subject
    }
}
