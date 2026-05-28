package com.app.docservice.auth.model

import com.app.docservice.common.serialization.InstantSerializer
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)

@Serializable
data class AuthResponse(
    val userId: String,
    val email: String,
    val fullName: String,
    val role: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Int
)

@Serializable
data class UserProfileResponse(
    val userId: String,
    val email: String,
    val fullName: String,
    val phone: String?,
    @Serializable(with = InstantSerializer::class)
    val registeredAt: Instant,
    val isVerified: Boolean
)
