package com.example.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.IconColorPalette
import com.example.data.model.IconContainerShape
import com.example.data.model.IconVisualStyle

data class OretmIconConfig(
    val style: IconVisualStyle = IconVisualStyle.VOLUME_3D,
    val palette: IconColorPalette = IconColorPalette.MULTICOLOR,
    val shape: IconContainerShape = IconContainerShape.SQUIRCLE,
    val scale: Float = 1.0f
)

val LocalOretmIconConfig = compositionLocalOf { OretmIconConfig() }

object IconStyleEngine {

    fun resolveBaseColor(
        brandColor: Color,
        config: OretmIconConfig
    ): Color = if (config.palette.isMulticolor) {
        brandColor
    } else {
        Color(config.palette.primaryHex)
    }

    fun resolveSecondaryColor(
        brandSecondary: Color,
        config: OretmIconConfig
    ): Color = if (config.palette.isMulticolor) {
        brandSecondary
    } else {
        Color(config.palette.secondaryHex)
    }

    fun isOutlineMono(style: IconVisualStyle): Boolean =
        style == IconVisualStyle.MONOCHROME_MINIMAL ||
            style == IconVisualStyle.MINIMALISM ||
            style == IconVisualStyle.NOTHING_OS

    val NOTHING_RED = Color(0xFFD71921)

    fun resolveGlyphTint(
        defaultTint: Color,
        config: OretmIconConfig,
        onTile: Boolean = true
    ): Color {
        val accent = Color(config.palette.primaryHex)
        return when (config.style) {
            IconVisualStyle.VOLUME_3D,
            IconVisualStyle.ONE_UI_8,
            IconVisualStyle.HYPER_OS_3,
            IconVisualStyle.MACOS_TAHOE,
            IconVisualStyle.HARMONY_OS_NEXT -> {
                if (onTile && config.shape != IconContainerShape.NONE) Color.White
                else if (config.palette.isMulticolor) defaultTint else accent
            }
            IconVisualStyle.COLOR_OS_15 -> {
                if (onTile && config.shape != IconContainerShape.NONE) Color.White
                else if (config.palette.isMulticolor) darken(defaultTint, 0.05f) else accent
            }
            IconVisualStyle.FROST_GLASS -> {
                if (onTile && config.shape != IconContainerShape.NONE) Color(0xFFF1F5F9)
                else if (config.palette.isMulticolor) lighten(defaultTint, 0.25f) else lighten(accent, 0.28f)
            }
            IconVisualStyle.DUOTONE_PRO -> {
                if (config.palette.isMulticolor) lighten(defaultTint, 0.22f) else lighten(accent, 0.24f)
            }
            IconVisualStyle.RETRO_CLAY -> {
                if (onTile && config.shape != IconContainerShape.NONE) Color(0xFFFDFBF7)
                else if (config.palette.isMulticolor) defaultTint else accent
            }
            IconVisualStyle.PIXEL_ART -> {
                if (onTile && config.shape != IconContainerShape.NONE) Color(0xFFF8FAFC)
                else if (config.palette.isMulticolor) defaultTint else lighten(accent, 0.25f)
            }
            IconVisualStyle.NEON_CYBERPUNK -> {
                val base = if (config.palette.isMulticolor) {
                    if (defaultTint == Color.White) accent else defaultTint
                } else accent
                lighten(base, 0.34f)
            }
            IconVisualStyle.LIQUID_GLASS -> {
                if (onTile && config.shape != IconContainerShape.NONE) Color.White.copy(alpha = 0.96f)
                else if (config.palette.isMulticolor) lighten(defaultTint, 0.18f) else lighten(accent, 0.22f)
            }
            IconVisualStyle.MONOCHROME_MINIMAL,
            IconVisualStyle.MINIMALISM -> {
                if (config.palette.isMulticolor) Color(0xFFE2E8F0)
                else lighten(accent, 0.18f)
            }
            IconVisualStyle.NOTHING_OS -> {
                if (config.palette.isMulticolor) Color(0xFFF5F5F5) else accent
            }
            IconVisualStyle.COLOR_MINIMAL -> {
                if (config.palette.isMulticolor) {
                    if (defaultTint == Color.White) accent else lighten(defaultTint, 0.14f)
                } else lighten(accent, 0.14f)
            }
        }
    }

