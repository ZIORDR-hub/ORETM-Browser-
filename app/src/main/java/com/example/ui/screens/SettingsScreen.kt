package com.example.ui.screens

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedAddressEntity
import com.example.data.local.SavedCredentialEntity
import com.example.data.local.SavedPaymentEntity
import com.example.data.local.SiteExceptionEntity
import com.example.data.model.AddressBarPosition
import com.example.data.model.AppLanguageOption
import com.example.data.model.BrowserSettings
import com.example.data.model.BrowserThemeMode
import com.example.data.model.CookiePolicy
import com.example.data.model.IconVisualStyle
import com.example.data.model.LocalAppStrings
import com.example.data.model.LocalizationCatalog
import com.example.data.model.RegionOption
import com.example.data.model.SearchEngine
import com.example.data.model.SettingsSubPage
import com.example.data.model.ShieldLevel
import com.example.data.model.TabAutoCloseOption
import com.example.ui.components.OretmGlobalWallpaperBackdrop
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

private data class SearchableSettingEntry(
    val title: String,
    val valueText: String?,
    val subtitle: String,
    val keywords: String,
    val testTag: String,
    val badgeColor: Color,
    val icon: @Composable () -> Unit,
    val onClick: () -> Unit
)

@Composable
fun SettingsScreen(
    settings: BrowserSettings,
    subPage: SettingsSubPage,
    siteExceptions: List<SiteExceptionEntity>,
    credentials: List<SavedCredentialEntity>,
    addresses: List<SavedAddressEntity>,
    payments: List<SavedPaymentEntity>,
    onBack: () -> Unit,
    onNavigateSubPage: (SettingsSubPage) -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenVpn: () -> Unit = {},
    onOpenScanner: () -> Unit = {},
    onOpenFileExplorer: () -> Unit = {},
    onOpenUnifiedLibrary: () -> Unit = {},
    onOpenUrl: (String) -> Unit,
    onOpenDeleteDataDialog: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onSyncBookmarksChange: (Boolean) -> Unit,
    onSyncHistoryChange: (Boolean) -> Unit,
    onSyncPasswordsChange: (Boolean) -> Unit,
    onSearchEngineChange: (SearchEngine) -> Unit,
    onOpenSearchEngineOnLaunchChange: (Boolean) -> Unit = {},
    onAddressBarPositionChange: (AddressBarPosition) -> Unit,
    onShieldLevelChange: (ShieldLevel) -> Unit,
    onBlockAdTrackersChange: (Boolean) -> Unit,
    onBlockAnalyticsTrackersChange: (Boolean) -> Unit,
    onBlockSocialTrackersChange: (Boolean) -> Unit,
    onBlockOtherTrackersChange: (Boolean) -> Unit,
    onBlockWebFontsChange: (Boolean) -> Unit,
    onBlockJavaScriptChange: (Boolean) -> Unit,
    onCookiePolicyChange: (CookiePolicy) -> Unit,
    onDoNotTrackChange: (Boolean) -> Unit,
    onBiometricLockChange: (Boolean) -> Unit,
    onStealthModeChange: (Boolean) -> Unit,
    onBlockDangerousSitesChange: (Boolean) -> Unit,
    onHttpsOnlyChange: (Boolean) -> Unit,
    onRunSafetyCheck: () -> Unit,
    onAddCredential: (String, String, String) -> Unit,
    onDeleteCredential: (Long) -> Unit,
    onAddAddress: (String, String, String, String, String) -> Unit,
    onDeleteAddress: (Long) -> Unit,
    onAddPayment: (String, String, String, String) -> Unit,
    onDeletePayment: (Long) -> Unit,
    onTabAutoCloseChange: (TabAutoCloseOption) -> Unit,
    onGroupByColorChange: (Boolean) -> Unit,
    onConfirmCloseChange: (Boolean) -> Unit,
    onHomeEnabledChange: (Boolean) -> Unit,
    onCustomHomeUrlChange: (String) -> Unit,
    onSiteNotificationsChange: (Boolean) -> Unit,
    onDownloadAlertsChange: (Boolean) -> Unit,
    onTextZoomChange: (Int) -> Unit,
    onForceEnableZoomChange: (Boolean) -> Unit,
    onForceDarkChange: (Boolean) -> Unit,
    onShowReaderPromptChange: (Boolean) -> Unit,
    onLocationChange: (Boolean) -> Unit,
    onCameraChange: (Boolean) -> Unit,
    onMicChange: (Boolean) -> Unit,
    onBlockPopupsChange: (Boolean) -> Unit,
    onDataSaverChange: (Boolean) -> Unit,
    onAddException: (String) -> Unit,
    onDeleteException: (Long) -> Unit,
    onAppLanguageCodeChange: (String) -> Unit,
    onTranslateTargetChange: (AppLanguageOption) -> Unit,
    onAutoOfferTranslateChange: (Boolean) -> Unit,
    onRegionChange: (RegionOption) -> Unit,
    onToggleWidgetSlot: (String, Boolean) -> Unit,
    onMoveWidgetSlot: (String, Int) -> Unit,
    onAddCustomWidget: (String, String, Long) -> Unit,
    onDeleteCustomWidget: (String) -> Unit,
    onPowerSavingChange: (Boolean) -> Unit,
    onAnimationsChange: (Boolean) -> Unit,
    onTurboModeChange: (Boolean) -> Unit = {},
    onOptimizedModeChange: (Boolean) -> Unit = {},
    onCardOpacityChange: (Float) -> Unit,
    onClearCacheNow: () -> Unit,
    onReopenOnboarding: () -> Unit,
    onOpenSignInModal: () -> Unit = {},
    onSignOutToGuest: () -> Unit = {},
    onTripleTapLogo: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    threatLog: List<com.example.data.model.ThreatLogEntry> = emptyList(),
    onClearThreatLog: () -> Unit = {},
    onSelectAgeGroup: (com.example.data.model.AgeFilterGroup) -> Unit = {},
    onSetupParentalPin: () -> Unit = {},
    onDisableParentalPin: () -> Unit = {},
    onWhitelistOnlyChange: (Boolean) -> Unit = {},
    onScreenLimitChange: (Int) -> Unit = {},
    onResetScreenTime: () -> Unit = {},
    onAddBlockedDomain: (String) -> Unit = {},
    onRemoveBlockedDomain: (String) -> Unit = {},
    onAddAllowedDomain: (String) -> Unit = {},
    onRemoveAllowedDomain: (String) -> Unit = {},
    onBlockCryptominersChange: (Boolean) -> Unit = {},
    onBlockWebRtcLeaksChange: (Boolean) -> Unit = {},
    onAntiFingerprintingChange: (Boolean) -> Unit = {},
    onBlockDangerousDownloadsChange: (Boolean) -> Unit = {},
    onGestureSwipeTabsChange: (Boolean) -> Unit = {},
    onGesturePullToRefreshChange: (Boolean) -> Unit = {},
    onGestureDoubleTapTopChange: (Boolean) -> Unit = {},
    onGestureSwipeDownSearchChange: (Boolean) -> Unit = {},
    onGestureHapticsChange: (Boolean) -> Unit = {},
    savedBackups: List<java.io.File> = emptyList(),
    onExportBackupJson: () -> String = { "{}" },
    onSaveBackupFile: () -> Unit = {},
    onRestoreBackupFile: (java.io.File) -> Unit = {},
    onRestoreBackupJson: (String) -> Boolean = { false },
    onLabSmartProxyViewerChange: (Boolean) -> Unit = {},
    onLabSmoothPhysicsChange: (Boolean) -> Unit = {},
    onLabPredictivePreloadChange: (Boolean) -> Unit = {},
    onLabReaderAutoEnhanceChange: (Boolean) -> Unit = {},
    onResetLabs: () -> Unit = {},
    sitePermissionsStore: com.example.data.local.SitePermissionsStore? = null,
    securityStore: com.example.data.local.BiometricSecurityStore? = null,
    onRequireBiometricGate: (com.example.data.local.BiometricGateTarget, () -> Unit) -> Unit = { _, action -> action() }
) {
    BackHandler(onBack = onBack)

    val animateTransitions = settings.animationsEnabled && !settings.powerSavingEnabled && !settings.optimizedModeEnabled

    Box(modifier = Modifier.fillMaxSize()) {
        OretmGlobalWallpaperBackdrop(
            settings = settings,
            isIncognito = false,
            extraDimFactor = 1.25f
        )
        AnimatedContent(
            targetState = subPage,
        transitionSpec = {
            if (!animateTransitions) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else if (targetState != SettingsSubPage.MAIN) {
                (slideInHorizontally(tween(220)) { it / 4 } + fadeIn(tween(180))) togetherWith
                    (slideOutHorizontally(tween(200)) { -it / 6 } + fadeOut(tween(150)))
            } else {
                (slideInHorizontally(tween(220)) { -it / 4 } + fadeIn(tween(180))) togetherWith
                    (slideOutHorizontally(tween(200)) { it / 6 } + fadeOut(tween(150)))
            }
        },
        label = "settings_subpage_nav"
    ) { page ->
        when (page) {
            SettingsSubPage.MAIN -> MainAyuStyleSettingsPage(
                settings = settings,
                credentialsCount = credentials.size,
                onBack = onBack,
                onNavigateSubPage = { nextPage ->
                    if (nextPage == SettingsSubPage.AUTOFILL) {
                        onRequireBiometricGate(com.example.data.local.BiometricGateTarget.PASSWORDS) {
                            onNavigateSubPage(nextPage)
                        }
                    } else {
                        onNavigateSubPage(nextPage)
                    }
                },
                onOpenCustomization = onOpenCustomization,
                onOpenDownloads = onOpenDownloads,
                onOpenVpn = onOpenVpn,
                onOpenScanner = onOpenScanner,
                onOpenFileExplorer = onOpenFileExplorer,
                onOpenUnifiedLibrary = onOpenUnifiedLibrary,
                onSearchEngineChange = onSearchEngineChange,
                onOpenSearchEngineOnLaunchChange = onOpenSearchEngineOnLaunchChange,
                onAddressBarPositionChange = onAddressBarPositionChange,
                onShowMessage = onShowMessage
            )

            SettingsSubPage.ACCOUNT_SYNC -> AccountSyncSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onSaveProfile = onSaveProfile,
                onOpenSignInModal = onOpenSignInModal,
                onSignOutToGuest = onSignOutToGuest,
                onSyncBookmarksChange = onSyncBookmarksChange,
                onSyncHistoryChange = onSyncHistoryChange,
                onSyncPasswordsChange = onSyncPasswordsChange,
                onOpenCustomization = onOpenCustomization
            )

            SettingsSubPage.PRIVACY_FOCUS -> PrivacyFocusScreen(
                settings = settings,
                exceptionsCount = siteExceptions.size,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onShieldLevelChange = onShieldLevelChange,
                onBlockAdTrackersChange = onBlockAdTrackersChange,
                onBlockAnalyticsTrackersChange = onBlockAnalyticsTrackersChange,
                onBlockSocialTrackersChange = onBlockSocialTrackersChange,
                onBlockOtherTrackersChange = onBlockOtherTrackersChange,
                onBlockWebFontsChange = onBlockWebFontsChange,
                onBlockJavaScriptChange = onBlockJavaScriptChange,
                onCookiePolicyChange = onCookiePolicyChange,
                onDoNotTrackChange = onDoNotTrackChange,
                onBiometricLockChange = onBiometricLockChange,
                onStealthModeChange = onStealthModeChange,
                onBlockDangerousSitesChange = onBlockDangerousSitesChange,
                onHttpsOnlyChange = onHttpsOnlyChange,
                onOpenSitePermissions = { onNavigateSubPage(SettingsSubPage.SITE_SETTINGS) },
                onOpenExceptions = { onNavigateSubPage(SettingsSubPage.SITE_EXCEPTIONS) },
                onOpenDeleteDataDialog = onOpenDeleteDataDialog,
                threatLog = threatLog,
                onClearThreatLog = onClearThreatLog,
                onSelectAgeGroup = onSelectAgeGroup,
                onSetupParentalPin = onSetupParentalPin,
                onDisableParentalPin = onDisableParentalPin,
                onWhitelistOnlyChange = onWhitelistOnlyChange,
                onScreenLimitChange = onScreenLimitChange,
                onResetScreenTime = onResetScreenTime,
                onAddBlockedDomain = onAddBlockedDomain,
                onRemoveBlockedDomain = onRemoveBlockedDomain,
                onAddAllowedDomain = onAddAllowedDomain,
                onRemoveAllowedDomain = onRemoveAllowedDomain,
                onBlockCryptominersChange = onBlockCryptominersChange,
                onBlockWebRtcLeaksChange = onBlockWebRtcLeaksChange,
                onAntiFingerprintingChange = onAntiFingerprintingChange,
                onBlockDangerousDownloadsChange = onBlockDangerousDownloadsChange,
                securityStore = securityStore
            )

            SettingsSubPage.SAFETY_CHECK -> SafetyCheckSubScreen(
                settings = settings,
                savedPasswordsCount = credentials.size,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onRunCheck = onRunSafetyCheck,
                onOpenPrivacyFocus = { onNavigateSubPage(SettingsSubPage.PRIVACY_FOCUS) }
            )

            SettingsSubPage.AUTOFILL -> AutofillSubScreen(
                credentials = credentials,
                addresses = addresses,
                payments = payments,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onAddCredential = onAddCredential,
                onDeleteCredential = onDeleteCredential,
                onAddAddress = onAddAddress,
                onDeleteAddress = onDeleteAddress,
                onAddPayment = onAddPayment,
                onDeletePayment = onDeletePayment,
                onCopied = onShowMessage
            )

            SettingsSubPage.TABS_SETTINGS -> TabsSettingsSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onAutoCloseChange = onTabAutoCloseChange,
                onGroupByColorChange = onGroupByColorChange,
                onConfirmCloseChange = onConfirmCloseChange
            )

            SettingsSubPage.HOME_PAGE_SETTINGS -> WidgetsManagerSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onHomeEnabledChange = onHomeEnabledChange,
                onCustomUrlChange = onCustomHomeUrlChange,
                onToggleWidgetSlot = onToggleWidgetSlot,
                onMoveWidgetSlot = onMoveWidgetSlot,
                onAddCustomWidget = onAddCustomWidget,
                onDeleteCustomWidget = onDeleteCustomWidget
            )

            SettingsSubPage.WIDGETS_MANAGER -> WidgetsManagerSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onHomeEnabledChange = onHomeEnabledChange,
                onCustomUrlChange = onCustomHomeUrlChange,
                onToggleWidgetSlot = onToggleWidgetSlot,
                onMoveWidgetSlot = onMoveWidgetSlot,
                onAddCustomWidget = onAddCustomWidget,
                onDeleteCustomWidget = onDeleteCustomWidget
            )

            SettingsSubPage.NOTIFICATIONS -> NotificationsSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onSiteNotificationsChange = onSiteNotificationsChange,
                onDownloadAlertsChange = onDownloadAlertsChange
            )

            SettingsSubPage.ACCESSIBILITY -> AccessibilitySubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onTextZoomChange = onTextZoomChange,
                onForceEnableZoomChange = onForceEnableZoomChange,
                onForceDarkChange = onForceDarkChange,
                onShowReaderPromptChange = onShowReaderPromptChange
            )

            SettingsSubPage.SITE_SETTINGS -> SiteSettingsSubScreen(
                settings = settings,
                permissionsStore = sitePermissionsStore,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onLocationChange = onLocationChange,
                onCameraChange = onCameraChange,
                onMicChange = onMicChange,
                onPopupsChange = onBlockPopupsChange,
                onBlockJsChange = onBlockJavaScriptChange,
                onDataSaverChange = onDataSaverChange
            )

            SettingsSubPage.SITE_EXCEPTIONS -> SiteExceptionsSubScreen(
                exceptions = siteExceptions,
                onBack = { onNavigateSubPage(SettingsSubPage.PRIVACY_FOCUS) },
                onAddException = onAddException,
                onDeleteException = onDeleteException
            )

            SettingsSubPage.LANGUAGES -> Languages75SubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onLanguageCodeChange = onAppLanguageCodeChange,
                onTranslateTargetChange = onTranslateTargetChange,
                onAutoOfferTranslateChange = onAutoOfferTranslateChange
            )

            SettingsSubPage.REGION_PICKER -> RegionsPickerSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onRegionSelected = onRegionChange
            )

            SettingsSubPage.POWER_PERFORMANCE -> PowerPerformanceSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onPowerSavingChange = onPowerSavingChange,
                onAnimationsChange = onAnimationsChange,
                onTurboModeChange = onTurboModeChange,
                onOptimizedModeChange = onOptimizedModeChange,
                onCardOpacityChange = onCardOpacityChange,
                onClearCacheNow = onClearCacheNow
            )

            SettingsSubPage.ABOUT_BROWSER -> AboutBrowserSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onOpenUrl = onOpenUrl,
                onReopenOnboarding = onReopenOnboarding,
                onTripleTapLogo = onTripleTapLogo
            )

            SettingsSubPage.HELP_FEEDBACK -> HelpFeedbackSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onCopied = onShowMessage
            )

            SettingsSubPage.GESTURES_CONTROLS -> GesturesControlsSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onSwipeTabsChange = onGestureSwipeTabsChange,
                onPullToRefreshChange = onGesturePullToRefreshChange,
                onDoubleTapTopChange = onGestureDoubleTapTopChange,
                onSwipeDownSearchChange = onGestureSwipeDownSearchChange,
                onHapticsChange = onGestureHapticsChange
            )

            SettingsSubPage.BACKUP_EXPORT -> BackupExportSubScreen(
                settings = settings,
                savedBackups = savedBackups,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onExportJson = onExportBackupJson,
                onSaveBackupFile = onSaveBackupFile,
                onRestoreBackupFile = onRestoreBackupFile,
                onRestoreBackupJson = onRestoreBackupJson,
                onShowMessage = onShowMessage
            )

            SettingsSubPage.ORETM_LABS -> OretmLabsSubScreen(
                settings = settings,
                onBack = { onNavigateSubPage(SettingsSubPage.MAIN) },
                onSmartProxyViewerChange = onLabSmartProxyViewerChange,
                onSmoothPhysicsChange = onLabSmoothPhysicsChange,
                onPredictivePreloadChange = onLabPredictivePreloadChange,
                onReaderAutoEnhanceChange = onLabReaderAutoEnhanceChange,
                onResetLabs = onResetLabs
            )
        }
        }
    }
}

