package com.flexiblesoftware.wscode

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flexiblesoftware.wscode.domain.LanguageRegistry
import com.flexiblesoftware.wscode.editor.AutocompleteEngine
import com.flexiblesoftware.wscode.editor.EditorThemes
import com.flexiblesoftware.wscode.ui.MainUiState
import com.flexiblesoftware.wscode.ui.MainViewModel
import com.flexiblesoftware.wscode.ui.theme.LocalDriveTheme
import io.github.rosemoe.sora.event.ContentChangeEvent
import io.github.rosemoe.sora.event.SelectionChangeEvent
import io.github.rosemoe.sora.widget.CodeEditor
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val state by vm.ui.collectAsState()

            LaunchedEffect(intent?.data) {
                intent?.data?.let { uri -> vm.openContentUri(uri) }
            }

            LocalDriveTheme(darkTheme = state.darkTheme) {
                LocalDriveShell(vm = vm, state = state)
            }
        }
    }
}

@Composable
private fun LocalDriveShell(
    vm: MainViewModel,
    state: MainUiState
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHost = remember { SnackbarHostState() }
    val recentFiles by vm.recentFiles.collectAsState()

    var showNewFileDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showOverflow by remember { mutableStateOf(false) }
    var editorRef by remember { mutableStateOf<CodeEditor?>(null) }

    val openFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.openContentUri(uri)
    }
    val saveAsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) vm.saveActiveTabToUri(uri)
    }
    val extractZipLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.extractZipUri(uri)
    }
    val allFilesLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        vm.refreshStoragePermission()
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHost.showSnackbar(msg)
        vm.clearStatusMessage()
    }

    DisposableEffect(Unit) {
        onDispose {
            editorRef?.release()
            editorRef = null
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(300.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { vm.toggleTheme() }) {
                        Icon(
                            if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme)
                        )
                    }
                }

                LazyColumn(modifier = Modifier.fillMaxSize().padding(vertical = 8.dp)) {
                    item {
                        DrawerActionRow(Icons.Rounded.Add, stringResource(R.string.drawer_new_file)) {
                            scope.launch { drawerState.close() }
                            showNewFileDialog = true
                        }
                        DrawerActionRow(Icons.Rounded.FolderOpen, stringResource(R.string.drawer_open_file)) {
                            scope.launch { drawerState.close() }
                            openFileLauncher.launch(arrayOf("*/*"))
                        }
                        DrawerActionRow(Icons.Rounded.FolderZip, stringResource(R.string.drawer_extract_zip)) {
                            scope.launch { drawerState.close() }
                            extractZipLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed"))
                        }
                        DrawerActionRow(
                            Icons.Rounded.Storage,
                            stringResource(if (state.hasAllFilesAccess) R.string.drawer_all_files_granted else R.string.drawer_all_files_access)
                        ) {
                            scope.launch { drawerState.close() }
                            val i = Intent(
                                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            allFilesLauncher.launch(i)
                        }
                        DrawerActionRow(Icons.Rounded.Settings, stringResource(R.string.drawer_settings)) {
                            scope.launch { drawerState.close() }
                            showSettingsDialog = true
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    }

                    // Device storage browser (real files only)
                    if (state.hasAllFilesAccess) {
                        item {
                            Text(
                                text = state.currentDirPath,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                            DrawerActionRow(Icons.Rounded.Folder, stringResource(R.string.drawer_parent_dir)) {
                                vm.navigateUpDirectory()
                            }
                        }
                        if (state.dirEntries.isEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.drawer_empty_folder),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            items(state.dirEntries, key = { it.path }) { entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (entry.isDirectory) {
                                                vm.refreshDirectory(entry.path)
                                            } else {
                                                scope.launch { drawerState.close() }
                                                vm.openFile(File(entry.path))
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        if (entry.isDirectory) Icons.Rounded.Folder else Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = if (entry.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(entry.name, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        item {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }

                    // Recent files (Room-backed, zero fake data)
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.drawer_recent_files), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (recentFiles.isEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.drawer_no_recent),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    } else {
                        items(recentFiles, key = { it.pathOrUri }) { rf ->
                            DrawerActionRow(Icons.Rounded.Description, rf.name) {
                                scope.launch { drawerState.close() }
                                vm.openRecent(rf)
                            }
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHost) },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            ) {
                // Compact Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .height(52.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Rounded.Menu, contentDescription = stringResource(R.string.cd_open_drawer))
                    }
                    Text(
                        text = state.activeTab?.title ?: stringResource(R.string.app_name),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.activeTab != null) {
                        IconButton(onClick = { vm.toggleFindBar() }) {
                            Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_find_replace))
                        }
                        IconButton(onClick = { vm.formatActiveTab() }) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = stringResource(R.string.cd_format_code))
                        }
                        IconButton(onClick = {
                            vm.saveActiveTab(onNeedSaveAs = {
                                saveAsLauncher.launch(state.activeTab?.title ?: "file.txt")
                            })
                        }) {
                            Icon(Icons.Rounded.Save, contentDescription = stringResource(R.string.cd_save))
                        }
                    }
                    Box {
                        IconButton(onClick = { showOverflow = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.cd_more_options))
                        }
                        DropdownMenu(expanded = showOverflow, onDismissRequest = { showOverflow = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_undo)) },
                                onClick = { showOverflow = false; editorRef?.undo() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_redo)) },
                                onClick = { showOverflow = false; editorRef?.redo() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_save_as)) },
                                onClick = {
                                    showOverflow = false
                                    saveAsLauncher.launch(state.activeTab?.title ?: "file.txt")
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_word_wrap)) },
                                onClick = { showOverflow = false; vm.toggleWordWrap() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_font_size_inc)) },
                                onClick = { showOverflow = false; vm.adjustFontSize(1) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_font_size_dec)) },
                                onClick = { showOverflow = false; vm.adjustFontSize(-1) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_extract_zip)) },
                                onClick = {
                                    showOverflow = false
                                    extractZipLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed"))
                                }
                            )
                        }
                    }
                }

                if (state.isBusy) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }

                // Multi-tab strip
                if (state.tabs.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.tabs.forEach { tab ->
                            val active = tab.id == state.activeTabId
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (active) MaterialTheme.colorScheme.background else Color.Transparent)
                                    .clickable { vm.selectTab(tab.id) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (tab.isDirty) "• ${tab.title}" else tab.title,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_close_tab),
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { vm.requestCloseTab(tab.id) },
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { showNewFileDialog = true }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_new_file), modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Find & Replace bar
                if (state.findVisible && state.activeTab != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = state.findQuery,
                                onValueChange = { vm.updateFindState(query = it) },
                                singleLine = true,
                                placeholder = { Text(stringResource(R.string.hint_find), fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            Text("${state.matchCount}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            IconButton(
                                onClick = {
                                    editorRef?.searcher?.search(
                                        state.findQuery,
                                        io.github.rosemoe.sora.widget.EditorSearcher.SearchOptions(
                                            !state.findMatchCase,
                                            state.findUseRegex
                                        )
                                    )
                                    editorRef?.searcher?.gotoPrevious()
                                },
                                modifier = Modifier.size(32.dp)
                            ) { Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = stringResource(R.string.cd_prev_match)) }
                            IconButton(
                                onClick = {
                                    editorRef?.searcher?.search(
                                        state.findQuery,
                                        io.github.rosemoe.sora.widget.EditorSearcher.SearchOptions(
                                            !state.findMatchCase,
                                            state.findUseRegex
                                        )
                                    )
                                    editorRef?.searcher?.gotoNext()
                                },
                                modifier = Modifier.size(32.dp)
                            ) { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_next_match)) }
                            IconButton(onClick = { vm.toggleFindBar() }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = state.replaceQuery,
                                onValueChange = { vm.updateFindState(replace = it) },
                                singleLine = true,
                                placeholder = { Text(stringResource(R.string.hint_replace), fontSize = 12.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { vm.updateFindState(matchCase = !state.findMatchCase) }) {
                                Text(
                                    stringResource(R.string.option_match_case),
                                    color = if (state.findMatchCase) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                            TextButton(onClick = { vm.updateFindState(useRegex = !state.findUseRegex) }) {
                                Text(
                                    stringResource(R.string.option_regex),
                                    color = if (state.findUseRegex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp
                                )
                            }
                            TextButton(onClick = { vm.replaceAllInActiveTab() }) {
                                Text(stringResource(R.string.action_replace_all), fontSize = 12.sp)
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                // Main Editor or Clean Empty State
                val activeTab = state.activeTab
                if (activeTab == null) {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(28.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(52.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text(stringResource(R.string.empty_editor_title), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.empty_editor_subtitle), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = { showNewFileDialog = true }) {
                                Text(stringResource(R.string.action_new_file))
                            }
                            OutlinedButton(onClick = { openFileLauncher.launch(arrayOf("*/*")) }) {
                                Text(stringResource(R.string.action_open_file))
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                CodeEditor(ctx).apply {
                                    colorScheme = if (state.darkTheme) EditorThemes.createDarkScheme() else EditorThemes.createLightScheme()
                                    setTextSize(state.fontSizeSp.toFloat())
                                    isWordwrap = state.wordWrap
                                    isLineNumberEnabled = state.lineNumbers
                                    setText(activeTab.content)
                                    subscribeEvent(ContentChangeEvent::class.java) { _, _ ->
                                        val c = cursor
                                        vm.onEditorContentChanged(
                                            text = text.toString(),
                                            cursorIndex = c.left,
                                            line = c.leftLine + 1,
                                            col = c.leftColumn + 1
                                        )
                                    }
                                    subscribeEvent(SelectionChangeEvent::class.java) { _, _ ->
                                        val c = cursor
                                        vm.onEditorContentChanged(
                                            text = text.toString(),
                                            cursorIndex = c.left,
                                            line = c.leftLine + 1,
                                            col = c.leftColumn + 1
                                        )
                                    }
                                    editorRef = this
                                }
                            },
                            update = { ed ->
                                ed.colorScheme = if (state.darkTheme) EditorThemes.createDarkScheme() else EditorThemes.createLightScheme()
                                ed.setTextSize(state.fontSizeSp.toFloat())
                                ed.isWordwrap = state.wordWrap
                                ed.isLineNumberEnabled = state.lineNumbers
                                val tag = "${activeTab.id}:${state.editorReloadTick}"
                                if (ed.tag != tag) {
                                    ed.tag = tag
                                    ed.setText(activeTab.content)
                                }
                            }
                        )
                    }

                    // Live Auto-Complete Suggestion Strip
                    if (state.suggestions.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.suggestions.forEach { suggestion ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable {
                                        val ed = editorRef ?: return@clickable
                                        val prefix = AutocompleteEngine.extractPrefix(ed.text.toString(), ed.cursor.left)
                                        val tail = suggestion.removePrefix(prefix)
                                        if (tail.isNotEmpty()) ed.insertText(tail, tail.length)
                                    }
                                ) {
                                    Text(
                                        text = suggestion,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Quick Symbol Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf("TAB", "{", "}", "(", ")", "[", "]", ";", "=", "<", ">", "/", "'", "\"", "_", ":").forEach { sym ->
                            TextButton(
                                onClick = {
                                    val txt = if (sym == "TAB") "  " else sym
                                    editorRef?.insertText(txt, txt.length)
                                },
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(sym, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                            }
                        }
                    }

                    // Status Bar
                    val lang = LanguageRegistry.findById(activeTab.languageId)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.status_format,
                                lang.displayName,
                                activeTab.cursorLine,
                                activeTab.cursorColumn,
                                "UTF-8"
                            ),
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // New File Dialog
    if (showNewFileDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFileDialog = false },
            title = { Text(stringResource(R.string.dialog_new_file_title)) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.hint_file_name)) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.createNewUntitledTab(name)
                    showNewFileDialog = false
                }) { Text(stringResource(R.string.action_create)) }
            },
            dismissButton = {
                TextButton(onClick = { showNewFileDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    // Unsaved Changes Prompt
    state.pendingCloseTabId?.let { closingId ->
        val tab = state.tabs.firstOrNull { it.id == closingId }
        if (tab != null) {
            AlertDialog(
                onDismissRequest = { vm.dismissClosePrompt() },
                title = { Text(stringResource(R.string.dialog_unsaved_title)) },
                text = { Text(stringResource(R.string.dialog_unsaved_message, tab.title)) },
                confirmButton = {
                    TextButton(onClick = {
                        vm.saveActiveTab(onNeedSaveAs = { saveAsLauncher.launch(tab.title) })
                        vm.forceCloseTab(closingId)
                    }) { Text(stringResource(R.string.action_save_and_close)) }
                },
                dismissButton = {
                    TextButton(onClick = { vm.forceCloseTab(closingId) }) {
                        Text(stringResource(R.string.action_discard), color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    }

    // Settings Dialog
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text(stringResource(R.string.dialog_settings_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.settings_dark_theme), modifier = Modifier.weight(1f))
                        Switch(checked = state.darkTheme, onCheckedChange = { vm.toggleTheme() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.settings_word_wrap), modifier = Modifier.weight(1f))
                        Switch(checked = state.wordWrap, onCheckedChange = { vm.toggleWordWrap() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.settings_line_numbers), modifier = Modifier.weight(1f))
                        Switch(checked = state.lineNumbers, onCheckedChange = { vm.toggleLineNumbers() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.settings_font_size, state.fontSizeSp), modifier = Modifier.weight(1f))
                        TextButton(onClick = { vm.adjustFontSize(-1) }) { Text("-") }
                        TextButton(onClick = { vm.adjustFontSize(1) }) { Text("+") }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) { Text(stringResource(R.string.action_ok)) }
            }
        )
    }
}

@Composable
private fun DrawerActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
