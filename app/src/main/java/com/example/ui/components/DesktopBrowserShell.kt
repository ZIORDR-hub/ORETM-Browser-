package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookmarkEntity
import com.example.data.model.BrowserTab
import com.example.data.model.SearchEngine
import com.example.data.model.ShieldLevel
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

val DESKTOP_BREAKPOINT_DP = 1024.dp
val DESKTOP_MAX_CONTAINER_WIDTH = 1440.dp

val LocalIsDesktopLayout = staticCompositionLocalOf { false }
val LocalDesktopMaxWidth = staticCompositionLocalOf<Dp> { 600.dp }
val LocalDesktopImageColumns = staticCompositionLocalOf { 2 }
val LocalDesktopFeedColumns = staticCompositionLocalOf { 1 }

/**
 * Triggers [onRightClick] when a desktop mouse secondary (right) button press occurs.
 * Leaves normal left clicks, scrolling, and touch gestures untouched.
 */
fun Modifier.oretmRightClick(
    enabled: Boolean = true,
    onRightClick: () -> Unit
): Modifier = if (!enabled) this else this.pointerInput(onRightClick) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                event.changes.forEach { it.consume() }
                onRightClick()
            }
        }
    }
}

/**
 * Subtle cursor hover feedback for mouse / trackpad pointers on desktop, ChromeOS, and DeX.
 */
fun Modifier.oretmDesktopHoverBorder(
    shape: RoundedCornerShape,
    hoverColor: Color,
    defaultColor: Color = Color.Transparent,
    width: Dp = 1.dp
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val animated by animateColorAsState(
        targetValue = if (hovered) hoverColor else defaultColor,
        animationSpec = tween(140),
        label = "desktop_hover_border"
    )
    this
        .hoverable(source)
        .border(width, animated, shape)
}

/**
 * Horizontal Chrome / Arc / Edge style tab strip shown at the top of wide desktop viewports (>= 1024.dp).
 */
