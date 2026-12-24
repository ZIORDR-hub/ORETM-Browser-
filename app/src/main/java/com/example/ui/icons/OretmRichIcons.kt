package com.example.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multi-layered, volumetric gradient vector icons with specular highlights
 * used across the enhanced Bottom Nav Bar, Start Page feed tabs, and Tools & Mini-Games sheet.
 * Zero Unicode emojis.
 */
object OretmRichIcons {

    @Composable
    fun LayeredHome(
        active: Boolean,
        modifier: Modifier = Modifier,
        size: Dp = 26.dp
    ) {
        val config = LocalOretmIconConfig.current
        val scaledSize = size * config.scale.coerceIn(0.82f, 1.22f)
        val primary = if (config.palette.isMulticolor) Color(0xFF3B82F6) else Color(config.palette.primaryHex)
        val secondary = if (config.palette.isMulticolor) Color(0xFF60A5FA) else Color(config.palette.secondaryHex)
        val style = config.style
        Canvas(modifier = modifier.requiredSize(scaledSize).aspectRatio(1f)) {
            val w = this.size.width
            val h = this.size.height
            val roof = Path().apply {
                moveTo(w * 0.13f, h * 0.45f)
                lineTo(w * 0.50f, h * 0.13f)
                lineTo(w * 0.87f, h * 0.45f)
                lineTo(w * 0.82f, h * 0.84f)
                quadraticTo(w * 0.82f, h * 0.89f, w * 0.74f, h * 0.89f)
                lineTo(w * 0.26f, h * 0.89f)
                quadraticTo(w * 0.18f, h * 0.89f, w * 0.18f, h * 0.84f)
                close()
            }
            when (style) {
                com.example.data.model.IconVisualStyle.NEON_CYBERPUNK -> {
                    val glow = IconStyleEngine.lighten(primary, 0.30f)
                    if (active) {
                        drawCircle(Brush.radialGradient(listOf(primary.copy(alpha = 0.42f), Color.Transparent), Offset(w * 0.5f, h * 0.52f), w * 0.56f), w * 0.56f, Offset(w * 0.5f, h * 0.52f))
                    }
                    drawPath(roof, primary.copy(alpha = if (active) 0.26f else 0.10f))
                    drawPath(roof, glow.copy(alpha = if (active) 1f else 0.72f), style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round))
                    drawRoundRect(glow, Offset(w * 0.42f, h * 0.60f), Size(w * 0.16f, h * 0.28f), CornerRadius(w * 0.06f), style = Stroke(1.3.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.MONOCHROME_MINIMAL -> {
                    val mono = if (active) Color.White else Color(0xFF94A3B8)
                    drawPath(roof, mono, style = Stroke(width = 1.7.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round))
                    drawRoundRect(mono, Offset(w * 0.42f, h * 0.62f), Size(w * 0.16f, h * 0.26f), CornerRadius(w * 0.05f), style = Stroke(1.3.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.MINIMALISM -> {
                    val mono = if (active) Color.White else Color(0xFF94A3B8)
                    drawPath(roof, mono, style = Stroke(width = 1.15.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round))
                    drawRoundRect(mono, Offset(w * 0.43f, h * 0.63f), Size(w * 0.14f, h * 0.25f), CornerRadius(w * 0.03f), style = Stroke(1.0.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.NOTHING_OS -> {
                    val mono = if (active) Color.White else Color(0xFFCBD5E1)
                    drawPath(roof, mono, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round))
                    drawRoundRect(mono, Offset(w * 0.42f, h * 0.62f), Size(w * 0.16f, h * 0.26f), CornerRadius(w * 0.04f), style = Stroke(1.2.dp.toPx()))
                    if (active) {
                        drawCircle(IconStyleEngine.NOTHING_RED, w * 0.085f, Offset(w * 0.50f, h * 0.42f))
                    }
                }
                com.example.data.model.IconVisualStyle.PIXEL_ART -> {
                    val pColor = if (active) primary else Color(0xFF94A3B8)
                    val p = w / 7f
                    drawRect(pColor, Offset(p * 3f, p * 0.6f), Size(p, p))
                    drawRect(pColor, Offset(p * 2f, p * 1.6f), Size(p * 3f, p))
                    drawRect(pColor, Offset(p * 1f, p * 2.6f), Size(p * 5f, p))
                    drawRect(IconStyleEngine.darken(pColor, 0.22f), Offset(p * 1.4f, p * 3.6f), Size(p * 4.2f, p * 2.6f))
                    drawRect(Color(0xFF0B0F19), Offset(p * 3f, p * 4.5f), Size(p, p * 1.7f))
                }
                com.example.data.model.IconVisualStyle.ONE_UI_8 -> {
                    if (active) {
                        drawPath(roof, Brush.linearGradient(listOf(IconStyleEngine.lighten(primary, 0.30f), primary, IconStyleEngine.darken(secondary, 0.10f))))
                        drawPath(roof, Color.White.copy(alpha = 0.42f), style = Stroke(width = 1.0.dp.toPx(), join = StrokeJoin.Round))
                        drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(w * 0.41f, h * 0.60f), Size(w * 0.18f, h * 0.28f), CornerRadius(w * 0.09f))
                    } else {
                        drawPath(roof, Color(0xFFCBD5E1).copy(alpha = 0.20f))
                        drawPath(roof, Color(0xFFE2E8F0), style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))
                    }
                }
                com.example.data.model.IconVisualStyle.HYPER_OS_3 -> {
                    if (active) {
                        drawPath(roof, Brush.verticalGradient(listOf(IconStyleEngine.lighten(primary, 0.38f), primary, IconStyleEngine.darken(primary, 0.22f))))
                        drawOval(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.56f), Color.Transparent)), Offset(w * 0.24f, h * 0.20f), Size(w * 0.52f, h * 0.30f))
                        drawPath(roof, Color.White.copy(alpha = 0.72f), style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round))
                        drawRoundRect(Color.White.copy(alpha = 0.82f), Offset(w * 0.41f, h * 0.60f), Size(w * 0.18f, h * 0.28f), CornerRadius(w * 0.08f))
                    } else {
                        drawPath(roof, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.24f), Color(0xFF64748B).copy(alpha = 0.16f))))
                        drawPath(roof, Color(0xFFF1F5F9), style = Stroke(width = 1.55.dp.toPx(), join = StrokeJoin.Round))
                    }
                }
                com.example.data.model.IconVisualStyle.LIQUID_GLASS -> {
                    drawPath(roof, Brush.linearGradient(listOf(Color.White.copy(alpha = if (active) 0.44f else 0.22f), primary.copy(alpha = if (active) 0.52f else 0.20f))))
                    drawPath(roof, Color.White.copy(alpha = if (active) 0.85f else 0.45f), style = Stroke(width = 1.3.dp.toPx(), join = StrokeJoin.Round))
                    drawRoundRect(Color.White.copy(alpha = if (active) 0.70f else 0.35f), Offset(w * 0.41f, h * 0.60f), Size(w * 0.18f, h * 0.28f), CornerRadius(w * 0.08f))
                }
                com.example.data.model.IconVisualStyle.VOLUME_3D -> {
                    if (active) {
                        drawCircle(Brush.radialGradient(listOf(primary.copy(alpha = 0.38f), Color.Transparent), Offset(w * 0.5f, h * 0.55f), w * 0.55f), w * 0.55f, Offset(w * 0.5f, h * 0.55f))
                        drawPath(roof, Brush.verticalGradient(listOf(secondary, primary, IconStyleEngine.darken(primary, 0.25f))))
                        drawPath(roof, Color.White.copy(alpha = 0.55f), style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round))
                        drawLine(Color.White.copy(alpha = 0.62f), Offset(w * 0.27f, h * 0.36f), Offset(w * 0.50f, h * 0.18f), 1.5.dp.toPx(), StrokeCap.Round)
                        drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.56f), Offset(w * 0.41f, h * 0.60f), Size(w * 0.18f, h * 0.28f), CornerRadius(w * 0.08f))
                        drawRoundRect(Color.White.copy(alpha = 0.38f), Offset(w * 0.44f, h * 0.63f), Size(w * 0.06f, h * 0.12f), CornerRadius(2.dp.toPx()))
                    } else {
                        drawPath(roof, Brush.verticalGradient(listOf(Color(0xFFCBD5E1).copy(alpha = 0.26f), Color(0xFF475569).copy(alpha = 0.22f))))
                        drawPath(roof, Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFF64748B))), style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round))
                        drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.42f, h * 0.62f), Size(w * 0.16f, h * 0.26f), CornerRadius(w * 0.06f), style = Stroke(width = 1.3.dp.toPx()))
                    }
                }
                com.example.data.model.IconVisualStyle.MACOS_TAHOE -> {
                    drawPath(roof, Brush.verticalGradient(listOf(IconStyleEngine.lighten(primary, 0.36f), primary, IconStyleEngine.darken(secondary, 0.24f))))
                    drawOval(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.56f), Color.Transparent)), Offset(w * 0.22f, h * 0.18f), Size(w * 0.56f, h * 0.28f))
                    drawPath(roof, Color.White.copy(alpha = if (active) 0.78f else 0.42f), style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round))
                    drawRoundRect(Color.White.copy(alpha = if (active) 0.90f else 0.55f), Offset(w * 0.41f, h * 0.60f), Size(w * 0.18f, h * 0.28f), CornerRadius(w * 0.08f))
                }
                com.example.data.model.IconVisualStyle.HARMONY_OS_NEXT -> {
                    drawPath(roof, Brush.radialGradient(listOf(IconStyleEngine.lighten(primary, 0.36f), primary, IconStyleEngine.darken(secondary, 0.12f)), Offset(w * 0.5f, h * 0.36f), w * 0.6f))
                    drawPath(roof, Color.White.copy(alpha = if (active) 0.55f else 0.32f), style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round))
                    drawRoundRect(Color.White.copy(alpha = if (active) 0.85f else 0.48f), Offset(w * 0.42f, h * 0.61f), Size(w * 0.16f, h * 0.27f), CornerRadius(w * 0.08f))
                }
                com.example.data.model.IconVisualStyle.COLOR_OS_15 -> {
                    drawPath(roof, primary.copy(alpha = if (active) 0.95f else 0.32f))
                    drawPath(roof, secondary.copy(alpha = if (active) 0.85f else 0.62f), style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
                    drawRoundRect(Color.White.copy(alpha = if (active) 0.92f else 0.56f), Offset(w * 0.41f, h * 0.60f), Size(w * 0.18f, h * 0.28f), CornerRadius(w * 0.07f))
                }
                com.example.data.model.IconVisualStyle.FROST_GLASS -> {
                    drawPath(roof, Brush.linearGradient(listOf(Color.White.copy(alpha = if (active) 0.34f else 0.18f), primary.copy(alpha = if (active) 0.30f else 0.14f))))
                    drawPath(roof, Color.White.copy(alpha = if (active) 0.78f else 0.45f), style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round))
                    drawRoundRect(Color.White.copy(alpha = if (active) 0.58f else 0.28f), Offset(w * 0.42f, h * 0.61f), Size(w * 0.16f, h * 0.27f), CornerRadius(w * 0.06f))
                }
                com.example.data.model.IconVisualStyle.DUOTONE_PRO -> {
                    drawPath(roof, primary.copy(alpha = if (active) 0.34f else 0.16f))
                    drawPath(roof, primary.copy(alpha = if (active) 0.95f else 0.68f), style = Stroke(width = 1.55.dp.toPx(), join = StrokeJoin.Round))
                    drawRoundRect(secondary.copy(alpha = if (active) 0.90f else 0.55f), Offset(w * 0.42f, h * 0.62f), Size(w * 0.16f, h * 0.26f), CornerRadius(w * 0.06f))
                }
                com.example.data.model.IconVisualStyle.RETRO_CLAY -> {
                    val clay = if (active) IconStyleEngine.lighten(primary, 0.12f) else Color(0xFF94A3B8)
                    drawPath(roof, Brush.verticalGradient(listOf(IconStyleEngine.lighten(clay, 0.22f), clay, IconStyleEngine.darken(clay, 0.24f))))
                    drawRoundRect(Color(0xFFFDFBF7).copy(alpha = if (active) 0.88f else 0.52f), Offset(w * 0.41f, h * 0.61f), Size(w * 0.18f, h * 0.27f), CornerRadius(w * 0.09f))
                }
                com.example.data.model.IconVisualStyle.COLOR_MINIMAL -> {
                    val strokeColor = if (active) primary else IconStyleEngine.lighten(primary, 0.12f).copy(alpha = 0.72f)
                    drawCircle(Brush.radialGradient(listOf(primary.copy(alpha = if (active) 0.26f else 0.12f), Color.Transparent)), w * 0.42f, Offset(w * 0.5f, h * 0.54f))
                    drawPath(roof, strokeColor, style = Stroke(width = 1.35.dp.toPx(), join = StrokeJoin.Round))
                    drawRoundRect(if (active) secondary else secondary.copy(alpha = 0.72f), Offset(w * 0.42f, h * 0.62f), Size(w * 0.16f, h * 0.26f), CornerRadius(w * 0.05f), style = Stroke(width = 1.2.dp.toPx()))
                }
            }
        }
    }

    @Composable
    fun LayeredGamepad(
        active: Boolean = false,
        modifier: Modifier = Modifier,
        size: Dp = 26.dp
    ) {
        val config = LocalOretmIconConfig.current
        val scaledSize = size * config.scale.coerceIn(0.82f, 1.22f)
        val primary = if (config.palette.isMulticolor) Color(0xFF6366F1) else Color(config.palette.primaryHex)
        val secondary = if (config.palette.isMulticolor) Color(0xFF38BDF8) else Color(config.palette.secondaryHex)
        val style = config.style
        Canvas(modifier = modifier.requiredSize(scaledSize).aspectRatio(1f)) {
            val w = this.size.width
            val h = this.size.height
            val body = Path().apply {
                moveTo(w * 0.26f, h * 0.28f)
                lineTo(w * 0.74f, h * 0.28f)
                cubicTo(w * 0.90f, h * 0.28f, w * 0.95f, h * 0.56f, w * 0.88f, h * 0.76f)
                cubicTo(w * 0.83f, h * 0.86f, w * 0.72f, h * 0.85f, w * 0.64f, h * 0.68f)
                lineTo(w * 0.59f, h * 0.63f)
                lineTo(w * 0.41f, h * 0.63f)
                lineTo(w * 0.36f, h * 0.68f)
                cubicTo(w * 0.28f, h * 0.85f, w * 0.17f, h * 0.86f, w * 0.12f, h * 0.76f)
                cubicTo(w * 0.05f, h * 0.56f, w * 0.10f, h * 0.28f, w * 0.26f, h * 0.28f)
                close()
            }
            when (style) {
                com.example.data.model.IconVisualStyle.NEON_CYBERPUNK -> {
                    val glow = IconStyleEngine.lighten(primary, 0.34f)
                    drawPath(body, primary.copy(alpha = 0.22f))
                    drawPath(body, glow, style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round))
                    drawCircle(glow, w * 0.06f, Offset(w * 0.69f, h * 0.40f))
                    drawCircle(Color(0xFFF472B6), w * 0.06f, Offset(w * 0.76f, h * 0.49f))
                    drawCircle(Color(0xFF34D399), w * 0.06f, Offset(w * 0.62f, h * 0.49f))
                }
                com.example.data.model.IconVisualStyle.MONOCHROME_MINIMAL -> {
                    val mono = Color(0xFFCBD5E1)
                    drawPath(body, mono, style = Stroke(width = 1.55.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(mono, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 1.6.dp.toPx(), StrokeCap.Round)
                    drawLine(mono, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 1.6.dp.toPx(), StrokeCap.Round)
                    drawCircle(mono, w * 0.05f, Offset(w * 0.69f, h * 0.44f))
                    drawCircle(mono, w * 0.05f, Offset(w * 0.69f, h * 0.56f))
                }
                com.example.data.model.IconVisualStyle.MINIMALISM -> {
                    val mono = Color(0xFFCBD5E1)
                    drawPath(body, mono, style = Stroke(width = 1.1.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(mono, Offset(w * 0.25f, h * 0.46f), Offset(w * 0.39f, h * 0.46f), 1.1.dp.toPx(), StrokeCap.Round)
                    drawLine(mono, Offset(w * 0.32f, h * 0.39f), Offset(w * 0.32f, h * 0.53f), 1.1.dp.toPx(), StrokeCap.Round)
                    drawCircle(mono, w * 0.045f, Offset(w * 0.69f, h * 0.44f), style = Stroke(1.0.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.NOTHING_OS -> {
                    val mono = Color(0xFFF5F5F5)
                    drawPath(body, mono, style = Stroke(width = 1.35.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(mono, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 1.5.dp.toPx(), StrokeCap.Round)
                    drawLine(mono, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 1.5.dp.toPx(), StrokeCap.Round)
                    drawCircle(IconStyleEngine.NOTHING_RED, w * 0.068f, Offset(w * 0.70f, h * 0.42f))
                    drawCircle(mono, w * 0.055f, Offset(w * 0.63f, h * 0.52f))
                }
                com.example.data.model.IconVisualStyle.PIXEL_ART -> {
                    val p = w / 8f
                    drawRect(primary, Offset(p * 1f, p * 2.2f), Size(p * 6f, p * 3.1f))
                    drawRect(IconStyleEngine.darken(primary, 0.26f), Offset(p * 1f, p * 4.7f), Size(p * 1.6f, p * 1.5f))
                    drawRect(IconStyleEngine.darken(primary, 0.26f), Offset(p * 5.4f, p * 4.7f), Size(p * 1.6f, p * 1.5f))
                    drawRect(Color.White, Offset(p * 2.2f, p * 3.3f), Size(p * 1.4f, p * 0.6f))
                    drawRect(Color.White, Offset(p * 2.6f, p * 2.9f), Size(p * 0.6f, p * 1.4f))
                    drawRect(Color(0xFF38BDF8), Offset(p * 5.2f, p * 3.0f), Size(p * 0.7f, p * 0.7f))
                    drawRect(Color(0xFFF472B6), Offset(p * 5.9f, p * 3.8f), Size(p * 0.7f, p * 0.7f))
                }
                com.example.data.model.IconVisualStyle.ONE_UI_8 -> {
                    drawPath(body, Brush.linearGradient(listOf(IconStyleEngine.lighten(primary, 0.30f), primary, IconStyleEngine.darken(secondary, 0.10f))))
                    drawPath(body, Color.White.copy(alpha = 0.38f), style = Stroke(width = 1.0.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(Color.White, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 2.1.dp.toPx(), StrokeCap.Round)
                    drawLine(Color.White, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 2.1.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color.White.copy(alpha = 0.90f), w * 0.055f, Offset(w * 0.69f, h * 0.40f))
                    drawCircle(Color(0xFFFDE047), w * 0.055f, Offset(w * 0.69f, h * 0.56f))
                }
                com.example.data.model.IconVisualStyle.HYPER_OS_3 -> {
                    drawPath(body, Brush.verticalGradient(listOf(IconStyleEngine.lighten(primary, 0.36f), primary, IconStyleEngine.darken(primary, 0.20f))))
                    drawLine(Color.White.copy(alpha = 0.78f), Offset(w * 0.28f, h * 0.33f), Offset(w * 0.72f, h * 0.33f), 1.4.dp.toPx(), StrokeCap.Round)
                    drawPath(body, Color.White.copy(alpha = 0.72f), style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(Color.White, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawLine(Color.White, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color(0xFF38BDF8), w * 0.06f, Offset(w * 0.69f, h * 0.40f))
                    drawCircle(Color(0xFF34D399), w * 0.06f, Offset(w * 0.62f, h * 0.50f))
                }
                com.example.data.model.IconVisualStyle.LIQUID_GLASS -> {
                    drawPath(body, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.34f), primary.copy(alpha = 0.28f))))
                    drawPath(body, Color.White.copy(alpha = 0.68f), style = Stroke(width = 1.3.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(Color.White, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 1.9.dp.toPx(), StrokeCap.Round)
                    drawLine(Color.White, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 1.9.dp.toPx(), StrokeCap.Round)
                    drawCircle(secondary, w * 0.055f, Offset(w * 0.69f, h * 0.40f))
                    drawCircle(Color.White, w * 0.055f, Offset(w * 0.69f, h * 0.57f))
                }
                com.example.data.model.IconVisualStyle.VOLUME_3D -> {
                    val grad = Brush.linearGradient(listOf(IconStyleEngine.lighten(primary, 0.22f), IconStyleEngine.darken(primary, 0.24f)))
                    drawPath(body, grad)
                    drawPath(body, Color.White.copy(alpha = 0.52f), style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(Color.White.copy(alpha = 0.52f), Offset(w * 0.28f, h * 0.34f), Offset(w * 0.70f, h * 0.34f), 1.2.dp.toPx(), StrokeCap.Round)
                    val padColor = Color(0xFFF1F5F9)
                    drawLine(padColor, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 2.1.dp.toPx(), StrokeCap.Round)
                    drawLine(padColor, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 2.1.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color(0xFF38BDF8), w * 0.058f, Offset(w * 0.69f, h * 0.40f))
                    drawCircle(Color(0xFFF472B6), w * 0.058f, Offset(w * 0.76f, h * 0.49f))
                    drawCircle(Color(0xFF34D399), w * 0.058f, Offset(w * 0.62f, h * 0.49f))
                    drawCircle(Color(0xFFFBBF24), w * 0.058f, Offset(w * 0.69f, h * 0.57f))
                }
                com.example.data.model.IconVisualStyle.MACOS_TAHOE -> {
                    drawPath(body, Brush.verticalGradient(listOf(IconStyleEngine.lighten(primary, 0.34f), primary, IconStyleEngine.darken(secondary, 0.22f))))
                    drawPath(body, Color.White.copy(alpha = 0.72f), style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(Color.White, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawLine(Color.White, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color.White.copy(alpha = 0.92f), w * 0.058f, Offset(w * 0.69f, h * 0.40f))
                    drawCircle(Color.White.copy(alpha = 0.70f), w * 0.058f, Offset(w * 0.69f, h * 0.56f))
                }
                com.example.data.model.IconVisualStyle.HARMONY_OS_NEXT -> {
                    drawPath(body, Brush.radialGradient(listOf(IconStyleEngine.lighten(primary, 0.32f), primary, IconStyleEngine.darken(secondary, 0.14f)), Offset(w * 0.5f, h * 0.42f), w * 0.56f))
                    drawPath(body, Color.White.copy(alpha = 0.46f), style = Stroke(width = 1.0.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(Color.White, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawLine(Color.White, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color(0xFFFDE047), w * 0.055f, Offset(w * 0.69f, h * 0.40f))
                    drawCircle(Color.White.copy(alpha = 0.90f), w * 0.055f, Offset(w * 0.69f, h * 0.56f))
                }
                com.example.data.model.IconVisualStyle.COLOR_OS_15 -> {
                    drawPath(body, primary.copy(alpha = 0.92f))
                    drawPath(body, secondary.copy(alpha = 0.85f), style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(Color.White, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawLine(Color.White, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color.White, w * 0.055f, Offset(w * 0.69f, h * 0.42f))
                    drawCircle(secondary, w * 0.055f, Offset(w * 0.69f, h * 0.55f))
                }
                com.example.data.model.IconVisualStyle.FROST_GLASS -> {
                    drawPath(body, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.30f), primary.copy(alpha = 0.24f))))
                    drawPath(body, Color.White.copy(alpha = 0.72f), style = Stroke(width = 1.25.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(Color(0xFFF1F5F9), Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 1.8.dp.toPx(), StrokeCap.Round)
                    drawLine(Color(0xFFF1F5F9), Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 1.8.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color.White.copy(alpha = 0.85f), w * 0.055f, Offset(w * 0.69f, h * 0.44f))
                }
                com.example.data.model.IconVisualStyle.DUOTONE_PRO -> {
                    drawPath(body, primary.copy(alpha = 0.30f))
                    drawPath(body, primary, style = Stroke(width = 1.55.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(secondary, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawLine(secondary, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 2.0.dp.toPx(), StrokeCap.Round)
                    drawCircle(secondary, w * 0.058f, Offset(w * 0.69f, h * 0.42f))
                    drawCircle(primary, w * 0.058f, Offset(w * 0.69f, h * 0.56f))
                }
                com.example.data.model.IconVisualStyle.RETRO_CLAY -> {
                    val clay = IconStyleEngine.lighten(primary, 0.12f)
                    drawPath(body, Brush.verticalGradient(listOf(IconStyleEngine.lighten(clay, 0.22f), clay, IconStyleEngine.darken(clay, 0.24f))))
                    drawLine(Color(0xFFFDFBF7), Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 2.1.dp.toPx(), StrokeCap.Round)
                    drawLine(Color(0xFFFDFBF7), Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 2.1.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color(0xFFFDFBF7), w * 0.055f, Offset(w * 0.69f, h * 0.42f))
                    drawCircle(Color(0xFFE7DFD3), w * 0.055f, Offset(w * 0.69f, h * 0.56f))
                }
                com.example.data.model.IconVisualStyle.COLOR_MINIMAL -> {
                    drawCircle(Brush.radialGradient(listOf(primary.copy(alpha = 0.20f), Color.Transparent)), w * 0.46f, Offset(w * 0.5f, h * 0.5f))
                    drawPath(body, primary, style = Stroke(width = 1.35.dp.toPx(), join = StrokeJoin.Round))
                    drawLine(secondary, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), 1.55.dp.toPx(), StrokeCap.Round)
                    drawLine(secondary, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.32f, h * 0.54f), 1.55.dp.toPx(), StrokeCap.Round)
                    drawCircle(Color(0xFF10B981), w * 0.052f, Offset(w * 0.69f, h * 0.42f))
                    drawCircle(Color(0xFFF59E0B), w * 0.052f, Offset(w * 0.69f, h * 0.56f))
                }
            }
        }
    }

    @Composable
    fun LayeredProfile(
        active: Boolean = false,
        modifier: Modifier = Modifier,
        size: Dp = 26.dp
    ) {
        val config = LocalOretmIconConfig.current
        val scaledSize = size * config.scale.coerceIn(0.82f, 1.22f)
        val primary = if (config.palette.isMulticolor) Color(0xFF38BDF8) else Color(config.palette.primaryHex)
        val secondary = if (config.palette.isMulticolor) Color(0xFF6366F1) else Color(config.palette.secondaryHex)
        val style = config.style
        Canvas(modifier = modifier.requiredSize(scaledSize).aspectRatio(1f)) {
            val w = this.size.width
            val h = this.size.height
            val shoulders = Path().apply {
                moveTo(w * 0.19f, h * 0.82f)
                cubicTo(w * 0.19f, h * 0.57f, w * 0.81f, h * 0.57f, w * 0.81f, h * 0.82f)
                quadraticTo(w * 0.50f, h * 0.90f, w * 0.19f, h * 0.82f)
                close()
            }
            when (style) {
                com.example.data.model.IconVisualStyle.NEON_CYBERPUNK -> {
                    val glow = IconStyleEngine.lighten(primary, 0.34f)
                    drawCircle(primary.copy(alpha = 0.24f), w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(glow, w * 0.18f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.7.dp.toPx()))
                    drawPath(shoulders, primary.copy(alpha = 0.18f))
                    drawPath(shoulders, glow, style = Stroke(1.7.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.MONOCHROME_MINIMAL -> {
                    val mono = Color(0xFFCBD5E1)
                    drawCircle(mono, w * 0.17f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.6.dp.toPx()))
                    drawPath(shoulders, mono, style = Stroke(1.6.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.MINIMALISM -> {
                    val mono = Color(0xFFCBD5E1)
                    drawCircle(mono, w * 0.165f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.1.dp.toPx()))
                    drawPath(shoulders, mono, style = Stroke(1.1.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.NOTHING_OS -> {
                    val mono = Color(0xFFF5F5F5)
                    drawCircle(mono, w * 0.17f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.35.dp.toPx()))
                    drawPath(shoulders, mono, style = Stroke(1.35.dp.toPx()))
                    drawCircle(IconStyleEngine.NOTHING_RED, w * 0.068f, Offset(w * 0.72f, h * 0.24f))
                }
                com.example.data.model.IconVisualStyle.PIXEL_ART -> {
                    val p = w / 7f
                    drawRect(primary, Offset(p * 2.2f, p * 1.1f), Size(p * 2.6f, p * 2.4f))
                    drawRect(IconStyleEngine.darken(primary, 0.20f), Offset(p * 1.2f, p * 4.0f), Size(p * 4.6f, p * 2.0f))
                    drawRect(Color.White.copy(alpha = 0.65f), Offset(p * 2.5f, p * 1.4f), Size(p * 0.7f, p * 0.7f))
                }
                com.example.data.model.IconVisualStyle.ONE_UI_8 -> {
                    val baseBrush = Brush.linearGradient(listOf(IconStyleEngine.lighten(primary, 0.32f), primary, secondary))
                    drawCircle(baseBrush, w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(Color.White.copy(alpha = 0.44f), w * 0.065f, Offset(w * 0.44f, h * 0.28f))
                    drawPath(shoulders, baseBrush)
                    drawPath(shoulders, Color.White.copy(alpha = 0.35f), style = Stroke(width = 0.9.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.HYPER_OS_3 -> {
                    val baseBrush = Brush.verticalGradient(listOf(IconStyleEngine.lighten(primary, 0.36f), primary, IconStyleEngine.darken(secondary, 0.16f)))
                    drawCircle(baseBrush, w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(Color.White.copy(alpha = 0.65f), w * 0.065f, Offset(w * 0.43f, h * 0.27f))
                    drawCircle(Color.White.copy(alpha = 0.70f), w * 0.18f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.0.dp.toPx()))
                    drawPath(shoulders, baseBrush)
                    drawPath(shoulders, Color.White.copy(alpha = 0.68f), style = Stroke(width = 1.0.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.LIQUID_GLASS -> {
                    drawCircle(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f), primary.copy(alpha = 0.30f))), w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(Color.White.copy(alpha = 0.72f), w * 0.18f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.2.dp.toPx()))
                    drawPath(shoulders, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.34f), primary.copy(alpha = 0.26f))))
                    drawPath(shoulders, Color.White.copy(alpha = 0.65f), style = Stroke(1.2.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.VOLUME_3D -> {
                    val baseBrush = Brush.linearGradient(listOf(primary, secondary))
                    drawCircle(Brush.radialGradient(listOf(primary.copy(alpha = 0.38f), Color.Transparent), Offset(w * 0.5f, h * 0.5f), w * 0.48f), w * 0.48f, Offset(w * 0.5f, h * 0.5f))
                    drawCircle(baseBrush, w * 0.175f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(Color.White.copy(alpha = 0.52f), w * 0.06f, Offset(w * 0.44f, h * 0.28f))
                    drawPath(shoulders, baseBrush)
                    drawPath(shoulders, Color.White.copy(alpha = 0.35f), style = Stroke(width = 1.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.MACOS_TAHOE -> {
                    val baseBrush = Brush.verticalGradient(listOf(IconStyleEngine.lighten(primary, 0.34f), primary, IconStyleEngine.darken(secondary, 0.22f)))
                    drawCircle(baseBrush, w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(Color.White.copy(alpha = 0.68f), w * 0.065f, Offset(w * 0.44f, h * 0.27f))
                    drawCircle(Color.White.copy(alpha = 0.72f), w * 0.18f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.0.dp.toPx()))
                    drawPath(shoulders, baseBrush)
                    drawPath(shoulders, Color.White.copy(alpha = 0.70f), style = Stroke(width = 1.0.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.HARMONY_OS_NEXT -> {
                    val baseBrush = Brush.radialGradient(listOf(IconStyleEngine.lighten(primary, 0.36f), primary, secondary), Offset(w * 0.48f, h * 0.32f), w * 0.55f)
                    drawCircle(baseBrush, w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawPath(shoulders, baseBrush)
                    drawPath(shoulders, Color.White.copy(alpha = 0.42f), style = Stroke(width = 0.9.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.COLOR_OS_15 -> {
                    drawCircle(primary, w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(secondary, w * 0.18f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.2.dp.toPx()))
                    drawPath(shoulders, primary.copy(alpha = 0.92f))
                    drawPath(shoulders, secondary, style = Stroke(width = 1.2.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.FROST_GLASS -> {
                    drawCircle(Color.White.copy(alpha = 0.26f), w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(Color.White.copy(alpha = 0.78f), w * 0.18f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.2.dp.toPx()))
                    drawPath(shoulders, primary.copy(alpha = 0.26f))
                    drawPath(shoulders, Color.White.copy(alpha = 0.75f), style = Stroke(1.2.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.DUOTONE_PRO -> {
                    drawCircle(primary.copy(alpha = 0.30f), w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawCircle(primary, w * 0.18f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.5.dp.toPx()))
                    drawPath(shoulders, secondary.copy(alpha = 0.36f))
                    drawPath(shoulders, primary, style = Stroke(1.5.dp.toPx()))
                }
                com.example.data.model.IconVisualStyle.RETRO_CLAY -> {
                    val clay = IconStyleEngine.lighten(primary, 0.12f)
                    val baseBrush = Brush.verticalGradient(listOf(IconStyleEngine.lighten(clay, 0.24f), clay, IconStyleEngine.darken(clay, 0.24f)))
                    drawCircle(baseBrush, w * 0.18f, Offset(w * 0.50f, h * 0.34f))
                    drawPath(shoulders, baseBrush)
                }
                com.example.data.model.IconVisualStyle.COLOR_MINIMAL -> {
                    drawCircle(Brush.radialGradient(listOf(primary.copy(alpha = 0.22f), Color.Transparent)), w * 0.44f, Offset(w * 0.50f, h * 0.52f))
                    drawCircle(primary, w * 0.175f, Offset(w * 0.50f, h * 0.34f), style = Stroke(1.35.dp.toPx()))
                    drawPath(shoulders, secondary, style = Stroke(1.35.dp.toPx()))
                }
            }
        }
    }

    @Composable
    fun ToolIconBadge(
        kind: RichToolKind,
        modifier: Modifier = Modifier,
        size: Dp = 44.dp
    ) {
        val (topColor, bottomColor) = when (kind) {
            RichToolKind.STARFALL -> Color(0xFFFBBF24) to Color(0xFFD97706)
            RichToolKind.RADIO -> Color(0xFFF472B6) to Color(0xFFBE185D)
            RichToolKind.WORLD_TV -> Color(0xFF38BDF8) to Color(0xFF0369A1)
            RichToolKind.CURRENCY -> Color(0xFF34D399) to Color(0xFF047857)
            RichToolKind.VPN -> Color(0xFF818CF8) to Color(0xFF4338CA)
            RichToolKind.SCANNER -> Color(0xFF4ADE80) to Color(0xFF15803D)
            RichToolKind.EXPLORER -> Color(0xFFFB923C) to Color(0xFFC2410C)
            RichToolKind.WIDGETS -> Color(0xFF60A5FA) to Color(0xFF1D4ED8)
            RichToolKind.THEMES -> Color(0xFFA78BFA) to Color(0xFF6D28D9)
            RichToolKind.TRANSLATE -> Color(0xFF2DD4BF) to Color(0xFF0F766E)
            RichToolKind.QR_SCANNER -> Color(0xFF38BDF8) to Color(0xFF1E40AF)
            RichToolKind.CALCULATOR -> Color(0xFFC084FC) to Color(0xFF7E22CE)
            RichToolKind.NOTES -> Color(0xFFFDE047) to Color(0xFFCA8A04)
            RichToolKind.READER -> Color(0xFF7DD3FC) to Color(0xFF0284C7)
            RichToolKind.PASSWORDS -> Color(0xFFFB7185) to Color(0xFFBE123C)
            RichToolKind.SPEEDTEST -> Color(0xFF22D3EE) to Color(0xFF0E7490)
            RichToolKind.PASSWORD_GEN -> Color(0xFFA855F7) to Color(0xFF581C87)
            RichToolKind.SCREENSHOT -> Color(0xFF34D399) to Color(0xFF065F46)
            RichToolKind.TIMER -> Color(0xFFFB923C) to Color(0xFF9A3412)
            RichToolKind.QR_GENERATOR -> Color(0xFF60A5FA) to Color(0xFF1E3A8A)
            RichToolKind.UNIT_CONVERTER -> Color(0xFFE879F9) to Color(0xFF86198F)
            RichToolKind.GEOGRAPHY -> Color(0xFF2DD4BF) to Color(0xFF047857)
        }
        OretmStyledIconTile(
            brandColor = topColor,
            brandSecondary = bottomColor,
            modifier = modifier,
            baseSize = size
        ) { fg, _ ->
        Canvas(modifier = Modifier.requiredSize(size * 0.88f).aspectRatio(1f)) {
            val w = this.size.width
            val h = this.size.height
            val fgSoft = fg.copy(alpha = 0.72f)
            val st = Stroke(width = (w * 0.055f).coerceAtLeast(1.4.dp.toPx()), cap = StrokeCap.Round, join = StrokeJoin.Round)

            when (kind) {
                RichToolKind.STARFALL -> {
                    val star = Path()
                    val cx = w * 0.50f
                    val cy = h * 0.52f
                    for (i in 0 until 10) {
                        val r = if (i % 2 == 0) w * 0.27f else w * 0.12f
                        val a = Math.toRadians((-90 + i * 36).toDouble())
                        val x = cx + (r * cos(a)).toFloat()
                        val y = cy + (r * sin(a)).toFloat()
                        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
                    }
                    star.close()
                    drawPath(star, fg)
                    drawCircle(Color(0xFFFEF3C7), w * 0.05f, Offset(w * 0.76f, h * 0.26f))
                    drawLine(fgSoft, Offset(w * 0.20f, h * 0.76f), Offset(w * 0.34f, h * 0.64f), 1.6.dp.toPx(), StrokeCap.Round)
                }
                RichToolKind.RADIO -> {
                    drawLine(fg, Offset(w * 0.28f, h * 0.40f), Offset(w * 0.68f, h * 0.24f), st.width, StrokeCap.Round)
                    drawRoundRect(fg.copy(alpha = 0.26f), Offset(w * 0.20f, h * 0.38f), Size(w * 0.60f, h * 0.38f), CornerRadius(w * 0.09f))
                    drawRoundRect(fg, Offset(w * 0.20f, h * 0.38f), Size(w * 0.60f, h * 0.38f), CornerRadius(w * 0.09f), style = st)
                    drawCircle(fg, w * 0.095f, Offset(w * 0.36f, h * 0.57f))
                    drawLine(fg, Offset(w * 0.54f, h * 0.50f), Offset(w * 0.70f, h * 0.50f), st.width * 0.8f, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.54f, h * 0.63f), Offset(w * 0.70f, h * 0.63f), st.width * 0.8f, StrokeCap.Round)
                }
                RichToolKind.WORLD_TV -> {
                    drawRoundRect(fg.copy(alpha = 0.24f), Offset(w * 0.18f, h * 0.28f), Size(w * 0.64f, h * 0.44f), CornerRadius(w * 0.09f))
                    drawRoundRect(fg, Offset(w * 0.18f, h * 0.28f), Size(w * 0.64f, h * 0.44f), CornerRadius(w * 0.09f), style = st)
                    drawLine(fg, Offset(w * 0.36f, h * 0.78f), Offset(w * 0.64f, h * 0.78f), st.width, StrokeCap.Round)
                    val play = Path().apply {
                        moveTo(w * 0.43f, h * 0.40f)
                        lineTo(w * 0.62f, h * 0.50f)
                        lineTo(w * 0.43f, h * 0.60f)
                        close()
                    }
                    drawPath(play, fg)
                }
                RichToolKind.CURRENCY -> {
                    drawCircle(fg.copy(alpha = 0.22f), w * 0.28f, Offset(w * 0.5f, h * 0.5f))
                    drawArc(fg, 40f, 280f, false, Offset(w * 0.28f, h * 0.25f), Size(w * 0.44f, h * 0.50f), style = st)
                    drawLine(fg, Offset(w * 0.24f, h * 0.46f), Offset(w * 0.56f, h * 0.46f), st.width * 0.9f, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.24f, h * 0.57f), Offset(w * 0.56f, h * 0.57f), st.width * 0.9f, StrokeCap.Round)
                }
                RichToolKind.VPN -> {
                    val shield = Path().apply {
                        moveTo(w * 0.50f, h * 0.18f)
                        lineTo(w * 0.78f, h * 0.29f)
                        lineTo(w * 0.78f, h * 0.52f)
                        cubicTo(w * 0.78f, h * 0.70f, w * 0.64f, h * 0.80f, w * 0.50f, h * 0.85f)
                        cubicTo(w * 0.36f, h * 0.80f, w * 0.22f, h * 0.70f, w * 0.22f, h * 0.52f)
                        lineTo(w * 0.22f, h * 0.29f)
                        close()
                    }
                    drawPath(shield, fg.copy(alpha = 0.24f))
                    drawPath(shield, fg, style = st)
                    drawCircle(fg, w * 0.08f, Offset(w * 0.50f, h * 0.45f))
                    drawLine(fg, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.50f, h * 0.68f), st.width, StrokeCap.Round)
                }
                RichToolKind.SCANNER -> {
                    drawCircle(fg.copy(alpha = 0.20f), w * 0.30f, Offset(w * 0.5f, h * 0.5f))
                    drawCircle(fg, w * 0.30f, Offset(w * 0.5f, h * 0.5f), style = st)
                    drawCircle(fgSoft, w * 0.17f, Offset(w * 0.5f, h * 0.5f), style = Stroke(width = 1.2.dp.toPx()))
                    drawLine(fg, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.72f, h * 0.29f), st.width, StrokeCap.Round)
                    drawCircle(fg, w * 0.055f, Offset(w * 0.5f, h * 0.5f))
                }
                RichToolKind.EXPLORER -> {
                    val folder = Path().apply {
                        moveTo(w * 0.18f, h * 0.32f)
                        lineTo(w * 0.42f, h * 0.32f)
                        lineTo(w * 0.49f, h * 0.40f)
                        lineTo(w * 0.82f, h * 0.40f)
                        lineTo(w * 0.82f, h * 0.74f)
                        lineTo(w * 0.18f, h * 0.74f)
                        close()
                    }
                    drawPath(folder, fg.copy(alpha = 0.28f))
                    drawPath(folder, fg, style = st)
                    drawLine(fgSoft, Offset(w * 0.26f, h * 0.52f), Offset(w * 0.74f, h * 0.52f), 1.4.dp.toPx(), StrokeCap.Round)
                }
                RichToolKind.WIDGETS -> {
                    val r = CornerRadius(w * 0.07f)
                    drawRoundRect(fg, Offset(w * 0.20f, h * 0.20f), Size(w * 0.26f, h * 0.26f), r)
                    drawRoundRect(fgSoft, Offset(w * 0.54f, h * 0.20f), Size(w * 0.26f, h * 0.26f), r)
                    drawRoundRect(fgSoft, Offset(w * 0.20f, h * 0.54f), Size(w * 0.26f, h * 0.26f), r)
                    drawRoundRect(fg, Offset(w * 0.54f, h * 0.54f), Size(w * 0.26f, h * 0.26f), r, style = st)
                }
                RichToolKind.THEMES -> {
                    drawCircle(fg.copy(alpha = 0.22f), w * 0.30f, Offset(w * 0.5f, h * 0.5f))
                    drawCircle(fg, w * 0.30f, Offset(w * 0.5f, h * 0.5f), style = st)
                    drawCircle(Color(0xFFFDE047), w * 0.06f, Offset(w * 0.38f, h * 0.42f))
                    drawCircle(Color(0xFF34D399), w * 0.06f, Offset(w * 0.54f, h * 0.34f))
                    drawCircle(Color(0xFFF472B6), w * 0.06f, Offset(w * 0.65f, h * 0.49f))
                    drawCircle(fg, w * 0.065f, Offset(w * 0.48f, h * 0.64f))
                }
                RichToolKind.TRANSLATE -> {
                    drawLine(fg, Offset(w * 0.22f, h * 0.34f), Offset(w * 0.48f, h * 0.34f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.35f, h * 0.22f), Offset(w * 0.35f, h * 0.34f), st.width, StrokeCap.Round)
                    val curve = Path().apply {
                        moveTo(w * 0.25f, h * 0.34f)
                        cubicTo(w * 0.28f, h * 0.49f, w * 0.36f, h * 0.56f, w * 0.45f, h * 0.59f)
                        moveTo(w * 0.44f, h * 0.34f)
                        cubicTo(w * 0.41f, h * 0.48f, w * 0.33f, h * 0.56f, w * 0.23f, h * 0.60f)
                    }
                    drawPath(curve, fg, style = st)
                    val letterA = Path().apply {
                        moveTo(w * 0.52f, h * 0.78f)
                        lineTo(w * 0.66f, h * 0.44f)
                        lineTo(w * 0.80f, h * 0.78f)
                    }
                    drawPath(letterA, fg, style = st)
                    drawLine(fg, Offset(w * 0.57f, h * 0.67f), Offset(w * 0.75f, h * 0.67f), st.width, StrokeCap.Round)
                }
                RichToolKind.QR_SCANNER -> {
                    val corners = Path().apply {
                        moveTo(w * 0.22f, h * 0.36f); lineTo(w * 0.22f, h * 0.22f); lineTo(w * 0.36f, h * 0.22f)
                        moveTo(w * 0.64f, h * 0.22f); lineTo(w * 0.78f, h * 0.22f); lineTo(w * 0.78f, h * 0.36f)
                        moveTo(w * 0.78f, h * 0.64f); lineTo(w * 0.78f, h * 0.78f); lineTo(w * 0.64f, h * 0.78f)
                        moveTo(w * 0.36f, h * 0.78f); lineTo(w * 0.22f, h * 0.78f); lineTo(w * 0.22f, h * 0.64f)
                    }
                    drawPath(corners, fg, style = st)
                    drawLine(Color(0xFF7DD3FC), Offset(w * 0.26f, h * 0.50f), Offset(w * 0.74f, h * 0.50f), st.width, StrokeCap.Round)
                    drawRoundRect(fg, Offset(w * 0.34f, h * 0.32f), Size(w * 0.12f, h * 0.12f), CornerRadius(2.dp.toPx()))
                    drawRoundRect(fg, Offset(w * 0.54f, h * 0.32f), Size(w * 0.12f, h * 0.12f), CornerRadius(2.dp.toPx()))
                }
                RichToolKind.CALCULATOR -> {
                    drawRoundRect(fg.copy(alpha = 0.22f), Offset(w * 0.24f, h * 0.18f), Size(w * 0.52f, h * 0.64f), CornerRadius(w * 0.08f))
                    drawRoundRect(fg, Offset(w * 0.24f, h * 0.18f), Size(w * 0.52f, h * 0.64f), CornerRadius(w * 0.08f), style = st)
                    drawRoundRect(fg.copy(alpha = 0.72f), Offset(w * 0.32f, h * 0.26f), Size(w * 0.36f, h * 0.14f), CornerRadius(2.dp.toPx()))
                    val dotR = w * 0.045f
                    listOf(0.36f, 0.50f, 0.64f).forEach { x ->
                        drawCircle(fg, dotR, Offset(w * x, h * 0.54f))
                        drawCircle(fg, dotR, Offset(w * x, h * 0.68f))
                    }
                }
                RichToolKind.NOTES -> {
                    drawRoundRect(fg.copy(alpha = 0.24f), Offset(w * 0.24f, h * 0.18f), Size(w * 0.52f, h * 0.64f), CornerRadius(w * 0.08f))
                    drawRoundRect(fg, Offset(w * 0.24f, h * 0.18f), Size(w * 0.52f, h * 0.64f), CornerRadius(w * 0.08f), style = st)
                    drawLine(fg, Offset(w * 0.34f, h * 0.36f), Offset(w * 0.66f, h * 0.36f), st.width * 0.9f, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.34f, h * 0.50f), Offset(w * 0.66f, h * 0.50f), st.width * 0.9f, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.34f, h * 0.64f), Offset(w * 0.54f, h * 0.64f), st.width * 0.9f, StrokeCap.Round)
                }
                RichToolKind.READER -> {
                    val book = Path().apply {
                        moveTo(w * 0.50f, h * 0.30f)
                        quadraticTo(w * 0.35f, h * 0.22f, w * 0.20f, h * 0.28f)
                        lineTo(w * 0.20f, h * 0.72f)
                        quadraticTo(w * 0.35f, h * 0.66f, w * 0.50f, h * 0.74f)
                        quadraticTo(w * 0.65f, h * 0.66f, w * 0.80f, h * 0.72f)
                        lineTo(w * 0.80f, h * 0.28f)
                        quadraticTo(w * 0.65f, h * 0.22f, w * 0.50f, h * 0.30f)
                        close()
                    }
                    drawPath(book, fg.copy(alpha = 0.24f))
                    drawPath(book, fg, style = st)
                    drawLine(fg, Offset(w * 0.50f, h * 0.30f), Offset(w * 0.50f, h * 0.74f), st.width * 0.85f, StrokeCap.Round)
                }
                RichToolKind.PASSWORDS -> {
                    drawRoundRect(fg.copy(alpha = 0.25f), Offset(w * 0.24f, h * 0.44f), Size(w * 0.52f, h * 0.34f), CornerRadius(w * 0.09f))
                    drawRoundRect(fg, Offset(w * 0.24f, h * 0.44f), Size(w * 0.52f, h * 0.34f), CornerRadius(w * 0.09f), style = st)
                    drawArc(fg, 180f, 180f, false, Offset(w * 0.34f, h * 0.22f), Size(w * 0.32f, h * 0.44f), style = st)
                    drawCircle(fg, w * 0.055f, Offset(w * 0.50f, h * 0.59f))
                    drawLine(fg, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.50f, h * 0.70f), st.width * 0.9f, StrokeCap.Round)
                }
                RichToolKind.SPEEDTEST -> {
                    drawArc(fgSoft, 145f, 250f, false, Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.64f), style = st)
                    drawArc(fg, 145f, 165f, false, Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.64f), style = st)
                    drawLine(fg, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.70f, h * 0.36f), st.width, StrokeCap.Round)
                    drawCircle(fg, w * 0.07f, Offset(w * 0.50f, h * 0.56f))
                }
                RichToolKind.PASSWORD_GEN -> {
                    drawCircle(fg.copy(alpha = 0.22f), w * 0.14f, Offset(w * 0.34f, h * 0.50f))
                    drawCircle(fg, w * 0.14f, Offset(w * 0.34f, h * 0.50f), style = st)
                    drawLine(fg, Offset(w * 0.48f, h * 0.50f), Offset(w * 0.80f, h * 0.50f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.66f, h * 0.50f), Offset(w * 0.66f, h * 0.64f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.78f, h * 0.50f), Offset(w * 0.78f, h * 0.62f), st.width, StrokeCap.Round)
                }
                RichToolKind.SCREENSHOT -> {
                    drawRoundRect(fg.copy(alpha = 0.22f), Offset(w * 0.18f, h * 0.30f), Size(w * 0.64f, h * 0.46f), CornerRadius(w * 0.09f))
                    drawRoundRect(fg, Offset(w * 0.18f, h * 0.30f), Size(w * 0.64f, h * 0.46f), CornerRadius(w * 0.09f), style = st)
                    drawLine(fg, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.64f, h * 0.24f), st.width, StrokeCap.Round)
                    drawCircle(fg, w * 0.12f, Offset(w * 0.50f, h * 0.53f), style = st)
                }
                RichToolKind.TIMER -> {
                    drawCircle(fg.copy(alpha = 0.22f), w * 0.28f, Offset(w * 0.50f, h * 0.54f))
                    drawCircle(fg, w * 0.28f, Offset(w * 0.50f, h * 0.54f), style = st)
                    drawLine(fg, Offset(w * 0.40f, h * 0.19f), Offset(w * 0.60f, h * 0.19f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.50f, h * 0.54f), Offset(w * 0.50f, h * 0.38f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.50f, h * 0.54f), Offset(w * 0.64f, h * 0.60f), st.width, StrokeCap.Round)
                }
                RichToolKind.QR_GENERATOR -> {
                    val r = CornerRadius(2.dp.toPx())
                    drawRoundRect(fg, Offset(w * 0.20f, h * 0.20f), Size(w * 0.24f, h * 0.24f), r, style = st)
                    drawRoundRect(fg, Offset(w * 0.56f, h * 0.20f), Size(w * 0.24f, h * 0.24f), r, style = st)
                    drawRoundRect(fg, Offset(w * 0.20f, h * 0.56f), Size(w * 0.24f, h * 0.24f), r, style = st)
                    drawRoundRect(fg, Offset(w * 0.58f, h * 0.58f), Size(w * 0.10f, h * 0.10f), r)
                    drawRoundRect(fg, Offset(w * 0.71f, h * 0.71f), Size(w * 0.10f, h * 0.10f), r)
                    drawRoundRect(fgSoft, Offset(w * 0.71f, h * 0.58f), Size(w * 0.10f, h * 0.10f), r)
                }
                RichToolKind.UNIT_CONVERTER -> {
                    drawLine(fg, Offset(w * 0.22f, h * 0.38f), Offset(w * 0.78f, h * 0.38f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.64f, h * 0.26f), Offset(w * 0.78f, h * 0.38f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.22f, h * 0.62f), Offset(w * 0.78f, h * 0.62f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.36f, h * 0.74f), Offset(w * 0.22f, h * 0.62f), st.width, StrokeCap.Round)
                }
                RichToolKind.GEOGRAPHY -> {
                    val r = w * 0.29f
                    val center = Offset(w * 0.50f, h * 0.50f)
                    drawCircle(fg.copy(alpha = 0.20f), r, center)
                    drawCircle(fg, r, center, style = st)
                    drawOval(fg, Offset(w * 0.36f, h * 0.21f), Size(w * 0.28f, h * 0.58f), style = Stroke(width = st.width * 0.85f))
                    drawLine(fg, Offset(w * 0.21f, h * 0.50f), Offset(w * 0.79f, h * 0.50f), st.width * 0.85f, StrokeCap.Round)
                    drawLine(fgSoft, Offset(w * 0.26f, h * 0.36f), Offset(w * 0.74f, h * 0.36f), st.width * 0.7f, StrokeCap.Round)
                    drawLine(fgSoft, Offset(w * 0.26f, h * 0.64f), Offset(w * 0.74f, h * 0.64f), st.width * 0.7f, StrokeCap.Round)
                    drawCircle(Color(0xFFFDE047), w * 0.06f, Offset(w * 0.66f, h * 0.34f))
                }
            }
        }
        }
    }

    @Composable
    fun SearchTabIcon(
        kind: SearchTabIconKind,
        tint: Color,
        modifier: Modifier = Modifier,
        size: Dp = 17.dp
    ) {
        val config = LocalOretmIconConfig.current
        val scaledSize = size * config.scale.coerceIn(0.84f, 1.22f)
        val mono = IconStyleEngine.isOutlineMono(config.style)
        val isMinimal = config.style == com.example.data.model.IconVisualStyle.MINIMALISM
        val isNothing = config.style == com.example.data.model.IconVisualStyle.NOTHING_OS
        val brandColor = when (kind) {
            SearchTabIconKind.ALL -> Color(0xFF3B82F6)
            SearchTabIconKind.IMAGES -> Color(0xFFA855F7)
            SearchTabIconKind.VIDEOS -> Color(0xFFEF4444)
            SearchTabIconKind.SHOPPING -> Color(0xFF10B981)
            SearchTabIconKind.NEWS -> Color(0xFF0EA5E9)
            SearchTabIconKind.BOOKS -> Color(0xFFF59E0B)
            SearchTabIconKind.FINANCE -> Color(0xFF22C55E)
            SearchTabIconKind.WEB -> Color(0xFF6366F1)
        }
        val effective = if (mono) tint else if (config.palette.isMulticolor) brandColor else Color(config.palette.primaryHex)
        val fg = if (mono) tint else Color.White
        Canvas(modifier = modifier.requiredSize(scaledSize).aspectRatio(1f)) {
            val w = this.size.width
            val h = this.size.height
            val st = Stroke(width = (if (isMinimal) 1.0f else 1.4f).dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (isNothing) {
                drawCircle(IconStyleEngine.NOTHING_RED, radius = w * 0.11f, center = Offset(w * 0.86f, h * 0.16f))
            }
            if (!mono) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(effective.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.5f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
            }
            when (kind) {
                SearchTabIconKind.ALL -> {
                    if (!mono) {
                        drawCircle(Brush.linearGradient(listOf(IconStyleEngine.lighten(effective, 0.30f), effective)), w * 0.28f, Offset(w * 0.43f, h * 0.43f))
                        drawCircle(Color.White.copy(alpha = 0.55f), w * 0.09f, Offset(w * 0.35f, h * 0.35f))
                    } else {
                        drawCircle(effective, w * 0.26f, Offset(w * 0.44f, h * 0.44f), style = st)
                    }
                    drawLine(effective, Offset(w * 0.63f, h * 0.63f), Offset(w * 0.85f, h * 0.85f), st.width * 1.25f, StrokeCap.Round)
                }
                SearchTabIconKind.IMAGES -> {
                    if (!mono) {
                        drawRoundRect(Brush.verticalGradient(listOf(IconStyleEngine.lighten(effective, 0.26f), IconStyleEngine.darken(effective, 0.22f))), Offset(w * 0.12f, h * 0.16f), Size(w * 0.76f, h * 0.68f), CornerRadius(3.dp.toPx()))
                    } else {
                        drawRoundRect(effective, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.64f), CornerRadius(2.5.dp.toPx()), style = st)
                    }
                    drawCircle(fg, w * 0.08f, Offset(w * 0.34f, h * 0.36f))
                    val m = Path().apply {
                        moveTo(w * 0.18f, h * 0.76f); lineTo(w * 0.44f, h * 0.48f); lineTo(w * 0.59f, h * 0.63f); lineTo(w * 0.72f, h * 0.50f); lineTo(w * 0.84f, h * 0.76f); close()
                    }
                    if (!mono) drawPath(m, fg.copy(alpha = 0.88f)) else drawPath(m, fg, style = st)
                }
                SearchTabIconKind.VIDEOS -> {
                    if (!mono) {
                        drawRoundRect(Brush.verticalGradient(listOf(IconStyleEngine.lighten(effective, 0.24f), IconStyleEngine.darken(effective, 0.24f))), Offset(w * 0.10f, h * 0.20f), Size(w * 0.80f, h * 0.60f), CornerRadius(3.dp.toPx()))
                    } else {
                        drawRoundRect(effective, Offset(w * 0.12f, h * 0.22f), Size(w * 0.76f, h * 0.56f), CornerRadius(2.5.dp.toPx()), style = st)
                    }
                    val p = Path().apply { moveTo(w * 0.42f, h * 0.35f); lineTo(w * 0.66f, h * 0.50f); lineTo(w * 0.42f, h * 0.65f); close() }
                    drawPath(p, fg)
                }
                SearchTabIconKind.SHOPPING -> {
                    if (!mono) {
                        drawRoundRect(Brush.verticalGradient(listOf(IconStyleEngine.lighten(effective, 0.24f), IconStyleEngine.darken(effective, 0.20f))), Offset(w * 0.16f, h * 0.34f), Size(w * 0.68f, h * 0.54f), CornerRadius(3.dp.toPx()))
                    } else {
                        drawRoundRect(effective, Offset(w * 0.18f, h * 0.34f), Size(w * 0.64f, h * 0.52f), CornerRadius(2.5.dp.toPx()), style = st)
                    }
                    drawArc(effective, 180f, 180f, false, Offset(w * 0.32f, h * 0.14f), Size(w * 0.36f, h * 0.36f), style = st)
                    if (!mono) drawLine(fg.copy(alpha = 0.7f), Offset(w * 0.30f, h * 0.46f), Offset(w * 0.70f, h * 0.46f), 1.dp.toPx(), StrokeCap.Round)
                }
                SearchTabIconKind.NEWS -> {
                    if (!mono) {
                        drawRoundRect(Brush.verticalGradient(listOf(IconStyleEngine.lighten(effective, 0.26f), IconStyleEngine.darken(effective, 0.20f))), Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.64f), CornerRadius(2.5.dp.toPx()))
                    } else {
                        drawRoundRect(effective, Offset(w * 0.16f, h * 0.20f), Size(w * 0.68f, h * 0.60f), CornerRadius(2.dp.toPx()), style = st)
                    }
                    drawLine(fg, Offset(w * 0.28f, h * 0.38f), Offset(w * 0.72f, h * 0.38f), st.width, StrokeCap.Round)
                    drawLine(fg.copy(alpha = 0.85f), Offset(w * 0.28f, h * 0.56f), Offset(w * 0.60f, h * 0.56f), st.width, StrokeCap.Round)
                }
                SearchTabIconKind.BOOKS -> {
                    if (!mono) {
                        drawRoundRect(Brush.verticalGradient(listOf(IconStyleEngine.lighten(effective, 0.26f), IconStyleEngine.darken(effective, 0.20f))), Offset(w * 0.18f, h * 0.14f), Size(w * 0.64f, h * 0.72f), CornerRadius(2.5.dp.toPx()))
                    } else {
                        drawRoundRect(effective, Offset(w * 0.20f, h * 0.16f), Size(w * 0.60f, h * 0.68f), CornerRadius(2.dp.toPx()), style = st)
                    }
                    drawLine(fg, Offset(w * 0.34f, h * 0.16f), Offset(w * 0.34f, h * 0.84f), st.width, StrokeCap.Round)
                }
                SearchTabIconKind.FINANCE -> {
                    if (!mono) {
                        drawRoundRect(Brush.verticalGradient(listOf(IconStyleEngine.lighten(effective, 0.24f), IconStyleEngine.darken(effective, 0.22f))), Offset(w * 0.12f, h * 0.16f), Size(w * 0.76f, h * 0.68f), CornerRadius(3.dp.toPx()))
                    }
                    val trend = Path().apply {
                        moveTo(w * 0.22f, h * 0.68f); lineTo(w * 0.42f, h * 0.48f); lineTo(w * 0.56f, h * 0.58f); lineTo(w * 0.78f, h * 0.32f)
                    }
                    drawPath(trend, fg, style = st)
                    drawLine(fg, Offset(w * 0.62f, h * 0.32f), Offset(w * 0.78f, h * 0.32f), st.width, StrokeCap.Round)
                    drawLine(fg, Offset(w * 0.78f, h * 0.32f), Offset(w * 0.78f, h * 0.48f), st.width, StrokeCap.Round)
                }
                SearchTabIconKind.WEB -> {
                    if (!mono) {
                        drawCircle(Brush.radialGradient(listOf(IconStyleEngine.lighten(effective, 0.30f), IconStyleEngine.darken(effective, 0.22f)), Offset(w * 0.40f, h * 0.35f), w * 0.45f), w * 0.36f, Offset(w * 0.5f, h * 0.5f))
                    } else {
                        drawCircle(effective, w * 0.34f, Offset(w * 0.5f, h * 0.5f), style = st)
                    }
                    drawOval(fg, Offset(w * 0.33f, h * 0.16f), Size(w * 0.34f, h * 0.68f), style = Stroke(1.1.dp.toPx()))
                    drawLine(fg, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), 1.1.dp.toPx(), StrokeCap.Round)
                }
            }
        }
    }
}

enum class RichToolKind {
    STARFALL,
    RADIO,
    WORLD_TV,
    CURRENCY,
    VPN,
    SCANNER,
    EXPLORER,
    WIDGETS,
    THEMES,
    TRANSLATE,
    QR_SCANNER,
    CALCULATOR,
    NOTES,
    READER,
    PASSWORDS,
    SPEEDTEST,
    PASSWORD_GEN,
    SCREENSHOT,
    TIMER,
    QR_GENERATOR,
    UNIT_CONVERTER,
    GEOGRAPHY
}

enum class SearchTabIconKind {
    ALL, IMAGES, VIDEOS, SHOPPING, NEWS, BOOKS, FINANCE, WEB
}
