package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LanguageEntry
import com.example.data.model.LocalizationCatalog
import com.example.data.model.RegionOption
import kotlin.math.abs

/**
 * Full BCP-47 speech recognition locale mapping for every language in [LocalizationCatalog].
 */
object VoiceLanguageCatalog {

    val allLanguages: List<LanguageEntry> = LocalizationCatalog.languages

    private val speechTagByCode: Map<String, String> = mapOf(
        "ru" to "ru-RU",
        "en" to "en-US",
        "de" to "de-DE",
        "tr" to "tr-TR",
        "kk" to "kk-KZ",
        "uz" to "uz-UZ",
        "zh" to "zh-CN",
        "es" to "es-ES",
        "fr" to "fr-FR",
        "ja" to "ja-JP",
        "ko" to "ko-KR",
        "ar" to "ar-SA",
        "uk" to "uk-UA",
        "be" to "be-BY",
        "ms" to "ms-MY",
        "it" to "it-IT",
        "pl" to "pl-PL",
        "pt" to "pt-BR",
        "nl" to "nl-NL",
        "sv" to "sv-SE",
        "no" to "nb-NO",
        "da" to "da-DK",
        "fi" to "fi-FI",
        "cs" to "cs-CZ",
        "sk" to "sk-SK",
        "hu" to "hu-HU",
        "ro" to "ro-RO",
        "bg" to "bg-BG",
        "el" to "el-GR",
        "he" to "he-IL",
        "hi" to "hi-IN",
        "bn" to "bn-BD",
        "ur" to "ur-PK",
        "fa" to "fa-IR",
        "id" to "id-ID",
        "vi" to "vi-VN",
        "th" to "th-TH",
        "tl" to "fil-PH",
        "az" to "az-AZ",
        "hy" to "hy-AM",
        "ka" to "ka-GE",
        "ky" to "ky-KG",
        "tg" to "tg-TJ",
        "tk" to "tk-TM",
        "mn" to "mn-MN",
        "sr" to "sr-RS",
        "hr" to "hr-HR",
        "sl" to "sl-SI",
        "et" to "et-EE",
        "lv" to "lv-LV",
        "lt" to "lt-LT",
        "sq" to "sq-AL",
        "mk" to "mk-MK",
        "bs" to "bs-BA",
        "is" to "is-IS",
        "ga" to "ga-IE",
        "cy" to "cy-GB",
        "eu" to "eu-ES",
        "ca" to "ca-ES",
        "gl" to "gl-ES",
        "sw" to "sw-KE",
        "am" to "am-ET",
        "ha" to "ha-NG",
        "yo" to "yo-NG",
        "af" to "af-ZA",
        "ne" to "ne-NP",
        "si" to "si-LK",
        "ta" to "ta-IN",
        "te" to "te-IN",
        "ml" to "ml-IN",
        "kn" to "kn-IN",
        "mr" to "mr-IN",
        "pa" to "pa-IN",
        "km" to "km-KH",
        "lo" to "lo-LA",
        "my" to "my-MM"
    )

    fun speechLocaleTagFor(code: String): String {
        val normalized = code.trim().lowercase()
        return speechTagByCode[normalized] ?: "${normalized}-${normalized.uppercase()}"
    }

    fun findLanguage(code: String): LanguageEntry =
        allLanguages.firstOrNull { it.code.equals(code, ignoreCase = true) }
            ?: allLanguages.first()

