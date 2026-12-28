package com.example

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricPrompt
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AddressBarPosition
import com.example.data.model.LocalAppStrings
import com.example.data.model.SettingsSubPage
import com.example.data.model.StartFeedTab
import com.example.data.model.appStringsFor
import com.example.ui.components.AccountSignInDialog
import com.example.ui.components.AddBookmarkDialog
import com.example.ui.components.BottomBarQuickActionsSheet
import com.example.ui.components.BrowserAddressBar
import com.example.ui.components.BrowserBottomNavBar
import com.example.ui.components.CalculatorDialog
import com.example.ui.components.ChromeQuickMenuOverlay
import com.example.ui.components.DeleteBrowsingDataDialog
import com.example.ui.components.FindInPageBar
import com.example.ui.components.QrShareSheet
import com.example.ui.components.RecentTabsSheet
import com.example.ui.components.SearchPlusMenuOverlay
import com.example.ui.components.TabGroupDialog
import com.example.ui.components.TranslateLanguageDialog
import com.example.ui.components.VoiceSearchModal
import com.example.ui.components.AssistantSheetOverlay
import com.example.ui.components.DangerousDownloadDialog
import com.example.ui.components.DprkEasterEggOverlay
import com.example.ui.components.OretmAiEasterEggOverlay
import com.example.ui.components.ParentalPinDialog
import com.example.ui.components.QuickRegionPickerDialog
import com.example.ui.components.ScreenTimeLockOverlay
import com.example.ui.components.SeasonalStarfallOverlay
import android.graphics.Bitmap
import android.graphics.Canvas
import com.example.ui.components.PageScreenshotDialog
import com.example.ui.components.PasswordGeneratorDialog
import com.example.ui.components.QrGeneratorDialog
import com.example.ui.components.SpeedtestDialog
import com.example.ui.components.TimerStopwatchDialog
import com.example.ui.components.ToolsAndGamesSheet
import com.example.ui.components.UnitConverterDialog
import com.example.ui.components.WelcomeOnboardingModal
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ChannelManagerScreen
import com.example.ui.screens.CurrencyCryptoScreen
import com.example.ui.screens.CustomizationScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.FileExplorerScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LensScannerScreen
import com.example.ui.screens.OretmVpnScreen
import com.example.ui.screens.RadioFmScreen
import com.example.ui.screens.ReaderModeScreen
import com.example.ui.screens.SearchResultsScreen
import com.example.ui.screens.SecurityScannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StartPageScreen
import com.example.ui.screens.TabSwitcherScreen
import com.example.ui.screens.UnifiedLibraryScreen
import com.example.ui.screens.WebViewContainer
import com.example.ui.screens.WorldTvScreen
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.OretmBrowserTheme
import com.example.ui.viewmodel.BrowserOverlayScreen
import com.example.ui.viewmodel.BrowserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        val app = application
        setContent {
            val browserViewModel: BrowserViewModel = viewModel(
                factory = remember(app) {
                    object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return BrowserViewModel(app) as T
                        }
                    }
                }
            )
            OretmBrowserApp(viewModel = browserViewModel)
        }
    }
}

