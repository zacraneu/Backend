package com.app.docservice.common.middleware

import com.app.docservice.auth.service.JwtService
import com.app.docservice.common.exception.AuthException
import com.app.docservice.common.exception.ForbiddenException
import com.app.docservice.common.util.Constants
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header
import io.ktor.util.AttributeKey
import java.util.UUID

val UserIdKey = AttributeKey<UUID>("userId")
val UserRoleKey = AttributeKey<String>("userRole")
val JwtServiceKey = AttributeKey<JwtService>("jwtService")

fun ApplicationCall.requireAuthenticatedUser(jwtService: JwtService): UUID {
    val authHeader = request.header("Authorization")
        ?: throw AuthException("Missing authorization header")

    if (!authHeader.startsWith("Bearer ", ignoreCase = true)) {
        throw AuthException("Invalid authorization header")
    }

    val token = authHeader.removePrefix("Bearer ").trim()
    val decoded = jwtService.verifyAccessToken(token)
    val role = decoded.getClaim("role").asString()
        ?: throw AuthException("Token does not contain role")
    val userId = UUID.fromString(decoded.subject)
    attributes.put(UserIdKey, userId)
    attributes.put(UserRoleKey, role)
    return userId
}

fun ApplicationCall.requireUserId(): UUID {
    return attributes.getOrNull(UserIdKey)
        ?: throw AuthException("User not authenticated")
}

fun ApplicationCall.requireAdminRole() {
    val role = attributes.getOrNull(UserRoleKey)
        ?: throw AuthException("User role is missing")
    if (role != Constants.UserRole.ADMIN) {
        throw ForbiddenException("Admin access required")
    }
}
