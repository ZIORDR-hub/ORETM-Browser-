package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.BrowserSettings
import com.example.data.model.CardVisualStyle
import com.example.data.model.StartWallpaperPreset
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated iridescent shifting gradient border (cyan -> blue -> violet -> pink)
 * for search capsules, active Deep Search pills, and hero brand accents.
 * Automatically renders a subtle static border when [animated] is false.
 */
fun Modifier.iridescentShimmerBorder(
    enabled: Boolean,
    animated: Boolean,
    shape: Shape,
    borderWidth: Dp = 1.4.dp,
    alpha: Float = 0.85f
): Modifier = composed {
    if (!enabled) return@composed this

    val colors = listOf(
        Color(0xFF38BDF8).copy(alpha = alpha),
        Color(0xFF6366F1).copy(alpha = alpha),
        Color(0xFFC084FC).copy(alpha = alpha),
        Color(0xFFF472B6).copy(alpha = alpha * 0.9f),
        Color(0xFF38BDF8).copy(alpha = alpha)
    )

    if (!animated) {
        return@composed this.border(
            width = borderWidth,
            brush = Brush.linearGradient(colors),
            shape = shape
        )
    }

    val transition = rememberInfiniteTransition(label = "iridescent_border")
    val angleDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "iridescent_angle"
    )
    val rad = angleDeg * (PI / 180.0)
    val dx = cos(rad).toFloat()
    val dy = sin(rad).toFloat()

    this.border(
        width = borderWidth,
        brush = Brush.linearGradient(
            colors = colors,
            start = Offset(200f + dx * 220f, 40f + dy * 120f),
            end = Offset(200f - dx * 220f, 40f - dy * 120f)
        ),
        shape = shape
    )
}

/**
 * Subtle sweeping glossy sheen drawn across a hero card or logo pill when animated.
 */
fun Modifier.iridescentSheenOverlay(
    enabled: Boolean,
    animated: Boolean,
    cornerRadiusDp: Dp = 20.dp,
    alpha: Float = 0.14f
): Modifier = composed {
    if (!enabled || !animated) return@composed this

    val transition = rememberInfiniteTransition(label = "iridescent_sheen")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_progress"
    )

    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val startX = w * progress
        val brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                Color(0xFF7DD3FC).copy(alpha = alpha),
                Color.White.copy(alpha = alpha * 0.9f),
                Color(0xFFE879F9).copy(alpha = alpha * 0.8f),
                Color.Transparent
            ),
            start = Offset(startX - w * 0.25f, 0f),
            end = Offset(startX + w * 0.25f, h)
        )
        drawRoundRect(
            brush = brush,
            cornerRadius = CornerRadius(cornerRadiusDp.toPx(), cornerRadiusDp.toPx())
        )
    }
}

/**
 * Resolves truly translucent glass card color so Start Page wallpapers stay crisp and visible
 * beneath cards, widgets, and feed items.
 */
fun resolveGlassCardColor(
    visualStyle: CardVisualStyle,
    cardOpacity: Float,
    hasWallpaperOrDark: Boolean,
    surfaceFallback: Color,
    surfaceVariantFallback: Color
): Color {
    val opacity = cardOpacity.coerceIn(0.25f, 1.0f)
    return when (visualStyle) {
        CardVisualStyle.GLASS -> if (hasWallpaperOrDark) {
            Color(0xFF0E1420).copy(alpha = (0.52f * opacity).coerceIn(0.24f, 0.78f))
        } else {
            surfaceFallback.copy(alpha = (0.74f * opacity).coerceIn(0.36f, 0.92f))
        }
        CardVisualStyle.FILLED -> surfaceVariantFallback.copy(alpha = (0.78f * opacity).coerceIn(0.36f, 0.94f))
        CardVisualStyle.OUTLINED -> surfaceFallback.copy(alpha = (0.32f * opacity).coerceIn(0.16f, 0.68f))
    }
}

/**
 * Lightweight subtle glass rim for translucent surfaces.
 */
