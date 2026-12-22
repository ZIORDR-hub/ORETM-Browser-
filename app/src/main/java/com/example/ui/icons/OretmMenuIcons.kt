package com.example.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

object OretmMenuIcons {
    private const val STROKE_DP = 1.8f

    private fun DrawScope.strokeStyle(): Stroke = Stroke(
        width = STROKE_DP.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    @Composable
    fun Star(modifier: Modifier = Modifier, size: Dp = 20.dp, filled: Boolean = false, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerR = w * 0.40f
            val innerR = w * 0.17f
            val path = Path()
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) outerR else innerR
                val angle = Math.toRadians((-90 + i * 36).toDouble())
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            if (filled) {
                drawPath(path, Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.78f))))
            } else {
                drawPath(path, tint.copy(alpha = 0.24f))
            }
            drawPath(path, tint, style = strokeStyle())
            drawCircle(Color.White.copy(alpha = 0.55f), radius = w * 0.05f, center = Offset(cx - w * 0.06f, cy - h * 0.12f))
        }
    }

    @Composable
    fun TabGroup(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.26f), Offset(w * 0.14f, h * 0.14f), Size(w * 0.46f, h * 0.46f), CornerRadius(3.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), Size(w * 0.46f, h * 0.46f), CornerRadius(3.dp.toPx()), s)
            drawRoundRect(tint.copy(alpha = 0.40f), Offset(w * 0.40f, h * 0.40f), Size(w * 0.46f, h * 0.46f), CornerRadius(3.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.40f, h * 0.40f), Size(w * 0.46f, h * 0.46f), CornerRadius(3.dp.toPx()), s)
        }
    }

    @Composable
    fun RecentTabs(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.28f), Offset(w * 0.22f, h * 0.22f), Size(w * 0.62f, h * 0.62f), CornerRadius(3.5.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.22f, h * 0.22f), Size(w * 0.62f, h * 0.62f), CornerRadius(3.5.dp.toPx()), s)
            val backTab = Path().apply {
                moveTo(w * 0.14f, h * 0.66f)
                lineTo(w * 0.14f, h * 0.14f)
                lineTo(w * 0.66f, h * 0.14f)
            }
            drawPath(backTab, tint, style = s)
            drawLine(tint, Offset(w * 0.53f, h * 0.40f), Offset(w * 0.53f, h * 0.66f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.40f, h * 0.53f), Offset(w * 0.66f, h * 0.53f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun DesktopSite(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.24f), Offset(w * 0.12f, h * 0.18f), Size(w * 0.76f, h * 0.50f), CornerRadius(3.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.12f, h * 0.18f), Size(w * 0.76f, h * 0.50f), CornerRadius(3.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.50f, h * 0.68f), Offset(w * 0.50f, h * 0.82f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.32f, h * 0.82f), Offset(w * 0.68f, h * 0.82f), s.width, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.22f, h * 0.28f), Offset(w * 0.44f, h * 0.28f), 1.dp.toPx(), StrokeCap.Round)
        }
    }

    @Composable
    fun TranslateIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            // Top-left language glyph
            drawLine(tint, Offset(w * 0.14f, h * 0.28f), Offset(w * 0.48f, h * 0.28f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.31f, h * 0.16f), Offset(w * 0.31f, h * 0.28f), s.width, StrokeCap.Round)
            val curve = Path().apply {
                moveTo(w * 0.20f, h * 0.28f)
                cubicTo(w * 0.24f, h * 0.46f, w * 0.34f, h * 0.56f, w * 0.46f, h * 0.60f)
                moveTo(w * 0.42f, h * 0.28f)
                cubicTo(w * 0.38f, h * 0.44f, w * 0.28f, h * 0.54f, w * 0.16f, h * 0.60f)
            }
            drawPath(curve, tint, style = s)
            // Bottom-right "A"
            val letterA = Path().apply {
                moveTo(w * 0.52f, h * 0.84f)
                lineTo(w * 0.68f, h * 0.44f)
                lineTo(w * 0.84f, h * 0.84f)
            }
            drawPath(letterA, tint, style = s)
            drawLine(tint, Offset(w * 0.58f, h * 0.72f), Offset(w * 0.78f, h * 0.72f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun ShortcutPin(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint, Offset(w * 0.26f, h * 0.12f), Size(w * 0.48f, h * 0.76f), CornerRadius(4.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.50f, h * 0.34f), Offset(w * 0.50f, h * 0.56f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.39f, h * 0.45f), Offset(w * 0.61f, h * 0.45f), s.width, StrokeCap.Round)
            drawCircle(tint, radius = 1.4.dp.toPx(), center = Offset(w * 0.50f, h * 0.76f))
        }
    }

    @Composable
    fun HelpCircle(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = s)
            val q = Path().apply {
                moveTo(w * 0.39f, h * 0.38f)
                cubicTo(w * 0.39f, h * 0.28f, w * 0.61f, h * 0.28f, w * 0.61f, h * 0.40f)
                cubicTo(w * 0.61f, h * 0.48f, w * 0.50f, h * 0.50f, w * 0.50f, h * 0.58f)
            }
            drawPath(q, tint, style = s)
            drawCircle(tint, radius = 1.4.dp.toPx(), center = Offset(w * 0.50f, h * 0.70f))
        }
    }

    @Composable
    fun InfoCircle(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = s)
            drawCircle(tint, radius = 1.4.dp.toPx(), center = Offset(w * 0.50f, h * 0.33f))
            drawLine(tint, Offset(w * 0.50f, h * 0.45f), Offset(w * 0.50f, h * 0.69f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun UserProfile(modifier: Modifier = Modifier, size: Dp = 22.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.50f, h * 0.34f), style = s)
            val shoulders = Path().apply {
                moveTo(w * 0.22f, h * 0.80f)
                cubicTo(w * 0.22f, h * 0.60f, w * 0.78f, h * 0.60f, w * 0.78f, h * 0.80f)
            }
            drawPath(shoulders, tint, style = s)
        }
    }

    @Composable
    fun SafetyCheck(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                lineTo(w * 0.82f, h * 0.25f)
                lineTo(w * 0.82f, h * 0.50f)
                cubicTo(w * 0.82f, h * 0.70f, w * 0.66f, h * 0.82f, w * 0.50f, h * 0.89f)
                cubicTo(w * 0.34f, h * 0.82f, w * 0.18f, h * 0.70f, w * 0.18f, h * 0.50f)
                lineTo(w * 0.18f, h * 0.25f)
                close()
            }
            drawPath(shield, tint, style = s)
            drawLine(tint, Offset(w * 0.34f, h * 0.52f), Offset(w * 0.44f, h * 0.52f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.44f, h * 0.52f), Offset(w * 0.49f, h * 0.40f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.49f, h * 0.40f), Offset(w * 0.54f, h * 0.62f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.54f, h * 0.62f), Offset(w * 0.60f, h * 0.52f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.60f, h * 0.52f), Offset(w * 0.68f, h * 0.52f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun KeyPassword(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.33f, h * 0.50f), style = s)
            drawLine(tint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.72f, h * 0.50f), Offset(w * 0.72f, h * 0.66f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.84f, h * 0.50f), Offset(w * 0.84f, h * 0.64f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun Bell(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val bell = Path().apply {
                moveTo(w * 0.24f, h * 0.68f)
                lineTo(w * 0.28f, h * 0.42f)
                cubicTo(w * 0.28f, h * 0.24f, w * 0.72f, h * 0.24f, w * 0.72f, h * 0.42f)
                lineTo(w * 0.76f, h * 0.68f)
                close()
            }
            drawPath(bell, tint, style = s)
            drawLine(tint, Offset(w * 0.18f, h * 0.68f), Offset(w * 0.82f, h * 0.68f), s.width, StrokeCap.Round)
            drawArc(tint, 0f, 180f, false, Offset(w * 0.42f, h * 0.70f), Size(w * 0.16f, h * 0.14f), style = s)
        }
    }

    @Composable
    fun SiteSettings(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawLine(tint, Offset(w * 0.16f, h * 0.32f), Offset(w * 0.84f, h * 0.32f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.16f, h * 0.68f), Offset(w * 0.84f, h * 0.68f), s.width, StrokeCap.Round)
            drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.36f, h * 0.32f), style = s)
            drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.64f, h * 0.68f), style = s)
        }
    }

    @Composable
    fun DefaultBrowser(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = s)
            val needle = Path().apply {
                moveTo(w * 0.36f, h * 0.64f)
                lineTo(w * 0.45f, h * 0.45f)
                lineTo(w * 0.64f, h * 0.36f)
                lineTo(w * 0.55f, h * 0.55f)
                close()
            }
            drawPath(needle, tint, style = s)
        }
    }

    @Composable
    fun FingerprintLock(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawArc(tint, 200f, 140f, false, Offset(w * 0.18f, h * 0.16f), Size(w * 0.64f, h * 0.64f), style = s)
            drawArc(tint, 190f, 160f, false, Offset(w * 0.28f, h * 0.28f), Size(w * 0.44f, h * 0.48f), style = s)
            drawArc(tint, 200f, 150f, false, Offset(w * 0.39f, h * 0.40f), Size(w * 0.22f, h * 0.32f), style = s)
            drawLine(tint, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.50f, h * 0.84f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun EyeOff(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val eye = Path().apply {
                moveTo(w * 0.14f, h * 0.50f)
                cubicTo(w * 0.30f, h * 0.26f, w * 0.70f, h * 0.26f, w * 0.86f, h * 0.50f)
                cubicTo(w * 0.70f, h * 0.74f, w * 0.30f, h * 0.74f, w * 0.14f, h * 0.50f)
            }
            drawPath(eye, tint, style = s)
            drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.50f), style = s)
            drawLine(tint, Offset(w * 0.20f, h * 0.80f), Offset(w * 0.80f, h * 0.20f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun CookieIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawArc(tint, 20f, 290f, false, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), style = s)
            drawCircle(tint, radius = 1.6.dp.toPx(), center = Offset(w * 0.40f, h * 0.38f))
            drawCircle(tint, radius = 1.6.dp.toPx(), center = Offset(w * 0.58f, h * 0.62f))
            drawCircle(tint, radius = 1.6.dp.toPx(), center = Offset(w * 0.38f, h * 0.62f))
        }
    }

    @Composable
    fun JavaScriptIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val left = Path().apply {
                moveTo(w * 0.36f, h * 0.26f)
                lineTo(w * 0.16f, h * 0.50f)
                lineTo(w * 0.36f, h * 0.74f)
            }
            val right = Path().apply {
                moveTo(w * 0.64f, h * 0.26f)
                lineTo(w * 0.84f, h * 0.50f)
                lineTo(w * 0.64f, h * 0.74f)
            }
            drawPath(left, tint, style = s)
            drawPath(right, tint, style = s)
            drawLine(tint, Offset(w * 0.55f, h * 0.22f), Offset(w * 0.45f, h * 0.78f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun AccessibilityIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = 2.dp.toPx(), center = Offset(w * 0.50f, h * 0.22f))
            drawLine(tint, Offset(w * 0.20f, h * 0.38f), Offset(w * 0.80f, h * 0.38f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.38f), Offset(w * 0.50f, h * 0.60f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.60f), Offset(w * 0.32f, h * 0.84f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.60f), Offset(w * 0.68f, h * 0.84f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun CheckCircle(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF10B981)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.38f, center = Offset(w * 0.50f, h * 0.50f), style = s)
            val check = Path().apply {
                moveTo(w * 0.34f, h * 0.52f)
                lineTo(w * 0.46f, h * 0.64f)
                lineTo(w * 0.68f, h * 0.39f)
            }
            drawPath(check, tint, style = s)
        }
    }

    @Composable
    fun WarningTriangle(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = Color(0xFFF59E0B)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val tri = Path().apply {
                moveTo(w * 0.50f, h * 0.16f)
                lineTo(w * 0.86f, h * 0.82f)
                lineTo(w * 0.14f, h * 0.82f)
                close()
            }
            drawPath(tri, tint, style = s)
            drawLine(tint, Offset(w * 0.50f, h * 0.40f), Offset(w * 0.50f, h * 0.58f), s.width, StrokeCap.Round)
            drawCircle(tint, radius = 1.2.dp.toPx(), center = Offset(w * 0.50f, h * 0.70f))
        }
    }

    @Composable
    fun LocationPin(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val pin = Path().apply {
                moveTo(w * 0.50f, h * 0.86f)
                cubicTo(w * 0.24f, h * 0.60f, w * 0.20f, h * 0.44f, w * 0.20f, h * 0.38f)
                cubicTo(w * 0.20f, h * 0.20f, w * 0.34f, h * 0.14f, w * 0.50f, h * 0.14f)
                cubicTo(w * 0.66f, h * 0.14f, w * 0.80f, h * 0.20f, w * 0.80f, h * 0.38f)
                cubicTo(w * 0.80f, h * 0.44f, w * 0.76f, h * 0.60f, w * 0.50f, h * 0.86f)
            }
            drawPath(pin, tint, style = s)
            drawCircle(tint, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.38f), style = s)
        }
    }

    @Composable
    fun CameraIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.28f), Size(w * 0.72f, h * 0.54f), CornerRadius(4.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.36f, h * 0.28f), Offset(w * 0.42f, h * 0.18f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.42f, h * 0.18f), Offset(w * 0.58f, h * 0.18f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.58f, h * 0.18f), Offset(w * 0.64f, h * 0.28f), s.width, StrokeCap.Round)
            drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.50f, h * 0.55f), style = s)
        }
    }

    /** Google Lens style volumetric multi-color rounded viewfinder frame with glossy center lens */
    @Composable
    fun LensCamera(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val sw = (STROKE_DP + 0.35f).dp.toPx()
            val s = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val c = Offset(w * 0.50f, h * 0.50f)
            // Soft radial glow behind the lens
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.28f), Color.Transparent),
                    center = c,
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = c
            )
            // Top-left bracket (Amber/Gold)
            val tl = Path().apply {
                moveTo(w * 0.16f, h * 0.42f)
                lineTo(w * 0.16f, h * 0.28f)
                quadraticTo(w * 0.16f, h * 0.16f, w * 0.28f, h * 0.16f)
                lineTo(w * 0.42f, h * 0.16f)
            }
            // Top-right bracket (Rose/Violet)
            val tr = Path().apply {
                moveTo(w * 0.58f, h * 0.16f)
                lineTo(w * 0.72f, h * 0.16f)
                quadraticTo(w * 0.84f, h * 0.16f, w * 0.84f, h * 0.28f)
                lineTo(w * 0.84f, h * 0.42f)
            }
            // Bottom-left bracket (Blue/Cyan)
            val bl = Path().apply {
                moveTo(w * 0.16f, h * 0.58f)
                lineTo(w * 0.16f, h * 0.72f)
                quadraticTo(w * 0.16f, h * 0.84f, w * 0.28f, h * 0.84f)
                lineTo(w * 0.42f, h * 0.84f)
            }
            drawPath(tl, Color(0xFFFBBF24), style = s)
            drawPath(tr, Color(0xFFF43F5E), style = s)
            drawPath(bl, Color(0xFF38BDF8), style = s)
            // Volumetric glossy center lens
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFF60A5FA), Color(0xFF2563EB))),
                radius = w * 0.17f,
                center = c
            )
            drawCircle(Color.White.copy(alpha = 0.65f), radius = w * 0.06f, center = Offset(c.x - w * 0.05f, c.y - h * 0.05f))
            // Emerald corner dot
            drawCircle(Color(0xFF34D399), radius = w * 0.08f, center = Offset(w * 0.76f, h * 0.76f))
            drawCircle(Color.White.copy(alpha = 0.55f), radius = w * 0.03f, center = Offset(w * 0.74f, h * 0.74f))
        }
    }

    @Composable
    fun Pin(modifier: Modifier = Modifier, size: Dp = 18.dp, filled: Boolean = false, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val head = Path().apply {
                moveTo(w * 0.34f, h * 0.18f)
                lineTo(w * 0.66f, h * 0.18f)
                lineTo(w * 0.60f, h * 0.44f)
                lineTo(w * 0.74f, h * 0.56f)
                lineTo(w * 0.26f, h * 0.56f)
                lineTo(w * 0.40f, h * 0.44f)
                close()
            }
            if (filled) drawPath(head, tint)
            drawPath(head, tint, style = s)
            drawLine(tint, Offset(w * 0.50f, h * 0.56f), Offset(w * 0.50f, h * 0.86f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun TabGroupsGrid(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val r = CornerRadius(2.5.dp.toPx())
            drawRoundRect(tint, Offset(w * 0.16f, h * 0.16f), Size(w * 0.28f, h * 0.28f), r, s)
            drawRoundRect(tint, Offset(w * 0.56f, h * 0.16f), Size(w * 0.28f, h * 0.28f), r, s)
            drawRoundRect(tint, Offset(w * 0.16f, h * 0.56f), Size(w * 0.28f, h * 0.28f), r, s)
            drawRoundRect(tint, Offset(w * 0.56f, h * 0.56f), Size(w * 0.28f, h * 0.28f), r, s)
        }
    }

    @Composable
    fun CheckSquare(modifier: Modifier = Modifier, size: Dp = 20.dp, checked: Boolean = false, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(
                color = tint,
                topLeft = Offset(w * 0.16f, h * 0.16f),
                size = Size(w * 0.68f, h * 0.68f),
                cornerRadius = CornerRadius(4.dp.toPx()),
                style = s
            )
            if (checked) {
                val check = Path().apply {
                    moveTo(w * 0.30f, h * 0.52f)
                    lineTo(w * 0.44f, h * 0.66f)
                    lineTo(w * 0.70f, h * 0.36f)
                }
                drawPath(check, tint, style = s)
            }
        }
    }

    @Composable
    fun Snowflake(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF7DD3FC)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val r = w * 0.38f
            val s = strokeStyle()
            for (i in 0 until 3) {
                val angle = Math.toRadians((i * 60).toDouble())
                val dx = (r * cos(angle)).toFloat()
                val dy = (r * sin(angle)).toFloat()
                drawLine(tint, Offset(cx - dx, cy - dy), Offset(cx + dx, cy + dy), s.width, StrokeCap.Round)
            }
            for (i in 0 until 6) {
                val a = Math.toRadians((i * 60).toDouble())
                val tipX = cx + (r * 0.68f * cos(a)).toFloat()
                val tipY = cy + (r * 0.68f * sin(a)).toFloat()
                val b1 = a + 0.55
                val b2 = a - 0.55
                val arm = r * 0.28f
                drawLine(tint, Offset(tipX, tipY), Offset(tipX + (arm * cos(b1)).toFloat(), tipY + (arm * sin(b1)).toFloat()), s.width, StrokeCap.Round)
                drawLine(tint, Offset(tipX, tipY), Offset(tipX + (arm * cos(b2)).toFloat(), tipY + (arm * sin(b2)).toFloat()), s.width, StrokeCap.Round)
            }
        }
    }

    @Composable
    fun RegionGlobe(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val c = Offset(w * 0.5f, h * 0.5f)
            val r = w * 0.38f
            drawCircle(tint, radius = r, center = c, style = s)
            drawOval(tint, topLeft = Offset(cxOffset(w, 0.30f), cyOffset(h, 0.12f)), size = Size(w * 0.40f, h * 0.76f), style = s)
            drawLine(tint, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), s.width, StrokeCap.Round)
        }
    }

    private fun cxOffset(w: Float, ratio: Float) = w * ratio
    private fun cyOffset(h: Float, ratio: Float) = h * ratio

    @Composable
    fun BatterySaver(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.28f), Size(w * 0.64f, h * 0.44f), CornerRadius(3.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.84f, h * 0.42f), Offset(w * 0.84f, h * 0.58f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.46f, h * 0.39f), Offset(w * 0.46f, h * 0.61f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.35f, h * 0.50f), Offset(w * 0.57f, h * 0.50f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun CacheClean(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.50f, h * 0.50f), style = s)
            drawLine(tint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.26f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.70f, h * 0.62f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun CurrencyIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawArc(tint, 40f, 280f, false, Offset(w * 0.22f, h * 0.18f), Size(w * 0.58f, h * 0.64f), style = s)
            drawLine(tint, Offset(w * 0.16f, h * 0.44f), Offset(w * 0.58f, h * 0.44f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.16f, h * 0.58f), Offset(w * 0.58f, h * 0.58f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun ClockCalendarIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.37f, center = Offset(w * 0.50f, h * 0.50f), style = s)
            drawLine(tint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.50f, h * 0.28f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.68f, h * 0.56f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun NotesIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint, Offset(w * 0.20f, h * 0.16f), Size(w * 0.60f, h * 0.68f), CornerRadius(3.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.32f, h * 0.38f), Offset(w * 0.68f, h * 0.38f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.32f, h * 0.54f), Offset(w * 0.68f, h * 0.54f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.32f, h * 0.70f), Offset(w * 0.54f, h * 0.70f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun SparkleAi(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val star = Path().apply {
                moveTo(w * 0.50f, h * 0.14f)
                quadraticTo(w * 0.52f, h * 0.48f, w * 0.86f, h * 0.50f)
                quadraticTo(w * 0.52f, h * 0.52f, w * 0.50f, h * 0.86f)
                quadraticTo(w * 0.48f, h * 0.52f, w * 0.14f, h * 0.50f)
                quadraticTo(w * 0.48f, h * 0.48f, w * 0.50f, h * 0.14f)
                close()
            }
            drawPath(star, tint, style = s)
        }
    }

    @Composable
    fun ArrowUp(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val path = Path().apply {
                moveTo(w * 0.25f, h * 0.62f)
                lineTo(w * 0.50f, h * 0.36f)
                lineTo(w * 0.75f, h * 0.62f)
            }
            drawPath(path, tint, style = s)
        }
    }

    @Composable
    fun ArrowDown(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val path = Path().apply {
                moveTo(w * 0.25f, h * 0.38f)
                lineTo(w * 0.50f, h * 0.64f)
                lineTo(w * 0.75f, h * 0.38f)
            }
            drawPath(path, tint, style = s)
        }
    }

    @Composable
    fun CrownAccessory(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFFFBBF24)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.14f, h * 0.76f)
                lineTo(w * 0.18f, h * 0.34f)
                lineTo(w * 0.36f, h * 0.54f)
                lineTo(w * 0.50f, h * 0.22f)
                lineTo(w * 0.64f, h * 0.54f)
                lineTo(w * 0.82f, h * 0.34f)
                lineTo(w * 0.86f, h * 0.76f)
                close()
            }
            drawPath(path, tint.copy(alpha = 0.28f))
            drawPath(path, tint, style = strokeStyle())
            drawLine(tint, Offset(w * 0.18f, h * 0.85f), Offset(w * 0.82f, h * 0.85f), strokeStyle().width, StrokeCap.Round)
        }
    }

    @Composable
    fun BadgeVerified(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF38BDF8)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val path = Path()
            val points = 12
            for (i in 0 until points) {
                val r = if (i % 2 == 0) w * 0.42f else w * 0.32f
                val angle = Math.toRadians((i * 30 - 90).toDouble())
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, tint)
            val check = Path().apply {
                moveTo(w * 0.34f, h * 0.52f)
                lineTo(w * 0.46f, h * 0.64f)
                lineTo(w * 0.68f, h * 0.39f)
            }
            drawPath(check, Color.White, style = strokeStyle())
        }
    }

    @Composable
    fun GalleryIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.64f), CornerRadius(3.5.dp.toPx()), s)
            drawCircle(tint, radius = w * 0.08f, center = Offset(w * 0.34f, h * 0.37f))
            val mountain = Path().apply {
                moveTo(w * 0.18f, h * 0.74f)
                lineTo(w * 0.42f, h * 0.50f)
                lineTo(w * 0.58f, h * 0.64f)
                lineTo(w * 0.70f, h * 0.48f)
                lineTo(w * 0.84f, h * 0.74f)
            }
            drawPath(mountain, tint, style = s)
        }
    }

    @Composable
    fun QrScanIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val frame = Path().apply {
                moveTo(w * 0.16f, h * 0.34f); lineTo(w * 0.16f, h * 0.16f); lineTo(w * 0.34f, h * 0.16f)
                moveTo(w * 0.66f, h * 0.16f); lineTo(w * 0.84f, h * 0.16f); lineTo(w * 0.84f, h * 0.34f)
                moveTo(w * 0.84f, h * 0.66f); lineTo(w * 0.84f, h * 0.84f); lineTo(w * 0.66f, h * 0.84f)
                moveTo(w * 0.34f, h * 0.84f); lineTo(w * 0.16f, h * 0.84f); lineTo(w * 0.16f, h * 0.66f)
            }
            drawPath(frame, tint, style = s)
            drawRoundRect(tint, Offset(w * 0.32f, h * 0.32f), Size(w * 0.14f, h * 0.14f), CornerRadius(1.dp.toPx()), s)
            drawRoundRect(tint, Offset(w * 0.54f, h * 0.32f), Size(w * 0.14f, h * 0.14f), CornerRadius(1.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.24f, h * 0.52f), Offset(w * 0.76f, h * 0.52f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun FolderFilesIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val folder = Path().apply {
                moveTo(w * 0.14f, h * 0.26f)
                lineTo(w * 0.42f, h * 0.26f)
                lineTo(w * 0.50f, h * 0.36f)
                lineTo(w * 0.86f, h * 0.36f)
                lineTo(w * 0.86f, h * 0.78f)
                lineTo(w * 0.14f, h * 0.78f)
                close()
            }
            drawPath(folder, tint, style = s)
        }
    }

    @Composable
    fun MusicNote(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.13f, center = Offset(w * 0.32f, h * 0.72f), style = s)
            drawCircle(tint, radius = w * 0.13f, center = Offset(w * 0.70f, h * 0.64f), style = s)
            drawLine(tint, Offset(w * 0.44f, h * 0.70f), Offset(w * 0.44f, h * 0.24f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.82f, h * 0.62f), Offset(w * 0.82f, h * 0.18f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.44f, h * 0.24f), Offset(w * 0.82f, h * 0.18f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun PlayIcon(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.28f, h * 0.20f)
                lineTo(w * 0.80f, h * 0.50f)
                lineTo(w * 0.28f, h * 0.80f)
                close()
            }
            drawPath(path, tint)
        }
    }

    @Composable
    fun PauseIcon(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(tint, Offset(w * 0.24f, h * 0.22f), Size(w * 0.18f, h * 0.56f), CornerRadius(2.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.58f, h * 0.22f), Size(w * 0.18f, h * 0.56f), CornerRadius(2.dp.toPx()))
        }
    }

    @Composable
    fun SkipNextIcon(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.20f, h * 0.24f)
                lineTo(w * 0.62f, h * 0.50f)
                lineTo(w * 0.20f, h * 0.76f)
                close()
            }
            drawPath(path, tint)
            drawRoundRect(tint, Offset(w * 0.68f, h * 0.24f), Size(w * 0.12f, h * 0.52f), CornerRadius(1.5.dp.toPx()))
        }
    }

    @Composable
    fun CpuMemory(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint, Offset(w * 0.24f, h * 0.24f), Size(w * 0.52f, h * 0.52f), CornerRadius(3.dp.toPx()), s)
            drawRoundRect(tint, Offset(w * 0.38f, h * 0.38f), Size(w * 0.24f, h * 0.24f), CornerRadius(1.5.dp.toPx()), s)
            listOf(0.36f, 0.50f, 0.64f).forEach { f ->
                drawLine(tint, Offset(w * f, h * 0.12f), Offset(w * f, h * 0.24f), s.width, StrokeCap.Round)
                drawLine(tint, Offset(w * f, h * 0.76f), Offset(w * f, h * 0.88f), s.width, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.12f, h * f), Offset(w * 0.24f, h * f), s.width, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.76f, h * f), Offset(w * 0.88f, h * f), s.width, StrokeCap.Round)
            }
        }
    }

    @Composable
    fun NewspaperIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.20f), Size(w * 0.72f, h * 0.60f), CornerRadius(3.dp.toPx()), s)
            drawRoundRect(tint, Offset(w * 0.24f, h * 0.32f), Size(w * 0.22f, h * 0.20f), CornerRadius(1.5.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.54f, h * 0.34f), Offset(w * 0.76f, h * 0.34f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.54f, h * 0.48f), Offset(w * 0.76f, h * 0.48f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.24f, h * 0.66f), Offset(w * 0.76f, h * 0.66f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun RadioIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.24f), Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.48f), CornerRadius(3.5.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.34f), Size(w * 0.72f, h * 0.48f), CornerRadius(3.5.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.24f, h * 0.34f), Offset(w * 0.72f, h * 0.14f), s.width, StrokeCap.Round)
            drawCircle(tint.copy(alpha = 0.32f), radius = w * 0.11f, center = Offset(w * 0.34f, h * 0.58f))
            drawCircle(tint, radius = w * 0.11f, center = Offset(w * 0.34f, h * 0.58f), style = s)
            drawCircle(tint, radius = w * 0.035f, center = Offset(w * 0.34f, h * 0.58f))
            drawLine(tint, Offset(w * 0.54f, h * 0.50f), Offset(w * 0.74f, h * 0.50f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.54f, h * 0.64f), Offset(w * 0.74f, h * 0.64f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun TvIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.24f), Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.52f), CornerRadius(3.5.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.52f), CornerRadius(3.5.dp.toPx()), s)
            drawLine(tint, Offset(w * 0.32f, h * 0.84f), Offset(w * 0.68f, h * 0.84f), s.width, StrokeCap.Round)
            val play = Path().apply {
                moveTo(w * 0.42f, h * 0.38f)
                lineTo(w * 0.64f, h * 0.50f)
                lineTo(w * 0.42f, h * 0.62f)
                close()
            }
            drawPath(play, tint)
        }
    }

    @Composable
    fun ExchangeIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.18f), Offset(w * 0.12f, h * 0.16f), Size(w * 0.76f, h * 0.68f), CornerRadius(4.dp.toPx()))
            drawLine(tint, Offset(w * 0.20f, h * 0.36f), Offset(w * 0.80f, h * 0.36f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.63f, h * 0.22f), Offset(w * 0.80f, h * 0.36f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.80f, h * 0.64f), Offset(w * 0.20f, h * 0.64f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.37f, h * 0.78f), Offset(w * 0.20f, h * 0.64f), s.width, StrokeCap.Round)
        }
    }

    @Composable
    fun AssistantIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val bubble = Path().apply {
                moveTo(w * 0.18f, h * 0.26f)
                lineTo(w * 0.82f, h * 0.26f)
                quadraticTo(w * 0.88f, h * 0.26f, w * 0.88f, h * 0.34f)
                lineTo(w * 0.88f, h * 0.64f)
                quadraticTo(w * 0.88f, h * 0.72f, w * 0.80f, h * 0.72f)
                lineTo(w * 0.42f, h * 0.72f)
                lineTo(w * 0.22f, h * 0.86f)
                lineTo(w * 0.22f, h * 0.72f)
                quadraticTo(w * 0.12f, h * 0.72f, w * 0.12f, h * 0.64f)
                lineTo(w * 0.12f, h * 0.34f)
                quadraticTo(w * 0.12f, h * 0.26f, w * 0.18f, h * 0.26f)
                close()
            }
            drawPath(bubble, tint.copy(alpha = 0.24f))
            drawPath(bubble, tint, style = s)
            drawCircle(tint, radius = 1.7.dp.toPx(), center = Offset(w * 0.36f, h * 0.49f))
            drawCircle(tint, radius = 1.7.dp.toPx(), center = Offset(w * 0.50f, h * 0.49f))
            drawCircle(tint, radius = 1.7.dp.toPx(), center = Offset(w * 0.64f, h * 0.49f))
        }
    }

    @Composable
    fun DragHandleIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val sw = STROKE_DP.dp.toPx()
            drawLine(tint, Offset(w * 0.18f, h * 0.32f), Offset(w * 0.82f, h * 0.32f), sw, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.18f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), sw, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.18f, h * 0.68f), Offset(w * 0.82f, h * 0.68f), sw, StrokeCap.Round)
        }
    }

    @Composable
    fun GearIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val s = strokeStyle()
            drawCircle(tint, radius = w * 0.16f, center = Offset(cx, cy), style = s)
            drawCircle(tint, radius = w * 0.30f, center = Offset(cx, cy), style = s)
            for (i in 0 until 8) {
                val a = Math.toRadians((i * 45).toDouble())
                val x1 = cx + (w * 0.30f * cos(a)).toFloat()
                val y1 = cy + (h * 0.30f * sin(a)).toFloat()
                val x2 = cx + (w * 0.42f * cos(a)).toFloat()
                val y2 = cy + (h * 0.42f * sin(a)).toFloat()
                drawLine(tint, Offset(x1, y1), Offset(x2, y2), s.width, StrokeCap.Round)
            }
        }
    }

    @Composable
    fun DprkFlagBadge(modifier: Modifier = Modifier, width: Dp = 20.dp, height: Dp = 14.dp) {
        Canvas(modifier = modifier.size(width = width, height = height)) {
            val w = this.size.width
            val h = this.size.height
            drawRect(Color(0xFF024FA2), Offset.Zero, Size(w, h))
            drawRect(Color.White, Offset(0f, h * 0.18f), Size(w, h * 0.64f))
            drawRect(Color(0xFFED1C27), Offset(0f, h * 0.23f), Size(w, h * 0.54f))
            drawCircle(Color.White, radius = h * 0.21f, center = Offset(w * 0.33f, h * 0.5f))
            val star = Path()
            val cx = w * 0.33f
            val cy = h * 0.5f
            val outer = h * 0.18f
            val inner = h * 0.075f
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) outer else inner
                val a = Math.toRadians((-90 + i * 36).toDouble())
                val x = cx + (r * cos(a)).toFloat()
                val y = cy + (r * sin(a)).toFloat()
                if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
            }
            star.close()
            drawPath(star, Color(0xFFED1C27))
        }
    }

    @Composable
    fun WeatherSun(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = Color(0xFFFBBF24)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val s = strokeStyle()
            // Subtle inner glow ring + outer contour for double-contour look
            drawCircle(tint.copy(alpha = 0.22f), radius = w * 0.22f, center = Offset(cx, cy))
            drawCircle(tint, radius = w * 0.20f, center = Offset(cx, cy), style = s)
            for (angle in 0 until 360 step 45) {
                val rad = Math.toRadians(angle.toDouble())
                val startR = w * 0.31f
                val endR = if (angle % 90 == 0) w * 0.44f else w * 0.39f
                drawLine(
                    color = tint,
                    start = Offset(cx + (startR * cos(rad)).toFloat(), cy + (startR * sin(rad)).toFloat()),
                    end = Offset(cx + (endR * cos(rad)).toFloat(), cy + (endR * sin(rad)).toFloat()),
                    strokeWidth = s.width * 0.85f,
                    cap = StrokeCap.Round
                )
            }
        }
    }

    @Composable
    fun VpnShieldKey(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF6366F1)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val outer = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                lineTo(w * 0.84f, h * 0.24f)
                lineTo(w * 0.84f, h * 0.50f)
                cubicTo(w * 0.84f, h * 0.73f, w * 0.67f, h * 0.85f, w * 0.50f, h * 0.92f)
                cubicTo(w * 0.33f, h * 0.85f, w * 0.16f, h * 0.73f, w * 0.16f, h * 0.50f)
                lineTo(w * 0.16f, h * 0.24f)
                close()
            }
            drawPath(outer, tint.copy(alpha = 0.14f))
            drawPath(outer, tint, style = s)
            drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.44f), style = Stroke(width = s.width * 0.85f))
            drawLine(tint, Offset(w * 0.50f, h * 0.53f), Offset(w * 0.50f, h * 0.72f), s.width * 0.85f, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.50f, h * 0.65f), Offset(w * 0.59f, h * 0.65f), s.width * 0.85f, StrokeCap.Round)
        }
    }

    @Composable
    fun VirusScanIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF22C55E)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val s = strokeStyle()
            drawCircle(tint.copy(alpha = 0.14f), radius = w * 0.34f, center = Offset(cx, cy))
            drawCircle(tint.copy(alpha = 0.45f), radius = w * 0.22f, center = Offset(cx, cy), style = Stroke(width = s.width * 0.65f))
            drawCircle(tint, radius = w * 0.36f, center = Offset(cx, cy), style = s)
            drawLine(tint, Offset(cx, cy), Offset(cx + w * 0.25f, cy - h * 0.25f), s.width * 0.85f, StrokeCap.Round)
            drawCircle(tint, radius = w * 0.055f, center = Offset(cx, cy))
        }
    }

    @Composable
    fun LibraryBooks(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF0EA5E9)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.14f), Offset(w * 0.14f, h * 0.18f), Size(w * 0.18f, h * 0.64f), CornerRadius(3.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.18f), Size(w * 0.18f, h * 0.64f), CornerRadius(3.dp.toPx()), style = s)
            drawRoundRect(tint, Offset(w * 0.40f, h * 0.24f), Size(w * 0.18f, h * 0.58f), CornerRadius(3.dp.toPx()), style = s)
            val tilted = Path().apply {
                moveTo(w * 0.66f, h * 0.22f)
                lineTo(w * 0.82f, h * 0.18f)
                lineTo(w * 0.90f, h * 0.78f)
                lineTo(w * 0.74f, h * 0.82f)
                close()
            }
            drawPath(tilted, tint, style = s)
        }
    }

    @Composable
    fun ExplorerFolder(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFFF59E0B)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val folder = Path().apply {
                moveTo(w * 0.12f, h * 0.28f)
                quadraticTo(w * 0.12f, h * 0.20f, w * 0.20f, h * 0.20f)
                lineTo(w * 0.40f, h * 0.20f)
                lineTo(w * 0.48f, h * 0.30f)
                lineTo(w * 0.80f, h * 0.30f)
                quadraticTo(w * 0.88f, h * 0.30f, w * 0.88f, h * 0.38f)
                lineTo(w * 0.88f, h * 0.74f)
                quadraticTo(w * 0.88f, h * 0.82f, w * 0.80f, h * 0.82f)
                lineTo(w * 0.20f, h * 0.82f)
                quadraticTo(w * 0.12f, h * 0.82f, w * 0.12f, h * 0.74f)
                close()
            }
            drawPath(folder, tint.copy(alpha = 0.15f))
            drawPath(folder, tint, style = s)
            drawLine(tint.copy(alpha = 0.65f), Offset(w * 0.22f, h * 0.46f), Offset(w * 0.78f, h * 0.46f), s.width * 0.7f, StrokeCap.Round)
        }
    }

    @Composable
    fun TaskCheck(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFFF59E0B)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.14f), Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), CornerRadius(5.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), CornerRadius(5.dp.toPx()), style = s)
            val check = Path().apply {
                moveTo(w * 0.31f, h * 0.51f)
                lineTo(w * 0.44f, h * 0.64f)
                lineTo(w * 0.69f, h * 0.37f)
            }
            drawPath(check, tint, style = s)
        }
    }

    @Composable
    fun CalculatorIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF8B5CF6)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.12f), Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.76f), CornerRadius(4.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.18f, h * 0.12f), Size(w * 0.64f, h * 0.76f), CornerRadius(4.dp.toPx()), style = s)
            drawRoundRect(tint.copy(alpha = 0.45f), Offset(w * 0.28f, h * 0.22f), Size(w * 0.44f, h * 0.16f), CornerRadius(2.dp.toPx()))
            val r = w * 0.045f
            listOf(0.34f, 0.50f, 0.66f).forEach { x ->
                drawCircle(tint, r, Offset(w * x, h * 0.54f))
                drawCircle(tint, r, Offset(w * x, h * 0.70f))
            }
        }
    }

    @Composable
    fun TimerIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFFEF4444)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.55f
            val s = strokeStyle()
            drawLine(tint, Offset(w * 0.36f, h * 0.12f), Offset(w * 0.64f, h * 0.12f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(cx, h * 0.12f), Offset(cx, h * 0.22f), s.width, StrokeCap.Round)
            drawCircle(tint.copy(alpha = 0.14f), radius = w * 0.32f, center = Offset(cx, cy))
            drawCircle(tint, radius = w * 0.32f, center = Offset(cx, cy), style = s)
            drawLine(tint, Offset(cx, cy), Offset(cx + w * 0.15f, cy - h * 0.15f), s.width * 0.9f, StrokeCap.Round)
        }
    }

    @Composable
    fun LockClosed(modifier: Modifier = Modifier, size: Dp = 24.dp, tint: Color = Color(0xFF8B5CF6)) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.16f), Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.42f), CornerRadius(5.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.18f, h * 0.44f), Size(w * 0.64f, h * 0.42f), CornerRadius(5.dp.toPx()), style = s)
            drawArc(
                color = tint,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.30f, h * 0.16f),
                size = Size(w * 0.40f, h * 0.56f),
                style = s
            )
            drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.64f))
        }
    }

    @Composable
    fun SortIcon(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle().width
            drawLine(tint, Offset(w * 0.16f, h * 0.28f), Offset(w * 0.84f, h * 0.28f), s, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.26f, h * 0.52f), Offset(w * 0.74f, h * 0.52f), s, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.38f, h * 0.76f), Offset(w * 0.62f, h * 0.76f), s, StrokeCap.Round)
        }
    }

    @Composable
    fun ThumbsUpIcon(
        modifier: Modifier = Modifier,
        size: Dp = 18.dp,
        filled: Boolean = false,
        tint: Color = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val thumb = Path().apply {
                moveTo(w * 0.32f, h * 0.44f)
                lineTo(w * 0.48f, h * 0.14f)
                cubicTo(w * 0.56f, h * 0.14f, w * 0.58f, h * 0.24f, w * 0.54f, h * 0.40f)
                lineTo(w * 0.80f, h * 0.40f)
                cubicTo(w * 0.88f, h * 0.40f, w * 0.90f, h * 0.48f, w * 0.88f, h * 0.55f)
                lineTo(w * 0.82f, h * 0.78f)
                cubicTo(w * 0.80f, h * 0.84f, w * 0.74f, h * 0.86f, w * 0.68f, h * 0.86f)
                lineTo(w * 0.32f, h * 0.86f)
                close()
            }
            if (filled) drawPath(thumb, tint.copy(alpha = 0.28f))
            drawPath(thumb, tint, style = s)
            drawRoundRect(
                color = if (filled) tint else tint,
                topLeft = Offset(w * 0.12f, h * 0.42f),
                size = Size(w * 0.18f, h * 0.44f),
                cornerRadius = CornerRadius(2.dp.toPx()),
                style = if (filled) androidx.compose.ui.graphics.drawscope.Fill else s
            )
        }
    }

    @Composable
    fun TrendingBarsIcon(
        modifier: Modifier = Modifier,
        size: Dp = 14.dp,
        tint: Color = Color(0xFFF97316)
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val barW = w * 0.20f
            val r = CornerRadius(1.5.dp.toPx())
            drawRoundRect(tint, Offset(w * 0.10f, h * 0.48f), Size(barW, h * 0.40f), r)
            drawRoundRect(tint, Offset(w * 0.40f, h * 0.16f), Size(barW, h * 0.72f), r)
            drawRoundRect(tint, Offset(w * 0.70f, h * 0.34f), Size(barW, h * 0.54f), r)
        }
    }

    @Composable
    fun GamepadIcon(
        modifier: Modifier = Modifier,
        size: Dp = 22.dp,
        tint: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val body = Path().apply {
                moveTo(w * 0.28f, h * 0.28f)
                lineTo(w * 0.72f, h * 0.28f)
                cubicTo(w * 0.88f, h * 0.28f, w * 0.94f, h * 0.56f, w * 0.88f, h * 0.74f)
                cubicTo(w * 0.84f, h * 0.84f, w * 0.74f, h * 0.84f, w * 0.66f, h * 0.70f)
                lineTo(w * 0.60f, h * 0.64f)
                lineTo(w * 0.40f, h * 0.64f)
                lineTo(w * 0.34f, h * 0.70f)
                cubicTo(w * 0.26f, h * 0.84f, w * 0.16f, h * 0.84f, w * 0.12f, h * 0.74f)
                cubicTo(w * 0.06f, h * 0.56f, w * 0.12f, h * 0.28f, w * 0.28f, h * 0.28f)
                close()
            }
            drawPath(body, tint, style = s)
            // D-pad cross on left
            drawLine(tint, Offset(w * 0.26f, h * 0.46f), Offset(w * 0.40f, h * 0.46f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.33f, h * 0.39f), Offset(w * 0.33f, h * 0.53f), s.width, StrokeCap.Round)
            // Action dots on right
            drawCircle(tint, radius = 1.6.dp.toPx(), center = Offset(w * 0.68f, h * 0.43f))
            drawCircle(tint, radius = 1.6.dp.toPx(), center = Offset(w * 0.62f, h * 0.51f))
        }
    }

    @Composable
    fun CalendarEventIcon(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp,
        tint: Color = Color(0xFF3B82F6)
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            drawRoundRect(tint.copy(alpha = 0.14f), Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.64f), CornerRadius(4.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.64f), CornerRadius(4.dp.toPx()), style = s)
            drawLine(tint, Offset(w * 0.14f, h * 0.40f), Offset(w * 0.86f, h * 0.40f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.28f), s.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.28f), s.width, StrokeCap.Round)
            val dotR = w * 0.055f
            listOf(0.32f, 0.50f, 0.68f).forEach { x ->
                drawCircle(tint, dotR, Offset(w * x, h * 0.56f))
            }
            listOf(0.32f, 0.50f).forEach { x ->
                drawCircle(tint, dotR, Offset(w * x, h * 0.71f))
            }
        }
    }

    @Composable
    fun PhoneCallIcon(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp,
        tint: Color = Color(0xFF10B981)
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val s = strokeStyle()
            val phone = Path().apply {
                moveTo(w * 0.28f, h * 0.16f)
                lineTo(w * 0.42f, h * 0.16f)
                lineTo(w * 0.46f, h * 0.36f)
                lineTo(w * 0.34f, h * 0.44f)
                cubicTo(w * 0.40f, h * 0.58f, w * 0.48f, h * 0.64f, w * 0.58f, h * 0.68f)
                lineTo(w * 0.66f, h * 0.56f)
                lineTo(w * 0.84f, h * 0.62f)
                lineTo(w * 0.84f, h * 0.78f)
                cubicTo(w * 0.84f, h * 0.85f, w * 0.76f, h * 0.88f, w * 0.68f, h * 0.86f)
                cubicTo(w * 0.36f, h * 0.78f, w * 0.16f, h * 0.56f, w * 0.16f, h * 0.28f)
                cubicTo(w * 0.16f, h * 0.20f, w * 0.22f, h * 0.16f, w * 0.28f, h * 0.16f)
                close()
            }
            drawPath(phone, tint.copy(alpha = 0.16f))
            drawPath(phone, tint, style = s)
        }
    }

    @Composable
    fun SlidersFilterIcon(
        modifier: Modifier = Modifier,
        size: Dp = 20.dp,
        tint: Color = MaterialTheme.colorScheme.onSurface
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val sw = 1.6.dp.toPx()
            val knobR = w * 0.085f
            drawLine(tint, Offset(w * 0.14f, h * 0.28f), Offset(w * 0.86f, h * 0.28f), sw, StrokeCap.Round)
            drawCircle(Color(0xFF0E121A), knobR + 1.dp.toPx(), Offset(w * 0.36f, h * 0.28f))
            drawCircle(tint, knobR, Offset(w * 0.36f, h * 0.28f), style = Stroke(sw))

            drawLine(tint, Offset(w * 0.14f, h * 0.54f), Offset(w * 0.86f, h * 0.54f), sw, StrokeCap.Round)
            drawCircle(Color(0xFF0E121A), knobR + 1.dp.toPx(), Offset(w * 0.66f, h * 0.54f))
            drawCircle(tint, knobR, Offset(w * 0.66f, h * 0.54f), style = Stroke(sw))

            drawLine(tint, Offset(w * 0.14f, h * 0.78f), Offset(w * 0.86f, h * 0.78f), sw, StrokeCap.Round)
            drawCircle(Color(0xFF0E121A), knobR + 1.dp.toPx(), Offset(w * 0.44f, h * 0.78f))
            drawCircle(tint, knobR, Offset(w * 0.44f, h * 0.78f), style = Stroke(sw))
        }
    }

    @Composable
    fun AiSparklesBadge(
        modifier: Modifier = Modifier,
        size: Dp = 22.dp,
        tint: Color = Color.White
    ) {
        Canvas(modifier = modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            fun drawFourPointStar(cx: Float, cy: Float, r: Float) {
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    quadraticTo(cx + r * 0.12f, cy - r * 0.12f, cx + r, cy)
                    quadraticTo(cx + r * 0.12f, cy + r * 0.12f, cx, cy + r)
                    quadraticTo(cx - r * 0.12f, cy + r * 0.12f, cx - r, cy)
                    quadraticTo(cx - r * 0.12f, cy - r * 0.12f, cx, cy - r)
                    close()
                }
                drawPath(p, tint)
            }
            drawFourPointStar(w * 0.44f, h * 0.52f, w * 0.34f)
            drawFourPointStar(w * 0.78f, h * 0.24f, w * 0.15f)
            drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.78f, h * 0.76f))
        }
    }
}
