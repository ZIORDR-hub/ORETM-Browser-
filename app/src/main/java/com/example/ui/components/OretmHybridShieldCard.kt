package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

/**
 * Interactive ORETM Hybrid Shield card blending:
 * - Brave: live privacy telemetry (trackers blocked, MB saved, time saved)
 * - Firefox: 1-tap "Только HTTPS" toggle + 1-click browsing data cleanup
 * - Chrome: crisp Material 3 grouped card hierarchy
 * - Xiaomi: compact, clean footprint on the start page
 */
@Composable
fun OretmHybridShieldCard(
    totalBlocked: Long,
    httpsOnlyEnabled: Boolean,
    shieldActive: Boolean,
    hasBackdrop: Boolean,
    onToggleHttpsOnly: (Boolean) -> Unit,
    onClearDataOneTap: () -> Unit,
    onOpenShieldSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val savedMb = totalBlocked * 0.14
    val savedLabel = if (savedMb >= 1.0) {
        String.format(Locale.US, "%.1f МБ", savedMb)
    } else {
        "${(totalBlocked * 140)} КБ"
    }
    val timeSavedSec = totalBlocked * 0.08
    val timeLabel = if (timeSavedSec >= 60.0) {
        String.format(Locale.US, "%.1f мин", timeSavedSec / 60.0)
    } else {
        String.format(Locale.US, "%.1f сек", timeSavedSec)
    }

    val containerBg = if (hasBackdrop) Color(0xFF0D1320).copy(alpha = 0.52f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
    val borderColor = if (shieldActive) Color(0xFF38BDF8).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.18f)
    val titleColor = if (hasBackdrop) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (hasBackdrop) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant

    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + slideInVertically { it / 6 },
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = LocalDesktopMaxWidth.current)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onOpenShieldSettings)
                .testTag("oretm_hybrid_shield_card"),
            shape = RoundedCornerShape(22.dp),
            color = containerBg,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header Row: ORETM Shield Emblem + Live Status + ZIORDR Studio Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ShieldVectorBadge(active = shieldActive)
                        Column {
                            Text(
                                text = "ORETM Shield",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.2).sp
                                ),
                                color = titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (shieldActive) "Защита от трекеров активна" else "Базовый режим защиты",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (shieldActive) Color(0xFF34D399) else mutedColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Firefox-inspired 1-tap HTTPS toggle pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (httpsOnlyEnabled) Color(0xFF10B981).copy(alpha = 0.20f) else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            0.8.dp,
                            if (httpsOnlyEnabled) Color(0xFF10B981).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleHttpsOnly(!httpsOnlyEnabled) }
                            .testTag("shield_https_only_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (httpsOnlyEnabled) Color(0xFF34D399) else Color(0xFF64748B))
                            )
                            Text(
                                text = "HTTPS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (httpsOnlyEnabled) Color(0xFF6EE7B7) else mutedColor,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Telemetry row (Brave-style) + 1-click cleanup (Firefox-style)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShieldMetricChip(
                        value = totalBlocked.toString(),
                        label = "Трекеров",
                        accent = Color(0xFFFB7185),
                        hasBackdrop = hasBackdrop,
                        modifier = Modifier.weight(1f)
                    )
                    ShieldMetricChip(
                        value = savedLabel,
                        label = "Экономия",
                        accent = Color(0xFF38BDF8),
                        hasBackdrop = hasBackdrop,
                        modifier = Modifier.weight(1f)
                    )
                    ShieldMetricChip(
                        value = timeLabel,
                        label = "Быстрее",
                        accent = Color(0xFF34D399),
                        hasBackdrop = hasBackdrop,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF6366F1).copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, Color(0xFF818CF8).copy(alpha = 0.45f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onClearDataOneTap)
                            .testTag("shield_clear_data_button")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BroomMiniIcon(color = Color(0xFFA5B4FC))
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = "Сброс",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFC7D2FE),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShieldMetricChip(
    value: String,
    label: String,
    accent: Color,
    hasBackdrop: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (hasBackdrop) Color.White.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(0.6.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                ),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = if (hasBackdrop) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShieldVectorBadge(active: Boolean) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    if (active) listOf(Color(0xFFFB923C), Color(0xFFE11D48), Color(0xFF6366F1))
                    else listOf(Color(0xFF475569), Color(0xFF334155))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.88f, h * 0.24f)
                lineTo(w * 0.88f, h * 0.54f)
                cubicTo(w * 0.88f, h * 0.76f, w * 0.68f, h * 0.89f, w * 0.50f, h * 0.95f)
                cubicTo(w * 0.32f, h * 0.89f, w * 0.12f, h * 0.76f, w * 0.12f, h * 0.54f)
                lineTo(w * 0.12f, h * 0.24f)
                close()
            }
            drawPath(shield, Color.White.copy(alpha = 0.22f))
            drawPath(shield, Color.White, style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round))
            // Check / bolt inside shield
            drawLine(
                Color.White,
                Offset(w * 0.34f, h * 0.52f),
                Offset(w * 0.46f, h * 0.64f),
                strokeWidth = 1.7.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                Color.White,
                Offset(w * 0.46f, h * 0.64f),
                Offset(w * 0.68f, h * 0.38f),
                strokeWidth = 1.7.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun BroomMiniIcon(color: Color) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val w = size.width
        val h = size.height
        val st = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(color, Offset(w * 0.72f, h * 0.14f), Offset(w * 0.44f, h * 0.52f), st.width, StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.28f, h * 0.48f)
            lineTo(w * 0.60f, h * 0.66f)
            lineTo(w * 0.44f, h * 0.88f)
            lineTo(w * 0.12f, h * 0.72f)
            close()
        }
        drawPath(head, color.copy(alpha = 0.30f))
        drawPath(head, color, style = st)
    }
}
