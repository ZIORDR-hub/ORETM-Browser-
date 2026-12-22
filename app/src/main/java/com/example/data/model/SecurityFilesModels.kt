package com.example.data.model

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class VpnServer(
    val displayName: String,
    val country: String,
    val city: String,
    val code: String,
    val basePingMs: Int,
    val accentHex: Long,
    val hostForPing: String
) {
    GERMANY_FRANKFURT("Германия — Франкфурт", "Германия", "Франкфурт", "DE", 24, 0xFF3B82F6, "https://de.wikipedia.org"),
    NETHERLANDS_AMSTERDAM("Нидерланды — Амстердам", "Нидерланды", "Амстердам", "NL", 29, 0xFFF97316, "https://nl.wikipedia.org"),
    TURKEY_ISTANBUL("Турция — Стамбул", "Турция", "Стамбул", "TR", 46, 0xFFEF4444, "https://tr.wikipedia.org"),
    USA_NEW_YORK("США — Нью-Йорк", "США", "Нью-Йорк", "US", 98, 0xFF6366F1, "https://en.wikipedia.org"),
    JAPAN_TOKYO("Япония — Токио", "Япония", "Токио", "JP", 164, 0xFFEC4899, "https://ja.wikipedia.org"),
    KAZAKHSTAN_ALMATY("Казахстан — Алматы", "Казахстан", "Алматы", "KZ", 72, 0xFF06B6D4, "https://kk.wikipedia.org")
}

@Immutable
data class VpnState(
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val selectedServer: VpnServer = VpnServer.GERMANY_FRANKFURT,
    val connectedSinceMs: Long = 0L,
    val measuredPingMs: Int = 24,
    val isPinging: Boolean = false,
    val protocolLabel: String = "WireGuard • ChaCha20-Poly1305",
    val isDemoTunnelMode: Boolean = true,
    val statusNote: String = "Отключено"
)

enum class SecurityFindingSeverity(val labelRu: String, val colorHex: Long) {
    SAFE("Безопасно", 0xFF22C55E),
    INFO("Инфо", 0xFF38BDF8),
    WARNING("Внимание", 0xFFF59E0B),
    RISK("Риск", 0xFFEF4444)
}

@Immutable
data class SecurityFinding(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val severity: SecurityFindingSeverity,
    val fixable: Boolean = false,
    val fixed: Boolean = false
)

@Immutable
data class SecurityScanState(
    val isScanning: Boolean = false,
    val progress: Float = 0f,
    val currentStepLabel: String = "Готово к проверке",
    val scorePercent: Int = 100,
    val lastScannedAt: Long = 0L,
    val scannedFilesCount: Int = 0,
    val scannedCacheBytes: Long = 0L,
    val scannedUrlsCount: Int = 0,
    val findings: List<SecurityFinding> = emptyList(),
    val threatsCleanedCount: Int = 0,
    val isSimulatedStorageScan: Boolean = true
)

enum class ExplorerCategory(val labelRu: String, val colorHex: Long) {
    ALL("Все", 0xFF3B82F6),
    DOWNLOADS("Загрузки", 0xFF10B981),
    IMAGES("Изображения", 0xFFEC4899),
    DOCUMENTS("Документы", 0xFF6366F1),
    AUDIO("Аудио", 0xFFF59E0B),
    APK("APK-файлы", 0xFF22C55E),
    ARCHIVES("Архивы", 0xFF8B5CF6)
}

enum class ExplorerSort(val labelRu: String) {
    DATE_DESC("По дате"),
    NAME_ASC("По имени"),
    SIZE_DESC("По размеру")
}

@Immutable
data class ExplorerFileItem(
    val id: String,
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val mimeType: String,
    val category: ExplorerCategory,
    val isLocalAppFile: Boolean,
    val isSuspicious: Boolean = false,
    val sourceLabel: String = "Память ORETM"
)

@Immutable
data class RecentFileRecord(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val path: String,
    val category: ExplorerCategory = ExplorerCategory.DOCUMENTS,
    val openedAtMs: Long = System.currentTimeMillis(),
    val sizeBytes: Long = 0L
)

