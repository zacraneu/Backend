package com.app.docservice.auth.service

import com.app.docservice.auth.model.AuthResponse
import com.app.docservice.auth.model.RefreshToken
import com.app.docservice.auth.model.User
import com.app.docservice.auth.repository.RefreshTokenRepository
import com.app.docservice.auth.repository.UserRepository
import com.app.docservice.common.exception.AuthException
import com.app.docservice.common.exception.ValidationException
import com.app.docservice.common.util.Constants
import com.app.docservice.common.util.TokenHashUtil
import com.app.docservice.common.util.ValidationUtil
import org.mindrot.jbcrypt.BCrypt
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class AuthService(
    private val userRepository: UserRepository,
    private val refreshTokenRepository: RefreshTokenRepository,
    private val jwtService: JwtService
) {
    fun register(email: String, password: String, fullName: String): AuthResponse {
        ValidationUtil.validateEmail(email)
        ValidationUtil.validatePassword(password)
        ValidationUtil.validateFullName(fullName)

        if (userRepository.existsByEmail(email)) {
            throw ValidationException("Email already registered")
        }

        val userId = UUID.randomUUID()
        val passwordHash = BCrypt.hashpw(password, BCrypt.gensalt())
        val now = Instant.now()

        val user = User(
            id = userId,
            email = email,
            passwordHash = passwordHash,
            fullName = fullName,
            phone = null,
            role = Constants.UserRole.USER,
            isVerified = false,
            registeredAt = now,
            updatedAt = now
        )
        userRepository.save(user)

        return issueTokens(user)
    }

    fun login(email: String, password: String): AuthResponse {
        ValidationUtil.validateEmail(email)

        val user = userRepository.findByEmail(email)
            ?: throw AuthException("Invalid credentials")

        if (!BCrypt.checkpw(password, user.passwordHash)) {
            throw AuthException("Invalid credentials")
        }

        return issueTokens(user)
    }

    fun refreshAccessToken(refreshToken: String): AuthResponse {
        val decoded = jwtService.verifyRefreshToken(refreshToken)
        val userId = UUID.fromString(decoded.subject)
        val user = userRepository.findById(userId)
            ?: throw AuthException("User not found")

        val storedToken = refreshTokenRepository.findValidToken(userId, TokenHashUtil.hashToken(refreshToken))
            ?: throw AuthException("Refresh token not found or revoked")

        refreshTokenRepository.revoke(storedToken.id)
        return issueTokens(user)
    }

    fun logout(userId: UUID) {
        refreshTokenRepository.revokeAllForUser(userId)
    }

    private fun issueTokens(user: User): AuthResponse {
        val accessToken = jwtService.generateAccessToken(user.id.toString(), user.email, user.role)
        val refreshToken = jwtService.generateRefreshToken(user.id.toString())

        refreshTokenRepository.save(
            RefreshToken(
                id = UUID.randomUUID(),
                userId = user.id,
                tokenHash = TokenHashUtil.hashToken(refreshToken),
                expiresAt = Instant.now().plus(Constants.REFRESH_TOKEN_DAYS, ChronoUnit.DAYS),
                isRevoked = false,
                createdAt = Instant.now()
            )
        )

        return AuthResponse(
            userId = user.id.toString(),
            email = user.email,
            fullName = user.fullName,
            role = user.role,
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresIn = Constants.ACCESS_TOKEN_SECONDS
        )
    }
}
