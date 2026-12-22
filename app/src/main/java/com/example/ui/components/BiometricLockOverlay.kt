package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GppBad
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.text.KeyboardOptions
import com.example.data.local.BiometricGateTarget
import com.example.ui.theme.LocalOretmColors
import kotlinx.coroutines.launch

@Composable
fun BiometricLockOverlay(
    target: BiometricGateTarget,
    hasPin: Boolean,
    onRequestNativeBiometric: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val ext = LocalOretmColors.current
    var showPinPad by remember { mutableStateOf(false) }
    var pinDraft by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    val shakeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val infinite = rememberInfiniteTransition(label = "bio_scanner_pulse")
    val pulseA by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "bio_pulse_a"
    )
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            RepeatMode.Restart
        ),
        label = "bio_sweep"
    )

    val triggerPinCheck: (String) -> Unit = { candidate ->
        if (onVerifyPin(candidate)) {
            pinError = false
            pinDraft = ""
            onUnlocked()
        } else {
            pinError = true
            pinDraft = ""
            scope.launch {
                listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { targetX ->
                    shakeOffset.animateTo(
                        targetX,
                        animationSpec = spring(stiffness = Spring.StiffnessHigh)
                    )
                }
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("biometric_lock_overlay"),
        color = ext.bgPrimary.copy(alpha = 0.98f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = target.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Защита ORETM",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = ext.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = target.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(26.dp))

                AnimatedContent(
                    targetState = showPinPad && hasPin,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(180)) },
                    label = "bio_mode_switch"
                ) { pinMode ->
                    if (!pinMode) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Animated fingerprint scanner ring
                            val accent = MaterialTheme.colorScheme.primary
                            Box(
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(CircleShape)
                                    .clickable { onRequestNativeBiometric() }
                                    .testTag("biometric_scanner_ring"),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val r = size.minDimension / 2f
                                    // Outer breathing glow
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                accent.copy(alpha = 0.30f * pulseA),
                                                Color.Transparent
                                            )
                                        ),
                                        radius = r
                                    )
                                    // Outer subtle track
                                    drawCircle(
                                        color = accent.copy(alpha = 0.22f),
                                        radius = r * 0.78f,
                                        style = Stroke(width = 2.dp.toPx())
                                    )
                                    // Rotating biometric arc
                                    drawArc(
                                        color = accent,
                                        startAngle = sweepAngle,
                                        sweepAngle = 92f,
                                        useCenter = false,
                                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                                        topLeft = androidx.compose.ui.geometry.Offset(r * 0.22f, r * 0.22f),
                                        size = androidx.compose.ui.geometry.Size(r * 1.56f, r * 1.56f)
                                    )
                                    // Inner glass circle
                                    drawCircle(
                                        color = ext.bgElevated.copy(alpha = 0.88f),
                                        radius = r * 0.64f
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Fingerprint,
                                    contentDescription = "Сканер отпечатка пальца",
                                    tint = accent.copy(alpha = 0.75f + 0.25f * pulseA),
                                    modifier = Modifier.size(64.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            Button(
                                onClick = onRequestNativeBiometric,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("biometric_prompt_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fingerprint,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Подтвердить отпечатком")
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.graphicsLayer { translationX = shakeOffset.value }
                        ) {
                            // 4 PIN indicator dots
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(4) { idx ->
                                    val filled = idx < pinDraft.length
                                    val dotColor = when {
                                        pinError -> Color(0xFFEF4444)
                                        filled -> MaterialTheme.colorScheme.primary
                                        else -> ext.textSecondary.copy(alpha = 0.35f)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                }
                            }
                            if (pinError) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Неверный PIN-код. Попробуйте снова",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFEF4444),
                                    modifier = Modifier.testTag("biometric_pin_error")
                                )
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                            val rows = listOf(
                                listOf("1", "2", "3"),
                                listOf("4", "5", "6"),
                                listOf("7", "8", "9"),
                                listOf("", "0", "DEL")
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                rows.forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        row.forEach { key ->
                                            when (key) {
                                                "" -> Spacer(modifier = Modifier.size(64.dp))
                                                "DEL" -> Surface(
                                                    modifier = Modifier
                                                        .size(64.dp)
                                                        .clip(CircleShape)
                                                        .clickable {
                                                            if (pinDraft.isNotEmpty()) {
                                                                pinDraft = pinDraft.dropLast(1)
                                                                pinError = false
                                                            }
                                                        }
                                                        .testTag("biometric_pin_key_del"),
                                                    shape = CircleShape,
                                                    color = ext.bgElevated,
                                                    border = BorderStroke(0.75.dp, ext.glassBorder)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                            contentDescription = "Удалить",
                                                            tint = ext.textPrimary
                                                        )
                                                    }
                                                }
                                                else -> Surface(
                                                    modifier = Modifier
                                                        .size(64.dp)
                                                        .clip(CircleShape)
                                                        .clickable {
                                                            if (pinDraft.length < 4) {
                                                                pinError = false
                                                                val next = pinDraft + key
                                                                pinDraft = next
                                                                if (next.length == 4) {
                                                                    triggerPinCheck(next)
                                                                }
                                                            }
                                                        }
                                                        .testTag("biometric_pin_key_$key"),
                                                    shape = CircleShape,
                                                    color = ext.bgElevated,
                                                    border = BorderStroke(0.75.dp, ext.glassBorder)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = key,
                                                            style = MaterialTheme.typography.titleLarge.copy(
                                                                fontWeight = FontWeight.SemiBold
                                                            ),
                                                            color = ext.textPrimary
                                                        )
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

                Spacer(modifier = Modifier.height(14.dp))

                if (hasPin) {
                    OutlinedButton(
                        onClick = {
                            showPinPad = !showPinPad
                            pinError = false
                            pinDraft = ""
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("biometric_pin_keypad_toggle")
                    ) {
                        Icon(
                            imageVector = if (showPinPad) Icons.Rounded.Fingerprint else Icons.Rounded.Pin,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showPinPad) "Сканер отпечатка" else "Ввести 4-значный PIN")
                    }
                }

                if (onCancel != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("biometric_lock_cancel")
                    ) {
                        Text("Отмена")
                    }
                }
            }
        }
    }
}

