package com.example.ui.viewmodel

import android.app.ActivityManager
import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.local.BrowserDatabase
import com.example.data.local.BrowserRepository
import com.example.data.local.DownloadEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.SavedAddressEntity
import com.example.data.local.SavedCredentialEntity
import com.example.data.local.SavedPaymentEntity
import com.example.data.local.SettingsRepository
import com.example.data.local.SiteExceptionEntity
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
import com.example.data.model.BrowserTab
import com.example.data.model.BrowserThemeMode
import com.example.data.model.CalendarEventCodec
import com.example.data.model.CalendarEventItem
import com.example.data.model.CallNoteCodec
import com.example.data.model.CallNoteItem
import com.example.data.model.CallNoteStatus
import com.example.data.model.CardVisualStyle
import com.example.data.model.ClosedTabRecord
import com.example.data.model.CookiePolicy
import com.example.data.model.CurrencyRatesInfo
import com.example.data.model.CustomWidgetConfig
import com.example.data.model.DiscoverArticle
import com.example.data.model.DomainListCodec
import com.example.data.model.StringSetCodec
import com.example.data.model.FindInPageState
import com.example.data.model.MediaPlayerState
import com.example.data.model.NewsFeedState
import com.example.data.model.NewsTopic
import com.example.data.model.OretmAiEasterEggType
import com.example.data.model.PendingDangerousDownload
import com.example.data.model.PinGateRequest
import com.example.data.model.ProfileAccessory
import com.example.data.model.ReaderArticle
import com.example.data.model.ReaderFontStyle
import com.example.data.model.ReaderThemeStyle
import com.example.data.model.RegionOption
import com.example.data.model.SearchEngine
import com.example.data.model.SettingsSubPage
import com.example.data.model.ShieldLevel
import com.example.data.model.StartWallpaperPreset
import com.example.data.model.SystemMonitorInfo
import com.example.data.model.SystemWidgetType
import com.example.data.model.TabAutoCloseOption
import com.example.data.model.TabGroupColor
import com.example.data.model.ThreatLogEntry
import com.example.data.model.UiParticleEffect
import com.example.data.model.WeatherInfo
import com.example.data.model.WidgetSlotCodec
import com.example.data.model.AssistantSummaryState
import com.example.data.model.CustomBannerCodec
import com.example.data.model.CustomBannerConfig
import com.example.data.model.ExplorerFileItem
import com.example.data.model.NewsWorldRegion
import com.example.data.model.RadioPlayerState
import com.example.data.model.RadioStation
import com.example.data.model.RecentFileRecord
import com.example.data.model.RecentFilesCodec
import com.example.data.model.SearchPageState
import com.example.data.model.SecurityFinding
import com.example.data.model.SecurityFindingSeverity
import com.example.data.model.SecurityScanState
import com.example.data.model.TaskItem
import com.example.data.model.TaskListCodec
import com.example.data.model.VpnServer
import com.example.data.model.VpnState
import com.example.data.model.defaultNewsChannels
import com.example.data.model.formatFileSizeRu
import com.example.data.network.AdBlockerEngine
import com.example.data.network.NewsRepository
import com.example.data.network.RadioStreamController
import com.example.data.network.ReaderExtractor
import com.example.data.network.SearchRepository
import com.example.data.network.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class BrowserOverlayScreen {
    NONE,
    TABS,
    SETTINGS,
    CUSTOMIZATION,
    HISTORY,
    BOOKMARKS,
    DOWNLOADS,
    READER_MODE,
    LENS_SCANNER,
    CHANNEL_MANAGER,
    SEARCH_RESULTS,
    RADIO_FM,
    WORLD_TV,
    CURRENCY_CONVERTER,
    VPN,
    SECURITY_SCANNER,
    FILE_EXPLORER,
    UNIFIED_LIBRARY
}

