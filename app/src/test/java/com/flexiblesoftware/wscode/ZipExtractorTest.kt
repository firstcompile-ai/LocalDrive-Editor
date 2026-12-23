package com.flexiblesoftware.wscode

import com.flexiblesoftware.wscode.data.ZipExtractor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ZipExtractorTest {

    @Test
    fun extractFile_extractsValidEntries() = runBlocking {
        val tempDir = Files.createTempDirectory("ld_zip_ok").toFile()
        try {
            val zip = File(tempDir, "sample.zip")
            ZipOutputStream(FileOutputStream(zip)).use { zos ->
                zos.putNextEntry(ZipEntry("src/hello.txt"))
                zos.write("hello offline".toByteArray())
                zos.closeEntry()
            }
            val dest = File(tempDir, "out")
            val result = ZipExtractor().extractFile(zip, dest).getOrThrow()
            assertEquals(1, result.extractedCount)
            assertEquals("hello offline", File(dest, "src/hello.txt").readText())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun extractFile_blocksZipSlipTraversal() = runBlocking {
        val tempDir = Files.createTempDirectory("ld_zip_slip").toFile()
        try {
            val zip = File(tempDir, "evil.zip")
            ZipOutputStream(FileOutputStream(zip)).use { zos ->
                zos.putNextEntry(ZipEntry("../escaped.txt"))
                zos.write("bad".toByteArray())
                zos.closeEntry()
            }
            val dest = File(tempDir, "out")
            val result = ZipExtractor().extractFile(zip, dest)
            assertTrue(result.isFailure)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
