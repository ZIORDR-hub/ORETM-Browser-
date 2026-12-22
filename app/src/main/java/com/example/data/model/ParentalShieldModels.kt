package com.example.data.model

import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class AgeFilterGroup(
    val displayName: String,
    val shortLabel: String,
    val description: String,
    val safeSearchKp: String,
    val blocksAdultNsfw: Boolean,
    val blocksViolenceAndShock: Boolean,
    val blocksSocialNetworks: Boolean,
    val suggestsWhitelistOnly: Boolean
) {
    AGE_0_5(
        displayName = "0–5 лет",
        shortLabel = "0–5",
        description = "Максимальная блокировка: только безопасный детский режим, скрыты соцсети, пугающий контент и неизвестные сайты.",
        safeSearchKp = "1",
        blocksAdultNsfw = true,
        blocksViolenceAndShock = true,
        blocksSocialNetworks = true,
        suggestsWhitelistOnly = true
    ),
    AGE_5_10(
        displayName = "5–10 лет",
        shortLabel = "5–10",
        description = "Строгий детский фильтр: блокировка 18+, насилия, хоррора и азартных игр.",
        safeSearchKp = "1",
        blocksAdultNsfw = true,
        blocksViolenceAndShock = true,
        blocksSocialNetworks = false,
        suggestsWhitelistOnly = true
    ),
    AGE_10_15(
        displayName = "10–15 лет",
        shortLabel = "10–15",
        description = "Подростковый фильтр: блокировка 18+ NSFW, шок-контента и азартных сайтов.",
        safeSearchKp = "1",
        blocksAdultNsfw = true,
        blocksViolenceAndShock = true,
        blocksSocialNetworks = false,
        suggestsWhitelistOnly = false
    ),
    AGE_15_18_PLUS(
        displayName = "15–18+",
        shortLabel = "15–18+",
        description = "Базовый SafeSearch: блокировка откровенного 18+ NSFW и жёсткого насилия. Обычные новости и игры доступны.",
        safeSearchKp = "1",
        blocksAdultNsfw = true,
        blocksViolenceAndShock = false,
        blocksSocialNetworks = false,
        suggestsWhitelistOnly = false
    ),
    AGE_20_PLUS(
        displayName = "20+ (Без ограничений)",
        shortLabel = "20+",
        description = "Все возрастные фильтры контента и SafeSearch полностью отключены.",
        safeSearchKp = "-2",
        blocksAdultNsfw = false,
        blocksViolenceAndShock = false,
        blocksSocialNetworks = false,
        suggestsWhitelistOnly = false
    )
}

enum class ScreenTimeLimitOption(
    val minutes: Int,
    val displayName: String
) {
    MIN_30(30, "30 мин"),
    HOUR_1(60, "1 час"),
    HOUR_2(120, "2 часа"),
    UNLIMITED(0, "Без лимита");

    companion object {
        fun fromMinutes(minutes: Int): ScreenTimeLimitOption =
            entries.firstOrNull { it.minutes == minutes } ?: UNLIMITED
    }
}

data class ThreatLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestampMs: Long = System.currentTimeMillis(),
    val domain: String,
    val category: String,
    val reason: String
) {
    fun formattedTime(): String {
        val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return fmt.format(Date(timestampMs))
    }
}

data class PendingDangerousDownload(
    val url: String,
    val fileName: String,
    val mimeType: String,
    val contentLength: Long,
    val userAgent: String,
    val contentDisposition: String
)