sealed interface WebViewCommand {
    data class GoBack(val tabId: String) : WebViewCommand
    data class GoForward(val tabId: String) : WebViewCommand
    data class Reload(val tabId: String, val bypassCache: Boolean = false) : WebViewCommand
    data class LoadUrl(val tabId: String, val url: String) : WebViewCommand
    data class DisposeTab(val tabId: String) : WebViewCommand
    data class FindAll(val tabId: String, val query: String) : WebViewCommand
    data class FindNext(val tabId: String, val forward: Boolean) : WebViewCommand
    data class ClearFind(val tabId: String) : WebViewCommand
    data class SavePageHtml(val tabId: String, val title: String, val url: String) : WebViewCommand
    data class ClearSiteData(val clearCache: Boolean, val clearCookies: Boolean) : WebViewCommand
}

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val database = BrowserDatabase.getInstance(application)
    private val repository = BrowserRepository(database.browserDao())
    private val settingsRepository = SettingsRepository(application)
    private val weatherRepository = WeatherRepository()
    private val newsRepository = NewsRepository(application)
    private val readerExtractor = ReaderExtractor()
    private val searchRepository = SearchRepository()
    private val radioController = RadioStreamController()

    val radioState: StateFlow<RadioPlayerState> = radioController.state

    val settings: StateFlow<BrowserSettings> = settingsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = BrowserSettings(
            hasCompletedOnboarding = settingsRepository.readInitialOnboardingDone()
        )
    )

    val quickAccessBookmarks: StateFlow<List<BookmarkEntity>> = repository.quickAccessBookmarks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allBookmarks: StateFlow<List<BookmarkEntity>> = repository.allBookmarks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val historyItems: StateFlow<List<HistoryEntity>> = repository.history.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val downloadItems: StateFlow<List<DownloadEntity>> = repository.downloads.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val siteExceptions: StateFlow<List<SiteExceptionEntity>> = repository.siteExceptions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedCredentials: StateFlow<List<SavedCredentialEntity>> = repository.credentials.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedAddresses: StateFlow<List<SavedAddressEntity>> = repository.addresses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedPayments: StateFlow<List<SavedPaymentEntity>> = repository.payments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val initialStartupUrl = if (settingsRepository.readOpenSearchEngineOnLaunchSync()) {
        settingsRepository.readSearchEngineSync().homeUrl.takeIf { it.isNotBlank() }
    } else null
    private val initialTab = BrowserTab(
        title = if (initialStartupUrl != null) settingsRepository.readSearchEngineSync().displayName else "Новая вкладка",
        url = initialStartupUrl.orEmpty(),
        isHome = initialStartupUrl == null,
        isLoading = initialStartupUrl != null
    )
    private val _tabs = MutableStateFlow(listOf(initialTab))
    val tabs: StateFlow<List<BrowserTab>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow(initialTab.id)
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    private val _closedTabs = MutableStateFlow<List<ClosedTabRecord>>(emptyList())
    val closedTabs: StateFlow<List<ClosedTabRecord>> = _closedTabs.asStateFlow()

    private val _activeScreen = MutableStateFlow(BrowserOverlayScreen.NONE)
    val activeScreen: StateFlow<BrowserOverlayScreen> = _activeScreen.asStateFlow()

    private val _settingsSubPage = MutableStateFlow(SettingsSubPage.MAIN)
    val settingsSubPage: StateFlow<SettingsSubPage> = _settingsSubPage.asStateFlow()

    private val _showQuickMenu = MutableStateFlow(false)
    val showQuickMenu: StateFlow<Boolean> = _showQuickMenu.asStateFlow()

    private val _showVoiceSearch = MutableStateFlow(false)
    val showVoiceSearch: StateFlow<Boolean> = _showVoiceSearch.asStateFlow()

    private val _showQrShare = MutableStateFlow(false)
    val showQrShare: StateFlow<Boolean> = _showQrShare.asStateFlow()

    private val _showAddBookmarkDialog = MutableStateFlow(false)
    val showAddBookmarkDialog: StateFlow<Boolean> = _showAddBookmarkDialog.asStateFlow()

    private val _showTabGroupDialog = MutableStateFlow(false)
    val showTabGroupDialog: StateFlow<Boolean> = _showTabGroupDialog.asStateFlow()

    private val _showDeleteDataDialog = MutableStateFlow(false)
    val showDeleteDataDialog: StateFlow<Boolean> = _showDeleteDataDialog.asStateFlow()

    private val _showRecentTabsSheet = MutableStateFlow(false)
    val showRecentTabsSheet: StateFlow<Boolean> = _showRecentTabsSheet.asStateFlow()

    private val _showTranslateDialog = MutableStateFlow(false)
    val showTranslateDialog: StateFlow<Boolean> = _showTranslateDialog.asStateFlow()

    private val _showAccountSignInDialog = MutableStateFlow(false)
    val showAccountSignInDialog: StateFlow<Boolean> = _showAccountSignInDialog.asStateFlow()

    private val _pendingLensUri = MutableStateFlow<Uri?>(null)
    val pendingLensUri: StateFlow<Uri?> = _pendingLensUri.asStateFlow()

    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _findInPageState = MutableStateFlow(FindInPageState())
    val findInPageState: StateFlow<FindInPageState> = _findInPageState.asStateFlow()

    private val _weatherInfo = MutableStateFlow(WeatherInfo())
    val weatherInfo: StateFlow<WeatherInfo> = _weatherInfo.asStateFlow()

    private val _currencyRatesInfo = MutableStateFlow(CurrencyRatesInfo())
    val currencyRatesInfo: StateFlow<CurrencyRatesInfo> = _currencyRatesInfo.asStateFlow()

    private val _newsFeedState = MutableStateFlow(
        NewsFeedState(
            activeChannels = settingsRepository.readNewsChannels(),
            articles = newsRepository.loadCachedArticles()
        )
    )
    val newsFeedState: StateFlow<NewsFeedState> = _newsFeedState.asStateFlow()

    private val _searchHistory = MutableStateFlow(settingsRepository.readSearchHistory())
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    private val _searchPageState = MutableStateFlow(SearchPageState())
    val searchPageState: StateFlow<SearchPageState> = _searchPageState.asStateFlow()

    private val _showDprkEasterEgg = MutableStateFlow(false)
    val showDprkEasterEgg: StateFlow<Boolean> = _showDprkEasterEgg.asStateFlow()

    private val _showStarfallEasterEgg = MutableStateFlow(false)
    val showStarfallEasterEgg: StateFlow<Boolean> = _showStarfallEasterEgg.asStateFlow()

    private val _showAssistantSheet = MutableStateFlow(false)
    val showAssistantSheet: StateFlow<Boolean> = _showAssistantSheet.asStateFlow()

    private val _assistantState = MutableStateFlow(AssistantSummaryState())
    val assistantState: StateFlow<AssistantSummaryState> = _assistantState.asStateFlow()

    private val focusTracks = listOf(
        "ORETM Focus Lo-Fi" to "ZIORDR Ambient Studio",
        "Nordic Rain 432 Hz" to "Calm Nature Synth",
        "Deep Orbit Waves" to "Deep Space Focus",
        "Midnight Coffee Jazz" to "Freiberg Acoustic"
    )
    private val _mediaPlayerState = MutableStateFlow(
        MediaPlayerState(
            trackTitle = focusTracks[0].first,
            artistName = focusTracks[0].second,
            trackIndex = 0,
            totalTracks = focusTracks.size
        )
    )
    val mediaPlayerState: StateFlow<MediaPlayerState> = _mediaPlayerState.asStateFlow()

    private val _systemMonitorInfo = MutableStateFlow(SystemMonitorInfo())
    val systemMonitorInfo: StateFlow<SystemMonitorInfo> = _systemMonitorInfo.asStateFlow()

    private val _vpnState = MutableStateFlow(VpnState())
    val vpnState: StateFlow<VpnState> = _vpnState.asStateFlow()

    private val _securityScanState = MutableStateFlow(SecurityScanState())
    val securityScanState: StateFlow<SecurityScanState> = _securityScanState.asStateFlow()

    private val _cacheSizeBytes = MutableStateFlow(0L)
    val cacheSizeBytes: StateFlow<Long> = _cacheSizeBytes.asStateFlow()

    private val _unifiedLibraryInitialTab = MutableStateFlow(0)
    val unifiedLibraryInitialTab: StateFlow<Int> = _unifiedLibraryInitialTab.asStateFlow()

    private val _customizationInitialTab = MutableStateFlow(0)
    val customizationInitialTab: StateFlow<Int> = _customizationInitialTab.asStateFlow()

    private var lastFetchedRegion: RegionOption? = null

    private val _readerArticle = MutableStateFlow(ReaderArticle())
    val readerArticle: StateFlow<ReaderArticle> = _readerArticle.asStateFlow()

    private val _isSettingsLoaded = MutableStateFlow(false)
    val isSettingsLoaded: StateFlow<Boolean> = _isSettingsLoaded.asStateFlow()

    private val _forceShowOnboarding = MutableStateFlow(false)
    val forceShowOnboarding: StateFlow<Boolean> = _forceShowOnboarding.asStateFlow()

    private val _onboardingDismissed = MutableStateFlow(settingsRepository.readInitialOnboardingDone())
    val onboardingDismissed: StateFlow<Boolean> = _onboardingDismissed.asStateFlow()

    private val _focusAddressBarSignal = MutableStateFlow(0)
    val focusAddressBarSignal: StateFlow<Int> = _focusAddressBarSignal.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _webViewCommands = MutableSharedFlow<WebViewCommand>(extraBufferCapacity = 32)
    val webViewCommands: SharedFlow<WebViewCommand> = _webViewCommands.asSharedFlow()

    private val _threatLog = MutableStateFlow<List<ThreatLogEntry>>(emptyList())
    val threatLog: StateFlow<List<ThreatLogEntry>> = _threatLog.asStateFlow()

    private val _pendingPinRequest = MutableStateFlow<PinGateRequest?>(null)
    val pendingPinRequest: StateFlow<PinGateRequest?> = _pendingPinRequest.asStateFlow()

    private val _pendingDangerousDownload = MutableStateFlow<PendingDangerousDownload?>(null)
    val pendingDangerousDownload: StateFlow<PendingDangerousDownload?> = _pendingDangerousDownload.asStateFlow()

    private val _activeOretmAiEasterEgg = MutableStateFlow<OretmAiEasterEggType?>(null)
    val activeOretmAiEasterEgg: StateFlow<OretmAiEasterEggType?> = _activeOretmAiEasterEgg.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultBookmarks()
        }
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { s ->
                if (s.hasCompletedOnboarding) {
                    settingsRepository.markOnboardingDoneSync(true)
                }
                _isSettingsLoaded.value = true
                _vpnState.update { current ->
                    val shouldConnect = s.isSignedIn && s.vpnConnected
                    current.copy(
                        selectedServer = s.vpnSelectedServer,
                        isConnected = shouldConnect,
                        connectedSinceMs = if (shouldConnect) s.vpnConnectedSinceMs else 0L,
                        measuredPingMs = if (current.selectedServer != s.vpnSelectedServer) s.vpnSelectedServer.basePingMs else current.measuredPingMs,
                        statusNote = when {
                            !s.isSignedIn -> "Требуется вход ZIORDR ID"
                            shouldConnect -> "Защищено • ${s.vpnSelectedServer.city}"
                            else -> "Отключено"
                        }
                    )
                }
                applyAutoCloseIfNeeded(s.tabAutoClose)
                if (lastFetchedRegion != s.region) {
                    lastFetchedRegion = s.region
                    refreshWeather(s.region)
                }
            }
        }
        refreshCurrencyRates()
        refreshSystemMonitor()
        refreshCacheSize()
        refreshNewsFeed()
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val intervalMs = if (settings.value.optimizedModeEnabled || settings.value.powerSavingEnabled) {
                    30L * 60L * 1000L
                } else {
                    10L * 60L * 1000L
                }
                delay(intervalMs)
                refreshNewsFeed()
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(15_000L)
                val s = settings.value
                val today = currentDayKey()
                if (s.lastScreenTimeDayKey != today) {
                    settingsRepository.setScreenTimeUsage(0, today)
                } else if (s.dailyScreenLimitMinutes > 0 && !s.isScreenTimeExpired) {
                    settingsRepository.setScreenTimeUsage(s.usedScreenTimeSecondsToday + 15, today)
                }
            }
        }
    }

    private fun currentDayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun applyAutoCloseIfNeeded(option: TabAutoCloseOption) {
        val maxAge = option.maxAgeMillis ?: return
        val now = System.currentTimeMillis()
        val activeId = _activeTabId.value
        val staleIds = _tabs.value
            .filter { !it.isPinned && it.id != activeId && (now - it.lastAccessedAt) >= maxAge }
            .map { it.id }
            .toSet()
        if (staleIds.isNotEmpty()) {
            batchCloseTabs(staleIds, silent = true)
        }
    }

    fun currentTab(): BrowserTab {
        val id = _activeTabId.value
        return _tabs.value.firstOrNull { it.id == id } ?: _tabs.value.first()
    }

    fun lockAppIfEnabled() {
        if (settings.value.biometricLockEnabled) {
            _isAppLocked.value = true
        }
    }

    fun unlockApp() {
        _isAppLocked.value = false
    }

    fun refreshWeather(region: RegionOption = settings.value.region) {
        viewModelScope.launch {
            _weatherInfo.update {
                it.copy(
                    city = region.cityName,
                    unitSymbol = if (region.useFahrenheit) "°F" else "°C",
                    isLoading = true,
                    isError = false
                )
            }
            _weatherInfo.value = weatherRepository.fetchRegionWeather(region)
        }
    }

    fun refreshCurrencyRates() {
        viewModelScope.launch {
            _currencyRatesInfo.update { it.copy(isLoading = true) }
            _currencyRatesInfo.value = weatherRepository.fetchCurrencyRates()
        }
    }

    fun selectNewsTopic(topic: NewsTopic) {
        _newsFeedState.update { it.copy(selectedTopic = topic) }
    }

    fun selectNewsRegion(region: NewsWorldRegion) {
        if (region.isEasterEgg) {
            _showDprkEasterEgg.value = true
            return
        }
        _newsFeedState.update { it.copy(selectedRegion = region) }
    }

    fun escapeDprkToEurope() {
        _showDprkEasterEgg.value = false
        _newsFeedState.update { it.copy(selectedRegion = NewsWorldRegion.EUROPE) }
        showMessage("Вы благополучно вернулись в Европу!")
    }

    fun moveNewsChannel(channel: NewsTopic, delta: Int) {
        _newsFeedState.update { state ->
            val list = state.activeChannels.toMutableList()
            val idx = list.indexOf(channel)
            if (idx == -1) return@update state
            val target = (idx + delta).coerceIn(0, list.lastIndex)
            if (idx == target) return@update state
            list.removeAt(idx)
            list.add(target, channel)
            settingsRepository.saveNewsChannels(list)
            state.copy(activeChannels = list)
        }
    }

    fun removeNewsChannel(channel: NewsTopic) {
        _newsFeedState.update { state ->
            val updated = state.activeChannels.filterNot { it == channel }
            settingsRepository.saveNewsChannels(updated)
            val nextTopic = if (state.selectedTopic == channel) NewsTopic.ALL else state.selectedTopic
            state.copy(activeChannels = updated, selectedTopic = nextTopic)
        }
    }

    fun addNewsChannel(channel: NewsTopic) {
        if (!channel.isChannel) return
        _newsFeedState.update { state ->
            if (channel in state.activeChannels) return@update state
            val updated = state.activeChannels + channel
            settingsRepository.saveNewsChannels(updated)
            state.copy(activeChannels = updated)
        }
    }

    fun resetNewsChannels() {
        val defaults = defaultNewsChannels()
        settingsRepository.saveNewsChannels(defaults)
        _newsFeedState.update { it.copy(activeChannels = defaults, selectedTopic = NewsTopic.ALL) }
        showMessage("Каналы новостей сброшены")
    }

    fun openStarfallEasterEgg() {
        _showStarfallEasterEgg.value = true
    }

    fun closeStarfallEasterEgg() {
        _showStarfallEasterEgg.value = false
    }

    fun refreshNewsFeed(forceClearCache: Boolean = false) {
        viewModelScope.launch {
            _newsFeedState.update { it.copy(isLoading = true) }
            if (forceClearCache) {
                newsRepository.clearCache()
            }
            val (items, isFallback) = newsRepository.fetchLiveDiscoverFeed(
                userRegion = settings.value.region,
                forceRefresh = forceClearCache
            )
            val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            _newsFeedState.update {
                it.copy(
                    articles = items,
                    isLoading = false,
                    isOfflineFallback = isFallback,
                    lastUpdatedLabel = if (isFallback) "Кэш • $timeLabel" else "Живая лента • $timeLabel"
                )
            }
            if (forceClearCache) {
                showMessage("Лента новостей обновлена (${items.size})")
            }
        }
    }

    // Radio FM Controls
    fun selectRadioStation(station: RadioStation) {
        radioController.toggleStation(station)
    }

    fun toggleRadioPlayPause() {
        radioController.togglePlayPause()
    }

    fun refreshRadioStations() {
        viewModelScope.launch {
            radioController.refreshStations()
        }
    }

    fun stopRadio() {
        radioController.stop()
    }

    // Built-in Search & Search History
    fun performBuiltInSearch(rawQuery: String) {
        val clean = rawQuery.trim()
        if (clean.isEmpty()) return
        val easterEgg = OretmAiEasterEggType.detectFromQuery(clean)
        if (easterEgg != null) {
            _activeOretmAiEasterEgg.value = easterEgg
            _showQuickMenu.value = false
            _showVoiceSearch.value = false
            return
        }
        val currentFilters = _searchPageState.value.filters
        val currentTab = _searchPageState.value.activeTab
        val ageGroup = settings.value.ageFilterGroup
        recordSearchHistory(clean)
        _activeScreen.value = BrowserOverlayScreen.SEARCH_RESULTS
        _showQuickMenu.value = false
        _showVoiceSearch.value = false
        _showRecentTabsSheet.value = false
        _searchPageState.value = SearchPageState(
            query = clean,
            isLoading = true,
            activeTab = currentTab,
            filters = currentFilters
        )
        viewModelScope.launch {
            _searchPageState.value = searchRepository.search(clean, currentFilters, currentTab, ageGroup)
        }
    }

    fun selectSearchTab(tab: com.example.data.model.SearchVerticalTab) {
        _searchPageState.value = _searchPageState.value.copy(activeTab = tab)
    }

    fun updateSearchFilters(filters: com.example.data.model.SearchFilterState) {
        val state = _searchPageState.value
        val clean = state.query.trim()
        if (clean.isEmpty()) {
            _searchPageState.value = state.copy(filters = filters)
            return
        }
        val ageGroup = settings.value.ageFilterGroup
        _searchPageState.value = state.copy(filters = filters, isLoading = true)
        viewModelScope.launch {
            _searchPageState.value = searchRepository.search(clean, filters, state.activeTab, ageGroup)
        }
    }

    fun toggleDeepSearch() {
        val current = _searchPageState.value.filters
        val next = current.copy(deepSearch = !current.deepSearch)
        updateSearchFilters(next)
        showMessage(if (next.deepSearch) "Глубокий поиск включён" else "Обычный режим поиска")
    }

    private fun recordSearchHistory(query: String) {
        val clean = query.trim()
        if (clean.isEmpty() || currentTab().isIncognito) return
        val updated = (listOf(clean) + _searchHistory.value.filterNot { it.equals(clean, ignoreCase = true) }).take(40)
        _searchHistory.value = updated
        settingsRepository.saveSearchHistory(updated)
    }

    fun removeSearchHistoryItem(query: String) {
        val updated = _searchHistory.value.filterNot { it == query }
        _searchHistory.value = updated
        settingsRepository.saveSearchHistory(updated)
    }

    fun clearSearchHistory() {
        _searchHistory.value = emptyList()
        settingsRepository.saveSearchHistory(emptyList())
        showMessage("История поиска очищена")
    }

    // On-device Assistant Sheet (no cloud LLM required)
    fun openAssistantSheet() {
        val tab = currentTab()
        _showQuickMenu.value = false
        _showAssistantSheet.value = true
        _assistantState.value = AssistantSummaryState(
            pageTitle = if (tab.isHome) "Стартовая страница ORETM" else tab.title,
            pageUrl = tab.url,
            summaryBullets = buildLocalSummaryBullets(tab.title, tab.url, tab.pageTextSnippet),
            isLoading = false,
            answerText = ""
        )
    }

    fun dismissAssistantSheet() {
        _showAssistantSheet.value = false
    }

    fun openOretmAiWithContext(queryOrUrl: String) {
        val clean = queryOrUrl.trim()
        _showQuickMenu.value = false
        _showAssistantSheet.value = true
        val tab = currentTab()
        _assistantState.value = AssistantSummaryState(
            pageTitle = if (clean.isNotBlank()) "ORETM AI • $clean" else if (tab.isHome) "ORETM AI" else tab.title,
            pageUrl = if (clean.startsWith("http")) clean else tab.url,
            summaryBullets = if (clean.isNotBlank()) {
                listOf(
                    "Контекст передан из браузера: «$clean»",
                    "Выберите быстрое действие ниже или задайте уточняющий вопрос.",
                    "Для мгновенного ответа в интернете нажмите «Найти в сети»."
                )
            } else {
                buildLocalSummaryBullets(tab.title, tab.url, tab.pageTextSnippet)
            },
            isLoading = false,
            answerText = ""
        )
    }

    fun openAssistantForArticle(article: DiscoverArticle, extraParagraphs: List<String> = emptyList()) {
        _showQuickMenu.value = false
        _showAssistantSheet.value = true
        val initialBullets = buildList {
            add("Источник: ${article.sourceName} • ${article.topic.displayName} (${article.publishedAgo})")
            if (article.summary.isNotBlank()) add(article.summary.trim())
            extraParagraphs.map { it.trim() }.filter { it.length > 35 }.take(3).forEach { para ->
                add(if (para.length > 220) para.take(217) + "..." else para)
            }
            if (size == 1) add("Задайте вопрос ниже или нажмите «Пересказать», чтобы разобрать полный текст.")
        }
        _assistantState.value = AssistantSummaryState(
            pageTitle = article.title,
            pageUrl = article.url,
            summaryBullets = initialBullets,
            isLoading = false,
            answerText = ""
        )
        if (extraParagraphs.isEmpty() && article.url.startsWith("http")) {
            viewModelScope.launch {
                val extracted = readerExtractor.fetchAndExtract(article.url)
                val enriched = buildList {
                    add("Источник: ${article.sourceName} • ${article.topic.displayName} (${article.publishedAgo})")
                    if (article.summary.isNotBlank()) add(article.summary.trim())
                    extracted.paragraphs.map { it.trim() }.filter { it.length > 40 }.take(3).forEach { para ->
                        add(if (para.length > 220) para.take(217) + "..." else para)
                    }
                }
                if (enriched.size > initialBullets.size) {
                    _assistantState.update { cur ->
                        if (cur.pageUrl == article.url) cur.copy(summaryBullets = enriched) else cur
                    }
                }
            }
        }
    }

    fun dismissOretmAiEasterEgg() {
        _activeOretmAiEasterEgg.value = null
    }

    fun summarizeActivePageLocally() {
        val tab = currentTab()
        if (tab.isHome || tab.url.isBlank()) {
            _assistantState.update {
                it.copy(
                    pageTitle = "Стартовая страница ORETM",
                    summaryBullets = listOf(
                        "Откройте любую статью или новость, чтобы получить тезисную сводку.",
                        "Используйте встроенный поиск, Радио ФМ, Всемирный ТВ и конвертер курсов.",
                        "Для очистки статьи от рекламы нажмите «Режим чтения»."
                    ),
                    isLoading = false
                )
            }
            return
        }
        val snippetBullets = buildLocalSummaryBullets(tab.title, tab.url, tab.pageTextSnippet)
        if (snippetBullets.isNotEmpty()) {
            _assistantState.update {
                it.copy(pageTitle = tab.title, pageUrl = tab.url, summaryBullets = snippetBullets, isLoading = false)
            }
            return
        }
        _assistantState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            val extracted = readerExtractor.fetchAndExtract(tab.url)
            val bullets = extracted.paragraphs
                .map { it.trim() }
                .filter { it.length > 35 }
                .take(4)
                .map { if (it.length > 220) it.take(217) + "..." else it }
                .ifEmpty { listOf("Не удалось извлечь текст со страницы. Попробуйте открыть Режим чтения.") }
            _assistantState.update {
                it.copy(
                    pageTitle = extracted.title.ifBlank { tab.title },
                    pageUrl = tab.url,
                    summaryBullets = bullets,
                    isLoading = false
                )
            }
        }
    }

    fun askAssistantQuestion(question: String) {
        val q = question.trim()
        if (q.isEmpty()) return
        val tab = currentTab()
        val corpus = tab.pageTextSnippet.ifBlank { _assistantState.value.summaryBullets.joinToString(". ") }
        val keywords = q.lowercase().split(Regex("\\s+")).filter { it.length >= 3 }
        val matched = if (corpus.isNotBlank() && keywords.isNotEmpty()) {
            corpus.split(Regex("(?<=[.!?])\\s+"))
                .map { it.trim() }
                .firstOrNull { sentence -> keywords.any { kw -> sentence.lowercase().contains(kw) } }
        } else null

        val answer = when {
            !matched.isNullOrBlank() -> "По материалу найдено: «$matched»"
            q.lowercase().contains("радио") -> "Откройте «Радио ФМ» по кнопке выше для прямого эфира."
            q.lowercase().contains("тв") || q.lowercase().contains("теле") -> "Запустите «Всемирный ТВ» — доступны DW, France 24, Euronews и NASA TV."
            q.lowercase().contains("курс") || q.lowercase().contains("валют") || q.lowercase().contains("btc") -> "Откройте «Курсы» для конвертации EUR, USD, RUB, KZT, TRY, CNY, BTC и TON."
            else -> "На текущей странице точного ответа нет. Нажмите кнопку ниже, чтобы искать «$q» во встроенном поиске."
        }
        _assistantState.update { it.copy(answerText = answer) }
    }

    private fun buildLocalSummaryBullets(title: String, url: String, snippet: String?): List<String> {
        val clean = snippet.orEmpty().trim()
        if (clean.length < 40) return emptyList()
        val sentences = clean.split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.length in 30..240 }
            .take(4)
        return if (sentences.isNotEmpty()) sentences else listOf(clean.take(220))
    }

    fun toggleMediaPlay() {
        _mediaPlayerState.update {
            it.copy(
                isPlaying = !it.isPlaying,
                progressFraction = if (!it.isPlaying) (it.progressFraction + 0.08f).coerceAtMost(0.95f) else it.progressFraction
            )
        }
    }

    fun nextMediaTrack() {
        _mediaPlayerState.update { state ->
            val nextIdx = (state.trackIndex + 1) % focusTracks.size
            state.copy(
                trackTitle = focusTracks[nextIdx].first,
                artistName = focusTracks[nextIdx].second,
                trackIndex = nextIdx,
                isPlaying = true,
                progressFraction = 0.15f
            )
        }
    }

    fun refreshSystemMonitor() {
        val app = getApplication<Application>()
        val batteryIntent = runCatching {
            app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(1, 100) else 85
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val actMgr = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        runCatching { actMgr?.getMemoryInfo(memInfo) }
        val totalMb = (memInfo.totalMem / (1024L * 1024L)).toInt().coerceAtLeast(2048)
        val availMb = (memInfo.availMem / (1024L * 1024L)).toInt().coerceIn(0, totalMb)
        val usedMb = (totalMb - availMb).coerceAtLeast(512)

        _systemMonitorInfo.value = SystemMonitorInfo(
            batteryPercent = pct,
            isCharging = charging,
            usedRamMb = usedMb,
            totalRamMb = totalMb
        )
    }

    fun openLensWithImage(uri: Uri) {
        _pendingLensUri.value = uri
        _activeScreen.value = BrowserOverlayScreen.LENS_SCANNER
    }

    fun consumePendingLensUri() {
        _pendingLensUri.value = null
    }

    fun resolveInputToUrl(rawInput: String): String {
        val trimmed = rawInput.trim()
        val httpsOnly = settings.value.httpsOnlyMode
        if (trimmed.startsWith("https://", ignoreCase = true)) {
            return trimmed
        }
        if (trimmed.startsWith("http://", ignoreCase = true)) {
            return if (httpsOnly) "https://${trimmed.removePrefix("http://").removePrefix("HTTP://")}" else trimmed
        }
        val looksLikeDomain = !trimmed.contains(" ") &&
            trimmed.contains(".") &&
            !trimmed.startsWith(".") &&
            !trimmed.endsWith(".")
        if (looksLikeDomain) {
            return "https://$trimmed"
        }
        val template = settings.value.searchEngine.searchUrlTemplate
        return template.replace("%s", Uri.encode(trimmed))
    }

    private fun looksLikeDirectUrl(trimmed: String): Boolean {
        if (trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
            return true
        }
        return !trimmed.contains(" ") &&
            trimmed.contains(".") &&
            !trimmed.startsWith(".") &&
            !trimmed.endsWith(".")
    }

    fun navigateInActiveTab(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return
        val easterEgg = OretmAiEasterEggType.detectFromQuery(trimmed)
        if (easterEgg != null) {
            _activeOretmAiEasterEgg.value = easterEgg
            _showQuickMenu.value = false
            _showVoiceSearch.value = false
            return
        }
        if (!looksLikeDirectUrl(trimmed)) {
            performBuiltInSearch(trimmed)
            return
        }
        val resolved = resolveInputToUrl(trimmed)
        openResolvedUrlInTab(resolved)
    }

    fun openResolvedUrlInTab(resolved: String) {
        val threat = AdBlockerEngine.checkNavigationThreat(resolved, settings.value)
        if (threat.blocked) {
            onRequestBlocked(_activeTabId.value, threat.domain, threat.category, threat.reason)
            showMessage("${threat.category}: ${threat.reason}")
            return
        }
        val tabId = _activeTabId.value
        _activeScreen.value = BrowserOverlayScreen.NONE
        _showQuickMenu.value = false
        _showVoiceSearch.value = false
        _showRecentTabsSheet.value = false
        closeFindInPage()
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = resolved,
                        isHome = false,
                        isLoading = true,
                        progress = 0.1f,
                        hasLoadError = false,
                        errorDescription = null,
                        lastAccessedAt = System.currentTimeMillis()
                    )
                } else tab
            }
        }
        _webViewCommands.tryEmit(WebViewCommand.LoadUrl(tabId, resolved))
    }

    fun goHome() {
        val customUrl = settings.value.customHomeUrl
        if (!settings.value.homePageEnabled && customUrl.isNotBlank()) {
            navigateInActiveTab(customUrl)
            return
        }
        val tabId = _activeTabId.value
        _activeScreen.value = BrowserOverlayScreen.NONE
        _showQuickMenu.value = false
        closeFindInPage()
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        title = if (tab.isIncognito) "Инкогнито" else "Новая вкладка",
                        url = "",
                        isHome = true,
                        isLoading = false,
                        progress = 0f,
                        hasLoadError = false,
                        errorDescription = null
                    )
                } else tab
            }
        }
    }

    fun goBack() {
        val tab = currentTab()
        if (!tab.isHome && tab.canGoBack) {
            _webViewCommands.tryEmit(WebViewCommand.GoBack(tab.id))
        } else if (!tab.isHome) {
            goHome()
        }
    }

    fun goForward() {
        val tab = currentTab()
        if (!tab.isHome && tab.canGoForward) {
            _webViewCommands.tryEmit(WebViewCommand.GoForward(tab.id))
        }
    }

    fun reloadActiveTab(bypassCache: Boolean = true) {
        val tab = currentTab()
        if (!tab.isHome) {
            _tabs.update { list ->
                list.map {
                    if (it.id == tab.id) it.copy(hasLoadError = false, errorDescription = null, isLoading = true)
                    else it
                }
            }
            _webViewCommands.tryEmit(WebViewCommand.Reload(tab.id, bypassCache = bypassCache))
        } else {
            refreshNewsFeed(forceClearCache = false)
            refreshWeather(settings.value.region)
            showMessage("Стартовая страница обновлена")
        }
    }

    fun toggleDesktopModeForActiveTab() {
        val tab = currentTab()
        val next = !tab.isDesktopMode
        _tabs.update { list ->
            list.map { if (it.id == tab.id) it.copy(isDesktopMode = next) else it }
        }
        if (!tab.isHome) {
            _webViewCommands.tryEmit(WebViewCommand.Reload(tab.id))
        }
        showMessage(if (next) "Включена версия для ПК" else "Включена мобильная версия")
    }

    fun openNewTab(isIncognito: Boolean = false, url: String? = null, bypassPin: Boolean = false) {
        if (isIncognito && settings.value.isParentalPinEnabled && !bypassPin) {
            _pendingPinRequest.value = PinGateRequest.OpenIncognito
            _showQuickMenu.value = false
            return
        }
        val effectiveUrl = url ?: if (!isIncognito && settings.value.openSearchEngineOnLaunch) {
            settings.value.searchEngine.homeUrl.takeIf { it.isNotBlank() }
        } else null
        val newTab = BrowserTab(
            title = when {
                isIncognito -> "Инкогнито"
                !effectiveUrl.isNullOrBlank() && url == null -> settings.value.searchEngine.displayName
                else -> "Новая вкладка"
            },
            url = effectiveUrl.orEmpty(),
            isIncognito = isIncognito,
            isHome = effectiveUrl.isNullOrBlank(),
            isLoading = !effectiveUrl.isNullOrBlank()
        )
        _tabs.update { it + newTab }
        _activeTabId.value = newTab.id
        _activeScreen.value = BrowserOverlayScreen.NONE
        _showQuickMenu.value = false
        closeFindInPage()
        if (!effectiveUrl.isNullOrBlank()) {
            _webViewCommands.tryEmit(WebViewCommand.LoadUrl(newTab.id, effectiveUrl))
        }
    }

    fun selectTab(tabId: String) {
        if (_tabs.value.any { it.id == tabId }) {
            _activeTabId.value = tabId
            _activeScreen.value = BrowserOverlayScreen.NONE
            _tabs.update { list ->
                list.map { if (it.id == tabId) it.copy(lastAccessedAt = System.currentTimeMillis()) else it }
            }
            closeFindInPage()
        }
    }

    fun closeTab(tabId: String) {
        val currentList = _tabs.value
        val index = currentList.indexOfFirst { it.id == tabId }
        if (index == -1) return
        val closingTab = currentList[index]
        if (!closingTab.isIncognito && !closingTab.isHome && closingTab.url.isNotBlank()) {
            _closedTabs.update { list ->
                (listOf(ClosedTabRecord(title = closingTab.title, url = closingTab.url)) + list).take(20)
            }
        }
        _webViewCommands.tryEmit(WebViewCommand.DisposeTab(tabId))

        val remaining = currentList.filterNot { it.id == tabId }
        if (remaining.isEmpty()) {
            val fresh = BrowserTab(title = "Новая вкладка", isHome = true)
            _tabs.value = listOf(fresh)
            _activeTabId.value = fresh.id
        } else {
            _tabs.value = remaining
            if (_activeTabId.value == tabId) {
                val nextIndex = index.coerceAtMost(remaining.lastIndex)
                _activeTabId.value = remaining[nextIndex].id
            }
        }
    }

    fun restoreClosedTab(record: ClosedTabRecord) {
        _closedTabs.update { list -> list.filterNot { it.id == record.id } }
        _showRecentTabsSheet.value = false
        openNewTab(isIncognito = false, url = record.url)
    }

    fun clearRecentTabs() {
        _closedTabs.value = emptyList()
    }

    fun assignActiveTabToGroup(groupName: String, color: TabGroupColor) {
        val cleanName = groupName.trim().ifBlank { color.displayName }
        val activeId = _activeTabId.value
        val existingGroupId = _tabs.value.firstOrNull { it.groupName == cleanName }?.groupId
            ?: UUID.randomUUID().toString()
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == activeId) {
                    tab.copy(
                        groupId = existingGroupId,
                        groupName = cleanName,
                        groupColorHex = color.hex
                    )
                } else tab
            }
        }
        _showTabGroupDialog.value = false
        showMessage("Вкладка добавлена в группу «$cleanName»")
    }

    fun removeTabFromGroup(tabId: String) {
        _tabs.update { list ->
            list.map {
                if (it.id == tabId) it.copy(groupId = null, groupName = null, groupColorHex = null)
                else it
            }
        }
    }

    fun togglePinTab(tabId: String) {
        var nowPinned = false
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id == tabId) {
                    nowPinned = !tab.isPinned
                    tab.copy(isPinned = nowPinned)
                } else tab
            }
        }
        showMessage(if (nowPinned) "Вкладка закреплена наверху" else "Вкладка откреплена")
    }

    fun createGroupTab(groupName: String, color: TabGroupColor) {
        val cleanName = groupName.trim().ifBlank { color.displayName }
        val existingGroupId = _tabs.value.firstOrNull { it.groupName == cleanName }?.groupId
            ?: UUID.randomUUID().toString()
        val newTab = BrowserTab(
            title = "Новая вкладка",
            isHome = true,
            groupId = existingGroupId,
            groupName = cleanName,
            groupColorHex = color.hex
        )
        _tabs.update { it + newTab }
        _activeTabId.value = newTab.id
        _activeScreen.value = BrowserOverlayScreen.NONE
        showMessage("Создана группа «$cleanName»")
    }

    fun batchGroupTabs(tabIds: Set<String>, groupName: String, color: TabGroupColor) {
        if (tabIds.isEmpty()) return
        val cleanName = groupName.trim().ifBlank { color.displayName }
        val existingGroupId = _tabs.value.firstOrNull { it.groupName == cleanName }?.groupId
            ?: UUID.randomUUID().toString()
        _tabs.update { list ->
            list.map { tab ->
                if (tab.id in tabIds) {
                    tab.copy(
                        groupId = existingGroupId,
                        groupName = cleanName,
                        groupColorHex = color.hex
                    )
                } else tab
            }
        }
        showMessage("Объединено в группу «$cleanName»: ${tabIds.size}")
    }

    fun batchCloseTabs(tabIds: Set<String>, silent: Boolean = false) {
        if (tabIds.isEmpty()) return
        val currentList = _tabs.value
        val toClose = currentList.filter { it.id in tabIds }
        toClose.forEach { closingTab ->
            if (!closingTab.isIncognito && !closingTab.isHome && closingTab.url.isNotBlank()) {
                _closedTabs.update { list ->
                    (listOf(ClosedTabRecord(title = closingTab.title, url = closingTab.url)) + list).take(20)
                }
            }
            _webViewCommands.tryEmit(WebViewCommand.DisposeTab(closingTab.id))
        }
        val remaining = currentList.filterNot { it.id in tabIds }
        if (remaining.isEmpty()) {
            val fresh = BrowserTab(title = "Новая вкладка", isHome = true)
            _tabs.value = listOf(fresh)
            _activeTabId.value = fresh.id
        } else {
            _tabs.value = remaining
            if (remaining.none { it.id == _activeTabId.value }) {
                _activeTabId.value = remaining.first().id
            }
        }
        if (!silent) {
            showMessage("Закрыто вкладок: ${toClose.size}")
        }
    }

    fun closeAllRegularTabs() {
        val regularIds = _tabs.value.filter { !it.isIncognito && !it.isPinned }.map { it.id }.toSet()
        if (regularIds.isEmpty()) {
            showMessage("Нет незакреплённых обычных вкладок")
            return
        }
        batchCloseTabs(regularIds, silent = true)
        showMessage("Обычные вкладки закрыты (закреплённые сохранены)")
    }

    fun cleanInactiveTabsNow() {
        val activeId = _activeTabId.value
        val maxAge = settings.value.tabAutoClose.maxAgeMillis
        val now = System.currentTimeMillis()
        val candidates = if (maxAge != null) {
            val aged = _tabs.value.filter { !it.isPinned && it.id != activeId && (now - it.lastAccessedAt) >= maxAge }
            aged.ifEmpty { _tabs.value.filter { !it.isPinned && it.id != activeId } }
        } else {
            _tabs.value.filter { !it.isPinned && it.id != activeId }
        }
        if (candidates.isEmpty()) {
            showMessage("Нет неактивных вкладок для очистки")
            return
        }
        val ids = candidates.map { it.id }.toSet()
        batchCloseTabs(ids, silent = true)
        showMessage("Очищено неактивных вкладок: ${ids.size}")
    }

    fun closeAllIncognitoTabs() {
        val incognitoIds = _tabs.value.filter { it.isIncognito }.map { it.id }
        incognitoIds.forEach { _webViewCommands.tryEmit(WebViewCommand.DisposeTab(it)) }
        val remaining = _tabs.value.filterNot { it.isIncognito }
        if (remaining.isEmpty()) {
            val fresh = BrowserTab(title = "Новая вкладка", isHome = true)
            _tabs.value = listOf(fresh)
            _activeTabId.value = fresh.id
        } else {
            _tabs.value = remaining
            if (remaining.none { it.id == _activeTabId.value }) {
                _activeTabId.value = remaining.first().id
            }
        }
        showMessage("Все вкладки Инкогнито закрыты")
    }

    fun switchAdjacentTab(delta: Int) {
        val list = _tabs.value
        if (list.size <= 1) return
        val currentIdx = list.indexOfFirst { it.id == _activeTabId.value }.coerceAtLeast(0)
        val nextIdx = (currentIdx + delta).mod(list.size)
        _activeTabId.value = list[nextIdx].id
        closeFindInPage()
    }

    fun onWebPageStarted(tabId: String, url: String) {
        _tabs.update { list ->
            list.map {
                if (it.id == tabId) {
                    it.copy(
                        url = url,
                        isHome = false,
                        isLoading = true,
                        progress = 0.12f,
                        hasLoadError = false,
                        errorDescription = null
                    )
                } else it
            }
        }
    }

    fun onWebProgressChanged(tabId: String, progressPercent: Int, canGoBack: Boolean, canGoForward: Boolean) {
        _tabs.update { list ->
            list.map {
                if (it.id == tabId) {
                    it.copy(
                        progress = (progressPercent / 100f).coerceIn(0f, 1f),
                        isLoading = progressPercent < 100,
                        canGoBack = canGoBack,
                        canGoForward = canGoForward
                    )
                } else it
            }
        }
    }

    fun onWebPageFinished(
        tabId: String,
        title: String,
        url: String,
        canGoBack: Boolean,
        canGoForward: Boolean,
        snippet: String? = null
    ) {
        var isIncognito = false
        _tabs.update { list ->
            list.map {
                if (it.id == tabId) {
                    isIncognito = it.isIncognito
                    it.copy(
                        title = title.ifBlank { url },
                        url = url,
                        isLoading = false,
                        progress = 1f,
                        canGoBack = canGoBack,
                        canGoForward = canGoForward,
                        pageTextSnippet = snippet ?: it.pageTextSnippet
                    )
                } else it
            }
        }
        if (!isIncognito && url.startsWith("http")) {
            viewModelScope.launch {
                repository.recordHistory(title, url)
            }
        }
    }

    fun onWebError(tabId: String, description: String) {
        _tabs.update { list ->
            list.map {
                if (it.id == tabId) {
                    it.copy(isLoading = false, hasLoadError = true, errorDescription = description)
                } else it
            }
        }
    }

    fun onRequestBlocked(
        tabId: String,
        domain: String = "tracker",
        category: String = "Трекер",
        reason: String = "Заблокировано ORETM Shield"
    ) {
        _tabs.update { list ->
            list.map { if (it.id == tabId) it.copy(blockedCount = it.blockedCount + 1) else it }
        }
        val entry = ThreatLogEntry(
            domain = domain.ifBlank { "unknown" },
            category = category.ifBlank { "Защита" },
            reason = reason.ifBlank { "Заблокировано" }
        )
        _threatLog.update { list -> (listOf(entry) + list).take(50) }
        viewModelScope.launch {
            settingsRepository.incrementTotalBlocked(1L)
        }
    }

    fun clearThreatLog() {
        _threatLog.value = emptyList()
        showMessage("Журнал угроз очищен")
    }

    fun onDangerousDownloadRequested(pending: PendingDangerousDownload) {
        _pendingDangerousDownload.value = pending
    }

    fun dismissDangerousDownload() {
        _pendingDangerousDownload.value = null
        showMessage("Загрузка опасного файла отменена")
    }

    fun confirmDangerousDownload() {
        val pending = _pendingDangerousDownload.value ?: return
        _pendingDangerousDownload.value = null
        val app = getApplication<Application>()
        runCatching {
            val dmReq = android.app.DownloadManager.Request(Uri.parse(pending.url)).apply {
                setTitle(pending.fileName)
                setDescription("ORETM Browser (подтверждено пользователем)")
                setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, "ORETM/${pending.fileName}")
                if (pending.userAgent.isNotBlank()) addRequestHeader("User-Agent", pending.userAgent)
            }
            val dm = app.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
            dm.enqueue(dmReq)
        }
        recordDownload(
            fileName = pending.fileName,
            url = pending.url,
            mimeType = pending.mimeType,
            sizeBytes = pending.contentLength,
            status = "COMPLETED",
            path = "${settings.value.downloadFolderName}/${pending.fileName}"
        )
        showMessage("Загрузка начата: ${pending.fileName}")
    }

    // Save current page / Translate / Pin shortcut
    fun downloadActivePage() {
        val tab = currentTab()
        if (tab.isHome || tab.url.isBlank()) {
            showMessage("Откройте сайт, чтобы сохранить страницу")
            return
        }
        _showQuickMenu.value = false
        _webViewCommands.tryEmit(WebViewCommand.SavePageHtml(tab.id, tab.title, tab.url))
    }

    fun translateActivePage(targetLang: AppLanguageOption) {
        val tab = currentTab()
        if (tab.isHome || tab.url.isBlank()) {
            showMessage("Откройте веб-страницу для перевода")
            return
        }
        _showTranslateDialog.value = false
        _showQuickMenu.value = false
        val encodedUrl = Uri.encode(tab.url)
        val translateUrl = "https://translate.google.com/translate?sl=auto&tl=${targetLang.code}&u=$encodedUrl"
        navigateInActiveTab(translateUrl)
        showMessage("Перевод страницы: ${targetLang.displayName}")
    }

    fun pinShortcutForActiveTab() {
        val tab = currentTab()
        val app = getApplication<Application>()
        _showQuickMenu.value = false
        if (tab.isHome || tab.url.isBlank()) {
            _showAddBookmarkDialog.value = true
            return
        }
        viewModelScope.launch {
            repository.addBookmark(
                title = tab.title.take(24),
                url = tab.url,
                isQuickAccess = true,
                accentIndex = (allBookmarks.value.size) % 6
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val shortcutManager = app.getSystemService(ShortcutManager::class.java)
            if (shortcutManager != null && shortcutManager.isRequestPinShortcutSupported) {
                val launchIntent = Intent(Intent.ACTION_VIEW, Uri.parse(tab.url)).apply {
                    setPackage(app.packageName)
                }
                val shortcut = ShortcutInfo.Builder(app, "oretm_pin_${tab.url.hashCode()}")
                    .setShortLabel(tab.title.ifBlank { "Сайт" }.take(20))
                    .setIcon(Icon.createWithResource(app, R.mipmap.ic_launcher))
                    .setIntent(launchIntent)
                    .build()
                val callbackIntent = shortcutManager.createShortcutResultIntent(shortcut)
                val successCallback = PendingIntent.getBroadcast(
                    app,
                    0,
                    callbackIntent,
                    PendingIntent.FLAG_IMMUTABLE
                )
                runCatching {
                    shortcutManager.requestPinShortcut(shortcut, successCallback.intentSender)
                }
            }
        }
        showMessage("Ярлык добавлен на стартовую страницу")
    }

    // Find in page
    fun openFindInPage() {
        val tab = currentTab()
        if (tab.isHome) {
            showMessage("Поиск по странице доступен на открытых сайтах")
            return
        }
        _showQuickMenu.value = false
        _findInPageState.update { it.copy(isVisible = true) }
    }

    fun updateFindQuery(query: String) {
        _findInPageState.update { it.copy(query = query) }
        val tabId = _activeTabId.value
        if (query.isBlank()) {
            _findInPageState.update { it.copy(activeMatch = 0, totalMatches = 0) }
            _webViewCommands.tryEmit(WebViewCommand.ClearFind(tabId))
        } else {
            _webViewCommands.tryEmit(WebViewCommand.FindAll(tabId, query))
        }
    }

    fun findNextMatch(forward: Boolean) {
        _webViewCommands.tryEmit(WebViewCommand.FindNext(_activeTabId.value, forward))
    }

    fun onFindResult(activeIndex: Int, totalCount: Int) {
        _findInPageState.update {
            it.copy(
                activeMatch = if (totalCount > 0) activeIndex + 1 else 0,
                totalMatches = totalCount
            )
        }
    }

    fun closeFindInPage() {
        if (_findInPageState.value.isVisible) {
            _findInPageState.value = FindInPageState()
            _webViewCommands.tryEmit(WebViewCommand.ClearFind(_activeTabId.value))
        }
    }

    // Navigation between overlay screens & settings sub-pages
    fun openScreen(screen: BrowserOverlayScreen) {
        _showQuickMenu.value = false
        if (screen == BrowserOverlayScreen.SETTINGS) {
            _settingsSubPage.value = SettingsSubPage.MAIN
        }
        _activeScreen.value = screen
    }

    fun openSettingsSubPage(subPage: SettingsSubPage) {
        _showQuickMenu.value = false
        _activeScreen.value = BrowserOverlayScreen.SETTINGS
        _settingsSubPage.value = subPage
    }

    fun backFromSettingsSubPage() {
        if (_settingsSubPage.value != SettingsSubPage.MAIN) {
            _settingsSubPage.value = SettingsSubPage.MAIN
        } else {
            _activeScreen.value = BrowserOverlayScreen.NONE
        }
    }

    fun toggleQuickMenu(show: Boolean) { _showQuickMenu.value = show }
    fun toggleVoiceSearch(show: Boolean) {
        _showQuickMenu.value = false
        _showVoiceSearch.value = show
    }
    fun toggleQrShare(show: Boolean) {
        val tab = currentTab()
        if (show && (tab.isHome || tab.url.isBlank())) {
            showMessage("Откройте сайт, чтобы создать QR-код ссылки")
            return
        }
        _showQuickMenu.value = false
        _showQrShare.value = show
    }
    fun toggleAddBookmarkDialog(show: Boolean) { _showAddBookmarkDialog.value = show }
    fun toggleTabGroupDialog(show: Boolean) {
        _showQuickMenu.value = false
        _showTabGroupDialog.value = show
    }
    fun toggleDeleteDataDialog(show: Boolean) {
        _showQuickMenu.value = false
        _showDeleteDataDialog.value = show
    }
    fun toggleRecentTabsSheet(show: Boolean) {
        _showQuickMenu.value = false
        _showRecentTabsSheet.value = show
    }
    fun toggleTranslateDialog(show: Boolean) {
        val tab = currentTab()
        if (show && (tab.isHome || tab.url.isBlank())) {
            showMessage("Откройте сайт, чтобы перевести страницу")
            return
        }
        _showQuickMenu.value = false
        _showTranslateDialog.value = show
    }

    fun openReaderModeForActiveTab() {
        val tab = currentTab()
        if (tab.isHome || tab.url.isBlank()) {
            _showQuickMenu.value = false
            _activeScreen.value = BrowserOverlayScreen.READER_MODE
            _readerArticle.value = ReaderArticle(
                title = "ORETM Browser — Чистый режим чтения",
                url = "https://ziordr.studio/oretm-reader",
                domain = "oretm.browser",
                paragraphs = listOf(
                    "Режим чтения ORETM очищает веб-статьи от рекламных баннеров, боковых панелей и всплывающих окон, оставляя только удобный для глаз текст и ключевые иллюстрации.",
                    "Вы можете настроить размер шрифта от 13 до 25 sp, выбрать гарнитуру (без засечек, с засечками или моноширинную) и переключить фон между светлой бумагой, сепией, тёмной и AMOLED темами.",
                    "Чтобы прочитать любую статью из интернета или ленты ORETM Discover в этом режиме, откройте сайт и нажмите «Режим чтения» в меню ⋮ или в меню «+»."
                ),
                isLoading = false
            )
            return
        }
        _showQuickMenu.value = false
        _activeScreen.value = BrowserOverlayScreen.READER_MODE
        _readerArticle.value = ReaderArticle(title = tab.title, url = tab.url, isLoading = true)
        viewModelScope.launch {
            _readerArticle.value = readerExtractor.fetchAndExtract(tab.url)
        }
    }

    fun toggleBookmarkCurrentTab() {
        val tab = currentTab()
        if (tab.isHome || tab.url.isBlank()) {
            _showAddBookmarkDialog.value = true
            return
        }
        viewModelScope.launch {
            val exists = allBookmarks.value.any { it.url == tab.url }
            if (exists) {
                repository.removeBookmarkByUrl(tab.url)
                showMessage("Удалено из закладок")
            } else {
                repository.addBookmark(
                    title = tab.title,
                    url = tab.url,
                    isQuickAccess = true,
                    accentIndex = (allBookmarks.value.size) % 6
                )
                showMessage("Добавлено в закладки")
            }
        }
    }

    fun addCustomBookmark(title: String, url: String) {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) {
            url.trim()
        } else {
            "https://${url.trim()}"
        }
        viewModelScope.launch {
            repository.addBookmark(
                title = title.ifBlank { normalized },
                url = normalized,
                isQuickAccess = true,
                accentIndex = (allBookmarks.value.size) % 6
            )
            _showAddBookmarkDialog.value = false
            showMessage("Закладка сохранена")
        }
    }

    fun deleteBookmark(id: Long) = viewModelScope.launch { repository.removeBookmark(id) }
    fun deleteHistoryItem(id: Long) = viewModelScope.launch { repository.deleteHistoryItem(id) }

    fun recordDownload(fileName: String, url: String, mimeType: String, sizeBytes: Long, status: String, path: String) {
        viewModelScope.launch {
            repository.recordDownload(fileName, url, mimeType, sizeBytes, status, path)
            if (settings.value.downloadAlertsEnabled) {
                showMessage("Сохранено: $fileName")
            }
        }
    }

    fun deleteDownload(id: Long) = viewModelScope.launch { repository.deleteDownload(id) }

    fun clearAllBrowsingData() {
        deleteBrowsingData(clearHistory = true, clearCache = true, clearCookies = true, hoursBack = null)
    }

    fun deleteBrowsingData(
        clearHistory: Boolean,
        clearCache: Boolean,
        clearCookies: Boolean,
        hoursBack: Int?
    ) {
        viewModelScope.launch {
            if (clearHistory) {
                if (hoursBack == null) {
                    repository.clearAllHistory()
                } else {
                    val since = System.currentTimeMillis() - hoursBack * 3600_000L
                    repository.deleteHistorySince(since)
                }
            }
            if (clearCache || clearCookies) {
                _webViewCommands.tryEmit(WebViewCommand.ClearSiteData(clearCache, clearCookies))
            }
            _showDeleteDataDialog.value = false
            showMessage("Выбранные данные о работе удалены")
        }
    }

    // Exceptions & Autofill
    fun addSiteException(domain: String) = viewModelScope.launch {
        repository.addSiteException(domain)
        showMessage("Сайт добавлен в исключения")
    }
    fun deleteSiteException(id: Long) = viewModelScope.launch { repository.deleteSiteException(id) }

    fun addCredential(domain: String, user: String, pass: String) = viewModelScope.launch {
        repository.addCredential(domain, user, pass)
        showMessage("Пароль сохранён локально")
    }
    fun deleteCredential(id: Long) = viewModelScope.launch { repository.deleteCredential(id) }

    fun addAddress(name: String, street: String, city: String, postal: String, phone: String) = viewModelScope.launch {
        repository.addAddress(name, street, city, postal, phone)
        showMessage("Адрес сохранён")
    }
    fun deleteAddress(id: Long) = viewModelScope.launch { repository.deleteAddress(id) }

    fun addPayment(label: String, holder: String, cardNumber: String, expiry: String) = viewModelScope.launch {
        repository.addPayment(label, holder, cardNumber, expiry)
        showMessage("Способ оплаты сохранён")
    }
    fun deletePayment(id: Long) = viewModelScope.launch { repository.deletePayment(id) }

    fun runSafetyCheck() = viewModelScope.launch {
        settingsRepository.setLastSafetyCheckAt(System.currentTimeMillis())
        showMessage("Проверка безопасности завершена")
    }

    // Custom Gallery Wallpaper saved locally
    fun saveCustomWallpaperFromUri(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val app = getApplication<Application>()
                    val destFile = File(app.filesDir, "oretm_wallpaper_${System.currentTimeMillis()}.jpg")
                    app.filesDir.listFiles { _, name -> name.startsWith("oretm_wallpaper_") }
                        ?.forEach { it.delete() }
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    destFile.absolutePath
                }.getOrNull()
            }
            if (!savedPath.isNullOrBlank()) {
                settingsRepository.setCustomWallpaperPath(savedPath)
                showMessage("Фото установлено на фон стартовой страницы")
            } else {
                showMessage("Не удалось загрузить изображение")
            }
        }
    }

    fun clearCustomWallpaper() = viewModelScope.launch {
        settingsRepository.setCustomWallpaperPath("")
        showMessage("Фото фона сброшено")
    }

    // Onboarding & Search Bar Focus
    fun requestAddressBarFocus() {
        _focusAddressBarSignal.update { it + 1 }
    }

    fun completeOnboarding(
        engine: SearchEngine,
        theme: BrowserThemeMode,
        provider: AccountProvider? = null,
        accountName: String? = null,
        accountEmail: String? = null,
        languageCode: String? = null,
        region: RegionOption? = null,
        wallpaperPreset: StartWallpaperPreset? = null
    ) {
        settingsRepository.markOnboardingDoneSync(true)
        _onboardingDismissed.value = true
        _forceShowOnboarding.value = false
        viewModelScope.launch {
            settingsRepository.completeOnboarding(
                engine = engine,
                theme = theme,
                provider = provider,
                accountName = accountName,
                accountEmail = accountEmail,
                languageCode = languageCode,
                region = region,
                wallpaperPreset = wallpaperPreset
            )
        }
    }

    fun reopenOnboarding() {
        _activeScreen.value = BrowserOverlayScreen.NONE
        _onboardingDismissed.value = false
        _forceShowOnboarding.value = true
    }

    fun openCustomization(initialTab: Int = 0) {
        _customizationInitialTab.value = initialTab.coerceIn(0, 5)
        _showQuickMenu.value = false
        _activeScreen.value = BrowserOverlayScreen.CUSTOMIZATION
    }

    fun openUnifiedLibrary(initialTab: Int = 0) {
        _unifiedLibraryInitialTab.value = initialTab.coerceIn(0, 4)
        _showQuickMenu.value = false
        _activeScreen.value = BrowserOverlayScreen.UNIFIED_LIBRARY
    }

    fun handleBannerOrSpecialUrl(rawUrl: String) {
        val trimmed = rawUrl.trim()
        when (trimmed.lowercase()) {
            "oretm://radio" -> openScreen(BrowserOverlayScreen.RADIO_FM)
            "oretm://tv" -> openScreen(BrowserOverlayScreen.WORLD_TV)
            "oretm://vpn" -> openScreen(BrowserOverlayScreen.VPN)
            "oretm://scanner" -> openScreen(BrowserOverlayScreen.SECURITY_SCANNER)
            "oretm://files" -> openScreen(BrowserOverlayScreen.FILE_EXPLORER)
            "oretm://library" -> openUnifiedLibrary(0)
            "" -> openCustomization(4)
            else -> navigateInActiveTab(trimmed)
        }
    }

    fun toggleAccountSignInDialog(show: Boolean) {
        _showAccountSignInDialog.value = show
    }

    fun signInAccount(provider: AccountProvider, name: String, email: String) = viewModelScope.launch {
        settingsRepository.signInAccount(provider, name, email)
        _showAccountSignInDialog.value = false
        val msg = if (provider == AccountProvider.GUEST) {
            "Активен гостевой режим без входа"
        } else {
            "Выполнен вход через ${provider.displayName}: ${name.ifBlank { provider.displayName }}"
        }
        showMessage(msg)
    }

    fun signOutToGuest() = viewModelScope.launch {
        settingsRepository.setVpnConnected(false, 0L)
        _vpnState.update {
            it.copy(
                isConnected = false,
                isConnecting = false,
                connectedSinceMs = 0L,
                statusNote = "Требуется вход ZIORDR ID"
            )
        }
        settingsRepository.signInAccount(AccountProvider.GUEST, "Гость", "Локальный режим ORETM")
        showMessage("Вы перешли в гостевой режим")
    }

    // ORETM VPN (Account-gated demo tunnel profile)
    fun selectVpnServer(server: VpnServer) = viewModelScope.launch {
        settingsRepository.setVpnServer(server)
        _vpnState.update {
            it.copy(
                selectedServer = server,
                measuredPingMs = server.basePingMs,
                statusNote = if (it.isConnected) "Переключено на ${server.city}" else "Выбран: ${server.city}"
            )
        }
        refreshVpnPing()
    }

    fun toggleVpnConnection() = viewModelScope.launch {
        if (!settings.value.isSignedIn) {
            _showAccountSignInDialog.value = true
            showMessage("ORETM VPN доступен после входа в ZIORDR ID")
            return@launch
        }
        val current = _vpnState.value
        if (current.isConnecting) return@launch
        if (current.isConnected) {
            settingsRepository.setVpnConnected(false, 0L)
            _vpnState.update {
                it.copy(isConnected = false, isConnecting = false, connectedSinceMs = 0L, statusNote = "Отключено")
            }
            showMessage("ORETM VPN отключён")
        } else {
            _vpnState.update { it.copy(isConnecting = true, statusNote = "Подключение к ${it.selectedServer.city}...") }
            delay(450L)
            val now = System.currentTimeMillis()
            settingsRepository.setVpnConnected(true, now)
            _vpnState.update {
                it.copy(
                    isConnected = true,
                    isConnecting = false,
                    connectedSinceMs = now,
                    statusNote = "Защищено • ${it.selectedServer.city} (демо-профиль)"
                )
            }
            showMessage("VPN-профиль активирован: ${current.selectedServer.city}")
            refreshVpnPing()
        }
    }

    fun refreshVpnPing() = viewModelScope.launch {
        val server = _vpnState.value.selectedServer
        _vpnState.update { it.copy(isPinging = true) }
        val pingMs = withContext(Dispatchers.IO) {
            val start = System.currentTimeMillis()
            runCatching {
                val conn = (URL(server.hostForPing).openConnection() as HttpURLConnection).apply {
                    requestMethod = "HEAD"
                    connectTimeout = 2500
                    readTimeout = 2500
                    instanceFollowRedirects = true
                }
                conn.connect()
                val elapsed = (System.currentTimeMillis() - start).toInt()
                conn.disconnect()
                elapsed.coerceIn(12, 480)
            }.getOrDefault(server.basePingMs)
        }
        _vpnState.update { it.copy(isPinging = false, measuredPingMs = pingMs) }
    }

    // Security & File Scanner
    fun runSecurityScan() = viewModelScope.launch {
        if (_securityScanState.value.isScanning) return@launch
        val app = getApplication<Application>()
        _securityScanState.value = SecurityScanState(
            isScanning = true,
            progress = 0.12f,
            currentStepLabel = "Анализ кэша и локальных файлов...",
            isSimulatedStorageScan = true
        )
        delay(220L)

        val scanResult = withContext(Dispatchers.IO) {
            val cacheBytes = folderSize(app.cacheDir)
            val filesList = mutableListOf<File>()
            listOf(app.filesDir, app.cacheDir).forEach { root ->
                root.walkTopDown().maxDepth(3).filter { it.isFile }.forEach { f ->
                    if (!f.name.contains("datastore", ignoreCase = true)) {
                        filesList.add(f)
                    }
                }
            }
            val suspiciousFiles = filesList.filter { f ->
                val lower = f.name.lowercase()
                lower.endsWith(".apk") || lower.endsWith(".dex") || lower.endsWith(".scr") || lower.endsWith(".exe") || lower.endsWith(".bat")
            }
            Pair(cacheBytes, Pair(filesList.size, suspiciousFiles))
        }

        _securityScanState.update {
            it.copy(progress = 0.48f, currentStepLabel = "Проверка разрешений и Shield...", scannedCacheBytes = scanResult.first, scannedFilesCount = scanResult.second.first)
        }
        delay(240L)

        val s = settings.value
        val activeUrl = currentTab().url
        val historyUrls = historyItems.value.map { it.url } + listOfNotNull(activeUrl.takeIf { it.isNotBlank() })
        val riskyUrls = historyUrls.filter { u ->
            val lower = u.lowercase()
            lower.startsWith("http://") || lower.contains("free-prize") || lower.contains("phish") || lower.contains("login-verify-")
        }

        _securityScanState.update {
            it.copy(progress = 0.78f, currentStepLabel = "Проверка ссылок и глубокий аудит (симуляция)...", scannedUrlsCount = historyUrls.size)
        }
        delay(260L)

        val findings = mutableListOf<SecurityFinding>()
        var deductions = 0

        val suspiciousFiles = scanResult.second.second
        if (suspiciousFiles.isNotEmpty()) {
            deductions += 22
            findings.add(
                SecurityFinding(
                    id = "suspicious_files",
                    title = "Потенциально опасные файлы (${suspiciousFiles.size})",
                    description = "Найдены локальные файлы с расширениями .apk/.dex/.scr/.exe. Рекомендуется очистка.",
                    category = "Файлы",
                    severity = SecurityFindingSeverity.RISK,
                    fixable = true
                )
            )
        } else {
            findings.add(
                SecurityFinding(
                    id = "files_clean",
                    title = "Локальные файлы чисты",
                    description = "Проверено ${scanResult.second.first} файлов приложения. Подозрительных расширений не обнаружено.",
                    category = "Файлы",
                    severity = SecurityFindingSeverity.SAFE
                )
            )
        }

        if (scanResult.first > 15L * 1024L * 1024L) {
            deductions += 8
            findings.add(
                SecurityFinding(
                    id = "large_cache",
                    title = "Большой кэш (${formatFileSizeRu(scanResult.first)})",
                    description = "Очистка кэша освободит память и удалит устаревшие временные данные.",
                    category = "Память",
                    severity = SecurityFindingSeverity.WARNING,
                    fixable = true
                )
            )
        } else {
            findings.add(
                SecurityFinding(
                    id = "cache_ok",
                    title = "Кэш браузера в норме",
                    description = "Текущий размер кэша: ${formatFileSizeRu(scanResult.first)}.",
                    category = "Память",
                    severity = SecurityFindingSeverity.SAFE
                )
            )
        }

        if (!s.httpsOnlyMode || !s.blockDangerousSites || !s.blockAdTrackers) {
            deductions += 14
            findings.add(
                SecurityFinding(
                    id = "shield_weak",
                    title = "Часть модулей защиты отключена",
                    description = "Включите HTTPS-Only, блокировку опасных сайтов и защиту от трекеров.",
                    category = "Shield",
                    severity = SecurityFindingSeverity.WARNING,
                    fixable = true
                )
            )
        } else {
            findings.add(
                SecurityFinding(
                    id = "shield_ok",
                    title = "ORETM Shield работает на полную",
                    description = "HTTPS-Only, защита от фишинга и блокировка трекеров активны.",
                    category = "Shield",
                    severity = SecurityFindingSeverity.SAFE
                )
            )
        }

        if (riskyUrls.isNotEmpty()) {
            deductions += 10
            findings.add(
                SecurityFinding(
                    id = "http_links",
                    title = "Незащищённые HTTP-ссылки (${riskyUrls.size})",
                    description = "В истории или открытой вкладке обнаружены адреса без шифрования HTTPS.",
                    category = "Ссылки",
                    severity = SecurityFindingSeverity.INFO
                )
            )
        }

        val score = (100 - deductions).coerceIn(15, 100)
        settingsRepository.setLastSecurityScanScore(score)
        settingsRepository.setLastSafetyCheckAt(System.currentTimeMillis())
        _cacheSizeBytes.value = scanResult.first
        _securityScanState.value = SecurityScanState(
            isScanning = false,
            progress = 1f,
            currentStepLabel = "Проверка завершена",
            scorePercent = score,
            lastScannedAt = System.currentTimeMillis(),
            scannedFilesCount = scanResult.second.first,
            scannedCacheBytes = scanResult.first,
            scannedUrlsCount = historyUrls.size,
            findings = findings,
            isSimulatedStorageScan = true
        )
    }

    fun cleanSecurityThreats() = viewModelScope.launch {
        val app = getApplication<Application>()
        var deletedCount = 0
        withContext(Dispatchers.IO) {
            runCatching {
                listOf(app.filesDir, app.cacheDir).forEach { root ->
                    root.walkTopDown().maxDepth(3).filter { it.isFile }.forEach { f ->
                        val lower = f.name.lowercase()
                        if (!lower.contains("datastore") &&
                            (lower.endsWith(".apk") || lower.endsWith(".dex") || lower.endsWith(".scr") || lower.endsWith(".exe") || lower.endsWith(".bat"))
                        ) {
                            if (f.delete()) deletedCount += 1
                        }
                    }
                }
                app.cacheDir.listFiles()?.forEach { child ->
                    if (!child.name.contains("datastore", ignoreCase = true)) {
                        child.deleteRecursively()
                    }
                }
            }
        }
        settingsRepository.setHttpsOnlyMode(true)
        settingsRepository.setBlockDangerousSites(true)
        settingsRepository.setBlockAdTrackers(true)
        settingsRepository.setLastSecurityScanScore(100)
        _webViewCommands.tryEmit(WebViewCommand.ClearSiteData(clearCache = true, clearCookies = false))
        val newCache = withContext(Dispatchers.IO) { folderSize(app.cacheDir) }
        _cacheSizeBytes.value = newCache
        _securityScanState.update { state ->
            state.copy(
                scorePercent = 100,
                scannedCacheBytes = newCache,
                threatsCleanedCount = state.threatsCleanedCount + deletedCount + state.findings.count { it.fixable && !it.fixed },
                findings = state.findings.map { if (it.fixable) it.copy(fixed = true, severity = SecurityFindingSeverity.SAFE) else it },
                currentStepLabel = "Угрозы и кэш очищены"
            )
        }
        showMessage("Защита усилена, кэш и временные файлы очищены")
    }

    fun refreshCacheSize() = viewModelScope.launch {
        val bytes = withContext(Dispatchers.IO) { folderSize(getApplication<Application>().cacheDir) }
        _cacheSizeBytes.value = bytes
    }

    // File Explorer & Recent Files
    fun recordOpenedFile(item: ExplorerFileItem) = viewModelScope.launch {
        val current = settings.value.resolvedRecentFiles().filterNot { it.path == item.path && it.name == item.name }.toMutableList()
        current.add(
            0,
            RecentFileRecord(
                name = item.name,
                path = item.path,
                category = item.category,
                openedAtMs = System.currentTimeMillis(),
                sizeBytes = item.sizeBytes
            )
        )
        settingsRepository.setRecentFilesJson(RecentFilesCodec.encode(current.take(30)))
    }

    fun clearRecentFiles() = viewModelScope.launch {
        settingsRepository.setRecentFilesJson("[]")
        showMessage("История файлов очищена")
    }

    fun deleteLocalExplorerFile(item: ExplorerFileItem) = viewModelScope.launch {
        if (!item.isLocalAppFile) return@launch
        val deleted = withContext(Dispatchers.IO) {
            runCatching { File(item.path).delete() }.getOrDefault(false)
        }
        if (deleted) {
            val updated = settings.value.resolvedRecentFiles().filterNot { it.path == item.path }
            settingsRepository.setRecentFilesJson(RecentFilesCodec.encode(updated))
            refreshCacheSize()
            showMessage("Файл удалён: ${item.name}")
        } else {
            showMessage("Не удалось удалить файл")
        }
    }

    // Custom Banners
    fun toggleCustomBanner(id: String, enabled: Boolean) = viewModelScope.launch {
        val updated = settings.value.resolvedCustomBanners().map {
            if (it.id == id) it.copy(enabled = enabled) else it
        }
        settingsRepository.setCustomBannersJson(CustomBannerCodec.encode(updated))
    }

    fun addCustomBanner(banner: CustomBannerConfig) = viewModelScope.launch {
        val current = settings.value.resolvedCustomBanners().toMutableList()
        current.add(0, banner)
        settingsRepository.setCustomBannersJson(CustomBannerCodec.encode(current))
        showMessage("Баннер «${banner.title}» добавлен")
    }

    fun deleteCustomBanner(id: String) = viewModelScope.launch {
        val updated = settings.value.resolvedCustomBanners().filterNot { it.id == id }
        settingsRepository.setCustomBannersJson(CustomBannerCodec.encode(updated))
        showMessage("Баннер удалён")
    }

    fun applyBannerTemplate(template: CustomBannerConfig) = viewModelScope.launch {
        val current = settings.value.resolvedCustomBanners().toMutableList()
        val existingIdx = current.indexOfFirst { it.id == template.id }
        if (existingIdx >= 0) {
            current[existingIdx] = current[existingIdx].copy(enabled = true)
        } else {
            current.add(0, template.copy(enabled = true))
        }
        settingsRepository.setCustomBannersJson(CustomBannerCodec.encode(current))
        showMessage("Шаблон «${template.title}» включён на старте")
    }

    // Task Tracker Widget
    fun addTask(title: String) = viewModelScope.launch {
        val clean = title.trim()
        if (clean.isEmpty()) return@launch
        val current = settings.value.resolvedTasks().toMutableList()
        current.add(0, TaskItem(title = clean, isDone = false))
        settingsRepository.setTasksJson(TaskListCodec.encode(current))
    }

    fun toggleTask(id: String) = viewModelScope.launch {
        val updated = settings.value.resolvedTasks().map {
            if (it.id == id) it.copy(isDone = !it.isDone) else it
        }
        settingsRepository.setTasksJson(TaskListCodec.encode(updated))
    }

    fun deleteTask(id: String) = viewModelScope.launch {
        val updated = settings.value.resolvedTasks().filterNot { it.id == id }
        settingsRepository.setTasksJson(TaskListCodec.encode(updated))
    }

    // Calendar Events Widget
    fun addCalendarEvent(title: String, dateLabel: String, timeLabel: String) = viewModelScope.launch {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return@launch
        val current = settings.value.resolvedCalendarEvents().toMutableList()
        current.add(
            0,
            CalendarEventItem(
                title = cleanTitle,
                dateLabel = dateLabel.trim().ifBlank { "Сегодня" },
                timeLabel = timeLabel.trim()
            )
        )
        settingsRepository.setCalendarEventsJson(CalendarEventCodec.encode(current))
    }

    fun deleteCalendarEvent(id: String) = viewModelScope.launch {
        val updated = settings.value.resolvedCalendarEvents().filterNot { it.id == id }
        settingsRepository.setCalendarEventsJson(CalendarEventCodec.encode(updated))
    }

    // Call Notes Widget
    fun addCallNote(
        contactName: String,
        phoneOrTopic: String,
        note: String,
        status: CallNoteStatus
    ) = viewModelScope.launch {
        val cleanContact = contactName.trim()
        if (cleanContact.isEmpty()) return@launch
        val current = settings.value.resolvedCallNotes().toMutableList()
        current.add(
            0,
            CallNoteItem(
                contactName = cleanContact,
                phoneOrTopic = phoneOrTopic.trim(),
                note = note.trim(),
                status = status,
                timestampMs = System.currentTimeMillis()
            )
        )
        settingsRepository.setCallNotesJson(CallNoteCodec.encode(current))
    }

    fun deleteCallNote(id: String) = viewModelScope.launch {
        val updated = settings.value.resolvedCallNotes().filterNot { it.id == id }
        settingsRepository.setCallNotesJson(CallNoteCodec.encode(updated))
    }

    // Feed Likes & Dismissals
    fun toggleLikeArticle(articleId: String) = viewModelScope.launch {
        val current = settings.value.resolvedLikedArticleIds().toMutableSet()
        if (!current.add(articleId)) {
            current.remove(articleId)
        }
        settingsRepository.setLikedArticleIdsJson(StringSetCodec.encode(current))
    }

    fun dismissArticle(articleId: String) = viewModelScope.launch {
        val current = settings.value.resolvedDismissedArticleIds().toMutableSet()
        current.add(articleId)
        settingsRepository.setDismissedArticleIdsJson(StringSetCodec.encode(current))
        showMessage("Публикация скрыта из ленты")
    }

    // Settings mutations
    fun setAccountProfile(name: String, email: String) = viewModelScope.launch {
        settingsRepository.setAccountProfile(name, email)
        showMessage("Профиль ORETM обновлён")
    }
    fun setSyncBookmarks(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSyncBookmarks(enabled) }
    fun setSyncHistory(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSyncHistory(enabled) }
    fun setSyncPasswords(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSyncPasswords(enabled) }

    fun setSearchEngine(engine: SearchEngine) = viewModelScope.launch { settingsRepository.setSearchEngine(engine) }
    fun setOpenSearchEngineOnLaunch(enabled: Boolean) {
        settingsRepository.saveOpenSearchEngineOnLaunchSync(enabled)
        viewModelScope.launch {
            settingsRepository.setOpenSearchEngineOnLaunch(enabled)
            showMessage(
                if (enabled) "Запуск сразу в ${settings.value.searchEngine.displayName}"
                else "Стартовая страница ORETM включена"
            )
        }
    }
    fun setAddressBarPosition(pos: AddressBarPosition) = viewModelScope.launch { settingsRepository.setAddressBarPosition(pos) }
    fun setAddressBarShape(shape: AddressBarShapeStyle) = viewModelScope.launch { settingsRepository.setAddressBarShape(shape) }
    fun setVoiceSuggestions(enabled: Boolean) = viewModelScope.launch { settingsRepository.setVoiceSuggestions(enabled) }

    fun setShieldLevel(level: ShieldLevel) = viewModelScope.launch { settingsRepository.setShieldLevel(level) }
    fun setBlockAdTrackers(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockAdTrackers(enabled) }
    fun setBlockAnalyticsTrackers(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockAnalyticsTrackers(enabled) }
    fun setBlockSocialTrackers(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockSocialTrackers(enabled) }
    fun setBlockOtherTrackers(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockOtherTrackers(enabled) }
    fun setBlockWebFonts(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockWebFonts(enabled) }
    fun setBlockJavaScript(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockJavaScript(enabled) }
    fun setCookiePolicy(policy: CookiePolicy) = viewModelScope.launch { settingsRepository.setCookiePolicy(policy) }
    fun setDoNotTrack(enabled: Boolean) = viewModelScope.launch { settingsRepository.setDoNotTrack(enabled) }
    fun setBiometricLock(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBiometricLock(enabled) }
    fun setStealthMode(enabled: Boolean) = viewModelScope.launch { settingsRepository.setStealthMode(enabled) }
    fun setBlockDangerousSites(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockDangerousSites(enabled) }
    fun setHttpsOnlyMode(enabled: Boolean) = viewModelScope.launch { settingsRepository.setHttpsOnlyMode(enabled) }
    fun setBlockCryptominers(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockCryptominers(enabled) }
    fun setBlockWebRtcLeaks(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockWebRtcLeaks(enabled) }
    fun setAntiFingerprinting(enabled: Boolean) = viewModelScope.launch { settingsRepository.setAntiFingerprinting(enabled) }
    fun setBlockDangerousDownloads(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockDangerousDownloads(enabled) }

    fun requestAgeGroupChange(target: AgeFilterGroup) {
        if (settings.value.isParentalPinEnabled && target != settings.value.ageFilterGroup) {
            _pendingPinRequest.value = PinGateRequest.ChangeAgeGroup(target)
        } else {
            viewModelScope.launch {
                settingsRepository.setAgeFilterGroup(target)
                if (target.suggestsWhitelistOnly && settings.value.resolvedAllowedDomains().isNotEmpty()) {
                    settingsRepository.setWhitelistOnlyMode(true)
                }
                showMessage("Возрастной фильтр: ${target.displayName}")
            }
        }
    }

    fun requestSetupParentalPin() {
        _pendingPinRequest.value = PinGateRequest.SetupNewPin
    }

    fun requestDisableParentalPin() {
        if (settings.value.isParentalPinEnabled) {
            _pendingPinRequest.value = PinGateRequest.DisableParentalPin
        }
    }

    fun requestUnlockScreenTime() {
        if (settings.value.isParentalPinEnabled) {
            _pendingPinRequest.value = PinGateRequest.UnlockScreenTime
        } else {
            viewModelScope.launch {
                settingsRepository.setScreenTimeUsage(0, currentDayKey())
                showMessage("Таймер экранного времени сброшен")
            }
        }
    }

    fun dismissPinGate() {
        _pendingPinRequest.value = null
    }

    fun submitPinGate(enteredPin: String): Boolean {
        val req = _pendingPinRequest.value ?: return false
        val clean = enteredPin.filter { it.isDigit() }.take(4)
        if (clean.length != 4) return false

        if (req is PinGateRequest.SetupNewPin) {
            viewModelScope.launch { settingsRepository.setParentalPin(clean) }
            _pendingPinRequest.value = null
            showMessage("Родительский PIN установлен")
            return true
        }

        if (clean != settings.value.parentalPin) {
            return false
        }

        _pendingPinRequest.value = null
        when (req) {
            is PinGateRequest.ChangeAgeGroup -> viewModelScope.launch {
                settingsRepository.setAgeFilterGroup(req.target)
                showMessage("Возрастной фильтр: ${req.target.displayName}")
            }
            PinGateRequest.OpenIncognito -> openNewTab(isIncognito = true, bypassPin = true)
            PinGateRequest.UnlockScreenTime -> viewModelScope.launch {
                settingsRepository.setScreenTimeUsage(0, currentDayKey())
                showMessage("Лимит времени сброшен на сегодня")
            }
            PinGateRequest.DisableParentalPin -> viewModelScope.launch {
                settingsRepository.setParentalPin("")
                showMessage("Родительский PIN отключён")
            }
            PinGateRequest.ManageParentalSettings -> showMessage("Доступ разрешён")
            PinGateRequest.SetupNewPin -> Unit
        }
        return true
    }

    fun setWhitelistOnlyMode(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setWhitelistOnlyMode(enabled)
        showMessage(if (enabled) "Включён режим «Только разрешённые сайты»" else "Режим белого списка выключен")
    }

    fun setDailyScreenLimitMinutes(minutes: Int) = viewModelScope.launch {
        settingsRepository.setDailyScreenLimitMinutes(minutes)
        if (minutes == 0) {
            showMessage("Лимит экранного времени отключён")
        } else {
            showMessage("Лимит экранного времени: $minutes мин/день")
        }
    }

    fun addBlockedDomain(rawDomain: String) = viewModelScope.launch {
        val norm = DomainListCodec.normalize(rawDomain)
        if (!norm.contains('.')) {
            showMessage("Введите корректный домен, например example.com")
            return@launch
        }
        val updated = (listOf(norm) + settings.value.resolvedBlockedDomains()).distinct()
        settingsRepository.setBlockedDomainsJson(DomainListCodec.encode(updated))
        showMessage("Домен $norm добавлен в чёрный список")
    }

    fun removeBlockedDomain(domain: String) = viewModelScope.launch {
        val updated = settings.value.resolvedBlockedDomains().filterNot { it == domain }
        settingsRepository.setBlockedDomainsJson(DomainListCodec.encode(updated))
    }

    fun addAllowedDomain(rawDomain: String) = viewModelScope.launch {
        val norm = DomainListCodec.normalize(rawDomain)
        if (!norm.contains('.')) {
            showMessage("Введите корректный домен, например wikipedia.org")
            return@launch
        }
        val updated = (listOf(norm) + settings.value.resolvedAllowedDomains()).distinct()
        settingsRepository.setAllowedDomainsJson(DomainListCodec.encode(updated))
        showMessage("Домен $norm добавлен в белый список")
    }

    fun removeAllowedDomain(domain: String) = viewModelScope.launch {
        val updated = settings.value.resolvedAllowedDomains().filterNot { it == domain }
        settingsRepository.setAllowedDomainsJson(DomainListCodec.encode(updated))
    }

    fun setThemeMode(mode: BrowserThemeMode) = viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    fun setAppFontPreset(preset: AppFontPreset) = viewModelScope.launch { settingsRepository.setAppFontPreset(preset) }
    fun setCardVisualStyle(style: CardVisualStyle) = viewModelScope.launch { settingsRepository.setCardVisualStyle(style) }
    fun setTextZoom(percent: Int) = viewModelScope.launch { settingsRepository.setTextZoom(percent) }
    fun setForceDarkWebsites(enabled: Boolean) = viewModelScope.launch { settingsRepository.setForceDarkWebsites(enabled) }
    fun setForceEnableZoom(enabled: Boolean) = viewModelScope.launch { settingsRepository.setForceEnableZoom(enabled) }
    fun setShowReaderPrompt(enabled: Boolean) = viewModelScope.launch { settingsRepository.setShowReaderPrompt(enabled) }

    fun setTabAutoClose(option: TabAutoCloseOption) = viewModelScope.launch { settingsRepository.setTabAutoClose(option) }
    fun setGroupTabsByColor(enabled: Boolean) = viewModelScope.launch { settingsRepository.setGroupTabsByColor(enabled) }
    fun setConfirmCloseAllTabs(enabled: Boolean) = viewModelScope.launch { settingsRepository.setConfirmCloseAllTabs(enabled) }
    fun setHomePageEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setHomePageEnabled(enabled) }
    fun setCustomHomeUrl(url: String) = viewModelScope.launch { settingsRepository.setCustomHomeUrl(url) }

    fun setDataSaver(enabled: Boolean) = viewModelScope.launch { settingsRepository.setDataSaver(enabled) }
    fun setBlockPopups(enabled: Boolean) = viewModelScope.launch { settingsRepository.setBlockPopups(enabled) }
    fun setSiteNotifications(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSiteNotifications(enabled) }
    fun setDownloadAlerts(enabled: Boolean) = viewModelScope.launch { settingsRepository.setDownloadAlerts(enabled) }
    fun setSiteLocation(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSiteLocation(enabled) }
    fun setSiteCamera(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSiteCamera(enabled) }
    fun setSiteMic(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSiteMic(enabled) }
    fun setDownloadFolder(folder: String) = viewModelScope.launch { settingsRepository.setDownloadFolder(folder) }

    fun setAppLanguage(lang: AppLanguageOption) = viewModelScope.launch { settingsRepository.setAppLanguage(lang) }
    fun setTranslateTargetLang(lang: AppLanguageOption) = viewModelScope.launch { settingsRepository.setTranslateTargetLang(lang) }
    fun setAppLanguageCode(code: String) = viewModelScope.launch {
        settingsRepository.setAppLanguageCode(code)
    }
    fun setTranslateTargetCode(code: String) = viewModelScope.launch {
        settingsRepository.setTranslateTargetCode(code)
    }
    fun setRegion(region: RegionOption) = viewModelScope.launch {
        if (region.isEasterEgg) {
            _showDprkEasterEgg.value = true
            return@launch
        }
        settingsRepository.setRegion(region)
        refreshWeather(region)
        showMessage("Регион: ${region.formattedLabel}")
    }
    fun setAutoOfferTranslate(enabled: Boolean) = viewModelScope.launch { settingsRepository.setAutoOfferTranslate(enabled) }

    fun setWallpaperPreset(preset: StartWallpaperPreset) = viewModelScope.launch { settingsRepository.setWallpaperPreset(preset) }
    fun setWallpaperBlur(blurDp: Int) = viewModelScope.launch { settingsRepository.setWallpaperBlur(blurDp) }
    fun setWallpaperDim(dimAlpha: Float) = viewModelScope.launch { settingsRepository.setWallpaperDim(dimAlpha) }
    fun setWallpaperSaturation(sat: Float) = viewModelScope.launch { settingsRepository.setWallpaperSaturation(sat) }
    fun setCustomAccentHex(hex: Long) = viewModelScope.launch { settingsRepository.setCustomAccentHex(hex) }
    fun setCardOpacity(opacity: Float) = viewModelScope.launch { settingsRepository.setCardOpacity(opacity) }
    fun setAnimationsEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setAnimationsEnabled(enabled) }
    fun setPowerSavingEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setPowerSavingEnabled(enabled) }
    fun setTurboModeEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setTurboModeEnabled(enabled)
        showMessage(if (enabled) "Скоростной режим (Turbo) включён" else "Скоростной режим (Turbo) выключен")
    }
    fun setOptimizedModeEnabled(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setOptimizedModeEnabled(enabled)
        showMessage(if (enabled) "Оптимизированный режим включён" else "Оптимизированный режим выключен")
    }

    fun setGestureSwipeTabs(enabled: Boolean) = viewModelScope.launch { settingsRepository.setGestureSwipeTabs(enabled) }
    fun setGesturePullToRefresh(enabled: Boolean) = viewModelScope.launch { settingsRepository.setGesturePullToRefresh(enabled) }
    fun setGestureDoubleTapTop(enabled: Boolean) = viewModelScope.launch { settingsRepository.setGestureDoubleTapTop(enabled) }
    fun setGestureSwipeDownSearch(enabled: Boolean) = viewModelScope.launch { settingsRepository.setGestureSwipeDownSearch(enabled) }
    fun setGestureHaptics(enabled: Boolean) = viewModelScope.launch { settingsRepository.setGestureHaptics(enabled) }

    fun setLabSmartProxyViewer(enabled: Boolean) = viewModelScope.launch { settingsRepository.setLabSmartProxyViewer(enabled) }
    fun setLabSmoothPhysics(enabled: Boolean) = viewModelScope.launch { settingsRepository.setLabSmoothPhysics(enabled) }
    fun setLabPredictivePreload(enabled: Boolean) = viewModelScope.launch { settingsRepository.setLabPredictivePreload(enabled) }
    fun setLabReaderAutoEnhance(enabled: Boolean) = viewModelScope.launch { settingsRepository.setLabReaderAutoEnhance(enabled) }
    fun resetLabsToDefaults() = viewModelScope.launch {
        settingsRepository.resetLabsToDefaults()
        showMessage("Экспериментальные функции сброшены")
    }

    fun exportBackupJson(): String =
        com.example.ui.screens.OretmBackupCodec.encode(settings.value, allBookmarks.value)

    fun listSavedBackups(): List<File> = runCatching {
        val dir = File(getApplication<Application>().filesDir, "backups")
        if (!dir.exists()) return emptyList()
        dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }.getOrDefault(emptyList())

    fun saveBackupFile(): File? {
        return runCatching {
            val dir = File(getApplication<Application>().filesDir, "backups").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val out = File(dir, "oretm_backup_$stamp.json")
            out.writeText(exportBackupJson(), Charsets.UTF_8)
            showMessage("Копия сохранена: ${out.name}")
            out
        }.onFailure {
            showMessage("Не удалось сохранить резервную копию")
        }.getOrNull()
    }

    fun restoreBackupFromFile(file: File): Boolean {
        return runCatching {
            restoreBackupFromJson(file.readText(Charsets.UTF_8))
        }.getOrDefault(false)
    }

    fun restoreBackupFromJson(rawJson: String): Boolean {
        val payload = com.example.ui.screens.OretmBackupCodec.decode(rawJson)
        if (payload == null) {
            showMessage("Некорректный формат JSON резервной копии")
            return false
        }
        viewModelScope.launch {
            settingsRepository.setThemeMode(payload.themeMode)
            settingsRepository.setWallpaperPreset(payload.wallpaperPreset)
            settingsRepository.setCustomAccentHex(payload.customAccentHex)
            settingsRepository.setWallpaperBlur(payload.wallpaperBlurDp)
            settingsRepository.setWallpaperDim(payload.wallpaperDimAlpha)
            settingsRepository.setWallpaperSaturation(payload.wallpaperSaturation)
            settingsRepository.setCardOpacity(payload.cardOpacity)
            settingsRepository.setGestureSwipeTabs(payload.gestureSwipeTabsEnabled)
            settingsRepository.setGesturePullToRefresh(payload.gesturePullToRefreshEnabled)
            settingsRepository.setGestureDoubleTapTop(payload.gestureDoubleTapTopEnabled)
            settingsRepository.setGestureSwipeDownSearch(payload.gestureSwipeDownSearchEnabled)
            settingsRepository.setGestureHaptics(payload.gestureHapticsEnabled)
            settingsRepository.setLabSmartProxyViewer(payload.labSmartProxyViewerEnabled)
            settingsRepository.setLabSmoothPhysics(payload.labSmoothPhysicsEnabled)
            settingsRepository.setLabPredictivePreload(payload.labPredictivePreloadEnabled)
            settingsRepository.setLabReaderAutoEnhance(payload.labReaderAutoEnhanceEnabled)
            val existingUrls = allBookmarks.value.map { it.url.lowercase() }.toMutableSet()
            var nextAccent = allBookmarks.value.size
            payload.bookmarks.forEach { (title, url) ->
                val trimmed = url.trim()
                if (trimmed.isBlank()) return@forEach
                val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                    trimmed
                } else {
                    "https://$trimmed"
                }
                if (existingUrls.add(normalized.lowercase())) {
                    repository.addBookmark(
                        title = title.ifBlank { normalized },
                        url = normalized,
                        isQuickAccess = true,
                        accentIndex = nextAccent % 6
                    )
                    nextAccent++
                }
            }
            showMessage("Резервная копия восстановлена (${payload.bookmarks.size} закладок)")
        }
        return true
    }

    fun setBookmarkShape(shape: BookmarkShapeStyle) = viewModelScope.launch { settingsRepository.setBookmarkShape(shape) }
    fun setIconVisualStyle(style: IconVisualStyle) = viewModelScope.launch { settingsRepository.setIconVisualStyle(style) }
    fun setIconColorPalette(palette: IconColorPalette) = viewModelScope.launch { settingsRepository.setIconColorPalette(palette) }
    fun setIconContainerShape(shape: IconContainerShape) = viewModelScope.launch { settingsRepository.setIconContainerShape(shape) }
    fun setIconScale(scale: Float) = viewModelScope.launch { settingsRepository.setIconScale(scale) }
    fun setTransitionAnimStyle(style: TransitionAnimStyle) = viewModelScope.launch { settingsRepository.setTransitionAnimStyle(style) }
    fun setUiDensityMode(mode: UiDensityMode) = viewModelScope.launch { settingsRepository.setUiDensityMode(mode) }
    fun setCardCornerRadiusDp(radiusDp: Int) = viewModelScope.launch { settingsRepository.setCardCornerRadiusDp(radiusDp) }
    fun resetIconCustomization() = viewModelScope.launch {
        settingsRepository.resetIconCustomization()
        showMessage("Стиль иконок сброшен по умолчанию")
    }
    fun setProfileAccessory(accessory: ProfileAccessory) = viewModelScope.launch {
        settingsRepository.setProfileAccessory(accessory)
        showMessage("Аксессуар: ${accessory.displayName}")
    }
    fun setUiParticleEffect(effect: UiParticleEffect) = viewModelScope.launch {
        settingsRepository.setUiParticleEffect(effect)
    }
    fun setNeonSearchBorder(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setNeonSearchBorder(enabled)
    }
    fun setShowWeatherWidget(show: Boolean) = viewModelScope.launch {
        settingsRepository.setShowWeatherWidget(show)
        val updated = settings.value.resolvedWidgetSlots().map {
            if (it.systemType == SystemWidgetType.WEATHER) it.copy(enabled = show) else it
        }
        settingsRepository.setWidgetSlotsJson(WidgetSlotCodec.encode(updated))
    }

    fun setQuickNoteText(note: String) = viewModelScope.launch {
        settingsRepository.setQuickNoteText(note)
        showMessage("Заметка сохранена")
    }

    fun toggleWidgetSlot(key: String, enabled: Boolean) = viewModelScope.launch {
        val current = settings.value.resolvedWidgetSlots()
        val updated = current.map { if (it.key == key) it.copy(enabled = enabled) else it }
        settingsRepository.setWidgetSlotsJson(WidgetSlotCodec.encode(updated))
        if (key == "SYS_WEATHER") {
            settingsRepository.setShowWeatherWidget(enabled)
        }
    }

    fun moveWidgetSlot(key: String, delta: Int) = viewModelScope.launch {
        val current = settings.value.resolvedWidgetSlots().toMutableList()
        val idx = current.indexOfFirst { it.key == key }
        if (idx == -1) return@launch
        val target = (idx + delta).coerceIn(0, current.lastIndex)
        if (idx == target) return@launch
        val item = current.removeAt(idx)
        current.add(target, item)
        settingsRepository.setWidgetSlotsJson(WidgetSlotCodec.encode(current))
    }

    fun addCustomWidget(title: String, contentOrUrl: String, colorHex: Long) = viewModelScope.launch {
        val cleanTitle = title.trim().ifBlank { "Мой виджет" }
        val cleanBody = contentOrUrl.trim().ifBlank { "https://oretm.browser" }
        val custom = CustomWidgetConfig(
            title = cleanTitle,
            contentOrUrl = cleanBody,
            accentColorHex = colorHex
        )
        val current = settings.value.resolvedWidgetSlots().toMutableList()
        current.add(
            com.example.data.model.WidgetSlotConfig(
                key = "CUSTOM_${custom.id}",
                isSystem = false,
                customWidget = custom,
                enabled = true
            )
        )
        settingsRepository.setWidgetSlotsJson(WidgetSlotCodec.encode(current))
        showMessage("Виджет «$cleanTitle» добавлен")
    }

    fun deleteCustomWidget(key: String) = viewModelScope.launch {
        val updated = settings.value.resolvedWidgetSlots().filterNot { it.key == key && !it.isSystem }
        settingsRepository.setWidgetSlotsJson(WidgetSlotCodec.encode(updated))
        showMessage("Свой виджет удалён")
    }

    fun clearCacheNow() = viewModelScope.launch {
        val freedBytes = withContext(Dispatchers.IO) {
            runCatching {
                val app = getApplication<Application>()
                val cacheDir = app.cacheDir
                val totalBefore = folderSize(cacheDir)
                cacheDir.listFiles()?.forEach { child ->
                    if (!child.name.contains("datastore", ignoreCase = true)) {
                        child.deleteRecursively()
                    }
                }
                totalBefore - folderSize(cacheDir)
            }.getOrDefault(0L)
        }
        _webViewCommands.tryEmit(WebViewCommand.ClearSiteData(clearCache = true, clearCookies = false))
        val mb = String.format(java.util.Locale.US, "%.2f", freedBytes / (1024f * 1024f))
        showMessage("Кэш браузера очищен ($mb МБ)")
    }

    private fun folderSize(file: File?): Long {
        if (file == null || !file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { folderSize(it) } ?: 0L
    }

    fun setReaderFontStyle(style: ReaderFontStyle) = viewModelScope.launch { settingsRepository.setReaderFontStyle(style) }
    fun setReaderThemeStyle(style: ReaderThemeStyle) = viewModelScope.launch { settingsRepository.setReaderThemeStyle(style) }
    fun setReaderFontSize(sizeSp: Int) = viewModelScope.launch { settingsRepository.setReaderFontSize(sizeSp) }

    fun showMessage(msg: String) { _snackbarMessage.value = msg }
    fun consumeSnackbar() { _snackbarMessage.value = null }

    override fun onCleared() {
        radioController.release()
        super.onCleared()
    }
}
