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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.icons.OretmRichIcons
import com.example.ui.icons.RichToolKind
import com.example.ui.theme.LocalOretmColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomBarQuickActionsSheet(
    onDismiss: () -> Unit,
    onNewTab: () -> Unit,
    onNewIncognitoTab: () -> Unit,
    onVoiceSearch: () -> Unit,
    onOpenTranslate: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenTools: () -> Unit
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .testTag("bottom_bar_quick_actions_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Быстрые действия",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ext.textPrimary
            )
            Text(
                text = "Свайп вверх или долгое нажатие по нижней панели",
                style = MaterialTheme.typography.labelSmall,
                color = ext.textSecondary
            )

            val rows = listOf(
                listOf(
                    QuickActionData("Новая вкладка", RichToolKind.WIDGETS, "quick_action_new_tab") {
                        onDismiss(); onNewTab()
                    },
                    QuickActionData("Инкогнито", RichToolKind.VPN, "quick_action_incognito") {
                        onDismiss(); onNewIncognitoTab()
                    },
                    QuickActionData("Голосом", RichToolKind.RADIO, "quick_action_voice") {
                        onDismiss(); onVoiceSearch()
                    }
                ),
                listOf(
                    QuickActionData("Переводчик", RichToolKind.TRANSLATE, "quick_action_translate") {
                        onDismiss(); onOpenTranslate()
                    },
                    QuickActionData("QR-сканер", RichToolKind.QR_SCANNER, "quick_action_qr") {
                        onDismiss(); onOpenQrScanner()
                    },
                    QuickActionData("Все инструменты", RichToolKind.THEMES, "quick_action_all_tools") {
                        onDismiss(); onOpenTools()
                    }
                )
            )

            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape((ext.cardCornerRadiusDp - 4).coerceAtLeast(10).dp),
                            color = ext.bgElevated,
                            border = BorderStroke(0.8.dp, ext.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 90.dp)
                                .clip(RoundedCornerShape((ext.cardCornerRadiusDp - 4).coerceAtLeast(10).dp))
                                .clickable(onClick = item.onClick)
                                .testTag(item.tag)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                OretmRichIcons.ToolIconBadge(kind = item.kind, size = 40.dp)
                                Spacer(modifier = Modifier.height(7.dp))
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = ext.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class QuickActionData(
    val label: String,
    val kind: RichToolKind,
    val tag: String,
    val onClick: () -> Unit
)
