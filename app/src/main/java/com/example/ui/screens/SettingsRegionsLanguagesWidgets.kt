package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguageOption
import com.example.data.model.BrowserSettings
import com.example.data.model.LocalAppStrings
import com.example.data.model.LocalizationCatalog
import com.example.data.model.RegionContinent
import com.example.data.model.RegionOption
import com.example.data.model.SystemWidgetType
import com.example.data.model.WidgetSlotConfig
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun Languages75SubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onLanguageCodeChange: (String) -> Unit,
    onTranslateTargetChange: (AppLanguageOption) -> Unit,
    onAutoOfferTranslateChange: (Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    var query by remember { mutableStateOf("") }
    var showTranslatorSheet by remember { mutableStateOf(false) }

    val filteredLanguages = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) LocalizationCatalog.languages
        else LocalizationCatalog.languages.filter {
            it.nameRu.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.code.lowercase().contains(q) ||
                it.badgeCode.lowercase().contains(q)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF000000)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(
                title = "${LocalAppStrings.current.languageLabel} (${LocalizationCatalog.languages.size})",
                onBack = onBack
            )

            // Search bar
            Surface(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF14161B),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(start = 14.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OretmIcons.Search(size = 18.dp, tint = Color(0xFF8E95A3))
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Поиск среди ${LocalizationCatalog.languages.size} языков (RU, EN, DE, TR...)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF8E95A3),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("language_search_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            OretmIcons.Close(size = 18.dp, tint = Color(0xFF8E95A3))
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("languages_lazy_column"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    DarkSettingsGroupCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .clickable { onAutoOfferTranslateChange(!settings.autoOfferTranslate) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsCircleIconBadge(badgeColor = Color(0xFF8B5CF6)) {
                                OretmMenuIcons.TranslateIcon(size = 18.dp, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Предлагать перевод страниц",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White
                                )
                                Text(
                                    text = "Язык перевода: ${settings.translateTargetLang.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF8E95A3)
                                )
                            }
                            Switch(
                                checked = settings.autoOfferTranslate,
                                onCheckedChange = onAutoOfferTranslateChange
                            )
                        }
                        DarkSettingsRow(
                            title = "Язык встроенного переводчика",
                            badgeColor = Color(0xFF3B82F6),
                            badgeIcon = { OretmMenuIcons.RegionGlobe(size = 18.dp, tint = Color.White) },
                            valueText = settings.translateTargetLang.displayName,
                            showDivider = false,
                            testTag = "translator_target_row",
                            onClick = { showTranslatorSheet = true }
                        )
                    }
                }

                item {
                    ChromeGroupHeader("Язык интерфейса (${filteredLanguages.size})")
                }

                itemsIndexed(filteredLanguages, key = { _, item -> item.code }) { idx, entry ->
                    val isSelected = settings.appLanguageCode.equals(entry.code, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onLanguageCodeChange(entry.code) }
                            .testTag("lang_item_${entry.code}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) Color(0xFF201C36) else Color(0xFF14161B),
                        border = BorderStroke(
                            width = if (isSelected) 1.25.dp else 0.5.dp,
                            color = if (isSelected) Color(0xFF9D8CFF) else ext.glassBorder.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color(0xFF8B5CF6) else Color(0xFF252A34)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = entry.badgeCode,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.nameRu,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${entry.nativeName} • ${entry.code.uppercase()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF8E95A3),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                OretmMenuIcons.CheckCircle(size = 22.dp, tint = Color(0xFF9D8CFF))
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }

    if (showTranslatorSheet) {
        AlertDialog(
            onDismissRequest = { showTranslatorSheet = false },
            title = { Text("Язык перевода") },
            text = {
                Column {
                    AppLanguageOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onTranslateTargetChange(option)
                                    showTranslatorSheet = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.translateTargetLang == option,
                                onClick = {
                                    onTranslateTargetChange(option)
                                    showTranslatorSheet = false
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(option.displayName)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTranslatorSheet = false }) { Text("Закрыть") }
            }
        )
    }
}

@Composable
fun RegionsPickerSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onRegionSelected: (RegionOption) -> Unit
) {
    BackHandler(onBack = onBack)
    var query by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val groupedRegions = remember(query) {
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) RegionOption.entries
        else RegionOption.entries.filter {
            it.countryName.lowercase().contains(q) ||
                it.cityName.lowercase().contains(q) ||
                it.currencyCode.lowercase().contains(q) ||
                it.continent.displayName.lowercase().contains(q) ||
                (it.customSubtitle?.lowercase()?.contains(q) == true)
        }
        RegionContinent.entries.mapNotNull { continent ->
            val items = filtered.filter { it.continent == continent }
            if (items.isEmpty()) null else continent to items
        }
    }

    val continentHeaderIndices = remember(groupedRegions) {
        buildMap<RegionContinent, Int> {
            var cursor = 0
            groupedRegions.forEach { (continent, items) ->
                put(continent, cursor)
                cursor += 1 + items.size
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF000000)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(title = "Регион и Город погоды", onBack = onBack)

            Surface(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF14161B),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(start = 14.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OretmIcons.Search(size = 18.dp, tint = Color(0xFF8E95A3))
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Поиск страны, города, континента или валюты",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF8E95A3),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("region_search_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            OretmIcons.Close(size = 18.dp, tint = Color(0xFF8E95A3))
                        }
                    }
                }
            }

            if (query.isEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(RegionContinent.entries, key = { _, c -> c.name }) { _, continent ->
                        val shortLabel = when (continent) {
                            RegionContinent.NORTH_AMERICA -> "Сев. Америка"
                            else -> continent.displayName
                        }
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    val target = continentHeaderIndices[continent] ?: 0
                                    coroutineScope.launch { listState.animateScrollToItem(target) }
                                }
                                .testTag("region_continent_chip_${continent.name}"),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF14161B),
                            border = BorderStroke(0.75.dp, Color(continent.accentHex).copy(alpha = 0.42f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(continent.accentHex))
                                )
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("regions_lazy_column"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (groupedRegions.isEmpty()) {
                    item(key = "regions_empty") {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(top = 20.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF14161B),
                            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.08f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Ничего не найдено",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Попробуйте ввести другую страну, город или код валюты",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF8E95A3)
                                )
                            }
                        }
                    }
                } else {
                    groupedRegions.forEach { (continent, items) ->
                        item(key = "header_${continent.name}") {
                            Row(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 2.dp, start = 4.dp, end = 4.dp)
                                    .testTag("region_section_${continent.name}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(continent.accentHex))
                                    )
                                    Text(
                                        text = continent.displayName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(continent.accentHex).copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = items.size.toString(),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(continent.accentHex),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        itemsIndexed(items, key = { _, r -> r.name }) { _, region ->
                            val selected = settings.region == region
                            val unit = if (region.useFahrenheit) "°F" else "°C"
                            val subtitleExtra = region.customSubtitle
                                ?: region.localSearchHints.take(2).joinToString(", ")
                            val borderColor = when {
                                selected -> Color(0xFF38BDF8)
                                region.isEasterEgg -> Color(0xFFEF4444).copy(alpha = 0.45f)
                                else -> Color.White.copy(alpha = 0.06f)
                            }
                            val cardColor = when {
                                selected -> Color(0xFF1A2538)
                                region.isEasterEgg -> Color(0xFF201014)
                                else -> Color(0xFF14161B)
                            }
                            Surface(
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onRegionSelected(region) }
                                    .testTag("region_item_${region.name}"),
                                shape = RoundedCornerShape(20.dp),
                                color = cardColor,
                                border = BorderStroke(
                                    width = if (selected || region.isEasterEgg) 1.25.dp else 0.5.dp,
                                    color = borderColor
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (region.isEasterEgg) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFEF4444).copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            OretmMenuIcons.WarningTriangle(size = 18.dp, tint = Color(0xFFFFD600))
                                        }
                                    } else {
                                        SettingsCircleIconBadge(
                                            badgeColor = if (selected) Color(0xFF0EA5E9) else Color(0xFF252A34)
                                        ) {
                                            OretmMenuIcons.RegionGlobe(size = 18.dp, tint = Color.White)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = region.formattedLabel,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                            color = if (region.isEasterEgg) Color(0xFFFFE4E6) else Color.White
                                        )
                                        Text(
                                            text = "Погода: $unit • Валюта: ${region.currencyCode} • $subtitleExtra",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (region.isEasterEgg) Color(0xFFFCA5A5) else Color(0xFF8E95A3),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (region.isEasterEgg) {
                                        OretmMenuIcons.DprkFlagBadge(width = 28.dp, height = 19.dp)
                                    } else if (selected) {
                                        OretmMenuIcons.CheckCircle(size = 22.dp, tint = Color(0xFF38BDF8))
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetsManagerSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onHomeEnabledChange: (Boolean) -> Unit,
    onCustomUrlChange: (String) -> Unit,
    onToggleWidgetSlot: (String, Boolean) -> Unit,
    onMoveWidgetSlot: (String, Int) -> Unit,
    onAddCustomWidget: (String, String, Long) -> Unit,
    onDeleteCustomWidget: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val slots = remember(settings.widgetSlotsJson, settings.showWeatherWidget) {
        settings.resolvedWidgetSlots()
    }
    var draftHomeUrl by remember(settings.customHomeUrl) { mutableStateOf(settings.customHomeUrl) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF000000)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(
                title = "Свои виджеты ORETM",
                onBack = onBack,
                trailingAction = {
                    IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.testTag("add_custom_widget_top_button")
                    ) {
                        OretmIcons.Plus(size = 22.dp, tint = Color(0xFF9D8CFF))
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    DarkSettingsGroupCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable { onHomeEnabledChange(!settings.homePageEnabled) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsCircleIconBadge(badgeColor = Color(0xFF3B82F6)) {
                                OretmIcons.Home(size = 18.dp, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Стартовая страница ORETM", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = if (settings.homePageEnabled) "ВКЛ — виджеты и быстрые закладки" else "Открывать свой URL",
                                    color = Color(0xFF8E95A3),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(checked = settings.homePageEnabled, onCheckedChange = onHomeEnabledChange)
                        }
                        if (!settings.homePageEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = draftHomeUrl,
                                    onValueChange = { draftHomeUrl = it },
                                    label = { Text("Свой URL домашней страницы") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(onClick = { onCustomUrlChange(draftHomeUrl) }) {
                                    Text("ОК")
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("create_custom_widget_button")
                    ) {
                        OretmIcons.Plus(size = 18.dp, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Создать свой виджет", fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }

                item { ChromeGroupHeader("Порядок и включение виджетов (${slots.size})") }

                itemsIndexed(slots, key = { _, s -> s.key }) { idx, slot ->
                    WidgetConstructorRow(
                        slot = slot,
                        isFirst = idx == 0,
                        isLast = idx == slots.lastIndex,
                        onToggle = { enabled -> onToggleWidgetSlot(slot.key, enabled) },
                        onMoveUp = { onMoveWidgetSlot(slot.key, -1) },
                        onMoveDown = { onMoveWidgetSlot(slot.key, 1) },
                        onDelete = { onDeleteCustomWidget(slot.key) }
                    )
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showCreateDialog) {
        CreateCustomWidgetDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, content, color ->
                onAddCustomWidget(title, content, color)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun WidgetConstructorRow(
    slot: WidgetSlotConfig,
    isFirst: Boolean,
    isLast: Boolean,
    onToggle: (Boolean) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeColor = when {
        slot.isSystem && slot.systemType != null -> Color(slot.systemType.badgeColorHex)
        slot.customWidget != null -> Color(slot.customWidget.accentColorHex)
        else -> Color(0xFF3B82F6)
    }
    val title = when {
        slot.isSystem && slot.systemType != null -> slot.systemType.titleRu
        slot.customWidget != null -> slot.customWidget.title
        else -> "Виджет"
    }
    val subtitle = when {
        slot.isSystem && slot.systemType != null -> slot.systemType.subtitleRu
        slot.customWidget != null -> slot.customWidget.contentOrUrl
        else -> ""
    }

    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .testTag("widget_slot_${slot.key}"),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF14161B),
        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsCircleIconBadge(badgeColor = badgeColor) {
                when (slot.systemType) {
                    SystemWidgetType.WEATHER -> OretmIcons.WeatherVector(weatherCode = 1, size = 18.dp)
                    SystemWidgetType.CURRENCY -> OretmMenuIcons.CurrencyIcon(size = 18.dp, tint = Color.White)
                    SystemWidgetType.CLOCK_CALENDAR -> OretmMenuIcons.ClockCalendarIcon(size = 18.dp, tint = Color.White)
                    SystemWidgetType.QUICK_NOTES -> OretmMenuIcons.NotesIcon(size = 18.dp, tint = Color.White)
                    SystemWidgetType.SHIELD_STATS -> OretmIcons.Shield(size = 18.dp, tint = Color.White, useGradient = false)
                    SystemWidgetType.ORETM_AI -> OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White)
                    SystemWidgetType.MEDIA_PLAYER -> OretmMenuIcons.MusicNote(size = 18.dp, tint = Color.White)
                    SystemWidgetType.SYSTEM_MONITOR -> OretmMenuIcons.CpuMemory(size = 18.dp, tint = Color.White)
                    SystemWidgetType.VPN_STATUS -> OretmMenuIcons.VpnShieldKey(size = 18.dp, tint = Color.White)
                    SystemWidgetType.SECURITY_SCANNER -> OretmMenuIcons.VirusScanIcon(size = 18.dp, tint = Color.White)
                    SystemWidgetType.STORAGE_FILES -> OretmMenuIcons.ExplorerFolder(size = 18.dp, tint = Color.White)
                    SystemWidgetType.TASK_TRACKER -> OretmMenuIcons.TaskCheck(size = 18.dp, tint = Color.White)
                    SystemWidgetType.CALCULATOR -> OretmMenuIcons.CalculatorIcon(size = 18.dp, tint = Color.White)
                    SystemWidgetType.TIMER -> OretmMenuIcons.TimerIcon(size = 18.dp, tint = Color.White)
                    SystemWidgetType.CALENDAR -> OretmMenuIcons.CalendarEventIcon(size = 18.dp, tint = Color.White)
                    SystemWidgetType.CALL_NOTES -> OretmMenuIcons.PhoneCallIcon(size = 18.dp, tint = Color.White)
                    null -> OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF8E95A3),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onMoveUp,
                enabled = !isFirst,
                modifier = Modifier.testTag("widget_up_${slot.key}")
            ) {
                OretmMenuIcons.ArrowUp(
                    size = 18.dp,
                    tint = if (!isFirst) Color.White else Color.White.copy(alpha = 0.25f)
                )
            }
            IconButton(
                onClick = onMoveDown,
                enabled = !isLast,
                modifier = Modifier.testTag("widget_down_${slot.key}")
            ) {
                OretmMenuIcons.ArrowDown(
                    size = 18.dp,
                    tint = if (!isLast) Color.White else Color.White.copy(alpha = 0.25f)
                )
            }
            if (!slot.isSystem) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("widget_delete_${slot.key}")
                ) {
                    OretmIcons.Trash(size = 18.dp, tint = Color(0xFFEF4444))
                }
            }
            Switch(
                checked = slot.enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("widget_switch_${slot.key}")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateCustomWidgetDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var contentOrUrl by remember { mutableStateOf("") }
    var selectedColor by remember { mutableLongStateOf(0xFF8B5CF6) }

    val colorChoices = remember {
        listOf(
            0xFF8B5CF6L,
            0xFF3B82F6L,
            0xFF10B981L,
            0xFFF59E0BL,
            0xFFEF4444L,
            0xFF06B6D4L
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый виджет ORETM") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название (например: Мои курсы)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_widget_title_input")
                )
                OutlinedTextField(
                    value = contentOrUrl,
                    onValueChange = { contentOrUrl = it },
                    label = { Text("Текст или URL сайта") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_widget_body_input")
                )
                Text("Цвет акцента", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colorChoices.forEach { hex ->
                        val isChosen = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(
                                        width = if (isChosen) 3.dp else 1.dp,
                                        color = if (isChosen) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, contentOrUrl, selectedColor) },
                modifier = Modifier.testTag("custom_widget_confirm_button")
            ) { Text("Создать") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
fun PowerPerformanceSubScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onPowerSavingChange: (Boolean) -> Unit,
    onAnimationsChange: (Boolean) -> Unit,
    onTurboModeChange: (Boolean) -> Unit = {},
    onOptimizedModeChange: (Boolean) -> Unit = {},
    onCardOpacityChange: (Float) -> Unit,
    onClearCacheNow: () -> Unit
) {
    BackHandler(onBack = onBack)
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF000000)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ChromeSubPageTopBar(title = "Энергосбережение и Кэш", onBack = onBack)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    DarkSettingsGroupCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .clickable { onPowerSavingChange(!settings.powerSavingEnabled) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("power_saving_toggle_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsCircleIconBadge(badgeColor = Color(0xFFF59E0B)) {
                                OretmMenuIcons.BatterySaver(size = 18.dp, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Режим энергосбережения", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Отключает снег и снижает фоновую нагрузку WebView",
                                    color = Color(0xFF8E95A3),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(checked = settings.powerSavingEnabled, onCheckedChange = onPowerSavingChange)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .clickable { onAnimationsChange(!settings.animationsEnabled) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("animations_toggle_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsCircleIconBadge(badgeColor = Color(0xFF8B5CF6)) {
                                OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Плавные анимации 60 FPS", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Снегопад, гирлянда и плавные переходы экранов",
                                    color = Color(0xFF8E95A3),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(checked = settings.animationsEnabled, onCheckedChange = onAnimationsChange)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .clickable { onTurboModeChange(!settings.turboModeEnabled) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("turbo_mode_toggle_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsCircleIconBadge(badgeColor = Color(0xFF06B6D4)) {
                                OretmMenuIcons.SparkleAi(size = 18.dp, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Скоростной режим (Turbo)", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Сжатие данных, кэш страниц и ускорение загрузки",
                                    color = Color(0xFF8E95A3),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(checked = settings.turboModeEnabled, onCheckedChange = onTurboModeChange)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .clickable { onOptimizedModeChange(!settings.optimizedModeEnabled) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("optimized_mode_toggle_row"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsCircleIconBadge(badgeColor = Color(0xFF10B981)) {
                                OretmMenuIcons.BatterySaver(size = 18.dp, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Оптимизированный режим", color = Color.White, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "Экономия батареи и ОЗУ, упрощение тяжёлых эффектов",
                                    color = Color(0xFF8E95A3),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(checked = settings.optimizedModeEnabled, onCheckedChange = onOptimizedModeChange)
                        }
                    }
                }

                item {
                    DarkSettingsGroupCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Прозрачность карточек на старте", color = Color.White, style = MaterialTheme.typography.titleSmall)
                                Text("${(settings.cardOpacity * 100).roundToInt()}%", color = Color(0xFF9D8CFF), fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = settings.cardOpacity,
                                onValueChange = onCardOpacityChange,
                                valueRange = 0.25f..1.0f
                            )
                            Text(
                                text = "Регулирует плотность фона плиток и виджетов поверх обоев.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF8E95A3)
                            )
                        }
                    }
                }

                item {
                    DarkSettingsGroupCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SettingsCircleIconBadge(badgeColor = Color(0xFFEF4444)) {
                                    OretmMenuIcons.CacheClean(size = 18.dp, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text("Очистка кэша браузера", color = Color.White, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Удаляет временные файлы страниц и кэш WebView без потери закладок",
                                        color = Color(0xFF8E95A3),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                            Button(
                                onClick = onClearCacheNow,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("clear_cache_button")
                            ) {
                                Text("Очистить кэш сейчас", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
