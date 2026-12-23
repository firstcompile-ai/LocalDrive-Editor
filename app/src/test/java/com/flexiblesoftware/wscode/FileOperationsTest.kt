package com.flexiblesoftware.wscode

import com.flexiblesoftware.wscode.data.FileRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class FileOperationsTest {

    @Test
    fun createWriteReadDelete_roundTripWorks() = runBlocking {
        val tempDir = Files.createTempDirectory("ld_fs_test").toFile()
        try {
            val repo = FileRepository()
            val file = repo.createFile(tempDir, "notes.md").getOrThrow()
            assertTrue(file.exists())

            repo.writeText(file, "# LocalDrive").getOrThrow()
            assertEquals("# LocalDrive", repo.readText(file).getOrThrow())

            val entries = repo.listDirectory(tempDir)
            assertEquals(1, entries.size)
            assertEquals("notes.md", entries.first().name)

            repo.delete(file).getOrThrow()
            assertFalse(file.exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
