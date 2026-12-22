package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SitePermissionState
import com.example.data.local.SitePermissionType
import com.example.data.local.SitePermissionsStore
import com.example.ui.theme.LocalOretmColors

@Composable
fun sitePermissionIcon(type: SitePermissionType): ImageVector = when (type) {
    SitePermissionType.CAMERA -> Icons.Rounded.Videocam
    SitePermissionType.MICROPHONE -> Icons.Rounded.Mic
    SitePermissionType.LOCATION -> Icons.Rounded.LocationOn
    SitePermissionType.NOTIFICATIONS -> Icons.Rounded.Notifications
    SitePermissionType.JAVASCRIPT -> Icons.Rounded.Code
    SitePermissionType.POPUPS -> Icons.Rounded.OpenInNew
    SitePermissionType.AUTOPLAY -> Icons.Rounded.PlayCircle
    SitePermissionType.CLIPBOARD -> Icons.Rounded.ContentPaste
    SitePermissionType.BACKGROUND_SYNC -> Icons.Rounded.Sync
}

@Composable
fun sitePermissionAccent(type: SitePermissionType): Color = when (type) {
    SitePermissionType.CAMERA -> Color(0xFF3B82F6)
    SitePermissionType.MICROPHONE -> Color(0xFF8B5CF6)
    SitePermissionType.LOCATION -> Color(0xFF10B981)
    SitePermissionType.NOTIFICATIONS -> Color(0xFFF59E0B)
    SitePermissionType.JAVASCRIPT -> Color(0xFF06B6D4)
    SitePermissionType.POPUPS -> Color(0xFFEF4444)
    SitePermissionType.AUTOPLAY -> Color(0xFFEC4899)
    SitePermissionType.CLIPBOARD -> Color(0xFF6366F1)
    SitePermissionType.BACKGROUND_SYNC -> Color(0xFF14B8A6)
}

@Composable
fun SitePermissionThreeStateSelector(
    selectedState: SitePermissionState,
    onSelect: (SitePermissionState) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "perm"
) {
    val ext = LocalOretmColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ext.bgPrimary.copy(alpha = if (ext.isDark) 0.55f else 0.72f),
        border = BorderStroke(0.75.dp, ext.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SitePermissionState.entries.forEach { state ->
                val isSelected = selectedState == state
                val activeColor = when (state) {
                    SitePermissionState.ALLOW -> Color(0xFF10B981)
                    SitePermissionState.ASK -> MaterialTheme.colorScheme.primary
                    SitePermissionState.BLOCK -> Color(0xFFEF4444)
                }
                val bg by animateColorAsState(
                    targetValue = if (isSelected) activeColor.copy(alpha = 0.20f) else Color.Transparent,
                    animationSpec = tween(180),
                    label = "perm_chip_bg_${state.name}"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "perm_chip_fg_${state.name}"
                )
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .clickable { onSelect(state) }
                        .testTag("${testTagPrefix}_${state.name}"),
                    shape = RoundedCornerShape(11.dp),
                    color = bg,
                    border = if (isSelected) BorderStroke(1.dp, activeColor.copy(alpha = 0.48f)) else null
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteLockSecuritySheet(
    url: String,
    shieldActive: Boolean,
    permissionsStore: SitePermissionsStore,
    onDismiss: () -> Unit
) {
    val ext = LocalOretmColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snapshot by permissionsStore.snapshot.collectAsState()
    val host = SitePermissionsStore.extractHost(url).ifBlank { "текущий сайт" }
    val isHttps = url.startsWith("https://")
    val hasDomainOverrides = snapshot.domainOverrides.containsKey(host)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.bgElevated,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .testTag("site_lock_security_sheet")
        ) {
            // Security status header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = ext.bgCard.copy(alpha = if (ext.isDark) 0.85f else 0.96f),
                border = BorderStroke(0.9.dp, ext.glassBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val badgeColor = if (isHttps) Color(0xFF10B981) else Color(0xFFF59E0B)
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(badgeColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isHttps) Icons.Rounded.GppGood else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = host,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(if (isHttps) "Защищённое HTTPS-соединение" else "Незащищённое соединение")
                                if (shieldActive) append("  ·  Shield активен")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor
                        )
                    }
                    if (hasDomainOverrides) {
                        TextButton(
                            onClick = { permissionsStore.clearDomainOverrides(host) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("site_lock_reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Сбросить",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Сброс", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Разрешения для этого сайта",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    items = SitePermissionType.entries,
                    key = { _, type -> type.key }
                ) { idx, type ->
                    val override = snapshot.domainOverrides[host]?.get(type)
                    val effective = override ?: snapshot.globalStates[type] ?: type.defaultGlobalState
                    val accent = sitePermissionAccent(type)

                    CascadeAppear(index = idx, delayStepMs = 20, maxDelayMs = 140) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("site_lock_perm_${type.name}"),
                            shape = RoundedCornerShape(18.dp),
                            color = ext.bgCard.copy(alpha = if (ext.isDark) 0.80f else 0.94f),
                            border = BorderStroke(0.75.dp, ext.glassBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = sitePermissionIcon(type),
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = type.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (override != null) "Индивидуально для сайта" else "По умолчанию (глобально)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (override != null) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                SitePermissionThreeStateSelector(
                                    selectedState = effective,
                                    onSelect = { newState ->
                                        if (host != "текущий сайт") {
                                            permissionsStore.setDomainOverride(host, type, newState)
                                        } else {
                                            permissionsStore.setGlobalState(type, newState)
                                        }
                                    },
                                    testTagPrefix = "site_lock_choice_${type.name}"
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
