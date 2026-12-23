package com.flexiblesoftware.wscode

import android.app.Application
import com.flexiblesoftware.wscode.data.EditorPrefs
import com.flexiblesoftware.wscode.data.FileRepository
import com.flexiblesoftware.wscode.data.LocalDriveDatabase
import com.flexiblesoftware.wscode.data.ZipExtractor

class LocalDriveApp : Application() {
    val prefs by lazy { EditorPrefs(this) }
    val database by lazy { LocalDriveDatabase.get(this) }
    val fileRepository by lazy { FileRepository() }
    val zipExtractor by lazy { ZipExtractor() }
}