object RecentFilesCodec {
    fun decode(rawJson: String): List<RecentFileRecord> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("name").ifBlank { continue }
                    val path = o.optString("path")
                    val cat = runCatching { ExplorerCategory.valueOf(o.optString("category")) }
                        .getOrDefault(ExplorerCategory.DOCUMENTS)
                    add(
                        RecentFileRecord(
                            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                            name = name,
                            path = path,
                            category = cat,
                            openedAtMs = o.optLong("openedAtMs", System.currentTimeMillis()),
                            sizeBytes = o.optLong("sizeBytes", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encode(items: List<RecentFileRecord>): String {
        return runCatching {
            val arr = JSONArray()
            items.take(30).forEach { item ->
                val o = JSONObject()
                o.put("id", item.id)
                o.put("name", item.name)
                o.put("path", item.path)
                o.put("category", item.category.name)
                o.put("openedAtMs", item.openedAtMs)
                o.put("sizeBytes", item.sizeBytes)
                arr.put(o)
            }
            arr.toString()
        }.getOrDefault("[]")
    }
}

@Immutable
data class CustomBannerConfig(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String,
    val targetUrl: String,
    val gradientStartHex: Long = 0xFF6366F1,
    val gradientEndHex: Long = 0xFFEC4899,
    val iconKey: String = "spark",
    val enabled: Boolean = true
)

object CustomBannerCodec {
    fun presetTemplates(): List<CustomBannerConfig> = listOf(
        CustomBannerConfig(
            id = "preset_ziordr",
            title = "ZIORDR Studio",
            subtitle = "Обновления, темы и новости браузера ORETM",
            targetUrl = "https://ziordr.studio",
            gradientStartHex = 0xFF4F46E5,
            gradientEndHex = 0xFF06B6D4,
            iconKey = "spark",
            enabled = true
        ),
        CustomBannerConfig(
            id = "preset_wiki",
            title = "База знаний",
            subtitle = "Быстрый переход к Википедии и справочникам",
            targetUrl = "https://ru.wikipedia.org",
            gradientStartHex = 0xFF059669,
            gradientEndHex = 0xFF14B8A6,
            iconKey = "book",
            enabled = false
        ),
        CustomBannerConfig(
            id = "preset_github",
            title = "Разработка и GitHub",
            subtitle = "Открытые проекты, релизы и документация",
            targetUrl = "https://github.com",
            gradientStartHex = 0xFF334155,
            gradientEndHex = 0xFF8B5CF6,
            iconKey = "code",
            enabled = false
        ),
        CustomBannerConfig(
            id = "preset_music",
            title = "Фокус и Радио",
            subtitle = "Подборка волн и фоновой музыки для работы",
            targetUrl = "oretm://radio",
            gradientStartHex = 0xFFDB2777,
            gradientEndHex = 0xFFF59E0B,
            iconKey = "radio",
            enabled = false
        )
    )

    fun decode(rawJson: String): List<CustomBannerConfig> {
        if (rawJson.isBlank()) return presetTemplates().take(1)
        return runCatching {
            val arr = JSONArray(rawJson)
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("title").ifBlank { continue }
                    add(
                        CustomBannerConfig(
                            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                            title = title,
                            subtitle = o.optString("subtitle"),
                            targetUrl = o.optString("targetUrl"),
                            gradientStartHex = o.optLong("gStart", 0xFF6366F1),
                            gradientEndHex = o.optLong("gEnd", 0xFFEC4899),
                            iconKey = o.optString("iconKey", "spark"),
                            enabled = o.optBoolean("enabled", true)
                        )
                    )
                }
            }
            list
        }.getOrElse { presetTemplates().take(1) }
    }

    fun encode(items: List<CustomBannerConfig>): String {
        return runCatching {
            val arr = JSONArray()
            items.take(20).forEach { b ->
                val o = JSONObject()
                o.put("id", b.id)
                o.put("title", b.title)
                o.put("subtitle", b.subtitle)
                o.put("targetUrl", b.targetUrl)
                o.put("gStart", b.gradientStartHex)
                o.put("gEnd", b.gradientEndHex)
                o.put("iconKey", b.iconKey)
                o.put("enabled", b.enabled)
                arr.put(o)
            }
            arr.toString()
        }.getOrDefault("[]")
    }
}

@Immutable
data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isDone: Boolean = false
)

object TaskListCodec {
    fun defaultTasks(): List<TaskItem> = listOf(
        TaskItem("t1", "Проверить защиту ORETM Shield", false),
        TaskItem("t2", "Настроить тему и обои старта", false)
    )

    fun decode(rawJson: String): List<TaskItem> {
        if (rawJson.isBlank()) return defaultTasks()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("title").ifBlank { continue }
                    add(
                        TaskItem(
                            id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                            title = title,
                            isDone = o.optBoolean("isDone", false)
                        )
                    )
                }
            }
        }.getOrElse { defaultTasks() }
    }

    fun encode(items: List<TaskItem>): String {
        return runCatching {
            val arr = JSONArray()
            items.take(40).forEach { t ->
                val o = JSONObject()
                o.put("id", t.id)
                o.put("title", t.title)
                o.put("isDone", t.isDone)
                arr.put(o)
            }
            arr.toString()
        }.getOrDefault("[]")
    }
}

fun formatFileSizeRu(bytes: Long): String {
    if (bytes <= 0L) return "0 Б"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(java.util.Locale.US, "%.1f КБ", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(java.util.Locale.US, "%.1f МБ", mb)
    return String.format(java.util.Locale.US, "%.2f ГБ", mb / 1024.0)
}

fun classifyCategoryByName(fileName: String, mimeType: String = ""): ExplorerCategory {
    val lower = fileName.lowercase()
    val mime = mimeType.lowercase()
    return when {
        lower.endsWith(".apk") || lower.endsWith(".xapk") || lower.endsWith(".apks") -> ExplorerCategory.APK
        lower.endsWith(".zip") || lower.endsWith(".rar") || lower.endsWith(".7z") || lower.endsWith(".tar") || lower.endsWith(".gz") -> ExplorerCategory.ARCHIVES
        mime.startsWith("image/") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp") || lower.endsWith(".gif") -> ExplorerCategory.IMAGES
        mime.startsWith("audio/") || lower.endsWith(".mp3") || lower.endsWith(".wav") || lower.endsWith(".ogg") || lower.endsWith(".flac") || lower.endsWith(".m4a") -> ExplorerCategory.AUDIO
        mime.contains("pdf") || mime.startsWith("text/") || lower.endsWith(".pdf") || lower.endsWith(".doc") || lower.endsWith(".docx") || lower.endsWith(".txt") || lower.endsWith(".mht") || lower.endsWith(".html") || lower.endsWith(".md") || lower.endsWith(".csv") -> ExplorerCategory.DOCUMENTS
        else -> ExplorerCategory.DOWNLOADS
    }
}
