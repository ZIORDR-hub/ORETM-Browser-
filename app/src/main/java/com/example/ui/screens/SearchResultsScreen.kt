package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.BrowserSettings
import com.example.data.model.DeepSearchSummary
import com.example.data.model.SearchEngine
import com.example.data.model.SearchFilterState
import com.example.data.model.SearchImageResult
import com.example.data.model.SearchLanguageFilter
import com.example.data.model.SearchPageState
import com.example.data.model.SearchTimeFilter
import com.example.data.model.SearchVerticalTab
import com.example.ui.components.OretmGlobalWallpaperBackdrop
import com.example.ui.components.iridescentShimmerBorder
import com.example.ui.components.oretmImageLongPress
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.icons.OretmRichIcons
import com.example.ui.icons.SearchTabIconKind
import com.example.ui.theme.LocalOretmColors

@Composable
fun SearchResultsScreen(
    searchState: SearchPageState,
    searchEngine: SearchEngine,
    searchHistory: List<String>,
    onSearch: (String) -> Unit,
    onSelectTab: (SearchVerticalTab) -> Unit,
    onUpdateFilters: (SearchFilterState) -> Unit,
    onOpenUrl: (String) -> Unit,
    onRemoveHistoryItem: (String) -> Unit,
    onClearHistory: () -> Unit,
    onAskOretmAi: (String) -> Unit = {},
    onToggleDeepSearch: () -> Unit = {},
    onImageLongPress: (String, String?) -> Unit = { _, _ -> },
    onSearchWithLens: (String) -> Unit = {},
    onShareLink: (String, String) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    settings: BrowserSettings = BrowserSettings(),
    isIncognito: Boolean = false
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    val focusManager = LocalFocusManager.current
    var draftQuery by remember(searchState.query) { mutableStateOf(searchState.query) }
    var isInputFocused by remember { mutableStateOf(false) }
    var showToolsPanel by remember { mutableStateOf(false) }
    var previewImage by remember { mutableStateOf<SearchImageResult?>(null) }

    LaunchedEffect(searchState.query) {
        if (!isInputFocused) {
            draftQuery = searchState.query
        }
    }

    val filteredHistory = remember(searchHistory, draftQuery) {
        val q = draftQuery.trim().lowercase()
        if (q.isEmpty()) searchHistory.take(8)
        else searchHistory.filter { it.lowercase().contains(q) && !it.equals(q, ignoreCase = true) }.take(6)
    }

    val hasActiveFilter = searchState.filters.language != SearchLanguageFilter.ALL ||
        searchState.filters.timeRange != SearchTimeFilter.ANY ||
        searchState.filters.exactMatch

    val displayedImages = remember(searchState.images, searchState.filters) {
        val filtered = com.example.data.network.SearchRepository.filterImagesLocally(
            searchState.images,
            searchState.filters
        )
        filtered.ifEmpty { searchState.images }
    }
    val desktopMaxWidth = com.example.ui.components.LocalDesktopMaxWidth.current
    val imageColumns = com.example.ui.components.LocalDesktopImageColumns.current
    val productColumns = if (imageColumns >= 4) 4 else 2
    val displayedImageRows = remember(displayedImages, imageColumns) {
        displayedImages.chunked(imageColumns)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("search_results_screen")
    ) {
        OretmGlobalWallpaperBackdrop(
            settings = settings,
            isIncognito = isIncognito,
            extraDimFactor = 1.25f
        )
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Search Input Bar
            Row(
                modifier = Modifier
                    .widthIn(max = desktopMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("search_results_back")
                ) {
                    OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = if (ext.isDark) 0.72f else 0.88f),
                    border = BorderStroke(
                        width = if (isInputFocused) 1.5.dp else 1.dp,
                        color = if (isInputFocused) MaterialTheme.colorScheme.primary else ext.glassBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OretmIcons.Search(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (draftQuery.isEmpty()) {
                                Text(
                                    text = "Поиск или адрес сайта...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BasicTextField(
                                value = draftQuery,
                                onValueChange = { draftQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        if (draftQuery.isNotBlank()) {
                                            onSearch(draftQuery.trim())
                                            focusManager.clearFocus()
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { isInputFocused = it.isFocused }
                                    .testTag("search_results_input")
                            )
                        }
                        if (draftQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { draftQuery = "" },
                                modifier = Modifier.testTag("search_results_clear_input")
                            ) {
                                OretmIcons.Close(size = 17.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(2.dp))
                IconButton(
                    onClick = {
                        onAskOretmAi(draftQuery.ifBlank { searchState.query })
                    },
                    modifier = Modifier.testTag("search_results_ask_oretm_ai")
                ) {
                    OretmMenuIcons.AiSparklesBadge(size = 20.dp, tint = Color(0xFF8B5CF6))
                }
                IconButton(
                    onClick = {
                        if (draftQuery.isNotBlank()) {
                            onSearch(draftQuery.trim())
                            focusManager.clearFocus()
                        }
                    },
                    modifier = Modifier.testTag("search_results_submit")
                ) {
                    OretmIcons.ArrowForward(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                }
            }

            // Google-style Horizontal Vertical Tabs + Tools ▾ Button
            if (searchState.query.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .widthIn(max = desktopMaxWidth)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp)
                        .testTag("search_vertical_tabs_row"),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SearchVerticalTab.entries.forEach { tab ->
                        val isSelected = searchState.activeTab == tab
                        val activeColor = Color(0xFF60A5FA)
                        val iconKind = when (tab) {
                            SearchVerticalTab.ALL -> SearchTabIconKind.ALL
                            SearchVerticalTab.IMAGES -> SearchTabIconKind.IMAGES
                            SearchVerticalTab.VIDEOS -> SearchTabIconKind.VIDEOS
                            SearchVerticalTab.SHOPPING -> SearchTabIconKind.SHOPPING
                            SearchVerticalTab.NEWS -> SearchTabIconKind.NEWS
                            SearchVerticalTab.BOOKS -> SearchTabIconKind.BOOKS
                            SearchVerticalTab.FINANCE -> SearchTabIconKind.FINANCE
                            SearchVerticalTab.WEB -> SearchTabIconKind.WEB
                        }
                        Column(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectTab(tab) }
                                .padding(horizontal = 10.dp)
                                .testTag("search_tab_${tab.name}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                OretmRichIcons.SearchTabIcon(
                                    kind = iconKind,
                                    tint = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    size = 15.dp
                                )
                                Text(
                                    text = tab.labelRu,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 32.dp else 0.dp)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (isSelected) activeColor else Color.Transparent)
                            )
                        }
                    }

                    // Глубокий поиск toggle chip
                    val deepActive = searchState.filters.deepSearch
                    val deepShape = RoundedCornerShape(14.dp)
                    Surface(
                        shape = deepShape,
                        color = if (deepActive) Color(0xFF4F46E5).copy(alpha = 0.24f) else Color.Transparent,
                        border = if (!deepActive) {
                            BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                        } else null,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(deepShape)
                            .iridescentShimmerBorder(
                                enabled = deepActive,
                                animated = deepActive,
                                shape = deepShape,
                                borderWidth = 1.3.dp,
                                alpha = 0.90f
                            )
                            .clickable(onClick = onToggleDeepSearch)
                            .testTag("search_deep_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            OretmMenuIcons.AiSparklesBadge(
                                size = 14.dp,
                                tint = if (deepActive) Color(0xFFA78BFA) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Глубокий поиск",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = if (deepActive) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (deepActive) Color(0xFFC4B5FD) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    // Инструменты ▾ dropdown toggle
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (showToolsPanel || hasActiveFilter) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        } else {
                            Color.Transparent
                        },
                        border = BorderStroke(
                            0.8.dp,
                            if (showToolsPanel || hasActiveFilter) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showToolsPanel = !showToolsPanel }
                            .testTag("search_tools_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Инструменты",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = if (showToolsPanel || hasActiveFilter) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (showToolsPanel || hasActiveFilter) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            OretmIcons.ChevronDown(
                                size = 12.dp,
                                tint = if (showToolsPanel || hasActiveFilter) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f))
            }

            // Collapsible Google-style Tools Filter Panel
            AnimatedVisibility(
                visible = showToolsPanel && searchState.query.isNotBlank(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("search_tools_panel"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    border = BorderStroke(1.dp, ext.glassBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Language row
                        Text(
                            text = "Язык результатов",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SearchLanguageFilter.entries.forEach { lang ->
                                FilterChip(
                                    selected = searchState.filters.language == lang,
                                    onClick = { onUpdateFilters(searchState.filters.copy(language = lang)) },
                                    label = { Text(lang.labelRu) },
                                    modifier = Modifier.testTag("search_filter_lang_${lang.name}")
                                )
                            }
                        }

                        // Time filter row
                        Text(
                            text = "Время публикации",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SearchTimeFilter.entries.forEach { tf ->
                                FilterChip(
                                    selected = searchState.filters.timeRange == tf,
                                    onClick = { onUpdateFilters(searchState.filters.copy(timeRange = tf)) },
                                    label = { Text(tf.labelRu) },
                                    modifier = Modifier.testTag("search_filter_time_${tf.name}")
                                )
                            }
                        }

                        // Exact match + result count stats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = searchState.filters.exactMatch,
                                onClick = {
                                    onUpdateFilters(searchState.filters.copy(exactMatch = !searchState.filters.exactMatch))
                                },
                                label = { Text("Точное соответствие") },
                                modifier = Modifier.testTag("search_filter_exact_match")
                            )
                            if (hasActiveFilter) {
                                TextButton(
                                    onClick = { onUpdateFilters(SearchFilterState()) },
                                    modifier = Modifier.testTag("search_filter_reset")
                                ) {
                                    Text("Сбросить", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        if (searchState.resultCountLabel.isNotBlank()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f))
                            Text(
                                text = "${searchState.resultCountLabel} (${searchState.elapsedSeconds})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Search History Dropdown Suggestions when focused
            AnimatedVisibility(visible = isInputFocused && filteredHistory.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .testTag("search_history_dropdown"),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    border = BorderStroke(1.dp, ext.glassBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "История поиска",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(
                                onClick = onClearHistory,
                                modifier = Modifier.testTag("search_history_clear_all")
                            ) {
                                Text("Очистить", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        filteredHistory.forEachIndexed { idx, historyItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        draftQuery = historyItem
                                        onSearch(historyItem)
                                        focusManager.clearFocus()
                                    }
                                    .padding(start = 14.dp, end = 4.dp)
                                    .testTag("search_history_item_$idx"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OretmIcons.History(
                                    size = 16.dp,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = historyItem,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onRemoveHistoryItem(historyItem) },
                                    modifier = Modifier.testTag("search_history_delete_$idx")
                                ) {
                                    OretmIcons.Close(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (idx < filteredHistory.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                )
                            }
                        }
                    }
                }
            }

            // Results Content per Selected Vertical Tab
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .testTag("search_results_lazy_column"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (searchState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 42.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Поиск по запросу «${searchState.query}»...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else if (searchState.query.isBlank()) {
                    if (searchHistory.isNotEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Недавние запросы",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    TextButton(onClick = onClearHistory) { Text("Очистить всё") }
                                }
                                searchHistory.forEach { queryText ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                draftQuery = queryText
                                                onSearch(queryText)
                                            },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.7.dp, ext.glassBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 14.dp, end = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OretmIcons.History(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = queryText,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(onClick = { onRemoveHistoryItem(queryText) }) {
                                                OretmIcons.Close(size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                OretmIcons.Search(size = 44.dp, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Встроенный поиск ORETM",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Все, Картинки, Видео, Покупки, Новости, Книги, Финансы и Веб-версия",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    when (searchState.activeTab) {
                        SearchVerticalTab.ALL -> {
                            // Engine Switch Strip inside All tab
                            item {
                                val enc = Uri.encode(searchState.query)
                                Row(
                                    modifier = Modifier
                                        .widthIn(max = 600.dp)
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val quickEngines = listOf(
                                        Triple(searchEngine.displayName, searchEngine.searchUrlTemplate.replace("%s", enc), Color(searchEngine.accentHex)),
                                        Triple("Google", "https://www.google.com/search?q=$enc", Color(0xFF4285F4)),
                                        Triple("Яндекс", "https://yandex.ru/search/?text=$enc", Color(0xFFFC3F1D)),
                                        Triple("Brave", "https://search.brave.com/search?q=$enc", Color(0xFFFB542B)),
                                        Triple("Bing", "https://www.bing.com/search?q=$enc", Color(0xFF008373)),
                                        Triple("DuckDuckGo", "https://duckduckgo.com/?q=$enc", Color(0xFFDE5833)),
                                        Triple("Википедия", "https://ru.wikipedia.org/wiki/Special:Search?search=$enc", Color(0xFF6366F1))
                                    ).distinctBy { it.first }
                                    quickEngines.forEach { (label, targetUrl, accent) ->
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = accent.copy(alpha = 0.14f),
                                            border = BorderStroke(0.8.dp, accent.copy(alpha = 0.38f)),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onOpenUrl(targetUrl) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(accent)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (!searchState.errorMessage.isNullOrBlank()) {
                                item {
                                    Surface(
                                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                                        border = BorderStroke(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = searchState.errorMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                            searchState.deepSummary?.let { deep ->
                                item(key = "deep_search_summary_card") {
                                    DeepSearchSummaryCard(
                                        summary = deep,
                                        onOpenSource = onOpenUrl
                                    )
                                }
                            }
                            searchState.instantAnswer?.let { answer ->
                                item {
                                    SearchInstantAnswerCard(
                                        answer = answer,
                                        onOpen = { onOpenUrl(answer.sourceUrl) }
                                    )
                                }
                            }
                            items(searchState.results, key = { it.url }) { item ->
                                SearchResultCard(item = item, onClick = { onOpenUrl(item.url) })
                            }
                        }
                        SearchVerticalTab.IMAGES -> {
                            // Deep Image Search control bar & multi-filter chips
                            item(key = "image_deep_controls", contentType = "image_controls") {
                                val f = searchState.filters
                                val deepImgOn = f.deepImageSearch || f.deepSearch
                                val deepShape = RoundedCornerShape(16.dp)
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 600.dp)
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = deepShape,
                                        color = if (deepImgOn) Color(0xFF4F46E5).copy(alpha = 0.22f) else ext.bgCard,
                                        border = if (!deepImgOn) BorderStroke(0.8.dp, ext.border.copy(alpha = 0.6f)) else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .iridescentShimmerBorder(
                                                enabled = deepImgOn,
                                                animated = deepImgOn,
                                                shape = deepShape,
                                                borderWidth = 1.25.dp,
                                                alpha = 0.90f
                                            )
                                            .clip(deepShape)
                                            .clickable {
                                                onUpdateFilters(f.copy(deepImageSearch = !f.deepImageSearch))
                                            }
                                            .testTag("image_deep_search_toggle")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                OretmMenuIcons.AiSparklesBadge(
                                                    size = 18.dp,
                                                    tint = if (deepImgOn) Color(0xFFA78BFA) else ext.accent
                                                )
                                                Column {
                                                    Text(
                                                        text = "Глубокий поиск изображений",
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = if (deepImgOn) Color(0xFFE0E7FF) else ext.textPrimary
                                                    )
                                                    Text(
                                                        text = if (deepImgOn) "30+ фото: Wikimedia + Openverse + Wikipedia" else "Включите для расширенной сетки из 3 источников",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ext.textSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (deepImgOn) Color(0xFF6366F1) else ext.bgElevated
                                            ) {
                                                Text(
                                                    text = if (deepImgOn) "ВКЛ • ${searchState.images.size}" else "ВЫКЛ",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (deepImgOn) Color.White else ext.textSecondary,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Size, Orientation, Type filter chip bar
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        com.example.data.model.ImageSizeFilter.entries.forEach { sf ->
                                            val active = f.imageSizeFilter == sf
                                            FilterChip(
                                                selected = active,
                                                onClick = { onUpdateFilters(f.copy(imageSizeFilter = sf)) },
                                                label = { Text(sf.labelRu, maxLines = 1) },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("img_filter_size_${sf.name}")
                                            )
                                        }
                                        com.example.data.model.ImageOrientationFilter.entries.drop(1).forEach { of ->
                                            val active = f.imageOrientationFilter == of
                                            FilterChip(
                                                selected = active,
                                                onClick = {
                                                    onUpdateFilters(
                                                        f.copy(
                                                            imageOrientationFilter = if (active) com.example.data.model.ImageOrientationFilter.ALL else of
                                                        )
                                                    )
                                                },
                                                label = { Text(of.labelRu, maxLines = 1) },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("img_filter_orient_${of.name}")
                                            )
                                        }
                                        com.example.data.model.ImageTypeFilter.entries.drop(1).forEach { tf ->
                                            val active = f.imageTypeFilter == tf
                                            FilterChip(
                                                selected = active,
                                                onClick = {
                                                    onUpdateFilters(
                                                        f.copy(
                                                            imageTypeFilter = if (active) com.example.data.model.ImageTypeFilter.ALL else tf
                                                        )
                                                    )
                                                },
                                                label = { Text(tf.labelRu, maxLines = 1) },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("img_filter_type_${tf.name}")
                                            )
                                        }
                                    }
                                }
                            }

                            if (displayedImages.isEmpty()) {
                                item(key = "image_empty", contentType = "image_empty") {
                                    val enc = Uri.encode(searchState.query)
                                    Surface(
                                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(vertical = 12.dp),
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.8.dp, ext.glassBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            OretmRichIcons.SearchTabIcon(SearchTabIconKind.IMAGES, MaterialTheme.colorScheme.primary, size = 34.dp)
                                            Text(
                                                text = "Реальные фото по запросу не найдены",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Попробуйте открыть поиск картинок напрямую:",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                TextButton(onClick = { onOpenUrl("https://www.google.com/search?tbm=isch&q=$enc") }) {
                                                    Text("Google Фото")
                                                }
                                                TextButton(onClick = { onOpenUrl("https://yandex.ru/images/search?text=$enc") }) {
                                                    Text("Яндекс Картинки")
                                                }
                                                TextButton(onClick = { onOpenUrl("https://commons.wikimedia.org/w/index.php?search=$enc") }) {
                                                    Text("Wikimedia")
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(
                                    items = displayedImageRows,
                                    key = { pair -> pair.joinToString("|") { it.imageUrl } },
                                    contentType = { "image_grid_row" }
                                ) { rowItems ->
                                    Row(
                                        modifier = Modifier.widthIn(max = desktopMaxWidth).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        rowItems.forEach { img ->
                                            SearchImageGridCard(
                                                item = img,
                                                onClick = { previewImage = img },
                                                onLongPress = {
                                                    onImageLongPress(
                                                        img.fullImageUrl.ifBlank { img.imageUrl },
                                                        img.sourceUrl.ifBlank { null }
                                                    )
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat((imageColumns - rowItems.size).coerceAtLeast(0)) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                        SearchVerticalTab.VIDEOS -> {
                            items(searchState.videos, key = { it.url }) { video ->
                                SearchVideoCard(item = video, onClick = { onOpenUrl(video.url) })
                            }
                        }
                        SearchVerticalTab.SHOPPING -> {
                            items(searchState.products.chunked(productColumns)) { pair ->
                                Row(
                                    modifier = Modifier.widthIn(max = desktopMaxWidth).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEach { prod ->
                                        SearchProductCard(
                                            item = prod,
                                            onClick = { onOpenUrl(prod.url) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                        SearchVerticalTab.NEWS -> {
                            if (searchState.newsResults.isEmpty()) {
                                item {
                                    val enc = Uri.encode(searchState.query)
                                    Surface(
                                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(vertical = 12.dp),
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.8.dp, ext.glassBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OretmRichIcons.SearchTabIcon(SearchTabIconKind.NEWS, MaterialTheme.colorScheme.primary, size = 32.dp)
                                            Text(
                                                text = "Свежих RSS-новостей по запросу нет",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            TextButton(onClick = { onOpenUrl("https://news.google.com/search?q=$enc&hl=ru") }) {
                                                Text("Открыть Google Новости")
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(searchState.newsResults, key = { "news_${it.url}" }) { item ->
                                    SearchResultCard(item = item, onClick = { onOpenUrl(item.url) })
                                }
                            }
                        }
                        SearchVerticalTab.BOOKS -> {
                            items(searchState.books, key = { it.url }) { book ->
                                SearchBookCard(item = book, onClick = { onOpenUrl(book.url) })
                            }
                        }
                        SearchVerticalTab.FINANCE -> {
                            items(searchState.financeQuotes, key = { it.symbol }) { quote ->
                                SearchFinanceQuoteCard(item = quote, onClick = { onOpenUrl(quote.url) })
                            }
                        }
                        SearchVerticalTab.WEB -> {
                            items(searchState.results, key = { "web_${it.url}" }) { item ->
                                SearchWebOnlyRow(item = item, onClick = { onOpenUrl(item.url) })
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
        }
    }

    // Full-screen High-Resolution Image Lightbox Viewer
    previewImage?.let { img ->
        Dialog(
            onDismissRequest = { previewImage = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF505070B))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .testTag("search_image_lightbox")
            ) {
                val lbContext = androidx.compose.ui.platform.LocalContext.current
                val lbChain = remember(img.imageUrl, img.fullImageUrl) {
                    buildSearchImageFallbackChain(
                        imageUrl = img.fullImageUrl.ifBlank { img.imageUrl },
                        fullImageUrl = img.imageUrl
                    )
                }
                var lbIdx by remember(img.imageUrl, img.fullImageUrl) { androidx.compose.runtime.mutableIntStateOf(0) }
                val lbUrl = lbChain.getOrNull(lbIdx) ?: img.fullImageUrl.ifBlank { img.imageUrl }
                val lbRequest = remember(lbUrl, lbContext) {
                    ImageRequest.Builder(lbContext)
                        .data(lbUrl)
                        .setHeader("User-Agent", ORETM_IMAGE_USER_AGENT)
                        .removeHeader("Referer")
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .crossfade(true)
                        .build()
                }
                SubcomposeAsyncImage(
                    model = lbRequest,
                    contentDescription = img.title,
                    contentScale = ContentScale.Fit,
                    onError = {
                        if (lbIdx < lbChain.lastIndex) {
                            lbIdx += 1
                        }
                    },
                    loading = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF60A5FA))
                        }
                    },
                    error = {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            if (lbIdx < lbChain.lastIndex) {
                                CircularProgressIndicator(color = Color(0xFF60A5FA))
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    OretmRichIcons.SearchTabIcon(SearchTabIconKind.IMAGES, Color(0xFF94A3B8), size = 48.dp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Не удалось загрузить оригинал", color = Color(0xFFCBD5E1))
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 68.dp, bottom = 156.dp, start = 8.dp, end = 8.dp)
                        .oretmImageLongPress(onLongPress = {
                            onImageLongPress(lbUrl, img.sourceUrl.ifBlank { null })
                        })
                )

                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { previewImage = null },
                        modifier = Modifier.testTag("lightbox_close_button")
                    ) {
                        OretmIcons.Close(size = 22.dp, tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
                        Text(
                            text = img.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${img.domain} • ${img.dimensions}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF334155),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val similarQuery = img.title
                                    .replace(Regex("[^a-zA-Zа-яА-Я0-9 ]"), " ")
                                    .trim()
                                    .split(Regex("\\s+"))
                                    .take(4)
                                    .joinToString(" ")
                                    .ifBlank { searchState.query }
                                previewImage = null
                                onUpdateFilters(searchState.filters.copy(deepImageSearch = true))
                                onSearch(similarQuery)
                            }
                            .testTag("lightbox_similar_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Похожие",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Bottom 2x2 Action Bar lifted safely above system navigation bar
                Surface(
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                    color = Color(0xDD0B1120),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            com.example.ui.components.FullscreenActionPill(
                                icon = androidx.compose.material.icons.Icons.Rounded.Download,
                                label = "Скачать фото",
                                containerColor = Color(0xFF10B981),
                                testTag = "lightbox_download_button",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val downloadUrl = img.fullImageUrl.ifBlank { img.imageUrl }
                                    runCatching {
                                        val fileName = android.webkit.URLUtil.guessFileName(downloadUrl, null, "image/jpeg")
                                        val req = android.app.DownloadManager.Request(Uri.parse(downloadUrl)).apply {
                                            setTitle(fileName)
                                            setDescription("ORETM Deep Image Search")
                                            setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                            setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, "ORETM/$fileName")
                                        }
                                        val dm = lbContext.getSystemService(android.content.Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
                                        dm.enqueue(req)
                                        android.widget.Toast.makeText(lbContext, "Скачивание: $fileName", android.widget.Toast.LENGTH_SHORT).show()
                                    }.onFailure {
                                        android.widget.Toast.makeText(lbContext, "Не удалось скачать файл", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                            com.example.ui.components.FullscreenActionPill(
                                icon = androidx.compose.material.icons.Icons.Rounded.CenterFocusStrong,
                                label = "Найти в Объективе",
                                containerColor = Color(0xFF6366F1),
                                testTag = "lightbox_lens_button",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val lensUrl = img.fullImageUrl.ifBlank { img.imageUrl }
                                    previewImage = null
                                    onSearchWithLens(lensUrl)
                                }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            com.example.ui.components.FullscreenActionPill(
                                icon = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.OpenInNew,
                                label = "Открыть источник",
                                containerColor = Color(0xFF2563EB),
                                testTag = "lightbox_open_source_button",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val target = img.sourceUrl.ifBlank { img.fullImageUrl }
                                    previewImage = null
                                    onOpenUrl(target)
                                }
                            )
                            com.example.ui.components.FullscreenActionPill(
                                icon = androidx.compose.material.icons.Icons.Rounded.Share,
                                label = "Поделиться",
                                containerColor = Color(0xFF334155),
                                testTag = "lightbox_share_button",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    val target = img.fullImageUrl.ifBlank { img.imageUrl }
                                    onShareLink(img.title.ifBlank { "ORETM Фото" }, target)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
