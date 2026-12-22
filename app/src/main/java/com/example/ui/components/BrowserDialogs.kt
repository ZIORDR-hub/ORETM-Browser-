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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguageOption
import com.example.data.model.ClosedTabRecord
import com.example.data.model.TabGroupColor
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

@Composable
fun AddBookmarkDialog(
    initialTitle: String,
    initialUrl: String,
    onDismiss: () -> Unit,
    onConfirm: (title: String, url: String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var url by remember { mutableStateOf(initialUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить закладку") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bookmark_title_input")
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Адрес сайта (URL)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bookmark_url_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (url.isNotBlank()) onConfirm(title, url) },
                enabled = url.isNotBlank(),
                modifier = Modifier.testTag("bookmark_save_button")
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TabGroupDialog(
    currentGroupName: String?,
    onDismiss: () -> Unit,
    onAssignGroup: (name: String, color: TabGroupColor) -> Unit,
    onRemoveFromGroup: (() -> Unit)?
) {
    var groupName by remember { mutableStateOf(currentGroupName.orEmpty()) }
    var selectedColor by remember { mutableStateOf(TabGroupColor.BLUE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Группа вкладок") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Название группы") },
                    placeholder = { Text("Например: Работа, Новости") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("tab_group_name_input")
                )
                Text("Цвет группы", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TabGroupColor.entries.forEach { color ->
                        val isSelected = selectedColor == color
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedColor = color }
                                .testTag("group_color_${color.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(color.hex))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAssignGroup(groupName, selectedColor) },
                modifier = Modifier.testTag("tab_group_save_button")
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (onRemoveFromGroup != null) {
                    TextButton(onClick = onRemoveFromGroup) {
                        Text("Убрать")
                    }
                }
                TextButton(onClick = onDismiss) { Text("Отмена") }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeleteBrowsingDataDialog(
    onDismiss: () -> Unit,
    onConfirmDelete: (clearHistory: Boolean, clearCache: Boolean, clearCookies: Boolean, hoursBack: Int?) -> Unit
) {
    var clearHistory by remember { mutableStateOf(true) }
    var clearCache by remember { mutableStateOf(true) }
    var clearCookies by remember { mutableStateOf(false) }
    var selectedHours by remember { mutableStateOf<Int?>(null) }

    val ranges = listOf(
        1 to "За час",
        24 to "За 24 часа",
        null to "За всё время"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Удалить данные о работе") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Период времени", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ranges.forEach { (hours, label) ->
                        FilterChip(
                            selected = selectedHours == hours,
                            onClick = { selectedHours = hours },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                DataCheckRow("История посещений", clearHistory) { clearHistory = it }
                DataCheckRow("Кэш и изображения", clearCache) { clearCache = it }
                DataCheckRow("Файлы cookie и данные сайтов", clearCookies) { clearCookies = it }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmDelete(clearHistory, clearCache, clearCookies, selectedHours) },
                enabled = clearHistory || clearCache || clearCookies,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_delete_data_button")
            ) {
                Text("Удалить данные")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun DataCheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onChange(!checked) }
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentTabsSheet(
    recentTabs: List<ClosedTabRecord>,
    onDismiss: () -> Unit,
    onRestoreTab: (ClosedTabRecord) -> Unit,
    onClearRecent: () -> Unit
) {
    val ext = LocalOretmColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OretmMenuIcons.RecentTabs(size = 22.dp, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Недавние вкладки", style = MaterialTheme.typography.titleLarge)
                }
                if (recentTabs.isNotEmpty()) {
                    TextButton(onClick = onClearRecent) { Text("Очистить") }
                }
            }

            if (recentTabs.isEmpty()) {
                Text(
                    text = "Недавно закрытых вкладок пока нет.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(recentTabs, key = { it.id }) { rec ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onRestoreTab(rec) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, ext.glassBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OretmIcons.QuickSiteGlyph(
                                    url = rec.url,
                                    title = rec.title,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 20.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rec.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = rec.url,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Открыть",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslateLanguageDialog(
    defaultLang: AppLanguageOption,
    onDismiss: () -> Unit,
    onTranslate: (AppLanguageOption) -> Unit
) {
    var selected by remember { mutableStateOf(defaultLang) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Перевести страницу") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Выберите язык, на который нужно перевести открытый сайт:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppLanguageOption.entries.forEach { lang ->
                        FilterChip(
                            selected = selected == lang,
                            onClick = { selected = lang },
                            label = { Text(lang.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onTranslate(selected) },
                modifier = Modifier.testTag("translate_confirm_button")
            ) {
                Text("Перевести")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
