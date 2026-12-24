package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AddressBarPosition
import com.example.data.model.BrowserTab
import com.example.data.model.LocalAppStrings
import com.example.data.model.ShieldLevel
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

@Composable
fun ChromeQuickMenuOverlay(
    visible: Boolean,
    activeTab: BrowserTab,
    isBookmarked: Boolean,
    shieldLevel: ShieldLevel,
    totalBlocked: Long,
    textZoomPercent: Int,
    recentTabsCount: Int,
    addressBarPosition: AddressBarPosition,
    onDismiss: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onToggleBookmark: () -> Unit,
    onDownloadPage: () -> Unit,
    onReload: () -> Unit,
    onNewTab: () -> Unit,
    onNewIncognitoTab: () -> Unit,
    onAddToGroup: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDeleteData: () -> Unit,
    onOpenSiteSettings: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenRecentTabs: () -> Unit,
    onZoomChange: (Int) -> Unit,
    onSharePage: () -> Unit,
    onFindInPage: () -> Unit,
    onOpenTranslate: () -> Unit,
    onOpenReaderMode: () -> Unit,
    onInstallShortcut: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCustomization: () -> Unit = {},
    onOpenHelpFeedback: () -> Unit,
    onOpenAssistant: () -> Unit = {},
    onOpenRadioFm: () -> Unit = {},
    onOpenWorldTv: () -> Unit = {},
    onOpenCurrencyConverter: () -> Unit = {},
    onOpenVpn: () -> Unit = {},
    onOpenScanner: () -> Unit = {},
    onOpenFileExplorer: () -> Unit = {},
    onOpenUnifiedLibrary: () -> Unit = {},
    turboModeEnabled: Boolean = false,
    optimizedModeEnabled: Boolean = false,
    onToggleTurboMode: (Boolean) -> Unit = {},
    onToggleOptimizedMode: (Boolean) -> Unit = {},
    zenModeEnabled: Boolean = false,
    onToggleZenMode: () -> Unit = {},
    zoomLoupeEnabled: Boolean = false,
    onToggleZoomLoupe: () -> Unit = {},
    eyeCareEnabled: Boolean = false,
    onToggleEyeCare: () -> Unit = {}
) {
    val ext = LocalOretmColors.current
    val strings = LocalAppStrings.current
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 220)),
        exit = fadeOut(animationSpec = tween(durationMillis = 180))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (ext.isDark) 0.50f else 0.28f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = if (addressBarPosition == AddressBarPosition.TOP) {
                Alignment.BottomEnd
            } else {
                Alignment.BottomEnd
            }
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    initialOffsetY = { it / 10 },
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMediumLow)
                ) + scaleIn(
                    initialScale = 0.90f,
                    transformOrigin = TransformOrigin(0.92f, 0.96f),
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMedium)
                ) + fadeIn(tween(220)),
                exit = slideOutVertically(
                    targetOffsetY = { it / 12 },
                    animationSpec = tween(160)
                ) + scaleOut(
                    targetScale = 0.92f,
                    transformOrigin = TransformOrigin(0.92f, 0.96f),
                    animationSpec = tween(160)
                ) + fadeOut(tween(160))
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(min = 290.dp, max = 344.dp)
                        .heightIn(max = 600.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                        .testTag("chrome_quick_menu"),
                    shape = RoundedCornerShape(ext.cardCornerRadiusDp.coerceAtLeast(20).dp),
                    color = ext.bgCard,
                    tonalElevation = 8.dp,
                    shadowElevation = 18.dp,
                    border = BorderStroke(1.dp, ext.glassBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Brand Header + Shield Pill
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ext.bgElevated.copy(alpha = 0.72f))
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher_art),
                                    contentDescription = "ORETM Browser Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, ext.glassBorder, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "ORETM Browser",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.textPrimary
                                    )
                                    Text(
                                        text = "Shield: ${shieldLevel.displayName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.shieldGreen
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.shieldGreen.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OretmIcons.Shield(size = 13.dp, tint = ext.shieldGreen, useGradient = false)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "$totalBlocked",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.shieldGreen
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = ext.border.copy(alpha = 0.45f))

                        // Top 5-Icon Quick Action Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ext.bgElevated.copy(alpha = 0.36f))
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val canBack = !activeTab.isHome
                            val canFwd = !activeTab.isHome && activeTab.canGoForward
                            val canPageAction = !activeTab.isHome && activeTab.url.isNotBlank()

                            IconButton(
                                onClick = {
                                    onBack()
                                    onDismiss()
                                },
                                enabled = canBack,
                                modifier = Modifier.testTag("menu_action_back")
                            ) {
                                OretmIcons.ArrowBack(
                                    size = 20.dp,
                                    tint = if (canBack) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                )
                            }

                            IconButton(
                                onClick = {
                                    onForward()
                                    onDismiss()
                                },
                                enabled = canFwd,
                                modifier = Modifier.testTag("menu_action_forward")
                            ) {
                                OretmIcons.ArrowForward(
                                    size = 20.dp,
                                    tint = if (canFwd) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                )
                            }

                            IconButton(
                                onClick = onToggleBookmark,
                                modifier = Modifier.testTag("menu_toggle_bookmark")
                            ) {
                                OretmMenuIcons.Star(
                                    size = 20.dp,
                                    filled = isBookmarked,
                                    tint = if (isBookmarked) Color(0xFFF59E0B)
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }

                            IconButton(
                                onClick = onDownloadPage,
                                enabled = canPageAction,
                                modifier = Modifier.testTag("menu_action_download_page")
                            ) {
                                OretmIcons.Download(
                                    size = 20.dp,
                                    tint = if (canPageAction) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                )
                            }

                            IconButton(
                                onClick = onSharePage,
                                enabled = canPageAction,
                                modifier = Modifier.testTag("menu_share")
                            ) {
                                OretmIcons.Share(
                                    size = 20.dp,
                                    tint = if (canPageAction) ext.textPrimary
                                    else ext.textSecondary.copy(alpha = 0.35f)
                                )
                            }
                        }

                        HorizontalDivider(color = ext.border.copy(alpha = 0.45f))

                        // 4 Clean Logical Groups with Rounded Vector Badges
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 8.dp)
                        ) {
                            // ── GROUP 1: Вкладки ──
                            MenuSectionHeader(title = "Вкладки")
                            ChromeMenuRow(
                                title = strings.newTabLabel,
                                testTag = "menu_new_tab",
                                badgeColor = Color(0xFF3B82F6),
                                onClick = onNewTab,
                                icon = { OretmIcons.Plus(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = strings.newIncognitoLabel,
                                testTag = "menu_incognito",
                                badgeColor = Color(0xFF475569),
                                onClick = onNewIncognitoTab,
                                icon = { OretmIcons.Incognito(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "Обновить страницу",
                                testTag = "menu_reload_page",
                                badgeColor = Color(0xFF0EA5E9),
                                onClick = {
                                    onReload()
                                    onDismiss()
                                },
                                icon = { OretmIcons.Refresh(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "Недавние вкладки",
                                testTag = "menu_recent_tabs",
                                badgeColor = Color(0xFF6366F1),
                                onClick = onOpenRecentTabs,
                                trailing = if (recentTabsCount > 0) {
                                    {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = recentTabsCount.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                } else null,
                                icon = { OretmMenuIcons.RecentTabs(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = if (activeTab.groupName != null) "Группа: ${activeTab.groupName}" else "Добавить в новую группу",
                                testTag = "menu_add_to_group",
                                badgeColor = Color(0xFF8B5CF6),
                                onClick = onAddToGroup,
                                trailing = activeTab.groupColorHex?.let { hex ->
                                    {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Color(hex))
                                        )
                                    }
                                },
                                icon = { OretmMenuIcons.TabGroup(size = 18.dp, tint = Color.White) }
                            )

                            MenuGroupDivider()

                            // ── GROUP 2: Библиотека и Проводник ──
                            MenuSectionHeader(title = "Библиотека и Проводник")
                            ChromeMenuRow(
                                title = "Библиотека",
                                testTag = "menu_unified_library",
                                badgeColor = Color(0xFF0EA5E9),
                                onClick = onOpenUnifiedLibrary,
                                icon = { OretmMenuIcons.LibraryBooks(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = strings.bookmarksLabel,
                                testTag = "menu_bookmarks",
                                badgeColor = Color(0xFFF59E0B),
                                onClick = onOpenBookmarks,
                                icon = { OretmMenuIcons.Star(size = 18.dp, filled = true, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = strings.historyLabel,
                                testTag = "menu_history",
                                badgeColor = Color(0xFF6366F1),
                                onClick = onOpenHistory,
                                icon = { OretmIcons.History(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = strings.downloadsLabel,
                                testTag = "menu_downloads",
                                badgeColor = Color(0xFF10B981),
                                onClick = onOpenDownloads,
                                icon = { OretmIcons.Download(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "Проводник ORETM",
                                testTag = "menu_file_explorer",
                                badgeColor = Color(0xFFF97316),
                                onClick = onOpenFileExplorer,
                                icon = { OretmMenuIcons.ExplorerFolder(size = 18.dp, tint = Color.White) }
                            )

                            MenuGroupDivider()

                            // ── GROUP 3: Инструменты ──
                            MenuSectionHeader(title = "Инструменты")
                            ChromeMenuRow(
                                title = "Всемирный ТВ",
                                testTag = "menu_world_tv",
                                badgeColor = Color(0xFF0284C7),
                                onClick = onOpenWorldTv,
                                icon = { OretmMenuIcons.TvIcon(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "Радио ФМ",
                                testTag = "menu_radio_fm",
                                badgeColor = Color(0xFFEC4899),
                                onClick = onOpenRadioFm,
                                icon = { OretmMenuIcons.RadioIcon(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "Курсы валют и крипты",
                                testTag = "menu_currency_converter",
                                badgeColor = Color(0xFF059669),
                                onClick = onOpenCurrencyConverter,
                                icon = { OretmMenuIcons.ExchangeIcon(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "ORETM VPN",
                                testTag = "menu_vpn",
                                badgeColor = Color(0xFF4F46E5),
                                onClick = onOpenVpn,
                                icon = { OretmMenuIcons.VpnShieldKey(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "Сканер безопасности",
                                testTag = "menu_scanner",
                                badgeColor = Color(0xFF16A34A),
                                onClick = onOpenScanner,
                                icon = { OretmMenuIcons.VirusScanIcon(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "Помощник ORETM",
                                testTag = "menu_assistant",
                                badgeColor = Color(0xFF7C3AED),
                                onClick = onOpenAssistant,
                                icon = { OretmMenuIcons.AssistantIcon(size = 18.dp, tint = Color.White) }
                            )

                            // Desktop Mode Checkbox Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(onClick = onToggleDesktopMode)
                                    .padding(start = 14.dp, end = 6.dp)
                                    .testTag("menu_desktop_mode"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MenuIconBadge(color = Color(0xFF475569)) {
                                    OretmMenuIcons.DesktopSite(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = strings.desktopModeLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Checkbox(
                                    checked = activeTab.isDesktopMode,
                                    onCheckedChange = { onToggleDesktopMode() }
                                )
                            }
                            ChromeMenuRow(
                                title = strings.readerModeLabel,
                                testTag = "menu_reader_mode",
                                badgeColor = Color(0xFF0D9488),
                                onClick = onOpenReaderMode,
                                icon = { OretmIcons.ReaderMode(size = 18.dp, tint = Color.White) }
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        onToggleZenMode()
                                        onDismiss()
                                    }
                                    .padding(start = 14.dp, end = 10.dp)
                                    .testTag("menu_zen_mode"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MenuIconBadge(color = Color(0xFF6366F1)) {
                                    OretmIcons.ReaderMode(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Режим фокусировки (Zen)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Скрыть верхнюю и нижнюю панели",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                OretmExpressiveSwitch(
                                    checked = zenModeEnabled,
                                    onCheckedChange = {
                                        onToggleZenMode()
                                        onDismiss()
                                    },
                                    activeColor = Color(0xFF6366F1)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        onToggleZoomLoupe()
                                        onDismiss()
                                    }
                                    .padding(start = 14.dp, end = 10.dp)
                                    .testTag("menu_zoom_loupe"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MenuIconBadge(color = Color(0xFF0EA5E9)) {
                                    OretmIcons.FindInPage(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Экранная лупа (Zoom Loupe)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Стеклянное увеличение 1.5x / 2x / 3x", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                                OretmExpressiveSwitch(
                                    checked = zoomLoupeEnabled,
                                    onCheckedChange = {
                                        onToggleZoomLoupe()
                                        onDismiss()
                                    },
                                    activeColor = Color(0xFF0EA5E9)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        onToggleEyeCare()
                                        onDismiss()
                                    }
                                    .padding(start = 14.dp, end = 10.dp)
                                    .testTag("menu_eye_care_filter"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MenuIconBadge(color = Color(0xFFF59E0B)) {
                                    OretmIcons.DarkMoon(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Фильтр для глаз (Ночной)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Тёплый оттенок экрана в 1 клик",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                OretmExpressiveSwitch(
                                    checked = eyeCareEnabled,
                                    onCheckedChange = {
                                        onToggleEyeCare()
                                        onDismiss()
                                    },
                                    activeColor = Color(0xFFF59E0B)
                                )
                            }
                            ChromeMenuRow(
                                title = strings.findInPageLabel,
                                testTag = "menu_find_in_page",
                                badgeColor = Color(0xFF2563EB),
                                onClick = onFindInPage,
                                icon = { OretmIcons.FindInPage(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = strings.translateLabel,
                                testTag = "menu_translate",
                                badgeColor = Color(0xFF0891B2),
                                onClick = onOpenTranslate,
                                icon = { OretmMenuIcons.TranslateIcon(size = 18.dp, tint = Color.White) }
                            )

                            // Inline Zoom Row (50% - 200%)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(start = 14.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MenuIconBadge(color = Color(0xFF475569)) {
                                    OretmIcons.TextScale(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = strings.zoomLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onZoomChange((textZoomPercent - 10).coerceAtLeast(50)) },
                                    enabled = textZoomPercent > 50,
                                    modifier = Modifier.testTag("menu_zoom_minus")
                                ) {
                                    Text(
                                        text = "−",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "$textZoomPercent%",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(
                                    onClick = { onZoomChange((textZoomPercent + 10).coerceAtMost(200)) },
                                    enabled = textZoomPercent < 200,
                                    modifier = Modifier.testTag("menu_zoom_plus")
                                ) {
                                    Text(
                                        text = "+",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            ChromeMenuRow(
                                title = "Установить и создать ярлык",
                                testTag = "menu_install_shortcut",
                                badgeColor = Color(0xFF0EA5E9),
                                onClick = onInstallShortcut,
                                icon = { OretmMenuIcons.ShortcutPin(size = 18.dp, tint = Color.White) }
                            )

                            MenuGroupDivider()

                            // ── GROUP 4: Режимы производительности ──
                            MenuSectionHeader(title = "Производительность")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onToggleTurboMode(!turboModeEnabled) }
                                    .padding(start = 14.dp, end = 10.dp)
                                    .testTag("menu_turbo_mode"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MenuIconBadge(color = Color(0xFF06B6D4)) {
                                    OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Скоростной режим (Turbo)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Сжатие и кэш страниц",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                OretmExpressiveSwitch(
                                    checked = turboModeEnabled,
                                    onCheckedChange = onToggleTurboMode,
                                    activeColor = Color(0xFF06B6D4)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onToggleOptimizedMode(!optimizedModeEnabled) }
                                    .padding(start = 14.dp, end = 10.dp)
                                    .testTag("menu_optimized_mode"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MenuIconBadge(color = Color(0xFF10B981)) {
                                    OretmMenuIcons.BatterySaver(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Оптимизированный режим",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Экономия заряда и ОЗУ",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                OretmExpressiveSwitch(
                                    checked = optimizedModeEnabled,
                                    onCheckedChange = onToggleOptimizedMode,
                                    activeColor = Color(0xFF10B981)
                                )
                            }

                            MenuGroupDivider()

                            // ── GROUP 5: Кастомизация и Настройки ──
                            MenuSectionHeader(title = "Кастомизация и Настройки")
                            ChromeMenuRow(
                                title = "Кастомизация и Темы",
                                testTag = "menu_customization",
                                badgeColor = Color(0xFF8B5CF6),
                                onClick = onOpenCustomization,
                                icon = { OretmIcons.BrushCustomize(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = strings.settingsTitle,
                                testTag = "menu_settings",
                                badgeColor = Color(0xFF2563EB),
                                onClick = onOpenSettings,
                                icon = { OretmIcons.Settings(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = strings.siteSettingsLabel,
                                testTag = "menu_site_settings",
                                badgeColor = Color(0xFF475569),
                                onClick = onOpenSiteSettings,
                                icon = { OretmMenuIcons.SiteSettings(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = "Удалить данные о работе...",
                                testTag = "menu_delete_data",
                                badgeColor = Color(0xFFEF4444),
                                onClick = onOpenDeleteData,
                                icon = { OretmIcons.ClearSweep(size = 18.dp, tint = Color.White) }
                            )
                            ChromeMenuRow(
                                title = strings.helpFeedbackLabel,
                                testTag = "menu_help_feedback",
                                badgeColor = Color(0xFF10B981),
                                onClick = onOpenHelpFeedback,
                                icon = { OretmMenuIcons.HelpCircle(size = 18.dp, tint = Color.White) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuSectionHeader(title: String) {
    val ext = LocalOretmColors.current
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = ext.accent.copy(alpha = 0.90f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun MenuIconBadge(
    color: Color,
    content: @Composable () -> Unit
) {
    com.example.ui.icons.OretmStyledIconTile(
        brandColor = color,
        baseSize = 35.dp
    ) { _, _ ->
        content()
    }
}

@Composable
private fun ChromeMenuRow(
    title: String,
    testTag: String,
    badgeColor: Color,
    onClick: () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    icon: @Composable () -> Unit
) {
    val ext = LocalOretmColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MenuIconBadge(color = badgeColor) {
            icon()
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun MenuGroupDivider() {
    val ext = LocalOretmColors.current
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        color = ext.border.copy(alpha = 0.40f)
    )
}