enum class OretmAiEasterEggType(
    val triggerText: String,
    val badgeLabel: String,
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val backgroundHex: Long
) {
    GREECE(
        triggerText = "f@ck_off_greece!",
        badgeLabel = "СЕКРЕТ ORETM AI • CUBE STORM",
        title = "РЕЖИМ «АНТИ-ЭЛЛАДА» АКТИВИРОВАН",
        subtitle = "3D-кубы срываются с Олимпа. Все античные колонки переведены в режим турбо-глитча!",
        accentHex = 0xFF38BDF8,
        backgroundHex = 0xFF041326
    ),
    TURKEY(
        triggerText = "turkey_forever!",
        badgeLabel = "СЕКРЕТ ORETM AI • BOSPHORUS FIREWORKS",
        title = "СЛАВА БОСФОРУ И СТАМБУЛУ!",
        subtitle = "Запущен праздничный салют над проливом. Чай готов, лукум загружается на скорости света!",
        accentHex = 0xFFEF4444,
        backgroundHex = 0xFF1F060A
    ),
    CHINA(
        triggerText = "China_is_number_one!",
        badgeLabel = "СЕКРЕТ ORETM AI • GOLDEN DRAGON",
        title = "НЕОНОВЫЙ САЛЮТ ПОДНЕБЕСНОЙ",
        subtitle = "Фейерверки над Шанхаем освещают браузер. Пиковый приоритет протокола ORETM Turbo!",
        accentHex = 0xFFFACC15,
        backgroundHex = 0xFF210505
    ),
    ROOT(
        triggerText = "Got_Root?",
        badgeLabel = "ORETM KERNEL • UID=0(ROOT)",
        title = "ДОСТУП СУПЕРПОЛЬЗОВАТЕЛЯ ОТКРЫТ",
        subtitle = "root@oretm-browser:~# kernel_check --easter-egg OK. Секретный терминал готов к работе.",
        accentHex = 0xFF22C55E,
        backgroundHex = 0xFF020B05
    ),
    BROKEN(
        triggerText = "/broken",
        badgeLabel = "СИСТЕМНЫЙ СБОЙ • /BROKEN",
        title = "ЭКРАН ПОШЁЛ ТРЕЩИНАМИ",
        subtitle = "Шутка! Матрица браузера просто немного пошатнулась — ваши вкладки в полной безопасности.",
        accentHex = 0xFFF97316,
        backgroundHex = 0xFF130B08
    ),
    DEPNUT(
        triggerText = "/depnut",
        badgeLabel = "АКТИВИРОВАН ПРОТОКОЛ • /DEPNUT",
        title = "МЕГА-ГЛИТЧ И УДАРНАЯ ВОЛНА",
        subtitle = "Каноническая пасхалка из вселенной ORETM AI! Нажмите кнопку ниже, чтобы вернуть спокойный эфир.",
        accentHex = 0xFFA855F7,
        backgroundHex = 0xFF120520
    );

    companion object {
        fun detectFromQuery(raw: String): OretmAiEasterEggType? {
            val cleaned = raw.trim()
            if (cleaned.isEmpty()) return null
            return entries.firstOrNull { it.triggerText.equals(cleaned, ignoreCase = true) }
        }
    }
}

sealed interface PinGateRequest {
    val promptTitle: String
    val promptSubtitle: String

    data class ChangeAgeGroup(val target: AgeFilterGroup) : PinGateRequest {
        override val promptTitle = "Родительский PIN"
        override val promptSubtitle = "Введите 4-значный PIN для смены фильтра на «${target.displayName}»."
    }

    data object OpenIncognito : PinGateRequest {
        override val promptTitle = "Доступ к Инкогнито"
        override val promptSubtitle = "Режим Инкогнито защищён родительским PIN-кодом."
    }

    data object UnlockScreenTime : PinGateRequest {
        override val promptTitle = "Продлить экранное время"
        override val promptSubtitle = "Введите родительский PIN, чтобы сбросить сегодняшний таймер."
    }

    data object ManageParentalSettings : PinGateRequest {
        override val promptTitle = "Защита настроек"
        override val promptSubtitle = "Введите родительский PIN для изменения ограничений."
    }

    data object DisableParentalPin : PinGateRequest {
        override val promptTitle = "Отключение PIN-кода"
        override val promptSubtitle = "Подтвердите текущий PIN, чтобы снять блокировку."
    }

    data object SetupNewPin : PinGateRequest {
        override val promptTitle = "Установить мастер-PIN"
        override val promptSubtitle = "Придумайте 4-значный PIN для родительского контроля."
    }
}

object DomainListCodec {
    fun normalize(rawDomain: String): String =
        rawDomain.trim()
            .lowercase(Locale.ROOT)
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore(':')
            .trim()

    fun encode(domains: List<String>): String {
        val arr = JSONArray()
        domains.mapNotNull { normalize(it).takeIf { d -> d.contains('.') } }
            .distinct()
            .take(100)
            .forEach { arr.put(it) }
        return arr.toString()
    }

    fun decode(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                normalize(arr.optString(i)).takeIf { it.contains('.') }
            }.distinct()
        }.getOrDefault(emptyList())
    }
}
