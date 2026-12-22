package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BrowserSettings
import com.example.data.model.IconColorPalette
import com.example.data.model.IconContainerShape
import com.example.data.model.IconVisualStyle
import com.example.ui.icons.OretmIconConfig
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.icons.OretmRichIcons
import com.example.ui.icons.OretmStyledIconTile
import com.example.ui.icons.RichToolKind
import com.example.ui.icons.SearchTabIconKind
import com.example.ui.theme.LocalOretmColors
import kotlin.math.roundToInt

/**
 * Dedicated "Иконки" tab inside Customization screen allowing real-time control of
 * icon visual style, color palette, container shape, and size scale across the entire browser.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IconCustomizationTab(
    settings: BrowserSettings,
    onIconStyleChange: (IconVisualStyle) -> Unit,
    onIconPaletteChange: (IconColorPalette) -> Unit,
    onIconShapeChange: (IconContainerShape) -> Unit,
    onIconScaleChange: (Float) -> Unit,
    onResetIcons: () -> Unit
) {
    val ext = LocalOretmColors.current
    val previewSites = listOf(
        Triple("Google", "https://google.com", Color(0xFF4285F4) to Color(0xFF1D4ED8)),
        Triple("YouTube", "https://youtube.com", Color(0xFFFF2424) to Color(0xFFB91C1C)),
        Triple("Wikipedia", "https://wikipedia.org", Color(0xFF94A3B8) to Color(0xFF334155)),
        Triple("GitHub", "https://github.com", Color(0xFF475569) to Color(0xFF0F172A)),
        Triple("Telegram", "https://t.me", Color(0xFF38BDF8) to Color(0xFF0284C7))
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("icon_customization_tab"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Live Interactive Preview Card
        item {
            Surface(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .testTag("icon_live_preview_card"),
                shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
                color = ext.bgCard,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Предпросмотр в реальном времени",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.textPrimary
                            )
                            Text(
                                text = "${settings.iconVisualStyle.displayName} • ${settings.iconColorPalette.displayName} • ${settings.iconContainerShape.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${(settings.iconScale * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ext.accent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Preview row: Quick bookmarks
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(ext.bgElevated.copy(alpha = 0.85f))
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        previewSites.forEach { (label, url, colors) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                OretmStyledIconTile(
                                    brandColor = colors.first,
                                    brandSecondary = colors.second,
                                    baseSize = 44.dp
                                ) { glyphTint, _ ->
                                    OretmIcons.QuickSiteGlyph(
                                        url = url,
                                        title = label,
                                        tint = glyphTint,
                                        size = 24.dp
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = ext.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Preview row: Bottom nav bar + Tools + Feed Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(ext.bgElevated.copy(alpha = 0.65f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OretmRichIcons.LayeredHome(active = true, size = 24.dp)
                        OretmStyledIconTile(brandColor = Color(0xFF38BDF8), baseSize = 28.dp) { tint, _ ->
                            Text("4", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = tint)
                        }
                        OretmStyledIconTile(
                            brandColor = Color(0xFF3B82F6),
                            brandSecondary = Color(0xFF8B5CF6),
                            baseSize = 38.dp
                        ) { tint, _ ->
                            OretmMenuIcons.AiSparklesBadge(size = 18.dp, tint = tint)
                        }
                        OretmRichIcons.LayeredGamepad(active = true, size = 24.dp)
                        OretmRichIcons.LayeredProfile(active = true, size = 24.dp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OretmRichIcons.ToolIconBadge(kind = RichToolKind.VPN, size = 34.dp)
                        OretmRichIcons.ToolIconBadge(kind = RichToolKind.RADIO, size = 34.dp)
                        OretmRichIcons.ToolIconBadge(kind = RichToolKind.WORLD_TV, size = 34.dp)
                        OretmRichIcons.SearchTabIcon(kind = SearchTabIconKind.NEWS, tint = ext.textPrimary, size = 20.dp)
                        OretmRichIcons.SearchTabIcon(kind = SearchTabIconKind.IMAGES, tint = ext.textPrimary, size = 20.dp)
                        OretmMenuIcons.LensCamera(size = 22.dp, tint = ext.textPrimary)
                    }
                }
            }
        }

        // 2. Icon Set / Visual Style (2-col Grid with unique representative preview per style)
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
                color = ext.bgCard,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Набор и стиль иконок (${IconVisualStyle.entries.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.textPrimary
                    )
                    IconVisualStyle.entries.chunked(2).forEach { rowStyles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowStyles.forEach { style ->
                                val selected = settings.iconVisualStyle == style
                                val (brandA, brandB) = stylePreviewColors(style)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 96.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onIconStyleChange(style) }
                                        .testTag("icon_style_${style.name}"),
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (selected) ext.accent.copy(alpha = 0.16f)
                                    else ext.bgElevated.copy(alpha = 0.72f),
                                    border = BorderStroke(
                                        width = if (selected) 1.6.dp else 0.7.dp,
                                        color = if (selected) ext.accent else ext.glassBorder
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OretmStyledIconTile(
                                                brandColor = brandA,
                                                brandSecondary = brandB,
                                                baseSize = 34.dp,
                                                configOverride = OretmIconConfig(
                                                    style = style,
                                                    palette = if (style == IconVisualStyle.NOTHING_OS ||
                                                        style == IconVisualStyle.MONOCHROME_MINIMAL ||
                                                        style == IconVisualStyle.MINIMALISM ||
                                                        style == IconVisualStyle.DUOTONE_PRO ||
                                                        style == IconVisualStyle.FROST_GLASS
                                                    ) IconColorPalette.MULTICOLOR else settings.iconColorPalette,
                                                    shape = settings.iconContainerShape,
                                                    scale = 1.0f
                                                )
                                            ) { tint, _ ->
                                                IconStylePreviewGlyph(style = style, tint = tint)
                                            }
                                            Text(
                                                text = style.displayName,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = ext.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = style.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.textSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (rowStyles.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 3. Icon Color Palette
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
                color = ext.bgCard,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Палитра цветов иконок",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.textPrimary
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconColorPalette.entries.forEach { palette ->
                            val selected = settings.iconColorPalette == palette
                            val swatchBrush = if (palette.isMulticolor) {
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF4F7CF0),
                                        Color(0xFFD96E5B),
                                        Color(0xFFE0B45A),
                                        Color(0xFF5CA87E)
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(Color(palette.primaryHex), Color(palette.secondaryHex))
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onIconPaletteChange(palette) }
                                    .testTag("icon_palette_${palette.name}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) ext.accent.copy(alpha = 0.16f)
                                else ext.bgElevated.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 0.7.dp,
                                    color = if (selected) ext.accent else ext.glassBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(swatchBrush)
                                    )
                                    Text(
                                        text = palette.displayName,
                                        color = ext.textPrimary,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Container Shape & Size Slider
        item {
            Surface(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
                color = ext.bgCard,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Форма подложки и размер",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.textPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconContainerShape.entries.forEach { shape ->
                            val selected = settings.iconContainerShape == shape
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 76.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onIconShapeChange(shape) }
                                    .testTag("icon_shape_${shape.name}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) ext.accent.copy(alpha = 0.16f)
                                else ext.bgElevated.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 0.7.dp,
                                    color = if (selected) ext.accent else ext.glassBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OretmStyledIconTile(
                                        brandColor = ext.accent,
                                        baseSize = 28.dp,
                                        configOverride = OretmIconConfig(
                                            style = settings.iconVisualStyle,
                                            palette = settings.iconColorPalette,
                                            shape = shape,
                                            scale = 1.0f
                                        )
                                    ) { tint, _ ->
                                        OretmIcons.Plus(size = 14.dp, tint = tint)
                                    }
                                    Text(
                                        text = shape.displayName,
                                        color = ext.textPrimary,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Размер иконок",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ext.textPrimary
                        )
                        Text(
                            text = "${(settings.iconScale * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = ext.accent
                        )
                    }
                    Slider(
                        value = settings.iconScale,
                        onValueChange = onIconScaleChange,
                        valueRange = 0.80f..1.25f,
                        modifier = Modifier.testTag("icon_scale_slider")
                    )

                    OutlinedButton(
                        onClick = onResetIcons,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("icon_reset_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Сбросить стиль иконок по умолчанию", color = ext.accent)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private fun stylePreviewColors(style: IconVisualStyle): Pair<Color, Color> = when (style) {
    IconVisualStyle.VOLUME_3D -> Color(0xFF4F7CF0) to Color(0xFF6366F1)
    IconVisualStyle.ONE_UI_8 -> Color(0xFF3E7EF5) to Color(0xFF6BA6FA)
    IconVisualStyle.HYPER_OS_3 -> Color(0xFFEE7848) to Color(0xFFD65838)
    IconVisualStyle.PIXEL_ART -> Color(0xFF4AA878) to Color(0xFF2D7654)
    IconVisualStyle.MINIMALISM -> Color(0xFF6D7A8F) to Color(0xFF4D586B)
    IconVisualStyle.NOTHING_OS -> Color(0xFF141418) to Color(0xFF26262E)
    IconVisualStyle.NEON_CYBERPUNK -> Color(0xFF6CC2D4) to Color(0xFFD66D9B)
    IconVisualStyle.LIQUID_GLASS -> Color(0xFF7BB3E0) to Color(0xFF96A0DC)
    IconVisualStyle.MONOCHROME_MINIMAL -> Color(0xFF8C95A6) to Color(0xFF5D6575)
    IconVisualStyle.MACOS_TAHOE -> Color(0xFF3A7BD5) to Color(0xFF244988)
    IconVisualStyle.HARMONY_OS_NEXT -> Color(0xFF4C8DF6) to Color(0xFF6A5CE8)
    IconVisualStyle.COLOR_OS_15 -> Color(0xFF2F9E84) to Color(0xFF5AC8FA)
    IconVisualStyle.FROST_GLASS -> Color(0xFF8EC5E8) to Color(0xFFB5C7E8)
    IconVisualStyle.DUOTONE_PRO -> Color(0xFF7B85E0) to Color(0xFF57B3A8)
    IconVisualStyle.RETRO_CLAY -> Color(0xFFC98A6B) to Color(0xFFA06A50)
    IconVisualStyle.COLOR_MINIMAL -> Color(0xFF38BDF8) to Color(0xFFF472B6)
}

@Composable
private fun IconStylePreviewGlyph(style: IconVisualStyle, tint: Color) {
    when (style) {
        IconVisualStyle.VOLUME_3D -> OretmMenuIcons.Star(size = 16.dp, tint = tint, filled = true)
        IconVisualStyle.ONE_UI_8 -> OretmMenuIcons.SparkleAi(size = 17.dp, tint = tint)
        IconVisualStyle.HYPER_OS_3 -> OretmMenuIcons.RegionGlobe(size = 17.dp, tint = tint)
        IconVisualStyle.PIXEL_ART -> Canvas(modifier = Modifier.size(16.dp)) {
            val step = size.width / 5f
            val cells = listOf(
                1 to 0, 3 to 0,
                0 to 1, 1 to 1, 2 to 1, 3 to 1, 4 to 1,
                0 to 2, 1 to 2, 2 to 2, 3 to 2, 4 to 2,
                1 to 3, 2 to 3, 3 to 3,
                2 to 4
            )
            cells.forEach { (gx, gy) ->
                drawRect(
                    color = tint,
                    topLeft = Offset(gx * step, gy * step),
                    size = Size(step * 0.92f, step * 0.92f)
                )
            }
        }
        IconVisualStyle.MINIMALISM -> Canvas(modifier = Modifier.size(16.dp)) {
            drawCircle(
                color = tint,
                radius = size.minDimension * 0.36f,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = tint,
                radius = 1.6.dp.toPx()
            )
        }
        IconVisualStyle.NOTHING_OS -> Canvas(modifier = Modifier.size(16.dp)) {
            val step = size.width / 3f
            for (r in 0..2) {
                for (c in 0..2) {
                    val isRed = r == 0 && c == 2
                    drawCircle(
                        color = if (isRed) Color(0xFFD71921) else Color(0xFFEAECEF),
                        radius = if (isRed) 2.2.dp.toPx() else 1.5.dp.toPx(),
                        center = Offset(step * c + step / 2f, step * r + step / 2f)
                    )
                }
            }
        }
        IconVisualStyle.NEON_CYBERPUNK -> OretmMenuIcons.AiSparklesBadge(size = 17.dp, tint = tint)
        IconVisualStyle.LIQUID_GLASS -> OretmIcons.Palette(size = 17.dp, tint = tint)
        IconVisualStyle.MONOCHROME_MINIMAL -> OretmIcons.Search(size = 16.dp, tint = tint)
        IconVisualStyle.MACOS_TAHOE -> Canvas(modifier = Modifier.size(16.dp)) {
            // Layered window / compass badge evoking macOS Tahoe gloss
            drawCircle(color = tint.copy(alpha = 0.25f), radius = size.minDimension * 0.42f)
            drawCircle(color = tint, radius = size.minDimension * 0.42f, style = Stroke(width = 1.4.dp.toPx()))
            drawRect(
                color = tint,
                topLeft = Offset(size.width * 0.36f, size.height * 0.26f),
                size = Size(size.width * 0.28f, size.height * 0.48f)
            )
        }
        IconVisualStyle.HARMONY_OS_NEXT -> Canvas(modifier = Modifier.size(16.dp)) {
            // Glowing concentric halo ring
            drawCircle(color = tint.copy(alpha = 0.32f), radius = size.minDimension * 0.44f)
            drawCircle(color = tint, radius = size.minDimension * 0.28f, style = Stroke(width = 2.0.dp.toPx()))
            drawCircle(color = tint, radius = 1.9.dp.toPx())
        }
        IconVisualStyle.COLOR_OS_15 -> Canvas(modifier = Modifier.size(16.dp)) {
            // Dual-layer overlapping squares
            drawRect(
                color = tint.copy(alpha = 0.45f),
                topLeft = Offset(size.width * 0.14f, size.height * 0.14f),
                size = Size(size.width * 0.50f, size.height * 0.50f)
            )
            drawRect(
                color = tint,
                topLeft = Offset(size.width * 0.36f, size.height * 0.36f),
                size = Size(size.width * 0.50f, size.height * 0.50f)
            )
        }
        IconVisualStyle.FROST_GLASS -> OretmMenuIcons.Snowflake(size = 16.dp, tint = tint)
        IconVisualStyle.DUOTONE_PRO -> Canvas(modifier = Modifier.size(16.dp)) {
            // Two-tone overlapping circles
            drawCircle(
                color = Color(0xFF57B3A8).copy(alpha = 0.78f),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.62f, size.height * 0.56f)
            )
            drawCircle(
                color = Color(0xFF7B85E0),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.38f, size.height * 0.44f),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }
        IconVisualStyle.RETRO_CLAY -> Canvas(modifier = Modifier.size(16.dp)) {
            // Rounded matte clay pebble
            drawCircle(
                color = Color(0xFF6B4433).copy(alpha = 0.40f),
                radius = size.minDimension * 0.36f,
                center = Offset(size.width * 0.50f, size.height * 0.58f)
            )
            drawCircle(
                color = tint,
                radius = size.minDimension * 0.36f,
                center = Offset(size.width * 0.50f, size.height * 0.46f)
            )
        }
        IconVisualStyle.COLOR_MINIMAL -> Canvas(modifier = Modifier.size(16.dp)) {
            drawCircle(Brush.radialGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.28f), Color.Transparent)), size.minDimension * 0.48f, Offset(size.width * 0.50f, size.height * 0.50f))
            drawCircle(Color(0xFF38BDF8), size.minDimension * 0.34f, Offset(size.width * 0.40f, size.height * 0.48f), style = Stroke(width = 1.35.dp.toPx()))
            drawCircle(Color(0xFFF472B6), size.minDimension * 0.24f, Offset(size.width * 0.65f, size.height * 0.42f), style = Stroke(width = 1.35.dp.toPx()))
            drawCircle(Color(0xFF34D399), 2.0.dp.toPx(), Offset(size.width * 0.62f, size.height * 0.72f))
        }
    }
}
