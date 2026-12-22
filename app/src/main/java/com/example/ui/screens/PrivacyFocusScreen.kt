package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AgeFilterGroup
import com.example.data.model.BrowserSettings
import com.example.data.model.CookiePolicy
import com.example.data.model.ShieldLevel
import com.example.data.model.ThreatLogEntry
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrivacyFocusScreen(
    settings: BrowserSettings,
    exceptionsCount: Int,
    onBack: () -> Unit,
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
    onOpenSitePermissions: () -> Unit,
    onOpenExceptions: () -> Unit,
    onOpenDeleteDataDialog: () -> Unit,
    threatLog: List<ThreatLogEntry> = emptyList(),
    onClearThreatLog: () -> Unit = {},
    onSelectAgeGroup: (AgeFilterGroup) -> Unit = {},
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
    securityStore: com.example.data.local.BiometricSecurityStore? = null
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val bioStore = securityStore ?: remember(context) {
        com.example.data.local.BiometricSecurityStore(context)
    }
    val secState by bioStore.state.collectAsState()
    var showSetPinDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(
                title = "Приватность и защита",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("privacy_focus_lazy_column"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero ORETM Shield Banner (Firefox Focus style counter & quick delete)
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, ext.glassBorder)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OretmIcons.GradientBadgeIcon(
                                    colors = listOf(ext.shieldGreen, Color(0xFF0EA5E9)),
                                    boxSize = 46.dp
                                ) {
                                    OretmIcons.Shield(size = 24.dp, tint = ext.shieldGreen, useGradient = false)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Защита ORETM Shield",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Заблокировано трекеров: ${settings.totalBlockedEver}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.shieldGreen
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ShieldLevel.entries.forEach { level ->
                                    FilterChip(
                                        selected = settings.shieldLevel == level,
                                        onClick = { onShieldLevelChange(level) },
                                        label = { Text(level.displayName) },
                                        modifier = Modifier.testTag("focus_shield_${level.name}")
                                    )
                                }
                            }
                            Text(
                                text = settings.shieldLevel.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onOpenDeleteDataDialog,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("focus_delete_browsing_data")
                            ) {
                                OretmIcons.ClearSweep(size = 18.dp, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Удалить данные о работе...")
                            }
                        }
                    }
                }

                // Hardened Mode (Максимальная защита)
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("hardened_mode_card"),
                        shape = RoundedCornerShape(24.dp),
                        color = if (secState.hardenedModeEnabled) {
                            Color(0xFF064E3B).copy(alpha = if (ext.isDark) 0.55f else 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.1.dp,
                            if (secState.hardenedModeEnabled) Color(0xFF10B981) else ext.glassBorder
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Максимальная защита (Hardened Mode)",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                        ),
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = if (secState.hardenedModeEnabled) {
                                            "Все 4 барьера активны: трекеры, фишинг, HTTPS и предупреждение HTTP"
                                        } else {
                                            "Комплексная защита сайтов, автопереход на HTTPS и анти-фишинг"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                com.example.ui.components.OretmExpressiveSwitch(
                                    checked = secState.hardenedModeEnabled,
                                    onCheckedChange = { enabled ->
                                        bioStore.setHardenedMode(enabled)
                                        if (enabled) {
                                            onShieldLevelChange(ShieldLevel.MAXIMUM)
                                            onHttpsOnlyChange(true)
                                            onBlockDangerousSitesChange(true)
                                            onBlockAdTrackersChange(true)
                                            onBlockAnalyticsTrackersChange(true)
                                            onBlockSocialTrackersChange(true)
                                            onBlockOtherTrackersChange(true)
                                        }
                                    },
                                    activeColor = Color(0xFF10B981),
                                    modifier = Modifier.testTag("switch_hardened_mode")
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "Трекеры" to secState.hardenedBlockThirdPartyTrackers,
                                    "Анти-фишинг" to secState.hardenedPhishingProtection,
                                    "Авто-HTTPS" to secState.hardenedUpgradeHttps,
                                    "HTTP-пароли" to secState.hardenedWarnHttpPassword
                                ).forEach { (label, active) ->
                                    val ok = secState.hardenedModeEnabled && active
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (ok) Color(0xFF10B981).copy(alpha = 0.18f) else ext.bgElevated,
                                        border = BorderStroke(
                                            0.75.dp,
                                            if (ok) Color(0xFF10B981).copy(alpha = 0.50f) else ext.glassBorder
                                        )
                                    ) {
                                        Text(
                                            text = if (ok) "$label: ВКЛ" else label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (ok) Color(0xFF10B981) else ext.textSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Biometric Fingerprint Lock + 4-digit PIN
                item { ChromeGroupHeader("Блокировка отпечатком пальца") }
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .testTag("biometric_settings_card"),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.9.dp, ext.glassBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OretmMenuIcons.FingerprintLock(size = 24.dp, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Вход и защита отпечатком",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                        ),
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = if (secState.hasPin) "Биометрия + резервный 4-значный PIN" else "Нативная биометрия устройства",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.textSecondary
                                    )
                                }
                                com.example.ui.components.OretmExpressiveSwitch(
                                    checked = secState.biometricEnabled,
                                    onCheckedChange = { enabled ->
                                        bioStore.setBiometricEnabled(enabled)
                                        onBiometricLockChange(enabled)
                                    },
                                    modifier = Modifier.testTag("switch_biometric_master")
                                )
                            }

                            androidx.compose.material3.OutlinedButton(
                                onClick = { showSetPinDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("biometric_set_pin_button")
                            ) {
                                Text(
                                    if (secState.hasPin) "Изменить резервный 4-значный PIN"
                                    else "Задать резервный 4-значный PIN"
                                )
                            }

                            if (secState.biometricEnabled) {
                                listOf(
                                    Triple("Вход в весь браузер", secState.lockBrowser, "bio_scope_browser") to { v: Boolean -> bioStore.setLockBrowser(v) },
                                    Triple("Вкладки Инкогнито", secState.lockIncognito, "bio_scope_incognito") to { v: Boolean -> bioStore.setLockIncognito(v) },
                                    Triple("ORETM VPN", secState.lockVpn, "bio_scope_vpn") to { v: Boolean -> bioStore.setLockVpn(v) },
                                    Triple("Сохранённые пароли", secState.lockPasswords, "bio_scope_passwords") to { v: Boolean -> bioStore.setLockPasswords(v) }
                                ).forEach { (meta, onChange) ->
                                    val (label, checked, tag) = meta
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ext.textPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        com.example.ui.components.OretmExpressiveSwitch(
                                            checked = checked,
                                            onCheckedChange = onChange,
                                            modifier = Modifier.testTag(tag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Group 1: Enhanced Tracking Protection (Firefox Focus switches)
                item { ChromeGroupHeader("Улучшенная защита от отслеживания") }

                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировать трекеры рекламы",
                        subtitle = "Баннеры, рекламные сети и всплывающие скрипты",
                        checked = settings.blockAdTrackers,
                        onCheckedChange = onBlockAdTrackersChange,
                        index = 0,
                        totalCount = 5,
                        testTag = "switch_block_ads"
                    ) {
                        OretmIcons.Shield(size = 20.dp, tint = ext.shieldGreen, useGradient = false)
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировать трекеры аналитики",
                        subtitle = "Системы сбора статистики и тепловые карты",
                        checked = settings.blockAnalyticsTrackers,
                        onCheckedChange = onBlockAnalyticsTrackersChange,
                        index = 1,
                        totalCount = 5,
                        testTag = "switch_block_analytics"
                    ) {
                        OretmMenuIcons.SafetyCheck(size = 20.dp, tint = Color(0xFF38BDF8))
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировать социальные трекеры",
                        subtitle = "Скрытые пиксели и кнопки соцсетей",
                        checked = settings.blockSocialTrackers,
                        onCheckedChange = onBlockSocialTrackersChange,
                        index = 2,
                        totalCount = 5,
                        testTag = "switch_block_social"
                    ) {
                        OretmMenuIcons.UserProfile(size = 20.dp, tint = Color(0xFF818CF8))
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировать другие трекеры содержимого",
                        subtitle = "Скрипты цифрового отпечатка (fingerprinting)",
                        checked = settings.blockOtherContentTrackers,
                        onCheckedChange = onBlockOtherTrackersChange,
                        index = 3,
                        totalCount = 5,
                        testTag = "switch_block_other"
                    ) {
                        OretmIcons.PopupBlock(size = 20.dp, tint = Color(0xFFA855F7))
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Запрет отслеживания (Do Not Track)",
                        subtitle = "Отправлять сайтам заголовок DNT: 1",
                        checked = settings.doNotTrack,
                        onCheckedChange = onDoNotTrackChange,
                        index = 4,
                        totalCount = 5,
                        testTag = "switch_dnt"
                    ) {
                        OretmIcons.Lock(size = 20.dp, isSecure = true, tint = ext.shieldGreen)
                    }
                }

                // Group 2: Network Content
                item { ChromeGroupHeader("Сетевое содержимое") }

                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировать веб-шрифты",
                        subtitle = "Ускоряет загрузку и скрывает отслеживание через шрифты",
                        checked = settings.blockWebFonts,
                        onCheckedChange = onBlockWebFontsChange,
                        index = 0,
                        totalCount = 2,
                        testTag = "switch_block_webfonts"
                    ) {
                        OretmIcons.TextScale(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировать JavaScript",
                        subtitle = "Максимальная защита от скриптов на страницах",
                        warningText = "Предупреждение: многие сайты могут работать некорректно без JavaScript.",
                        checked = settings.blockJavaScript,
                        onCheckedChange = onBlockJavaScriptChange,
                        index = 1,
                        totalCount = 2,
                        testTag = "switch_block_js"
                    ) {
                        OretmMenuIcons.JavaScriptIcon(size = 20.dp, tint = Color(0xFFF59E0B))
                    }
                }

                // Group 3: Cookies & Site Data
                item { ChromeGroupHeader("Куки и данные сайтов") }

                item {
                    val shape = segmentedCardShape(0, 3)
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = shape,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        border = BorderStroke(0.75.dp, ext.glassBorder)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OretmMenuIcons.CookieIcon(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = "Политика файлов cookie",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            CookiePolicy.entries.forEach { policy ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onCookiePolicyChange(policy) }
                                        .padding(vertical = 6.dp)
                                        .testTag("cookie_policy_${policy.name}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = settings.cookiePolicy == policy,
                                        onClick = { onCookiePolicyChange(policy) }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Column {
                                        Text(policy.displayName, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            policy.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    ChromeSegmentedItem(
                        title = "Разрешения для сайтов",
                        subtitle = "Геолокация, камера, микрофон и всплывающие окна",
                        index = 1,
                        totalCount = 3,
                        onClick = onOpenSitePermissions,
                        testTag = "privacy_site_permissions",
                        trailing = {
                            OretmIcons.ArrowForward(size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    ) {
                        OretmMenuIcons.SiteSettings(size = 20.dp, tint = MaterialTheme.colorScheme.onSurface)
                    }
                }

                item {
                    ChromeSegmentedItem(
                        title = "Исключения",
                        subtitle = if (exceptionsCount == 0) "Доверенные сайты без блокировки" else "Сайтов в списке: $exceptionsCount",
                        index = 2,
                        totalCount = 3,
                        onClick = onOpenExceptions,
                        testTag = "privacy_exceptions",
                        trailing = {
                            OretmIcons.ArrowForward(size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    ) {
                        OretmMenuIcons.CheckCircle(size = 20.dp, tint = ext.shieldGreen)
                    }
                }

                // Group 4: App Switching & Security
                item { ChromeGroupHeader("Смена приложений и Защита") }

                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировка отпечатком / экраном",
                        subtitle = "Запрашивать биометрию или PIN при возврате в браузер",
                        checked = settings.biometricLockEnabled,
                        onCheckedChange = onBiometricLockChange,
                        index = 0,
                        totalCount = 4,
                        testTag = "switch_biometric_lock"
                    ) {
                        OretmMenuIcons.FingerprintLock(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Невидимка",
                        subtitle = "Скрывать превью вкладки при сворачивании и блокировать скриншоты",
                        checked = settings.stealthModeEnabled,
                        onCheckedChange = onStealthModeChange,
                        index = 1,
                        totalCount = 4,
                        testTag = "switch_stealth_mode"
                    ) {
                        OretmMenuIcons.EyeOff(size = 20.dp, tint = Color(0xFF818CF8))
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировать опасные и обманывающие сайты",
                        subtitle = "Защита от фишинга и вредоносных ресурсов",
                        checked = settings.blockDangerousSites,
                        onCheckedChange = onBlockDangerousSitesChange,
                        index = 2,
                        totalCount = 4,
                        testTag = "switch_safe_browsing"
                    ) {
                        OretmMenuIcons.WarningTriangle(size = 20.dp, tint = Color(0xFFF59E0B))
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Режим «Только HTTPS»",
                        subtitle = "Автоматически переключать небезопасные HTTP-ссылки на HTTPS",
                        checked = settings.httpsOnlyMode,
                        onCheckedChange = onHttpsOnlyChange,
                        index = 3,
                        totalCount = 4,
                        testTag = "switch_https_only"
                    ) {
                        OretmIcons.Lock(size = 20.dp, isSecure = true, tint = ext.shieldGreen)
                    }
                }

                // Group 5: Age Content Filter & Parental Control
                item { ChromeGroupHeader("Возрастной контроль и PIN") }

                item {
                    AgeFilterAndParentalControlCard(
                        settings = settings,
                        onSelectAgeGroup = onSelectAgeGroup,
                        onSetupPin = onSetupParentalPin,
                        onDisablePin = onDisableParentalPin,
                        onWhitelistOnlyChange = onWhitelistOnlyChange,
                        onScreenLimitChange = onScreenLimitChange,
                        onResetScreenTime = onResetScreenTime,
                        onAddBlockedDomain = onAddBlockedDomain,
                        onRemoveBlockedDomain = onRemoveBlockedDomain,
                        onAddAllowedDomain = onAddAllowedDomain,
                        onRemoveAllowedDomain = onRemoveAllowedDomain
                    )
                }

                // Group 6: ORETM Shield Pro Multi-Layer Defense
                item { ChromeGroupHeader("ORETM Shield Pro — Усиленная защита") }

                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировка криптомайнеров",
                        subtitle = "Мгновенная остановка скрытых скриптов майнинга",
                        checked = settings.blockCryptominers,
                        onCheckedChange = onBlockCryptominersChange,
                        index = 0,
                        totalCount = 4,
                        testTag = "switch_block_cryptominers"
                    ) {
                        OretmMenuIcons.SafetyCheck(size = 20.dp, tint = ext.shieldGreen)
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Защита от утечки IP через WebRTC",
                        subtitle = "Скрывает реальный локальный IP-адрес в браузере",
                        checked = settings.blockWebRtcLeaks,
                        onCheckedChange = onBlockWebRtcLeaksChange,
                        index = 1,
                        totalCount = 4,
                        testTag = "switch_block_webrtc"
                    ) {
                        OretmIcons.Lock(size = 20.dp, isSecure = true, tint = Color(0xFF0EA5E9))
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Анти-фингерпринтинг",
                        subtitle = "Маскировка параметров устройства от трекеров",
                        checked = settings.antiFingerprinting,
                        onCheckedChange = onAntiFingerprintingChange,
                        index = 2,
                        totalCount = 4,
                        testTag = "switch_anti_fingerprint"
                    ) {
                        OretmMenuIcons.FingerprintLock(size = 20.dp, tint = Color(0xFFA855F7))
                    }
                }
                item {
                    ChromeSegmentedSwitchItem(
                        title = "Блокировка опасных загрузок",
                        subtitle = "Подтверждение перед скачиванием .exe, .apk, .bat, .msi, .scr",
                        checked = settings.blockDangerousDownloads,
                        onCheckedChange = onBlockDangerousDownloadsChange,
                        index = 3,
                        totalCount = 4,
                        testTag = "switch_block_dangerous_downloads"
                    ) {
                        OretmMenuIcons.WarningTriangle(size = 20.dp, tint = Color(0xFFF59E0B))
                    }
                }

                // Live Threat Log
                item {
                    LiveThreatLogCard(
                        threatLog = threatLog,
                        onClearLog = onClearThreatLog
                    )
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showSetPinDialog) {
        com.example.ui.components.SetBiometricPinDialog(
            hasExistingPin = secState.hasPin,
            onSavePin = { pin -> bioStore.setPin(pin) },
            onClearPin = { bioStore.clearPin() },
            onDismiss = { showSetPinDialog = false }
        )
    }
}
