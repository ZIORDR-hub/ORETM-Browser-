package com.example.ui.icons

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SearchEngine
import com.example.ui.theme.LocalOretmColors

/**
 * Custom vector icon library for ORETM Browser.
 * Zero emojis — crisp vector paths with unified strokeWidth = 1.8f and 3D Globe brand art.
 */
object OretmIcons {
    private const val STROKE_DP = 1.8f

    private fun DrawScope.strokeStyle(): Stroke = Stroke(
        width = STROKE_DP.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    @Composable
    fun BrandGlobeLogo(
        modifier: Modifier = Modifier,
        size: Dp = 88.dp
    ) {
        val ext = LocalOretmColors.current
        val transition = rememberInfiniteTransition(label = "oretm_globe")
        val orbitRotation by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbit"
        )
        val pulse by transition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )

        Box(
            modifier = modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            // Subtle rotating luminous orbital ring around the 3D globe icon
            Canvas(modifier = Modifier.requiredSize(size).aspectRatio(1f)) {
                if (this.size.width <= 1f || this.size.height <= 1f) return@Canvas
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val r = (this.size.width * 0.47f).coerceAtLeast(1f)
                rotate(degrees = orbitRotation, pivot = center) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                ext.gradientStart,
                                ext.gradientEnd,
                                ext.gradientStart.copy(alpha = 0.12f),
                                ext.gradientStart
                            )
                        ),
                        startAngle = 0f,
                        sweepAngle = 295f,
                        useCenter = false,
                        topLeft = Offset(center.x - r, center.y - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.ic_launcher_art),
                contentDescription = "ORETM Browser 3D Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size * 0.84f)
                    .scale(pulse)
                    .clip(CircleShape)
                    .border(1.5.dp, Color(0xFFB5DCFF).copy(alpha = 0.72f), CircleShape)
            )
        }
    }

    @Composable
    fun GradientBadgeIcon(
        colors: List<Color>,
        modifier: Modifier = Modifier,
        boxSize: Dp = 38.dp,
        icon: @Composable () -> Unit
    ) {
        val primary = colors.firstOrNull() ?: Color(0xFF3B82F6)
        val secondary = colors.lastOrNull() ?: IconStyleEngine.darken(primary, 0.25f)
        OretmStyledIconTile(
            brandColor = primary,
            brandSecondary = secondary,
            modifier = modifier,
            baseSize = boxSize
        ) { _, _ ->
            icon()
        }
    }

    @Composable
    fun SearchEngineGlyph(
        engine: SearchEngine,
        modifier: Modifier = Modifier,
        size: Dp = 20.dp
    ) {
        val tint = Color(engine.accentHex)
        val config = LocalOretmIconConfig.current
        val mono = IconStyleEngine.isOutlineMono(config.style)
        val paletteTint = if (config.palette.isMulticolor) tint else Color(config.palette.primaryHex)
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
            val u = minOf(this.size.width, this.size.height) / 24f
            val ox = (this.size.width - u * 24f) / 2f
            val oy = (this.size.height - u * 24f) / 2f
            fun px(v: Float) = ox + v * u
            fun py(v: Float) = oy + v * u
            fun pt(x: Float, y: Float) = Offset(px(x), py(y))
            fun sw(v: Float) = (v * u).coerceAtLeast(1.1f)
            val stroke = Stroke(width = sw(1.9f), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val c = pt(12f, 12f)
            when (engine) {
                SearchEngine.ORETM -> {
                    if (!mono) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF93C5FD).copy(alpha = 0.38f), Color.Transparent),
                                center = c,
                                radius = 11.2f * u
                            ),
                            radius = 11.2f * u,
                            center = c
                        )
                        drawCircle(
                            brush = Brush.linearGradient(
                                listOf(Color(0xFF60A5FA), Color(0xFF2563EB)),
                                start = pt(3f, 3f),
                                end = pt(21f, 21f)
                            ),
                            radius = 9.0f * u,
                            center = c
                        )
                        drawCircle(Color.White.copy(alpha = 0.92f), 4.2f * u, c, style = Stroke(width = sw(1.8f)))
                        drawCircle(Color.White.copy(alpha = 0.55f), 1.3f * u, pt(8.6f, 7.6f))
                    } else {
                        drawCircle(paletteTint, 8.2f * u, c, style = stroke)
                        drawCircle(paletteTint, 2.2f * u, c)
                    }
                }
                SearchEngine.GOOGLE -> {
                    val arcTopLeft = pt(4.0f, 4.0f)
                    val arcSize = Size(16.0f * u, 16.0f * u)
                    val gStroke = Stroke(width = sw(3.8f), cap = StrokeCap.Butt)
                    if (!mono && config.palette.isMulticolor) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF4285F4).copy(alpha = 0.18f), Color.Transparent),
                                center = c,
                                radius = 11.2f * u
                            ),
                            radius = 11.2f * u,
                            center = c
                        )
                        drawArc(Color(0xFFEA4335), -145f, 108f, false, arcTopLeft, arcSize, style = gStroke)
                        drawArc(Color(0xFFFBBC05), 140f, 75f, false, arcTopLeft, arcSize, style = gStroke)
                        drawArc(Color(0xFF34A853), 40f, 102f, false, arcTopLeft, arcSize, style = gStroke)
                        drawArc(Color(0xFF4285F4), -6f, 48f, false, arcTopLeft, arcSize, style = gStroke)
                        drawLine(Color(0xFF4285F4), pt(12.0f, 12.0f), pt(21.4f, 12.0f), sw(3.7f), StrokeCap.Butt)
                        drawArc(Color.White.copy(alpha = 0.36f), -138f, 52f, false, pt(4.8f, 4.8f), Size(14.4f * u, 14.4f * u), style = Stroke(width = sw(0.85f), cap = StrokeCap.Round))
                    } else {
                        drawArc(paletteTint, -35f, -280f, false, arcTopLeft, arcSize, style = gStroke)
                        drawLine(paletteTint, pt(12.0f, 12.0f), pt(21.0f, 12.0f), sw(3.5f), StrokeCap.Round)
                    }
                }
                SearchEngine.DUCKDUCKGO -> {
                    if (!mono) {
                        drawCircle(Brush.verticalGradient(listOf(Color(0xFFFF8060), Color(0xFFDE5833)), startY = py(2f), endY = py(22f)), 9.6f * u, c)
                        drawCircle(Color.White, 5.2f * u, pt(11.1f, 11.7f))
                        val beak = Path().apply {
                            moveTo(px(13.0f), py(11.0f))
                            lineTo(px(19.2f), py(10.0f))
                            lineTo(px(17.7f), py(13.8f))
                            close()
                        }
                        drawPath(beak, Color(0xFFFBBF24))
                        drawCircle(Color(0xFF0F172A), 1.25f * u, pt(10.2f, 10.1f))
                        drawCircle(Color.White.copy(alpha = 0.45f), 1.1f * u, pt(8.0f, 6.2f))
                    } else {
                        drawCircle(paletteTint, 8.6f * u, c, style = stroke)
                        drawCircle(paletteTint, 1.4f * u, pt(10.5f, 10.5f))
                    }
                }
                SearchEngine.YANDEX -> {
                    if (!mono) {
                        drawCircle(Brush.verticalGradient(listOf(Color(0xFFFF6255), Color(0xFFDC2626)), startY = py(2f), endY = py(22f)), 9.6f * u, c)
                        drawCircle(Color.White.copy(alpha = 0.30f), 1.4f * u, pt(8.2f, 6.6f))
                    }
                    val yaColor = if (mono) paletteTint else Color.White
                    val ya = Path().apply {
                        moveTo(px(15.2f), py(17.8f))
                        lineTo(px(15.2f), py(6.2f))
                        lineTo(px(10.8f), py(6.2f))
                        cubicTo(px(6.8f), py(6.2f), px(6.8f), py(12.2f), px(11.0f), py(12.2f))
                        lineTo(px(15.2f), py(12.2f))
                        moveTo(px(11.6f), py(12.2f))
                        lineTo(px(7.6f), py(17.8f))
                    }
                    drawPath(ya, yaColor, style = Stroke(width = sw(2.3f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                SearchEngine.BING -> {
                    val bing = Path().apply {
                        moveTo(px(6.8f), py(3.4f))
                        lineTo(px(6.8f), py(18.6f))
                        lineTo(px(13.0f), py(21.0f))
                        lineTo(px(18.8f), py(15.2f))
                        lineTo(px(11.0f), py(11.4f))
                        lineTo(px(14.0f), py(8.0f))
                        close()
                    }
                    if (!mono) {
                        drawPath(bing, Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7)), start = pt(6f, 3f), end = pt(19f, 21f)))
                        drawPath(bing, Color.White.copy(alpha = 0.42f), style = Stroke(width = sw(0.95f), join = StrokeJoin.Round))
                    } else {
                        drawPath(bing, paletteTint, style = stroke)
                    }
                }
                SearchEngine.BRAVE -> {
                    val shield = Path().apply {
                        moveTo(px(12.0f), py(2.8f))
                        lineTo(px(19.8f), py(6.0f))
                        lineTo(px(17.8f), py(17.0f))
                        lineTo(px(12.0f), py(21.2f))
                        lineTo(px(6.2f), py(17.0f))
                        lineTo(px(4.2f), py(6.0f))
                        close()
                    }
                    if (!mono) {
                        drawPath(shield, Brush.verticalGradient(listOf(Color(0xFFFB923C), Color(0xFFEA580C), Color(0xFFDC2626)), startY = py(2.8f), endY = py(21.2f)))
                        drawPath(shield, Color.White.copy(alpha = 0.46f), style = Stroke(width = sw(0.95f), join = StrokeJoin.Round))
                        drawCircle(Color.White, 2.7f * u, pt(12.0f, 11.4f))
                    } else {
                        drawPath(shield, paletteTint, style = stroke)
                    }
                }
                SearchEngine.STARTPAGE -> {
                    val lensCenter = pt(10.6f, 10.6f)
                    if (!mono) {
                        drawCircle(paletteTint.copy(alpha = 0.22f), 6.2f * u, lensCenter)
                    }
                    drawCircle(paletteTint, 6.0f * u, lensCenter, style = stroke)
                    drawLine(paletteTint, pt(15.2f, 15.2f), pt(20.2f, 20.2f), sw(2.1f), StrokeCap.Round)
                    drawCircle(if (mono) paletteTint else Color.White, 1.8f * u, lensCenter)
                }
                SearchEngine.ECOSIA -> {
                    val leaf = Path().apply {
                        moveTo(px(5.2f), py(18.8f))
                        cubicTo(px(4.6f), py(7.8f), px(12.4f), py(3.4f), px(19.6f), py(4.4f))
                        cubicTo(px(19.6f), py(13.6f), px(14.8f), py(19.2f), px(5.2f), py(18.8f))
                        close()
                    }
                    if (!mono) {
                        drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF059669)), start = pt(5f, 19f), end = pt(19f, 4f)))
                        drawLine(Color.White.copy(alpha = 0.78f), pt(5.8f, 18.2f), pt(15.2f, 9.2f), sw(1.5f), StrokeCap.Round)
                    } else {
                        drawPath(leaf, paletteTint, style = stroke)
                    }
                }
            }
        }
    }

    @Composable
    fun Search(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(cx = 10.5f, cy = 10.5f, r = 6.7f, color = tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            drawArc(left = 6.6f, top = 6.6f, width = 7.8f, height = 7.8f, startAngle = 200f, sweepAngle = 68f, color = Color.White.copy(alpha = 0.45f), strokeWidth = 1.15f)
            drawLine(15.5f, 15.5f, 20.2f, 20.2f, tint, width = 2.0f)
        }
    }

    @Composable
    fun Lock(modifier: Modifier = Modifier, size: Dp = 18.dp, isSecure: Boolean = true, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(left = 4.8f, top = 10.6f, width = 14.4f, height = 9.8f, radius = 2.6f, color = tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            val shackle = path {
                m(7.6f, 10.6f)
                l(7.6f, 7.2f)
                c(7.6f, 3.8f, 16.4f, 3.8f, 16.4f, if (isSecure) 7.2f else 5.8f)
                if (isSecure) l(16.4f, 10.6f)
            }
            drawRawPath(shackle, tint, strokeWidth = 1.8f)
            drawSolidCircle(12f, 15.1f, 1.35f, tint)
            drawLine(12f, 15.8f, 12f, 17.6f, tint, width = 1.5f)
            drawGlossDot(8.2f, 13.0f, 0.65f, 0.45f)
        }
    }

    @Composable
    fun Shield(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp,
        tint: Color = MaterialTheme.colorScheme.primary,
        useGradient: Boolean = true
    ) {
        val ext = LocalOretmColors.current
        Vector24Canvas(size = size, modifier = modifier) {
            val outer = path {
                m(12f, 2.4f)
                l(20.0f, 5.6f)
                l(20.0f, 11.4f)
                c(20.0f, 16.6f, 16.1f, 20.0f, 12f, 21.6f)
                c(7.9f, 20.0f, 4.0f, 16.6f, 4.0f, 11.4f)
                l(4.0f, 5.6f)
                close()
            }
            val inner = path {
                m(12f, 5.2f)
                l(17.5f, 7.4f)
                l(17.5f, 11.3f)
                c(17.5f, 15.0f, 14.8f, 17.6f, 12f, 18.8f)
                c(9.2f, 17.6f, 6.5f, 15.0f, 6.5f, 11.3f)
                l(6.5f, 7.4f)
                close()
            }
            val check = path {
                m(8.8f, 12.2f)
                l(11.1f, 14.5f)
                l(15.5f, 9.7f)
            }
            drawFilledPath(inner, softFill(tint, topAlpha = 0.22f, bottomAlpha = 0.06f))
            if (useGradient) {
                val brush = Brush.linearGradient(listOf(tint, ext.gradientEnd))
                drawFilledPath(outer, brush = Brush.verticalGradient(listOf(tint.copy(alpha = 0.14f), ext.gradientEnd.copy(alpha = 0.04f))))
                drawRawPath(inner, tint.copy(alpha = 0.34f), strokeWidth = 1.0f)
                drawRawPath(outer, tint, strokeWidth = 1.8f)
                drawRawPath(check, tint, strokeWidth = 1.95f)
            } else {
                drawRawPath(inner, tint.copy(alpha = 0.34f), strokeWidth = 1.0f)
                drawRawPath(outer, tint, strokeWidth = 1.8f)
                drawRawPath(check, tint, strokeWidth = 1.95f)
            }
            drawGlossDot(9.5f, 7.8f, 0.7f, 0.45f)
        }
    }

    @Composable
    fun BrushCustomize(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Vector24Canvas(size = size, modifier = modifier) {
            val handle = path {
                m(18.6f, 3.6f)
                c(19.6f, 2.7f, 21.3f, 4.4f, 20.4f, 5.4f)
                l(12.2f, 14.4f)
                l(9.6f, 11.8f)
                close()
            }
            drawLayeredPath(handle, tint, fillAlpha = 0.24f, strokeWidth = 1.8f)
            val tip = path {
                m(9.8f, 12.2f)
                c(6.2f, 12.2f, 5.6f, 16.4f, 3.5f, 19.6f)
                c(7.2f, 19.9f, 11.8f, 18.2f, 11.8f, 14.2f)
                close()
            }
            drawLayeredPath(tip, tint, fillAlpha = 0.32f, strokeWidth = 1.8f)
            drawGlossDot(17.4f, 6.2f, 0.65f, 0.55f)
        }
    }

    @Composable
    fun QrCode(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.4f, 3.4f, 6.8f, 6.8f, 1.8f, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            drawRoundRect(13.8f, 3.4f, 6.8f, 6.8f, 1.8f, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            drawRoundRect(3.4f, 13.8f, 6.8f, 6.8f, 1.8f, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            drawSolidCircle(6.8f, 6.8f, 1.25f, tint)
            drawSolidCircle(17.2f, 6.8f, 1.25f, tint)
            drawSolidCircle(6.8f, 17.2f, 1.25f, tint)
            drawSolidRoundRect(13.8f, 13.8f, 2.8f, 2.8f, 0.7f, tint)
            drawSolidRoundRect(17.8f, 17.8f, 2.8f, 2.8f, 0.7f, tint)
            drawSolidRoundRect(17.8f, 13.8f, 2.8f, 2.8f, 0.7f, tint.copy(alpha = 0.62f))
            drawSolidRoundRect(13.8f, 17.8f, 2.8f, 2.8f, 0.7f, tint.copy(alpha = 0.45f))
        }
    }

    @Composable
    fun Share(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawLine(8.0f, 10.6f, 15.6f, 6.4f, tint, width = 1.8f)
            drawLine(8.0f, 13.4f, 15.6f, 17.6f, tint, width = 1.8f)
            listOf(5.8f to 12.0f, 17.8f to 5.4f, 17.8f to 18.6f).forEach { (cx, cy) ->
                drawCircle(cx, cy, 2.6f, tint, fillAlpha = 0.22f, strokeWidth = 1.8f)
                drawGlossDot(cx - 0.8f, cy - 0.8f, 0.6f, 0.5f)
            }
        }
    }

    @Composable
    fun FindInPage(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val doc = path {
                m(6.2f, 3.0f)
                l(13.8f, 3.0f)
                l(18.0f, 7.2f)
                l(18.0f, 19.2f)
                q(18.0f, 21.0f, 16.2f, 21.0f)
                l(6.2f, 21.0f)
                q(4.4f, 21.0f, 4.4f, 19.2f)
                l(4.4f, 4.8f)
                q(4.4f, 3.0f, 6.2f, 3.0f)
                close()
            }
            drawLayeredPath(doc, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            drawLine(7.6f, 8.2f, 13.2f, 8.2f, tint.copy(alpha = 0.72f), width = 1.55f)
            drawCircle(13.4f, 14.2f, 3.2f, tint, fillAlpha = 0.22f, strokeWidth = 1.75f)
            drawLine(15.8f, 16.6f, 18.9f, 19.7f, tint, width = 1.9f)
        }
    }

    @Composable
    fun Wallpaper(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.2f, 4.4f, 17.6f, 15.2f, 3.0f, tint, fillAlpha = 0.12f, strokeWidth = 1.8f)
            drawSolidCircle(8.4f, 9.2f, 1.6f, tint)
            val hill = path {
                m(4.0f, 17.2f)
                l(9.8f, 11.4f)
                l(13.6f, 15.0f)
                l(16.6f, 12.2f)
                l(20.0f, 16.8f)
            }
            drawRawPath(hill, tint, strokeWidth = 1.8f)
            drawGlossDot(6.2f, 6.8f, 0.6f, 0.45f)
        }
    }

    @Composable
    fun Incognito(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val hat = path {
                m(6.2f, 10.6f)
                l(8.4f, 4.4f)
                l(12.0f, 5.6f)
                l(15.6f, 4.4f)
                l(17.8f, 10.6f)
                close()
            }
            drawLayeredPath(hat, tint, fillAlpha = 0.20f, strokeWidth = 1.8f)
            drawLine(2.8f, 10.8f, 21.2f, 10.8f, tint, width = 1.85f)
            drawCircle(7.8f, 16.6f, 3.1f, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            drawCircle(16.2f, 16.6f, 3.1f, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            drawLine(10.9f, 16.2f, 13.1f, 16.2f, tint, width = 1.8f)
        }
    }

    @Composable
    fun ArrowBack(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val p = path {
                m(15.0f, 5.0f)
                l(8.0f, 12.0f)
                l(15.0f, 19.0f)
            }
            drawRawPath(p, tint, strokeWidth = 1.9f)
        }
    }

    @Composable
    fun ArrowForward(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val p = path {
                m(9.0f, 5.0f)
                l(16.0f, 12.0f)
                l(9.0f, 19.0f)
            }
            drawRawPath(p, tint, strokeWidth = 1.9f)
        }
    }

    @Composable
    fun ChevronDown(modifier: Modifier = Modifier, size: Dp = 14.dp, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
        Vector24Canvas(size = size, modifier = modifier) {
            val p = path {
                m(6.0f, 9.2f)
                l(12.0f, 15.2f)
                l(18.0f, 9.2f)
            }
            drawRawPath(p, tint, strokeWidth = 1.95f)
        }
    }

    @Composable
    fun Home(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val house = path {
                m(3.8f, 10.6f)
                l(12.0f, 3.6f)
                l(20.2f, 10.6f)
                l(20.2f, 18.6f)
                q(20.2f, 20.4f, 18.4f, 20.4f)
                l(5.6f, 20.4f)
                q(3.8f, 20.4f, 3.8f, 18.6f)
                close()
            }
            drawLayeredPath(house, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            val door = path {
                m(9.6f, 20.4f)
                l(9.6f, 14.6f)
                q(12.0f, 12.4f, 14.4f, 14.6f)
                l(14.4f, 20.4f)
            }
            drawRawPath(door, tint, strokeWidth = 1.7f)
            drawLine(7.4f, 9.6f, 12.0f, 5.8f, Color.White.copy(alpha = 0.35f), width = 1.0f)
        }
    }

    @Composable
    fun MenuDots(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            listOf(5.8f, 12.0f, 18.2f).forEach { cy ->
                drawSolidCircle(12.0f, cy, 1.85f, tint)
                drawGlossDot(11.55f, cy - 0.55f, 0.48f, 0.38f)
            }
        }
    }

    @Composable
    fun Refresh(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(12f, 12f, 7.6f, tint, fillAlpha = 0.08f, strokeWidth = 0f)
            drawArc(
                left = 4.4f,
                top = 4.4f,
                width = 15.2f,
                height = 15.2f,
                startAngle = -38f,
                sweepAngle = 290f,
                color = tint,
                strokeWidth = 1.85f
            )
            val arrow = path {
                m(15.6f, 3.8f)
                l(19.2f, 4.4f)
                l(18.6f, 8.2f)
            }
            drawRawPath(arrow, tint, strokeWidth = 1.85f)
        }
    }

    @Composable
    fun Close(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawLine(6.0f, 6.0f, 18.0f, 18.0f, tint, width = 1.95f)
            drawLine(18.0f, 6.0f, 6.0f, 18.0f, tint, width = 1.95f)
        }
    }

    @Composable
    fun Plus(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(12f, 12f, 9.0f, tint, fillAlpha = 0.12f, strokeWidth = 0f)
            drawLine(12.0f, 5.8f, 12.0f, 18.2f, tint, width = 1.95f)
            drawLine(5.8f, 12.0f, 18.2f, 12.0f, tint, width = 1.95f)
        }
    }

    @Composable
    fun Mic(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawSolidRoundRect(8.8f, 3.2f, 6.4f, 10.6f, 3.2f, Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.78f))))
            drawSolidRoundRect(10.0f, 4.6f, 1.8f, 4.8f, 0.9f, Color.White.copy(alpha = 0.42f))
            drawArc(left = 5.6f, top = 7.0f, width = 12.8f, height = 10.4f, startAngle = 0f, sweepAngle = 180f, color = tint, strokeWidth = 1.8f)
            drawLine(12.0f, 17.4f, 12.0f, 20.8f, tint, width = 1.85f)
            drawLine(8.4f, 20.8f, 15.6f, 20.8f, tint, width = 1.85f)
        }
    }

    @Composable
    fun Bookmark(modifier: Modifier = Modifier, size: Dp = 20.dp, filled: Boolean = false, tint: Color = MaterialTheme.colorScheme.primary) {
        Vector24Canvas(size = size, modifier = modifier) {
            val mark = path {
                m(6.4f, 4.8f)
                q(6.4f, 3.4f, 7.8f, 3.4f)
                l(16.2f, 3.4f)
                q(17.6f, 3.4f, 17.6f, 4.8f)
                l(17.6f, 20.4f)
                l(12.0f, 16.2f)
                l(6.4f, 20.4f)
                close()
            }
            if (filled) {
                drawFilledPath(mark, Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.76f))))
            } else {
                drawFilledPath(mark, softFill(tint, topAlpha = 0.22f, bottomAlpha = 0.06f))
            }
            drawRawPath(mark, tint, strokeWidth = 1.8f)
            drawLine(8.6f, 5.6f, 15.4f, 5.6f, Color.White.copy(alpha = 0.42f), width = 1.0f)
        }
    }

    @Composable
    fun History(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(12f, 12f, 7.8f, tint, fillAlpha = 0.09f, strokeWidth = 0f)
            drawArc(left = 4.0f, top = 4.0f, width = 16.0f, height = 16.0f, startAngle = -142f, sweepAngle = 300f, color = tint, strokeWidth = 1.8f)
            val arrow = path {
                m(3.4f, 5.8f)
                l(3.8f, 9.8f)
                l(7.8f, 9.2f)
            }
            drawRawPath(arrow, tint, strokeWidth = 1.8f)
            drawLine(12.0f, 12.0f, 12.0f, 7.4f, tint, width = 1.8f)
            drawLine(12.0f, 12.0f, 15.4f, 14.0f, tint, width = 1.8f)
            drawSolidCircle(12.0f, 12.0f, 1.0f, tint)
        }
    }

    @Composable
    fun Download(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawSolidRoundRect(5.2f, 16.6f, 13.6f, 3.0f, 1.4f, tint.copy(alpha = 0.14f))
            drawLine(12.0f, 4.0f, 12.0f, 14.8f, tint, width = 1.85f)
            val arrow = path {
                m(7.6f, 10.6f)
                l(12.0f, 15.0f)
                l(16.4f, 10.6f)
            }
            drawRawPath(arrow, tint, strokeWidth = 1.85f)
            val tray = path {
                m(4.8f, 15.8f)
                l(4.8f, 18.6f)
                q(4.8f, 20.2f, 6.4f, 20.2f)
                l(17.6f, 20.2f)
                q(19.2f, 20.2f, 19.2f, 18.6f)
                l(19.2f, 15.8f)
            }
            drawRawPath(tray, tint, strokeWidth = 1.8f)
        }
    }

    @Composable
    fun ReaderMode(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(4.4f, 3.4f, 15.2f, 17.2f, 2.8f, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            drawLine(7.6f, 8.2f, 16.4f, 8.2f, tint, width = 1.75f)
            drawLine(7.6f, 12.0f, 16.4f, 12.0f, tint, width = 1.75f)
            drawLine(7.6f, 15.8f, 13.0f, 15.8f, tint.copy(alpha = 0.78f), width = 1.75f)
        }
    }

    @Composable
    fun Settings(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            // Precision 8-tooth rounded gear silhouette
            val gear = path {
                val outerR = 9.2f
                val innerR = 6.9f
                val teeth = 8
                for (i in 0 until teeth) {
                    val base = i * 45.0 - 90.0
                    val pAngles = listOf(
                        base - 14.0 to innerR,
                        base - 9.0 to outerR,
                        base + 9.0 to outerR,
                        base + 14.0 to innerR
                    )
                    pAngles.forEachIndexed { idx, (deg, r) ->
                        val rad = Math.toRadians(deg)
                        val px = 12f + (r * kotlin.math.cos(rad)).toFloat()
                        val py = 12f + (r * kotlin.math.sin(rad)).toFloat()
                        if (i == 0 && idx == 0) m(px, py) else l(px, py)
                    }
                }
                close()
            }
            drawLayeredPath(gear, tint, fillAlpha = 0.18f, strokeWidth = 1.75f)
            drawCircle(12f, 12f, 3.0f, tint, fillAlpha = 0.10f, strokeWidth = 1.8f)
            drawGlossDot(9.4f, 9.0f, 0.65f, 0.48f)
        }
    }

    @Composable
    fun Palette(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Vector24Canvas(size = size, modifier = modifier) {
            val body = path {
                m(12f, 3.2f)
                c(7.0f, 3.2f, 3.2f, 7.0f, 3.2f, 12f)
                c(3.2f, 17.0f, 7.2f, 20.8f, 12.2f, 20.8f)
                c(13.8f, 20.8f, 14.8f, 19.6f, 14.8f, 18.2f)
                c(14.8f, 17.4f, 14.4f, 16.8f, 14.4f, 16.0f)
                c(14.4f, 14.8f, 15.4f, 14.0f, 16.8f, 14.0f)
                l(18.0f, 14.0f)
                c(19.8f, 14.0f, 20.8f, 12.6f, 20.8f, 10.6f)
                c(20.8f, 6.4f, 16.8f, 3.2f, 12f, 3.2f)
                close()
            }
            drawLayeredPath(body, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            drawSolidCircle(8.0f, 11.4f, 1.35f, tint)
            drawSolidCircle(10.6f, 7.8f, 1.35f, tint)
            drawSolidCircle(15.2f, 8.6f, 1.35f, tint)
            drawSolidCircle(17.2f, 11.6f, 1.1f, tint.copy(alpha = 0.7f))
        }
    }

    @Composable
    fun TextScale(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val bigA = path {
                m(3.4f, 18.8f)
                l(8.4f, 5.2f)
                l(13.4f, 18.8f)
            }
            drawRawPath(bigA, tint, strokeWidth = 1.85f)
            drawLine(5.4f, 14.4f, 11.4f, 14.4f, tint, width = 1.8f)
            val smallA = path {
                m(14.4f, 18.8f)
                l(17.5f, 10.4f)
                l(20.6f, 18.8f)
            }
            drawRawPath(smallA, tint, strokeWidth = 1.85f)
            drawLine(15.7f, 15.8f, 19.3f, 15.8f, tint, width = 1.75f)
        }
    }

    @Composable
    fun DarkMoon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val moon = path {
                m(15.8f, 3.8f)
                c(9.8f, 4.0f, 4.8f, 8.8f, 5.6f, 14.4f)
                c(6.4f, 19.2f, 11.2f, 21.4f, 16.0f, 19.6f)
                c(18.0f, 18.8f, 19.6f, 17.2f, 20.4f, 15.2f)
                c(15.0f, 16.6f, 10.6f, 12.4f, 12.2f, 7.2f)
                c(12.8f, 5.6f, 14.2f, 4.4f, 15.8f, 3.8f)
                close()
            }
            drawLayeredPath(moon, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            drawGlossDot(8.8f, 10.4f, 0.65f, 0.48f)
        }
    }

    @Composable
    fun DataSaver(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val bolt = path {
                m(13.4f, 2.8f)
                l(5.8f, 13.0f)
                l(11.6f, 13.0f)
                l(10.6f, 21.2f)
                l(18.2f, 11.0f)
                l(12.4f, 11.0f)
                close()
            }
            drawLayeredPath(bolt, tint, fillAlpha = 0.22f, strokeWidth = 1.8f)
        }
    }

    @Composable
    fun PopupBlock(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.4f, 4.8f, 17.2f, 14.4f, 2.8f, tint, fillAlpha = 0.12f, strokeWidth = 1.8f)
            drawLine(3.8f, 8.8f, 20.2f, 8.8f, tint.copy(alpha = 0.55f), width = 1.4f)
            drawLine(5.4f, 18.6f, 18.6f, 5.4f, tint, width = 1.85f)
        }
    }

    @Composable
    fun Folder(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val folder = path {
                m(3.0f, 7.2f)
                q(3.0f, 5.2f, 5.0f, 5.2f)
                l(9.6f, 5.2f)
                l(11.6f, 7.6f)
                l(19.0f, 7.6f)
                q(21.0f, 7.6f, 21.0f, 9.6f)
                l(21.0f, 17.2f)
                q(21.0f, 19.2f, 19.0f, 19.2f)
                l(5.0f, 19.2f)
                q(3.0f, 19.2f, 3.0f, 17.2f)
                close()
            }
            drawLayeredPath(folder, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            drawLine(5.6f, 11.2f, 18.4f, 11.2f, tint.copy(alpha = 0.4f), width = 1.2f)
        }
    }

    @Composable
    fun ClearSweep(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawLine(16.6f, 3.6f, 11.8f, 11.2f, tint, width = 1.9f)
            val head = path {
                m(8.8f, 10.6f)
                l(15.2f, 13.4f)
                l(12.2f, 20.0f)
                l(4.8f, 17.0f)
                close()
            }
            drawLayeredPath(head, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            drawLine(8.6f, 18.2f, 9.8f, 15.2f, tint.copy(alpha = 0.55f), width = 1.3f)
        }
    }

    @Composable
    fun ExternalOpen(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val box = path {
                m(11.4f, 5.2f)
                l(6.0f, 5.2f)
                q(4.2f, 5.2f, 4.2f, 7.0f)
                l(4.2f, 18.0f)
                q(4.2f, 19.8f, 6.0f, 19.8f)
                l(17.0f, 19.8f)
                q(18.8f, 19.8f, 18.8f, 18.0f)
                l(18.8f, 12.6f)
            }
            drawRawPath(box, tint, strokeWidth = 1.8f)
            drawLine(11.4f, 12.6f, 19.6f, 4.4f, tint, width = 1.85f)
            val tip = path {
                m(14.4f, 4.4f)
                l(19.6f, 4.4f)
                l(19.6f, 9.6f)
            }
            drawRawPath(tip, tint, strokeWidth = 1.85f)
        }
    }

    @Composable
    fun Trash(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawLine(4.6f, 6.8f, 19.4f, 6.8f, tint, width = 1.8f)
            val handle = path {
                m(9.2f, 6.8f)
                l(9.6f, 4.4f)
                q(10.0f, 3.6f, 11.0f, 3.6f)
                l(13.0f, 3.6f)
                q(14.0f, 3.6f, 14.4f, 4.4f)
                l(14.8f, 6.8f)
            }
            drawRawPath(handle, tint, strokeWidth = 1.75f)
            val body = path {
                m(6.4f, 6.8f)
                l(7.4f, 18.8f)
                q(7.6f, 20.4f, 9.2f, 20.4f)
                l(14.8f, 20.4f)
                q(16.4f, 20.4f, 16.6f, 18.8f)
                l(17.6f, 6.8f)
                close()
            }
            drawLayeredPath(body, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            drawLine(10.4f, 10.6f, 10.6f, 16.8f, tint.copy(alpha = 0.72f), width = 1.5f)
            drawLine(13.6f, 10.6f, 13.4f, 16.8f, tint.copy(alpha = 0.72f), width = 1.5f)
        }
    }

    @Composable
    fun WeatherVector(weatherCode: Int, modifier: Modifier = Modifier, size: Dp = 32.dp) {
        val ext = LocalOretmColors.current
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            val isSunny = weatherCode == 0 || weatherCode == 1
            val isRain = weatherCode in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
            val isSnow = weatherCode in listOf(71, 73, 75, 77, 85, 86)

            if (isSunny) {
                val sunBrush = Brush.linearGradient(listOf(Color(0xFFFBBF24), Color(0xFFF97316)))
                val center = Offset(w * 0.5f, h * 0.5f)
                drawCircle(brush = sunBrush, radius = w * 0.20f, center = center, style = stroke)
                for (angle in 0 until 360 step 45) {
                    val rad = Math.toRadians(angle.toDouble())
                    val p1 = Offset(
                        center.x + (w * 0.30f * kotlin.math.cos(rad)).toFloat(),
                        center.y + (w * 0.30f * kotlin.math.sin(rad)).toFloat()
                    )
                    val p2 = Offset(
                        center.x + (w * 0.41f * kotlin.math.cos(rad)).toFloat(),
                        center.y + (w * 0.41f * kotlin.math.sin(rad)).toFloat()
                    )
                    drawLine(brush = sunBrush, start = p1, end = p2, strokeWidth = stroke.width, cap = StrokeCap.Round)
                }
            } else {
                val cloudBrush = Brush.linearGradient(listOf(ext.gradientStart, ext.gradientEnd))
                val cloud = Path().apply {
                    moveTo(w * 0.28f, h * 0.64f)
                    lineTo(w * 0.74f, h * 0.64f)
                    cubicTo(w * 0.86f, h * 0.64f, w * 0.88f, h * 0.44f, w * 0.73f, h * 0.42f)
                    cubicTo(w * 0.70f, h * 0.24f, w * 0.44f, h * 0.22f, w * 0.38f, h * 0.38f)
                    cubicTo(w * 0.20f, h * 0.38f, w * 0.16f, h * 0.64f, w * 0.28f, h * 0.64f)
                    close()
                }
                drawPath(path = cloud, brush = cloudBrush, style = stroke)
                if (isRain) {
                    drawLine(Color(0xFF38BDF8), Offset(w * 0.34f, h * 0.74f), Offset(w * 0.28f, h * 0.86f), stroke.width, StrokeCap.Round)
                    drawLine(Color(0xFF38BDF8), Offset(w * 0.52f, h * 0.74f), Offset(w * 0.46f, h * 0.86f), stroke.width, StrokeCap.Round)
                    drawLine(Color(0xFF38BDF8), Offset(w * 0.70f, h * 0.74f), Offset(w * 0.64f, h * 0.86f), stroke.width, StrokeCap.Round)
                } else if (isSnow) {
                    drawCircle(Color(0xFFE0F2FE), radius = 1.6.dp.toPx(), center = Offset(w * 0.34f, h * 0.78f))
                    drawCircle(Color(0xFFE0F2FE), radius = 1.6.dp.toPx(), center = Offset(w * 0.52f, h * 0.82f))
                    drawCircle(Color(0xFFE0F2FE), radius = 1.6.dp.toPx(), center = Offset(w * 0.70f, h * 0.78f))
                }
            }
        }
    }

    /** Returns distinctive brand colors (primary, secondary) for known quick-access websites. */
    fun quickSiteBrandColors(url: String, fallbackPrimary: Color, fallbackSecondary: Color): Pair<Color, Color> {
        val lower = url.lowercase()
        return when {
            lower.contains("youtube") || lower.contains("youtu.be") -> Color(0xFFFF2424) to Color(0xFFB91C1C)
            lower.contains("telegram") || lower.contains("t.me") -> Color(0xFF38BDF8) to Color(0xFF0284C7)
            lower.contains("github") -> Color(0xFF475569) to Color(0xFF0F172A)
            lower.contains("wikipedia") -> Color(0xFF94A3B8) to Color(0xFF334155)
            lower.contains("habr") -> Color(0xFF38BDF8) to Color(0xFF4F46E5)
            lower.contains("google") -> Color(0xFF4285F4) to Color(0xFF1D4ED8)
            lower.contains("vk.com") || lower.contains("vk.ru") -> Color(0xFF3B82F6) to Color(0xFF1D4ED8)
            lower.contains("instagram") -> Color(0xFFF472B6) to Color(0xFF7C3AED)
            lower.contains("twitter") || lower.contains("x.com") -> Color(0xFF334155) to Color(0xFF020617)
            lower.contains("reddit") -> Color(0xFFFB923C) to Color(0xFFDC2626)
            lower.contains("spotify") -> Color(0xFF22C55E) to Color(0xFF15803D)
            lower.contains("discord") -> Color(0xFF818CF8) to Color(0xFF4338CA)
            else -> fallbackPrimary to fallbackSecondary
        }
    }

    @Composable
    fun QuickSiteGlyph(url: String, title: String, tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) {
        val lower = url.lowercase()
        val config = LocalOretmIconConfig.current
        val mono = IconStyleEngine.isOutlineMono(config.style)
        when {
            lower.contains("youtube") || lower.contains("youtu.be") -> Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                val w = this.size.width; val h = this.size.height
                if (!mono) {
                    drawRoundRect(
                        Brush.verticalGradient(listOf(Color(0xFFFF4D4D), Color(0xFFDC2626))),
                        Offset(w * 0.08f, h * 0.19f), Size(w * 0.84f, h * 0.62f), CornerRadius(w * 0.18f)
                    )
                    drawRoundRect(
                        Color.White.copy(alpha = 0.35f),
                        Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.22f), CornerRadius(w * 0.12f)
                    )
                    val play = Path().apply {
                        moveTo(w * 0.42f, h * 0.35f); lineTo(w * 0.66f, h * 0.50f); lineTo(w * 0.42f, h * 0.65f); close()
                    }
                    drawPath(play, Color.White)
                } else {
                    drawRoundRect(tint, Offset(w * 0.10f, h * 0.20f), Size(w * 0.80f, h * 0.60f), CornerRadius(w * 0.18f), style = strokeStyle())
                    val play = Path().apply { moveTo(w * 0.42f, h * 0.36f); lineTo(w * 0.65f, h * 0.50f); lineTo(w * 0.42f, h * 0.64f); close() }
                    drawPath(play, tint, style = strokeStyle())
                }
            }
            lower.contains("telegram") || lower.contains("t.me") -> Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                val w = this.size.width; val h = this.size.height
                val outer = Path().apply {
                    moveTo(w * 0.10f, h * 0.48f); lineTo(w * 0.88f, h * 0.18f)
                    lineTo(w * 0.72f, h * 0.84f); lineTo(w * 0.48f, h * 0.64f); close()
                }
                val fold = Path().apply {
                    moveTo(w * 0.42f, h * 0.58f); lineTo(w * 0.88f, h * 0.18f)
                    lineTo(w * 0.52f, h * 0.68f); lineTo(w * 0.46f, h * 0.82f); close()
                }
                if (!mono) {
                    drawPath(outer, Brush.linearGradient(listOf(Color.White, Color(0xFFDBEAFE))))
                    drawPath(fold, Color(0xFF93C5FD))
                } else {
                    drawPath(outer, tint, style = strokeStyle())
                    drawLine(tint, Offset(w * 0.46f, h * 0.60f), Offset(w * 0.86f, h * 0.20f), strokeStyle().width, StrokeCap.Round)
                }
            }
            lower.contains("github") -> Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                val w = this.size.width; val h = this.size.height
                val fill = if (mono) tint else Color.White
                if (!mono) {
                    // Detailed Octocat-inspired 3D head silhouette
                    val head = Path().apply {
                        moveTo(w * 0.26f, h * 0.38f)
                        lineTo(w * 0.24f, h * 0.16f)
                        lineTo(w * 0.40f, h * 0.26f)
                        quadraticTo(w * 0.50f, h * 0.23f, w * 0.60f, h * 0.26f)
                        lineTo(w * 0.76f, h * 0.16f)
                        lineTo(w * 0.74f, h * 0.38f)
                        cubicTo(w * 0.86f, h * 0.52f, w * 0.78f, h * 0.74f, w * 0.60f, h * 0.76f)
                        lineTo(w * 0.60f, h * 0.88f)
                        lineTo(w * 0.40f, h * 0.88f)
                        lineTo(w * 0.40f, h * 0.76f)
                        cubicTo(w * 0.22f, h * 0.74f, w * 0.14f, h * 0.52f, w * 0.26f, h * 0.38f)
                        close()
                    }
                    drawPath(head, Brush.verticalGradient(listOf(Color.White, Color(0xFFCBD5E1))))
                    drawCircle(Color(0xFF0F172A), w * 0.055f, Offset(w * 0.40f, h * 0.52f))
                    drawCircle(Color(0xFF0F172A), w * 0.055f, Offset(w * 0.60f, h * 0.52f))
                } else {
                    val left = Path().apply { moveTo(w * 0.38f, h * 0.28f); lineTo(w * 0.16f, h * 0.50f); lineTo(w * 0.38f, h * 0.72f) }
                    val right = Path().apply { moveTo(w * 0.62f, h * 0.28f); lineTo(w * 0.84f, h * 0.50f); lineTo(w * 0.62f, h * 0.72f) }
                    drawPath(left, fill, style = strokeStyle())
                    drawPath(right, fill, style = strokeStyle())
                    drawLine(fill, Offset(w * 0.56f, h * 0.24f), Offset(w * 0.44f, h * 0.76f), strokeStyle().width, StrokeCap.Round)
                }
            }
            lower.contains("wikipedia") -> Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                val w = this.size.width; val h = this.size.height
                val fg = if (mono) tint else Color.White
                val sw = (w * 0.105f).coerceAtLeast(1.8.dp.toPx())
                val st = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
                if (!mono) {
                    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent), Offset(w * 0.5f, h * 0.5f), w * 0.48f), w * 0.48f, Offset(w * 0.5f, h * 0.5f))
                }
                val w1 = Path().apply { moveTo(w * 0.12f, h * 0.28f); lineTo(w * 0.34f, h * 0.76f); lineTo(w * 0.52f, h * 0.32f) }
                val w2 = Path().apply { moveTo(w * 0.40f, h * 0.28f); lineTo(w * 0.62f, h * 0.76f); lineTo(w * 0.88f, h * 0.28f) }
                drawPath(w1, fg, style = st)
                drawPath(w2, fg, style = st)
                drawLine(fg.copy(alpha = 0.75f), Offset(w * 0.10f, h * 0.28f), Offset(w * 0.24f, h * 0.28f), sw * 0.7f, StrokeCap.Round)
                drawLine(fg.copy(alpha = 0.75f), Offset(w * 0.76f, h * 0.28f), Offset(w * 0.90f, h * 0.28f), sw * 0.7f, StrokeCap.Round)
            }
            lower.contains("habr") -> Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                val w = this.size.width; val h = this.size.height
                val fg = if (mono) tint else Color.White
                val st = Stroke(width = (w * 0.14f).coerceAtLeast(2.dp.toPx()), cap = StrokeCap.Round)
                drawLine(fg, Offset(w * 0.28f, h * 0.20f), Offset(w * 0.28f, h * 0.80f), st.width, StrokeCap.Round)
                drawLine(fg, Offset(w * 0.72f, h * 0.20f), Offset(w * 0.72f, h * 0.80f), st.width, StrokeCap.Round)
                drawLine(fg, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), st.width, StrokeCap.Round)
            }
            lower.contains("instagram") -> Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                val w = this.size.width; val h = this.size.height
                val fg = if (mono) tint else Color.White
                val st = Stroke(width = (w * 0.09f).coerceAtLeast(1.5.dp.toPx()))
                drawRoundRect(fg, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), CornerRadius(w * 0.20f), style = st)
                drawCircle(fg, w * 0.16f, Offset(w * 0.5f, h * 0.5f), style = st)
                drawCircle(fg, w * 0.048f, Offset(w * 0.69f, h * 0.31f))
            }
            lower.contains("twitter") || lower.contains("x.com") -> Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                val w = this.size.width; val h = this.size.height
                val fg = if (mono) tint else Color.White
                drawLine(fg, Offset(w * 0.22f, h * 0.20f), Offset(w * 0.78f, h * 0.80f), w * 0.13f, StrokeCap.Round)
                drawLine(fg, Offset(w * 0.78f, h * 0.20f), Offset(w * 0.22f, h * 0.80f), w * 0.09f, StrokeCap.Round)
            }
            lower.contains("google") -> {
                if (!mono && config.palette.isMulticolor) {
                    Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                        val w = this.size.width; val h = this.size.height
                        drawCircle(Color.White, w * 0.44f, Offset(w * 0.5f, h * 0.5f))
                        val tl = Offset(w * 0.22f, h * 0.22f)
                        val sz = Size(w * 0.56f, h * 0.56f)
                        val gSt = Stroke(width = w * 0.145f, cap = StrokeCap.Butt)
                        drawArc(Color(0xFFEA4335), -145f, 108f, false, tl, sz, style = gSt)
                        drawArc(Color(0xFFFBBC05), 140f, 75f, false, tl, sz, style = gSt)
                        drawArc(Color(0xFF34A853), 40f, 102f, false, tl, sz, style = gSt)
                        drawArc(Color(0xFF4285F4), -6f, 48f, false, tl, sz, style = gSt)
                        drawLine(Color(0xFF4285F4), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.81f, h * 0.50f), w * 0.135f, StrokeCap.Butt)
                    }
                } else {
                    SearchEngineGlyph(SearchEngine.GOOGLE, modifier = modifier, size = size)
                }
            }
            else -> Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
                val w = this.size.width; val h = this.size.height
                val fg = if (mono) tint else Color.White
                val r = w * 0.36f
                val stroke = Stroke(width = (w * 0.08f).coerceAtLeast(1.4.dp.toPx()), cap = StrokeCap.Round)
                if (!mono) {
                    drawCircle(fg.copy(alpha = 0.22f), r, Offset(w * 0.5f, h * 0.5f))
                }
                drawCircle(fg, r, Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawOval(fg, Offset(w * 0.33f, h * 0.14f), Size(w * 0.34f, h * 0.72f), style = stroke)
                drawLine(fg, Offset(w * 0.15f, h * 0.50f), Offset(w * 0.85f, h * 0.50f), stroke.width, StrokeCap.Round)
            }
        }
    }
}
