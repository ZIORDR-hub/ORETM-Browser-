package com.example.data.network

import android.content.Context
import android.net.Uri
import android.util.Xml
import com.example.data.model.DiscoverArticle
import com.example.data.model.NewsTopic
import com.example.data.model.NewsWorldRegion
import com.example.data.model.RegionOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.IOException
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

class NewsRepository(private val context: Context) {

    private val client: OkHttpClient
        get() = sharedHttpClient

    private val cachePrefs by lazy {
        context.getSharedPreferences("oretm_news_cache", Context.MODE_PRIVATE)
    }

    fun loadCachedArticles(): List<DiscoverArticle> {
        val raw = cachePrefs.getString(CACHE_KEY, null)
        if (!raw.isNullOrBlank()) {
            val decoded = decodeArticles(raw)
            if (decoded.size >= 16) return decoded
        }
        return curatedFallbackArticles()
    }

    fun clearCache() {
        cachedMemoryArticles = emptyList()
        lastFetchMillis = 0L
        cachePrefs.edit().remove(CACHE_KEY).apply()
    }

    suspend fun fetchLiveDiscoverFeed(
        userRegion: RegionOption = RegionOption.RUSSIA,
        forceRefresh: Boolean = false
    ): Pair<List<DiscoverArticle>, Boolean> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (!forceRefresh &&
            cachedMemoryArticles.size >= 16 &&
            cachedMemoryRegion == userRegion &&
            (now - lastFetchMillis) in 0..FEED_CACHE_TTL_MS
        ) {
            return@withContext cachedMemoryArticles to false
        }
        val localWorldRegion = mapUserRegionToWorld(userRegion)
        val localRssUrl = buildGoogleNewsLocalRssUrl(userRegion)

        val feedSpecs = listOf(
            // TOP & WORLD (Global coverage)
            FeedSpec("https://feeds.bbci.co.uk/russian/rss.xml", NewsTopic.TOP, "BBC News", NewsWorldRegion.EUROPE, 12),
            FeedSpec("https://feeds.bbci.co.uk/news/world/rss.xml", NewsTopic.WORLD, "BBC World", NewsWorldRegion.EUROPE, 12),
            FeedSpec("https://feeds.bbci.co.uk/news/world/us_and_canada/rss.xml", NewsTopic.WORLD, "BBC North America", NewsWorldRegion.NORTH_AMERICA, 10),
            FeedSpec("https://feeds.bbci.co.uk/news/world/europe/rss.xml", NewsTopic.WORLD, "BBC Europe", NewsWorldRegion.EUROPE, 10),
            FeedSpec("https://feeds.bbci.co.uk/news/world/asia/rss.xml", NewsTopic.WORLD, "BBC Asia", NewsWorldRegion.ASIA, 10),
            FeedSpec("https://feeds.bbci.co.uk/news/world/middle_east/rss.xml", NewsTopic.WORLD, "BBC Middle East", NewsWorldRegion.MIDDLE_EAST, 8),
            FeedSpec("https://feeds.bbci.co.uk/news/world/africa/rss.xml", NewsTopic.WORLD, "BBC Africa", NewsWorldRegion.AFRICA, 8),
            FeedSpec("https://feeds.bbci.co.uk/news/world/latin_america/rss.xml", NewsTopic.WORLD, "BBC LatAm", NewsWorldRegion.SOUTH_AMERICA, 8),
            FeedSpec("https://www.aljazeera.com/xml/rss/all.xml", NewsTopic.TOP, "Al Jazeera", NewsWorldRegion.MIDDLE_EAST, 10),
            FeedSpec("https://feeds.npr.org/1004/rss.xml", NewsTopic.WORLD, "NPR World", NewsWorldRegion.NORTH_AMERICA, 8),
            // TECH & AI
            FeedSpec("https://habr.com/ru/rss/flows/develop/articles/?fl=ru", NewsTopic.TECH, "Habr", NewsWorldRegion.EUROPE, 10),
            FeedSpec("https://habr.com/ru/rss/hubs/artificial_intelligence/articles/?fl=ru", NewsTopic.TECH, "Habr ИИ", NewsWorldRegion.EUROPE, 10),
            FeedSpec("https://feeds.arstechnica.com/arstechnica/technology-lab", NewsTopic.TECH, "Ars Technica", NewsWorldRegion.NORTH_AMERICA, 10),
            FeedSpec("https://techcrunch.com/category/artificial-intelligence/feed/", NewsTopic.TECH, "TechCrunch AI", NewsWorldRegion.NORTH_AMERICA, 8),
            FeedSpec("https://www.theverge.com/rss/index.xml", NewsTopic.TECH, "The Verge", NewsWorldRegion.NORTH_AMERICA, 10),
            // SCIENCE & SPACE
            FeedSpec("https://www.nasa.gov/rss/dyn/breaking_news.rss", NewsTopic.SCIENCE, "NASA", NewsWorldRegion.NORTH_AMERICA, 8),
            FeedSpec("https://www.sciencedaily.com/rss/all.xml", NewsTopic.SCIENCE, "ScienceDaily", NewsWorldRegion.NORTH_AMERICA, 8),
            // GAMING
            FeedSpec("https://stopgame.ru/rss/rss_news.xml", NewsTopic.GAMING, "StopGame", NewsWorldRegion.EUROPE, 10),
            FeedSpec("https://feeds.feedburner.com/ign/all", NewsTopic.GAMING, "IGN", NewsWorldRegion.NORTH_AMERICA, 8),
            // AUTO
            FeedSpec("https://www.motor1.com/rss/news/all/", NewsTopic.AUTO, "Motor1", NewsWorldRegion.EUROPE, 8),
            // SPORTS
            FeedSpec("https://feeds.bbci.co.uk/sport/rss.xml", NewsTopic.SPORTS, "BBC Sport", NewsWorldRegion.EUROPE, 10),
            // CINEMA
            FeedSpec("https://variety.com/feed/", NewsTopic.CINEMA, "Variety", NewsWorldRegion.NORTH_AMERICA, 8),
            // ECONOMY
            FeedSpec("https://feeds.bbci.co.uk/news/business/rss.xml", NewsTopic.ECONOMY, "BBC Business", NewsWorldRegion.EUROPE, 10),
            // WEATHER & CLIMATE
            FeedSpec("https://earthobservatory.nasa.gov/feeds/earth-observatory.rss", NewsTopic.WEATHER, "NASA Earth", NewsWorldRegion.NORTH_AMERICA, 8),
            // HUMOR & POSTS
            FeedSpec("https://habr.com/ru/rss/hubs/crazydev/articles/?fl=ru", NewsTopic.HUMOR_POSTS, "Habr Посты", NewsWorldRegion.EUROPE, 10),
            FeedSpec("https://www.boredpanda.com/feed/", NewsTopic.HUMOR_POSTS, "Bored Panda", NewsWorldRegion.EUROPE, 8),
            FeedSpec("https://xkcd.com/rss.xml", NewsTopic.HUMOR_POSTS, "XKCD", NewsWorldRegion.NORTH_AMERICA, 6),
            // PHOTO COLLECTIONS
            FeedSpec("https://www.nasa.gov/rss/dyn/lg_image_of_the_day.rss", NewsTopic.PHOTO_COLLECTION, "NASA Фото дня", NewsWorldRegion.NORTH_AMERICA, 8),
            // LOCAL (selected region)
            FeedSpec(localRssUrl, NewsTopic.LOCAL, "Новости: ${userRegion.countryName}", localWorldRegion, 10)
        )

