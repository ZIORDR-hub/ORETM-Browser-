package com.example.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.requiredSize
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
        Vector24Canvas(size = size, modifier = modifier) {
            val star = path {
                val outerR = 9.4f
                val innerR = 4.2f
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val angle = Math.toRadians((-90 + i * 36).toDouble())
                    val px = 12f + (r * cos(angle)).toFloat()
                    val py = 12f + (r * sin(angle)).toFloat()
                    if (i == 0) m(px, py) else l(px, py)
                }
                close()
            }
            if (filled) {
                drawFilledPath(star, Brush.verticalGradient(listOf(tint, tint.copy(alpha = 0.78f))))
            } else {
                drawFilledPath(star, softFill(tint, topAlpha = 0.22f, bottomAlpha = 0.06f))
            }
            drawRawPath(star, tint, strokeWidth = 1.8f)
            drawGlossDot(10.6f, 8.8f, 0.65f, 0.5f)
        }
    }

    @Composable
    fun TabGroup(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.4f, 3.4f, 10.6f, 10.6f, 2.6f, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            drawRoundRect(10.0f, 10.0f, 10.6f, 10.6f, 2.6f, tint, fillAlpha = 0.24f, strokeWidth = 1.8f)
        }
    }

    @Composable
    fun RecentTabs(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(5.4f, 5.4f, 14.8f, 14.8f, 3.0f, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            val back = path {
                m(3.4f, 15.6f)
                l(3.4f, 5.6f)
                q(3.4f, 3.4f, 5.6f, 3.4f)
                l(15.6f, 3.4f)
            }
            drawRawPath(back, tint, strokeWidth = 1.75f)
            drawLine(12.8f, 9.6f, 12.8f, 16.0f, tint, width = 1.8f)
            drawLine(9.6f, 12.8f, 16.0f, 12.8f, tint, width = 1.8f)
        }
    }

    @Composable
    fun DesktopSite(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.0f, 4.2f, 18.0f, 12.0f, 2.6f, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            drawLine(12.0f, 16.2f, 12.0f, 19.8f, tint, width = 1.8f)
            drawLine(7.8f, 19.8f, 16.2f, 19.8f, tint, width = 1.8f)
            drawLine(5.6f, 6.8f, 10.6f, 6.8f, Color.White.copy(alpha = 0.4f), width = 1.0f)
        }
    }

    @Composable
    fun TranslateIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawLine(3.4f, 6.8f, 11.4f, 6.8f, tint, width = 1.8f)
            drawLine(7.4f, 3.8f, 7.4f, 6.8f, tint, width = 1.8f)
            val curve = path {
                m(4.8f, 6.8f)
                c(5.6f, 10.8f, 8.2f, 13.4f, 11.0f, 14.4f)
                m(10.0f, 6.8f)
                c(9.0f, 10.6f, 6.6f, 13.0f, 3.8f, 14.4f)
            }
            drawRawPath(curve, tint, strokeWidth = 1.75f)
            val letterA = path {
                m(12.6f, 20.2f)
                l(16.4f, 10.4f)
                l(20.2f, 20.2f)
            }
            drawRawPath(letterA, tint, strokeWidth = 1.8f)
            drawLine(14.0f, 17.2f, 18.8f, 17.2f, tint, width = 1.7f)
        }
    }

    @Composable
    fun ShortcutPin(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(6.2f, 2.8f, 11.6f, 18.4f, 2.8f, tint, fillAlpha = 0.12f, strokeWidth = 1.8f)
            drawLine(12.0f, 8.0f, 12.0f, 13.2f, tint, width = 1.8f)
            drawLine(9.4f, 10.6f, 14.6f, 10.6f, tint, width = 1.8f)
            drawSolidCircle(12.0f, 18.0f, 1.0f, tint)
        }
    }

    @Composable
    fun HelpCircle(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(12f, 12f, 9.0f, tint, fillAlpha = 0.12f, strokeWidth = 1.8f)
            val q = path {
                m(9.4f, 9.2f)
                c(9.4f, 6.8f, 14.6f, 6.8f, 14.6f, 9.6f)
                c(14.6f, 11.6f, 12.0f, 12.0f, 12.0f, 13.8f)
            }
            drawRawPath(q, tint, strokeWidth = 1.8f)
            drawSolidCircle(12.0f, 16.9f, 1.15f, tint)
        }
    }

    @Composable
    fun InfoCircle(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(12f, 12f, 9.0f, tint, fillAlpha = 0.12f, strokeWidth = 1.8f)
            drawSolidCircle(12.0f, 7.9f, 1.15f, tint)
            drawLine(12.0f, 11.0f, 12.0f, 16.8f, tint, width = 1.85f)
        }
    }

    @Composable
    fun UserProfile(modifier: Modifier = Modifier, size: Dp = 22.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(12.0f, 8.2f, 3.8f, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            val shoulders = path {
                m(5.0f, 19.4f)
                c(5.0f, 14.4f, 19.0f, 14.4f, 19.0f, 19.4f)
            }
            drawLayeredPath(shoulders, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
        }
    }

    @Composable
    fun SafetyCheck(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.primary) {
        Vector24Canvas(size = size, modifier = modifier) {
            val shield = path {
                m(12f, 2.8f)
                l(19.6f, 6.0f)
                l(19.6f, 11.8f)
                c(19.6f, 16.6f, 15.8f, 19.8f, 12f, 21.4f)
                c(8.2f, 19.8f, 4.4f, 16.6f, 4.4f, 11.8f)
                l(4.4f, 6.0f)
                close()
            }
            drawLayeredPath(shield, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            val pulse = path {
                m(7.8f, 12.4f)
                l(10.0f, 12.4f)
                l(11.3f, 9.4f)
                l(12.7f, 15.0f)
                l(14.1f, 12.4f)
                l(16.2f, 12.4f)
            }
            drawRawPath(pulse, tint, strokeWidth = 1.75f)
        }
    }

    @Composable
    fun KeyPassword(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(8.0f, 12.0f, 4.0f, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            drawLine(12.0f, 12.0f, 20.8f, 12.0f, tint, width = 1.8f)
            drawLine(17.2f, 12.0f, 17.2f, 15.8f, tint, width = 1.8f)
            drawLine(20.0f, 12.0f, 20.0f, 15.2f, tint, width = 1.8f)
        }
    }

    @Composable
    fun Bell(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val bell = path {
                m(5.8f, 16.4f)
                l(6.8f, 10.2f)
                c(6.8f, 5.4f, 17.2f, 5.4f, 17.2f, 10.2f)
                l(18.2f, 16.4f)
                close()
            }
            drawLayeredPath(bell, tint, fillAlpha = 0.15f, strokeWidth = 1.8f)
            drawLine(4.2f, 16.4f, 19.8f, 16.4f, tint, width = 1.8f)
            drawArc(10.0f, 16.8f, 4.0f, 3.2f, 0f, 180f, tint, strokeWidth = 1.8f)
        }
    }

    @Composable
    fun SiteSettings(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
            val w = this.size.width
            val h = this.size.height
            drawRoundRect(tint, Offset(w * 0.24f, h * 0.22f), Size(w * 0.18f, h * 0.56f), CornerRadius(2.dp.toPx()))
            drawRoundRect(tint, Offset(w * 0.58f, h * 0.22f), Size(w * 0.18f, h * 0.56f), CornerRadius(2.dp.toPx()))
        }
    }

    @Composable
    fun SkipNextIcon(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.2f, 4.8f, 17.6f, 14.4f, 2.6f, tint, fillAlpha = 0.13f, strokeWidth = 1.8f)
            drawRoundRect(5.8f, 7.6f, 5.2f, 4.8f, 1.1f, tint, fillAlpha = 0.26f, strokeWidth = 1.6f)
            drawLine(13.0f, 8.2f, 18.2f, 8.2f, tint, width = 1.7f)
            drawLine(13.0f, 11.4f, 18.2f, 11.4f, tint, width = 1.7f)
            drawLine(5.8f, 15.6f, 18.2f, 15.6f, tint.copy(alpha = 0.82f), width = 1.7f)
        }
    }

    @Composable
    fun RadioIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.4f, 8.2f, 17.2f, 11.6f, 2.8f, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            drawLine(5.8f, 8.2f, 17.2f, 3.4f, tint, width = 1.8f)
            drawCircle(8.4f, 14.0f, 2.7f, tint, fillAlpha = 0.24f, strokeWidth = 1.7f)
            drawSolidCircle(8.4f, 14.0f, 0.8f, tint)
            drawLine(13.2f, 12.2f, 17.8f, 12.2f, tint, width = 1.7f)
            drawLine(13.2f, 15.4f, 17.8f, 15.4f, tint, width = 1.7f)
        }
    }

    @Composable
    fun TvIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(2.8f, 5.4f, 18.4f, 12.8f, 2.8f, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            drawLine(7.8f, 20.4f, 16.2f, 20.4f, tint, width = 1.8f)
            val play = path {
                m(10.2f, 9.0f)
                l(15.4f, 11.8f)
                l(10.2f, 14.6f)
                close()
            }
            drawFilledPath(play, tint)
        }
    }

    @Composable
    fun ExchangeIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(2.8f, 3.8f, 18.4f, 16.4f, 3.0f, tint, fillAlpha = 0.12f, strokeWidth = 0f)
            drawLine(5.0f, 8.6f, 19.0f, 8.6f, tint, width = 1.8f)
            drawLine(15.2f, 5.2f, 19.0f, 8.6f, tint, width = 1.8f)
            drawLine(19.0f, 15.4f, 5.0f, 15.4f, tint, width = 1.8f)
            drawLine(8.8f, 18.8f, 5.0f, 15.4f, tint, width = 1.8f)
        }
    }

    @Composable
    fun AssistantIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color.White) {
        Vector24Canvas(size = size, modifier = modifier) {
            val bubble = path {
                m(4.4f, 6.2f)
                l(19.6f, 6.2f)
                q(21.2f, 6.2f, 21.2f, 8.0f)
                l(21.2f, 15.2f)
                q(21.2f, 17.0f, 19.4f, 17.0f)
                l(10.2f, 17.0f)
                l(5.4f, 20.6f)
                l(5.4f, 17.0f)
                q(2.8f, 17.0f, 2.8f, 15.2f)
                l(2.8f, 8.0f)
                q(2.8f, 6.2f, 4.4f, 6.2f)
                close()
            }
            drawLayeredPath(bubble, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            drawSolidCircle(8.6f, 11.6f, 1.15f, tint)
            drawSolidCircle(12.0f, 11.6f, 1.15f, tint)
            drawSolidCircle(15.4f, 11.6f, 1.15f, tint)
        }
    }

    @Composable
    fun DragHandleIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawLine(4.4f, 7.6f, 19.6f, 7.6f, tint, width = 1.8f)
            drawLine(4.4f, 12.0f, 19.6f, 12.0f, tint, width = 1.8f)
            drawLine(4.4f, 16.4f, 19.6f, 16.4f, tint, width = 1.8f)
        }
    }

    @Composable
    fun GearIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Vector24Canvas(size = size, modifier = modifier) {
            val gear = path {
                val outerR = 9.2f
                val innerR = 6.9f
                for (i in 0 until 8) {
                    val base = i * 45.0 - 90.0
                    listOf(
                        base - 14.0 to innerR,
                        base - 9.0 to outerR,
                        base + 9.0 to outerR,
                        base + 14.0 to innerR
                    ).forEachIndexed { idx, (deg, r) ->
                        val rad = Math.toRadians(deg)
                        val px = 12f + (r * cos(rad)).toFloat()
                        val py = 12f + (r * sin(rad)).toFloat()
                        if (i == 0 && idx == 0) m(px, py) else l(px, py)
                    }
                }
                close()
            }
            drawLayeredPath(gear, tint, fillAlpha = 0.16f, strokeWidth = 1.75f)
            drawCircle(12f, 12f, 3.0f, tint, fillAlpha = 0.08f, strokeWidth = 1.8f)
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
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(12f, 12f, 4.8f, tint, fillAlpha = 0.26f, strokeWidth = 1.8f)
            for (angle in 0 until 360 step 45) {
                val rad = Math.toRadians(angle.toDouble())
                val sr = 7.6f
                val er = if (angle % 90 == 0) 10.4f else 9.4f
                drawLine(
                    12f + (sr * cos(rad)).toFloat(),
                    12f + (sr * sin(rad)).toFloat(),
                    12f + (er * cos(rad)).toFloat(),
                    12f + (er * sin(rad)).toFloat(),
                    tint,
                    width = 1.7f
                )
            }
        }
    }

    @Composable
    fun VpnShieldKey(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF6366F1)) {
        Vector24Canvas(size = size, modifier = modifier) {
            val outer = path {
                m(12f, 2.4f)
                l(20.0f, 5.6f)
                l(20.0f, 11.8f)
                c(20.0f, 16.8f, 16.0f, 20.0f, 12f, 21.6f)
                c(8.0f, 20.0f, 4.0f, 16.8f, 4.0f, 11.8f)
                l(4.0f, 5.6f)
                close()
            }
            drawLayeredPath(outer, tint, fillAlpha = 0.16f, strokeWidth = 1.8f)
            drawCircle(12.0f, 10.4f, 2.2f, tint, fillAlpha = 0.16f, strokeWidth = 1.7f)
            drawLine(12.0f, 12.6f, 12.0f, 17.2f, tint, width = 1.75f)
            drawLine(12.0f, 15.6f, 14.3f, 15.6f, tint, width = 1.75f)
        }
    }

    @Composable
    fun VirusScanIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF22C55E)) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(12f, 12f, 8.6f, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            drawCircle(12f, 12f, 5.2f, tint.copy(alpha = 0.45f), fillAlpha = 0f, strokeWidth = 1.15f)
            drawLine(12f, 12f, 17.8f, 6.2f, tint, width = 1.75f)
            drawSolidCircle(12f, 12f, 1.3f, tint)
        }
    }

    @Composable
    fun LibraryBooks(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF0EA5E9)) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.4f, 4.4f, 4.2f, 15.2f, 1.2f, tint, fillAlpha = 0.18f, strokeWidth = 1.75f)
            drawRoundRect(9.4f, 5.8f, 4.2f, 13.8f, 1.2f, tint, fillAlpha = 0.10f, strokeWidth = 1.75f)
            val tilted = path {
                m(15.4f, 5.4f)
                l(19.2f, 4.4f)
                l(21.2f, 18.6f)
                l(17.4f, 19.6f)
                close()
            }
            drawLayeredPath(tilted, tint, fillAlpha = 0.16f, strokeWidth = 1.75f)
        }
    }

    @Composable
    fun ExplorerFolder(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFFF59E0B)) {
        Vector24Canvas(size = size, modifier = modifier) {
            val folder = path {
                m(3.0f, 6.8f)
                q(3.0f, 4.8f, 5.0f, 4.8f)
                l(9.6f, 4.8f)
                l(11.6f, 7.2f)
                l(19.0f, 7.2f)
                q(21.0f, 7.2f, 21.0f, 9.2f)
                l(21.0f, 17.6f)
                q(21.0f, 19.6f, 19.0f, 19.6f)
                l(5.0f, 19.6f)
                q(3.0f, 19.6f, 3.0f, 17.6f)
                close()
            }
            drawLayeredPath(folder, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            drawLine(5.4f, 11.2f, 18.6f, 11.2f, tint.copy(alpha = 0.6f), width = 1.35f)
        }
    }

    @Composable
    fun TaskCheck(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFFF59E0B)) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(3.4f, 3.4f, 17.2f, 17.2f, 4.2f, tint, fillAlpha = 0.15f, strokeWidth = 1.8f)
            val check = path {
                m(7.6f, 12.2f)
                l(10.6f, 15.2f)
                l(16.6f, 8.8f)
            }
            drawRawPath(check, tint, strokeWidth = 1.9f)
        }
    }

    @Composable
    fun CalculatorIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF8B5CF6)) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(4.4f, 3.0f, 15.2f, 18.0f, 3.0f, tint, fillAlpha = 0.14f, strokeWidth = 1.8f)
            drawSolidRoundRect(6.8f, 5.4f, 10.4f, 3.8f, 1.2f, tint.copy(alpha = 0.42f))
            listOf(8.2f, 12.0f, 15.8f).forEach { cx ->
                drawSolidCircle(cx, 13.0f, 1.05f, tint)
                drawSolidCircle(cx, 16.8f, 1.05f, tint)
            }
        }
    }

    @Composable
    fun TimerIcon(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFFEF4444)) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawLine(8.8f, 3.0f, 15.2f, 3.0f, tint, width = 1.8f)
            drawLine(12.0f, 3.0f, 12.0f, 5.6f, tint, width = 1.8f)
            drawCircle(12.0f, 13.2f, 7.6f, tint, fillAlpha = 0.15f, strokeWidth = 1.8f)
            drawLine(12.0f, 13.2f, 15.6f, 9.6f, tint, width = 1.8f)
            drawSolidCircle(12.0f, 13.2f, 0.9f, tint)
        }
    }

    @Composable
    fun LockClosed(modifier: Modifier = Modifier, size: Dp = 24.dp, tint: Color = Color(0xFF8B5CF6)) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawRoundRect(4.6f, 10.6f, 14.8f, 9.8f, 2.8f, tint, fillAlpha = 0.18f, strokeWidth = 1.8f)
            drawArc(7.4f, 4.0f, 9.2f, 12.8f, 180f, 180f, tint, strokeWidth = 1.8f)
            drawSolidCircle(12.0f, 15.2f, 1.35f, tint)
            drawLine(12.0f, 15.8f, 12.0f, 17.6f, tint, width = 1.5f)
        }
    }

    @Composable
    fun ZoomLoupe(modifier: Modifier = Modifier, size: Dp = 20.dp, tint: Color = Color(0xFF38BDF8)) {
        Vector24Canvas(size = size, modifier = modifier) {
            drawCircle(10.6f, 10.6f, 7.0f, tint, fillAlpha = 0.18f, strokeWidth = 1.85f)
            drawArc(6.6f, 6.6f, 8.0f, 8.0f, 200f, 72f, Color.White.copy(alpha = 0.52f), strokeWidth = 1.2f)
            drawLine(10.6f, 7.8f, 10.6f, 13.4f, tint, width = 1.7f)
            drawLine(7.8f, 10.6f, 13.4f, 10.6f, tint, width = 1.7f)
            drawLine(15.8f, 15.8f, 20.4f, 20.4f, tint, width = 2.1f)
        }
    }

    @Composable
    fun SortIcon(modifier: Modifier = Modifier, size: Dp = 18.dp, tint: Color = MaterialTheme.colorScheme.onSurface) {
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
        Vector24Canvas(size = size, modifier = modifier) {
            drawLine(3.4f, 6.8f, 6.8f, 6.8f, tint, width = 1.8f)
            drawLine(11.4f, 6.8f, 20.6f, 6.8f, tint, width = 1.8f)
            drawCircle(9.1f, 6.8f, 2.2f, tint, fillAlpha = 0.20f, strokeWidth = 1.8f)

            drawLine(3.4f, 12.0f, 13.4f, 12.0f, tint, width = 1.8f)
            drawLine(18.0f, 12.0f, 20.6f, 12.0f, tint, width = 1.8f)
            drawCircle(15.7f, 12.0f, 2.2f, tint, fillAlpha = 0.20f, strokeWidth = 1.8f)

            drawLine(3.4f, 17.2f, 8.2f, 17.2f, tint, width = 1.8f)
            drawLine(12.8f, 17.2f, 20.6f, 17.2f, tint, width = 1.8f)
            drawCircle(10.5f, 17.2f, 2.2f, tint, fillAlpha = 0.20f, strokeWidth = 1.8f)
        }
    }

    @Composable
    fun AiSparklesBadge(
        modifier: Modifier = Modifier,
        size: Dp = 22.dp,
        tint: Color = Color.White
    ) {
        Canvas(modifier = modifier.requiredSize(size).aspectRatio(1f)) {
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
