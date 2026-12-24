package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.HistoryEntity
import com.example.data.model.RecentFileRecord
import com.example.data.model.formatFileSizeRu
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedLibraryScreen(
    initialTab: Int = 0,
    historyItems: List<HistoryEntity>,
    searchHistory: List<String>,
    downloads: List<DownloadEntity>,
    recentFiles: List<RecentFileRecord>,
    bookmarks: List<BookmarkEntity>,
    onOpenUrl: (String) -> Unit,
    onRepeatSearch: (String) -> Unit,
    onDeleteHistoryItem: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onRemoveSearchQuery: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onDeleteDownload: (Long) -> Unit,
    onClearRecentFiles: () -> Unit,
    onOpenFileExplorer: () -> Unit,
    onAddBookmark: () -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    val tabs = listOf("История", "Поиск", "Загрузки", "Файлы", "Закладки")
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.forLanguageTag("ru")) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM", Locale.forLanguageTag("ru")) }

    val groupedHistory = remember(historyItems) {
        val todayCal = Calendar.getInstance()
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        fun sameDay(a: Calendar, b: Calendar): Boolean =
            a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

        historyItems.groupBy { entity ->
            val c = Calendar.getInstance().apply { timeInMillis = entity.visitedAt }
            when {
                sameDay(c, todayCal) -> "Сегодня"
                sameDay(c, yesterdayCal) -> "Вчера"
                else -> "Ранее"
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("unified_library_screen"),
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
                        modifier = Modifier.testTag("library_back_button")
                    ) {
                        OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Библиотека ORETM",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                when (selectedTab) {
                    0 -> if (historyItems.isNotEmpty()) TextButton(onClick = onClearHistory) { Text("Очистить") }
                    1 -> if (searchHistory.isNotEmpty()) TextButton(onClick = onClearSearchHistory) { Text("Очистить") }
                    3 -> if (recentFiles.isNotEmpty()) TextButton(onClick = onClearRecentFiles) { Text("Очистить") }
                    4 -> IconButton(onClick = onAddBookmark) {
                        OretmIcons.Plus(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            PrimaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                maxLines = 1,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        modifier = Modifier.testTag("library_tab_$idx")
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    if (historyItems.isEmpty()) {
                        UnifiedEmptyState("История посещений пуста", "Открытые сайты появятся здесь по датам.")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            listOf("Сегодня", "Вчера", "Ранее").forEach { groupName ->
                                val list = groupedHistory[groupName].orEmpty()
                                if (list.isNotEmpty()) {
                                    item(key = "hdr_$groupName") {
                                        Text(
                                            text = groupName,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .widthIn(max = 600.dp)
                                                .fillMaxWidth()
                                                .padding(top = 6.dp, bottom = 2.dp)
                                        )
                                    }
                                    items(list, key = { "h_${it.id}" }) { item ->
                                        LibraryItemCard(
                                            title = item.title,
                                            subtitle = "${dateFormatter.format(Date(item.visitedAt))}, ${timeFormatter.format(Date(item.visitedAt))} • ${item.url}",
                                            onClick = { onOpenUrl(item.url) },
                                            onDelete = { onDeleteHistoryItem(item.id) },
                                            leading = {
                                                OretmIcons.QuickSiteGlyph(url = item.url, title = item.title, tint = MaterialTheme.colorScheme.primary, size = 20.dp)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (searchHistory.isEmpty()) {
                        UnifiedEmptyState("История поиска пуста", "Все ваши запросы в браузере будут собраны здесь.")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            items(searchHistory, key = { "q_$it" }) { query ->
                                LibraryItemCard(
                                    title = query,
                                    subtitle = "Нажмите, чтобы повторить поиск",
                                    onClick = { onRepeatSearch(query) },
                                    onDelete = { onRemoveSearchQuery(query) },
                                    leading = {
                                        OretmIcons.Search(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                                    }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    if (downloads.isEmpty()) {
                        UnifiedEmptyState("Скачиваний пока нет", "Все загруженные файлы появятся со статусом и размером.")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            items(downloads, key = { "d_${it.id}" }) { dl ->
                                LibraryItemCard(
                                    title = dl.fileName,
                                    subtitle = "${formatFileSizeRu(dl.sizeBytes)} • ${dl.status} • ${dl.localPath}",
                                    onClick = onOpenFileExplorer,
                                    onDelete = { onDeleteDownload(dl.id) },
                                    leading = {
                                        OretmIcons.Download(size = 20.dp, tint = ext.shieldGreen)
                                    }
                                )
                            }
                        }
                    }
                }
                3 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            OutlinedButton(
                                onClick = onOpenFileExplorer,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("library_open_explorer_button")
                            ) {
                                OretmMenuIcons.ExplorerFolder(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Открыть Проводник ORETM")
                            }
                        }
                        if (recentFiles.isEmpty()) {
                            item {
                                Surface(
                                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ext.glassBorder)
                                ) {
                                    Text(
                                        text = "Здесь будут отображаться файлы, недавно открытые в Проводнике.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(18.dp)
                                    )
                                }
                            }
                        } else {
                            items(recentFiles, key = { "rf_${it.id}" }) { rf ->
                                LibraryItemCard(
                                    title = rf.name,
                                    subtitle = "${formatFileSizeRu(rf.sizeBytes)} • ${rf.category.labelRu} • ${dateFormatter.format(Date(rf.openedAtMs))}",
                                    onClick = onOpenFileExplorer,
                                    onDelete = null,
                                    leading = {
                                        OretmMenuIcons.ExplorerFolder(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                                    }
                                )
                            }
                        }
                    }
                }
                4 -> {
                    if (bookmarks.isEmpty()) {
                        UnifiedEmptyState("Нет закладок", "Сохраните любимые сайты, чтобы быстро открывать их.")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            items(bookmarks, key = { "b_${it.id}" }) { bm ->
                                LibraryItemCard(
                                    title = bm.title,
                                    subtitle = bm.url,
                                    onClick = { onOpenUrl(bm.url) },
                                    onDelete = { onDeleteBookmark(bm.id) },
                                    leading = {
                                        OretmIcons.QuickSiteGlyph(url = bm.url, title = bm.title, tint = MaterialTheme.colorScheme.primary, size = 20.dp)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryItemCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
    leading: @Composable () -> Unit
) {
    val ext = LocalOretmColors.current
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 14.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading()
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun UnifiedEmptyState(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            OretmMenuIcons.LibraryBooks(size = 48.dp, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
