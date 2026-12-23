package com.flexiblesoftware.wscode.data

import com.flexiblesoftware.wscode.domain.model.FileEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class FileRepository {

    suspend fun listDirectory(dir: File): List<FileEntry> = withContext(Dispatchers.IO) {
        if (!dir.exists() || !dir.isDirectory) return@withContext emptyList()
        val children = dir.listFiles() ?: return@withContext emptyList()
        children
            .map { f ->
                FileEntry(
                    name = f.name,
                    path = f.absolutePath,
                    isDirectory = f.isDirectory,
                    sizeBytes = if (f.isDirectory) 0L else f.length(),
                    lastModified = f.lastModified()
                )
            }
            .sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
    }

    suspend fun readText(file: File): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!file.exists()) throw IOException("File does not exist: ${file.name}")
            file.readText(Charsets.UTF_8)
        }
    }

    suspend fun writeText(file: File, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            file.parentFile?.mkdirs()
            val tmp = File(file.parentFile, ".${file.name}.tmp")
            tmp.writeText(content, Charsets.UTF_8)
            if (!tmp.renameTo(file)) {
                file.writeText(content, Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    suspend fun createFile(parent: File, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = name.trim()
            if (clean.isEmpty() || clean.contains('/') || clean.contains('\\')) {
                throw IllegalArgumentException("Invalid file name")
            }
            parent.mkdirs()
            val target = File(parent, clean)
            if (!target.exists() && !target.createNewFile()) {
                throw IOException("Failed to create $clean")
            }
            target
        }
    }

    suspend fun createDirectory(parent: File, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = name.trim()
            if (clean.isEmpty() || clean.contains('/') || clean.contains('\\')) {
                throw IllegalArgumentException("Invalid folder name")
            }
            val target = File(parent, clean)
            if (!target.exists() && !target.mkdirs()) {
                throw IOException("Failed to create folder $clean")
            }
            target
        }
    }

    suspend fun delete(file: File): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val ok = if (file.isDirectory) file.deleteRecursively() else file.delete()
            if (!ok && file.exists()) throw IOException("Could not delete ${file.name}")
        }
    }
}
