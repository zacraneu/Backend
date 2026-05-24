package com.app.docservice.application.service

import com.app.docservice.application.model.Document
import com.app.docservice.application.repository.DocumentRepository
import com.app.docservice.common.exception.NotFoundException
import com.app.docservice.common.exception.ValidationException
import com.app.docservice.common.util.Constants
import com.app.docservice.config.FileStorageConfig
import io.ktor.http.content.PartData
import io.ktor.http.content.streamProvider
import java.io.File
import java.time.Instant
import java.util.UUID

class DocumentService(
    private val fileStorageConfig: FileStorageConfig,
    private val documentRepository: DocumentRepository
) {
    fun validateFiles(files: List<PartData.FileItem>) {
        if (files.isEmpty()) {
            throw ValidationException("At least 1 document required")
        }
        if (files.size > Constants.MAX_DOCUMENTS) {
            throw ValidationException("Max ${Constants.MAX_DOCUMENTS} documents allowed")
        }

        files.forEach { file ->
            val originalName = file.originalFileName ?: "document"
            val contentType = file.contentType?.toString() ?: ""
            if (contentType !in Constants.ALLOWED_MIME_TYPES) {
                throw ValidationException("Invalid file type: $originalName")
            }
        }
    }

    suspend fun saveDocument(applicationId: UUID, fileItem: PartData.FileItem): Document {
        val originalFilename = fileItem.originalFileName ?: "document"
        val storedFilename = "${UUID.randomUUID()}_$originalFilename"
        val directory = fileStorageConfig.documentsDir(applicationId.toString())
        val file = File(directory, storedFilename)

        fileItem.streamProvider().use { input ->
            file.outputStream().use { output ->
                input.transferTo(output)
            }
        }

        if (file.length() > Constants.MAX_FILE_SIZE_BYTES) {
            file.delete()
            throw ValidationException("File too large: $originalFilename")
        }

        val document = Document(
            id = UUID.randomUUID(),
            applicationId = applicationId,
            originalFilename = originalFilename,
            storedFilename = storedFilename,
            fileSize = file.length(),
            mimeType = fileItem.contentType?.toString() ?: "application/octet-stream",
            uploadedAt = Instant.now()
        )
        return documentRepository.save(document)
    }

    fun getDocument(documentId: UUID): Pair<File, Document> {
        val document = documentRepository.findById(documentId)
            ?: throw NotFoundException("Document not found")

        val file = File(
            fileStorageConfig.documentsDir(document.applicationId.toString()),
            document.storedFilename
        )
        if (!file.exists()) {
            throw NotFoundException("Document file not found")
        }
        return file to document
    }

    fun deleteDocuments(applicationId: UUID) {
        val documents = documentRepository.findByApplicationId(applicationId)
        val directory = fileStorageConfig.documentsDir(applicationId.toString())

        documents.forEach { doc ->
            val file = File(directory, doc.storedFilename)
            if (file.exists()) {
                file.delete()
            }
            documentRepository.delete(doc.id)
        }
    }

    fun deleteApplicationStorage(applicationId: UUID) {
        val directory = fileStorageConfig.documentsDir(applicationId.toString())
        directory.listFiles()?.forEach { it.delete() }
        directory.delete()
    }
}