fun Modifier.subtleGlassRim(
    cornerRadiusDp: Dp = 20.dp,
    alpha: Float = 0.22f
): Modifier = this.drawWithContent {
    drawContent()
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = alpha),
                Color.White.copy(alpha = alpha * 0.25f)
            )
        ),
        cornerRadius = CornerRadius(cornerRadiusDp.toPx(), cornerRadiusDp.toPx()),
        style = Stroke(width = 0.8.dp.toPx())
    )
}

/**
 * Shared wallpaper backdrop rendered across Start Page, Tab Switcher, Search Results,
 * and Settings screens so user-selected wallpapers, blur, dim, and saturation stay unified.
 */
@Composable
fun OretmGlobalWallpaperBackdrop(
    settings: BrowserSettings,
    isIncognito: Boolean,
    modifier: Modifier = Modifier,
    extraDimFactor: Float = 1.0f
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (!isIncognito) {
            val allowBlur = !settings.optimizedModeEnabled && !settings.powerSavingEnabled &&
                settings.wallpaperBlurDp > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            val blurMod = remember(allowBlur, settings.wallpaperBlurDp) {
                if (allowBlur) Modifier.blur(settings.wallpaperBlurDp.coerceAtMost(18).dp) else Modifier
            }

            val colorFilter = remember(settings.wallpaperSaturation) {
                if (abs(settings.wallpaperSaturation - 1.0f) > 0.02f) {
                    val matrix = ColorMatrix().apply {
                        setToSaturation(settings.wallpaperSaturation.coerceIn(0.3f, 1.6f))
                    }
                    ColorFilter.colorMatrix(matrix)
                } else null
            }

            val hasCustomPhoto = remember(settings.customWallpaperPath) {
                settings.customWallpaperPath.isNotBlank() && File(settings.customWallpaperPath).exists()
            }
            val bundledRes = settings.wallpaperPreset.drawableResId

            if (hasCustomPhoto) {
                AsyncImage(
                    model = settings.customWallpaperPath,
                    contentDescription = "Фон экрана",
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                )
            } else if (bundledRes != null) {
                Image(
                    painter = painterResource(id = bundledRes),
                    contentDescription = settings.wallpaperPreset.displayName,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                )
            } else if (settings.wallpaperPreset != StartWallpaperPreset.CLEAN_THEME) {
                val gradientBrush = remember(settings.wallpaperPreset) {
                    Brush.linearGradient(settings.wallpaperPreset.colorStops.map { Color(it) })
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(gradientBrush)
                )
            }

            if (hasCustomPhoto || settings.wallpaperPreset != StartWallpaperPreset.CLEAN_THEME) {
                val ext = com.example.ui.theme.LocalOretmColors.current
                val baseScrim = ext.bgPrimary
                val isLightOverDarkDefault = !ext.isDark && !hasCustomPhoto && !settings.wallpaperPreset.isLightBackdrop
                val userDim = (settings.wallpaperDimAlpha * extraDimFactor).coerceIn(0.05f, 0.78f)
                val scrimBrush = remember(baseScrim, ext.isDark, isLightOverDarkDefault, userDim) {
                    val topAlpha = when {
                        isLightOverDarkDefault -> 0.86f
                        ext.isDark -> (userDim * 0.48f).coerceIn(0.04f, 0.48f)
                        else -> (userDim * 0.24f).coerceIn(0.04f, 0.30f)
                    }
                    val midAlpha = when {
                        isLightOverDarkDefault -> 0.92f
                        ext.isDark -> (userDim * 0.65f).coerceIn(0.06f, 0.62f)
                        else -> (userDim * 0.36f).coerceIn(0.06f, 0.42f)
                    }
                    val botAlpha = when {
                        isLightOverDarkDefault -> 0.96f
                        ext.isDark -> (userDim * 0.88f).coerceIn(0.10f, 0.78f)
                        else -> (userDim * 0.50f).coerceIn(0.10f, 0.56f)
                    }
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to baseScrim.copy(alpha = topAlpha),
                            0.40f to baseScrim.copy(alpha = midAlpha),
                            1.0f to baseScrim.copy(alpha = botAlpha)
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(scrimBrush)
                )
            }
        }
    }
}

