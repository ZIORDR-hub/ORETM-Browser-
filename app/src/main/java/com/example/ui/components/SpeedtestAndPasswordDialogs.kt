package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

// 1. REAL INTERNET SPEEDTEST DIALOG
@Composable
fun SpeedtestDialog(
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isRunning by remember { mutableStateOf(false) }
    var phaseText by remember { mutableStateOf("Готов к замеру скорости") }
    var downloadMbps by remember { mutableFloatStateOf(0f) }
    var pingMs by remember { mutableIntStateOf(0) }
    var jitterMs by remember { mutableIntStateOf(0) }
    var bytesDownloaded by remember { mutableIntStateOf(0) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val animatedGauge by animateFloatAsState(
        targetValue = (downloadMbps / 150f).coerceIn(0f, 1f),
        animationSpec = tween(500),
        label = "speed_gauge"
    )

    fun startTest() {
        if (isRunning) return
        isRunning = true
        errorText = null
        downloadMbps = 0f
        pingMs = 0
        jitterMs = 0
        bytesDownloaded = 0
        scope.launch {
            val client = OkHttpClient.Builder()
                .connectTimeout(6, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .build()
            withContext(Dispatchers.IO) {
                try {
                    // Ping 3 samples
                    phaseText = "Измерение пинга..."
                    val pings = mutableListOf<Long>()
                    repeat(3) {
                        val t0 = System.nanoTime()
                        val req = Request.Builder()
                            .url("https://www.google.com/generate_204")
                            .header("Cache-Control", "no-cache")
                            .build()
                        client.newCall(req).execute().use { /* measure round-trip */ }
                        val ms = ((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L)
                        pings.add(ms)
                    }
                    pingMs = pings.average().toInt()
                    jitterMs = if (pings.size >= 2) {
                        (abs(pings[1] - pings[0]) + abs(pings.last() - pings[1])) .toInt() / 2
                    } else 0

                    // Download speed test (~2 MB from Cloudflare speed endpoint)
                    phaseText = "Тест загрузки..."
                    val tStart = System.nanoTime()
                    val dlReq = Request.Builder()
                        .url("https://speed.cloudflare.com/__down?bytes=2000000")
                        .header("Cache-Control", "no-cache")
                        .build()
                    client.newCall(dlReq).execute().use { resp ->
                        if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                        val stream = resp.body?.byteStream() ?: throw IllegalStateException("Empty body")
                        val buffer = ByteArray(16 * 1024)
                        var total = 0L
                        while (true) {
                            val read = stream.read(buffer)
                            if (read <= 0) break
                            total += read
                            val sec = ((System.nanoTime() - tStart) / 1_000_000_000.0).coerceAtLeast(0.05)
                            val mbps = ((total * 8.0) / 1_000_000.0 / sec).toFloat()
                            withContext(Dispatchers.Main) {
                                bytesDownloaded = (total / 1024).toInt()
                                downloadMbps = mbps
                            }
                        }
                    }
                    phaseText = "Тест завершён"
                } catch (e: Exception) {
                    errorText = "Нет связи с сервером замера (${e.message?.take(42) ?: "ошибка сети"})"
                    phaseText = "Ошибка сети"
                } finally {
                    isRunning = false
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0E131D),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.28f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("speedtest_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Скорость интернета",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = phaseText,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF94A3B8)
                )

                // Radial Speed Gauge
                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(164.dp)) {
                        val stroke = 14.dp.toPx()
                        val pad = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = Color(0xFF1E293B),
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.linearGradient(
                                listOf(Color(0xFF22D3EE), Color(0xFF3B82F6), Color(0xFFA855F7))
                            ),
                            startAngle = 140f,
                            sweepAngle = 260f * animatedGauge,
                            useCenter = false,
                            topLeft = Offset(pad, pad),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format(Locale.US, "%.1f", downloadMbps),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier.testTag("speedtest_mbps_value")
                        )
                        Text(
                            text = "Мбит/с",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF38BDF8)
                        )
                    }
                }

                // Ping / Jitter / Data row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpeedMetricBox("Пинг", if (pingMs > 0) "$pingMs мс" else "—", Color(0xFF34D399), Modifier.weight(1f))
                    SpeedMetricBox("Джиттер", if (jitterMs > 0) "$jitterMs мс" else "—", Color(0xFFFBBF24), Modifier.weight(1f))
                    SpeedMetricBox("Трафик", if (bytesDownloaded > 0) "$bytesDownloaded КБ" else "—", Color(0xFF818CF8), Modifier.weight(1f))
                }

                errorText?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFB7185),
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Закрыть")
                    }
                    Button(
                        onClick = { startTest() },
                        enabled = !isRunning,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("speedtest_start_button")
                    ) {
                        Text(if (isRunning) "Замер..." else "Старт")
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedMetricBox(label: String, value: String, color: Color, modifier: Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF161D2B),
        border = BorderStroke(0.7.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
        }
    }
}

