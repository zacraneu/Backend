package com.app.docservice.auth.controller

import com.app.docservice.auth.model.LoginRequest
import com.app.docservice.auth.model.RefreshTokenRequest
import com.app.docservice.auth.model.RegisterRequest
import com.app.docservice.auth.model.UserProfileResponse
import com.app.docservice.auth.repository.UserRepository
import com.app.docservice.auth.service.AuthService
import com.app.docservice.auth.service.JwtService
import com.app.docservice.common.exception.NotFoundException
import com.app.docservice.common.middleware.requireAuthenticatedUser
import com.app.docservice.common.model.MessageResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(
    authService: AuthService,
    userRepository: UserRepository,
    jwtService: JwtService
) {
    route("/api/v1/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val response = authService.register(request.email, request.password, request.fullName)
            call.respond(HttpStatusCode.Created, response)
        }

        post("/login") {
            val request = call.receive<LoginRequest>()
            val response = authService.login(request.email, request.password)
            call.respond(response)
        }

        post("/refresh") {
            val request = call.receive<RefreshTokenRequest>()
            val response = authService.refreshAccessToken(request.refreshToken)
            call.respond(response)
        }

        post("/logout") {
            val userId = call.requireAuthenticatedUser(jwtService)
            authService.logout(userId)
            call.respond(MessageResponse("Logged out successfully"))
        }
    }

    route("/api/v1/user") {
        get("/profile") {
            val userId = call.requireAuthenticatedUser(jwtService)
            val user = userRepository.findById(userId)
                ?: throw NotFoundException("User not found")
            call.respond(
                UserProfileResponse(
                    userId = user.id.toString(),
                    email = user.email,
                    fullName = user.fullName,
                    phone = user.phone,
                    registeredAt = user.registeredAt,
                    isVerified = user.isVerified
                )
            )
        }
    }
}
