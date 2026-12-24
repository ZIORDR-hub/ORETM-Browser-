package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.icons.OretmRichIcons
import com.example.ui.icons.RichToolKind
import com.example.ui.theme.LocalOretmColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsAndGamesSheet(
    onDismiss: () -> Unit,
    onOpenStarfallGame: () -> Unit,
    onOpenRadioFm: () -> Unit,
    onOpenWorldTv: () -> Unit,
    onOpenCurrency: () -> Unit,
    onOpenVpn: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenFileExplorer: () -> Unit,
    onOpenWidgetsTab: () -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenTranslator: () -> Unit = {},
    onOpenQrScanner: () -> Unit = {},
    onOpenCalculator: () -> Unit = {},
    onOpenNotes: () -> Unit = {},
    onOpenReaderMode: () -> Unit = {},
    onOpenPasswords: () -> Unit = {},
    onOpenSpeedtest: () -> Unit = {},
    onOpenPasswordGen: () -> Unit = {},
    onOpenScreenshot: () -> Unit = {},
    onOpenTimer: () -> Unit = {},
    onOpenQrGenerator: () -> Unit = {},
    onOpenUnitConverter: () -> Unit = {},
    onOpenGeographyQuiz: () -> Unit = {},
    zenModeEnabled: Boolean = false,
    onToggleZenMode: () -> Unit = {},
    zoomLoupeEnabled: Boolean = false,
    onToggleZoomLoupe: () -> Unit = {},
    eyeCareEnabled: Boolean = false,
    onToggleEyeCare: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ext = LocalOretmColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ext.bgCard,
        contentColor = ext.textPrimary,
        shape = RoundedCornerShape(topStart = ext.cardCornerRadiusDp.dp, topEnd = ext.cardCornerRadiusDp.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .testTag("tools_games_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Инструменты и Мини-игры",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ext.textPrimary
                    )
                    Text(
                        text = "22 сервиса ORETM с мгновенным запуском",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.textSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (zoomLoupeEnabled) Color(0xFF0EA5E9).copy(alpha = 0.22f) else ext.bgElevated,
                        border = BorderStroke(1.dp, if (zoomLoupeEnabled) Color(0xFF0EA5E9) else ext.glassBorder),
                        modifier = Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(999.dp)).clickable { onToggleZoomLoupe(); onDismiss() }.testTag("tool_zoom_loupe")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        ) {
                            OretmMenuIcons.ZoomLoupe(
                                size = 16.dp,
                                tint = if (zoomLoupeEnabled) Color(0xFF0EA5E9) else ext.textPrimary
                            )
                            Text(
                                text = if (zoomLoupeEnabled) "Лупа: ВКЛ" else "Лупа",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (zoomLoupeEnabled) Color(0xFF0EA5E9) else ext.textPrimary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (eyeCareEnabled) Color(0xFFF59E0B).copy(alpha = 0.22f) else ext.bgElevated,
                        border = BorderStroke(1.dp, if (eyeCareEnabled) Color(0xFFF59E0B) else ext.glassBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onToggleEyeCare(); onDismiss() }
                            .testTag("tool_eye_care_filter")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            com.example.ui.icons.OretmIcons.DarkMoon(
                                size = 15.dp,
                                tint = if (eyeCareEnabled) Color(0xFFF59E0B) else ext.textPrimary
                            )
                            Text(
                                text = if (eyeCareEnabled) "Глаза: ВКЛ" else "Глаза",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (eyeCareEnabled) Color(0xFFF59E0B) else ext.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (zenModeEnabled) Color(0xFF6366F1).copy(alpha = 0.22f) else ext.bgElevated,
                        border = BorderStroke(1.dp, if (zenModeEnabled) Color(0xFF6366F1) else ext.glassBorder),
                        modifier = Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(999.dp)).clickable { onToggleZenMode(); onDismiss() }.testTag("tool_zen_mode")
                    ) {
                        Text(if (zenModeEnabled) "Zen: ВКЛ" else "Zen", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if (zenModeEnabled) Color(0xFF6366F1) else ext.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                    }
                }
            }

            // Featured Tool: Geography Quiz (Seterra / GeoGuessr)
            Surface(
                shape = RoundedCornerShape(ext.cardCornerRadiusDp.dp),
                color = if (ext.isDark) Color(0xFF102A27) else Color(0xFFE3F2EF),
                border = BorderStroke(1.dp, Color(0xFF2FA393).copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp)
                    .clip(RoundedCornerShape(ext.cardCornerRadiusDp.dp))
                    .clickable {
                        onDismiss()
                        onOpenGeographyQuiz()
                    }
                    .testTag("tool_geography_seterra")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OretmRichIcons.ToolIconBadge(kind = RichToolKind.GEOGRAPHY, size = 46.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "География стран (Seterra)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (ext.isDark) Color.White else Color(0xFF113834),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Интерактивная карта-викторина geoguessr.com/seterra",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (ext.isDark) Color(0xFF96DDD2) else Color(0xFF2B645C),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF2FA393).copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "Играть",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (ext.isDark) Color(0xFF8BE2D6) else Color(0xFF185B52),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Strictly grouped departments (zero duplicates, balanced 3-column rows)
            val sections = listOf(
                "Утилиты и Замеры" to listOf(
                    ToolSheetItem("Скорость сети", "Speedtest", RichToolKind.SPEEDTEST, "tool_speedtest") {
                        onDismiss(); onOpenSpeedtest()
                    },
                    ToolSheetItem("Таймер", "Секундомер", RichToolKind.TIMER, "tool_timer") {
                        onDismiss(); onOpenTimer()
                    },
                    ToolSheetItem("Калькулятор", "Расчёты", RichToolKind.CALCULATOR, "tool_calculator") {
                        onDismiss(); onOpenCalculator()
                    },
                    ToolSheetItem("Конвертер", "Величин", RichToolKind.UNIT_CONVERTER, "tool_unit_converter") {
                        onDismiss(); onOpenUnitConverter()
                    },
                    ToolSheetItem("Курсы валют", "Конвертер", RichToolKind.CURRENCY, "tool_currency") {
                        onDismiss(); onOpenCurrency()
                    },
                    ToolSheetItem("Скриншот", "Страницы", RichToolKind.SCREENSHOT, "tool_screenshot") {
                        onDismiss(); onOpenScreenshot()
                    }
                ),
                "Текст, QR и Файлы" to listOf(
                    ToolSheetItem("Переводчик", "Страницы", RichToolKind.TRANSLATE, "tool_translator") {
                        onDismiss(); onOpenTranslator()
                    },
                    ToolSheetItem("Режим чтения", "Статьи", RichToolKind.READER, "tool_reader_mode") {
                        onDismiss(); onOpenReaderMode()
                    },
                    ToolSheetItem("Заметки", "Быстрые", RichToolKind.NOTES, "tool_notes") {
                        onDismiss(); onOpenNotes()
                    },
                    ToolSheetItem("QR-сканер", "Камера", RichToolKind.QR_SCANNER, "tool_qr_scanner") {
                        onDismiss(); onOpenQrScanner()
                    },
                    ToolSheetItem("QR-генератор", "Создать", RichToolKind.QR_GENERATOR, "tool_qr_generator") {
                        onDismiss(); onOpenQrGenerator()
                    },
                    ToolSheetItem("Проводник", "Файлы", RichToolKind.EXPLORER, "tool_explorer") {
                        onDismiss(); onOpenFileExplorer()
                    }
                ),
                "Безопасность и Дизайн" to listOf(
                    ToolSheetItem("ORETM VPN", "Защита", RichToolKind.VPN, "tool_vpn") {
                        onDismiss(); onOpenVpn()
                    },
                    ToolSheetItem("Сканер", "Аудит", RichToolKind.SCANNER, "tool_scanner") {
                        onDismiss(); onOpenScanner()
                    },
                    ToolSheetItem("Генератор", "Паролей", RichToolKind.PASSWORD_GEN, "tool_password_gen") {
                        onDismiss(); onOpenPasswordGen()
                    },
                    ToolSheetItem("Пароли", "и Защита", RichToolKind.PASSWORDS, "tool_passwords") {
                        onDismiss(); onOpenPasswords()
                    },
                    ToolSheetItem("Темы", "Дизайн", RichToolKind.THEMES, "tool_customization") {
                        onDismiss(); onOpenCustomization()
                    },
                    ToolSheetItem("Виджеты", "На старте", RichToolKind.WIDGETS, "tool_widgets_tab") {
                        onDismiss(); onOpenWidgetsTab()
                    }
                ),
                "Медиа и Игры" to listOf(
                    ToolSheetItem("Радио ФМ", "10 волн", RichToolKind.RADIO, "tool_radio_fm") {
                        onDismiss(); onOpenRadioFm()
                    },
                    ToolSheetItem("Всемирный ТВ", "12 эфиров", RichToolKind.WORLD_TV, "tool_world_tv") {
                        onDismiss(); onOpenWorldTv()
                    },
                    ToolSheetItem("Звездопад", "Мини-игра", RichToolKind.STARFALL, "tool_starfall") {
                        onDismiss(); onOpenStarfallGame()
                    }
                )
            )

            sections.forEach { (header, sectionItems) ->
                Text(
                    text = header.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ext.accent.copy(alpha = 0.90f),
                    modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                )
                sectionItems.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape((ext.cardCornerRadiusDp - 2).coerceAtLeast(10).dp),
                                color = ext.bgElevated,
                                border = BorderStroke(0.8.dp, ext.glassBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 96.dp)
                                    .clip(RoundedCornerShape((ext.cardCornerRadiusDp - 2).coerceAtLeast(10).dp))
                                    .clickable(onClick = item.onClick)
                                    .testTag(item.tag)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 11.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    OretmRichIcons.ToolIconBadge(kind = item.kind, size = 42.dp)
                                    Spacer(modifier = Modifier.height(7.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = ext.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private data class ToolSheetItem(
    val title: String,
    val subtitle: String,
    val kind: RichToolKind,
    val tag: String,
    val onClick: () -> Unit
)
