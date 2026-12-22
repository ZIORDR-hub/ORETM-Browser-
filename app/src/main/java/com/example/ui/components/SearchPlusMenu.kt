package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

@Composable
fun SearchPlusMenuOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    onPickGallery: () -> Unit,
    onOpenCameraLens: () -> Unit,
    onOpenTabs: () -> Unit,
    onOpenFiles: () -> Unit,
    onOpenTranslator: () -> Unit,
    onOpenReaderMode: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenAssistant: () -> Unit = {},
    onOpenRadioFm: () -> Unit = {},
    onOpenWorldTv: () -> Unit = {},
    onOpenCurrencyConverter: () -> Unit = {}
) {
    val ext = LocalOretmColors.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 18.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("search_plus_menu"),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                tonalElevation = 10.dp,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, ext.glassBorder)
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Быстрые действия",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = onDismiss) {
                            OretmIcons.Close(size = 18.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Top 4 tile grid (Chrome "+" menu style)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlusQuickTile(
                            label = "Галерея",
                            accent = Color(0xFF3B82F6),
                            tag = "plus_menu_gallery",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onDismiss()
                                onPickGallery()
                            }
                        ) {
                            OretmMenuIcons.GalleryIcon(size = 22.dp, tint = Color(0xFF3B82F6))
                        }

                        PlusQuickTile(
                            label = "Камера",
                            accent = Color(0xFF8B5CF6),
                            tag = "plus_menu_camera",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onDismiss()
                                onOpenCameraLens()
                            }
                        ) {
                            OretmMenuIcons.CameraIcon(size = 22.dp, tint = Color(0xFF8B5CF6))
                        }

                        PlusQuickTile(
                            label = "Вкладки",
                            accent = Color(0xFF0EA5E9),
                            tag = "plus_menu_tabs",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onDismiss()
                                onOpenTabs()
                            }
                        ) {
                            OretmMenuIcons.TabGroup(size = 22.dp, tint = Color(0xFF0EA5E9))
                        }

                        PlusQuickTile(
                            label = "Файлы",
                            accent = Color(0xFF10B981),
                            tag = "plus_menu_files",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onDismiss()
                                onOpenFiles()
                            }
                        ) {
                            OretmMenuIcons.FolderFilesIcon(size = 22.dp, tint = Color(0xFF10B981))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Инструменты",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    PlusToolRow(
                        title = "Переводчик",
                        subtitle = "Быстрый перевод текста и сайтов",
                        badgeColor = Color(0xFF6366F1),
                        tag = "plus_menu_translate",
                        onClick = {
                            onDismiss()
                            onOpenTranslator()
                        }
                    ) {
                        OretmMenuIcons.TranslateIcon(size = 18.dp, tint = Color.White)
                    }

                    PlusToolRow(
                        title = "Режим чтения",
                        subtitle = "Очистка статей от баннеров и шума",
                        badgeColor = Color(0xFF14B8A6),
                        tag = "plus_menu_reader",
                        onClick = {
                            onDismiss()
                            onOpenReaderMode()
                        }
                    ) {
                        OretmIcons.ReaderMode(size = 18.dp, tint = Color.White)
                    }

                    PlusToolRow(
                        title = "QR-сканер",
                        subtitle = "Распознать код или текст через Объектив",
                        badgeColor = Color(0xFF0EA5E9),
                        tag = "plus_menu_qr",
                        onClick = {
                            onDismiss()
                            onOpenQrScanner()
                        }
                    ) {
                        OretmMenuIcons.QrScanIcon(size = 18.dp, tint = Color.White)
                    }

                    PlusToolRow(
                        title = "Заметки",
                        subtitle = "Быстрая запись на стартовую страницу",
                        badgeColor = Color(0xFFF59E0B),
                        tag = "plus_menu_notes",
                        onClick = {
                            onDismiss()
                            onOpenNotes()
                        }
                    ) {
                        OretmMenuIcons.NotesIcon(size = 18.dp, tint = Color.White)
                    }

                    PlusToolRow(
                        title = "Помощник ORETM",
                        subtitle = "Локальная сводка статьи и быстрые команды",
                        badgeColor = Color(0xFF8B5CF6),
                        tag = "plus_menu_assistant",
                        onClick = {
                            onDismiss()
                            onOpenAssistant()
                        }
                    ) {
                        OretmMenuIcons.AssistantIcon(size = 18.dp, tint = Color.White)
                    }

                    PlusToolRow(
                        title = "Радио ФМ",
                        subtitle = "Lofi, Европа Плюс, новости, джаз онлайн",
                        badgeColor = Color(0xFFEC4899),
                        tag = "plus_menu_radio",
                        onClick = {
                            onDismiss()
                            onOpenRadioFm()
                        }
                    ) {
                        OretmMenuIcons.RadioIcon(size = 18.dp, tint = Color.White)
                    }

                    PlusToolRow(
                        title = "Всемирный ТВ",
                        subtitle = "DW, France 24, Euronews, NASA TV live",
                        badgeColor = Color(0xFF0EA5E9),
                        tag = "plus_menu_tv",
                        onClick = {
                            onDismiss()
                            onOpenWorldTv()
                        }
                    ) {
                        OretmMenuIcons.TvIcon(size = 18.dp, tint = Color.White)
                    }

                    PlusToolRow(
                        title = "Курсы и крипта",
                        subtitle = "Конвертер EUR, USD, RUB, KZT, TRY, BTC, TON",
                        badgeColor = Color(0xFF10B981),
                        tag = "plus_menu_currency",
                        onClick = {
                            onDismiss()
                            onOpenCurrencyConverter()
                        }
                    ) {
                        OretmMenuIcons.ExchangeIcon(size = 18.dp, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlusQuickTile(
    label: String,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.13f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.30f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PlusToolRow(
    title: String,
    subtitle: String,
    badgeColor: Color,
    tag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        OretmIcons.ArrowForward(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
