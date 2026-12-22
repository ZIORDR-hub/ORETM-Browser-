package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.HistoryEntity
import com.example.data.model.ReaderArticle
import com.example.data.model.ReaderFontStyle
import com.example.data.model.ReaderThemeStyle
import com.example.ui.icons.OretmIcons
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.PlayfairFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    historyItems: List<HistoryEntity>,
    onOpenUrl: (String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    val timeFormatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale("ru")) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            LibraryTopBar(
                title = "История",
                onBack = onBack,
                actionContent = {
                    if (historyItems.isNotEmpty()) {
                        TextButton(onClick = onClearAll, modifier = Modifier.testTag("clear_history_button")) {
                            Text("Очистить")
                        }
                    }
                }
            )

            if (historyItems.isEmpty()) {
                EmptyLibraryState(
                    title = "История пуста",
                    subtitle = "Посещённые страницы появятся здесь. Вкладки Инкогнито не сохраняются.",
                    icon = { OretmIcons.History(size = 46.dp, tint = MaterialTheme.colorScheme.primary) }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(historyItems, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenUrl(item.url) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OretmIcons.QuickSiteGlyph(
                                    url = item.url,
                                    title = item.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 20.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${timeFormatter.format(Date(item.visitedAt))} • ${item.url}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDeleteItem(item.id) }) {
                                    OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkEntity>,
    onOpenUrl: (String) -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            LibraryTopBar(
                title = "Закладки",
                onBack = onBack,
                actionContent = {
                    IconButton(onClick = onAddClick) {
                        OretmIcons.Plus(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )

            if (bookmarks.isEmpty()) {
                EmptyLibraryState(
                    title = "Нет закладок",
                    subtitle = "Сохраняйте любимые сайты, чтобы открывать их в одно касание.",
                    icon = { OretmIcons.Bookmark(size = 46.dp, filled = false, tint = MaterialTheme.colorScheme.primary) }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bookmarks, key = { it.id }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenUrl(item.url) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OretmIcons.QuickSiteGlyph(
                                    url = item.url,
                                    title = item.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 22.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.url,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDeleteBookmark(item.id) }) {
                                    OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DownloadsScreen(
    downloads: List<DownloadEntity>,
    downloadFolder: String,
    onDeleteDownload: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            LibraryTopBar(title = "Загрузки", onBack = onBack)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OretmIcons.Folder(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Папка сохранения: $downloadFolder",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (downloads.isEmpty()) {
                EmptyLibraryState(
                    title = "Загрузок пока нет",
                    subtitle = "Скачанные из интернета файлы появятся в этом списке.",
                    icon = { OretmIcons.Download(size = 46.dp, tint = MaterialTheme.colorScheme.primary) }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(downloads, key = { it.id }) { dl ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OretmIcons.Download(size = 20.dp, tint = ext.shieldGreen)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dl.fileName,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sizeLabel = if (dl.sizeBytes > 0) "${dl.sizeBytes / 1024} КБ" else "Файл"
                                    Text(
                                        text = "$sizeLabel • ${dl.localPath}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onDeleteDownload(dl.id) }) {
                                    OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReaderModeScreen(
    article: ReaderArticle,
    fontStyle: ReaderFontStyle,
    themeStyle: ReaderThemeStyle,
    fontSizeSp: Int,
    onFontStyleChange: (ReaderFontStyle) -> Unit,
    onThemeStyleChange: (ReaderThemeStyle) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onOpenExternal: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val bgColor = Color(themeStyle.bgHex)
    val textColor = Color(themeStyle.textHex)
    val readerFontFamily = when (fontStyle) {
        ReaderFontStyle.SANS -> InterFontFamily
        ReaderFontStyle.SERIF -> PlayfairFontFamily
        ReaderFontStyle.MONO -> JetBrainsMonoFontFamily
    }

    Surface(modifier = Modifier.fillMaxSize(), color = bgColor) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Reader Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        OretmIcons.ArrowBack(size = 22.dp, tint = textColor)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Режим чтения",
                        style = MaterialTheme.typography.titleLarge,
                        color = textColor
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onFontSizeChange((fontSizeSp - 2).coerceAtLeast(13)) },
                        modifier = Modifier.testTag("reader_font_minus")
                    ) {
                        Text("A-", color = textColor, style = MaterialTheme.typography.labelLarge)
                    }
                    Text("${fontSizeSp}sp", color = textColor.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                    IconButton(
                        onClick = { onFontSizeChange((fontSizeSp + 2).coerceAtMost(25)) },
                        modifier = Modifier.testTag("reader_font_plus")
                    ) {
                        Text("A+", color = textColor, style = MaterialTheme.typography.labelLarge)
                    }
                    if (article.url.isNotBlank()) {
                        IconButton(onClick = { onOpenExternal(article.url) }) {
                            OretmIcons.ExternalOpen(size = 19.dp, tint = textColor)
                        }
                    }
                }
            }

            // Reader Font & Color Controls Strip
            Surface(
                color = textColor.copy(alpha = 0.06f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReaderFontStyle.entries.forEach { style ->
                            val selected = fontStyle == style
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onFontStyleChange(style) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                            ) {
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else textColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ReaderThemeStyle.entries.forEach { rTheme ->
                            val selected = themeStyle == rTheme
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color(rTheme.bgHex))
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else textColor.copy(alpha = 0.35f),
                                        shape = CircleShape
                                    )
                                    .clickable { onThemeStyleChange(rTheme) }
                                    .testTag("reader_bg_${rTheme.name}")
                            )
                        }
                    }
                }
            }

            if (article.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Извлекаем чистый текст и изображения...", style = MaterialTheme.typography.bodyMedium, color = textColor)
                    }
                }
            } else if (article.errorMessage != null && article.paragraphs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        OretmIcons.ReaderMode(size = 48.dp, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = article.errorMessage, style = MaterialTheme.typography.bodyLarge, color = textColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(onClick = { onOpenExternal(article.url) }) {
                            OretmIcons.ExternalOpen(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Открыть в системной вкладке")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Column(modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth()) {
                            Text(
                                text = article.domain,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = article.title,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = readerFontFamily,
                                    fontSize = (fontSizeSp + 7).sp,
                                    lineHeight = (fontSizeSp + 13).sp
                                ),
                                color = textColor
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    if (article.imageUrls.isNotEmpty()) {
                        items(article.imageUrls.take(3)) { imgUrl ->
                            AsyncImage(
                                model = imgUrl,
                                contentDescription = article.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .widthIn(max = 620.dp)
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .padding(bottom = 14.dp)
                                    .clip(RoundedCornerShape(18.dp))
                            )
                        }
                    }

                    items(article.paragraphs) { paragraph ->
                        Text(
                            text = paragraph,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = readerFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.52f).sp
                            ),
                            color = textColor,
                            modifier = Modifier
                                .widthIn(max = 620.dp)
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryTopBar(
    title: String,
    onBack: () -> Unit,
    actionContent: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        actionContent()
    }
}

@Composable
private fun EmptyLibraryState(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            icon()
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
