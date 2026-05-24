package com.app.docservice.common.util

import io.ktor.http.content.PartData
import io.ktor.http.content.forEachPart
import io.ktor.http.content.streamProvider
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receiveMultipart

data class ApplicationMultipartData(
    var fullName: String = "",
    var email: String = "",
    var phone: String = "",
    var submissionReason: String = "",
    var additionalInfo: String? = null,
    val files: MutableList<PartData.FileItem> = mutableListOf()
)

suspend fun ApplicationCall.parseApplicationMultipart(): ApplicationMultipartData {
    val data = ApplicationMultipartData()
    val multipart = receiveMultipart()
    multipart.forEachPart { part ->
        when (part) {
            is PartData.FormItem -> {
                when (part.name) {
                    "fullName" -> data.fullName = part.value
                    "email" -> data.email = part.value
                    "phone" -> data.phone = part.value
                    "submissionReason" -> data.submissionReason = part.value
                    "additionalInfo" -> data.additionalInfo = part.value.ifBlank { null }
                }
                part.dispose()
            }
            is PartData.FileItem -> {
                if (part.name == "documents" || part.name?.startsWith("documents") == true || part.name == null) {
                    data.files.add(part)
                } else {
                    part.dispose()
                }
            }
            else -> part.dispose()
        }
    }
    return data
}

suspend fun ApplicationCall.disposeFileParts(files: List<PartData.FileItem>) {
    files.forEach { part ->
        part.streamProvider().close()
        part.dispose()
    }
}