@Composable
fun DesktopTabBar(
    tabs: List<BrowserTab>,
    activeTabId: String,
    sidebarExpanded: Boolean,
    onToggleSidebar: () -> Unit,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: () -> Unit,
    onNewIncognitoTab: () -> Unit = {},
    onDuplicateTab: (BrowserTab) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    Surface(
        color = ext.barBackground.copy(alpha = 0.96f),
        border = BorderStroke(0.5.dp, ext.glassBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("desktop_tab_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Compact brand badge
            val brandHover = remember { MutableInteractionSource() }
            val brandHovered by brandHover.collectIsHoveredAsState()
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (brandHovered || sidebarExpanded) ext.accent.copy(alpha = 0.22f) else ext.accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, if (brandHovered) ext.accent.copy(alpha = 0.55f) else Color.Transparent),
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .hoverable(brandHover)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleSidebar)
                    .testTag("desktop_brand_sidebar_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    OretmIcons.BrandGlobeLogo(size = 18.dp)
                    Text(
                        text = "ORETM",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        color = if (sidebarExpanded) ext.accent else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }

            // Scrollable horizontal tab pills
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isActive = tab.id == activeTabId
                    val interaction = remember { MutableInteractionSource() }
                    val isHovered by interaction.collectIsHoveredAsState()
                    val bg by animateColorAsState(
                        targetValue = when {
                            isActive && tab.isIncognito -> Color(0xFF334155)
                            isActive -> MaterialTheme.colorScheme.surface
                            isHovered -> ext.bgElevated.copy(alpha = 0.85f)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(140),
                        label = "desktop_tab_bg_${tab.id}"
                    )
                    val borderCol = when {
                        isActive -> ext.accent.copy(alpha = 0.62f)
                        isHovered -> ext.glassBorder
                        else -> Color.Transparent
                    }

                    var showTabMenu by remember(tab.id) { mutableStateOf(false) }

                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(1.dp, borderCol),
                            tonalElevation = if (isActive) 3.dp else 0.dp,
                            modifier = Modifier
                                .widthIn(min = 136.dp, max = 230.dp)
                                .heightIn(min = 40.dp)
                                .hoverable(interaction)
                                .oretmRightClick { showTabMenu = true }
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectTab(tab.id) }
                                .testTag("desktop_tab_${tab.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 10.dp, end = 2.dp)
                            ) {
                                when {
                                    tab.isIncognito -> OretmIcons.Incognito(
                                        size = 15.dp,
                                        tint = if (isActive) Color(0xFF93C5FD) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    tab.isHome -> OretmIcons.Home(
                                        size = 15.dp,
                                        tint = if (isActive) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    else -> OretmMenuIcons.RegionGlobe(
                                        size = 15.dp,
                                        tint = if (isActive) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tab.title.ifBlank { if (tab.isHome) "Новая вкладка" else tab.url },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable { onCloseTab(tab.id) }
                                        .testTag("desktop_tab_close_${tab.id}")
                                ) {
                                    OretmIcons.Close(
                                        size = 13.dp,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        DropdownMenu(
                            expanded = showTabMenu,
                            onDismissRequest = { showTabMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Новая вкладка (Ctrl+T)") },
                                leadingIcon = { OretmIcons.Plus(size = 16.dp, tint = ext.accent) },
                                onClick = { showTabMenu = false; onNewTab() }
                            )
                            DropdownMenuItem(
                                text = { Text("Вкладка Инкогнито") },
                                leadingIcon = { OretmIcons.Incognito(size = 16.dp, tint = MaterialTheme.colorScheme.onSurface) },
                                onClick = { showTabMenu = false; onNewIncognitoTab() }
                            )
                            DropdownMenuItem(
                                text = { Text("Дублировать вкладку") },
                                leadingIcon = { OretmMenuIcons.TabGroup(size = 16.dp, tint = MaterialTheme.colorScheme.onSurface) },
                                onClick = { showTabMenu = false; onDuplicateTab(tab) }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Закрыть вкладку (Ctrl+W)") },
                                leadingIcon = { OretmIcons.Close(size = 16.dp, tint = Color(0xFFEF4444)) },
                                onClick = { showTabMenu = false; onCloseTab(tab.id) }
                            )
                        }
                    }
                }

                // New tab button (+)
                val plusInteraction = remember { MutableInteractionSource() }
                val plusHovered by plusInteraction.collectIsHoveredAsState()
                Surface(
                    shape = CircleShape,
                    color = if (plusHovered) ext.accent.copy(alpha = 0.18f) else Color.Transparent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .hoverable(plusInteraction)
                        .clip(CircleShape)
                        .clickable(onClick = onNewTab)
                        .testTag("desktop_new_tab_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        OretmIcons.Plus(
                            size = 18.dp,
                            tint = if (plusHovered) ext.accent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * Classic desktop Omnibox row (Back, Forward, Reload, Home, wide Search/URL bar, Lens, VPN/Shield, Sidebar)
 * paired with a clean horizontal Bookmarks Bar directly underneath.
 */
@Composable
fun DesktopOmniboxAndBookmarksBar(
    tab: BrowserTab,
    searchEngine: SearchEngine,
    shieldLevel: ShieldLevel,
    vpnActive: Boolean,
    bookmarks: List<BookmarkEntity>,
    sidebarExpanded: Boolean,
    focusSignal: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReload: () -> Unit,
    onHome: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenLens: () -> Unit,
    onOpenVpn: () -> Unit,
    onOpenSiteLock: () -> Unit,
    onToggleSidebar: () -> Unit,
    onOpenMenu: () -> Unit,
    onAddBookmark: () -> Unit,
    onOpenBookmark: (String) -> Unit,
    onRightClickBookmark: (BookmarkEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }
    var urlDraft by remember(tab.id, tab.url, tab.isHome) {
        mutableStateOf(if (tab.isHome) "" else tab.url)
    }

    LaunchedEffect(focusSignal) {
        if (focusSignal > 0) {
            runCatching { focusRequester.requestFocus() }
        }
    }
    LaunchedEffect(tab.url, isFocused) {
        if (!isFocused) {
            urlDraft = if (tab.isHome) "" else tab.url
        }
    }

    Surface(
        color = ext.barBackground.copy(alpha = 0.94f),
        border = BorderStroke(0.5.dp, ext.glassBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Main Omnibox row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    enabled = !tab.isHome && tab.canGoBack,
                    modifier = Modifier.testTag("desktop_nav_back")
                ) {
                    OretmIcons.ArrowBack(
                        size = 18.dp,
                        tint = if (!tab.isHome && tab.canGoBack) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                IconButton(
                    onClick = onForward,
                    enabled = !tab.isHome && tab.canGoForward,
                    modifier = Modifier.testTag("desktop_nav_forward")
                ) {
                    OretmIcons.ArrowForward(
                        size = 18.dp,
                        tint = if (!tab.isHome && tab.canGoForward) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                IconButton(
                    onClick = onReload,
                    modifier = Modifier.testTag("desktop_nav_reload")
                ) {
                    OretmIcons.Refresh(size = 18.dp, tint = MaterialTheme.colorScheme.onSurface)
                }
                IconButton(
                    onClick = onHome,
                    modifier = Modifier.testTag("desktop_nav_home")
                ) {
                    OretmIcons.Home(size = 18.dp, tint = if (tab.isHome) ext.accent else MaterialTheme.colorScheme.onSurface)
                }

                // Wide Desktop Omnibox
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isFocused) 1.5.dp else 1.dp,
                        color = if (isFocused) ext.accent else ext.glassBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 42.dp)
                        .padding(horizontal = 6.dp)
                        .testTag("desktop_omnibox")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onOpenSiteLock)
                                .padding(4.dp)
                        ) {
                            if (tab.isHome) {
                                OretmIcons.SearchEngineGlyph(engine = searchEngine, size = 18.dp)
                            } else if (tab.url.startsWith("https://", ignoreCase = true)) {
                                OretmIcons.Lock(size = 16.dp, tint = ext.shieldGreen)
                            } else {
                                OretmMenuIcons.RegionGlobe(size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (urlDraft.isEmpty()) {
                                Text(
                                    text = "Введите URL или поисковый запрос (Ctrl+L)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = urlDraft,
                                onValueChange = { urlDraft = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(ext.accent),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        if (urlDraft.isNotBlank()) {
                                            onNavigate(urlDraft)
                                            focusManager.clearFocus()
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                    .onFocusChanged { isFocused = it.isFocused }
                                    .testTag("desktop_omnibox_input")
                            )
                        }
                        if (urlDraft.isNotEmpty() && isFocused) {
                            IconButton(
                                onClick = { urlDraft = "" },
                                modifier = Modifier.testTag("desktop_omnibox_clear")
                            ) {
                                OretmIcons.Close(size = 14.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(
                            onClick = onOpenLens,
                            modifier = Modifier.testTag("desktop_omnibox_lens")
                        ) {
                            OretmMenuIcons.LensCamera(size = 18.dp, tint = ext.accent)
                        }
                    }
                }

                // VPN / Shield Status Pill
                val shieldOn = shieldLevel != ShieldLevel.OFF
                val badgeTint = when {
                    vpnActive -> Color(0xFF10B981)
                    shieldOn -> ext.accent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val vpnHover = remember { MutableInteractionSource() }
                val vpnHovered by vpnHover.collectIsHoveredAsState()
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeTint.copy(alpha = if (vpnHovered) 0.24f else 0.14f),
                    border = BorderStroke(1.dp, badgeTint.copy(alpha = if (vpnHovered) 0.78f else 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .hoverable(vpnHover)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenVpn)
                        .testTag("desktop_vpn_shield_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        OretmMenuIcons.VpnShieldKey(size = 16.dp, tint = badgeTint)
                        Text(
                            text = if (vpnActive) "VPN ВКЛ" else if (shieldOn) "Щит" else "Защита",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = badgeTint,
                            maxLines = 1
                        )
                    }
                }

                // Sidebar toggle
                IconButton(
                    onClick = onToggleSidebar,
                    modifier = Modifier.testTag("desktop_sidebar_toggle")
                ) {
                    OretmMenuIcons.SlidersFilterIcon(
                        size = 18.dp,
                        tint = if (sidebarExpanded) ext.accent else MaterialTheme.colorScheme.onSurface
                    )
                }

                // Quick Menu
                IconButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.testTag("desktop_menu_button")
                ) {
                    OretmIcons.MenuDots(size = 18.dp, tint = MaterialTheme.colorScheme.onSurface)
                }
            }

            // Loading progress hairline
            if (tab.isLoading) {
                LinearProgressIndicator(
                    progress = { tab.progress.coerceIn(0.06f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = ext.accent,
                    trackColor = Color.Transparent
                )
            }

            // Desktop Bookmarks Bar
            Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bookmarks.take(12).forEach { bm ->
                        val bmHover = remember { MutableInteractionSource() }
                        val hovered by bmHover.collectIsHoveredAsState()
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (hovered) ext.bgElevated else Color.Transparent,
                            modifier = Modifier
                                .heightIn(min = 32.dp)
                                .hoverable(bmHover)
                                .oretmRightClick { onRightClickBookmark(bm) }
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenBookmark(bm.url) }
                                .testTag("desktop_bookmark_${bm.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                OretmIcons.QuickSiteGlyph(
                                    url = bm.url,
                                    title = bm.title,
                                    tint = if (hovered) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    size = 14.dp
                                )
                                Text(
                                    text = bm.title.take(20),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                val addBmHover = remember { MutableInteractionSource() }
                val addBmHovered by addBmHover.collectIsHoveredAsState()
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (addBmHovered) ext.bgElevated else Color.Transparent,
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .hoverable(addBmHover)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onAddBookmark)
                        .testTag("desktop_bookmark_add")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        OretmIcons.Plus(size = 13.dp, tint = if (addBmHovered) ext.accent else ext.textSecondary)
                        Text(
                            text = "Добавить",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (addBmHovered) MaterialTheme.colorScheme.onSurface else ext.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Collapsible Arc / Edge-style left Sidebar for desktop tools (Radio, TV, Loupe, AI Assistant,
 * Eye-Care, Downloads, Settings) + keyboard shortcuts legend.
 */
@Composable
fun DesktopSidebarDrawer(
    visible: Boolean,
    zoomLoupeEnabled: Boolean,
    eyeCareEnabled: Boolean,
    vpnActive: Boolean,
    onOpenAssistant: () -> Unit,
    onOpenRadioFm: () -> Unit,
    onOpenWorldTv: () -> Unit,
    onToggleLoupe: () -> Unit,
    onToggleEyeCare: () -> Unit,
    onOpenVpn: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenFiles: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + expandHorizontally(tween(220)),
        exit = fadeOut(tween(150)) + shrinkHorizontally(tween(180)),
        modifier = modifier
    ) {
        Surface(
            color = ext.barBackground.copy(alpha = 0.96f),
            border = BorderStroke(0.5.dp, ext.glassBorder),
            modifier = Modifier
                .width(248.dp)
                .fillMaxHeight()
                .testTag("desktop_sidebar_drawer")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "ПАНЕЛЬ ИНСТРУМЕНТОВ",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = ext.textSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )

                DesktopSidebarItem("ИИ-помощник ORETM", false, "sidebar_assistant", onOpenAssistant) {
                    OretmMenuIcons.AssistantIcon(size = 18.dp, tint = Color(0xFF7C3AED))
                }
                DesktopSidebarItem("Радио ФМ", false, "sidebar_radio", onOpenRadioFm) {
                    OretmMenuIcons.RadioIcon(size = 18.dp, tint = Color(0xFFEC4899))
                }
                DesktopSidebarItem("Всемирный ТВ", false, "sidebar_tv", onOpenWorldTv) {
                    OretmMenuIcons.TvIcon(size = 18.dp, tint = Color(0xFF0EA5E9))
                }
                DesktopSidebarItem(
                    label = if (zoomLoupeEnabled) "Лупа: ВКЛ" else "Экранная Лупа",
                    active = zoomLoupeEnabled,
                    testTag = "sidebar_loupe",
                    onClick = onToggleLoupe
                ) {
                    OretmMenuIcons.ZoomLoupe(size = 18.dp, tint = Color(0xFF0EA5E9))
                }
                DesktopSidebarItem(
                    label = if (eyeCareEnabled) "Защита глаз: ВКЛ" else "Ночной фильтр",
                    active = eyeCareEnabled,
                    testTag = "sidebar_eyecare",
                    onClick = onToggleEyeCare
                ) {
                    OretmIcons.DarkMoon(size = 18.dp, tint = Color(0xFFF59E0B))
                }
                DesktopSidebarItem(
                    label = if (vpnActive) "ORETM VPN: ВКЛ" else "ORETM VPN",
                    active = vpnActive,
                    testTag = "sidebar_vpn",
                    onClick = onOpenVpn
                ) {
                    OretmMenuIcons.VpnShieldKey(size = 18.dp, tint = Color(0xFF10B981))
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = ext.border.copy(alpha = 0.45f)
                )

                Text(
                    text = "БИБЛИОТЕКА",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = ext.textSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )

                DesktopSidebarItem("Загрузки", false, "sidebar_downloads", onOpenDownloads) {
                    OretmIcons.Download(size = 18.dp, tint = Color(0xFF3B82F6))
                }
                DesktopSidebarItem("Закладки", false, "sidebar_bookmarks", onOpenBookmarks) {
                    OretmIcons.Bookmark(size = 18.dp, tint = Color(0xFFF59E0B))
                }
                DesktopSidebarItem("История", false, "sidebar_history", onOpenHistory) {
                    OretmIcons.History(size = 18.dp, tint = Color(0xFF14B8A6))
                }
                DesktopSidebarItem("Файлы", false, "sidebar_files", onOpenFiles) {
                    OretmMenuIcons.ExplorerFolder(size = 18.dp, tint = Color(0xFF6366F1))
                }
                DesktopSidebarItem("Настройки", false, "sidebar_settings", onOpenSettings) {
                    OretmIcons.Settings(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ext.bgElevated.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ext.border.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Горячие клавиши",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ShortcutHintRow("Ctrl + T", "Новая вкладка")
                        ShortcutHintRow("Ctrl + W", "Закрыть вкладку")
                        ShortcutHintRow("Ctrl + Tab", "Следующая")
                        ShortcutHintRow("Ctrl + L", "Адресная строка")
                        ShortcutHintRow("Ctrl + R", "Обновить")
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopSidebarItem(
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val ext = LocalOretmColors.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val bg by animateColorAsState(
        targetValue = when {
            active -> ext.accent.copy(alpha = 0.16f)
            hovered -> ext.bgElevated
            else -> Color.Transparent
        },
        animationSpec = tween(130),
        label = "sidebar_item_bg"
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .hoverable(interaction)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            icon()
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (active) ext.accent else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShortcutHintRow(keys: String, desc: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = desc,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = keys,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
