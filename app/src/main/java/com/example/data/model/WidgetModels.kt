package com.example.data.model

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class SystemWidgetType(
    val titleRu: String,
    val subtitleRu: String,
    val badgeColorHex: Long
) {
    WEATHER("Погода", "Прогноз и температура региона", 0xFF0EA5E9),
    CURRENCY("Курсы валют", "EUR / USD / RUB / KZT / TRY / CNY", 0xFF10B981),
    CLOCK_CALENDAR("Часы и календарь", "Точное время, дата и день недели", 0xFF6366F1),
    QUICK_NOTES("Быстрые заметки", "Запись и хранение заметок на старте", 0xFFF59E0B),
    SHIELD_STATS("ORETM Shield", "Счётчик заблокированной рекламы", 0xFF22C55E),
    ORETM_AI("ORETM AI", "Быстрый запуск умного поиска", 0xFF8B5CF6),
    MEDIA_PLAYER("Быстрый плеер", "Локальный фокус-плеер и переключение треков", 0xFFEC4899),
    SYSTEM_MONITOR("Заряд и память", "Живой индикатор батареи и ОЗУ устройства", 0xFF14B8A6),
    VPN_STATUS("ORETM VPN", "Статус защищённого профиля и выбор сервера", 0xFF6366F1),
    SECURITY_SCANNER("Сканер защиты", "Быстрая проверка угроз, кэша и разрешений", 0xFF22C55E),
    STORAGE_FILES("Память и Файлы", "Быстрый доступ к Проводнику и хранилищу", 0xFF0EA5E9),
    TASK_TRACKER("Трекер задач", "Список дел с отметками прямо на старте", 0xFFF59E0B),
    CALCULATOR("Калькулятор", "Быстрые вычисления прямо в браузере", 0xFF8B5CF6),
    TIMER("Таймер", "Фокус-таймер и обратный отсчёт", 0xFFEF4444),
    CALENDAR("Календарь", "Текущий месяц, дата и личные события", 0xFF3B82F6),
    CALL_NOTES("Заметки вызовов", "Журнал контактов и заметок после звонка", 0xFF10B981)
}

enum class StartFeedTab(val title: String) {
    FOR_YOU("Для Вас (Всё)"),
    PERSONAL("Для Вас"),
    NEWS("Новости"),
    WIDGETS("Погода и Виджеты"),
    BILDLICH("Посты / Лента")
}

enum class CallNoteStatus(val labelRu: String, val accentHex: Long) {
    INCOMING("Входящий", 0xFF10B981),
    OUTGOING("Исходящий", 0xFF3B82F6),
    MISSED("Пропущенный", 0xFFEF4444)
}

@Immutable
data class CalendarEventItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dateLabel: String,
    val timeLabel: String = ""
)

@Immutable
data class CallNoteItem(
    val id: String = UUID.randomUUID().toString(),
    val contactName: String,
    val phoneOrTopic: String = "",
    val note: String,
    val status: CallNoteStatus = CallNoteStatus.INCOMING,
    val timestampMs: Long = System.currentTimeMillis()
)

object CalendarEventCodec {
    fun defaultEvents(): List<CalendarEventItem> = listOf(
        CalendarEventItem(id = "cal_1", title = "Встреча с командой ORETM", dateLabel = "Сегодня", timeLabel = "15:00"),
        CalendarEventItem(id = "cal_2", title = "Проверить обновления браузера", dateLabel = "Завтра", timeLabel = "10:30")
    )

    fun decode(rawJson: String): List<CalendarEventItem> {
        if (rawJson.isBlank()) return defaultEvents()
        return runCatching {
            val arr = JSONArray(rawJson)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val title = obj.optString("title").trim()
                if (title.isBlank()) return@mapNotNull null
                CalendarEventItem(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    title = title,
                    dateLabel = obj.optString("dateLabel").ifBlank { "Сегодня" },
                    timeLabel = obj.optString("timeLabel")
                )
            }
        }.getOrElse { defaultEvents() }
    }

    fun encode(items: List<CalendarEventItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("dateLabel", item.dateLabel)
                    put("timeLabel", item.timeLabel)
                }
            )
        }
        return arr.toString()
    }
}

object CallNoteCodec {
    fun defaultNotes(): List<CallNoteItem> = listOf(
        CallNoteItem(
            id = "call_1",
            contactName = "Алексей (Студия)",
            phoneOrTopic = "Обсуждение дизайна",
            note = "Согласовали тёмную тему и новый экран вкладок",
            status = CallNoteStatus.INCOMING
        ),
        CallNoteItem(
            id = "call_2",
            contactName = "Служба доставки",
            phoneOrTopic = "+49 3731 0000",
            note = "Перезвонить завтра утром после 09:00",
            status = CallNoteStatus.MISSED
        )
    )

