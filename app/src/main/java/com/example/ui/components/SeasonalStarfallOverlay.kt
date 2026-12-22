package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class StarfallEffectType {
    FALLING_STARS,
    AURORA,
    SNOWFLAKES,
    NEON_COMETS,
    GOLD_SPARKS
}

@Immutable
data class SeasonalEasterEggTheme(
    val id: String,
    val badgeTitle: String,
    val headline: String,
    val message: String,
    val surpriseText: String,
    val effectType: StarfallEffectType,
    val bgTop: Color,
    val bgBottom: Color,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color,
    val periodLabel: String
)

fun currentSeasonalEasterEgg(calendar: Calendar = Calendar.getInstance()): SeasonalEasterEggTheme {
    val weekOfYear = calendar.get(Calendar.WEEK_OF_YEAR).coerceAtLeast(1)
    val month = calendar.get(Calendar.MONTH) // 0..11
    val biweeklySlot = ((weekOfYear - 1) / 2)
    val rotationIndex = (biweeklySlot + month) % 5

    val monthNames = arrayOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )
    val partLabel = if (weekOfYear % 2 == 1) "выпуск I" else "выпуск II"
    val periodLabel = "${monthNames[month.coerceIn(0, 11)]} • неделя $weekOfYear ($partLabel)"

    return when (rotationIndex) {
        0 -> SeasonalEasterEggTheme(
            id = "aurora_wave",
            badgeTitle = "СЕВЕРНОЕ СИЯНИЕ",
            headline = "Магия неба от ZIORDR Studio",
            message = "Вы открыли секретный режим тройным тапом. Пусть эта неделя принесёт свежие идеи и быстрые маршруты в сети.",
            surpriseText = "Секрет разблокирован: +100% к скорости вдохновения и сияющий щит ORETM.",
            effectType = StarfallEffectType.AURORA,
            bgTop = Color(0xFF020B1C),
            bgBottom = Color(0xFF042F2E),
            primaryColor = Color(0xFF34D399),
            secondaryColor = Color(0xFF38BDF8),
            glowColor = Color(0xFFA7F3D0),
            periodLabel = periodLabel
        )
        1 -> SeasonalEasterEggTheme(
            id = "winter_snowfall",
            badgeTitle = "КРИСТАЛЬНЫЙ СНЕГОПАД",
            headline = "Тихий уют в ORETM Browser",
            message = "Среди миллионов страниц вы нашли скрытую зимнюю комнату ZIORDR Studio. Ловите падающие кристаллы удачи!",
            surpriseText = "Секретный статус: Хранитель спокойного веба активирован.",
            effectType = StarfallEffectType.SNOWFLAKES,
            bgTop = Color(0xFF07152B),
            bgBottom = Color(0xFF172554),
            primaryColor = Color(0xFF7DD3FC),
            secondaryColor = Color(0xFFE0F2FE),
            glowColor = Color(0xFFBAE6FD),
            periodLabel = periodLabel
        )
        2 -> SeasonalEasterEggTheme(
            id = "neon_comets",
            badgeTitle = "НЕОНОВЫЕ КОМЕТЫ",
            headline = "Космический форсаж включён",
            message = "Каждые 1–2 недели эта пасхалка меняет цвет, частицы и послание. Попробуйте поймать 5 комет пальцем!",
            surpriseText = "Пилот кибер-орбиты: космический след добавлен к вашему настроению.",
            effectType = StarfallEffectType.NEON_COMETS,
            bgTop = Color(0xFF140529),
            bgBottom = Color(0xFF0B1120),
            primaryColor = Color(0xFFE879F9),
            secondaryColor = Color(0xFF22D3EE),
            glowColor = Color(0xFFF5D0FE),
            periodLabel = periodLabel
        )
        3 -> SeasonalEasterEggTheme(
            id = "gold_sparks",
            badgeTitle = "ЗОЛОТЫЕ ИСКРЫ",
            headline = "Тёплое сияние ZIORDR Studio",
            message = "Вы нашли редкий выпуск пасхалки! Загадывайте желание, пока над экраном пролетают золотые искры.",
            surpriseText = "Легендарная находка: золотой импульс удачи сохранён на этот месяц.",
            effectType = StarfallEffectType.GOLD_SPARKS,
            bgTop = Color(0xFF1C1004),
            bgBottom = Color(0xFF0F172A),
            primaryColor = Color(0xFFFBBF24),
            secondaryColor = Color(0xFFFB923C),
            glowColor = Color(0xFFFEF08A),
            periodLabel = periodLabel
        )
        else -> SeasonalEasterEggTheme(
            id = "classic_starfall",
            badgeTitle = "НОЧНОЙ ЗВЕЗДОПАД",
            headline = "Загадайте желание!",
            message = "Спасибо, что пользуетесь ORETM Browser. Тапайте по падающим звёздам, чтобы собрать свой звёздный запас!",
            surpriseText = "Вы поймали созвездие ZIORDR — в следующем месяце вас ждёт новая тема!",
            effectType = StarfallEffectType.FALLING_STARS,
            bgTop = Color(0xFF05081B),
            bgBottom = Color(0xFF1E1B4B),
            primaryColor = Color(0xFF60A5FA),
            secondaryColor = Color(0xFFC084FC),
            glowColor = Color(0xFFE0E7FF),
            periodLabel = periodLabel
        )
    }
}

