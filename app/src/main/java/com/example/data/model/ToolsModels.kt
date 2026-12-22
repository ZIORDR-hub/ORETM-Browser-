package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class RadioStation(
    val id: String,
    val name: String,
    val genre: String,
    val country: String,
    val streamUrl: String,
    val fallbackStreamUrl: String = "",
    val accentHex: Long,
    val frequencyLabel: String,
    val isReachable: Boolean? = null
)

@Immutable
data class RadioPlayerState(
    val stations: List<RadioStation> = defaultRadioStations(),
    val currentStationId: String? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isRefreshing: Boolean = false,
    val statusMessage: String = "Выберите станцию для онлайн-эфира"
) {
    val currentStation: RadioStation?
        get() = stations.firstOrNull { it.id == currentStationId }
}

fun defaultRadioStations(): List<RadioStation> = listOf(
    RadioStation(
        id = "lofi_hiphop",
        name = "Lofi Hip-Hop",
        genre = "Lofi • Учёба и фокус",
        country = "Мир",
        streamUrl = "https://stream.zeno.fm/0r0xa792kwzuv",
        fallbackStreamUrl = "https://ice1.somafm.com/groovesalad-128-mp3",
        accentHex = 0xFF8B5CF6,
        frequencyLabel = "24/7 HD"
    ),
    RadioStation(
        id = "europa_plus",
        name = "Европа Плюс",
        genre = "Pop • Поп и хиты",
        country = "Россия / СНГ",
        streamUrl = "https://ep128.hostingradio.ru:8030/ep128",
        fallbackStreamUrl = "https://europaplus.hostingradio.ru:8014/europaplus128.mp3",
        accentHex = 0xFFEF4444,
        frequencyLabel = "106.2 FM"
    ),
    RadioStation(
        id = "german_radio",
        name = "Немецкое радио (DLF)",
        genre = "News • Pop • Культура",
        country = "Германия",
        streamUrl = "https://st01.sslstream.dlf.de/dlf/01/128/mp3/stream.mp3",
        fallbackStreamUrl = "https://streams.rsa-sachsen.de/rsa-live/mp3-192/streams.rsa-sachsen.de/",
        accentHex = 0xFFF59E0B,
        frequencyLabel = "97.3 FM"
    ),
    RadioStation(
        id = "turkish_hits",
        name = "PowerTurk FM",
        genre = "Pop • Турецкие хиты",
        country = "Турция",
        streamUrl = "https://listen.powerapp.com.tr/powerturk/mpeg/icecast.audio",
        fallbackStreamUrl = "https://ssldyg.radyotvonline.com/smil/smil:kralpop.smil/playlist.m3u8",
        accentHex = 0xFFEC4899,
        frequencyLabel = "99.8 FM"
    ),
    RadioStation(
        id = "classic_rock_fm",
        name = "Rock Antenne",
        genre = "Rock • Классический и инди-рок",
        country = "Германия / Мир",
        streamUrl = "https://stream.rockantenne.de/rockantenne/stream/mp3",
        fallbackStreamUrl = "https://ice1.somafm.com/indiepop-128-mp3",
        accentHex = 0xFFF97316,
        frequencyLabel = "104.7 FM"
    ),
    RadioStation(
        id = "phonk_drift",
        name = "Phonk & Drift FM",
        genre = "Phonk • Ночной драйв",
        country = "Мир",
        streamUrl = "https://stream.zeno.fm/4g2v5z8d1a0uv",
        fallbackStreamUrl = "https://ice1.somafm.com/beatblender-128-mp3",
        accentHex = 0xFFD946EF,
        frequencyLabel = "BASS HD"
    ),
    RadioStation(
        id = "world_news_radio",
        name = "BBC World Service",
        genre = "News • Мировые сводки",
        country = "Великобритания",
        streamUrl = "https://stream.live.vc.bbcmedia.co.uk/bbc_world_service",
        fallbackStreamUrl = "https://npr-ice.streamguys1.com/live.mp3",
        accentHex = 0xFF0EA5E9,
        frequencyLabel = "LIVE WS"
    ),
    RadioStation(
        id = "smooth_jazz",
        name = "Smooth Jazz Lounge",
        genre = "Jazz • Спокойный лаундж",
        country = "США / Мир",
        streamUrl = "https://ice1.somafm.com/secretagent-128-mp3",
        fallbackStreamUrl = "https://ice2.somafm.com/illstreet-128-mp3",
        accentHex = 0xFF14B8A6,
        frequencyLabel = "101.5 FM"
    ),
    RadioStation(
        id = "synth_pop_night",
        name = "Night Synthwave",
        genre = "Pop • Lofi • Ретро-синт",
        country = "Европа / Мир",
        streamUrl = "https://ice1.somafm.com/defcon-128-mp3",
        fallbackStreamUrl = "https://ice2.somafm.com/groovesalad-128-mp3",
        accentHex = 0xFF6366F1,
        frequencyLabel = "80S HD"
    ),
    RadioStation(
        id = "jazz_paris",
        name = "FIP Jazz Paris",
        genre = "Jazz • Парижский эфир",
        country = "Франция",
        streamUrl = "https://icecast.radiofrance.fr/fipjazz-midfi.mp3",
        fallbackStreamUrl = "https://icecast.radiofrance.fr/fip-midfi.mp3",
        accentHex = 0xFF10B981,
        frequencyLabel = "105.1 FM"
    )
)

