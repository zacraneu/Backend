package com.app.docservice.application.repository

import com.app.docservice.application.model.Document
import com.app.docservice.database.schema.DocumentsTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID

class DocumentRepository {
    fun save(document: Document): Document = transaction {
        DocumentsTable.insert {
            it[id] = document.id
            it[applicationId] = document.applicationId
            it[originalFilename] = document.originalFilename
            it[storedFilename] = document.storedFilename
            it[fileSize] = document.fileSize
            it[mimeType] = document.mimeType
            it[uploadedAt] = document.uploadedAt
        }
        document
    }

    fun findById(id: UUID): Document? = transaction {
        DocumentsTable.select { DocumentsTable.id eq id }
            .map(::rowToDocument)
            .singleOrNull()
    }

    fun findByApplicationId(applicationId: UUID): List<Document> = transaction {
        DocumentsTable.select { DocumentsTable.applicationId eq applicationId }
            .orderBy(DocumentsTable.uploadedAt to SortOrder.DESC)
            .map(::rowToDocument)
    }

    fun delete(id: UUID): Unit = transaction {
        DocumentsTable.deleteWhere { DocumentsTable.id eq id }
    }

    fun deleteByApplicationId(applicationId: UUID): Unit = transaction {
        DocumentsTable.deleteWhere { DocumentsTable.applicationId eq applicationId }
    }

    private fun rowToDocument(row: ResultRow) = Document(
        id = row[DocumentsTable.id],
        applicationId = row[DocumentsTable.applicationId],
        originalFilename = row[DocumentsTable.originalFilename],
        storedFilename = row[DocumentsTable.storedFilename],
        fileSize = row[DocumentsTable.fileSize],
        mimeType = row[DocumentsTable.mimeType],
        uploadedAt = row[DocumentsTable.uploadedAt]
    )
}
