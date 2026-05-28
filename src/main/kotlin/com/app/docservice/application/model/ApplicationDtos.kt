package com.app.docservice.application.model

import com.app.docservice.common.serialization.InstantSerializer
import com.app.docservice.common.serialization.NullableInstantSerializer
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
data class CreateApplicationResponse(
    val id: String,
    val userId: String,
    val status: String,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    val message: String
)

@Serializable
data class UpdateApplicationResponse(
    val id: String,
    val status: String,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant,
    val message: String
)

@Serializable
data class ApplicationResponse(
    val id: String,
    val userId: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val status: String,
    val submissionReason: String,
    val additionalInfo: String?,
    @Serializable(with = InstantSerializer::class)
    val createdAt: Instant,
    @Serializable(with = InstantSerializer::class)
    val updatedAt: Instant,
    val rejectionReason: String?,
    val reviewedBy: String?,
    @Serializable(with = NullableInstantSerializer::class)
    val reviewedAt: Instant?,
    val documents: List<DocumentResponse>
)

@Serializable
data class AdminReviewRequest(
    val rejectionReason: String? = null
)

@Serializable
data class AdminReviewResponse(
    val id: String,
    val status: String,
    val rejectionReason: String? = null,
    @Serializable(with = InstantSerializer::class)
    val reviewedAt: Instant
)

@Serializable
data class DocumentResponse(
    val id: String,
    val applicationId: String,
    val filename: String,
    val fileSize: Long,
    val mimeType: String,
    @Serializable(with = InstantSerializer::class)
    val uploadedAt: Instant
)

@Serializable
data class PaginatedResponse<T>(
    val content: List<T>,
    val totalElements: Long,
    val totalPages: Int,
    val currentPage: Int
)
