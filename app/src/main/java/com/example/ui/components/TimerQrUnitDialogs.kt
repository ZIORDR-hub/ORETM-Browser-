package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.delay
import java.util.Locale

// 4. TIMER & STOPWATCH DIALOG
@Composable
fun TimerStopwatchDialog(
    onDismiss: () -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Stopwatch, 1 = Timer

    // Stopwatch state
    var swRunning by remember { mutableStateOf(false) }
    var swMillis by remember { mutableLongStateOf(0L) }
    val laps = remember { mutableStateListOf<String>() }

    // Timer state
    var timerTotalSec by remember { mutableIntStateOf(60) }
    var timerRemainingSec by remember { mutableIntStateOf(60) }
    var timerRunning by remember { mutableStateOf(false) }
    var timerFinished by remember { mutableStateOf(false) }

    LaunchedEffect(swRunning) {
        if (!swRunning) return@LaunchedEffect
        var last = System.currentTimeMillis()
        while (swRunning) {
            delay(50)
            val now = System.currentTimeMillis()
            swMillis += (now - last)
            last = now
        }
    }

    LaunchedEffect(timerRunning) {
        if (!timerRunning) return@LaunchedEffect
        timerFinished = false
        while (timerRunning && timerRemainingSec > 0) {
            delay(1000)
            timerRemainingSec = (timerRemainingSec - 1).coerceAtLeast(0)
            if (timerRemainingSec == 0) {
                timerRunning = false
                timerFinished = true
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0E131D),
            border = BorderStroke(1.dp, Color(0xFFFB923C).copy(alpha = 0.30f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("timer_stopwatch_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Таймер и Секундомер",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mode == 0,
                        onClick = { mode = 0 },
                        label = { Text("Секундомер") },
                        modifier = Modifier.testTag("timer_mode_stopwatch")
                    )
                    FilterChip(
                        selected = mode == 1,
                        onClick = { mode = 1 },
                        label = { Text("Таймер") },
                        modifier = Modifier.testTag("timer_mode_countdown")
                    )
                }

                if (mode == 0) {
                    val mins = (swMillis / 60000L)
                    val secs = (swMillis / 1000L) % 60L
                    val tenths = (swMillis % 1000L) / 100L
                    Text(
                        text = String.format(Locale.US, "%02d:%02d.%d", mins, secs, tenths),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFFFDBA74),
                        modifier = Modifier.padding(vertical = 12.dp).testTag("stopwatch_display")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (swRunning) {
                                    laps.add(0, String.format(Locale.US, "#%d  %02d:%02d.%d", laps.size + 1, mins, secs, tenths))
                                } else {
                                    swMillis = 0L
                                    laps.clear()
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text(if (swRunning) "Круг" else "Сброс")
                        }
                        Button(
                            onClick = { swRunning = !swRunning },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("stopwatch_toggle")
                        ) {
                            Text(if (swRunning) "Пауза" else "Старт")
                        }
                    }

                    if (laps.isNotEmpty()) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            laps.take(5).forEach { lap ->
                                Text(
                                    text = lap,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                        }
                    }
                } else {
                    val progress = if (timerTotalSec > 0) timerRemainingSec.toFloat() / timerTotalSec else 0f
                    Box(
                        modifier = Modifier.size(144.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(144.dp)) {
                            val stroke = 10.dp.toPx()
                            val pad = stroke / 2f
                            val arcSize = Size(size.width - stroke, size.height - stroke)
                            drawArc(Color(0xFF1E293B), 0f, 360f, false, Offset(pad, pad), arcSize, style = Stroke(stroke))
                            drawArc(
                                if (timerFinished) Color(0xFF10B981) else Color(0xFFFB923C),
                                -90f,
                                360f * progress,
                                false,
                                Offset(pad, pad),
                                arcSize,
                                style = Stroke(stroke, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", timerRemainingSec / 60, timerRemainingSec % 60),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (timerFinished) Color(0xFF34D399) else Color.White,
                            modifier = Modifier.testTag("timer_display")
                        )
                    }

                    if (timerFinished) {
                        Text(
                            text = "Время вышло!",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF34D399)
                        )
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(60 to "1 мин", 180 to "3 мин", 300 to "5 мин", 600 to "10 мин", 900 to "15 мин").forEach { (sec, label) ->
                            FilterChip(
                                selected = timerTotalSec == sec && !timerRunning,
                                onClick = {
                                    timerRunning = false
                                    timerFinished = false
                                    timerTotalSec = sec
                                    timerRemainingSec = sec
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                timerRunning = false
                                timerFinished = false
                                timerRemainingSec = timerTotalSec
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Сброс")
                        }
                        Button(
                            onClick = {
                                if (timerRemainingSec == 0) timerRemainingSec = timerTotalSec
                                timerRunning = !timerRunning
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("timer_toggle")
                        ) {
                            Text(if (timerRunning) "Пауза" else "Запуск")
                        }
                    }
                }

                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Закрыть")
                }
            }
        }
    }
}

// 5. CUSTOM QR CODE GENERATOR DIALOG (real ZXing Core)
@Composable
fun QrGeneratorDialog(
    initialText: String,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var text by remember { mutableStateOf(initialText.ifBlank { "https://oretm.ziordr.studio" }) }
    val qrBitmap = remember(text) {
        if (text.isBlank()) null else encodeQrBitmap(text.trim(), 512)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0E131D),
            border = BorderStroke(1.dp, Color(0xFF60A5FA).copy(alpha = 0.30f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("qr_generator_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Генератор QR-кодов",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 500) text = it },
                    label = { Text("Ссылка или любой текст") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("qr_gen_input")
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Сгенерированный QR-код",
                                modifier = Modifier.size(190.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier.size(190.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Введите текст", color = Color.Gray, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(text))
                            onShowMessage("Текст скопирован")
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Копировать")
                    }
                    Button(
                        onClick = {
                            qrBitmap?.let {
                                shareBitmapViaFileProvider(context, it, "oretm_qr.png", "Поделиться QR-кодом")
                            }
                        },
                        enabled = qrBitmap != null,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("qr_gen_share_button")
                    ) {
                        Text("Поделиться")
                    }
                }

                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Закрыть")
                }
            }
        }
    }
}