    /**
     * Resolves the 4th quick-access chip based on the user's selected region or app language.
     * Falls back to Turkish if the region matches one of the first 3 chips (ru/en/de).
     */
    fun regionQuickLanguage(region: RegionOption, appLanguageCode: String): LanguageEntry {
        val country = region.countryName.lowercase()
        val mappedCode = when {
            "турц" in country -> "tr"
            "казах" in country -> "kk"
            "узбек" in country -> "uz"
            "кыргыз" in country || "киргиз" in country -> "ky"
            "украин" in country -> "uk"
            "белорус" in country || "беларус" in country -> "be"
            "азербайдж" in country -> "az"
            "армен" in country -> "hy"
            "груз" in country -> "ka"
            "таджик" in country -> "tg"
            "туркмен" in country -> "tk"
            "кита" in country || "тайван" in country -> "zh"
            "япон" in country -> "ja"
            "коре" in country -> "ko"
            "франц" in country -> "fr"
            "испан" in country || "мексик" in country || "аргентин" in country -> "es"
            "итал" in country -> "it"
            "польш" in country -> "pl"
            "нидерл" in country || "голланд" in country -> "nl"
            "португал" in country || "бразил" in country -> "pt"
            "инди" in country -> "hi"
            "индонез" in country -> "id"
            "вьетнам" in country -> "vi"
            "таиланд" in country -> "th"
            "егип" in country || "эмират" in country || "оаэ" in country || "саудов" in country || "катар" in country -> "ar"
            "израил" in country -> "he"
            "швец" in country -> "sv"
            "норвег" in country -> "no"
            "финлянд" in country -> "fi"
            "чех" in country -> "cs"
            "румын" in country -> "ro"
            "венгр" in country -> "hu"
            "грец" in country -> "el"
            "болгар" in country -> "bg"
            "серб" in country -> "sr"
            "хорват" in country -> "hr"
            "эстон" in country -> "et"
            "латв" in country -> "lv"
            "литв" in country -> "lt"
            "малайз" in country -> "ms"
            "филиппин" in country -> "tl"
            "монгол" in country -> "mn"
            "иран" in country -> "fa"
            "пакист" in country -> "ur"
            "банглад" in country -> "bn"
            "юар" in country || "южн" in country && "африк" in country -> "af"
            else -> appLanguageCode.lowercase()
        }
        val fixedCode = if (mappedCode in setOf("ru", "en", "de")) "tr" else mappedCode
        return findLanguage(fixedCode)
    }

    fun quickPromptsFor(langCode: String): List<String> = when (langCode.lowercase()) {
        "ru" -> listOf(
            "Погода сегодня",
            "Новости науки и технологий",
            "Курс евро к доллару",
            "Рецепт пасты карбонара"
        )
        "en" -> listOf(
            "Weather forecast today",
            "Latest science news",
            "Euro to USD exchange rate",
            "Material 3 Expressive UI"
        )
        "de" -> listOf(
            "Wetter heute in Freiberg",
            "Aktuelle Nachrichten",
            "DB Bahn Fahrplan",
            "TU Bergakademie Freiberg"
        )
        "tr" -> listOf(
            "Bugun hava durumu",
            "Son dakika haberleri",
            "Doviz kurlari",
            "Istanbul gezilecek yerler"
        )
        "kk" -> listOf(
            "Бүгінгі ауа райы",
            "Соңғы жаңалықтар",
            "Валюта бағамы",
            "Алматы қызықты жерлер"
        )
        "uz" -> listOf(
            "Bugungi ob-havo",
            "So'nggi yangiliklar",
            "Valyuta kursi",
            "Toshkent tarixi"
        )
        "fr" -> listOf(
            "Meteo aujourd'hui",
            "Actualites du jour",
            "Taux de change euro",
            "Musees de Paris"
        )
        "es" -> listOf(
            "El tiempo hoy",
            "Noticias de ciencia",
            "Tipo de cambio",
            "Historia del arte"
        )
        "ja" -> listOf("今日の天気", "科学ニュース", "為替レート", "東京 観光")
        "zh" -> listOf("今天天气", "科技新闻", "实时汇率", "维基百科")
        "ko" -> listOf("오늘 날씨", "과학 뉴스", "환율 정보", "서울 여행")
        "ar" -> listOf("الطقس اليوم", "أخبار العلوم", "سعر الصرف", "موسوعة")
        "uk" -> listOf("Погода сьогодні", "Новини науки", "Курс валют", "Цікаві факти")
        else -> listOf(
            "Weather today",
            "Science news",
            "Currency rates",
            "Wikipedia"
        )
    }

