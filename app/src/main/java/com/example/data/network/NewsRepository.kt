package com.example.data.network

import android.content.Context
import android.util.Xml
import com.example.data.model.DiscoverArticle
import com.example.data.model.NewsTopic
import com.example.data.model.NewsWorldRegion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.util.concurrent.TimeUnit

class NewsRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    private val cachePrefs by lazy {
        context.getSharedPreferences("oretm_news_cache", Context.MODE_PRIVATE)
    }

    fun loadCachedArticles(): List<DiscoverArticle> {
        val raw = cachePrefs.getString("discover_articles_json_v2", null)
        if (!raw.isNullOrBlank()) {
            val decoded = decodeArticles(raw)
            if (decoded.size >= 16) return decoded
        }
        return curatedFallbackArticles()
    }

    fun clearCache() {
        cachePrefs.edit().remove("discover_articles_json_v2").apply()
    }

    suspend fun fetchLiveDiscoverFeed(): Pair<List<DiscoverArticle>, Boolean> = withContext(Dispatchers.IO) {
        val collected = coroutineScope {
            val topTask = async { fetchRssFeed("https://feeds.bbci.co.uk/russian/rss.xml", NewsTopic.TOP, "BBC News", NewsWorldRegion.EUROPE, 6) }
            val techTask = async { fetchRssFeed("https://habr.com/ru/rss/flows/develop/articles/?fl=ru", NewsTopic.TECH, "Habr", NewsWorldRegion.EUROPE, 5) }
            val worldUsTask = async { fetchRssFeed("https://feeds.bbci.co.uk/news/world/us_and_canada/rss.xml", NewsTopic.WORLD, "BBC World", NewsWorldRegion.NORTH_AMERICA, 4) }
            val worldAsiaTask = async { fetchRssFeed("https://feeds.bbci.co.uk/news/world/asia/rss.xml", NewsTopic.WORLD, "BBC Asia", NewsWorldRegion.ASIA, 4) }
            val worldMeTask = async { fetchRssFeed("https://feeds.bbci.co.uk/news/world/middle_east/rss.xml", NewsTopic.WORLD, "BBC Middle East", NewsWorldRegion.MIDDLE_EAST, 3) }
            val worldAfricaTask = async { fetchRssFeed("https://feeds.bbci.co.uk/news/world/africa/rss.xml", NewsTopic.WORLD, "BBC Africa", NewsWorldRegion.AFRICA, 3) }
            val worldLatamTask = async { fetchRssFeed("https://feeds.bbci.co.uk/news/world/latin_america/rss.xml", NewsTopic.WORLD, "BBC LatAm", NewsWorldRegion.SOUTH_AMERICA, 3) }
            val gamingTask = async { fetchRssFeed("https://stopgame.ru/rss/rss_news.xml", NewsTopic.GAMING, "StopGame", NewsWorldRegion.EUROPE, 4) }
            val scienceTask = async { fetchSpaceflightScienceFeed() }
            val techGlobalTask = async { fetchRssFeed("https://feeds.arstechnica.com/arstechnica/technology-lab", NewsTopic.TECH, "Ars Technica", NewsWorldRegion.NORTH_AMERICA, 3) }
            val economyTask = async { fetchRssFeed("https://feeds.bbci.co.uk/news/business/rss.xml", NewsTopic.ECONOMY, "BBC Business", NewsWorldRegion.EUROPE, 4) }
            listOf(
                topTask.await(),
                scienceTask.await(),
                techTask.await(),
                worldUsTask.await(),
                worldAsiaTask.await(),
                worldMeTask.await(),
                worldAfricaTask.await(),
                worldLatamTask.await(),
                gamingTask.await(),
                techGlobalTask.await(),
                economyTask.await()
            ).flatten()
        }

        val fallback = curatedFallbackArticles()
        val isFallback = collected.size < 6
        val merged = (collected + fallback)
            .distinctBy { it.url }
            .sortedByDescending { it.imageUrl.isNotBlank() }

        // Ensure balanced mix across channels & regions up to 32 articles
        val balanced = mutableListOf<DiscoverArticle>()
        val byTopic = merged.groupBy { it.topic }
        val channelOrder = listOf(
            NewsTopic.TOP, NewsTopic.TECH, NewsTopic.WORLD, NewsTopic.SCIENCE,
            NewsTopic.ECONOMY, NewsTopic.GAMING, NewsTopic.SPORTS, NewsTopic.WEATHER
        )
        for (round in 0 until 6) {
            channelOrder.forEach { t ->
                val list = byTopic[t].orEmpty()
                if (round < list.size) balanced.add(list[round])
            }
        }
        val finalFeed = (balanced + merged).distinctBy { it.url }.take(32)
        if (!isFallback) {
            cachePrefs.edit().putString("discover_articles_json_v2", encodeArticles(finalFeed)).apply()
        }
        finalFeed to isFallback
    }

    private fun fetchSpaceflightScienceFeed(): List<DiscoverArticle> {
        return runCatching {
            val request = Request.Builder()
                .url("https://api.spaceflightnewsapi.net/v4/articles/?limit=5")
                .header("User-Agent", "ORETMBrowser/3.5")
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val results = JSONObject(resp.body?.string().orEmpty()).optJSONArray("results") ?: return emptyList()
                val items = mutableListOf<DiscoverArticle>()
                for (i in 0 until results.length()) {
                    val obj = results.optJSONObject(i) ?: continue
                    val title = HtmlEntityDecoder.stripTagsAndDecode(obj.optString("title")).trim()
                    val url = HtmlEntityDecoder.decode(obj.optString("url")).trim()
                    if (title.isBlank() || !url.startsWith("http")) continue
                    items.add(
                        DiscoverArticle(
                            id = "sf_${obj.optInt("id", i)}",
                            title = title,
                            summary = HtmlEntityDecoder.stripTagsAndDecode(obj.optString("summary")).trim().take(160),
                            url = url,
                            imageUrl = obj.optString("image_url").trim(),
                            sourceName = HtmlEntityDecoder.stripTagsAndDecode(obj.optString("news_site")).ifBlank { "Spaceflight" },
                            publishedAgo = formatAgoFromIso(obj.optString("published_at")),
                            topic = NewsTopic.SCIENCE,
                            region = if (i % 2 == 0) NewsWorldRegion.NORTH_AMERICA else NewsWorldRegion.EAST_ASIA
                        )
                    )
                }
                items
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchRssFeed(
        rssUrl: String,
        topic: NewsTopic,
        defaultSource: String,
        region: NewsWorldRegion,
        limit: Int
    ): List<DiscoverArticle> {
        return runCatching {
            val request = Request.Builder()
                .url(rssUrl)
                .header("User-Agent", "ORETMBrowser/3.5")
                .build()
            client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val xml = resp.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                parseRssXml(xml, topic, defaultSource, region, limit)
            }
        }.getOrDefault(emptyList())
    }

    private fun parseRssXml(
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
        var tag = ""
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var imageUrl = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && articles.size < limit) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    tag = parser.name.orEmpty().lowercase()
                    if (tag == "item" || tag == "entry") {
                        inItem = true
                        title = ""; link = ""; description = ""; pubDate = ""; imageUrl = ""
                    } else if (inItem) {
                        if (tag == "enclosure" || tag == "media:thumbnail" || tag == "media:content") {
                            val attrUrl = parser.getAttributeValue(null, "url").orEmpty()
                            if (attrUrl.startsWith("http") && imageUrl.isBlank()) imageUrl = attrUrl
                        } else if (tag == "link") {
                            val href = parser.getAttributeValue(null, "href").orEmpty()
                            if (href.startsWith("http") && link.isBlank()) link = href
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inItem) {
                        val txt = parser.text.orEmpty()
                        when (tag) {
                            "title" -> title += txt
                            "link" -> if (link.isBlank()) link += txt
                            "description", "summary", "content:encoded" -> description += txt
                            "pubdate", "published", "updated" -> pubDate += txt
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val endTag = parser.name.orEmpty().lowercase()
                    if ((endTag == "item" || endTag == "entry") && inItem) {
                        val cleanTitle = stripHtml(title).trim()
                        val cleanLink = HtmlEntityDecoder.decode(link).trim()
                        if (imageUrl.isBlank()) imageUrl = extractImgSrc(description)
                        val cleanSummary = stripHtml(description).trim().take(160)
                        if (cleanTitle.isNotBlank() && cleanLink.startsWith("http")) {
                            articles.add(
                                DiscoverArticle(
                                    id = "${topic.name}_${region.name}_${cleanLink.hashCode()}",
                                    title = cleanTitle,
                                    summary = cleanSummary.ifBlank { cleanTitle },
                                    url = cleanLink,
                                    imageUrl = imageUrl,
                                    sourceName = defaultSource,
                                    publishedAgo = cleanPubDate(pubDate),
                                    topic = topic,
                                    region = detectRegion(cleanTitle, region)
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

    private fun extractImgSrc(html: String): String {
        val match = Regex("<img[^>]+src=[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.getOrNull(1).orEmpty()
        return if (match.startsWith("http")) match else ""
    }

    private fun stripHtml(raw: String): String = HtmlEntityDecoder.stripTagsAndDecode(raw)

    private fun cleanPubDate(raw: String): String =
        raw.trim().takeIf { it.isNotBlank() }?.take(16) ?: "Сегодня"

    private fun formatAgoFromIso(iso: String): String =
        if (iso.length >= 10) iso.substring(0, 10) else "Сегодня"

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
                imageUrl = obj.optString("imageUrl"),
                sourceName = obj.optString("sourceName"),
                publishedAgo = obj.optString("publishedAgo"),
                topic = topic,
                region = region
            )
        }
    }.getOrDefault(emptyList())

    fun curatedFallbackArticles(): List<DiscoverArticle> = listOf(
        // EUROPE
        DiscoverArticle("c1", "Android и Material 3 Expressive: новые стандарты плавных интерфейсов", "Мобильные браузеры переходят на 60 FPS анимации, стеклянные карточки и приватный веб-движок.", "https://developer.android.com/design/ui/mobile", "", "Android Dev", "15 мин назад", NewsTopic.TECH, NewsWorldRegion.EUROPE),
        DiscoverArticle("c2", "Европа усиливает стандарты цифровой приватности и защиты данных", "Новые требования к браузерам расширяют контроль над куки и трекерами.", "https://www.bbc.com/russian", "", "BBC News", "28 мин назад", NewsTopic.TOP, NewsWorldRegion.EUROPE),
        DiscoverArticle("c3", "Прогноз погоды по Центральной Европе: мягкая зима и свежие ветры", "Метеослужбы Германии и Австрии опубликовали сводку на ближайшие 7 дней.", "https://open-meteo.com", "", "Meteo EU", "45 мин назад", NewsTopic.WEATHER, NewsWorldRegion.EUROPE),
        DiscoverArticle("c4", "Лига чемпионов: обзор главных матчей недели и тактические тренды", "Европейские гранды демонстрируют рекордную результативность и обновление составов.", "https://www.uefa.com", "", "UEFA Sport", "1 ч назад", NewsTopic.SPORTS, NewsWorldRegion.EUROPE),
        DiscoverArticle("c5", "ЕЦБ сохраняет курс на стабилизацию инфляции и цифровое евро", "Экономисты оценивают влияние новых ставок на рынок технологий и потребительский сектор.", "https://www.ecb.europa.eu", "", "EuroFinance", "1 ч назад", NewsTopic.ECONOMY, NewsWorldRegion.EUROPE),
        DiscoverArticle("c6", "Крупные игровые студии Европы готовят релизы на Unreal Engine 5.5", "Трассировка лучей и ускорение шейдеров делают графику реалистичнее на портативных устройствах.", "https://stopgame.ru", "", "StopGame", "2 ч назад", NewsTopic.GAMING, NewsWorldRegion.EUROPE),
        // NORTH AMERICA
        DiscoverArticle("c7", "NASA расширяет программу орбитальных телескопов для изучения экзопланет", "Инженеры показали новое поколение инфракрасных сенсоров для глубокого космоса.", "https://www.nasa.gov", "", "NASA", "35 мин назад", NewsTopic.SCIENCE, NewsWorldRegion.NORTH_AMERICA),
        DiscoverArticle("c8", "США и Канада ускоряют развитие дата-центров на чистой энергии", "Крупные облачные провайдеры переходят на гидро- и солнечную генерацию.", "https://arstechnica.com", "", "Ars Technica", "1 ч назад", NewsTopic.TECH, NewsWorldRegion.NORTH_AMERICA),
        DiscoverArticle("c9", "Рынки Северной Америки: динамика индексов и рост сектора ИИ-чипов", "Аналитики отмечают устойчивый спрос на мобильные и энергоэффективные процессоры.", "https://www.reuters.com/markets", "", "Reuters", "2 ч назад", NewsTopic.ECONOMY, NewsWorldRegion.NORTH_AMERICA),
        DiscoverArticle("c10", "Главные премьеры североамериканских спортивных лиг этого сезона", "Обзор самых ярких побед, рекордов и трансферных новостей.", "https://www.espn.com", "", "ESPN", "3 ч назад", NewsTopic.SPORTS, NewsWorldRegion.NORTH_AMERICA),
        // SOUTH AMERICA
        DiscoverArticle("c11", "Южная Америка наращивает инвестиции в солнечную и ветровую энергетику", "Бразилия и Чили выходят в лидеры по доле возобновляемых источников энергии.", "https://www.bbc.com/news/world/latin_america", "", "BBC LatAm", "1 ч назад", NewsTopic.WORLD, NewsWorldRegion.SOUTH_AMERICA),
        DiscoverArticle("c12", "Погода в Андах и Амазонии: учёные обновили спутниковые карты климата", "Новые данные помогают точнее прогнозировать осадки и температурные аномалии.", "https://earthobservatory.nasa.gov", "", "Climate Watch", "2 ч назад", NewsTopic.WEATHER, NewsWorldRegion.SOUTH_AMERICA),
        DiscoverArticle("c13", "Футбольный обзор Южной Америки: главные таланты сезона", "Молодые нападающие из Аргентины и Бразилии бьют рекорды результативности.", "https://www.conmebol.com", "", "LatAm Sport", "4 ч назад", NewsTopic.SPORTS, NewsWorldRegion.SOUTH_AMERICA),
        // EAST ASIA
        DiscoverArticle("c14", "Япония и Южная Корея тестируют высокоскоростные сети нового поколения", "Испытания беспроводной связи показали рекордную стабильность на транспорте.", "https://www3.nhk.or.jp/nhkworld/", "", "NHK World", "40 мин назад", NewsTopic.TECH, NewsWorldRegion.EAST_ASIA),
        DiscoverArticle("c15", "Игровая выставка в Токио: анонсы портативных консолей и RPG", "Разработчики представили десятки свежих проектов с поддержкой кроссплея.", "https://www.ign.com", "", "Tokyo Gaming", "1 ч назад", NewsTopic.GAMING, NewsWorldRegion.EAST_ASIA),
        DiscoverArticle("c16", "Лунные миссии Восточной Азии: новые открытия орбитальных зондов", "Аппараты передали детальные снимки полярных кратеров и минералов.", "https://www.space.com", "", "Space Asia", "2 ч назад", NewsTopic.SCIENCE, NewsWorldRegion.EAST_ASIA),
        DiscoverArticle("c17", "Экономика Восточной Азии: экспорт микроэлектроники набирает обороты", "Производители полупроводников увеличивают выпуск мобильных энергоэффективных чипов.", "https://www.nikkei.com", "", "Asia Markets", "3 ч назад", NewsTopic.ECONOMY, NewsWorldRegion.EAST_ASIA),
        // ASIA
        DiscoverArticle("c18", "Центральная и Южная Азия расширяют цифровые сервисы и логистику", "Новые оптические магистрали ускоряют интернет-соединение между регионами.", "https://www.bbc.com/news/world/asia", "", "BBC Asia", "50 мин назад", NewsTopic.WORLD, NewsWorldRegion.ASIA),
        DiscoverArticle("c19", "Космический запуск и научные спутники Южной Азии", "Программа наблюдения за Землёй получила обновление камер высокого разрешения.", "https://www.sciencedaily.com", "", "ScienceDaily", "2 ч назад", NewsTopic.SCIENCE, NewsWorldRegion.ASIA),
        DiscoverArticle("c20", "Киберспорт в Азии: финалы крупнейших турниров бьют рекорды просмотров", "Команды готовятся к международному гранд-финалу в прямом эфире.", "https://www.hltv.org", "", "Esports Asia", "3 ч назад", NewsTopic.GAMING, NewsWorldRegion.ASIA),
        // MIDDLE EAST
        DiscoverArticle("c21", "Дубай и Абу-Даби запускают новые автономные маршруты городского транспорта", "Умные системы навигации сокращают пробки и повышают экологичность мегаполисов.", "https://www.aljazeera.com", "", "Al Jazeera", "1 ч назад", NewsTopic.TOP, NewsWorldRegion.MIDDLE_EAST),
        DiscoverArticle("c22", "Ближний Восток развивает международные авиахабы и туризм", "Стамбул и Доха обновили рекорды по пассажиропотоку за квартал.", "https://www.bbc.com/news/world/middle_east", "", "ME World", "2 ч назад", NewsTopic.WORLD, NewsWorldRegion.MIDDLE_EAST),
        DiscoverArticle("c23", "Солнечные электростанции региона: прогноз генерации и погоды", "Ясное небо обеспечивает пиковую выработку чистой энергии.", "https://www.iea.org", "", "Energy Hub", "4 ч назад", NewsTopic.WEATHER, NewsWorldRegion.MIDDLE_EAST),
        // AFRICA
        DiscoverArticle("c24", "Финтех и мобильный интернет в Африке показывают двузначный рост", "Новые стартапы делают онлайн-платежи и образование доступнее миллионам пользователей.", "https://www.bbc.com/news/world/africa", "", "BBC Africa", "1 ч назад", NewsTopic.ECONOMY, NewsWorldRegion.AFRICA),
        DiscoverArticle("c25", "Научные обсерватории на юге Африки исследуют далёкие галактики", "Радиотелескопы зафиксировали редкий импульс из глубокого космоса.", "https://www.nature.com", "", "Nature News", "3 ч назад", NewsTopic.SCIENCE, NewsWorldRegion.AFRICA),
        DiscoverArticle("c26", "Главные новости африканского спорта и марафонского бега", "Участники международных стартов обновили лучшие результаты сезона.", "https://www.worldathletics.org", "", "World Sport", "5 ч назад", NewsTopic.SPORTS, NewsWorldRegion.AFRICA),
        // OCEANIA
        DiscoverArticle("c27", "Океания внедряет экологические проекты защиты коралловых рифов", "Учёные из Австралии и Новой Зеландии используют подводных роботов для мониторинга.", "https://www.abc.net.au/news", "", "ABC News", "1 ч назад", NewsTopic.WORLD, NewsWorldRegion.OCEANIA),
        DiscoverArticle("c28", "Погода в Сиднее и Окленде: прогноз океанских бризов на выходные", "Тихоокеанский антициклон принесёт солнечные дни и спокойное море.", "https://www.bom.gov.au", "", "Pacific Meteo", "2 ч назад", NewsTopic.WEATHER, NewsWorldRegion.OCEANIA),
        DiscoverArticle("c29", "Инди-студии Австралии представили свежие хиты для ПК и смартфонов", "Стильные приключения и головоломки уже доступны в каталогах.", "https://store.steampowered.com", "", "Steam News", "3 ч назад", NewsTopic.GAMING, NewsWorldRegion.OCEANIA),
        DiscoverArticle("c30", "Глобальный обзор технологий приватного поиска и WebGPU", "Как DuckDuckGo, Startpage и Brave Search развивают независимые индексы.", "https://habr.com", "", "Habr", "4 ч назад", NewsTopic.TOP, NewsWorldRegion.NORTH_AMERICA)
    )
}
