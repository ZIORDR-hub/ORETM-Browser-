package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.BookmarkEntity
import com.example.data.model.AddressBarShapeStyle
import com.example.data.model.BookmarkShapeStyle
import com.example.data.model.BrowserSettings
import com.example.data.model.CallNoteStatus
import com.example.data.model.CardVisualStyle
import com.example.data.model.CurrencyRatesInfo
import com.example.data.model.DiscoverArticle
import com.example.data.model.LocalAppStrings
import com.example.data.model.MediaPlayerState
import com.example.data.model.NewsFeedState
import com.example.data.model.NewsTopic
import com.example.data.model.NewsWorldRegion
import com.example.data.model.RadioPlayerState
import com.example.data.model.SecurityScanState
import com.example.data.model.StartFeedTab
import com.example.data.model.StartWallpaperPreset
import com.example.data.model.SystemMonitorInfo
import com.example.data.model.UiParticleEffect
import com.example.data.model.VpnState
import com.example.data.model.WeatherInfo
import com.example.ui.components.CalendarWidgetCard
import com.example.ui.components.CallNotesWidgetCard
import com.example.ui.components.DiscoverFeedSection
import com.example.ui.components.FeedTabsHeaderBar
import com.example.ui.components.FloatingLightsBackdrop
import com.example.ui.components.HeaderAccessoryWrapper
import com.example.ui.components.NeonSearchBorderWrapper
import com.example.ui.components.NewYearGarlandWrapper
import com.example.ui.components.SnowfallBackdrop
import com.example.ui.components.OretmHybridShieldCard
import com.example.ui.components.StartCustomBannersStrip
import com.example.ui.components.StartWidgetsSection
import com.example.ui.components.OretmGlobalWallpaperBackdrop
import com.example.ui.components.iridescentSheenOverlay
import com.example.ui.components.iridescentShimmerBorder
import com.example.ui.components.oretmRightClick
import com.example.ui.components.resolveGlassCardColor
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.icons.OretmRichIcons
import com.example.ui.icons.RichToolKind
import com.example.ui.theme.LocalOretmColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StartPageScreen(
    isIncognito: Boolean,
    settings: BrowserSettings,
    selectedFeedTab: StartFeedTab,
    onSelectFeedTab: (StartFeedTab) -> Unit,
    quickBookmarks: List<BookmarkEntity>,
    weatherInfo: WeatherInfo,
    currencyRatesInfo: CurrencyRatesInfo,
    newsFeedState: NewsFeedState = NewsFeedState(),
    mediaPlayerState: MediaPlayerState = MediaPlayerState(),
    systemMonitorInfo: SystemMonitorInfo = SystemMonitorInfo(),
    vpnState: VpnState = VpnState(),
    securityScanState: SecurityScanState = SecurityScanState(),
    cacheBytes: Long = 0L,
    onOpenUrl: (String) -> Unit,
    onFocusSearchBar: () -> Unit,
    onOpenPlusMenu: () -> Unit = {},
    onOpenAccountSignIn: () -> Unit = {},
    onOpenVoiceSearch: () -> Unit,
    onOpenLens: () -> Unit,
    onAddBookmarkClick: () -> Unit,
    onDeleteBookmark: (Long) -> Unit,
    onRefreshWeather: () -> Unit,
    onRefreshCurrency: () -> Unit,
    onToggleMediaPlay: () -> Unit = {},
    onNextMediaTrack: () -> Unit = {},
    onRefreshSystemMonitor: () -> Unit = {},
    onSelectNewsTopic: (NewsTopic) -> Unit = {},
    onSelectNewsRegion: (NewsWorldRegion) -> Unit = {},
    onOpenChannelManager: () -> Unit = {},
    onRefreshNewsFeed: () -> Unit = {},
    onShareArticle: (DiscoverArticle) -> Unit = {},
    onToggleLikeArticle: (String) -> Unit = {},
    onDismissArticle: (String) -> Unit = {},
    radioState: RadioPlayerState = RadioPlayerState(),
    onOpenRadioFm: () -> Unit = {},
    onOpenWorldTv: () -> Unit = {},
    onOpenNotes: () -> Unit = {},
    onOpenVpn: () -> Unit = {},
    onOpenScanner: () -> Unit = {},
    onOpenFileExplorer: () -> Unit = {},
    onAddTask: (String) -> Unit = {},
    onToggleTask: (String) -> Unit = {},
    onDeleteTask: (String) -> Unit = {},
    onAddCalendarEvent: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteCalendarEvent: (String) -> Unit = {},
    onAddCallNote: (String, String, String, CallNoteStatus) -> Unit = { _, _, _, _ -> },
    onDeleteCallNote: (String) -> Unit = {},
    onOpenBannersManager: () -> Unit = {},
    onTripleTapLogo: () -> Unit = {},
    onToggleRadioPlayPause: () -> Unit = {},
    onSaveQuickNote: (String) -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenWidgetsManager: () -> Unit,
    onOpenShieldSettings: () -> Unit,
    onToggleHttpsOnly: (Boolean) -> Unit = {},
    onClearDataOneTap: () -> Unit = {},
    onOpenRegionPicker: () -> Unit = {},
    onImageLongPress: (String, String?) -> Unit = { _, _ -> },
    onPageRightClick: () -> Unit = {},
    onLinkRightClick: (String, String) -> Unit = { _, _ -> },
    onSaveArticleBookmark: (String, String) -> Unit = { _, _ -> },
    onDiscussArticleInAi: (DiscoverArticle, List<String>) -> Unit = { _, _ -> },
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    val strings = LocalAppStrings.current
    val isDesktop = com.example.ui.components.LocalIsDesktopLayout.current
    val desktopMaxWidth = com.example.ui.components.LocalDesktopMaxWidth.current
    val heroSearchMaxWidth = if (isDesktop) 820.dp else 600.dp
    val bookmarksPerPage = if (isDesktop) 10 else 5
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    var refreshSpinCount by remember { mutableIntStateOf(0) }
    val refreshRotation by animateFloatAsState(
        targetValue = refreshSpinCount * 360f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "floating_refresh_spin"
    )

    var logoTapCount by remember { mutableIntStateOf(0) }
    var lastLogoTapMs by remember { mutableLongStateOf(0L) }
    val handleLogoTap = {
        val now = System.currentTimeMillis()
        if (now - lastLogoTapMs <= 700L) logoTapCount += 1 else logoTapCount = 1
        lastLogoTapMs = now
        if (logoTapCount >= 3) {
            logoTapCount = 0
            onTripleTapLogo()
        }
    }

    val formattedDate = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date())
            .replaceFirstChar { it.uppercase() }
    }

    val accentPairs = remember {
        listOf(
            Color(0xFF3B82F6) to Color(0xFF2563EB),
            Color(0xFFEC4899) to Color(0xFFF97316),
            Color(0xFFEF4444) to Color(0xFFF43F5E),
            Color(0xFF64748B) to Color(0xFF94A3B8),
            Color(0xFF0EA5E9) to Color(0xFF0284C7),
            Color(0xFF10B981) to Color(0xFF14B8A6)
        )
    }

    val iconShape = when (settings.bookmarkShape) {
        BookmarkShapeStyle.CIRCLE -> CircleShape
        BookmarkShapeStyle.SQUIRCLE -> RoundedCornerShape(16.dp)
        BookmarkShapeStyle.SOFT_RECT -> RoundedCornerShape(12.dp)
    }

    val hasBackdrop = !isIncognito && (
        settings.wallpaperPreset != StartWallpaperPreset.CLEAN_THEME ||
            settings.customWallpaperPath.isNotBlank() || ext.isDark
        )
    val cardColor = resolveGlassCardColor(
        visualStyle = settings.cardVisualStyle,
        cardOpacity = settings.cardOpacity,
        hasWallpaperOrDark = ext.isDark || settings.wallpaperPreset != StartWallpaperPreset.CLEAN_THEME || settings.customWallpaperPath.isNotBlank(),
        surfaceFallback = MaterialTheme.colorScheme.surface,
        surfaceVariantFallback = MaterialTheme.colorScheme.surfaceVariant
    )
    val cardBorder = BorderStroke(
        width = 0.9.dp,
        color = if (ext.isDark || settings.wallpaperPreset != StartWallpaperPreset.CLEAN_THEME || settings.customWallpaperPath.isNotBlank()) {
            Color.White.copy(alpha = 0.18f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        }
    )
    val searchPillShape = if (settings.addressBarShape == AddressBarShapeStyle.PILL) {
        RoundedCornerShape(28.dp)
    } else {
        RoundedCornerShape(14.dp)
    }
    val isRichAnimated = settings.animationsEnabled && !settings.powerSavingEnabled && !settings.optimizedModeEnabled
    val likedArticleIds = remember(settings.likedArticleIdsJson) { settings.resolvedLikedArticleIds() }
    val dismissedArticleIds = remember(settings.dismissedArticleIdsJson) { settings.resolvedDismissedArticleIds() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .let { base ->
                if (isDesktop) base.oretmRightClick(onRightClick = onPageRightClick)
                else base
            }
    ) {
        // 1. Unified Wallpaper Layer (blur, saturation, and breathable dim scrim)
        OretmGlobalWallpaperBackdrop(
            settings = settings,
            isIncognito = isIncognito,
            modifier = Modifier.fillMaxSize()
        )
        if (!isIncognito) {
            // Delicate starry constellation hero overlay (Mi Browser visual benchmark)
            StarryConstellationOverlay(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )
        }

        val showSnow = !isIncognito && !settings.optimizedModeEnabled && when (settings.uiParticleEffect) {
            UiParticleEffect.SNOW -> true
            UiParticleEffect.AUTO_BY_THEME -> ext.isNewYear
            UiParticleEffect.FLOATING_LIGHTS, UiParticleEffect.NONE -> false
        }
        val showFloatingLights = !isIncognito && !settings.optimizedModeEnabled && when (settings.uiParticleEffect) {
            UiParticleEffect.FLOATING_LIGHTS -> true
            UiParticleEffect.AUTO_BY_THEME -> !ext.isNewYear && (ext.isCyberpunk || ext.isAurora || ext.isGlass)
            UiParticleEffect.SNOW, UiParticleEffect.NONE -> false
        }
        SnowfallBackdrop(
            enabled = showSnow,
            animated = isRichAnimated
        )
        FloatingLightsBackdrop(
            enabled = showFloatingLights,
            animated = isRichAnimated,
            primaryColor = ext.gradientStart,
            secondaryColor = ext.gradientEnd
        )

        // 2. Main Clean Scrollable Canvas
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("start_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Hero Logo (compact, clean, centered — triple-tap triggers Starfall Easter egg)
            item(key = "hero_logo") {
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + slideInVertically { -12 }
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = heroSearchMaxWidth)
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isIncognito) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                OretmIcons.Incognito(size = 42.dp, tint = Color(0xFF60A5FA))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = strings.incognitoTitle,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        color = if (hasBackdrop) Color(0xFF0C1220).copy(alpha = 0.34f)
                                        else Color.Transparent
                                    )
                                    .iridescentShimmerBorder(
                                        enabled = hasBackdrop && !settings.optimizedModeEnabled,
                                        animated = isRichAnimated,
                                        shape = RoundedCornerShape(20.dp),
                                        borderWidth = 1.dp,
                                        alpha = 0.52f
                                    )
                                    .iridescentSheenOverlay(
                                        enabled = !settings.optimizedModeEnabled,
                                        animated = isRichAnimated,
                                        cornerRadiusDp = 20.dp,
                                        alpha = 0.12f
                                    )
                                    .clickable(onClick = handleLogoTap)
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                                    .testTag("start_hero_logo_easter_egg")
                            ) {
                                HeaderAccessoryWrapper(accessory = settings.profileAccessory) {
                                    OretmIcons.BrandGlobeLogo(size = 38.dp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "ORETM Browser",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.5).sp
                                    ),
                                    color = if (hasBackdrop) Color.White else MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            }

            // Single Outlined/Pill Search Capsule
            item(key = "hero_search_capsule") {
                val cornerRadius = if (settings.addressBarShape == AddressBarShapeStyle.PILL) 28f else 14f
                NewYearGarlandWrapper(
                    enabled = !isIncognito && ext.isNewYear && !settings.optimizedModeEnabled,
                    animated = isRichAnimated,
                    cornerRadiusDp = cornerRadius,
                    modifier = Modifier
                        .widthIn(max = heroSearchMaxWidth)
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                ) {
                    NeonSearchBorderWrapper(
                        enabled = !isIncognito && !settings.optimizedModeEnabled && (settings.neonSearchBorderEnabled || ext.isCyberpunk),
                        animated = isRichAnimated,
                        cornerRadiusDp = cornerRadius,
                        primaryColor = ext.gradientStart,
                        secondaryColor = ext.gradientEnd
                    ) {
                        StartSearchCapsuleContent(
                            isIncognito = isIncognito,
                            settings = settings,
                            hasBackdrop = hasBackdrop,
                            isRichAnimated = isRichAnimated,
                            searchPillShape = searchPillShape,
                            onFocusSearchBar = onFocusSearchBar,
                            onOpenPlusMenu = onOpenPlusMenu,
                            onOpenVoiceSearch = onOpenVoiceSearch,
                            onOpenLens = onOpenLens
                        )
                    }
                }
            }

            // Single Horizontal Row of Quick Bookmark Icons (5 mobile / up to 10 desktop) + Page Indicator Dots
            item(key = "quick_bookmarks_single_row") {
                val pages = remember(quickBookmarks, bookmarksPerPage) {
                    if (quickBookmarks.isEmpty()) listOf(emptyList())
                    else quickBookmarks.chunked(bookmarksPerPage)
                }
                val pagerState = rememberPagerState(pageCount = { pages.size })

                Column(
                    modifier = Modifier
                        .widthIn(max = if (isDesktop) 1080.dp else 600.dp)
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                        .testTag("quick_bookmarks_row"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth()
                    ) { pageIdx ->
                        val pageItems = pages[pageIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pageItems.forEachIndexed { idx, bm ->
                                val pair = accentPairs[(bm.accentIndex + idx).mod(accentPairs.size)]
                                SingleRowBookmarkTile(
                                    item = bm,
                                    accentStart = pair.first,
                                    accentEnd = pair.second,
                                    iconShape = iconShape,
                                    hasBackdrop = hasBackdrop,
                                    onOpen = { onOpenUrl(bm.url) },
                                    onDelete = { onDeleteBookmark(bm.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            val remaining = bookmarksPerPage - pageItems.size
                            if (remaining > 0) {
                                // First empty slot is a clean "+" add bookmark tile
                                AddBookmarkSlotTile(
                                    iconShape = iconShape,
                                    hasBackdrop = hasBackdrop,
                                    onClick = onAddBookmarkClick,
                                    modifier = Modifier.weight(1f)
                                )
                                repeat((remaining - 1).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Page Indicator Dots (— •)
                    if (pages.size > 1) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.testTag("bookmarks_page_dots")
                        ) {
                            repeat(pages.size) { idx ->
                                val isActive = pagerState.currentPage == idx
                                Box(
                                    modifier = Modifier
                                        .width(if (isActive) 18.dp else 6.dp)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isActive) Color.White
                                            else Color.White.copy(alpha = 0.35f)
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Hybrid ORETM Shield (Brave stats + Firefox HTTPS-only & 1-click reset + Chrome M3 + Xiaomi cleanliness)
            item(key = "oretm_hybrid_shield") {
                OretmHybridShieldCard(
                    totalBlocked = settings.totalBlockedEver,
                    httpsOnlyEnabled = settings.httpsOnlyMode,
                    shieldActive = settings.blockAdTrackers,
                    hasBackdrop = hasBackdrop,
                    onToggleHttpsOnly = onToggleHttpsOnly,
                    onClearDataOneTap = onClearDataOneTap,
                    onOpenShieldSettings = onOpenShieldSettings,
                    modifier = Modifier.padding(bottom = 14.dp)
                )
            }

            // Live Radio mini pill when streaming in background
            if (!isIncognito && (radioState.isPlaying || radioState.isBuffering) && radioState.currentStation != null) {
                val activeStation = radioState.currentStation!!
                item(key = "mini_radio_pill") {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = desktopMaxWidth)
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenRadioFm)
                            .testTag("start_mini_radio_bar"),
                        shape = RoundedCornerShape(18.dp),
                        color = Color(activeStation.accentHex).copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color(activeStation.accentHex).copy(alpha = 0.60f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(activeStation.accentHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                OretmMenuIcons.RadioIcon(size = 18.dp, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeStation.name,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = radioState.statusMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.80f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = onToggleRadioPlayPause,
                                modifier = Modifier.testTag("start_mini_radio_toggle")
                            ) {
                                OretmMenuIcons.PauseIcon(size = 18.dp, tint = Color.White)
                            }
                        }
                    }
                }
            }

            // Horizontal Feed Tab Bar: For You | Для вас | News | Погода и Виджеты | Bildlich |≡
            if (!isIncognito) {
                item(key = "feed_tabs_bar") {
                    FeedTabsHeaderBar(
                        selectedTab = selectedFeedTab,
                        hasBackdrop = hasBackdrop,
                        onSelectTab = onSelectFeedTab,
                        onOpenChannelManager = onOpenChannelManager,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }

                if (selectedFeedTab == StartFeedTab.WIDGETS) {
                    // Compact Weather + Currency + Account Bar
                    item(key = "widgets_weather_summary") {
                        CompactWeatherCurrencyHeader(
                            weatherInfo = weatherInfo,
                            currencyRatesInfo = currencyRatesInfo,
                            settings = settings,
                            formattedDate = formattedDate,
                            cardColor = cardColor,
                            cardBorder = cardBorder,
                            onRefreshWeather = onRefreshWeather,
                            onRefreshCurrency = onRefreshCurrency,
                            onOpenAccountSignIn = onOpenAccountSignIn,
                            onOpenRegionPicker = onOpenRegionPicker
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // New System Widget 1: Calendar
                    item(key = "widgets_calendar_card") {
                        Box(modifier = Modifier.widthIn(max = desktopMaxWidth).fillMaxWidth()) {
                            CalendarWidgetCard(
                                events = settings.resolvedCalendarEvents(),
                                cardColor = cardColor,
                                cardBorder = cardBorder,
                                onAddEvent = onAddCalendarEvent,
                                onDeleteEvent = onDeleteCalendarEvent
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // New System Widget 2: Call Notes
                    item(key = "widgets_call_notes_card") {
                        Box(modifier = Modifier.widthIn(max = desktopMaxWidth).fillMaxWidth()) {
                            CallNotesWidgetCard(
                                notes = settings.resolvedCallNotes(),
                                cardColor = cardColor,
                                cardBorder = cardBorder,
                                onAddCallNote = onAddCallNote,
                                onDeleteCallNote = onDeleteCallNote
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Quick Action Strip: Radio FM, World TV, Notes, Themes, Widgets
                    item(key = "widgets_quick_actions") {
                        Column(
                            modifier = Modifier.widthIn(max = desktopMaxWidth).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CompactSystemToolTile(
                                    title = "Радио ФМ",
                                    subtitle = if (radioState.isPlaying) "В эфире" else "10 волн",
                                    accent = Color(0xFFEC4899),
                                    cardColor = cardColor,
                                    cardBorder = cardBorder,
                                    testTag = "start_quick_radio",
                                    onClick = onOpenRadioFm,
                                    modifier = Modifier.weight(1f)
                                ) { OretmRichIcons.ToolIconBadge(kind = RichToolKind.RADIO, size = 34.dp) }

                                CompactSystemToolTile(
                                    title = "Всемирный ТВ",
                                    subtitle = "12 эфиров",
                                    accent = Color(0xFF0EA5E9),
                                    cardColor = cardColor,
                                    cardBorder = cardBorder,
                                    testTag = "start_quick_tv",
                                    onClick = onOpenWorldTv,
                                    modifier = Modifier.weight(1f)
                                ) { OretmRichIcons.ToolIconBadge(kind = RichToolKind.WORLD_TV, size = 34.dp) }

                                CompactSystemToolTile(
                                    title = "Заметки",
                                    subtitle = if (settings.quickNoteText.isBlank()) "Пусто" else "Есть текст",
                                    accent = Color(0xFFF59E0B),
                                    cardColor = cardColor,
                                    cardBorder = cardBorder,
                                    testTag = "start_quick_notes",
                                    onClick = onOpenNotes,
                                    modifier = Modifier.weight(1f)
                                ) { OretmRichIcons.ToolIconBadge(kind = RichToolKind.NOTES, size = 34.dp) }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = cardColor,
                                    border = cardBorder,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onOpenWidgetsManager)
                                        .testTag("start_widgets_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        OretmMenuIcons.SparkleAi(size = 16.dp, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Настройка виджетов",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = cardColor,
                                    border = cardBorder,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = onOpenCustomization)
                                        .testTag("start_customize_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        OretmIcons.BrushCustomize(size = 16.dp, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Темы и обои",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Custom Banners Strip
                    item(key = "widgets_banners") {
                        val enabledBanners = remember(settings.customBannersJson) {
                            settings.resolvedCustomBanners().filter { it.enabled }
                        }
                        if (enabledBanners.isNotEmpty()) {
                            StartCustomBannersStrip(
                                banners = enabledBanners,
                                onOpenTarget = onOpenUrl,
                                onManageBanners = onOpenBannersManager
                            )
                        }
                    }

                    // Full Tabbed System Widgets Carousel (VPN, Scanner, Monitor, Tasks, etc.)
                    item(key = "widgets_carousel_section") {
                        StartWidgetsSection(
                            settings = settings,
                            weatherInfo = weatherInfo,
                            currencyRatesInfo = currencyRatesInfo,
                            mediaPlayerState = mediaPlayerState,
                            systemMonitorInfo = systemMonitorInfo,
                            vpnState = vpnState,
                            securityScanState = securityScanState,
                            cacheBytes = cacheBytes,
                            cardColor = cardColor,
                            cardBorder = cardBorder,
                            formattedDate = formattedDate,
                            onRefreshWeather = onRefreshWeather,
                            onRefreshCurrency = onRefreshCurrency,
                            onToggleMediaPlay = onToggleMediaPlay,
                            onNextMediaTrack = onNextMediaTrack,
                            onRefreshSystemMonitor = onRefreshSystemMonitor,
                            onSaveQuickNote = onSaveQuickNote,
                            onOpenShieldSettings = onOpenShieldSettings,
                            onOpenVpn = onOpenVpn,
                            onOpenScanner = onOpenScanner,
                            onOpenFileExplorer = onOpenFileExplorer,
                            onAddTask = onAddTask,
                            onToggleTask = onToggleTask,
                            onDeleteTask = onDeleteTask,
                            onAddCalendarEvent = onAddCalendarEvent,
                            onDeleteCalendarEvent = onDeleteCalendarEvent,
                            onAddCallNote = onAddCallNote,
                            onDeleteCallNote = onDeleteCallNote,
                            onOpenUrl = onOpenUrl,
                            onShowMessage = onShowMessage
                        )
                    }
                } else {
                    item(key = "feed_content_${selectedFeedTab.name}") {
                        DiscoverFeedSection(
                            selectedTab = selectedFeedTab,
                            userRegion = settings.region,
                            feedState = newsFeedState,
                            likedArticleIds = likedArticleIds,
                            dismissedArticleIds = dismissedArticleIds,
                            hasBackdrop = hasBackdrop,
                            cardColor = cardColor,
                            cardBorder = cardBorder,
                            onSelectTopic = onSelectNewsTopic,
                            onSelectRegion = onSelectNewsRegion,
                            onRefreshFeed = onRefreshNewsFeed,
                            onOpenArticle = onOpenUrl,
                            onShareArticle = onShareArticle,
                            onToggleLike = onToggleLikeArticle,
                            onDismissArticle = onDismissArticle,
                            onOpenChannelManager = onOpenChannelManager,
                            onOpenRegionPicker = onOpenRegionPicker,
                            onImageLongPress = onImageLongPress,
                            onLinkRightClick = onLinkRightClick,
                            onSaveBookmark = onSaveArticleBookmark,
                            onDiscussInAi = onDiscussArticleInAi
                        )
                    }
                }
            }
        }

        // 3. Floating Circular Refresh Button (Bottom-Right above Bottom Nav Bar)
        if (!isIncognito) {
            Surface(
                shape = CircleShape,
                color = LocalOretmColors.current.bgCard.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, LocalOretmColors.current.glassBorder),
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 14.dp)
                    .size(50.dp)
                    .clip(CircleShape)
                    .clickable {
                        refreshSpinCount += 1
                        onRefreshNewsFeed()
                        onRefreshWeather()
                        onRefreshCurrency()
                    }
                    .testTag("start_floating_refresh_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    OretmIcons.Refresh(
                        size = 22.dp,
                        tint = LocalOretmColors.current.accent,
                        modifier = Modifier.graphicsLayer { rotationZ = refreshRotation }
                    )
                }
            }
        }
    }
}

@Composable
private fun StarryConstellationOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val lineColor = Color(0xFF7DD3FC).copy(alpha = 0.18f)
        val starColor = Color(0xFFE0F2FE)

        // Subtle left constellation
        val leftPts = listOf(
            Offset(w * 0.10f, h * 0.20f),
            Offset(w * 0.17f, h * 0.34f),
            Offset(w * 0.24f, h * 0.24f),
            Offset(w * 0.30f, h * 0.42f)
        )
        for (i in 0 until leftPts.lastIndex) {
            drawLine(lineColor, leftPts[i], leftPts[i + 1], strokeWidth = 1.dp.toPx())
        }
        leftPts.forEachIndexed { idx, p ->
            drawCircle(starColor.copy(alpha = if (idx % 2 == 0) 0.55f else 0.38f), 2.dp.toPx(), p)
        }

        // Subtle right constellation
        val rightPts = listOf(
            Offset(w * 0.72f, h * 0.26f),
            Offset(w * 0.80f, h * 0.16f),
            Offset(w * 0.88f, h * 0.30f),
            Offset(w * 0.94f, h * 0.18f)
        )
        for (i in 0 until rightPts.lastIndex) {
            drawLine(lineColor, rightPts[i], rightPts[i + 1], strokeWidth = 1.dp.toPx())
        }
        rightPts.forEachIndexed { idx, p ->
            drawCircle(starColor.copy(alpha = if (idx == 1) 0.62f else 0.36f), 1.9.dp.toPx(), p)
        }

        // Extra ambient star specks
        val specks = listOf(
            Offset(w * 0.06f, h * 0.52f) to 1.2f,
            Offset(w * 0.40f, h * 0.12f) to 1.4f,
            Offset(w * 0.58f, h * 0.18f) to 1.1f,
            Offset(w * 0.66f, h * 0.48f) to 1.3f,
            Offset(w * 0.84f, h * 0.54f) to 1.1f,
            Offset(w * 0.36f, h * 0.60f) to 1.0f
        )
        specks.forEach { (pt, r) ->
            drawCircle(Color.White.copy(alpha = 0.28f), r.dp.toPx(), pt)
        }
    }
}

@Composable
private fun StartSearchCapsuleContent(
    isIncognito: Boolean,
    settings: BrowserSettings,
    hasBackdrop: Boolean,
    isRichAnimated: Boolean,
    searchPillShape: RoundedCornerShape,
    onFocusSearchBar: () -> Unit,
    onOpenPlusMenu: () -> Unit,
    onOpenVoiceSearch: () -> Unit,
    onOpenLens: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalOretmColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(searchPillShape)
            .iridescentShimmerBorder(
                enabled = hasBackdrop && !isIncognito && !settings.optimizedModeEnabled,
                animated = isRichAnimated,
                shape = searchPillShape,
                borderWidth = 1.3.dp,
                alpha = 0.78f
            )
            .clickable(onClick = onFocusSearchBar)
            .testTag("start_page_search_pill"),
        shape = searchPillShape,
        color = if (hasBackdrop) ext.bgCard.copy(alpha = 0.56f)
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        border = if (!hasBackdrop || isIncognito || settings.optimizedModeEnabled) {
            BorderStroke(
                width = 1.1.dp,
                color = if (hasBackdrop) ext.glassBorder
                else MaterialTheme.colorScheme.outline
            )
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OretmIcons.SearchEngineGlyph(engine = settings.searchEngine, size = 21.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (isIncognito) "${strings.incognitoTitle}..."
                else "Введите URL или поисковый ...",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = if (hasBackdrop) ext.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (settings.voiceSuggestionsEnabled) {
                IconButton(
                    onClick = onOpenVoiceSearch,
                    modifier = Modifier.testTag("start_voice_button")
                ) {
                    OretmIcons.Mic(
                        size = 21.dp,
                        tint = if (hasBackdrop) ext.textPrimary.copy(alpha = 0.94f)
                        else MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(
                onClick = onOpenLens,
                modifier = Modifier.testTag("start_lens_button")
            ) {
                OretmMenuIcons.LensCamera(
                    size = 21.dp,
                    tint = if (hasBackdrop) Color.White.copy(alpha = 0.90f)
                    else MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onOpenPlusMenu,
                modifier = Modifier.testTag("start_search_plus_button")
            ) {
                OretmIcons.Plus(
                    size = 20.dp,
                    tint = if (hasBackdrop) Color.White.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SingleRowBookmarkTile(
    item: BookmarkEntity,
    accentStart: Color,
    accentEnd: Color,
    iconShape: androidx.compose.ui.graphics.Shape,
    hasBackdrop: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (brandPrimary, brandSecondary) = remember(item.url, accentStart, accentEnd) {
        OretmIcons.quickSiteBrandColors(item.url, accentStart, accentEnd)
    }
    val tileHover = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isHovered by tileHover.collectIsHoveredAsState()
    var showTileMenu by remember(item.id) { mutableStateOf(false) }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (isHovered) Color.White.copy(alpha = if (hasBackdrop) 0.10f else 0.06f)
                    else Color.Transparent
                )
                .oretmRightClick { showTileMenu = true }
                .combinedClickable(
                    interactionSource = tileHover,
                    indication = androidx.compose.foundation.LocalIndication.current,
                    onClick = onOpen,
                    onLongClick = { showTileMenu = true }
                )
                .padding(vertical = 4.dp, horizontal = 2.dp)
                .testTag("bookmark_tile_${item.title}"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            com.example.ui.icons.OretmStyledIconTile(
                brandColor = brandPrimary,
                brandSecondary = brandSecondary,
                baseSize = 48.dp
            ) { glyphTint, _ ->
                OretmIcons.QuickSiteGlyph(
                    url = item.url,
                    title = item.title,
                    tint = glyphTint,
                    size = 26.dp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = if (hasBackdrop) Color.White.copy(alpha = 0.90f)
                else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
        androidx.compose.material3.DropdownMenu(
            expanded = showTileMenu,
            onDismissRequest = { showTileMenu = false }
        ) {
            androidx.compose.material3.DropdownMenuItem(
                text = { Text("Открыть сайт") },
                onClick = { showTileMenu = false; onOpen() }
            )
            androidx.compose.material3.DropdownMenuItem(
                text = { Text("Удалить с панели") },
                onClick = { showTileMenu = false; onDelete() }
            )
        }
    }
}

@Composable
private fun AddBookmarkSlotTile(
    iconShape: androidx.compose.ui.graphics.Shape,
    hasBackdrop: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hoverSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val isHovered by hoverSource.collectIsHoveredAsState()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isHovered) Color.White.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(
                interactionSource = hoverSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("add_quick_bookmark_button"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        com.example.ui.icons.OretmStyledIconTile(
            brandColor = Color(0xFF334155),
            brandSecondary = Color(0xFF1E293B),
            baseSize = 48.dp
        ) { glyphTint, _ ->
            OretmIcons.Plus(size = 22.dp, tint = glyphTint)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Добавить",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = if (hasBackdrop) Color.White.copy(alpha = 0.72f)
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun CompactWeatherCurrencyHeader(
    weatherInfo: WeatherInfo,
    currencyRatesInfo: CurrencyRatesInfo,
    settings: BrowserSettings,
    formattedDate: String,
    cardColor: Color,
    cardBorder: BorderStroke,
    onRefreshWeather: () -> Unit,
    onRefreshCurrency: () -> Unit,
    onOpenAccountSignIn: () -> Unit,
    onOpenRegionPicker: () -> Unit = {}
) {
    val quoteCode = if (settings.region.currencyCode == currencyRatesInfo.baseCode) "USD" else settings.region.currencyCode
    val rateVal = currencyRatesInfo.rates[quoteCode]
    val rateLabel = if (rateVal != null && rateVal > 0.0) {
        if (rateVal >= 10.0) String.format(Locale.US, "%s %.1f", quoteCode, rateVal)
        else String.format(Locale.US, "%s %.2f", quoteCode, rateVal)
    } else quoteCode

    Row(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = cardColor,
            border = cardBorder,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 58.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onRefreshWeather)
                .testTag("start_status_strip")
        ) {
            Row(
                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OretmIcons.WeatherVector(weatherCode = weatherInfo.weatherCode, size = 28.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${weatherInfo.city} • ${weatherInfo.temperatureC ?: "--"}${weatherInfo.unitSymbol}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$formattedDate • ${weatherInfo.conditionLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onOpenRegionPicker,
                    modifier = Modifier.testTag("weather_region_picker_button")
                ) {
                    OretmMenuIcons.RegionGlobe(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = cardColor,
            border = cardBorder,
            modifier = Modifier
                .heightIn(min = 58.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenRegionPicker)
                .testTag("currency_region_picker_button")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = rateLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF10B981)
                )
                Text(
                    text = "к 1 ${currencyRatesInfo.baseCode} • сменить",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = cardColor,
            border = cardBorder,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onOpenAccountSignIn)
                .testTag("start_account_pill")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(settings.accountProvider.accentHex)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (settings.isSignedIn) {
                            settings.accountName.take(1).uppercase().ifBlank { "O" }
                        } else {
                            settings.accountProvider.badgeCode.take(1)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactSystemToolTile(
    title: String,
    subtitle: String,
    accent: Color,
    cardColor: Color,
    cardBorder: BorderStroke,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 82.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
