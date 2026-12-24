package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BrowserSettings
import com.example.data.model.BrowserTab
import com.example.data.model.TabAutoCloseOption
import com.example.data.model.TabGroupColor
import com.example.ui.components.OretmGlobalWallpaperBackdrop
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

private enum class TabManagerSection {
    REGULAR,
    GROUPS,
    INCOGNITO
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TabSwitcherScreen(
    tabs: List<BrowserTab>,
    activeTabId: String,
    tabAutoCloseOption: TabAutoCloseOption,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onTogglePinTab: (String) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onCreateGroupTab: (String, TabGroupColor) -> Unit,
    onBatchGroupTabs: (Set<String>, String, TabGroupColor) -> Unit,
    onBatchCloseTabs: (Set<String>) -> Unit,
    onCloseAllRegularTabs: () -> Unit,
    onCloseAllIncognito: () -> Unit,
    onCleanInactiveNow: () -> Unit,
    onOpenTabSettings: () -> Unit,
    onBack: () -> Unit,
    settings: BrowserSettings = BrowserSettings()
) {
    val activeTab = tabs.firstOrNull { it.id == activeTabId }
    var currentSection by remember {
        mutableStateOf(
            if (activeTab?.isIncognito == true) TabManagerSection.INCOGNITO else TabManagerSection.REGULAR
        )
    }
    var searchQuery by remember { mutableStateOf("") }
    var showTabMenu by remember { mutableStateOf(false) }
    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedTabIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showNewGroupDialog by remember { mutableStateOf(false) }
    var batchGroupTargetIds by remember { mutableStateOf<Set<String>?>(null) }

    BackHandler(enabled = true) {
        if (isSelectionMode) {
            isSelectionMode = false
            selectedTabIds = emptySet()
        } else {
            onBack()
        }
    }

    val ext = LocalOretmColors.current
    val regularTabs = remember(tabs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        tabs.filter { !it.isIncognito }
            .filter { q.isEmpty() || it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
            .sortedByDescending { it.isPinned }
    }
    val incognitoTabs = remember(tabs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        tabs.filter { it.isIncognito }
            .filter { q.isEmpty() || it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
            .sortedByDescending { it.isPinned }
    }
    val tabGroups = remember(tabs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        tabs.filter { it.groupId != null && it.groupName != null }
            .filter {
                q.isEmpty() ||
                    it.groupName.orEmpty().lowercase().contains(q) ||
                    it.title.lowercase().contains(q)
            }
            .groupBy { it.groupId!! }
    }

    val totalRegularCount = tabs.count { !it.isIncognito }
    val totalIncognitoCount = tabs.count { it.isIncognito }

    Box(modifier = Modifier.fillMaxSize()) {
        OretmGlobalWallpaperBackdrop(
            settings = settings,
            isIncognito = currentSection == TabManagerSection.INCOGNITO,
            extraDimFactor = 1.20f
        )
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
            // Chrome-Style Top Bar: [+ Новая]   [ [N] | Groups | Incognito ]   [⋮]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (isSelectionMode) {
                                isSelectionMode = false
                                selectedTabIds = emptySet()
                            } else {
                                onNewTab(currentSection == TabManagerSection.INCOGNITO)
                            }
                        },
                        modifier = Modifier.testTag("tabs_plus_button")
                    ) {
                        if (isSelectionMode) {
                            OretmIcons.Close(size = 21.dp, tint = MaterialTheme.colorScheme.onBackground)
                        } else {
                            OretmIcons.Plus(size = 23.dp, tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }

                // Central Chrome-style Icon Switcher [Tabs (N) | Groups | Incognito]
                if (isSelectionMode) {
                    Text(
                        text = "Выбрано: ${selectedTabIds.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, ext.glassBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Regular Tabs Count Square Icon
                            val regSelected = currentSection == TabManagerSection.REGULAR
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (regSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { currentSection = TabManagerSection.REGULAR }
                                    .testTag("tabs_switch_regular")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .border(
                                                width = 1.8.dp,
                                                color = if (regSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                shape = RoundedCornerShape(6.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (totalRegularCount > 99) "99" else totalRegularCount.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (regSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Tab Groups Grid Icon
                            val grpSelected = currentSection == TabManagerSection.GROUPS
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (grpSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { currentSection = TabManagerSection.GROUPS }
                                    .testTag("tabs_switch_groups")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OretmMenuIcons.TabGroupsGrid(
                                        size = 20.dp,
                                        tint = if (grpSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Incognito Icon
                            val incSelected = currentSection == TabManagerSection.INCOGNITO
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (incSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { currentSection = TabManagerSection.INCOGNITO }
                                    .testTag("tabs_switch_incognito")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OretmIcons.Incognito(
                                        size = 20.dp,
                                        tint = if (incSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (totalIncognitoCount > 0) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = totalIncognitoCount.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (incSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Menu (⋮) & Back
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(
                            onClick = { showTabMenu = true },
                            modifier = Modifier.testTag("tabs_overflow_menu_button")
                        ) {
                            OretmIcons.MenuDots(size = 21.dp, tint = MaterialTheme.colorScheme.onBackground)
                        }
                        DropdownMenu(
                            expanded = showTabMenu,
                            onDismissRequest = { showTabMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Новая вкладка") },
                                leadingIcon = { OretmIcons.Plus(size = 18.dp, tint = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showTabMenu = false
                                    onNewTab(false)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Новая вкладка инкогнито") },
                                leadingIcon = { OretmIcons.Incognito(size = 18.dp, tint = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showTabMenu = false
                                    onNewTab(true)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Новая групповая вкладка") },
                                leadingIcon = { OretmMenuIcons.TabGroup(size = 18.dp, tint = MaterialTheme.colorScheme.primary) },
                                onClick = {
                                    showTabMenu = false
                                    showNewGroupDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Выбрать вкладки") },
                                leadingIcon = { OretmMenuIcons.CheckSquare(size = 18.dp, checked = isSelectionMode, tint = MaterialTheme.colorScheme.primary) },
                                onClick = {
                                    showTabMenu = false
                                    isSelectionMode = !isSelectionMode
                                    selectedTabIds = emptySet()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Очистить неактивные") },
                                leadingIcon = { OretmIcons.ClearSweep(size = 18.dp, tint = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showTabMenu = false
                                    onCleanInactiveNow()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Закрыть все вкладки") },
                                leadingIcon = { OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    showTabMenu = false
                                    if (currentSection == TabManagerSection.INCOGNITO) onCloseAllIncognito()
                                    else onCloseAllRegularTabs()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Настройки вкладки") },
                                leadingIcon = { OretmIcons.Settings(size = 18.dp, tint = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showTabMenu = false
                                    onOpenTabSettings()
                                }
                            )
                        }
                    }
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("tabs_close_switcher_button")
                    ) {
                        OretmIcons.Close(size = 20.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // "Поиск по вкладкам" Search Bar directly below top bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(start = 16.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OretmIcons.Search(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Поиск по вкладкам",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tabs_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            OretmIcons.Close(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Auto-clean inactive status pill + 1-tap clean action
            if (currentSection == TabManagerSection.REGULAR && regularTabs.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Автоочистка: ${tabAutoCloseOption.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onCleanInactiveNow)
                            .testTag("clean_inactive_tabs_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OretmIcons.ClearSweep(size = 14.dp, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Очистить в 1 клик",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Main Content by Section
            when (currentSection) {
                TabManagerSection.GROUPS -> {
                    if (tabGroups.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(RoundedCornerShape(26.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OretmMenuIcons.TabGroupsGrid(size = 42.dp, tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    text = "Здесь хранятся группы вкладок",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Объединяйте вкладки по темам и цветам через меню ⋮ или создайте новую папку прямо сейчас.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Button(
                                    onClick = { showNewGroupDialog = true },
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.testTag("empty_create_group_button")
                                ) {
                                    OretmIcons.Plus(size = 18.dp, tint = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Создать группу")
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(tabGroups.entries.toList(), key = { it.key }) { (groupId, groupTabs) ->
                                val first = groupTabs.first()
                                val groupColor = Color(first.groupColorHex ?: 0xFF3B82F6)
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.5.dp, groupColor.copy(alpha = 0.6f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(groupColor)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = first.groupName.orEmpty(),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = groupColor.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = "${groupTabs.size}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = groupColor,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            TextButton(
                                                onClick = { onBatchCloseTabs(groupTabs.map { it.id }.toSet()) }
                                            ) {
                                                Text("Закрыть группу", color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        groupTabs.forEach { tab ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { onSelectTab(tab.id) }
                                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OretmIcons.QuickSiteGlyph(
                                                    url = tab.url,
                                                    title = tab.title,
                                                    tint = groupColor,
                                                    size = 18.dp
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = tab.title,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = tab.url.ifBlank { "Стартовая страница" },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                IconButton(onClick = { onCloseTab(tab.id) }) {
                                                    OretmIcons.Close(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val visibleTabs = if (currentSection == TabManagerSection.INCOGNITO) incognitoTabs else regularTabs
                    if (visibleTabs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (currentSection == TabManagerSection.INCOGNITO) {
                                    OretmIcons.Incognito(size = 54.dp, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Нет вкладок Инкогнито",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Откройте приватную вкладку — история и cookie не сохранятся.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    OretmIcons.BrandGlobeLogo(size = 64.dp)
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "Вкладки не найдены" else "Нет открытых вкладок",
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 165.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(visibleTabs, key = { it.id }) { tab ->
                                val isActive = tab.id == activeTabId
                                val isSelected = tab.id in selectedTabIds
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        if (!tab.isPinned && (value == SwipeToDismissBoxValue.StartToEnd ||
                                                value == SwipeToDismissBoxValue.EndToStart)
                                        ) {
                                            onCloseTab(tab.id)
                                            true
                                        } else false
                                    }
                                )

                                SwipeToDismissBox(
                                    state = dismissState,
                                    backgroundContent = {
                                        val bgColor by animateColorAsState(
                                            targetValue = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                                            label = "dismiss_bg"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(bgColor)
                                        )
                                    }
                                ) {
                                    TabPreviewCard(
                                        tab = tab,
                                        isActive = isActive,
                                        isSelectionMode = isSelectionMode,
                                        isSelected = isSelected,
                                        glassBorder = ext.glassBorder,
                                        shieldGreen = ext.shieldGreen,
                                        onSelect = {
                                            if (isSelectionMode) {
                                                selectedTabIds = if (isSelected) selectedTabIds - tab.id else selectedTabIds + tab.id
                                            } else {
                                                onSelectTab(tab.id)
                                            }
                                        },
                                        onTogglePin = { onTogglePinTab(tab.id) },
                                        onClose = { onCloseTab(tab.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar (Batch actions in Selection Mode OR New Tab buttons)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = if (ext.isDark) 0.72f else 0.88f),
                tonalElevation = 4.dp,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                AnimatedVisibility(visible = isSelectionMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (selectedTabIds.isNotEmpty()) {
                                    batchGroupTargetIds = selectedTabIds
                                }
                            },
                            enabled = selectedTabIds.isNotEmpty(),
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            OretmMenuIcons.TabGroup(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("В группу (${selectedTabIds.size})")
                        }
                        Button(
                            onClick = {
                                onBatchCloseTabs(selectedTabIds)
                                selectedTabIds = emptySet()
                                isSelectionMode = false
                            },
                            enabled = selectedTabIds.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.onError)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Удалить (${selectedTabIds.size})")
                        }
                    }
                }
                AnimatedVisibility(visible = !isSelectionMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onNewTab(false) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("new_regular_tab_button"),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            OretmIcons.Plus(size = 18.dp, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Новая вкладка")
                        }

                        FilledTonalButton(
                            onClick = { onNewTab(true) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("new_incognito_tab_button"),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            OretmIcons.Incognito(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Инкогнито")
                        }
                    }
                }
            }
        }
        }
    }

    if (showNewGroupDialog) {
        CreateGroupModal(
            title = "Новая групповая вкладка",
            onDismiss = { showNewGroupDialog = false },
            onConfirm = { name, color ->
                showNewGroupDialog = false
                onCreateGroupTab(name, color)
            }
        )
    }

    val groupTargets = batchGroupTargetIds
    if (groupTargets != null) {
        CreateGroupModal(
            title = "Объединить в группу (${groupTargets.size})",
            onDismiss = { batchGroupTargetIds = null },
            onConfirm = { name, color ->
                onBatchGroupTabs(groupTargets, name, color)
                batchGroupTargetIds = null
                selectedTabIds = emptySet()
                isSelectionMode = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateGroupModal(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: (String, TabGroupColor) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(TabGroupColor.BLUE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Название группы / папки") },
                    placeholder = { Text("Например: Работа, Учёба") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Цвет группы", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TabGroupColor.entries.forEach { color ->
                        val isSelected = selectedColor == color
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedColor = color },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(color.hex))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(groupName, selectedColor) }) { Text("Создать") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun TabPreviewCard(
    tab: BrowserTab,
    isActive: Boolean,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    glassBorder: Color,
    shieldGreen: Color,
    onSelect: () -> Unit,
    onTogglePin: () -> Unit,
    onClose: () -> Unit
) {
    val domain = remember(tab.url) {
        if (tab.isHome || tab.url.isBlank()) "Стартовая страница"
        else runCatching { Uri.parse(tab.url).host ?: tab.url }.getOrDefault(tab.url)
    }

    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        tab.groupColorHex != null -> Color(tab.groupColorHex)
        isActive -> MaterialTheme.colorScheme.primary
        else -> glassBorder
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onSelect)
            .testTag("tab_card_${tab.id}"),
        shape = RoundedCornerShape(20.dp),
        color = if (tab.isIncognito) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.74f)
        else MaterialTheme.colorScheme.surface.copy(alpha = if (LocalOretmColors.current.isDark) 0.68f else 0.84f),
        tonalElevation = if (isActive || isSelected) 6.dp else 2.dp,
        border = BorderStroke(
            width = if (isActive || isSelected || tab.isPinned) 2.dp else 1.dp,
            color = borderColor
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelectionMode) {
                    OretmMenuIcons.CheckSquare(
                        size = 18.dp,
                        checked = isSelected,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                } else if (tab.groupColorHex != null) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(tab.groupColorHex))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }

                if (tab.isIncognito) {
                    OretmIcons.Incognito(size = 15.dp, tint = MaterialTheme.colorScheme.primary)
                } else {
                    OretmIcons.QuickSiteGlyph(
                        url = tab.url,
                        title = tab.title,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 15.dp
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tab.title.ifBlank { domain },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Pin button
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("pin_tab_${tab.id}")
                ) {
                    OretmMenuIcons.Pin(
                        size = 15.dp,
                        filled = tab.isPinned,
                        tint = if (tab.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_tab_${tab.id}")
                ) {
                    OretmIcons.Close(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Card Body Preview
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = domain,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (tab.groupName != null && tab.groupColorHex != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(tab.groupColorHex).copy(alpha = 0.20f)
                        ) {
                            Text(
                                text = tab.groupName,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(tab.groupColorHex),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = if (tab.isHome) {
                        if (tab.isIncognito) "Приватная сессия без истории" else "Быстрые закладки и погода во Фрайберге"
                    } else {
                        tab.pageTextSnippet.ifBlank { tab.url }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (tab.isPinned) {
                        Text(
                            text = "Закреплена",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else if (tab.blockedCount > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OretmIcons.Shield(size = 13.dp, tint = shieldGreen, useGradient = false)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Блок: ${tab.blockedCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = shieldGreen
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    if (tab.isDesktopMode) {
                        Text(
                            text = "ПК",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
