package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookmarkEntity
import com.example.data.model.CurrencyRatesInfo
import com.example.data.model.WeatherInfo
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray

sealed interface SmartInstantAnswer {
    data class Calculator(
        val expression: String,
        val formattedResult: String
    ) : SmartInstantAnswer

    data class Weather(
        val info: WeatherInfo
    ) : SmartInstantAnswer

    data class Translator(
        val phrase: String,
        val targetHint: String
    ) : SmartInstantAnswer

    data class Currency(
        val amount: Double,
        val fromCode: String,
        val toCode: String,
        val convertedAmount: Double,
        val secondaryLine: String
    ) : SmartInstantAnswer
}

object SmartSearchEngine {
    private val curatedSuggestions = listOf(
        "новости технологий и ИИ",
        "погода сегодня",
        "курс доллара и евро",
        "перевести текст на английский",
        "космос и астрономия фото",
        "википедия",
        "ютуб",
        "github",
        "научные открытия 2026",
        "лучшие фильмы и сериалы",
        "рецепты быстрого ужина",
        "география и страны мира",
        "weather forecast today",
        "translate english to russian",
        "currency converter eur usd",
        "nasa image of the day"
    )

    private val currencyAliases = mapOf(
        "usd" to "USD", "$" to "USD", "доллар" to "USD", "доллара" to "USD", "долларов" to "USD", "dollar" to "USD", "dollars" to "USD",
        "eur" to "EUR", "€" to "EUR", "евро" to "EUR", "euro" to "EUR",
        "rub" to "RUB", "₽" to "RUB", "руб" to "RUB", "рубл" to "RUB", "рубль" to "RUB", "рубля" to "RUB", "рублей" to "RUB", "ruble" to "RUB",
        "kzt" to "KZT", "₸" to "KZT", "тенге" to "KZT", "tenge" to "KZT",
        "try" to "TRY", "₺" to "TRY", "лир" to "TRY", "лира" to "TRY", "лиры" to "TRY", "lira" to "TRY",
        "cny" to "CNY", "¥" to "CNY", "юан" to "CNY", "юань" to "CNY", "юаня" to "CNY", "yuan" to "CNY",
        "uzs" to "UZS", "сум" to "UZS", "сумов" to "UZS",
        "jpy" to "JPY", "йен" to "JPY", "иен" to "JPY", "yen" to "JPY",
        "gbp" to "GBP", "£" to "GBP", "фунт" to "GBP", "фунта" to "GBP", "фунтов" to "GBP", "pound" to "GBP",
        "btc" to "BTC", "биткоин" to "BTC", "bitcoin" to "BTC",
        "ton" to "TON", "тон" to "TON"
    )

    private val calcPattern = Regex("""^[0-9\s.,+\-*/×÷()^%]+$""")
    private val percentOfPattern = Regex("""^\s*([0-9]+(?:[.,][0-9]+)?)\s*%\s*(?:от|of)\s*([0-9]+(?:[.,][0-9]+)?)\s*$""", RegexOption.IGNORE_CASE)
    private val currencyConvertPattern = Regex(
        """^\s*([0-9]+(?:[.,][0-9]+)?)\s*([a-zа-яё$€₽₸₺¥£]+)\s*(?:в|to|in|->|=)\s*([a-zа-яё$€₽₸₺¥£]+)\s*$""",
        RegexOption.IGNORE_CASE
    )
    private val singleCurrencyPattern = Regex(
        """^\s*(?:([0-9]+(?:[.,][0-9]+)?)\s*)?([a-zа-яё$€₽₸₺¥£]+)\s*$""",
        RegexOption.IGNORE_CASE
    )

