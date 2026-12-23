package com.flexiblesoftware.wscode.ui

import android.app.Application
import android.net.Uri
import android.os.Environment
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.flexiblesoftware.wscode.LocalDriveApp
import com.flexiblesoftware.wscode.R
import com.flexiblesoftware.wscode.data.RecentFileEntity
import com.flexiblesoftware.wscode.domain.CodeFormatter
import com.flexiblesoftware.wscode.domain.FindReplaceEngine
import com.flexiblesoftware.wscode.domain.LanguageRegistry
import com.flexiblesoftware.wscode.domain.model.EditorTab
import com.flexiblesoftware.wscode.domain.model.FileEntry
import com.flexiblesoftware.wscode.domain.model.RecentFile
import com.flexiblesoftware.wscode.editor.AutocompleteEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class MainUiState(
    val tabs: List<EditorTab> = emptyList(),
    val activeTabId: String? = null,
    val darkTheme: Boolean = true,
    val wordWrap: Boolean = false,
    val lineNumbers: Boolean = true,
    val fontSizeSp: Int = 14,
    val currentDirPath: String = Environment.getExternalStorageDirectory().absolutePath,
    val dirEntries: List<FileEntry> = emptyList(),
    val hasAllFilesAccess: Boolean = false,
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val findVisible: Boolean = false,
    val findQuery: String = "",
    val replaceQuery: String = "",
    val findMatchCase: Boolean = false,
    val findUseRegex: Boolean = false,
    val matchCount: Int = 0,
    val suggestions: List<String> = emptyList(),
    val pendingCloseTabId: String? = null,
    val editorReloadTick: Int = 0
) {
    val activeTab: EditorTab? get() = tabs.firstOrNull { it.id == activeTabId }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LocalDriveApp
    private val prefs = app.prefs
    private val fileRepo = app.fileRepository
    private val zipExtractor = app.zipExtractor
    private val recentDao = app.database.recentFileDao()

    private val _ui = MutableStateFlow(
        MainUiState(
            darkTheme = prefs.darkTheme,
            wordWrap = prefs.wordWrap,
            lineNumbers = prefs.lineNumbers,
            fontSizeSp = prefs.fontSizeSp,
            hasAllFilesAccess = Environment.isExternalStorageManager()
        )
    )
    val ui: StateFlow<MainUiState> = _ui.asStateFlow()

    val recentFiles: StateFlow<List<RecentFile>> = recentDao.observeRecent()
        .map { list -> list.map { RecentFile(it.pathOrUri, it.name, it.isContentUri, it.lastOpenedMs) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshDirectory()
    }

    fun refreshStoragePermission() {
        val granted = Environment.isExternalStorageManager()
        _ui.update { it.copy(hasAllFilesAccess = granted) }
        if (granted) refreshDirectory()
    }

    fun refreshDirectory(path: String = _ui.value.currentDirPath) {
        viewModelScope.launch {
            val entries = fileRepo.listDirectory(File(path))
            _ui.update { it.copy(currentDirPath = path, dirEntries = entries) }
        }
    }

    fun navigateUpDirectory() {
        val parent = File(_ui.value.currentDirPath).parentFile ?: return
        if (parent.canRead()) refreshDirectory(parent.absolutePath)
    }

    fun createNewUntitledTab(fileName: String) {
        val clean = fileName.trim().ifEmpty { app.getString(R.string.untitled_file) }
        val lang = LanguageRegistry.detectByFileName(clean)
        val tab = EditorTab(
            id = UUID.randomUUID().toString(),
            title = clean,
            pathOrUri = null,
            isContentUri = false,
            content = "",
            savedContent = "",
            languageId = lang.id
        )
        _ui.update {
            it.copy(
                tabs = it.tabs + tab,
                activeTabId = tab.id,
                suggestions = emptyList(),
                editorReloadTick = it.editorReloadTick + 1
            )
        }
    }

    fun openFile(file: File) {
        val existing = _ui.value.tabs.firstOrNull { !it.isContentUri && it.pathOrUri == file.absolutePath }
        if (existing != null) {
            _ui.update { it.copy(activeTabId = existing.id, editorReloadTick = it.editorReloadTick + 1) }
            return
        }
        viewModelScope.launch {
            _ui.update { it.copy(isBusy = true, statusMessage = app.getString(R.string.msg_loading)) }
            val result = fileRepo.readText(file)
            result.onSuccess { text ->
                val lang = LanguageRegistry.detectByFileName(file.name)
                val tab = EditorTab(
                    id = UUID.randomUUID().toString(),
                    title = file.name,
                    pathOrUri = file.absolutePath,
                    isContentUri = false,
                    content = text,
                    savedContent = text,
                    languageId = lang.id
                )
                recentDao.upsert(RecentFileEntity(file.absolutePath, file.name, false, System.currentTimeMillis()))
                _ui.update {
                    it.copy(
                        tabs = it.tabs + tab,
                        activeTabId = tab.id,
                        isBusy = false,
                        statusMessage = null,
                        suggestions = emptyList(),
                        editorReloadTick = it.editorReloadTick + 1
                    )
                }
            }.onFailure { err ->
                _ui.update {
                    it.copy(
                        isBusy = false,
                        statusMessage = app.getString(R.string.msg_open_failed, err.message ?: "error")
                    )
                }
            }
        }
    }

    fun openContentUri(uri: Uri) {
        val uriStr = uri.toString()
        val existing = _ui.value.tabs.firstOrNull { it.isContentUri && it.pathOrUri == uriStr }
        if (existing != null) {
            _ui.update { it.copy(activeTabId = existing.id, editorReloadTick = it.editorReloadTick + 1) }
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isBusy = true, statusMessage = app.getString(R.string.msg_loading)) }
            runCatching {
                runCatching {
                    app.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                }
                val name = resolveDisplayName(uri)
                val text = app.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                val lang = LanguageRegistry.detectByFileName(name)
                val tab = EditorTab(
                    id = UUID.randomUUID().toString(),
                    title = name,
                    pathOrUri = uriStr,
                    isContentUri = true,
                    content = text,
                    savedContent = text,
                    languageId = lang.id
                )
                recentDao.upsert(RecentFileEntity(uriStr, name, true, System.currentTimeMillis()))
                _ui.update {
                    it.copy(
                        tabs = it.tabs + tab,
                        activeTabId = tab.id,
                        isBusy = false,
                        statusMessage = null,
                        suggestions = emptyList(),
                        editorReloadTick = it.editorReloadTick + 1
                    )
                }
            }.onFailure { err ->
                _ui.update {
                    it.copy(
                        isBusy = false,
                        statusMessage = app.getString(R.string.msg_open_failed, err.message ?: "error")
                    )
                }
            }
        }
    }

    fun saveActiveTab(onNeedSaveAs: () -> Unit = {}) {
        val tab = _ui.value.activeTab ?: return
        if (tab.pathOrUri == null) {
            onNeedSaveAs()
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val res = if (tab.isContentUri) {
                runCatching {
                    val uri = Uri.parse(tab.pathOrUri)
                    app.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter(Charsets.UTF_8)?.use {
                        it.write(tab.content)
                    } ?: throw IllegalStateException("Stream unavailable")
                }
            } else {
                fileRepo.writeText(File(tab.pathOrUri), tab.content)
            }
            res.onSuccess {
                _ui.update { state ->
                    state.copy(
                        tabs = state.tabs.map { if (it.id == tab.id) it.copy(savedContent = it.content) else it },
                        statusMessage = app.getString(R.string.msg_saved, tab.title)
                    )
                }
            }.onFailure { err ->
                _ui.update { it.copy(statusMessage = app.getString(R.string.msg_save_failed, err.message ?: "error")) }
            }
        }
    }

    fun saveActiveTabToUri(uri: Uri) {
        val tab = _ui.value.activeTab ?: return
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                runCatching {
                    app.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                }
                app.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter(Charsets.UTF_8)?.use {
                    it.write(tab.content)
                } ?: throw IllegalStateException("Stream unavailable")
                val name = resolveDisplayName(uri)
                val lang = LanguageRegistry.detectByFileName(name)
                recentDao.upsert(RecentFileEntity(uri.toString(), name, true, System.currentTimeMillis()))
                _ui.update { state ->
                    state.copy(
                        tabs = state.tabs.map {
                            if (it.id == tab.id) it.copy(
                                title = name,
                                pathOrUri = uri.toString(),
                                isContentUri = true,
                                savedContent = it.content,
                                languageId = lang.id
                            ) else it
                        },
                        statusMessage = app.getString(R.string.msg_saved, name)
                    )
                }
            }.onFailure { err ->
                _ui.update { it.copy(statusMessage = app.getString(R.string.msg_save_failed, err.message ?: "error")) }
            }
        }
    }

    fun onEditorContentChanged(text: String, cursorIndex: Int, line: Int, col: Int) {
        val activeId = _ui.value.activeTabId ?: return
        val activeLang = _ui.value.activeTab?.languageId ?: "text"
        val prefix = AutocompleteEngine.extractPrefix(text, cursorIndex)
        val suggestions = AutocompleteEngine.suggest(text, prefix, activeLang)
        _ui.update { state ->
            state.copy(
                tabs = state.tabs.map {
                    if (it.id == activeId) it.copy(content = text, cursorLine = line, cursorColumn = col) else it
                },
                suggestions = suggestions
            )
        }
    }

    fun selectTab(tabId: String) {
        _ui.update { it.copy(activeTabId = tabId, suggestions = emptyList(), editorReloadTick = it.editorReloadTick + 1) }
    }

    fun requestCloseTab(tabId: String) {
        val tab = _ui.value.tabs.firstOrNull { it.id == tabId } ?: return
        if (tab.isDirty) {
            _ui.update { it.copy(pendingCloseTabId = tabId) }
        } else {
            forceCloseTab(tabId)
        }
    }

    fun dismissClosePrompt() {
        _ui.update { it.copy(pendingCloseTabId = null) }
    }

    fun forceCloseTab(tabId: String) {
        _ui.update { state ->
            val updated = state.tabs.filterNot { it.id == tabId }
            val nextActive = if (state.activeTabId == tabId) updated.lastOrNull()?.id else state.activeTabId
            state.copy(
                tabs = updated,
                activeTabId = nextActive,
                pendingCloseTabId = null,
                suggestions = emptyList(),
                editorReloadTick = state.editorReloadTick + 1
            )
        }
    }

    fun formatActiveTab() {
        val tab = _ui.value.activeTab ?: return
        viewModelScope.launch {
            val formatted = withContext(Dispatchers.Default) {
                CodeFormatter.format(tab.content, tab.languageId)
            }
            if (formatted == tab.content) {
                _ui.update { it.copy(statusMessage = app.getString(R.string.msg_format_noop)) }
            } else {
                _ui.update { state ->
                    state.copy(
                        tabs = state.tabs.map { if (it.id == tab.id) it.copy(content = formatted) else it },
                        statusMessage = app.getString(R.string.msg_formatted),
                        editorReloadTick = state.editorReloadTick + 1
                    )
                }
            }
        }
    }

    fun extractZipUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _ui.update { it.copy(isBusy = true, statusMessage = app.getString(R.string.msg_extracting)) }
            val name = resolveDisplayName(uri).substringBeforeLast('.')
            val destBase = if (Environment.isExternalStorageManager()) {
                File(_ui.value.currentDirPath, "${name}_extracted")
            } else {
                File(app.getExternalFilesDir(null) ?: app.filesDir, "${name}_extracted")
            }
            runCatching {
                val input = app.contentResolver.openInputStream(uri) ?: throw IllegalStateException("Cannot open ZIP")
                input.use { stream ->
                    zipExtractor.extractStream(stream, destBase).getOrThrow()
                }
            }.onSuccess { res ->
                refreshDirectory(destBase.absolutePath)
                _ui.update {
                    it.copy(
                        isBusy = false,
                        statusMessage = app.getString(R.string.msg_zip_extracted, res.extractedCount, destBase.name)
                    )
                }
            }.onFailure { err ->
                _ui.update {
                    it.copy(
                        isBusy = false,
                        statusMessage = app.getString(R.string.msg_zip_failed, err.message ?: "error")
                    )
                }
            }
        }
    }

    fun toggleFindBar() {
        _ui.update { it.copy(findVisible = !it.findVisible, matchCount = if (it.findVisible) 0 else it.matchCount) }
    }

    fun updateFindState(query: String? = null, replace: String? = null, matchCase: Boolean? = null, useRegex: Boolean? = null) {
        _ui.update { state ->
            val q = query ?: state.findQuery
            val r = replace ?: state.replaceQuery
            val mc = matchCase ?: state.findMatchCase
            val rx = useRegex ?: state.findUseRegex
            val count = FindReplaceEngine.findAll(state.activeTab?.content ?: "", q, mc, rx).size
            state.copy(findQuery = q, replaceQuery = r, findMatchCase = mc, findUseRegex = rx, matchCount = count)
        }
    }

    fun replaceAllInActiveTab() {
        val state = _ui.value
        val tab = state.activeTab ?: return
        val res = FindReplaceEngine.replaceAll(
            text = tab.content,
            query = state.findQuery,
            replacement = state.replaceQuery,
            matchCase = state.findMatchCase,
            useRegex = state.findUseRegex
        )
        _ui.update { s ->
            s.copy(
                tabs = s.tabs.map { if (it.id == tab.id) it.copy(content = res.text) else it },
                matchCount = 0,
                statusMessage = "${res.replacedCount} replaced",
                editorReloadTick = s.editorReloadTick + 1
            )
        }
    }

    fun toggleTheme() {
        val next = !_ui.value.darkTheme
        prefs.darkTheme = next
        _ui.update { it.copy(darkTheme = next) }
    }

    fun toggleWordWrap() {
        val next = !_ui.value.wordWrap
        prefs.wordWrap = next
        _ui.update { it.copy(wordWrap = next) }
    }

    fun toggleLineNumbers() {
        val next = !_ui.value.lineNumbers
        prefs.lineNumbers = next
        _ui.update { it.copy(lineNumbers = next) }
    }

    fun adjustFontSize(delta: Int) {
        val next = (_ui.value.fontSizeSp + delta).coerceIn(10, 26)
        prefs.fontSizeSp = next
        _ui.update { it.copy(fontSizeSp = next) }
    }

    fun clearStatusMessage() {
        _ui.update { it.copy(statusMessage = null) }
    }

    fun openRecent(recent: RecentFile) {
        if (recent.isContentUri) openContentUri(Uri.parse(recent.pathOrUri))
        else openFile(File(recent.pathOrUri))
    }

    private fun resolveDisplayName(uri: Uri): String {
        app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return c.getString(idx) ?: app.getString(R.string.untitled_file)
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: app.getString(R.string.untitled_file)
    }
}
