package com.example.ui.screens

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BrowserSettings
import com.example.data.model.TransitionAnimStyle
import com.example.data.model.UiDensityMode
import com.example.ui.theme.LocalOretmColors
import kotlin.math.roundToInt

/**
 * Advanced customization section for Tab 2 ("Стили"):
 * - Interactive HSV custom accent color picker + hex readout + quick presets
 * - Transition animation style selector
 * - UI spacing density selector
 * - Card corner radius slider with live preview
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedStyleSection(
    settings: BrowserSettings,
    onAccentHexChange: (Long) -> Unit,
    onTransitionAnimStyleChange: (TransitionAnimStyle) -> Unit,
    onUiDensityModeChange: (UiDensityMode) -> Unit,
    onCardCornerRadiusChange: (Int) -> Unit
) {
    val ext = LocalOretmColors.current
    val baseColor = if (settings.customAccentHex != 0L) Color(settings.customAccentHex) else ext.accent

    val initialHsv = remember {
        val arr = FloatArray(3)
        AndroidColor.colorToHSV(baseColor.toArgb(), arr)
        arr
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1].coerceAtLeast(0.25f)) }
    var value by remember { mutableFloatStateOf(initialHsv[2].coerceAtLeast(0.45f)) }

    LaunchedEffect(settings.customAccentHex) {
        if (settings.customAccentHex != 0L) {
            val arr = FloatArray(3)
            AndroidColor.colorToHSV(Color(settings.customAccentHex).toArgb(), arr)
            hue = arr[0]
            saturation = arr[1]
            value = arr[2]
        }
    }

    val liveColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value)))
    val liveHexLong = (0xFF000000L or (liveColor.toArgb().toLong() and 0x00FFFFFFL))
    val liveHexLabel = String.format("#%06X", (liveColor.toArgb() and 0x00FFFFFF))

    val quickSwatches = listOf(
        0xFFD71921L to "Nothing",
        0xFFFF2A85L to "Неон",
        0xFF38BDF8L to "Океан",
        0xFF10B981L to "Изумруд",
        0xFFF59E0BL to "Золото",
        0xFF8B5CF6L to "Аметист",
        0xFF1A73E8L to "Google",
        0xFFFFFFFFL to "Белый"
    )

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .testTag("advanced_style_section"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Custom HSV Accent Color Picker
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
            color = ext.bgCard,
            border = BorderStroke(1.dp, ext.glassBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Собственный цвет акцента",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ext.textPrimary
                        )
                        Text(
                            text = "Перекрашивает всю систему поверх любой темы",
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.textSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(liveColor)
                                .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ext.bgElevated,
                            border = BorderStroke(0.7.dp, ext.border)
                        ) {
                            Text(
                                text = liveHexLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = ext.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Hue gradient bar preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Red,
                                    Color.Yellow,
                                    Color.Green,
                                    Color.Cyan,
                                    Color.Blue,
                                    Color.Magenta,
                                    Color.Red
                                )
                            )
                        )
                )

                Text(
                    text = "Оттенок (${hue.roundToInt()}°)",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.textSecondary
                )
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        val next = AndroidColor.HSVToColor(floatArrayOf(it, saturation, value))
                        onAccentHexChange(0xFF000000L or (next.toLong() and 0x00FFFFFFL))
                    },
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(thumbColor = liveColor, activeTrackColor = liveColor),
                    modifier = Modifier.testTag("custom_accent_hue_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Насыщенность",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.textSecondary
                    )
                    Text(
                        text = "${(saturation * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ext.accent
                    )
                }
                Slider(
                    value = saturation,
                    onValueChange = {
                        saturation = it
                        val next = AndroidColor.HSVToColor(floatArrayOf(hue, it, value))
                        onAccentHexChange(0xFF000000L or (next.toLong() and 0x00FFFFFFL))
                    },
                    valueRange = 0f..1f,
                    modifier = Modifier.testTag("custom_accent_sat_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Яркость",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.textSecondary
                    )
                    Text(
                        text = "${(value * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ext.accent
                    )
                }
                Slider(
                    value = value,
                    onValueChange = {
                        value = it
                        val next = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, it))
                        onAccentHexChange(0xFF000000L or (next.toLong() and 0x00FFFFFFL))
                    },
                    valueRange = 0.2f..1f,
                    modifier = Modifier.testTag("custom_accent_val_slider")
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickSwatches.forEach { (hex, label) ->
                        val swatchColor = Color(hex)
                        val selected = settings.customAccentHex == hex
                        FilterChip(
                            selected = selected,
                            onClick = { onAccentHexChange(hex) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(0.8.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                                )
                            },
                            label = { Text(label) },
                            modifier = Modifier.testTag("accent_swatch_${hex.toString(16)}")
                        )
                    }
                }

                if (settings.customAccentHex != 0L) {
                    OutlinedButton(
                        onClick = { onAccentHexChange(0L) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("accent_reset_button")
                    ) {
                        Text("Сбросить акцент к цвету темы ($liveHexLabel)")
                    }
                }
            }
        }

        // 2. Transition Animation Style
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
            color = ext.bgCard,
            border = BorderStroke(1.dp, ext.glassBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Стиль анимаций переходов",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ext.textPrimary
                )
                TransitionAnimStyle.entries.forEach { animStyle ->
                    val selected = settings.transitionAnimStyle == animStyle
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onTransitionAnimStyleChange(animStyle) }
                            .testTag("anim_style_${animStyle.name}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) ext.accent.copy(alpha = 0.16f) else ext.bgElevated,
                        border = BorderStroke(
                            width = if (selected) 1.4.dp else 0.7.dp,
                            color = if (selected) ext.accent else ext.border
                        )
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                            Text(
                                text = animStyle.displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) ext.accent else ext.textPrimary
                            )
                            Text(
                                text = animStyle.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 3. UI Density & Card Corner Radius
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
            color = ext.bgCard,
            border = BorderStroke(1.dp, ext.glassBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Плотность отступов и скругление карточек",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ext.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UiDensityMode.entries.forEach { mode ->
                        val selected = settings.uiDensityMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onUiDensityModeChange(mode) }
                                .testTag("ui_density_${mode.name}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ext.accent.copy(alpha = 0.20f) else ext.bgElevated,
                            border = BorderStroke(
                                width = if (selected) 1.4.dp else 0.7.dp,
                                color = if (selected) ext.accent else ext.border
                            )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = mode.displayName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) ext.accent else ext.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Скругление углов карточек",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ext.textPrimary
                    )
                    Text(
                        text = "${settings.cardCornerRadiusDp} dp",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ext.accent
                    )
                }
                Slider(
                    value = settings.cardCornerRadiusDp.toFloat(),
                    onValueChange = { onCardCornerRadiusChange(it.roundToInt()) },
                    valueRange = 8f..28f,
                    modifier = Modifier.testTag("card_corner_radius_slider")
                )

                // Live corner radius + density preview tile
                Surface(
                    shape = RoundedCornerShape(settings.cardCornerRadiusDp.dp),
                    color = ext.bgElevated,
                    border = BorderStroke(1.2.dp, ext.accent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val vPad = (12f * settings.uiDensityMode.paddingScale).dp
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = vPad),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Пример карточки",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = ext.textPrimary
                            )
                            Text(
                                text = "Радиус ${settings.cardCornerRadiusDp} dp • ${settings.uiDensityMode.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(ext.accent)
                        )
                    }
                }
            }
        }
    }
}
