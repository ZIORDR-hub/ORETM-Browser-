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
import androidx.compose.foundation.layout.padding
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
            Canvas(modifier = Modifier.size(size)) {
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
                    .border(1.dp, ext.glassBorder, CircleShape)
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
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val sw = (w * 0.14f).coerceAtLeast(1.8.dp.toPx())
            val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (engine) {
                SearchEngine.ORETM -> {
                    val c = Offset(w * 0.5f, h * 0.5f)
                    if (!mono) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF818CF8).copy(alpha = 0.35f), Color.Transparent),
                                center = c,
                                radius = w * 0.52f
                            ),
                            radius = w * 0.52f,
                            center = c
                        )
                        drawCircle(
                            brush = Brush.linearGradient(
                                listOf(Color(0xFF6366F1), Color(0xFF0EA5E9))
                            ),
                            radius = w * 0.42f,
                            center = c
                        )
                        drawCircle(Color.White, w * 0.20f, c, style = Stroke(width = w * 0.11f))
                    } else {
                        drawCircle(paletteTint, w * 0.36f, c, style = stroke)
                        drawCircle(paletteTint, w * 0.10f, c)
                    }
                }
                SearchEngine.GOOGLE -> {
                    val arcTopLeft = Offset(w * 0.16f, h * 0.16f)
                    val arcSize = Size(w * 0.68f, h * 0.68f)
                    val gStroke = Stroke(width = w * 0.17f, cap = StrokeCap.Butt)
                    if (!mono && config.palette.isMulticolor) {
                        // Subtle glow halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0xFF4285F4).copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(w * 0.5f, h * 0.5f),
                                radius = w * 0.52f
                            ),
                            radius = w * 0.52f,
                            center = Offset(w * 0.5f, h * 0.5f)
                        )
                        drawArc(Color(0xFFEA4335), -145f, 108f, false, arcTopLeft, arcSize, style = gStroke)
                        drawArc(Color(0xFFFBBC05), 140f, 75f, false, arcTopLeft, arcSize, style = gStroke)
                        drawArc(Color(0xFF34A853), 40f, 102f, false, arcTopLeft, arcSize, style = gStroke)
                        drawArc(Color(0xFF4285F4), -6f, 48f, false, arcTopLeft, arcSize, style = gStroke)
                        drawLine(Color(0xFF4285F4), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.88f, h * 0.50f), w * 0.16f, StrokeCap.Butt)
                        drawArc(Color.White.copy(alpha = 0.35f), -135f, 55f, false, Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.60f), style = Stroke(width = w * 0.04f, cap = StrokeCap.Round))
                    } else {
                        drawArc(paletteTint, -35f, -280f, false, arcTopLeft, arcSize, style = gStroke)
                        drawLine(paletteTint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), w * 0.15f, StrokeCap.Round)
                    }
                }
                SearchEngine.DUCKDUCKGO -> {
                    val c = Offset(w * 0.5f, h * 0.5f)
                    if (!mono) {
                        drawCircle(Brush.verticalGradient(listOf(Color(0xFFFF7A59), Color(0xFFDE5833))), w * 0.44f, c)
                        drawCircle(Color.White, w * 0.24f, Offset(w * 0.46f, h * 0.48f))
                        val beak = Path().apply {
                            moveTo(w * 0.54f, h * 0.46f); lineTo(w * 0.80f, h * 0.42f); lineTo(w * 0.74f, h * 0.58f); close()
                        }
                        drawPath(beak, Color(0xFFFBBF24))
                        drawCircle(Color(0xFF0F172A), w * 0.055f, Offset(w * 0.42f, h * 0.42f))
                    } else {
                        drawCircle(paletteTint, w * 0.38f, c, style = stroke)
                    }
                }
                SearchEngine.YANDEX -> {
                    if (!mono) {
                        drawCircle(Brush.verticalGradient(listOf(Color(0xFFFF5A4E), Color(0xFFDC2626))), w * 0.44f, Offset(w * 0.5f, h * 0.5f))
                    }
                    val yaColor = if (mono) paletteTint else Color.White
                    val ya = Path().apply {
                        moveTo(w * 0.64f, h * 0.76f)
                        lineTo(w * 0.64f, h * 0.24f)
                        lineTo(w * 0.44f, h * 0.24f)
                        cubicTo(w * 0.28f, h * 0.24f, w * 0.28f, h * 0.50f, w * 0.46f, h * 0.50f)
                        lineTo(w * 0.64f, h * 0.50f)
                        moveTo(w * 0.48f, h * 0.50f)
                        lineTo(w * 0.32f, h * 0.76f)
                    }
                    drawPath(ya, yaColor, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                SearchEngine.BING -> {
                    val bing = Path().apply {
                        moveTo(w * 0.28f, h * 0.16f)
                        lineTo(w * 0.28f, h * 0.78f)
                        lineTo(w * 0.54f, h * 0.88f)
                        lineTo(w * 0.78f, h * 0.64f)
                        lineTo(w * 0.46f, h * 0.48f)
                        lineTo(w * 0.58f, h * 0.34f)
                        close()
                    }
                    if (!mono) {
                        drawPath(bing, Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF0284C7))))
                        drawPath(bing, Color.White.copy(alpha = 0.35f), style = Stroke(width = 0.9.dp.toPx()))
                    } else {
                        drawPath(bing, paletteTint, style = stroke)
                    }
                }
                SearchEngine.BRAVE -> {
                    val shield = Path().apply {
                        moveTo(w * 0.50f, h * 0.12f)
                        lineTo(w * 0.84f, h * 0.26f)
                        lineTo(w * 0.75f, h * 0.72f)
                        lineTo(w * 0.50f, h * 0.88f)
                        lineTo(w * 0.25f, h * 0.72f)
                        lineTo(w * 0.16f, h * 0.26f)
                        close()
                    }
                    if (!mono) {
                        drawPath(shield, Brush.verticalGradient(listOf(Color(0xFFFB923C), Color(0xFFEA580C), Color(0xFFDC2626))))
                        drawPath(shield, Color.White.copy(alpha = 0.45f), style = Stroke(width = 0.9.dp.toPx()))
                        drawCircle(Color.White, w * 0.12f, Offset(w * 0.50f, h * 0.48f))
                    } else {
                        drawPath(shield, paletteTint, style = stroke)
                    }
                }
                SearchEngine.STARTPAGE -> {
                    val lensCenter = Offset(w * 0.44f, h * 0.44f)
                    if (!mono) {
                        drawCircle(paletteTint.copy(alpha = 0.25f), w * 0.27f, lensCenter)
                    }
                    drawCircle(paletteTint, w * 0.26f, lensCenter, style = stroke)
                    drawLine(paletteTint, Offset(w * 0.63f, h * 0.63f), Offset(w * 0.84f, h * 0.84f), sw, StrokeCap.Round)
                    drawCircle(if (mono) paletteTint else Color.White, w * 0.08f, lensCenter)
                }
                SearchEngine.ECOSIA -> {
                    val leaf = Path().apply {
                        moveTo(w * 0.22f, h * 0.78f)
                        cubicTo(w * 0.20f, h * 0.32f, w * 0.52f, h * 0.14f, w * 0.82f, h * 0.18f)
                        cubicTo(w * 0.82f, h * 0.56f, w * 0.62f, h * 0.80f, w * 0.22f, h * 0.78f)
                        close()
                    }
                    if (!mono) {
                        drawPath(leaf, Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF059669))))
                        drawLine(Color.White.copy(alpha = 0.72f), Offset(w * 0.24f, h * 0.76f), Offset(w * 0.64f, h * 0.38f), 1.3.dp.toPx(), StrokeCap.Round)
                    } else {
                        drawPath(leaf, paletteTint, style = stroke)
                    }
                }
            }
        }
    }

    @Composable
    fun Search(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val s = this.size.width
            val r = s * 0.29f
            val c = Offset(s * 0.43f, s * 0.43f)
            val st = strokeStyle()
            // Subtle inner lens sheen arc for minimalist double-contour craft
            drawCircle(color = tint.copy(alpha = 0.14f), radius = r * 0.80f, center = c)
            drawArc(
                color = tint.copy(alpha = 0.45f),
                startAngle = 205f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.62f, c.y - r * 0.62f),
                size = Size(r * 1.24f, r * 1.24f),
                style = Stroke(width = st.width * 0.65f, cap = StrokeCap.Round)
            )
            drawCircle(color = tint, radius = r, center = c, style = st)
            drawLine(
                color = tint,
                start = Offset(c.x + r * 0.72f, c.y + r * 0.72f),
                end = Offset(s * 0.85f, s * 0.85f),
                strokeWidth = st.width,
                cap = StrokeCap.Round
            )
        }
    }

    @Composable
    fun Lock(modifier: Modifier = Modifier, size: Dp = 18.dp, isSecure: Boolean = true, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.20f, h * 0.44f),
                size = Size(w * 0.60f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                style = stroke
            )
            val shacklePath = Path().apply {
                moveTo(w * 0.32f, h * 0.44f)
                lineTo(w * 0.32f, h * 0.30f)
                arcTo(
                    rect = Rect(w * 0.32f, h * 0.14f, w * 0.68f, h * 0.46f),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = if (isSecure) 180f else 135f,
                    forceMoveTo = false
                )
                if (isSecure) lineTo(w * 0.68f, h * 0.44f)
            }
            drawPath(path = shacklePath, color = tint, style = stroke)
            drawCircle(color = tint, radius = w * 0.055f, center = Offset(w * 0.5f, h * 0.65f))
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
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.84f, h * 0.24f)
                lineTo(w * 0.84f, h * 0.50f)
                cubicTo(w * 0.84f, h * 0.72f, w * 0.67f, h * 0.84f, w * 0.50f, h * 0.91f)
                cubicTo(w * 0.33f, h * 0.84f, w * 0.16f, h * 0.72f, w * 0.16f, h * 0.50f)
                lineTo(w * 0.16f, h * 0.24f)
                close()
            }
            val innerPath = Path().apply {
                moveTo(w * 0.50f, h * 0.21f)
                lineTo(w * 0.74f, h * 0.31f)
                lineTo(w * 0.74f, h * 0.49f)
                cubicTo(w * 0.74f, h * 0.65f, w * 0.62f, h * 0.75f, w * 0.50f, h * 0.80f)
                cubicTo(w * 0.38f, h * 0.75f, w * 0.26f, h * 0.65f, w * 0.26f, h * 0.49f)
                lineTo(w * 0.26f, h * 0.31f)
                close()
            }
            val check = Path().apply {
                moveTo(w * 0.37f, h * 0.51f)
                lineTo(w * 0.46f, h * 0.60f)
                lineTo(w * 0.64f, h * 0.41f)
            }
            val st = strokeStyle()
            val innerStroke = Stroke(width = st.width * 0.55f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            if (useGradient) {
                val brush = Brush.linearGradient(listOf(tint, ext.gradientEnd))
                drawPath(path = innerPath, color = tint.copy(alpha = 0.12f))
                drawPath(path = innerPath, color = tint.copy(alpha = 0.38f), style = innerStroke)
                drawPath(path = path, brush = brush, style = st)
                drawPath(path = check, brush = brush, style = st)
            } else {
                drawPath(path = innerPath, color = tint.copy(alpha = 0.12f))
                drawPath(path = innerPath, color = tint.copy(alpha = 0.38f), style = innerStroke)
                drawPath(path = path, color = tint, style = st)
                drawPath(path = check, color = tint, style = st)
            }
        }
    }

    @Composable
    fun BrushCustomize(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            val handle = Path().apply {
                moveTo(w * 0.78f, h * 0.14f)
                lineTo(w * 0.46f, h * 0.50f)
                lineTo(w * 0.54f, h * 0.58f)
                lineTo(w * 0.86f, h * 0.22f)
                close()
            }
            drawPath(handle, tint.copy(alpha = 0.28f))
            drawPath(handle, tint, style = stroke)
            val tip = Path().apply {
                moveTo(w * 0.44f, h * 0.52f)
                cubicTo(w * 0.26f, h * 0.52f, w * 0.22f, h * 0.72f, w * 0.14f, h * 0.84f)
                cubicTo(w * 0.30f, h * 0.84f, w * 0.48f, h * 0.76f, w * 0.52f, h * 0.58f)
                close()
            }
            drawPath(tip, Brush.linearGradient(listOf(tint, tint.copy(alpha = 0.42f))))
            drawPath(tip, tint, style = stroke)
            drawCircle(Color.White.copy(alpha = 0.60f), radius = w * 0.045f, center = Offset(w * 0.74f, h * 0.26f))
        }
    }

    @Composable
    fun QrCode(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            val r = CornerRadius(3.dp.toPx())
            drawRoundRect(tint.copy(alpha = 0.20f), Offset(w * 0.15f, h * 0.15f), Size(w * 0.28f, h * 0.28f), r)
            drawRoundRect(tint.copy(alpha = 0.20f), Offset(w * 0.57f, h * 0.15f), Size(w * 0.28f, h * 0.28f), r)
            drawRoundRect(tint.copy(alpha = 0.20f), Offset(w * 0.15f, h * 0.57f), Size(w * 0.28f, h * 0.28f), r)
            drawRoundRect(tint, Offset(w * 0.15f, h * 0.15f), Size(w * 0.28f, h * 0.28f), r, stroke)
            drawRoundRect(tint, Offset(w * 0.57f, h * 0.15f), Size(w * 0.28f, h * 0.28f), r, stroke)
            drawRoundRect(tint, Offset(w * 0.15f, h * 0.57f), Size(w * 0.28f, h * 0.28f), r, stroke)
            drawCircle(tint, w * 0.048f, Offset(w * 0.29f, h * 0.29f))
            drawCircle(tint, w * 0.048f, Offset(w * 0.71f, h * 0.29f))
            drawCircle(tint, w * 0.048f, Offset(w * 0.29f, h * 0.71f))
            drawRoundRect(tint, Offset(w * 0.58f, h * 0.58f), Size(w * 0.12f, h * 0.12f), CornerRadius(1.5.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.73f, h * 0.73f), Size(w * 0.12f, h * 0.12f), CornerRadius(1.5.dp.toPx()))
            drawRoundRect(tint.copy(alpha = 0.6f), Offset(w * 0.73f, h * 0.58f), Size(w * 0.11f, h * 0.11f), CornerRadius(1.5.dp.toPx()))
        }
    }

    @Composable
    fun Share(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            val pLeft = Offset(w * 0.24f, h * 0.50f)
            val pTop = Offset(w * 0.74f, h * 0.24f)
            val pBottom = Offset(w * 0.74f, h * 0.76f)
            drawLine(tint, pLeft, pTop, stroke.width, StrokeCap.Round)
            drawLine(tint, pLeft, pBottom, stroke.width, StrokeCap.Round)
            listOf(pLeft, pTop, pBottom).forEach { center ->
                drawCircle(tint.copy(alpha = 0.30f), radius = w * 0.12f, center = center)
                drawCircle(tint, radius = w * 0.105f, center = center, style = stroke)
                drawCircle(Color.White.copy(alpha = 0.45f), radius = w * 0.032f, center = Offset(center.x - w * 0.03f, center.y - h * 0.03f))
            }
        }
    }

    @Composable
    fun FindInPage(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.16f), Offset(w * 0.18f, h * 0.14f), Size(w * 0.58f, h * 0.72f), CornerRadius(4.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.18f, h * 0.14f), Size(w * 0.58f, h * 0.72f), CornerRadius(4.dp.toPx()), stroke)
            drawLine(tint.copy(alpha = 0.75f), Offset(w * 0.30f, h * 0.32f), Offset(w * 0.60f, h * 0.32f), stroke.width, StrokeCap.Round)
            drawCircle(tint.copy(alpha = 0.25f), radius = w * 0.15f, center = Offset(w * 0.58f, h * 0.60f))
            drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.58f, h * 0.60f), style = stroke)
            drawLine(tint, Offset(w * 0.69f, h * 0.71f), Offset(w * 0.85f, h * 0.87f), stroke.width * 1.1f, StrokeCap.Round)
        }
    }

    @Composable
    fun Wallpaper(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.64f), CornerRadius(4.dp.toPx()), stroke)
            drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.34f, h * 0.38f), style = stroke)
            val hill = Path().apply {
                moveTo(w * 0.16f, h * 0.72f)
                lineTo(w * 0.44f, h * 0.48f)
                lineTo(w * 0.60f, h * 0.62f)
                lineTo(w * 0.72f, h * 0.52f)
                lineTo(w * 0.84f, h * 0.72f)
            }
            drawPath(hill, tint, style = stroke)
        }
    }

    @Composable
    fun Incognito(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            val hat = Path().apply {
                moveTo(w * 0.26f, h * 0.45f)
                lineTo(w * 0.35f, h * 0.18f)
                lineTo(w * 0.50f, h * 0.22f)
                lineTo(w * 0.65f, h * 0.18f)
                lineTo(w * 0.74f, h * 0.45f)
            }
            drawPath(path = hat, color = tint, style = stroke)
            drawLine(tint, Offset(w * 0.12f, h * 0.45f), Offset(w * 0.88f, h * 0.45f), stroke.width, StrokeCap.Round)
            val r = w * 0.135f
            drawCircle(color = tint, radius = r, center = Offset(w * 0.32f, h * 0.70f), style = stroke)
            drawCircle(color = tint, radius = r, center = Offset(w * 0.68f, h * 0.70f), style = stroke)
            drawLine(tint, Offset(w * 0.455f, h * 0.68f), Offset(w * 0.545f, h * 0.68f), stroke.width, StrokeCap.Round)
        }
    }

    @Composable
    fun ArrowBack(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.64f, h * 0.20f)
                lineTo(w * 0.32f, h * 0.50f)
                lineTo(w * 0.64f, h * 0.80f)
            }
            drawPath(path = path, color = tint, style = strokeStyle())
        }
    }

    @Composable
    fun ArrowForward(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.36f, h * 0.20f)
                lineTo(w * 0.68f, h * 0.50f)
                lineTo(w * 0.36f, h * 0.80f)
            }
            drawPath(path = path, color = tint, style = strokeStyle())
        }
    }

    @Composable
    fun ChevronDown(modifier: Modifier = Modifier, size: Dp = 14.dp, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.22f, h * 0.36f)
                lineTo(w * 0.50f, h * 0.66f)
                lineTo(w * 0.78f, h * 0.36f)
            }
            drawPath(path = path, color = tint, style = strokeStyle())
        }
    }

    @Composable
    fun Home(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val st = strokeStyle()
            val path = Path().apply {
                moveTo(w * 0.16f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.16f)
                lineTo(w * 0.84f, h * 0.44f)
                lineTo(w * 0.84f, h * 0.82f)
                quadraticTo(w * 0.84f, h * 0.86f, w * 0.78f, h * 0.86f)
                lineTo(w * 0.22f, h * 0.86f)
                quadraticTo(w * 0.16f, h * 0.86f, w * 0.16f, h * 0.82f)
                close()
            }
            // Subtle inner roof ridge accent + arched doorway
            val ridge = Path().apply {
                moveTo(w * 0.27f, h * 0.45f)
                lineTo(w * 0.50f, h * 0.26f)
                lineTo(w * 0.73f, h * 0.45f)
            }
            val door = Path().apply {
                moveTo(w * 0.41f, h * 0.86f)
                lineTo(w * 0.41f, h * 0.64f)
                quadraticTo(w * 0.50f, h * 0.55f, w * 0.59f, h * 0.64f)
                lineTo(w * 0.59f, h * 0.86f)
            }
            drawPath(path = path, color = tint.copy(alpha = 0.08f))
            drawPath(path = path, color = tint, style = st)
            drawPath(path = ridge, color = tint.copy(alpha = 0.35f), style = Stroke(width = st.width * 0.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(path = door, color = tint, style = Stroke(width = st.width * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }

    @Composable
    fun MenuDots(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val r = 2.0.dp.toPx()
            listOf(0.22f, 0.50f, 0.78f).forEach { yf ->
                drawCircle(tint.copy(alpha = 0.22f), r * 1.45f, Offset(w * 0.5f, h * yf))
                drawCircle(tint, r, Offset(w * 0.5f, h * yf))
                drawCircle(Color.White.copy(alpha = 0.45f), r * 0.36f, Offset(w * 0.47f, h * yf - r * 0.32f))
            }
        }
    }

    @Composable
    fun Refresh(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val r = w * 0.33f
            val st = strokeStyle()
            drawCircle(tint.copy(alpha = 0.10f), r * 0.92f, Offset(w * 0.5f, h * 0.5f))
            drawArc(
                color = tint.copy(alpha = 0.35f),
                startAngle = 30f,
                sweepAngle = 215f,
                useCenter = false,
                topLeft = Offset(w * 0.5f - r * 0.68f, h * 0.5f - r * 0.68f),
                size = Size(r * 1.36f, r * 1.36f),
                style = Stroke(width = st.width * 0.6f, cap = StrokeCap.Round)
            )
            drawArc(
                color = tint,
                startAngle = -52f,
                sweepAngle = 295f,
                useCenter = false,
                topLeft = Offset(w * 0.5f - r, h * 0.5f - r),
                size = Size(r * 2, r * 2),
                style = Stroke(width = st.width * 1.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            val arrow = Path().apply {
                moveTo(w * 0.72f, h * 0.13f)
                lineTo(w * 0.85f, h * 0.34f)
                lineTo(w * 0.60f, h * 0.36f)
                close()
            }
            drawPath(path = arrow, color = tint)
        }
    }

    @Composable
    fun Close(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = (STROKE_DP + 0.2f).dp.toPx()
            drawLine(tint, Offset(w * 0.24f, h * 0.24f), Offset(w * 0.76f, h * 0.76f), s, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), s, StrokeCap.Round)
        }
    }

    @Composable
    fun Plus(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = (STROKE_DP + 0.3f).dp.toPx()
            drawCircle(tint.copy(alpha = 0.14f), w * 0.40f, Offset(w * 0.5f, h * 0.5f))
            drawLine(tint, Offset(w * 0.5f, h * 0.22f), Offset(w * 0.5f, h * 0.78f), s, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.22f, h * 0.5f), Offset(w * 0.78f, h * 0.5f), s, StrokeCap.Round)
        }
    }

    @Composable
    fun Mic(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            // Volumetric filled mic capsule with top specular gloss
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.72f))),
                topLeft = Offset(w * 0.36f, h * 0.13f),
                size = Size(w * 0.28f, h * 0.46f),
                cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.42f),
                topLeft = Offset(w * 0.41f, h * 0.18f),
                size = Size(w * 0.08f, h * 0.24f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
            drawArc(
                color = tint,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.24f, h * 0.29f),
                size = Size(w * 0.52f, h * 0.43f),
                style = stroke
            )
            drawLine(tint, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.87f), stroke.width * 1.1f, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.34f, h * 0.87f), Offset(w * 0.66f, h * 0.87f), stroke.width * 1.1f, StrokeCap.Round)
        }
    }

    @Composable
    fun Bookmark(modifier: Modifier = Modifier, size: Dp = 20.dp, filled: Boolean = false, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.26f, h * 0.15f)
                lineTo(w * 0.74f, h * 0.15f)
                lineTo(w * 0.74f, h * 0.86f)
                lineTo(w * 0.50f, h * 0.67f)
                lineTo(w * 0.26f, h * 0.86f)
                close()
            }
            if (filled) {
                drawPath(path, Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.75f))))
            } else {
                drawPath(path, tint.copy(alpha = 0.20f))
            }
            drawPath(path = path, color = tint, style = strokeStyle())
            drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.34f, h * 0.22f), Offset(w * 0.66f, h * 0.22f), 1.dp.toPx(), StrokeCap.Round)
        }
    }

    @Composable
    fun History(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val r = w * 0.34f
            val st = strokeStyle()
            drawCircle(color = tint.copy(alpha = 0.10f), radius = r * 0.76f, center = Offset(w * 0.5f, h * 0.5f))
            drawCircle(
                color = tint.copy(alpha = 0.32f),
                radius = r * 0.76f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = st.width * 0.5f)
            )
            drawArc(
                color = tint,
                startAngle = -140f,
                sweepAngle = 295f,
                useCenter = false,
                topLeft = Offset(w * 0.5f - r, h * 0.5f - r),
                size = Size(r * 2, r * 2),
                style = st
            )
            val arrow = Path().apply {
                moveTo(w * 0.15f, h * 0.24f)
                lineTo(w * 0.18f, h * 0.42f)
                lineTo(w * 0.35f, h * 0.38f)
            }
            drawPath(path = arrow, color = tint, style = st)
            drawLine(tint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.31f), st.width * 0.9f, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.64f, h * 0.58f), st.width * 0.9f, StrokeCap.Round)
            drawCircle(tint, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.50f))
        }
    }

    @Composable
    fun Download(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val st = strokeStyle()
            drawRoundRect(
                color = tint.copy(alpha = 0.14f),
                topLeft = Offset(w * 0.23f, h * 0.72f),
                size = Size(w * 0.54f, h * 0.11f),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            drawLine(tint.copy(alpha = 0.35f), Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.26f), st.width * 0.6f, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.64f), st.width, StrokeCap.Round)
            val arrow = Path().apply {
                moveTo(w * 0.33f, h * 0.48f)
                lineTo(w * 0.50f, h * 0.66f)
                lineTo(w * 0.67f, h * 0.48f)
            }
            drawPath(path = arrow, color = tint, style = st)
            val tray = Path().apply {
                moveTo(w * 0.20f, h * 0.68f)
                lineTo(w * 0.20f, h * 0.80f)
                quadraticTo(w * 0.20f, h * 0.85f, w * 0.26f, h * 0.85f)
                lineTo(w * 0.74f, h * 0.85f)
                quadraticTo(w * 0.80f, h * 0.85f, w * 0.80f, h * 0.80f)
                lineTo(w * 0.80f, h * 0.68f)
            }
            drawPath(path = tray, color = tint, style = st)
        }
    }

    @Composable
    fun ReaderMode(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(tint.copy(alpha = 0.28f), tint.copy(alpha = 0.10f))),
                topLeft = Offset(w * 0.18f, h * 0.14f),
                size = Size(w * 0.64f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
            )
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.18f, h * 0.14f),
                size = Size(w * 0.64f, h * 0.72f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = stroke
            )
            drawLine(tint, Offset(w * 0.31f, h * 0.34f), Offset(w * 0.69f, h * 0.34f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.31f, h * 0.50f), Offset(w * 0.69f, h * 0.50f), stroke.width, StrokeCap.Round)
            drawLine(tint.copy(alpha = 0.8f), Offset(w * 0.31f, h * 0.66f), Offset(w * 0.55f, h * 0.66f), stroke.width, StrokeCap.Round)
        }
    }

    @Composable
    fun Settings(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)
            val stroke = strokeStyle()
            val outerR = w * 0.31f
            drawCircle(
                brush = Brush.radialGradient(listOf(tint.copy(alpha = 0.34f), tint.copy(alpha = 0.08f)), center, outerR),
                radius = outerR,
                center = center
            )
            drawCircle(color = tint, radius = w * 0.13f, center = center, style = stroke)
            drawCircle(color = tint, radius = outerR, center = center, style = stroke)
            for (angle in 0 until 360 step 45) {
                val rad = Math.toRadians(angle.toDouble())
                val start = Offset(
                    center.x + (outerR * 0.96f * kotlin.math.cos(rad)).toFloat(),
                    center.y + (outerR * 0.96f * kotlin.math.sin(rad)).toFloat()
                )
                val end = Offset(
                    center.x + (w * 0.44f * kotlin.math.cos(rad)).toFloat(),
                    center.y + (w * 0.44f * kotlin.math.sin(rad)).toFloat()
                )
                drawLine(tint, start, end, stroke.width * 1.15f, StrokeCap.Round)
            }
            drawCircle(Color.White.copy(alpha = 0.5f), radius = w * 0.045f, center = Offset(center.x - w * 0.03f, center.y - h * 0.03f))
        }
    }

    @Composable
    fun Palette(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            drawCircle(color = tint, radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
            drawCircle(color = tint, radius = w * 0.06f, center = Offset(w * 0.36f, h * 0.42f))
            drawCircle(color = tint, radius = w * 0.06f, center = Offset(w * 0.52f, h * 0.33f))
            drawCircle(color = tint, radius = w * 0.06f, center = Offset(w * 0.65f, h * 0.48f))
            drawCircle(color = tint, radius = w * 0.07f, center = Offset(w * 0.48f, h * 0.66f), style = stroke)
        }
    }

    @Composable
    fun TextScale(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            val bigA = Path().apply {
                moveTo(w * 0.14f, h * 0.78f)
                lineTo(w * 0.35f, h * 0.22f)
                lineTo(w * 0.56f, h * 0.78f)
            }
            drawPath(bigA, tint, style = stroke)
            drawLine(tint, Offset(w * 0.22f, h * 0.60f), Offset(w * 0.48f, h * 0.60f), stroke.width, StrokeCap.Round)
            val smallA = Path().apply {
                moveTo(w * 0.60f, h * 0.78f)
                lineTo(w * 0.73f, h * 0.44f)
                lineTo(w * 0.86f, h * 0.78f)
            }
            drawPath(smallA, tint, style = stroke)
            drawLine(tint, Offset(w * 0.65f, h * 0.66f), Offset(w * 0.81f, h * 0.66f), stroke.width, StrokeCap.Round)
        }
    }

    @Composable
    fun DarkMoon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.68f, h * 0.20f)
                cubicTo(w * 0.36f, h * 0.20f, w * 0.20f, h * 0.45f, w * 0.32f, h * 0.70f)
                cubicTo(w * 0.44f, h * 0.86f, w * 0.72f, h * 0.84f, w * 0.82f, h * 0.64f)
                cubicTo(w * 0.60f, h * 0.66f, w * 0.50f, h * 0.40f, w * 0.68f, h * 0.20f)
                close()
            }
            drawPath(path, tint, style = strokeStyle())
        }
    }

    @Composable
    fun DataSaver(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val bolt = Path().apply {
                moveTo(w * 0.56f, h * 0.14f)
                lineTo(w * 0.26f, h * 0.54f)
                lineTo(w * 0.50f, h * 0.54f)
                lineTo(w * 0.44f, h * 0.86f)
                lineTo(w * 0.74f, h * 0.46f)
                lineTo(w * 0.50f, h * 0.46f)
                close()
            }
            drawPath(bolt, tint, style = strokeStyle())
        }
    }

    @Composable
    fun PopupBlock(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.16f, h * 0.20f),
                size = Size(w * 0.68f, h * 0.60f),
                cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                style = stroke
            )
            drawLine(tint, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.78f, h * 0.22f), stroke.width, StrokeCap.Round)
        }
    }

    @Composable
    fun Folder(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.14f, h * 0.26f)
                lineTo(w * 0.40f, h * 0.26f)
                lineTo(w * 0.48f, h * 0.36f)
                lineTo(w * 0.86f, h * 0.36f)
                lineTo(w * 0.86f, h * 0.78f)
                lineTo(w * 0.14f, h * 0.78f)
                close()
            }
            drawPath(path, tint, style = strokeStyle())
        }
    }

    @Composable
    fun ClearSweep(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            drawLine(tint, Offset(w * 0.68f, h * 0.16f), Offset(w * 0.46f, h * 0.48f), stroke.width, StrokeCap.Round)
            val brushHead = Path().apply {
                moveTo(w * 0.36f, h * 0.46f)
                lineTo(w * 0.60f, h * 0.56f)
                lineTo(w * 0.46f, h * 0.84f)
                lineTo(w * 0.20f, h * 0.74f)
                close()
            }
            drawPath(brushHead, tint, style = stroke)
        }
    }

    @Composable
    fun ExternalOpen(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            val box = Path().apply {
                moveTo(w * 0.48f, h * 0.22f)
                lineTo(w * 0.20f, h * 0.22f)
                lineTo(w * 0.20f, h * 0.80f)
                lineTo(w * 0.78f, h * 0.80f)
                lineTo(w * 0.78f, h * 0.52f)
            }
            drawPath(box, tint, style = stroke)
            drawLine(tint, Offset(w * 0.48f, h * 0.52f), Offset(w * 0.82f, h * 0.18f), stroke.width, StrokeCap.Round)
            val tip = Path().apply {
                moveTo(w * 0.60f, h * 0.18f)
                lineTo(w * 0.82f, h * 0.18f)
                lineTo(w * 0.82f, h * 0.40f)
            }
            drawPath(tip, tint, style = stroke)
        }
    }

    @Composable
    fun Trash(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = strokeStyle()
            drawLine(tint, Offset(w * 0.20f, h * 0.28f), Offset(w * 0.80f, h * 0.28f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.38f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), stroke.width, StrokeCap.Round)
            val body = Path().apply {
                moveTo(w * 0.28f, h * 0.28f)
                lineTo(w * 0.32f, h * 0.84f)
                lineTo(w * 0.68f, h * 0.84f)
                lineTo(w * 0.72f, h * 0.28f)
            }
            drawPath(body, tint, style = stroke)
        }
    }

    @Composable
    fun WeatherVector(weatherCode: Int, modifier: Modifier = Modifier, size: Dp = 32.dp) {
        val ext = LocalOretmColors.current
        Canvas(modifier = modifier.size(size)) {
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
            lower.contains("youtube") || lower.contains("youtu.be") -> Canvas(modifier = modifier.size(size)) {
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
            lower.contains("telegram") || lower.contains("t.me") -> Canvas(modifier = modifier.size(size)) {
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
            lower.contains("github") -> Canvas(modifier = modifier.size(size)) {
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
            lower.contains("wikipedia") -> Canvas(modifier = modifier.size(size)) {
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
            lower.contains("habr") -> Canvas(modifier = modifier.size(size)) {
                val w = this.size.width; val h = this.size.height
                val fg = if (mono) tint else Color.White
                val st = Stroke(width = (w * 0.14f).coerceAtLeast(2.dp.toPx()), cap = StrokeCap.Round)
                drawLine(fg, Offset(w * 0.28f, h * 0.20f), Offset(w * 0.28f, h * 0.80f), st.width, StrokeCap.Round)
                drawLine(fg, Offset(w * 0.72f, h * 0.20f), Offset(w * 0.72f, h * 0.80f), st.width, StrokeCap.Round)
                drawLine(fg, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), st.width, StrokeCap.Round)
            }
            lower.contains("instagram") -> Canvas(modifier = modifier.size(size)) {
                val w = this.size.width; val h = this.size.height
                val fg = if (mono) tint else Color.White
                val st = Stroke(width = (w * 0.09f).coerceAtLeast(1.5.dp.toPx()))
                drawRoundRect(fg, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), CornerRadius(w * 0.20f), style = st)
                drawCircle(fg, w * 0.16f, Offset(w * 0.5f, h * 0.5f), style = st)
                drawCircle(fg, w * 0.048f, Offset(w * 0.69f, h * 0.31f))
            }
            lower.contains("twitter") || lower.contains("x.com") -> Canvas(modifier = modifier.size(size)) {
                val w = this.size.width; val h = this.size.height
                val fg = if (mono) tint else Color.White
                drawLine(fg, Offset(w * 0.22f, h * 0.20f), Offset(w * 0.78f, h * 0.80f), w * 0.13f, StrokeCap.Round)
                drawLine(fg, Offset(w * 0.78f, h * 0.20f), Offset(w * 0.22f, h * 0.80f), w * 0.09f, StrokeCap.Round)
            }
            lower.contains("google") -> {
                if (!mono && config.palette.isMulticolor) {
                    Canvas(modifier = modifier.size(size)) {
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
            else -> Canvas(modifier = modifier.size(size)) {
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