// 2. SECURE PASSWORD GENERATOR DIALOG
@Composable
fun PasswordGeneratorDialog(
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var length by remember { mutableFloatStateOf(16f) }
    var useUpper by remember { mutableStateOf(true) }
    var useLower by remember { mutableStateOf(true) }
    var useDigits by remember { mutableStateOf(true) }
    var useSymbols by remember { mutableStateOf(true) }
    var password by remember { mutableStateOf(generateSecurePassword(16, true, true, true, true)) }

    fun regenerate() {
        val safeUpper = useUpper || (!useLower && !useDigits && !useSymbols)
        password = generateSecurePassword(length.toInt(), safeUpper, useLower, useDigits, useSymbols)
    }

    val strengthScore = (if (length >= 16) 2 else if (length >= 12) 1 else 0) +
        listOf(useUpper, useLower, useDigits, useSymbols).count { it }
    val (strengthLabel, strengthColor, strengthProgress) = when {
        strengthScore >= 5 -> Triple("Максимальная стойкость", Color(0xFF10B981), 1f)
        strengthScore >= 3 -> Triple("Хороший пароль", Color(0xFFFBBF24), 0.66f)
        else -> Triple("Слабый пароль", Color(0xFFEF4444), 0.33f)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0E131D),
            border = BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.30f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password_gen_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Генератор паролей",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                // Generated output card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF161D2B),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = password,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFFE9D5FF),
                            modifier = Modifier.testTag("password_gen_output")
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFF1E293B))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(strengthProgress)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(strengthColor)
                            )
                        }
                        Text(
                            text = "$strengthLabel • ${length.toInt()} симв.",
                            style = MaterialTheme.typography.labelSmall,
                            color = strengthColor
                        )
                    }
                }

                // Length slider
                Column {
                    Text(
                        text = "Длина: ${length.toInt()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFCBD5E1)
                    )
                    Slider(
                        value = length,
                        onValueChange = {
                            length = it
                            regenerate()
                        },
                        valueRange = 8f..32f,
                        steps = 23,
                        modifier = Modifier.testTag("password_gen_length_slider")
                    )
                }

                // Character toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = useUpper,
                        onClick = { useUpper = !useUpper; regenerate() },
                        label = { Text("A-Z") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = useLower,
                        onClick = { useLower = !useLower; regenerate() },
                        label = { Text("a-z") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = useDigits,
                        onClick = { useDigits = !useDigits; regenerate() },
                        label = { Text("0-9") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = useSymbols,
                        onClick = { useSymbols = !useSymbols; regenerate() },
                        label = { Text("!@#") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { regenerate() },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("password_gen_refresh")
                    ) {
                        Text("Новый")
                    }
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(password))
                            onShowMessage("Пароль скопирован в буфер обмена")
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("password_gen_copy")
                    ) {
                        Text("Копировать")
                    }
                }

                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Закрыть")
                }
            }
        }
    }
}

fun generateSecurePassword(
    length: Int,
    upper: Boolean,
    lower: Boolean,
    digits: Boolean,
    symbols: Boolean
): String {
    val pool = buildString {
        if (upper) append("ABCDEFGHJKLMNPQRSTUVWXYZ")
        if (lower) append("abcdefghijkmnpqrstuvwxyz")
        if (digits) append("23456789")
        if (symbols) append("!@#$%^&*()-_=+?")
    }.ifEmpty { "abcdefghijkmnpqrstuvwxyz23456789" }
    val rnd = SecureRandom()
    return buildString(length) {
        repeat(length.coerceIn(6, 64)) {
            append(pool[rnd.nextInt(pool.length)])
        }
    }
}

// 3. PAGE SCREENSHOT PREVIEW & SAVE/SHARE DIALOG
@Composable
fun PageScreenshotDialog(
    bitmap: Bitmap?,
    pageTitle: String,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0E131D),
            border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.30f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("screenshot_dialog")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Скриншот страницы",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Снимок экрана $pageTitle",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black)
                    )
                    Text(
                        text = "${bitmap.width}×${bitmap.height} px • ${pageTitle.ifBlank { "ORETM Browser" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val ok = saveBitmapToGallery(context, bitmap, "ORETM_${System.currentTimeMillis()}.png")
                                onShowMessage(
                                    if (ok) "Скриншот сохранён в Галерею (Pictures/ORETM)"
                                    else "Не удалось сохранить снимок"
                                )
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("screenshot_save_button")
                        ) {
                            Text("В галерею")
                        }
                        Button(
                            onClick = {
                                shareBitmapViaFileProvider(context, bitmap, "oretm_screenshot.png", "Скриншот ORETM")
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("screenshot_share_button")
                        ) {
                            Text("Поделиться")
                        }
                    }
                } else {
                    Text(
                        text = "Не удалось захватить снимок (возможно, включён режим защиты экрана в Инкогнито).",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center
                    )
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Закрыть")
                }
            }
        }
    }
}

fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String): Boolean {
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ORETM")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
            true
        } else {
            val dir = File(context.filesDir, "screenshots").apply { mkdirs() }
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            true
        }
    }.getOrDefault(false)
}

fun shareBitmapViaFileProvider(context: Context, bitmap: Bitmap, fileName: String, title: String) {
    runCatching {
        val dir = File(context.filesDir, "screenshots").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
