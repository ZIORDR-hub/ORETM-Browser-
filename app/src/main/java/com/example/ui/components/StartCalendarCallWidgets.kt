package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CalendarEventItem
import com.example.data.model.CallNoteItem
import com.example.data.model.CallNoteStatus
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CalendarWidgetCard(
    events: List<CalendarEventItem>,
    cardColor: Color,
    cardBorder: BorderStroke,
    onAddEvent: (title: String, dateLabel: String, timeLabel: String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    val nowCalendar = remember { Calendar.getInstance() }
    val monthYearLabel = remember {
        SimpleDateFormat("LLLL yyyy", Locale("ru")).format(nowCalendar.time)
            .replaceFirstChar { it.uppercase() }
    }
    val todayDayNumber = remember { nowCalendar.get(Calendar.DAY_OF_MONTH) }
    val todayWeekday = remember {
        SimpleDateFormat("EEEE", Locale("ru")).format(nowCalendar.time)
            .replaceFirstChar { it.uppercase() }
    }
    val weekDays = remember {
        val list = mutableListOf<Triple<String, Int, Boolean>>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, -2)
        val dayFmt = SimpleDateFormat("EE", Locale("ru"))
        repeat(7) { idx ->
            val label = dayFmt.format(cal.time).take(2).uppercase()
            val num = cal.get(Calendar.DAY_OF_MONTH)
            list.add(Triple(label, num, idx == 2))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        list
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("widget_calendar_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF3B82F6).copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        OretmMenuIcons.CalendarEventIcon(size = 20.dp, tint = Color(0xFF60A5FA))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Календарь",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$monthYearLabel • $todayWeekday",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("widget_calendar_add_button")
                ) {
                    OretmIcons.Plus(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                }
            }

            // Compact 7-day strip highlighting today
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekDays.forEach { (wd, num, isToday) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isToday) Color(0xFF3B82F6)
                                else Color.Transparent
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = wd,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isToday) Color.White.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = num.toString(),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isToday) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (events.isEmpty()) {
                Text(
                    text = "Событий пока нет. Нажмите +, чтобы запланировать.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    events.take(4).forEach { ev ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
                                .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                                .testTag("calendar_event_${ev.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF3B82F6))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ev.title,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = buildString {
                                        append(ev.dateLabel)
                                        if (ev.timeLabel.isNotBlank()) {
                                            append(" • ")
                                            append(ev.timeLabel)
                                        }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onDeleteEvent(ev.id) },
                                modifier = Modifier.testTag("calendar_event_delete_${ev.id}")
                            ) {
                                OretmIcons.Close(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var titleDraft by remember { mutableStateOf("") }
        var dateDraft by remember { mutableStateOf("Сегодня, $todayDayNumber") }
        var timeDraft by remember { mutableStateOf("18:00") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Новое событие") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleDraft,
                        onValueChange = { titleDraft = it },
                        label = { Text("Название события") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calendar_dialog_title_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dateDraft,
                            onValueChange = { dateDraft = it },
                            label = { Text("Дата") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = timeDraft,
                            onValueChange = { timeDraft = it },
                            label = { Text("Время") },
                            singleLine = true,
                            modifier = Modifier.width(108.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleDraft.isNotBlank()) {
                            onAddEvent(titleDraft, dateDraft, timeDraft)
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("calendar_dialog_save_button")
                ) { Text("Добавить") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
fun CallNotesWidgetCard(
    notes: List<CallNoteItem>,
    cardColor: Color,
    cardBorder: BorderStroke,
    onAddCallNote: (contactName: String, phoneOrTopic: String, note: String, status: CallNoteStatus) -> Unit,
    onDeleteCallNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("widget_call_notes_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF10B981).copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        OretmMenuIcons.PhoneCallIcon(size = 20.dp, tint = Color(0xFF34D399))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Заметки вызовов",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${notes.size} записей после разговоров",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("widget_call_notes_add_button")
                ) {
                    OretmIcons.Plus(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                }
            }

            if (notes.isEmpty()) {
                Text(
                    text = "Журнал пуст. Нажмите +, чтобы записать заметку после звонка.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    notes.take(4).forEach { entry ->
                        val accent = Color(entry.status.accentHex)
                        val timeText = remember(entry.timestampMs) {
                            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(entry.timestampMs))
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("call_note_item_${entry.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = entry.contactName,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = accent.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = entry.status.labelRu,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    if (entry.phoneOrTopic.isNotBlank()) {
                                        Text(
                                            text = "${entry.phoneOrTopic} • $timeText",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (entry.note.isNotBlank()) {
                                        Text(
                                            text = entry.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteCallNote(entry.id) },
                                    modifier = Modifier.testTag("call_note_delete_${entry.id}")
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

    if (showAddDialog) {
        var contactDraft by remember { mutableStateOf("") }
        var topicDraft by remember { mutableStateOf("") }
        var noteDraft by remember { mutableStateOf("") }
        var selectedStatus by remember { mutableStateOf(CallNoteStatus.INCOMING) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Новая заметка вызова") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = contactDraft,
                        onValueChange = { contactDraft = it },
                        label = { Text("Контакт или имя") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("call_note_dialog_contact_input")
                    )
                    OutlinedTextField(
                        value = topicDraft,
                        onValueChange = { topicDraft = it },
                        label = { Text("Телефон или тема") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CallNoteStatus.entries.forEach { st ->
                            FilterChip(
                                selected = selectedStatus == st,
                                onClick = { selectedStatus = st },
                                label = {
                                    Text(
                                        text = when (st) {
                                            CallNoteStatus.INCOMING -> "Вход."
                                            CallNoteStatus.OUTGOING -> "Исход."
                                            CallNoteStatus.MISSED -> "Проп."
                                        },
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        label = { Text("Заметка после разговора") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("call_note_dialog_note_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (contactDraft.isNotBlank()) {
                            onAddCallNote(contactDraft, topicDraft, noteDraft, selectedStatus)
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("call_note_dialog_save_button")
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена") }
            }
        )
    }
}
