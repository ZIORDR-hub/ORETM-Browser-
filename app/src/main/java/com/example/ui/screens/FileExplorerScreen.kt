package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DownloadEntity
import com.example.data.model.ExplorerCategory
import com.example.data.model.ExplorerFileItem
import com.example.data.model.ExplorerSort
import com.example.data.model.classifyCategoryByName
import com.example.data.model.formatFileSizeRu
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FileExplorerScreen(
    downloads: List<DownloadEntity>,
    onFileOpened: (ExplorerFileItem) -> Unit,
    onDeleteLocalFile: (ExplorerFileItem) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val ext = LocalOretmColors.current
    var selectedCategory by remember { mutableStateOf(ExplorerCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(ExplorerSort.DATE_DESC) }
    var refreshTick by remember { mutableStateOf(0) }
    var selectedFile by remember { mutableStateOf<ExplorerFileItem?>(null) }
    var importedFiles by remember { mutableStateOf<List<ExplorerFileItem>>(emptyList()) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("ru")) }

    // Zero-permission SAF document picker (Play Policy compliant)
    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                var displayName = uri.lastPathSegment ?: "document"
                var size = 0L
                val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                        if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
                    }
                }
                val item = ExplorerFileItem(
                    id = "saf_${uri}",
                    name = displayName,
                    path = uri.toString(),
                    sizeBytes = size,
                    lastModifiedMs = System.currentTimeMillis(),
                    mimeType = mime,
                    category = classifyCategoryByName(displayName, mime),
                    isLocalAppFile = false,
                    isSuspicious = displayName.lowercase().endsWith(".apk") || displayName.lowercase().endsWith(".scr"),
                    sourceLabel = "Выбрано через SAF"
                )
                importedFiles = (listOf(item) + importedFiles).distinctBy { it.id }
                onFileOpened(item)
                selectedFile = item
            }
        }
    }

    val allFiles = remember(downloads, refreshTick, importedFiles) {
        val localFiles = buildList {
            val dirs = listOfNotNull(
                File(context.filesDir, "saved_pages"),
                File(context.filesDir, "wallpapers"),
                context.cacheDir
            )
            dirs.forEach { dir ->
                if (dir.exists()) {
                    dir.listFiles()?.filter { it.isFile }?.forEach { f ->
                        val cat = classifyCategoryByName(f.name)
                        val lower = f.name.lowercase()
                        add(
                            ExplorerFileItem(
                                id = "local_${f.absolutePath}",
                                name = f.name,
                                path = f.absolutePath,
                                sizeBytes = f.length(),
                                lastModifiedMs = f.lastModified(),
                                mimeType = if (lower.endsWith(".mht")) "multipart/related" else "application/octet-stream",
                                category = cat,
                                isLocalAppFile = true,
                                isSuspicious = lower.endsWith(".apk") || lower.endsWith(".dex") || lower.endsWith(".scr"),
                                sourceLabel = if (dir == context.cacheDir) "Кэш ORETM" else "Память ORETM"
                            )
                        )
                    }
                }
            }
            downloads.forEach { dl ->
                add(
                    ExplorerFileItem(
                        id = "dl_${dl.id}",
                        name = dl.fileName,
                        path = dl.localPath,
                        sizeBytes = dl.sizeBytes,
                        lastModifiedMs = dl.createdAt,
                        mimeType = dl.mimeType,
                        category = classifyCategoryByName(dl.fileName, dl.mimeType),
                        isLocalAppFile = false,
                        isSuspicious = dl.fileName.lowercase().endsWith(".apk"),
                        sourceLabel = "Загрузки браузера"
                    )
                )
            }
        }
        (importedFiles + localFiles).distinctBy { it.path }
    }

    val totalBytes = remember(allFiles) { allFiles.sumOf { it.sizeBytes.coerceAtLeast(0L) } }

    val filteredFiles = remember(allFiles, selectedCategory, searchQuery, sortMode) {
        val q = searchQuery.trim().lowercase()
        val matched = allFiles.filter { item ->
            val catOk = selectedCategory == ExplorerCategory.ALL || item.category == selectedCategory
            val qOk = q.isEmpty() || item.name.lowercase().contains(q) || item.sourceLabel.lowercase().contains(q)
            catOk && qOk
        }
        when (sortMode) {
            ExplorerSort.DATE_DESC -> matched.sortedByDescending { it.lastModifiedMs }
            ExplorerSort.NAME_ASC -> matched.sortedBy { it.name.lowercase() }
            ExplorerSort.SIZE_DESC -> matched.sortedByDescending { it.sizeBytes }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("file_explorer_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("explorer_back_button")
                    ) {
                        OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Проводник ORETM",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${allFiles.size} файлов • ${formatFileSizeRu(totalBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val next = ExplorerSort.entries[(sortMode.ordinal + 1) % ExplorerSort.entries.size]
                            sortMode = next
                        },
                        modifier = Modifier.testTag("explorer_sort_button")
                    ) {
                        OretmMenuIcons.SortIcon(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = { refreshTick++ },
                        modifier = Modifier.testTag("explorer_refresh_button")
                    ) {
                        OretmIcons.Refresh(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Search bar + SAF Pick button
            Row(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.glassBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OretmIcons.Search(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    "Поиск по файлам...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("explorer_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                OretmIcons.Close(size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { docPickerLauncher.launch(arrayOf("*/*")) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("explorer_pick_document_button")
                ) {
                    OretmIcons.Plus(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Файл")
                }
            }

            // Categories Row
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explorer_categories_row"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ExplorerCategory.entries, key = { it.name }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.labelRu) },
                        modifier = Modifier.testTag("explorer_cat_${cat.name}")
                    )
                }
            }

            Text(
                text = "Сортировка: ${sortMode.labelRu}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
            )

            if (filteredFiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        OretmMenuIcons.ExplorerFolder(size = 52.dp, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Файлов не найдено", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Нажмите «+ Файл» выше, чтобы безопасно открыть любой документ с устройства без широких разрешений.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("explorer_files_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(filteredFiles, key = { it.id }) { file ->
                        val catColor = Color(file.category.colorHex)
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    onFileOpened(file)
                                    selectedFile = file
                                }
                                .testTag("explorer_file_item"),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (file.isSuspicious) Color(0xFFF59E0B).copy(alpha = 0.55f) else ext.glassBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(catColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OretmMenuIcons.ExplorerFolder(size = 20.dp, tint = catColor)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatFileSizeRu(file.sizeBytes)} • ${file.category.labelRu} • ${file.sourceLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (file.isSuspicious) {
                                    OretmMenuIcons.WarningTriangle(size = 18.dp, tint = Color(0xFFF59E0B))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedFile?.let { file ->
        AlertDialog(
            onDismissRequest = { selectedFile = null },
            title = { Text("Свойства файла", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Имя: ${file.name}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                    Text("Категория: ${file.category.labelRu}", style = MaterialTheme.typography.bodySmall)
                    Text("Размер: ${formatFileSizeRu(file.sizeBytes)}", style = MaterialTheme.typography.bodySmall)
                    Text("Источник: ${file.sourceLabel}", style = MaterialTheme.typography.bodySmall)
                    Text("Изменён: ${dateFormatter.format(Date(file.lastModifiedMs))}", style = MaterialTheme.typography.bodySmall)
                    Text("Путь: ${file.path}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (file.isSuspicious) {
                        Text(
                            "Рекомендация: исполняемые файлы (.apk/.dex/.scr) стоит проверять перед установкой.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF59E0B)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedFile = null }) { Text("Закрыть") }
            },
            dismissButton = if (file.isLocalAppFile) {
                {
                    TextButton(
                        onClick = {
                            onDeleteLocalFile(file)
                            selectedFile = null
                            refreshTick++
                        }
                    ) {
                        Text("Удалить", color = MaterialTheme.colorScheme.error)
                    }
                }
            } else null
        )
    }
}
