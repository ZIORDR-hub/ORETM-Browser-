package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AddressBarPosition
import com.example.data.model.AddressBarShapeStyle
import com.example.data.model.AppFontPreset
import com.example.data.model.BookmarkShapeStyle
import com.example.data.model.BrowserSettings
import com.example.data.model.BrowserThemeMode
import com.example.data.model.CardVisualStyle
import com.example.data.model.CustomBannerConfig
import com.example.data.model.IconColorPalette
import com.example.data.model.IconContainerShape
import com.example.data.model.IconVisualStyle
import com.example.data.model.ProfileAccessory
import com.example.data.model.StartWallpaperPreset
import com.example.data.model.TransitionAnimStyle
import com.example.data.model.UiDensityMode
import com.example.data.model.UiParticleEffect
import com.example.ui.components.CustomBannersEditorSection
import com.example.ui.components.OretmGlobalWallpaperBackdrop
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import com.example.ui.theme.fontFamilyForPreset
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CustomizationScreen(
    settings: BrowserSettings,
    onBack: () -> Unit,
    onThemeModeChange: (BrowserThemeMode) -> Unit,
    onWallpaperPresetChange: (StartWallpaperPreset) -> Unit,
    onPickGalleryPhoto: (Uri) -> Unit,
    onClearCustomPhoto: () -> Unit,
    onBlurChange: (Int) -> Unit,
    onDimChange: (Float) -> Unit,
    onCardOpacityChange: (Float) -> Unit,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    onPowerSavingEnabledChange: (Boolean) -> Unit,
    onClearCacheNow: () -> Unit,
    onOpenWidgetsManager: () -> Unit,
    onAddressBarPosChange: (AddressBarPosition) -> Unit,
    onAddressBarShapeChange: (AddressBarShapeStyle) -> Unit,
    onCardVisualStyleChange: (CardVisualStyle) -> Unit,
    onBookmarkShapeChange: (BookmarkShapeStyle) -> Unit,
    onAppFontPresetChange: (AppFontPreset) -> Unit,
    onShowWeatherChange: (Boolean) -> Unit,
    onProfileAccessoryChange: (ProfileAccessory) -> Unit = {},
    onUiParticleEffectChange: (UiParticleEffect) -> Unit = {},
    onNeonSearchBorderChange: (Boolean) -> Unit = {},
    initialTab: Int = 0,
    onToggleBanner: (String, Boolean) -> Unit = { _, _ -> },
    onAddBanner: (CustomBannerConfig) -> Unit = {},
    onDeleteBanner: (String) -> Unit = {},
    onApplyBannerTemplate: (CustomBannerConfig) -> Unit = {},
    onAccentHexChange: (Long) -> Unit = {},
    onSaturationChange: (Float) -> Unit = {},
    onIconStyleChange: (IconVisualStyle) -> Unit = {},
    onIconPaletteChange: (IconColorPalette) -> Unit = {},
    onIconShapeChange: (IconContainerShape) -> Unit = {},
    onIconScaleChange: (Float) -> Unit = {},
    onResetIcons: () -> Unit = {},
    onTransitionAnimStyleChange: (TransitionAnimStyle) -> Unit = {},
    onUiDensityModeChange: (UiDensityMode) -> Unit = {},
    onCardCornerRadiusChange: (Int) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 5)) }

    val tabs = listOf("Рекомендации", "Темы", "Стили", "Шрифты", "Баннеры", "Иконки")

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onPickGalleryPhoto) }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        OretmGlobalWallpaperBackdrop(
            settings = settings,
            isIncognito = false,
            extraDimFactor = 1.25f
        )
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ext.bgPrimary.copy(alpha = if (ext.isDark) 0.35f else 0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                // 100% theme-colored header + status bar + tab bar strip (never stuck dark blue)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ext.barBackground.copy(alpha = 0.97f),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("customization_back_button")
                            ) {
                                OretmIcons.ArrowBack(size = 22.dp, tint = ext.textPrimary)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Кастомизация ORETM",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.textPrimary
                            )
                        }

                        PrimaryScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.Transparent,
                            contentColor = ext.accent,
                            edgePadding = 12.dp,
                            divider = {}
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    selectedContentColor = ext.accent,
                                    unselectedContentColor = ext.textSecondary,
                                    text = {
                                        Text(
                                            text = title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("custom_tab_$index")
                                )
                            }
                        }
                        HorizontalDivider(color = ext.border.copy(alpha = 0.55f), thickness = 0.8.dp)
                    }
                }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val forward = targetState >= initialState
                    val slideIn = slideInHorizontally(tween(240)) { if (forward) it / 8 else -it / 8 }
                    val slideOut = slideOutHorizontally(tween(200)) { if (forward) -it / 10 else it / 10 }
                    (fadeIn(tween(240)) + slideIn) togetherWith (fadeOut(tween(180)) + slideOut)
                },
                label = "custom_tab_transition"
            ) { currentTab ->
            when (currentTab) {
                // TAB 1: Рекомендации (Авторская подборка обоев, галерея, размытие и затемнение)
                0 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OretmIcons.GradientBadgeIcon(
                                        colors = listOf(Color(0xFF8B5CF6), Color(0xFFEC4899))
                                    ) {
                                        OretmIcons.Wallpaper(size = 20.dp, tint = Color(0xFFA855F7))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("Рекомендуемые обои", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Фирменные фоны ORETM: 3D, космос, города, архитектура и шёлк",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                val photoWallpapers = remember {
                                    StartWallpaperPreset.entries.filter { it.drawableResId != null }
                                }
                                val leadPreset = photoWallpapers.firstOrNull()
                                val gridPresets = remember(photoWallpapers) { photoWallpapers.drop(1) }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (leadPreset != null) {
                                        val isLeadSelected = settings.customWallpaperPath.isBlank() &&
                                            settings.wallpaperPreset == leadPreset
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(164.dp)
                                                .clip(RoundedCornerShape(20.dp))
                                                .border(
                                                    width = if (isLeadSelected) 2.5.dp else 1.dp,
                                                    color = if (isLeadSelected) MaterialTheme.colorScheme.primary else ext.glassBorder,
                                                    shape = RoundedCornerShape(20.dp)
                                                )
                                                .clickable { onWallpaperPresetChange(leadPreset) }
                                                .testTag("featured_wallpaper_${leadPreset.name}")
                                        ) {
                                            Image(
                                                painter = painterResource(id = leadPreset.drawableResId!!),
                                                contentDescription = leadPreset.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(
                                                                Color.Black.copy(alpha = 0.06f),
                                                                Color.Black.copy(alpha = 0.22f),
                                                                Color.Black.copy(alpha = 0.78f)
                                                            )
                                                        )
                                                    )
                                            )
                                            Surface(
                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.90f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = leadPreset.category,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                            if (isLeadSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(10.dp)
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    OretmMenuIcons.CheckCircle(size = 17.dp, tint = MaterialTheme.colorScheme.onPrimary)
                                                }
                                            }
                                            Text(
                                                text = leadPreset.displayName,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                                            )
                                        }
                                    }

                                    gridPresets.chunked(2).forEach { rowPresets ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowPresets.forEach { preset ->
                                                val isSelected = settings.customWallpaperPath.isBlank() &&
                                                    settings.wallpaperPreset == preset
                                                val resId = preset.drawableResId!!
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(142.dp)
                                                        .clip(RoundedCornerShape(18.dp))
                                                        .border(
                                                            width = if (isSelected) 2.5.dp else 1.dp,
                                                            color = if (isSelected) MaterialTheme.colorScheme.primary else ext.glassBorder,
                                                            shape = RoundedCornerShape(18.dp)
                                                        )
                                                        .clickable { onWallpaperPresetChange(preset) }
                                                        .testTag("featured_wallpaper_${preset.name}")
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = resId),
                                                        contentDescription = preset.displayName,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(
                                                                Brush.verticalGradient(
                                                                    listOf(
                                                                        Color.Black.copy(alpha = 0.08f),
                                                                        Color.Black.copy(alpha = 0.25f),
                                                                        Color.Black.copy(alpha = 0.78f)
                                                                    )
                                                                )
                                                            )
                                                    )
                                                    Surface(
                                                        color = Color.Black.copy(alpha = 0.52f),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier
                                                            .align(Alignment.TopStart)
                                                            .padding(8.dp)
                                                    ) {
                                                        Text(
                                                            text = preset.category,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    if (isSelected) {
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(8.dp)
                                                                .size(22.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.primary),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            OretmMenuIcons.CheckCircle(size = 16.dp, tint = MaterialTheme.colorScheme.onPrimary)
                                                        }
                                                    }
                                                    Text(
                                                        text = preset.displayName,
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = Color.White,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier
                                                            .align(Alignment.BottomStart)
                                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                                    )
                                                }
                                            }
                                            if (rowPresets.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Все градиенты и фоны", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(8.dp))

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(StartWallpaperPreset.entries) { preset ->
                                        val isSelected = settings.customWallpaperPath.isBlank() &&
                                            settings.wallpaperPreset == preset
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .width(76.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onWallpaperPresetChange(preset) }
                                                .padding(4.dp)
                                                .testTag("wallpaper_preset_${preset.name}")
                                        ) {
                                            val thumbRes = preset.drawableResId
                                            if (thumbRes != null) {
                                                Image(
                                                    painter = painterResource(id = thumbRes),
                                                    contentDescription = preset.displayName,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(60.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .border(
                                                            width = if (isSelected) 2.5.dp else 1.dp,
                                                            color = if (isSelected) MaterialTheme.colorScheme.primary else ext.glassBorder,
                                                            shape = RoundedCornerShape(14.dp)
                                                        )
                                                )
                                            } else {
                                                val swatchBrush = if (preset == StartWallpaperPreset.CLEAN_THEME) {
                                                    Brush.linearGradient(
                                                        listOf(
                                                            MaterialTheme.colorScheme.surfaceVariant,
                                                            MaterialTheme.colorScheme.background
                                                        )
                                                    )
                                                } else {
                                                    Brush.linearGradient(preset.colorStops.map { Color(it) })
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(60.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(swatchBrush)
                                                        .border(
                                                            width = if (isSelected) 2.5.dp else 1.dp,
                                                            color = if (isSelected) MaterialTheme.colorScheme.primary else ext.glassBorder,
                                                            shape = RoundedCornerShape(14.dp)
                                                        )
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = preset.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("pick_gallery_wallpaper_button")
                                    ) {
                                        OretmIcons.Wallpaper(size = 18.dp, tint = MaterialTheme.colorScheme.onPrimary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Своё фото из галереи")
                                    }

                                    if (settings.customWallpaperPath.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = onClearCustomPhoto,
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Text("Сброс")
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Размытие фона", style = MaterialTheme.typography.labelLarge)
                                    Text("${settings.wallpaperBlurDp} dp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Slider(
                                    value = settings.wallpaperBlurDp.toFloat(),
                                    onValueChange = { onBlurChange(it.roundToInt()) },
                                    valueRange = 0f..24f
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Затемнение фона", style = MaterialTheme.typography.labelLarge)
                                    Text("${(settings.wallpaperDimAlpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Slider(
                                    value = settings.wallpaperDimAlpha,
                                    onValueChange = onDimChange,
                                    valueRange = 0f..0.75f
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Насыщенность фона", style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        "${(settings.wallpaperSaturation * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = settings.wallpaperSaturation,
                                    onValueChange = onSaturationChange,
                                    valueRange = 0.3f..1.6f,
                                    modifier = Modifier.testTag("wallpaper_saturation_slider")
                                )
                            }
                        }
                    }
                }

                // TAB 2: Темы (AMOLED, Тёмная Chrome, Светлая Google, Океан, Liquid Glass и др.)
                1 -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("custom_tab_1_lazy"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
                            color = ext.bgCard,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OretmIcons.GradientBadgeIcon(
                                        colors = listOf(Color(0xFF38BDF8), Color(0xFF6366F1))
                                    ) {
                                        OretmIcons.Palette(size = 20.dp, tint = Color(0xFF38BDF8))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("Цветовая схема браузера", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            settings.themeMode.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                BrowserThemeMode.entries.forEach { mode ->
                                    val selected = settings.themeMode == mode
                                    val swatchColors = when (mode) {
                                        BrowserThemeMode.AMOLED_DARK -> listOf(Color(0xFF000000), Color(0xFF7CA4E8))
                                        BrowserThemeMode.CHROME_DARK -> listOf(Color(0xFF1F2126), Color(0xFF8FB0E8))
                                        BrowserThemeMode.GOOGLE_LIGHT -> listOf(Color(0xFFF4F5F8), Color(0xFF3367D6))
                                        BrowserThemeMode.OCEAN_BLUE -> listOf(Color(0xFF0F1622), Color(0xFF74A8DF))
                                        BrowserThemeMode.LIQUID_GLASS -> listOf(Color(0xFF101520), Color(0xFF7BB3E0))
                                        BrowserThemeMode.CYBERPUNK_NEON -> listOf(Color(0xFF14101C), Color(0xFFD66D9B))
                                        BrowserThemeMode.NEW_YEAR -> listOf(Color(0xFF101924), Color(0xFF7AB6DE))
                                        BrowserThemeMode.ROYAL_GOLD -> listOf(Color(0xFF14110E), Color(0xFFD9B26F))
                                        BrowserThemeMode.EMERALD_FOREST -> listOf(Color(0xFF0E1714), Color(0xFF6EB896))
                                        BrowserThemeMode.AURORA_TWILIGHT -> listOf(Color(0xFF131120), Color(0xFFB39AD9))
                                        BrowserThemeMode.EMERALD_CONTRAST -> listOf(Color(0xFF0E1A16), Color(0xFF5DC498))
                                        BrowserThemeMode.COSMIC_VIOLET -> listOf(Color(0xFF141020), Color(0xFFA890DC))
                                        BrowserThemeMode.AMBER_SUNSET -> listOf(Color(0xFF1B1410), Color(0xFFE09E6E))
                                        BrowserThemeMode.OCEAN_SAPPHIRE -> listOf(Color(0xFF0D1521), Color(0xFF6CB8E6))
                                        BrowserThemeMode.PURE_AMOLED -> listOf(Color(0xFF000000), Color(0xFFE2E5EC))
                                        BrowserThemeMode.LIGHT_PEARL -> listOf(Color(0xFFF4F5F8), Color(0xFF5459B8))
                                        BrowserThemeMode.NORDIC_SLATE -> listOf(Color(0xFF181C24), Color(0xFF7AA2F7))
                                        BrowserThemeMode.MATCHA_MIST -> listOf(Color(0xFF171F1B), Color(0xFF8FBC8F))
                                        BrowserThemeMode.MOCHA_VELVET -> listOf(Color(0xFF1D1816), Color(0xFFD4A373))
                                        BrowserThemeMode.LAVENDER_DUSK -> listOf(Color(0xFF1B1826), Color(0xFFB4A7D6))
                                        BrowserThemeMode.PAPER_DAYLIGHT -> listOf(Color(0xFFEFECE6), Color(0xFF546B62))
                                        BrowserThemeMode.SYSTEM_DEFAULT -> listOf(Color(0xFF1F2126), Color(0xFFF4F5F8))
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onThemeModeChange(mode) }
                                            .testTag("custom_theme_${mode.name}"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 0.5.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else ext.glassBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Brush.linearGradient(swatchColors))
                                                    .border(1.dp, ext.glassBorder, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (mode == BrowserThemeMode.NEW_YEAR) {
                                                    OretmMenuIcons.Snowflake(size = 18.dp, tint = Color.White)
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(mode.displayName, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    mode.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            RadioButton(
                                                selected = selected,
                                                onClick = { onThemeModeChange(mode) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Accent color picker card
                    item {
                        val accentOptions = listOf(
                            0L to "По теме",
                            0xFF6BA6D6L to "Небесный",
                            0xFF5FB08CL to "Шалфей",
                            0xFFA890DCL to "Лаванда",
                            0xFFD4A373L to "Карамель",
                            0xFF7AA2F7L to "Сланец",
                            0xFFD07582L to "Розовый",
                            0xFFC48AC4L to "Сирень",
                            0xFF6675C9L to "Индиго"
                        )
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
                            color = ext.bgCard,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Акцентный цвет интерфейса", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Настраивает подсветку кнопок, вкладок и активных элементов поверх любой темы",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    accentOptions.forEach { (hex, label) ->
                                        val isSelected = settings.customAccentHex == hex
                                        val swatch = if (hex == 0L) MaterialTheme.colorScheme.primary else Color(hex)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { onAccentHexChange(hex) },
                                            leadingIcon = {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(swatch)
                                                        .border(
                                                            width = 1.dp,
                                                            color = Color.White.copy(alpha = 0.5f),
                                                            shape = CircleShape
                                                        )
                                                )
                                            },
                                            label = { Text(label) },
                                            modifier = Modifier.testTag("custom_accent_${if (hex == 0L) "DEFAULT" else hex.toString(16)}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 3: Стили (Форма адресной строки, положение, стиль карточек, форма закладок, погода)
                2 -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("custom_tab_2_lazy"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        AdvancedStyleSection(
                            settings = settings,
                            onAccentHexChange = onAccentHexChange,
                            onTransitionAnimStyleChange = onTransitionAnimStyleChange,
                            onUiDensityModeChange = onUiDensityModeChange,
                            onCardCornerRadiusChange = onCardCornerRadiusChange
                        )
                    }
                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text("Форма и положение адресной строки", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Форма поисковой строки", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AddressBarShapeStyle.entries.forEach { shapeStyle ->
                                        FilterChip(
                                            selected = settings.addressBarShape == shapeStyle,
                                            onClick = { onAddressBarShapeChange(shapeStyle) },
                                            label = { Text(shapeStyle.displayName) },
                                            modifier = Modifier.testTag("address_shape_${shapeStyle.name}")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Положение панели навигации", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AddressBarPosition.entries.forEach { pos ->
                                        FilterChip(
                                            selected = settings.addressBarPosition == pos,
                                            onClick = { onAddressBarPosChange(pos) },
                                            label = { Text(pos.displayName) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text("Стиль карточек и иконок", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Стиль карточек стартовой страницы", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CardVisualStyle.entries.forEach { cardStyle ->
                                        FilterChip(
                                            selected = settings.cardVisualStyle == cardStyle,
                                            onClick = { onCardVisualStyleChange(cardStyle) },
                                            label = { Text(cardStyle.displayName) },
                                            modifier = Modifier.testTag("card_style_${cardStyle.name}")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Скругление иконок закладок", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BookmarkShapeStyle.entries.forEach { shape ->
                                        FilterChip(
                                            selected = settings.bookmarkShape == shape,
                                            onClick = { onBookmarkShapeChange(shape) },
                                            label = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clip(
                                                                when (shape) {
                                                                    BookmarkShapeStyle.CIRCLE -> CircleShape
                                                                    BookmarkShapeStyle.SQUIRCLE -> RoundedCornerShape(5.dp)
                                                                    BookmarkShapeStyle.SOFT_RECT -> RoundedCornerShape(2.dp)
                                                                }
                                                            )
                                                            .background(MaterialTheme.colorScheme.primary)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(shape.displayName)
                                                }
                                            },
                                            modifier = Modifier.testTag("bookmark_shape_${shape.name}")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onShowWeatherChange(!settings.showWeatherWidget) }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OretmIcons.WeatherVector(weatherCode = 1, size = 22.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Виджет погоды во Фрайберге", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            "Показывать температуру и сводку на стартовой",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.showWeatherWidget,
                                        onCheckedChange = onShowWeatherChange
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Прозрачность карточек", style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        "${(settings.cardOpacity * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = settings.cardOpacity,
                                    onValueChange = onCardOpacityChange,
                                    valueRange = 0.25f..1.0f
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OretmIcons.GradientBadgeIcon(
                                        colors = listOf(Color(0xFFFBBF24), Color(0xFFF97316))
                                    ) {
                                        OretmMenuIcons.CrownAccessory(size = 20.dp, tint = Color(0xFFFBBF24))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("Аксессуары профиля и шапки", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            settings.profileAccessory.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ProfileAccessory.entries.forEach { acc ->
                                        FilterChip(
                                            selected = settings.profileAccessory == acc,
                                            onClick = { onProfileAccessoryChange(acc) },
                                            leadingIcon = {
                                                when (acc) {
                                                    ProfileAccessory.NONE -> OretmIcons.Close(size = 14.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    ProfileAccessory.NEON_RING -> OretmMenuIcons.SparkleAi(size = 15.dp, tint = Color(acc.accentHex))
                                                    ProfileAccessory.GOLD_CROWN -> OretmMenuIcons.CrownAccessory(size = 15.dp, tint = Color(acc.accentHex))
                                                    ProfileAccessory.VERIFIED_BADGE -> OretmMenuIcons.BadgeVerified(size = 15.dp, tint = Color(acc.accentHex))
                                                    ProfileAccessory.STAR_AURA -> OretmMenuIcons.Star(size = 15.dp, filled = true, tint = Color(acc.accentHex))
                                                }
                                            },
                                            label = { Text(acc.displayName) },
                                            modifier = Modifier.testTag("accessory_${acc.name}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Эффекты, Частицы, Виджеты и Кэш", style = MaterialTheme.typography.titleMedium)

                                Text("Фоновые частицы стартовой страницы", style = MaterialTheme.typography.labelLarge)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    UiParticleEffect.entries.forEach { eff ->
                                        FilterChip(
                                            selected = settings.uiParticleEffect == eff,
                                            onClick = { onUiParticleEffectChange(eff) },
                                            label = { Text(eff.displayName) },
                                            modifier = Modifier.testTag("particle_effect_${eff.name}")
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onNeonSearchBorderChange(!settings.neonSearchBorderEnabled) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OretmMenuIcons.SparkleAi(size = 20.dp, tint = Color(0xFF00F0FF))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Неоновая обводка поиска", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            "Светящийся контур вокруг поисковой строки",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.neonSearchBorderEnabled,
                                        onCheckedChange = onNeonSearchBorderChange,
                                        modifier = Modifier.testTag("neon_search_border_switch")
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onAnimationsEnabledChange(!settings.animationsEnabled) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OretmMenuIcons.SparkleAi(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Анимации интерфейса", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            "Снег, парящие огни и плавные переходы",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.animationsEnabled,
                                        onCheckedChange = onAnimationsEnabledChange
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onPowerSavingEnabledChange(!settings.powerSavingEnabled) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OretmMenuIcons.BatterySaver(size = 20.dp, tint = Color(0xFFF59E0B))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Режим энергосбережения", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            "Экономит батарею и отключает частицы",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.powerSavingEnabled,
                                        onCheckedChange = onPowerSavingEnabledChange
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onOpenWidgetsManager,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("custom_open_widgets_button")
                                    ) {
                                        Text("Виджеты ORETM")
                                    }
                                    Button(
                                        onClick = onClearCacheNow,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("custom_clear_cache_button")
                                    ) {
                                        Text("Очистить кэш")
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 4: Шрифты (Live Preview + 5 пресетов шрифтов)
                3 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Live Interactive Preview Card
                    item {
                        val previewFamily = fontFamilyForPreset(settings.appFontPreset)
                        val previewScale = if (settings.appFontPreset == AppFontPreset.LARGE_ACCESSIBLE) 1.15f else 1f
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Предпросмотр типографики",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "ORETM Browser — быстрый веб без лишнего шума",
                                    fontFamily = previewFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (18f * previewScale).sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Выбранный шрифт применяется к кнопкам, меню, настройкам и заголовкам по всему интерфейсу.",
                                    fontFamily = previewFamily,
                                    fontSize = (14f * previewScale).sp,
                                    lineHeight = (20f * previewScale).sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OretmIcons.TextScale(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Шрифт интерфейса и чтения", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                AppFontPreset.entries.forEach { preset ->
                                    val selected = settings.appFontPreset == preset
                                    val presetFamily = fontFamilyForPreset(preset)
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { onAppFontPresetChange(preset) }
                                            .testTag("font_preset_${preset.name}"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 0.5.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else ext.glassBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = preset.displayName,
                                                    fontFamily = presetFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = preset.subtitle,
                                                    fontFamily = presetFamily,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            RadioButton(
                                                selected = selected,
                                                onClick = { onAppFontPresetChange(preset) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                // TAB 5: Кастомные баннеры стартовой страницы
                4 -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        CustomBannersEditorSection(
                            banners = settings.resolvedCustomBanners(),
                            onToggleBanner = onToggleBanner,
                            onAddBanner = onAddBanner,
                            onDeleteBanner = onDeleteBanner,
                            onApplyTemplate = onApplyBannerTemplate
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                // TAB 6: Стиль и цвет иконок
                5 -> IconCustomizationTab(
                    settings = settings,
                    onIconStyleChange = onIconStyleChange,
                    onIconPaletteChange = onIconPaletteChange,
                    onIconShapeChange = onIconShapeChange,
                    onIconScaleChange = onIconScaleChange,
                    onResetIcons = onResetIcons
                )
            }
            }
        }
        }
    }
}
