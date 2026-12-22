package com.example.data.network

import android.net.Uri
import com.example.data.model.AgeFilterGroup
import com.example.data.model.DeepSearchSource
import com.example.data.model.DeepSearchSummary
import com.example.data.model.SearchBookResult
import com.example.data.model.SearchFilterState
import com.example.data.model.SearchFinanceQuote
import com.example.data.model.SearchImageResult
import com.example.data.model.SearchInstantAnswer
import com.example.data.model.SearchLanguageFilter
import com.example.data.model.SearchPageState
import com.example.data.model.SearchProductResult
import com.example.data.model.SearchResultItem
import com.example.data.model.SearchTimeFilter
import com.example.data.model.ImageOrientationFilter
import com.example.data.model.ImageSizeFilter
import com.example.data.model.ImageTypeFilter
import com.example.data.model.SearchVerticalTab
import com.example.data.model.SearchVideoResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLDecoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class SearchRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(9, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private data class CachedSearchEntry(
        val timestampMs: Long,
        val state: SearchPageState
    )

    private val searchCache = object : LinkedHashMap<String, CachedSearchEntry>(28, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedSearchEntry>?): Boolean =
            size > SEARCH_CACHE_MAX
    }

    fun clearSearchCache() {
        synchronized(searchCache) { searchCache.clear() }
    }

    suspend fun search(
        query: String,
        filters: SearchFilterState = SearchFilterState(),
        activeTab: SearchVerticalTab = SearchVerticalTab.ALL,
        ageFilterGroup: AgeFilterGroup = AgeFilterGroup.AGE_15_18_PLUS
    ): SearchPageState = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return@withContext SearchPageState()

        val cacheKey = "${cleanQuery.lowercase(Locale.ROOT)}|${filters.language}|${filters.timeRange}|${filters.exactMatch}|${filters.deepSearch}|${filters.deepImageSearch}|${filters.imageSizeFilter}|${filters.imageOrientationFilter}|${filters.imageTypeFilter}|$ageFilterGroup"
        val now = System.currentTimeMillis()
        synchronized(searchCache) {
            searchCache[cacheKey]?.takeIf { now - it.timestampMs < SEARCH_CACHE_TTL_MS }?.let { cached ->
                return@withContext cached.state.copy(
                    activeTab = activeTab,
                    elapsedSeconds = "0.01 сек. (кэш)"
                )
            }
        }

        val startedMs = now
        val effectiveQuery = if (filters.exactMatch && !cleanQuery.startsWith("\"")) {
            "\"$cleanQuery\""
        } else {
            cleanQuery
        }

        val payload = coroutineScope {
            val wikiSummaryTask = async { fetchWikipediaSummary(cleanQuery, filters) }
            val ddgInstantTask = async { fetchDuckDuckGoInstantAnswer(cleanQuery) }
            val wikiSearchTask = async { fetchWikipediaSearch(cleanQuery, filters) }
            val ddgHtmlTask = async { fetchDuckDuckGoLite(effectiveQuery, filters, ageFilterGroup) }
            val isDeepImages = filters.deepImageSearch || filters.deepSearch
            val commonsImagesTask = async { fetchWikimediaImages(cleanQuery, limit = if (isDeepImages) 30 else 20) }
            val enWikiImagesTask = async { fetchWikipediaPageImages("en", cleanQuery) }
            val ruWikiImagesTask = async { fetchWikipediaPageImages("ru", cleanQuery) }
            val openverseImagesTask = async {
                if (isDeepImages) fetchOpenverseImages(cleanQuery, filters) else emptyList()
            }
            val videosTask = async { fetchDailymotionVideos(cleanQuery) }
            val booksTask = async { fetchOpenLibraryBooks(cleanQuery) }
            val newsTask = async { fetchSearchNews(cleanQuery, filters) }
            val productsTask = async { fetchDummyJsonProducts(cleanQuery) }
            val financeTask = async { fetchLiveFinanceQuotes(cleanQuery) }

            val mergedRawImages = (
                commonsImagesTask.await() +
                    openverseImagesTask.await() +
                    enWikiImagesTask.await() +
                    ruWikiImagesTask.await()
                ).distinctBy { it.imageUrl }
            val maxImgCount = if (isDeepImages) 48 else 24
            val mergedImages = filterImagesLocally(mergedRawImages, filters)
                .ifEmpty { mergedRawImages }
                .take(maxImgCount)

            SearchPayload(
                instantAnswer = wikiSummaryTask.await() ?: ddgInstantTask.await(),
                wikiResults = wikiSearchTask.await(),
                ddgResults = ddgHtmlTask.await(),
                images = mergedImages,
                videos = videosTask.await(),
                books = booksTask.await(),
                news = newsTask.await(),
                products = productsTask.await(),
                finance = financeTask.await()
            )
        }

        val combined = (payload.ddgResults + payload.wikiResults)
            .distinctBy { it.url.lowercase().trimEnd('/') }
            .take(24)

        val finalResults = if (combined.isNotEmpty()) combined else buildDirectEngineLinks(cleanQuery)
        val finalVideos = payload.videos + buildDirectVideoSearchLinks(cleanQuery)
        val finalProducts = payload.products + buildDirectMarketplaceLinks(cleanQuery)
        val finalBooks = if (payload.books.isNotEmpty()) payload.books else buildDirectBookSearchLinks(cleanQuery)
        val finalFinance = buildQueryFinanceHeader(cleanQuery) + payload.finance

        val elapsedSec = ((System.currentTimeMillis() - startedMs).coerceAtLeast(100L) / 1000.0)
        val realCount = combined.size + payload.images.size + payload.videos.size + payload.news.size + payload.books.size

        val deepSummary = if (filters.deepSearch) {
            buildDeepSearchSummary(
                query = cleanQuery,
                instantAnswer = payload.instantAnswer,
                wikiResults = payload.wikiResults,
                newsResults = payload.news,
                webResults = finalResults,
                books = finalBooks,
                financeCount = payload.finance.size,
                imageCount = payload.images.size,
                videoCount = payload.videos.size
            )
        } else null

        val resultState = SearchPageState(
            query = cleanQuery,
            isLoading = false,
            activeTab = activeTab,
            filters = filters,
            resultCountLabel = "Найдено материалов: $realCount",
            elapsedSeconds = String.format(Locale.US, "%.2f сек.", elapsedSec),
            instantAnswer = payload.instantAnswer,
            deepSummary = deepSummary,
            results = finalResults,
            images = payload.images,
            videos = finalVideos,
            products = finalProducts,
            newsResults = payload.news,
            books = finalBooks,
            financeQuotes = finalFinance,
            errorMessage = if (combined.isEmpty() && payload.instantAnswer == null) {
                "Прямой ответ от поисковых API временно недоступен — показаны быстрые переходы"
            } else null
        )
        synchronized(searchCache) {
            searchCache[cacheKey] = CachedSearchEntry(System.currentTimeMillis(), resultState)
        }
        resultState
    }

    private data class SearchPayload(
        val instantAnswer: SearchInstantAnswer?,
        val wikiResults: List<SearchResultItem>,
        val ddgResults: List<SearchResultItem>,
        val images: List<SearchImageResult>,
        val videos: List<SearchVideoResult>,
        val books: List<SearchBookResult>,
        val news: List<SearchResultItem>,
        val products: List<SearchProductResult>,
        val finance: List<SearchFinanceQuote>
    )

    private fun fetchWikipediaSummary(query: String, filters: SearchFilterState): SearchInstantAnswer? {
        val encoded = Uri.encode(query)
        val languages = if (filters.language == SearchLanguageFilter.RUSSIAN) listOf("ru") else listOf("ru", "en")
        for (lang in languages) {
            val summary = runCatching {
                val url = "https://$lang.wikipedia.org/api/rest_v1/page/summary/$encoded"
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val json = JSONObject(resp.body?.string().orEmpty())
                    val extract = HtmlEntityDecoder.stripTagsAndDecode(json.optString("extract"))
                    if (extract.length < 30) return@use null
                    val pageUrl = json.optJSONObject("content_urls")
                        ?.optJSONObject("mobile")
                        ?.optString("page")
                        .orEmpty()
                        .ifBlank { "https://$lang.wikipedia.org/wiki/$encoded" }
                    val thumb = json.optJSONObject("thumbnail")?.optString("source").orEmpty()
                    SearchInstantAnswer(
                        title = HtmlEntityDecoder.decode(json.optString("title")).ifBlank { query },
                        summary = extract.take(460),
                        sourceUrl = pageUrl,
                        sourceLabel = if (lang == "ru") "Википедия" else "Wikipedia",
                        imageUrl = thumb
                    )
                }
            }.getOrNull()
            if (summary != null) return summary
        }
        return null
    }

    private fun fetchDuckDuckGoInstantAnswer(query: String): SearchInstantAnswer? {
        val encoded = Uri.encode(query)
        return runCatching {
            val url = "https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string().orEmpty())
                val abstractText = HtmlEntityDecoder.stripTagsAndDecode(json.optString("AbstractText"))
                if (abstractText.length < 24) return null
                val abstractUrl = json.optString("AbstractURL").ifBlank { "https://duckduckgo.com/?q=$encoded" }
                val heading = HtmlEntityDecoder.decode(json.optString("Heading")).ifBlank { query }
                val rawImg = json.optString("Image")
                val imageUrl = when {
                    rawImg.startsWith("http") -> rawImg
                    rawImg.startsWith("/") -> "https://duckduckgo.com$rawImg"
                    else -> ""
                }
                val source = json.optString("AbstractSource").ifBlank { "DuckDuckGo" }
                SearchInstantAnswer(
                    title = heading,
                    summary = abstractText.take(460),
                    sourceUrl = abstractUrl,
                    sourceLabel = source,
                    imageUrl = imageUrl
                )
            }
        }.getOrNull()
    }

    private fun fetchWikipediaSearch(query: String, filters: SearchFilterState): List<SearchResultItem> {
        val host = if (filters.language == SearchLanguageFilter.RUSSIAN) "ru.wikipedia.org" else "ru.wikipedia.org"
        return runCatching {
            val srSearch = if (filters.exactMatch) "\"$query\"" else query
            val url = "https://$host/w/api.php?action=query&list=search&srsearch=${Uri.encode(srSearch)}&srlimit=8&format=json"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val arr = JSONObject(resp.body?.string().orEmpty())
                    .optJSONObject("query")
                    ?.optJSONArray("search") ?: return emptyList()
                val items = mutableListOf<SearchResultItem>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val title = HtmlEntityDecoder.decode(obj.optString("title").trim())
                    if (title.isBlank()) continue
                    val snippet = HtmlEntityDecoder.stripTagsAndDecode(obj.optString("snippet"))
                    val articleUrl = "https://$host/wiki/${Uri.encode(title.replace(' ', '_'))}"
                    items.add(
                        SearchResultItem(
                            title = title,
                            url = articleUrl,
                            displayDomain = host,
                            snippet = snippet.ifBlank { "Статья в Википедии о «$title»" }
                        )
                    )
                }
                items
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchDuckDuckGoLite(
        query: String,
        filters: SearchFilterState,
        ageFilterGroup: AgeFilterGroup
    ): List<SearchResultItem> {
        val encoded = Uri.encode(query)
        val klParam = if (filters.language == SearchLanguageFilter.RUSSIAN) "&kl=ru-ru" else ""
        val kpParam = "&kp=${ageFilterGroup.safeSearchKp}"
        val dfParam = when (filters.timeRange) {
            SearchTimeFilter.ANY -> ""
            SearchTimeFilter.DAY -> "&df=d"
            SearchTimeFilter.WEEK -> "&df=w"
            SearchTimeFilter.MONTH -> "&df=m"
        }
        return runCatching {
            val req = Request.Builder()
                .url("https://html.duckduckgo.com/html/?q=$encoded$klParam$kpParam$dfParam")
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 15; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
                )
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val html = resp.body?.string().orEmpty()
                val results = mutableListOf<SearchResultItem>()
                val linkRegex = Regex(
                    "(?is)<a[^>]*class=\"[^\"]*result__a[^\"]*\"[^>]*href=\"([^\"]+)\"[^>]*>(.*?)</a>"
                )
                val snippetRegex = Regex("(?is)<a[^>]*class=\"[^\"]*result__snippet[^\"]*\"[^>]*>(.*?)</a>")
                val snippets = snippetRegex.findAll(html).map {
                    HtmlEntityDecoder.stripTagsAndDecode(it.groupValues[1])
                }.toList()

                linkRegex.findAll(html).forEachIndexed { idx, match ->
                    if (results.size >= 16) return@forEachIndexed
                    val rawHref = match.groupValues[1]
                    val resolvedUrl = unwrapDuckDuckGoUrl(rawHref) ?: return@forEachIndexed
                    if (!resolvedUrl.startsWith("http")) return@forEachIndexed
                    val title = HtmlEntityDecoder.stripTagsAndDecode(match.groupValues[2])
                        .ifBlank { return@forEachIndexed }
                    val domain = runCatching { Uri.parse(resolvedUrl).host.orEmpty() }.getOrDefault(resolvedUrl)
                    val snippet = snippets.getOrNull(idx).orEmpty()
                    results.add(
                        SearchResultItem(
                            title = title,
                            url = resolvedUrl,
                            displayDomain = domain.removePrefix("www."),
                            snippet = snippet.ifBlank { domain }
                        )
                    )
                }
                results
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Real high-quality images from Wikimedia Commons API with origin=* and
     * relaxed thumbnail filtering (skips vector/document formats, keeps raster photos).
     */
    private fun fetchWikimediaImages(query: String, limit: Int = 20): List<SearchImageResult> {
        val url = buildWikimediaCommonsImageSearchUrl(query, limit = limit)
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "ORETMBrowser/4.5 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val pages = JSONObject(resp.body?.string().orEmpty())
                    .optJSONObject("query")
                    ?.optJSONObject("pages") ?: return emptyList()
                val list = mutableListOf<SearchImageResult>()
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val obj = pages.optJSONObject(keys.next()) ?: continue
                    val info = obj.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                    val thumbUrl = info.optString("thumburl").ifBlank { info.optString("url") }
                    val fullUrl = info.optString("url").ifBlank { thumbUrl }
                    if (!thumbUrl.startsWith("http")) continue
                    val lowerCheck = (info.optString("url").ifBlank { thumbUrl }).lowercase(Locale.ROOT)
                    if (UNSUPPORTED_IMAGE_EXTENSIONS.any { lowerCheck.substringBefore('?').endsWith(it) }) continue
                    val rawTitle = HtmlEntityDecoder.decode(obj.optString("title"))
                        .removePrefix("File:")
                        .substringBeforeLast('.')
                        .replace('_', ' ')
                        .trim()
                    val w = info.optInt("width", 0)
                    val h = info.optInt("height", 0)
                    val dim = if (w > 0 && h > 0) "${w}x$h" else "HD"
                    val isPng = lowerCheck.substringBefore('?').endsWith(".png")
                    list.add(
                        SearchImageResult(
                            title = rawTitle.ifBlank { query },
                            imageUrl = thumbUrl,
                            fullImageUrl = fullUrl,
                            sourceUrl = info.optString("descriptionurl").ifBlank { fullUrl },
                            domain = "commons.wikimedia.org",
                            dimensions = dim,
                            width = w,
                            height = h,
                            isTransparentPng = isPng
                        )
                    )
                }
                list.take(limit)
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Real open-licensed high-res images from Openverse API (no API key required).
     * Used when Deep Image Search is enabled to supply 30+ multi-source photos.
     */
    private fun fetchOpenverseImages(query: String, filters: SearchFilterState): List<SearchImageResult> {
        val url = buildOpenverseImageSearchUrl(query, filters)
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "ORETMBrowser/4.5 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val results = JSONObject(resp.body?.string().orEmpty()).optJSONArray("results") ?: return emptyList()
                val list = mutableListOf<SearchImageResult>()
                for (i in 0 until results.length()) {
                    val obj = results.optJSONObject(i) ?: continue
                    val thumbUrl = obj.optString("thumbnail").ifBlank { obj.optString("url") }
                    val fullUrl = obj.optString("url").ifBlank { thumbUrl }
                    if (!thumbUrl.startsWith("http")) continue
                    val lower = fullUrl.lowercase(Locale.ROOT).substringBefore('?')
                    if (UNSUPPORTED_IMAGE_EXTENSIONS.any { lower.endsWith(it) }) continue
                    val w = obj.optInt("width", 0)
                    val h = obj.optInt("height", 0)
                    val dim = if (w > 0 && h > 0) "${w}x$h" else "HD"
                    val title = HtmlEntityDecoder.decode(obj.optString("title")).trim().ifBlank { query }
                    val source = obj.optString("foreign_landing_url").ifBlank { fullUrl }
                    val provider = obj.optString("source").ifBlank { "openverse.org" }
                    list.add(
                        SearchImageResult(
                            title = title,
                            imageUrl = thumbUrl,
                            fullImageUrl = fullUrl,
                            sourceUrl = source,
                            domain = provider,
                            dimensions = dim,
                            width = w,
                            height = h,
                            isTransparentPng = lower.endsWith(".png")
                        )
                    )
                }
                list
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Parallel Wikipedia pageimages query (en / ru) with piprop=thumbnail&pithumbsize=600&origin=*
     * Ensures real photos load reliably even when Commons file search returns sparse results.
     */
    private fun fetchWikipediaPageImages(lang: String, query: String): List<SearchImageResult> {
        val url = buildWikipediaPageImagesUrl(lang, query)
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "ORETMBrowser/4.5 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val pages = JSONObject(resp.body?.string().orEmpty())
                    .optJSONObject("query")
                    ?.optJSONObject("pages") ?: return emptyList()
                val list = mutableListOf<SearchImageResult>()
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val obj = pages.optJSONObject(keys.next()) ?: continue
                    val thumb = obj.optJSONObject("thumbnail") ?: continue
                    val thumbUrl = thumb.optString("source")
                    if (!thumbUrl.startsWith("http")) continue
                    val lower = thumbUrl.lowercase(Locale.ROOT).substringBefore('?')
                    if (UNSUPPORTED_IMAGE_EXTENSIONS.any { lower.endsWith(it) }) continue
                    val title = HtmlEntityDecoder.decode(obj.optString("title")).trim()
                    val fullUrl = obj.optJSONObject("original")?.optString("source").orEmpty().ifBlank { thumbUrl }
                    val w = thumb.optInt("width", 0)
                    val h = thumb.optInt("height", 0)
                    val dim = if (w > 0 && h > 0) "${w}x$h" else "600px"
                    val pageUrl = "https://$lang.wikipedia.org/wiki/${Uri.encode(title.replace(' ', '_'))}"
                    list.add(
                        SearchImageResult(
                            title = title.ifBlank { query },
                            imageUrl = thumbUrl,
                            fullImageUrl = fullUrl,
                            sourceUrl = pageUrl,
                            domain = "$lang.wikipedia.org",
                            dimensions = dim,
                            width = w,
                            height = h,
                            isTransparentPng = lower.endsWith(".png")
                        )
                    )
                }
                list.take(10)
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Real video results via Dailymotion Public API (no API key required).
     */
    private fun fetchDailymotionVideos(query: String): List<SearchVideoResult> {
        val enc = Uri.encode(query)
        return runCatching {
            val url = "https://api.dailymotion.com/videos?search=$enc&fields=id,title,url,thumbnail_480_url,duration,views_total,owner.screenname&limit=10"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("list") ?: return emptyList()
                val out = mutableListOf<SearchVideoResult>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val title = HtmlEntityDecoder.decode(obj.optString("title").trim())
                    val watchUrl = obj.optString("url").trim()
                    if (title.isBlank() || !watchUrl.startsWith("http")) continue
                    val durSec = obj.optInt("duration", 0)
                    val durLabel = formatDuration(durSec)
                    val views = obj.optLong("views_total", 0L)
                    val viewsLabel = formatViewsCount(views)
                    val owner = obj.optString("owner.screenname").ifBlank { "Dailymotion" }
                    val thumb = obj.optString("thumbnail_480_url")
                    out.add(
                        SearchVideoResult(
                            title = title,
                            url = watchUrl,
                            channel = "$owner • Dailymotion",
                            duration = durLabel,
                            viewsLabel = viewsLabel,
                            thumbnailUrl = thumb
                        )
                    )
                }
                out
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchOpenLibraryBooks(query: String): List<SearchBookResult> {
        val enc = Uri.encode(query)
        return runCatching {
            val url = "https://openlibrary.org/search.json?q=$enc&limit=10"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val docs = JSONObject(resp.body?.string().orEmpty()).optJSONArray("docs") ?: return emptyList()
                val items = mutableListOf<SearchBookResult>()
                for (i in 0 until docs.length()) {
                    val obj = docs.optJSONObject(i) ?: continue
                    val title = HtmlEntityDecoder.decode(obj.optString("title").trim())
                    if (title.isBlank()) continue
                    val authorArr = obj.optJSONArray("author_name")
                    val author = if (authorArr != null && authorArr.length() > 0) {
                        authorArr.optString(0)
                    } else {
                        "Разные авторы"
                    }
                    val year = obj.optInt("first_publish_year", 0).takeIf { it > 0 }?.toString() ?: "—"
                    val workKey = obj.optString("key")
                    val coverId = obj.optInt("cover_i", 0)
                    val coverUrl = if (coverId > 0) "https://covers.openlibrary.org/b/id/$coverId-L.jpg" else ""
                    val subjects = obj.optJSONArray("subject")
                    val summary = if (subjects != null && subjects.length() > 0) {
                        (0 until minOf(3, subjects.length())).joinToString(" • ") { subjects.optString(it) }
                    } else {
                        "Издание в открытом каталоге Open Library"
                    }
                    items.add(
                        SearchBookResult(
                            title = title,
                            url = if (workKey.isNotBlank()) "https://openlibrary.org$workKey" else "https://openlibrary.org/search?q=$enc",
                            author = HtmlEntityDecoder.decode(author),
                            year = year,
                            summary = HtmlEntityDecoder.decode(summary),
                            coverUrl = coverUrl
                        )
                    )
                }
                items
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchDummyJsonProducts(query: String): List<SearchProductResult> {
        val enc = Uri.encode(query)
        return runCatching {
            val url = "https://dummyjson.com/products/search?q=$enc&limit=8"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("products") ?: return emptyList()
                val out = mutableListOf<SearchProductResult>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val title = HtmlEntityDecoder.decode(obj.optString("title").trim())
                    if (title.isBlank()) continue
                    val price = obj.optDouble("price", 0.0)
                    val rating = obj.optDouble("rating", 4.5).toFloat()
                    val stock = obj.optInt("stock", 0)
                    val brand = obj.optString("brand").ifBlank { obj.optString("category", "Каталог") }
                    val thumb = obj.optString("thumbnail")
                    val productEnc = Uri.encode(title)
                    out.add(
                        SearchProductResult(
                            title = title,
                            url = "https://www.google.com/search?tbm=shop&q=$productEnc",
                            store = brand,
                            priceLabel = String.format(Locale.US, "$%.2f", price),
                            rating = rating,
                            reviewsCount = stock,
                            imageUrl = thumb
                        )
                    )
                }
                out
            }
        }.getOrDefault(emptyList())
    }

    /**
     * Real live finance quotes from CoinGecko (crypto) + open.er-api.com (FX fiat).
     */
    private fun fetchLiveFinanceQuotes(query: String): List<SearchFinanceQuote> {
        val list = mutableListOf<SearchFinanceQuote>()

        // 1. Live Fiat Exchange Rates via open.er-api.com
        runCatching {
            val req = Request.Builder()
                .url("https://open.er-api.com/v6/latest/USD")
                .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use
                val rates = JSONObject(resp.body?.string().orEmpty()).optJSONObject("rates") ?: return@use
                val rub = rates.optDouble("RUB", 0.0)
                val eur = rates.optDouble("EUR", 0.0)
                val gbp = rates.optDouble("GBP", 0.0)
                val cny = rates.optDouble("CNY", 0.0)
                val tryRate = rates.optDouble("TRY", 0.0)
                val kzt = rates.optDouble("KZT", 0.0)

                if (rub > 0) {
                    list.add(
                        SearchFinanceQuote(
                            symbol = "USD/RUB",
                            name = "Доллар США / Российский рубль",
                            priceLabel = String.format(Locale.US, "%.2f ₽", rub),
                            changePercent = "Live FX",
                            isPositive = true,
                            url = "https://www.google.com/finance/quote/USD-RUB",
                            category = "Валюта"
                        )
                    )
                }
                if (eur > 0 && rub > 0) {
                    val eurRub = rub / eur
                    list.add(
                        SearchFinanceQuote(
                            symbol = "EUR/RUB",
                            name = "Евро / Российский рубль",
                            priceLabel = String.format(Locale.US, "%.2f ₽", eurRub),
                            changePercent = "Live FX",
                            isPositive = true,
                            url = "https://www.google.com/finance/quote/EUR-RUB",
                            category = "Валюта"
                        )
                    )
                    list.add(
                        SearchFinanceQuote(
                            symbol = "EUR/USD",
                            name = "Евро / Доллар США",
                            priceLabel = String.format(Locale.US, "%.4f", 1.0 / eur),
                            changePercent = "Live FX",
                            isPositive = true,
                            url = "https://www.google.com/finance/quote/EUR-USD",
                            category = "Форекс"
                        )
                    )
                }
                if (gbp > 0) {
                    list.add(
                        SearchFinanceQuote(
                            symbol = "GBP/USD",
                            name = "Фунт стерлингов / Доллар США",
                            priceLabel = String.format(Locale.US, "%.4f", 1.0 / gbp),
                            changePercent = "Live FX",
                            isPositive = true,
                            url = "https://www.google.com/finance/quote/GBP-USD",
                            category = "Форекс"
                        )
                    )
                }
                if (cny > 0 && rub > 0) {
                    list.add(
                        SearchFinanceQuote(
                            symbol = "CNY/RUB",
                            name = "Китайский юань / Российский рубль",
                            priceLabel = String.format(Locale.US, "%.2f ₽", rub / cny),
                            changePercent = "Live FX",
                            isPositive = true,
                            url = "https://www.google.com/finance/quote/CNY-RUB",
                            category = "Валюта"
                        )
                    )
                }
                if (tryRate > 0) {
                    list.add(
                        SearchFinanceQuote(
                            symbol = "USD/TRY",
                            name = "Доллар США / Турецкая лира",
                            priceLabel = String.format(Locale.US, "%.2f ₺", tryRate),
                            changePercent = "Live FX",
                            isPositive = true,
                            url = "https://www.google.com/finance/quote/USD-TRY",
                            category = "Валюта"
                        )
                    )
                }
                if (kzt > 0) {
                    list.add(
                        SearchFinanceQuote(
                            symbol = "USD/KZT",
                            name = "Доллар США / Казахстанский тенге",
                            priceLabel = String.format(Locale.US, "%.1f ₸", kzt),
                            changePercent = "Live FX",
                            isPositive = true,
                            url = "https://www.google.com/finance/quote/USD-KZT",
                            category = "Валюта"
                        )
                    )
                }
            }
        }

        // 2. Live Crypto Prices via CoinGecko Simple Price API
        runCatching {
            val req = Request.Builder()
                .url("https://api.coingecko.com/api/v3/simple/price?ids=bitcoin,ethereum,solana,the-open-network&vs_currencies=usd&include_24hr_change=true")
                .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use
                val json = JSONObject(resp.body?.string().orEmpty())
                val coins = listOf(
                    Triple("bitcoin", "BTC/USD", "Bitcoin"),
                    Triple("ethereum", "ETH/USD", "Ethereum"),
                    Triple("solana", "SOL/USD", "Solana"),
                    Triple("the-open-network", "TON/USD", "Toncoin")
                )
                coins.forEach { (id, symbol, name) ->
                    val obj = json.optJSONObject(id) ?: return@forEach
                    val usd = obj.optDouble("usd", 0.0)
                    val chg = obj.optDouble("usd_24h_change", 0.0)
                    if (usd > 0) {
                        val priceStr = if (usd >= 100) {
                            "$" + String.format(Locale.US, "%,.0f", usd).replace(',', ' ')
                        } else {
                            String.format(Locale.US, "$%.2f", usd)
                        }
                        val chgStr = String.format(Locale.US, "%+.2f%%", chg)
                        list.add(
                            SearchFinanceQuote(
                                symbol = symbol,
                                name = "$name (CoinGecko)",
                                priceLabel = priceStr,
                                changePercent = chgStr,
                                isPositive = chg >= 0.0,
                                url = "https://www.coingecko.com/en/coins/$id",
                                category = "Крипто"
                            )
                        )
                    }
                }
            }
        }

        return list
    }

    private fun fetchSearchNews(query: String, filters: SearchFilterState): List<SearchResultItem> {
        val enc = Uri.encode(
            when (filters.timeRange) {
                SearchTimeFilter.DAY -> "$query when:1d"
                SearchTimeFilter.WEEK -> "$query when:7d"
                SearchTimeFilter.MONTH -> "$query when:30d"
                SearchTimeFilter.ANY -> query
            }
        )
        val hl = if (filters.language == SearchLanguageFilter.RUSSIAN) "ru&gl=RU&ceid=RU:ru" else "ru&gl=RU&ceid=RU:ru"
        return runCatching {
            val req = Request.Builder()
                .url("https://news.google.com/rss/search?q=$enc&hl=$hl")
                .header("User-Agent", "ORETMBrowser/4.0 (ZIORDR Studio)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val xml = resp.body?.string().orEmpty()
                val itemRegex = Regex("(?is)<item>(.*?)</item>")
                val titleRegex = Regex("(?is)<title>(?:<!\\[CDATA\\[)?(.*?)(?:]]>)?</title>")
                val linkRegex = Regex("(?is)<link>(.*?)</link>")
                val dateRegex = Regex("(?is)<pubDate>(.*?)</pubDate>")
                val sourceRegex = Regex("(?is)<source[^>]*>(.*?)</source>")
                val list = mutableListOf<SearchResultItem>()
                itemRegex.findAll(xml).take(14).forEach { match ->
                    val block = match.groupValues[1]
                    val title = HtmlEntityDecoder.stripTagsAndDecode(titleRegex.find(block)?.groupValues?.get(1).orEmpty())
                    val link = HtmlEntityDecoder.decode(linkRegex.find(block)?.groupValues?.get(1).orEmpty()).trim()
                    if (title.isBlank() || !link.startsWith("http")) return@forEach
                    val source = HtmlEntityDecoder.stripTagsAndDecode(sourceRegex.find(block)?.groupValues?.get(1).orEmpty())
                        .ifBlank { "Google Новости" }
                    val date = HtmlEntityDecoder.stripTagsAndDecode(dateRegex.find(block)?.groupValues?.get(1).orEmpty())
                        .trim().take(16).ifBlank { "Свежее" }
                    list.add(
                        SearchResultItem(
                            title = title,
                            url = link,
                            displayDomain = source,
                            snippet = "Опубликовано: $date • Источник: $source",
                            publishedLabel = date
                        )
                    )
                }
                list
            }
        }.getOrDefault(emptyList())
    }

    private fun unwrapDuckDuckGoUrl(rawHref: String): String? {
        val cleaned = HtmlEntityDecoder.decode(rawHref)
        val uddg = Regex("[?&]uddg=([^&]+)").find(cleaned)?.groupValues?.getOrNull(1)
        if (!uddg.isNullOrBlank()) {
            return runCatching { URLDecoder.decode(uddg, "UTF-8") }.getOrNull()
        }
        return when {
            cleaned.startsWith("https://") || cleaned.startsWith("http://") -> cleaned
            cleaned.startsWith("//") -> "https:$cleaned"
            else -> null
        }
    }

    private fun buildDirectEngineLinks(query: String): List<SearchResultItem> {
        val enc = Uri.encode(query)
        return listOf(
            SearchResultItem(
                title = "$query — Поиск в Google",
                url = "https://www.google.com/search?q=$enc",
                displayDomain = "google.com",
                snippet = "Открыть прямую выдачу Google во вкладке ORETM Browser"
            ),
            SearchResultItem(
                title = "$query — Поиск в Яндекс",
                url = "https://yandex.ru/search/?text=$enc",
                displayDomain = "yandex.ru",
                snippet = "Актуальные сайты, новости и ответы Яндекса"
            ),
            SearchResultItem(
                title = "$query — Brave Search",
                url = "https://search.brave.com/search?q=$enc",
                displayDomain = "search.brave.com",
                snippet = "Независимый приватный индекс без трекеров"
            ),
            SearchResultItem(
                title = "$query — Microsoft Bing",
                url = "https://www.bing.com/search?q=$enc",
                displayDomain = "bing.com",
                snippet = "Веб-поиск и изображения Bing"
            ),
            SearchResultItem(
                title = "$query — Википедия",
                url = "https://ru.wikipedia.org/wiki/Special:Search?search=$enc",
                displayDomain = "ru.wikipedia.org",
                snippet = "Свободная энциклопедия с проверенными источниками"
            )
        )
    }

    private fun buildDirectVideoSearchLinks(query: String): List<SearchVideoResult> {
        val enc = Uri.encode(query)
        return listOf(
            SearchVideoResult(
                title = "Смотреть «$query» на YouTube",
                url = "https://m.youtube.com/results?search_query=$enc",
                channel = "YouTube • Прямой поиск",
                duration = "LIVE",
                viewsLabel = "Открыть каталог YouTube"
            ),
            SearchVideoResult(
                title = "Смотреть «$query» на Rutube",
                url = "https://rutube.ru/search/?query=$enc",
                channel = "Rutube • Прямой поиск",
                duration = "HD",
                viewsLabel = "Открыть каталог Rutube"
            )
        )
    }

    private fun buildDirectMarketplaceLinks(query: String): List<SearchProductResult> {
        val enc = Uri.encode(query)
        return listOf(
            SearchProductResult(
                title = "Найти «$query» на Яндекс Маркет",
                url = "https://market.yandex.ru/search?text=$enc",
                store = "Яндекс Маркет",
                priceLabel = "Сравнить цены",
                rating = 0f,
                reviewsCount = 0
            ),
            SearchProductResult(
                title = "Найти «$query» на Ozon",
                url = "https://www.ozon.ru/search/?text=$enc",
                store = "Ozon",
                priceLabel = "Открыть каталог",
                rating = 0f,
                reviewsCount = 0
            ),
            SearchProductResult(
                title = "Найти «$query» на Wildberries",
                url = "https://www.wildberries.ru/catalog/0/search.aspx?search=$enc",
                store = "Wildberries",
                priceLabel = "Смотреть товары",
                rating = 0f,
                reviewsCount = 0
            ),
            SearchProductResult(
                title = "Сравнить цены «$query» в Google",
                url = "https://www.google.com/search?tbm=shop&q=$enc",
                store = "Google Покупки",
                priceLabel = "Все магазины",
                rating = 0f,
                reviewsCount = 0
            )
        )
    }

    private fun buildDirectBookSearchLinks(query: String): List<SearchBookResult> {
        val enc = Uri.encode(query)
        return listOf(
            SearchBookResult(
                title = "Поиск «$query» в Open Library",
                url = "https://openlibrary.org/search?q=$enc",
                author = "Open Library",
                year = "Каталог",
                summary = "Открыть международную библиотеку книг напрямую"
            ),
            SearchBookResult(
                title = "Поиск «$query» в Google Книгах",
                url = "https://books.google.com/books?q=$enc",
                author = "Google Books",
                year = "Каталог",
                summary = "Превью книг, монографий и публикаций по запросу"
            )
        )
    }

    private fun buildQueryFinanceHeader(query: String): List<SearchFinanceQuote> {
        val enc = Uri.encode(query)
        val upper = query.trim().uppercase(Locale.ROOT).take(10)
        return listOf(
            SearchFinanceQuote(
                symbol = upper.ifBlank { "INDEX" },
                name = "График и котировки «$query»",
                priceLabel = "Открыть",
                changePercent = "Google Finance",
                isPositive = true,
                url = "https://www.google.com/finance/beta?q=$enc",
                category = "Поиск"
            )
        )
    }

    companion object {
        private const val SEARCH_CACHE_MAX = 25
        private const val SEARCH_CACHE_TTL_MS = 5L * 60L * 1000L

        private val UNSUPPORTED_IMAGE_EXTENSIONS = listOf(
            ".svg", ".pdf", ".tif", ".tiff", ".ogg", ".ogv", ".webm", ".djvu"
        )

        fun buildDeepSearchSummary(
            query: String,
            instantAnswer: SearchInstantAnswer?,
            wikiResults: List<SearchResultItem>,
            newsResults: List<SearchResultItem>,
            webResults: List<SearchResultItem>,
            books: List<SearchBookResult> = emptyList(),
            financeCount: Int = 0,
            imageCount: Int = 0,
            videoCount: Int = 0
        ): DeepSearchSummary {
            val overview = instantAnswer?.summary
                ?.takeIf { it.isNotBlank() }
                ?: wikiResults.firstOrNull()?.snippet
                ?: webResults.firstOrNull()?.snippet
                ?: "Собран сводный обзор по запросу «$query» из нескольких независимых источников."

            val wikiFacts = wikiResults
                .take(3)
                .map { "${it.title}: ${it.snippet.take(150)}" }

            val newsHighlights = newsResults
                .take(3)
                .map { item ->
                    val pub = if (item.publishedLabel.isNotBlank()) " (${item.publishedLabel})" else ""
                    "${item.title} — ${item.displayDomain}$pub"
                }

            val analyticalNotes = buildList {
                add("Проверено источников: Википедия (${wikiResults.size}), Новости (${newsResults.size}), Веб (${webResults.size}).")
                if (imageCount > 0 || videoCount > 0) {
                    add("Медиа-база: $imageCount фото и $videoCount видео по теме «$query».")
                }
                if (books.isNotEmpty()) {
                    add("Книги и публикации: найдено ${books.size} изданий (напр., «${books.first().title}»).")
                }
                if (financeCount > 0) {
                    add("Доступны живые рыночные котировки ($financeCount показателей) во вкладке «Финансы».")
                }
            }

            val sources = buildList {
                instantAnswer?.let {
                    add(DeepSearchSource(it.title, it.sourceUrl, it.sourceLabel, "Справка"))
                }
                wikiResults.take(2).forEach {
                    add(DeepSearchSource(it.title, it.url, it.displayDomain, "Википедия"))
                }
                newsResults.take(2).forEach {
                    add(DeepSearchSource(it.title, it.url, it.displayDomain, "Новости"))
                }
                webResults.take(2).forEach {
                    add(DeepSearchSource(it.title, it.url, it.displayDomain, "Веб"))
                }
            }.distinctBy { it.url.lowercase(Locale.ROOT) }.take(7)

            return DeepSearchSummary(
                headline = "Глубокий поиск: $query",
                overview = overview,
                wikipediaFacts = wikiFacts,
                newsHighlights = newsHighlights,
                analyticalNotes = analyticalNotes,
                sources = sources
            )
        }

        fun buildWikimediaCommonsImageSearchUrl(query: String, limit: Int = 20): String {
            val enc = Uri.encode(query.trim())
            val safeLimit = limit.coerceIn(10, 40)
            return "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$enc&gsrnamespace=6&gsrlimit=$safeLimit&prop=imageinfo&iiprop=url|size&iiurlwidth=600&format=json&origin=*"
        }

        fun buildOpenverseImageSearchUrl(query: String, filters: SearchFilterState = SearchFilterState()): String {
            val enc = Uri.encode(query.trim())
            val params = buildString {
                append("https://api.openverse.org/v1/images/?q=$enc&page_size=20&mature=false")
                when (filters.imageOrientationFilter) {
                    ImageOrientationFilter.PORTRAIT -> append("&aspect_ratio=tall")
                    ImageOrientationFilter.SQUARE -> append("&aspect_ratio=square")
                    ImageOrientationFilter.LANDSCAPE -> append("&aspect_ratio=wide")
                    ImageOrientationFilter.ALL -> Unit
                }
                when (filters.imageSizeFilter) {
                    ImageSizeFilter.LARGE, ImageSizeFilter.HD, ImageSizeFilter.WALLPAPER -> append("&size=large")
                    ImageSizeFilter.ALL -> Unit
                }
                when (filters.imageTypeFilter) {
                    ImageTypeFilter.PHOTO -> append("&category=photograph")
                    ImageTypeFilter.ART_3D -> append("&category=illustration")
                    ImageTypeFilter.PNG_TRANSPARENT -> append("&extension=png")
                    ImageTypeFilter.ALL -> Unit
                }
            }
            return params
        }

        fun filterImagesLocally(images: List<SearchImageResult>, filters: SearchFilterState): List<SearchImageResult> {
            return images.filter { img ->
                val sizeOk = when (filters.imageSizeFilter) {
                    ImageSizeFilter.ALL -> true
                    ImageSizeFilter.LARGE -> img.width == 0 || maxOf(img.width, img.height) >= 800
                    ImageSizeFilter.HD -> img.width == 0 || maxOf(img.width, img.height) >= 1200
                    ImageSizeFilter.WALLPAPER -> img.width == 0 || maxOf(img.width, img.height) >= 1600
                }
                val orientOk = when (filters.imageOrientationFilter) {
                    ImageOrientationFilter.ALL -> true
                    ImageOrientationFilter.PORTRAIT -> img.width == 0 || img.height == 0 || img.height > img.width * 1.08f
                    ImageOrientationFilter.SQUARE -> img.width == 0 || img.height == 0 || kotlin.math.abs(img.width - img.height).toFloat() / maxOf(img.width, img.height) <= 0.22f
                    ImageOrientationFilter.LANDSCAPE -> img.width == 0 || img.height == 0 || img.width > img.height * 1.08f
                }
                val typeOk = when (filters.imageTypeFilter) {
                    ImageTypeFilter.ALL -> true
                    ImageTypeFilter.PHOTO -> !img.isTransparentPng
                    ImageTypeFilter.ART_3D -> img.title.contains("3d", true) || img.title.contains("art", true) || img.title.contains("render", true) || img.domain.contains("openverse", true)
                    ImageTypeFilter.PNG_TRANSPARENT -> img.isTransparentPng || img.fullImageUrl.lowercase(Locale.ROOT).contains(".png")
                }
                sizeOk && orientOk && typeOk
            }
        }

        fun buildWikipediaPageImagesUrl(lang: String, query: String): String {
            val enc = Uri.encode(query.trim())
            return "https://$lang.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch=$enc&gsrlimit=12&prop=pageimages&piprop=thumbnail|original&pithumbsize=600&format=json&origin=*"
        }

        fun formatDuration(seconds: Int): String {
            if (seconds <= 0) return "Видео"
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            val s = seconds % 60
            return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
            else String.format(Locale.US, "%02d:%02d", m, s)
        }

        fun formatViewsCount(views: Long): String = when {
            views <= 0L -> "Открыть видео"
            views >= 1_000_000L -> String.format(Locale.US, "%.1f млн просмотров", views / 1_000_000.0)
            views >= 1_000L -> String.format(Locale.US, "%d тыс. просмотров", views / 1_000L)
            else -> "$views просмотров"
        }
    }
}
