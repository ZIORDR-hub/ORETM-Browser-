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
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BrowserSettings
import com.example.data.model.SecurityScanState
import com.example.data.model.TaskItem
import com.example.data.model.VpnState
import com.example.data.model.formatFileSizeRu
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun VpnStatusWidgetCard(
    settings: BrowserSettings,
    vpnState: VpnState,
    cardColor: Color,
    cardBorder: BorderStroke,
    onOpenVpn: () -> Unit
) {
    val accent = when {
        !settings.isSignedIn -> Color(0xFF8B5CF6)
        vpnState.isConnected -> Color(0xFF22C55E)
        else -> Color(0xFF6366F1)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenVpn)
            .testTag("widget_vpn_status_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (settings.isSignedIn) {
                        OretmMenuIcons.VpnShieldKey(size = 20.dp, tint = accent)
                    } else {
                        OretmMenuIcons.LockClosed(size = 18.dp, tint = accent)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("ORETM VPN", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = when {
                            !settings.isSignedIn -> "Требуется вход ZIORDR ID"
                            vpnState.isConnected -> "${vpnState.selectedServer.city} • ${vpnState.measuredPingMs} мс"
                            else -> "Готов • ${vpnState.selectedServer.city}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = when {
                        !settings.isSignedIn -> "Войти"
                        vpnState.isConnected -> "Вкл"
                        else -> "Выкл"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun SecurityQuickScannerWidgetCard(
    settings: BrowserSettings,
    scanState: SecurityScanState,
    cardColor: Color,
    cardBorder: BorderStroke,
    onOpenScanner: () -> Unit
) {
    val score = if (scanState.lastScannedAt > 0L) scanState.scorePercent else settings.lastSecurityScanScore
    val accent = when {
        score >= 85 -> Color(0xFF22C55E)
        score >= 60 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenScanner)
            .testTag("widget_security_scanner_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        OretmMenuIcons.VirusScanIcon(size = 18.dp, tint = accent)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Сканер защиты", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = if (scanState.isScanning) scanState.currentStepLabel
                            else "Нажмите для проверки файлов и кэша",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = "$score%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (score / 100f).coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
    }
}

@Composable
fun StorageFilesWidgetCard(
    cacheBytes: Long,
    recentFilesCount: Int,
    cardColor: Color,
    cardBorder: BorderStroke,
    onOpenExplorer: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenExplorer)
            .testTag("widget_storage_files_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0EA5E9).copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    OretmMenuIcons.ExplorerFolder(size = 18.dp, tint = Color(0xFF0EA5E9))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Память и Файлы", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        text = "Кэш: ${formatFileSizeRu(cacheBytes)} • Недавних: $recentFilesCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            OretmIcons.ArrowForward(size = 18.dp, tint = Color(0xFF0EA5E9))
        }
    }
}

@Composable
fun TaskTrackerWidgetCard(
    tasks: List<TaskItem>,
    cardColor: Color,
    cardBorder: BorderStroke,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val doneCount = tasks.count { it.isDone }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("widget_task_tracker_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B).copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        OretmMenuIcons.TaskCheck(size = 18.dp, tint = Color(0xFFF59E0B))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Трекер задач", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                Text(
                    text = "$doneCount / ${tasks.size}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFF59E0B)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Новая задача...", maxLines = 1) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("widget_task_input")
                )
                Button(
                    enabled = draft.trim().isNotEmpty(),
                    onClick = {
                        onAddTask(draft.trim())
                        draft = ""
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("widget_task_add_button")
                ) {
                    OretmIcons.Plus(size = 18.dp, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }

            if (tasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                tasks.take(6).forEach { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleTask(task.id) }
                            .padding(horizontal = 4.dp)
                            .testTag("widget_task_item_${task.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OretmMenuIcons.CheckSquare(
                            size = 20.dp,
                            checked = task.isDone,
                            tint = if (task.isDone) Color(0xFF22C55E) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (task.isDone) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onDeleteTask(task.id) },
                            modifier = Modifier.testTag("widget_task_delete_${task.id}")
                        ) {
                            OretmIcons.Close(size = 14.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorWidgetCard(
    cardColor: Color,
    cardBorder: BorderStroke
) {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var clearOnNext by remember { mutableStateOf(false) }

    fun formatNum(value: Double): String {
        return if (value % 1.0 == 0.0 && kotlin.math.abs(value) < 1e12) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.4f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun applyPending(second: Double): Double {
        val a = firstOperand ?: return second
        return when (pendingOp) {
            "+" -> a + second
            "-" -> a - second
            "×" -> a * second
            "÷" -> if (second == 0.0) Double.NaN else a / second
            else -> second
        }
    }

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                firstOperand = null
                pendingOp = null
                clearOnNext = false
            }
            "+", "-", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: 0.0
                firstOperand = if (firstOperand != null && !clearOnNext) applyPending(cur) else cur
                pendingOp = key
                display = formatNum(firstOperand!!)
                clearOnNext = true
            }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: return
                val result = applyPending(cur)
                display = if (result.isNaN()) "Ошибка" else formatNum(result)
                firstOperand = null
                pendingOp = null
                clearOnNext = true
            }
            "." -> {
                if (clearOnNext || display == "Ошибка") {
                    display = "0."
                    clearOnNext = false
                } else if (!display.contains(".")) {
                    display += "."
                }
            }
            else -> {
                if (clearOnNext || display == "0" || display == "Ошибка") {
                    display = key
                    clearOnNext = false
                } else if (display.length < 14) {
                    display += key
                }
            }
        }
    }

    val rows = remember {
        listOf(
            listOf("7", "8", "9", "÷"),
            listOf("4", "5", "6", "×"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", ".", "+")
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("widget_calculator_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF8B5CF6).copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        OretmMenuIcons.CalculatorIcon(size = 16.dp, tint = Color(0xFF8B5CF6))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Калькулятор", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                Text(
                    text = display,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("widget_calc_display")
                )
            }

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { key ->
                        val isOp = key in listOf("÷", "×", "-", "+")
                        val isClear = key == "C"
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onKey(key) }
                                .testTag("widget_calc_key_$key"),
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isOp -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                isClear -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = when {
                                        isOp -> MaterialTheme.colorScheme.primary
                                        isClear -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
            Button(
                onClick = { onKey("=") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("widget_calc_key_equals")
            ) {
                Text("=", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun TimerWidgetCard(
    cardColor: Color,
    cardBorder: BorderStroke
) {
    var totalSeconds by remember { mutableIntStateOf(300) }
    var remainingSeconds by remember { mutableIntStateOf(300) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
            if (remainingSeconds == 0) {
                isRunning = false
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)
    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("widget_timer_card"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444).copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        OretmMenuIcons.TimerIcon(size = 18.dp, tint = Color(0xFFEF4444))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Таймер", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                }
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (remainingSeconds == 0) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("widget_timer_display")
                )
            }

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFFEF4444),
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(60 to "1 мин", 300 to "5 мин", 900 to "15 мин").forEach { (sec, label) ->
                    val active = totalSeconds == sec && !isRunning
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                isRunning = false
                                totalSeconds = sec
                                remainingSeconds = sec
                            }
                            .testTag("widget_timer_preset_$sec")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (remainingSeconds == 0) remainingSeconds = totalSeconds
                        isRunning = !isRunning
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("widget_timer_toggle_button")
                ) {
                    Text(if (isRunning) "Пауза" else "Старт")
                }
                OutlinedButton(
                    onClick = {
                        isRunning = false
                        remainingSeconds = totalSeconds
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("widget_timer_reset_button")
                ) {
                    Text("Сброс")
                }
            }
        }
    }
}