    /**
     * Quick-access row: Russian, English, Deutsch, and the Region/App language (4 chips total).
     */
    fun topQuickLanguages(region: RegionOption, appLanguageCode: String): List<LanguageEntry> = listOf(
        findLanguage("ru"),
        findLanguage("en"),
        findLanguage("de"),
        regionQuickLanguage(region, appLanguageCode)
    ).distinctBy { it.code.lowercase() }
}

/**
 * Zero-emoji crisp vector flag badge for [LanguageEntry] (authentic stripe flags for major
 * languages, clean color-coded ISO badge for others).
 */
@Composable
fun LanguageFlagBadge(
    entry: LanguageEntry,
    modifier: Modifier = Modifier,
    width: Dp = 26.dp,
    height: Dp = 18.dp
) {
    val code = entry.code.lowercase()
    val stripes: List<Color>? = when (code) {
        "ru" -> listOf(Color(0xFFF8FAFC), Color(0xFF2563EB), Color(0xFFDC2626))
        "de" -> listOf(Color(0xFF111827), Color(0xFFDC2626), Color(0xFFFACC15))
        "nl" -> listOf(Color(0xFFAE1C28), Color(0xFFF8FAFC), Color(0xFF21468B))
        "uk" -> listOf(Color(0xFF005BBB), Color(0xFFFFD500))
        "hu" -> listOf(Color(0xFFCD2A3E), Color(0xFFF8FAFC), Color(0xFF436F4D))
        "bg" -> listOf(Color(0xFFF8FAFC), Color(0xFF00966E), Color(0xFFD62612))
        "lt" -> listOf(Color(0xFFFDB913), Color(0xFF006A44), Color(0xFFC1272D))
        "et" -> listOf(Color(0xFF0072CE), Color(0xFF111827), Color(0xFFF8FAFC))
        "lv" -> listOf(Color(0xFF9E3039), Color(0xFFF8FAFC), Color(0xFF9E3039))
        "hy" -> listOf(Color(0xFFD90012), Color(0xFF0033A0), Color(0xFFF2A800))
        "az" -> listOf(Color(0xFF00B5E2), Color(0xFFEF3340), Color(0xFF509E2F))
        "uz" -> listOf(Color(0xFF1EB53A), Color(0xFFF8FAFC), Color(0xFF0099B5))
        "id" -> listOf(Color(0xFFCE1126), Color(0xFFF8FAFC))
        "pl" -> listOf(Color(0xFFF8FAFC), Color(0xFFDC143C))
        "es" -> listOf(Color(0xFFAA151B), Color(0xFFF1BF00), Color(0xFFAA151B))
        "hi" -> listOf(Color(0xFFFF9933), Color(0xFFF8FAFC), Color(0xFF138808))
        "fa" -> listOf(Color(0xFF239F40), Color(0xFFF8FAFC), Color(0xFFDA0000))
        "sr" -> listOf(Color(0xFFC6363C), Color(0xFF0C4076), Color(0xFFF8FAFC))
        "hr" -> listOf(Color(0xFFFF0000), Color(0xFFF8FAFC), Color(0xFF171796))
        "sl" -> listOf(Color(0xFFF8FAFC), Color(0xFF005DA4), Color(0xFFED1C24))
        "sk" -> listOf(Color(0xFFF8FAFC), Color(0xFF0B4EA2), Color(0xFFEE1C25))
        "be" -> listOf(Color(0xFFC8313E), Color(0xFFC8313E), Color(0xFF4AA657))
        "tg" -> listOf(Color(0xFFCC0000), Color(0xFFF8FAFC), Color(0xFF006600))
        "th" -> listOf(Color(0xFFA51931), Color(0xFFF4F5F8), Color(0xFF2D2A4A), Color(0xFFF4F5F8), Color(0xFFA51931))
        "si", "ca" -> listOf(Color(0xFFFCDD09), Color(0xFFDA121A), Color(0xFFFCDD09))
        else -> null
    }
    val verticalStripes: List<Color>? = when (code) {
        "fr" -> listOf(Color(0xFF0055A4), Color(0xFFF8FAFC), Color(0xFFEF4135))
        "it" -> listOf(Color(0xFF009246), Color(0xFFF8FAFC), Color(0xFFCE2B37))
        "ro" -> listOf(Color(0xFF002B7F), Color(0xFFFCD116), Color(0xFFCE1126))
        "ga" -> listOf(Color(0xFF169B62), Color(0xFFF8FAFC), Color(0xFFFF883E))
        "pt" -> listOf(Color(0xFF009B3A), Color(0xFFFEDF00), Color(0xFF002776))
        else -> null
    }
    val shape = RoundedCornerShape(4.dp)

    if (stripes != null || verticalStripes != null || code in setOf("en", "tr", "kk", "ja", "zh", "ko", "ar", "sv", "fi", "da", "no", "el", "he")) {
        Canvas(
            modifier = modifier
                .size(width = width, height = height)
                .clip(shape)
                .border(0.6.dp, Color.White.copy(alpha = 0.25f), shape)
        ) {
            val w = size.width
            val h = size.height
            when {
                stripes != null -> {
                    val sh = h / stripes.size
                    stripes.forEachIndexed { idx, c ->
                        drawRect(c, Offset(0f, idx * sh), Size(w, sh + 0.5f))
                    }
                }
                verticalStripes != null -> {
                    val sw = w / verticalStripes.size
                    verticalStripes.forEachIndexed { idx, c ->
                        drawRect(c, Offset(idx * sw, 0f), Size(sw + 0.5f, h))
                    }
                }
                code == "en" -> {
                    drawRect(Color(0xFF012169), Offset.Zero, size)
                    drawRect(Color(0xFFF8FAFC), Offset(0f, h * 0.36f), Size(w, h * 0.28f))
                    drawRect(Color(0xFFF8FAFC), Offset(w * 0.38f, 0f), Size(w * 0.24f, h))
                    drawRect(Color(0xFFC8102E), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
                    drawRect(Color(0xFFC8102E), Offset(w * 0.43f, 0f), Size(w * 0.14f, h))
                }
                code == "tr" -> {
                    drawRect(Color(0xFFE30A17), Offset.Zero, size)
                    drawCircle(Color.White, radius = h * 0.27f, center = Offset(w * 0.40f, h * 0.50f))
                    drawCircle(Color(0xFFE30A17), radius = h * 0.21f, center = Offset(w * 0.46f, h * 0.50f))
                    drawCircle(Color.White, radius = h * 0.09f, center = Offset(w * 0.67f, h * 0.50f))
                }
                code == "kk" -> {
                    drawRect(Color(0xFF00AFCA), Offset.Zero, size)
                    drawCircle(Color(0xFFFEC50C), radius = h * 0.22f, center = Offset(w * 0.50f, h * 0.48f))
                    drawRect(Color(0xFFFEC50C), Offset(w * 0.08f, h * 0.10f), Size(w * 0.08f, h * 0.80f))
                }
                code == "ja" -> {
                    drawRect(Color(0xFFF8FAFC), Offset.Zero, size)
                    drawCircle(Color(0xFFBC002D), radius = h * 0.30f, center = Offset(w * 0.50f, h * 0.50f))
                }
                code == "zh" -> {
                    drawRect(Color(0xFFDE2910), Offset.Zero, size)
                    drawCircle(Color(0xFFFFDE00), radius = h * 0.18f, center = Offset(w * 0.25f, h * 0.34f))
                    drawCircle(Color(0xFFFFDE00), radius = h * 0.06f, center = Offset(w * 0.44f, h * 0.22f))
                    drawCircle(Color(0xFFFFDE00), radius = h * 0.06f, center = Offset(w * 0.48f, h * 0.40f))
                }
                code == "ko" -> {
                    drawRect(Color(0xFFF8FAFC), Offset.Zero, size)
                    drawArc(Color(0xFFCD2E3A), 180f, 180f, true, Offset(w * 0.34f, h * 0.26f), Size(w * 0.32f, h * 0.48f))
                    drawArc(Color(0xFF0047A0), 0f, 180f, true, Offset(w * 0.34f, h * 0.26f), Size(w * 0.32f, h * 0.48f))
                }
                code == "ar" -> {
                    drawRect(Color(0xFF006C35), Offset.Zero, size)
                    drawRect(Color.White.copy(alpha = 0.88f), Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.12f))
                    drawRect(Color.White.copy(alpha = 0.65f), Offset(w * 0.30f, h * 0.64f), Size(w * 0.40f, h * 0.08f))
                }
                code == "sv" -> {
                    drawRect(Color(0xFF006AA7), Offset.Zero, size)
                    drawRect(Color(0xFFFECC00), Offset(0f, h * 0.40f), Size(w, h * 0.20f))
                    drawRect(Color(0xFFFECC00), Offset(w * 0.28f, 0f), Size(w * 0.16f, h))
                }
                code == "fi" -> {
                    drawRect(Color(0xFFF8FAFC), Offset.Zero, size)
                    drawRect(Color(0xFF003580), Offset(0f, h * 0.38f), Size(w, h * 0.24f))
                    drawRect(Color(0xFF003580), Offset(w * 0.28f, 0f), Size(w * 0.16f, h))
                }
                code == "da" -> {
                    drawRect(Color(0xFFC60C30), Offset.Zero, size)
                    drawRect(Color(0xFFF8FAFC), Offset(0f, h * 0.40f), Size(w, h * 0.20f))
                    drawRect(Color(0xFFF8FAFC), Offset(w * 0.28f, 0f), Size(w * 0.14f, h))
                }
                code == "no" -> {
                    drawRect(Color(0xFFBA0C2F), Offset.Zero, size)
                    drawRect(Color(0xFFF8FAFC), Offset(0f, h * 0.35f), Size(w, h * 0.30f))
                    drawRect(Color(0xFFF8FAFC), Offset(w * 0.25f, 0f), Size(w * 0.20f, h))
                    drawRect(Color(0xFF00205B), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
                    drawRect(Color(0xFF00205B), Offset(w * 0.30f, 0f), Size(w * 0.10f, h))
                }
                code == "el" -> {
                    for (i in 0 until 5) {
                        drawRect(if (i % 2 == 0) Color(0xFF0D5EAF) else Color.White, Offset(0f, i * h / 5f), Size(w, h / 5f + 0.5f))
                    }
                    drawRect(Color(0xFF0D5EAF), Offset.Zero, Size(w * 0.42f, h * 0.60f))
                    drawRect(Color.White, Offset(w * 0.17f, 0f), Size(w * 0.08f, h * 0.60f))
                    drawRect(Color.White, Offset(0f, h * 0.25f), Size(w * 0.42f, h * 0.10f))
                }
                code == "he" -> {
                    drawRect(Color(0xFFF8FAFC), Offset.Zero, size)
                    drawRect(Color(0xFF0038B8), Offset(0f, h * 0.16f), Size(w, h * 0.14f))
                    drawRect(Color(0xFF0038B8), Offset(0f, h * 0.70f), Size(w, h * 0.14f))
                    drawCircle(Color(0xFF0038B8), radius = h * 0.14f, center = Offset(w * 0.50f, h * 0.50f))
                }
            }
        }
    } else {
        val palette = listOf(
            Color(0xFF2563EB), Color(0xFF7C3AED), Color(0xFF0EA5E9),
            Color(0xFF0D9488), Color(0xFF4F46E5), Color(0xFF0284C7)
        )
        val bg = palette[abs(code.hashCode()) % palette.size]
        Box(
            modifier = modifier
                .size(width = width, height = height)
                .clip(shape)
                .background(bg)
                .border(0.6.dp, Color.White.copy(alpha = 0.25f), shape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.badgeCode.take(2),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}
