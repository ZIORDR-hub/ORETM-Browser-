package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AccountProvider
import com.example.data.model.AddressBarPosition
import com.example.data.model.AddressBarShapeStyle
import com.example.data.model.AgeFilterGroup
import com.example.data.model.AppFontPreset
import com.example.data.model.AppLanguageOption
import com.example.data.model.BookmarkShapeStyle
import com.example.data.model.IconColorPalette
import com.example.data.model.IconContainerShape
import com.example.data.model.IconVisualStyle
import com.example.data.model.TransitionAnimStyle
import com.example.data.model.UiDensityMode
import com.example.data.model.BrowserSettings
import com.example.data.model.BrowserThemeMode
import com.example.data.model.CardVisualStyle
import com.example.data.model.CookiePolicy
import com.example.data.model.NewsTopic
import com.example.data.model.ProfileAccessory
import com.example.data.model.ReaderFontStyle
import com.example.data.model.ReaderThemeStyle
import com.example.data.model.RegionOption
import com.example.data.model.SearchEngine
import com.example.data.model.ShieldLevel
import com.example.data.model.StartWallpaperPreset
import com.example.data.model.TabAutoCloseOption
import com.example.data.model.UiParticleEffect
import com.example.data.model.defaultNewsChannels
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "oretm_settings",
    corruptionHandler = ReplaceFileCorruptionHandler(
        produceNewData = { emptyPreferences() }
    )
)

class SettingsRepository(private val context: Context) {

    private val syncPrefs by lazy {
        val appCtx = context.applicationContext ?: context
        appCtx.getSharedPreferences("oretm_prefs", Context.MODE_PRIVATE)
    }

    fun readInitialOnboardingDone(): Boolean = runCatching {
        syncPrefs.getBoolean("oretm_onboarding_done", false)
    }.getOrDefault(false)

    fun markOnboardingDoneSync(done: Boolean) {
        runCatching {
            syncPrefs.edit().putBoolean("oretm_onboarding_done", done).commit()
        }
    }

    fun readOpenSearchEngineOnLaunchSync(): Boolean = runCatching {
        syncPrefs.getBoolean("oretm_open_search_on_launch", false)
    }.getOrDefault(false)

    fun saveOpenSearchEngineOnLaunchSync(enabled: Boolean) {
        runCatching {
            syncPrefs.edit().putBoolean("oretm_open_search_on_launch", enabled).commit()
        }
    }

    fun readSearchEngineSync(): SearchEngine = runCatching {
        val raw = syncPrefs.getString("oretm_search_engine_name", null)
        enumValueOrDefault(raw, SearchEngine.GOOGLE)
    }.getOrDefault(SearchEngine.GOOGLE)

    fun saveSearchEngineSync(engine: SearchEngine) {
        runCatching {
            syncPrefs.edit().putString("oretm_search_engine_name", engine.name).commit()
        }
    }

    fun readSearchHistory(): List<String> = runCatching {
        val raw = syncPrefs.getString("oretm_search_history_json", null) ?: return@runCatching emptyList()
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
    }.getOrDefault(emptyList())

    fun saveSearchHistory(items: List<String>) {
        runCatching {
            val arr = JSONArray()
            items.distinctBy { it.lowercase() }.take(40).forEach { arr.put(it) }
            syncPrefs.edit().putString("oretm_search_history_json", arr.toString()).apply()
        }
    }

    fun readNewsChannels(): List<NewsTopic> = runCatching {
        val raw = syncPrefs.getString("oretm_news_channels_json", null) ?: return@runCatching defaultNewsChannels()
        val arr = JSONArray(raw)
        (0 until arr.length()).mapNotNull { i ->
            runCatching { NewsTopic.valueOf(arr.optString(i)) }.getOrNull()
                ?.takeIf { it.isChannel }
        }.distinct()
    }.getOrElse { defaultNewsChannels() }

    fun saveNewsChannels(channels: List<NewsTopic>) {
        runCatching {
            val arr = JSONArray()
            channels.filter { it.isChannel }.distinct().forEach { arr.put(it.name) }
            syncPrefs.edit().putString("oretm_news_channels_json", arr.toString()).apply()
        }
    }

    private object Keys {
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val ACCOUNT_NAME = stringPreferencesKey("account_name")
        val ACCOUNT_EMAIL = stringPreferencesKey("account_email")
        val ACCOUNT_PROVIDER = stringPreferencesKey("account_provider")
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val SYNC_BOOKMARKS = booleanPreferencesKey("sync_bookmarks")
        val SYNC_HISTORY = booleanPreferencesKey("sync_history")
        val SYNC_PASSWORDS = booleanPreferencesKey("sync_passwords")

        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val OPEN_SEARCH_ENGINE_ON_LAUNCH = booleanPreferencesKey("open_search_engine_on_launch")
        val ADDRESS_BAR_POS = stringPreferencesKey("address_bar_pos")
        val ADDRESS_BAR_SHAPE = stringPreferencesKey("address_bar_shape")
        val VOICE_SUGGESTIONS = booleanPreferencesKey("voice_suggestions")

        val SHIELD_LEVEL = stringPreferencesKey("shield_level")
        val BLOCK_AD_TRACKERS = booleanPreferencesKey("block_ad_trackers")
        val BLOCK_ANALYTICS_TRACKERS = booleanPreferencesKey("block_analytics_trackers")
        val BLOCK_SOCIAL_TRACKERS = booleanPreferencesKey("block_social_trackers")
        val BLOCK_OTHER_TRACKERS = booleanPreferencesKey("block_other_trackers")
        val BLOCK_WEB_FONTS = booleanPreferencesKey("block_web_fonts")
        val BLOCK_JS = booleanPreferencesKey("block_js")
        val COOKIE_POLICY = stringPreferencesKey("cookie_policy")
        val DO_NOT_TRACK = booleanPreferencesKey("do_not_track")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val STEALTH_MODE = booleanPreferencesKey("stealth_mode")
        val BLOCK_DANGEROUS_SITES = booleanPreferencesKey("block_dangerous_sites")
        val HTTPS_ONLY = booleanPreferencesKey("https_only")
        val TOTAL_BLOCKED = longPreferencesKey("total_blocked")

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_FONT_PRESET = stringPreferencesKey("app_font_preset")
        val CARD_VISUAL_STYLE = stringPreferencesKey("card_visual_style")
        val TEXT_ZOOM = intPreferencesKey("text_zoom")
        val FORCE_DARK_WEBSITES = booleanPreferencesKey("force_dark_websites")
        val FORCE_ENABLE_ZOOM = booleanPreferencesKey("force_enable_zoom")
        val SHOW_READER_PROMPT = booleanPreferencesKey("show_reader_prompt")

