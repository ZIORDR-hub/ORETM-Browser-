package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomBannerCodec
import com.example.data.model.CustomBannerConfig
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

private data class BannerGradientPreset(
    val label: String,
    val startHex: Long,
    val endHex: Long
)

private val BANNER_GRADIENTS = listOf(
    BannerGradientPreset("Индиго", 0xFF4F46E5, 0xFF06B6D4),
    BannerGradientPreset("Закат", 0xFFDB2777, 0xFFF59E0B),
    BannerGradientPreset("Изумруд", 0xFF059669, 0xFF14B8A6),
    BannerGradientPreset("Неон", 0xFF7C3AED, 0xFFEC4899),
    BannerGradientPreset("Графит", 0xFF334155, 0xFF6366F1)
)

private val BANNER_ICON_KEYS = listOf(
    "spark" to "Искра",
    "book" to "Книга",
    "code" to "Код",
    "radio" to "Радио",
    "shield" to "Щит"
)

@Composable
private fun BannerGlyph(iconKey: String, tint: Color, sizeDp: Int = 20) {
    val size = sizeDp.dp
    when (iconKey) {
        "book" -> OretmMenuIcons.LibraryBooks(size = size, tint = tint)
        "code" -> OretmMenuIcons.CpuMemory(size = size, tint = tint)
        "radio" -> OretmMenuIcons.RadioIcon(size = size, tint = tint)
        "shield" -> OretmMenuIcons.VpnShieldKey(size = size, tint = tint)
        else -> OretmMenuIcons.SparkleAi(size = size, tint = tint)
    }
}

@Composable
fun StartCustomBannersStrip(
    banners: List<CustomBannerConfig>,
    onOpenTarget: (String) -> Unit,
    onManageBanners: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBanners = remember(banners) { banners.filter { it.enabled } }
    if (activeBanners.isEmpty()) return

    Column(
        modifier = modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .testTag("start_custom_banners_strip"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (activeBanners.size == 1) {
            val banner = activeBanners.first()
            CustomBannerCard(
                banner = banner,
                onClick = { onOpenTarget(banner.targetUrl) },
                onManageClick = onManageBanners,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(activeBanners, key = { it.id }) { banner ->
                    CustomBannerCard(
                        banner = banner,
                        onClick = { onOpenTarget(banner.targetUrl) },
                        onManageClick = onManageBanners,
                        modifier = Modifier.width(292.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomBannerCard(
    banner: CustomBannerConfig,
    onClick: () -> Unit,
    onManageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brush = remember(banner.gradientStartHex, banner.gradientEndHex) {
        Brush.linearGradient(
            listOf(Color(banner.gradientStartHex), Color(banner.gradientEndHex))
        )
    }
    Surface(
        modifier = modifier
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("custom_banner_card_${banner.id}"),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    BannerGlyph(iconKey = banner.iconKey, tint = Color.White, sizeDp = 22)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = banner.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (banner.subtitle.isNotBlank()) {
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onManageClick,
                    modifier = Modifier.testTag("custom_banner_manage_${banner.id}")
                ) {
                    OretmIcons.ArrowForward(size = 18.dp, tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomBannersEditorSection(
    banners: List<CustomBannerConfig>,
    onToggleBanner: (String, Boolean) -> Unit,
    onAddBanner: (CustomBannerConfig) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onApplyTemplate: (CustomBannerConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    val templates = remember { CustomBannerCodec.presetTemplates() }
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.glassBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        OretmIcons.GradientBadgeIcon(
                            colors = listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                        ) {
                            OretmMenuIcons.SparkleAi(size = 20.dp, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Кастомные баннеры", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Собственные карточки-баннеры на стартовом экране",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("custom_banner_add_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Создать")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (banners.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Баннеров пока нет. Создайте свой или добавьте шаблон ниже.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        banners.forEach { banner ->
                            val previewBrush = Brush.linearGradient(
                                listOf(Color(banner.gradientStartHex), Color(banner.gradientEndHex))
                            )
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, ext.glassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_banner_editor_item_${banner.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(previewBrush)
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White.copy(alpha = 0.22f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                BannerGlyph(banner.iconKey, Color.White, 18)
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = banner.title,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = banner.subtitle.ifBlank { banner.targetUrl },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.88f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = banner.targetUrl.ifBlank { "Без ссылки" },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Switch(
                                                checked = banner.enabled,
                                                onCheckedChange = { onToggleBanner(banner.id, it) },
                                                modifier = Modifier.testTag("custom_banner_toggle_${banner.id}")
                                            )
                                            IconButton(
                                                onClick = { onDeleteBanner(banner.id) },
                                                modifier = Modifier.testTag("custom_banner_delete_${banner.id}")
                                            ) {
                                                OretmIcons.Trash(size = 18.dp, tint = MaterialTheme.colorScheme.error)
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

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.glassBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Готовые шаблоны", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Нажмите, чтобы добавить готовый баннер на старт",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    templates.forEach { template ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onApplyTemplate(template) }
                                .testTag("custom_banner_template_${template.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(template.gradientStartHex), Color(template.gradientEndHex))
                                        )
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BannerGlyph(template.iconKey, Color.White, 16)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = template.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("https://") }
        var selectedGradient by remember { mutableIntStateOf(0) }
        var selectedIcon by remember { mutableStateOf("spark") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Новый баннер") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Заголовок") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("banner_dialog_title_input")
                    )
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Подпись") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("banner_dialog_subtitle_input")
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Ссылка или oretm://radio") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("banner_dialog_url_input")
                    )
                    Text("Градиент", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BANNER_GRADIENTS.forEachIndexed { idx, preset ->
                            val isSel = selectedGradient == idx
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedGradient = idx },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(preset.startHex), Color(preset.endHex))
                                            )
                                        )
                                        .then(
                                            if (isSel) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                            else Modifier
                                        )
                                )
                            }
                        }
                    }
                    Text("Иконка", style = MaterialTheme.typography.labelMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BANNER_ICON_KEYS.forEach { (key, label) ->
                            FilterChip(
                                selected = selectedIcon == key,
                                onClick = { selectedIcon = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = title.trim().isNotEmpty(),
                    onClick = {
                        val grad = BANNER_GRADIENTS[selectedGradient]
                        onAddBanner(
                            CustomBannerConfig(
                                title = title.trim(),
                                subtitle = subtitle.trim(),
                                targetUrl = url.trim(),
                                gradientStartHex = grad.startHex,
                                gradientEndHex = grad.endHex,
                                iconKey = selectedIcon,
                                enabled = true
                            )
                        )
                        showCreateDialog = false
                    },
                    modifier = Modifier.testTag("banner_dialog_save_button")
                ) {
                    Text("Добавить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Отмена") }
            }
        )
    }
}
