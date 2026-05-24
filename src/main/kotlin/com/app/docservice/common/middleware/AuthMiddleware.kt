package com.app.docservice.common.middleware

import com.app.docservice.auth.service.JwtService
import com.app.docservice.common.exception.AuthException
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header
import io.ktor.util.AttributeKey
import java.util.UUID

val UserIdKey = AttributeKey<UUID>("userId")
val JwtServiceKey = AttributeKey<JwtService>("jwtService")

fun ApplicationCall.requireAuthenticatedUser(jwtService: JwtService): UUID {
    val authHeader = request.header("Authorization")
        ?: throw AuthException("Missing authorization header")

    if (!authHeader.startsWith("Bearer ", ignoreCase = true)) {
        throw AuthException("Invalid authorization header")
    }

    val token = authHeader.removePrefix("Bearer ").trim()
    val decoded = jwtService.verifyAccessToken(token)
    val userId = UUID.fromString(decoded.subject)
    attributes.put(UserIdKey, userId)
    return userId
}

fun ApplicationCall.requireUserId(): UUID {
    return attributes.getOrNull(UserIdKey)
        ?: throw AuthException("User not authenticated")
}