    fun decode(rawJson: String): List<CallNoteItem> {
        if (rawJson.isBlank()) return defaultNotes()
        return runCatching {
            val arr = JSONArray(rawJson)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val name = obj.optString("contactName").trim()
                if (name.isBlank()) return@mapNotNull null
                val status = runCatching {
                    CallNoteStatus.valueOf(obj.optString("status"))
                }.getOrDefault(CallNoteStatus.INCOMING)
                CallNoteItem(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    contactName = name,
                    phoneOrTopic = obj.optString("phoneOrTopic"),
                    note = obj.optString("note"),
                    status = status,
                    timestampMs = obj.optLong("timestampMs", System.currentTimeMillis())
                )
            }
        }.getOrElse { defaultNotes() }
    }

    fun encode(items: List<CallNoteItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("contactName", item.contactName)
                    put("phoneOrTopic", item.phoneOrTopic)
                    put("note", item.note)
                    put("status", item.status.name)
                    put("timestampMs", item.timestampMs)
                }
            )
        }
        return arr.toString()
    }
}

object StringSetCodec {
    fun decode(rawJson: String): Set<String> {
        if (rawJson.isBlank()) return emptySet()
        return runCatching {
            val arr = JSONArray(rawJson)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }.toSet()
        }.getOrDefault(emptySet())
    }

    fun encode(items: Set<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }
}

@Immutable
data class DiscoverArticle(
    val id: String,
    val title: String,
    val summary: String,
    val url: String,
    val imageUrl: String,
    val sourceName: String,
    val publishedAgo: String,
    val topic: NewsTopic,
    val region: NewsWorldRegion = NewsWorldRegion.EUROPE,
    val publishedAtMillis: Long = 0L
)

fun defaultNewsChannels(): List<NewsTopic> = listOf(
    NewsTopic.TOP,
    NewsTopic.TECH,
    NewsTopic.WORLD,
    NewsTopic.SCIENCE,
    NewsTopic.GAMING,
    NewsTopic.AUTO,
    NewsTopic.SPORTS,
    NewsTopic.CINEMA,
    NewsTopic.ECONOMY,
    NewsTopic.LOCAL,
    NewsTopic.WEATHER,
    NewsTopic.HUMOR_POSTS,
    NewsTopic.PHOTO_COLLECTION
)

@Immutable
data class NewsFeedState(
    val selectedTopic: NewsTopic = NewsTopic.ALL,
    val selectedRegion: NewsWorldRegion = NewsWorldRegion.ALL,
    val activeChannels: List<NewsTopic> = defaultNewsChannels(),
    val articles: List<DiscoverArticle> = emptyList(),
    val isLoading: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val lastUpdatedLabel: String = "Сейчас"
)

@Immutable
data class MediaPlayerState(
    val trackTitle: String = "ORETM Focus Lo-Fi",
    val artistName: String = "ZIORDR Ambient Studio",
    val trackIndex: Int = 0,
    val totalTracks: Int = 4,
    val isPlaying: Boolean = false,
    val progressFraction: Float = 0.34f
)

@Immutable
data class SystemMonitorInfo(
    val batteryPercent: Int = 85,
    val isCharging: Boolean = false,
    val usedRamMb: Int = 2400,
    val totalRamMb: Int = 6144
)

@Immutable
data class CustomWidgetConfig(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val contentOrUrl: String,
    val accentColorHex: Long = 0xFF3B82F6
)

@Immutable
data class WidgetSlotConfig(
    val key: String,
    val isSystem: Boolean,
    val systemType: SystemWidgetType? = null,
    val customWidget: CustomWidgetConfig? = null,
    val enabled: Boolean = true
)

@Immutable
data class CurrencyRatesInfo(
    val baseCode: String = "EUR",
    val rates: Map<String, Double> = mapOf(
        "EUR" to 1.0,
        "USD" to 1.08,
        "RUB" to 105.4,
        "KZT" to 536.2,
        "TRY" to 37.8,
        "CNY" to 7.86,
        "UZS" to 13850.0,
        "JPY" to 165.4,
        "GBP" to 0.84,
        "BTC" to 0.0000108,
        "TON" to 0.175
    ),
    val statusLabel: String = "Обновлённый курс к 1 EUR",
    val isLoading: Boolean = false
)

