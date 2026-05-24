package com.app.docservice.common.util

object Constants {
    const val MAX_DOCUMENTS = 5
    const val MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024L
    const val ACCESS_TOKEN_SECONDS = 3600
    const val REFRESH_TOKEN_DAYS = 30L

    val ALLOWED_MIME_TYPES = setOf(
        "application/pdf",
        "image/jpeg",
        "image/png"
    )

    object ApplicationStatus {
        const val NEW = "NEW"
        const val REVIEWING = "REVIEWING"
        const val APPROVED = "APPROVED"
        const val REJECTED = "REJECTED"
        const val RETURNED = "RETURNED"
    }

    object UserRole {
        const val USER = "USER"
        const val ADMIN = "ADMIN"
    }
}
