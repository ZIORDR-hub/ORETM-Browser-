package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.OretmAiEasterEggType
import com.example.ui.icons.OretmMenuIcons
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OretmAiEasterEggOverlay(
    eggType: OretmAiEasterEggType?,
    onDismiss: () -> Unit
) {
    val visible = eggType != null
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(220))
    ) {
        val egg = eggType ?: return@AnimatedVisibility
        val accent = Color(egg.accentHex)
        val bg = Color(egg.backgroundHex)

        val transition = rememberInfiniteTransition(label = "oretm_ai_egg")
        val phase = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
        val pulse = transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .testTag("oretm_ai_easter_egg_${egg.name}")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val p = phase.value

                when (egg) {
                    OretmAiEasterEggType.GREECE -> {
                        // Falling/rotating 3D-style blue & white cubes
                        for (i in 0 until 12) {
                            val fx = ((i * 0.19f + 0.07f) % 0.92f) + 0.04f
                            val fy = ((p + i * 0.13f) % 1.15f) - 0.10f
                            val cubeSize = (20 + (i % 4) * 9).dp.toPx()
                            val cx = w * fx
                            val cy = h * fy
                            rotate(degrees = (p * 360f + i * 42f), pivot = Offset(cx, cy)) {
                                drawRect(
                                    color = if (i % 2 == 0) Color(0xFF38BDF8).copy(alpha = 0.36f)
                                    else Color.White.copy(alpha = 0.24f),
                                    topLeft = Offset(cx - cubeSize / 2f, cy - cubeSize / 2f),
                                    size = Size(cubeSize, cubeSize)
                                )
                                drawRect(
                                    color = Color(0xFF7DD3FC).copy(alpha = 0.72f),
                                    topLeft = Offset(cx - cubeSize / 2f, cy - cubeSize / 2f),
                                    size = Size(cubeSize, cubeSize),
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                            }
                        }
                    }

                    OretmAiEasterEggType.TURKEY, OretmAiEasterEggType.CHINA -> {
                        // Celebratory radial fireworks
                        val secondary = if (egg == OretmAiEasterEggType.TURKEY) Color(0xFFFFFFFF) else Color(0xFFEF4444)
                        val centers = listOf(
                            Offset(w * 0.24f, h * 0.22f),
                            Offset(w * 0.76f, h * 0.20f),
                            Offset(w * 0.50f, h * 0.30f)
                        )
                        centers.forEachIndexed { idx, c ->
                            val localP = (p + idx * 0.33f) % 1f
                            val maxR = w * (0.16f + 0.10f * idx)
                            val r = maxR * localP
                            val alpha = (1f - localP).coerceIn(0f, 1f)
                            for (ray in 0 until 14) {
                                val ang = (ray * (360f / 14f)) * (Math.PI / 180.0)
                                val sx = c.x + (cos(ang) * r * 0.35f).toFloat()
                                val sy = c.y + (sin(ang) * r * 0.35f).toFloat()
                                val ex = c.x + (cos(ang) * r).toFloat()
                                val ey = c.y + (sin(ang) * r).toFloat()
                                drawLine(
                                    color = (if (ray % 2 == 0) accent else secondary).copy(alpha = alpha * 0.9f),
                                    start = Offset(sx, sy),
                                    end = Offset(ex, ey),
                                    strokeWidth = 3.dp.toPx()
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = 3.dp.toPx(),
                                    center = Offset(ex, ey)
                                )
                            }
                        }
                    }

                    OretmAiEasterEggType.ROOT -> {
                        // Matrix-style falling green grid lines
                        val cols = 14
                        val stepX = w / cols
                        for (c in 0 until cols) {
                            val x = c * stepX + stepX * 0.5f
                            val headY = ((p + c * 0.17f) % 1.2f) * h
                            drawLine(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF22C55E).copy(alpha = 0.45f),
                                        Color(0xFF86EFAC).copy(alpha = 0.85f)
                                    ),
                                    startY = headY - 140.dp.toPx(),
                                    endY = headY
                                ),
                                start = Offset(x, (headY - 140.dp.toPx()).coerceAtLeast(0f)),
                                end = Offset(x, headY),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }

                    OretmAiEasterEggType.BROKEN -> {
                        // Shattered glass crack lines radiating from center-top
                        val origin = Offset(w * 0.52f, h * 0.28f)
                        val crackAngles = listOf(12f, 48f, 95f, 134f, 185f, 224f, 272f, 318f, 345f)
                        crackAngles.forEachIndexed { idx, deg ->
                            val rad = deg * (Math.PI / 180.0)
                            val path = Path().apply {
                                moveTo(origin.x, origin.y)
                                val midR = (w * 0.24f) + (idx % 3) * 18.dp.toPx()
                                lineTo(
                                    origin.x + (cos(rad + 0.08) * midR).toFloat(),
                                    origin.y + (sin(rad + 0.08) * midR).toFloat()
                                )
                                val endR = w * 0.82f
                                lineTo(
                                    origin.x + (cos(rad - 0.06) * endR).toFloat(),
                                    origin.y + (sin(rad - 0.06) * endR).toFloat()
                                )
                            }
                            drawPath(
                                path = path,
                                color = Color.White.copy(alpha = 0.35f + 0.2f * pulse.value),
                                style = Stroke(width = if (idx % 2 == 0) 2.5.dp.toPx() else 1.4.dp.toPx())
                            )
                        }
                        drawCircle(
                            color = accent.copy(alpha = 0.25f * pulse.value),
                            radius = 52.dp.toPx(),
                            center = origin
                        )
                    }

                    OretmAiEasterEggType.DEPNUT -> {
                        // Expanding glitch shockwave rings
                        val cx = w * 0.5f
                        val cy = h * 0.44f
                        for (ring in 0 until 4) {
                            val localP = (p + ring * 0.25f) % 1f
                            drawCircle(
                                color = (if (ring % 2 == 0) accent else Color(0xFF38BDF8)).copy(alpha = (1f - localP) * 0.65f),
                                radius = maxOf(w, h) * 0.62f * localP,
                                center = Offset(cx, cy),
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(30.dp),
                    color = bg.copy(alpha = 0.92f),
                    border = BorderStroke(1.8.dp, accent.copy(alpha = 0.85f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            OretmMenuIcons.AiSparklesBadge(size = 28.dp, tint = accent)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accent.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = egg.badgeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    fontFamily = if (egg == OretmAiEasterEggType.ROOT) FontFamily.Monospace else FontFamily.SansSerif
                                ),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = egg.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = if (egg == OretmAiEasterEggType.ROOT) FontFamily.Monospace else FontFamily.SansSerif
                            ),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = egg.subtitle,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = if (egg == OretmAiEasterEggType.ROOT) FontFamily.Monospace else FontFamily.SansSerif
                            ),
                            color = Color.White.copy(alpha = 0.82f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = if (egg == OretmAiEasterEggType.CHINA) Color.Black else Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("oretm_ai_easter_egg_dismiss")
                        ) {
                            Text(
                                text = "Вернуться в ORETM Browser",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}