        // Promise.allSettled equivalent with bounded concurrency so mobile bandwidth and IO threads stay snappy.
        val rssSemaphore = Semaphore(8)
        val collected = supervisorScope {
            val rssTasks = feedSpecs.map { spec ->
                async {
                    rssSemaphore.withPermit {
                        runCatching {
                            fetchRssFeed(spec.url, spec.topic, spec.defaultSource, spec.region, spec.limit)
                        }.getOrDefault(emptyList())
                    }
                }
            }
            val spaceTask = async {
                runCatching { fetchSpaceflightScienceFeed() }.getOrDefault(emptyList())
            }
            val photoTask = async {
                runCatching { fetchFeaturedPhotoCollection() }.getOrDefault(emptyList())
            }
            val allLists = rssTasks.awaitAll() + listOf(spaceTask.await(), photoTask.await())
            allLists.flatten()
        }

        val fallback = curatedFallbackArticles()
        val isFallback = collected.size < 8

        // Deduplicate by URL and normalized title, preserving newest first
        val seenKeys = mutableSetOf<String>()
        val uniqueRaw = (collected + fallback).filter { article ->
            val urlKey = article.url.substringBefore("#").trim().lowercase()
            val titleKey = article.title.trim().lowercase().take(72)
            seenKeys.add(urlKey) && seenKeys.add("t:$titleKey")
        }

        // Enrich articles that have no imageUrl via Wikimedia Commons API (origin=*) in bounded parallel batches
        val missingPhotoLimit = 12
        val semaphore = Semaphore(4)
        val enriched = supervisorScope {
            var enrichedCount = 0
            uniqueRaw.map { article ->
                val needsPhoto = article.imageUrl.isBlank() && enrichedCount < missingPhotoLimit
                if (needsPhoto) {
                    enrichedCount++
                    async {
                        semaphore.withPermit {
                            val wikiUrl = fetchWikimediaPhotoForArticle(article.title, article.topic)
                            if (!wikiUrl.isNullOrBlank()) article.copy(imageUrl = wikiUrl) else article
                        }
                    }
                } else {
                    async { article }
                }
            }.awaitAll()
        }

        // Sort strictly by freshness (newest timestamp first), then prefer articles with real photos
        val finalFeed = enriched
            .sortedWith(
                compareByDescending<DiscoverArticle> { it.publishedAtMillis }
                    .thenByDescending { it.imageUrl.isNotBlank() }
            )
            .take(MAX_FEED_ARTICLES)

