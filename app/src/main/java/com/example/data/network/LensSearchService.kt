package com.example.data.network

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.abs

data class LensColorSwatch(
    val nameRu: String,
    val colorInt: Int
)

data class LensMatchItem(
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String,
    val fullImageUrl: String,
    val sourceUrl: String,
    val sourceLabel: String
)

data class LensNetworkMatches(
    val summaryTitle: String,
    val summaryDescription: String,
    val summaryUrl: String,
    val summarySourceLabel: String,
    val items: List<LensMatchItem>
)

data class LensAnalysisState(
    val ocrText: String = "",
    val fileKeywords: List<String> = emptyList(),
    val dominantColors: List<LensColorSwatch> = emptyList(),
    val activeQuery: String = "",
    val summaryTitle: String = "",
    val summaryDescription: String = "",
    val summaryUrl: String = "",
    val summarySourceLabel: String = "",
    val matches: List<LensMatchItem> = emptyList()
)

object LensSearchService {

    private const val USER_AGENT =
        "ORETMBrowser/4.5 (https://oretm.browser; contact@oretm.browser) OkHttp/4.12"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val noiseTokens = setOf(
        "img", "dsc", "pxl", "photo", "image", "picture", "screenshot",
        "screen", "shot", "snap", "camera", "cam", "dcim", "vid", "wa",
        "received", "downloaded", "download", "copy", "edit", "final",
        "jpg", "jpeg", "png", "webp", "heic", "gif", "bmp", "lens", "tmp",
        "the", "and", "for", "with", "from", "this", "that", "drag", "frame",
        "pick", "gallery", "scanner", "oretm", "https", "http", "www", "com"
    )

