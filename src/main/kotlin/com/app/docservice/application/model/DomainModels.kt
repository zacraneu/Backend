package com.app.docservice.application.model

import java.time.Instant
import java.util.UUID

data class Application(
    val id: UUID,
    val userId: UUID,
    val fullName: String,
    val email: String,
    val phone: String,
    val submissionReason: String,
    val additionalInfo: String?,
    val status: String,
    val rejectionReason: String? = null,
    val reviewedBy: UUID? = null,
    val createdAt: Instant,
    val updatedAt: Instant,
    val reviewedAt: Instant? = null
)

data class Document(
    val id: UUID,
    val applicationId: UUID,
    val originalFilename: String,
    val storedFilename: String,
    val fileSize: Long,
    val mimeType: String,
    val uploadedAt: Instant
)
