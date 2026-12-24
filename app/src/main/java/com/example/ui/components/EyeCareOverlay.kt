package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.icons.OretmIcons
import com.example.ui.theme.LocalOretmColors

/**
 * Lightweight, pointer-transparent warm amber screen tint protecting eyes at night.
 * Consumes zero touch events and adds negligible GPU cost so scrolling stays locked at 60 FPS.
 */
@Composable
fun EyeCareNightFilterOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    alpha: Float = 0.20f
) {
    AnimatedVisibility(
        visible = enabled,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(200)),
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFF8F1F).copy(alpha = alpha.coerceIn(0.08f, 0.36f)))
                .testTag("eye_care_night_filter_overlay")
        )
    }
}

/**
 * Floating 1-click utility pill displayed while reading webpages, providing instant access to
 * Reader Mode and the warm Eye-Care Night Filter without opening menus.
 */
@Composable
fun FloatingReaderAndEyeCarePill(
    visible: Boolean,
    eyeCareEnabled: Boolean,
    onOpenReaderMode: () -> Unit,
    onToggleEyeCare: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)) + slideInHorizontally(tween(220)) { it / 2 },
        exit = fadeOut(tween(160)) + slideOutHorizontally(tween(180)) { it / 2 },
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = ext.bgCard.copy(alpha = 0.92f),
            border = BorderStroke(
                width = 1.dp,
                color = if (eyeCareEnabled) Color(0xFFF59E0B).copy(alpha = 0.72f) else ext.glassBorder
            ),
            shadowElevation = 6.dp,
            modifier = Modifier.testTag("floating_reader_eyecare_pill")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenReaderMode)
                        .padding(horizontal = 12.dp)
                        .testTag("floating_pill_reader_btn")
                ) {
                    OretmIcons.ReaderMode(size = 17.dp, tint = ext.accent)
                    Text(
                        text = "Чтение",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = ext.textPrimary,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .padding(vertical = 12.dp)
                        .background(ext.border.copy(alpha = 0.6f))
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            if (eyeCareEnabled) Color(0xFFF59E0B).copy(alpha = 0.20f) else Color.Transparent
                        )
                        .clickable(onClick = onToggleEyeCare)
                        .padding(horizontal = 12.dp)
                        .testTag("floating_pill_eyecare_btn")
                ) {
                    OretmIcons.DarkMoon(
                        size = 16.dp,
                        tint = if (eyeCareEnabled) Color(0xFFF59E0B) else ext.textSecondary
                    )
                    Text(
                        text = if (eyeCareEnabled) "Защита ВКЛ" else "Ночной",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (eyeCareEnabled) Color(0xFFF59E0B) else ext.textPrimary,
                        maxLines = 1
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 10.dp)
                        .testTag("floating_pill_close_btn")
                ) {
                    OretmIcons.Close(size = 14.dp, tint = ext.textSecondary)
                }
            }
        }
    }
}