@Composable
private fun MainAyuStyleSettingsPage(
    settings: BrowserSettings,
    credentialsCount: Int,
    onBack: () -> Unit,
    onNavigateSubPage: (SettingsSubPage) -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenVpn: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenFileExplorer: () -> Unit,
    onOpenUnifiedLibrary: () -> Unit,
    onSearchEngineChange: (SearchEngine) -> Unit,
    onOpenSearchEngineOnLaunchChange: (Boolean) -> Unit = {},
    onAddressBarPositionChange: (AddressBarPosition) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var showSearchEnginePicker by remember { mutableStateOf(false) }
    var showAddressPosPicker by remember { mutableStateOf(false) }

    val activeLanguage = remember(settings.appLanguageCode) {
        LocalizationCatalog.findLanguage(settings.appLanguageCode)
    }

    var showDefaultBrowserDialog by remember { mutableStateOf(false) }
    var isDefaultBrowserMarked by remember {
        mutableStateOf(com.example.ui.components.getDefaultBrowserMarkedState(context))
    }

    val openDefaultBrowserSettings: () -> Unit = {
        showDefaultBrowserDialog = true
    }

    val allSearchEntries = remember(settings, strings, activeLanguage) {
        listOf(
            SearchableSettingEntry(
                title = strings.customizationCardTitle,
                valueText = settings.themeMode.displayName,
                subtitle = strings.customizationCardSubtitle,
                keywords = "кастомизация темы новогодняя обои фон шрифты цвета",
                testTag = "settings_search_customization",
                badgeColor = Color(0xFF8B5CF6),
                icon = { OretmIcons.Palette(size = 18.dp, tint = Color.White) },
                onClick = onOpenCustomization
            ),
            SearchableSettingEntry(
                title = "ORETM Аккаунт",
                valueText = settings.accountName,
                subtitle = settings.accountEmail,
                keywords = "аккаунт профиль синхронизация закладки",
                testTag = "settings_search_account",
                badgeColor = Color(0xFF3B82F6),
                icon = { OretmMenuIcons.UserProfile(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.ACCOUNT_SYNC) }
            ),
            SearchableSettingEntry(
                title = strings.searchEngineLabel,
                valueText = settings.searchEngine.displayName,
                subtitle = "Поиск по умолчанию в адресной строке",
                keywords = "поиск google duckduckgo яндекс bing brave startpage ecosia",
                testTag = "settings_search_engine",
                badgeColor = Color(0xFF0EA5E9),
                icon = { OretmIcons.Search(size = 18.dp, tint = Color.White) },
                onClick = { showSearchEnginePicker = true }
            ),
            SearchableSettingEntry(
                title = strings.addressBarLabel,
                valueText = settings.addressBarPosition.displayName,
                subtitle = "Сверху или снизу экрана",
                keywords = "адресная строка панель",
                testTag = "settings_search_address_bar",
                badgeColor = Color(0xFF6366F1),
                icon = { OretmIcons.Search(size = 18.dp, tint = Color.White) },
                onClick = { showAddressPosPicker = true }
            ),
            SearchableSettingEntry(
                title = strings.privacySecurityLabel,
                valueText = settings.shieldLevel.displayName,
                subtitle = "Shield • Заблокировано ${settings.totalBlockedEver}",
                keywords = "конфиденциальность приватность shield трекеры куки биометрия невидимка",
                testTag = "settings_search_privacy",
                badgeColor = Color(0xFF22C55E),
                icon = { OretmIcons.Shield(size = 18.dp, tint = Color.White, useGradient = false) },
                onClick = { onNavigateSubPage(SettingsSubPage.PRIVACY_FOCUS) }
            ),
            SearchableSettingEntry(
                title = strings.safetyCheckLabel,
                valueText = null,
                subtitle = "Проверка защиты, HTTPS и паролей",
                keywords = "безопасность проверка аудит",
                testTag = "settings_search_safety",
                badgeColor = Color(0xFF06B6D4),
                icon = { OretmMenuIcons.SafetyCheck(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.SAFETY_CHECK) }
            ),
            SearchableSettingEntry(
                title = strings.languageLabel,
                valueText = activeLanguage.nameRu,
                subtitle = "${LocalizationCatalog.languages.size} языков и переводчик",
                keywords = "язык русский english deutsch turkish язык интерфейса",
                testTag = "settings_search_languages",
                badgeColor = Color(0xFF8B5CF6),
                icon = { OretmMenuIcons.TranslateIcon(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.LANGUAGES) }
            ),
            SearchableSettingEntry(
                title = strings.regionLabel,
                valueText = settings.region.formattedLabel,
                subtitle = "Погода и валюта региона",
                keywords = "регион страна город фрайберг погода валюта",
                testTag = "settings_search_region",
                badgeColor = Color(0xFF0EA5E9),
                icon = { OretmMenuIcons.RegionGlobe(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.REGION_PICKER) }
            ),
            SearchableSettingEntry(
                title = strings.homePageWidgetsLabel,
                valueText = "${settings.resolvedWidgetSlots().count { it.enabled }} вкл.",
                subtitle = "Конструктор системных и своих виджетов",
                keywords = "виджеты главная погода валюта заметки часы конструктор",
                testTag = "settings_search_widgets",
                badgeColor = Color(0xFF10B981),
                icon = { OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.WIDGETS_MANAGER) }
            ),
            SearchableSettingEntry(
                title = strings.powerSavingLabel,
                valueText = if (settings.powerSavingEnabled) "ВКЛ" else "ВЫКЛ",
                subtitle = "Анимации, прозрачность карточек и очистка кэша",
                keywords = "энергосбережение кэш память анимации батарея",
                testTag = "settings_search_power",
                badgeColor = Color(0xFFF59E0B),
                icon = { OretmMenuIcons.BatterySaver(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.POWER_PERFORMANCE) }
            ),
            SearchableSettingEntry(
                title = strings.tabsLabel,
                valueText = settings.tabAutoClose.displayName,
                subtitle = "Автоочистка и группы вкладок",
                keywords = "вкладки группы цвета автозакрытие",
                testTag = "settings_search_tabs",
                badgeColor = Color(0xFF3B82F6),
                icon = { OretmMenuIcons.TabGroup(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.TABS_SETTINGS) }
            ),
            SearchableSettingEntry(
                title = strings.autofillLabel,
                valueText = null,
                subtitle = "Пароли, адреса и карты",
                keywords = "автозаполнение пароли адреса карты",
                testTag = "settings_search_autofill",
                badgeColor = Color(0xFFF59E0B),
                icon = { OretmMenuIcons.KeyPassword(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.AUTOFILL) }
            ),
            SearchableSettingEntry(
                title = strings.notificationsLabel,
                valueText = null,
                subtitle = "Разрешения и загрузки",
                keywords = "уведомления сайты",
                testTag = "settings_search_notifications",
                badgeColor = Color(0xFFEF4444),
                icon = { OretmMenuIcons.Bell(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.NOTIFICATIONS) }
            ),
            SearchableSettingEntry(
                title = strings.accessibilityLabel,
                valueText = "${settings.textZoomPercent}%",
                subtitle = "Масштаб текста и чтение",
                keywords = "спец возможности масштаб шрифт",
                testTag = "settings_search_accessibility",
                badgeColor = Color(0xFF6366F1),
                icon = { OretmMenuIcons.AccessibilityIcon(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.ACCESSIBILITY) }
            ),
            SearchableSettingEntry(
                title = strings.siteSettingsLabel,
                valueText = null,
                subtitle = "Камера, микрофон, JS и геолокация",
                keywords = "сайты камера микрофон javascript",
                testTag = "settings_search_site_settings",
                badgeColor = Color(0xFF06B6D4),
                icon = { OretmMenuIcons.SiteSettings(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.SITE_SETTINGS) }
            ),
            SearchableSettingEntry(
                title = strings.downloadsLabel,
                valueText = null,
                subtitle = settings.downloadFolderName,
                keywords = "скачанные файлы загрузки",
                testTag = "settings_search_downloads",
                badgeColor = Color(0xFF22C55E),
                icon = { OretmIcons.Download(size = 18.dp, tint = Color.White) },
                onClick = onOpenDownloads
            ),
            SearchableSettingEntry(
                title = "ORETM VPN",
                valueText = if (!settings.isSignedIn) "Замок" else if (settings.vpnConnected) "Вкл" else "Выкл",
                subtitle = "Защищённый профиль • 6 стран",
                keywords = "vpn впн туннель сервер прокси",
                testTag = "settings_search_vpn",
                badgeColor = Color(0xFF6366F1),
                icon = { OretmMenuIcons.VpnShieldKey(size = 18.dp, tint = Color.White) },
                onClick = onOpenVpn
            ),
            SearchableSettingEntry(
                title = "Сканер безопасности",
                valueText = "${settings.lastSecurityScanScore}%",
                subtitle = "Проверка загрузок, кэша и угроз",
                keywords = "сканер вирусы безопасность очистка кэш",
                testTag = "settings_search_scanner",
                badgeColor = Color(0xFF22C55E),
                icon = { OretmMenuIcons.VirusScanIcon(size = 18.dp, tint = Color.White) },
                onClick = onOpenScanner
            ),
            SearchableSettingEntry(
                title = "Проводник ORETM",
                valueText = null,
                subtitle = "Файлы приложения и выбор документов",
                keywords = "проводник файлы документы apk архивы",
                testTag = "settings_search_explorer",
                badgeColor = Color(0xFFF59E0B),
                icon = { OretmMenuIcons.ExplorerFolder(size = 18.dp, tint = Color.White) },
                onClick = onOpenFileExplorer
            ),
            SearchableSettingEntry(
                title = "Библиотека",
                valueText = null,
                subtitle = "История, поиск, загрузки, файлы и закладки",
                keywords = "библиотека история поиск закладки файлы",
                testTag = "settings_search_library",
                badgeColor = Color(0xFF0EA5E9),
                icon = { OretmMenuIcons.LibraryBooks(size = 18.dp, tint = Color.White) },
                onClick = onOpenUnifiedLibrary
            ),
            SearchableSettingEntry(
                title = "Жесты и управление",
                valueText = null,
                subtitle = "Свайпы, Pull-to-Refresh, двойной тап и отклик",
                keywords = "жесты свайп управление вибрация отклик",
                testTag = "settings_search_gestures",
                badgeColor = Color(0xFF0EA5E9),
                icon = { OretmIcons.Refresh(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.GESTURES_CONTROLS) }
            ),
            SearchableSettingEntry(
                title = "Бэкап и экспорт",
                valueText = "JSON",
                subtitle = "Сохранение и восстановление закладок, темы и обоев",
                keywords = "бэкап резервная копия экспорт импорт json восстановление",
                testTag = "settings_search_backup",
                badgeColor = Color(0xFF10B981),
                icon = { OretmIcons.Download(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.BACKUP_EXPORT) }
            ),
            SearchableSettingEntry(
                title = "Лаборатория ORETM",
                valueText = "Beta",
                subtitle = "Экспериментальные функции и плавная физика 60 FPS",
                keywords = "лаборатория эксперименты beta прокси предзагрузка",
                testTag = "settings_search_labs",
                badgeColor = Color(0xFF8B5CF6),
                icon = { OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.ORETM_LABS) }
            ),
            SearchableSettingEntry(
                title = strings.aboutAppLabel,
                valueText = "3.3.0",
                subtitle = "ZIORDR Studio",
                keywords = "о приложении о браузере ziordr studio версия",
                testTag = "settings_search_about",
                badgeColor = Color(0xFF8B5CF6),
                icon = { OretmMenuIcons.InfoCircle(size = 18.dp, tint = Color.White) },
                onClick = { onNavigateSubPage(SettingsSubPage.ABOUT_BROWSER) }
            )
        )
    }

    val filteredEntries = remember(searchQuery, allSearchEntries) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else allSearchEntries.filter {
            it.title.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.keywords.lowercase().contains(q)
        }
    }

    val ext = LocalOretmColors.current
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ext.bgPrimary.copy(alpha = if (ext.isDark) 0.35f else 0.92f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = ext.barBackground.copy(alpha = 0.97f),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(bottom = 8.dp)
                ) {
                    // Top header: Back   Настройки   Help
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("settings_sub_back")
                            ) {
                                OretmIcons.ArrowBack(size = 22.dp, tint = ext.textPrimary)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.settingsTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.textPrimary
                            )
                        }
                        IconButton(
                            onClick = { onNavigateSubPage(SettingsSubPage.HELP_FEEDBACK) },
                            modifier = Modifier.testTag("settings_help_button")
                        ) {
                            OretmMenuIcons.HelpCircle(size = 22.dp, tint = ext.accent)
                        }
                    }

                    // Rounded pill Search Field at top
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .align(Alignment.CenterHorizontally),
                        shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
                        color = ext.bgElevated.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ext.accent.copy(alpha = 0.30f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(start = 14.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OretmIcons.Search(size = 18.dp, tint = ext.textSecondary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = strings.searchSettingsPlaceholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.textSecondary
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ext.textPrimary),
                                    cursorBrush = SolidColor(ext.accent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    OretmIcons.Close(size = 18.dp, tint = ext.textSecondary)
                                }
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("settings_lazy_column"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (searchQuery.isNotBlank()) {
                    if (filteredEntries.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.padding(vertical = 44.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                OretmIcons.Search(size = 38.dp, tint = ext.textSecondary)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Ничего не найдено", style = MaterialTheme.typography.titleMedium, color = ext.textPrimary)
                                Text(
                                    "Попробуйте: «язык», «регион», «виджет», «кэш»",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary
                                )
                            }
                        }
                    } else {
                        item {
                            DarkSettingsGroupCard {
                                filteredEntries.forEachIndexed { idx, entry ->
                                    DarkSettingsRow(
                                        title = entry.title,
                                        subtitle = entry.subtitle,
                                        valueText = entry.valueText,
                                        badgeColor = entry.badgeColor,
                                        badgeIcon = entry.icon,
                                        showDivider = idx < filteredEntries.lastIndex,
                                        testTag = entry.testTag,
                                        onClick = entry.onClick
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val themeCount = BrowserThemeMode.entries.size
                    val iconPackCount = IconVisualStyle.entries.size
                    val totalLanguagesCount = LocalizationCatalog.languages.size
                    val featuredLangCodes = listOf("RU", "EN", "DE", "TR", "KZ", "UZ", "ZH", "ES", "FR", "JA", "KO")
                    val extraLanguagesCount = (totalLanguagesCount - featuredLangCodes.size).coerceAtLeast(0)

                    // 1. Поиск и движок
                    item {
                        SettingsDepartmentHeader(title = "1. Поиск и движок")
                        DarkSettingsGroupCard {
                            DarkSettingsRow(
                                title = strings.searchEngineLabel,
                                subtitle = "Поисковая система по умолчанию",
                                valueText = settings.searchEngine.displayName,
                                badgeColor = Color(0xFF4572C9),
                                badgeIcon = { OretmIcons.Search(size = 18.dp, tint = Color.White) },
                                testTag = "settings_search_engine_row",
                                onClick = { showSearchEnginePicker = true }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clickable { onOpenSearchEngineOnLaunchChange(!settings.openSearchEngineOnLaunch) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .testTag("settings_open_search_on_launch_row"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Открывать поисковик при запуске",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = if (settings.openSearchEngineOnLaunch && settings.searchEngine.homeUrl.isNotBlank()) {
                                            "Стартует ${settings.searchEngine.displayName}"
                                        } else {
                                            "Показывается стартовая страница ORETM"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.textSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                com.example.ui.components.OretmExpressiveSwitch(
                                    checked = settings.openSearchEngineOnLaunch,
                                    onCheckedChange = onOpenSearchEngineOnLaunchChange,
                                    activeColor = Color(0xFF4572C9),
                                    modifier = Modifier.testTag("settings_open_search_on_launch_switch")
                                )
                            }
                            androidx.compose.material3.HorizontalDivider(
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp),
                                thickness = 0.6.dp,
                                color = ext.border.copy(alpha = 0.35f)
                            )
                            DarkSettingsRow(
                                title = strings.addressBarLabel,
                                subtitle = "Расположение панели поиска на экране",
                                valueText = settings.addressBarPosition.displayName,
                                badgeColor = Color(0xFFD99448),
                                badgeIcon = { OretmMenuIcons.DesktopSite(size = 18.dp, tint = Color.White) },
                                testTag = "settings_address_bar_row",
                                onClick = { showAddressPosPicker = true }
                            )
                            DarkSettingsRow(
                                title = "Умный поиск и быстрые ответы",
                                subtitle = "Калькулятор, погода, валюты, переводчик и живые подсказки",
                                valueText = "ВКЛ",
                                valueColor = Color(0xFF10B981),
                                badgeColor = Color(0xFF10B981),
                                badgeIcon = { OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White) },
                                showDivider = false,
                                testTag = "settings_smart_search_info_row",
                                onClick = {
                                    onShowMessage("Умный поиск активен: введите «2+2», «погода», «100 usd в rub» или «переведи hello»")
                                }
                            )
                        }
                    }

                    // 2. Внешний вид и 15+ тем
                    item {
                        SettingsDepartmentHeader(title = "2. Внешний вид и 15+ тем")
                        DarkSettingsGroupCard(
                            containerColor = ext.bgCard.copy(alpha = if (ext.isDark) 0.90f else 0.96f),
                            borderColor = ext.accent.copy(alpha = 0.42f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenCustomization)
                                    .background(ext.accent.copy(alpha = if (ext.isDark) 0.14f else 0.08f))
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("settings_open_customization"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF7D6AD6)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OretmIcons.Palette(size = 22.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.customizationCardTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = "$themeCount тем • $iconPackCount наборов иконок • обои и шрифты",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = ext.accent.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = settings.themeMode.displayName,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = ext.accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                OretmIcons.ArrowForward(size = 16.dp, tint = ext.accent)
                            }
                            androidx.compose.material3.HorizontalDivider(
                                thickness = 0.6.dp,
                                color = ext.border.copy(alpha = 0.35f)
                            )
                            DarkSettingsRow(
                                title = strings.accessibilityLabel,
                                subtitle = "Масштаб шрифта, контраст и режим чтения",
                                valueText = "${settings.textZoomPercent}%",
                                badgeColor = Color(0xFF6675C9),
                                badgeIcon = { OretmMenuIcons.AccessibilityIcon(size = 18.dp, tint = Color.White) },
                                testTag = "settings_accessibility_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.ACCESSIBILITY) }
                            )
                            DarkSettingsRow(
                                title = "Жесты и управление",
                                subtitle = "Свайпы вкладок, Pull-to-Refresh и тактильный отклик",
                                badgeColor = Color(0xFF4B94C9),
                                badgeIcon = { OretmIcons.Refresh(size = 18.dp, tint = Color.White) },
                                showDivider = false,
                                testTag = "settings_gestures_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.GESTURES_CONTROLS) }
                            )
                        }
                    }

                    // 3. Приватность и блокировка рекламы/трекеров
                    item {
                        SettingsDepartmentHeader(title = "3. Приватность и блокировка рекламы/трекеров")
                        DarkSettingsGroupCard {
                            DarkSettingsRow(
                                title = strings.privacySecurityLabel,
                                subtitle = "ORETM Shield, трекеры, возрастной фильтр и PIN-контроль",
                                valueText = "${settings.totalBlockedEver} блок.",
                                valueColor = Color(0xFF10B981),
                                badgeColor = Color(0xFF4CA882),
                                badgeIcon = { OretmIcons.Shield(size = 18.dp, tint = Color.White, useGradient = false) },
                                testTag = "settings_privacy_focus_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.PRIVACY_FOCUS) }
                            )
                            DarkSettingsRow(
                                title = strings.safetyCheckLabel,
                                subtitle = "Аудит HTTPS, утечек и параметров защиты",
                                badgeColor = Color(0xFF4B94C9),
                                badgeIcon = { OretmMenuIcons.SafetyCheck(size = 18.dp, tint = Color.White) },
                                testTag = "settings_safety_check_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.SAFETY_CHECK) }
                            )
                            DarkSettingsRow(
                                title = "ORETM VPN",
                                subtitle = "Защищённое соединение и выбор региона",
                                valueText = if (!settings.isSignedIn) "ZIORDR ID" else if (settings.vpnConnected) "Вкл" else "Выкл",
                                badgeColor = Color(0xFF6675C9),
                                badgeIcon = { OretmMenuIcons.VpnShieldKey(size = 18.dp, tint = Color.White) },
                                testTag = "settings_vpn_row",
                                onClick = onOpenVpn
                            )
                            DarkSettingsRow(
                                title = "Сканер безопасности",
                                subtitle = "Проверка кэша, загрузок и подозрительных файлов",
                                valueText = "${settings.lastSecurityScanScore}%",
                                badgeColor = Color(0xFF45A177),
                                badgeIcon = { OretmMenuIcons.VirusScanIcon(size = 18.dp, tint = Color.White) },
                                testTag = "settings_scanner_row",
                                onClick = onOpenScanner
                            )
                            DarkSettingsRow(
                                title = strings.siteSettingsLabel,
                                subtitle = "Камера, микрофон, геолокация и JavaScript",
                                badgeColor = Color(0xFF4D9BA8),
                                badgeIcon = { OretmMenuIcons.SiteSettings(size = 18.dp, tint = Color.White) },
                                testTag = "settings_site_settings_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.SITE_SETTINGS) }
                            )
                            DarkSettingsRow(
                                title = strings.autofillLabel,
                                subtitle = "Сохранённые пароли, адреса и способы оплаты",
                                valueText = "$credentialsCount",
                                badgeColor = Color(0xFFD99448),
                                badgeIcon = { OretmMenuIcons.KeyPassword(size = 18.dp, tint = Color.White) },
                                showDivider = false,
                                testTag = "settings_autofill_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.AUTOFILL) }
                            )
                        }
                    }

                    // 4. Управление вкладками
                    item {
                        SettingsDepartmentHeader(title = "4. Управление вкладками")
                        DarkSettingsGroupCard {
                            DarkSettingsRow(
                                title = strings.tabsLabel,
                                subtitle = "Автозакрытие, группы и подтверждение закрытия",
                                valueText = settings.tabAutoClose.displayName,
                                badgeColor = Color(0xFF5386D4),
                                badgeIcon = { OretmMenuIcons.TabGroup(size = 18.dp, tint = Color.White) },
                                testTag = "settings_tabs_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.TABS_SETTINGS) }
                            )
                            DarkSettingsRow(
                                title = strings.homePageWidgetsLabel,
                                subtitle = "Конструктор виджетов стартовой страницы и ленты",
                                valueText = "${settings.resolvedWidgetSlots().count { it.enabled }} вкл.",
                                badgeColor = Color(0xFF4CA882),
                                badgeIcon = { OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White) },
                                testTag = "settings_widgets_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.WIDGETS_MANAGER) }
                            )
                            DarkSettingsRow(
                                title = "Библиотека",
                                subtitle = "Единый раздел истории, закладок и сохранённых материалов",
                                badgeColor = Color(0xFF4B94C9),
                                badgeIcon = { OretmMenuIcons.LibraryBooks(size = 18.dp, tint = Color.White) },
                                testTag = "settings_library_row",
                                onClick = onOpenUnifiedLibrary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 66.dp)
                                    .clickable { onNavigateSubPage(SettingsSubPage.ACCOUNT_SYNC) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("settings_account_card"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(settings.accountProvider.accentHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = settings.accountName.take(1).uppercase().ifBlank { "O" },
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = settings.accountName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = "${settings.accountProvider.displayName} • ${settings.accountEmail}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                }
                                Text(
                                    text = if (settings.isSignedIn) settings.accountProvider.badgeCode else "Войти",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.accent
                                )
                            }
                        }
                    }

                    // 5. Загрузки и кэш
                    item {
                        SettingsDepartmentHeader(title = "5. Загрузки и кэш")
                        DarkSettingsGroupCard {
                            DarkSettingsRow(
                                title = strings.downloadsLabel,
                                subtitle = "Папка сохранения и история загрузок",
                                valueText = settings.downloadFolderName,
                                badgeColor = Color(0xFF4CA882),
                                badgeIcon = { OretmIcons.Download(size = 18.dp, tint = Color.White) },
                                testTag = "settings_downloads_row",
                                onClick = onOpenDownloads
                            )
                            DarkSettingsRow(
                                title = "Проводник ORETM",
                                subtitle = "Управление файлами, документами и архивами",
                                badgeColor = Color(0xFFD99448),
                                badgeIcon = { OretmMenuIcons.ExplorerFolder(size = 18.dp, tint = Color.White) },
                                testTag = "settings_explorer_row",
                                onClick = onOpenFileExplorer
                            )
                            DarkSettingsRow(
                                title = strings.powerSavingLabel,
                                subtitle = "Скоростной режим, экономия заряда и очистка кэша",
                                valueText = if (settings.powerSavingEnabled) "ВКЛ" else "ВЫКЛ",
                                badgeColor = Color(0xFFD69A4F),
                                badgeIcon = { OretmMenuIcons.BatterySaver(size = 18.dp, tint = Color.White) },
                                testTag = "settings_power_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.POWER_PERFORMANCE) }
                            )
                            DarkSettingsRow(
                                title = "Бэкап и экспорт",
                                subtitle = "Сохранение закладок, тем и обоев в JSON",
                                valueText = "JSON",
                                badgeColor = Color(0xFF4CA882),
                                badgeIcon = { OretmIcons.Download(size = 18.dp, tint = Color.White) },
                                testTag = "settings_backup_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.BACKUP_EXPORT) }
                            )
                            DarkSettingsRow(
                                title = strings.notificationsLabel,
                                subtitle = "Оповещения от сайтов и статус загрузок",
                                valueText = if (settings.siteNotificationsEnabled) "ВКЛ" else "Тихо",
                                badgeColor = Color(0xFFC96A7B),
                                badgeIcon = { OretmMenuIcons.Bell(size = 18.dp, tint = Color.White) },
                                testTag = "settings_notifications_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.NOTIFICATIONS) }
                            )
                            DarkSettingsRow(
                                title = strings.defaultBrowserLabel,
                                subtitle = if (isDefaultBrowserMarked) {
                                    "Установлен по умолчанию"
                                } else {
                                    "Открывать ссылки по умолчанию в ORETM Browser"
                                },
                                valueText = if (isDefaultBrowserMarked) "Основной" else null,
                                badgeColor = if (isDefaultBrowserMarked) Color(0xFF10B981) else Color(0xFF4572C9),
                                badgeIcon = { OretmMenuIcons.DefaultBrowser(size = 18.dp, tint = Color.White) },
                                testTag = "settings_default_browser_row",
                                onClick = openDefaultBrowserSettings
                            )
                            DarkSettingsRow(
                                title = "Лаборатория ORETM",
                                subtitle = "Экспериментальные функции и плавная физика 60 FPS",
                                valueText = "Beta",
                                badgeColor = Color(0xFF7D6AD6),
                                badgeIcon = { OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White) },
                                showDivider = false,
                                testTag = "settings_labs_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.ORETM_LABS) }
                            )
                        }
                    }

                    // 6. 11 языков и О студии ZIORDR Studio
                    item {
                        SettingsDepartmentHeader(title = "6. 11 языков и О студии ZIORDR Studio")
                        DarkSettingsGroupCard {
                            DarkSettingsRow(
                                title = strings.languageLabel,
                                subtitle = "Интерфейс и встроенный переводчик • всего $totalLanguagesCount яз.",
                                valueText = activeLanguage.nameRu,
                                badgeColor = Color(0xFF7D6AD6),
                                badgeIcon = { OretmMenuIcons.TranslateIcon(size = 18.dp, tint = Color.White) },
                                showDivider = false,
                                testTag = "settings_languages_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.LANGUAGES) }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                featuredLangCodes.forEach { code ->
                                    val isCurrent = activeLanguage.code.equals(code, ignoreCase = true)
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onNavigateSubPage(SettingsSubPage.LANGUAGES) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isCurrent) ext.accent.copy(alpha = 0.20f) else ext.bgElevated.copy(alpha = 0.85f),
                                        border = BorderStroke(
                                            width = 0.8.dp,
                                            color = if (isCurrent) ext.accent.copy(alpha = 0.65f) else ext.glassBorder
                                        )
                                    ) {
                                        Text(
                                            text = code,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isCurrent) ext.accent else ext.textSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (extraLanguagesCount > 0) {
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onNavigateSubPage(SettingsSubPage.LANGUAGES) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = ext.accent.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "+$extraLanguagesCount",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = ext.accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            androidx.compose.material3.HorizontalDivider(
                                modifier = Modifier.padding(start = 66.dp, end = 16.dp),
                                thickness = 0.6.dp,
                                color = ext.border.copy(alpha = 0.35f)
                            )
                            DarkSettingsRow(
                                title = strings.regionLabel,
                                subtitle = "Погода, новости и основная валюта региона",
                                valueText = settings.region.formattedLabel,
                                badgeColor = Color(0xFF4D9BA8),
                                badgeIcon = { OretmMenuIcons.RegionGlobe(size = 18.dp, tint = Color.White) },
                                testTag = "settings_region_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.REGION_PICKER) }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNavigateSubPage(SettingsSubPage.ABOUT_BROWSER) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("settings_about_row"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_art),
                                    contentDescription = "ORETM Browser Globe Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ORETM Browser • ZIORDR Studio",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = "Версия 3.3.0 • Быстрый, приватный, адаптивный",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                }
                                OretmIcons.ArrowForward(size = 15.dp, tint = ext.accent)
                            }
                            androidx.compose.material3.HorizontalDivider(
                                modifier = Modifier.padding(start = 66.dp, end = 16.dp),
                                thickness = 0.6.dp,
                                color = ext.border.copy(alpha = 0.35f)
                            )
                            DarkSettingsRow(
                                title = strings.helpFeedbackLabel,
                                subtitle = "Ответы на частые вопросы и поддержка",
                                badgeColor = Color(0xFF4572C9),
                                badgeIcon = { OretmMenuIcons.HelpCircle(size = 18.dp, tint = Color.White) },
                                showDivider = false,
                                testTag = "settings_help_row",
                                onClick = { onNavigateSubPage(SettingsSubPage.HELP_FEEDBACK) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }
    }

    if (showSearchEnginePicker) {
        AlertDialog(
            onDismissRequest = { showSearchEnginePicker = false },
            title = { Text("Поисковая система") },
            text = {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenSearchEngineOnLaunchChange(!settings.openSearchEngineOnLaunch) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("dialog_open_search_on_launch"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Открывать поисковик сразу при запуске",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Вместо стартовой страницы ORETM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        com.example.ui.components.OretmExpressiveSwitch(
                            checked = settings.openSearchEngineOnLaunch,
                            onCheckedChange = onOpenSearchEngineOnLaunchChange
                        )
                    }
                    SearchEngine.entries.forEach { engine ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSearchEngineChange(engine)
                                    showSearchEnginePicker = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .testTag("dialog_search_${engine.name}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.searchEngine == engine,
                                onClick = {
                                    onSearchEngineChange(engine)
                                    showSearchEnginePicker = false
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            OretmIcons.SearchEngineGlyph(engine = engine, size = 20.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(engine.displayName, style = MaterialTheme.typography.bodyLarge)
                                if (engine.homeUrl.isNotBlank()) {
                                    Text(
                                        engine.homeUrl.removePrefix("https://"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSearchEnginePicker = false }) { Text("Закрыть") }
            }
        )
    }

    if (showAddressPosPicker) {
        AlertDialog(
            onDismissRequest = { showAddressPosPicker = false },
            title = { Text("Положение адресной строки") },
            text = {
                Column {
                    AddressBarPosition.entries.forEach { pos ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onAddressBarPositionChange(pos)
                                    showAddressPosPicker = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.addressBarPosition == pos,
                                onClick = {
                                    onAddressBarPositionChange(pos)
                                    showAddressPosPicker = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(pos.displayName, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddressPosPicker = false }) { Text("Закрыть") }
            }
        )
    }

    if (showDefaultBrowserDialog) {
        com.example.ui.components.DefaultBrowserDialog(
            hapticsEnabled = settings.gestureHapticsEnabled,
            onDismiss = { showDefaultBrowserDialog = false },
            onStatusChanged = { marked -> isDefaultBrowserMarked = marked },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun SettingsDepartmentHeader(title: String) {
    val ext = LocalOretmColors.current
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = ext.accent.copy(alpha = 0.92f),
        maxLines = 1,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 5.dp)
    )
}
