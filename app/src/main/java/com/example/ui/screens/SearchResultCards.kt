package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.SearchBookResult
import com.example.data.model.SearchFinanceQuote
import com.example.data.model.SearchImageResult
import com.example.data.model.SearchInstantAnswer
import com.example.data.model.SearchProductResult
import com.example.data.model.SearchResultItem
import com.example.data.model.SearchVideoResult
import com.example.ui.components.oretmDesktopHoverBorder
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.icons.OretmRichIcons
import com.example.ui.icons.SearchTabIconKind
import com.example.ui.components.oretmImageLongPress
import com.example.ui.theme.LocalOretmColors
import kotlin.math.cos
import kotlin.math.sin

internal const val ORETM_IMAGE_USER_AGENT =
    "ORETMBrowser/4.5 (https://oretm.browser; contact@oretm.browser) Coil/2.6"

/**
 * Builds an ordered list of distinct image URLs for preview loading:
 * 1. Primary thumbnail URL
 * 2. Original full-resolution URL (if distinct)
 * 3. Open image proxy fallback via images.weserv.nl (bypassing Referer/hotlink limits)
 */
fun buildSearchImageFallbackChain(
    imageUrl: String,
    fullImageUrl: String = imageUrl
): List<String> {
    val result = mutableListOf<String>()
    val cleanThumb = imageUrl.trim()
    val cleanFull = fullImageUrl.trim()
    if (cleanThumb.startsWith("http://", ignoreCase = true) ||
        cleanThumb.startsWith("https://", ignoreCase = true)
    ) {
        result.add(cleanThumb)
    }
    if ((cleanFull.startsWith("http://", ignoreCase = true) ||
            cleanFull.startsWith("https://", ignoreCase = true)) &&
        cleanFull != cleanThumb
    ) {
        result.add(cleanFull)
    }
    val proxyBase = cleanFull.takeIf {
        it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
    } ?: cleanThumb.takeIf {
        it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
    }
    if (!proxyBase.isNullOrBlank() && !proxyBase.contains("weserv.nl", ignoreCase = true)) {
        val withoutScheme = proxyBase
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("HTTPS://")
            .removePrefix("HTTP://")
        val proxied = "https://images.weserv.nl/?url=$withoutScheme&w=600&output=jpg&q=82"
        if (proxied !in result) {
            result.add(proxied)
        }
    }
    return result
}

/**
 * Clean media container showing real network images with proper User-Agent,
 * no Referer header, and automatic fallback (thumbnail -> original -> weserv.nl proxy).
 */
@Composable
internal fun SearchPhotoBox(
    imageUrl: String,
    fallbackSeed: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    fullImageUrl: String = imageUrl,
    iconKind: SearchTabIconKind = SearchTabIconKind.IMAGES
) {
    val context = LocalContext.current
    val chain = remember(imageUrl, fullImageUrl) {
        buildSearchImageFallbackChain(imageUrl = imageUrl, fullImageUrl = fullImageUrl)
    }
    var fallbackIndex by remember(imageUrl, fullImageUrl) { mutableIntStateOf(0) }
    val activeUrl = chain.getOrNull(fallbackIndex)

    val placeholderBg = Brush.linearGradient(
        listOf(
            Color(0xFF141B29),
            Color(0xFF1D283A)
        )
    )
    if (activeUrl != null) {
        val request = remember(activeUrl, context) {
            ImageRequest.Builder(context)
                .data(activeUrl)
                .setHeader("User-Agent", ORETM_IMAGE_USER_AGENT)
                .removeHeader("Referer")
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .crossfade(true)
                .build()
        }
        SubcomposeAsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            onError = {
                if (fallbackIndex < chain.lastIndex) {
                    fallbackIndex += 1
                }
            },
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(placeholderBg),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color(0xFF60A5FA)
                    )
                }
            },
            error = {
                if (fallbackIndex < chain.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(placeholderBg),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF60A5FA)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(placeholderBg),
                        contentAlignment = Alignment.Center
                    ) {
                        OretmRichIcons.SearchTabIcon(
                            kind = iconKind,
                            tint = Color(0xFF64748B),
                            size = 24.dp
                        )
                    }
                }
            },
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(placeholderBg),
            contentAlignment = Alignment.Center
        ) {
            OretmRichIcons.SearchTabIcon(
                kind = iconKind,
                tint = Color(0xFF60A5FA).copy(alpha = 0.78f),
                size = 26.dp
            )
        }
    }
}

