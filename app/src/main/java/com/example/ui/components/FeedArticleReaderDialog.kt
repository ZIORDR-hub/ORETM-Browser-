package com.example.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.DiscoverArticle
import com.example.data.model.ReaderArticle
import com.example.data.network.ReaderExtractor
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

@Composable
fun FeedArticleReaderDialog(
    article: DiscoverArticle,
    isLiked: Boolean,
    onDismiss: () -> Unit,
    onToggleLike: () -> Unit,
    onSaveBookmark: (title: String, url: String) -> Unit,
    onDiscussInAi: (DiscoverArticle, List<String>) -> Unit,
    onOpenOriginalSite: (String) -> Unit,
    onShare: (DiscoverArticle) -> Unit,
    onImageLongPress: (String, String?) -> Unit = { _, _ -> }
) {
    val ext = LocalOretmColors.current
    val accent = Color(article.topic.accentHex)
    var isBookmarked by remember(article.id) { mutableStateOf(false) }
    var readerState by remember(article.id) { mutableStateOf(ReaderArticle(isLoading = true)) }

    LaunchedEffect(article.id, article.url) {
        if (article.url.startsWith("http")) {
            val extracted = runCatching { ReaderExtractor().fetchAndExtract(article.url) }
                .getOrElse { ReaderArticle(isLoading = false, errorMessage = null) }
            readerState = extracted.copy(isLoading = false)
        } else {
            readerState = ReaderArticle(isLoading = false)
        }
    }

    val bodyParagraphs = remember(readerState.paragraphs, article.summary) {
        readerState.paragraphs.filter { it.length >= 35 }.take(40)
    }
    val galleryImages = remember(readerState.imageUrls, article.imageUrl) {
        readerState.imageUrls
            .filter { it.startsWith("https://") && it != article.imageUrl }
            .distinct()
            .take(6)
    }
    val readingMinutes = remember(bodyParagraphs, article.summary) {
        val wordCount = (article.summary + " " + bodyParagraphs.joinToString(" "))
            .split(Regex("\\s+")).count { it.isNotBlank() }
        (wordCount / 180).coerceAtLeast(1)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ext.bgPrimary)
                .testTag("feed_article_reader_dialog")
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero cover image
                item(key = "reader_hero") {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxWidth()
                            .height(290.dp)
                            .background(Color(0xFF0F172A))
                            .oretmImageLongPress(
                                onLongPress = {
                                    if (article.imageUrl.isNotBlank()) onImageLongPress(article.imageUrl, article.url)
                                }
                            )
                    ) {
                        ArticlePhotoView(
                            article = article,
                            modifier = Modifier.fillMaxSize(),
                            onImageLongPress = onImageLongPress
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.45f),
                                            Color.Transparent,
                                            ext.bgPrimary.copy(alpha = 0.96f)
                                        )
                                    )
                                )
                        )
                        // Top bar with Back/Close
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Black.copy(alpha = 0.56f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f))
                            ) {
                                Text(
                                    text = "${article.topic.displayName} • $readingMinutes мин",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.58f),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("reader_dialog_close")
                                ) {
                                    OretmIcons.Close(size = 20.dp, tint = Color.White)
                                }
                            }
                        }
                    }
                }

                // Title & meta
                item(key = "reader_header") {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 780.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = article.sourceName.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "${article.sourceName} • ${article.publishedAgo}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = ext.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = article.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                lineHeight = 30.sp
                            ),
                            color = ext.textPrimary
                        )
                        if (article.summary.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = accent.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = article.summary,
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                    color = ext.textPrimary,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }

                // Loading indicator or extracted full text
                if (readerState.isLoading) {
                    item(key = "reader_loading") {
                        Row(
                            modifier = Modifier
                                .widthIn(max = 780.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = ext.accent
                            )
                            Text(
                                text = "Загружаем полный текст и фото в режиме чтения...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.textSecondary
                            )
                        }
                    }
                } else {
                    itemsIndexed(bodyParagraphs, key = { idx, _ -> "p_$idx" }) { _, paragraph ->
                        Text(
                            text = paragraph,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 16.5.sp,
                                lineHeight = 26.sp
                            ),
                            color = ext.textPrimary.copy(alpha = 0.92f),
                            modifier = Modifier
                                .widthIn(max = 780.dp)
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 7.dp)
                        )
                    }

                    if (galleryImages.isNotEmpty()) {
                        item(key = "reader_gallery_header") {
                            Text(
                                text = "Фотографии из материала",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.textPrimary,
                                modifier = Modifier
                                    .widthIn(max = 780.dp)
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
                            )
                        }
                        itemsIndexed(galleryImages, key = { idx, _ -> "img_$idx" }) { _, imgUrl ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ext.bgCard,
                                border = BorderStroke(0.8.dp, ext.glassBorder),
                                modifier = Modifier
                                    .widthIn(max = 780.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .oretmImageLongPress(
                                        onLongPress = { onImageLongPress(imgUrl, article.url) }
                                    )
                            ) {
                                AsyncImage(
                                    model = imgUrl,
                                    contentDescription = article.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                )
                            }
                        }
                    }

                    if (bodyParagraphs.isEmpty()) {
                        item(key = "reader_empty_note") {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = ext.bgCard,
                                border = BorderStroke(0.8.dp, ext.glassBorder),
                                modifier = Modifier
                                    .widthIn(max = 780.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Полная версия доступна на сайте источника",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = "Нажмите «Открыть» внизу, чтобы загрузить интерактивную страницу, или «ORETM AI» для быстрого разбора.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Action Bar
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = ext.barBackground.copy(alpha = 0.96f),
                tonalElevation = 8.dp,
                border = BorderStroke(0.8.dp, ext.glassBorder)
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 780.dp)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReaderActionPill(
                        label = if (isLiked) "Нравится" else "Лайк",
                        tint = if (isLiked) accent else ext.textPrimary,
                        testTag = "reader_action_like",
                        onClick = onToggleLike
                    ) {
                        OretmMenuIcons.ThumbsUpIcon(size = 18.dp, filled = isLiked, tint = if (isLiked) accent else ext.textPrimary)
                    }
                    ReaderActionPill(
                        label = if (isBookmarked) "Сохранено" else "Закладка",
                        tint = if (isBookmarked) Color(0xFF10B981) else ext.textPrimary,
                        testTag = "reader_action_bookmark",
                        onClick = {
                            if (!isBookmarked) {
                                isBookmarked = true
                                onSaveBookmark(article.title, article.url)
                            }
                        }
                    ) {
                        OretmIcons.Bookmark(
                            size = 18.dp,
                            filled = isBookmarked,
                            tint = if (isBookmarked) Color(0xFF10B981) else ext.textPrimary
                        )
                    }
                    ReaderActionPill(
                        label = "ORETM AI",
                        tint = Color(0xFF8B5CF6),
                        testTag = "reader_action_ai",
                        onClick = {
                            onDismiss()
                            onDiscussInAi(article, bodyParagraphs)
                        }
                    ) {
                        OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color(0xFF8B5CF6))
                    }
                    ReaderActionPill(
                        label = "Открыть",
                        tint = ext.accent,
                        testTag = "reader_action_open_site",
                        onClick = {
                            onDismiss()
                            onOpenOriginalSite(article.url)
                        }
                    ) {
                        OretmIcons.ArrowForward(size = 18.dp, tint = ext.accent)
                    }
                    ReaderActionPill(
                        label = "Поделиться",
                        tint = ext.textPrimary,
                        testTag = "reader_action_share",
                        onClick = { onShare(article) }
                    ) {
                        OretmIcons.Share(size = 17.dp, tint = ext.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderActionPill(
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
            color = tint,
            maxLines = 1
        )
    }
}