object WidgetSlotCodec {
    fun defaultSlots(): List<WidgetSlotConfig> = listOf(
        WidgetSlotConfig("SYS_WEATHER", isSystem = true, systemType = SystemWidgetType.WEATHER, enabled = true),
        WidgetSlotConfig("SYS_CURRENCY", isSystem = true, systemType = SystemWidgetType.CURRENCY, enabled = true),
        WidgetSlotConfig("SYS_CLOCK_CALENDAR", isSystem = true, systemType = SystemWidgetType.CLOCK_CALENDAR, enabled = true),
        WidgetSlotConfig("SYS_MEDIA_PLAYER", isSystem = true, systemType = SystemWidgetType.MEDIA_PLAYER, enabled = true),
        WidgetSlotConfig("SYS_SYSTEM_MONITOR", isSystem = true, systemType = SystemWidgetType.SYSTEM_MONITOR, enabled = true),
        WidgetSlotConfig("SYS_QUICK_NOTES", isSystem = true, systemType = SystemWidgetType.QUICK_NOTES, enabled = true),
        WidgetSlotConfig("SYS_SHIELD_STATS", isSystem = true, systemType = SystemWidgetType.SHIELD_STATS, enabled = true),
        WidgetSlotConfig("SYS_ORETM_AI", isSystem = true, systemType = SystemWidgetType.ORETM_AI, enabled = true),
        WidgetSlotConfig("SYS_VPN_STATUS", isSystem = true, systemType = SystemWidgetType.VPN_STATUS, enabled = true),
        WidgetSlotConfig("SYS_SECURITY_SCANNER", isSystem = true, systemType = SystemWidgetType.SECURITY_SCANNER, enabled = true),
        WidgetSlotConfig("SYS_STORAGE_FILES", isSystem = true, systemType = SystemWidgetType.STORAGE_FILES, enabled = true),
        WidgetSlotConfig("SYS_TASK_TRACKER", isSystem = true, systemType = SystemWidgetType.TASK_TRACKER, enabled = true),
        WidgetSlotConfig("SYS_CALCULATOR", isSystem = true, systemType = SystemWidgetType.CALCULATOR, enabled = false),
        WidgetSlotConfig("SYS_TIMER", isSystem = true, systemType = SystemWidgetType.TIMER, enabled = false),
        WidgetSlotConfig("SYS_CALENDAR", isSystem = true, systemType = SystemWidgetType.CALENDAR, enabled = true),
        WidgetSlotConfig("SYS_CALL_NOTES", isSystem = true, systemType = SystemWidgetType.CALL_NOTES, enabled = true)
    )

    fun decode(rawJson: String, legacyShowWeather: Boolean = true): List<WidgetSlotConfig> {
        if (rawJson.isBlank()) {
            return defaultSlots().map {
                if (it.systemType == SystemWidgetType.WEATHER) it.copy(enabled = legacyShowWeather) else it
            }
        }
        return runCatching {
            val array = JSONArray(rawJson)
            val parsed = mutableListOf<WidgetSlotConfig>()
            val seenSystem = mutableSetOf<SystemWidgetType>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val key = obj.optString("key")
                val isSystem = obj.optBoolean("isSystem", true)
                val enabled = obj.optBoolean("enabled", true)
                if (isSystem) {
                    val typeName = obj.optString("systemType")
                    val type = runCatching { SystemWidgetType.valueOf(typeName) }.getOrNull() ?: continue
                    seenSystem.add(type)
                    parsed.add(WidgetSlotConfig(key = key.ifBlank { "SYS_${type.name}" }, isSystem = true, systemType = type, enabled = enabled))
                } else {
                    val id = obj.optString("customId").ifBlank { UUID.randomUUID().toString() }
                    val title = obj.optString("title").ifBlank { continue }
                    val content = obj.optString("contentOrUrl")
                    val colorHex = obj.optLong("colorHex", 0xFF3B82F6)
                    parsed.add(
                        WidgetSlotConfig(
                            key = key.ifBlank { "CUSTOM_$id" },
                            isSystem = false,
                            customWidget = CustomWidgetConfig(id = id, title = title, contentOrUrl = content, accentColorHex = colorHex),
                            enabled = enabled
                        )
                    )
                }
            }
            // Ensure any new system widget types are present
            SystemWidgetType.entries.forEach { sys ->
                if (sys !in seenSystem) {
                    parsed.add(WidgetSlotConfig("SYS_${sys.name}", isSystem = true, systemType = sys, enabled = true))
                }
            }
            if (parsed.isEmpty()) defaultSlots() else parsed
        }.getOrElse { defaultSlots() }
    }

    fun encode(slots: List<WidgetSlotConfig>): String {
        val array = JSONArray()
        slots.forEach { slot ->
            val obj = JSONObject()
            obj.put("key", slot.key)
            obj.put("isSystem", slot.isSystem)
            obj.put("enabled", slot.enabled)
            if (slot.isSystem && slot.systemType != null) {
                obj.put("systemType", slot.systemType.name)
            } else if (slot.customWidget != null) {
                obj.put("customId", slot.customWidget.id)
                obj.put("title", slot.customWidget.title)
                obj.put("contentOrUrl", slot.customWidget.contentOrUrl)
                obj.put("colorHex", slot.customWidget.accentColorHex)
            }
            array.put(obj)
        }
        return array.toString()
    }
}