@Composable
internal fun SearchInstantAnswerCard(
    answer: SearchInstantAnswer,
    onOpen: () -> Unit
) {
    val ext = LocalOretmColors.current
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpen)
            .testTag("search_instant_answer_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = answer.sourceLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = answer.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = answer.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (answer.imageUrl.isNotBlank()) {
                    SearchPhotoBox(
                        imageUrl = answer.imageUrl,
                        fallbackSeed = answer.title,
                        contentDescription = answer.title,
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ext.barBackground)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Открыть статью в браузере",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                OretmIcons.ArrowForward(size = 14.dp, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
internal fun SearchResultCard(
    item: SearchResultItem,
    onClick: () -> Unit
) {
    val ext = LocalOretmColors.current
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("search_result_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (ext.isDark) 0.72f else 0.86f),
        border = BorderStroke(0.8.dp, ext.glassBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.displayDomain.take(1).uppercase().ifBlank { "S" },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.displayDomain,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.publishedLabel.isNotBlank()) {
                        Text(
                            text = item.publishedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.snippet,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
internal fun SearchImageGridCard(
    item: SearchImageResult,
    onClick: () -> Unit,
    onLongPress: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val hoverAccent = LocalOretmColors.current.accent
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .oretmDesktopHoverBorder(
                shape = RoundedCornerShape(16.dp),
                hoverColor = hoverAccent.copy(alpha = 0.75f)
            )
            .oretmImageLongPress(onLongPress = onLongPress)
            .clickable(onClick = onClick)
            .testTag("search_image_card"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (LocalOretmColors.current.isDark) 0.72f else 0.86f),
        border = BorderStroke(0.7.dp, LocalOretmColors.current.glassBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
            ) {
                SearchPhotoBox(
                    imageUrl = item.imageUrl,
                    fullImageUrl = item.fullImageUrl,
                    fallbackSeed = item.title + item.domain,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = item.dimensions,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.domain,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun SearchVideoCard(
    item: SearchVideoResult,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("search_video_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (LocalOretmColors.current.isDark) 0.72f else 0.86f),
        border = BorderStroke(0.8.dp, LocalOretmColors.current.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(82.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                SearchPhotoBox(
                    imageUrl = item.thumbnailUrl,
                    fallbackSeed = item.title + item.channel,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize(),
                    iconKind = SearchTabIconKind.VIDEOS
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.66f)),
                    contentAlignment = Alignment.Center
                ) {
                    OretmMenuIcons.PlayIcon(size = 16.dp, tint = Color.White)
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                ) {
                    Text(
                        text = item.duration,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.channel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
                Text(
                    text = item.viewsLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun SearchProductCard(
    item: SearchProductResult,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("search_product_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (LocalOretmColors.current.isDark) 0.72f else 0.86f),
        border = BorderStroke(0.8.dp, LocalOretmColors.current.glassBorder)
    ) {
        Column {
            SearchPhotoBox(
                imageUrl = item.imageUrl,
                fallbackSeed = item.store + item.title,
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp),
                iconKind = SearchTabIconKind.SHOPPING
            )
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.priceLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF10B981)
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.rating > 0f) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        VectorMiniStar(color = Color(0xFFFBBF24))
                        Text(
                            text = if (item.reviewsCount > 0) "${item.rating} (${item.reviewsCount})" else "${item.rating}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = item.store,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun SearchBookCard(
    item: SearchBookResult,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("search_book_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (LocalOretmColors.current.isDark) 0.72f else 0.86f),
        border = BorderStroke(0.8.dp, LocalOretmColors.current.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            SearchPhotoBox(
                imageUrl = item.coverUrl,
                fallbackSeed = item.title + item.author,
                contentDescription = item.title,
                modifier = Modifier
                    .width(60.dp)
                    .height(86.dp)
                    .clip(RoundedCornerShape(10.dp)),
                iconKind = SearchTabIconKind.BOOKS
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.author} • ${item.year}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun SearchFinanceQuoteCard(
    item: SearchFinanceQuote,
    onClick: () -> Unit
) {
    val deltaColor = if (item.isPositive) Color(0xFF10B981) else Color(0xFFEF4444)
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("search_finance_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = if (LocalOretmColors.current.isDark) 0.72f else 0.86f),
        border = BorderStroke(0.8.dp, LocalOretmColors.current.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.symbol,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.priceLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = deltaColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = item.changePercent,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = deltaColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun SearchWebOnlyRow(
    item: SearchResultItem,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
            .testTag("search_web_only_row")
    ) {
        Text(
            text = item.displayDomain,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF34D399),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = Color(0xFF60A5FA),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.snippet,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
    }
}

@Composable
private fun VectorMiniStar(color: Color) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val p = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) size.width * 0.46f else size.width * 0.20f
            val a = Math.toRadians((-90 + i * 36).toDouble())
            val x = cx + (r * cos(a)).toFloat()
            val y = cy + (r * sin(a)).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        drawPath(p, color)
    }
}