@Composable
fun SetBiometricPinDialog(
    hasExistingPin: Boolean,
    onSavePin: (String) -> Boolean,
    onClearPin: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalOretmColors.current
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("set_biometric_pin_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = ext.bgElevated,
            border = BorderStroke(1.dp, ext.glassBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (hasExistingPin) "Изменить резервный PIN" else "Задать 4-значный PIN",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = ext.textPrimary
                )
                Text(
                    text = "Резервный код используется, если отпечаток пальца временно недоступен.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.textSecondary
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                    label = { Text("Новый PIN (4 цифры)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_biometric_pin_input")
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) confirmPin = it },
                    label = { Text("Повторите PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_biometric_pin_confirm_input")
                )
                error?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = Color(0xFFEF4444))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasExistingPin) {
                        TextButton(
                            onClick = {
                                onClearPin()
                                onDismiss()
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEF4444))
                        ) { Text("Удалить") }
                    } else {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onDismiss) { Text("Отмена") }
                        Button(
                            onClick = {
                                when {
                                    pin.length != 4 -> error = "Введите ровно 4 цифры"
                                    pin != confirmPin -> error = "Коды не совпадают"
                                    !onSavePin(pin) -> error = "Не удалось сохранить PIN"
                                    else -> onDismiss()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("set_biometric_pin_save_button")
                        ) { Text("Сохранить") }
                    }
                }
            }
        }
    }
}

@Composable
fun HttpPasswordWarningBanner(
    host: String,
    onUpgradeHttps: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("http_password_warning_banner"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF7F1D1D).copy(alpha = 0.94f),
        border = BorderStroke(1.dp, Color(0xFFEF4444))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.GppBad,
                contentDescription = "Небезопасный сайт",
                tint = Color(0xFFFCA5A5),
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Небезопасное HTTP-соединение",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "Не вводите пароли на $host — данные передаются без шифрования.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFECACA)
                )
            }
            TextButton(
                onClick = onUpgradeHttps,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
            ) {
                Text("HTTPS", fontWeight = FontWeight.Bold)
            }
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFCA5A5))
            ) {
                Text("OK")
            }
        }
    }
}