    fun evaluateInstantAnswer(
        rawQuery: String,
        weatherInfo: WeatherInfo,
        currencyRatesInfo: CurrencyRatesInfo
    ): SmartInstantAnswer? {
        val q = rawQuery.trim()
        if (q.length < 2) return null
        val lower = q.lowercase()

        // 1. Translator trigger
        val translatePrefixes = listOf("переведи ", "перевод ", "перевести ", "translate ")
        for (prefix in translatePrefixes) {
            if (lower.startsWith(prefix)) {
                val phrase = q.substring(prefix.length).trim()
                if (phrase.isNotEmpty()) {
                    val looksLatin = phrase.any { it in 'a'..'z' || it in 'A'..'Z' } &&
                        phrase.none { it in 'а'..'я' || it in 'А'..'Я' }
                    val targetHint = if (looksLatin) "Английский -> Русский" else "Русский -> Английский"
                    return SmartInstantAnswer.Translator(phrase = phrase, targetHint = targetHint)
                }
            }
        }

        // 2. Weather trigger
        if (
            lower.contains("погод") ||
            lower.contains("прогноз") ||
            lower.contains("температур") ||
            lower.contains("weather") ||
            lower.contains("wetter")
        ) {
            return SmartInstantAnswer.Weather(info = weatherInfo)
        }

        // 3. Currency trigger
        parseCurrencyQuery(q, currencyRatesInfo)?.let { return it }

        // 4. Calculator trigger ("15% от 200" or math expression with operator)
        percentOfPattern.matchEntire(q)?.let { match ->
            val pct = match.groupValues[1].replace(',', '.').toDoubleOrNull()
            val base = match.groupValues[2].replace(',', '.').toDoubleOrNull()
            if (pct != null && base != null) {
                val result = (pct / 100.0) * base
                return SmartInstantAnswer.Calculator(
                    expression = "${match.groupValues[1]}% от ${match.groupValues[2]}",
                    formattedResult = formatSmartNumber(result)
                )
            }
        }

        if (
            !q.contains("://") &&
            calcPattern.matches(q) &&
            q.any { it.isDigit() } &&
            q.any { it in "+-*/×÷^%" }
        ) {
            val normalized = q
                .replace('×', '*')
                .replace('÷', '/')
                .replace(',', '.')
                .replace(" ", "")
            val evaluated = safeEvalExpression(normalized)
            if (evaluated != null && evaluated.isFinite()) {
                return SmartInstantAnswer.Calculator(
                    expression = q,
                    formattedResult = formatSmartNumber(evaluated)
                )
            }
        }

        return null
    }

    private fun parseCurrencyQuery(
        query: String,
        ratesInfo: CurrencyRatesInfo
    ): SmartInstantAnswer.Currency? {
        val rates = ratesInfo.rates
        if (rates.isEmpty()) return null

        currencyConvertPattern.matchEntire(query)?.let { match ->
            val amount = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
            val from = resolveCurrencyCode(match.groupValues[2]) ?: return null
            val to = resolveCurrencyCode(match.groupValues[3]) ?: return null
            val result = convertCurrency(amount, from, to, rates) ?: return null
            val altCode = if (to != "EUR" && from != "EUR") "EUR" else "USD"
            val alt = convertCurrency(amount, from, altCode, rates)
            val secondary = if (alt != null && altCode != from && altCode != to) {
                "${formatCurrency(amount)} $from ≈ ${formatCurrency(alt)} $altCode"
            } else {
                ratesInfo.statusLabel
            }
            return SmartInstantAnswer.Currency(amount, from, to, result, secondary)
        }

        val lower = query.lowercase()
        val hasCurrencyKeyword = lower.contains("курс") || lower.contains("валют") || lower.contains("currency")
        if (hasCurrencyKeyword) {
            val foundCode = currencyAliases.entries
                .firstOrNull { lower.contains(it.key) }?.value ?: "USD"
            val target = if (foundCode == "RUB") "EUR" else "RUB"
            val amount = Regex("""([0-9]+(?:[.,][0-9]+)?)""").find(query)?.groupValues?.get(1)
                ?.replace(',', '.')?.toDoubleOrNull() ?: 1.0
            val converted = convertCurrency(amount, foundCode, target, rates) ?: return null
            val eurRef = if (foundCode != "EUR" && target != "EUR") {
                convertCurrency(1.0, "EUR", "RUB", rates)?.let { "1 EUR = ${formatCurrency(it)} RUB" }
            } else {
                convertCurrency(1.0, "USD", "EUR", rates)?.let { "1 USD = ${formatCurrency(it)} EUR" }
            } ?: ratesInfo.statusLabel
            return SmartInstantAnswer.Currency(amount, foundCode, target, converted, eurRef)
        }

        singleCurrencyPattern.matchEntire(query)?.let { match ->
            val rawAmount = match.groupValues[1]
            val codeToken = match.groupValues[2]
            val from = resolveCurrencyCode(codeToken) ?: return null
            if (rawAmount.isEmpty() && codeToken.length < 3 && codeToken.none { it in "$€₽₸₺¥£" }) {
                return null
            }
            val amount = rawAmount.replace(',', '.').toDoubleOrNull() ?: 1.0
            val to = if (from == "RUB") "USD" else "RUB"
            val converted = convertCurrency(amount, from, to, rates) ?: return null
            val altCode = if (from != "EUR" && to != "EUR") "EUR" else "USD"
            val alt = convertCurrency(amount, from, altCode, rates)
            val secondary = if (alt != null && altCode != from && altCode != to) {
                "${formatCurrency(amount)} $from ≈ ${formatCurrency(alt)} $altCode"
            } else {
                ratesInfo.statusLabel
            }
            return SmartInstantAnswer.Currency(amount, from, to, converted, secondary)
        }

        return null
    }

