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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.icons.OretmMenuIcons

@Composable
fun DprkEasterEggOverlay(
    visible: Boolean,
    onEscapeToEurope: () -> Unit
) {
    if (visible) {
        BackHandler(onBack = onEscapeToEurope)
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(220))
    ) {
        val transition = rememberInfiniteTransition(label = "dprk_alarm")
        val sirenAlpha = transition.animateFloat(
            initialValue = 0.16f,
            targetValue = 0.56f,
            animationSpec = infiniteRepeatable(
                animation = tween(420, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "siren_alpha"
        )
        val rocketProgress = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2100, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "rocket_flight"
        )
        val flashPulse = transition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "flash_pulse"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF140206))
                .testTag("dprk_easter_egg_overlay")
        ) {
            // Animated red siren wash + cartoon rocket trajectory + impact flash
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Flashing red alert overlay
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF1E38).copy(alpha = sirenAlpha.value),
                            Color(0xFF5A0010).copy(alpha = sirenAlpha.value * 0.7f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.42f),
                        radius = maxOf(w, h) * 0.75f
                    )
                )

                // Radar rings
                val cx = w * 0.5f
                val cy = h * 0.35f
                listOf(0.18f, 0.32f, 0.46f).forEach { factor ->
                    drawCircle(
                        color = Color(0xFFFF4D6D).copy(alpha = 0.16f),
                        radius = w * factor,
                        center = Offset(cx, cy),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }

                // Cartoon rocket flying across screen
                val p = rocketProgress.value
                val rx = w * (0.05f + 0.85f * p)
                val ry = h * (0.14f + 0.24f * p - 0.10f * kotlin.math.sin(p * Math.PI).toFloat())

                // Smoke/flame trail
                drawCircle(
                    color = Color(0xFFFF9800).copy(alpha = 0.72f),
                    radius = 22.dp.toPx() * (1f - p * 0.3f),
                    center = Offset(rx - 28.dp.toPx(), ry - 6.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFFFFEB3B).copy(alpha = 0.85f),
                    radius = 12.dp.toPx(),
                    center = Offset(rx - 18.dp.toPx(), ry - 3.dp.toPx())
                )

                // Cartoon missile body
                rotate(degrees = 18f, pivot = Offset(rx, ry)) {
                    val bodyPath = Path().apply {
                        moveTo(rx + 28.dp.toPx(), ry)
                        quadraticTo(rx + 10.dp.toPx(), ry - 12.dp.toPx(), rx - 16.dp.toPx(), ry - 10.dp.toPx())
                        lineTo(rx - 20.dp.toPx(), ry - 18.dp.toPx())
                        lineTo(rx - 12.dp.toPx(), ry - 8.dp.toPx())
                        lineTo(rx - 12.dp.toPx(), ry + 8.dp.toPx())
                        lineTo(rx - 20.dp.toPx(), ry + 18.dp.toPx())
                        lineTo(rx - 16.dp.toPx(), ry + 10.dp.toPx())
                        quadraticTo(rx + 10.dp.toPx(), ry + 12.dp.toPx(), rx + 28.dp.toPx(), ry)
                        close()
                    }
                    drawPath(bodyPath, Color(0xFFE2E8F0))
                    // Red nose cone
                    val nose = Path().apply {
                        moveTo(rx + 28.dp.toPx(), ry)
                        lineTo(rx + 12.dp.toPx(), ry - 8.dp.toPx())
                        lineTo(rx + 12.dp.toPx(), ry + 8.dp.toPx())
                        close()
                    }
                    drawPath(nose, Color(0xFFEF4444))
                    // Window
                    drawCircle(Color(0xFF38BDF8), radius = 4.5.dp.toPx(), center = Offset(rx + 2.dp.toPx(), ry))
                }

                // Impact cartoon flash near bottom right of radar when p > 0.72
                if (p > 0.72f) {
                    val blastFactor = ((p - 0.72f) / 0.28f).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color(0xFFFFD600).copy(alpha = (1f - blastFactor) * 0.85f),
                        radius = w * (0.06f + 0.28f * blastFactor),
                        center = Offset(w * 0.82f, h * 0.36f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - blastFactor) * flashPulse.value),
                        radius = w * (0.03f + 0.14f * blastFactor),
                        center = Offset(w * 0.82f, h * 0.36f)
                    )
                }
            }

            // Center meme card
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
                    color = Color(0xFF1F060C).copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, Color(0xFFFF3B5C))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444).copy(alpha = 0.24f)),
                                contentAlignment = Alignment.Center
                            ) {
                                OretmMenuIcons.WarningTriangle(size = 28.dp, tint = Color(0xFFFFD600))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            OretmMenuIcons.DprkFlagBadge(width = 48.dp, height = 32.dp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFF1E38)
                        ) {
                            Text(
                                text = "ТРЕВОГА • РЕЖИМ ПАСХАЛКИ",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "КИМ ЧЕН ЫН НАШЁЛ ТЕБЯ!",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Black,
                                lineHeight = 30.sp
                            ),
                            color = Color(0xFFFFE4E6),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "На тебя упадёт ядерка!",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFD600),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Координаты: Пхеньян-Интернет. Секретный мем-режим ORETM Browser активирован — скорее спасайтесь!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.80f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        Button(
                            onClick = onEscapeToEurope,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2563EB),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("dprk_escape_button")
                        ) {
                            Text(
                                text = "Убежать обратно в Европу",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}
