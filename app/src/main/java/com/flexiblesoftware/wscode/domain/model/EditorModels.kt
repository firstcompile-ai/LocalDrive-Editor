package com.flexiblesoftware.wscode.domain.model

data class EditorTab(
    val id: String,
    val title: String,
    val pathOrUri: String?,
    val isContentUri: Boolean,
    val content: String,
    val savedContent: String,
    val languageId: String,
    val cursorLine: Int = 1,
    val cursorColumn: Int = 1
) {
    val isDirty: Boolean get() = content != savedContent
}

data class FileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long
)

data class RecentFile(
    val pathOrUri: String,
    val name: String,
    val isContentUri: Boolean,
    val lastOpenedMs: Long
)

data class FindMatch(
    val start: Int,
    val end: Int
)

data class ReplaceResult(
    val text: String,
    val replacedCount: Int
)

data class ZipExtractResult(
    val extractedCount: Int,
    val destinationPath: String
)
