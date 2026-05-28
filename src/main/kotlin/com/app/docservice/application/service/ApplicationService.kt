package com.app.docservice.application.service

import com.app.docservice.application.model.Application
import com.app.docservice.application.model.ApplicationResponse
import com.app.docservice.application.model.CreateApplicationResponse
import com.app.docservice.application.model.DocumentResponse
import com.app.docservice.application.model.PaginatedResponse
import com.app.docservice.application.model.UpdateApplicationResponse
import com.app.docservice.application.repository.ApplicationRepository
import com.app.docservice.application.repository.DocumentRepository
import com.app.docservice.common.exception.ForbiddenException
import com.app.docservice.common.exception.NotFoundException
import com.app.docservice.common.exception.ValidationException
import com.app.docservice.common.util.Constants
import com.app.docservice.common.util.ValidationUtil
import io.ktor.http.content.PartData
import java.time.Instant
import java.util.UUID

class ApplicationService(
    private val applicationRepository: ApplicationRepository,
    private val documentRepository: DocumentRepository,
    private val documentService: DocumentService
) {
    suspend fun createApplication(
        userId: UUID,
        fullName: String,
        email: String,
        phone: String,
        submissionReason: String,
        additionalInfo: String?,
        files: List<PartData.FileItem>
    ): CreateApplicationResponse {
        validateApplicationFields(fullName, email, phone, submissionReason, additionalInfo)
        documentService.validateFiles(files)

        val applicationId = UUID.randomUUID()
        val now = Instant.now()
        val application = Application(
            id = applicationId,
            userId = userId,
            fullName = fullName,
            email = email,
            phone = phone,
            submissionReason = submissionReason,
            additionalInfo = additionalInfo,
            status = Constants.ApplicationStatus.NEW,
            createdAt = now,
            updatedAt = now
        )
        applicationRepository.save(application)

        files.forEach { fileItem ->
            documentService.saveDocument(applicationId, fileItem)
        }

        return CreateApplicationResponse(
            id = applicationId.toString(),
            userId = userId.toString(),
            status = Constants.ApplicationStatus.NEW,
            createdAt = application.createdAt,
            message = "Application created successfully"
        )
    }

    fun getApplications(
        userId: UUID,
        page: Int,
        size: Int,
        status: String? = null
    ): PaginatedResponse<ApplicationResponse> {
        val safePage = page.coerceAtLeast(0)
        val safeSize = size.coerceIn(1, 100)
        val (applications, total) = applicationRepository.findByUserId(userId, safePage, safeSize, status)
        val totalPages = if (total == 0L) 0 else ((total + safeSize - 1) / safeSize).toInt()

        return PaginatedResponse(
            content = applications.map { toResponse(it) },
            totalElements = total,
            totalPages = totalPages,
            currentPage = safePage
        )
    }

    fun getApplicationById(userId: UUID, applicationId: UUID): ApplicationResponse {
        val application = applicationRepository.findById(applicationId)
            ?: throw NotFoundException("Application not found")
        ensureOwner(application.userId, userId)
        return toResponse(application)
    }

    suspend fun updateApplication(
        userId: UUID,
        applicationId: UUID,
        fullName: String,
        email: String,
        phone: String,
        submissionReason: String,
        additionalInfo: String?,
        files: List<PartData.FileItem>
    ): UpdateApplicationResponse {
        val application = applicationRepository.findById(applicationId)
            ?: throw NotFoundException("Application not found")
        ensureOwner(application.userId, userId)

        if (application.status != Constants.ApplicationStatus.RETURNED) {
            throw ValidationException("Can only resubmit applications with RETURNED status")
        }

        validateApplicationFields(fullName, email, phone, submissionReason, additionalInfo)
        documentService.validateFiles(files)
        documentService.deleteDocuments(applicationId)

        files.forEach { fileItem ->
            documentService.saveDocument(applicationId, fileItem)
        }

        val updated = application.copy(
            fullName = fullName,
            email = email,
            phone = phone,
            submissionReason = submissionReason,
            additionalInfo = additionalInfo,
            status = Constants.ApplicationStatus.REVIEWING,
            updatedAt = Instant.now()
        )
        applicationRepository.update(updated)

        return UpdateApplicationResponse(
            id = applicationId.toString(),
            status = Constants.ApplicationStatus.REVIEWING,
            updatedAt = updated.updatedAt,
            message = "Application updated and resubmitted"
        )
    }

    fun ensureOwner(applicationUserId: UUID, currentUserId: UUID) {
        if (applicationUserId != currentUserId) {
            throw ForbiddenException("Forbidden")
        }
    }

    private fun validateApplicationFields(
        fullName: String,
        email: String,
        phone: String,
        submissionReason: String,
        additionalInfo: String?
    ) {
        ValidationUtil.validateFullName(fullName)
        ValidationUtil.validateEmail(email)
        ValidationUtil.validatePhone(phone)
        ValidationUtil.validateSubmissionReason(submissionReason)
        ValidationUtil.validateAdditionalInfo(additionalInfo)
    }

    fun toResponse(application: Application): ApplicationResponse {
        val documents = documentRepository.findByApplicationId(application.id)
            .map {
                DocumentResponse(
                    id = it.id.toString(),
                    applicationId = it.applicationId.toString(),
                    filename = it.originalFilename,
                    fileSize = it.fileSize,
                    mimeType = it.mimeType,
                    uploadedAt = it.uploadedAt
                )
            }

        return ApplicationResponse(
            id = application.id.toString(),
            userId = application.userId.toString(),
            fullName = application.fullName,
            email = application.email,
            phone = application.phone,
            status = application.status,
            submissionReason = application.submissionReason,
            additionalInfo = application.additionalInfo,
            createdAt = application.createdAt,
            updatedAt = application.updatedAt,
            rejectionReason = application.rejectionReason,
            reviewedBy = application.reviewedBy?.toString(),
            reviewedAt = application.reviewedAt,
            documents = documents
        )
    }
}
