package com.app.docservice.config

import io.ktor.server.config.ApplicationConfig

class JwtConfig(config: ApplicationConfig) {
    val secret: String = System.getenv("JWT_SECRET")
        ?: config.propertyOrNull("jwt.secret")?.getString()
        ?: "dev-secret-key-min-32-characters-long!!"
    val issuer: String = System.getenv("JWT_ISSUER")
        ?: config.propertyOrNull("jwt.issuer")?.getString()
        ?: "http://localhost:8080"
    val audience: String = System.getenv("JWT_AUDIENCE")
        ?: config.propertyOrNull("jwt.audience")?.getString()
        ?: "api-consumers"
}
