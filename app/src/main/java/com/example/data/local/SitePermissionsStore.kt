package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

enum class SitePermissionState(val label: String, val shortLabel: String) {
    ALLOW("Разрешать", "Да"),
    ASK("Спрашивать", "Спросить"),
    BLOCK("Блокировать", "Нет")
}

enum class SitePermissionType(
    val key: String,
    val title: String,
    val description: String,
    val defaultGlobalState: SitePermissionState
) {
    CAMERA(
        key = "camera",
        title = "Камера",
        description = "Доступ сайтов к видеокамере устройства",
        defaultGlobalState = SitePermissionState.ASK
    ),
    MICROPHONE(
        key = "microphone",
        title = "Микрофон",
        description = "Запись речи и голосовые звонки на сайтах",
        defaultGlobalState = SitePermissionState.ASK
    ),
    LOCATION(
        key = "location",
        title = "Геолокация",
        description = "Определение вашего местоположения",
        defaultGlobalState = SitePermissionState.ASK
    ),
    NOTIFICATIONS(
        key = "notifications",
        title = "Уведомления",
        description = "Push-уведомления и оповещения от сайтов",
        defaultGlobalState = SitePermissionState.ASK
    ),
    JAVASCRIPT(
        key = "javascript",
        title = "JavaScript",
        description = "Выполнение интерактивных сценариев страниц",
        defaultGlobalState = SitePermissionState.ALLOW
    ),
    POPUPS(
        key = "popups",
        title = "Всплывающие окна и редиректы",
        description = "Открытие новых окон и перенаправлений",
        defaultGlobalState = SitePermissionState.BLOCK
    ),
    AUTOPLAY(
        key = "autoplay",
        title = "Автовоспроизведение звука/видео",
        description = "Автоматический запуск медиа на страницах",
        defaultGlobalState = SitePermissionState.ASK
    ),
    CLIPBOARD(
        key = "clipboard",
        title = "Доступ к буферу обмена",
        description = "Чтение и копирование текста с вашего разрешения",
        defaultGlobalState = SitePermissionState.ASK
    ),
    BACKGROUND_SYNC(
        key = "background_sync",
        title = "Фоновая синхронизация",
        description = "Обновление данных вкладок в фоне",
        defaultGlobalState = SitePermissionState.ALLOW
    );

    companion object {
        fun fromKey(key: String): SitePermissionType? = entries.firstOrNull { it.key == key }
    }
}

data class SitePermissionsSnapshot(
    val globalStates: Map<SitePermissionType, SitePermissionState> = SitePermissionType.entries.associateWith { it.defaultGlobalState },
    val domainOverrides: Map<String, Map<SitePermissionType, SitePermissionState>> = emptyMap()
)

/**
 * Lightweight SharedPreferences JSON repository for global and per-domain site permissions.
 * Avoids Room schema migrations and provides instant synchronous reads for the address bar lock sheet.
 */
class SitePermissionsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _snapshot = MutableStateFlow(loadSnapshot())
    val snapshot: StateFlow<SitePermissionsSnapshot> = _snapshot.asStateFlow()

    fun getGlobalState(type: SitePermissionType): SitePermissionState {
        return _snapshot.value.globalStates[type] ?: type.defaultGlobalState
    }

    fun setGlobalState(type: SitePermissionType, state: SitePermissionState) {
        val current = _snapshot.value
        val updated = current.copy(
            globalStates = current.globalStates.toMutableMap().apply { put(type, state) }
        )
        _snapshot.value = updated
        persist(updated)
    }

    fun getDomainOverride(host: String, type: SitePermissionType): SitePermissionState? {
        val normalized = normalizeHost(host) ?: return null
        return _snapshot.value.domainOverrides[normalized]?.get(type)
    }

    fun effectiveState(host: String, type: SitePermissionType): SitePermissionState {
        return getDomainOverride(host, type) ?: getGlobalState(type)
    }

    fun setDomainOverride(host: String, type: SitePermissionType, state: SitePermissionState) {
        val normalized = normalizeHost(host) ?: return
        val current = _snapshot.value
        val nextDomains = current.domainOverrides.toMutableMap()
        val domainMap = nextDomains[normalized]?.toMutableMap() ?: mutableMapOf()
        domainMap[type] = state
        nextDomains[normalized] = domainMap
        val updated = current.copy(domainOverrides = nextDomains)
        _snapshot.value = updated
        persist(updated)
    }

    fun removeDomainOverride(host: String, type: SitePermissionType) {
        val normalized = normalizeHost(host) ?: return
        val current = _snapshot.value
        val nextDomains = current.domainOverrides.toMutableMap()
        val domainMap = nextDomains[normalized]?.toMutableMap() ?: return
        domainMap.remove(type)
        if (domainMap.isEmpty()) {
            nextDomains.remove(normalized)
        } else {
            nextDomains[normalized] = domainMap
        }
        val updated = current.copy(domainOverrides = nextDomains)
        _snapshot.value = updated
        persist(updated)
    }

    fun clearDomainOverrides(host: String) {
        val normalized = normalizeHost(host) ?: return
        val current = _snapshot.value
        if (!current.domainOverrides.containsKey(normalized)) return
        val nextDomains = current.domainOverrides.toMutableMap().apply { remove(normalized) }
        val updated = current.copy(domainOverrides = nextDomains)
        _snapshot.value = updated
        persist(updated)
    }

    fun getAllDomainOverrides(): Map<String, Map<SitePermissionType, SitePermissionState>> {
        return _snapshot.value.domainOverrides
    }

    fun resetAllToDefaults() {
        val fresh = SitePermissionsSnapshot()
        _snapshot.value = fresh
        persist(fresh)
    }

    private fun loadSnapshot(): SitePermissionsSnapshot {
        val raw = prefs.getString(KEY_JSON, null) ?: return SitePermissionsSnapshot()
        return runCatching {
            val root = JSONObject(raw)
            val globalObj = root.optJSONObject("global")
            val globalMap = SitePermissionType.entries.associateWith { type ->
                val stateName = globalObj?.optString(type.key).orEmpty()
                SitePermissionState.entries.firstOrNull { it.name == stateName }
                    ?: type.defaultGlobalState
            }

            val domainsObj = root.optJSONObject("domains")
            val domainsMap = mutableMapOf<String, Map<SitePermissionType, SitePermissionState>>()
            if (domainsObj != null) {
                val hostKeys = domainsObj.keys()
                while (hostKeys.hasNext()) {
                    val host = hostKeys.next()
                    val permsObj = domainsObj.optJSONObject(host) ?: continue
                    val permMap = mutableMapOf<SitePermissionType, SitePermissionState>()
                    val permKeys = permsObj.keys()
                    while (permKeys.hasNext()) {
                        val key = permKeys.next()
                        val type = SitePermissionType.fromKey(key) ?: continue
                        val stateName = permsObj.optString(key)
                        val state = SitePermissionState.entries.firstOrNull { it.name == stateName } ?: continue
                        permMap[type] = state
                    }
                    if (permMap.isNotEmpty()) {
                        domainsMap[host] = permMap
                    }
                }
            }
            SitePermissionsSnapshot(globalStates = globalMap, domainOverrides = domainsMap)
        }.getOrElse { SitePermissionsSnapshot() }
    }

    private fun persist(snapshot: SitePermissionsSnapshot) {
        val root = JSONObject()
        val globalObj = JSONObject()
        snapshot.globalStates.forEach { (type, state) ->
            globalObj.put(type.key, state.name)
        }
        root.put("global", globalObj)

        val domainsObj = JSONObject()
        snapshot.domainOverrides.forEach { (host, perms) ->
            val permsObj = JSONObject()
            perms.forEach { (type, state) ->
                permsObj.put(type.key, state.name)
            }
            domainsObj.put(host, permsObj)
        }
        root.put("domains", domainsObj)

        prefs.edit().putString(KEY_JSON, root.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "oretm_site_permissions_prefs"
        private const val KEY_JSON = "permissions_json"

        fun extractHost(url: String): String {
            val trimmed = url.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("oretm://")) return ""
            val withScheme = if (trimmed.contains("://")) trimmed else "https://$trimmed"
            val parsed = runCatching { Uri.parse(withScheme).host }.getOrNull()
            return parsed?.lowercase()?.removePrefix("www.").orEmpty()
        }

        private fun normalizeHost(host: String): String? {
            val cleaned = host.trim().lowercase().removePrefix("www.")
            return cleaned.takeIf { it.isNotEmpty() }
        }
    }
}
