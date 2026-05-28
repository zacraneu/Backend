package com.app.docservice.admin.service

import com.app.docservice.application.model.AdminReviewResponse
import com.app.docservice.application.model.ApplicationResponse
import com.app.docservice.application.model.PaginatedResponse
import com.app.docservice.application.repository.ApplicationRepository
import com.app.docservice.application.service.ApplicationService
import com.app.docservice.common.exception.NotFoundException
import com.app.docservice.common.exception.ValidationException
import com.app.docservice.common.util.Constants
import java.time.Instant
import java.util.UUID

class AdminService(
    private val applicationRepository: ApplicationRepository,
    private val applicationService: ApplicationService
) {
    fun getApplications(
        status: String?,
        page: Int,
        size: Int
    ): PaginatedResponse<ApplicationResponse> {
        val safePage = page.coerceAtLeast(0)
        val safeSize = size.coerceIn(1, 100)
        val (applications, total) = applicationRepository.findAll(safePage, safeSize, status)
        val totalPages = if (total == 0L) 0 else ((total + safeSize - 1) / safeSize).toInt()
        return PaginatedResponse(
            content = applications.map { applicationService.toResponse(it) },
            totalElements = total,
            totalPages = totalPages,
            currentPage = safePage
        )
    }

    fun getApplicationById(applicationId: UUID): ApplicationResponse {
        val application = applicationRepository.findById(applicationId)
            ?: throw NotFoundException("Application not found")
        return applicationService.toResponse(application)
    }

    fun approveApplication(applicationId: UUID, adminId: UUID): AdminReviewResponse {
        val now = Instant.now()
        val updated = updateReview(
            applicationId = applicationId,
            status = Constants.ApplicationStatus.APPROVED,
            rejectionReason = null,
            adminId = adminId,
            reviewedAt = now
        )
        return AdminReviewResponse(
            id = updated.id.toString(),
            status = updated.status,
            rejectionReason = updated.rejectionReason,
            reviewedAt = updated.reviewedAt ?: now
        )
    }

    fun rejectApplication(applicationId: UUID, adminId: UUID, rejectionReason: String?): AdminReviewResponse {
        val reason = rejectionReason?.trim()
        if (reason.isNullOrBlank()) {
            throw ValidationException("rejectionReason is required")
        }
        val now = Instant.now()
        val updated = updateReview(
            applicationId = applicationId,
            status = Constants.ApplicationStatus.REJECTED,
            rejectionReason = reason,
            adminId = adminId,
            reviewedAt = now
        )
        return AdminReviewResponse(
            id = updated.id.toString(),
            status = updated.status,
            rejectionReason = updated.rejectionReason,
            reviewedAt = updated.reviewedAt ?: now
        )
    }

    fun returnApplication(applicationId: UUID, adminId: UUID, rejectionReason: String?): AdminReviewResponse {
        val reason = rejectionReason?.trim()
        if (reason.isNullOrBlank()) {
            throw ValidationException("rejectionReason is required")
        }
        val now = Instant.now()
        val updated = updateReview(
            applicationId = applicationId,
            status = Constants.ApplicationStatus.RETURNED,
            rejectionReason = reason,
            adminId = adminId,
            reviewedAt = now
        )
        return AdminReviewResponse(
            id = updated.id.toString(),
            status = updated.status,
            rejectionReason = updated.rejectionReason,
            reviewedAt = updated.reviewedAt ?: now
        )
    }

    private fun updateReview(
        applicationId: UUID,
        status: String,
        rejectionReason: String?,
        adminId: UUID,
        reviewedAt: Instant
    ): com.app.docservice.application.model.Application {
        val current = applicationRepository.findById(applicationId)
            ?: throw NotFoundException("Application not found")
        val updated = current.copy(
            status = status,
            rejectionReason = rejectionReason,
            reviewedBy = adminId,
            reviewedAt = reviewedAt,
            updatedAt = reviewedAt
        )
        return applicationRepository.update(updated)
    }
}