private data class StarSeed(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val angleDeg: Float,
    val twinklePhase: Float
)

private data class TapBurst(
    val x: Float,
    val y: Float,
    val createdAtPhase: Float
)

@Composable
fun SeasonalStarfallOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    if (visible) {
        BackHandler(onBack = onDismiss)
    }

    val theme = remember(visible) { currentSeasonalEasterEgg() }
    val stars = remember {
        List(38) { idx ->
            StarSeed(
                xFrac = ((idx * 37 + 11) % 100) / 100f,
                yOffset = ((idx * 53) % 100) / 100f,
                speed = 0.65f + (idx % 6) * 0.22f,
                sizeDp = 3f + (idx % 5) * 1.4f,
                angleDeg = 22f + (idx % 4) * 5f,
                twinklePhase = (idx * 0.7f) % (2f * PI.toFloat())
            )
        }
    }

    var caughtCount by remember(visible) { mutableIntStateOf(0) }
    val tapBursts = remember { mutableStateListOf<TapBurst>() }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260)),
        exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.96f, animationSpec = tween(220))
    ) {
        val transition = rememberInfiniteTransition(label = "starfall_transition")
        val cycle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 7200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "starfall_cycle"
        )
        val pulse by transition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "starfall_pulse"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom))
                )
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        caughtCount += 1
                        tapBursts.add(TapBurst(tapOffset.x, tapOffset.y, cycle))
                        if (tapBursts.size > 12) tapBursts.removeAt(0)
                    }
                }
                .testTag("starfall_easter_egg_overlay")
        ) {
            // Animated seasonal sky layer
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (w <= 1f || h <= 1f) return@Canvas

                // Ambient Aurora waves for AURORA mode
                if (theme.effectType == StarfallEffectType.AURORA) {
                    val shift = sin(cycle * 2f * PI.toFloat()) * w * 0.08f
                    val auroraPath = Path().apply {
                        moveTo(0f, h * 0.28f)
                        cubicTo(
                            w * 0.28f + shift, h * 0.14f,
                            w * 0.65f - shift, h * 0.36f,
                            w, h * 0.20f
                        )
                        lineTo(w, h * 0.44f)
                        cubicTo(
                            w * 0.60f - shift, h * 0.52f,
                            w * 0.30f + shift, h * 0.28f,
                            0f, h * 0.46f
                        )
                        close()
                    }
                    drawPath(
                        path = auroraPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                theme.primaryColor.copy(alpha = 0.26f * pulse),
                                theme.secondaryColor.copy(alpha = 0.30f),
                                Color.Transparent
                            )
                        )
                    )
                }

                // Background static twinkling stars
                stars.take(20).forEach { s ->
                    val tw = 0.35f + 0.65f * ((sin(cycle * 6f * PI.toFloat() + s.twinklePhase) + 1f) / 2f)
                    drawCircle(
                        color = theme.glowColor.copy(alpha = tw * 0.65f),
                        radius = (s.sizeDp * 0.42f).dp.toPx(),
                        center = Offset(s.xFrac * w, (s.yOffset * 0.85f) * h)
                    )
                }

                // Moving seasonal particles
                stars.forEachIndexed { idx, s ->
                    val t = (cycle * s.speed + s.yOffset) % 1f
                    when (theme.effectType) {
                        StarfallEffectType.SNOWFLAKES -> {
                            val drift = sin(t * 2f * PI.toFloat() + s.twinklePhase) * 26.dp.toPx()
                            val px = s.xFrac * w + drift
                            val py = t * (h + 40.dp.toPx()) - 20.dp.toPx()
                            val r = s.sizeDp.dp.toPx() * 0.72f
                            drawCircle(
                                color = theme.secondaryColor.copy(alpha = 0.72f),
                                radius = r,
                                center = Offset(px, py)
                            )
                            drawLine(
                                color = theme.primaryColor.copy(alpha = 0.45f),
                                start = Offset(px - r * 1.4f, py),
                                end = Offset(px + r * 1.4f, py),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        StarfallEffectType.GOLD_SPARKS -> {
                            val drift = sin(t * 4f * PI.toFloat() + s.twinklePhase) * 18.dp.toPx()
                            val px = s.xFrac * w + drift
                            val py = (1f - t) * (h + 24.dp.toPx())
                            val alpha = (1f - t * 0.65f).coerceIn(0.2f, 1f)
                            val col = if (idx % 2 == 0) theme.primaryColor else theme.secondaryColor
                            drawCircle(
                                color = col.copy(alpha = alpha * 0.35f),
                                radius = (s.sizeDp * 1.9f).dp.toPx(),
                                center = Offset(px, py)
                            )
                            drawCircle(
                                color = theme.glowColor.copy(alpha = alpha),
                                radius = (s.sizeDp * 0.65f).dp.toPx(),
                                center = Offset(px, py)
                            )
                        }
                        StarfallEffectType.NEON_COMETS,
                        StarfallEffectType.FALLING_STARS,
                        StarfallEffectType.AURORA -> {
                            val rad = s.angleDeg * (PI / 180.0)
                            val startX = (s.xFrac * 1.25f - 0.1f) * w
                            val startY = -40.dp.toPx()
                            val dist = (h + w * 0.35f) * t
                            val headX = startX + (sin(rad) * dist).toFloat()
                            val headY = startY + (cos(rad) * dist).toFloat()
                            val tailLen = if (theme.effectType == StarfallEffectType.NEON_COMETS) 88.dp.toPx() else 54.dp.toPx()
                            val tailX = headX - (sin(rad) * tailLen).toFloat()
                            val tailY = headY - (cos(rad) * tailLen).toFloat()
                            val color = if (idx % 2 == 0) theme.primaryColor else theme.secondaryColor
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.Transparent, color.copy(alpha = 0.85f)),
                                    start = Offset(tailX, tailY),
                                    end = Offset(headX, headY)
                                ),
                                start = Offset(tailX, tailY),
                                end = Offset(headX, headY),
                                strokeWidth = if (theme.effectType == StarfallEffectType.NEON_COMETS) 3.dp.toPx() else 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = theme.glowColor.copy(alpha = 0.95f),
                                radius = (s.sizeDp * 0.55f).dp.toPx(),
                                center = Offset(headX, headY)
                            )
                        }
                    }
                }

                // Interactive tap bursts for catching wishes
                tapBursts.forEach { burst ->
                    val age = ((cycle - burst.createdAtPhase) + 1f) % 1f
                    val burstProgress = (age / 0.18f).coerceIn(0f, 1f)
                    if (burstProgress < 1f) {
                        val r = 16.dp.toPx() + burstProgress * 64.dp.toPx()
                        val alpha = (1f - burstProgress) * 0.9f
                        drawCircle(
                            color = theme.glowColor.copy(alpha = alpha * 0.45f),
                            radius = r,
                            center = Offset(burst.x, burst.y)
                        )
                        repeat(6) { ray ->
                            val a = ray * (PI / 3.0) + burstProgress * 0.6
                            val endX = burst.x + (cos(a) * r * 1.15f).toFloat()
                            val endY = burst.y + (sin(a) * r * 1.15f).toFloat()
                            drawCircle(
                                color = theme.primaryColor.copy(alpha = alpha),
                                radius = 3.dp.toPx(),
                                center = Offset(endX, endY)
                            )
                        }
                    }
                }
            }

            // Center Celebration Card
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 56.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 440.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xFF0A0F1F).copy(alpha = 0.80f),
                    border = BorderStroke(1.5.dp, theme.primaryColor.copy(alpha = 0.60f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = theme.primaryColor.copy(alpha = 0.20f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OretmMenuIcons.SparkleAi(size = 14.dp, tint = theme.glowColor)
                                Text(
                                    text = theme.badgeTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = theme.glowColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OretmIcons.BrandGlobeLogo(size = 76.dp)

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = theme.headline,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = theme.periodLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = theme.primaryColor,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = theme.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.84f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Interactive mini-game wish counter
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, theme.secondaryColor.copy(alpha = 0.40f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { caughtCount += 1 }
                                .testTag("starfall_catch_wish_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Поймано звёзд и желаний: $caughtCount",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = theme.glowColor
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (caughtCount >= 5) theme.surpriseText
                                    else "Тапайте по небу или по этой карточке (осталось ${5 - caughtCount} до сюрприза!)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.primaryColor,
                                contentColor = Color(0xFF040814)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("starfall_done_button")
                        ) {
                            Text(
                                text = "Вернуться в ORETM Browser",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Close button top-right rendered above scrollable card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .testTag("starfall_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        OretmIcons.Close(size = 20.dp, tint = Color.White)
                    }
                }
            }
        }
    }
}
