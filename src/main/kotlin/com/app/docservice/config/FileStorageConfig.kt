package com.app.docservice.config

import io.ktor.server.config.ApplicationConfig
import java.io.File

class FileStorageConfig(config: ApplicationConfig) {
    val storagePath: String = System.getenv("FILE_STORAGE_PATH")
        ?: config.propertyOrNull("file-storage.path")?.getString()
        ?: "./storage"

    fun documentsDir(applicationId: String): File {
        return File(storagePath, "documents/$applicationId").apply { mkdirs() }
    }
}