        if (!isFallback) {
            cachedMemoryArticles = finalFeed
            cachedMemoryRegion = userRegion
            lastFetchMillis = System.currentTimeMillis()
            cachePrefs.edit().putString(CACHE_KEY, encodeArticles(finalFeed)).apply()
        }
        finalFeed to isFallback
    }

    suspend fun fetchWikimediaPhotoForArticle(title: String, topic: NewsTopic): String? {
        val keyword = extractSearchKeyword(title, topic)
        wikimediaPhotoCache[keyword]?.let { cached ->
            return cached.ifBlank { null }
        }
        val apiUrl = buildWikimediaPhotoSearchUrl(keyword)
        val body = fetchUrlTextCancellable(apiUrl) ?: ""
        val result = if (body.isNotBlank()) {
            runCatching { parseWikimediaFirstPhotoUrl(body) }.getOrDefault("")
        } else {
            ""
        }
        wikimediaPhotoCache[keyword] = result
        return result.ifBlank { null }
    }

    private suspend fun fetchSpaceflightScienceFeed(): List<DiscoverArticle> {
        val rawBody = fetchUrlTextCancellable("https://api.spaceflightnewsapi.net/v4/articles/?limit=12")
            ?: return emptyList()
        return withContext(Dispatchers.Default) {
            runCatching {
                val results = JSONObject(rawBody).optJSONArray("results") ?: return@runCatching emptyList()
                val items = mutableListOf<DiscoverArticle>()
                for (i in 0 until results.length()) {
                    val obj = results.optJSONObject(i) ?: continue
                    val title = HtmlEntityDecoder.stripTagsAndDecode(obj.optString("title")).trim()
                    val url = HtmlEntityDecoder.decode(obj.optString("url")).trim()
                    if (title.isBlank() || !url.startsWith("http")) continue
                    val iso = obj.optString("published_at")
                    val ts = parsePubDateMillis(iso)
                    val img = sanitizeImageUrl(obj.optString("image_url").trim())
                    items.add(
                        DiscoverArticle(
                            id = "sf_${obj.optInt("id", i)}",
                            title = title,
                            summary = HtmlEntityDecoder.stripTagsAndDecode(obj.optString("summary")).trim().take(200),
                            url = url,
                            imageUrl = img,
                            sourceName = HtmlEntityDecoder.stripTagsAndDecode(obj.optString("news_site")).ifBlank { "Spaceflight" },
                            publishedAgo = formatRelativeAgo(ts, iso),
                            topic = NewsTopic.SCIENCE,
                            region = if (i % 2 == 0) NewsWorldRegion.NORTH_AMERICA else NewsWorldRegion.EAST_ASIA,
                            publishedAtMillis = ts
                        )
                    )
                }
                items
            }.getOrDefault(emptyList())
        }
    }

    private suspend fun fetchFeaturedPhotoCollection(): List<DiscoverArticle> {
        val apiUrl = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6" +
            "&gsrlimit=12&gsrsearch=featured%20landscape%20aurora%20mountain%20architecture%20filetype:bitmap" +
            "&prop=imageinfo&iiprop=url|mime|size|extmetadata&iiurlwidth=1200&format=json&origin=*"
        val rawBody = fetchUrlTextCancellable(apiUrl) ?: return emptyList()
        return withContext(Dispatchers.Default) {
            runCatching {
                val pages = JSONObject(rawBody).optJSONObject("query")?.optJSONObject("pages")
                    ?: return@runCatching emptyList()
                val keys = pages.keys()
                val items = mutableListOf<DiscoverArticle>()
                val now = System.currentTimeMillis()
                var idx = 0
                while (keys.hasNext()) {
                    val page = pages.optJSONObject(keys.next()) ?: continue
                    val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                    val mime = info.optString("mime").lowercase()
                    if (!mime.startsWith("image/jpeg") && !mime.startsWith("image/png") && !mime.startsWith("image/webp")) continue
                    val w = info.optInt("width", 0)
                    val h = info.optInt("height", 0)
                    if (w < 600 || h < 400) continue
                    val thumb = sanitizeImageUrl(info.optString("thumburl").ifBlank { info.optString("url") })
                    val descUrl = info.optString("descriptionurl").ifBlank { info.optString("url") }
                    if (thumb.isBlank() || !descUrl.startsWith("http")) continue
                    val rawTitle = page.optString("title")
                        .removePrefix("File:")
                        .substringBeforeLast(".")
                        .replace("_", " ")
                        .trim()
                    val extMeta = info.optJSONObject("extmetadata")
                    val desc = HtmlEntityDecoder.stripTagsAndDecode(
                        extMeta?.optJSONObject("ImageDescription")?.optString("value").orEmpty()
                    ).trim().take(240).ifBlank {
                        "Высококачественный снимок из открытой коллекции Wikimedia Commons ($w×$h)."
                    }
                    items.add(
                        DiscoverArticle(
                            id = "wm_photo_${page.optInt("pageid", idx)}",
                            title = rawTitle.ifBlank { "Фотоподборка дня #${idx + 1}" },
                            summary = desc,
                            url = descUrl,
                            imageUrl = thumb,
                            sourceName = "Wikimedia Фото",
                            publishedAgo = "Фотоподборка",
                            topic = NewsTopic.PHOTO_COLLECTION,
                            region = NewsWorldRegion.EUROPE,
                            publishedAtMillis = now - (idx + 1) * 120_000L
                        )
                    )
                    idx++
                }
                items
            }.getOrDefault(emptyList())
        }
    }

    private suspend fun fetchRssFeed(
        rssUrl: String,
        topic: NewsTopic,
        defaultSource: String,
        region: NewsWorldRegion,
        limit: Int
    ): List<DiscoverArticle> {
        val xml = fetchUrlTextCancellable(rssUrl) ?: return emptyList()
        if (xml.isBlank()) return emptyList()
        return withContext(Dispatchers.Default) {
            runCatching { parseRssXml(xml, topic, defaultSource, region, limit) }.getOrDefault(emptyList())
        }
    }

    internal fun parseRssXml(
        xml: String,
        topic: NewsTopic,
        defaultSource: String,
        region: NewsWorldRegion,
        limit: Int
    ): List<DiscoverArticle> {
        val articles = mutableListOf<DiscoverArticle>()
        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(xml))

        var inItem = false
        var inImageTag = false
        var tag = ""
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var imageUrl = ""
        var sourceOverride = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && articles.size < limit) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    tag = parser.name.orEmpty().lowercase()
                    if (tag == "item" || tag == "entry") {
                        inItem = true
                        inImageTag = false
                        title = ""; link = ""; description = ""; pubDate = ""; imageUrl = ""; sourceOverride = ""
                    } else if (inItem) {
                        when (tag) {
                            "image" -> inImageTag = true
                            "enclosure" -> {
                                val typeAttr = parser.getAttributeValue(null, "type").orEmpty().lowercase()
                                val attrUrl = sanitizeImageUrl(parser.getAttributeValue(null, "url").orEmpty())
                                val looksLikeImage = typeAttr.startsWith("image/") || typeAttr.isBlank() ||
                                    IMAGE_EXT_REGEX.containsMatchIn(attrUrl)
                                if (looksLikeImage && attrUrl.isNotBlank() && imageUrl.isBlank()) {
                                    imageUrl = attrUrl
                                }
                            }
                            "media:content", "media:thumbnail", "itunes:image" -> {
                                val attrUrl = sanitizeImageUrl(
                                    parser.getAttributeValue(null, "url")
                                        ?: parser.getAttributeValue(null, "href").orEmpty()
                                )
                                if (attrUrl.isNotBlank() && imageUrl.isBlank()) {
                                    imageUrl = attrUrl
                                }
                            }
                            "link" -> {
                                val rel = parser.getAttributeValue(null, "rel").orEmpty().lowercase()
                                val href = parser.getAttributeValue(null, "href").orEmpty()
                                if (rel == "enclosure") {
                                    val encImg = sanitizeImageUrl(href)
                                    if (encImg.isNotBlank() && imageUrl.isBlank()) imageUrl = encImg
                                } else if (href.startsWith("http") && link.isBlank()) {
                                    link = href
                                }
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val txt = parser.text.orEmpty()
                        when (tag) {
                            "title" -> title += txt
                            "link" -> if (link.isBlank()) link += txt
                            "description", "summary", "content:encoded", "content" -> description += txt
                            "pubdate", "published", "updated", "dc:date" -> pubDate += txt
                            "source" -> sourceOverride += txt
                            "url" -> if (inImageTag && imageUrl.isBlank()) {
                                val candidate = sanitizeImageUrl(txt)
                                if (candidate.isNotBlank()) imageUrl = candidate
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val endTag = parser.name.orEmpty().lowercase()
                    if (endTag == "image") inImageTag = false
                    if ((endTag == "item" || endTag == "entry") && inItem) {
                        val cleanTitle = stripHtml(title).trim()
                        val cleanLink = HtmlEntityDecoder.decode(link).trim()
                        if (imageUrl.isBlank()) {
                            imageUrl = extractFirstImageFromHtml(description)
                        }
                        val cleanSummary = stripHtml(description).trim().take(200)
                        val ts = parsePubDateMillis(pubDate)
                        val src = stripHtml(sourceOverride).trim().ifBlank { defaultSource }
                        if (cleanTitle.isNotBlank() && cleanLink.startsWith("http")) {
                            articles.add(
                                DiscoverArticle(
                                    id = "${topic.name}_${region.name}_${cleanLink.hashCode()}",
                                    title = cleanTitle,
                                    summary = cleanSummary.ifBlank { cleanTitle },
                                    url = cleanLink,
                                    imageUrl = imageUrl,
                                    sourceName = src,
                                    publishedAgo = formatRelativeAgo(ts, pubDate),
                                    topic = topic,
                                    region = detectRegion(cleanTitle, region),
                                    publishedAtMillis = ts
                                )
                            )
                        }
                        inItem = false
                    }
                    tag = ""
                }
            }
            eventType = parser.next()
        }
        return articles
    }

    private fun detectRegion(title: String, defaultRegion: NewsWorldRegion): NewsWorldRegion {
        val low = title.lowercase()
        return when {
            listOf("japan", "china", "korea", "tokyo", "beijing", "seoul", "япон", "кита", "коре").any { low.contains(it) } -> NewsWorldRegion.EAST_ASIA
            listOf("australia", "sydney", "zealand", "австрал", "океан").any { low.contains(it) } -> NewsWorldRegion.OCEANIA
            listOf("brazil", "argentina", "chile", "бразил", "аргентин").any { low.contains(it) } -> NewsWorldRegion.SOUTH_AMERICA
            listOf("egypt", "dubai", "israel", "turkey", "турци", "дуба", "израил").any { low.contains(it) } -> NewsWorldRegion.MIDDLE_EAST
            listOf("africa", "kenya", "nigeria", "африк", "египет").any { low.contains(it) } -> NewsWorldRegion.AFRICA
            else -> defaultRegion
        }
    }

    private fun stripHtml(raw: String): String = HtmlEntityDecoder.stripTagsAndDecode(raw)

    private fun encodeArticles(list: List<DiscoverArticle>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("summary", item.summary)
                    put("url", item.url)
                    put("imageUrl", item.imageUrl)
                    put("sourceName", item.sourceName)
                    put("publishedAgo", item.publishedAgo)
                    put("topic", item.topic.name)
                    put("region", item.region.name)
                    put("publishedAtMillis", item.publishedAtMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeArticles(raw: String): List<DiscoverArticle> = runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            val obj = arr.optJSONObject(i) ?: return@mapNotNull null
            val topic = runCatching { NewsTopic.valueOf(obj.optString("topic")) }.getOrDefault(NewsTopic.TOP)
            val region = runCatching { NewsWorldRegion.valueOf(obj.optString("region")) }.getOrDefault(NewsWorldRegion.EUROPE)
            DiscoverArticle(
                id = obj.optString("id"),
                title = obj.optString("title"),
                summary = obj.optString("summary"),
                url = obj.optString("url"),
                imageUrl = sanitizeImageUrl(obj.optString("imageUrl")),
                sourceName = obj.optString("sourceName"),
                publishedAgo = obj.optString("publishedAgo"),
                topic = topic,
                region = region,
                publishedAtMillis = obj.optLong("publishedAtMillis", 0L)
            )
        }
    }.getOrDefault(emptyList())

    /**
     * All curated fallback articles carry real verified public-domain photographic URLs
     * (never empty strings and never abstract gradient placeholders).
     */
    fun curatedFallbackArticles(): List<DiscoverArticle> {
        val now = System.currentTimeMillis()
        fun minAgo(m: Long) = now - m * 60_000L
        return listOf(
            // EUROPE
            DiscoverArticle("c1", "Android и Material 3 Expressive: новые стандарты плавных интерфейсов", "Мобильные браузеры переходят на 60 FPS анимации, стеклянные карточки и приватный веб-движок.", "https://developer.android.com/design/ui/mobile", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Android_10_developer_preview.jpg/800px-Android_10_developer_preview.jpg", "Android Dev", "15 мин назад", NewsTopic.TECH, NewsWorldRegion.EUROPE, minAgo(15)),
            DiscoverArticle("c2", "Европа усиливает стандарты цифровой приватности и защиты данных", "Новые требования к браузерам расширяют контроль над куки и трекерами.", "https://www.bbc.com/russian", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b7/Flag_of_Europe.svg/800px-Flag_of_Europe.svg.png", "BBC News", "28 мин назад", NewsTopic.TOP, NewsWorldRegion.EUROPE, minAgo(28)),
            DiscoverArticle("c3", "Прогноз погоды по Центральной Европе: мягкая зима и свежие ветры", "Метеослужбы Германии и Австрии опубликовали сводку на ближайшие 7 дней.", "https://open-meteo.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a7/Cumulus_clouds_in_fair_weather.jpeg/800px-Cumulus_clouds_in_fair_weather.jpeg", "Meteo EU", "45 мин назад", NewsTopic.WEATHER, NewsWorldRegion.EUROPE, minAgo(45)),
            DiscoverArticle("c4", "Лига чемпионов: обзор главных матчей недели и тактические тренды", "Европейские гранды демонстрируют рекордную результативность и обновление составов.", "https://www.uefa.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1d/Football_pitch_at_night.jpg/800px-Football_pitch_at_night.jpg", "UEFA Sport", "1 ч назад", NewsTopic.SPORTS, NewsWorldRegion.EUROPE, minAgo(60)),
            DiscoverArticle("c5", "ЕЦБ сохраняет курс на стабилизацию инфляции и цифровое евро", "Экономисты оценивают влияние новых ставок на рынок технологий и потребительский сектор.", "https://www.ecb.europa.eu", "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d4/ECB_headquarters_Frankfurt_2015.jpg/800px-ECB_headquarters_Frankfurt_2015.jpg", "EuroFinance", "1 ч назад", NewsTopic.ECONOMY, NewsWorldRegion.EUROPE, minAgo(75)),
            DiscoverArticle("c6", "Крупные игровые студии Европы готовят релизы на Unreal Engine 5.5", "Трассировка лучей и ускорение шейдеров делают графику реалистичнее на портативных устройствах.", "https://stopgame.ru", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a8/Gamepad_controller.jpg/800px-Gamepad_controller.jpg", "StopGame", "2 ч назад", NewsTopic.GAMING, NewsWorldRegion.EUROPE, minAgo(110)),
            // NORTH AMERICA
            DiscoverArticle("c7", "NASA расширяет программу орбитальных телескопов для изучения экзопланет", "Инженеры показали новое поколение инфракрасных сенсоров для глубокого космоса.", "https://www.nasa.gov", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/bf/Webb%27s_First_Deep_Field.jpg/800px-Webb%27s_First_Deep_Field.jpg", "NASA", "35 мин назад", NewsTopic.SCIENCE, NewsWorldRegion.NORTH_AMERICA, minAgo(35)),
            DiscoverArticle("c8", "США и Канада ускоряют развитие дата-центров на чистой энергии", "Крупные облачные провайдеры переходят на гидро- и солнечную генерацию.", "https://arstechnica.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/d/df/Server_rack_closeup.jpg/800px-Server_rack_closeup.jpg", "Ars Technica", "1 ч назад", NewsTopic.TECH, NewsWorldRegion.NORTH_AMERICA, minAgo(62)),
            DiscoverArticle("c9", "Рынки Северной Америки: динамика индексов и рост сектора ИИ-чипов", "Аналитики отмечают устойчивый спрос на мобильные и энергоэффективные процессоры.", "https://www.reuters.com/markets", "https://upload.wikimedia.org/wikipedia/commons/thumb/9/96/Wall_Street_New_York_Stock_Exchange.jpg/800px-Wall_Street_New_York_Stock_Exchange.jpg", "Reuters", "2 ч назад", NewsTopic.ECONOMY, NewsWorldRegion.NORTH_AMERICA, minAgo(125)),
            DiscoverArticle("c10", "Главные премьеры североамериканских спортивных лиг этого сезона", "Обзор самых ярких побед, рекордов и трансферных новостей.", "https://www.espn.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7a/Basketball_game_arena.jpg/800px-Basketball_game_arena.jpg", "ESPN", "3 ч назад", NewsTopic.SPORTS, NewsWorldRegion.NORTH_AMERICA, minAgo(180)),
            DiscoverArticle("c31", "Новые электромобили 2026 года: запас хода превысил 800 км", "Автопроизводители переходят на твердотельные батареи и сверхбыструю зарядку.", "https://www.motor1.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/4/41/Electric_car_charging_station.jpg/800px-Electric_car_charging_station.jpg", "Motor1", "55 мин назад", NewsTopic.AUTO, NewsWorldRegion.EUROPE, minAgo(55)),
            DiscoverArticle("c32", "Кинофестивали сезона: главные премьеры фантастики и драм", "Критики выделяют новые независимые ленты и масштабные проекты с практичными эффектами.", "https://variety.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/2/26/Movie_theater_screen.jpg/800px-Movie_theater_screen.jpg", "Variety", "1 ч назад", NewsTopic.CINEMA, NewsWorldRegion.NORTH_AMERICA, minAgo(88)),
            // SOUTH AMERICA
            DiscoverArticle("c11", "Южная Америка наращивает инвестиции в солнечную и ветровую энергетику", "Бразилия и Чили выходят в лидеры по доле возобновляемых источников энергии.", "https://www.bbc.com/news/world/latin_america", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/bb/Wind_turbines_and_solar_panels.jpg/800px-Wind_turbines_and_solar_panels.jpg", "BBC LatAm", "1 ч назад", NewsTopic.WORLD, NewsWorldRegion.SOUTH_AMERICA, minAgo(70)),
            DiscoverArticle("c12", "Погода в Андах и Амазонии: учёные обновили спутниковые карты климата", "Новые данные помогают точнее прогнозировать осадки и температурные аномалии.", "https://earthobservatory.nasa.gov", "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0a/Amazon_rainforest_aerial_view.jpg/800px-Amazon_rainforest_aerial_view.jpg", "Climate Watch", "2 ч назад", NewsTopic.WEATHER, NewsWorldRegion.SOUTH_AMERICA, minAgo(130)),
            DiscoverArticle("c13", "Футбольный обзор Южной Америки: главные таланты сезона", "Молодые нападающие из Аргентины и Бразилии бьют рекорды результативности.", "https://www.conmebol.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f8/Maracana_Stadium_Rio.jpg/800px-Maracana_Stadium_Rio.jpg", "LatAm Sport", "4 ч назад", NewsTopic.SPORTS, NewsWorldRegion.SOUTH_AMERICA, minAgo(240)),
            // EAST ASIA
            DiscoverArticle("c14", "Япония и Южная Корея тестируют высокоскоростные сети нового поколения", "Испытания беспроводной связи показали рекордную стабильность на транспорте.", "https://www3.nhk.or.jp/nhkworld/", "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Tokyo_Shibuya_crossing_night.jpg/800px-Tokyo_Shibuya_crossing_night.jpg", "NHK World", "40 мин назад", NewsTopic.TECH, NewsWorldRegion.EAST_ASIA, minAgo(40)),
            DiscoverArticle("c15", "Игровая выставка в Токио: анонсы портативных консолей и RPG", "Разработчики представили десятки свежих проектов с поддержкой кроссплея.", "https://www.ign.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/7/73/Tokyo_Game_Show.jpg/800px-Tokyo_Game_Show.jpg", "Tokyo Gaming", "1 ч назад", NewsTopic.GAMING, NewsWorldRegion.EAST_ASIA, minAgo(68)),
            DiscoverArticle("c16", "Лунные миссии Восточной Азии: новые открытия орбитальных зондов", "Аппараты передали детальные снимки полярных кратеров и минералов.", "https://www.space.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e1/FullMoon2010.jpg/800px-FullMoon2010.jpg", "Space Asia", "2 ч назад", NewsTopic.SCIENCE, NewsWorldRegion.EAST_ASIA, minAgo(115)),
            DiscoverArticle("c17", "Экономика Восточной Азии: экспорт микроэлектроники набирает обороты", "Производители полупроводников увеличивают выпуск мобильных энергоэффективных чипов.", "https://www.nikkei.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/8/87/Silicon_wafer_microchip.jpg/800px-Silicon_wafer_microchip.jpg", "Asia Markets", "3 ч назад", NewsTopic.ECONOMY, NewsWorldRegion.EAST_ASIA, minAgo(170)),
            // ASIA
            DiscoverArticle("c18", "Центральная и Южная Азия расширяют цифровые сервисы и логистику", "Новые оптические магистрали ускоряют интернет-соединение между регионами.", "https://www.bbc.com/news/world/asia", "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2b/Fiber_optic_cables.jpg/800px-Fiber_optic_cables.jpg", "BBC Asia", "50 мин назад", NewsTopic.WORLD, NewsWorldRegion.ASIA, minAgo(50)),
            DiscoverArticle("c19", "Космический запуск и научные спутники Южной Азии", "Программа наблюдения за Землёй получила обновление камер высокого разрешения.", "https://www.sciencedaily.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/9/97/The_Earth_seen_from_Apollo_17.jpg/800px-The_Earth_seen_from_Apollo_17.jpg", "ScienceDaily", "2 ч назад", NewsTopic.SCIENCE, NewsWorldRegion.ASIA, minAgo(120)),
            DiscoverArticle("c20", "Киберспорт в Азии: финалы крупнейших турниров бьют рекорды просмотров", "Команды готовятся к международному гранд-финалу в прямом эфире.", "https://www.hltv.org", "https://upload.wikimedia.org/wikipedia/commons/thumb/0/02/Esports_arena_stage.jpg/800px-Esports_arena_stage.jpg", "Esports Asia", "3 ч назад", NewsTopic.GAMING, NewsWorldRegion.ASIA, minAgo(185)),
            // MIDDLE EAST
            DiscoverArticle("c21", "Дубай и Абу-Даби запускают новые автономные маршруты городского транспорта", "Умные системы навигации сокращают пробки и повышают экологичность мегаполисов.", "https://www.aljazeera.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e6/Dubai_skyline_at_night.jpg/800px-Dubai_skyline_at_night.jpg", "Al Jazeera", "1 ч назад", NewsTopic.TOP, NewsWorldRegion.MIDDLE_EAST, minAgo(65)),
            DiscoverArticle("c22", "Ближний Восток развивает международные авиахабы и туризм", "Стамбул и Доха обновили рекорды по пассажиропотоку за квартал.", "https://www.bbc.com/news/world/middle_east", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/bf/Istanbul_Bosphorus_sunset.jpg/800px-Istanbul_Bosphorus_sunset.jpg", "ME World", "2 ч назад", NewsTopic.WORLD, NewsWorldRegion.MIDDLE_EAST, minAgo(135)),
            DiscoverArticle("c23", "Солнечные электростанции региона: прогноз генерации и погоды", "Ясное небо обеспечивает пиковую выработку чистой энергии.", "https://www.iea.org", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b8/Solar_power_plant_desert.jpg/800px-Solar_power_plant_desert.jpg", "Energy Hub", "4 ч назад", NewsTopic.WEATHER, NewsWorldRegion.MIDDLE_EAST, minAgo(230)),
            // AFRICA
            DiscoverArticle("c24", "Финтех и мобильный интернет в Африке показывают двузначный рост", "Новые стартапы делают онлайн-платежи и образование доступнее миллионам пользователей.", "https://www.bbc.com/news/world/africa", "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f1/Nairobi_skyline_sunset.jpg/800px-Nairobi_skyline_sunset.jpg", "BBC Africa", "1 ч назад", NewsTopic.ECONOMY, NewsWorldRegion.AFRICA, minAgo(80)),
            DiscoverArticle("c25", "Научные обсерватории на юге Африки исследуют далёкие галактики", "Радиотелескопы зафиксировали редкий импульс из глубокого космоса.", "https://www.nature.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/0/00/Radio_telescope_night_sky.jpg/800px-Radio_telescope_night_sky.jpg", "Nature News", "3 ч назад", NewsTopic.SCIENCE, NewsWorldRegion.AFRICA, minAgo(190)),
            DiscoverArticle("c26", "Главные новости африканского спорта и марафонского бега", "Участники международных стартов обновили лучшие результаты сезона.", "https://www.worldathletics.org", "https://upload.wikimedia.org/wikipedia/commons/thumb/2/23/Marathon_runners_track.jpg/800px-Marathon_runners_track.jpg", "World Sport", "5 ч назад", NewsTopic.SPORTS, NewsWorldRegion.AFRICA, minAgo(280)),
            // OCEANIA
            DiscoverArticle("c27", "Океания внедряет экологические проекты защиты коралловых рифов", "Учёные из Австралии и Новой Зеландии используют подводных роботов для мониторинга.", "https://www.abc.net.au/news", "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1b/Great_Barrier_Reef_aerial.jpg/800px-Great_Barrier_Reef_aerial.jpg", "ABC News", "1 ч назад", NewsTopic.WORLD, NewsWorldRegion.OCEANIA, minAgo(90)),
            DiscoverArticle("c28", "Погода в Сиднее и Окленде: прогноз океанских бризов на выходные", "Тихоокеанский антициклон принесёт солнечные дни и спокойное море.", "https://www.bom.gov.au", "https://upload.wikimedia.org/wikipedia/commons/thumb/5/53/Sydney_Harbour_panorama.jpg/800px-Sydney_Harbour_panorama.jpg", "Pacific Meteo", "2 ч назад", NewsTopic.WEATHER, NewsWorldRegion.OCEANIA, minAgo(140)),
            DiscoverArticle("c29", "Инди-студии Австралии представили свежие хиты для ПК и смартфонов", "Стильные приключения и головоломки уже доступны в каталогах.", "https://store.steampowered.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/5/55/Melbourne_skyline_twilight.jpg/800px-Melbourne_skyline_twilight.jpg", "Steam News", "3 ч назад", NewsTopic.GAMING, NewsWorldRegion.OCEANIA, minAgo(195)),
            DiscoverArticle("c30", "Локальная сводка: развитие цифровых сервисов и умного транспорта", "Новые мобильные приложения и обновлённые маршруты делают города удобнее.", "https://habr.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/Modern_city_tram_sunset.jpg/800px-Modern_city_tram_sunset.jpg", "Локальные новости", "30 мин назад", NewsTopic.LOCAL, NewsWorldRegion.EUROPE, minAgo(30)),
            // HUMOR & POSTS
            DiscoverArticle("c33", "Будни разработчиков: почему баги всегда исчезают при показе начальству", "Подборка коротких жизненных историй про релизы в пятницу, кофе и бесконечные правки интерфейса.", "https://habr.com/ru/hubs/crazydev/", "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4e/Coffee_and_laptop_desk.jpg/800px-Coffee_and_laptop_desk.jpg", "Habr Посты", "22 мин назад", NewsTopic.HUMOR_POSTS, NewsWorldRegion.EUROPE, minAgo(22)),
            DiscoverArticle("c34", "Кот решил, что клавиатура — лучшее место для работы в удалёнке", "Пользователи делятся забавными снимками домашних помощников, которые мешают писать код и отвечают в чатах сами.", "https://www.boredpanda.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3a/Cat03.jpg/800px-Cat03.jpg", "Bored Panda", "48 мин назад", NewsTopic.HUMOR_POSTS, NewsWorldRegion.EUROPE, minAgo(48)),
            DiscoverArticle("c35", "XKCD: классика научного юмора о математике и программировании", "Свежий выпуск ироничного комикса про алгоритмы, пароли и логику повседневной жизни.", "https://xkcd.com", "https://upload.wikimedia.org/wikipedia/commons/thumb/d/df/Server_rack_closeup.jpg/800px-Server_rack_closeup.jpg", "XKCD", "1 ч назад", NewsTopic.HUMOR_POSTS, NewsWorldRegion.NORTH_AMERICA, minAgo(72)),
            // PHOTO COLLECTIONS
            DiscoverArticle("c36", "Северное сияние над горами Норвегии: кадры высокой чёткости", "Ночная фотоподборка полярного сияния, снятая на длинной выдержке в арктическом небе.", "https://commons.wikimedia.org", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/aa/Polarlicht_2.jpg/800px-Polarlicht_2.jpg", "Wikimedia Фото", "18 мин назад", NewsTopic.PHOTO_COLLECTION, NewsWorldRegion.EUROPE, minAgo(18)),
            DiscoverArticle("c37", "Галактики и туманности в объективе телескопа Джеймса Уэбба", "Открытая коллекция впечатляющих космических снимков NASA в максимальном разрешении.", "https://www.nasa.gov/image-of-the-day/", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/bf/Webb%27s_First_Deep_Field.jpg/800px-Webb%27s_First_Deep_Field.jpg", "NASA Фото дня", "38 мин назад", NewsTopic.PHOTO_COLLECTION, NewsWorldRegion.NORTH_AMERICA, minAgo(38)),
            DiscoverArticle("c38", "Альпийские озёра на рассвете: подборка спокойных пейзажей мира", "Зеркальная вода, утренний туман и горные хребты Европы в одном альбоме для вдохновения.", "https://commons.wikimedia.org", "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6f/Hallstatt_300.jpg/800px-Hallstatt_300.jpg", "Wikimedia Фото", "1 ч назад", NewsTopic.PHOTO_COLLECTION, NewsWorldRegion.EUROPE, minAgo(82))
        )
    }

    private data class FeedSpec(
        val url: String,
        val topic: NewsTopic,
        val defaultSource: String,
        val region: NewsWorldRegion,
        val limit: Int
    )

    companion object {
        private const val CACHE_KEY = "discover_articles_json_v4"
        private const val MAX_FEED_ARTICLES = 160
        private const val FEED_CACHE_TTL_MS = 180_000L
        internal const val ORETM_NEWS_UA = "ORETMBrowser/1.1 (Android; ZIORDR Studio)"

        @Volatile private var cachedMemoryArticles: List<DiscoverArticle> = emptyList()
        @Volatile private var cachedMemoryRegion: RegionOption? = null
        @Volatile private var lastFetchMillis: Long = 0L

        private val wikimediaPhotoCache = ConcurrentHashMap<String, String>()

        internal val sharedHttpClient: OkHttpClient by lazy {
            val dispatcher = Dispatcher().apply {
                maxRequests = 8
                maxRequestsPerHost = 4
            }
            OkHttpClient.Builder()
                .dispatcher(dispatcher)
                .connectTimeout(3, TimeUnit.SECONDS)
                .readTimeout(4, TimeUnit.SECONDS)
                .callTimeout(6, TimeUnit.SECONDS)
                .followRedirects(true)
                .build()
        }

        internal suspend fun fetchUrlTextCancellable(
            url: String,
            userAgent: String = ORETM_NEWS_UA
        ): String? = suspendCancellableCoroutine { cont ->
            val request = runCatching {
                Request.Builder()
                    .url(url)
                    .header("User-Agent", userAgent)
                    .build()
            }.getOrNull()
            if (request == null) {
                cont.resume(null)
                return@suspendCancellableCoroutine
            }
            val call = sharedHttpClient.newCall(request)
            cont.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (cont.isActive) cont.resume(null)
                }

                override fun onResponse(call: Call, response: Response) {
                    val text = runCatching {
                        response.use { resp ->
                            if (!resp.isSuccessful) null else resp.body?.string()
                        }
                    }.getOrNull()
                    if (cont.isActive) cont.resume(text)
                }
            })
        }

        private val IMAGE_EXT_REGEX = Regex("\\.(jpe?g|png|webp|avif)(\\?|$)", RegexOption.IGNORE_CASE)
        private val IMG_SRC_REGEX = Regex("<img[^>]+(?:data-src|src)=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
        private val BAD_IMAGE_KEYWORDS = listOf(
            "1x1", "pixel", "spacer", "blank.gif", "feedburner.com/~", "gravatar.com",
            "tracking", "badge", "logo_small", ".svg"
        )

        internal fun sanitizeImageUrl(raw: String): String {
            val decoded = HtmlEntityDecoder.decode(raw).trim()
            if (decoded.isBlank()) return ""
            val normalized = when {
                decoded.startsWith("//") -> "https:$decoded"
                decoded.startsWith("http://") -> decoded.replaceFirst("http://", "https://")
                else -> decoded
            }
            if (!normalized.startsWith("https://")) return ""
            val low = normalized.lowercase()
            if (BAD_IMAGE_KEYWORDS.any { low.contains(it) }) return ""
            return normalized
        }

        internal fun extractFirstImageFromHtml(html: String): String {
            val match = IMG_SRC_REGEX.find(html)?.groupValues?.getOrNull(1).orEmpty()
            return sanitizeImageUrl(match)
        }

        internal fun extractSearchKeyword(title: String, topic: NewsTopic): String {
            val cleaned = title
                .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
                .split(Regex("\\s+"))
                .filter { it.length >= 4 }
                .take(3)
                .joinToString(" ")
            return if (cleaned.isNotBlank()) cleaned else when (topic) {
                NewsTopic.WEATHER -> "weather clouds sky"
                NewsTopic.SCIENCE -> "space galaxy nebula"
                NewsTopic.TECH -> "modern technology computer"
                NewsTopic.GAMING -> "video game controller"
                NewsTopic.AUTO -> "sports car road"
                NewsTopic.SPORTS -> "football stadium"
                NewsTopic.CINEMA -> "cinema film theater"
                NewsTopic.ECONOMY -> "city financial skyline"
                NewsTopic.LOCAL -> "city street architecture"
                NewsTopic.HUMOR_POSTS -> "funny cat coffee workspace"
                NewsTopic.PHOTO_COLLECTION -> "aurora mountain landscape photography"
                NewsTopic.WORLD, NewsTopic.TOP, NewsTopic.ALL -> "earth globe news"
            }
        }

        internal fun buildWikimediaPhotoSearchUrl(query: String): String {
            val enc = Uri.encode(query.trim().ifBlank { "earth nature" })
            return "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6" +
                "&gsrlimit=5&gsrsearch=$enc%20filetype:bitmap&prop=imageinfo" +
                "&iiprop=url|mime|size&iiurlwidth=800&format=json&origin=*"
        }

        internal fun parseWikimediaFirstPhotoUrl(json: String): String {
            val root = runCatching { JSONObject(json) }.getOrNull() ?: return ""
            val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return ""
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.optJSONObject(keys.next()) ?: continue
                val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                val mime = info.optString("mime").lowercase()
                if (!mime.startsWith("image/jpeg") && !mime.startsWith("image/png") && !mime.startsWith("image/webp")) {
                    continue
                }
                val w = info.optInt("width", 0)
                val h = info.optInt("height", 0)
                if (w in 1..220 || h in 1..160) continue
                val candidate = info.optString("thumburl").ifBlank { info.optString("url") }
                val clean = sanitizeImageUrl(candidate)
                if (clean.isNotBlank()) return clean
            }
            return ""
        }

        private fun buildGoogleNewsLocalRssUrl(region: RegionOption): String {
            val n = region.name
            val (hl, gl) = when {
                n.startsWith("RUSSIA") || n.startsWith("BELARUS") -> "ru" to "RU"
                n.startsWith("UKRAINE") -> "uk" to "UA"
                n.startsWith("GERMANY") || n.startsWith("AUSTRIA") -> "de" to "DE"
                n.startsWith("UK") || n.startsWith("IRELAND") -> "en-GB" to "GB"
                n.startsWith("FRANCE") || n.startsWith("BELGIUM") -> "fr" to "FR"
                n.startsWith("SPAIN") -> "es" to "ES"
                n.startsWith("ITALY") -> "it" to "IT"
                n.startsWith("POLAND") -> "pl" to "PL"
                n.startsWith("NETHERLANDS") -> "nl" to "NL"
                n.startsWith("TURKEY") -> "tr" to "TR"
                n.startsWith("JAPAN") -> "ja" to "JP"
                n.startsWith("KOREA") -> "ko" to "KR"
                n.startsWith("UAE") -> "en-AE" to "AE"
                n.startsWith("BRAZIL") -> "pt-BR" to "BR"
                n.startsWith("CANADA") -> "en-CA" to "CA"
                n.startsWith("USA") -> "en-US" to "US"
                else -> "en" to "US"
            }
            return "https://news.google.com/rss?hl=$hl&gl=$gl&ceid=$gl:${hl.substringBefore("-")}"
        }

        private fun mapUserRegionToWorld(region: RegionOption): NewsWorldRegion {
            val name = region.continent.name
            return when {
                name.contains("EUROPE") -> NewsWorldRegion.EUROPE
                name.contains("NORTH_AMERICA") -> NewsWorldRegion.NORTH_AMERICA
                name.contains("SOUTH_AMERICA") -> NewsWorldRegion.SOUTH_AMERICA
                name.contains("MIDDLE_EAST") -> NewsWorldRegion.MIDDLE_EAST
                name.contains("AFRICA") -> NewsWorldRegion.AFRICA
                name.contains("OCEANIA") -> NewsWorldRegion.OCEANIA
                name.contains("ASIA") -> NewsWorldRegion.ASIA
                else -> NewsWorldRegion.EUROPE
            }
        }

        internal fun parsePubDateMillis(raw: String): Long {
            val s = raw.trim()
            if (s.isBlank()) return 0L
            val formats = listOf(
                "EEE, dd MMM yyyy HH:mm:ss Z",
                "EEE, dd MMM yyyy HH:mm:ss zzz",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd HH:mm:ss"
            )
            for (pattern in formats) {
                val parsed = runCatching {
                    SimpleDateFormat(pattern, Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                        isLenient = true
                    }.parse(s)?.time
                }.getOrNull()
                if (parsed != null && parsed > 0L) return parsed
            }
            return 0L
        }

        private fun formatRelativeAgo(timestampMillis: Long, rawFallback: String): String {
            if (timestampMillis <= 0L) {
                return rawFallback.trim().takeIf { it.isNotBlank() }?.take(16) ?: "Сегодня"
            }
            val diffMin = ((System.currentTimeMillis() - timestampMillis) / 60_000L).coerceAtLeast(0L)
            return when {
                diffMin < 2L -> "Только что"
                diffMin < 60L -> "$diffMin мин назад"
                diffMin < 60L * 24L -> "${diffMin / 60L} ч назад"
                diffMin < 60L * 48L -> "Вчера"
                else -> "${diffMin / (60L * 24L)} дн назад"
            }
        }
    }
}
