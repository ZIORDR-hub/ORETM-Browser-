package com.example.data.network

import android.net.Uri
import com.example.data.model.AgeFilterGroup
import com.example.data.model.BrowserSettings
import com.example.data.model.ShieldLevel
import java.util.Locale

data class ThreatDecision(
    val blocked: Boolean,
    val domain: String = "",
    val category: String = "",
    val reason: String = ""
)

object AdBlockerEngine {

    private val adHosts = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adnxs.com",
        "adsrvr.org",
        "advertising.com",
        "taboola.com",
        "outbrain.com",
        "criteo.com",
        "criteo.net",
        "pubmatic.com",
        "rubiconproject.com",
        "openx.net",
        "casalemedia.com",
        "an.yandex.ru",
        "yandexadexchange.net",
        "adfox.ru",
        "amazon-adsystem.com",
        "moatads.com",
        "adcolony.com",
        "applovin.com",
        "unityads.unity3d.com",
        "bidswitch.net"
    )

    private val analyticsHosts = setOf(
        "google-analytics.com",
        "googletagmanager.com",
        "scorecardresearch.com",
        "quantserve.com",
        "mc.yandex.ru",
        "top-fwz1.mail.ru",
        "counter.yadro.ru",
        "hotjar.com",
        "mixpanel.com",
        "segment.io",
        "amplitude.com",
        "clarity.ms",
        "chartbeat.com",
        "newrelic.com",
        "sentry.io",
        "bugsnag.com"
    )

    private val socialTrackerHosts = setOf(
        "connect.facebook.net",
        "pixel.facebook.com",
        "analytics.twitter.com",
        "ads-twitter.com",
        "snap.licdn.com",
        "platform.twitter.com",
        "vk.com/rtrg",
        "top-fwz1.mail.ru"
    )

    private val otherContentTrackers = setOf(
        "bat.bing.com",
        "branch.io",
        "appsflyer.com",
        "adjust.com",
        "fingerprintjs.com",
        "fpjs.io",
        "optimizely.com",
        "omtrdc.net"
    )

    private val cryptominerHosts = setOf(
        "coinhive.com",
        "coin-hive.com",
        "cryptoloot.pro",
        "crypto-loot.com",
        "webminepool.com",
        "minero.cc",
        "jsecoin.com",
        "authedmine.com",
        "minr.pw",
        "moneroise.com",
        "deepminer.org",
        "ppoi.org"
    )

    private val cryptominerPathKeywords = listOf(
        "coinhive",
        "cryptoloot",
        "coin-hive",
        "webminer",
        "monerominer",
        "cryptonight.wasm"
    )

    private val dangerousHosts = setOf(
        "testsafebrowsing.appspot.com",
        "malware.testing.google.test",
        "phishing.testing.google.test"
    )

    private val suspiciousTlds = listOf(".zip", ".mov", ".tk", ".ml", ".ga", ".cf")

    private val phishingKeywords = listOf(
        "login-verify",
        "secure-account-update",
        "bank-verification",
        "free-crypto-giveaway",
        "wallet-restore"
    )

    private val adultNsfwHosts = setOf(
        "pornhub.com",
        "xvideos.com",
        "xnxx.com",
        "xhamster.com",
        "redtube.com",
        "onlyfans.com",
        "chaturbate.com",
        "stripchat.com",
        "youporn.com",
        "rule34.xxx",
        "e-hentai.org"
    )

    private val violenceGamblingHosts = setOf(
        "1xbet.com",
        "stake.com",
        "bet365.com",
        "pokerstars.com",
        "casino.org",
        "liveleak.com",
        "bestgore.com"
    )

    private val socialNetworkHosts = setOf(
        "tiktok.com",
        "instagram.com",
        "facebook.com",
        "x.com",
        "twitter.com",
        "reddit.com",
        "snapchat.com",
        "vk.com",
        "threads.net"
    )

    private val dangerousDownloadExtensions = listOf(
        ".exe", ".apk", ".scr", ".bat", ".msi", ".cmd"
    )

    private val adSubdomainPrefixes = listOf(
        "ads.",
        "ad.",
        "adserver.",
        "adservice.",
        "tracker.",
        "tracking.",
        "telemetry.",
        "pixel.",
        "metrics."
    )

    private val heavyMediaExtensions = listOf(".mp4", ".webm", ".mov", ".avi", ".mkv")
    private val fontExtensions = listOf(".woff", ".woff2", ".ttf", ".otf", ".eot")

    fun extractHost(url: String): String {
        val raw = runCatching { Uri.parse(url).host?.lowercase(Locale.ROOT) }.getOrNull().orEmpty()
        if (raw.isNotBlank()) return raw.removePrefix("www.")
        val cleaned = url.trim()
            .lowercase(Locale.ROOT)
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore(':')
        return cleaned
    }

    private fun hostMatches(host: String, domain: String): Boolean {
        val cleanDomain = domain.lowercase(Locale.ROOT).removePrefix("www.")
        return host == cleanDomain || host.endsWith(".$cleanDomain")
    }

    fun isDangerousFileDownload(fileName: String, url: String): Boolean {
        val lowerName = fileName.lowercase(Locale.ROOT).substringBefore('?')
        val lowerUrl = url.lowercase(Locale.ROOT).substringBefore('?')
        return dangerousDownloadExtensions.any { lowerName.endsWith(it) || lowerUrl.endsWith(it) }
    }

    fun isDangerousUrl(url: String): Boolean {
        val decision = checkNavigationThreat(url, BrowserSettings())
        return decision.blocked && decision.category == "Фишинг"
    }

    fun checkNavigationThreat(url: String, settings: BrowserSettings): ThreatDecision {
        val host = extractHost(url)
        if (host.isBlank()) return ThreatDecision(false)
        val lowerUrl = url.lowercase(Locale.ROOT)

        // 1. User Whitelist-only Mode (e.g. 0-5 / 5-10 strict child mode)
        val allowedList = settings.resolvedAllowedDomains()
        if (settings.whitelistOnlyMode && allowedList.isNotEmpty()) {
            val isAllowed = allowedList.any { hostMatches(host, it) }
            if (!isAllowed) {
                return ThreatDecision(
                    blocked = true,
                    domain = host,
                    category = "Белый список",
                    reason = "Сайт не входит в список разрешённых родителями"
                )
            }
        }

        // 2. Manual Blacklist Domains
        val blockedList = settings.resolvedBlockedDomains()
        if (blockedList.any { hostMatches(host, it) }) {
            return ThreatDecision(
                blocked = true,
                domain = host,
                category = "Чёрный список",
                reason = "Домен заблокирован вручную в родительском контроле"
            )
        }

        // 3. Phishing & Malware Guard
        if (settings.blockDangerousSites) {
            if (dangerousHosts.any { hostMatches(host, it) }) {
                return ThreatDecision(
                    blocked = true,
                    domain = host,
                    category = "Фишинг",
                    reason = "Обнаружен вредоносный или фишинговый адрес"
                )
            }
            if (phishingKeywords.any { lowerUrl.contains(it) } && suspiciousTlds.any { host.endsWith(it) }) {
                return ThreatDecision(
                    blocked = true,
                    domain = host,
                    category = "Фишинг",
                    reason = "Подозрительный фишинговый редирект"
                )
            }
        }

        // 4. Cryptominer Host Check
        if (settings.blockCryptominers && cryptominerHosts.any { hostMatches(host, it) }) {
            return ThreatDecision(
                blocked = true,
                domain = host,
                category = "Криптомайнер",
                reason = "Блокировка скрытого майнинг-скрипта"
            )
        }

        // 5. Age Content Filter (SafeSearch & NSFW Shield)
        val age = settings.ageFilterGroup
        if (age != AgeFilterGroup.AGE_20_PLUS) {
            if (age.blocksAdultNsfw && (adultNsfwHosts.any { hostMatches(host, it) } || lowerUrl.contains("/nsfw/"))) {
                return ThreatDecision(
                    blocked = true,
                    domain = host,
                    category = "Возраст ${age.shortLabel}",
                    reason = "Заблокирован контент 18+ / NSFW"
                )
            }
            if (age.blocksViolenceAndShock && violenceGamblingHosts.any { hostMatches(host, it) }) {
                return ThreatDecision(
                    blocked = true,
                    domain = host,
                    category = "Возраст ${age.shortLabel}",
                    reason = "Блокировка азартных игр и шок-контента"
                )
            }
            if (age.blocksSocialNetworks && socialNetworkHosts.any { hostMatches(host, it) }) {
                return ThreatDecision(
                    blocked = true,
                    domain = host,
                    category = "Возраст ${age.shortLabel}",
                    reason = "Соцсети закрыты в детском режиме 0–5 лет"
                )
            }
        }

        return ThreatDecision(false)
    }

    fun evaluateRequest(
        requestUrl: String,
        pageHost: String?,
        settings: BrowserSettings,
        exceptionDomains: Set<String> = emptySet()
    ): ThreatDecision {
        val host = extractHost(requestUrl)
        if (host.isBlank()) return ThreatDecision(false)

        if (pageHost != null && exceptionDomains.any { hostMatches(pageHost, it) }) {
            return ThreatDecision(false)
        }

        val lowerUrl = requestUrl.lowercase(Locale.ROOT)
        if (settings.blockCryptominers) {
            if (cryptominerHosts.any { hostMatches(host, it) } ||
                cryptominerPathKeywords.any { lowerUrl.contains(it) }
            ) {
                return ThreatDecision(true, host, "Криптомайнер", "Заблокирован скрипт майнинга")
            }
        }

        val isSameHost = pageHost != null && hostMatches(host, pageHost)

        if (settings.shieldLevel != ShieldLevel.OFF && !isSameHost) {
            if (settings.blockAdTrackers) {
                if (adHosts.any { hostMatches(host, it) } ||
                    adSubdomainPrefixes.any { host.startsWith(it) }
                ) {
                    return ThreatDecision(true, host, "Реклама", "Рекламный трекер")
                }
            }
            if (settings.blockAnalyticsTrackers && analyticsHosts.any { hostMatches(host, it) }) {
                return ThreatDecision(true, host, "Аналитика", "Трекер телеметрии и статистики")
            }
            if (settings.blockSocialTrackers && socialTrackerHosts.any { hostMatches(host, it) }) {
                return ThreatDecision(true, host, "Соцтрекер", "Скрытый пиксель соцсети")
            }
            if (settings.blockOtherContentTrackers) {
                if (otherContentTrackers.any { hostMatches(host, it) }) {
                    return ThreatDecision(true, host, "Анти-отпечаток", "Скрипт fingerprinting")
                }
                if (settings.shieldLevel == ShieldLevel.MAXIMUM &&
                    (lowerUrl.contains("/adsystem/") ||
                        lowerUrl.contains("/pagead/") ||
                        lowerUrl.contains("doubleclick") ||
                        lowerUrl.contains("pixel?") ||
                        lowerUrl.contains("collect?"))
                ) {
                    return ThreatDecision(true, host, "Трекер", "Строгая фильтрация ORETM Shield")
                }
            }
        }

        val path = lowerUrl.substringBefore('?')
        if ((settings.blockWebFonts || settings.turboModeEnabled) && !isSameHost) {
            if (fontExtensions.any { path.endsWith(it) } ||
                host.contains("fonts.googleapis.com") ||
                host.contains("fonts.gstatic.com") ||
                host.contains("use.typekit.net")
            ) {
                return ThreatDecision(true, host, "Turbo", "Отложенная загрузка веб-шрифта")
            }
        }

        if ((settings.dataSaverEnabled || settings.turboModeEnabled) && !isSameHost && heavyMediaExtensions.any { path.endsWith(it) }) {
            return ThreatDecision(true, host, if (settings.turboModeEnabled) "Turbo" else "Экономия", "Тяжёлый медиафайл")
        }

        return ThreatDecision(false)
    }

    fun shouldBlockRequest(
        requestUrl: String,
        pageHost: String?,
        settings: BrowserSettings,
        exceptionDomains: Set<String> = emptySet()
    ): Boolean = evaluateRequest(requestUrl, pageHost, settings, exceptionDomains).blocked
}
