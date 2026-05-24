package com.app.docservice.common.model

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(val message: String)

@Serializable
data class MessageResponse(val message: String)

@Serializable
data class HealthResponse(val status: String)