private fun encodeQrBitmap(content: String, sizePx: Int): Bitmap? {
    return runCatching {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val pixels = IntArray(sizePx * sizePx)
        for (y in 0 until sizePx) {
            val offset = y * sizePx
            for (x in 0 until sizePx) {
                pixels[offset + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
            }
        }
        Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        }
    }.getOrNull()
}

// 6. UNIT CONVERTER DIALOG
enum class UnitCategory(val titleRu: String, val units: List<String>) {
    LENGTH("Длина", listOf("м", "км", "см", "мм", "миля", "фут", "дюйм")),
    WEIGHT("Вес", listOf("кг", "г", "т", "фунт", "унция")),
    TEMP("Темп.", listOf("°C", "°F", "K")),
    DATA("Данные", listOf("МБ", "ГБ", "ТБ", "КБ", "Б")),
    SPEED("Скорость", listOf("км/ч", "м/с", "миль/ч", "узел")),
    TIME("Время", listOf("мин", "с", "ч", "дн"))
}

fun convertUnitValue(category: UnitCategory, value: Double, from: String, to: String): Double {
    if (from == to) return value
    return when (category) {
        UnitCategory.LENGTH -> {
            val toMeters = mapOf("м" to 1.0, "км" to 1000.0, "см" to 0.01, "мм" to 0.001, "миля" to 1609.344, "фут" to 0.3048, "дюйм" to 0.0254)
            value * (toMeters[from] ?: 1.0) / (toMeters[to] ?: 1.0)
        }
        UnitCategory.WEIGHT -> {
            val toKg = mapOf("кг" to 1.0, "г" to 0.001, "т" to 1000.0, "фунт" to 0.45359237, "унция" to 0.028349523)
            value * (toKg[from] ?: 1.0) / (toKg[to] ?: 1.0)
        }
        UnitCategory.TEMP -> {
            val celsius = when (from) {
                "°F" -> (value - 32.0) * 5.0 / 9.0
                "K" -> value - 273.15
                else -> value
            }
            when (to) {
                "°F" -> celsius * 9.0 / 5.0 + 32.0
                "K" -> celsius + 273.15
                else -> celsius
            }
        }
        UnitCategory.DATA -> {
            val toBytes = mapOf("Б" to 1.0, "КБ" to 1024.0, "МБ" to 1024.0 * 1024.0, "ГБ" to 1024.0 * 1024.0 * 1024.0, "ТБ" to 1024.0 * 1024.0 * 1024.0 * 1024.0)
            value * (toBytes[from] ?: 1.0) / (toBytes[to] ?: 1.0)
        }
        UnitCategory.SPEED -> {
            val toMs = mapOf("м/с" to 1.0, "км/ч" to 1.0 / 3.6, "миль/ч" to 0.44704, "узел" to 0.514444)
            value * (toMs[from] ?: 1.0) / (toMs[to] ?: 1.0)
        }
        UnitCategory.TIME -> {
            val toSec = mapOf("с" to 1.0, "мин" to 60.0, "ч" to 3600.0, "дн" to 86400.0)
            value * (toSec[from] ?: 1.0) / (toSec[to] ?: 1.0)
        }
    }
}

@Composable
fun UnitConverterDialog(
    onDismiss: () -> Unit
) {
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    var fromUnit by remember(category) { mutableStateOf(category.units[0]) }
    var toUnit by remember(category) { mutableStateOf(category.units[1]) }
    var inputText by remember { mutableStateOf("1") }

    val numericValue = inputText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val converted = convertUnitValue(category, numericValue, fromUnit, toUnit)
    val resultFormatted = if (converted == converted.toLong().toDouble() && kotlin.math.abs(converted) < 1e12) {
        converted.toLong().toString()
    } else {
        String.format(Locale.US, "%.4f", converted).trimEnd('0').trimEnd('.')
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF0E131D),
            border = BorderStroke(1.dp, Color(0xFFE879F9).copy(alpha = 0.30f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("unit_converter_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Конвертер величин",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UnitCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.titleRu) },
                            modifier = Modifier.testTag("unit_cat_${cat.name}")
                        )
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Значение ($fromUnit)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("unit_converter_input")
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    category.units.forEach { unit ->
                        FilterChip(
                            selected = fromUnit == unit,
                            onClick = { fromUnit = unit },
                            label = { Text(unit) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("В единицу ($toUnit):", style = MaterialTheme.typography.labelMedium, color = Color(0xFF94A3B8))
                    TextButton(
                        onClick = {
                            val tmp = fromUnit
                            fromUnit = toUnit
                            toUnit = tmp
                        },
                        modifier = Modifier.testTag("unit_swap_button")
                    ) {
                        Text("Поменять местами")
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    category.units.forEach { unit ->
                        FilterChip(
                            selected = toUnit == unit,
                            onClick = { toUnit = unit },
                            label = { Text(unit) }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF161D2B),
                    border = BorderStroke(0.8.dp, Color(0xFFE879F9).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$resultFormatted $toUnit",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(0xFFF5D0FE),
                            modifier = Modifier.testTag("unit_converter_result")
                        )
                        Text(
                            text = "$inputText $fromUnit = $resultFormatted $toUnit",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Закрыть")
                }
            }
        }
    }
}
