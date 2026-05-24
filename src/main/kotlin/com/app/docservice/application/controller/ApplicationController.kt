package com.app.docservice.application.controller

import com.app.docservice.application.repository.ApplicationRepository
import com.app.docservice.application.service.ApplicationService
import com.app.docservice.application.service.DocumentService
import com.app.docservice.auth.service.JwtService
import com.app.docservice.common.exception.NotFoundException
import com.app.docservice.common.exception.ValidationException
import com.app.docservice.common.middleware.requireAuthenticatedUser
import com.app.docservice.common.util.disposeFileParts
import com.app.docservice.common.util.parseApplicationMultipart
import io.ktor.http.ContentDisposition
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.response.respondFile
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route
import java.util.UUID

fun Route.applicationRoutes(
    applicationService: ApplicationService,
    applicationRepository: ApplicationRepository,
    documentService: DocumentService,
    jwtService: JwtService
) {
    route("/api/v1/applications") {
        post {
            val userId = call.requireAuthenticatedUser(jwtService)
            val multipart = call.parseApplicationMultipart()
            try {
                val response = applicationService.createApplication(
                    userId = userId,
                    fullName = multipart.fullName,
                    email = multipart.email,
                    phone = multipart.phone,
                    submissionReason = multipart.submissionReason,
                    additionalInfo = multipart.additionalInfo,
                    files = multipart.files
                )
                call.respond(HttpStatusCode.Created, response)
            } finally {
                call.disposeFileParts(multipart.files)
            }
        }

        get {
            val userId = call.requireAuthenticatedUser(jwtService)
            val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 0
            val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 20
            val status = call.request.queryParameters["status"]
            val response = applicationService.getApplications(userId, page, size, status)
            call.respond(response)
        }

        get("/{applicationId}") {
            val userId = call.requireAuthenticatedUser(jwtService)
            val applicationId = call.parameters["applicationId"]?.toUuidParam()
                ?: throw ValidationException("Missing applicationId")
            val response = applicationService.getApplicationById(userId, applicationId)
            call.respond(response)
        }

        put("/{applicationId}") {
            val userId = call.requireAuthenticatedUser(jwtService)
            val applicationId = call.parameters["applicationId"]?.toUuidParam()
                ?: throw ValidationException("Missing applicationId")
            val multipart = call.parseApplicationMultipart()
            try {
                val response = applicationService.updateApplication(
                    userId = userId,
                    applicationId = applicationId,
                    fullName = multipart.fullName,
                    email = multipart.email,
                    phone = multipart.phone,
                    submissionReason = multipart.submissionReason,
                    additionalInfo = multipart.additionalInfo,
                    files = multipart.files
                )
                call.respond(response)
            } finally {
                call.disposeFileParts(multipart.files)
            }
        }

        get("/{applicationId}/documents/{documentId}") {
            val userId = call.requireAuthenticatedUser(jwtService)
            val applicationId = call.parameters["applicationId"]?.toUuidParam()
                ?: throw ValidationException("Missing applicationId")
            val documentId = call.parameters["documentId"]?.toUuidParam()
                ?: throw ValidationException("Missing documentId")

            val application = applicationRepository.findById(applicationId)
                ?: throw NotFoundException("Application not found")
            applicationService.ensureOwner(application.userId, userId)

            val (file, document) = documentService.getDocument(documentId)
            if (document.applicationId != applicationId) {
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
    }
}

private fun String.toUuidParam(): UUID {
    return try {
        UUID.fromString(this)
    } catch (_: IllegalArgumentException) {
        throw ValidationException("Invalid UUID format")
    }
}
