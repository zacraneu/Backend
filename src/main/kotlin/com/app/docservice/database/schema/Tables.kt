package com.app.docservice.database.schema

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.javatime.timestamp

object UsersTable : Table("users") {
    val id = uuid("id")
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val fullName = varchar("full_name", 255)
    val phone = varchar("phone", 20).nullable()
    val role = varchar("role", 20).default("USER")
    val isVerified = bool("is_verified").default(false)
    val registeredAt = timestamp("registered_at")
    val updatedAt = timestamp("updated_at")

    override val primaryKey = PrimaryKey(id)
}

object RefreshTokensTable : Table("refresh_tokens") {
    val id = uuid("id")
    val userId = uuid("user_id").references(UsersTable.id)
    val tokenHash = varchar("token_hash", 255)
    val expiresAt = timestamp("expires_at")
    val createdAt = timestamp("created_at")
    val isRevoked = bool("is_revoked").default(false)

    override val primaryKey = PrimaryKey(id)
}

object ApplicationsTable : Table("applications") {
    val id = uuid("id")
    val userId = uuid("user_id").references(UsersTable.id)
    val fullName = varchar("full_name", 255)
    val email = varchar("email", 255)
    val phone = varchar("phone", 20)
    val submissionReason = varchar("submission_reason", 500)
    val additionalInfo = varchar("additional_info", 1000).nullable()
    val status = varchar("status", 50).default("NEW")
    val rejectionReason = varchar("rejection_reason", 1000).nullable()
    val reviewedBy = uuid("reviewed_by")
        .references(UsersTable.id, onDelete = ReferenceOption.SET_NULL)
        .nullable()
    val createdAt = timestamp("created_at")
    val updatedAt = timestamp("updated_at")
    val reviewedAt = timestamp("reviewed_at").nullable()

    override val primaryKey = PrimaryKey(id)
}

object DocumentsTable : Table("documents") {
    val id = uuid("id")
    val applicationId = uuid("application_id").references(ApplicationsTable.id)
    val originalFilename = varchar("original_filename", 255)
    val storedFilename = varchar("stored_filename", 255)
    val fileSize = long("file_size")
    val mimeType = varchar("mime_type", 100)
    val uploadedAt = timestamp("uploaded_at")

    override val primaryKey = PrimaryKey(id)
}
