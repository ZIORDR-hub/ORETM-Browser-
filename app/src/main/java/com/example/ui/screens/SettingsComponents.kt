package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.icons.OretmIcons
import com.example.ui.components.oretmBouncePress
import com.example.ui.theme.LocalOretmColors

/**
 * Returns Android 15/16 Chrome Material 3 Expressive segmented card corner shapes.
 * Outer corners: 22.dp, inner stacked corners: 6.dp.
 */
fun segmentedCardShape(index: Int, totalCount: Int): Shape {
    if (totalCount <= 1) return RoundedCornerShape(22.dp)
    return when (index) {
        0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
        totalCount - 1 -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
        else -> RoundedCornerShape(6.dp)
    }
}

@Composable
fun ChromeSubPageTopBar(
    title: String,
    onBack: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_sub_back")
            ) {
                OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingAction != null) {
            trailingAction()
        }
    }
}

@Composable
fun ChromeGroupHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 6.dp)
    )
}

@Composable
fun ChromeSegmentedItem(
    title: String,
    subtitle: String? = null,
    index: Int,
    totalCount: Int,
    onClick: (() -> Unit)? = null,
    testTag: String = "",
    trailing: (@Composable () -> Unit)? = null,
    icon: @Composable () -> Unit
) {
    val ext = LocalOretmColors.current
    val shape = segmentedCardShape(index, totalCount)

    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(0.75.dp, ext.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.width(28.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(10.dp))
                trailing()
            }
        }
    }
}

@Composable
fun ChromeSegmentedSwitchItem(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    index: Int,
    totalCount: Int,
    testTag: String = "",
    warningText: String? = null,
    icon: @Composable () -> Unit
) {
    val ext = LocalOretmColors.current
    val shape = segmentedCardShape(index, totalCount)

    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .clip(shape)
            .clickable { onCheckedChange(!checked) }
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(0.75.dp, ext.glassBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.width(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                com.example.ui.components.OretmExpressiveSwitch(
                    checked = checked,
                    onCheckedChange = onCheckedChange
                )
            }
            if (!warningText.isNullOrBlank()) {
                Text(
                    text = warningText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFF59E0B),
                    modifier = Modifier.padding(start = 42.dp, top = 2.dp, bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsCircleIconBadge(
    badgeColor: Color,
    icon: @Composable () -> Unit
) {
    com.example.ui.icons.OretmStyledIconTile(
        brandColor = badgeColor,
        baseSize = 38.dp
    ) { _, _ ->
        icon()
    }
}

@Composable
fun DarkSettingsGroupCard(
    modifier: Modifier = Modifier,
    containerColor: Color = com.example.ui.theme.LocalOretmColors.current.bgCard.let { card ->
        card.copy(alpha = if (com.example.ui.theme.LocalOretmColors.current.isDark) 0.92f else 0.97f)
    },
    borderColor: Color = com.example.ui.theme.LocalOretmColors.current.glassBorder,
    content: @Composable () -> Unit
) {
    val ext = com.example.ui.theme.LocalOretmColors.current
    Surface(
        modifier = modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape((ext.cardCornerRadiusDp + 2).dp),
        color = containerColor,
        tonalElevation = if (ext.isDark) 2.dp else 1.dp,
        border = BorderStroke(0.95.dp, borderColor.copy(alpha = if (ext.isDark) 0.75f else 0.90f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
fun DarkSettingsRow(
    title: String,
    badgeColor: Color,
    badgeIcon: @Composable () -> Unit,
    subtitle: String? = null,
    valueText: String? = null,
    valueColor: Color = com.example.ui.theme.LocalOretmColors.current.accent,
    showDivider: Boolean = true,
    testTag: String = "",
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val ext = com.example.ui.theme.LocalOretmColors.current
    val vPad = (12f * ext.densityScale).coerceIn(8f, 16f).dp
    val hPad = (16f * ext.densityScale).coerceIn(12f, 20f).dp
    val interactionSource = androidx.compose.runtime.remember {
        androidx.compose.foundation.interaction.MutableInteractionSource()
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (ext.densityScale < 0.9f) 52.dp else 62.dp)
                .oretmBouncePress(
                    interactionSource = interactionSource,
                    pressedScale = 0.98f
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onClick
                )
                .padding(horizontal = hPad, vertical = vPad)
                .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsCircleIconBadge(badgeColor = badgeColor, icon = badgeIcon)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = ext.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }
            }
            if (!valueText.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = valueColor.copy(alpha = if (ext.isDark) 0.16f else 0.11f),
                    border = BorderStroke(0.65.dp, valueColor.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = valueColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .widthIn(max = 138.dp)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailing()
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 68.dp, end = 16.dp),
                thickness = 0.7.dp,
                color = ext.border.copy(alpha = if (ext.isDark) 0.30f else 0.22f)
            )
        }
    }
}
