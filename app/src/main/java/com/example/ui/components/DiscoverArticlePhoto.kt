package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.DiscoverArticle
import com.example.data.network.NewsRepository
import com.example.ui.theme.LocalOretmColors
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

/**
 * Only real photographic drawables are used as an extreme offline fallback
 * (zero abstract pastel/gradient squares).
 */
private val RealPhotoOfflineFallbacks = listOf(
    R.drawable.wallpaper_shanghai_lights,
    R.drawable.wallpaper_istanbul_bosphorus,
    R.drawable.wallpaper_dubai_panorama,
    R.drawable.wallpaper_galata_sunset,
    R.drawable.wallpaper_castle_valley,
    R.drawable.wallpaper_cloud_temple,
    R.drawable.wallpaper_saturn_rings
)

private val lazyWikimediaCache = ConcurrentHashMap<String, String>()

internal fun buildNewsPhotoFallbackChain(rawUrl: String): List<String> {
    val clean = NewsRepository.sanitizeImageUrl(rawUrl)
    if (clean.isBlank()) return emptyList()
    val list = mutableListOf(clean)
    val stripped = clean.removePrefix("https://").removePrefix("http://")
    if (stripped.isNotBlank() && !clean.contains("images.weserv.nl")) {
        list.add("https://images.weserv.nl/?url=${Uri.encode(stripped)}&w=800&output=jpg")
    }
    return list.distinct()
}

private suspend fun fetchLazyWikimediaPhoto(article: DiscoverArticle): String {
    val keyword = NewsRepository.extractSearchKeyword(article.title, article.topic)
    lazyWikimediaCache[keyword]?.let { return it }
    val api = NewsRepository.buildWikimediaPhotoSearchUrl(keyword)
    val body = NewsRepository.fetchUrlTextCancellable(api).orEmpty()
    val url = if (body.isNotBlank()) {
        runCatching { NewsRepository.parseWikimediaFirstPhotoUrl(body) }.getOrDefault("")
    } else {
        ""
    }
    if (url.isNotBlank()) {
        lazyWikimediaCache[keyword] = url
    }
    return url
}

@Composable
internal fun ArticlePhotoView(
    article: DiscoverArticle,
    modifier: Modifier = Modifier,
    onImageLongPress: (String, String?) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val ext = LocalOretmColors.current
    val offlinePhotoRes = remember(article.id) {
        val idx = abs(article.id.hashCode() + article.topic.ordinal * 3) % RealPhotoOfflineFallbacks.size
        RealPhotoOfflineFallbacks[idx]
    }

    var wikiFallbackUrl by remember(article.id) { mutableStateOf("") }
    var wikiRequested by remember(article.id) { mutableStateOf(false) }

    val baseChain = remember(article.imageUrl, wikiFallbackUrl) {
        val primary = buildNewsPhotoFallbackChain(article.imageUrl)
        val wiki = buildNewsPhotoFallbackChain(wikiFallbackUrl)
        (primary + wiki).distinct()
    }

    var candidateIdx by remember(article.id, baseChain.size) { mutableIntStateOf(0) }
    val currentUrl = baseChain.getOrNull(candidateIdx).orEmpty()

    // Automatically resolve a real Wikimedia Commons photo if the article has no RSS photo
    // or if all RSS/proxy URLs failed to load.
    LaunchedEffect(article.id, article.imageUrl, candidateIdx, baseChain.size) {
        val shouldFetchWiki = !wikiRequested && (
            article.imageUrl.isBlank() ||
                (baseChain.isNotEmpty() && candidateIdx >= baseChain.size)
            )
        if (shouldFetchWiki) {
            wikiRequested = true
            val found = fetchLazyWikimediaPhoto(article)
            if (found.isNotBlank()) {
                wikiFallbackUrl = found
                candidateIdx = baseChain.size
            }
        }
    }

    val longPressTargetUrl = currentUrl.ifBlank { wikiFallbackUrl.ifBlank { article.imageUrl } }
    val finalModifier = if (longPressTargetUrl.isNotBlank()) {
        modifier.oretmImageLongPress { onImageLongPress(longPressTargetUrl, article.url) }
    } else {
        modifier
    }

    if (currentUrl.isNotBlank()) {
        val request = remember(currentUrl, context) {
            ImageRequest.Builder(context)
                .data(currentUrl)
                .setHeader("User-Agent", NewsRepository.ORETM_NEWS_UA)
                .removeHeader("Referer")
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .crossfade(220)
                .build()
        }
        SubcomposeAsyncImage(
            model = request,
            contentDescription = article.title,
            contentScale = ContentScale.Crop,
            onError = {
                if (candidateIdx <= baseChain.lastIndex) {
                    candidateIdx += 1
                }
            },
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ext.bgElevated.copy(alpha = 0.85f))
                )
            },
            error = {
                if (!wikiRequested || candidateIdx < baseChain.size) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ext.bgElevated.copy(alpha = 0.85f))
                    )
                } else {
                    Image(
                        painter = painterResource(id = offlinePhotoRes),
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            },
            modifier = finalModifier
        )
    } else {
        if (!wikiRequested && article.imageUrl.isBlank()) {
            Box(modifier = finalModifier.background(ext.bgElevated.copy(alpha = 0.85f)))
        } else {
            Image(
                painter = painterResource(id = offlinePhotoRes),
                contentDescription = article.title,
                contentScale = ContentScale.Crop,
                modifier = finalModifier
            )
        }
    }
}
