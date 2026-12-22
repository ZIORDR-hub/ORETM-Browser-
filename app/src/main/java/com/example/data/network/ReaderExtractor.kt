package com.example.data.network

import android.net.Uri
import android.text.Html
import com.example.data.model.ReaderArticle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class ReaderExtractor {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchAndExtract(url: String): ReaderArticle = withContext(Dispatchers.IO) {
        val domain = runCatching { Uri.parse(url).host.orEmpty() }.getOrDefault("")
        try {
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                )
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext ReaderArticle(
                        title = domain.ifEmpty { "Страница недоступна" },
                        url = url,
                        domain = domain,
                        isLoading = false,
                        errorMessage = "Сервер вернул код ${response.code}. Попробуйте открыть во внешней системной вкладке."
                    )
                }
                val html = response.body?.string().orEmpty()
                parseHtmlToArticle(url, domain, html)
            }
        } catch (e: Exception) {
            ReaderArticle(
                title = domain.ifEmpty { "Ошибка загрузки" },
                url = url,
                domain = domain,
                isLoading = false,
                errorMessage = "Не удалось загрузить содержимое: ${e.localizedMessage ?: "ошибка сети"}"
            )
        }
    }

    fun parseHtmlToArticle(url: String, domain: String, html: String): ReaderArticle {
        val titleMatch = Regex("(?is)<title[^>]*>(.*?)</title>").find(html)
        val rawTitle = titleMatch?.groupValues?.getOrNull(1).orEmpty()
        val cleanTitle = decodeHtml(rawTitle).ifBlank { domain }

        // Remove scripts, styles, nav, footer, aside
        var cleaned = html
            .replace(Regex("(?is)<script[^>]*>.*?</script>"), " ")
            .replace(Regex("(?is)<style[^>]*>.*?</style>"), " ")
            .replace(Regex("(?is)<noscript[^>]*>.*?</noscript>"), " ")
            .replace(Regex("(?is)<svg[^>]*>.*?</svg>"), " ")
            .replace(Regex("(?is)<nav[^>]*>.*?</nav>"), " ")
            .replace(Regex("(?is)<footer[^>]*>.*?</footer>"), " ")

        val imgRegex = Regex("(?is)<img[^>]+src=[\"']([^\"']+)[\"']")
        val images = imgRegex.findAll(cleaned)
            .mapNotNull { match ->
                val src = match.groupValues.getOrNull(1)?.trim().orEmpty()
                resolveUrl(url, src)
            }
            .filter { it.startsWith("http://") || it.startsWith("https://") }
            .distinct()
            .take(6)
            .toList()

        // Extract paragraphs and headings
        val blockRegex = Regex("(?is)<(p|h1|h2|h3|li|blockquote)[^>]*>(.*?)</\\1>")
        val paragraphs = blockRegex.findAll(cleaned)
            .map { decodeHtml(it.groupValues[2].replace(Regex("<[^>]+>"), " ")).trim() }
            .filter { it.length >= 35 }
            .distinct()
            .take(60)
            .toList()

        val fallbackParagraphs = if (paragraphs.isEmpty()) {
            val plain = decodeHtml(cleaned.replace(Regex("<[^>]+>"), "\n"))
            plain.lines()
                .map { it.trim() }
                .filter { it.length >= 35 }
                .distinct()
                .take(40)
        } else {
            paragraphs
        }

        return ReaderArticle(
            title = cleanTitle,
            url = url,
            domain = domain,
            paragraphs = fallbackParagraphs,
            imageUrls = images,
            isLoading = false,
            errorMessage = if (fallbackParagraphs.isEmpty()) "На этой странице не обнаружен текстовый контент для режима чтения." else null
        )
    }

    private fun decodeHtml(input: String): String {
        return Html.fromHtml(input, Html.FROM_HTML_MODE_COMPACT)
            .toString()
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun resolveUrl(baseUrl: String, relative: String): String? {
        if (relative.isBlank() || relative.startsWith("data:")) return null
        return runCatching {
            val base = java.net.URI(baseUrl)
            base.resolve(relative).toString()
        }.getOrNull()
    }
}