@Immutable
data class TvScheduleItem(
    val time: String,
    val title: String,
    val isLiveNow: Boolean = false
)

@Immutable
data class TvChannel(
    val id: String,
    val name: String,
    val category: String,
    val region: String,
    val country: String,
    val description: String,
    val streamUrl: String,
    val accentHex: Long,
    val schedule: List<TvScheduleItem>
)

fun defaultTvChannels(): List<TvChannel> = listOf(
    TvChannel(
        id = "dw_news",
        name = "DW News",
        category = "Новости",
        region = "Европа",
        country = "Германия",
        description = "Круглосуточный эфир Deutsche Welle из Германии",
        streamUrl = "https://www.dw.com/en/live-tv/s-100825",
        accentHex = 0xFF2563EB,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Newsline Europe & World", isLiveNow = true),
            TvScheduleItem("+1 ч", "Business & Tech Today"),
            TvScheduleItem("+2 ч", "Focus on Europe")
        )
    ),
    TvChannel(
        id = "france24",
        name = "France 24",
        category = "Новости",
        region = "Европа",
        country = "Франция",
        description = "Международные события и аналитика из Парижа",
        streamUrl = "https://www.france24.com/en/live",
        accentHex = 0xFF0EA5E9,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Live World Newsroom", isLiveNow = true),
            TvScheduleItem("+1 ч", "The Debate"),
            TvScheduleItem("+2 ч", "Tech 24")
        )
    ),
    TvChannel(
        id = "aljazeera",
        name = "Al Jazeera English",
        category = "Новости",
        region = "Ближний Восток",
        country = "Катар",
        description = "Прямые включения со всех континентов",
        streamUrl = "https://www.aljazeera.com/live",
        accentHex = 0xFFF59E0B,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Global News Live", isLiveNow = true),
            TvScheduleItem("+1 ч", "Inside Story"),
            TvScheduleItem("+2 ч", "Counting the Cost")
        )
    ),
    TvChannel(
        id = "euronews",
        name = "Euronews",
        category = "Новости",
        region = "Европа",
        country = "Европа / Франция",
        description = "Европейский взгляд на мировые события на русском",
        streamUrl = "https://ru.euronews.com/live",
        accentHex = 0xFF6366F1,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Главные новости часа", isLiveNow = true),
            TvScheduleItem("+1 ч", "Euronews Next"),
            TvScheduleItem("+2 ч", "Погода и рынки Европы")
        )
    ),
    TvChannel(
        id = "nasa_tv",
        name = "NASA Public TV",
        category = "Наука и космос",
        region = "Северная Америка",
        country = "США",
        description = "Прямые трансляции с МКС и запусков ракет",
        streamUrl = "https://plus.nasa.gov/live/",
        accentHex = 0xFF14B8A6,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Earth From Orbit Live", isLiveNow = true),
            TvScheduleItem("+1 ч", "ISS Mission Update"),
            TvScheduleItem("+2 ч", "Deep Space Telescope")
        )
    ),
    TvChannel(
        id = "nhk_world",
        name = "NHK World Japan",
        category = "Культура и Азия",
        region = "Восточная Азия",
        country = "Япония",
        description = "Япония, технологии и азиатская повестка в прямом эфире",
        streamUrl = "https://www3.nhk.or.jp/nhkworld/en/live/",
        accentHex = 0xFFEC4899,
        schedule = listOf(
            TvScheduleItem("Сейчас", "NHK Newsline Asia", isLiveNow = true),
            TvScheduleItem("+1 ч", "Design Talks Plus"),
            TvScheduleItem("+2 ч", "Science View")
        )
    ),
    TvChannel(
        id = "sky_news",
        name = "Sky News Live",
        category = "Новости",
        region = "Европа",
        country = "Великобритания",
        description = "Срочные новости и прямые эфиры из Лондона",
        streamUrl = "https://news.sky.com/watch-live",
        accentHex = 0xFFE11D48,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Breaking News Live", isLiveNow = true),
            TvScheduleItem("+1 ч", "The World With Yalda Hakim"),
            TvScheduleItem("+2 ч", "Sky Tech & Science")
        )
    ),
    TvChannel(
        id = "abc_news_live",
        name = "ABC News Live",
        category = "Новости и эфир",
        region = "Северная Америка",
        country = "США",
        description = "Круглосуточный американский новостной канал",
        streamUrl = "https://abcnews.go.com/Live",
        accentHex = 0xFF3B82F6,
        schedule = listOf(
            TvScheduleItem("Сейчас", "ABC News Live Morning", isLiveNow = true),
            TvScheduleItem("+1 ч", "World News Tonight"),
            TvScheduleItem("+2 ч", "Prime Report")
        )
    ),
    TvChannel(
        id = "arirang_tv",
        name = "Arirang TV",
        category = "Культура и музыка",
        region = "Восточная Азия",
        country = "Южная Корея",
        description = "K-Culture, технологии и новости из Сеула",
        streamUrl = "https://www.arirang.com/live",
        accentHex = 0xFFA855F7,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Arirang News Live", isLiveNow = true),
            TvScheduleItem("+1 ч", "Simply K-Pop"),
            TvScheduleItem("+2 ч", "Bizline Korea")
        )
    ),
    TvChannel(
        id = "tv5_monde",
        name = "TV5Monde",
        category = "Культура и кино",
        region = "Европа",
        country = "Франция / Мир",
        description = "Франкоязычные новости, кино, путешествия и культура",
        streamUrl = "https://www.tv5monde.com",
        accentHex = 0xFF06B6D4,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Journal International", isLiveNow = true),
            TvScheduleItem("+1 ч", "Destination Voyage"),
            TvScheduleItem("+2 ч", "Culture & Cinema")
        )
    ),
    TvChannel(
        id = "cbc_news",
        name = "CBC News Explore",
        category = "Новости",
        region = "Северная Америка",
        country = "Канада",
        description = "Североамериканские репортажи, документалистика и спорт",
        streamUrl = "https://www.cbc.ca/news/streaming",
        accentHex = 0xFFDC2626,
        schedule = listOf(
            TvScheduleItem("Сейчас", "CBC Live Headlines", isLiveNow = true),
            TvScheduleItem("+1 ч", "Marketplace"),
            TvScheduleItem("+2 ч", "The National")
        )
    ),
    TvChannel(
        id = "wion_news",
        name = "WION Global",
        category = "Новости и Азия",
        region = "Азия",
        country = "Индия",
        description = "Международная аналитика и бизнес-новости из Нью-Дели",
        streamUrl = "https://www.wionews.com/live-tv",
        accentHex = 0xFFF97316,
        schedule = listOf(
            TvScheduleItem("Сейчас", "Global Summit Live", isLiveNow = true),
            TvScheduleItem("+1 ч", "Gravitas"),
            TvScheduleItem("+2 ч", "World Business Watch")
        )
    )
)

