package com.app.docservice

import com.app.docservice.admin.controller.adminRoutes
import com.app.docservice.admin.service.AdminService
import com.app.docservice.application.controller.applicationRoutes
import com.app.docservice.application.repository.ApplicationRepository
import com.app.docservice.application.repository.DocumentRepository
import com.app.docservice.application.service.ApplicationService
import com.app.docservice.application.service.DocumentService
import com.app.docservice.auth.controller.authRoutes
import com.app.docservice.auth.repository.RefreshTokenRepository
import com.app.docservice.auth.repository.UserRepository
import com.app.docservice.auth.service.AuthService
import com.app.docservice.auth.service.JwtService
import com.app.docservice.common.exception.AuthException
import com.app.docservice.common.exception.ForbiddenException
import com.app.docservice.common.exception.NotFoundException
import com.app.docservice.common.exception.ValidationException
import com.app.docservice.common.middleware.JwtServiceKey
import com.app.docservice.common.model.ErrorResponse
import com.app.docservice.common.model.HealthResponse
import com.app.docservice.config.DatabaseConfig
import com.app.docservice.config.FileStorageConfig
import com.app.docservice.config.JwtConfig
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.callloging.CallLogging
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.path
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.json.Json
import org.slf4j.event.Level
import java.io.File

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    val databaseConfig = DatabaseConfig(environment.config)
    val jwtConfig = JwtConfig(environment.config)
    val fileStorageConfig = FileStorageConfig(environment.config)

    File(fileStorageConfig.storagePath).mkdirs()

    databaseConfig.init()
    environment.monitor.subscribe(io.ktor.server.application.ApplicationStopped) {
        databaseConfig.close()
    }

    val userRepository = UserRepository()
    val refreshTokenRepository = RefreshTokenRepository()
    val applicationRepository = ApplicationRepository()
    val documentRepository = DocumentRepository()

    val jwtService = JwtService(jwtConfig)
    val authService = AuthService(userRepository, refreshTokenRepository, jwtService)
    val documentService = DocumentService(fileStorageConfig, documentRepository)
    val applicationService = ApplicationService(
        applicationRepository,
        documentRepository,
        documentService
    )
    val adminService = AdminService(applicationRepository, applicationService)

    attributes.put(JwtServiceKey, jwtService)

    install(ContentNegotiation) {
        json(
            Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                prettyPrint = true
            }
        )
    }

    install(CORS) {
        anyHost()
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Patch)
        allowMethod(HttpMethod.Delete)
    }

    install(CallLogging) {
        level = Level.INFO
        filter { call -> !call.request.path().startsWith("/health") }
    }

    install(StatusPages) {
        exception<ValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Validation error"))
        }
        exception<AuthException> { call, cause ->
            call.respond(HttpStatusCode.Unauthorized, ErrorResponse(cause.message ?: "Auth error"))
        }
        exception<ForbiddenException> { call, cause ->
            call.respond(HttpStatusCode.Forbidden, ErrorResponse(cause.message ?: "Forbidden"))
        }
        exception<NotFoundException> { call, cause ->
            call.respond(HttpStatusCode.NotFound, ErrorResponse(cause.message ?: "Not found"))
        }
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Unhandled error", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("Internal server error"))
        }
    }

    routing {
        get("/health") {
            context.respond(HealthResponse("ok"))
        }

        authRoutes(authService, userRepository, jwtService)
        applicationRoutes(
            applicationService,
            applicationRepository,
            documentService,
            jwtService
        )
        adminRoutes(
            adminService,
            applicationRepository,
            documentService,
            jwtService
        )
    }
}
