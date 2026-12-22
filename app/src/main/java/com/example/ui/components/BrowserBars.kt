package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AddressBarShapeStyle
import com.example.data.model.BrowserTab
import com.example.data.model.FindInPageState
import com.example.data.model.LocalAppStrings
import com.example.data.model.SearchEngine
import com.example.data.model.ShieldLevel
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.icons.OretmRichIcons
import com.example.ui.theme.LocalOretmColors

@Composable
fun BrowserAddressBar(
    tab: BrowserTab,
    searchEngine: SearchEngine,
    shieldLevel: ShieldLevel,
    voiceEnabled: Boolean,
    addressBarShape: AddressBarShapeStyle = AddressBarShapeStyle.PILL,
    focusSignal: Int = 0,
    searchHistory: List<String> = emptyList(),
    onRemoveSearchHistoryItem: (String) -> Unit = {},
    onClearSearchHistory: () -> Unit = {},
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onNavigate: (String) -> Unit,
    onReload: () -> Unit,
    onVoiceSearch: () -> Unit,
    onOpenLens: () -> Unit,
    onOpenQrOrCustomize: () -> Unit,
    onSwipeTab: (Int) -> Unit,
    onOpenTabs: () -> Unit = {},
    onOpenSiteLock: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    val strings = LocalAppStrings.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }
    var showEngineMenu by remember { mutableStateOf(false) }
    var textValue by remember(tab.id, tab.url, tab.isHome) {
        mutableStateOf(if (tab.isHome) "" else tab.url)
    }
    var accumulatedDrag by remember { mutableFloatStateOf(0f) }
    var accumulatedVerticalDrag by remember { mutableFloatStateOf(0f) }
    var reloadSpinCount by remember { mutableIntStateOf(0) }
    val reloadRotation by animateFloatAsState(
        targetValue = reloadSpinCount * 360f,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "addr_reload_spin"
    )

    val filteredHistory = remember(searchHistory, textValue) {
        val q = textValue.trim().lowercase()
        if (q.isEmpty()) searchHistory.take(5)
        else searchHistory.filter { it.lowercase().contains(q) && !it.equals(q, ignoreCase = true) }.take(5)
    }

    LaunchedEffect(focusSignal) {
        if (focusSignal > 0) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    LaunchedEffect(tab.url, isFocused) {
        if (!isFocused) {
            textValue = if (tab.isHome) "" else tab.url
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (tab.isLoading) tab.progress.coerceIn(0.08f, 1f) else 0f,
        animationSpec = spring(),
        label = "load_progress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        AnimatedVisibility(visible = isFocused && filteredHistory.isNotEmpty() && !tab.isIncognito) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("address_bar_history_dropdown"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 8.dp, top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "История поиска",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Очистить",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onClearSearchHistory() }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("address_history_clear_all")
                        )
                    }
                    filteredHistory.forEachIndexed { idx, queryItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable {
                                    textValue = queryItem
                                    onNavigate(queryItem)
                                    focusManager.clearFocus()
                                }
                                .padding(start = 14.dp, end = 4.dp)
                                .testTag("address_history_item_$idx"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OretmIcons.History(
                                size = 15.dp,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = queryItem,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onRemoveSearchHistoryItem(queryItem) },
                                modifier = Modifier.testTag("address_history_delete_$idx")
                            ) {
                                OretmIcons.Close(size = 14.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .pointerInput(tab.id) {
                    detectHorizontalDragGestures(
                        onDragStart = { accumulatedDrag = 0f },
                        onHorizontalDrag = { _, dragAmount -> accumulatedDrag += dragAmount },
                        onDragEnd = {
                            if (accumulatedDrag > 90f) onSwipeTab(-1)
                            else if (accumulatedDrag < -90f) onSwipeTab(1)
                            accumulatedDrag = 0f
                        }
                    )
                }
                .pointerInput(tab.id, isFocused) {
                    if (!isFocused) {
                        detectVerticalDragGestures(
                            onDragStart = { accumulatedVerticalDrag = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                if (dragAmount > 0f) accumulatedVerticalDrag += dragAmount
                            },
                            onDragEnd = {
                                if (accumulatedVerticalDrag > 72f) onOpenTabs()
                                accumulatedVerticalDrag = 0f
                            }
                        )
                    }
                },
            shape = if (addressBarShape == AddressBarShapeStyle.PILL) {
                RoundedCornerShape(26.dp)
            } else {
                RoundedCornerShape(12.dp)
            },
            color = if (ext.isGlass) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            border = BorderStroke(
                width = 1.dp,
                color = if (isFocused) MaterialTheme.colorScheme.primary else ext.glassBorder
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, top = 3.dp, end = 6.dp, bottom = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1-Click Lock Security Sheet (on webpages) or Search Engine Switcher (on Home / focused)
                Box {
                    if (!tab.isHome && !isFocused) {
                        IconButton(
                            onClick = onOpenSiteLock,
                            modifier = Modifier.testTag("address_bar_lock_button")
                        ) {
                            OretmIcons.Lock(
                                size = 18.dp,
                                isSecure = tab.url.startsWith("https://"),
                                tint = if (tab.url.startsWith("https://")) ext.shieldGreen
                                else Color(0xFFF59E0B)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { showEngineMenu = true }
                                .padding(horizontal = 8.dp)
                                .testTag("search_engine_picker_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (tab.isIncognito && tab.isHome) {
                                OretmIcons.Incognito(size = 19.dp, tint = MaterialTheme.colorScheme.primary)
                            } else {
                                OretmIcons.SearchEngineGlyph(engine = searchEngine, size = 19.dp)
                            }
                            Spacer(modifier = Modifier.width(3.dp))
                            OretmIcons.ChevronDown(size = 12.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    DropdownMenu(
                        expanded = showEngineMenu,
                        onDismissRequest = { showEngineMenu = false }
                    ) {
                        SearchEngine.entries.forEach { engine ->
                            val isSelected = engine == searchEngine
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OretmIcons.SearchEngineGlyph(engine = engine, size = 18.dp)
                                        Text(
                                            text = engine.displayName,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                },
                                onClick = {
                                    onSelectSearchEngine(engine)
                                    showEngineMenu = false
                                },
                                modifier = Modifier.testTag("dropdown_engine_${engine.name}")
                            )
                        }
                    }
                }

                // URL / Search input
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (textValue.isEmpty() && !isFocused) {
                        Text(
                            text = if (tab.isIncognito) "${strings.incognitoTitle} • ${searchEngine.displayName}"
                            else String.format(strings.searchPlaceholderBar, searchEngine.displayName),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Go
                        ),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                onNavigate(textValue)
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("address_bar_input")
                            .onFocusChanged { focusState ->
                                isFocused = focusState.isFocused
                            }
                    )
                }

                // ORETM Shield badge when blocking on webpage
                if (!tab.isHome && shieldLevel != ShieldLevel.OFF && tab.blockedCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ext.shieldGreen.copy(alpha = 0.16f))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OretmIcons.Shield(size = 14.dp, tint = ext.shieldGreen, useGradient = false)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = tab.blockedCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.shieldGreen
                        )
                    }
                }

                // Quiet, aesthetic Clear / Stop / Spinning Reload arrow inside the address bar
                if (isFocused && textValue.isNotEmpty()) {
                    IconButton(
                        onClick = { textValue = "" },
                        modifier = Modifier.testTag("address_clear_button")
                    ) {
                        OretmIcons.Close(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else if (!tab.isHome) {
                    IconButton(
                        onClick = {
                            reloadSpinCount += 1
                            onReload()
                        },
                        modifier = Modifier.testTag("reload_page_button")
                    ) {
                        OretmIcons.Refresh(
                            size = 18.dp,
                            tint = if (tab.isLoading) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.graphicsLayer { rotationZ = reloadRotation }
                        )
                    }
                }

                // Voice Search Microphone button
                if (voiceEnabled) {
                    IconButton(
                        onClick = onVoiceSearch,
                        modifier = Modifier.testTag("voice_search_button")
                    ) {
                        OretmIcons.Mic(size = 21.dp, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                // ORETM Lens (Google Lens style volumetric multi-color) button
                IconButton(
                    onClick = onOpenLens,
                    modifier = Modifier.testTag("address_lens_button")
                ) {
                    OretmMenuIcons.LensCamera(size = 21.dp, tint = MaterialTheme.colorScheme.primary)
                }

                // QR code on active site OR Customization brush on Start Page
                IconButton(
                    onClick = onOpenQrOrCustomize,
                    modifier = Modifier.testTag("address_trailing_action")
                ) {
                    if (tab.isHome) {
                        OretmIcons.BrushCustomize(size = 19.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        OretmIcons.QrCode(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        AnimatedVisibility(visible = tab.isLoading) {
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent
            )
        }
    }
}

@Composable
fun FindInPageBar(
    state: FindInPageState,
    onQueryChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OretmIcons.FindInPage(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                val findStrings = LocalAppStrings.current
                if (state.query.isEmpty()) {
                    Text(
                        text = "${findStrings.findInPageLabel}...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("find_in_page_input")
                )
            }
            if (state.query.isNotEmpty()) {
                Text(
                    text = "${state.activeMatch}/${state.totalMatches}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
            IconButton(onClick = onPrev, enabled = state.totalMatches > 0) {
                OretmIcons.ArrowBack(size = 17.dp, tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = onNext, enabled = state.totalMatches > 0) {
                OretmIcons.ArrowForward(size = 17.dp, tint = MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = onClose, modifier = Modifier.testTag("find_in_page_close")) {
                OretmIcons.Close(size = 17.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun BrowserBottomNavBar(
    isHomeActive: Boolean,
    tabCount: Int,
    isIncognito: Boolean,
    onHome: () -> Unit,
    onOpenTabs: () -> Unit,
    onCenterAiAction: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenMenu: () -> Unit,
    onShowQuickActions: () -> Unit = onOpenTools,
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    val activeAccent = ext.accent
    var verticalDragAccum by remember { mutableFloatStateOf(0f) }

    val homeGlowAlpha by animateFloatAsState(
        targetValue = if (isHomeActive) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "home_active_glow"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { verticalDragAccum = 0f },
                    onVerticalDrag = { _, dragAmount -> verticalDragAccum += dragAmount },
                    onDragEnd = {
                        if (verticalDragAccum < -42f) {
                            onShowQuickActions()
                        }
                        verticalDragAccum = 0f
                    }
                )
            }
            .testTag("browser_bottom_nav_bar"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Subtle swipe-up gesture pill indicator
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .width(30.dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(ext.textSecondary.copy(alpha = 0.28f))
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Home with smooth animated active glow pill
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .combinedClickable(
                            onClick = onHome,
                            onLongClick = onShowQuickActions
                        )
                        .testTag("nav_home_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (homeGlowAlpha > 0.02f) {
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 34.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(activeAccent.copy(alpha = 0.18f * homeGlowAlpha))
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        OretmRichIcons.LayeredHome(
                            active = isHomeActive,
                            size = 25.dp
                        )
                        if (homeGlowAlpha > 0.02f) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .width((16f * homeGlowAlpha).dp)
                                    .height(2.5.dp)
                                    .clip(CircleShape)
                                    .background(activeAccent.copy(alpha = homeGlowAlpha))
                            )
                        }
                    }
                }

                // 2. Tab Counter [N] with long-press quick actions
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = onOpenTabs,
                            onLongClick = onShowQuickActions
                        )
                        .testTag("nav_tabs_button"),
                    contentAlignment = Alignment.Center
                ) {
                    val iconCfg = com.example.ui.icons.LocalOretmIconConfig.current
                    val tabBadgePrimary = if (isIncognito) activeAccent else if (iconCfg.palette.isMulticolor) activeAccent else Color(iconCfg.palette.primaryHex)
                    com.example.ui.icons.OretmStyledIconTile(
                        brandColor = tabBadgePrimary,
                        baseSize = 29.dp
                    ) { glyphTint, _ ->
                        Text(
                            text = if (tabCount > 99) "99" else tabCount.toString(),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = glyphTint
                        )
                    }
                }

                // 3. Elevated Volumetric Center Button (ORETM / AI)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val iconCfg = com.example.ui.icons.LocalOretmIconConfig.current
                    val starPrimary = if (iconCfg.palette.isMulticolor) activeAccent else Color(iconCfg.palette.primaryHex)
                    val starSecondary = if (iconCfg.palette.isMulticolor) MaterialTheme.colorScheme.secondary else Color(iconCfg.palette.secondaryHex)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .combinedClickable(
                                onClick = onCenterAiAction,
                                onLongClick = onShowQuickActions
                            )
                            .testTag("nav_ai_center_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        com.example.ui.icons.OretmStyledIconTile(
                            brandColor = starPrimary,
                            brandSecondary = starSecondary,
                            baseSize = 44.dp
                        ) { glyphTint, _ ->
                            OretmMenuIcons.AiSparklesBadge(size = 21.dp, tint = glyphTint)
                        }
                    }
                }

                // 4. Tools / Mini-Games (volumetric gamepad icon)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = onOpenTools,
                            onLongClick = onShowQuickActions
                        )
                        .testTag("nav_tools_button"),
                    contentAlignment = Alignment.Center
                ) {
                    OretmRichIcons.LayeredGamepad(
                        active = false,
                        size = 27.dp
                    )
                }

                // 5. Profile / Quick Menu (layered profile icon)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = onOpenMenu,
                            onLongClick = onShowQuickActions
                        )
                        .testTag("nav_menu_button"),
                    contentAlignment = Alignment.Center
                ) {
                    OretmRichIcons.LayeredProfile(
                        active = false,
                        size = 26.dp
                    )
                }
            }
        }
    }
}