enum class SearchVerticalTab(val labelRu: String) {
    ALL("Все"),
    IMAGES("Картинки"),
    VIDEOS("Видео"),
    SHOPPING("Покупки"),
    NEWS("Новости"),
    BOOKS("Книги"),
    FINANCE("Финансы"),
    WEB("Веб-версия")
}

enum class SearchLanguageFilter(val labelRu: String) {
    ALL("На всех языках"),
    RUSSIAN("На русском")
}

enum class SearchTimeFilter(val labelRu: String) {
    ANY("За всё время"),
    DAY("За 24 часа"),
    WEEK("За неделю"),
    MONTH("За месяц")
}

enum class ImageSizeFilter(val labelRu: String) {
    ALL("Все размеры"),
    LARGE("Большие"),
    HD("HD"),
    WALLPAPER("Обои")
}

enum class ImageOrientationFilter(val labelRu: String) {
    ALL("Любая"),
    PORTRAIT("Вертикальные"),
    SQUARE("Квадратные"),
    LANDSCAPE("Горизонтальные")
}

enum class ImageTypeFilter(val labelRu: String) {
    ALL("Все типы"),
    PHOTO("Фото"),
    ART_3D("3D и Арт"),
    PNG_TRANSPARENT("PNG фон")
}

@Immutable
data class SearchFilterState(
    val language: SearchLanguageFilter = SearchLanguageFilter.ALL,
    val timeRange: SearchTimeFilter = SearchTimeFilter.ANY,
    val exactMatch: Boolean = false,
    val deepSearch: Boolean = false,
    val deepImageSearch: Boolean = false,
    val imageSizeFilter: ImageSizeFilter = ImageSizeFilter.ALL,
    val imageOrientationFilter: ImageOrientationFilter = ImageOrientationFilter.ALL,
    val imageTypeFilter: ImageTypeFilter = ImageTypeFilter.ALL
)

