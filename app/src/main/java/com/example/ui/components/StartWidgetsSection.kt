package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BrowserSettings
import com.example.data.model.CallNoteStatus
import com.example.data.model.CurrencyRatesInfo
import com.example.data.model.LocalAppStrings
import com.example.data.model.MediaPlayerState
import com.example.data.model.ProfileAccessory
import com.example.data.model.SecurityScanState
import com.example.data.model.SystemMonitorInfo
import com.example.data.model.SystemWidgetType
import com.example.data.model.VpnState
import com.example.data.model.WeatherInfo
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SnowflakeParticle(
    val xFraction: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val swayPhase: Float,
    val alpha: Float
)

@Composable
fun SnowfallBackdrop(
    enabled: Boolean,
    animated: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val particles = remember {
        List(36) { idx ->
            val seed = (idx * 73 + 19) % 100
            SnowflakeParticle(
                xFraction = ((idx * 37 + 11) % 97) / 100f + 0.015f,
                yOffset = ((idx * 53) % 100) / 100f,
                radiusDp = 1.6f + (seed % 4) * 0.7f,
                speedFactor = 0.045f + (seed % 5) * 0.012f,
                swayPhase = idx * 0.7f,
                alpha = 0.35f + (seed % 5) * 0.11f
            )
        }
    }

    val snowTimeState = if (animated) {
        val transition = rememberInfiniteTransition(label = "snowfall_transition")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 20f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 20_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "snowfall_time"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.width <= 1f || size.height <= 1f) return@Canvas
        val t = snowTimeState.value
        particles.forEach { p ->
            val progressY = (p.yOffset + t * p.speedFactor) % 1f
            val swayPx = sin((t * 1.4f + p.swayPhase).toDouble()).toFloat() * 12.dp.toPx()
            val x = (p.xFraction * size.width + swayPx).coerceIn(0f, size.width)
            val y = progressY * size.height
            drawCircle(
                color = Color.White.copy(alpha = p.alpha),
                radius = p.radiusDp.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun NewYearGarlandWrapper(
    enabled: Boolean,
    animated: Boolean,
    cornerRadiusDp: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier) { content() }
        return
    }

    val pulseState = if (animated) {
        val transition = rememberInfiniteTransition(label = "garland_pulse")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 2f * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "garland_angle"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val bulbColors = remember {
        listOf(
            Color(0xFFEF4444),
            Color(0xFFF59E0B),
            Color(0xFF22C55E),
            Color(0xFF38BDF8),
            Color(0xFFEC4899)
        )
    }

    Box(modifier = modifier) {
        content()
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = 2.dp, vertical = 1.dp)
        ) {
            if (size.width <= 10f || size.height <= 10f) return@Canvas
            val pulsePhase = pulseState.value
            val radiusPx = cornerRadiusDp.dp.toPx()
            drawRoundRect(
                color = Color(0xFF7DD3FC).copy(alpha = 0.35f),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = 1.4.dp.toPx())
            )
            val bulbCount = 12
            val step = (size.width - 28.dp.toPx()) / (bulbCount - 1).coerceAtLeast(1)
            for (i in 0 until bulbCount) {
                val cx = 14.dp.toPx() + i * step
                val color = bulbColors[i % bulbColors.size]
                val glow = if (animated) {
                    0.45f + 0.55f * ((sin((pulsePhase + i * 0.8f).toDouble()).toFloat() + 1f) * 0.5f)
                } else 0.75f
                drawCircle(
                    color = color.copy(alpha = 0.28f * glow),
                    radius = 6.dp.toPx(),
                    center = Offset(cx, 2.dp.toPx())
                )
                drawCircle(
                    color = color.copy(alpha = 0.92f * glow),
                    radius = 2.5.dp.toPx(),
                    center = Offset(cx, 2.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun FloatingLightsBackdrop(
    enabled: Boolean,
    animated: Boolean,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val particles = remember {
        List(22) { idx ->
            val seed = (idx * 61 + 17) % 100
            SnowflakeParticle(
                xFraction = ((idx * 41 + 13) % 95) / 100f + 0.02f,
                yOffset = ((idx * 47 + 7) % 94) / 100f,
                radiusDp = 4.5f + (seed % 5) * 2.2f,
                speedFactor = 0.025f + (seed % 4) * 0.01f,
                swayPhase = idx * 0.9f,
                alpha = 0.14f + (seed % 4) * 0.06f
            )
        }
    }

    val phaseState = if (animated) {
        val transition = rememberInfiniteTransition(label = "lights_transition")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 2f * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "lights_phase"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.width <= 1f || size.height <= 1f) return@Canvas
        val t = phaseState.value
        particles.forEachIndexed { idx, p ->
            val cx = (p.xFraction * size.width + sin((t + p.swayPhase).toDouble()).toFloat() * 18.dp.toPx())
                .coerceIn(0f, size.width)
            val cy = (p.yOffset * size.height + cos((t * 0.8f + p.swayPhase).toDouble()).toFloat() * 20.dp.toPx())
                .coerceIn(0f, size.height)
            val pulse = if (animated) 0.65f + 0.35f * sin((t * 1.3f + idx).toDouble()).toFloat() else 0.85f
            val orbColor = if (idx % 2 == 0) primaryColor else secondaryColor
            val radPx = p.radiusDp.dp.toPx()
            drawCircle(
                color = orbColor.copy(alpha = p.alpha * pulse),
                radius = radPx * 1.8f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color.White.copy(alpha = p.alpha * 1.15f * pulse),
                radius = radPx * 0.45f,
                center = Offset(cx, cy)
            )
        }
    }
}

@Composable
fun NeonSearchBorderWrapper(
    enabled: Boolean,
    animated: Boolean,
    cornerRadiusDp: Float,
    primaryColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (!enabled) {
        Box(modifier = modifier) { content() }
        return
    }
    val glowState = if (animated) {
        val transition = rememberInfiniteTransition(label = "neon_search_transition")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 2f * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "neon_search_phase"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Box(modifier = modifier) {
        content()
        Canvas(modifier = Modifier.matchParentSize()) {
            if (size.width <= 10f || size.height <= 10f) return@Canvas
            val phase = glowState.value
            val shift = (sin(phase.toDouble()).toFloat() + 1f) * 0.5f
            val radiusPx = cornerRadiusDp.dp.toPx()
            val brush = Brush.linearGradient(
                colors = listOf(primaryColor, secondaryColor, primaryColor),
                start = Offset(size.width * shift * 0.4f, 0f),
                end = Offset(size.width * (0.6f + shift * 0.4f), size.height)
            )
            drawRoundRect(
                brush = brush,
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = 4.dp.toPx()),
                alpha = 0.25f
            )
            drawRoundRect(
                brush = brush,
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = 1.6.dp.toPx()),
                alpha = 0.90f
            )
        }
    }
}

@Composable
fun HeaderAccessoryWrapper(
    accessory: ProfileAccessory,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .padding(top = if (accessory == ProfileAccessory.GOLD_CROWN) 14.dp else 0.dp)
            .testTag("header_accessory_${accessory.name}"),
        contentAlignment = Alignment.Center
    ) {
        when (accessory) {
            ProfileAccessory.NONE -> content()

            ProfileAccessory.NEON_RING -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(106.dp)) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFF00F0FF),
                                    Color(0xFFFF2A85),
                                    Color(0xFF8B5CF6),
                                    Color(0xFF00F0FF)
                                )
                            ),
                            style = Stroke(width = 2.6.dp.toPx())
                        )
                    }
                    content()
                }
            }

            ProfileAccessory.GOLD_CROWN -> {
                Box(contentAlignment = Alignment.Center) {
                    content()
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 0.dp)
                    ) {
                        OretmMenuIcons.CrownAccessory(size = 28.dp, tint = Color(0xFFFBBF24))
                    }
                }
            }

            ProfileAccessory.VERIFIED_BADGE -> {
                Box(contentAlignment = Alignment.Center) {
                    content()
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            OretmMenuIcons.BadgeVerified(size = 22.dp, tint = Color(0xFF38BDF8))
                        }
                    }
                }
            }

            ProfileAccessory.STAR_AURA -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(112.dp)) {
                        val positions = listOf(
                            Offset(size.width * 0.14f, size.height * 0.22f),
                            Offset(size.width * 0.86f, size.height * 0.20f),
                            Offset(size.width * 0.12f, size.height * 0.78f),
                            Offset(size.width * 0.88f, size.height * 0.76f)
                        )
                        positions.forEachIndexed { i, c ->
                            val r = if (i % 2 == 0) 6.dp.toPx() else 4.5.dp.toPx()
                            val path = Path().apply {
                                moveTo(c.x, c.y - r)
                                lineTo(c.x + r * 0.3f, c.y - r * 0.3f)
                                lineTo(c.x + r, c.y)
                                lineTo(c.x + r * 0.3f, c.y + r * 0.3f)
                                lineTo(c.x, c.y + r)
                                lineTo(c.x - r * 0.3f, c.y + r * 0.3f)
                                lineTo(c.x - r, c.y)
                                lineTo(c.x - r * 0.3f, c.y - r * 0.3f)
                                close()
                            }
                            drawPath(path, color = Color(0xFFC084FC))
                        }
                    }
                    content()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StartWidgetsSection(
    settings: BrowserSettings,
    weatherInfo: WeatherInfo,
    currencyRatesInfo: CurrencyRatesInfo,
    mediaPlayerState: MediaPlayerState = MediaPlayerState(),
    systemMonitorInfo: SystemMonitorInfo = SystemMonitorInfo(),
    vpnState: VpnState = VpnState(),
    securityScanState: SecurityScanState = SecurityScanState(),
    cacheBytes: Long = 0L,
    cardColor: Color,
    cardBorder: BorderStroke,
    formattedDate: String,
    onRefreshWeather: () -> Unit,
    onRefreshCurrency: () -> Unit,
    onToggleMediaPlay: () -> Unit = {},
    onNextMediaTrack: () -> Unit = {},
    onRefreshSystemMonitor: () -> Unit = {},
    onSaveQuickNote: (String) -> Unit,
    onOpenShieldSettings: () -> Unit,
    onOpenVpn: () -> Unit = {},
    onOpenScanner: () -> Unit = {},
    onOpenFileExplorer: () -> Unit = {},
    onAddTask: (String) -> Unit = {},
    onToggleTask: (String) -> Unit = {},
    onDeleteTask: (String) -> Unit = {},
    onAddCalendarEvent: (String, String, String) -> Unit = { _, _, _ -> },
    onDeleteCalendarEvent: (String) -> Unit = {},
    onAddCallNote: (String, String, String, CallNoteStatus) -> Unit = { _, _, _, _ -> },
    onDeleteCallNote: (String) -> Unit = {},
    onOpenUrl: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalOretmColors.current
    val clipboard = LocalClipboardManager.current
    var showNoteDialog by remember { mutableStateOf(false) }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabLabels = remember { listOf("Инструменты", "Система", "Защита и VPN") }

    val enabledSlots = remember(settings.widgetSlotsJson, settings.showWeatherWidget) {
        settings.resolvedWidgetSlots().filter { it.enabled }
    }

    val filteredSlots = remember(enabledSlots, selectedTab) {
        when (selectedTab) {
            0 -> enabledSlots.filter { slot ->
                !slot.isSystem || slot.systemType in setOf(
                    SystemWidgetType.WEATHER,
                    SystemWidgetType.CURRENCY,
                    SystemWidgetType.QUICK_NOTES,
                    SystemWidgetType.TASK_TRACKER,
                    SystemWidgetType.CALCULATOR,
                    SystemWidgetType.TIMER,
                    SystemWidgetType.CALENDAR,
                    SystemWidgetType.CALL_NOTES
                )
            }
            1 -> enabledSlots.filter { slot ->
                slot.isSystem && slot.systemType in setOf(
                    SystemWidgetType.CLOCK_CALENDAR,
                    SystemWidgetType.MEDIA_PLAYER,
                    SystemWidgetType.SYSTEM_MONITOR,
                    SystemWidgetType.STORAGE_FILES
                )
            }
            else -> enabledSlots.filter { slot ->
                slot.isSystem && slot.systemType in setOf(
                    SystemWidgetType.VPN_STATUS,
                    SystemWidgetType.SECURITY_SCANNER,
                    SystemWidgetType.SHIELD_STATS,
                    SystemWidgetType.ORETM_AI
                )
            }
        }
    }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    Column(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sleek 3-Tab Segmented Pill Switcher
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = cardColor,
            border = cardBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabLabels.forEachIndexed { idx, label ->
                    val isSelected = selectedTab == idx
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedTab = idx }
                            .testTag("widgets_tab_$idx")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = selectedTab to filteredSlots,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "widgets_tab_carousel"
        ) { (tabIdx, slotsToShow) ->
            if (slotsToShow.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = cardColor,
                    border = cardBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "В этой вкладке пока нет активных виджетов. Включите их в настройках виджетов.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
                    )
                }
            } else {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("widgets_carousel_tab_$tabIdx"),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 6.dp)
                ) {
                    items(slotsToShow, key = { it.key }) { slot ->
                        Box(modifier = Modifier.width(296.dp)) {
                            when {
                                slot.isSystem && slot.systemType == SystemWidgetType.WEATHER -> {
                                    Surface(
                                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onRefreshWeather)
                            .testTag("freiberg_weather_widget"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        tonalElevation = 2.dp,
                        border = cardBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                OretmIcons.WeatherVector(weatherCode = weatherInfo.weatherCode, size = 36.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${weatherInfo.city} • $formattedDate",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = weatherInfo.conditionLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = weatherInfo.temperatureC?.let { "$it${weatherInfo.unitSymbol}" }
                                        ?: "--${weatherInfo.unitSymbol}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (weatherInfo.minTempC != null && weatherInfo.maxTempC != null) {
                                    Text(
                                        text = "${weatherInfo.minTempC}° / ${weatherInfo.maxTempC}°",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                slot.isSystem && slot.systemType == SystemWidgetType.CURRENCY -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onRefreshCurrency)
                            .testTag("widget_currency_card"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981).copy(alpha = 0.20f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OretmMenuIcons.CurrencyIcon(size = 16.dp, tint = Color(0xFF10B981))
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(strings.currencyTitle, style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = currencyRatesInfo.statusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            val targetCodes = remember(settings.region) {
                                linkedSetOf("USD", "RUB", "KZT", "TRY", "CNY", settings.region.currencyCode)
                                    .filter { it != "EUR" }
                                    .take(5)
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                targetCodes.forEach { code ->
                                    val rate = currencyRatesInfo.rates[code]
                                    val formatted = if (rate == null) "--" else if (rate >= 100) {
                                        String.format(Locale.US, "%.0f", rate)
                                    } else {
                                        String.format(Locale.US, "%.2f", rate)
                                    }
                                    val isLocal = code == settings.region.currencyCode
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isLocal) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ) {
                                        Text(
                                            text = "$code $formatted",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isLocal) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isLocal) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                slot.isSystem && slot.systemType == SystemWidgetType.CLOCK_CALENDAR -> {
                    val timeText = remember(nowMillis, settings.region) {
                        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
                        fmt.timeZone = TimeZone.getTimeZone(settings.region.timezone)
                        fmt.format(Date(nowMillis))
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widget_clock_card"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF6366F1).copy(alpha = 0.20f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OretmMenuIcons.ClockCalendarIcon(size = 18.dp, tint = Color(0xFF818CF8))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(strings.clockTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "${settings.region.cityName} • $formattedDate",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                slot.isSystem && slot.systemType == SystemWidgetType.QUICK_NOTES -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { showNoteDialog = true }
                            .testTag("widget_quick_notes_card"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                OretmMenuIcons.NotesIcon(size = 18.dp, tint = Color(0xFFF59E0B))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.quickNotesTitle, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = settings.quickNoteText.ifBlank { "Нажмите, чтобы записать быструю заметку..." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                slot.isSystem && slot.systemType == SystemWidgetType.SHIELD_STATS -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onOpenShieldSettings)
                            .testTag("widget_shield_card"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ext.shieldGreen.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OretmIcons.Shield(size = 18.dp, tint = ext.shieldGreen, useGradient = false)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(strings.shieldTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Уровень: ${settings.shieldLevel.displayName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${settings.totalBlockedEver}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = ext.shieldGreen
                            )
                        }
                    }
                }

                slot.isSystem && slot.systemType == SystemWidgetType.ORETM_AI -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widget_ai_card"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF8B5CF6).copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OretmMenuIcons.SparkleAi(size = 16.dp, tint = Color(0xFFA78BFA))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(strings.aiLaunchTitle, style = MaterialTheme.typography.titleSmall)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "Perplexity AI" to "https://www.perplexity.ai",
                                    "Gemini" to "https://gemini.google.com",
                                    "Переводчик" to "https://translate.google.com"
                                ).forEach { (label, url) ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onOpenUrl(url) }
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                slot.isSystem && slot.systemType == SystemWidgetType.MEDIA_PLAYER -> {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("widget_media_player_card"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEC4899).copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    OretmMenuIcons.MusicNote(size = 18.dp, tint = Color(0xFFF472B6))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mediaPlayerState.trackTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${mediaPlayerState.artistName} • " +
                                            if (mediaPlayerState.isPlaying) "Играет" else "Пауза",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onToggleMediaPlay,
                                    modifier = Modifier.testTag("widget_media_play_button")
                                ) {
                                    if (mediaPlayerState.isPlaying) {
                                        OretmMenuIcons.PauseIcon(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                                    } else {
                                        OretmMenuIcons.PlayIcon(size = 20.dp, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                IconButton(
                                    onClick = onNextMediaTrack,
                                    modifier = Modifier.testTag("widget_media_next_button")
                                ) {
                                    OretmMenuIcons.SkipNextIcon(size = 20.dp, tint = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            LinearProgressIndicator(
                                progress = { mediaPlayerState.progressFraction.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFFEC4899),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                slot.isSystem && slot.systemType == SystemWidgetType.SYSTEM_MONITOR -> {
                    val ramFraction = if (systemMonitorInfo.totalRamMb > 0) {
                        (systemMonitorInfo.usedRamMb.toFloat() / systemMonitorInfo.totalRamMb).coerceIn(0.05f, 1f)
                    } else 0.5f
                    val batteryFraction = (systemMonitorInfo.batteryPercent / 100f).coerceIn(0.02f, 1f)
                    val batteryColor = if (systemMonitorInfo.batteryPercent <= 20) Color(0xFFEF4444) else Color(0xFF14B8A6)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onRefreshSystemMonitor)
                            .testTag("widget_system_monitor_card"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF14B8A6).copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OretmMenuIcons.CpuMemory(size = 16.dp, tint = Color(0xFF2DD4BF))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Заряд и память", style = MaterialTheme.typography.titleSmall)
                                }
                                Text(
                                    text = if (systemMonitorInfo.isCharging) {
                                        "Зарядка • ${systemMonitorInfo.batteryPercent}%"
                                    } else {
                                        "Батарея ${systemMonitorInfo.batteryPercent}%"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = batteryColor
                                )
                            }

                            LinearProgressIndicator(
                                progress = { batteryFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = batteryColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ОЗУ занято",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${systemMonitorInfo.usedRamMb} / ${systemMonitorInfo.totalRamMb} МБ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ramFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }

                slot.isSystem && slot.systemType == SystemWidgetType.VPN_STATUS -> {
                    VpnStatusWidgetCard(
                        settings = settings,
                        vpnState = vpnState,
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        onOpenVpn = onOpenVpn
                    )
                }

                slot.isSystem && slot.systemType == SystemWidgetType.SECURITY_SCANNER -> {
                    SecurityQuickScannerWidgetCard(
                        settings = settings,
                        scanState = securityScanState,
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        onOpenScanner = onOpenScanner
                    )
                }

                slot.isSystem && slot.systemType == SystemWidgetType.STORAGE_FILES -> {
                    StorageFilesWidgetCard(
                        cacheBytes = cacheBytes,
                        recentFilesCount = settings.resolvedRecentFiles().size,
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        onOpenExplorer = onOpenFileExplorer
                    )
                }

                slot.isSystem && slot.systemType == SystemWidgetType.TASK_TRACKER -> {
                    TaskTrackerWidgetCard(
                        tasks = settings.resolvedTasks(),
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        onAddTask = onAddTask,
                        onToggleTask = onToggleTask,
                        onDeleteTask = onDeleteTask
                    )
                }

                slot.isSystem && slot.systemType == SystemWidgetType.CALCULATOR -> {
                    CalculatorWidgetCard(
                        cardColor = cardColor,
                        cardBorder = cardBorder
                    )
                }

                slot.isSystem && slot.systemType == SystemWidgetType.TIMER -> {
                    TimerWidgetCard(
                        cardColor = cardColor,
                        cardBorder = cardBorder
                    )
                }

                slot.isSystem && slot.systemType == SystemWidgetType.CALENDAR -> {
                    CalendarWidgetCard(
                        events = settings.resolvedCalendarEvents(),
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        onAddEvent = onAddCalendarEvent,
                        onDeleteEvent = onDeleteCalendarEvent
                    )
                }

                slot.isSystem && slot.systemType == SystemWidgetType.CALL_NOTES -> {
                    CallNotesWidgetCard(
                        notes = settings.resolvedCallNotes(),
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        onAddCallNote = onAddCallNote,
                        onDeleteCallNote = onDeleteCallNote
                    )
                }

                !slot.isSystem && slot.customWidget != null -> {
                    val cw = slot.customWidget
                    val accent = Color(cw.accentColorHex)
                    val looksLikeUrl = cw.contentOrUrl.contains(".") && !cw.contentOrUrl.contains(" ")
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                if (looksLikeUrl) {
                                    onOpenUrl(cw.contentOrUrl)
                                } else {
                                    clipboard.setText(AnnotatedString(cw.contentOrUrl))
                                    onShowMessage("Текст виджета скопирован")
                                }
                            }
                            .testTag("custom_widget_card_${cw.id}"),
                        shape = RoundedCornerShape(24.dp),
                        color = cardColor,
                        border = cardBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                OretmMenuIcons.SparkleAi(size = 18.dp, tint = accent)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cw.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = cw.contentOrUrl,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (looksLikeUrl) {
                                OretmIcons.ArrowForward(size = 16.dp, tint = accent)
                            }
                        }
                    }
                }
            }
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        var noteDraft by remember(settings.quickNoteText) { mutableStateOf(settings.quickNoteText) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text(strings.quickNotesTitle) },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("Текст заметки") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveQuickNote(noteDraft)
                        showNoteDialog = false
                    }
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Отмена") }
            }
        )
    }
}
