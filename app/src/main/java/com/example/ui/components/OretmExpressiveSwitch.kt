package com.example.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Tactile Android 16 Material 3 Expressive / iOS inspired toggle switch.
 * Uses bouncy overshoot spring physics (matching cubic-bezier(0.34, 1.56, 0.64, 1)),
 * soft active glow, animated checkmark/cross icon inside the thumb, and crisp haptic feedback.
 */
@Composable
fun OretmExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hapticsEnabled: Boolean = true,
    activeColor: Color = MaterialTheme.colorScheme.primary
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val expressiveSpring = spring<Float>(
        dampingRatio = 0.60f,
        stiffness = Spring.StiffnessMediumLow
    )
    val dpExpressiveSpring = spring<androidx.compose.ui.unit.Dp>(
        dampingRatio = 0.60f,
        stiffness = Spring.StiffnessMediumLow
    )

    val trackColor by animateColorAsState(
        targetValue = if (checked) activeColor else MaterialTheme.colorScheme.surfaceContainerHighest,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "switch_track_color"
    )
    val trackBorderColor by animateColorAsState(
        targetValue = if (checked) {
            activeColor.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.48f)
        },
        animationSpec = tween(durationMillis = 200),
        label = "switch_track_border"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (checked && enabled) 0.30f else 0f,
        animationSpec = tween(durationMillis = 260),
        label = "switch_glow_alpha"
    )

    val thumbWidth by animateDpAsState(
        targetValue = when {
            isPressed -> 29.dp
            checked -> 24.dp
            else -> 22.dp
        },
        animationSpec = dpExpressiveSpring,
        label = "switch_thumb_width"
    )
    val thumbHeight by animateDpAsState(
        targetValue = if (isPressed) 25.dp else 24.dp,
        animationSpec = dpExpressiveSpring,
        label = "switch_thumb_height"
    )
    val thumbOffsetX by animateDpAsState(
        targetValue = if (checked) (54.dp - thumbWidth - 4.dp) else 4.dp,
        animationSpec = dpExpressiveSpring,
        label = "switch_thumb_offset"
    )
    val iconProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = expressiveSpring,
        label = "switch_icon_progress"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = expressiveSpring,
        label = "switch_press_scale"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.92f),
        animationSpec = tween(durationMillis = 180),
        label = "switch_thumb_color"
    )
    val iconColor by animateColorAsState(
        targetValue = if (checked) activeColor else MaterialTheme.colorScheme.surfaceContainerLowest,
        animationSpec = tween(durationMillis = 180),
        label = "switch_icon_color"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .alpha(if (enabled) 1f else 0.45f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Switch
            ) {
                if (hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    performTinyToggleBuzz(context)
                }
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient glow aura behind active switch
        if (glowAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .width(58.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(activeColor.copy(alpha = glowAlpha * 0.55f))
            )
        }

        // Track
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(trackColor)
                .border(
                    width = 1.25.dp,
                    color = trackBorderColor,
                    shape = RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            // Sliding thumb pill with subtle elevation shadow
            Box(
                modifier = Modifier
                    .offset(x = thumbOffsetX)
                    .width(thumbWidth)
                    .height(thumbHeight)
                    .shadow(
                        elevation = if (checked) 3.dp else 1.dp,
                        shape = CircleShape,
                        clip = false
                    )
                    .clip(CircleShape)
                    .background(thumbColor),
                contentAlignment = Alignment.Center
            ) {
                // Animated check / cross symbol drawn crisply on Canvas
                Canvas(modifier = Modifier.size(12.dp)) {
                    val w = size.width
                    val h = size.height
                    val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    val checkAlpha = iconProgress.coerceIn(0f, 1f)
                    val crossAlpha = (1f - iconProgress).coerceIn(0f, 1f)

                    if (checkAlpha > 0.05f) {
                        val c = iconColor.copy(alpha = checkAlpha)
                        drawLine(
                            color = c,
                            start = Offset(w * 0.18f, h * 0.52f),
                            end = Offset(w * 0.42f, h * 0.76f),
                            strokeWidth = stroke.width,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = c,
                            start = Offset(w * 0.42f, h * 0.76f),
                            end = Offset(w * 0.84f, h * 0.24f),
                            strokeWidth = stroke.width,
                            cap = StrokeCap.Round
                        )
                    }
                    if (crossAlpha > 0.05f) {
                        val c = iconColor.copy(alpha = crossAlpha)
                        drawLine(
                            color = c,
                            start = Offset(w * 0.28f, h * 0.28f),
                            end = Offset(w * 0.72f, h * 0.72f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = c,
                            start = Offset(w * 0.72f, h * 0.28f),
                            end = Offset(w * 0.28f, h * 0.72f),
                            strokeWidth = 1.6.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}

private fun performTinyToggleBuzz(context: Context) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(10L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(10L)
            }
        }
    }
}

/**
 * Springy press-scale micro-interaction (like CSS active:scale-95 with overshoot recovery).
 */
fun Modifier.oretmBouncePress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.95f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.58f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "oretm_bounce_press"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Staggered cascade entrance animation for cards, tool tiles, and news items.
 */
@Composable
fun CascadeAppear(
    index: Int,
    modifier: Modifier = Modifier,
    delayStepMs: Int = 34,
    maxDelayMs: Int = 260,
    content: @Composable () -> Unit
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val waitMs = (index * delayStepMs).coerceAtMost(maxDelayMs)
        if (waitMs > 0) delay(waitMs.toLong())
        shown = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "cascade_alpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (shown) 0f else 18f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "cascade_offset_y"
    )
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            this.translationY = offsetY * density
        }
    ) {
        content()
    }
}
