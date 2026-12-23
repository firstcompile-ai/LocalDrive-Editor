package com.flexiblesoftware.wscode.data

import com.flexiblesoftware.wscode.domain.model.ZipExtractResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.zip.ZipInputStream

class ZipExtractor {

    suspend fun extractFile(zipFile: File, destDir: File): Result<ZipExtractResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                FileInputStream(zipFile).use { fis ->
                    extractStreamInternal(BufferedInputStream(fis), destDir)
                }
            }
        }

    suspend fun extractStream(inputStream: InputStream, destDir: File): Result<ZipExtractResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                extractStreamInternal(BufferedInputStream(inputStream), destDir)
            }
        }

    private fun extractStreamInternal(input: InputStream, destDir: File): ZipExtractResult {
        destDir.mkdirs()
        val destCanonical = destDir.canonicalPath + File.separator
        var extracted = 0
        val buffer = ByteArray(8192)

        ZipInputStream(input).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                val outCanonical = outFile.canonicalPath
                // Zip-Slip guard: prevent writing outside destination directory
                if (!outCanonical.startsWith(destCanonical) && outCanonical != destDir.canonicalPath) {
                    throw IOException("Blocked unsafe ZIP entry: ${entry.name}")
                }
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { fos ->
                        var read = zis.read(buffer)
                        while (read != -1) {
                            fos.write(buffer, 0, read)
                            read = zis.read(buffer)
                        }
                    }
                    extracted++
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return ZipExtractResult(extractedCount = extracted, destinationPath = destDir.absolutePath)
    }
}
