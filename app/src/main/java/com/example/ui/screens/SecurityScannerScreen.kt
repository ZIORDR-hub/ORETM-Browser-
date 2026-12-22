package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.SecurityFindingSeverity
import com.example.data.model.SecurityScanState
import com.example.data.model.formatFileSizeRu
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.theme.LocalOretmColors

@Composable
fun SecurityScannerScreen(
    scanState: SecurityScanState,
    onStartScan: () -> Unit,
    onCleanThreats: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val ext = LocalOretmColors.current
    val fixableCount = scanState.findings.count { it.fixable && !it.fixed }
    val statusColor = when {
        scanState.isScanning -> MaterialTheme.colorScheme.primary
        fixableCount > 0 -> Color(0xFFF59E0B)
        else -> Color(0xFF10B981)
    }

    val transition = rememberInfiniteTransition(label = "radar_transition")
    val radarSweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep"
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("security_scanner_screen"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("scanner_back_button")
                ) {
                    OretmIcons.ArrowBack(size = 22.dp, tint = MaterialTheme.colorScheme.onBackground)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "Сканер безопасности",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Файлы, кэш, разрешения, скрипты и ссылки",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("scanner_lazy_column"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Radar Card
                item {
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, statusColor.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.size(136.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                    drawCircle(
                                        color = statusColor.copy(alpha = 0.14f),
                                        radius = size.minDimension * 0.44f,
                                        style = stroke
                                    )
                                    val sweep = if (scanState.isScanning) {
                                        (scanState.progress * 360f).coerceIn(18f, 360f)
                                    } else {
                                        (scanState.scorePercent / 100f * 360f).coerceIn(0f, 360f)
                                    }
                                    drawArc(
                                        color = statusColor,
                                        startAngle = if (scanState.isScanning) radarSweep else -90f,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        style = stroke
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    OretmMenuIcons.VirusScanIcon(size = 34.dp, tint = statusColor)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (scanState.isScanning) "${(scanState.progress * 100).toInt()}%" else "${scanState.scorePercent}/100",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = statusColor
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = scanState.currentStepLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )

                            if (scanState.isScanning) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { scanState.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = statusColor
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ScannerStatPill("Файлов", "${scanState.scannedFilesCount}", Modifier.weight(1f))
                                ScannerStatPill("Кэш", formatFileSizeRu(scanState.scannedCacheBytes), Modifier.weight(1f))
                                ScannerStatPill("Ссылок", "${scanState.scannedUrlsCount}", Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = "Локальный аудит реального кэша, файлов ORETM, разрешений и ссылок • глубокая проверка хранилища на трояны работает в режиме симуляции",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onStartScan,
                                    enabled = !scanState.isScanning,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("scanner_start_button")
                                ) {
                                    Text(if (scanState.isScanning) "Проверка..." else "Запустить сканирование")
                                }
                                if (fixableCount > 0 && !scanState.isScanning) {
                                    Button(
                                        onClick = onCleanThreats,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("scanner_clean_button")
                                    ) {
                                        Text("Очистить ($fixableCount)")
                                    }
                                }
                            }
                        }
                    }
                }

                if (scanState.findings.isNotEmpty()) {
                    item {
                        Text(
                            text = "Подробный отчёт (${scanState.findings.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp)
                        )
                    }

                    items(scanState.findings, key = { it.id }) { finding ->
                        val color = if (finding.fixed) Color(0xFF10B981) else Color(finding.severity.colorHex)
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(color.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when {
                                        finding.fixed || finding.severity == SecurityFindingSeverity.SAFE ->
                                            OretmIcons.Shield(size = 18.dp, tint = color, useGradient = false)
                                        finding.severity == SecurityFindingSeverity.WARNING ||
                                            finding.severity == SecurityFindingSeverity.RISK ->
                                            OretmMenuIcons.WarningTriangle(size = 18.dp, tint = color)
                                        else -> OretmMenuIcons.InfoCircle(size = 18.dp, tint = color)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = finding.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = color.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = if (finding.fixed) "Исправлено" else finding.severity.labelRu,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = color,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${finding.category} • ${finding.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (fixableCount == 0 && !scanState.isScanning) {
                        item {
                            OutlinedButton(
                                onClick = onCleanThreats,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .widthIn(max = 600.dp)
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("scanner_clean_cache_extra")
                            ) {
                                OretmIcons.ClearSweep(size = 18.dp, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Дополнительно очистить кэш браузера")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
    }
}