    private fun resolveCurrencyCode(token: String): String? {
        val clean = token.trim().lowercase()
        return currencyAliases[clean]
            ?: currencyAliases.entries.firstOrNull { clean.length >= 3 && clean.startsWith(it.key) }?.value
    }

    private fun convertCurrency(
        amount: Double,
        from: String,
        to: String,
        rates: Map<String, Double>
    ): Double? {
        val fromRate = rates[from] ?: return null
        val toRate = rates[to] ?: return null
        if (fromRate <= 0.0) return null
        return (amount / fromRate) * toRate
    }

    fun formatCurrency(value: Double): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ' ' }
        val pattern = when {
            value == 0.0 -> "0"
            abs(value) < 0.01 -> "#,##0.######"
            abs(value) < 10.0 -> "#,##0.###"
            else -> "#,##0.##"
        }
        return DecimalFormat(pattern, symbols).format(value)
    }

    private fun formatSmartNumber(value: Double): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply { groupingSeparator = ' ' }
        return if (abs(value - floor(value)) < 1e-9 && abs(value) < 1e14) {
            DecimalFormat("#,##0", symbols).format(value.toLong())
        } else {
            DecimalFormat("#,##0.######", symbols).format(value)
        }
    }

    /**
     * Recursive-descent arithmetic parser supporting +, -, *, /, %, ^, parentheses, unary +/-.
     */
    private fun safeEvalExpression(input: String): Double? {
        return runCatching {
            val parser = object {
                var pos = -1
                var ch = 0

                fun nextChar() {
                    pos++
                    ch = if (pos < input.length) input[pos].code else -1
                }

                fun eat(charToEat: Int): Boolean {
                    while (ch == ' '.code) nextChar()
                    if (ch == charToEat) {
                        nextChar()
                        return true
                    }
                    return false
                }

                fun parse(): Double {
                    nextChar()
                    val value = parseExpression()
                    if (pos < input.length) error("Unexpected char")
                    return value
                }

                fun parseExpression(): Double {
                    var x = parseTerm()
                    while (true) {
                        x = when {
                            eat('+'.code) -> x + parseTerm()
                            eat('-'.code) -> x - parseTerm()
                            else -> return x
                        }
                    }
                }

                fun parseTerm(): Double {
                    var x = parseFactor()
                    while (true) {
                        x = when {
                            eat('*'.code) -> x * parseFactor()
                            eat('/'.code) -> {
                                val d = parseFactor()
                                if (d == 0.0) error("Division by zero")
                                x / d
                            }
                            eat('%'.code) -> x % parseFactor()
                            else -> return x
                        }
                    }
                }

                fun parseFactor(): Double {
                    if (eat('+'.code)) return parseFactor()
                    if (eat('-'.code)) return -parseFactor()
                    var x: Double
                    val startPos = pos
                    if (eat('('.code)) {
                        x = parseExpression()
                        if (!eat(')'.code)) error("Missing closing parenthesis")
                    } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                        while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                        x = input.substring(startPos, pos).toDouble()
                    } else {
                        error("Unexpected token")
                    }
                    if (eat('^'.code)) x = x.pow(parseFactor())
                    return x
                }
            }
            parser.parse()
        }.getOrNull()
    }

    fun localSuggestions(query: String, history: List<String>): List<String> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return curatedSuggestions.take(4)
        val historySet = history.map { it.lowercase() }.toSet()
        return curatedSuggestions
            .filter { it.lowercase().contains(q) && it.lowercase() != q && it.lowercase() !in historySet }
            .take(4)
    }

    suspend fun fetchLiveSuggestions(query: String): List<String> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2 || clean.contains("://") || calcPattern.matches(clean)) {
            return@withContext emptyList()
        }
        runCatching {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val conn = (URL("https://duckduckgo.com/ac/?q=$encoded&type=list").openConnection() as HttpURLConnection).apply {
                connectTimeout = 2600
                readTimeout = 2600
                setRequestProperty("User-Agent", "ORETMBrowser/3.3")
            }
            try {
                if (conn.responseCode !in 200..299) return@withContext emptyList()
                val raw = conn.inputStream.bufferedReader().use { it.readText() }
                val root = JSONArray(raw)
                val items = root.optJSONArray(1) ?: return@withContext emptyList()
                buildList {
                    for (i in 0 until minOf(items.length(), 6)) {
                        val s = items.optString(i).trim()
                        if (s.isNotEmpty() && !s.equals(clean, ignoreCase = true)) {
                            add(s)
                        }
                    }
                }
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(emptyList())
    }
}