        val TAB_AUTO_CLOSE = stringPreferencesKey("tab_auto_close")
        val GROUP_TABS_BY_COLOR = booleanPreferencesKey("group_tabs_by_color")
        val CONFIRM_CLOSE_TABS = booleanPreferencesKey("confirm_close_tabs")
        val HOME_PAGE_ENABLED = booleanPreferencesKey("home_page_enabled")
        val CUSTOM_HOME_URL = stringPreferencesKey("custom_home_url")

        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val BLOCK_POPUPS = booleanPreferencesKey("block_popups")
        val SITE_NOTIFICATIONS = booleanPreferencesKey("site_notifications")
        val DOWNLOAD_ALERTS = booleanPreferencesKey("download_alerts")
        val SITE_LOCATION = booleanPreferencesKey("site_location")
        val SITE_CAMERA = booleanPreferencesKey("site_camera")
        val SITE_MIC = booleanPreferencesKey("site_mic")
        val DOWNLOAD_FOLDER = stringPreferencesKey("download_folder")

        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val TRANSLATE_TARGET_LANG = stringPreferencesKey("translate_target_lang")
        val APP_LANGUAGE_CODE = stringPreferencesKey("app_language_code")
        val TRANSLATE_TARGET_CODE = stringPreferencesKey("translate_target_code")
        val REGION = stringPreferencesKey("region_option")
        val AUTO_OFFER_TRANSLATE = booleanPreferencesKey("auto_offer_translate")

        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val WALLPAPER_BLUR = intPreferencesKey("wallpaper_blur")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val CARD_OPACITY = floatPreferencesKey("card_opacity")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val POWER_SAVING = booleanPreferencesKey("power_saving")
        val TURBO_MODE = booleanPreferencesKey("turbo_mode")
        val OPTIMIZED_MODE = booleanPreferencesKey("optimized_mode")
        val BOOKMARK_SHAPE = stringPreferencesKey("bookmark_shape")
        val SHOW_WEATHER = booleanPreferencesKey("show_weather")
        val QUICK_NOTE_TEXT = stringPreferencesKey("quick_note_text")
        val WIDGET_SLOTS_JSON = stringPreferencesKey("widget_slots_json")

        val PROFILE_ACCESSORY = stringPreferencesKey("profile_accessory")
        val UI_PARTICLE_EFFECT = stringPreferencesKey("ui_particle_effect")
        val NEON_SEARCH_BORDER = booleanPreferencesKey("neon_search_border")
        val READER_FONT = stringPreferencesKey("reader_font")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val READER_FONT_SIZE = intPreferencesKey("reader_font_size")
        val LAST_SAFETY_CHECK = longPreferencesKey("last_safety_check")
        val LAST_SECURITY_SCAN_SCORE = intPreferencesKey("last_security_scan_score")

        val VPN_SERVER = stringPreferencesKey("vpn_server")
        val VPN_CONNECTED = booleanPreferencesKey("vpn_connected")
        val VPN_CONNECTED_SINCE = longPreferencesKey("vpn_connected_since")

        val CUSTOM_BANNERS_JSON = stringPreferencesKey("custom_banners_json")
        val TASKS_JSON = stringPreferencesKey("tasks_json")
        val RECENT_FILES_JSON = stringPreferencesKey("recent_files_json")
        val CALENDAR_EVENTS_JSON = stringPreferencesKey("calendar_events_json")
        val CALL_NOTES_JSON = stringPreferencesKey("call_notes_json")
        val LIKED_ARTICLE_IDS_JSON = stringPreferencesKey("liked_article_ids_json")
        val DISMISSED_ARTICLE_IDS_JSON = stringPreferencesKey("dismissed_article_ids_json")

        val AGE_FILTER_GROUP = stringPreferencesKey("age_filter_group")
        val PARENTAL_PIN = stringPreferencesKey("parental_pin")
        val BLOCKED_DOMAINS_JSON = stringPreferencesKey("blocked_domains_json")
        val ALLOWED_DOMAINS_JSON = stringPreferencesKey("allowed_domains_json")
        val WHITELIST_ONLY_MODE = booleanPreferencesKey("whitelist_only_mode")
        val DAILY_SCREEN_LIMIT_MINUTES = intPreferencesKey("daily_screen_limit_minutes")
        val USED_SCREEN_TIME_SECONDS_TODAY = intPreferencesKey("used_screen_time_seconds_today")
        val LAST_SCREEN_TIME_DAY_KEY = stringPreferencesKey("last_screen_time_day_key")

        val BLOCK_CRYPTOMINERS = booleanPreferencesKey("block_cryptominers")
        val BLOCK_WEBRTC_LEAKS = booleanPreferencesKey("block_webrtc_leaks")
        val ANTI_FINGERPRINTING = booleanPreferencesKey("anti_fingerprinting")
        val BLOCK_DANGEROUS_DOWNLOADS = booleanPreferencesKey("block_dangerous_downloads")

        val CUSTOM_ACCENT_HEX = longPreferencesKey("custom_accent_hex")
        val WALLPAPER_SATURATION = floatPreferencesKey("wallpaper_saturation")

        val GESTURE_SWIPE_TABS = booleanPreferencesKey("gesture_swipe_tabs")
        val GESTURE_PULL_TO_REFRESH = booleanPreferencesKey("gesture_pull_to_refresh")
        val GESTURE_DOUBLE_TAP_TOP = booleanPreferencesKey("gesture_double_tap_top")
        val GESTURE_SWIPE_DOWN_SEARCH = booleanPreferencesKey("gesture_swipe_down_search")
        val GESTURE_HAPTICS = booleanPreferencesKey("gesture_haptics")