@Immutable
data class SearchImageResult(
    val title: String,
    val imageUrl: String,
    val fullImageUrl: String = imageUrl,
    val sourceUrl: String,
    val domain: String,
    val dimensions: String = "HD",
    val width: Int = 0,
    val height: Int = 0,
    val isTransparentPng: Boolean = false
)

@Immutable
data class SearchVideoResult(
    val title: String,
    val url: String,
    val channel: String,
    val duration: String,
    val viewsLabel: String,
    val thumbnailUrl: String = ""
)

@Immutable
data class SearchProductResult(
    val title: String,
    val url: String,
    val store: String,
    val priceLabel: String,
    val rating: Float,
    val reviewsCount: Int,
    val imageUrl: String = ""
)

@Immutable
data class SearchBookResult(
    val title: String,
    val url: String,
    val author: String,
    val year: String,
    val summary: String,
    val coverUrl: String = ""
)

@Immutable
data class SearchFinanceQuote(
    val symbol: String,
    val name: String,
    val priceLabel: String,
    val changePercent: String,
    val isPositive: Boolean,
    val url: String,
    val category: String
)

@Immutable
data class SearchResultItem(
    val title: String,
    val url: String,
    val displayDomain: String,
    val snippet: String,
    val imageUrl: String = "",
    val publishedLabel: String = ""
)

@Immutable
data class SearchInstantAnswer(
    val title: String,
    val summary: String,
    val sourceUrl: String,
    val sourceLabel: String,
    val imageUrl: String = ""
)

@Immutable
data class DeepSearchSource(
    val title: String,
    val url: String,
    val domain: String,
    val category: String
)

@Immutable
data class DeepSearchSummary(
    val headline: String,
    val overview: String,
    val wikipediaFacts: List<String> = emptyList(),
    val newsHighlights: List<String> = emptyList(),
    val analyticalNotes: List<String> = emptyList(),
    val sources: List<DeepSearchSource> = emptyList()
)

@Immutable
data class SearchPageState(
    val query: String = "",
    val isLoading: Boolean = false,
    val activeTab: SearchVerticalTab = SearchVerticalTab.ALL,
    val filters: SearchFilterState = SearchFilterState(),
    val resultCountLabel: String = "",
    val elapsedSeconds: String = "",
    val instantAnswer: SearchInstantAnswer? = null,
    val deepSummary: DeepSearchSummary? = null,
    val results: List<SearchResultItem> = emptyList(),
    val images: List<SearchImageResult> = emptyList(),
    val videos: List<SearchVideoResult> = emptyList(),
    val products: List<SearchProductResult> = emptyList(),
    val newsResults: List<SearchResultItem> = emptyList(),
    val books: List<SearchBookResult> = emptyList(),
    val financeQuotes: List<SearchFinanceQuote> = emptyList(),
    val errorMessage: String? = null
)

@Immutable
data class AssistantSummaryState(
    val pageTitle: String = "",
    val pageUrl: String = "",
    val summaryBullets: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val answerText: String = ""
)