@Composable
fun SmartSearchSuggestionsPanel(
    query: String,
    isIncognito: Boolean,
    searchHistory: List<String>,
    bookmarks: List<BookmarkEntity>,
    weatherInfo: WeatherInfo,
    currencyRatesInfo: CurrencyRatesInfo,
    onSelectQuery: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onRemoveHistoryItem: (String) -> Unit,
    onClearHistory: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenTranslator: () -> Unit,
    onOpenCurrency: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    val clipboardManager = LocalClipboardManager.current
    val trimmed = query.trim()

    val instantAnswer = remember(trimmed, weatherInfo, currencyRatesInfo) {
        SmartSearchEngine.evaluateInstantAnswer(trimmed, weatherInfo, currencyRatesInfo)
    }

    val matchingBookmarks = remember(trimmed, bookmarks) {
        if (trimmed.isEmpty()) emptyList()
        else {
            val q = trimmed.lowercase()
            bookmarks.filter {
                it.title.lowercase().contains(q) || it.url.lowercase().contains(q)
            }.take(3)
        }
    }

    val filteredHistory = remember(searchHistory, trimmed, isIncognito) {
        if (isIncognito) emptyList()
        else {
            val q = trimmed.lowercase()
            if (q.isEmpty()) searchHistory.take(4)
            else searchHistory.filter {
                it.lowercase().contains(q) && !it.equals(q, ignoreCase = true)
            }.take(4)
        }
    }

    val localSuggestions = remember(trimmed, searchHistory) {
        SmartSearchEngine.localSuggestions(trimmed, searchHistory)
    }

    var remoteSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(trimmed) {
        if (trimmed.length < 2 || isIncognito) {
            remoteSuggestions = emptyList()
            return@LaunchedEffect
        }
        delay(220L)
        remoteSuggestions = SmartSearchEngine.fetchLiveSuggestions(trimmed)
    }

    val combinedSuggestions = remember(trimmed, remoteSuggestions, localSuggestions, filteredHistory) {
        if (trimmed.isEmpty()) {
            if (filteredHistory.isEmpty()) localSuggestions.take(4) else emptyList()
        } else {
            val historyLower = filteredHistory.map { it.lowercase() }.toSet()
            val merged = (remoteSuggestions + localSuggestions)
                .distinctBy { it.lowercase() }
                .filter { it.lowercase() != trimmed.lowercase() && it.lowercase() !in historyLower }
            merged.take(5)
        }
    }

    val hasAnyContent = instantAnswer != null ||
        matchingBookmarks.isNotEmpty() ||
        filteredHistory.isNotEmpty() ||
        combinedSuggestions.isNotEmpty()

    if (!hasAnyContent) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("address_bar_history_dropdown"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        border = BorderStroke(1.dp, ext.glassBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            // Instant Answer Card (Calculator / Weather / Currency / Translator)
            when (val answer = instantAnswer) {
                is SmartInstantAnswer.Calculator -> {
                    InstantAnswerCard(
                        badgeColor = Color(0xFF8B5CF6),
                        tag = "smart_answer_calculator",
                        title = "= ${answer.formattedResult}",
                        subtitle = answer.expression,
                        actionLabel = "Копировать",
                        icon = { OretmMenuIcons.CalculatorIcon(size = 19.dp, tint = Color.White) },
                        onCardClick = {
                            clipboardManager.setText(AnnotatedString(answer.formattedResult))
                            onShowMessage("Скопировано: ${answer.formattedResult}")
                        },
                        onActionClick = onOpenCalculator
                    )
                }

                is SmartInstantAnswer.Weather -> {
                    val tempText = answer.info.temperatureC?.let { "$it${answer.info.unitSymbol}" } ?: "—"
                    val extra = buildString {
                        append(answer.info.conditionLabel)
                        answer.info.windKmh?.let { append(" • $it км/ч") }
                    }
                    InstantAnswerCard(
                        badgeColor = Color(0xFF0EA5E9),
                        tag = "smart_answer_weather",
                        title = "${answer.info.city}: $tempText",
                        subtitle = extra,
                        actionLabel = "Поиск",
                        icon = { OretmMenuIcons.WeatherSun(size = 19.dp, tint = Color.White) },
                        onCardClick = { onSelectQuery("погода ${answer.info.city}") },
                        onActionClick = { onSelectQuery("погода ${answer.info.city}") }
                    )
                }

                is SmartInstantAnswer.Currency -> {
                    val headline = "${SmartSearchEngine.formatCurrency(answer.amount)} ${answer.fromCode} = ${SmartSearchEngine.formatCurrency(answer.convertedAmount)} ${answer.toCode}"
                    InstantAnswerCard(
                        badgeColor = Color(0xFF10B981),
                        tag = "smart_answer_currency",
                        title = headline,
                        subtitle = answer.secondaryLine,
                        actionLabel = "Конвертер",
                        icon = { OretmMenuIcons.CurrencyIcon(size = 19.dp, tint = Color.White) },
                        onCardClick = onOpenCurrency,
                        onActionClick = onOpenCurrency
                    )
                }

                is SmartInstantAnswer.Translator -> {
                    InstantAnswerCard(
                        badgeColor = Color(0xFF6366F1),
                        tag = "smart_answer_translator",
                        title = "Перевести: «${answer.phrase}»",
                        subtitle = answer.targetHint,
                        actionLabel = "Открыть",
                        icon = { OretmMenuIcons.TranslateIcon(size = 19.dp, tint = Color.White) },
                        onCardClick = onOpenTranslator,
                        onActionClick = onOpenTranslator
                    )
                }

                null -> Unit
            }

            // Matching Bookmarks
            if (matchingBookmarks.isNotEmpty()) {
                SectionMiniHeader(
                    label = "Закладки",
                    trailingLabel = null,
                    onTrailingClick = null
                )
                matchingBookmarks.forEachIndexed { idx, bm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onOpenUrl(bm.url) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("smart_bookmark_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            OretmIcons.Bookmark(size = 15.dp, filled = true, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bm.title,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = bm.url.removePrefix("https://").removePrefix("http://"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Live & Smart Autocomplete Suggestions
            if (combinedSuggestions.isNotEmpty()) {
                if (instantAnswer != null || matchingBookmarks.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                        thickness = 0.6.dp,
                        color = ext.border.copy(alpha = 0.35f)
                    )
                }
                SectionMiniHeader(
                    label = if (trimmed.isEmpty()) "Популярные запросы" else "Умные подсказки",
                    trailingLabel = null,
                    onTrailingClick = null
                )
                combinedSuggestions.forEachIndexed { idx, suggestion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onSelectQuery(suggestion) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("smart_suggestion_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            OretmIcons.Search(size = 14.dp, tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Search History (preserving existing testTags)
            if (filteredHistory.isNotEmpty()) {
                if (instantAnswer != null || matchingBookmarks.isNotEmpty() || combinedSuggestions.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                        thickness = 0.6.dp,
                        color = ext.border.copy(alpha = 0.35f)
                    )
                }
                SectionMiniHeader(
                    label = "История поиска",
                    trailingLabel = "Очистить",
                    trailingTestTag = "address_history_clear_all",
                    onTrailingClick = onClearHistory
                )
                filteredHistory.forEachIndexed { idx, queryItem ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { onSelectQuery(queryItem) }
                            .padding(start = 14.dp, end = 4.dp)
                            .testTag("address_history_item_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OretmIcons.History(
                            size = 15.dp,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = queryItem,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onRemoveHistoryItem(queryItem) },
                            modifier = Modifier.testTag("address_history_delete_$idx")
                        ) {
                            OretmIcons.Close(size = 14.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionMiniHeader(
    label: String,
    trailingLabel: String?,
    trailingTestTag: String? = null,
    onTrailingClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 8.dp, top = 4.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
        if (trailingLabel != null && onTrailingClick != null) {
            Text(
                text = trailingLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onTrailingClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .then(if (trailingTestTag != null) Modifier.testTag(trailingTestTag) else Modifier)
            )
        }
    }
}

@Composable
private fun InstantAnswerCard(
    badgeColor: Color,
    tag: String,
    title: String,
    subtitle: String,
    actionLabel: String,
    icon: @Composable () -> Unit,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCardClick)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        color = badgeColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .heightIn(min = 36.dp)
                    .clickable(onClick = onActionClick),
                shape = RoundedCornerShape(12.dp),
                color = badgeColor.copy(alpha = 0.18f)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
