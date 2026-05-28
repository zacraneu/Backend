package com.app.docservice.admin.controller

import com.app.docservice.admin.service.AdminService
import com.app.docservice.application.repository.ApplicationRepository
import com.app.docservice.application.service.DocumentService
import com.app.docservice.application.model.AdminReviewRequest
import com.app.docservice.auth.service.JwtService
import com.app.docservice.common.exception.NotFoundException
import com.app.docservice.common.exception.ValidationException
import com.app.docservice.common.middleware.requireAdminRole
import com.app.docservice.common.middleware.requireAuthenticatedUser
import io.ktor.http.ContentDisposition
import io.ktor.http.HttpHeaders
import io.ktor.server.application.call
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondFile
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.route
import java.util.UUID

fun Route.adminRoutes(
    adminService: AdminService,
    applicationRepository: ApplicationRepository,
    documentService: DocumentService,
    jwtService: JwtService
) {
    route("/api/v1/admin") {
        get("/applications") {
            call.requireAuthenticatedUser(jwtService)
            call.requireAdminRole()
            val status = call.request.queryParameters["status"]
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 0
            val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 50
            call.respond(adminService.getApplications(status, page, size))
        }

        get("/applications/{id}") {
            call.requireAuthenticatedUser(jwtService)
            call.requireAdminRole()
            val applicationId = call.parameters["id"]?.toUuidParam()
                ?: throw ValidationException("Missing application id")
            call.respond(adminService.getApplicationById(applicationId))
        }

        get("/applications/{id}/documents/{docId}") {
            call.requireAuthenticatedUser(jwtService)
            call.requireAdminRole()
            val applicationId = call.parameters["id"]?.toUuidParam()
                ?: throw ValidationException("Missing application id")
            val documentId = call.parameters["docId"]?.toUuidParam()
                ?: throw ValidationException("Missing document id")

            val application = applicationRepository.findById(applicationId)
                ?: throw NotFoundException("Application not found")
            val (file, document) = documentService.getDocument(documentId)
            if (document.applicationId != application.id) {
                throw NotFoundException("Document not found")
            }

            call.response.header(
                HttpHeaders.ContentDisposition,
                ContentDisposition.Attachment
                    .withParameter(ContentDisposition.Parameters.FileName, document.originalFilename)
                    .toString()
            )
            call.response.header(HttpHeaders.ContentType, document.mimeType)
            call.respondFile(file)
        }

        patch("/applications/{id}/approve") {
            val adminId = call.requireAuthenticatedUser(jwtService)
            call.requireAdminRole()
            val applicationId = call.parameters["id"]?.toUuidParam()
                ?: throw ValidationException("Missing application id")
            call.respond(adminService.approveApplication(applicationId, adminId))
        }

        patch("/applications/{id}/reject") {
            val adminId = call.requireAuthenticatedUser(jwtService)
            call.requireAdminRole()
            val applicationId = call.parameters["id"]?.toUuidParam()
                ?: throw ValidationException("Missing application id")
            val request = call.receive<AdminReviewRequest>()
            call.respond(adminService.rejectApplication(applicationId, adminId, request.rejectionReason))
        }

        patch("/applications/{id}/return") {
            val adminId = call.requireAuthenticatedUser(jwtService)
            call.requireAdminRole()
            val applicationId = call.parameters["id"]?.toUuidParam()
                ?: throw ValidationException("Missing application id")
            val request = call.receive<AdminReviewRequest>()
            call.respond(adminService.returnApplication(applicationId, adminId, request.rejectionReason))
        }
    }
}

private fun String.toUuidParam(): UUID {
    return try {
        UUID.fromString(this)
    } catch (_: IllegalArgumentException) {
        throw ValidationException("Invalid UUID format")
    }
}