    fun resolveDisplayName(context: Context, uri: Uri?): String? {
        if (uri == null) return null
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                }
        }.getOrNull() ?: uri.lastPathSegment
    }

    fun extractKeywordsFromFilename(displayName: String?): List<String> {
        if (displayName.isNullOrBlank()) return emptyList()
        val withoutExt = displayName.substringBeforeLast('.')
        return withoutExt
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .map { it.trim() }
            .filter { token ->
                token.length >= 3 &&
                    !token.all { it.isDigit() } &&
                    token.lowercase() !in noiseTokens &&
                    !token.matches(Regex("^\\d{4,}.*"))
            }
            .distinctBy { it.lowercase() }
            .take(5)
    }

    fun extractKeywordsFromOcr(ocrText: String): String {
        if (ocrText.isBlank()) return ""
        val firstMeaningful = ocrText.lines()
            .map { it.trim() }
            .firstOrNull { line ->
                line.length >= 3 &&
                    !line.startsWith("http://", ignoreCase = true) &&
                    !line.startsWith("https://", ignoreCase = true) &&
                    line.any { it.isLetter() }
            }
            .orEmpty()
        val source = firstMeaningful.ifBlank { ocrText }
        val tokens = source
            .replace(Regex("https?://\\S+"), " ")
            .split(Regex("[^\\p{L}\\p{N}-]+"))
            .map { it.trim('-') }
            .filter { it.length >= 3 && it.any { c -> c.isLetter() } }
            .take(4)
        return tokens.joinToString(" ")
    }

    fun analyzeDominantColors(bitmap: Bitmap): List<LensColorSwatch> {
        val sampleW = 24
        val sampleH = 24
        val scaled = runCatching {
            Bitmap.createScaledBitmap(bitmap, sampleW, sampleH, false)
        }.getOrNull() ?: return emptyList()

        val counts = mutableMapOf<String, Int>()
        val colorAccum = mutableMapOf<String, LongArray>()
        val hsv = FloatArray(3)

        for (y in 0 until sampleH) {
            for (x in 0 until sampleW) {
                val px = scaled.getPixel(x, y)
                if (Color.alpha(px) < 120) continue
                Color.colorToHSV(px, hsv)
                val bucket = classifyHsvBucket(hsv[0], hsv[1], hsv[2])
                counts[bucket] = (counts[bucket] ?: 0) + 1
                val acc = colorAccum.getOrPut(bucket) { LongArray(3) }
                acc[0] += Color.red(px)
                acc[1] += Color.green(px)
                acc[2] += Color.blue(px)
            }
        }
        if (scaled !== bitmap) {
            runCatching { scaled.recycle() }
        }

        return counts.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { (label, count) ->
                val acc = colorAccum[label]!!
                val r = (acc[0] / count).toInt().coerceIn(0, 255)
                val g = (acc[1] / count).toInt().coerceIn(0, 255)
                val b = (acc[2] / count).toInt().coerceIn(0, 255)
                LensColorSwatch(nameRu = label, colorInt = Color.rgb(r, g, b))
            }
    }

    private fun classifyHsvBucket(hue: Float, sat: Float, value: Float): String = when {
        value < 0.18f -> "чёрный"
        sat < 0.14f && value > 0.80f -> "белый"
        sat < 0.16f -> "серый"
        hue < 18f || hue >= 342f -> "красный"
        hue < 42f -> "оранжевый"
        hue < 68f -> "жёлтый"
        hue < 155f -> "зелёный"
        hue < 195f -> "бирюзовый"
        hue < 248f -> "синий"
        hue < 292f -> "фиолетовый"
        else -> "розовый"
    }

    fun buildSmartLensQuery(
        ocrText: String,
        fileKeywords: List<String>,
        dominantColors: List<LensColorSwatch>,
        manualOverride: String? = null
    ): String {
        if (!manualOverride.isNullOrBlank()) return manualOverride.trim()
        val ocrKw = extractKeywordsFromOcr(ocrText)
        if (ocrKw.isNotBlank()) return ocrKw
        if (fileKeywords.isNotEmpty()) return fileKeywords.take(4).joinToString(" ")
        val primaryColor = dominantColors.firstOrNull {
            it.nameRu !in setOf("белый", "серый", "чёрный")
        }?.nameRu ?: dominantColors.firstOrNull()?.nameRu
        return if (!primaryColor.isNullOrBlank()) "$primaryColor пейзаж природа" else "architecture nature"
    }

    suspend fun searchMatches(
        query: String,
        langCode: String = "ru"
    ): LensNetworkMatches = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) {
            return@withContext LensNetworkMatches("", "", "", "", emptyList())
        }
        val safeLang = when (langCode.lowercase()) {
            "ru", "en", "de", "fr", "es", "tr", "kk", "uk", "ja", "zh", "ko", "it", "pl", "ar" -> langCode.lowercase()
            else -> "en"
        }

        val wikiLocalized = fetchWikipediaMatches(cleanQuery, safeLang)
        val wikiFallback = if (wikiLocalized.summaryDescription.isBlank() && safeLang != "en") {
            fetchWikipediaMatches(cleanQuery, "en")
        } else {
            null
        }
        val commonsItems = fetchWikimediaCommonsMatches(cleanQuery)

        val chosenSummaryTitle = wikiLocalized.summaryTitle.ifBlank { wikiFallback?.summaryTitle.orEmpty() }
        val chosenSummaryDesc = wikiLocalized.summaryDescription.ifBlank { wikiFallback?.summaryDescription.orEmpty() }
        val chosenSummaryUrl = wikiLocalized.summaryUrl.ifBlank { wikiFallback?.summaryUrl.orEmpty() }
        val chosenSummaryLabel = wikiLocalized.summarySourceLabel.ifBlank { wikiFallback?.summarySourceLabel.orEmpty() }

        val combined = buildList {
            addAll(wikiLocalized.items)
            addAll(commonsItems)
            if (wikiFallback != null) addAll(wikiFallback.items)
        }.distinctBy { it.thumbnailUrl.ifBlank { it.sourceUrl } }.take(14)

        LensNetworkMatches(
            summaryTitle = chosenSummaryTitle,
            summaryDescription = chosenSummaryDesc,
            summaryUrl = chosenSummaryUrl,
            summarySourceLabel = chosenSummaryLabel,
            items = combined
        )
    }

    private fun fetchWikimediaCommonsMatches(query: String): List<LensMatchItem> {
        val encoded = runCatching { URLEncoder.encode(query, "UTF-8") }.getOrDefault(query)
        val url = "https://commons.wikimedia.org/w/api.php?action=query&generator=search" +
            "&gsrsearch=$encoded&gsrnamespace=6&gsrlimit=12" +
            "&prop=imageinfo&iiprop=url|size&iiurlwidth=600&format=json&origin=*"
        val body = executeGet(url) ?: return emptyList()
        return parseCommonsJson(body)
    }

    private fun fetchWikipediaMatches(query: String, lang: String): LensNetworkMatches {
        val encoded = runCatching { URLEncoder.encode(query, "UTF-8") }.getOrDefault(query)
        val url = "https://$lang.wikipedia.org/w/api.php?action=query&generator=search" +
            "&gsrsearch=$encoded&gsrlimit=6" +
            "&prop=pageimages|extracts&exintro=1&explaintext=1&exchars=280" +
            "&piprop=thumbnail|original&pithumbsize=600&format=json&origin=*"
        val body = executeGet(url) ?: return LensNetworkMatches("", "", "", "", emptyList())
        return parseWikipediaJson(body, lang)
    }

    private fun executeGet(url: String): String? = runCatching {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body?.string()
        }
    }.getOrNull()

    fun parseCommonsJson(rawJson: String): List<LensMatchItem> {
        return runCatching {
            val root = JSONObject(rawJson)
            val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
            val results = mutableListOf<LensMatchItem>()
            val keys = pages.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val page = pages.optJSONObject(key) ?: continue
                val titleRaw = page.optString("title").removePrefix("File:").substringBeforeLast('.')
                val infoArr = page.optJSONArray("imageinfo") ?: continue
                val info = infoArr.optJSONObject(0) ?: continue
                val thumb = info.optString("thumburl").ifBlank { info.optString("url") }
                val full = info.optString("url").ifBlank { thumb }
                if (thumb.isBlank()) continue
                val descUrl = info.optString("descriptionurl")
                    .ifBlank { "https://commons.wikimedia.org/wiki/${page.optString("title").replace(' ', '_')}" }
                val width = info.optInt("width", 0)
                val height = info.optInt("height", 0)
                val ext = full.substringAfterLast('.', "").lowercase()
                if (ext in setOf("svg", "pdf", "djvu", "tif", "tiff")) continue
                val dimLabel = if (width > 0 && height > 0) "${width}x${height}" else "Wikimedia Commons"
                results.add(
                    LensMatchItem(
                        title = titleRaw.replace('_', ' ').take(64),
                        subtitle = dimLabel,
                        thumbnailUrl = thumb,
                        fullImageUrl = full,
                        sourceUrl = descUrl,
                        sourceLabel = "commons.wikimedia.org"
                    )
                )
            }
            results.take(10)
        }.getOrDefault(emptyList())
    }

    fun parseWikipediaJson(rawJson: String, lang: String): LensNetworkMatches {
        return runCatching {
            val root = JSONObject(rawJson)
            val pagesObj = root.optJSONObject("query")?.optJSONObject("pages")
                ?: return LensNetworkMatches("", "", "", "", emptyList())

            val pagesList = mutableListOf<JSONObject>()
            val keys = pagesObj.keys()
            while (keys.hasNext()) {
                pagesObj.optJSONObject(keys.next())?.let { pagesList.add(it) }
            }
            pagesList.sortBy { abs(it.optInt("index", 99)) }

            var summaryTitle = ""
            var summaryDesc = ""
            var summaryUrl = ""
            val items = mutableListOf<LensMatchItem>()

            pagesList.forEach { page ->
                val title = page.optString("title").trim()
                if (title.isBlank()) return@forEach
                val pageUrl = "https://$lang.wikipedia.org/wiki/${title.replace(' ', '_')}"
                val extract = page.optString("extract").trim()
                val thumb = page.optJSONObject("thumbnail")?.optString("source").orEmpty()
                val original = page.optJSONObject("original")?.optString("source").orEmpty()

                if (summaryDesc.isBlank() && extract.isNotBlank()) {
                    summaryTitle = title
                    summaryDesc = extract
                    summaryUrl = pageUrl
                }

                if (thumb.isNotBlank()) {
                    items.add(
                        LensMatchItem(
                            title = title,
                            subtitle = extract.take(72).ifBlank { "Статья Wikipedia" },
                            thumbnailUrl = thumb,
                            fullImageUrl = original.ifBlank { thumb },
                            sourceUrl = pageUrl,
                            sourceLabel = "$lang.wikipedia.org"
                        )
                    )
                }
            }

            LensNetworkMatches(
                summaryTitle = summaryTitle,
                summaryDescription = summaryDesc,
                summaryUrl = summaryUrl,
                summarySourceLabel = if (summaryUrl.isNotBlank()) "$lang.wikipedia.org" else "",
                items = items
            )
        }.getOrDefault(LensNetworkMatches("", "", "", "", emptyList()))
    }
}
