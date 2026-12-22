package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AgeFilterGroup
import com.example.data.model.BrowserSettings
import com.example.data.model.ScreenTimeLimitOption
import com.example.data.model.ThreatLogEntry
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AgeFilterAndParentalControlCard(
    settings: BrowserSettings,
    onSelectAgeGroup: (AgeFilterGroup) -> Unit,
    onSetupPin: () -> Unit,
    onDisablePin: () -> Unit,
    onWhitelistOnlyChange: (Boolean) -> Unit,
    onScreenLimitChange: (Int) -> Unit,
    onResetScreenTime: () -> Unit,
    onAddBlockedDomain: (String) -> Unit,
    onRemoveBlockedDomain: (String) -> Unit,
    onAddAllowedDomain: (String) -> Unit,
    onRemoveAllowedDomain: (String) -> Unit
) {
    val ext = LocalOretmColors.current
    var blockedInput by remember { mutableStateOf("") }
    var allowedInput by remember { mutableStateOf("") }
    val blockedDomains = remember(settings.blockedDomainsJson) { settings.resolvedBlockedDomains() }
    val allowedDomains = remember(settings.allowedDomainsJson) { settings.resolvedAllowedDomains() }

    val usedMin = settings.usedScreenTimeSecondsToday / 60

    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("parental_control_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, ext.glassBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0EA5E9).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    OretmIcons.Shield(size = 22.dp, tint = Color(0xFF0EA5E9), useGradient = false)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Возрастной контроль (SafeSearch & NSFW)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (settings.isParentalPinEnabled) "Защищено 4-значным PIN-кодом"
                        else "Установите PIN для защиты Инкогнито и настроек",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (settings.isParentalPinEnabled) ext.shieldGreen
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 5 Age Groups
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AgeFilterGroup.entries.forEach { group ->
                    FilterChip(
                        selected = settings.ageFilterGroup == group,
                        onClick = { onSelectAgeGroup(group) },
                        label = { Text(group.displayName) },
                        modifier = Modifier.testTag("age_filter_${group.name}")
                    )
                }
            }

            Text(
                text = settings.ageFilterGroup.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Master 4-digit PIN controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (settings.isParentalPinEnabled) {
                    OutlinedButton(
                        onClick = onSetupPin,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("parental_change_pin_button")
                    ) {
                        Text("Сменить PIN")
                    }
                    OutlinedButton(
                        onClick = onDisablePin,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("parental_disable_pin_button")
                    ) {
                        Text("Отключить PIN")
                    }
                } else {
                    Button(
                        onClick = onSetupPin,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parental_setup_pin_button")
                    ) {
                        OretmIcons.Lock(size = 16.dp, isSecure = true, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Установить мастер-PIN (4 цифры)")
                    }
                }
            }

            // Daily Screen-Time Limit
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Дневной лимит экранного времени",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (settings.dailyScreenLimitMinutes > 0) {
                        TextButton(
                            onClick = onResetScreenTime,
                            modifier = Modifier.testTag("screen_time_reset_button")
                        ) {
                            Text("Сбросить ($usedMin мин)")
                        }
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ScreenTimeLimitOption.entries.forEach { opt ->
                        FilterChip(
                            selected = settings.dailyScreenLimitMinutes == opt.minutes,
                            onClick = { onScreenLimitChange(opt.minutes) },
                            label = { Text(opt.displayName) },
                            modifier = Modifier.testTag("screen_limit_${opt.name}")
                        )
                    }
                }
            }

            // Whitelist-only toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onWhitelistOnlyChange(!settings.whitelistOnlyMode) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Только разрешённые сайты",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Блокировать всё, кроме белого списка (для 0–5 и 5–10)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.whitelistOnlyMode,
                        onCheckedChange = onWhitelistOnlyChange,
                        modifier = Modifier.testTag("switch_whitelist_only")
                    )
                }
            }

            // Blacklist domains editor
            DomainListEditorBlock(
                title = "Чёрный список доменов (${blockedDomains.size})",
                placeholder = "example.com",
                inputValue = blockedInput,
                onInputChange = { blockedInput = it },
                domains = blockedDomains,
                badgeColor = MaterialTheme.colorScheme.error,
                testTagPrefix = "blacklist",
                onAdd = {
                    onAddBlockedDomain(blockedInput)
                    blockedInput = ""
                },
                onRemove = onRemoveBlockedDomain
            )

            // Whitelist domains editor
            DomainListEditorBlock(
                title = "Белый список доменов (${allowedDomains.size})",
                placeholder = "wikipedia.org",
                inputValue = allowedInput,
                onInputChange = { allowedInput = it },
                domains = allowedDomains,
                badgeColor = ext.shieldGreen,
                testTagPrefix = "whitelist",
                onAdd = {
                    onAddAllowedDomain(allowedInput)
                    allowedInput = ""
                },
                onRemove = onRemoveAllowedDomain
            )
        }
    }
}

@Composable
private fun DomainListEditorBlock(
    title: String,
    placeholder: String,
    inputValue: String,
    onInputChange: (String) -> Unit,
    domains: List<String>,
    badgeColor: Color,
    testTagPrefix: String,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputValue,
                onValueChange = onInputChange,
                placeholder = { Text(placeholder) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_domain_input")
            )
            Button(
                onClick = onAdd,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = badgeColor),
                modifier = Modifier.testTag("${testTagPrefix}_domain_add")
            ) {
                Text("Добавить")
            }
        }
        if (domains.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                domains.forEach { domain ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = badgeColor.copy(alpha = 0.10f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(badgeColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = domain,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { onRemove(domain) },
                                modifier = Modifier.testTag("${testTagPrefix}_remove_$domain")
                            ) {
                                OretmIcons.Close(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveThreatLogCard(
    threatLog: List<ThreatLogEntry>,
    onClearLog: () -> Unit
) {
    val ext = LocalOretmColors.current
    Surface(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("live_threat_log_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, ext.glassBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OretmMenuIcons.SafetyCheck(size = 20.dp, tint = ext.shieldGreen)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Журнал угроз в реальном времени",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Перехвачено событий за сессию: ${threatLog.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (threatLog.isNotEmpty()) {
                    TextButton(
                        onClick = onClearLog,
                        modifier = Modifier.testTag("clear_threat_log_button")
                    ) {
                        Text("Очистить")
                    }
                }
            }

            if (threatLog.isEmpty()) {
                Text(
                    text = "Активных угроз пока не зафиксировано — ORETM Shield Pro следит за сетью.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                threatLog.take(12).forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${entry.category} • ${entry.domain}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.reason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = entry.formattedTime(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.shieldGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