        val ICON_VISUAL_STYLE = stringPreferencesKey("icon_visual_style")
        val ICON_COLOR_PALETTE = stringPreferencesKey("icon_color_palette")
        val ICON_CONTAINER_SHAPE = stringPreferencesKey("icon_container_shape")
        val ICON_SCALE = floatPreferencesKey("icon_scale")

        val TRANSITION_ANIM_STYLE = stringPreferencesKey("transition_anim_style")
        val UI_DENSITY_MODE = stringPreferencesKey("ui_density_mode")
        val CARD_CORNER_RADIUS_DP = intPreferencesKey("card_corner_radius_dp")

        val LAB_SMART_PROXY_VIEWER = booleanPreferencesKey("lab_smart_proxy_viewer")
        val LAB_SMOOTH_PHYSICS = booleanPreferencesKey("lab_smooth_physics")
        val LAB_PREDICTIVE_PRELOAD = booleanPreferencesKey("lab_predictive_preload")
        val LAB_READER_AUTO_ENHANCE = booleanPreferencesKey("lab_reader_auto_enhance")
    }

    val settingsFlow: Flow<BrowserSettings> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
        runCatching {
        val onboardingDone = prefs[Keys.HAS_COMPLETED_ONBOARDING] ?: readInitialOnboardingDone()
        val provider = enumValueOrDefault(prefs[Keys.ACCOUNT_PROVIDER], AccountProvider.GUEST)
        val signedIn = prefs[Keys.IS_SIGNED_IN] ?: (provider != AccountProvider.GUEST)
        BrowserSettings(
            hasCompletedOnboarding = onboardingDone,
            accountName = prefs[Keys.ACCOUNT_NAME] ?: if (signedIn) "ORETM Профиль" else "Гость",
            accountEmail = prefs[Keys.ACCOUNT_EMAIL] ?: if (signedIn) "sync@oretm.browser" else "Локальный режим ORETM",
            accountProvider = provider,
            isSignedIn = signedIn,
            syncBookmarksEnabled = prefs[Keys.SYNC_BOOKMARKS] ?: true,
            syncHistoryEnabled = prefs[Keys.SYNC_HISTORY] ?: true,
            syncPasswordsEnabled = prefs[Keys.SYNC_PASSWORDS] ?: false,

            searchEngine = enumValueOrDefault(prefs[Keys.SEARCH_ENGINE], SearchEngine.GOOGLE),
            openSearchEngineOnLaunch = prefs[Keys.OPEN_SEARCH_ENGINE_ON_LAUNCH] ?: readOpenSearchEngineOnLaunchSync(),
            addressBarPosition = enumValueOrDefault(prefs[Keys.ADDRESS_BAR_POS], AddressBarPosition.BOTTOM),
            addressBarShape = enumValueOrDefault(prefs[Keys.ADDRESS_BAR_SHAPE], AddressBarShapeStyle.PILL),
            voiceSuggestionsEnabled = prefs[Keys.VOICE_SUGGESTIONS] ?: true,

            shieldLevel = enumValueOrDefault(prefs[Keys.SHIELD_LEVEL], ShieldLevel.STANDARD),
            blockAdTrackers = prefs[Keys.BLOCK_AD_TRACKERS] ?: true,
            blockAnalyticsTrackers = prefs[Keys.BLOCK_ANALYTICS_TRACKERS] ?: true,
            blockSocialTrackers = prefs[Keys.BLOCK_SOCIAL_TRACKERS] ?: true,
            blockOtherContentTrackers = prefs[Keys.BLOCK_OTHER_TRACKERS] ?: true,
            blockWebFonts = prefs[Keys.BLOCK_WEB_FONTS] ?: false,
            blockJavaScript = prefs[Keys.BLOCK_JS] ?: false,
            cookiePolicy = enumValueOrDefault(prefs[Keys.COOKIE_POLICY], CookiePolicy.BLOCK_THIRD_PARTY),
            doNotTrack = prefs[Keys.DO_NOT_TRACK] ?: true,
            biometricLockEnabled = prefs[Keys.BIOMETRIC_LOCK] ?: false,
            stealthModeEnabled = prefs[Keys.STEALTH_MODE] ?: false,
            blockDangerousSites = prefs[Keys.BLOCK_DANGEROUS_SITES] ?: true,
            httpsOnlyMode = prefs[Keys.HTTPS_ONLY] ?: true,
            totalBlockedEver = prefs[Keys.TOTAL_BLOCKED] ?: 0L,

            themeMode = enumValueOrDefault(prefs[Keys.THEME_MODE], BrowserThemeMode.OCEAN_BLUE),
            appFontPreset = enumValueOrDefault(prefs[Keys.APP_FONT_PRESET], AppFontPreset.INTER),
            cardVisualStyle = enumValueOrDefault(prefs[Keys.CARD_VISUAL_STYLE], CardVisualStyle.GLASS),
            textZoomPercent = (prefs[Keys.TEXT_ZOOM] ?: 100).coerceIn(50, 200),
            forceDarkWebsites = prefs[Keys.FORCE_DARK_WEBSITES] ?: false,
            forceEnableZoom = prefs[Keys.FORCE_ENABLE_ZOOM] ?: true,
            showReaderPrompt = prefs[Keys.SHOW_READER_PROMPT] ?: true,

            tabAutoClose = enumValueOrDefault(prefs[Keys.TAB_AUTO_CLOSE], TabAutoCloseOption.NEVER),
            groupTabsByColorEnabled = prefs[Keys.GROUP_TABS_BY_COLOR] ?: true,
            confirmCloseAllTabs = prefs[Keys.CONFIRM_CLOSE_TABS] ?: true,
            homePageEnabled = prefs[Keys.HOME_PAGE_ENABLED] ?: true,
            customHomeUrl = prefs[Keys.CUSTOM_HOME_URL] ?: "",

            dataSaverEnabled = prefs[Keys.DATA_SAVER] ?: false,
            blockPopups = prefs[Keys.BLOCK_POPUPS] ?: true,
            siteNotificationsEnabled = prefs[Keys.SITE_NOTIFICATIONS] ?: false,
            downloadAlertsEnabled = prefs[Keys.DOWNLOAD_ALERTS] ?: true,
            siteLocationAllowed = prefs[Keys.SITE_LOCATION] ?: false,
            siteCameraAllowed = prefs[Keys.SITE_CAMERA] ?: false,
            siteMicAllowed = prefs[Keys.SITE_MIC] ?: false,
            downloadFolderName = prefs[Keys.DOWNLOAD_FOLDER] ?: "Downloads/ORETM",

            appLanguage = enumValueOrDefault(prefs[Keys.APP_LANGUAGE], AppLanguageOption.RUSSIAN),
            translateTargetLang = enumValueOrDefault(prefs[Keys.TRANSLATE_TARGET_LANG], AppLanguageOption.RUSSIAN),
            appLanguageCode = prefs[Keys.APP_LANGUAGE_CODE]
                ?: enumValueOrDefault(prefs[Keys.APP_LANGUAGE], AppLanguageOption.RUSSIAN).code,
            translateTargetCode = prefs[Keys.TRANSLATE_TARGET_CODE]
                ?: enumValueOrDefault(prefs[Keys.TRANSLATE_TARGET_LANG], AppLanguageOption.RUSSIAN).code,
            region = enumValueOrDefault(prefs[Keys.REGION], RegionOption.GERMANY),
            autoOfferTranslate = prefs[Keys.AUTO_OFFER_TRANSLATE] ?: true,

            wallpaperPreset = enumValueOrDefault(prefs[Keys.WALLPAPER_PRESET], StartWallpaperPreset.OCEAN_GLOBE),
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH] ?: "",
            wallpaperBlurDp = (prefs[Keys.WALLPAPER_BLUR] ?: 4).coerceIn(0, 24),
            wallpaperDimAlpha = (prefs[Keys.WALLPAPER_DIM] ?: 0.25f).coerceIn(0f, 0.75f),
            cardOpacity = (prefs[Keys.CARD_OPACITY] ?: 0.82f).coerceIn(0.30f, 1.0f),
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: true,
            powerSavingEnabled = prefs[Keys.POWER_SAVING] ?: false,
            turboModeEnabled = prefs[Keys.TURBO_MODE] ?: false,
            optimizedModeEnabled = prefs[Keys.OPTIMIZED_MODE] ?: false,
            bookmarkShape = enumValueOrDefault(prefs[Keys.BOOKMARK_SHAPE], BookmarkShapeStyle.SQUIRCLE),
            iconVisualStyle = enumValueOrDefault(prefs[Keys.ICON_VISUAL_STYLE], IconVisualStyle.VOLUME_3D),
            iconColorPalette = enumValueOrDefault(prefs[Keys.ICON_COLOR_PALETTE], IconColorPalette.MULTICOLOR),
            iconContainerShape = enumValueOrDefault(prefs[Keys.ICON_CONTAINER_SHAPE], IconContainerShape.SQUIRCLE),
            iconScale = (prefs[Keys.ICON_SCALE] ?: 1.0f).coerceIn(0.80f, 1.25f),
            transitionAnimStyle = enumValueOrDefault(prefs[Keys.TRANSITION_ANIM_STYLE], TransitionAnimStyle.SMOOTH_MATERIAL),
            uiDensityMode = enumValueOrDefault(prefs[Keys.UI_DENSITY_MODE], UiDensityMode.COMFORTABLE),
            cardCornerRadiusDp = (prefs[Keys.CARD_CORNER_RADIUS_DP] ?: 20).coerceIn(8, 28),
            showWeatherWidget = prefs[Keys.SHOW_WEATHER] ?: true,
            profileAccessory = enumValueOrDefault(prefs[Keys.PROFILE_ACCESSORY], ProfileAccessory.NONE),
            uiParticleEffect = enumValueOrDefault(prefs[Keys.UI_PARTICLE_EFFECT], UiParticleEffect.AUTO_BY_THEME),
            neonSearchBorderEnabled = prefs[Keys.NEON_SEARCH_BORDER] ?: false,
            quickNoteText = prefs[Keys.QUICK_NOTE_TEXT] ?: "",
            widgetSlotsJson = prefs[Keys.WIDGET_SLOTS_JSON] ?: "",

            readerFontStyle = enumValueOrDefault(prefs[Keys.READER_FONT], ReaderFontStyle.SANS),
            readerThemeStyle = enumValueOrDefault(prefs[Keys.READER_THEME], ReaderThemeStyle.DARK),
            readerFontSizeSp = (prefs[Keys.READER_FONT_SIZE] ?: 17).coerceIn(13, 25),
            lastSafetyCheckAt = prefs[Keys.LAST_SAFETY_CHECK] ?: 0L,
            lastSecurityScanScore = (prefs[Keys.LAST_SECURITY_SCAN_SCORE] ?: 100).coerceIn(0, 100),

            vpnSelectedServer = enumValueOrDefault(
                prefs[Keys.VPN_SERVER],
                com.example.data.model.VpnServer.GERMANY_FRANKFURT
            ),
            vpnConnected = signedIn && (prefs[Keys.VPN_CONNECTED] ?: false),
            vpnConnectedSinceMs = if (signedIn && (prefs[Keys.VPN_CONNECTED] ?: false)) {
                prefs[Keys.VPN_CONNECTED_SINCE] ?: 0L
            } else 0L,

            customBannersJson = prefs[Keys.CUSTOM_BANNERS_JSON] ?: "",
            tasksJson = prefs[Keys.TASKS_JSON] ?: "",
            recentFilesJson = prefs[Keys.RECENT_FILES_JSON] ?: "",
            calendarEventsJson = prefs[Keys.CALENDAR_EVENTS_JSON] ?: "",
            callNotesJson = prefs[Keys.CALL_NOTES_JSON] ?: "",
            likedArticleIdsJson = prefs[Keys.LIKED_ARTICLE_IDS_JSON] ?: "",
            dismissedArticleIdsJson = prefs[Keys.DISMISSED_ARTICLE_IDS_JSON] ?: "",

            ageFilterGroup = enumValueOrDefault(prefs[Keys.AGE_FILTER_GROUP], AgeFilterGroup.AGE_15_18_PLUS),
            parentalPin = prefs[Keys.PARENTAL_PIN] ?: "",
            blockedDomainsJson = prefs[Keys.BLOCKED_DOMAINS_JSON] ?: "",
            allowedDomainsJson = prefs[Keys.ALLOWED_DOMAINS_JSON] ?: "",
            whitelistOnlyMode = prefs[Keys.WHITELIST_ONLY_MODE] ?: false,
            dailyScreenLimitMinutes = (prefs[Keys.DAILY_SCREEN_LIMIT_MINUTES] ?: 0).coerceAtLeast(0),
            usedScreenTimeSecondsToday = (prefs[Keys.USED_SCREEN_TIME_SECONDS_TODAY] ?: 0).coerceAtLeast(0),
            lastScreenTimeDayKey = prefs[Keys.LAST_SCREEN_TIME_DAY_KEY] ?: "",

            blockCryptominers = prefs[Keys.BLOCK_CRYPTOMINERS] ?: true,
            blockWebRtcLeaks = prefs[Keys.BLOCK_WEBRTC_LEAKS] ?: true,
            antiFingerprinting = prefs[Keys.ANTI_FINGERPRINTING] ?: true,
            blockDangerousDownloads = prefs[Keys.BLOCK_DANGEROUS_DOWNLOADS] ?: true,

            customAccentHex = prefs[Keys.CUSTOM_ACCENT_HEX] ?: 0L,
            wallpaperSaturation = (prefs[Keys.WALLPAPER_SATURATION] ?: 1.0f).coerceIn(0.3f, 1.6f),

            gestureSwipeTabsEnabled = prefs[Keys.GESTURE_SWIPE_TABS] ?: true,
            gesturePullToRefreshEnabled = prefs[Keys.GESTURE_PULL_TO_REFRESH] ?: true,
            gestureDoubleTapTopEnabled = prefs[Keys.GESTURE_DOUBLE_TAP_TOP] ?: true,
            gestureSwipeDownSearchEnabled = prefs[Keys.GESTURE_SWIPE_DOWN_SEARCH] ?: false,
            gestureHapticsEnabled = prefs[Keys.GESTURE_HAPTICS] ?: true,

            labSmartProxyViewerEnabled = prefs[Keys.LAB_SMART_PROXY_VIEWER] ?: false,
            labSmoothPhysicsEnabled = prefs[Keys.LAB_SMOOTH_PHYSICS] ?: true,
            labPredictivePreloadEnabled = prefs[Keys.LAB_PREDICTIVE_PRELOAD] ?: false,
            labReaderAutoEnhanceEnabled = prefs[Keys.LAB_READER_AUTO_ENHANCE] ?: true
        )
        }.getOrElse { BrowserSettings(hasCompletedOnboarding = readInitialOnboardingDone()) }
    }

    suspend fun setAccountProfile(name: String, email: String) {
        safeEdit {
            it[Keys.ACCOUNT_NAME] = name.trim().ifBlank { "ORETM Профиль" }
            it[Keys.ACCOUNT_EMAIL] = email.trim().ifBlank { "sync@oretm.browser" }
        }
    }

    suspend fun signInAccount(provider: AccountProvider, name: String, email: String) {
        val isGuest = provider == AccountProvider.GUEST
        safeEdit {
            it[Keys.ACCOUNT_PROVIDER] = provider.name
            it[Keys.IS_SIGNED_IN] = !isGuest
            it[Keys.ACCOUNT_NAME] = name.trim().ifBlank { if (isGuest) "Гость" else "${provider.displayName} Пользователь" }
            it[Keys.ACCOUNT_EMAIL] = email.trim().ifBlank {
                if (isGuest) "Локальный режим ORETM" else "user@${provider.name.lowercase()}.oretm"
            }
            if (isGuest) {
                it[Keys.VPN_CONNECTED] = false
                it[Keys.VPN_CONNECTED_SINCE] = 0L
            }
        }
    }

    suspend fun setSyncBookmarks(enabled: Boolean) { safeEdit { it[Keys.SYNC_BOOKMARKS] = enabled } }
    suspend fun setSyncHistory(enabled: Boolean) { safeEdit { it[Keys.SYNC_HISTORY] = enabled } }
    suspend fun setSyncPasswords(enabled: Boolean) { safeEdit { it[Keys.SYNC_PASSWORDS] = enabled } }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        markOnboardingDoneSync(completed)
        safeEdit { it[Keys.HAS_COMPLETED_ONBOARDING] = completed }
    }
    suspend fun completeOnboarding(
        engine: SearchEngine,
        theme: BrowserThemeMode,
        provider: AccountProvider? = null,
        accountName: String? = null,
        accountEmail: String? = null,
        languageCode: String? = null,
        region: RegionOption? = null,
        wallpaperPreset: StartWallpaperPreset? = null
    ) {
        markOnboardingDoneSync(true)
        safeEdit {
            it[Keys.SEARCH_ENGINE] = engine.name
            it[Keys.THEME_MODE] = theme.name
            it[Keys.HAS_COMPLETED_ONBOARDING] = true
            if (!languageCode.isNullOrBlank()) {
                it[Keys.APP_LANGUAGE_CODE] = languageCode
                AppLanguageOption.entries.firstOrNull { opt -> opt.code == languageCode }?.let { matched ->
                    it[Keys.APP_LANGUAGE] = matched.name
                }
            }
            if (region != null) {
                it[Keys.REGION] = region.name
            }
            if (wallpaperPreset != null) {
                it[Keys.WALLPAPER_PRESET] = wallpaperPreset.name
                it[Keys.CUSTOM_WALLPAPER_PATH] = ""
            }
            if (provider != null) {
                val isGuest = provider == AccountProvider.GUEST
                it[Keys.ACCOUNT_PROVIDER] = provider.name
                it[Keys.IS_SIGNED_IN] = !isGuest
                if (!accountName.isNullOrBlank()) it[Keys.ACCOUNT_NAME] = accountName.trim()
                if (!accountEmail.isNullOrBlank()) it[Keys.ACCOUNT_EMAIL] = accountEmail.trim()
                if (isGuest) {
                    it[Keys.VPN_CONNECTED] = false
                    it[Keys.VPN_CONNECTED_SINCE] = 0L
                }
            }
        }
    }
    suspend fun setSearchEngine(engine: SearchEngine) {
        saveSearchEngineSync(engine)
        safeEdit { it[Keys.SEARCH_ENGINE] = engine.name }
    }
    suspend fun setOpenSearchEngineOnLaunch(enabled: Boolean) {
        saveOpenSearchEngineOnLaunchSync(enabled)
        safeEdit { it[Keys.OPEN_SEARCH_ENGINE_ON_LAUNCH] = enabled }
    }
    suspend fun setAddressBarPosition(position: AddressBarPosition) { safeEdit { it[Keys.ADDRESS_BAR_POS] = position.name } }
    suspend fun setAddressBarShape(shape: AddressBarShapeStyle) { safeEdit { it[Keys.ADDRESS_BAR_SHAPE] = shape.name } }
    suspend fun setVoiceSuggestions(enabled: Boolean) { safeEdit { it[Keys.VOICE_SUGGESTIONS] = enabled } }

    suspend fun setShieldLevel(level: ShieldLevel) { safeEdit { it[Keys.SHIELD_LEVEL] = level.name } }
    suspend fun setBlockAdTrackers(enabled: Boolean) { safeEdit { it[Keys.BLOCK_AD_TRACKERS] = enabled } }
    suspend fun setBlockAnalyticsTrackers(enabled: Boolean) { safeEdit { it[Keys.BLOCK_ANALYTICS_TRACKERS] = enabled } }
    suspend fun setBlockSocialTrackers(enabled: Boolean) { safeEdit { it[Keys.BLOCK_SOCIAL_TRACKERS] = enabled } }
    suspend fun setBlockOtherTrackers(enabled: Boolean) { safeEdit { it[Keys.BLOCK_OTHER_TRACKERS] = enabled } }
    suspend fun setBlockWebFonts(enabled: Boolean) { safeEdit { it[Keys.BLOCK_WEB_FONTS] = enabled } }
    suspend fun setBlockJavaScript(enabled: Boolean) { safeEdit { it[Keys.BLOCK_JS] = enabled } }
    suspend fun setCookiePolicy(policy: CookiePolicy) { safeEdit { it[Keys.COOKIE_POLICY] = policy.name } }
    suspend fun setDoNotTrack(enabled: Boolean) { safeEdit { it[Keys.DO_NOT_TRACK] = enabled } }
    suspend fun setBiometricLock(enabled: Boolean) { safeEdit { it[Keys.BIOMETRIC_LOCK] = enabled } }
    suspend fun setStealthMode(enabled: Boolean) { safeEdit { it[Keys.STEALTH_MODE] = enabled } }
    suspend fun setBlockDangerousSites(enabled: Boolean) { safeEdit { it[Keys.BLOCK_DANGEROUS_SITES] = enabled } }
    suspend fun setHttpsOnlyMode(enabled: Boolean) { safeEdit { it[Keys.HTTPS_ONLY] = enabled } }

    suspend fun setThemeMode(mode: BrowserThemeMode) { safeEdit { it[Keys.THEME_MODE] = mode.name } }
    suspend fun setAppFontPreset(preset: AppFontPreset) { safeEdit { it[Keys.APP_FONT_PRESET] = preset.name } }
    suspend fun setCardVisualStyle(style: CardVisualStyle) { safeEdit { it[Keys.CARD_VISUAL_STYLE] = style.name } }
    suspend fun setTextZoom(percent: Int) { safeEdit { it[Keys.TEXT_ZOOM] = percent.coerceIn(50, 200) } }
    suspend fun setForceDarkWebsites(enabled: Boolean) { safeEdit { it[Keys.FORCE_DARK_WEBSITES] = enabled } }
    suspend fun setForceEnableZoom(enabled: Boolean) { safeEdit { it[Keys.FORCE_ENABLE_ZOOM] = enabled } }
    suspend fun setShowReaderPrompt(enabled: Boolean) { safeEdit { it[Keys.SHOW_READER_PROMPT] = enabled } }

    suspend fun setTabAutoClose(option: TabAutoCloseOption) { safeEdit { it[Keys.TAB_AUTO_CLOSE] = option.name } }
    suspend fun setGroupTabsByColor(enabled: Boolean) { safeEdit { it[Keys.GROUP_TABS_BY_COLOR] = enabled } }
    suspend fun setConfirmCloseAllTabs(enabled: Boolean) { safeEdit { it[Keys.CONFIRM_CLOSE_TABS] = enabled } }
    suspend fun setHomePageEnabled(enabled: Boolean) { safeEdit { it[Keys.HOME_PAGE_ENABLED] = enabled } }
    suspend fun setCustomHomeUrl(url: String) { safeEdit { it[Keys.CUSTOM_HOME_URL] = url.trim() } }

    suspend fun setDataSaver(enabled: Boolean) { safeEdit { it[Keys.DATA_SAVER] = enabled } }
    suspend fun setBlockPopups(enabled: Boolean) { safeEdit { it[Keys.BLOCK_POPUPS] = enabled } }
    suspend fun setSiteNotifications(enabled: Boolean) { safeEdit { it[Keys.SITE_NOTIFICATIONS] = enabled } }
    suspend fun setDownloadAlerts(enabled: Boolean) { safeEdit { it[Keys.DOWNLOAD_ALERTS] = enabled } }
    suspend fun setSiteLocation(enabled: Boolean) { safeEdit { it[Keys.SITE_LOCATION] = enabled } }
    suspend fun setSiteCamera(enabled: Boolean) { safeEdit { it[Keys.SITE_CAMERA] = enabled } }
    suspend fun setSiteMic(enabled: Boolean) { safeEdit { it[Keys.SITE_MIC] = enabled } }
    suspend fun setDownloadFolder(folder: String) { safeEdit { it[Keys.DOWNLOAD_FOLDER] = folder } }

    suspend fun setAppLanguage(lang: AppLanguageOption) {
        safeEdit {
            it[Keys.APP_LANGUAGE] = lang.name
            it[Keys.APP_LANGUAGE_CODE] = lang.code
        }
    }
    suspend fun setTranslateTargetLang(lang: AppLanguageOption) {
        safeEdit {
            it[Keys.TRANSLATE_TARGET_LANG] = lang.name
            it[Keys.TRANSLATE_TARGET_CODE] = lang.code
        }
    }
    suspend fun setAppLanguageCode(code: String) {
        safeEdit {
            it[Keys.APP_LANGUAGE_CODE] = code
            AppLanguageOption.entries.firstOrNull { opt -> opt.code == code }?.let { matched ->
                it[Keys.APP_LANGUAGE] = matched.name
            }
        }
    }
    suspend fun setTranslateTargetCode(code: String) {
        safeEdit {
            it[Keys.TRANSLATE_TARGET_CODE] = code
            AppLanguageOption.entries.firstOrNull { opt -> opt.code == code }?.let { matched ->
                it[Keys.TRANSLATE_TARGET_LANG] = matched.name
            }
        }
    }
    suspend fun setRegion(region: RegionOption) { safeEdit { it[Keys.REGION] = region.name } }
    suspend fun setAutoOfferTranslate(enabled: Boolean) { safeEdit { it[Keys.AUTO_OFFER_TRANSLATE] = enabled } }

    suspend fun setWallpaperPreset(preset: StartWallpaperPreset) {
        safeEdit {
            it[Keys.WALLPAPER_PRESET] = preset.name
            it[Keys.CUSTOM_WALLPAPER_PATH] = ""
        }
    }

    suspend fun setCustomWallpaperPath(path: String) { safeEdit { it[Keys.CUSTOM_WALLPAPER_PATH] = path } }
    suspend fun setWallpaperBlur(blurDp: Int) { safeEdit { it[Keys.WALLPAPER_BLUR] = blurDp.coerceIn(0, 24) } }
    suspend fun setWallpaperDim(dimAlpha: Float) { safeEdit { it[Keys.WALLPAPER_DIM] = dimAlpha.coerceIn(0f, 0.75f) } }
    suspend fun setCardOpacity(opacity: Float) { safeEdit { it[Keys.CARD_OPACITY] = opacity.coerceIn(0.30f, 1.0f) } }
    suspend fun setAnimationsEnabled(enabled: Boolean) { safeEdit { it[Keys.ANIMATIONS_ENABLED] = enabled } }
    suspend fun setPowerSavingEnabled(enabled: Boolean) { safeEdit { it[Keys.POWER_SAVING] = enabled } }
    suspend fun setTurboModeEnabled(enabled: Boolean) { safeEdit { it[Keys.TURBO_MODE] = enabled } }
    suspend fun setOptimizedModeEnabled(enabled: Boolean) { safeEdit { it[Keys.OPTIMIZED_MODE] = enabled } }
    suspend fun setBookmarkShape(shape: BookmarkShapeStyle) { safeEdit { it[Keys.BOOKMARK_SHAPE] = shape.name } }
    suspend fun setIconVisualStyle(style: IconVisualStyle) { safeEdit { it[Keys.ICON_VISUAL_STYLE] = style.name } }
    suspend fun setIconColorPalette(palette: IconColorPalette) { safeEdit { it[Keys.ICON_COLOR_PALETTE] = palette.name } }
    suspend fun setIconContainerShape(shape: IconContainerShape) { safeEdit { it[Keys.ICON_CONTAINER_SHAPE] = shape.name } }
    suspend fun setIconScale(scale: Float) { safeEdit { it[Keys.ICON_SCALE] = scale.coerceIn(0.80f, 1.25f) } }
    suspend fun setTransitionAnimStyle(style: TransitionAnimStyle) { safeEdit { it[Keys.TRANSITION_ANIM_STYLE] = style.name } }
    suspend fun setUiDensityMode(mode: UiDensityMode) { safeEdit { it[Keys.UI_DENSITY_MODE] = mode.name } }
    suspend fun setCardCornerRadiusDp(radiusDp: Int) { safeEdit { it[Keys.CARD_CORNER_RADIUS_DP] = radiusDp.coerceIn(8, 28) } }
    suspend fun resetIconCustomization() {
        safeEdit {
            it[Keys.ICON_VISUAL_STYLE] = IconVisualStyle.VOLUME_3D.name
            it[Keys.ICON_COLOR_PALETTE] = IconColorPalette.MULTICOLOR.name
            it[Keys.ICON_CONTAINER_SHAPE] = IconContainerShape.SQUIRCLE.name
            it[Keys.ICON_SCALE] = 1.0f
        }
    }
    suspend fun setShowWeatherWidget(show: Boolean) { safeEdit { it[Keys.SHOW_WEATHER] = show } }
    suspend fun setProfileAccessory(accessory: ProfileAccessory) { safeEdit { it[Keys.PROFILE_ACCESSORY] = accessory.name } }
    suspend fun setUiParticleEffect(effect: UiParticleEffect) { safeEdit { it[Keys.UI_PARTICLE_EFFECT] = effect.name } }
    suspend fun setNeonSearchBorder(enabled: Boolean) { safeEdit { it[Keys.NEON_SEARCH_BORDER] = enabled } }
    suspend fun setQuickNoteText(note: String) { safeEdit { it[Keys.QUICK_NOTE_TEXT] = note } }
    suspend fun setWidgetSlotsJson(json: String) { safeEdit { it[Keys.WIDGET_SLOTS_JSON] = json } }

    suspend fun setReaderFontStyle(style: ReaderFontStyle) { safeEdit { it[Keys.READER_FONT] = style.name } }
    suspend fun setReaderThemeStyle(style: ReaderThemeStyle) { safeEdit { it[Keys.READER_THEME] = style.name } }
    suspend fun setReaderFontSize(sizeSp: Int) { safeEdit { it[Keys.READER_FONT_SIZE] = sizeSp.coerceIn(13, 25) } }
    suspend fun setLastSafetyCheckAt(timestamp: Long) { safeEdit { it[Keys.LAST_SAFETY_CHECK] = timestamp } }
    suspend fun setLastSecurityScanScore(score: Int) { safeEdit { it[Keys.LAST_SECURITY_SCAN_SCORE] = score.coerceIn(0, 100) } }

    suspend fun setVpnServer(server: com.example.data.model.VpnServer) {
        safeEdit { it[Keys.VPN_SERVER] = server.name }
    }
    suspend fun setVpnConnected(connected: Boolean, connectedSinceMs: Long) {
        safeEdit {
            it[Keys.VPN_CONNECTED] = connected
            it[Keys.VPN_CONNECTED_SINCE] = if (connected) connectedSinceMs else 0L
        }
    }
    suspend fun setCustomBannersJson(json: String) { safeEdit { it[Keys.CUSTOM_BANNERS_JSON] = json } }
    suspend fun setTasksJson(json: String) { safeEdit { it[Keys.TASKS_JSON] = json } }
    suspend fun setRecentFilesJson(json: String) { safeEdit { it[Keys.RECENT_FILES_JSON] = json } }
    suspend fun setCalendarEventsJson(json: String) { safeEdit { it[Keys.CALENDAR_EVENTS_JSON] = json } }
    suspend fun setCallNotesJson(json: String) { safeEdit { it[Keys.CALL_NOTES_JSON] = json } }
    suspend fun setLikedArticleIdsJson(json: String) { safeEdit { it[Keys.LIKED_ARTICLE_IDS_JSON] = json } }
    suspend fun setDismissedArticleIdsJson(json: String) { safeEdit { it[Keys.DISMISSED_ARTICLE_IDS_JSON] = json } }

    suspend fun setAgeFilterGroup(group: AgeFilterGroup) { safeEdit { it[Keys.AGE_FILTER_GROUP] = group.name } }
    suspend fun setParentalPin(pin: String) { safeEdit { it[Keys.PARENTAL_PIN] = pin.trim().take(4) } }
    suspend fun setBlockedDomainsJson(json: String) { safeEdit { it[Keys.BLOCKED_DOMAINS_JSON] = json } }
    suspend fun setAllowedDomainsJson(json: String) { safeEdit { it[Keys.ALLOWED_DOMAINS_JSON] = json } }
    suspend fun setWhitelistOnlyMode(enabled: Boolean) { safeEdit { it[Keys.WHITELIST_ONLY_MODE] = enabled } }
    suspend fun setDailyScreenLimitMinutes(minutes: Int) { safeEdit { it[Keys.DAILY_SCREEN_LIMIT_MINUTES] = minutes.coerceAtLeast(0) } }
    suspend fun setScreenTimeUsage(seconds: Int, dayKey: String) {
        safeEdit {
            it[Keys.USED_SCREEN_TIME_SECONDS_TODAY] = seconds.coerceAtLeast(0)
            it[Keys.LAST_SCREEN_TIME_DAY_KEY] = dayKey
        }
    }
    suspend fun setBlockCryptominers(enabled: Boolean) { safeEdit { it[Keys.BLOCK_CRYPTOMINERS] = enabled } }
    suspend fun setBlockWebRtcLeaks(enabled: Boolean) { safeEdit { it[Keys.BLOCK_WEBRTC_LEAKS] = enabled } }
    suspend fun setAntiFingerprinting(enabled: Boolean) { safeEdit { it[Keys.ANTI_FINGERPRINTING] = enabled } }
    suspend fun setBlockDangerousDownloads(enabled: Boolean) { safeEdit { it[Keys.BLOCK_DANGEROUS_DOWNLOADS] = enabled } }

    suspend fun setCustomAccentHex(hex: Long) { safeEdit { it[Keys.CUSTOM_ACCENT_HEX] = hex } }
    suspend fun setWallpaperSaturation(sat: Float) { safeEdit { it[Keys.WALLPAPER_SATURATION] = sat.coerceIn(0.3f, 1.6f) } }

    suspend fun setGestureSwipeTabs(enabled: Boolean) { safeEdit { it[Keys.GESTURE_SWIPE_TABS] = enabled } }
    suspend fun setGesturePullToRefresh(enabled: Boolean) { safeEdit { it[Keys.GESTURE_PULL_TO_REFRESH] = enabled } }
    suspend fun setGestureDoubleTapTop(enabled: Boolean) { safeEdit { it[Keys.GESTURE_DOUBLE_TAP_TOP] = enabled } }
    suspend fun setGestureSwipeDownSearch(enabled: Boolean) { safeEdit { it[Keys.GESTURE_SWIPE_DOWN_SEARCH] = enabled } }
    suspend fun setGestureHaptics(enabled: Boolean) { safeEdit { it[Keys.GESTURE_HAPTICS] = enabled } }

    suspend fun setLabSmartProxyViewer(enabled: Boolean) { safeEdit { it[Keys.LAB_SMART_PROXY_VIEWER] = enabled } }
    suspend fun setLabSmoothPhysics(enabled: Boolean) { safeEdit { it[Keys.LAB_SMOOTH_PHYSICS] = enabled } }
    suspend fun setLabPredictivePreload(enabled: Boolean) { safeEdit { it[Keys.LAB_PREDICTIVE_PRELOAD] = enabled } }
    suspend fun setLabReaderAutoEnhance(enabled: Boolean) { safeEdit { it[Keys.LAB_READER_AUTO_ENHANCE] = enabled } }
    suspend fun resetLabsToDefaults() {
        safeEdit {
            it[Keys.LAB_SMART_PROXY_VIEWER] = false
            it[Keys.LAB_SMOOTH_PHYSICS] = true
            it[Keys.LAB_PREDICTIVE_PRELOAD] = false
            it[Keys.LAB_READER_AUTO_ENHANCE] = true
        }
    }

    suspend fun incrementTotalBlocked(delta: Long = 1L) {
        safeEdit {
            val current = it[Keys.TOTAL_BLOCKED] ?: 0L
            it[Keys.TOTAL_BLOCKED] = current + delta
        }
    }

    private suspend fun safeEdit(transform: suspend (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        runCatching {
            context.dataStore.edit(transform)
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
