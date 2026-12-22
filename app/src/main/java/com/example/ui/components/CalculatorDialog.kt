package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.floor

@Composable
fun CalculatorDialog(
    onDismiss: () -> Unit
) {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var clearOnNextDigit by remember { mutableStateOf(false) }

    fun formatNum(value: Double): String {
        if (!value.isFinite()) return "Ошибка"
        return if (floor(value) == value && kotlin.math.abs(value) < 1e12) {
            value.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun applyOp(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onKey(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                firstOperand = null
                pendingOp = null
                clearOnNextDigit = false
            }
            "⌫" -> {
                display = if (clearOnNextDigit || display.length <= 1 || display == "Ошибка") "0"
                else display.dropLast(1)
                clearOnNextDigit = false
            }
            "%" -> {
                val cur = display.toDoubleOrNull() ?: return
                display = formatNum(cur / 100.0)
                clearOnNextDigit = true
            }
            "+", "−", "×", "÷" -> {
                val cur = display.toDoubleOrNull() ?: return
                val acc = if (firstOperand != null && pendingOp != null && !clearOnNextDigit) {
                    applyOp(firstOperand!!, cur, pendingOp!!)
                } else cur
                firstOperand = acc
                pendingOp = key
                display = formatNum(acc)
                clearOnNextDigit = true
            }
            "=" -> {
                val cur = display.toDoubleOrNull() ?: return
                if (firstOperand != null && pendingOp != null) {
                    val res = applyOp(firstOperand!!, cur, pendingOp!!)
                    display = formatNum(res)
                    firstOperand = null
                    pendingOp = null
                    clearOnNextDigit = true
                }
            }
            "." -> {
                if (clearOnNextDigit) {
                    display = "0."
                    clearOnNextDigit = false
                } else if (!display.contains('.')) {
                    display += "."
                }
            }
            else -> {
                display = if (display == "0" || clearOnNextDigit || display == "Ошибка") key else display + key
                clearOnNextDigit = false
            }
        }
    }

    val expressionLabel = remember(firstOperand, pendingOp) {
        if (firstOperand != null && pendingOp != null) "${formatNum(firstOperand!!)} $pendingOp" else ""
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF10141C),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("calculator_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Калькулятор",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Закрыть", color = Color(0xFF60A5FA))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF181F2C),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = expressionLabel.ifBlank { " " },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF94A3B8),
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = display,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.testTag("calculator_display")
                        )
                    }
                }

                val keypad = listOf(
                    listOf("C", "⌫", "%", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "−"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "=")
                )

                keypad.forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowKeys.forEach { key ->
                            val isOp = key in listOf("÷", "×", "−", "+")
                            val isEq = key == "="
                            val isUtil = key in listOf("C", "⌫", "%")
                            val bg = when {
                                isEq -> Color(0xFF3B82F6)
                                isOp -> Color(0xFF1E3A8A)
                                isUtil -> Color(0xFF283142)
                                else -> Color(0xFF1B2230)
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = bg,
                                modifier = Modifier
                                    .weight(if (key == "0") 2f else 1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onKey(key) }
                                    .testTag("calc_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isOp) Color(0xFF93C5FD) else Color.White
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
