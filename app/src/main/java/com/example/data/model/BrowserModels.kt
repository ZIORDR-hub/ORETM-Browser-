package com.example.data.model

import java.util.UUID

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Новая вкладка",
    val url: String = "",
    val isIncognito: Boolean = false,
    val isHome: Boolean = true,
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val blockedCount: Int = 0,
    val hasLoadError: Boolean = false,
    val errorDescription: String? = null,
    val pageTextSnippet: String = "",
    val isDesktopMode: Boolean = false,
    val groupId: String? = null,
    val groupName: String? = null,
    val groupColorHex: Long? = null,
    val isPinned: Boolean = false,
    val lastAccessedAt: Long = System.currentTimeMillis()
)

data class ClosedTabRecord(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val closedAt: Long = System.currentTimeMillis()
)

data class BrowserSettings(
    // Onboarding
    val hasCompletedOnboarding: Boolean = false,

    // Profile & Sync
    val accountName: String = "Гость",
    val accountEmail: String = "Локальный режим ORETM",
    val accountProvider: AccountProvider = AccountProvider.GUEST,
    val isSignedIn: Boolean = false,
    val syncBookmarksEnabled: Boolean = true,
    val syncHistoryEnabled: Boolean = true,
    val syncPasswordsEnabled: Boolean = false,

    // Search & Address Bar
    val searchEngine: SearchEngine = SearchEngine.GOOGLE,
    val openSearchEngineOnLaunch: Boolean = false,
    val addressBarPosition: AddressBarPosition = AddressBarPosition.BOTTOM,
    val addressBarShape: AddressBarShapeStyle = AddressBarShapeStyle.PILL,
    val voiceSuggestionsEnabled: Boolean = true,

    // Privacy & Protection (Firefox Focus + ORETM Shield)
    val shieldLevel: ShieldLevel = ShieldLevel.STANDARD,
    val blockAdTrackers: Boolean = true,
    val blockAnalyticsTrackers: Boolean = true,
    val blockSocialTrackers: Boolean = true,
    val blockOtherContentTrackers: Boolean = true,
    val blockWebFonts: Boolean = false,
    val blockJavaScript: Boolean = false,
    val cookiePolicy: CookiePolicy = CookiePolicy.BLOCK_THIRD_PARTY,
    val doNotTrack: Boolean = true,
    val biometricLockEnabled: Boolean = false,
    val stealthModeEnabled: Boolean = false,
    val blockDangerousSites: Boolean = true,
    val httpsOnlyMode: Boolean = true,
    val totalBlockedEver: Long = 0L,

    // Appearance & Accessibility
    val themeMode: BrowserThemeMode = BrowserThemeMode.OCEAN_BLUE,
    val appFontPreset: AppFontPreset = AppFontPreset.INTER,
    val cardVisualStyle: CardVisualStyle = CardVisualStyle.GLASS,
    val textZoomPercent: Int = 100,
    val forceDarkWebsites: Boolean = false,
    val forceEnableZoom: Boolean = true,
    val showReaderPrompt: Boolean = true,

    // Tabs & Home Page
    val tabAutoClose: TabAutoCloseOption = TabAutoCloseOption.NEVER,
    val groupTabsByColorEnabled: Boolean = true,
    val confirmCloseAllTabs: Boolean = true,
    val homePageEnabled: Boolean = true,
    val customHomeUrl: String = "",

    // Performance, Notifications & Site Permissions
    val dataSaverEnabled: Boolean = false,
    val blockPopups: Boolean = true,
    val siteNotificationsEnabled: Boolean = false,
    val downloadAlertsEnabled: Boolean = true,
    val siteLocationAllowed: Boolean = false,
    val siteCameraAllowed: Boolean = false,
    val siteMicAllowed: Boolean = false,
    val downloadFolderName: String = "Downloads/ORETM",

    // Languages, Region & Translator
    val appLanguage: AppLanguageOption = AppLanguageOption.RUSSIAN,
    val translateTargetLang: AppLanguageOption = AppLanguageOption.RUSSIAN,
    val appLanguageCode: String = "ru",
    val translateTargetCode: String = "ru",
    val region: RegionOption = RegionOption.GERMANY,
    val autoOfferTranslate: Boolean = true,

    // Customization, Performance & Wallpaper
    val wallpaperPreset: StartWallpaperPreset = StartWallpaperPreset.OCEAN_GLOBE,
    val customWallpaperPath: String = "",
    val wallpaperBlurDp: Int = 4,
    val wallpaperDimAlpha: Float = 0.25f,
    val cardOpacity: Float = 0.82f,
    val animationsEnabled: Boolean = true,
    val powerSavingEnabled: Boolean = false,
    val turboModeEnabled: Boolean = false,
    val optimizedModeEnabled: Boolean = false,
    val bookmarkShape: BookmarkShapeStyle = BookmarkShapeStyle.SQUIRCLE,
    val showWeatherWidget: Boolean = true,
    val profileAccessory: ProfileAccessory = ProfileAccessory.NONE,
    val uiParticleEffect: UiParticleEffect = UiParticleEffect.AUTO_BY_THEME,
    val neonSearchBorderEnabled: Boolean = false,

    // ORETM Start Page Widgets & Notes
    val quickNoteText: String = "",
    val widgetSlotsJson: String = "",

    // Reader Mode preferences
    val readerFontStyle: ReaderFontStyle = ReaderFontStyle.SANS,
    val readerThemeStyle: ReaderThemeStyle = ReaderThemeStyle.DARK,
    val readerFontSizeSp: Int = 17,

    // Safety Check & Security Scanner
    val lastSafetyCheckAt: Long = 0L,
    val lastSecurityScanScore: Int = 100,

    // ORETM VPN
    val vpnSelectedServer: VpnServer = VpnServer.GERMANY_FRANKFURT,
    val vpnConnected: Boolean = false,
    val vpnConnectedSinceMs: Long = 0L,

    // Custom Banners, Tasks & Recent Explorer Files
    val customBannersJson: String = "",
    val tasksJson: String = "",
    val recentFilesJson: String = "",

    // Calendar Widget, Call Notes Widget & Feed Interactions
    val calendarEventsJson: String = "",
    val callNotesJson: String = "",
    val likedArticleIdsJson: String = "",
    val dismissedArticleIdsJson: String = "",

    // Parental Control & Age Content Filter (ORETM Shield)
    val ageFilterGroup: AgeFilterGroup = AgeFilterGroup.AGE_15_18_PLUS,
    val parentalPin: String = "",
    val blockedDomainsJson: String = "",
    val allowedDomainsJson: String = "",
    val whitelistOnlyMode: Boolean = false,
    val dailyScreenLimitMinutes: Int = 0,
    val usedScreenTimeSecondsToday: Int = 0,
    val lastScreenTimeDayKey: String = "",

    // ORETM Shield Pro Multi-layer Security
    val blockCryptominers: Boolean = true,
    val blockWebRtcLeaks: Boolean = true,
    val antiFingerprinting: Boolean = true,
    val blockDangerousDownloads: Boolean = true,

    // Accent color & wallpaper saturation
    val customAccentHex: Long = 0L,
    val wallpaperSaturation: Float = 1.0f,

    // Gestures & Controls
    val gestureSwipeTabsEnabled: Boolean = true,
    val gesturePullToRefreshEnabled: Boolean = true,
    val gestureDoubleTapTopEnabled: Boolean = true,
    val gestureSwipeDownSearchEnabled: Boolean = false,
    val gestureHapticsEnabled: Boolean = true,

    // ORETM Labs (Experimental Features)
    val labSmartProxyViewerEnabled: Boolean = false,
    val labSmoothPhysicsEnabled: Boolean = true,
    val labPredictivePreloadEnabled: Boolean = false,
    val labReaderAutoEnhanceEnabled: Boolean = true,

    // Global Icon Customization
    val iconVisualStyle: IconVisualStyle = IconVisualStyle.VOLUME_3D,
    val iconColorPalette: IconColorPalette = IconColorPalette.MULTICOLOR,
    val iconContainerShape: IconContainerShape = IconContainerShape.SQUIRCLE,
    val iconScale: Float = 1.0f,

    // Advanced UI Customization
    val transitionAnimStyle: TransitionAnimStyle = TransitionAnimStyle.SMOOTH_MATERIAL,
    val uiDensityMode: UiDensityMode = UiDensityMode.COMFORTABLE,
    val cardCornerRadiusDp: Int = 22
) {
    fun resolvedWidgetSlots(): List<WidgetSlotConfig> =
        WidgetSlotCodec.decode(widgetSlotsJson, legacyShowWeather = showWeatherWidget)

    fun resolvedCustomBanners(): List<CustomBannerConfig> =
        CustomBannerCodec.decode(customBannersJson)

    fun resolvedTasks(): List<TaskItem> =
        TaskListCodec.decode(tasksJson)

    fun resolvedRecentFiles(): List<RecentFileRecord> =
        RecentFilesCodec.decode(recentFilesJson)

    fun resolvedCalendarEvents(): List<CalendarEventItem> =
        CalendarEventCodec.decode(calendarEventsJson)

    fun resolvedCallNotes(): List<CallNoteItem> =
        CallNoteCodec.decode(callNotesJson)

    fun resolvedLikedArticleIds(): Set<String> =
        StringSetCodec.decode(likedArticleIdsJson)

    fun resolvedDismissedArticleIds(): Set<String> =
        StringSetCodec.decode(dismissedArticleIdsJson)

    fun resolvedBlockedDomains(): List<String> =
        DomainListCodec.decode(blockedDomainsJson)

    fun resolvedAllowedDomains(): List<String> =
        DomainListCodec.decode(allowedDomainsJson)

    val isParentalPinEnabled: Boolean
        get() = parentalPin.length == 4

    val isScreenTimeExpired: Boolean
        get() = dailyScreenLimitMinutes > 0 && usedScreenTimeSecondsToday >= dailyScreenLimitMinutes * 60
}

data class WeatherInfo(
    val city: String = "Фрайберг",
    val temperatureC: Int? = null,
    val minTempC: Int? = null,
    val maxTempC: Int? = null,
    val windKmh: Int? = null,
    val unitSymbol: String = "°C",
    val weatherCode: Int = 0,
    val conditionLabel: String = "Загрузка погоды...",
    val isLoading: Boolean = true,
    val isError: Boolean = false
)

data class ReaderArticle(
    val title: String = "",
    val url: String = "",
    val domain: String = "",
    val paragraphs: List<String> = emptyList(),
    val imageUrls: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class FindInPageState(
    val isVisible: Boolean = false,
    val query: String = "",
    val activeMatch: Int = 0,
    val totalMatches: Int = 0
)
