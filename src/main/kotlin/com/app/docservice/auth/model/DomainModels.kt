package com.app.docservice.auth.model

import java.time.Instant
import java.util.UUID

data class User(
    val id: UUID,
    val email: String,
    val passwordHash: String,
    val fullName: String,
    val phone: String?,
    val role: String,
    val isVerified: Boolean,
    val registeredAt: Instant,
    val updatedAt: Instant
)

data class RefreshToken(
    val id: UUID,
    val userId: UUID,
    val tokenHash: String,
    val expiresAt: Instant,
    val isRevoked: Boolean,
    val createdAt: Instant
)