    fun resolveShape(containerShape: IconContainerShape): Shape = when (containerShape) {
        IconContainerShape.SQUIRCLE -> RoundedCornerShape(percent = 30)
        IconContainerShape.CIRCLE -> CircleShape
        IconContainerShape.CAPSULE -> RoundedCornerShape(percent = 50)
        IconContainerShape.NONE -> RoundedCornerShape(0.dp)
    }

    fun resolveCornerFraction(containerShape: IconContainerShape): Float = when (containerShape) {
        IconContainerShape.SQUIRCLE -> 0.30f
        IconContainerShape.CIRCLE -> 0.50f
        IconContainerShape.CAPSULE -> 0.48f
        IconContainerShape.NONE -> 0.28f
    }

    fun lighten(color: Color, factor: Float): Color = Color(
        red = (color.red + (1f - color.red) * factor).coerceIn(0f, 1f),
        green = (color.green + (1f - color.green) * factor).coerceIn(0f, 1f),
        blue = (color.blue + (1f - color.blue) * factor).coerceIn(0f, 1f),
        alpha = color.alpha
    )

    fun darken(color: Color, factor: Float): Color = Color(
        red = (color.red * (1f - factor)).coerceIn(0f, 1f),
        green = (color.green * (1f - factor)).coerceIn(0f, 1f),
        blue = (color.blue * (1f - factor)).coerceIn(0f, 1f),
        alpha = color.alpha
    )
}

/**
 * Universal multi-layered icon container supporting all 9 ORETM visual styles:
 * 3D Volumetric, Neon Cyberpunk, Liquid Glass, Monochrome Minimal,
 * One UI 8, HyperOS 3, Pixel Art (16-bit), Minimalism, and Nothing OS (dot-matrix),
 * plus 4 container shapes (Squircle, Circle, Capsule, None) and real-time scaling.
 */