@Composable
fun OretmBrowserApp(
    viewModel: BrowserViewModel = viewModel()
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val tabs by viewModel.tabs.collectAsStateWithLifecycle()
    val activeTabId by viewModel.activeTabId.collectAsStateWithLifecycle()
    val closedTabs by viewModel.closedTabs.collectAsStateWithLifecycle()
    val activeScreen by viewModel.activeScreen.collectAsStateWithLifecycle()
    val settingsSubPage by viewModel.settingsSubPage.collectAsStateWithLifecycle()
    val quickBookmarks by viewModel.quickAccessBookmarks.collectAsStateWithLifecycle()
    val allBookmarks by viewModel.allBookmarks.collectAsStateWithLifecycle()
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    val downloadItems by viewModel.downloadItems.collectAsStateWithLifecycle()
    val siteExceptions by viewModel.siteExceptions.collectAsStateWithLifecycle()
    val credentials by viewModel.savedCredentials.collectAsStateWithLifecycle()
    val addresses by viewModel.savedAddresses.collectAsStateWithLifecycle()
    val payments by viewModel.savedPayments.collectAsStateWithLifecycle()
    val weatherInfo by viewModel.weatherInfo.collectAsStateWithLifecycle()
    val currencyRatesInfo by viewModel.currencyRatesInfo.collectAsStateWithLifecycle()
    val newsFeedState by viewModel.newsFeedState.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val searchPageState by viewModel.searchPageState.collectAsStateWithLifecycle()
    val radioState by viewModel.radioState.collectAsStateWithLifecycle()
    val showDprkEasterEgg by viewModel.showDprkEasterEgg.collectAsStateWithLifecycle()
    val showStarfallEasterEgg by viewModel.showStarfallEasterEgg.collectAsStateWithLifecycle()
    val showAssistantSheet by viewModel.showAssistantSheet.collectAsStateWithLifecycle()
    val assistantState by viewModel.assistantState.collectAsStateWithLifecycle()
    val mediaPlayerState by viewModel.mediaPlayerState.collectAsStateWithLifecycle()
    val systemMonitorInfo by viewModel.systemMonitorInfo.collectAsStateWithLifecycle()
    val vpnState by viewModel.vpnState.collectAsStateWithLifecycle()
    val securityScanState by viewModel.securityScanState.collectAsStateWithLifecycle()
    val cacheSizeBytes by viewModel.cacheSizeBytes.collectAsStateWithLifecycle()
    val unifiedLibraryInitialTab by viewModel.unifiedLibraryInitialTab.collectAsStateWithLifecycle()
    val customizationInitialTab by viewModel.customizationInitialTab.collectAsStateWithLifecycle()
    val readerArticle by viewModel.readerArticle.collectAsStateWithLifecycle()
    val findInPageState by viewModel.findInPageState.collectAsStateWithLifecycle()

    val showQuickMenu by viewModel.showQuickMenu.collectAsStateWithLifecycle()
    val showVoiceSearch by viewModel.showVoiceSearch.collectAsStateWithLifecycle()
    val showQrShare by viewModel.showQrShare.collectAsStateWithLifecycle()
    val showAddBookmarkDialog by viewModel.showAddBookmarkDialog.collectAsStateWithLifecycle()
    val showTabGroupDialog by viewModel.showTabGroupDialog.collectAsStateWithLifecycle()
    val showDeleteDataDialog by viewModel.showDeleteDataDialog.collectAsStateWithLifecycle()
    val showRecentTabsSheet by viewModel.showRecentTabsSheet.collectAsStateWithLifecycle()
    val showTranslateDialog by viewModel.showTranslateDialog.collectAsStateWithLifecycle()
    val showAccountSignInDialog by viewModel.showAccountSignInDialog.collectAsStateWithLifecycle()
    val pendingLensUri by viewModel.pendingLensUri.collectAsStateWithLifecycle()
    val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
    val isSettingsLoaded by viewModel.isSettingsLoaded.collectAsStateWithLifecycle()
    val forceShowOnboarding by viewModel.forceShowOnboarding.collectAsStateWithLifecycle()
    val onboardingDismissed by viewModel.onboardingDismissed.collectAsStateWithLifecycle()
    val focusAddressBarSignal by viewModel.focusAddressBarSignal.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val threatLog by viewModel.threatLog.collectAsStateWithLifecycle()
    val pendingPinRequest by viewModel.pendingPinRequest.collectAsStateWithLifecycle()
    val pendingDangerousDownload by viewModel.pendingDangerousDownload.collectAsStateWithLifecycle()
    val activeOretmAiEasterEgg by viewModel.activeOretmAiEasterEgg.collectAsStateWithLifecycle()

    var showSearchPlusMenu by remember { mutableStateOf(false) }
    var showQuickRegionPicker by remember { mutableStateOf(false) }
    var showStandaloneNoteDialog by remember { mutableStateOf(false) }
    var showToolsSheet by remember { mutableStateOf(false) }
    var showBottomQuickActions by remember { mutableStateOf(false) }
    var showCalculatorDialog by remember { mutableStateOf(false) }
    var showSpeedtestDialog by remember { mutableStateOf(false) }
    var showPasswordGenDialog by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }
    var showQrGeneratorDialog by remember { mutableStateOf(false) }
    var showUnitConverterDialog by remember { mutableStateOf(false) }
    var capturedScreenshot by remember { mutableStateOf<Bitmap?>(null) }
    var showScreenshotDialog by remember { mutableStateOf(false) }
    var selectedFeedTab by remember { mutableStateOf(StartFeedTab.FOR_YOU) }
    val sitePermissionsStore = remember(context) { com.example.data.local.SitePermissionsStore(context) }
    val securityStore = remember(context) { com.example.data.local.BiometricSecurityStore(context) }
    val secState by securityStore.state.collectAsStateWithLifecycle()
    var pendingBiometricGate by remember { mutableStateOf<Pair<com.example.data.local.BiometricGateTarget, () -> Unit>?>(null) }
    var dismissedHttpWarningUrl by remember { mutableStateOf<String?>(null) }
    var showSiteLockSheet by remember { mutableStateOf(false) }
    val eyeCarePrefs = remember(context) { context.getSharedPreferences("oretm_eyecare_prefs", Context.MODE_PRIVATE) }
    var eyeCareEnabled by remember { mutableStateOf(eyeCarePrefs.getBoolean("eye_care_enabled", false)) }
    val toggleEyeCare: () -> Unit = {
        val next = !eyeCareEnabled
        eyeCareEnabled = next
        eyeCarePrefs.edit().putBoolean("eye_care_enabled", next).apply()
        viewModel.showMessage(if (next) "Фильтр защиты глаз включён" else "Фильтр защиты глаз выключен")
    }
    var floatingPillDismissedUrl by remember { mutableStateOf<String?>(null) }
    var zenModeEnabled by remember { mutableStateOf(false) }
    var zoomLoupeEnabled by remember { mutableStateOf(false) }
    var desktopSidebarExpanded by remember { mutableStateOf(true) }
    var contextMenuTarget by remember { mutableStateOf<com.example.ui.components.BrowserContextTarget?>(null) }
    var previewImageUrl by remember { mutableStateOf<String?>(null) }
    var activePrintWebView by remember { mutableStateOf<android.webkit.WebView?>(null) }
    var pipMediaState by remember { mutableStateOf<com.example.ui.components.FloatingMediaPipState?>(null) }

    val runWithBiometricGate: (com.example.data.local.BiometricGateTarget, () -> Unit) -> Unit = { target, action ->
        if (securityStore.isGateRequired(target)) {
            pendingBiometricGate = target to action
        } else {
            action()
        }
    }

    val navigateHardened: (String) -> Unit = { query ->
        val (resolved, upgraded) = securityStore.upgradeUrlIfNeeded(query)
        if (upgraded) {
            viewModel.showMessage("Hardened Mode: безопасное переключение на HTTPS")
        }
        viewModel.navigateInActiveTab(resolved)
    }

    val plusGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(viewModel::openLensWithImage)
    }

    val activeTab = remember(tabs, activeTabId) {
        tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
    }
    val isCurrentBookmarked = remember(allBookmarks, activeTab.url) {
        activeTab.url.isNotBlank() && allBookmarks.any { it.url == activeTab.url }
    }
    val exceptionDomains = remember(siteExceptions) {
        siteExceptions.map { it.domain }.toSet()
    }

    // Stealth Mode (FLAG_SECURE): hides tab previews in Android Recents & blocks screenshots
    LaunchedEffect(settings.stealthModeEnabled, activeTab.isIncognito) {
        val window = activity?.window ?: return@LaunchedEffect
        if (settings.stealthModeEnabled || activeTab.isIncognito) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Lock app when returning from background if Biometric/Screen lock is enabled
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.lockAppIfEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val keyguardLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.unlockApp()
        }
    }

    val triggerUnlockPrompt: () -> Unit = {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (keyguard?.isDeviceSecure != true) {
            viewModel.unlockApp()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                val promptBuilder = BiometricPrompt.Builder(context)
                    .setTitle("ORETM Browser")
                    .setSubtitle("Подтвердите личность для входа")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    promptBuilder.setAllowedAuthenticators(
                        android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK or
                            android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                } else {
                    @Suppress("DEPRECATION")
                    promptBuilder.setNegativeButton("Отмена", context.mainExecutor) { _, _ -> }
                }
                promptBuilder.build().authenticate(
                    CancellationSignal(),
                    context.mainExecutor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            viewModel.unlockApp()
                        }
                    }
                )
            }.onFailure {
                @Suppress("DEPRECATION")
                val intent = keyguard.createConfirmDeviceCredentialIntent("ORETM Browser", "Подтвердите вход")
                if (intent != null) keyguardLauncher.launch(intent) else viewModel.unlockApp()
            }
        } else {
            @Suppress("DEPRECATION")
            val intent = keyguard.createConfirmDeviceCredentialIntent("ORETM Browser", "Подтвердите вход")
            if (intent != null) keyguardLauncher.launch(intent) else viewModel.unlockApp()
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeSnackbar()
        }
    }

    val openExternalUrl: (String) -> Unit = { url ->
        if (url.isNotBlank()) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }.onFailure {
                viewModel.showMessage("Не удалось открыть внешнюю вкладку")
            }
        }
    }

    val shareLink: (String, String) -> Unit = { title, url ->
        if (url.isNotBlank()) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, url)
            }
            runCatching {
                context.startActivity(Intent.createChooser(sendIntent, "Поделиться ссылкой"))
            }
        }
    }

    val appStrings = remember(settings.appLanguageCode) { appStringsFor(settings.appLanguageCode) }
    val iconConfig = remember(
        settings.iconVisualStyle,
        settings.iconColorPalette,
        settings.iconContainerShape,
        settings.iconScale
    ) {
        com.example.ui.icons.OretmIconConfig(
            style = settings.iconVisualStyle,
            palette = settings.iconColorPalette,
            shape = settings.iconContainerShape,
            scale = settings.iconScale
        )
    }

    CompositionLocalProvider(
        LocalAppStrings provides appStrings,
        com.example.ui.icons.LocalOretmIconConfig provides iconConfig
    ) {
        OretmBrowserTheme(
            themeMode = settings.themeMode,
            fontPreset = settings.appFontPreset,
            isIncognito = activeTab.isIncognito,
            customAccentHex = settings.customAccentHex,
            cardCornerRadiusDp = settings.cardCornerRadiusDp,
            uiDensityMode = settings.uiDensityMode
        ) {
            val ext = LocalOretmColors.current

        var homeSearchActive by remember { mutableStateOf(false) }
        LaunchedEffect(activeTab.id, activeTab.isHome) {
            if (!activeTab.isHome) homeSearchActive = false
        }
        val showScaffoldAddressBar = !activeTab.isHome || homeSearchActive

        BackHandler(enabled = showSearchPlusMenu) {
            showSearchPlusMenu = false
        }
        BackHandler(enabled = activeTab.isHome && homeSearchActive && activeScreen == BrowserOverlayScreen.NONE && !showQuickMenu && !showSearchPlusMenu) {
            homeSearchActive = false
        }
        BackHandler(enabled = activeScreen == BrowserOverlayScreen.NONE && !activeTab.isHome && !showQuickMenu && !showSearchPlusMenu) {
            if (findInPageState.isVisible) viewModel.closeFindInPage()
            else viewModel.goBack()
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when {
                        ev.isCtrlPressed && ev.key == Key.T -> {
                            viewModel.openNewTab(isIncognito = false)
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.W -> {
                            viewModel.closeTab(activeTab.id)
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.Tab -> {
                            viewModel.switchAdjacentTab(if (ev.isShiftPressed) -1 else 1)
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.L -> {
                            viewModel.requestAddressBarFocus()
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.R -> {
                            viewModel.reloadActiveTab(bypassCache = true)
                            true
                        }
                        ev.isCtrlPressed && ev.isShiftPressed && ev.key == Key.N -> {
                            runWithBiometricGate(com.example.data.local.BiometricGateTarget.INCOGNITO) {
                                viewModel.openNewTab(isIncognito = true)
                            }
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.D -> {
                            viewModel.toggleAddBookmarkDialog(true)
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.H -> {
                            viewModel.openUnifiedLibrary(1)
                            true
                        }
                        ev.isCtrlPressed && ev.key == Key.J -> {
                            viewModel.openUnifiedLibrary(2)
                            true
                        }
                        ev.key == Key.Escape -> {
                            when {
                                previewImageUrl != null -> { previewImageUrl = null; true }
                                contextMenuTarget != null -> { contextMenuTarget = null; true }
                                findInPageState.isVisible -> { viewModel.closeFindInPage(); true }
                                showQuickMenu -> { viewModel.toggleQuickMenu(false); true }
                                showToolsSheet -> { showToolsSheet = false; true }
                                else -> false
                            }
                        }
                        ev.isAltPressed && ev.key == Key.DirectionLeft -> {
                            if (!activeTab.isHome) {
                                viewModel.goBack()
                                true
                            } else false
                        }
                        ev.isAltPressed && ev.key == Key.DirectionRight -> {
                            if (!activeTab.isHome) {
                                viewModel.goForward()
                                true
                            } else false
                        }
                        else -> false
                    }
                }
        ) {
            val isDesktopLayout = maxWidth >= com.example.ui.components.DESKTOP_BREAKPOINT_DP
            val desktopMaxWidth = if (isDesktopLayout) {
                com.example.ui.components.DESKTOP_MAX_CONTAINER_WIDTH
            } else 600.dp
            val desktopImageColumns = when {
                maxWidth >= 1440.dp -> 6
                maxWidth >= 1200.dp -> 5
                maxWidth >= 1024.dp -> 4
                else -> 2
            }
            val desktopFeedColumns = when {
                maxWidth >= 1440.dp -> 4
                maxWidth >= 1024.dp -> 3
                else -> 1
            }

            CompositionLocalProvider(
                com.example.ui.components.LocalIsDesktopLayout provides isDesktopLayout,
                com.example.ui.components.LocalDesktopMaxWidth provides desktopMaxWidth,
                com.example.ui.components.LocalDesktopImageColumns provides desktopImageColumns,
                com.example.ui.components.LocalDesktopFeedColumns provides desktopFeedColumns
            ) {
            if (!isSettingsLoaded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                )
            } else {
            val anyMenuOpen = showQuickMenu || showToolsSheet || showBottomQuickActions || showSearchPlusMenu
            val canBlurBackdrop = settings.animationsEnabled && !settings.powerSavingEnabled && !settings.optimizedModeEnabled
            val backdropBlurDp by animateDpAsState(
                targetValue = if (anyMenuOpen && canBlurBackdrop) 10.dp else 0.dp,
                animationSpec = tween(durationMillis = 280),
                label = "menu_backdrop_blur"
            )
            val backdropScale by animateFloatAsState(
                targetValue = if (anyMenuOpen && canBlurBackdrop) 0.965f else 1f,
                animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow),
                label = "menu_backdrop_scale"
            )
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = backdropScale
                        scaleY = backdropScale
                    }
                    .then(
                        if (backdropBlurDp > 0.dp && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(backdropBlurDp)
                        } else {
                            Modifier
                        }
                    ),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(
                            bottom = if (!isDesktopLayout && activeTab.isHome && !homeSearchActive && settings.addressBarPosition == AddressBarPosition.BOTTOM) {
                                68.dp
                            } else 0.dp
                        )
                    )
                },
                topBar = {
                    Column {
                        if (isDesktopLayout && !zenModeEnabled) {
                            com.example.ui.components.DesktopTabBar(
                                tabs = tabs,
                                activeTabId = activeTab.id,
                                sidebarExpanded = desktopSidebarExpanded,
                                onToggleSidebar = { desktopSidebarExpanded = !desktopSidebarExpanded },
                                onSelectTab = viewModel::selectTab,
                                onCloseTab = viewModel::closeTab,
                                onNewTab = { viewModel.openNewTab(isIncognito = false) },
                                onNewIncognitoTab = {
                                    runWithBiometricGate(com.example.data.local.BiometricGateTarget.INCOGNITO) {
                                        viewModel.openNewTab(isIncognito = true)
                                    }
                                },
                                onDuplicateTab = { tabToDup ->
                                    if (tabToDup.isHome) {
                                        viewModel.openNewTab(isIncognito = tabToDup.isIncognito)
                                    } else {
                                        viewModel.openNewTab(isIncognito = tabToDup.isIncognito, url = tabToDup.url)
                                    }
                                }
                            )
                            com.example.ui.components.DesktopOmniboxAndBookmarksBar(
                                tab = activeTab,
                                searchEngine = settings.searchEngine,
                                shieldLevel = settings.shieldLevel,
                                vpnActive = vpnState.isConnected,
                                bookmarks = quickBookmarks,
                                sidebarExpanded = desktopSidebarExpanded,
                                focusSignal = focusAddressBarSignal,
                                onBack = viewModel::goBack,
                                onForward = viewModel::goForward,
                                onReload = { viewModel.reloadActiveTab(bypassCache = true) },
                                onHome = viewModel::goHome,
                                onNavigate = { query ->
                                    homeSearchActive = false
                                    navigateHardened(query)
                                },
                                onOpenLens = { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) },
                                onOpenVpn = {
                                    runWithBiometricGate(com.example.data.local.BiometricGateTarget.VPN) {
                                        viewModel.openScreen(BrowserOverlayScreen.VPN)
                                    }
                                },
                                onOpenSiteLock = { showSiteLockSheet = true },
                                onToggleSidebar = { desktopSidebarExpanded = !desktopSidebarExpanded },
                                onOpenMenu = { viewModel.toggleQuickMenu(true) },
                                onAddBookmark = { viewModel.toggleAddBookmarkDialog(true) },
                                onOpenBookmark = viewModel::handleBannerOrSpecialUrl,
                                onRightClickBookmark = { bm ->
                                    contextMenuTarget = com.example.ui.components.BrowserContextTarget.Link(bm.url, bm.title)
                                }
                            )
                        } else {
                            AnimatedVisibility(visible = settings.addressBarPosition == AddressBarPosition.TOP && showScaffoldAddressBar && !zenModeEnabled) {
                                Surface(
                                    color = ext.barBackground,
                                    tonalElevation = 4.dp,
                                    border = BorderStroke(1.dp, ext.glassBorder)
                                ) {
                                    Box(
                                        modifier = Modifier.windowInsetsPadding(
                                            WindowInsets.safeDrawing.only(
                                                WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                                            )
                                        )
                                    ) {
                                        BrowserAddressBar(
                                            tab = activeTab,
                                            searchEngine = settings.searchEngine,
                                            shieldLevel = settings.shieldLevel,
                                            voiceEnabled = settings.voiceSuggestionsEnabled,
                                            addressBarShape = settings.addressBarShape,
                                            focusSignal = focusAddressBarSignal,
                                            searchHistory = searchHistory,
                                            onRemoveSearchHistoryItem = viewModel::removeSearchHistoryItem,
                                            onClearSearchHistory = viewModel::clearSearchHistory,
                                            onSelectSearchEngine = viewModel::setSearchEngine,
                                            onNavigate = { query ->
                                                homeSearchActive = false
                                                navigateHardened(query)
                                            },
                                            onReload = { viewModel.reloadActiveTab(bypassCache = true) },
                                            onVoiceSearch = { viewModel.toggleVoiceSearch(true) },
                                            onOpenLens = { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) },
                                            onOpenQrOrCustomize = {
                                                if (activeTab.isHome) viewModel.openScreen(BrowserOverlayScreen.CUSTOMIZATION)
                                                else viewModel.toggleQrShare(true)
                                            },
                                            onSwipeTab = viewModel::switchAdjacentTab,
                                            onOpenTabs = { viewModel.openScreen(BrowserOverlayScreen.TABS) },
                                            onOpenSiteLock = { showSiteLockSheet = true },
                                            weatherInfo = weatherInfo,
                                            currencyRatesInfo = currencyRatesInfo,
                                            bookmarks = allBookmarks,
                                            onOpenCalculator = { showCalculatorDialog = true },
                                            onOpenTranslator = { viewModel.toggleTranslateDialog(true) },
                                            onOpenCurrency = { viewModel.openScreen(BrowserOverlayScreen.CURRENCY_CONVERTER) },
                                            onShowMessage = viewModel::showMessage
                                        )
                                    }
                                }
                            }
                        }
                        AnimatedVisibility(visible = findInPageState.isVisible) {
                            Box(
                                modifier = if (!isDesktopLayout && settings.addressBarPosition == AddressBarPosition.BOTTOM) {
                                    Modifier.statusBarsPadding()
                                } else Modifier
                            ) {
                                FindInPageBar(
                                    state = findInPageState,
                                    onQueryChange = viewModel::updateFindQuery,
                                    onPrev = { viewModel.findNextMatch(false) },
                                    onNext = { viewModel.findNextMatch(true) },
                                    onClose = viewModel::closeFindInPage
                                )
                            }
                        }
                        val showHttpBanner = !activeTab.isHome &&
                            activeTab.url.startsWith("http://", ignoreCase = true) &&
                            secState.hardenedModeEnabled &&
                            secState.hardenedWarnHttpPassword &&
                            dismissedHttpWarningUrl != activeTab.url
                        AnimatedVisibility(visible = showHttpBanner) {
                            com.example.ui.components.HttpPasswordWarningBanner(
                                host = com.example.data.local.SitePermissionsStore.extractHost(activeTab.url).ifBlank { activeTab.url },
                                onUpgradeHttps = {
                                    val upgraded = "https://" + activeTab.url.substring(7)
                                    viewModel.navigateInActiveTab(upgraded)
                                    viewModel.showMessage("Переход на защищённый HTTPS")
                                },
                                onDismiss = { dismissedHttpWarningUrl = activeTab.url }
                            )
                        }
                    }
                },
                bottomBar = {
                    AnimatedVisibility(visible = !zenModeEnabled && !isDesktopLayout) {
                        Surface(
                            color = ext.barBackground.copy(alpha = if (settings.optimizedModeEnabled) 0.96f else 0.84f),
                            tonalElevation = 6.dp,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(
                                        WindowInsets.safeDrawing.only(
                                            WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                                        )
                                    )
                                    .imePadding()
                            ) {
                                if (settings.addressBarPosition == AddressBarPosition.BOTTOM && showScaffoldAddressBar) {
                                    BrowserAddressBar(
                                        tab = activeTab,
                                        searchEngine = settings.searchEngine,
                                        shieldLevel = settings.shieldLevel,
                                        voiceEnabled = settings.voiceSuggestionsEnabled,
                                        addressBarShape = settings.addressBarShape,
                                        focusSignal = focusAddressBarSignal,
                                        searchHistory = searchHistory,
                                        onRemoveSearchHistoryItem = viewModel::removeSearchHistoryItem,
                                        onClearSearchHistory = viewModel::clearSearchHistory,
                                        onSelectSearchEngine = viewModel::setSearchEngine,
                                        onNavigate = { query ->
                                            homeSearchActive = false
                                            navigateHardened(query)
                                        },
                                        onReload = { viewModel.reloadActiveTab(bypassCache = true) },
                                        onVoiceSearch = { viewModel.toggleVoiceSearch(true) },
                                        onOpenLens = { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) },
                                        onOpenQrOrCustomize = {
                                            if (activeTab.isHome) viewModel.openScreen(BrowserOverlayScreen.CUSTOMIZATION)
                                            else viewModel.toggleQrShare(true)
                                        },
                                        onSwipeTab = viewModel::switchAdjacentTab,
                                        onOpenTabs = { viewModel.openScreen(BrowserOverlayScreen.TABS) },
                                        onOpenSiteLock = { showSiteLockSheet = true },
                                        weatherInfo = weatherInfo,
                                        currencyRatesInfo = currencyRatesInfo,
                                        bookmarks = allBookmarks,
                                        onOpenCalculator = { showCalculatorDialog = true },
                                        onOpenTranslator = { viewModel.toggleTranslateDialog(true) },
                                        onOpenCurrency = { viewModel.openScreen(BrowserOverlayScreen.CURRENCY_CONVERTER) },
                                        onShowMessage = viewModel::showMessage
                                    )
                                }
                                BrowserBottomNavBar(
                                    isHomeActive = activeTab.isHome,
                                    tabCount = tabs.size,
                                    isIncognito = activeTab.isIncognito,
                                    onHome = viewModel::goHome,
                                    onOpenTabs = { viewModel.openScreen(BrowserOverlayScreen.TABS) },
                                    onCenterAiAction = viewModel::openAssistantSheet,
                                    onOpenTools = { showToolsSheet = true },
                                    onOpenMenu = { viewModel.toggleQuickMenu(true) },
                                    onShowQuickActions = { showBottomQuickActions = true }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isDesktopLayout && !zenModeEnabled) {
                        com.example.ui.components.DesktopSidebarDrawer(
                            visible = desktopSidebarExpanded,
                            zoomLoupeEnabled = zoomLoupeEnabled,
                            eyeCareEnabled = eyeCareEnabled,
                            vpnActive = vpnState.isConnected,
                            onOpenAssistant = viewModel::openAssistantSheet,
                            onOpenRadioFm = { viewModel.openScreen(BrowserOverlayScreen.RADIO_FM) },
                            onOpenWorldTv = { viewModel.openScreen(BrowserOverlayScreen.WORLD_TV) },
                            onToggleLoupe = { zoomLoupeEnabled = !zoomLoupeEnabled },
                            onToggleEyeCare = toggleEyeCare,
                            onOpenVpn = {
                                runWithBiometricGate(com.example.data.local.BiometricGateTarget.VPN) {
                                    viewModel.openScreen(BrowserOverlayScreen.VPN)
                                }
                            },
                            onOpenDownloads = { viewModel.openUnifiedLibrary(2) },
                            onOpenBookmarks = { viewModel.openUnifiedLibrary(0) },
                            onOpenHistory = { viewModel.openUnifiedLibrary(1) },
                            onOpenFiles = { viewModel.openScreen(BrowserOverlayScreen.FILE_EXPLORER) },
                            onOpenSettings = { viewModel.openScreen(BrowserOverlayScreen.SETTINGS) }
                        )
                    }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    if (activeTab.isHome) {
                        ThemeAmbientBackdrop(
                            isGlass = ext.isGlass,
                            isCyberpunk = ext.isCyberpunk,
                            isAurora = ext.isAurora,
                            c1 = ext.gradientStart,
                            c2 = ext.gradientEnd
                        )
                        StartPageScreen(
                            isIncognito = activeTab.isIncognito,
                            settings = settings,
                            selectedFeedTab = selectedFeedTab,
                            onSelectFeedTab = { selectedFeedTab = it },
                            quickBookmarks = quickBookmarks,
                            weatherInfo = weatherInfo,
                            currencyRatesInfo = currencyRatesInfo,
                            newsFeedState = newsFeedState,
                            mediaPlayerState = mediaPlayerState,
                            systemMonitorInfo = systemMonitorInfo,
                            vpnState = vpnState,
                            securityScanState = securityScanState,
                            cacheBytes = cacheSizeBytes,
                            onOpenUrl = viewModel::handleBannerOrSpecialUrl,
                            onFocusSearchBar = {
                                homeSearchActive = true
                                viewModel.requestAddressBarFocus()
                            },
                            onOpenPlusMenu = { showSearchPlusMenu = true },
                            onOpenAccountSignIn = { viewModel.toggleAccountSignInDialog(true) },
                            onOpenVoiceSearch = { viewModel.toggleVoiceSearch(true) },
                            onOpenLens = { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) },
                            onAddBookmarkClick = { viewModel.toggleAddBookmarkDialog(true) },
                            onDeleteBookmark = viewModel::deleteBookmark,
                            onRefreshWeather = { viewModel.refreshWeather(settings.region) },
                            onRefreshCurrency = viewModel::refreshCurrencyRates,
                            onToggleMediaPlay = viewModel::toggleMediaPlay,
                            onNextMediaTrack = viewModel::nextMediaTrack,
                            onRefreshSystemMonitor = viewModel::refreshSystemMonitor,
                            onSelectNewsTopic = viewModel::selectNewsTopic,
                            onSelectNewsRegion = viewModel::selectNewsRegion,
                            onOpenChannelManager = { viewModel.openScreen(BrowserOverlayScreen.CHANNEL_MANAGER) },
                            onRefreshNewsFeed = { viewModel.refreshNewsFeed(forceClearCache = true) },
                            onPageRightClick = {
                                contextMenuTarget = com.example.ui.components.BrowserContextTarget.PageBackground(
                                    pageUrl = activeTab.url,
                                    pageTitle = activeTab.title.ifBlank { "ORETM Browser" }
                                )
                            },
                            onLinkRightClick = { linkUrl, label ->
                                contextMenuTarget = com.example.ui.components.BrowserContextTarget.Link(linkUrl, label)
                            },
                            onShareArticle = { article -> shareLink(article.title, article.url) },
                            onToggleLikeArticle = viewModel::toggleLikeArticle,
                            onDismissArticle = viewModel::dismissArticle,
                            onSaveArticleBookmark = { title, url ->
                                viewModel.addCustomBookmark(title, url)
                                viewModel.showMessage("Добавлено в закладки")
                            },
                            onDiscussArticleInAi = viewModel::openAssistantForArticle,
                            radioState = radioState,
                            onOpenRadioFm = { viewModel.openScreen(BrowserOverlayScreen.RADIO_FM) },
                            onOpenWorldTv = { viewModel.openScreen(BrowserOverlayScreen.WORLD_TV) },
                            onOpenNotes = { showStandaloneNoteDialog = true },
                            onOpenVpn = { viewModel.openScreen(BrowserOverlayScreen.VPN) },
                            onOpenScanner = { viewModel.openScreen(BrowserOverlayScreen.SECURITY_SCANNER) },
                            onOpenFileExplorer = { viewModel.openScreen(BrowserOverlayScreen.FILE_EXPLORER) },
                            onAddTask = viewModel::addTask,
                            onToggleTask = viewModel::toggleTask,
                            onDeleteTask = viewModel::deleteTask,
                            onAddCalendarEvent = viewModel::addCalendarEvent,
                            onDeleteCalendarEvent = viewModel::deleteCalendarEvent,
                            onAddCallNote = viewModel::addCallNote,
                            onDeleteCallNote = viewModel::deleteCallNote,
                            onOpenBannersManager = { viewModel.openCustomization(4) },
                            onTripleTapLogo = viewModel::openStarfallEasterEgg,
                            onToggleRadioPlayPause = viewModel::toggleRadioPlayPause,
                            onSaveQuickNote = viewModel::setQuickNoteText,
                            onOpenCustomization = { viewModel.openCustomization(0) },
                            onOpenWidgetsManager = { viewModel.openSettingsSubPage(SettingsSubPage.WIDGETS_MANAGER) },
                            onOpenShieldSettings = { viewModel.openSettingsSubPage(SettingsSubPage.PRIVACY_FOCUS) },
                            onToggleHttpsOnly = { enabled ->
                                viewModel.setHttpsOnlyMode(enabled)
                                viewModel.showMessage(if (enabled) "Режим «Только HTTPS» включён" else "Режим «Только HTTPS» выключен")
                            },
                            onClearDataOneTap = { viewModel.toggleDeleteDataDialog(true) },
                            onOpenRegionPicker = { showQuickRegionPicker = true },
                            onImageLongPress = { imgUrl, linkUrl ->
                                contextMenuTarget = com.example.ui.components.BrowserContextTarget.Image(imgUrl, linkUrl)
                            },
                            onShowMessage = viewModel::showMessage
                        )
                    } else {
                        WebViewContainer(
                            activeTab = activeTab,
                            settings = settings,
                            exceptionDomains = exceptionDomains,
                            commands = viewModel.webViewCommands,
                            onPageStarted = viewModel::onWebPageStarted,
                            onProgressChanged = viewModel::onWebProgressChanged,
                            onPageFinished = viewModel::onWebPageFinished,
                            onError = viewModel::onWebError,
                            onBlockedRequest = viewModel::onRequestBlocked,
                            onDangerousDownloadRequest = viewModel::onDangerousDownloadRequested,
                            onFindResult = viewModel::onFindResult,
                            onDownloadStarted = viewModel::recordDownload,
                            onOpenReaderMode = viewModel::openReaderModeForActiveTab,
                            onOpenExternal = openExternalUrl,
                            onRetry = { viewModel.reloadActiveTab(bypassCache = true) },
                            onPlayOfflineGame = viewModel::openStarfallEasterEgg,
                            onLongPressImage = { imgUrl, linkUrl ->
                                contextMenuTarget = com.example.ui.components.BrowserContextTarget.Image(imgUrl, linkUrl)
                            },
                            onLongPressLink = { linkUrl, label ->
                                contextMenuTarget = com.example.ui.components.BrowserContextTarget.Link(linkUrl, label)
                            },
                            onLongPressPage = {
                                contextMenuTarget = com.example.ui.components.BrowserContextTarget.PageBackground(
                                    pageUrl = activeTab.url,
                                    pageTitle = activeTab.title
                                )
                            },
                            onActiveWebViewChanged = { wv -> activePrintWebView = wv }
                        )
                    }
                }
                }
            }

            val animationsAllowed = settings.animationsEnabled &&
                !settings.powerSavingEnabled &&
                !settings.optimizedModeEnabled &&
                settings.labSmoothPhysicsEnabled
            val effectiveAnimStyle = if (animationsAllowed) settings.transitionAnimStyle
                else com.example.data.model.TransitionAnimStyle.NONE
            val overlaySlideSpec: androidx.compose.animation.core.FiniteAnimationSpec<IntOffset> = when (effectiveAnimStyle) {
                com.example.data.model.TransitionAnimStyle.SPRING_BOUNCY -> spring(
                    dampingRatio = 0.62f,
                    stiffness = Spring.StiffnessMediumLow
                )
                com.example.data.model.TransitionAnimStyle.SMOOTH_MATERIAL -> tween(durationMillis = 260)
                com.example.data.model.TransitionAnimStyle.INSTANT_SNAP -> tween(durationMillis = 90)
                com.example.data.model.TransitionAnimStyle.NONE -> tween(durationMillis = 0)
            }
            val overlayFadeSpec: androidx.compose.animation.core.FiniteAnimationSpec<Float> = when (effectiveAnimStyle) {
                com.example.data.model.TransitionAnimStyle.SPRING_BOUNCY -> tween(durationMillis = 240)
                com.example.data.model.TransitionAnimStyle.SMOOTH_MATERIAL -> tween(durationMillis = 220)
                com.example.data.model.TransitionAnimStyle.INSTANT_SNAP -> tween(durationMillis = 80)
                com.example.data.model.TransitionAnimStyle.NONE -> tween(durationMillis = 0)
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.TABS,
                enter = fadeIn(overlayFadeSpec) + slideInVertically(overlaySlideSpec) { it / 6 },
                exit = fadeOut(overlayFadeSpec) + slideOutVertically(overlaySlideSpec) { it / 6 }
            ) {
                TabSwitcherScreen(
                    tabs = tabs,
                    activeTabId = activeTab.id,
                    tabAutoCloseOption = settings.tabAutoClose,
                    onSelectTab = viewModel::selectTab,
                    onCloseTab = viewModel::closeTab,
                    onTogglePinTab = viewModel::togglePinTab,
                    onNewTab = { incognito -> viewModel.openNewTab(isIncognito = incognito) },
                    onCreateGroupTab = viewModel::createGroupTab,
                    onBatchGroupTabs = viewModel::batchGroupTabs,
                    onBatchCloseTabs = { ids -> viewModel.batchCloseTabs(ids) },
                    onCloseAllRegularTabs = viewModel::closeAllRegularTabs,
                    onCloseAllIncognito = viewModel::closeAllIncognitoTabs,
                    onCleanInactiveNow = viewModel::cleanInactiveTabsNow,
                    onOpenTabSettings = { viewModel.openSettingsSubPage(SettingsSubPage.TABS_SETTINGS) },
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) },
                    settings = settings
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.CUSTOMIZATION,
                enter = fadeIn(overlayFadeSpec) + slideInVertically(overlaySlideSpec) { it / 8 },
                exit = fadeOut(overlayFadeSpec) + slideOutVertically(overlaySlideSpec) { it / 8 }
            ) {
                CustomizationScreen(
                    settings = settings,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) },
                    onThemeModeChange = viewModel::setThemeMode,
                    onWallpaperPresetChange = viewModel::setWallpaperPreset,
                    onPickGalleryPhoto = viewModel::saveCustomWallpaperFromUri,
                    onClearCustomPhoto = viewModel::clearCustomWallpaper,
                    onBlurChange = viewModel::setWallpaperBlur,
                    onDimChange = viewModel::setWallpaperDim,
                    onCardOpacityChange = viewModel::setCardOpacity,
                    onAnimationsEnabledChange = viewModel::setAnimationsEnabled,
                    onPowerSavingEnabledChange = viewModel::setPowerSavingEnabled,
                    onClearCacheNow = viewModel::clearCacheNow,
                    onOpenWidgetsManager = { viewModel.openSettingsSubPage(SettingsSubPage.WIDGETS_MANAGER) },
                    onAddressBarPosChange = viewModel::setAddressBarPosition,
                    onAddressBarShapeChange = viewModel::setAddressBarShape,
                    onCardVisualStyleChange = viewModel::setCardVisualStyle,
                    onBookmarkShapeChange = viewModel::setBookmarkShape,
                    onAppFontPresetChange = viewModel::setAppFontPreset,
                    onShowWeatherChange = viewModel::setShowWeatherWidget,
                    onProfileAccessoryChange = viewModel::setProfileAccessory,
                    onUiParticleEffectChange = viewModel::setUiParticleEffect,
                    onNeonSearchBorderChange = viewModel::setNeonSearchBorder,
                    initialTab = customizationInitialTab,
                    onToggleBanner = viewModel::toggleCustomBanner,
                    onAddBanner = viewModel::addCustomBanner,
                    onDeleteBanner = viewModel::deleteCustomBanner,
                    onApplyBannerTemplate = viewModel::applyBannerTemplate,
                    onAccentHexChange = viewModel::setCustomAccentHex,
                    onSaturationChange = viewModel::setWallpaperSaturation,
                    onIconStyleChange = viewModel::setIconVisualStyle,
                    onIconPaletteChange = viewModel::setIconColorPalette,
                    onIconShapeChange = viewModel::setIconContainerShape,
                    onIconScaleChange = viewModel::setIconScale,
                    onResetIcons = viewModel::resetIconCustomization,
                    onTransitionAnimStyleChange = viewModel::setTransitionAnimStyle,
                    onUiDensityModeChange = viewModel::setUiDensityMode,
                    onCardCornerRadiusChange = viewModel::setCardCornerRadiusDp
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.SETTINGS,
                enter = fadeIn(overlayFadeSpec) + slideInVertically(overlaySlideSpec) { it / 8 },
                exit = fadeOut(overlayFadeSpec) + slideOutVertically(overlaySlideSpec) { it / 8 }
            ) {
                var backupRefreshTick by remember { androidx.compose.runtime.mutableIntStateOf(0) }
                val savedBackups = remember(settingsSubPage, backupRefreshTick) {
                    if (settingsSubPage == SettingsSubPage.BACKUP_EXPORT) viewModel.listSavedBackups()
                    else emptyList()
                }
                SettingsScreen(
                    settings = settings,
                    subPage = settingsSubPage,
                    siteExceptions = siteExceptions,
                    credentials = credentials,
                    addresses = addresses,
                    payments = payments,
                    onBack = viewModel::backFromSettingsSubPage,
                    onNavigateSubPage = viewModel::openSettingsSubPage,
                    onOpenCustomization = { viewModel.openCustomization(0) },
                    onOpenDownloads = { viewModel.openScreen(BrowserOverlayScreen.DOWNLOADS) },
                    onOpenVpn = { viewModel.openScreen(BrowserOverlayScreen.VPN) },
                    onOpenScanner = { viewModel.openScreen(BrowserOverlayScreen.SECURITY_SCANNER) },
                    onOpenFileExplorer = { viewModel.openScreen(BrowserOverlayScreen.FILE_EXPLORER) },
                    onOpenUnifiedLibrary = { viewModel.openUnifiedLibrary(0) },
                    onOpenUrl = { url ->
                        viewModel.openScreen(BrowserOverlayScreen.NONE)
                        viewModel.navigateInActiveTab(url)
                    },
                    onOpenDeleteDataDialog = { viewModel.toggleDeleteDataDialog(true) },
                    onSaveProfile = viewModel::setAccountProfile,
                    onSyncBookmarksChange = viewModel::setSyncBookmarks,
                    onSyncHistoryChange = viewModel::setSyncHistory,
                    onSyncPasswordsChange = viewModel::setSyncPasswords,
                    onSearchEngineChange = viewModel::setSearchEngine,
                    onOpenSearchEngineOnLaunchChange = viewModel::setOpenSearchEngineOnLaunch,
                    onAddressBarPositionChange = viewModel::setAddressBarPosition,
                    onShieldLevelChange = viewModel::setShieldLevel,
                    onBlockAdTrackersChange = viewModel::setBlockAdTrackers,
                    onBlockAnalyticsTrackersChange = viewModel::setBlockAnalyticsTrackers,
                    onBlockSocialTrackersChange = viewModel::setBlockSocialTrackers,
                    onBlockOtherTrackersChange = viewModel::setBlockOtherTrackers,
                    onBlockWebFontsChange = viewModel::setBlockWebFonts,
                    onBlockJavaScriptChange = viewModel::setBlockJavaScript,
                    onCookiePolicyChange = viewModel::setCookiePolicy,
                    onDoNotTrackChange = viewModel::setDoNotTrack,
                    onBiometricLockChange = viewModel::setBiometricLock,
                    onStealthModeChange = viewModel::setStealthMode,
                    onBlockDangerousSitesChange = viewModel::setBlockDangerousSites,
                    onHttpsOnlyChange = viewModel::setHttpsOnlyMode,
                    onRunSafetyCheck = viewModel::runSafetyCheck,
                    onAddCredential = viewModel::addCredential,
                    onDeleteCredential = viewModel::deleteCredential,
                    onAddAddress = viewModel::addAddress,
                    onDeleteAddress = viewModel::deleteAddress,
                    onAddPayment = viewModel::addPayment,
                    onDeletePayment = viewModel::deletePayment,
                    onTabAutoCloseChange = viewModel::setTabAutoClose,
                    onGroupByColorChange = viewModel::setGroupTabsByColor,
                    onConfirmCloseChange = viewModel::setConfirmCloseAllTabs,
                    onHomeEnabledChange = viewModel::setHomePageEnabled,
                    onCustomHomeUrlChange = viewModel::setCustomHomeUrl,
                    onSiteNotificationsChange = viewModel::setSiteNotifications,
                    onDownloadAlertsChange = viewModel::setDownloadAlerts,
                    onTextZoomChange = viewModel::setTextZoom,
                    onForceEnableZoomChange = viewModel::setForceEnableZoom,
                    onForceDarkChange = viewModel::setForceDarkWebsites,
                    onShowReaderPromptChange = viewModel::setShowReaderPrompt,
                    onLocationChange = viewModel::setSiteLocation,
                    onCameraChange = viewModel::setSiteCamera,
                    onMicChange = viewModel::setSiteMic,
                    onBlockPopupsChange = viewModel::setBlockPopups,
                    onDataSaverChange = viewModel::setDataSaver,
                    onAddException = viewModel::addSiteException,
                    onDeleteException = viewModel::deleteSiteException,
                    onAppLanguageCodeChange = viewModel::setAppLanguageCode,
                    onTranslateTargetChange = viewModel::setTranslateTargetLang,
                    onAutoOfferTranslateChange = viewModel::setAutoOfferTranslate,
                    onRegionChange = viewModel::setRegion,
                    onToggleWidgetSlot = viewModel::toggleWidgetSlot,
                    onMoveWidgetSlot = viewModel::moveWidgetSlot,
                    onAddCustomWidget = viewModel::addCustomWidget,
                    onDeleteCustomWidget = viewModel::deleteCustomWidget,
                    onPowerSavingChange = viewModel::setPowerSavingEnabled,
                    onAnimationsChange = viewModel::setAnimationsEnabled,
                    onTurboModeChange = viewModel::setTurboModeEnabled,
                    onOptimizedModeChange = viewModel::setOptimizedModeEnabled,
                    onCardOpacityChange = viewModel::setCardOpacity,
                    onClearCacheNow = viewModel::clearCacheNow,
                    onReopenOnboarding = viewModel::reopenOnboarding,
                    onOpenSignInModal = { viewModel.toggleAccountSignInDialog(true) },
                    onSignOutToGuest = viewModel::signOutToGuest,
                    onTripleTapLogo = viewModel::openStarfallEasterEgg,
                    onShowMessage = viewModel::showMessage,
                    threatLog = threatLog,
                    onClearThreatLog = viewModel::clearThreatLog,
                    onSelectAgeGroup = viewModel::requestAgeGroupChange,
                    onSetupParentalPin = viewModel::requestSetupParentalPin,
                    onDisableParentalPin = viewModel::requestDisableParentalPin,
                    onWhitelistOnlyChange = viewModel::setWhitelistOnlyMode,
                    onScreenLimitChange = viewModel::setDailyScreenLimitMinutes,
                    onResetScreenTime = viewModel::requestUnlockScreenTime,
                    onAddBlockedDomain = viewModel::addBlockedDomain,
                    onRemoveBlockedDomain = viewModel::removeBlockedDomain,
                    onAddAllowedDomain = viewModel::addAllowedDomain,
                    onRemoveAllowedDomain = viewModel::removeAllowedDomain,
                    onBlockCryptominersChange = viewModel::setBlockCryptominers,
                    onBlockWebRtcLeaksChange = viewModel::setBlockWebRtcLeaks,
                    onAntiFingerprintingChange = viewModel::setAntiFingerprinting,
                    onBlockDangerousDownloadsChange = viewModel::setBlockDangerousDownloads,
                    onGestureSwipeTabsChange = viewModel::setGestureSwipeTabs,
                    onGesturePullToRefreshChange = viewModel::setGesturePullToRefresh,
                    onGestureDoubleTapTopChange = viewModel::setGestureDoubleTapTop,
                    onGestureSwipeDownSearchChange = viewModel::setGestureSwipeDownSearch,
                    onGestureHapticsChange = viewModel::setGestureHaptics,
                    savedBackups = savedBackups,
                    onExportBackupJson = viewModel::exportBackupJson,
                    onSaveBackupFile = {
                        viewModel.saveBackupFile()
                        backupRefreshTick += 1
                    },
                    onRestoreBackupFile = { file -> viewModel.restoreBackupFromFile(file) },
                    onRestoreBackupJson = viewModel::restoreBackupFromJson,
                    onLabSmartProxyViewerChange = viewModel::setLabSmartProxyViewer,
                    onLabSmoothPhysicsChange = viewModel::setLabSmoothPhysics,
                    onLabPredictivePreloadChange = viewModel::setLabPredictivePreload,
                    onLabReaderAutoEnhanceChange = viewModel::setLabReaderAutoEnhance,
                    onResetLabs = viewModel::resetLabsToDefaults,
                    sitePermissionsStore = sitePermissionsStore,
                    securityStore = securityStore,
                    onRequireBiometricGate = runWithBiometricGate
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.HISTORY,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                HistoryScreen(
                    historyItems = historyItems,
                    onOpenUrl = viewModel::navigateInActiveTab,
                    onDeleteItem = viewModel::deleteHistoryItem,
                    onClearAll = { viewModel.toggleDeleteDataDialog(true) },
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.BOOKMARKS,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                BookmarksScreen(
                    bookmarks = allBookmarks,
                    onOpenUrl = viewModel::navigateInActiveTab,
                    onDeleteBookmark = viewModel::deleteBookmark,
                    onAddClick = { viewModel.toggleAddBookmarkDialog(true) },
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.DOWNLOADS,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                DownloadsScreen(
                    downloads = downloadItems,
                    downloadFolder = settings.downloadFolderName,
                    onDeleteDownload = viewModel::deleteDownload,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.READER_MODE,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ReaderModeScreen(
                    article = readerArticle,
                    fontStyle = settings.readerFontStyle,
                    themeStyle = settings.readerThemeStyle,
                    fontSizeSp = settings.readerFontSizeSp,
                    onFontStyleChange = viewModel::setReaderFontStyle,
                    onThemeStyleChange = viewModel::setReaderThemeStyle,
                    onFontSizeChange = viewModel::setReaderFontSize,
                    onOpenExternal = openExternalUrl,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.LENS_SCANNER,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                LensScannerScreen(
                    searchEngine = settings.searchEngine,
                    translateTargetLang = settings.translateTargetLang,
                    initialImageUri = pendingLensUri,
                    onConsumeInitialImage = viewModel::consumePendingLensUri,
                    onSearchQuery = viewModel::navigateInActiveTab,
                    onShowMessage = viewModel::showMessage,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.CHANNEL_MANAGER,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                ChannelManagerScreen(
                    activeChannels = newsFeedState.activeChannels,
                    onMoveChannel = viewModel::moveNewsChannel,
                    onRemoveChannel = viewModel::removeNewsChannel,
                    onAddChannel = viewModel::addNewsChannel,
                    onResetChannels = viewModel::resetNewsChannels,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.SEARCH_RESULTS,
                enter = fadeIn(overlayFadeSpec) + slideInVertically(overlaySlideSpec) { it / 10 },
                exit = fadeOut(overlayFadeSpec) + slideOutVertically(overlaySlideSpec) { it / 10 }
            ) {
                SearchResultsScreen(
                    searchState = searchPageState,
                    searchEngine = settings.searchEngine,
                    searchHistory = searchHistory,
                    onSearch = viewModel::performBuiltInSearch,
                    onSelectTab = viewModel::selectSearchTab,
                    onUpdateFilters = viewModel::updateSearchFilters,
                    onOpenUrl = viewModel::openResolvedUrlInTab,
                    onRemoveHistoryItem = viewModel::removeSearchHistoryItem,
                    onClearHistory = viewModel::clearSearchHistory,
                    onAskOretmAi = viewModel::openOretmAiWithContext,
                    onToggleDeepSearch = viewModel::toggleDeepSearch,
                    onImageLongPress = { imgUrl, linkUrl ->
                        contextMenuTarget = com.example.ui.components.BrowserContextTarget.Image(imgUrl, linkUrl)
                    },
                    onSearchWithLens = { url ->
                        runCatching { viewModel.openLensWithImage(android.net.Uri.parse(url)) }
                            .onFailure { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) }
                    },
                    onShareLink = { title, url -> shareLink(title, url) },
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) },
                    settings = settings,
                    isIncognito = activeTab.isIncognito
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.RADIO_FM,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                RadioFmScreen(
                    radioState = radioState,
                    onSelectStation = viewModel::selectRadioStation,
                    onTogglePlayPause = viewModel::toggleRadioPlayPause,
                    onStop = viewModel::stopRadio,
                    onRefreshStations = viewModel::refreshRadioStations,
                    onMinimizeToPip = {
                        val st = radioState.currentStation ?: radioState.stations.firstOrNull()
                        pipMediaState = com.example.ui.components.FloatingMediaPipState(
                            kind = com.example.ui.components.PipMediaKind.RADIO,
                            title = st?.name ?: "ORETM Радио",
                            subtitle = st?.genre ?: "Прямой эфир",
                            isPlaying = radioState.isPlaying || radioState.isBuffering,
                            accentHex = st?.accentHex ?: 0xFF38BDF8L
                        )
                        viewModel.openScreen(BrowserOverlayScreen.NONE)
                    },
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.WORLD_TV,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                WorldTvScreen(
                    onOpenInBrowserTab = viewModel::openResolvedUrlInTab,
                    onMinimizeToPip = { title, subtitle, accentHex ->
                        pipMediaState = com.example.ui.components.FloatingMediaPipState(
                            kind = com.example.ui.components.PipMediaKind.TV,
                            title = title,
                            subtitle = subtitle,
                            isPlaying = true,
                            accentHex = accentHex
                        )
                        viewModel.openScreen(BrowserOverlayScreen.NONE)
                    },
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.CURRENCY_CONVERTER,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                CurrencyCryptoScreen(
                    ratesInfo = currencyRatesInfo,
                    onRefresh = viewModel::refreshCurrencyRates,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.VPN,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                OretmVpnScreen(
                    settings = settings,
                    vpnState = vpnState,
                    onToggleConnect = viewModel::toggleVpnConnection,
                    onSelectServer = viewModel::selectVpnServer,
                    onRefreshPing = viewModel::refreshVpnPing,
                    onOpenSignIn = { viewModel.toggleAccountSignInDialog(true) },
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.SECURITY_SCANNER,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                SecurityScannerScreen(
                    scanState = securityScanState,
                    onStartScan = viewModel::runSecurityScan,
                    onCleanThreats = viewModel::cleanSecurityThreats,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.FILE_EXPLORER,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                FileExplorerScreen(
                    downloads = downloadItems,
                    onFileOpened = viewModel::recordOpenedFile,
                    onDeleteLocalFile = viewModel::deleteLocalExplorerFile,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            AnimatedVisibility(
                visible = activeScreen == BrowserOverlayScreen.UNIFIED_LIBRARY,
                enter = fadeIn() + slideInVertically { it / 8 },
                exit = fadeOut() + slideOutVertically { it / 8 }
            ) {
                UnifiedLibraryScreen(
                    initialTab = unifiedLibraryInitialTab,
                    historyItems = historyItems,
                    searchHistory = searchHistory,
                    downloads = downloadItems,
                    recentFiles = settings.resolvedRecentFiles(),
                    bookmarks = allBookmarks,
                    onOpenUrl = viewModel::navigateInActiveTab,
                    onRepeatSearch = viewModel::performBuiltInSearch,
                    onDeleteHistoryItem = viewModel::deleteHistoryItem,
                    onClearHistory = { viewModel.toggleDeleteDataDialog(true) },
                    onRemoveSearchQuery = viewModel::removeSearchHistoryItem,
                    onClearSearchHistory = viewModel::clearSearchHistory,
                    onDeleteDownload = viewModel::deleteDownload,
                    onClearRecentFiles = viewModel::clearRecentFiles,
                    onOpenFileExplorer = { viewModel.openScreen(BrowserOverlayScreen.FILE_EXPLORER) },
                    onAddBookmark = { viewModel.toggleAddBookmarkDialog(true) },
                    onDeleteBookmark = viewModel::deleteBookmark,
                    onBack = { viewModel.openScreen(BrowserOverlayScreen.NONE) }
                )
            }

            SearchPlusMenuOverlay(
                visible = showSearchPlusMenu,
                onDismiss = { showSearchPlusMenu = false },
                onPickGallery = {
                    plusGalleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onOpenCameraLens = { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) },
                onOpenTabs = { viewModel.openScreen(BrowserOverlayScreen.TABS) },
                onOpenFiles = { viewModel.openScreen(BrowserOverlayScreen.DOWNLOADS) },
                onOpenTranslator = { viewModel.toggleTranslateDialog(true) },
                onOpenReaderMode = viewModel::openReaderModeForActiveTab,
                onOpenQrScanner = { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) },
                onOpenNotes = { showStandaloneNoteDialog = true },
                onOpenAssistant = viewModel::openAssistantSheet,
                onOpenRadioFm = { viewModel.openScreen(BrowserOverlayScreen.RADIO_FM) },
                onOpenWorldTv = { viewModel.openScreen(BrowserOverlayScreen.WORLD_TV) },
                onOpenCurrencyConverter = { viewModel.openScreen(BrowserOverlayScreen.CURRENCY_CONVERTER) }
            )

            // Google Chrome-style floating dropdown menu (⋮)
            ChromeQuickMenuOverlay(
                visible = showQuickMenu,
                activeTab = activeTab,
                isBookmarked = isCurrentBookmarked,
                shieldLevel = settings.shieldLevel,
                totalBlocked = settings.totalBlockedEver,
                textZoomPercent = settings.textZoomPercent,
                recentTabsCount = closedTabs.size,
                addressBarPosition = settings.addressBarPosition,
                onDismiss = { viewModel.toggleQuickMenu(false) },
                onBack = viewModel::goBack,
                onForward = viewModel::goForward,
                onToggleBookmark = {
                    viewModel.toggleQuickMenu(false)
                    viewModel.toggleBookmarkCurrentTab()
                },
                onDownloadPage = viewModel::downloadActivePage,
                onReload = { viewModel.reloadActiveTab(bypassCache = true) },
                onNewTab = { viewModel.openNewTab(isIncognito = false) },
                onNewIncognitoTab = {
                    runWithBiometricGate(com.example.data.local.BiometricGateTarget.INCOGNITO) {
                        viewModel.openNewTab(isIncognito = true)
                    }
                },
                onAddToGroup = { viewModel.toggleTabGroupDialog(true) },
                onOpenHistory = { viewModel.openScreen(BrowserOverlayScreen.HISTORY) },
                onOpenDeleteData = { viewModel.toggleDeleteDataDialog(true) },
                onOpenSiteSettings = { viewModel.openSettingsSubPage(SettingsSubPage.SITE_SETTINGS) },
                onOpenDownloads = { viewModel.openScreen(BrowserOverlayScreen.DOWNLOADS) },
                onOpenBookmarks = { viewModel.openScreen(BrowserOverlayScreen.BOOKMARKS) },
                onOpenRecentTabs = { viewModel.toggleRecentTabsSheet(true) },
                onZoomChange = viewModel::setTextZoom,
                onSharePage = {
                    viewModel.toggleQuickMenu(false)
                    if (activeTab.isHome || activeTab.url.isBlank()) {
                        viewModel.showMessage("Откройте сайт, чтобы поделиться ссылкой")
                    } else {
                        shareLink(activeTab.title, activeTab.url)
                    }
                },
                onFindInPage = viewModel::openFindInPage,
                onOpenTranslate = { viewModel.toggleTranslateDialog(true) },
                onOpenReaderMode = viewModel::openReaderModeForActiveTab,
                onInstallShortcut = viewModel::pinShortcutForActiveTab,
                onToggleDesktopMode = {
                    viewModel.toggleQuickMenu(false)
                    viewModel.toggleDesktopModeForActiveTab()
                },
                onOpenSettings = { viewModel.openScreen(BrowserOverlayScreen.SETTINGS) },
                onOpenCustomization = { viewModel.openCustomization(0) },
                onOpenHelpFeedback = { viewModel.openSettingsSubPage(SettingsSubPage.HELP_FEEDBACK) },
                onOpenAssistant = viewModel::openAssistantSheet,
                onOpenRadioFm = { viewModel.openScreen(BrowserOverlayScreen.RADIO_FM) },
                onOpenWorldTv = { viewModel.openScreen(BrowserOverlayScreen.WORLD_TV) },
                onOpenCurrencyConverter = { viewModel.openScreen(BrowserOverlayScreen.CURRENCY_CONVERTER) },
                onOpenVpn = {
                    runWithBiometricGate(com.example.data.local.BiometricGateTarget.VPN) {
                        viewModel.openScreen(BrowserOverlayScreen.VPN)
                    }
                },
                onOpenScanner = { viewModel.openScreen(BrowserOverlayScreen.SECURITY_SCANNER) },
                onOpenFileExplorer = { viewModel.openScreen(BrowserOverlayScreen.FILE_EXPLORER) },
                onOpenUnifiedLibrary = { viewModel.openUnifiedLibrary(0) },
                turboModeEnabled = settings.turboModeEnabled,
                optimizedModeEnabled = settings.optimizedModeEnabled,
                onToggleTurboMode = viewModel::setTurboModeEnabled,
                onToggleOptimizedMode = viewModel::setOptimizedModeEnabled,
                zenModeEnabled = zenModeEnabled,
                onToggleZenMode = { zenModeEnabled = !zenModeEnabled },
                zoomLoupeEnabled = zoomLoupeEnabled,
                onToggleZoomLoupe = { zoomLoupeEnabled = !zoomLoupeEnabled },
                eyeCareEnabled = eyeCareEnabled,
                onToggleEyeCare = toggleEyeCare
            )

            AssistantSheetOverlay(
                visible = showAssistantSheet,
                state = assistantState,
                onDismiss = viewModel::dismissAssistantSheet,
                onSummarizePage = viewModel::summarizeActivePageLocally,
                onAskQuestion = viewModel::askAssistantQuestion,
                onFindInPage = viewModel::openFindInPage,
                onTranslatePage = { viewModel.toggleTranslateDialog(true) },
                onOpenReaderMode = viewModel::openReaderModeForActiveTab,
                onOpenRadio = { viewModel.openScreen(BrowserOverlayScreen.RADIO_FM) },
                onOpenTv = { viewModel.openScreen(BrowserOverlayScreen.WORLD_TV) },
                onOpenCurrency = { viewModel.openScreen(BrowserOverlayScreen.CURRENCY_CONVERTER) },
                onSearchWeb = viewModel::performBuiltInSearch
            )

            DprkEasterEggOverlay(
                visible = showDprkEasterEgg,
                onEscapeToEurope = viewModel::escapeDprkToEurope
            )

            OretmAiEasterEggOverlay(
                eggType = activeOretmAiEasterEgg,
                onDismiss = viewModel::dismissOretmAiEasterEgg
            )

            SeasonalStarfallOverlay(
                visible = showStarfallEasterEgg,
                onDismiss = viewModel::closeStarfallEasterEgg
            )

            if (settings.isScreenTimeExpired) {
                ScreenTimeLockOverlay(
                    limitMinutes = settings.dailyScreenLimitMinutes,
                    onUnlockWithPin = viewModel::requestUnlockScreenTime
                )
            }

            pendingPinRequest?.let { req ->
                ParentalPinDialog(
                    request = req,
                    onSubmitPin = viewModel::submitPinGate,
                    onDismiss = viewModel::dismissPinGate
                )
            }

            pendingDangerousDownload?.let { pending ->
                DangerousDownloadDialog(
                    pending = pending,
                    onConfirm = viewModel::confirmDangerousDownload,
                    onCancel = viewModel::dismissDangerousDownload
                )
            }

            if (showQuickRegionPicker) {
                QuickRegionPickerDialog(
                    selectedRegion = settings.region,
                    onSelect = { region -> viewModel.setRegion(region) },
                    onDismiss = { showQuickRegionPicker = false }
                )
            }

            if (showVoiceSearch) {
                VoiceSearchModal(
                    searchEngine = settings.searchEngine,
                    region = settings.region,
                    appLanguageCode = settings.appLanguageCode,
                    onDismiss = { viewModel.toggleVoiceSearch(false) },
                    onSearchQuery = viewModel::navigateInActiveTab
                )
            }

            if (showQrShare) {
                QrShareSheet(
                    title = activeTab.title,
                    url = activeTab.url,
                    onDismiss = { viewModel.toggleQrShare(false) },
                    onShareSystem = { title, url ->
                        viewModel.toggleQrShare(false)
                        shareLink(title, url)
                    },
                    onCopied = { viewModel.showMessage("Ссылка скопирована") }
                )
            }

            if (showAddBookmarkDialog) {
                AddBookmarkDialog(
                    initialTitle = if (activeTab.isHome) "" else activeTab.title,
                    initialUrl = if (activeTab.isHome) "" else activeTab.url,
                    onDismiss = { viewModel.toggleAddBookmarkDialog(false) },
                    onConfirm = viewModel::addCustomBookmark
                )
            }

            if (showTabGroupDialog) {
                TabGroupDialog(
                    currentGroupName = activeTab.groupName,
                    onDismiss = { viewModel.toggleTabGroupDialog(false) },
                    onAssignGroup = { name, color -> viewModel.assignActiveTabToGroup(name, color) },
                    onRemoveFromGroup = if (activeTab.groupName != null) {
                        {
                            viewModel.removeTabFromGroup(activeTab.id)
                            viewModel.toggleTabGroupDialog(false)
                        }
                    } else null
                )
            }

            if (showDeleteDataDialog) {
                DeleteBrowsingDataDialog(
                    onDismiss = { viewModel.toggleDeleteDataDialog(false) },
                    onConfirmDelete = viewModel::deleteBrowsingData
                )
            }

            if (showRecentTabsSheet) {
                RecentTabsSheet(
                    recentTabs = closedTabs,
                    onDismiss = { viewModel.toggleRecentTabsSheet(false) },
                    onRestoreTab = viewModel::restoreClosedTab,
                    onClearRecent = viewModel::clearRecentTabs
                )
            }

            if (showTranslateDialog) {
                TranslateLanguageDialog(
                    defaultLang = settings.translateTargetLang,
                    onDismiss = { viewModel.toggleTranslateDialog(false) },
                    onTranslate = viewModel::translateActivePage
                )
            }

            if (showAccountSignInDialog) {
                AccountSignInDialog(
                    settings = settings,
                    onDismiss = { viewModel.toggleAccountSignInDialog(false) },
                    onSignIn = viewModel::signInAccount,
                    onSignOutToGuest = viewModel::signOutToGuest
                )
            }

            if (showStandaloneNoteDialog) {
                var noteDraft by remember(settings.quickNoteText) { mutableStateOf(settings.quickNoteText) }
                AlertDialog(
                    onDismissRequest = { showStandaloneNoteDialog = false },
                    title = { Text("Быстрая заметка") },
                    text = {
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            label = { Text("Текст заметки") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_note_standalone_input")
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.setQuickNoteText(noteDraft)
                                showStandaloneNoteDialog = false
                            },
                            modifier = Modifier.testTag("quick_note_standalone_save")
                        ) { Text("Сохранить") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showStandaloneNoteDialog = false }) { Text("Отмена") }
                    }
                )
            }

            // First-launch or Settings-triggered Welcome Onboarding
            if (isSettingsLoaded && ((!settings.hasCompletedOnboarding && !onboardingDismissed) || forceShowOnboarding)) {
                WelcomeOnboardingModal(
                    initialSearchEngine = settings.searchEngine,
                    initialThemeMode = settings.themeMode,
                    initialLanguageCode = settings.appLanguageCode,
                    initialRegion = settings.region,
                    initialWallpaperPreset = settings.wallpaperPreset,
                    onPreviewTheme = viewModel::setThemeMode,
                    onComplete = viewModel::completeOnboarding
                )
            }

            if (showToolsSheet) {
                ToolsAndGamesSheet(
                    onDismiss = { showToolsSheet = false },
                    onOpenStarfallGame = viewModel::openStarfallEasterEgg,
                    onOpenRadioFm = { viewModel.openScreen(BrowserOverlayScreen.RADIO_FM) },
                    onOpenWorldTv = { viewModel.openScreen(BrowserOverlayScreen.WORLD_TV) },
                    onOpenCurrency = { viewModel.openScreen(BrowserOverlayScreen.CURRENCY_CONVERTER) },
                    onOpenVpn = {
                        runWithBiometricGate(com.example.data.local.BiometricGateTarget.VPN) {
                            viewModel.openScreen(BrowserOverlayScreen.VPN)
                        }
                    },
                    onOpenScanner = { viewModel.openScreen(BrowserOverlayScreen.SECURITY_SCANNER) },
                    onOpenFileExplorer = { viewModel.openScreen(BrowserOverlayScreen.FILE_EXPLORER) },
                    onOpenWidgetsTab = {
                        viewModel.goHome()
                        selectedFeedTab = StartFeedTab.WIDGETS
                    },
                    onOpenCustomization = { viewModel.openCustomization(0) },
                    onOpenTranslator = { viewModel.toggleTranslateDialog(true) },
                    onOpenQrScanner = { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) },
                    onOpenCalculator = { showCalculatorDialog = true },
                    onOpenNotes = { showStandaloneNoteDialog = true },
                    onOpenReaderMode = viewModel::openReaderModeForActiveTab,
                    onOpenPasswords = {
                        runWithBiometricGate(com.example.data.local.BiometricGateTarget.PASSWORDS) {
                            viewModel.openSettingsSubPage(SettingsSubPage.AUTOFILL)
                        }
                    },
                    onOpenSpeedtest = { showSpeedtestDialog = true },
                    onOpenPasswordGen = { showPasswordGenDialog = true },
                    onOpenScreenshot = {
                        val root = activity?.window?.decorView?.rootView
                        capturedScreenshot = if (root != null && root.width > 0 && root.height > 0 && !activeTab.isIncognito && !settings.stealthModeEnabled) {
                            runCatching {
                                Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { bmp ->
                                    val c = Canvas(bmp)
                                    root.draw(c)
                                }
                            }.getOrNull()
                        } else null
                        showScreenshotDialog = true
                    },
                    onOpenTimer = { showTimerDialog = true },
                    onOpenQrGenerator = { showQrGeneratorDialog = true },
                    onOpenUnitConverter = { showUnitConverterDialog = true },
                    onOpenGeographyQuiz = {
                        viewModel.openResolvedUrlInTab("https://www.geoguessr.com/seterra")
                    },
                    zenModeEnabled = zenModeEnabled,
                    onToggleZenMode = { zenModeEnabled = !zenModeEnabled },
                    zoomLoupeEnabled = zoomLoupeEnabled,
                    onToggleZoomLoupe = { zoomLoupeEnabled = !zoomLoupeEnabled },
                    eyeCareEnabled = eyeCareEnabled,
                    onToggleEyeCare = toggleEyeCare
                )
            }

            when (val target = contextMenuTarget) {
                is com.example.ui.components.BrowserContextTarget.Image -> {
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                    com.example.ui.components.ImageContextMenuSheet(
                        imageUrl = target.imageUrl,
                        linkUrl = target.linkUrl,
                        onDismiss = { contextMenuTarget = null },
                        onOpenInNewTab = { url -> viewModel.openNewTab(isIncognito = false, url = url) },
                        onOpenInGroupTab = { url ->
                            viewModel.createGroupTab("Группа", com.example.data.model.TabGroupColor.BLUE)
                            viewModel.openResolvedUrlInTab(url)
                        },
                        onOpenInIncognito = { url ->
                            runWithBiometricGate(com.example.data.local.BiometricGateTarget.INCOGNITO) {
                                viewModel.openNewTab(isIncognito = true, url = url)
                            }
                        },
                        onPreviewImage = { url -> previewImageUrl = url },
                        onSearchWithLens = { url ->
                            runCatching { viewModel.openLensWithImage(android.net.Uri.parse(url)) }
                                .onFailure { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) }
                        },
                        onDownloadImage = { url ->
                            runCatching {
                                val fileName = android.webkit.URLUtil.guessFileName(url, null, "image/*")
                                val req = android.app.DownloadManager.Request(android.net.Uri.parse(url)).apply {
                                    setTitle(fileName)
                                    setDescription("ORETM Browser")
                                    setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                    setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, "ORETM/$fileName")
                                }
                                (context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager).enqueue(req)
                                viewModel.recordDownload(fileName, url, "image/*", 0L, "COMPLETED", "Downloads/ORETM/$fileName")
                                viewModel.showMessage("Скачивание начато: $fileName")
                            }.onFailure { viewModel.showMessage("Не удалось скачать изображение") }
                        },
                        onCopyImage = { url ->
                            clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("ORETM Image", url))
                            viewModel.showMessage("Адрес изображения скопирован")
                        },
                        onCopyLinkAddress = { url ->
                            clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("ORETM Link", url))
                            viewModel.showMessage("Ссылка скопирована")
                        },
                        onShareLink = { url -> shareLink(activeTab.title.ifBlank { "ORETM" }, url) }
                    )
                }
                is com.example.ui.components.BrowserContextTarget.Link -> {
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                    com.example.ui.components.LinkContextMenuSheet(
                        linkUrl = target.linkUrl,
                        label = target.label,
                        onDismiss = { contextMenuTarget = null },
                        onOpenInNewTab = { url -> viewModel.openNewTab(isIncognito = false, url = url) },
                        onOpenInGroupTab = { url ->
                            viewModel.createGroupTab("Группа", com.example.data.model.TabGroupColor.BLUE)
                            viewModel.openResolvedUrlInTab(url)
                        },
                        onOpenInIncognito = { url ->
                            runWithBiometricGate(com.example.data.local.BiometricGateTarget.INCOGNITO) {
                                viewModel.openNewTab(isIncognito = true, url = url)
                            }
                        },
                        onCopyLinkAddress = { url ->
                            clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("ORETM Link", url))
                            viewModel.showMessage("Ссылка скопирована")
                        },
                        onShareLink = { url -> shareLink(target.label.ifBlank { "ORETM" }, url) }
                    )
                }
                is com.example.ui.components.BrowserContextTarget.PageBackground -> {
                    com.example.ui.components.PageContextMenuSheet(
                        pageUrl = target.pageUrl,
                        pageTitle = target.pageTitle,
                        canGoBack = activeTab.canGoBack,
                        canGoForward = activeTab.canGoForward,
                        onDismiss = { contextMenuTarget = null },
                        onBack = viewModel::goBack,
                        onForward = viewModel::goForward,
                        onReload = { viewModel.reloadActiveTab(bypassCache = true) },
                        onDownloadPage = viewModel::downloadActivePage,
                        onPrintPage = {
                            val wv = activePrintWebView
                            val pm = context.getSystemService(android.content.Context.PRINT_SERVICE) as? android.print.PrintManager
                            if (wv != null && pm != null) {
                                runCatching {
                                    val jobName = "ORETM - ${target.pageTitle.ifBlank { "Страница" }}"
                                    pm.print(jobName, wv.createPrintDocumentAdapter(jobName), android.print.PrintAttributes.Builder().build())
                                }.onFailure { viewModel.showMessage("Не удалось открыть печать") }
                            } else viewModel.showMessage("Откройте веб-страницу для печати")
                        },
                        onSharePage = { if (target.pageUrl.isNotBlank()) shareLink(target.pageTitle.ifBlank { "ORETM" }, target.pageUrl) },
                        onOpenReaderMode = viewModel::openReaderModeForActiveTab,
                        onCreateQrCode = { showQrGeneratorDialog = true },
                        onTranslatePage = { viewModel.toggleTranslateDialog(true) }
                    )
                }
                null -> Unit
            }

            previewImageUrl?.let { imgUrl ->
                com.example.ui.components.ImagePreviewFullscreenDialog(
                    imageUrl = imgUrl,
                    title = "Предпросмотр фото",
                    onDismiss = { previewImageUrl = null },
                    onDownload = { url ->
                        runCatching {
                            val fileName = android.webkit.URLUtil.guessFileName(url, null, "image/*")
                            val req = android.app.DownloadManager.Request(android.net.Uri.parse(url)).apply {
                                setTitle(fileName)
                                setDescription("ORETM Browser")
                                setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, "ORETM/$fileName")
                            }
                            (context.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager).enqueue(req)
                            viewModel.recordDownload(fileName, url, "image/*", 0L, "COMPLETED", "Downloads/ORETM/$fileName")
                            viewModel.showMessage("Скачивание начато: $fileName")
                        }.onFailure { viewModel.showMessage("Не удалось скачать изображение") }
                    },
                    onSearchWithLens = { url ->
                        runCatching { viewModel.openLensWithImage(android.net.Uri.parse(url)) }
                            .onFailure { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) }
                    },
                    onOpenSource = { url -> viewModel.openNewTab(isIncognito = false, url = url) },
                    onShare = { url -> shareLink(activeTab.title.ifBlank { "ORETM Фото" }, url) }
                )
            }

            if (zoomLoupeEnabled) {
                com.example.ui.components.ZoomLoupeOverlay(onClose = { zoomLoupeEnabled = false })
            }

            if (showSiteLockSheet) {
                com.example.ui.components.SiteLockSecuritySheet(
                    url = activeTab.url,
                    shieldActive = settings.shieldLevel != com.example.data.model.ShieldLevel.OFF,
                    permissionsStore = sitePermissionsStore,
                    onDismiss = { showSiteLockSheet = false }
                )
            }

            val currentPip = pipMediaState
            if (currentPip != null && activeScreen == BrowserOverlayScreen.NONE) {
                val livePip = if (currentPip.kind == com.example.ui.components.PipMediaKind.RADIO) {
                    val st = radioState.currentStation
                    currentPip.copy(
                        title = st?.name ?: currentPip.title,
                        subtitle = st?.genre ?: currentPip.subtitle,
                        isPlaying = radioState.isPlaying || radioState.isBuffering
                    )
                } else currentPip

                com.example.ui.components.FloatingMediaMiniPlayer(
                    state = livePip,
                    onTogglePlay = {
                        if (livePip.kind == com.example.ui.components.PipMediaKind.RADIO) {
                            viewModel.toggleRadioPlayPause()
                        } else {
                            pipMediaState = livePip.copy(isPlaying = !livePip.isPlaying)
                        }
                    },
                    onExpand = {
                        viewModel.openScreen(
                            if (livePip.kind == com.example.ui.components.PipMediaKind.RADIO) {
                                BrowserOverlayScreen.RADIO_FM
                            } else {
                                BrowserOverlayScreen.WORLD_TV
                            }
                        )
                    },
                    onClose = {
                        if (livePip.kind == com.example.ui.components.PipMediaKind.RADIO) {
                            viewModel.stopRadio()
                        }
                        pipMediaState = null
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (zenModeEnabled) 72.dp else 96.dp)
                )
            }

            AnimatedVisibility(
                visible = zenModeEnabled && activeScreen == BrowserOverlayScreen.NONE,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ext.bgElevated.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, ext.accent.copy(alpha = 0.55f)),
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { zenModeEnabled = false }
                        .testTag("zen_mode_exit_pill")
                ) {
                    Text(
                        text = "Выйти из Zen",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }

            // Floating 1-click Reader Mode + Eye-Care Night Filter pill on webpages
            val showFloatingPill = activeScreen == BrowserOverlayScreen.NONE &&
                !activeTab.isHome &&
                activeTab.url.isNotBlank() &&
                !zenModeEnabled &&
                !zoomLoupeEnabled &&
                floatingPillDismissedUrl != activeTab.url
            com.example.ui.components.FloatingReaderAndEyeCarePill(
                visible = showFloatingPill,
                eyeCareEnabled = eyeCareEnabled,
                onOpenReaderMode = viewModel::openReaderModeForActiveTab,
                onToggleEyeCare = toggleEyeCare,
                onDismiss = { floatingPillDismissedUrl = activeTab.url },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 14.dp, bottom = if (pipMediaState != null) 168.dp else 94.dp)
            )

            // Pointer-transparent warm Eye-Care Night Filter tint above app content
            com.example.ui.components.EyeCareNightFilterOverlay(enabled = eyeCareEnabled)

            if (showBottomQuickActions) {
                BottomBarQuickActionsSheet(
                    onDismiss = { showBottomQuickActions = false },
                    onNewTab = { viewModel.openNewTab(isIncognito = false) },
                    onNewIncognitoTab = { viewModel.openNewTab(isIncognito = true) },
                    onVoiceSearch = { viewModel.toggleVoiceSearch(true) },
                    onOpenTranslate = { viewModel.toggleTranslateDialog(true) },
                    onOpenQrScanner = { viewModel.openScreen(BrowserOverlayScreen.LENS_SCANNER) },
                    onOpenTools = { showToolsSheet = true }
                )
            }

            if (showCalculatorDialog) {
                CalculatorDialog(onDismiss = { showCalculatorDialog = false })
            }
            if (showSpeedtestDialog) {
                SpeedtestDialog(onDismiss = { showSpeedtestDialog = false })
            }
            if (showPasswordGenDialog) {
                PasswordGeneratorDialog(
                    onDismiss = { showPasswordGenDialog = false },
                    onShowMessage = viewModel::showMessage
                )
            }
            if (showScreenshotDialog) {
                PageScreenshotDialog(
                    bitmap = capturedScreenshot,
                    pageTitle = activeTab.title.ifBlank { "ORETM Browser" },
                    onDismiss = { showScreenshotDialog = false },
                    onShowMessage = viewModel::showMessage
                )
            }
            if (showTimerDialog) {
                TimerStopwatchDialog(onDismiss = { showTimerDialog = false })
            }
            if (showQrGeneratorDialog) {
                QrGeneratorDialog(
                    initialText = if (activeTab.isHome) "https://oretm.ziordr.studio" else activeTab.url,
                    onDismiss = { showQrGeneratorDialog = false },
                    onShowMessage = viewModel::showMessage
                )
            }
            if (showUnitConverterDialog) {
                UnitConverterDialog(onDismiss = { showUnitConverterDialog = false })
            }

            // Biometric / Fingerprint + 4-digit PIN Lock Gate (global or scoped)
            val activeGate = pendingBiometricGate
            if (isAppLocked || activeGate != null) {
                val gateTarget = activeGate?.first ?: com.example.data.local.BiometricGateTarget.BROWSER
                com.example.ui.components.BiometricLockOverlay(
                    target = gateTarget,
                    hasPin = secState.hasPin,
                    onRequestNativeBiometric = {
                        if (activeGate != null) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                runCatching {
                                    val pb = BiometricPrompt.Builder(context)
                                        .setTitle(gateTarget.label)
                                        .setSubtitle(gateTarget.subtitle)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        pb.setAllowedAuthenticators(
                                            android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_WEAK or
                                                android.hardware.biometrics.BiometricManager.Authenticators.DEVICE_CREDENTIAL
                                        )
                                    } else {
                                        @Suppress("DEPRECATION")
                                        pb.setNegativeButton("Отмена", context.mainExecutor) { _, _ -> }
                                    }
                                    pb.build().authenticate(
                                        CancellationSignal(),
                                        context.mainExecutor,
                                        object : BiometricPrompt.AuthenticationCallback() {
                                            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                                                val action = activeGate.second
                                                pendingBiometricGate = null
                                                action()
                                            }
                                        }
                                    )
                                }.onFailure {
                                    viewModel.showMessage("Используйте резервный PIN-код")
                                }
                            } else {
                                val action = activeGate.second
                                pendingBiometricGate = null
                                action()
                            }
                        } else {
                            triggerUnlockPrompt()
                        }
                    },
                    onVerifyPin = { pin -> securityStore.verifyPin(pin) },
                    onUnlocked = {
                        if (activeGate != null) {
                            val action = activeGate.second
                            pendingBiometricGate = null
                            action()
                        } else {
                            viewModel.unlockApp()
                        }
                    },
                    onCancel = if (activeGate != null) {
                        { pendingBiometricGate = null }
                    } else null
                )
            }
            }
            }
        }
    }
    }
}

@Composable
private fun ThemeAmbientBackdrop(
    isGlass: Boolean,
    isCyberpunk: Boolean,
    isAurora: Boolean = false,
    c1: Color,
    c2: Color
) {
    if (!isGlass && !isCyberpunk && !isAurora) return
    Canvas(modifier = Modifier.fillMaxSize()) {
        if (size.width <= 1f || size.height <= 1f) return@Canvas
        val r1 = (size.width * 0.65f).coerceAtLeast(1f)
        val r2 = (size.width * 0.55f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c1.copy(alpha = 0.18f), Color.Transparent),
                center = Offset(size.width * 0.18f, size.height * 0.14f),
                radius = r1
            ),
            radius = r1,
            center = Offset(size.width * 0.18f, size.height * 0.14f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c2.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.45f),
                radius = r2
            ),
            radius = r2,
            center = Offset(size.width * 0.85f, size.height * 0.45f)
        )
    }
}