@Composable
fun OretmStyledIconTile(
    brandColor: Color,
    modifier: Modifier = Modifier,
    brandSecondary: Color = IconStyleEngine.darken(brandColor, 0.28f),
    baseSize: Dp = 36.dp,
    configOverride: OretmIconConfig? = null,
    content: @Composable (glyphTint: Color, isFilledTile: Boolean) -> Unit
) {
    val config = configOverride ?: LocalOretmIconConfig.current
    val scale = config.scale.coerceIn(0.80f, 1.25f)
    val tileHeight = baseSize * (0.94f + (scale - 1f) * 0.35f).coerceIn(0.84f, 1.12f)
    val tileWidth = when (config.shape) {
        IconContainerShape.CAPSULE -> tileHeight * 1.18f
        else -> tileHeight
    }

    val primary = IconStyleEngine.resolveBaseColor(brandColor, config)
    val secondary = IconStyleEngine.resolveSecondaryColor(brandSecondary, config)
    val topColor = IconStyleEngine.lighten(primary, 0.26f)
    val bottomColor = IconStyleEngine.darken(secondary, 0.20f)
    val isNone = config.shape == IconContainerShape.NONE
    val cornerFrac = when (config.style) {
        IconVisualStyle.PIXEL_ART -> 0.0f
        IconVisualStyle.ONE_UI_8 -> if (config.shape == IconContainerShape.SQUIRCLE) 0.36f else IconStyleEngine.resolveCornerFraction(config.shape)
        IconVisualStyle.HYPER_OS_3 -> if (config.shape == IconContainerShape.SQUIRCLE) 0.32f else IconStyleEngine.resolveCornerFraction(config.shape)
        IconVisualStyle.MACOS_TAHOE -> if (config.shape == IconContainerShape.SQUIRCLE) 0.24f else IconStyleEngine.resolveCornerFraction(config.shape)
        IconVisualStyle.HARMONY_OS_NEXT -> if (config.shape == IconContainerShape.SQUIRCLE) 0.34f else IconStyleEngine.resolveCornerFraction(config.shape)
        IconVisualStyle.COLOR_OS_15 -> if (config.shape == IconContainerShape.SQUIRCLE) 0.30f else IconStyleEngine.resolveCornerFraction(config.shape)
        IconVisualStyle.RETRO_CLAY -> if (config.shape == IconContainerShape.SQUIRCLE) 0.35f else IconStyleEngine.resolveCornerFraction(config.shape)
        IconVisualStyle.COLOR_MINIMAL -> if (config.shape == IconContainerShape.SQUIRCLE) 0.32f else IconStyleEngine.resolveCornerFraction(config.shape)
        else -> IconStyleEngine.resolveCornerFraction(config.shape)
    }

    val filledTileStyle = config.style == IconVisualStyle.VOLUME_3D ||
        config.style == IconVisualStyle.ONE_UI_8 ||
        config.style == IconVisualStyle.HYPER_OS_3 ||
        config.style == IconVisualStyle.PIXEL_ART ||
        config.style == IconVisualStyle.MACOS_TAHOE ||
        config.style == IconVisualStyle.HARMONY_OS_NEXT ||
        config.style == IconVisualStyle.COLOR_OS_15 ||
        config.style == IconVisualStyle.RETRO_CLAY

    val glyphTint = IconStyleEngine.resolveGlyphTint(
        defaultTint = primary,
        config = config,
        onTile = !isNone &&
            !IconStyleEngine.isOutlineMono(config.style) &&
            config.style != IconVisualStyle.NEON_CYBERPUNK &&
            config.style != IconVisualStyle.DUOTONE_PRO &&
            config.style != IconVisualStyle.COLOR_MINIMAL
    )

    Box(
        modifier = modifier.size(width = tileWidth, height = tileHeight),
        contentAlignment = Alignment.Center
    ) {
        if (!isNone) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val minSide = minOf(w, h)
                val rad = CornerRadius(minSide * cornerFrac, minSide * cornerFrac)
                val inset = if (config.shape == IconContainerShape.CAPSULE) minSide * 0.04f else w * 0.03f
                val bodySize = Size(w - inset * 2f, h - inset * 2f)
                val bodyTopLeft = Offset(inset, inset)

                when (config.style) {
                    IconVisualStyle.VOLUME_3D -> {
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.44f), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.58f),
                                radius = maxOf(w, h) * 0.62f
                            ),
                            topLeft = Offset(-w * 0.06f, 0f),
                            size = Size(w * 1.12f, h * 1.08f),
                            cornerRadius = CornerRadius(minSide * (cornerFrac + 0.08f))
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(topColor, primary, bottomColor)),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawOval(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.46f), Color.Transparent)
                            ),
                            topLeft = Offset(w * 0.10f, -h * 0.10f),
                            size = Size(w * 0.80f, h * 0.56f)
                        )
                        drawOval(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.18f))
                            ),
                            topLeft = Offset(w * 0.22f, h * 0.72f),
                            size = Size(w * 0.56f, h * 0.26f)
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.52f), Color.White.copy(alpha = 0.10f))
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.0.dp.toPx())
                        )
                    }

                    IconVisualStyle.ONE_UI_8 -> {
                        // Samsung One UI 8: superellipse soft pillow with saturated gradient & gentle relief
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.34f), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.56f),
                                radius = maxOf(w, h) * 0.58f
                            ),
                            topLeft = Offset(-w * 0.03f, h * 0.04f),
                            size = Size(w * 1.06f, h * 1.02f),
                            cornerRadius = CornerRadius(minSide * (cornerFrac + 0.04f))
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    IconStyleEngine.lighten(primary, 0.32f),
                                    primary,
                                    IconStyleEngine.darken(secondary, 0.08f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w * 0.85f, h)
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        // Soft domed top-left pillow highlight
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                                center = Offset(w * 0.36f, h * 0.24f),
                                radius = w * 0.48f
                            ),
                            topLeft = Offset(w * 0.06f, h * 0.02f),
                            size = Size(w * 0.88f, h * 0.54f)
                        )
                        // Subtle bottom pillow shadow
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f))
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.36f),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    }

                    IconVisualStyle.HYPER_OS_3 -> {
                        // Xiaomi HyperOS 3: hyper-glossy glass bezel, layered internal reflections
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    IconStyleEngine.lighten(primary, 0.38f),
                                    IconStyleEngine.lighten(primary, 0.08f),
                                    IconStyleEngine.darken(secondary, 0.14f)
                                )
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        // Inner glass prism diagonal glow
                        drawOval(
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.58f), Color.White.copy(alpha = 0.05f)),
                                start = Offset(0f, 0f),
                                end = Offset(w, h * 0.7f)
                            ),
                            topLeft = Offset(w * 0.06f, h * 0.03f),
                            size = Size(w * 0.88f, h * 0.42f)
                        )
                        // Secondary lower specular band
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.24f))
                            ),
                            topLeft = Offset(inset + w * 0.08f, h * 0.64f),
                            size = Size(bodySize.width - w * 0.16f, h * 0.26f),
                            cornerRadius = CornerRadius(minSide * 0.20f)
                        )
                        // Outer translucent glass rim
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.82f),
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.56f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h)
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.4.dp.toPx())
                        )
                        // Recessed inner bezel ring
                        val innerInset = inset + 2.2.dp.toPx()
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.22f),
                            topLeft = Offset(innerInset, innerInset),
                            size = Size(w - innerInset * 2f, h - innerInset * 2f),
                            cornerRadius = CornerRadius((minSide * cornerFrac - 2.dp.toPx()).coerceAtLeast(2f)),
                            style = Stroke(width = 0.7.dp.toPx())
                        )
                    }

                    IconVisualStyle.PIXEL_ART -> {
                        // Retro 16-bit crisp blocky tile with stepped corners & pixel highlight grid
                        val unit = (minSide / 8f).coerceAtLeast(2f)
                        // Hard 16-bit offset shadow
                        drawRect(
                            color = Color(0xFF07090F),
                            topLeft = Offset(unit * 0.9f, unit * 0.9f),
                            size = Size(w - unit * 1.1f, h - unit * 1.1f)
                        )
                        // Base solid pixel block
                        drawRect(
                            color = primary,
                            topLeft = Offset(unit * 0.4f, unit * 0.4f),
                            size = Size(w - unit * 1.3f, h - unit * 1.3f)
                        )
                        // Top + left bright bevel pixels
                        drawRect(
                            color = IconStyleEngine.lighten(primary, 0.36f),
                            topLeft = Offset(unit * 0.4f, unit * 0.4f),
                            size = Size(w - unit * 1.3f, unit * 0.85f)
                        )
                        drawRect(
                            color = IconStyleEngine.lighten(primary, 0.22f),
                            topLeft = Offset(unit * 0.4f, unit * 0.4f),
                            size = Size(unit * 0.75f, h - unit * 1.3f)
                        )
                        // Bottom + right dark bevel pixels
                        drawRect(
                            color = IconStyleEngine.darken(secondary, 0.34f),
                            topLeft = Offset(unit * 0.4f, h - unit * 1.75f),
                            size = Size(w - unit * 1.3f, unit * 0.85f)
                        )
                        drawRect(
                            color = IconStyleEngine.darken(secondary, 0.24f),
                            topLeft = Offset(w - unit * 1.65f, unit * 0.4f),
                            size = Size(unit * 0.75f, h - unit * 1.3f)
                        )
                        // Corner pixel notch dots for classic 16-bit look
                        val notch = Color(0xFF07090F).copy(alpha = 0.75f)
                        val ns = unit * 0.55f
                        drawRect(notch, Offset(unit * 0.4f, unit * 0.4f), Size(ns, ns))
                        drawRect(notch, Offset(w - unit * 0.9f - ns, unit * 0.4f), Size(ns, ns))
                        drawRect(notch, Offset(unit * 0.4f, h - unit * 0.9f - ns), Size(ns, ns))
                        drawRect(notch, Offset(w - unit * 0.9f - ns, h - unit * 0.9f - ns), Size(ns, ns))
                        // Subtle pixel grid line
                        drawRect(
                            color = Color.Black.copy(alpha = 0.38f),
                            topLeft = Offset(unit * 0.4f, unit * 0.4f),
                            size = Size(w - unit * 1.3f, h - unit * 1.3f),
                            style = Stroke(width = 1.0.dp.toPx())
                        )
                    }

                    IconVisualStyle.NEON_CYBERPUNK -> {
                        val neonBright = IconStyleEngine.lighten(primary, 0.32f)
                        drawRoundRect(
                            color = neonBright.copy(alpha = 0.22f),
                            topLeft = Offset(-1.5.dp.toPx(), -1.5.dp.toPx()),
                            size = Size(w + 3.dp.toPx(), h + 3.dp.toPx()),
                            cornerRadius = CornerRadius(minSide * (cornerFrac + 0.04f)),
                            style = Stroke(width = 3.2.dp.toPx())
                        )
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.28f), Color(0xFF060A14)),
                                center = Offset(w * 0.5f, h * 0.5f),
                                radius = maxOf(w, h) * 0.65f
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(listOf(neonBright, IconStyleEngine.lighten(secondary, 0.36f))),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    IconVisualStyle.LIQUID_GLASS -> {
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                listOf(primary.copy(alpha = 0.32f), secondary.copy(alpha = 0.18f))
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.06f),
                                    primary.copy(alpha = 0.18f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h)
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawOval(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.44f), Color.Transparent)
                            ),
                            topLeft = Offset(w * 0.08f, h * 0.02f),
                            size = Size(w * 0.66f, h * 0.34f)
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.72f),
                                    Color.White.copy(alpha = 0.16f),
                                    Color.White.copy(alpha = 0.45f)
                                )
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.15.dp.toPx())
                        )
                    }

                    IconVisualStyle.MONOCHROME_MINIMAL -> {
                        val mono = if (config.palette.isMulticolor) Color(0xFFCBD5E1) else primary
                        drawRoundRect(
                            color = mono.copy(alpha = 0.08f),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            color = mono.copy(alpha = 0.34f),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.0.dp.toPx())
                        )
                    }

                    IconVisualStyle.MINIMALISM -> {
                        // Ultra-clean thin geometric outline, zero fill, zero shadow
                        val line = if (config.palette.isMulticolor) Color(0xFFE2E8F0).copy(alpha = 0.65f) else primary.copy(alpha = 0.80f)
                        drawRoundRect(
                            color = line,
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    }

                    IconVisualStyle.NOTHING_OS -> {
                        // Pure matte black container + dot-matrix grid + signature red accent dot
                        drawRoundRect(
                            color = Color(0xFF0B0B0D),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        // Subtle monochrome dot-matrix grid inside container
                        val gridCount = 5
                        val dotColor = Color.White.copy(alpha = 0.16f)
                        val dotRadius = (minSide * 0.032f).coerceAtLeast(0.8f)
                        for (gx in 1 until gridCount) {
                            for (gy in 1 until gridCount) {
                                val dx = inset + (bodySize.width / gridCount) * gx
                                val dy = inset + (bodySize.height / gridCount) * gy
                                drawCircle(dotColor, radius = dotRadius, center = Offset(dx, dy))
                            }
                        }
                        // Crisp monochrome rim
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.38f),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.0.dp.toPx())
                        )
                        // Signature Nothing Red indicator dot
                        drawCircle(
                            color = IconStyleEngine.NOTHING_RED,
                            radius = (minSide * 0.085f).coerceAtLeast(2.2f),
                            center = Offset(w - inset - minSide * 0.19f, inset + minSide * 0.19f)
                        )
                    }

                    IconVisualStyle.MACOS_TAHOE -> {
                        // Deep glossy 3D tile with realistic ambient drop shadow, rich gradient, and top glass sheen
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.34f),
                            topLeft = Offset(inset, inset + h * 0.07f),
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    IconStyleEngine.lighten(primary, 0.36f),
                                    primary,
                                    IconStyleEngine.darken(secondary, 0.24f)
                                )
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        // Sharp curved glass lens highlight across upper half
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.56f), Color.White.copy(alpha = 0.06f))
                            ),
                            topLeft = Offset(inset + w * 0.04f, inset + h * 0.03f),
                            size = Size(bodySize.width - w * 0.08f, bodySize.height * 0.44f),
                            cornerRadius = CornerRadius(minSide * (cornerFrac * 0.85f))
                        )
                        // Rim light around Tahoe/Sequoia glass frame
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.80f), Color.White.copy(alpha = 0.16f))
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.25.dp.toPx())
                        )
                    }

                    IconVisualStyle.HARMONY_OS_NEXT -> {
                        // Smooth volumetric HarmonyOS Next tile with soft inner radial glow
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    IconStyleEngine.lighten(primary, 0.28f),
                                    secondary
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h)
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White.copy(alpha = 0.40f), Color.Transparent),
                                center = Offset(w * 0.50f, h * 0.38f),
                                radius = minSide * 0.50f
                            ),
                            center = Offset(w * 0.50f, h * 0.38f),
                            radius = minSide * 0.50f
                        )
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.18f)),
                                center = Offset(w * 0.50f, h * 0.42f),
                                radius = minSide * 0.65f
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.42f),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 0.9.dp.toPx())
                        )
                    }

                    IconVisualStyle.COLOR_OS_15 -> {
                        // Clean modern dual-layer contrast tile
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    IconStyleEngine.lighten(primary, 0.18f),
                                    IconStyleEngine.darken(primary, 0.16f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h)
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        // Diagonal second-layer accent wedge for unmistakable ColorOS 15 contrast
                        val innerPad = inset + minSide * 0.10f
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                                start = Offset(0f, 0f),
                                end = Offset(w * 0.85f, h * 0.85f)
                            ),
                            topLeft = Offset(innerPad, innerPad),
                            size = Size(w - innerPad * 2f, h - innerPad * 2f),
                            cornerRadius = CornerRadius(minSide * (cornerFrac * 0.72f))
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.34f),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.0.dp.toPx())
                        )
                    }

                    IconVisualStyle.FROST_GLASS -> {
                        // Translucent matte ice with crisp frosted border
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    primary.copy(alpha = 0.26f),
                                    Color.White.copy(alpha = 0.18f),
                                    secondary.copy(alpha = 0.22f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(w, h)
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.14f),
                            topLeft = Offset(inset + 1.5.dp.toPx(), inset + 1.5.dp.toPx()),
                            size = Size(bodySize.width - 3.dp.toPx(), bodySize.height - 3.dp.toPx()),
                            cornerRadius = CornerRadius(minSide * (cornerFrac * 0.90f))
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.78f), primary.copy(alpha = 0.40f))
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }

                    IconVisualStyle.DUOTONE_PRO -> {
                        // Two-tone vector: soft translucent primary wash + crisp inner stroke ring
                        drawRoundRect(
                            color = primary.copy(alpha = 0.20f),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawCircle(
                            color = secondary.copy(alpha = 0.26f),
                            radius = minSide * 0.30f,
                            center = Offset(w * 0.62f, h * 0.62f)
                        )
                        drawRoundRect(
                            color = primary.copy(alpha = 0.78f),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.35.dp.toPx())
                        )
                    }

                    IconVisualStyle.RETRO_CLAY -> {
                        // Soft matte 3D clay tile — gentle ambient shading, zero harsh white glare
                        val clayBase = IconStyleEngine.lighten(primary, 0.12f)
                        val clayEdgeDark = IconStyleEngine.darken(primary, 0.24f)
                        val clayTopSoft = IconStyleEngine.lighten(primary, 0.26f)
                        drawRoundRect(
                            color = clayEdgeDark.copy(alpha = 0.45f),
                            topLeft = Offset(inset, inset + h * 0.055f),
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(clayTopSoft, clayBase, clayEdgeDark)
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        val inner = inset + minSide * 0.09f
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
                            ),
                            topLeft = Offset(inner, inner),
                            size = Size(w - inner * 2f, (h - inner * 2f) * 0.65f),
                            cornerRadius = CornerRadius(minSide * (cornerFrac * 0.75f))
                        )
                    }

                    IconVisualStyle.COLOR_MINIMAL -> {
                        drawRoundRect(color = primary.copy(alpha = 0.08f), topLeft = bodyTopLeft, size = bodySize, cornerRadius = rad)
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.24f), secondary.copy(alpha = 0.08f), Color.Transparent),
                                center = Offset(w * 0.50f, h * 0.50f),
                                radius = minSide * 0.62f
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad
                        )
                        drawRoundRect(
                            brush = Brush.linearGradient(
                                colors = listOf(IconStyleEngine.lighten(primary, 0.22f).copy(alpha = 0.92f), secondary.copy(alpha = 0.85f))
                            ),
                            topLeft = bodyTopLeft,
                            size = bodySize,
                            cornerRadius = rad,
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                }

                // Shared tactile frosted glass/matte micro-texture & inner depth finishing pass
                val grainStep = (minSide / 5.5f).coerceAtLeast(5.5f)
                val grainRadius = (minSide * 0.015f).coerceIn(0.6f, 1.3f)
                var gx = inset + grainStep * 0.6f
                var colIdx = 0
                while (gx < w - inset - grainStep * 0.35f) {
                    var gy = inset + grainStep * (if (colIdx % 2 == 0) 0.55f else 0.95f)
                    var rowIdx = 0
                    while (gy < h - inset - grainStep * 0.35f) {
                        val isLightGrain = ((colIdx * 7 + rowIdx * 13) % 3) != 0
                        drawCircle(
                            color = if (isLightGrain) {
                                Color.White.copy(alpha = if (filledTileStyle) 0.065f else 0.045f)
                            } else {
                                Color.Black.copy(alpha = if (filledTileStyle) 0.055f else 0.03f)
                            },
                            radius = grainRadius,
                            center = Offset(gx, gy)
                        )
                        gy += grainStep
                        rowIdx++
                    }
                    gx += grainStep
                    colIdx++
                }

                // Subtle bottom inner shadow for recessed luxury depth
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color.Black.copy(alpha = if (filledTileStyle) 0.20f else 0.09f)
                        )
                    ),
                    topLeft = bodyTopLeft,
                    size = bodySize,
                    cornerRadius = rad
                )

                // Crisp micro bevel rim highlight (top specular edge -> subtle bottom edge)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (filledTileStyle) 0.44f else 0.26f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Black.copy(alpha = if (filledTileStyle) 0.16f else 0.06f)
                        )
                    ),
                    topLeft = bodyTopLeft,
                    size = bodySize,
                    cornerRadius = rad,
                    style = Stroke(width = 0.85.dp.toPx())
                )
            }
        } else if (config.style == IconVisualStyle.NEON_CYBERPUNK ||
            config.style == IconVisualStyle.VOLUME_3D ||
            config.style == IconVisualStyle.ONE_UI_8 ||
            config.style == IconVisualStyle.HYPER_OS_3 ||
            config.style == IconVisualStyle.MACOS_TAHOE ||
            config.style == IconVisualStyle.HARMONY_OS_NEXT ||
            config.style == IconVisualStyle.RETRO_CLAY ||
            config.style == IconVisualStyle.COLOR_MINIMAL
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val glowAlpha = if (config.style == IconVisualStyle.NEON_CYBERPUNK) 0.40f else 0.22f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(primary.copy(alpha = glowAlpha), Color.Transparent),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = minOf(size.width, size.height) * 0.52f
                    ),
                    radius = minOf(size.width, size.height) * 0.52f,
                    center = Offset(size.width / 2f, size.height / 2f)
                )
            }
        }

        content(
            glyphTint,
            !isNone && filledTileStyle
        )
    }
}
